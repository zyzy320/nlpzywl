package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ResumeParseEvaluationServiceTest {
    private static final byte[] RESUME_CONTENT = "test resume".getBytes(StandardCharsets.UTF_8);

    @Test
    void exportsOriginalResumeFromGbkNamedZipAsValidUtf8Zip() throws Exception {
        byte[] sourceZip = zipWithEntry("张三简历.pdf", RESUME_CONTENT, Charset.forName("GBK"));
        MockMultipartFile rawFile = new MockMultipartFile("rawFile", "resumes.zip", "application/zip", sourceZip);
        MockMultipartFile goldFile = new MockMultipartFile("goldFile", "gold.json", "application/json", "{}".getBytes(StandardCharsets.UTF_8));
        ResumeParseEvaluationService service = new ResumeParseEvaluationService(null, new ObjectMapper(), null) {
            @Override
            public Map<String, Object> evaluationByTaskId(Long taskId) {
                Map<String, Object> evaluation = new LinkedHashMap<>();
                evaluation.put("taskId", taskId);
                evaluation.put("algorithmVersion", "test");
                evaluation.put("results", List.of(sampleRow("张三简历.pdf")));
                return evaluation;
            }
        };

        byte[] acceptancePackage = service.buildAcceptancePackage(rawFile, goldFile, 7L);

        boolean originalFound = false;
        boolean parsedSummaryFound = false;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(acceptancePackage), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("original/张三简历.pdf".equals(entry.getName())) {
                    originalFound = true;
                    assertArrayEquals(RESUME_CONTENT, zip.readAllBytes());
                }
                if ("parsed/parsed.json".equals(entry.getName())) {
                    parsedSummaryFound = true;
                    String json = new String(zip.readAllBytes(), StandardCharsets.UTF_8);
                    assertTrue(json.contains("张三简历.pdf"));
                    assertTrue(json.contains("\"简历名称\""));
                    assertTrue(json.contains("\"学历\""));
                    assertTrue(json.contains("\"工作年限\""));
                    assertTrue(json.contains("\"几家公司\""));
                    assertTrue(json.contains("\"技能\""));
                    assertTrue(json.contains("\"file_name\""));
                }
            }
        }
        assertTrue(originalFound, "验收包应包含中文文件名的原始简历");
        assertTrue(parsedSummaryFound, "验收包应包含 parsed/parsed.json 汇总文件");
    }

    private byte[] zipWithEntry(String name, byte[] content, Charset charset) throws Exception {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream();
                ZipOutputStream zip = new ZipOutputStream(output, charset)) {
            zip.putNextEntry(new ZipEntry(name));
            zip.write(content);
            zip.closeEntry();
            zip.finish();
            return output.toByteArray();
        }
    }

    private Map<String, Object> sampleRow(String fileName) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", "张三");
        fields.put("educationLevel", "本科");
        fields.put("major", "计算机");
        fields.put("workYears", 3);
        fields.put("workExperienceCount", 2);
        fields.put("skills", List.of("Java", "Spring Boot"));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("fileName", fileName);
        row.put("status", "SUCCESS");
        row.put("fields", fields);
        row.put("passed", true);
        row.put("fieldAccuracy", 1.0D);
        row.put("errorCount", 0);
        row.put("errors", List.of());
        return row;
    }
}
