package org.iflytek.system.repository;

import org.iflytek.system.domain.graph.node.SkillNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 技能图谱 Repository
 *
 * @author ruoyi
 */
@Repository
public interface SkillNodeRepository extends Neo4jRepository<SkillNode, String> {

    /**
     * 查询技能的共现技能（学会A的人通常也会B）
     */
    @Query("""
        MATCH (s1:Skill {name: $skillName})<-[:REQUIRES]-(j:Job)-[:REQUIRES]->(s2:Skill)
        WHERE s1.name <> s2.name
        RETURN s2, COUNT(j) AS coOccurrence
        ORDER BY coOccurrence DESC
        LIMIT $limit
        """)
    List<SkillNode> findCoOccurringSkills(@Param("skillName") String skillName,
                                          @Param("limit") int limit);

    /**
     * 查询掌握某技能可以去做哪些岗位，以及这些岗位还需要什么技能
     */
    @Query("""
        MATCH (s:Skill {name: $skillName})<-[:REQUIRES]-(j:Job)-[:REQUIRES]->(other:Skill)
        WHERE other.name <> $skillName
        RETURN DISTINCT other.name AS name, other.category AS category, COUNT(*) AS count
        ORDER BY count DESC
        LIMIT $limit
        """)
    List<SkillNode> findComplementarySkills(@Param("skillName") String skillName,
                                            @Param("limit") int limit);
}
