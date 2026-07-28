package org.iflytek.web.controller.system;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.commons.io.FileUtils;
import org.iflytek.common.config.RuoYiConfig;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.enterprise.TalentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
            Map<String, String> meta = talentService.getResumeFileMeta(id);
            String baseDir = RuoYiConfig.getProfile();
            File file = new File(baseDir + meta.get("path"));
            if (!file.exists())
            {
                return ResponseEntity.notFound().build();
            }
            byte[] bytes = FileUtils.readFileToByteArray(file);
            String encoded = URLEncoder.encode(meta.get("name"), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", encoded);
            return new ResponseEntity<>(bytes, headers, org.springframework.http.HttpStatus.OK);
        }
        catch (Exception e)
        {
            logger.error("下载简历失败", e);
            return ResponseEntity.notFound().build();
        }
    }
}