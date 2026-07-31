package org.iflytek.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.iflytek.system.domain.JobDataSource;

/**
 * 数据源管理Mapper接口
 * 
 * @author ruoyi
 */
public interface JobDataSourceMapper
{
    /**
     * 查询数据源列表
     * 
     * @param jobDataSource 数据源信息
     * @return 数据源集合
     */
    public List<JobDataSource> selectJobDataSourceList(JobDataSource jobDataSource);

    /**
     * 按数据库实际入库时间统计今日每小时抓取量。
     *
     * @return 小时与抓取量
     */
    public List<Map<String, Object>> selectTodayCrawlTrend(@Param("date") String date);

    public Map<String, Object> selectProcessingOverview();

    public List<Map<String, Object>> selectProcessingSourceTypes();

    public List<Map<String, Object>> selectRawStatusStats();

    public List<Map<String, Object>> selectScoreBandStats();

    public List<Map<String, Object>> selectRecentRawRecords();

    public List<Map<String, Object>> selectCleaningSamples();

    public List<Map<String, Object>> selectKeywordRows();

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
     * 删除数据源
     * 
     * @param id 数据源ID
     * @return 结果
     */
    public int deleteJobDataSourceById(Long id);

    /**
     * 批量删除数据源
     * 
     * @param ids 需要删除的数据源ID
     * @return 结果
     */
    public int deleteJobDataSourceByIds(Long[] ids);
}
