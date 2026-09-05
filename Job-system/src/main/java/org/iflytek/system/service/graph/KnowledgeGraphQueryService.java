package org.iflytek.system.service.graph;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.system.repository.*;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.domain.JobPosition;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 知识图谱查询服务
 * 封装复杂 Cypher 查询，为三端（管理员/企业/求职者）提供图谱数据
 *
 * @author ruoyi
 */
@Service
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KnowledgeGraphQueryService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeGraphQueryService.class);

    @Autowired
    private Driver neo4jDriver;

    @Autowired
    private JobNodeRepository jobNodeRepository;

    @Autowired
    private SkillNodeRepository skillNodeRepository;

    @Autowired
    private EmergingJobClusterMapper emergingJobClusterMapper;

    @Autowired
    private ObjectMapper objectMapper;

    // ==================== 求职者端 ====================

    /**
     * 根据技能推荐岗位，返回完整的推荐信息
     */
    public List<Map<String, Object>> recommendJobs(List<String> skillNames, int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (j:Job)-[:REQUIRES]->(s:Skill)
                WHERE s.name IN $skillNames
                WITH j, COUNT(s) AS matchedSkills, COLLECT(s.name) AS matchedSkillNames
                OPTIONAL MATCH (j)-[:REQUIRES]->(allSkills:Skill)
                WITH j, matchedSkills, matchedSkillNames, COLLECT(allSkills.name) AS allRequired
                ORDER BY matchedSkills DESC
                LIMIT $limit
                RETURN j.title AS jobTitle, matchedSkills, matchedSkillNames, allRequired
                """,
                Map.of("skillNames", skillNames, "limit", limit)
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("jobTitle", r.get("jobTitle").asString());
                m.put("matchedSkills", r.get("matchedSkills").asLong());
                m.put("matchedSkillNames", r.get("matchedSkillNames").asList(Value::asString));
                m.put("allRequired", r.get("allRequired").asList(Value::asString));
                results.add(m);
            }
        }
        return results;
    }

    /**
     * 技能差距分析
     */
    public Map<String, Object> skillGapAnalysis(List<String> mySkills, Long targetJobId) {
        List<String> allRequired = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                "MATCH (:Job {id: $jobId})-[:REQUIRES]->(s:Skill) RETURN s.name AS name",
                Map.of("jobId", targetJobId)
            ).list();
            for (var r : records) {
                allRequired.add(r.get("name").asString());
            }
        }

        Set<String> mySkillSet = new HashSet<>(mySkills);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String name : allRequired) {
            if (mySkillSet.contains(name)) matched.add(name);
            else missing.add(name);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("targetJobId", targetJobId);
        result.put("totalRequired", allRequired.size());
        result.put("matchedCount", matched.size());
        result.put("matchedSkills", matched);
        result.put("missingSkills", missing);
        result.put("matchRate", allRequired.isEmpty() ? 0 : (double) matched.size() / allRequired.size() * 100);
        return result;
    }

    // ==================== 企业端 ====================

    /**
     * 竞品分析
     */
    public List<Map<String, Object>> competitorAnalysis(String companyName, int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (myCompany:Company {name: $companyName})<-[:BELONGS_TO]-(:Job)-[:REQUIRES]->(s:Skill)
                MATCH (competitor:Company)<-[:BELONGS_TO]-(competitorJob:Job)-[:REQUIRES]->(s)
                WHERE competitor.name <> $companyName
                WITH competitor, COUNT(DISTINCT s) AS skillOverlap, COLLECT(DISTINCT competitorJob.title) AS jobTitles
                ORDER BY skillOverlap DESC
                LIMIT $limit
                RETURN competitor.name AS company, skillOverlap, jobTitles
                """,
                Map.of("companyName", companyName, "limit", limit)
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("company", r.get("company").asString());
                m.put("skillOverlap", r.get("skillOverlap").asLong());
                m.put("jobTitles", r.get("jobTitles").asList(Value::asString));
                results.add(m);
            }
        }
        return results;
    }

    // ==================== 管理员端 ====================

    /**
     * 热门技能排行
     */
    public List<Map<String, Object>> topSkills(int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (:Job)-[:REQUIRES]->(s:Skill)
                RETURN s.name AS name, s.category AS category, COUNT(*) AS popularity
                ORDER BY popularity DESC
                LIMIT $limit
                """,
                Map.of("limit", limit)
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", r.get("name").asString());
                m.put("category", r.get("category").asString());
                m.put("popularity", r.get("popularity").asLong());
                results.add(m);
            }
        }
        return results;
    }

    /**
     * 城市岗位分布
     */
    public List<Map<String, Object>> cityDistribution() {
        List<Map<String, Object>> results = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (j:Job)-[:LOCATED_IN]->(c:City)
                RETURN c.name AS city, COUNT(j) AS jobCount
                ORDER BY jobCount DESC
                """,
                Map.of()
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("city", r.get("city").asString());
                m.put("jobCount", r.get("jobCount").asLong());
                results.add(m);
            }
        }
        return results;
    }

    /**
     * 完整图谱数据（ECharts 格式：nodes + links + categories）
     */
    public Map<String, Object> fullGraph(List<String> categories, int positionLimit, boolean showAll,
            String focusJobId, List<String> filterSkills, String jobLevel) {
        Set<String> catSet = categories != null && !categories.isEmpty()
                ? new HashSet<>(categories) : Set.of("position", "skill", "company");
        int safeLimit = showAll ? Integer.MAX_VALUE : Math.max(1, Math.min(positionLimit, 5000));
        String focusedId = focusJobId == null ? "" : focusJobId.trim();
        List<String> requiredSkills = filterSkills == null ? List.of() : filterSkills;
        List<String> levelJobIds = jobIdsForLevel(jobLevel);

        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<String> selectedJobIds = new ArrayList<>();

        try (var session = neo4jDriver.session()) {
            var jobs = session.run(
                    "MATCH (j:Job)-[:REQUIRES]->(s:Skill) "
                            + "WITH j, collect(DISTINCT s.name) AS jobSkills, count(DISTINCT s) AS skillCount "
                            + "WHERE (size($filterSkills) = 0 OR all(name IN $filterSkills WHERE name IN jobSkills)) "
                            + "AND (size($levelJobIds) = 0 OR toString(j.id) IN $levelJobIds) "
                            + "ORDER BY CASE WHEN toString(j.id) = $focusJobId THEN 0 ELSE 1 END, "
                            + "skillCount DESC, toString(j.id) "
                            + "LIMIT $positionLimit "
                            + "RETURN toString(j.id) AS key, j.title AS name, 'position' AS category, "
                            + "coalesce(j.salary, '') AS description, 40 AS symbolSize",
                    Map.of("focusJobId", focusedId, "positionLimit", safeLimit,
                            "filterSkills", requiredSkills, "levelJobIds", levelJobIds)).list();
            for (var r : jobs) {
                String key = r.get("key").asString();
                selectedJobIds.add(key);
                if (catSet.contains("position")) nodes.add(nodeMap(r, "job:" + key));
            }
        }

        if (catSet.contains("skill") && !selectedJobIds.isEmpty()) {
            try (var session = neo4jDriver.session()) {
                for (var r : session.run(
                        "MATCH (j:Job)-[:REQUIRES]->(s:Skill) WHERE toString(j.id) IN $jobIds "
                                + "RETURN DISTINCT s.name AS key, s.name AS name, 'skill' AS category, "
                                + "coalesce(s.category, '') AS description, 25 AS symbolSize",
                        Map.of("jobIds", selectedJobIds)).list()) {
                    nodes.add(nodeMap(r, "skill:" + r.get("key").asString()));
                }
            }
        }
        if (catSet.contains("company") && !selectedJobIds.isEmpty()) {
            try (var session = neo4jDriver.session()) {
                for (var r : session.run(
                        "MATCH (j:Job)-[:BELONGS_TO]->(c:Company) WHERE toString(j.id) IN $jobIds "
                                + "RETURN DISTINCT c.name AS key, c.name AS name, 'company' AS category, "
                                + "'' AS description, 35 AS symbolSize",
                        Map.of("jobIds", selectedJobIds)).list()) {
                    nodes.add(nodeMap(r, "company:" + r.get("key").asString()));
                }
            }
        }
        // 关系（岗位↔技能、岗位→公司）
        List<Map<String, Object>> links = new ArrayList<>();
        if (!selectedJobIds.isEmpty()) try (var session = neo4jDriver.session()) {
            for (var r : session.run(
                    "MATCH (j:Job)-[r]->(t) WHERE toString(j.id) IN $jobIds "
                            + "AND ((t:Skill AND $includeSkill) OR (t:Company AND $includeCompany)) "
                            + "RETURN toString(j.id) AS source, t.name AS target, type(r) AS label",
                    Map.of("jobIds", selectedJobIds,
                            "includeSkill", catSet.contains("skill"),
                            "includeCompany", catSet.contains("company"))).list()) {
                Map<String, Object> l = new LinkedHashMap<>();
                l.put("source", "job:" + r.get("source").asString());
                l.put("target", ("BELONGS_TO".equals(r.get("label").asString()) ? "company:" : "skill:") + r.get("target").asString());
                l.put("label", r.get("label").asString());
                links.add(l);
            }
        }

        // 分类
        List<Map<String, Object>> catDefs = new ArrayList<>();
        catDefs.add(catMap("position", "#3B82F6"));
        catDefs.add(catMap("skill", "#10B981"));
        catDefs.add(catMap("company", "#8B5CF6"));

        result.put("nodes", nodes);
        result.put("links", links);
        result.put("categories", catDefs);
        result.put("visiblePositionCount", selectedJobIds.size());
        result.put("positionLimit", showAll ? null : safeLimit);
        result.put("showAll", showAll);
        return result;
    }

    // ==================== 岗位搜索 ====================

    /**
     * 按关键词搜索岗位，返回岗位及关联技能
     */
    public List<Map<String, Object>> searchJobs(String keyword, int limit, String jobLevel) {
        List<Map<String, Object>> results = new ArrayList<>();
        List<String> levelJobIds = jobIdsForLevel(jobLevel);
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (j:Job)-[:REQUIRES]->(s:Skill)
                WHERE toLower(j.title) CONTAINS toLower($keyword)
                  AND (size($levelJobIds) = 0 OR toString(j.id) IN $levelJobIds)
                WITH j, COLLECT(s.name) AS skills
                RETURN toString(j.id) AS id, j.title AS name, j.salary AS salary, skills
                ORDER BY j.title
                LIMIT $limit
                """,
                Map.of("keyword", keyword, "limit", limit, "levelJobIds", levelJobIds)
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", r.get("id").asString());
                m.put("name", r.get("name").asString());
                m.put("salary", r.get("salary").asString(""));
                m.put("skills", r.get("skills").asList(Value::asString));
                results.add(m);
            }
        }
        return results;
    }

    /**
     * 按关键词搜索技能，返回技能及关联岗位
     */
    public List<Map<String, Object>> searchSkills(String keyword, int limit) {
        List<Map<String, Object>> results = new ArrayList<>();
        try (var session = neo4jDriver.session()) {
            var records = session.run(
                """
                MATCH (j:Job)-[:REQUIRES]->(s:Skill)
                WHERE toLower(s.name) CONTAINS toLower($keyword)
                WITH s, COLLECT(j.title) AS jobs
                RETURN s.name AS name, s.category AS category, jobs
                ORDER BY SIZE(jobs) DESC
                LIMIT $limit
                """,
                Map.of("keyword", keyword, "limit", limit)
            ).list();
            for (var r : records) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", r.get("name").asString());
                m.put("category", r.get("category").asString(""));
                m.put("jobs", r.get("jobs").asList(Value::asString));
                results.add(m);
            }
        }
        return results;
    }

    /**
     * 查询管理员图谱节点详情。
     * 岗位的结构化字段来自 MySQL，技能与公司的关联统计来自 Neo4j。
     */
    public Map<String, Object> nodeDetail(String category, String key) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("category", category);
        detail.put("name", key);

        if ("position".equals(category)) {
            JobPosition position;
            try {
                position = emergingJobClusterMapper.selectCurrentClusterById(Long.valueOf(key));
            } catch (NumberFormatException exception) {
                position = null;
            }
            if (position != null) {
                detail.put("name", position.getTitle());
                detail.put("salary", valueOrEmpty(position.getSalary()));
                detail.put("company", valueOrEmpty(position.getCompany()));
                detail.put("city", valueOrEmpty(position.getLocation()));
                detail.put("jobLevel", valueOrEmpty(position.getJobLevel()));
                detail.put("summary", firstNonEmpty(position.getJd(), position.getIntroduction()));
                detail.put("requiredSkills", parseStringList(position.getTags()));
                detail.put("preferredSkills", parseStringList(position.getRequirements()));
            }
            return detail;
        }

        try (var session = neo4jDriver.session()) {
            if ("skill".equals(category)) {
                var records = session.run(
                        "MATCH (s:Skill {name:$key}) OPTIONAL MATCH (j:Job)-[:REQUIRES]->(s) "
                                + "WITH s, count(DISTINCT j) AS jobCount "
                                + "OPTIONAL MATCH (s)<-[:REQUIRES]-(popular:Job) "
                                + "RETURN s.name AS name, coalesce(s.category,'其他') AS skillCategory, jobCount, "
                                + "collect(DISTINCT popular.title)[0..12] AS jobs",
                        Map.of("key", key)).list();
                if (!records.isEmpty()) {
                    var record = records.get(0);
                    detail.put("name", record.get("name").asString());
                    detail.put("skillCategory", record.get("skillCategory").asString());
                    detail.put("jobCount", record.get("jobCount").asLong());
                    detail.put("jobs", record.get("jobs").asList(Value::asString));
                }
            } else if ("company".equals(category)) {
                var records = session.run(
                        "MATCH (c:Company {name:$key}) OPTIONAL MATCH (c)<-[:BELONGS_TO]-(j:Job) "
                                + "WITH c, count(DISTINCT j) AS jobCount "
                                + "OPTIONAL MATCH (c)<-[:BELONGS_TO]-(:Job)-[:REQUIRES]->(s:Skill) "
                                + "RETURN c.name AS name, jobCount, collect(DISTINCT s.name)[0..30] AS skills",
                        Map.of("key", key)).list();
                if (!records.isEmpty()) {
                    var record = records.get(0);
                    detail.put("name", record.get("name").asString());
                    detail.put("jobCount", record.get("jobCount").asLong());
                    detail.put("skills", record.get("skills").asList(Value::asString));
                }
            }
        } catch (Exception e) {
            log.warn("查询图谱节点详情失败 category={}, key={}: {}", category, key, e.getMessage());
        }
        return detail;
    }

    /**
     * 图谱全局统计
     */
    public Map<String, Object> graphStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("positionCount", jobNodeRepository.count());
        stats.put("skillCount", skillNodeRepository.count());

        try (var session = neo4jDriver.session()) {
            var r = session.run("MATCH (c:Company) RETURN count(c) AS cnt").single();
            stats.put("companyCount", r.get("cnt").asLong());
        } catch (Exception e) {
            stats.put("companyCount", 0L);
        }

        try (var session = neo4jDriver.session()) {
            var r = session.run("MATCH ()-[r]->() RETURN count(r) AS cnt").single();
            stats.put("relationCount", r.get("cnt").asLong());
        } catch (Exception e) {
            stats.put("relationCount", 0L);
        }

        stats.put("statsTime", new Date());
        return stats;
    }

    // ==================== 工具方法 ====================

    private List<String> jobIdsForLevel(String jobLevel) {
        if (jobLevel == null || jobLevel.isBlank()) return List.of();
        String normalizedLevel = jobLevel.trim();
        if (!Set.of("初级", "中级", "高级").contains(normalizedLevel)) return List.of();
        return emergingJobClusterMapper.selectCurrentJobIdsByLevel(normalizedLevel).stream()
                .map(String::valueOf)
                .toList();
    }

    private Map<String, Object> nodeMap(Record r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", r.get("name").asString());
        m.put("category", r.get("category").asString());
        m.put("description", r.containsKey("description") ? r.get("description").asString() : "");
        m.put("symbolSize", r.get("symbolSize").asInt());
        return m;
    }

    private Map<String, Object> nodeMap(Record r, String id) {
        Map<String, Object> node = nodeMap(r);
        node.put("id", id);
        node.put("key", r.containsKey("key") ? r.get("key").asObject() : id);
        return node;
    }

    private List<String> parseStringList(String raw) {
        if (raw == null || raw.isBlank() || "[]".equals(raw.trim())) return new ArrayList<>();
        try {
            if (raw.trim().startsWith("[")) {
                return objectMapper.readValue(raw, new TypeReference<List<String>>() {}).stream()
                        .filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).toList();
            }
        } catch (Exception ignored) {
            // 非标准 JSON 时按常见分隔符兼容旧数据。
        }
        return Arrays.stream(raw.replace("[", "").replace("]", "").split("[,，;；、\\s]+"))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private String firstNonEmpty(String first, String fallback) {
        return first != null && !first.isBlank() ? first : valueOrEmpty(fallback);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private Map<String, Object> catMap(String name, String color) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("itemStyleColor", color);
        return m;
    }
}
