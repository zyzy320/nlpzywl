package org.iflytek.system.service.enterprise;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.iflytek.common.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Converts a raw JD workbook into the six-column acceptance workbook in Java. */
@Service
public class JdBatchParserService {
    private static final long MAX_INPUT_SIZE = 20L * 1024 * 1024;
    private static final List<String> OUTPUT_HEADERS = List.of(
            "岗位名称", "学历", "专业", "工作年限", "动词+技能");
    private static final List<String> ID_COLUMNS = List.of(
            "sample_id", "id", "original_id", "job_id", "position_id", "样本id", "岗位id");
    private static final List<String> TITLE_COLUMNS = List.of(
            "job_title", "job_name", "positionname", "position_name", "岗位名称", "职位名称", "招聘岗位", "招聘职位");
    private static final List<String> DESCRIPTION_COLUMNS = List.of(
            "positiondetail", "position_detail", "job_description", "job_detail", "jd", "岗位描述", "职位描述", "岗位详情", "职位详情", "任职要求");
    public static final String VERSION = "jd-java-rule-parser-v1.1";

    private final RuleBasedJdParserService parser;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JdBatchParserService(RuleBasedJdParserService parser) {
        this.parser = parser;
    }

    public ParseResult parse(MultipartFile rawFile) {
        return parse(rawFile, null);
    }

    public ParseResult parse(MultipartFile rawFile, MultipartFile goldFile) {
        validate(rawFile);
        Map<String, JsonNode> gold = readGold(goldFile);
        try (Workbook source = WorkbookFactory.create(rawFile.getInputStream());
                Workbook output = new XSSFWorkbook();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            Sheet sourceSheet = source.getNumberOfSheets() == 0 ? null : source.getSheetAt(0);
            if (sourceSheet == null) throw new ServiceException("原始岗位Excel没有工作表");
            Row header = sourceSheet.getRow(sourceSheet.getFirstRowNum());
            if (header == null) throw new ServiceException("原始岗位Excel没有表头");

            DataFormatter formatter = new DataFormatter(Locale.CHINA);
            Map<String, Integer> columns = columns(header, formatter);
            int idColumn = resolveColumn(columns, ID_COLUMNS, "样本ID");
            int titleColumn = resolveColumn(columns, TITLE_COLUMNS, "岗位名称");
            int descriptionColumn = resolveColumn(columns, DESCRIPTION_COLUMNS, "岗位描述");

            Sheet resultSheet = output.createSheet("JD_extracted");
            createHeader(output, resultSheet);
            Set<String> ids = new LinkedHashSet<>();
            int outputRowIndex = 2;
            for (int i = header.getRowNum() + 1; i <= sourceSheet.getLastRowNum(); i++) {
                Row sourceRow = sourceSheet.getRow(i);
                if (sourceRow == null || rowIsBlank(sourceRow, formatter)) continue;
                String id = value(sourceRow, idColumn, formatter);
                if (id.isBlank()) throw new ServiceException("原始岗位Excel第" + (i + 1) + "行缺少sample_id");
                if (!ids.add(id)) throw new ServiceException("原始岗位Excel sample_id重复：" + id);
                String title = value(sourceRow, titleColumn, formatter);
                String description = value(sourceRow, descriptionColumn, formatter);
                if (title.isBlank()) throw new ServiceException("样本" + id + "缺少岗位名称");
                if (description.isBlank()) throw new ServiceException("样本" + id + "缺少岗位描述");

                Map<String, Object> parsed = parser.parse(description);
                Row target = resultSheet.createRow(outputRowIndex++);
                write(target, 0, id);
                write(target, 1, title);
                write(target, 3, string(parsed.get("education")));
                write(target, 5, join(parsed.get("major")));
                write(target, 7, experience(parsed.get("experience")));
                write(target, 9, join(parsed.get("action_skills")));
                JsonNode annotation = gold.get(id);
                if (goldFile != null && annotation == null) {
                    throw new ServiceException("人工标注JSON缺少sample_id：" + id);
                }
                if (annotation != null) {
                    write(target, 2, jsonValue(annotation, "岗位名称", "job_name", "job_title"));
                    write(target, 4, jsonValue(annotation, "学历", "education", "education_level"));
                    write(target, 6, jsonValue(annotation, "专业", "major", "specialty"));
                    write(target, 8, jsonValue(annotation, "工作年限", "experience", "work_years"));
                    write(target, 10, jsonValue(annotation, "动词+技能", "action_skills"));
                }
            }
            if (ids.isEmpty()) throw new ServiceException("原始岗位Excel没有可解析的数据行");
            if (!gold.isEmpty() && !ids.equals(gold.keySet())) {
                Set<String> extra = new LinkedHashSet<>(gold.keySet());
                extra.removeAll(ids);
                throw new ServiceException("人工标注JSON存在Excel中没有的sample_id：" + extra);
            }
            setColumnWidths(resultSheet);
            output.write(bytes);
            return new ParseResult(bytes.toByteArray(), ids.size(), VERSION);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            throw new ServiceException("Java批量解析原始岗位Excel失败：" + message);
        }
    }

    private Map<String, JsonNode> readGold(MultipartFile goldFile) {
        Map<String, JsonNode> result = new java.util.LinkedHashMap<>();
        if (goldFile == null) return result;
        validateGold(goldFile);
        try {
            JsonNode root = objectMapper.readTree(goldFile.getInputStream());
            JsonNode samples = root.isArray() ? root : root.path("samples");
            if (!samples.isArray()) throw new ServiceException("人工标注JSON缺少samples数组");
            for (JsonNode item : samples) {
                String id = item.path("sample_id").asText("").trim();
                if (id.isEmpty()) throw new ServiceException("人工标注JSON存在空sample_id");
                JsonNode annotation = item.path("gold").isObject() ? item.path("gold") : item;
                if (result.put(id, annotation) != null) {
                    throw new ServiceException("人工标注JSON sample_id重复：" + id);
                }
            }
            return result;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("读取人工标注JSON失败：" + e.getMessage());
        }
    }

    private String jsonValue(JsonNode node, String... aliases) {
        for (String alias : aliases) {
            JsonNode value = node.get(alias);
            if (value == null || value.isNull() || value.isMissingNode()) continue;
            if (value.isArray()) {
                List<String> items = new ArrayList<>();
                value.forEach(item -> { if (!item.asText("").isBlank()) items.add(item.asText().trim()); });
                return String.join("；", items);
            }
            return value.isValueNode() ? value.asText("").trim() : value.toString();
        }
        return "";
    }

    private Map<String, Integer> columns(Row header, DataFormatter formatter) {
        Map<String, Integer> result = new HashMap<>();
        for (Cell cell : header) {
            String name = formatter.formatCellValue(cell).trim().toLowerCase(Locale.ROOT);
            if (!name.isEmpty()) result.putIfAbsent(name, cell.getColumnIndex());
        }
        return result;
    }

    private int resolveColumn(Map<String, Integer> columns, List<String> aliases, String label) {
        for (String alias : aliases) {
            Integer index = columns.get(alias.toLowerCase(Locale.ROOT));
            if (index != null) return index;
        }
        throw new ServiceException("原始岗位数据缺少" + label + "列，支持的列名：" + aliases + "；当前列：" + columns.keySet());
    }

    private String experience(Object object) {
        if (!(object instanceof Map<?, ?> value)) return string(object);
        Integer min = number(value.get("min_years"));
        Integer max = number(value.get("max_years"));
        if (Integer.valueOf(0).equals(min) && Integer.valueOf(0).equals(max)) return "不限";
        if (min != null && max != null) return min.equals(max) ? min + "年" : min + "-" + max + "年";
        if (min != null) return min + "年以上";
        if (max != null) return max + "年以下";
        return "";
    }

    private Integer number(Object value) {
        return value instanceof Number number ? number.intValue() : null;
    }

    private String join(Object value) {
        return String.join("；", strings(value));
    }

    private List<String> strings(Object value) {
        List<String> result = new ArrayList<>();
        if (value instanceof Iterable<?> iterable) {
            for (Object item : iterable) if (!string(item).isBlank()) result.add(string(item));
        } else if (!string(value).isBlank()) {
            result.add(string(value));
        }
        return result;
    }

    private String string(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private String value(Row row, int column, DataFormatter formatter) {
        Cell cell = row.getCell(column, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private boolean rowIsBlank(Row row, DataFormatter formatter) {
        for (Cell cell : row) if (!formatter.formatCellValue(cell).trim().isEmpty()) return false;
        return true;
    }

    private void createHeader(Workbook workbook, Sheet sheet) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        Row top = sheet.createRow(0);
        Row sub = sheet.createRow(1);
        top.createCell(0).setCellValue("标号");
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 1, 0, 0));
        for (int i = 0; i < OUTPUT_HEADERS.size(); i++) {
            int column = 1 + i * 2;
            top.createCell(column).setCellValue(OUTPUT_HEADERS.get(i));
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, column, column + 1));
            Cell parsed = sub.createCell(column);
            parsed.setCellValue("解析后");
            parsed.setCellStyle(style);
            Cell annotated = sub.createCell(column + 1);
            annotated.setCellValue("人工标注");
            annotated.setCellStyle(style);
        }
        sheet.createFreezePane(1, 2);
    }

    private void setColumnWidths(Sheet sheet) {
        int[] widths = {4200, 7200, 7200, 3600, 3600, 7200, 7200, 4200, 4200, 15000, 15000};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i]);
    }

    private void write(Row row, int column, String value) {
        row.createCell(column).setCellValue(value == null ? "" : value);
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ServiceException("请选择原始岗位Excel文件");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".xlsx")) throw new ServiceException("原始岗位数据必须是.xlsx文件");
        if (file.getSize() > MAX_INPUT_SIZE) throw new ServiceException("原始岗位Excel不能超过20MB");
    }

    private void validateGold(MultipartFile file) {
        if (file.isEmpty()) throw new ServiceException("请选择人工标注JSON文件");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".json")) throw new ServiceException("人工标注数据必须是.json文件");
        if (file.getSize() > MAX_INPUT_SIZE) throw new ServiceException("人工标注JSON不能超过20MB");
    }

    public record ParseResult(byte[] excelBytes, int count, String version) { }
}
