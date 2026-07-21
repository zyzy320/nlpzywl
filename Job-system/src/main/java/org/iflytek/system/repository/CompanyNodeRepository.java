package org.iflytek.system.repository;

import org.iflytek.system.domain.graph.node.CompanyNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

/**
 * 公司图谱 Repository
 *
 * @author ruoyi
 */
@Repository
public interface CompanyNodeRepository extends Neo4jRepository<CompanyNode, String> {
}
