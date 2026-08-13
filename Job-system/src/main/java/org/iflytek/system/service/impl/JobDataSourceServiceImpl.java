package org.iflytek.system.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.JobDataSource;
import org.iflytek.system.mapper.JobDataSourceMapper;
import org.iflytek.system.service.IJobDataSourceService;

/**
 * 数据源管理Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class JobDataSourceServiceImpl implements IJobDataSourceService
{
    private static final Logger log = LoggerFactory.getLogger(JobDataSourceServiceImpl.class);
    private static final String RESULT_MARKER = "JOB_SCRAPER_RESULT=";

    @Autowired
    private JobDataSourceMapper jobDataSourceMapper;

    @Value("${crawler.job-scraper.python:python}")
    private String jobScraperPython;

    @Value("${crawler.job-scraper.work-dir:D:/wqq/spider/firecrawl-main/job_scraper}")
    private String jobScraperWorkDir;

    @Value("${crawler.job-scraper.config-file:config.yaml}")
    private String jobScraperConfigFile;

    @Value("${crawler.job-scraper.timeout-seconds:900}")
    private int jobScraperTimeoutSeconds;

    /**
     * 查询数据源列表
     * 
     * @param jobDataSource 数据源信息
     * @return 数据源集合
     */
    @Override
    public List<JobDataSource> selectJobDataSourceList(JobDataSource jobDataSource)
    {
        normalizeAliases(jobDataSource, false);
        return jobDataSourceMapper.selectJobDataSourceList(jobDataSource);
    }

    /**
     * 查询岗位和新闻数据今天的实际入库时间趋势。
     */
    @Override
    public List<Map<String, Object>> selectTodayCrawlTrend(String date)
    {
        return jobDataSourceMapper.selectTodayCrawlTrend(date);
    }

    /**
     * 绠＄悊绔暟鎹潵婧愪笌娓呮礂澶勭悊姒傝銆?
     */
    @Override
    public Map<String, Object> selectProcessingOverview()
    {
        Map<String, Object> overview = jobDataSourceMapper.selectProcessingOverview();
        if (overview == null)
        {
            overview = new LinkedHashMap<>();
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overview", overview);
        result.put("sourceTypes", jobDataSourceMapper.selectProcessingSourceTypes());
        result.put("rawStatus", jobDataSourceMapper.selectRawStatusStats());
        result.put("scoreBands", jobDataSourceMapper.selectScoreBandStats());
        result.put("recentRaw", jobDataSourceMapper.selectRecentRawRecords());
        result.put("cleaningSamples", buildDiverseCleaningSamples(jobDataSourceMapper.selectCleaningSamples()));
        result.put("keywords", buildKeywordStats(jobDataSourceMapper.selectKeywordRows()));
        result.put("pipeline", buildProcessingPipeline(overview));
        return result;
    }

    /**
     * 清洗对照最多展示十条真实记录：先覆盖不同原始载荷格式，再用尚未展示的渠道补足。
     * 格式和渠道都没有新增信息时不重复凑数。
     */
    private List<Map<String, Object>> buildDiverseCleaningSamples(List<Map<String, Object>> rows)
    {
        if (rows == null || rows.isEmpty()) return new ArrayList<>();

        List<Map<String, Object>> result = new ArrayList<>();
        Set<String> selectedFormats = new java.util.LinkedHashSet<>();
        Set<String> selectedSources = new java.util.LinkedHashSet<>();
        Set<String> selectedSamples = new java.util.LinkedHashSet<>();

        // 第一轮：每种真实原始格式先取一条。
        for (Map<String, Object> row : rows)
        {
            String format = String.valueOf(row.get("rawFormat"));
            if (selectedFormats.add(format))
            {
                result.add(row);
                selectedSources.add(cleaningChannelKey(row));
                selectedSamples.add(cleaningSampleKey(row));
            }
            if (result.size() >= 10) return result;
        }

        // 第二轮：不足十条时，仅用尚未展示的真实渠道补充。
        for (Map<String, Object> row : rows)
        {
            if (result.size() >= 10) break;
            String channelKey = cleaningChannelKey(row);
            String sampleKey = cleaningSampleKey(row);
            if (!selectedSamples.contains(sampleKey) && selectedSources.add(channelKey))
            {
                result.add(row);
                selectedSamples.add(sampleKey);
            }
        }
        return result;
    }

    private String cleaningChannelKey(Map<String, Object> row)
    {
        return String.valueOf(row.get("sourceType")) + "|" + String.valueOf(row.get("sourceName"));
    }

    private String cleaningSampleKey(Map<String, Object> row)
    {
        return String.valueOf(row.get("rawFormat")) + "|" + String.valueOf(row.get("rawId"));
    }

    /**
     * 根据ID查询数据源
     * 
     * @param id 数据源ID
     * @return 数据源
     */
    @Override
    public JobDataSource selectJobDataSourceById(Long id)
    {
        return jobDataSourceMapper.selectJobDataSourceById(id);
    }

    /**
     * 新增数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    @Override
    public int insertJobDataSource(JobDataSource jobDataSource)
    {
        normalizeAliases(jobDataSource, true);
        return jobDataSourceMapper.insertJobDataSource(jobDataSource);
    }

    /**
     * 修改数据源
     * 
     * @param jobDataSource 数据源信息
     * @return 结果
     */
    @Override
    public int updateJobDataSource(JobDataSource jobDataSource)
    {
        normalizeAliases(jobDataSource, false);
        return jobDataSourceMapper.updateJobDataSource(jobDataSource);
    }

    /**
     * 批量删除数据源
     * 
     * @param ids 需要删除的数据源ID
     * @return 结果
     */
    @Override
    public int deleteJobDataSourceByIds(Long[] ids)
    {
        return jobDataSourceMapper.deleteJobDataSourceByIds(ids);
    }

    /**
     * 删除数据源信息
     * 
     * @param id 数据源ID
     * @return 结果
     */
    @Override
    public int deleteJobDataSourceById(Long id)
    {
        return jobDataSourceMapper.deleteJobDataSourceById(id);
    }

    /**
     * 管理端只负责选择数据源并启动 Python 爬虫；抓取、解析、去重、评分和入库均由爬虫完成。
     */
    @Override
    public Map<String, Object> crawl(String sourceType, List<Long> sourceIds)
    {
        JobDataSource query = new JobDataSource();
        query.setEnabled(1);
        if (!isBlank(sourceType))
        {
            query.setSourceType(sourceType.trim());
        }

        List<JobDataSource> targets = jobDataSourceMapper.selectJobDataSourceList(query);
        if (sourceIds != null && !sourceIds.isEmpty())
        {
            Set<Long> idSet = sourceIds.stream().collect(Collectors.toSet());
            targets = targets.stream()
                .filter(item -> idSet.contains(item.getId()))
                .collect(Collectors.toList());
        }

        if (targets.isEmpty())
        {
            return emptyResult();
        }

        try
        {
            JSONObject summary = runJobScraper(targets);
            return buildResult(targets, summary);
        }
        catch (Exception exception)
        {
            String error = friendlyProcessError(exception);
            log.warn("Python岗位爬虫执行失败，targets={}，error={}",
                targets.stream().map(JobDataSource::getSourceName).collect(Collectors.toList()),
                error);
            return failedResult(targets, error);
        }
    }

    private List<Map<String, Object>> buildProcessingPipeline(Map<String, Object> overview)
    {
        List<Map<String, Object>> pipeline = new ArrayList<>();
        pipeline.add(pipelineStep("01", "多源采集", "新闻媒体/政策报告按关键词采趋势，招聘网站/企业官网采岗位原始页。", numberValue(overview.get("enabledSourceCount")), "个启用信源"));
        pipeline.add(pipelineStep("02", "原始入库", "保留原始标题、原文链接、真实载荷格式与采集状态，便于追溯 HTML、Markdown、API JSON 和 OCR 文本。", numberValue(overview.get("rawCount")), "条原始记录"));
        pipeline.add(pipelineStep("03", "清洗解析", "去除失败/无效记录，抽取岗位名称、公司、薪资、职责、要求、标签等字段。", numberValue(overview.get("rawProcessedCount")), "条已处理"));
        pipeline.add(pipelineStep("04", "聚合可用", "将清洗后的岗位聚合写入 emerging_job_cluster，并用 emerging_job_evidence 保留来源证据。", numberValue(overview.get("jobCount")), "条岗位"));
        pipeline.add(pipelineStep("05", "趋势与评分", "结合新闻关键词、岗位标签、标题命中、质量完整度等计算岗位价值。", numberValue(overview.get("trendSignalCount")), "条趋势信号"));
        return pipeline;
    }

    private Map<String, Object> pipelineStep(String code, String title, String desc, Number count, String unit)
    {
        Map<String, Object> step = new LinkedHashMap<>();
        step.put("code", code);
        step.put("title", title);
        step.put("desc", desc);
        step.put("count", count);
        step.put("unit", unit);
        return step;
    }

    private List<Map<String, Object>> buildKeywordStats(List<Map<String, Object>> rows)
    {
        Map<String, Integer> counter = new LinkedHashMap<>();
        if (rows != null)
        {
            for (Map<String, Object> row : rows)
            {
                Object raw = row.get("keywords");
                if (raw == null)
                {
                    continue;
                }
                String[] parts = raw.toString().split("[,，;；、\\n\\r\\t/]+");
                for (String part : parts)
                {
                    String keyword = part == null ? "" : part.trim();
                    // 去掉首尾的包裹符：【】「」『』[]（）()《》以及英文/中文单双引号
                    if (!keyword.isEmpty())
                    {
                        keyword = keyword.replaceAll("^[\\[\\u3010\\uff08(\\u300A\\u300C\\u300E\"\\u201C\\u2018'`]+", "")
                                         .replaceAll("[\\]\\u3011\\uff09)\\u300B\\u300D\\u300F\"\\u201D\\u2019'`]+$", "")
                                         .trim();
                    }
                    if (keyword.length() < 2 || keyword.length() > 24)
                    {
                        continue;
                    }
                    counter.merge(keyword, 1, Integer::sum);
                }
            }
        }

        return counter.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(50)
            .map(entry -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", entry.getKey());
                item.put("count", entry.getValue());
                return item;
            })
            .collect(Collectors.toList());
    }

    private Number numberValue(Object value)
    {
        return value instanceof Number number ? number : 0;
    }

    private JSONObject runJobScraper(List<JobDataSource> targets) throws Exception
    {
        File workDirectory = new File(jobScraperWorkDir).getCanonicalFile();
        if (!workDirectory.isDirectory())
        {
            throw new IllegalStateException("Python爬虫目录不存在：" + workDirectory);
        }
        File mainFile = new File(workDirectory, "main.py");
        if (!mainFile.isFile())
        {
            throw new IllegalStateException("Python爬虫入口不存在：" + mainFile);
        }

        List<String> command = new ArrayList<>();
        command.add(isBlank(jobScraperPython) ? "python" : jobScraperPython.trim());
        command.add(mainFile.getName());
        command.add("--mode");
        command.add("once");
        command.add("--config");
        command.add(isBlank(jobScraperConfigFile) ? "config.yaml" : jobScraperConfigFile.trim());
        for (JobDataSource target : targets)
        {
            command.add("--source-name");
            command.add(target.getSourceName());
        }

        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(workDirectory);
        processBuilder.redirectErrorStream(true);
        processBuilder.environment().put("PYTHONIOENCODING", "utf-8");
        processBuilder.environment().put("PYTHONUTF8", "1");

        Process process = processBuilder.start();
        CompletableFuture<String> outputFuture = CompletableFuture.supplyAsync(
            () -> readProcessOutput(process));
        int timeoutSeconds = Math.max(30, jobScraperTimeoutSeconds);
        boolean completed = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        if (!completed)
        {
            process.destroyForcibly();
            throw new IllegalStateException("Python爬虫执行超时（" + timeoutSeconds + "秒）");
        }

        String output = outputFuture.get(10, TimeUnit.SECONDS);
        JSONObject summary = parseSummary(output);
        if (summary == null)
        {
            throw new IllegalStateException("Python爬虫未返回执行汇总：" + outputTail(output));
        }
        if (process.exitValue() != 0)
        {
            String error = summary.getString("error");
            throw new IllegalStateException(isBlank(error) ? outputTail(output) : error);
        }
        return summary;
    }

    private String readProcessOutput(Process process)
    {
        try
        {
            return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
        catch (IOException exception)
        {
            throw new IllegalStateException("读取Python爬虫输出失败", exception);
        }
    }

    private JSONObject parseSummary(String output)
    {
        if (isBlank(output))
        {
            return null;
        }
        int markerIndex = output.lastIndexOf(RESULT_MARKER);
        if (markerIndex < 0)
        {
            return null;
        }
        int jsonStart = markerIndex + RESULT_MARKER.length();
        int lineEnd = output.indexOf('\n', jsonStart);
        String json = (lineEnd < 0 ? output.substring(jsonStart) : output.substring(jsonStart, lineEnd)).trim();
        try
        {
            return JSON.parseObject(json);
        }
        catch (Exception exception)
        {
            log.warn("无法解析Python爬虫汇总：{}", json);
            return null;
        }
    }

    private Map<String, Object> buildResult(List<JobDataSource> targets, JSONObject summary)
    {
        int targetCount = summary.getIntValue("targetCount", targets.size());
        int successSourceCount = summary.getIntValue("successSourceCount", 0);
        int failedSourceCount = summary.getIntValue(
            "failedSourceCount", Math.max(0, targetCount - successSourceCount));
        int jobSuccessCount = summary.getIntValue("jobSuccessCount", 0);
        int jobFailedCount = summary.getIntValue("jobFailedCount", 0);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("targetCount", targetCount);
        result.put("successCount", successSourceCount);
        result.put("failedCount", failedSourceCount);
        result.put("jobCount", jobSuccessCount + jobFailedCount);
        result.put("insertedCount", jobSuccessCount);
        result.put("updatedCount", 0);
        result.put("jobFailedCount", jobFailedCount);
        result.put("details", summaryDetails(summary));
        return result;
    }

    private List<Map<String, Object>> summaryDetails(JSONObject summary)
    {
        List<Map<String, Object>> details = new ArrayList<>();
        JSONArray values = summary.getJSONArray("details");
        if (values == null)
        {
            return details;
        }
        for (Object value : values)
        {
            JSONObject item = value instanceof JSONObject
                ? (JSONObject) value : JSON.parseObject(String.valueOf(value));
            details.add(new LinkedHashMap<>(item));
        }
        return details;
    }

    private Map<String, Object> emptyResult()
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("targetCount", 0);
        result.put("successCount", 0);
        result.put("failedCount", 0);
        result.put("jobCount", 0);
        result.put("insertedCount", 0);
        result.put("updatedCount", 0);
        result.put("jobFailedCount", 0);
        result.put("details", new ArrayList<>());
        return result;
    }

    private Map<String, Object> failedResult(List<JobDataSource> targets, String error)
    {
        Map<String, Object> result = emptyResult();
        result.put("targetCount", targets.size());
        result.put("failedCount", targets.size());
        List<Map<String, Object>> details = new ArrayList<>();
        for (JobDataSource target : targets)
        {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("id", target.getId());
            detail.put("name", target.getSourceName());
            detail.put("type", target.getSourceType());
            detail.put("success", false);
            detail.put("error", error);
            details.add(detail);
        }
        result.put("details", details);
        return result;
    }

    private String friendlyProcessError(Exception exception)
    {
        String message = exception.getMessage();
        if (exception instanceof IOException)
        {
            return "无法启动Python爬虫，请确认Python已安装且爬虫路径配置正确";
        }
        return isBlank(message) ? "Python爬虫执行失败" : message;
    }

    private String outputTail(String output)
    {
        if (isBlank(output))
        {
            return "无输出";
        }
        String value = output.trim();
        return value.length() <= 600 ? value : value.substring(value.length() - 600);
    }

    private void normalizeAliases(JobDataSource dataSource, boolean applyDefaults)
    {
        if (dataSource == null)
        {
            return;
        }

        if (isBlank(dataSource.getSourceName()) && !isBlank(dataSource.getName()))
        {
            dataSource.setSourceName(dataSource.getName());
        }
        if (isBlank(dataSource.getName()) && !isBlank(dataSource.getSourceName()))
        {
            dataSource.setName(dataSource.getSourceName());
        }

        if (isBlank(dataSource.getSourceType()) && !isBlank(dataSource.getType()))
        {
            dataSource.setSourceType(dataSource.getType());
        }
        if (isBlank(dataSource.getType()) && !isBlank(dataSource.getSourceType()))
        {
            dataSource.setType(dataSource.getSourceType());
        }

        if (isBlank(dataSource.getBaseUrl()) && !isBlank(dataSource.getUrl()))
        {
            dataSource.setBaseUrl(dataSource.getUrl());
        }
        if (isBlank(dataSource.getUrl()) && !isBlank(dataSource.getBaseUrl()))
        {
            dataSource.setUrl(dataSource.getBaseUrl());
        }

        if (isBlank(dataSource.getCompanyName()) && !isBlank(dataSource.getDescription()))
        {
            dataSource.setCompanyName(dataSource.getDescription());
        }

        if (!isBlank(dataSource.getStatus()) && dataSource.getEnabled() == null)
        {
            dataSource.setEnabled("error".equals(dataSource.getStatus()) ? 0 : 1);
        }

        if (applyDefaults)
        {
            if (dataSource.getEnabled() == null)
            {
                dataSource.setEnabled(1);
            }
            if (dataSource.getCrawlInterval() == null)
            {
                dataSource.setCrawlInterval(3600);
            }
            if (dataSource.getPriority() == null)
            {
                dataSource.setPriority(0);
            }
            if (dataSource.getMinQualityScore() == null)
            {
                dataSource.setMinQualityScore(50);
            }
            if (dataSource.getMinEmergingScore() == null)
            {
                dataSource.setMinEmergingScore(30);
            }
            if (isBlank(dataSource.getReviewStatus()))
            {
                dataSource.setReviewStatus("pending_review");
            }
        }
    }

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
