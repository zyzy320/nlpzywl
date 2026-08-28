<template>
  <article ref="cardRef" class="evolution-workspace">
    <header class="workspace-head">
      <div class="job-title">
        <span class="job-icon">{{ jobMark }}</span>
        <div>
          <h2>{{ localJob.name }}能力演化 <span v-if="localJob.isDemo" class="demo-badge">演示样例</span></h2>
          <p>{{ localJob.isDemo ? '演示样本' : '历年总样本' }} {{ localJob.sampleCount }} 条 · 更新于 {{ localJob.updatedAt }} <strong>需求趋势 {{ localJob.trend }}</strong><span v-if="confidenceLabel" class="confidence-badge">{{ confidenceLabel }}</span><em v-if="lowSampleWarning">样本量较少，谨慎解读</em></p>
          <small class="timeline-note">时间轴：2024 → 2025 → 2026上半年 → 2026下半年；按招聘样本时间聚合</small>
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
                <span><i class="keep"></i>基线阶段</span>
                <span><i class="job-upgrade"></i>需求上升 / 恢复</span>
                <span><i class="job-removed"></i>需求下降</span>
                <span class="heat-legend"><i class="fas fa-arrow-up"></i>节点越高，岗位能力要求越高</span>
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

        <div v-if="unavailableStageLabels.length" class="graph-data-note"><i class="fas fa-circle-info"></i> {{ unavailableStageLabels.join('、') }}暂无招聘样本，系统跳过空档并连接前后有效阶段</div>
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
          <svg class="evolution-svg job-evolution-svg" viewBox="0 0 1080 420" role="img" :aria-label="`${localJob.name}岗位演化图谱`">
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
              <line v-for="x in [270, 540, 810]" :key="x" :x1="x" y1="58" :x2="x" y2="398" stroke="#e5ebf3" stroke-width="1" stroke-dasharray="5 7" />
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
                <rect :x="index * 270 + 70" y="12" width="130" height="34" rx="17" />
                <text :x="index * 270 + 135" y="34" text-anchor="middle">{{ stage }}</text>
              </g>
            </g>

            <g class="edge-layer job-edge-layer">
              <g
                v-for="(edge, index) in jobEdges"
                :key="index"
                :class="[
                  edge.typeClass,
                  {
                    'stage-future': currentStage !== null && edge.toStage > currentStage,
                    'stage-current': currentStage !== null && edge.toStage === currentStage,
                    'stage-past': currentStage !== null && edge.toStage < currentStage,
                    muted: edge.muted,
                  }
                ]"
              >
                <path :d="edge.path" :marker-end="`url(#${edge.marker})`" />
              </g>
            </g>

            <g
              v-for="item in jobPathNodes"
              :key="`${item.stage}-${item.rawName || item.title}`"
              class="job-node"
              :class="[
                item.typeClass,
                {
                  'stage-future': currentStage !== null && item.stageIndex > currentStage,
                  'stage-current': currentStage !== null && item.stageIndex === currentStage,
                  'stage-past': currentStage !== null && item.stageIndex < currentStage,
                  muted: item.muted,
                }
              ]"
              :transform="`translate(${item.x - 110}, ${item.y - 63})`"
            >
              <foreignObject width="220" height="126" rx="16">
                <div :class="['job-graph-card', item.typeClass]" xmlns="http://www.w3.org/1999/xhtml">
                  <span v-if="item.badge" class="job-graph-badge">{{ item.badge }}</span>
                  <span v-if="item.type === 'future' || item.type === 'new'" class="job-graph-demand">
                    {{ item.type === 'new' ? '需求下降' : (item.status === '需求恢复' ? '需求恢复' : '需求上升') }}
                  </span>
                  <strong class="job-graph-title">{{ item.rawName || item.title }}</strong>
                  <small class="job-graph-standard-name">标准岗位：{{ localJob.name }}</small>
                </div>
              </foreignObject>
            </g>
          </svg>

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
          <h4><i class="fas fa-wand-magic-sparkles"></i> 智能演化洞察</h4>
            <ul><li v-for="item in insightItems" :key="item">{{ item }}</li></ul>
            </section>
          </div>
        </section>

      </aside>
    </div>

    <el-drawer v-model="detailVisible" :append-to-body="true" size="500px">
      <template #header>
        <div class="drawer-header"><span :class="`status-${selectedRow?.status}`">{{ statusMap[selectedRow?.status]?.label || '技能详情' }}</span><h2>{{ selectedNode?.label || selectedRow?.name }}</h2><p>{{ localJob.name }} · {{ selectedNode ? stages[selectedNode.stage] : '全阶段' }}</p></div>
      </template>
      <div v-if="selectedRow" class="detail-content">
        <section class="detail-summary"><div><small>技能等级</small><strong>{{ abilityLabel(selectedRow, selectedNode?.stage ?? 2) }}</strong></div><div><small>首次出现</small><strong>{{ selectedRow.firstSeen }}</strong></div><div><small>变化类型</small><strong :class="`judge-${selectedRow.status}`">{{ judgement(selectedRow) }}</strong></div></section>
        <section class="detail-section"><h3><i class="fas fa-code-branch"></i> 技能继承关系</h3><div class="relation-flow"><span>{{ selectedRow.previous }}</span><i class="fas fa-arrow-right"></i><strong>{{ selectedNode?.label || selectedRow.name }}</strong><i class="fas fa-arrow-right"></i><span>{{ selectedRow.next }}</span></div></section>
        <section class="detail-section"><h3><i class="fas fa-lightbulb"></i> 变化原因</h3><p>{{ selectedRow.reason }}</p></section>
        <section class="detail-section"><h3><i class="fas fa-file-lines"></i> 典型岗位说明</h3><blockquote>{{ selectedRow.jd }}</blockquote></section>
        <section class="detail-section"><h3><i class="fas fa-arrow-trend-up"></i> 市场需求趋势</h3><div class="mini-trend"><i v-for="height in [24,31,29,40,48,54,67,78]" :key="height" :style="{ height: `${height}%` }"></i></div><strong class="trend-value">{{ selectedRow.trend }}</strong></section>
        <section class="detail-section"><h3><i class="fas fa-brain"></i> 智能判断依据</h3><p>{{ selectedRow.evidence }}</p></section>
      </div>
    </el-drawer>

  </article>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import * as XLSX from 'xlsx';
import SkillEvolutionGraph from './SkillEvolutionGraph.vue';
import { buildJobEvolutionModel } from '../evolutionAdapter';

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
const fullscreenTarget = ref('');
const selectedSkillIndex = ref(null);
const selectedNode = ref(null);
const detailVisible = ref(false);
const rowRefs = new Map();
const lowSampleWarning = computed(() => {
  const confidence = String(localJob.value.evolutionConfidence || '').trim();
  const scope = String(localJob.value.evolutionScope || '').trim();
  if (confidence || scope) return confidence === '低' || scope === '参考';
  const sampleCount = Number.parseInt(String(localJob.value.sampleCount || '').replace(/,/g, ''), 10);
  return Number.isFinite(sampleCount) && sampleCount > 0 && sampleCount < 10;
});

const confidenceLabel = computed(() => {
  const confidence = String(localJob.value.evolutionConfidence || '').trim();
  const scope = String(localJob.value.evolutionScope || '').trim();
  if (!confidence && !scope) return '';
  return `置信度${confidence || '未标注'}${scope ? ` · ${scope}` : ''}`;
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
  { key: 'all', label: '全部阶段', className: '' },
  { key: 'base', label: '基线阶段', className: 'base-filter' },
  { key: 'future', label: '需求上升 / 恢复', className: 'fusion-filter' },
  { key: 'new', label: '需求下降', className: 'emerging-job' },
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
const jobEvolutionModel = computed(() => buildJobEvolutionModel(
  localJob.value,
  localJob.value.yearOverview,
  localJob.value.skillDetails || localJob.value.rows,
));
const jobPath = computed(() => jobEvolutionModel.value.stageStats.map((stage, index, stageStats) => {
  const status = String(stage.status || '');
  const available = Boolean(stage.valid);
  const sampleCount = Number(stage.sampleCount) || 0;
  const type = sampleCount <= 0
    ? 'unavailable'
    : !available || status === '样本不足'
      ? 'insufficient'
    : status === '需求下降' ? 'new'
      : status === '需求上升' || status === '需求恢复' ? 'future' : 'base';
  const compare = stage.compareStage && stage.compareSampleCount != null
    ? (stage.changeCount > 0 ? `较${stage.compareStage}需求上升`
      : stage.changeCount < 0 ? `较${stage.compareStage}需求下降` : `较${stage.compareStage}需求稳定`)
    : '作为该岗位首个有效阶段';
  const description = !available
    ? `${stage.stage}暂无该岗位招聘样本，不参与岗位演变判断。`
    : status === '样本不足'
      ? `${stage.stage}样本不足，仅作阶段展示。`
      : `${stage.stage}${compare}。`;
  return {
    ...stage,
    title: `${localJob.value.name}（${stage.stage}）`,
    rawName: stage.representativeRawName || '',
    description,
    badge: index === 0 ? '起始阶段' : (index === stageStats.length - 1 ? '最新阶段' : status),
    type,
    available,
  };
}));
const jobTypeMeta = {
  base: { typeClass: 'job-base', typeLabel: '基线阶段', iconClass: 'fas fa-building', marker: 'job-arrow-marker' },
  future: { typeClass: 'job-future', typeLabel: '需求上升', iconClass: 'fas fa-arrow-trend-up', marker: 'job-arrow-marker-future' },
  new: { typeClass: 'job-new', typeLabel: '需求下降', iconClass: 'fas fa-arrow-trend-down', marker: 'job-arrow-marker-new' },
  insufficient: { typeClass: 'job-unavailable', typeLabel: '样本不足', iconClass: 'fas fa-triangle-exclamation', marker: 'job-arrow-marker' },
  unavailable: { typeClass: 'job-unavailable', typeLabel: '无招聘数据', iconClass: 'fas fa-circle-minus', marker: 'job-arrow-marker' },
};
const jobPathNodes = computed(() => {
  const visibleStages = jobPath.value
    .map((item, stageIndex) => ({ ...item, stageIndex }))
    .filter((item) => Number(item.sampleCount) > 0);
  const topY = 165;
  const bottomY = 300;

  return visibleStages.map((item, visibleIndex) => {
    const capabilityScore = Number(item.capabilityScore);
    const hasCapabilityScore = Number.isFinite(capabilityScore);
    const capabilityRatio = hasCapabilityScore ? Math.max(0, Math.min(100, capabilityScore)) / 100 : 0;
    const x = item.stageIndex * 270 + 135;
    const y = bottomY - capabilityRatio * (bottomY - topY);
    const meta = jobTypeMeta[item.type] || jobTypeMeta.future;
    const muted = jobTypeFilter.value !== 'all' && item.type !== jobTypeFilter.value;
    return {
      ...item,
      ...meta,
      badge: visibleIndex === 0 ? '起始阶段' : (visibleIndex === visibleStages.length - 1 ? '最新阶段' : ''),
      x,
      y,
      visibleIndex,
      muted,
    };
  });
});
const jobEdges = computed(() => {
  const nodes = jobPathNodes.value;
  return jobEvolutionModel.value.transitions.map((transition) => {
    const fromIndex = shortStages.value.findIndex((stage) => String(stage) === String(transition.fromStage));
    const toIndex = shortStages.value.findIndex((stage) => String(stage) === String(transition.toStage));
    if (fromIndex < 0 || toIndex < 0) return null;
    const from = nodes.find((node) => node.stageIndex === fromIndex);
    const to = nodes.find((node) => node.stageIndex === toIndex);
    if (!from || !to) return null;
    const x1 = from.x + 110;
    const x2 = to.x - 110;
    const y1 = from.y;
    const y2 = to.y;
    const bend = Math.max(34, (x2 - x1) * 0.38);
    const nextMeta = jobTypeMeta[to.type] || jobTypeMeta.future;
    return {
      fromStage: fromIndex,
      toStage: toIndex,
      typeClass: nextMeta.typeClass,
      marker: nextMeta.marker,
      path: `M ${x1} ${y1} C ${x1 + bend} ${y1}, ${x2 - bend} ${y2}, ${x2} ${y2}`,
      muted: from.muted || to.muted,
    };
  }).filter(Boolean);
});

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
.legend .heat-legend { color: #547086; font-weight: 600; }
.legend .heat-legend i { width: auto; height: auto; color: #0e7185; background: transparent; border-radius: 0; font-size: 11px; }
.legend .job-upgrade { background: #ef6a6a; }
.legend .job-removed { background: #9ba8b5; }
.trend-filters { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 6px; }.trend-filters button { padding: 5px 11px; color: #657a8f; background: #fff; border: 1px solid #dde6ed; border-radius: 999px; font-size: 12px; font-weight: 700; cursor: pointer; }.trend-filters button.active { color: #fff; background: #50677e; border-color: #50677e; }.trend-filters .emerging.active { background: #e86868; border-color: #e86868; }.trend-filters .upgrade-filter.active { background: #5a87ea; border-color: #5a87ea; }.trend-filters .decline.active { background: #8897a6; border-color: #8897a6; }
.evolution-controls { display: flex; align-items: center; gap: 8px; }.evolution-controls button { height: 32px; color: #546b80; background: #fff; border: 1px solid #dce6ed; border-radius: 7px; cursor: pointer; font-size: 12px; }.evolution-controls button:disabled { opacity: .4; cursor: not-allowed; }.stage-arrow { width: 32px; }.play-button { min-width: 100px; color: #fff !important; background: #0e7185 !important; border-color: #0e7185 !important; font-size: 12px; font-weight: 700; }.play-button.playing { background: #d96c41 !important; border-color: #d96c41 !important; }.play-button i { margin-right: 5px; }.evolution-controls span { min-width: 110px; padding-left: 4px; color: #6f8295; font-size: 12px; font-weight: 600; }
.graph-area :deep(.skill-graph) { min-height: 540px; max-height: 720px; overflow: auto; }.graph-area :deep(.evolution-svg) { min-height: 520px; }.graph-area :deep(.graph-footnote) { display: none; }
.graph-data-note { margin: 0 0 8px; padding: 8px 12px; color: #846027; background: #fff7e9; border: 1px solid #f3dfbb; border-radius: 8px; font-size: 11px; }
.graph-footer { position: absolute; right: 16px; bottom: 12px; left: 16px; display: flex; align-items: center; justify-content: space-between; }.graph-footer > div { display: flex; gap: 8px; }.graph-footer button { padding: 7px 11px; color: #607488; background: #fff; border: 1px solid #dce4ec; border-radius: 7px; font-size: 12px; cursor: pointer; }.graph-footer button i { margin-right: 5px; }.graph-footer button.active { color: #0e7185; background: #eaf6f8; border-color: #acd4dc; }.graph-footer button.danger { color: #d65353; }.graph-footer button:disabled { color: #b8c0c9; cursor: not-allowed; }
.job-evolution-view { position: relative; padding: 6px 0 10px; overflow-x: hidden; overflow-y: visible; }
.job-evolution-svg { display: block; width: 100%; height: auto; min-height: 420px; }
.job-stage-title rect { fill: #f1f6fc; transition: fill .22s, transform .22s; transform-box: fill-box; transform-origin: center; }
.job-stage-title text { fill: #40546c; font-size: 13px; font-weight: 700; transition: fill .22s; }
.job-stage-title:hover rect { fill: #e4eef4; }
.job-stage-title.past rect { fill: #e8f4ef; }
.job-stage-title.past text { fill: #378164; }
.job-stage-title.current rect { fill: #0e7185; transform: translateY(-2px); }
.job-stage-title.current text { fill: #fff; }
.job-stage-title.unavailable rect { fill: #f7f8fa; stroke: #d7dee7; stroke-dasharray: 4 3; }
.job-stage-title.unavailable text { fill: #9aa6b3; }
.job-edge-layer path { fill: none; stroke-width: 2.4; stroke-linecap: round; transition: opacity .28s, stroke .2s, stroke-width .2s; }
.job-edge-layer g.job-base > path { stroke: #7f9dbb; }
.job-edge-layer g.job-future > path { stroke: #5f8ff2; }
.job-edge-layer g.job-new > path { stroke: #ef7676; }
.job-edge-layer g.job-unavailable > path { stroke: #b8c4d0; }
.job-edge-layer g.muted > path { opacity: .38; stroke-dasharray: 6 6; }
.job-edge-layer g.stage-future { opacity: .14; }
.job-edge-layer g.stage-past { opacity: .42; }
.job-edge-layer g.stage-current > path { opacity: .95; stroke-width: 3.2; stroke-dasharray: 9 8; animation: link-flow 1.1s linear infinite; }
@keyframes link-flow { to { stroke-dashoffset: -34; } }
.job-node { transition: opacity .3s, filter .3s; transform-box: fill-box; }
.job-graph-card { position: relative; width: 100%; height: 100%; box-sizing: border-box; padding: 11px 12px 9px; overflow: visible; background: linear-gradient(180deg,#fff 0%,#fbfdff 100%); border: 1.5px solid #dbe5ed; border-radius: 13px; box-shadow: 0 6px 18px rgba(42,70,96,.09); display: flex; flex-direction: column; gap: 4px; font-family: "Microsoft YaHei", sans-serif; }
.job-graph-badge { align-self: flex-start; display: inline-block; padding: 3px 9px; color: #65788a; background: #eef3f7; border-radius: 999px; font-size: 10px; font-weight: 700; line-height: 1.4; }
.job-graph-demand { align-self: flex-start; display: inline-block; padding: 3px 9px; color: #65788a; background: #eef3f7; border-radius: 999px; font-size: 10px; font-weight: 700; line-height: 1.4; }
.job-graph-title { display: block; min-height: 34px; overflow: visible; color: #263f57; font-size: 13px; font-weight: 800; line-height: 1.3; margin: 0; overflow-wrap: anywhere; word-break: break-word; }
.job-graph-standard-name { display: block; overflow: visible; color: #8292a2; font-size: 10px; line-height: 1.35; overflow-wrap: anywhere; word-break: break-word; white-space: normal; }
.job-node.job-base .job-graph-card { border-color: #cddae8; background: #fbfdff; }
.job-node.job-base .job-graph-badge { color: #596f88; background: #eef3f8; }
.job-node.job-base .job-graph-footer i { color: #6a829a; }
.job-node.job-base .job-graph-footer span { color: #596f88; }
.job-node.job-future .job-graph-card { border-color: #93b4ff; background: linear-gradient(180deg, #fbfdff 0%, #f5f9ff 100%); box-shadow: 0 6px 22px rgba(90,135,234,.12); }
.job-node.job-future .job-graph-badge { color: #366bd1; background: #edf3ff; }
.job-node.job-future .job-graph-demand { color: #366bd1; background: #edf3ff; }
.job-node.job-future .job-graph-title { color: #1e4fa6; }
.job-node.job-future .job-graph-footer i { color: #5a87ea; }
.job-node.job-future .job-graph-footer span { color: #366bd1; }
.job-node.job-new .job-graph-card { border-color: #ffaaa9; background: linear-gradient(180deg, #fffafa 0%, #fff5f5 100%); box-shadow: 0 6px 22px rgba(239,106,106,.14); }
.job-node.job-new .job-graph-badge { color: #c74949; background: #fff0f0; }
.job-node.job-new .job-graph-demand { color: #c74949; background: #fff0f0; }
.job-node.job-new .job-graph-title { color: #a63434; }
.job-node.job-new .job-graph-footer i { color: #ef6a6a; }
.job-node.job-new .job-graph-footer span { color: #c74949; }
.job-node.job-unavailable .job-graph-card { border-style: dashed; border-color: #cfd8e2; background: #f7f9fb; box-shadow: none; }
.job-node.job-unavailable .job-graph-badge { color: #7f8d9b; background: #e9edf2; }
.job-node.job-unavailable .job-graph-title, .job-node.job-unavailable .job-graph-footer span { color: #8794a1; }
.job-node.stage-future { opacity: .2; filter: grayscale(.4); }
.job-node.stage-past { opacity: .78; }
.job-node.stage-current { opacity: 1; filter: none; }
.job-node.stage-current .job-graph-card { transform: scale(1.03); box-shadow: 0 10px 28px rgba(40,65,90,.14); }
.job-node.muted { opacity: .22; filter: grayscale(.7); }
.job-evolution-controls { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px; margin: 16px 8px 0; padding: 0 4px; }
.job-evolution-controls .job-type-filters { justify-content: flex-start; }
.job-type-filters .base-filter.active { background: #596f88; border-color: #596f88; }
.job-type-filters .fusion-filter.active { background: #5a87ea; border-color: #5a87ea; }
.job-type-filters .emerging-job.active { background: #ef6a6a; border-color: #ef6a6a; }
@media (max-width: 1200px) { .job-evolution-view { overflow-x: hidden; } }
.matrix-side { min-width: 0; padding: 20px; background: #fbfcfd; }.matrix-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; }.matrix-heading span { color: #91a0b0; font-size: 11px; letter-spacing: .08em; text-transform: uppercase; }.matrix-heading h3 { margin: 4px 0 0; color: #233a52; font-size: 15px; font-weight: 700; letter-spacing: .01em; }.matrix-heading button { width: 34px; height: 34px; color: #64778c; background: #fff; border: 1px solid #e2e9f0; border-radius: 8px; cursor: pointer; transition: all .18s; }.matrix-heading button:hover { color: #0e7185; border-color: #b5d4dc; background: #f4fbfc; }.matrix-body { display: grid; grid-template-columns: minmax(0, 1fr) 300px; gap: 16px; align-items: start; }.matrix-wrap { overflow: auto; background: #fff; border: 1px solid #e6edf3; border-radius: 14px; scrollbar-width: thin; box-shadow: 0 1px 2px rgba(52,82,110,.03); }table { width: 100%; min-width: 760px; border-spacing: 0; border-collapse: separate; font-size: 13px; table-layout: fixed; }th, td { padding: 14px 10px; background: #fff; border-bottom: 1px solid #f0f4f8; text-align: center; vertical-align: middle; }th { position: sticky; z-index: 2; top: 0; color: #546a80; background: #f6f9fc; font-weight: 700; font-size: 13px; padding-top: 15px; padding-bottom: 15px; border-bottom: 1px solid #e6edf3; }th:first-child, td:first-child { position: sticky; z-index: 1; left: 0; width: 28%; padding-left: 20px; padding-right: 14px; text-align: left; }th:first-child { z-index: 3; background: #f6f9fc; }tbody tr:last-child td { border-bottom: none; }td:first-child { background: #fff; box-shadow: 2px 0 0 -1px #f0f4f8; }.matrix-skill { display: block; overflow: hidden; color: #304860; font-weight: 600; font-size: 13px; text-overflow: ellipsis; white-space: nowrap; }tbody tr { cursor: pointer; transition: background .15s; }tbody tr:hover td { background: #f8fbfe; }tbody tr:hover td:first-child { background: #f8fbfe; }tbody tr.highlighted td { background: #eef8fb; }tbody tr.highlighted td:first-child { background: #eef8fb; }.stage-current { background: #f6fcff !important; }.stage-current::after { content: none; }.stage-future { opacity: .55; filter: saturate(.85); }.ability-tag { display: inline-flex; align-items: center; justify-content: center; min-width: 56px; height: 30px; padding: 0 12px; border-radius: 8px; font-weight: 600; font-size: 12px; letter-spacing: .02em; transition: transform .12s; }.ability-tag:hover { transform: translateY(-1px); }.ability-tag.none { color: #8d99a5; background: #f4f6f9; }.ability-tag.basic { color: #b07a1e; background: #fff6e5; box-shadow: inset 0 0 0 1px rgba(176,122,30,.1); }.ability-tag.know { color: #3469cf; background: #eef3ff; box-shadow: inset 0 0 0 1px rgba(52,105,207,.1); }.ability-tag.skilled { color: #1f865e; background: #e8f7ef; box-shadow: inset 0 0 0 1px rgba(31,134,94,.1); }.ability-tag.master { color: #1d7a53; background: #dff5e9; box-shadow: inset 0 0 0 1px rgba(29,122,83,.12); }.judge { display: inline-flex; align-items: center; gap: 5px; font-weight: 700; white-space: nowrap; font-size: 12px; padding: 5px 10px; border-radius: 999px; letter-spacing: .02em; }.judge::before { content: ''; width: 6px; height: 6px; border-radius: 50%; }.judge-retained { color: #248a59; background: #eafaf1; }.judge-retained::before { background: #2fa66d; }.judge-upgraded { color: #3c6fd6; background: #eef3ff; }.judge-upgraded::before { background: #4c83f3; }.judge-added { color: #cc4a4a; background: #ffefef; }.judge-added::before { background: #ef6a6a; }.judge-removed { color: #7b8a99; background: #f1f4f7; }.judge-removed::before { background: #9ba8b5; }
.ai-insight { margin: 0; padding: 16px 15px; background: #f4fbfc; border: 1px solid #dcecf0; border-radius: 14px; position: sticky; top: 0; }.ai-insight h4 { margin: 0 0 10px; padding-bottom: 10px; color: #29485d; font-size: 13px; font-weight: 700; border-bottom: 1px dashed #c9e1e6; display: flex; align-items: center; gap: 6px; }.ai-insight h4 i { margin-right: 2px; color: #4c83f3; }.ai-insight ul { margin: 0; padding: 0; list-style: none; color: #566a7d; font-size: 12px; line-height: 1.8; }.ai-insight li { position: relative; padding: 6px 0 6px 18px; border-bottom: 1px solid #eaf3f5; }.ai-insight li:last-child { border-bottom: none; }.ai-insight li::before { content: ''; position: absolute; left: 0; top: 13px; width: 7px; height: 7px; background: #5aa5ff; border-radius: 50%; box-shadow: 0 0 0 3px rgba(90,165,255,.15); }
.drawer-header span { display: inline-block; padding: 5px 10px; color: #fff; border-radius: 5px; font-size: 11px; }.drawer-header .status-retained { background: #2fa66d; }.drawer-header .status-upgraded { background: #4c83f3; }.drawer-header .status-added { background: #ef6a6a; }.drawer-header .status-removed { background: #9ba8b5; }.drawer-header h2 { margin: 10px 0 4px; color: #21354d; font-size: 22px; }.drawer-header p { margin: 0; color: #8a97a8; font-size: 13px; }.detail-content { color: #526479; }.detail-summary { display: grid; grid-template-columns: repeat(3,1fr); gap: 9px; padding: 12px; background: #f4f8fc; border-radius: 10px; }.detail-summary div { display: flex; flex-direction: column; gap: 5px; }.detail-summary small { color: #909dad; font-size: 12px; }.detail-summary strong { color: #2e435a; font-size: 13px; }.detail-section { padding: 16px 0; border-bottom: 1px solid #edf1f5; }.detail-section h3 { margin: 0 0 9px; color: #2b4058; font-size: 13px; }.detail-section h3 i { width: 20px; color: #4c83f3; }.detail-section p { margin: 0; font-size: 12px; line-height: 1.8; }.relation-flow { display: flex; align-items: center; gap: 7px; padding: 10px; overflow: hidden; background: #f8fafc; border-radius: 8px; font-size: 12px; }.relation-flow span, .relation-flow strong { padding: 6px 9px; overflow: hidden; background: #fff; border: 1px solid #dfe6ef; border-radius: 5px; text-overflow: ellipsis; white-space: nowrap; }.relation-flow strong { color: #4c83f3; border-color: #bcd3ff; }.detail-section blockquote { margin: 0; padding: 11px; background: #f7f9fc; border-left: 3px solid #4c83f3; border-radius: 0 7px 7px 0; font-size: 12px; line-height: 1.7; }.mini-trend { display: flex; align-items: flex-end; gap: 5px; height: 55px; margin-bottom: 7px; }.mini-trend i { flex: 1; min-height: 10px; background: linear-gradient(#6aa9ee,#4c83f3); border-radius: 3px 3px 0 0; }.trend-value { color: #2fa66d; font-size: 12px; }
@media (max-width: 1100px) { .graph-toolbar { flex-direction: column; }.graph-tools { align-items: flex-start; }.legend, .trend-filters { justify-content: flex-start; } .workspace-head { flex-direction: column; align-items: flex-start; } .head-actions { width: 100%; flex-wrap: wrap; } .matrix-body { grid-template-columns: 1fr; } .ai-insight { position: static; } }
@media (max-width: 640px) { .control { flex: 1; } }

.matrix-section { min-width: 0; padding: 16px; background: #fbfcfd; border: 1px solid #e6edf3; border-radius: 14px; }
.matrix-section + .matrix-section { margin-top: 18px; }
.matrix-actions { display: flex; gap: 6px; }
.matrix-wrap { max-height: 420px; }
.matrix-section:fullscreen { width: 100vw; height: 100vh; box-sizing: border-box; margin: 0; padding: 20px; overflow: auto; background: #fff; }
.matrix-section:fullscreen .matrix-wrap { max-height: calc(100vh - 130px); }
.ability-tag.unknown { color: #99a6b4; background: #f7f8fa; border: 1px dashed #d5dce4; }
</style>
