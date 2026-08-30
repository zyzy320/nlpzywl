package org.iflytek.system.service.matching;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SkillNormalizer
{
    private static final Map<String, List<String>> ALIASES = aliases();
    private static final Map<String, String> ALIAS_INDEX = aliasIndex();
    private static final Map<String, String> FAMILIES = families();
    private static final Set<String> TOKEN_SENSITIVE = Set.of(
        "java", "javascript", "typescript", "c", "c++", "c#", "go", "sql", "ai", "ml", "nlp", "r", "py", "cs", "cpp");

    private final Map<String, Pattern> compiledPatternCache = new ConcurrentHashMap<>();
    private final Map<String, List<String>> extractCache = new ConcurrentHashMap<>();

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
        if (leftFamily != null && leftFamily.equals(rightFamily)) return true;
        return isCrossFamilyRelated(leftCanonical, rightCanonical);
    }

    private boolean isCrossFamilyRelated(String left, String right)
    {
        Set<String> aiGroup = Set.of("AI", "机器学习", "深度学习", "NLP", "CV", "大模型", "RAG", "Agent", "LangChain", "Prompt");
        Set<String> javaGroup = Set.of("Java", "Spring", "Spring Boot", "Spring Cloud", "MyBatis", "JVM", "Dubbo", "Netty");
        Set<String> frontendGroup = Set.of("Vue", "React", "Angular", "Next.js", "Nuxt", "JavaScript", "TypeScript", "HTML5", "CSS3");
        Set<String> dbGroup = Set.of("MySQL", "PostgreSQL", "Oracle", "SQL Server", "MongoDB", "Redis", "Elasticsearch");
        Set<String> devopsGroup = Set.of("Docker", "Kubernetes", "Jenkins", "Git", "Linux", "Nginx", "Tomcat");
        Set<String> designGroup = Set.of("CATIA", "SolidWorks", "AutoCAD", "CAD", "ANSYS", "仿真", "建模", "机械设计", "结构设计");
        
        if (aiGroup.contains(left) && aiGroup.contains(right)) return true;
        if (javaGroup.contains(left) && javaGroup.contains(right)) return true;
        if (frontendGroup.contains(left) && frontendGroup.contains(right)) return true;
        if (dbGroup.contains(left) && dbGroup.contains(right)) return true;
        if (devopsGroup.contains(left) && devopsGroup.contains(right)) return true;
        if (designGroup.contains(left) && designGroup.contains(right)) return true;
        
        return false;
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
        String lowerText = text.toLowerCase(Locale.ROOT);
        
        for (Map.Entry<String, List<String>> entry : ALIASES.entrySet())
        {
            String canonical = entry.getKey();
            boolean found = false;
            for (String alias : entry.getValue())
            {
                if (containsMentionFast(lowerText, alias))
                {
                    if (seen.add(normalizeKey(canonical)))
                    {
                        evidence.add(new SkillEvidence(canonical, source,
                            evidenceSnippet(text, alias), confidence));
                    }
                    found = true;
                    break;
                }
            }
        }
        evidence.addAll(extractFuzzyEvidence(text, source, confidence, seen));
        return evidence;
    }

    private List<SkillEvidence> extractFuzzyEvidence(String text, String source, int confidence, Set<String> seen)
    {
        List<SkillEvidence> evidence = new ArrayList<>();
        String lowerText = text.toLowerCase(Locale.ROOT);
        
        Map<String, List<String>> fuzzyPatterns = new LinkedHashMap<>();
        fuzzyPatterns.put("AI", List.of("人工智能", "ai技术", "ai应用", "ai系统"));
        fuzzyPatterns.put("机器学习", List.of("machine learning", "ml算法", "ml模型"));
        fuzzyPatterns.put("深度学习", List.of("deep learning", "dl模型", "神经网络"));
        fuzzyPatterns.put("大模型", List.of("llm", "large language", "foundation model", "基座模型"));
        fuzzyPatterns.put("RAG", List.of("retrieval augmented", "检索增强"));
        fuzzyPatterns.put("Agent", List.of("ai agent", "智能体", "autonomous agent"));
        fuzzyPatterns.put("NLP", List.of("自然语言处理", "nlp技术", "文本分析"));
        fuzzyPatterns.put("CV", List.of("计算机视觉", "cv技术", "图像识别", "目标检测"));
        fuzzyPatterns.put("Python", List.of("python开发", "python编程", "python脚本"));
        fuzzyPatterns.put("Java", List.of("java开发", "java编程", "java后端", "java ee"));
        fuzzyPatterns.put("前端", List.of("前端开发", "前端工程师", "frontend"));
        fuzzyPatterns.put("后端", List.of("后端开发", "后端工程师", "backend"));
        fuzzyPatterns.put("全栈", List.of("全栈开发", "全栈工程师", "full stack"));
        fuzzyPatterns.put("算法", List.of("算法工程师", "algo", "algorithm"));
        fuzzyPatterns.put("数据", List.of("数据分析", "data analysis"));
        fuzzyPatterns.put("运维", List.of("运维工程师", "sre", "devops"));
        fuzzyPatterns.put("测试", List.of("测试工程师", "qa", "质量保证"));
        fuzzyPatterns.put("架构", List.of("架构师", "architecture", "系统架构"));
        fuzzyPatterns.put("产品", List.of("产品经理", "product", "pm"));
        fuzzyPatterns.put("设计", List.of("设计师", "designer", "ui/ux"));
        
        for (Map.Entry<String, List<String>> entry : fuzzyPatterns.entrySet())
        {
            String canonical = entry.getKey();
            if (seen.contains(normalizeKey(canonical))) continue;
            
            for (String pattern : entry.getValue())
            {
                if (lowerText.contains(pattern.toLowerCase(Locale.ROOT)))
                {
                    if (seen.add(normalizeKey(canonical)))
                    {
                        evidence.add(new SkillEvidence(canonical, source,
                            evidenceSnippet(text, pattern), confidence - 10));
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
        String lowerText = text.toLowerCase(Locale.ROOT);
        for (String skill : normalizeDistinct(trackedSkills))
        {
            List<String> aliases = ALIASES.getOrDefault(canonicalName(skill), List.of(skill));
            for (String alias : aliases)
            {
                if (containsMentionFast(lowerText, alias))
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

    private boolean containsMentionFast(String lowerText, String alias)
    {
        String lowerAlias = alias.toLowerCase(Locale.ROOT);
        String key = normalizeKey(alias);
        if (TOKEN_SENSITIVE.contains(key) || lowerAlias.matches("[a-z0-9+#.]+"))
        {
            String patternKey = "WORD_" + lowerAlias;
            Pattern pattern = compiledPatternCache.computeIfAbsent(patternKey, k ->
                Pattern.compile("(?i)(?<![a-z0-9+#])" + Pattern.quote(lowerAlias) + "(?![a-z0-9+#])"));
            return pattern.matcher(lowerText).find();
        }
        return lowerText.contains(lowerAlias);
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

    private static final Set<String> SKILL_TRUNCATE_WORDS = Set.of(
        "优秀", "良好", "出色", "较强",
        "进行", "实现", "完成", "负责", "参与", "主导",
        "能力", "水平", "素养",
        "数据清洗", "数据建模", "数据分析",
        "等大数据", "等技术", "等框架"
    );

    private String cleanSkillLabel(String value) {
        if (value == null) return "";

        // 1. 基础清洗：去掉前缀描述词 + 去掉末尾版本号
        String cleaned = value.trim()
                .replaceFirst("^(?:熟练掌握|熟练使用|熟练运用|熟练操作|深入理解|能够独立|能熟练|能使用|精通|熟悉|掌握|了解|具备|使用|负责|参与)\\s*", "")
                .replaceFirst("\\s*[vV]?\\d+(?:\\.\\d+){0,2}\\s*$", "")
                .trim();

        // 2. 移除首尾的标点、空格、引号等特殊字符
        cleaned = cleaned
                .replaceAll("^[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+", "")
                .replaceAll("[\\s\"'「」『』、，。.!！?？;；:：\\[\\]()（）]+$", "")
                .replaceAll("\\s+", " ")
                .trim();

        // 3. 后续自定义逻辑（修复括号、截断后缀等）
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
        add(values, "Java", "java", "j2ee", "j2se");
        add(values, "JavaScript", "javascript", "js", "ecmascript");
        add(values, "TypeScript", "typescript", "ts");
        add(values, "Spring", "spring framework", "spring");
        add(values, "Spring Boot", "spring boot", "springboot");
        add(values, "Spring Cloud", "spring cloud", "springcloud");
        add(values, "Spring Security", "spring security", "springsecurity", "oauth2");
        add(values, "MyBatis", "mybatis", "ibatis");
        add(values, "JPA", "jpa", "hibernate", "hibernate框架");
        add(values, "Maven", "maven");
        add(values, "Gradle", "gradle");
        add(values, "MySQL", "mysql", "mysql数据库");
        add(values, "PostgreSQL", "postgresql", "postgres", "pg");
        add(values, "Oracle", "oracle", "oracle数据库");
        add(values, "SQL Server", "sql server", "sqlserver", "mssql");
        add(values, "MongoDB", "mongodb", "mongo");
        add(values, "Redis", "redis", "redis缓存");
        add(values, "Elasticsearch", "elasticsearch", "es", "es搜索");
        add(values, "Kafka", "kafka");
        add(values, "RabbitMQ", "rabbitmq", "rabbit", "消息队列");
        add(values, "RocketMQ", "rocketmq");
        add(values, "Zookeeper", "zookeeper", "zk");
        add(values, "Nginx", "nginx", "nginx配置");
        add(values, "Tomcat", "tomcat", "tomcat服务器");
        add(values, "Dubbo", "dubbo", "dubbo框架");
        add(values, "gRPC", "grpc");
        add(values, "Netty", "netty");
        add(values, "Python", "python", "py");
        add(values, "Java Swing", "java swing", "swing", "awt");
        add(values, "Go", "golang", "go语言", "golang");
        add(values, "Rust", "rust", "rust语言");
        add(values, "C++", "c++", "cpp", "cplusplus");
        add(values, "C#", "c#", "csharp", ".net", ".net框架");
        add(values, "PHP", "php");
        add(values, "Ruby", "ruby");
        add(values, "Swift", "swift", "swift语言");
        add(values, "Kotlin", "kotlin");
        add(values, "Scala", "scala");
        add(values, "Vue", "vue.js", "vuejs", "vue");
        add(values, "React", "react.js", "reactjs", "react");
        add(values, "Angular", "angular", "angularjs", "ng");
        add(values, "Svelte", "svelte");
        add(values, "Next.js", "next.js", "nextjs", "next");
        add(values, "Nuxt", "nuxt", "nuxtjs");
        add(values, "TypeScript", "typescript", "ts");
        add(values, "HTML5", "html5", "html", "html标签");
        add(values, "CSS3", "css3", "css", "css样式");
        add(values, "Webpack", "webpack");
        add(values, "Vite", "vite");
        add(values, "Node.js", "node.js", "nodejs", "node");
        add(values, "Express", "express", "express框架");
        add(values, "Docker", "docker", "docker容器");
        add(values, "Kubernetes", "kubernetes", "k8s", "k8s集群");
        add(values, "Jenkins", "jenkins", "持续集成", "ci/cd");
        add(values, "Git", "git", "git版本控制");
        add(values, "GitLab", "gitlab");
        add(values, "GitHub", "github", "github");
        add(values, "Linux", "linux", "linux系统");
        add(values, "Windows", "windows");
        add(values, "Nginx", "nginx", "nginx反向代理");
        add(values, "AI", "ai", "人工智能", "artificial intelligence");
        add(values, "大模型", "大语言模型", "大模型", "llm", "large language model");
        add(values, "LLM", "llm", "large language model");
        add(values, "Transformer", "transformer", "transformers");
        add(values, "BERT", "bert");
        add(values, "GPT", "gpt", "gpt-3", "gpt-4");
        add(values, "LLaMA", "llama", "llama2", "llama3");
        add(values, "CLIP", "clip", "contrastive language-image pre-training");
        add(values, "LoRA", "lora", "low-rank adaptation");
        add(values, "模型量化", "模型量化", "量化", "quantization", "model quantization");
        add(values, "Shell", "shell", "bash", "shell脚本");
        add(values, "Pandas", "pandas");
        add(values, "NumPy", "numpy");
        add(values, "RAG", "检索增强生成", "rag", "retrieval augmented generation");
        add(values, "Prompt", "提示词工程", "prompt engineering", "prompt");
        add(values, "Prompt Engineering", "提示词工程", "prompt engineering");
        add(values, "Agent", "智能体", "agent", "ai agent");
        add(values, "REST API", "rest api", "restful api", "rest接口");
        add(values, "多模态模型API", "多模态模型api", "多模态模型接口", "multimodal model api");
        add(values, "机器学习", "machine learning", "机器学习", "ml");
        add(values, "深度学习", "deep learning", "深度学习", "dl");
        add(values, "NLP", "自然语言处理", "nlp", "natural language processing");
        add(values, "CV", "计算机视觉", "cv", "computer vision", "图像识别");
        add(values, "TensorFlow", "tensorflow", "tf");
        add(values, "PyTorch", "pytorch", "torch");
        add(values, "LangChain", "langchain", "lang chain");
        add(values, "向量数据库", "向量数据库", "vector database", "embedding");
        add(values, "数据分析", "数据分析", "data analysis", "分析");
        add(values, "数据挖掘", "数据挖掘", "data mining");
        add(values, "大数据", "大数据", "big data");
        add(values, "Hadoop", "hadoop");
        add(values, "Spark", "spark", "apache spark");
        add(values, "Flink", "flink", "apache flink");
        add(values, "HBase", "hbase");
        add(values, "Kafka", "kafka消息");
        add(values, "云原生", "云原生", "cloud native", "cloudnative");
        add(values, "微服务", "微服务", "microservices", "microservice");
        add(values, "分布式", "分布式系统", "distributed system");
        add(values, "高并发", "高并发", "high concurrency");
        add(values, "高可用", "高可用", "high availability");
        add(values, "中间件", "中间件", "middleware");
        add(values, "DevOps", "devops", "运维", "sre");
        add(values, "CI/CD", "ci/cd", "持续集成", "持续交付");
        add(values, "JVM", "jvm", "java虚拟机");
        add(values, "JVM调优", "jvm调优", "jvm性能调优");
        add(values, "性能优化", "性能优化", "performance tuning");
        add(values, "系统设计", "系统设计", "system design");
        add(values, "架构设计", "架构设计", "architecture design");
        add(values, "需求分析", "需求分析", "requirements analysis");
        add(values, "产品规划", "产品规划", "product planning");
        add(values, "项目管理", "项目管理", "project management", "pmp");
        add(values, "Scrum", "scrum", "敏捷开发");
        add(values, "敏捷开发", "敏捷开发", "agile");
        add(values, "PCB", "pcb", "pcb设计");
        add(values, "嵌入式", "嵌入式", "embedded");
        add(values, "STM32", "stm32", "stm32单片机");
        add(values, "ESP32", "esp32");
        add(values, "单片机", "单片机", "mcu", "微控制器");
        add(values, "硬件设计", "硬件设计", "hardware design");
        add(values, "电路设计", "电路设计", "circuit design");
        add(values, "CAD", "cad", "auto cad");
        add(values, "CATIA", "catia", "catia建模", "catia设计");
        add(values, "SolidWorks", "solidworks", "sw");
        add(values, "AutoCAD", "autocad", "cad制图");
        add(values, "ANSYS", "ansys", "有限元分析");
        add(values, "仿真", "仿真", "simulation");
        add(values, "建模", "建模", "modeling", "3d建模");
        add(values, "结构设计", "结构设计", "structural design");
        add(values, "机械设计", "机械设计", "mechanical design");
        add(values, "工业设计", "工业设计", "industrial design");
        add(values, "产品设计", "产品设计", "product design");
        add(values, "UI设计", "ui设计", "user interface", "界面设计");
        add(values, "UX设计", "ux设计", "user experience", "用户体验");
        add(values, "交互设计", "交互设计", "interaction design");
        add(values, "视觉设计", "视觉设计", "visual design");
        add(values, "平面设计", "平面设计", "graphic design");
        add(values, "品牌设计", "品牌设计", "brand design");
        add(values, "动效设计", "动效设计", "motion design");
        add(values, "三维设计", "三维设计", "3d design");
        add(values, "渲染", "渲染", "rendering");
        add(values, "测试", "软件测试", "testing", "qa");
        add(values, "功能测试", "功能测试", "functional testing");
        add(values, "性能测试", "性能测试", "performance testing");
        add(values, "接口测试", "接口测试", "api testing");
        add(values, "自动化测试", "自动化测试", "automation testing");
        add(values, "Jest", "jest");
        add(values, "JUnit", "junit", "testng");
        add(values, "Selenium", "selenium");
        add(values, "JMeter", "jmeter", "apache jmeter");
        add(values, "Postman", "postman");
        add(values, "Swagger", "swagger", "openapi", "api文档");
        add(values, "RESTful", "restful", "rest api");
        add(values, "GraphQL", "graphql");
        add(values, "WebSocket", "websocket");
        add(values, "HTTP", "http", "https");
        add(values, "TCP/IP", "tcp/ip", "网络协议");
        add(values, "网络", "网络", "networking", "计算机网络");
        add(values, "信息安全", "信息安全", "information security", "安全");
        add(values, "渗透测试", "渗透测试", "penetration testing");
        add(values, "加密", "加密", "encryption", "密码学");
        add(values, "区块链", "区块链", "blockchain");
        add(values, "云计算", "云计算", "cloud computing");
        add(values, "AWS", "aws", "amazon web services");
        add(values, "阿里云", "阿里云", "aliyun", "alibaba cloud");
        add(values, "Azure", "azure", "microsoft azure");
        add(values, "Serverless", "serverless", "无服务器");
        add(values, "SaaS", "saas");
        add(values, "PaaS", "paas");
        add(values, "IaaS", "iaas");
        add(values, "ERP", "erp");
        add(values, "CRM", "crm");
        add(values, "SAP", "sap", "sap系统");
        add(values, "Oracle", "oracle", "erp系统");
        add(values, "财务", "财务", "finance", "financial");
        add(values, "会计", "会计", "accounting");
        add(values, "税务", "税务", "tax");
        add(values, "审计", "审计", "audit");
        add(values, "运营", "运营", "operation", "运营管理");
        add(values, "市场营销", "市场营销", "marketing");
        add(values, "品牌营销", "品牌营销", "brand marketing");
        add(values, "内容运营", "内容运营", "content operation");
        add(values, "用户运营", "用户运营", "user operation");
        add(values, "活动运营", "活动运营", "event operation");
        add(values, "新媒体运营", "新媒体运营", "new media");
        add(values, "电商运营", "电商运营", "e-commerce operation");
        add(values, "产品经理", "产品经理", "product manager", "pm");
        add(values, "产品运营", "产品运营", "product operation");
        add(values, "用户研究", "用户研究", "user research");
        add(values, "数据分析", "数据分析", "data analyst", "bi");
        add(values, "商业分析", "商业分析", "business analysis", "ba");
        add(values, "SQL Server", "sqlserver", "mssql");
        add(values, "Power BI", "power bi", "powerbi");
        add(values, "Tableau", "tableau");
        add(values, "Excel", "excel", "vba", "office");
        add(values, "PPT", "ppt", "powerpoint");
        add(values, "Word", "word", "文档");
        add(values, "WPS", "wps");
        add(values, "Visio", "visio");
        add(values, "Project", "project", "ms project");
        add(values, "SAS", "sas");
        add(values, "SPSS", "spss");
        add(values, "Stata", "stata");
        add(values, "R语言", "r语言", "r programming");
        add(values, "Matlab", "matlab");
        add(values, "Octave", "octave");
        add(values, "Ansys", "ansys", "有限元");
        add(values, "Abaqus", "abaqus");
        add(values, "SolidWorks", "solidworks", "sw");
        add(values, "AutoCAD", "autocad", "cad");
        add(values, "Pro/E", "pro/e", "creo", "proe");
        add(values, "UG", "ug", "nx", "siemens nx");
        add(values, "CATIA", "catia");
        add(values, "Photoshop", "photoshop", "ps");
        add(values, "Illustrator", "illustrator", "ai");
        add(values, "Figma", "figma");
        add(values, "Sketch", "sketch");
        add(values, "Adobe XD", "adobe xd", "xd");
        add(values, "Premiere", "premiere", "pr");
        add(values, "After Effects", "after effects", "ae");
        add(values, "Final Cut", "final cut", "fc");
        add(values, "DaVinci", "davinci", "davinci resolve");
        add(values, "3ds Max", "3ds max", "3dsmax");
        add(values, "Maya", "maya");
        add(values, "Blender", "blender");
        add(values, "C4D", "c4d", "cinema 4d");
        add(values, "Premiere Pro", "premiere pro", "pr");
        add(values, "Filmora", "filmora", "剪映");
        add(values, "EDIUS", "edius");
        add(values, "Final Cut Pro", "final cut pro");
        add(values, "Unity", "unity", "unity3d");
        add(values, "Unreal Engine", "unreal engine", "ue", "ue4", "ue5");
        add(values, "GameMaker", "gamemaker");
        add(values, "Cocos", "cocos", "cocos2d", "cocos creator");
        add(values, "DirectX", "directx");
        add(values, "OpenGL", "opengl");
        add(values, "Vulkan", "vulkan");
        add(values, "iOS开发", "ios开发", "ios", "iphone开发");
        add(values, "Android开发", "android开发", "android", "安卓开发");
        add(values, "鸿蒙开发", "鸿蒙开发", "harmonyos", "arkts");
        add(values, "Flutter", "flutter");
        add(values, "React Native", "react native", "rn");
        add(values, "Ionic", "ionic");
        add(values, "Xamarin", "xamarin");
        add(values, "微信小程序", "微信小程序", "wechat mini program", "mini program");
        add(values, "小程序", "小程序", "mini program");
        add(values, "uniapp", "uniapp");
        add(values, "Taro", "taro");
        add(values, "支付", "支付", "payment", "pay");
        add(values, "风控", "风控", "risk control");
        add(values, "推荐算法", "推荐算法", "recommendation algorithm");
        add(values, "搜索引擎", "搜索引擎", "search engine");
        add(values, "消息队列", "消息队列", "message queue");
        add(values, "任务调度", "任务调度", "task scheduling");
        add(values, "定时任务", "定时任务", "cron", "quartz");
        add(values, "流程引擎", "流程引擎", "workflow", "activiti", "camunda");
        add(values, "规则引擎", "规则引擎", "rule engine", "drools");
        add(values, "权限管理", "权限管理", "permission", "rbac");
        add(values, "日志管理", "日志管理", "logging", "elk");
        add(values, "监控", "监控", "monitoring", "prometheus", "grafana");
        add(values, "链路追踪", "链路追踪", "tracing", "zipkin", "skywalking");
        add(values, "数据同步", "数据同步", "data sync", "canal", "databus");
        add(values, "配置中心", "配置中心", "config center", "nacos", "apollo");
        add(values, "注册中心", "注册中心", "registry", "eureka", "nacos");
        add(values, "网关", "网关", "gateway", "spring cloud gateway", "zuul");
        add(values, "负载均衡", "负载均衡", "load balance", "ribbon");
        add(values, "熔断降级", "熔断降级", "circuit breaker", "sentinel", "hystrix");
        add(values, "分布式事务", "分布式事务", "distributed transaction", "seata");
        add(values, "接口文档", "接口文档", "api doc", "swagger");
        add(values, "代码审查", "代码审查", "code review");
        add(values, "敏捷开发", "敏捷开发", "agile", "scrum");
        add(values, "沟通能力", "沟通能力", "communication");
        add(values, "团队协作", "团队协作", "teamwork");
        add(values, "领导力", "领导力", "leadership");
        add(values, "问题解决", "问题解决", "problem solving");
        add(values, "学习能力", "学习能力", "learning ability");
        add(values, "抗压能力", "抗压能力", "stress resistance");
        add(values, "创新能力", "创新能力", "innovation");
        add(values, "执行力", "执行力", "execution");
        add(values, "责任心", "责任心", "responsibility");
        add(values, "细心", "细心", "carefulness");
        add(values, "耐心", "耐心", "patience");
        add(values, "主动性", "主动性", "initiative");
        add(values, "客户服务", "客户服务", "customer service");
        add(values, "销售", "销售", "sales");
        add(values, "市场营销", "市场营销", "marketing");
        add(values, "品牌管理", "品牌管理", "brand management");
        add(values, "客户关系", "客户关系", "crm", "customer relationship");
        add(values, "财务分析", "财务分析", "financial analysis");
        add(values, "成本控制", "成本控制", "cost control");
        add(values, "预算管理", "预算管理", "budget management");
        add(values, "税务筹划", "税务筹划", "tax planning");
        add(values, "审计", "审计", "audit");
        add(values, "内部控制", "内部控制", "internal control");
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
        family(values, "spring-ecosystem", "Spring", "Spring Boot", "Spring Cloud", "Spring Security");
        family(values, "relational-database", "SQL", "MySQL", "PostgreSQL", "Oracle", "SQL Server");
        family(values, "nosql-database", "Redis", "MongoDB", "Elasticsearch");
        family(values, "frontend-framework", "Vue", "React", "Angular", "Svelte", "Next.js", "Nuxt");
        family(values, "frontend-base", "HTML5", "CSS3", "JavaScript", "TypeScript");
        family(values, "backend-java", "Java", "Spring", "Spring Boot", "Spring Cloud", "MyBatis", "JVM");
        family(values, "backend-python", "Python", "Django", "Flask", "FastAPI");
        family(values, "backend-go", "Go", "Golang");
        family(values, "backend-php", "PHP");
        family(values, "backend-dotnet", "C#", ".NET", "ASP.NET");
        family(values, "llm-application", "大模型", "RAG", "Prompt", "Prompt Engineering", "Agent", "LangChain");
        family(values, "ai-core", "AI", "机器学习", "深度学习", "NLP", "CV");
        family(values, "ai-framework", "TensorFlow", "PyTorch", "PyTorch");
        family(values, "container", "Docker", "Kubernetes", "云原生", "Serverless");
        family(values, "message-queue", "Kafka", "RabbitMQ", "RocketMQ", "消息队列");
        family(values, "microservices", "微服务", "分布式", "Dubbo", "gRPC", "Zookeeper", "Nginx");
        family(values, "devops", "DevOps", "CI/CD", "Jenkins", "Git", "GitLab", "GitHub");
        family(values, "cloud", "云计算", "AWS", "阿里云", "Azure");
        family(values, "bigdata", "大数据", "Hadoop", "Spark", "Flink", "HBase");
        family(values, "data-analysis", "数据分析", "数据挖掘", "Power BI", "Tableau", "Excel");
        family(values, "testing", "测试", "功能测试", "性能测试", "接口测试", "自动化测试", "Jest", "JUnit", "Selenium", "JMeter");
        family(values, "hardware-design", "硬件设计", "电路设计", "PCB", "嵌入式", "单片机", "STM32", "ESP32");
        family(values, "mechanical-design", "机械设计", "结构设计", "工业设计", "仿真", "建模", "CAD", "CATIA", "SolidWorks", "AutoCAD", "ANSYS");
        family(values, "ui-design", "UI设计", "UX设计", "交互设计", "视觉设计", "平面设计", "Photoshop", "Illustrator", "Figma");
        family(values, "game-dev", "Unity", "Unreal Engine", "游戏开发", "Cocos");
        family(values, "mobile-dev", "iOS开发", "Android开发", "鸿蒙开发", "Flutter", "React Native");
        family(values, "miniprogram", "微信小程序", "小程序", "uniapp", "Taro");
        family(values, "middleware", "中间件", "Nginx", "Tomcat", "Netty");
        family(values, "system-design", "系统设计", "架构设计", "高并发", "高可用", "性能优化");
        family(values, "soft-skills", "沟通能力", "团队协作", "领导力", "问题解决", "学习能力", "抗压能力", "创新能力", "执行力", "责任心");
        family(values, "project-management", "项目管理", "需求分析", "产品规划", "敏捷开发", "Scrum");
        family(values, "finance", "财务", "会计", "税务", "审计", "财务分析", "成本控制");
        family(values, "marketing", "市场营销", "品牌营销", "内容运营", "用户运营", "活动运营", "新媒体运营", "电商运营");
        family(values, "product", "产品经理", "产品运营", "用户研究");
        family(values, "security", "信息安全", "渗透测试", "加密", "网络", "TCP/IP");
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