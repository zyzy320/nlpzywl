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
import org.iflytek.common.utils.file.FileUtils;
import org.iflytek.system.domain.CompetitionWork;
import org.iflytek.system.mapper.CompetitionWorkMapper;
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
    private CompetitionWorkMapper competitionWorkMapper;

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

    @Autowired
    private org.iflytek.common.utils.file.QiniuUtils qiniuUtils;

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

    @Override
    public Competition getCompetitionById(Long competitionId)
    {
        return competitionMapper.selectCompetitionById(competitionId);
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
            // 规范化成员：仅创建者为 approved，其余为 pending 邀请
            String normalizedMembers = teamMembers;
            try
            {
                ObjectMapper mapper = new ObjectMapper();
                java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
                if (!StringUtils.isEmpty(teamMembers)) {
                    members = mapper.readValue(teamMembers, new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                }
                // 获取创建者学号/用户名
                SysUser creator = sysUserMapper.selectUserById(userId);
                String myNo = null;
                if (creator != null) {
                    myNo = creator.getStudentNo() != null ? creator.getStudentNo() : creator.getUserName();
                }
                boolean hasCreator = false;
                java.util.List<java.util.Map<String, Object>> out = new java.util.ArrayList<>();
                for (java.util.Map<String, Object> m : members) {
                    String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                    if (myNo != null && myNo.equals(mNo)) {
                        hasCreator = true;
                        m.put("status", "approved");
                        m.put("role", "leader");
                        m.remove("type");
                    } else {
                        m.put("status", "pending");
                        m.put("type", "invite");
                        if (creator != null) {
                            String inviterName = null;
                            String candidate = creator.getStudentName();
                            if (candidate == null || candidate.isEmpty()) {
                                candidate = creator.getNickName();
                            }
                            if ((candidate == null || candidate.isEmpty()) && creator.getUserName() != null && !creator.getUserName().isEmpty()) {
                                candidate = creator.getUserName();
                            }
                            inviterName = candidate;
                            m.put("inviterId", userId);
                            m.put("inviterName", inviterName);
                        }
                    }
                    out.add(m);
                }
                if (!hasCreator && myNo != null) {
                    java.util.Map<String, Object> me = new java.util.HashMap<>();
                    me.put("studentNo", myNo);
                    me.put("status", "approved");
                    me.put("role", "leader");
                    out.add(me);
                }
                normalizedMembers = mapper.writeValueAsString(out);
            }
            catch (Exception ignore)
            {
                // 如果解析失败，保持原始JSON，但后续同步时仍只处理approved
            }

            team = new Team();
            team.setCompetitionId(competitionId);
            team.setTeamName(teamName);
            team.setTeamMembers(normalizedMembers);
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
            String status = m.get("status") == null ? "" : String.valueOf(m.get("status")).toLowerCase();
            if (!"approved".equals(status))
            {
                continue;
            }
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
        if (team != null && team.getTeamMembers() != null)
        {
            try
            {
                ObjectMapper mapper = new ObjectMapper();
                java.util.List<java.util.Map<String, Object>> members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                if (members != null)
                {
                    java.util.List<java.util.Map<String, Object>> approved = new java.util.ArrayList<>();
                    boolean isLeader = false;
                    SysUser user = sysUserMapper.selectUserById(userId);
                    String myNo = null;
                    if (user != null)
                    {
                        myNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();
                    }
                    for (java.util.Map<String, Object> m : members)
                    {
                        String status = String.valueOf(m.getOrDefault("status", "")).toLowerCase();
                        if ("approved".equals(status))
                        {
                            String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                            Object nameObj = m.get("name");
                            Object majorObj = m.get("major");
                            if ((nameObj == null || String.valueOf(nameObj).isEmpty())
                                    || (majorObj == null || String.valueOf(majorObj).isEmpty()))
                            {
                                SysUser u2 = null;
                                if (mNo != null && !mNo.isEmpty())
                                {
                                    u2 = sysUserMapper.selectUserByStudentNo(mNo);
                                    if (u2 == null)
                                    {
                                        u2 = sysUserMapper.selectUserByUserName(mNo);
                                    }
                                }
                                if (u2 != null)
                                {
                                    if (nameObj == null || String.valueOf(nameObj).isEmpty())
                                    {
                                        String nn2 = null;
                                        if (u2.getStudentName() != null && !u2.getStudentName().isEmpty()) {
                                            nn2 = u2.getStudentName();
                                        } else if (u2.getNickName() != null && !u2.getNickName().isEmpty()) {
                                            nn2 = u2.getNickName();
                                        } else {
                                            String uname = u2.getUserName();
                                            if (uname != null && !uname.isEmpty() && (mNo == null || !uname.equals(mNo))) {
                                                nn2 = uname;
                                            }
                                        }
                                        if (nn2 != null) m.put("name", nn2);
                                    }
                                    if (majorObj == null || String.valueOf(majorObj).isEmpty())
                                    {
                                        if (u2.getMajorName() != null) m.put("major", u2.getMajorName());
                                    }
                                }
                            }
                            approved.add(m);
                        }
                        String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                        String role = String.valueOf(m.getOrDefault("role", "")).toLowerCase();
                        if (myNo != null && myNo.equals(mNo) && "approved".equals(status) && "leader".equals(role))
                        {
                            isLeader = true;
                        }
                    }
                    result.put("teamMembers", mapper.writeValueAsString(approved));
                    if (!isLeader && myNo != null)
                    {
                        for (java.util.Map<String, Object> m : members)
                        {
                            Object inviterIdObj = m.get("inviterId");
                            Long inviterId = null;
                            try { if (inviterIdObj != null) inviterId = Long.valueOf(String.valueOf(inviterIdObj)); } catch (Exception ignore) { inviterId = null; }
                            if (inviterId != null && inviterId.equals(userId))
                            {
                                isLeader = true;
                                break;
                            }
                        }
                    }
                    result.put("isLeader", isLeader);
                }
                else
                {
                    result.put("teamMembers", "[]");
                    result.put("isLeader", false);
                }
            }
            catch (Exception e)
            {
                result.put("teamMembers", team.getTeamMembers());
                result.put("isLeader", false);
            }
        }
        else
        {
            result.put("teamMembers", null);
            result.put("isLeader", false);
        }
        return result;
    }

    private String stripQueryString(String url) {
        if (url == null) return null;
        int idx = url.indexOf("?");
        if (idx != -1) {
            return url.substring(0, idx);
        }
        return url;
    }

    @Override
    public void submitMaterials(Long registerId, String pptPath, String pdfPath, String fileNames)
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

        // 去除URL中的签名参数（保存纯净的URL）
        if (pptPath != null) pptPath = stripQueryString(pptPath);
        if (pdfPath != null) {
            if (pdfPath.contains("|")) {
                String[] parts = pdfPath.split("\\|");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < parts.length; i++) {
                    if (i > 0) sb.append("|");
                    sb.append(stripQueryString(parts[i]));
                }
                pdfPath = sb.toString();
            } else {
                pdfPath = stripQueryString(pdfPath);
            }
        }
        
        participation.setPptPath(pptPath);
        participation.setPdfPath(pdfPath);
        participation.setSubmitTime(new Date());
        participation.setParticipationStatus("已提交");

        competitionParticipationMapper.updateCompetitionParticipation(participation);

        // 同步保存到 competition_works 表
        competitionWorkMapper.deleteCompetitionWorkByParticipationId(registerId);

        // 解析 fileNames
        java.util.Map<String, String> namesMap = new java.util.HashMap<>();
        if (fileNames != null && !fileNames.isEmpty()) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                namesMap = mapper.readValue(fileNames, new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, String>>(){});
            } catch (Exception ignore) {}
        }

        if (pptPath != null && !pptPath.isEmpty()) {
            CompetitionWork work = new CompetitionWork();
            work.setParticipationId(registerId);
            String name = namesMap.get("ppt");
            if (name == null || name.isEmpty()) {
                name = FileUtils.getName(pptPath);
            }
            work.setFileName(name);
            work.setFilePath(pptPath);
            work.setFileType("ppt");
            work.setCreateTime(new Date());
            competitionWorkMapper.insertCompetitionWork(work);
        }

        if (pdfPath != null && !pdfPath.isEmpty()) {
            String[] parts = pdfPath.split("\\|");
            
            for (String path : parts) {
                if (path == null || path.isEmpty()) continue;
                CompetitionWork work = new CompetitionWork();
                work.setParticipationId(registerId);
                work.setFilePath(path);
                
                String lower = path.toLowerCase();
                String name = "";
                if (lower.endsWith(".zip") || lower.endsWith(".rar") || lower.endsWith(".7z")) {
                    work.setFileType("zip");
                    name = namesMap.get("other");
                } else {
                    work.setFileType("pdf"); // 包含 doc
                    name = namesMap.get("doc");
                }
                
                if (name == null || name.isEmpty()) {
                    name = FileUtils.getName(path);
                }
                work.setFileName(name);
                work.setCreateTime(new Date());
                competitionWorkMapper.insertCompetitionWork(work);
            }
        }
    }

    @Override
    public Map<String, Object> getUploadedMaterials(Long registerId)
    {
        CompetitionParticipation participation = competitionParticipationMapper.selectById(registerId);
        Map<String, Object> result = new java.util.HashMap<>();
        if (participation != null)
        {
            // 优先从 competition_works 查询，如果为空则降级使用 participation 中的字段
            CompetitionWork query = new CompetitionWork();
            query.setParticipationId(registerId);
            List<CompetitionWork> works = competitionWorkMapper.selectCompetitionWorkList(query);
            
            String pptPath = null;
            String pdfPath = null;
            String pptName = null;
            String docName = null;
            String otherName = null;
            String docPath = null;
            String zipPath = null;
            
            if (works != null && !works.isEmpty()) {
                 for (CompetitionWork work : works) {
                     if ("ppt".equals(work.getFileType())) {
                         pptPath = work.getFilePath();
                         pptName = work.getFileName();
                     } else if ("zip".equals(work.getFileType())) {
                         zipPath = work.getFilePath();
                         otherName = work.getFileName();
                     } else {
                         // pdf/doc
                         docPath = work.getFilePath();
                         docName = work.getFileName();
                     }
                 }
                 
                 // 构造 pdfPath
                 if (docPath != null) {
                     pdfPath = docPath;
                 }
                 if (zipPath != null) {
                     if (pdfPath != null) pdfPath += "|" + zipPath;
                     else pdfPath = "|" + zipPath;
                 }
            } else {
                // 降级兼容旧数据
                pptPath = participation.getPptPath();
                pdfPath = participation.getPdfPath();
            }

            // 签名处理
            if (pptPath != null && !pptPath.isEmpty()) {
                pptPath = qiniuUtils.getPrivateUrl(pptPath);
            }
            if (pdfPath != null && !pdfPath.isEmpty()) {
                if (pdfPath.contains("|")) {
                    String[] parts = pdfPath.split("\\|");
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < parts.length; i++) {
                        if (i > 0) sb.append("|");
                        sb.append(qiniuUtils.getPrivateUrl(parts[i]));
                    }
                    pdfPath = sb.toString();
                } else {
                    // 特殊情况：如果是 "|zipPath"，split("|") 会得到 ["", "zipPath"]
                    // 或者只是单文件
                    if (pdfPath.startsWith("|")) {
                         String p = pdfPath.substring(1);
                         pdfPath = "|" + qiniuUtils.getPrivateUrl(p);
                    } else {
                         pdfPath = qiniuUtils.getPrivateUrl(pdfPath);
                    }
                }
            }

            result.put("pptPath", pptPath);
            result.put("pdfPath", pdfPath);
            result.put("pptName", pptName);
            // 构造 pdfNames: docName|otherName
            // 注意处理 null
            String finalDocName = docName == null ? "" : docName;
            String finalOtherName = otherName == null ? "" : otherName;
            // 如果都没有，就不传或者传空串
            if (docName != null || otherName != null) {
                result.put("pdfNames", finalDocName + "|" + finalOtherName);
            } else {
                result.put("pdfNames", "");
            }
            
            result.put("submitTime", participation.getSubmitTime());
            result.put("participationStatus", participation.getParticipationStatus());
        }
        else
        {
            result.put("pptPath", null);
            result.put("pdfPath", null);
            result.put("pptName", null);
            result.put("pdfNames", null);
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
        List<Map<String, Object>> raw = competitionRegisterMapper.selectRecentRegistrationsByUser(userId, limit);
        if (raw == null || raw.isEmpty())
        {
            return raw;
        }
        SysUser user = sysUserMapper.selectUserById(userId);
        String myNo = null;
        if (user != null)
        {
            myNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();
        }
        java.util.List<java.util.Map<String, Object>> filtered = new java.util.ArrayList<>();
        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        for (java.util.Map<String, Object> item : raw)
        {
            Object teamIdObj = item.get("teamId");
            Long teamId = null;
            try
            {
                if (teamIdObj != null)
                {
                    teamId = Long.valueOf(String.valueOf(teamIdObj));
                }
            }
            catch (Exception ignore)
            {
                teamId = null;
            }
            if (teamId == null)
            {
                filtered.add(item);
                continue;
            }
            Team team = teamMapper.selectTeamById(teamId);
            if (team == null || team.getTeamMembers() == null || team.getTeamMembers().isEmpty())
            {
                filtered.add(item);
                continue;
            }
            boolean include = true;
            try
            {
                java.util.List<java.util.Map<String, Object>> members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                if (myNo != null)
                {
                    include = false;
                    for (java.util.Map<String, Object> m : members)
                    {
                        String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                        String status = String.valueOf(m.getOrDefault("status", ""));
                        if (myNo.equals(mNo))
                        {
                            String s = status == null ? "" : status.toLowerCase();
                            if ("approved".equals(s) || "".equals(s))
                            {
                                include = true;
                            }
                            break;
                        }
                    }
                }
            }
            catch (Exception ignore)
            {
                include = true;
            }
            if (include)
            {
                filtered.add(item);
            }
        }
        return filtered;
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

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public boolean removeMember(Long teamId, String studentNo, Long operatorUserId)
    {
        if (teamId == null || StringUtils.isEmpty(studentNo))
        {
            throw new ServiceException("参数不完整");
        }
        Team team = teamMapper.selectTeamById(teamId);
        if (team == null)
        {
            throw new ServiceException("队伍不存在");
        }
        // 计算操作人是否为队长
        boolean operatorIsLeader = false;
        String operatorNo = null;
        SysUser operator = sysUserMapper.selectUserById(operatorUserId);
        if (operator != null)
        {
            operatorNo = operator.getStudentNo() != null ? operator.getStudentNo() : operator.getUserName();
        }
        try
        {
            ObjectMapper mapper = new ObjectMapper();
            java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
            if (!StringUtils.isEmpty(team.getTeamMembers()))
            {
                members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
            }
            for (java.util.Map<String, Object> m : members)
            {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                String status = String.valueOf(m.getOrDefault("status", "")).toLowerCase();
                String role = String.valueOf(m.getOrDefault("role", "")).toLowerCase();
                if (operatorNo != null && operatorNo.equals(mNo) && "approved".equals(status) && "leader".equals(role))
                {
                    operatorIsLeader = true;
                    break;
                }
            }
            if (!operatorIsLeader)
            {
                for (java.util.Map<String, Object> m : members)
                {
                    Object inviterIdObj = m.get("inviterId");
                    Long inviterId = null;
                    try { if (inviterIdObj != null) inviterId = Long.valueOf(String.valueOf(inviterIdObj)); } catch (Exception ignore) { inviterId = null; }
                    if (inviterId != null && inviterId.equals(operatorUserId))
                    {
                        operatorIsLeader = true;
                        break;
                    }
                }
            }
            if (!operatorIsLeader)
            {
                throw new ServiceException("仅队长可移除队员");
            }
            // 构建新成员列表并判断是否需要删除报名
            java.util.List<java.util.Map<String, Object>> filtered = new java.util.ArrayList<>();
            boolean removedApprovedMember = false;
            for (java.util.Map<String, Object> m : members)
            {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo))
                {
                    String status = String.valueOf(m.getOrDefault("status", "")).toLowerCase();
                    if ("approved".equals(status))
                    {
                        removedApprovedMember = true;
                    }
                    continue;
                }
                filtered.add(m);
            }
            String newJson = mapper.writeValueAsString(filtered);
            team.setTeamMembers(newJson);
            teamMapper.updateTeamMembers(team);
            // 如果移除的是已批准成员，同步删除其报名和参赛记录
            if (removedApprovedMember)
            {
                SysUser removedUser = sysUserMapper.selectUserByStudentNo(studentNo);
                if (removedUser == null)
                {
                    removedUser = sysUserMapper.selectUserByUserName(studentNo);
                }
                if (removedUser != null && removedUser.getUserId() != null)
                {
                    CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(team.getCompetitionId(), removedUser.getUserId());
                    if (register != null && register.getTeamId() != null && register.getTeamId().equals(team.getTeamId()))
                    {
                        competitionParticipationMapper.deleteById(register.getRegisterId());
                        competitionRegisterMapper.deleteById(register.getRegisterId());
                    }
                }
            }
            return true;
        }
        catch (ServiceException se)
        {
            throw se;
        }
        catch (Exception e)
        {
            throw new ServiceException("移除队员失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inviteMember(Long teamId, String studentNo, Long inviterUserId)
    {
        Team team = teamMapper.selectTeamById(teamId);
        if (team == null) {
            throw new ServiceException("队伍不存在");
        }
        SysUser inviter = sysUserMapper.selectUserById(inviterUserId);
        String inviterName = null;
        if (inviter != null) {
            String candidate = inviter.getStudentName();
            if (candidate == null || candidate.isEmpty()) {
                candidate = inviter.getNickName();
            }
            if ((candidate == null || candidate.isEmpty()) && inviter.getUserName() != null && !inviter.getUserName().isEmpty()) {
                candidate = inviter.getUserName();
            }
            inviterName = candidate;
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
            }
            SysUser invited = sysUserMapper.selectUserByStudentNo(studentNo);
            if (invited == null) {
                invited = sysUserMapper.selectUserByUserName(studentNo);
            }
            String invitedName = null;
            String invitedMajor = null;
            if (invited != null) {
                String candidate = invited.getStudentName();
                if (candidate == null || candidate.isEmpty()) {
                    candidate = invited.getNickName();
                }
                if ((candidate == null || candidate.isEmpty()) && invited.getUserName() != null && !invited.getUserName().isEmpty()) {
                    if (!invited.getUserName().equals(studentNo)) {
                        candidate = invited.getUserName();
                    }
                }
                invitedName = (candidate != null && !candidate.isEmpty()) ? candidate : null;
                invitedMajor = invited.getMajorName();
            }
            boolean exists = false;
            for (java.util.Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    exists = true;
                    m.put("status", "pending");
                    m.put("type", "invite");
                    m.put("inviterId", inviterUserId);
                    if (inviterName != null) m.put("inviterName", inviterName);
                    if (invitedName != null) m.put("name", invitedName);
                    if (invitedMajor != null) m.put("major", invitedMajor);
                }
            }
            if (!exists) {
                java.util.Map<String, Object> entry = new java.util.HashMap<>();
                entry.put("studentNo", studentNo);
                entry.put("status", "pending");
                entry.put("type", "invite");
                entry.put("inviterId", inviterUserId);
                if (inviterName != null) entry.put("inviterName", inviterName);
                if (invitedName != null) entry.put("name", invitedName);
                if (invitedMajor != null) entry.put("major", invitedMajor);
                members.add(entry);
            }
            String newJson = mapper.writeValueAsString(members);
            team.setTeamMembers(newJson);
            teamMapper.updateTeamMembers(team);
            return true;
        } catch (Exception e) {
            throw new ServiceException("添加邀请失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyJoinTeam(Long teamId, Long applicantUserId, String name, String major, String teacherName)
    {
        Team team = teamMapper.selectTeamById(teamId);
        if (team == null) {
            throw new ServiceException("队伍不存在");
        }
        SysUser user = sysUserMapper.selectUserById(applicantUserId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        String studentNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();
        ObjectMapper mapper = new ObjectMapper();
        try {
            java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
            }
            boolean exists = false;
            for (java.util.Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    exists = true;
                    m.put("status", "pending");
                    m.put("type", "apply");
                }
            }
            if (!exists) {
                java.util.Map<String, Object> entry = new java.util.HashMap<>();
                entry.put("studentNo", studentNo);
                entry.put("status", "pending");
                entry.put("type", "apply");
                
                String finalName = name;
                if (finalName == null || finalName.isEmpty()) {
                    finalName = user.getStudentName();
                    if (finalName == null || finalName.isEmpty()) finalName = user.getNickName();
                }
                if (finalName != null) entry.put("name", finalName);
                
                String finalMajor = major;
                if (finalMajor == null || finalMajor.isEmpty()) {
                    finalMajor = user.getMajorName();
                }
                if (finalMajor != null) entry.put("major", finalMajor);
                
                if (teacherName != null) entry.put("teacherName", teacherName);
                members.add(entry);
            }
            String newJson = mapper.writeValueAsString(members);
            team.setTeamMembers(newJson);
            teamMapper.updateTeamMembers(team);
            return true;
        } catch (Exception e) {
            throw new ServiceException("提交申请失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveMember(Long teamId, String studentNo, Long approverUserId)
    {
        Team team = teamMapper.selectTeamById(teamId);
        if (team == null) {
            throw new ServiceException("队伍不存在");
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
            }
            boolean updated = false;
            for (java.util.Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    m.put("status", "approved");
                    Object nameObj = m.get("name");
                    String nm = nameObj == null ? null : String.valueOf(nameObj);
                    SysUser u = null;
                    if (nm == null || nm.isEmpty()) {
                        u = sysUserMapper.selectUserByStudentNo(studentNo);
                        if (u == null) {
                            u = sysUserMapper.selectUserByUserName(studentNo);
                        }
                        if (u != null) {
                            String nn = null;
                            if (u.getStudentName() != null && !u.getStudentName().isEmpty()) {
                                nn = u.getStudentName();
                            } else if (u.getNickName() != null && !u.getNickName().isEmpty()) {
                                nn = u.getNickName();
                            } else {
                                String uname = u.getUserName();
                                if (uname != null && !uname.isEmpty() && (studentNo == null || !uname.equals(studentNo))) {
                                    nn = uname;
                                }
                            }
                            if (nn != null) m.put("name", nn);
                        }
                    }
                    Object majorObj = m.get("major");
                    String mj = majorObj == null ? null : String.valueOf(majorObj);
                    if ((mj == null || mj.isEmpty())) {
                        if (u == null) {
                            u = sysUserMapper.selectUserByStudentNo(studentNo);
                            if (u == null) {
                                u = sysUserMapper.selectUserByUserName(studentNo);
                            }
                        }
                        if (u != null && u.getMajorName() != null) {
                            m.put("major", u.getMajorName());
                        }
                    }
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                throw new ServiceException("待审批成员不存在");
            }
            String newJson = mapper.writeValueAsString(members);
            team.setTeamMembers(newJson);
            teamMapper.updateTeamMembers(team);

            // 同步报名记录，仅针对刚批准的成员
            Competition competition = competitionMapper.selectCompetitionById(team.getCompetitionId());
            if (competition != null) {
                Date now = new Date();
                syncTeamMembersRegistration(team.getCompetitionId(), team.getTeamId(), team.getTeamName(), newJson, now);
            }
            return true;
        } catch (ServiceException se) {
            throw se;
        } catch (Exception e) {
            throw new ServiceException("审批失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectMember(Long teamId, String studentNo, Long approverUserId)
    {
        Team team = teamMapper.selectTeamById(teamId);
        if (team == null) {
            throw new ServiceException("队伍不存在");
        }
        ObjectMapper mapper = new ObjectMapper();
        try {
            java.util.List<java.util.Map<String, Object>> members = new java.util.ArrayList<>();
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty()) {
                members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
            }
            java.util.List<java.util.Map<String, Object>> filtered = new java.util.ArrayList<>();
            for (java.util.Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    // skip: remove pending entry
                    continue;
                }
                filtered.add(m);
            }
            String newJson = mapper.writeValueAsString(filtered);
            team.setTeamMembers(newJson);
            teamMapper.updateTeamMembers(team);
            return true;
        } catch (Exception e) {
            throw new ServiceException("拒绝失败");
        }
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> listUserInvitations(Long userId)
    {
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null) {
            return result;
        }
        String myNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();

        java.util.List<Team> allTeams = teamMapper.selectAllTeams();
        ObjectMapper mapper = new ObjectMapper();
        for (Team team : allTeams) {
            if (team.getTeamMembers() == null || team.getTeamMembers().isEmpty()) continue;
            try {
                java.util.List<java.util.Map<String, Object>> members = mapper.readValue(team.getTeamMembers(), new com.fasterxml.jackson.core.type.TypeReference<java.util.List<java.util.Map<String, Object>>>() {});
                boolean isApprovedMember = false;
                for (java.util.Map<String, Object> m : members) {
                    String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                    String status = String.valueOf(m.getOrDefault("status", "pending"));
                    if (myNo.equals(mNo) && "approved".equalsIgnoreCase(status)) {
                        isApprovedMember = true;
                        break;
                    }
                }
                for (java.util.Map<String, Object> m : members) {
                    String status = String.valueOf(m.getOrDefault("status", "pending"));
                    String type = String.valueOf(m.getOrDefault("type", "invite"));
                    String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                    if (!"pending".equalsIgnoreCase(status)) continue;
                    // 邀请：我就是被邀请人
                    if ("invite".equalsIgnoreCase(type) && myNo.equals(mNo)) {
                        java.util.Map<String, Object> item = new java.util.HashMap<>();
                        item.put("id", team.getTeamId() + "-" + mNo + "-invite");
                        item.put("teamId", team.getTeamId());
                        item.put("teamName", team.getTeamName());
                        item.put("competitionId", team.getCompetitionId());
                        item.put("type", "invite");
                        item.put("memberName", m.getOrDefault("name", ""));
                        item.put("memberStudentNo", mNo);
                        item.put("status", "pending");
                        Object invNameObj = m.get("inviterName");
                        String invName = invNameObj != null ? String.valueOf(invNameObj) : "";
                        if (invName == null || invName.trim().isEmpty()) {
                            Object inviterIdObj = m.get("inviterId");
                            try {
                                if (inviterIdObj != null) {
                                    Long inviterId = Long.valueOf(String.valueOf(inviterIdObj));
                                    SysUser invUser = sysUserMapper.selectUserById(inviterId);
                                    if (invUser != null) {
                                        String candidate = invUser.getStudentName();
                                        if (candidate == null || candidate.isEmpty()) {
                                            candidate = invUser.getNickName();
                                        }
                                        if ((candidate == null || candidate.isEmpty()) && invUser.getUserName() != null && !invUser.getUserName().isEmpty()) {
                                            candidate = invUser.getUserName();
                                        }
                                        invName = candidate != null ? candidate : "";
                                    }
                                }
                            } catch (Exception ignore) {}
                        }
                        if (invName != null && !invName.isEmpty()) {
                            item.put("inviterName", invName);
                        }
                        Competition comp = competitionMapper.selectCompetitionById(team.getCompetitionId());
                        if (comp != null) {
                            item.put("competitionName", comp.getCompetitionName());
                        }
                        result.add(item);
                    }
                    // 申请：我是队内已批准成员，可审批申请
                    if ("apply".equalsIgnoreCase(type) && isApprovedMember) {
                        java.util.Map<String, Object> item = new java.util.HashMap<>();
                        item.put("id", team.getTeamId() + "-" + mNo + "-apply");
                        item.put("teamId", team.getTeamId());
                        item.put("teamName", team.getTeamName());
                        item.put("competitionId", team.getCompetitionId());
                        item.put("type", "apply");
                        
                        String applicantName = m.get("name") != null ? String.valueOf(m.get("name")) : "";
                        if (applicantName == null || applicantName.trim().isEmpty()) {
                            SysUser appUser = sysUserMapper.selectUserByStudentNo(mNo);
                            if (appUser == null) appUser = sysUserMapper.selectUserByUserName(mNo);
                            if (appUser != null) {
                                applicantName = appUser.getStudentName();
                                if (applicantName == null || applicantName.isEmpty()) applicantName = appUser.getNickName();
                                if (applicantName == null || applicantName.isEmpty()) applicantName = appUser.getUserName();
                            }
                        }
                        
                        item.put("memberName", applicantName != null ? applicantName : "未知成员");
                        item.put("applicantName", applicantName != null ? applicantName : "未知成员");
                        item.put("memberStudentNo", mNo);
                        item.put("status", "pending");
                        Competition comp = competitionMapper.selectCompetitionById(team.getCompetitionId());
                        if (comp != null) {
                            item.put("competitionName", comp.getCompetitionName());
                        }
                        result.add(item);
                    }
                }
            } catch (Exception ignore) {
            }
        }
        return result;
    }
}

