package org.iflytek.web.controller.common;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.web.model.dto.OnlyOfficeConfigDto;
import org.iflytek.web.service.OnlyOfficeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/common/onlyoffice")
public class OnlyOfficeController extends BaseController {

    @Autowired
    private OnlyOfficeService onlyOfficeService;

    @GetMapping("/config")
    public AjaxResult getConfig(@RequestParam("url") String url, @RequestParam(value = "name", required = false) String name) {
        if (name == null) {
            name = url.substring(url.lastIndexOf("/") + 1);
            if (name.contains("?")) {
                name = name.substring(0, name.indexOf("?"));
            }
        }
        OnlyOfficeConfigDto config = onlyOfficeService.generateConfig(url, name, null);
        return success(config);
    }
}
