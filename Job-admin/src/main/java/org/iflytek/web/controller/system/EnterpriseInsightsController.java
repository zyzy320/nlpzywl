package org.iflytek.web.controller.system;

import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.enterprise.EnterpriseInsightsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 企业端-岗位洞察控制器
 * 为前端 views/enterprise/insights/ 提供真实 MySQL 数据
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/enterprise/insights")
public class EnterpriseInsightsController {

    @Autowired
    private EnterpriseInsightsService insightsService;

    /** 行业分类列表 */
    @GetMapping("/industries")
    public AjaxResult industries() {
        return AjaxResult.success(insightsService.getIndustryCategories());
    }

    /** 趋势洞察 */
    @GetMapping("/trends")
    public AjaxResult trends() {
        return AjaxResult.success(insightsService.getTrendInsights());
    }

    /** 新兴岗位列表 */
    @GetMapping("/emerging")
    public AjaxResult emerging() {
        return AjaxResult.success(insightsService.getEmergingJobs());
    }

    /** 单个岗位详情 */
    @GetMapping("/emerging/{id}")
    public AjaxResult emergingDetail(@PathVariable Long id) {
        return AjaxResult.success(insightsService.getEmergingJobDetail(id));
    }

    /** 岗位关联图谱 */
    @GetMapping("/emerging/{id}/graph")
    public AjaxResult emergingGraph(@PathVariable Long id) {
        return AjaxResult.success(insightsService.getEmergingJobGraph(id));
    }

    /** 技能词云 */
    @GetMapping("/skill-wordcloud")
    public AjaxResult skillWordCloud() {
        return AjaxResult.success(insightsService.getSkillWordCloud());
    }
}
