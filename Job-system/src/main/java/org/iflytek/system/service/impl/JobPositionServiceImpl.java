package org.iflytek.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.JobPositionMapper;
import org.iflytek.system.service.IJobPositionService;

/**
 * 新兴岗位数据Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class JobPositionServiceImpl implements IJobPositionService
{
    @Autowired
    private JobPositionMapper jobPositionMapper;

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
        return jobPositionMapper.insertJobPosition(jobPosition);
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
        return jobPositionMapper.updateJobPosition(jobPosition);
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
        return jobPositionMapper.deleteJobPositionByIds(ids);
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
        return jobPositionMapper.deleteJobPositionById(id);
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
}