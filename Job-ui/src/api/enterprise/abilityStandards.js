/**
 * 企业端 - 岗位能力标准 Mock API
 */
import { mockResponse } from "./_mock";
import { jobStandards, abilityGraph } from "@/mock/enterpriseData";

// 获取岗位能力标准列表（用于左侧岗位树 / 筛选）
export function getJobStandards() {
  return mockResponse(jobStandards);
}

// 获取单个岗位能力标准详情
export function getJobStandardDetail(id) {
  const job = jobStandards.find((item) => item.id === id) || null;
  return mockResponse(job);
}

// 获取岗位能力图谱（力导向图数据）
export function getAbilityGraph() {
  return mockResponse(abilityGraph);
}

// 基于全局标准创建企业版本（mock：返回复制后的企业岗位对象）
export function createEnterpriseVersion(id) {
  const source = jobStandards.find((item) => item.id === id);
  if (!source) {
    return mockResponse(null);
  }
  const copy = {
    ...source,
    id: `${source.id}-ent-${Date.now()}`,
    type: "custom",
    scope: "enterprise",
    name: `${source.name}（企业版）`,
  };
  return mockResponse(copy);
}
