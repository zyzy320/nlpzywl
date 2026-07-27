/**
 * 企业端 Mock 数据总入口
 * -------------------------------------------------------------
 * 聚合所有企业端子模块的演示数据，作为唯一数据源。
 * 各 api/enterprise/*.js 文件从此处读取并包装为异步 Promise。
 * 后续对接后端时，只需将 api 层的 mock 调用替换为 Axios 请求即可，
 * 页面组件无需改动。
 *
 * 变量命名统一使用英文驼峰，注释使用中文。
 */

// -------------------------------------------------------------
// 一、企业列表（3 家示例企业，用于数据隔离演示）
// -------------------------------------------------------------
export const enterprises = [
  {
    id: "ent-001",
    name: "智造未来科技",
    shortName: "智造未来",
    logo: "",
    industry: ["智能制造", "物联网"],
    scale: "500-1000人",
    foundedYear: 2015,
    intro: "专注工业智能装备与物联网平台研发的高新技术企业。",
    tags: ["工业4.0", "边缘计算", "数字孪生"],
  },
  {
    id: "ent-002",
    name: "智谱人工智能",
    shortName: "智谱AI",
    logo: "",
    industry: ["人工智能", "大数据"],
    scale: "1000-5000人",
    foundedYear: 2018,
    intro: "以大模型与数据智能为核心的人工智能技术公司。",
    tags: ["大模型", "知识库", "智能体"],
  },
  {
    id: "ent-003",
    name: "云枢软件服务",
    shortName: "云枢软件",
    logo: "",
    industry: ["软件与互联网", "智能系统"],
    scale: "100-500人",
    foundedYear: 2012,
    intro: "面向企业客户提供云原生软件与智能系统集成服务。",
    tags: ["云原生", "微服务", "SaaS"],
  },
];

// 当前登录企业（演示默认取第一家；数据隔离以此 id 过滤）
export const currentEnterpriseId = "ent-001";

// -------------------------------------------------------------
// 二、行业分类标签（全局统一口径）
// -------------------------------------------------------------
export const industryCategories = [
  "人工智能",
  "大数据",
  "智能系统",
  "物联网",
  "智能制造",
  "软件与互联网",
  "金融科技",
  "医疗科技",
];

// -------------------------------------------------------------
// 三、岗位能力标准（5 个岗位，含完整字段）
//     type: existing 存量 / emerging 新兴 / custom 企业自定义
//     scope: global 全局标准 / enterprise 企业版本
// -------------------------------------------------------------
export const jobStandards = [
  {
    id: "job-java",
    name: "Java开发工程师",
    type: "existing",
    scope: "global",
    industry: "软件与互联网",
    stack: "后端开发",
    level: "中级",
    heat: 12,
    description:
      "负责企业级后端服务的设计与开发，保障系统的高可用与高性能，参与核心业务模块建设。",
    responsibilities: [
      "负责后端微服务模块的设计、开发与维护",
      "参与数据库设计与 SQL 优化，保障数据一致性",
      "编写单元测试与接口文档，保障代码质量",
      "配合前端与测试完成联调与上线",
    ],
    requiredSkills: [
      { name: "Java", weight: 95, level: "精通" },
      { name: "Spring Boot", weight: 90, level: "精通" },
      { name: "MySQL", weight: 85, level: "熟练" },
      { name: "MyBatis", weight: 75, level: "熟练" },
      { name: "Redis", weight: 70, level: "熟练" },
    ],
    preferredSkills: [
      { name: "微服务架构", weight: 65 },
      { name: "Docker", weight: 55 },
      { name: "消息队列", weight: 50 },
    ],
    softSkills: ["团队协作", "问题拆解", "沟通表达"],
    certificates: [{ name: "OCP 认证", level: "可选" }],
    growthPath: [
      { level: "P1", title: "初级工程师", requirement: "掌握 Java 基础与常用框架，能独立完成模块开发" },
      { level: "P2", title: "中级工程师", requirement: "熟悉分布式与性能优化，能负责子系统设计" },
      { level: "P3", title: "高级工程师", requirement: "具备架构设计能力，能主导核心系统建设" },
    ],
    versions: [
      { version: "2025.01", date: "2025-01-10", note: "新增 Redis 缓存要求" },
      { version: "2025.06", date: "2025-06-12", note: "微服务架构提升为加分项" },
      { version: "2026.01", date: "2026-01-08", note: "补充可观测性与云原生能力" },
    ],
    sources: ["招聘平台 JD 聚合", "行业能力白皮书 2025"],
  },
  {
    id: "job-ai-app",
    name: "AI应用工程师",
    type: "emerging",
    scope: "global",
    industry: "人工智能",
    stack: "AI工程",
    level: "高级",
    heat: 186,
    description:
      "面向大模型应用落地，负责知识库、智能体与业务系统的融合开发，推动 AI 能力在企业场景中规模化应用。",
    responsibilities: [
      "设计并实现基于大模型的知识库问答与智能体应用",
      "构建 RAG 检索增强链路，优化召回与生成质量",
      "对接企业业务系统，完成 AI 能力的工程化落地",
      "建立效果评估与幻觉防控机制",
    ],
    requiredSkills: [
      { name: "Python", weight: 92, level: "精通" },
      { name: "大模型应用(LLM)", weight: 90, level: "精通" },
      { name: "RAG检索增强", weight: 85, level: "熟练" },
      { name: "向量数据库", weight: 78, level: "熟练" },
      { name: "Prompt工程", weight: 75, level: "熟练" },
    ],
    preferredSkills: [
      { name: "智能体(Agent)开发", weight: 70 },
      { name: "LangChain", weight: 60 },
      { name: "模型微调", weight: 55 },
    ],
    softSkills: ["快速学习", "业务理解", "跨团队协作"],
    certificates: [{ name: "深度学习工程师认证", level: "加分" }],
    growthPath: [
      { level: "P1", title: "AI应用初级", requirement: "掌握大模型调用与 Prompt 基础" },
      { level: "P2", title: "AI应用中级", requirement: "能独立搭建 RAG 与智能体应用" },
      { level: "P3", title: "AI应用高级", requirement: "主导 AI 平台架构与效果治理" },
    ],
    versions: [
      { version: "2025.06", date: "2025-06-20", note: "首次纳入岗位标准库" },
      { version: "2026.01", date: "2026-01-05", note: "新增智能体开发与幻觉防控要求" },
    ],
    sources: ["新兴岗位识别引擎", "AI 行业招聘趋势报告 2026"],
  },
  {
    id: "job-industrial-data",
    name: "工业数据工程师",
    type: "emerging",
    scope: "global",
    industry: "智能制造",
    stack: "数据工程",
    level: "中级",
    heat: 142,
    description:
      "面向智能制造场景，负责工业数据采集、治理与分析建模，支撑设备预测性维护与生产优化。",
    responsibilities: [
      "构建工业设备数据采集与实时处理链路",
      "设计时序数据存储与治理方案",
      "开发设备健康度与预测性维护模型",
      "输出生产优化数据看板",
    ],
    requiredSkills: [
      { name: "Python", weight: 88, level: "熟练" },
      { name: "时序数据库", weight: 82, level: "熟练" },
      { name: "工业协议(OPC UA)", weight: 78, level: "熟练" },
      { name: "数据建模", weight: 75, level: "熟练" },
      { name: "边缘计算", weight: 68, level: "了解" },
    ],
    preferredSkills: [
      { name: "机器学习", weight: 62 },
      { name: "Flink实时计算", weight: 55 },
      { name: "数字孪生", weight: 50 },
    ],
    softSkills: ["现场协作", "工艺理解", "数据敏感度"],
    certificates: [{ name: "大数据分析师认证", level: "可选" }],
    growthPath: [
      { level: "P1", title: "数据工程初级", requirement: "掌握数据采集与清洗" },
      { level: "P2", title: "数据工程中级", requirement: "能独立设计治理与建模方案" },
      { level: "P3", title: "数据工程高级", requirement: "主导工业数据平台架构" },
    ],
    versions: [
      { version: "2025.06", date: "2025-06-18", note: "首次纳入岗位标准库" },
      { version: "2026.01", date: "2026-01-06", note: "强化边缘计算与预测性维护" },
    ],
    sources: ["新兴岗位识别引擎", "智能制造人才需求调研"],
  },
  {
    id: "job-data-gov",
    name: "数据治理工程师",
    type: "existing",
    scope: "global",
    industry: "大数据",
    stack: "数据工程",
    level: "高级",
    heat: 46,
    description:
      "负责企业数据资产的标准化、质量管控与安全合规，构建数据治理体系，提升数据可用性。",
    responsibilities: [
      "制定数据标准与元数据管理规范",
      "建设数据质量监控与稽核体系",
      "推动主数据与数据资产目录建设",
      "保障数据安全与合规",
    ],
    requiredSkills: [
      { name: "数据治理体系", weight: 90, level: "精通" },
      { name: "SQL", weight: 85, level: "精通" },
      { name: "元数据管理", weight: 80, level: "熟练" },
      { name: "数据质量", weight: 78, level: "熟练" },
      { name: "数据仓库", weight: 72, level: "熟练" },
    ],
    preferredSkills: [
      { name: "数据安全合规", weight: 65 },
      { name: "DataOps", weight: 55 },
      { name: "指标体系", weight: 50 },
    ],
    softSkills: ["规范意识", "跨部门推动", "文档能力"],
    certificates: [{ name: "DAMA CDMP", level: "加分" }],
    growthPath: [
      { level: "P1", title: "治理初级", requirement: "掌握数据标准与质量基础" },
      { level: "P2", title: "治理中级", requirement: "能独立建设治理子领域" },
      { level: "P3", title: "治理高级", requirement: "主导企业级治理体系" },
    ],
    versions: [
      { version: "2025.01", date: "2025-01-15", note: "补充数据安全合规要求" },
      { version: "2026.01", date: "2026-01-09", note: "新增 DataOps 加分项" },
    ],
    sources: ["招聘平台 JD 聚合", "数据治理成熟度报告"],
  },
  {
    id: "job-sys-arch",
    name: "智能系统架构师",
    type: "emerging",
    scope: "global",
    industry: "智能系统",
    stack: "架构设计",
    level: "专家",
    heat: 98,
    description:
      "负责复杂智能系统的整体架构设计，融合 AI、云原生与业务系统，保障系统的可扩展性与稳定性。",
    responsibilities: [
      "主导智能系统整体架构与技术选型",
      "设计 AI 能力与业务系统的融合方案",
      "制定高可用、可观测的架构规范",
      "指导团队攻克关键技术难点",
    ],
    requiredSkills: [
      { name: "系统架构设计", weight: 95, level: "精通" },
      { name: "云原生", weight: 88, level: "精通" },
      { name: "微服务", weight: 85, level: "精通" },
      { name: "AI系统集成", weight: 80, level: "熟练" },
      { name: "高并发设计", weight: 78, level: "熟练" },
    ],
    preferredSkills: [
      { name: "领域驱动设计(DDD)", weight: 68 },
      { name: "服务网格", weight: 58 },
      { name: "技术管理", weight: 52 },
    ],
    softSkills: ["技术前瞻", "决策能力", "团队指导"],
    certificates: [{ name: "系统架构设计师", level: "加分" }],
    growthPath: [
      { level: "P3", title: "高级架构师", requirement: "能主导子系统架构设计" },
      { level: "P4", title: "资深架构师", requirement: "主导复杂系统整体架构" },
      { level: "P5", title: "首席架构师", requirement: "定义企业技术战略" },
    ],
    versions: [
      { version: "2025.06", date: "2025-06-22", note: "首次纳入岗位标准库" },
      { version: "2026.01", date: "2026-01-07", note: "强化 AI 系统集成能力" },
    ],
    sources: ["新兴岗位识别引擎", "架构师能力模型 2026"],
  },
];

// -------------------------------------------------------------
// 四、岗位能力图谱（力导向图：岗位 / 技能 / 工具 节点）
// -------------------------------------------------------------
export const abilityGraph = {
  categories: [
    { name: "岗位" },
    { name: "技能" },
    { name: "工具" },
  ],
  nodes: [
    { id: "n-ai-app", name: "AI应用工程师", category: 0, value: 90 },
    { id: "n-industrial", name: "工业数据工程师", category: 0, value: 70 },
    { id: "n-arch", name: "智能系统架构师", category: 0, value: 60 },
    { id: "s-python", name: "Python", category: 1, value: 80 },
    { id: "s-llm", name: "大模型应用", category: 1, value: 85 },
    { id: "s-rag", name: "RAG检索增强", category: 1, value: 70 },
    { id: "s-vector", name: "向量数据库", category: 1, value: 60 },
    { id: "s-cloud", name: "云原生", category: 1, value: 65 },
    { id: "s-tsdb", name: "时序数据库", category: 1, value: 55 },
    { id: "t-langchain", name: "LangChain", category: 2, value: 45 },
    { id: "t-milvus", name: "Milvus", category: 2, value: 40 },
    { id: "t-k8s", name: "Kubernetes", category: 2, value: 50 },
  ],
  links: [
    { source: "n-ai-app", target: "s-python", relation: "require" },
    { source: "n-ai-app", target: "s-llm", relation: "require" },
    { source: "n-ai-app", target: "s-rag", relation: "require" },
    { source: "n-ai-app", target: "s-vector", relation: "prefer" },
    { source: "n-industrial", target: "s-python", relation: "require" },
    { source: "n-industrial", target: "s-tsdb", relation: "require" },
    { source: "n-arch", target: "s-cloud", relation: "require" },
    { source: "n-arch", target: "s-llm", relation: "prefer" },
    { source: "s-rag", target: "t-langchain", relation: "prefer" },
    { source: "s-vector", target: "t-milvus", relation: "prefer" },
    { source: "s-cloud", target: "t-k8s", relation: "require" },
  ],
};

// -------------------------------------------------------------
// 五、工作台首页数据
// -------------------------------------------------------------
export const dashboardData = {
  metrics: {
    publishedJobs: { value: 18, chainRatio: 12.5 }, // 已发布岗位 + 环比
    recruitingJobs: { value: 9, progress: 62 }, // 招聘中 + 进度
    pendingResumes: { value: 14, urgent: true }, // 待筛选(>10 标红)
    avgMatch: { value: 84, trend: [78, 80, 79, 82, 83, 85, 84] }, // 平均匹配度 + 近7天
  },
  insightSummary: [
    { id: "t1", title: "大模型应用岗位需求环比增长 38%" },
    { id: "t2", title: "工业数据治理成为智能制造企业招聘热点" },
    { id: "t3", title: "云原生与 AI 集成能力需求持续走高" },
  ],
  emergingAlerts: [
    { id: "job-ai-app", name: "AI应用工程师", industry: "人工智能", heat: 186 },
    { id: "job-industrial-data", name: "工业数据工程师", industry: "智能制造", heat: 142 },
  ],
  funnel: [
    { stage: "投递", value: 246 },
    { stage: "筛选", value: 132 },
    { stage: "面试", value: 58 },
    { stage: "录用", value: 21 },
  ],
  profileProgress: {
    overall: 60,
    items: [
      { label: "企业资料", done: true },
      { label: "行业领域", done: true },
      { label: "组织架构", done: false },
      { label: "岗位体系", done: true },
      { label: "职级体系", done: false },
    ],
  },
  publishTrend: {
    dates: Array.from({ length: 30 }, (_, i) => `06-${String(i + 1).padStart(2, "0")}`),
    values: [2, 1, 0, 3, 2, 1, 4, 2, 1, 0, 2, 3, 1, 2, 4, 3, 2, 1, 0, 2, 3, 4, 2, 1, 3, 2, 4, 3, 2, 5],
  },
  // 首屏 Hero：一句主张 + 行业标签 + 一个关键指标 + 一条趋势线
  hero: {
    title: "技术变化，正在重新定义岗位能力",
    summary: "洞察行业趋势与新兴岗位，让每一次招聘都对准未来真正需要的能力。",
    industries: ["人工智能", "智能制造", "云原生"],
    keyMetric: { label: "本周岗位需求指数", value: 126, delta: 8.5 },
    trend: [78, 82, 80, 86, 90, 95, 98, 104, 112, 118, 122, 126],
  },
  // 市场趋势（7 / 30 天视图切换）
  marketTrends: {
    demandIndex: 126,
    demandDelta: 8.5,
    growth: 12.5,
    newJobs: 34,
    hotIndustries: ["人工智能", "智能制造", "金融科技", "云计算"],
    range7: {
      dates: ["07-15", "07-16", "07-17", "07-18", "07-19", "07-20", "07-21"],
      values: [110, 113, 116, 118, 121, 124, 126],
    },
    range30: {
      dates: Array.from({ length: 30 }, (_, i) => {
        const d = new Date(2026, 5, 22 + i);
        return `${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
      }),
      values: [70, 72, 71, 75, 78, 80, 79, 83, 86, 88, 87, 90, 92, 94, 95, 97, 99, 100, 102, 104, 106, 108, 110, 112, 114, 116, 118, 121, 124, 126],
    },
  },
  // 新兴岗位预览（首页仅展示 2-3 个，跳转看更多）
  emergingPreview: [
    {
      id: "job-ai-app",
      name: "AI应用工程师",
      industry: "人工智能",
      heatGrowth: 186,
      techs: ["大模型", "RAG", "向量数据库"],
      scenario: "为企业构建知识库问答与智能体，实现业务流程智能化。",
    },
    {
      id: "job-industrial-data",
      name: "工业数据工程师",
      industry: "智能制造",
      heatGrowth: 142,
      techs: ["时序数据库", "OPC UA", "边缘计算"],
      scenario: "采集与治理工业设备数据，支撑预测性维护与生产优化。",
    },
    {
      id: "job-sys-arch",
      name: "智能系统架构师",
      industry: "智能系统",
      heatGrowth: 98,
      techs: ["云原生", "微服务", "AI集成"],
      scenario: "设计融合 AI 与云原生的复杂智能系统架构。",
    },
  ],
  // 招聘概览
  recruitment: {
    recruitingJobs: 9,
    pendingResumes: 14,
    avgMatch: 84,
    interviewCandidates: 12,
    funnel: [
      { stage: "投递", value: 246 },
      { stage: "筛选", value: 132 },
      { stage: "面试", value: 58 },
      { stage: "录用", value: 21 },
    ],
  },
  // 企业设置完善度（非阻塞引导）
  setup: {
    overall: 75,
    items: [
      { key: "profile", label: "企业资料", done: true, desc: "企业名称、规模、简介" },
      { key: "discovery", label: "发现偏好", done: true, desc: "关注行业、业务场景与技术方向" },
      { key: "organization", label: "组织与职级", done: false, desc: "部门架构、负责人和职级规则" },
      { key: "recruitment", label: "招聘默认项", done: true, desc: "岗位采用后的部门与发布默认值" },
    ],
  },
};

// -------------------------------------------------------------
// 六、岗位洞察 - 趋势洞察
// -------------------------------------------------------------
export const trendInsights = {
  weeklySummary: "本周大模型应用与工业数据治理岗位需求显著上升，云原生能力成为跨行业通用要求。",
  updatedAt: "2026-07-16 09:00",
  // 岗位需求指数近 30 天走势（供趋势折线图，7 天视图取末尾 7 项）
  demandTrend: {
    dates: Array.from({ length: 30 }, (_, i) => {
      const d = new Date(2026, 5, 17 + i); // 06-17 起
      return `${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
    }),
    // 多条曲线：热门赛道需求指数
    series: [
      {
        name: "AI应用",
        color: "#409eff",
        values: [62, 64, 63, 68, 70, 72, 71, 74, 78, 80, 82, 81, 85, 88, 90, 92, 95, 96, 98, 100, 103, 106, 108, 110, 112, 115, 118, 120, 123, 126],
      },
      {
        name: "工业数据",
        color: "#13c2c2",
        values: [40, 41, 42, 44, 43, 46, 48, 47, 50, 52, 54, 55, 57, 58, 60, 61, 63, 64, 66, 68, 69, 70, 72, 73, 75, 76, 78, 79, 81, 83],
      },
      {
        name: "云原生架构",
        color: "#e6a23c",
        values: [50, 51, 52, 52, 53, 54, 55, 56, 57, 57, 58, 60, 61, 62, 62, 63, 64, 65, 66, 67, 68, 68, 69, 70, 71, 72, 72, 73, 74, 75],
      },
    ],
  },
  headline: {
    title: "大模型应用工程师需求环比激增，成为人工智能行业招聘头号岗位",
    summary:
      "随着企业加速落地知识库与智能体应用，具备 RAG 与幻觉防控能力的 AI 应用工程师需求环比增长 38%，薪资中位数上浮 15%。",
    industries: ["人工智能", "大数据"],
    relatedJobs: ["AI应用工程师", "智能系统架构师"],
  },
  newsFlow: [
    {
      id: "news-1",
      title: "工业数据治理岗位在智能制造企业中快速普及",
      summary: "设备预测性维护与生产优化推动工业数据工程师需求上升 26%。",
      industry: "智能制造",
      businessLink: "生产运营 / 设备维护",
      efficiency: "预测性维护降低非计划停机约 20%",
      newSkills: ["时序数据库", "边缘计算", "OPC UA"],
      relatedJobs: ["工业数据工程师"],
      source: "智能制造人才需求调研",
      publishedAt: "2026-07-15",
    },
    {
      id: "news-2",
      title: "云原生与 AI 集成能力成为架构岗位标配",
      summary: "企业系统智能化改造使智能系统架构师需求持续走高。",
      industry: "智能系统",
      businessLink: "平台架构 / 技术中台",
      efficiency: "统一 AI 中台使应用交付效率提升约 30%",
      newSkills: ["云原生", "AI系统集成", "服务网格"],
      relatedJobs: ["智能系统架构师"],
      source: "架构师能力模型 2026",
      publishedAt: "2026-07-14",
    },
    {
      id: "news-3",
      title: "金融科技加速引入大模型风控能力",
      summary: "智能风控与合规审查场景带动大模型应用岗位需求。",
      industry: "金融科技",
      businessLink: "风控 / 合规",
      efficiency: "智能审查使人工复核工作量下降约 40%",
      newSkills: ["大模型应用", "知识库", "合规"],
      relatedJobs: ["AI应用工程师"],
      source: "金融科技招聘趋势报告",
      publishedAt: "2026-07-12",
    },
  ],
  skillChanges: [
    { name: "大模型应用", change: 38 },
    { name: "RAG检索增强", change: 32 },
    { name: "向量数据库", change: 25 },
    { name: "智能体开发", change: 22 },
    { name: "云原生", change: 18 },
    { name: "时序数据库", change: 15 },
    { name: "传统ETL", change: -12 },
    { name: "单体架构", change: -20 },
  ],
};

// -------------------------------------------------------------
// 七、岗位洞察 - 新兴岗位卡片列表
//     scenarios: 典型应用场景（用于搜索与「典型场景」展示）
//     recruitingCompanies: 招聘企业（虚构样本，含来源与采集日期）
// -------------------------------------------------------------
export const emergingJobs = [
  {
    id: "job-ai-app",
    sourceType: "emerging",
    status: "published",
    name: "AI应用工程师",
    industry: "人工智能",
    heatGrowth: 186,
    techs: ["大模型", "RAG", "向量数据库", "智能体", "Python"],
    scenario: "为企业构建知识库问答与智能体，实现业务流程智能化。",
    scenarios: ["企业知识库问答", "智能客服机器人", "业务流程智能体", "文档智能审查"],
    responsibilities: [
      "设计基于大模型的知识库问答与智能体应用",
      "构建 RAG 检索增强链路，优化召回与生成质量",
      "对接业务系统完成 AI 能力工程化落地",
      "建立效果评估与幻觉防控机制",
    ],
    requiredSkills: ["Python", "大模型应用", "RAG检索增强", "Prompt工程"],
    preferredSkills: ["智能体开发", "LangChain", "模型微调", "向量数据库"],
    source: "新兴岗位识别引擎",
    confidence: 92,
    updatedAt: "2026-07-15",
    recruitingCompanies: {
      count: 128,
      samples: [
        { name: "星云智能科技", city: "杭州", salary: "30-50K", collectedAt: "2026-07-15" },
        { name: "智造数据有限公司", city: "上海", salary: "28-45K", collectedAt: "2026-07-14" },
      ],
    },
  },
  {
    id: "job-industrial-data",
    sourceType: "emerging",
    status: "published",
    name: "工业数据工程师",
    industry: "智能制造",
    heatGrowth: 142,
    techs: ["时序数据库", "OPC UA", "边缘计算", "Python"],
    scenario: "采集与治理工业设备数据，支撑预测性维护与生产优化。",
    scenarios: ["设备预测性维护", "生产工艺优化", "能耗监控分析", "设备健康度评估"],
    responsibilities: [
      "构建工业设备数据采集与实时处理链路",
      "设计时序数据治理方案，保障数据质量",
      "开发设备健康度与预测性维护模型",
      "支撑生产优化与运营决策",
    ],
    requiredSkills: ["Python", "时序数据库", "工业协议(OPC UA)", "边缘计算"],
    preferredSkills: ["机器学习", "Flink实时计算", "数字孪生"],
    source: "新兴岗位识别引擎",
    confidence: 86,
    updatedAt: "2026-07-14",
    recruitingCompanies: {
      count: 74,
      samples: [
        { name: "智造数据有限公司", city: "苏州", salary: "22-35K", collectedAt: "2026-07-14" },
        { name: "星云智能科技", city: "宁波", salary: "20-32K", collectedAt: "2026-07-13" },
      ],
    },
  },
  {
    id: "job-sys-arch",
    sourceType: "emerging",
    status: "published",
    name: "智能系统架构师",
    industry: "智能系统",
    heatGrowth: 98,
    techs: ["云原生", "微服务", "AI集成", "高并发"],
    scenario: "设计融合 AI 与云原生的复杂智能系统架构。",
    scenarios: ["AI 中台架构", "云原生平台建设", "高并发系统设计", "系统智能化改造"],
    responsibilities: [
      "主导智能系统整体架构设计与技术选型",
      "设计 AI 能力与业务系统融合方案",
      "制定高可用、可观测的架构规范",
      "指导团队攻克关键技术难点",
    ],
    requiredSkills: ["系统架构设计", "云原生", "微服务", "高并发设计"],
    preferredSkills: ["领域驱动设计(DDD)", "服务网格", "技术管理"],
    source: "新兴岗位识别引擎",
    confidence: 78,
    updatedAt: "2026-07-13",
    recruitingCompanies: {
      count: 52,
      samples: [
        { name: "星云智能科技", city: "深圳", salary: "50-80K", collectedAt: "2026-07-13" },
        { name: "智造数据有限公司", city: "杭州", salary: "45-70K", collectedAt: "2026-07-12" },
      ],
    },
  },
];

// 依据新兴岗位字段构造知识图谱（岗位 / 行业 / 技术栈 / 技能 / 应用场景）
// 前端 insights 页面直接调用，避免维护大量重复图数据。
export function buildEmergingGraph(job) {
  if (!job) return { categories: [], nodes: [], links: [] };
  const categories = [
    { name: "岗位" },
    { name: "行业" },
    { name: "技术栈" },
    { name: "技能" },
    { name: "应用场景" },
  ];
  // ECharts 力导向图的 links 按节点 name 匹配，故以 name 作为连线端点，并去重节点
  const nodes = [];
  const links = [];
  const seen = new Set();
  const addNode = (name, category, symbolSize, value) => {
    if (!name || seen.has(name)) return;
    seen.add(name);
    nodes.push({ name, category, value, symbolSize });
  };

  addNode(job.name, 0, 62, 100);
  // 行业
  addNode(job.industry, 1, 44, 60);
  links.push({ source: job.name, target: job.industry });
  // 技术栈
  (job.techs || []).forEach((t) => {
    addNode(t, 2, 34, 40);
    links.push({ source: job.name, target: t });
  });
  // 技能（必备 + 加分）
  [...(job.requiredSkills || []), ...(job.preferredSkills || [])].forEach((s) => {
    addNode(s, 3, 32, 38);
    links.push({ source: job.name, target: s });
  });
  // 应用场景
  (job.scenarios || []).forEach((sc) => {
    addNode(sc, 4, 30, 34);
    links.push({ source: job.name, target: sc });
  });
  return { categories, nodes, links };
}

// -------------------------------------------------------------
// 八、岗位智能优化 - 优化建议（左原岗位 / 右建议，含单条置信度与来源）
// -------------------------------------------------------------
export const optimizationResult = {
  original: {
    jobId: "job-java",
    name: "Java开发工程师",
    intro: "负责企业级后端服务的设计与开发，保障系统的高可用与高性能。",
    responsibilities: [
      "负责后端微服务模块的设计、开发与维护",
      "参与数据库设计与 SQL 优化",
      "编写单元测试与接口文档",
    ],
    requiredSkills: [
      { name: "Java", weight: 95, level: "精通" },
      { name: "Spring Boot", weight: 90, level: "精通" },
      { name: "MySQL", weight: 85, level: "熟练" },
    ],
    preferredSkills: [
      { name: "微服务架构", weight: 65 },
      { name: "Docker", weight: 55 },
    ],
    version: "2026.01",
    updatedAt: "2026-01-08",
  },
  suggestion: {
    name: "Java开发工程师（AI增强方向）",
    intro:
      "在传统后端开发基础上，融合大模型应用能力，负责将知识库与智能体能力集成到企业后端服务中。",
    // 职责建议：每项可独立采纳/驳回
    responsibilities: [
      {
        id: "r1",
        text: "负责后端微服务模块的设计、开发与维护",
        action: "keep",
        reason: "原有核心职责，保持不变。",
        source: "原岗位标准",
        confidence: 0.98,
      },
      {
        id: "r2",
        text: "集成大模型能力，开发知识库问答与智能体后端服务",
        action: "add",
        reason: "业务需求明确提出增加大模型应用能力，需覆盖知识库与智能体开发。",
        source: "AI应用工程师标准 / 业务需求输入",
        confidence: 0.91,
      },
      {
        id: "r3",
        text: "构建 RAG 检索增强链路并对接向量数据库",
        action: "add",
        reason: "知识库应用普遍依赖 RAG 与向量检索，属于配套能力。",
        source: "AI 行业招聘趋势报告 2026",
        confidence: 0.83,
      },
      {
        id: "r4",
        text: "编写单元测试与接口文档",
        action: "keep",
        reason: "质量保障职责，保持不变。",
        source: "原岗位标准",
        confidence: 0.95,
      },
    ],
    // 新增技能（绿色）
    addSkills: [
      {
        id: "as1",
        name: "大模型应用(LLM)",
        weight: 80,
        reason: "业务方向核心能力，需具备大模型调用与应用集成经验。",
        source: "AI应用工程师标准",
        confidence: 0.9,
      },
      {
        id: "as2",
        name: "RAG检索增强",
        weight: 70,
        reason: "知识库问答的关键技术。",
        source: "AI 行业招聘趋势报告 2026",
        confidence: 0.82,
      },
      {
        id: "as3",
        name: "向量数据库",
        weight: 60,
        reason: "RAG 链路的必要组件。",
        source: "岗位能力图谱",
        confidence: 0.66, // <0.7 触发人工复核提示
      },
    ],
    // 删除技能（红色删除线）
    removeSkills: [
      {
        id: "rs1",
        name: "MyBatis",
        reason: "该企业已统一采用 JPA，MyBatis 使用频率下降。",
        source: "企业技术栈调研",
        confidence: 0.72,
      },
    ],
    // 技能等级变化（黄色高亮）
    levelChanges: [
      {
        id: "lc1",
        name: "微服务架构",
        from: "了解",
        to: "熟练",
        reason: "AI 服务集成对微服务拆分要求提高。",
        source: "智能系统架构师标准",
        confidence: 0.85,
      },
    ],
  },
  meta: {
    sourceCount: 6, // 参考数据源数量
    estimatedTime: "约 8 秒", // 预计生成时间
  },
};

// 岗位智能优化 - AI 优化后的完整岗位内容（右侧可在线编辑的扁平结构）
// name/intro/responsibilities/requirements/requiredSkills/preferredSkills 均可直接编辑
export const optimizedJobResult = {
  name: "Java开发工程师（AI增强方向）",
  intro:
    "在传统后端开发基础上融合大模型应用能力，负责将知识库与智能体能力集成到企业后端服务中，推动业务系统智能化升级。",
  responsibilities: [
    "负责后端微服务模块的设计、开发与维护",
    "集成大模型能力，开发知识库问答与智能体后端服务",
    "构建 RAG 检索增强链路并对接向量数据库",
    "编写单元测试与接口文档，保障代码质量与系统稳定性",
  ],
  requirements: [
    "本科及以上学历，计算机相关专业，3 年以上后端开发经验",
    "熟练掌握 Java 与 Spring Boot，具备微服务开发经验",
    "了解大模型应用与 RAG 检索增强，有相关项目经验优先",
    "具备良好的问题拆解与跨团队协作能力",
  ],
  requiredSkills: ["Java", "Spring Boot", "MySQL", "大模型应用(LLM)", "RAG检索增强"],
  preferredSkills: ["向量数据库", "微服务架构", "Docker", "消息队列"],
  sources: ["原岗位标准", "AI应用工程师标准", "AI 行业招聘趋势报告 2026"],
  confidence: 0.88,
};

// -------------------------------------------------------------
// 九、岗位发布 - 岗位列表
// -------------------------------------------------------------
export const enterpriseJobs = [
  {
    id: "ej-001",
    name: "Java开发工程师",
    department: "研发中心",
    level: "P2",
    status: "recruiting", // draft / recruiting / paused / closed
    scope: "enterprise", // global 平台标准 / enterprise 企业专属
    sourceType: "manual", // manual 手动创建 / optimization AI优化 / emerging 新兴岗位采用
    applicants: 46,
    avgMatch: 82,
    city: "杭州",
    salary: "18-28K",
    headcount: 3,
    education: "本科",
    experience: "3-5年",
    skills: ["Java", "Spring Boot", "MySQL", "Redis", "微服务"],
    standardJobId: "job-java",
    updatedAt: "2026-07-10",
  },
  {
    id: "ej-002",
    name: "AI应用工程师",
    department: "AI创新部",
    level: "P3",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "optimization",
    applicants: 68,
    avgMatch: 79,
    city: "杭州",
    salary: "30-50K",
    headcount: 2,
    education: "硕士",
    experience: "3-5年",
    skills: ["Python", "大模型应用", "RAG检索增强", "向量数据库", "Prompt工程"],
    standardJobId: "job-ai-app",
    updatedAt: "2026-07-12",
  },
  {
    id: "ej-003",
    name: "工业数据工程师",
    department: "智能制造事业部",
    level: "P2",
    status: "paused",
    scope: "enterprise",
    sourceType: "emerging",
    applicants: 22,
    avgMatch: 74,
    city: "苏州",
    salary: "20-32K",
    headcount: 2,
    education: "本科",
    experience: "3-5年",
    skills: ["Python", "时序数据库", "OPC UA", "边缘计算"],
    standardJobId: "job-industrial-data",
    updatedAt: "2026-07-08",
  },
  {
    id: "ej-004",
    name: "数据治理工程师",
    department: "数据平台部",
    level: "P3",
    status: "draft",
    scope: "global",
    sourceType: "manual",
    applicants: 0,
    avgMatch: 0,
    city: "杭州",
    salary: "25-40K",
    headcount: 1,
    education: "本科",
    experience: "5-10年",
    skills: ["数据治理体系", "SQL", "元数据管理", "数据质量"],
    standardJobId: "job-data-gov",
    updatedAt: "2026-07-05",
  },
  {
    id: "ej-005",
    name: "智能系统架构师",
    department: "架构组",
    level: "P4",
    status: "closed",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 15,
    avgMatch: 88,
    city: "杭州",
    salary: "50-80K",
    headcount: 1,
    education: "硕士",
    experience: "10年以上",
    skills: ["系统架构设计", "云原生", "微服务", "高并发设计"],
    standardJobId: "job-sys-arch",
    updatedAt: "2026-06-28",
  },
  {
    id: "ej-006",
    name: "前端开发工程师",
    department: "研发中心",
    level: "P2",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 53,
    avgMatch: 81,
    city: "杭州",
    salary: "15-25K",
    headcount: 4,
    education: "本科",
    experience: "3-5年",
    skills: ["Vue3", "TypeScript", "Element Plus", "Vite", "Node.js"],
    standardJobId: "job-frontend",
    updatedAt: "2026-07-15",
  },
  {
    id: "ej-007",
    name: "产品经理",
    department: "产品部",
    level: "P3",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 38,
    avgMatch: 76,
    city: "北京",
    salary: "20-35K",
    headcount: 2,
    education: "本科",
    experience: "5-10年",
    skills: ["需求分析", "原型设计", "数据分析", "用户研究"],
    standardJobId: "job-pm",
    updatedAt: "2026-07-14",
  },
  {
    id: "ej-008",
    name: "测试工程师",
    department: "质量保障部",
    level: "P1",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 29,
    avgMatch: 72,
    city: "杭州",
    salary: "12-18K",
    headcount: 3,
    education: "本科",
    experience: "1-3年",
    skills: ["自动化测试", "Selenium", "Python", "接口测试", "Jmeter"],
    standardJobId: "job-qa",
    updatedAt: "2026-07-13",
  },
  {
    id: "ej-009",
    name: "运维工程师",
    department: "基础架构部",
    level: "P2",
    status: "paused",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 18,
    avgMatch: 75,
    city: "上海",
    salary: "16-24K",
    headcount: 2,
    education: "本科",
    experience: "3-5年",
    skills: ["Kubernetes", "Docker", "CI/CD", "Prometheus", "Linux"],
    standardJobId: "job-devops",
    updatedAt: "2026-07-06",
  },
  {
    id: "ej-010",
    name: "UI/UX设计师",
    department: "设计中心",
    level: "P2",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 42,
    avgMatch: 80,
    city: "广州",
    salary: "15-22K",
    headcount: 2,
    education: "本科",
    experience: "3-5年",
    skills: ["Figma", "Sketch", "交互设计", "视觉设计", "用户研究"],
    standardJobId: "job-design",
    updatedAt: "2026-07-11",
  },
  {
    id: "ej-011",
    name: "算法工程师",
    department: "AI创新部",
    level: "P4",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "optimization",
    applicants: 57,
    avgMatch: 85,
    city: "杭州",
    salary: "35-55K",
    headcount: 1,
    education: "硕士",
    experience: "5-10年",
    skills: ["深度学习", "NLP", "PyTorch", "模型训练", "分布式训练"],
    standardJobId: "job-algo",
    updatedAt: "2026-07-16",
  },
  {
    id: "ej-012",
    name: "数据分析师",
    department: "数据平台部",
    level: "P1",
    status: "draft",
    scope: "global",
    sourceType: "manual",
    applicants: 0,
    avgMatch: 0,
    city: "北京",
    salary: "14-20K",
    headcount: 2,
    education: "本科",
    experience: "1-3年",
    skills: ["SQL", "Python", "数据可视化", "统计分析", "Tableau"],
    standardJobId: "job-data-analyst",
    updatedAt: "2026-07-03",
  },
  {
    id: "ej-013",
    name: "交互设计师",
    department: "设计中心",
    level: "P2",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 31,
    avgMatch: 78,
    city: "深圳",
    salary: "16-24K",
    headcount: 2,
    education: "本科",
    experience: "3-5年",
    skills: ["交互设计", "Axure", "用户旅程图", "可用性测试", "设计系统"],
    standardJobId: "job-ixd",
    updatedAt: "2026-07-09",
  },
  {
    id: "ej-014",
    name: "项目经理",
    department: "项目管理部",
    level: "P3",
    status: "closed",
    scope: "enterprise",
    sourceType: "manual",
    applicants: 24,
    avgMatch: 83,
    city: "杭州",
    salary: "22-35K",
    headcount: 1,
    education: "本科",
    experience: "5-10年",
    skills: ["PMP", "敏捷管理", "风险管理", "跨部门协调"],
    standardJobId: "job-pjm",
    updatedAt: "2026-06-20",
  },
  {
    id: "ej-015",
    name: "安全工程师",
    department: "安全保障部",
    level: "P3",
    status: "recruiting",
    scope: "enterprise",
    sourceType: "emerging",
    applicants: 35,
    avgMatch: 77,
    city: "上海",
    salary: "25-38K",
    headcount: 2,
    education: "本科",
    experience: "5-10年",
    skills: ["渗透测试", "安全审计", "WAF", "漏洞挖掘", "应急响应"],
    standardJobId: "job-security",
    updatedAt: "2026-07-17",
  },
];

// -------------------------------------------------------------
// 十、人才管理 - 候选人列表与诊断
// -------------------------------------------------------------
export const candidates = [
  {
    id: "cand-001",
    name: "李明",
    applyJob: "AI应用工程师",
    applyJobId: "ej-002",
    parseStatus: "success", // success / failed / parsing
    matchScore: 88,
    skillCoverage: 82,
    gaps: ["向量数据库", "模型微调", "服务网格"],
    stage: "screening", // screening / interview / candidate / rejected
    conclusion: "strong", // strong / recommend / pending / reject
  },
  {
    id: "cand-002",
    name: "王静",
    applyJob: "AI应用工程师",
    applyJobId: "ej-002",
    parseStatus: "success",
    matchScore: 76,
    skillCoverage: 70,
    gaps: ["RAG检索增强", "智能体开发"],
    stage: "interview",
    conclusion: "recommend",
  },
  {
    id: "cand-003",
    name: "陈阳",
    applyJob: "工业数据工程师",
    applyJobId: "ej-003",
    parseStatus: "success",
    matchScore: 64,
    skillCoverage: 58,
    gaps: ["时序数据库", "OPC UA", "边缘计算"],
    stage: "candidate",
    conclusion: "pending",
  },
  {
    id: "cand-004",
    name: "赵磊",
    applyJob: "Java开发工程师",
    applyJobId: "ej-001",
    parseStatus: "parsing",
    matchScore: 0,
    skillCoverage: 0,
    gaps: [],
    stage: "screening",
    conclusion: "pending",
  },
];

// 候选人诊断详情（按候选人 id 索引）
export const candidateDiagnosis = {
  "cand-001": {
    id: "cand-001",
    name: "李明",
    resumeUrl: "#",
    resumeName: "李明-AI应用工程师-简历.pdf",
    profile: {
      currentTitle: "高级算法工程师",
      experience: "5年",
      education: "硕士 · 计算机科学",
      location: "合肥",
      expectedSalary: "25-35K",
      phone: "138****6621",
      email: "liming@example.com",
    },
    skillTags: [
      { name: "Python", confidence: 95 },
      { name: "大模型应用", confidence: 92 },
      { name: "RAG检索增强", confidence: 85 },
      { name: "Prompt工程", confidence: 78 },
      { name: "向量数据库", confidence: 62 },
    ],
    projects: [
      { name: "企业知识库智能问答系统", match: 90 },
      { name: "智能客服机器人", match: 82 },
    ],
    radar: {
      indicators: [
        { name: "必备技能", max: 100 },
        { name: "加分技能", max: 100 },
        { name: "工作经验", max: 100 },
        { name: "项目经历", max: 100 },
        { name: "学历证书", max: 100 },
      ],
      candidate: [88, 72, 80, 90, 85],
      requirement: [90, 70, 75, 80, 80],
    },
    coverage: { full: 60, partial: 22, none: 12, transfer: 6 },
    topSkills: [
      { name: "Python", candidate: 92, requirement: 90 },
      { name: "大模型应用", candidate: 90, requirement: 90 },
      { name: "RAG检索增强", candidate: 85, requirement: 85 },
      { name: "向量数据库", candidate: 62, requirement: 78 },
      { name: "Prompt工程", candidate: 78, requirement: 75 },
    ],
    dimensions: [
      { label: "必备技能匹配度", value: 88 },
      { label: "加分技能匹配度", value: 72 },
      { label: "工作经验匹配度", value: 80 },
      { label: "项目经历匹配度", value: 90 },
      { label: "学历证书匹配度", value: 85 },
      { label: "岗位级别匹配度", value: 82 },
    ],
    fullMatch: ["Python", "大模型应用", "RAG检索增强", "Prompt工程"],
    partialMatch: ["向量数据库"],
    noMatch: [{ name: "模型微调", advice: "建议学习 LoRA/PEFT 微调实践" }],
    transferSkills: [{ name: "深度学习", note: "可迁移至模型微调方向" }],
    gapNote: "候选人大模型应用能力突出，向量数据库工程化经验略有欠缺。",
    remarks: [
      { author: "招聘负责人", date: "2026-07-16", content: "简历质量高，项目匹配度好，建议进入面试。" },
    ],
  },
};

// -------------------------------------------------------------
// 十一、企业设置 - 组织体系
// -------------------------------------------------------------
export const organizationData = {
  departments: [
    {
      id: "d1",
      label: "研发中心",
      owner: "张伟",
      children: [
        { id: "d1-1", label: "后端组", owner: "李强" },
        { id: "d1-2", label: "前端组", owner: "王芳" },
        { id: "d1-3", label: "AI创新部", owner: "陈明" },
      ],
    },
    {
      id: "d2",
      label: "智能制造事业部",
      owner: "刘洋",
      children: [{ id: "d2-1", label: "数据平台部", owner: "孙丽" }],
    },
  ],
  levels: [
    { level: "P1", requirement: "初级，能在指导下完成开发任务", standardLevel: "初级" },
    { level: "P2", requirement: "中级，能独立负责子模块", standardLevel: "中级" },
    { level: "P3", requirement: "高级，能负责子系统设计", standardLevel: "高级" },
    { level: "P4", requirement: "资深，能主导系统架构", standardLevel: "专家" },
  ],
};
