package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.io.FilenameUtils;
import org.iflytek.common.config.RuoYiConfig;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.file.MinioStorageUtils;
import org.iflytek.common.utils.file.MinioStorageUtils.MinioObject;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.EntCandidate;
import org.iflytek.system.domain.EntCandidateRemark;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EntCandidateMapper;
import org.iflytek.system.mapper.EntCandidateRemarkMapper;
import org.iflytek.system.service.candidate.CandidateResumeStorageService;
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

    @Autowired
    private EntCandidateMapper candidateMapper;

    @Autowired
    private EntCandidateRemarkMapper remarkMapper;

    @Autowired
    private CandidateResumeMapper candidateResumeMapper;

    @Autowired
    private CandidateResumeStorageService candidateResumeStorageService;

    @Autowired
    private MinioStorageUtils minioStorageUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Map<String, Object>> listCandidates(String stage, Long applyJobId, String name)
    {
        EntCandidate query = new EntCandidate();
        if (StringUtils.isNotEmpty(stage)) query.setStage(stage);
        if (applyJobId != null) query.setApplyJobId(applyJobId);
        if (StringUtils.isNotEmpty(name)) query.setName(name);
        query.setCreateBy(currentUsername());

        List<EntCandidate> rows = candidateMapper.selectEntCandidateList(query);
        List<Map<String, Object>> out = new ArrayList<>();
        for (EntCandidate c : rows)
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("candidateCode", c.getCandidateCode());
            item.put("name", c.getName());
            item.put("applyJob", c.getApplyJob());
            item.put("applyJobId", c.getApplyJobId());
            item.put("parseStatus", c.getParseStatus());
            item.put("matchScore", c.getMatchScore() != null ? c.getMatchScore() : 0);
            item.put("skillCoverage", c.getSkillCoverage() != null ? c.getSkillCoverage() : 0);
            item.put("gaps", parseStringArray(c.getGaps()));
            item.put("stage", c.getStage());
            item.put("conclusion", c.getConclusion());
            item.put("resumeSource", normalizedSource(c));
            item.put("hasResume", true);
            out.add(item);
        }
        return out;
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

            EntCandidate c = new EntCandidate();
            c.setCandidateCode("cand-" + System.currentTimeMillis());
            c.setName(StringUtils.isNotEmpty(name) ? name : "待解析候选人");
            c.setApplyJob(applyJob);
            c.setApplyJobId(applyJobId);
            c.setParseStatus("parsing");
            c.setMatchScore(0);
            c.setSkillCoverage(0);
            c.setGaps("[]");
            c.setStage("screening");
            c.setConclusion("pending");
            c.setResumePath(uploaded.getUrl());
            c.setResumeObjectKey(uploaded.getObjectName());
            c.setResumeName(safeResumeName(file.getOriginalFilename(), c.getName()));
            c.setResumeSource("enterprise");
            c.setCreateBy(username);
            candidateMapper.insertEntCandidate(c);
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
        String owner = candidate.getCreateBy();
        String username = currentUsername();
        if (StringUtils.isNotEmpty(owner) && !owner.equals(username)
                && !"seed".equals(owner) && !"enterprise".equals(owner))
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
