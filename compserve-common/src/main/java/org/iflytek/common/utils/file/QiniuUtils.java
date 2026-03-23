//package org.iflytek.common.utils.file;
//
//import com.qiniu.common.QiniuException;
//import com.qiniu.http.Response;
//import com.qiniu.storage.Configuration;
//import com.qiniu.storage.Region;
//import com.qiniu.storage.UploadManager;
//import com.qiniu.util.Auth;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//import org.springframework.web.multipart.MultipartFile;
//import org.iflytek.common.utils.uuid.IdUtils;
//import java.io.IOException;
//
///**
// * 七牛云上传工具类
// */
//@Component
//public class QiniuUtils {
//
//    private static final Logger log = LoggerFactory.getLogger(QiniuUtils.class);
//
//    @Value("${qiniu.accessKey}")
//    private String accessKey;
//
//    @Value("${qiniu.secretKey}")
//    private String secretKey;
//
//    @Value("${qiniu.bucket}")
//    private String bucket;
//
//    @Value("${qiniu.domain}")
//    private String domain;
//
//    public String upload(MultipartFile file) throws IOException {
//        log.info("AccessKey: {}, Bucket: {}, Domain: {}",
//            accessKey != null ? "******" + accessKey.substring(Math.max(0, accessKey.length() - 4)) : "null",
//            bucket, domain);
//
//        // 构造一个带指定 Region 对象的配置类
//        Configuration cfg = new Configuration(Region.autoRegion());
//        // ...其他参数参考类注释
//        UploadManager uploadManager = new UploadManager(cfg);
//
//        // 默认不指定key的情况下，以文件内容的hash值作为文件名
//        String suffix = FileUploadUtils.getExtension(file);
//        String key = IdUtils.simpleUUID() + "." + suffix;
//
//        Auth auth = Auth.create(accessKey, secretKey);
//        String upToken = auth.uploadToken(bucket);
//
//        try {
//            Response response = uploadManager.put(file.getInputStream(), key, upToken, null, null);
//            // 解析上传成功的结果
//            // DefaultPutRet putRet = new Gson().fromJson(response.bodyString(), DefaultPutRet.class);
//            // 返回完整URL，但不带签名（存入数据库）
//            String finalDomain = domain;
//            if (!finalDomain.startsWith("http")) {
//                finalDomain = "http://" + finalDomain;
//            }
//            // 确保存入的URL格式统一
//            return finalDomain + "/" + key;
//        } catch (QiniuException ex) {
//            log.error("七牛云上传失败", ex);
//            Response r = ex.response;
//            if (r != null) {
//                log.error("Response: {}", r.toString());
//                try {
//                    log.error("Body: {}", r.bodyString());
//                } catch (QiniuException ex2) {
//                    // ignore
//                }
//            }
//            throw new IOException("Upload to Qiniu failed: " + ex.getMessage());
//        } catch (Exception e) {
//            log.error("七牛云上传发生未知错误", e);
//            throw new IOException("Upload failed", e);
//        }
//    }
//
//    /**
//     * 获取私有空间文件的下载链接（带签名）
//     * @param fileKeyOrUrl 文件key或完整URL
//     * @return 带签名的下载链接
//     */
//    public String getPrivateUrl(String fileKeyOrUrl) {
//        if (fileKeyOrUrl == null || fileKeyOrUrl.isEmpty()) {
//            return "";
//        }
//
//        try {
//            // 简单判断是否是七牛链接（包含域名）
//            // 忽略http/https前缀进行比较
//            String checkDomain = domain;
//            if (checkDomain.startsWith("http://")) checkDomain = checkDomain.substring(7);
//            if (checkDomain.startsWith("https://")) checkDomain = checkDomain.substring(8);
//
//            if (domain != null && fileKeyOrUrl.contains(checkDomain)) {
//                 Auth auth = Auth.create(accessKey, secretKey);
//                 // 默认3600秒过期
//                 return auth.privateDownloadUrl(fileKeyOrUrl, 3600);
//            }
//        } catch (Exception e) {
//            log.error("生成七牛下载链接失败", e);
//            return fileKeyOrUrl;
//        }
//        return fileKeyOrUrl;
//    }
//}
