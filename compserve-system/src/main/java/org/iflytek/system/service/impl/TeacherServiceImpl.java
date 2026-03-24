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
import org.iflytek.system.domain.CompetitionWork;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionParticipationMapper;
import org.iflytek.system.mapper.CompetitionPermissionMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.CompetitionScoreMapper;
import org.iflytek.system.mapper.CompetitionWorkMapper;
import org.iflytek.system.service.ITeacherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private CompetitionParticipationMapper participationMapper;

    @Autowired
    private CompetitionScoreMapper scoreMapper;

    @Autowired
    private CompetitionWorkMapper competitionWorkMapper;

    @Override
    public List<Competition> listPublicCompetitions(String keyword, String status) {
        return competitionMapper.selectCompetitionListWithFilters(keyword, status);
    }

    @Override
    public Map<String, Object> getCompetitionStats() {
        List<Competition> allCompetitions = competitionMapper.selectCompetitionList();

        Date now = new Date();
        int totalCount = allCompetitions.size();
        int inProgressCount = 0;
        int endingSoonCount = 0;

        for (Competition comp : allCompetitions) {
            Date startTime = comp.getRegisterStartTime();
            Date endTime = comp.getRegisterEndTime();

            if (now.compareTo(startTime) >= 0 && now.compareTo(endTime) <= 0) {
                inProgressCount++;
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
        CompetitionPermission permission = permissionMapper.selectByUserAndCompetition(teacherId, competitionId);
        if (permission == null || permission.getPermissionId() != 1) {
            throw new ServiceException("您没有该竞赛的评审权限");
        }

        // Use selectByCompetitionId which returns all registers.
        // We need to group by teamId to show one entry per team.
        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);
        
        // Filter unique teams
        Map<Long, CompetitionRegister> uniqueTeams = new HashMap<>();
        for (CompetitionRegister r : registers) {
            if (r.getTeamId() != null && !uniqueTeams.containsKey(r.getTeamId())) {
                uniqueTeams.put(r.getTeamId(), r);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (CompetitionRegister register : uniqueTeams.values()) {
            // Check if reviewed (any member reviewed? or just check participationId of this register row)
            // Participation is per user/register. But usually submission is one per team.
            // Wait, participation table has participation_id = register_id.
            // If team submission, usually only one member submits?
            // The system seems to use registerId as participationId.
            // If any member submitted, is it visible?
            // Usually we show the team.
            // Let's assume we use the register record we picked (first one).
            
            CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());
            List<CompetitionScore> scores = scoreMapper.selectByParticipationId(register.getRegisterId());
            
            // 获取当前教师的评分
            BigDecimal myScore = null;
            boolean reviewed = false;
            for (CompetitionScore s : scores) {
                if (s.getReviewerId().equals(teacherId)) {
                    reviewed = true;
                    myScore = s.getScore();
                    break;
                }
            }

            int memberCount = 0;
            String advisor = null;
            if (register.getTeamMembers() != null && !register.getTeamMembers().isEmpty()) {
                try {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(register.getTeamMembers());
                    memberCount = members.size();
                    for (int i = 0; i < members.size(); i++) {
                        com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                        if (member != null && "advisor".equals(member.getString("role"))) {
                            advisor = member.getString("name");
                            break;
                        }
                    }
                } catch (Exception e) {
                }
            }

            Map<String, Object> item = new HashMap<>();
            item.put("teamId", register.getTeamId());
            item.put("teamName", register.getTeamName());
            item.put("registerId", register.getRegisterId());
            item.put("participationId", register.getRegisterId());
            item.put("registerTime", register.getRegisterTime());
            item.put("teamMembers", register.getTeamMembers());
            item.put("memberCount", memberCount);
            item.put("advisor", advisor);
            item.put("reviewed", reviewed);
            item.put("score", myScore);
            item.put("submitTime", participation != null ? participation.getSubmitTime() : null);
            item.put("hasMaterials", participation != null &&
                    (participation.getPptPath() != null || participation.getPdfPath() != null));

            result.add(item);
        }
        
        // 按照注册时间排序，确保顺序一致
        result.sort((a, b) -> {
            Date t1 = (Date) a.get("registerTime");
            Date t2 = (Date) b.get("registerTime");
            if (t1 == null) return 1;
            if (t2 == null) return -1;
            return t1.compareTo(t2);
        });

        return result;
    }

    @Override
    public Map<String, Object> getReviewTeamDetail(Long competitionId, Long teamId, Long teacherId) {
        CompetitionPermission permission = permissionMapper.selectByUserAndCompetition(teacherId, competitionId);
        if (permission == null || permission.getPermissionId() != 1) {
            throw new ServiceException("您没有该竞赛的评审权限");
        }

        CompetitionRegister register = registerMapper.selectByCompetitionAndTeam(competitionId, teamId);
        if (register == null) {
            throw new ServiceException("该队伍未报名该竞赛");
        }

        CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());

        Map<String, Object> result = new HashMap<>();
        result.put("teamId", register.getTeamId());
        result.put("teamName", register.getTeamName());
        result.put("registerId", register.getRegisterId());
        result.put("registerTime", register.getRegisterTime());
        result.put("teamMembers", register.getTeamMembers());
        result.put("pptPath", participation != null ? participation.getPptPath() : null);
        result.put("pdfPath", participation != null ? participation.getPdfPath() : null);
        result.put("submitTime", participation != null ? participation.getSubmitTime() : null);

        // 获取详细的文件信息（包含原始文件名）
        if (participation != null) {
            CompetitionWork query = new CompetitionWork();
            query.setParticipationId(register.getRegisterId());
            List<CompetitionWork> works = competitionWorkMapper.selectCompetitionWorkList(query);
            
            List<Map<String, String>> files = new ArrayList<>();
            if (works != null && !works.isEmpty()) {
                for (CompetitionWork work : works) {
                    Map<String, String> file = new HashMap<>();
                    file.put("name", work.getFileName());
                    file.put("url", work.getFilePath());
                    file.put("type", work.getFileType());
                    files.add(file);
                }
            }
            result.put("files", files);
        }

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
        CompetitionParticipation participation = participationMapper.selectById(participationId);
        if (participation == null) {
            throw new ServiceException("参赛记录不存在");
        }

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

        if (!scoreRecord.getReviewerId().equals(teacherId)) {
            throw new ServiceException("您只能删除自己的评分");
        }

        scoreMapper.deleteById(scoreId);
    }

    @Override
    public Map<String, Object> getReviewStats(Long competitionId, Long teacherId) {
        // Use unique teams
        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);
        Map<Long, CompetitionRegister> uniqueTeams = new HashMap<>();
        for (CompetitionRegister r : registers) {
            if (r.getTeamId() != null && !uniqueTeams.containsKey(r.getTeamId())) {
                uniqueTeams.put(r.getTeamId(), r);
            }
        }
        
        int totalTeams = uniqueTeams.size();
        int reviewedCount = 0;
        
        for (CompetitionRegister register : uniqueTeams.values()) {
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

        // Get all unique teams from registers
        List<CompetitionRegister> allTeams = registerMapper.selectAllTeams();
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Long, Map<String, Object>> competitionMap = new HashMap<>();

        for (CompetitionRegister team : allTeams) {
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                try {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(team.getTeamMembers());
                    boolean isAdvisor = false;

                    for (int i = 0; i < members.size(); i++) {
                        com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                        if (member != null) {
                            String teacherName = member.getString("teacherName");
                            if (teacherNickName.equals(teacherName)) {
                                isAdvisor = true;
                                break;
                            }
                        }
                    }

                    if (isAdvisor) {
                        // Find all registers for this team to check participation
                        // Actually we already have competitionId in team (from selectAllTeams)
                        // But we need the registerId for this team/competition to get participation
                        // We can use selectByCompetitionAndTeam
                        CompetitionRegister register = registerMapper.selectByCompetitionAndTeam(team.getCompetitionId(), team.getTeamId());
                        
                        if (register != null) {
                            Competition competition = competitionMapper.selectCompetitionById(register.getCompetitionId());
                            if (competition == null) {
                                continue;
                            }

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

                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> teams = (List<Map<String, Object>>) competitionMap.get(competitionId).get("teams");

                            Map<String, Object> teamItem = new HashMap<>();
                            teamItem.put("teamId", team.getTeamId());
                            teamItem.put("teamName", team.getTeamName());
                            teamItem.put("registerId", register.getRegisterId());
                            teamItem.put("registerTime", register.getRegisterTime());
                            teamItem.put("teamMembers", team.getTeamMembers());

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