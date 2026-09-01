package org.iflytek.web.controller.system;

import org.iflytek.common.core.controller.BaseController;
import org.iflytek.common.core.domain.AjaxResult;
import org.iflytek.system.domain.RunEvaluationRequest;
import org.iflytek.system.service.enterprise.EvaluationDatasetService;
import org.iflytek.system.service.enterprise.EvaluationTaskService;
import org.iflytek.system.service.enterprise.JobMatchEvaluationService;
import org.iflytek.system.service.enterprise.ResumeBatchParseService;
import org.iflytek.system.service.enterprise.ResumeParseEvaluationService;
import org.iflytek.common.utils.file.FileUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/enterprise/evaluation")
public class EnterpriseEvaluationController extends BaseController {
    private final EvaluationDatasetService datasetService;
    private final EvaluationTaskService taskService;
    private final ResumeBatchParseService resumeBatchParseService;
    private final ResumeParseEvaluationService resumeParseEvaluationService;
    private final JobMatchEvaluationService jobMatchEvaluationService;

    public EnterpriseEvaluationController(EvaluationDatasetService datasetService, EvaluationTaskService taskService,
            ResumeBatchParseService resumeBatchParseService, ResumeParseEvaluationService resumeParseEvaluationService,
            JobMatchEvaluationService jobMatchEvaluationService) {
        this.datasetService = datasetService; this.taskService = taskService;
        this.resumeBatchParseService = resumeBatchParseService;
        this.resumeParseEvaluationService = resumeParseEvaluationService;
        this.jobMatchEvaluationService = jobMatchEvaluationService;
    }

    @PostMapping("/datasets/import")
    public AjaxResult importDataset(@RequestParam("rawFile") MultipartFile rawFile,
            @RequestParam("goldFile") MultipartFile goldFile,
            @RequestParam(value = "datasetName", required = false) String datasetName,
            @RequestParam(value = "version", required = false) String version) {
        return AjaxResult.success(datasetService.importDataset(rawFile, goldFile, datasetName, version, currentUser()));
    }

    @GetMapping("/datasets")
    public AjaxResult listDatasets() { return AjaxResult.success(datasetService.listDatasets()); }

    @PostMapping("/datasets/{id}/freeze")
    public AjaxResult freezeDataset(@PathVariable Long id) {
        datasetService.freezeDataset(id); return AjaxResult.success();
    }

    @PostMapping("/tasks/run")
    public AjaxResult run(@RequestBody RunEvaluationRequest request) {
        return AjaxResult.success(taskService.createAndRun(request, currentUser()));
    }

    @PostMapping("/jd/evaluate")
    public AjaxResult evaluateJdInMemory(@RequestParam("rawFile") MultipartFile rawFile,
            @RequestParam("goldFile") MultipartFile goldFile,
            @RequestParam(value = "datasetName", required = false) String datasetName,
            @RequestParam(value = "version", required = false) String version,
            @RequestParam(value = "datasetSplit", required = false) String datasetSplit) {
        return AjaxResult.success(taskService.evaluateInMemory(rawFile, goldFile, datasetName, version,
                datasetSplit, currentUser()));
    }

    @PostMapping("/jd/parsed-excel")
    public void exportJdParsedExcel(@RequestParam("rawFile") MultipartFile rawFile,
            @RequestParam("goldFile") MultipartFile goldFile,
            @RequestParam("taskId") Long taskId,
            HttpServletResponse response) throws Exception {
        byte[] content = taskService.buildJdParsedExcel(rawFile, goldFile, taskId);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        FileUtils.setAttachmentResponseHeader(response, "JD_extracted_岗位名称学历专业工作年限动词技能.xlsx");
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
    }

    @GetMapping("/tasks")
    public AjaxResult listTasks() { return AjaxResult.success(taskService.listTasks()); }

    @GetMapping("/tasks/overview")
    public AjaxResult overview() { return AjaxResult.success(taskService.getOverview()); }

    @GetMapping("/tasks/{id}")
    public AjaxResult task(@PathVariable Long id) { return AjaxResult.success(taskService.getTaskDetail(id)); }

    @DeleteMapping("/tasks/{id}")
    public AjaxResult deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id); return AjaxResult.success();
    }

    @PostMapping("/resumes/batch-parse")
    public AjaxResult batchParseResumes(@RequestParam("file") MultipartFile file) {
        return AjaxResult.success(resumeBatchParseService.parse(file));
    }

    @PostMapping("/resumes/evaluate")
    public AjaxResult evaluateResumes(@RequestParam("rawFile") MultipartFile rawFile,
            @RequestParam("goldFile") MultipartFile goldFile) {
        return AjaxResult.success(resumeParseEvaluationService.evaluate(rawFile, goldFile, currentUser()));
    }

    @GetMapping("/resumes/latest-evaluation")
    public AjaxResult latestResumeEvaluation() {
        return AjaxResult.success(resumeParseEvaluationService.latestEvaluation());
    }

    @GetMapping("/resumes/evaluations/{taskId}")
    public AjaxResult resumeEvaluation(@PathVariable Long taskId) {
        return AjaxResult.success(resumeParseEvaluationService.evaluationByTaskId(taskId));
    }

    @PostMapping("/resumes/evaluation-excel")
    public void exportResumeEvaluationExcel(@RequestParam("taskId") Long taskId,
            HttpServletResponse response) throws Exception {
        byte[] content = resumeParseEvaluationService.buildResultExcel(taskId);
        String fileName = "简历解析测评结果.xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        FileUtils.setAttachmentResponseHeader(response, fileName);
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
    }

    @PostMapping("/job-match/run")
    public AjaxResult evaluateJobMatch(@RequestParam("file") MultipartFile file,
            @RequestParam(value = "threshold", required = false) Integer threshold) {
        return AjaxResult.success(jobMatchEvaluationService.evaluate(file, threshold));
    }

    @GetMapping("/job-match/template")
    public void downloadJobMatchTemplate(HttpServletResponse response) throws Exception {
        byte[] content = jobMatchEvaluationService.template();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=job_match_evaluation_template.xlsx");
        response.setContentLength(content.length);
        response.getOutputStream().write(content);
    }

    @PostMapping("/job-match/auto-run")
    public AjaxResult autoEvaluateJobMatch(@RequestParam(value = "threshold", required = false) Integer threshold) {
        return AjaxResult.success(jobMatchEvaluationService.autoEvaluate(threshold));
    }

    @PostMapping("/job-match/latest-parsed")
    public AjaxResult evaluateLatestParsedJobMatch(@RequestParam(value = "threshold", required = false) Integer threshold) {
        return AjaxResult.success(jobMatchEvaluationService.evaluateLatestParsed(threshold, currentUser()));
    }

    @GetMapping("/job-match/histories")
    public AjaxResult listJobMatchHistories(@RequestParam(value = "limit", required = false) Integer limit) {
        return AjaxResult.success(jobMatchEvaluationService.listLinkedEvaluationHistories(currentUser(), limit));
    }

    @GetMapping("/job-match/histories/{historyId}")
    public AjaxResult getJobMatchHistory(@PathVariable Long historyId) {
        return AjaxResult.success(jobMatchEvaluationService.linkedEvaluationHistory(historyId, currentUser()));
    }

    @DeleteMapping("/job-match/histories/{historyId}")
    public AjaxResult deleteJobMatchHistory(@PathVariable Long historyId) {
        jobMatchEvaluationService.deleteLinkedEvaluationHistory(historyId, currentUser());
        return AjaxResult.success();
    }

    private String currentUser() {
        try { return getUsername(); } catch (Exception ignored) { return "enterprise"; }
    }
}
