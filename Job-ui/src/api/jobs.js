import request from "@/utils/request";

// 求职者端：获取岗位列表（支持分页和筛选）
export function listStudentCompetitions(pageNum, pageSize, filters) {
  return request({
    url: "/candidate/competition/list",
    method: "get",
    params: {
      pageNum: pageNum || 1,
      pageSize: pageSize || 10,
      keyword: filters?.keyword || "",
      filterType: filters?.type || "",
      filterLevel: filters?.level || "",
      filterStatus: filters?.status || "",
      filterParticipants: filters?.participants || "",
    },
  });
}

// 求职者端：查询当前用户在某个岗位下的投递状态
export function getCompetitionTypes() {
  return request({
    url: "/candidate/competition/types",
    method: "get",
  });
}

export function getCompetitionStatus(competitionId, params = {}) {
  const query = params && typeof params === "object" ? params : { teamId: params };
  return request({
    url: `/candidate/competition/${competitionId}/status`,
    method: "get",
    params: query,
  });
}

// 求职者端：获取岗位详情
export function getCompetitionDetail(competitionId) {
  return request({
    url: `/candidate/competition/${competitionId}`,
    method: "get",
  });
}

// 求职者端：投递岗位
export function registerCompetition(data) {
  return request({
    url: "/candidate/competition/register",
    method: "post",
    data: data,
  });
}

// 求职者端：获取岗位的候选人列表
export function saveCompetitionTeamName(data) {
  return request({
    url: "/candidate/competition/team/name",
    method: "post",
    data: data,
  });
}

export function getCompetitionTeams(competitionId) {
  return request({
    url: `/candidate/competition/${competitionId}/teams`,
    method: "get",
  });
}

// 求职者端：查询已上传的求职简历信息
export function getUploadedMaterials(registerId) {
  return request({
    url: `/candidate/competition/material/${registerId}`,
    method: "get",
  });
}

// 求职者端：查询当前用户最近N条投递记录
export function getRecentRegistrations(limit = 10) {
  return request({
    url: "/candidate/competition/recent-registrations",
    method: "get",
    params: { limit },
    headers: { silent: true },
  });
}

// 求职者端：提交简历
export function submitMaterials(data) {
  return request({
    url: "/candidate/competition/material",
    method: "post",
    data: data,
  });
}

export function cancelRegistration(registerId) {
  return request({
    url: `/candidate/competition/register/${registerId}`,
    method: "delete",
  });
}

export function getTeamInvitations() {
  return request({
    url: "/candidate/competition/team/invitations",
    method: "get",
    headers: { silent: true },
    validateStatus: () => true,
  });
}

export function approveTeamInvitation(teamId, studentNo, userId) {
  return request({
    url: "/candidate/competition/team/approve",
    method: "post",
    data: { teamId, studentNo, userId },
    headers: { silent: true },
    validateStatus: () => true,
  });
}

export function rejectTeamInvitation(teamId, studentNo, userId) {
  return request({
    url: "/candidate/competition/team/reject",
    method: "post",
    data: { teamId, studentNo, userId },
    headers: { silent: true },
    validateStatus: () => true,
  });
}

export function inviteTeamMember(teamId, studentNo) {
  return request({
    url: "/candidate/competition/team/invite",
    method: "post",
    data: { teamId, studentNo },
  });
}

export function applyJoinTeam(teamId) {
  return request({
    url: "/candidate/competition/team/apply",
    method: "post",
    data: { teamId },
  });
}

export function removeTeamMember(teamId, studentNo) {
  return request({
    url: "/candidate/competition/team/remove",
    method: "post",
    data: { teamId, studentNo },
  });
}
