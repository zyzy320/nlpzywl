package org.iflytek.system.service.candidate;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.iflytek.common.utils.StringUtils;
import org.iflytek.system.service.matching.SkillEvidence;
import org.iflytek.system.service.matching.SkillNormalizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 从 PDF、Word 简历中提取正文，并按常见中文简历标题解析结构化字段。
 */
@Service
public class CandidateResumeAnalysisService
{
    private static final int MAX_FIELD_LENGTH = 12000;
    private static final int MAX_PREVIEW_LENGTH = 50000;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "(?i)(?<![A-Z0-9._%+-])[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}(?![A-Z0-9._%+-])");
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "(?<!\\d)(?:(?:\\+?86[-\\s]?)?1[3-9]\\d(?:[-\\s]?\\d){8})(?!\\d)");
    private static final Pattern PHONE_LABEL_PATTERN = Pattern.compile(
            "(?i)^\\s*(?:联系电话|联系方式|手机号码|手机|电话|TEL|MOBILE)\\s*[:：]?\\s*([+()\\d\\s-]{7,24}).*$");
    private static final Pattern NAME_LABEL_PATTERN = Pattern.compile(
            "^\\s*(?:姓名|姓\\s*名)\\s*[:：]?\\s*([\\p{L}·•. ]{2,40}).*$");
    private static final Pattern JOB_LABEL_PATTERN = Pattern.compile(
            "^\\s*(?:求职意向|目标岗位|应聘岗位|期望职位|期望岗位|求职目标)\\s*[:：]?\\s*(.{2,80})$");
    private static final Pattern CITY_LABEL_PATTERN = Pattern.compile(
            "^\\s*(?:所在城市|现居地|居住地|当前城市|城市|地址)\\s*[:：]?\\s*(.{2,80})$");
    private static final Pattern EDUCATION_LEVEL_PATTERN = Pattern.compile(
            "博士研究生|博士|硕士研究生|硕士|本科|大专|专科|高中|中专");

    private static final List<SectionRule> SECTION_RULES = Arrays.asList(
            new SectionRule("education", Pattern.compile("^(?:教育背景|教育经历|学历信息|学习经历)(?:\\s+(?:EDUCATION(?:\\s+BACKGROUND)?|ACADEMIC\\s+BACKGROUND))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("work", Pattern.compile("^(?:工作经历|工作经验|实习经历|实习经验|项目经历|项目经验)(?:\\s+(?:WORK(?:\\s+EXPERIENCE)?|EMPLOYMENT|INTERNSHIP|PROJECT(?:\\s+EXPERIENCE)?))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("skills", Pattern.compile("^(?:专业技能|个人技能|技能特长|技能清单|技术能力|核心技能)(?:\\s+(?:PROFESSIONAL\\s+SKILLS|SKILLS|TECHNICAL\\s+SKILLS))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("other", Pattern.compile("^(?:个人信息|基本信息|联系方式|求职意向|目标岗位|个人简介|自我评价|自我介绍|获奖经历|荣誉奖项|证书|兴趣爱好|语言能力)(?:\\s+[A-Z][A-Z ]+)?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE))
    );

    private final SkillNormalizer skillNormalizer;

    public CandidateResumeAnalysisService()
    {
        this(new SkillNormalizer());
    }

    @Autowired
    public CandidateResumeAnalysisService(SkillNormalizer skillNormalizer)
    {
        this.skillNormalizer = skillNormalizer;
    }

    public Map<String, String> analyze(MultipartFile file) throws Exception
    {
        if (file == null || file.isEmpty())
        {
            throw new IllegalArgumentException("上传的简历文件为空");
        }

        String text = normalizeText(extractText(file));
        if (StringUtils.isEmpty(text))
        {
            throw new IllegalArgumentException("未能从简历中读取到文字内容");
        }

        List<String> lines = Arrays.stream(text.split("\\n"))
                .map(String::trim)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());

        Map<String, String> result = new LinkedHashMap<>();
        result.put("name", findName(lines));
        result.put("jobIntent", cleanLabeledValue(findLabeledValue(lines, JOB_LABEL_PATTERN)));
        result.put("email", findFirst(text, EMAIL_PATTERN));
        result.put("phone", findPhone(lines, text));
        result.put("city", cleanLabeledValue(findLabeledValue(lines, CITY_LABEL_PATTERN)));
        String education = extractSections(lines, Collections.singleton("education"));
        result.put("education", education);
        result.put("educationLevel", findFirst(education, EDUCATION_LEVEL_PATTERN));
        String work = extractSections(lines, Collections.singleton("work"));
        String skillSection = extractSections(lines, Collections.singleton("skills"));
        result.put("work", work);
        result.put("skills", mergeExtractedSkills(skillSection, work));
        result.put("rawText", limit(text, MAX_PREVIEW_LENGTH));
        return result;
    }

    private String mergeExtractedSkills(String skillSection, String work)
    {
        List<String> declared = splitSkillSection(skillSection);
        declared.addAll(skillNormalizer.extractEvidence(skillSection, "skills", 94)
                .stream().map(SkillEvidence::skill).collect(Collectors.toList()));
        List<String> extracted = skillNormalizer.extractEvidence(work, "work_or_project", 86)
                .stream().map(SkillEvidence::skill).collect(Collectors.toList());
        declared.addAll(extracted);
        return String.join("\n", skillNormalizer.normalizeDistinct(declared));
    }

    private List<String> splitSkillSection(String value)
    {
        if (StringUtils.isEmpty(value)) return new ArrayList<>();
        return Arrays.stream(value.split("[,，、|;；\\n]+"))
                .map(item -> item.replaceFirst("^\\s*(?:[-*•·]|\\d+[.、)])\\s*", "").trim())
                .map(item -> item.replaceFirst("^(?:精通|熟练掌握|熟练使用|熟悉|掌握|了解|具备|使用)\\s*", "").trim())
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toList());
    }

    private String extractText(MultipartFile file) throws Exception
    {
        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        switch (extension)
        {
            case "pdf":
                return extractPdf(file);
            case "docx":
                return extractDocx(file);
            case "doc":
                return extractDoc(file);
            case "txt":
                return new String(file.getBytes(), StandardCharsets.UTF_8);
            default:
                throw new IllegalArgumentException("仅支持 PDF、DOC、DOCX 格式的简历");
        }
    }

    private String extractPdf(MultipartFile file) throws Exception
    {
        try (PDDocument document = Loader.loadPDF(file.getBytes()))
        {
            return new PDFTextStripper().getText(document);
        }
    }

    private String extractDocx(MultipartFile file) throws Exception
    {
        StringBuilder text = new StringBuilder();
        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream))
        {
            for (IBodyElement element : document.getBodyElements())
            {
                if (element instanceof XWPFParagraph)
                {
                    appendLine(text, ((XWPFParagraph) element).getText());
                }
                else if (element instanceof XWPFTable)
                {
                    appendTable(text, (XWPFTable) element);
                }
            }
        }
        return text.toString();
    }

    private String extractDoc(MultipartFile file) throws Exception
    {
        try (InputStream inputStream = file.getInputStream();
             HWPFDocument document = new HWPFDocument(inputStream);
             WordExtractor extractor = new WordExtractor(document))
        {
            return extractor.getText();
        }
    }

    private void appendTable(StringBuilder text, XWPFTable table)
    {
        for (XWPFTableRow row : table.getRows())
        {
            List<String> cells = new ArrayList<>();
            for (XWPFTableCell cell : row.getTableCells())
            {
                String cellText = normalizeInline(cell.getText());
                if (StringUtils.isNotEmpty(cellText))
                {
                    cells.add(cellText);
                }
            }
            appendLine(text, String.join("    ", cells));
        }
    }

    private void appendLine(StringBuilder text, String value)
    {
        if (StringUtils.isEmpty(value)) return;
        if (text.length() > 0) text.append('\n');
        text.append(value.trim());
    }

    private String findName(List<String> lines)
    {
        String labeled = cleanName(findLabeledValue(lines, NAME_LABEL_PATTERN));
        if (StringUtils.isNotEmpty(labeled)) return labeled;

        int limit = Math.min(lines.size(), 15);
        for (int i = 0; i < limit; i++)
        {
            String line = lines.get(i).replaceAll("\\s+", "").trim();
            if (line.matches("[\\p{IsHan}·]{2,6}")
                    && !line.matches(".*(?:个人简历|求职简历|简历|个人信息|基本信息|联系方式|求职意向|教育背景|工作经历|专业技能).*$"))
            {
                return line;
            }
        }
        return "";
    }

    private String findPhone(List<String> lines, String text)
    {
        String labeled = findLabeledValue(lines, PHONE_LABEL_PATTERN);
        if (StringUtils.isNotEmpty(labeled))
        {
            Matcher mobile = MOBILE_PATTERN.matcher(labeled);
            return mobile.find() ? normalizePhone(mobile.group()) : normalizePhone(labeled);
        }
        return normalizePhone(findFirst(text, MOBILE_PATTERN));
    }

    private String findLabeledValue(List<String> lines, Pattern pattern)
    {
        for (String line : lines)
        {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches())
            {
                return matcher.group(1).trim();
            }
        }
        return "";
    }

    private String findFirst(String text, Pattern pattern)
    {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group().trim() : "";
    }

    private String extractSections(List<String> lines, Set<String> targetCategories)
    {
        StringBuilder content = new StringBuilder();
        boolean collecting = false;
        for (String line : lines)
        {
            SectionMatch section = matchSection(line);
            if (section != null)
            {
                collecting = targetCategories.contains(section.category);
                if (collecting && StringUtils.isNotEmpty(section.remainder))
                {
                    appendContent(content, section.remainder);
                }
                continue;
            }
            if (collecting)
            {
                appendContent(content, line);
            }
        }
        return limit(content.toString(), MAX_FIELD_LENGTH);
    }

    private SectionMatch matchSection(String line)
    {
        String compact = line.trim()
                .replaceAll("^(?:0?\\d{1,2}[.、\\s-]*)", "")
                .replaceAll("^[#*•·—–_\\s]+|[#*•·—–_\\s]+$", "")
                .replaceAll("^[【\\[（(]\\s*|\\s*[】\\]）)]$", "")
                .trim();
        for (SectionRule rule : SECTION_RULES)
        {
            Matcher matcher = rule.pattern.matcher(compact);
            if (matcher.matches())
            {
                return new SectionMatch(rule.category, matcher.group(1).trim());
            }
        }
        return null;
    }

    private void appendContent(StringBuilder content, String line)
    {
        String value = line.trim();
        if (StringUtils.isEmpty(value)) return;
        if (content.length() > 0) content.append('\n');
        content.append(value);
    }

    private String cleanName(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        return value.split("(?:\\s{2,}|[|｜]|性别|年龄|出生)", 2)[0].trim();
    }

    private String cleanLabeledValue(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        return limit(value.split("(?:\\s{2,}|[|｜])", 2)[0].trim(), 100);
    }

    private String normalizePhone(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        return value.replaceAll("\\s+", "").replaceFirst("^\\+?86-?", "");
    }

    private String normalizeText(String value)
    {
        if (value == null) return "";
        return value.replace('\u00A0', ' ')
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String normalizeInline(String value)
    {
        return value == null ? "" : value.replaceAll("[\\r\\n\\t]+", " ").replaceAll(" {2,}", " ").trim();
    }

    private String limit(String value, int maxLength)
    {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private static class SectionRule
    {
        private final String category;
        private final Pattern pattern;

        private SectionRule(String category, Pattern pattern)
        {
            this.category = category;
            this.pattern = pattern;
        }
    }

    private static class SectionMatch
    {
        private final String category;
        private final String remainder;

        private SectionMatch(String category, String remainder)
        {
            this.category = category;
            this.remainder = remainder;
        }
    }
}
