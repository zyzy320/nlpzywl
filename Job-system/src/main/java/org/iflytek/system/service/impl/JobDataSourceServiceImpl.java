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
        normalizeAliases(jobDataSource, false);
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
        normalizeAliases(jobDataSource, true);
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
        normalizeAliases(jobDataSource, false);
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

    private void normalizeAliases(JobDataSource dataSource, boolean applyDefaults)
    {
        if (dataSource == null)
        {
            return;
        }

        if (isBlank(dataSource.getSourceName()) && !isBlank(dataSource.getName()))
        {
            dataSource.setSourceName(dataSource.getName());
        }
        if (isBlank(dataSource.getName()) && !isBlank(dataSource.getSourceName()))
        {
            dataSource.setName(dataSource.getSourceName());
        }

        if (isBlank(dataSource.getSourceType()) && !isBlank(dataSource.getType()))
        {
            dataSource.setSourceType(dataSource.getType());
        }
        if (isBlank(dataSource.getType()) && !isBlank(dataSource.getSourceType()))
        {
            dataSource.setType(dataSource.getSourceType());
        }

        if (isBlank(dataSource.getBaseUrl()) && !isBlank(dataSource.getUrl()))
        {
            dataSource.setBaseUrl(dataSource.getUrl());
        }
        if (isBlank(dataSource.getUrl()) && !isBlank(dataSource.getBaseUrl()))
        {
            dataSource.setUrl(dataSource.getBaseUrl());
        }

        if (isBlank(dataSource.getCompanyName()) && !isBlank(dataSource.getDescription()))
        {
            dataSource.setCompanyName(dataSource.getDescription());
        }

        if (!isBlank(dataSource.getStatus()) && dataSource.getEnabled() == null)
        {
            dataSource.setEnabled("error".equals(dataSource.getStatus()) ? 0 : 1);
        }

        if (applyDefaults)
        {
            if (dataSource.getEnabled() == null)
            {
                dataSource.setEnabled(1);
            }
            if (dataSource.getCrawlInterval() == null)
            {
                dataSource.setCrawlInterval(3600);
            }
            if (dataSource.getPriority() == null)
            {
                dataSource.setPriority(0);
            }
            if (dataSource.getMinQualityScore() == null)
            {
                dataSource.setMinQualityScore(50);
            }
            if (dataSource.getMinEmergingScore() == null)
            {
                dataSource.setMinEmergingScore(30);
            }
            if (isBlank(dataSource.getReviewStatus()))
            {
                dataSource.setReviewStatus("pending_review");
            }
        }
    }

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
