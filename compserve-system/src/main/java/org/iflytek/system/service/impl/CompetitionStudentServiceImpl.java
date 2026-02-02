package org.iflytek.system.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionParticipation;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.system.domain.Team;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionParticipationMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.SysUserMapper;
import org.iflytek.system.mapper.TeamMapper;
import org.iflytek.system.service.ICompetitionStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 学生端竞赛报名服务实现
 */
@Service
public class CompetitionStudentServiceImpl implements ICompetitionStudentService
{
    @Autowired
    private CompetitionMapper competitionMapper;

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private CompetitionRegisterMapper competitionRegisterMapper;

    @Autowired
    private CompetitionParticipationMapper competitionParticipationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    // 使用本地 ObjectMapper 以避免在某些环境下缺少 Bean

    @Override
    public List<Competition> selectAllCompetitions()
    {
        return competitionMapper.selectCompetitionList();
    }

    @Override
    public List<Competition> selectCompetitionsByPage(Integer pageNum, Integer pageSize)
    {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        return competitionMapper.selectCompetitionListByPage(offset, pageSize);
    }

    @Override
    public List<Competition> selectCompetitionsByPageAndFilters(Integer pageNum, Integer pageSize, Map<String, String> filters)
    {
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        return competitionMapper.selectCompetitionListByPageAndFilters(offset, pageSize, filters);
    }

    @Override
    public List<Map<String, Object>> getCompetitionTeams(Long competitionId)
    {
        return teamMapper.selectTeamsByCompetitionId(competitionId);
    }

    /**
     * 报名逻辑：
     * 1. 校验竞赛报名时间
     * 2. 创建队伍或使用已有队伍
     * 3. 根据唯一约束 (competition_id, user_id) 插入或更新报名记录（每个用户在一个竞赛中只能报名一次）
     * 4. 同步创建或检查 competition_participation 记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CompetitionRegister registerCompetition(Long competitionId, Long teamId, String teamName, String teamMembers, Long userId)
    {
        Competition competition = competitionMapper.selectCompetitionById(competitionId);
        if (competition == null)
        {
            throw new ServiceException("竞赛不存在");
        }
        Date now = new Date();
        if (competition.getRegisterStartTime() != null && competition.getRegisterStartTime().after(now))
        {
            throw new ServiceException("当前尚未到报名时间");
        }
        if (competition.getRegisterEndTime() != null && competition.getRegisterEndTime().before(now))
        {
            throw new ServiceException("报名时间已结束");
        }

        Team team;
        String finalTeamName;

        if (teamId != null)
        {
            // 加入已有队伍
            team = teamMapper.selectTeamById(teamId);
            if (team == null)
            {
                throw new ServiceException("队伍不存在");
            }
            if (!team.getCompetitionId().equals(competitionId))
            {
                throw new ServiceException("该队伍不属于该竞赛");
            }
            finalTeamName = team.getTeamName();

            // 更新队伍成员信息（将当前填写的信息写回 JSON）
            if (!StringUtils.isEmpty(teamMembers))
            {
                team.setTeamMembers(teamMembers);
                teamMapper.updateTeamMembers(team);
            }
        }
        else
        {
            // 创建新队伍
            if (StringUtils.isEmpty(teamName))
            {
                throw new ServiceException("队伍名称不能为空");
            }
            team = new Team();
            team.setCompetitionId(competitionId);
            team.setTeamName(teamName);
            team.setTeamMembers(teamMembers);
            team.setCreateTime(now);
            teamMapper.insertTeam(team);
            finalTeamName = teamName;
        }

        // 检查当前用户是否已经报名该竞赛（依赖表上的唯一键防止重复）
        CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(competitionId, userId);
        if (register == null)
        {
            // 当前用户还没有报名，创建新的报名记录
            register = new CompetitionRegister();
            register.setCompetitionId(competitionId);
            register.setTeamId(team.getTeamId());
            register.setTeamName(finalTeamName);
            register.setUserId(userId);
            register.setRegisterTime(now);

            try
            {
                competitionRegisterMapper.insertCompetitionRegister(register);
            }
            catch (Exception e)
            {
                // 违反唯一约束时抛出友好提示
                throw new ServiceException("您已报名该竞赛，请勿重复报名");
            }

            // 初始化参赛记录
            CompetitionParticipation participation = new CompetitionParticipation();
            participation.setParticipationId(register.getRegisterId());
            participation.setParticipationStatus("未提交");
            competitionParticipationMapper.insertCompetitionParticipation(participation);
        }
        else
        {
            // 用户已经报名，但可能是加入其他队伍，更新队伍信息
            register.setTeamId(team.getTeamId());
            register.setTeamName(finalTeamName);
            competitionRegisterMapper.updateCompetitionRegister(register);

            // 确保参赛记录存在
            CompetitionParticipation participation = competitionParticipationMapper.selectById(register.getRegisterId());
            if (participation == null)
            {
                participation = new CompetitionParticipation();
                participation.setParticipationId(register.getRegisterId());
                participation.setParticipationStatus("未提交");
                competitionParticipationMapper.insertCompetitionParticipation(participation);
            }
        }

        syncTeamMembersRegistration(competitionId, team.getTeamId(), finalTeamName, teamMembers, now);

        return register;
    }

    private void syncTeamMembersRegistration(Long competitionId, Long teamId, String teamName, String teamMembers, Date now)
    {
        if (StringUtils.isEmpty(teamMembers))
        {
            return;
        }
        List<Map<String, Object>> members;
        try
        {
            ObjectMapper mapper = new ObjectMapper();
            members = mapper.readValue(teamMembers, new TypeReference<List<Map<String, Object>>>() {});
        }
        catch (Exception e)
        {
            return;
        }
        if (members == null || members.isEmpty())
        {
            return;
        }
        for (Map<String, Object> m : members)
        {
            Object noObj = m.get("studentNo");
            String studentNo = noObj == null ? null : String.valueOf(noObj);
            if (StringUtils.isEmpty(studentNo))
            {
                continue;
            }
            SysUser user = sysUserMapper.selectUserByStudentNo(studentNo);
            if (user == null)
            {
                user = sysUserMapper.selectUserByUserName(studentNo);
            }
            if (user == null || user.getUserId() == null)
            {
                continue;
            }
            if (competitionRegisterMapper.selectByCompetitionAndUser(competitionId, user.getUserId()) != null)
            {
                continue;
            }
            CompetitionRegister r = new CompetitionRegister();
            r.setCompetitionId(competitionId);
            r.setTeamId(teamId);
            r.setTeamName(teamName);
            r.setUserId(user.getUserId());
            r.setRegisterTime(now);
            try
            {
                competitionRegisterMapper.insertCompetitionRegister(r);
            }
            catch (Exception ignored)
            {
                continue;
            }
            CompetitionParticipation p = new CompetitionParticipation();
            p.setParticipationId(r.getRegisterId());
            p.setParticipationStatus("未提交");
            competitionParticipationMapper.insertCompetitionParticipation(p);
        }
    }

    @Override
    public Map<String, Object> getUserCompetitionStatus(Long competitionId, Long userId)
    {
        Map<String, Object> result = new java.util.HashMap<>();
        CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(competitionId, userId);
        if (register == null)
        {
            result.put("registered", false);
            return result;
        }

        Team team = teamMapper.selectTeamById(register.getTeamId());
        result.put("registered", true);
        result.put("registerId", register.getRegisterId());
        result.put("teamId", register.getTeamId());
        result.put("teamName", register.getTeamName());
        result.put("registerTime", register.getRegisterTime());
        result.put("teamMembers", team != null ? team.getTeamMembers() : null);
        return result;
    }

    @Override
    public void submitMaterials(Long registerId, String pptPath, String pdfPath)
    {
        CompetitionParticipation participation = competitionParticipationMapper.selectById(registerId);
        if (participation == null)
        {
            // 首次提交时也允许自动插入一条记录
            participation = new CompetitionParticipation();
            participation.setParticipationId(registerId);
            participation.setParticipationStatus("未提交");
            competitionParticipationMapper.insertCompetitionParticipation(participation);
        }

        participation.setPptPath(pptPath);
        participation.setPdfPath(pdfPath);
        participation.setSubmitTime(new Date());
        participation.setParticipationStatus("已提交");

        competitionParticipationMapper.updateCompetitionParticipation(participation);
    }

    @Override
    public Map<String, Object> getUploadedMaterials(Long registerId)
    {
        CompetitionParticipation participation = competitionParticipationMapper.selectById(registerId);
        Map<String, Object> result = new java.util.HashMap<>();
        if (participation != null)
        {
            result.put("pptPath", participation.getPptPath());
            result.put("pdfPath", participation.getPdfPath());
            result.put("submitTime", participation.getSubmitTime());
            result.put("participationStatus", participation.getParticipationStatus());
        }
        else
        {
            result.put("pptPath", null);
            result.put("pdfPath", null);
            result.put("submitTime", null);
            result.put("participationStatus", null);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getRecentRegistrations(Long userId, Integer limit)
    {
        if (limit == null || limit <= 0)
        {
            limit = 10; // 默认10条
        }
        return competitionRegisterMapper.selectRecentRegistrationsByUser(userId, limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelRegistration(Long registerId, Long userId)
    {
        CompetitionRegister register = competitionRegisterMapper.selectById(registerId);
        if (register == null)
        {
            throw new ServiceException("报名记录不存在");
        }
        if (!register.getUserId().equals(userId))
        {
            throw new ServiceException("无权取消该报名");
        }
        Competition competition = competitionMapper.selectCompetitionById(register.getCompetitionId());
        Date now = new Date();
        if (competition != null && competition.getRegisterEndTime() != null && competition.getRegisterEndTime().before(now))
        {
            throw new ServiceException("报名已截止，无法取消");
        }

        Team team = teamMapper.selectTeamById(register.getTeamId());
        if (team != null && !StringUtils.isEmpty(team.getTeamMembers()))
        {
            String studentNo = null;
            SysUser user = sysUserMapper.selectUserById(userId);
            if (user != null)
            {
                studentNo = StringUtils.isEmpty(user.getStudentNo()) ? user.getUserName() : user.getStudentNo();
            }
            try
            {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.List<java.util.Map<String, Object>> members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                if (members != null && !members.isEmpty())
                {
                    java.util.List<java.util.Map<String, Object>> filtered = new java.util.ArrayList<>();
                    for (java.util.Map<String, Object> m : members)
                    {
                        Object noObj = m.get("studentNo");
                        String mNo = noObj == null ? null : String.valueOf(noObj);
                        if (studentNo != null && studentNo.equals(mNo))
                        {
                            continue;
                        }
                        filtered.add(m);
                    }
                    String newJson = mapper.writeValueAsString(filtered);
                    team.setTeamMembers(newJson);
                    teamMapper.updateTeamMembers(team);
                }
            }
            catch (Exception ignore)
            {
            }
        }

        competitionParticipationMapper.deleteById(registerId);
        return competitionRegisterMapper.deleteById(registerId) > 0;
    }
}

