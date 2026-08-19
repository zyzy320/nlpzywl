package org.iflytek.web.controller.candidate;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.iflytek.common.annotation.Anonymous;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.R;
import org.iflytek.system.domain.vo.evolution.JobEvolutionDataVO;
import org.iflytek.system.domain.vo.evolution.PositionCategoryEvolutionVO;
import org.iflytek.system.domain.vo.evolution.PositionEvolutionSummaryVO;
import org.iflytek.system.domain.vo.evolution.SkillEvolutionDetailVO;
import org.iflytek.system.service.candidate.IJobEvolutionService;

@RestController
@RequestMapping("/candidate/job-evolution")
public class CandidateJobEvolutionController extends BaseController {

    @Autowired
    private IJobEvolutionService jobEvolutionService;

    @GetMapping("/jobs")
    @Anonymous
    public R<List<JobEvolutionDataVO>> listJobs() {
        return R.ok(jobEvolutionService.listJobOptions());
    }

    @GetMapping("/detail")
    @Anonymous
    public R<JobEvolutionDataVO> getDetail(
            @RequestParam(required = false) String standardPositionName,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        return R.ok(jobEvolutionService.getJobEvolutionDetail(standardPositionName, startYear, endYear));
    }

    @GetMapping("/summary")
    @Anonymous
    public R<List<PositionEvolutionSummaryVO>> listSummary(
            @RequestParam(required = false) String standardPositionName,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        return R.ok(jobEvolutionService.listEvolutionSummaries(standardPositionName, startYear, endYear));
    }

    @GetMapping("/skills")
    @Anonymous
    public R<List<SkillEvolutionDetailVO>> listSkills(
            @RequestParam(required = false) String standardPositionName,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        return R.ok(jobEvolutionService.listSkillEvolutionDetails(standardPositionName, startYear, endYear));
    }

    @GetMapping("/categories")
    @Anonymous
    public R<List<PositionCategoryEvolutionVO>> listCategories(
            @RequestParam(required = false) String standardPositionName,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        return R.ok(jobEvolutionService.listCategoryEvolution(standardPositionName, startYear, endYear));
    }

    @PostMapping("/refresh")
    @Anonymous
    public R<Void> refreshCache() {
        jobEvolutionService.refreshCache();
        return R.ok();
    }
}