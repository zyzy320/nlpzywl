/**
 * 企业端 - 岗位智能优化 Mock API
 */
import { mockResponse } from "./_mock";
import { optimizationResult, jobStandards } from "@/mock/enterpriseData";

// 获取可选的企业已有岗位（用于顶部选择）
export function getOptimizableJobs() {
  const list = jobStandards.map((j) => ({
    id: j.id,
    name: j.name,
    version: j.versions?.[j.versions.length - 1]?.version || "-",
  }));
  return mockResponse(list);
}

// 生成优化方案（mock：根据业务需求返回预置优化建议，模拟 AI 分析耗时）
export function generateOptimization(payload) {
  // payload: { jobId, requirement } —— 对接后端时作为请求体
  return mockResponse(optimizationResult, { min: 800, max: 1600 });
}

// 保存为新版本（mock：返回保存结果）
export function saveOptimizedVersion(data) {
  return mockResponse({ success: true, versionId: `v-${Date.now()}` });
}
