package org.iflytek.system.service.candidate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Map;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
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

        assertTrue(result.get("skills").contains("熟练掌握Spring Boot"));
        assertTrue(result.get("skills").contains("使用Redis"));
        assertTrue(result.get("skills").contains("了解Docker"));
        assertTrue(result.get("skills").contains("负责JavaScript") || result.get("skills").contains("了解JavaScript"));
        assertTrue(!Arrays.asList(result.get("skills").split("\\n")).contains("Java"));
    }

    @Test
    void analyzesTableBasedDocxAndReturnsAllUploadFields() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            XWPFTable table = document.createTable(10, 1);
            setCell(table, 0, "姓名：王五");
            setCell(table, 1, "邮箱：wangwu@example.com");
            setCell(table, 2, "手机：13900139000");
            setCell(table, 3, "所在城市：广东深圳");
            setCell(table, 4, "求职意向：Java开发工程师");
            setCell(table, 5, "教育经历");
            setCell(table, 6, "华南理工大学 · 软件工程 · 本科");
            setCell(table, 7, "工作经历");
            setCell(table, 8, "2021.07 - 至今 云帆科技有限公司 · Java开发工程师");
            setCell(table, 9, "项目经历\n订单履约平台：负责订单状态流转与接口开发");
            addParagraph(document, "专业技能");
            addParagraph(document, "Java、Spring Boot、MySQL");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "王五简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("王五", result.get("name"));
        assertEquals("wangwu@example.com", result.get("email"));
        assertEquals("13900139000", result.get("phone"));
        assertEquals("广东深圳", result.get("city"));
        assertEquals("Java开发工程师", result.get("jobIntent"));
        assertTrue(result.get("education").contains("华南理工大学"));
        assertEquals("本科", result.get("educationLevel"));
        assertTrue(result.get("work").contains("云帆科技有限公司"));
        assertTrue(result.get("project").contains("订单履约平台"));
        assertTrue(result.get("skills").contains("Spring Boot"));
        assertTrue(result.get("rawText").contains("专业技能"));
    }

    @Test
    void infersSkillsWhenTheResumeUsesAnUnknownSkillHeading() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "技术栈");
            addParagraph(document, "使用 Python、Redis 和 Docker 构建数据处理服务");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "技术栈简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertTrue(result.get("skills").contains("Python"));
        assertTrue(result.get("skills").contains("Redis"));
        assertTrue(result.get("skills").contains("Docker"));
    }

    @Test
    void extractsInlineNameAndJobIntentWithoutAppendingProfileMetadata() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "基本信息  姓名：赵六 | 男 | 28岁");
            addParagraph(document, "意向职位：后端开发工程师 | 工作城市：上海 | 期望薪资：20K");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "赵六简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("赵六", result.get("name"));
        assertEquals("后端开发工程师", result.get("jobIntent"));
    }

    @Test
    void extractsNameFromTopProfileLineWhenNameLabelIsMissing() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "陈七 | 女 | 13900139000 | chenqi@example.com");
            addParagraph(document, "期望岗位：数据分析师");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "陈七简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("陈七", result.get("name"));
        assertEquals("数据分析师", result.get("jobIntent"));
    }

    @Test
    void preservesMaskedNameAndRecognizesJobPostLabel() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "姓    名：徐**    年    龄：22");
            addParagraph(document, "性    别：男    求职岗位：AI 应用开发工程师");
            addParagraph(document, "IT 技能");
            addParagraph(document, "熟悉 Python、LLM、RAG");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "徐天赐简历_20260827220502.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("徐**", result.get("name"));
        assertEquals("AI 应用开发工程师", result.get("jobIntent"));
    }

    @Test
    void infersHeaderJobIntentFromUnlabeledProfileLine() throws Exception
    {
        byte[] documentBytes;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream())
        {
            addParagraph(document, "晁东旭");
            addParagraph(document, "18239306568  2241785539@qq.com  20 岁  男  应届生  全栈开发工程师  共青团员");
            addParagraph(document, "教育背景");
            addParagraph(document, "河南工业大学    人工智能（本科）");
            document.write(output);
            documentBytes = output.toByteArray();
        }

        MockMultipartFile file = new MockMultipartFile("file", "我的简历.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", documentBytes);

        Map<String, String> result = new CandidateResumeAnalysisService().analyze(file);

        assertEquals("晁东旭", result.get("name"));
        assertEquals("全栈开发工程师", result.get("jobIntent"));
        assertEquals("18239306568", result.get("phone"));
        assertEquals("2241785539@qq.com", result.get("email"));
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

    @Test
    void countsElapsedMonthsWithoutInclusiveEndMonth()
    {
        Map<String, String> facts = new CandidateResumeAnalysisService().analyzeWorkFacts(
                "2022.07-2026.09 星河科技有限公司 · Java开发工程师");

        assertEquals("4.17", facts.get("workYears"));
        assertTrue(facts.get("stabilityEvidence").contains("平均任职50个月"));

        Map<String, String> boundary = new CandidateResumeAnalysisService().analyzeWorkFacts(
                "2022.01-2024.06 星河科技有限公司 · Java开发工程师");
        assertEquals("2.42", boundary.get("workYears"));
        assertTrue(boundary.get("stabilityEvidence").contains("平均任职29个月"));
    }

    @Test
    void preservesShortInternshipDuration()
    {
        CandidateResumeAnalysisService service = new CandidateResumeAnalysisService();
        assertEquals("0.5", service.analyzeWorkFacts(
                "2026.01-2026.07 某医疗AI实验室 · 算法实习生").get("workYears"));
        assertEquals("0.33", service.analyzeWorkFacts(
                "2026.01-2026.05 星河科技有限公司 · Java开发工程师").get("workYears"));
    }

    @Test
    void mergesOverlapsButDoesNotCountMonthsBetweenJobs()
    {
        CandidateResumeAnalysisService service = new CandidateResumeAnalysisService();
        Map<String, String> overlapping = service.analyzeWorkFacts(
                "2022.01-2023.01 星河科技有限公司 · Java开发工程师\n"
                        + "2022.06-2023.06 云杉网络有限公司 · Java开发工程师");
        assertEquals("1.42", overlapping.get("workYears"));

        Map<String, String> separated = service.analyzeWorkFacts(
                "2022.01-2023.01 星河科技有限公司 · Java开发工程师\n"
                        + "2023.02-2024.07 云杉网络有限公司 · Java开发工程师");
        assertEquals("2.42", separated.get("workYears"));
    }

    private void addParagraph(XWPFDocument document, String text)
    {
        document.createParagraph().createRun().setText(text);
    }

    private void setCell(XWPFTable table, int row, String text)
    {
        table.getRow(row).getCell(0).setText(text);
    }
}
