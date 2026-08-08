package org.iflytek.web.controller.candidate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.iflytek.common.annotation.Anonymous;
import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.R;
import org.iflytek.common.core.page.TableDataInfo;
import org.iflytek.system.domain.EntJob;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.EntJobMapper;
import org.iflytek.system.mapper.JobPositionMapper;

/**
 * 求职者端岗位查询，数据与管理员端岗位管理共用 job_position 表。
 *
     * 审核状态由服务端固定限制，关键词直接返回管理员维护的 tags，
     * 不在接口层根据岗位描述推断或补充关键词。
 */
@RestController
@RequestMapping("/candidate/position")
public class CandidateJobPositionController extends BaseController
{
    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private EntJobMapper entJobMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/list")
    @Anonymous
    public TableDataInfo list()
    {
        List<JobPosition> list = new ArrayList<>(jobPositionMapper.selectApprovedJobPositionList());
        try
        {
            EntJob example = new EntJob();
            example.setStatus("0");
            for (EntJob entJob : entJobMapper.selectEntJobList(example))
            {
                if (!"published".equalsIgnoreCase(entJob.getPublishStatus())) continue;
                JobPosition converted = toJobPosition(entJob);
                if (converted == null) continue;
                if (list.stream().noneMatch(j -> j.getId() != null && j.getId().equals(converted.getId())))
                {
                    list.add(converted);
                }
            }
        }
        catch (Exception ignored)
        {
        }
        list.sort(Comparator
            .comparing((JobPosition j) -> j.getSourceId() == null ? 1 : 0, Comparator.reverseOrder())
            .thenComparing(JobPosition::getPublishDate, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(JobPosition::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        return getDataTable(list);
    }

    private JobPosition toJobPosition(EntJob entJob)
    {
        JobPosition job = new JobPosition();
        long syntheticId = 1_000_000_000L + (entJob.getId() == null ? 0L : entJob.getId());
        job.setId(syntheticId);
        job.setTitle(entJob.getName() == null || entJob.getName().isBlank() ? "未命名岗位" : entJob.getName());
        job.setJd(firstNonBlank(entJob.getIntro(), entJob.getResponsibilities()));
        job.setRequirements(entJob.getRequirements());
        Map<String, Object> metadata = readMetadata(entJob.getRemark());
        job.setCompany(value(metadata.get("company"), "职引科技有限公司"));
        job.setLocation(value(metadata.get("location"), value(metadata.get("city"), "")));
        job.setSalary(value(metadata.get("salary"), "薪资面议"));
        String tagsSource = firstNonBlank(entJob.getRequiredSkills(), stringify(metadata.get("requiredSkills")));
        job.setTags(tagsSource);
        job.setStatus("approved");
        job.setSource(null);
        job.setSourceType("manual");
        job.setSourceId(null);
        job.setSourceUrl(null);
        job.setEmergingScore(number(metadata.get("emergingScore"), 0));
        job.setQualityScore(number(metadata.get("qualityScore"), 0));
        job.setPublishDate(entJob.getUpdateTime() != null ? entJob.getUpdateTime() : entJob.getCreateTime());
        job.setCreateTime(entJob.getCreateTime());
        job.setUpdateTime(entJob.getUpdateTime());
        return job;
    }

    private Map<String, Object> readMetadata(String remark)
    {
        if (remark == null || remark.isBlank()) return new java.util.LinkedHashMap<>();
        try
        {
            return objectMapper.readValue(remark, new TypeReference<Map<String, Object>>() {});
        }
        catch (Exception ignored)
        {
            return new java.util.LinkedHashMap<>();
        }
    }

    private String firstNonBlank(String... values)
    {
        for (String v : values)
        {
            if (v != null && !v.isBlank()) return v;
        }
        return "";
    }

    private String value(Object source, String defaultValue)
    {
        if (source == null) return defaultValue;
        String s = source.toString().trim();
        return s.isEmpty() ? defaultValue : s;
    }

    private int number(Object source, int defaultValue)
    {
        if (source == null) return defaultValue;
        if (source instanceof Number n) return n.intValue();
        try { return Integer.parseInt(source.toString().trim()); }
        catch (Exception ignored) { return defaultValue; }
    }

    private String stringify(Object source)
    {
        if (source == null) return "";
        if (source instanceof String s) return s;
        if (source instanceof List<?> list)
        {
            return list.stream()
                .map(Object::toString)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.joining(","));
        }
        try { return objectMapper.writeValueAsString(source); }
        catch (Exception ignored) { return source.toString(); }
    }

    @GetMapping("/weekly-new-count")
    @Anonymous
    public R<Integer> weeklyNewCount()
    {
        return R.ok(jobPositionMapper.countApprovedJobPositionsCreatedThisWeek());
    }

    @GetMapping("/emerging-trends")
    @Anonymous
    public R<List<JobPosition>> emergingTrends(@RequestParam(defaultValue = "10") int limit)
    {
        List<JobPosition> list = jobPositionMapper.selectEmergingJobTrends(limit);
        return R.ok(list);
    }
}