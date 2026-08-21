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
                skills.add(trimmed);
            }
        }
        return skills;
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