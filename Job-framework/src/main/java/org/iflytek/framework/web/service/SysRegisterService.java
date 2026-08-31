package org.iflytek.framework.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.iflytek.common.constant.CacheConstants;
import org.iflytek.common.constant.Constants;
import org.iflytek.common.constant.UserConstants;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.core.domain.model.RegisterBody;
import org.iflytek.common.core.redis.RedisCache;
import org.iflytek.common.exception.user.CaptchaException;
import org.iflytek.common.exception.user.CaptchaExpireException;
import org.iflytek.common.utils.DateUtils;
import org.iflytek.common.utils.MessageUtils;
import org.iflytek.common.utils.SecurityUtils;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.framework.manager.AsyncManager;
import org.iflytek.framework.manager.factory.AsyncFactory;
import org.iflytek.system.service.ISysConfigService;
import org.iflytek.system.service.ISysUserService;

/**
 * 注册校验方法
 * 
 * @author ruoyi
 */
@Component
public class SysRegisterService
{
    private static final String MOBILE_PATTERN = "^1[3-9]\\d{9}$";

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private RedisCache redisCache;

    /**
     * 注册
     */
    public String register(RegisterBody registerBody)
    {
        String msg = "", phone = registerBody.getPhone(), password = registerBody.getPassword();
        SysUser sysUser = new SysUser();
        // 登录账号统一使用手机号，同时保留手机号字段供用户资料和业务查询使用
        sysUser.setUserName(phone);
        sysUser.setPhonenumber(phone);
        String defaultName = "用户" + String.format("%08d", java.util.concurrent.ThreadLocalRandom.current().nextInt(0, 100_000_000));
        sysUser.setStudentName(defaultName);
        sysUser.setRegisterType(registerBody.getType());

        // 验证码开关
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(phone, registerBody.getCode(), registerBody.getUuid());
        }

        if (StringUtils.isEmpty(phone))
        {
            msg = "手机号不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (!phone.matches(MOBILE_PATTERN))
        {
            msg = "手机号格式错误";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkPhoneUnique(sysUser) || !userService.checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + phone + "'失败，手机号已注册";
        }
        else
        {
            sysUser.setNickName(phone);
            sysUser.setStatus(UserConstants.NORMAL);
            sysUser.setPwdUpdateDate(DateUtils.getNowDate());
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            boolean regFlag = userService.registerUser(sysUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(phone, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 校验验证码
     * 
     * @param phone 手机号
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String phone, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }
}
