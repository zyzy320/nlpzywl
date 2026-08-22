package org.iflytek.web.controller.candidate;

import com.alibaba.fastjson2.JSON;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.file.MinioStorageUtils.MinioObject;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.service.candidate.CandidateResumeAnalysisService;
import org.iflytek.system.service.candidate.CandidateResumeStorageService;
import org.iflytek.system.service.enterprise.TalentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 当前登录求职者的结构化简历查询。
 */
@RestController
@RequestMapping("/candidate/resume")
public class CandidateResumeController
{
    private static final Logger log = LoggerFactory.getLogger(CandidateResumeController.class);

    @Autowired
    private CandidateResumeMapper candidateResumeMapper;

    @Autowired
    private CandidateResumeStorageService candidateResumeStorageService;

    @Autowired
    private CandidateResumeAnalysisService candidateResumeAnalysisService;

    @Autowired
    private TalentService talentService;

    @GetMapping("/current")
    public R<CandidateResume> current()
    {
        return R.ok(candidateResumeStorageService.attachPreviewUrls(
                candidateResumeMapper.selectDefaultByUserId(SecurityUtils.getUserId())));
    }

    @PostMapping
    public R<CandidateResume> create(@RequestBody CandidateResume resume) throws Exception
    {
        resume.setUserId(SecurityUtils.getUserId());
        resume.setIsDefault(candidateResumeMapper.selectByUserId(resume.getUserId()).isEmpty());
        String originalObjectKey = resume.getResumeObjectKey();
        try
        {
            candidateResumeStorageService.prepareForInsert(resume);
            candidateResumeMapper.insert(resume);
        }
        catch (Exception e)
        {
            if ((originalObjectKey == null || originalObjectKey.isEmpty())
                    && resume.getResumeObjectKey() != null)
            {
                candidateResumeStorageService.deleteResumeFile(resume.getResumeObjectKey());
            }
            throw e;
        }
        candidateResumeStorageService.attachPreviewUrls(resume);
        return R.ok(resume);
    }

    @PostMapping("/upload")
    public ResponseEntity<AjaxResult> uploadResume(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("请选择要上传的简历文件"));
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        if (!(lowerName.endsWith(".pdf") || lowerName.endsWith(".doc") || lowerName.endsWith(".docx")))
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("仅支持 PDF、DOC、DOCX 格式的简历"));
        }

        MinioObject object = null;
        try
        {
            Map<String, String> analysis = Collections.emptyMap();
            String analysisMessage = "";
            try
            {
                analysis = candidateResumeAnalysisService.analyze(file);
            }
            catch (Exception parseException)
            {
                analysisMessage = parseException.getMessage();
            }

            Long userId = SecurityUtils.getUserId();
            object = candidateResumeStorageService.uploadResumeFile(userId, file);
            String previewUrl = candidateResumeStorageService.previewUrl(object.getObjectName());
            CandidateResume resume = buildUploadedResume(userId, object, analysis);
            resume.setIsDefault(candidateResumeMapper.selectByUserId(userId).isEmpty());
            candidateResumeStorageService.prepareForInsert(resume);
            candidateResumeMapper.insert(resume);
            candidateResumeStorageService.attachPreviewUrls(resume);
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", previewUrl);
            ajax.put("previewUrl", previewUrl);
            ajax.put("storageUrl", object.getUrl());
            ajax.put("fileName", object.getObjectName());
            ajax.put("objectKey", object.getObjectName());
            ajax.put("newFileName", object.getObjectName());
            ajax.put("originalFilename", object.getOriginalName());
            ajax.put("contentType", object.getContentType());
            ajax.put("size", object.getSize());
            ajax.put("analysis", analysis);
            ajax.put("analysisMessage", analysisMessage);
            ajax.put("resume", resume);
            return ResponseEntity.ok(ajax);
        }
        catch (Exception e)
        {
            log.error("Resume upload failed, originalName={}, objectKey={}", originalName,
                    object == null ? "" : object.getObjectName(), e);
            if (object != null)
            {
                candidateResumeStorageService.deleteResumeFile(object.getObjectName());
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AjaxResult.error("简历上传或保存失败：" + e.getMessage()));
        }
    }

    @PostMapping("/photo")
    public ResponseEntity<AjaxResult> uploadPhoto(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("请选择要上传的照片"));
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        if (!(lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")))
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("个人照片仅支持 JPG、PNG 格式"));
        }
        if (file.getSize() > 5L * 1024 * 1024)
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("个人照片不能超过 5MB"));
        }
        try
        {
            MinioObject object = candidateResumeStorageService.uploadPhoto(SecurityUtils.getUserId(), file);
            String previewUrl = candidateResumeStorageService.previewUrl(object.getObjectName());
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", previewUrl);
            ajax.put("previewUrl", previewUrl);
            ajax.put("storageUrl", object.getUrl());
            ajax.put("fileName", object.getObjectName());
            ajax.put("objectKey", object.getObjectName());
            ajax.put("newFileName", object.getObjectName());
            ajax.put("originalFilename", object.getOriginalName());
            ajax.put("contentType", object.getContentType());
            ajax.put("size", object.getSize());
            return ResponseEntity.ok(ajax);
        }
        catch (Exception e)
        {
            log.error("Candidate photo upload failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AjaxResult.error("MinIO上传失败：" + e.getMessage()));
        }
    }

    @PostMapping("/certificate")
    public ResponseEntity<AjaxResult> uploadCertificate(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("请选择要上传的证书"));
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String lowerName = originalName.toLowerCase(Locale.ROOT);
        if (!(lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")
                || lowerName.endsWith(".pdf") || lowerName.endsWith(".doc") || lowerName.endsWith(".docx")))
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("证书仅支持 JPG、PNG、PDF、DOC、DOCX 格式"));
        }
        if (file.getSize() > 20L * 1024 * 1024)
        {
            return ResponseEntity.badRequest().body(AjaxResult.error("单个证书文件不能超过 20MB"));
        }
        try
        {
            MinioObject object = candidateResumeStorageService.uploadCertificate(SecurityUtils.getUserId(), file);
            String previewUrl = candidateResumeStorageService.previewUrl(object.getObjectName());
            AjaxResult ajax = AjaxResult.success();
            ajax.put("url", previewUrl);
            ajax.put("previewUrl", previewUrl);
            ajax.put("storageUrl", object.getUrl());
            ajax.put("fileName", object.getObjectName());
            ajax.put("objectKey", object.getObjectName());
            ajax.put("newFileName", object.getObjectName());
            ajax.put("originalFilename", object.getOriginalName());
            ajax.put("contentType", object.getContentType());
            ajax.put("size", object.getSize());
            return ResponseEntity.ok(ajax);
        }
        catch (Exception e)
        {
            log.error("Candidate certificate upload failed, originalName={}", originalName, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AjaxResult.error("证书上传到 MinIO 失败：" + e.getMessage()));
        }
    }

    @GetMapping("/list")
    public R<List<CandidateResume>> list()
    {
        return R.ok(candidateResumeStorageService.attachPreviewUrls(
                candidateResumeMapper.selectByUserId(SecurityUtils.getUserId())));
    }

    @PostMapping("/deliveries")
    public R<Map<String, Object>> deliver(@RequestBody Map<String, Object> payload)
    {
        Long jobId = toLong(payload.get("jobId"));
        Long resumeId = toLong(payload.get("resumeId"));
        return R.ok(talentService.createCandidateFromDelivery(jobId, resumeId));
    }

    @GetMapping("/deliveries")
    public R<List<Map<String, Object>>> deliveries()
    {
        return R.ok(talentService.listCurrentCandidateDeliveries());
    }

    /**
     * 使用 emerging_job_cluster 岗位和企业人才管理相同的后端诊断口径进行预览，不创建投递记录。
     */
    @GetMapping("/talent-diagnosis/preview")
    public R<Map<String, Object>> talentDiagnosis(@RequestParam Long jobId,
                                                  @RequestParam Long resumeId)
    {
        return R.ok(talentService.previewCandidateDiagnosis(jobId, resumeId));
    }

    @GetMapping("/{id}")
    public R<CandidateResume> detail(@PathVariable Long id)
    {
        return R.ok(candidateResumeStorageService.attachPreviewUrls(
                candidateResumeMapper.selectByIdAndUserId(id, SecurityUtils.getUserId())));
    }

    @PutMapping("/{id}")
    public R<CandidateResume> update(@PathVariable Long id, @RequestBody CandidateResume resume)
    {
        Long userId = SecurityUtils.getUserId();
        CandidateResume existing = candidateResumeMapper.selectByIdAndUserId(id, userId);
        if (existing == null)
        {
            return R.fail("简历不存在或无权修改");
        }

        resume.setId(id);
        resume.setUserId(userId);
        resume.setResumeName(existing.getResumeName());
        resume.setIsDefault(existing.getIsDefault());
        if (resume.getPhotoUrl() == null) resume.setPhotoUrl(existing.getPhotoUrl());
        if (resume.getPhotoObjectKey() == null) resume.setPhotoObjectKey(existing.getPhotoObjectKey());
        if (resume.getWorkYears() == null) resume.setWorkYears(existing.getWorkYears());
        if (resume.getProjectExperience() == null) resume.setProjectExperience(existing.getProjectExperience());
        if (resume.getProfessionalSummary() == null) resume.setProfessionalSummary(existing.getProfessionalSummary());

        String replacementObjectKey = null;
        try
        {
            candidateResumeStorageService.prepareForFileUpdate(resume);
            replacementObjectKey = resume.getResumeObjectKey();
            if (candidateResumeMapper.updateByIdAndUserId(resume) != 1)
            {
                throw new IllegalStateException("简历记录更新失败");
            }
        }
        catch (Exception e)
        {
            candidateResumeStorageService.deleteResumeFile(replacementObjectKey);
            log.error("Resume file update failed, resumeId={}, userId={}", id, userId, e);
            return R.fail("简历文件更新失败：" + e.getMessage());
        }

        if (existing.getResumeObjectKey() != null
                && !existing.getResumeObjectKey().equals(replacementObjectKey))
        {
            candidateResumeStorageService.deleteResumeFile(existing.getResumeObjectKey());
        }
        return R.ok(candidateResumeStorageService.attachPreviewUrls(
                candidateResumeMapper.selectByIdAndUserId(id, userId)));
    }

    @PutMapping("/{id}/default")
    public R<Void> setDefault(@PathVariable Long id)
    {
        Long userId = SecurityUtils.getUserId();
        if (candidateResumeMapper.selectByIdAndUserId(id, userId) == null)
        {
            return R.fail("简历不存在或无权设置");
        }
        candidateResumeMapper.setDefaultForUser(id, userId);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id)
    {
        Long userId = SecurityUtils.getUserId();
        CandidateResume resume = candidateResumeMapper.selectByIdAndUserId(id, userId);
        if (resume == null)
        {
            return R.fail("简历不存在或已删除");
        }
        candidateResumeMapper.deleteByIdAndUserId(id, userId);
        if (Boolean.TRUE.equals(resume.getIsDefault()))
        {
            List<CandidateResume> remaining = candidateResumeMapper.selectByUserId(userId);
            if (!remaining.isEmpty()) candidateResumeMapper.setDefaultForUser(remaining.get(0).getId(), userId);
        }
        candidateResumeStorageService.deleteResumeFile(resume.getResumeObjectKey());
        return R.ok();
    }

    private CandidateResume buildUploadedResume(Long userId, MinioObject object, Map<String, String> analysis)
    {
        CandidateResume resume = new CandidateResume();
        resume.setUserId(userId);
        resume.setResumeName(object.getOriginalName());
        resume.setResumeType("uploaded");
        resume.setRealName(analysis.getOrDefault("name", ""));
        resume.setPhone(analysis.getOrDefault("phone", ""));
        resume.setEmail(analysis.getOrDefault("email", ""));
        resume.setCity(analysis.getOrDefault("city", ""));
        resume.setResumeFileUrl(object.getUrl());
        resume.setResumeObjectKey(object.getObjectName());
        resume.setOriginalFileName(object.getOriginalName());
        resume.setTargetPositions(toJsonArray(analysis.get("jobIntent")));
        resume.setEducation(analysis.getOrDefault("educationLevel", ""));
        resume.setEducationExperience(analysis.getOrDefault("education", ""));
        resume.setSkills(toJsonArray(analysis.get("skills")));
        resume.setWorkExperience(analysis.getOrDefault("work", ""));
        resume.setProjectExperience(analysis.getOrDefault("project", ""));
        resume.setWorkYears(parseDecimal(analysis.get("workYears")));
        resume.setCertificates("[]");
        resume.setProfessionalSummary("");
        return resume;
    }

    private BigDecimal parseDecimal(String value)
    {
        if (value == null || value.isBlank()) return null;
        try { return new BigDecimal(value.trim()); }
        catch (NumberFormatException ignored) { return null; }
    }
    private String toJsonArray(String value)
    {
        if (value == null || value.trim().isEmpty()) return "[]";
        List<String> items = Arrays.stream(value.split("[,，、;；\\n]+"))
                .map(item -> item.replaceFirst("^[\\s•·\\-*]+", "").trim())
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toList());
        return JSON.toJSONString(items);
    }

    private Long toLong(Object value)
    {
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) return null;
        return Long.valueOf(text);
    }
}
