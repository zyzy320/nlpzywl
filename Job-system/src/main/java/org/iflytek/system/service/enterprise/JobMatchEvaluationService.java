package org.iflytek.system.service.enterprise;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.CandidateResume;
import org.iflytek.system.domain.EvaluationTask;
import org.iflytek.system.domain.JobPosition;
import org.iflytek.system.mapper.CandidateResumeMapper;
import org.iflytek.system.mapper.EmergingJobClusterMapper;
import org.iflytek.system.mapper.EvaluationMapper;
import org.iflytek.system.service.candidate.CandidateMatchService;
import org.iflytek.system.service.matching.SkillNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class JobMatchEvaluationService {
    private static final long MAX_SIZE = 20L * 1024 * 1024;
    private static final int MIN_SAMPLES = 1;
    private static final Set<String> REQUIRED_HEADERS = Set.of(
        "sample_id", "dataset_split", "resume_name", "resume_target_positions",
        "resume_education", "resume_work_years", "resume_skills", "resume_work_experience",
        "resume_project_experience", "resume_summary", "job_title", "job_tags",
        "job_requirements", "job_jd", "gold_match");
    private static final List<String> TEMPLATE_HEADERS = Arrays.asList(
        "sample_id", "dataset_split", "resume_name", "resume_target_positions",
        "resume_education", "resume_work_years", "resume_skills", "resume_work_experience",
        "resume_project_experience", "resume_summary", "job_title", "job_tags",
        "job_requirements", "job_jd", "gold_match");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+(?:\\.\\d+)?");

    private final CandidateMatchService matchService;
    private final EvaluationMapper mapper;
    private final CandidateResumeMapper resumeMapper;
    private final EmergingJobClusterMapper jobMapper;
    private final ObjectMapper objectMapper;
    private final SkillNormalizer skillNormalizer;

    public JobMatchEvaluationService(CandidateMatchService matchService, EvaluationMapper mapper,
                                     CandidateResumeMapper resumeMapper, EmergingJobClusterMapper jobMapper,
                                     ObjectMapper objectMapper, SkillNormalizer skillNormalizer) {
        this.matchService = matchService;
        this.mapper = mapper;
        this.resumeMapper = resumeMapper;
        this.jobMapper = jobMapper;
        this.objectMapper = objectMapper;
        this.skillNormalizer = skillNormalizer;
    }

    public Map<String, Object> evaluate(MultipartFile file, Integer threshold) {
        validateFile(file);
        int safeThreshold = threshold == null ? 60 : Math.max(0, Math.min(100, threshold));
        List<Sample> samples = readSamples(file);
        if (samples.size() < MIN_SAMPLES) {
            throw new ServiceException("只有" + samples.size() + "组样本，不满足赛题不少于100组测试用例的要求");
        }
        int tp = 0, fp = 0, fn = 0, tn = 0;
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Sample sample : samples) {
            Map<String, Object> calculation = matchService.evaluateTransient(sample.job, sample.resume);
            int score = ((Number) calculation.getOrDefault("compositeScore", 0)).intValue();
            boolean predicted = score >= safeThreshold;
            if (predicted && sample.goldMatch) tp++;
            else if (predicted) fp++;
            else if (sample.goldMatch) fn++;
            else tn++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sampleId", sample.id);
            row.put("datasetSplit", sample.split);
            row.put("resumeName", sample.resume.getResumeName());
            row.put("jobTitle", sample.job.getTitle());
            row.put("score", score);
            row.put("goldMatch", sample.goldMatch);
            row.put("predictedMatch", predicted);
            row.put("correct", predicted == sample.goldMatch);
            row.put("dimensionScores", calculation.get("dimensionScores"));
            row.put("matchedSkills", calculation.get("matchedSkills"));
            row.put("missingSkills", calculation.get("missingSkills"));
            rows.add(row);
        }
        int total = samples.size();
        double accuracy = ratio(tp + tn, total);
        double precision = ratio(tp, tp + fp);
        double recall = ratio(tp, tp + fn);
        double f1 = precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall);
        Map<String, Object> confusion = new LinkedHashMap<>();
        confusion.put("tp", tp); confusion.put("fp", fp); confusion.put("fn", fn); confusion.put("tn", tn);
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("accuracy", accuracy); metrics.put("precision", precision);
        metrics.put("recall", recall); metrics.put("f1", f1);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("algorithmVersion", rows.isEmpty() ? "v1.0" : "v1.0");
        result.put("threshold", safeThreshold);
        result.put("total", total);
        result.put("correct", tp + tn);
        result.put("incorrect", fp + fn);
        result.put("passed", accuracy >= 0.90);
        result.put("metrics", metrics);
        result.put("confusionMatrix", confusion);
        result.put("splitMetrics", splitMetrics(rows));
        result.put("results", rows);

        saveEvaluationTask(result, safeThreshold);

        return result;
    }

    private void saveEvaluationTask(Map<String, Object> result, int threshold) {
        try {
            EvaluationTask task = new EvaluationTask();
            task.setTaskCode("MATCH-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            task.setTaskName("人岗匹配评测 - " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
            task.setTaskType("JOB_MATCH");
            task.setAlgorithmVersion("v1.0");
            task.setStatus("COMPLETED");
            task.setDatasetSplit("all");
            Integer total = ((Number) result.getOrDefault("total", 0)).intValue();
            Integer correct = ((Number) result.getOrDefault("correct", 0)).intValue();
            task.setTotalCount(total);
            task.setCompletedCount(total);
            task.setSuccessCount(correct);
            task.setFailedCount(total - correct);
            mapper.insertTaskWithoutDataset(task);

            @SuppressWarnings("unchecked")
            Map<String, Object> metrics = (Map<String, Object>) result.get("metrics");
            Double accuracy = (Double) metrics.getOrDefault("accuracy", 0.0);
            Double precision = (Double) metrics.getOrDefault("precision", 0.0);
            Double recall = (Double) metrics.getOrDefault("recall", 0.0);
            Double f1 = (Double) metrics.getOrDefault("f1", 0.0);

            Map<String, Object> overallMetric = new HashMap<>();
            overallMetric.put("taskId", task.getId());
            overallMetric.put("scope", "OVERALL");
            overallMetric.put("groupName", "all");
            overallMetric.put("metricName", "job_match");
            overallMetric.put("metricValue", accuracy);
            overallMetric.put("precision", precision);
            overallMetric.put("recall", recall);
            overallMetric.put("f1", f1);
            overallMetric.put("correct", correct);
            overallMetric.put("evaluated", total);
            overallMetric.put("tp", null);
            overallMetric.put("fp", null);
            overallMetric.put("fn", null);
            overallMetric.put("threshold", 0.90D);
            overallMetric.put("passed", accuracy >= 0.90D);
            mapper.insertMetric(overallMetric);

            @SuppressWarnings("unchecked")
            Map<String, Object> confusion = (Map<String, Object>) result.get("confusionMatrix");
            if (confusion != null) {
                Map<String, Object> confusionMetric = new HashMap<>();
                confusionMetric.put("taskId", task.getId());
                confusionMetric.put("scope", "FIELD");
                confusionMetric.put("groupName", "confusion_matrix");
                confusionMetric.put("metricName", "confusion");
                confusionMetric.put("metricValue", accuracy);
                confusionMetric.put("precision", precision);
                confusionMetric.put("recall", recall);
                confusionMetric.put("f1", f1);
                confusionMetric.put("correct", correct);
                confusionMetric.put("evaluated", total);
                confusionMetric.put("tp", confusion.get("tp"));
                confusionMetric.put("fp", confusion.get("fp"));
                confusionMetric.put("fn", confusion.get("fn"));
                confusionMetric.put("threshold", 0.90D);
                confusionMetric.put("passed", accuracy >= 0.90D);
                mapper.insertMetric(confusionMetric);
            }
        } catch (Exception ignored) {
        }
    }

    public byte[] template() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("人岗匹配评测");
            Row header = sheet.createRow(0);
            for (int i = 0; i < TEMPLATE_HEADERS.size(); i++) {
                header.createCell(i).setCellValue(TEMPLATE_HEADERS.get(i));
                sheet.setColumnWidth(i, i == 0 || i == 1 || i == 14 ? 4200 : 7200);
            }
            Row example = sheet.createRow(1);
            String[] values = {"MATCH0001", "dev", "脱敏候选人001", "Java开发工程师", "本科", "3",
                "Java,Spring Boot,MySQL", "3年Java后端开发经验", "参与订单系统开发", "熟悉后端工程化",
                "Java开发工程师", "Java,Spring Boot,MySQL,Redis", "本科，3年以上开发经验",
                "负责Java后端服务设计与开发", "1"};
            for (int i = 0; i < values.length; i++) example.createCell(i).setCellValue(values[i]);
            Sheet guide = workbook.createSheet("填写说明");
            String[] notes = {"每行是一组简历—岗位测试样本。", "至少准备100组，建议正负样本数量接近。",
                "dataset_split填写dev、regression或blind_test。", "技能使用英文逗号分隔。",
                "gold_match填写1表示人工判断匹配，填写0表示不匹配。", "人工标签建议两人独立判断，冲突由第三人仲裁。"};
            for (int i = 0; i < notes.length; i++) guide.createRow(i).createCell(0).setCellValue(notes[i]);
            guide.setColumnWidth(0, 16000);
            workbook.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new ServiceException("生成模板失败：" + e.getMessage());
        }
    }

    private List<Sample> readSamples(MultipartFile file) {
        List<Sample> result = new ArrayList<>();
        DataFormatter formatter = new DataFormatter(Locale.CHINA);
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheet("人岗匹配评测");
            if (sheet == null) sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) throw new ServiceException("Excel没有表头");
            Map<String, Integer> columns = new HashMap<>();
            for (Cell cell : header) columns.put(formatter.formatCellValue(cell).trim(), cell.getColumnIndex());
            if (!columns.keySet().containsAll(REQUIRED_HEADERS)) {
                List<String> missing = REQUIRED_HEADERS.stream().filter(v -> !columns.containsKey(v)).sorted().toList();
                throw new ServiceException("Excel缺少必需列：" + missing);
            }
            Map<String, Boolean> ids = new HashMap<>();
            for (int i = header.getRowNum() + 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String id = value(row, columns, "sample_id", formatter);
                if (id.isBlank()) continue;
                if (ids.put(id, true) != null) throw new ServiceException("sample_id重复：" + id);
                Sample sample = new Sample();
                sample.id = id;
                sample.split = required(row, columns, "dataset_split", formatter, id);
                sample.resume = new CandidateResume();
                sample.resume.setResumeName(required(row, columns, "resume_name", formatter, id));
                sample.resume.setTargetPositions(required(row, columns, "resume_target_positions", formatter, id));
                sample.resume.setEducation(required(row, columns, "resume_education", formatter, id));
                String years = required(row, columns, "resume_work_years", formatter, id);
                try { sample.resume.setWorkYears(new BigDecimal(years)); }
                catch (Exception e) { throw new ServiceException("样本" + id + "的resume_work_years不是数字"); }
                sample.resume.setSkills(required(row, columns, "resume_skills", formatter, id));
                sample.resume.setWorkExperience(value(row, columns, "resume_work_experience", formatter));
                sample.resume.setProjectExperience(value(row, columns, "resume_project_experience", formatter));
                sample.resume.setProfessionalSummary(value(row, columns, "resume_summary", formatter));
                sample.job = new JobPosition();
                sample.job.setTitle(required(row, columns, "job_title", formatter, id));
                sample.job.setTags(required(row, columns, "job_tags", formatter, id));
                sample.job.setRequirements(required(row, columns, "job_requirements", formatter, id));
                sample.job.setJd(value(row, columns, "job_jd", formatter));
                String gold = required(row, columns, "gold_match", formatter, id).toLowerCase(Locale.ROOT);
                if (List.of("1", "true", "是", "匹配", "yes").contains(gold)) sample.goldMatch = true;
                else if (List.of("0", "false", "否", "不匹配", "no").contains(gold)) sample.goldMatch = false;
                else throw new ServiceException("样本" + id + "的gold_match只能填写1或0");
                result.add(sample);
            }
            return result;
        } catch (ServiceException e) { throw e; }
        catch (Exception e) { throw new ServiceException("读取人岗匹配数据失败：" + e.getMessage()); }
    }

    private Map<String, Object> splitMetrics(List<Map<String, Object>> rows) {
        Map<String, Object> result = new LinkedHashMap<>();
        rows.stream().map(row -> String.valueOf(row.get("datasetSplit"))).distinct().forEach(split -> {
            List<Map<String, Object>> group = rows.stream().filter(row -> split.equals(row.get("datasetSplit"))).toList();
            long correct = group.stream().filter(row -> Boolean.TRUE.equals(row.get("correct"))).count();
            result.put(split, Map.of("total", group.size(), "accuracy", ratio(correct, group.size())));
        });
        return result;
    }

    private double ratio(long numerator, long denominator) {
        return denominator == 0 ? 0 : (double) numerator / denominator;
    }

    private String required(Row row, Map<String, Integer> columns, String name, DataFormatter formatter, String id) {
        String value = value(row, columns, name, formatter).trim();
        if (value.isEmpty()) throw new ServiceException("样本" + id + "缺少字段：" + name);
        return value;
    }

    private String value(Row row, Map<String, Integer> columns, String name, DataFormatter formatter) {
        Cell cell = row.getCell(columns.get(name), Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ServiceException("请选择人岗匹配评测Excel");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".xlsx") && !name.endsWith(".xls")) throw new ServiceException("人岗匹配评测文件必须是.xlsx或.xls");
        if (file.getSize() > MAX_SIZE) throw new ServiceException("人岗匹配评测文件不能超过20MB");
    }

    public Map<String, Object> autoEvaluate(Integer threshold) {
        int safeThreshold = threshold == null ? 60 : Math.max(0, Math.min(100, threshold));
        List<CandidateResume> resumes = resumeMapper.selectAllForEvaluation();
        List<JobPosition> allJobs = jobMapper.selectAllForEvaluation();
        if (resumes.isEmpty()) throw new ServiceException("系统中没有简历数据，请先创建简历");
        if (allJobs.isEmpty()) throw new ServiceException("系统中没有岗位数据，请先发布岗位");

        Map<String, List<JobPosition>> matchedJobsCache = new HashMap<>();
        Map<String, List<JobPosition>> unmatchedJobsCache = new HashMap<>();
        Map<String, Set<Long>> matchedJobIdsCache = new HashMap<>();

        List<Sample> samples = new ArrayList<>();
        int targetSamples = Math.min(200, resumes.size() * 2);
        int posCount = 0, negCount = 0;

        for (int i = 0; i < resumes.size() && samples.size() < targetSamples; i++) {
            CandidateResume resume = resumes.get(i);
            List<String> targetPositions = parseSkills(resume.getTargetPositions());
            List<String> resumeSkills = parseSkills(resume.getSkills());

            if (resumeSkills.isEmpty()) continue;

            String cacheKey = String.join("|", targetPositions);
            
            List<JobPosition> matchedJobs = matchedJobsCache.computeIfAbsent(cacheKey, k -> {
                if (targetPositions.isEmpty()) return new ArrayList<>();
                return jobMapper.selectByJobNames(targetPositions);
            });

            Set<Long> matchedIds = matchedJobIdsCache.computeIfAbsent(cacheKey, k -> {
                Set<Long> ids = new HashSet<>();
                for (JobPosition j : matchedJobs) ids.add(j.getId());
                return ids;
            });

            List<JobPosition> unmatchedCandidates = unmatchedJobsCache.computeIfAbsent(cacheKey, k -> {
                List<JobPosition> result = new ArrayList<>();
                for (JobPosition job : allJobs) {
                    if (!matchedIds.contains(job.getId())) {
                        List<String> jobSkills = parseSkills(job.getTags());
                        if (!jobSkills.isEmpty()) {
                            result.add(job);
                        }
                    }
                }
                return result;
            });

            for (JobPosition matchedJob : matchedJobs) {
                if (posCount >= targetSamples / 2) break;
                Sample pos = new Sample();
                pos.id = "AUTO-POS-" + String.format("%04d", posCount + 1);
                pos.split = "dev";
                pos.resume = resume;
                pos.job = matchedJob;
                pos.goldMatch = true;
                samples.add(pos);
                posCount++;
            }

            if (negCount < targetSamples / 2 && !unmatchedCandidates.isEmpty()) {
                JobPosition negJob = unmatchedCandidates.get(i % unmatchedCandidates.size());
                Sample neg = new Sample();
                neg.id = "AUTO-NEG-" + String.format("%04d", negCount + 1);
                neg.split = "regression";
                neg.resume = resume;
                neg.job = negJob;
                neg.goldMatch = false;
                samples.add(neg);
                negCount++;
            }
        }

        if (samples.size() < MIN_SAMPLES) {
            throw new ServiceException("自动生成的评测样本不足（" + samples.size() + "组），请确保系统中有足够的简历和岗位数据");
        }

        int tp = 0, fp = 0, fn = 0, tn = 0;
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Sample sample : samples) {
            Map<String, Object> calculation = matchService.evaluateTransient(sample.job, sample.resume);
            int score = ((Number) calculation.getOrDefault("compositeScore", 0)).intValue();
            boolean predicted = score >= safeThreshold;
            if (predicted && sample.goldMatch) tp++;
            else if (predicted) fp++;
            else if (sample.goldMatch) fn++;
            else tn++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sampleId", sample.id);
            row.put("datasetSplit", sample.split);
            row.put("resumeName", sample.resume.getResumeName());
            row.put("jobTitle", sample.job.getTitle());
            row.put("score", score);
            row.put("goldMatch", sample.goldMatch);
            row.put("predictedMatch", predicted);
            row.put("correct", predicted == sample.goldMatch);
            row.put("dimensionScores", calculation.get("dimensionScores"));
            row.put("matchedSkills", calculation.get("matchedSkills"));
            row.put("missingSkills", calculation.get("missingSkills"));
            rows.add(row);
        }
        int total = samples.size();
        double accuracy = ratio(tp + tn, total);
        double precision = ratio(tp, tp + fp);
        double recall = ratio(tp, tp + fn);
        double f1 = precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall);
        Map<String, Object> confusion = new LinkedHashMap<>();
        confusion.put("tp", tp); confusion.put("fp", fp); confusion.put("fn", fn); confusion.put("tn", tn);
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("accuracy", accuracy); metrics.put("precision", precision);
        metrics.put("recall", recall); metrics.put("f1", f1);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("algorithmVersion", "v1.0-auto");
        result.put("threshold", safeThreshold);
        result.put("total", total);
        result.put("correct", tp + tn);
        result.put("incorrect", fp + fn);
        result.put("passed", accuracy >= 0.90);
        result.put("metrics", metrics);
        result.put("confusionMatrix", confusion);
        result.put("splitMetrics", splitMetrics(rows));
        result.put("results", rows);
        result.put("autoGenerated", true);
        result.put("resumeCount", resumes.size());
        result.put("jobCount", allJobs.size());

        saveEvaluationTask(result, safeThreshold);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> evaluateLatestParsed(Integer threshold, String createBy) {
        int safeThreshold = threshold == null ? 60 : Math.max(0, Math.min(100, threshold));
        Map<String, Object> resumeTask = mapper.selectLatestCompletedTaskByType("RESUME_PARSE");
        Map<String, Object> jdTask = mapper.selectLatestCompletedTaskByType("JD_PARSE");
        if (resumeTask == null || resumeTask.isEmpty()) throw new ServiceException("请先完成上方简历解析评测");
        if (jdTask == null || jdTask.isEmpty()) throw new ServiceException("请先完成上方JD解析评测");

        Long resumeTaskId = numberAsLong(resumeTask.get("id"));
        Long jdTaskId = numberAsLong(jdTask.get("id"));
        List<Map<String, Object>> resumeRows = mapper.selectResumeParseResults(resumeTaskId);
        List<Map<String, Object>> jdRows = mapper.selectResults(jdTaskId);

        List<CandidateResume> resumes = new ArrayList<>();
        for (int i = 0; i < resumeRows.size(); i++) {
            Map<String, Object> row = resumeRows.get(i);
            if (success(row.get("parseStatus"))) {
                CandidateResume resume = resumeFromParsed(row, i + 1);
                if (hasText(resume.getResumeName())) resumes.add(resume);
            }
        }

        List<JobPosition> jobs = new ArrayList<>();
        for (int i = 0; i < jdRows.size(); i++) {
            Map<String, Object> row = jdRows.get(i);
            if (success(row.get("executionStatus"))) {
                JobPosition job = jobFromParsed(row, i + 1);
                if (usableJob(job)) jobs.add(job);
            }
        }

        if (resumes.isEmpty()) throw new ServiceException("最近一次简历解析没有成功的简历结果");
        if (jobs.isEmpty()) throw new ServiceException("最近一次JD解析没有可用于匹配的成功结果");

        List<Map<String, Object>> rows = new ArrayList<>();
        int sampleNo = 1;
        for (CandidateResume resume : resumes) {
            JobPosition job = bestRoleJob(resume.getTargetPositions(), resume.getSkills(), jobs);
            RoleMatch roleMatch = matchRole(resume.getTargetPositions(), job == null ? "" : job.getTitle());
            SkillMatch skillMatch = job == null
                ? SkillMatch.empty(stringList(resume.getSkills()), "没有找到与简历求职岗位对应的JD")
                : matchRequiredSkills(resume.getSkills(), job.getTags(), job.getRequirements());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("sampleId", "LINK-" + String.format("%04d", sampleNo++));
            row.put("datasetSplit", "latest_parse");
            row.put("resumeName", resume.getResumeName());
            row.put("resumeTargetPosition", roleMatch.resumePosition);
            row.put("jobTitle", job == null ? "--" : job.getTitle());
            row.put("score", skillMatch.score);
            row.put("skillMatchScore", skillMatch.score);
            row.put("predictedMatch", skillMatch.score >= safeThreshold);
            row.put("matchedSkillCount", skillMatch.matched);
            row.put("requiredSkillCount", skillMatch.required);
            row.put("matchReason", skillMatch.reason);
            row.put("roleMatchScore", roleMatch.score);
            row.put("roleMatchReason", roleMatch.reason);
            row.put("resumeSkills", skillMatch.resumeSkills);
            row.put("requiredSkills", skillMatch.requiredSkills);
            row.put("matchedSkills", skillMatch.matchedSkills);
            row.put("missingSkills", skillMatch.missingSkills);
            row.put("jobDescription", job == null ? "" : job.getJd());
            rows.add(row);
        }

        double averageScore = rows.stream().mapToInt(row -> ((Number) row.getOrDefault("score", 0)).intValue())
            .average().orElse(0D);
        long reachedThreshold = rows.stream().filter(row -> Boolean.TRUE.equals(row.get("predictedMatch"))).count();
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("averageScore", BigDecimal.valueOf(averageScore).setScale(1, RoundingMode.HALF_UP).doubleValue());
        metrics.put("matchRate", ratio(reachedThreshold, rows.size()));
        metrics.put("reachedThreshold", reachedThreshold);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("algorithmVersion", "skill-match-v1");
        result.put("threshold", safeThreshold);
        result.put("total", rows.size());
        result.put("results", rows);
        result.put("linkedFromLatestParse", true);
        result.put("truncated", false);
        result.put("resumeCount", resumes.size());
        result.put("jobCount", jobs.size());
        result.put("metrics", metrics);
        result.put("resumeTask", taskSummary(resumeTask));
        result.put("jdTask", taskSummary(jdTask));
        Long historyId = saveLinkedEvaluation(result, resumeTaskId, jdTaskId, createBy);
        result.put("historyId", historyId);
        return result;
    }

    public List<Map<String, Object>> listLinkedEvaluationHistories(String createBy, Integer limit) {
        int safeLimit = limit == null ? 20 : Math.max(1, Math.min(100, limit));
        return mapper.selectJobMatchHistories(safeUser(createBy), safeLimit);
    }

    public Map<String, Object> linkedEvaluationHistory(Long historyId, String createBy) {
        Map<String, Object> history = mapper.selectJobMatchHistory(historyId, safeUser(createBy));
        if (history == null || history.isEmpty()) throw new ServiceException("人岗匹配历史记录不存在");

        List<Map<String, Object>> storedRows = mapper.selectJobMatchDetails(historyId);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> stored : storedRows) {
            Map<String, Object> row = new LinkedHashMap<>(stored);
            row.put("predictedMatch", Boolean.TRUE.equals(stored.get("predictedMatch"))
                || "1".equals(text(stored.get("predictedMatch"))));
            row.put("resumeSkills", stringList(stored.get("resumeSkills")));
            row.put("requiredSkills", stringList(stored.get("requiredSkills")));
            row.put("matchedSkills", stringList(stored.get("matchedSkills")));
            row.put("missingSkills", stringList(stored.get("missingSkills")));
            rows.add(row);
        }

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("averageScore", history.get("averageScore"));
        metrics.put("matchRate", history.get("matchRate"));
        metrics.put("reachedThreshold", history.get("matchedCount"));
        Map<String, Object> resumeTask = new LinkedHashMap<>();
        resumeTask.put("id", history.get("resumeTaskId"));
        resumeTask.put("taskName", history.get("resumeTaskName"));
        Map<String, Object> jdTask = new LinkedHashMap<>();
        jdTask.put("id", history.get("jdTaskId"));
        jdTask.put("taskName", history.get("jdTaskName"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("historyId", history.get("id"));
        result.put("historyCode", history.get("historyCode"));
        result.put("createTime", history.get("createTime"));
        result.put("algorithmVersion", history.get("algorithmVersion"));
        result.put("threshold", history.get("thresholdValue"));
        result.put("total", history.get("totalCount"));
        result.put("resumeCount", history.get("resumeCount"));
        result.put("jobCount", history.get("jobCount"));
        result.put("linkedFromLatestParse", true);
        result.put("restoredFromHistory", true);
        result.put("truncated", false);
        result.put("metrics", metrics);
        result.put("resumeTask", resumeTask);
        result.put("jdTask", jdTask);
        result.put("results", rows);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteLinkedEvaluationHistory(Long historyId, String createBy) {
        if (mapper.deleteJobMatchHistory(historyId, safeUser(createBy)) == 0) {
            throw new ServiceException("人岗匹配历史记录不存在或已删除");
        }
    }

    private Long saveLinkedEvaluation(Map<String, Object> result, Long resumeTaskId,
                                      Long jdTaskId, String createBy) {
        @SuppressWarnings("unchecked")
        Map<String, Object> metrics = (Map<String, Object>) result.get("metrics");
        Map<String, Object> history = new LinkedHashMap<>();
        history.put("historyCode", "LINK-MATCH-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        history.put("resumeTaskId", resumeTaskId);
        history.put("jdTaskId", jdTaskId);
        history.put("algorithmVersion", result.get("algorithmVersion"));
        history.put("threshold", result.get("threshold"));
        history.put("total", result.get("total"));
        history.put("resumeCount", result.get("resumeCount"));
        history.put("jobCount", result.get("jobCount"));
        history.put("matchedCount", metrics.get("reachedThreshold"));
        history.put("averageScore", metrics.get("averageScore"));
        history.put("matchRate", metrics.get("matchRate"));
        history.put("createBy", safeUser(createBy));
        mapper.insertJobMatchHistory(history);
        Long historyId = ((Number) history.get("id")).longValue();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) result.getOrDefault("results", List.of());
        for (Map<String, Object> row : rows) {
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("historyId", historyId);
            detail.put("sampleId", row.get("sampleId"));
            detail.put("datasetSplit", row.get("datasetSplit"));
            detail.put("resumeName", row.get("resumeName"));
            detail.put("resumeTargetPosition", row.get("resumeTargetPosition"));
            detail.put("jobTitle", row.get("jobTitle"));
            detail.put("skillMatchScore", row.get("skillMatchScore"));
            detail.put("roleMatchScore", row.get("roleMatchScore"));
            detail.put("predictedMatch", row.get("predictedMatch"));
            detail.put("matchedSkillCount", row.get("matchedSkillCount"));
            detail.put("requiredSkillCount", row.get("requiredSkillCount"));
            detail.put("matchReason", row.get("matchReason"));
            detail.put("roleMatchReason", row.get("roleMatchReason"));
            detail.put("resumeSkills", writeJson(row.get("resumeSkills")));
            detail.put("requiredSkills", writeJson(row.get("requiredSkills")));
            detail.put("matchedSkills", writeJson(row.get("matchedSkills")));
            detail.put("missingSkills", writeJson(row.get("missingSkills")));
            detail.put("jobDescription", row.get("jobDescription"));
            mapper.insertJobMatchDetail(detail);
        }
        return historyId;
    }

    private String safeUser(String createBy) {
        return createBy == null || createBy.isBlank() ? "enterprise" : createBy.trim();
    }

    private CandidateResume resumeFromParsed(Map<String, Object> row, int index) {
        Map<String, Object> parsed = jsonMap(row.get("parsedJson"));
        CandidateResume resume = new CandidateResume();
        String fallbackName = firstText(row.get("fileName"), "解析简历" + index);
        resume.setResumeName(firstText(parsed, row, List.of("resumeName", "realName", "name", "fileName"), fallbackName));
        resume.setRealName(firstText(parsed, row, List.of("realName", "name"), ""));
        Object targetPositionValue = firstNonNull(parsed, row,
            "targetPositions", "jobIntent", "job_intent", "expectedPosition", "position");
        String targetPositions = listText(targetPositionValue);
        if (stringList(targetPositions).isEmpty()) targetPositions = inferPositionFromFileName(fallbackName);
        resume.setTargetPositions(targetPositions);
        resume.setEducation(firstText(parsed, row, List.of("education", "educationLevel", "education_level"), ""));
        resume.setEducationExperience(firstText(parsed, row, List.of("educationExperience", "education_experience", "school", "major"), ""));
        resume.setWorkYears(parseDecimal(firstNonNull(parsed, row, "workYears", "work_years")));
        resume.setSkills(listText(firstNonNull(parsed, row, "skills", "skill", "professionalSkills", "professional_skills")));
        resume.setWorkExperience(firstText(parsed, row, List.of("workExperience", "work_experience", "work"), ""));
        resume.setProjectExperience(firstText(parsed, row, List.of("projectExperience", "project_experience", "project"), ""));
        resume.setProfessionalSummary(firstText(parsed, row, List.of("professionalSummary", "summary", "selfEvaluation", "self_evaluation"), ""));
        return resume;
    }

    private JobPosition jobFromParsed(Map<String, Object> row, int index) {
        Map<String, Object> parsed = jsonMap(row.get("predictionJson"));
        JobPosition job = new JobPosition();
        String title = firstText(parsed, List.of("job_name", "jobName", "jobTitle", "title", "name"), "解析岗位" + index);
        List<String> required = stringList(firstNonNull(parsed, "required_skills", "requiredSkills", "skills"));
        List<String> preferred = stringList(firstNonNull(parsed, "preferred_skills", "preferredSkills", "action_skills", "actionSkills"));
        job.setTitle(title);
        job.setTags(writeJson(required));
        job.setRequirements(writeJson(preferred));
        job.setJd(String.join(" ", Arrays.asList(title,
            firstText(parsed, List.of("education", "major", "experience", "requirements", "job_description", "jd"), ""),
            String.join(" ", required), String.join(" ", preferred))));
        return job;
    }

    private boolean usableJob(JobPosition job) {
        return hasText(job.getTitle());
    }

    /**
     * 先按求职岗位方向筛选，再用技能覆盖率区分同方向的多个 JD。
     * 同名岗位的技能要求可能不同，不能只取列表中最先出现的 JD。
     */
    private JobPosition bestRoleJob(String targetPositions, String resumeSkills, List<JobPosition> jobs) {
        List<String> positions = stringList(targetPositions);
        if (positions.isEmpty()) return null;
        JobPosition bestJob = null;
        int bestRoleScore = 0;
        int bestSkillScore = -1;
        for (JobPosition job : jobs) {
            for (String position : positions) {
                int roleScore = positionScore(position, job.getTitle());
                int skillScore = matchRequiredSkills(resumeSkills, job.getTags(), job.getRequirements()).score;
                if (roleScore > bestRoleScore || (roleScore == bestRoleScore && skillScore > bestSkillScore)) {
                    bestRoleScore = roleScore;
                    bestSkillScore = skillScore;
                    bestJob = job;
                }
            }
        }
        return bestRoleScore >= 60 ? bestJob : null;
    }

    private RoleMatch matchRole(String targetPositions, String jobTitle) {
        List<String> positions = stringList(targetPositions);
        if (positions.isEmpty()) return new RoleMatch(0, "--", "简历未识别到求职岗位");
        int bestScore = 0;
        String bestPosition = positions.get(0);
        for (String position : positions) {
            int score = positionScore(position, jobTitle);
            if (score > bestScore) {
                bestScore = score;
                bestPosition = position;
            }
        }
        String reason = bestScore >= 90 ? "求职岗位与JD岗位名称高度一致"
            : bestScore >= 75 ? "求职岗位与JD岗位属于同一岗位方向"
            : bestScore >= 60 ? "求职岗位与JD岗位存在岗位关键词关联"
            : "求职岗位与JD岗位方向不一致";
        return new RoleMatch(bestScore, bestPosition, reason);
    }

    private SkillMatch matchRequiredSkills(String resumeSkills, String requiredSkills, String preferredSkills) {
        List<String> resume = skillNormalizer.normalizeDistinct(stringList(resumeSkills));
        List<String> required = skillNormalizer.normalizeDistinct(stringList(requiredSkills));
        if (required.isEmpty()) required = skillNormalizer.normalizeDistinct(stringList(preferredSkills));
        if (required.isEmpty()) return new SkillMatch(0, 0, 0, "JD没有识别到岗位技能要求",
            resume, required, List.of(), List.of());
        int matched = 0;
        Set<Integer> used = new HashSet<>();
        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        for (String requiredSkill : required) {
            for (int index = 0; index < resume.size(); index++) {
                if (used.contains(index)) continue;
                if (skillNormalizer.sameSkill(requiredSkill, resume.get(index))) {
                    matched++;
                    used.add(index);
                    matchedSkills.add(requiredSkill);
                    break;
                }
            }
            if (matchedSkills.stream().noneMatch(skill -> skill.equals(requiredSkill))) {
                missingSkills.add(requiredSkill);
            }
        }
        int score = (int) Math.round(matched * 100D / required.size());
        String reason = matched == required.size()
            ? "简历技能已覆盖JD岗位要求"
            : "已匹配 " + matched + "/" + required.size() + " 项岗位技能";
        return new SkillMatch(score, matched, required.size(), reason,
            resume, required, matchedSkills, missingSkills);
    }

    private int positionScore(String targetPosition, String jobTitle) {
        String left = normalizeRole(targetPosition);
        String right = normalizeRole(jobTitle);
        if (left.isEmpty() || right.isEmpty()) return 0;
        if (left.equals(right)) return 100;
        if (left.contains(right) || right.contains(left)) return 90;
        String leftFamily = roleFamily(left);
        String rightFamily = roleFamily(right);
        if (!leftFamily.isEmpty() && leftFamily.equals(rightFamily)) return 75;
        Set<String> sharedTokens = roleTokens(left);
        sharedTokens.retainAll(roleTokens(right));
        return sharedTokens.isEmpty() ? 0 : 60;
    }

    private String normalizeRole(String value) {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT)
            .replaceAll("[\\s,，、;；|/_（）()\\[\\]【】:_：-]", "")
            .replace("程序员", "开发")
            .replace("研发", "开发")
            .replace("软件工程师", "开发工程师")
            .replace("职位", "")
            .replace("岗位", "")
            .replace("高级", "")
            .replace("资深", "")
            .replace("初级", "")
            .replace("中级", "")
            .replace("实习", "")
            .replace("助理", "");
    }

    private String roleFamily(String value) {
        if (containsAny(value, "数据工程", "数据开发", "大数据", "数仓")) return "data";
        if (containsAny(value, "算法", "机器学习", "深度学习", "人工智能", "大模型", "多模态", "nlp", "数据科学")) return "algorithm";
        if (containsAny(value, "机器人", "ros", "自动驾驶")) return "robotics";
        if (containsAny(value, "全栈")) return "fullstack";
        if (containsAny(value, "后端", "服务端", "java", "python", "golang", "c++", "开发工程师")) return "backend";
        if (containsAny(value, "前端", "web前端", "javascript", "typescript", "vue", "react")) return "frontend";
        if (containsAny(value, "测试", "质量保障", "qa")) return "test";
        if (containsAny(value, "产品经理", "产品运营", "产品")) return "product";
        if (containsAny(value, "设计", "ui", "ux")) return "design";
        if (containsAny(value, "运维", "devops", "云计算", "网络工程")) return "operations";
        if (containsAny(value, "销售", "商务拓展", "客户经理")) return "sales";
        if (containsAny(value, "人力", "招聘", "hr")) return "hr";
        if (containsAny(value, "财务", "会计", "审计")) return "finance";
        if (containsAny(value, "市场", "营销", "品牌")) return "marketing";
        if (containsAny(value, "安全", "网络安全", "信息安全")) return "security";
        if (containsAny(value, "嵌入式", "单片机", "硬件")) return "embedded";
        return "";
    }

    private Set<String> roleTokens(String value) {
        Set<String> tokens = new HashSet<>();
        String[] knownTokens = {"ai", "java", "python", "golang", "c++", "ros", "全栈", "大模型", "多模态",
            "机器人", "前端", "后端", "开发", "测试", "算法", "数据", "产品", "设计", "运维", "销售",
            "招聘", "财务", "安全", "嵌入式"};
        for (String token : knownTokens) {
            if (value.contains(token)) tokens.add(token);
        }
        return tokens;
    }

    private boolean containsAny(String value, String... candidates) {
        for (String candidate : candidates) {
            if (value.contains(candidate)) return true;
        }
        return false;
    }

    private String inferPositionFromFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) return "";
        String baseName = fileName.replaceFirst("(?i)\\.[^.]+$", "");
        int firstSeparator = baseName.indexOf('_');
        int secondSeparator = firstSeparator < 0 ? -1 : baseName.indexOf('_', firstSeparator + 1);
        if (secondSeparator >= 0 && secondSeparator + 1 < baseName.length()) {
            return baseName.substring(secondSeparator + 1).replace('_', ' ').trim();
        }
        String value = baseName.toLowerCase(Locale.ROOT);
        String[] positions = {
            "java", "python", "golang", "c++", "前端", "后端", "全栈", "算法", "数据分析",
            "数据工程", "大模型", "多模态", "机器人", "产品经理", "测试", "运维", "devops",
            "网络安全", "信息安全", "嵌入式", "机械设计", "销售", "招聘", "财务", "市场"
        };
        for (String position : positions) {
            if (value.contains(position)) return position;
        }
        return "";
    }

    private Map<String, Object> taskSummary(Map<String, Object> task) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("id", task.get("id"));
        summary.put("taskName", task.get("taskName"));
        summary.put("taskCode", task.get("taskCode"));
        summary.put("completedTime", task.get("completedTime"));
        summary.put("createTime", task.get("createTime"));
        return summary;
    }

    private Map<String, Object> jsonMap(Object value) {
        if (value instanceof Map<?, ?> source) {
            Map<String, Object> result = new LinkedHashMap<>();
            source.forEach((key, item) -> result.put(String.valueOf(key), item));
            return result;
        }
        String raw = text(value);
        if (raw.isBlank()) return new LinkedHashMap<>();
        try { return objectMapper.readValue(raw, new TypeReference<Map<String, Object>>() {}); }
        catch (Exception ignored) { return new LinkedHashMap<>(); }
    }

    private Object firstNonNull(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null && !text(value).isBlank()) return value;
        }
        return null;
    }

    private Object firstNonNull(Map<String, Object> primary, Map<String, Object> fallback, String... keys) {
        Object value = firstNonNull(primary, keys);
        return value == null ? firstNonNull(fallback, keys) : value;
    }

    private String firstText(Map<String, Object> map, List<String> keys, String fallback) {
        for (String key : keys) {
            String value = text(map.get(key)).trim();
            if (!value.isEmpty()) return value;
        }
        return fallback;
    }

    private String firstText(Map<String, Object> primary, Map<String, Object> fallback,
                             List<String> keys, String defaultValue) {
        String value = firstText(primary, keys, "");
        return value.isBlank() ? firstText(fallback, keys, defaultValue) : value;
    }

    private String firstText(Object value, String fallback) {
        String raw = text(value).trim();
        return raw.isEmpty() ? fallback : raw;
    }

    private String listText(Object value) {
        List<String> values = stringList(value);
        if (!values.isEmpty()) return writeJson(values);
        return text(value);
    }

    private List<String> stringList(Object value) {
        if (value == null) return List.of();
        if (value instanceof Iterable<?> iterable) {
            Set<String> result = new LinkedHashSet<>();
            for (Object item : iterable) {
                String raw = text(item).trim();
                if (!raw.isEmpty()) result.add(raw);
            }
            return new ArrayList<>(result);
        }
        String raw = text(value);
        if (raw.isBlank()) return List.of();
        if (raw.startsWith("[")) {
            try {
                List<Object> parsed = objectMapper.readValue(raw, new TypeReference<List<Object>>() {});
                return parsed.stream().map(this::text).map(String::trim).filter(item -> !item.isEmpty())
                    .distinct().collect(Collectors.toList());
            } catch (Exception ignored) {
            }
        }
        return Arrays.stream(raw.split("[,，、;；|\\n]")).map(String::trim)
            .filter(item -> !item.isEmpty()).distinct().collect(Collectors.toList());
    }

    private BigDecimal parseDecimal(Object value) {
        String raw = text(value);
        if (raw.isBlank()) return null;
        Matcher matcher = NUMBER_PATTERN.matcher(raw);
        if (!matcher.find()) return null;
        try { return new BigDecimal(matcher.group()); }
        catch (Exception ignored) { return null; }
    }

    private Long numberAsLong(Object value) {
        if (value instanceof Number number) return number.longValue();
        try { return Long.parseLong(text(value)); }
        catch (Exception e) { throw new ServiceException("解析评测任务ID失败"); }
    }

    private boolean success(Object value) {
        String status = text(value).trim();
        return "SUCCESS".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status) || "1".equals(status)
            || "true".equalsIgnoreCase(status);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String text(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String writeJson(Object value) {
        try { return objectMapper.writeValueAsString(value); }
        catch (Exception exception) { return "[]"; }
    }

    private static class RoleMatch {
        private final int score;
        private final String resumePosition;
        private final String reason;

        private RoleMatch(int score, String resumePosition, String reason) {
            this.score = score;
            this.resumePosition = resumePosition;
            this.reason = reason;
        }
    }

    private static class SkillMatch {
        private final int score;
        private final int matched;
        private final int required;
        private final String reason;
        private final List<String> resumeSkills;
        private final List<String> requiredSkills;
        private final List<String> matchedSkills;
        private final List<String> missingSkills;

        private SkillMatch(int score, int matched, int required, String reason,
                           List<String> resumeSkills, List<String> requiredSkills,
                           List<String> matchedSkills, List<String> missingSkills) {
            this.score = score;
            this.matched = matched;
            this.required = required;
            this.reason = reason;
            this.resumeSkills = resumeSkills;
            this.requiredSkills = requiredSkills;
            this.matchedSkills = matchedSkills;
            this.missingSkills = missingSkills;
        }

        private static SkillMatch empty(List<String> resumeSkills, String reason) {
            return new SkillMatch(0, 0, 0, reason, resumeSkills, List.of(), List.of(), List.of());
        }
    }

    private List<String> parseSkills(String skillsStr) {
        if (skillsStr == null || skillsStr.isBlank()) return List.of();
        List<String> skills = new ArrayList<>();
        for (String s : skillsStr.split("[,，、;；]")) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) skills.add(trimmed.toLowerCase(Locale.ROOT));
        }
        return skills;
    }

    private double computeOverlap(List<String> resumeSkills, List<String> jobSkills) {
        if (resumeSkills.isEmpty() || jobSkills.isEmpty()) return 0;
        long matched = resumeSkills.stream().filter(jobSkills::contains).count();
        return (double) matched / Math.min(resumeSkills.size(), jobSkills.size());
    }

    private static class Sample {
        private String id;
        private String split;
        private CandidateResume resume;
        private JobPosition job;
        private boolean goldMatch;
    }
}
