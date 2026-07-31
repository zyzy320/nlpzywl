import request from '@/utils/request'

// 查询数据源列表
export function listDataSource(query) {
  return request({
    url: '/system/datasource/list',
    method: 'get',
    params: query
  })
}

// 查询数据库中今日实际抓取数据的小时趋势
export function getTodayCrawlTrend(date) {
  return request({
    url: '/system/datasource/trend/today',
    method: 'get',
    params: { date }
  })
}

// 查询数据源详细
// 查询数据来源、清洗处理与评分概览
export function getDataProcessingOverview() {
  return request({
    url: '/system/datasource/processing-overview',
    method: 'get'
  })
}

export function getDataSource(id) {
  return request({
    url: '/system/datasource/' + id,
    method: 'get'
  })
}

// 新增数据源
export function addDataSource(data) {
  return request({
    url: '/system/datasource',
    method: 'post',
    data: data
  })
}

// 修改数据源
export function updateDataSource(data) {
  return request({
    url: '/system/datasource',
    method: 'put',
    data: data
  })
}

// 按数据源、数据源类型或全部数据源执行抓取
export function crawlDataSource(data = {}) {
  return request({
    url: '/system/datasource/crawl',
    method: 'post',
    data: data,
    // 岗位爬取会等待 Python 完成本轮任务，需覆盖后端 900 秒执行超时
    timeout: 920000
  })
}

// 删除数据源
export function delDataSource(id) {
  return request({
    url: '/system/datasource/' + id,
    method: 'delete'
  })
}

export const deleteDataSource = delDataSource
