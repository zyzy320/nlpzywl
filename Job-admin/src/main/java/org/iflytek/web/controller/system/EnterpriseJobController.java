package org.iflytek.web.controller.system;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.enterprise.EnterpriseJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 企业端岗位发布接口。 */
@RestController
@RequestMapping("/enterprise/jobs")
public class EnterpriseJobController extends BaseController
{
    @Autowired
    private EnterpriseJobService enterpriseJobService;

    @GetMapping
    public AjaxResult list()
    {
        return AjaxResult.success(enterpriseJobService.listJobs());
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        Map<String, Object> detail = enterpriseJobService.getJobDetail(id);
        return detail != null ? AjaxResult.success(detail) : AjaxResult.error("岗位不存在");
    }

    @GetMapping("/options")
    public AjaxResult options()
    {
        return AjaxResult.success(enterpriseJobService.listJobOptions());
    }

    @GetMapping("/preview")
    public AjaxResult preview(@RequestParam(required = false) String id)
    {
        return AjaxResult.success(enterpriseJobService.getPublishPreview(id));
    }

    @PostMapping
    public AjaxResult create(@RequestBody Map<String, Object> payload)
    {
        return AjaxResult.success(enterpriseJobService.createJob(payload));
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> payload)
    {
        return AjaxResult.success(enterpriseJobService.updateJob(id, payload));
    }

    @PutMapping("/{id}/status")
    public AjaxResult status(@PathVariable Long id, @RequestBody Map<String, String> payload)
    {
        return AjaxResult.success(enterpriseJobService.updateStatus(id, payload.get("action")));
    }

    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id)
    {
        enterpriseJobService.deleteJob(id);
        return AjaxResult.success();
    }
}
