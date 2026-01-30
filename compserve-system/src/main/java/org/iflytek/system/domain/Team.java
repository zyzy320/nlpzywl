package org.iflytek.system.domain;

import java.util.Date;

/**
 * 队伍信息实体，对应表 team
 */
public class Team
{
    /** 队伍ID */
    private Long teamId;

    /** 关联竞赛ID */
    private Long competitionId;

    /** 队伍名称 */
    private String teamName;

    /** 队伍成员 JSON 字符串 */
    private String teamMembers;

    /** 创建时间 */
    private Date createTime;

    public Long getTeamId()
    {
        return teamId;
    }

    public void setTeamId(Long teamId)
    {
        this.teamId = teamId;
    }

    public Long getCompetitionId()
    {
        return competitionId;
    }

    public void setCompetitionId(Long competitionId)
    {
        this.competitionId = competitionId;
    }

    public String getTeamName()
    {
        return teamName;
    }

    public void setTeamName(String teamName)
    {
        this.teamName = teamName;
    }

    public String getTeamMembers()
    {
        return teamMembers;
    }

    public void setTeamMembers(String teamMembers)
    {
        this.teamMembers = teamMembers;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }
}

