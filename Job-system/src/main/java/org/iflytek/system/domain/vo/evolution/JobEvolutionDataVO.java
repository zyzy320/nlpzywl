package org.iflytek.system.domain.vo.evolution;

import org.iflytek.system.domain.vo.PositionYearOverviewVO;

import java.util.List;

public class JobEvolutionDataVO {

    private String id;
    private String name;
    private String category;
    private String trend;
    private String sampleCount;
    private String updatedAt;
    private Integer startYear;
    private Integer endYear;

    private Integer startJobPostingCount;

    private Integer endJobPostingCount;

    private String evolutionConfidence;

    private String evolutionScope;
    private PositionEvolutionSummaryVO summary;
    private List<SkillEvolutionDetailVO> skillDetails;
    private List<PositionCategoryEvolutionVO> categoryEvolution;
    private List<PositionYearOverviewVO> yearOverview;
    private List<JobEvolutionStageVO> jobStageStats;
    private List<JobEvolutionTransitionVO> jobTransitions;
    private String jobEvolutionType;
    private String jobEvolutionConclusion;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public String getSampleCount() { return sampleCount; }
    public void setSampleCount(String sampleCount) { this.sampleCount = sampleCount; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
    public Integer getStartYear() { return startYear; }
    public void setStartYear(Integer startYear) { this.startYear = startYear; }
    public Integer getEndYear() { return endYear; }
    public void setEndYear(Integer endYear) { this.endYear = endYear; }
    public Integer getStartJobPostingCount() { return startJobPostingCount; }
    public void setStartJobPostingCount(Integer startJobPostingCount) { this.startJobPostingCount = startJobPostingCount; }
    public Integer getEndJobPostingCount() { return endJobPostingCount; }
    public void setEndJobPostingCount(Integer endJobPostingCount) { this.endJobPostingCount = endJobPostingCount; }
    public String getEvolutionConfidence() { return evolutionConfidence; }
    public void setEvolutionConfidence(String evolutionConfidence) { this.evolutionConfidence = evolutionConfidence; }
    public String getEvolutionScope() { return evolutionScope; }
    public void setEvolutionScope(String evolutionScope) { this.evolutionScope = evolutionScope; }
    public PositionEvolutionSummaryVO getSummary() { return summary; }
    public void setSummary(PositionEvolutionSummaryVO summary) { this.summary = summary; }
    public List<SkillEvolutionDetailVO> getSkillDetails() { return skillDetails; }
    public void setSkillDetails(List<SkillEvolutionDetailVO> skillDetails) { this.skillDetails = skillDetails; }
    public List<PositionCategoryEvolutionVO> getCategoryEvolution() { return categoryEvolution; }
    public void setCategoryEvolution(List<PositionCategoryEvolutionVO> categoryEvolution) { this.categoryEvolution = categoryEvolution; }
    public List<PositionYearOverviewVO> getYearOverview() { return yearOverview; }
    public void setYearOverview(List<PositionYearOverviewVO> yearOverview) { this.yearOverview = yearOverview; }
    public List<JobEvolutionStageVO> getJobStageStats() { return jobStageStats; }
    public void setJobStageStats(List<JobEvolutionStageVO> jobStageStats) { this.jobStageStats = jobStageStats; }
    public List<JobEvolutionTransitionVO> getJobTransitions() { return jobTransitions; }
    public void setJobTransitions(List<JobEvolutionTransitionVO> jobTransitions) { this.jobTransitions = jobTransitions; }
    public String getJobEvolutionType() { return jobEvolutionType; }
    public void setJobEvolutionType(String jobEvolutionType) { this.jobEvolutionType = jobEvolutionType; }
    public String getJobEvolutionConclusion() { return jobEvolutionConclusion; }
    public void setJobEvolutionConclusion(String jobEvolutionConclusion) { this.jobEvolutionConclusion = jobEvolutionConclusion; }
}
