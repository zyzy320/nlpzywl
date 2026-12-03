package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.EvaluationTask;
import org.iflytek.system.mapper.EvaluationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 使用人工金标准评测现有简历解析器。金标准只保存结构化答案，原始简历仍由 ZIP 提供。
 */
@Service
public class ResumeParseEvaluationService {
    private static final double THRESHOLD = 0.90D;
    private static final long MAX_GOLD_SIZE = 10L * 1024 * 1024;
    private static final long MAX_RESUME_SIZE = 20L * 1024 * 1024;
    private static final long MAX_UNCOMPRESSED_RESUMES_SIZE = 200L * 1024 * 1024;
    private static final int MAX_RESUMES = 200;
    private static final Set<String> SUPPORTED_RESUME_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final List<FieldDefinition> FIELDS = List.of(
            field("educationLevel", "学历", "education_level", "educationLevel", "education", "学历"),
            field("major", "专业", "major", "specialty", "专业"),
            numericField("workYears", "工作年限", 0.11D, "work_years", "workYears", "工作年限"),
            numericField("workExperienceCount", "几家公司", 0D, "work_experience_count", "workExperienceCount", "company_count", "公司数量", "几家公司"));

    private final ResumeBatchParseService batchParseService;
    private final ObjectMapper objectMapper;
    private final EvaluationMapper mapper;

    public ResumeParseEvaluationService(ResumeBatchParseService batchParseService, ObjectMapper objectMapper, EvaluationMapper mapper) {
        this.batchParseService = batchParseService;
        this.objectMapper = objectMapper;
        this.mapper = mapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> evaluate(MultipartFile zipFile, MultipartFile goldFile, String username) {
        validateGoldFile(goldFile);
        GoldDataset goldDataset = readGold(goldFile);
        Map<String, Object> parsed = batchParseService.parse(zipFile);
        List<Map<String, Object>> parsedRows = rows(parsed.get("results"));
        MatchPlan plan = match(parsedRows, goldDataset);

        Map<String, Counter> fieldCounters = new LinkedHashMap<>();
        for (FieldDefinition definition : FIELDS) fieldCounters.put(definition.key, new Counter());
        Counter skillCounter = new Counter();
        List<Map<String, Object>> results = new ArrayList<>();
        int evaluatedSamples = 0;

        for (Map<String, Object> parsedRow : parsedRows) {
            String fileName = text(parsedRow.get("fileName"));
            JsonNode gold = plan.goldByFile.get(normalizeFileName(fileName));
            Map<String, Object> output = new LinkedHashMap<>(parsedRow);
            if (gold == null) {
                output.put("evaluationStatus", "UNLABELED");
                output.put("passed", false);
                output.put("errors", List.of(error("file_name", "金标准中存在该文件", "未找到人工标注")));
                output.put("errorCount", 1);
                results.add(output);
                continue;
            }
            if (!"SUCCESS".equals(parsedRow.get("status"))) {
                output.put("evaluationStatus", "PARSE_FAILED");
                output.put("passed", false);
                output.put("gold", gold);
                output.put("errors", List.of(error("parse", "解析成功", parsedRow.get("message"))));
                output.put("errorCount", 1);
                results.add(output);
                evaluatedSamples++;
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> prediction = (Map<String, Object>) parsedRow.getOrDefault("fields", Map.of());
            List<Map<String, Object>> errors = new ArrayList<>();
            int evaluatedFields = 0;
            int correctFields = 0;
            for (FieldDefinition definition : FIELDS) {
                JsonNode expected = goldValue(gold, definition.aliases);
                if (empty(expected)) continue;
                evaluatedFields++;
                Counter counter = fieldCounters.get(definition.key);
                counter.evaluated++;
                Object actual = prediction.get(definition.key);
                if (definition.matches(actual, expected)) {
                    counter.correct++;
                    counter.tp++;
                    correctFields++;
                } else {
                    if (!blank(actual)) counter.fp++;
                    counter.fn++;
                    errors.add(error(definition.key, jsonValue(expected), actual));
                }
            }

            Set<String> expectedSkills = skills(goldValue(gold, List.of(
                    "skills", "skill", "professional_skills", "professionalSkills",
                    "professional_skill", "professionalSkill", "技能", "专业技能")));
            Set<String> actualSkills = skills(objectMapper.valueToTree(prediction.get("skills")));
            Set<String> matchedSkills = intersection(actualSkills, expectedSkills);
            Set<String> extraSkills = difference(actualSkills, expectedSkills);
            Set<String> missingSkills = difference(expectedSkills, actualSkills);
            skillCounter.tp += matchedSkills.size();
            skillCounter.fp += extraSkills.size();
            skillCounter.fn += missingSkills.size();
            skillCounter.evaluated += expectedSkills.isEmpty() ? 0 : 1;
            skillCounter.correct += !expectedSkills.isEmpty() && extraSkills.isEmpty() && missingSkills.isEmpty() ? 1 : 0;
            if (!expectedSkills.isEmpty() && (!extraSkills.isEmpty() || !missingSkills.isEmpty())) {
                Map<String, Object> skillError = new LinkedHashMap<>();
                skillError.put("field", "skills");
                skillError.put("label", "专业技能");
                // Keep the original values for UI/audit display; normalized sets are only for scoring.
                skillError.put("expected", jsonValue(goldValue(gold, List.of(
                        "skills", "skill", "professional_skills", "professionalSkills",
                        "professional_skill", "professionalSkill", "技能", "专业技能"))));
                skillError.put("actual", prediction.get("skills"));
                skillError.put("missing", missingSkills);
                skillError.put("extra", extraSkills);
                errors.add(skillError);
            }

            output.put("evaluationStatus", "EVALUATED");
            output.put("gold", gold);
            output.put("errors", errors);
            output.put("errorCount", errors.size());
            output.put("passed", errors.isEmpty());
            int accuracyDimensions = evaluatedFields + (expectedSkills.isEmpty() ? 0 : 1);
            double dimensionAccuracy = accuracyDimensions == 0 ? 0D
                    : (correctFields + (expectedSkills.isEmpty() ? 0D : ratio(matchedSkills.size(), expectedSkills.size())))
                    / accuracyDimensions;
            output.put("fieldAccuracy", dimensionAccuracy);
            output.put("skillPrecision", ratio(matchedSkills.size(), matchedSkills.size() + extraSkills.size()));
            output.put("skillRecall", ratio(matchedSkills.size(), matchedSkills.size() + missingSkills.size()));
            output.put("skillAccuracy", ratio(matchedSkills.size(), expectedSkills.size()));
            results.add(output);
            evaluatedSamples++;
        }

        List<Map<String, Object>> fieldMetrics = new ArrayList<>();
        int scalarCorrect = 0;
        int scalarEvaluated = 0;
        int scalarTp = 0;
        int scalarFp = 0;
        int scalarFn = 0;
        for (FieldDefinition definition : FIELDS) {
            Counter counter = fieldCounters.get(definition.key);
            if (counter.evaluated == 0) continue;
            scalarCorrect += counter.correct;
            scalarEvaluated += counter.evaluated;
            scalarTp += counter.tp;
            scalarFp += counter.fp;
            scalarFn += counter.fn;
            fieldMetrics.add(metric(definition.key, definition.label, "accuracy", ratio(counter.correct, counter.evaluated),
                    precision(counter), recall(counter), f1(counter), counter));
        }
        if (skillCounter.evaluated > 0 || !parsedRows.isEmpty()) {
            fieldMetrics.add(metric("skills", "专业技能", "set", f1(skillCounter), precision(skillCounter),
                    recall(skillCounter), f1(skillCounter), skillCounter));
        }

        double scalarAccuracy = ratio(scalarCorrect, scalarEvaluated);
        double skillPrecision = precision(skillCounter);
        double skillRecall = recall(skillCounter);
        double skillF1 = f1(skillCounter);
        double skillAccuracy = recall(skillCounter);
        // The acceptance score gives professional skills 25% weight and the four
        // scalar fields the remaining 75%.
        double overallScore = skillCounter.evaluated == 0 ? scalarAccuracy
                : scalarAccuracy * 0.75D + skillAccuracy * 0.25D;
        Counter micro = new Counter();
        micro.tp = scalarTp + skillCounter.tp;
        micro.fp = scalarFp + skillCounter.fp;
        micro.fn = scalarFn + skillCounter.fn;

        Map<String, Object> overall = new LinkedHashMap<>();
        overall.put("metricValue", overallScore);
        overall.put("scalarAccuracy", scalarAccuracy);
        overall.put("precision", precision(micro));
        overall.put("recall", recall(micro));
        overall.put("f1", f1(micro));
        overall.put("skillPrecision", skillPrecision);
        overall.put("skillRecall", skillRecall);
        overall.put("skillF1", skillF1);
        overall.put("skillAccuracy", skillAccuracy);
        overall.put("scalarWeight", 0.75D);
        overall.put("skillWeight", 0.25D);
        overall.put("threshold", THRESHOLD);
        overall.put("passed", overallScore >= THRESHOLD);

        Map<String, Object> validation = new LinkedHashMap<>();
        validation.put("valid", plan.unmatchedGold.isEmpty() && plan.unlabeledFiles.isEmpty());
        validation.put("goldSampleCount", goldDataset.samples.size());
        validation.put("matchedSampleCount", plan.goldByFile.size());
        validation.put("recommendedSampleCountReached", goldDataset.samples.size() >= 60);
        validation.put("unmatchedGold", plan.unmatchedGold);
        validation.put("unlabeledFiles", plan.unlabeledFiles);
        validation.put("checks", List.of("ZIP格式及安全路径检查", "file_name与简历文件对应", "仅统计金标准非空字段", "技能按集合计算P/R/F1"));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("algorithmVersion", "candidate-resume-rule-parser-v1.1");
        response.put("total", parsed.get("total"));
        response.put("success", parsed.get("success"));
        response.put("failed", parsed.get("failed"));
        response.put("ignored", parsed.get("ignored"));
        response.put("evaluated", evaluatedSamples);
        response.put("validation", validation);
        response.put("overall", overall);
        response.put("fieldMetrics", fieldMetrics);
        response.put("results", results);

        Long taskId = saveEvaluationTask(parsed, overall, fieldMetrics, results, evaluatedSamples, username);
        response.put("taskId", taskId);

        return response;
    }

    public Map<String, Object> evaluate(MultipartFile zipFile, MultipartFile goldFile) {
        return evaluate(zipFile, goldFile, "enterprise");
    }

    public Map<String, Object> latestEvaluation() {
        Map<String, Object> task = mapper.selectLatestCompletedTaskByType("RESUME_PARSE");
        if (task == null) return null;
        return storedEvaluation(task);
    }

    public Map<String, Object> evaluationByTaskId(Long taskId) {
        if (taskId == null) throw new ServiceException("缺少简历解析评测任务ID");
        Map<String, Object> task = mapper.selectCompletedResumeParseTask(taskId);
        if (task == null) throw new ServiceException("未找到已完成的简历解析评测任务：" + taskId);
        return storedEvaluation(task);
    }

    private Map<String, Object> storedEvaluation(Map<String, Object> task) {
        Long taskId = ((Number) task.get("id")).longValue();
        List<Map<String, Object>> storedMetrics = mapper.selectMetrics(taskId);
        List<Map<String, Object>> fieldMetrics = new ArrayList<>();
        Map<String, Object> overallMetric = null;
        Map<String, Object> skillMetric = null;
        int scalarCorrect = 0;
        int scalarEvaluated = 0;
        for (Map<String, Object> stored : storedMetrics) {
            if ("OVERALL".equals(text(stored.get("metricScope")))) {
                overallMetric = stored;
                continue;
            }
            if (!"FIELD".equals(text(stored.get("metricScope")))) continue;
            Map<String, Object> metric = new LinkedHashMap<>();
            metric.put("field", stored.get("metricName"));
            metric.put("label", stored.get("groupName"));
            boolean skillMetricRow = "skills".equals(text(stored.get("metricName")));
            Counter restoredCounter = counter(stored);
            double restoredPrecision = skillMetricRow ? precision(restoredCounter) : decimal(stored.get("precisionValue"));
            double restoredRecall = skillMetricRow ? recall(restoredCounter) : decimal(stored.get("recallValue"));
            double restoredF1 = skillMetricRow ? f1(restoredCounter) : decimal(stored.get("f1Value"));
            metric.put("type", skillMetricRow ? "set" : "accuracy");
            metric.put("metricValue", skillMetricRow ? restoredF1 : stored.get("metricValue"));
            metric.put("precision", restoredPrecision);
            metric.put("recall", restoredRecall);
            metric.put("f1", restoredF1);
            metric.put("correct", stored.get("correctCount"));
            metric.put("evaluated", stored.get("evaluatedCount"));
            metric.put("tp", stored.get("tpCount"));
            metric.put("fp", stored.get("fpCount"));
            metric.put("fn", stored.get("fnCount"));
            metric.put("threshold", stored.get("thresholdValue"));
            metric.put("passed", truth(stored.get("passed")));
            fieldMetrics.add(metric);
            if (skillMetricRow) {
                skillMetric = stored;
            } else {
                scalarCorrect += integer(stored.get("correctCount"));
                scalarEvaluated += integer(stored.get("evaluatedCount"));
            }
        }

        List<Map<String, Object>> results = new ArrayList<>();
        for (Map<String, Object> stored : mapper.selectResumeParseResults(taskId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("fileName", stored.get("fileName"));
            row.put("status", stored.get("parseStatus"));
            row.put("durationMs", stored.get("durationMs"));
            row.put("fields", jsonMap(stored.get("parsedJson")));
            row.put("gold", jsonMap(stored.get("goldJson")));
            row.put("errors", jsonList(stored.get("comparisonJson")));
            row.put("passed", truth(stored.get("passed")));
            row.put("fieldAccuracy", stored.get("fieldAccuracy"));
            row.put("errorCount", stored.get("errorCount"));
            row.put("message", stored.get("errorMessage"));
            row.put("evaluationStatus", "SUCCESS".equals(stored.get("parseStatus")) ? "EVALUATED" : "PARSE_FAILED");
            results.add(row);
        }

        Map<String, Object> overall = new LinkedHashMap<>();
        overall.put("metricValue", overallMetric == null ? 0D : overallMetric.get("metricValue"));
        overall.put("scalarAccuracy", ratio(scalarCorrect, scalarEvaluated));
        overall.put("precision", overallMetric == null ? 0D : overallMetric.get("precisionValue"));
        overall.put("recall", overallMetric == null ? 0D : overallMetric.get("recallValue"));
        overall.put("f1", overallMetric == null ? 0D : overallMetric.get("f1Value"));
        Counter restoredSkillCounter = counter(skillMetric);
        overall.put("skillPrecision", skillMetric == null ? 0D : precision(restoredSkillCounter));
        overall.put("skillRecall", skillMetric == null ? 0D : recall(restoredSkillCounter));
        overall.put("skillF1", skillMetric == null ? 0D : f1(restoredSkillCounter));
        overall.put("threshold", THRESHOLD);
        overall.put("passed", overallMetric != null && truth(overallMetric.get("passed")));

        int total = integer(task.get("totalCount"));
        Map<String, Object> validation = new LinkedHashMap<>();
        validation.put("valid", true);
        validation.put("goldSampleCount", total);
        validation.put("matchedSampleCount", total);
        validation.put("recommendedSampleCountReached", total >= 60);
        validation.put("restored", true);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("taskId", taskId);
        response.put("algorithmVersion", task.get("algorithmVersion"));
        response.put("total", total);
        response.put("success", task.get("successCount"));
        response.put("failed", task.get("failedCount"));
        response.put("ignored", 0);
        response.put("evaluated", results.size());
        response.put("validation", validation);
        response.put("overall", overall);
        response.put("fieldMetrics", fieldMetrics);
        response.put("results", results);
        response.put("restored", true);
        response.put("createTime", task.get("createTime"));
        return response;
    }

    public byte[] buildResultExcel(Long taskId) {
        Map<String, Object> evaluation = evaluationByTaskId(taskId);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("JD_extracted");
            createResultExcelHeader(workbook, sheet);
            writeResultExcelRows(sheet, evaluation.get("results"));
            setResultExcelColumnWidths(sheet);
            workbook.write(output);
            return output.toByteArray();
        } catch (Exception e) {
            throw new ServiceException("生成简历解析测评结果失败：" + shortMessage(e));
        }
    }

    private void createResultExcelHeader(Workbook workbook, Sheet sheet) {
        CellStyle subHeaderStyle = workbook.createCellStyle();
        subHeaderStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        subHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setBold(true);
        subHeaderStyle.setFont(font);

        Row top = sheet.createRow(0);
        Row sub = sheet.createRow(1);
        top.createCell(0).setCellValue("简历名称");
        sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, 0));
        List<String> headers = List.of("学历", "专业", "工作年限", "几家公司", "动词+技能");
        for (int i = 0; i < headers.size(); i++) {
            int column = 1 + i * 2;
            top.createCell(column).setCellValue(headers.get(i));
            sheet.addMergedRegion(new CellRangeAddress(0, 0, column, column + 1));
            Cell parsed = sub.createCell(column);
            parsed.setCellValue("解析后");
            parsed.setCellStyle(subHeaderStyle);
            Cell annotated = sub.createCell(column + 1);
            annotated.setCellValue("人工标注");
            annotated.setCellStyle(subHeaderStyle);
        }
        sheet.createFreezePane(1, 2);
    }

    @SuppressWarnings("unchecked")
    private void writeResultExcelRows(Sheet sheet, Object rowsValue) {
        if (!(rowsValue instanceof List<?> rows)) return;
        int rowIndex = 2;
        for (Object item : rows) {
            if (!(item instanceof Map<?, ?> rawRow)) continue;
            Map<String, Object> row = (Map<String, Object>) rawRow;
            Map<String, Object> fields = row.get("fields") instanceof Map<?, ?> value
                    ? (Map<String, Object>) value : Map.of();
            JsonNode gold = objectMapper.valueToTree(row.get("gold"));
            Row target = sheet.createRow(rowIndex++);
            writeExcelCell(target, 0, text(row.get("fileName")));
            writeExcelCell(target, 1, excelValue(fields.get("educationLevel")));
            writeExcelCell(target, 2, excelValue(jsonValue(goldValue(gold, FIELDS.get(0).aliases))));
            writeExcelCell(target, 3, excelValue(fields.get("major")));
            writeExcelCell(target, 4, excelValue(jsonValue(goldValue(gold, FIELDS.get(1).aliases))));
            writeExcelCell(target, 5, formatWorkYears(fields.get("workYears")));
            writeExcelCell(target, 6, formatWorkYears(jsonValue(goldValue(gold, FIELDS.get(2).aliases))));
            writeExcelCell(target, 7, formatCompanyCount(fields.get("workExperienceCount")));
            writeExcelCell(target, 8, formatCompanyCount(jsonValue(goldValue(gold, FIELDS.get(3).aliases))));
            writeExcelCell(target, 9, excelValue(fields.get("skills")));
            writeExcelCell(target, 10, excelValue(jsonValue(goldValue(gold, List.of(
                    "skills", "skill", "professional_skills", "professionalSkills",
                    "professional_skill", "professionalSkill", "技能", "专业技能")))));
        }
    }

    private String excelValue(Object value) {
        if (value == null) return "";
        if (value instanceof Iterable<?> iterable) {
            List<String> values = new ArrayList<>();
            for (Object item : iterable) if (!text(item).isBlank()) values.add(text(item));
            return String.join("；", values);
        }
        if (value instanceof JsonNode node) {
            if (node.isMissingNode() || node.isNull()) return "";
            if (node.isArray()) {
                List<String> values = new ArrayList<>();
                node.forEach(item -> { if (!item.asText("").isBlank()) values.add(item.asText()); });
                return String.join("；", values);
            }
            return node.isValueNode() ? node.asText() : node.toString();
        }
        return text(value);
    }

    private void writeExcelCell(Row row, int column, String value) {
        row.createCell(column).setCellValue(value == null ? "" : value);
    }

    private void setResultExcelColumnWidths(Sheet sheet) {
        int[] widths = {7200, 4200, 4200, 7200, 7200, 4200, 4200, 4200, 4200, 15000, 15000};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i]);
    }

    private Map<String, Object> manifest(MultipartFile rawFile, MultipartFile goldFile, Map<String, Object> evaluation) {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("packageName", "简历解析验收包");
        value.put("generatedAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        value.put("rawResumeZip", rawFile.getOriginalFilename());
        value.put("goldFile", goldFile.getOriginalFilename());
        value.put("taskId", evaluation.get("taskId"));
        value.put("algorithmVersion", evaluation.get("algorithmVersion"));
        value.put("total", evaluation.get("total"));
        value.put("evaluated", evaluation.get("evaluated"));
        value.put("success", evaluation.get("success"));
        value.put("failed", evaluation.get("failed"));
        value.put("overall", evaluation.get("overall"));
        value.put("contents", List.of(
                "original/ 原始简历文件",
                "parsed/parsed.json 逐份简历解析汇总文件",
                "annotation/gold.json 人工标注原始JSON",
                "annotation/by_file/ 单份简历人工标注"));
        return value;
    }

    @SuppressWarnings("unchecked")
    private void writePerResumeJson(ZipOutputStream zip, Set<String> written, Map<String, Object> evaluation) throws Exception {
        Object rows = evaluation.get("results");
        if (!(rows instanceof List<?>)) return;
        List<Map<String, Object>> summary = new ArrayList<>();
        for (Object item : (List<?>) rows) {
            if (!(item instanceof Map<?, ?>)) continue;
            Map<String, Object> row = (Map<String, Object>) item;
            Map<String, Object> parsed = row.get("fields") instanceof Map<?, ?>
                    ? new LinkedHashMap<>((Map<String, Object>) row.get("fields")) : new LinkedHashMap<>();
            Map<String, Object> value = new LinkedHashMap<>();
            String fileName = text(row.get("fileName"));
            value.put("简历名称", fileName);
            value.put("学历", parsed.get("educationLevel"));
            value.put("专业", parsed.get("major"));
            value.put("工作年限", formatWorkYears(parsed.get("workYears")));
            value.put("几家公司", formatCompanyCount(parsed.get("workExperienceCount")));
            value.put("技能", parsed.get("skills"));
            value.put("file_name", fileName);
            summary.add(value);
        }
        writeJson(zip, written, "parsed/parsed.json", summary);
    }

    private String formatWorkYears(Object value) {
        String text = text(value);
        if (text.isBlank()) return "";
        return text.endsWith("年") || text.endsWith("个月") ? text : text + "年";
    }

    private String formatCompanyCount(Object value) {
        String text = text(value);
        if (text.isBlank()) return "";
        return text.endsWith("家") ? text : text + "家";
    }

    private void copyOriginalResumes(MultipartFile rawFile, ZipOutputStream output, Set<String> written) {
        List<OriginalResume> resumes;
        try {
            resumes = readOriginalResumes(rawFile, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            if (!isMalformedZipName(e)) throw e;
            resumes = readOriginalResumes(rawFile, Charset.forName("GB18030"));
        }
        if (resumes.isEmpty()) throw new ServiceException("原始简历ZIP内没有PDF、DOC或DOCX简历");
        try {
            for (OriginalResume resume : resumes) {
                writeEntry(output, written, "original/" + resume.fileName(), resume.content());
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("写入原始简历失败：" + shortMessage(e));
        }
    }

    private List<OriginalResume> readOriginalResumes(MultipartFile rawFile, Charset charset) {
        List<OriginalResume> resumes = new ArrayList<>();
        long totalBytes = 0;
        try (ZipInputStream input = new ZipInputStream(rawFile.getInputStream(), charset)) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String safeName = safeFileName(entry.getName());
                String extension = extension(safeName);
                if (!SUPPORTED_RESUME_EXTENSIONS.contains(extension)) continue;
                if (resumes.size() >= MAX_RESUMES) throw new ServiceException("ZIP内简历不能超过" + MAX_RESUMES + "份");
                byte[] content = readEntry(input, MAX_RESUME_SIZE);
                totalBytes += content.length;
                if (totalBytes > MAX_UNCOMPRESSED_RESUMES_SIZE) {
                    throw new ServiceException("ZIP解压后的简历总大小不能超过200MB");
                }
                resumes.add(new OriginalResume(safeName, content));
            }
            return resumes;
        } catch (ServiceException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取原始简历ZIP失败：" + shortMessage(e));
        }
    }

    private boolean isMalformedZipName(IllegalArgumentException e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase(Locale.ROOT).contains("malformed input");
    }

    private void writeJson(ZipOutputStream zip, Set<String> written, String name, Object value) throws Exception {
        writeEntry(zip, written, name, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(value == null ? Map.of() : value));
    }

    private void writeEntry(ZipOutputStream zip, Set<String> written, String name, byte[] bytes) throws Exception {
        zip.putNextEntry(new ZipEntry(uniqueEntryName(written, name)));
        zip.write(bytes);
        zip.closeEntry();
    }

    private String uniqueEntryName(Set<String> written, String name) {
        if (written.add(name)) return name;
        int dot = name.lastIndexOf('.');
        String prefix = dot > 0 ? name.substring(0, dot) : name;
        String suffix = dot > 0 ? name.substring(dot) : "";
        int index = 2;
        String candidate;
        do {
            candidate = prefix + "-" + index + suffix;
            index++;
        } while (!written.add(candidate));
        return candidate;
    }

    private byte[] readEntry(InputStream input, long limit) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192]; int read; long total = 0;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > limit) throw new ServiceException("单份简历解压后不能超过20MB");
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private String safeFileName(String name) {
        String normalized = name == null ? "" : name.replace('\\', '/');
        if (normalized.isBlank() || normalized.startsWith("/") || normalized.contains("../") || normalized.contains(":/")) {
            throw new ServiceException("ZIP包含不安全路径");
        }
        String fileName = normalized.substring(normalized.lastIndexOf('/') + 1).trim();
        if (fileName.isBlank()) throw new ServiceException("ZIP包含无效文件名");
        return fileName;
    }

    private String extension(String name) {
        int index = name.lastIndexOf('.');
        return index < 0 ? "" : name.substring(index + 1).toLowerCase(Locale.ROOT);
    }

    private record OriginalResume(String fileName, byte[] content) {}

    private Long saveEvaluationTask(Map<String, Object> parsed, Map<String, Object> overall,
            List<Map<String, Object>> fieldMetrics, List<Map<String, Object>> results, int evaluatedSamples,
            String username) {
        EvaluationTask task = new EvaluationTask();
            task.setTaskCode("RESUME-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            task.setTaskName("简历解析评测 - " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
            task.setTaskType("RESUME_PARSE");
            task.setAlgorithmVersion("candidate-resume-rule-parser-v1.1");
            task.setStatus("COMPLETED");
            task.setDatasetSplit("all");
            Integer total = ((Number) parsed.getOrDefault("total", 0)).intValue();
            Integer success = ((Number) parsed.getOrDefault("success", 0)).intValue();
            Integer failed = ((Number) parsed.getOrDefault("failed", 0)).intValue();
            task.setTotalCount(total);
            task.setCompletedCount(total);
            task.setSuccessCount(success);
            task.setFailedCount(failed);
            task.setCreateBy(username == null ? "" : username);
            mapper.insertTaskWithoutDataset(task);

            for (Map<String, Object> row : results) {
                mapper.insertResumeParseResult(toResumeParseResult(task.getId(), row));
            }

            for (Map<String, Object> fm : fieldMetrics) {
                Map<String, Object> metric = new HashMap<>();
                metric.put("taskId", task.getId());
                metric.put("scope", "FIELD");
                metric.put("groupName", String.valueOf(fm.get("label")));
                metric.put("metricName", String.valueOf(fm.get("field")));
                metric.put("metricValue", fm.get("metricValue"));
                metric.put("precision", fm.get("precision"));
                metric.put("recall", fm.get("recall"));
                metric.put("f1", fm.get("f1"));
                metric.put("correct", fm.get("correct"));
                metric.put("evaluated", fm.get("evaluated"));
                metric.put("tp", fm.get("tp"));
                metric.put("fp", fm.get("fp"));
                metric.put("fn", fm.get("fn"));
                metric.put("threshold", THRESHOLD);
                metric.put("passed", fm.get("passed"));
                mapper.insertMetric(metric);
            }

            Map<String, Object> overallMetric = new HashMap<>();
            overallMetric.put("taskId", task.getId());
            overallMetric.put("scope", "OVERALL");
            overallMetric.put("groupName", "all");
            overallMetric.put("metricName", "resume_parse");
            overallMetric.put("metricValue", overall.get("metricValue"));
            overallMetric.put("precision", overall.get("precision"));
            overallMetric.put("recall", overall.get("recall"));
            overallMetric.put("f1", overall.get("f1"));
            overallMetric.put("correct", null);
            overallMetric.put("evaluated", evaluatedSamples);
            overallMetric.put("tp", null);
            overallMetric.put("fp", null);
            overallMetric.put("fn", null);
            overallMetric.put("threshold", THRESHOLD);
            overallMetric.put("passed", overall.get("passed"));
            mapper.insertMetric(overallMetric);
        return task.getId();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toResumeParseResult(Long taskId, Map<String, Object> row) {
        Map<String, Object> fields = row.get("fields") instanceof Map<?, ?>
                ? (Map<String, Object>) row.get("fields") : Map.of();
        Map<String, Object> value = new HashMap<>();
        value.put("taskId", taskId);
        value.put("fileName", row.get("fileName"));
        value.put("parseStatus", row.get("status"));
        value.put("durationMs", row.get("durationMs"));
        value.put("realName", fields.get("name"));
        value.put("phone", fields.get("phone"));
        value.put("email", fields.get("email"));
        value.put("city", fields.get("city"));
        value.put("jobIntent", fields.get("jobIntent"));
        value.put("educationLevel", fields.get("educationLevel"));
        value.put("school", fields.get("school"));
        value.put("major", fields.get("major"));
        value.put("educationExperience", fields.get("education"));
        value.put("workYears", fields.get("workYears"));
        value.put("workExperienceCount", fields.get("workExperienceCount"));
        value.put("workExperience", fields.get("work"));
        value.put("projectCount", fields.get("projectCount"));
        value.put("projectExperience", fields.get("project"));
        value.put("stabilityScore", fields.get("stabilityScore"));
        value.put("stabilityLevel", fields.get("stabilityLevel"));
        value.put("stabilityEvidence", fields.get("stabilityEvidence"));
        value.put("skills", text(fields.get("skills")));
        value.put("parsedJson", json(fields));
        value.put("goldJson", json(row.get("gold")));
        value.put("comparisonJson", json(row.get("errors")));
        value.put("passed", Boolean.TRUE.equals(row.get("passed")));
        value.put("fieldAccuracy", row.get("fieldAccuracy"));
        value.put("errorCount", row.getOrDefault("errorCount", 0));
        value.put("errorMessage", "FAILED".equals(row.get("status")) ? row.get("message") : null);
        return value;
    }

    private String json(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new ServiceException("序列化简历评测结果失败：" + shortMessage(e));
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> jsonMap(Object value) {
        if (value == null || text(value).isBlank()) return new LinkedHashMap<>();
        try {
            Object parsed = objectMapper.readValue(text(value), Object.class);
            return parsed instanceof Map<?, ?> ? (Map<String, Object>) parsed : new LinkedHashMap<>();
        } catch (Exception e) {
            throw new ServiceException("读取历史简历解析结果失败：" + shortMessage(e));
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> jsonList(Object value) {
        if (value == null || text(value).isBlank()) return new ArrayList<>();
        try {
            Object parsed = objectMapper.readValue(text(value), Object.class);
            return parsed instanceof List<?> ? (List<Map<String, Object>>) parsed : new ArrayList<>();
        } catch (Exception e) {
            throw new ServiceException("读取历史简历差异结果失败：" + shortMessage(e));
        }
    }

    private int integer(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private double decimal(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0D;
    }

    private Counter counter(Map<String, Object> value) {
        Counter counter = new Counter();
        if (value == null) return counter;
        counter.correct = integer(value.get("correctCount"));
        counter.evaluated = integer(value.get("evaluatedCount"));
        counter.tp = integer(value.get("tpCount"));
        counter.fp = integer(value.get("fpCount"));
        counter.fn = integer(value.get("fnCount"));
        return counter;
    }

    private boolean truth(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return ((Number) value).intValue() != 0;
        return "true".equalsIgnoreCase(text(value)) || "1".equals(text(value));
    }

    private GoldDataset readGold(MultipartFile file) {
        try {
            JsonNode root = objectMapper.readTree(file.getInputStream());
            JsonNode samples = root.isArray() ? root : root.path("samples");
            if (!samples.isArray()) throw new ServiceException("金标准JSON必须是数组，或包含samples数组");
            Map<String, JsonNode> byFile = new LinkedHashMap<>();
            Map<String, JsonNode> byBaseName = new LinkedHashMap<>();
            for (JsonNode item : samples) {
                String fileName = firstText(item, "file_name", "fileName", "resume_file", "resumeFile");
                if (fileName.isBlank()) fileName = firstText(item, "sample_id", "sampleId");
                if (fileName.isBlank()) throw new ServiceException("金标准存在缺少file_name的样本");
                JsonNode gold = item.path("gold").isObject() ? item.path("gold") : item;
                if (!gold.isObject()) throw new ServiceException("样本" + fileName + "缺少gold对象");
                String normalized = normalizeFileName(fileName);
                if (byFile.put(normalized, gold) != null) throw new ServiceException("金标准file_name重复：" + fileName);
                String baseName = stripExtension(normalized);
                if (byBaseName.containsKey(baseName)) byBaseName.put(baseName, null);
                else byBaseName.put(baseName, gold);
            }
            if (byFile.isEmpty()) throw new ServiceException("金标准没有样本");
            return new GoldDataset(byFile, byBaseName);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取简历金标准失败：" + shortMessage(e));
        }
    }

    private MatchPlan match(List<Map<String, Object>> parsedRows, GoldDataset dataset) {
        Map<String, JsonNode> goldByFile = new LinkedHashMap<>();
        Set<String> matchedGoldKeys = new HashSet<>();
        List<String> unlabeledFiles = new ArrayList<>();
        for (Map<String, Object> row : parsedRows) {
            String fileName = text(row.get("fileName"));
            String normalized = normalizeFileName(fileName);
            JsonNode gold = dataset.samples.get(normalized);
            String matchedKey = normalized;
            if (gold == null) {
                gold = dataset.byBaseName.get(stripExtension(normalized));
                if (gold != null) {
                    for (Map.Entry<String, JsonNode> item : dataset.samples.entrySet()) {
                        if (item.getValue() == gold) { matchedKey = item.getKey(); break; }
                    }
                }
            }
            if (gold == null) unlabeledFiles.add(fileName);
            else {
                goldByFile.put(normalized, gold);
                matchedGoldKeys.add(matchedKey);
            }
        }
        List<String> unmatchedGold = new ArrayList<>();
        for (String key : dataset.samples.keySet()) if (!matchedGoldKeys.contains(key)) unmatchedGold.add(key);
        if (!unlabeledFiles.isEmpty() || !unmatchedGold.isEmpty()) {
            throw new ServiceException("ZIP与金标准文件未完全对应；未标注文件" + unlabeledFiles + "，缺少原始简历" + unmatchedGold);
        }
        return new MatchPlan(goldByFile, unmatchedGold, unlabeledFiles);
    }

    private Map<String, Object> metric(String field, String label, String type, double value,
            double precision, double recall, double f1, Counter counter) {
        Map<String, Object> metric = new LinkedHashMap<>();
        metric.put("field", field);
        metric.put("label", label);
        metric.put("type", type);
        metric.put("metricValue", value);
        metric.put("precision", precision);
        metric.put("recall", recall);
        metric.put("f1", f1);
        metric.put("correct", counter.correct);
        metric.put("evaluated", counter.evaluated);
        metric.put("tp", counter.tp);
        metric.put("fp", counter.fp);
        metric.put("fn", counter.fn);
        metric.put("threshold", THRESHOLD);
        metric.put("passed", value >= THRESHOLD);
        return metric;
    }

    private JsonNode goldValue(JsonNode gold, List<String> aliases) {
        for (String alias : aliases) {
            JsonNode value = gold.path(alias);
            if (!empty(value)) return value;
        }
        return objectMapper.nullNode();
    }

    private Set<String> skills(JsonNode value) {
        Set<String> result = new LinkedHashSet<>();
        if (empty(value)) return result;
        if (value.isArray()) {
            for (JsonNode item : value) {
                if (item.isObject()) {
                    addSkills(result, firstText(item, "name", "skill", "value", "技能"));
                } else {
                    addSkills(result, item.asText(""));
                }
            }
        } else if (value.isObject()) {
            addSkills(result, firstText(value, "name", "skill", "value", "技能"));
        } else addSkills(result, value.asText(""));
        return result;
    }

    private void addSkills(Set<String> target, String value) {
        for (String part : value.split("[,，、;；|/\\n]+")) {
            String skill = part.replaceFirst("^(?:精通|熟练掌握|熟练使用|熟练运用|熟练操作|深入理解|熟悉|掌握|了解|具备|使用|负责|参与|技能)\\s*[:：]?\\s*", "").trim();
            String normalized = normalize(skill);
            if (!normalized.isBlank()) target.add(normalized);
        }
    }

    private Set<String> intersection(Set<String> left, Set<String> right) {
        Set<String> result = new LinkedHashSet<>(left); result.retainAll(right); return result;
    }

    private Set<String> difference(Set<String> left, Set<String> right) {
        Set<String> result = new LinkedHashSet<>(left); result.removeAll(right); return result;
    }

    private static FieldDefinition field(String key, String label, String... aliases) {
        return new FieldDefinition(key, label, List.of(aliases), false, 0D);
    }

    private static FieldDefinition numericField(String key, String label, double tolerance, String... aliases) {
        return new FieldDefinition(key, label, List.of(aliases), true, tolerance);
    }

    private void validateGoldFile(MultipartFile file) {
            if (file == null || file.isEmpty()) throw new ServiceException("请选择人工标注金标准JSON");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".json")) throw new ServiceException("人工金标准必须是.json文件");
        if (file.getSize() > MAX_GOLD_SIZE) throw new ServiceException("金标准JSON不能超过10MB");
    }

    private void validateRawZip(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ServiceException("请选择简历ZIP压缩包");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".zip")) throw new ServiceException("原始简历必须是ZIP文件");
        if (file.getSize() > 100L * 1024 * 1024) throw new ServiceException("ZIP文件不能超过100MB");
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> rows(Object value) {
        return value instanceof List<?> ? (List<Map<String, Object>>) value : List.of();
    }

    private String firstText(JsonNode node, String... names) {
        for (String name : names) {
            String value = node.path(name).asText("").trim();
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private boolean empty(JsonNode value) {
        return value == null || value.isMissingNode() || value.isNull()
                || (value.isTextual() && value.asText().trim().isEmpty());
    }

    private Object jsonValue(JsonNode value) {
        if (value == null || value.isNull()) return null;
        if (value.isNumber()) return value.numberValue();
        if (value.isBoolean()) return value.booleanValue();
        return value.isValueNode() ? value.asText() : value;
    }

    private Map<String, Object> error(String field, Object expected, Object actual) {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("field", field);
        value.put("expected", expected);
        value.put("actual", actual);
        return value;
    }

    private static boolean blank(Object value) { return value == null || String.valueOf(value).trim().isEmpty(); }
    private static String text(Object value) { return value == null ? "" : String.valueOf(value); }
    private static double ratio(int numerator, int denominator) { return denominator == 0 ? 0D : (double) numerator / denominator; }
    private static double precision(Counter value) { return ratio(value.tp, value.tp + value.fp); }
    private static double recall(Counter value) { return ratio(value.tp, value.tp + value.fn); }
    private static double f1(Counter value) {
        double precision = precision(value), recall = recall(value);
        return precision + recall == 0D ? 0D : 2D * precision * recall / (precision + recall);
    }
    private static String normalizeFileName(String value) {
        String normalized = value == null ? "" : value.replace('\\', '/');
        return normalized.substring(normalized.lastIndexOf('/') + 1).trim().toLowerCase(Locale.ROOT);
    }
    private static String stripExtension(String value) {
        int index = value.lastIndexOf('.'); return index > 0 ? value.substring(0, index) : value;
    }
    private static String normalize(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
                .replaceAll("[\\s,，。.;；:：/\\\\_|｜()（）\\[\\]【】·•-]", "");
    }
    private static String shortMessage(Exception e) {
        String value = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return value.length() > 500 ? value.substring(0, 500) : value;
    }

    private static class FieldDefinition {
        private final String key;
        private final String label;
        private final List<String> aliases;
        private final boolean numeric;
        private final double tolerance;
        private FieldDefinition(String key, String label, List<String> aliases, boolean numeric, double tolerance) {
            this.key = key; this.label = label; this.aliases = aliases; this.numeric = numeric; this.tolerance = tolerance;
        }
        private boolean matches(Object actual, JsonNode expected) {
            if (blank(actual)) return false;
            if (numeric) {
                try {
                    Double actualNumber = number(actual);
                    Double expectedNumber = number(expected.isNumber() ? expected.numberValue() : expected.asText());
                    return actualNumber != null && expectedNumber != null
                            && Math.abs(actualNumber - expectedNumber) <= tolerance;
                }
                catch (Exception ignored) { return false; }
            }
            return normalize(String.valueOf(actual)).equals(normalize(expected.asText()));
        }
        private Double number(Object value) {
            if (value == null) return null;
            if ("workYears".equals(key)) {
                String duration = Normalizer.normalize(String.valueOf(value), Normalizer.Form.NFKC).replaceAll("\\s+", "");
                Matcher units = Pattern.compile("(\\d+(?:\\.\\d+)?)(年|个月|月)").matcher(duration);
                double years = 0D;
                boolean found = false;
                while (units.find()) {
                    found = true;
                    double amount = Double.parseDouble(units.group(1));
                    years += "年".equals(units.group(2)) ? amount : amount / 12D;
                }
                if (found) return years;
            }
            Matcher matcher = Pattern.compile("-?\\d+(?:\\.\\d+)?").matcher(String.valueOf(value));
            return matcher.find() ? Double.valueOf(matcher.group()) : null;
        }
    }
    private static class Counter { int correct; int evaluated; int tp; int fp; int fn; }
    private static class GoldDataset {
        private final Map<String, JsonNode> samples;
        private final Map<String, JsonNode> byBaseName;
        private GoldDataset(Map<String, JsonNode> samples, Map<String, JsonNode> byBaseName) {
            this.samples = samples; this.byBaseName = byBaseName;
        }
    }
    private static class MatchPlan {
        private final Map<String, JsonNode> goldByFile;
        private final List<String> unmatchedGold;
        private final List<String> unlabeledFiles;
        private MatchPlan(Map<String, JsonNode> goldByFile, List<String> unmatchedGold, List<String> unlabeledFiles) {
            this.goldByFile = goldByFile; this.unmatchedGold = unmatchedGold; this.unlabeledFiles = unlabeledFiles;
        }
    }
}
