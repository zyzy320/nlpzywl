import request from '@/utils/request'

// 求职者端：笔试训练概览（统计 + 正确率趋势）
export function getPracticeOverview(params) {
  return request({
    url: '/candidate/practice/overview',
    method: 'get',
    params
  })
}

// 求职者端：推荐题目列表
export function getPracticeRecommend(params) {
  return request({
    url: '/candidate/practice/recommend',
    method: 'get',
    params
  })
}

// 求职者端：提交笔试训练答案并判题
export function submitPracticeAnswer(data) {
  return request({
    url: '/candidate/practice/submit',
    method: 'post',
    data
  })
}

// 求职者端：查询当前用户的笔试训练记录列表
export function getPracticeRecords() {
  return request({
    url: '/candidate/practice/records',
    method: 'get'
  })
}

