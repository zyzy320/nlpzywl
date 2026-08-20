package org.iflytek.system.mapper;

import java.util.List;
import org.iflytek.system.domain.JobPosition;

/**
 * 新兴岗位数据Mapper接口
 * 
 * @author ruoyi
 */
public interface JobPositionMapper
{
    /**
     * 查询岗位列表
     * 
     * @param jobPosition 岗位信息
     * @return 岗位集合
     */
    public List<JobPosition> selectJobPositionList(JobPosition jobPosition);

    /**
     * 查询新兴岗位列表所需的轻量字段，完整 JD 由详情接口按需读取。
     *
     * @return 岗位摘要集合
     */
    public List<JobPosition> selectJobPositionSummaryList();

    /**
     * 查询管理员已审核通过、可面向求职者展示的岗位。
     *
     * @return 审核通过的岗位集合
     */
    public List<JobPosition> selectApprovedJobPositionList();

    /**
     * 统计本周新增且已发布的岗位数量。
     */
    public int countApprovedJobPositionsCreatedThisWeek();

    /**
     * 根据ID查询岗位
     * 
     * @param id 岗位ID
     * @return 岗位
     */
    public JobPosition selectJobPositionById(Long id);

    /**
     * 新增岗位
     * 
     * @param jobPosition 岗位信息
     * @return 结果
     */
    public int insertJobPosition(JobPosition jobPosition);

    /**
     * 修改岗位
     * 
     * @param jobPosition 岗位信息
     * @return 结果
     */
    public int updateJobPosition(JobPosition jobPosition);

    /**
     * 删除岗位
     * 
     * @param id 岗位ID
     * @return 结果
     */
    public int deleteJobPositionById(Long id);

    /**
     * 批量删除岗位
     * 
     * @param ids 需要删除的岗位ID
     * @return 结果
     */
    public int deleteJobPositionByIds(Long[] ids);

    /**
     * 统计各状态岗位数量
     * 
     * @param status 状态
     * @return 数量
     */
    public int countJobPositionByStatus(String status);

    /**
     * 查询新兴岗位热度排行（已发布且新兴分>50，按新兴分降序）
     *
     * @param limit 返回数量
     * @return 岗位集合
     */
    public List<JobPosition> selectEmergingJobTrends(int limit);

    public List<JobPosition> selectAllForEvaluation();
}