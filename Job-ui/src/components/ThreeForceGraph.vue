<template>
  <div class="three-force-graph">
    <div ref="canvasHostRef" class="graph-canvas-host"></div>
    <div class="graph-legend" aria-hidden="true">
      <span><i class="position-dot"></i>岗位</span>
      <span><i class="skill-dot"></i>技能</span>
      <span><i class="company-dot"></i>公司</span>
    </div>
    <div v-if="hoveredNode" class="node-hint">
      <strong>{{ hoveredNode.name }}</strong>
      <span>{{ categoryLabel(hoveredNode.category) }}</span>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import ForceGraph3D from "3d-force-graph";
import SpriteText from "three-spritetext";

const props = defineProps({
  graphData: {
    type: Object,
    default: () => ({ nodes: [], links: [] })
  },
  focusNodeId: {
    type: String,
    default: ""
  }
});

const emit = defineEmits(["node-click"]);
const canvasHostRef = ref(null);
const hoveredNode = ref(null);
let graph = null;
let resizeObserver = null;
let selectedNodeId = "";
let hoverNodeId = "";
let neighborIds = new Set();
let connectedLinkKeys = new Set();
const labelSprites = new Map();

const colors = {
  position: "#2563eb",
  skill: "#059669",
  company: "#db2777"
};

const categoryLabel = (category) => ({
  position: "岗位",
  skill: "技能",
  company: "公司"
}[category] || category);

const displayNodeName = (name = "") => name.length > 18 ? `${name.slice(0, 18)}...` : name;

const createNodeLabel = (node) => {
  const sprite = new SpriteText(displayNodeName(node.name), 3.1, "#1e293b");
  sprite.fontFace = "Microsoft YaHei, Arial, sans-serif";
  sprite.fontWeight = "600";
  sprite.fontSize = 72;
  sprite.strokeWidth = 0.8;
  sprite.strokeColor = "#ffffff";
  sprite.padding = [0.8, 0.25];
  sprite.position.y = 4.3;
  sprite.material.depthWrite = false;
  sprite.material.transparent = true;
  sprite.material.opacity = 0.96;
  labelSprites.set(node.id, sprite);
  return sprite;
};

const disposeLabels = () => {
  labelSprites.forEach((sprite) => {
    sprite.material?.map?.dispose();
    sprite.material?.dispose();
  });
  labelSprites.clear();
};

const linkNodeId = (value) => typeof value === "object" ? value?.id : value;
const linkKey = (link) => `${linkNodeId(link.source)}=>${linkNodeId(link.target)}`;

const rebuildNeighbors = (nodeId) => {
  neighborIds = new Set(nodeId ? [nodeId] : []);
  connectedLinkKeys = new Set();
  if (!nodeId) return;
  (graph?.graphData().links || []).forEach((link) => {
    const source = linkNodeId(link.source);
    const target = linkNodeId(link.target);
    if (source === nodeId || target === nodeId) {
      neighborIds.add(source);
      neighborIds.add(target);
      connectedLinkKeys.add(linkKey(link));
    }
  });
};

const activeNodeId = () => selectedNodeId || hoverNodeId;

const nodeColor = (node) => {
  return colors[node.category] || "#94a3b8";
};

const linkColor = (link) => {
  return connectedLinkKeys.has(linkKey(link))
    ? "rgba(2, 132, 199, 0.92)"
    : "rgba(100, 116, 139, 0.26)";
};

const linkWidth = (link) => connectedLinkKeys.has(linkKey(link)) ? 1.8 : 0.22;

const refreshStyles = () => {
  if (!graph) return;
  labelSprites.forEach((sprite) => {
    sprite.material.opacity = 0.96;
  });
  graph
    .nodeColor(nodeColor)
    .linkColor(linkColor)
    .linkWidth(linkWidth);
};

const focusNode = (nodeId, duration = 900) => {
  if (!graph || !nodeId) return;
  const node = graph.graphData().nodes.find((item) => item.id === nodeId);
  if (!node || !Number.isFinite(node.x)) return;
  const distance = 170;
  const length = Math.hypot(node.x || 0, node.y || 0, node.z || 0) || 1;
  const ratio = 1 + distance / length;
  graph.cameraPosition(
    { x: node.x * ratio, y: node.y * ratio, z: node.z * ratio },
    { x: node.x, y: node.y, z: node.z },
    duration
  );
};

const resetCamera = () => {
  selectedNodeId = "";
  hoverNodeId = "";
  rebuildNeighbors("");
  refreshStyles();
  graph?.zoomToFit(700, 70);
};

const cloneGraphData = (data) => ({
  nodes: (data?.nodes || []).map((node) => ({ ...node })),
  links: (data?.links || []).map((link) => ({ ...link }))
});

const renderGraphData = async () => {
  if (!graph) return;
  selectedNodeId = "";
  hoverNodeId = "";
  hoveredNode.value = null;
  rebuildNeighbors("");
  disposeLabels();
  const data = cloneGraphData(props.graphData);
  graph.graphData(data);
  await nextTick();
  window.setTimeout(() => graph?.zoomToFit(800, 65), 500);
};

const resize = () => {
  if (!graph || !canvasHostRef.value) return;
  const { clientWidth, clientHeight } = canvasHostRef.value;
  if (clientWidth > 0 && clientHeight > 0) {
    graph.width(clientWidth).height(clientHeight);
  }
};

onMounted(() => {
  graph = ForceGraph3D({ controlType: "orbit" })(canvasHostRef.value)
    .backgroundColor("#ffffff")
    .showNavInfo(false)
    .nodeId("id")
    .nodeLabel(() => "")
    .nodeVal((node) => node.category === "position" ? 2.6 : node.category === "company" ? 2.2 : 1.65)
    .nodeResolution(6)
    .nodeColor(nodeColor)
    .nodeThreeObject(createNodeLabel)
    .nodeThreeObjectExtend(true)
    .linkColor(linkColor)
    .linkWidth(linkWidth)
    .linkOpacity(1)
    .d3AlphaDecay(0.028)
    .d3VelocityDecay(0.35)
    .cooldownTicks(110)
    .cooldownTime(6500)
    .warmupTicks(8)
    .onNodeHover((node) => {
      hoveredNode.value = node || null;
      hoverNodeId = node?.id || "";
      rebuildNeighbors(activeNodeId());
      refreshStyles();
      if (canvasHostRef.value) canvasHostRef.value.style.cursor = node ? "pointer" : "grab";
    })
    .onNodeClick((node) => {
      selectedNodeId = node.id;
      hoverNodeId = "";
      rebuildNeighbors(node.id);
      refreshStyles();
      focusNode(node.id);
      emit("node-click", node);
    })
    .onBackgroundClick(() => {
      selectedNodeId = "";
      hoverNodeId = "";
      rebuildNeighbors("");
      refreshStyles();
    });

  graph.d3Force("charge")?.strength(-58);
  graph.d3Force("link")?.distance(42);
  resize();
  renderGraphData();

  resizeObserver = new ResizeObserver(resize);
  resizeObserver.observe(canvasHostRef.value);
});

watch(() => props.graphData, renderGraphData, { deep: true });
watch(() => props.focusNodeId, (nodeId) => {
  if (!nodeId || !graph) return;
  selectedNodeId = nodeId;
  rebuildNeighbors(nodeId);
  refreshStyles();
  window.setTimeout(() => focusNode(nodeId), 180);
});

onBeforeUnmount(() => {
  resizeObserver?.disconnect();
  resizeObserver = null;
  if (graph) {
    graph.pauseAnimation();
    disposeLabels();
    const renderer = graph.renderer();
    renderer?.dispose();
    renderer?.forceContextLoss?.();
    canvasHostRef.value?.replaceChildren();
    graph = null;
  }
});

defineExpose({ focusNode, resetCamera });
</script>

<style scoped>
.three-force-graph {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 420px;
  overflow: hidden;
  background: #ffffff;
}

.graph-canvas-host {
  position: absolute;
  inset: 0;
  cursor: grab;
}

.graph-legend {
  position: absolute;
  z-index: 2;
  right: 22px;
  bottom: 18px;
  display: flex;
  gap: 16px;
  padding: 9px 12px;
  border: 1px solid #dbe3ee;
  border-radius: 6px;
  color: #475569;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(8px);
  font-size: 12px;
  pointer-events: none;
}

.graph-legend span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.graph-legend i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.position-dot { background: #2563eb; }
.skill-dot { background: #059669; }
.company-dot { background: #db2777; }

.node-hint {
  position: absolute;
  z-index: 2;
  left: 22px;
  bottom: 18px;
  max-width: min(420px, calc(100% - 44px));
  padding: 10px 12px;
  border: 1px solid #bae6fd;
  border-radius: 6px;
  color: #0f172a;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  pointer-events: none;
}

.node-hint strong,
.node-hint span { display: block; }
.node-hint strong { overflow-wrap: anywhere; font-size: 14px; }
.node-hint span { margin-top: 3px; color: #94a3b8; font-size: 12px; }

@media (max-width: 720px) {
  .graph-legend { right: 10px; bottom: 10px; gap: 9px; }
  .node-hint { left: 10px; bottom: 52px; max-width: calc(100% - 20px); }
}
</style>
