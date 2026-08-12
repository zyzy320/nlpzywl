package org.iflytek.system.service.matching;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Shared, explainable person-job matching logic used by both product roles. */
@Component
public class UnifiedMatchEngine
{
    private static final double PARTIAL_CREDIT = 0.65D;
    private final SkillNormalizer skillNormalizer;

    public UnifiedMatchEngine(SkillNormalizer skillNormalizer)
    {
        this.skillNormalizer = skillNormalizer;
    }

    public MatchResult match(MatchInput input)
    {
        List<String> required = skillNormalizer.normalizeDistinct(input.getRequiredSkills());
        List<String> preferred = skillNormalizer.normalizeDistinct(input.getPreferredSkills());
        List<SkillEvidence> evidence = collectEvidence(input, required, preferred);
        List<String> candidateSkills = evidence.stream().map(SkillEvidence::skill)
            .collect(Collectors.toList());

        SkillClassification requiredResult = classify(required, candidateSkills);
        SkillClassification preferredResult = classify(preferred, candidateSkills);
        List<String> transferable = transferable(candidateSkills, required, preferred);

        List<Map<String, Object>> dimensions = new ArrayList<>();
        double requiredScore = coverageScore(requiredResult, required.size());
        addDimension(dimensions, "必备技能", requiredScore, 0.40D, !required.isEmpty());
        addDimension(dimensions, "加分技能", coverageScore(preferredResult, preferred.size()),
            0.10D, !preferred.isEmpty());

        int projectScore = projectEvidenceScore(input, required);
        boolean hasProjectData = hasText(input.getProjectExperience()) || hasText(input.getWorkExperience());
        addDimension(dimensions, "项目经验", projectScore, 0.20D,
            !required.isEmpty() && hasProjectData);

        Double requiredYears = requiredYears(input.getJobRequirements());
        BigDecimal workYears = input.getWorkYears();
        addDimension(dimensions, "工作经验",
            requiredYears == null || workYears == null ? 0D
                : workYears.doubleValue() / Math.max(requiredYears, 0.5D) * 100D,
            0.15D, requiredYears != null && workYears != null);

        Integer requiredEducation = educationRank(input.getJobRequirements());
        Integer candidateEducation = educationRank(input.getEducation());
        addDimension(dimensions, "学历要求",
            requiredEducation == null || candidateEducation == null ? 0D
                : (double) candidateEducation / requiredEducation * 100D,
            0.10D, requiredEducation != null && candidateEducation != null);

        addDimension(dimensions, "岗位方向", directionScore(input, requiredResult), 0.10D,
            hasText(input.getJobTitle()));
        dimensions.removeIf(item -> !Boolean.TRUE.equals(item.get("available")));

        MatchResult result = new MatchResult();
        result.setMatchedSkills(requiredResult.full);
        result.setPartialMatchedSkills(requiredResult.partial);
        result.setMissingSkills(requiredResult.missing);
        result.setMissingPreferredSkills(preferredResult.missing);
        result.setTransferableSkills(transferable);
        result.setSkillEvidence(evidence);
        result.setSkillCoverage(clamp(requiredScore));
        result.setDimensionScores(dimensions);
        result.setCompositeScore(weightedScore(dimensions));
        return result;
    }

    private List<SkillEvidence> collectEvidence(MatchInput input, List<String> required,
        List<String> preferred)
    {
        String declaredText = String.join(" ", input.getDeclaredSkills());
        List<String> tracked = new ArrayList<>(required);
        tracked.addAll(preferred);
        return skillNormalizer.mergeEvidence(
            skillNormalizer.declaredEvidence(input.getDeclaredSkills()),
            skillNormalizer.extractEvidence(declaredText, "skills", 94),
            skillNormalizer.extractEvidence(input.getProjectExperience(), "project", 90),
            skillNormalizer.extractEvidence(input.getWorkExperience(), "work", 86),
            skillNormalizer.extractEvidence(input.getProfessionalSummary(), "summary", 75),
            skillNormalizer.extractEvidenceForSkills(input.getProjectExperience(), "project", 90, tracked),
            skillNormalizer.extractEvidenceForSkills(input.getWorkExperience(), "work", 86, tracked),
            skillNormalizer.extractEvidenceForSkills(input.getProfessionalSummary(), "summary", 75, tracked));
    }

    private SkillClassification classify(List<String> requirements, List<String> candidateSkills)
    {
        SkillClassification result = new SkillClassification();
        for (String required : requirements)
        {
            boolean exact = candidateSkills.stream().anyMatch(skill ->
                skillNormalizer.sameSkill(required, skill));
            if (exact)
            {
                result.full.add(required);
                continue;
            }
            boolean related = candidateSkills.stream().anyMatch(skill ->
                skillNormalizer.relatedSkill(required, skill));
            if (related) result.partial.add(required);
            else result.missing.add(required);
        }
        return result;
    }

    private List<String> transferable(List<String> candidateSkills, List<String> required,
        List<String> preferred)
    {
        List<String> result = new ArrayList<>();
        for (String candidate : candidateSkills)
        {
            boolean used = required.stream().anyMatch(skill ->
                skillNormalizer.sameSkill(skill, candidate) || skillNormalizer.relatedSkill(skill, candidate))
                || preferred.stream().anyMatch(skill ->
                    skillNormalizer.sameSkill(skill, candidate) || skillNormalizer.relatedSkill(skill, candidate));
            if (!used) result.add(candidate);
            if (result.size() >= 3) break;
        }
        return result;
    }

    private double coverageScore(SkillClassification classification, int total)
    {
        return total == 0 ? 0D
            : (classification.full.size() + classification.partial.size() * PARTIAL_CREDIT) / total * 100D;
    }

    private int projectEvidenceScore(MatchInput input, List<String> required)
    {
        String projectText = String.join(" ", safe(input.getProjectExperience()), safe(input.getWorkExperience()));
        if (projectText.isBlank() || required.isEmpty()) return 0;
        List<String> projectSkills = skillNormalizer.mergeEvidence(
                skillNormalizer.extractEvidence(projectText, "project_or_work", 88),
                skillNormalizer.extractEvidenceForSkills(projectText, "project_or_work", 88, required))
            .stream().map(SkillEvidence::skill).collect(Collectors.toList());
        int full = 0;
        int partial = 0;
        for (String skill : required)
        {
            if (projectSkills.stream().anyMatch(value -> skillNormalizer.sameSkill(skill, value))) full++;
            else if (projectSkills.stream().anyMatch(value -> skillNormalizer.relatedSkill(skill, value))) partial++;
        }
        return clamp((full + partial * PARTIAL_CREDIT) / required.size() * 100D);
    }

    private double directionScore(MatchInput input, SkillClassification skills)
    {
        String jobTitle = normalizeText(input.getJobTitle());
        for (String target : input.getTargetPositions())
        {
            String normalizedTarget = normalizeText(target);
            if (normalizedTarget.length() >= 2 && (jobTitle.contains(normalizedTarget)
                || normalizedTarget.contains(jobTitle))) return 100D;
        }
        int total = skills.full.size() + skills.partial.size() + skills.missing.size();
        return total == 0 ? 0D
            : (skills.full.size() + skills.partial.size() * PARTIAL_CREDIT) / total * 100D;
    }

    private int weightedScore(List<Map<String, Object>> dimensions)
    {
        double totalWeight = dimensions.stream()
            .mapToDouble(item -> ((Number) item.get("weight")).doubleValue()).sum();
        if (totalWeight == 0D) return 0;
        double weighted = dimensions.stream().mapToDouble(item ->
            ((Number) item.get("score")).doubleValue()
                * ((Number) item.get("weight")).doubleValue()).sum();
        return clamp(weighted / totalWeight);
    }

    private void addDimension(List<Map<String, Object>> dimensions, String name, double score,
        double weight, boolean available)
    {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("score", clamp(score));
        item.put("weight", weight);
        item.put("available", available);
        dimensions.add(item);
    }

    private Double requiredYears(String value)
    {
        if (value == null) return null;
        Matcher range = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*[-~—至]\\s*(\\d+(?:\\.\\d+)?)\\s*年")
            .matcher(value);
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

    private int clamp(double value)
    {
        return (int) Math.round(Math.max(0D, Math.min(100D, value)));
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }
    private String safe(String value) { return value == null ? "" : value; }
    private String normalizeText(String value)
    {
        return safe(value).toLowerCase(Locale.ROOT).replaceAll("[\\s._-]+", "");
    }

    private static class SkillClassification
    {
        private final List<String> full = new ArrayList<>();
        private final List<String> partial = new ArrayList<>();
        private final List<String> missing = new ArrayList<>();
    }
}
