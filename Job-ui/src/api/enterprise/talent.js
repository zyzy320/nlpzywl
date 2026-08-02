/** 企业端人才管理 API。 */
import request from "@/utils/request";
import { saveAs } from "file-saver";
import { blobValidate } from "@/utils/ruoyi";

const unwrap = (response) => response?.data ?? null;

export function getCandidates(params = {}) {
  return request({
    url: "/enterprise/talent/candidates",
    method: "get",
    params,
  }).then((response) => unwrap(response) || []);
}

export function getCandidateDiagnosis(id) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/diagnosis`,
    method: "get",
  }).then(unwrap);
}

export function getResumePreview(id) {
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
    data: { stage },
  }).then(unwrap);
}

export function saveRemark(id, content) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/remarks`,
    method: "post",
    data: { content },
  }).then(unwrap);
}

export async function downloadResume(id, fileName = `候选人简历_${id}.docx`) {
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
