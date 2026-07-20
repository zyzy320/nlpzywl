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
          <p class="stat-value">{{ positionCount }}</p>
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
          <p class="stat-value">{{ skillCount }}</p>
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
          <p class="stat-value">{{ companyCount }}</p>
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
          <p class="stat-value">{{ relationCount }}</p>
        </div>
      </div>
    </div>

    <div class="admin-card">
      <div class="admin-card-header">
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
            <el-select v-model="selectedIndustry" placeholder="选择行业" multiple class="w-48" clearable>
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
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
            </svg>
            重置
          </button>
        </div>
      </div>

      <div class="admin-card-body p-0">
        <div ref="chartRef" class="graph-container"></div>
      </div>
    </div>

    <el-dialog
      title="节点详情"
      v-model="detailModalVisible"
      width="500px"
      :show-close="false"
    >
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

        <div v-if="selectedNode.related && selectedNode.related.length > 0" class="border-t border-gray-200 pt-4 mb-4">
          <h5 class="font-semibold text-gray-700 mb-3">关联节点</h5>
          <div class="flex flex-wrap gap-2">
            <span 
              v-for="related in selectedNode.related" 
              :key="related"
              class="px-3 py-1.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600"
            >
              {{ related }}
            </span>
          </div>
        </div>

        <div v-if="selectedNode.count" class="border-t border-gray-200 pt-4">
          <h5 class="font-semibold text-gray-700 mb-3">统计信息</h5>
          <div class="grid grid-cols-2 gap-4">
            <div class="bg-gray-50 rounded-lg p-4 text-center">
              <p class="text-gray-500 text-xs mb-1">关联数量</p>
              <p class="text-2xl font-bold text-gray-800">{{ selectedNode.count }}</p>
            </div>
            <div class="bg-gray-50 rounded-lg p-4 text-center">
              <p class="text-gray-500 text-xs mb-1">热度指数</p>
              <p class="text-2xl font-bold text-gray-800">{{ Math.round(selectedNode.count * 1.5) }}</p>
            </div>
          </div>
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
  { id: "ai_engineer", name: "AI算法工程师", category: "position", description: "负责人工智能算法的研发与优化，包括机器学习模型训练、深度学习网络设计等", related: ["Python", "机器学习", "深度学习", "NLP"], count: 156 },
  { id: "frontend", name: "前端开发工程师", category: "position", description: "负责Web应用的前端界面开发，包括响应式设计、交互效果实现等", related: ["Vue", "React", "JavaScript", "TypeScript"], count: 285 },
  { id: "backend", name: "后端开发工程师", category: "position", description: "负责服务端系统架构设计与开发，包括API接口、数据库设计等", related: ["Java", "Go", "数据库", "微服务"], count: 320 },
  { id: "data_analyst", name: "数据分析师", category: "position", description: "负责数据采集、清洗、分析与可视化，为业务决策提供数据支持", related: ["Python", "SQL", "数据可视化", "统计学"], count: 180 },
  { id: "product_manager", name: "产品经理", category: "position", description: "负责产品规划、需求分析、原型设计，推动产品迭代与优化", related: ["需求分析", "原型设计", "数据分析", "用户研究"], count: 95 },
  { id: "ui_designer", name: "UI设计师", category: "position", description: "负责用户界面视觉设计，包括图标、配色、排版等设计工作", related: ["Figma", "Sketch", "设计系统", "交互设计"], count: 78 },
  { id: "python", name: "Python", category: "skill", description: "通用编程语言，广泛应用于AI、数据分析、Web开发等领域", related: ["AI算法工程师", "数据分析师", "后端开发"], count: 450 },
  { id: "java", name: "Java", category: "skill", description: "企业级开发主流语言，广泛应用于后端服务、大数据处理等", related: ["后端开发工程师", "大数据工程师"], count: 380 },
  { id: "vue", name: "Vue.js", category: "skill", description: "渐进式JavaScript框架，用于构建用户界面", related: ["前端开发工程师"], count: 220 },
  { id: "react", name: "React", category: "skill", description: "用于构建用户界面的JavaScript库，由Facebook维护", related: ["前端开发工程师"], count: 200 },
  { id: "ml", name: "机器学习", category: "skill", description: "让计算机系统从数据中自动学习并改进的技术", related: ["AI算法工程师", "数据分析师"], count: 180 },
  { id: "deep_learning", name: "深度学习", category: "skill", description: "基于人工神经网络的机器学习方法", related: ["AI算法工程师"], count: 150 },
  { id: "sql", name: "SQL", category: "skill", description: "结构化查询语言，用于数据库操作与管理", related: ["数据分析师", "后端开发工程师"], count: 380 },
  { id: "javascript", name: "JavaScript", category: "skill", description: "Web前端核心编程语言", related: ["前端开发工程师"], count: 350 },
  { id: "go", name: "Go", category: "skill", description: "Google开发的编程语言，适合高并发场景", related: ["后端开发工程师"], count: 120 },
  { id: "bytedance", name: "字节跳动", category: "company", description: "全球领先的互联网科技公司，旗下有抖音、今日头条等产品", related: ["AI算法工程师", "前端开发工程师", "后端开发工程师"], count: 85 },
  { id: "alibaba", name: "阿里巴巴", category: "company", description: "中国最大的电商平台，业务涵盖电商、云计算、金融科技等", related: ["前端开发工程师", "后端开发工程师", "数据分析师"], count: 120 },
  { id: "tencent", name: "腾讯", category: "company", description: "中国领先的互联网增值服务提供商", related: ["AI算法工程师", "后端开发工程师", "产品经理"], count: 100 },
  { id: "huawei", name: "华为", category: "company", description: "全球领先的ICT基础设施和智能终端提供商", related: ["后端开发工程师", "AI算法工程师"], count: 90 },
  { id: "internet", name: "互联网", category: "industry", description: "以互联网技术为核心的新兴产业", related: ["字节跳动", "阿里巴巴", "腾讯", "华为"], count: 580 },
  { id: "finance", name: "金融科技", category: "industry", description: "运用科技手段创新金融产品和服务的行业", related: ["数据分析师", "后端开发工程师"], count: 150 },
  { id: "manufacturing", name: "智能制造", category: "industry", description: "利用先进制造技术和信息技术实现智能化生产", related: ["AI算法工程师", "后端开发工程师"], count: 80 },
]);

const linkData = ref([
  { source: "ai_engineer", target: "python" },
  { source: "ai_engineer", target: "ml" },
  { source: "ai_engineer", target: "deep_learning" },
  { source: "frontend", target: "vue" },
  { source: "frontend", target: "react" },
  { source: "frontend", target: "javascript" },
  { source: "backend", target: "java" },
  { source: "backend", target: "sql" },
  { source: "backend", target: "go" },
  { source: "data_analyst", target: "python" },
  { source: "data_analyst", target: "sql" },
  { source: "product_manager", target: "javascript" },
  { source: "bytedance", target: "ai_engineer" },
  { source: "bytedance", target: "frontend" },
  { source: "bytedance", target: "backend" },
  { source: "alibaba", target: "frontend" },
  { source: "alibaba", target: "backend" },
  { source: "alibaba", target: "data_analyst" },
  { source: "tencent", target: "ai_engineer" },
  { source: "tencent", target: "backend" },
  { source: "tencent", target: "product_manager" },
  { source: "huawei", target: "backend" },
  { source: "huawei", target: "ai_engineer" },
  { source: "internet", target: "bytedance" },
  { source: "internet", target: "alibaba" },
  { source: "internet", target: "tencent" },
  { source: "internet", target: "huawei" },
  { source: "finance", target: "data_analyst" },
  { source: "finance", target: "backend" },
  { source: "manufacturing", target: "ai_engineer" },
  { source: "manufacturing", target: "backend" },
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
    position: "岗",
    skill: "技",
    company: "公",
    industry: "行"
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

  const option = {
    backgroundColor: "#ffffff",
    tooltip: {
      trigger: "item",
      formatter: (params) => {
        if (params.dataType === "node") {
          const node = nodeData.value.find(n => n.name === params.name);
          return `<div style="padding: 8px; max-width: 200px;">
            <div style="font-weight: bold; margin-bottom: 4px; font-size: 14px;">${params.name}</div>
            <div style="color: #666; font-size: 12px;">${getCategoryLabel(params.data.category)}</div>
            ${node?.description ? `<div style="color: #999; font-size: 11px; margin-top: 4px;">${node.description.substring(0, 30)}...</div>` : ''}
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
        right: 20,
        itemGap: 20,
        textStyle: { fontSize: 12 }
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
          symbolSize: node.category === "industry" ? 50 : node.category === "company" ? 40 : node.category === "position" ? 35 : 30,
          itemStyle: {
            color: ["#3B82F6", "#22C55E", "#A855F7", "#F97316"][["岗位", "技能", "公司", "行业"].indexOf(getCategoryLabel(node.category))],
            borderColor: "#fff",
            borderWidth: 2,
            shadowBlur: 10,
            shadowColor: "rgba(0,0,0,0.1)"
          },
          label: {
            show: true,
            fontSize: 11,
            fontWeight: "600",
            color: "#374151"
          },
          emphasis: {
            itemStyle: {
              shadowBlur: 20,
              shadowColor: "rgba(0,0,0,0.2)"
            },
            label: {
              fontSize: 13,
              fontWeight: "bold"
            }
          }
        })),
        links: links.map(link => ({
          source: nodeData.value.find(n => n.id === link.source)?.name,
          target: nodeData.value.find(n => n.id === link.target)?.name,
          lineStyle: {
            color: "#CBD5E1",
            width: 1.5,
            curveness: 0.2,
            opacity: 0.6
          },
          emphasis: {
            lineStyle: {
              width: 3,
              opacity: 1
            }
          }
        })),
        categories: [
          { name: "岗位", itemStyle: { color: "#3B82F6" } },
          { name: "技能", itemStyle: { color: "#22C55E" } },
          { name: "公司", itemStyle: { color: "#A855F7" } },
          { name: "行业", itemStyle: { color: "#F97316" } }
        ],
        roam: true,
        draggable: true,
        force: {
          repulsion: 400,
          gravity: 0.1,
          edgeLength: [100, 200],
          layoutAnimation: true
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

.stat-card {
  @apply bg-white rounded-xl p-5 flex items-center gap-4 shadow-sm border border-gray-100;
}

.stat-icon {
  @apply w-12 h-12 rounded-lg flex items-center justify-center flex-shrink-0;
}

.stat-content {
  @apply flex-1 min-w-0;
}

.stat-label {
  @apply text-gray-500 text-sm;
}

.stat-value {
  @apply text-2xl font-bold text-gray-800 mt-1;
}

.admin-card {
  @apply bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden;
}

.admin-card-header {
  @apply px-6 py-5 border-b border-gray-100 flex items-center justify-between;
}

.admin-card-body {
  @apply p-6;
}

.btn-admin-outline {
  @apply border border-gray-200 text-gray-700 hover:bg-gray-50 px-4 py-2 rounded-lg transition-colors font-medium text-sm cursor-pointer;
}

.graph-container {
  width: 100%;
  height: 600px;
}
</style>