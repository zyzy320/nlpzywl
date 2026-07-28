/** 企业端 - 岗位发布 API */
import request from "@/utils/request";

const unwrap = (response) => response?.data ?? response;

export async function getEnterpriseJobs() {
  const response = await request({
    url: "/enterprise/jobs",
    method: "get",
  });
  const jobs = unwrap(response);
  return Array.isArray(jobs) ? jobs : [];
}

export async function getEnterpriseJobDetail(id) {
  const response = await request({
    url: `/enterprise/jobs/${encodeURIComponent(id)}`,
    method: "get",
  });
  return unwrap(response) || { job: null, standard: null };
}

export async function getJobOptions() {
  const response = await request({
    url: "/enterprise/jobs/options",
    method: "get",
  });
  const options = unwrap(response);
  return Array.isArray(options) ? options : [];
}

export async function saveJobDraft(data) {
  const response = await request({
    url: "/enterprise/jobs",
    method: "post",
    data: { ...data, publishStatus: "draft" },
  });
  const job = unwrap(response);
  return { success: true, id: job?.id, job };
}

export async function updateJobStatus(id, action) {
  const response = await request({
    url: `/enterprise/jobs/${encodeURIComponent(id)}/status`,
    method: "put",
    data: { action },
  });
  return unwrap(response);
}

export async function deleteJob(id) {
  await request({
    url: `/enterprise/jobs/${encodeURIComponent(id)}`,
    method: "delete",
  });
  return { success: true, id };
}

export async function getPublishPreview(id) {
  const response = await request({
    url: "/enterprise/jobs/preview",
    method: "get",
    params: { id },
  });
  return unwrap(response) || { recommendCount: 0, difficulty: "待评估" };
}
