package org.iflytek.web.controller.candidate;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.mapper.CandidateResumeMapper;

/**
 * 当前登录求职者的结构化简历查询。
 */
@RestController
@RequestMapping("/candidate/resume")
public class CandidateResumeController
{
    @Autowired
    private CandidateResumeMapper candidateResumeMapper;

    @GetMapping("/current")
    public R<CandidateResume> current()
    {
        return R.ok(candidateResumeMapper.selectDefaultByUserId(SecurityUtils.getUserId()));
    }

    @PostMapping
    public R<CandidateResume> create(@RequestBody CandidateResume resume)
    {
        resume.setUserId(SecurityUtils.getUserId());
        candidateResumeMapper.insert(resume);
        return R.ok(resume);
    }

    @GetMapping("/list")
    public R<List<CandidateResume>> list()
    {
        return R.ok(candidateResumeMapper.selectByUserId(SecurityUtils.getUserId()));
    }

    @GetMapping("/{id}")
    public R<CandidateResume> detail(@PathVariable Long id)
    {
        return R.ok(candidateResumeMapper.selectByIdAndUserId(id, SecurityUtils.getUserId()));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id)
    {
        candidateResumeMapper.deleteByIdAndUserId(id, SecurityUtils.getUserId());
        return R.ok();
    }
}
