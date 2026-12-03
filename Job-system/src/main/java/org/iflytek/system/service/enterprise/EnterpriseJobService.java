package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EntJobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 企业端岗位发布服务，复用 ent_job 表并将发布扩展信息存入 remark JSON。
 */
@Service
public class EnterpriseJobService
{
    /** 与前端约定：企业岗位使用独立 ID 段，避免和新兴岗位聚类 ID 冲突。 */
    public static final long CANDIDATE_JOB_ID_OFFSET = 1_000_000_000L;

    @Autowired
    private EntJobMapper entJobMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Map<String, Object>> listJobs()
    {
        EntJob query = new EntJob();
        query.setEnterpriseUserId(currentUserId());
        return entJobMapper.selectEntJobList(query).stream()
                .map(this::toJobCard)
                .collect(Collectors.toList());
    }

    /**
     * 求职者端岗位列表使用的企业岗位视图。
     * 只返回已发布岗位，并把企业岗位 ID 映射到独立段；投递时服务端会还原为 ent_job.id。
     */
    public List<JobPosition> listPublishedCandidateJobs()
    {
        return entJobMapper.selectPublishedEntJobList().stream()
                .map(this::toCandidateJob)
                .collect(Collectors.toList());
    }

    /** 根据求职者端映射后的岗位 ID 还原企业发布岗位。 */
    public JobPosition getPublishedCandidateJob(Long candidateJobId)
    {
        if (candidateJobId == null || candidateJobId < CANDIDATE_JOB_ID_OFFSET)
        {
            return null;
        }
        Long sourceId = candidateJobId - CANDIDATE_JOB_ID_OFFSET;
        EntJob job = entJobMapper.selectEntJobById(sourceId);
        if (job == null || "1".equals(job.getStatus()) || !"published".equals(job.getPublishStatus()))
        {
            return null;
        }
        return toCandidateJob(job);
    }

    public Map<String, Object> getJobDetail(Long id)
    {
        EntJob job = entJobMapper.selectEntJobById(id);
        if (job == null || "1".equals(job.getStatus()) || !isAccessibleJob(job))
        {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("job", toJobCard(job));
        result.put("standard", null);
        return result;
    }

    public List<Map<String, Object>> listJobOptions()
    {
        EntJob query = new EntJob();
        query.setEnterpriseUserId(currentUserId());
        return entJobMapper.selectEntJobList(query).stream()
                .map(job -> {
                    Map<String, Object> option = new LinkedHashMap<>();
                    option.put("id", String.valueOf(job.getId()));
                    option.put("name", job.getName());
                    option.put("scope", "enterprise");
                    option.put("type", "enterprise");
                    return option;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> createJob(Map<String, Object> payload)
    {
        EntJob job = new EntJob();
        applyPayload(job, payload);
        job.setVersion(value(payload.get("version"), "V1.0"));
        job.setPublishStatus(normalizePublishStatus(value(
                payload.get("publishStatus"), value(payload.get("status"), "draft"))));
        job.setIsOptimized(0);
        job.setEnterpriseUserId(currentUserId());
        job.setCreateBy(currentUsername());
        entJobMapper.insertEntJob(job);
        return toJobCard(job);
    }

    public Map<String, Object> updateJob(Long id, Map<String, Object> payload)
    {
        EntJob existing = requireOwnedJob(id);
        applyPayload(existing, payload);
        existing.setUpdateBy(currentUsername());
        entJobMapper.updateEntJob(existing);
        return toJobCard(entJobMapper.selectEntJobById(id));
    }

    public Map<String, Object> updateStatus(Long id, String action)
    {
        requireOwnedJob(id);
        String publishStatus = switch (action)
        {
            case "publish" -> "published";
            case "pause" -> "paused";
            case "close" -> "closed";
            default -> throw new IllegalArgumentException("不支持的岗位状态操作：" + action);
        };
        EntJob update = new EntJob();
        update.setId(id);
        update.setPublishStatus(publishStatus);
        update.setUpdateBy(currentUsername());
        if (entJobMapper.updateEntJob(update) == 0)
        {
            throw new IllegalArgumentException("岗位不存在或已删除");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", String.valueOf(id));
        result.put("status", toFrontendStatus(publishStatus));
        return result;
    }

    public void deleteJob(Long id)
    {
        requireOwnedJob(id);
        if (entJobMapper.deleteEntJobById(id) == 0)
        {
            throw new IllegalArgumentException("岗位不存在或已删除");
        }
    }

    public Map<String, Object> getPublishPreview(String id)
    {
        int skillCount = 0;
        if (id != null && id.matches("\\d+"))
        {
            EntJob job = entJobMapper.selectEntJobById(Long.valueOf(id));
            if (job != null) skillCount = parseStringList(job.getRequiredSkills()).size();
        }
        Map<String, Object> preview = new LinkedHashMap<>();
        preview.put("recommendCount", 0);
        preview.put("difficulty", skillCount >= 6 ? "较高" : skillCount >= 3 ? "中等" : "待评估");
        return preview;
    }

    private EntJob requireOwnedJob(Long id)
    {
        EntJob job = entJobMapper.selectEntJobById(id);
        if (job == null || "1".equals(job.getStatus()) || !isOwnedJob(job))
        {
            throw new IllegalArgumentException("岗位不存在、已删除或无权操作");
        }
        return job;
    }

    private Long currentUserId()
    {
        return SecurityUtils.getUserId();
    }

    private boolean isOwnedJob(EntJob job)
    {
        return Objects.equals(job.getEnterpriseUserId(), currentUserId());
    }

    private boolean isAccessibleJob(EntJob job)
    {
        // enterprise 是历史演示数据标识，不代表可变的用户账号。
        return isOwnedJob(job) || (job.getEnterpriseUserId() == null && "enterprise".equals(job.getCreateBy()));
    }

    private void applyPayload(EntJob job, Map<String, Object> payload)
    {
        String name = value(payload.get("name"), "").trim();
        if (name.isEmpty()) throw new IllegalArgumentException("岗位名称不能为空");

        String description = value(payload.get("description"), value(payload.get("intro"), ""));
        List<String> responsibilities = stringList(payload.get("responsibilities"));
        if (responsibilities.isEmpty()) responsibilities = splitDescription(description);

        job.setJobCode(value(payload.get("standardJobId"), value(payload.get("jobCode"), "")));
        job.setName(name);
        job.setIntro(description);
        job.setResponsibilities(writeJson(responsibilities));
        job.setRequirements(writeJson(stringList(payload.get("requirements"))));
        job.setRequiredSkills(writeJson(stringList(payload.get("requiredSkills"))));
        job.setPreferredSkills(writeJson(stringList(payload.get("preferredSkills"))));
        if (payload.containsKey("publishStatus") || payload.containsKey("status"))
        {
            job.setPublishStatus(normalizePublishStatus(value(
                    payload.get("publishStatus"), value(payload.get("status"), "draft"))));
        }

        Map<String, Object> metadata = readMetadata(job.getRemark());
        copyMetadata(payload, metadata, "department", "");
        copyMetadata(payload, metadata, "level", "P2");
        copyMetadata(payload, metadata, "city", "待定");
        copyMetadata(payload, metadata, "salary", "薪资面议");
        copyMetadata(payload, metadata, "headcount", 1);
        copyMetadata(payload, metadata, "education", "本科");
        copyMetadata(payload, metadata, "experience", "不限");
        copyMetadata(payload, metadata, "sourceId", "");
        copyMetadata(payload, metadata, "company", "开源智学科技有限公司");
        String sourceType = value(payload.get("sourceType"), value(payload.get("source"), "manual"));
        if ("scratch".equals(sourceType)) sourceType = "manual";
        metadata.put("sourceType", sourceType);
        job.setRemark(writeJson(metadata));
    }

    private Map<String, Object> toJobCard(EntJob job)
    {
        Map<String, Object> metadata = readMetadata(job.getRemark());
        String status = toFrontendStatus(job.getPublishStatus());
        List<String> requiredSkills = parseStringList(job.getRequiredSkills());

        Map<String, Object> card = new LinkedHashMap<>();
        card.put("id", String.valueOf(job.getId()));
        card.put("name", value(job.getName(), "未命名岗位"));
        card.put("department", value(job.getDepartment(), String.valueOf(metadata.getOrDefault("department", "待定"))));
        card.put("level", metadata.getOrDefault("level", "P2"));
        card.put("status", status);
        card.put("scope", "enterprise");
        card.put("sourceType", metadata.getOrDefault("sourceType", "manual"));
        card.put("sourceId", metadata.getOrDefault("sourceId", ""));
        card.put("applicants", number(metadata.get("applicants"), 0));
        card.put("avgMatch", number(metadata.get("avgMatch"), 0));
        card.put("city", value(job.getCity(), String.valueOf(metadata.getOrDefault("city", "待定"))));
        card.put("salary", metadata.getOrDefault("salary", "薪资面议"));
        card.put("headcount", number(metadata.get("headcount"), 1));
        card.put("education", metadata.getOrDefault("education", "本科"));
        card.put("experience", metadata.getOrDefault("experience", "不限"));
        card.put("skills", requiredSkills);
        card.put("requiredSkills", requiredSkills);
        card.put("preferredSkills", parseStringList(job.getPreferredSkills()));
        card.put("responsibilities", parseStringList(job.getResponsibilities()));
        card.put("requirements", parseStringList(job.getRequirements()));
        card.put("intro", value(job.getIntro(), ""));
        card.put("description", value(job.getIntro(), ""));
        card.put("standardJobId", value(job.getJobCode(), ""));
        card.put("version", value(job.getVersion(), "V1.0"));
        Date updated = job.getUpdateTime() != null ? job.getUpdateTime() : job.getCreateTime();
        card.put("updatedAt", updated != null ? new SimpleDateFormat("yyyy-MM-dd").format(updated) : "");
        card.put("isDraft", "draft".equals(status));
        return card;
    }

    private JobPosition toCandidateJob(EntJob job)
    {
        Map<String, Object> metadata = readMetadata(job.getRemark());
        JobPosition candidateJob = new JobPosition();
        candidateJob.setId(job.getId() + CANDIDATE_JOB_ID_OFFSET);
        candidateJob.setTitle(value(job.getName(), "未命名岗位"));
        candidateJob.setCompany(value(metadata.get("company"), "开源智学科技有限公司"));
        candidateJob.setLocation(value(job.getCity(), String.valueOf(metadata.getOrDefault("city", "地点面议"))));
        candidateJob.setSalary(String.valueOf(metadata.getOrDefault("salary", "薪资面议")));
        candidateJob.setStatus("published");
        candidateJob.setPublishDate(job.getUpdateTime() != null ? job.getUpdateTime() : job.getCreateTime());
        candidateJob.setSource("企业端发布");
        candidateJob.setSourceType("enterprise_published");
        candidateJob.setSourceId(job.getId());
        candidateJob.setIntroduction(value(job.getIntro(), ""));
        candidateJob.setJd(value(job.getResponsibilities(), ""));
        candidateJob.setRequirements(value(job.getRequirements(), ""));
        candidateJob.setTags(value(job.getRequiredSkills(), ""));
        candidateJob.setPreferredSkills(value(job.getPreferredSkills(), ""));
        candidateJob.setIndustry(value(metadata.get("industry"), "企业招聘"));
        return candidateJob;
    }

    private List<String> splitDescription(String description)
    {
        if (description == null || description.isBlank()) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (String line : description.split("[\\r\\n]+"))
        {
            String cleaned = line.replaceFirst("^\\s*(?:[-*•]|\\d+[.、)])\\s*", "").trim();
            if (!cleaned.isEmpty() && !cleaned.startsWith("【")) result.add(cleaned);
        }
        if (result.isEmpty()) result.add(description.trim());
        return result;
    }

    private List<String> stringList(Object source)
    {
        if (!(source instanceof Collection<?> collection)) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (Object item : collection)
        {
            String text;
            if (item instanceof Map<?, ?> map)
            {
                text = Objects.toString(map.get("name"), "");
            }
            else
            {
                text = Objects.toString(item, "");
            }
            text = text.trim();
            if (!text.isEmpty()) result.add(text);
        }
        return result;
    }

    private List<String> parseStringList(String json)
    {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try
        {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        }
        catch (Exception ignored)
        {
            return List.of(json);
        }
    }

    private Map<String, Object> readMetadata(String json)
    {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        try
        {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Object>>() {});
        }
        catch (Exception ignored)
        {
            return new LinkedHashMap<>();
        }
    }

    private String writeJson(Object value)
    {
        try
        {
            return objectMapper.writeValueAsString(value);
        }
        catch (Exception e)
        {
            throw new IllegalArgumentException("岗位数据序列化失败", e);
        }
    }

    private void copyMetadata(Map<String, Object> payload, Map<String, Object> metadata,
            String key, Object defaultValue)
    {
        if (payload.containsKey(key)) metadata.put(key, payload.get(key));
        else metadata.putIfAbsent(key, defaultValue);
    }

    private int number(Object value, int fallback)
    {
        if (value instanceof Number number) return number.intValue();
        try
        {
            return value != null ? Integer.parseInt(String.valueOf(value)) : fallback;
        }
        catch (NumberFormatException ignored)
        {
            return fallback;
        }
    }

    private String normalizePublishStatus(String status)
    {
        return switch (status)
        {
            case "recruiting", "published" -> "published";
            case "paused" -> "paused";
            case "closed" -> "closed";
            default -> "draft";
        };
    }

    private String toFrontendStatus(String status)
    {
        return switch (value(status, "draft"))
        {
            case "published", "recruiting" -> "recruiting";
            case "paused" -> "paused";
            case "closed" -> "closed";
            default -> "draft";
        };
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

    private String value(Object value, String fallback)
    {
        return value == null ? fallback : String.valueOf(value);
    }
}
