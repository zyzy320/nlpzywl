package org.iflytek.system.service.impl;

import java.util.*;
import org.iflytek.system.domain.LearningPathDTO;
import org.iflytek.system.domain.SkillMatchDTO;
import org.iflytek.system.service.IGraphRecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphRecommendationServiceImpl implements IGraphRecommendationService
{
    private static final Logger log = LoggerFactory.getLogger(GraphRecommendationServiceImpl.class);
    private static final int MAX_POSITIONS = 100;

    @Autowired
    private Neo4jClient neo4jClient;

    @Override
    public List<SkillMatchDTO> getJobMatching(List<String> userSkills)
    {
        List<SkillMatchDTO> results = new ArrayList<>();
        if (userSkills == null || userSkills.isEmpty()) return results;

        // 查询所有岗位及其所需技能
        String query = "MATCH (p:Position)-[:REQUIRES]->(s:Skill) RETURN p.name as position, collect(s.name) as skills LIMIT $limit";
        var queryResult = neo4jClient.query(query)
            .bind(MAX_POSITIONS).to("limit").fetch().all();

        for (var record : queryResult)
        {
            String positionName = Objects.toString(record.get("position"), "");
            @SuppressWarnings("unchecked")
            List<String> positionSkills = (List<String>) record.get("skills");

            if (positionName.isEmpty() || positionSkills == null) continue;

            // 计算匹配的技能和缺失的技能
            List<String> matched = new ArrayList<>(userSkills);
            matched.retainAll(positionSkills);

            List<String> missing = new ArrayList<>(positionSkills);
            missing.removeAll(userSkills);

            double matchScore = positionSkills.isEmpty() ? 0 :
                (double) matched.size() / positionSkills.size() * 100;

            SkillMatchDTO dto = new SkillMatchDTO();
            dto.setPositionName(positionName);
            dto.setMatchScore(Math.round(matchScore * 10.0) / 10.0);
            dto.setMatchedSkills(matched);
            dto.setMissingSkills(missing);
            results.add(dto);
        }

        // 按匹配度降序排列
        results.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        return results;
    }

    @Override
    public List<String> getGapAnalysis(List<String> userSkills, String positionName)
    {
        List<String> gaps = new ArrayList<>();
        if (userSkills == null || positionName == null) return gaps;

        String query = "MATCH (p:Position {name: $name})-[:REQUIRES]->(s:Skill) RETURN collect(s.name) as skills";
        var result = neo4jClient.query(query)
            .bind(positionName).to("name")
            .fetch().one();

        if (result.isEmpty()) return gaps;

        @SuppressWarnings("unchecked")
        List<String> requiredSkills = (List<String>) result.get().get("skills");
        if (requiredSkills != null)
        {
            for (String skill : requiredSkills)
            {
                if (!userSkills.contains(skill))
                {
                    gaps.add(skill);
                }
            }
        }
        return gaps;
    }

    @Override
    public LearningPathDTO getLearningPath(List<String> userSkills, String targetPositionName)
    {
        LearningPathDTO path = new LearningPathDTO();
        path.setTargetPosition(targetPositionName);

        List<LearningPathDTO.LearningStepDTO> steps = new ArrayList<>();

        // 获取目标岗位所需技能
        List<String> missingSkills = getGapAnalysis(userSkills, targetPositionName);

        int order = 1;
        for (String skill : missingSkills)
        {
            LearningPathDTO.LearningStepDTO step = new LearningPathDTO.LearningStepDTO();
            step.setOrder(order++);
            step.setSkillName(skill);
            step.setAction("learn");
            steps.add(step);
        }

        path.setSteps(steps);
        path.setEstimatedHours(missingSkills.size() * 40); // 每项技能估计40小时
        return path;
    }

    @Override
    public List<String> getRelatedSkills(String skillName, int limit)
    {
        List<String> related = new ArrayList<>();
        // 查找与给定技能有共同岗位关系的其他技能
        String query = """
            MATCH (s1:Skill {name: $skillName})<-[:REQUIRES]-(p:Position)-[:REQUIRES]->(s2:Skill)
            WHERE s2.name <> $skillName
            RETURN s2.name as skill, count(p) as coOccurrence
            ORDER BY coOccurrence DESC
            LIMIT $limit
            """;

        var results = neo4jClient.query(query)
            .bind(skillName).to("skillName")
            .bind(limit).to("limit")
            .fetch().all();

        for (var record : results)
        {
            related.add(Objects.toString(record.get("skill"), ""));
        }
        return related;
    }
}