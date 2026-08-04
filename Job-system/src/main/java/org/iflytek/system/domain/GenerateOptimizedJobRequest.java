package org.iflytek.system.domain;

import java.util.Map;

/**
 * 岗位智能优化-生成请求体
 * 与前端 generateOptimizedJob(payload) 的入参一一对应
 *
 * @author ruoyi
 */
public class GenerateOptimizedJobRequest
{
    /** 模式：existing=优化已有岗位，new=新建岗位 */
    private String mode;

    /** 已有岗位ID（existing 模式必传） */
    private Long jobId;

    /** 原岗位完整内容（existing 模式由前端带回，便于展示对比） */
    private Map<String, Object> originJob;

    /** 业务需求（用户输入的优化方向） */
    private String requirement;

    /** 新建岗位信息（new 模式，含 desc 岗位描述） */
    private Map<String, Object> newJob;

    /** 上一次优化结果（迭代优化时传入） */
    private Map<String, Object> previousResult;

    /** 字段级优化：focus responsibilities/requirements/requiredSkills/preferredSkills/intro */
    private String focusField;

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public Map<String, Object> getOriginJob() { return originJob; }
    public void setOriginJob(Map<String, Object> originJob) { this.originJob = originJob; }

    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }

    public Map<String, Object> getNewJob() { return newJob; }
    public void setNewJob(Map<String, Object> newJob) { this.newJob = newJob; }

    public Map<String, Object> getPreviousResult() { return previousResult; }
    public void setPreviousResult(Map<String, Object> previousResult) { this.previousResult = previousResult; }

    public String getFocusField() { return focusField; }
    public void setFocusField(String focusField) { this.focusField = focusField; }
}
