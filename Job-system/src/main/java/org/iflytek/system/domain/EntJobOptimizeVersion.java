package org.iflytek.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 岗位优化版本对象 ent_job_optimize_version
 * 保存每一次 AI 优化（或规则兜底生成）的结果
 *
 * @author ruoyi
 */
public class EntJobOptimizeVersion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 原岗位ID(新建模式为空) */
    private Long jobId;

    /** 优化后岗位名称 */
    private String jobName;

    /** 优化模式(existing已有岗位/new新建岗位) */
    private String mode;

    /** 发布状态(draft草稿/published已发布) */
    private String publishStatus;

    /** 业务需求 */
    private String requirement;

    /** 原岗位内容(JSON) */
    private String originContent;

    /** 优化后内容(JSON) */
    private String optimizedContent;

    /** 参考来源(JSON数组) */
    private String sources;
    /** 所属企业账号用户ID */
    private Long enterpriseUserId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public String getPublishStatus() { return publishStatus; }
    public void setPublishStatus(String publishStatus) { this.publishStatus = publishStatus; }

    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }

    public String getOriginContent() { return originContent; }
    public void setOriginContent(String originContent) { this.originContent = originContent; }

    public String getOptimizedContent() { return optimizedContent; }
    public void setOptimizedContent(String optimizedContent) { this.optimizedContent = optimizedContent; }

    public String getSources() { return sources; }
    public void setSources(String sources) { this.sources = sources; }

    public Long getEnterpriseUserId() { return enterpriseUserId; }
    public void setEnterpriseUserId(Long enterpriseUserId) { this.enterpriseUserId = enterpriseUserId; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("jobId", getJobId())
            .append("jobName", getJobName())
            .append("mode", getMode())
            .append("createTime", getCreateTime())
            .toString();
    }
}
