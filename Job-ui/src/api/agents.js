import request from "@/utils/request";

const unwrap = (response) => response?.data ?? response;

export async function getAgentCatalog() {
  return unwrap(await request({ url: "/ai/agents", method: "get" })) || [];
}

export async function runCareerPlanner(data) {
  return unwrap(await request({ url: "/ai/agents/career-planner/run", method: "post", data, timeout: 90000 }));
}

export async function runRecruitmentAdvisor(data) {
  return unwrap(await request({ url: "/ai/agents/recruitment-advisor/run", method: "post", data, timeout: 90000 }));
}

export async function runTrendResearch(data) {
  return unwrap(await request({ url: "/ai/agents/trend-research/run", method: "post", data, timeout: 90000 }));
}

export async function askAgent(agentType, data) {
  return unwrap(await request({
    url: `/ai/agents/${encodeURIComponent(agentType)}/chat`,
    method: "post",
    data,
    timeout: 90000,
  }));
}
