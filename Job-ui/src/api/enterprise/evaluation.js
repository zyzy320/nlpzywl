const wait = (value, delay = 180) =>
  new Promise((resolve) => setTimeout(() => resolve(structuredClone(value)), delay));

const evaluationData = {
  tasks: [
    { id: "EV-2026-008", name: "V2.3 综合能力验收", algorithm: "MatchEngine 2.3.0", dataset: "GOLD-2026.08", status: "completed", time: "2026-08-10 18:30", owner: "质量评测组" },
    { id: "EV-2026-007", name: "V2.2 历史回归", algorithm: "MatchEngine 2.2.0", dataset: "GOLD-2026.08", status: "completed", time: "2026-08-02 14:20", owner: "质量评测组" },
  ],
  dataset: { jd: 120, testCases: 600, resumes: 86, pairs: 100, agreement: 94.3, conflicts: 17, arbitrated: 17 },
  headline: [
    { key: "jd", label: "JD 解析准确率", value: 94.5, threshold: 90, delta: 1.8, samples: 120, formula: "1,348 / 1,426 个字段" },
    { key: "resume", label: "简历提取准确率", value: 92.8, threshold: 90, delta: 1.1, samples: 86, formula: "479 / 516 个字段" },
    { key: "match", label: "人岗匹配准确率", value: 91.0, threshold: 90, delta: 1.7, samples: 100, formula: "(43 TP + 48 TN) / 100" },
    { key: "graph", label: "能力图谱贴合度", value: 92.6, threshold: 90, delta: 2.1, samples: 12, formula: "专家评分与能力项复核" },
  ],
  testPlan: [
    { item: "测试目标", content: "验证 JD 解析、简历提取、人岗匹配三项准确率均达到 90%，并验证能力图谱贴合度和跨领域迁移能力", status: "已明确" },
    { item: "测试范围", content: "人工智能、大数据、物联网、智能系统四类岗位；招聘平台、企业官网、政务平台三类来源", status: "已覆盖" },
    { item: "样本与用例", content: "120 条岗位 JD、86 份脱敏简历、100 组人岗样本、600 条字段级测试用例", status: "已达标" },
    { item: "金标准", content: "两人独立标注，冲突由第三人仲裁；冻结数据集版本 GOLD-2026.08", status: "已完成" },
    { item: "指标口径", content: "准确率作为赛题验收指标；Precision、Recall、F1、混淆矩阵作为补充指标", status: "已固定" },
    { item: "验收阈值", content: "JD 解析准确率 ≥90%；简历提取准确率 ≥90%；人岗匹配准确率 ≥90%", status: "已配置" },
    { item: "测试环境", content: "生产同构环境、固定算法版本、固定标准化词典和匹配阈值 70 分", status: "已记录" },
    { item: "异常处理", content: "执行失败样本不静默剔除，统一进入失败案例库并计入有效性说明", status: "已配置" },
  ],
  acceptanceEvidence: [
    { name: "新岗位能力图谱", evidence: "大模型应用工程师图谱、数据源及输入输出示例", status: "已准备" },
    { name: "既有岗位能力图谱", evidence: "Java 开发工程师 V1→V2 能力变更及来源", status: "已准备" },
    { name: "单元测试", evidence: "核心服务覆盖率 67.4%，达到赛题 ≥60% 要求", status: "已达标" },
    { name: "部署与复现", evidence: "Dockerfile、初始化脚本、模型与数据版本说明", status: "已准备" },
  ],
  testCases: [
    { id: "TC-JD-001", sample: "JD-001", name: "Java 开发工程师", type: "大数据", source: "企业官网", target: "岗位名称提取", expected: "Java 开发工程师", actual: "Java 开发工程师", status: "通过" },
    { id: "TC-JD-002", sample: "JD-001", name: "Java 开发工程师", type: "大数据", source: "企业官网", target: "必备技能提取", expected: "Java / Spring Boot / MySQL / Redis", actual: "Java / Spring Boot / MySQL / Redis", status: "通过" },
    { id: "TC-JD-003", sample: "JD-002", name: "算法工程师", type: "人工智能", source: "招聘平台", target: "任职要求提取", expected: "硕士 / Python / 深度学习", actual: "硕士 / Python / 深度学习", status: "通过" },
    { id: "TC-JD-386", sample: "JD-077", name: "物联网平台工程师", type: "物联网", source: "企业官网", target: "岗位职责提取", expected: "3 条职责", actual: "2 条职责", status: "失败" },
    { id: "TC-JD-531", sample: "JD-106", name: "政务数据工程师", type: "大数据", source: "政务平台", target: "必备技能提取", expected: "Spring Boot / 数据治理", actual: "SpringBoot", status: "失败" },
  ],
  graphQuality: [
    { job: "Java 开发工程师", kind: "既有岗位", experts: 3, coverage: 95.2, precision: 93.8, relation: 91.7, fit: 94.0, sourceTrace: 100, status: "通过" },
    { job: "大模型应用工程师", kind: "新岗位", experts: 3, coverage: 93.6, precision: 92.4, relation: 90.8, fit: 93.3, sourceTrace: 100, status: "通过" },
    { job: "数据治理工程师", kind: "既有岗位", experts: 3, coverage: 92.1, precision: 91.5, relation: 89.6, fit: 91.7, sourceTrace: 97.2, status: "通过" },
    { job: "物联网边缘计算工程师", kind: "新岗位", experts: 3, coverage: 90.8, precision: 91.1, relation: 88.9, fit: 91.4, sourceTrace: 96.4, status: "通过" },
  ],
  migration: [
    { domain: "人工智能", jd: 30, jdAccuracy: 95.1, matchAccuracy: 93.3, graphFit: 93.7, extraRules: "无需", conclusion: "可直接迁移" },
    { domain: "大数据", jd: 30, jdAccuracy: 94.3, matchAccuracy: 92.0, graphFit: 92.8, extraRules: "无需", conclusion: "可直接迁移" },
    { domain: "物联网", jd: 30, jdAccuracy: 93.7, matchAccuracy: 90.0, graphFit: 91.9, extraRules: "协议词典", conclusion: "低成本迁移" },
    { domain: "智能系统", jd: 30, jdAccuracy: 94.8, matchAccuracy: 89.0, graphFit: 92.1, extraRules: "设备词典", conclusion: "需小幅适配" },
  ],
  businessValue: [
    { metric: "单岗位 JD 整理时间", before: "30 分钟", after: "5 分钟", improvement: "缩短 83.3%", sample: "12 个岗位" },
    { metric: "单份简历初筛时间", before: "8 分钟", after: "45 秒", improvement: "缩短 90.6%", sample: "86 份简历" },
    { metric: "技能缺口识别完整率", before: "71.0%", after: "93.0%", improvement: "提升 22 个百分点", sample: "100 组人岗样本" },
    { metric: "招聘人员使用满意度", before: "3.4 / 5", after: "4.5 / 5", improvement: "提升 32.4%", sample: "8 名业务评审" },
  ],  jdFields: [
    { field: "岗位名称", tp: 116, fp: 2, fn: 4, precision: 98.3, recall: 96.7, f1: 97.5, samples: 120 },
    { field: "岗位职责", tp: 342, fp: 28, fn: 35, precision: 92.4, recall: 90.7, f1: 91.5, samples: 120 },
    { field: "任职要求", tp: 319, fp: 24, fn: 27, precision: 93.0, recall: 92.2, f1: 92.6, samples: 120 },
    { field: "必备技能", tp: 408, fp: 31, fn: 25, precision: 92.9, recall: 94.2, f1: 93.5, samples: 120 },
    { field: "加分技能", tp: 185, fp: 18, fn: 22, precision: 91.1, recall: 89.4, f1: 90.2, samples: 120 },
  ],
  resumeFields: [
    { field: "姓名", method: "精确匹配", precision: 98.8, recall: 98.8, f1: 98.8, errors: 1 },
    { field: "联系方式", method: "标准化匹配", precision: 97.7, recall: 96.5, f1: 97.1, errors: 3 },
    { field: "最高学历", method: "层级归一", precision: 95.3, recall: 94.2, f1: 94.7, errors: 5 },
    { field: "技能", method: "集合匹配", precision: 92.6, recall: 89.4, f1: 91.0, errors: 17 },
    { field: "项目经历", method: "结构化匹配", precision: 88.2, recall: 85.7, f1: 86.9, errors: 23 },
    { field: "工作经历", method: "结构化匹配", precision: 90.1, recall: 88.6, f1: 89.3, errors: 18 },
  ],
  confusion: { tp: 43, fp: 5, fn: 4, tn: 48 },
  groups: [
    { dimension: "岗位类型", group: "人工智能", samples: 32, precision: 94.2, recall: 91.8, f1: 93.0, threshold: 88 },
    { dimension: "岗位类型", group: "大数据", samples: 30, precision: 91.3, recall: 88.7, f1: 90.0, threshold: 88 },
    { dimension: "岗位类型", group: "物联网", samples: 29, precision: 90.5, recall: 89.1, f1: 89.8, threshold: 88 },
    { dimension: "岗位类型", group: "智能系统", samples: 29, precision: 89.6, recall: 87.4, f1: 88.5, threshold: 88 },
    { dimension: "数据来源", group: "招聘平台", samples: 52, precision: 94.0, recall: 92.1, f1: 93.0, threshold: 88 },
    { dimension: "数据来源", group: "企业官网", samples: 43, precision: 91.5, recall: 89.8, f1: 90.6, threshold: 88 },
    { dimension: "数据来源", group: "政务平台", samples: 25, precision: 86.4, recall: 83.1, f1: 84.7, threshold: 88 },
    { dimension: "文件格式", group: "DOCX", samples: 31, precision: 96.1, recall: 94.2, f1: 95.1, threshold: 88 },
    { dimension: "文件格式", group: "文本 PDF", samples: 37, precision: 93.0, recall: 91.3, f1: 92.1, threshold: 88 },
    { dimension: "文件格式", group: "扫描 PDF", samples: 18, precision: 82.0, recall: 78.6, f1: 80.3, threshold: 88 },
  ],
  versions: [
    { metric: "JD 字段 F1", previous: 91.8, current: 93.6, tolerance: 1 },
    { metric: "技能召回率", previous: 90.2, current: 94.1, tolerance: 1 },
    { metric: "项目经历 F1", previous: 88.6, current: 87.2, tolerance: 1 },
    { metric: "匹配 F1", previous: 89.4, current: 91.1, tolerance: 1 },
    { metric: "扫描 PDF F1", previous: 81.7, current: 80.3, tolerance: 1 },
  ],
  errors: [
    { id: "ERR-038", task: "简历解析", sample: "RES-071", group: "扫描PDF", field: "项目经历", severity: "high", type: "OCR识别错误", expected: "智慧园区物联网平台", actual: "智慧园区物联同平台", status: "待修复" },
    { id: "ERR-034", task: "JD解析", sample: "JD-106", group: "政务平台", field: "必备技能", severity: "medium", type: "技能同义词未归一", expected: "Spring Boot", actual: "SpringBoot（未归一）", status: "分析中" },
    { id: "ERR-029", task: "人岗匹配", sample: "PAIR-083", group: "人工智能", field: "匹配结论", severity: "high", type: "能力权重不合理", expected: "不匹配 / 62分", actual: "匹配 / 81分", status: "待修复" },
    { id: "ERR-021", task: "JD解析", sample: "JD-077", group: "企业官网", field: "岗位职责", severity: "low", type: "字段边界错误", expected: "3条职责", actual: "第3条被并入任职要求", status: "已确认" },
    { id: "ERR-016", task: "简历解析", sample: "RES-044", group: "DOCX", field: "工作经历", severity: "medium", type: "项目与经历混淆", expected: "2段工作经历", actual: "识别为1段经历+1段项目", status: "已修复" },
  ],
  samples: [
    { id: "JD-106", source: "政务平台", jobType: "大数据", field: "必备技能", raw: "熟悉 SpringBoot、MyBatis 及主流关系型数据库，具备政务数据治理经验。", expected: ["Spring Boot", "MyBatis", "关系型数据库", "数据治理"], predicted: ["SpringBoot", "MyBatis", "关系型数据库"], tags: { fp: ["SpringBoot"], fn: ["Spring Boot", "数据治理"] } },
    { id: "JD-077", source: "企业官网", jobType: "物联网", field: "岗位职责", raw: "负责设备接入、协议适配；参与边缘网关研发；保障平台稳定运行。", expected: ["设备接入与协议适配", "边缘网关研发", "平台稳定性保障"], predicted: ["设备接入与协议适配", "边缘网关研发"], tags: { fp: [], fn: ["平台稳定性保障"] } },
  ],
};

export function getEvaluationCenterData() { return wait(evaluationData); }
export function runEvaluationTask() { return wait({ success: true, completedAt: new Date().toISOString() }, 900); }
