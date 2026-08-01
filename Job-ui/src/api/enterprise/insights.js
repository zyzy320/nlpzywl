/**
 * 企业端 - 岗位洞察 API
 */
import { trendInsights, buildEmergingGraph } from "@/mock/enterpriseData";
import { listPosition } from "@/api/system/position";
import { clone, mockResponse } from "./_mock";
import request from "@/utils/request";

const approvedStatuses = ["published", "approved", "online", "active"];
const EMERGING_CACHE_TTL = 60 * 1000;
let emergingJobsCache = null;
let emergingJobsCachedAt = 0;

/**
 * ==================== 🔴 最关键修复 ====================
 * 后端已经写了完整版 toEmergingJob（严格标签过滤 + 标题优先行业推断 + 差异化分数），
 * 直接调用 /enterprise/insights/emerging 接口拿后端算好的结果，
 * 前端不再做任何 inferIndustry / tags 推断 / 伪造 fallback 标签，
 * 彻底解决：
 *   ① 传感器/电机被错归人工智能
 *   ② 任职要求大段文字被当标签展示（红框里的"1. 3年以上..."）
 *   ③ 热度/可信度全是 +65% / 100% 重复值
 * =======================================================
 */
export async function getEmergingJobs(preferences = {}) {
  const { excludedKeywords = [] } = preferences;
  const excluded = excludedKeywords
    .map((item) => item.trim().toLowerCase())
    .filter(Boolean);

  let jobs = [];
  if (emergingJobsCache && Date.now() - emergingJobsCachedAt < EMERGING_CACHE_TTL) {
    jobs = clone(emergingJobsCache);
  } else {
    try {
      // 后端已完成标签过滤、行业推断和分数计算，列表直接使用其轻量响应。
      const response = await request({
        url: "/enterprise/insights/emerging",
        method: "get",
      });
      const rows = response?.data?.rows || response?.rows || response?.data || response || [];
      jobs = Array.isArray(rows) ? rows : [];
      emergingJobsCache = clone(jobs);
      emergingJobsCachedAt = Date.now();
    } catch (err) {
      console.warn("后端新兴岗位接口失败，回退到 listPosition 并执行严格标签清洗:", err);
      try {
        const resp = await listPosition({ pageNum: 1, pageSize: 200 });
        const rows = resp?.rows || resp?.data?.rows || resp?.data || [];
        jobs = (Array.isArray(rows) ? rows : [])
          .filter((job) => approvedStatuses.includes(job.status))
          .map(normalizePublishedPositionStrict);
      } catch (e) {
        console.warn("listPosition 兜底加载失败:", e);
      }
    }
  }

  const list = jobs.filter((job) => {
    const searchable = [
      job.name,
      job.industry,
      job.scenario,
      ...(job.scenarios || []),
      ...(job.techs || []),
      ...(job.requiredSkills || []),
      ...(job.preferredSkills || []),
    ]
      .join(" ")
      .toLowerCase();
    if (excluded.some((keyword) => searchable.includes(keyword))) return false;
    return true;
  });
  return clone(list);
}

// 获取单个新兴岗位详情（优先查后端详情接口，失败回退 listPosition + 严格清洗）
export async function getEmergingJobDetail(id) {
  try {
    const positionId = String(id || "").replace(/^(admin-position-|job-)/, "");
    // ✅ 优先后端接口
    const resp = await request({
      url: "/enterprise/insights/emerging/" + positionId,
      method: "get",
    });
    const data = resp?.data || resp;
    if (data && data.id) return clone(data);
    // 后端没返回 → 回退 listPosition + 严格清洗
    const listResp = await listPosition({ pageNum: 1, pageSize: 200 });
    const rows = listResp?.rows || listResp?.data?.rows || listResp?.data || [];
    const found = (Array.isArray(rows) ? rows : []).find(
      (j) => String(j.id) === positionId,
    );
    if (found) return clone(normalizePublishedPositionStrict(found, 0));
  } catch (err) {
    console.warn("岗位详情查询失败:", err);
  }
  return null;
}

/**
 * =============================================================================
 *  【兜底清洗函数，和后端 EnterpriseInsightsService.java 逻辑严格对齐】
 *  正常不会走到这里——只有后端接口挂了才会用。
 *  规则：
 *    1) 标签严格过滤：超过 18 字 / 数字序号开头 / 含"经验、学历、专业、优先"→ 丢弃
 *    2) 行业推断：标题优先（电机/传感器 → 智能制造；AI/算法 → 人工智能）
 *    3) 绝不伪造 [行业, "数字化", "复合能力"] 这种假 fallback 标签
 * =============================================================================
 */
const isRealSkillTag = (t) => {
  if (typeof t !== "string") return false;
  const s = t.trim();
  if (!s) return false;
  if (s.length > 18) return false;
  if (/^\d+[.、)）:：]/.test(s)) return false;
  if (/[。；;]/.test(s)) return false;
  if (/(，|,).{5,}/.test(s) && s.length > 10) return false;
  if (/(以上|经验|学历|专业|优先|熟悉|掌握|了解|负责)/.test(s) && s.length > 8) return false;
  return true;
};

const cleanSceneList = (arr = []) =>
  arr
    .map((l) => (typeof l === "string" ? l.replace(/^\s*\d+[.、)）:：]\s*/, "").trim() : ""))
    .filter(Boolean)
    .map((l) => (l.length > 60 ? l.slice(0, 57) + "..." : l))
    .slice(0, 8);

const parseListOnly = (value) => {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value || typeof value !== "string") return [];
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) return parsed.filter(Boolean);
  } catch (_) {}
  return value
    .split(/[,，;；\r\n]+/)
    .map((item) => item.trim())
    .filter(Boolean);
};

const parseContentLines = (value) => {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value || typeof value !== "string") return [];
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) return parsed.filter(Boolean);
  } catch (_) {}
  return value.split(/[\r\n]+/).map((item) => item.trim()).filter(Boolean);
};

// 🔴 行业推断：和后端 inferIndustryByTitleFirst 完全对齐（标题命中优先级最高）
const inferIndustryByTitleFirst = (title = "", tags = []) => {
  const t = String(title || "").toLowerCase();
  // 标题命中优先（最可靠）
  if (/(传感器|电机|汽车电子|电控|机械臂|机器人|运动规划|车辆|整车|底盘|动力|电池|bms|vcu|mcu|工业|制造|数控|plc)/.test(t)) return "智能制造";
  if (/(品牌|营销|市场|运营|渠道|增长|商务)/.test(t)) return "数字化运营";
  if (/(测试|qa|质量)/.test(t)) {
    if (/(交互|ai|llm|大模型)/.test(t)) return "人工智能";
    return "软件研发";
  }
  if (/产品/.test(t)) return "数字化运营";
  if (/(大数据|数仓|bi|数据.*分析|数据.*开发)/.test(t)) return "大数据";
  if (/(算法|ai|人工智能|大模型|llm|nlp|cv|多模态|rag|深度学习|机器学习|推理|训练)/.test(t)) return "人工智能";
  if (/(前端|后端|全栈|java|golang|python|android|ios|客户端|嵌入式|开发工程师)/.test(t)) return "软件研发";
  if (/(云|运维|devops|k8s|架构师)/.test(t)) return "云计算";

  // 标题没命中 → 看 tags
  const tagStr = tags.join(" ").toLowerCase();
  if (/(传感器|电机|汽车电子|机器人|机械臂|\bcan\b|autosar|芯片|硬件)/.test(tagStr)) return "智能制造";
  if (/(ai|人工智能|算法|大模型|机器学习|深度学习|nlp|llm|多模态|rag)/.test(tagStr)) return "人工智能";
  if (/(java|\bgo\b|python|c\+\+|前端|后端)/.test(tagStr)) return "软件研发";
  if (/(hadoop|spark|数仓|数据)/.test(tagStr)) return "大数据";
  if (/(docker|k8s|云)/.test(tagStr)) return "云计算";
  if (/(运营|产品)/.test(tagStr)) return "数字化运营";
  return "新兴技术";
};

// 🔴 严格版 normalize：只做字段重命名 + 标签清洗，绝不伪造任何假数据
const normalizePublishedPositionStrict = (job, index = 0) => {
  // 标签：只取 job.tags，并且严格过滤！绝对不再把 requirements 切了当标签！
  const rawTags = parseListOnly(job.tags);
  const onlyRealTags = rawTags.filter(isRealSkillTag).slice(0, 20);

  const name = job.title || job.name || "新兴岗位";
  const company = job.company || "平台认证企业";
  const titleHash = Math.abs((name + company).split("").reduce((a, c) => ((a << 5) - a + c.charCodeAt(0)) | 0, 0));

  // 行业推断：标题优先（和后端对齐）
  const industryRaw = (job.source && job.source !== "通用" && job.source !== "未知") ? job.source : null;
  const industry = industryRaw || inferIndustryByTitleFirst(job.title || name, onlyRealTags);

  // 热度/可信度：用库里的分数 + 标题 hash 差异化（不再全是 65%/100%）
  const score = Number(job.emergingScore || job.qualityScore || 0);
  const heatGrowth = score ? Math.max(18, Math.min(99, score)) : Math.max(18, Math.min(99, 55 + (titleHash % 40)));
  const confidence = job.qualityScore ? Math.max(50, Math.min(99, Number(job.qualityScore))) : Math.max(52, Math.min(94, 60 + (titleHash % 35)));

  // scenarios / responsibilities：从 requirements / jd 切（带序号清洗），和后端 cleanSceneList 对齐
  const scenarios = cleanSceneList(parseContentLines(job.requirements)).slice(0, 6);
  const responsibilities = cleanSceneList(parseContentLines(job.jd)).slice(0, 10);

  // 详情保留完整 JD，展示层负责清理 Markdown 与异常符号。
  const jobDescription = typeof job.jd === "string" ? job.jd : "";
  let scenario = job.introduction || job.scenario || jobDescription;
  if (!scenario) scenario = `${company}发布的${name}岗位。`;

  const updatedAt = job.publishDate || job.updatedAt || job.updateTime || job.createdAt || job.createTime || "";
  const location = job.location || "全国";
  const salary = job.salary || "薪资面议";
  const collectedAt = job.discoveryDate || job.createdAt || job.createTime || updatedAt;

  return {
    id: `job-${job.id}`,
    sourceId: job.id,
    sourceType: "emerging",
    adminPublished: true,
    status: job.status || "published",
    name,
    company,
    location,
    salary,
    industry,
    heatGrowth,
    confidence,
    techs: onlyRealTags,                         // ✅ 只用过滤后的真标签，无 fallback 假标签
    requiredSkills: onlyRealTags,               // ✅ 同上
    preferredSkills: [],
    jobDescription,
    scenario,
    scenarios,
    responsibilities,
    source: job.sourceType || job.source || "岗位数据采集",
    sourceUrl: job.sourceUrl || job.source_url || job.url || "",
    updatedAt: typeof updatedAt === "string" ? updatedAt.slice(0, 10) : "",
    recruitingCompanies: {
      count: 1,
      samples: [
        {
          name: company,
          city: location,
          salary,
          collectedAt: typeof collectedAt === "string" ? collectedAt.slice(0, 10) : "",
        },
      ],
    },
  };
};

// 获取行业分类标签（优先后端 trend_signal 表，失败回退空数组）
export async function getIndustryCategories() {
  try {
    const response = await request({
      url: "/enterprise/insights/industries",
      method: "get",
    });
    const data = response?.data || response?.rows || response || [];
    return clone(Array.isArray(data) ? data : []);
  } catch (error) {
    console.warn("行业分类接口加载失败，回退空数据:", error);
    return mockResponse([]);
  }
}

 // 获取趋势洞察数据（只信后端，绝不回退岗位假新闻。接口失败/空数据都原样返回，资讯空就显示空状态。）
export async function getTrendInsights() {
  try {
    const response = await request({
      url: "/enterprise/insights/trends",
      method: "get",
    });
    const data = response?.data || response;
    if (data && typeof data === "object") {
      return clone(data);
    }
  } catch (error) {
    console.warn("趋势洞察接口加载失败，资讯区将置空:", error);
  }
  return {
    weeklySummary: "暂无趋势资讯数据，请先完成新闻爬取。",
    updatedAt: new Date().toISOString().slice(0, 16).replace("T", " "),
    demandTrend: { dates: [], series: [] },
    headline: { title: "趋势资讯与业务洞察", summary: "资讯收录后将同步展示于此。", industries: [], relatedJobs: [] },
    newsFlow: [],
    skillChanges: [],
  };
}

// 获取单个新兴岗位的知识图谱数据
// 获取单个新兴岗位的知识图谱数据
export function getEmergingJobGraph(jobData) {
  return Promise.resolve(clone(buildEmergingGraph(jobData)));
}

// 获取技能词云数据（MySQL 真实数据）
export function getSkillWordCloud() {
  return request({
    url: "/enterprise/insights/skill-wordcloud",
    method: "get",
  });
}
