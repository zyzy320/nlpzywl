package org.iflytek.system.domain;

import java.util.Date;

/**
 * 竞赛报名记录，对应表 competition_register
 */
public class CompetitionRegister
{
    /** 报名ID */
    private Long registerId;

    /** 竞赛ID */
    private Long competitionId;

    /** 队伍ID */
    private Long teamId;

    /** 队伍名称（冗余存储） */
    private String teamName;

    /** 报名人用户ID（sys_user） */
    private Long userId;

    /** 报名时间 */
    private Date registerTime;

    /** 队伍成员 JSON 字符串 */
    private String teamMembers;

    public Long getRegisterId()
    {
        return registerId;
    }

    public void setRegisterId(Long registerId)
    {
        this.registerId = registerId;
    }

    public Long getCompetitionId()
    {
        return competitionId;
    }

    public void setCompetitionId(Long competitionId)
    {
        this.competitionId = competitionId;
    }

    public Long getTeamId()
    {
        return teamId;
    }

    public void setTeamId(Long teamId)
    {
        this.teamId = teamId;
    }

    public String getTeamName()
    {
        return teamName;
    }

    public void setTeamName(String teamName)
    {
        this.teamName = teamName;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Date getRegisterTime()
    {
        return registerTime;
    }

    public void setRegisterTime(Date registerTime)
    {
        this.registerTime = registerTime;
    }

    public String getTeamMembers()
    {
        return teamMembers;
    }

    public void setTeamMembers(String teamMembers)
    {
        this.teamMembers = teamMembers;
    }
}

