package org.iflytek.system.domain;

import java.math.BigDecimal;
import java.util.Date;

public class CandidateLearningPlanItem
{
    private Long id;
    private Long planId;
    private Integer stageNo;
    private String stageName;
    private Integer weekNo;
    private String taskName;
    private String description;
    private String resourceType;
    private String resourceKeyword;
    private String resourceTitle;
    private String resourceUrl;
    private String resourceCover;
    private String resourceSource;
    private BigDecimal estimatedHours;
    private Integer sortOrder;
    private String status;
    private Integer progress;
    private Date completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Integer getStageNo() { return stageNo; }
    public void setStageNo(Integer stageNo) { this.stageNo = stageNo; }
    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }
    public Integer getWeekNo() { return weekNo; }
    public void setWeekNo(Integer weekNo) { this.weekNo = weekNo; }
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public String getResourceKeyword() { return resourceKeyword; }
    public void setResourceKeyword(String resourceKeyword) { this.resourceKeyword = resourceKeyword; }
    public String getResourceTitle() { return resourceTitle; }
    public void setResourceTitle(String resourceTitle) { this.resourceTitle = resourceTitle; }
    public String getResourceUrl() { return resourceUrl; }
    public void setResourceUrl(String resourceUrl) { this.resourceUrl = resourceUrl; }
    public String getResourceCover() { return resourceCover; }
    public void setResourceCover(String resourceCover) { this.resourceCover = resourceCover; }
    public String getResourceSource() { return resourceSource; }
    public void setResourceSource(String resourceSource) { this.resourceSource = resourceSource; }
    public BigDecimal getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }
}
