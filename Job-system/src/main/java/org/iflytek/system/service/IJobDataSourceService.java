package org.iflytek.system.service;

import java.util.List;
import org.iflytek.system.domain.JobDataSource;

/**
 * 数据源管理Service接口
 * 
 * @author ruoyi
 */
public interface IJobDataSourceService
{
    /**
     * 查询数据源列表
     * 
     * @param jobDataSource 数据源信息
     * @return 数据源集合
     */
    public List<JobDataSource> selectJobDataSourceList(JobDataSource jobDataSource);

    /**
     * 根据ID查询数据源
     * 
     * @param id 数据源ID
     * @return 数据源
     */
    public JobDataSource selectJobDataSourceById(Long id);

    /**
     * 新增数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    public int insertJobDataSource(JobDataSource jobDataSource);

    /**
     * 修改数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    public int updateJobDataSource(JobDataSource jobDataSource);

    /**
     * 批量删除数据源
     * 
     * @param ids 需要删除的数据源ID
     * @return 结果
     */
    public int deleteJobDataSourceByIds(Long[] ids);

    /**
     * 删除数据源信息
     * 
     * @param id 数据源ID
     * @return 结果
     */
    public int deleteJobDataSourceById(Long id);
}