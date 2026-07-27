/**
 * 企业端 - 人才管理 Mock API
 */
import { mockResponse } from "./_mock";
import { candidates, candidateDiagnosis } from "@/mock/enterpriseData";

// 获取候选人列表
export function getCandidates() {
  return mockResponse(candidates);
}

// 获取候选人人岗匹配诊断详情
export function getCandidateDiagnosis(id) {
  const detail = candidateDiagnosis[id] || null;
  return mockResponse(detail);
}

// 上传并解析简历（mock：返回解析后的候选人占位数据）
export function uploadResume(file) {
  return mockResponse(
    {
      success: true,
      candidate: {
        id: `cand-${Date.now()}`,
        name: "新解析候选人",
        parseStatus: "success",
      },
    },
    { min: 600, max: 1400 }
  );
}

// 更新候选人招聘阶段（stage: screening / interview / candidate / rejected）
export function updateCandidateStage(id, stage) {
  return mockResponse({ success: true, id, stage });
}

// 保存面试官备注
export function saveRemark(id, content) {
  return mockResponse({ success: true, id, content });
}

// 下载候选人简历（mock：模拟下载耗时后返回文件信息）
export function downloadResume(id) {
  return mockResponse(
    { success: true, id, fileName: `候选人简历-${id}.pdf` },
    { min: 800, max: 1600 }
  );
}
