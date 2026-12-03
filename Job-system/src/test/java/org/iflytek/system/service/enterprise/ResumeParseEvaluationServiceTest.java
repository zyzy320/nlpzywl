package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;

class ResumeParseEvaluationServiceTest {
    @Test
    void comparesWorkYearsAfterConvertingMonthAnnotations() throws Exception {
        java.lang.reflect.Field definitions = ResumeParseEvaluationService.class.getDeclaredField("FIELDS");
        definitions.setAccessible(true);
        Object workYears = ((List<?>) definitions.get(null)).get(2);
        java.lang.reflect.Method matches = workYears.getClass().getDeclaredMethod(
                "matches", Object.class, com.fasterxml.jackson.databind.JsonNode.class);
        matches.setAccessible(true);
        ObjectMapper json = new ObjectMapper();
        assertEquals(true, matches.invoke(workYears, "0.5", json.valueToTree("6个月")));
        assertEquals(true, matches.invoke(workYears, "0.5", json.valueToTree("7个月")));
        assertEquals(false, matches.invoke(workYears, "1", json.valueToTree("6个月")));
        assertEquals(true, matches.invoke(workYears, "1.5", json.valueToTree("1年6个月")));
        assertEquals(true, matches.invoke(workYears, "4.17", json.valueToTree(4.17)));
        assertEquals(false, matches.invoke(workYears, "4.17", json.valueToTree("4年")));
    }

    @Test
    void exportsResumeEvaluationAsTemplateWorkbook() throws Exception {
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

        byte[] excel = service.buildResultExcel(7L);

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(excel))) {
            Sheet sheet = workbook.getSheet("JD_extracted");
            assertEquals("简历名称", sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("动词+技能", sheet.getRow(0).getCell(9).getStringCellValue());
            assertEquals("解析后", sheet.getRow(1).getCell(9).getStringCellValue());
            assertEquals("人工标注", sheet.getRow(1).getCell(10).getStringCellValue());
            assertEquals("张三简历.pdf", sheet.getRow(2).getCell(0).getStringCellValue());
            assertEquals("本科", sheet.getRow(2).getCell(1).getStringCellValue());
            assertEquals("硕士", sheet.getRow(2).getCell(2).getStringCellValue());
            assertEquals("0.5年", sheet.getRow(2).getCell(5).getStringCellValue());
            assertEquals("2家", sheet.getRow(2).getCell(7).getStringCellValue());
            assertTrue(sheet.getRow(2).getCell(9).getStringCellValue().contains("Java"));
            assertTrue(sheet.getRow(2).getCell(10).getStringCellValue().contains("Python"));
        }
    }

    private Map<String, Object> sampleRow(String fileName) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", "张三");
        fields.put("educationLevel", "本科");
        fields.put("major", "计算机");
        fields.put("workYears", "0.5");
        fields.put("workExperienceCount", 2);
        fields.put("skills", List.of("Java", "Spring Boot"));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("fileName", fileName);
        row.put("status", "SUCCESS");
        row.put("fields", fields);
        row.put("gold", Map.of(
                "education_level", "硕士",
                "major", "软件工程",
                "work_years", 4,
                "work_experience_count", 3,
                "skills", List.of("Python", "MySQL")));
        row.put("passed", true);
        row.put("fieldAccuracy", 1.0D);
        row.put("errorCount", 0);
        row.put("errors", List.of());
        return row;
    }
}
