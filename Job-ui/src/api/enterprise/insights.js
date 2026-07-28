/**
 * 企业端 - 岗位洞察 API
 */
import { emergingJobs, trendInsights, buildEmergingGraph } from "@/mock/enterpriseData";
import { listPosition } from "@/api/system/position";
import { clone, mockResponse } from "./_mock";
import request from "@/utils/request";

const approvedStatuses = ["published", "approved", "online", "active"];

const parseList = (value) => {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value || typeof value !== "string") return [];
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) return parsed.filter(Boolean);
  } catch (error) {
    // 管理端标签也支持逗号或换行分隔。
  }
  return value.split(/[,，;；\r\n]+/).map((item) => item.trim()).filter(Boolean);
};

const parseContentList = (value) => {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value || typeof value !== "string") return [];
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) return parsed.filter(Boolean);
  } catch (error) {
    // 职责正文保留句内逗号，仅按真实换行交给详情页继续分段。
  }
  return value.split(/[\r\n]+/).map((item) => item.trim()).filter(Boolean);
};

const inferIndustry = (job, tags) => {
  const text = [job.title, ...tags].join(" ");
  if (/AI|人工智能|算法|大模型|机器学习/i.test(text)) return "人工智能";
  if (/工业|制造|设备|自动化/i.test(text)) return "智能制造";
  if (/数据|分析|数据库/i.test(text)) return "大数据";
  if (/云|架构|运维|DevOps/i.test(text)) return "云计算";
  if (/产品|运营/i.test(text)) return "数字化运营";
  return "新兴技术";
};

const normalizePublishedPosition = (job, index) => {
  const tags = [...new Set([...parseList(job.tags), ...parseList(job.requirements)])].slice(0, 6);
  const industry = inferIndustry(job, tags);
  const score = Number(job.emergingScore || job.qualityScore || 70 + (index % 4) * 6);
  const company = job.company || "平台认证企业";
  return {
    id: `admin-position-${job.id}`,
    sourceId: job.id,
    sourceType: "emerging",
    adminPublished: true,
    status: job.status,
    name: job.title || "新兴岗位",
    company,
    location: job.location || "全国",
    salary: job.salary || "薪资面议",
    industry,
    heatGrowth: Math.max(18, score),
    techs: tags.length ? tags : [industry, "数字化", "复合能力"],
    scenario: job.introduction || job.jd || `${company}发布的${job.title || "新兴岗位"}，面向企业数字化业务场景。`,
    scenarios: [],
    responsibilities: parseContentList(job.jd),
    requiredSkills: tags,
    preferredSkills: [],
    source: job.source || "管理端发布",
    confidence: Number(job.qualityScore || 88),
    updatedAt: job.publishDate || job.updateTime || job.createdAt || "",
    recruitingCompanies: {
      count: 1,
      samples: [{ name: company, city: job.location || "全国", salary: job.salary || "薪资面议" }],
    },
  };
};

// 获取行业分类标签
export function getIndustryCategories() {
  return mockResponse([]);
}

// 获取趋势洞察数据
export function getTrendInsights() {
  return mockResponse(trendInsights);
}

// 获取企业个性化的新兴岗位列表
export async function getEmergingJobs(preferences = {}) {
  const {
    excludedKeywords = [],
  } = preferences;

  const excluded = excludedKeywords
    .map((item) => item.trim().toLowerCase())
    .filter(Boolean);

  const fallbackList = emergingJobs.filter((job) => {
    const storedStatus = typeof window !== "undefined"
      ? window.localStorage.getItem(`job-platform:position-status:${job.id}`)
      : null;
    const status = storedStatus || job.status || "published";
    if ((job.sourceType || "emerging") !== "emerging" || !approvedStatuses.includes(status)) {
      return false;
    }
    return true;
  });

  let publishedList = [];
  try {
    const response = await listPosition({ pageNum: 1, pageSize: 60 });
    const rows = response?.rows || response?.data?.rows || response?.data || [];
    publishedList = (Array.isArray(rows) ? rows : [])
      .filter((job) => approvedStatuses.includes(job.status))
      .map(normalizePublishedPosition);
  } catch (error) {
    console.warn("管理端发布岗位加载失败，使用新兴岗位数据兜底:", error);
  }

  const seenNames = new Set(publishedList.map((job) => job.name));
  const merged = [
    ...publishedList,
    ...fallbackList.filter((job) => !seenNames.has(job.name)),
  ];

  const list = merged.filter((job) => {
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

// 获取单个新兴岗位详情
export function getEmergingJobDetail(id) {
  const job = emergingJobs.find((j) => j.id === id) || emergingJobs[0] || null;
  return mockResponse(job);
}

// 获取单个新兴岗位的知识图谱数据
export function getEmergingJobGraph(id) {
  const job = emergingJobs.find((j) => j.id === id) || emergingJobs[0] || null;
  return mockResponse(buildEmergingGraph(job));
}

// 获取技能词云数据（MySQL 真实数据）
export function getSkillWordCloud() {
  return request({ url: "/enterprise/insights/skill-wordcloud", method: "get" });
}
