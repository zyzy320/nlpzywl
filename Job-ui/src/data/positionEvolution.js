export const evolutionStages = ['2024', '2025', '2026上半年', '2026下半年'];

const levelLabels = { none: '无', general: '一般', core: '核心' };

function makeRows(jobName, definitions) {
  return definitions.map((item, index) => ({
    id: `${jobName}-${index + 1}`,
    jobName,
    levels: item.levels,
    levelLabels: item.levels.map((level) => levelLabels[level]),
    firstSeen: item.firstSeen || evolutionStages[item.levels.findIndex((level) => level !== 'none')] || '2024',
    previous: item.previous || '—',
    next: item.next || '持续保留',
    reason: item.reason,
    jd: item.jd,
    trend: item.trend,
    evidence: item.evidence,
    ...item,
  }));
}

function node(id, skillIndex, stage, label, status, y) {
  return { id, skillIndex, stage, label, status, x: 125 + stage * 250, y };
}

function edge(from, to) {
  return { id: `${from}-${to}`, from, to };
}

const pythonRows = makeRows('Python 工程师', [
  { name: 'Python 编程', levels: ['core', 'core', 'core', 'core'], status: 'retained', reason: 'Python 仍是岗位交付的基础语言，异步编程、类型系统和性能优化要求持续提高。', jd: '精通 Python，熟悉并发、异步 IO、工程化测试及性能调优。', trend: '稳定高位 · 近 12 个月需求占比 91%', evidence: '基于 3,286 条招聘 JD 的技能共现与层级变化分析。' },
  { name: '机器学习/深度学习基础', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', previous: '机器学习', next: '大模型应用开发', reason: '岗位从传统算法实现转向深度学习框架与大模型应用的组合能力。', jd: '熟悉 PyTorch、Transformer，并能完成模型服务化和业务接入。', trend: '持续增长 · 同比 +28%', evidence: '2,104 条 AI 应用岗位中，深度学习与大模型能力共现率达到 68%。' },
  { name: 'NLP/文本语义理解', levels: ['general', 'core', 'general', 'general'], status: 'upgraded', previous: 'NLP', next: '大模型语义应用', reason: '传统 NLP 能力被整合进预训练模型及语义应用链路。', jd: '理解文本分类、语义检索及生成式模型应用方式。', trend: '结构性迁移 · 独立提及率下降 12%', evidence: '传统 NLP 关键词下降，但与 RAG、LLM 组合出现频次上升。' },
  { name: 'Transformer/预训练模型理解', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', previous: '深度学习基础', next: '模型微调/评测', reason: '预训练模型架构成为大模型应用开发的知识底座。', jd: '理解 Transformer、注意力机制、主流开源模型及推理流程。', trend: '快速增长 · 同比 +46%', evidence: '2026 年样本中 72% 的中高级岗位要求理解 Transformer。' },
  { name: 'Prompt 工程', levels: ['general', 'core', 'core', 'general'], status: 'upgraded', previous: '提示词设计', next: 'Agent 开发', reason: '单点提示词能力逐步升级为上下文工程与智能体任务编排。', jd: '掌握 Prompt 设计、上下文管理、结构化输出与效果评估。', trend: '能力升级 · 单独岗位减少，复合要求增加', evidence: 'Prompt 与 Agent/工具调用共现率从 21% 提升至 57%。' },
  { name: '模型微调', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', previous: '预训练模型理解', next: '模型评测与安全治理', reason: '企业私域场景推动 LoRA、SFT 和推理优化进入核心能力范围。', jd: '具备 LoRA/SFT 微调、数据构造、训练评估与推理部署经验。', trend: '稳步增长 · 同比 +32%', evidence: '制造、金融和政务行业的定制模型需求显著上升。' },
  { name: 'RAG/向量检索', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', previous: '向量检索', next: '企业级 RAG', reason: '能力从检索组件使用升级为知识库全链路工程。', jd: '负责企业知识库、混合检索、重排、召回评估及权限治理。', trend: '核心热门 · 需求指数 89', evidence: '近半年 RAG 相关岗位发布量增长 61%，企业级治理要求明显增加。' },
  { name: 'Agent/工具调用', levels: ['none', 'none', 'general', 'core'], status: 'added', firstSeen: '2026上半年', previous: 'Prompt 工程', next: '多智能体协作', reason: '大模型应用从问答型产品转向可执行任务的智能体系统。', jd: '具备 Agent 工作流、Function Calling、工具接入及状态管理经验。', trend: '爆发增长 · 近半年 +83%', evidence: 'Agent 已进入 54% 的新发布大模型应用工程岗位。' },
  { name: '模型评测与安全治理', levels: ['none', 'none', 'general', 'core'], status: 'added', firstSeen: '2026上半年', previous: '模型微调', next: '持续评测平台', reason: '企业规模化落地要求模型结果可评、可控、可追溯。', jd: '建立模型评测集，负责幻觉、偏见、注入攻击与内容安全治理。', trend: '新兴核心 · 需求同比 +71%', evidence: '受监管行业岗位中，安全治理相关要求覆盖率达到 63%。' },
]);

const pythonNodes = [
  node('py-1-0', 0, 0, 'Python 编程', 'retained', 92), node('py-1-1', 0, 1, 'Python 编程', 'retained', 92), node('py-1-2', 0, 2, 'Python 编程', 'retained', 92), node('py-1-3', 0, 3, 'Python 编程', 'retained', 92),
  node('py-2-0', 1, 0, '机器学习', 'retained', 178), node('py-2-1', 1, 1, '机器学习 / 深度学习', 'upgraded', 178), node('py-2-2', 1, 2, '大模型应用开发', 'upgraded', 178), node('py-2-3', 1, 3, '大模型应用开发', 'retained', 178),
  node('py-3-0', 4, 0, 'Prompt 工程', 'retained', 264), node('py-3-1', 4, 1, 'Prompt 工程', 'retained', 264), node('py-3-2', 4, 2, '上下文工程', 'upgraded', 264), node('py-3-3', 7, 3, 'Agent 开发', 'added', 264),
  node('py-4-0', 6, 0, 'RAG / 向量检索', 'retained', 350), node('py-4-1', 6, 1, 'RAG 应用', 'upgraded', 350), node('py-4-2', 6, 2, '知识库工程', 'upgraded', 350), node('py-4-3', 6, 3, '企业级 RAG', 'upgraded', 350),
  node('py-5-1', 3, 1, 'Transformer', 'added', 436), node('py-5-2', 5, 2, '模型微调', 'added', 436), node('py-5-3', 8, 3, '评测与安全治理', 'added', 436),
  node('py-old-0', 2, 0, '传统 NLP 工具链', 'removed', 436),
];

const pythonEdges = [
  edge('py-1-0', 'py-1-1'), edge('py-1-1', 'py-1-2'), edge('py-1-2', 'py-1-3'),
  edge('py-2-0', 'py-2-1'), edge('py-2-1', 'py-2-2'), edge('py-2-2', 'py-2-3'),
  edge('py-3-0', 'py-3-1'), edge('py-3-1', 'py-3-2'), edge('py-3-2', 'py-3-3'), edge('py-2-2', 'py-3-3'),
  edge('py-4-0', 'py-4-1'), edge('py-4-1', 'py-4-2'), edge('py-4-2', 'py-4-3'),
  edge('py-2-1', 'py-5-2'), edge('py-5-1', 'py-5-2'), edge('py-5-2', 'py-5-3'),
];

const analystRows = makeRows('数据分析师', [
  { name: 'SQL 与数据查询', levels: ['core', 'core', 'core', 'core'], status: 'retained', reason: 'SQL 仍是分析岗位的通用底座，高级查询和性能意识更加重要。', jd: '精通 SQL、复杂查询、数据建模及查询性能优化。', trend: '稳定高位 · 覆盖率 94%', evidence: '基于 2,741 条数据分析岗位样本。' },
  { name: 'Excel/传统报表', levels: ['core', 'core', 'general', 'general'], status: 'removed', reason: '基础报表能力被自动化 BI 与语义分析工具部分替代。', jd: '可使用 Excel 完成基础分析，重点掌握自动化报表链路。', trend: '持续下降 · 同比 -19%', evidence: 'Excel 独立作为核心技能的占比下降至 37%。' },
  { name: 'Python 数据分析', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', reason: '分析任务复杂化推动 Python 从加分项升级为核心项。', jd: '熟练使用 Pandas、NumPy、Jupyter 完成分析与自动化。', trend: '持续增长 · 同比 +35%', evidence: '中高级岗位中 Python 要求覆盖率已达 78%。' },
  { name: 'BI 可视化', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', reason: '可视化从工具操作升级为指标治理与自助分析平台建设。', jd: '掌握 Power BI/Tableau，并能搭建企业指标看板。', trend: '稳定增长 · +18%', evidence: 'BI 与指标体系共同出现的比例达到 71%。' },
  { name: '统计建模与实验分析', levels: ['general', 'general', 'core', 'core'], status: 'upgraded', reason: '业务决策更依赖因果推断、A/B 实验和预测分析。', jd: '掌握假设检验、A/B 实验、回归分析及因果推断。', trend: '核心强化 · +29%', evidence: '互联网与零售岗位中的实验分析要求明显增强。' },
  { name: '指标体系与数据治理', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', reason: '企业从单次分析转向统一指标口径和治理体系。', jd: '负责指标定义、口径治理、数据质量与血缘管理。', trend: '快速增长 · +42%', evidence: '指标治理已成为高级分析师的主要区分能力。' },
  { name: 'AI 辅助分析', levels: ['none', 'none', 'general', 'core'], status: 'added', firstSeen: '2026上半年', reason: '自然语言问数和分析 Agent 正在重塑取数、洞察与报告流程。', jd: '能使用大模型构建自然语言问数、自动洞察和分析 Agent。', trend: '爆发增长 · +76%', evidence: '2026 年新发岗位中 AI 分析相关要求覆盖率达到 49%。' },
  { name: '业务策略与决策支持', levels: ['general', 'general', 'core', 'core'], status: 'upgraded', reason: '岗位价值从交付报表转向影响业务策略与经营决策。', jd: '能够将数据结论转化为可执行策略并推动业务落地。', trend: '持续强化 · +31%', evidence: '策略落地能力与高级岗位薪资呈显著正相关。' },
]);

const analystNodes = [
  node('da-1-0', 0, 0, 'SQL', 'retained', 100), node('da-1-1', 0, 1, 'SQL', 'retained', 100), node('da-1-2', 0, 2, 'SQL + 数据建模', 'upgraded', 100), node('da-1-3', 0, 3, '智能查询', 'upgraded', 100),
  node('da-2-0', 1, 0, 'Excel 报表', 'retained', 198), node('da-2-1', 3, 1, 'BI 可视化', 'upgraded', 198), node('da-2-2', 5, 2, '指标体系', 'added', 198), node('da-2-3', 5, 3, '指标治理', 'upgraded', 198),
  node('da-3-0', 2, 0, 'Python 分析', 'retained', 296), node('da-3-1', 2, 1, 'Python 自动化', 'upgraded', 296), node('da-3-2', 6, 2, 'AI 辅助分析', 'added', 296), node('da-3-3', 6, 3, '分析 Agent', 'upgraded', 296),
  node('da-4-0', 4, 0, '统计分析', 'retained', 394), node('da-4-1', 4, 1, '实验分析', 'upgraded', 394), node('da-4-2', 7, 2, '业务策略', 'upgraded', 394), node('da-4-3', 7, 3, '智能决策支持', 'upgraded', 394),
  node('da-old-0', 1, 0, '手工周报', 'removed', 472),
];

const analystEdges = [
  edge('da-1-0', 'da-1-1'), edge('da-1-1', 'da-1-2'), edge('da-1-2', 'da-1-3'),
  edge('da-2-0', 'da-2-1'), edge('da-2-1', 'da-2-2'), edge('da-2-2', 'da-2-3'),
  edge('da-3-0', 'da-3-1'), edge('da-3-1', 'da-3-2'), edge('da-3-2', 'da-3-3'), edge('da-1-2', 'da-3-3'),
  edge('da-4-0', 'da-4-1'), edge('da-4-1', 'da-4-2'), edge('da-2-2', 'da-4-2'), edge('da-4-2', 'da-4-3'),
];

const llmRows = makeRows('大模型工程师', [
  { name: 'Transformer 架构', levels: ['general', 'core', 'core', 'core'], status: 'retained', reason: 'Transformer 仍是模型理解、训练和推理优化的基础。', jd: '深入理解 Transformer、注意力机制与主流开源模型架构。', trend: '稳定核心 · 覆盖率 88%', evidence: '1,936 条大模型岗位样本分析。' },
  { name: '预训练与模型微调', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', reason: '能力从通用训练升级为领域适配、对齐和低成本微调。', jd: '熟悉 SFT、LoRA、RLHF/DPO 与训练数据构造。', trend: '持续增长 · +39%', evidence: '企业模型定制项目增加推动微调成为核心能力。' },
  { name: '分布式训练与推理优化', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', reason: '模型规模与服务成本推动算力调度和推理性能成为关键指标。', jd: '掌握 DeepSpeed、并行训练、量化、蒸馏与推理加速。', trend: '高价值增长 · +47%', evidence: '高薪岗位中推理优化技能覆盖率达到 69%。' },
  { name: 'RAG 与知识工程', levels: ['general', 'core', 'core', 'core'], status: 'upgraded', reason: '能力从原型搭建升级为检索质量、权限与知识治理。', jd: '构建企业 RAG，负责召回、重排、评测和知识治理。', trend: '核心热门 · 指数 92', evidence: 'RAG 仍是企业大模型落地最主要的技术路径。' },
  { name: 'Agent 与工具编排', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', reason: '企业需要可执行、多步骤、可观测的智能体系统。', jd: '掌握 Agent 框架、工具调用、记忆、规划与多 Agent 协作。', trend: '爆发增长 · +87%', evidence: 'Agent 技能在 2026 年下半年进入 62% 的相关岗位。' },
  { name: '模型评测', levels: ['none', 'general', 'core', 'core'], status: 'added', firstSeen: '2025', reason: '模型选型和上线需要体系化的离线、在线与业务评测。', jd: '搭建模型评测集与自动化评测流水线，分析质量、成本和时延。', trend: '快速增长 · +58%', evidence: '模型评测成为平台型团队的核心岗位职责。' },
  { name: 'AI 安全与治理', levels: ['none', 'none', 'general', 'core'], status: 'added', firstSeen: '2026上半年', reason: '监管、内容安全和提示注入风险推动治理能力进入岗位标准。', jd: '负责内容安全、越狱防护、权限隔离与模型审计。', trend: '新兴核心 · +74%', evidence: '金融、医疗和政务岗位对安全治理要求增长最快。' },
  { name: '传统特征工程', levels: ['core', 'general', 'general', 'none'], status: 'removed', reason: '传统手工特征工程被表示学习和预训练模型大幅吸收。', jd: '理解经典特征方法即可，重点转向数据构造和模型对齐。', trend: '持续下降 · -43%', evidence: '独立特征工程要求已低于岗位保留阈值。' },
]);

const llmNodes = [
  node('llm-1-0', 0, 0, 'Transformer', 'retained', 100), node('llm-1-1', 0, 1, '预训练模型', 'upgraded', 100), node('llm-1-2', 1, 2, '领域模型微调', 'upgraded', 100), node('llm-1-3', 1, 3, '模型对齐', 'upgraded', 100),
  node('llm-2-0', 7, 0, '特征工程', 'retained', 198), node('llm-2-1', 2, 1, '分布式训练', 'added', 198), node('llm-2-2', 2, 2, '推理优化', 'upgraded', 198), node('llm-2-3', 2, 3, '算力效率工程', 'upgraded', 198),
  node('llm-3-0', 3, 0, '向量检索', 'retained', 296), node('llm-3-1', 3, 1, 'RAG 应用', 'upgraded', 296), node('llm-3-2', 3, 2, '企业知识工程', 'upgraded', 296), node('llm-3-3', 4, 3, 'Agent + RAG', 'upgraded', 296),
  node('llm-4-1', 5, 1, '效果评测', 'added', 394), node('llm-4-2', 5, 2, '模型评测平台', 'upgraded', 394), node('llm-4-3', 6, 3, '安全与治理', 'added', 394),
  node('llm-old-0', 7, 0, '传统 ML 流水线', 'removed', 452),
];

const llmEdges = [
  edge('llm-1-0', 'llm-1-1'), edge('llm-1-1', 'llm-1-2'), edge('llm-1-2', 'llm-1-3'),
  edge('llm-2-0', 'llm-2-1'), edge('llm-2-1', 'llm-2-2'), edge('llm-2-2', 'llm-2-3'),
  edge('llm-3-0', 'llm-3-1'), edge('llm-3-1', 'llm-3-2'), edge('llm-3-2', 'llm-3-3'), edge('llm-1-2', 'llm-3-3'),
  edge('llm-4-1', 'llm-4-2'), edge('llm-4-2', 'llm-4-3'), edge('llm-2-2', 'llm-4-3'),
];

export const positionEvolutionJobs = [
  { id: 'python', name: 'Python 工程师', category: '软件研发', trend: '+38%', sampleCount: '3,286', updatedAt: '2026-08-12', rows: pythonRows, nodes: pythonNodes, edges: pythonEdges },
  { id: 'analyst', name: '数据分析师', category: '数据智能', trend: '+24%', sampleCount: '2,741', updatedAt: '2026-08-10', rows: analystRows, nodes: analystNodes, edges: analystEdges },
  { id: 'llm', name: '大模型工程师', category: '人工智能', trend: '+67%', sampleCount: '1,936', updatedAt: '2026-08-14', rows: llmRows, nodes: llmNodes, edges: llmEdges },
];

export const evolutionStatus = {
  retained: { label: '保留', color: '#22a06b' },
  upgraded: { label: '修改 / 升级', color: '#2878ff' },
  removed: { label: '删除', color: '#9aa4b2' },
  added: { label: '新增', color: '#ef5b5b' },
};
