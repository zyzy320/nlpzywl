package org.iflytek.system.domain.vo.evolution;

import java.math.BigDecimal;

public class PositionEvolutionSummaryVO {

    private String positionName;
    private String standardPositionName;
    private Integer startYear;
    private Integer endYear;
    private String evolutionRange;

    private Integer startJobPostingCount;

    private Integer endJobPostingCount;

    private String evolutionConfidence;

    private String evolutionScope;
    private Integer totalSkillCount;
    private Integer addedSkillCount;
    private Integer enhancedSkillCount;
    private Integer stableSkillCount;
    private Integer weakenedSkillCount;
    private BigDecimal avgDemandChange;
    private BigDecimal avgLevelChange;
    private String overallTrend;
    private String startRawPositionName;
    private String endRawPositionName;
    private BigDecimal rawPositionNameSimilarity;
    private String positionNameEvolution;

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getStandardPositionName() { return standardPositionName; }
    public void setStandardPositionName(String standardPositionName) { this.standardPositionName = standardPositionName; }
    public Integer getStartYear() { return startYear; }
    public void setStartYear(Integer startYear) { this.startYear = startYear; }
    public Integer getEndYear() { return endYear; }
    public void setEndYear(Integer endYear) { this.endYear = endYear; }
    public String getEvolutionRange() { return evolutionRange; }
    public void setEvolutionRange(String evolutionRange) { this.evolutionRange = evolutionRange; }
    public Integer getStartJobPostingCount() { return startJobPostingCount; }
    public void setStartJobPostingCount(Integer startJobPostingCount) { this.startJobPostingCount = startJobPostingCount; }
    public Integer getEndJobPostingCount() { return endJobPostingCount; }
    public void setEndJobPostingCount(Integer endJobPostingCount) { this.endJobPostingCount = endJobPostingCount; }
    public String getEvolutionConfidence() { return evolutionConfidence; }
    public void setEvolutionConfidence(String evolutionConfidence) { this.evolutionConfidence = evolutionConfidence; }
    public String getEvolutionScope() { return evolutionScope; }
    public void setEvolutionScope(String evolutionScope) { this.evolutionScope = evolutionScope; }
    public Integer getTotalSkillCount() { return totalSkillCount; }
    public void setTotalSkillCount(Integer totalSkillCount) { this.totalSkillCount = totalSkillCount; }
    public Integer getAddedSkillCount() { return addedSkillCount; }
    public void setAddedSkillCount(Integer addedSkillCount) { this.addedSkillCount = addedSkillCount; }
    public Integer getEnhancedSkillCount() { return enhancedSkillCount; }
    public void setEnhancedSkillCount(Integer enhancedSkillCount) { this.enhancedSkillCount = enhancedSkillCount; }
    public Integer getStableSkillCount() { return stableSkillCount; }
    public void setStableSkillCount(Integer stableSkillCount) { this.stableSkillCount = stableSkillCount; }
    public Integer getWeakenedSkillCount() { return weakenedSkillCount; }
    public void setWeakenedSkillCount(Integer weakenedSkillCount) { this.weakenedSkillCount = weakenedSkillCount; }
    public BigDecimal getAvgDemandChange() { return avgDemandChange; }
    public void setAvgDemandChange(BigDecimal avgDemandChange) { this.avgDemandChange = avgDemandChange; }
    public BigDecimal getAvgLevelChange() { return avgLevelChange; }
    public void setAvgLevelChange(BigDecimal avgLevelChange) { this.avgLevelChange = avgLevelChange; }
    public String getOverallTrend() { return overallTrend; }
    public void setOverallTrend(String overallTrend) { this.overallTrend = overallTrend; }
    public String getStartRawPositionName() { return startRawPositionName; }
    public void setStartRawPositionName(String startRawPositionName) { this.startRawPositionName = startRawPositionName; }
    public String getEndRawPositionName() { return endRawPositionName; }
    public void setEndRawPositionName(String endRawPositionName) { this.endRawPositionName = endRawPositionName; }
    public BigDecimal getRawPositionNameSimilarity() { return rawPositionNameSimilarity; }
    public void setRawPositionNameSimilarity(BigDecimal rawPositionNameSimilarity) { this.rawPositionNameSimilarity = rawPositionNameSimilarity; }
    public String getPositionNameEvolution() { return positionNameEvolution; }
    public void setPositionNameEvolution(String positionNameEvolution) { this.positionNameEvolution = positionNameEvolution; }
}
