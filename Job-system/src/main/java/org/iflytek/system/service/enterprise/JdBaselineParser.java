package org.iflytek.system.service.enterprise;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** 可运行的基线解析器。后续可将这里替换为项目正式的NLP/大模型解析服务。 */
@Component
public class JdBaselineParser {
    private static final List<String> SKILLS = List.of("Java", "Python", "C++", "C#", "JavaScript", "TypeScript",
            "Vue", "React", "Spring Boot", "Spring Cloud", "MySQL", "Redis", "MongoDB", "Kafka", "Docker",
            "Kubernetes", "Linux", "Hadoop", "Spark", "Flink", "PyTorch", "TensorFlow", "OpenCV", "NLP",
            "机器学习", "深度学习", "物联网", "嵌入式", "数据分析", "数据仓库", "微服务", "Git");

    public Map<String, Object> parse(String text) {
        String source = text == null ? "" : text;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("job_name", extractTitle(source));
        out.put("education", extractEducation(source));
        out.put("experience", extractExperience(source));
        out.put("location", extractLocation(source));
        out.put("salary", extractSalary(source));
        out.put("responsibilities", extractResponsibilities(source));
        out.put("required_skills", extractSkills(source));
        out.put("preferred_skills", List.of());
        return out;
    }

    private String extractTitle(String text) {
        Matcher labelled = Pattern.compile("(?im)(?:职位名称|岗位名称|招聘职位|职位|岗位)\\s*[：:]\\s*([^\\r\\n，,；;]{2,40})").matcher(text);
        if (labelled.find()) return labelled.group(1).trim();
        for (String line : text.split("[\\r\\n]+")) {
            String value = line.trim();
            if (value.length() >= 2 && value.length() <= 35 && (value.contains("工程师") || value.contains("开发")
                    || value.contains("算法") || value.contains("分析师") || value.contains("架构师"))) return value;
        }
        return null;
    }

    private String extractEducation(String text) {
        if (text.contains("博士")) return "博士";
        if (text.contains("硕士") || text.contains("研究生")) return "硕士";
        if (text.contains("本科")) return "本科";
        if (text.contains("大专") || text.contains("专科")) return "大专";
        return null;
    }

    private Map<String, Object> extractExperience(String text) {
        Map<String, Object> value = new LinkedHashMap<>();
        Matcher range = Pattern.compile("(\\d{1,2})\\s*[-~—至到]\\s*(\\d{1,2})\\s*年").matcher(text);
        if (range.find()) {
            value.put("min_years", Integer.parseInt(range.group(1)));
            value.put("max_years", Integer.parseInt(range.group(2)));
            return value;
        }
        Matcher min = Pattern.compile("(\\d{1,2})\\s*年(?:以上|及以上|工作经验|经验)").matcher(text);
        value.put("min_years", min.find() ? Integer.parseInt(min.group(1)) : null);
        value.put("max_years", null);
        return value;
    }

    private String extractLocation(String text) {
        Matcher matcher = Pattern.compile("(?im)(?:工作地点|工作地址|地点)\\s*[：:]\\s*([^\\r\\n，,；;]{2,30})").matcher(text);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    private Map<String, Object> extractSalary(String text) {
        Map<String, Object> value = new LinkedHashMap<>();
        Matcher range = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*[-~—至]\\s*(\\d+(?:\\.\\d+)?)\\s*([kKwW万千]?)").matcher(text);
        if (range.find()) {
            value.put("min", Double.parseDouble(range.group(1)));
            value.put("max", Double.parseDouble(range.group(2)));
            value.put("unit", range.group(3).isEmpty() ? null : range.group(3).toLowerCase(Locale.ROOT));
        } else {
            value.put("min", null); value.put("max", null); value.put("unit", null);
        }
        return value;
    }

    private List<String> extractSkills(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> found = new ArrayList<>();
        for (String skill : SKILLS) if (lower.contains(skill.toLowerCase(Locale.ROOT))) found.add(skill);
        return found;
    }

    private List<String> extractResponsibilities(String text) {
        List<String> items = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?m)^\\s*(?:\\d+[.、]|[-•])\\s*([^\\r\\n]{6,100})").matcher(text);
        while (matcher.find() && items.size() < 10) items.add(matcher.group(1).trim());
        return items;
    }
}
