package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.Map;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class CandidateResumeAnalysisServiceTest
{
    @Test
    void analyzesDocxAndBuildsStructuredResumeFields() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "姓名：张三");
            addParagraph(document, "求职意向：前端开发工程师");
            addParagraph(document, "电子邮箱：zhangsan@example.com");
            addParagraph(document, "联系电话：13800138000");
            addParagraph(document, "所在城市：河南郑州");
            addParagraph(document, "01 教育背景 EDUCATION BACKGROUND");
            addParagraph(document, "北京大学 · 计算机科学与技术 · 本科（2018-2022）");
            addParagraph(document, "— 工作经历 WORK EXPERIENCE —");
            addParagraph(document, "示例科技有限公司 · 前端开发工程师（2022-至今）");
            addParagraph(document, "专业技能 PROFESSIONAL SKILLS");
            addParagraph(document, "Vue、JavaScript、TypeScript");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "张三简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("张三", result.get("name"));
        assertEquals("前端开发工程师", result.get("jobIntent"));
        assertEquals("zhangsan@example.com", result.get("email"));
        assertEquals("13800138000", result.get("phone"));
        assertEquals("河南郑州", result.get("city"));
        assertTrue(result.get("education").contains("北京大学"));
        assertEquals("本科", result.get("educationLevel"));
        assertTrue(!result.get("education").contains("示例科技有限公司"));
        assertTrue(result.get("work").contains("示例科技有限公司"));
        assertTrue(!result.get("work").contains("TypeScript"));
        assertTrue(result.get("skills").contains("TypeScript"));
        assertTrue(result.get("rawText").contains("教育背景"));
    }

    private void addParagraph(XWPFDocument document, String text)
    {
        document.createParagraph().createRun().setText(text);
    }
}
