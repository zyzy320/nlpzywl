package org.iflytek.system.service.impl;

import java.util.List;
import org.iflytek.system.domain.EmergingJobEvidence;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EmergingJobEvidenceMapper;
import org.iflytek.system.service.IAdminEmergingJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 管理员端新兴岗位聚类服务实现。
 */
@Service
public class AdminEmergingJobServiceImpl implements IAdminEmergingJobService
{
    @Autowired
    private EmergingJobClusterMapper emergingJobClusterMapper;

    @Autowired
    private EmergingJobEvidenceMapper emergingJobEvidenceMapper;

    @Override
    public List<JobPosition> selectClusterList(JobPosition query)
    {
        return emergingJobClusterMapper.selectAdminClusterList(query);
    }

    @Override
    public JobPosition selectClusterById(Long id)
    {
        JobPosition jobPosition = emergingJobClusterMapper.selectAdminClusterById(id);
        if (jobPosition != null)
        {
            List<EmergingJobEvidence> evidences = emergingJobEvidenceMapper.selectByClusterId(id);
            jobPosition.setEvidences(evidences);
        }
        return jobPosition;
    }

    @Override
    public int updateCluster(JobPosition jobPosition)
    {
        if (jobPosition == null || jobPosition.getId() == null)
        {
            return 0;
        }
        return emergingJobClusterMapper.updateAdminCluster(jobPosition);
    }

    @Override
    public int updateClusterStatus(Long id, String status)
    {
        if (id == null || status == null || status.isBlank())
        {
            return 0;
        }
        return emergingJobClusterMapper.updateAdminClusterStatus(id, status);
    }

    @Override
    public int deleteClusterById(Long id)
    {
        if (id == null)
        {
            return 0;
        }
        return emergingJobClusterMapper.deleteAdminClusterById(id);
    }

    @Override
    public int countClusterByStatus(String status)
    {
        return emergingJobClusterMapper.countAdminClusterByStatus(status);
    }
}
