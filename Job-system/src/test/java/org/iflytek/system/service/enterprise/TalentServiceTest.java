package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.iflytek.common.utils.file.MinioStorageUtils;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.EntCandidate;
import org.iflytek.system.domain.EntCandidateRemark;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EntCandidateMapper;
import org.iflytek.system.mapper.EntCandidateRemarkMapper;
import org.iflytek.system.service.candidate.CandidateResumeStorageService;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.service.matching.SkillNormalizer;
import org.iflytek.system.service.matching.UnifiedMatchEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class TalentServiceTest
{
    private TalentService service;
    private StubCandidateMapper candidateMapper;
    private StubResumeMapper candidateResumeMapper;
    private StubStorageService storageService;
    private StubMinioStorage minioStorage;

    @BeforeEach
    void setUp()
    {
        service = new TalentService();
        candidateMapper = new StubCandidateMapper();
        candidateResumeMapper = new StubResumeMapper();
        storageService = new StubStorageService();
        minioStorage = new StubMinioStorage();
        ReflectionTestUtils.setField(service, "candidateMapper", candidateMapper);
        ReflectionTestUtils.setField(service, "candidateResumeMapper", candidateResumeMapper);
        ReflectionTestUtils.setField(service, "candidateResumeStorageService", storageService);
        ReflectionTestUtils.setField(service, "minioStorageUtils", minioStorage);
        ReflectionTestUtils.setField(service, "remarkMapper", new EmptyRemarkMapper());
        ReflectionTestUtils.setField(service, "unifiedMatchEngine",
                new UnifiedMatchEngine(new SkillNormalizer()));
    }

    @Test
    void legacyCandidateCanPreviewAndDownloadGeneratedWord()
    {
        EntCandidate candidate = seedCandidate();
        candidate.setEducation("本科");
        candidate.setExperience("3年");
        candidate.setDiagnosisJson("{\"skillTags\":[{\"name\":\"Java\"}]} ");
        candidateMapper.candidate = candidate;
        storageService.generated = new byte[] { 0x50, 0x4b, 0x03, 0x04 };

        Map<String, Object> preview = service.getResumePreview(1L);
        TalentService.ResumeFile file = service.getResumeFile(1L);

        assertEquals("legacy", preview.get("source"));
        assertEquals("docx", preview.get("fileType"));
        assertFalse((Boolean) preview.get("hasOriginalFile"));
        assertEquals("application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                file.getContentType());
        assertArrayEquals(storageService.generated, file.getBytes());
    }

    @Test
    void linkedCandidateResumeUsesTheSubmittedMinioObject()
    {
        EntCandidate candidate = seedCandidate();
        candidate.setCandidateUserId(3L);
        candidate.setCandidateResumeId(33L);
        candidateMapper.candidate = candidate;

        CandidateResume resume = new CandidateResume();
        resume.setId(33L);
        resume.setUserId(3L);
        resume.setRealName("孙七");
        resume.setOriginalFileName("孙七_数据分析师.pdf");
        resume.setResumeObjectKey("candidate/3/resumes/uploaded/resume.pdf");
        resume.setSkills("[\"Python\",\"SQL\"]");
        candidateResumeMapper.resume = resume;
        minioStorage.bytes = new byte[] { 0x25, 0x50, 0x44, 0x46 };

        Map<String, Object> preview = service.getResumePreview(1L);
        TalentService.ResumeFile file = service.getResumeFile(1L);

        assertEquals("candidate", preview.get("source"));
        assertEquals("求职者提交", preview.get("sourceLabel"));
        assertEquals("pdf", preview.get("fileType"));
        assertEquals("application/pdf", file.getContentType());
        assertArrayEquals(minioStorage.bytes, file.getBytes());
    }

    @Test
    void successfulLegacyCandidateWithoutDiagnosisGetsFallbackCharts()
    {
        EntCandidate candidate = seedCandidate();
        candidate.setParseStatus("success");
        candidate.setMatchScore(76);
        candidate.setSkillCoverage(70);
        candidate.setGaps("[\"RAG检索增强\",\"智能体开发\"]");
        candidate.setProfileJson("{\"education\":\"本科 · 软件工程\",\"experience\":\"4年\"}");
        candidateMapper.candidate = candidate;

        Map<String, Object> diagnosis = service.getCandidateDiagnosis(1L);
        Map<?, ?> radar = (Map<?, ?>) diagnosis.get("radar");
        List<?> topSkills = (List<?>) diagnosis.get("topSkills");

        assertEquals("fallback", diagnosis.get("dataSource"));
        assertEquals(5, ((List<?>) radar.get("indicators")).size());
        assertEquals(2, topSkills.size());
    }

    @Test
    void enterpriseMatchUsesSharedSkillClassification()
    {
        EntJob job = new EntJob();
        job.setName("Java后端工程师");
        job.setRequiredSkills("[\"Java\",\"Spring Boot\",\"Redis\"]");
        job.setPreferredSkills("[\"Kubernetes\"]");

        CandidateResume resume = new CandidateResume();
        resume.setSkills("[\"JavaScript\",\"Spring\"]");
        resume.setProjectExperience("使用 Redis 构建缓存，并通过 Docker 完成部署");

        Map<String, Object> match = ReflectionTestUtils.invokeMethod(service,
                "evaluateMatch", job, resume);

        assertEquals(List.of("Redis"), match.get("fullMatch"));
        assertEquals(List.of("Spring Boot"), match.get("partialMatch"));
        assertEquals(List.of("Java"), match.get("missingSkills"));
        assertEquals(List.of(), match.get("missingPreferredSkills"));
        assertEquals("unified-match-v1", match.get("algorithmVersion"));
    }

    private EntCandidate seedCandidate()
    {
        EntCandidate candidate = new EntCandidate();
        candidate.setId(1L);
        candidate.setName("李明");
        candidate.setApplyJob("AI应用工程师");
        candidate.setCreateBy("seed");
        return candidate;
    }

    private static class StubCandidateMapper implements EntCandidateMapper
    {
        private EntCandidate candidate;
        public List<EntCandidate> selectEntCandidateList(EntCandidate query) { return List.of(candidate); }
        public EntCandidate selectEntCandidateById(Long id) { return candidate; }
        public int insertEntCandidate(EntCandidate candidate) { this.candidate = candidate; return 1; }
        public int updateEntCandidate(EntCandidate candidate) { return 1; }
        public EntCandidate selectByCandidateDelivery(Long candidateUserId, Long candidateResumeId,
                                                       Long applyJobId)
        {
            if (candidate == null) return null;
            return java.util.Objects.equals(candidate.getCandidateUserId(), candidateUserId)
                    && java.util.Objects.equals(candidate.getCandidateResumeId(), candidateResumeId)
                    && java.util.Objects.equals(candidate.getApplyJobId(), applyJobId)
                    ? candidate : null;
        }
        public List<EntCandidate> selectByCandidateUserId(Long candidateUserId)
        {
            return candidate != null
                    && java.util.Objects.equals(candidate.getCandidateUserId(), candidateUserId)
                    ? List.of(candidate) : List.of();
        }
    }

    private static class StubResumeMapper implements CandidateResumeMapper
    {
        private CandidateResume resume;
        public CandidateResume selectDefaultByUserId(Long userId) { return resume; }
        public List<CandidateResume> selectByUserId(Long userId) { return resume == null ? List.of() : List.of(resume); }
        public CandidateResume selectByIdAndUserId(Long id, Long userId) { return resume; }
        public int insert(CandidateResume resume) { this.resume = resume; return 1; }
        public int updateByIdAndUserId(CandidateResume resume) { return 1; }
        public int setDefaultForUser(Long id, Long userId) { return 1; }
        public int deleteByIdAndUserId(Long id, Long userId) { return 1; }
    }

    private static class StubStorageService extends CandidateResumeStorageService
    {
        private byte[] generated;
        public CandidateResume attachPreviewUrls(CandidateResume resume) { return resume; }
        public byte[] buildResumeDocx(CandidateResume resume) { return generated; }
    }

    private static class StubMinioStorage extends MinioStorageUtils
    {
        private byte[] bytes;
        public byte[] readObject(String objectName) { return bytes; }
        public String presignedGetUrl(String objectName) { return "https://example.test/" + objectName; }
    }

    private static class EmptyRemarkMapper implements EntCandidateRemarkMapper
    {
        public List<EntCandidateRemark> selectByCandidateId(Long candidateId) { return Collections.emptyList(); }
        public int insertEntCandidateRemark(EntCandidateRemark remark) { return 1; }
    }
}
