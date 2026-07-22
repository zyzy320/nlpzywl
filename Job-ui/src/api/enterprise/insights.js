/**
 * 企业端 - 岗位洞察 API（真实后端）
 */
import request from '@/utils/request'

// 获取行业分类标签
export function getIndustryCategories() {
  return request({ url: '/enterprise/insights/industries', method: 'get' })
}

// 获取趋势洞察数据
export function getTrendInsights() {
  return request({ url: '/enterprise/insights/trends', method: 'get' })
}

// 获取新兴岗位卡片列表
export function getEmergingJobs() {
  return request({ url: '/enterprise/insights/emerging', method: 'get' })
}

// 获取单个新兴岗位详情
export function getEmergingJobDetail(id) {
  return request({ url: '/enterprise/insights/emerging/' + id, method: 'get' })
}

// 获取单个新兴岗位的知识图谱数据
export function getEmergingJobGraph(id) {
  return request({ url: '/enterprise/insights/emerging/' + id + '/graph', method: 'get' })
}
