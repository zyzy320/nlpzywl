/**
 * 企业端 - 岗位智能优化 Mock API
 */
import { mockResponse } from "./_mock";
import { optimizedJobResult, jobStandards } from "@/mock/enterpriseData";

// 由岗位自身数据合成一份基线「任职要求」，保证每个岗位都有非空、且各不相同的原始要求
function buildBaselineRequirements(j) {
  const eduByLevel = { 初级: "大专及以上", 中级: "本科及以上", 高级: "本科及以上" };
  const expByLevel = { 初级: "1 年以上", 中级: "3 年以上", 高级: "5 年以上" };
  const top = (j.requiredSkills || []).slice(0, 3).map((s) => s.name);
  const reqs = [
    `${eduByLevel[j.level] || "本科及以上"}学历，计算机相关专业，${expByLevel[j.level] || "3 年以上"}相关工作经验`,
  ];
  if (top.length) reqs.push(`熟练掌握 ${top.join("、")} 等核心技能，具备实际项目经验`);
  if (j.softSkills?.length) reqs.push(`具备${j.softSkills.join("、")}等综合素质`);
  if (j.certificates?.length) reqs.push(`持有${j.certificates.map((c) => c.name).join("、")}者优先`);
  return reqs;
}

// 获取可选的企业已有岗位（用于「已有岗位」模式选择）
export function getOptimizableJobs() {
  const list = jobStandards.map((j) => ({
    id: j.id,
    name: j.name,
    version: j.versions?.[j.versions.length - 1]?.version || "-",
    intro: j.description,
    responsibilities: j.responsibilities || [],
    requirements: buildBaselineRequirements(j),
    requiredSkills: (j.requiredSkills || []).map((s) => s.name),
    preferredSkills: (j.preferredSkills || []).map((s) => s.name),
  }));
  return mockResponse(list);
}

/**
 * 生成 AI 优化后的完整岗位内容（扁平结构，右侧可在线编辑）
 * @param {Object} payload { mode, jobId, originJob, requirement, newJob } —— 对接后端时作为请求体
 * 模拟 AI 分析耗时 800-1600ms
 */
export function generateOptimizedJob(payload) {
  // mock：结合入参返回预置优化结果并做关联，真实后端将根据 payload 生成
  const base = JSON.parse(JSON.stringify(optimizedJobResult));
  const merge = (a = [], b = []) => Array.from(new Set([...a, ...b]));

  if (payload?.mode === "existing" && payload.originJob) {
    // 已有岗位：优化结果以「原岗位自身内容」为基础，确保不同岗位结果不同
    const o = payload.originJob;
    base.name = `${o.name}（AI优化）`;
    if (o.intro) {
      base.intro = `${o.intro} 结合业务需求，进一步强化大模型应用与工程落地能力。`;
    }

    // 岗位职责：保留原岗位职责，并追加 1 条与业务需求相关的 AI 增强职责
    base.responsibilities = [
      ...(o.responsibilities || []),
      "结合大模型能力优化现有业务流程，落地知识库与智能体应用场景",
    ];

    // 任职要求：保留原岗位全部要求，仅追加与业务需求相关的 AI 增强项，确保词条不减少
    base.requirements = [
      ...(o.requirements || []),
      "了解大模型应用与 RAG 检索增强，有相关落地经验者优先",
    ];

    // 技能：保留原岗位技能，补充优化建议技能（去重）
    base.requiredSkills = merge(o.requiredSkills, ["大模型应用(LLM)", "RAG检索增强"]);
    base.preferredSkills = merge(o.preferredSkills, ["向量数据库", "智能体(Agent)开发"]);
    base.sources = [`原岗位：${o.name}`, "AI 行业招聘趋势报告 2026"];
  } else if (payload?.mode === "new") {
    // 新建岗位：由 AI 从「岗位描述 + 业务需求」中智能提炼岗位名称（领域 + 角色）
    const desc = (payload.newJob?.desc || "").trim();
    const req = (payload.requirement || "").trim();
    const text = `${desc} ${req}`;

    const domain = /大模型|LLM|智能体|知识库|AI|人工智能/i.test(text)
      ? "大模型应用"
      : /算法|机器学习|深度学习/.test(text)
      ? "算法"
      : /数据|数仓|治理|数据中台/.test(text)
      ? "数据"
      : /前端|web|页面/i.test(text)
      ? "前端"
      : /后端|服务端|微服务|系统集成/.test(text)
      ? "后端"
      : "";
    const role = /架构/.test(text)
      ? "架构师"
      : /算法|机器学习|深度学习/.test(text)
      ? "算法工程师"
      : /产品/.test(text)
      ? "产品经理"
      : /运维|部署|SRE/i.test(text)
      ? "运维工程师"
      : /测试|质量/.test(text)
      ? "测试工程师"
      : "工程师";
    // 领域已包含在角色中时不重复拼接（如「算法」+「算法工程师」→「算法工程师」）
    base.name = domain && !role.startsWith(domain) ? `${domain}${role}` : role || "新建岗位";

    if (desc) {
      base.intro = `${desc}${req ? "，" + req : ""}`;
    }
    base.sources = ["岗位描述输入", "AI 行业招聘趋势报告 2026"];
  }

  return mockResponse(base, { min: 800, max: 1600 });
}

// 保存为新版本（mock：返回保存结果）
export function saveOptimizedVersion(data) {
  return mockResponse({ success: true, versionId: `v-${Date.now()}` });
}
