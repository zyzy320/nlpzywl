import request from '@/utils/request'

// 求职者端：读取管理员端已发布岗位；关键词仅使用管理员维护的 tags 字段
export function listApprovedJobs() {
  return request({
    url: '/candidate/position/list',
    method: 'get'
  })
}
