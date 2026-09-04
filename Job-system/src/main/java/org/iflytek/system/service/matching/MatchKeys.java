package org.iflytek.system.service.matching;

import java.util.Locale;

/**
 * 岗位标题规范化键的唯一归属。两端（求职者端 / 企业端）必须以同一规则比较标题，
 * 否则同名岗位会被判定为两个不同主体并各自算分。
 */
public final class MatchKeys
{
    private static final String TITLE_NOISE = "[\\s./\\-,、，()（）\\[\\]【】\"'·:：_]";
    private static final String SENIORITY_WORDS = "初级|中级|高级|资深|专家|技术";

    private MatchKeys()
    {
    }

    /** 小写并去除空白与标点，用于同一岗位在不同表之间的精确比较。 */
    public static String title(String raw)
    {
        if (raw == null) return "";
        return raw.toLowerCase(Locale.ROOT).replaceAll(TITLE_NOISE, "").trim();
    }

    /** 在 {@link #title} 基础上再去除职级修饰，用于容忍"高级 Java 工程师"与"Java 工程师"级别的差异。 */
    public static String titleCore(String raw)
    {
        return title(raw).replaceAll(SENIORITY_WORDS, "");
    }

    /** 引擎维度内的文本归一：只压空白与常见连接符，不参与职级折叠。 */
    public static String text(String raw)
    {
        return raw == null ? "" : raw.toLowerCase(Locale.ROOT).replaceAll("[\\s._-]+", "");
    }
}
