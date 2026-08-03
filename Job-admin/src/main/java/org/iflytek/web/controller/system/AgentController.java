package org.iflytek.web.controller.system;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.agent.AgentOrchestrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 统一智能体入口：目录、任务执行与连续追问。 */
@RestController
@RequestMapping("/ai/agents")
public class AgentController extends BaseController
{
    @Autowired
    private AgentOrchestrationService agentService;

    @GetMapping
    public AjaxResult catalog()
    {
        return AjaxResult.success(agentService.catalog());
    }

    @PostMapping("/career-planner/run")
    public AjaxResult careerPlanner(@RequestBody Map<String, Object> request)
    {
        return execute(() -> agentService.runCareerPlanner(request));
    }

    @PostMapping("/recruitment-advisor/run")
    public AjaxResult recruitmentAdvisor(@RequestBody Map<String, Object> request)
    {
        return execute(() -> agentService.runRecruitmentAdvisor(request));
    }

    @PostMapping("/trend-research/run")
    public AjaxResult trendResearch(@RequestBody Map<String, Object> request)
    {
        return execute(() -> agentService.runTrendResearch(request));
    }

    @PostMapping("/{agentType}/chat")
    public AjaxResult chat(@PathVariable String agentType, @RequestBody Map<String, Object> request)
    {
        return execute(() -> agentService.chat(agentType, request));
    }

    private AjaxResult execute(AgentAction action)
    {
        try
        {
            return AjaxResult.success(action.run());
        }
        catch (IllegalArgumentException e)
        {
            return AjaxResult.error(e.getMessage());
        }
        catch (Exception e)
        {
            logger.error("智能体任务执行失败", e);
            return AjaxResult.error("智能体任务执行失败：" + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface AgentAction
    {
        Object run();
    }
}
