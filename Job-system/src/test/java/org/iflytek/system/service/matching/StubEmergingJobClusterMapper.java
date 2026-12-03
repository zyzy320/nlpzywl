package org.iflytek.system.service.matching;

import java.util.List;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EmergingJobClusterMapper;

/**
 * 聚类岗位只读 Mapper 测试桩。岗位名称回查与列表枚举是可配置数据源，
 * 后台管理与趋势方法在匹配相关测试中不会被调用；摘要列表记录调用次数，
 * 供目录测试断言"整表只查一次"。
 */
public class StubEmergingJobClusterMapper implements EmergingJobClusterMapper
{
    public List<JobPosition> namedJobs = List.of();
    public List<JobPosition> currentClusters = List.of();
    public JobPosition clusterById;
    public int summaryListCalls;

    public List<JobPosition> selectCurrentClusterList() { return currentClusters; }
    public List<JobPosition> selectCurrentClusterSummaryList()
    {
        summaryListCalls++;
        return currentClusters;
    }
    public JobPosition selectCurrentClusterById(Long id) { return clusterById; }
    public int countCurrentClustersCreatedThisWeek() { return 0; }
    public List<JobPosition> selectEmergingClusterTrends(int limit) { return List.of(); }
    public List<JobPosition> selectAdminClusterList(JobPosition query) { return List.of(); }
    public JobPosition selectAdminClusterById(Long id) { return clusterById; }
    public int updateAdminCluster(JobPosition jobPosition) { return 0; }
    public int updateAdminClusterStatus(Long id, String status) { return 0; }
    public int deleteAdminClusterById(Long id) { return 0; }
    public int countAdminClusterByStatus(String status) { return 0; }
    public List<JobPosition> selectAllForEvaluation() { return currentClusters; }
    public List<JobPosition> selectByJobNameLike(String jobName) { return namedJobs; }
    public List<JobPosition> selectByJobNames(List<String> jobNames) { return namedJobs; }
    public List<Long> selectCurrentJobIdsByLevel(String jobLevel) { return List.of(); }
}
