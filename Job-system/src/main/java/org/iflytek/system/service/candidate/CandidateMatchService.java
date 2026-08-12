package org.iflytek.system.service.candidate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.iflytek.system.domain.CandidateJobMatch;
import org.iflytek.system.domain.CandidateLearningPlan;
import org.iflytek.system.domain.CandidateLearningPlanItem;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.domain.LearningResourceCache;
import org.iflytek.system.mapper.CandidateLearningPlanMapper;
import org.iflytek.system.mapper.CandidateMatchMapper;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandidateMatchService
{
    /** 同时标识 job_id 的含义为 emerging_job_cluster.id，隔离旧 job_position 匹配记录。 */
    private static final String ALGORITHM_VERSION = "cluster-v1";
    private static final List<String> DIRECTION_WORDS = Arrays.asList(
        "java", "python", "golang", "c++", "c#", "php", "ai", "人工智能", "大模型",
        "前端", "后端", "全栈", "数据", "数据分析", "数据开发", "大数据", "嵌入式", "测试",
        "产品", "云原生", "架构", "运维", "算法", "物联网", "android", "安卓", "鸿蒙",
        "harmonyos", "ios", "移动开发", "客户端", "web", "视觉", "自然语言", "nlp",
        "机器学习", "深度学习", "网络安全", "信息安全", "数据库", "区块链");

    @Autowired private CandidateResumeMapper resumeMapper;
    @Autowired private EmergingJobClusterMapper jobMapper;
    @Autowired private CandidateMatchMapper matchMapper;
    @Autowired private CandidateLearningPlanMapper planMapper;
    @Autowired private BilibiliResourceService bilibiliResourceService;
    @Autowired private ObjectMapper objectMapper;

    @Transactional(transactionManager = "jdbcTransactionManager")
    public Map<String, Object> compute(Long userId, Long resumeId, Long jobId, boolean regeneratePlan)
    {
        CandidateResume resume = resumeMapper.selectByIdAndUserId(resumeId, userId);
        if (resume == null)
        {
            throw new IllegalArgumentException("简历不存在或无权访问");
        }
        JobPosition job = jobMapper.selectCurrentClusterById(jobId);
        if (job == null)
        {
            throw new IllegalArgumentException("岗位不存在");
        }

        MatchCalculation calculation = calculate(job, resume);
        CandidateJobMatch match = new CandidateJobMatch();
        match.setUserId(userId);
        match.setResumeId(resumeId);
        match.setJobId(jobId);
        match.setCompositeScore(calculation.score);
        match.setDimensionScores(writeJson(calculation.dimensions));
        match.setMatchedSkills(writeJson(calculation.matchedSkills));
        match.setMissingSkills(writeJson(calculation.missingSkills));
        match.setAlgorithmVersion(ALGORITHM_VERSION);
        match.setMatchedAt(new Date());
        matchMapper.insert(match);

        CandidateLearningPlan plan = null;
        if (regeneratePlan)
        {
            plan = createPlan(userId, match, job, calculation);
        }
        return toResult(match, job, resume, calculation, plan);
    }

    public Map<String, Object> get(Long userId, Long matchId)
    {
        CandidateJobMatch match = matchMapper.selectByIdAndUserId(matchId, userId);
        return match == null || !ALGORITHM_VERSION.equals(match.getAlgorithmVersion())
            ? null : enrichStoredMatch(match, userId);
    }

    public Map<String, Object> latest(Long userId, Long resumeId, Long jobId)
    {
        CandidateJobMatch match = resumeId != null && jobId != null
            ? matchMapper.selectLatest(resumeId, jobId, userId)
            : matchMapper.selectLatestByUserId(userId);
        return match == null || !ALGORITHM_VERSION.equals(match.getAlgorithmVersion())
            ? null : enrichStoredMatch(match, userId);
    }

    public List<Map<String, Object>> recommendations(Long userId, Long resumeId, int limit)
    {
        CandidateResume resume = resumeMapper.selectByIdAndUserId(resumeId, userId);
        if (resume == null)
        {
            throw new IllegalArgumentException("简历不存在或无权访问");
        }
        return jobMapper.selectCurrentClusterList().stream()
            .map(job -> {
                MatchCalculation calculation = calculate(job, resume);
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("job", job);
                item.put("jobId", job.getId());
                item.put("compositeScore", calculation.score);
                item.put("matchedSkills", calculation.matchedSkills);
                item.put("missingSkills", calculation.missingSkills);
                item.put("dimensionScores", calculation.dimensions);
                return item;
            })
            .sorted((left, right) -> Integer.compare(
                (Integer) right.get("compositeScore"), (Integer) left.get("compositeScore")))
            .limit(Math.max(1, Math.min(limit, 100)))
            .collect(Collectors.toList());
    }

    public List<Map<String, Object>> stageRecommendations(Long userId, Long matchId, int limit)
    {
        CandidateJobMatch currentMatch = matchMapper.selectByIdAndUserId(matchId, userId);
        if (currentMatch == null || !ALGORITHM_VERSION.equals(currentMatch.getAlgorithmVersion()))
            return Collections.emptyList();
        CandidateLearningPlan plan = planMapper.selectByMatchIdAndUserId(matchId, userId);
        if (plan == null) return Collections.emptyList();
        List<CandidateLearningPlanItem> items = planMapper.selectItemsByPlanId(plan.getId());
        Set<Integer> completedStages = items.stream().map(CandidateLearningPlanItem::getStageNo)
            .filter(java.util.Objects::nonNull)
            .filter(stage -> {
                List<CandidateLearningPlanItem> stageItems = items.stream()
                    .filter(item -> stage.equals(item.getStageNo())).collect(Collectors.toList());
                return !stageItems.isEmpty() && stageItems.stream()
                    .allMatch(item -> item.getProgress() != null && item.getProgress() >= 100);
            }).collect(Collectors.toCollection(LinkedHashSet::new));
        if (completedStages.isEmpty()) return Collections.emptyList();

        CandidateResume resume = resumeMapper.selectByIdAndUserId(currentMatch.getResumeId(), userId);
        if (resume == null) return Collections.emptyList();
        String completedText = normalize(items.stream()
            .filter(item -> completedStages.contains(item.getStageNo()))
            .map(item -> String.join(" ", String.valueOf(item.getTaskName()),
                String.valueOf(item.getDescription()), String.valueOf(item.getResourceKeyword())))
            .collect(Collectors.joining(" ")));
        List<String> learnedSkills = readStrings(currentMatch.getMissingSkills()).stream()
            .filter(skill -> completedText.contains(normalize(skill))).collect(Collectors.toList());

        List<String> enhancedSkills = new ArrayList<>(parseArray(resume.getSkills()));
        enhancedSkills.addAll(learnedSkills);
        String originalSkills = resume.getSkills();
        resume.setSkills(writeJson(enhancedSkills.stream().distinct().collect(Collectors.toList())));
        int currentScore = ((Number) enrichStoredMatch(currentMatch, userId)
            .getOrDefault("compositeScore", currentMatch.getCompositeScore())).intValue();
        try
        {
            return jobMapper.selectCurrentClusterList().stream()
                .filter(job -> !job.getId().equals(currentMatch.getJobId()))
                .map(job -> {
                    MatchCalculation calculation = calculate(job, resume);
                    Map<String, Object> result = new LinkedHashMap<>();
                    result.put("jobId", job.getId());
                    result.put("job", job);
                    result.put("compositeScore", calculation.score);
                    result.put("scoreDelta", calculation.score - currentScore);
                    result.put("learnedSkills", learnedSkills);
                    result.put("completedStages", completedStages);
                    result.put("reason", learnedSkills.isEmpty()
                        ? "阶段实践完成后，该岗位与当前能力结构更匹配"
                        : "已学习 " + String.join("、", learnedSkills) + "，与该岗位要求更契合");
                    return result;
                })
                .filter(item -> (Integer) item.get("scoreDelta") > 0)
                .sorted((left, right) -> Integer.compare(
                    (Integer) right.get("compositeScore"), (Integer) left.get("compositeScore")))
                .limit(Math.max(1, Math.min(limit, 20)))
                .collect(Collectors.toList());
        }
        finally
        {
            resume.setSkills(originalSkills);
        }
    }

    public Map<String, Object> getPlan(Long userId, Long matchId)
    {
        CandidateJobMatch match = matchMapper.selectByIdAndUserId(matchId, userId);
        if (match == null)
        {
            return null;
        }
        CandidateLearningPlan plan = planMapper.selectByMatchIdAndUserId(matchId, userId);
        return plan == null ? null : planResponse(plan);
    }

    @Transactional(transactionManager = "jdbcTransactionManager")
    public Map<String, Object> updateItem(Long userId, Long itemId, String status, Integer progress)
    {
        CandidateLearningPlanItem item = planMapper.selectItemByIdAndUserId(itemId, userId);
        if (item == null)
        {
            return null;
        }
        String safeStatus = Arrays.asList("not_started", "learning", "completed").contains(status)
            ? status : "not_started";
        int safeProgress = Math.max(0, Math.min(100, progress == null ? 0 : progress));
        if ("completed".equals(safeStatus)) safeProgress = 100;
        planMapper.updateItemStatus(itemId, userId, safeStatus, safeProgress);
        planMapper.refreshPlanStatus(item.getPlanId(), userId);
        return planResponse(planMapper.selectByIdAndUserId(item.getPlanId(), userId));
    }

    private MatchCalculation calculate(JobPosition job, CandidateResume resume)
    {
        List<String> requiredSkills = parseArray(job.getTags());
        List<String> resumeSkills = parseArray(resume.getSkills());
        Set<String> resumeSkillSet = resumeSkills.stream().map(this::normalize)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        List<String> matched = requiredSkills.stream()
            .filter(skill -> resumeSkillSet.contains(normalize(skill))).collect(Collectors.toList());
        List<String> missing = requiredSkills.stream()
            .filter(skill -> !resumeSkillSet.contains(normalize(skill))).collect(Collectors.toList());
        List<Map<String, Object>> dimensions = new ArrayList<>();

        addDimension(dimensions, "必备技能", ratio(matched.size(), requiredSkills.size()), 0.40,
            !requiredSkills.isEmpty());
        String projectText = normalize(String.join(" ", Arrays.asList(
            resume.getWorkExperience(), resume.getProjectExperience())));
        long projectMatched = requiredSkills.stream()
            .filter(skill -> projectText.contains(normalize(skill))).count();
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

        double direction = directionScore(job, resume, requiredSkills);
        addDimension(dimensions, "岗位方向", direction, 0.10, true);

        // 岗位或简历没有提供对应字段时，该维度没有比较依据，不进入图表和综合评分。
        dimensions.removeIf(item -> !available(item));
        double weight = dimensions.stream()
            .mapToDouble(item -> (Double) item.get("weight")).sum();
        double weightedScore = dimensions.stream()
            .mapToDouble(item -> (Integer) item.get("score") * (Double) item.get("weight")).sum();
        int score = weight == 0 ? 0 : (int) Math.round(weightedScore / weight);
        return new MatchCalculation(score, dimensions, matched, missing);
    }

    private CandidateLearningPlan createPlan(Long userId, CandidateJobMatch match,
        JobPosition job, MatchCalculation calculation)
    {
        long weakCount = calculation.dimensions.stream()
            .filter(this::available).filter(item -> (Integer) item.get("score") < 70).count();
        int totalWeeks = Math.max(6, Math.min(10,
            6 + Math.min(4, calculation.missingSkills.size() + (int) weakCount)));
        CandidateLearningPlan plan = new CandidateLearningPlan();
        plan.setUserId(userId);
        plan.setMatchId(match.getId());
        plan.setTitle(job.getTitle() + "个性化学习计划");
        plan.setTotalWeeks(totalWeeks);
        plan.setStatus("not_started");
        planMapper.insertPlan(plan);

        List<CandidateLearningPlanItem> items = new ArrayList<>();
        List<String> skillTopics = calculation.missingSkills.stream().limit(3).collect(Collectors.toList());
        if (skillTopics.isEmpty()) skillTopics = calculation.matchedSkills.stream().limit(3).collect(Collectors.toList());
        if (skillTopics.isEmpty()) skillTopics = Collections.singletonList("岗位核心技能");
        int order = 1;
        for (String skill : skillTopics)
        {
            items.add(item(plan.getId(), 1, calculation.missingSkills.isEmpty() ? "核心技能巩固" : "岗位技能差距补齐",
                Math.min(order, 2), skill + "核心知识与实践",
                "围绕" + skill + "完成基础学习、练习和可验证的项目成果。",
                "课程", skill + " 核心知识 实战 教程", order++));
        }

        List<Map<String, Object>> weak = calculation.dimensions.stream()
            .filter(this::available).filter(value -> (Integer) value.get("score") < 80)
            .filter(value -> !"必备技能".equals(value.get("name")))
            .sorted((a, b) -> Integer.compare((Integer) a.get("score"), (Integer) b.get("score")))
            .limit(3).collect(Collectors.toList());
        if (weak.isEmpty())
        {
            items.add(item(plan.getId(), 2, "岗位综合实践", 3, job.getTitle() + "综合项目进阶",
                "将已掌握技能组合到完整项目中，形成岗位胜任证据。",
                "实战", job.getTitle() + " 项目实战 教程", order++));
        }
        else
        {
            for (Map<String, Object> dimension : weak)
            {
                String name = String.valueOf(dimension.get("name"));
                items.add(item(plan.getId(), 2, "薄弱维度专项提升", Math.max(3, order),
                    name + "专项提升", dimensionDescription(name, job.getTitle()),
                    "专题", job.getTitle() + " " + name + " 提升 教程", order++));
            }
        }

        items.add(item(plan.getId(), 3, "成果沉淀与求职准备", totalWeeks - 1,
            "项目成果量化表达", "将学习成果整理为可验证、可量化的简历内容。",
            "专题", "项目成果 STAR 简历 量化表达", order++));
        items.add(item(plan.getId(), 3, "成果沉淀与求职准备", totalWeeks,
            job.getTitle() + "模拟面试", "围绕岗位职责、技能差距和项目经历进行针对性演练。",
            "实战", job.getTitle() + " 模拟面试", order++));
        items.add(item(plan.getId(), 3, "成果沉淀与求职准备", totalWeeks,
            "技能画像与简历更新", "同步新增技能与项目证据，并重新进行人岗匹配。",
            "课程", "求职简历 技能画像 优化", order));
        enrichResources(items);
        planMapper.insertItems(items);
        return plan;
    }

    private void enrichResources(List<CandidateLearningPlanItem> items)
    {
        for (CandidateLearningPlanItem item : items)
        {
            LearningResourceCache resource = bilibiliResourceService.findFirst(item.getResourceKeyword());
            if (resource == null) continue;
            item.setResourceTitle(resource.getResourceTitle());
            item.setResourceUrl(resource.getResourceUrl());
            item.setResourceCover(resource.getResourceCover());
            item.setResourceSource(resource.getResourceSource());
        }
    }

    private List<CandidateLearningPlanItem> ensureResources(List<CandidateLearningPlanItem> items)
    {
        for (CandidateLearningPlanItem item : items)
        {
            if (hasText(item.getResourceUrl())
                && hasText(item.getResourceCover())
                && hasText(item.getResourceTitle())) continue;
            LearningResourceCache resource = bilibiliResourceService.findFirst(item.getResourceKeyword());
            if (resource == null) continue;
            item.setResourceTitle(resource.getResourceTitle());
            item.setResourceUrl(resource.getResourceUrl());
            item.setResourceCover(resource.getResourceCover());
            item.setResourceSource(resource.getResourceSource());
            planMapper.updateItemResource(item);
        }
        return items;
    }

    private boolean hasText(String value)
    {
        return value != null && !value.isBlank();
    }

    private CandidateLearningPlanItem item(Long planId, int stageNo, String stageName, int week,
        String task, String description, String resourceType, String keyword, int order)
    {
        CandidateLearningPlanItem item = new CandidateLearningPlanItem();
        item.setPlanId(planId);
        item.setStageNo(stageNo);
        item.setStageName(stageName);
        item.setWeekNo(week);
        item.setTaskName(task);
        item.setDescription(description);
        item.setResourceType(resourceType);
        item.setResourceKeyword(keyword);
        item.setResourceSource("bilibili");
        item.setEstimatedHours(BigDecimal.valueOf(2));
        item.setSortOrder(order);
        item.setStatus("not_started");
        item.setProgress(0);
        return item;
    }

    private String dimensionDescription(String name, String jobTitle)
    {
        return switch (name) {
            case "项目经验" -> "围绕岗位技能完成一个可运行项目，并记录架构、难点和量化结果。";
            case "工作经验" -> "通过完整需求、开发、测试和复盘流程补充可证明的工程经验。";
            case "学历要求" -> "补充专业认证、作品集和可验证的项目成果。";
            case "岗位方向" -> "理解" + jobTitle + "的岗位职责、业务场景和面试重点。";
            default -> "针对当前薄弱维度完成专项学习与实践。";
        };
    }

    private Map<String, Object> enrichStoredMatch(CandidateJobMatch match, Long userId)
    {
        JobPosition job = jobMapper.selectCurrentClusterById(match.getJobId());
        CandidateResume resume = resumeMapper.selectByIdAndUserId(match.getResumeId(), userId);
        CandidateLearningPlan plan = planMapper.selectByMatchIdAndUserId(match.getId(), userId);
        List<Map<String, Object>> dimensions = readDimensions(match.getDimensionScores());
        int currentScore = applyLearningProgress(dimensions, plan);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchId", match.getId());
        result.put("resumeId", match.getResumeId());
        result.put("jobId", match.getJobId());
        result.put("compositeScore", currentScore);
        result.put("baseCompositeScore", match.getCompositeScore());
        result.put("dimensionScores", dimensions);
        result.put("matchedSkills", readJson(match.getMatchedSkills()));
        result.put("missingSkills", readJson(match.getMissingSkills()));
        result.put("algorithmVersion", match.getAlgorithmVersion());
        result.put("matchedAt", match.getMatchedAt());
        result.put("job", job);
        result.put("resume", resume);
        result.put("plan", plan == null ? null : planResponse(plan));
        return result;
    }

    /**
     * 学习进度形成成长分，但不能替代真实工作经历、学历或最终技能认证。
     */
    private int applyLearningProgress(List<Map<String, Object>> dimensions, CandidateLearningPlan plan)
    {
        if (plan != null)
        {
            List<CandidateLearningPlanItem> items = planMapper.selectItemsByPlanId(plan.getId());
            double skillProgress = averageProgress(items, 1);
            double practiceProgress = averageProgress(items, 2);
            double outcomeProgress = averageProgress(items, 3);
            for (Map<String, Object> dimension : dimensions)
            {
                String name = String.valueOf(dimension.get("name"));
                int baseScore = ((Number) dimension.getOrDefault("score", 0)).intValue();
                int currentScore = switch (name)
                {
                    case "必备技能" -> Math.min(85, baseScore + clamp(skillProgress * 0.35));
                    case "项目经验" -> Math.min(80,
                        baseScore + clamp(practiceProgress * 0.20 + outcomeProgress * 0.05));
                    case "岗位方向" -> Math.min(90,
                        baseScore + clamp(skillProgress * 0.10 + practiceProgress * 0.05));
                    default -> baseScore;
                };
                dimension.put("baseScore", baseScore);
                dimension.put("score", currentScore);
            }
        }
        double weight = dimensions.stream().mapToDouble(
            item -> ((Number) item.getOrDefault("weight", 0D)).doubleValue()).sum();
        double weightedScore = dimensions.stream().mapToDouble(item ->
            ((Number) item.getOrDefault("score", 0)).doubleValue()
                * ((Number) item.getOrDefault("weight", 0D)).doubleValue()).sum();
        return weight == 0 ? 0 : clamp(weightedScore / weight);
    }

    private double averageProgress(List<CandidateLearningPlanItem> items, int stageNo)
    {
        return items.stream().filter(item -> item.getStageNo() != null && item.getStageNo() == stageNo)
            .map(CandidateLearningPlanItem::getProgress).filter(java.util.Objects::nonNull)
            .mapToInt(Integer::intValue).average().orElse(0D);
    }

    private Map<String, Object> toResult(CandidateJobMatch match, JobPosition job,
        CandidateResume resume, MatchCalculation calculation, CandidateLearningPlan plan)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matchId", match.getId());
        result.put("resumeId", match.getResumeId());
        result.put("jobId", match.getJobId());
        result.put("compositeScore", calculation.score);
        result.put("dimensionScores", calculation.dimensions);
        result.put("matchedSkills", calculation.matchedSkills);
        result.put("missingSkills", calculation.missingSkills);
        result.put("algorithmVersion", ALGORITHM_VERSION);
        result.put("matchedAt", match.getMatchedAt());
        result.put("job", job);
        result.put("resume", resume);
        result.put("plan", plan == null ? null : planResponse(plan));
        return result;
    }

    private Map<String, Object> planResponse(CandidateLearningPlan plan)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", plan.getId());
        result.put("matchId", plan.getMatchId());
        result.put("title", plan.getTitle());
        result.put("totalWeeks", plan.getTotalWeeks());
        result.put("status", plan.getStatus());
        result.put("startedAt", plan.getStartedAt());
        result.put("completedAt", plan.getCompletedAt());
        result.put("items", ensureResources(planMapper.selectItemsByPlanId(plan.getId())));
        return result;
    }

    private void addDimension(List<Map<String, Object>> dimensions, String name,
        double score, double weight, boolean available)
    {
        Map<String, Object> dimension = new LinkedHashMap<>();
        dimension.put("name", name);
        dimension.put("score", clamp(score));
        dimension.put("weight", weight);
        dimension.put("available", available);
        dimensions.add(dimension);
    }

    private boolean available(Map<String, Object> item)
    {
        return Boolean.TRUE.equals(item.get("available"));
    }

    private int clamp(double value)
    {
        return (int) Math.round(Math.max(0, Math.min(100, value)));
    }

    private double ratio(long count, long total)
    {
        return total == 0 ? 0 : (double) count / total * 100;
    }

    private List<String> parseArray(String value)
    {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try
        {
            List<Object> parsed = objectMapper.readValue(value, new TypeReference<List<Object>>() {});
            return parsed.stream().map(String::valueOf).map(String::trim).filter(v -> !v.isEmpty())
                .distinct().collect(Collectors.toList());
        }
        catch (Exception ignored)
        {
            return Arrays.stream(value.split("[,，、|\\n]")).map(String::trim)
                .map(v -> v.replaceAll("^[\\s\\\"'\\[]+|[\\s\\\"'\\]]+$", ""))
                .filter(v -> !v.isEmpty()).distinct().collect(Collectors.toList());
        }
    }

    private String normalize(String value)
    {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[\\s._-]+", "");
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

        String jobText = normalize(String.join(" ", Arrays.asList(
            job.getTitle(), job.getTags(), job.getIntroduction(), job.getJd(), job.getRequirements())));
        String resumeText = normalize(String.join(" ", Arrays.asList(
            resume.getTargetPositions(), resume.getSkills(), resume.getProfessionalSummary(),
            resume.getWorkExperience(), resume.getProjectExperience())));
        List<String> jobWords = DIRECTION_WORDS.stream()
            .filter(word -> jobText.contains(normalize(word))).distinct().collect(Collectors.toList());
        if (!jobWords.isEmpty())
        {
            long matched = jobWords.stream().filter(word -> resumeText.contains(normalize(word))).count();
            return ratio(matched, jobWords.size());
        }

        // 未命中方向词典时，用岗位标签/技能作为自动提取的关键词继续匹配。
        List<String> fallbackWords = requiredSkills.stream()
            .map(this::normalize).filter(word -> word.length() >= 2).distinct().collect(Collectors.toList());
        if (!fallbackWords.isEmpty())
        {
            long matched = fallbackWords.stream().filter(resumeText::contains).count();
            return ratio(matched, fallbackWords.size());
        }

        // 数据非常少时仍给出可解释的方向分：有相似目标岗位为匹配，否则暂无匹配证据。
        boolean relatedTarget = targets.stream().map(this::normalize)
            .anyMatch(target -> target.length() >= 2
                && (jobTitle.contains(target) || target.contains(jobTitle)));
        return relatedTarget ? 100D : 0D;
    }

    private String writeJson(Object value)
    {
        try { return objectMapper.writeValueAsString(value); }
        catch (Exception exception) { throw new IllegalStateException("匹配结果序列化失败", exception); }
    }

    private Object readJson(String value)
    {
        try { return value == null ? Collections.emptyList() : objectMapper.readValue(value, Object.class); }
        catch (Exception exception) { return Collections.emptyList(); }
    }

    private List<Map<String, Object>> readDimensions(String value)
    {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try
        {
            return objectMapper.readValue(value, new TypeReference<List<Map<String, Object>>>() {});
        }
        catch (Exception exception)
        {
            return new ArrayList<>();
        }
    }

    private List<String> readStrings(String value)
    {
        if (value == null || value.isBlank()) return new ArrayList<>();
        try
        {
            return objectMapper.readValue(value, new TypeReference<List<String>>() {});
        }
        catch (Exception exception)
        {
            return new ArrayList<>();
        }
    }

    private static class MatchCalculation
    {
        private final int score;
        private final List<Map<String, Object>> dimensions;
        private final List<String> matchedSkills;
        private final List<String> missingSkills;

        private MatchCalculation(int score, List<Map<String, Object>> dimensions,
            List<String> matchedSkills, List<String> missingSkills)
        {
            this.score = score;
            this.dimensions = dimensions;
            this.matchedSkills = matchedSkills;
            this.missingSkills = missingSkills;
        }
    }
}
