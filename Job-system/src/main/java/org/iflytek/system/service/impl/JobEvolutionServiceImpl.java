package org.iflytek.system.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.vo.PositionYearOverviewVO;
import org.iflytek.system.domain.vo.evolution.JobEvolutionDataVO;
import org.iflytek.system.domain.vo.evolution.PositionCategoryEvolutionVO;
import org.iflytek.system.domain.vo.evolution.PositionEvolutionSummaryVO;
import org.iflytek.system.domain.vo.evolution.SkillEvolutionDetailVO;
import org.iflytek.system.mapper.JobEvolutionSkillDetailMapper;
import org.iflytek.system.mapper.JobEvolutionSummaryMapper;
import org.iflytek.system.mapper.JobEvolutionCategoryMapper;
import org.iflytek.system.mapper.JobEvolutionYearOverviewMapper;
import org.iflytek.system.service.candidate.IJobEvolutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class JobEvolutionServiceImpl implements IJobEvolutionService {

    private static final Logger log = LoggerFactory.getLogger(JobEvolutionServiceImpl.class);

    @Autowired
    private JobEvolutionSkillDetailMapper skillDetailMapper;

    @Autowired
    private JobEvolutionSummaryMapper summaryMapper;

    @Autowired
    private JobEvolutionCategoryMapper categoryMapper;

    @Autowired
    private JobEvolutionYearOverviewMapper yearOverviewMapper;

    @Override
    public List<JobEvolutionDataVO> listJobOptions() {
        List<PositionEvolutionSummaryVO> summaries = summaryMapper.selectList(null, null, null);
        List<PositionYearOverviewVO> allYears = yearOverviewMapper.selectList(null, null, null);
        Map<String, List<PositionYearOverviewVO>> yearsByPosition = new LinkedHashMap<>();
        for (PositionYearOverviewVO year : allYears) {
            yearsByPosition.computeIfAbsent(year.getStandardPositionName(), key -> new ArrayList<>()).add(year);
        }
        Map<String, JobEvolutionDataVO> map = new LinkedHashMap<>();
        for (PositionEvolutionSummaryVO s : summaries) {
            String key = s.getStandardPositionName();
            JobEvolutionDataVO candidate = toJobOption(s, yearsByPosition.get(s.getStandardPositionName()));
            JobEvolutionDataVO current = map.get(key);
            if (current == null || isPreferredOption(candidate, current)) {
                map.put(key, candidate);
            }
        }
        List<JobEvolutionDataVO> options = new ArrayList<>(map.values());
        options.sort(Comparator
                .comparingInt((JobEvolutionDataVO option) -> parseCount(option.getSampleCount())).reversed()
                .thenComparing(Comparator.comparingInt(this::totalSkillCount).reversed())
                .thenComparing(JobEvolutionDataVO::getName, Comparator.nullsLast(String::compareTo)));
        return options;
    }

    @Override
    public JobEvolutionDataVO getJobEvolutionDetail(String standardPositionName, Integer startYear, Integer endYear) {
        List<PositionEvolutionSummaryVO> summaries = summaryMapper.selectList(standardPositionName, startYear, endYear);
        PositionEvolutionSummaryVO summary = summaries.isEmpty() ? null : summaries.get(0);
        // 时间轴需要完整年度序列：2024 年以前归入 2024，不能只返回当前跃迁区间。
        List<PositionYearOverviewVO> years = summary == null
                ? new ArrayList<>()
                : yearOverviewMapper.selectList(summary.getStandardPositionName(), null, null);
        JobEvolutionDataVO target = summary == null ? null : toJobOption(summary, years);
        if (target == null) return null;
        String position = summary.getStandardPositionName();
        target.setSkillDetails(listSkillEvolutionDetails(position, summary.getStartYear(), summary.getEndYear()));
        target.setCategoryEvolution(listCategoryEvolution(position, summary.getStartYear(), summary.getEndYear()));
        target.setYearOverview(years);
        return target;
    }

    @Override
    public List<PositionEvolutionSummaryVO> listEvolutionSummaries(String standardPositionName, Integer startYear, Integer endYear) {
        return summaryMapper.selectList(standardPositionName, startYear, endYear);
    }

    @Override
    public List<SkillEvolutionDetailVO> listSkillEvolutionDetails(String standardPositionName, Integer startYear, Integer endYear) {
        return skillDetailMapper.selectList(standardPositionName, startYear, endYear);
    }

    @Override
    public List<PositionCategoryEvolutionVO> listCategoryEvolution(String standardPositionName, Integer startYear, Integer endYear) {
        return categoryMapper.selectList(standardPositionName, startYear, endYear);
    }

    @Override
    public void refreshCache() {
        log.info("[JobEvolution] refreshCache called (DB mode, no cache needed).");
    }

    private JobEvolutionDataVO toJobOption(PositionEvolutionSummaryVO summary, List<PositionYearOverviewVO> years) {
        JobEvolutionDataVO opt = new JobEvolutionDataVO();
        opt.setId(toId(summary.getStandardPositionName()) + "-" + summary.getStartYear() + "-" + summary.getEndYear());
        opt.setName(summary.getStandardPositionName());
        opt.setStartYear(summary.getStartYear());
        opt.setEndYear(summary.getEndYear());
        opt.setTrend(summary.getOverallTrend() == null
                ? buildOverallTrend(summary.getAvgDemandChange())
                : summary.getOverallTrend());
        opt.setStartJobPostingCount(summary.getStartJobPostingCount());
        opt.setEndJobPostingCount(summary.getEndJobPostingCount());
        opt.setEvolutionConfidence(summary.getEvolutionConfidence());
        opt.setEvolutionScope(summary.getEvolutionScope());
        if (years != null && !years.isEmpty()) {
            PositionYearOverviewVO sampleYear = null;
            for (PositionYearOverviewVO year : years) {
                if (summary.getEndYear() != null && summary.getEndYear().equals(year.getYear())) {
                    sampleYear = year;
                    break;
                }
            }
            if (sampleYear == null) sampleYear = years.get(years.size() - 1);
            int sampleCount = summary.getEndJobPostingCount() == null
                    ? (sampleYear.getSampleCount() == null ? 0 : sampleYear.getSampleCount())
                    : summary.getEndJobPostingCount();
            opt.setSampleCount(String.format("%,d", sampleCount));
        } else if (summary.getEndJobPostingCount() != null) {
            opt.setSampleCount(String.format("%,d", summary.getEndJobPostingCount()));
        }
        opt.setUpdatedAt(LocalDate.now(ZoneId.of("Asia/Shanghai")).toString());
        opt.setSummary(summary);
        return opt;
    }

    private String buildOverallTrend(java.math.BigDecimal avgDemandChange) {
        if (avgDemandChange == null) return "暂无趋势数据";
        int comparison = avgDemandChange.compareTo(java.math.BigDecimal.TEN);
        if (comparison >= 0) return "快速增强";
        if (avgDemandChange.compareTo(java.math.BigDecimal.valueOf(3)) >= 0) return "需求增强";
        if (avgDemandChange.compareTo(java.math.BigDecimal.valueOf(-10)) <= 0) return "快速减弱";
        if (avgDemandChange.compareTo(java.math.BigDecimal.valueOf(-3)) <= 0) return "需求减弱";
        return "基本稳定";
    }

    private String toId(String name) {
        if (name == null) return "job";
        String slug = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return slug.isEmpty() ? "job-" + Integer.toUnsignedString(name.hashCode()) : slug;
    }

    private int totalSkillCount(JobEvolutionDataVO option) {
        return option.getSummary() == null || option.getSummary().getTotalSkillCount() == null
                ? 0 : option.getSummary().getTotalSkillCount();
    }

    private int parseCount(String value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.replace(",", "").trim());
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private boolean isPreferredOption(JobEvolutionDataVO candidate, JobEvolutionDataVO current) {
        int candidateEnd = candidate.getEndYear() == null ? 0 : candidate.getEndYear();
        int currentEnd = current.getEndYear() == null ? 0 : current.getEndYear();
        if (candidateEnd != currentEnd) return candidateEnd > currentEnd;
        int candidateStart = candidate.getStartYear() == null ? 0 : candidate.getStartYear();
        int currentStart = current.getStartYear() == null ? 0 : current.getStartYear();
        if (candidateStart != currentStart) return candidateStart > currentStart;
        return parseCount(candidate.getSampleCount()) > parseCount(current.getSampleCount());
    }
}
