package org.iflytek.system.service;

/**
 * 知识图谱数据同步服务接口
 * 负责从MySQL同步数据到Neo4j
 */
public interface IGraphSyncService
{
    /**
     * 全量同步：从MySQL同步所有岗位数据到Neo4j
     */
    int syncAllFromMySQL();

    /**
     * 增量同步：同步最近更新的岗位数据
     */
    int syncPositions();

    /**
     * 同步单个岗位到Neo4j
     */
    void syncSinglePosition(Long positionId);

    /**
     * 清空所有图谱数据
     */
    void clearGraph();

    /**
     * 获取同步状态
     */
    String getSyncStatus();
}
