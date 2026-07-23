// 岗位模板 Store — 保存常用岗位配置，支持一键套用
// defineStore 由 Vite 插件自动导入，无需 import

const STORAGE_KEY = "enterprise_job_templates";

function loadFromStorage() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    /* ignore */
  }
  // 初始种子模板
  return [
    {
      id: "tpl-seed-1",
      name: "Java 后端工程师",
      department: "技术部",
      level: "P3",
      city: "杭州",
      salary: "18-28K",
      education: "本科",
      headcount: 2,
      description:
        "负责后端服务的设计、开发与维护，参与系统架构设计，保障服务高可用与高性能。",
      requiredSkills: [
        { name: "Java", weight: 90 },
        { name: "Spring Boot", weight: 80 },
        { name: "MySQL", weight: 70 },
        { name: "Redis", weight: 60 },
      ],
    },
    {
      id: "tpl-seed-2",
      name: "前端开发工程师",
      department: "技术部",
      level: "P2",
      city: "杭州",
      salary: "15-25K",
      education: "本科",
      headcount: 3,
      description:
        "负责 Web 前端开发，使用 Vue3 构建高性能、可维护的用户界面。",
      requiredSkills: [
        { name: "Vue3", weight: 85 },
        { name: "JavaScript", weight: 80 },
        { name: "CSS", weight: 70 },
        { name: "TypeScript", weight: 60 },
      ],
    },
    {
      id: "tpl-seed-3",
      name: "数据分析师",
      department: "数据部",
      level: "P2",
      city: "北京",
      salary: "14-22K",
      education: "本科",
      headcount: 1,
      description:
        "负责业务数据采集、清洗与分析，输出数据报告，支撑业务决策。",
      requiredSkills: [
        { name: "Python", weight: 80 },
        { name: "SQL", weight: 85 },
        { name: "Excel", weight: 60 },
        { name: "数据可视化", weight: 70 },
      ],
    },
  ];
}

const useJobTemplatesStore = defineStore("jobTemplates", {
  state: () => ({
    templates: loadFromStorage(),
  }),

  getters: {
    getById: (state) => (id) => state.templates.find((t) => t.id === id),
  },

  actions: {
    persist() {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(this.templates));
      } catch (e) {
        /* ignore quota */
      }
    },

    saveTemplate(data) {
      const idx = this.templates.findIndex((t) => t.id === data.id);
      if (idx >= 0) {
        this.templates.splice(idx, 1, data);
      } else {
        this.templates.unshift(data);
      }
      this.persist();
    },

    removeTemplate(id) {
      this.templates = this.templates.filter((t) => t.id !== id);
      this.persist();
    },
  },
});

export default useJobTemplatesStore;
