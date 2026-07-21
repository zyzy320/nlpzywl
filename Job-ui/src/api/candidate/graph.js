/**
 * 求职者端 - 知识图谱 API
 */
import request from '@/utils/request'

// 人岗匹配
export function getJobMatching(userSkills) {
  return request({ url: '/candidate/graph/job-matching', method: 'post', data: userSkills })
}

// 技能差距分析
export function getGapAnalysis(userSkills, targetPositionName) {
  return request({
    url: '/candidate/graph/gap-analysis',
    method: 'get',
    params: { userSkills: userSkills.join(','), targetPositionName }
  })
}

// 学习路径推荐
export function getLearningPath(userSkills, targetPositionName) {
  return request({
    url: '/candidate/graph/learning-path',
    method: 'get',
    params: { userSkills: userSkills.join(','), targetPositionName }
  })
}
