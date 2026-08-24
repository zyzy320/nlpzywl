package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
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
import org.iflytek.system.mapper.EntJobMapper;
import org.iflytek.system.service.candidate.CandidateResumeAnalysisService;
import org.iflytek.system.service.candidate.CandidateResumeStorageService;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.service.matching.SkillNormalizer;
import org.iflytek.system.service.matching.UnifiedMatchEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

class TalentServiceTest
{
    private TalentService service;
    private StubCandidateMapper candidateMapper;
    private StubResumeMapper candidateResumeMapper;
    private StubStorageService storageService;
    private StubMinioStorage minioStorage;
    private StubJobMapper entJobMapper;

    @BeforeEach
    void setUp()
    {
        service = new TalentService();
        candidateMapper = new StubCandidateMapper();
        candidateResumeMapper = new StubResumeMapper();
        storageService = new StubStorageService();
        minioStorage = new StubMinioStorage();
        entJobMapper = new StubJobMapper();
        ReflectionTestUtils.setField(service, "candidateMapper", candidateMapper);
        ReflectionTestUtils.setField(service, "candidateResumeMapper", candidateResumeMapper);
        ReflectionTestUtils.setField(service, "candidateResumeStorageService", storageService);
        ReflectionTestUtils.setField(service, "minioStorageUtils", minioStorage);
        ReflectionTestUtils.setField(service, "remarkMapper", new EmptyRemarkMapper());
        ReflectionTestUtils.setField(service, "entJobMapper", entJobMapper);
        SkillNormalizer skillNormalizer = new SkillNormalizer();
        ReflectionTestUtils.setField(service, "skillNormalizer", skillNormalizer);
        ReflectionTestUtils.setField(service, "unifiedMatchEngine",
                new UnifiedMatchEngine(skillNormalizer));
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

    @Test
    void jobStandardsUseCurrentPublishedRequirementsAndStabilityIsEmpty()
    {
        EntCandidate candidate = seedCandidate();
        candidate.setApplyJobId(null);
        candidate.setApplyJob("Android研发工程师");
        candidate.setParseStatus("success");
        candidate.setDiagnosisJson("{\"assessmentMetrics\":["
                + "{\"label\":\"学历专业\",\"jobStandard\":\"旧学历标准\"},"
                + "{\"label\":\"稳定性\",\"jobStandard\":\"旧稳定性标准\"}]} ");
        candidateMapper.candidate = candidate;

        EntJob job = new EntJob();
        job.setId(20L);
        job.setName("Android研发工程师");
        job.setCreateBy("seed");
        job.setRequirements("["
                + "\"大学本科及以上学历，计算机以及相关专业\","
                + "\"8年以上工作经验，6年以上Android研发经验\","
                + "\"有大型客户端项目交付经验\","
                + "\"扎实的Java基础，熟悉Android SDK\","
                + "\"熟练掌握Java/Kotlin编程语言\"]");
        entJobMapper.job = job;

        Map<String, Object> diagnosis = service.getCandidateDiagnosis(1L);
        Map<?, ?> standards = (Map<?, ?>) diagnosis.get("jobStandards");
        List<?> metrics = (List<?>) diagnosis.get("assessmentMetrics");

        assertEquals("大学本科及以上学历，计算机以及相关专业", standards.get("学历专业"));
        assertEquals("8年以上工作经验，6年以上Android研发经验", standards.get("工作年限"));
        assertEquals("有大型客户端项目交付经验", standards.get("项目经历"));
        assertEquals("扎实的Java基础，熟悉Android SDK；熟练掌握Java/Kotlin编程语言",
                standards.get("专业技能"));
        assertEquals("\\", standards.get("稳定性"));
        assertEquals("大学本科及以上学历，计算机以及相关专业",
                ((Map<?, ?>) metrics.get(0)).get("jobStandard"));
        assertEquals("\\", ((Map<?, ?>) metrics.get(1)).get("jobStandard"));
    }

    @Test
    void parsedUploadCarriesAnalyzedWorkYearsIntoResume()
    {
        MockMultipartFile file = new MockMultipartFile(
                "file", "李四简历.docx", "application/octet-stream", new byte[] { 1 });
        MinioStorageUtils.MinioObject uploaded = new MinioStorageUtils.MinioObject(
                "enterprise/test/resume.docx", "https://example.test/resume.docx",
                "李四简历.docx", "application/octet-stream", 1L);
        Map<String, String> analysis = Map.of(
                "name", "李四",
                "work", "网易（杭州） · 高级Java开发工程师（2021-至今）",
                "workYears", "5.7",
                "project", "交易链路重构项目");

        CandidateResume resume = ReflectionTestUtils.invokeMethod(
                service, "buildParsedResume", file, uploaded, analysis);

        assertEquals(new BigDecimal("5.7"), resume.getWorkYears());
        assertEquals("网易（杭州） · 高级Java开发工程师（2021-至今）", resume.getWorkExperience());
        assertEquals("交易链路重构项目", resume.getProjectExperience());
    }

    @Test
    void existingCandidateBackfillsMissingWorkYearsFromStoredResume()
    {
        EntCandidate candidate = seedCandidate();
        candidate.setParseStatus("success");
        candidate.setResumeName("李四简历.docx");
        candidate.setResumeObjectKey("enterprise/seed/resume.docx");
        candidate.setDiagnosisJson("{\"profile\":{\"experience\":\"待补充\"},"
                + "\"assessmentMetrics\":[{\"label\":\"工作年限\","
                + "\"candidateFact\":\"工作年限待补充\"},{\"label\":\"稳定性\","
                + "\"candidateFact\":\"近3年公司数、年龄信息待核验\"}]}");
        candidateMapper.candidate = candidate;
        minioStorage.bytes = new byte[] { 1, 2, 3 };
        ReflectionTestUtils.setField(service, "candidateResumeAnalysisService",
                new CandidateResumeAnalysisService()
                {
                    @Override
                    public Map<String, String> analyze(org.springframework.web.multipart.MultipartFile file)
                    {
                        return Map.of("workYears", "5.7", "jobChangeCount", "2");
                    }
                });

        Map<String, Object> diagnosis = service.getCandidateDiagnosis(1L);
        Map<?, ?> profile = (Map<?, ?>) diagnosis.get("profile");
        Map<?, ?> stability = (Map<?, ?>) diagnosis.get("stability");
        List<?> metrics = (List<?>) diagnosis.get("assessmentMetrics");

        assertEquals("5.7年", profile.get("experience"));
        assertEquals(2, stability.get("jobChangeCount"));
        assertEquals("5.7年", ((Map<?, ?>) metrics.get(0)).get("candidateFact"));
        assertEquals("跳槽公司数：2家", ((Map<?, ?>) metrics.get(1)).get("candidateFact"));
        assertEquals("5.7年", candidate.getExperience());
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
        public List<CandidateResume> selectAllForEvaluation() { return resume == null ? List.of() : List.of(resume); }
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

    private static class StubJobMapper implements EntJobMapper
    {
        private EntJob job;
        public List<EntJob> selectEntJobList(EntJob query) { return job == null ? List.of() : List.of(job); }
        public List<EntJob> selectPublishedEntJobList() { return job == null ? List.of() : List.of(job); }
        public EntJob selectEntJobById(Long id) { return job; }
        public int insertEntJob(EntJob job) { this.job = job; return 1; }
        public int updateEntJob(EntJob job) { this.job = job; return 1; }
        public int deleteEntJobById(Long id) { this.job = null; return 1; }
    }
}
