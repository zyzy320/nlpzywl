package org.iflytek.system.domain;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.iflytek.common.annotation.Excel;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 新兴岗位数据对象 job_position
 * 
 * @author ruoyi
 */
public class JobPosition extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 岗位名称 */
    @Excel(name = "岗位名称")
    private String title;

    /** 岗位级别 */
    @Excel(name = "岗位级别")
    private String jobLevel;

    /** 公司名称 */
    @Excel(name = "公司名称")
    private String company;

    /** 工作地点 */
    @Excel(name = "工作地点")
    private String location;

    /** 薪资范围 */
    @Excel(name = "薪资范围")
    private String salary;

    /** 状态 */
    @Excel(name = "状态")
    private String status;

    /** 新兴度分数 */
    @Excel(name = "新兴度分数")
    private Integer emergingScore;

    /** 质量分数 */
    @Excel(name = "质量分数")
    private Integer qualityScore;

    /** 发布日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "发布日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date publishDate;

    /** 数据来源 */
    @Excel(name = "数据来源")
    private String source;

    /** 岗位介绍 */
    private String introduction;

    /** 岗位职责 */
    private String jd;

    /** 岗位要求(JSON数组) */
    private String requirements;

    /** 公司简介 */
    private String companyIntro;

    /** 技能标签(逗号分隔) */
    private String tags;

    /** 优先要求技能，仅用于匹配装配，不对应独立数据表字段 */
    private String preferredSkills;

    /** 发现日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date discoveryDate;

    /** 来源类型 */
    private String sourceType;

    /** 来源ID */
    private Long sourceId;

    /** 来源网站URL */
    private String sourceUrl;

    /** 行业/岗位领域 */
    private String industry;

    /** 覆盖公司数量 */
    private Integer companyCount;

    /** 聚合来源数量 */
    private Integer sourceCount;

    /** 合并原始岗位数量 */
    private Integer mergedJobCount;

    /** 观测记录数量 */
    private Integer observedRecordCount;

    /** 聚合来源JSON快照 */
    private String sources;

    /** 证据来源明细 */
    private List<EmergingJobEvidence> evidences;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getJobLevel()
    {
        return jobLevel;
    }

    public void setJobLevel(String jobLevel)
    {
        this.jobLevel = jobLevel;
    }

    public String getCompany()
    {
        return company;
    }

    public void setCompany(String company)
    {
        this.company = company;
    }

    public String getLocation()
    {
        return location;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getSalary()
    {
        return salary;
    }

    public void setSalary(String salary)
    {
        this.salary = salary;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getEmergingScore()
    {
        return emergingScore;
    }

    public void setEmergingScore(Integer emergingScore)
    {
        this.emergingScore = emergingScore;
    }

    public Integer getQualityScore()
    {
        return qualityScore;
    }

    public void setQualityScore(Integer qualityScore)
    {
        this.qualityScore = qualityScore;
    }

    public Date getPublishDate()
    {
        return publishDate;
    }

    public void setPublishDate(Date publishDate)
    {
        this.publishDate = publishDate;
    }

    public String getSource()
    {
        return source;
    }

    public void setSource(String source)
    {
        this.source = source;
    }

    public String getIntroduction()
    {
        return introduction;
    }

    public void setIntroduction(String introduction)
    {
        this.introduction = introduction;
    }

    public String getJd()
    {
        return jd;
    }

    public void setJd(String jd)
    {
        this.jd = jd;
    }

    public String getRequirements()
    {
        return requirements;
    }

    public void setRequirements(String requirements)
    {
        this.requirements = requirements;
    }

    public String getCompanyIntro()
    {
        return companyIntro;
    }

    public void setCompanyIntro(String companyIntro)
    {
        this.companyIntro = companyIntro;
    }

    public String getTags()
    {
        return tags;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getPreferredSkills()
    {
        return preferredSkills;
    }

    public void setPreferredSkills(String preferredSkills)
    {
        this.preferredSkills = preferredSkills;
    }

    public Date getCreatedAt()
    {
        return getCreateTime();
    }

    public void setCreatedAt(Date createdAt)
    {
        setCreateTime(createdAt);
    }

    public Date getUpdatedAt()
    {
        return getUpdateTime();
    }

    public void setUpdatedAt(Date updatedAt)
    {
        setUpdateTime(updatedAt);
    }

    public Date getDiscoveryDate()
    {
        return discoveryDate;
    }

    public void setDiscoveryDate(Date discoveryDate)
    {
        this.discoveryDate = discoveryDate;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
    }

    public Long getSourceId()
    {
        return sourceId;
    }

    public void setSourceId(Long sourceId)
    {
        this.sourceId = sourceId;
    }

    public String getSourceUrl()
    {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl)
    {
        this.sourceUrl = sourceUrl;
    }

    public String getIndustry()
    {
        return industry;
    }

    public void setIndustry(String industry)
    {
        this.industry = industry;
    }

    public Integer getCompanyCount()
    {
        return companyCount;
    }

    public void setCompanyCount(Integer companyCount)
    {
        this.companyCount = companyCount;
    }

    public Integer getSourceCount()
    {
        return sourceCount;
    }

    public void setSourceCount(Integer sourceCount)
    {
        this.sourceCount = sourceCount;
    }

    public Integer getMergedJobCount()
    {
        return mergedJobCount;
    }

    public void setMergedJobCount(Integer mergedJobCount)
    {
        this.mergedJobCount = mergedJobCount;
    }

    public Integer getObservedRecordCount()
    {
        return observedRecordCount;
    }

    public void setObservedRecordCount(Integer observedRecordCount)
    {
        this.observedRecordCount = observedRecordCount;
    }

    public String getSources()
    {
        return sources;
    }

    public void setSources(String sources)
    {
        this.sources = sources;
    }

    public List<EmergingJobEvidence> getEvidences()
    {
        return evidences;
    }

    public void setEvidences(List<EmergingJobEvidence> evidences)
    {
        this.evidences = evidences;
    }
}
