package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.JobScore;

/**
 * 竞赛评分 Mapper
 */
public interface JobScoreMapper
{
    /**
     * 根据ID查询评分记录
     */
    JobScore selectById(Long scoreId);

    /**
     * 根据参赛ID查询所有评分记录
     */
    List<JobScore> selectByParticipationId(Long participationId);

    /**
     * 插入评分记录
     */
    int insertScore(JobScore score);

    /**
     * 更新评分记录
     */
    int updateScore(JobScore score);

    /**
     * 根据ID删除评分记录
     */
    int deleteById(Long scoreId);

    /**
     * 查询所有评分记录
     */
    List<JobScore> selectAll();
}
