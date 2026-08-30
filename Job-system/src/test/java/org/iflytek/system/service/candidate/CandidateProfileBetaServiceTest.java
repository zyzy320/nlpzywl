package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Overview;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillPage;
import org.iflytek.system.domain.vo.profilebeta.ProfileScope;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CandidateProfileBetaServiceTest
{
    private CandidateProfileBetaService service;

    @BeforeEach
    void setUp()
    {
        CandidateResume first = resume(1L, "默认简历.docx", true,
            "[\"Figma\",\"Sketch\",\"Java\"]", new BigDecimal("5.0"));
        CandidateResume second = resume(2L, "补充简历.docx", false,
            "[\"figma\",\"Photoshop\",\"MySQL\"]", new BigDecimal("8.0"));
        CandidateResumeMapper mapper = new InMemoryResumeMapper(List.of(first, second));

        service = new CandidateProfileBetaService();
        ReflectionTestUtils.setField(service, "resumeMapper", mapper);
        ReflectionTestUtils.setField(service, "timelineParser", new CandidateProfileBetaTimelineParser());
        ReflectionTestUtils.setField(service, "objectMapper", new ObjectMapper());
    }

    @Test
    void aggregatesAllResumeSkillsAndPaginates()
    {
        Overview overview = service.overview(9L, ProfileScope.ALL, null);
        SkillPage page = service.skills(9L, ProfileScope.ALL, null, "全部", 1, 5);

        assertEquals(2, overview.getResumeCount());
        assertEquals(0, new BigDecimal("8.0").compareTo(overview.getMetrics().getWorkYears()));
        assertEquals(5, overview.getGraphSkills().size());
        assertEquals(5, page.getTotal());
        assertEquals(2, page.getRows().get(0).getResumeCount());
        assertEquals(new BigDecimal("100"), page.getRows().get(0).getCoverageRate());
    }

    @Test
    void rejectsResumeOutsideCurrentUserScope()
    {
        assertThrows(IllegalArgumentException.class,
            () -> service.overview(9L, ProfileScope.SINGLE, 99L));
    }

    @Test
    void removesDescriptiveSkillSuffix()
    {
        assertEquals("Flask", CandidateProfileBetaService.cleanSkillName("Flask等相关的技能"));
        assertEquals("", CandidateProfileBetaService.cleanSkillName("等相关的技能"));
        assertEquals("Linux", CandidateProfileBetaService.cleanSkillName("的Linux网络与性能排查指令"));
    }

    private CandidateResume resume(Long id, String name, boolean defaultResume, String skills, BigDecimal years)
    {
        CandidateResume resume = new CandidateResume();
        resume.setId(id);
        resume.setUserId(9L);
        resume.setResumeName(name);
        resume.setIsDefault(defaultResume);
        resume.setRealName("测试用户");
        resume.setCity("杭州");
        resume.setWorkYears(years);
        resume.setEducation("本科");
        resume.setSkills(skills);
        resume.setTargetPositions("[\"产品设计师\"]");
        return resume;
    }

    private static class InMemoryResumeMapper implements CandidateResumeMapper
    {
        private final List<CandidateResume> resumes;

        private InMemoryResumeMapper(List<CandidateResume> resumes) { this.resumes = resumes; }
        @Override public CandidateResume selectDefaultByUserId(Long userId) { return resumes.get(0); }
        @Override public List<CandidateResume> selectByUserId(Long userId) { return resumes; }
        @Override public CandidateResume selectByIdAndUserId(Long id, Long userId) {
            return resumes.stream().filter(item -> item.getId().equals(id) && item.getUserId().equals(userId))
                .findFirst().orElse(null);
        }
        @Override public int insert(CandidateResume resume) { throw new UnsupportedOperationException(); }
        @Override public int updateByIdAndUserId(CandidateResume resume) { throw new UnsupportedOperationException(); }
        @Override public int setDefaultForUser(Long id, Long userId) { throw new UnsupportedOperationException(); }
        @Override public int deleteByIdAndUserId(Long id, Long userId) { throw new UnsupportedOperationException(); }
        @Override public List<CandidateResume> selectAllForEvaluation() { return resumes; }
    }
}
