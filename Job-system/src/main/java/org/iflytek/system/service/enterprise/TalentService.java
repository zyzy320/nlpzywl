package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import org.apache.commons.io.FilenameUtils;
import org.iflytek.common.config.RuoYiConfig;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.file.MinioStorageUtils;
import org.iflytek.common.utils.file.MinioStorageUtils.MinioObject;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.EntCandidate;
import org.iflytek.system.domain.EntCandidateRemark;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EntCandidateMapper;
import org.iflytek.system.mapper.EntCandidateRemarkMapper;
import org.iflytek.system.mapper.EntJobMapper;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.service.candidate.CandidateResumeAnalysisService;
import org.iflytek.system.service.candidate.CandidateResumeStorageService;
import org.iflytek.system.service.matching.JobSkillResolver;
import org.iflytek.system.service.matching.MatchInput;
import org.iflytek.system.service.matching.MatchResult;
import org.iflytek.system.service.matching.SkillEvidence;
import org.iflytek.system.service.matching.SkillNormalizer;
import org.iflytek.system.service.matching.UnifiedMatchEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 企业端人才管理服务。
 *
 * 简历读取顺序：求职者明确投递的简历版本 -> 企业上传到 MinIO 的文件 ->
 * 历史本地文件 -> 根据人才资料生成的 Word 摘要。禁止通过姓名、电话或邮箱猜测关联。
 */
@Service
public class TalentService
{
    private static final Logger log = LoggerFactory.getLogger(TalentService.class);
    private static final String DOCX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final long ENTERPRISE_JOB_SYNTHETIC_OFFSET = 1_000_000_000L;
    private static final String EMPTY_JOB_STANDARD = "\\";
    private static final Pattern EDUCATION_REQUIREMENT_PATTERN = Pattern.compile(
            "学历|本科|硕士|博士|大专|专科|研究生|(?:计算机|软件|电子|通信|数学|统计|自动化|人工智能|相关)专业");
    private static final Pattern PROJECT_REQUIREMENT_PATTERN = Pattern.compile(
            "项目|案例|作品|实战|落地|交付");
    private static final Pattern EXPERIENCE_REQUIREMENT_PATTERN = Pattern.compile(
            "工作经验|开发经验|研发经验|从业经验|任职经验|经验年限|(?:\\d+|[一二三四五六七八九十]+)\\s*年(?:以上|及以上)?.{0,12}经验");

    @Autowired
    private EntCandidateMapper candidateMapper;

    @Autowired
    private EntCandidateRemarkMapper remarkMapper;

    @Autowired
    private CandidateResumeMapper candidateResumeMapper;

    @Autowired
    private EntJobMapper entJobMapper;

    @Autowired
    private EmergingJobClusterMapper emergingJobClusterMapper;

    @Autowired
    private CandidateResumeStorageService candidateResumeStorageService;

    @Autowired(required = false)
    private CandidateResumeAnalysisService candidateResumeAnalysisService;

    @Autowired
    private MinioStorageUtils minioStorageUtils;

    @Autowired
    private UnifiedMatchEngine unifiedMatchEngine;

    @Autowired
    private JobSkillResolver jobSkillResolver;

    @Autowired
    private SkillNormalizer skillNormalizer;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Map<String, Object>> listCandidates(String stage, Long applyJobId, String name)
    {
        EntCandidate query = new EntCandidate();
        if (StringUtils.isNotEmpty(stage)) query.setStage(stage);
        if (applyJobId != null) query.setApplyJobId(applyJobId);
        if (StringUtils.isNotEmpty(name)) query.setName(name);
        query.setEnterpriseUserId(currentUserId());

        List<EntCandidate> rows = candidateMapper.selectEntCandidateList(query);
        List<Map<String, Object>> out = new ArrayList<>();
        for (EntCandidate c : rows)
        {
            out.add(candidateSummary(c));
        }
        return out;
    }

    public List<Map<String, Object>> listCurrentCandidateDeliveries()
    {
        Long userId = SecurityUtils.getUserId();
        List<EntCandidate> rows = candidateMapper.selectByCandidateUserId(userId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (EntCandidate c : rows)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("applyJobId", c.getApplyJobId());
            item.put("applyJob", c.getApplyJob());
            item.put("resumeId", c.getCandidateResumeId());
            String resumeName = c.getResumeName();
            if (StringUtils.isEmpty(resumeName) && c.getCandidateResumeId() != null)
            {
                CandidateResume resume = candidateResumeMapper.selectByIdAndUserId(c.getCandidateResumeId(), userId);
                if (resume != null)
                {
                    resumeName = firstNotEmpty(resume.getResumeName(), resume.getOriginalFileName());
                }
            }
            item.put("resumeName", firstNonEmpty(resumeName, "历史投递简历"));
            item.put("stage", c.getStage());
            item.put("conclusion", c.getConclusion());
            item.put("submittedAt", c.getCreateTime() != null
                    ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(c.getCreateTime())
                    : "");
            out.add(item);
        }
        return out;
    }

    /**
     * 为求职者端预览企业人才管理所使用的同源诊断。
     * 该方法不创建投递记录，只复用正式投递时的岗位解析、统一匹配引擎和诊断口径。
     */
    public Map<String, Object> previewCandidateDiagnosis(Long rawJobId, Long resumeId)
    {
        Long userId = SecurityUtils.getUserId();
        CandidateResume resume = resolveResumeForDelivery(userId, resumeId);
        EntJob job;
        Long jobId;
        if (rawJobId != null && rawJobId >= ENTERPRISE_JOB_SYNTHETIC_OFFSET)
        {
            jobId = resolveEnterpriseJobId(rawJobId);
            job = entJobMapper.selectEntJobById(jobId);
            if (job == null || !"published".equalsIgnoreCase(job.getPublishStatus()))
            {
                throw new ServiceException("岗位不存在或尚未通过审核，暂不能生成人才诊断");
            }
        }
        else
        {
            JobPosition clusterJob = rawJobId == null ? null
                    : emergingJobClusterMapper.selectCurrentClusterById(rawJobId);
            if (clusterJob == null)
            {
                throw new ServiceException("岗位不存在或尚未通过审核，暂不能生成人才诊断");
            }
            jobId = clusterJob.getId();
            job = adaptClusterJob(clusterJob);
        }

        Map<String, Object> match = evaluateMatch(job, resume);
        Map<String, Object> diagnosis = buildDiagnosisFromResumeAndJob(
                resume, job, parseObject(job.getRemark()), match);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jobId", jobId);
        result.put("resumeId", resume.getId());
        result.put("matchScore", number(match.get("matchScore"), 0));
        result.put("skillCoverage", number(match.get("skillCoverage"), 0));
        result.put("diagnosis", diagnosis);
        return result;
    }

    /** 将 emerging_job_cluster 岗位适配为企业诊断引擎所需的岗位结构，评判口径保持一致。 */
    private EntJob adaptClusterJob(JobPosition source)
    {
        EntJob job = new EntJob();
        job.setId(source.getId());
        job.setName(firstNonEmpty(source.getTitle(), "未命名岗位"));
        job.setResponsibilities(firstNonEmpty(source.getJd(), source.getIntroduction()));
        job.setRequirements(defaultString(source.getRequirements()));
        job.setRequiredSkills(defaultString(source.getTags()));
        job.setPreferredSkills("[]");
        job.setCity(defaultString(source.getLocation()));
        job.setPublishStatus("published");
        return job;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createCandidateFromDelivery(Long rawJobId, Long resumeId)
    {
        Long userId = SecurityUtils.getUserId();
        CandidateResume resume = resolveResumeForDelivery(userId, resumeId);
        Long jobId = resolveEnterpriseJobId(rawJobId);
        EntJob job = entJobMapper.selectEntJobById(jobId);
        if (job == null || !"published".equalsIgnoreCase(job.getPublishStatus()))
        {
            throw new ServiceException("岗位不存在或尚未发布，暂不能投递");
        }

        EntCandidate existing = candidateMapper.selectByCandidateDelivery(userId, resume.getId(), jobId);
        if (existing != null)
        {
            return buildCandidateDeliveryResult(existing, parseObject(existing.getDiagnosisJson()));
        }

        Map<String, Object> jobMeta = parseObject(job.getRemark());
        Map<String, Object> match = evaluateMatch(job, resume);
        Map<String, Object> diagnosis = buildDiagnosisFromResumeAndJob(resume, job, jobMeta, match);

        EntCandidate candidate = new EntCandidate();
        candidate.setCandidateCode(buildCandidateCode(userId, resume.getId(), jobId));
        candidate.setName(firstNonEmpty(resume.getRealName(), currentUsername(), "候选人"));
        candidate.setPhone(defaultString(resume.getPhone()));
        candidate.setEmail(defaultString(resume.getEmail()));
        candidate.setEducation(firstNonEmpty(resume.getEducation(), inferEducation(resume.getEducationExperience())));
        candidate.setExperience(formatWorkYears(resume.getWorkYears()));
        candidate.setLocation(defaultString(resume.getCity()));
        candidate.setExpectedSalary("");
        candidate.setCurrentTitle(firstTargetPosition(resume));
        candidate.setApplyJob(defaultString(job.getName()));
        candidate.setApplyJobId(jobId);
        candidate.setParseStatus("success");
        candidate.setMatchScore(number(match.get("matchScore"), 0));
        candidate.setSkillCoverage(number(match.get("skillCoverage"), 0));
        candidate.setGaps(toJson(match.get("missingSkills")));
        candidate.setStage("screening");
        candidate.setConclusion(stringValue(match.get("conclusion")));
        candidate.setResumePath(defaultString(resume.getResumeFileUrl()));
        candidate.setResumeName(safeResumeName(firstNotEmpty(resume.getOriginalFileName(),
                resume.getResumeName()), candidate.getName()));
        candidate.setCandidateUserId(userId);
        candidate.setEnterpriseUserId(job.getEnterpriseUserId());
        candidate.setCandidateResumeId(resume.getId());
        candidate.setResumeObjectKey(defaultString(resume.getResumeObjectKey()));
        candidate.setResumeSource("candidate");
        candidate.setProfileJson(toJson(diagnosis.get("profile")));
        candidate.setDiagnosisJson(toJson(diagnosis));
        candidate.setCreateBy(firstNonEmpty(job.getCreateBy(), currentUsername()));
        candidateMapper.insertEntCandidate(candidate);
        diagnosis.put("id", candidate.getId());
        candidate.setDiagnosisJson(toJson(diagnosis));
        candidateMapper.updateEntCandidate(candidate);

        EntCandidate stored = candidateMapper.selectEntCandidateById(candidate.getId());
        return buildCandidateDeliveryResult(stored != null ? stored : candidate, diagnosis);
    }

    private Map<String, Object> candidateSummary(EntCandidate c)
    {
        Map<String, Object> item = new LinkedHashMap<>();
        Map<String, Object> diagnosis = parseObject(c.getDiagnosisJson());
        List<Map<String, Object>> metrics = metricList(diagnosis.get("assessmentMetrics"));
        int matchScore = metrics.isEmpty()
                ? (c.getMatchScore() != null ? c.getMatchScore() : 0)
                : averageMetricScore(metrics);
        String conclusion = metrics.isEmpty() ? c.getConclusion() : conclusionByScore(matchScore);
        item.put("id", c.getId());
        item.put("candidateCode", c.getCandidateCode());
        item.put("name", c.getName());
        item.put("applyJob", c.getApplyJob());
        item.put("applyJobId", c.getApplyJobId());
        item.put("parseStatus", c.getParseStatus());
        item.put("matchScore", matchScore);
        item.put("skillCoverage", c.getSkillCoverage() != null ? c.getSkillCoverage() : 0);
        item.put("gaps", parseStringArray(c.getGaps()));
        item.put("stage", c.getStage());
        item.put("conclusion", conclusion);
        item.put("resumeSource", normalizedSource(c));
        item.put("hasResume", true);
        item.put("resumeId", c.getCandidateResumeId());
        item.put("source", "candidate".equals(normalizedSource(c)) ? "candidate_delivery" : normalizedSource(c));
        return item;
    }

    private Map<String, Object> buildCandidateDeliveryResult(EntCandidate candidate, Map<String, Object> diagnosis)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", candidate.getId());
        result.put("deliveryKey", candidate.getApplyJobId() + "-" + candidate.getCandidateResumeId());
        result.put("candidate", candidateSummary(candidate));
        result.put("diagnosis", diagnosis != null && !diagnosis.isEmpty()
                ? diagnosis
                : ("success".equals(candidate.getParseStatus()) ? buildFallbackDiagnosis(candidate) : new LinkedHashMap<>()));
        result.put("submittedAt", candidate.getCreateTime() != null
                ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(candidate.getCreateTime())
                : "");
        return result;
    }

    private CandidateResume resolveResumeForDelivery(Long userId, Long resumeId)
    {
        CandidateResume resume = resumeId != null
                ? candidateResumeMapper.selectByIdAndUserId(resumeId, userId)
                : candidateResumeMapper.selectDefaultByUserId(userId);
        if (resume == null) throw new ServiceException("简历不存在或无权投递");
        return candidateResumeStorageService.attachPreviewUrls(resume);
    }

    private Long resolveEnterpriseJobId(Long rawJobId)
    {
        if (rawJobId == null) throw new ServiceException("岗位不能为空");
        return rawJobId >= ENTERPRISE_JOB_SYNTHETIC_OFFSET
                ? rawJobId - ENTERPRISE_JOB_SYNTHETIC_OFFSET
                : rawJobId;
    }

    private List<String> mergeJobSkills(EntJob job)
    {
        List<String> skills = new ArrayList<>();
        skills.addAll(parseTextList(job.getRequiredSkills()));
        if (skills.isEmpty()) skills.addAll(parseTextList(job.getPreferredSkills()));
        if (skills.isEmpty()) skills.addAll(parseTextList(job.getRequirements()));
        return distinctNonEmpty(skills);
    }

    private List<String> parseResumeSkills(CandidateResume resume)
    {
        List<String> skills = new ArrayList<>();
        skills.addAll(parseTextList(resume.getSkills()));
        skills.addAll(extractSkillsFromText(resume.getProfessionalSummary()));
        skills.addAll(extractSkillsFromText(resume.getProjectExperience()));
        skills.addAll(extractSkillsFromText(resume.getWorkExperience()));
        skills.addAll(extractSkillsFromText(resume.getEducationExperience()));
        return distinctNonEmpty(skills);
    }

    private Map<String, Object> evaluateMatch(EntJob job, CandidateResume resume)
    {
        List<String> resumeTargetPositions = parseTextList(resume.getTargetPositions());

        Set<String> mergedRequiredSkills = new LinkedHashSet<>(parseTextList(job.getRequiredSkills()));
        Set<String> mergedPreferredSkills = new LinkedHashSet<>(parseTextList(job.getPreferredSkills()));

        if (mergedRequiredSkills.isEmpty())
        {
            mergedRequiredSkills.addAll(mergedPreferredSkills);
            mergedPreferredSkills.clear();
        }
        if (mergedRequiredSkills.isEmpty()) mergedRequiredSkills.addAll(parseTextList(job.getRequirements()));

        if (!resumeTargetPositions.isEmpty())
        {
            JobSkillResolver.ResolvedSkills resolved = jobSkillResolver.resolveByTargetPositions(resumeTargetPositions);
            if (resolved.hasMatchedJobs())
            {
                mergedRequiredSkills.addAll(resolved.getRequiredSkills());
                mergedPreferredSkills.addAll(resolved.getPreferredSkills());
            }
        }

        MatchInput input = new MatchInput();
        input.setJobTitle(job.getName());
        input.setRequiredSkills(new ArrayList<>(mergedRequiredSkills));
        input.setPreferredSkills(new ArrayList<>(mergedPreferredSkills));
        input.setJobRequirements(job.getRequirements());
        input.setJobDescription(String.join(" ", defaultString(job.getIntro()),
                defaultString(job.getResponsibilities())));
        input.setDeclaredSkills(parseResumeSkills(resume));
        input.setProfessionalSummary(resume.getProfessionalSummary());
        input.setProjectExperience(resume.getProjectExperience());
        input.setWorkExperience(resume.getWorkExperience());
        input.setEducation(String.join(" ", defaultString(resume.getEducation()),
                defaultString(resume.getEducationExperience())));
        input.setWorkYears(resume.getWorkYears());
        input.setTargetPositions(resumeTargetPositions);

        MatchResult result = unifiedMatchEngine.match(input);
        int matchScore = result.getCompositeScore();
        String conclusion = matchScore >= 85 ? "strong"
                : matchScore >= 70 ? "recommend"
                : matchScore >= 60 ? "pending"
                : "reject";

        Map<String, Object> match = new LinkedHashMap<>();
        match.put("fullMatch", result.getMatchedSkills());
        match.put("partialMatch", result.getPartialMatchedSkills());
        match.put("missingSkills", result.getMissingSkills());
        match.put("missingPreferredSkills", result.getMissingPreferredSkills());
        match.put("transferSkills", result.getTransferableSkills());
        match.put("skillCoverage", result.getSkillCoverage());
        match.put("matchScore", matchScore);
        match.put("conclusion", conclusion);
        match.put("dimensionScores", result.getDimensionScores());
        match.put("skillEvidence", result.getSkillEvidence());
        match.put("candidateSkills", result.getSkillEvidence().stream()
                .map(SkillEvidence::skill).distinct().collect(java.util.stream.Collectors.toList()));
        List<String> evaluatedSkills = new ArrayList<>();
        evaluatedSkills.addAll(result.getMatchedSkills());
        evaluatedSkills.addAll(result.getPartialMatchedSkills());
        evaluatedSkills.addAll(result.getMissingSkills());
        match.put("evaluatedSkills", evaluatedSkills);
        match.put("algorithmVersion", MatchResult.ALGORITHM_VERSION + "-intent");
        return match;
    }

    private Map<String, Object> buildDiagnosisFromResumeAndJob(CandidateResume resume,
                                                               EntJob job,
                                                               Map<String, Object> jobMeta,
                                                               Map<String, Object> match)
    {
        int matchScore = number(match.get("matchScore"), 0);
        int skillCoverage = number(match.get("skillCoverage"), 0);
        List<String> fullMatch = stringList(match.get("fullMatch"));
        List<String> partialMatch = stringList(match.get("partialMatch"));
        List<String> missingSkills = stringList(match.get("missingSkills"));
        List<String> transferSkills = stringList(match.get("transferSkills"));
        List<String> jobSkills = stringList(match.get("evaluatedSkills"));
        if (jobSkills.isEmpty()) jobSkills = mergeJobSkills(job);

        List<Map<String, Object>> engineDimensions = metricList(match.get("dimensionScores"));
        int educationScore = dimensionScore(engineDimensions, "学历要求",
                scoreResumeFact(StringUtils.isNotEmpty(resume.getEducation())
                        || StringUtils.isNotEmpty(resume.getEducationExperience()), 82, 68, resume));
        int projectScore = dimensionScore(engineDimensions, "项目经验",
                scoreResumeFact(StringUtils.isNotEmpty(resume.getProjectExperience())
                        || StringUtils.isNotEmpty(resume.getWorkExperience()), 80, 65, resume));
        Map<String, String> workFacts = candidateResumeAnalysisService == null
                ? Map.of()
                : candidateResumeAnalysisService.analyzeWorkFacts(resume.getWorkExperience());
        BigDecimal effectiveWorkYears = resume.getWorkYears();
        if (effectiveWorkYears == null)
        {
            BigDecimal analyzedWorkYears = parseWorkYears(workFacts.get("workYears"));
            if (analyzedWorkYears != null && analyzedWorkYears.compareTo(BigDecimal.ZERO) > 0)
            {
                effectiveWorkYears = analyzedWorkYears;
            }
        }
        int experienceScore = dimensionScore(engineDimensions, "工作经验",
                scoreResumeFact(effectiveWorkYears != null, 78, 64, resume));
        int calculatedStabilityScore = number(workFacts.get("stabilityScore"), 0);
        int stabilityScore = calculatedStabilityScore > 0
                ? calculatedStabilityScore
                : Math.max(58, Math.min(84, matchScore - 4));
        int skillScore = Math.max(40, Math.min(95, skillCoverage));

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("currentTitle", firstNonEmpty(firstTargetPosition(resume), job.getName()));
        profile.put("experience", formatWorkYears(effectiveWorkYears));
        profile.put("education", firstNonEmpty(resume.getEducationExperience(), resume.getEducation(), "学历待补充"));
        profile.put("location", firstNonEmpty(resume.getCity(), stringValue(jobMeta.get("city")), "地点待补充"));
        profile.put("expectedSalary", "");
        profile.put("phone", defaultString(resume.getPhone()));
        profile.put("email", defaultString(resume.getEmail()));

        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("indicators", List.of(
                indicator("学历专业", "基于简历学历和教育经历"),
                indicator("项目经历", "基于简历项目/工作经历"),
                indicator("工作年限", "基于简历工作年限"),
                indicator("稳定性", stabilityScore > 0 ? "基于任职时长、短期任职与空档期" : "未识别到完整任职日期，待核验"),
                indicator("核心技能", "基于岗位必备技能与简历技能命中")));
        radar.put("candidate", List.of(educationScore, projectScore, experienceScore, stabilityScore, skillScore));
        radar.put("requirement", List.of(80, 80, 75, 75, 82));

        Map<String, Object> coverage = new LinkedHashMap<>();
        coverage.put("full", fullMatch.size());
        coverage.put("partial", partialMatch.size());
        coverage.put("none", missingSkills.size());
        coverage.put("transfer", transferSkills.size());

        List<Map<String, Object>> topSkills = new ArrayList<>();
        for (int i = 0; i < jobSkills.size(); i++)
        {
            String skill = jobSkills.get(i);
            boolean matched = fullMatch.contains(skill);
            boolean partial = partialMatch.contains(skill);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", skill);
            item.put("requirement", Math.max(72, 90 - i * 3));
            item.put("candidate", matched ? Math.max(76, 88 - i * 2) : partial ? 66 : 42);
            topSkills.add(item);
        }

        List<Map<String, Object>> projects = new ArrayList<>();
        if (StringUtils.isNotEmpty(resume.getProjectExperience()))
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", "简历项目经历");
            item.put("match", projectScore);
            projects.add(item);
        }
        if (StringUtils.isNotEmpty(resume.getWorkExperience()))
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", "工作经历");
            item.put("match", Math.max(60, projectScore - 4));
            projects.add(item);
        }

        List<Map<String, Object>> noMatch = new ArrayList<>();
        for (String skill : missingSkills)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", skill);
            item.put("advice", "建议在面试中确认该能力，或要求补充相关项目证明");
            noMatch.add(item);
        }

        Map<String, Object> stability = new LinkedHashMap<>();
        stability.put("score", stabilityScore);
        stability.put("target", 75);
        stability.put("jobChangeCount", number(workFacts.get("jobChangeCount"), -1));
        stability.put("level", firstNonEmpty(workFacts.get("stabilityLevel"), "待核验"));
        stability.put("evidence", firstNonEmpty(workFacts.get("stabilityEvidence"), "未识别到完整任职日期"));

        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("id", null);
        diag.put("name", firstNonEmpty(resume.getRealName(), "候选人"));
        diag.put("resumeUrl", defaultString(resume.getResumeFileUrl()));
        diag.put("resumeName", firstNonEmpty(resume.getOriginalFileName(), resume.getResumeName()));
        diag.put("profile", profile);
        diag.put("stability", stability);
        List<String> candidateSkills = stringList(match.get("candidateSkills"));
        diag.put("skillTags", skillTags(candidateSkills.isEmpty()
                ? parseResumeSkills(resume) : candidateSkills));
        diag.put("projects", projects);
        diag.put("radar", radar);
        diag.put("coverage", coverage);
        diag.put("topSkills", topSkills);
        diag.put("dimensions", List.of(
                dimension("学历专业", educationScore),
                dimension("项目经历", projectScore),
                dimension("工作年限", experienceScore),
                dimension("稳定性", stabilityScore),
                dimension("专业技能", skillScore)));
        diag.put("jobStandards", buildJobStandards(job));
        diag.put("fullMatch", fullMatch);
        diag.put("partialMatch", partialMatch);
        diag.put("noMatch", noMatch);
        diag.put("transferSkills", transferSkillItems(transferSkills));
        diag.put("skillEvidence", match.get("skillEvidence"));
        diag.put("engineDimensions", engineDimensions);
        diag.put("algorithmVersion", match.get("algorithmVersion"));
        diag.put("gapNote", missingSkills.isEmpty()
                ? "该诊断基于求职者投递简历和岗位发布要求生成，核心技能覆盖较好。"
                : "该诊断基于求职者投递简历和岗位发布要求生成，需重点核验 "
                    + String.join("、", missingSkills.subList(0, Math.min(3, missingSkills.size()))) + "。");
        diag.put("dataSource", "database_delivery");
        diag.put("analysisNote", "基于数据库中的简历字段与岗位发布字段进行规则化初筛，不包含面试尚未核验的信息。");
        diag.put("remarks", new ArrayList<>());
        return diag;
    }

    private int dimensionScore(List<Map<String, Object>> dimensions, String name, int fallback)
    {
        for (Map<String, Object> dimension : dimensions)
        {
            if (name.equals(stringValue(dimension.get("name"))))
            {
                return clamp(number(dimension.get("score"), fallback));
            }
        }
        return fallback;
    }

    private List<Map<String, Object>> skillTags(List<String> skills)
    {
        List<Map<String, Object>> tags = new ArrayList<>();
        for (int i = 0; i < skills.size(); i++)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", skills.get(i));
            item.put("confidence", Math.max(58, 92 - i * 5));
            tags.add(item);
        }
        return tags;
    }

    private Map<String, Object> dimension(String label, int value)
    {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }

    private List<Map<String, Object>> transferSkillItems(List<String> skills)
    {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String skill : skills)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", skill);
            item.put("note", "可作为岗位相关能力迁移参考");
            out.add(item);
        }
        return out;
    }

    private int scoreResumeFact(boolean hasFact, int positiveBase, int negativeBase, CandidateResume resume)
    {
        int base = hasFact ? positiveBase : negativeBase;
        return Math.max(52, Math.min(94,
                (int) Math.round(base + (calculateResumeCompleteness(resume) - 70) * 0.18D)));
    }

    private int calculateResumeCompleteness(CandidateResume resume)
    {
        int total = 11;
        int filled = 0;
        if (StringUtils.isNotEmpty(resume.getRealName())) filled++;
        if (StringUtils.isNotEmpty(resume.getPhone())) filled++;
        if (StringUtils.isNotEmpty(resume.getEmail())) filled++;
        if (StringUtils.isNotEmpty(resume.getCity())) filled++;
        if (!parseTextList(resume.getTargetPositions()).isEmpty()) filled++;
        if (StringUtils.isNotEmpty(resume.getEducation())
                || StringUtils.isNotEmpty(resume.getEducationExperience())) filled++;
        if (resume.getWorkYears() != null) filled++;
        if (!parseTextList(resume.getSkills()).isEmpty()) filled++;
        if (StringUtils.isNotEmpty(resume.getWorkExperience())) filled++;
        if (StringUtils.isNotEmpty(resume.getProjectExperience())) filled++;
        if (StringUtils.isNotEmpty(resume.getProfessionalSummary())) filled++;
        return Math.round((filled * 100F) / total);
    }

    private String normalizeSkillKey(String value)
    {
        return defaultString(value)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[()（）\\s：:·.\\-_/]", "");
    }

    private List<String> parseTextList(String value)
    {
        if (StringUtils.isEmpty(value)) return new ArrayList<>();
        try
        {
            List<Object> parsed = objectMapper.readValue(value, new TypeReference<List<Object>>() {});
            List<String> out = new ArrayList<>();
            for (Object item : parsed)
            {
                if (item instanceof Map<?, ?> map)
                {
                    String name = stringValue(map.get("name"));
                    if (StringUtils.isNotEmpty(name)) out.add(name);
                }
                else if (item != null)
                {
                    String text = String.valueOf(item).trim();
                    if (StringUtils.isNotEmpty(text)) out.add(text);
                }
            }
            return distinctNonEmpty(out);
        }
        catch (Exception ignored)
        {
            List<String> out = new ArrayList<>();
            for (String part : value.split("[,，、|;；\\n]+"))
            {
                String cleaned = part.replaceFirst("^\\s*(?:[-*•·]|\\d+[.、)])\\s*", "").trim();
                if (StringUtils.isNotEmpty(cleaned)) out.add(cleaned);
            }
            return distinctNonEmpty(out);
        }
    }

    private List<String> extractSkillsFromText(String text)
    {
        if (StringUtils.isEmpty(text)) return new ArrayList<>();
        List<SkillEvidence> evidenceList = skillNormalizer.extractEvidence(text, "resume", 80);
        List<String> skills = new ArrayList<>();
        for (SkillEvidence evidence : evidenceList)
        {
            skills.add(evidence.skill());
        }
        return skills;
    }

    private List<String> distinctNonEmpty(List<String> values)
    {
        List<String> out = new ArrayList<>();
        for (String value : values)
        {
            String text = defaultString(value).trim();
            if (StringUtils.isEmpty(text)) continue;
            boolean exists = false;
            String key = normalizeSkillKey(text);
            for (String current : out)
            {
                if (normalizeSkillKey(current).equals(key))
                {
                    exists = true;
                    break;
                }
            }
            if (!exists) out.add(text);
        }
        return out;
    }

    private List<String> stringList(Object value)
    {
        List<String> out = new ArrayList<>();
        if (value instanceof List<?> list)
        {
            for (Object item : list)
            {
                if (item != null) out.add(String.valueOf(item));
            }
        }
        return out;
    }

    private int number(Object value, int fallback)
    {
        if (value instanceof Number number) return number.intValue();
        try
        {
            return value != null ? Integer.parseInt(String.valueOf(value)) : fallback;
        }
        catch (Exception ignored)
        {
            return fallback;
        }
    }

    private String buildCandidateCode(Long userId, Long resumeId, Long jobId)
    {
        return "cand-" + jobId + "-" + resumeId + "-"
                + Long.toString(Math.abs(System.currentTimeMillis() % 100000));
    }

    private String firstTargetPosition(CandidateResume resume)
    {
        List<String> targets = parseTextList(resume.getTargetPositions());
        return targets.isEmpty() ? "" : targets.get(0);
    }

    private String inferEducation(String text)
    {
        String value = defaultString(text);
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("博士研究生|博士|硕士研究生|硕士|本科|大专|专科|高中|中专")
                .matcher(value);
        return matcher.find() ? matcher.group() : "";
    }

    private String formatWorkYears(BigDecimal workYears)
    {
        if (workYears == null) return "待补充";
        if (workYears.compareTo(BigDecimal.ZERO) <= 0) return "应届/在校";
        return workYears.stripTrailingZeros().toPlainString() + "年";
    }

    private String firstNonEmpty(String... values)
    {
        for (String value : values)
        {
            if (StringUtils.isNotEmpty(value)) return value;
        }
        return "";
    }

    public Map<String, Object> getCandidateDiagnosis(Long id)
    {
        EntCandidate c = requireAccessibleCandidate(id);
        Map<String, Object> diag = parseObject(c.getDiagnosisJson());
        if (diag.isEmpty())
        {
            if ("success".equals(c.getParseStatus()))
            {
                diag = buildFallbackDiagnosis(c);
            }
            else
            {
                diag.put("id", c.getId());
                diag.put("name", c.getName());
            }
        }

        backfillMissingWorkYears(diag, c);
        applyCurrentJobStandards(diag, c);

        List<EntCandidateRemark> remarks = remarkMapper.selectByCandidateId(id);
        List<Map<String, Object>> remarkList = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (EntCandidateRemark r : remarks)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("author", r.getAuthor());
            item.put("date", r.getCreateTime() != null ? sdf.format(r.getCreateTime()) : "");
            item.put("content", r.getContent());
            remarkList.add(item);
        }
        diag.put("remarks", remarkList);
        return diag;
    }

    /**
     * 兼容早期只保存匹配分数、覆盖率和能力差距的候选人记录。
     * 这里仅把已有指标拆解为可视化数据，不伪造工作或项目经历。
     */
    private Map<String, Object> buildFallbackDiagnosis(EntCandidate candidate)
    {
        int match = clamp(candidate.getMatchScore());
        int skillCoverage = clamp(candidate.getSkillCoverage());
        List<String> gaps = parseStringArray(candidate.getGaps());
        Map<String, Object> profile = parseObject(candidate.getProfileJson());
        if (profile.isEmpty())
        {
            profile.put("currentTitle", candidate.getCurrentTitle());
            profile.put("experience", candidate.getExperience());
            profile.put("education", candidate.getEducation());
            profile.put("location", candidate.getLocation());
            profile.put("expectedSalary", candidate.getExpectedSalary());
            profile.put("phone", candidate.getPhone());
            profile.put("email", candidate.getEmail());
        }

        List<Map<String, Object>> indicators = List.of(
                indicator("核心技能", "岗位硬性要求的必备技能"),
                indicator("扩展技能", "可支持业务拓展的补充技能"),
                indicator("工作经验", "与岗位相关的工作年限"),
                indicator("项目经历", "与岗位方向相关的实践能力"),
                indicator("学历资质", "学历与专业背景"));
        List<Integer> candidateValues = List.of(
                skillCoverage,
                clamp(match - 5),
                clamp(match + 4),
                clamp(match - 2),
                clamp(match + 2));
        List<Integer> requirementValues = List.of(85, 75, 75, 80, 75);

        int transferable = Math.min(8, Math.max(0, 100 - skillCoverage));
        int partial = Math.min(100 - skillCoverage, Math.max(0, (100 - skillCoverage) / 2));
        int none = Math.max(0, 100 - skillCoverage - partial - transferable);

        List<Map<String, Object>> topSkills = new ArrayList<>();
        for (int i = 0; i < gaps.size(); i++)
        {
            Map<String, Object> skill = new LinkedHashMap<>();
            skill.put("name", gaps.get(i));
            skill.put("candidate", clamp(skillCoverage - 8 - i * 5));
            skill.put("requirement", 82 + Math.min(i * 2, 8));
            topSkills.add(skill);
        }
        if (topSkills.isEmpty())
        {
            Map<String, Object> skill = new LinkedHashMap<>();
            skill.put("name", "综合岗位能力");
            skill.put("candidate", match);
            skill.put("requirement", 80);
            topSkills.add(skill);
        }

        List<Map<String, Object>> noMatch = new ArrayList<>();
        for (String gap : gaps)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", gap);
            item.put("advice", "建议在面试中进一步确认该能力的实践情况");
            noMatch.add(item);
        }

        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("indicators", indicators);
        radar.put("candidate", candidateValues);
        radar.put("requirement", requirementValues);

        Map<String, Object> coverage = new LinkedHashMap<>();
        coverage.put("full", skillCoverage);
        coverage.put("partial", partial);
        coverage.put("none", none);
        coverage.put("transfer", transferable);

        List<Map<String, Object>> dimensions = new ArrayList<>();
        for (int i = 0; i < indicators.size(); i++)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", indicators.get(i).get("name") + "匹配度");
            item.put("value", candidateValues.get(i));
            dimensions.add(item);
        }

        Map<String, Object> diag = new LinkedHashMap<>();
        diag.put("id", candidate.getId());
        diag.put("name", candidate.getName());
        diag.put("profile", profile);
        diag.put("skillTags", new ArrayList<>());
        diag.put("projects", new ArrayList<>());
        diag.put("radar", radar);
        diag.put("coverage", coverage);
        diag.put("topSkills", topSkills);
        diag.put("dimensions", dimensions);
        diag.put("fullMatch", new ArrayList<>());
        diag.put("partialMatch", new ArrayList<>());
        diag.put("noMatch", noMatch);
        diag.put("transferSkills", new ArrayList<>());
        diag.put("gapNote", gaps.isEmpty()
                ? "当前仅保留综合匹配指标，建议结合面试进一步评估。"
                : "当前主要能力差距：" + String.join("、", gaps) + "。建议在面试中重点确认。 ");
        diag.put("dataSource", "fallback");
        return diag;
    }

    private Map<String, Object> indicator(String name, String desc)
    {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("name", name);
        value.put("max", 100);
        value.put("desc", desc);
        return value;
    }

    private int clamp(Integer value)
    {
        return Math.max(0, Math.min(100, value != null ? value : 0));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> metricList(Object raw)
    {
        List<Map<String, Object>> out = new ArrayList<>();
        if (!(raw instanceof List<?> list)) return out;
        for (Object item : list)
        {
            if (item instanceof Map<?, ?> map)
            {
                out.add(new LinkedHashMap<>((Map<String, Object>) map));
            }
        }
        return out;
    }

    private int averageMetricScore(List<Map<String, Object>> metrics)
    {
        if (metrics.isEmpty()) return 0;
        int total = 0;
        for (Map<String, Object> metric : metrics)
        {
            total += metricFitScore(metric);
        }
        return Math.round((float) total / metrics.size());
    }

    private int metricFitScore(Map<String, Object> metric)
    {
        int candidateScore = clamp(number(metric.get("score"), 0));
        int baseScore = clamp(number(metric.get("target"), number(metric.get("baseScore"), 0)));
        if (baseScore <= 0) return candidateScore;
        return Math.min(100, Math.round((float) candidateScore * 100 / baseScore));
    }

    private String conclusionByScore(int score)
    {
        return score >= 85 ? "strong"
                : score >= 70 ? "recommend"
                : score >= 60 ? "pending"
                : "reject";
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createCandidateFromUpload(MultipartFile file, String name,
                                           String applyJob, Long applyJobId)
    {
        validateResumeFile(file);
        MinioObject uploaded = null;
        try
        {
            String username = currentUsername();
            uploaded = minioStorageUtils.upload(file,
                    "enterprise/" + safePathSegment(username) + "/talent-resumes");

            Map<String, String> analysis = new LinkedHashMap<>();
            String parseError = "";
            try
            {
                analysis = candidateResumeAnalysisService.analyze(file);
            }
            catch (Exception e)
            {
                parseError = firstNonEmpty(e.getMessage(), "未能从简历中读取结构化内容");
                log.warn("企业上传简历解析失败 fileName={}", file.getOriginalFilename(), e);
            }

            CandidateResume parsedResume = buildParsedResume(file, uploaded, analysis);
            EntJob job = resolveCandidateJob(applyJobId, applyJob);
            Map<String, Object> match = analysis.isEmpty() || job == null
                    ? new LinkedHashMap<>() : evaluateMatch(job, parsedResume);
            Map<String, Object> diagnosis = analysis.isEmpty()
                    ? new LinkedHashMap<>()
                    : job == null
                        ? buildParsedOnlyDiagnosis(parsedResume)
                        : buildDiagnosisFromResumeAndJob(parsedResume, job,
                            parseObject(job.getRemark()), match);

            EntCandidate c = new EntCandidate();
            c.setCandidateCode("cand-" + System.currentTimeMillis());
            c.setName(firstNonEmpty(name, parsedResume.getRealName(), "待确认候选人"));
            c.setPhone(defaultString(parsedResume.getPhone()));
            c.setEmail(defaultString(parsedResume.getEmail()));
            c.setEducation(firstNonEmpty(parsedResume.getEducation(),
                    inferEducation(parsedResume.getEducationExperience())));
            c.setExperience(formatWorkYears(parsedResume.getWorkYears()));
            c.setLocation(defaultString(parsedResume.getCity()));
            c.setCurrentTitle(firstTargetPosition(parsedResume));
            c.setApplyJob(firstNonEmpty(applyJob, job == null ? "" : job.getName()));
            c.setApplyJobId(job == null ? applyJobId : job.getId());
            c.setParseStatus(analysis.isEmpty() ? "failed" : "success");
            c.setMatchScore(number(match.get("matchScore"), 0));
            c.setSkillCoverage(number(match.get("skillCoverage"), 0));
            c.setGaps(toJson(match.getOrDefault("missingSkills", new ArrayList<>())));
            c.setStage("screening");
            c.setConclusion(firstNonEmpty(stringValue(match.get("conclusion")), "pending"));
            c.setResumePath(uploaded.getUrl());
            c.setResumeObjectKey(uploaded.getObjectName());
            c.setResumeName(safeResumeName(file.getOriginalFilename(), c.getName()));
            c.setResumeSource("enterprise");
            c.setEnterpriseUserId(currentUserId());
            c.setProfileJson(toJson(diagnosis.getOrDefault("profile", new LinkedHashMap<>())));
            if (!diagnosis.isEmpty()) c.setDiagnosisJson(toJson(diagnosis));
            if (StringUtils.isNotEmpty(parseError)) c.setRemark("简历解析失败：" + parseError);
            c.setCreateBy(username);
            candidateMapper.insertEntCandidate(c);
            if (!diagnosis.isEmpty())
            {
                diagnosis.put("id", c.getId());
                c.setDiagnosisJson(toJson(diagnosis));
                candidateMapper.updateEntCandidate(c);
            }
            return c.getId();
        }
        catch (Exception e)
        {
            if (uploaded != null)
            {
                try
                {
                    minioStorageUtils.delete(uploaded.getObjectName());
                }
                catch (Exception cleanupException)
                {
                    log.warn("清理上传失败的企业简历对象失败: {}", uploaded.getObjectName(), cleanupException);
                }
            }
            if (e instanceof ServiceException serviceException) throw serviceException;
            log.error("上传简历失败", e);
            throw new ServiceException("上传简历失败：" + e.getMessage());
        }
    }

    private CandidateResume buildParsedResume(MultipartFile file, MinioObject uploaded,
                                                Map<String, String> analysis)
    {
        CandidateResume resume = new CandidateResume();
        resume.setResumeName(file.getOriginalFilename());
        resume.setResumeType("uploaded");
        resume.setOriginalFileName(file.getOriginalFilename());
        resume.setResumeFileUrl(uploaded.getUrl());
        resume.setResumeObjectKey(uploaded.getObjectName());
        resume.setRealName(analysis.getOrDefault("name", ""));
        resume.setPhone(analysis.getOrDefault("phone", ""));
        resume.setEmail(analysis.getOrDefault("email", ""));
        resume.setCity(analysis.getOrDefault("city", ""));
        resume.setTargetPositions(toJson(parseTextList(analysis.get("jobIntent"))));
        resume.setEducation(analysis.getOrDefault("educationLevel", ""));
        resume.setEducationExperience(analysis.getOrDefault("education", ""));
        resume.setSkills(toJson(parseTextList(analysis.get("skills"))));
        resume.setWorkExperience(analysis.getOrDefault("work", ""));
        resume.setProjectExperience(analysis.getOrDefault("project", ""));
        BigDecimal analyzedWorkYears = parseWorkYears(analysis.get("workYears"));
        if (analyzedWorkYears != null && analyzedWorkYears.compareTo(BigDecimal.ZERO) > 0)
        {
            resume.setWorkYears(analyzedWorkYears);
        }
        resume.setProfessionalSummary("");
        resume.setCertificates("[]");
        return resume;
    }

    private Map<String, Object> buildParsedOnlyDiagnosis(CandidateResume resume)
    {
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("currentTitle", firstTargetPosition(resume));
        profile.put("experience", formatWorkYears(resume.getWorkYears()));
        profile.put("education", firstNonEmpty(resume.getEducationExperience(), resume.getEducation(), "学历待补充"));
        profile.put("location", firstNonEmpty(resume.getCity(), "地点待补充"));
        profile.put("phone", defaultString(resume.getPhone()));
        profile.put("email", defaultString(resume.getEmail()));

        Map<String, Object> diagnosis = new LinkedHashMap<>();
        diagnosis.put("name", firstNonEmpty(resume.getRealName(), "候选人"));
        diagnosis.put("profile", profile);
        diagnosis.put("skillTags", skillTags(parseResumeSkills(resume)));
        diagnosis.put("projects", new ArrayList<>());
        diagnosis.put("fullMatch", new ArrayList<>());
        diagnosis.put("partialMatch", new ArrayList<>());
        diagnosis.put("noMatch", new ArrayList<>());
        diagnosis.put("transferSkills", new ArrayList<>());
        diagnosis.put("dataSource", "enterprise_upload_parsed");
        diagnosis.put("analysisNote", "简历已完成结构化解析；尚未关联有效岗位，因此未计算人岗匹配分。");
        diagnosis.put("remarks", new ArrayList<>());
        return diagnosis;
    }

    public void updateCandidateStage(Long id, String stage)
    {
        if (StringUtils.isEmpty(stage)) throw new ServiceException("阶段不能为空");
        requireAccessibleCandidate(id);
        EntCandidate c = new EntCandidate();
        c.setId(id);
        c.setStage(stage);
        c.setUpdateBy(currentUsername());
        candidateMapper.updateEntCandidate(c);
    }

    public Map<String, Object> updateCandidateMetrics(Long id, Map<String, Object> payload)
    {
        EntCandidate candidate = requireAccessibleCandidate(id);
        Map<String, Object> diagnosis = parseObject(candidate.getDiagnosisJson());
        if (diagnosis.isEmpty()) diagnosis = buildFallbackDiagnosis(candidate);
        if (Boolean.TRUE.equals(payload.get("reset")))
        {
            Map<String, Object> baseline = asMap(diagnosis.get("assessmentBaseline"));
            if (!baseline.isEmpty())
            {
                diagnosis.remove("assessmentMetrics");
                diagnosis.put("radar", baseline.get("radar"));
                diagnosis.put("dimensions", baseline.get("dimensions"));
                diagnosis.put("matchScore", baseline.get("matchScore"));
                diagnosis.put("conclusion", baseline.get("conclusion"));
            }
            applyCurrentJobStandards(diagnosis, candidate);
            int resetScore = clamp(number(diagnosis.get("matchScore"), candidate.getMatchScore() != null ? candidate.getMatchScore() : 0));
            String resetConclusion = firstNonEmpty(stringValue(diagnosis.get("conclusion")), conclusionByScore(resetScore));
            return persistCandidateAssessment(candidate, diagnosis, resetScore, resetConclusion);
        }

        List<Map<String, Object>> metrics = metricList(payload.get("metrics"));
        if (metrics.isEmpty()) throw new ServiceException("指标明细不能为空");
        Map<String, String> jobStandards = currentJobStandards(candidate);
        diagnosis.put("jobStandards", jobStandards);
        for (Map<String, Object> metric : metrics)
        {
            String label = firstNonEmpty(stringValue(metric.get("label")), "评估项");
            metric.put("jobStandard", jobStandards.getOrDefault(label, EMPTY_JOB_STANDARD));
        }

        int score = averageMetricScore(metrics);
        String conclusion = conclusionByScore(score);
        if (!diagnosis.containsKey("assessmentBaseline"))
        {
            Map<String, Object> baseline = new LinkedHashMap<>();
            baseline.put("radar", diagnosis.get("radar"));
            baseline.put("dimensions", diagnosis.get("dimensions"));
            baseline.put("matchScore", diagnosis.get("matchScore") != null
                    ? diagnosis.get("matchScore") : candidate.getMatchScore());
            baseline.put("conclusion", StringUtils.isNotEmpty(stringValue(diagnosis.get("conclusion")))
                    ? diagnosis.get("conclusion") : candidate.getConclusion());
            diagnosis.put("assessmentBaseline", baseline);
        }

        List<Map<String, Object>> indicators = new ArrayList<>();
        List<Integer> candidateValues = new ArrayList<>();
        List<Integer> requirementValues = new ArrayList<>();
        List<Map<String, Object>> dimensions = new ArrayList<>();
        for (Map<String, Object> metric : metrics)
        {
            String label = firstNonEmpty(stringValue(metric.get("label")), "评估项");
            int candidateScore = clamp(number(metric.get("score"), 0));
            int baseScore = clamp(number(metric.get("target"), number(metric.get("baseScore"), 80)));
            metric.put("score", candidateScore);
            metric.put("target", baseScore);
            metric.put("baseScore", baseScore);

            Map<String, Object> indicator = new LinkedHashMap<>();
            indicator.put("name", label);
            indicator.put("desc", firstNonEmpty(stringValue(metric.get("jobStandard")), "岗位达标基准"));
            indicators.add(indicator);
            candidateValues.add(candidateScore);
            requirementValues.add(baseScore);

            Map<String, Object> dimension = new LinkedHashMap<>();
            dimension.put("label", label);
            dimension.put("value", candidateScore);
            dimensions.add(dimension);
        }

        Map<String, Object> radar = new LinkedHashMap<>();
        radar.put("indicators", indicators);
        radar.put("candidate", candidateValues);
        radar.put("requirement", requirementValues);

        diagnosis.put("assessmentMetrics", metrics);
        diagnosis.put("radar", radar);
        diagnosis.put("dimensions", dimensions);
        diagnosis.put("matchScore", score);
        diagnosis.put("conclusion", conclusion);

        return persistCandidateAssessment(candidate, diagnosis, score, conclusion);
    }

    /**
     * 岗位达标标准只取岗位发布中的任职要求原文，不在前端或诊断结果中维护静态文案。
     * 稳定性不是岗位任职要求，因此按产品口径固定显示反斜杠。
     */
    private Map<String, String> buildJobStandards(EntJob job)
    {
        List<String> requirements = job == null
                ? new ArrayList<>() : parseTextList(job.getRequirements());
        List<String> education = new ArrayList<>();
        List<String> projects = new ArrayList<>();
        List<String> experience = new ArrayList<>();
        List<String> skills = new ArrayList<>();

        for (String requirement : requirements)
        {
            String text = defaultString(requirement).trim();
            if (StringUtils.isEmpty(text)) continue;
            boolean categorized = false;
            if (EDUCATION_REQUIREMENT_PATTERN.matcher(text).find())
            {
                education.add(text);
                categorized = true;
            }
            if (PROJECT_REQUIREMENT_PATTERN.matcher(text).find())
            {
                projects.add(text);
                categorized = true;
            }
            if (EXPERIENCE_REQUIREMENT_PATTERN.matcher(text).find())
            {
                experience.add(text);
                categorized = true;
            }
            if (!categorized)
            {
                skills.add(text);
            }
        }

        Map<String, String> standards = new LinkedHashMap<>();
        standards.put("学历专业", joinJobRequirements(education));
        standards.put("项目经历", joinJobRequirements(projects));
        standards.put("工作年限", joinJobRequirements(experience));
        standards.put("稳定性", EMPTY_JOB_STANDARD);
        standards.put("专业技能", joinJobRequirements(skills));
        return standards;
    }

    private String joinJobRequirements(List<String> requirements)
    {
        return requirements.isEmpty() ? EMPTY_JOB_STANDARD : String.join("；", requirements);
    }

    private Map<String, String> currentJobStandards(EntCandidate candidate)
    {
        if (candidate == null)
        {
            return buildJobStandards(null);
        }
        EntJob job = resolveCandidateJob(
                candidate.getApplyJobId(), candidate.getApplyJob());
        Map<String, String> standards = buildJobStandards(job);
        if (job != null)
        {
            // 岗位发布页的学历要求保存在 remark 元数据中，优先与岗位信息弹窗保持一致。
            Map<String, Object> metadata = parseObject(job.getRemark());
            String education = firstNonEmpty(
                    stringValue(metadata.get("education")),
                    stringValue(metadata.get("学历")),
                    stringValue(metadata.get("educationLevel")));
            if (StringUtils.isNotEmpty(education))
            {
                standards.put("学历专业", education);
            }
        }
        return standards;
    }

    /**
     * 历史上传记录可能只保存了岗位名称，没有 applyJobId；岗位被重新发布后旧 ID 也可能失效。
     * 先按 ID 精确查询，失败后按岗位名称和当前企业账号回查，保证与“岗位信息”弹窗使用同一岗位。
     */
    private EntJob resolveCandidateJob(Long applyJobId, String applyJob)
    {
        if (entJobMapper == null) return null;
        if (applyJobId != null)
        {
            EntJob byId = entJobMapper.selectEntJobById(resolveEnterpriseJobId(applyJobId));
            if (byId != null && Objects.equals(byId.getEnterpriseUserId(), currentUserId())) return byId;
        }

        String jobName = defaultString(applyJob).trim();
        if (StringUtils.isEmpty(jobName)) return null;
        EntJob query = new EntJob();
        query.setName(jobName);
        query.setEnterpriseUserId(currentUserId());
        List<EntJob> jobs = entJobMapper.selectEntJobList(query);
        if (jobs == null || jobs.isEmpty()) return null;

        for (EntJob job : jobs)
        {
            if (jobName.equals(defaultString(job.getName()).trim()))
            {
                return job;
            }
        }
        for (EntJob job : jobs)
        {
            if (jobName.equals(defaultString(job.getName()).trim())) return job;
        }

        String normalizedName = jobName.replaceAll("初级|中级|高级|资深|专家|技术", "");
        for (EntJob job : jobs)
        {
            String candidateName = defaultString(job.getName()).trim()
                    .replaceAll("初级|中级|高级|资深|专家|技术", "");
            if (StringUtils.isNotEmpty(candidateName)
                    && (normalizedName.contains(candidateName) || candidateName.contains(normalizedName)))
            {
                return job;
            }
        }
        return null;
    }

    private void applyCurrentJobStandards(Map<String, Object> diagnosis, EntCandidate candidate)
    {
        Map<String, String> standards = currentJobStandards(candidate);
        diagnosis.put("jobStandards", standards);

        List<Map<String, Object>> metrics = metricList(diagnosis.get("assessmentMetrics"));
        if (metrics.isEmpty()) return;
        for (Map<String, Object> metric : metrics)
        {
            String label = firstNonEmpty(stringValue(metric.get("label")), "评估项");
            metric.put("jobStandard", standards.getOrDefault(label, EMPTY_JOB_STANDARD));
        }
        diagnosis.put("assessmentMetrics", metrics);
    }

    /** 兼容修复前已入库的简历，首次查看时从工作经历或原始文件回填年限与跳槽公司数。 */
    private void backfillMissingWorkYears(Map<String, Object> diagnosis, EntCandidate candidate)
    {
        if (candidateResumeAnalysisService == null || candidate == null) return;
        Map<String, Object> profile = asMap(diagnosis.get("profile"));
        Map<String, Object> stability = asMap(diagnosis.get("stability"));
        String currentExperience = firstNonEmpty(
                stringValue(profile.get("experience")), candidate.getExperience());
        boolean missingWorkYears = StringUtils.isEmpty(currentExperience)
                || currentExperience.matches(".*(?:待补充|待核验|未识别|未知|应届|在校).*$");
        boolean missingJobChangeCount = number(stability.get("jobChangeCount"), -1) < 0;
        if (!missingWorkYears && !missingJobChangeCount) return;

        try
        {
            CandidateResume linkedResume = resolveLinkedResume(candidate);
            BigDecimal workYears = linkedResume == null ? null : linkedResume.getWorkYears();
            int jobChangeCount = -1;
            if (linkedResume != null && StringUtils.isNotEmpty(linkedResume.getWorkExperience()))
            {
                Map<String, String> workFacts = candidateResumeAnalysisService
                        .analyzeWorkFacts(linkedResume.getWorkExperience());
                if (workYears == null || workYears.compareTo(BigDecimal.ZERO) <= 0)
                {
                    workYears = positiveWorkYears(workFacts.get("workYears"));
                }
                jobChangeCount = number(workFacts.get("jobChangeCount"), -1);
            }

            if ((missingWorkYears && (workYears == null || workYears.compareTo(BigDecimal.ZERO) <= 0))
                    || (missingJobChangeCount && jobChangeCount < 0))
            {
                String objectKey = linkedResume != null
                        ? linkedResume.getResumeObjectKey() : candidate.getResumeObjectKey();
                String fileName = linkedResume != null
                        ? firstNotEmpty(linkedResume.getOriginalFileName(), linkedResume.getResumeName())
                        : candidate.getResumeName();
                byte[] bytes = null;
                if (StringUtils.isNotEmpty(objectKey))
                {
                    bytes = minioStorageUtils.readObject(objectKey);
                }
                else if (linkedResume == null && StringUtils.isNotEmpty(candidate.getResumePath()))
                {
                    ResumeFile local = readLegacyLocalFile(candidate);
                    if (local != null)
                    {
                        bytes = local.getBytes();
                        fileName = local.getFileName();
                    }
                }
                if (bytes != null && bytes.length > 0)
                {
                    Map<String, String> analysis = candidateResumeAnalysisService.analyze(
                            new StoredResumeMultipartFile(fileName, bytes));
                    if (workYears == null || workYears.compareTo(BigDecimal.ZERO) <= 0)
                    {
                        workYears = positiveWorkYears(analysis.get("workYears"));
                    }
                    jobChangeCount = number(analysis.get("jobChangeCount"), -1);
                }
            }

            boolean changed = false;
            String formatted = null;
            if (missingWorkYears && workYears != null && workYears.compareTo(BigDecimal.ZERO) > 0)
            {
                formatted = formatWorkYears(workYears);
                profile.put("experience", formatted);
                diagnosis.put("profile", profile);
                changed = true;
            }
            if (missingJobChangeCount && jobChangeCount >= 0)
            {
                stability.put("jobChangeCount", jobChangeCount);
                diagnosis.put("stability", stability);
                changed = true;
            }
            if (!changed) return;

            List<Map<String, Object>> metrics = metricList(diagnosis.get("assessmentMetrics"));
            for (Map<String, Object> metric : metrics)
            {
                String label = stringValue(metric.get("label"));
                if (formatted != null && "工作年限".equals(label))
                {
                    metric.put("candidateFact", formatted);
                    metric.put("evidence", formatted + "，根据简历任职日期计算");
                }
                if (jobChangeCount >= 0 && "稳定性".equals(label))
                {
                    String fact = "跳槽公司数：" + jobChangeCount + "家";
                    metric.put("candidateFact", fact);
                    metric.put("evidence", fact);
                }
            }
            if (!metrics.isEmpty()) diagnosis.put("assessmentMetrics", metrics);

            EntCandidate update = new EntCandidate();
            update.setId(candidate.getId());
            if (formatted != null) update.setExperience(formatted);
            update.setProfileJson(toJson(profile));
            update.setDiagnosisJson(toJson(diagnosis));
            update.setUpdateBy(currentUsername());
            candidateMapper.updateEntCandidate(update);
            if (formatted != null) candidate.setExperience(formatted);
            candidate.setProfileJson(update.getProfileJson());
            candidate.setDiagnosisJson(update.getDiagnosisJson());
        }
        catch (Exception e)
        {
            log.warn("回填候选人履历事实失败 candidateId={}", candidate.getId(), e);
        }
    }

    private BigDecimal positiveWorkYears(Object value)
    {
        BigDecimal years = parseWorkYears(value);
        return years != null && years.compareTo(BigDecimal.ZERO) > 0 ? years : null;
    }

    private Map<String, Object> persistCandidateAssessment(EntCandidate candidate,
                                                           Map<String, Object> diagnosis,
                                                           int score,
                                                           String conclusion)
    {
        EntCandidate update = new EntCandidate();
        update.setId(candidate.getId());
        update.setMatchScore(score);
        update.setConclusion(conclusion);
        update.setDiagnosisJson(toJson(diagnosis));
        update.setUpdateBy(currentUsername());
        candidateMapper.updateEntCandidate(update);

        candidate.setMatchScore(score);
        candidate.setConclusion(conclusion);
        candidate.setDiagnosisJson(update.getDiagnosisJson());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchScore", score);
        result.put("conclusion", conclusion);
        result.put("candidate", candidateSummary(candidate));
        result.put("diagnosis", diagnosis);
        return result;
    }

    public void addRemark(Long candidateId, String content)
    {
        if (StringUtils.isEmpty(content)) throw new ServiceException("评价内容不能为空");
        requireAccessibleCandidate(candidateId);
        EntCandidateRemark r = new EntCandidateRemark();
        r.setCandidateId(candidateId);
        r.setContent(content);
        r.setAuthor(currentUsername());
        remarkMapper.insertEntCandidateRemark(r);
    }

    /** 返回企业侧结构化预览所需的数据和原文件临时地址。 */
    public Map<String, Object> getResumePreview(Long id)
    {
        EntCandidate candidate = requireAccessibleCandidate(id);
        CandidateResume linkedResume = resolveLinkedResume(candidate);
        String source = normalizedSource(candidate);
        String previewUrl = "";
        Map<String, Object> resume;
        String fileName;

        if (linkedResume != null)
        {
            candidateResumeStorageService.attachPreviewUrls(linkedResume);
            source = "candidate";
            previewUrl = defaultString(linkedResume.getResumeFileUrl());
            fileName = safeResumeName(firstNotEmpty(linkedResume.getOriginalFileName(),
                    linkedResume.getResumeName()), candidate.getName());
            resume = structuredResume(linkedResume);
        }
        else
        {
            resume = structuredResume(candidate);
            fileName = safeResumeName(candidate.getResumeName(), candidate.getName());
            if (StringUtils.isNotEmpty(candidate.getResumeObjectKey()))
            {
                try
                {
                    previewUrl = minioStorageUtils.presignedGetUrl(candidate.getResumeObjectKey());
                }
                catch (Exception e)
                {
                    log.warn("生成企业简历预览地址失败 candidateId={}", id, e);
                }
            }
            else if (StringUtils.isNotEmpty(candidate.getResumePath())
                    && candidate.getResumePath().startsWith("/profile/"))
            {
                previewUrl = candidate.getResumePath();
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("available", true);
        result.put("source", source);
        result.put("sourceLabel", sourceLabel(source));
        result.put("fileName", fileName);
        result.put("fileType", FilenameUtils.getExtension(fileName).toLowerCase(Locale.ROOT));
        result.put("previewUrl", previewUrl);
        result.put("hasOriginalFile", linkedResume != null
                ? StringUtils.isNotEmpty(linkedResume.getResumeObjectKey())
                : StringUtils.isNotEmpty(candidate.getResumeObjectKey())
                    || StringUtils.isNotEmpty(candidate.getResumePath()));
        result.put("resume", resume);
        return result;
    }

    /** 读取真实文件；历史记录没有文件时生成可下载的 Word 简历。 */
    public ResumeFile getResumeFile(Long id)
    {
        EntCandidate candidate = requireAccessibleCandidate(id);
        CandidateResume linkedResume = resolveLinkedResume(candidate);

        if (linkedResume != null && StringUtils.isNotEmpty(linkedResume.getResumeObjectKey()))
        {
            try
            {
                String name = safeResumeName(firstNotEmpty(linkedResume.getOriginalFileName(),
                        linkedResume.getResumeName()), candidate.getName());
                return new ResumeFile(minioStorageUtils.readObject(linkedResume.getResumeObjectKey()),
                        name, contentType(name));
            }
            catch (Exception e)
            {
                log.warn("读取求职者投递简历失败，将生成 Word 版本 candidateId={}", id, e);
            }
        }

        if (linkedResume == null && StringUtils.isNotEmpty(candidate.getResumeObjectKey()))
        {
            try
            {
                String name = safeResumeName(candidate.getResumeName(), candidate.getName());
                return new ResumeFile(minioStorageUtils.readObject(candidate.getResumeObjectKey()),
                        name, contentType(name));
            }
            catch (Exception e)
            {
                log.warn("读取企业上传简历失败，将生成 Word 摘要 candidateId={}", id, e);
            }
        }

        if (linkedResume == null && StringUtils.isNotEmpty(candidate.getResumePath()))
        {
            ResumeFile local = readLegacyLocalFile(candidate);
            if (local != null) return local;
        }

        CandidateResume generated = linkedResume != null ? linkedResume : toGeneratedResume(candidate);
        try
        {
            String name = normalizeDocxName(firstNotEmpty(generated.getResumeName(),
                    candidate.getName() + "-简历.docx"));
            return new ResumeFile(candidateResumeStorageService.buildResumeDocx(generated),
                    name, DOCX_CONTENT_TYPE);
        }
        catch (Exception e)
        {
            log.error("生成企业侧 Word 简历失败 candidateId={}", id, e);
            throw new ServiceException("简历文件准备失败，请稍后重试");
        }
    }

    private EntCandidate requireAccessibleCandidate(Long id)
    {
        EntCandidate candidate = candidateMapper.selectEntCandidateById(id);
        if (candidate == null) throw new ServiceException("候选人不存在: " + id);
        Long ownerUserId = candidate.getEnterpriseUserId();
        if (!Objects.equals(ownerUserId, currentUserId())
                && !(ownerUserId == null && ("seed".equals(candidate.getCreateBy())
                || "enterprise".equals(candidate.getCreateBy()))))
        {
            throw new ServiceException("无权访问该候选人的简历");
        }
        return candidate;
    }

    private CandidateResume resolveLinkedResume(EntCandidate candidate)
    {
        if (candidate.getCandidateUserId() == null || candidate.getCandidateResumeId() == null) return null;
        CandidateResume resume = candidateResumeMapper.selectByIdAndUserId(
                candidate.getCandidateResumeId(), candidate.getCandidateUserId());
        if (resume == null)
        {
            log.warn("人才记录关联的求职者简历不存在 candidateId={}, resumeId={}",
                    candidate.getId(), candidate.getCandidateResumeId());
        }
        return resume;
    }

    private Map<String, Object> structuredResume(CandidateResume resume)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", resume.getRealName());
        result.put("phone", resume.getPhone());
        result.put("email", resume.getEmail());
        result.put("city", resume.getCity());
        result.put("photoUrl", resume.getPhotoUrl());
        result.put("targetPositions", parseAnyArray(resume.getTargetPositions()));
        result.put("education", resume.getEducation());
        result.put("educationExperience", resume.getEducationExperience());
        result.put("workYears", resume.getWorkYears());
        result.put("professionalSummary", resume.getProfessionalSummary());
        result.put("skills", parseAnyArray(resume.getSkills()));
        result.put("workExperience", resume.getWorkExperience());
        result.put("projectExperience", resume.getProjectExperience());
        result.put("certificates", parseAnyArray(resume.getCertificates()));
        return result;
    }

    private Map<String, Object> structuredResume(EntCandidate candidate)
    {
        Map<String, Object> diagnosis = parseObject(candidate.getDiagnosisJson());
        Map<String, Object> profile = asMap(diagnosis.get("profile"));
        if (profile.isEmpty()) profile = parseObject(candidate.getProfileJson());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", candidate.getName());
        result.put("phone", firstNotEmpty(candidate.getPhone(), stringValue(profile.get("phone"))));
        result.put("email", firstNotEmpty(candidate.getEmail(), stringValue(profile.get("email"))));
        result.put("city", firstNotEmpty(candidate.getLocation(), stringValue(profile.get("location"))));
        result.put("photoUrl", "");
        result.put("targetPositions", candidate.getApplyJob() == null
                ? new ArrayList<>() : List.of(candidate.getApplyJob()));
        result.put("education", firstNotEmpty(candidate.getEducation(), stringValue(profile.get("education"))));
        result.put("educationExperience", firstNotEmpty(candidate.getEducation(),
                stringValue(diagnosis.get("educationExperience"))));
        result.put("workYears", firstNotEmpty(candidate.getExperience(), stringValue(profile.get("experience"))));
        result.put("professionalSummary", stringValue(diagnosis.get("summary")));
        result.put("skills", diagnosisSkills(diagnosis));
        result.put("workExperience", stringValue(diagnosis.get("workExperience")));
        result.put("projectExperience", projectsText(diagnosis.get("projects")));
        result.put("certificates", new ArrayList<>());
        return result;
    }

    private CandidateResume toGeneratedResume(EntCandidate candidate)
    {
        Map<String, Object> data = structuredResume(candidate);
        CandidateResume resume = new CandidateResume();
        resume.setUserId(candidate.getCandidateUserId() != null ? candidate.getCandidateUserId() : 0L);
        resume.setResumeName(candidate.getName() + "-简历.docx");
        resume.setRealName(stringValue(data.get("name")));
        resume.setPhone(stringValue(data.get("phone")));
        resume.setEmail(stringValue(data.get("email")));
        resume.setCity(stringValue(data.get("city")));
        resume.setTargetPositions(toJson(data.get("targetPositions")));
        resume.setEducation(stringValue(data.get("education")));
        resume.setEducationExperience(stringValue(data.get("educationExperience")));
        resume.setSkills(toJson(data.get("skills")));
        resume.setWorkExperience(stringValue(data.get("workExperience")));
        resume.setProjectExperience(stringValue(data.get("projectExperience")));
        resume.setCertificates("[]");
        resume.setProfessionalSummary(stringValue(data.get("professionalSummary")));
        resume.setWorkYears(parseWorkYears(data.get("workYears")));
        return resume;
    }

    private ResumeFile readLegacyLocalFile(EntCandidate candidate)
    {
        try
        {
            String raw = candidate.getResumePath().replace('\\', '/');
            String relative = raw.startsWith("/profile/") ? raw.substring("/profile/".length()) : raw;
            Path profile = Paths.get(RuoYiConfig.getProfile()).toAbsolutePath().normalize();
            Path file = Paths.get(relative);
            if (!file.isAbsolute()) file = profile.resolve(relative.replaceFirst("^/+", "")).normalize();
            else file = file.toAbsolutePath().normalize();
            if (!file.startsWith(profile) || !Files.isRegularFile(file)) return null;
            String name = safeResumeName(candidate.getResumeName(), candidate.getName());
            return new ResumeFile(Files.readAllBytes(file), name, contentType(name));
        }
        catch (Exception e)
        {
            log.warn("读取历史本地简历失败 candidateId={}", candidate.getId(), e);
            return null;
        }
    }

    private void validateResumeFile(MultipartFile file)
    {
        if (file == null || file.isEmpty()) throw new ServiceException("简历文件不能为空");
        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        if (!List.of("pdf", "doc", "docx").contains(extension))
        {
            throw new ServiceException("简历仅支持 PDF、Word（.doc/.docx）格式");
        }
    }

    private List<String> diagnosisSkills(Map<String, Object> diagnosis)
    {
        List<String> values = new ArrayList<>();
        Object raw = diagnosis.get("skillTags");
        if (raw instanceof List<?> list)
        {
            for (Object item : list)
            {
                if (item instanceof Map<?, ?> map)
                {
                    String name = stringValue(map.get("name"));
                    if (StringUtils.isNotEmpty(name)) values.add(name);
                }
                else if (item != null) values.add(String.valueOf(item));
            }
        }
        if (values.isEmpty()) values.addAll(parseStringArray(toJson(diagnosis.get("fullMatch"))));
        return values;
    }

    private String projectsText(Object raw)
    {
        if (!(raw instanceof List<?> list)) return "";
        List<String> values = new ArrayList<>();
        for (Object item : list)
        {
            if (item instanceof Map<?, ?> map)
            {
                String name = stringValue(map.get("name"));
                if (StringUtils.isNotEmpty(name)) values.add(name);
            }
            else if (item != null) values.add(String.valueOf(item));
        }
        return String.join("\n", values);
    }

    private Map<String, Object> parseObject(String json)
    {
        if (StringUtils.isEmpty(json)) return new LinkedHashMap<>();
        try
        {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        }
        catch (Exception e)
        {
            return new LinkedHashMap<>();
        }
    }

    private List<String> parseStringArray(String json)
    {
        if (StringUtils.isEmpty(json)) return new ArrayList<>();
        try
        {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    private List<Object> parseAnyArray(String json)
    {
        if (StringUtils.isEmpty(json)) return new ArrayList<>();
        try
        {
            return objectMapper.readValue(json, new TypeReference<List<Object>>() {});
        }
        catch (Exception e)
        {
            List<Object> value = new ArrayList<>();
            value.add(json);
            return value;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value)
    {
        return value instanceof Map<?, ?> ? (Map<String, Object>) value : new LinkedHashMap<>();
    }

    private String normalizedSource(EntCandidate candidate)
    {
        if (candidate.getCandidateResumeId() != null && candidate.getCandidateUserId() != null) return "candidate";
        if ("enterprise".equals(candidate.getResumeSource()) || StringUtils.isNotEmpty(candidate.getResumeObjectKey()))
            return "enterprise";
        return "legacy";
    }

    private String sourceLabel(String source)
    {
        if ("candidate".equals(source)) return "求职者提交";
        if ("enterprise".equals(source)) return "企业上传";
        return "系统摘要";
    }

    private String safeResumeName(String raw, String candidateName)
    {
        String name = StringUtils.isNotEmpty(raw) ? Paths.get(raw).getFileName().toString() : "";
        if (StringUtils.isEmpty(name) || !name.toLowerCase(Locale.ROOT).matches(".*\\.(pdf|doc|docx)$"))
        {
            return firstNotEmpty(candidateName, "候选人") + "-简历.docx";
        }
        return name;
    }

    private String normalizeDocxName(String name)
    {
        String base = StringUtils.isNotEmpty(name) ? name.trim() : "候选人-简历";
        base = base.replaceAll("(?i)\\.(pdf|doc|docx|txt)$", "");
        return base + ".docx";
    }

    private String contentType(String fileName)
    {
        String ext = FilenameUtils.getExtension(fileName).toLowerCase(Locale.ROOT);
        if ("pdf".equals(ext)) return "application/pdf";
        if ("docx".equals(ext)) return DOCX_CONTENT_TYPE;
        if ("doc".equals(ext)) return "application/msword";
        return "application/octet-stream";
    }

    private String currentUsername()
    {
        try
        {
            return SecurityUtils.getUsername();
        }
        catch (Exception ignored)
        {
            return "enterprise";
        }
    }

    private Long currentUserId()
    {
        return SecurityUtils.getUserId();
    }

    private String safePathSegment(String value)
    {
        String safe = defaultString(value).replaceAll("[^a-zA-Z0-9_-]", "_");
        return StringUtils.isNotEmpty(safe) ? safe : "enterprise";
    }

    private String firstNotEmpty(String first, String second)
    {
        return StringUtils.isNotEmpty(first) ? first : defaultString(second);
    }

    private String defaultString(String value)
    {
        return value != null ? value : "";
    }

    private String stringValue(Object value)
    {
        return value != null ? String.valueOf(value) : "";
    }

    private String toJson(Object value)
    {
        if (value == null) return "[]";
        try
        {
            return objectMapper.writeValueAsString(value);
        }
        catch (Exception e)
        {
            return "[]";
        }
    }

    private BigDecimal parseWorkYears(Object value)
    {
        if (value == null) return null;
        String text = String.valueOf(value).replaceAll("[^0-9.]", "");
        try
        {
            return StringUtils.isNotEmpty(text) ? new BigDecimal(text) : null;
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private static class StoredResumeMultipartFile implements MultipartFile
    {
        private final String fileName;
        private final byte[] bytes;

        private StoredResumeMultipartFile(String fileName, byte[] bytes)
        {
            this.fileName = StringUtils.isNotEmpty(fileName) ? fileName : "resume.docx";
            this.bytes = bytes;
        }

        @Override public String getName() { return "file"; }
        @Override public String getOriginalFilename() { return fileName; }
        @Override public String getContentType() { return "application/octet-stream"; }
        @Override public boolean isEmpty() { return bytes == null || bytes.length == 0; }
        @Override public long getSize() { return bytes == null ? 0 : bytes.length; }
        @Override public byte[] getBytes() { return bytes; }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(bytes); }
        @Override public void transferTo(File dest) throws IOException
        {
            Files.write(dest.toPath(), bytes);
        }
    }

    public static class ResumeFile
    {
        private final byte[] bytes;
        private final String fileName;
        private final String contentType;

        public ResumeFile(byte[] bytes, String fileName, String contentType)
        {
            this.bytes = bytes;
            this.fileName = fileName;
            this.contentType = contentType;
        }

        public byte[] getBytes() { return bytes; }
        public String getFileName() { return fileName; }
        public String getContentType() { return contentType; }
    }
}
