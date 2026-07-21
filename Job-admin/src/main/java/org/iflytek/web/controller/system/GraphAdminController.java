package org.iflytek.web.controller.system;

import java.util.List;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.domain.*;
import org.iflytek.system.service.IGraphService;
import org.iflytek.system.service.IGraphSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员端 - 知识图谱管理Controller
 * 路由前缀: /system/graph
 */
@RestController
@RequestMapping("/system/graph")
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphAdminController extends BaseController
{
    @Autowired
    private IGraphService graphService;

    @Autowired
    private IGraphSyncService graphSyncService;

    /**
     * 获取完整图谱数据
     */
    @GetMapping("/full")
    public AjaxResult getFullGraph(
        @RequestParam(required = false) List<String> categories,
        @RequestParam(required = false) String industry)
    {
        GraphDataDTO data = graphService.getFullGraph(categories, industry);
        return success(data);
    }

    /**
     * 获取图谱统计信息
     */
    @GetMapping("/statistics")
    public AjaxResult getStatistics()
    {
        GraphStatisticsDTO stats = graphService.getGraphStatistics();
        return success(stats);
    }

    /**
     * 获取节点详情
     */
    @GetMapping("/node/{id}")
    public AjaxResult getNodeDetail(@PathVariable String id)
    {
        GraphNodeDTO node = graphService.getNodeDetail(id);
        return node != null ? success(node) : error("节点不存在");
    }

    /**
     * 创建/更新节点
     */
    @PostMapping("/node")
    @PreAuthorize("@ss.hasPermi('system:graph:edit')")
    public AjaxResult saveNode(@RequestBody GraphNodeDTO node)
    {
        graphService.saveNode(node);
        return success();
    }

    /**
     * 删除节点
     */
    @DeleteMapping("/node/{id}")
    @PreAuthorize("@ss.hasPermi('system:graph:edit')")
    public AjaxResult deleteNode(@PathVariable String id)
    {
        graphService.deleteNode(id);
        return success();
    }

    /**
     * 创建关系
     */
    @PostMapping("/edge")
    @PreAuthorize("@ss.hasPermi('system:graph:edit')")
    public AjaxResult createEdge(
        @RequestParam String sourceId,
        @RequestParam String targetId,
        @RequestParam(defaultValue = "RELATED_TO") String type)
    {
        graphService.createRelationship(sourceId, targetId, type);
        return success();
    }

    /**
     * 触发数据同步
     */
    @PostMapping("/sync")
    @PreAuthorize("@ss.hasPermi('system:graph:edit')")
    public AjaxResult triggerSync()
    {
        int count = graphSyncService.syncAllFromMySQL();
        return success("同步完成，共" + count + "条");
    }

    /**
     * 获取同步状态
     */
    @GetMapping("/sync/status")
    public AjaxResult getSyncStatus()
    {
        String status = graphSyncService.getSyncStatus();
        return success(status);
    }

    /**
     * 清空图谱数据
     */
    @PostMapping("/sync/clear")
    @PreAuthorize("@ss.hasPermi('system:graph:edit')")
    public AjaxResult clearGraph()
    {
        graphSyncService.clearGraph();
        return success("图谱数据已清空");
    }
}
