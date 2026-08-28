package org.iflytek.system.domain.vo.evolution;

import java.math.BigDecimal;

public class SkillEvolutionDetailVO {

    private String positionName;

    private String standardPositionName;

    private Integer startYear;

    private Integer endYear;

    private String evolutionRange;

    private String skillName;

    private String skillCategory;

    private BigDecimal startDemandRate;

    private BigDecimal endDemandRate;

    private BigDecimal demandChangePp;

    private String demandChangeDisplay;

    private BigDecimal startLevel;

    private BigDecimal endLevel;

    private BigDecimal levelChange;

    private String startLevelName;

    private String endLevelName;

    private String evolutionType;

    private String demandEvolution;

    private String levelEvolution;

    private String evolutionConfidence;

    private String evolutionScope;

    private Integer startJobPostingCount;

    private Integer endJobPostingCount;

    /**
     * 技能在该岗位全部年份招聘样本中的累计出现次数。
     * 用于求职者端技能演变默认展示排序。
     */
    private Integer skillOccurrenceCount;

    private String visualGroup;

    private String colorKey;

    private BigDecimal graphImportance;

    private Integer graphRank;

    private Boolean defaultGraphShow;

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
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }
    public BigDecimal getStartDemandRate() { return startDemandRate; }
    public void setStartDemandRate(BigDecimal startDemandRate) { this.startDemandRate = startDemandRate; }
    public BigDecimal getEndDemandRate() { return endDemandRate; }
    public void setEndDemandRate(BigDecimal endDemandRate) { this.endDemandRate = endDemandRate; }
    public BigDecimal getDemandChangePp() { return demandChangePp; }
    public void setDemandChangePp(BigDecimal demandChangePp) { this.demandChangePp = demandChangePp; }
    public String getDemandChangeDisplay() { return demandChangeDisplay; }
    public void setDemandChangeDisplay(String demandChangeDisplay) { this.demandChangeDisplay = demandChangeDisplay; }
    public BigDecimal getStartLevel() { return startLevel; }
    public void setStartLevel(BigDecimal startLevel) { this.startLevel = startLevel; }
    public BigDecimal getEndLevel() { return endLevel; }
    public void setEndLevel(BigDecimal endLevel) { this.endLevel = endLevel; }
    public BigDecimal getLevelChange() { return levelChange; }
    public void setLevelChange(BigDecimal levelChange) { this.levelChange = levelChange; }
    public String getStartLevelName() { return startLevelName; }
    public void setStartLevelName(String startLevelName) { this.startLevelName = startLevelName; }
    public String getEndLevelName() { return endLevelName; }
    public void setEndLevelName(String endLevelName) { this.endLevelName = endLevelName; }
    public String getEvolutionType() { return evolutionType; }
    public void setEvolutionType(String evolutionType) { this.evolutionType = evolutionType; }
    public String getDemandEvolution() { return demandEvolution; }
    public void setDemandEvolution(String demandEvolution) { this.demandEvolution = demandEvolution; }
    public String getLevelEvolution() { return levelEvolution; }
    public void setLevelEvolution(String levelEvolution) { this.levelEvolution = levelEvolution; }
    public String getEvolutionConfidence() { return evolutionConfidence; }
    public void setEvolutionConfidence(String evolutionConfidence) { this.evolutionConfidence = evolutionConfidence; }
    public String getEvolutionScope() { return evolutionScope; }
    public void setEvolutionScope(String evolutionScope) { this.evolutionScope = evolutionScope; }
    public Integer getStartJobPostingCount() { return startJobPostingCount; }
    public void setStartJobPostingCount(Integer startJobPostingCount) { this.startJobPostingCount = startJobPostingCount; }
    public Integer getEndJobPostingCount() { return endJobPostingCount; }
    public void setEndJobPostingCount(Integer endJobPostingCount) { this.endJobPostingCount = endJobPostingCount; }
    public Integer getSkillOccurrenceCount() { return skillOccurrenceCount; }
    public void setSkillOccurrenceCount(Integer skillOccurrenceCount) { this.skillOccurrenceCount = skillOccurrenceCount; }
    public String getVisualGroup() { return visualGroup; }
    public void setVisualGroup(String visualGroup) { this.visualGroup = visualGroup; }
    public String getColorKey() { return colorKey; }
    public void setColorKey(String colorKey) { this.colorKey = colorKey; }
    public BigDecimal getGraphImportance() { return graphImportance; }
    public void setGraphImportance(BigDecimal graphImportance) { this.graphImportance = graphImportance; }
    public Integer getGraphRank() { return graphRank; }
    public void setGraphRank(Integer graphRank) { this.graphRank = graphRank; }
    public Boolean getDefaultGraphShow() { return defaultGraphShow; }
    public void setDefaultGraphShow(Boolean defaultGraphShow) { this.defaultGraphShow = defaultGraphShow; }
}
