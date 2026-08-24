package org.iflytek.system.service.candidate;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.iflytek.system.domain.vo.profilebeta.CandidateProfileBetaModels.TimelineItem;
import org.springframework.stereotype.Component;

/**
 * 将历史简历中的工作经历文本转换为测试版时间线。
 */
@Component
public class CandidateProfileBetaTimelineParser
{
    private static final Pattern DATE_RANGE = Pattern.compile(
        "(?:(\\d{4})(?:\\s*[./年-]\\s*(\\d{1,2})?)?)\\s*(?:[-—~至到]+)\\s*(?:(\\d{4})(?:\\s*[./年-]\\s*(\\d{1,2})?)?|(至今|现在|今))");

    public List<TimelineItem> parse(String value, String resumeName)
    {
        if (value == null || value.isBlank()) return List.of();
        List<String> blocks = splitBlocks(value);
        List<TimelineItem> result = new ArrayList<>();
        for (String block : blocks)
        {
            TimelineItem item = parseBlock(block);
            item.getSourceResumeNames().add(resumeName == null || resumeName.isBlank() ? "未命名简历" : resumeName);
            result.add(item);
        }
        return result;
    }

    private List<String> splitBlocks(String value)
    {
        String normalized = value.replace("\r", "").trim();
        String[] lines = normalized.split("\n+");
        List<String> blocks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String rawLine : lines)
        {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            boolean startsExperience = DATE_RANGE.matcher(line).find();
            if (startsExperience && current.length() > 0)
            {
                blocks.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) current.append('\n');
            current.append(line);
        }
        if (current.length() > 0) blocks.add(current.toString());
        return blocks.isEmpty() ? List.of(normalized) : blocks;
    }

    private TimelineItem parseBlock(String block)
    {
        TimelineItem item = new TimelineItem();
        Matcher matcher = DATE_RANGE.matcher(block);
        if (matcher.find())
        {
            item.setStartDate(formatDate(matcher.group(1), matcher.group(2)));
            item.setEndDate(matcher.group(5) != null
                ? "至今" : formatDate(matcher.group(3), matcher.group(4)));
            item.setParsed(true);
        }

        String[] lines = block.split("\n+");
        String header = DATE_RANGE.matcher(lines[0]).replaceAll("")
            .replaceAll("^[\\s（(]+|[\\s）)]+$", "").trim();
        String[] parts = header.split("\\s*[·|｜]\\s*|\\s{2,}");
        if (parts.length >= 2)
        {
            item.setCompany(parts[0].trim());
            item.setPosition(parts[1].trim());
        }
        else
        {
            int companyEnd = companyEnd(header);
            if (companyEnd > 0 && companyEnd < header.length())
            {
                item.setCompany(header.substring(0, companyEnd).trim());
                item.setPosition(header.substring(companyEnd).replaceFirst("^[\\s·|｜:-]+", "").trim());
            }
            else
            {
                item.setPosition(header.isBlank() ? "工作经历" : header);
            }
        }

        String description = lines.length > 1
            ? String.join(" ", java.util.Arrays.copyOfRange(lines, 1, lines.length)).trim() : "";
        item.setDescription(description);
        return item;
    }

    private int companyEnd(String value)
    {
        Matcher matcher = Pattern.compile("(?:有限公司|有限责任公司|集团|研究院|研究所|工作室|中心|大学|学院)").matcher(value);
        return matcher.find() ? matcher.end() : -1;
    }

    private String formatDate(String year, String month)
    {
        if (year == null) return "";
        int monthValue = month == null ? 1 : Integer.parseInt(month);
        return year + "." + String.format("%02d", monthValue);
    }
}
