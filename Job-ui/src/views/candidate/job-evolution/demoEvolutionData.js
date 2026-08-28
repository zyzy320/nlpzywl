import { evolutionStages } from '@/data/positionEvolution';

const LEVEL_LABELS = {
  none: '—',
  general: '了解',
  core: '熟练',
};

function rate(value) {
  return value == null ? '—' : `${Number(value).toFixed(1)}%`;
}

function changeLabel(value) {
  if (value == null) return '—';
  const number = Number(value);
  return `${number > 0 ? '+' : ''}${number.toFixed(1)}pp`;
}

function judgement(status) {
  return { retained: '保留', upgraded: '能力升级', added: '新增', removed: '弱化 / 淘汰' }[status] || '保留';
}

function visibleBounds(status, startStage, endStage) {
  return { startStage, endStage };
}

function normalizeStageIndex(value) {
  const stage = Number.isFinite(Number(value)) ? Number(value) : 0;
  return Math.max(0, Math.min(evolutionStages.length - 1, stage));
}

function normalizeDemoLevels(levels) {
  const source = Array.isArray(levels) && levels.length > 0 ? levels : ['general'];
  if (source.length === evolutionStages.length) return source.slice();
  if (source.length > evolutionStages.length) {
    return source.slice(0, evolutionStages.length - 1).concat(source[source.length - 1]);
  }
  return source.concat(new Array(evolutionStages.length - source.length).fill(source[source.length - 1]));
}

function normalizeDemoYearOverview(items) {
  const source = Array.isArray(items) ? items : [];
  if (source.length === 4 && evolutionStages.length === 3) {
    return [source[0], source[1], source[3]];
  }
  return evolutionStages.map((_stage, index) => source[index] || 0);
}

function makeDemoJob(config) {
  const rows = config.skills.map((skill, index) => {
    const startStage = normalizeStageIndex(skill.startStage ?? 0);
    const endStage = normalizeStageIndex(skill.endStage ?? evolutionStages.length - 1);
    const bounds = visibleBounds(skill.status, startStage, endStage);
    const levels = normalizeDemoLevels(skill.levels || ['general', 'general', 'core', 'core']);
    if (skill.status === 'removed') levels[endStage] = 'none';
    return {
      id: `${config.id}-row-${index + 1}`,
      jobName: config.name,
      name: skill.name,
      category: skill.category,
      levels,
      knownStages: evolutionStages.map((_stage, stageIndex) => stageIndex >= bounds.startStage && stageIndex <= bounds.endStage),
      levelLabels: levels.map((level) => LEVEL_LABELS[level] || '—'),
      status: skill.status,
      firstSeen: evolutionStages[bounds.startStage],
      previous: skill.previous || '—',
      next: skill.next || '持续保留',
      reason: skill.reason,
      jd: skill.jd || `负责${config.name}相关工作，要求具备${skill.name}能力，并能在真实业务场景中完成落地。`,
      trend: `需求变化 ${changeLabel(skill.change)}`,
      evidence: `基于 ${config.name} 2024—2026 年 ${config.sampleCount} 条模拟招聘样本的时间序列分析。`,
      demandChangePp: skill.change,
      levelChange: skill.levelChange ?? 0,
    };
  });

  const nodes = [];
  const edges = [];
  const nodeId = (skillIndex, stageIndex) => `${config.id}-node-${skillIndex}-${stageIndex}`;
  // 演示数据与数据库数据使用同一套紧凑布局，避免演示岗位仍然保留旧的大行距。
  const nodeRowGap = 50;
  const nodeStartY = 32;
  config.skills.forEach((skill, skillIndex) => {
    const rawStartStage = normalizeStageIndex(skill.startStage ?? 0);
    const rawEndStage = normalizeStageIndex(skill.endStage ?? evolutionStages.length - 1);
    const { startStage, endStage } = visibleBounds(skill.status, rawStartStage, rawEndStage);
    let previousNode = null;
    for (let stage = startStage; stage <= endStage; stage += 1) {
      let nodeStatus = 'retained';
      if (skill.status === 'added' && stage === startStage) nodeStatus = 'added';
      if (skill.status === 'upgraded' && stage === endStage) nodeStatus = 'upgraded';
      if (skill.status === 'removed' && stage === endStage) nodeStatus = 'removed';
      const label = skill.status === 'removed' && stage === endStage
        ? `${skill.name}（淘汰）`
        : (stage === endStage && skill.endLabel ? `${skill.name} (${skill.endLabel})` : skill.name);
      const id = nodeId(skillIndex, stage);
      nodes.push({
        id,
        skillIndex,
        stage,
        label,
        status: nodeStatus,
        x: 125 + stage * 250,
        y: nodeStartY + skillIndex * nodeRowGap,
      });
      if (previousNode) edges.push({ id: `${previousNode}-${id}`, from: previousNode, to: id, status: nodeStatus });
      previousNode = id;
    }
  });

  const demandMatrix = config.skills
    .slice()
    .sort((a, b) => (b.importance || 0) - (a.importance || 0))
    .slice(0, 12)
    .map((skill) => {
      const rawStartStage = normalizeStageIndex(skill.startStage ?? 0);
      const rawEndStage = normalizeStageIndex(skill.endStage ?? evolutionStages.length - 1);
      const { startStage, endStage } = visibleBounds(skill.status, rawStartStage, rawEndStage);
      const values = evolutionStages.map((_stage, stageIndex) => {
        if (stageIndex < startStage || stageIndex > endStage) return '—';
        if (skill.status === 'added') return rate(skill.endDemand);
        return rate(stageIndex === startStage ? skill.startDemand : skill.endDemand);
      });
      return {
        skill: skill.name,
        year2024: rate(skill.startDemand),
        year2025: rate(skill.endDemand),
        2024: rate(skill.startDemand),
        2026: rate(skill.endDemand),
        change: changeLabel(skill.change),
        intensity: `${skill.levelChange > 0 ? '+' : ''}${(skill.levelChange || 0).toFixed(1)}`,
        judge: judgement(skill.status),
        values,
      };
    });

  return {
    id: config.id,
    name: config.name,
    standardPositionName: config.name,
    category: config.category,
    trend: config.trend,
    sampleCount: String(config.sampleCount),
    updatedAt: '2026-08-19',
    startYear: 2024,
    endYear: 2026,
    stages: evolutionStages,
    rows,
    nodes,
    edges,
    demandMatrix,
    summary: {
      totalSkillCount: rows.length,
      addedSkillCount: rows.filter((row) => row.status === 'added').length,
      enhancedSkillCount: rows.filter((row) => row.status === 'upgraded').length,
      weakenedSkillCount: rows.filter((row) => row.status === 'removed').length,
      avgDemandChange: config.averageChange,
    },
    categoryEvolution: [],
    yearOverview: normalizeDemoYearOverview(config.yearOverview).map((sampleCount, index) => ({ year: evolutionStages[index], sampleCount })),
    stageAvailability: evolutionStages.map(() => true),
    isDemo: true,
  };
}

export function createDemoEvolutionJobs() {
  return [
    makeDemoJob({
      id: 'demo-ai-application-engineer',
      name: 'AI应用工程师',
      category: '人工智能 / 软件开发',
      sampleCount: 268,
      averageChange: 8.6,
      trend: '需求增强 +8.6pp',
      yearOverview: [186, 228, 252, 268],
      skills: [
        { name: 'Python', category: '开发语言', status: 'retained', startDemand: 72, endDemand: 78, change: 6.0, importance: 98, levels: ['general', 'general', 'core', 'core'], reason: '作为AI应用服务的基础开发语言，需求保持稳定并持续向生产化交付延伸。' },
        { name: 'API设计', category: '工程能力', status: 'retained', startDemand: 54, endDemand: 63, change: 9.0, importance: 91, levels: ['general', 'general', 'core', 'core'], reason: '模型能力需要通过稳定的接口服务接入业务系统，接口设计的重要性持续提升。' },
        { name: 'RAG / 向量检索', category: 'AI应用', status: 'upgraded', startDemand: 18, endDemand: 66, change: 48.0, levelChange: 0.8, importance: 96, endLabel: '企业知识库', reason: '企业应用从单轮问答转向可追溯的知识增强，检索质量成为交付效果的关键。' },
        { name: 'Prompt工程', category: 'AI应用', status: 'upgraded', startDemand: 22, endDemand: 57, change: 35.0, levelChange: 0.6, importance: 86, endLabel: '结构化提示', reason: '提示词开始从个人技巧转向可复用、可评测的工程资产。' },
        { name: 'Agent工作流', category: '智能体', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 49, change: 49.0, levelChange: 0.9, importance: 94, levels: ['none', 'none', 'general', 'core'], reason: '多步骤任务编排成为AI应用落地的新入口，岗位开始要求具备智能体工作流设计能力。' },
        { name: '模型评测', category: 'AI治理', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 36, change: 36.0, levelChange: 0.7, importance: 76, levels: ['none', 'none', 'general', 'core'], reason: '生成式AI上线后需要持续评估准确性、安全性和稳定性，评测能力逐步进入岗位要求。' },
        { name: '传统脚本维护', category: '基础开发', status: 'removed', startStage: 0, endStage: 1, startDemand: 42, endDemand: 16, change: -26.0, levelChange: -0.5, importance: 42, levels: ['general', 'general', 'none', 'none'], reason: '重复性脚本维护逐渐被平台化工具和自动化流程替代，独立需求明显下降。' },
      ],
    }),
    makeDemoJob({
      id: 'demo-data-product-manager',
      name: '数据产品经理',
      category: '产品 / 数据分析',
      sampleCount: 194,
      averageChange: 6.2,
      trend: '需求增强 +6.2pp',
      yearOverview: [142, 166, 181, 194],
      skills: [
        { name: '需求分析', category: '产品能力', status: 'retained', startDemand: 76, endDemand: 81, change: 5.0, importance: 99, levels: ['general', 'general', 'core', 'core'], reason: '复杂数据项目仍然依赖清晰的业务目标和需求拆解，需求分析始终是岗位核心能力。' },
        { name: 'SQL', category: '数据能力', status: 'retained', startDemand: 63, endDemand: 69, change: 6.0, importance: 94, levels: ['general', 'general', 'core', 'core'], reason: '数据产品经理需要能够独立验证口径、定位问题并与分析工程团队高效协作。' },
        { name: '指标体系设计', category: '数据产品', status: 'upgraded', startDemand: 39, endDemand: 67, change: 28.0, levelChange: 0.6, importance: 92, endLabel: '经营指标体系', reason: '企业从单点报表建设转向指标资产治理，指标口径和数据血缘成为交付重点。' },
        { name: '实验设计', category: '增长分析', status: 'upgraded', startDemand: 21, endDemand: 48, change: 27.0, levelChange: 0.5, importance: 73, reason: '产品决策逐渐从经验判断转向可验证的实验和因果分析。' },
        { name: '数据治理', category: '数据管理', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 43, change: 43.0, levelChange: 0.8, importance: 88, levels: ['none', 'none', 'general', 'core'], reason: '数据合规和可信使用要求提高，数据产品岗位开始承担更多治理协同职责。' },
        { name: 'AI产品设计', category: '智能产品', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 38, change: 38.0, levelChange: 0.7, importance: 86, levels: ['none', 'none', 'general', 'core'], reason: '自然语言交互、智能推荐和Copilot能力正在成为数据产品的新型交互范式。' },
        { name: '手工报表制作', category: '传统交付', status: 'removed', startStage: 0, endStage: 1, startDemand: 37, endDemand: 11, change: -26.0, levelChange: -0.5, importance: 39, levels: ['general', 'general', 'none', 'none'], reason: '标准化报表逐步由BI平台自动生成，岗位价值转向分析洞察和业务决策支持。' },
      ],
    }),
    makeDemoJob({
      id: 'demo-cloud-platform-engineer',
      name: '云原生平台工程师',
      category: '云计算 / 基础设施',
      sampleCount: 156,
      averageChange: 7.4,
      trend: '需求增强 +7.4pp',
      yearOverview: [98, 127, 145, 156],
      skills: [
        { name: 'Linux', category: '基础设施', status: 'retained', startDemand: 82, endDemand: 84, change: 2.0, importance: 99, levels: ['general', 'general', 'core', 'core'], reason: '云原生平台仍然建立在稳定的操作系统和资源管理能力之上，基础要求保持不变。' },
        { name: '容器化 / Docker', category: '云原生', status: 'upgraded', startDemand: 54, endDemand: 76, change: 22.0, levelChange: 0.5, importance: 95, endLabel: '镜像与运行时治理', reason: '容器从部署工具演变为平台标准，镜像安全和运行时治理要求更高。' },
        { name: 'Kubernetes', category: '云原生', status: 'upgraded', startStage: 1, endStage: 3, startDemand: 28, endDemand: 72, change: 44.0, levelChange: 0.8, importance: 98, endLabel: '集群平台', reason: '企业应用部署全面向容器编排迁移，集群稳定性和资源调度能力成为核心门槛。' },
        { name: 'CI/CD', category: '交付工程', status: 'retained', startDemand: 47, endDemand: 61, change: 14.0, importance: 89, levels: ['general', 'general', 'core', 'core'], reason: '持续集成和持续交付仍是平台工程提高研发交付效率的基本能力。' },
        { name: '可观测性', category: '平台稳定性', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 52, change: 52.0, levelChange: 0.9, importance: 93, levels: ['none', 'none', 'general', 'core'], reason: '微服务规模扩大后，日志、指标、链路追踪和故障定位开始成为平台必备能力。' },
        { name: '服务网格', category: '云原生', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 34, change: 34.0, levelChange: 0.6, importance: 71, levels: ['none', 'none', 'general', 'core'], reason: '多集群和跨环境通信复杂度提升，服务治理能力逐步下沉到平台层。' },
        { name: '传统虚拟机运维', category: '传统运维', status: 'removed', startStage: 0, endStage: 1, startDemand: 58, endDemand: 24, change: -34.0, levelChange: -0.6, importance: 45, levels: ['general', 'general', 'none', 'none'], reason: '单纯虚拟机运维逐步被云平台和自动化编排替代，岗位要求转向平台化建设。' },
      ],
    }),
    makeDemoJob({
      id: 'demo-llm-application-engineer',
      name: '大模型应用开发工程师',
      category: '生成式 AI / 软件开发',
      sampleCount: 231,
      averageChange: 10.8,
      trend: '快速增强 +10.8pp',
      yearOverview: [116, 174, 212, 231],
      skills: [
        { name: 'Python', category: '开发语言', status: 'retained', startDemand: 76, endDemand: 86, change: 10.0, importance: 99, levels: ['general', 'general', 'core', 'core'], reason: '大模型应用仍以Python作为主力开发语言，岗位要求从脚本开发扩展到高并发服务化。' },
        { name: 'LangChain / LlamaIndex', category: '应用框架', status: 'upgraded', startStage: 1, endStage: 3, startDemand: 12, endDemand: 61, change: 49.0, levelChange: 0.9, importance: 94, endLabel: '生产级编排', reason: '模型调用开始从简单封装转向可观测、可维护的应用编排框架。' },
        { name: 'RAG知识库', category: '知识增强', status: 'upgraded', startDemand: 19, endDemand: 73, change: 54.0, levelChange: 0.9, importance: 98, endLabel: '混合检索', reason: '企业知识问答对召回质量、权限隔离和引用溯源提出更高要求。' },
        { name: 'Prompt工程', category: '模型交互', status: 'retained', startDemand: 28, endDemand: 64, change: 36.0, importance: 91, levels: ['general', 'general', 'core', 'core'], reason: '提示设计仍是应用效果调优的基础，但逐步与评测、版本管理结合。' },
        { name: 'Agent开发', category: '智能体', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 58, change: 58.0, levelChange: 1.0, importance: 97, levels: ['none', 'none', 'general', 'core'], reason: '岗位开始从“调用模型”升级为设计能够规划、调用工具并闭环执行的智能体。' },
        { name: '模型评测与安全', category: 'AI治理', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 45, change: 45.0, levelChange: 0.8, importance: 88, levels: ['none', 'none', 'general', 'core'], reason: '生产环境需要对幻觉、越权、敏感内容和输出一致性建立可量化的评测体系。' },
        { name: '传统模板开发', category: '传统开发', status: 'removed', startStage: 0, endStage: 1, startDemand: 36, endDemand: 13, change: -23.0, levelChange: -0.4, importance: 38, levels: ['general', 'general', 'none', 'none'], reason: '重复性页面和模板开发逐渐由智能代码工具辅助完成，独立岗位需求下降。' },
      ],
    }),
    makeDemoJob({
      id: 'demo-generative-ai-product-manager',
      name: '生成式AI产品经理',
      category: '生成式 AI / 产品设计',
      sampleCount: 173,
      averageChange: 9.1,
      trend: '需求增强 +9.1pp',
      yearOverview: [89, 124, 158, 173],
      skills: [
        { name: '用户需求分析', category: '产品能力', status: 'retained', startDemand: 74, endDemand: 79, change: 5.0, importance: 98, levels: ['general', 'general', 'core', 'core'], reason: 'AI产品仍然需要从真实业务问题出发，避免为了使用模型而使用模型。' },
        { name: 'AI产品设计', category: '智能交互', status: 'upgraded', startStage: 1, endStage: 3, startDemand: 14, endDemand: 68, change: 54.0, levelChange: 0.9, importance: 99, endLabel: '人机协同设计', reason: '产品经理需要设计模型能力、用户控制权和人工兜底之间的完整交互闭环。' },
        { name: 'Prompt设计', category: '模型应用', status: 'upgraded', startStage: 1, endStage: 3, startDemand: 9, endDemand: 55, change: 46.0, levelChange: 0.7, importance: 87, reason: '提示词从原型阶段技巧演变为可测试、可维护的产品配置。' },
        { name: '数据标注与评测', category: 'AI质量', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 48, change: 48.0, levelChange: 0.8, importance: 92, levels: ['none', 'none', 'general', 'core'], reason: 'AI产品上线后需要通过数据集、人工反馈和自动评测持续改进效果。' },
        { name: 'AI安全与合规', category: 'AI治理', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 42, change: 42.0, levelChange: 0.8, importance: 90, levels: ['none', 'none', 'general', 'core'], reason: '隐私保护、内容安全和模型使用边界逐步成为AI产品设计的必选项。' },
        { name: 'A/B实验', category: '增长分析', status: 'upgraded', startDemand: 23, endDemand: 39, change: 16.0, levelChange: 0.4, importance: 69, reason: 'AI功能效果具有不确定性，产品决策越来越依赖分层实验和长期指标观察。' },
        { name: '传统需求文档交付', category: '传统产品流程', status: 'removed', startStage: 0, endStage: 1, startDemand: 41, endDemand: 17, change: -24.0, levelChange: -0.4, importance: 36, levels: ['general', 'general', 'none', 'none'], reason: 'AI产品更强调快速原型、在线评测和持续迭代，单次文档交付的价值下降。' },
      ],
    }),
    makeDemoJob({
      id: 'demo-ai-solution-architect',
      name: 'AI解决方案架构师',
      category: '人工智能 / 企业架构',
      sampleCount: 128,
      averageChange: 11.6,
      trend: '快速增强 +11.6pp',
      yearOverview: [58, 87, 116, 128],
      skills: [
        { name: '云架构设计', category: '企业架构', status: 'retained', startDemand: 69, endDemand: 76, change: 7.0, importance: 96, levels: ['general', 'general', 'core', 'core'], reason: 'AI系统对算力、数据、模型服务和业务系统的整体架构能力要求更高。' },
        { name: '模型选型与部署', category: '模型工程', status: 'upgraded', startStage: 1, endStage: 3, startDemand: 13, endDemand: 63, change: 50.0, levelChange: 0.9, importance: 98, endLabel: '多模型路由', reason: '企业需要在成本、时延、效果和数据安全之间做出可解释的模型架构决策。' },
        { name: 'MLOps / LLMOps', category: '工程体系', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 54, change: 54.0, levelChange: 0.9, importance: 95, levels: ['none', 'none', 'general', 'core'], reason: '模型从实验走向生产后，版本、评测、发布和监控需要形成标准化流水线。' },
        { name: '多模态应用', category: '生成式 AI', status: 'added', startStage: 2, endStage: 3, startDemand: 0, endDemand: 39, change: 39.0, levelChange: 0.7, importance: 82, levels: ['none', 'none', 'general', 'core'], reason: '文本、图像、语音和视频能力开始组合进企业流程，解决方案需要具备跨模态设计能力。' },
        { name: 'Agent编排', category: '智能体架构', status: 'upgraded', startStage: 2, endStage: 3, startDemand: 0, endDemand: 47, change: 47.0, levelChange: 0.8, importance: 93, endLabel: '企业级智能体', reason: '复杂业务开始由多个专用智能体协作完成，系统边界和权限设计成为架构重点。' },
        { name: '数据安全与权限', category: 'AI治理', status: 'retained', startDemand: 35, endDemand: 58, change: 23.0, importance: 89, levels: ['general', 'general', 'core', 'core'], reason: '企业级AI应用必须保证数据隔离、访问审计和敏感信息不被模型越权使用。' },
        { name: '单体应用改造', category: '传统架构', status: 'removed', startStage: 0, endStage: 1, startDemand: 31, endDemand: 14, change: -17.0, levelChange: -0.3, importance: 34, levels: ['general', 'general', 'none', 'none'], reason: '解决方案重点从局部系统改造转向面向模型、数据和业务流程的整体智能化升级。' },
      ],
    }),
  ];
}
