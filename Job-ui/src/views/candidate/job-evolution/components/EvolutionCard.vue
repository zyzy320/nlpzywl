<template>
  <article ref="cardRef" class="evolution-workspace">
    <header class="workspace-head">
      <div class="job-title">
        <span class="job-icon">{{ jobMark }}</span>
        <div>
          <h2>{{ localJob.name }}能力演化 <span v-if="localJob.isDemo" class="demo-badge">演示样例</span></h2>
          <p>{{ localJob.isDemo ? '演示样本' : '样本' }} {{ localJob.sampleCount }} 条 · 更新于 {{ localJob.updatedAt }} <strong>需求趋势 {{ localJob.trend }}</strong><em v-if="lowSampleWarning">样本量较少，谨慎解读</em></p>
          <small class="timeline-note">时间轴：2024 · 2025 · 2026上半年 · 2026下半年；2024年前归入2024，2026上下半年沿用年度统计口径</small>
        </div>
      </div>
      <div class="head-actions">
        <div class="hero-actions">
          <label class="control"><i class="fas fa-briefcase"></i><select :value="activeJobId" @change="$emit('update:active-job-id', $event.target.value)"><option v-for="job in jobs" :key="job.id" :value="job.id">{{ job.name }}（{{ job.sampleCount || '—' }}条{{ job.isDemo ? ' · 演示' : '' }}）</option></select></label>
          <button class="report-button" type="button" @click="$emit('report')"><i class="fas fa-file-waveform"></i> 生成演化报告</button>
        </div>
        <div class="mode-switch">
          <button type="button" :class="{ active: viewMode === 'job' }" @click="setViewMode('job')">岗位演变</button>
          <button type="button" :class="{ active: viewMode === 'skill' }" @click="setViewMode('skill')">技能演变</button>
        </div>
      </div>
    </header>

    <div class="workspace-content">
      <section ref="graphAreaRef" data-fullscreen-section="graph" class="graph-area">
        <div class="graph-toolbar">
          <div class="graph-toolbar-left">
            <strong>{{ viewMode === 'skill' ? '技能演变图谱' : '岗位演变路径' }}</strong>
            <div class="legend">
              <template v-if="viewMode === 'skill'">
                <span><i class="keep"></i>保留</span>
                <span><i class="upgrade"></i>能力提升 / 技能升级</span>
                <span><i class="added"></i>新增</span>
                <span><i class="removed"></i>弱化 / 淘汰</span>
              </template>
              <template v-else>
                <span><i class="keep"></i>传统岗位</span>
                <span><i class="upgrade"></i>融合 / 升级岗位</span>
                <span><i class="added"></i>新兴岗位方向</span>
              </template>
            </div>
          </div>
          <div class="graph-tools">
            <div v-if="viewMode === 'skill'" class="trend-filters">
              <button v-for="item in filters" :key="item.key" type="button" :class="[item.className, { active: statusFilter === item.key }]" @click="updateStatusFilter(item.key)">{{ item.label }}</button>
            </div>
            <div v-else class="trend-filters job-type-filters">
              <button v-for="item in jobTypeFilters" :key="item.key" type="button" :class="[item.className, { active: jobTypeFilter === item.key }]" @click="jobTypeFilter = item.key">{{ item.label }}</button>
            </div>
            <div class="evolution-controls">
              <button class="stage-arrow" type="button" title="上一阶段" :disabled="currentStage === 0" @click="stepStage(-1)"><i class="fas fa-chevron-left"></i></button>
              <button class="play-button" :class="{ playing }" type="button" @click="togglePlay"><i :class="playing ? 'fas fa-pause' : 'fas fa-play'"></i>{{ playing ? '暂停' : '自动演化' }}</button>
              <button class="stage-arrow" type="button" title="下一阶段" :disabled="currentStage === stages.length - 1" @click="stepStage(1)"><i class="fas fa-chevron-right"></i></button>
              <span>当前：{{ currentStage === null ? '全阶段' : stages[currentStage] }}</span>
            </div>
          </div>
        </div>

        <div v-if="unavailableStageLabels.length" class="graph-data-note"><i class="fas fa-circle-info"></i> {{ unavailableStageLabels.join('、') }}暂无该岗位的招聘数据，后续阶段仅作为时间轴占位</div>
        <SkillEvolutionGraph
          v-if="viewMode === 'skill'"
          :job-name="localJob.name"
          :nodes="localJob.nodes"
          :edges="localJob.edges"
          :stages="stages"
          :stage-availability="localJob.stageAvailability"
          :status-map="statusMap"
          :selected-skill-index="selectedSkillIndex"
          :edit-mode="false"
          :active-stage="currentStage"
          :status-filter="statusFilter"
          view="graph"
          @node-select="selectNode"
          @stage-change="setStage"
          @update:nodes="localJob.nodes = $event"
          @update:edges="localJob.edges = $event"
          @relation-change="handleRelationChange"
        />

        <div v-else class="job-evolution-view">
          <svg class="evolution-svg job-evolution-svg" viewBox="0 0 1000 600" role="img" :aria-label="`${localJob.name}岗位演化图谱`">
            <defs>
              <marker id="job-arrow-marker" markerWidth="12" markerHeight="12" refX="11" refY="6" orient="auto">
                <path d="M0,0 L12,6 L0,12 z" fill="#89a7d4" />
              </marker>
              <marker id="job-arrow-marker-future" markerWidth="12" markerHeight="12" refX="11" refY="6" orient="auto">
                <path d="M0,0 L12,6 L0,12 z" fill="#5a87ea" />
              </marker>
              <marker id="job-arrow-marker-new" markerWidth="12" markerHeight="12" refX="11" refY="6" orient="auto">
                <path d="M0,0 L12,6 L0,12 z" fill="#ef7a7a" />
              </marker>
              <filter id="job-card-shadow" x="-20%" y="-30%" width="140%" height="160%">
                <feDropShadow dx="0" dy="4" stdDeviation="6" flood-color="#183b56" flood-opacity=".15" />
              </filter>
            </defs>

            <g class="stage-layer">
              <line v-for="x in [250, 500, 750]" :key="x" :x1="x" y1="60" :x2="x" y2="560" stroke="#e5ebf3" stroke-width="1" stroke-dasharray="5 6" />
              <g
                v-for="(stage, index) in stages"
                :key="stage"
                class="stage-title job-stage-title"
                :class="{ current: currentStage !== null && currentStage === index, past: currentStage !== null && index < currentStage, unavailable: localJob.stageAvailability && localJob.stageAvailability[index] === false }"
                role="button"
                tabindex="0"
                @click="setStage(index)"
                @keydown.enter="setStage(index)"
              >
                <rect :x="index * 250 + 63" y="16" width="124" height="34" rx="17" />
                <text :x="index * 250 + 125" y="38" text-anchor="middle">{{ stage }}</text>
              </g>
            </g>

            <g class="edge-layer job-edge-layer">
              <path
                v-for="(edge, index) in jobEdges"
                :key="index"
                :d="edge.path"
                :marker-end="`url(#${edge.marker})`"
                :class="[
                  edge.typeClass,
                  {
                    'stage-future': currentStage !== null && edge.toStage > currentStage,
                    'stage-current': currentStage !== null && edge.toStage === currentStage,
                    'stage-past': currentStage !== null && edge.toStage < currentStage,
                    muted: edge.muted,
                  }
                ]"
              />
            </g>

            <g
              v-for="(item, index) in jobPathNodes"
              :key="item.title"
              class="job-node"
              :class="[
                item.typeClass,
                {
                  'stage-future': currentStage !== null && index > currentStage,
                  'stage-current': currentStage !== null && index === currentStage,
                  'stage-past': currentStage !== null && index < currentStage,
                  muted: item.muted,
                }
              ]"
              :transform="`translate(${item.x - 110}, ${item.y - 78})`"
            >
              <foreignObject width="220" height="156" rx="16">
                <div :class="['job-graph-card', item.typeClass]" xmlns="http://www.w3.org/1999/xhtml">
                  <span class="job-graph-badge">{{ item.badge }}</span>
                  <strong class="job-graph-title">{{ item.title }}</strong>
                  <p class="job-graph-desc">{{ item.description }}</p>
                  <div class="job-graph-footer">
                    <i :class="item.iconClass"></i>
                    <span>{{ item.typeLabel }}</span>
                  </div>
                </div>
              </foreignObject>
            </g>
          </svg>

          <div class="job-note"><i class="fas fa-circle-info"></i><p><strong>如何理解两种视图？</strong><span>岗位演变回答“这个岗位未来会变成什么”；技能演变回答“岗位对某项能力的要求如何升级”。两者共享同一时间轴和招聘数据。</span></p></div>
        </div>

        <footer class="graph-footer">
          <div></div>
          <button type="button" @click="toggleSectionFullscreen(graphAreaRef, 'graph')"><i :class="fullscreenTarget === 'graph' ? 'fas fa-compress' : 'fas fa-expand'"></i>{{ fullscreenTarget === 'graph' ? '退出全屏' : '图谱全屏' }}</button>
        </footer>
      </section>

      <aside class="matrix-side">
        <section ref="abilityMatrixRef" data-fullscreen-section="ability" class="matrix-section">
          <div class="matrix-heading">
            <div><span>能力矩阵</span><h3>{{ localJob.name }}技能演变矩阵</h3></div>
            <div class="matrix-actions"><button type="button" title="导出表格" @click="exportTable"><i class="fas fa-download"></i></button><button type="button" title="全屏查看能力矩阵" @click="toggleSectionFullscreen(abilityMatrixRef, 'ability')"><i :class="fullscreenTarget === 'ability' ? 'fas fa-compress' : 'fas fa-expand'"></i></button></div>
          </div>
          <div class="matrix-body">
            <div class="matrix-wrap">
            <table>
              <thead><tr><th>能力项</th><th v-for="stage in shortStages" :key="stage">{{ stage }}</th><th>判断</th></tr></thead>
              <tbody>
                <tr
                  v-for="(row, rowIndex) in localJob.rows"
                  :key="row.id"
                  :ref="(element) => setRowRef(element, rowIndex)"
                  :class="{ highlighted: selectedSkillIndex === rowIndex }"
                  @click="selectRow(rowIndex)"
                >
                  <td><span class="matrix-skill">{{ row.name }}</span></td>
                  <td
                    v-for="(level, stageIndex) in row.levels"
                    :key="stageIndex"
                    :class="{ 'stage-current': currentStage !== null && currentStage === stageIndex, 'stage-future': currentStage !== null && stageIndex > currentStage }"
                  ><span class="ability-tag" :class="abilityClass(row, stageIndex)">{{ abilityLabel(row, stageIndex) }}</span></td>
                  <td><span class="judge" :class="`judge-${row.status}`">{{ judgement(row) }}</span></td>
                </tr>
              </tbody>
            </table>
            </div>
            <section class="ai-insight">
            <h4><i class="fas fa-wand-magic-sparkles"></i> AI 演化洞察</h4>
            <ul><li v-for="item in insightItems" :key="item">{{ item }}</li></ul>
            </section>
          </div>
        </section>

        <section ref="demandMatrixRef" data-fullscreen-section="demand" class="matrix-section demand-matrix">
          <div class="matrix-heading">
            <div><span>需求占比矩阵</span><h3>{{ localJob.name }}技能需求演变矩阵</h3></div>
            <div class="matrix-actions"><button type="button" title="导出表格" @click="exportDemandMatrix"><i class="fas fa-download"></i></button><button type="button" title="全屏查看需求矩阵" @click="toggleSectionFullscreen(demandMatrixRef, 'demand')"><i :class="fullscreenTarget === 'demand' ? 'fas fa-compress' : 'fas fa-expand'"></i></button></div>
          </div>
          <div class="matrix-wrap demand-matrix-wrap">
            <table>
              <thead>
                <tr>
                  <th>技能</th>
                  <th v-for="stage in shortStages" :key="stage">{{ stage }}</th>
                  <th>变化</th>
                  <th>强度变化</th>
                  <th>判断</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(item, index) in localJob.demandMatrix" :key="index">
                  <td><span class="matrix-skill">{{ item.skill }}</span></td>
                  <td v-for="(value, stageIndex) in item.values" :key="stageIndex"><span class="demand-value" :class="{ current: stageIndex === shortStages.length - 1 }">{{ value }}</span></td>
                  <td><span class="change-tag" :class="changeClass(item.change)">{{ item.change }}</span></td>
                  <td><span class="intensity-tag" :class="intensityClass(item.intensity)">{{ item.intensity }}</span></td>
                  <td><span class="demand-judge" :class="demandJudgeClass(item.judge)">{{ item.judge }}</span></td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </aside>
    </div>

    <el-drawer v-model="detailVisible" :append-to-body="true" size="500px">
      <template #header>
        <div class="drawer-header"><span :class="`status-${selectedRow?.status}`">{{ statusMap[selectedRow?.status]?.label || '技能详情' }}</span><h2>{{ selectedNode?.label || selectedRow?.name }}</h2><p>{{ localJob.name }} · {{ selectedNode ? stages[selectedNode.stage] : '全阶段' }}</p></div>
      </template>
      <div v-if="selectedRow" class="detail-content">
        <section class="detail-summary"><div><small>技能等级</small><strong>{{ abilityLabel(selectedRow, selectedNode?.stage ?? 3) }}</strong></div><div><small>首次出现</small><strong>{{ selectedRow.firstSeen }}</strong></div><div><small>变化类型</small><strong :class="`judge-${selectedRow.status}`">{{ judgement(selectedRow) }}</strong></div></section>
        <section class="detail-section"><h3><i class="fas fa-code-branch"></i> 技能继承关系</h3><div class="relation-flow"><span>{{ selectedRow.previous }}</span><i class="fas fa-arrow-right"></i><strong>{{ selectedNode?.label || selectedRow.name }}</strong><i class="fas fa-arrow-right"></i><span>{{ selectedRow.next }}</span></div></section>
        <section class="detail-section"><h3><i class="fas fa-lightbulb"></i> 变化原因</h3><p>{{ selectedRow.reason }}</p></section>
        <section class="detail-section"><h3><i class="fas fa-file-lines"></i> 典型招聘 JD</h3><blockquote>{{ selectedRow.jd }}</blockquote></section>
        <section class="detail-section"><h3><i class="fas fa-arrow-trend-up"></i> 市场需求趋势</h3><div class="mini-trend"><i v-for="height in [24,31,29,40,48,54,67,78]" :key="height" :style="{ height: `${height}%` }"></i></div><strong class="trend-value">{{ selectedRow.trend }}</strong></section>
        <section class="detail-section"><h3><i class="fas fa-brain"></i> AI 判断依据</h3><p>{{ selectedRow.evidence }}</p></section>
      </div>
    </el-drawer>

  </article>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import * as XLSX from 'xlsx';
import SkillEvolutionGraph from './SkillEvolutionGraph.vue';

const props = defineProps({
  job: { type: Object, required: true },
  stages: { type: Array, required: true },
  statusMap: { type: Object, required: true },
  jobs: { type: Array, required: true },
  activeJobId: { type: [String, Number], required: true },
  skillFilter: { type: String, default: null },
});
const emit = defineEmits(['report', 'update:active-job-id', 'update:skillFilter']);

const localJob = ref(JSON.parse(JSON.stringify(props.job)));
const viewMode = ref('skill');
const statusFilter = ref('all');
const jobTypeFilter = ref('all');
const currentStage = ref(null);
const playing = ref(false);
const timer = ref(null);
const cardRef = ref(null);
const graphAreaRef = ref(null);
const abilityMatrixRef = ref(null);
const demandMatrixRef = ref(null);
const fullscreenTarget = ref('');
const selectedSkillIndex = ref(null);
const selectedNode = ref(null);
const detailVisible = ref(false);
const rowRefs = new Map();
const lowSampleWarning = computed(() => {
  const sampleCount = Number.parseInt(String(localJob.value.sampleCount || '').replace(/,/g, ''), 10);
  return Number.isFinite(sampleCount) && sampleCount > 0 && sampleCount < 30;
});

function stopPlay() {
  if (timer.value) window.clearInterval(timer.value);
  timer.value = null;
  playing.value = false;
}

watch(
  () => props.job,
  (value) => {
    if (!value) return;
    stopPlay();
    localJob.value = JSON.parse(JSON.stringify(value));
    selectedSkillIndex.value = null;
    selectedNode.value = null;
    detailVisible.value = false;
  },
  { deep: true },
);

watch(
  () => props.skillFilter,
  (val) => {
    if (val !== null && val !== undefined) {
      viewMode.value = 'skill';
      statusFilter.value = val;
      stopPlay();
    }
  },
);

function updateStatusFilter(val) {
  statusFilter.value = val;
  emit('update:skillFilter', val);
}

const filters = [
  { key: 'all', label: '全部变化', className: '' },
  { key: 'added', label: '新兴技能', className: 'emerging' },
  { key: 'upgraded', label: '能力升级', className: 'upgrade-filter' },
  { key: 'removed', label: '弱化 / 没落', className: 'decline' },
];
const jobTypeFilters = [
  { key: 'all', label: '全部类型', className: '' },
  { key: 'base', label: '传统岗位', className: 'base-filter' },
  { key: 'future', label: '融合 / 升级', className: 'fusion-filter' },
  { key: 'new', label: '新兴岗位', className: 'emerging-job' },
];
const shortStages = computed(() => props.stages && props.stages.length > 0 ? props.stages : ['2024', '2025', '2026上半年', '2026下半年']);
const selectedRow = computed(() => selectedSkillIndex.value === null ? null : localJob.value.rows[selectedSkillIndex.value]);
const jobMark = computed(() => {
  const name = String(localJob.value.name || '岗位').replace(/\s/g, '');
  const latin = name.match(/[A-Za-z]+/);
  return latin ? latin[0].slice(0, 2).toUpperCase() : name.slice(0, 2);
});
const insightItems = computed(() => localJob.value.rows.filter((row) => row.status !== 'retained').slice(0, 4).map((row) => `${row.name}：${row.reason}`));
const unavailableStageLabels = computed(() => (props.stages || []).filter((_stage, index) => localJob.value.stageAvailability && localJob.value.stageAvailability[index] === false));
const jobPath = computed(() => (props.stages || []).map((stage, index, stages) => {
  const overview = (localJob.value.yearOverview || []).find((item) => String(item.year) === String(stage));
  const sampleCount = overview && overview.sampleCount != null ? overview.sampleCount : localJob.value.sampleCount;
  return {
    title: `${localJob.value.name}（${stage}）`,
    description: `${stage} 年度基于 ${sampleCount || '—'} 条招聘样本，展示该岗位的真实技能结构。`,
    badge: index === 0 ? '起始阶段' : (index === stages.length - 1 ? '最新阶段' : '演化阶段'),
    type: index === 0 ? 'base' : (index === stages.length - 1 ? 'new' : 'future'),
  };
}));
const jobTypeMeta = {
  base: { typeClass: 'job-base', typeLabel: '基础岗位', iconClass: 'fas fa-building', marker: 'job-arrow-marker' },
  future: { typeClass: 'job-future', typeLabel: '演化中', iconClass: 'fas fa-layer-group', marker: 'job-arrow-marker-future' },
  new: { typeClass: 'job-new', typeLabel: '新兴方向', iconClass: 'fas fa-sparkles', marker: 'job-arrow-marker-new' },
};
const jobPathNodes = computed(() => jobPath.value.map((item, index) => {
  const stageCount = jobPath.value.length;
  const xs = stageCount <= 1
    ? [500]
    : jobPath.value.map((_stage, stageIndex) => 125 + (750 / (stageCount - 1)) * stageIndex);
  const ys = [290, 200, 400, 280];
  const meta = jobTypeMeta[item.type] || jobTypeMeta.future;
  const muted = jobTypeFilter.value !== 'all' && item.type !== jobTypeFilter.value;
  return {
    ...item,
    ...meta,
    x: xs[index],
    y: ys[index],
    muted,
  };
}));
const jobEdges = computed(() => jobPathNodes.value.slice(0, -1).map((from, index) => {
  const to = jobPathNodes.value[index + 1];
  const x1 = from.x + 110 + 8;
  const y1 = from.y;
  const x2 = to.x - 110 - 8;
  const y2 = to.y;
  const bend = Math.max(60, (x2 - x1) * 0.42);
  const nextMeta = jobTypeMeta[to.type] || jobTypeMeta.future;
  return {
    fromStage: index,
    toStage: index + 1,
    typeClass: nextMeta.typeClass,
    marker: nextMeta.marker,
    path: `M ${x1} ${y1} C ${x1 + bend} ${y1}, ${x2 - bend} ${y2}, ${x2} ${y2}`,
    muted: from.muted || to.muted,
  };
}));

function judgement(row) {
  if (row.status === 'added' && row.levels.at(-1) === 'core') return '新增/强化';
  return { retained: '保留', upgraded: '升级', added: '新增', removed: '弱化' }[row.status] || '保留';
}

function abilityLabel(row, index) {
  if (row.knownStages && row.knownStages[index] === false) return '—';
  const level = row.levels[index];
  if (level === 'none') return '无';
  if (level === 'general') return index <= 1 ? '了解' : '掌握';
  if (index === 3 && row.levels.slice(0, index).includes('core')) return '精通';
  return '熟练';
}

function abilityClass(row, index) {
  const label = abilityLabel(row, index);
  return { '—': 'unknown', 无: 'none', 了解: 'basic', 掌握: 'know', 熟练: 'skilled', 精通: 'master' }[label];
}

function setViewMode(mode) { viewMode.value = mode; stopPlay(); }
function setStage(index) { stopPlay(); currentStage.value = index; }
function stepStage(delta) {
  stopPlay();
  const base = currentStage.value === null ? (delta > 0 ? -1 : props.stages.length) : currentStage.value;
  currentStage.value = Math.max(0, Math.min(props.stages.length - 1, base + delta));
}

function togglePlay() {
  if (playing.value) { stopPlay(); return; }
  if (currentStage.value === null || currentStage.value >= props.stages.length - 1) currentStage.value = 0;
  playing.value = true;
  timer.value = window.setInterval(() => {
    if (currentStage.value >= props.stages.length - 1) { stopPlay(); return; }
    currentStage.value += 1;
  }, 1500);
}

function setRowRef(element, index) { if (element) rowRefs.set(index, element); }
function selectNode(node) { selectedNode.value = node; selectedSkillIndex.value = node.skillIndex; nextTick(() => rowRefs.get(node.skillIndex)?.scrollIntoView({ block: 'nearest', behavior: 'smooth' })); detailVisible.value = true; }
function selectRow(index) { selectedSkillIndex.value = index; selectedNode.value = localJob.value.nodes.find((node) => node.skillIndex === index) || null; }
function handleRelationChange(event) { event.type === 'invalid' ? ElMessage.warning(event.message) : ElMessage.info(event.message); }

function exportTable() {
  const rows = localJob.value.rows.map((row) => ({ 能力项: row.name, ...Object.fromEntries(props.stages.map((stage, index) => [stage, abilityLabel(row, index)])), 判断: judgement(row) }));
  const sheet = XLSX.utils.json_to_sheet(rows);
  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, sheet, '技能演变矩阵');
  XLSX.writeFile(workbook, `${localJob.value.name}-技能演变矩阵.xlsx`);
}

function changeClass(change) {
  if (!change) return '';
  if (change.startsWith('+')) {
    const val = parseFloat(change);
    if (val >= 20) return 'change-up-big';
    if (val >= 10) return 'change-up-mid';
    return 'change-up-small';
  } else if (change.startsWith('-')) {
    const val = Math.abs(parseFloat(change));
    if (val >= 20) return 'change-down-big';
    if (val >= 10) return 'change-down-mid';
    return 'change-down-small';
  }
  return '';
}

function intensityClass(intensity) {
  if (!intensity) return '';
  if (intensity.startsWith('+')) {
    const val = parseFloat(intensity);
    if (val >= 1.0) return 'intensity-strong-up';
    if (val >= 0.5) return 'intensity-mid-up';
    return 'intensity-weak-up';
  } else if (intensity.startsWith('-')) {
    const val = Math.abs(parseFloat(intensity));
    if (val >= 0.5) return 'intensity-strong-down';
    return 'intensity-mid-down';
  }
  return '';
}

function demandJudgeClass(judge) {
  if (!judge) return '';
  if (judge.includes('爆发')) return 'dj-boom';
  if (judge.includes('快速')) return 'dj-fast';
  if (judge.includes('稳步')) return 'dj-steady';
  if (judge.includes('稳定')) return 'dj-stable';
  if (judge.includes('缓慢')) return 'dj-slow';
  if (judge.includes('显著')) return 'dj-sharp-down';
  if (judge.includes('持续')) return 'dj-continue-down';
  if (judge.includes('减弱')) return 'dj-weak';
  return '';
}

function exportDemandMatrix() {
  const rows = localJob.value.demandMatrix.map((item) => ({
    技能: item.skill,
    ...Object.fromEntries(shortStages.value.map((stage, index) => [stage, item.values?.[index] || '—'])),
    变化: item.change,
    强度变化: item.intensity,
    判断: item.judge,
  }));
  const sheet = XLSX.utils.json_to_sheet(rows);
  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, sheet, '技能需求演变矩阵');
  XLSX.writeFile(workbook, `${localJob.value.name}-技能需求演变矩阵.xlsx`);
}

async function toggleSectionFullscreen(targetRef, target) {
  const element = targetRef && targetRef.value !== undefined ? targetRef.value : targetRef;
  if (!element) return;
  if (document.fullscreenElement === element) {
    await document.exitFullscreen?.();
    return;
  }
  if (document.fullscreenElement) await document.exitFullscreen?.();
  await element.requestFullscreen?.();
  fullscreenTarget.value = target;
}
function onFullscreenChange() {
  const element = document.fullscreenElement;
  fullscreenTarget.value = element && element.dataset ? element.dataset.fullscreenSection || '' : '';
}
document.addEventListener('fullscreenchange', onFullscreenChange);
onBeforeUnmount(() => { stopPlay(); document.removeEventListener('fullscreenchange', onFullscreenChange); });
</script>

<style scoped>
.evolution-workspace { overflow: hidden; margin-top: 18px; background: #fff; border: 1px solid #e6edf3; border-radius: 16px; box-shadow: 0 10px 30px rgba(35,66,88,.08); }
.evolution-workspace:fullscreen { padding: 12px; overflow: auto; background: #f5f8fb; }
.graph-area:fullscreen, .matrix-section:fullscreen { width: 100vw; height: 100vh; box-sizing: border-box; margin: 0; padding: 20px; overflow: auto; background: #fff; }
.graph-area:fullscreen { display: flex; flex-direction: column; overflow: hidden; }
.graph-area:fullscreen .graph-toolbar { flex: 0 0 auto; }
.graph-area:fullscreen :deep(.skill-graph) { flex: 1 1 auto; min-height: 0; max-height: none; overflow: auto; }
.graph-area:fullscreen .graph-footer { position: static; flex: 0 0 auto; justify-content: flex-end; margin-top: 12px; }
.matrix-section:fullscreen .matrix-wrap { max-height: calc(100vh - 130px); }
.workspace-head { display: flex; align-items: center; justify-content: space-between; min-height: 78px; padding: 15px 20px; border-bottom: 1px solid #e6edf3; gap: 16px; }
.job-title { display: flex; align-items: center; gap: 12px; }.job-icon { display: grid; width: 44px; height: 44px; place-items: center; color: #fff; background: linear-gradient(135deg,#12758a,#0d6072); border-radius: 12px; font-size: 13px; font-weight: 800; }.job-title h2 { margin: 0 0 5px; color: #17324d; font-size: 18px; }.job-title p { margin: 0; color: #7d8ea3; font-size: 12px; }.job-title p strong { margin-left: 7px; color: #2fa66d; }
.job-title p em { margin-left: 8px; color: #c47a1b; font-style: normal; }
.timeline-note { display: block; margin-top: 5px; color: #98a5b3; font-size: 10px; }
.demo-badge { display: inline-flex; align-items: center; margin-left: 7px; padding: 3px 7px; color: #8a6a27; background: #fff5dc; border: 1px solid #f2dfad; border-radius: 999px; font-size: 10px; font-weight: 700; vertical-align: middle; }
.head-actions { display: flex; align-items: center; gap: 16px; }
.hero-actions { display: flex; align-items: center; gap: 10px; }
.control { display: flex; align-items: center; gap: 8px; min-height: 40px; padding: 0 12px; color: #718398; background: #fff; border: 1px solid #e0e8ef; border-radius: 10px; }
.control select { min-width: 118px; color: #3c536a; background: transparent; border: 0; outline: none; font-size: 12px; cursor: pointer; }
.report-button { min-height: 40px; padding: 0 16px; color: #fff; background: #0e7185; border: 0; border-radius: 10px; box-shadow: 0 5px 14px rgba(14,113,133,.18); font-size: 12px; font-weight: 700; cursor: pointer; }
.report-button:hover { background: #0b5f70; }
.report-button i { margin-right: 5px; }
.mode-switch { display: flex; gap: 4px; padding: 4px; background: #f3f7fa; border-radius: 10px; }.mode-switch button { padding: 8px 14px; color: #667b90; background: transparent; border: 0; border-radius: 8px; font-size: 12px; font-weight: 700; cursor: pointer; }.mode-switch button.active { color: #0e7185; background: #fff; box-shadow: 0 2px 8px rgba(60,90,110,.12); }
.workspace-content { display: flex; min-height: 610px; flex-direction: column; }.graph-area { position: relative; min-width: 0; padding: 16px 16px 48px; overflow: hidden; border-bottom: 1px solid #e6edf3; }.graph-toolbar { display: flex; align-items: flex-start; justify-content: space-between; gap: 18px; min-height: 76px; }.graph-toolbar-left { display: flex; flex-direction: column; gap: 10px; }.graph-toolbar-left > strong { padding-top: 4px; color: #243d55; font-size: 15px; }.graph-tools { display: flex; align-items: flex-end; flex-direction: column; gap: 8px; }.legend { display: flex; flex-wrap: wrap; justify-content: flex-start; gap: 14px; color: #718398; font-size: 12px; }.legend span { display: inline-flex; align-items: center; gap: 5px; }.legend i { width: 9px; height: 9px; border-radius: 50%; }.legend .keep { background: #2fa66d; }.legend .upgrade { background: #4c83f3; }.legend .added { background: #ef6a6a; }.legend .removed { background: #9ba8b5; }
.trend-filters { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 6px; }.trend-filters button { padding: 5px 11px; color: #657a8f; background: #fff; border: 1px solid #dde6ed; border-radius: 999px; font-size: 12px; font-weight: 700; cursor: pointer; }.trend-filters button.active { color: #fff; background: #50677e; border-color: #50677e; }.trend-filters .emerging.active { background: #e86868; border-color: #e86868; }.trend-filters .upgrade-filter.active { background: #5a87ea; border-color: #5a87ea; }.trend-filters .decline.active { background: #8897a6; border-color: #8897a6; }
.evolution-controls { display: flex; align-items: center; gap: 8px; }.evolution-controls button { height: 32px; color: #546b80; background: #fff; border: 1px solid #dce6ed; border-radius: 7px; cursor: pointer; font-size: 12px; }.evolution-controls button:disabled { opacity: .4; cursor: not-allowed; }.stage-arrow { width: 32px; }.play-button { min-width: 100px; color: #fff !important; background: #0e7185 !important; border-color: #0e7185 !important; font-size: 12px; font-weight: 700; }.play-button.playing { background: #d96c41 !important; border-color: #d96c41 !important; }.play-button i { margin-right: 5px; }.evolution-controls span { min-width: 110px; padding-left: 4px; color: #6f8295; font-size: 12px; font-weight: 600; }
.graph-area :deep(.skill-graph) { min-height: 468px; max-height: 560px; overflow: auto; }.graph-area :deep(.evolution-svg) { min-height: 520px; }.graph-area :deep(.graph-footnote) { display: none; }
.graph-data-note { margin: 0 0 8px; padding: 8px 12px; color: #846027; background: #fff7e9; border: 1px solid #f3dfbb; border-radius: 8px; font-size: 11px; }
.graph-footer { position: absolute; right: 16px; bottom: 12px; left: 16px; display: flex; align-items: center; justify-content: space-between; }.graph-footer > div { display: flex; gap: 8px; }.graph-footer button { padding: 7px 11px; color: #607488; background: #fff; border: 1px solid #dce4ec; border-radius: 7px; font-size: 12px; cursor: pointer; }.graph-footer button i { margin-right: 5px; }.graph-footer button.active { color: #0e7185; background: #eaf6f8; border-color: #acd4dc; }.graph-footer button.danger { color: #d65353; }.graph-footer button:disabled { color: #b8c0c9; cursor: not-allowed; }
.job-evolution-view { position: relative; min-height: 640px; max-height: 560px; padding: 8px 0 0; overflow: auto; }
.job-evolution-svg { display: block; width: 100%; min-height: 550px; }
.job-stage-title rect { fill: #f1f6fc; transition: fill .22s, transform .22s; transform-box: fill-box; transform-origin: center; }
.job-stage-title text { fill: #40546c; font-size: 13px; font-weight: 700; transition: fill .22s; }
.job-stage-title:hover rect { fill: #e4eef4; }
.job-stage-title.past rect { fill: #e8f4ef; }
.job-stage-title.past text { fill: #378164; }
.job-stage-title.current rect { fill: #0e7185; transform: translateY(-2px); }
.job-stage-title.current text { fill: #fff; }
.job-stage-title.unavailable rect { fill: #f7f8fa; stroke: #d7dee7; stroke-dasharray: 4 3; }
.job-stage-title.unavailable text { fill: #9aa6b3; }
.job-edge-layer path { fill: none; stroke-width: 2.2; transition: opacity .28s, stroke .2s, stroke-width .2s; }
.job-edge-layer path.job-base { stroke: #9ab1c9; }
.job-edge-layer path.job-future { stroke: #6f98f5; }
.job-edge-layer path.job-new { stroke: #ef7a7a; }
.job-edge-layer path.stage-future { opacity: .14; }
.job-edge-layer path.stage-past { opacity: .42; }
.job-edge-layer path.stage-current { opacity: .95; stroke-width: 3.2; stroke-dasharray: 9 8; animation: link-flow 1.1s linear infinite; }
@keyframes link-flow { to { stroke-dashoffset: -34; } }
.job-node { transition: opacity .3s, filter .3s; transform-box: fill-box; }
.job-graph-card { width: 100%; height: 100%; box-sizing: border-box; padding: 14px 16px; background: #fff; border: 1.5px solid #e0e8ef; border-radius: 16px; box-shadow: 0 6px 18px rgba(40,65,90,.08); display: flex; flex-direction: column; gap: 7px; font-family: "Microsoft YaHei", sans-serif; }
.job-graph-badge { align-self: flex-start; display: inline-block; padding: 4px 10px; color: #71808e; background: #f2f4f6; border-radius: 999px; font-size: 11px; font-weight: 700; line-height: 1.4; }
.job-graph-title { color: #2d445b; font-size: 14px; font-weight: 800; line-height: 1.35; margin: 0; }
.job-graph-desc { color: #6f8295; font-size: 11.5px; line-height: 1.65; margin: 0; flex: 1; min-height: 44px; }
.job-graph-footer { display: flex; align-items: center; gap: 6px; padding-top: 7px; border-top: 1px dashed #e6edf3; }
.job-graph-footer i { font-size: 11px; }
.job-graph-footer span { color: #5a7085; font-size: 11px; font-weight: 600; }
.job-node.job-base .job-graph-card { border-color: #cddae8; background: #fbfdff; }
.job-node.job-base .job-graph-badge { color: #596f88; background: #eef3f8; }
.job-node.job-base .job-graph-footer i { color: #6a829a; }
.job-node.job-base .job-graph-footer span { color: #596f88; }
.job-node.job-future .job-graph-card { border-color: #93b4ff; background: linear-gradient(180deg, #fbfdff 0%, #f5f9ff 100%); box-shadow: 0 6px 22px rgba(90,135,234,.12); }
.job-node.job-future .job-graph-badge { color: #366bd1; background: #edf3ff; }
.job-node.job-future .job-graph-title { color: #1e4fa6; }
.job-node.job-future .job-graph-footer i { color: #5a87ea; }
.job-node.job-future .job-graph-footer span { color: #366bd1; }
.job-node.job-new .job-graph-card { border-color: #ffaaa9; background: linear-gradient(180deg, #fffafa 0%, #fff5f5 100%); box-shadow: 0 6px 22px rgba(239,106,106,.14); }
.job-node.job-new .job-graph-badge { color: #c74949; background: #fff0f0; }
.job-node.job-new .job-graph-title { color: #a63434; }
.job-node.job-new .job-graph-footer i { color: #ef6a6a; }
.job-node.job-new .job-graph-footer span { color: #c74949; }
.job-node.stage-future { opacity: .2; filter: grayscale(.4); }
.job-node.stage-past { opacity: .78; }
.job-node.stage-current { opacity: 1; filter: none; }
.job-node.stage-current .job-graph-card { transform: scale(1.03); box-shadow: 0 10px 28px rgba(40,65,90,.14); }
.job-node.muted { opacity: .22; filter: grayscale(.7); }
.job-edge-layer path.muted { opacity: .1; }
.job-evolution-controls { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px; margin: 16px 8px 0; padding: 0 4px; }
.job-evolution-controls .job-type-filters { justify-content: flex-start; }
.job-type-filters .base-filter.active { background: #596f88; border-color: #596f88; }
.job-type-filters .fusion-filter.active { background: #5a87ea; border-color: #5a87ea; }
.job-type-filters .emerging-job.active { background: #ef6a6a; border-color: #ef6a6a; }
.job-note { display: flex; gap: 9px; margin: 20px 8px 0; padding: 12px 14px; color: #846027; background: #fff7e9; border: 1px solid #f3dfbb; border-radius: 10px; }
.job-note > i { margin-top: 2px; }
.job-note p { display: flex; margin: 0; flex-direction: column; gap: 3px; font-size: 12px; line-height: 1.6; }
@media (max-width: 1200px) { .job-evolution-svg { min-width: 850px; } .job-evolution-view { overflow-x: auto; } }
.matrix-side { min-width: 0; padding: 20px; background: #fbfcfd; }.matrix-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; }.matrix-heading span { color: #91a0b0; font-size: 11px; letter-spacing: .08em; text-transform: uppercase; }.matrix-heading h3 { margin: 4px 0 0; color: #233a52; font-size: 15px; font-weight: 700; letter-spacing: .01em; }.matrix-heading button { width: 34px; height: 34px; color: #64778c; background: #fff; border: 1px solid #e2e9f0; border-radius: 8px; cursor: pointer; transition: all .18s; }.matrix-heading button:hover { color: #0e7185; border-color: #b5d4dc; background: #f4fbfc; }.matrix-body { display: grid; grid-template-columns: minmax(0, 1fr) 300px; gap: 16px; align-items: start; }.matrix-wrap { overflow: auto; background: #fff; border: 1px solid #e6edf3; border-radius: 14px; scrollbar-width: thin; box-shadow: 0 1px 2px rgba(52,82,110,.03); }table { width: 100%; min-width: 760px; border-spacing: 0; border-collapse: separate; font-size: 13px; table-layout: fixed; }th, td { padding: 14px 10px; background: #fff; border-bottom: 1px solid #f0f4f8; text-align: center; vertical-align: middle; }th { position: sticky; z-index: 2; top: 0; color: #546a80; background: #f6f9fc; font-weight: 700; font-size: 13px; padding-top: 15px; padding-bottom: 15px; border-bottom: 1px solid #e6edf3; }th:first-child, td:first-child { position: sticky; z-index: 1; left: 0; width: 28%; padding-left: 20px; padding-right: 14px; text-align: left; }th:first-child { z-index: 3; background: #f6f9fc; }tbody tr:last-child td { border-bottom: none; }td:first-child { background: #fff; box-shadow: 2px 0 0 -1px #f0f4f8; }.matrix-skill { display: block; overflow: hidden; color: #304860; font-weight: 600; font-size: 13px; text-overflow: ellipsis; white-space: nowrap; }tbody tr { cursor: pointer; transition: background .15s; }tbody tr:hover td { background: #f8fbfe; }tbody tr:hover td:first-child { background: #f8fbfe; }tbody tr.highlighted td { background: #eef8fb; }tbody tr.highlighted td:first-child { background: #eef8fb; }.stage-current { background: #f6fcff !important; }.stage-current::after { content: none; }.stage-future { opacity: .55; filter: saturate(.85); }.ability-tag { display: inline-flex; align-items: center; justify-content: center; min-width: 56px; height: 30px; padding: 0 12px; border-radius: 8px; font-weight: 600; font-size: 12px; letter-spacing: .02em; transition: transform .12s; }.ability-tag:hover { transform: translateY(-1px); }.ability-tag.none { color: #8d99a5; background: #f4f6f9; }.ability-tag.basic { color: #b07a1e; background: #fff6e5; box-shadow: inset 0 0 0 1px rgba(176,122,30,.1); }.ability-tag.know { color: #3469cf; background: #eef3ff; box-shadow: inset 0 0 0 1px rgba(52,105,207,.1); }.ability-tag.skilled { color: #1f865e; background: #e8f7ef; box-shadow: inset 0 0 0 1px rgba(31,134,94,.1); }.ability-tag.master { color: #1d7a53; background: #dff5e9; box-shadow: inset 0 0 0 1px rgba(29,122,83,.12); }.judge { display: inline-flex; align-items: center; gap: 5px; font-weight: 700; white-space: nowrap; font-size: 12px; padding: 5px 10px; border-radius: 999px; letter-spacing: .02em; }.judge::before { content: ''; width: 6px; height: 6px; border-radius: 50%; }.judge-retained { color: #248a59; background: #eafaf1; }.judge-retained::before { background: #2fa66d; }.judge-upgraded { color: #3c6fd6; background: #eef3ff; }.judge-upgraded::before { background: #4c83f3; }.judge-added { color: #cc4a4a; background: #ffefef; }.judge-added::before { background: #ef6a6a; }.judge-removed { color: #7b8a99; background: #f1f4f7; }.judge-removed::before { background: #9ba8b5; }
.ai-insight { margin: 0; padding: 16px 15px; background: #f4fbfc; border: 1px solid #dcecf0; border-radius: 14px; position: sticky; top: 0; }.ai-insight h4 { margin: 0 0 10px; padding-bottom: 10px; color: #29485d; font-size: 13px; font-weight: 700; border-bottom: 1px dashed #c9e1e6; display: flex; align-items: center; gap: 6px; }.ai-insight h4 i { margin-right: 2px; color: #4c83f3; }.ai-insight ul { margin: 0; padding: 0; list-style: none; color: #566a7d; font-size: 12px; line-height: 1.8; }.ai-insight li { position: relative; padding: 6px 0 6px 18px; border-bottom: 1px solid #eaf3f5; }.ai-insight li:last-child { border-bottom: none; }.ai-insight li::before { content: ''; position: absolute; left: 0; top: 13px; width: 7px; height: 7px; background: #5aa5ff; border-radius: 50%; box-shadow: 0 0 0 3px rgba(90,165,255,.15); }
.drawer-header span { display: inline-block; padding: 5px 10px; color: #fff; border-radius: 5px; font-size: 11px; }.drawer-header .status-retained { background: #2fa66d; }.drawer-header .status-upgraded { background: #4c83f3; }.drawer-header .status-added { background: #ef6a6a; }.drawer-header .status-removed { background: #9ba8b5; }.drawer-header h2 { margin: 10px 0 4px; color: #21354d; font-size: 22px; }.drawer-header p { margin: 0; color: #8a97a8; font-size: 13px; }.detail-content { color: #526479; }.detail-summary { display: grid; grid-template-columns: repeat(3,1fr); gap: 9px; padding: 12px; background: #f4f8fc; border-radius: 10px; }.detail-summary div { display: flex; flex-direction: column; gap: 5px; }.detail-summary small { color: #909dad; font-size: 12px; }.detail-summary strong { color: #2e435a; font-size: 13px; }.detail-section { padding: 16px 0; border-bottom: 1px solid #edf1f5; }.detail-section h3 { margin: 0 0 9px; color: #2b4058; font-size: 13px; }.detail-section h3 i { width: 20px; color: #4c83f3; }.detail-section p { margin: 0; font-size: 12px; line-height: 1.8; }.relation-flow { display: flex; align-items: center; gap: 7px; padding: 10px; overflow: hidden; background: #f8fafc; border-radius: 8px; font-size: 12px; }.relation-flow span, .relation-flow strong { padding: 6px 9px; overflow: hidden; background: #fff; border: 1px solid #dfe6ef; border-radius: 5px; text-overflow: ellipsis; white-space: nowrap; }.relation-flow strong { color: #4c83f3; border-color: #bcd3ff; }.detail-section blockquote { margin: 0; padding: 11px; background: #f7f9fc; border-left: 3px solid #4c83f3; border-radius: 0 7px 7px 0; font-size: 12px; line-height: 1.7; }.mini-trend { display: flex; align-items: flex-end; gap: 5px; height: 55px; margin-bottom: 7px; }.mini-trend i { flex: 1; min-height: 10px; background: linear-gradient(#6aa9ee,#4c83f3); border-radius: 3px 3px 0 0; }.trend-value { color: #2fa66d; font-size: 12px; }
@media (max-width: 1100px) { .graph-toolbar { flex-direction: column; }.graph-tools { align-items: flex-start; }.legend, .trend-filters { justify-content: flex-start; } .workspace-head { flex-direction: column; align-items: flex-start; } .head-actions { width: 100%; flex-wrap: wrap; } .matrix-body { grid-template-columns: 1fr; } .ai-insight { position: static; } }
@media (max-width: 640px) { .control { flex: 1; } }

.demand-matrix { margin-top: 20px; }
.matrix-section { min-width: 0; padding: 16px; background: #fbfcfd; border: 1px solid #e6edf3; border-radius: 14px; }
.matrix-section + .matrix-section { margin-top: 18px; }
.matrix-actions { display: flex; gap: 6px; }
.matrix-wrap { max-height: 420px; }
.matrix-section:fullscreen { width: 100vw; height: 100vh; box-sizing: border-box; margin: 0; padding: 20px; overflow: auto; background: #fff; }
.matrix-section:fullscreen .matrix-wrap { max-height: calc(100vh - 130px); }
.demand-matrix-wrap table { min-width: 680px; }
.demand-matrix-wrap th:first-child, .demand-matrix-wrap td:first-child { width: 32%; }
.demand-matrix-wrap tbody tr { cursor: default; }
.demand-value { display: inline-block; min-width: 56px; padding: 5px 10px; color: #3c536a; background: #f3f7fa; border-radius: 7px; font-weight: 600; font-size: 12px; }
.demand-value.current { color: #0e7185; background: #e5f3f6; }
.ability-tag.unknown { color: #99a6b4; background: #f7f8fa; border: 1px dashed #d5dce4; }
.change-tag { display: inline-flex; align-items: center; gap: 3px; min-width: 64px; padding: 5px 10px; border-radius: 999px; font-weight: 700; font-size: 12px; }
.change-tag::before { content: ''; width: 6px; height: 6px; border-radius: 50%; }
.change-up-big { color: #cc3939; background: #ffecec; }
.change-up-big::before { background: #ef5b5b; }
.change-up-mid { color: #c0581d; background: #fff2e6; }
.change-up-mid::before { background: #f08a40; }
.change-up-small { color: #1a8258; background: #e6f7ee; }
.change-up-small::before { background: #2fa66d; }
.change-down-small { color: #7a8a99; background: #f1f4f7; }
.change-down-small::before { background: #9aa8b6; }
.change-down-mid { color: #546a80; background: #eef2f6; }
.change-down-mid::before { background: #6b7d90; }
.change-down-big { color: #3e4f60; background: #e6ebf0; }
.change-down-big::before { background: #566778; }
.intensity-tag { display: inline-block; min-width: 52px; padding: 5px 10px; border-radius: 7px; font-weight: 700; font-size: 12px; font-family: "SF Mono", Consolas, monospace; }
.intensity-strong-up { color: #c63232; background: linear-gradient(135deg, #fff1f1 0%, #ffe2e2 100%); }
.intensity-mid-up { color: #d15d22; background: linear-gradient(135deg, #fff6ee 0%, #ffe9d6 100%); }
.intensity-weak-up { color: #1d7a53; background: linear-gradient(135deg, #ecfaf3 0%, #d6f3e3 100%); }
.intensity-mid-down { color: #64778c; background: linear-gradient(135deg, #f3f6f9 0%, #e6ecf1 100%); }
.intensity-strong-down { color: #45566a; background: linear-gradient(135deg, #eef2f6 0%, #dde4eb 100%); }
.demand-judge { display: inline-flex; align-items: center; gap: 5px; padding: 5px 12px; border-radius: 999px; font-weight: 700; font-size: 11.5px; white-space: nowrap; }
.demand-judge::before { content: ''; width: 6px; height: 6px; border-radius: 50%; }
.dj-boom { color: #b92e2e; background: #ffecec; }
.dj-boom::before { background: #ef5b5b; box-shadow: 0 0 0 3px rgba(239,91,91,.15); }
.dj-fast { color: #c55420; background: #fff1e6; }
.dj-fast::before { background: #f0833d; }
.dj-steady { color: #2e69c9; background: #eaf1ff; }
.dj-steady::before { background: #4c83f3; }
.dj-stable { color: #1e8159; background: #e7f7ee; }
.dj-stable::before { background: #2fa66d; }
.dj-slow { color: #1a7f88; background: #e5f5f7; }
.dj-slow::before { background: #2499a1; }
.dj-sharp-down { color: #445467; background: #e7ecf1; }
.dj-sharp-down::before { background: #5a6c80; }
.dj-continue-down { color: #58687a; background: #eef2f6; }
.dj-continue-down::before { background: #6c7f91; }
.dj-weak { color: #6c7c8d; background: #f1f4f7; }
.dj-weak::before { background: #8393a3; }
</style>
