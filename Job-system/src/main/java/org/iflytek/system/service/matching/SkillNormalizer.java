package org.iflytek.system.service.matching;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** Normalizes aliases and extracts conservative, explainable skill mentions. */
@Component
public class SkillNormalizer
{
    private static final Map<String, List<String>> ALIASES = aliases();
    private static final Map<String, String> ALIAS_INDEX = aliasIndex();
    private static final Map<String, String> FAMILIES = families();
    private static final Set<String> TOKEN_SENSITIVE = Set.of(
        "java", "javascript", "typescript", "c", "c++", "c#", "go", "sql", "ai", "ml", "nlp");

    public String canonicalName(String value)
    {
        String cleaned = cleanSkillLabel(value);
        String key = normalizeKey(cleaned);
        if (key.isEmpty()) return "";
        return ALIAS_INDEX.getOrDefault(key, cleaned);
    }

    public String normalizeKey(String value)
    {
        return value == null ? "" : value.toLowerCase(Locale.ROOT)
            .replaceAll("[()（）\\s：:·.\\-_/]", "");
    }

    public boolean sameSkill(String left, String right)
    {
        String leftKey = normalizeKey(canonicalName(left));
        String rightKey = normalizeKey(canonicalName(right));
        return !leftKey.isEmpty() && leftKey.equals(rightKey);
    }

    public boolean relatedSkill(String left, String right)
    {
        String leftCanonical = canonicalName(left);
        String rightCanonical = canonicalName(right);
        if (sameSkill(leftCanonical, rightCanonical)) return false;
        String leftFamily = FAMILIES.get(normalizeKey(leftCanonical));
        String rightFamily = FAMILIES.get(normalizeKey(rightCanonical));
        return leftFamily != null && leftFamily.equals(rightFamily);
    }

    public List<String> normalizeDistinct(List<String> values)
    {
        Map<String, String> distinct = new LinkedHashMap<>();
        if (values == null) return new ArrayList<>();
        for (String value : values)
        {
            String canonical = canonicalName(value);
            String key = normalizeKey(canonical);
            if (!key.isEmpty()) distinct.putIfAbsent(key, canonical);
        }
        return new ArrayList<>(distinct.values());
    }

    public List<SkillEvidence> extractEvidence(String text, String source, int confidence)
    {
        List<SkillEvidence> evidence = new ArrayList<>();
        if (text == null || text.isBlank()) return evidence;
        Set<String> seen = new LinkedHashSet<>();
        for (Map.Entry<String, List<String>> entry : ALIASES.entrySet())
        {
            String canonical = entry.getKey();
            for (String alias : entry.getValue())
            {
                if (containsMention(text, alias))
                {
                    if (seen.add(normalizeKey(canonical)))
                    {
                        evidence.add(new SkillEvidence(canonical, source,
                            evidenceSnippet(text, alias), confidence));
                    }
                    break;
                }
            }
        }
        return evidence;
    }

    public List<SkillEvidence> extractEvidenceForSkills(String text, String source, int confidence,
        List<String> trackedSkills)
    {
        List<SkillEvidence> evidence = new ArrayList<>();
        if (text == null || text.isBlank() || trackedSkills == null) return evidence;
        for (String skill : normalizeDistinct(trackedSkills))
        {
            List<String> aliases = ALIASES.getOrDefault(canonicalName(skill), List.of(skill));
            for (String alias : aliases)
            {
                if (containsMention(text, alias))
                {
                    evidence.add(new SkillEvidence(canonicalName(skill), source,
                        evidenceSnippet(text, alias), confidence));
                    break;
                }
            }
        }
        return evidence;
    }

    public List<SkillEvidence> declaredEvidence(List<String> skills)
    {
        List<SkillEvidence> evidence = new ArrayList<>();
        for (String skill : normalizeDistinct(skills))
        {
            evidence.add(new SkillEvidence(skill, "skills", skill, 95));
        }
        return evidence;
    }

    @SafeVarargs
    public final List<SkillEvidence> mergeEvidence(List<SkillEvidence>... groups)
    {
        Map<String, SkillEvidence> merged = new LinkedHashMap<>();
        for (List<SkillEvidence> group : groups)
        {
            if (group == null) continue;
            for (SkillEvidence item : group)
            {
                String key = normalizeKey(item.skill());
                SkillEvidence current = merged.get(key);
                if (current == null || item.confidence() > current.confidence()) merged.put(key, item);
            }
        }
        return new ArrayList<>(merged.values());
    }

    private boolean containsMention(String text, String alias)
    {
        String lowerText = text.toLowerCase(Locale.ROOT);
        String lowerAlias = alias.toLowerCase(Locale.ROOT);
        String key = normalizeKey(alias);
        if (TOKEN_SENSITIVE.contains(key) || lowerAlias.matches("[a-z0-9+#.]+"))
        {
            String expression = "(?i)(?<![a-z0-9+#])" + Pattern.quote(lowerAlias)
                + "(?![a-z0-9+#])";
            return Pattern.compile(expression).matcher(lowerText).find();
        }
        return lowerText.contains(lowerAlias);
    }

    private String cleanSkillLabel(String value)
    {
        return value == null ? "" : value.trim()
            .replaceFirst("^(?:精通|熟练掌握|熟练使用|熟悉|掌握|了解|具备|使用)\\s*", "")
            .trim();
    }

    private String evidenceSnippet(String text, String alias)
    {
        String compact = text.replaceAll("\\s+", " ").trim();
        String lower = compact.toLowerCase(Locale.ROOT);
        int index = lower.indexOf(alias.toLowerCase(Locale.ROOT));
        if (index < 0) return compact.length() <= 120 ? compact : compact.substring(0, 120);
        int start = Math.max(0, index - 35);
        int end = Math.min(compact.length(), index + alias.length() + 55);
        return compact.substring(start, end);
    }

    private static Map<String, List<String>> aliases()
    {
        Map<String, List<String>> values = new LinkedHashMap<>();
        add(values, "Java", "java");
        add(values, "JavaScript", "javascript", "js");
        add(values, "TypeScript", "typescript", "ts");
        add(values, "Spring", "spring framework", "spring");
        add(values, "Spring Boot", "spring boot", "springboot");
        add(values, "Spring Cloud", "spring cloud", "springcloud");
        add(values, "MySQL", "mysql");
        add(values, "PostgreSQL", "postgresql", "postgres");
        add(values, "SQL", "sql");
        add(values, "Redis", "redis");
        add(values, "Python", "python");
        add(values, "Go", "golang", "go语言");
        add(values, "C++", "c++", "cpp");
        add(values, "C#", "c#", "csharp");
        add(values, "Vue", "vue.js", "vuejs", "vue");
        add(values, "React", "react.js", "reactjs", "react");
        add(values, "Docker", "docker");
        add(values, "Kubernetes", "kubernetes", "k8s");
        add(values, "Git", "git");
        add(values, "Linux", "linux");
        add(values, "大模型", "大语言模型", "大模型", "llm");
        add(values, "RAG", "检索增强生成", "rag");
        add(values, "Prompt", "提示词工程", "prompt engineering", "prompt");
        add(values, "Agent", "智能体", "agent");
        add(values, "机器学习", "machine learning", "机器学习");
        add(values, "深度学习", "deep learning", "深度学习");
        add(values, "NLP", "自然语言处理", "nlp");
        add(values, "数据分析", "数据分析", "data analysis");
        add(values, "云原生", "云原生", "cloud native");
        add(values, "需求分析", "需求分析");
        add(values, "产品规划", "产品规划");
        add(values, "PCB", "pcb");
        add(values, "嵌入式", "嵌入式");
        add(values, "STM32", "stm32");
        add(values, "ESP32", "esp32");
        return values;
    }

    private static void add(Map<String, List<String>> values, String canonical, String... aliases)
    {
        List<String> all = new ArrayList<>();
        all.add(canonical);
        all.addAll(Arrays.asList(aliases));
        values.put(canonical, all);
    }

    private static Map<String, String> aliasIndex()
    {
        Map<String, String> index = new LinkedHashMap<>();
        ALIASES.forEach((canonical, aliases) -> aliases.forEach(alias ->
            index.put(alias.toLowerCase(Locale.ROOT).replaceAll("[()（）\\s：:·.\\-_/]", ""), canonical)));
        return index;
    }

    private static Map<String, String> families()
    {
        Map<String, String> values = new LinkedHashMap<>();
        family(values, "spring", "Spring", "Spring Boot", "Spring Cloud");
        family(values, "relational-database", "SQL", "MySQL", "PostgreSQL");
        family(values, "frontend-framework", "Vue", "React");
        family(values, "llm-application", "大模型", "RAG", "Prompt", "Agent");
        family(values, "container", "Docker", "Kubernetes", "云原生");
        family(values, "embedded", "嵌入式", "STM32", "ESP32", "PCB");
        return values;
    }

    private static void family(Map<String, String> values, String family, String... skills)
    {
        for (String skill : skills)
        {
            values.put(skill.toLowerCase(Locale.ROOT).replaceAll("[()（）\\s：:·.\\-_/]", ""), family);
        }
    }
}
