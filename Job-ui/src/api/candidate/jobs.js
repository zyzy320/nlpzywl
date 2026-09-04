import request from '@/utils/request'

// 求职者端：读取管理员端已发布岗位；关键词仅使用管理员维护的 tags 字段
export function listApprovedJobs() {
  return request({
    url: '/candidate/position/list',
    method: 'get'
  })
}

export function getJobProfileByTitle(title) {
  return request({
    url: '/candidate/position/profile-by-title',
    method: 'get',
    params: { title }
  })
}

export function getClusterJobEvidences(clusterId) {
  return request({
    url: `/candidate/position/${clusterId}/evidences`,
    method: 'get'
  })
}

export function getWeeklyNewJobCount() {
  return request({
    url: '/candidate/position/weekly-new-count',
    method: 'get'
  })
}

// 求职者端：获取新兴岗位热度排行（新兴分>50，按评分排序）
export function getEmergingJobTrends(params = {}) {
  return request({
    url: '/candidate/position/emerging-trends',
    method: 'get',
    params: {
      limit: params.limit || 10,
      ...params
    }
  })
}
