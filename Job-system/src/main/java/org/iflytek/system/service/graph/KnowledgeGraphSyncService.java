package org.iflytek.system.service.graph;

import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.domain.graph.node.*;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱同步服务
 * 负责将 MySQL 中的新兴岗位聚合数据（emerging_job_cluster + emerging_job_evidence）
 * 抽取、清洗并写入 Neo4j 图数据库。
 *
 * <p>数据流向：
 * <pre>
 * MySQL (emerging_job_cluster/emerging_job_evidence) → 抽取 → 清洗 → Neo4j 图谱节点 + 关系
 * </pre>
 *
 * @author ruoyi
 */
@Service
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class KnowledgeGraphSyncService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeGraphSyncService.class);

    @Autowired
    private EmergingJobClusterMapper emergingJobClusterMapper;

    @Autowired
    private JobNodeRepository jobNodeRepository;

    @Autowired
    private SkillNodeRepository skillNodeRepository;

    @Autowired
    private CompanyNodeRepository companyNodeRepository;

    @Autowired
    private CityNodeRepository cityNodeRepository;

    // ==================== 核心同步方法 ====================

    /**
     * 全量同步：将 MySQL 所有岗位数据导入 Neo4j 图谱
     *
     * @return 同步统计信息
     */
    @Transactional
    public Map<String, Object> fullSync() {
        long startTime = System.currentTimeMillis();
        Map<String, Object> stats = new LinkedHashMap<>();

        log.info("[图谱同步] 开始全量同步...");

        // 1. 从 MySQL 读取全部岗位
        List<JobPosition> allPositions = emergingJobClusterMapper.selectCurrentClusterList();
        stats.put("mysqlTotal", allPositions.size());

        // 2. 过滤有效数据（排除停用、无标题、无标签、低质量岗位）
        List<JobPosition> validPositions = allPositions.stream()
                .filter(p -> p.getTitle() != null && !p.getTitle().isBlank())
                .filter(p -> p.getTags() != null && !p.getTags().isBlank()
                        && !"[]".equals(p.getTags().trim())) // tags 空数组排除
                .filter(p -> p.getEmergingScore() == null || p.getEmergingScore() >= 50) // 新兴分≥50
                .collect(Collectors.toList());
        stats.put("validCount", validPositions.size());

        // 3. 逐岗位写入 Neo4j
        int skillCount = 0;
        int companyCount = 0;
        int cityCount = 0;

        for (JobPosition pos : validPositions) {
            try {
                // 3.1 创建/合并公司节点
                if (pos.getCompany() != null && !pos.getCompany().isBlank()) {
                    CompanyNode company = new CompanyNode(pos.getCompany().trim(),
                            truncate(pos.getCompanyIntro(), 500));
                    companyNodeRepository.save(company);
                    companyCount++;
                }

                // 3.2 创建/合并城市节点
                if (pos.getLocation() != null && !pos.getLocation().isBlank()) {
                    String location = extractCity(pos.getLocation());
                    CityNode city = new CityNode(location);
                    cityNodeRepository.save(city);
                    cityCount++;
                }

                // 3.3 创建/合并技能节点
                Set<SkillNode> skillNodes = extractSkills(pos);
                for (SkillNode skill : skillNodes) {
                    skillNodeRepository.save(skill);
                    skillCount++;
                }

                // 3.4 创建岗位节点（带关系）
                JobNode jobNode = toJobNode(pos, skillNodes);
                jobNodeRepository.save(jobNode);

            } catch (Exception e) {
                log.error("[图谱同步] 岗位ID={} 同步失败: {}", pos.getId(), e.getMessage(), e);
            }
        }

        long elapsed = System.currentTimeMillis() - startTime;
        stats.put("syncedJobs", validPositions.size());
        stats.put("syncedSkills", skillCount);
        stats.put("syncedCompanies", companyCount);
        stats.put("syncedCities", cityCount);
        stats.put("elapsedMs", elapsed);
        stats.put("success", true);

        log.info("[图谱同步] 完成! 耗时{}ms | 岗位:{}, 技能:{}, 公司:{}, 城市:{}",
                elapsed, validPositions.size(), skillCount, companyCount, cityCount);

        return stats;
    }

    /**
     * 增量同步：单个岗位更新后同步到 Neo4j
     */
    @Transactional
    public void syncSingleJob(Long jobId) {
        JobPosition pos = emergingJobClusterMapper.selectCurrentClusterById(jobId);
        if (pos == null || pos.getTitle() == null || pos.getTitle().isBlank()) {
            log.warn("[图谱同步] 岗位ID={} 数据无效，跳过", jobId);
            return;
        }

        // 合并公司 + 城市 + 技能
        if (pos.getCompany() != null && !pos.getCompany().isBlank()) {
            companyNodeRepository.save(new CompanyNode(pos.getCompany().trim(),
                    truncate(pos.getCompanyIntro(), 500)));
        }
        if (pos.getLocation() != null && !pos.getLocation().isBlank()) {
            cityNodeRepository.save(new CityNode(extractCity(pos.getLocation())));
        }
        Set<SkillNode> skills = extractSkills(pos);
        skills.forEach(skillNodeRepository::save);

        // 保存岗位节点
        jobNodeRepository.save(toJobNode(pos, skills));
        log.info("[图谱同步] 岗位ID={} 已同步到图谱", jobId);
    }

    /**
     * 从图谱中删除单个岗位
     */
    @Transactional
    public void deleteJobFromGraph(Long jobId) {
        jobNodeRepository.deleteById(jobId);
        log.info("[图谱同步] 岗位ID={} 已从图谱删除", jobId);
    }

    /**
     * 清空全部图谱数据（危险操作）
     */
    @Transactional
    public void clearGraph() {
        jobNodeRepository.deleteAll();
        skillNodeRepository.deleteAll();
        companyNodeRepository.deleteAll();
        cityNodeRepository.deleteAll();
        log.warn("[图谱同步] 图谱数据已全部清空!");
    }

    // ==================== 私有方法 ====================

    /**
     * 将 JobPosition 转为图节点
     */
    private JobNode toJobNode(JobPosition pos, Set<SkillNode> skills) {
        JobNode node = new JobNode();
        node.setId(pos.getId());
        node.setTitle(pos.getTitle());
        node.setSalary(pos.getSalary());
        node.setPublishDate(pos.getPublishDate());
        node.setSource(pos.getSource());
        node.setIntroduction(truncate(pos.getIntroduction(), 300));
        node.setJdSummary(truncate(pos.getJd(), 500));
        node.setStatus(pos.getStatus());

        // 设置关系
        if (pos.getCompany() != null && !pos.getCompany().isBlank()) {
            node.setCompany(new CompanyNode(pos.getCompany().trim()));
        }
        if (pos.getLocation() != null && !pos.getLocation().isBlank()) {
            node.setCity(new CityNode(extractCity(pos.getLocation())));
        }
        node.setSkills(skills);

        return node;
    }

    /**
     * 从岗位的 tags 字段中提取技能列表
     * tags 格式: ["Java","Spring"] 或 "Java,Spring"
     */
    private Set<SkillNode> extractSkills(JobPosition pos) {
        Set<SkillNode> skills = new HashSet<>();
        String tags = pos.getTags();
        if (tags == null || tags.isBlank() || "[]".equals(tags.trim())) {
            return skills;
        }

        String[] items;
        // JSON 数组格式: ["Java","Spring"]
        if (tags.startsWith("[")) {
            items = tags.replaceAll("[\\[\\]\"]", "").split(",");
        } else {
            // 逗号分隔
            items = tags.split("[,，;；、\\s]+");
        }
        for (String item : items) {
            String name = item.trim();
            if (name.isEmpty() || name.length() > 100) continue;
            // emerging_job_cluster.required_skills 可能混入"任职要求长文本"，过滤掉非技能标签
            if (!isRealSkillTag(name)) continue;

            SkillNode skill = new SkillNode(name);
            skill.setCategory(categorizeSkill(name));
            skills.add(skill);
        }
        return skills;
    }

    /**
     * 判断是否为真正的技能短标签。
     * emerging_job_cluster.required_skills 可能混入"任职要求长文本"
     * （如 "1. 3年以上Linux/QNX平台下的C/C++开发经验"），需要过滤，避免图谱出现脏技能节点。
     */
    private boolean isRealSkillTag(String t) {
        if (t == null) return false;
        String s = t.trim();
        if (s.isEmpty()) return false;
        if (s.length() > 18) return false;                                   // 标签不超过 18 字
        if (s.matches("^\\d+[.、)）:：].*")) return false;                    // 开头是"1./2./一、"这种序号
        if (s.contains("。") || s.contains("；") || s.contains(";")
                || (s.contains("，") && s.length() > 10)) return false;       // 含完整句子标点
        if (s.contains("以上") || s.contains("经验") || s.contains("学历")
                || s.contains("专业") || s.contains("优先") || s.contains("熟悉")
                || s.contains("掌握") || s.contains("了解") || s.contains("负责")) {
            return s.length() <= 8;                                          // 带这些关键词的多半是任职要求
        }
        return true;
    }

    /**
     * 技能自动分类（启发式规则，后续可接入 NLP 模型）
     */
    private String categorizeSkill(String skillName) {
        String s = skillName.toLowerCase();

        // 编程语言
        if (s.matches(".*(java|python|go|rust|c\\+\\+|c#|javascript|typescript|php|ruby|scala|kotlin|swift).*")) {
            return "编程语言";
        }
        // 数据库
        if (s.matches(".*(mysql|redis|mongodb|postgresql|oracle|sql|elasticsearch|doris|clickhouse|hbase).*")) {
            return "数据库";
        }
        // 框架
        if (s.matches(".*(spring|mybatis|dubbo|kafka|rabbitmq|nginx|docker|kubernetes|hadoop|spark|flink|vue|react|node).*")) {
            return "框架与中间件";
        }
        // 工具
        if (s.matches(".*(git|jenkins|gitlab|linux|shell|maven|gradle|idea|vscode).*")) {
            return "开发工具";
        }
        // AI/数据
        if (s.matches(".*(机器学习|深度学习|nlp|cv|tensorflow|pytorch|hadoop|spark|flink|数据).*")) {
            return "AI与数据科学";
        }
        // 软技能
        if (s.matches(".*(沟通|团队协作|项目管理|领导力|英语|文档|需求分析).*")) {
            return "软技能";
        }

        return "其他";
    }

    /**
     * 从详细地址中提取城市名
     */
    private String extractCity(String location) {
        // 去掉"市"后缀，取第一部分
        return location.replace("市", "").split("[-—·\\s区县]")[0].trim();
    }

    /**
     * 字符串截断
     */
    private String truncate(String text, int maxLen) {
        if (text == null) return null;
        return text.length() <= maxLen ? text : text.substring(0, maxLen);
    }
}
