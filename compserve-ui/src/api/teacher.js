import request from '@/utils/request'

// 教师端：获取公开竞赛列表
export function listTeacherCompetitions(params) {
  return request({
    url: '/teacher/competition/list',
    method: 'get',
    params: params
  })
}

// 教师端：获取竞赛统计数据
export function getCompetitionStats() {
  return request({
    url: '/teacher/competition/stats',
    method: 'get'
  })
}

// 教师端：获取竞赛详情
export function getTeacherCompetitionDetail(competitionId) {
  return request({
    url: `/teacher/competition/${competitionId}`,
    method: 'get'
  })
}

// 教师端：获取可评审竞赛列表（已赋权的竞赛）
export function getReviewableCompetitions() {
  return request({
    url: '/teacher/review/competitions',
    method: 'get'
  })
}

// 教师端：获取竞赛的队伍列表（用于评审）
export function getReviewTeams(competitionId) {
  return request({
    url: `/teacher/review/${competitionId}/teams`,
    method: 'get'
  })
}

// 教师端：获取队伍详情（包含材料路径）
export function getReviewTeamDetail(competitionId, teamId) {
  return request({
    url: `/teacher/review/${competitionId}/teams/${teamId}`,
    method: 'get'
  })
}

// 教师端：获取队伍的评分记录
export function getTeamScores(competitionId, teamId) {
  return request({
    url: `/teacher/review/${competitionId}/teams/${teamId}/scores`,
    method: 'get'
  })
}

// 教师端：提交评分
export function submitScore(data) {
  return request({
    url: '/teacher/review/score',
    method: 'post',
    data: data
  })
}

// 教师端：修改评分
export function updateScore(scoreId, data) {
  return request({
    url: `/teacher/review/score/${scoreId}`,
    method: 'put',
    data: data
  })
}

// 教师端：删除评分
export function deleteScore(scoreId) {
  return request({
    url: `/teacher/review/score/${scoreId}`,
    method: 'delete'
  })
}

// 教师端：获取评审统计信息
export function getReviewStats(competitionId) {
  return request({
    url: `/teacher/review/${competitionId}/stats`,
    method: 'get'
  })
}

// 教师端：获取我的队伍赛事列表
export function getMyTeamCompetitions() {
  return request({
    url: '/teacher/my-teams/competitions',
    method: 'get'
  })
}

// 教师端：获取个人中心信息（用户信息 + teacher_info）
export function getTeacherProfile() {
  return request({
    url: '/teacher/profile',
    method: 'get'
  })
}

// 教师端：更新个人中心信息
export function updateTeacherProfile(data) {
  return request({
    url: '/teacher/profile',
    method: 'put',
    data: data
  })
}
