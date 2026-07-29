export function parseMatchArray(value) {
  if (Array.isArray(value)) return value.map(String).map(item => item.trim()).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) return parsed.map(String).map(item => item.trim()).filter(Boolean);
  } catch {
    // 兼容数据库中的逗号、顿号、竖线和换行分隔格式。
  }
  return String(value).split(/[,，、|\n]/)
    .map(item => item.replace(/^[\s"'\[]+|[\s"'\]]+$/g, '').trim())
    .filter(Boolean);
}

const normalize = value => String(value || '').toLowerCase().replace(/[\s._-]+/g, '');

function requiredYears(value) {
  const text = String(value || '');
  const range = text.match(/(\d+(?:\.\d+)?)\s*[-~—至]\s*(\d+(?:\.\d+)?)\s*年/);
  if (range) return Number(range[1]);
  const minimum = text.match(/(\d+(?:\.\d+)?)\s*年(?:以上|\+|及以上)/);
  if (minimum) return Number(minimum[1]);
  const simple = text.match(/(?:经验|工作)\D{0,8}(\d+(?:\.\d+)?)\s*年/);
  return simple ? Number(simple[1]) : null;
}

function educationRank(value) {
  const text = String(value || '');
  if (/博士/.test(text)) return 5;
  if (/硕士|研究生/.test(text)) return 4;
  if (/本科|学士/.test(text)) return 3;
  if (/大专|专科/.test(text)) return 2;
  if (/高中|中专/.test(text)) return 1;
  return null;
}

function directionScore(job, resume) {
  const targets = parseMatchArray(resume?.targetPositions);
  const jobTitle = normalize(job?.title || job?.name);
  if (!targets.length || !jobTitle) return null;
  if (targets.some(target => normalize(target).includes(jobTitle) || jobTitle.includes(normalize(target)))) return 100;
  const words = ['java', 'python', 'ai', '人工智能', '大模型', '前端', '后端', '数据', '嵌入式', '测试', '产品', '云原生', '架构', '运维', '算法', '物联网'];
  const jobWords = words.filter(word => jobTitle.includes(normalize(word)));
  if (!jobWords.length) return null;
  const targetText = normalize(targets.join(' '));
  return jobWords.filter(word => targetText.includes(normalize(word))).length / jobWords.length * 100;
}

export function calculateCandidateMatch(job, resume) {
  const requiredSkills = parseMatchArray(job?.tags);
  const resumeSkills = parseMatchArray(resume?.skills);
  const resumeSkillSet = new Set(resumeSkills.map(normalize));
  const matchedSkills = requiredSkills.filter(skill => resumeSkillSet.has(normalize(skill)));
  const missingSkills = requiredSkills.filter(skill => !resumeSkillSet.has(normalize(skill)));
  const dimensions = [];
  if (requiredSkills.length) {
    dimensions.push({ name: '必备技能', score: matchedSkills.length / requiredSkills.length * 100, weight: .4 });
    const projectText = normalize(resume?.projectExperience);
    if (projectText) {
      dimensions.push({
        name: '项目经验',
        score: requiredSkills.filter(skill => projectText.includes(normalize(skill))).length / requiredSkills.length * 100,
        weight: .2,
      });
    }
  }
  const years = requiredYears(job?.requirements);
  const resumeYears = Number(resume?.workYears);
  if (years != null && Number.isFinite(resumeYears)) dimensions.push({ name: '工作经验', score: resumeYears / years * 100, weight: .15 });
  const requiredEducation = educationRank(job?.requirements);
  const resumeEducation = educationRank(resume?.education);
  if (requiredEducation != null && resumeEducation != null) dimensions.push({ name: '学历要求', score: resumeEducation / requiredEducation * 100, weight: .15 });
  const direction = directionScore(job, resume);
  if (direction != null) dimensions.push({ name: '岗位方向', score: direction, weight: .1 });
  const weight = dimensions.reduce((sum, item) => sum + item.weight, 0);
  const score = weight
    ? Math.round(dimensions.reduce((sum, item) => sum + Math.min(100, Math.max(0, item.score)) * item.weight, 0) / weight)
    : 0;
  return {
    score,
    matchedSkills,
    missingSkills,
    dimensions: dimensions.map(item => ({ ...item, score: Math.round(Math.min(100, Math.max(0, item.score))) })),
  };
}
