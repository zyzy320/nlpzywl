import request from "@/utils/request";

const DELIVERY_STORAGE_KEY = "zywl_resume_deliveries";

const fallbackResumeNames = ["张雨晴", "李想", "王一诺", "陈思远"];

function canUseStorage() {
  return typeof window !== "undefined" && window.localStorage;
}

function readDeliveries() {
  if (!canUseStorage()) return [];
  try {
    const value = JSON.parse(window.localStorage.getItem(DELIVERY_STORAGE_KEY) || "[]");
    return Array.isArray(value) ? value : [];
  } catch {
    return [];
  }
}

function writeDeliveries(list) {
  if (!canUseStorage()) return;
  window.localStorage.setItem(DELIVERY_STORAGE_KEY, JSON.stringify(list));
}

function dedupeDeliveries(list) {
  const seen = new Set();
  const result = [];
  for (const item of list) {
    const key = String(item?.id || "");
    if (!key || seen.has(key)) continue;
    seen.add(key);
    result.push(item);
  }
  return result;
}

function parseList(value) {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    return Array.isArray(parsed) ? parsed.filter(Boolean) : [];
  } catch {
    return String(value)
      .split(/[,，、|;；\n]+/)
      .map((item) => item.trim())
      .filter(Boolean);
  }
}

function itemName(item) {
  if (item && typeof item === "object") return String(item.name || "").trim();
  return String(item || "").trim();
}

function normalizeText(value) {
  return String(value || "").trim();
}

function normalizeSkillKey(value) {
  return normalizeText(value)
    .toLowerCase()
    .replace(/[()\s（）：:·.\-_/]/g, "");
}

function isPlaceholderOwner(value) {
  return !value || ["招聘负责人", "负责人", "待定", "暂无"].includes(String(value).trim());
}

function inferJobMeta(title = "", skills = []) {
  const text = `${title} ${skills.join(" ")}`;
  const rules = [
    { keywords: ["安全", "渗透", "漏洞", "WAF", "应急响应"], department: "安全保障部", owner: "马强" },
    { keywords: ["AI", "算法", "大模型", "RAG", "NLP"], department: "AI创新部", owner: "陈明" },
    { keywords: ["前端", "Vue", "TypeScript"], department: "前端组", owner: "王芳" },
    { keywords: ["Java", "后端", "微服务", "Spring"], department: "后端组", owner: "李强" },
    { keywords: ["数据", "SQL", "治理", "分析"], department: "数据平台部", owner: "孙丽" },
    { keywords: ["产品", "需求", "用户研究"], department: "产品部", owner: "何敏" },
    { keywords: ["测试", "质量", "自动化"], department: "质量保障部", owner: "周敏" },
    { keywords: ["运维", "云原生", "Kubernetes"], department: "基础架构部", owner: "郑凯" },
    { keywords: ["设计", "交互", "Figma"], department: "设计中心", owner: "林静" },
    { keywords: ["项目", "PMP", "敏捷"], department: "项目管理部", owner: "吴昊" },
    { keywords: ["工业", "制造", "OPC", "时序"], department: "智能制造事业部", owner: "刘洋" },
  ];
  return rules.find((rule) => rule.keywords.some((keyword) => text.includes(keyword))) || {
    department: "招聘管理部",
    owner: "招聘负责人",
  };
}

function extractNameFromResumeName(value) {
  const text = normalizeText(value);
  const match = text.match(/[_-]([\u4e00-\u9fa5]{2,4})(?:[_-]|\.|$)/);
  return match?.[1] || "";
}

function inferEducationLevel(value) {
  const match = normalizeText(value).match(/博士研究生|博士|硕士研究生|硕士|本科|大专|专科|高中|中专/);
  return match?.[0] || "";
}

function estimateWorkYears(resume) {
  const explicit = normalizeText(resume.workYears || resume.experience || resume.content?.workYears);
  if (explicit) return explicit;
  const workText = normalizeText(resume.workExperience || resume.content?.workText);
  const years = [...workText.matchAll(/20\d{2}/g)].map((match) => Number(match[0]));
  if (years.length >= 2) {
    const span = Math.max(...years) - Math.min(...years);
    return `${Math.max(1, span)}年`;
  }
  return workText ? "1-3年" : "待补充";
}

function calculateCompleteness(resume) {
  const fields = [
    resume.realName || resume.content?.name,
    resume.phone || resume.content?.phone,
    resume.email || resume.content?.email,
    resume.city,
    resume.photoUrl || resume.content?.photo,
    resume.resumeFileUrl || resume.fileUrl,
    parseList(resume.targetPositions || resume.targetJob).length,
    resume.education || resume.educationExperience || resume.content?.educationText,
    resume.workYears || resume.workExperience || resume.content?.workText,
    parseList(resume.skills || resume.content?.skillsText).length,
    resume.projectExperience,
    resume.professionalSummary,
  ];
  return Math.round((fields.filter(Boolean).length / fields.length) * 100);
}

export function normalizeDeliveryResume(resume = {}) {
  const targets = parseList(resume.targetPositions || resume.targetJob).map(itemName).filter(Boolean);
  const skills = [
    ...parseList(resume.skills).map(itemName),
    ...parseList(resume.content?.skillsText).map(itemName),
  ].filter(Boolean);
  const certificates = parseList(resume.certificates || resume.content?.certificates || resume.content?.certificatesText)
    .map((item) => (item && typeof item === "object" ? item : { name: itemName(item) }))
    .filter((item) => item.name);
  const resumeName = normalizeText(resume.resumeName || resume.name || resume.originalFileName) || "未命名简历";
  const realName = normalizeText(resume.realName || resume.content?.name)
    || extractNameFromResumeName(resumeName)
    || fallbackResumeNames[Math.abs(Number(resume.id) || resumeName.length) % fallbackResumeNames.length];

  return {
    id: resume.id || resume.resumeId || `resume-${Date.now()}`,
    type: resume.resumeType || resume.type || "generated",
    resumeName,
    realName,
    targetJob: targets[0] || "求职意向待完善",
    targetPositions: targets,
    city: resume.city || "城市不限",
    phone: resume.phone || resume.content?.phone || "",
    email: resume.email || resume.content?.email || "",
    photoUrl: resume.photoUrl || resume.content?.photo || "",
    resumeFileUrl: resume.resumeFileUrl || resume.fileUrl || "",
    originalFileName: resume.originalFileName || resumeName,
    education: resume.education || inferEducationLevel(resume.educationExperience || resume.content?.educationText),
    educationExperience: resume.educationExperience || resume.content?.educationText || "",
    workYears: estimateWorkYears(resume),
    workExperience: resume.workExperience || resume.content?.workText || "",
    projectExperience: resume.projectExperience || "",
    professionalSummary: resume.professionalSummary || "",
    skills: [...new Set(skills)],
    certificates,
    completeness: resume.completeness || calculateCompleteness(resume),
    raw: resume,
  };
}

function normalizeJob(job = {}) {
  const skills = parseList(job.skills || job.tags).map(itemName).filter(Boolean);
  const title = job.name || job.title || "未命名岗位";
  const inferredMeta = inferJobMeta(title, skills);
  const recruiter = isPlaceholderOwner(job.recruiter) ? "" : job.recruiter;
  return {
    id: job.id || job.jobId || job.name || job.title,
    title,
    city: job.city || job.location || "",
    district: job.district || "",
    company: job.company || "企业",
    salary: job.salary || "薪资面议",
    department: job.department || inferredMeta.department,
    owner: job.owner || inferredMeta.owner || recruiter,
    recruiter,
    skills,
    duties: Array.isArray(job.duties) ? job.duties : parseList(job.duties || job.jd || job.requirements),
  };
}

function skillMatched(requiredSkill, candidateSkills) {
  const requiredKey = normalizeSkillKey(requiredSkill);
  return candidateSkills.find((skill) => {
    const key = normalizeSkillKey(skill);
    return key === requiredKey || key.includes(requiredKey) || requiredKey.includes(key);
  });
}

function buildMatch(job, resume) {
  const requiredSkills = job.skills.length ? job.skills : parseList(resume.targetJob).map(itemName);
  const candidateSkills = resume.skills;
  const fullMatch = [];
  const noMatch = [];

  requiredSkills.forEach((skill) => {
    if (skillMatched(skill, candidateSkills)) fullMatch.push(skill);
    else noMatch.push(skill);
  });

  const transferSkills = candidateSkills
    .filter((skill) => !requiredSkills.some((required) => skillMatched(required, [skill])))
    .slice(0, 3);
  const fullCount = fullMatch.length;
  const transferCount = transferSkills.length;
  const total = Math.max(requiredSkills.length, 1);
  const coverage = Math.min(95, Math.round(((fullCount + transferCount * 0.35) / total) * 100));
  const completenessBoost = Math.round((resume.completeness || 60) * 0.12);
  const matchScore = Math.max(55, Math.min(92, Math.round(coverage * 0.72 + completenessBoost + 12)));
  const partialMatch = noMatch.length && transferSkills.length ? noMatch.slice(0, Math.min(2, transferSkills.length)) : [];
  const missing = noMatch.filter((skill) => !partialMatch.includes(skill));

  return {
    requiredSkills,
    fullMatch,
    partialMatch,
    noMatch: missing,
    transferSkills,
    skillCoverage: coverage,
    matchScore,
    conclusion: matchScore >= 85 ? "strong" : matchScore >= 70 ? "recommend" : matchScore >= 60 ? "pending" : "reject",
  };
}

function scoreByResumeFact(resume, base) {
  return Math.max(58, Math.min(94, Math.round(base + (resume.completeness - 70) * 0.18)));
}

function buildDiagnosis(delivery) {
  const { resumeSnapshot: resume, jobSnapshot: job, matchScore, skillCoverage } = delivery;
  const skillMatch = buildMatch(job, resume);
  const educationScore = scoreByResumeFact(resume, resume.education ? 82 : 68);
  const projectScore = scoreByResumeFact(resume, resume.projectExperience || resume.workExperience ? 80 : 65);
  const experienceScore = scoreByResumeFact(resume, resume.workYears !== "待补充" ? 78 : 64);
  const stabilityScore = Math.max(62, Math.min(86, matchScore - 4));
  const skillScore = Math.max(58, Math.min(94, skillCoverage));
  const topSkills = skillMatch.requiredSkills.map((skill, index) => {
    const matched = skillMatch.fullMatch.includes(skill);
    const partial = skillMatch.partialMatch.includes(skill);
    return {
      name: skill,
      requirement: Math.max(72, 90 - index * 3),
      candidate: matched ? Math.max(76, 88 - index * 2) : partial ? 66 : 42,
    };
  });

  return {
    id: delivery.id,
    name: resume.realName,
    resumeUrl: resume.resumeFileUrl || "#",
    resumeName: resume.originalFileName || resume.resumeName,
    profile: {
      currentTitle: resume.targetJob,
      experience: resume.workYears,
      education: resume.educationExperience || resume.education || "学历待补充",
      location: resume.city,
      expectedSalary: "",
      phone: resume.phone,
      email: resume.email,
      recentCompanyCount: 1,
      age: 26,
    },
    stability: { companyCount3Years: 1, age: 26, score: stabilityScore, target: 75 },
    skillTags: resume.skills.map((name, index) => ({ name, confidence: Math.max(62, 92 - index * 5) })),
    projects: [
      resume.projectExperience && { name: "简历项目经历", match: projectScore },
      resume.workExperience && { name: "工作经历相关项目", match: Math.max(65, projectScore - 4) },
    ].filter(Boolean),
    radar: {
      indicators: [
        { name: "学历专业", max: 100 },
        { name: "项目经历", max: 100 },
        { name: "工作年限", max: 100 },
        { name: "稳定性", max: 100 },
        { name: "核心技能", max: 100 },
      ],
      candidate: [educationScore, projectScore, experienceScore, stabilityScore, skillScore],
      requirement: [80, 80, 75, 75, 82],
    },
    coverage: {
      full: skillMatch.fullMatch.length,
      partial: skillMatch.partialMatch.length,
      none: skillMatch.noMatch.length,
      transfer: skillMatch.transferSkills.length,
    },
    topSkills,
    dimensions: [
      { label: "学历专业", value: educationScore },
      { label: "项目经历", value: projectScore },
      { label: "工作年限", value: experienceScore },
      { label: "稳定性", value: stabilityScore },
      { label: "专业技能", value: skillScore },
    ],
    fullMatch: skillMatch.fullMatch,
    partialMatch: skillMatch.partialMatch,
    noMatch: skillMatch.noMatch.map((name) => ({ name, advice: "建议补充该技能的项目或实践描述" })),
    transferSkills: skillMatch.transferSkills.map((name) => ({ name, note: "可作为岗位相关能力迁移参考" })),
    gapNote: skillMatch.noMatch.length
      ? `简历已完成投递，需重点核验 ${skillMatch.noMatch.slice(0, 3).join("、")} 等岗位要求。`
      : "简历已完成投递，核心技能覆盖较好，可优先进入筛选。",
    remarks: [
      { author: "系统", date: delivery.submittedAt.slice(0, 10), content: "候选人从求职者端主动投递，已自动生成初筛诊断。" },
    ],
  };
}

export function listResumeDeliveries() {
  return readDeliveries();
}

export function listBackendResumeDeliveries() {
  return request({
    url: "/candidate/resume/deliveries",
    method: "get",
  });
}

/**
 * 读取岗位投递失败时保存在浏览器中的完整投递快照。
 * 仅作为未部署 ent_candidate 表时的兼容数据源。
 */
export function listLocalResumeDeliveries() {
  return readDeliveries();
}

export function listResumeDeliveryCandidates() {
  return readDeliveries().map((item) => item.candidate);
}

export function findResumeDelivery(id) {
  return readDeliveries().find((item) => String(item.id) === String(id));
}

export function deleteResumeDelivery(id) {
  const list = readDeliveries();
  const nextList = list.filter((item) => String(item.id) !== String(id));
  if (nextList.length === list.length) return false;
  writeDeliveries(nextList);
  return true;
}

function persistDelivery(delivery) {
  const list = readDeliveries().filter((item) => String(item.id) !== String(delivery.id));
  list.unshift(delivery);
  writeDeliveries(dedupeDeliveries(list).slice(0, 30));
}

export async function submitResumeDelivery({ job, resume }) {
  const jobSnapshot = normalizeJob(job);
  const resumeSnapshot = normalizeDeliveryResume(resume);
  const existingKey = `${jobSnapshot.id}-${resumeSnapshot.id}`;

  try {
    const response = await request({
      url: "/candidate/resume/deliveries",
      method: "post",
      data: {
        jobId: jobSnapshot.id,
        resumeId: resumeSnapshot.id,
      },
    });
    const payload = response?.data || response || {};
    const candidate = payload.candidate || {};
    const diagnosis = payload.diagnosis || buildDiagnosis({
      id: payload.id || candidate.id,
      jobSnapshot,
      resumeSnapshot,
      candidate: {
        ...candidate,
        id: payload.id || candidate.id || `delivery-${Date.now()}`,
        name: resumeSnapshot.realName,
        applyJob: jobSnapshot.title,
        applyJobId: jobSnapshot.id,
        department: jobSnapshot.department,
        owner: jobSnapshot.owner,
        recruiter: jobSnapshot.recruiter,
        parseStatus: "success",
        matchScore: candidate.matchScore || 0,
        skillCoverage: candidate.skillCoverage || 0,
        gaps: candidate.gaps || [],
        stage: candidate.stage || "screening",
        conclusion: candidate.conclusion || "pending",
        submittedAt: payload.submittedAt || new Date().toISOString(),
        resumeId: resumeSnapshot.id,
        source: "candidate_delivery",
      },
      diagnosis: payload.diagnosis || {},
    });
    const delivery = {
      id: String(payload.id || candidate.id || `delivery-${Date.now()}`),
      deliveryKey: existingKey,
      submittedAt: payload.submittedAt || new Date().toISOString(),
      jobSnapshot,
      resumeSnapshot,
      candidate: {
        id: String(candidate.id || payload.id || `delivery-${Date.now()}`),
        name: candidate.name || resumeSnapshot.realName,
        applyJob: candidate.applyJob || jobSnapshot.title,
        applyJobId: candidate.applyJobId || jobSnapshot.id,
        department: candidate.department || jobSnapshot.department,
        owner: candidate.owner || jobSnapshot.owner,
        recruiter: candidate.recruiter || jobSnapshot.recruiter,
        parseStatus: candidate.parseStatus || "success",
        matchScore: candidate.matchScore || 0,
        skillCoverage: candidate.skillCoverage || 0,
        gaps: candidate.gaps || [],
        stage: candidate.stage || "screening",
        conclusion: candidate.conclusion || "pending",
        submittedAt: payload.submittedAt || new Date().toISOString(),
        resumeId: candidate.resumeId || resumeSnapshot.id,
        source: candidate.source || "candidate_delivery",
      },
      diagnosis,
    };
    persistDelivery(delivery);
    return delivery;
  } catch {
    const match = buildMatch(jobSnapshot, resumeSnapshot);
    const submittedAt = new Date().toISOString();
    const delivery = {
      id: `delivery-${Date.now()}`,
      deliveryKey: existingKey,
      submittedAt,
      jobSnapshot,
      resumeSnapshot,
      candidate: {
        id: `delivery-${Date.now()}`,
        name: resumeSnapshot.realName,
        applyJob: jobSnapshot.title,
        applyJobId: jobSnapshot.id,
        department: jobSnapshot.department,
        owner: jobSnapshot.owner,
        recruiter: jobSnapshot.recruiter,
        parseStatus: "success",
        matchScore: match.matchScore,
        skillCoverage: match.skillCoverage,
        gaps: match.noMatch.slice(0, 4),
        stage: "screening",
        conclusion: match.conclusion,
        submittedAt,
        resumeId: resumeSnapshot.id,
        source: "candidate_delivery",
      },
    };
    delivery.diagnosis = buildDiagnosis(delivery);
    persistDelivery(delivery);
    return delivery;
  }
}

export function getResumeDeliveryDiagnosis(id) {
  return findResumeDelivery(id)?.diagnosis || null;
}

export function getResumeDeliveryPreview(id) {
  const delivery = findResumeDelivery(id);
  if (!delivery) return null;
  const resume = delivery.resumeSnapshot;
  return {
    sourceLabel: "求职者主动投递",
    fileName: resume.originalFileName || resume.resumeName,
    fileType: /\.pdf$/i.test(resume.originalFileName || "") ? "pdf" : "docx",
    previewUrl: resume.resumeFileUrl || "",
    hasOriginalFile: Boolean(resume.resumeFileUrl),
    resume: {
      name: resume.realName,
      phone: resume.phone,
      email: resume.email,
      city: resume.city,
      photoUrl: resume.photoUrl,
      education: resume.education || resume.educationExperience,
      workYears: resume.workYears,
      targetPositions: [delivery.jobSnapshot.title],
      professionalSummary: resume.professionalSummary,
      educationExperience: resume.educationExperience,
      workExperience: resume.workExperience,
      projectExperience: resume.projectExperience,
      skills: resume.skills,
      certificates: resume.certificates,
    },
  };
}

export function buildResumeDeliveryDownload(id) {
  const delivery = findResumeDelivery(id);
  if (!delivery) return null;
  const resume = delivery.resumeSnapshot;
  const text = [
    `${resume.realName} - ${delivery.jobSnapshot.title}`,
    `手机：${resume.phone || "未填写"}`,
    `邮箱：${resume.email || "未填写"}`,
    `城市：${resume.city || "未填写"}`,
    `学历：${resume.educationExperience || resume.education || "未填写"}`,
    `工作年限：${resume.workYears || "未填写"}`,
    "",
    "专业技能",
    resume.skills.join("、") || "未填写",
    "",
    "工作/项目经历",
    resume.projectExperience || resume.workExperience || "未填写",
  ].join("\n");
  return {
    fileName: `${resume.realName}-${delivery.jobSnapshot.title}-投递简历.txt`,
    blob: new Blob([text], { type: "text/plain;charset=utf-8" }),
  };
}
