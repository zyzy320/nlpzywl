/**
 * 企业端 - 知识图谱 API
 */
import request from '@/utils/request'

// 获取行业洞察图谱
export function getEnterpriseInsightsGraph() {
  return request({ url: '/enterprise/graph/insights', method: 'get' })
}

// 获取技能需求趋势统计
export function getSkillTrends() {
  return request({ url: '/enterprise/graph/skill-trends', method: 'get' })
}

// 获取指定岗位的关联图谱
export function getJobGraph(positionName) {
  return request({ url: `/enterprise/graph/job/${positionName}`, method: 'get' })
}

// 获取技能关联推荐
export function getRelatedSkills(skillName, limit = 10) {
  return request({ url: '/enterprise/graph/related-skills', method: 'get', params: { skillName, limit } })
}
