import { evolutionStages, evolutionStatus } from '@/data/positionEvolution';

const LEVEL_VALUE = { none: 0, general: 1, core: 2 };
const VALUE_TO_LEVEL = ['none', 'general', 'core'];

function visualGroupToStatus(group) {
  if (!group) return 'retained';
  const g = group.toLowerCase();
  if (g.includes('新增')) return 'added';
  if (g.includes('提升') || g.includes('增强') || g.includes('升级')) return 'upgraded';
  if (g.includes('弱化') || g.includes('淘汰')) return 'removed';
  return 'retained';
}

function evolutionTypeToReason(skillName, type, changePp) {
  if (!type) return `${skillName} 的岗位要求持续稳定。`;
  const t = type.toLowerCase();
  if (t.includes('新增')) return `${skillName} 是新增核心技能，已进入岗位标准能力清单。`;
  if (t.includes('增强')) return `${skillName} 需求率提升 ${changePp || '显著'}，企业对该技能的掌握深度要求同步提高。`;
  if (t.includes('要求增强')) return `${skillName} 需求率基本稳定，但企业对掌握程度要求提高。`;
  if (t.includes('弱化')) return `${skillName} 在岗位中的独立要求比例下降，建议关注替代技术。`;
  if (t.includes('淘汰')) return `${skillName} 已不再作为岗位核心要求，建议减少投入权重。`;
  return `${skillName} 的岗位要求保持稳定。`;
}

function formatRate(v) {
  if (v == null) return '—';
  const num = typeof v === 'number' ? v : parseFloat(v);
  if (isNaN(num)) return String(v);
  return num.toFixed(1) + '%';
}

function formatPp(v) {
  if (v == null) return '—';
  const num = typeof v === 'number' ? v : parseFloat(v);
  if (isNaN(num)) return String(v);
  const sign = num > 0 ? '+' : '';
  return sign + num.toFixed(1) + 'pp';
}

function formatIntensity(v) {
  if (v == null) return '0.0';
  const num = typeof v === 'number' ? v : parseFloat(v);
  if (isNaN(num)) return String(v);
  const sign = num > 0 ? '+' : '';
  return sign + num.toFixed(1);
}

function judgeLabel(change, intensity) {
  const pp = change == null ? 0 : parseFloat(change);
  const ins = intensity == null ? 0 : parseFloat(intensity);
  if (pp >= 20) return '爆发增长';
  if (pp >= 10) return '快速增强';
  if (pp >= 0 && ins >= 0.3) return '稳步增强';
  if (pp >= 0) return '稳定保留';
  if (pp >= -10) return '缓慢下降';
  if (pp >= -20) return '需求减弱';
  return '显著弱化';
}

function summaryTrend(summary) {
  if (!summary || summary.avgDemandChange == null) return '暂无趋势数据';
  const value = parseFloat(summary.avgDemandChange);
  if (Number.isNaN(value)) return '暂无趋势数据';
  if (value >= 10) return `快速增强 ${formatPp(value)}`;
  if (value >= 3) return `需求增强 ${formatPp(value)}`;
  if (value <= -10) return `快速减弱 ${formatPp(value)}`;
  if (value <= -3) return `需求减弱 ${formatPp(value)}`;
  return `基本稳定 ${formatPp(value)}`;
}

function detailKey(item) {
  return item && `${item.name || item.standardPositionName}|${item.startYear}|${item.endYear}`;
}

function inferStages(startYear, endYear) {
  // 2026 年按原始 create_at 日期拆分上下半年，不能把两个时间段合并。
  return evolutionStages;
}

function stageIndexForYear(year, isEnd = false) {
  const value = Number(year);
  if (!Number.isFinite(value) || value <= 2024) return 0;
  if (value === 2025) return 1;
  if (value === 20261 || value === 2026) return 2;
  return 3;
}

function visibleStageIndexes(status, startStage, endStage, stageAvailability = []) {
  let indexes;
  if (status === 'added') indexes = [endStage];
  else if (status === 'removed') indexes = startStage === endStage ? [startStage] : [startStage, endStage];
  else indexes = startStage === endStage ? [startStage] : [startStage, endStage];
  return indexes.filter((index) => stageAvailability[index] !== false);
}

function numericValue(value) {
  const number = Number(value);
  return Number.isFinite(number) ? number : 0;
}

function hasSkillEvidence(skill) {
  return numericValue(skill.startDemandRate) > 0
    || numericValue(skill.endDemandRate) > 0
    || numericValue(skill.startLevel) > 0
    || numericValue(skill.endLevel) > 0;
}

function normalizeSkillDetails(details) {
  const merged = new Map();
  (Array.isArray(details) ? details : []).forEach((skill) => {
    if (!skill || !String(skill.skillName || '').trim() || !hasSkillEvidence(skill)) return;
    const name = String(skill.skillName).trim().replace(/\s+/g, ' ');
    const key = name.toLocaleLowerCase();
    if (!merged.has(key)) merged.set(key, { skillName: name, transitions: [] });
    merged.get(key).transitions.push({ ...skill, skillName: name });
  });
  return Array.from(merged.values()).map((group) => {
    const transitions = group.transitions.sort((a, b) => (
      numericValue(a.endYear) - numericValue(b.endYear)
      || numericValue(a.startYear) - numericValue(b.startYear)
    ));
    const latest = transitions[transitions.length - 1];
    return { ...latest, skillName: group.skillName, transitions };
  });
}

function normalizeYearOverview(items) {
  const source = Array.isArray(items) ? items : [];
  const before2024 = source
    .filter((item) => Number(item.year) <= 2024)
    .reduce((total, item) => total + (Number(item.sampleCount) || 0), 0);
  const byYear = (year) => source
    .filter((item) => Number(item.year) === year)
    .reduce((total, item) => total + (Number(item.sampleCount) || 0), 0);
  return [
    { year: '2024', sampleCount: before2024 },
    { year: '2025', sampleCount: byYear(2025) },
    { year: '2026上半年', sampleCount: byYear(20261) },
    { year: '2026下半年', sampleCount: byYear(20262) + byYear(2026) },
  ];
}

function inferLevelsFromDetail(detail, stageCount, stageAvailability) {
  const levels = new Array(stageCount).fill('none');
  const knownStages = new Array(stageCount).fill(false);
  const stageStatuses = new Array(stageCount).fill('retained');
  const status = visualGroupToStatus(detail.visualGroup);
  const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(detail.startYear));
  const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(detail.endYear, true)));
  const visibleStages = visibleStageIndexes(status, rawStartStage, rawEndStage, stageAvailability);
  // 招聘数据经常只有需求率、没有显式能力等级；有需求率时不能显示成“无”。
  const startVal = detail.startLevel == null
    ? (numericValue(detail.startDemandRate) > 0 ? 1 : 0)
    : numericValue(detail.startLevel);
  const endVal = detail.endLevel == null
    ? (numericValue(detail.endDemandRate) > 0 ? 1 : 0)
    : numericValue(detail.endLevel);
  visibleStages.forEach((i) => {
    const ratio = rawEndStage === rawStartStage ? 1 : (i - rawStartStage) / (rawEndStage - rawStartStage);
    const mix = status === 'added'
      ? endVal
      : (status === 'removed' ? (i === rawStartStage ? startVal : 0) : startVal + (endVal - startVal) * ratio);
    levels[i] = VALUE_TO_LEVEL[Math.min(2, Math.round(mix / 2))] || 'general';
    knownStages[i] = true;
    stageStatuses[i] = i === rawEndStage ? status : 'retained';
  });
  return { levels, knownStages, stageStatuses };
}

function buildSkillTimeline(skill, stageCount, stageAvailability) {
  const levels = new Array(stageCount).fill('none');
  const knownStages = new Array(stageCount).fill(false);
  const stageStatuses = new Array(stageCount).fill('retained');
  const transitions = Array.isArray(skill.transitions) && skill.transitions.length
    ? skill.transitions
    : [skill];
  transitions.forEach((detail) => {
    const timeline = inferLevelsFromDetail(detail, stageCount, stageAvailability);
    timeline.knownStages.forEach((known, index) => {
      if (!known) return;
      levels[index] = timeline.levels[index];
      knownStages[index] = true;
      stageStatuses[index] = timeline.stageStatuses[index];
    });
  });
  return { levels, knownStages, stageStatuses };
}

export function buildJobsFromBackend(jobOptions, detailMap) {
  if (!jobOptions || jobOptions.length === 0) return [];

  const normalizedDetails = Array.isArray(detailMap)
    ? detailMap.reduce((map, detail) => {
      if (detail && detail.name) {
        map[detail.name] = detail;
        map[detailKey(detail)] = detail;
      }
      return map;
    }, {})
    : (detailMap || {});

  return jobOptions.map((job) => {
    const detail = normalizedDetails[detailKey(job)]
      || normalizedDetails[job.name]
      || normalizedDetails[job.standardPositionName]
      || { skillDetails: [], categoryEvolution: [] };
    const skills = normalizeSkillDetails(detail.skillDetails);
    const stages = inferStages(job.startYear, job.endYear);
    const stageCount = stages.length;
    const yearOverview = normalizeYearOverview(detail.yearOverview);
    const stageAvailability = yearOverview.map((item) => numericValue(item.sampleCount) > 0);
    const displaySummary = job.summary ? {
      ...job.summary,
      totalSkillCount: skills.length,
      addedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'added').length,
      enhancedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'upgraded').length,
      weakenedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'removed').length,
    } : job.summary;

    const rows = skills.map((s, idx) => {
      const timeline = buildSkillTimeline(s, stageCount, stageAvailability);
      const levels = timeline.levels;
      const status = visualGroupToStatus(s.visualGroup);
      const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(s.startYear || job.startYear));
      const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(s.endYear || job.endYear, true)));
      const firstSeenStage = status === 'added' ? rawEndStage : rawStartStage;
      const reason = evolutionTypeToReason(s.skillName, s.evolutionType, s.demandChangeDisplay);
      return {
        id: `${job.id}-${idx + 1}`,
        jobName: job.name,
        name: s.skillName,
        category: s.skillCategory,
        levels,
        knownStages: timeline.knownStages,
        stageStatuses: timeline.stageStatuses,
        levelLabels: levels.map((lv) => ({ none: '无', general: '一般', core: '核心' }[lv])),
        status,
        firstSeen: stages[firstSeenStage] || stages[0],
        previous: s.startLevelName || '—',
        next: s.endLevelName || '持续保留',
        reason,
        jd: `要求：${s.endLevelName || '掌握'} ${s.skillName}，相关需求率 ${formatRate(s.endDemandRate)}。`,
        trend: `需求变化 ${s.demandChangeDisplay || '±0pp'}`,
        evidence: `基于 ${job.endJobPostingCount || job.sampleCount || ''} 条 ${job.endYear || ''} 招聘样本分析。`,
        demandChangePp: s.demandChangePp,
        levelChange: s.levelChange,
      };
    });

    const jobPrefix = job.id;
    const nodeId = (sIdx, sStage) => `${jobPrefix}-n-${sIdx}-${sStage}`;
    const nodes = [];
    const edges = [];
    const rowGap = 88;

    // 使用所有技能构建图谱，与能力矩阵保持一致
    const graphSkills = skills.slice().sort((a, b) => (a.graphRank || 999) - (b.graphRank || 999));

    graphSkills.forEach((s, sIdx) => {
      const skillRowIndex = rows.findIndex((r) => r.name === s.skillName);
      const row = rows[skillRowIndex];
      if (!row) return;
      const y = 92 + sIdx * rowGap;
      const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(s.startYear || job.startYear));
      const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(s.endYear || job.endYear, true)));
      const visibleStages = row.knownStages
        .map((known, stageIndex) => (known ? stageIndex : -1))
        .filter((stageIndex) => stageIndex >= 0);
      let prevNodeId = null;
      visibleStages.forEach((stage) => {
        let label = s.skillName;
        const nodeStatus = row.stageStatuses[stage] || 'retained';
        if (nodeStatus === 'removed' && stage === rawEndStage) {
          label = `${s.skillName}（淘汰）`;
        } else if (stage === rawEndStage) {
          if (s.endLevelName && s.startLevelName !== s.endLevelName) {
            label = `${s.skillName} (${s.endLevelName})`;
          }
        }
        const nid = nodeId(sIdx, stage);
        nodes.push({ id: nid, skillIndex: skillRowIndex >= 0 ? skillRowIndex : sIdx, stage, label, status: nodeStatus, x: 125 + stage * 250, y });
        if (prevNodeId) edges.push({ id: `${prevNodeId}-${nid}`, from: prevNodeId, to: nid, status: nodeStatus });
        prevNodeId = nid;
      });
    });

    const calculatedTrend = summaryTrend(job.summary);
    return {
      id: job.id,
      name: job.name,
      category: job.category || '',
      trend: calculatedTrend === '暂无趋势数据'
        ? (job.trend || job.summary?.overallTrend || calculatedTrend)
        : calculatedTrend,
      sampleCount: job.sampleCount || '—',
      startJobPostingCount: job.startJobPostingCount,
      endJobPostingCount: job.endJobPostingCount,
      evolutionConfidence: job.evolutionConfidence,
      evolutionScope: job.evolutionScope,
      updatedAt: job.updatedAt || new Date().toISOString().slice(0, 10),
      startYear: job.startYear,
      endYear: job.endYear,
      stages,
      rows,
      nodes,
      edges,
      summary: displaySummary,
      categoryEvolution: detail.categoryEvolution || [],
      yearOverview,
      stageAvailability,
      stageEvolutionAvailability: yearOverview.map((item) => numericValue(item.sampleCount) >= 5),
    };
  });
}

export function getEvolutionStages(dynamicStages) {
  return dynamicStages && dynamicStages.length > 0 ? dynamicStages : evolutionStages;
}

export { evolutionStatus };
