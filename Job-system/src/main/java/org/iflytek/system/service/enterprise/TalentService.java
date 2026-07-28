package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.file.FileUploadUtils;
import org.iflytek.system.domain.EntCandidate;
import org.iflytek.system.domain.EntCandidateRemark;
import org.iflytek.system.mapper.EntCandidateMapper;
import org.iflytek.system.mapper.EntCandidateRemarkMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 企业端-人才管理服务
 * 候选人列表/诊断详情/简历上传/阶段更新/评价保存/简历下载
 *
 * @author ruoyi
 */
@Service
public class TalentService
{
    private static final Logger log = LoggerFactory.getLogger(TalentService.class);

    @Autowired
    private EntCandidateMapper candidateMapper;

    @Autowired
    private EntCandidateRemarkMapper remarkMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 列表 ====================

    /**
     * 查询候选人列表，输出形状与前端 talent.js 的 getCandidates() 一致：
     * { id, name, applyJob, applyJobId, parseStatus, matchScore, skillCoverage, gaps[], stage, conclusion }
     * 可选过滤：stage / applyJobId / name。
     */
    public List<Map<String, Object>> listCandidates(String stage, Long applyJobId, String name)
    {
        EntCandidate query = new EntCandidate();
        if (stage != null && !stage.isBlank()) query.setStage(stage);
        if (applyJobId != null) query.setApplyJobId(applyJobId);
        if (name != null && !name.isBlank()) query.setName(name);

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
            item.put("gaps", parseJsonArray(c.getGaps()));
            item.put("stage", c.getStage());
            item.put("conclusion", c.getConclusion());
            out.add(item);
        }
        return out;
    }

    // ==================== 诊断详情 ====================

    /**
     * 获取候选人诊断详情：返回 diagnosis_json 中存的对象，并在 remarks 字段追加数据库里的评价。
     */
    public Map<String, Object> getCandidateDiagnosis(Long id)
    {
        EntCandidate c = candidateMapper.selectEntCandidateById(id);
        if (c == null)
        {
            return null;
        }
        Map<String, Object> diag;
        if (c.getDiagnosisJson() == null || c.getDiagnosisJson().isBlank())
        {
            // 没有现成诊断数据时返回最简对象（前端按 parseStatus 提示）
            diag = new LinkedHashMap<>();
            diag.put("id", c.getId());
            diag.put("name", c.getName());
        }
        else
        {
            try
            {
                diag = objectMapper.readValue(c.getDiagnosisJson(),
                        new TypeReference<Map<String, Object>>() {});
            }
            catch (Exception e)
            {
                log.error("解析 diagnosis_json 失败 candidateId={}", id, e);
                diag = new LinkedHashMap<>();
                diag.put("id", c.getId());
                diag.put("name", c.getName());
            }
        }

        // 把数据库里的评价时间线附到 diagnosis.remarks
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

    // ==================== 上传简历 ====================

    /**
     * 上传简历文件并创建候选人记录（状态=parsing，真实解析由后续异步任务完成）
     *
     * @return 新候选人ID
     */
    @Transactional(rollbackFor = Exception.class)
    public Long createCandidateFromUpload(MultipartFile file, String name,
                                           String applyJob, Long applyJobId)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("简历文件不能为空");
        }
        try
        {
            // 复用 RuoYi 文件上传工具：默认大小 100M、后缀白名单
            String fileName = FileUploadUtils.upload(file);

            EntCandidate c = new EntCandidate();
            c.setCandidateCode("cand-" + System.currentTimeMillis());
            c.setName(name != null && !name.isBlank() ? name : "待解析候选人");
            c.setApplyJob(applyJob);
            c.setApplyJobId(applyJobId);
            c.setParseStatus("parsing");
            c.setMatchScore(0);
            c.setSkillCoverage(0);
            c.setGaps("[]");
            c.setStage("screening");
            c.setConclusion("pending");
            c.setResumePath(fileName);
            c.setResumeName(file.getOriginalFilename());
            try
            {
                c.setCreateBy(SecurityUtils.getUsername());
            }
            catch (Exception ignore)
            {
                c.setCreateBy("enterprise");
            }
            candidateMapper.insertEntCandidate(c);
            return c.getId();
        }
        catch (ServiceException se)
        {
            throw se;
        }
        catch (Exception e)
        {
            log.error("上传简历失败", e);
            throw new RuntimeException("上传简历失败：" + e.getMessage(), e);
        }
    }

    // ==================== 阶段更新 ====================

    public void updateCandidateStage(Long id, String stage)
    {
        if (stage == null || stage.isBlank())
        {
            throw new ServiceException("阶段不能为空");
        }
        EntCandidate c = new EntCandidate();
        c.setId(id);
        c.setStage(stage);
        try
        {
            c.setUpdateBy(SecurityUtils.getUsername());
        }
        catch (Exception ignore)
        {
            c.setUpdateBy("enterprise");
        }
        candidateMapper.updateEntCandidate(c);
    }

    // ==================== 评价保存 ====================

    public void addRemark(Long candidateId, String content)
    {
        if (content == null || content.isBlank())
        {
            throw new ServiceException("评价内容不能为空");
        }
        EntCandidate c = candidateMapper.selectEntCandidateById(candidateId);
        if (c == null)
        {
            throw new ServiceException("候选人不存在: " + candidateId);
        }
        EntCandidateRemark r = new EntCandidateRemark();
        r.setCandidateId(candidateId);
        r.setContent(content);
        try
        {
            r.setAuthor(SecurityUtils.getUsername());
        }
        catch (Exception ignore)
        {
            r.setAuthor("面试官");
        }
        remarkMapper.insertEntCandidateRemark(r);
    }

    // ==================== 简历文件 ====================

    /**
     * 取候选人简历文件用于下载
     * @return { path, name } —— path 是相对于 FileUploadUtils 的 profile 路径；name 是显示用文件名
     */
    public Map<String, String> getResumeFileMeta(Long id)
    {
        EntCandidate c = candidateMapper.selectEntCandidateById(id);
        if (c == null)
        {
            throw new ServiceException("候选人不存在: " + id);
        }
        if (c.getResumePath() == null || c.getResumePath().isBlank())
        {
            throw new ServiceException("该候选人未上传简历");
        }
        Map<String, String> m = new LinkedHashMap<>();
        m.put("path", c.getResumePath());
        String name = c.getResumeName();
        if (name == null || name.isBlank())
        {
            name = (c.getName() != null ? c.getName() : "候选人") + "-简历.pdf";
        }
        m.put("name", name);
        return m;
    }

    // ==================== 工具 ====================

    private List<String> parseJsonArray(String json)
    {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try
        {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }
}