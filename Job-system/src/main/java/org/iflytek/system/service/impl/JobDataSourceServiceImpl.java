package org.iflytek.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.JobDataSource;
import org.iflytek.system.mapper.JobDataSourceMapper;
import org.iflytek.system.service.IJobDataSourceService;

/**
 * 数据源管理Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class JobDataSourceServiceImpl implements IJobDataSourceService
{
    @Autowired
    private JobDataSourceMapper jobDataSourceMapper;

    /**
     * 查询数据源列表
     * 
     * @param jobDataSource 数据源信息
     * @return 数据源集合
     */
    @Override
    public List<JobDataSource> selectJobDataSourceList(JobDataSource jobDataSource)
    {
        return jobDataSourceMapper.selectJobDataSourceList(jobDataSource);
    }

    /**
     * 根据ID查询数据源
     * 
     * @param id 数据源ID
     * @return 数据源
     */
    @Override
    public JobDataSource selectJobDataSourceById(Long id)
    {
        return jobDataSourceMapper.selectJobDataSourceById(id);
    }

    /**
     * 新增数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    @Override
    public int insertJobDataSource(JobDataSource jobDataSource)
    {
        return jobDataSourceMapper.insertJobDataSource(jobDataSource);
    }

    /**
     * 修改数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    @Override
    public int updateJobDataSource(JobDataSource jobDataSource)
    {
        return jobDataSourceMapper.updateJobDataSource(jobDataSource);
    }

    /**
     * 批量删除数据源
     * 
     * @param ids 需要删除的数据源ID
     * @return 结果
     */
    @Override
    public int deleteJobDataSourceByIds(Long[] ids)
    {
        return jobDataSourceMapper.deleteJobDataSourceByIds(ids);
    }

    /**
     * 删除数据源信息
     * 
     * @param id 数据源ID
     * @return 结果
     */
    @Override
    public int deleteJobDataSourceById(Long id)
    {
        return jobDataSourceMapper.deleteJobDataSourceById(id);
    }
}