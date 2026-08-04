import request from '@/utils/request';

export function getProfileBetaOverview(params) {
  return request({
    url: '/candidate/profile-beta/overview',
    method: 'get',
    params,
  });
}

export function getProfileBetaSkills(params) {
  return request({
    url: '/candidate/profile-beta/skills',
    method: 'get',
    params,
  });
}

export function getProfileBetaSkillEvidence(params) {
  return request({
    url: '/candidate/profile-beta/skills/evidence',
    method: 'get',
    params,
  });
}

export function getProfileBetaRecommendations(params) {
  return request({
    url: '/candidate/profile-beta/recommendations',
    method: 'get',
    params,
  });
}

export function refreshProfileBeta(params) {
  return request({
    url: '/candidate/profile-beta/refresh',
    method: 'post',
    params,
  });
}
