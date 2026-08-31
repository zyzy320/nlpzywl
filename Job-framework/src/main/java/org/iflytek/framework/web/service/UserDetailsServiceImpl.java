package org.iflytek.framework.web.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.iflytek.common.constant.Constants;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.core.domain.model.LoginUser;
import org.iflytek.common.enums.UserStatus;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.common.utils.MessageUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.system.service.ISysUserService;

/**
 * 用户验证处理
 *
 * @author ruoyi
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService
{
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    private static final String MOBILE_PATTERN = "^1[3-9]\\d{9}$";

    @Autowired
    private ISysUserService userService;
    
    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String loginName) throws UsernameNotFoundException
    {
        boolean mobileLogin = loginName != null && loginName.matches(MOBILE_PATTERN);
        SysUser user = mobileLogin
                ? userService.selectUserByPhone(loginName)
                : userService.selectUserByUserName(loginName);
        // 普通用户只能用手机号登录；非手机号账号只允许保留的超级管理员账号登录。
        if (!mobileLogin && (user == null || !Constants.SUPER_ADMIN.equals(user.getUserName()) || !user.isAdmin()))
        {
            user = null;
        }
        if (StringUtils.isNull(user))
        {
            log.info("登录账号：{} 不存在或不允许使用该登录方式.", loginName);
            throw new ServiceException(MessageUtils.message("user.not.exists"));
        }
        else if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            log.info("登录账号：{} 对应用户已被删除.", loginName);
            throw new ServiceException(MessageUtils.message("user.password.delete"));
        }
        

        passwordService.validate(user);

        return createLoginUser(user);
    }

    public UserDetails createLoginUser(SysUser user)
    {
        return new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
    }
}
