/**
 * 企业端 - 岗位洞察 Mock API（趋势洞察 + 新兴岗位）
 */
import { mockResponse } from "./_mock";
import {
  trendInsights,
  emergingJobs,
  industryCategories,
  buildEmergingGraph,
} from "@/mock/enterpriseData";

// 获取行业分类标签
export function getIndustryCategories() {
  return mockResponse(industryCategories);
}

// 获取趋势洞察数据（可按行业过滤，此处返回全量由前端过滤）
export function getTrendInsights() {
  return mockResponse(trendInsights);
}

// 获取新兴岗位卡片列表
export function getEmergingJobs() {
  return mockResponse(emergingJobs);
}

// 获取单个新兴岗位详情
export function getEmergingJobDetail(id) {
  const job = emergingJobs.find((item) => item.id === id) || null;
  return mockResponse(job);
}

// 获取单个新兴岗位的知识图谱数据（岗位/行业/技术栈/技能/应用场景）
export function getEmergingJobGraph(id) {
  const job = emergingJobs.find((item) => item.id === id) || null;
  return mockResponse(buildEmergingGraph(job));
}
