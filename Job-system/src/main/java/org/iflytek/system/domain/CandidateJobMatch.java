package org.iflytek.system.domain;

import java.util.Date;

public class CandidateJobMatch
{
    private Long id;
    private Long userId;
    private Long resumeId;
    private Long jobId;
    private Integer compositeScore;
    private String dimensionScores;
    private String matchedSkills;
    private String missingSkills;
    private String algorithmVersion;
    private Date matchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getResumeId() { return resumeId; }
    public void setResumeId(Long resumeId) { this.resumeId = resumeId; }
    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public Integer getCompositeScore() { return compositeScore; }
    public void setCompositeScore(Integer compositeScore) { this.compositeScore = compositeScore; }
    public String getDimensionScores() { return dimensionScores; }
    public void setDimensionScores(String dimensionScores) { this.dimensionScores = dimensionScores; }
    public String getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(String matchedSkills) { this.matchedSkills = matchedSkills; }
    public String getMissingSkills() { return missingSkills; }
    public void setMissingSkills(String missingSkills) { this.missingSkills = missingSkills; }
    public String getAlgorithmVersion() { return algorithmVersion; }
    public void setAlgorithmVersion(String algorithmVersion) { this.algorithmVersion = algorithmVersion; }
    public Date getMatchedAt() { return matchedAt; }
    public void setMatchedAt(Date matchedAt) { this.matchedAt = matchedAt; }
}
