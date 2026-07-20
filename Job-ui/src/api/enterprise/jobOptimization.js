/**
 * 企业端 - 岗位智能优化 Mock API
 */
import { mockResponse } from "./_mock";
import { optimizedJobResult, jobStandards } from "@/mock/enterpriseData";

// 获取可选的企业已有岗位（用于「已有岗位」模式选择）
export function getOptimizableJobs() {
  const list = jobStandards.map((j) => ({
    id: j.id,
    name: j.name,
    version: j.versions?.[j.versions.length - 1]?.version || "-",
    intro: j.description,
    responsibilities: j.responsibilities || [],
    requiredSkills: (j.requiredSkills || []).map((s) => s.name),
    preferredSkills: (j.preferredSkills || []).map((s) => s.name),
  }));
  return mockResponse(list);
}

/**
 * 生成 AI 优化后的完整岗位内容（扁平结构，右侧可在线编辑）
 * @param {Object} payload { mode, jobId, requirement, newJob } —— 对接后端时作为请求体
 * 模拟 AI 分析耗时 800-1600ms
 */
export function generateOptimizedJob(payload) {
  // mock：结合入参返回预置优化结果；真实后端将根据 payload 生成
  const base = JSON.parse(JSON.stringify(optimizedJobResult));
  if (payload?.newJob?.name) {
    base.name = `${payload.newJob.name}（AI优化）`;
  }
  return mockResponse(base, { min: 800, max: 1600 });
}

// 保存为新版本（mock：返回保存结果）
export function saveOptimizedVersion(data) {
  return mockResponse({ success: true, versionId: `v-${Date.now()}` });
}
