import request from '@/utils/request';

export function computeCandidateMatch(data) {
  return request({
    url: '/candidate/matches',
    method: 'post',
    data,
  });
}

export function getCandidateMatch(matchId) {
  return request({
    url: `/candidate/matches/${matchId}`,
    method: 'get',
  });
}

export function getLatestCandidateMatch(params = {}) {
  return request({
    url: '/candidate/matches/latest',
    method: 'get',
    params,
  });
}

export function getCandidateRecommendations(params) {
  return request({
    url: '/candidate/matches/recommendations',
    method: 'get',
    params,
  });
}

export function getCandidateLearningPlan(matchId) {
  return request({
    url: `/candidate/matches/${matchId}/plan`,
    method: 'get',
  });
}

export function updateCandidateLearningItem(itemId, data) {
  return request({
    url: `/candidate/learning-plan/items/${itemId}/status`,
    method: 'put',
    data,
  });
}

export function getStageJobRecommendations(matchId, params = {}) {
  return request({
    url: `/candidate/matches/${matchId}/stage-recommendations`,
    method: 'get',
    params,
  });
}
