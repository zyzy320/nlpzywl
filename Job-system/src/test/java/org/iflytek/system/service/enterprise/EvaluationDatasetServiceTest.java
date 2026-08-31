package org.iflytek.system.service.enterprise;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class EvaluationDatasetServiceTest {
    @Test
    void acceptsExportTemplateWithNumberHeaderAndTwoHeaderRows() throws Exception {
        EvaluationDatasetService service = new EvaluationDatasetService(null, new ObjectMapper());
        MockMultipartFile gold = new MockMultipartFile("goldFile", "gold.json", "application/json",
                goldJson().getBytes(StandardCharsets.UTF_8));

        EvaluationDatasetService.DatasetContent content = service.readParsedAndValidate(parsedWorkbook(), gold);

        assertEquals(100, content.samples.size());
        assertEquals("JD0001", content.samples.get(0).sampleId);
        assertEquals("Java工程师1", content.samples.get(0).jobTitle);
        assertEquals("本科", content.samples.get(0).education);
        assertEquals("熟悉Java", content.samples.get(0).actionSkills);
    }

    private byte[] parsedWorkbook() throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("JD_extracted");
            Row top = sheet.createRow(0);
            String[] headers = {"标号", "岗位名称", "", "学历", "", "专业", "", "工作年限", "", "动词+技能", ""};
            for (int i = 0; i < headers.length; i++) top.createCell(i).setCellValue(headers[i]);
            Row sub = sheet.createRow(1);
            for (int column : new int[] {1, 3, 5, 7, 9}) {
                sub.createCell(column).setCellValue("解析后");
                sub.createCell(column + 1).setCellValue("人工标注");
            }
            for (int i = 1; i <= 100; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(String.format("JD%04d", i));
                row.createCell(1).setCellValue("Java工程师" + i);
                row.createCell(3).setCellValue("本科");
                row.createCell(5).setCellValue("计算机");
                row.createCell(7).setCellValue("3年");
                row.createCell(9).setCellValue("熟悉Java");
            }
            workbook.write(output);
            return output.toByteArray();
        }
    }

    private String goldJson() {
        StringBuilder json = new StringBuilder("{\"samples\":[");
        for (int i = 1; i <= 100; i++) {
            if (i > 1) json.append(',');
            json.append("{\"sample_id\":\"").append(String.format("JD%04d", i))
                    .append("\",\"gold\":{}}");
        }
        return json.append("]}").toString();
    }
}
