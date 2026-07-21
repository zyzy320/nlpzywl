package org.iflytek.system.repository;

import org.iflytek.system.domain.graph.node.CityNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

/**
 * 城市图谱 Repository
 *
 * @author ruoyi
 */
@Repository
public interface CityNodeRepository extends Neo4jRepository<CityNode, String> {
}
