/**
 * 企业端 - 人才管理 API
 */
import request from "@/utils/request";
import { saveAs } from "file-saver";
import { blobValidate } from "@/utils/ruoyi";

const unwrap = (response) => response?.data ?? null;

// 获取候选人列表
export function getCandidates(params = {}) {
  return request({
    url: "/enterprise/talent/candidates",
    method: "get",
    params,
  }).then((response) => unwrap(response) || []);
}

// 获取候选人人岗匹配诊断详情
export function getCandidateDiagnosis(id) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/diagnosis`,
    method: "get",
  }).then(unwrap);
}

// 上传简历并创建待解析候选人；meta 可传 name/applyJob/applyJobId。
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

// 更新候选人招聘阶段（stage: screening / interview / candidate / rejected）
export function updateCandidateStage(id, stage) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/stage`,
    method: "put",
    data: { stage },
  }).then(unwrap);
}

// 保存面试官备注
export function saveRemark(id, content) {
  return request({
    url: `/enterprise/talent/candidates/${encodeURIComponent(id)}/remarks`,
    method: "post",
    data: { content },
  }).then(unwrap);
}

// 下载原始简历文件。
export async function downloadResume(id, fileName = `候选人简历-${id}.pdf`) {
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
