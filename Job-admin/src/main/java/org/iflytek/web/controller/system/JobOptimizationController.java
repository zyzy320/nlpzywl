package org.iflytek.web.controller.system;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.domain.GenerateOptimizedJobRequest;
import org.iflytek.system.domain.SaveOptimizedVersionRequest;
import org.iflytek.system.service.enterprise.JobOptimizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 企业端 - 岗位智能优化接口
 * 提供可优化岗位列表、AI 生成优化内容、保存优化版本。
 *
 * 注意：暂不要求权限校验（与 EnterpriseInsightsController 保持一致，由前端路由守卫控制）。
 * 如需强制登录，可添加 @PreAuthorize("@ss.hasPermi('enterprise:jobOptimization:list')")
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/enterprise/job-optimization")
public class JobOptimizationController extends BaseController
{
    @Autowired
    private JobOptimizationService jobOptimizationService;

    /**
     * 获取可优化的岗位列表（企业已有岗位）
     * GET /enterprise/job-optimization/jobs
     */
    @GetMapping("/jobs")
    public AjaxResult listOptimizableJobs()
    {
        try
        {
            return AjaxResult.success(jobOptimizationService.listOptimizableJobs());
        }
        catch (Exception e)
        {
            logger.error("获取可优化岗位失败", e);
            return AjaxResult.error("获取可优化岗位失败：" + e.getMessage());
        }
    }

    /**
     * AI 生成优化后的岗位内容
     * POST /enterprise/job-optimization/generate
     * 请求体：{ mode, jobId, originJob, requirement, newJob }
     * 未配置大模型 Key 时自动使用内置规则生成，接口始终可用
     */
    @PostMapping("/generate")
    public AjaxResult generateOptimizedJob(@RequestBody GenerateOptimizedJobRequest request)
    {
        try
        {
            return AjaxResult.success(jobOptimizationService.generateOptimizedJob(request));
        }
        catch (Exception e)
        {
            logger.error("生成优化岗位失败", e);
            return AjaxResult.error("生成优化岗位失败：" + e.getMessage());
        }
    }

    /**
     * 保存优化结果为新版本
     * POST /enterprise/job-optimization/save
     * 请求体：{ jobId, name, mode, requirement, originJob, content }
     */
    @PostMapping("/save")
    public AjaxResult saveOptimizedVersion(@RequestBody SaveOptimizedVersionRequest request)
    {
        try
        {
            Long versionId = jobOptimizationService.saveOptimizedVersion(request);
            Map<String, Object> data = new HashMap<>();
            data.put("success", true);
            data.put("versionId", versionId);
            return AjaxResult.success(data);
        }
        catch (Exception e)
        {
            logger.error("保存优化版本失败", e);
            return AjaxResult.error("保存优化版本失败：" + e.getMessage());
        }
    }
}
