package org.iflytek.system.service.impl;

import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.JobPositionMapper;
import org.iflytek.system.service.IJobPositionService;
import org.iflytek.system.service.graph.KnowledgeGraphSyncService;

/**
 * 新兴岗位数据Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class JobPositionServiceImpl implements IJobPositionService
{
    private static final Logger log = LoggerFactory.getLogger(JobPositionServiceImpl.class);
    private static final int REVIEW_THRESHOLD = 50;
    private static final String REVIEW_STATUS = "pending_review";
    private static final String LOW_SCORE_STATUS = "rejected";
    private static final Set<String> REVIEW_FLOW_STATUSES = Set.of("pending", "pending_review", "review_pending");

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Lazy
    @Autowired(required = false)
    private KnowledgeGraphSyncService graphSyncService;

    /**
     * 查询岗位列表
     * 
     * @param jobPosition 岗位信息
     * @return 岗位集合
     */
    @Override
    public List<JobPosition> selectJobPositionList(JobPosition jobPosition)
    {
        return jobPositionMapper.selectJobPositionList(jobPosition);
    }

    /**
     * 根据ID查询岗位
     * 
     * @param id 岗位ID
     * @return 岗位
     */
    @Override
    public JobPosition selectJobPositionById(Long id)
    {
        return jobPositionMapper.selectJobPositionById(id);
    }

    /**
     * 新增岗位
     * 
     * @param jobPosition 岗位信息
     * @return 结果
     */
    @Override
    public int insertJobPosition(JobPosition jobPosition)
    {
        applyReviewThreshold(jobPosition, null);
        int rows = jobPositionMapper.insertJobPosition(jobPosition);
        syncToGraph(jobPosition.getId());
        return rows;
    }

    /**
     * 修改岗位
     * 
     * @param jobPosition 岗位信息
     * @return 结果
     */
    @Override
    public int updateJobPosition(JobPosition jobPosition)
    {
        JobPosition current = jobPosition.getId() == null ? null : jobPositionMapper.selectJobPositionById(jobPosition.getId());
        applyReviewThreshold(jobPosition, current);
        int rows = jobPositionMapper.updateJobPosition(jobPosition);
        syncToGraph(jobPosition.getId());
        return rows;
    }

    /**
     * 批量删除岗位
     * 
     * @param ids 需要删除的岗位ID
     * @return 结果
     */
    @Override
    public int deleteJobPositionByIds(Long[] ids)
    {
        int rows = jobPositionMapper.deleteJobPositionByIds(ids);
        if (ids != null) {
            for (Long id : ids) deleteFromGraph(id);
        }
        return rows;
    }

    /**
     * 删除岗位信息
     *
     * @param id 岗位ID
     * @return 结果
     */
    @Override
    public int deleteJobPositionById(Long id)
    {
        int rows = jobPositionMapper.deleteJobPositionById(id);
        deleteFromGraph(id);
        return rows;
    }

    /**
     * 统计各状态岗位数量
     * 
     * @param status 状态
     * @return 数量
     */
    @Override
    public int countJobPositionByStatus(String status)
    {
        return jobPositionMapper.countJobPositionByStatus(status);
    }

    // ==================== Neo4j 同步 ====================

    private void syncToGraph(Long jobId) {
        if (graphSyncService != null && jobId != null) {
            try {
                graphSyncService.syncSingleJob(jobId);
            } catch (Exception e) {
                log.warn("Neo4j 同步失败 jobId={}: {}", jobId, e.getMessage());
            }
        }
    }

    private void deleteFromGraph(Long jobId) {
        if (graphSyncService != null && jobId != null) {
            try {
                graphSyncService.deleteJobFromGraph(jobId);
            } catch (Exception e) {
                log.warn("Neo4j 删除失败 jobId={}: {}", jobId, e.getMessage());
            }
        }
    }

    private void applyReviewThreshold(JobPosition incoming, JobPosition current)
    {
        String status = incoming.getStatus();
        if (status == null || status.isBlank())
        {
            status = current != null ? current.getStatus() : null;
        }

        boolean shouldCheckReviewFlow = status == null || status.isBlank() || REVIEW_FLOW_STATUSES.contains(status);
        if (!shouldCheckReviewFlow)
        {
            return;
        }

        Integer qualityScore = incoming.getQualityScore() != null ? incoming.getQualityScore()
                : current != null ? current.getQualityScore() : null;
        Integer emergingScore = incoming.getEmergingScore() != null ? incoming.getEmergingScore()
                : current != null ? current.getEmergingScore() : null;

        if (qualityScore != null && emergingScore != null
                && qualityScore >= REVIEW_THRESHOLD && emergingScore >= REVIEW_THRESHOLD)
        {
            incoming.setStatus(REVIEW_STATUS);
        }
        else
        {
            incoming.setStatus(LOW_SCORE_STATUS);
        }
    }
}
