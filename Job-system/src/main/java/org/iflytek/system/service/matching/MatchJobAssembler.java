package org.iflytek.system.service.matching;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.iflytek.system.domain.CandidateResume;
import org.springframework.stereotype.Component;

/**
 * 两端唯一的人岗匹配输入装配入口。
 *
 * <p>企业端与求职者端过去各自拼装 {@link MatchInput}：岗位字段语义不同（把岗位要求条目当成优先技能）、
 * 简历技能声明宽度不同（求职者端只读 skills 字段）。相同引擎因此产出不同的分数。
 * 本类把岗位字段解析、必备技能兜底、目标岗位技能合并和简历技能声明固化为一条路径。</p>
 */
@Component
public class MatchJobAssembler
{
    /** 简历自由文本抽取技能的置信度，与企业端历史口径一致。 */
    private static final int RESUME_TEXT_CONFIDENCE = 80;

    private final UnifiedMatchEngine unifiedMatchEngine;
    private final SkillNormalizer skillNormalizer;
    private final JobSkillResolver jobSkillResolver;
    private final ObjectMapper objectMapper;

    public MatchJobAssembler(UnifiedMatchEngine unifiedMatchEngine, SkillNormalizer skillNormalizer,
        JobSkillResolver jobSkillResolver, ObjectMapper objectMapper)
    {
        this.unifiedMatchEngine = unifiedMatchEngine;
        this.skillNormalizer = skillNormalizer;
        this.jobSkillResolver = jobSkillResolver;
        this.objectMapper = objectMapper;
    }

    public MatchResult match(MatchJobSource job, CandidateResume resume)
    {
        return unifiedMatchEngine.match(input(job, resume));
    }

    public MatchInput input(MatchJobSource job, CandidateResume resume)
    {
        List<String> targetPositions = textList(resume.getTargetPositions());
        List<String> requirementBullets = textList(job.jobRequirements());

        LinkedHashSet<String> required = new LinkedHashSet<>(textList(job.requiredSkills()));
        LinkedHashSet<String> preferred = new LinkedHashSet<>(textList(job.preferredSkills()));
        if (required.isEmpty())
        {
            required.addAll(preferred);
            preferred.clear();
        }
        if (required.isEmpty()) required.addAll(requirementBullets);

        if (!targetPositions.isEmpty())
        {
            JobSkillResolver.ResolvedSkills resolved =
                jobSkillResolver.resolveByTargetPositions(targetPositions);
            if (resolved.hasMatchedJobs())
            {
                required.addAll(resolved.getRequiredSkills());
                preferred.addAll(resolved.getPreferredSkills());
            }
        }

        MatchInput input = new MatchInput();
        input.setJobTitle(job.jobTitle());
        input.setRequiredSkills(new ArrayList<>(required));
        input.setPreferredSkills(new ArrayList<>(preferred));
        input.setJobRequirements(job.jobRequirements());
        input.setJobDescription(job.jobDescription());
        input.setDeclaredSkills(declaredSkills(resume));
        input.setProfessionalSummary(resume.getProfessionalSummary());
        input.setProjectExperience(resume.getProjectExperience());
        input.setWorkExperience(resume.getWorkExperience());
        input.setEducation(join(resume.getEducation(), resume.getEducationExperience()));
        input.setWorkYears(resume.getWorkYears());
        input.setTargetPositions(targetPositions);
        return input;
    }

    /**
     * 简历声明的技能：显式 skills 字段加上从概览、项目、工作和教育经历中抽取的技能。
     * 只读 skills 字段会让同一份简历在两端得到不同的技能命中集。
     */
    public List<String> declaredSkills(CandidateResume resume)
    {
        List<String> skills = new ArrayList<>(textList(resume.getSkills()));
        String[] resumeTexts = { resume.getProfessionalSummary(), resume.getProjectExperience(),
            resume.getWorkExperience(), resume.getEducationExperience() };
        for (String text : resumeTexts)
        {
            for (SkillEvidence evidence : skillNormalizer.extractEvidence(
                text, "resume", RESUME_TEXT_CONFIDENCE))
            {
                skills.add(evidence.skill());
            }
        }
        return distinct(skills);
    }

    /** 解析岗位与简历里的 JSON 数组或分隔文本，兼容历史脏数据中的引号与项目符号。 */
    public List<String> textList(String raw)
    {
        List<String> values = new ArrayList<>();
        if (raw == null || raw.isBlank()) return values;
        try
        {
            for (Object item : objectMapper.readValue(raw, new TypeReference<List<Object>>() {}))
            {
                if (item instanceof Map<?, ?> map)
                {
                    String name = Objects.toString(map.get("name"), "").trim();
                    if (!name.isEmpty()) values.add(name);
                }
                else if (item != null && !String.valueOf(item).isBlank())
                {
                    values.add(String.valueOf(item).trim());
                }
            }
        }
        catch (Exception ignored)
        {
            for (String part : raw.split("[,，、|;；\\n]+"))
            {
                String cleaned = stripItemMarkers(part);
                if (!cleaned.isEmpty()) values.add(cleaned);
            }
        }
        return distinct(values);
    }

    private String stripItemMarkers(String part)
    {
        return part.replaceFirst("^\\s*(?:[-*•·]|\\d+[.、)])\\s*", "")
            .replaceAll("^[\\s\"'“”‘’\\[]+", "")
            .replaceAll("[\\s\"'“”‘’\\]]+$", "")
            .trim();
    }

    private List<String> distinct(List<String> values)
    {
        List<String> out = new ArrayList<>();
        List<String> keys = new ArrayList<>();
        for (String value : values)
        {
            if (value == null || value.isBlank()) continue;
            String key = skillNormalizer.normalizeKey(value.trim());
            if (key.isEmpty() || keys.contains(key)) continue;
            keys.add(key);
            out.add(value.trim());
        }
        return out;
    }

    private String join(String first, String second)
    {
        return String.join(" ", safe(first), safe(second));
    }

    private String safe(String value)
    {
        return value == null ? "" : value;
    }
}
