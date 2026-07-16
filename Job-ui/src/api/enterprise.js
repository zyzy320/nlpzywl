import request from '@/utils/request'

// 企业端：获取公开岗位列表
export function listTeacherCompetitions(params) {
  return request({
    url: '/enterprise/competition/list',
    method: 'get',
    params: params
  })
}

// 企业端：获取岗位统计数据
export function getCompetitionStats() {
  return request({
    url: '/enterprise/competition/stats',
    method: 'get'
  })
}

// 企业端：获取岗位详情
export function getTeacherCompetitionDetail(competitionId) {
  return request({
    url: `/enterprise/competition/${competitionId}`,
    method: 'get'
  })
}

// 企业端：获取可筛选岗位列表（已赋权的岗位）
export function getReviewableCompetitions() {
  return request({
    url: '/enterprise/review/competitions',
    method: 'get'
  })
}

// 企业端：获取岗位的候选人列表（用于筛选）
export function getReviewTeams(competitionId) {
  return request({
    url: `/enterprise/review/${competitionId}/teams`,
    method: 'get'
  })
}

// 企业端：获取求职者详情（包含简历路径）
export function getReviewTeamDetail(competitionId, participationId) {
  return request({
    url: `/enterprise/review/${competitionId}/participations/${participationId}`,
    method: 'get'
  })
}

// 企业端：获取候选人的评估记录
export function getTeamScores(competitionId, participationId) {
  return request({
    url: `/enterprise/review/${competitionId}/participations/${participationId}/scores`,
    method: 'get'
  })
}

// 企业端：提交评估
export function submitScore(data) {
  return request({
    url: '/enterprise/review/score',
    method: 'post',
    data: data
  })
}

// 企业端：修改评估
export function updateScore(scoreId, data) {
  return request({
    url: `/enterprise/review/score/${scoreId}`,
    method: 'put',
    data: data
  })
}

// 企业端：删除评估
export function deleteScore(scoreId) {
  return request({
    url: `/enterprise/review/score/${scoreId}`,
    method: 'delete'
  })
}

// 企业端：获取筛选统计信息
export function getReviewStats(competitionId) {
  return request({
    url: `/enterprise/review/${competitionId}/stats`,
    method: 'get'
  })
}

// 企业端：获取收到简历岗位列表
export function getMyTeamCompetitions() {
  return request({
    url: '/enterprise/my-teams/competitions',
    method: 'get'
  })
}

// 企业端：根据手机号获取企业信息
export function searchTeachers(params) {
  return request({
    url: `/enterprise/info/search`,
    method: 'get',
    params
  })
}

// 企业端：根据手机号获取单个企业详细信息
export function getTeacherByPhone(phone) {
  return request({
    url: `/enterprise/info/by-phone/${phone}`,
    method: 'get'
  })
}

// 企业端：更新企业信息（同步更新 tb_teacher_team 表）
export function updateTeacherInfo(data) {
  return request({
    url: `/enterprise/info/update`,
    method: 'put',
    data: data
  })
}
