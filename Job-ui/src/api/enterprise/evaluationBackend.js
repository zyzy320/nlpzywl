import request from '@/utils/request'

export function uploadEvaluationDataset(data) {
  return request({
    url: '/enterprise/evaluation/datasets/import',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}

export function listEvaluationDatasets() {
  return request({ url: '/enterprise/evaluation/datasets', method: 'get' })
}

export function freezeEvaluationDataset(id) {
  return request({ url: `/enterprise/evaluation/datasets/${id}/freeze`, method: 'post' })
}

export function startJdEvaluation(data) {
  return request({ url: '/enterprise/evaluation/tasks/run', method: 'post', data })
}

export function runJdEvaluationInMemory(data) {
  return request({
    url: '/enterprise/evaluation/jd/evaluate',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  })
}

export function exportJdParsedExcel(data) {
  return request({
    url: '/enterprise/evaluation/jd/parsed-excel',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false },
    responseType: 'blob',
    timeout: 600000
  })
}

export function getEvaluationTask(id) {
  return request({ url: `/enterprise/evaluation/tasks/${id}`, method: 'get' })
}

export function listEvaluationTasks() {
  return request({ url: '/enterprise/evaluation/tasks', method: 'get' })
}

export function getEvaluationOverview() {
  return request({ url: '/enterprise/evaluation/tasks/overview', method: 'get' })
}

export function deleteEvaluationTask(id) {
  return request({ url: '/enterprise/evaluation/tasks/' + id, method: 'delete' })
}
export function batchParseResumes(data) {
  return request({
    url: '/enterprise/evaluation/resumes/batch-parse',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  })
}
export function runResumeParseEvaluation(data) {
  return request({
    url: '/enterprise/evaluation/resumes/evaluate',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  })
}

export function getLatestResumeParseEvaluation() {
  return request({ url: '/enterprise/evaluation/resumes/latest-evaluation', method: 'get' })
}

export function getResumeParseEvaluation(taskId) {
  return request({ url: `/enterprise/evaluation/resumes/evaluations/${taskId}`, method: 'get' })
}

export function exportResumeEvaluationExcel(data) {
  return request({
    url: '/enterprise/evaluation/resumes/evaluation-excel',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false },
    responseType: 'blob',
    timeout: 600000
  })
}

export function runJobMatchEvaluation(data) {
  return request({
    url: '/enterprise/evaluation/job-match/run',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  })
}

export function downloadJobMatchTemplate() {
  return request({
    url: '/enterprise/evaluation/job-match/template',
    method: 'get',
    responseType: 'blob'
  })
}

export function autoRunJobMatchEvaluation(threshold) {
  return request({
    url: '/enterprise/evaluation/job-match/auto-run',
    method: 'post',
    params: { threshold },
    timeout: 600000
  })
}

export function runLatestParsedJobMatchEvaluation(threshold) {
  return request({
    url: '/enterprise/evaluation/job-match/latest-parsed',
    method: 'post',
    params: { threshold },
    timeout: 600000
  })
}

export function listJobMatchHistories(limit = 20) {
  return request({
    url: '/enterprise/evaluation/job-match/histories',
    method: 'get',
    params: { limit }
  })
}

export function getJobMatchHistory(historyId) {
  return request({
    url: `/enterprise/evaluation/job-match/histories/${historyId}`,
    method: 'get'
  })
}

export function deleteJobMatchHistory(historyId) {
  return request({
    url: `/enterprise/evaluation/job-match/histories/${historyId}`,
    method: 'delete'
  })
}
