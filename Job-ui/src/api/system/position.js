import request from '@/utils/request'

// 查询岗位列表
export function listPosition(query) {
  return request({
    url: '/system/position/list',
    method: 'get',
    params: query
  })
}

// 查询岗位详细
export function getPosition(id) {
  return request({
    url: '/system/position/' + id,
    method: 'get'
  })
}

// 新增岗位
export function addPosition(data) {
  return request({
    url: '/system/position',
    method: 'post',
    data: data
  })
}

// 修改岗位
export function updatePosition(data) {
  return request({
    url: '/system/position',
    method: 'put',
    data: data
  })
}

// 删除岗位
export function delPosition(id) {
  return request({
    url: '/system/position/' + id,
    method: 'delete'
  })
}

// 获取岗位统计
export function getPositionStatistics() {
  return request({
    url: '/system/position/statistics',
    method: 'get'
  })
}

// 查询管理员端新兴岗位聚类列表
export function listEmergingPosition(query) {
  return request({
    url: '/system/emerging-position/list',
    method: 'get',
    params: query
  })
}

// 查询管理员端新兴岗位聚类详情
export function getEmergingPosition(id) {
  return request({
    url: '/system/emerging-position/' + id,
    method: 'get'
  })
}

// 修改管理员端新兴岗位聚类
export function updateEmergingPosition(data) {
  return request({
    url: '/system/emerging-position',
    method: 'put',
    data: data
  })
}

// 修改管理员端新兴岗位聚类状态
export function updateEmergingPositionStatus(id, status) {
  return request({
    url: `/system/emerging-position/${id}/status/${status}`,
    method: 'put'
  })
}

// 删除管理员端新兴岗位聚类
export function delEmergingPosition(id) {
  return request({
    url: '/system/emerging-position/' + id,
    method: 'delete'
  })
}

// 获取管理员端新兴岗位聚类统计
export function getEmergingPositionStatistics() {
  return request({
    url: '/system/emerging-position/statistics',
    method: 'get'
  })
}
