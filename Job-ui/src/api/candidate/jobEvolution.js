/**
 * 求职者端 - 岗位技能演变 API
 */
import request from '@/utils/request'

export function listEvolutionJobs() {
  return request({
    url: '/candidate/job-evolution/jobs',
    method: 'get'
  })
}

export function getEvolutionDetail(standardPositionName, startYear, endYear) {
  return request({
    url: '/candidate/job-evolution/detail',
    method: 'get',
    params: { standardPositionName, startYear, endYear }
  })
}

export function listEvolutionSummary(standardPositionName, startYear, endYear) {
  return request({
    url: '/candidate/job-evolution/summary',
    method: 'get',
    params: { standardPositionName, startYear, endYear }
  })
}

export function listEvolutionSkills(standardPositionName, startYear, endYear) {
  return request({
    url: '/candidate/job-evolution/skills',
    method: 'get',
    params: { standardPositionName, startYear, endYear }
  })
}

export function listEvolutionCategories(standardPositionName, startYear, endYear) {
  return request({
    url: '/candidate/job-evolution/categories',
    method: 'get',
    params: { standardPositionName, startYear, endYear }
  })
}

export function refreshEvolutionCache() {
  return request({
    url: '/candidate/job-evolution/refresh',
    method: 'post'
  })
}