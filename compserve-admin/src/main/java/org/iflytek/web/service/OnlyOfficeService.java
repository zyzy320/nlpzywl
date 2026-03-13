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
    
    @Value("${onlyoffice.callback-prefix:}")
    private String callbackPrefix;

    @Autowired
    private QiniuUtils qiniuUtils;

    public OnlyOfficeConfigDto generateConfig(String fileUrl, String fileName, String userParams) {
        // 如果是七牛云私有链接，生成带签名的下载地址
        // QiniuUtils 内部会判断是否为配置的七牛域名，如果是则签名，否则原样返回
        if (fileUrl != null && !fileUrl.contains("/common/preview/zip/file")) {
            fileUrl = qiniuUtils.getPrivateUrl(fileUrl);
        }

        // 处理本地 Docker 或生产环境的网络连通性
        // 如果配置了 callback-prefix，且当前 fileUrl 是指向本服务的代理链接（通常包含 /common/preview/zip/file）
        // 我们将其替换为 OnlyOffice 容器可访问的内部地址
        if (StringUtils.isNotEmpty(callbackPrefix) && fileUrl != null && fileUrl.contains("/common/preview/zip/file")) {
            // 简单逻辑：如果是代理链接，我们不管它原来是什么 host/port，直接替换为配置的前缀 + 路径
            // 假设 fileUrl 是 http://localhost:80/dev-api/common/preview/zip/file?...
            // 我们只需要保留 /common/preview/zip/file?... 这一部分
            
            int pathIndex = fileUrl.indexOf("/common/preview/zip/file");
            if (pathIndex >= 0) {
                String pathAndQuery = fileUrl.substring(pathIndex);
                // 确保 callbackPrefix 不以 / 结尾，path 以 / 开头
                String prefix = callbackPrefix.endsWith("/") ? callbackPrefix.substring(0, callbackPrefix.length() - 1) : callbackPrefix;
                fileUrl = prefix + pathAndQuery;
            }
        }
        // 兼容旧逻辑：如果没配置 callback-prefix 但检测到 localhost，尝试替换
        else if (StringUtils.isEmpty(callbackPrefix) && fileUrl != null && fileUrl.contains("localhost")) {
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
