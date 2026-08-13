package org.iflytek.system.service;

import java.util.List;
import org.iflytek.system.domain.JobPosition;

/**
 * 管理员端新兴岗位聚类服务。
 */
public interface IAdminEmergingJobService
{
    List<JobPosition> selectClusterList(JobPosition query);

    JobPosition selectClusterById(Long id);

    int updateCluster(JobPosition jobPosition);

    int updateClusterStatus(Long id, String status);

    int deleteClusterById(Long id);

    int countClusterByStatus(String status);
}
