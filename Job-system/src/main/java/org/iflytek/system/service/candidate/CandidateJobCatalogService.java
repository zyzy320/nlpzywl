package org.iflytek.system.service.candidate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EntJobMapper;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.iflytek.system.service.matching.MatchJobSource;
import org.iflytek.system.service.matching.MatchKeys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 求职者端岗位目录：同一个岗位标题只允许有一个可匹配主体。
 *
 * <p>企业已发布岗位优先，平台聚合画像在同名时不再作为第二条候选出现。历史上两者会被
 * 不加区分地拼进同一个列表，{@code required_skills} 集合不同导致技能覆盖率与项目经验
 * 维度的分母整体位移，两端显示的分差由此而来。消歧放在列表层，匹配算法本身不需要分支。</p>
 */
@Service
public class CandidateJobCatalogService
{
    @Autowired private EnterpriseJobService enterpriseJobService;
    @Autowired private EmergingJobClusterMapper clusterMapper;
    @Autowired private EntJobMapper entJobMapper;

    /** 岗位选择与匹配入口：企业发布岗位 + 未被企业发布覆盖的岗位画像。 */
    public List<JobPosition> listForCandidate()
    {
        List<JobPosition> published = enterpriseJobService.listPublishedCandidateJobs();
        Set<String> publishedTitleKeys = new HashSet<>();
        for (JobPosition job : published)
        {
            publishedTitleKeys.add(MatchKeys.titleCore(job.getTitle()));
        }
        List<JobPosition> jobs = new ArrayList<>(published);
        jobs.addAll(unpublishedClusters(publishedTitleKeys));
        return jobs;
    }

    /** 只用平台画像做枚举的入口（推荐、阶段推荐），同样抑制与已发布企业岗位重名的画像。 */
    public List<JobPosition> listStandaloneClusters()
    {
        Set<String> publishedTitleKeys = new HashSet<>();
        for (String name : entJobMapper.selectPublishedEntJobNames())
        {
            publishedTitleKeys.add(MatchKeys.titleCore(name));
        }
        return unpublishedClusters(publishedTitleKeys);
    }

    /**
     * 详情页次级入口：同名画像被列表抑制后，仍可按标题精确回读平台标准画像。
     * 只接受规范化标题完全相等的聚类，避免返回弱相关岗位。
     */
    public JobPosition findProfileByTitle(String title)
    {
        String key = MatchKeys.titleCore(title);
        if (key.isEmpty()) return null;
        for (JobPosition job : clusterMapper.selectByJobNameLike(title))
        {
            if (!key.equals(MatchKeys.titleCore(job.getTitle()))) continue;
            job.setSourceType(MatchJobSource.CLUSTER_SOURCE);
            return job;
        }
        return null;
    }

    private List<JobPosition> unpublishedClusters(Set<String> publishedTitleKeys)
    {
        List<JobPosition> jobs = new ArrayList<>();
        for (JobPosition job : clusterMapper.selectCurrentClusterSummaryList())
        {
            String key = MatchKeys.titleCore(job.getTitle());
            // 空标题不参与同名判定，否则一条脏数据会把所有无标题画像一起吞掉。
            if (!key.isEmpty() && publishedTitleKeys.contains(key)) continue;
            job.setSourceType(MatchJobSource.CLUSTER_SOURCE);
            jobs.add(job);
        }
        return jobs;
    }
}
