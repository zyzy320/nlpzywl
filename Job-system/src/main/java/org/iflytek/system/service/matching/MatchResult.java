package org.iflytek.system.service.matching;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Explainable facts produced by the shared engine before role-specific adaptation. */
public class MatchResult
{
    public static final String ALGORITHM_VERSION = "unified-match-v1";

    private int compositeScore;
    private int skillCoverage;
    private List<String> matchedSkills = new ArrayList<>();
    private List<String> partialMatchedSkills = new ArrayList<>();
    private List<String> transferableSkills = new ArrayList<>();
    private List<String> missingSkills = new ArrayList<>();
    private List<String> missingPreferredSkills = new ArrayList<>();
    private List<SkillEvidence> skillEvidence = new ArrayList<>();
    private List<Map<String, Object>> dimensionScores = new ArrayList<>();

    public int getCompositeScore() { return compositeScore; }
    public void setCompositeScore(int compositeScore) { this.compositeScore = compositeScore; }
    public int getSkillCoverage() { return skillCoverage; }
    public void setSkillCoverage(int skillCoverage) { this.skillCoverage = skillCoverage; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
    public List<String> getPartialMatchedSkills() { return partialMatchedSkills; }
    public void setPartialMatchedSkills(List<String> partialMatchedSkills) { this.partialMatchedSkills = partialMatchedSkills; }
    public List<String> getTransferableSkills() { return transferableSkills; }
    public void setTransferableSkills(List<String> transferableSkills) { this.transferableSkills = transferableSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
    public List<String> getMissingPreferredSkills() { return missingPreferredSkills; }
    public void setMissingPreferredSkills(List<String> missingPreferredSkills) { this.missingPreferredSkills = missingPreferredSkills; }
    public List<SkillEvidence> getSkillEvidence() { return skillEvidence; }
    public void setSkillEvidence(List<SkillEvidence> skillEvidence) { this.skillEvidence = skillEvidence; }
    public List<Map<String, Object>> getDimensionScores() { return dimensionScores; }
    public void setDimensionScores(List<Map<String, Object>> dimensionScores) { this.dimensionScores = dimensionScores; }
}
