package org.iflytek.common.utils.file;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.common.utils.uuid.IdUtils;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;

@Component
public class MinioUtils {
    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.accessKey}")
    private String accessKey;

    @Value("${minio.secretKey}")
    private String secretKey;

    @Value("${minio.bucketName}")
    private String bucketName;

    private MinioClient createMinioClient() {
        return MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
    }

    public String upload(MultipartFile file) throws Exception {
        String ext = FileUploadUtils.getExtension(file);
        String objectName = org.iflytek.common.utils.DateUtils.datePath() + "/" + IdUtils.fastSimpleUUID() + "." + ext;
        try (InputStream is = file.getInputStream()) {
            createMinioClient().putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
        }
        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        return base + "/" + bucketName + "/" + objectName;
    }

    public String getPrivateUrl(String fileKeyOrUrl) {
        if (StringUtils.isEmpty(fileKeyOrUrl)) {
            return "";
        }
        try {
            String hostA = normalizeHost(endpoint);
            String objectName = null;
            String bucket = bucketName;
            if (fileKeyOrUrl.contains("://")) {
                URI u = URI.create(fileKeyOrUrl);
                String hostB = normalizeHost(u.getScheme() + "://" + u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : ""));
                if (!hostA.equals(hostB)) {
                    return fileKeyOrUrl;
                }
                String p = u.getPath();
                if (p.startsWith("/")) p = p.substring(1);
                if (p.startsWith(bucketName + "/")) {
                    objectName = p.substring((bucketName + "/").length());
                } else {
                    objectName = p;
                }
            } else {
                objectName = fileKeyOrUrl;
            }
            if (objectName == null || objectName.isEmpty()) {
                return fileKeyOrUrl;
            }
            String url = createMinioClient().getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(objectName)
                            .expiry((int) Duration.ofHours(1).getSeconds())
                            .build()
            );
            return url;
        } catch (Exception e) {
            return fileKeyOrUrl;
        }
    }

    private String normalizeHost(String url) {
        URI u = URI.create(url);
        String scheme = u.getScheme() == null ? "http" : u.getScheme();
        int port = u.getPort();
        String p = port > 0 ? ":" + port : "";
        return scheme + "://" + u.getHost() + p;
    }
}
