package org.iflytek.system.repository;

import org.iflytek.system.domain.graph.node.MajorNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

/**
 * 专业图谱 Repository
 *
 * @author ruoyi
 */
@Repository
public interface MajorNodeRepository extends Neo4jRepository<MajorNode, String> {
}
