package org.iflytek.web.controller.system;

import java.util.List;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.domain.*;
import org.iflytek.system.service.IGraphService;
import org.iflytek.system.service.IGraphRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

/**
 * 企业端 - 知识图谱Controller
 * 路由前缀: /enterprise/graph
 */
@RestController
@RequestMapping("/enterprise/graph")
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphEnterpriseController extends BaseController
{
    @Autowired
    private IGraphService graphService;

    @Autowired
    private IGraphRecommendationService recommendationService;

    /**
     * 获取行业洞察图谱（企业视角：行业→公司→岗位→技能）
     */
    @GetMapping("/insights")
    public AjaxResult getInsightsGraph()
    {
        GraphDataDTO data = graphService.getFullGraph(null, null);
        return success(data);
    }

    /**
     * 获取技能需求趋势
     */
    @GetMapping("/skill-trends")
    public AjaxResult getSkillTrends()
    {
        GraphStatisticsDTO stats = graphService.getGraphStatistics();
        return success(stats);
    }

    /**
     * 获取指定岗位的关联图谱
     */
    @GetMapping("/job/{positionName}")
    public AjaxResult getJobGraph(@PathVariable String positionName)
    {
        GraphNodeDTO node = graphService.getNodeDetail(positionName);
        return node != null ? success(node) : error("岗位不存在");
    }

    /**
     * 获取技能关联推荐
     */
    @GetMapping("/related-skills")
    public AjaxResult getRelatedSkills(
        @RequestParam String skillName,
        @RequestParam(defaultValue = "10") int limit)
    {
        List<String> skills = recommendationService.getRelatedSkills(skillName, limit);
        return success(skills);
    }
}
