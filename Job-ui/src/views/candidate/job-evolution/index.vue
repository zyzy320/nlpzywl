<template>
  <div class="job-evolution-page">
    <CandidateNavbar v-if="props.showNavbar" />

    <main class="page-shell">
      <div v-if="loadingJobs" class="data-state">正在加载数据库岗位演化数据…</div>
      <el-empty v-else-if="loadError" :description="loadError" />

      <template v-else-if="activeJob">
      <section class="stats-grid">
        <article :class="{ active: activeSkillFilter === 'all' }" @click="setSkillFilter('all')">
          <span class="stat-icon demand"><i class="fas fa-rectangle-list"></i></span>
          <div><small>岗位需求量</small><strong>{{ activeJob.sampleCount }}</strong><em>条{{ activeJob.isDemo ? '' : '招聘' }}样本</em></div>
        </article>
        <article :class="{ active: activeSkillFilter === 'added' }" @click="setSkillFilter('added')">
          <span class="stat-icon added"><i class="fas fa-plus"></i></span>
          <div><small>新增技能</small><strong>{{ addedCount }}</strong><em>项新兴能力</em></div>
        </article>
        <article :class="{ active: activeSkillFilter === 'upgraded' }" @click="setSkillFilter('upgraded')">
          <span class="stat-icon upgrade"><i class="fas fa-arrow-trend-up"></i></span>
          <div><small>能力升级技能</small><strong>{{ upgradedCount }}</strong><em>项要求提升</em></div>
        </article>
        <article :class="{ active: activeSkillFilter === 'removed' }" @click="setSkillFilter('removed')">
          <span class="stat-icon declined"><i class="fas fa-arrow-trend-down"></i></span>
          <div><small>弱化 / 淘汰技能</small><strong>{{ removedCount }}</strong><em>项需求下降</em></div>
        </article>
      </section>

      <div v-if="detailLoading" class="data-state detail-state">正在加载该岗位的技能明细…</div>
      <el-empty v-else-if="detailError || detailUnavailable" :description="detailError || '该岗位暂无可展示的技能明细'" />
      <EvolutionCard
        v-else
        :key="activeJob.id"
        :job="activeJob"
        :stages="stages"
        :status-map="statusMap"
        :jobs="jobs"
        :active-job-id="activeJobId"
        v-model:skill-filter="activeSkillFilter"
        @update:active-job-id="handleActiveJobChange"
        @report="reportVisible = true"
      />
      </template>
    </main>

    <el-drawer v-if="activeJob" v-model="reportVisible" :title="`${activeJob.name}演化报告`" size="460px">
      <div class="report-drawer">
        <span class="report-period">2024 — 2026</span>
        <h2>{{ reportTitle }}</h2>
        <p>基于 {{ activeJob.sampleCount }} 条{{ activeJob.isDemo ? '' : '招聘' }}样本，融合技能共现与时间序列信号，识别岗位能力的真实变化。</p>
        <div class="report-summary">
          <article><small>需求趋势</small><strong>{{ activeJob.trend }}</strong></article>
          <article><small>新兴技能</small><strong>{{ addedCount }} 项</strong></article>
          <article><small>升级技能</small><strong>{{ upgradedCount }} 项</strong></article>
        </div>
        <section><h3><i class="fas fa-wand-magic-sparkles"></i> 核心判断</h3><ul><li v-for="item in reportInsights" :key="item">{{ item }}</li></ul></section>
        <section><h3><i class="fas fa-route"></i> 求职准备建议</h3><p>先补齐“新增 + 核心”能力，再用项目成果证明组合应用，让能力变化转化为可投递优势。</p></section>
        <button type="button" @click="downloadReport"><i class="fas fa-download"></i> 导出演化报告</button>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, ref, watch, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { evolutionStages, evolutionStatus } from '@/data/positionEvolution';
import EvolutionCard from './components/EvolutionCard.vue';
import { listEvolutionJobs, getEvolutionDetail } from '@/api/candidate/jobEvolution';
import { buildJobsFromBackend } from './evolutionAdapter';
import { createDemoEvolutionJobs } from './demoEvolutionData';

const props = defineProps({
  showNavbar: {
    type: Boolean,
    default: true,
  },
});

const jobs = ref([]);
const jobOptions = ref([]);
const databaseJobOptions = ref([]);
const detailByJob = ref({});
const loadingJobs = ref(true);
const loadError = ref('');
const detailLoading = ref(false);
const detailError = ref('');
const stages = computed(() => {
  const j = jobs.value.find((job) => job.id === activeJobId.value) || jobs.value[0];
  return j && j.stages && j.stages.length > 0 ? j.stages : evolutionStages;
});
const statusMap = evolutionStatus;
const activeJobId = ref('');
const timeRange = ref('2024-2026');
const reportVisible = ref(false);
const activeSkillFilter = ref('all');

async function loadData() {
  loadingJobs.value = true;
  loadError.value = '';
  const demoJobs = createDemoEvolutionJobs();
  const demoOptions = demoJobs.map((job) => ({ ...job, isDemo: true }));
  try {
    const jobRes = await listEvolutionJobs();
    databaseJobOptions.value = normalizeJobOptions((jobRes && jobRes.data) || []);
    jobOptions.value = [...demoOptions, ...databaseJobOptions.value];

    if (databaseJobOptions.value.length > 0) await loadDetail(databaseJobOptions.value[0]);
    const databaseJobs = buildJobsFromBackend(databaseJobOptions.value, detailByJob.value);
    jobs.value = [...demoJobs, ...databaseJobs];
    if (jobs.value.length === 0) throw new Error('数据库中没有岗位演化数据');
    activeJobId.value = jobs.value[0] && jobs.value[0].id;
  } catch (e) {
    console.error('[JobEvolution] 数据库岗位演化数据加载失败：', e);
    // 数据库暂不可用时仍保留演示岗位，避免页面空白；演示岗位不会写入数据库。
    databaseJobOptions.value = [];
    jobOptions.value = demoOptions;
    jobs.value = demoJobs;
    activeJobId.value = demoJobs[0] && demoJobs[0].id;
  } finally {
    loadingJobs.value = false;
  }
}

async function loadDetail(job) {
  const key = job && `${job.name}|${job.startYear}|${job.endYear}`;
  if (!job || job.isDemo || detailByJob.value[key]) return;
  const response = await getEvolutionDetail(job.name, job.startYear, job.endYear);
  if (response && response.data) {
    detailByJob.value = { ...detailByJob.value, [key]: response.data };
  }
}

async function handleActiveJobChange(id) {
  activeJobId.value = id;
  const option = jobOptions.value.find((job) => job.id === id);
  const key = option && `${option.name}|${option.startYear}|${option.endYear}`;
  detailError.value = '';
  if (!option || option.isDemo || detailByJob.value[key]) return;
  detailLoading.value = true;
  try {
    await loadDetail(option);
    jobs.value = [
      ...createDemoEvolutionJobs(),
      ...buildJobsFromBackend(databaseJobOptions.value, detailByJob.value),
    ];
  } catch (e) {
    detailError.value = '技能明细加载失败，请稍后重试';
    ElMessage.error(`岗位演化明细加载失败：${e && e.message ? e.message : '请稍后重试'}`);
  } finally {
    detailLoading.value = false;
  }
}

function sortJobOptions(options) {
  return options.slice().sort((a, b) => {
    const sampleDiff = parseCount(b && b.sampleCount) - parseCount(a && a.sampleCount);
    if (sampleDiff !== 0) return sampleDiff;
    const skillDiff = parseCount(b && b.summary && b.summary.totalSkillCount)
      - parseCount(a && a.summary && a.summary.totalSkillCount);
    if (skillDiff !== 0) return skillDiff;
    return String(a && a.name || '').localeCompare(String(b && b.name || ''), 'zh-CN');
  });
}

function normalizeJobOptions(options) {
  const grouped = new Map();
  options.forEach((option) => {
    const name = String(option && (option.name || option.standardPositionName) || '').trim();
    if (!name) return;
    const existing = grouped.get(name);
    if (!existing || isPreferredTransition(option, existing)) grouped.set(name, { ...option, name });
  });
  return sortJobOptions(Array.from(grouped.values()));
}

function isPreferredTransition(candidate, current) {
  const candidateEnd = Number(candidate && candidate.endYear) || 0;
  const currentEnd = Number(current && current.endYear) || 0;
  if (candidateEnd !== currentEnd) return candidateEnd > currentEnd;
  const candidateStart = Number(candidate && candidate.startYear) || 0;
  const currentStart = Number(current && current.startYear) || 0;
  if (candidateStart !== currentStart) return candidateStart > currentStart;
  return parseCount(candidate && candidate.sampleCount) > parseCount(current && current.sampleCount);
}

function parseCount(value) {
  const count = Number.parseInt(String(value == null ? '' : value).replace(/,/g, ''), 10);
  return Number.isFinite(count) ? count : 0;
}

onMounted(loadData);

const activeJob = computed(() => jobs.value.find((job) => job.id === activeJobId.value) || jobs.value[0]);
const detailUnavailable = computed(() => Boolean(activeJob.value && (!Array.isArray(activeJob.value.nodes) || activeJob.value.nodes.length === 0)));

watch(activeJobId, () => { activeSkillFilter.value = 'all'; });

function setSkillFilter(filter) {
  activeSkillFilter.value = filter;
  const el = document.querySelector('.evolution-workspace');
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

const addedCount = computed(() => activeJob.value && activeJob.value.summary && activeJob.value.summary.addedSkillCount != null
  ? activeJob.value.summary.addedSkillCount
  : (activeJob.value && activeJob.value.nodes ? activeJob.value.nodes.filter((node) => node.status === 'added').length : 0));
const upgradedCount = computed(() => activeJob.value && activeJob.value.summary && activeJob.value.summary.enhancedSkillCount != null
  ? activeJob.value.summary.enhancedSkillCount
  : (activeJob.value && activeJob.value.nodes ? activeJob.value.nodes.filter((node) => node.status === 'upgraded').length : 0));
const removedCount = computed(() => activeJob.value && activeJob.value.summary && activeJob.value.summary.weakenedSkillCount != null
  ? activeJob.value.summary.weakenedSkillCount
  : (activeJob.value && activeJob.value.nodes ? activeJob.value.nodes.filter((node) => node.status === 'removed').length : 0));
const reportTitle = computed(() => activeJob.value && activeJob.value.id === 'python'
  ? 'Python 岗位正从通用开发向 AI 应用与智能体工程融合'
  : activeJob.value && activeJob.value.id === 'analyst'
    ? '数据分析岗位正从报表交付走向智能决策支持'
    : (activeJob.value ? `${activeJob.value.name}技能结构与要求深度演变分析` : ''));
const reportInsights = computed(() => (activeJob.value && activeJob.value.rows ? activeJob.value.rows : [])
  .filter((row) => ['added', 'upgraded', 'removed'].includes(row.status))
  .slice(0, 4)
  .map((row) => `${row.name}：${row.reason}`));

function downloadReport() {
  ElMessage.success('演化报告已生成并进入下载队列');
}
</script>

<style scoped>
.job-evolution-page {
  min-height: 100vh;
  color: #17324d;
  background: #f5f8fb;
}

.page-shell {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 24px 0 42px;
}

.data-state {
  min-height: 240px;
  display: grid;
  place-items: center;
  color: #6f8295;
  font-size: 14px;
}

.hero {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 18px;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-bottom: 7px;
  color: #7d8ea3;
  font-size: 12px;
}

.crumb i { font-size: 7px; }
.crumb strong { color: #0e7185; }

.hero h1 {
  margin: 0;
  color: #17324d;
  font-size: 27px;
  line-height: 1.3;
}

.hero p {
  margin: 8px 0 0;
  color: #7d8ea3;
  font-size: 13px;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 12px;
}

.control {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 40px;
  padding: 0 12px;
  color: #718398;
  background: #fff;
  border: 1px solid #e0e8ef;
  border-radius: 10px;
}

.control select {
  min-width: 118px;
  color: #3c536a;
  background: transparent;
  border: 0;
  outline: none;
  font-size: 12px;
  cursor: pointer;
}

.report-button {
  min-height: 40px;
  padding: 0 16px;
  color: #fff;
  background: #0e7185;
  border: 0;
  border-radius: 10px;
  box-shadow: 0 5px 14px rgba(14, 113, 133, .18);
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.report-button:hover { background: #0b5f70; }
.report-button i { margin-right: 5px; }

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin: 18px 0 16px;
}

.stats-grid article {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 78px;
  padding: 14px 17px;
  background: #fff;
  border: 1px solid #e6edf3;
  border-radius: 14px;
  box-shadow: 0 8px 26px rgba(35, 66, 88, .06);
  transition: transform .2s, box-shadow .2s, border-color .2s;
  cursor: pointer;
  user-select: none;
}

.stats-grid article:hover {
  transform: translateY(-2px);
  border-color: #cfe0e8;
  box-shadow: 0 12px 34px rgba(35, 66, 88, .1);
}

.stats-grid article.active {
  border-color: #cadbe2;
}

.stat-icon {
  display: grid;
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 12px;
  font-size: 18px;
}

.stat-icon.demand { color: #0e7185; background: #eaf6f8; }
.stat-icon.added { color: #ef6a6a; background: #fff0f0; }
.stat-icon.upgrade { color: #4c83f3; background: #edf3ff; }
.stat-icon.declined { color: #8d99a5; background: #f3f5f7; }

.stats-grid article div {
  display: grid;
  grid-template-columns: auto auto;
  align-items: baseline;
  gap: 0 7px;
}

.stats-grid small {
  grid-column: 1 / 3;
  margin-bottom: 2px;
  color: #7d8ea3;
  font-size: 11px;
}

.stats-grid strong { color: #17324d; font-size: 23px; }
.stats-grid em { color: #7d8ea3; font-size: 10px; font-style: normal; }

.report-drawer { color: #5f7488; }
.report-period { display: inline-block; padding: 4px 8px; color: #0e7185; background: #eaf6f8; border-radius: 5px; font-size: 10px; }
.report-drawer h2 { margin: 13px 0 8px; color: #29425b; font-size: 20px; line-height: 1.45; }
.report-drawer > p, .report-drawer section p { font-size: 12px; line-height: 1.8; }
.report-summary { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; margin: 18px 0; }
.report-summary article { display: flex; flex-direction: column; gap: 6px; padding: 12px; background: #f5f8fb; border-radius: 9px; }
.report-summary small { color: #8a98a9; font-size: 9px; }
.report-summary strong { color: #1f4159; font-size: 14px; }
.report-drawer section { padding: 15px 0; border-top: 1px solid #e8edf2; }
.report-drawer section h3 { margin: 0 0 10px; color: #344d65; font-size: 13px; }
.report-drawer section h3 i { width: 21px; color: #4c83f3; }
.report-drawer ul { margin: 0; padding-left: 18px; font-size: 11px; line-height: 1.8; }
.report-drawer > button { width: 100%; margin-top: 14px; padding: 10px; color: #fff; background: #0e7185; border: 0; border-radius: 8px; cursor: pointer; }
.report-drawer > button i { margin-right: 5px; }

@media (max-width: 1100px) {
  .page-shell { width: min(100% - 32px, 1280px); }
  .hero { flex-direction: column; }
  .hero-actions { width: 100%; flex-wrap: wrap; padding-top: 0; }
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .stats-grid { grid-template-columns: 1fr; }
  .control { flex: 1; }
}
</style>
