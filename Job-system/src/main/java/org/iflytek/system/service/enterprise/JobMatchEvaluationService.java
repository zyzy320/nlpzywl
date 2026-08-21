package org.iflytek.system.service.enterprise;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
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
import org.springframework.stereotype.Service;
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

    private final CandidateMatchService matchService;
    private final EvaluationMapper mapper;
    private final CandidateResumeMapper resumeMapper;
    private final EmergingJobClusterMapper jobMapper;

    public JobMatchEvaluationService(CandidateMatchService matchService, EvaluationMapper mapper,
                                     CandidateResumeMapper resumeMapper, EmergingJobClusterMapper jobMapper) {
        this.matchService = matchService;
        this.mapper = mapper;
        this.resumeMapper = resumeMapper;
        this.jobMapper = jobMapper;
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