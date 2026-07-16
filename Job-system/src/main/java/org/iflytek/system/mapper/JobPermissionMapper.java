package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.JobPermission;

/**
 * 竞赛权限 Mapper
 */
public interface JobPermissionMapper
{
    /**
     * 根据用户ID和竞赛ID查询权限
     */
    JobPermission selectByUserAndCompetition(Long userId, Long competitionId);

    /**
     * 查询用户有权限的竞赛ID列表
     */
    List<Long> selectCompetitionIdsByUser(Long userId);

    /**
     * 插入权限记录
     */
    int insertPermission(JobPermission permission);

    /**
     * 更新权限记录
     */
    int updatePermission(JobPermission permission);

    /**
     * 删除权限记录
     */
    int deletePermission(Long userId, Long competitionId);

    /**
     * 查询所有权限记录
     */
    List<JobPermission> selectAll();

    /**
     * 根据赛事查询权限记录
     */
    List<JobPermission> selectByCompetitionId(Long competitionId);
}
