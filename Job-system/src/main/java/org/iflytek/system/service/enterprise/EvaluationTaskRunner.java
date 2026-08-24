package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.iflytek.system.domain.EvaluationDataset;
import org.iflytek.system.domain.EvaluationTask;
import org.iflytek.system.mapper.EvaluationMapper;
import org.iflytek.system.service.enterprise.EvaluationDatasetService.DatasetContent;
import org.iflytek.system.service.enterprise.EvaluationDatasetService.EvaluationSample;
import org.springframework.stereotype.Component;

@Component
public class EvaluationTaskRunner {
    private static final double THRESHOLD = 0.9;
    private static final List<String> SCALAR_FIELDS = List.of("job_name", "education", "major", "experience");
    private final EvaluationMapper mapper;
    private final EvaluationDatasetService datasetService;
    private final JdParserService parser;
    private final ObjectMapper objectMapper;

    public EvaluationTaskRunner(EvaluationMapper mapper, EvaluationDatasetService datasetService,
            JdParserService parser, ObjectMapper objectMapper) {
        this.mapper = mapper; this.datasetService = datasetService; this.parser = parser; this.objectMapper = objectMapper;
    }

    public void run(Long taskId) {
        long taskStart = System.currentTimeMillis();
        try {
            EvaluationTask task = mapper.selectTask(taskId);
            EvaluationDataset dataset = datasetService.getDataset(task.getDatasetId());
            DatasetContent content = datasetService.loadDataset(dataset);
            runContent(taskId, content, task.getDatasetSplit(), taskStart);
        } catch (Exception e) {
            mapper.markTaskFailed(taskId, System.currentTimeMillis() - taskStart, shortMessage(e));
        }
    }

    public void runInMemory(Long taskId, DatasetContent content, String split) {
        long taskStart = System.currentTimeMillis();
        try {
            runContent(taskId, content, split, taskStart);
        } catch (Exception e) {
            mapper.markTaskFailed(taskId, System.currentTimeMillis() - taskStart, shortMessage(e));
        }
    }

    private void runContent(Long taskId, DatasetContent content, String split, long taskStart) {
        int success = 0, failed = 0;
        try {
            List<EvaluationSample> samples = new ArrayList<>();
            for (EvaluationSample item : content.samples) {
                if ("all".equals(split) || split.equals(item.split)) samples.add(item);
            }
            if (samples.isEmpty()) throw new IllegalStateException("所选分组没有评测样本");
            mapper.markTaskRunning(taskId, samples.size());

            Map<String, Counter> fields = new LinkedHashMap<>();
            for (String field : SCALAR_FIELDS) fields.put(field, new Counter());
            Counter skills = new Counter();
            for (int index = 0; index < samples.size(); index++) {
                EvaluationSample sample = samples.get(index);
                long started = System.currentTimeMillis();
                try {
                    Map<String, Object> prediction = new LinkedHashMap<>();
                    prediction.put("job_name", sample.jobTitle);
                    prediction.put("education", sample.education);
                    prediction.put("major", splitList(sample.major));
                    prediction.put("experience", sample.experience);
                    prediction.put("required_skills", splitList(sample.skills));
                    prediction.put("preferred_skills", splitList(sample.actionSkills));
                    CompareResult comparison = compare(prediction, sample.gold, fields, skills);
                    Map<String, Object> row = new HashMap<>();
                    row.put("taskId", taskId); row.put("sampleId", sample.sampleId); row.put("split", sample.split);
                    row.put("category", sample.category); row.put("prediction", objectMapper.writeValueAsString(prediction));
                    row.put("comparison", objectMapper.writeValueAsString(comparison)); row.put("passed", comparison.errors.isEmpty());
                    row.put("errorCount", comparison.errors.size()); row.put("status", "SUCCESS");
                    row.put("duration", System.currentTimeMillis() - started); row.put("errorMessage", null);
                    mapper.insertResult(row);
                    success++;
                } catch (Exception e) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("taskId", taskId); row.put("sampleId", sample.sampleId); row.put("split", sample.split);
                    row.put("category", sample.category); row.put("prediction", null); row.put("comparison", null);
                    row.put("passed", false); row.put("errorCount", 1); row.put("status", "FAILED");
                    row.put("duration", System.currentTimeMillis() - started); row.put("errorMessage", shortMessage(e));
                    mapper.insertResult(row);
                    failed++;
                }
                mapper.updateTaskProgress(taskId, index + 1, success, failed);
            }
            saveMetrics(taskId, fields, skills);
            mapper.markTaskCompleted(taskId, success, failed, System.currentTimeMillis() - taskStart);
        } catch (Exception e) {
            mapper.markTaskFailed(taskId, System.currentTimeMillis() - taskStart, shortMessage(e));
        }
    }

    private CompareResult compare(Map<String, Object> prediction, JsonNode gold, Map<String, Counter> fields, Counter skills) {
        CompareResult result = new CompareResult();
        JsonNode predicted = objectMapper.valueToTree(prediction);
        for (String field : SCALAR_FIELDS) {
            JsonNode expected = fieldValue(gold, field);
            if (isEmpty(expected)) continue;
            JsonNode actual = fieldValue(predicted, field);
            Counter counter = fields.get(field); counter.evaluated++;
            boolean matches = equalValue(actual, expected);
            if (matches) counter.correct++;
            else result.errors.add(error(field, expected, actual));
        }
        Set<String> expectedSkills = stringSet(gold.path("技能"));
        expectedSkills.addAll(stringSet(gold.path("skills")));
        expectedSkills.addAll(stringSet(gold.path("required_skills")));
        expectedSkills.addAll(stringSet(gold.path("preferred_skills")));
        expectedSkills.addAll(stringSet(gold.path("动词+技能")));
        expectedSkills.addAll(stringSet(gold.path("action_skills")));
        Set<String> actualSkills = stringSet(predicted.path("required_skills"));
        actualSkills.addAll(stringSet(predicted.path("preferred_skills")));
        Set<String> intersection = new HashSet<>(actualSkills); intersection.retainAll(expectedSkills);
        Set<String> falsePositive = new HashSet<>(actualSkills); falsePositive.removeAll(expectedSkills);
        Set<String> falseNegative = new HashSet<>(expectedSkills); falseNegative.removeAll(actualSkills);
        skills.tp += intersection.size(); skills.fp += falsePositive.size(); skills.fn += falseNegative.size();
        if (!falsePositive.isEmpty() || !falseNegative.isEmpty()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("field", "skills"); error.put("extra", falsePositive); error.put("missing", falseNegative);
            result.errors.add(error);
        }
        return result;
    }

    private void saveMetrics(Long taskId, Map<String, Counter> fields, Counter skills) {
        int correct = 0, evaluated = 0;
        for (Map.Entry<String, Counter> entry : fields.entrySet()) {
            Counter c = entry.getValue(); correct += c.correct; evaluated += c.evaluated;
            double accuracy = ratio(c.correct, c.evaluated);
            mapper.insertMetric(metric(taskId, "FIELD", entry.getKey(), "accuracy", accuracy,
                    null, null, null, c.correct, c.evaluated, null, null, null));
        }
        double precision = ratio(skills.tp, skills.tp + skills.fp);
        double recall = ratio(skills.tp, skills.tp + skills.fn);
        double f1 = precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall);
        mapper.insertMetric(metric(taskId, "FIELD", "skills", "extraction", f1, precision, recall, f1,
                null, null, skills.tp, skills.fp, skills.fn));
        double scalarAccuracy = ratio(correct, evaluated);
        double overall = (scalarAccuracy + f1) / 2;
        mapper.insertMetric(metric(taskId, "OVERALL", "all", "jd_parse", overall, precision, recall, f1,
                correct, evaluated, skills.tp, skills.fp, skills.fn));
    }

    private Map<String, Object> metric(Long taskId, String scope, String groupName, String name, Double value,
            Double precision, Double recall, Double f1, Integer correct, Integer evaluated, Integer tp, Integer fp, Integer fn) {
        Map<String, Object> row = new HashMap<>();
        row.put("taskId", taskId); row.put("scope", scope); row.put("groupName", groupName); row.put("metricName", name);
        row.put("metricValue", value); row.put("precision", precision); row.put("recall", recall); row.put("f1", f1);
        row.put("correct", correct); row.put("evaluated", evaluated); row.put("tp", tp); row.put("fp", fp); row.put("fn", fn);
        row.put("threshold", THRESHOLD); row.put("passed", value != null && value >= THRESHOLD);
        return row;
    }

    private JsonNode at(JsonNode node, String path) {
        JsonNode current = node;
        for (String part : path.split("\\.")) current = current.path(part);
        return current;
    }

    private JsonNode fieldValue(JsonNode node, String field) {
        String[] aliases;
        switch (field) {
            case "job_name" -> aliases = new String[]{"job_name", "job_title", "岗位名称"};
            case "education" -> aliases = new String[]{"education", "学历"};
            case "major" -> aliases = new String[]{"major", "专业"};
            case "experience" -> aliases = new String[]{"experience", "工作年限"};
            default -> aliases = new String[]{field};
        }
        for (String alias : aliases) {
            JsonNode value = at(node, alias);
            if (!isEmpty(value)) return value;
        }
        return at(node, aliases[0]);
    }

    private boolean isEmpty(JsonNode node) {
        return node == null || node.isMissingNode() || node.isNull() || (node.isTextual() && (node.asText().trim().isEmpty() || "未明确".equals(node.asText().trim())));
    }

    private boolean equalValue(JsonNode actual, JsonNode expected) {
        if (isEmpty(actual)) return false;
        if (actual.isArray() || expected.isArray()) return stringSet(actual).equals(stringSet(expected));
        if (actual.isNumber() && expected.isNumber()) return Math.abs(actual.asDouble() - expected.asDouble()) < 0.00001;
        return normalize(actual.asText()).equals(normalize(expected.asText()));
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase().replaceAll("[\\s,，。.;；:/_-]", "");
    }

    private Set<String> stringSet(JsonNode array) {
        Set<String> values = new HashSet<>();
        if (array == null || array.isMissingNode() || array.isNull()) return values;
        if (array.isArray()) {
            for (JsonNode item : array) values.addAll(stringSet(item));
        } else {
            for (String item : array.asText("").split("[;；、,，\\n]")) if (!item.trim().isEmpty()) values.add(normalizeSkill(item));
        }
        return values;
    }

    private List<String> splitList(String value) {
        List<String> result = new ArrayList<>();
        if (value == null) return result;
        for (String item : value.split("[;；、,，\\n]")) if (!item.trim().isEmpty()) result.add(normalizeSkill(item));
        return result;
    }

    private String normalizeSkill(String value) {
        String normalized = normalize(value);
        Map<String, String> aliases = Map.of("springboot", "springboot", "k8s", "kubernetes", "golang", "go");
        return aliases.getOrDefault(normalized, normalized);
    }

    private Map<String, Object> error(String field, JsonNode expected, JsonNode actual) {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("field", field); value.put("expected", expected.isValueNode() ? expected.asText() : expected);
        value.put("actual", isEmpty(actual) ? null : (actual.isValueNode() ? actual.asText() : actual));
        return value;
    }

    private double ratio(int numerator, int denominator) { return denominator == 0 ? 0 : (double) numerator / denominator; }
    private String shortMessage(Exception e) {
        String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        return message.length() > 950 ? message.substring(0, 950) : message;
    }

    public static class CompareResult { public List<Map<String, Object>> errors = new ArrayList<>(); }
    private static class Counter { int correct; int evaluated; int tp; int fp; int fn; }
}
