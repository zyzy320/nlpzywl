package org.iflytek.system.service.candidate;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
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
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.TimelineItem;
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
            "^\\s*(?:求职意向|目标岗位|应聘岗位|期望职位|期望岗位|求职目标)\\s*[:：]?\\s*(.*)$");
    private static final Pattern CITY_LABEL_PATTERN = Pattern.compile(
            "^\\s*(?:所在城市|现居地|居住地|当前城市|城市|地址)\\s*[:：]?\\s*(.{2,80})$");
    private static final Pattern EDUCATION_LEVEL_PATTERN = Pattern.compile(
            "博士研究生|博士|硕士研究生|硕士|本科|学士|大专|专科|高中|中专");
    private static final Pattern SCHOOL_PATTERN = Pattern.compile(
            "[\\p{IsHan}A-Za-z·•]{2,40}(?:大学|学院|学校|研究院|研究所)");
    private static final Pattern LABELED_MAJOR_PATTERN = Pattern.compile(
            "(?:所学专业|专业名称|主修专业|专业|主修)\\s*[:：]?\\s*([\\p{IsHan}A-Za-z0-9+#.\\-]{2,35})");
    private static final Pattern INLINE_MAJOR_PATTERN = Pattern.compile(
            "(?:大学|学院|学校|研究院|研究所)[\\s·|｜]+([\\p{IsHan}A-Za-z0-9+#.\\-]{2,35})(?=[\\s·|｜]+(?:博士|硕士|研究生|本科|学士|大专|专科))");
    private static final Pattern SCHOOL_MAJOR_PATTERN = Pattern.compile(
            "(?:大学|学院|学校|研究院|研究所)[\\s·|｜,，:：-]*([\\p{IsHan}A-Za-z0-9+#.\\-]{2,40}?)(?=[\\s·|｜,，:：-]*(?:博士研究生|博士|硕士研究生|硕士|研究生|本科|学士|大专|专科))");

    private static final List<SectionRule> SECTION_RULES = Arrays.asList(
            new SectionRule("education", Pattern.compile("^(?:教育背景|教育经历|学历信息|学习经历)(?:\\s+(?:EDUCATION(?:\\s+BACKGROUND)?|ACADEMIC\\s+BACKGROUND))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("work", Pattern.compile("^(?:工作经历|工作经验|实习经历|实习经验|工作/实习经历|工作\\s*/\\s*实习经历)(?:\\s+(?:WORK(?:\\s+EXPERIENCE)?|EMPLOYMENT|INTERNSHIP))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("project", Pattern.compile("^(?:项目经历|项目经验|项目实践|科研项目|课程项目)(?:\\s+(?:PROJECT(?:\\s+EXPERIENCE)?|RESEARCH))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("skills", Pattern.compile("^(?:专业技能|个人技能|技能特长|技能清单|技术能力|核心技能)(?:\\s+(?:PROFESSIONAL\\s+SKILLS|SKILLS|TECHNICAL\\s+SKILLS))?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE)),
            new SectionRule("other", Pattern.compile("^(?:个人信息|基本信息|联系方式|求职意向|目标岗位|个人简介|自我评价|自我介绍|获奖经历|荣誉奖项|证书|兴趣爱好|语言能力)(?:\\s+[A-Z][A-Z ]+)?\\s*[:：|｜-]?\\s*(.*)$", Pattern.CASE_INSENSITIVE))
    );

    private final SkillNormalizer skillNormalizer;
    private final CandidateProfileBetaTimelineParser timelineParser;

    public CandidateResumeAnalysisService()
    {
        this(new SkillNormalizer(), new CandidateProfileBetaTimelineParser());
    }

    public CandidateResumeAnalysisService(SkillNormalizer skillNormalizer)
    {
        this(skillNormalizer, new CandidateProfileBetaTimelineParser());
    }

    public CandidateResumeAnalysisService(CandidateProfileBetaTimelineParser timelineParser)
    {
        this(new SkillNormalizer(), timelineParser);
    }

    @Autowired
    public CandidateResumeAnalysisService(SkillNormalizer skillNormalizer,
                                          CandidateProfileBetaTimelineParser timelineParser)
    {
        this.skillNormalizer = skillNormalizer;
        this.timelineParser = timelineParser;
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
        String education = extractSections(lines, Collections.singleton("education"));
        String work = extractSections(lines, Collections.singleton("work"));
        String project = extractSections(lines, Collections.singleton("project"));
        String skillSection = extractSections(lines, Collections.singleton("skills"));
        String jobIntent = findJobIntent(lines);
        String educationEvidence = StringUtils.isNotEmpty(education) ? education : text;
        String workEvidence = StringUtils.isNotEmpty(work) ? work : text;
        String skillEvidence = StringUtils.isNotEmpty(skillSection) ? skillSection : text;
        String skills = mergeExtractedSkills(skillSection, StringUtils.isNotEmpty(skillSection) ? "" : skillEvidence);
        String dictionarySkills = inferSkills(skillEvidence);
        if (StringUtils.isNotEmpty(dictionarySkills)) {
            List<String> mergedSkills = new ArrayList<>();
            if (StringUtils.isNotEmpty(skills)) mergedSkills.addAll(Arrays.asList(skills.split("\\n")));
            mergedSkills.addAll(Arrays.asList(dictionarySkills.split("、")));
            skills = String.join("\n", skillNormalizer.normalizeDistinct(mergedSkills));
        }
        WorkAnalysis workAnalysis = analyzeWork(workEvidence);
        String major = findMajor(educationEvidence);
        if (StringUtils.isEmpty(major) && educationEvidence != text) major = findMajor(text);
        result.put("educationLevel", findFirst(educationEvidence, EDUCATION_LEVEL_PATTERN));
        result.put("major", major);
        result.put("jobIntent", jobIntent);
        result.put("workYears", workAnalysis.workYears);
        result.put("workExperienceCount", String.valueOf(workAnalysis.jobCount));
        result.put("skills", skills);
        return result;
    }

    private String findJobIntent(List<String> lines)
    {
        for (int index = 0; index < lines.size(); index++)
        {
            String line = lines.get(index);
            Matcher matcher = JOB_LABEL_PATTERN.matcher(line);
            if (matcher.matches())
            {
                String value = matcher.group(1) == null ? "" : matcher.group(1).trim();
                if (StringUtils.isNotEmpty(value)) return trimField(value);
                if (index + 1 < lines.size()) return trimField(lines.get(index + 1));
            }
        }
        return "";
    }

    private String trimField(String value)
    {
        if (value == null) return "";
        String normalized = value.trim();
        return normalized.length() > 120 ? normalized.substring(0, 120) : normalized;
    }

    private String mergeExtractedSkills(String skillSection, String evidenceText)
    {
        List<String> declared = splitSkillSection(skillSection);
        declared.addAll(skillNormalizer.extractEvidence(skillSection, "skills", 94)
                .stream().map(SkillEvidence::skill).collect(Collectors.toList()));
        List<String> extracted = skillNormalizer.extractEvidence(evidenceText, "work_or_project", 86)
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

    public Map<String, String> analyzeWorkFacts(String work)
    {
        WorkAnalysis analysis = analyzeWork(work);
        Map<String, String> result = new LinkedHashMap<>();
        result.put("workYears", analysis.workYears);
        result.put("workExperienceCount", String.valueOf(analysis.jobCount));
        result.put("stabilityScore", String.valueOf(analysis.stabilityScore));
        result.put("stabilityLevel", analysis.stabilityLevel);
        result.put("stabilityEvidence", analysis.evidence);
        return result;
    }
    private String findMajor(String education)
    {
        if (StringUtils.isEmpty(education)) return "";
        Matcher labeled = LABELED_MAJOR_PATTERN.matcher(education);
        if (labeled.find()) return cleanMajor(labeled.group(1));
        Matcher inline = INLINE_MAJOR_PATTERN.matcher(education.replace('\n', ' '));
        if (inline.find()) return cleanMajor(inline.group(1));
        Matcher schoolMajor = SCHOOL_MAJOR_PATTERN.matcher(education.replace('\n', ' '));
        return schoolMajor.find() ? cleanMajor(schoolMajor.group(1)) : "";
    }

    private String cleanMajor(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        return limit(value.split("(?:\\s{2,}|[|｜,，;；]|学历|学位|本科|硕士|博士)", 2)[0].trim(), 40);
    }

    private WorkAnalysis analyzeWork(String work)
    {
        List<TimelineItem> timeline = timelineParser.parse(work, "当前简历");
        List<WorkPeriod> periods = new ArrayList<>();
        int shortJobs = 0;
        for (TimelineItem item : timeline)
        {
            if (isEducationTimeline(item)) continue;
            YearMonth start = parseYearMonth(item.getStartDate());
            YearMonth end = isCurrent(item.getEndDate()) ? YearMonth.now() : parseYearMonth(item.getEndDate());
            if (start == null || end == null || end.isBefore(start)) continue;
            long months = ChronoUnit.MONTHS.between(start, end) + 1;
            if (months < 12) shortJobs++;
            periods.add(new WorkPeriod(start, end, item.getCompany()));
        }
        if (periods.isEmpty())
        {
            return new WorkAnalysis("0", timeline.size(), 0, "待核验", "未识别到完整任职起止日期，暂不生成稳定性结论");
        }
        periods.sort((left, right) -> left.start.compareTo(right.start));
        long totalMonths = 0;
        int longGaps = 0;
        YearMonth mergedStart = periods.get(0).start;
        YearMonth mergedEnd = periods.get(0).end;
        for (int i = 1; i < periods.size(); i++)
        {
            WorkPeriod next = periods.get(i);
            long gap = ChronoUnit.MONTHS.between(mergedEnd, next.start) - 1;
            if (gap > 6) longGaps++;
            if (!next.start.isAfter(mergedEnd.plusMonths(1)))
            {
                if (next.end.isAfter(mergedEnd)) mergedEnd = next.end;
            }
            else
            {
                totalMonths += ChronoUnit.MONTHS.between(mergedStart, mergedEnd) + 1;
                mergedStart = next.start;
                mergedEnd = next.end;
            }
        }
        totalMonths += ChronoUnit.MONTHS.between(mergedStart, mergedEnd) + 1;
        double years = totalMonths / 12D;
        double averageMonths = periods.stream().mapToLong(period ->
                ChronoUnit.MONTHS.between(period.start, period.end) + 1).average().orElse(0D);
        int score = 75;
        if (averageMonths >= 36) score += 15;
        else if (averageMonths >= 24) score += 8;
        else if (averageMonths < 12) score -= 22;
        else if (averageMonths < 18) score -= 10;
        score -= Math.min(20, shortJobs * 7);
        score -= Math.min(15, longGaps * 5);
        score = Math.max(30, Math.min(95, score));
        String level = score >= 80 ? "稳定" : score >= 60 ? "需核验" : "风险";
        String evidence = "识别" + periods.size() + "段有效任职，累计" + formatYears(years)
                + "年，平均任职" + Math.round(averageMonths) + "个月，短期任职"
                + shortJobs + "段，超过6个月空档" + longGaps + "处";
        long companyCount = periods.stream().map(period -> period.company)
                .filter(StringUtils::isNotEmpty).distinct().count();
        return new WorkAnalysis(formatYears(years), (int) Math.max(companyCount, periods.size()), score, level, evidence);
    }

    private boolean isEducationTimeline(TimelineItem item)
    {
        String company = item.getCompany() == null ? "" : item.getCompany();
        String position = item.getPosition() == null ? "" : item.getPosition();
        return company.matches(".*(?:大学|学院|学校|研究院|研究所)$")
                && position.matches(".*(?:专业|本科|硕士|博士|研究生|学士|大专|专科).*");
    }

    private YearMonth parseYearMonth(String value)
    {
        if (StringUtils.isEmpty(value)) return null;
        Matcher matcher = Pattern.compile("(\\d{4})[./年-](\\d{1,2})").matcher(value);
        if (!matcher.find()) return null;
        try { return YearMonth.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))); }
        catch (Exception ignored) { return null; }
    }

    private boolean isCurrent(String value)
    {
        return "至今".equals(value) || "现在".equals(value) || "今".equals(value);
    }

    private String formatYears(double years)
    {
        if (years <= 0) return "0";
        return String.valueOf(Math.round(years));
    }

    private int countEntries(String value)
    {
        if (StringUtils.isEmpty(value)) return 0;
        return Math.max(1, timelineParser.parse(value, "当前简历").size());
    }

    private int countSkills(String value)
    {
        if (StringUtils.isEmpty(value)) return 0;
        return (int) Arrays.stream(value.split("[,，、;；|\\n]+"))
                .map(String::trim).filter(item -> !item.isEmpty()).distinct().count();
    }

    private String inferSkills(String value)
    {
        if (StringUtils.isEmpty(value)) return "";
        String lower = value.toLowerCase(Locale.ROOT);
        String[] dictionary = {"Java", "Python", "C++", "C#", "JavaScript", "TypeScript", "Go",
                "Spring Boot", "Spring Cloud", "MySQL", "Redis", "MongoDB", "Oracle", "Vue", "React",
                "Docker", "Kubernetes", "Linux", "Git", "Kafka", "Flink", "Spark", "Hadoop", "PyTorch",
                "TensorFlow", "Transformer", "BERT", "GPT", "LLaMA", "CLIP", "LoRA", "模型量化", "Shell",
                "Pandas", "NumPy", "LLM", "RAG", "Agent", "Prompt Engineering", "REST API", "多模态模型API",
                "机器学习", "深度学习", "大模型", "NLP", "计算机视觉", "ROS", "嵌入式",
                "物联网", "数据分析", "SQL", "微服务"};
        Set<String> found = new LinkedHashSet<>();
        for (String skill : dictionary)
        {
            String token = skill.toLowerCase(Locale.ROOT);
            boolean matched = token.matches("[a-z0-9+#. ]+")
                    ? Pattern.compile("(?i)(?<![a-z0-9+#])" + Pattern.quote(token) + "(?![a-z0-9+#])").matcher(lower).find()
                    : lower.contains(token);
            if (matched) found.add(skill);
        }
        return String.join("、", found);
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
                .replaceAll("^[#*•·▶—–_\\s]+|[#*•·▶—–_\\s]+$", "")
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

    private static class WorkPeriod
    {
        private final YearMonth start;
        private final YearMonth end;
        private final String company;
        private WorkPeriod(YearMonth start, YearMonth end, String company)
        {
            this.start = start; this.end = end; this.company = company == null ? "" : company.trim();
        }
    }

    private static class WorkAnalysis
    {
        private final String workYears;
        private final int jobCount;
        private final int stabilityScore;
        private final String stabilityLevel;
        private final String evidence;
        private WorkAnalysis(String workYears, int jobCount, int stabilityScore,
                             String stabilityLevel, String evidence)
        {
            this.workYears = workYears;
            this.jobCount = jobCount;
            this.stabilityScore = stabilityScore;
            this.stabilityLevel = stabilityLevel;
            this.evidence = evidence;
        }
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
