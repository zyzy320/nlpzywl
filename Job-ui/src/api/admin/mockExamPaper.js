import request from '@/utils/request'

// 管理员端：查询模拟测评卷列表
export function listMockPaper(query) {
  return request({
    url: '/admin/mock-paper/list',
    method: 'get',
    params: query
  })
}

// 管理员端：查询测评卷详情
export function getMockPaper(paperId) {
  return request({
    url: `/admin/mock-paper/${paperId}`,
    method: 'get'
  })
}

// 管理员端：新增测评卷
export function addMockPaper(data) {
  return request({
    url: '/admin/mock-paper',
    method: 'post',
    data
  })
}

// 管理员端：修改测评卷
export function updateMockPaper(data) {
  return request({
    url: '/admin/mock-paper',
    method: 'put',
    data
  })
}

// 管理员端：删除测评卷
export function delMockPaper(ids) {
  return request({
    url: `/admin/mock-paper/${ids}`,
    method: 'delete'
  })
}

// 管理员端：查询测评卷下已分配题目关联列表
export function getPaperQuestions(paperId) {
  return request({
    url: `/admin/mock-paper/${paperId}/questions`,
    method: 'get'
  })
}

// 管理员端：保存测评卷题目关联（覆盖式）
export function savePaperQuestions(paperId, data) {
  return request({
    url: `/admin/mock-paper/${paperId}/questions`,
    method: 'post',
    data
  })
}

