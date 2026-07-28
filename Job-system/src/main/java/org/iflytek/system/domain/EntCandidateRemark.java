package org.iflytek.system.domain;

import java.util.Date;

/**
 * 候选人面试官评价对象 ent_candidate_remark
 *
 * @author ruoyi
 */
public class EntCandidateRemark
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 候选人ID */
    private Long candidateId;

    /** 评价人 */
    private String author;

    /** 评价内容 */
    private String content;

    /** 创建时间 */
    private Date createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}