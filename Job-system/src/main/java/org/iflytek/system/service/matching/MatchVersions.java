package org.iflytek.system.service.matching;

import java.util.List;

/**
 * 匹配口径版本。两端历史上使用不同后缀（{@code -v2} / {@code -intent}），
 * 本身就是"同一岗位两处不同分"的自证；统一后共用一个标签。
 */
public final class MatchVersions
{
    /** 共享装配器口径：岗位字段语义与简历技能声明在两端完全同源。 */
    public static final String ASSEMBLED = MatchResult.ALGORITHM_VERSION + "-v3";
    public static final String CANDIDATE_V2 = MatchResult.ALGORITHM_VERSION + "-v2";
    public static final String ENTERPRISE_INTENT = MatchResult.ALGORITHM_VERSION + "-intent";
    public static final String LEGACY_CLUSTER = "cluster-v1";
    public static final String PROFILE_BETA = "profile-beta-v1";

    /** 存量记录仍可读：老行按当时保存的分维显示，不重算。 */
    public static final List<String> SUPPORTED = List.of(ASSEMBLED, CANDIDATE_V2, LEGACY_CLUSTER);

    private MatchVersions()
    {
    }

    public static boolean supported(String version)
    {
        return version != null && SUPPORTED.contains(version);
    }
}
