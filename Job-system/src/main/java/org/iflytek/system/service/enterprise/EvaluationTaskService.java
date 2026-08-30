package org.iflytek.system.service.enterprise;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.EvaluationDataset;
import org.iflytek.system.domain.EvaluationTask;
import org.iflytek.system.domain.RunEvaluationRequest;
import org.iflytek.system.mapper.EvaluationMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EvaluationTaskService {
    private final EvaluationMapper mapper;
    private final EvaluationDatasetService datasetService;
    private final EvaluationTaskRunner runner;
    private final ThreadPoolTaskExecutor executor;
    private final JdBatchParserService batchParser;

    public EvaluationTaskService(EvaluationMapper mapper, EvaluationDatasetService datasetService,
            EvaluationTaskRunner runner, @Qualifier("threadPoolTaskExecutor") ThreadPoolTaskExecutor executor,
            JdBatchParserService batchParser) {
        this.mapper = mapper;
        this.datasetService = datasetService;
        this.runner = runner;
        this.executor = executor;
        this.batchParser = batchParser;
    }

    public EvaluationTask createAndRun(RunEvaluationRequest request, String username) {
        if (request == null || request.getDatasetId() == null) throw new ServiceException("请选择数据集");
        EvaluationDataset dataset = datasetService.getDataset(request.getDatasetId());
        if (!("VALIDATED".equals(dataset.getStatus()) || "FROZEN".equals(dataset.getStatus()))) {
            throw new ServiceException("数据集尚未通过预检");
        }
        String split = blank(request.getDatasetSplit()) ? "all" : request.getDatasetSplit();
        if (!List.of("all", "dev", "regression", "blind_test").contains(split)) throw new ServiceException("不支持的数据集分组");
        EvaluationTask task = new EvaluationTask();
        task.setTaskCode("EVAL-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        task.setTaskName(blank(request.getTaskName()) ? dataset.getDatasetName() + "-JD解析评测" : request.getTaskName().trim());
        task.setDatasetId(dataset.getId());
        task.setDatasetSplit(split);
        task.setTaskType("JD_PARSE");
        task.setAlgorithmVersion("jd-excel-json-matcher-v1.0");
        task.setStatus("PENDING");
        task.setCreateBy(username == null ? "" : username);
        mapper.insertTask(task);
        executor.execute(() -> runner.run(task.getId()));
        return task;
    }

    public Map<String, Object> evaluateInMemory(MultipartFile rawFile, MultipartFile goldFile,
            String datasetName, String version, String datasetSplit, String username) {
        JdBatchParserService.ParseResult parsed = batchParser.parse(rawFile);
        EvaluationDatasetService.DatasetContent content = datasetService.readParsedAndValidate(parsed.excelBytes(), goldFile);
        String split = blank(datasetSplit) ? "all" : datasetSplit;
        if (!List.of("all", "dev", "regression", "blind_test").contains(split)) {
            throw new ServiceException("不支持的数据集分组");
        }
        int selectedCount = (int) content.samples.stream()
                .filter(item -> "all".equals(split) || split.equals(item.split))
                .count();
        if (selectedCount == 0) throw new ServiceException("所选分组没有评测样本");

        EvaluationTask task = new EvaluationTask();
        task.setTaskCode("EVAL-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        task.setTaskName(blank(datasetName) ? "岗位JD金标准数据集-JD解析评测" : datasetName.trim() + "-JD解析评测");
        task.setDatasetId(null);
        task.setDatasetSplit(split);
        task.setTaskType("JD_PARSE");
        task.setAlgorithmVersion(parsed.version());
        task.setStatus("PENDING");
        task.setTotalCount(selectedCount);
        task.setCompletedCount(0);
        task.setSuccessCount(0);
        task.setFailedCount(0);
        task.setCreateBy(username == null ? "" : username);
        mapper.insertTaskWithoutDataset(task);

        runner.runInMemory(task.getId(), content, split);

        Map<String, Object> result = getTaskDetail(task.getId());
        Map<String, Object> validation = new LinkedHashMap<>();
        validation.put("valid", true);
        validation.put("sampleCount", content.samples.size());
        validation.put("rawAndGoldMatched", true);
        validation.put("splitCounts", content.splitCounts);
        validation.put("checks", List.of("原始岗位Excel格式正确", "Java五维解析成功", "sample_id唯一且完全对应", "金标准结构完整", "样本数不少于100"));
        result.put("validation", validation);
        result.put("datasetName", blank(datasetName) ? "岗位JD金标准数据集" : datasetName.trim());
        result.put("version", blank(version) ? "v1.0" : version.trim());
        result.put("parsedFileName", "JD_extracted_岗位名称学历专业工作年限动词技能.xlsx");
        result.put("parserVersion", parsed.version());
        return result;
    }

    public List<Map<String, Object>> listTasks() { return mapper.selectTasks(); }

    public byte[] buildJdAcceptancePackage(MultipartFile rawFile, MultipartFile goldFile, Long taskId) {
        if (taskId == null) throw new ServiceException("缺少JD评测任务ID");
        EvaluationTask task = mapper.selectTask(taskId);
        if (task == null || !"JD_PARSE".equals(task.getTaskType())) throw new ServiceException("JD评测任务不存在");
        if (!"COMPLETED".equals(task.getStatus())) throw new ServiceException("JD评测尚未完成，不能导出验收包");
        return batchParser.buildAcceptancePackage(rawFile, goldFile);
    }

    public Map<String, Object> getTaskDetail(Long id) {
        EvaluationTask task = mapper.selectTask(id);
        if (task == null) throw new ServiceException("评测任务不存在");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("task", task);
        result.put("metrics", mapper.selectMetrics(id));
        result.put("errors", mapper.selectErrorResults(id));
        result.put("results", mapper.selectResults(id));
        return result;
    }

    public Map<String, Object> getOverview() {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> allTasks = mapper.selectTasks();
        result.put("recentTasks", allTasks.stream().limit(5).toList());

        for (String type : List.of("JD_PARSE", "RESUME_PARSE", "JOB_MATCH")) {
            Map<String, Object> latest = mapper.selectLatestCompletedTaskByType(type);
            if (latest != null) {
                Long taskId = ((Number) latest.get("id")).longValue();
                List<Map<String, Object>> metrics = mapper.selectMetrics(taskId);
                Map<String, Object> section = new LinkedHashMap<>();
                section.put("task", latest);
                section.put("metrics", metrics);
                if ("RESUME_PARSE".equals(type)) {
                    // OVERALL is a legacy weighted score. Rebuild the field accuracy
                    // from the persisted field counters for the overview.
                    long correct = 0L;
                    long evaluated = 0L;
                    for (Map<String, Object> metric : metrics) {
                        if (!"FIELD".equals(metric.get("metricScope"))
                                || "skills".equals(metric.get("metricName"))) continue;
                        correct += number(metric.get("correctCount"));
                        evaluated += number(metric.get("evaluatedCount"));
                    }
                    section.put("scalarAccuracy", evaluated == 0 ? null : (double) correct / evaluated);
                }
                result.put(type, section);
            } else {
                result.put(type, null);
            }
        }
        return result;
    }

    @Transactional
    public void deleteTask(Long id) {
        EvaluationTask task = mapper.selectTask(id);
        if (task == null) throw new ServiceException("评测任务不存在或已删除");
        if ("PENDING".equals(task.getStatus()) || "RUNNING".equals(task.getStatus())) {
            throw new ServiceException("任务正在执行，不能删除");
        }
        mapper.deleteMetrics(id);
        mapper.deleteResumeParseResults(id);
        mapper.deleteResults(id);
        if (mapper.deleteTask(id) == 0) throw new ServiceException("删除评测任务失败");
    }

    private boolean blank(String value) { return value == null || value.trim().isEmpty(); }

    private long number(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }
}
