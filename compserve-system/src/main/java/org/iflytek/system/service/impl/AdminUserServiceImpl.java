package org.iflytek.system.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.github.pagehelper.PageHelper;
import org.iflytek.common.core.domain.entity.SysRole;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.core.page.PageDomain;
import org.iflytek.common.core.page.TableSupport;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.PageUtils;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.sql.SqlUtil;
import org.iflytek.system.mapper.SysRoleMapper;
import org.iflytek.system.mapper.SysUserMapper;
import org.iflytek.system.mapper.SysUserRoleMapper;
import org.iflytek.system.service.IAdminUserService;
import org.iflytek.system.service.ISysUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 管理员端用户管理服务实现
 */
@Service
public class AdminUserServiceImpl implements IAdminUserService
{
    private static final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private ISysUserService sysUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> batchCreateTeachers(String accountPrefix, Integer count, String defaultPassword, String nicknamePrefix)
    {
        if (StringUtils.isEmpty(accountPrefix))
        {
            throw new ServiceException("账号前缀不能为空");
        }
        if (count == null || count <= 0)
        {
            throw new ServiceException("创建数量必须大于0");
        }
        if (count > 100)
        {
            throw new ServiceException("一次最多创建100个账号");
        }

        // 获取教师角色ID
        SysRole teacherRole = roleMapper.checkRoleKeyUnique("teacher");
        if (teacherRole == null)
        {
            throw new ServiceException("系统中不存在教师角色，请先创建角色");
        }
        Long teacherRoleId = teacherRole.getRoleId();

        List<Map<String, Object>> successAccounts = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (int i = 1; i <= count; i++)
        {
            try
            {
                // 生成账号（补零，如：001, 002, 010）
                String account = accountPrefix + String.format("%03d", i);

                // 检查账号是否已存在
                SysUser existUser = userMapper.checkUserNameUnique(account);
                if (existUser != null)
                {
                    log.warn("账号已存在，跳过：{}", account);
                    failCount++;
                    continue;
                }

                // 生成昵称
                String nickname = (StringUtils.isNotEmpty(nicknamePrefix) ? nicknamePrefix : "教师")
                    + String.format("%03d", i);

                // 生成密码（如果未指定，使用默认规则：账号+123456）
                String password = StringUtils.isNotEmpty(defaultPassword)
                    ? defaultPassword
                    : account + "123456";
                String encryptedPassword = SecurityUtils.encryptPassword(password);

                // 创建用户
                SysUser user = new SysUser();
                user.setUserName(account);
                user.setNickName(nickname);
                user.setPassword(encryptedPassword);
                user.setStatus("0"); // 正常状态
                user.setCreateBy("admin"); // 创建人
                user.setRoleIds(new Long[] { teacherRoleId }); // 分配教师角色

                // 插入用户
                int rows = sysUserService.insertUser(user);
                if (rows > 0)
                {
                    // 记录成功
                    Map<String, Object> accountInfo = new HashMap<>();
                    accountInfo.put("userId", user.getUserId());
                    accountInfo.put("account", account);
                    accountInfo.put("password", password); // 返回明文密码供导出
                    accountInfo.put("nickname", nickname);
                    successAccounts.add(accountInfo);
                    successCount++;
                }
                else
                {
                    failCount++;
                }
            }
            catch (Exception e)
            {
                log.error("创建教师账号失败：{}", e.getMessage(), e);
                failCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("accounts", successAccounts);
        return result;
    }

    @Override
    public List<SysUser> listTeachers(SysUser user)
    {
        // 临时清除分页状态，避免影响checkRoleKeyUnique查询
        PageHelper.clearPage();
        
        // 查询角色为"teacher"的用户
        SysRole teacherRole = roleMapper.checkRoleKeyUnique("teacher");
        
        if (teacherRole == null)
        {
            return new ArrayList<>();
        }

        // 重新启动分页
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);

        // 使用selectUserList，然后在Service层过滤
        List<SysUser> allUsers = userMapper.selectUserList(user);
        
        // 过滤出教师角色的用户
        List<SysUser> teachers = new ArrayList<>();
        for (SysUser u : allUsers)
        {
            // 查询用户的角色
            List<SysRole> roles = roleMapper.selectRolePermissionByUserId(u.getUserId());
            boolean isTeacher = roles.stream().anyMatch(r -> "teacher".equals(r.getRoleKey()));
            if (isTeacher)
            {
                teachers.add(u);
            }
        }
        
        return teachers;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertTeacher(SysUser user)
    {
        // 获取教师角色ID
        SysRole teacherRole = roleMapper.checkRoleKeyUnique("teacher");
        if (teacherRole == null)
        {
            throw new ServiceException("系统中不存在教师角色，请先创建角色");
        }
        user.setRoleIds(new Long[] { teacherRole.getRoleId() });
        return sysUserService.insertUser(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateTeacher(SysUser user)
    {
        // 确保角色仍然是教师角色
        SysRole teacherRole = roleMapper.checkRoleKeyUnique("teacher");
        if (teacherRole != null)
        {
            // 如果用户没有指定角色，保持教师角色
            if (user.getRoleIds() == null || user.getRoleIds().length == 0)
            {
                user.setRoleIds(new Long[] { teacherRole.getRoleId() });
            }
        }
        return sysUserService.updateUser(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteTeachers(Long[] userIds)
    {
        return sysUserService.deleteUserByIds(userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int resetTeacherPassword(Long userId, String newPassword)
    {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(SecurityUtils.encryptPassword(newPassword));
        return userMapper.updateUser(user);
    }

    @Override
    public List<SysUser> listStudents(SysUser user)
    {
        // 临时清除分页状态，避免影响checkRoleKeyUnique查询
        PageHelper.clearPage();
        
        // 查询角色为"student"的用户
        SysRole studentRole = roleMapper.checkRoleKeyUnique("student");
        if (studentRole == null)
        {
            return new ArrayList<>();
        }

        // 重新启动分页
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);

        // 使用selectUserList，然后过滤出学生角色的用户
        List<SysUser> allUsers = userMapper.selectUserList(user);
        
        // 过滤出学生角色的用户
        List<SysUser> students = new ArrayList<>();
        for (SysUser u : allUsers)
        {
            // 查询用户的角色
            List<SysRole> roles = roleMapper.selectRolePermissionByUserId(u.getUserId());
            boolean isStudent = roles.stream().anyMatch(r -> "student".equals(r.getRoleKey()));
            if (isStudent)
            {
                students.add(u);
            }
        }
        
        return students;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStudent(SysUser user)
    {
        // 确保角色仍然是学生角色
        SysRole studentRole = roleMapper.checkRoleKeyUnique("student");
        if (studentRole != null)
        {
            if (user.getRoleIds() == null || user.getRoleIds().length == 0)
            {
                user.setRoleIds(new Long[] { studentRole.getRoleId() });
            }
        }
        return sysUserService.updateUser(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int resetStudentPassword(Long userId, String newPassword)
    {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(SecurityUtils.encryptPassword(newPassword));
        return userMapper.updateUser(user);
    }

    @Override
    public Map<String, String> getStudentAvatars(List<String> studentNos)
    {
        Map<String, String> map = new HashMap<>();
        if (studentNos == null || studentNos.isEmpty())
        {
            return map;
        }
        // 规范化学号，去空格、去空
        List<String> normalized = new java.util.ArrayList<>();
        for (String no : studentNos)
        {
            if (StringUtils.isNotEmpty(no))
            {
                String t = no.trim();
                if (StringUtils.isNotEmpty(t) && !normalized.contains(t))
                {
                    normalized.add(t);
                }
            }
        }
        if (normalized.isEmpty())
        {
            return map;
        }
        List<SysUser> users = userMapper.selectUsersByStudentNos(normalized);
        if (users == null)
        {
            return map;
        }
        for (SysUser u : users)
        {
            if (u != null && StringUtils.isNotEmpty(u.getStudentNo()))
            {
                map.put(u.getStudentNo(), StringUtils.nvl(u.getAvatar(), ""));
            }
        }
        // 对于未命中的学号，尝试用姓名兜底（常见原因：队伍里学号书写错误，但姓名正确）
        List<String> missingNos = new java.util.ArrayList<>();
        for (String no : normalized)
        {
            if (!map.containsKey(no))
            {
                missingNos.add(no);
            }
        }
        if (!missingNos.isEmpty())
        {
            // 这里无法直接拿到姓名；由调用方传入 studentNames 更合适，此处保持简单：不做二次查找
        }
        return map;
    }

    @Override
    public Map<Long, String> getUserAvatarsByIds(List<Long> userIds)
    {
        Map<Long, String> map = new HashMap<>();
        if (userIds == null || userIds.isEmpty())
        {
            return map;
        }
        List<Long> normalized = new java.util.ArrayList<>();
        for (Long id : userIds)
        {
            if (id != null && id > 0 && !normalized.contains(id))
            {
                normalized.add(id);
            }
        }
        if (normalized.isEmpty())
        {
            return map;
        }
        List<SysUser> users = userMapper.selectUsersByIds(normalized);
        if (users == null)
        {
            return map;
        }
        for (SysUser u : users)
        {
            if (u != null && u.getUserId() != null)
            {
                map.put(u.getUserId(), StringUtils.nvl(u.getAvatar(), ""));
            }
        }
        return map;
    }

    @Override
    public Map<String, String> getStudentAvatarsByNames(List<String> names)
    {
        Map<String, String> map = new HashMap<>();
        if (names == null || names.isEmpty())
        {
            return map;
        }
        List<String> normalized = new java.util.ArrayList<>();
        for (String n : names)
        {
            if (StringUtils.isNotEmpty(n))
            {
                String t = n.trim();
                if (StringUtils.isNotEmpty(t) && !normalized.contains(t))
                {
                    normalized.add(t);
                }
            }
        }
        if (normalized.isEmpty())
        {
            return map;
        }
        List<SysUser> users = userMapper.selectUsersByStudentNames(normalized);
        if (users == null)
        {
            return map;
        }
        for (SysUser u : users)
        {
            if (u != null && StringUtils.isNotEmpty(u.getStudentName()))
            {
                map.put(u.getStudentName().trim(), StringUtils.nvl(u.getAvatar(), ""));
            }
        }
        return map;
    }
}
