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
  // 统一使用产品时间轴：2024、2025、2026 上半年、2026 下半年。
  // 2024 年以前的数据在适配时归入 2024，不再把数据库的年度区间直接当作展示列。
  return evolutionStages;
}

function stageIndexForYear(year, isEnd = false) {
  const value = Number(year);
  if (!Number.isFinite(value) || value <= 2024) return 0;
  if (value === 2025) return 1;
  return isEnd ? 3 : 2;
}

function visibleStageIndexes(status, startStage, endStage) {
  if (status === 'added') return [endStage];
  if (status === 'removed') return startStage === endStage ? [startStage] : [startStage, endStage];
  return Array.from({ length: endStage - startStage + 1 }, (_item, index) => startStage + index);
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
    const current = merged.get(key);
    if (!current || numericValue(skill.graphImportance) > numericValue(current.graphImportance)) {
      merged.set(key, { ...skill, skillName: name });
    }
  });
  return Array.from(merged.values());
}

function normalizeYearOverview(items) {
  const source = Array.isArray(items) ? items : [];
  const before2024 = source
    .filter((item) => Number(item.year) <= 2024)
    .reduce((total, item) => total + (Number(item.sampleCount) || 0), 0);
  const byYear = (year) => source
    .filter((item) => Number(item.year) === year)
    .reduce((total, item) => total + (Number(item.sampleCount) || 0), 0);
  const sample2026 = byYear(2026);
  return [
    { year: '2024', sampleCount: before2024 },
    { year: '2025', sampleCount: byYear(2025) },
    // 原始数据按年度统计，未细分 2026 上下半年；两个展示阶段使用同一年度口径。
    { year: '2026上半年', sampleCount: sample2026 },
    { year: '2026下半年', sampleCount: sample2026 },
  ];
}

function inferLevelsFromDetail(detail, stageCount) {
  const levels = new Array(stageCount).fill('none');
  const status = visualGroupToStatus(detail.visualGroup);
  const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(detail.startYear));
  const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(detail.endYear, true)));
  const visibleStages = visibleStageIndexes(status, rawStartStage, rawEndStage);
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
  });
  return levels;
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
    const displaySummary = job.summary ? {
      ...job.summary,
      totalSkillCount: skills.length,
      addedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'added').length,
      enhancedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'upgraded').length,
      weakenedSkillCount: skills.filter((skill) => visualGroupToStatus(skill.visualGroup) === 'removed').length,
    } : job.summary;

    const defaultShowSkills = skills.filter((s) => s.defaultGraphShow).sort((a, b) => (a.graphRank || 999) - (b.graphRank || 999)).slice(0, 10);
    const graphSkills = defaultShowSkills.length > 0 ? defaultShowSkills : skills.slice(0, 10);

    const rows = skills.map((s, idx) => {
      const levels = inferLevelsFromDetail(s, stageCount);
      const status = visualGroupToStatus(s.visualGroup);
      const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(s.startYear || job.startYear));
      const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(s.endYear || job.endYear, true)));
      const visibleStages = visibleStageIndexes(status, rawStartStage, rawEndStage);
      const firstSeenStage = status === 'added' ? rawEndStage : rawStartStage;
      const reason = evolutionTypeToReason(s.skillName, s.evolutionType, s.demandChangeDisplay);
      return {
        id: `${job.id}-${idx + 1}`,
        jobName: job.name,
        name: s.skillName,
        category: s.skillCategory,
        levels,
        knownStages: stages.map((_stage, stageIndex) => visibleStages.includes(stageIndex)),
        levelLabels: levels.map((lv) => ({ none: '无', general: '一般', core: '核心' }[lv])),
        status,
        firstSeen: stages[firstSeenStage] || stages[0],
        previous: s.startLevelName || '—',
        next: s.endLevelName || '持续保留',
        reason,
        jd: `要求：${s.endLevelName || '掌握'} ${s.skillName}，相关需求率 ${formatRate(s.endDemandRate)}。`,
        trend: `需求变化 ${s.demandChangeDisplay || '±0pp'}`,
        evidence: `基于 ${job.sampleCount || ''} 条 ${job.endYear || ''} 招聘样本分析。`,
        demandChangePp: s.demandChangePp,
        levelChange: s.levelChange,
      };
    });

    const jobPrefix = job.id;
    const nodeId = (sIdx, sStage) => `${jobPrefix}-n-${sIdx}-${sStage}`;
    const nodes = [];
    const edges = [];
    const rowGap = 88;

    graphSkills.forEach((s, sIdx) => {
      const skillRowIndex = rows.findIndex((r) => r.name === s.skillName);
      const y = 92 + sIdx * rowGap;
      const status = visualGroupToStatus(s.visualGroup);
      const rawStartStage = Math.min(stageCount - 1, stageIndexForYear(s.startYear || job.startYear));
      const rawEndStage = Math.max(rawStartStage, Math.min(stageCount - 1, stageIndexForYear(s.endYear || job.endYear, true)));
      const visibleStages = visibleStageIndexes(status, rawStartStage, rawEndStage);
      let prevNodeId = null;
      visibleStages.forEach((stage) => {
        let label = s.skillName;
        let nodeStatus = 'retained';
        if (status === 'added') nodeStatus = 'added';
        if (status === 'upgraded' && stage === rawEndStage) nodeStatus = 'upgraded';
        if (status === 'removed' && stage === rawEndStage) nodeStatus = 'removed';
        if (status === 'removed' && stage === rawEndStage) {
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

    const demandMatrix = skills
      .slice()
      .sort((a, b) => (b.graphImportance || 0) - (a.graphImportance || 0))
      .slice(0, 12)
      .map((s) => {
        const startYearKey = job.startYear != null ? String(job.startYear) : 'year2024';
        const endYearKey = job.endYear != null ? String(job.endYear) : 'year2025';
        const status = visualGroupToStatus(s.visualGroup);
        const rawStartStage = Math.min(evolutionStages.length - 1, stageIndexForYear(s.startYear || job.startYear));
        const rawEndStage = Math.max(rawStartStage, Math.min(evolutionStages.length - 1, stageIndexForYear(s.endYear || job.endYear, true)));
        const visibleStages = visibleStageIndexes(status, rawStartStage, rawEndStage);
        const values = evolutionStages.map((_stage, stageIndex) => {
          if (!visibleStages.includes(stageIndex)) return '—';
          if (status === 'added') return formatRate(s.endDemandRate);
          return formatRate(stageIndex === rawStartStage ? s.startDemandRate : s.endDemandRate);
        });
        return {
          skill: s.skillName,
          year2024: formatRate(s.startDemandRate),
          year2025: formatRate(s.endDemandRate),
          [startYearKey]: formatRate(s.startDemandRate),
          [endYearKey]: formatRate(s.endDemandRate),
          change: s.demandChangeDisplay || formatPp(s.demandChangePp),
          intensity: formatIntensity(s.levelChange),
          judge: judgeLabel(s.demandChangePp, s.levelChange),
          values,
        };
      });

    const yearOverview = normalizeYearOverview(detail.yearOverview);
    return {
      id: job.id,
      name: job.name,
      category: job.category || '',
      trend: job.trend || job.summary?.overallTrend || summaryTrend(job.summary),
      sampleCount: job.sampleCount || '—',
      updatedAt: job.updatedAt || new Date().toISOString().slice(0, 10),
      startYear: job.startYear,
      endYear: job.endYear,
      stages,
      rows,
      nodes,
      edges,
      demandMatrix,
      summary: displaySummary,
      categoryEvolution: detail.categoryEvolution || [],
      yearOverview,
      stageAvailability: yearOverview.map((item) => numericValue(item.sampleCount) > 0),
    };
  });
}

export function getEvolutionStages(dynamicStages) {
  return dynamicStages && dynamicStages.length > 0 ? dynamicStages : evolutionStages;
}

export { evolutionStatus };
