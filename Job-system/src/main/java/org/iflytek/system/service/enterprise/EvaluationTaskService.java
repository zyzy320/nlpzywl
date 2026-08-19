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

@Service
public class EvaluationTaskService {
    private final EvaluationMapper mapper;
    private final EvaluationDatasetService datasetService;
    private final EvaluationTaskRunner runner;
    private final ThreadPoolTaskExecutor executor;
    private final JdParserService parser;

    public EvaluationTaskService(EvaluationMapper mapper, EvaluationDatasetService datasetService,
            EvaluationTaskRunner runner, @Qualifier("threadPoolTaskExecutor") ThreadPoolTaskExecutor executor,
            JdParserService parser) {
        this.mapper = mapper;
        this.datasetService = datasetService;
        this.runner = runner;
        this.executor = executor;
        this.parser = parser;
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
        task.setAlgorithmVersion(parser.version());
        task.setStatus("PENDING");
        task.setCreateBy(username == null ? "" : username);
        mapper.insertTask(task);
        executor.execute(() -> runner.run(task.getId()));
        return task;
    }

    public List<Map<String, Object>> listTasks() { return mapper.selectTasks(); }

    public Map<String, Object> getTaskDetail(Long id) {
        EvaluationTask task = mapper.selectTask(id);
        if (task == null) throw new ServiceException("评测任务不存在");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("task", task);
        result.put("metrics", mapper.selectMetrics(id));
        result.put("errors", mapper.selectErrorResults(id));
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
}
