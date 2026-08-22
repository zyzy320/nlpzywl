package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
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
            addParagraph(document, "示例科技有限公司 · 前端开发工程师（2022.07 - 至今）");
            addParagraph(document, "项目经历 PROJECT EXPERIENCE");
            addParagraph(document, "2023.01 - 2023.08 招聘数据平台项目");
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

        Map<String, String> result = new CandidateResumeAnalysisService(new CandidateProfileBetaTimelineParser()).analyze(file);

        assertEquals("张三", result.get("name"));
        assertEquals("前端开发工程师", result.get("jobIntent"));
        assertEquals("zhangsan@example.com", result.get("email"));
        assertEquals("13800138000", result.get("phone"));
        assertEquals("河南郑州", result.get("city"));
        assertTrue(result.get("education").contains("北京大学"));
        assertEquals("本科", result.get("educationLevel"));
        assertEquals("北京大学", result.get("school"));
        assertEquals("计算机科学与技术", result.get("major"));
        assertTrue(!result.get("education").contains("示例科技有限公司"));
        assertTrue(result.get("work").contains("示例科技有限公司"));
        assertTrue(result.get("project").contains("招聘数据平台项目"));
        assertTrue(Double.parseDouble(result.get("workYears")) > 2D);
        assertTrue(Integer.parseInt(result.get("stabilityScore")) > 0);
        assertTrue(result.get("stabilityEvidence").contains("有效任职"));
        assertTrue(!result.get("work").contains("TypeScript"));
        assertTrue(result.get("skills").contains("TypeScript"));
        assertTrue(result.get("rawText").contains("教育背景"));
    }

    @Test
    void supplementsSkillsFromWorkEvidenceWithoutJavaJavascriptFalsePositive() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "姓名：李四");
            addParagraph(document, "工作经历");
            addParagraph(document, "使用 Redis 设计缓存，基于 Docker 完成部署，并负责 JavaScript 页面开发");
            addParagraph(document, "专业技能");
            addParagraph(document, "熟练掌握 SpringBoot");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "李四简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertTrue(result.get("skills").contains("Spring Boot"));
        assertTrue(!result.get("skills").contains("熟练掌握"));
        assertTrue(result.get("skills").contains("Redis"));
        assertTrue(result.get("skills").contains("Docker"));
        assertTrue(result.get("skills").contains("JavaScript"));
        assertTrue(!Arrays.asList(result.get("skills").split("\\n")).contains("Java"));
    }

    @Test
    void recognizesYearOnlyCurrentWorkRange()
    {
        Map<String, String> facts = new CandidateResumeAnalysisService().analyzeWorkFacts(
                "网易（杭州） · 高级Java开发工程师（2021-至今）\n"
                        + "负责电商核心交易链路的重构与优化。");

        assertEquals("1", facts.get("workExperienceCount"));
        assertEquals("0", facts.get("jobChangeCount"));
        assertTrue(Double.parseDouble(facts.get("workYears")) > 4D);
        assertTrue(Integer.parseInt(facts.get("stabilityScore")) > 0);
        assertTrue(facts.get("stabilityEvidence").contains("有效任职"));
    }

    @Test
    void countsCompanyChangesAndIgnoresInternalPositionChanges()
    {
        Map<String, String> facts = new CandidateResumeAnalysisService().analyzeWorkFacts(
                "2020.01-2021.06 星河科技有限公司 · Java开发工程师\n"
                        + "2021.07-2022.12 星河科技 · 高级Java开发工程师\n"
                        + "2023.01-至今 云杉网络有限公司 · 架构师");

        assertEquals("1", facts.get("jobChangeCount"));
    }

    private void addParagraph(XWPFDocument document, String text)
    {
        document.createParagraph().createRun().setText(text);
    }
}
