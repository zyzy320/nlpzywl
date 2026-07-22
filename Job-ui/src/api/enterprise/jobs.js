/**
 * 企业端 - 岗位发布 Mock API
 * -------------------------------------------------------------
 * 岗位列表 = 静态 mock 岗位 + 草稿 Store 中的草稿（单一数据源）。
 * 草稿的增删改统一走 enterpriseJobDraft Store，本文件仅负责读取聚合。
 */
import { mockResponse } from "./_mock";
import { enterpriseJobs, jobStandards } from "@/mock/enterpriseData";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

// 将草稿 Store 记录转换为岗位卡片结构
function draftToJobCard(d) {
  const status = d.status || "draft";
  const published = status !== "draft";
  return {
    id: d.id,
    name: d.name,
    department: d.department || "待定",
    level: d.level || "P2",
    status,
    scope: "enterprise",
    sourceType: d.sourceType || "manual",
    applicants: published ? d.applicants || 0 : 0,
    avgMatch: published ? d.avgMatch || 0 : 0,
    city: d.city || "待定",
    salary: d.salary || "薪资面议",
    headcount: d.headcount || 1,
    education: d.education || "本科",
    experience: "不限",
    // 技能可能是字符串或 {name} 对象（来源不同），统一成字符串展示
    skills: (d.requiredSkills || [])
      .map((s) => (typeof s === "string" ? s : s?.name))
      .filter(Boolean)
      .slice(0, 5),
    standardJobId: d.sourceId || "",
    updatedAt: d.updatedAt,
    isDraft: !published, // 仅草稿标记来源于草稿 Store（供删除逻辑），已发布视为正式岗位
  };
}

// 获取企业岗位列表（草稿 Store 优先展示在前）
export function getEnterpriseJobs() {
  const draftStore = useEnterpriseJobDraftStore();
  const drafts = draftStore.drafts.map(draftToJobCard);
  return mockResponse([...drafts, ...enterpriseJobs]);
}

// 获取单个企业岗位详情（合并对应的能力标准信息）
export function getEnterpriseJobDetail(id) {
  const draftStore = useEnterpriseJobDraftStore();
  const draft = draftStore.getById(id);
  if (draft) {
    return mockResponse({ job: draftToJobCard(draft), standard: null });
  }
  const job = enterpriseJobs.find((item) => item.id === id) || null;
  const standard = job
    ? jobStandards.find((s) => s.id === job.standardJobId) || null
    : null;
  return mockResponse({ job, standard });
}

// 获取可用于发布的岗位标准下拉（平台标准 / 企业自定义 / 已优化版本）
export function getJobOptions() {
  const list = jobStandards.map((j) => ({
    id: j.id,
    name: j.name,
    scope: j.scope,
    type: j.type,
  }));
  return mockResponse(list);
}

// 保存草稿（写入草稿 Store，返回 draftId）
export function saveJobDraft(data) {
  const draftStore = useEnterpriseJobDraftStore();
  const id = draftStore.saveDraft(data);
  return mockResponse({ success: true, id });
}

// 发布 / 暂停 / 关闭岗位（action: publish / pause / close）
// 草稿 Store 中的记录：直接更新其状态并持久化（发布→招聘中 / 暂停 / 关闭）
export function updateJobStatus(id, action) {
  const draftStore = useEnterpriseJobDraftStore();
  const draft = draftStore.getById(id);
  if (draft) {
    const nextStatus = action === "publish" ? "recruiting" : action === "pause" ? "paused" : "closed";
    draftStore.saveDraft({ ...draft, status: nextStatus });
  }
  return mockResponse({ success: true, id, action });
}

// 删除草稿岗位（从草稿 Store 移除）
export function deleteJob(id) {
  const draftStore = useEnterpriseJobDraftStore();
  if (draftStore.getById(id)) {
    draftStore.removeDraft(id);
  }
  return mockResponse({ success: true, id });
}

// 发布预览（mock：模拟推荐候选人数与招聘难度）
export function getPublishPreview(id) {
  return mockResponse({
    recommendCount: Math.floor(Math.random() * 40) + 10,
    difficulty: ["简单", "中等", "困难"][Math.floor(Math.random() * 3)],
  });
}
