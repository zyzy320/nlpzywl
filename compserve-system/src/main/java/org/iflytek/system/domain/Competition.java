package org.iflytek.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 竞赛基础信息实体，对应表 competition
 *
 * 仅用于学生端竞赛报名相关功能。
 */
public class Competition
{
    // 在 Competition 类中添加属性
    private Integer teamCount;

    /** 赛事状态 (用于查询接收参数：not_started, ongoing, finished) */
    private String status;

    /** 竞赛ID */
    private Long competitionId;

    /** 竞赛名称 */
    private String competitionName;

    /** 竞赛说明 */
    private String description;

    /** 竞赛类型 */
    private String competitionType;

    /** 竞赛链接 */
    private String competitionLink;

    /** 宣传图片路径 */
    private String bannerImage;

    /** 通知公告 */
    private String announcement;

    /** 报名开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date registerStartTime;

    /** 报名结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date registerEndTime;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    public Long getCompetitionId()
    {
        return competitionId;
    }

    public void setCompetitionId(Long competitionId)
    {
        this.competitionId = competitionId;
    }

    public String getCompetitionName()
    {
        return competitionName;
    }

    public void setCompetitionName(String competitionName)
    {
        this.competitionName = competitionName;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getCompetitionType()
    {
        return competitionType;
    }

    public void setCompetitionType(String competitionType)
    {
        this.competitionType = competitionType;
    }

    public Date getRegisterStartTime()
    {
        return registerStartTime;
    }

    public void setRegisterStartTime(Date registerStartTime)
    {
        this.registerStartTime = registerStartTime;
    }

    public Date getRegisterEndTime()
    {
        return registerEndTime;
    }

    public void setRegisterEndTime(Date registerEndTime)
    {
        this.registerEndTime = registerEndTime;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Date getUpdateTime()
    {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    public String getCompetitionLink()
    {
        return competitionLink;
    }

    public void setCompetitionLink(String competitionLink)
    {
        this.competitionLink = competitionLink;
    }

    public String getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(String bannerImage) {
        this.bannerImage = bannerImage;
    }

    public String getAnnouncement() {
        return announcement;
    }

    public void setAnnouncement(String announcement) {
        this.announcement = announcement;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    // 添加对应的 Getter 和 Setter
    public Integer getTeamCount() {
        //测试
        return teamCount;
    }

    public void setTeamCount(Integer teamCount) {
        //测试
        this.teamCount = teamCount;
    }
}

