package org.iflytek.system.service.candidate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.BasicInfo;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.CertificationItem;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.EducationItem;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.EvidenceItem;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.GraphSkill;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Metrics;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Overview;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.ResumeOption;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillEvidence;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillItem;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.SkillPage;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.TimelineItem;
import org.iflytek.system.domain.vo.profilebeta.ProfileScope;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 测试版个人画像的只读聚合服务。
 */
@Service
public class CandidateProfileBetaService
{
    @Autowired private CandidateResumeMapper resumeMapper;
    @Autowired private CandidateProfileBetaTimelineParser timelineParser;
    @Autowired private ObjectMapper objectMapper;

    public Overview overview(Long userId, ProfileScope scope, Long resumeId)
    {
        ProfileContext context = context(userId, scope, resumeId);
        List<AggregatedSkill> skills = aggregateSkills(context.resumes);
        Overview result = new Overview();
        result.setScope(scope);
        result.setSelectedResumeId(scope == ProfileScope.SINGLE ? context.baseResume.getId() : null);
        result.setResumeCount(context.resumes.size());
        result.setUpdatedAt(context.resumes.stream().map(CandidateResume::getUpdatedAt)
            .filter(java.util.Objects::nonNull).max(Date::compareTo).orElse(null));
        result.setPrimaryTarget(parseArray(context.baseResume.getTargetPositions()).stream().findFirst().orElse(""));
        result.setResumeOptions(context.allResumes.stream().map(this::resumeOption).collect(Collectors.toList()));

        BasicInfo basicInfo = new BasicInfo();
        basicInfo.setRealName(firstValue(context.resumes, CandidateResume::getRealName));
        basicInfo.setPhone(firstValue(context.resumes, CandidateResume::getPhone));
        basicInfo.setEmail(firstValue(context.resumes, CandidateResume::getEmail));
        basicInfo.setCity(firstValue(context.resumes, CandidateResume::getCity));
        basicInfo.setWorkYears(calculatedWorkYears(context.resumes));

        List<TimelineItem> timeline = aggregateTimeline(context.resumes);
        basicInfo.setEmploymentStatus(employmentStatus(timeline));
        result.setBasicInfo(basicInfo);

        Metrics metrics = new Metrics();
        metrics.setWorkYears(calculatedWorkYears(context.resumes));
        metrics.setExperienceCount((int) timeline.stream().filter(item -> !"PROJECT".equals(item.getEntryType())).count());
        metrics.setProjectCount(projectCount(context.resumes));
        result.setMetrics(metrics);
        result.setTimeline(timeline);
        result.setEducation(education(context.resumes));
        result.setCertifications(certifications(context.resumes));
        result.setGraphSkills(skills.stream().map(this::graphSkill).collect(Collectors.toList()));
        return result;
    }

    public SkillPage skills(Long userId, ProfileScope scope, Long resumeId,
        String category, int pageNum, int pageSize)
    {
        ProfileContext context = context(userId, scope, resumeId);
        List<AggregatedSkill> allSkills = aggregateSkills(context.resumes);
        List<String> categories = new ArrayList<>();
        categories.add("全部");
        allSkills.stream().map(skill -> skill.category).distinct().forEach(categories::add);

        List<AggregatedSkill> filtered = category == null || category.isBlank() || "全部".equals(category)
            ? allSkills : allSkills.stream().filter(skill -> category.equals(skill.category)).collect(Collectors.toList());
        int safeSize = Arrays.asList(5, 10, 20).contains(pageSize) ? pageSize : 5;
        int pageCount = Math.max(1, (int) Math.ceil((double) filtered.size() / safeSize));
        int safePage = Math.max(1, Math.min(pageNum, pageCount));
        int from = Math.min((safePage - 1) * safeSize, filtered.size());
        int to = Math.min(from + safeSize, filtered.size());

        SkillPage result = new SkillPage();
        result.setCategories(categories);
        result.setTotal(filtered.size());
        result.setPageNum(safePage);
        result.setPageSize(safeSize);
        result.setRows(filtered.subList(from, to).stream()
            .map(skill -> skillItem(skill, context.resumes.size())).collect(Collectors.toList()));
        return result;
    }

    public SkillEvidence evidence(Long userId, ProfileScope scope, Long resumeId, String skillKey)
    {
        if (skillKey == null || skillKey.isBlank()) throw new IllegalArgumentException("缺少技能标识");
        ProfileContext context = context(userId, scope, resumeId);
        AggregatedSkill skill = aggregateSkills(context.resumes).stream()
            .filter(item -> item.key.equals(normalizeSkill(skillKey))).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("当前画像范围内不存在该技能"));

        SkillEvidence result = new SkillEvidence();
        result.setSkillKey(skill.key);
        result.setSkillName(skill.name);
        result.setEvidence(skill.sources.values().stream().map(resume -> {
            EvidenceItem item = new EvidenceItem();
            item.setResumeName(safeResumeName(resume));
            item.setExcerpt(evidenceExcerpt(resume, skill.name));
            return item;
        }).collect(Collectors.toList()));
        return result;
    }

    CandidateResume profileResume(Long userId, ProfileScope scope, Long resumeId)
    {
        ProfileContext context = context(userId, scope, resumeId);
        CandidateResume result = new CandidateResume();
        CandidateResume base = context.baseResume;
        result.setId(base.getId());
        result.setUserId(userId);
        result.setRealName(firstValue(context.resumes, CandidateResume::getRealName));
        result.setPhone(firstValue(context.resumes, CandidateResume::getPhone));
        result.setEmail(firstValue(context.resumes, CandidateResume::getEmail));
        result.setCity(firstValue(context.resumes, CandidateResume::getCity));
        result.setEducation(highestEducation(context.resumes));
        result.setWorkYears(calculatedWorkYears(context.resumes));
        result.setSkills(writeJson(aggregateSkills(context.resumes).stream()
            .map(skill -> skill.name).collect(Collectors.toList())));
        result.setTargetPositions(writeJson(uniqueValues(context.resumes, CandidateResume::getTargetPositions)));
        result.setWorkExperience(joinDistinct(context.resumes, CandidateResume::getWorkExperience));
        result.setProjectExperience(joinDistinct(context.resumes, CandidateResume::getProjectExperience));
        result.setProfessionalSummary(joinDistinct(context.resumes, CandidateResume::getProfessionalSummary));
        return result;
    }

    ProfileContext context(Long userId, ProfileScope scope, Long resumeId)
    {
        List<CandidateResume> all = resumeMapper.selectByUserId(userId);
        if (all == null || all.isEmpty()) throw new IllegalArgumentException("当前账号暂无结构化简历");
        CandidateResume base;
        List<CandidateResume> selected;
        if (scope == ProfileScope.ALL)
        {
            base = all.stream().filter(item -> Boolean.TRUE.equals(item.getIsDefault())).findFirst().orElse(all.get(0));
            selected = all;
        }
        else
        {
            base = resumeId == null
                ? all.stream().filter(item -> Boolean.TRUE.equals(item.getIsDefault())).findFirst().orElse(all.get(0))
                : resumeMapper.selectByIdAndUserId(resumeId, userId);
            if (base == null) throw new IllegalArgumentException("简历不存在或无权访问");
            selected = List.of(base);
        }
        return new ProfileContext(all, selected, base);
    }

    private List<AggregatedSkill> aggregateSkills(List<CandidateResume> resumes)
    {
        Map<String, AggregatedSkill> values = new LinkedHashMap<>();
        for (CandidateResume resume : resumes)
        {
            Set<String> seenInResume = new LinkedHashSet<>();
            for (String rawSkill : parseArray(resume.getSkills()))
            {
                String cleanedName = cleanSkillName(rawSkill);
                if (cleanedName.isEmpty()) continue;
                String key = normalizeSkill(cleanedName);
                if (key.isEmpty() || !seenInResume.add(key)) continue;
                AggregatedSkill skill = values.computeIfAbsent(key,
                    ignored -> new AggregatedSkill(key, cleanedName, classifySkill(cleanedName)));
                skill.sources.put(resume.getId(), resume);
            }
        }
        return values.values().stream()
            .sorted(Comparator.comparingInt((AggregatedSkill skill) -> skill.sources.size()).reversed()
                .thenComparing(skill -> skill.name, String.CASE_INSENSITIVE_ORDER))
            .collect(Collectors.toList());
    }

    private List<TimelineItem> aggregateTimeline(List<CandidateResume> resumes)
    {
        Map<String, TimelineItem> values = new LinkedHashMap<>();
        for (CandidateResume resume : resumes)
        {
            for (TimelineItem item : timelineParser.parse(resume.getWorkExperience(), safeResumeName(resume)))
            {
                item.setEntryType(isProjectEntry(item) ? "PROJECT" : "WORK");
                mergeTimelineItem(values, item);
            }
            for (TimelineItem item : timelineParser.parse(resume.getProjectExperience(), safeResumeName(resume)))
            {
                item.setEntryType("PROJECT");
                mergeTimelineItem(values, item);
            }
        }
        return values.values().stream()
            .sorted(Comparator.comparing((TimelineItem item) -> safe(item.getStartDate()), Comparator.reverseOrder()))
            .collect(Collectors.toList());
    }

    private void mergeTimelineItem(Map<String, TimelineItem> values, TimelineItem item)
    {
        String key = normalizeText(String.join("|", safe(item.getEntryType()), safe(item.getStartDate()),
            safe(item.getEndDate()), safe(item.getCompany()), safe(item.getPosition())));
        if (key.replace("|", "").isBlank()) key = normalizeText(item.getEntryType() + safe(item.getDescription()));
        TimelineItem existing = values.get(key);
        if (existing == null)
        {
            values.put(key, item);
            return;
        }
        item.getSourceResumeNames().forEach(name -> {
            if (!existing.getSourceResumeNames().contains(name)) existing.getSourceResumeNames().add(name);
        });
        if (safe(existing.getDescription()).length() < safe(item.getDescription()).length())
        {
            existing.setDescription(item.getDescription());
        }
    }

    private String employmentStatus(List<TimelineItem> timeline)
    {
        List<TimelineItem> workItems = timeline.stream()
            .filter(item -> !"PROJECT".equals(item.getEntryType()))
            .collect(Collectors.toList());
        if (workItems.isEmpty()) return "求职中";
        boolean currentlyEmployed = workItems.stream().anyMatch(item -> {
            String endDate = safe(item.getEndDate()).trim();
            return "至今".equals(endDate) || "现在".equals(endDate) || "今".equals(endDate);
        });
        return currentlyEmployed ? "在职" : "离职";
    }

    private List<EducationItem> education(List<CandidateResume> resumes)
    {
        Map<String, EducationItem> values = new LinkedHashMap<>();
        for (CandidateResume resume : resumes)
        {
            String detail = safe(resume.getEducationExperience()).trim();
            if (detail.isEmpty()) detail = safe(resume.getEducation()).trim();
            if (detail.isEmpty()) continue;
            for (String block : detail.split("(?:\\r?\\n){2,}"))
            {
                String normalized = normalizeText(block);
                if (normalized.isEmpty() || values.containsKey(normalized)) continue;
                String[] lines = block.trim().split("\\r?\\n", 2);
                EducationItem item = new EducationItem();
                item.setTitle(lines[0].trim());
                item.setDetail(lines.length > 1 ? lines[1].replace('\n', ' ').trim() : safe(resume.getEducation()));
                values.put(normalized, item);
            }
        }
        return values.values().stream().limit(4).collect(Collectors.toList());
    }

    private List<CertificationItem> certifications(List<CandidateResume> resumes)
    {
        Map<String, CertificationItem> values = new LinkedHashMap<>();
        for (CandidateResume resume : resumes)
        {
            for (Object raw : parseObjects(resume.getCertificates()))
            {
                String name;
                String detail = "来自" + safeResumeName(resume);
                if (raw instanceof Map<?, ?> map)
                {
                    name = safe(map.get("name"));
                    String contentType = safe(map.get("contentType"));
                    if (!contentType.isBlank()) detail = contentType + " · " + detail;
                }
                else
                {
                    name = safe(raw);
                }
                String key = normalizeText(name);
                if (key.isEmpty() || values.containsKey(key)) continue;
                CertificationItem item = new CertificationItem();
                item.setName(name);
                item.setDetail(detail);
                values.put(key, item);
            }
        }
        return values.values().stream().limit(4).collect(Collectors.toList());
    }

    private int projectCount(List<CandidateResume> resumes)
    {
        Set<String> entries = new LinkedHashSet<>();
        for (CandidateResume resume : resumes)
        {
            String value = safe(resume.getProjectExperience()).trim();
            if (!value.isEmpty())
            {
                String[] blocks = value.split("(?:\\r?\\n){2,}|(?=\\d{4}[./年-]\\d{1,2})");
                List<String> candidates = Arrays.stream(blocks).map(String::trim)
                    .filter(item -> !item.isEmpty()).collect(Collectors.toList());
                if (candidates.size() == 1)
                {
                    String[] numbered = candidates.get(0).split("(?m)(?=^\\s*(?:项目(?:名称|经历)?\\s*[:：]?|\\d+[、.．)]\\s*))");
                    if (numbered.length > 1) candidates = Arrays.stream(numbered)
                        .map(String::trim).filter(item -> !item.isEmpty()).collect(Collectors.toList());
                }
                candidates.stream().map(this::normalizeText).forEach(entries::add);
            }

            for (TimelineItem item : timelineParser.parse(resume.getWorkExperience(), safeResumeName(resume)))
            {
                if (isProjectEntry(item))
                {
                    String project = normalizeText(joinNonBlank(item.getCompany(), item.getPosition(), item.getDescription()));
                    if (!project.isBlank()) entries.add(project);
                }
            }
        }
        return entries.size();
    }

    private boolean isProjectEntry(TimelineItem item)
    {
        String rawText = joinNonBlank(item.getCompany(), item.getPosition(), item.getDescription());
        String text = normalizeText(rawText);
        if (text.isBlank()) return false;
        return rawText.matches("(?s).*项目(?:[一二三四五六七八九十\\d]+|名称|经历|[:：]).*")
            || text.contains("毕业设计")
            || text.contains("课程设计")
            || text.contains("课程项目")
            || text.contains("校园项目")
            || text.contains("校内项目")
            || text.contains("学生项目")
            || text.contains("大学生项目")
            || text.contains("实验室")
            || text.contains("研究课题")
            || text.contains("实训项目")
            || text.contains("项目实践");
    }

    private SkillItem skillItem(AggregatedSkill skill, int resumeTotal)
    {
        SkillItem result = new SkillItem();
        result.setKey(skill.key);
        result.setName(skill.name);
        result.setCategory(skill.category);
        result.setResumeCount(skill.sources.size());
        result.setResumeTotal(resumeTotal);
        result.setCoverageRate(BigDecimal.valueOf(skill.sources.size() * 100D / Math.max(1, resumeTotal))
            .setScale(0, RoundingMode.HALF_UP));
        result.setEvidenceCount(skill.sources.size());
        result.setSourceResumeNames(skill.sources.values().stream().map(this::safeResumeName).collect(Collectors.toList()));
        return result;
    }

    private GraphSkill graphSkill(AggregatedSkill skill)
    {
        GraphSkill result = new GraphSkill();
        result.setKey(skill.key);
        result.setName(skill.name);
        result.setCategory(skill.category);
        result.setResumeCount(skill.sources.size());
        return result;
    }

    private ResumeOption resumeOption(CandidateResume resume)
    {
        ResumeOption option = new ResumeOption();
        option.setId(resume.getId());
        option.setName(safeResumeName(resume));
        option.setDefaultResume(Boolean.TRUE.equals(resume.getIsDefault()));
        return option;
    }

    private String evidenceExcerpt(CandidateResume resume, String skillName)
    {
        String text = joinNonBlank(resume.getWorkExperience(), resume.getProjectExperience(), resume.getProfessionalSummary());
        if (text.isBlank()) return "该技能在简历技能清单中明确列出。";
        int index = text.toLowerCase(Locale.ROOT).indexOf(skillName.toLowerCase(Locale.ROOT));
        if (index < 0) return "该技能在简历技能清单中明确列出。";
        int start = Math.max(0, index - 55);
        int end = Math.min(text.length(), index + skillName.length() + 95);
        return (start > 0 ? "…" : "") + text.substring(start, end).replaceAll("\\s+", " ").trim()
            + (end < text.length() ? "…" : "");
    }

    private String highestEducation(List<CandidateResume> resumes)
    {
        return resumes.stream().map(CandidateResume::getEducation).filter(value -> value != null && !value.isBlank())
            .max(Comparator.comparingInt(this::educationRank)).orElse("");
    }

    private int educationRank(String value)
    {
        if (value == null) return 0;
        if (value.contains("博士")) return 5;
        if (value.contains("硕士") || value.contains("研究生")) return 4;
        if (value.contains("本科") || value.contains("学士")) return 3;
        if (value.contains("大专") || value.contains("专科")) return 2;
        return value.contains("高中") || value.contains("中专") ? 1 : 0;
    }

    private BigDecimal calculatedWorkYears(List<CandidateResume> resumes)
    {
        // 简历解析时已经得到明确的工作年限时，以该字段为准。
        // 否则仅按工作经历日期计算，会把 6 个月等不足一年的经历直接截断成 0 年。
        BigDecimal declaredWorkYears = resumes.stream()
            .map(CandidateResume::getWorkYears)
            .filter(java.util.Objects::nonNull)
            .filter(value -> value.compareTo(BigDecimal.ZERO) > 0)
            .max(BigDecimal::compareTo)
            .orElse(null);
        if (declaredWorkYears != null)
        {
            return declaredWorkYears.stripTrailingZeros();
        }

        List<WorkPeriod> periods = new ArrayList<>();
        for (CandidateResume resume : resumes)
        {
            for (TimelineItem item : timelineParser.parse(resume.getWorkExperience(), safeResumeName(resume)))
            {
                if (isProjectEntry(item)) continue;
                YearMonth start = parseYearMonth(item.getStartDate());
                if (start == null) continue;
                YearMonth end = "至今".equals(item.getEndDate()) || "现在".equals(item.getEndDate()) || "今".equals(item.getEndDate())
                    ? YearMonth.now() : parseYearMonth(item.getEndDate());
                if (end != null && !end.isBefore(start)) periods.add(new WorkPeriod(start, end));
            }
        }
        if (periods.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        periods.sort(Comparator.comparing((WorkPeriod period) -> period.start));
        YearMonth currentStart = periods.get(0).start;
        YearMonth currentEnd = periods.get(0).end;
        long totalMonths = 0;
        for (int index = 1; index < periods.size(); index++)
        {
            WorkPeriod next = periods.get(index);
            if (!next.start.isAfter(currentEnd.plusMonths(1)))
            {
                if (next.end.isAfter(currentEnd)) currentEnd = next.end;
            }
            else
            {
                totalMonths += ChronoUnit.MONTHS.between(currentStart, currentEnd) + 1;
                currentStart = next.start;
                currentEnd = next.end;
            }
        }
        totalMonths += ChronoUnit.MONTHS.between(currentStart, currentEnd) + 1;
        return BigDecimal.valueOf(totalMonths)
            .divide(BigDecimal.valueOf(12), 1, RoundingMode.HALF_UP)
            .stripTrailingZeros();
    }

    private YearMonth parseYearMonth(String value)
    {
        if (value == null || value.isBlank()) return null;
        String[] parts = value.trim().split("\\.");
        try
        {
            return YearMonth.of(Integer.parseInt(parts[0]), parts.length > 1 ? Integer.parseInt(parts[1]) : 1);
        }
        catch (RuntimeException ignored)
        {
            return null;
        }
    }

    private static final class WorkPeriod
    {
        private final YearMonth start;
        private final YearMonth end;

        private WorkPeriod(YearMonth start, YearMonth end)
        {
            this.start = start;
            this.end = end;
        }
    }

    private String firstValue(List<CandidateResume> resumes, Function<CandidateResume, String> getter)
    {
        return resumes.stream().map(getter).filter(value -> value != null && !value.isBlank()).findFirst().orElse("");
    }

    private List<String> uniqueValues(List<CandidateResume> resumes, Function<CandidateResume, String> getter)
    {
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        resumes.stream().map(getter).flatMap(value -> parseArray(value).stream())
            .forEach(value -> values.putIfAbsent(normalizeText(value), value));
        return new ArrayList<>(values.values());
    }

    private String joinDistinct(List<CandidateResume> resumes, Function<CandidateResume, String> getter)
    {
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        resumes.stream().map(getter).filter(value -> value != null && !value.isBlank())
            .forEach(value -> values.putIfAbsent(normalizeText(value), value.trim()));
        return String.join("\n\n", values.values());
    }

    private static final Set<String> SKILL_QUALITY_REJECT_WORDS = Set.of(
        "优秀", "良好", "出色", "较强", "熟练", "精通", "擅长",
        "进行", "实现", "完成", "负责", "参与", "主导",
        "能力", "水平", "素养",
        "数据清洗", "数据建模", "数据分析",
        "等大数据", "等技术", "等框架", "等相关", "相关技能", "相关的技能"
    );

    private static final int SKILL_MAX_LENGTH = 20;
    private static final List<String> KNOWN_SKILL_PREFIXES = List.of(
        "Spring Security", "Spring Cloud", "Spring Boot", "SpringBoot",
        "JavaScript", "TypeScript", "Kubernetes", "Illustrator", "Photoshop",
        "PostgreSQL", "ElasticSearch", "MongoDB", "HTML5", "CSS3",
        "Python", "Linux", "Windows", "Docker", "Figma", "Sketch", "Vite",
        "Redis", "Flask", "Dify", "Agent", "React", "Vue", "Angular",
        "Java", "Golang", "C++", "MySQL", "Git"
    );

    static String cleanSkillName(String value)
    {
        if (value == null) return "";
        String cleaned = value.trim()
            .replaceFirst("^(?:精通|熟练掌握|熟练使用|熟练|熟悉|掌握|了解|具备|使用|常用|良好的|优秀的)\\s*", "")
            .trim();
        cleaned = cleaned.replaceAll("^[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+", "")
            .replaceAll("[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+$", "")
            .replaceFirst("^[的之与和及]+", "")
            .replaceFirst("(?:等)?相关的?技能$", "")
            .replaceAll("\\s+", " ")
            .trim();
        String knownSkill = extractKnownSkillPrefix(cleaned);
        if (!knownSkill.isEmpty()) cleaned = knownSkill;
        cleaned = fixUnmatchedBrackets(cleaned);
        if (!isValidSkillName(cleaned)) return "";
        return cleaned;
    }

    private static String extractKnownSkillPrefix(String value)
    {
        if (value == null || value.isBlank()) return "";
        for (String skill : KNOWN_SKILL_PREFIXES)
        {
            if (value.equalsIgnoreCase(skill)) return value;
            if (value.length() <= skill.length() || !value.regionMatches(true, 0, skill, 0, skill.length())) continue;
            char next = value.charAt(skill.length());
            if (Character.isWhitespace(next) || (next >= '\u4e00' && next <= '\u9fff')) return skill;
        }
        return "";
    }

    private static boolean isValidSkillName(String value)
    {
        if (value == null || value.isBlank()) return false;
        if (value.length() > SKILL_MAX_LENGTH) return false;
        for (String reject : SKILL_QUALITY_REJECT_WORDS)
        {
            if (value.contains(reject)) return false;
        }
        if (value.matches(".*[，,。.!！?？;；:：].*")) return false;
        return true;
    }

    private static String fixUnmatchedBrackets(String value)
    {
        if (value == null || value.isBlank()) return value;
        int openCN = 0, closeCN = 0, openEN = 0, closeEN = 0;
        for (int i = 0; i < value.length(); i++)
        {
            char c = value.charAt(i);
            if (c == '（') openCN++;
            else if (c == '）') closeCN++;
            else if (c == '(') openEN++;
            else if (c == ')') closeEN++;
        }
        if (openCN > closeCN) value = value + "）".repeat(openCN - closeCN);
        else if (closeCN > openCN) value = "（".repeat(closeCN - openCN) + value;
        if (openEN > closeEN) value = value + ")".repeat(openEN - closeEN);
        else if (closeEN > openEN) value = "(".repeat(closeEN - openEN) + value;
        return value;
    }

    private List<String> parseArray(String value)
    {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try
        {
            List<Object> parsed = objectMapper.readValue(value, new TypeReference<List<Object>>() {});
            return parsed.stream().map(item -> item instanceof Map<?, ?> map ? safe(map.get("name")) : safe(item))
                .map(String::trim).map(CandidateProfileBetaService::cleanSkillName)
                .filter(item -> !item.isEmpty()).distinct().collect(Collectors.toList());
        }
        catch (Exception ignored)
        {
            return Arrays.stream(value.split("[,，、|;；\\n]")).map(String::trim)
                .map(item -> item.replaceAll("^[\\s\\\"'\\[]+|[\\s\\\"'\\]]+$", ""))
                .map(CandidateProfileBetaService::cleanSkillName)
                .filter(item -> !item.isEmpty()).distinct().collect(Collectors.toList());
        }
    }

    private List<Object> parseObjects(String value)
    {
        if (value == null || value.isBlank()) return Collections.emptyList();
        try { return objectMapper.readValue(value, new TypeReference<List<Object>>() {}); }
        catch (Exception ignored) { return new ArrayList<>(parseArray(value)); }
    }

    static String normalizeSkill(String value)
    {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[\\s._-]+", "");
    }

    static String classifySkill(String skill)
    {
        String value = normalizeSkill(skill);
        if (value.matches(".*(java|python|javascript|typescript|c\\+\\+|golang|kotlin|php|rust).*$")) return "编程语言";
        if (value.matches(".*(spring|mybatis|vue|react|angular|pinia|element|selenium|junit|pytest).*$")) return "框架与测试";
        if (value.matches(".*(mysql|redis|mongodb|oracle|postgres|sql|elasticsearch).*$")) return "数据存储";
        if (value.matches(".*(rabbitmq|kafka|rocketmq|mqtt|消息队列).*$")) return "中间件";
        if (value.matches(".*(figma|sketch|photoshop|illustrator|axure|c4d|aftereffects|docker|kubernetes|linux|git|vite|jmeter|postman).*$")) return "工具与平台";
        if (value.matches(".*(视觉|交互|原型|设计规范|色彩|排版|动效|切图|标注).*$")) return "设计能力";
        if (value.matches(".*(数据分析|数据清洗|统计分析|机器学习|numpy|pandas|算法|大数据).*$")) return "数据与算法";
        if (value.matches(".*(需求分析|产品规划|用户研究|竞品分析|项目管理|敏捷开发|产品).*$")) return "产品与业务";
        return "其他技能";
    }

    private String normalizeText(String value)
    {
        return safe(value).toLowerCase(Locale.ROOT).replaceAll("\\s+", "").replaceAll("[，,。.;；：:]", "");
    }

    private String safeResumeName(CandidateResume resume)
    {
        return resume.getResumeName() == null || resume.getResumeName().isBlank() ? "未命名简历" : resume.getResumeName();
    }

    private String joinNonBlank(String... values)
    {
        return Arrays.stream(values).filter(value -> value != null && !value.isBlank())
            .collect(Collectors.joining("\n"));
    }

    private String writeJson(Object value)
    {
        try { return objectMapper.writeValueAsString(value); }
        catch (Exception exception) { throw new IllegalStateException("测试版画像序列化失败", exception); }
    }

    private String safe(Object value) { return value == null ? "" : String.valueOf(value); }

    static class ProfileContext
    {
        private final List<CandidateResume> allResumes;
        private final List<CandidateResume> resumes;
        private final CandidateResume baseResume;

        ProfileContext(List<CandidateResume> allResumes, List<CandidateResume> resumes, CandidateResume baseResume)
        {
            this.allResumes = allResumes;
            this.resumes = resumes;
            this.baseResume = baseResume;
        }
    }

    private static class AggregatedSkill
    {
        private final String key;
        private final String name;
        private final String category;
        private final Map<Long, CandidateResume> sources = new LinkedHashMap<>();

        private AggregatedSkill(String key, String name, String category)
        {
            this.key = key;
            this.name = name;
            this.category = category;
        }
    }
}
