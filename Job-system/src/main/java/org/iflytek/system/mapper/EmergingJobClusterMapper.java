package org.iflytek.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.JobPosition;

/** 新兴岗位聚类只读 Mapper；返回兼容现有接口的岗位视图。 */
public interface EmergingJobClusterMapper
{
    List<JobPosition> selectCurrentClusterList();
    List<JobPosition> selectCurrentClusterSummaryList();
    JobPosition selectCurrentClusterById(Long id);
    int countCurrentClustersCreatedThisWeek();
    List<JobPosition> selectEmergingClusterTrends(@Param("limit") int limit);
    List<JobPosition> selectAdminClusterList(JobPosition query);
    JobPosition selectAdminClusterById(Long id);
    int updateAdminCluster(JobPosition jobPosition);
    int updateAdminClusterStatus(@Param("id") Long id, @Param("status") String status);
    int deleteAdminClusterById(Long id);
    int countAdminClusterByStatus(@Param("status") String status);

    List<JobPosition> selectAllForEvaluation();

    List<JobPosition> selectByJobNameLike(@Param("jobName") String jobName);

    List<JobPosition> selectByJobNames(@Param("jobNames") List<String> jobNames);

    List<Long> selectCurrentJobIdsByLevel(@Param("jobLevel") String jobLevel);
}
