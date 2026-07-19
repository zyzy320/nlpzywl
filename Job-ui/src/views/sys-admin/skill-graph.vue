<template>
  <div class="admin-page-container">
    <div class="flex items-center justify-between mb-6">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">技能图谱</h2>
        <p class="text-gray-500 mt-1">可视化展示技能与岗位的关联关系</p>
      </div>
    </div>

    <div class="admin-card">
      <div class="admin-card-header flex items-center justify-between">
        <h3 class="text-lg font-bold text-gray-800">技能关系图谱</h3>
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-2">
            <span class="text-sm text-gray-500">显示类型：</span>
            <el-checkbox-group v-model="selectedTypes">
              <el-checkbox label="position" border>岗位</el-checkbox>
              <el-checkbox label="skill" border>技能</el-checkbox>
              <el-checkbox label="company" border>公司</el-checkbox>
              <el-checkbox label="industry" border>行业</el-checkbox>
            </el-checkbox-group>
          </div>
          <div class="flex items-center gap-2">
            <span class="text-sm text-gray-500">筛选行业：</span>
            <el-select v-model="selectedIndustry" placeholder="选择行业" multiple class="w-48">
              <el-option label="互联网" value="互联网" />
              <el-option label="金融" value="金融" />
              <el-option label="制造业" value="制造业" />
              <el-option label="教育" value="教育" />
              <el-option label="医疗" value="医疗" />
            </el-select>
          </div>
          <button 
            class="btn-admin-outline flex items-center gap-1"
            @click="resetFilter"
          >
            <i class="fa fa-refresh"></i>
            重置
          </button>
        </div>
      </div>

      <div class="admin-card-body p-0">
        <div ref="chartRef" class="graph-container"></div>
      </div>
    </div>

    <div class="grid grid-cols-4 gap-4 mt-6">
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-lg bg-blue-100 flex items-center justify-center">
              <span class="text-blue-600 font-bold">P</span>
            </div>
            <div>
              <p class="text-gray-500 text-xs">岗位节点</p>
              <p class="text-xl font-bold text-gray-800">{{ positionCount }}</p>
            </div>
          </div>
        </div>
      </div>
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-lg bg-green-100 flex items-center justify-center">
              <span class="text-green-600 font-bold">S</span>
            </div>
            <div>
              <p class="text-gray-500 text-xs">技能节点</p>
              <p class="text-xl font-bold text-gray-800">{{ skillCount }}</p>
            </div>
          </div>
        </div>
      </div>
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-lg bg-purple-100 flex items-center justify-center">
              <span class="text-purple-600 font-bold">C</span>
            </div>
            <div>
              <p class="text-gray-500 text-xs">公司节点</p>
              <p class="text-xl font-bold text-gray-800">{{ companyCount }}</p>
            </div>
          </div>
        </div>
      </div>
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-lg bg-orange-100 flex items-center justify-center">
              <span class="text-orange-600 font-bold">E</span>
            </div>
            <div>
              <p class="text-gray-500 text-xs">关联关系</p>
              <p class="text-xl font-bold text-gray-800">{{ relationCount }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      title="节点详情"
      v-model="detailModalVisible"
      width="500px"
    >
      <div v-if="selectedNode" class="space-y-4">
        <div class="flex items-center gap-3">
          <div :class="['w-12 h-12 rounded-full flex items-center justify-center text-white font-bold', getNodeBgClass(selectedNode.category)]">
            {{ getNodeIcon(selectedNode.category) }}
          </div>
          <div>
            <h4 class="text-lg font-bold text-gray-800">{{ selectedNode.name }}</h4>
            <p class="text-gray-500 text-sm">{{ getCategoryLabel(selectedNode.category) }}</p>
          </div>
        </div>
        
        <div v-if="selectedNode.description" class="border-t border-gray-200 pt-4">
          <h5 class="font-semibold text-gray-700 mb-2">描述</h5>
          <p class="text-gray-600">{{ selectedNode.description }}</p>
        </div>

        <div v-if="selectedNode.related && selectedNode.related.length > 0" class="border-t border-gray-200 pt-4">
          <h5 class="font-semibold text-gray-700 mb-2">关联节点</h5>
          <div class="flex flex-wrap gap-2">
            <span 
              v-for="related in selectedNode.related" 
              :key="related"
              class="admin-badge bg-gray-100 text-gray-600"
            >
              {{ related }}
            </span>
          </div>
        </div>

        <div v-if="selectedNode.count" class="border-t border-gray-200 pt-4">
          <h5 class="font-semibold text-gray-700 mb-2">统计信息</h5>
          <div class="grid grid-cols-2 gap-4">
            <div class="bg-gray-50 rounded-lg p-3">
              <p class="text-gray-500 text-xs">关联数量</p>
              <p class="text-xl font-bold text-gray-800">{{ selectedNode.count }}</p>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from "vue";
import * as echarts from "echarts";
import { ElMessage, ElDialog, ElButton, ElCheckboxGroup, ElCheckbox, ElSelect, ElOption } from "element-plus";

const chartRef = ref(null);
let chartInstance = null;

const selectedTypes = ref(["position", "skill", "company", "industry"]);
const selectedIndustry = ref([]);
const detailModalVisible = ref(false);
const selectedNode = ref(null);

const nodeData = ref([
  { id: "ai_engineer", name: "AI算法工程师", category: "position", description: "负责AI算法研发", related: ["Python", "机器学习", "深度学习", "NLP"], count: 15 },
  { id: "frontend", name: "前端开发", category: "position", description: "负责Web前端开发", related: ["Vue", "React", "JavaScript", "TypeScript"], count: 28 },
  { id: "backend", name: "后端开发", category: "position", description: "负责服务端开发", related: ["Java", "Go", "数据库", "微服务"], count: 32 },
  { id: "data_analyst", name: "数据分析师", category: "position", description: "负责数据分析", related: ["Python", "SQL", "数据可视化", "统计学"], count: 18 },
  { id: "python", name: "Python", category: "skill", description: "Python编程语言", related: ["AI算法工程师", "数据分析师", "后端开发"], count: 45 },
  { id: "java", name: "Java", category: "skill", description: "Java编程语言", related: ["后端开发"], count: 35 },
  { id: "vue", name: "Vue", category: "skill", description: "Vue.js框架", related: ["前端开发"], count: 22 },
  { id: "react", name: "React", category: "skill", description: "React框架", related: ["前端开发"], count: 20 },
  { id: "ml", name: "机器学习", category: "skill", description: "机器学习技术", related: ["AI算法工程师"], count: 18 },
  { id: "deep_learning", name: "深度学习", category: "skill", description: "深度学习技术", related: ["AI算法工程师"], count: 15 },
  { id: "sql", name: "SQL", category: "skill", description: "数据库查询语言", related: ["数据分析师", "后端开发"], count: 38 },
  { id: "bytedance", name: "字节跳动", category: "company", description: "字节跳动科技", related: ["AI算法工程师", "前端开发"], count: 8 },
  { id: "alibaba", name: "阿里巴巴", category: "company", description: "阿里巴巴集团", related: ["前端开发", "后端开发"], count: 12 },
  { id: "tencent", name: "腾讯", category: "company", description: "腾讯科技", related: ["AI算法工程师", "后端开发"], count: 10 },
  { id: "internet", name: "互联网", category: "industry", description: "互联网行业", related: ["字节跳动", "阿里巴巴", "腾讯"], count: 30 },
  { id: "finance", name: "金融", category: "industry", description: "金融行业", related: ["数据分析师"], count: 15 },
]);

const linkData = ref([
  { source: "ai_engineer", target: "python" },
  { source: "ai_engineer", target: "ml" },
  { source: "ai_engineer", target: "deep_learning" },
  { source: "frontend", target: "vue" },
  { source: "frontend", target: "react" },
  { source: "backend", target: "java" },
  { source: "backend", target: "sql" },
  { source: "data_analyst", target: "python" },
  { source: "data_analyst", target: "sql" },
  { source: "bytedance", target: "ai_engineer" },
  { source: "bytedance", target: "frontend" },
  { source: "alibaba", target: "frontend" },
  { source: "alibaba", target: "backend" },
  { source: "tencent", target: "ai_engineer" },
  { source: "tencent", target: "backend" },
  { source: "internet", target: "bytedance" },
  { source: "internet", target: "alibaba" },
  { source: "internet", target: "tencent" },
  { source: "finance", target: "data_analyst" },
]);

const positionCount = computed(() => nodeData.value.filter(n => n.category === "position").length);
const skillCount = computed(() => nodeData.value.filter(n => n.category === "skill").length);
const companyCount = computed(() => nodeData.value.filter(n => n.category === "company").length);
const relationCount = computed(() => linkData.value.length);

const getCategoryLabel = (category) => {
  const labels = {
    position: "岗位",
    skill: "技能",
    company: "公司",
    industry: "行业"
  };
  return labels[category] || category;
};

const getNodeIcon = (category) => {
  const icons = {
    position: "P",
    skill: "S",
    company: "C",
    industry: "I"
  };
  return icons[category] || "?";
};

const getNodeBgClass = (category) => {
  const classes = {
    position: "bg-blue-500",
    skill: "bg-green-500",
    company: "bg-purple-500",
    industry: "bg-orange-500"
  };
  return classes[category] || "bg-gray-500";
};

const initChart = () => {
  if (!chartRef.value) return;
  
  chartInstance = echarts.init(chartRef.value);
  updateChart();
  
  chartInstance.on("click", (params) => {
    if (params.dataType === "node") {
      const node = nodeData.value.find(n => n.name === params.name);
      if (node) {
        selectedNode.value = node;
        detailModalVisible.value = true;
      }
    }
  });
};

const updateChart = () => {
  if (!chartInstance) return;

  const filteredNodes = nodeData.value.filter(n => selectedTypes.value.includes(n.category));
  
  const links = linkData.value.filter(link => {
    const sourceNode = nodeData.value.find(n => n.id === link.source);
    const targetNode = nodeData.value.find(n => n.id === link.target);
    return selectedTypes.value.includes(sourceNode?.category) && selectedTypes.value.includes(targetNode?.category);
  });

  const categories = [
    { name: "岗位", itemStyle: { color: "#3B82F6" } },
    { name: "技能", itemStyle: { color: "#22C55E" } },
    { name: "公司", itemStyle: { color: "#A855F7" } },
    { name: "行业", itemStyle: { color: "#F97316" } }
  ];

  const option = {
    backgroundColor: "#ffffff",
    tooltip: {
      trigger: "item",
      formatter: (params) => {
        if (params.dataType === "node") {
          return `<div style="padding: 8px;">
            <div style="font-weight: bold; margin-bottom: 4px;">${params.name}</div>
            <div style="color: #666;">${getCategoryLabel(params.data.category)}</div>
          </div>`;
        }
        return "";
      }
    },
    legend: [
      {
        data: ["岗位", "技能", "公司", "行业"],
        orient: "horizontal",
        top: 10,
        right: 20
      }
    ],
    series: [
      {
        type: "graph",
        layout: "force",
        animation: true,
        data: filteredNodes.map(node => ({
          name: node.name,
          category: ["岗位", "技能", "公司", "行业"].indexOf(getCategoryLabel(node.category)),
          symbolSize: node.category === "industry" ? 45 : node.category === "company" ? 35 : 25,
          itemStyle: {
            color: ["#3B82F6", "#22C55E", "#A855F7", "#F97316"][["岗位", "技能", "公司", "行业"].indexOf(getCategoryLabel(node.category))],
            borderColor: "#fff",
            borderWidth: 2
          },
          label: {
            show: true,
            fontSize: 12,
            fontWeight: "bold"
          },
          category: node.category
        })),
        links: links.map(link => ({
          source: nodeData.value.find(n => n.id === link.source)?.name,
          target: nodeData.value.find(n => n.id === link.target)?.name,
          lineStyle: {
            color: "#CBD5E1",
            width: 1.5,
            curveness: 0.2
          }
        })),
        categories: categories,
        roam: true,
        draggable: true,
        force: {
          repulsion: 300,
          gravity: 0.1,
          edgeLength: [80, 150]
        }
      }
    ]
  };

  chartInstance.setOption(option, true);
};

const resetFilter = () => {
  selectedTypes.value = ["position", "skill", "company", "industry"];
  selectedIndustry.value = [];
  updateChart();
};

const handleResize = () => {
  chartInstance?.resize();
};

watch([selectedTypes, selectedIndustry], () => {
  updateChart();
});

onMounted(() => {
  initChart();
  window.addEventListener("resize", handleResize);
});

onUnmounted(() => {
  window.removeEventListener("resize", handleResize);
  chartInstance?.dispose();
});
</script>

<style scoped>
.admin-page-container {
  @apply space-y-6;
}

.admin-card {
  @apply bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden;
}

.admin-card-header {
  @apply px-6 py-5 border-b border-gray-100;
}

.admin-card-body {
  @apply p-6;
}

.admin-badge {
  @apply inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold;
}

.btn-admin-primary {
  @apply bg-admin-600 text-white px-4 py-2 rounded-lg hover:bg-admin-700 transition-colors shadow-sm font-medium text-sm cursor-pointer;
}

.btn-admin-outline {
  @apply border border-gray-200 text-gray-700 hover:bg-gray-50 px-4 py-2 rounded-lg transition-colors font-medium text-sm cursor-pointer;
}

.graph-container {
  width: 100%;
  height: 500px;
}
</style>