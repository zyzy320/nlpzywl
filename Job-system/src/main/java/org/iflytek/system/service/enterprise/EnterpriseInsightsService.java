package org.iflytek.system.service.enterprise;

import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.JobPositionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业端-岗位洞察服务
 * 从 MySQL job_position 表读取数据，转换为前端企业端所需格式
 *
 * @author ruoyi
 */
@Service
public class EnterpriseInsightsService {

    @Autowired
    private JobPositionMapper jobPositionMapper;

    // ==================== 行业分类 ====================

    /**
     * 从 source 字段提取去重行业分类
     */
    public List<String> getIndustryCategories() {
        List<JobPosition> all = jobPositionMapper.selectJobPositionList(new JobPosition());
        return all.stream()
                .map(JobPosition::getSource)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ==================== 趋势洞察 ====================

    /**
     * 基于现有岗位数据生成趋势洞察（匹配前端 mock 数据格式）
     */
    public Map<String, Object> getTrendInsights() {
        List<JobPosition> all = jobPositionMapper.selectJobPositionList(new JobPosition());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("weeklySummary", "当前共收录 " + all.size() + " 个新兴岗位，覆盖多个行业领域。");
        result.put("updatedAt", new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));

        // demandTrend（需求指数趋势）
        List<String> dates = new ArrayList<>();
        List<Map<String, Object>> series = new ArrayList<>();

        // 按日统计岗位数
        Map<String, Long> byDate = new LinkedHashMap<>();
        for (JobPosition j : all) {
            if (j.getCreateTime() != null) {
                String date = new java.text.SimpleDateFormat("MM-dd").format(j.getCreateTime());
                byDate.merge(date, 1L, Long::sum);
            }
        }
        List<String> sortedDates = new ArrayList<>(byDate.keySet());
        Collections.sort(sortedDates);

        Map<String, Object> mainSeries = new LinkedHashMap<>();
        mainSeries.put("name", "全部岗位");
        mainSeries.put("color", "#409eff");
        List<Integer> values = new ArrayList<>();
        for (String d : sortedDates) {
            values.add(byDate.get(d).intValue());
        }
        mainSeries.put("values", values);

        dates.addAll(sortedDates);
        series.add(mainSeries);

        Map<String, Object> demandTrend = new LinkedHashMap<>();
        demandTrend.put("dates", dates);
        demandTrend.put("series", series);
        result.put("demandTrend", demandTrend);

        // headline
        Map<String, Object> headline = new LinkedHashMap<>();
        headline.put("title", "技能图谱已收录 " + all.size() + " 个岗位数据");
        headline.put("summary", "基于多源数据采集与分析，覆盖人工智能、智能制造等领域。");
        List<String> relatedJobs = all.stream().limit(3)
                .map(JobPosition::getTitle).collect(Collectors.toList());
        headline.put("industries", getIndustryCategories().stream().limit(3).collect(Collectors.toList()));
        headline.put("relatedJobs", relatedJobs);
        result.put("headline", headline);

        // newsFlow（将岗位转为新闻流）
        List<Map<String, Object>> newsFlow = new ArrayList<>();
        for (JobPosition j : all.stream().limit(8).collect(Collectors.toList())) {
            Map<String, Object> news = new LinkedHashMap<>();
            news.put("id", "news-" + j.getId());
            news.put("title", j.getCompany() + " " + j.getTitle() + "需求上升");
            news.put("summary", emptyIfNull(truncate(j.getJd(), 80)));
            news.put("industry", j.getSource() != null ? j.getSource() : "通用");
            news.put("businessLink", "岗位招聘");
            news.put("efficiency", "新需求");
            news.put("newSkills", parseTags(j.getTags()));
            news.put("relatedJobs", List.of(j.getTitle()));
            news.put("source", "岗位数据采集");
            news.put("publishedAt", j.getCreateTime() != null
                    ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(j.getCreateTime()) : "");
            newsFlow.add(news);
        }
        result.put("newsFlow", newsFlow);

        // skillChanges
        Map<String, Long> tagCount = new LinkedHashMap<>();
        for (JobPosition j : all) {
            for (String tag : parseTags(j.getTags())) {
                tagCount.merge(tag, 1L, Long::sum);
            }
        }
        List<Map<String, Object>> skillChanges = tagCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(15)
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
        return jobPositionMapper.selectJobPositionList(new JobPosition()).stream()
                .filter(j -> j.getTitle() != null && !j.getTitle().isBlank())
                .map(this::toEmergingJob)
                .collect(Collectors.toList());
    }

    /**
     * 获取单个岗位详情
     */
    public Map<String, Object> getEmergingJobDetail(Long jobId) {
        JobPosition j = jobPositionMapper.selectJobPositionById(jobId);
        return j != null ? toEmergingJob(j) : null;
    }

    /**
     * 将 JobPosition 转为前端格式
     */
    private Map<String, Object> toEmergingJob(JobPosition j) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", "job-" + j.getId());
        m.put("name", j.getTitle());
        m.put("industry", j.getSource() != null && !j.getSource().isBlank() ? j.getSource() : "通用");
        m.put("heatGrowth", 80 + (int) (Math.abs(j.getTitle().hashCode()) % 100));
        m.put("techs", parseTags(j.getTags()));
        m.put("scenario", emptyIfNull(truncate(j.getIntroduction(), 100)));
        m.put("scenarios", splitLines(j.getRequirements(), 5));
        m.put("responsibilities", splitLines(j.getJd(), 8));
        m.put("requiredSkills", parseTags(j.getTags()));
        m.put("preferredSkills", Collections.emptyList());
        m.put("source", "岗位数据采集");
        m.put("confidence", 80 + (int) (Math.abs(j.getCompany() != null ? j.getCompany().hashCode() : 0) % 20));
        m.put("updatedAt", j.getPublishDate() != null
                ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(j.getPublishDate()) : "");
        m.put("salary", j.getSalary());
        m.put("company", j.getCompany());
        m.put("location", j.getLocation());

        // 招聘公司信息
        Map<String, Object> recruiting = new LinkedHashMap<>();
        recruiting.put("count", 1);
        List<Map<String, String>> samples = new ArrayList<>();
        if (j.getCompany() != null && !j.getCompany().isBlank()) {
            Map<String, String> s = new LinkedHashMap<>();
            s.put("name", j.getCompany());
            s.put("city", j.getLocation() != null ? j.getLocation() : "未知");
            s.put("salary", j.getSalary() != null ? j.getSalary() : "面议");
            s.put("collectedAt", j.getDiscoveryDate() != null
                    ? new java.text.SimpleDateFormat("yyyy-MM-dd").format(j.getDiscoveryDate()) : "");
            samples.add(s);
        }
        recruiting.put("samples", samples);
        m.put("recruitingCompanies", recruiting);

        return m;
    }

    // ==================== 知识图谱 ====================

    /**
     * 单个岗位的关联图谱（技能+公司）
     */
    public Map<String, Object> getEmergingJobGraph(Long jobId) {
        JobPosition j = jobPositionMapper.selectJobPositionById(jobId);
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
        return Arrays.stream(tags.split("[,，;；]"))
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
        List<JobPosition> all = jobPositionMapper.selectJobPositionList(new JobPosition());
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (JobPosition j : all) {
            for (String tag : parseTags(j.getTags())) {
                countMap.merge(tag, 1L, Long::sum);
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
