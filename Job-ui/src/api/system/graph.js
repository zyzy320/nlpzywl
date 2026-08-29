/**
 * 管理员端 - 知识图谱 API
 */
import request from '@/utils/request'

// 获取完整图谱数据
export function getFullGraph(params) {
  return request({ url: '/knowledge-graph/admin/graph', method: 'get', params })
}

// 获取图谱统计信息
export function getGraphStatistics() {
  return request({ url: '/knowledge-graph/admin/stats', method: 'get' })
}

// 触发数据同步
export function triggerSync() {
  return request({ url: '/knowledge-graph/sync/full', method: 'post' })
}

// 获取同步状态
export function getSyncStatus() {
  return request({ url: '/knowledge-graph/sync/status', method: 'get' })
}

// 清空图谱
export function clearGraph() {
  return request({ url: '/knowledge-graph/sync/clear', method: 'post' })
}
