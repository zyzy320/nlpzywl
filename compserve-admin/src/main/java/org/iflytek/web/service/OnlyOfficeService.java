package org.iflytek.web.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.iflytek.web.model.dto.OnlyOfficeConfigDto;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.file.QiniuUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@Service
public class OnlyOfficeService {

    @Value("${onlyoffice.url}")
    private String onlyOfficeUrl;

    @Value("${onlyoffice.secret}")
    private String jwtSecret;

    @Autowired
    private QiniuUtils qiniuUtils;

    public OnlyOfficeConfigDto generateConfig(String fileUrl, String fileName, String userParams) {
        // 如果是七牛云私有链接，生成带签名的下载地址
        // QiniuUtils 内部会判断是否为配置的七牛域名，如果是则签名，否则原样返回
        if (fileUrl != null) {
            fileUrl = qiniuUtils.getPrivateUrl(fileUrl);
        }

        // 如果是在 Windows Docker 环境下运行 OnlyOffice，并且文件 URL 是 localhost，需要替换为 host.docker.internal
        // 否则 OnlyOffice 容器会尝试访问自己的 8081 端口，导致下载失败
        if (fileUrl != null && fileUrl.contains("localhost")) {
            fileUrl = fileUrl.replace("localhost", "host.docker.internal");
        }
        
        String fileType = getFileType(fileName);
        // 如果无法从文件名获取类型（例如没有扩展名），尝试从 URL 获取
        if (StringUtils.isEmpty(fileType)) {
             fileType = getFileType(fileUrl);
        }
        String documentType = getDocumentType(fileType);
        
        Map<String, Object> document = new HashMap<>();
        document.put("fileType", fileType);
        document.put("key", generateKey(fileUrl));
        document.put("title", fileName);
        document.put("url", fileUrl);
        
        Map<String, Object> editorConfig = new HashMap<>();
        editorConfig.put("mode", "view");
        editorConfig.put("lang", "zh-CN");
        // Ensure type matches platform (desktop/mobile) - usually auto, but can force 'desktop'
        // editorConfig.put("type", "desktop"); 
        
        Map<String, Object> customization = new HashMap<>();
        customization.put("autosave", false);
        customization.put("comments", false);
        customization.put("compactHeader", true);
        customization.put("compactToolbar", true);
        customization.put("plugins", false);
        customization.put("forcesave", false);
        // Hide specific menu items if needed
        editorConfig.put("customization", customization);
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("document", document);
        payload.put("documentType", documentType);
        payload.put("editorConfig", editorConfig);
        // Important: Token must include all config parameters that are being passed
        // Or at least standard claims. OnlyOffice validates that the token payload matches the config.
        
        // Use Jwts builder to create token.
        // NOTE: Depending on OnlyOffice version and configuration, 
        // sometimes it expects the token to be in the "token" field of the config object,
        // and the payload structure must match exactly what is passed to DocEditor.
        
        String token = Jwts.builder()
                .setClaims(payload)
                .signWith(SignatureAlgorithm.HS256, jwtSecret.getBytes())
                .compact();
                
        OnlyOfficeConfigDto config = new OnlyOfficeConfigDto();
        config.setDocument(document);
        config.setDocumentType(documentType);
        config.setEditorConfig(editorConfig);
        config.setToken(token);
        config.setOnlyOfficeUrl(onlyOfficeUrl);
        config.setUserParams(userParams);
        
        return config;
    }

    private String getFileType(String fileName) {
        if (fileName == null) return "";
        // 处理带签名的URL，例如 url?token=xxx，需要先去掉参数
        int questionMarkIndex = fileName.indexOf('?');
        if (questionMarkIndex > 0) {
            fileName = fileName.substring(0, questionMarkIndex);
        }
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex >= 0 ? fileName.substring(dotIndex + 1).toLowerCase() : "";
    }

    private String getDocumentType(String fileType) {
        // PDF 文件需要用 word 类型的编辑器打开，但 fileType 参数必须是 pdf
        // getDocumentType 返回的是编辑器类型：word(文档), cell(表格), slide(演示)
        if (StringUtils.inStringIgnoreCase(fileType, "doc", "docx", "txt", "pdf", "html", "htm", "odt")) return "word";
        if (StringUtils.inStringIgnoreCase(fileType, "xls", "xlsx", "csv", "ods")) return "cell";
        if (StringUtils.inStringIgnoreCase(fileType, "ppt", "pptx", "odp")) return "slide";
        return "word"; 
    }

    private String generateKey(String url) {
        // 使用文件名和最后修改时间的组合，或者仅仅文件名+简单的时间戳
        // 这里简化为 url 的 hash
        return String.valueOf(url.hashCode()).replace("-", "_") + "_" + System.currentTimeMillis();
    }
}
