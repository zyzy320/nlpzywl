package org.iflytek.system.service.enterprise;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.iflytek.common.config.RuoYiConfig;
import org.iflytek.common.exception.ServiceException;
import org.iflytek.system.domain.EvaluationDataset;
import org.iflytek.system.mapper.EvaluationMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EvaluationDatasetService {
    private static final Set<String> REQUIRED_HEADERS = Set.of("sample_id", "岗位名称", "学历", "专业", "工作年限", "动词+技能");
    private static final long MAX_SIZE = 20L * 1024 * 1024;

    private final EvaluationMapper mapper;
    private final ObjectMapper objectMapper;

    public EvaluationDatasetService(EvaluationMapper mapper, ObjectMapper objectMapper) {
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> importDataset(MultipartFile rawFile, MultipartFile goldFile,
            String datasetName, String version, String username) {
        validateFile(rawFile, ".xlsx", "原始JD");
        validateFile(goldFile, ".json", "金标准");
        Path directory = null;
        try {
            String code = "JD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                    + "-" + UUID.randomUUID().toString().substring(0, 8);
            Path base = Paths.get(RuoYiConfig.getProfile(), "evaluation").toAbsolutePath().normalize();
            Files.createDirectories(base);
            directory = base.resolve(code).normalize();
            if (!directory.startsWith(base)) throw new ServiceException("非法保存路径");
            Files.createDirectories(directory);
            Path rawPath = directory.resolve("jd_raw.xlsx");
            Path goldPath = directory.resolve("jd_gold.json");
            copy(rawFile, rawPath);
            copy(goldFile, goldPath);

            DatasetContent content = readAndValidate(rawPath, goldPath);
            JsonNode jsonRoot = objectMapper.readTree(goldPath.toFile());
            String jsonVersion = jsonRoot.path("dataset").path("version").asText("");
            Map<String, Object> validation = new LinkedHashMap<>();
            validation.put("valid", true);
            validation.put("sampleCount", content.samples.size());
            validation.put("rawAndGoldMatched", true);
            validation.put("splitCounts", content.splitCounts);
            validation.put("checks", List.of("文件格式正确", "必需列完整", "sample_id唯一且完全对应", "金标准结构完整", "样本数不少于100"));

            EvaluationDataset dataset = new EvaluationDataset();
            dataset.setDatasetCode(code);
            dataset.setDatasetName(blank(datasetName) ? "岗位JD金标准数据集" : datasetName.trim());
            dataset.setVersion(blank(version) ? (blank(jsonVersion) ? "v1.0" : jsonVersion) : version.trim());
            dataset.setRawFileName(rawFile.getOriginalFilename());
            dataset.setRawFilePath(rawPath.toString());
            dataset.setRawFileHash(hash(rawPath));
            dataset.setGoldFileName(goldFile.getOriginalFilename());
            dataset.setGoldFilePath(goldPath.toString());
            dataset.setGoldFileHash(hash(goldPath));
            dataset.setSampleCount(content.samples.size());
            dataset.setDevCount(content.splitCounts.getOrDefault("dev", 0));
            dataset.setRegressionCount(content.splitCounts.getOrDefault("regression", 0));
            dataset.setBlindCount(content.splitCounts.getOrDefault("blind_test", 0));
            dataset.setStatus("VALIDATED");
            dataset.setValidationResult(objectMapper.writeValueAsString(validation));
            dataset.setCreateBy(username == null ? "" : username);
            mapper.insertDataset(dataset);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("dataset", dataset);
            result.put("validation", validation);
            return result;
        } catch (ServiceException e) {
            cleanup(directory);
            throw e;
        } catch (Exception e) {
            cleanup(directory);
            throw new ServiceException("数据集上传或预检失败：" + e.getMessage());
        }
    }

    public List<Map<String, Object>> listDatasets() { return mapper.selectDatasets(); }

    public EvaluationDataset getDataset(Long id) {
        EvaluationDataset data = mapper.selectDataset(id);
        if (data == null) throw new ServiceException("数据集不存在");
        return data;
    }

    public void freezeDataset(Long id) {
        if (mapper.freezeDataset(id) == 0) throw new ServiceException("只有已校验且未冻结的数据集可以冻结");
    }

    public DatasetContent loadDataset(EvaluationDataset dataset) {
        return readAndValidate(Paths.get(dataset.getRawFilePath()), Paths.get(dataset.getGoldFilePath()));
    }

    public DatasetContent readAndValidate(MultipartFile rawFile, MultipartFile goldFile) {
        validateFile(rawFile, ".xlsx", "原始JD");
        validateFile(goldFile, ".json", "金标准");
        try (InputStream rawInput = rawFile.getInputStream();
                InputStream goldInput = goldFile.getInputStream()) {
            return readAndValidate(rawInput, goldInput);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取评测文件失败：" + e.getMessage());
        }
    }

    public DatasetContent readParsedAndValidate(byte[] parsedExcel, MultipartFile goldFile) {
        if (parsedExcel == null || parsedExcel.length == 0) throw new ServiceException("JD解析结果为空");
        validateFile(goldFile, ".json", "金标准");
        try (InputStream rawInput = new ByteArrayInputStream(parsedExcel);
                InputStream goldInput = goldFile.getInputStream()) {
            return readAndValidate(rawInput, goldInput);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取JD解析结果失败：" + e.getMessage());
        }
    }

    private DatasetContent readAndValidate(Path rawPath, Path goldPath) {
        try (InputStream rawInput = Files.newInputStream(rawPath);
                InputStream goldInput = Files.newInputStream(goldPath)) {
            return readAndValidate(rawInput, goldInput);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取评测文件失败：" + e.getMessage());
        }
    }

    private DatasetContent readAndValidate(InputStream rawInput, InputStream goldInput) {
        try {
            Map<String, EvaluationSample> raw = readRaw(rawInput);
            JsonNode root = objectMapper.readTree(goldInput);
            JsonNode nodes = root.isArray() ? root : root.path("samples");
            if (!nodes.isArray()) throw new ServiceException("金标准JSON缺少samples数组");
            Map<String, JsonNode> gold = new LinkedHashMap<>();
            for (JsonNode item : nodes) {
                String id = item.path("sample_id").asText("").trim();
                if (id.isEmpty()) throw new ServiceException("金标准存在空sample_id");
                if (gold.put(id, item) != null) throw new ServiceException("金标准sample_id重复：" + id);
                if (!item.path("gold").isObject() && !item.isObject()) throw new ServiceException("样本" + id + "标注结构不完整");
            }
            if (!raw.keySet().equals(gold.keySet())) {
                Set<String> rawOnly = new HashSet<>(raw.keySet()); rawOnly.removeAll(gold.keySet());
                Set<String> goldOnly = new HashSet<>(gold.keySet()); goldOnly.removeAll(raw.keySet());
                throw new ServiceException("Excel与JSON的sample_id不一致；Excel独有" + rawOnly + "，JSON独有" + goldOnly);
            }
            List<EvaluationSample> samples = new ArrayList<>();
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (EvaluationSample sample : raw.values()) {
                JsonNode item = gold.get(sample.sampleId);
                String split = item.path("dataset_split").asText(sample.split);
                if (!sample.split.equals(split)) throw new ServiceException("样本" + sample.sampleId + "的分组不一致");
                sample.gold = item.path("gold").isObject() ? item.path("gold") : item;
                counts.merge(sample.split, 1, Integer::sum);
                samples.add(sample);
            }
            if (samples.size() < 100) throw new ServiceException("只有" + samples.size() + "条样本，不满足赛题不少于100条的要求");
            return new DatasetContent(samples, counts);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取评测文件失败：" + e.getMessage());
        }
    }

    private Map<String, EvaluationSample> readRaw(InputStream input) throws Exception {
        Map<String, EvaluationSample> result = new LinkedHashMap<>();
        DataFormatter formatter = new DataFormatter(Locale.CHINA);
        try (Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("JD输入");
            if (sheet == null) sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(sheet.getFirstRowNum());
            if (header == null) throw new ServiceException("Excel没有表头");
            Map<String, Integer> columns = new HashMap<>();
            for (Cell cell : header) columns.put(formatter.formatCellValue(cell).trim(), cell.getColumnIndex());
            if (!columns.containsKey("sample_id") && columns.containsKey("标号")) {
                columns.put("sample_id", columns.get("标号"));
            }
            if (!columns.keySet().containsAll(REQUIRED_HEADERS)) {
                Set<String> missing = new HashSet<>(REQUIRED_HEADERS); missing.removeAll(columns.keySet());
                throw new ServiceException("Excel缺少必需列：" + missing);
            }
            int firstDataRow = header.getRowNum() + 1;
            Row subHeader = sheet.getRow(firstDataRow);
            if (subHeader != null && rowContains(subHeader, formatter, "解析后")) firstDataRow++;
            for (int i = firstDataRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String id = cell(row, columns.get("sample_id"), formatter).trim();
                if (id.isEmpty()) continue;
                EvaluationSample sample = new EvaluationSample();
                sample.sampleId = id;
                sample.split = "all";
                sample.category = cell(row, columns.get("专业"), formatter).trim();
                sample.jobTitle = cell(row, columns.get("岗位名称"), formatter).trim();
                sample.education = cell(row, columns.get("学历"), formatter).trim();
                sample.major = cell(row, columns.get("专业"), formatter).trim();
                sample.experience = cell(row, columns.get("工作年限"), formatter).trim();
                sample.skills = "";
                sample.actionSkills = cell(row, columns.get("动词+技能"), formatter).trim();
                sample.jobLocation = ""; sample.rawJd = ""; sample.requirements = "";
                if (result.put(id, sample) != null) throw new ServiceException("Excel sample_id重复：" + id);
            }
        }
        return result;
    }

    private String cell(Row row, int index, DataFormatter formatter) {
        Cell value = row.getCell(index, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return value == null ? "" : formatter.formatCellValue(value);
    }

    private boolean rowContains(Row row, DataFormatter formatter, String expected) {
        for (Cell cell : row) {
            if (expected.equals(formatter.formatCellValue(cell).trim())) return true;
        }
        return false;
    }

    private void validateFile(MultipartFile file, String suffix, String label) {
        if (file == null || file.isEmpty()) throw new ServiceException("请选择" + label + "文件");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(suffix)) throw new ServiceException(label + "必须是" + suffix + "文件");
        if (file.getSize() > MAX_SIZE) throw new ServiceException(label + "不能超过20MB");
    }

    private void copy(MultipartFile source, Path target) throws Exception {
        try (InputStream in = source.getInputStream()) { Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING); }
    }

    private String hash(Path path) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(path)) {
            byte[] data = new byte[8192]; int n;
            while ((n = in.read(data)) > 0) md.update(data, 0, n);
        }
        StringBuilder out = new StringBuilder();
        for (byte b : md.digest()) out.append(String.format("%02x", b));
        return out.toString();
    }

    private void cleanup(Path directory) {
        if (directory == null) return;
        try {
            Files.deleteIfExists(directory.resolve("jd_raw.xlsx"));
            Files.deleteIfExists(directory.resolve("jd_gold.json"));
            Files.deleteIfExists(directory);
        } catch (Exception ignored) { }
    }

    private boolean blank(String value) { return value == null || value.trim().isEmpty(); }

    public static class DatasetContent {
        public final List<EvaluationSample> samples;
        public final Map<String, Integer> splitCounts;
        public DatasetContent(List<EvaluationSample> samples, Map<String, Integer> splitCounts) {
            this.samples = samples; this.splitCounts = splitCounts;
        }
    }

    public static class EvaluationSample {
        public String sampleId;
        public String split;
        public String category;
        public String jobTitle;
        public String jobLocation;
        public String rawJd;
        public String requirements;
        public String education;
        public String major;
        public String experience;
        public String skills;
        public String actionSkills;
        public JsonNode gold;
    }
}
