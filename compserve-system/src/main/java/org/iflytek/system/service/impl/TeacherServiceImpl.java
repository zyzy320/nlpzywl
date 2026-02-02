package org.iflytek.system.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionParticipation;
import org.iflytek.system.domain.CompetitionPermission;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.system.domain.CompetitionScore;
import org.iflytek.system.domain.Team;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionParticipationMapper;
import org.iflytek.system.mapper.CompetitionPermissionMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.CompetitionScoreMapper;
import org.iflytek.system.mapper.TeamMapper;
import org.iflytek.system.service.ITeacherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

/**
 * 教师端服务实现
 */
@Service
public class TeacherServiceImpl implements ITeacherService {

    Logger log = LoggerFactory.getLogger(TeacherServiceImpl.class.getName());
    @Autowired
    private CompetitionMapper competitionMapper;

    @Autowired
    private CompetitionPermissionMapper permissionMapper;

    @Autowired
    private CompetitionRegisterMapper registerMapper;

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private CompetitionParticipationMapper participationMapper;

    @Autowired
    private CompetitionScoreMapper scoreMapper;

    @Override
    public List<Competition> listPublicCompetitions(String keyword, String status) {
        // 在数据库层面进行筛选，让PageHelper能够正确计算总数
        // 注意：PageHelper会在调用此方法之前启动分页，所以这里不需要手动处理分页
        return competitionMapper.selectCompetitionListWithFilters(keyword, status);
    }

    @Override
    public Map<String, Object> getCompetitionStats() {
        // 查询所有竞赛（不考虑筛选条件）
        List<Competition> allCompetitions = competitionMapper.selectCompetitionList();

        Date now = new Date();
        int totalCount = allCompetitions.size();
        int inProgressCount = 0;
        int endingSoonCount = 0;

        for (Competition comp : allCompetitions) {
            Date startTime = comp.getRegisterStartTime();
            Date endTime = comp.getRegisterEndTime();

            // 判断是否进行中
            if (now.compareTo(startTime) >= 0 && now.compareTo(endTime) <= 0) {
                inProgressCount++;
                // 判断是否即将结束（24小时内）
                long hoursLeft = (endTime.getTime() - now.getTime()) / (1000 * 60 * 60);
                if (hoursLeft > 0 && hoursLeft <= 24) {
                    endingSoonCount++;
                }
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCompetitions", totalCount);
        stats.put("inProgress", inProgressCount);
        stats.put("endingSoon", endingSoonCount);
        // 平均参与率和平均得分需要从其他表查询，这里先使用默认值
        stats.put("avgParticipation", 75);
        stats.put("avgScore", 72.5);
        stats.put("competitionIncrease", 15);
        stats.put("participationIncrease", 3);
        stats.put("scoreDecrease", 1.5);

        return stats;
    }

    @Override
    public Competition getCompetitionDetail(Long competitionId) {
        return competitionMapper.selectCompetitionById(competitionId);
    }

    @Override
    public List<Map<String, Object>> getReviewableCompetitions(Long teacherId) {
        // 查询教师有权限的竞赛ID列表
        List<Long> competitionIds = permissionMapper.selectCompetitionIdsByUser(teacherId);

        if (competitionIds == null || competitionIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Long competitionId : competitionIds) {
            Competition competition = competitionMapper.selectCompetitionById(competitionId);
            if (competition == null) {
                continue;
            }

            // 查询该竞赛的队伍数量和已评审数量
            Map<String, Object> stats = getReviewStats(competitionId, teacherId);

            Map<String, Object> item = new HashMap<>();
            item.put("competitionId", competition.getCompetitionId());
            item.put("competitionName", competition.getCompetitionName());
            item.put("competitionType", competition.getCompetitionType());
            item.put("registerStartTime", competition.getRegisterStartTime());
            item.put("registerEndTime", competition.getRegisterEndTime());
            item.put("description", competition.getDescription());
            item.put("totalTeams", stats.get("totalTeams"));
            item.put("reviewedCount", stats.get("reviewedCount"));

            result.add(item);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getReviewTeams(Long competitionId, Long teacherId) {
        // 检查权限
        CompetitionPermission permission = permissionMapper.selectByUserAndCompetition(teacherId, competitionId);
        if (permission == null || permission.getPermissionId() != 1) {
            throw new ServiceException("您没有该竞赛的评审权限");
        }

        // 查询该竞赛的所有报名记录
        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (CompetitionRegister register : registers) {
            Team team = teamMapper.selectTeamById(register.getTeamId());
            if (team == null) {
                continue;
            }

            // 查询该队伍的评分记录（当前教师是否已评分）
            CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());
            List<CompetitionScore> scores = scoreMapper.selectByParticipationId(register.getRegisterId());
            boolean reviewed = scores.stream().anyMatch(s -> s.getReviewerId().equals(teacherId));

            // 计算成员数量
            int memberCount = 0;
            String advisor = null;
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                try {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(team.getTeamMembers());
                    memberCount = members.size();
                    // 尝试从成员信息中提取指导老师（如果有的话）
                    for (int i = 0; i < members.size(); i++) {
                        com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                        if (member != null && "advisor".equals(member.getString("role"))) {
                            advisor = member.getString("name");
                            break;
                        }
                    }
                } catch (Exception e) {
                    // JSON解析失败，使用默认值
                }
            }

            Map<String, Object> item = new HashMap<>();
            item.put("teamId", team.getTeamId());
            item.put("teamName", team.getTeamName());
            item.put("registerId", register.getRegisterId());
            item.put("participationId", register.getRegisterId());
            item.put("registerTime", register.getRegisterTime());
            item.put("teamMembers", team.getTeamMembers());
            item.put("memberCount", memberCount);
            item.put("advisor", advisor);
            item.put("reviewed", reviewed);
            item.put("hasMaterials", participation != null &&
                    (participation.getPptPath() != null || participation.getPdfPath() != null));

            result.add(item);
        }

        return result;
    }

    @Override
    public Map<String, Object> getReviewTeamDetail(Long competitionId, Long teamId, Long teacherId) {
        // 检查权限
        CompetitionPermission permission = permissionMapper.selectByUserAndCompetition(teacherId, competitionId);
        if (permission == null || permission.getPermissionId() != 1) {
            throw new ServiceException("您没有该竞赛的评审权限");
        }

        Team team = teamMapper.selectTeamById(teamId);
        if (team == null) {
            throw new ServiceException("队伍不存在");
        }

        CompetitionRegister register = registerMapper.selectByCompetitionAndTeam(competitionId, teamId);
        if (register == null) {
            throw new ServiceException("该队伍未报名该竞赛");
        }

        CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());

        Map<String, Object> result = new HashMap<>();
        result.put("teamId", team.getTeamId());
        result.put("teamName", team.getTeamName());
        result.put("registerId", register.getRegisterId());
        result.put("registerTime", register.getRegisterTime());
        result.put("teamMembers", team.getTeamMembers());
        result.put("pptPath", participation != null ? participation.getPptPath() : null);
        result.put("pdfPath", participation != null ? participation.getPdfPath() : null);
        result.put("submitTime", participation != null ? participation.getSubmitTime() : null);

        return result;
    }

    @Override
    public List<Map<String, Object>> getTeamScores(Long participationId) {
        List<CompetitionScore> scores = scoreMapper.selectByParticipationId(participationId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (CompetitionScore score : scores) {
            Map<String, Object> item = new HashMap<>();
            item.put("scoreId", score.getScoreId());
            item.put("reviewerId", score.getReviewerId());
            item.put("reviewerName", score.getReviewerName());
            item.put("score", score.getScore());
            item.put("comment", score.getComment());
            item.put("scoreTime", score.getScoreTime());
            result.add(item);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitScore(Long participationId, Long teacherId, String teacherNickName, BigDecimal score, String comment) {
        // 检查参赛记录是否存在
        CompetitionParticipation participation = participationMapper.selectById(participationId);
        if (participation == null) {
            throw new ServiceException("参赛记录不存在");
        }

        // 检查是否已评分（可选：允许多次评分）
        // 这里允许同一教师对同一队伍多次评分，如果需要限制，可以添加检查逻辑

        CompetitionScore scoreRecord = new CompetitionScore();
        scoreRecord.setParticipationId(participationId);
        scoreRecord.setReviewerId(teacherId);
        scoreRecord.setReviewerName(teacherNickName);
        scoreRecord.setScore(score);
        scoreRecord.setComment(comment);
        scoreRecord.setScoreTime(new Date());

        scoreMapper.insertScore(scoreRecord);

        return scoreRecord.getScoreId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScore(Long scoreId, Long teacherId, BigDecimal score, String comment) {
        CompetitionScore scoreRecord = scoreMapper.selectById(scoreId);
        if (scoreRecord == null) {
            throw new ServiceException("评分记录不存在");
        }

        // 检查权限：只能修改自己的评分
        if (!scoreRecord.getReviewerId().equals(teacherId)) {
            throw new ServiceException("您只能修改自己的评分");
        }

        scoreRecord.setScore(score);
        scoreRecord.setComment(comment);
        scoreRecord.setScoreTime(new Date());

        scoreMapper.updateScore(scoreRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScore(Long scoreId, Long teacherId) {
        CompetitionScore scoreRecord = scoreMapper.selectById(scoreId);
        if (scoreRecord == null) {
            throw new ServiceException("评分记录不存在");
        }

        // 检查权限：只能删除自己的评分
        if (!scoreRecord.getReviewerId().equals(teacherId)) {
            throw new ServiceException("您只能删除自己的评分");
        }

        scoreMapper.deleteById(scoreId);
    }

    @Override
    public Map<String, Object> getReviewStats(Long competitionId, Long teacherId) {
        // 查询该竞赛的所有报名记录
        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);
        int totalTeams = registers.size();

        // 查询当前教师已评审的队伍数
        int reviewedCount = 0;
        for (CompetitionRegister register : registers) {
            List<CompetitionScore> scores = scoreMapper.selectByParticipationId(register.getRegisterId());
            boolean reviewed = scores.stream().anyMatch(s -> s.getReviewerId().equals(teacherId));
            if (reviewed) {
                reviewedCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalTeams", totalTeams);
        result.put("reviewedCount", reviewedCount);
        result.put("unreviewedCount", totalTeams - reviewedCount);

        return result;
    }

    @Override
    public List<Map<String, Object>> getMyTeamCompetitions(Long teacherId, String teacherNickName) {
        if (teacherNickName == null || teacherNickName.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // 查询所有队伍
        List<Team> allTeams = teamMapper.selectAllTeams();
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Long, Map<String, Object>> competitionMap = new HashMap<>();

        for (Team team : allTeams) {
            // 解析队伍成员JSON，查找指导老师
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                try {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(team.getTeamMembers());
                    boolean isAdvisor = false;

                    for (int i = 0; i < members.size(); i++) {
                        com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                        if (member != null) {
                            String teacherName = member.getString("teacherName");

                            // 检查teacherName是否与当前教师的nickName一致
                            if (teacherNickName.equals(teacherName)) {
                                isAdvisor = true;
                                break;
                            }
                        }
                    }

                    if (isAdvisor) {
                        // 查询该队伍参加的竞赛
                        List<CompetitionRegister> registers = registerMapper.selectByTeamId(team.getTeamId());

                        for (CompetitionRegister register : registers) {
                            Competition competition = competitionMapper.selectCompetitionById(register.getCompetitionId());
                            if (competition == null) {
                                continue;
                            }

                            // 使用竞赛ID作为key，避免重复
                            Long competitionId = competition.getCompetitionId();
                            if (!competitionMap.containsKey(competitionId)) {
                                Map<String, Object> compItem = new HashMap<>();
                                compItem.put("competitionId", competition.getCompetitionId());
                                compItem.put("competitionName", competition.getCompetitionName());
                                compItem.put("competitionType", competition.getCompetitionType());
                                compItem.put("registerStartTime", competition.getRegisterStartTime());
                                compItem.put("registerEndTime", competition.getRegisterEndTime());
                                compItem.put("description", competition.getDescription());
                                compItem.put("teams", new ArrayList<>());

                                competitionMap.put(competitionId, compItem);
                            }

                            // 添加队伍信息到该竞赛
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> teams = (List<Map<String, Object>>) competitionMap.get(competitionId).get("teams");

                            Map<String, Object> teamItem = new HashMap<>();
                            teamItem.put("teamId", team.getTeamId());
                            teamItem.put("teamName", team.getTeamName());
                            teamItem.put("registerId", register.getRegisterId());
                            teamItem.put("registerTime", register.getRegisterTime());
                            teamItem.put("teamMembers", team.getTeamMembers());

                            // 查询参赛材料
                            CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());
                            if (participation != null) {
                                teamItem.put("pptPath", participation.getPptPath());
                                teamItem.put("pdfPath", participation.getPdfPath());
                                teamItem.put("submitTime", participation.getSubmitTime());
                                teamItem.put("finalScore", participation.getFinalScore());
                            }

                            teams.add(teamItem);
                        }
                    }
                } catch (Exception e) {
                    log.error("解析队伍成员JSON失败: {}", team.getTeamMembers(), e);
                }
            }
        }

        result.addAll(competitionMap.values());
        return result;
    }
}
