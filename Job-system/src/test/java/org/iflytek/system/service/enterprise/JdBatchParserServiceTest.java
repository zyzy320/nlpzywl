package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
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
            assertEquals(2, sheet.getPhysicalNumberOfRows());
            Row header = sheet.getRow(0);
            assertEquals("sample_id", header.getCell(0).getStringCellValue());
            assertEquals("动词+技能", header.getCell(5).getStringCellValue());
            assertEquals(6, header.getLastCellNum());
            Row result = sheet.getRow(1);
            assertEquals("JD0001", result.getCell(0).getStringCellValue());
            assertEquals("Java开发工程师", result.getCell(1).getStringCellValue());
            assertEquals("本科", result.getCell(2).getStringCellValue());
            assertEquals("计算机；软件工程", result.getCell(3).getStringCellValue());
            assertEquals("3-5年", result.getCell(4).getStringCellValue());
            assertTrue(result.getCell(5).getStringCellValue().contains("熟悉Java"));
            assertTrue(result.getCell(5).getStringCellValue().contains("熟悉Spring Boot"));
            assertTrue(result.getCell(5).getStringCellValue().contains("了解Git"));
        }
    }

    @Test
    void buildsReadableAcceptanceZipWithExactlyThreeFiles() throws Exception {
        JdBatchParserService service = new JdBatchParserService(new RuleBasedJdParserService());
        MockMultipartFile raw = new MockMultipartFile("rawFile", "原始岗位.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", sourceWorkbook());
        MockMultipartFile gold = new MockMultipartFile("goldFile", "人工标注.json",
                "application/json", "{\"samples\":[]}".getBytes(StandardCharsets.UTF_8));

        byte[] content = service.buildAcceptancePackage(raw, gold);

        assertEquals('P', content[0]);
        assertEquals('K', content[1]);
        Map<String, byte[]> entries = unzip(content);
        assertEquals(3, entries.size());
        assertTrue(entries.containsKey("original/原始岗位.xlsx"));
        assertTrue(entries.containsKey("parsed/JD_extracted_岗位名称学历专业工作年限动词技能.xlsx"));
        assertTrue(entries.containsKey("annotation/人工标注.json"));
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(
                entries.get("parsed/JD_extracted_岗位名称学历专业工作年限动词技能.xlsx")))) {
            assertEquals("动词+技能", workbook.getSheet("JD_extracted").getRow(0).getCell(5).getStringCellValue());
        }
    }

    private Map<String, byte[]> unzip(byte[] content) throws Exception {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(content), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                zip.transferTo(output);
                entries.put(entry.getName(), output.toByteArray());
            }
        }
        return entries;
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
