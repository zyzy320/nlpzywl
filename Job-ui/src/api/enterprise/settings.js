/**
 * 企业端 - 企业设置 Mock API（企业画像 + 组织体系）
 */
import { mockResponse } from "./_mock";
import {
  enterprises,
  currentEnterpriseId,
  organizationData,
  platformJobTemplates,
  enterpriseJobs,
  industryCategories,
} from "@/mock/enterpriseData";

// 获取当前企业画像（数据隔离：仅返回当前企业）
export function getEnterpriseProfile() {
  const profile =
    enterprises.find((e) => e.id === currentEnterpriseId) || enterprises[0];
  return mockResponse(profile);
}

// 获取行业分类可选项
export function getIndustryOptions() {
  return mockResponse(industryCategories);
}

// 保存企业画像（草稿或正式）
export function saveEnterpriseProfile(data) {
  return mockResponse({ success: true });
}

// 获取组织体系数据（部门树 / 岗位映射 / 职级映射）
export function getOrganization() {
  return mockResponse(organizationData);
}

// 获取平台岗位模板（一键导入）
export function getPlatformJobTemplates() {
  return mockResponse(platformJobTemplates);
}

// 获取企业已有岗位（供组织体系岗位列表编辑）
export function getEnterpriseJobList() {
  const list = enterpriseJobs.map((j) => ({
    id: j.id,
    name: j.name,
    department: j.department,
    level: j.level,
  }));
  return mockResponse(list);
}

// 保存组织体系
export function saveOrganization(data) {
  return mockResponse({ success: true });
}
