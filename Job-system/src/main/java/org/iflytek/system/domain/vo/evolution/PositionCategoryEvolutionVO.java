package org.iflytek.system.domain.vo.evolution;

import java.math.BigDecimal;

public class PositionCategoryEvolutionVO {

    private String positionName;
    private String standardPositionName;
    private Integer startYear;
    private Integer endYear;
    private String evolutionRange;
    private String skillCategory;
    private BigDecimal startCategoryDemandRate;
    private BigDecimal endCategoryDemandRate;
    private BigDecimal categoryDemandChangePp;
    private String evolutionTrend;

    private String visualGroup;

    private String colorKey;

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
    public String getSkillCategory() { return skillCategory; }
    public void setSkillCategory(String skillCategory) { this.skillCategory = skillCategory; }
    public BigDecimal getStartCategoryDemandRate() { return startCategoryDemandRate; }
    public void setStartCategoryDemandRate(BigDecimal startCategoryDemandRate) { this.startCategoryDemandRate = startCategoryDemandRate; }
    public BigDecimal getEndCategoryDemandRate() { return endCategoryDemandRate; }
    public void setEndCategoryDemandRate(BigDecimal endCategoryDemandRate) { this.endCategoryDemandRate = endCategoryDemandRate; }
    public BigDecimal getCategoryDemandChangePp() { return categoryDemandChangePp; }
    public void setCategoryDemandChangePp(BigDecimal categoryDemandChangePp) { this.categoryDemandChangePp = categoryDemandChangePp; }
    public String getEvolutionTrend() { return evolutionTrend; }
    public void setEvolutionTrend(String evolutionTrend) { this.evolutionTrend = evolutionTrend; }
    public String getVisualGroup() { return visualGroup; }
    public void setVisualGroup(String visualGroup) { this.visualGroup = visualGroup; }
    public String getColorKey() { return colorKey; }
    public void setColorKey(String colorKey) { this.colorKey = colorKey; }
}
