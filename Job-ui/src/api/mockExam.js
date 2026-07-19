import request from '@/utils/request'

// 求职者端：获取模拟测评大厅数据（推荐测评、分类、全部测评）
export function getMockExamHall(params) {
  return request({
    url: '/candidate/mock-exam/hall',
    method: 'get',
    params
  })
}

// 求职者端：获取当前用户的模拟测评记录
export function getMyMockExams(params) {
  return request({
    url: '/candidate/mock-exam/my',
    method: 'get',
    params
  })
}

// 求职者端：根据测评ID获取测评卷与题目
export function getMockExamDetail(examId) {
  return request({
    url: `/candidate/mock-exam/${examId}`,
    method: 'get'
  })
}

// 求职者端：提交模拟测评测评卷并判分
export function submitMockExam(examId, data) {
  return request({
    url: `/candidate/mock-exam/${examId}/submit`,
    method: 'post',
    data
  })
}

// 求职者端：根据记录ID查看一次测评详情（含答题记录）
export function getMockExamRecordDetail(recordId) {
  return request({
    url: `/candidate/mock-exam/record/${recordId}`,
    method: 'get'
  })
}


