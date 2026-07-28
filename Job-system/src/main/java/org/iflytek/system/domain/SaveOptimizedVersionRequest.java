package org.iflytek.system.domain;

import java.util.Map;

/**
 * 岗位智能优化-保存版本请求体
 *
 * @author ruoyi
 */
public class SaveOptimizedVersionRequest
{
    /** 原岗位ID（新建模式为 null） */
    private Long jobId;

    /** 优化后岗位名称 */
    private String name;

    /** 优化模式（existing/new） */
    private String mode;

    /** 发布状态（draft草稿/published已发布，默认 draft） */
    private String publishStatus;

    /** 业务需求 */
    private String requirement;

    /** 原岗位内容（existing 模式） */
    private Map<String, Object> originJob;

    /** 优化后的完整岗位内容（页面上编辑后的最终结果） */
    private Map<String, Object> content;

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getPublishStatus() { return publishStatus; }
    public void setPublishStatus(String publishStatus) { this.publishStatus = publishStatus; }

    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }

    public Map<String, Object> getOriginJob() { return originJob; }
    public void setOriginJob(Map<String, Object> originJob) { this.originJob = originJob; }

    public Map<String, Object> getContent() { return content; }
    public void setContent(Map<String, Object> content) { this.content = content; }
}
