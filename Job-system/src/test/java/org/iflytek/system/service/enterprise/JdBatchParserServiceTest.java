package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class JdBatchParserServiceTest {
    @Test
    void parsesTenColumnSourceIntoSixColumnActionSkillWorkbookWithoutPython() throws Exception {
        JdBatchParserService service = new JdBatchParserService(new RuleBasedJdParserService());
        MockMultipartFile file = new MockMultipartFile("rawFile", "raw.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", sourceWorkbook());

        JdBatchParserService.ParseResult parsed = service.parse(file);

        assertEquals(1, parsed.count());
        assertEquals(JdBatchParserService.VERSION, parsed.version());
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(parsed.excelBytes()))) {
            Sheet sheet = workbook.getSheet("JD_extracted");
            assertEquals(3, sheet.getPhysicalNumberOfRows());
            Row header = sheet.getRow(0);
            assertEquals("标号", header.getCell(0).getStringCellValue());
            assertEquals("动词+技能", header.getCell(9).getStringCellValue());
            assertEquals("解析后", sheet.getRow(1).getCell(9).getStringCellValue());
            assertEquals("人工标注", sheet.getRow(1).getCell(10).getStringCellValue());
            Row result = sheet.getRow(2);
            assertEquals("JD0001", result.getCell(0).getStringCellValue());
            assertEquals("Java开发工程师", result.getCell(1).getStringCellValue());
            assertEquals("本科", result.getCell(3).getStringCellValue());
            assertEquals("计算机；软件工程", result.getCell(5).getStringCellValue());
            assertEquals("3-5年", result.getCell(7).getStringCellValue());
            assertTrue(result.getCell(9).getStringCellValue().contains("熟悉Java"));
            assertTrue(result.getCell(9).getStringCellValue().contains("熟悉Spring Boot"));
            assertTrue(result.getCell(9).getStringCellValue().contains("了解Git"));
        }
    }

    @Test
    void writesGoldAnnotationsBesideParsedValues() throws Exception {
        JdBatchParserService service = new JdBatchParserService(new RuleBasedJdParserService());
        MockMultipartFile raw = new MockMultipartFile("rawFile", "raw.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", sourceWorkbook());
        String json = "[{\"sample_id\":\"JD0001\",\"岗位名称\":\"人工岗位名\",\"学历\":\"硕士\","
                + "\"专业\":\"计算机科学\",\"工作年限\":\"4年以上\",\"动词+技能\":\"精通Java；熟悉Spring Boot\"}]";
        MockMultipartFile gold = new MockMultipartFile("goldFile", "gold.json", "application/json", json.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        JdBatchParserService.ParseResult parsed = service.parse(raw, gold);

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(parsed.excelBytes()))) {
            Row result = workbook.getSheet("JD_extracted").getRow(2);
            assertEquals("人工岗位名", result.getCell(2).getStringCellValue());
            assertEquals("硕士", result.getCell(4).getStringCellValue());
            assertEquals("计算机科学", result.getCell(6).getStringCellValue());
            assertEquals("4年以上", result.getCell(8).getStringCellValue());
            assertEquals("精通Java；熟悉Spring Boot", result.getCell(10).getStringCellValue());
        }
    }

    private byte[] sourceWorkbook() throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("原始岗位");
            Row header = sheet.createRow(0);
            String[] headers = { "sample_id", "dataset_split", "job_category", "job_title",
                    "job_location", "source_type", "source_name", "source_url", "original_id", "positionDetail" };
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("JD0001");
            row.createCell(1).setCellValue("all");
            row.createCell(2).setCellValue("软件开发");
            row.createCell(3).setCellValue("Java开发工程师");
            row.createCell(4).setCellValue("上海");
            row.createCell(5).setCellValue("招聘网站");
            row.createCell(6).setCellValue("测试来源");
            row.createCell(7).setCellValue("https://example.test/jobs/1");
            row.createCell(8).setCellValue("SOURCE-1");
            row.createCell(9).setCellValue("本科及以上学历，计算机、软件工程相关专业，3-5年经验，熟悉Java和Spring Boot，Git版本管理。");
            workbook.write(output);
            return output.toByteArray();
        }
    }
}
