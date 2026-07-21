package org.iflytek.system.service;

import java.util.List;
import org.iflytek.system.domain.GraphDataDTO;
import org.iflytek.system.domain.GraphNodeDTO;
import org.iflytek.system.domain.GraphStatisticsDTO;

/**
 * 知识图谱查询服务接口
 */
public interface IGraphService
{
    /**
     * 获取完整图谱数据
     */
    GraphDataDTO getFullGraph(List<String> categories, String industry);

    /**
     * 获取图谱统计信息
     */
    GraphStatisticsDTO getGraphStatistics();

    /**
     * 获取节点详情（含邻居节点）
     */
    GraphNodeDTO getNodeDetail(String nodeId);

    /**
     * 按类型获取节点列表
     */
    List<GraphNodeDTO> getNodesByCategory(String category);

    /**
     * 创建或更新节点
     */
    void saveNode(GraphNodeDTO node);

    /**
     * 删除节点
     */
    void deleteNode(String nodeId);

    /**
     * 创建关系
     */
    void createRelationship(String sourceId, String targetId, String type);
}
