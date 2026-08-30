package org.iflytek.system.service.matching;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.springframework.stereotype.Component;

@Component
public class JobSkillResolver
{
    private final EmergingJobClusterMapper jobMapper;
    private final Map<String, ResolvedSkills> resolveCache = new ConcurrentHashMap<>();

    public JobSkillResolver(EmergingJobClusterMapper jobMapper)
    {
        this.jobMapper = jobMapper;
    }

    public ResolvedSkills resolveByTargetPositions(List<String> targetPositions)
    {
        if (targetPositions == null || targetPositions.isEmpty())
        {
            return ResolvedSkills.empty();
        }

        String cacheKey = String.join("|", targetPositions);
        return resolveCache.computeIfAbsent(cacheKey, k -> doResolve(targetPositions));
    }

    private ResolvedSkills doResolve(List<String> targetPositions)
    {
        Set<String> requiredSkills = new LinkedHashSet<>();
        Set<String> preferredSkills = new LinkedHashSet<>();
        List<Long> matchedJobIds = new ArrayList<>();
        List<String> matchedJobTitles = new ArrayList<>();

        List<JobPosition> matchedJobs = jobMapper.selectByJobNames(targetPositions);
        for (JobPosition job : matchedJobs)
        {
            if (job.getTags() != null && !job.getTags().isBlank())
            {
                for (String skill : parseSkills(job.getTags()))
                {
                    requiredSkills.add(skill);
                }
            }
            if (job.getRequirements() != null && !job.getRequirements().isBlank())
            {
                for (String skill : parseSkills(job.getRequirements()))
                {
                    preferredSkills.add(skill);
                }
            }
            matchedJobIds.add(job.getId());
            matchedJobTitles.add(job.getTitle());
        }

        return new ResolvedSkills(
            new ArrayList<>(requiredSkills),
            new ArrayList<>(preferredSkills),
            matchedJobIds,
            matchedJobTitles
        );
    }

    public void clearCache()
    {
        resolveCache.clear();
    }

    private List<String> parseSkills(String skillsStr)
    {
        List<String> skills = new ArrayList<>();
        if (skillsStr == null || skillsStr.isBlank()) return skills;

        String[] parts = skillsStr.split("[,，、;；|\\s]+");
        for (String part : parts)
        {
            String trimmed = part.trim();
            if (!trimmed.isEmpty())
            {
                trimmed = cleanedSkillLabel(trimmed);
                if (!trimmed.isEmpty()) skills.add(trimmed);
            }
        }
        return skills;
    }

    private static final Set<String> SKILL_TRUNCATE_WORDS = Set.of(
        "优秀", "良好", "出色", "较强",
        "进行", "实现", "完成", "负责", "参与", "主导",
        "能力", "水平", "素养",
        "数据清洗", "数据建模", "数据分析",
        "等大数据", "等技术", "等框架"
    );

    private String cleanedSkillLabel(String value)
    {
        if (value == null) return "";
        String cleaned = value.trim()
            .replaceFirst("^(?:精通|熟练掌握|熟练使用|熟悉|掌握|了解|具备|使用)\\s*", "")
            .trim();
        cleaned = cleaned
            .replaceAll("^[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+", "")
            .replaceAll("[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+$", "")
            .replaceAll("\\s+", " ")
            .trim();
        cleaned = fixUnmatchedBrackets(cleaned);
        cleaned = truncateSkillSuffix(cleaned);
        return cleaned;
    }

    private String truncateSkillSuffix(String value)
    {
        if (value == null || value.isBlank()) return value;
        for (String word : SKILL_TRUNCATE_WORDS)
        {
            int idx = value.indexOf(word);
            if (idx > 0 && idx <= 15)
            {
                String truncated = value.substring(0, idx).trim();
                if (truncated.length() >= 2 && truncated.length() <= 20)
                {
                    return truncated;
                }
            }
        }
        return value;
    }

    private String fixUnmatchedBrackets(String value)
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

    public static class ResolvedSkills
    {
        private final List<String> requiredSkills;
        private final List<String> preferredSkills;
        private final List<Long> matchedJobIds;
        private final List<String> matchedJobTitles;

        public ResolvedSkills(List<String> requiredSkills, List<String> preferredSkills,
                              List<Long> matchedJobIds, List<String> matchedJobTitles)
        {
            this.requiredSkills = requiredSkills;
            this.preferredSkills = preferredSkills;
            this.matchedJobIds = matchedJobIds;
            this.matchedJobTitles = matchedJobTitles;
        }

        public static ResolvedSkills empty()
        {
            return new ResolvedSkills(List.of(), List.of(), List.of(), List.of());
        }

        public List<String> getRequiredSkills() { return requiredSkills; }
        public List<String> getPreferredSkills() { return preferredSkills; }
        public List<Long> getMatchedJobIds() { return matchedJobIds; }
        public List<String> getMatchedJobTitles() { return matchedJobTitles; }
        public boolean hasMatchedJobs() { return !matchedJobIds.isEmpty(); }
    }
}