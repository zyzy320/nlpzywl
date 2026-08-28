package org.iflytek.system.domain.vo.evolution;

import java.math.BigDecimal;

/**
 * 两个相邻阶段之间的岗位演变判断。
 */
public class JobEvolutionTransitionVO {

    private String fromStage;
    private String toStage;
    private String type;
    private String confidence;
    private String description;
    private Integer fromSampleCount;
    private Integer toSampleCount;
    private BigDecimal changeRate;
    private String fromRawName;
    private String toRawName;
    private BigDecimal nameSimilarity;
    private String nameEvolution;
    private BigDecimal fromCapabilityScore;
    private BigDecimal toCapabilityScore;
    private BigDecimal capabilityChange;
    private String evolutionEvidence;
    private String jobEvolutionType;
    private String demandEvolutionType;

    public String getFromStage() { return fromStage; }
    public void setFromStage(String fromStage) { this.fromStage = fromStage; }
    public String getToStage() { return toStage; }
    public void setToStage(String toStage) { this.toStage = toStage; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getFromSampleCount() { return fromSampleCount; }
    public void setFromSampleCount(Integer fromSampleCount) { this.fromSampleCount = fromSampleCount; }
    public Integer getToSampleCount() { return toSampleCount; }
    public void setToSampleCount(Integer toSampleCount) { this.toSampleCount = toSampleCount; }
    public BigDecimal getChangeRate() { return changeRate; }
    public void setChangeRate(BigDecimal changeRate) { this.changeRate = changeRate; }
    public String getFromRawName() { return fromRawName; }
    public void setFromRawName(String fromRawName) { this.fromRawName = fromRawName; }
    public String getToRawName() { return toRawName; }
    public void setToRawName(String toRawName) { this.toRawName = toRawName; }
    public BigDecimal getNameSimilarity() { return nameSimilarity; }
    public void setNameSimilarity(BigDecimal nameSimilarity) { this.nameSimilarity = nameSimilarity; }
    public String getNameEvolution() { return nameEvolution; }
    public void setNameEvolution(String nameEvolution) { this.nameEvolution = nameEvolution; }
    public BigDecimal getFromCapabilityScore() { return fromCapabilityScore; }
    public void setFromCapabilityScore(BigDecimal fromCapabilityScore) { this.fromCapabilityScore = fromCapabilityScore; }
    public BigDecimal getToCapabilityScore() { return toCapabilityScore; }
    public void setToCapabilityScore(BigDecimal toCapabilityScore) { this.toCapabilityScore = toCapabilityScore; }
    public BigDecimal getCapabilityChange() { return capabilityChange; }
    public void setCapabilityChange(BigDecimal capabilityChange) { this.capabilityChange = capabilityChange; }
    public String getEvolutionEvidence() { return evolutionEvidence; }
    public void setEvolutionEvidence(String evolutionEvidence) { this.evolutionEvidence = evolutionEvidence; }
    public String getJobEvolutionType() { return jobEvolutionType; }
    public void setJobEvolutionType(String jobEvolutionType) { this.jobEvolutionType = jobEvolutionType; }
    public String getDemandEvolutionType() { return demandEvolutionType; }
    public void setDemandEvolutionType(String demandEvolutionType) { this.demandEvolutionType = demandEvolutionType; }
}
