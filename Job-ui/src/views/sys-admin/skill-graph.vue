<template>
  <div class="admin-page-container">
    <div class="admin-card" :class="{ 'graph-3d-fullscreen': viewMode === '3d' }">
      <div class="admin-card-header">
        <div class="toolbar-primary">
          <div class="title-and-mode">
            <h3 class="text-lg font-bold text-gray-800">岗位—能力关系图谱</h3>
            <div class="view-switch" role="group" aria-label="图谱显示模式">
              <button :class="{ active: viewMode === '2d' }" @click="setViewMode('2d')">2D</button>
              <button :class="{ active: viewMode === '3d' }" @click="setViewMode('3d')">3D</button>
            </div>
          </div>
          <div class="toolbar-actions">
            <button class="btn-admin-outline flex items-center gap-1" @click="resetFilter">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
              </svg>
              重置筛选
            </button>
            <button v-if="viewMode === '3d'" class="btn-admin-outline" @click="resetThreeCamera">重置视角</button>
            <button v-if="!props.readonly" class="btn-admin-outline flex items-center gap-1" @click="handleSync" :disabled="syncing">
              <svg class="w-4 h-4" :class="{ 'animate-spin': syncing }" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
              </svg>
              {{ syncBtnText }}
            </button>
          </div>
        </div>
        <div class="toolbar-secondary">
          <div class="search-group">
            <el-select
              v-model="selectedSkills"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="搜索能力节点"
              :remote-method="searchSkillOptions"
              :loading="skillSearchLoading"
              :teleported="false"
              clearable
              class="graph-search"
              @change="onSkillFilter"
            >
              <el-option
                v-for="s in skillOptions"
                :key="s.value"
                :label="s.label"
                :value="s.value"
              />
            </el-select>
            <el-autocomplete
              v-model="jobSearchKeyword"
              :fetch-suggestions="searchJobOptions"
              placeholder="搜索岗位节点"
              :debounce-method="300"
              :teleported="false"
              clearable
              class="job-search"
              @select="onJobSelect"
            />
            <el-select
              v-model="selectedJobLevel"
              placeholder="岗位级别"
              clearable
              class="job-level-search"
              @change="onJobLevelChange"
            >
              <el-option v-for="level in jobLevelOptions" :key="level" :label="level" :value="level" />
            </el-select>
          </div>
          <div class="type-filter-group">
            <div class="position-limit-group">
              <span>岗位节点数</span>
              <el-input-number
                v-model="positionLimit"
                :min="1"
                :max="statsPosition || 5000"
                :step="50"
                :disabled="showAllPositions || loading"
                controls-position="right"
                size="small"
                @keyup.enter="applyPositionLimit"
              />
              <el-button size="small" :disabled="showAllPositions || loading" @click="applyPositionLimit">应用</el-button>
              <el-button size="small" type="primary" plain :loading="loading" @click="toggleAllPositions">
                {{ showAllPositions ? '恢复默认200' : '显示全部' }}
              </el-button>
            </div>
            <span class="text-sm text-gray-500">显示类型：</span>
            <el-checkbox-group v-model="selectedTypes">
              <el-checkbox label="position" border>岗位 {{ visiblePositionCount }}/{{ statsPosition }}</el-checkbox>
              <el-checkbox label="skill" border>技能 {{ statsSkill }}</el-checkbox>
              <el-checkbox label="company" border>公司 {{ statsCompany }}</el-checkbox>
            </el-checkbox-group>
            <span class="relation-count">关联关系 {{ statsRelation }}</span>
          </div>
        </div>
      </div>

      <div class="admin-card-body p-0">
        <div v-show="loading" class="flex items-center justify-center graph-container">
          <div class="text-gray-400">加载图谱数据中...</div>
        </div>
        <div v-show="!loading && (!graphData || !graphData.nodes || graphData.nodes.length === 0)" class="flex flex-col items-center justify-center graph-container text-gray-400">
          <p class="text-lg mb-2">暂无图谱数据</p>
          <p class="text-sm mb-4">请先同步岗位与能力数据到 Neo4j 图谱</p>
          <button v-if="!props.readonly" class="btn-admin-outline" @click="handleSync" :disabled="syncing">立即同步</button>
        </div>
        <div ref="chartRef" class="graph-container" v-show="viewMode === '2d' && !loading && viewGraphData.nodes.length > 0"></div>
        <ThreeForceGraph
          v-if="viewMode === '3d' && !loading && viewGraphData.nodes.length > 0"
          ref="threeGraphRef"
          class="graph-container graph-container-3d"
          :graph-data="viewGraphData"
          :focus-node-id="focusNodeId"
          @node-click="handleGraphNodeClick"
        />
      </div>
    </div>

    <el-dialog title="节点详情" v-model="detailModalVisible" width="500px" :show-close="false" :z-index="4000">
      <div v-if="selectedNode" class="p-6">
        <div class="flex items-center gap-4 mb-6">
          <div :class="['w-14 h-14 rounded-full flex items-center justify-center text-white font-bold text-xl', getNodeBgClass(selectedNode.category)]">
            {{ getNodeIcon(selectedNode.category) }}
          </div>
          <div>
            <h4 class="text-xl font-bold text-gray-800">{{ selectedNode.name }}</h4>
            <p class="text-gray-500 text-sm">{{ getCategoryLabel(selectedNode.category) }}</p>
          </div>
        </div>
        <div v-if="detailLoading" class="py-8 text-center text-gray-400">正在加载详情...</div>
        <template v-else-if="nodeDetail">
        <div v-if="selectedNode.category === 'position'" class="border-t border-gray-200 pt-4 mb-4">
          <div class="detail-facts">
            <div><span>薪资</span><strong>{{ nodeDetail.salary || '暂无' }}</strong></div>
            <div><span>公司</span><strong>{{ nodeDetail.company || '暂无' }}</strong></div>
            <div><span>城市</span><strong>{{ nodeDetail.city || '暂无' }}</strong></div>
            <div><span>级别</span><strong>{{ nodeDetail.jobLevel || '暂无' }}</strong></div>
          </div>
          <h5 class="font-semibold text-gray-700 mb-2">职责摘要</h5>
          <p class="text-gray-600 text-sm whitespace-pre-line">{{ nodeDetail.summary || '暂无' }}</p>
          <div class="detail-group"><h5>必备技能</h5><div class="detail-tags"><span v-for="item in nodeDetail.requiredSkills" :key="`required-${item}`" class="required-tag">{{ item }}</span><em v-if="!nodeDetail.requiredSkills?.length">暂无</em></div></div>
          <div class="detail-group"><h5>加分技能</h5><div class="detail-tags"><span v-for="item in nodeDetail.preferredSkills" :key="`preferred-${item}`" class="preferred-tag">{{ item }}</span><em v-if="!nodeDetail.preferredSkills?.length">暂无</em></div></div>
        </div>
        <div v-else-if="selectedNode.category === 'skill'" class="border-t border-gray-200 pt-4 mb-4">
          <div class="detail-facts"><div><span>关联岗位数</span><strong>{{ nodeDetail.jobCount || 0 }} 个</strong></div><div><span>技能分类</span><strong>{{ nodeDetail.skillCategory || '其他' }}</strong></div></div>
          <div class="detail-group"><h5>热门岗位</h5><div class="detail-tags"><span v-for="item in nodeDetail.jobs" :key="item" class="position-tag">{{ item }}</span><em v-if="!nodeDetail.jobs?.length">暂无</em></div></div>
        </div>
        <div v-else-if="selectedNode.category === 'company'" class="border-t border-gray-200 pt-4 mb-4">
          <div class="detail-facts"><div><span>相关岗位数</span><strong>{{ nodeDetail.jobCount || 0 }} 个</strong></div></div>
          <div class="detail-group"><h5>涉及技能</h5><div class="detail-tags"><span v-for="item in nodeDetail.skills" :key="item" class="required-tag">{{ item }}</span><em v-if="!nodeDetail.skills?.length">暂无</em></div></div>
        </div>
        </template>
        <div v-else-if="selectedNode.description" class="border-t border-gray-200 pt-4 mb-4">
          <h5 class="font-semibold text-gray-700 mb-2">描述</h5>
          <p class="text-gray-600 text-sm">{{ selectedNode.description }}</p>
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 px-6 pb-6">
          <button class="btn-admin-outline" @click="detailModalVisible = false">关闭</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, defineAsyncComponent, nextTick, onMounted, onUnmounted, watch } from "vue";
import * as echarts from "echarts";
import { ElMessage, ElMessageBox } from "element-plus";
import { getFullGraph, getGraphStatistics, triggerSync } from "@/api/system/graph";
import request from "@/utils/request";

const props = defineProps({
  readonly: {
    type: Boolean,
    default: false
  }
});

const ThreeForceGraph = defineAsyncComponent(() => import("@/components/ThreeForceGraph.vue"));

const chartRef = ref(null);
const threeGraphRef = ref(null);
let chartInstance = null;
const viewMode = ref("2d");
const focusNodeId = ref("");
const selectedTypes = ref(["position", "skill", "company"]);
const detailModalVisible = ref(false);
const selectedNode = ref(null);
const nodeDetail = ref(null);
const detailLoading = ref(false);
const graphData = ref(null);
const viewGraphData = ref({ nodes: [], links: [], categories: [] });
const statistics = ref(null);
const loading = ref(false);
const syncing = ref(false);
let chartResizeObserver = null;
let chartResizeTimer = null;

const DEFAULT_POSITION_LIMIT = 200;
const positionLimit = ref(DEFAULT_POSITION_LIMIT);
const appliedPositionLimit = ref(DEFAULT_POSITION_LIMIT);
const showAllPositions = ref(false);

const statsPosition = computed(() => statistics.value?.positionCount || 0);
const statsSkill = computed(() => statistics.value?.skillCount || 0);
const statsCompany = computed(() => statistics.value?.companyCount || 0);
const statsRelation = computed(() => statistics.value?.relationCount || 0);
const visiblePositionCount = computed(() => (graphData.value?.nodes || []).filter(node => node.category === "position").length);
const syncBtnText = computed(() => syncing.value ? '同步中...' : '同步数据');

const setVisibleGraph = (nodes, links) => {
  viewGraphData.value = {
    nodes,
    links,
    categories: graphData.value?.categories || []
  };
  if (viewMode.value === "2d") nextTick(updateChart);
};

const applyTypeFilter = () => {
  if (!graphData.value) return;
  const nodes = (graphData.value.nodes || []).filter(node => selectedTypes.value.includes(node.category));
  const nodeIds = new Set(nodes.map(node => node.id || node.name));
  const links = (graphData.value.links || []).filter(link => nodeIds.has(link.source) && nodeIds.has(link.target));
  setVisibleGraph(nodes, links);
};

const setViewMode = async (mode) => {
  if (viewMode.value === mode) return;
  viewMode.value = mode;
  document.body.style.overflow = mode === "3d" ? "hidden" : "";
  await nextTick();
  if (mode === "2d") {
    updateChart();
    chartInstance?.resize();
  }
};

const resetThreeCamera = () => threeGraphRef.value?.resetCamera();

const handleGraphNodeClick = (node) => {
  const originalNode = (graphData.value?.nodes || []).find(item => (item.id || item.name) === node.id) || node;
  selectedNode.value = originalNode;
  nodeDetail.value = null;
  detailModalVisible.value = true;
  loadNodeDetail(originalNode);
};

// 技能多选搜索
const selectedSkills = ref([]);
const skillOptions = ref([]);
const skillSearchLoading = ref(false);

const searchSkillOptions = async (query) => {
  if (!query || query.trim().length === 0) { skillOptions.value = []; return; }
  skillSearchLoading.value = true;
  try {
    const res = await request({ url: '/knowledge-graph/admin/search-skill', method: 'get', params: { keyword: query, limit: 15 } });
    const list = (res.data || res) || [];
    skillOptions.value = list.map(item => ({ value: item.name, label: item.name + ' (' + (item.jobs?.length || 0) + '个岗位)' }));
  } catch (e) {
    skillOptions.value = [];
  } finally {
    skillSearchLoading.value = false;
  }
};

// 选中技能后过滤图谱：显示包含所有选中技能的所有岗位
const onSkillFilter = async () => {
  if (!graphData.value) return;
  focusNodeId.value = "";
  await loadGraphData("", selectedSkills.value);
  if (!selectedSkills.value.length) { applyTypeFilter(); return; }
  const skillSet = new Set(selectedSkills.value);
  const allLinks = graphData.value.links || [];
  const skillIds = new Set((graphData.value.nodes || [])
    .filter(n => n.category === "skill" && skillSet.has(n.name))
    .map(n => n.id || n.name));
  // 找出同时包含所有选中技能的岗位
  const jobSkillMap = {};
  allLinks.forEach(l => {
    if (!skillIds.has(l.target) && !skillSet.has(l.target)) return;
    if (!jobSkillMap[l.source]) jobSkillMap[l.source] = new Set();
    jobSkillMap[l.source].add(l.target);
  });
  const matchingJobs = Object.entries(jobSkillMap)
    .filter(([_, skills]) => skills.size === skillSet.size)
    .map(([id]) => id);
  const matchingJobsSet = new Set(matchingJobs);
  const relatedIds = new Set([...skillIds, ...matchingJobs]);
  const filteredLinks = allLinks.filter(l => matchingJobsSet.has(l.source) && (skillIds.has(l.target) || skillSet.has(l.target)));
  const filteredNodes = (graphData.value.nodes || []).filter(n => relatedIds.has(n.id || n.name));

  setVisibleGraph(filteredNodes, filteredLinks);
};

// 岗位搜索
const jobSearchKeyword = ref("");
const selectedJobLevel = ref("");
const jobLevelOptions = ["初级", "中级", "高级"];
const searchJobOptions = async (queryString, cb) => {
  if (!queryString || queryString.trim().length === 0) { cb([]); return; }
  try {
    const res = await request({ url: '/knowledge-graph/admin/search', method: 'get', params: { keyword: queryString, limit: 10, jobLevel: selectedJobLevel.value || undefined } });
    const list = ((res.data || res) || []).map(item => ({ id: item.id, value: item.name, skills: item.skills || [] }));
    cb(list);
  } catch (e) { cb([]); }
};

const onJobLevelChange = async () => {
  jobSearchKeyword.value = "";
  focusNodeId.value = "";
  await loadGraphData("", selectedSkills.value);
};

// 选中岗位，过滤图谱只显示该岗位及技能
const onJobSelect = async (item) => {
  if (!graphData.value) return;
  if (!item.id) return;
  const jobId = `job:${item.id}`;
  const loaded = (graphData.value.nodes || []).some(node => (node.id || node.name) === jobId);
  if (!loaded) await loadGraphData(item.id);
  const skillSet = new Set(item.skills || []);
  const allLinks = graphData.value.links || [];
  const relatedIds = new Set([jobId]);
  const filteredLinks = allLinks.filter(l => l.source === jobId && (skillSet.has(l.target) || skillSet.has(String(l.target).replace(/^skill:/, ""))));
  filteredLinks.forEach(l => relatedIds.add(l.target));
  const filteredNodes = (graphData.value.nodes || []).filter(n => relatedIds.has(n.id || n.name));
  setVisibleGraph(filteredNodes, filteredLinks);
  focusNodeId.value = "";
  nextTick(() => {
    focusNodeId.value = jobId;
    if (viewMode.value === "3d") threeGraphRef.value?.focusNode(jobId);
  });
};

// 重置回到完整图谱
const resetFilter = async () => {
  selectedTypes.value = ["position", "skill", "company"];
  selectedSkills.value = [];
  jobSearchKeyword.value = "";
  selectedJobLevel.value = "";
  focusNodeId.value = "";
  positionLimit.value = DEFAULT_POSITION_LIMIT;
  appliedPositionLimit.value = DEFAULT_POSITION_LIMIT;
  showAllPositions.value = false;
  await loadGraphData();
  if (viewMode.value === "3d") nextTick(resetThreeCamera);
};

const getCategoryLabel = (cat) => {
  const m = { position: "岗位", skill: "技能", company: "公司" };
  return m[cat] || cat;
};
const getNodeIcon = (cat) => {
  const m = { position: "岗", skill: "技", company: "公" };
  return m[cat] || "?";
};
const getNodeBgClass = (cat) => {
  const m = { position: "bg-blue-500", skill: "bg-green-500", company: "bg-purple-500" };
  return m[cat] || "bg-gray-500";
};

// 兼容后端服务未重启时返回的旧格式，并统一节点与关系 ID。
const normalizeGraphData = (data) => {
  if (!data) return data;
  const nodes = (data.nodes || []).map(node => ({
    ...node,
    id: node.id || `${node.category}:${node.name}`
  }));
  const links = (data.links || []).map(link => ({
    ...link,
    source: String(link.source).includes(":") ? link.source : `position:${link.source}`,
    target: String(link.target).includes(":")
      ? link.target
      : `${link.label === "BELONGS_TO" ? "company" : "skill"}:${link.target}`
  }));
  return { ...data, nodes, links };
};

const loadGraphData = async (focusJobId = "", skillNames = []) => {
  loading.value = true;
  try {
    const [graphRes, statsRes] = await Promise.all([
      getFullGraph({
        categories: selectedTypes.value.join(","),
        positionLimit: appliedPositionLimit.value,
        showAll: showAllPositions.value,
        focusJobId: focusJobId || undefined,
        skills: skillNames.length ? skillNames.join(",") : undefined,
        jobLevel: selectedJobLevel.value || undefined
      }),
      getGraphStatistics()
    ]);
    graphData.value = normalizeGraphData(graphRes.data || graphRes);
    statistics.value = statsRes.data || statsRes;
    applyTypeFilter();

    // 先显示容器，再初始化 ECharts，否则 v-show 会让初始化尺寸变成 0。
    loading.value = false;
    await nextTick();
    if (chartRef.value && graphData.value && graphData.value.nodes && graphData.value.nodes.length > 0) {
      if (!chartInstance) {
        chartInstance = echarts.init(chartRef.value);
        chartInstance.on("click", function(params) {
          if (params.dataType === "node") {
            var node = (graphData.value.nodes || []).find(function(n) { return (n.id || n.name) === (params.data && params.data.id); });
            if (node) handleGraphNodeClick(node);
          }
        });
      }
      updateChart();
      if (!chartResizeObserver && window.ResizeObserver) {
        chartResizeObserver = new ResizeObserver(function() {
          if (chartInstance && chartRef.value && chartRef.value.clientWidth > 0) {
            chartInstance.resize();
          }
        });
        chartResizeObserver.observe(chartRef.value);
      }
      clearTimeout(chartResizeTimer);
      chartResizeTimer = setTimeout(function() {
        if (chartInstance && chartRef.value && chartRef.value.clientWidth > 0) {
          chartInstance.resize();
        }
      }, 180);
    }
  } catch (err) {
    console.error("Failed to load graph:", err);
    ElMessage.warning("图谱加载失败，请确认Neo4j已启用并完成同步");
  } finally { loading.value = false; }
};

const applyPositionLimit = async () => {
  const total = statsPosition.value || positionLimit.value || DEFAULT_POSITION_LIMIT;
  const nextLimit = Math.max(1, Math.min(Number(positionLimit.value) || DEFAULT_POSITION_LIMIT, total));
  positionLimit.value = nextLimit;
  appliedPositionLimit.value = nextLimit;
  showAllPositions.value = false;
  selectedSkills.value = [];
  jobSearchKeyword.value = "";
  focusNodeId.value = "";
  await loadGraphData();
};

const toggleAllPositions = async () => {
  if (showAllPositions.value) {
    positionLimit.value = DEFAULT_POSITION_LIMIT;
    appliedPositionLimit.value = DEFAULT_POSITION_LIMIT;
    showAllPositions.value = false;
    await loadGraphData();
    return;
  }
  try {
    await ElMessageBox.confirm(
      `将加载全部 ${statsPosition.value || ''} 个岗位及其关联关系，节点较多时可能出现卡顿，是否继续？`,
      "显示全部岗位",
      { type: "warning", confirmButtonText: "继续加载", cancelButtonText: "取消" }
    );
    showAllPositions.value = true;
    selectedSkills.value = [];
    jobSearchKeyword.value = "";
    focusNodeId.value = "";
    await loadGraphData();
  } catch (error) {
    if (error !== "cancel" && error !== "close") ElMessage.error("加载全部岗位失败");
  }
};

const loadNodeDetail = async (node) => {
  detailLoading.value = true;
  try {
    const key = node.category === 'position' && node.id ? String(node.id).replace(/^job:/, '') : node.name;
    const res = await request({ url: '/knowledge-graph/admin/node-detail', method: 'get', params: { category: node.category, key } });
    nodeDetail.value = res.data || res;
  } catch (e) {
    ElMessage.warning('节点详情加载失败');
  } finally {
    detailLoading.value = false;
  }
};

const handleSync = async () => {
  syncing.value = true;
  try {
    await triggerSync();
    ElMessage.success("同步完成，正在刷新图谱...");
    await loadGraphData();
  } catch (err) {
    ElMessage.error("同步失败，请检查Neo4j连接");
  } finally { syncing.value = false; }
};

const updateChart = () => {
  if (!chartInstance || !viewGraphData.value) return;
  var data = viewGraphData.value;
  var nodes = data.nodes || [];
  var links = data.links || [];
  var categories = data.categories || [];
  var filteredNodes = nodes.filter(function(n) { return selectedTypes.value.includes(n.category); });
  var filteredNames = new Set(filteredNodes.map(function(n) { return n.id || n.name; }));
  var filteredLinks = links.filter(function(l) {
    return filteredNames.has(l.source) && filteredNames.has(l.target);
  });

  var catMap = {};
  var catList = [];
  categories.forEach(function(c, idx) {
    var name = c.name || c;
    var color = c.itemStyleColor || "#3B82F6";
    catMap[name] = idx;
    catList.push({ name: name, itemStyle: { color: color } });
  });

  var option = {
    backgroundColor: "#ffffff",
    tooltip: {
      trigger: "item",
      formatter: function(p) {
        if (p.dataType === "node") {
          var cat = p.data.category || "";
          return "<div style=\"padding:8px;max-width:200px\"><div style=\"font-weight:bold;margin-bottom:4px;font-size:14px\">" + p.name + "</div><div style=\"color:#666;font-size:12px\">" + getCategoryLabel(cat) + "</div></div>";
        }
        return "";
      }
    },
    legend: [{
      data: catList.map(function(c) { return c.name; }),
      orient: "horizontal", top: 10, right: 20, itemGap: 20,
      textStyle: { fontSize: 12 }
    }],
    series: [{
      type: "graph", layout: "force", animation: true,
      data: filteredNodes.map(function(node) {
        return {
          id: node.id || `${node.category}:${node.name}`,
          name: node.name,
          category: catMap[node.category] !== undefined ? catMap[node.category] : 0,
          symbolSize: node.symbolSize || 30,
          itemStyle: { borderColor: "#fff", borderWidth: 2, shadowBlur: 10, shadowColor: "rgba(0,0,0,0.1)" },
          label: { show: true, fontSize: 11, fontWeight: "600", color: "#374151" },
          emphasis: { label: { fontSize: 13, fontWeight: "bold" } }
        };
      }),
      links: filteredLinks.map(function(link) {
        return {
          source: link.source, target: link.target,
          lineStyle: { color: "#CBD5E1", width: 1.5, curveness: 0.2, opacity: 0.6 },
          emphasis: { lineStyle: { width: 3, opacity: 1 } }
        };
      }),
      categories: catList,
      roam: true, draggable: true,
      force: { repulsion: 400, gravity: 0.1, edgeLength: [100, 200], layoutAnimation: true }
    }]
  };

  chartInstance.setOption(option, true);
};

const handleResize = function() {
  if (chartInstance && chartRef.value && chartRef.value.clientWidth > 0) chartInstance.resize();
};

watch(selectedTypes, function() {
  focusNodeId.value = "";
  selectedSkills.value = [];
  jobSearchKeyword.value = "";
  applyTypeFilter();
}, { deep: true });

onMounted(function() {
  loadGraphData();
  window.addEventListener("resize", handleResize);
});

onUnmounted(function() {
  document.body.style.overflow = "";
  window.removeEventListener("resize", handleResize);
  if (chartResizeObserver) {
    chartResizeObserver.disconnect();
    chartResizeObserver = null;
  }
  clearTimeout(chartResizeTimer);
  if (chartInstance) chartInstance.dispose();
});
</script>

<style scoped>
.admin-page-container { space-y: 1.5rem; }
.stat-card { background: white; border-radius: 0.75rem; padding: 1.25rem; display: flex; align-items: center; gap: 1rem; box-shadow: 0 1px 2px rgba(0,0,0,0.05); border: 1px solid #f3f4f6; }
.stat-icon { width: 3rem; height: 3rem; border-radius: 0.5rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-content { flex: 1; min-width: 0; }
.stat-label { color: #6b7280; font-size: 0.875rem; }
.stat-value { font-size: 1.5rem; font-weight: bold; color: #1f2937; margin-top: 0.25rem; }
.admin-card { background: white; border-radius: 0.75rem; box-shadow: 0 1px 2px rgba(0,0,0,0.05); border: 1px solid #f3f4f6; overflow: hidden; }
.admin-card-header { padding: 1rem 1.5rem; border-bottom: 1px solid #f3f4f6; display: flex; flex-direction: column; align-items: stretch; gap: 12px; }
.toolbar-primary, .toolbar-secondary { width: 100%; min-width: 0; display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.title-and-mode, .toolbar-actions, .search-group, .type-filter-group, .position-limit-group { display: flex; align-items: center; }
.title-and-mode { gap: 14px; flex-shrink: 0; }
.title-and-mode h3 { margin: 0; white-space: nowrap; }
.toolbar-actions { justify-content: flex-end; gap: 8px; flex-wrap: wrap; }
.search-group { min-width: 0; gap: 8px; }
.type-filter-group { justify-content: flex-end; gap: 8px; flex-shrink: 0; }
.position-limit-group { gap: 6px; padding-right: 10px; border-right: 1px solid #e5e7eb; color: #6b7280; font-size: 0.875rem; white-space: nowrap; }
.position-limit-group :deep(.el-input-number) { width: 112px; }
.type-filter-group :deep(.el-checkbox-group) { display: flex; align-items: center; gap: 8px; }
.type-filter-group :deep(.el-checkbox) { margin-right: 0; }
.view-switch { display: inline-grid; grid-template-columns: repeat(2, 42px); height: 34px; padding: 3px; border: 1px solid #dbe3ee; border-radius: 6px; background: #f4f7fb; }
.view-switch button { border: 0; border-radius: 4px; color: #64748b; background: transparent; font-size: 12px; font-weight: 700; cursor: pointer; }
.view-switch button.active { color: #ffffff; background: #2563eb; box-shadow: 0 1px 2px rgba(37, 99, 235, 0.24); }
.admin-card-body { padding: 1.5rem; }
.btn-admin-outline { border: 1px solid #e5e7eb; color: #374151; padding: 0.5rem 1rem; border-radius: 0.5rem; transition: background-color 0.15s; font-weight: 500; font-size: 0.875rem; cursor: pointer; background: white; }
.btn-admin-outline:hover { background: #f9fafb; }
.btn-admin-outline:disabled { opacity: 0.5; cursor: not-allowed; }
.graph-container { width: 100%; height: 600px; }
.graph-container-3d { height: 100%; min-height: 0; }
.graph-3d-fullscreen { position: fixed; inset: 0; z-index: 3000; display: flex; flex-direction: column; border: 0; border-radius: 0; background: #ffffff; }
.graph-3d-fullscreen .admin-card-header { position: relative; z-index: 3; flex-shrink: 0; background: #ffffff; }
.graph-3d-fullscreen .admin-card-body { flex: 1; min-height: 0; background: #ffffff; }
.graph-search { width: 220px; flex: 0 0 220px; }
.job-search { width: 370px; flex: 0 0 370px; }
.job-level-search { width: 90px; flex: 0 0 90px; }
.relation-count { padding-left: 0.75rem; border-left: 1px solid #e5e7eb; color: #6b7280; font-size: 0.875rem; white-space: nowrap; }
.search-item { display: flex; flex-direction: column; gap: 2px; }
.search-item strong { font-size: 14px; }
.search-skills { font-size: 12px; color: #909399; }
.detail-facts { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 10px; margin-bottom: 18px; }
.detail-facts > div { min-width: 0; padding: 10px; border: 1px solid #ebeef5; border-radius: 6px; background: #fafafa; }
.detail-facts span { display: block; color: #909399; font-size: 12px; }
.detail-facts strong { display: block; margin-top: 5px; color: #303133; font-size: 13px; overflow-wrap: anywhere; }
.detail-group { margin-top: 18px; }
.detail-group h5 { margin: 0 0 9px; color: #606266; font-size: 14px; }
.detail-tags { display: flex; flex-wrap: wrap; gap: 7px; }
.detail-tags span { max-width: 100%; padding: 4px 8px; border-radius: 4px; font-size: 12px; overflow-wrap: anywhere; }
.detail-tags em { color: #a8abb2; font-size: 12px; font-style: normal; }
.required-tag { color: #2563eb; background: #eff6ff; border: 1px solid #bfdbfe; }
.preferred-tag { color: #047857; background: #ecfdf5; border: 1px solid #a7f3d0; }
.position-tag { color: #606266; background: #f4f4f5; border: 1px solid #dcdfe6; }
@keyframes spin { to { transform: rotate(360deg); } }
.animate-spin { animation: spin 1s linear infinite; }

@media (max-width: 1180px) {
  .toolbar-secondary { align-items: stretch; flex-direction: column; gap: 10px; }
  .search-group, .type-filter-group { width: 100%; }
  .type-filter-group { justify-content: flex-start; }
}

@media (max-width: 720px) {
  .admin-card-header { padding: 12px; }
  .toolbar-primary { align-items: stretch; flex-direction: column; gap: 10px; }
  .title-and-mode { width: 100%; justify-content: space-between; }
  .toolbar-actions { width: 100%; justify-content: flex-start; }
  .search-group { width: 100%; }
  .graph-search, .job-search, .job-level-search { flex: 1 1 0; width: calc(33.333% - 6px); }
  .type-filter-group { align-items: flex-start; flex-wrap: wrap; }
  .position-limit-group { width: 100%; padding-right: 0; padding-bottom: 8px; border-right: 0; border-bottom: 1px solid #e5e7eb; flex-wrap: wrap; }
  .type-filter-group :deep(.el-checkbox-group) { flex-wrap: wrap; }
  .relation-count { padding-left: 0; border-left: 0; }
  .detail-facts { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .graph-container { height: 520px; }
  .graph-3d-fullscreen .graph-container { height: 100%; }
}
</style>
