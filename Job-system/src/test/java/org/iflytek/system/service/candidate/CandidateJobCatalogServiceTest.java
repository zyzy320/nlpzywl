package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.iflytek.system.service.matching.MatchJobSource;
import org.iflytek.system.service.matching.StubEmergingJobClusterMapper;
import org.iflytek.system.service.matching.StubEntJobMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 岗位目录消歧断言：同名画像不得与企业发布岗位并列出现，
 * 且消歧只能靠一次批量查询完成，不能退化成逐条回查。
 */
class CandidateJobCatalogServiceTest
{
    private StubEntJobMapper entJobMapper;
    private StubEmergingJobClusterMapper clusterMapper;
    private CandidateJobCatalogService catalog;

    @BeforeEach
    void setUp()
    {
        entJobMapper = new StubEntJobMapper();
        clusterMapper = new StubEmergingJobClusterMapper();
        EnterpriseJobService enterpriseJobService = new EnterpriseJobService();
        ReflectionTestUtils.setField(enterpriseJobService, "entJobMapper", entJobMapper);
        catalog = new CandidateJobCatalogService();
        ReflectionTestUtils.setField(catalog, "enterpriseJobService", enterpriseJobService);
        ReflectionTestUtils.setField(catalog, "clusterMapper", clusterMapper);
        ReflectionTestUtils.setField(catalog, "entJobMapper", entJobMapper);
    }

    @Test
    void publishedTitleSuppressesSameNamedCluster()
    {
        entJobMapper.publishedJobs = List.of(publishedJob(21L, "Java后端工程师"));
        clusterMapper.currentClusters = List.of(
            cluster(7L, "Java 后端 工程师"),
            cluster(8L, "数据分析师"));

        List<JobPosition> jobs = catalog.listForCandidate();

        assertEquals(List.of("Java后端工程师", "数据分析师"), jobs.stream().map(JobPosition::getTitle).toList());
        assertEquals(MatchJobSource.ENTERPRISE_SOURCE, jobs.get(0).getSourceType());
        assertEquals(MatchJobSource.CLUSTER_SOURCE, jobs.get(1).getSourceType());
    }

    @Test
    void clusterListIsReadOnceWithoutPerRowLookups()
    {
        entJobMapper.publishedJobs = List.of(publishedJob(21L, "Java后端工程师"), publishedJob(22L, "前端工程师"));
        clusterMapper.currentClusters = List.of(cluster(7L, "Java后端工程师"), cluster(8L, "数据分析师"));

        catalog.listForCandidate();
        catalog.listForCandidate();

        assertEquals(2, entJobMapper.publishedListCalls);
        assertEquals(2, clusterMapper.summaryListCalls);
        assertEquals(0, entJobMapper.byIdCalls);
    }

    @Test
    void standaloneClustersUseNamesWithoutLoadingEnterpriseRows()
    {
        entJobMapper.publishedJobs = List.of(publishedJob(21L, "Java后端工程师"));
        clusterMapper.currentClusters = List.of(cluster(7L, "Java后端工程师"), cluster(8L, "数据分析师"));

        List<JobPosition> clusters = catalog.listStandaloneClusters();

        assertEquals(List.of("数据分析师"), clusters.stream().map(JobPosition::getTitle).toList());
        assertEquals(0, entJobMapper.publishedListCalls);
        assertEquals(1, entJobMapper.publishedNameCalls);
    }

    @Test
    void blankTitleClusterIsNeverSuppressed()
    {
        entJobMapper.publishedJobs = List.of(publishedJob(21L, null));
        clusterMapper.currentClusters = List.of(cluster(7L, null), cluster(8L, "算法工程师"));

        List<JobPosition> jobs = catalog.listForCandidate();

        assertEquals(3, jobs.size());
        assertTrue(jobs.stream().allMatch(job -> job.getSourceType() != null), "每条候选都必须带来源标签");
    }

    @Test
    void seniorityPrefixDifferenceStillCountsAsSameJob()
    {
        entJobMapper.publishedJobs = List.of(publishedJob(21L, "高级Java工程师"));
        clusterMapper.currentClusters = List.of(cluster(7L, "Java工程师"));

        assertEquals(List.of("高级Java工程师"),
            catalog.listForCandidate().stream().map(JobPosition::getTitle).toList());
    }

    @Test
    void profileLookupReturnsOnlyTheExactTitleMatch()
    {
        clusterMapper.namedJobs = List.of(cluster(7L, "数据分析师助理"), cluster(8L, "数据分析师"));

        JobPosition profile = catalog.findProfileByTitle("数据 分析师");

        assertEquals(Long.valueOf(8L), profile.getId());
        assertEquals(MatchJobSource.CLUSTER_SOURCE, profile.getSourceType());
    }

    @Test
    void profileLookupMissesYieldNull()
    {
        clusterMapper.namedJobs = List.of(cluster(7L, "数据分析师"));

        assertNull(catalog.findProfileByTitle("Java后端工程师"));
        assertNull(catalog.findProfileByTitle("  "));
    }

    private EntJob publishedJob(Long id, String name)
    {
        EntJob job = new EntJob();
        job.setId(id);
        job.setName(name);
        job.setPublishStatus("published");
        job.setStatus("0");
        return job;
    }

    private JobPosition cluster(Long id, String title)
    {
        JobPosition job = new JobPosition();
        job.setId(id);
        job.setTitle(title);
        job.setTags("[\"Java\"]");
        return job;
    }
}
