package org.iflytek.common.utils.file;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.apache.commons.io.FilenameUtils;
import org.iflytek.common.config.MinioConfig;
import org.iflytek.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * MinIO 上传工具。
 */
@Component
public class MinioStorageUtils
{
    private static final DateTimeFormatter DATE_PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    @Autowired
    private MinioConfig minioConfig;

    private MinioClient client()
    {
        checkConfig();
        return MinioClient.builder()
                .endpoint(minioConfig.getEndpoint())
                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                .build();
    }

    public MinioObject upload(MultipartFile file, String bizDir) throws Exception
    {
        String originalName = file.getOriginalFilename();
        String extension = FilenameUtils.getExtension(originalName);
        String objectName = buildObjectName(bizDir, extension);
        String contentType = StringUtils.isNotEmpty(file.getContentType()) ? file.getContentType() : "application/octet-stream";
        try (InputStream inputStream = file.getInputStream())
        {
            putObject(objectName, inputStream, file.getSize(), contentType);
        }
        return new MinioObject(objectName, buildUrl(objectName), originalName, contentType, file.getSize());
    }

    public MinioObject upload(byte[] bytes, String bizDir, String fileName, String contentType) throws Exception
    {
        String extension = FilenameUtils.getExtension(fileName);
        String objectName = buildObjectName(bizDir, extension);
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes))
        {
            putObject(objectName, inputStream, bytes.length, contentType);
        }
        return new MinioObject(objectName, buildUrl(objectName), fileName, contentType, (long) bytes.length);
    }

    private void putObject(String objectName, InputStream inputStream, long size, String contentType) throws Exception
    {
        MinioClient client = client();
        boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(minioConfig.getBucket()).build());
        if (!exists)
        {
            client.makeBucket(MakeBucketArgs.builder().bucket(minioConfig.getBucket()).build());
        }
        client.putObject(PutObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(objectName)
                .stream(inputStream, size, -1)
                .contentType(contentType)
                .build());
    }

    public String presignedGetUrl(String objectName) throws Exception
    {
        if (StringUtils.isEmpty(objectName))
        {
            return "";
        }
        return client().getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Method.GET)
                .bucket(minioConfig.getBucket())
                .object(objectName)
                .expiry(7, TimeUnit.DAYS)
                .build());
    }

    public byte[] readObject(String objectName) throws Exception
    {
        if (StringUtils.isEmpty(objectName))
        {
            return new byte[0];
        }
        try (InputStream inputStream = client().getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(objectName)
                .build()))
        {
            return inputStream.readAllBytes();
        }
    }

    public void delete(String objectName) throws Exception
    {
        if (StringUtils.isEmpty(objectName))
        {
            return;
        }
        client().removeObject(RemoveObjectArgs.builder()
                .bucket(minioConfig.getBucket())
                .object(objectName)
                .build());
    }

    private void checkConfig()
    {
        if (!minioConfig.isEnabled())
        {
            throw new IllegalStateException("MinIO 未启用");
        }
        if (StringUtils.isAnyEmpty(minioConfig.getEndpoint(), minioConfig.getBucket(),
                minioConfig.getAccessKey(), minioConfig.getSecretKey()))
        {
            throw new IllegalStateException("MinIO 配置不完整");
        }
    }

    private String buildObjectName(String bizDir, String extension)
    {
        String safeDir = StringUtils.isNotEmpty(bizDir) ? bizDir.replace("\\", "/").replaceAll("^/+|/+$", "") : "uploads";
        String safeExt = StringUtils.isNotEmpty(extension) ? extension.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "") : "bin";
        return safeDir + "/" + LocalDate.now().format(DATE_PATH) + "/" + UUID.randomUUID().toString().replace("-", "") + "." + safeExt;
    }

    private String buildUrl(String objectName)
    {
        String baseUrl = StringUtils.isNotEmpty(minioConfig.getPublicUrl()) ? minioConfig.getPublicUrl() : minioConfig.getEndpoint();
        return baseUrl.replaceAll("/+$", "") + "/" + minioConfig.getBucket() + "/" + objectName;
    }

    public static class MinioObject
    {
        private final String objectName;
        private final String url;
        private final String originalName;
        private final String contentType;
        private final Long size;

        public MinioObject(String objectName, String url, String originalName, String contentType, Long size)
        {
            this.objectName = objectName;
            this.url = url;
            this.originalName = originalName;
            this.contentType = contentType;
            this.size = size;
        }

        public String getObjectName()
        {
            return objectName;
        }

        public String getUrl()
        {
            return url;
        }

        public String getOriginalName()
        {
            return originalName;
        }

        public String getContentType()
        {
            return contentType;
        }

        public Long getSize()
        {
            return size;
        }
    }
}
