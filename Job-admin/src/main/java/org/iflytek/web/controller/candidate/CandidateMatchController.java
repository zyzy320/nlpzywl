package org.iflytek.web.controller.candidate;

import java.util.List;
import java.util.Map;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.service.candidate.CandidateMatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidate")
public class CandidateMatchController
{
    @Autowired private CandidateMatchService matchService;

    @PostMapping("/matches")
    public R<Map<String, Object>> compute(@RequestBody MatchRequest request)
    {
        try
        {
            return R.ok(matchService.compute(SecurityUtils.getUserId(), request.getResumeId(),
                request.getJobId(), request.getRegeneratePlan() == null || request.getRegeneratePlan()));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @GetMapping("/matches/{matchId}")
    public R<Map<String, Object>> get(@PathVariable Long matchId)
    {
        Map<String, Object> result = matchService.get(SecurityUtils.getUserId(), matchId);
        return result == null ? R.fail("匹配记录不存在") : R.ok(result);
    }

    @GetMapping("/matches/latest")
    public R<Map<String, Object>> latest(
        @RequestParam(required = false) Long resumeId,
        @RequestParam(required = false) Long jobId)
    {
        Map<String, Object> result = matchService.latest(SecurityUtils.getUserId(), resumeId, jobId);
        return R.ok(result);
    }

    @GetMapping("/matches/recommendations")
    public R<List<Map<String, Object>>> recommendations(
        @RequestParam Long resumeId,
        @RequestParam(defaultValue = "7") int limit)
    {
        try
        {
            return R.ok(matchService.recommendations(SecurityUtils.getUserId(), resumeId, limit));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @GetMapping("/matches/{matchId}/plan")
    public R<Map<String, Object>> plan(@PathVariable Long matchId)
    {
        Map<String, Object> result = matchService.getPlan(SecurityUtils.getUserId(), matchId);
        return result == null ? R.fail("学习计划不存在") : R.ok(result);
    }

    @GetMapping("/matches/{matchId}/stage-recommendations")
    public R<List<Map<String, Object>>> stageRecommendations(@PathVariable Long matchId,
        @RequestParam(defaultValue = "5") int limit)
    {
        return R.ok(matchService.stageRecommendations(SecurityUtils.getUserId(), matchId, limit));
    }

    @PutMapping("/learning-plan/items/{itemId}/status")
    public R<Map<String, Object>> updateItem(@PathVariable Long itemId,
        @RequestBody ProgressRequest request)
    {
        Map<String, Object> result = matchService.updateItem(SecurityUtils.getUserId(), itemId,
            request.getStatus(), request.getProgress());
        return result == null ? R.fail("学习任务不存在") : R.ok(result);
    }

    public static class MatchRequest
    {
        private Long resumeId;
        private Long jobId;
        private Boolean regeneratePlan;
        public Long getResumeId() { return resumeId; }
        public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }
        public Boolean getRegeneratePlan() { return regeneratePlan; }
        public void setRegeneratePlan(Boolean regeneratePlan) { this.regeneratePlan = regeneratePlan; }
    }

    public static class ProgressRequest
    {
        private String status;
        private Integer progress;
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Integer getProgress() { return progress; }
        public void setProgress(Integer progress) { this.progress = progress; }
    }
}
