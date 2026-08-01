<template>
  <div class="profile-page">
    <CandidateNavbar />
    <main>
      <header class="profile-hero">
        <div class="user">
            <span class="avatar">{{ (currentResume?.realName || '求')[0] }}</span>
            <div>
              <small>PERSONAL SKILL PORTRAIT</small>
              <h1>{{ currentResume?.realName || '求职者' }} · 个人技能画像</h1>
              <p>求职方向：{{ resumeTargetText }}</p>
          </div>
        </div>
        <div class="hero-right">
          <div class="resume-switch">
            <small>当前简历</small>
            <el-select v-model="currentResumeId" @change="onResumeChange">
              <el-option v-for="r in resumeList" :key="r.id" :label="r.resumeName" :value="r.id" />
            </el-select>
          </div>
          <div class="updated">
            <i class="fas fa-clock"></i> 画像更新于 {{ currentResume?.updatedAt || '暂无' }}
          </div>
        </div>
      </header>
      <section class="profile-actions">
        <div>
          <b>个人画像已生成</b>
          <p>基于技能、项目经历和职业偏好生成完整简历内容。</p>
        </div>
        <button type="button" @click="generateResume">
          <i class="fas fa-file-pen"></i> 根据画像生成完整简历
        </button>
      </section>

      <section class="metrics">
        <article v-for="m in metrics" :key="m.label">
          <span :style="{ background: m.color }">
            <i :class="m.icon"></i>
          </span>
          <div>
            <b>{{ m.value }}</b>
            <p>{{ m.label }}</p>
          </div>
        </article>
      </section>

      <section id="emerging-jobs" class="emerging-recommendations">
        <div class="section-head">
          <div class="section-title-with-index">
            <div>
              <span>EMERGING JOBS</span>
              <h2>岗位推荐</h2>
              <p>岗位来自岗位库，匹配度按当前结构化简历技能与岗位技能标签计算。</p>
            </div>
          </div>
          <router-link to="/jobs">查看全部岗位</router-link>
        </div>
        <div class="recommend-switch" role="tablist">
          <button type="button" :class="{ active: recommendationType === 'regular' }" @click="selectRecommendation('regular')">
            普通岗位
          </button>
          <button type="button" :class="{ active: recommendationType === 'emerging' }" @click="selectRecommendation('emerging')">
            <i class="fas fa-star"></i> 新兴岗位
          </button>
        </div>
        <h3 v-if="recommendationType === 'regular'" class="recommend-module-title">普通岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'regular'">
            <article v-for="job in (showAllRecommendations ? regularJobs : regularJobs.slice(0, 3))" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em class="rise">新兴度 {{ job.emergingScore }}</em>
            </header>
            <h3>{{ job.name }}<i v-if="job.emergingScore >= 80" class="fas fa-fire trend-fire" title="高新兴度岗位"></i></h3>
            <p>{{ job.reason }}</p>
              <b class="match-percent">{{ job.match == null ? '待匹配' : `${job.match}%` }}</b>
              <div class="job-match-wrap">
                <router-link :to="{ path: '/candidate/jobParse', query: { jobId: job.id, job: job.name, from: 'profile' } }" class="job-match-btn">查看岗位内容</router-link>
              </div>
            </article>
          </template>
        </div>
        <button v-if="recommendationType === 'regular' && regularJobs.length > 3" type="button" class="recommend-expand" @click="showAllRecommendations = !showAllRecommendations"><i class="fas" :class="showAllRecommendations ? 'fa-angle-up' : 'fa-angle-down'"></i>{{ showAllRecommendations ? '收起岗位' : '展开更多岗位' }}</button>
        <h3 v-if="recommendationType === 'emerging'" class="recommend-module-title emerging-title">新兴岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'emerging'">
            <article v-for="job in (showAllRecommendations ? emergingJobs : emergingJobs.slice(0, 3))" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em class="rise">新兴度 {{ job.emergingScore }}</em>
            </header>
            <h3>{{ job.name }}<i v-if="job.emergingScore >= 80" class="fas fa-fire trend-fire" title="高新兴度岗位"></i></h3>
            <p>{{ job.reason }}</p>
              <b class="match-percent">{{ job.match == null ? '待匹配' : `${job.match}%` }}</b>
              <div class="job-match-wrap">
                <router-link :to="{ path: '/candidate/jobParse', query: { jobId: job.id, job: job.name, from: 'profile' } }" class="job-match-btn">查看岗位内容</router-link>
              </div>
            </article>
          </template>
        </div>
        <button v-if="recommendationType === 'emerging' && emergingJobs.length > 3" type="button" class="recommend-expand" @click="showAllRecommendations = !showAllRecommendations"><i class="fas" :class="showAllRecommendations ? 'fa-angle-up' : 'fa-angle-down'"></i>{{ showAllRecommendations ? '收起岗位' : '展开更多岗位' }}</button>
      </section>

      <section class="visual-grid">
        <article>
          <header>
            <h2>技能分类雷达图</h2>
            <span>按简历技能数量统计</span>
          </header>
          <div ref="radarChart" class="chart"></div>
          <div class="radar-legend">
            <div v-for="item in radarLegendItems" :key="item.name" class="radar-legend__item">
              <b>{{ item.name }}</b>
              <em>{{ item.desc }}</em>
              <span class="radar-legend__count">{{ item.value }}项</span>
            </div>
          </div>
        </article>
        <article>
          <header>
            <h2>技能分类环形图</h2>
            <span>当前简历技能结构</span>
          </header>
          <div ref="pieChart" class="chart"></div>
        </article>
        <article>
          <header>
            <h2>岗位需求覆盖</h2>
            <span>简历技能在岗位库出现次数</span>
          </header>
          <div ref="barChart" class="chart"></div>
        </article>
        <article>
          <header>
            <h2>高匹配岗位</h2>
            <span>当前简历技能匹配 TOP 6</span>
          </header>
          <div ref="trendChart" class="chart"></div>
        </article>
        <article class="graph-panel">
          <header>
            <h2>个人技能关系图谱</h2>
            <span>技能关联与能力辐射</span>
          </header>
          <div ref="graphChart" class="graph"></div>
        </article>
      </section>

      <!-- <section class="ability-gap-section">
        <div class="section-head">
          <div>
            <span>ABILITY GAP</span>
            <h2>能力差距</h2>
            <p>根据目标岗位要求识别当前能力短板，明确下一步提升方向。</p>
          </div>
          <strong class="gap-improvement">预计提升 8%</strong>
        </div>
        <div class="ability-gap-grid">
          <article>
            <h3><i class="fas fa-circle-check"></i> 已掌握技能</h3>
            <div class="ability-tags"><span v-for="skill in matchedProfileSkills" :key="skill" class="gap-met">{{ skill }}</span></div>
          </article>
          <article>
            <h3><i class="fas fa-arrow-trend-up"></i> 需要补齐</h3>
            <div class="ability-tags"><span v-for="skill in missingProfileSkills" :key="skill" class="gap-missing">{{ skill }}</span></div>
          </article>
            <article class="gap-suggestion">
              <h3><i class="fas fa-lightbulb"></i> 提升建议</h3>
              <p>{{ profileGapSuggestion }}</p>
              <router-link :to="{ path: '/candidate/jobParse', query: { jobId: primaryRecommendation.jobId, resumeId: currentResumeId }, hash: '#learning-plan' }">进入学习计划 <i class="fas fa-arrow-right"></i></router-link>
          </article>
        </div>
      </section> -->

      <section class="skill-section">
        <div class="section-head">
          <div>
            <span>SKILL LIBRARY</span>
            <h2>技能列表</h2>
            <p>共 {{ resumeSkills.length }} 项技能，全部来自当前结构化简历。</p>
          </div>
          <div class="legend"><i></i> 数据库简历已解析</div>
        </div>

        <div class="category-tabs">
          <button
            v-for="cat in categories"
            :key="cat"
            :class="{ active: activeCategory === cat }"
            @click="activeCategory = cat"
          >
            {{ cat }}
          </button>
        </div>

        <div class="skill-table">
          <div class="table-head">
            <span>技能名称</span>
            <span>技能分类</span>
            <span>技能来源</span>
            <span>岗位引用次数</span>
            <span>匹配岗位数</span>
            <span>技能证据</span>
          </div>
          <div
            v-for="skill in displayedSkills"
            :key="skill.name"
            class="table-row"
          >
            <b>{{ skill.name }}</b>
            <span>{{ skill.category }}</span>
            <span class="source">{{ skill.source }}</span>
            <span>{{ skill.jobCount }} 次</span>
            <span>{{ skill.matchedJobCount }} 个</span>
            <button @click="showEvidence(skill)">查看证据</button>
          </div>
        </div>
      </section>
    </main>

    <el-dialog v-model="evidenceVisible" title="技能证据" width="520px">
      <div v-if="selectedSkill" class="evidence">
        <h2>{{ selectedSkill.name }}</h2>
        <p>分类：{{ selectedSkill.category }} · 来源：{{ selectedSkill.source }}</p>
        <div>
          <i class="fas fa-folder-open"></i>
          <span>
            <b>简历项目经历</b>
            <small>{{ currentResume?.projectExperience || '简历暂未填写项目经历' }}</small>
          </span>
        </div>
        <div>
          <i class="fas fa-briefcase"></i>
          <span>
            <b>岗位库引用情况</b>
            <small>该技能被 {{ selectedSkill.jobCount }} 条岗位标签引用，可匹配 {{ selectedSkill.matchedJobCount }} 个岗位。</small>
          </span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { listApprovedJobs } from '@/api/candidate/jobs';
import { listCandidateResumes } from '@/api/candidate/resume';
import { getCandidateRecommendations } from '@/api/candidate/match';

const resumeList = ref([]);
const currentResumeId = ref(null);
const currentResume = ref(null);
const resumeTargetText = computed(() => parseJsonArray(currentResume.value?.targetPositions).join(' / ') || '待完善');
const rawProfileJobs = ref([]);
const profileRecommendations = ref([]);

async function onResumeChange(val) {
  const resume = resumeList.value.find((item) => item.id === val);
  if (!resume) return;
  currentResume.value = resume;
  activeCategory.value = '全部';
  await applyJobMatches();
  nextTick(() => initCharts());
  ElMessage.success(`已切换到「${resume.resumeName}」`);
}

const resumeSkills = computed(() => parseJsonArray(currentResume.value?.skills));
const resumeCompleteness = computed(() => {
  const resume = currentResume.value;
  if (!resume) return 0;
  const fields = [
    resume.realName,
    parseJsonArray(resume.targetPositions).length,
    resume.education,
    resume.workYears,
    resumeSkills.value.length,
    resume.projectExperience,
    parseJsonArray(resume.certificates).length,
    resume.professionalSummary,
  ];
  return Math.round((fields.filter(Boolean).length / fields.length) * 100);
});

const metrics = computed(() => [
  { label: '简历技能数量', value: resumeSkills.value.length, icon: 'fas fa-layer-group', color: '#0e8297' },
  { label: '岗位相关技能', value: skillRows.value.filter((skill) => skill.jobCount > 0).length, icon: 'fas fa-star', color: '#695bd7' },
  { label: '工作 / 项目年限', value: `${currentResume.value?.workYears ?? 0} 年`, icon: 'fas fa-briefcase', color: '#e69a39' },
  { label: '资料完整度', value: `${resumeCompleteness.value}%`, icon: 'fas fa-circle-check', color: '#1b9b6a' },
]);

const emergingJobs = ref([]);
const regularJobs = ref([]);
const router = useRouter();

const recommendationType = ref('regular');
const showAllRecommendations = ref(false);

function summarizeJobText(value) {
  if (!value) return '岗位库暂未维护详细岗位介绍。';
  let text = String(value);
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed)) {
      text = parsed
        .map((item) => typeof item === 'string' ? item : item.content || item.name || item.label || '')
        .filter(Boolean)
        .join('；');
    }
  } catch {
    // 兼容 job_position 中保存的普通文本。
  }
  const normalized = text.replace(/\s+/g, ' ').replace(/^\s*\d+\s*[.、．]\s*/, '').trim();
  return normalized.length > 90 ? `${normalized.slice(0, 90)}…` : normalized;
}

function parseJobTags(value) {
  if (Array.isArray(value)) return value.map(String).map((item) => item.trim()).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) {
      return parsed.map(String).map((item) => item.trim()).filter(Boolean);
    }
  } catch {
    // 兼容旧数据中的逗号、顿号或竖线分隔文本。
  }
  return String(value)
    .split(/[,，、|\n]/)
    .map((item) => item.replace(/^[\s"'\[]+|[\s"'\]]+$/g, '').trim())
    .filter(Boolean);
}

function parseJsonArray(value) {
  if (Array.isArray(value)) return value.map(String).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    return Array.isArray(parsed) ? parsed.map(String).filter(Boolean) : [];
  } catch {
    return String(value).split(/[,，、|\n]/).map((item) => item.trim()).filter(Boolean);
  }
}

function normalizeSkill(value) {
  return String(value).toLowerCase().replace(/[\s._-]+/g, '');
}

function normalizeProfileJob(recommendation) {
  const job = recommendation.job || {};
  const emergingScore = Number(job.emergingScore || 0);
  const jobSkills = parseJobTags(job.tags);
  const firstTag = jobSkills[0];
  const matchedSkills = recommendation.matchedSkills || [];
  const match = recommendation.compositeScore;
  const detail = matchedSkills.length
    ? `已匹配技能：${matchedSkills.join('、')}；岗位要求 ${jobSkills.length} 项，当前命中 ${matchedSkills.length} 项。`
    : summarizeJobText(job.jd || job.requirements);
  return {
    id: job.id,
    name: job.title || '未命名岗位',
    tag: firstTag || job.company || '岗位库',
    emergingScore,
    match,
    reason: detail,
  };
}

async function applyJobMatches() {
  if (!currentResumeId.value) return;
  const response = await getCandidateRecommendations({ resumeId: currentResumeId.value, limit: 100 });
  profileRecommendations.value = response.data || [];
  const jobs = profileRecommendations.value.map(normalizeProfileJob);
  regularJobs.value = jobs.filter((job) => job.emergingScore < 70).slice(0, 9);
  emergingJobs.value = jobs.filter((job) => job.emergingScore >= 70).slice(0, 9);
}

const primaryRecommendation = computed(() => profileRecommendations.value[0] || {});
const matchedProfileSkills = computed(() => primaryRecommendation.value.matchedSkills || []);
const missingProfileSkills = computed(() => primaryRecommendation.value.missingSkills || []);
const profileGapSuggestion = computed(() => missingProfileSkills.value.length
  ? `建议优先补齐 ${missingProfileSkills.value.slice(0, 3).join('、')}，并通过项目实践沉淀岗位能力证据。`
  : '当前核心技能覆盖较好，建议继续完成综合项目并量化成果。');

async function loadProfileData() {
  try {
    const [jobResponse, resumeResponse] = await Promise.all([
      listApprovedJobs(),
      listCandidateResumes(),
    ]);
    resumeList.value = resumeResponse.data || [];
    currentResume.value = resumeList.value.find((resume) => resume.isDefault) || resumeList.value[0] || null;
    currentResumeId.value = currentResume.value?.id || null;
    rawProfileJobs.value = jobResponse.rows || [];
    await applyJobMatches();
    if (!currentResume.value) {
      ElMessage.warning('当前账号暂无结构化简历，岗位匹配度暂不可用');
    }
  } catch {
    regularJobs.value = [];
    emergingJobs.value = [];
    ElMessage.error('简历或岗位数据加载失败，请稍后重试');
  }
}

function selectRecommendation(type) {
  recommendationType.value = type;
  showAllRecommendations.value = false;
  nextTick(() => setupScrollReveal());
}

/**
 * 根据当前个人技能画像生成完整简历。
 * @returns {void} 跳转到简历意向页面并预填求职方向。
 */
function generateResume() {
  ElMessage.success('正在根据个人画像整理完整简历');
  router.push({
    path: '/candidate/resume-intent',
    query: { job: parseJsonArray(currentResume.value?.targetPositions)[0] || '' },
  });
}

const categoryDescriptions = {
  '编程语言': '掌握的编程语言种类',
  '框架与测试': '使用过的开发框架和测试工具',
  '数据存储': '数据库与存储相关技能',
  '中间件': '消息队列等中间件使用经验',
  '工具与平台': '开发协作工具与平台能力',
  '嵌入式': '嵌入式开发相关技能',
  '数据与算法': '数据分析、算法与AI模型',
  '产品与业务': '产品思维与业务理解',
  '其他技能': '其他领域的补充技能',
};

function classifySkill(skill) {
  const value = normalizeSkill(skill);
  if (/java$|python|javascript|typescript|^c$|c\+\+|golang|^go$|kotlin|php|rust/.test(value)) return '编程语言';
  if (/spring|mybatis|vue|react|angular|pinia|element|selenium|junit|pytest/.test(value)) return '框架与测试';
  if (/mysql|redis|mongodb|oracle|postgres|sql$|elasticsearch/.test(value)) return '数据存储';
  if (/rabbitmq|kafka|rocketmq|mqtt|消息队列/.test(value)) return '中间件';
  if (/docker|kubernetes|linux|git|vite|jmeter|postman|powerbi|tableau|excel|axure|figma/.test(value)) return '工具与平台';
  if (/stm32|freertos|uart|spi|i2c|示波器|电路/.test(value)) return '嵌入式';
  if (/数据分析|数据清洗|统计分析|机器学习|numpy|pandas|算法/.test(value)) return '数据与算法';
  if (/需求分析|产品规划|用户研究|竞品分析|项目管理|敏捷开发|原型设计/.test(value)) return '产品与业务';
  return '其他技能';
}

const jobSkillUsage = computed(() => {
  const usage = new Map();
  rawProfileJobs.value.forEach((job) => {
    const tags = parseJobTags(job.tags);
    const uniqueTags = new Set(tags.map(normalizeSkill));
    tags.forEach((tag) => {
      const key = normalizeSkill(tag);
      const current = usage.get(key) || { references: 0, jobs: 0 };
      current.references += 1;
      usage.set(key, current);
    });
    uniqueTags.forEach((key) => {
      const current = usage.get(key) || { references: 0, jobs: 0 };
      current.jobs += 1;
      usage.set(key, current);
    });
  });
  return usage;
});

const skillRows = computed(() => resumeSkills.value.map((name) => {
  const usage = jobSkillUsage.value.get(normalizeSkill(name)) || { references: 0, jobs: 0 };
  return {
    name,
    category: classifySkill(name),
    source: '当前结构化简历',
    jobCount: usage.references,
    matchedJobCount: usage.jobs,
  };
}));

const categories = computed(() => [
  '全部',
  ...new Set(skillRows.value.map((skill) => skill.category)),
]);

const activeCategory = ref('全部');

/**
 * 根据当前选中的分类，计算展示的技能列表
 * @returns {Array} 转换为对象数组的技能数据
 */
const displayedSkills = computed(() => {
  if (activeCategory.value === '全部') return skillRows.value;
  return skillRows.value.filter((skill) => skill.category === activeCategory.value);
});

const evidenceVisible = ref(false);
const selectedSkill = ref();

/**
 * 展示技能证据弹窗
 * @param {Object} skill - 技能数据对象
 */
const showEvidence = (skill) => {
  selectedSkill.value = skill;
  evidenceVisible.value = true;
};

const radarChart = ref();
const pieChart = ref();
const barChart = ref();
const trendChart = ref();
const graphChart = ref();
const charts = [];
let revealObserver;
const revealedElements = new WeakSet();

/**
 * 初始化所有 ECharts 图表
 * 包括：雷达图、环形图、柱状图、趋势折线图、关系图谱
 */
const radarLegendItems = computed(() => {
  const categoryCounts = skillRows.value.reduce((counts, skill) => {
    counts.set(skill.category, (counts.get(skill.category) || 0) + 1);
    return counts;
  }, new Map());
  return [...categoryCounts.entries()]
    .map(([name, value]) => ({ name, value, desc: categoryDescriptions[name] || '' }))
    .sort((a, b) => b.value - a.value)
    .slice(0, 6);
});

const initCharts = () => {
  charts.splice(0).forEach((chart) => chart.dispose());
  const palette = [
    '#0e8297',
    '#5e6bd7',
    '#22a778',
    '#eca33e',
    '#4ba3e3',
    '#a766cf',
  ];
  const categoryCounts = skillRows.value.reduce((counts, skill) => {
    counts.set(skill.category, (counts.get(skill.category) || 0) + 1);
    return counts;
  }, new Map());

  const categorySkillsMap = skillRows.value.reduce((map, skill) => {
    if (!map.has(skill.category)) map.set(skill.category, []);
    map.get(skill.category).push(skill.name);
    return map;
  }, new Map());

  const categoryData = [...categoryCounts.entries()]
    .map(([name, value]) => ({ name, value }))
    .sort((left, right) => right.value - left.value);
  const radarData = categoryData.slice(0, 6);
  const radarMax = Math.max(1, ...radarData.map((item) => item.value));

  const radar = echarts.init(radarChart.value);
  radar.setOption({
    tooltip: {
      formatter: (params) => {
        if (!params?.value) return '';
        const isAxisHover = typeof params.value === 'number';
        
        if (isAxisHover) {
          const indName = params.name;
          const skills = categorySkillsMap.get(indName) || [];
          const desc = categoryDescriptions[indName] || '';
          const skillList = skills.slice(0, 8).map((s) => 
            `<span style="display:inline-block;background:#e6f7fa;color:#0e8297;padding:1px 6px;margin:2px;font-size:11px;border-radius:3px;">${s}</span>`
          ).join('');
          const more = skills.length > 8 ? `<span style="color:#999;font-size:11px;">+${skills.length - 8} 更多...</span>` : '';
          return `<div style="font-weight:bold;margin-bottom:6px;">${indName}</div>
            <div style="color:#999;font-size:11px;margin-bottom:8px;">${desc}</div>
            <div style="margin-bottom:6px;"><b style="color:#0e8297;">${params.value} 项技能</b></div>
            <div>${skillList}${more}</div>`;
        }
        
        const items = radarData.map((item) => {
          const skills = categorySkillsMap.get(item.name) || [];
          const skillPreview = skills.slice(0, 3).join('、') + (skills.length > 3 ? ` 等${skills.length}项` : '');
          const desc = categoryDescriptions[item.name] ? `<br/><span style="color:#999;font-size:10px;">${categoryDescriptions[item.name]}</span>` : '';
          return `<div style="margin:3px 0;"><b>${item.name}</b>${desc}<br/>
            <span style="color:#0e8297;font-size:11px;">${item.value}项</span>
            <span style="color:#666;font-size:11px;margin-left:6px;">${skillPreview}</span></div>`;
        });
        return `<div style="font-weight:bold;margin-bottom:6px;">技能分类概览</div>${items.join('')}`;
      },
    },
    radar: {
      indicator: radarData.map((item) => ({ name: item.name, max: radarMax })),
      splitArea: {
        areaStyle: { color: ['#fff', '#f2fafb'] },
      },
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: radarData.map((item) => item.value),
            areaStyle: { color: 'rgba(14, 130, 151, 0.22)' },
            lineStyle: { color: '#0e8297' },
          },
        ],
      },
    ],
  });
  charts.push(radar);

  const pie = echarts.init(pieChart.value);
  pie.setOption({
    color: palette,
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['44%', '68%'],
        center: ['50%', '43%'],
        label: { show: false },
        data: categoryData,
      },
    ],
  });
  charts.push(pie);

  const demandedSkills = [...skillRows.value]
    .sort((left, right) => right.jobCount - left.jobCount)
    .slice(0, 8)
    .reverse();
  const bar = echarts.init(barChart.value);
  bar.setOption({
    grid: { left: 70, right: 30, top: 15, bottom: 25 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: demandedSkills.map((skill) => skill.name),
    },
    series: [
      {
        type: 'bar',
        data: demandedSkills.map((skill) => skill.jobCount),
        itemStyle: { color: '#1591a6', borderRadius: [0, 7, 7, 0] },
        label: { show: true, position: 'right', formatter: '{c} 次' },
      },
    ],
  });
  charts.push(bar);

  const topMatchedJobs = profileRecommendations.value
    .map(normalizeProfileJob)
    .slice(0, 6)
    .reverse();
  const trend = echarts.init(trendChart.value);
  trend.setOption({
    grid: { left: 135, right: 35, top: 18, bottom: 28 },
    xAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' } },
    yAxis: { type: 'category', data: topMatchedJobs.map((job) => job.name) },
    series: [
      {
        type: 'bar',
        data: topMatchedJobs.map((job) => job.match),
        itemStyle: { color: '#6c5dd3', borderRadius: [0, 7, 7, 0] },
        label: { show: true, position: 'right', formatter: '{c}%' },
      },
    ],
  });
  charts.push(trend);

  const graph = echarts.init(graphChart.value);
  const categoryNames = ['简历画像', ...categoryData.map((item) => item.name)];
  const categoryIndex = new Map(categoryNames.map((name, index) => [name, index]));
  const categoryNodes = categoryData.map((item) => ({
    name: item.name,
    symbolSize: 35 + item.value * 2,
    category: categoryIndex.get(item.name),
  }));
  const skillNodes = skillRows.value.map((skill) => ({
    name: skill.name,
    symbolSize: 24 + Math.min(16, skill.jobCount),
    category: categoryIndex.get(skill.category),
  }));
  const nodes = [
    { name: '个人技能', symbolSize: 58, category: 0 },
    ...categoryNodes,
    ...skillNodes,
  ];
  const links = [
    ...categoryNodes.map((node) => ({ source: '个人技能', target: node.name })),
    ...skillRows.value.map((skill) => ({ source: skill.category, target: skill.name })),
  ];

  graph.setOption({
    color: palette,
    legend: { data: categoryNames, bottom: 5 },
    series: [
      {
        type: 'graph',
        layout: 'force',
        roam: true,
        draggable: true,
        cursor: 'move',
        animationDurationUpdate: 450,
        emphasis: {
          focus: 'adjacency',
          lineStyle: { width: 3 },
        },
        categories: categoryNames.map((name) => ({ name })),
        data: nodes,
        links,
        force: {
          repulsion: 220,
          edgeLength: [70, 120],
          gravity: 0.08,
          friction: 0.6,
          layoutAnimation: true,
        },
        label: { show: true, color: '#284956' },
        lineStyle: { color: '#bfd5d9' },
        tooltip: {
          formatter: (params) => {
            if (params.dataType === 'edge') return `${params.data.source} → ${params.data.target}`;
            const skill = skillRows.value.find((item) => item.name === params.name);
            if (!skill) return params.name;
            return `${skill.name}<br/>分类：${skill.category}<br/>岗位引用：${skill.jobCount} 次`;
          },
        },
      },
    ],
  });
  charts.push(graph);
};

/**
 * 调整全部画像图表尺寸，使其在全屏和窗口缩放时保持居中。
 * @returns {void} 重新计算全部 ECharts 实例尺寸。
 */
function resizeCharts() {
  charts.forEach((chart) => chart.resize());
}

function setupScrollReveal() {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const elements = document.querySelectorAll(
    '.profile-page main > header, .profile-page main > section, .metrics article, .emerging-grid article, .visual-grid > article, .ability-gap-grid article, .table-row'
  );

  elements.forEach((element, index) => {
    if (revealedElements.has(element)) return;
    revealedElements.add(element);
    element.classList.add('profile-scroll-reveal');
    element.style.setProperty('--reveal-delay', `${Math.min(index % 5, 4) * 60}ms`);
  });

  if (reduceMotion || !('IntersectionObserver' in window)) {
    elements.forEach((element) => element.classList.add('is-visible'));
    return;
  }

  revealObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      entry.target.classList.add('is-visible');
      revealObserver.unobserve(entry.target);
    });
  }, { threshold: 0.12, rootMargin: '0px 0px -8% 0px' });

  elements.forEach((element) => {
    if (element.classList.contains('is-visible')) return;
    revealObserver.observe(element);
  });
}

onMounted(async () => {
  await loadProfileData();
  await nextTick();
  initCharts();
  resizeCharts();
  setupScrollReveal();
  window.addEventListener('resize', resizeCharts);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts);
  revealObserver?.disconnect();
  charts.forEach((chart) => chart.dispose());
});
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f3f7f9;
  color: #173443;
}

.profile-page main {
  max-width: 1280px;
  margin: auto;
  padding: 30px 24px 60px;
  display: flex;
  flex-direction: column;
}

.profile-page main > header { order: 1; }
.profile-page main > .profile-actions { order: 2; }
.profile-page main > .metrics { order: 3; }
.profile-page main > .emerging-recommendations { order: 5; }
.profile-page main > .visual-grid { order: 6; }
.profile-page main > .skill-section { order: 7; }
.profile-page main > .ability-gap-section { order: 8; }

.profile-scroll-reveal {
  opacity: 0;
  transform: translateY(28px);
  filter: blur(8px);
  transition:
    opacity 0.72s ease,
    transform 0.72s cubic-bezier(0.22, 1, 0.36, 1),
    filter 0.72s ease;
  transition-delay: var(--reveal-delay, 0ms);
  will-change: opacity, transform, filter;
}

.profile-scroll-reveal.is-visible {
  opacity: 1;
  transform: translateY(0);
  filter: blur(0);
}

@media (prefers-reduced-motion: reduce) {
  .profile-scroll-reveal {
    opacity: 1;
    transform: none;
    filter: none;
    transition: none;
  }
}

.profile-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25px 30px;
  background: linear-gradient(120deg, #e2f7f9, #fff);
  border: 1px solid #cee7ea;
  border-radius: 17px;
}

.hero-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.resume-switch {
  display: flex;
  align-items: center;
  gap: 10px;
}

.resume-switch small {
  color: #0e8297;
  font-weight: 700;
  font-size: 15px;
  white-space: nowrap;
}

.resume-switch :deep(.el-select) {
  width: 340px;
}

.user {
  display: flex;
  gap: 16px;
  align-items: center;
}

.avatar {
  width: 62px;
  height: 62px;
  border-radius: 18px;
  display: grid;
  place-items: center;
  background: #0e8297;
  color: #fff;
  font-size: 26px;
  font-weight: 800;
}

.user small,
.section-head > div > span {
  color: #0e8297;
  font-weight: 700;
}

.user h1 {
  margin: 5px 0;
}

.user p,
.updated {
  color: #6e838c;
}

.metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 18px 0;
}

.profile-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin: 16px 0;
  padding: 18px 22px;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 14px;
}

.profile-match-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  padding: 22px 26px;
  margin: 18px 0;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 14px;
}

.profile-match-card > div:first-child span {
  color: #a5f3fc;
  font-size: 11px;
  font-weight: 800;
}

.profile-match-card h2 {
  margin: 5px 0;
}

.profile-match-card p {
  margin: 0;
  color: #d4f0f3;
}

.match-score {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.match-score strong {
  font-size: 36px;
}

.match-score small {
  color: #c3edf1;
}

.profile-match-card > a {
  padding: 10px 14px;
  color: #0e7486;
  font-weight: 700;
  text-decoration: none;
  background: #fff;
  border-radius: 8px;
}

.match-detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.match-detail-grid article {
  padding: 20px;
  background: #fff;
  border: 1px solid #dcebed;
  border-radius: 12px;
}

.match-detail-grid header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.match-detail-grid h3 {
  margin: 0;
  color: #28515d;
}

.match-detail-grid header span {
  color: #849aa1;
  font-size: 12px;
}

.profile-actions p {
  margin: 5px 0 0;
  color: #d8f4f7;
}

.profile-actions button {
  padding: 11px 17px;
  color: #0e7183;
  font-weight: 700;
  cursor: pointer;
  background: #fff;
  border: 0;
  border-radius: 9px;
}

.metrics article {
  background: #fff;
  border: 1px solid #e0e9eb;
  border-radius: 14px;
  padding: 18px;
  display: flex;
  gap: 13px;
  align-items: center;
}

.metrics article > span {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  color: #fff;
  display: grid;
  place-items: center;
}

.metrics b {
  font-size: 24px;
}

.metrics p {
  margin: 4px 0 0;
  color: #7a8e97;
  font-size: 12px;
}

.emerging-recommendations {
  padding: 22px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid #d6e8eb;
  border-radius: 15px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.06);
}

.emerging-recommendations .section-head a {
  color: #0e8297;
  font-weight: 700;
  text-decoration: none;
}

.emerging-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-top: 20px;
}

.recommend-module-title {
  padding-left: 10px;
  margin: 30px 0 0;
  color: #28515d;
  font-size: 16px;
  border-left: 4px solid #0e8297;
}

.recommend-switch {
  display: flex;
  gap: 8px;
  margin-top: 20px;
  padding: 5px;
  width: fit-content;
  background: #e9f5f6;
  border-radius: 10px;
}

.recommend-switch button {
  padding: 9px 16px;
  color: #5c747d;
  font-weight: 700;
  cursor: pointer;
  background: transparent;
  border: 0;
  border-radius: 7px;
}

.recommend-switch button.active {
  color: #fff;
  background: #0e8297;
  box-shadow: 0 3px 8px rgba(14, 130, 151, 0.2);
}

.emerging-grid article {
    position: relative;
    display: flex;
    flex-direction: column;
    min-height: 276px;
    box-sizing: border-box;
    padding: 18px;
  background: linear-gradient(145deg, #f5fbfc, #eaf6f7);
  border: 1px solid #d5e9ec;
  border-radius: 12px;
}

.emerging-grid header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.emerging-grid header > span {
  padding: 5px 8px;
  color: #08798c;
  font-size: 11px;
  background: #dff5f7;
  border-radius: 6px;
}

.emerging-grid em {
  font-style: normal;
  font-weight: 800;
}

.emerging-grid .rise {
  color: #159463;
}

.emerging-grid .fall {
  color: #d05b55;
}

.emerging-grid h3 {
  margin: 16px 0 8px;
}

.emerging-grid h3 .trend-fire {
  display: inline-block;
  margin-left: 8px;
  color: #f59e0b;
  font-size: 20px;
  vertical-align: -1px;
}

.emerging-grid p {
  min-height: 48px;
  color: #657b85;
  line-height: 1.6;
}

.job-match-wrap {
  margin-top: auto;
}

.match-percent {
  position: absolute;
  right: 18px;
  bottom: 60px;
  color: #0e8297;
  font-size: 20px;
  font-weight: 700;
  white-space: nowrap;
}

.job-match-btn {
  display: block;
  padding: 10px;
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  text-align: center;
  text-decoration: none;
  background: rgba(14, 130, 151, 0.85);
  border-radius: 8px;
  box-shadow: 0 2px 6px rgba(14, 130, 151, 0.12);
  transition: background 0.3s ease, transform 0.3s ease, box-shadow 0.3s ease;
}

.job-match-btn:hover {
  background: #3db8ca;
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(14, 130, 151, 0.25);
}

.job-match-btn:active {
  transform: translateY(1px);
  box-shadow: none;
}

/* 两个页签共用两组网格，隐藏未激活的空网格，避免标题位置被空容器撑开。 */
.emerging-grid:empty {
  display: none;
}

.recommend-expand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 190px;
  padding: 10px 18px;
  margin: 18px auto 2px;
  color: #0e8297;
  font-weight: 700;
  cursor: pointer;
  background: #e9f5f6;
  border: 1px solid #cfe7ea;
  border-radius: 9px;
}

.recommend-expand:hover {
  color: #fff;
  background: #0e8297;
}

.visual-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.visual-grid article,
.skill-section {
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 15px;
  padding: 19px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.05);
}

.visual-grid header {
  display: flex;
  justify-content: space-between;
}

.visual-grid h2 {
  font-size: 17px;
  margin: 0;
}

.visual-grid header span {
  font-size: 12px;
  color: #82959d;
}

.radar-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 12px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #eef4f5;
}
.radar-legend__item {
  display: flex;
  align-items: baseline;
  gap: 3px;
  font-size: 12px;
  line-height: 1.4;
}
.radar-legend__item b {
  font-weight: 600;
  color: #17677d;
  font-size: 12px;
}
.radar-legend__item em {
  font-style: normal;
  color: #82959d;
  font-size: 11px;
}
.radar-legend__count {
  font-size: 11px;
  color: #0e8297;
  font-weight: 600;
}

.chart {
  width: 100%;
  max-width: 620px;
  height: 280px;
  margin: 0 auto;
}

.graph-panel {
  grid-column: 1 / -1;
}

.graph {
  width: 100%;
  max-width: 1050px;
  height: 400px;
  margin: 0 auto;
}

.skill-section {
  margin-top: 18px;
}

.ability-gap-section {
  padding: 22px;
  margin-top: 18px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 15px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.05);
}

.gap-improvement {
  padding: 8px 12px;
  color: #138b61;
  font-size: 13px;
  background: #e4f8ef;
  border-radius: 8px;
}

.ability-gap-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr;
  gap: 14px;
  margin-top: 18px;
}

.ability-gap-grid article {
  padding: 16px;
  background: #f5fafb;
  border-radius: 11px;
}

.ability-gap-grid h3 {
  margin: 0 0 14px;
  color: #28515d;
  font-size: 15px;
}

.ability-gap-grid h3 i { margin-right: 7px; color: #0e8297; }
.ability-gap-grid .gap-suggestion h3 i { color: #e59b38; }
.ability-tags { display: flex; flex-wrap: wrap; gap: 7px; }
.ability-tags span { padding: 7px 9px; font-size: 12px; border-radius: 6px; }
.gap-suggestion p { margin: 0 0 12px; color: #647d85; line-height: 1.65; }
.gap-suggestion a { color: #0e8297; font-size: 13px; font-weight: 700; text-decoration: none; }

@media (max-width: 900px) {
  .ability-gap-grid { grid-template-columns: 1fr; }
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: end;
}

.section-title-with-index {
  display: flex;
  align-items: center;
  gap: 14px;
}

.section-title-with-index .section-index {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex: 0 0 auto;
  color: #fff;
  font-weight: 800;
  background: #0e8297;
  border-radius: 11px;
}

.section-title-with-index > div > span {
  color: #0e8297;
  font-weight: 700;
}

.section-head h2 {
  margin: 5px 0;
}

.section-head p {
  color: #71858e;
  margin: 0;
}

.legend {
  color: #71858e;
  font-size: 12px;
}

.legend i {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #179a68;
  margin: 0 5px 0 12px;
}

.legend i:nth-child(2) {
  background: #a2b0b6;
}

.category-tabs {
  display: flex;
  gap: 7px;
  overflow: auto;
  margin: 20px 0;
}

.category-tabs button {
  border: 0;
  border-radius: 8px;
  background: #eef4f5;
  color: #526c77;
  padding: 9px 13px;
  white-space: nowrap;
  cursor: pointer;
}

.category-tabs button.active {
  background: #0e8297;
  color: #fff;
}

.table-head,
.table-row {
  display: grid;
  grid-template-columns: 1.1fr 1.5fr 0.7fr 1fr 0.8fr 0.6fr;
  gap: 12px;
  align-items: center;
  padding: 13px;
}

.table-head {
  background: #f3f8f9;
  color: #71858e;
  font-size: 12px;
  border-radius: 9px;
}

.table-row {
  border-bottom: 1px solid #edf2f3;
}

.level {
  display: flex;
  gap: 8px;
  align-items: center;
  height: 7px;
  background: #e8eff1;
  border-radius: 5px;
}

.level i {
  height: 100%;
  background: #13a0b6;
  border-radius: 5px;
}

.level em {
  font-style: normal;
  font-size: 11px;
  color: #536e78;
}

.source {
  color: #687e88;
}

.confirm {
  font-size: 12px;
}

.confirm.yes {
  color: #138b61;
}

.confirm.no {
  color: #a47b3c;
}

.table-row button {
  border: 1px solid #a4d4db;
  background: #fff;
  color: #087b8f;
  border-radius: 7px;
  padding: 7px;
  cursor: pointer;
}

.evidence > div {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 14px;
  background: #f4f9fa;
  margin-top: 10px;
  border-radius: 10px;
}

.evidence > div i {
  color: #0e8297;
  font-size: 20px;
}

.evidence small {
  display: block;
  color: #748892;
  margin-top: 5px;
}

@media (max-width: 800px) {
  .metrics,
  .visual-grid {
    grid-template-columns: 1fr;
  }

  .graph-panel {
    grid-column: auto;
  }

  .profile-hero {
    align-items: flex-start;
  }

  .emerging-grid {
    grid-template-columns: 1fr;
  }

  .updated {
    display: none;
  }

  .skill-table {
    overflow: auto;
  }

  .table-head,
  .table-row {
    min-width: 850px;
  }
}

@media (max-width: 900px) {
  .match-detail-grid {
    grid-template-columns: 1fr;
  }

  .emerging-grid article { min-height: 0; }
}
</style>
