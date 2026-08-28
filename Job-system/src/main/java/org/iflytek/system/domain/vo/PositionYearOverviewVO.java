package org.iflytek.system.domain.vo;

import java.math.BigDecimal;

public class PositionYearOverviewVO {

    private String positionName;
    private String standardPositionName;
    private Integer year;
    private Integer sampleCount;
    private String representativeRawPositionName;
    private Integer rawPositionNameCount;
    private BigDecimal capabilityScore;
    private String capabilityLevel;
    private BigDecimal skillIntensity;
    private BigDecimal advancedSkillRatio;
    private Integer effectiveSkillCount;
    private Integer skillCategoryCount;

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public String getStandardPositionName() { return standardPositionName; }
    public void setStandardPositionName(String standardPositionName) { this.standardPositionName = standardPositionName; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public Integer getSampleCount() { return sampleCount; }
    public void setSampleCount(Integer sampleCount) { this.sampleCount = sampleCount; }
    public String getRepresentativeRawPositionName() { return representativeRawPositionName; }
    public void setRepresentativeRawPositionName(String representativeRawPositionName) { this.representativeRawPositionName = representativeRawPositionName; }
    public Integer getRawPositionNameCount() { return rawPositionNameCount; }
    public void setRawPositionNameCount(Integer rawPositionNameCount) { this.rawPositionNameCount = rawPositionNameCount; }
    public BigDecimal getCapabilityScore() { return capabilityScore; }
    public void setCapabilityScore(BigDecimal capabilityScore) { this.capabilityScore = capabilityScore; }
    public String getCapabilityLevel() { return capabilityLevel; }
    public void setCapabilityLevel(String capabilityLevel) { this.capabilityLevel = capabilityLevel; }
    public BigDecimal getSkillIntensity() { return skillIntensity; }
    public void setSkillIntensity(BigDecimal skillIntensity) { this.skillIntensity = skillIntensity; }
    public BigDecimal getAdvancedSkillRatio() { return advancedSkillRatio; }
    public void setAdvancedSkillRatio(BigDecimal advancedSkillRatio) { this.advancedSkillRatio = advancedSkillRatio; }
    public Integer getEffectiveSkillCount() { return effectiveSkillCount; }
    public void setEffectiveSkillCount(Integer effectiveSkillCount) { this.effectiveSkillCount = effectiveSkillCount; }
    public Integer getSkillCategoryCount() { return skillCategoryCount; }
    public void setSkillCategoryCount(Integer skillCategoryCount) { this.skillCategoryCount = skillCategoryCount; }
}
