package org.iflytek.web.controller.system;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.iflytek.common.annotation.Log;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.common.enums.BusinessType;
import org.iflytek.system.domain.JobDataSource;
import org.iflytek.system.service.IJobDataSourceService;

/**
 * 数据源管理Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/datasource")
public class JobDataSourceController extends BaseController
{
    @Autowired
    private IJobDataSourceService jobDataSourceService;

    /**
     * 查询数据源列表
     */
    @GetMapping("/list")
    public TableDataInfo list(JobDataSource jobDataSource)
    {
        startPage();
        List<JobDataSource> list = jobDataSourceService.selectJobDataSourceList(jobDataSource);
        return getDataTable(list);
    }

    /**
     * 查询数据库中今日实际抓取数据的小时趋势。
     */
    @GetMapping("/trend/today")
    public AjaxResult todayTrend(@RequestParam(value = "date", required = false) String date)
    {
        return success(jobDataSourceService.selectTodayCrawlTrend(date));
    }

    @GetMapping("/processing-overview")
    public AjaxResult processingOverview()
    {
        return success(jobDataSourceService.selectProcessingOverview());
    }

    /**
     * 获取数据源详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(jobDataSourceService.selectJobDataSourceById(id));
    }

    /**
     * 新增数据源
     */
    @Log(title = "数据源管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody JobDataSource jobDataSource)
    {
        jobDataSource.setCreateBy(safeGetUsername());
        return toAjax(jobDataSourceService.insertJobDataSource(jobDataSource));
    }

    /**
     * 修改数据源
     */
    @Log(title = "数据源管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody JobDataSource jobDataSource)
    {
        jobDataSource.setUpdateBy(safeGetUsername());
        return toAjax(jobDataSourceService.updateJobDataSource(jobDataSource));
    }

    /**
     * 按数据源ID、类型或全部数据源执行抓取。
     */
    @Log(title = "数据源抓取", businessType = BusinessType.OTHER)
    @PostMapping("/crawl")
    public AjaxResult crawl(@RequestBody(required = false) Map<String, Object> payload)
    {
        String sourceType = payload == null ? null : value(payload.get("sourceType"));
        List<Long> sourceIds = new ArrayList<>();
        Object rawIds = payload == null ? null : payload.get("sourceIds");
        if (rawIds instanceof Collection<?> ids)
        {
            for (Object id : ids)
            {
                if (id instanceof Number number)
                {
                    sourceIds.add(number.longValue());
                }
                else if (id != null)
                {
                    sourceIds.add(Long.valueOf(id.toString()));
                }
            }
        }
        return success(jobDataSourceService.crawl(sourceType, sourceIds));
    }

    /**
     * 删除数据源
     */
    @Log(title = "数据源管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(jobDataSourceService.deleteJobDataSourceByIds(ids));
    }

    private String value(Object value)
    {
        return value == null ? null : value.toString().trim();
    }

    private String safeGetUsername()
    {
        try
        {
            return getUsername();
        }
        catch (Exception e)
        {
            return "system";
        }
    }
}