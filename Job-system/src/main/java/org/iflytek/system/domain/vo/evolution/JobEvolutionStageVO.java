package org.iflytek.system.domain.vo.evolution;

import java.math.BigDecimal;

/**
 * 岗位在单个时间阶段的需求状态。
 */
public class JobEvolutionStageVO {

    private String stage;
    private Integer stageCode;
    private Integer sampleCount;
    private Boolean valid;
    private String confidence;
    private String status;
    private String compareStage;
    private Integer compareSampleCount;
    private Integer changeCount;
    private BigDecimal changeRate;
    private String representativeRawName;
    private Integer rawNameCount;
    private BigDecimal capabilityScore;
    private String capabilityLevel;
    private BigDecimal skillIntensity;
    private BigDecimal advancedSkillRatio;
    private Integer effectiveSkillCount;
    private Integer skillCategoryCount;

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public Integer getStageCode() { return stageCode; }
    public void setStageCode(Integer stageCode) { this.stageCode = stageCode; }
    public Integer getSampleCount() { return sampleCount; }
    public void setSampleCount(Integer sampleCount) { this.sampleCount = sampleCount; }
    public Boolean getValid() { return valid; }
    public void setValid(Boolean valid) { this.valid = valid; }
    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCompareStage() { return compareStage; }
    public void setCompareStage(String compareStage) { this.compareStage = compareStage; }
    public Integer getCompareSampleCount() { return compareSampleCount; }
    public void setCompareSampleCount(Integer compareSampleCount) { this.compareSampleCount = compareSampleCount; }
    public Integer getChangeCount() { return changeCount; }
    public void setChangeCount(Integer changeCount) { this.changeCount = changeCount; }
    public BigDecimal getChangeRate() { return changeRate; }
    public void setChangeRate(BigDecimal changeRate) { this.changeRate = changeRate; }
    public String getRepresentativeRawName() { return representativeRawName; }
    public void setRepresentativeRawName(String representativeRawName) { this.representativeRawName = representativeRawName; }
    public Integer getRawNameCount() { return rawNameCount; }
    public void setRawNameCount(Integer rawNameCount) { this.rawNameCount = rawNameCount; }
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
