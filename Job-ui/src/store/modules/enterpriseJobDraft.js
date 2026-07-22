/**
 * 企业端 - 岗位草稿 Store
 * -------------------------------------------------------------
 * 作为岗位草稿的唯一数据源，供「岗位智能优化」「新兴岗位采用」写入，
 * 「岗位发布」读取与定位。手动同步 localStorage，刷新后草稿仍在。
 *
 * 对接后端时：saveDraft / removeDraft 内部改为调用后端 API，
 * 并保留本地缓存作为乐观更新即可，页面无需改动。
 */

const STORAGE_KEY = "enterprise_job_drafts";

// 从 localStorage 读取（容错：解析失败返回空数组）
function loadFromStorage() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    const list = raw ? JSON.parse(raw) : [];
    return Array.isArray(list) ? list : [];
  } catch (e) {
    return [];
  }
}

const useEnterpriseJobDraftStore = defineStore("enterpriseJobDraft", {
  state: () => ({
    // 草稿列表：每条为完整 JobDraft
    drafts: loadFromStorage(),
  }),
  getters: {
    // 按 id 取草稿
    getById: (state) => (id) => state.drafts.find((d) => d.id === id) || null,
  },
  actions: {
    // 同步到 localStorage
    persist() {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(this.drafts));
      } catch (e) {
        // 存储超限等异常静默处理，不阻断业务
      }
    },
    /**
     * 保存草稿：存在则更新，否则新增。
     * 返回 draftId，供页面跳转定位。
     * @param {Object} draft JobDraft，字段见下方 buildDraft
     */
    saveDraft(draft) {
      const now = new Date().toISOString().slice(0, 10);
      const id = draft.id || `draft-${Date.now()}`;
      const record = {
        // 基础标识
        id,
        sourceType: draft.sourceType || "manual", // manual / optimization / emerging
        sourceId: draft.sourceId || "",
        // 岗位内容
        name: draft.name || "未命名岗位",
        intro: draft.intro || "",
        responsibilities: draft.responsibilities || [],
        requiredSkills: draft.requiredSkills || [],
        preferredSkills: draft.preferredSkills || [],
        requirements: draft.requirements || [],
        // 发布相关
        department: draft.department || "",
        city: draft.city || "",
        salary: draft.salary || "",
        level: draft.level || "P2",
        headcount: draft.headcount || 1,
        education: draft.education || "本科",
        // 业务需求（优化来源保留原始输入）
        businessRequirement: draft.businessRequirement || "",
        // 状态与时间（默认草稿；「保存并发布」传入 recruiting 直接发布）
        status: draft.status || "draft",
        updatedAt: now,
      };
      const idx = this.drafts.findIndex((d) => d.id === id);
      if (idx > -1) {
        this.drafts[idx] = { ...this.drafts[idx], ...record };
      } else {
        this.drafts.unshift(record);
      }
      this.persist();
      return id;
    },
    // 删除草稿
    removeDraft(id) {
      this.drafts = this.drafts.filter((d) => d.id !== id);
      this.persist();
    },
    // 发布草稿（从草稿列表移除，返回被发布的记录）
    publishDraft(id) {
      const draft = this.getById(id);
      this.removeDraft(id);
      return draft;
    },
  },
});

export default useEnterpriseJobDraftStore;
