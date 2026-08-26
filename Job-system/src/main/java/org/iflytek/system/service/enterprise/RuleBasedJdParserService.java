package org.iflytek.system.service.enterprise;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * 可离线复现的正式JD解析器：文本清洗、段落识别、规则抽取、技能别名归一和证据留痕。
 * 不依赖大模型，不从金标准或数据库反查答案。
 */
@Service
public class RuleBasedJdParserService implements JdParserService {
    private static final Pattern ITEM_MARKER = Pattern.compile("(?:(?<=^)|(?<=[\\s；;。]))(?:[（(]?[一二三四五六七八九十]{1,3}[)）,.、]|[（(]?\\d{1,2}[)）,.、:：])\\s*");
    private static final Pattern TITLE_LABEL = Pattern.compile("(?i)(?:岗位名称|职位名称|招聘岗位|招聘职位|应聘职位|职位)\\s*[：:]\\s*([^\\r\\n；;，,]{2,50})");
    private static final Pattern LOCATION_LABEL = Pattern.compile("(?:工作地点|工作地址|上班地点|办公地点|职位地点|地址)\\s*[：:]\\s*([^\\r\\n；;]{2,80})");
    private static final Pattern EXPERIENCE_RANGE = Pattern.compile("([零一二三四五六七八九十两\\d]{1,3})\\s*(?:-|~|—|–|至|到)\\s*([零一二三四五六七八九十两\\d]{1,3})\\s*年");
    private static final Pattern EXPERIENCE_MIN = Pattern.compile("(?:至少|不低于|具有|具备|拥有)?\\s*([零一二三四五六七八九十两\\d]{1,3})\\s*年(?:及以上|以上|或以上|工作经验|相关经验|开发经验|经验)");
    private static final Pattern EXPERIENCE_MAX = Pattern.compile("([零一二三四五六七八九十两\\d]{1,3})\\s*年(?:以内|以下|不超过)");
    private static final Pattern SALARY_RANGE = Pattern.compile("(?i)(\\d+(?:\\.\\d+)?)\\s*(k|千|w|万|元)?\\s*(?:-|~|—|–|至|到)\\s*(\\d+(?:\\.\\d+)?)\\s*(k|千|w|万|元)?\\s*(?:/|每)?\\s*(月|年|天|日)?");
    private static final String MAJOR_TERM = "计算机科学与技术|计算机科学|计算机|软件工程|软件|电子信息工程|电子信息|电子工程|通信工程|通信|自动化|人工智能|数据科学与大数据技术|数据科学|数学|统计学|统计|信息安全|网络工程|物联网工程|机械工程|电气工程|控制科学与工程|控制工程|工商管理|市场营销|人力资源管理|财务管理|会计学|金融学|经济学|法学|英语";
    private static final Pattern MAJOR_PATTERN = Pattern.compile("(" + MAJOR_TERM + ")(\\s*(?:[、,，/]|以及|及|和|与|或)\\s*(" + MAJOR_TERM + "))*\\s*(?:等|及相关|相关)?专业");
    private static final Pattern ACTION_VERB = Pattern.compile("熟练掌握|熟练使用|熟练运用|精通|熟悉|掌握|了解|能够使用|能使用|会使用|使用|具备");
    private static final List<String> RESPONSIBILITY_HEADINGS = List.of("岗位职责", "工作职责", "职位职责", "核心职责", "工作内容", "职位描述", "岗位描述", "职位信息", "工作描述");
    private static final List<String> REQUIREMENT_HEADINGS = List.of("任职资格", "任职要求", "岗位要求", "职位要求", "招聘要求", "工作要求", "能力要求", "专业要求");
    private static final List<String> PREFERRED_HEADINGS = List.of("加分项", "加分技能", "优先条件", "优先考虑", "具备以下经验者优先", "以下条件优先");
    private static final Set<String> TITLE_SUFFIXES = Set.of("工程师", "开发", "架构师", "算法", "分析师", "研究员", "专家", "顾问", "经理", "总监", "技术支持", "产品经理");

    private static final LinkedHashMap<String, List<String>> SKILL_ALIASES = skillAliases();

    @Override
    public String version() { return "jd-rule-parser-v1.0"; }

    @Override
    public Map<String, Object> parse(String rawJd) {
        String text = preprocess(rawJd);
        Sections sections = splitSections(text);
        Evidence evidence = new Evidence(text);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("job_name", extractTitle(text, evidence));
        result.put("education", extractEducation(sections.requirementsOrAll(), evidence));
        result.put("major", extractMajor(sections.requirementsOrAll(), evidence));
        result.put("experience", extractExperience(sections.requirementsOrAll(), evidence));
        result.put("location", extractLocation(text, evidence));
        result.put("salary", extractSalary(text, evidence));
        result.put("responsibilities", extractResponsibilities(sections, evidence));
        SkillResult skills = extractSkills(text, sections);
        result.put("required_skills", skills.required);
        result.put("preferred_skills", skills.preferred);
        result.put("action_skills", skills.actionSkills);
        result.put("_evidence", evidence.values);
        result.put("_parser_version", version());
        return result;
    }

    private String preprocess(String value) {
        if (value == null) return "";
        return value.replace('\u3000', ' ')
                .replace("&nbsp;", " ").replace("&amp;", "&")
                .replaceAll("(?is)<script.*?</script>|<style.*?</style>", " ")
                .replaceAll("(?i)<br\\s*/?>|</p>|</li>", "\n")
                .replaceAll("(?s)<[^>]+>", " ")
                .replace('•', '●').replace('·', '●')
                .replaceAll("[\\t\\x0B\\f]+", " ")
                .replaceAll(" *\\r?\\n *", "\n")
                .replaceAll(" {2,}", " ").trim();
    }

    private Sections splitSections(String text) {
        List<HeadingHit> hits = new ArrayList<>();
        addHeadingHits(text, RESPONSIBILITY_HEADINGS, "responsibility", hits);
        addHeadingHits(text, REQUIREMENT_HEADINGS, "requirement", hits);
        addHeadingHits(text, PREFERRED_HEADINGS, "preferred", hits);
        hits.sort(Comparator.comparingInt(hit -> hit.start));
        String responsibilities = "", requirements = "", preferred = "";
        for (int i = 0; i < hits.size(); i++) {
            HeadingHit hit = hits.get(i);
            int end = i + 1 < hits.size() ? hits.get(i + 1).start : text.length();
            String content = text.substring(hit.end, end).trim();
            if ("responsibility".equals(hit.type) && responsibilities.isEmpty()) responsibilities = content;
            if ("requirement".equals(hit.type) && requirements.isEmpty()) requirements = content;
            if ("preferred".equals(hit.type) && preferred.isEmpty()) preferred = content;
        }
        if (responsibilities.isEmpty()) responsibilities = text;
        return new Sections(text, responsibilities, requirements, preferred);
    }

    private void addHeadingHits(String text, Collection<String> headings, String type, List<HeadingHit> hits) {
        for (String heading : headings) {
            Matcher matcher = Pattern.compile("(?i)(?:【|\\[)?" + Pattern.quote(heading) + "(?:】|\\])?\\s*[：:]?").matcher(text);
            while (matcher.find()) hits.add(new HeadingHit(type, matcher.start(), matcher.end()));
        }
    }

    private String extractTitle(String text, Evidence evidence) {
        Matcher labelled = TITLE_LABEL.matcher(text);
        if (labelled.find()) return evidence.record("job_name", cleanScalar(labelled.group(1)), labelled.start(1), labelled.end(1), "TITLE_LABEL");
        String first = text.split("[\\r\\n]", 2)[0].trim();
        first = first.replaceFirst("^(?:【|\\[)?(?:岗位职责|职位描述|工作职责|岗位描述)(?:】|\\])?[：:]?", "").trim();
        if (first.length() >= 2 && first.length() <= 40 && !first.matches("^(?:\\d+|[一二三四五六七八九十]+)[.、:：].*")
                && TITLE_SUFFIXES.stream().anyMatch(first::contains)) {
            return evidence.record("job_name", first, text.indexOf(first), text.indexOf(first) + first.length(), "TITLE_FIRST_LINE");
        }
        return null;
    }

    private String extractEducation(String text, Evidence evidence) {
        List<Map.Entry<String, Pattern>> rules = List.of(
                Map.entry("博士", Pattern.compile("博士(?:研究生)?(?:学历|学位)?(?:及以上|以上)?")),
                Map.entry("硕士", Pattern.compile("(?:硕士|研究生)(?:学历|学位)?(?:及以上|以上)?")),
                Map.entry("本科", Pattern.compile("(?:统招|全日制)?本科(?:学历|学位)?(?:及以上|以上)?|一本(?:及以上|以上)?")),
                Map.entry("大专", Pattern.compile("(?:大专|专科)(?:学历)?(?:及以上|以上)?")));
        for (Map.Entry<String, Pattern> rule : rules) {
            Matcher matcher = rule.getValue().matcher(text);
            if (matcher.find()) return evidence.record("education", rule.getKey(), matcher.start(), matcher.end(), "EDUCATION_LEVEL");
        }
        return null;
    }

    private List<String> extractMajor(String text, Evidence evidence) {
        Matcher matcher = MAJOR_PATTERN.matcher(text);
        if (!matcher.find()) return List.of();
        String matched = matcher.group();
        String majors = matched.replaceFirst("\\s*(?:等|及相关|相关)?专业$", "");
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String item : majors.split("\\s*(?:[、,，/]|以及|及|和|与|或)\\s*")) {
            if (!item.isBlank()) result.add(item.trim());
        }
        evidence.recordObject("major", matched, matcher.start(), matcher.end(), "MAJOR_RELATED");
        return new ArrayList<>(result);
    }

    private Map<String, Object> extractExperience(String text, Evidence evidence) {
        Map<String, Object> value = new LinkedHashMap<>();
        Integer min = null, max = null;
        Matcher range = EXPERIENCE_RANGE.matcher(text);
        if (range.find()) {
            min = chineseNumber(range.group(1)); max = chineseNumber(range.group(2));
            evidence.recordObject("experience", range.group(), range.start(), range.end(), "EXPERIENCE_RANGE");
        } else {
            Matcher minimum = EXPERIENCE_MIN.matcher(text);
            if (minimum.find()) {
                min = chineseNumber(minimum.group(1));
                evidence.recordObject("experience", minimum.group(), minimum.start(), minimum.end(), "EXPERIENCE_MIN");
            }
            Matcher maximum = EXPERIENCE_MAX.matcher(text);
            if (maximum.find()) {
                max = chineseNumber(maximum.group(1));
                evidence.recordObject("experience", maximum.group(), maximum.start(), maximum.end(), "EXPERIENCE_MAX");
            }
            if (Pattern.compile("应届(?:生|毕业生)|经验不限|工作经验不限|不限经验").matcher(text).find()) {
                min = 0; max = 0;
            }
        }
        value.put("min_years", min); value.put("max_years", max);
        return value;
    }

    private String extractLocation(String text, Evidence evidence) {
        Matcher matcher = LOCATION_LABEL.matcher(text);
        if (matcher.find()) return evidence.record("location", cleanScalar(matcher.group(1)), matcher.start(1), matcher.end(1), "LOCATION_LABEL");
        Matcher compact = Pattern.compile("(?:工作地|坐标)\\s*[：:]\\s*([^\\r\\n；;]{2,60})").matcher(text);
        return compact.find() ? evidence.record("location", cleanScalar(compact.group(1)), compact.start(1), compact.end(1), "LOCATION_COMPACT") : null;
    }

    private Map<String, Object> extractSalary(String text, Evidence evidence) {
        Map<String, Object> value = new LinkedHashMap<>();
        Matcher matcher = SALARY_RANGE.matcher(text);
        Integer min = null, max = null; String unit = "元/月";
        while (matcher.find()) {
            String token = matcher.group();
            String magnitude = matcher.group(4) != null ? matcher.group(4) : matcher.group(2);
            if (!looksLikeSalary(text, matcher.start(), matcher.end(), magnitude)) continue;
            BigDecimal factor = salaryFactor(magnitude);
            String period = matcher.group(5);
            BigDecimal low = new BigDecimal(matcher.group(1)).multiply(factor);
            BigDecimal high = new BigDecimal(matcher.group(3)).multiply(factor);
            if ("年".equals(period)) { unit = "元/年"; }
            else if ("天".equals(period) || "日".equals(period)) { unit = "元/天"; }
            min = low.setScale(0, RoundingMode.HALF_UP).intValue();
            max = high.setScale(0, RoundingMode.HALF_UP).intValue();
            evidence.recordObject("salary", token, matcher.start(), matcher.end(), "SALARY_RANGE");
            break;
        }
        value.put("min", min); value.put("max", max); value.put("unit", unit);
        return value;
    }

    private boolean looksLikeSalary(String text, int start, int end, String magnitude) {
        if (magnitude != null) return true;
        String context = text.substring(Math.max(0, start - 8), Math.min(text.length(), end + 8));
        return context.contains("薪") || context.contains("工资") || context.contains("待遇");
    }

    private BigDecimal salaryFactor(String magnitude) {
        if (magnitude == null) return BigDecimal.ONE;
        return switch (magnitude.toLowerCase(Locale.ROOT)) {
            case "k", "千" -> BigDecimal.valueOf(1000);
            case "w", "万" -> BigDecimal.valueOf(10000);
            default -> BigDecimal.ONE;
        };
    }

    private List<String> extractResponsibilities(Sections sections, Evidence evidence) {
        String source = sections.responsibilities;
        String normalized = ITEM_MARKER.matcher(source.replace("●", "\n● ")).replaceAll("\n");
        String[] fragments = normalized.split("\\n+|(?<=[；;])");
        List<String> result = new ArrayList<>();
        for (String fragment : fragments) {
            String item = fragment.replaceFirst("^[●\\-–—*\\s]+", "").trim();
            item = item.replaceFirst("^(?:岗位职责|工作职责|职位职责|核心职责|工作内容|职位描述)[：:]?", "").trim();
            item = item.replaceFirst("[；;]$", "").trim();
            if (item.length() < 4 || isHeading(item)) continue;
            if (result.stream().noneMatch(item::equals)) result.add(item);
            if (result.size() >= 12) break;
        }
        if (!result.isEmpty()) evidence.recordObject("responsibilities", String.valueOf(result.size()), 0, Math.min(source.length(), sections.all.length()), "RESPONSIBILITY_SECTION_ITEMS");
        return result;
    }

    private boolean isHeading(String item) {
        return RESPONSIBILITY_HEADINGS.contains(item) || REQUIREMENT_HEADINGS.contains(item) || PREFERRED_HEADINGS.contains(item);
    }

    private SkillResult extractSkills(String text, Sections sections) {
        LinkedHashSet<String> required = new LinkedHashSet<>();
        LinkedHashSet<String> preferred = new LinkedHashSet<>();
        LinkedHashSet<String> actionSkills = new LinkedHashSet<>();
        String requiredText = sections.requirements.isBlank() ? text : sections.requirements;
        String preferredText = sections.preferred;
        for (Map.Entry<String, List<String>> entry : SKILL_ALIASES.entrySet()) {
            boolean inPreferred = containsAlias(preferredText, entry.getValue());
            boolean inRequired = containsAlias(requiredText, entry.getValue());
            boolean anywhere = containsAlias(text, entry.getValue());
            if (inPreferred) preferred.add(entry.getKey());
            else if (inRequired || anywhere) required.add(entry.getKey());
            String action = actionSkill(text, entry.getKey(), entry.getValue());
            if (inPreferred || inRequired || anywhere) {
                actionSkills.add(action == null ? "了解" + entry.getKey() : action);
            }
        }
        return new SkillResult(new ArrayList<>(required), new ArrayList<>(preferred), new ArrayList<>(actionSkills));
    }

    private String actionSkill(String text, String standard, List<String> aliases) {
        for (String alias : aliases) {
            Matcher skillMatcher = aliasPattern(alias).matcher(text);
            while (skillMatcher.find()) {
                int clauseStart = skillMatcher.start();
                while (clauseStart > 0 && "，,。；;：:\n\r".indexOf(text.charAt(clauseStart - 1)) < 0) clauseStart--;
                String prefix = text.substring(clauseStart, skillMatcher.start());
                Matcher verbMatcher = ACTION_VERB.matcher(prefix);
                String verb = null;
                int verbEnd = -1;
                while (verbMatcher.find()) {
                    verb = verbMatcher.group();
                    verbEnd = verbMatcher.end();
                }
                if (verb != null && prefix.length() - verbEnd <= 30) return verb + standard;
            }
        }
        return null;
    }

    private boolean containsAlias(String text, List<String> aliases) {
        if (text == null || text.isBlank()) return false;
        for (String alias : aliases) {
            if (aliasPattern(alias).matcher(text).find()) return true;
        }
        return false;
    }

    private Pattern aliasPattern(String alias) {
        String boundary = alias.matches("[A-Za-z0-9+#.\\-]+")
                ? "(?i)(?<![A-Za-z0-9])" + Pattern.quote(alias) + "(?![A-Za-z0-9])"
                : Pattern.quote(alias);
        return Pattern.compile(boundary);
    }

    private String cleanScalar(String value) {
        return value == null ? null : value.replaceAll("^[\\s【】\\[\\]]+|[\\s；;。]+$", "").trim();
    }

    private int chineseNumber(String value) {
        if (value.matches("\\d+")) return Integer.parseInt(value);
        if ("零".equals(value)) return 0;
        if ("两".equals(value)) return 2;
        String digits = "零一二三四五六七八九";
        if (value.contains("十")) {
            String[] parts = value.split("十", -1);
            int tens = parts[0].isEmpty() ? 1 : digits.indexOf(parts[0].charAt(0));
            int ones = parts.length < 2 || parts[1].isEmpty() ? 0 : digits.indexOf(parts[1].charAt(0));
            return tens * 10 + ones;
        }
        return digits.indexOf(value.charAt(0));
    }

    private static LinkedHashMap<String, List<String>> skillAliases() {
        LinkedHashMap<String, List<String>> map = new LinkedHashMap<>();
        add(map, "Java", "Java"); add(map, "Python", "Python"); add(map, "C++", "C++", "CPP"); add(map, "C", "C语言");
        add(map, "C#", "C#", "C Sharp"); add(map, "Go", "Golang", "Go语言"); add(map, "JavaScript", "JavaScript", "JS");
        add(map, "TypeScript", "TypeScript", "TS"); add(map, "SQL", "SQL"); add(map, "Shell", "Shell", "Bash");
        add(map, "Spring Boot", "Spring Boot", "SpringBoot", "spring-boot"); add(map, "Spring Cloud", "Spring Cloud", "SpringCloud", "spring-cloud");
        add(map, "MyBatis", "MyBatis", "Mybatis"); add(map, "Vue", "Vue", "Vue.js", "Vue3"); add(map, "React", "React", "React.js");
        add(map, "MySQL", "MySQL"); add(map, "PostgreSQL", "PostgreSQL", "Postgres", "PG数据库"); add(map, "Oracle", "Oracle");
        add(map, "Redis", "Redis"); add(map, "MongoDB", "MongoDB", "Mongo"); add(map, "Elasticsearch", "Elasticsearch", "ElasticSearch", "ES搜索");
        add(map, "Kafka", "Kafka"); add(map, "RocketMQ", "RocketMQ", "Rocket MQ"); add(map, "RabbitMQ", "RabbitMQ", "Rabbit MQ");
        add(map, "Hadoop", "Hadoop"); add(map, "Spark", "Spark"); add(map, "Flink", "Flink"); add(map, "Hive", "Hive"); add(map, "HBase", "HBase");
        add(map, "Docker", "Docker"); add(map, "Kubernetes", "Kubernetes", "K8s"); add(map, "Linux", "Linux"); add(map, "Git", "Git"); add(map, "DevOps", "DevOps");
        add(map, "AI", "AI", "人工智能"); add(map, "机器学习", "机器学习", "Machine Learning"); add(map, "深度学习", "深度学习", "Deep Learning");
        add(map, "数据分析", "数据分析"); add(map, "数据挖掘", "数据挖掘"); add(map, "数据治理", "数据治理"); add(map, "数据仓库", "数据仓库", "数仓");
        add(map, "NLP", "NLP", "自然语言处理"); add(map, "计算机视觉", "计算机视觉", "Computer Vision"); add(map, "OpenCV", "OpenCV");
        add(map, "PyTorch", "PyTorch", "Pytorch"); add(map, "TensorFlow", "TensorFlow", "Tensorflow"); add(map, "Scikit-learn", "Scikit-learn", "sklearn");
        add(map, "LLM", "LLM", "大语言模型", "大模型"); add(map, "RAG", "RAG", "检索增强生成"); add(map, "Agent", "Agent", "智能体");
        add(map, "多模态", "多模态"); add(map, "强化学习", "强化学习"); add(map, "知识图谱", "知识图谱"); add(map, "向量数据库", "向量数据库");
        add(map, "ROS", "ROS", "ROS2"); add(map, "SLAM", "SLAM"); add(map, "嵌入式", "嵌入式"); add(map, "RTOS", "RTOS", "实时操作系统");
        add(map, "MCU", "MCU", "STM32", "GD32"); add(map, "FPGA", "FPGA"); add(map, "ASIC", "ASIC"); add(map, "SoC", "SoC");
        add(map, "芯片", "芯片", "集成电路", "半导体"); add(map, "PCB", "PCB"); add(map, "BOM", "BOM");
        add(map, "CAN", "CAN总线", "CAN协议"); add(map, "RS485", "RS485", "RS-485"); add(map, "MQTT", "MQTT"); add(map, "Modbus", "Modbus");
        add(map, "CUDA", "CUDA"); add(map, "微服务", "微服务"); add(map, "分布式系统", "分布式系统", "分布式");
        return map;
    }

    private static void add(Map<String, List<String>> map, String standard, String... aliases) { map.put(standard, Arrays.asList(aliases)); }

    private record HeadingHit(String type, int start, int end) { }
    private record SkillResult(List<String> required, List<String> preferred, List<String> actionSkills) { }
    private record Sections(String all, String responsibilities, String requirements, String preferred) {
        String requirementsOrAll() { return requirements.isBlank() ? all : requirements; }
    }

    private static class Evidence {
        final String source;
        final Map<String, Object> values = new LinkedHashMap<>();
        Evidence(String source) { this.source = source; }
        String record(String field, String value, int start, int end, String rule) {
            if (value != null) recordObject(field, source.substring(Math.max(0, start), Math.min(source.length(), end)), start, end, rule);
            return value;
        }
        void recordObject(String field, String text, int start, int end, String rule) {
            Map<String, Object> item = new LinkedHashMap<>(); item.put("text", text); item.put("start", start); item.put("end", end); item.put("rule", rule); values.put(field, item);
        }
    }
}
