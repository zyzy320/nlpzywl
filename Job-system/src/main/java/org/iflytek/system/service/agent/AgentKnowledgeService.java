package org.iflytek.system.service.agent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 智能体固定知识问答检索服务。
 *
 * <p>固定规则放在 classpath JSON 中，岗位、简历、趋势等动态事实仍由原有
 * MySQL/Neo4j 查询提供。本服务只负责召回相关知识，不替代业务数据查询。</p>
 */
@Service
public class AgentKnowledgeService
{
    private static final Logger log = LoggerFactory.getLogger(AgentKnowledgeService.class);
    private static final String RESOURCE = "knowledge/agent_qa.json";
    private static final double MIN_SCORE = 0.58D;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile List<Map<String, Object>> entries = List.of();

    @PostConstruct
    public void loadKnowledge()
    {
        try (InputStream input = new ClassPathResource(RESOURCE).getInputStream())
        {
            List<Map<String, Object>> loaded = objectMapper.readValue(input,
                    new TypeReference<List<Map<String, Object>>>() {});
            entries = loaded == null ? List.of() : loaded.stream()
                    .filter(Objects::nonNull)
                    .filter(this::isPublished)
                    .collect(Collectors.toUnmodifiableList());
            log.info("智能体问答知识库加载完成：{} 条", entries.size());
        }
        catch (Exception e)
        {
            // 知识库加载失败不能影响原有 Agent 规则编排和大模型兜底能力。
            entries = List.of();
            log.warn("智能体问答知识库加载失败，暂不使用固定知识：{}", e.getMessage());
        }
    }

    /**
     * 按智能体类型和用户问题召回最多 3 条知识。
     * 返回 Map 是为了直接作为现有 Agent prompt 的 JSON 上下文，避免引入新的 DTO/API。
     */
    public Map<String, Object> retrieve(String agentType, String query)
    {
        String normalizedQuery = normalize(query);
        List<ScoredEntry> matched = new ArrayList<>();
        if (!normalizedQuery.isBlank())
        {
            for (Map<String, Object> entry : entries)
            {
                if (!supports(entry, agentType)) continue;
                double score = score(entry, normalizedQuery);
                if (score >= MIN_SCORE) matched.add(new ScoredEntry(entry, score));
            }
        }

        matched.sort(Comparator.comparingDouble(ScoredEntry::score).reversed());
        List<ScoredEntry> top = matched.stream().limit(3).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("matched", !top.isEmpty());
        result.put("score", top.isEmpty() ? 0D : round(top.get(0).score()));
        result.put("knowledgeIds", top.stream().map(item -> value(item.entry().get("id")))
                .filter(id -> !id.isBlank()).collect(Collectors.toList()));
        result.put("entries", top.stream().map(item -> publicEntry(item.entry(), item.score()))
                .collect(Collectors.toList()));
        result.put("notice", top.isEmpty()
                ? "未匹配到固定问答知识，只能依据真实业务数据回答；无法确认的内容必须明确说明。"
                : "以下固定知识仅作为回答依据，动态岗位、简历和趋势数据仍以系统查询结果为准。");
        return result;
    }

    private boolean supports(Map<String, Object> entry, String agentType)
    {
        List<String> types = stringList(entry.get("agentTypes"));
        return types.contains("all") || types.contains(value(agentType));
    }

    private double score(Map<String, Object> entry, String query)
    {
        double best = 0D;
        for (String question : stringList(entry.get("questions")))
        {
            String normalizedQuestion = normalize(question);
            if (normalizedQuestion.isBlank()) continue;
            if (query.equals(normalizedQuestion)) return 1D;
            if (query.contains(normalizedQuestion) || normalizedQuestion.contains(query)) best = Math.max(best, 0.88D);
        }

        List<String> keywords = stringList(entry.get("keywords"));
        if (!keywords.isEmpty())
        {
            long hits = keywords.stream().map(this::normalize)
                    .filter(keyword -> !keyword.isBlank() && query.contains(keyword)).count();
            if (hits > 0) best = Math.max(best, 0.55D + 0.4D * hits / keywords.size());
        }
        return Math.min(1D, best);
    }

    private Map<String, Object> publicEntry(Map<String, Object> entry, double score)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", value(entry.get("id")));
        result.put("intent", value(entry.get("intent")));
        result.put("answer", value(entry.get("answer")));
        result.put("answerMode", value(entry.get("answerMode")));
        result.put("facts", stringList(entry.get("facts")));
        result.put("source", entry.getOrDefault("source", Collections.emptyMap()));
        result.put("tags", stringList(entry.get("tags")));
        result.put("score", round(score));
        return result;
    }

    private boolean isPublished(Map<String, Object> entry)
    {
        return "published".equalsIgnoreCase(value(entry.get("status")));
    }

    private List<String> stringList(Object value)
    {
        if (!(value instanceof Collection<?> collection)) return List.of();
        return collection.stream().filter(Objects::nonNull).map(String::valueOf)
                .map(String::trim).filter(item -> !item.isBlank()).collect(Collectors.toList());
    }

    private String normalize(String value)
    {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT).replaceAll("[\\p{Punct}\\s，。！？；：、“”‘’（）【】]+", "");
    }

    private String value(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private double round(double value)
    {
        return Math.round(value * 100D) / 100D;
    }

    private record ScoredEntry(Map<String, Object> entry, double score) {}
}
