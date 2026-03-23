package org.iflytek.web.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MinioConfigLogger {
    private static final Logger log = LoggerFactory.getLogger(MinioConfigLogger.class);

    @Value("${minio.endpoint:}")
    private String endpoint;

    @Value("${minio.bucketName:}")
    private String bucket;

    @Value("${minio.accessKey:}")
    private String accessKey;

    @PostConstruct
    public void print() {
        String akMasked = mask(accessKey);
        log.info("MinIO config: endpoint={}, bucket={}, accessKey={}", endpoint, bucket, akMasked);
        if (isEmpty(accessKey)) {
            log.warn("MinIO accessKey is empty. Check environment variables MINIO_ACCESS_KEY or application.yml");
        }
    }

    private String mask(String v) {
        if (v == null || v.isEmpty()) return "(empty)";
        return v.length() > 4 ? "***" + v.substring(v.length() - 4) : "***";
    }

    private boolean isEmpty(String v) {
        return v == null || v.isEmpty();
    }
}
