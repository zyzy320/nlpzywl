export const capabilityEvolutionJobs = [
  {
    id: 101,
    name: 'Java开发工程师',
    industry: '软件研发',
    versions: [
      { id: 'java-2026-05', label: '2026年5月版', date: '2026-05-01', evidenceCount: 18 },
      { id: 'java-2026-06', label: '2026年6月版', date: '2026-06-01', evidenceCount: 24 },
      { id: 'java-2026-08', label: '2026年8月版', date: '2026-08-01', evidenceCount: 31, current: true },
    ],
    comparisons: {
      'java-2026-05:java-2026-08': [
        { skill: 'Kubernetes', type: 'added', from: null, to: 72, evidenceCount: 6, note: '云原生部署能力开始成为中高级岗位的明确要求' },
        { skill: 'AI辅助开发', type: 'added', from: null, to: 64, evidenceCount: 5, note: '代码生成、智能调试和研发提效相关要求增加' },
        { skill: '微服务', type: 'promoted', from: 58, to: 84, evidenceCount: 14, note: '由加分项转为多数样本中的必备能力' },
        { skill: 'Docker', type: 'promoted', from: 61, to: 79, evidenceCount: 12, note: '从环境经验升级为交付链路必备技能' },
        { skill: 'Spring Cloud', type: 'up', from: 58, to: 82, evidenceCount: 16, note: '在分布式系统岗位中的出现频率明显上升' },
        { skill: 'Redis', type: 'up', from: 62, to: 76, evidenceCount: 18, note: '高并发和缓存治理要求提高' },
        { skill: 'JSP', type: 'removed', from: 52, to: null, evidenceCount: 3, note: '最新样本中已很少观察到该技能' },
        { skill: 'MyBatis', type: 'down', from: 75, to: 61, evidenceCount: 11, note: '仍为常用技能，但对岗位区分度下降' },
      ],
      'java-2026-06:java-2026-08': [
        { skill: 'AI辅助开发', type: 'added', from: null, to: 64, evidenceCount: 5, note: '研发提效能力成为新的岗位关注点' },
        { skill: '微服务', type: 'promoted', from: 70, to: 84, evidenceCount: 14, note: '由加分能力升级为必备能力' },
        { skill: 'Spring Cloud', type: 'up', from: 71, to: 82, evidenceCount: 16, note: '出现频率继续上升' },
        { skill: 'JSP', type: 'removed', from: 38, to: null, evidenceCount: 3, note: '本期未再观察到稳定需求' },
      ],
    },
  },
  {
    id: 102,
    name: 'AI应用工程师',
    industry: '人工智能',
    versions: [
      { id: 'ai-2026-05', label: '2026年5月版', date: '2026-05-01', evidenceCount: 13 },
      { id: 'ai-2026-08', label: '2026年8月版', date: '2026-08-01', evidenceCount: 27, current: true },
    ],
    comparisons: {
      'ai-2026-05:ai-2026-08': [
        { skill: 'Agent开发', type: 'added', from: null, to: 86, evidenceCount: 17, note: '智能体编排成为核心岗位能力' },
        { skill: 'RAG', type: 'promoted', from: 63, to: 91, evidenceCount: 21, note: '由加分项转为必备项' },
        { skill: '向量数据库', type: 'up', from: 51, to: 78, evidenceCount: 15, note: '知识检索场景需求上升' },
        { skill: '传统NLP', type: 'down', from: 74, to: 49, evidenceCount: 8, note: '独立出现频率下降，更多融入大模型应用栈' },
      ],
    },
  },
];

export const evidenceSamples = {
  Kubernetes: [
    { company: '云启科技', source: '企业官网', date: '2026-07-28', title: 'Java云原生开发工程师', excerpt: '负责容器化部署与Kubernetes集群环境下的服务治理。' },
    { company: '星河数据', source: '招聘平台', date: '2026-07-19', title: '高级Java工程师', excerpt: '熟悉Docker、Kubernetes及持续交付流程。' },
  ],
  微服务: [
    { company: '智联工业', source: '企业官网', date: '2026-07-30', title: 'Java微服务工程师', excerpt: '具备微服务拆分、治理和高可用架构实践经验。' },
    { company: '数海网络', source: '招聘平台', date: '2026-07-16', title: 'Java后端开发', excerpt: '微服务架构经验由优先条件调整为岗位必备要求。' },
  ],
};
