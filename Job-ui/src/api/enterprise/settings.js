/**
 * 企业端 - 企业设置 Mock API（企业画像 + 组织体系）
 */
import { clone, mockResponse } from "./_mock";
import {
  enterprises,
  currentEnterpriseId,
  organizationData,
  enterpriseJobs,
  industryCategories,
} from "@/mock/enterpriseData";

const MANAGEMENT_STORAGE_KEY = "enterprise_management_settings";
const ORGANIZATION_STORAGE_KEY = "enterprise_organization_settings";

const currentProfile =
  enterprises.find((item) => item.id === currentEnterpriseId) || enterprises[0];

const defaultManagementSettings = {
  profile: clone(currentProfile),
  discovery: {
    focusIndustries: [...currentProfile.industry],
    businessScenarios: ["业务流程智能化", "设备预测性维护", "生产运营优化"],
    technologyKeywords: [...currentProfile.tags],
    excludedKeywords: [],
    regions: ["杭州", "上海", "苏州"],
    lookbackDays: 30,
    minGrowth: 50,
    minConfidence: 75,
  },
  recruitment: {
    defaultDepartment: organizationData.departments[0]?.label || "",
    defaultLevel: organizationData.levels[1]?.level || organizationData.levels[0]?.level || "P1",
    defaultCity: "杭州",
    defaultHeadcount: 1,
    defaultEducation: "本科",
    defaultSalary: "20-35K",
    requireApproval: true,
  },
  jobStandard: {
    baseDimensions: ["专业技能", "业务理解", "项目经验", "工具平台", "沟通协作"],
    skillTags: ["大模型", "RAG", "Python", "工业数据治理", "边缘计算"],
    levelRequirementMode: "enterprise",
    responsibilityTemplate:
      "结合企业业务场景拆解岗位职责，明确必备技能、加分技能、交付目标与协作边界。",
    versionReviewRequired: true,
  },
  matching: {
    minMatchScore: 75,
    resumePriority: "match",
    hardRules: ["核心技能至少命中 2 项", "具备相关项目经历"],
    prioritySkills: ["RAG", "工业数据治理", "Python"],
    weights: {
      skill: 40,
      experience: 20,
      project: 20,
      education: 10,
      level: 10,
    },
  },
  notifications: {
    enabled: true,
    frequency: "weekly",
    channels: ["inApp"],
    notifyHighGrowth: true,
    notifyNewMatch: true,
    notifyHighMatchCandidate: true,
    notifyResumeBacklog: true,
  },
};

const readStorage = (key, fallback) => {
  if (typeof localStorage === "undefined") return clone(fallback);
  try {
    const saved = JSON.parse(localStorage.getItem(key) || "null");
    return saved && typeof saved === "object" ? saved : clone(fallback);
  } catch (error) {
    return clone(fallback);
  }
};

const writeStorage = (key, data) => {
  if (typeof localStorage === "undefined") return;
  localStorage.setItem(key, JSON.stringify(data));
};

const mergeManagementSettings = (saved = {}) => ({
  profile: { ...defaultManagementSettings.profile, ...(saved.profile || {}) },
  discovery: { ...defaultManagementSettings.discovery, ...(saved.discovery || {}) },
  recruitment: { ...defaultManagementSettings.recruitment, ...(saved.recruitment || {}) },
  jobStandard: { ...defaultManagementSettings.jobStandard, ...(saved.jobStandard || {}) },
  matching: {
    ...defaultManagementSettings.matching,
    ...(saved.matching || {}),
    weights: {
      ...defaultManagementSettings.matching.weights,
      ...((saved.matching && saved.matching.weights) || {}),
    },
  },
  notifications: { ...defaultManagementSettings.notifications, ...(saved.notifications || {}) },
});

// 获取当前企业画像（数据隔离：仅返回当前企业）
export function getEnterpriseProfile() {
  return getManagementSettings().then((settings) => settings.profile);
}

// 获取行业分类可选项
export function getIndustryOptions() {
  return mockResponse(industryCategories);
}

// 保存企业画像（草稿或正式）
export function saveEnterpriseProfile(data) {
  const settings = mergeManagementSettings(readStorage(MANAGEMENT_STORAGE_KEY, defaultManagementSettings));
  settings.profile = { ...settings.profile, ...clone(data) };
  writeStorage(MANAGEMENT_STORAGE_KEY, settings);
  return mockResponse({ success: true });
}

// 获取企业管理设置（企业画像 / 发现偏好 / 招聘默认项 / 消息提醒）
export function getManagementSettings() {
  const saved = readStorage(MANAGEMENT_STORAGE_KEY, defaultManagementSettings);
  return mockResponse(mergeManagementSettings(saved));
}

// 保存企业管理设置，Mock 阶段使用 localStorage 保证刷新后仍可复用
export function saveManagementSettings(data) {
  const settings = mergeManagementSettings(clone(data));
  writeStorage(MANAGEMENT_STORAGE_KEY, settings);
  return mockResponse({ success: true, data: settings });
}

// 获取组织体系数据（部门树 / 职级体系）
export function getOrganization() {
  const stored = readStorage(ORGANIZATION_STORAGE_KEY, organizationData);
  const organization = clone(stored);
  delete organization.jobMapping;
  return mockResponse(organization);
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
  writeStorage(ORGANIZATION_STORAGE_KEY, clone(data));
  return mockResponse({ success: true });
}
