package org.iflytek.web.controller.system;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.service.IJobPositionService;

/**
 * 新兴岗位数据Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/position")
public class JobPositionController extends BaseController
{
    @Autowired
    private IJobPositionService jobPositionService;

    /**
     * 查询岗位列表
     */
    @GetMapping("/list")
    public TableDataInfo list(JobPosition jobPosition)
    {
        startPage();
        List<JobPosition> list = jobPositionService.selectJobPositionList(jobPosition);
        return getDataTable(list);
    }

    /**
     * 获取岗位详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(jobPositionService.selectJobPositionById(id));
    }

    /**
     * 新增岗位
     */
    @Log(title = "新兴岗位数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody JobPosition jobPosition)
    {
        jobPosition.setCreateBy(getUsername());
        return toAjax(jobPositionService.insertJobPosition(jobPosition));
    }

    /**
     * 修改岗位
     */
    @Log(title = "新兴岗位数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody JobPosition jobPosition)
    {
        jobPosition.setUpdateBy(getUsername());
        return toAjax(jobPositionService.updateJobPosition(jobPosition));
    }

    /**
     * 删除岗位
     */
    @Log(title = "新兴岗位数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(jobPositionService.deleteJobPositionByIds(ids));
    }

    /**
     * 获取各状态岗位数量统计
     */
    @GetMapping("/statistics")
    public AjaxResult getStatistics()
    {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("pending", jobPositionService.countJobPositionByStatus("pending")
                + jobPositionService.countJobPositionByStatus("pending_review")
                + jobPositionService.countJobPositionByStatus("review_pending"));
        statistics.put("published", jobPositionService.countJobPositionByStatus("published")
                + jobPositionService.countJobPositionByStatus("approved")
                + jobPositionService.countJobPositionByStatus("online")
                + jobPositionService.countJobPositionByStatus("active"));
        statistics.put("rejected", jobPositionService.countJobPositionByStatus("rejected"));
        statistics.put("offline", jobPositionService.countJobPositionByStatus("offline"));
        statistics.put("expired", jobPositionService.countJobPositionByStatus("expired"));
        statistics.put("deleted", jobPositionService.countJobPositionByStatus("deleted"));
        return success(statistics);
    }
}
