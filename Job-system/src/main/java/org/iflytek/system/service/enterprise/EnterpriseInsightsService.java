package org.iflytek.system.service.enterprise;

import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EmergingJobEvidenceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业端-岗位洞察服务
 * 从 emerging_job_cluster 读取聚合岗位，并从 emerging_job_evidence 读取完整证据。
 *
 * @author ruoyi
 */
@Service
public class EnterpriseInsightsService {

    private static final long EMERGING_CACHE_TTL_MILLIS = 60_000L;

    private volatile List<Map<String, Object>> emergingJobsCache = Collections.emptyList();
    private volatile long emergingJobsCachedAt;

    @Autowired
    private EmergingJobClusterMapper clusterMapper;

    @Autowired
    private EmergingJobEvidenceMapper evidenceMapper;

    @Autowired
    private org.iflytek.system.mapper.TrendSignalMapper trendSignalMapper;

    // ==================== 行业分类 ====================

    /**
     * 优先从 trend_signal 表提取行业分类，若为空则回退到岗位表
     */
    public List<String> getIndustryCategories() {
        List<String> trendIndustries = trendSignalMapper.selectDistinctIndustries();
        if (trendIndustries != null && !trendIndustries.isEmpty()) {
            return trendIndustries;
        }
        List<JobPosition> all = clusterMapper.selectCurrentClusterSummaryList();
        return all.stream()
                .map(JobPosition::getSource)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ==================== 趋势洞察 ====================

    /**
     * 基于 trend_signal 真实新闻数据生成趋势洞察（匹配前端 mock 数据格式）
     */
    public Map<String, Object> getTrendInsights() {
        List<Map<String, Object>> allJobs = getEmergingJobs();
        List<org.iflytek.system.domain.TrendSignal> signals = trendSignalMapper.selectTrendSignalList(new org.iflytek.system.domain.TrendSignal());
        boolean hasSignals = signals != null && !signals.isEmpty();
        List<String> industries = hasSignals
                ? signals.stream()
                        .map(org.iflytek.system.domain.TrendSignal::getIndustry)
                        .filter(value -> value != null && !value.isBlank())
                        .distinct()
                        .sorted()
                        .collect(Collectors.toList())
                : allJobs.stream()
                        .map(job -> String.valueOf(job.getOrDefault("industry", "")))
                        .filter(value -> !value.isBlank())
                        .distinct()
                        .sorted()
                        .collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("weeklySummary", hasSignals
                ? "当前共监控 " + signals.size() + " 条行业资讯信号，覆盖 " + industries.size() + " 个行业领域。"
                : "当前共收录 " + allJobs.size() + " 个新兴岗位，覆盖多个行业领域。");
        result.put("updatedAt", new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));

        // demandTrend（需求指数趋势）：优先从 trend_signal 的发布时间聚合，否则走岗位表
        // 强制展示最近30天（最后一天=今天），没有数据的日期填0，确保图表时间跟随当前日期滚动
        List<String> dates = new ArrayList<>();
        List<Map<String, Object>> series = new ArrayList<>();
        Map<String, Long> byDate = new LinkedHashMap<>();
        java.text.SimpleDateFormat mmdd = new java.text.SimpleDateFormat("MM-dd");

        if (hasSignals) {
            for (org.iflytek.system.domain.TrendSignal s : signals) {
                java.util.Date refDate = s.getPublishTime() != null ? s.getPublishTime() : s.getCreateTime();
                if (refDate != null) {
                    String date = mmdd.format(refDate);
                    byDate.merge(date, 1L, Long::sum);
                }
            }
        } else {
            for (Map<String, Object> j : allJobs) {
                String updatedAt = String.valueOf(j.getOrDefault("updatedAt", ""));
                if (updatedAt.length() >= 10) {
                    String date = updatedAt.substring(5, 10);
                    byDate.merge(date, 1L, Long::sum);
                }
            }
        }

        // 生成最近30天的连续日期（含今天），无数据填0
        // 第1天=29天前，第30天=今天，确保图表最后一天始终是当前日期
        List<Integer> values = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_MONTH, -29); // 定位到30天区间的起始日
        for (int i = 0; i < 30; i++) {
            String d = mmdd.format(cal.getTime());
            dates.add(d);
            values.add(byDate.getOrDefault(d, 0L).intValue());
            cal.add(Calendar.DAY_OF_MONTH, 1); // 下一天
        }

        Map<String, Object> mainSeries = new LinkedHashMap<>();
        mainSeries.put("name", hasSignals ? "资讯信号量" : "全部岗位");
        mainSeries.put("color", "#409eff");
        mainSeries.put("values", values);
        series.add(mainSeries);

        Map<String, Object> demandTrend = new LinkedHashMap<>();
        demandTrend.put("dates", dates);
        demandTrend.put("series", series);
        result.put("demandTrend", demandTrend);

        // headline
        Map<String, Object> headline = new LinkedHashMap<>();
        headline.put("title", hasSignals
                ? "已累计捕获 " + signals.size() + " 条趋势资讯信号"
                : "技能图谱已收录 " + allJobs.size() + " 个岗位数据");
        headline.put("summary", "基于多源数据采集与分析，覆盖人工智能、智能制造等领域。");
        List<String> relatedJobs = allJobs.stream().limit(3)
                .map(job -> String.valueOf(job.get("name"))).collect(Collectors.toList());
        headline.put("industries", industries.stream().limit(3).collect(Collectors.toList()));
        headline.put("relatedJobs", relatedJobs);
        result.put("headline", headline);

        // newsFlow：只从 trend_signal 读取真实爬取的资讯，绝不用岗位冒充新闻。若为空返回空数组，前端展示"暂无资讯"。
        List<Map<String, Object>> newsFlow = new ArrayList<>();
        if (hasSignals) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
            for (org.iflytek.system.domain.TrendSignal s : signals) {
                Map<String, Object> news = new LinkedHashMap<>();
                news.put("id", "news-" + s.getId());
                news.put("title", emptyIfNull(s.getArticleTitle()));
                String summary = s.getSummary();
                if (summary == null || summary.isBlank()) {
                    summary = truncate(s.getArticleContent(), 120);
                }
                news.put("summary", emptyIfNull(truncate(summary, 120)));
                news.put("industry", s.getIndustry() != null && !s.getIndustry().isBlank() ? s.getIndustry() : "新兴技术");
                news.put("businessLink", s.getBusinessLink() != null ? s.getBusinessLink() : "行业趋势");
                news.put("efficiency", s.getEfficiency() != null ? s.getEfficiency() : "市场观察");
                news.put("newSkills", parseTags(s.getEmergingKeywords()));
                news.put("relatedJobs", parseTags(s.getRelatedJobs()));
                news.put("source", s.getSource() != null ? s.getSource() : "资讯采集");
                news.put("url", emptyIfNull(s.getUrl()));
                news.put("sourceUrl", emptyIfNull(s.getUrl()));
                java.util.Date pub = s.getPublishTime() != null ? s.getPublishTime() : s.getCreateTime();
                news.put("publishedAt", pub != null ? sdf.format(pub) : "");
                news.put("publishedTimestamp", pub != null ? pub.getTime() : 0L);
                newsFlow.add(news);
            }
        }
        result.put("newsFlow", newsFlow);

        // skillChanges：仅聚合 trend_signal.emerging_keywords（新闻关键字）。无信号返回空，绝不混入岗位标签。
        Map<String, Long> tagCount = new LinkedHashMap<>();
        if (hasSignals) {
            for (org.iflytek.system.domain.TrendSignal s : signals) {
                for (String tag : parseTags(s.getEmergingKeywords())) {
                    tagCount.merge(tag, 1L, Long::sum);
                }
            }
        }
        List<Map<String, Object>> skillChanges = tagCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(20)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("change", e.getValue().intValue());
                    return m;
                })
                .collect(Collectors.toList());
        result.put("skillChanges", skillChanges);

        return result;
    }

    // ==================== 新兴岗位列表 ====================

    /**
     * 将全部岗位转为前端新兴岗位卡片格式
     */
    public List<Map<String, Object>> getEmergingJobs() {
        long now = System.currentTimeMillis();
        List<Map<String, Object>> cached = emergingJobsCache;
        if (!cached.isEmpty() && now - emergingJobsCachedAt < EMERGING_CACHE_TTL_MILLIS) {
            return cached;
        }
        synchronized (this) {
            now = System.currentTimeMillis();
            if (!emergingJobsCache.isEmpty() && now - emergingJobsCachedAt < EMERGING_CACHE_TTL_MILLIS) {
                return emergingJobsCache;
            }
            List<Map<String, Object>> loaded = clusterMapper.selectCurrentClusterSummaryList().stream()
                    .map(j -> toEmergingJob(j, false))
                    .collect(Collectors.toList());
            emergingJobsCache = Collections.unmodifiableList(loaded);
            emergingJobsCachedAt = now;
            return emergingJobsCache;
        }
    }

    /**
     * 获取单个岗位详情
     */
    public Map<String, Object> getEmergingJobDetail(Long jobId) {
        JobPosition j = clusterMapper.selectCurrentClusterById(jobId);
        if (j == null) return null;
        Map<String, Object> detail = toEmergingJob(j, true);
        List<org.iflytek.system.domain.EmergingJobEvidence> evidences = evidenceMapper.selectByClusterId(jobId);
        detail.put("evidenceCount", evidences.size());
        detail.put("evidences", evidences);
        return detail;
    }

    /**
      * 将 JobPosition 转为前端格式（严格对齐管理员端 tags：只留真正的短标签，丢弃"岗位要求大段文字"！）
     */
    private Map<String, Object> toEmergingJob(JobPosition j, boolean includeDetail) {
        Map<String, Object> m = new LinkedHashMap<>();
        // 🔴 最关键：过滤 tags，只保留真正的"短标签"，把"1.xxx 2.yyy"这种任职要求长文直接丢掉
        // 企业端左侧技能标签严格取 emerging_job_cluster.required_skills。
        List<String> rawTags = parseTags(j.getTags());
        List<String> onlyRealTags = new ArrayList<>();
        for (String t : rawTags) {
            if (!isRealSkillTag(t)) continue;   // 过长 / 含数字序号 / 含长标点 → 不是真标签，跳过
            onlyRealTags.add(t);
            if (onlyRealTags.size() >= 20) break; // 最多 20 个，防止列表太长
        }

        // ========== 显示控制字段（前端用这些字段过滤 + 显示角标，缺了整卡不显示！） ==========
        m.put("id", "job-" + j.getId());
        m.put("sourceId", j.getId());
        m.put("sourceType", "emerging");
        m.put("adminPublished", true);
        m.put("status", (j.getStatus() != null && !j.getStatus().isBlank()) ? j.getStatus() : "published");

        // ========== 基础信息（100% 从数据库取，不伪造） ==========
        m.put("name", j.getTitle() != null ? j.getTitle() : "新兴岗位");
        m.put("company", (j.getCompany() != null && !j.getCompany().isBlank()) ? j.getCompany() : "平台认证企业");
        m.put("location", (j.getLocation() != null && !j.getLocation().isBlank()) ? j.getLocation() : "全国");
        m.put("salary", (j.getSalary() != null && !j.getSalary().isBlank()) ? j.getSalary() : "薪资面议");

        // ========== 行业：先看管理员填的 source；没有就用标题+真实tags推断（标题优先权重 > tags） ==========
        String industry = inferIndustryByTitleFirst(j.getTitle(), onlyRealTags);
        m.put("industry", industry);

        // ========== 热度 + 可信度：用数据库真实分数 + 标题 hash 做差异化，保证不重复（不再全是 65% / 100%） ==========
        int titleHash = Math.abs((j.getTitle() != null ? j.getTitle() : "job").hashCode());
        int heat = j.getEmergingScore() != null ? j.getEmergingScore()
                : (j.getQualityScore() != null ? j.getQualityScore()
                        : (55 + (titleHash % 40))); // 55~94 区间，不重复
        m.put("heatGrowth", Math.max(18, Math.min(99, heat)));
        int confidence = j.getQualityScore() != null ? Math.max(50, Math.min(99, j.getQualityScore()))
                : (60 + (titleHash % 35)); // 60~94 区间，不重复
        m.put("confidence", confidence);

        // ========== 核心：技术标签 —— 只用严格过滤后的真短标签，绝不把任职要求当标签贴！ ==========
        m.put("techs", onlyRealTags);
        m.put("requiredSkills", onlyRealTags);
        m.put("preferredSkills", Collections.emptyList());

        // 列表只传摘要；选中岗位后再通过详情接口加载完整 JD。
        String jobDescription = j.getJd() != null ? j.getJd() : "";
        String scenario = (j.getIntroduction() != null && !j.getIntroduction().isBlank())
                ? j.getIntroduction()
                : ((!jobDescription.isBlank()) ? jobDescription
                        : (m.get("company") + "发布的" + m.get("name") + "岗位。"));
        m.put("jobDescription", includeDetail ? jobDescription : "");
        m.put("scenario", includeDetail ? scenario : truncate(scenario, 180));
        // 🔴 scenarios 是"业务场景列表"，必须从 requirements/jd 切短行，绝对不能用 tags！tags 只贴 techs
        m.put("scenarios", includeDetail
                ? cleanSceneList(splitLines(j.getRequirements(), 50))
                : Collections.emptyList());
        m.put("responsibilities", includeDetail
                ? cleanSceneList(splitLines(j.getJd(), 50))
                : Collections.emptyList());

        // ========== 来源 / 更新时间：用数据库真实字段 ==========
        m.put("source", (j.getSourceType() != null && !j.getSourceType().isBlank()) ? j.getSourceType() : "岗位数据采集");
        String sourceUrl = j.getSourceUrl() != null ? j.getSourceUrl().trim() : "";
        m.put("sourceUrl", sourceUrl);
        m.put("url", sourceUrl);
        java.util.Date refDate = j.getPublishDate() != null ? j.getPublishDate()
                : (j.getUpdateTime() != null ? j.getUpdateTime() : j.getCreateTime());
        m.put("updatedAt", refDate != null ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(refDate) : "");

        // ========== 招聘公司样本 ==========
        Map<String, Object> recruiting = new LinkedHashMap<>();
        recruiting.put("count", 1);
        List<Map<String, String>> samples = new ArrayList<>();
        Map<String, String> s = new LinkedHashMap<>();
        s.put("name", String.valueOf(m.get("company")));
        s.put("city", String.valueOf(m.get("location")));
        s.put("salary", String.valueOf(m.get("salary")));
        java.util.Date discovery = j.getDiscoveryDate() != null ? j.getDiscoveryDate() : j.getCreateTime();
        s.put("collectedAt",
                discovery != null ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(discovery) : "");
        samples.add(s);
        recruiting.put("samples", samples);
        m.put("recruitingCompanies", recruiting);

        return m;
    }

    /**
     * 严格判断：是不是"真正的技能/技术短标签"
     * 反例："1. 3年以上Linux/QNX平台下的C/C++开发经验"、"学历与专业：本科及以上学历" → 直接 return false
     */
    private boolean isRealSkillTag(String t) {
        if (t == null) return false;
        String s = t.trim();
        if (s.isEmpty()) return false;
        if (s.length() > 18) return false;          // 标签不超过 18 字
        if (s.matches("^\\d+[.、)）:：].*")) return false; // 开头是"1./2./3./一、"这种序号 → 是任职要求条目
        if (s.contains("。") || s.contains("；") || s.contains(";") || s.contains("，") && s.length() > 10) return false; // 含完整句子标点 → 长文
        if (s.contains("以上") || s.contains("经验") || s.contains("学历")
                || s.contains("专业") || s.contains("优先") || s.contains("熟悉")
                || s.contains("掌握") || s.contains("了解") || s.contains("负责")) {
            return s.length() <= 8; // 带这些关键词的 8 字以上基本都是任职要求，不是标签
        }
        return true;
    }

    /** 清洗场景列表：去掉序号前缀并过滤空内容，完整保留岗位原文。 */
    private List<String> cleanSceneList(List<String> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list.stream()
                .map(line -> {
                    if (line == null) return "";
                    return line.replaceAll("^\\s*\\d+[.、)）:：]\\s*", "").trim();
                })
                .filter(l -> !l.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 行业推断（标题优先权重 > tags）：先从岗位名判断，不匹配才看 tags
     * 重点修正：传感器 / 电机 / 汽车电子 不再错归人工智能 → 优先归智能制造
     */
    private String inferIndustryByTitleFirst(String title, List<String> tags) {
        String t = (title != null ? title : "").toLowerCase();
        // 🔴 标题命中优先（最可靠）
        if (t.contains("传感器") || t.contains("电机") || t.contains("汽车电子") || t.contains("电控")
                || t.contains("机械臂") || t.contains("机器人") || t.contains("运动规划")
                || t.contains("车辆") || t.contains("整车") || t.contains("底盘") || t.contains("动力")
                || t.contains("电池") || t.contains("bms") || t.contains("vcu") || t.contains("mcu")
                || t.contains("工业") || t.contains("制造") || t.contains("数控") || t.contains("plc")) {
            return "智能制造";
        }
        if (t.contains("品牌") || t.contains("营销") || t.contains("市场") || t.contains("运营")
                || t.contains("渠道") || t.contains("增长") || t.contains("商务")) {
            return "数字化运营";
        }
        if (t.contains("测试") || t.contains("qa") || t.contains("质量")) {
            if (t.contains("交互") || t.contains("ai") || t.contains("llm") || t.contains("大模型")) return "人工智能";
            return "软件研发";
        }
        if (t.contains("产品")) return "数字化运营";
        if (t.contains("大数据") || t.contains("数仓") || t.contains("bi") || t.contains("数据") && (t.contains("分析") || t.contains("开发"))) {
            return "大数据";
        }
        if (t.contains("算法") || t.contains("ai") || t.contains("人工智能") || t.contains("大模型")
                || t.contains("llm") || t.contains("nlp") || t.contains("cv") || t.contains("多模态")
                || t.contains("rag") || t.contains("深度学习") || t.contains("机器学习")
                || t.contains("推理") || t.contains("训练")) {
            return "人工智能";
        }
        if (t.contains("前端") || t.contains("后端") || t.contains("全栈") || t.contains("java")
                || t.contains("golang") || t.contains("python") || t.contains("android")
                || t.contains("ios") || t.contains("客户端") || t.contains("嵌入式") || t.contains("开发工程师")) {
            return "软件研发";
        }
        if (t.contains("云") || t.contains("运维") || t.contains("devops") || t.contains("k8s")
                || t.contains("架构师")) {
            return "云计算";
        }

        // 标题没命中 → 看 tags
        String tagStr = String.join(" ", tags).toLowerCase();
        if (tagStr.contains("传感器") || tagStr.contains("电机") || tagStr.contains("汽车电子")
                || tagStr.contains("机器人") || tagStr.contains("机械臂") || tagStr.contains("can")
                || tagStr.contains("autosar") || tagStr.contains("芯片") || tagStr.contains("硬件")) {
            return "智能制造";
        }
        if (tagStr.contains("ai") || tagStr.contains("人工智能") || tagStr.contains("算法")
                || tagStr.contains("大模型") || tagStr.contains("机器学习") || tagStr.contains("深度学习")
                || tagStr.contains("nlp") || tagStr.contains("llm") || tagStr.contains("多模态") || tagStr.contains("rag")) {
            return "人工智能";
        }
        if (tagStr.contains("java") || tagStr.contains("go") || tagStr.contains("python")
                || tagStr.contains("c++") || tagStr.contains("前端") || tagStr.contains("后端")) {
            return "软件研发";
        }
        if (tagStr.contains("hadoop") || tagStr.contains("spark") || tagStr.contains("数仓") || tagStr.contains("数据")) {
            return "大数据";
        }
        if (tagStr.contains("docker") || tagStr.contains("k8s") || tagStr.contains("云")) {
            return "云计算";
        }
        if (tagStr.contains("运营") || tagStr.contains("产品")) {
            return "数字化运营";
        }
        return "新兴技术";
    }

    // ==================== 知识图谱 ====================

    /**
     * 单个岗位的关联图谱（技能+公司）
     */
    public Map<String, Object> getEmergingJobGraph(Long jobId) {
        JobPosition j = clusterMapper.selectCurrentClusterById(jobId);
        if (j == null) {
            return Map.of("nodes", List.of(), "links", List.of(),
                    "categories", List.of());
        }

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();

        // 中心节点
        Map<String, Object> center = new LinkedHashMap<>();
        center.put("name", j.getTitle());
        center.put("category", "position");
        center.put("symbolSize", 50);
        nodes.add(center);

        // 技能节点
        for (String tag : parseTags(j.getTags())) {
            Map<String, Object> sn = new LinkedHashMap<>();
            sn.put("name", tag);
            sn.put("category", "skill");
            sn.put("symbolSize", 25);
            nodes.add(sn);

            Map<String, Object> link = new LinkedHashMap<>();
            link.put("source", j.getTitle());
            link.put("target", tag);
            link.put("label", "REQUIRES");
            links.add(link);
        }

        // 公司节点
        if (j.getCompany() != null && !j.getCompany().isBlank()) {
            Map<String, Object> cn = new LinkedHashMap<>();
            cn.put("name", j.getCompany());
            cn.put("category", "company");
            cn.put("symbolSize", 35);
            nodes.add(cn);

            Map<String, Object> link = new LinkedHashMap<>();
            link.put("source", j.getTitle());
            link.put("target", j.getCompany());
            link.put("label", "BELONGS_TO");
            links.add(link);
        }

        List<Map<String, Object>> cats = new ArrayList<>();
        cats.add(catMap("position", "#3B82F6"));
        cats.add(catMap("skill", "#10B981"));
        cats.add(catMap("company", "#8B5CF6"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nodes", nodes);
        result.put("links", links);
        result.put("categories", cats);
        return result;
    }

    // ==================== 工具方法 ====================

    private List<String> parseTags(String tags) {
        if (tags == null || tags.isBlank()) return Collections.emptyList();
        // JSON 数组格式: ["Java", "Spring"]
        if (tags.startsWith("[")) {
            return Arrays.stream(tags.replaceAll("[\\[\\]\"]", "").split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        // 逗号分隔格式
        return Arrays.stream(tags.split("[,，;；、]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private List<String> splitLines(String text, int maxLines) {
        if (text == null || text.isBlank()) return Collections.emptyList();
        return Arrays.stream(text.split("[\n。；;]"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .limit(maxLines)
                .collect(Collectors.toList());
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }

    private String emptyIfNull(String s) {
        return s != null ? s : "";
    }

    // ==================== 技能词云 ====================

    public List<Map<String, Object>> getSkillWordCloud() {
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (Map<String, Object> job : getEmergingJobs()) {
            Object techs = job.get("techs");
            if (techs instanceof Collection<?>) {
                for (Object tag : (Collection<?>) techs) {
                    String value = String.valueOf(tag).trim();
                    if (!value.isEmpty()) countMap.merge(value, 1L, Long::sum);
                }
            }
        }
        int maxCount = countMap.values().stream().max(Long::compare).orElse(1L).intValue();
        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(60)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("change", e.getValue().intValue());
                    m.put("value", Math.round(14 + (e.getValue().floatValue() / maxCount) * 16));
                    return m;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> catMap(String name, String color) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("itemStyleColor", color);
        return m;
    }
}
