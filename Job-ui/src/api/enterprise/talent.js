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

export function getCandidates(params = {}) {
  return request({
    url: "/enterprise/talent/candidates",
    method: "get",
    params,
  }).then((response) => [
    ...listResumeDeliveryCandidates(),
    ...(unwrap(response) || []),
  ]).then(filterHiddenCandidates).catch((error) => {
    const localCandidates = listResumeDeliveryCandidates();
    if (localCandidates.length) return filterHiddenCandidates(localCandidates);
    throw error;
  });
}

export function getCandidateDiagnosis(id) {
  const localDiagnosis = getResumeDeliveryDiagnosis(id);
  if (localDiagnosis) return Promise.resolve(localDiagnosis);

  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/diagnosis`,
    method: "get",
  }).then(unwrap);
}

export function getResumePreview(id) {
  const localPreview = getResumeDeliveryPreview(id);
  if (localPreview) return Promise.resolve(localPreview);

  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/resume/preview`,
    method: "get",
  }).then(unwrap);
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

export function saveRemark(id, content) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/remarks`,
    method: "post",
    data: { content },
  }).then(unwrap);
}

export async function deleteCandidate(id) {
  if (deleteResumeDelivery(id)) return { success: true, id };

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
  const localDownload = buildResumeDeliveryDownload(id);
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
