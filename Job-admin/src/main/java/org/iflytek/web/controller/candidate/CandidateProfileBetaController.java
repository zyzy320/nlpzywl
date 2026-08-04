package org.iflytek.web.controller.candidate;

import java.util.List;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Overview;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Recommendation;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillEvidence;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillPage;
import org.iflytek.system.domain.vo.profilebeta.ProfileScope;
import org.iflytek.system.service.candidate.CandidateProfileBetaMatchService;
import org.iflytek.system.service.candidate.CandidateProfileBetaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 与正式个人画像隔离的测试版接口。
 */
@RestController
@RequestMapping("/candidate/profile-beta")
public class CandidateProfileBetaController
{
    @Autowired private CandidateProfileBetaService profileService;
    @Autowired private CandidateProfileBetaMatchService matchService;

    @GetMapping("/overview")
    public R<Overview> overview(
        @RequestParam(defaultValue = "SINGLE") String scope,
        @RequestParam(required = false) Long resumeId)
    {
        try
        {
            return R.ok(profileService.overview(SecurityUtils.getUserId(), ProfileScope.from(scope), resumeId));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @GetMapping("/skills")
    public R<SkillPage> skills(
        @RequestParam(defaultValue = "SINGLE") String scope,
        @RequestParam(required = false) Long resumeId,
        @RequestParam(defaultValue = "全部") String category,
        @RequestParam(defaultValue = "1") int pageNum,
        @RequestParam(defaultValue = "5") int pageSize)
    {
        try
        {
            return R.ok(profileService.skills(SecurityUtils.getUserId(), ProfileScope.from(scope), resumeId,
                category, pageNum, pageSize));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @GetMapping("/skills/evidence")
    public R<SkillEvidence> evidence(
        @RequestParam(defaultValue = "SINGLE") String scope,
        @RequestParam(required = false) Long resumeId,
        @RequestParam String skillKey)
    {
        try
        {
            return R.ok(profileService.evidence(SecurityUtils.getUserId(), ProfileScope.from(scope), resumeId, skillKey));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @GetMapping("/recommendations")
    public R<List<Recommendation>> recommendations(
        @RequestParam(defaultValue = "SINGLE") String scope,
        @RequestParam(required = false) Long resumeId,
        @RequestParam(defaultValue = "100") int limit)
    {
        try
        {
            return R.ok(matchService.recommendations(SecurityUtils.getUserId(), ProfileScope.from(scope), resumeId, limit));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }

    @PostMapping("/refresh")
    public R<Overview> refresh(
        @RequestParam(defaultValue = "SINGLE") String scope,
        @RequestParam(required = false) Long resumeId)
    {
        try
        {
            return R.ok(profileService.overview(SecurityUtils.getUserId(), ProfileScope.from(scope), resumeId));
        }
        catch (IllegalArgumentException exception)
        {
            return R.fail(exception.getMessage());
        }
    }
}
