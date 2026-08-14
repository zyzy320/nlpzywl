package org.iflytek.system.domain;

import java.math.BigDecimal;
import java.util.Date;

/** 新兴岗位聚类的来源证据快照。 */
public class EmergingJobEvidence
{
    private Long id;
    private Long clusterId;
    private Long jobPositionId;
    private String originalTitle;
    private String company;
    private String location;
    private String salary;
    private String source;
    private String sourceType;
    private String sourceUrl;
    private Date publishDate;
    private Date discoveredAt;
    private Date lastDiscoveredAt;
    private Integer observedRecordCount;
    private BigDecimal responsibilitySimilarity;
    private BigDecimal titleSimilarity;
    private String industry;
    private String coreResponsibilities;
    private String requiredSkills;
    private String preferredSkills;
    private Integer isRepresentative;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClusterId() { return clusterId; }
    public void setClusterId(Long clusterId) { this.clusterId = clusterId; }
    public Long getJobPositionId() { return jobPositionId; }
    public void setJobPositionId(Long jobPositionId) { this.jobPositionId = jobPositionId; }
    public String getOriginalTitle() { return originalTitle; }
    public void setOriginalTitle(String originalTitle) { this.originalTitle = originalTitle; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getSalary() { return salary; }
    public void setSalary(String salary) { this.salary = salary; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public Date getPublishDate() { return publishDate; }
    public void setPublishDate(Date publishDate) { this.publishDate = publishDate; }
    public Date getDiscoveredAt() { return discoveredAt; }
    public void setDiscoveredAt(Date discoveredAt) { this.discoveredAt = discoveredAt; }
    public Date getLastDiscoveredAt() { return lastDiscoveredAt; }
    public void setLastDiscoveredAt(Date lastDiscoveredAt) { this.lastDiscoveredAt = lastDiscoveredAt; }
    public Integer getObservedRecordCount() { return observedRecordCount; }
    public void setObservedRecordCount(Integer observedRecordCount) { this.observedRecordCount = observedRecordCount; }
    public BigDecimal getResponsibilitySimilarity() { return responsibilitySimilarity; }
    public void setResponsibilitySimilarity(BigDecimal value) { this.responsibilitySimilarity = value; }
    public BigDecimal getTitleSimilarity() { return titleSimilarity; }
    public void setTitleSimilarity(BigDecimal value) { this.titleSimilarity = value; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getCoreResponsibilities() { return coreResponsibilities; }
    public void setCoreResponsibilities(String value) { this.coreResponsibilities = value; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String value) { this.requiredSkills = value; }
    public String getPreferredSkills() { return preferredSkills; }
    public void setPreferredSkills(String value) { this.preferredSkills = value; }
    public Integer getIsRepresentative() { return isRepresentative; }
    public void setIsRepresentative(Integer value) { this.isRepresentative = value; }
}
