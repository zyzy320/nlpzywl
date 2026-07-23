/**
 * 企业端 - 岗位洞察 API（真实后端）
 */
import request from "@/utils/request";
import { emergingJobs } from "@/mock/enterpriseData";
import { mockResponse } from "./_mock";

// 获取行业分类标签
export function getIndustryCategories() {
  return request({ url: "/enterprise/insights/industries", method: "get" });
}

// 获取趋势洞察数据
export function getTrendInsights() {
  return request({ url: "/enterprise/insights/trends", method: "get" })
    .then(res => res.data); // 解包 AjaxResult，提取实际数据
}

// 获取企业个性化的新兴岗位列表
export function getEmergingJobs(preferences = {}) {
  const {
    focusIndustries = [],
    businessScenarios = [],
    technologyKeywords = [],
    excludedKeywords = [],
    regions = [],
    lookbackDays = 30,
    minGrowth = 0,
    minConfidence = 0,
  } = preferences;

  const directionKeywords = [...businessScenarios, ...technologyKeywords]
    .map((item) => item.trim().toLowerCase())
    .filter(Boolean);
  const excluded = excludedKeywords
    .map((item) => item.trim().toLowerCase())
    .filter(Boolean);
  const now = Date.now();

  const list = emergingJobs.filter((job) => {
    if (job.heatGrowth < minGrowth || job.confidence < minConfidence)
      return false;

    const updatedAt = new Date(job.updatedAt).getTime();
    const ageInDays = Math.floor((now - updatedAt) / 86400000);
    if (Number.isFinite(ageInDays) && ageInDays > lookbackDays) return false;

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

    const hasDirectionSettings =
      focusIndustries.length || directionKeywords.length;
    const industryMatched = focusIndustries.includes(job.industry);
    const directionMatched = directionKeywords.some((keyword) =>
      searchable.includes(keyword),
    );
    if (hasDirectionSettings && !industryMatched && !directionMatched)
      return false;

    if (regions.length) {
      const recruitingCities = (job.recruitingCompanies?.samples || []).map(
        (item) => item.city,
      );
      if (!regions.some((region) => recruitingCities.includes(region)))
        return false;
    }

    return true;
  });

  return mockResponse(list);
}

// 获取单个新兴岗位详情
export function getEmergingJobDetail(id) {
  return request({ url: "/enterprise/insights/emerging/" + id, method: "get" })
    .then(res => res.data); // 解包 AjaxResult
}

// 获取单个新兴岗位的知识图谱数据
export function getEmergingJobGraph(id) {
  return request({
    url: "/enterprise/insights/emerging/" + id + "/graph",
    method: "get",
  }).then(res => res.data); // 解包 AjaxResult
}