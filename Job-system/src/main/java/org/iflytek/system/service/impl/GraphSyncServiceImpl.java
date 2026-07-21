package org.iflytek.system.service.impl;

import java.util.*;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.JobPositionMapper;
import org.iflytek.system.service.IGraphSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

/**
 * 知识图谱数据同步服务实现
 * 从MySQL job_position表同步数据到Neo4j
 */
@Service
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GraphSyncServiceImpl implements IGraphSyncService
{
    private static final Logger log = LoggerFactory.getLogger(GraphSyncServiceImpl.class);

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private Neo4jClient neo4jClient;

    /** 上次同步时间 */
    private Date lastSyncTime;

    @Override
    public int syncAllFromMySQL()
    {
        log.info("开始全量同步MySQL数据到Neo4j...");
        List<JobPosition> positions = jobPositionMapper.selectJobPositionList(new JobPosition());
        if (positions == null || positions.isEmpty())
        {
            log.warn("MySQL中无岗位数据可同步");
            return 0;
        }

        int count = 0;
        for (JobPosition job : positions)
        {
            try
            {
                syncSinglePositionInternal(job);
                count++;
            }
            catch (Exception e)
            {
                log.error("同步岗位[{}]失败: {}", job.getTitle(), e.getMessage());
            }
        }

        lastSyncTime = new Date();
        log.info("全量同步完成，共同步{}条岗位数据", count);
        return count;
    }

    @Override
    public int syncPositions()
    {
        log.info("开始增量同步...");
        List<JobPosition> positions = jobPositionMapper.selectJobPositionList(new JobPosition());
        if (positions == null || positions.isEmpty())
        {
            return 0;
        }

        int count = 0;
        for (JobPosition job : positions)
        {
            try
            {
                syncSinglePositionInternal(job);
                count++;
            }
            catch (Exception e)
            {
                log.error("增量同步岗位[{}]失败: {}", job.getTitle(), e.getMessage());
            }
        }

        lastSyncTime = new Date();
        log.info("增量同步完成，同步{}条", count);
        return count;
    }

    @Override
    public void syncSinglePosition(Long positionId)
    {
        JobPosition job = jobPositionMapper.selectJobPositionById(positionId);
        if (job != null)
        {
            syncSinglePositionInternal(job);
        }
    }

    /**
     * 内部同步方法：将单个岗位数据写入Neo4j
     */
    private void syncSinglePositionInternal(JobPosition job)
    {
        // 1. 创建/更新岗位节点 (Position)
        neo4jClient.query("""
            MERGE (p:Position {name: $name})
            SET p.mysqlRefId = $mysqlRefId,
                p.company = $company,
                p.location = $location,
                p.salary = $salary,
                p.source = $source,
                p.status = $status,
                p.updatedAt = datetime()
            RETURN p
            """)
            .bind(job.getTitle()).to("name")
            .bind(job.getId()).to("mysqlRefId")
            .bind(job.getCompany() != null ? job.getCompany() : "未知公司").to("company")
            .bind(job.getLocation() != null ? job.getLocation() : "").to("location")
            .bind(job.getSalary() != null ? job.getSalary() : "").to("salary")
            .bind(job.getSource() != null ? job.getSource() : "").to("source")
            .bind(job.getStatus() != null ? job.getStatus() : "").to("status")
            .run();

        // 2. 创建/更新公司节点 (Company) 并建立关系
        if (job.getCompany() != null && !job.getCompany().isEmpty())
        {
            neo4jClient.query("""
                MERGE (c:Company {name: $name})
                WITH c
                MATCH (p:Position {name: $positionName})
                MERGE (c)-[:HIRES]->(p)
                """)
                .bind(job.getCompany()).to("name")
                .bind(job.getTitle()).to("positionName")
                .run();
        }

        // 3. 解析技能标签(tags字段)，创建Skill节点和REQUIRES关系
        if (job.getTags() != null && !job.getTags().isEmpty())
        {
            String[] skills = job.getTags().split("[,，]");
            for (String skill : skills)
            {
                String skillName = skill.trim();
                if (skillName.isEmpty()) continue;

                neo4jClient.query("""
                    MERGE (s:Skill {name: $skillName})
                    WITH s
                    MATCH (p:Position {name: $positionName})
                    MERGE (p)-[:REQUIRES]->(s)
                    """)
                    .bind(skillName).to("skillName")
                    .bind(job.getTitle()).to("positionName")
                    .run();
            }
        }
    }

    @Override
    public void clearGraph()
    {
        log.warn("清空所有图谱数据...");
        neo4jClient.query("MATCH (n) DETACH DELETE n").run();
        log.info("图谱数据已清空");
    }

    @Override
    @SuppressWarnings("unchecked")
    public String getSyncStatus()
    {
        var nodeResult = (Map<String, Object>) neo4jClient
                .query("MATCH (n) RETURN count(n) as cnt")
                .fetchAs(Map.class).one().orElse(Map.of("cnt", 0L));

        var relResult = (Map<String, Object>) neo4jClient
                .query("MATCH ()-[r]->() RETURN count(r) as cnt")
                .fetchAs(Map.class).one().orElse(Map.of("cnt", 0L));

        long nodes = ((Number) nodeResult.get("cnt")).longValue();
        long rels = ((Number) relResult.get("cnt")).longValue();

        return String.format("Neo4j节点数: %d, 关系数: %d, 上次同步: %s",
            nodes, rels, lastSyncTime != null ? lastSyncTime.toString() : "从未同步");
    }
}
