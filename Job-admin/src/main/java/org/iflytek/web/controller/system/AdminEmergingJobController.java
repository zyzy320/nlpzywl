package org.iflytek.web.controller.system;

import java.util.HashMap;
import java.util.Map;
import org.iflytek.common.annotation.Log;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.common.enums.BusinessType;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.service.IAdminEmergingJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员端新兴岗位聚类Controller。
 */
@RestController
@RequestMapping("/system/emerging-position")
public class AdminEmergingJobController extends BaseController
{
    @Autowired
    private IAdminEmergingJobService adminEmergingJobService;

    @GetMapping("/list")
    public TableDataInfo list(JobPosition jobPosition)
    {
        startPage();
        return getDataTable(adminEmergingJobService.selectClusterList(jobPosition));
    }

    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(adminEmergingJobService.selectClusterById(id));
    }

    @Log(title = "新兴岗位聚类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody JobPosition jobPosition)
    {
        return toAjax(adminEmergingJobService.updateCluster(jobPosition));
    }

    @Log(title = "新兴岗位聚类状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status/{status}")
    public AjaxResult editStatus(@PathVariable("id") Long id, @PathVariable("status") String status)
    {
        return toAjax(adminEmergingJobService.updateClusterStatus(id, status));
    }

    @Log(title = "新兴岗位聚类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(adminEmergingJobService.deleteClusterById(id));
    }

    @GetMapping("/statistics")
    public AjaxResult getStatistics()
    {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("pending", adminEmergingJobService.countClusterByStatus("pending")
                + adminEmergingJobService.countClusterByStatus("pending_review")
                + adminEmergingJobService.countClusterByStatus("review_pending")
                + adminEmergingJobService.countClusterByStatus("待审核"));
        statistics.put("published", adminEmergingJobService.countClusterByStatus("published")
                + adminEmergingJobService.countClusterByStatus("approved")
                + adminEmergingJobService.countClusterByStatus("online")
                + adminEmergingJobService.countClusterByStatus("active")
                + adminEmergingJobService.countClusterByStatus("已发布"));
        statistics.put("rejected", adminEmergingJobService.countClusterByStatus("rejected")
                + adminEmergingJobService.countClusterByStatus("已驳回")
                + adminEmergingJobService.countClusterByStatus("审核驳回"));
        statistics.put("offline", adminEmergingJobService.countClusterByStatus("offline")
                + adminEmergingJobService.countClusterByStatus("已下架"));
        statistics.put("expired", adminEmergingJobService.countClusterByStatus("expired")
                + adminEmergingJobService.countClusterByStatus("已过期"));
        statistics.put("deleted", adminEmergingJobService.countClusterByStatus("deleted")
                + adminEmergingJobService.countClusterByStatus("已删除"));
        return success(statistics);
    }
}
