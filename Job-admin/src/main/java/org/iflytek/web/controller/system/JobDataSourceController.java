package org.iflytek.web.controller.system;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
        jobDataSource.setCreateBy(getUsername());
        return toAjax(jobDataSourceService.insertJobDataSource(jobDataSource));
    }

    /**
     * 修改数据源
     */
    @Log(title = "数据源管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody JobDataSource jobDataSource)
    {
        jobDataSource.setUpdateBy(getUsername());
        return toAjax(jobDataSourceService.updateJobDataSource(jobDataSource));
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
}