package org.iflytek.system.domain.vo.profilebeta;

import java.util.Locale;

/**
 * 测试版个人画像的数据范围。
 */
public enum ProfileScope
{
    SINGLE,
    ALL;

    public static ProfileScope from(String value)
    {
        if (value == null || value.isBlank()) return SINGLE;
        try
        {
            return ProfileScope.valueOf(value.trim().toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException exception)
        {
            throw new IllegalArgumentException("画像范围仅支持 SINGLE 或 ALL");
        }
    }
}
