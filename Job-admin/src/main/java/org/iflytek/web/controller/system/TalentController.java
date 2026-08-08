package org.iflytek.web.controller.system;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.enterprise.TalentService;
import org.iflytek.system.service.enterprise.TalentService.ResumeFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 企业端 - 人才管理接口
 * 候选人列表 / 诊断详情 / 简历上传 / 阶段更新 / 评价保存 / 简历下载
 *
 * 注意：暂不加 @PreAuthorize（与 insights/optimization 一致，由前端路由守卫控制）。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/enterprise/talent")
public class TalentController extends BaseController
{
    @Autowired
    private TalentService talentService;

    /**
     * 候选人列表
     * GET /enterprise/talent/candidates?stage=&applyJobId=&name=
     */
    @GetMapping("/candidates")
    public AjaxResult listCandidates(@RequestParam(required = false) String stage,
                                    @RequestParam(required = false) Long applyJobId,
                                    @RequestParam(required = false) String name)
    {
        try
        {
            return AjaxResult.success(talentService.listCandidates(stage, applyJobId, name));
        }
        catch (Exception e)
        {
            logger.error("获取候选人列表失败", e);
            return AjaxResult.error("获取候选人列表失败：" + e.getMessage());
        }
    }

    /**
     * 候选人诊断详情
     * GET /enterprise/talent/candidates/{id}/diagnosis
     */
    @GetMapping("/candidates/{id}/diagnosis")
    public AjaxResult getCandidateDiagnosis(@PathVariable("id") Long id)
    {
        try
        {
            return AjaxResult.success(talentService.getCandidateDiagnosis(id));
        }
        catch (Exception e)
        {
            logger.error("获取诊断详情失败", e);
            return AjaxResult.error("获取诊断详情失败：" + e.getMessage());
        }
    }

    /**
     * 企业侧简历预览数据。有关联时读取求职者实际提交的简历版本。
     */
    @GetMapping("/candidates/{id}/resume/preview")
    public AjaxResult getResumePreview(@PathVariable("id") Long id)
    {
        try
        {
            return AjaxResult.success(talentService.getResumePreview(id));
        }
        catch (Exception e)
        {
            logger.error("获取简历预览失败", e);
            return AjaxResult.error("获取简历预览失败：" + e.getMessage());
        }
    }

    /**
     * 上传简历并创建待解析候选人
     * POST /enterprise/talent/resumes  (multipart: file, name, applyJob, applyJobId)
     */
    @PostMapping("/resumes")
    public AjaxResult uploadResume(@RequestParam("file") MultipartFile file,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) String applyJob,
                                   @RequestParam(required = false) Long applyJobId)
    {
        try
        {
            Long id = talentService.createCandidateFromUpload(file, name, applyJob, applyJobId);
            return AjaxResult.success(new java.util.HashMap<String, Object>() {{
                put("success", true);
                put("id", id);
            }});
        }
        catch (Exception e)
        {
            logger.error("上传简历失败", e);
            return AjaxResult.error("上传简历失败：" + e.getMessage());
        }
    }

    /**
     * 更新候选人招聘阶段
     * PUT /enterprise/talent/candidates/{id}/stage  body: { stage }
     */
    @PutMapping("/candidates/{id}/stage")
    public AjaxResult updateStage(@PathVariable("id") Long id,
                                  @RequestParam("stage") String stage)
    {
        try
        {
            talentService.updateCandidateStage(id, stage);
            return AjaxResult.success();
        }
        catch (Exception e)
        {
            logger.error("更新阶段失败", e);
            return AjaxResult.error("更新阶段失败：" + e.getMessage());
        }
    }

    /**
     * 保存候选人指标明细与人工调分。
     * PUT /enterprise/talent/candidates/{id}/metrics
     */
    @PutMapping("/candidates/{id}/metrics")
    public AjaxResult updateMetrics(@PathVariable("id") Long id,
                                    @RequestBody Map<String, Object> payload)
    {
        try
        {
            return AjaxResult.success(talentService.updateCandidateMetrics(id, payload));
        }
        catch (Exception e)
        {
            logger.error("保存指标明细失败", e);
            return AjaxResult.error("保存指标明细失败：" + e.getMessage());
        }
    }

    /**
     * 保存面试官评价
     * POST /enterprise/talent/candidates/{id}/remarks  body: { content }
     */
    @PostMapping("/candidates/{id}/remarks")
    public AjaxResult addRemark(@PathVariable("id") Long id,
                                @RequestParam("content") String content)
    {
        try
        {
            talentService.addRemark(id, content);
            return AjaxResult.success();
        }
        catch (Exception e)
        {
            logger.error("保存评价失败", e);
            return AjaxResult.error("保存评价失败：" + e.getMessage());
        }
    }

    /**
     * 下载候选人原始简历
     * GET /enterprise/talent/candidates/{id}/resume
     */
    @GetMapping("/candidates/{id}/resume")
    public ResponseEntity<byte[]> downloadResume(@PathVariable("id") Long id)
    {
        try
        {
            ResumeFile file = talentService.getResumeFile(id);
            String encoded = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(file.getContentType()));
            headers.setContentDispositionFormData("attachment", encoded);
            return new ResponseEntity<>(file.getBytes(), headers, org.springframework.http.HttpStatus.OK);
        }
        catch (Exception e)
        {
            logger.error("下载简历失败", e);
            return ResponseEntity.notFound().build();
        }
    }
}
