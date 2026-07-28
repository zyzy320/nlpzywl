/**
 * 企业端 - 岗位智能优化 API（已对接真实后端）
 * -------------------------------------------------------------
 * 后端接口：/enterprise/job-optimization（JobOptimizationController）
 * 说明：request 返回的是 {code, msg, data} 信封，这里统一解包成 data，
 *       与页面原先调用 mock 时拿到的数据形状保持一致，页面无需改动。
 */

import request from "@/utils/request";

// 获取可优化的企业已有岗位列表
export function getOptimizableJobs() {
  return request({
    url: "/enterprise/job-optimization/jobs",
    method: "get",
  }).then((res) => res.data);
}

/**
 * 生成 AI 优化后的完整岗位内容
 * @param {Object} payload { mode, jobId, originJob, requirement, newJob }
 * 后端未配置大模型 Key 时会自动降级为内置规则生成，接口始终可用
 */
export function generateOptimizedJob(payload) {
  return request({
    url: "/enterprise/job-optimization/generate",
    method: "post",
    data: payload,
    timeout: 90000, // 大模型生成较慢，单独放宽超时
  }).then((res) => res.data);
}

/**
 * 保存优化结果为新版本
 * @param {Object} data { jobId, name, mode, requirement, originJob, content }
 */
export function saveOptimizedVersion(data) {
  return request({
    url: "/enterprise/job-optimization/save",
    method: "post",
    data,
  }).then((res) => res.data);
}
