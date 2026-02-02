package org.iflytek.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.Competition;
import org.iflytek.system.domain.CompetitionPermission;
import org.iflytek.system.domain.CompetitionRegister;
import org.iflytek.system.domain.Team;
import org.iflytek.system.mapper.CompetitionMapper;
import org.iflytek.system.mapper.CompetitionPermissionMapper;
import org.iflytek.system.mapper.CompetitionRegisterMapper;
import org.iflytek.system.mapper.SysUserMapper;
import org.iflytek.system.mapper.TeamMapper;
import org.iflytek.system.service.IAdminPermissionService;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.core.domain.entity.SysRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员端权限管理服务实现
 */
@Service
public class AdminPermissionServiceImpl implements IAdminPermissionService
{
    private static final Logger log = LoggerFactory.getLogger(AdminPermissionServiceImpl.class);

    @Autowired
    private CompetitionMapper competitionMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private CompetitionPermissionMapper permissionMapper;

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private CompetitionRegisterMapper registerMapper;

    @Autowired
    private org.iflytek.system.mapper.SysRoleMapper roleMapper;

    @Override
    public List<Map<String, Object>> listAllCompetitions()
    {
        List<Competition> competitions = competitionMapper.selectCompetitionList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Competition comp : competitions)
        {
            Map<String, Object> item = new HashMap<>();
            item.put("competitionId", comp.getCompetitionId());
            item.put("competitionName", comp.getCompetitionName());
            item.put("competitionType", comp.getCompetitionType());
            item.put("registerStartTime", comp.getRegisterStartTime());
            item.put("registerEndTime", comp.getRegisterEndTime());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> listAllTeachers()
    {
        // 查询所有用户
        SysUser queryUser = new SysUser();
        queryUser.setDelFlag("0");
        List<SysUser> users = sysUserMapper.selectUserList(queryUser);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (SysUser user : users)
        {
            // 查询用户的角色（使用selectRolePermissionByUserId确保获取完整角色信息）
            List<SysRole> roles = roleMapper.selectRolePermissionByUserId(user.getUserId());
            boolean isTeacher = roles.stream().anyMatch(r -> "teacher".equals(r.getRoleKey()));
            
            if (isTeacher)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("userId", user.getUserId());
                item.put("userName", user.getUserName());
                item.put("nickName", user.getNickName());
                item.put("phonenumber", user.getPhonenumber());
                item.put("email", user.getEmail());
                result.add(item);
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchGrantPermission(Long competitionId, List<Long> teacherIds)
    {
        if (competitionId == null)
        {
            throw new ServiceException("竞赛ID不能为空");
        }
        if (teacherIds == null || teacherIds.isEmpty())
        {
            throw new ServiceException("教师ID列表不能为空");
        }

        int successCount = 0;
        for (Long teacherId : teacherIds)
        {
            try
            {
                // 检查是否已经是该竞赛的指导老师
                if (isAdvisor(teacherId, competitionId))
                {
                    log.warn("教师ID {} 是竞赛ID {} 的指导老师，不能赋权", teacherId, competitionId);
                    continue;
                }

                // 检查是否已经赋权
                CompetitionPermission existing = permissionMapper.selectByUserAndCompetition(teacherId, competitionId);
                if (existing != null)
                {
                    // 如果已存在但权限不是1，则更新为1
                    if (existing.getPermissionId() != 1)
                    {
                        existing.setPermissionId(1);
                        permissionMapper.updatePermission(existing);
                        successCount++;
                    }
                    // 如果已经是1，跳过
                    continue;
                }

                // 创建新权限记录
                CompetitionPermission permission = new CompetitionPermission();
                permission.setUserId(teacherId);
                permission.setCompetitionId(competitionId);
                permission.setPermissionId(1); // 1表示有评审权限
                
                permissionMapper.insertPermission(permission);
                successCount++;
            }
            catch (Exception e)
            {
                log.error("为教师ID {} 赋权竞赛ID {} 失败", teacherId, competitionId, e);
                // 继续处理下一个，不中断整个批量操作
            }
        }

        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int revokePermission(Long competitionId, Long teacherId)
    {
        if (competitionId == null || teacherId == null)
        {
            throw new ServiceException("竞赛ID和教师ID不能为空");
        }

        return permissionMapper.deletePermission(teacherId, competitionId);
    }

    @Override
    public List<Map<String, Object>> listPermissions(Long competitionId, Long teacherId)
    {
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 查询所有权限记录
        List<CompetitionPermission> permissions = permissionMapper.selectAll();
        
        for (CompetitionPermission permission : permissions)
        {
            // 如果指定了筛选条件，进行过滤
            if (competitionId != null && !permission.getCompetitionId().equals(competitionId))
            {
                continue;
            }
            if (teacherId != null && !permission.getUserId().equals(teacherId))
            {
                continue;
            }

            // 只返回有评审权限的记录（permissionId = 1）
            if (permission.getPermissionId() != 1)
            {
                continue;
            }

            // 查询竞赛信息
            Competition competition = competitionMapper.selectCompetitionById(permission.getCompetitionId());
            if (competition == null)
            {
                continue;
            }

            // 查询教师信息
            SysUser teacher = sysUserMapper.selectUserById(permission.getUserId());
            if (teacher == null)
            {
                continue;
            }

            Map<String, Object> item = new HashMap<>();
            item.put("userId", permission.getUserId());
            item.put("competitionId", permission.getCompetitionId());
            item.put("permissionId", permission.getPermissionId());
            item.put("competitionName", competition.getCompetitionName());
            item.put("competitionType", competition.getCompetitionType());
            item.put("teacherName", teacher.getNickName() != null ? teacher.getNickName() : teacher.getUserName());
            item.put("teacherUserName", teacher.getUserName());
            item.put("teacherPhone", teacher.getPhonenumber());
            item.put("teacherEmail", teacher.getEmail());
            
            result.add(item);
        }

        return result;
    }

    @Override
    public boolean isAdvisor(Long teacherId, Long competitionId)
    {
        // 查询该竞赛的所有报名记录
        List<CompetitionRegister> registers = registerMapper.selectByCompetitionId(competitionId);
        
        // 获取教师信息（用于匹配指导老师姓名）
        SysUser teacher = sysUserMapper.selectUserById(teacherId);
        if (teacher == null)
        {
            return false;
        }
        
        String teacherName = teacher.getNickName() != null ? teacher.getNickName() : teacher.getUserName();
        
        // 遍历所有报名记录，检查队伍信息
        for (CompetitionRegister register : registers)
        {
            Team team = teamMapper.selectTeamById(register.getTeamId());
            if (team == null)
            {
                continue;
            }
            
            // 从teamMembers JSON中查找指导老师
            if (team.getTeamMembers() != null && !team.getTeamMembers().isEmpty())
            {
                try
                {
                    com.alibaba.fastjson2.JSONArray members = com.alibaba.fastjson2.JSON.parseArray(team.getTeamMembers());
                    for (int i = 0; i < members.size(); i++)
                    {
                        com.alibaba.fastjson2.JSONObject member = members.getJSONObject(i);
                        if (member != null)
                        {
                            String teacherNameInJson = member.getString("teacherName");
                            
                            // 如果JSON中的teacherName与教师的nickName一致，则返回true
                            if (teacherName != null && teacherName.equals(teacherNameInJson))
                            {
                                return true;
                            }
                        }
                    }
                }
                catch (Exception e)
                {
                    log.warn("解析队伍成员JSON失败: {}", team.getTeamMembers(), e);
                }
            }
        }
        
        return false;
    }
}
