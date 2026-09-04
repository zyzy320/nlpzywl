package org.iflytek.system.service.matching;

import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.JobPosition;

/**
 * 中立岗位视图：企业发布岗位（ent_job）与平台聚合岗位画像（emerging_job_cluster）
 * 在与简历比对之前先收敛成同一组字段语义，字段值保持数据库原始文本，解析交由
 * {@link MatchJobAssembler} 统一完成。
 *
 * <p>约定：{@code preferredSkills} 只来自岗位自己的"优先技能"字段，绝不从
 * {@code jobRequirements} 借用，否则两端会因为 requirements 的解析差异再次分叉。</p>
 */
public record MatchJobSource(String jobTitle,
                             String requiredSkills,
                             String preferredSkills,
                             String jobRequirements,
                             String jobDescription,
                             String sourceType,
                             Long sourceId)
{
    public static final String ENTERPRISE_SOURCE = "enterprise_published";
    public static final String CLUSTER_SOURCE = "emerging_cluster";
    private static final String UNTITLED = "未命名岗位";

    public static MatchJobSource ofEntJob(EntJob job)
    {
        return new MatchJobSource(
            title(job.getName()),
            safe(job.getRequiredSkills()),
            safe(job.getPreferredSkills()),
            safe(job.getRequirements()),
            join(safe(job.getIntro()), safe(job.getResponsibilities())),
            ENTERPRISE_SOURCE,
            job.getId());
    }

    public static MatchJobSource ofJobPosition(JobPosition job)
    {
        boolean enterprise = ENTERPRISE_SOURCE.equals(job.getSourceType());
        return new MatchJobSource(
            title(job.getTitle()),
            safe(job.getTags()),
            safe(job.getPreferredSkills()),
            safe(job.getRequirements()),
            join(safe(job.getIntroduction()), safe(job.getJd())),
            enterprise ? ENTERPRISE_SOURCE : CLUSTER_SOURCE,
            enterprise && job.getSourceId() != null ? job.getSourceId() : job.getId());
    }

    public boolean isEnterprisePublished()
    {
        return ENTERPRISE_SOURCE.equals(sourceType);
    }

    private static String title(String value)
    {
        String cleaned = safe(value).trim();
        return cleaned.isEmpty() ? UNTITLED : cleaned;
    }

    private static String join(String first, String second)
    {
        return String.join(" ", first, second);
    }

    private static String safe(String value)
    {
        return value == null ? "" : value;
    }
}
