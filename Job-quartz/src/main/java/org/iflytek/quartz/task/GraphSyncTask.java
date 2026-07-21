package org.iflytek.quartz.task;

import org.iflytek.system.service.IGraphSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 知识图谱数据同步定时任务
 * 在Quartz管理界面配置调用目标: graphSyncTask.syncGraphFromMySQL()
 */
@Component("graphSyncTask")
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphSyncTask
{
    private static final Logger log = LoggerFactory.getLogger(GraphSyncTask.class);

    @Autowired(required = false)
    private IGraphSyncService graphSyncService;

    /**
     * 全量同步MySQL数据到Neo4j
     */
    public void syncGraphFromMySQL()
    {
        if (graphSyncService == null)
        {
            log.warn("Neo4j未启用，跳过同步");
            return;
        }
        log.info("定时任务: 开始同步知识图谱数据...");
        int count = graphSyncService.syncAllFromMySQL();
        log.info("定时任务: 同步完成, 共{}条", count);
    }

    /**
     * 增量同步
     */
    public void syncGraphIncremental()
    {
        if (graphSyncService == null)
        {
            log.warn("Neo4j未启用，跳过同步");
            return;
        }
        log.info("定时任务: 开始增量同步...");
        int count = graphSyncService.syncPositions();
        log.info("定时任务: 增量同步完成, 共{}条", count);
    }
}
