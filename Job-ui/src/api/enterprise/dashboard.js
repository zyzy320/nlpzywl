/**
 * 企业端 - 工作台首页 Mock API
 * 后续对接后端：将 mockResponse(...) 替换为 request({ url, method }) 即可。
 */
import { mockResponse } from "./_mock";
import { dashboardData } from "@/mock/enterpriseData";

// 获取工作台首页全部数据（指标、洞察摘要、新兴岗位提醒、漏斗、资料进度、发布趋势）
export function getDashboard() {
  return mockResponse(dashboardData);
}
