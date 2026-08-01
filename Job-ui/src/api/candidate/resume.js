import request from '@/utils/request';

export function getCurrentCandidateResume() {
  return request({
    url: '/candidate/resume/current',
    method: 'get',
  });
}

export function createCandidateResume(data) {
  return request({
    url: '/candidate/resume',
    method: 'post',
    data,
  });
}

export function listCandidateResumes() {
  return request({
    url: '/candidate/resume/list',
    method: 'get',
  });
}

export function getCandidateResume(resumeId) {
  return request({
    url: `/candidate/resume/${resumeId}`,
    method: 'get',
  });
}

export function createCandidateResumeDraft(data) {
  return request({
    url: '/candidate/resume/draft',
    method: 'post',
    data,
  });
}

export function updateCandidateResume(resumeId, data) {
  return request({
    url: `/candidate/resume/${resumeId}`,
    method: 'put',
    data,
  });
}

export function setDefaultCandidateResume(resumeId) {
  return request({
    url: `/candidate/resume/${resumeId}/default`,
    method: 'put',
  });
}

export function deleteCandidateResume(resumeId) {
  return request({
    url: `/candidate/resume/${resumeId}`,
    method: 'delete',
  });
}
