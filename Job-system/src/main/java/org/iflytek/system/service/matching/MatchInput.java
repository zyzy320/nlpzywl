package org.iflytek.system.service.matching;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Role-neutral input consumed by the shared person-job matching engine. */
public class MatchInput
{
    private String jobTitle;
    private List<String> requiredSkills = new ArrayList<>();
    private List<String> preferredSkills = new ArrayList<>();
    private String jobRequirements;
    private String jobDescription;
    private List<String> declaredSkills = new ArrayList<>();
    private String professionalSummary;
    private String projectExperience;
    private String workExperience;
    private String education;
    private BigDecimal workYears;
    private List<String> targetPositions = new ArrayList<>();

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = safe(requiredSkills); }
    public List<String> getPreferredSkills() { return preferredSkills; }
    public void setPreferredSkills(List<String> preferredSkills) { this.preferredSkills = safe(preferredSkills); }
    public String getJobRequirements() { return jobRequirements; }
    public void setJobRequirements(String jobRequirements) { this.jobRequirements = jobRequirements; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public List<String> getDeclaredSkills() { return declaredSkills; }
    public void setDeclaredSkills(List<String> declaredSkills) { this.declaredSkills = safe(declaredSkills); }
    public String getProfessionalSummary() { return professionalSummary; }
    public void setProfessionalSummary(String professionalSummary) { this.professionalSummary = professionalSummary; }
    public String getProjectExperience() { return projectExperience; }
    public void setProjectExperience(String projectExperience) { this.projectExperience = projectExperience; }
    public String getWorkExperience() { return workExperience; }
    public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public BigDecimal getWorkYears() { return workYears; }
    public void setWorkYears(BigDecimal workYears) { this.workYears = workYears; }
    public List<String> getTargetPositions() { return targetPositions; }
    public void setTargetPositions(List<String> targetPositions) { this.targetPositions = safe(targetPositions); }

    private List<String> safe(List<String> values)
    {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }
}
