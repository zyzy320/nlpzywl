package org.iflytek.web.controller.system;

import java.util.List;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.domain.*;
import org.iflytek.system.service.IGraphRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

/**
 * 求职者端 - 知识图谱Controller
 * 路由前缀: /candidate/graph
 */
@RestController
@RequestMapping("/candidate/graph")
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true")
public class GraphCandidateController extends BaseController
{
    @Autowired
    private IGraphRecommendationService recommendationService;

    /**
     * 人岗匹配：传入用户技能列表，返回匹配的岗位
     */
    @PostMapping("/job-matching")
    public AjaxResult getJobMatching(@RequestBody List<String> userSkills)
    {
        List<SkillMatchDTO> matches = recommendationService.getJobMatching(userSkills);
        return success(matches);
    }

    /**
     * 差距分析：用户技能 vs 目标岗位要求
     */
    @GetMapping("/gap-analysis")
    public AjaxResult getGapAnalysis(
        @RequestParam List<String> userSkills,
        @RequestParam String targetPositionName)
    {
        List<String> gaps = recommendationService.getGapAnalysis(userSkills, targetPositionName);
        return success(gaps);
    }

    /**
     * 学习路径推荐
     */
    @GetMapping("/learning-path")
    public AjaxResult getLearningPath(
        @RequestParam List<String> userSkills,
        @RequestParam String targetPositionName)
    {
        LearningPathDTO path = recommendationService.getLearningPath(userSkills, targetPositionName);
        return success(path);
    }
}
