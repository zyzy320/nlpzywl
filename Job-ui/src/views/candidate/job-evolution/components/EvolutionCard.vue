<template>
  <article ref="cardRef" class="evolution-workspace">
    <header class="workspace-head">
      <div class="job-title">
        <span class="job-icon">{{ jobMark }}</span>
        <div>
          <h2>{{ localJob.name }}能力演化</h2>
          <p>样本 {{ localJob.sampleCount }} 条 · 更新于 {{ localJob.updatedAt }} <strong>需求趋势 {{ localJob.trend }}</strong></p>
        </div>
      </div>
      <div class="mode-switch">
        <button type="button" :class="{ active: viewMode === 'job' }" @click="setViewMode('job')">岗位演变</button>
        <button type="button" :class="{ active: viewMode === 'skill' }" @click="setViewMode('skill')">技能演变</button>
      </div>
    </header>

    <div class="workspace-content">
      <section class="graph-area">
        <div class="graph-toolbar">
          <strong>{{ viewMode === 'skill' ? '技能演变图谱' : '岗位演变路径' }}</strong>
          <div class="graph-tools">
            <div class="legend">
              <span><i class="keep"></i>保留</span>
              <span><i class="upgrade"></i>能力提升 / 技能升级</span>
              <span><i class="added"></i>新增</span>
              <span><i class="removed"></i>弱化 / 淘汰</span>
            </div>
            <div v-if="viewMode === 'skill'" class="trend-filters">
              <button v-for="item in filters" :key="item.key" type="button" :class="[item.className, { active: statusFilter === item.key }]" @click="statusFilter = item.key">{{ item.label }}</button>
            </div>
            <div v-if="viewMode === 'skill'" class="evolution-controls">
              <button class="stage-arrow" type="button" title="上一阶段" :disabled="currentStage === 0" @click="stepStage(-1)"><i class="fas fa-chevron-left"></i></button>
              <button class="play-button" :class="{ playing }" type="button" @click="togglePlay"><i :class="playing ? 'fas fa-pause' : 'fas fa-play'"></i>{{ playing ? '暂停' : '自动演化' }}</button>
              <button class="stage-arrow" type="button" title="下一阶段" :disabled="currentStage === stages.length - 1" @click="stepStage(1)"><i class="fas fa-chevron-right"></i></button>
              <span>当前：{{ currentStage === null ? '全阶段' : stages[currentStage] }}</span>
            </div>
          </div>
        </div>

        <SkillEvolutionGraph
          v-if="viewMode === 'skill'"
          :job-name="localJob.name"
          :nodes="localJob.nodes"
          :edges="localJob.edges"
          :stages="stages"
          :status-map="statusMap"
          :selected-skill-index="selectedSkillIndex"
          :edit-mode="editMode"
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
          <div class="job-years"><span v-for="stage in stages" :key="stage">{{ stage }}</span></div>
          <div class="job-flow">
            <div v-for="(item, index) in jobPath" :key="item.title" class="job-step" :class="item.type">
              <div class="job-card">
                <span>{{ item.badge }}</span>
                <strong>{{ item.title }}</strong>
                <p>{{ item.description }}</p>
              </div>
              <i v-if="index < jobPath.length - 1" class="fas fa-arrow-right"></i>
            </div>
          </div>
          <div class="job-note"><i class="fas fa-circle-info"></i><p><strong>如何理解两种视图？</strong><span>岗位演变回答“这个岗位未来会变成什么”；技能演变回答“岗位对某项能力的要求如何升级”。两者共享同一时间轴和招聘数据。</span></p></div>
        </div>

        <footer class="graph-footer">
          <div>
            <button type="button" :class="{ active: editMode }" @click="toggleEdit"><i class="fas fa-diagram-project"></i>{{ editMode ? '完成关系编辑' : '编辑技能关系' }}</button>
            <button v-if="editMode" type="button" @click="addNodeVisible = true"><i class="fas fa-plus"></i>新增节点</button>
            <button v-if="editMode" class="danger" type="button" :disabled="!selectedNode" @click="deleteSelectedNode"><i class="fas fa-trash-can"></i>删除节点</button>
          </div>
          <button type="button" @click="toggleFullscreen"><i :class="isFullscreen ? 'fas fa-compress' : 'fas fa-expand'"></i>{{ isFullscreen ? '退出全屏' : '全屏查看' }}</button>
        </footer>
      </section>

      <aside class="matrix-side">
        <div class="matrix-heading">
          <div><span>能力矩阵</span><h3>{{ localJob.name }}技能演变矩阵</h3></div>
          <button type="button" title="导出表格" @click="exportTable"><i class="fas fa-download"></i></button>
        </div>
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
                @dblclick="startRowEdit(rowIndex)"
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

    <el-dialog v-model="editRowVisible" title="编辑技能能力等级" width="520px" append-to-body>
      <div v-if="editingRow" class="edit-form">
        <label>能力项<input v-model="editingRow.name" type="text"></label>
        <div class="level-editor"><label v-for="(stage, index) in stages" :key="stage"><span>{{ stage }}</span><select v-model="editingRow.levels[index]"><option value="none">无</option><option value="general">一般</option><option value="core">核心</option></select></label></div>
        <label>变化判断<select v-model="editingRow.status"><option v-for="(item, key) in statusMap" :key="key" :value="key">{{ item.label }}</option></select></label>
      </div>
      <template #footer><button class="dialog-cancel" type="button" @click="editRowVisible = false">取消</button><button class="dialog-primary" type="button" @click="saveRowEdit">保存修改</button></template>
    </el-dialog>

    <el-dialog v-model="addNodeVisible" title="新增技能节点" width="500px" append-to-body>
      <div class="edit-form">
        <label>技能名称<input v-model.trim="newNode.name" type="text" placeholder="请输入技能名称"></label>
        <div class="two-columns"><label>时间阶段<select v-model.number="newNode.stage"><option v-for="(stage, index) in stages" :key="stage" :value="index">{{ stage }}</option></select></label><label>变化类型<select v-model="newNode.status"><option v-for="(item, key) in statusMap" :key="key" :value="key">{{ item.label }}</option></select></label></div>
        <label>关联能力项<select v-model="newNode.skillIndex"><option value="new">创建新的能力项</option><option v-for="(row, index) in localJob.rows" :key="row.id" :value="index">{{ row.name }}</option></select></label>
      </div>
      <template #footer><button class="dialog-cancel" type="button" @click="addNodeVisible = false">取消</button><button class="dialog-primary" type="button" @click="createNode">添加节点</button></template>
    </el-dialog>
  </article>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import * as XLSX from 'xlsx';
import SkillEvolutionGraph from './SkillEvolutionGraph.vue';

const props = defineProps({ job: { type: Object, required: true }, stages: { type: Array, required: true }, statusMap: { type: Object, required: true } });
defineEmits(['report']);

const localJob = ref(JSON.parse(JSON.stringify(props.job)));
const viewMode = ref('skill');
const statusFilter = ref('all');
const currentStage = ref(null);
const playing = ref(false);
const timer = ref(null);
const editMode = ref(false);
const cardRef = ref(null);
const isFullscreen = ref(false);
const selectedSkillIndex = ref(null);
const selectedNode = ref(null);
const detailVisible = ref(false);
const editRowVisible = ref(false);
const editingRow = ref(null);
const editingRowIndex = ref(-1);
const addNodeVisible = ref(false);
const rowRefs = new Map();
const newNode = reactive({ name: '', stage: 3, status: 'added', skillIndex: 'new' });

const filters = [
  { key: 'all', label: '全部变化', className: '' },
  { key: 'added', label: '新兴技能', className: 'emerging' },
  { key: 'upgraded', label: '能力升级', className: 'upgrade-filter' },
  { key: 'removed', label: '弱化 / 没落', className: 'decline' },
];
const shortStages = ['2024', '2025', '2026H1', '2026H2'];
const selectedRow = computed(() => selectedSkillIndex.value === null ? null : localJob.value.rows[selectedSkillIndex.value]);
const jobMark = computed(() => localJob.value.id === 'python' ? 'Py' : localJob.value.id === 'analyst' ? 'DA' : 'AI');
const insightItems = computed(() => localJob.value.rows.filter((row) => row.status !== 'retained').slice(0, 4).map((row) => `${row.name}：${row.reason}`));
const jobPath = computed(() => {
  const paths = {
    python: [
      { title: 'Python 开发工程师', description: '以 Web、数据处理与自动化脚本为核心，AI 技能多为加分项。', badge: '传统软件岗位', type: 'base' },
      { title: 'Python + AI 应用工程师', description: '开始要求模型 API、RAG、Prompt 等 AI 应用集成能力。', badge: '岗位融合', type: 'future' },
      { title: '大模型应用工程师', description: '岗位重心从调用模型转向构建可靠的大模型应用系统。', badge: '能力升级', type: 'future' },
      { title: 'AI Agent 工程师', description: '围绕 Agent、工具调用、上下文工程与评测形成独立岗位方向。', badge: '新兴岗位', type: 'new' },
    ],
    analyst: [
      { title: '数据分析师', description: '以 SQL、Excel、基础报表和业务取数为核心。', badge: '传统分析', type: 'base' },
      { title: 'BI 数据分析师', description: '可视化、指标体系和自动化分析成为主要工作方式。', badge: '工具升级', type: 'future' },
      { title: '数据产品分析师', description: '分析职责与数据产品、实验分析和指标治理融合。', badge: '岗位融合', type: 'future' },
      { title: '智能决策分析师', description: '通过分析 Agent 和预测模型直接支持业务决策。', badge: '新兴岗位', type: 'new' },
    ],
    llm: [
      { title: 'NLP 算法工程师', description: '以传统 NLP、特征工程和任务模型训练为核心。', badge: '算法岗位', type: 'base' },
      { title: '大模型算法工程师', description: '预训练、微调与分布式训练进入核心能力范围。', badge: '技术升级', type: 'future' },
      { title: '大模型平台工程师', description: '训练、推理、评测与模型服务形成平台化链路。', badge: '平台融合', type: 'future' },
      { title: '大模型治理工程师', description: '评测、安全、审计和成本治理形成专业岗位方向。', badge: '新兴岗位', type: 'new' },
    ],
  };
  return paths[localJob.value.id] || paths.python;
});

function judgement(row) {
  if (row.status === 'added' && row.levels.at(-1) === 'core') return '新增/强化';
  return { retained: '保留', upgraded: '升级', added: '新增', removed: '弱化' }[row.status] || '保留';
}

function abilityLabel(row, index) {
  const level = row.levels[index];
  if (level === 'none') return '无';
  if (level === 'general') return index <= 1 ? '了解' : '掌握';
  if (index === 3 && row.levels.slice(0, index).includes('core')) return '精通';
  return '熟练';
}

function abilityClass(row, index) {
  const label = abilityLabel(row, index);
  return { 无: 'none', 了解: 'basic', 掌握: 'know', 熟练: 'skilled', 精通: 'master' }[label];
}

function setViewMode(mode) { viewMode.value = mode; if (mode === 'job') stopPlay(); }
function setStage(index) { stopPlay(); currentStage.value = index; }
function stepStage(delta) {
  stopPlay();
  const base = currentStage.value === null ? (delta > 0 ? -1 : props.stages.length) : currentStage.value;
  currentStage.value = Math.max(0, Math.min(props.stages.length - 1, base + delta));
}

function stopPlay() {
  if (timer.value) window.clearInterval(timer.value);
  timer.value = null;
  playing.value = false;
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
function selectNode(node) { selectedNode.value = node; selectedSkillIndex.value = node.skillIndex; nextTick(() => rowRefs.get(node.skillIndex)?.scrollIntoView({ block: 'nearest', behavior: 'smooth' })); if (!editMode.value) detailVisible.value = true; }
function selectRow(index) { selectedSkillIndex.value = index; selectedNode.value = localJob.value.nodes.find((node) => node.skillIndex === index) || null; }
function handleRelationChange(event) { event.type === 'invalid' ? ElMessage.warning(event.message) : ElMessage.info(event.message); }
function toggleEdit() { if (viewMode.value !== 'skill') viewMode.value = 'skill'; editMode.value = !editMode.value; detailVisible.value = false; ElMessage.success(editMode.value ? '已进入关系编辑模式' : '图谱关系调整已保存'); }

function deleteSelectedNode() {
  if (!selectedNode.value) return;
  const id = selectedNode.value.id;
  localJob.value.nodes = localJob.value.nodes.filter((node) => node.id !== id);
  localJob.value.edges = localJob.value.edges.filter((edge) => edge.from !== id && edge.to !== id);
  selectedNode.value = null;
  ElMessage.success('技能节点及关联关系已删除');
}

function startRowEdit(index) { editingRowIndex.value = index; editingRow.value = JSON.parse(JSON.stringify(localJob.value.rows[index])); editRowVisible.value = true; }
function saveRowEdit() { if (!editingRow.value?.name) return; localJob.value.rows[editingRowIndex.value] = { ...editingRow.value }; editRowVisible.value = false; ElMessage.success('能力等级已更新'); }

function createNode() {
  if (!newNode.name) { ElMessage.warning('请输入技能名称'); return; }
  let skillIndex = Number(newNode.skillIndex);
  if (newNode.skillIndex === 'new') {
    skillIndex = localJob.value.rows.length;
    const levels = ['none', 'none', 'none', 'none'];
    levels[newNode.stage] = 'general';
    localJob.value.rows.push({ id: `${localJob.value.id}-${Date.now()}`, name: newNode.name, levels, status: newNode.status, firstSeen: props.stages[newNode.stage], previous: '—', next: '待配置', reason: '由用户新增的技能演化节点。', jd: '暂无典型 JD。', trend: '待分析', evidence: '等待岗位样本与人工依据。' });
  }
  const count = localJob.value.nodes.filter((node) => node.stage === newNode.stage).length;
  localJob.value.nodes.push({ id: `${localJob.value.id}-node-${Date.now()}`, label: newNode.name, stage: newNode.stage, status: newNode.status, skillIndex, x: 125 + newNode.stage * 250, y: Math.min(480, 90 + count * 72) });
  addNodeVisible.value = false;
  newNode.name = ''; newNode.stage = 3; newNode.status = 'added'; newNode.skillIndex = 'new';
  ElMessage.success('技能节点已添加');
}

function exportTable() {
  const rows = localJob.value.rows.map((row) => ({ 能力项: row.name, ...Object.fromEntries(props.stages.map((stage, index) => [stage, abilityLabel(row, index)])), 判断: judgement(row) }));
  const sheet = XLSX.utils.json_to_sheet(rows);
  const workbook = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(workbook, sheet, '技能演变矩阵');
  XLSX.writeFile(workbook, `${localJob.value.name}-技能演变矩阵.xlsx`);
}

async function toggleFullscreen() { if (!document.fullscreenElement) await cardRef.value?.requestFullscreen?.(); else await document.exitFullscreen?.(); }
function onFullscreenChange() { isFullscreen.value = document.fullscreenElement === cardRef.value; }
document.addEventListener('fullscreenchange', onFullscreenChange);
onBeforeUnmount(() => { stopPlay(); document.removeEventListener('fullscreenchange', onFullscreenChange); });
</script>

<style scoped>
.evolution-workspace { overflow: hidden; margin-top: 18px; background: #fff; border: 1px solid #e6edf3; border-radius: 16px; box-shadow: 0 10px 30px rgba(35,66,88,.08); }
.evolution-workspace:fullscreen { padding: 12px; overflow: auto; background: #f5f8fb; }
.workspace-head { display: flex; align-items: center; justify-content: space-between; min-height: 78px; padding: 15px 20px; border-bottom: 1px solid #e6edf3; }
.job-title { display: flex; align-items: center; gap: 12px; }.job-icon { display: grid; width: 44px; height: 44px; place-items: center; color: #fff; background: linear-gradient(135deg,#12758a,#0d6072); border-radius: 12px; font-size: 13px; font-weight: 800; }.job-title h2 { margin: 0 0 5px; color: #17324d; font-size: 18px; }.job-title p { margin: 0; color: #7d8ea3; font-size: 11px; }.job-title p strong { margin-left: 7px; color: #2fa66d; }
.mode-switch { display: flex; gap: 4px; padding: 4px; background: #f3f7fa; border-radius: 10px; }.mode-switch button { padding: 8px 13px; color: #667b90; background: transparent; border: 0; border-radius: 8px; font-size: 11px; font-weight: 700; cursor: pointer; }.mode-switch button.active { color: #0e7185; background: #fff; box-shadow: 0 2px 8px rgba(60,90,110,.12); }
.workspace-content { display: flex; min-height: 610px; flex-direction: column; }.graph-area { position: relative; min-width: 0; padding: 16px 16px 48px; overflow: hidden; border-bottom: 1px solid #e6edf3; }.graph-toolbar { display: flex; align-items: flex-start; justify-content: space-between; gap: 18px; min-height: 76px; }.graph-toolbar > strong { padding-top: 4px; color: #243d55; font-size: 14px; }.graph-tools { display: flex; align-items: flex-end; flex-direction: column; gap: 8px; }.legend { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 12px; color: #718398; font-size: 9px; }.legend span { display: inline-flex; align-items: center; gap: 4px; }.legend i { width: 8px; height: 8px; border-radius: 50%; }.legend .keep { background: #2fa66d; }.legend .upgrade { background: #4c83f3; }.legend .added { background: #ef6a6a; }.legend .removed { background: #9ba8b5; }
.trend-filters { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 5px; }.trend-filters button { padding: 4px 9px; color: #657a8f; background: #fff; border: 1px solid #dde6ed; border-radius: 999px; font-size: 9px; font-weight: 800; cursor: pointer; }.trend-filters button.active { color: #fff; background: #50677e; border-color: #50677e; }.trend-filters .emerging.active { background: #e86868; border-color: #e86868; }.trend-filters .upgrade-filter.active { background: #5a87ea; border-color: #5a87ea; }.trend-filters .decline.active { background: #8897a6; border-color: #8897a6; }
.evolution-controls { display: flex; align-items: center; gap: 6px; }.evolution-controls button { height: 29px; color: #546b80; background: #fff; border: 1px solid #dce6ed; border-radius: 7px; cursor: pointer; }.evolution-controls button:disabled { opacity: .4; cursor: not-allowed; }.stage-arrow { width: 29px; }.play-button { min-width: 90px; color: #fff !important; background: #0e7185 !important; border-color: #0e7185 !important; font-size: 10px; font-weight: 700; }.play-button.playing { background: #d96c41 !important; border-color: #d96c41 !important; }.play-button i { margin-right: 5px; }.evolution-controls span { min-width: 106px; padding-left: 3px; color: #6f8295; font-size: 9px; font-weight: 700; }
.graph-area :deep(.skill-graph) { min-height: 468px; }.graph-area :deep(.evolution-svg) { min-height: 450px; }.graph-area :deep(.graph-footnote) { display: none; }
.graph-footer { position: absolute; right: 16px; bottom: 12px; left: 16px; display: flex; align-items: center; justify-content: space-between; }.graph-footer > div { display: flex; gap: 6px; }.graph-footer button { padding: 6px 9px; color: #607488; background: #fff; border: 1px solid #dce4ec; border-radius: 7px; font-size: 9px; cursor: pointer; }.graph-footer button i { margin-right: 4px; }.graph-footer button.active { color: #0e7185; background: #eaf6f8; border-color: #acd4dc; }.graph-footer button.danger { color: #d65353; }.graph-footer button:disabled { color: #b8c0c9; cursor: not-allowed; }
.job-evolution-view { min-height: 475px; padding: 12px 4px; }.job-years { display: grid; grid-template-columns: repeat(4, 1fr); gap: 28px; margin-bottom: 35px; }.job-years span { padding: 6px 8px; color: #586d83; background: #f0f4f8; border-radius: 18px; font-size: 11px; font-weight: 700; text-align: center; }.job-flow { display: grid; grid-template-columns: repeat(4, 1fr); gap: 30px; }.job-step { position: relative; }.job-step > i { position: absolute; top: 76px; right: -22px; color: #a9bac8; font-size: 20px; }.job-card { min-height: 160px; padding: 14px; background: #fff; border: 1px solid #e6edf3; border-radius: 12px; box-shadow: 0 4px 14px rgba(55,82,104,.06); }.job-card > span { display: inline-block; margin-bottom: 12px; padding: 3px 7px; color: #71808e; background: #f2f4f6; border-radius: 999px; font-size: 9px; font-weight: 700; }.job-card strong { display: block; margin-bottom: 8px; color: #2d445b; font-size: 12px; }.job-card p { margin: 0; color: #75879a; font-size: 10px; line-height: 1.7; }.job-step.future .job-card { background: #fbfdff; border-color: #91b4ff; }.job-step.future .job-card > span { color: #366bd1; background: #edf3ff; }.job-step.new .job-card { background: #fffafa; border-color: #ffaaa9; }.job-step.new .job-card > span { color: #c74949; background: #fff0f0; }.job-note { display: flex; gap: 9px; margin-top: 28px; padding: 12px 14px; color: #846027; background: #fff7e9; border: 1px solid #f3dfbb; border-radius: 10px; }.job-note > i { margin-top: 2px; }.job-note p { display: flex; margin: 0; flex-direction: column; gap: 3px; font-size: 9px; line-height: 1.6; }
.matrix-side { min-width: 0; padding: 20px; background: #fbfcfd; }.matrix-heading { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }.matrix-heading span { color: #91a0b0; font-size: 8px; letter-spacing: .08em; }.matrix-heading h3 { margin: 3px 0 0; color: #294158; font-size: 13px; }.matrix-heading button { width: 29px; height: 29px; color: #64778c; background: #fff; border: 1px solid #dfe6ed; border-radius: 7px; cursor: pointer; }.matrix-wrap { overflow: auto; background: #fff; border: 1px solid #e6edf3; border-radius: 12px; scrollbar-width: thin; }table { width: 100%; min-width: 760px; border-spacing: 0; border-collapse: separate; font-size: 10px; }th, td { padding: 12px 10px; background: #fff; border-bottom: 1px solid #eef2f5; text-align: center; }th { position: sticky; z-index: 2; top: 0; color: #6e8195; background: #f7f9fb; font-weight: 700; }th:first-child, td:first-child { position: sticky; z-index: 1; left: 0; width: 26%; padding-left: 16px; text-align: left; }th:first-child { z-index: 3; }.matrix-skill { display: block; max-width: none; overflow: hidden; color: #3b5269; font-weight: 700; text-overflow: ellipsis; white-space: nowrap; }tbody tr { cursor: pointer; }tbody tr:hover td { background: #f7fafc; }tbody tr.highlighted td { background: #eef7fb; }.stage-current { background: #eef8fa !important; box-shadow: inset 0 0 0 1px rgba(14,113,133,.08); }.stage-future { opacity: .34; }.ability-tag { display: inline-block; min-width: 38px; padding: 4px 7px; border-radius: 5px; font-weight: 700; }.ability-tag.none { color: #8d99a5; background: #f3f5f7; }.ability-tag.basic { color: #a36f22; background: #fff6e6; }.ability-tag.know { color: #3e6fd1; background: #edf3ff; }.ability-tag.skilled, .ability-tag.master { color: #25815a; background: #eaf7f0; }.judge { font-weight: 800; white-space: nowrap; }.judge-retained { color: #2fa66d; }.judge-upgraded { color: #4c83f3; }.judge-added { color: #ef6a6a; }.judge-removed { color: #9ba8b5; }
.ai-insight { margin-top: 13px; padding: 13px; background: #f4fbfc; border: 1px solid #dcecf0; border-radius: 12px; }.ai-insight h4 { margin: 0 0 7px; color: #29485d; font-size: 11px; }.ai-insight h4 i { margin-right: 5px; color: #4c83f3; }.ai-insight ul { margin: 0; padding-left: 17px; color: #5f7488; font-size: 9px; line-height: 1.7; }.ai-insight li { margin: 3px 0; }
.drawer-header span { display: inline-block; padding: 4px 8px; color: #fff; border-radius: 5px; font-size: 10px; }.drawer-header .status-retained { background: #2fa66d; }.drawer-header .status-upgraded { background: #4c83f3; }.drawer-header .status-added { background: #ef6a6a; }.drawer-header .status-removed { background: #9ba8b5; }.drawer-header h2 { margin: 10px 0 4px; color: #21354d; font-size: 22px; }.drawer-header p { margin: 0; color: #8a97a8; font-size: 12px; }.detail-content { color: #526479; }.detail-summary { display: grid; grid-template-columns: repeat(3,1fr); gap: 9px; padding: 12px; background: #f4f8fc; border-radius: 10px; }.detail-summary div { display: flex; flex-direction: column; gap: 5px; }.detail-summary small { color: #909dad; font-size: 9px; }.detail-summary strong { color: #2e435a; font-size: 12px; }.detail-section { padding: 16px 0; border-bottom: 1px solid #edf1f5; }.detail-section h3 { margin: 0 0 9px; color: #2b4058; font-size: 12px; }.detail-section h3 i { width: 20px; color: #4c83f3; }.detail-section p { margin: 0; font-size: 11px; line-height: 1.8; }.relation-flow { display: flex; align-items: center; gap: 7px; padding: 10px; overflow: hidden; background: #f8fafc; border-radius: 8px; font-size: 10px; }.relation-flow span, .relation-flow strong { padding: 5px 7px; overflow: hidden; background: #fff; border: 1px solid #dfe6ef; border-radius: 5px; text-overflow: ellipsis; white-space: nowrap; }.relation-flow strong { color: #4c83f3; border-color: #bcd3ff; }.detail-section blockquote { margin: 0; padding: 11px; background: #f7f9fc; border-left: 3px solid #4c83f3; border-radius: 0 7px 7px 0; font-size: 11px; line-height: 1.7; }.mini-trend { display: flex; align-items: flex-end; gap: 5px; height: 55px; margin-bottom: 7px; }.mini-trend i { flex: 1; min-height: 10px; background: linear-gradient(#6aa9ee,#4c83f3); border-radius: 3px 3px 0 0; }.trend-value { color: #2fa66d; font-size: 10px; }
.edit-form { display: flex; flex-direction: column; gap: 15px; }.edit-form label { display: flex; flex-direction: column; gap: 6px; color: #53657a; font-size: 11px; font-weight: 700; }.edit-form input, .edit-form select { width: 100%; height: 37px; padding: 0 9px; color: #34485f; background: #fff; border: 1px solid #dce3ec; border-radius: 7px; outline: none; }.level-editor { display: grid; grid-template-columns: repeat(4,1fr); gap: 8px; }.two-columns { display: grid; grid-template-columns: repeat(2,1fr); gap: 9px; }.dialog-cancel, .dialog-primary { padding: 8px 15px; border-radius: 7px; cursor: pointer; }.dialog-cancel { color: #607086; background: #fff; border: 1px solid #dbe2eb; }.dialog-primary { margin-left: 8px; color: #fff; background: #0e7185; border: 1px solid #0e7185; }
@media (max-width: 1100px) { .graph-toolbar { flex-direction: column; }.graph-tools { align-items: flex-start; }.legend, .trend-filters { justify-content: flex-start; } }
</style>
