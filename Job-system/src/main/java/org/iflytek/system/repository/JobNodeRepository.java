package org.iflytek.system.repository;

import org.iflytek.system.domain.graph.node.JobNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 岗位图谱 Repository
 *
 * @author ruoyi
 */
@Repository
public interface JobNodeRepository extends Neo4jRepository<JobNode, Long> {

    // ==================== 求职者端 ====================

    /**
     * 根据技能列表推荐岗位：找到需要这些技能的岗位，按匹配技能数量排序
     */
    @Query("""
        MATCH (j:Job)-[:REQUIRES]->(s:Skill)
        WHERE s.name IN $skillNames
        WITH j, COUNT(s) AS matchedSkills
        ORDER BY matchedSkills DESC
        LIMIT $limit
        RETURN j
        """)
    List<JobNode> recommendBySkills(@Param("skillNames") List<String> skillNames,
                                     @Param("limit") int limit);

    /**
     * 查询与某岗位技能最相似的岗位（协同过滤）
     */
    @Query("""
        MATCH (j:Job {id: $jobId})-[:REQUIRES]->(s:Skill)<-[:REQUIRES]-(other:Job)
        WHERE other.id <> $jobId
        WITH other, COUNT(s) AS sharedSkills
        ORDER BY sharedSkills DESC
        LIMIT $limit
        RETURN other
        """)
    List<JobNode> findSimilarJobs(@Param("jobId") Long jobId, @Param("limit") int limit);

    /**
     * 按公司名查询岗位
     */
    @Query("""
        MATCH (j:Job)-[:BELONGS_TO]->(c:Company {name: $companyName})
        RETURN j
        """)
    List<JobNode> findJobsByCompany(@Param("companyName") String companyName);

    /**
     * 按城市查询岗位
     */
    @Query("""
        MATCH (j:Job)-[:LOCATED_IN]->(c:City {name: $cityName})
        RETURN j
        ORDER BY j.publishDate DESC
        LIMIT $limit
        """)
    List<JobNode> findJobsByCity(@Param("cityName") String cityName, @Param("limit") int limit);
}
