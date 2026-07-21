package org.iflytek.system.domain;

import java.util.List;

/**
 * 技能匹配结果DTO
 */
public class SkillMatchDTO
{
    private String positionName;
    private Double matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
}
