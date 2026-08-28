<template>
  <div class="skill-graph" :class="{ 'is-editing': editMode }">
    <div v-if="editMode" class="edit-hint">
      <i class="fas fa-wand-magic-sparkles"></i>
      <span v-if="!relationStart">先选择一个来源技能，再选择目标技能以新增继承关系</span>
      <span v-else>已选择“{{ relationStart.label }}”，请选择下一阶段目标技能</span>
      <button v-if="relationStart" type="button" @click="relationStart = null">取消选择</button>
    </div>

    <template v-if="view === 'graph'">
      <div class="graph-container">
        <div class="graph-header">
          <svg class="header-svg" :viewBox="`0 0 1000 48`" preserveAspectRatio="xMidYMid meet">
            <g class="stage-layer">
              <g
                v-for="(stage, index) in stages"
                :key="stage"
                class="stage-title"
                :class="{ current: activeStage !== null && activeStage === index, past: activeStage !== null && index < activeStage, unavailable: stageAvailability.length > 0 && stageAvailability[index] === false }"
                role="button"
                tabindex="0"
                @click="emit('stage-change', index)"
                @keydown.enter="emit('stage-change', index)"
              >
                <rect :x="stagePositions[index] - 62" y="8" width="124" height="30" rx="15" />
                <text :x="stagePositions[index]" y="28" text-anchor="middle">{{ stage }}</text>
              </g>
            </g>
          </svg>
        </div>
        <div class="graph-scroll">
          <svg
            ref="svgRef"
            class="evolution-svg"
            :viewBox="`0 0 1000 ${graphHeight}`"
            role="img"
            :aria-label="`${jobName}技能演化图谱`"
            @pointermove="handlePointerMove"
            @pointerup="finishDrag"
            @pointerleave="finishDrag"
          >
            <defs>
              <marker v-for="status in ['retained', 'upgraded', 'added', 'removed']" :key="status" :id="`${markerId}-${status}`" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto">
                <path d="M0,0 L8,4 L0,8 z" :fill="statusMap[status]?.color || '#b5c2d3'" />
              </marker>
              <filter :id="shadowId" x="-20%" y="-30%" width="140%" height="160%">
                <feDropShadow dx="0" dy="3" stdDeviation="4" flood-color="#183b56" flood-opacity=".12" />
              </filter>
            </defs>

            <g class="stage-layer">
              <line v-for="x in stageGuides" :key="x" :x1="x" y1="48" :x2="x" :y2="graphHeight - 14" />
            </g>

            <g class="edge-layer">
              <path
                v-for="item in renderedEdges"
                :key="item.id"
                :d="item.path"
                :marker-end="`url(#${markerId}-${item.status})`"
                :class="[
                  `status-${item.status}`,
                  {
                    removable: editMode,
                    active: activeEdgeId === item.id,
                    'stage-future': activeStage !== null && item.toStage > activeStage,
                    'stage-current': activeStage !== null && item.toStage === activeStage,
                    'stage-past': activeStage !== null && item.toStage < activeStage,
                    'filter-muted': statusFilter !== 'all' && item.status !== statusFilter,
                  },
                ]"
                @click.stop="handleEdgeClick(item)"
              />
            </g>

            <g
              v-for="item in renderedNodes"
              :key="item.id"
              class="skill-node"
              :class="[
                `status-${item.status}`,
                {
                  selected: selectedSkillIndex === item.skillIndex,
                  'relation-source': relationStart?.id === item.id,
                  'stage-future': activeStage !== null && item.stage > activeStage,
                  'stage-current': activeStage !== null && item.stage === activeStage,
                  'stage-past': activeStage !== null && item.stage < activeStage,
                  'filter-muted': statusFilter !== 'all' && item.status !== statusFilter,
                },
              ]"
              :transform="`translate(${item.x - 78}, ${item.y - 19})`"
              tabindex="0"
              role="button"
              @pointerdown="startDrag($event, item)"
              @click.stop="handleNodeClick(item)"
              @keydown.enter="handleNodeClick(item)"
            >
              <rect width="156" height="38" rx="9" :filter="`url(#${shadowId})`" />
              <circle cx="15" cy="19" r="4" />
              <text x="27" y="24">{{ truncate(item.label) }}</text>
              <title>{{ item.label }} · {{ statusMap[item.status]?.label }}</title>
            </g>
          </svg>
        </div>
      </div>
    </template>

    <div v-else class="timeline-view">
      <div v-for="(stage, stageIndex) in stages" :key="stage" class="timeline-stage">
        <div class="timeline-date">
          <i></i>
          <strong>{{ stage }}</strong>
          <span>{{ stageStats(stageIndex).length }} 项技能变化</span>
        </div>
        <div class="timeline-skills">
          <button
            v-for="item in stageStats(stageIndex)"
            :key="item.id"
            type="button"
            :class="[`status-${item.status}`, { selected: selectedSkillIndex === item.skillIndex }]"
            @click="handleNodeClick(item)"
          >
            <i></i>
            <span>{{ item.label }}</span>
            <em>{{ statusMap[item.status]?.label }}</em>
          </button>
        </div>
      </div>
    </div>

    <div class="graph-footnote">
      <span><i class="fas fa-hand-pointer"></i> 点击查看详情</span>
      <span><i class="fas fa-up-down-left-right"></i> 节点支持拖拽调整</span>
      <span v-if="editMode"><i class="fas fa-link"></i> 点击连线可删除关系</span>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue';

const props = defineProps({
  jobName: { type: String, required: true },
  nodes: { type: Array, required: true },
  edges: { type: Array, required: true },
  stages: { type: Array, required: true },
  stageAvailability: { type: Array, default: () => [] },
  statusMap: { type: Object, required: true },
  selectedSkillIndex: { type: Number, default: null },
  editMode: { type: Boolean, default: false },
  view: { type: String, default: 'graph' },
  activeStage: { type: Number, default: null },
  statusFilter: { type: String, default: 'all' },
});

const emit = defineEmits(['node-select', 'update:nodes', 'update:edges', 'relation-change', 'stage-change']);
const svgRef = ref(null);
const localNodes = ref(props.nodes.map((item) => ({ ...item })));
const localEdges = ref(props.edges.map((item) => ({ ...item })));
const dragging = ref(null);
const moved = ref(false);
const relationStart = ref(null);
const activeEdgeId = ref('');
const uid = Math.random().toString(36).slice(2, 9);
const markerId = `evolution-arrow-${uid}`;
const shadowId = `evolution-shadow-${uid}`;

const stagePositions = computed(() => {
  const count = props.stages.length;
  if (count <= 1) return [500];
  const step = 750 / (count - 1);
  return props.stages.map((_stage, index) => 125 + step * index);
});
const stageGuides = computed(() => stagePositions.value.slice(0, -1).map((x, index) => (x + stagePositions.value[index + 1]) / 2));

function defaultStageX(stage) {
  return 125 + stage * 250;
}

function nodeRenderX(item) {
  const defaultX = defaultStageX(item.stage);
  return item.x === defaultX ? (stagePositions.value[item.stage] || defaultX) : item.x;
}

const renderedNodes = computed(() => localNodes.value.map((item) => ({ ...item, x: nodeRenderX(item) })));
const graphHeight = computed(() => {
  const maxY = renderedNodes.value.reduce((max, item) => Math.max(max, Number(item.y) || 0), 0);
  // 给节点保留较小的上下边距，避免少量技能时图谱底部和首行之间留白过大。
  return Math.max(210, maxY + 24);
});

watch(() => props.nodes, (value) => {
  localNodes.value = value.map((item) => ({ ...item }));
}, { deep: true });

watch(() => props.edges, (value) => {
  localEdges.value = value.map((item) => ({ ...item }));
}, { deep: true });

watch(() => props.editMode, (value) => {
  if (!value) {
    relationStart.value = null;
    activeEdgeId.value = '';
  }
});

const renderedEdges = computed(() => localEdges.value.map((item) => {
  const from = renderedNodes.value.find((nodeItem) => nodeItem.id === item.from);
  const to = renderedNodes.value.find((nodeItem) => nodeItem.id === item.to);
  if (!from || !to) return { ...item, path: '' };
  const x1 = from.x + 78;
  const y1 = from.y;
  const x2 = to.x - 78;
  const y2 = to.y;
  const bend = Math.max(45, (x2 - x1) * 0.45);
  return {
    ...item,
    // 连线表达的是这条技能关系的演化类型，优先使用数据层标注的状态；
    // 只有编辑模式中新建、尚未带状态的关系才回退到目标节点状态。
    status: item.status || to.status,
    fromStage: from.stage,
    toStage: to.stage,
    path: `M ${x1} ${y1} C ${x1 + bend} ${y1}, ${x2 - bend} ${y2}, ${x2} ${y2}`,
  };
}));

function truncate(label) {
  return label.length > 12 ? `${label.slice(0, 11)}…` : label;
}

function toSvgPoint(event) {
  const svg = svgRef.value;
  if (!svg) return { x: 0, y: 0 };
  const point = svg.createSVGPoint();
  point.x = event.clientX;
  point.y = event.clientY;
  return point.matrixTransform(svg.getScreenCTM().inverse());
}

function startDrag(event, item) {
  if (event.button !== 0) return;
  const point = toSvgPoint(event);
  dragging.value = { id: item.id, dx: point.x - item.x, dy: point.y - item.y };
  moved.value = false;
  event.currentTarget.setPointerCapture?.(event.pointerId);
}

function handlePointerMove(event) {
  if (!dragging.value) return;
  const point = toSvgPoint(event);
  const target = localNodes.value.find((item) => item.id === dragging.value.id);
  if (!target) return;
  const nextX = Math.min(920, Math.max(80, point.x - dragging.value.dx));
  const nextY = Math.min(Math.max(30, graphHeight.value - 25), Math.max(30, point.y - dragging.value.dy));
  if (Math.abs(nextX - target.x) > 1 || Math.abs(nextY - target.y) > 1) moved.value = true;
  target.x = nextX;
  target.y = nextY;
}

function finishDrag() {
  if (!dragging.value) return;
  if (moved.value) emit('update:nodes', localNodes.value.map((item) => ({ ...item })));
  dragging.value = null;
  window.setTimeout(() => { moved.value = false; }, 0);
}

function handleNodeClick(item) {
  if (moved.value) return;
  emit('node-select', item);
  if (!props.editMode) return;
  if (!relationStart.value) {
    relationStart.value = item;
    return;
  }
  if (relationStart.value.id === item.id) {
    relationStart.value = null;
    return;
  }
  if (relationStart.value.stage >= item.stage) {
    relationStart.value = item;
    emit('relation-change', { type: 'invalid', message: '目标技能需要位于来源技能的后续阶段' });
    return;
  }
  const exists = localEdges.value.some((edgeItem) => edgeItem.from === relationStart.value.id && edgeItem.to === item.id);
  if (!exists) {
    localEdges.value.push({ id: `${relationStart.value.id}-${item.id}-${Date.now()}`, from: relationStart.value.id, to: item.id });
    emit('update:edges', localEdges.value.map((edgeItem) => ({ ...edgeItem })));
    emit('relation-change', { type: 'added', message: `已建立“${relationStart.value.label} → ${item.label}”关系` });
  }
  relationStart.value = null;
}

function handleEdgeClick(item) {
  if (!props.editMode) return;
  if (activeEdgeId.value !== item.id) {
    activeEdgeId.value = item.id;
    emit('relation-change', { type: 'select', message: '再次点击该连线即可删除关系' });
    return;
  }
  localEdges.value = localEdges.value.filter((edgeItem) => edgeItem.id !== item.id);
  activeEdgeId.value = '';
  emit('update:edges', localEdges.value.map((edgeItem) => ({ ...edgeItem })));
  emit('relation-change', { type: 'removed', message: '技能继承关系已删除' });
}

function stageStats(stageIndex) {
  return localNodes.value.filter((item) => item.stage === stageIndex);
}
</script>

<style scoped>
.skill-graph { position: relative; min-height: 486px; overflow: hidden; }
.graph-container { display: flex; flex-direction: column; height: 100%; }
.graph-header { position: sticky; top: 0; z-index: 2; background: #fff; flex-shrink: 0; }
.header-svg { display: block; width: 100%; }
.graph-scroll { overflow-y: auto; overflow-x: hidden; flex: 1; min-height: 0; }
.graph-scroll::-webkit-scrollbar { width: 6px; }
.graph-scroll::-webkit-scrollbar-track { background: #f1f4f8; border-radius: 3px; }
.graph-scroll::-webkit-scrollbar-thumb { background: #c5d0dc; border-radius: 3px; }
.graph-scroll::-webkit-scrollbar-thumb:hover { background: #a0b0c0; }
.evolution-svg { display: block; width: 100%; min-height: 420px; user-select: none; touch-action: none; }
.stage-layer line { stroke: #e5ebf3; stroke-width: 1; stroke-dasharray: 5 6; }
.stage-title { cursor: pointer; }
.stage-title rect { fill: #f1f6fc; transition: fill .22s, transform .22s; transform-box: fill-box; transform-origin: center; }
.stage-title text { fill: #40546c; font-size: 13px; font-weight: 700; transition: fill .22s; }
.stage-title:hover rect { fill: #e4eef4; }
.stage-title.past rect { fill: #e8f4ef; }
.stage-title.past text { fill: #378164; }
.stage-title.current rect { fill: #0e7185; transform: translateY(-2px); }
.stage-title.current text { fill: #fff; }
.stage-title.unavailable rect { fill: #f7f8fa; stroke: #d7dee7; stroke-dasharray: 4 3; }
.stage-title.unavailable text { fill: #9aa6b3; }
.edge-layer path { fill: none; stroke: #b5c2d3; stroke-width: 2; transition: opacity .28s, stroke .2s, stroke-width .2s; }
.edge-layer path.status-retained { stroke: #71bf99; }
.edge-layer path.status-upgraded { stroke: #6f98f5; }
.edge-layer path.status-added { stroke: #ef7a7a; }
.edge-layer path.status-removed { stroke: #aab7c4; }
.edge-layer path.stage-future { opacity: .14; }
.edge-layer path.stage-past { opacity: .42; }
.edge-layer path.stage-current { opacity: .95; stroke-width: 3; stroke-dasharray: 9 8; animation: link-flow 1.1s linear infinite; }
.edge-layer path.status-retained.stage-current { stroke: #71bf99; }
.edge-layer path.status-upgraded.stage-current { stroke: #6f98f5; }
.edge-layer path.status-added.stage-current { stroke: #ef7a7a; }
.edge-layer path.status-removed.stage-current { stroke: #aab7c4; }
.edge-layer path.filter-muted { opacity: .04 !important; }
@keyframes link-flow { to { stroke-dashoffset: -34; } }
.edge-layer path.removable { cursor: pointer; pointer-events: stroke; }
.edge-layer path.removable:hover, .edge-layer path.active { stroke: #ef5b5b; stroke-width: 4; }
.skill-node { cursor: grab; outline: none; transition: opacity .3s, filter .3s; }
.skill-node:active { cursor: grabbing; }
.skill-node rect { stroke-width: 1.5; transition: stroke-width .2s, filter .2s; }
.skill-node text { fill: #30445d; font-size: 12px; font-weight: 700; pointer-events: none; }
.skill-node circle { pointer-events: none; }
.skill-node.status-retained rect { fill: #effaf5; stroke: #79cda8; }
.skill-node.status-retained circle { fill: #22a06b; }
.skill-node.status-upgraded rect { fill: #eef5ff; stroke: #78a9ff; }
.skill-node.status-upgraded circle { fill: #2878ff; }
.skill-node.status-removed rect { fill: #f4f5f7; stroke: #bdc5d0; stroke-dasharray: 4 3; }
.skill-node.status-removed circle { fill: #9aa4b2; }
.skill-node.status-added rect { fill: #fff1f1; stroke: #f49595; }
.skill-node.status-added circle { fill: #ef5b5b; }
.skill-node:hover rect, .skill-node.selected rect { stroke-width: 3; }
.skill-node.selected rect { filter: drop-shadow(0 0 8px rgba(40, 120, 255, .25)); }
.skill-node.relation-source rect { stroke: #7950f2; stroke-width: 3; stroke-dasharray: 5 3; }
.skill-node.stage-future { opacity: .18; filter: grayscale(.35); }
.skill-node.stage-past { opacity: .78; }
.skill-node.stage-current { opacity: 1; filter: none; }
.skill-node.stage-current rect { stroke-width: 2.5; }
.skill-node.filter-muted { opacity: .08 !important; filter: grayscale(.7); }
.edit-hint { position: absolute; z-index: 3; top: 47px; left: 50%; display: flex; align-items: center; gap: 8px; transform: translateX(-50%); padding: 7px 11px; color: #5d45ba; background: #f4f0ff; border: 1px solid #d9ccff; border-radius: 8px; box-shadow: 0 5px 15px rgba(74, 45, 150, .1); font-size: 12px; white-space: nowrap; }
.edit-hint button { padding: 0; color: #7950f2; background: transparent; border: 0; cursor: pointer; }
.graph-footnote { display: flex; justify-content: flex-end; gap: 18px; padding: 6px 14px 0; color: #8794a7; font-size: 11px; }
.graph-footnote i { margin-right: 5px; color: #718199; }
.timeline-view { min-height: 454px; padding: 22px 20px 8px; overflow: auto; }
.timeline-stage { position: relative; display: grid; grid-template-columns: 118px 1fr; min-height: 102px; }
.timeline-stage:not(:last-child)::before { position: absolute; top: 28px; bottom: -10px; left: 8px; width: 2px; background: #dce5f0; content: ''; }
.timeline-date { position: relative; display: flex; flex-direction: column; gap: 3px; padding-left: 26px; }
.timeline-date i { position: absolute; top: 5px; left: 2px; width: 14px; height: 14px; background: #fff; border: 4px solid #2878ff; border-radius: 50%; }
.timeline-date strong { color: #24364b; font-size: 14px; }
.timeline-date span { color: #9aa5b5; font-size: 10px; }
.timeline-skills { display: flex; flex-wrap: wrap; align-content: flex-start; gap: 8px; }
.timeline-skills button { display: inline-flex; align-items: center; gap: 7px; padding: 8px 10px; color: #465a72; background: #fff; border: 1px solid #dfe6ef; border-radius: 8px; cursor: pointer; }
.timeline-skills button > i { width: 7px; height: 7px; border-radius: 50%; }
.timeline-skills button span { font-size: 12px; font-weight: 700; }
.timeline-skills button em { color: #8b98a9; font-size: 10px; font-style: normal; }
.timeline-skills button.status-retained > i { background: #22a06b; }
.timeline-skills button.status-upgraded > i { background: #2878ff; }
.timeline-skills button.status-added > i { background: #ef5b5b; }
.timeline-skills button.status-removed > i { background: #9aa4b2; }
.timeline-skills button.selected { border-color: #2878ff; box-shadow: 0 0 0 2px rgba(40, 120, 255, .1); }
@media (max-width: 1200px) { .evolution-svg { min-width: 850px; } .skill-graph { overflow-x: auto; } }
</style>
