import request from '@/utils/request';

export function getCurrentCandidateResume() {
  return request({
    url: '/candidate/resume/current',
    method: 'get',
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
