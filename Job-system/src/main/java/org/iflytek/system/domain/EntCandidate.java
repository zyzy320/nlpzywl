package org.iflytek.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.iflytek.common.core.domain.BaseEntity;

/**
 * 候选人对象 ent_candidate
 * 企业端-人才管理模块的主表
 *
 * @author ruoyi
 */
public class EntCandidate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 候选人编码（模拟ID cand-001 等） */
    private String candidateCode;

    /** 姓名 */
    private String name;

    /** 电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 学历 */
    private String education;

    /** 经验 */
    private String experience;

    /** 所在地 */
    private String location;

    /** 期望薪资 */
    private String expectedSalary;

    /** 当前职位 */
    private String currentTitle;

    /** 应聘岗位名（冗余，便于列表直接展示） */
    private String applyJob;

    /** 应聘岗位ID（关联ent_job.id） */
    private Long applyJobId;

    /** 解析状态 success/failed/parsing */
    private String parseStatus;

    /** 综合匹配分 0-100 */
    private Integer matchScore;

    /** 技能覆盖率 % */
    private Integer skillCoverage;

    /** 差距技能（JSON数组字符串） */
    private String gaps;

    /** 招聘阶段 screening/interview/candidate/rejected */
    private String stage;

    /** 推荐结论 strong/recommend/pending/reject */
    private String conclusion;

    /** 简历文件路径 */
    private String resumePath;

    /** 简历文件名（下载时显示） */
    private String resumeName;

    /** 关联的求职者用户ID */
    private Long candidateUserId;
    /** 所属企业账号用户ID */
    private Long enterpriseUserId;

    /** 关联的求职者简历版本ID */
    private Long candidateResumeId;

    /** MinIO 中的简历对象名 */
    private String resumeObjectKey;

    /** 简历来源：candidate / enterprise / legacy */
    private String resumeSource;

    /** 候选人基础信息（JSON） */
    private String profileJson;

    /** 诊断详情（JSON，缓存） */
    private String diagnosisJson;

    /** 记录状态 0正常 1停用 */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCandidateCode() { return candidateCode; }
    public void setCandidateCode(String v) { this.candidateCode = v; }

    public String getName() { return name; }
    public void setName(String v) { this.name = v; }

    public String getPhone() { return phone; }
    public void setPhone(String v) { this.phone = v; }

    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }

    public String getEducation() { return education; }
    public void setEducation(String v) { this.education = v; }

    public String getExperience() { return experience; }
    public void setExperience(String v) { this.experience = v; }

    public String getLocation() { return location; }
    public void setLocation(String v) { this.location = v; }

    public String getExpectedSalary() { return expectedSalary; }
    public void setExpectedSalary(String v) { this.expectedSalary = v; }

    public String getCurrentTitle() { return currentTitle; }
    public void setCurrentTitle(String v) { this.currentTitle = v; }

    public String getApplyJob() { return applyJob; }
    public void setApplyJob(String v) { this.applyJob = v; }

    public Long getApplyJobId() { return applyJobId; }
    public void setApplyJobId(Long v) { this.applyJobId = v; }

    public String getParseStatus() { return parseStatus; }
    public void setParseStatus(String v) { this.parseStatus = v; }

    public Integer getMatchScore() { return matchScore; }
    public void setMatchScore(Integer v) { this.matchScore = v; }

    public Integer getSkillCoverage() { return skillCoverage; }
    public void setSkillCoverage(Integer v) { this.skillCoverage = v; }

    public String getGaps() { return gaps; }
    public void setGaps(String v) { this.gaps = v; }

    public String getStage() { return stage; }
    public void setStage(String v) { this.stage = v; }

    public String getConclusion() { return conclusion; }
    public void setConclusion(String v) { this.conclusion = v; }

    public String getResumePath() { return resumePath; }
    public void setResumePath(String v) { this.resumePath = v; }

    public String getResumeName() { return resumeName; }
    public void setResumeName(String v) { this.resumeName = v; }

    public Long getCandidateUserId() { return candidateUserId; }
    public void setCandidateUserId(Long v) { this.candidateUserId = v; }

    public Long getEnterpriseUserId() { return enterpriseUserId; }
    public void setEnterpriseUserId(Long v) { this.enterpriseUserId = v; }

    public Long getCandidateResumeId() { return candidateResumeId; }
    public void setCandidateResumeId(Long v) { this.candidateResumeId = v; }

    public String getResumeObjectKey() { return resumeObjectKey; }
    public void setResumeObjectKey(String v) { this.resumeObjectKey = v; }

    public String getResumeSource() { return resumeSource; }
    public void setResumeSource(String v) { this.resumeSource = v; }

    public String getProfileJson() { return profileJson; }
    public void setProfileJson(String v) { this.profileJson = v; }

    public String getDiagnosisJson() { return diagnosisJson; }
    public void setDiagnosisJson(String v) { this.diagnosisJson = v; }

    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("applyJob", getApplyJob())
            .append("stage", getStage())
            .toString();
    }
}
