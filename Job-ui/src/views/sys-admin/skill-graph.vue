<template>
  <div class="admin-page-container">
    <div class="grid grid-cols-4 gap-4 mb-6">
      <div class="stat-card">
        <div class="stat-icon bg-blue-100">
          <svg class="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 13.255A23.931 23.931 0 0112 15c-3.183 0-6.22-.62-9-1.745M16 6V4a2 2 0 00-2-2h-4a2 2 0 00-2 2v2m4 6h.01M5 20h14a2 2 0 002-2V8a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">岗位节点</p>
          <p class="stat-value">{{ statsPosition }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-green-100">
          <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">技能节点</p>
          <p class="stat-value">{{ statsSkill }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-purple-100">
          <svg class="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">公司节点</p>
          <p class="stat-value">{{ statsCompany }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-orange-100">
          <svg class="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">关联关系</p>
          <p class="stat-value">{{ statsRelation }}</p>
        </div>
      </div>
    </div>

    <div class="admin-card">
      <div class="admin-card-header">
        <h3 class="text-lg font-bold text-gray-800">岗位—能力关系图谱</h3>
        <div class="flex items-center gap-4 flex-wrap">
          <!-- 搜索区 -->
          <div class="flex items-center gap-2 search-group">
            <el-select
              v-model="selectedSkills"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="搜索能力节点"
              :remote-method="searchSkillOptions"
              :loading="skillSearchLoading"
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
              clearable
              class="job-search"
              @select="onJobSelect"
            />
          </div>
          <div class="flex items-center gap-2">
            <span class="text-sm text-gray-500">显示类型：</span>
            <el-checkbox-group v-model="selectedTypes">
              <el-checkbox label="position" border>岗位</el-checkbox>
              <el-checkbox label="skill" border>技能</el-checkbox>
              <el-checkbox label="company" border>公司</el-checkbox>
            </el-checkbox-group>
          </div>
          <button class="btn-admin-outline flex items-center gap-1" @click="resetFilter">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
            </svg>
            重置
          </button>
          <button class="btn-admin-outline flex items-center gap-1" @click="handleSync" :disabled="syncing">
            <svg class="w-4 h-4" :class="{ 'animate-spin': syncing }" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
            </svg>
            {{ syncBtnText }}
          </button>
        </div>
      </div>

      <div class="admin-card-body p-0">
        <div v-show="loading" class="flex items-center justify-center graph-container">
          <div class="text-gray-400">加载图谱数据中...</div>
        </div>
        <div v-show="!loading && (!graphData || !graphData.nodes || graphData.nodes.length === 0)" class="flex flex-col items-center justify-center graph-container text-gray-400">
          <p class="text-lg mb-2">暂无图谱数据</p>
          <p class="text-sm mb-4">请先同步岗位与能力数据到 Neo4j 图谱</p>
          <button class="btn-admin-outline" @click="handleSync" :disabled="syncing">立即同步</button>
        </div>
        <div ref="chartRef" class="graph-container" v-show="!loading && graphData && graphData.nodes && graphData.nodes.length > 0"></div>
      </div>
    </div>

    <el-dialog title="节点详情" v-model="detailModalVisible" width="500px" :show-close="false">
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
        <div v-if="selectedNode.description" class="border-t border-gray-200 pt-4 mb-4">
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
import { ref, computed, nextTick, onMounted, onUnmounted, watch } from "vue";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import { getFullGraph, getGraphStatistics, triggerSync } from "@/api/system/graph";
import request from "@/utils/request";

const chartRef = ref(null);
let chartInstance = null;
const selectedTypes = ref(["position", "skill", "company"]);
const detailModalVisible = ref(false);
const selectedNode = ref(null);
const graphData = ref(null);
const statistics = ref(null);
const loading = ref(false);
const syncing = ref(false);

const statsPosition = computed(() => statistics.value?.positionCount || 0);
const statsSkill = computed(() => statistics.value?.skillCount || 0);
const statsCompany = computed(() => statistics.value?.companyCount || 0);
const statsRelation = computed(() => statistics.value?.relationCount || 0);
const syncBtnText = computed(() => syncing.value ? '同步中...' : '同步数据');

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
const onSkillFilter = () => {
  if (!graphData.value || !chartInstance) return;
  if (!selectedSkills.value.length) { updateChart(); return; }
  const skillSet = new Set(selectedSkills.value);
  const allLinks = graphData.value.links || [];
  // 找出同时包含所有选中技能的岗位
  const jobSkillMap = {};
  allLinks.forEach(l => {
    if (!skillSet.has(l.target)) return;
    if (!jobSkillMap[l.source]) jobSkillMap[l.source] = new Set();
    jobSkillMap[l.source].add(l.target);
  });
  const matchingJobs = Object.entries(jobSkillMap)
    .filter(([_, skills]) => skills.size === skillSet.size)
    .map(([name]) => name);
  const matchingJobsSet = new Set(matchingJobs);
  const relatedNames = new Set([...skillSet, ...matchingJobs]);
  const filteredLinks = allLinks.filter(l => matchingJobsSet.has(l.source) && skillSet.has(l.target));
  const filteredNodes = (graphData.value.nodes || []).filter(n => relatedNames.has(n.name));

  const categories = graphData.value.categories || [];
  const catMap = {}; const catList = [];
  categories.forEach((c, idx) => { catMap[c.name || c] = idx; catList.push({ name: c.name || c, itemStyle: { color: c.itemStyleColor || "#3B82F6" } }); });

  chartInstance.setOption({
    series: [{ type: "graph", layout: "force", roam: true, draggable: true,
      data: filteredNodes.map(n => ({ name: n.name, category: catMap[n.category] !== undefined ? catMap[n.category] : 0,
        symbolSize: n.symbolSize || 30, itemStyle: { borderColor: "#fff", borderWidth: 2 },
        label: { show: true, fontSize: 11, fontWeight: "600" } })),
      links: filteredLinks.map(l => ({ source: l.source, target: l.target,
        lineStyle: { color: "#409eff", width: 2, curveness: 0.2 } })),
      categories: catList, force: { repulsion: 300, gravity: 0.15, edgeLength: [80, 180] }
    }]
  }, true);
};

// 岗位搜索
const jobSearchKeyword = ref("");
const searchJobOptions = async (queryString, cb) => {
  if (!queryString || queryString.trim().length === 0) { cb([]); return; }
  try {
    const res = await request({ url: '/knowledge-graph/admin/search', method: 'get', params: { keyword: queryString, limit: 10 } });
    const list = ((res.data || res) || []).map(item => ({ value: item.name, skills: item.skills || [] }));
    cb(list);
  } catch (e) { cb([]); }
};

// 选中岗位，过滤图谱只显示该岗位及技能
const onJobSelect = (item) => {
  if (!graphData.value || !chartInstance) return;
  const jobName = item.value;
  const skillSet = new Set(item.skills || []);
  const allLinks = graphData.value.links || [];
  const relatedNames = new Set([jobName]);
  const filteredLinks = allLinks.filter(l => l.source === jobName && skillSet.has(l.target));
  filteredLinks.forEach(l => relatedNames.add(l.target));
  const filteredNodes = (graphData.value.nodes || []).filter(n => relatedNames.has(n.name));
  const categories = graphData.value.categories || [];
  const catMap = {}; const catList = [];
  categories.forEach((c, idx) => { catMap[c.name || c] = idx; catList.push({ name: c.name || c, itemStyle: { color: c.itemStyleColor || "#3B82F6" } }); });
  chartInstance.setOption({
    series: [{ type: "graph", layout: "force", roam: true, draggable: true,
      data: filteredNodes.map(n => ({ name: n.name, category: catMap[n.category] !== undefined ? catMap[n.category] : 0,
        symbolSize: n.symbolSize || 30, itemStyle: { borderColor: "#fff", borderWidth: 2 },
        label: { show: true, fontSize: 11, fontWeight: "600" } })),
      links: filteredLinks.map(l => ({ source: l.source, target: l.target,
        lineStyle: { color: "#409eff", width: 2, curveness: 0.2 } })),
      categories: catList, force: { repulsion: 300, gravity: 0.15, edgeLength: [80, 180] }
    }]
  }, true);
};

// 重置回到完整图谱
const resetFilter = () => {
  selectedTypes.value = ["position", "skill", "company"];
  selectedSkills.value = [];
  jobSearchKeyword.value = "";
  updateChart();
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

const loadGraphData = async () => {
  loading.value = true;
  try {
    const [graphRes, statsRes] = await Promise.all([
      getFullGraph({ categories: selectedTypes.value.join(",") }),
      getGraphStatistics()
    ]);
    graphData.value = graphRes.data || graphRes;
    statistics.value = statsRes.data || statsRes;
    await nextTick();
    if (chartRef.value && graphData.value && graphData.value.nodes && graphData.value.nodes.length > 0) {
      if (!chartInstance) {
        chartInstance = echarts.init(chartRef.value);
        chartInstance.on("click", function(params) {
          if (params.dataType === "node") {
            var node = (graphData.value.nodes || []).find(function(n) { return n.name === params.name; });
            if (node) { selectedNode.value = node; detailModalVisible.value = true; }
          }
        });
      }
      updateChart();
    }
  } catch (err) {
    console.error("Failed to load graph:", err);
    ElMessage.warning("图谱加载失败，请确认Neo4j已启用并完成同步");
  } finally { loading.value = false; }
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
  if (!chartInstance || !graphData.value) return;
  var data = graphData.value;
  var nodes = data.nodes || [];
  var links = data.links || [];
  var categories = data.categories || [];
  var filteredNodes = nodes.filter(function(n) { return selectedTypes.value.includes(n.category); });
  var filteredNames = new Set(filteredNodes.map(function(n) { return n.name; }));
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

watch(selectedTypes, function() { updateChart(); }, { deep: true });

onMounted(function() {
  loadGraphData();
  window.addEventListener("resize", handleResize);
});

onUnmounted(function() {
  window.removeEventListener("resize", handleResize);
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
.admin-card-header { padding: 1.25rem 1.5rem; border-bottom: 1px solid #f3f4f6; display: flex; align-items: center; justify-content: space-between; }
.admin-card-body { padding: 1.5rem; }
.btn-admin-outline { border: 1px solid #e5e7eb; color: #374151; padding: 0.5rem 1rem; border-radius: 0.5rem; transition: background-color 0.15s; font-weight: 500; font-size: 0.875rem; cursor: pointer; background: white; }
.btn-admin-outline:hover { background: #f9fafb; }
.btn-admin-outline:disabled { opacity: 0.5; cursor: not-allowed; }
.graph-container { width: 100%; height: 600px; }
.graph-search { width: 280px; }
.job-search { width: 180px; }
.search-group { flex-shrink: 0; }
.search-item { display: flex; flex-direction: column; gap: 2px; }
.search-item strong { font-size: 14px; }
.search-skills { font-size: 12px; color: #909399; }
@keyframes spin { to { transform: rotate(360deg); } }
.animate-spin { animation: spin 1s linear infinite; }
</style>
