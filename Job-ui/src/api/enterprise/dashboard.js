/** 企业端 - 工作台首页 API */
import request from "@/utils/request";

// 一次获取首页需要的趋势、新兴岗位、招聘漏斗及设置完成度数据。
export async function getDashboard() {
  const response = await request({
    url: "/enterprise/dashboard",
    method: "get",
  });
  return response?.data ?? response;
}
