package org.iflytek.system.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.iflytek.system.domain.vo.PositionYearOverviewVO;
import org.iflytek.system.domain.vo.evolution.JobEvolutionDataVO;
import org.iflytek.system.domain.vo.evolution.JobEvolutionStageVO;
import org.iflytek.system.domain.vo.evolution.JobEvolutionTransitionVO;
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
    private static final String[] JOB_STAGES = {"2024", "2025", "2026上半年", "2026下半年"};
    private static final int[] JOB_STAGE_CODES = {2024, 2025, 20261, 20262};
    private static final int MIN_VALID_SAMPLE = 5;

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
        // 页面展示完整时间轴，不能只返回岗位最新一段演变，否则更早年份会在技能图谱中消失。
        target.setSkillDetails(listSkillEvolutionDetails(position, null, null));
        target.setCategoryEvolution(listCategoryEvolution(position, null, null));
        target.setYearOverview(years);
        buildJobEvolution(target, years, target.getSkillDetails(),
                summaryMapper.selectList(position, null, null));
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
            int totalSampleCount = 0;
            for (PositionYearOverviewVO year : years) {
                totalSampleCount += year.getSampleCount() == null ? 0 : year.getSampleCount();
            }
            // 页面展示岗位的历年总招聘样本量；结束年份样本量单独通过 endJobPostingCount 返回。
            opt.setSampleCount(String.format("%,d", totalSampleCount));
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

    /**
     * 基于已有的阶段招聘统计生成岗位层演变结果。
     * 小样本阶段仍然展示，但不参与强趋势判断，避免把 2 条样本误判成岗位消失或暴增。
     */
    private void buildJobEvolution(JobEvolutionDataVO target,
                                   List<PositionYearOverviewVO> years,
                                   List<SkillEvolutionDetailVO> skillDetails,
                                   List<PositionEvolutionSummaryVO> storedTransitions) {
        int[] counts = new int[JOB_STAGES.length];
        String[] rawNames = new String[JOB_STAGES.length];
        int[] rawNameCounts = new int[JOB_STAGES.length];
        if (years != null) {
            for (PositionYearOverviewVO year : years) {
                int stage = stageIndex(year.getYear());
                if (stage >= 0) {
                    counts[stage] += year.getSampleCount() == null ? 0 : Math.max(0, year.getSampleCount());
                    int nameCount = year.getRawPositionNameCount() == null ? 0 : Math.max(0, year.getRawPositionNameCount());
                    String rawName = year.getRepresentativeRawPositionName();
                    if (rawName != null && !rawName.trim().isEmpty() && nameCount >= rawNameCounts[stage]) {
                        rawNames[stage] = rawName;
                        rawNameCounts[stage] = nameCount;
                    }
                }
            }
        }

        List<JobEvolutionStageVO> stageStats = new ArrayList<>();
        int previousValidIndex = -1;
        for (int i = 0; i < JOB_STAGES.length; i++) {
            int count = counts[i];
            // 只有达到最小样本量才算“有效阶段”；1~4条仍然展示，但不能进入岗位趋势比较。
            boolean valid = count >= MIN_VALID_SAMPLE;
            JobEvolutionStageVO stage = new JobEvolutionStageVO();
            stage.setStage(JOB_STAGES[i]);
            stage.setStageCode(JOB_STAGE_CODES[i]);
            stage.setSampleCount(count);
            stage.setValid(valid);
            stage.setConfidence(confidenceOf(count));
            stage.setRepresentativeRawName(rawNames[i]);
            stage.setRawNameCount(rawNameCounts[i]);
            PositionYearOverviewVO overview = findStageOverview(years, JOB_STAGE_CODES[i]);
            if (overview != null) {
                stage.setCapabilityScore(overview.getCapabilityScore());
                stage.setCapabilityLevel(overview.getCapabilityLevel());
                stage.setSkillIntensity(overview.getSkillIntensity());
                stage.setAdvancedSkillRatio(overview.getAdvancedSkillRatio());
                stage.setEffectiveSkillCount(overview.getEffectiveSkillCount());
                stage.setSkillCategoryCount(overview.getSkillCategoryCount());
            }

            if (count <= 0) {
                stage.setStatus("无数据");
            } else if (!valid) {
                stage.setStatus("样本不足");
            } else if (previousValidIndex < 0) {
                stage.setStatus("基准阶段");
            } else {
                int previousCount = counts[previousValidIndex];
                BigDecimal rate = changeRate(previousCount, count);
                stage.setCompareStage(JOB_STAGES[previousValidIndex]);
                stage.setCompareSampleCount(previousCount);
                stage.setChangeCount(count - previousCount);
                stage.setChangeRate(rate);
                stage.setStatus(stageStatus(rate, previousValidIndex < i - 1));
            }

            stageStats.add(stage);
            if (count >= MIN_VALID_SAMPLE) previousValidIndex = i;
        }

        // 只比较连续的有效阶段。中间存在无数据/小样本阶段时，跳过空档并在说明中标记。
        List<Integer> validIndexes = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] >= MIN_VALID_SAMPLE) validIndexes.add(i);
        }
        int addedSkills = 0;
        int upgradedSkills = 0;
        if (skillDetails != null) {
            for (SkillEvolutionDetailVO skill : skillDetails) {
                String group = skill.getVisualGroup() == null ? "" : skill.getVisualGroup();
                if (group.contains("新增")) addedSkills++;
                if (group.contains("提升") || group.contains("增强") || group.contains("升级")) upgradedSkills++;
            }
        }
        List<JobEvolutionTransitionVO> transitions = new ArrayList<>();
        for (int j = 1; j < validIndexes.size(); j++) {
            int fromIndex = validIndexes.get(j - 1);
            int toIndex = validIndexes.get(j);
            int from = counts[fromIndex];
            int to = counts[toIndex];
            JobEvolutionTransitionVO transition = new JobEvolutionTransitionVO();
            transition.setFromStage(JOB_STAGES[fromIndex]);
            transition.setToStage(JOB_STAGES[toIndex]);
            transition.setFromSampleCount(from);
            transition.setToSampleCount(to);
            BigDecimal rate = changeRate(from, to);
            boolean skippedGap = toIndex > fromIndex + 1;
            transition.setType(stageStatus(rate, skippedGap));
            transition.setConfidence(confidenceOf(Math.min(from, to)));
            transition.setChangeRate(rate);
            transition.setFromRawName(stageStats.get(fromIndex).getRepresentativeRawName());
            transition.setToRawName(stageStats.get(toIndex).getRepresentativeRawName());
            transition.setFromCapabilityScore(stageStats.get(fromIndex).getCapabilityScore());
            transition.setToCapabilityScore(stageStats.get(toIndex).getCapabilityScore());
            if (transition.getFromCapabilityScore() != null && transition.getToCapabilityScore() != null) {
                transition.setCapabilityChange(transition.getToCapabilityScore().subtract(transition.getFromCapabilityScore()));
            }
            PositionEvolutionSummaryVO stored = findStoredTransition(
                    storedTransitions, JOB_STAGE_CODES[fromIndex], JOB_STAGE_CODES[toIndex]);
            if (stored != null) {
                if (stored.getStartRawPositionName() != null && !stored.getStartRawPositionName().trim().isEmpty()) {
                    transition.setFromRawName(stored.getStartRawPositionName());
                }
                if (stored.getEndRawPositionName() != null && !stored.getEndRawPositionName().trim().isEmpty()) {
                    transition.setToRawName(stored.getEndRawPositionName());
                }
                transition.setNameSimilarity(stored.getRawPositionNameSimilarity());
                transition.setNameEvolution(stored.getPositionNameEvolution());
            }
            String demandType = stageStatus(rate, skippedGap);
            transition.setType(demandType);
            transition.setDemandEvolutionType(demandType);
            BigDecimal nameSimilarity = transition.getNameSimilarity();
            if (nameSimilarity == null) {
                nameSimilarity = rawNameSimilarity(transition.getFromRawName(), transition.getToRawName());
                transition.setNameSimilarity(nameSimilarity);
                transition.setNameEvolution(rawNameEvolution(nameSimilarity));
            }
            String gap = skippedGap ? "中间存在无数据或样本不足阶段，" : "";
            String nameNote = nameSimilarity == null ? "名称无法比较。" :
                    "原始名称“" + transition.getFromRawName() + "”→“" + transition.getToRawName()
                            + "”，" + transition.getNameEvolution() + "。";
            String capabilityNote = transition.getCapabilityChange() == null
                    ? "岗位能力要求强度无法比较。"
                    : "岗位能力要求强度由" + transition.getFromCapabilityScore()
                        + "变为" + transition.getToCapabilityScore() + "。";
            boolean transitionSkillChanged = stored != null
                    ? (stored.getAddedSkillCount() != null && stored.getAddedSkillCount() > 0)
                        || (stored.getEnhancedSkillCount() != null && stored.getEnhancedSkillCount() > 0)
                        || (stored.getWeakenedSkillCount() != null && stored.getWeakenedSkillCount() > 0)
                    : addedSkills + upgradedSkills > 0;
            String jobType = capabilityEvolutionType(
                    transition.getCapabilityChange(), nameSimilarity, transitionSkillChanged);
            transition.setJobEvolutionType(jobType);
            String evidence = nameNote + "技能结构" + (transitionSkillChanged ? "发生变化" : "总体稳定")
                    + "，" + capabilityNote + "岗位演化判定为" + jobType + "，招聘量趋势为" + demandType + "。";
            transition.setEvolutionEvidence(evidence);
            transition.setDescription(gap + transitionDescription(transition.getType(), from, to) + evidence);
            transitions.add(transition);
        }

        target.setJobStageStats(stageStats);
        target.setJobTransitions(transitions);
        target.setJobEvolutionType(transitions.isEmpty()
                ? "岗位能力要求演化"
                : transitions.get(transitions.size() - 1).getJobEvolutionType());
        target.setJobEvolutionConclusion(buildJobConclusion(stageStats, transitions, addedSkills, upgradedSkills));
    }

    private int stageIndex(Integer year) {
        if (year == null || year <= 2024) return 0;
        if (year == 2025) return 1;
        if (year == 20261) return 2;
        // 历史数据中的 2026（未拆分上下半年）按 2026 下半年归档，和前端时间轴保持一致。
        if (year == 20262 || year == 2026) return 3;
        return -1;
    }

    private String confidenceOf(int count) {
        if (count <= 0) return "无";
        if (count < MIN_VALID_SAMPLE) return "低";
        if (count < 20) return "中";
        return "高";
    }

    private PositionYearOverviewVO findStageOverview(List<PositionYearOverviewVO> years, int stageCode) {
        if (years == null) return null;
        for (PositionYearOverviewVO year : years) {
            if (year.getYear() != null && year.getYear().equals(stageCode)) return year;
        }
        return null;
    }

    private BigDecimal changeRate(int previous, int current) {
        if (previous <= 0) return null;
        return BigDecimal.valueOf(current - previous)
                .divide(BigDecimal.valueOf(previous), 4, RoundingMode.HALF_UP);
    }

    private String stageStatus(BigDecimal rate, boolean skippedLowSampleStage) {
        if (rate == null) return "基准阶段";
        if (skippedLowSampleStage && rate.compareTo(BigDecimal.valueOf(-0.2)) >= 0) return "需求恢复";
        if (rate.compareTo(BigDecimal.valueOf(0.2)) >= 0) return "需求上升";
        if (rate.compareTo(BigDecimal.valueOf(-0.2)) <= 0) return "需求下降";
        return "需求稳定";
    }

    private String transitionDescription(String type, int from, int to) {
        if ("需求上升".equals(type)) return "招聘样本增加，岗位需求呈上升趋势。";
        if ("需求下降".equals(type)) return "招聘样本减少，岗位需求呈下降趋势。";
        if ("需求恢复".equals(type)) return "低样本阶段后恢复到接近上一有效阶段的水平。";
        return "招聘样本变化有限，岗位需求总体稳定。";
    }

    private String capabilityEvolutionType(BigDecimal capabilityChange,
                                           BigDecimal nameSimilarity,
                                           boolean skillChanged) {
        if (capabilityChange != null) {
            if (capabilityChange.compareTo(BigDecimal.valueOf(8)) >= 0) return "岗位能力要求上升";
            if (capabilityChange.compareTo(BigDecimal.valueOf(-8)) <= 0) return "岗位能力要求下降";
        }
        if (skillChanged || (nameSimilarity != null && nameSimilarity.compareTo(BigDecimal.valueOf(0.5)) < 0)) {
            return "岗位结构调整";
        }
        return "岗位能力要求稳定";
    }

    private String buildJobConclusion(List<JobEvolutionStageVO> stages,
                                      List<JobEvolutionTransitionVO> transitions,
                                      int addedSkills,
                                      int upgradedSkills) {
        JobEvolutionStageVO latest = null;
        for (int i = stages.size() - 1; i >= 0; i--) {
            if (Boolean.TRUE.equals(stages.get(i).getValid())) {
                latest = stages.get(i);
                break;
            }
        }
        if (latest == null) return "当前阶段招聘样本不足，暂不判断岗位演变。";
        JobEvolutionTransitionVO latestTransition = transitions == null || transitions.isEmpty()
                ? null : transitions.get(transitions.size() - 1);
        String structure = latestTransition != null && latestTransition.getJobEvolutionType() != null
                ? latestTransition.getJobEvolutionType() + "。"
                : (addedSkills + upgradedSkills > 0 ? "技能结构升级。" : "核心技能结构总体稳定。");
        String rawNameNote = latest.getRepresentativeRawName() == null
                || latest.getRepresentativeRawName().trim().isEmpty()
                ? ""
                : "代表原始名称为“" + latest.getRepresentativeRawName() + "”，";
        String demandNote = latest.getStatus() == null ? "" : "招聘量辅助趋势为" + latest.getStatus() + "，";
        return latest.getStage() + "为最近有效阶段，" + demandNote + rawNameNote + structure;
    }

    private BigDecimal rawNameSimilarity(String left, String right) {
        String a = normalizeRawName(left);
        String b = normalizeRawName(right);
        if (a.isEmpty() || b.isEmpty()) return null;
        if (a.equals(b)) return BigDecimal.ONE;
        int maxLength = Math.max(a.length(), b.length());
        int common = longestCommonSubsequence(a, b);
        double sequence = (double) common / maxLength;
        java.util.Set<String> leftBigrams = bigrams(a);
        java.util.Set<String> rightBigrams = bigrams(b);
        java.util.Set<String> union = new java.util.HashSet<>(leftBigrams);
        union.addAll(rightBigrams);
        java.util.Set<String> intersection = new java.util.HashSet<>(leftBigrams);
        intersection.retainAll(rightBigrams);
        double jaccard = union.isEmpty() ? 0D : (double) intersection.size() / union.size();
        return BigDecimal.valueOf(0.6D * sequence + 0.4D * jaccard).setScale(4, RoundingMode.HALF_UP);
    }

    private String normalizeRawName(String value) {
        if (value == null) return "";
        return value.toLowerCase()
                .replaceAll("[（(].*?[）)]", "")
                .replaceAll("[^0-9a-z\\u4e00-\\u9fff]", "");
    }

    private java.util.Set<String> bigrams(String value) {
        java.util.Set<String> result = new java.util.HashSet<>();
        for (int i = 0; i < value.length() - 1; i++) result.add(value.substring(i, i + 2));
        return result;
    }

    private int longestCommonSubsequence(String left, String right) {
        int[] previous = new int[right.length() + 1];
        for (int i = 1; i <= left.length(); i++) {
            int[] current = new int[right.length() + 1];
            for (int j = 1; j <= right.length(); j++) {
                current[j] = left.charAt(i - 1) == right.charAt(j - 1)
                        ? previous[j - 1] + 1
                        : Math.max(previous[j], current[j - 1]);
            }
            previous = current;
        }
        return previous[right.length()];
    }

    private String rawNameEvolution(BigDecimal similarity) {
        if (similarity == null) return "无法比较";
        if (similarity.compareTo(BigDecimal.valueOf(0.75)) >= 0) return "名称基本一致";
        if (similarity.compareTo(BigDecimal.valueOf(0.5)) >= 0) return "名称高度相似";
        if (similarity.compareTo(BigDecimal.valueOf(0.3)) >= 0) return "名称部分相似";
        return "名称差异较大";
    }

    private PositionEvolutionSummaryVO findStoredTransition(
            List<PositionEvolutionSummaryVO> summaries, int fromYear, int toYear) {
        if (summaries == null) return null;
        for (PositionEvolutionSummaryVO item : summaries) {
            if (item.getStartYear() != null && item.getEndYear() != null
                    && item.getStartYear() == fromYear && item.getEndYear() == toYear) {
                return item;
            }
        }
        return null;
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
