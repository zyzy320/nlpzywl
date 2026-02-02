package org.iflytek.system.mapper;

import java.util.List;
import java.util.Map;
import org.iflytek.system.domain.Team;

/**
 * 队伍 Mapper
 */
public interface TeamMapper
{
    /**
     * 新增队伍
     */
    int insertTeam(Team team);

    /**
     * 根据主键查询
     */
    Team selectTeamById(Long teamId);

    /**
     * 查询竞赛的所有队伍列表（包含成员数）
     *
     * @param competitionId 竞赛ID
     * @return 队伍列表
     */
    List<Map<String, Object>> selectTeamsByCompetitionId(Long competitionId);

    /**
     * 更新队伍成员信息
     *
     * @param team 队伍实体（只需包含 teamId 和 teamMembers）
     * @return 影响行数
     */
    int updateTeamMembers(Team team);

    /**
     * 查询所有队伍
     * @return 队伍列表
     */
    List<Team> selectAllTeams();
}

