package org.iflytek.system.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionParticipation;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.utils.file.FileUtils;
import org.iflytek.system.domain.CompetitionWork;
import org.iflytek.system.mapper.CompetitionWorkMapper;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionParticipationMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.SysUserMapper;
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
    private CompetitionRegisterMapper competitionRegisterMapper;

    @Autowired
    private CompetitionParticipationMapper competitionParticipationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private org.iflytek.common.utils.file.QiniuUtils qiniuUtils;

    @Override
    public List<Competition> selectAllCompetitions()
    {
        return competitionMapper.selectCompetitionList();
    }

    @Override
    public List<Competition> selectCompetitionsByPage(Integer pageNum, Integer pageSize)
    {
        int offset = (pageNum - 1) * pageSize;
        return competitionMapper.selectCompetitionListByPage(offset, pageSize);
    }

    @Override
    public List<Competition> selectCompetitionsByPageAndFilters(Integer pageNum, Integer pageSize, Map<String, String> filters)
    {
        int offset = (pageNum - 1) * pageSize;
        return competitionMapper.selectCompetitionListByPageAndFilters(offset, pageSize, filters);
    }

    @Override
    public List<Map<String, Object>> getCompetitionTeams(Long competitionId)
    {
        List<CompetitionRegister> registers = competitionRegisterMapper.selectByCompetitionId(competitionId);
        Map<Long, Map<String, Object>> uniqueTeams = new HashMap<>();
        for (CompetitionRegister r : registers) {
             if (r.getTeamId() != null && !uniqueTeams.containsKey(r.getTeamId())) {
                 Map<String, Object> map = new HashMap<>();
                 map.put("teamId", r.getTeamId());
                 map.put("teamName", r.getTeamName());
                 map.put("teamMembers", r.getTeamMembers());
                 map.put("competitionId", r.getCompetitionId());
                 map.put("createTime", r.getRegisterTime());
                 uniqueTeams.put(r.getTeamId(), map);
             }
        }
        return new ArrayList<>(uniqueTeams.values());
    }

    @Override
    public Competition getCompetitionById(Long competitionId)
    {
        return competitionMapper.selectCompetitionById(competitionId);
    }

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

        String finalTeamName;
        String finalTeamMembers = teamMembers;

        if (teamId != null)
        {
            // 加入已有队伍
            List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
            if (teamRegs == null || teamRegs.isEmpty())
            {
                throw new ServiceException("队伍不存在");
            }
            CompetitionRegister teamInfo = teamRegs.get(0);
            if (!teamInfo.getCompetitionId().equals(competitionId))
            {
                throw new ServiceException("该队伍不属于该竞赛");
            }
            finalTeamName = teamInfo.getTeamName();

            // 更新队伍成员信息
            if (!StringUtils.isEmpty(teamMembers))
            {
                finalTeamMembers = teamMembers;
                competitionRegisterMapper.updateTeamMembersByTeamId(teamId, teamMembers);
            }
            else
            {
                finalTeamMembers = teamInfo.getTeamMembers();
            }
        }
        else
        {
            // 创建新队伍
            if (StringUtils.isEmpty(teamName))
            {
                throw new ServiceException("队伍名称不能为空");
            }
            // 规范化成员
            String normalizedMembers = teamMembers;
            try
            {
                ObjectMapper mapper = new ObjectMapper();
                List<Map<String, Object>> members = new ArrayList<>();
                if (!StringUtils.isEmpty(teamMembers)) {
                    members = mapper.readValue(teamMembers, new TypeReference<List<Map<String, Object>>>() {});
                }
                SysUser creator = sysUserMapper.selectUserById(userId);
                String myNo = null;
                if (creator != null) {
                    myNo = creator.getStudentNo() != null ? creator.getStudentNo() : creator.getUserName();
                }
                boolean hasCreator = false;
                List<Map<String, Object>> out = new ArrayList<>();
                for (Map<String, Object> m : members) {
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
                    Map<String, Object> me = new HashMap<>();
                    me.put("studentNo", myNo);
                    me.put("status", "approved");
                    me.put("role", "leader");
                    out.add(me);
                }
                normalizedMembers = mapper.writeValueAsString(out);
            }
            catch (Exception ignore)
            {
            }
            finalTeamName = teamName;
            finalTeamMembers = normalizedMembers;
        }

        CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(competitionId, userId);
        if (register == null)
        {
            register = new CompetitionRegister();
            register.setCompetitionId(competitionId);
            register.setTeamName(finalTeamName);
            register.setUserId(userId);
            register.setRegisterTime(now);
            register.setTeamMembers(finalTeamMembers);

            if (teamId != null) {
                register.setTeamId(teamId);
                try {
                    competitionRegisterMapper.insertCompetitionRegister(register);
                } catch (Exception e) {
                    throw new ServiceException("您已报名该竞赛，请勿重复报名");
                }
            } else {
                // 新建队伍，先插入获取ID
                try {
                    competitionRegisterMapper.insertCompetitionRegister(register);
                } catch (Exception e) {
                    throw new ServiceException("您已报名该竞赛，请勿重复报名");
                }
                // 使用 registerId 作为 teamId
                Long newTeamId = register.getRegisterId();
                register.setTeamId(newTeamId);
                competitionRegisterMapper.updateCompetitionRegister(register);
                teamId = newTeamId;
            }

            CompetitionParticipation participation = new CompetitionParticipation();
            participation.setParticipationId(register.getRegisterId());
            participation.setParticipationStatus("未提交");
            competitionParticipationMapper.insertCompetitionParticipation(participation);
        }
        else
        {
            // 更新现有报名
            if (teamId == null) {
                 // 如果是创建队伍逻辑但用户已存在，理论上不应发生，除非用户先取消再创建
                 // 这里假设用户想把现有报名转为新队伍
                 // 但 teamId 为 null 时，我们无法生成新 teamId 除非插入新记录。
                 // 实际上前端通常会先退队。
                 // 这里简单处理：如果 teamId 为空，生成一个新的基于当前 registerId 的 teamId?
                 // 不，registerId 已经存在。
                 // 我们可以用 register.getRegisterId() 作为 teamId。
                 teamId = register.getRegisterId();
            }
            register.setTeamId(teamId);
            register.setTeamName(finalTeamName);
            register.setTeamMembers(finalTeamMembers);
            competitionRegisterMapper.updateCompetitionRegister(register);

            CompetitionParticipation participation = competitionParticipationMapper.selectById(register.getRegisterId());
            if (participation == null)
            {
                participation = new CompetitionParticipation();
                participation.setParticipationId(register.getRegisterId());
                participation.setParticipationStatus("未提交");
                competitionParticipationMapper.insertCompetitionParticipation(participation);
            }
        }

        syncTeamMembersRegistration(competitionId, teamId, finalTeamName, finalTeamMembers, now);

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
                // 已存在，确保 teamMembers 更新
                CompetitionRegister existing = competitionRegisterMapper.selectByCompetitionAndUser(competitionId, user.getUserId());
                if (existing.getTeamId() != null && existing.getTeamId().equals(teamId)) {
                    existing.setTeamMembers(teamMembers);
                    competitionRegisterMapper.updateCompetitionRegister(existing);
                }
                continue;
            }
            CompetitionRegister r = new CompetitionRegister();
            r.setCompetitionId(competitionId);
            r.setTeamId(teamId);
            r.setTeamName(teamName);
            r.setUserId(user.getUserId());
            r.setRegisterTime(now);
            r.setTeamMembers(teamMembers);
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
        Map<String, Object> result = new HashMap<>();
        CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(competitionId, userId);
        if (register == null)
        {
            result.put("registered", false);
            return result;
        }

        result.put("registered", true);
        result.put("registerId", register.getRegisterId());
        result.put("teamId", register.getTeamId());
        result.put("teamName", register.getTeamName());
        result.put("registerTime", register.getRegisterTime());
        
        String membersJson = register.getTeamMembers();
        if (membersJson != null)
        {
            try
            {
                ObjectMapper mapper = new ObjectMapper();
                List<Map<String, Object>> members = mapper.readValue(membersJson, new TypeReference<List<Map<String, Object>>>() {});
                if (members != null)
                {
                    List<Map<String, Object>> approved = new ArrayList<>();
                    boolean isLeader = false;
                    SysUser user = sysUserMapper.selectUserById(userId);
                    String myNo = null;
                    if (user != null)
                    {
                        myNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();
                    }
                    for (Map<String, Object> m : members)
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
                        for (Map<String, Object> m : members)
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
                result.put("teamMembers", membersJson);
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
            participation = new CompetitionParticipation();
            participation.setParticipationId(registerId);
            participation.setParticipationStatus("未提交");
            competitionParticipationMapper.insertCompetitionParticipation(participation);
        }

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

        competitionWorkMapper.deleteCompetitionWorkByParticipationId(registerId);

        Map<String, String> namesMap = new HashMap<>();
        if (fileNames != null && !fileNames.isEmpty()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                namesMap = mapper.readValue(fileNames, new TypeReference<Map<String, String>>(){});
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
                    work.setFileType("pdf"); 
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
        Map<String, Object> result = new HashMap<>();
        if (participation != null)
        {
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
                         docPath = work.getFilePath();
                         docName = work.getFileName();
                     }
                 }
                 
                 if (docPath != null) {
                     pdfPath = docPath;
                 }
                 if (zipPath != null) {
                     if (pdfPath != null) pdfPath += "|" + zipPath;
                     else pdfPath = "|" + zipPath;
                 }
            } else {
                pptPath = participation.getPptPath();
                pdfPath = participation.getPdfPath();
            }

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
            String finalDocName = docName == null ? "" : docName;
            String finalOtherName = otherName == null ? "" : otherName;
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
            limit = 10;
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
        List<Map<String, Object>> filtered = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        for (Map<String, Object> item : raw)
        {
            Object teamMembersObj = item.get("teamMembers");
            String teamMembers = teamMembersObj != null ? String.valueOf(teamMembersObj) : null;

            if (teamMembers == null || teamMembers.isEmpty())
            {
                filtered.add(item);
                continue;
            }
            boolean include = true;
            try
            {
                List<Map<String, Object>> members = mapper.readValue(teamMembers, new TypeReference<List<Map<String, Object>>>() {});
                if (myNo != null)
                {
                    include = false;
                    for (Map<String, Object> m : members)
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

        if (register.getTeamId() != null && !StringUtils.isEmpty(register.getTeamMembers()))
        {
            String studentNo = null;
            SysUser user = sysUserMapper.selectUserById(userId);
            if (user != null)
            {
                studentNo = StringUtils.isEmpty(user.getStudentNo()) ? user.getUserName() : user.getStudentNo();
            }
            try
            {
                ObjectMapper mapper = new ObjectMapper();
                List<Map<String, Object>> members = mapper.readValue(register.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
                if (members != null && !members.isEmpty())
                {
                    List<Map<String, Object>> filtered = new ArrayList<>();
                    for (Map<String, Object> m : members)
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
                    // Update all members with this new JSON
                    competitionRegisterMapper.updateTeamMembersByTeamId(register.getTeamId(), newJson);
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
    @Transactional(rollbackFor = Exception.class)
    public boolean removeMember(Long teamId, String studentNo, Long operatorUserId)
    {
        if (teamId == null || StringUtils.isEmpty(studentNo))
        {
            throw new ServiceException("参数不完整");
        }
        // Get team info from any register
        List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
        if (teamRegs == null || teamRegs.isEmpty()) {
            throw new ServiceException("队伍不存在");
        }
        CompetitionRegister teamInfo = teamRegs.get(0);
        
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
            List<Map<String, Object>> members = new ArrayList<>();
            if (!StringUtils.isEmpty(teamInfo.getTeamMembers()))
            {
                members = mapper.readValue(teamInfo.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
            }
            for (Map<String, Object> m : members)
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
                for (Map<String, Object> m : members)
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
            List<Map<String, Object>> filtered = new ArrayList<>();
            boolean removedApprovedMember = false;
            for (Map<String, Object> m : members)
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
            competitionRegisterMapper.updateTeamMembersByTeamId(teamId, newJson);

            if (removedApprovedMember)
            {
                SysUser removedUser = sysUserMapper.selectUserByStudentNo(studentNo);
                if (removedUser == null)
                {
                    removedUser = sysUserMapper.selectUserByUserName(studentNo);
                }
                if (removedUser != null && removedUser.getUserId() != null)
                {
                    CompetitionRegister register = competitionRegisterMapper.selectByCompetitionAndUser(teamInfo.getCompetitionId(), removedUser.getUserId());
                    if (register != null && register.getTeamId() != null && register.getTeamId().equals(teamId))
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
        List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
        if (teamRegs == null || teamRegs.isEmpty()) {
            throw new ServiceException("队伍不存在");
        }
        CompetitionRegister teamInfo = teamRegs.get(0);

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
            List<Map<String, Object>> members = new ArrayList<>();
            if (teamInfo.getTeamMembers() != null && !teamInfo.getTeamMembers().isEmpty()) {
                members = mapper.readValue(teamInfo.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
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
            for (Map<String, Object> m : members) {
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
                Map<String, Object> entry = new HashMap<>();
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
            competitionRegisterMapper.updateTeamMembersByTeamId(teamId, newJson);
            return true;
        } catch (Exception e) {
            throw new ServiceException("添加邀请失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyJoinTeam(Long teamId, Long applicantUserId, String name, String major, String teacherName)
    {
        List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
        if (teamRegs == null || teamRegs.isEmpty()) {
            throw new ServiceException("队伍不存在");
        }
        CompetitionRegister teamInfo = teamRegs.get(0);

        SysUser user = sysUserMapper.selectUserById(applicantUserId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        String studentNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();
        ObjectMapper mapper = new ObjectMapper();
        try {
            List<Map<String, Object>> members = new ArrayList<>();
            if (teamInfo.getTeamMembers() != null && !teamInfo.getTeamMembers().isEmpty()) {
                members = mapper.readValue(teamInfo.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
            }
            boolean exists = false;
            for (Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    exists = true;
                    m.put("status", "pending");
                    m.put("type", "apply");
                }
            }
            if (!exists) {
                Map<String, Object> entry = new HashMap<>();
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
            competitionRegisterMapper.updateTeamMembersByTeamId(teamId, newJson);
            return true;
        } catch (Exception e) {
            throw new ServiceException("提交申请失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveMember(Long teamId, String studentNo, Long approverUserId)
    {
        List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
        if (teamRegs == null || teamRegs.isEmpty()) {
            throw new ServiceException("队伍不存在");
        }
        CompetitionRegister teamInfo = teamRegs.get(0);

        ObjectMapper mapper = new ObjectMapper();
        try {
            List<Map<String, Object>> members = new ArrayList<>();
            if (teamInfo.getTeamMembers() != null && !teamInfo.getTeamMembers().isEmpty()) {
                members = mapper.readValue(teamInfo.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
            }
            boolean updated = false;
            for (Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    m.put("status", "approved");
                    // ... (keep name filling logic if needed, simplified here)
                    Object nameObj = m.get("name");
                    String nm = nameObj == null ? null : String.valueOf(nameObj);
                    if (nm == null || nm.isEmpty()) {
                        SysUser u = sysUserMapper.selectUserByStudentNo(studentNo);
                        if (u == null) u = sysUserMapper.selectUserByUserName(studentNo);
                        if (u != null) {
                            String nn = u.getStudentName();
                            if (nn == null) nn = u.getNickName();
                            if (nn == null) nn = u.getUserName();
                            if (nn != null) m.put("name", nn);
                            
                            if (m.get("major") == null && u.getMajorName() != null) {
                                m.put("major", u.getMajorName());
                            }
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
            competitionRegisterMapper.updateTeamMembersByTeamId(teamId, newJson);

            // Sync
            syncTeamMembersRegistration(teamInfo.getCompetitionId(), teamInfo.getTeamId(), teamInfo.getTeamName(), newJson, new Date());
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
        List<CompetitionRegister> teamRegs = competitionRegisterMapper.selectByTeamId(teamId);
        if (teamRegs == null || teamRegs.isEmpty()) {
            throw new ServiceException("队伍不存在");
        }
        CompetitionRegister teamInfo = teamRegs.get(0);

        ObjectMapper mapper = new ObjectMapper();
        try {
            List<Map<String, Object>> members = new ArrayList<>();
            if (teamInfo.getTeamMembers() != null && !teamInfo.getTeamMembers().isEmpty()) {
                members = mapper.readValue(teamInfo.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
            }
            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> m : members) {
                String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                if (studentNo.equals(mNo)) {
                    continue;
                }
                filtered.add(m);
            }
            String newJson = mapper.writeValueAsString(filtered);
            competitionRegisterMapper.updateTeamMembersByTeamId(teamId, newJson);
            return true;
        } catch (Exception e) {
            throw new ServiceException("拒绝失败");
        }
    }

    @Override
    public List<Map<String, Object>> listUserInvitations(Long userId)
    {
        List<Map<String, Object>> result = new ArrayList<>();
        SysUser user = sysUserMapper.selectUserById(userId);
        if (user == null) {
            return result;
        }
        String myNo = user.getStudentNo() != null ? user.getStudentNo() : user.getUserName();

        List<CompetitionRegister> allTeams = competitionRegisterMapper.selectAllTeams();
        ObjectMapper mapper = new ObjectMapper();
        for (CompetitionRegister team : allTeams) {
            if (team.getTeamMembers() == null || team.getTeamMembers().isEmpty()) continue;
            try {
                List<Map<String, Object>> members = mapper.readValue(team.getTeamMembers(), new TypeReference<List<Map<String, Object>>>() {});
                boolean isApprovedMember = false;
                for (Map<String, Object> m : members) {
                    String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                    String status = String.valueOf(m.getOrDefault("status", "pending"));
                    if (myNo.equals(mNo) && "approved".equalsIgnoreCase(status)) {
                        isApprovedMember = true;
                        break;
                    }
                }
                for (Map<String, Object> m : members) {
                    String status = String.valueOf(m.getOrDefault("status", "pending"));
                    String type = String.valueOf(m.getOrDefault("type", "invite"));
                    String mNo = String.valueOf(m.getOrDefault("studentNo", ""));
                    if (!"pending".equalsIgnoreCase(status)) continue;
                    
                    if ("invite".equalsIgnoreCase(type) && myNo.equals(mNo)) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("id", team.getTeamId() + "-" + mNo + "-invite");
                        item.put("teamId", team.getTeamId());
                        item.put("teamName", team.getTeamName());
                        item.put("competitionId", team.getCompetitionId());
                        item.put("type", "invite");
                        item.put("memberName", m.getOrDefault("name", ""));
                        item.put("memberStudentNo", mNo);
                        item.put("status", "pending");
                        // ... inviter name logic ...
                        Object invNameObj = m.get("inviterName");
                        String invName = invNameObj != null ? String.valueOf(invNameObj) : "";
                        if (invName == null || invName.trim().isEmpty()) {
                            Object inviterIdObj = m.get("inviterId");
                            try {
                                if (inviterIdObj != null) {
                                    Long inviterId = Long.valueOf(String.valueOf(inviterIdObj));
                                    SysUser invUser = sysUserMapper.selectUserById(inviterId);
                                    if (invUser != null) {
                                         // ...
                                        String candidate = invUser.getStudentName();
                                        if (candidate == null) candidate = invUser.getNickName();
                                        if (candidate == null) candidate = invUser.getUserName();
                                        invName = candidate;
                                    }
                                }
                            } catch (Exception ignore) {}
                        }
                        if (invName != null) item.put("inviterName", invName);

                        Competition comp = competitionMapper.selectCompetitionById(team.getCompetitionId());
                        if (comp != null) {
                            item.put("competitionName", comp.getCompetitionName());
                        }
                        result.add(item);
                    }
                    
                    if ("apply".equalsIgnoreCase(type) && isApprovedMember) {
                        Map<String, Object> item = new HashMap<>();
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
                                if (applicantName == null) applicantName = appUser.getNickName();
                                if (applicantName == null) applicantName = appUser.getUserName();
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
    // 实现recordLearning方法
    @Override
    public void recordLearning(Long competitionId) {
        // 这里需要根据您的实际代码结构来实现
        // 示例代码：
        Competition competition = competitionMapper.selectCompetitionById(competitionId);
        if (competition != null) {
            competition.setLearningCount((competition.getLearningCount() == null ? 0 : competition.getLearningCount()) + 1);
            competitionMapper.updateCompetition(competition);
        }
    }

}