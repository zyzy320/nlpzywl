package org.iflytek.web.controller.system;

import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.service.enterprise.EnterpriseDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 企业端工作台首页聚合接口。 */
@RestController
@RequestMapping("/enterprise/dashboard")
public class EnterpriseDashboardController
{
    @Autowired
    private EnterpriseDashboardService dashboardService;

    @GetMapping
    public AjaxResult dashboard()
    {
        return AjaxResult.success(dashboardService.getDashboard());
    }
}
