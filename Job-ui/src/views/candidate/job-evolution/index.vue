<template>
  <div class="evolution-page">
    <CandidateNavbar />

    <main class="page-shell">
      <header class="page-header">
        <div>
          <span class="eyebrow">岗位能力动态演化引擎</span>
          <h1>岗位能力时光机</h1>
          <p>搜索一个岗位，查看能力版本、变化证据与未来岗位方向。</p>
        </div>
        <div class="data-status">
          <span><i class="fas fa-database"></i> {{ activeJob.sampleCount }} 条样本</span>
          <span><i class="fas fa-shield-halved"></i> {{ activeJob.confidence }}% 可信度</span>
          <small>更新于 {{ activeJob.updatedAt }}</small>
        </div>
      </header>

      <section class="search-panel">
        <div class="search-control">
          <i class="fas fa-magnifying-glass"></i>
          <input
            v-model="searchText"
            list="job-evolution-options"
            placeholder="搜索 Java、数据分析师等岗位"
            @keyup.enter="runSearch"
          >
          <datalist id="job-evolution-options">
            <option v-for="job in catalog" :key="job.id" :value="job.name" />
          </datalist>
          <button type="button" @click="runSearch">分析趋势</button>
        </div>
        <div class="quick-jobs">
          <span>热门岗位</span>
          <button v-for="job in catalog" :key="job.id" type="button" @click="selectJob(job)">
            {{ job.name }}
          </button>
        </div>
      </section>

      <section class="job-summary">
        <div>
          <span class="live-dot"></span>
          <strong>{{ activeJob.name }}</strong>
          <p>{{ activeJob.summary }}</p>
        </div>
        <div class="summary-metric">
          <small>当前需求指数</small>
          <b>{{ activeVersion.demandIndex }}</b>
          <span>较初始版本 +{{ activeVersion.demandIndex - activeJob.versions[0].demandIndex }}</span>
        </div>
      </section>

      <section class="timeline-section">
        <div class="section-heading">
          <div>
            <span>能力版本</span>
            <h2>{{ activeVersion.title }}</h2>
          </div>
          <div class="legend">
            <span><i class="dot added"></i>新增</span>
            <span><i class="dot removed"></i>删除</span>
            <span><i class="line stronger"></i>权重上升</span>
          </div>
        </div>

        <div
          class="version-track"
          :style="{ gridTemplateColumns: `repeat(${activeJob.versions.length}, minmax(0, 1fr))` }"
        >
          <div class="track-line"></div>
          <button
            v-for="(version, index) in activeJob.versions"
            :key="version.id"
            type="button"
            :class="{ active: index === versionIndex, predicted: version.predicted }"
            @click="versionIndex = index"
          >
            <i></i>
            <b>{{ version.label }}</b>
            <span>{{ version.date }}</span>
            <em :class="version.governance?.status">
              {{ version.governance?.statusLabel || '未审核' }}
            </em>
          </button>
        </div>

        <input
          v-model.number="versionIndex"
          class="timeline-range"
          type="range"
          min="0"
          :max="activeJob.versions.length - 1"
          step="1"
        >

        <div class="version-note">
          <span :class="{ forecast: activeVersion.predicted }">
            {{ activeVersion.predicted ? '预测版本' : '已观测版本' }}
          </span>
          <p>{{ activeVersion.description }}</p>
          <button type="button" :title="playing ? '暂停播放' : '播放演化'" @click="togglePlay">
            <i :class="playing ? 'fas fa-pause' : 'fas fa-play'"></i>
            {{ playing ? '暂停' : '播放演化' }}
          </button>
        </div>

        <div class="governance-card">
          <div class="governance-status" :class="activeGovernance.status">
            <i :class="governanceIcon"></i>
            <div>
              <small>版本治理状态</small>
              <strong>{{ activeGovernance.statusLabel }}</strong>
            </div>
          </div>
          <dl>
            <div>
              <dt>人工审核</dt>
              <dd>{{ activeGovernance.reviewer }}</dd>
            </div>
            <div>
              <dt>{{ activeGovernance.status === 'pending' ? '预计审核' : '审核时间' }}</dt>
              <dd>{{ activeGovernance.reviewedAt }}</dd>
            </div>
            <div class="governance-note">
              <dt>版本备注</dt>
              <dd>{{ activeGovernance.note }}</dd>
            </div>
          </dl>
          <div v-if="activeGovernance.rollback" class="rollback-summary">
            <i class="fas fa-rotate-left"></i>
            <div>
              <strong>该版本包含回滚记录</strong>
              <span>{{ activeGovernance.rollback.from }} → {{ activeGovernance.rollback.to }}</span>
            </div>
          </div>
          <button type="button" class="governance-detail-btn" @click="governanceVisible = true">
            <i class="fas fa-clock-rotate-left"></i>
            查看完整档案
          </button>
        </div>
      </section>

      <section class="content-grid">
        <article class="skills-panel">
          <div class="panel-title">
            <div>
              <span>版本 {{ activeVersion.label }}</span>
              <h2>技能权重与变化</h2>
            </div>
            <div class="view-toggle">
              <button :class="{ active: skillFilter === 'all' }" @click="skillFilter = 'all'">全部</button>
              <button :class="{ active: skillFilter === 'required' }" @click="skillFilter = 'required'">必备</button>
              <button :class="{ active: skillFilter === 'bonus' }" @click="skillFilter = 'bonus'">加分</button>
            </div>
          </div>

          <div class="skill-list">
            <button
              v-for="skill in visibleSkills"
              :key="skill.name"
              type="button"
              class="skill-row"
              :class="skill.change"
              @click="selectedSkill = skill"
            >
              <div class="skill-name">
                <strong>{{ skill.name }}</strong>
                <span :class="skill.type">{{ skill.type === 'required' ? '必备技能' : '加分技能' }}</span>
                <em v-if="skill.changeLabel">{{ skill.changeLabel }}</em>
              </div>
              <div class="weight-track">
                <i :style="{ width: `${skill.weight}%` }"></i>
              </div>
              <b>{{ skill.weight }}</b>
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </article>

        <aside class="change-panel">
          <div class="panel-title">
            <div>
              <span>版本差异</span>
              <h2>{{ comparisonLabel }}</h2>
            </div>
            <select
              v-model.number="compareVersionIndex"
              :disabled="versionIndex === 0"
              aria-label="选择对比基准版本"
            >
              <option
                v-for="(version, index) in comparableVersions"
                :key="version.id"
                :value="index"
              >
                对比 {{ version.label }}
              </option>
            </select>
          </div>
          <div class="change-stats">
            <div><b>{{ changeSummary.added.length }}</b><span>新增技能</span></div>
            <div><b>{{ changeSummary.removed.length }}</b><span>删除技能</span></div>
            <div><b>{{ changeSummary.increased.length }}</b><span>权重上升</span></div>
            <div><b>{{ changeSummary.decreased.length }}</b><span>权重下降</span></div>
            <div><b>{{ changeSummary.modified.length }}</b><span>技能修改</span></div>
            <div><b>{{ changeSummary.migrated.length }}</b><span>类型迁移</span></div>
          </div>
          <div class="change-groups">
            <div v-if="changeSummary.added.length">
              <span>新增</span>
              <button v-for="item in changeSummary.added" :key="item.name" @click="selectedSkill = item">
                + {{ item.name }}
              </button>
            </div>
            <div v-if="changeSummary.increased.length">
              <span>权重上升</span>
              <button v-for="item in changeSummary.increased" :key="item.name" @click="selectedSkill = item">
                {{ item.name }} +{{ item.delta }}
              </button>
            </div>
            <div v-if="changeSummary.decreased.length">
              <span>权重下降</span>
              <button v-for="item in changeSummary.decreased" :key="item.name" @click="selectedSkill = item">
                {{ item.name }} {{ item.delta }}
              </button>
            </div>
            <div v-if="changeSummary.modified.length">
              <span>技能修改</span>
              <button v-for="item in changeSummary.modified" :key="item.name" @click="selectedSkill = item">
                {{ item.name }}：{{ item.modifiedFields.join('、') }}
              </button>
            </div>
            <div v-if="changeSummary.migrated.length">
              <span>能力迁移</span>
              <button v-for="item in changeSummary.migrated" :key="item.name" @click="selectedSkill = item">
                {{ item.name }}：加分 → 必备
              </button>
            </div>
            <p v-if="!hasChanges">首个能力基线版本，选择后续版本查看变化。</p>
          </div>
        </aside>
      </section>

      <section class="trend-section">
        <div class="section-heading">
          <div>
            <span>周期趋势对比</span>
            <h2>岗位需求、热度与增速</h2>
          </div>
          <div class="period-toggle">
            <button
              v-for="(trend, key) in activeJob.trendComparisons"
              :key="key"
              type="button"
              :class="{ active: trendPeriod === key }"
              @click="trendPeriod = key"
            >
              {{ trend.label }}
            </button>
          </div>
        </div>
        <div class="trend-content">
          <div class="trend-metrics">
            <article>
              <span>需求量 · {{ activeTrend.range }}</span>
              <b>{{ activeTrend.demand }}</b>
              <em>+{{ activeTrend.demandDelta }}%</em>
            </article>
            <article>
              <span>技能热度</span>
              <b>{{ activeTrend.heat }}</b>
              <em>+{{ activeTrend.heatDelta }}%</em>
            </article>
            <article>
              <span>岗位增速</span>
              <b>{{ activeTrend.growth }}%</b>
              <em>持续上升</em>
            </article>
          </div>
          <div class="trend-chart" aria-label="岗位趋势折线图">
            <div class="chart-grid"></div>
            <svg viewBox="0 0 700 160" role="img">
              <polyline :points="trendPolyline" fill="none" stroke="#168e9c" stroke-width="5" />
              <circle
                v-for="point in trendChartPoints"
                :key="`${point.x}-${point.y}`"
                :cx="point.x"
                :cy="point.y"
                r="5"
                fill="#fff"
                stroke="#168e9c"
                stroke-width="3"
              />
            </svg>
            <div class="trend-axis">
              <span>周期起点</span>
              <strong>{{ activeTrend.insight }}</strong>
              <span>当前</span>
            </div>
          </div>
        </div>
      </section>

      <section class="forecast-section">
        <div class="section-heading">
          <div>
            <span>未来岗位雷达</span>
            <h2>从“{{ activeJob.name }}”衍生出的岗位</h2>
          </div>
          <small>预测结果仅用于职业规划参考</small>
        </div>
        <div class="forecast-grid">
          <article v-for="forecast in activeJob.forecasts" :key="forecast.horizon">
            <header>
              <span>{{ forecast.label }}</span>
              <b>{{ forecast.probability }}%</b>
            </header>
            <h3>{{ forecast.title }}</h3>
            <p>{{ forecast.reason }}</p>
            <div class="forecast-skills">
              <span v-for="skill in forecast.skills" :key="skill">{{ skill }}</span>
            </div>
            <footer>
              <strong>{{ forecast.growth }}</strong>
              <span>预计需求增幅</span>
              <button type="button" @click="prepareFor(forecast)">制定准备计划</button>
            </footer>
          </article>
        </div>
      </section>
    </main>

    <el-drawer v-model="evidenceVisible" title="变化证据" size="420px">
      <div v-if="selectedSkill" class="evidence-drawer">
        <span class="evidence-skill">{{ selectedSkill.name }}</span>
        <h2>{{ activeEvidence.title }}</h2>
        <p>{{ activeEvidence.detail }}</p>
        <dl>
          <div><dt>当前权重</dt><dd>{{ selectedSkill.weight }}</dd></div>
          <div><dt>技能等级</dt><dd>{{ selectedSkill.level || skillLevel(selectedSkill.weight) }}</dd></div>
          <div><dt>首次出现</dt><dd>{{ selectedSkill.firstSeen }}</dd></div>
          <div><dt>最后出现</dt><dd>{{ selectedSkill.lastSeen || '当前版本' }}</dd></div>
          <div><dt>持续周期</dt><dd>{{ selectedSkill.duration }}</dd></div>
          <div><dt>能力类型</dt><dd>{{ selectedSkill.type === 'required' ? '必备技能' : '加分技能' }}</dd></div>
          <div><dt>关系版本</dt><dd>{{ activeVersion.label }}</dd></div>
          <div><dt>有效期</dt><dd>{{ activeVersion.date }} 至 {{ activeVersion.predicted ? '预测期' : '当前' }}</dd></div>
          <div><dt>关系置信度</dt><dd>{{ skillConfidence(selectedSkill) }}%</dd></div>
        </dl>
        <h3>来源证据</h3>
        <ul>
          <li v-for="source in activeEvidence.sources" :key="source">
            <i class="fas fa-link"></i>{{ source }}
          </li>
        </ul>
        <template v-if="activeEvidence.records?.length">
          <h3>原始证据片段</h3>
          <article
            v-for="record in activeEvidence.records"
            :key="`${record.source}-${record.capturedAt}`"
            class="evidence-record"
          >
            <header>
              <strong>{{ record.source }}</strong>
              <time>采集于 {{ record.capturedAt }}</time>
            </header>
            <p>“{{ record.excerpt }}”</p>
          </article>
        </template>
      </div>
    </el-drawer>

    <el-drawer v-model="governanceVisible" title="版本可信档案" size="460px">
      <div class="governance-drawer">
        <div class="drawer-version-head">
          <div>
            <span>{{ activeVersion.label }} · {{ activeVersion.date }}</span>
            <h2>{{ activeVersion.title }}</h2>
          </div>
          <em :class="activeGovernance.status">{{ activeGovernance.statusLabel }}</em>
        </div>

        <section>
          <h3><i class="fas fa-user-check"></i> 人工审核记录</h3>
          <dl>
            <div><dt>审核状态</dt><dd>{{ activeGovernance.statusLabel }}</dd></div>
            <div><dt>审核人员</dt><dd>{{ activeGovernance.reviewer }}</dd></div>
            <div><dt>审核时间</dt><dd>{{ activeGovernance.reviewedAt }}</dd></div>
          </dl>
        </section>

        <section>
          <h3><i class="fas fa-note-sticky"></i> 版本备注</h3>
          <p>{{ activeGovernance.note }}</p>
        </section>

        <section v-if="activeGovernance.rollback" class="rollback-record">
          <h3><i class="fas fa-rotate-left"></i> 回滚记录</h3>
          <div class="rollback-path">
            <span>{{ activeGovernance.rollback.from }}</span>
            <i class="fas fa-arrow-right"></i>
            <strong>{{ activeGovernance.rollback.to }}</strong>
          </div>
          <dl>
            <div><dt>操作人员</dt><dd>{{ activeGovernance.rollback.operatedBy }}</dd></div>
            <div><dt>操作时间</dt><dd>{{ activeGovernance.rollback.operatedAt }}</dd></div>
          </dl>
          <div class="rollback-reason">
            <span>回滚原因</span>
            <p>{{ activeGovernance.rollback.reason }}</p>
          </div>
        </section>

        <section v-else class="empty-rollback">
          <h3><i class="fas fa-rotate-left"></i> 回滚记录</h3>
          <p>该版本没有发生回滚。</p>
        </section>

        <div class="readonly-tip">
          <i class="fas fa-eye"></i>
          求职者端仅展示审核结果；审核、备注编辑与回滚操作由管理端完成。
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { findEvolutionJob, jobEvolutionCatalog } from '@/data/jobEvolution';

const route = useRoute();
const router = useRouter();
const catalog = jobEvolutionCatalog;
const searchText = ref(String(route.query.q || 'Java'));
const activeJob = ref(findEvolutionJob(searchText.value));
const latestObservedIndex = (job) => {
  const predictedIndex = job.versions.findIndex((version) => version.predicted);
  return predictedIndex > 0 ? predictedIndex - 1 : job.versions.length - 1;
};
const versionIndex = ref(latestObservedIndex(activeJob.value));
const skillFilter = ref('all');
const selectedSkill = ref(null);
const governanceVisible = ref(false);
const compareVersionIndex = ref(Math.max(0, versionIndex.value - 1));
const trendPeriod = ref('month');
const playing = ref(false);
let playTimer = null;

const activeVersion = computed(() => activeJob.value.versions[versionIndex.value]);
const activeGovernance = computed(() => activeVersion.value.governance || {
  status: 'unreviewed',
  statusLabel: '未审核',
  reviewer: '尚未分配',
  reviewedAt: '尚未安排',
  note: '暂无版本备注。',
  rollback: null,
});
const governanceIcon = computed(() => ({
  approved: 'fas fa-circle-check',
  'rolled-back': 'fas fa-rotate-left',
  pending: 'fas fa-clock',
}[activeGovernance.value.status] || 'fas fa-circle-question'));
const comparableVersions = computed(() =>
  activeJob.value.versions.slice(0, Math.max(1, versionIndex.value)),
);
const previousVersion = computed(() => {
  if (versionIndex.value === 0) return null;
  return activeJob.value.versions[compareVersionIndex.value]
    || activeJob.value.versions[versionIndex.value - 1];
});
const activeTrend = computed(() => activeJob.value.trendComparisons[trendPeriod.value]);
const trendChartPoints = computed(() => {
  const values = activeTrend.value.points;
  const min = Math.min(...values);
  const max = Math.max(...values);
  const spread = Math.max(1, max - min);
  return values.map((value, index) => ({
    x: 20 + (index * 660) / Math.max(1, values.length - 1),
    y: 140 - ((value - min) / spread) * 115,
  }));
});
const trendPolyline = computed(() =>
  trendChartPoints.value.map((point) => `${point.x},${point.y}`).join(' '),
);

const decoratedSkills = computed(() => {
  const previous = new Map((previousVersion.value?.skills || []).map((skill) => [skill.name, skill]));
  const current = activeVersion.value.skills.map((skill) => {
    const old = previous.get(skill.name);
    let change = '';
    let changeLabel = '';
    if (!old && previousVersion.value) {
      change = 'added';
      changeLabel = '新增';
    } else if (old && skill.type !== old.type) {
      change = 'migrated';
      changeLabel = '转为必备';
    } else if (old && skill.weight - old.weight >= 5) {
      change = 'increased';
      changeLabel = `+${skill.weight - old.weight}`;
    } else if (old && old.weight - skill.weight >= 5) {
      change = 'decreased';
      changeLabel = `${skill.weight - old.weight}`;
    }
    return { ...skill, lastSeen: '当前版本', change, changeLabel };
  });
  if (!previousVersion.value) return current;
  const currentNames = new Set(current.map((skill) => skill.name));
  const removed = previousVersion.value.skills
    .filter((skill) => !currentNames.has(skill.name))
    .map((skill) => ({
      ...skill,
      weight: 0,
      lastSeen: previousVersion.value.date,
      change: 'removed',
      changeLabel: '已删除',
    }));
  return [...current, ...removed];
});

const visibleSkills = computed(() =>
  skillFilter.value === 'all'
    ? decoratedSkills.value
    : decoratedSkills.value.filter((skill) => skill.type === skillFilter.value),
);

const changeSummary = computed(() => {
  const current = new Map(activeVersion.value.skills.map((skill) => [skill.name, skill]));
  const previous = new Map((previousVersion.value?.skills || []).map((skill) => [skill.name, skill]));
  const added = [];
  const removed = [];
  const increased = [];
  const decreased = [];
  const modified = [];
  const migrated = [];
  if (!previousVersion.value) {
    return { added, removed, increased, decreased, modified, migrated };
  }
  current.forEach((skill, name) => {
    const old = previous.get(name);
    if (!old) added.push(skill);
    else {
      const delta = skill.weight - old.weight;
      const modifiedFields = [];
      if (delta >= 5) increased.push({ ...skill, delta });
      if (delta <= -5) decreased.push({ ...skill, delta });
      if (skill.type !== old.type) {
        migrated.push(skill);
        modifiedFields.push('能力类型');
      }
      if (Math.abs(delta) >= 5) modifiedFields.push('技能权重');
      if (skill.level && old.level && skill.level !== old.level) modifiedFields.push('技能等级');
      if (modifiedFields.length) modified.push({ ...skill, modifiedFields });
    }
  });
  previous.forEach((skill, name) => {
    if (!current.has(name)) removed.push(skill);
  });
  return { added, removed, increased, decreased, modified, migrated };
});

const hasChanges = computed(() => Object.values(changeSummary.value).some((items) => items.length));
const comparisonLabel = computed(() =>
  previousVersion.value ? `${previousVersion.value.label} → ${activeVersion.value.label}` : '能力基线',
);
const evidenceVisible = computed({
  get: () => Boolean(selectedSkill.value),
  set: (value) => {
    if (!value) selectedSkill.value = null;
  },
});
const activeEvidence = computed(() => activeJob.value.evidence[selectedSkill.value?.name] || {
  title: '能力变化来自岗位样本聚合',
  detail: '系统综合岗位描述中的出现频率、必备程度和技能共现关系计算该能力的当前权重。',
  sources: ['多源公开招聘岗位样本', '岗位技能标准化结果'],
  records: [
    {
      source: '多源岗位样本',
      capturedAt: activeJob.value.updatedAt,
      excerpt: `${selectedSkill.value?.name || '该技能'}在当前岗位版本中保持稳定出现。`,
    },
  ],
});

function selectJob(job) {
  activeJob.value = job;
  searchText.value = job.name;
  versionIndex.value = latestObservedIndex(job);
  compareVersionIndex.value = Math.max(0, versionIndex.value - 1);
  trendPeriod.value = 'month';
  router.replace({ query: { q: job.name } });
}

function runSearch() {
  const matched = findEvolutionJob(searchText.value);
  selectJob(matched);
  if (![matched.name, ...matched.aliases].some((name) => searchText.value.includes(name))) {
    ElMessage.info(`暂未找到完全匹配的岗位，已展示 ${matched.name} 演化案例`);
  }
}

function togglePlay() {
  playing.value = !playing.value;
  if (!playing.value) {
    clearInterval(playTimer);
    return;
  }
  playTimer = setInterval(() => {
    if (versionIndex.value >= activeJob.value.versions.length - 1) {
      playing.value = false;
      clearInterval(playTimer);
      return;
    }
    versionIndex.value += 1;
  }, 1300);
}

function prepareFor(forecast) {
  router.push({
    path: '/candidate/jobParse',
    query: { job: forecast.title, skills: forecast.skills.join('|'), from: 'evolution' },
  });
}

function skillLevel(weight) {
  if (weight >= 85) return '高级';
  if (weight >= 65) return '中级';
  if (weight >= 40) return '基础';
  return '了解';
}

function skillConfidence(skill) {
  const base = activeVersion.value.predicted
    ? activeJob.value.confidence - 12
    : activeJob.value.confidence;
  return Math.max(60, Math.min(99, Math.round(base - Math.max(0, 55 - skill.weight) * 0.18)));
}

watch(activeJob, () => {
  selectedSkill.value = null;
  skillFilter.value = 'all';
});

watch(versionIndex, (index) => {
  if (index === 0) {
    compareVersionIndex.value = 0;
    return;
  }
  if (compareVersionIndex.value >= index) compareVersionIndex.value = index - 1;
});

onBeforeUnmount(() => clearInterval(playTimer));
</script>

<style scoped>
.change-panel .panel-title select {
  max-width: 118px;
  height: 32px;
  padding: 0 8px;
  color: #315965;
  background: #f5f8f9;
  border: 1px solid #d7e4e7;
  border-radius: 5px;
  outline: none;
}

.change-panel .panel-title select:disabled {
  color: #9aabb0;
  cursor: not-allowed;
}

.skill-row.increased .skill-name strong,
.skill-row.increased > b {
  color: #0f7180;
  font-weight: 900;
}

.skill-row.decreased {
  border-left: 4px solid #d46b5f;
  background: #fff9f8;
}

.skill-row.decreased .weight-track i {
  background: #d46b5f;
}

.skill-row.decreased .skill-name em {
  color: #a44940;
  background: #fde9e6;
}

.trend-section {
  padding: 22px;
  margin-top: 16px;
  background: #fff;
  border: 1px solid #dfe8ea;
  border-radius: 8px;
}

.period-toggle {
  display: flex;
  padding: 3px;
  background: #edf3f4;
  border-radius: 6px;
}

.period-toggle button {
  padding: 7px 12px;
  color: #687e86;
  background: transparent;
  border: 0;
  border-radius: 4px;
  cursor: pointer;
}

.period-toggle button.active {
  color: #126d7a;
  background: #fff;
  box-shadow: 0 1px 4px #20394318;
  font-weight: 800;
}

.trend-content {
  display: grid;
  grid-template-columns: 270px minmax(0, 1fr);
  gap: 24px;
  margin-top: 18px;
}

.trend-metrics {
  display: grid;
  gap: 8px;
}

.trend-metrics article {
  display: grid;
  grid-template-columns: 1fr auto;
  align-items: end;
  padding: 12px 14px;
  background: #f4f8f8;
  border-radius: 6px;
}

.trend-metrics span {
  grid-column: 1 / -1;
  margin-bottom: 5px;
  color: #809299;
  font-size: 10px;
}

.trend-metrics b {
  color: #244c57;
  font-size: 24px;
}

.trend-metrics em {
  color: #14845e;
  font-size: 11px;
  font-style: normal;
  font-weight: 800;
}

.trend-chart {
  position: relative;
  min-width: 0;
  height: 205px;
  padding: 8px 10px 30px;
  overflow: hidden;
  background: #f9fbfb;
  border: 1px solid #e3eaec;
  border-radius: 7px;
}

.chart-grid {
  position: absolute;
  inset: 10px 10px 37px;
  background-image: linear-gradient(#dfe8ea 1px, transparent 1px);
  background-size: 100% 38px;
}

.trend-chart svg {
  position: relative;
  z-index: 1;
  display: block;
  width: 100%;
  height: 155px;
}

.trend-axis {
  position: absolute;
  right: 12px;
  bottom: 9px;
  left: 12px;
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 12px;
  align-items: center;
  color: #87999f;
  font-size: 9px;
}

.trend-axis strong {
  overflow: hidden;
  color: #53717a;
  font-size: 10px;
  font-weight: 600;
  text-align: center;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.version-track button em {
  margin-top: 2px;
  padding: 2px 5px;
  color: #61777f;
  background: #eef3f4;
  border-radius: 4px;
  font-size: 9px;
  font-style: normal;
  white-space: nowrap;
}

.version-track button em.approved {
  color: #17714f;
  background: #e2f7eb;
}

.version-track button em.rolled-back {
  color: #8a5d12;
  background: #fff1cf;
}

.version-track button em.pending {
  color: #7652a5;
  background: #f1ebfa;
}

.governance-card {
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr) auto auto;
  gap: 16px;
  align-items: center;
  margin-top: 12px;
  padding: 14px;
  border: 1px solid #dbe7e9;
  border-radius: 7px;
  background: #fff;
}

.governance-status {
  display: flex;
  align-items: center;
  gap: 11px;
}

.governance-status > i {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  color: #17714f;
  background: #e2f7eb;
  border-radius: 50%;
}

.governance-status.rolled-back > i {
  color: #8a5d12;
  background: #fff1cf;
}

.governance-status.pending > i {
  color: #7652a5;
  background: #f1ebfa;
}

.governance-status small,
.governance-status strong {
  display: block;
}

.governance-status small {
  margin-bottom: 3px;
  color: #82939a;
  font-size: 10px;
}

.governance-status strong {
  color: #294a54;
  font-size: 14px;
}

.governance-card > dl {
  display: grid;
  grid-template-columns: minmax(130px, .65fr) minmax(140px, .75fr) minmax(210px, 1.6fr);
  gap: 12px;
  margin: 0;
}

.governance-card dt,
.governance-card dd {
  margin: 0;
}

.governance-card dt {
  margin-bottom: 4px;
  color: #89999f;
  font-size: 10px;
}

.governance-card dd {
  overflow: hidden;
  color: #405f68;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.rollback-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 170px;
  padding: 8px 10px;
  color: #825b18;
  background: #fff8e7;
  border-radius: 5px;
}

.rollback-summary > i {
  color: #b77b17;
}

.rollback-summary strong,
.rollback-summary span {
  display: block;
  font-size: 10px;
}

.rollback-summary span {
  margin-top: 2px;
  color: #9a7b44;
}

.governance-detail-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  color: #126f7c;
  background: #edf8f9;
  border: 1px solid #cfe7ea;
  border-radius: 5px;
  cursor: pointer;
  white-space: nowrap;
}

.governance-drawer {
  color: #34545e;
}

.drawer-version-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 18px;
  border-bottom: 1px solid #e5ecee;
}

.drawer-version-head span {
  color: #788d95;
  font-size: 11px;
}

.drawer-version-head h2 {
  margin: 5px 0 0;
  color: #234650;
  font-size: 20px;
}

.drawer-version-head em {
  padding: 5px 8px;
  color: #17714f;
  background: #e2f7eb;
  border-radius: 5px;
  font-size: 11px;
  font-style: normal;
  font-weight: 700;
  white-space: nowrap;
}

.drawer-version-head em.rolled-back {
  color: #8a5d12;
  background: #fff1cf;
}

.drawer-version-head em.pending {
  color: #7652a5;
  background: #f1ebfa;
}

.governance-drawer section {
  padding: 18px 0;
  border-bottom: 1px solid #e8edef;
}

.governance-drawer h3 {
  margin: 0 0 12px;
  color: #315965;
  font-size: 14px;
}

.governance-drawer h3 i {
  width: 20px;
  color: #158493;
}

.governance-drawer section > dl {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin: 0;
}

.governance-drawer section > dl div {
  padding: 10px;
  background: #f4f7f8;
  border-radius: 5px;
}

.governance-drawer dt {
  color: #84969d;
  font-size: 10px;
}

.governance-drawer dd {
  margin: 5px 0 0;
  color: #335661;
  font-size: 12px;
  font-weight: 700;
}

.governance-drawer section > p,
.rollback-reason p,
.empty-rollback p {
  margin: 0;
  color: #60767e;
  line-height: 1.75;
}

.rollback-path {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  padding: 12px;
  color: #836329;
  background: #fff8e7;
  border-radius: 6px;
}

.rollback-path strong {
  color: #294f59;
}

.rollback-reason {
  margin-top: 10px;
  padding: 11px;
  background: #fff8f8;
  border-left: 3px solid #d66a61;
}

.rollback-reason span {
  display: block;
  margin-bottom: 5px;
  color: #a34f48;
  font-size: 10px;
  font-weight: 700;
}

.readonly-tip {
  display: flex;
  gap: 9px;
  margin-top: 18px;
  padding: 12px;
  color: #58727b;
  background: #edf6f7;
  border-radius: 6px;
  font-size: 12px;
  line-height: 1.6;
}

.readonly-tip i {
  margin-top: 3px;
  color: #168e9c;
}

.evidence-record {
  padding: 11px;
  margin-top: 8px;
  background: #f7f9fa;
  border: 1px solid #e2eaec;
  border-radius: 6px;
}

.evidence-record header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.evidence-record header strong {
  color: #315863;
  font-size: 12px;
}

.evidence-record time {
  color: #8a9ba1;
  font-size: 10px;
}

.evidence-record p {
  margin: 8px 0 0;
  color: #5f747c;
  font-size: 12px;
  line-height: 1.7;
}

.skill-row.removed {
  color: #9b5555;
  background: #fff8f8;
  border: 1px dashed #dc5a5a;
}

.skill-row.removed .weight-track i {
  width: 0 !important;
}

.evolution-page{min-height:100vh;background:#f3f6f7;color:#203943}.page-shell{width:min(1240px,calc(100% - 40px));margin:auto;padding:28px 0 64px}.page-header,.job-summary,.section-heading,.panel-title,.forecast-section header,.forecast-section footer{display:flex;align-items:center;justify-content:space-between}.page-header{gap:30px;margin-bottom:20px}.eyebrow,.section-heading span,.panel-title>div>span{color:#0c8190;font-size:12px;font-weight:800}.page-header h1{margin:6px 0 4px;font-size:32px;letter-spacing:0}.page-header p,.job-summary p{margin:0;color:#71848c}.data-status{display:grid;grid-template-columns:repeat(2,auto);gap:8px 16px;text-align:right}.data-status span{color:#385864;font-size:13px}.data-status i{margin-right:5px;color:#0d93a2}.data-status small{grid-column:1/-1;color:#8a9aa0}.search-panel{padding:18px 20px;background:#fff;border:1px solid #dfe8ea;border-radius:8px}.search-control{display:flex;height:48px;border:2px solid #168e9c;border-radius:7px;overflow:hidden}.search-control>i{display:grid;place-items:center;width:48px;color:#789098}.search-control input{flex:1;min-width:0;border:0;outline:0;font-size:15px}.search-control button{width:112px;border:0;color:#fff;background:#168e9c;font-weight:700;cursor:pointer}.quick-jobs{display:flex;align-items:center;gap:8px;margin-top:12px}.quick-jobs span{color:#87979e;font-size:12px}.quick-jobs button{padding:5px 9px;border:0;border-radius:5px;color:#166979;background:#edf7f8;cursor:pointer}.job-summary{gap:24px;margin:16px 0;padding:18px 22px;color:#fff;background:#195f72;border-radius:8px}.job-summary>div:first-child{display:grid;grid-template-columns:10px auto;align-items:center;gap:4px 10px}.job-summary strong{font-size:22px}.job-summary p{grid-column:2;color:#cce1e6}.live-dot{width:9px;height:9px;background:#4ade80;border-radius:50%;box-shadow:0 0 0 5px #4ade8030}.summary-metric{display:grid;grid-template-columns:auto auto;align-items:end;gap:2px 10px;text-align:right}.summary-metric small{grid-column:1/-1;color:#c5dce1}.summary-metric b{font-size:36px}.summary-metric span{color:#86efac;font-size:12px}.timeline-section,.skills-panel,.change-panel,.forecast-section{padding:22px;background:#fff;border:1px solid #dfe8ea;border-radius:8px}.section-heading h2,.panel-title h2{margin:4px 0 0;font-size:20px}.legend{display:flex;gap:15px;color:#758990;font-size:12px}.legend span{color:#758990}.dot,.line{display:inline-block;width:8px;height:8px;margin-right:5px;border-radius:50%}.dot.added{background:#22a06b}.dot.removed{border:1px dashed #dc5a5a}.line.stronger{width:14px;height:3px;background:#168e9c;border-radius:0}.version-track{position:relative;display:grid;grid-template-columns:repeat(4,1fr);margin:28px 18px 12px}.track-line{position:absolute;top:8px;left:4%;right:4%;height:2px;background:#d8e4e7}.version-track button{position:relative;display:flex;flex-direction:column;align-items:center;gap:4px;border:0;background:none;color:#82949b;cursor:pointer}.version-track button i{z-index:1;width:16px;height:16px;background:#fff;border:3px solid #afc2c8;border-radius:50%}.version-track button.active i{border-color:#168e9c;box-shadow:0 0 0 5px #168e9c1f}.version-track button.active b{color:#126d7a}.version-track button.predicted i{border-style:dashed}.version-track span{font-size:11px}.timeline-range{width:100%;accent-color:#168e9c}.version-note{display:flex;align-items:center;gap:12px;margin-top:14px;padding:12px 14px;background:#f2f7f8;border-radius:6px}.version-note>span{padding:4px 7px;color:#19714f;background:#dcf7e9;border-radius:4px;font-size:11px;font-weight:700}.version-note>span.forecast{color:#86580b;background:#fff1c9}.version-note p{flex:1;margin:0;color:#60757e}.version-note button{padding:7px 10px;border:1px solid #bcd9de;border-radius:5px;color:#116e7b;background:#fff;cursor:pointer}.content-grid{display:grid;grid-template-columns:minmax(0,1.45fr) minmax(300px,.75fr);gap:16px;margin:16px 0}.view-toggle{display:flex;background:#edf3f4;border-radius:6px;padding:3px}.view-toggle button{padding:6px 10px;border:0;border-radius:4px;background:transparent;color:#667b83;cursor:pointer}.view-toggle button.active{color:#126d7a;background:#fff;box-shadow:0 1px 4px #20394318}.skill-list{display:grid;gap:7px;margin-top:18px}.skill-row{display:grid;grid-template-columns:minmax(190px,1fr) minmax(120px,1fr) 34px 12px;align-items:center;gap:14px;width:100%;padding:11px 12px;text-align:left;border:1px solid #e4ebed;border-radius:6px;background:#fff;cursor:pointer}.skill-row:hover{border-color:#8ec7ce}.skill-row.added{border-left:4px solid #22a06b;background:#f3fcf7}.skill-row.increased{border-left:4px solid #168e9c}.skill-row.migrated{border-left:4px solid #d18a20}.skill-name{display:flex;align-items:center;gap:7px;min-width:0}.skill-name strong{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.skill-name span,.skill-name em{padding:3px 5px;border-radius:4px;font-size:10px;font-style:normal;white-space:nowrap}.skill-name span.required{color:#b44736;background:#fff0ed}.skill-name span.bonus{color:#6651a3;background:#f2effb}.skill-name em{color:#137b57;background:#ddf6e9}.weight-track{height:7px;overflow:hidden;background:#e7eef0;border-radius:4px}.weight-track i{display:block;height:100%;background:#168e9c;border-radius:4px}.change-stats{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-top:18px}.change-stats div{padding:12px;background:#f3f7f8;border-radius:6px}.change-stats b,.change-stats span{display:block}.change-stats b{color:#175e70;font-size:24px}.change-stats span{color:#7e9097;font-size:11px}.change-groups{display:grid;gap:14px;margin-top:18px}.change-groups>div>span{display:block;margin-bottom:7px;color:#7a8e96;font-size:11px;font-weight:700}.change-groups button{margin:0 5px 5px 0;padding:6px 8px;border:1px solid #d9e7e9;border-radius:5px;color:#315864;background:#fff;cursor:pointer}.change-groups p{color:#809198;line-height:1.7}.forecast-section{margin-top:16px}.forecast-section>.section-heading small{color:#87979e}.forecast-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin-top:18px}.forecast-grid article{padding:17px;border:1px solid #dfe8ea;border-radius:7px}.forecast-grid header span{color:#0e8190;font-size:12px;font-weight:800}.forecast-grid header b{color:#15865f}.forecast-grid h3{margin:14px 0 7px;font-size:18px}.forecast-grid p{min-height:66px;color:#687d85;line-height:1.65}.forecast-skills{display:flex;flex-wrap:wrap;gap:5px;min-height:54px}.forecast-skills span{padding:5px 7px;color:#3c616c;background:#f0f5f6;border-radius:4px;font-size:11px}.forecast-grid footer{margin-top:15px;padding-top:12px;border-top:1px solid #e8edef}.forecast-grid footer strong{color:#e1653f;font-size:19px}.forecast-grid footer span{margin-left:5px;color:#87979e;font-size:10px}.forecast-grid footer button{margin-left:auto;padding:7px 8px;border:0;border-radius:5px;color:#fff;background:#17677d;cursor:pointer}.evidence-skill{display:inline-block;padding:5px 8px;color:#0f7583;background:#e8f6f7;border-radius:5px}.evidence-drawer h2{margin:16px 0 8px;color:#25434d}.evidence-drawer p{color:#657b83;line-height:1.8}.evidence-drawer dl{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin:20px 0}.evidence-drawer dl div{padding:12px;background:#f3f7f8;border-radius:6px}.evidence-drawer dt{color:#83949a;font-size:11px}.evidence-drawer dd{margin:5px 0 0;color:#244852;font-weight:700}.evidence-drawer h3{font-size:15px}.evidence-drawer ul{padding:0;list-style:none}.evidence-drawer li{padding:10px 0;color:#52707a;border-bottom:1px solid #e7edef}.evidence-drawer li i{margin-right:8px;color:#168e9c}@media(max-width:900px){.page-shell{width:min(100% - 24px,1240px);padding-top:18px}.page-header,.job-summary{align-items:flex-start}.data-status{display:none}.content-grid,.forecast-grid{grid-template-columns:1fr}.skill-row{grid-template-columns:minmax(150px,1fr) 80px 28px 10px}.forecast-grid p{min-height:0}}@media(max-width:600px){.page-header h1{font-size:27px}.job-summary{flex-direction:column}.summary-metric{text-align:left}.search-panel{padding:12px}.search-control button{width:88px}.quick-jobs{overflow-x:auto}.section-heading,.panel-title{align-items:flex-start;gap:12px}.legend{display:none}.version-track{margin-left:0;margin-right:0}.version-track button b{font-size:11px}.version-note{align-items:flex-start;flex-wrap:wrap}.version-note p{flex-basis:70%}.content-grid{display:block}.change-panel{margin-top:12px}.skill-row{grid-template-columns:1fr 50px 24px 8px;gap:7px}.skill-name{align-items:flex-start;flex-wrap:wrap}.skill-name strong{flex-basis:100%}.weight-track{display:none}.forecast-section{margin-top:12px}}

@media (max-width: 1100px) {
  .governance-card {
    grid-template-columns: 180px 1fr auto;
  }

  .governance-card > dl {
    grid-column: 2 / 4;
  }

  .rollback-summary {
    grid-column: 1 / 3;
  }
}

@media (max-width: 900px) {
  .trend-content {
    grid-template-columns: 1fr;
  }

  .trend-metrics {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 700px) {
  .governance-card {
    grid-template-columns: 1fr;
  }

  .governance-card > dl,
  .rollback-summary {
    grid-column: auto;
  }

  .governance-card > dl {
    grid-template-columns: 1fr;
  }

  .governance-card dd {
    white-space: normal;
  }

  .governance-detail-btn {
    justify-content: center;
  }

  .trend-section .section-heading {
    flex-direction: column;
  }

  .period-toggle {
    width: 100%;
  }

  .period-toggle button {
    flex: 1;
  }

  .trend-metrics {
    grid-template-columns: 1fr;
  }

  .trend-axis strong {
    display: none;
  }
}
</style>
