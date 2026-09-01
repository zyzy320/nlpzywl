package org.iflytek.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 企业岗位对象 ent_job
 * 岗位智能优化模块的「可优化岗位」数据源
 *
 * @author ruoyi
 */
public class EntJob extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 岗位编码(标准库ID) */
    private String jobCode;

    /** 岗位名称 */
    private String name;

    /** 当前版本号 */
    private String version;

    /** 岗位简介 */
    private String intro;

    /** 岗位职责(JSON数组字符串) */
    private String responsibilities;

    /** 任职要求(JSON数组字符串) */
    private String requirements;

    /** 必备技能(JSON数组字符串) */
    private String requiredSkills;

    /** 加分技能(JSON数组字符串) */
    private String preferredSkills;

    /** 部门 */
    private String department;

    /** 城市 */
    private String city;

    /** 记录状态(0正常 1停用) */
    private String status;

    /** 发布状态(draft草稿/published已发布/closed已关闭) */
    private String publishStatus;

    /** 是否经岗位智能优化（0否/1是） */
    private Integer isOptimized;
    /** 所属企业账号用户ID */
    private Long enterpriseUserId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getJobCode() { return jobCode; }
    public void setJobCode(String jobCode) { this.jobCode = jobCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }

    public String getResponsibilities() { return responsibilities; }
    public void setResponsibilities(String responsibilities) { this.responsibilities = responsibilities; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String requiredSkills) { this.requiredSkills = requiredSkills; }

    public String getPreferredSkills() { return preferredSkills; }
    public void setPreferredSkills(String preferredSkills) { this.preferredSkills = preferredSkills; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPublishStatus() { return publishStatus; }
    public void setPublishStatus(String publishStatus) { this.publishStatus = publishStatus; }

    public Integer getIsOptimized() { return isOptimized; }
    public void setIsOptimized(Integer isOptimized) { this.isOptimized = isOptimized; }

    public Long getEnterpriseUserId() { return enterpriseUserId; }
    public void setEnterpriseUserId(Long enterpriseUserId) { this.enterpriseUserId = enterpriseUserId; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("jobCode", getJobCode())
            .append("name", getName())
            .append("version", getVersion())
            .append("status", getStatus())
            .append("createTime", getCreateTime())
            .toString();
    }
}
