package org.iflytek.system.service.candidate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.Recommendation;
import org.iflytek.system.domain.vo.profilebeta.ProfileScope;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 测试版画像的只读岗位推荐算法，不写入正式匹配记录。
 */
@Service
public class CandidateProfileBetaMatchService
{
    private static final String ALGORITHM_VERSION = "profile-beta-v1";
    private static final List<String> DIRECTION_WORDS = Arrays.asList(
        "java", "python", "golang", "c++", "c#", "php", "ai", "人工智能", "大模型",
        "前端", "后端", "全栈", "数据", "数据分析", "数据开发", "大数据", "嵌入式", "测试",
        "产品", "云原生", "架构", "运维", "算法", "物联网", "android", "安卓", "鸿蒙",
        "harmonyos", "ios", "移动开发", "客户端", "web", "视觉", "交互", "设计", "自然语言",
        "nlp", "机器学习", "深度学习", "网络安全", "信息安全", "数据库", "区块链");

    @Autowired private CandidateProfileBetaService profileService;
    @Autowired private EmergingJobClusterMapper jobMapper;
    @Autowired private ObjectMapper objectMapper;

    public List<Recommendation> recommendations(Long userId, ProfileScope scope, Long resumeId, int limit)
    {
        CandidateResume resume = profileService.profileResume(userId, scope, resumeId);
        return jobMapper.selectCurrentClusterList().stream()
            .map(job -> recommendation(job, resume))
            .sorted((left, right) -> Integer.compare(right.getMatch(), left.getMatch()))
            .limit(Math.max(1, Math.min(limit, 100)))
            .collect(Collectors.toList());
    }

    private Recommendation recommendation(JobPosition job, CandidateResume resume)
    {
        Calculation calculation = calculate(job, resume);
        Recommendation result = new Recommendation();
        result.setId(job.getId());
        result.setTitle(job.getTitle());
        result.setCompany(job.getCompany());
        result.setEmergingScore(job.getEmergingScore() == null ? 0 : job.getEmergingScore());
        result.setTag(parseArray(job.getTags()).stream().findFirst()
            .orElse(job.getCompany() == null || job.getCompany().isBlank() ? "岗位库" : job.getCompany()));
        result.setMatch(calculation.score);
        result.setMatchedSkills(calculation.matchedSkills);
        result.setMissingSkills(calculation.missingSkills);
        result.setDimensionScores(calculation.dimensionScores);
        result.setAlgorithmVersion(ALGORITHM_VERSION);
        result.setReason(calculation.matchedSkills.isEmpty()
            ? summarize(job.getJd() == null || job.getJd().isBlank() ? job.getRequirements() : job.getJd())
            : "已匹配技能：" + String.join("、", calculation.matchedSkills)
                + "；岗位要求 " + parseArray(job.getTags()).size() + " 项，当前命中 "
                + calculation.matchedSkills.size() + " 项。");
        return result;
    }

    private Calculation calculate(JobPosition job, CandidateResume resume)
    {
        List<String> requiredSkills = parseArray(job.getTags());
        List<String> resumeSkills = parseArray(resume.getSkills());
        Set<String> resumeSkillSet = resumeSkills.stream().map(this::normalize)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        List<String> matched = requiredSkills.stream().filter(skill -> resumeSkillSet.contains(normalize(skill)))
            .collect(Collectors.toList());
        List<String> missing = requiredSkills.stream().filter(skill -> !resumeSkillSet.contains(normalize(skill)))
            .collect(Collectors.toList());
        List<Dimension> dimensions = new ArrayList<>();

        addDimension(dimensions, "必备技能", ratio(matched.size(), requiredSkills.size()), 0.40,
            !requiredSkills.isEmpty());
        String projectText = normalize(join(resume.getWorkExperience(), resume.getProjectExperience()));
        long projectMatched = requiredSkills.stream().filter(skill -> projectText.contains(normalize(skill))).count();
        addDimension(dimensions, "项目经验", ratio(projectMatched, requiredSkills.size()), 0.20,
            !requiredSkills.isEmpty() && !projectText.isEmpty());

        Double requiredYears = requiredYears(job.getRequirements());
        BigDecimal resumeYears = resume.getWorkYears();
        addDimension(dimensions, "工作经验",
            requiredYears == null || resumeYears == null ? 0 : resumeYears.doubleValue() / requiredYears * 100,
            0.15, requiredYears != null && resumeYears != null);

        Integer requiredEducation = educationRank(job.getRequirements());
        Integer resumeEducation = educationRank(resume.getEducation());
        addDimension(dimensions, "学历要求",
            requiredEducation == null || resumeEducation == null ? 0 : (double) resumeEducation / requiredEducation * 100,
            0.15, requiredEducation != null && resumeEducation != null);

        addDimension(dimensions, "岗位方向", directionScore(job, resume, requiredSkills), 0.10, true);
        List<Dimension> available = dimensions.stream().filter(dimension -> dimension.available).collect(Collectors.toList());
        double totalWeight = available.stream().mapToDouble(dimension -> dimension.weight).sum();
        double weightedScore = available.stream().mapToDouble(dimension -> dimension.score * dimension.weight).sum();
        int score = totalWeight == 0 ? 0 : (int) Math.round(weightedScore / totalWeight);
        Map<String, Integer> dimensionScores = available.stream().collect(Collectors.toMap(
            dimension -> dimension.name, dimension -> dimension.score, (left, right) -> left, LinkedHashMap::new));
        return new Calculation(score, dimensionScores, matched, missing);
    }

    private void addDimension(List<Dimension> dimensions, String name, double score, double weight, boolean available)
    {
        dimensions.add(new Dimension(name, clamp(score), weight, available));
    }

    private double directionScore(JobPosition job, CandidateResume resume, List<String> requiredSkills)
    {
        List<String> targets = parseArray(resume.getTargetPositions());
        String jobTitle = normalize(job.getTitle());
        for (String target : targets)
        {
            String normalized = normalize(target);
            if (!normalized.isEmpty() && !jobTitle.isEmpty()
                && (normalized.contains(jobTitle) || jobTitle.contains(normalized))) return 100D;
        }

        String jobText = normalize(join(job.getTitle(), job.getTags(), job.getIntroduction(), job.getJd(), job.getRequirements()));
        String resumeText = normalize(join(resume.getTargetPositions(), resume.getSkills(), resume.getProfessionalSummary(),
            resume.getWorkExperience(), resume.getProjectExperience()));
        List<String> jobWords = DIRECTION_WORDS.stream().filter(word -> jobText.contains(normalize(word)))
            .distinct().collect(Collectors.toList());
        if (!jobWords.isEmpty())
        {
            long matched = jobWords.stream().filter(word -> resumeText.contains(normalize(word))).count();
            return ratio(matched, jobWords.size());
        }
        List<String> fallback = requiredSkills.stream().map(this::normalize)
            .filter(word -> word.length() >= 2).distinct().collect(Collectors.toList());
        if (!fallback.isEmpty())
        {
            long matched = fallback.stream().filter(resumeText::contains).count();
            return ratio(matched, fallback.size());
        }
        return 0D;
    }

    private List<String> parseArray(String value)
    {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try
        {
            List<Object> parsed = objectMapper.readValue(value, new TypeReference<List<Object>>() {});
            return parsed.stream().map(String::valueOf).map(String::trim).filter(item -> !item.isEmpty())
                .distinct().collect(Collectors.toList());
        }
        catch (Exception ignored)
        {
            return Arrays.stream(value.split("[,，、|\\n]")).map(String::trim)
                .map(item -> item.replaceAll("^[\\s\\\"'\\[]+|[\\s\\\"'\\]]+$", ""))
                .filter(item -> !item.isEmpty()).distinct().collect(Collectors.toList());
        }
    }

    private Double requiredYears(String value)
    {
        if (value == null) return null;
        Matcher range = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*[-~—至]\\s*(\\d+(?:\\.\\d+)?)\\s*年").matcher(value);
        if (range.find()) return Double.valueOf(range.group(1));
        Matcher minimum = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*年(?:以上|\\+|及以上)").matcher(value);
        if (minimum.find()) return Double.valueOf(minimum.group(1));
        Matcher simple = Pattern.compile("(?:经验|工作)\\D{0,8}(\\d+(?:\\.\\d+)?)\\s*年").matcher(value);
        return simple.find() ? Double.valueOf(simple.group(1)) : null;
    }

    private Integer educationRank(String value)
    {
        if (value == null) return null;
        if (value.contains("博士")) return 5;
        if (value.contains("硕士") || value.contains("研究生")) return 4;
        if (value.contains("本科") || value.contains("学士")) return 3;
        if (value.contains("大专") || value.contains("专科")) return 2;
        if (value.contains("高中") || value.contains("中专")) return 1;
        return null;
    }

    private String summarize(String value)
    {
        if (value == null || value.isBlank()) return "岗位库暂未维护详细岗位介绍。";
        String text = value.replaceAll("\\s+", " ").trim();
        return text.length() > 90 ? text.substring(0, 90) + "…" : text;
    }

    private int clamp(double value) { return (int) Math.round(Math.max(0, Math.min(100, value))); }
    private double ratio(long count, long total) { return total == 0 ? 0 : (double) count / total * 100; }
    private String normalize(String value) { return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[\\s._-]+", ""); }
    private String join(String... values) { return Arrays.stream(values).filter(java.util.Objects::nonNull).collect(Collectors.joining(" ")); }

    private static class Dimension
    {
        private final String name;
        private final int score;
        private final double weight;
        private final boolean available;

        private Dimension(String name, int score, double weight, boolean available)
        {
            this.name = name;
            this.score = score;
            this.weight = weight;
            this.available = available;
        }
    }

    private static class Calculation
    {
        private final int score;
        private final Map<String, Integer> dimensionScores;
        private final List<String> matchedSkills;
        private final List<String> missingSkills;

        private Calculation(int score, Map<String, Integer> dimensionScores,
            List<String> matchedSkills, List<String> missingSkills)
        {
            this.score = score;
            this.dimensionScores = dimensionScores;
            this.matchedSkills = matchedSkills;
            this.missingSkills = missingSkills;
        }
    }
}
