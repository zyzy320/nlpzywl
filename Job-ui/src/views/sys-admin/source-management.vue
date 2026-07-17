  <template>
  <div class="admin-page-container">
    <div class="flex items-center justify-between mb-6">
      <div>
        <h2 class="text-xl font-bold text-gray-800">数据源监控仪表盘</h2>
        <p class="text-gray-500 mt-1">实时监控数据采集状态与接入动态</p>
      </div>
      <div class="flex items-center gap-3">
        <button class="btn-admin-outline flex items-center gap-2">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
          </svg>
          立即抓取
        </button>
        <button class="btn-admin-primary flex items-center gap-2" @click="openAddModal">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"></path>
          </svg>
          新增数据源
        </button>
      </div>
    </div>

    <div class="grid grid-cols-4 gap-4 mb-6">
      <div class="stat-card">
        <div class="stat-icon bg-blue-100">
          <svg class="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 7v10c0 2.21 3.582 4 8 4s8-1.79 8-4V7M4 7c0 2.21 3.582 4 8 4s8-1.79 8-4M4 7c0-2.21 3.582-4 8-4s8 1.79 8 4m0 5c0 2.21-3.582 4-8 4s-8-1.79-8-4"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">总接入数据源</p>
          <p class="stat-value">{{ totalSources }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-green-100">
          <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">今日抓取数据</p>
          <p class="stat-value">{{ todayData }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-orange-100">
          <svg class="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">正常运行数据源</p>
          <p class="stat-value">{{ normalSources }}</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-red-100">
          <svg class="w-5 h-5 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
          </svg>
        </div>
        <div class="stat-content">
          <p class="stat-label">异常数据源</p>
          <p class="stat-value">{{ errorSources }}</p>
        </div>
      </div>
    </div>

    <div class="admin-card">
      <div class="admin-card-header">
        <h3 class="text-lg font-bold text-gray-800">信源状态列表</h3>
        <span class="text-gray-500 text-sm">共 {{ filteredSources.length }} 个数据源</span>
      </div>
      <div class="admin-card-body p-0">
        <div class="table-wrapper">
          <table class="data-table">
            <thead>
              <tr>
                <th>序号</th>
                <th>来源类型</th>
                <th>名称</th>
                <th>网址</th>
                <th>状态</th>
                <th>最后采集时间</th>
                <th>今日抓取量</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(source, index) in filteredSources" :key="source.id" class="table-row">
                <td class="text-gray-400 font-medium">{{ index + 1 }}</td>
                <td>
                  <span :class="['type-tag', getTypeClass(source.type)]">
                    {{ getTypeName(source.type) }}
                  </span>
                </td>
                <td class="font-semibold text-gray-800">{{ source.name }}</td>
                <td class="text-blue-500 text-sm hover:text-blue-600 cursor-pointer">{{ source.url }}</td>
                <td>
                  <span :class="['status-tag', getStatusClass(source.status)]">
                    <span :class="['status-dot', getStatusDotClass(source.status)]"></span>
                    {{ getStatusName(source.status) }}
                  </span>
                </td>
                <td class="text-gray-500 text-sm">{{ source.lastCollectTime }}</td>
                <td class="font-bold text-gray-800">{{ source.todayCount }}</td>
                <td>
                  <div class="flex gap-1">
                    <button 
                      class="action-btn edit" 
                      @click="openEditModal(source)" 
                      title="编辑"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
                      </svg>
                    </button>
                    <button 
                      class="action-btn collect" 
                      @click="collectSource(source)" 
                      title="立即采集"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4h4m-4-4h4m-8-4h4m-12 0h4m0 8h4m0 4h4m-8 8h4"></path>
                      </svg>
                    </button>
                    <button 
                      class="action-btn delete" 
                      @click="deleteSource(source)" 
                      title="删除"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-3 gap-6 mt-6">
      <div class="col-span-2">
        <div class="admin-card">
          <div class="admin-card-header">
            <h3 class="text-lg font-bold text-gray-800">今日数据抓取趋势</h3>
          </div>
          <div class="admin-card-body p-0">
            <div ref="trendChartRef" class="chart-container"></div>
          </div>
        </div>
      </div>

      <div>
        <div class="admin-card h-full">
          <div class="admin-card-header">
            <h3 class="text-lg font-bold text-gray-800">数据源分布占比</h3>
          </div>
          <div class="admin-card-body p-0">
            <div ref="pieChartRef" class="pie-chart-container"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="admin-card mt-6">
      <div class="admin-card-header">
        <h3 class="text-lg font-bold text-gray-800">数据接入动态</h3>
        <span class="text-green-500 text-xs flex items-center gap-1">
          <span class="w-2 h-2 rounded-full bg-green-500"></span>
          实时更新
        </span>
      </div>
      <div class="admin-card-body">
        <div class="timeline">
          <div v-for="(item, index) in accessLogs" :key="index" class="timeline-item">
            <span :class="['timeline-dot', item.type]"></span>
            <div class="timeline-content">
              <span :class="['timeline-badge', item.type]">{{ item.time }}</span>
              <p class="timeline-text">{{ item.message }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      :title="isEdit ? '编辑数据源' : '新增数据源'"
      v-model="modalVisible"
      width="500px"
      :show-close="false"
    >
      <div class="p-6">
        <div class="flex items-center justify-center mb-6">
          <div class="w-14 h-14 rounded-full bg-gradient-to-br from-blue-500 to-blue-600 flex items-center justify-center">
            <svg class="w-7 h-7 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 7v10c0 2.21 3.582 4 8 4s8-1.79 8-4V7M4 7c0 2.21 3.582 4 8 4s8-1.79 8-4M4 7c0-2.21 3.582-4 8-4s8 1.79 8 4m0 5c0 2.21-3.582 4-8 4s-8-1.79-8-4"></path>
            </svg>
          </div>
        </div>
        <el-form :model="formData" label-width="100px">
          <el-form-item label="数据源名称" required>
            <el-input 
              v-model="formData.name" 
              placeholder="请输入数据源名称"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="数据源类型" required>
            <el-select 
              v-model="formData.type" 
              placeholder="请选择数据源类型"
              class="w-full"
            >
              <el-option label="招聘网站JD" value="job_site" />
              <el-option label="企业招聘官网" value="company_site" />
              <el-option label="政策与行业报告" value="policy_report" />
              <el-option label="技术与开源社区" value="tech_community" />
              <el-option label="Excel CSV JSON API" value="api_data" />
            </el-select>
          </el-form-item>
          <el-form-item label="网址" required>
            <el-input 
              v-model="formData.url" 
              placeholder="请输入数据源网址"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="描述">
            <el-input 
              v-model="formData.description" 
              type="textarea"
              placeholder="请输入数据源描述"
              :rows="3"
              class="w-full"
            />
          </el-form-item>
        </el-form>
        <div class="flex justify-end gap-3 mt-6">
          <button class="btn-admin-outline" @click="modalVisible = false">取消</button>
          <button class="btn-admin-primary" @click="saveSource">保存</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue";
import * as echarts from "echarts";
import { ElMessage, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption } from "element-plus";

const modalVisible = ref(false);
const isEdit = ref(false);
const searchKeyword = ref("");
const typeFilter = ref("");
const formData = ref({
  name: "",
  type: "",
  url: "",
  description: ""
});

const trendChartRef = ref(null);
const pieChartRef = ref(null);
let trendChart = null;
let pieChart = null;

const sources = ref([
  { id: 1, name: "智联招聘", type: "job_site", url: "www.zhaopin.com", status: "normal", lastCollectTime: "2024-01-15 10:30", todayCount: 156 },
  { id: 2, name: "前程无忧", type: "job_site", url: "www.51job.com", status: "normal", lastCollectTime: "2024-01-15 09:15", todayCount: 142 },
  { id: 3, name: "BOSS直聘", type: "job_site", url: "www.zhipin.com", status: "collecting", lastCollectTime: "2024-01-15 08:00", todayCount: 86 },
  { id: 4, name: "阿里巴巴社会招聘", type: "company_site", url: "job.alibaba.com", status: "error", lastCollectTime: "2024-01-14 16:45", todayCount: 12 },
  { id: 5, name: "腾讯招聘", type: "company_site", url: "careers.tencent.com", status: "normal", lastCollectTime: "2024-01-14 15:30", todayCount: 56 },
  { id: 6, name: "工信部行业报告", type: "policy_report", url: "www.miit.gov.cn", status: "normal", lastCollectTime: "2024-01-13 14:00", todayCount: 8 },
  { id: 7, name: "拉勾网", type: "job_site", url: "www.lagou.com", status: "normal", lastCollectTime: "2024-01-15 11:20", todayCount: 98 },
  { id: 8, name: "字节跳动招聘", type: "company_site", url: "jobs.bytedance.com", status: "error", lastCollectTime: "2024-01-13 09:30", todayCount: 23 },
]);

const accessLogs = ref([
  { time: "16:31", type: "success", message: "从Boss直聘接入19条\"UI设计师\"岗位JD" },
  { time: "16:31", type: "success", message: "从拉勾网接入23条\"前端开发工程师\"岗位JD" },
  { time: "16:30", type: "warning", message: "阿里巴巴官网访问超时，正在重试..." },
  { time: "16:29", type: "success", message: "从腾讯官网接入3条最新招聘简章" },
  { time: "16:28", type: "success", message: "从拉勾网接入18条\"Java开发工程师\"岗位JD" },
  { time: "16:27", type: "success", message: "从猎聘网接入12条\"数据分析师\"岗位JD" },
]);

const totalSources = computed(() => sources.value.length);
const todayData = computed(() => sources.value.reduce((sum, s) => sum + s.todayCount, 0));
const normalSources = computed(() => sources.value.filter(s => s.status === "normal").length);
const errorSources = computed(() => sources.value.filter(s => s.status === "error").length);

const filteredSources = computed(() => {
  return sources.value.filter(source => {
    const matchKeyword = !searchKeyword.value || 
      source.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
      source.url.toLowerCase().includes(searchKeyword.value.toLowerCase());
    const matchType = !typeFilter.value || source.type === typeFilter.value;
    return matchKeyword && matchType;
  });
});

const getTypeName = (type) => {
  const types = {
    job_site: "招聘网站JD",
    company_site: "企业招聘官网",
    policy_report: "政策与行业报告",
    tech_community: "技术与开源社区",
    api_data: "Excel CSV JSON API"
  };
  return types[type] || type;
};

const getTypeClass = (type) => {
  const classes = {
    job_site: "type-job",
    company_site: "type-company",
    policy_report: "type-policy",
    tech_community: "type-tech",
    api_data: "type-api"
  };
  return classes[type] || "type-default";
};

const getStatusName = (status) => {
  const statuses = {
    normal: "正常",
    collecting: "采集中",
    error: "异常"
  };
  return statuses[status] || status;
};

const getStatusClass = (status) => {
  const classes = {
    normal: "status-normal",
    collecting: "status-collecting",
    error: "status-error"
  };
  return classes[status] || "status-default";
};

const getStatusDotClass = (status) => {
  const classes = {
    normal: "dot-green",
    collecting: "dot-orange",
    error: "dot-red"
  };
  return classes[status] || "dot-gray";
};

const openAddModal = () => {
  isEdit.value = false;
  formData.value = { name: "", type: "", url: "", description: "" };
  modalVisible.value = true;
};

const openEditModal = (source) => {
  isEdit.value = true;
  formData.value = { ...source };
  modalVisible.value = true;
};

const saveSource = () => {
  if (!formData.value.name || !formData.value.type || !formData.value.url) {
    ElMessage.warning("请填写必填字段");
    return;
  }
  if (isEdit.value) {
    const index = sources.value.findIndex(s => s.id === formData.value.id);
    if (index !== -1) {
      sources.value[index] = { ...formData.value };
    }
    ElMessage.success("数据源编辑成功");
  } else {
    const newId = Math.max(...sources.value.map(s => s.id)) + 1;
    sources.value.push({
      ...formData.value,
      id: newId,
      status: "normal",
      lastCollectTime: new Date().toLocaleString(),
      todayCount: 0
    });
    ElMessage.success("数据源添加成功");
  }
  modalVisible.value = false;
};

const collectSource = (source) => {
  ElMessage.info(`正在采集 ${source.name}...`);
};

const deleteSource = (source) => {
  if (confirm(`确定要删除数据源 "${source.name}" 吗？`)) {
    sources.value = sources.value.filter(s => s.id !== source.id);
    ElMessage.success("删除成功");
  }
};

const initCharts = () => {
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value);
    const trendOption = {
      tooltip: { trigger: "axis" },
      grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
      xAxis: {
        type: "category",
        boundaryGap: false,
        data: ["08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00"]
      },
      yAxis: { type: "value" },
      series: [{
        name: "抓取量",
        type: "line",
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(59, 130, 246, 0.3)" },
            { offset: 1, color: "rgba(59, 130, 246, 0.05)" }
          ])
        },
        data: [150, 320, 180, 420, 680, 520, 500],
        lineStyle: { color: "#3B82F6", width: 3 },
        itemStyle: { color: "#3B82F6" }
      }]
    };
    trendChart.setOption(trendOption);
  }

  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value);
    const pieOption = {
      tooltip: { trigger: "item", formatter: "{b}: {c} ({d}%)" },
      legend: {
        orient: "vertical",
        left: "left",
        bottom: 0,
        itemGap: 8
      },
      series: [{
        name: "数据源",
        type: "pie",
        radius: ["45%", "70%"],
        center: ["55%", "45%"],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: "#fff",
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 12, fontWeight: "bold" }
        },
        data: [
          { value: 3, name: "Boss直聘", itemStyle: { color: "#3B82F6" } },
          { value: 2, name: "猎聘网", itemStyle: { color: "#22C55E" } },
          { value: 1, name: "拉勾网", itemStyle: { color: "#F97316" } },
          { value: 1, name: "腾讯官网", itemStyle: { color: "#A855F7" } },
          { value: 1, name: "阿里官网", itemStyle: { color: "#EF4444" } },
          { value: 1, name: "字节官网", itemStyle: { color: "#EAB308" } }
        ]
      }]
    };
    pieChart.setOption(pieOption);
  }
};

const handleResize = () => {
  trendChart?.resize();
  pieChart?.resize();
};

onMounted(() => {
  initCharts();
  window.addEventListener("resize", handleResize);
});

onUnmounted(() => {
  window.removeEventListener("resize", handleResize);
  trendChart?.dispose();
  pieChart?.dispose();
});
</script>

<style scoped>
.admin-page-container {
  @apply space-y-6;
}

.btn-admin-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
}

.btn-admin-primary:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.btn-admin-outline {
  background: #ffffff;
  color: #64748b;
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.btn-admin-outline:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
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
  @apply px-6 py-4 border-b border-gray-100 flex items-center justify-between;
}

.admin-card-body {
  @apply p-6;
}

.table-wrapper {
  overflow-x: auto;
}

.data-table {
  @apply w-full min-w-[800px];
  border-collapse: separate;
  border-spacing: 0;
}

.data-table thead {
  @apply bg-gradient-to-r from-gray-50 to-gray-100;
}

.data-table th {
  @apply px-6 py-4 text-sm font-semibold text-gray-600 text-left;
  border-bottom: 2px solid #e5e7eb;
  position: relative;
}

.data-table th:not(:last-child)::after {
  content: '';
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 20px;
  background: #e5e7eb;
}

.data-table td {
  @apply px-6 py-4 text-sm text-left;
  border-bottom: 1px solid #f3f4f6;
}

.table-row {
  transition: all 0.2s ease;
}

.table-row:hover {
  @apply bg-blue-50;
  box-shadow: inset 0 0 0 1px rgba(59, 130, 246, 0.1);
}

.table-row:last-child td {
  border-bottom: none;
}

.type-tag {
  @apply px-2.5 py-1 rounded-full text-xs font-medium;
}

.type-job {
  @apply bg-blue-100 text-blue-600;
}

.type-company {
  @apply bg-green-100 text-green-600;
}

.type-policy {
  @apply bg-purple-100 text-purple-600;
}

.type-tech {
  @apply bg-cyan-100 text-cyan-600;
}

.type-api {
  @apply bg-orange-100 text-orange-600;
}

.status-tag {
  @apply inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium;
}

.status-normal {
  @apply bg-green-100 text-green-600;
}

.status-collecting {
  @apply bg-orange-100 text-orange-600;
}

.status-error {
  @apply bg-red-100 text-red-600;
}

.status-dot {
  @apply w-2 h-2 rounded-full;
}

.dot-green {
  @apply bg-green-500;
}

.dot-orange {
  @apply bg-orange-500;
}

.dot-red {
  @apply bg-red-500;
}

.action-btn {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border: none;
  outline: none;
  background: transparent;
  transition: all 0.2s ease;
  padding: 0;
  box-shadow: none;
}

.action-btn.edit {
  color: #60a5fa;
  background: rgba(96, 165, 250, 0.1);
}

.action-btn.edit:hover {
  color: #3b82f6;
  background: rgba(96, 165, 250, 0.25);
  transform: translateY(-1px);
}

.action-btn.collect {
  color: #34d399;
  background: rgba(52, 211, 153, 0.1);
}

.action-btn.collect:hover {
  color: #10b981;
  background: rgba(52, 211, 153, 0.25);
  transform: translateY(-1px);
}

.action-btn.config {
  color: #9ca3af;
  background: rgba(156, 163, 175, 0.1);
}

.action-btn.config:hover {
  color: #6b7280;
  background: rgba(156, 163, 175, 0.25);
  transform: translateY(-1px);
}

.action-btn.delete {
  color: #f87171;
  background: rgba(248, 113, 113, 0.1);
}

.action-btn.delete:hover {
  color: #ef4444;
  background: rgba(248, 113, 113, 0.25);
  transform: translateY(-1px);
}

.timeline {
  @apply space-y-4;
}

.timeline-item {
  @apply flex gap-3;
}

.timeline-dot {
  @apply w-2 h-2 rounded-full mt-1.5 flex-shrink-0;
}

.timeline-dot.success {
  @apply bg-green-500;
}

.timeline-dot.warning {
  @apply bg-orange-500;
}

.timeline-content {
  @apply flex-1;
}

.timeline-badge {
  @apply text-xs font-medium mr-2;
}

.timeline-badge.success {
  @apply text-green-600;
}

.timeline-badge.warning {
  @apply text-orange-600;
}

.timeline-text {
  @apply text-gray-600 text-sm mt-1;
}

.chart-container {
  width: 100%;
  height: 280px;
}

.pie-chart-container {
  width: 100%;
  height: 250px;
}
</style>