/**
 * 人岗匹配展示层的唯一口径：岗位来源判定与来源标签。
 *
 * 求职者端与企业端读的是同一份后端结果，任何"这条候选到底是哪个主体"的判断
 * 都必须走这里，避免各页面再写一份 id 比较或关键字猜测。
 */

/** 与后端 EnterpriseJobService.CANDIDATE_JOB_ID_OFFSET 对齐：企业岗位使用独立 ID 段。 */
export const ENTERPRISE_JOB_ID_OFFSET = 1000000000;

export const JOB_SOURCE_ENTERPRISE = 'enterprise_published';
export const JOB_SOURCE_CLUSTER = 'emerging_cluster';

/** 是否企业端已发布岗位（可投递主体）。容忍后端不同视图的字段差异。 */
export function isEnterprisePublished(job) {
  if (!job) return false;
  if (job.sourceType === JOB_SOURCE_ENTERPRISE) return true;
  if (job.enterprisePublished === true || job.publishStatus === 'published') return true;
  const id = Number(job.id ?? job.jobId);
  return Number.isFinite(id) && id >= ENTERPRISE_JOB_ID_OFFSET;
}

/** 列表与下拉里展示的来源标签。 */
export function jobSourceLabel(job) {
  return isEnterprisePublished(job) ? '企业岗位' : '岗位标准画像';
}

export function jobSourceType(job) {
  return isEnterprisePublished(job) ? JOB_SOURCE_ENTERPRISE : JOB_SOURCE_CLUSTER;
}
