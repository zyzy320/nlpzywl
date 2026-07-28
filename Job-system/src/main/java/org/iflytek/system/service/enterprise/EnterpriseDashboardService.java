package org.iflytek.system.service.enterprise;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.iflytek.common.core.domain.entity.SysUser;
import org.iflytek.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 企业端首页聚合服务。
 *
 * 首页展示数据全部由现有岗位洞察、企业岗位和候选人服务实时汇总，避免前端并发请求
 * 多个业务接口，也不再依赖演示数据。
 */
@Service
public class EnterpriseDashboardService
{
    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("MM-dd");

    @Autowired
    private EnterpriseInsightsService insightsService;

    @Autowired
    private EnterpriseJobService jobService;

    @Autowired
    private TalentService talentService;

    public Map<String, Object> getDashboard()
    {
        List<Map<String, Object>> jobs = jobService.listJobs();
        List<Map<String, Object>> candidates = talentService.listCandidates(null, null, null);
        List<Map<String, Object>> emergingJobs = insightsService.getEmergingJobs();
        Map<String, Object> trendInsights = insightsService.getTrendInsights();

        Map<String, Integer> demandByDate = readDemandByDate(trendInsights);
        Map<String, Object> range7 = buildRange(demandByDate, 7);
        Map<String, Object> range30 = buildRange(demandByDate, 30);
        List<Integer> range30Values = rangeValues(range30);
        int currentWeek = sumLast(range30Values, 7, 0);
        int previousWeek = sumLast(range30Values, 7, 7);
        double growth = percentageChange(currentWeek, previousWeek);
        int demandIndex = sum(range30Values);
        if (demandIndex == 0)
        {
            // 无趋势信号时使用已收录岗位总量，仍然只展示数据库中的真实数量。
            demandIndex = emergingJobs.size();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("hero", hero());
        result.put("marketTrends", marketTrends(
                demandIndex, growth, countRecentJobs(emergingJobs, 7), range7, range30, emergingJobs));
        result.put("emergingPreview", emergingPreview(emergingJobs));
        result.put("recruitment", recruitment(jobs, candidates));
        result.put("setup", setup(jobs));
        return result;
    }

    private Map<String, Object> hero()
    {
        Map<String, Object> hero = new LinkedHashMap<>();
        hero.put("title", "技术变化，正在重新定义岗位能力");
        hero.put("summary", "洞察行业趋势与新兴岗位，让每一次招聘都对准未来真正需要的能力。");
        return hero;
    }

    private Map<String, Object> marketTrends(int demandIndex, double growth, int newJobs,
            Map<String, Object> range7, Map<String, Object> range30,
            List<Map<String, Object>> emergingJobs)
    {
        Map<String, Long> skillCounts = emergingJobs.stream()
                .flatMap(job -> stringList(job.get("techs")).stream())
                .collect(Collectors.groupingBy(value -> value, LinkedHashMap::new, Collectors.counting()));
        List<String> hotSkills = skillCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(6)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<String, Object> trends = new LinkedHashMap<>();
        trends.put("demandIndex", demandIndex);
        trends.put("demandDelta", growth);
        trends.put("growth", growth);
        trends.put("newJobs", newJobs);
        trends.put("hotSkills", hotSkills);
        trends.put("range7", range7);
        trends.put("range30", range30);
        return trends;
    }

    private List<Map<String, Object>> emergingPreview(List<Map<String, Object>> emergingJobs)
    {
        return emergingJobs.stream()
                .sorted(Comparator.comparingInt(job -> -number(job.get("heatGrowth"))))
                .limit(3)
                .map(job -> {
                    Map<String, Object> preview = new LinkedHashMap<>();
                    preview.put("id", job.get("id"));
                    preview.put("name", text(job.get("name")));
                    preview.put("industry", text(job.get("industry")));
                    preview.put("heatGrowth", number(job.get("heatGrowth")));
                    preview.put("techs", stringList(job.get("techs")).stream().limit(4).collect(Collectors.toList()));
                    preview.put("scenario", text(job.get("scenario")));
                    return preview;
                })
                .collect(Collectors.toList());
    }

    private Map<String, Object> recruitment(List<Map<String, Object>> jobs,
            List<Map<String, Object>> candidates)
    {
        int recruitingJobs = countBy(jobs, "status", "recruiting");
        int pending = countBy(candidates, "stage", "screening");
        int interview = countBy(candidates, "stage", "interview");
        int alternatives = countBy(candidates, "stage", "candidate");
        int rejected = countBy(candidates, "stage", "rejected");

        List<Integer> scores = candidates.stream()
                .filter(candidate -> "success".equals(text(candidate.get("parseStatus"))))
                .map(candidate -> number(candidate.get("matchScore")))
                .filter(score -> score > 0)
                .collect(Collectors.toList());
        int avgMatch = scores.isEmpty()
                ? 0
                : (int) Math.round(scores.stream().mapToInt(Integer::intValue).average().orElse(0));

        List<Map<String, Object>> funnel = new ArrayList<>();
        funnel.add(funnelItem("投递", candidates.size()));
        funnel.add(funnelItem("筛选", Math.max(0, candidates.size() - rejected)));
        funnel.add(funnelItem("面试", interview + alternatives));
        funnel.add(funnelItem("备选", alternatives));

        Map<String, Object> recruitment = new LinkedHashMap<>();
        recruitment.put("recruitingJobs", recruitingJobs);
        recruitment.put("pendingResumes", pending);
        recruitment.put("avgMatch", avgMatch);
        recruitment.put("interviewCandidates", interview);
        recruitment.put("funnel", funnel);
        return recruitment;
    }

    private Map<String, Object> setup(List<Map<String, Object>> jobs)
    {
        boolean profileDone = false;
        boolean organizationDone = false;
        try
        {
            SysUser user = SecurityUtils.getLoginUser().getUser();
            profileDone = user != null
                    && !text(user.getNickName()).isBlank()
                    && (!text(user.getPhonenumber()).isBlank() || !text(user.getEmail()).isBlank());
            organizationDone = user != null && user.getDeptId() != null;
        }
        catch (Exception ignored)
        {
            // 未登录场景由上层认证处理，完成度保持未完成即可。
        }
        boolean recruitmentDone = !jobs.isEmpty();

        List<Map<String, Object>> items = new ArrayList<>();
        items.add(setupItem("profile", "企业资料", "企业名称、联系方式与简介", profileDone));
        items.add(setupItem("discovery", "发现偏好", "关注行业、业务场景与技术方向", false));
        items.add(setupItem("organization", "组织与职级", "部门架构、负责人和职级规则", organizationDone));
        items.add(setupItem("recruitment", "招聘默认项", "岗位采用后的部门与发布默认值", recruitmentDone));

        long completed = items.stream().filter(item -> Boolean.TRUE.equals(item.get("done"))).count();
        Map<String, Object> setup = new LinkedHashMap<>();
        setup.put("overall", (int) (completed * 100 / items.size()));
        setup.put("items", items);
        return setup;
    }

    private Map<String, Integer> readDemandByDate(Map<String, Object> trendInsights)
    {
        Map<String, Integer> result = new LinkedHashMap<>();
        Object demandTrendObject = trendInsights.get("demandTrend");
        if (!(demandTrendObject instanceof Map<?, ?> demandTrend)) return result;
        List<String> dates = stringList(demandTrend.get("dates"));
        Object seriesObject = demandTrend.get("series");
        if (!(seriesObject instanceof List<?> series) || series.isEmpty()) return result;
        Object firstSeries = series.get(0);
        if (!(firstSeries instanceof Map<?, ?> seriesMap)) return result;
        Object valuesObject = seriesMap.get("values");
        if (!(valuesObject instanceof List<?> values)) return result;

        for (int i = 0; i < Math.min(dates.size(), values.size()); i++)
        {
            result.put(dates.get(i), number(values.get(i)));
        }
        return result;
    }

    private Map<String, Object> buildRange(Map<String, Integer> demandByDate, int days)
    {
        List<String> dates = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        LocalDate first = LocalDate.now().minusDays(days - 1L);
        for (int i = 0; i < days; i++)
        {
            String label = first.plusDays(i).format(DAY_LABEL);
            dates.add(label);
            values.add(demandByDate.getOrDefault(label, 0));
        }
        Map<String, Object> range = new LinkedHashMap<>();
        range.put("dates", dates);
        range.put("values", values);
        return range;
    }

    private int sumLast(List<Integer> values, int length, int offset)
    {
        int end = Math.max(0, values.size() - offset);
        int start = Math.max(0, end - length);
        return values.subList(start, end).stream().mapToInt(Integer::intValue).sum();
    }

    private int sum(List<Integer> values)
    {
        return values.stream().mapToInt(Integer::intValue).sum();
    }

    private List<Integer> rangeValues(Map<String, Object> range)
    {
        Object values = range.get("values");
        if (!(values instanceof Collection<?> collection)) return List.of();
        return collection.stream().map(this::number).collect(Collectors.toList());
    }

    private int countRecentJobs(List<Map<String, Object>> jobs, int days)
    {
        LocalDate firstDay = LocalDate.now().minusDays(days - 1L);
        int count = 0;
        for (Map<String, Object> job : jobs)
        {
            String updatedAt = text(job.get("updatedAt"));
            if (updatedAt.length() < 10) continue;
            try
            {
                if (!LocalDate.parse(updatedAt.substring(0, 10)).isBefore(firstDay)) count++;
            }
            catch (Exception ignored)
            {
                // 非标准日期不计入本周新增数。
            }
        }
        return count;
    }

    private double percentageChange(int current, int previous)
    {
        if (previous == 0) return current == 0 ? 0 : 100;
        return Math.round(((current - previous) * 1000.0 / previous)) / 10.0;
    }

    private int countBy(List<Map<String, Object>> rows, String field, String expected)
    {
        return (int) rows.stream().filter(row -> expected.equals(text(row.get(field)))).count();
    }

    private Map<String, Object> funnelItem(String stage, int value)
    {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("stage", stage);
        item.put("value", value);
        return item;
    }

    private Map<String, Object> setupItem(String key, String label, String description, boolean done)
    {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("key", key);
        item.put("label", label);
        item.put("desc", description);
        item.put("done", done);
        return item;
    }

    private List<String> stringList(Object value)
    {
        if (!(value instanceof Collection<?> collection)) return List.of();
        return collection.stream().map(this::text).filter(item -> !item.isBlank()).collect(Collectors.toList());
    }

    private int number(Object value)
    {
        if (value instanceof Number number) return number.intValue();
        try
        {
            return value == null ? 0 : Integer.parseInt(String.valueOf(value));
        }
        catch (NumberFormatException ignored)
        {
            return 0;
        }
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
