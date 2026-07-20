<template>
  <div class="ent-page">
    <PageHeader title="岗位洞察" subtitle="行业趋势解读与新兴岗位发现" @refresh="loadData" />

    <el-tabs v-model="activeTab" class="ins-tabs" @tab-change="onTabChange">
      <!-- ============ 趋势洞察 ============ -->
      <el-tab-pane label="趋势洞察" name="trends">
        <el-skeleton v-if="loading" :rows="6" animated />
        <template v-else-if="trend">
          <!-- 精简头部：一句话解读 + 更新时间 -->
          <div class="ent-card trend-head">
            <div class="trend-head__main">
              <span class="trend-head__badge"><el-icon><Lightning /></el-icon> 本周解读</span>
              <p class="trend-head__text">{{ trend.weeklySummary }}</p>
            </div>
            <small class="trend-head__time">更新于 {{ trend.updatedAt }}</small>
          </div>

          <!-- 岗位需求趋势折线图（含 7/30 天切换） -->
          <div class="ent-card">
            <div class="ent-card__title trend-chart__title">
              <span><el-icon color="#409eff"><TrendCharts /></el-icon> 岗位需求指数趋势</span>
              <el-radio-group v-model="rangeDays" size="small" @change="renderDemandChart">
                <el-radio-button :value="7">近 7 天</el-radio-button>
                <el-radio-button :value="30">近 30 天</el-radio-button>
              </el-radio-group>
            </div>
            <div ref="demandChartRef" class="chart-lg"></div>
          </div>

          <div class="ins-grid">
            <!-- 信息流 -->
            <div class="ins-flow">
              <div class="ins-filter">
                <span>行业筛选：</span>
                <el-radio-group v-model="industryFilter" size="small">
                  <el-radio-button value="">全部</el-radio-button>
                  <el-radio-button v-for="ind in trendIndustries" :key="ind" :value="ind">{{ ind }}</el-radio-button>
                </el-radio-group>
              </div>
              <div v-for="n in filteredNews" :key="n.id" class="ent-card news-card">
                <div class="news-card__head">
                  <h3>{{ n.title }}</h3>
                  <span class="ent-tag ent-tag--primary">{{ n.industry }}</span>
                </div>
                <p class="news-card__summary">{{ n.summary }}</p>
                <div class="news-card__facts">
                  <div><label>业务关联</label><span>{{ n.businessLink }}</span></div>
                  <div><label>效率提升</label><span>{{ n.efficiency }}</span></div>
                </div>
                <div class="news-card__skills">
                  <label>新增能力：</label>
                  <span v-for="s in n.newSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
                </div>
                <div class="news-card__foot">
                  <span class="src"><el-icon><Link /></el-icon> {{ n.source }} · {{ n.publishedAt }}</span>
                  <div class="news-card__jobs">
                    <el-button
                      v-for="job in n.relatedJobs"
                      :key="job"
                      size="small"
                      type="primary"
                      plain
                      @click="viewJob(job)"
                    >
                      {{ job }}
                      <el-icon><ArrowRight /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 侧栏：技能需求变化 -->
            <aside class="ins-side">
              <div class="ent-card">
                <h3 class="ent-card__title"><el-icon color="#409eff"><Histogram /></el-icon> 技能需求变化</h3>
                <div ref="skillChartRef" class="chart-tall"></div>
              </div>
            </aside>
          </div>
        </template>
      </el-tab-pane>

      <!-- ============ 新兴岗位（主从布局） ============ -->
      <el-tab-pane label="新兴岗位" name="emerging">
        <el-skeleton v-if="loading" :rows="6" animated />
        <div v-else class="emerging-layout">
          <!-- 左侧：岗位列表 + 搜索 -->
          <section class="ent-card emerging-list">
            <el-input
              v-model="emergingKeyword"
              placeholder="搜索岗位 / 技术 / 应用场景"
              clearable
              size="default"
              class="emerging-search"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
            <div class="ejob-items">
              <div
                v-for="job in filteredEmerging"
                :key="job.id"
                class="ejob-item"
                :class="{ active: currentJob && currentJob.id === job.id }"
                @click="selectJob(job)"
              >
                <div class="ejob-item__top">
                  <strong>{{ job.name }}</strong>
                  <span class="ejob-heat"><el-icon><TopRight /></el-icon> +{{ job.heatGrowth }}%</span>
                </div>
                <span class="ent-tag ent-tag--primary">{{ job.industry }}</span>
                <p class="ejob-item__scenario">{{ job.scenario }}</p>
              </div>
              <el-empty v-if="!filteredEmerging.length" description="未找到匹配的新兴岗位" />
            </div>
          </section>

          <!-- 右侧：岗位详情（标签页） -->
          <section class="ent-card emerging-detail">
            <el-empty v-if="!currentJob" description="请选择左侧新兴岗位查看详情" />
            <template v-else>
              <div class="detail-head">
                <div>
                  <h2>{{ currentJob.name }}</h2>
                  <div class="detail-head__tags">
                    <span class="ent-tag ent-tag--primary">{{ currentJob.industry }}</span>
                    <span class="ejob-heat"><el-icon><TopRight /></el-icon> 需求增长 +{{ currentJob.heatGrowth }}%</span>
                    <span class="ent-tag ent-tag--accent">识别可信度 {{ currentJob.confidence }}%</span>
                  </div>
                </div>
                <el-button type="primary" @click="adopt(currentJob)">
                  <el-icon><Plus /></el-icon> 采用为企业岗位
                </el-button>
              </div>

              <el-tabs v-model="detailTab" class="detail-tabs" @tab-change="onDetailTabChange">
                <!-- 概览 -->
                <el-tab-pane label="概览" name="overview">
                  <div class="detail-block">
                    <h4>岗位描述</h4>
                    <p>{{ currentJob.scenario }}</p>
                  </div>
                  <div class="detail-block">
                    <h4>典型应用场景</h4>
                    <div class="scene-tags">
                      <span v-for="s in currentJob.scenarios" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
                    </div>
                  </div>
                  <div class="detail-block">
                    <h4>核心技术栈</h4>
                    <div class="scene-tags">
                      <span v-for="t in currentJob.techs" :key="t" class="ent-tag">{{ t }}</span>
                    </div>
                  </div>
                  <div class="detail-block detail-src">
                    <el-icon><Link /></el-icon> 数据来源：{{ currentJob.source }} · 更新于 {{ currentJob.updatedAt }}
                  </div>
                </el-tab-pane>

                <!-- 职责与技能 -->
                <el-tab-pane label="职责与技能" name="skills">
                  <div class="detail-block">
                    <h4>核心职责</h4>
                    <ul class="detail-list">
                      <li v-for="(r, i) in currentJob.responsibilities" :key="i">{{ r }}</li>
                    </ul>
                  </div>
                  <div class="detail-block">
                    <h4>必备技能</h4>
                    <div class="scene-tags">
                      <span v-for="s in currentJob.requiredSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
                    </div>
                  </div>
                  <div class="detail-block">
                    <h4>加分技能</h4>
                    <div class="scene-tags">
                      <span v-for="s in currentJob.preferredSkills" :key="s" class="ent-tag">{{ s }}</span>
                    </div>
                  </div>
                </el-tab-pane>

                <!-- 知识图谱 -->
                <el-tab-pane label="知识图谱" name="graph">
                  <p class="graph-hint">岗位与行业、技术栈、技能、应用场景的关联图谱</p>
                  <div ref="graphRef" class="chart-graph"></div>
                </el-tab-pane>

                <!-- 招聘企业 -->
                <el-tab-pane label="招聘企业" name="companies">
                  <div class="detail-block">
                    <p class="company-count">
                      近 30 天约
                      <strong>{{ currentJob.recruitingCompanies?.count || 0 }}</strong>
                      家企业在招此类岗位（样本数据）
                    </p>
                    <el-table :data="currentJob.recruitingCompanies?.samples || []" size="default">
                      <el-table-column prop="name" label="企业" min-width="140" />
                      <el-table-column prop="city" label="城市" width="90" />
                      <el-table-column prop="salary" label="薪资范围" width="120" />
                      <el-table-column prop="collectedAt" label="采集日期" width="120" />
                    </el-table>
                  </div>
                </el-tab-pane>
              </el-tabs>
            </template>
          </section>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import {
  Lightning,
  TrendCharts,
  Link,
  ArrowRight,
  Histogram,
  Search,
  TopRight,
  Plus,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getTrendInsights, getEmergingJobs, getEmergingJobGraph } from "@/api/enterprise/insights";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

const route = useRoute();
const router = useRouter();
const draftStore = useEnterpriseJobDraftStore();

const activeTab = ref(route.query.tab === "emerging" ? "emerging" : "trends");
const loading = ref(true);
const trend = ref(null);
const emerging = ref([]);
const industryFilter = ref("");
const rangeDays = ref(30);

const demandChartRef = ref(null);
const skillChartRef = ref(null);
let demandChart = null;
let skillChart = null;

// 新兴岗位主从状态
const emergingKeyword = ref("");
const currentJob = ref(null);
const detailTab = ref("overview");
const graphRef = ref(null);
let graphChart = null;

const trendIndustries = computed(() => (trend.value ? [...new Set(trend.value.newsFlow.map((n) => n.industry))] : []));
const filteredNews = computed(() => {
  if (!trend.value) return [];
  if (!industryFilter.value) return trend.value.newsFlow;
  return trend.value.newsFlow.filter((n) => n.industry === industryFilter.value);
});

// 新兴岗位搜索：匹配名称 / 行业 / 技术 / 应用场景
const filteredEmerging = computed(() => {
  const kw = emergingKeyword.value.trim().toLowerCase();
  if (!kw) return emerging.value;
  return emerging.value.filter((j) => {
    const haystack = [
      j.name,
      j.industry,
      ...(j.techs || []),
      ...(j.scenarios || []),
      ...(j.requiredSkills || []),
    ]
      .join(" ")
      .toLowerCase();
    return haystack.includes(kw);
  });
});

const loadData = async () => {
  loading.value = true;
  try {
    const [t, e] = await Promise.all([getTrendInsights(), getEmergingJobs()]);
    trend.value = t;
    emerging.value = e;
    if (!currentJob.value && e.length) currentJob.value = e[0];
  } finally {
    loading.value = false;
  }
  // loading 置为 false 后图表容器才会渲染，须在此之后再 nextTick 初始化图表
  await nextTick();
  if (activeTab.value === "trends") {
    renderDemandChart();
    renderSkillChart();
  }
};

// 岗位需求趋势折线图（7/30 天）
const renderDemandChart = () => {
  if (!demandChartRef.value || !trend.value) return;
  if (demandChart) demandChart.dispose();
  demandChart = echarts.init(demandChartRef.value);
  const { dates, series } = trend.value.demandTrend;
  const sliceFrom = rangeDays.value === 7 ? dates.length - 7 : 0;
  demandChart.setOption({
    tooltip: { trigger: "axis" },
    legend: { data: series.map((s) => s.name), top: 0 },
    grid: { top: 36, bottom: 24, left: 44, right: 20 },
    xAxis: { type: "category", boundaryGap: false, data: dates.slice(sliceFrom) },
    yAxis: { type: "value", name: "需求指数" },
    series: series.map((s) => ({
      name: s.name,
      type: "line",
      smooth: true,
      symbol: "none",
      data: s.values.slice(sliceFrom),
      lineStyle: { color: s.color, width: 2 },
      itemStyle: { color: s.color },
      areaStyle: { color: echarts.color.modifyAlpha(s.color, 0.08) },
    })),
  });
};

// 技能需求变化条形图
const renderSkillChart = () => {
  if (!skillChartRef.value || !trend.value) return;
  if (skillChart) skillChart.dispose();
  skillChart = echarts.init(skillChartRef.value);
  const sorted = [...trend.value.skillChanges].sort((a, b) => a.change - b.change);
  skillChart.setOption({
    tooltip: { trigger: "axis", formatter: (p) => `${p[0].name}: ${p[0].value > 0 ? "+" : ""}${p[0].value}%` },
    grid: { top: 10, bottom: 10, left: 90, right: 50, containLabel: false },
    xAxis: { type: "value", show: false },
    yAxis: {
      type: "category",
      data: sorted.map((s) => s.name),
      axisLine: { show: false },
      axisTick: { show: false },
    },
    series: [{
      type: "bar",
      data: sorted.map((s) => ({
        value: s.change,
        itemStyle: { color: s.change >= 0 ? "#67c23a" : "#f56c6c", borderRadius: 4 },
      })),
      label: {
        show: true,
        position: (p) => (p.value >= 0 ? "right" : "left"),
        formatter: (p) => `${p.value > 0 ? "+" : ""}${p.value}%`,
        fontSize: 11,
      },
    }],
  });
};

// 知识图谱（力导向图）
const renderGraph = async () => {
  if (!graphRef.value || !currentJob.value) return;
  const data = await getEmergingJobGraph(currentJob.value.id);
  if (graphChart) graphChart.dispose();
  graphChart = echarts.init(graphRef.value);
  graphChart.setOption({
    tooltip: {},
    legend: [{ data: data.categories.map((c) => c.name), bottom: 0 }],
    series: [{
      type: "graph",
      layout: "force",
      roam: true,
      draggable: true,
      label: { show: true, position: "right", fontSize: 12 },
      force: { repulsion: 180, edgeLength: [60, 140] },
      categories: data.categories,
      data: data.nodes,
      links: data.links,
      lineStyle: { color: "#c0c4cc", curveness: 0.1 },
      emphasis: { focus: "adjacency", lineStyle: { width: 3 } },
    }],
  });
};

const onTabChange = (name) => {
  router.replace({ path: "/enterprise/insights", query: { tab: name } }).catch(() => {});
  if (name === "trends") {
    nextTick(() => {
      renderDemandChart();
      renderSkillChart();
    });
  } else if (name === "emerging" && detailTab.value === "graph") {
    nextTick(renderGraph);
  }
};

const onDetailTabChange = (name) => {
  if (name === "graph") nextTick(renderGraph);
};

const selectJob = (job) => {
  currentJob.value = job;
  if (detailTab.value === "graph") nextTick(renderGraph);
};

// 趋势信息流中点击关联岗位：切到新兴岗位并定位
const viewJob = (jobName) => {
  const job = emerging.value.find((e) => e.name === jobName);
  if (job) {
    activeTab.value = "emerging";
    onTabChange("emerging");
    currentJob.value = job;
    detailTab.value = "overview";
  } else {
    ElMessage.info(`「${jobName}」暂无新兴岗位详情`);
  }
};

// 采用为企业岗位：写入岗位草稿，跳转发布页高亮定位
const adopt = (job) => {
  const draftId = draftStore.saveDraft({
    sourceType: "emerging",
    sourceId: job.id,
    name: job.name,
    intro: job.scenario,
    responsibilities: [...(job.responsibilities || [])],
    requiredSkills: [...(job.requiredSkills || [])],
    preferredSkills: [...(job.preferredSkills || [])],
  });
  ElMessage.success(`已将「${job.name}」采用为岗位草稿`);
  router.push({ path: "/enterprise/jobs", query: { focus: draftId } });
};

const resize = () => {
  demandChart && demandChart.resize();
  skillChart && skillChart.resize();
  graphChart && graphChart.resize();
};

watch(() => route.query.tab, (t) => {
  if (t && t !== activeTab.value) activeTab.value = t === "emerging" ? "emerging" : "trends";
});

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  demandChart && demandChart.dispose();
  skillChart && skillChart.dispose();
  graphChart && graphChart.dispose();
});
</script>

<style scoped lang="scss">
/* 趋势头部 */
.trend-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}
.trend-head__main { display: flex; align-items: center; gap: 12px; flex: 1; min-width: 0; }
.trend-head__badge {
  display: inline-flex; align-items: center; gap: 6px;
  background: #ecf5ff; color: #409eff;
  padding: 4px 12px; border-radius: 12px; font-size: 12px; white-space: nowrap;
}
.trend-head__text { margin: 0; color: #1f2d3d; font-size: 14px; line-height: 1.7; }
.trend-head__time { color: #94a3b8; font-size: 12px; white-space: nowrap; }

.trend-chart__title { justify-content: space-between; }
.chart-lg { height: 300px; }
.chart-tall { height: 340px; }

/* 信息流 */
.ins-grid { display: grid; grid-template-columns: 1fr 320px; gap: 16px; align-items: start; }
.ins-flow { display: flex; flex-direction: column; gap: 14px; }
.ins-filter { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; font-size: 13px; color: #64748b; margin-bottom: 2px; }

.news-card__head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; }
.news-card__head h3 { margin: 0; font-size: 16px; }
.news-card__summary { color: #475569; margin: 8px 0; line-height: 1.7; }
.news-card__facts { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin: 10px 0; }
.news-card__facts label { display: block; font-size: 12px; color: #94a3b8; }
.news-card__facts span { font-size: 13px; color: #1f2d3d; }
.news-card__skills { margin: 8px 0; display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
.news-card__skills label { font-size: 12px; color: #94a3b8; }
.news-card__foot { display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; border-top: 1px solid #eef2f7; padding-top: 10px; margin-top: 6px; }
.news-card__foot .src { display: inline-flex; align-items: center; gap: 4px; font-size: 12px; color: #94a3b8; }
.news-card__jobs { display: flex; gap: 8px; flex-wrap: wrap; }

.ins-side { display: flex; flex-direction: column; gap: 16px; position: sticky; top: 84px; }

/* 新兴岗位主从布局 */
.emerging-layout { display: grid; grid-template-columns: 320px 1fr; gap: 16px; align-items: start; }
.emerging-list { position: sticky; top: 76px; max-height: calc(100vh - 100px); overflow-y: auto; }
.emerging-search { margin-bottom: 12px; }
.ejob-items { display: flex; flex-direction: column; gap: 10px; }
.ejob-item {
  border: 1px solid #e6ebf2; border-radius: 8px; padding: 12px;
  cursor: pointer; transition: all 0.2s;
}
.ejob-item:hover { border-color: #409eff; background: #f6faff; }
.ejob-item.active { border-color: #409eff; box-shadow: 0 0 0 2px rgba(64,158,255,0.15); background: #f6faff; }
.ejob-item__top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.ejob-item__top strong { font-size: 15px; }
.ejob-item__scenario { margin: 8px 0 0; color: #64748b; font-size: 13px; line-height: 1.6; }
.ejob-heat { display: inline-flex; align-items: center; gap: 3px; color: #f56c6c; font-weight: 700; font-size: 12px; }

.emerging-detail { min-height: 420px; }
.detail-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; flex-wrap: wrap; }
.detail-head h2 { margin: 0 0 8px; font-size: 20px; }
.detail-head__tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.detail-tabs { margin-top: 8px; }
.detail-block { margin-bottom: 18px; }
.detail-block h4 { margin: 0 0 10px; font-size: 15px; }
.detail-block p { margin: 0; color: #475569; line-height: 1.8; }
.detail-list { margin: 0; padding-left: 18px; color: #475569; line-height: 1.9; }
.scene-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.detail-src { display: flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }
.graph-hint { color: #64748b; font-size: 13px; margin: 0 0 8px; }
.chart-graph { height: 420px; width: 100%; }
.company-count { color: #475569; font-size: 14px; margin: 0 0 14px; }
.company-count strong { color: #409eff; font-size: 18px; margin: 0 4px; }

@media (max-width: 1100px) {
  .ins-grid { grid-template-columns: 1fr; }
  .ins-side { position: static; }
  .emerging-layout { grid-template-columns: 1fr; }
  .emerging-list { position: static; max-height: none; }
}
</style>
