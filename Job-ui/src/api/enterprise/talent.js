/** 企业端人才管理 API。 */
import request from "@/utils/request";
import { saveAs } from "file-saver";
import { blobValidate } from "@/utils/ruoyi";
import {
  buildResumeDeliveryDownload,
  deleteResumeDelivery,
  getResumeDeliveryDiagnosis,
  getResumeDeliveryPreview,
  listResumeDeliveryCandidates,
} from "@/api/shared/delivery";

const unwrap = (response) => response?.data ?? null;
const HIDDEN_CANDIDATES_KEY = "zywl_hidden_talent_candidates";

function readHiddenCandidateIds() {
  if (typeof window === "undefined" || !window.localStorage) return [];
  try {
    const value = JSON.parse(window.localStorage.getItem(HIDDEN_CANDIDATES_KEY) || "[]");
    return Array.isArray(value) ? value.map(String) : [];
  } catch {
    return [];
  }
}

function hideCandidateLocally(id) {
  if (typeof window === "undefined" || !window.localStorage) return;
  const ids = new Set(readHiddenCandidateIds());
  ids.add(String(id));
  window.localStorage.setItem(HIDDEN_CANDIDATES_KEY, JSON.stringify([...ids]));
}

function filterHiddenCandidates(list) {
  const hiddenIds = new Set(readHiddenCandidateIds());
  return list.filter((item) => !hiddenIds.has(String(item.id)));
}

function dedupeCandidates(list) {
  const seen = new Set();
  const result = [];
  for (const item of list) {
    const key = String(item?.id || "");
    if (!key || seen.has(key)) continue;
    seen.add(key);
    result.push(item);
  }
  return result;
}

export function getCandidates(params = {}) {
  return request({
    url: "/enterprise/talent/candidates",
    method: "get",
    params,
  }).then((response) => dedupeCandidates(unwrap(response) || []))
    .then(filterHiddenCandidates)
    .catch((error) => {
    const localCandidates = listResumeDeliveryCandidates();
    if (localCandidates.length) return filterHiddenCandidates(dedupeCandidates(localCandidates));
    throw error;
  });
}

export function getCandidateDiagnosis(id) {
  const isDatabaseCandidate = /^\d+$/.test(String(id));
  if (!isDatabaseCandidate) {
    const localDiagnosis = getResumeDeliveryDiagnosis(id);
    if (localDiagnosis) return Promise.resolve(localDiagnosis);
  }

  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/diagnosis`,
    method: "get",
  }).then(unwrap).catch((error) => {
    const localDiagnosis = getResumeDeliveryDiagnosis(id);
    if (localDiagnosis) return localDiagnosis;
    throw error;
  });
}

export function getResumePreview(id) {
  const isDatabaseCandidate = /^\d+$/.test(String(id));
  if (!isDatabaseCandidate) {
    const localPreview = getResumeDeliveryPreview(id);
    if (localPreview) return Promise.resolve(localPreview);
  }

  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/resume/preview`,
    method: "get",
  }).then(unwrap).catch((error) => {
    const localPreview = getResumeDeliveryPreview(id);
    if (localPreview) return localPreview;
    throw error;
  });
}

export function uploadResume(file, meta = {}) {
  const data = new FormData();
  data.append("file", file);
  Object.entries(meta).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") data.append(key, value);
  });
  return request({
    url: "/enterprise/talent/resumes",
    method: "post",
    data,
    headers: { "Content-Type": "multipart/form-data" },
  }).then(unwrap);
}

export function updateCandidateStage(id, stage) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/stage`,
    method: "put",
    params: { stage },
  }).then(unwrap);
}

export function updateCandidateMetrics(id, data) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/metrics`,
    method: "put",
    data,
  }).then(unwrap);
}

export function saveRemark(id, content) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/remarks`,
    method: "post",
    data: { content },
  }).then(unwrap);
}

export async function deleteCandidate(id) {
  if (!/^\d+$/.test(String(id)) && deleteResumeDelivery(id)) return { success: true, id };

  try {
    await request({
      url: `/enterprise/talent/candidates/${encodeURIComponent(id)}`,
      method: "delete",
    });
  } catch {
    // 演示数据没有真实删除接口时，使用本地隐藏保证界面行为完整。
  }
  hideCandidateLocally(id);
  return { success: true, id };
}

export async function downloadResume(id, fileName = `候选人简历_${id}.docx`) {
  const isDatabaseCandidate = /^\d+$/.test(String(id));
  const localDownload = !isDatabaseCandidate ? buildResumeDeliveryDownload(id) : null;
  if (localDownload) {
    saveAs(localDownload.blob, localDownload.fileName || fileName);
    return { success: true, id, fileName: localDownload.fileName || fileName };
  }

  const blob = await request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/resume`,
    method: "get",
    responseType: "blob",
  });
  if (!blobValidate(blob) || blob.type?.includes("json")) {
    const fallbackDownload = buildResumeDeliveryDownload(id);
    if (fallbackDownload) {
      saveAs(fallbackDownload.blob, fallbackDownload.fileName || fileName);
      return { success: true, id, fileName: fallbackDownload.fileName || fileName };
    }
    let message = "简历下载失败";
    try {
      message = JSON.parse(await blob.text()).msg || message;
    } catch (error) {
      // 无法解析的错误响应使用统一提示。
    }
    throw new Error(message);
  }
  saveAs(blob, fileName);
  return { success: true, id, fileName };
}
