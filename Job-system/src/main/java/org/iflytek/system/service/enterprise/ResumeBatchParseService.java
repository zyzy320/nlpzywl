package org.iflytek.system.service.enterprise;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.service.candidate.CandidateResumeAnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeBatchParseService {
    private static final long MAX_ZIP_SIZE = 100L * 1024 * 1024;
    private static final long MAX_ENTRY_SIZE = 20L * 1024 * 1024;
    private static final long MAX_TOTAL_SIZE = 200L * 1024 * 1024;
    private static final int MAX_RESUMES = 200;
    private static final Set<String> SUPPORTED = Set.of("pdf", "doc", "docx");
    private final CandidateResumeAnalysisService analysisService;

    public ResumeBatchParseService(CandidateResumeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    public Map<String, Object> parse(MultipartFile zipFile) {
        validateZip(zipFile);
        try {
            return parseEntries(zipFile, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().toLowerCase(Locale.ROOT).contains("malformed input")) throw e;
            return parseEntries(zipFile, Charset.forName("GB18030"));
        }
    }

    private Map<String, Object> parseEntries(MultipartFile zipFile, Charset charset) {
        List<Map<String, Object>> results = new ArrayList<>();
        int ignored = 0;
        long totalBytes = 0;
        try (ZipInputStream zip = new ZipInputStream(zipFile.getInputStream(), charset)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String safeName = safeEntryName(entry.getName());
                String extension = extension(safeName);
                if (!SUPPORTED.contains(extension)) { ignored++; continue; }
                if (results.size() >= MAX_RESUMES) throw new ServiceException("ZIP内简历不能超过" + MAX_RESUMES + "份");
                byte[] bytes = readEntry(zip, MAX_ENTRY_SIZE);
                totalBytes += bytes.length;
                if (totalBytes > MAX_TOTAL_SIZE) throw new ServiceException("ZIP解压后的简历总大小不能超过200MB");
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("fileName", safeName);
                row.put("size", bytes.length);
                long started = System.currentTimeMillis();
                try {
                    row.put("fields", analysisService.analyze(new MemoryMultipartFile(safeName, bytes)));
                    row.put("status", "SUCCESS");
                    row.put("message", "解析成功");
                } catch (Exception e) {
                    row.put("fields", Map.of());
                    row.put("status", "FAILED");
                    row.put("message", shortMessage(e));
                }
                row.put("durationMs", System.currentTimeMillis() - started);
                results.add(row);
            }
        } catch (ServiceException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("ZIP读取失败：" + shortMessage(e));
        }
        if (results.isEmpty()) throw new ServiceException("ZIP内没有PDF、DOC或DOCX简历");
        int success = (int) results.stream().filter(row -> "SUCCESS".equals(row.get("status"))).count();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("total", results.size());
        response.put("success", success);
        response.put("failed", results.size() - success);
        response.put("ignored", ignored);
        response.put("results", results);
        return response;
    }

    private void validateZip(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ServiceException("请选择简历ZIP压缩包");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".zip")) throw new ServiceException("批量简历必须上传ZIP文件");
        if (file.getSize() > MAX_ZIP_SIZE) throw new ServiceException("ZIP文件不能超过100MB");
    }

    private String safeEntryName(String name) {
        String normalized = name == null ? "" : name.replace('\\', '/');
        if (normalized.isBlank() || normalized.startsWith("/") || normalized.contains("../") || normalized.contains(":/")) {
            throw new ServiceException("ZIP包含不安全路径");
        }
        String fileName = normalized.substring(normalized.lastIndexOf('/') + 1).trim();
        if (fileName.isBlank()) throw new ServiceException("ZIP包含无效文件名");
        return fileName;
    }

    private byte[] readEntry(InputStream input, long limit) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int read; long total = 0;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > limit) throw new ServiceException("单份简历解压后不能超过20MB");
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private String extension(String name) {
        int index = name.lastIndexOf('.');
        return index < 0 ? "" : name.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private String shortMessage(Exception e) {
        String value = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return value.length() > 500 ? value.substring(0, 500) : value;
    }

    private static class MemoryMultipartFile implements MultipartFile {
        private final String name; private final byte[] bytes;
        MemoryMultipartFile(String name, byte[] bytes) { this.name = name; this.bytes = bytes; }
        public String getName() { return "file"; }
        public String getOriginalFilename() { return name; }
        public String getContentType() { return null; }
        public boolean isEmpty() { return bytes.length == 0; }
        public long getSize() { return bytes.length; }
        public byte[] getBytes() { return bytes; }
        public InputStream getInputStream() { return new ByteArrayInputStream(bytes); }
        public void transferTo(java.io.File dest) throws java.io.IOException { java.nio.file.Files.write(dest.toPath(), bytes); }
    }
}
