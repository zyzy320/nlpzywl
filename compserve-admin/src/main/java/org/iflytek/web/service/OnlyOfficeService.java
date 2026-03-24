package org.iflytek.web.service;

import org.iflytek.web.model.dto.OnlyOfficeConfigDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class OnlyOfficeService {
    @Value("${onlyoffice.url}")
    private String onlyOfficeUrl;

    public OnlyOfficeConfigDto generateConfig(String url, String name, String userParams) {
        OnlyOfficeConfigDto dto = new OnlyOfficeConfigDto();
        String ext = name != null && name.contains(".") ? name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
        String type = "word";
        if ("ppt".equals(ext) || "pptx".equals(ext)) type = "slide";
        if ("xls".equals(ext) || "xlsx".equals(ext)) type = "cell";
        dto.setDocumentType(type);

        Map<String, Object> document = new HashMap<>();
        document.put("fileType", ext.isEmpty() ? "docx" : ext);
        document.put("key", Integer.toHexString(url.hashCode()) + Long.toHexString(System.currentTimeMillis()));
        document.put("title", name);
        document.put("url", url);
        dto.setDocument(document);

        Map<String, Object> editorConfig = new HashMap<>();
        Map<String, Object> customization = new HashMap<>();
        customization.put("chat", false);
        customization.put("feedback", false);
        customization.put("help", false);
        editorConfig.put("customization", customization);
        dto.setEditorConfig(editorConfig);

        dto.setOnlyOfficeUrl(onlyOfficeUrl);
        dto.setUserParams(userParams);
        dto.setToken("");
        return dto;
    }
}
