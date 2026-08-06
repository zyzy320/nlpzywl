package org.iflytek.system.domain.vo.profilebeta;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试版个人画像接口模型。
 */
public final class CandidateProfileBetaModels
{
    private CandidateProfileBetaModels() {}

    public static class Overview
    {
        private ProfileScope scope;
        private Long selectedResumeId;
        private int resumeCount;
        private String primaryTarget;
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date updatedAt;
        private BasicInfo basicInfo = new BasicInfo();
        private Metrics metrics = new Metrics();
        private List<ResumeOption> resumeOptions = new ArrayList<>();
        private List<EducationItem> education = new ArrayList<>();
        private List<CertificationItem> certifications = new ArrayList<>();
        private List<TimelineItem> timeline = new ArrayList<>();
        private List<GraphSkill> graphSkills = new ArrayList<>();

        public ProfileScope getScope() { return scope; }
        public void setScope(ProfileScope scope) { this.scope = scope; }
        public Long getSelectedResumeId() { return selectedResumeId; }
        public void setSelectedResumeId(Long selectedResumeId) { this.selectedResumeId = selectedResumeId; }
        public int getResumeCount() { return resumeCount; }
        public void setResumeCount(int resumeCount) { this.resumeCount = resumeCount; }
        public String getPrimaryTarget() { return primaryTarget; }
        public void setPrimaryTarget(String primaryTarget) { this.primaryTarget = primaryTarget; }
        public Date getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
        public BasicInfo getBasicInfo() { return basicInfo; }
        public void setBasicInfo(BasicInfo basicInfo) { this.basicInfo = basicInfo; }
        public Metrics getMetrics() { return metrics; }
        public void setMetrics(Metrics metrics) { this.metrics = metrics; }
        public List<ResumeOption> getResumeOptions() { return resumeOptions; }
        public void setResumeOptions(List<ResumeOption> resumeOptions) { this.resumeOptions = resumeOptions; }
        public List<EducationItem> getEducation() { return education; }
        public void setEducation(List<EducationItem> education) { this.education = education; }
        public List<CertificationItem> getCertifications() { return certifications; }
        public void setCertifications(List<CertificationItem> certifications) { this.certifications = certifications; }
        public List<TimelineItem> getTimeline() { return timeline; }
        public void setTimeline(List<TimelineItem> timeline) { this.timeline = timeline; }
        public List<GraphSkill> getGraphSkills() { return graphSkills; }
        public void setGraphSkills(List<GraphSkill> graphSkills) { this.graphSkills = graphSkills; }
    }

    public static class BasicInfo
    {
        private String realName;
        private String phone;
        private String email;
        private String city;
        private BigDecimal workYears;
        private String employmentStatus;

        public String getRealName() { return realName; }
        public void setRealName(String realName) { this.realName = realName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public BigDecimal getWorkYears() { return workYears; }
        public void setWorkYears(BigDecimal workYears) { this.workYears = workYears; }
        public String getEmploymentStatus() { return employmentStatus; }
        public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }
    }

    public static class Metrics
    {
        private BigDecimal workYears;
        private int experienceCount;
        private int projectCount;

        public BigDecimal getWorkYears() { return workYears; }
        public void setWorkYears(BigDecimal workYears) { this.workYears = workYears; }
        public int getExperienceCount() { return experienceCount; }
        public void setExperienceCount(int experienceCount) { this.experienceCount = experienceCount; }
        public int getProjectCount() { return projectCount; }
        public void setProjectCount(int projectCount) { this.projectCount = projectCount; }
    }

    public static class ResumeOption
    {
        private Long id;
        private String name;
        private boolean defaultResume;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public boolean isDefaultResume() { return defaultResume; }
        public void setDefaultResume(boolean defaultResume) { this.defaultResume = defaultResume; }
    }

    public static class EducationItem
    {
        private String title;
        private String detail;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }

    public static class CertificationItem
    {
        private String name;
        private String detail;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }

    public static class TimelineItem
    {
        private String startDate;
        private String endDate;
        private String company;
        private String position;
        private String description;
        private String entryType;
        private boolean parsed;
        private List<String> sourceResumeNames = new ArrayList<>();

        public String getStartDate() { return startDate; }
        public void setStartDate(String startDate) { this.startDate = startDate; }
        public String getEndDate() { return endDate; }
        public void setEndDate(String endDate) { this.endDate = endDate; }
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getEntryType() { return entryType; }
        public void setEntryType(String entryType) { this.entryType = entryType; }
        public boolean isParsed() { return parsed; }
        public void setParsed(boolean parsed) { this.parsed = parsed; }
        public List<String> getSourceResumeNames() { return sourceResumeNames; }
        public void setSourceResumeNames(List<String> sourceResumeNames) { this.sourceResumeNames = sourceResumeNames; }
    }

    public static class GraphSkill
    {
        private String key;
        private String name;
        private String category;
        private int resumeCount;

        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public int getResumeCount() { return resumeCount; }
        public void setResumeCount(int resumeCount) { this.resumeCount = resumeCount; }
    }

    public static class SkillPage
    {
        private List<SkillItem> rows = new ArrayList<>();
        private List<String> categories = new ArrayList<>();
        private long total;
        private int pageNum;
        private int pageSize;

        public List<SkillItem> getRows() { return rows; }
        public void setRows(List<SkillItem> rows) { this.rows = rows; }
        public List<String> getCategories() { return categories; }
        public void setCategories(List<String> categories) { this.categories = categories; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public int getPageNum() { return pageNum; }
        public void setPageNum(int pageNum) { this.pageNum = pageNum; }
        public int getPageSize() { return pageSize; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    }

    public static class SkillItem extends GraphSkill
    {
        private int resumeTotal;
        private BigDecimal coverageRate;
        private int evidenceCount;
        private List<String> sourceResumeNames = new ArrayList<>();

        public int getResumeTotal() { return resumeTotal; }
        public void setResumeTotal(int resumeTotal) { this.resumeTotal = resumeTotal; }
        public BigDecimal getCoverageRate() { return coverageRate; }
        public void setCoverageRate(BigDecimal coverageRate) { this.coverageRate = coverageRate; }
        public int getEvidenceCount() { return evidenceCount; }
        public void setEvidenceCount(int evidenceCount) { this.evidenceCount = evidenceCount; }
        public List<String> getSourceResumeNames() { return sourceResumeNames; }
        public void setSourceResumeNames(List<String> sourceResumeNames) { this.sourceResumeNames = sourceResumeNames; }
    }

    public static class SkillEvidence
    {
        private String skillKey;
        private String skillName;
        private List<EvidenceItem> evidence = new ArrayList<>();

        public String getSkillKey() { return skillKey; }
        public void setSkillKey(String skillKey) { this.skillKey = skillKey; }
        public String getSkillName() { return skillName; }
        public void setSkillName(String skillName) { this.skillName = skillName; }
        public List<EvidenceItem> getEvidence() { return evidence; }
        public void setEvidence(List<EvidenceItem> evidence) { this.evidence = evidence; }
    }

    public static class EvidenceItem
    {
        private String resumeName;
        private String excerpt;

        public String getResumeName() { return resumeName; }
        public void setResumeName(String resumeName) { this.resumeName = resumeName; }
        public String getExcerpt() { return excerpt; }
        public void setExcerpt(String excerpt) { this.excerpt = excerpt; }
    }

    public static class Recommendation
    {
        private Long id;
        private String title;
        private String company;
        private String tag;
        private Integer emergingScore;
        private int match;
        private String reason;
        private String algorithmVersion;
        private List<String> matchedSkills = new ArrayList<>();
        private List<String> missingSkills = new ArrayList<>();
        private Map<String, Integer> dimensionScores = new LinkedHashMap<>();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCompany() { return company; }
        public void setCompany(String company) { this.company = company; }
        public String getTag() { return tag; }
        public void setTag(String tag) { this.tag = tag; }
        public Integer getEmergingScore() { return emergingScore; }
        public void setEmergingScore(Integer emergingScore) { this.emergingScore = emergingScore; }
        public int getMatch() { return match; }
        public void setMatch(int match) { this.match = match; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public String getAlgorithmVersion() { return algorithmVersion; }
        public void setAlgorithmVersion(String algorithmVersion) { this.algorithmVersion = algorithmVersion; }
        public List<String> getMatchedSkills() { return matchedSkills; }
        public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
        public Map<String, Integer> getDimensionScores() { return dimensionScores; }
        public void setDimensionScores(Map<String, Integer> dimensionScores) { this.dimensionScores = dimensionScores; }
    }
}
