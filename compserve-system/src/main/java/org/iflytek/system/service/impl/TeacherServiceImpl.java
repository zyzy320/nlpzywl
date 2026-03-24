package org.iflytek.system.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionParticipation;
import org.iflytek.system.domain.CompetitionPermission;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.system.domain.CompetitionScore;
import org.iflytek.system.domain.CompetitionWork;
import org.iflytek.system.domain.TeacherTeam;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionParticipationMapper;
import org.iflytek.system.mapper.CompetitionPermissionMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.CompetitionScoreMapper;
import org.iflytek.system.mapper.CompetitionWorkMapper;
import org.iflytek.system.mapper.SysUserMapper;
import org.iflytek.system.mapper.TeacherTeamMapper;
import org.iflytek.system.service.ITeacherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Teacher-side review service implementation.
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

    @Autowired
    private TeacherTeamMapper teacherTeamMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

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
            throw new ServiceException("You do not have review permission for this competition");
        }

        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);
        Map<Long, CompetitionRegister> uniqueTeams = new HashMap<>();
        for (CompetitionRegister r : registers) {
            if (r.getTeamId() != null && !uniqueTeams.containsKey(r.getTeamId())) {
                uniqueTeams.put(r.getTeamId(), r);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (CompetitionRegister register : uniqueTeams.values()) {
            CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());
            List<CompetitionScore> scores = scoreMapper.selectByParticipationId(register.getRegisterId());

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
            String advisor = buildAdvisorLabel(register.getTeamId());
            if (register.getTeamMembers() != null && !register.getTeamMembers().isEmpty()) {
                try {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(register.getTeamMembers());
                    memberCount = members.size();
                } catch (Exception e) {
                    log.warn("Failed to parse team members: {}", register.getTeamMembers(), e);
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
        if ((permission == null || permission.getPermissionId() != 1) && !isTeamAdvisor(teacherId, teamId)) {
            throw new ServiceException("You do not have permission to view this team");
        }

        CompetitionRegister register = registerMapper.selectByCompetitionAndTeam(competitionId, teamId);
        if (register == null) {
            throw new ServiceException("This team is not registered for the competition");
        }

        CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());

        Map<String, Object> result = new HashMap<>();
        result.put("teamId", register.getTeamId());
        result.put("teamName", register.getTeamName());
        result.put("registerId", register.getRegisterId());
        result.put("registerTime", register.getRegisterTime());
        result.put("teamMembers", register.getTeamMembers());
        result.put("advisor", buildAdvisorLabel(register.getTeamId()));
        result.put("pptPath", participation != null ? participation.getPptPath() : null);
        result.put("pdfPath", participation != null ? participation.getPdfPath() : null);
        result.put("submitTime", participation != null ? participation.getSubmitTime() : null);
        result.put("finalScore", participation != null ? participation.getFinalScore() : null);
        result.put("submissionStatus", participation != null && participation.getSubmitTime() != null ? "已提交" : "未提交");

        List<CompetitionWork> works = loadParticipationWorks(register.getRegisterId());
        result.put("files", buildFileResponses(works));
        result.put("hasMaterials", hasMaterials(participation, works));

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
            throw new ServiceException("Participation record not found");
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
            throw new ServiceException("Score record not found");
        }

        if (!scoreRecord.getReviewerId().equals(teacherId)) {
            throw new ServiceException("You can only update your own score");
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
            throw new ServiceException("Score record not found");
        }

        if (!scoreRecord.getReviewerId().equals(teacherId)) {
            throw new ServiceException("You can only delete your own score");
        }

        scoreMapper.deleteById(scoreId);
    }

    @Override
    public Map<String, Object> getReviewStats(Long competitionId, Long teacherId) {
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
        org.iflytek.common.core.domain.entity.SysUser teacher = sysUserMapper.selectUserById(teacherId);
        if (teacher == null || StringUtils.isEmpty(teacher.getPhonenumber())) {
            return new ArrayList<>();
        }

        List<CompetitionRegister> allTeams = registerMapper.selectAllTeams();
        if (allTeams == null || allTeams.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        Map<Long, Map<String, Object>> competitionMap = new HashMap<>();
        List<Long> teamIds = new ArrayList<>();
        for (CompetitionRegister team : allTeams) {
            if (team.getTeamId() != null && !teamIds.contains(team.getTeamId())) {
                teamIds.add(team.getTeamId());
            }
        }

        Map<Long, List<TeacherTeam>> teacherByTeamId = new HashMap<>();
        List<TeacherTeam> teacherTeams = teamIds.isEmpty() ? new ArrayList<>() : teacherTeamMapper.selectByTeamIds(teamIds);
        if (teacherTeams != null) {
            for (TeacherTeam row : teacherTeams) {
                teacherByTeamId.computeIfAbsent(row.getTeamId(), key -> new ArrayList<>()).add(row);
            }
        }

        for (CompetitionRegister team : allTeams) {
            List<TeacherTeam> advisors = teacherByTeamId.get(team.getTeamId());
            boolean isAdvisor = advisors != null && advisors.stream()
                    .anyMatch(item -> teacher.getPhonenumber().equals(item.getPhone()));
            if (!isAdvisor) {
                continue;
            }

            CompetitionRegister register = registerMapper.selectByCompetitionAndTeam(team.getCompetitionId(), team.getTeamId());
            if (register == null) {
                continue;
            }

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

            Map<String, Object> leaderInfo = extractLeaderInfo(team.getTeamMembers());
            Map<String, Object> teamItem = new HashMap<>();
            teamItem.put("teamId", team.getTeamId());
            teamItem.put("teamName", team.getTeamName());
            teamItem.put("competitionId", competitionId);
            teamItem.put("competitionName", competition.getCompetitionName());
            teamItem.put("registerId", register.getRegisterId());
            teamItem.put("registerTime", register.getRegisterTime());
            teamItem.put("teamMembers", team.getTeamMembers());
            teamItem.put("advisor", buildAdvisorLabel(team.getTeamId()));
            teamItem.put("leaderName", leaderInfo.get("name"));
            teamItem.put("leaderStudentNo", leaderInfo.get("studentNo"));
            teamItem.put("leaderMajor", leaderInfo.get("major"));

            CompetitionParticipation participation = participationMapper.selectById(register.getRegisterId());
            List<CompetitionWork> works = loadParticipationWorks(register.getRegisterId());
            boolean canReview = permissionMapper.selectByUserAndCompetition(teacherId, competitionId) != null;
            boolean reviewed = scoreMapper.selectByParticipationId(register.getRegisterId()).stream()
                    .anyMatch(s -> s.getReviewerId().equals(teacherId));

            if (participation != null) {
                teamItem.put("pptPath", participation.getPptPath());
                teamItem.put("pdfPath", participation.getPdfPath());
                teamItem.put("submitTime", participation.getSubmitTime());
                teamItem.put("finalScore", participation.getFinalScore());
            }
            teamItem.put("files", buildFileResponses(works));
            teamItem.put("workName", resolveWorkName(works));
            teamItem.put("hasMaterials", hasMaterials(participation, works));
            teamItem.put("materialStatus", hasMaterials(participation, works) ? "已上传材料" : "未上传材料");
            teamItem.put("submissionStatus", participation != null && participation.getSubmitTime() != null ? "已提交" : "未提交");
            teamItem.put("canReview", canReview);
            teamItem.put("reviewed", reviewed);

            teams.add(teamItem);
        }

        result.addAll(competitionMap.values());
        return result;
    }

    private String buildAdvisorLabel(Long teamId) {
        if (teamId == null) {
            return null;
        }
        List<TeacherTeam> advisors = teacherTeamMapper.selectByTeamId(teamId);
        if (advisors == null || advisors.isEmpty()) {
            return null;
        }

        List<String> names = new ArrayList<>();
        for (TeacherTeam item : advisors) {
            String phone = item.getPhone();
            if (StringUtils.isEmpty(phone)) {
                continue;
            }
            org.iflytek.common.core.domain.entity.SysUser teacher = sysUserMapper.selectUserByPhone(phone);
            if (teacher != null) {
                String displayName = teacher.getNickName();
                if (StringUtils.isEmpty(displayName)) {
                    displayName = teacher.getUserName();
                }
                names.add(StringUtils.isEmpty(displayName) ? phone : displayName);
            } else {
                names.add(phone);
            }
        }
        return names.isEmpty() ? null : String.join(" / ", names);
    }

    private boolean isTeamAdvisor(Long teacherId, Long teamId) {
        if (teacherId == null || teamId == null) {
            return false;
        }
        org.iflytek.common.core.domain.entity.SysUser teacher = sysUserMapper.selectUserById(teacherId);
        if (teacher == null || StringUtils.isEmpty(teacher.getPhonenumber())) {
            return false;
        }
        List<TeacherTeam> advisors = teacherTeamMapper.selectByTeamId(teamId);
        if (advisors == null || advisors.isEmpty()) {
            return false;
        }
        return advisors.stream().anyMatch(item -> teacher.getPhonenumber().equals(item.getPhone()));
    }

    @Override
    public org.iflytek.common.core.domain.entity.SysUser getTeacherByPhone(String phone) {
        return sysUserMapper.selectUserByPhone(phone);
    }

    private Map<String, Object> extractLeaderInfo(String teamMembers) {
        Map<String, Object> leader = new HashMap<>();
        leader.put("name", null);
        leader.put("studentNo", null);
        leader.put("major", null);
        if (StringUtils.isEmpty(teamMembers)) {
            return leader;
        }
        try {
            com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(teamMembers);
            if (members == null) {
                return leader;
            }
            for (int i = 0; i < members.size(); i++) {
                com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                if (member == null) {
                    continue;
                }
                String role = member.getString("role");
                if ("leader".equalsIgnoreCase(role)) {
                    leader.put("name", member.getString("name"));
                    leader.put("studentNo", member.getString("studentNo"));
                    leader.put("major", member.getString("major"));
                    return leader;
                }
            }
            if (!members.isEmpty()) {
                com.alibaba.fastjson2.JSONObject first = members.getJSONObject(0);
                if (first != null) {
                    leader.put("name", first.getString("name"));
                    leader.put("studentNo", first.getString("studentNo"));
                    leader.put("major", first.getString("major"));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse team members for leader info: {}", teamMembers, e);
        }
        return leader;
    }

    private List<CompetitionWork> loadParticipationWorks(Long participationId) {
        CompetitionWork query = new CompetitionWork();
        query.setParticipationId(participationId);
        List<CompetitionWork> works = competitionWorkMapper.selectCompetitionWorkList(query);
        return works == null ? new ArrayList<>() : works;
    }

    private List<Map<String, String>> buildFileResponses(List<CompetitionWork> works) {
        List<Map<String, String>> files = new ArrayList<>();
        if (works == null) {
            return files;
        }
        for (CompetitionWork work : works) {
            Map<String, String> file = new HashMap<>();
            file.put("name", work.getFileName());
            file.put("url", work.getFilePath());
            file.put("type", work.getFileType());
            files.add(file);
        }
        return files;
    }

    private String resolveWorkName(List<CompetitionWork> works) {
        if (works == null || works.isEmpty()) {
            return null;
        }
        for (CompetitionWork work : works) {
            if (!StringUtils.isEmpty(work.getFileName())) {
                return work.getFileName();
            }
        }
        return null;
    }

    private boolean hasMaterials(CompetitionParticipation participation, List<CompetitionWork> works) {
        if (participation != null && (!StringUtils.isEmpty(participation.getPptPath()) || !StringUtils.isEmpty(participation.getPdfPath()))) {
            return true;
        }
        return works != null && !works.isEmpty();
    }
}