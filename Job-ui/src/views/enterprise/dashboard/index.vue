<template>
  <div class="ent-page">
    <PageHeader title="工作台首页" subtitle="岗位发布情况与招聘进度总览" @refresh="loadData" />

    <!-- 加载骨架 -->
    <el-skeleton v-if="loading" :rows="8" animated />

    <template v-else-if="data">
      <!-- 顶部数据栏：4 列卡片 -->
      <div class="metric-grid">
        <div class="ent-card metric-card">
          <div class="metric-card__head">
            <span class="metric-card__label">已发布岗位</span>
            <i class="fa fa-briefcase" style="color: #409eff"></i>
          </div>
          <div class="metric-card__value">{{ data.metrics.publishedJobs.value }}</div>
          <div class="metric-card__foot" :class="data.metrics.publishedJobs.chainRatio >= 0 ? 'up' : 'down'">
            <i class="fa" :class="data.metrics.publishedJobs.chainRatio >= 0 ? 'fa-arrow-up' : 'fa-arrow-down'"></i>
            环比 {{ Math.abs(data.metrics.publishedJobs.chainRatio) }}%
          </div>
        </div>

        <div class="ent-card metric-card">
          <div class="metric-card__head">
            <span class="metric-card__label">招聘中岗位</span>
            <i class="fa fa-spinner" style="color: #13c2c2"></i>
          </div>
          <div class="metric-card__value">{{ data.metrics.recruitingJobs.value }}</div>
          <el-progress :percentage="data.metrics.recruitingJobs.progress" :stroke-width="8" color="#13c2c2" />
        </div>

        <div class="ent-card metric-card">
          <div class="metric-card__head">
            <span class="metric-card__label">待筛选简历</span>
            <i class="fa fa-file-text-o" style="color: #e6a23c"></i>
          </div>
          <div class="metric-card__value" :class="{ urgent: data.metrics.pendingResumes.value > 10 }">
            {{ data.metrics.pendingResumes.value }}
          </div>
          <div v-if="data.metrics.pendingResumes.value > 10" class="metric-card__foot down">
            <i class="fa fa-exclamation-circle"></i> 待处理量偏高，建议优先筛选
          </div>
          <div v-else class="metric-card__foot">处理进度良好</div>
        </div>

        <div class="ent-card metric-card">
          <div class="metric-card__head">
            <span class="metric-card__label">平均人岗匹配度</span>
            <i class="fa fa-bullseye" style="color: #409eff"></i>
          </div>
          <div class="metric-card__value">{{ data.metrics.avgMatch.value }}%</div>
          <div ref="sparkRef" class="metric-spark"></div>
        </div>
      </div>

      <!-- 中部双栏 -->
      <div class="main-grid">
        <div class="main-left">
          <!-- 岗位洞察摘要 -->
          <div class="ent-card">
            <h3 class="ent-card__title">
              <i class="fa fa-lightbulb-o" style="color: #13c2c2"></i> 本周岗位洞察
              <router-link class="more-link" to="/enterprise/insights?tab=trends">查看更多 →</router-link>
            </h3>
            <ul class="insight-list">
              <li v-for="item in data.insightSummary" :key="item.id">
                <i class="fa fa-circle"></i> {{ item.title }}
              </li>
            </ul>
          </div>

          <!-- 新兴岗位提醒 -->
          <div class="ent-card">
            <h3 class="ent-card__title">
              <i class="fa fa-fire" style="color: #f56c6c"></i> 新兴岗位提醒
              <router-link class="more-link" to="/enterprise/insights?tab=emerging">全部 →</router-link>
            </h3>
            <div class="emerging-list">
              <div v-for="job in data.emergingAlerts" :key="job.id" class="emerging-item">
                <div>
                  <strong>{{ job.name }}</strong>
                  <span class="ent-tag ent-tag--accent">{{ job.industry }}</span>
                  <span class="heat"><i class="fa fa-fire"></i> +{{ job.heat }}%</span>
                </div>
                <el-button type="primary" size="small" plain @click="adoptJob(job)">一键采用</el-button>
              </div>
            </div>
          </div>

          <!-- 招聘运营漏斗 -->
          <div class="ent-card">
            <h3 class="ent-card__title"><i class="fa fa-filter" style="color: #409eff"></i> 招聘运营漏斗</h3>
            <div ref="funnelRef" class="chart-md"></div>
          </div>
        </div>

        <div class="main-right">
          <!-- 企业资料完善进度 -->
          <div class="ent-card">
            <h3 class="ent-card__title"><i class="fa fa-check-circle-o" style="color: #67c23a"></i> 企业资料完善度</h3>
            <div ref="progressRef" class="chart-sm"></div>
            <ul class="progress-items">
              <li v-for="item in data.profileProgress.items" :key="item.label">
                <i class="fa" :class="item.done ? 'fa-check-circle done' : 'fa-circle-o'"></i>
                {{ item.label }}
              </li>
            </ul>
          </div>

          <!-- 非阻塞提示 -->
          <div v-if="showTip" class="ent-card tip-card">
            <p>完善企业行业和岗位信息，可获得更精准的岗位趋势和人才推荐。</p>
            <div class="tip-actions">
              <el-button type="primary" size="small" @click="goSettings">现在完善</el-button>
              <el-button size="small" @click="dismissTip">稍后处理</el-button>
            </div>
          </div>

          <!-- 快捷操作 -->
          <div class="ent-card">
            <h3 class="ent-card__title"><i class="fa fa-bolt" style="color: #e6a23c"></i> 快捷操作</h3>
            <div class="quick-actions">
              <button @click="$router.push('/enterprise/jobs/create')"><i class="fa fa-plus"></i> 发布岗位</button>
              <button @click="$router.push('/enterprise/talent')"><i class="fa fa-users"></i> 查看简历</button>
              <button @click="goSettings"><i class="fa fa-cog"></i> 完善企业信息</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部：岗位发布趋势（可折叠） -->
      <div class="ent-card">
        <h3 class="ent-card__title">
          <i class="fa fa-line-chart" style="color: #409eff"></i> 岗位发布趋势（近30天）
          <el-button link type="primary" style="margin-left: auto" @click="trendOpen = !trendOpen">
            {{ trendOpen ? "收起" : "展开" }}
          </el-button>
        </h3>
        <div v-show="trendOpen" ref="trendRef" class="chart-md"></div>
      </div>
    </template>

    <el-empty v-else description="暂无数据" />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from "vue";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getDashboard } from "@/api/enterprise/dashboard";

const router = useRouter();
const loading = ref(true);
const data = ref(null);
const trendOpen = ref(true);
const showTip = ref(true);

const sparkRef = ref(null);
const funnelRef = ref(null);
const progressRef = ref(null);
const trendRef = ref(null);
const charts = [];

// 当天已关闭提示则不再显示
const TIP_KEY = "ent_dashboard_tip_dismissed";
const checkTip = () => {
  const val = localStorage.getItem(TIP_KEY);
  showTip.value = val !== new Date().toDateString();
};
const dismissTip = () => {
  localStorage.setItem(TIP_KEY, new Date().toDateString());
  showTip.value = false;
};

const loadData = async () => {
  loading.value = true;
  try {
    data.value = await getDashboard();
  } finally {
    loading.value = false;
  }
  // loading 置为 false 后图表容器才会渲染，须在此之后再 nextTick 初始化图表
  await nextTick();
  renderCharts();
};

const renderCharts = () => {
  disposeCharts();
  // 匹配度迷你折线
  if (sparkRef.value) {
    const c = echarts.init(sparkRef.value);
    c.setOption({
      grid: { top: 4, bottom: 4, left: 4, right: 4 },
      xAxis: { type: "category", show: false, data: data.value.metrics.avgMatch.trend.map((_, i) => i) },
      yAxis: { type: "value", show: false, scale: true },
      series: [{
        type: "line", smooth: true, symbol: "none",
        data: data.value.metrics.avgMatch.trend,
        lineStyle: { color: "#409eff", width: 2 },
        areaStyle: { color: "rgba(64,158,255,0.15)" },
      }],
    });
    charts.push(c);
  }
  // 招聘漏斗
  if (funnelRef.value) {
    const c = echarts.init(funnelRef.value);
    c.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c} 人" },
      series: [{
        type: "funnel", orient: "horizontal", funnelAlign: "center",
        left: 20, right: 20, top: 20, bottom: 20, min: 0,
        max: data.value.funnel[0].value,
        label: { formatter: "{b}\n{c}" },
        color: ["#409eff", "#13c2c2", "#67c23a", "#e6a23c"],
        data: data.value.funnel.map((f) => ({ name: f.stage, value: f.value })),
      }],
    });
    charts.push(c);
  }
  // 资料完善环形
  if (progressRef.value) {
    const c = echarts.init(progressRef.value);
    const overall = data.value.profileProgress.overall;
    c.setOption({
      series: [{
        type: "pie", radius: ["62%", "82%"], center: ["50%", "50%"],
        label: { show: true, position: "center", formatter: `${overall}%`, fontSize: 22, fontWeight: "bold", color: "#1f2d3d" },
        data: [
          { value: overall, name: "已完善", itemStyle: { color: "#13c2c2" } },
          { value: 100 - overall, name: "待完善", itemStyle: { color: "#eef2f7" } },
        ],
        labelLine: { show: false },
      }],
    });
    charts.push(c);
  }
  // 发布趋势
  if (trendRef.value) {
    const c = echarts.init(trendRef.value);
    c.setOption({
      tooltip: { trigger: "axis" },
      grid: { top: 20, bottom: 30, left: 40, right: 20 },
      xAxis: { type: "category", data: data.value.publishTrend.dates, axisLabel: { interval: 4 } },
      yAxis: { type: "value" },
      series: [{
        type: "line", smooth: true, data: data.value.publishTrend.values,
        lineStyle: { color: "#409eff" }, areaStyle: { color: "rgba(64,158,255,0.12)" }, symbol: "none",
      }],
    });
    charts.push(c);
  }
};

const disposeCharts = () => {
  charts.forEach((c) => c && c.dispose());
  charts.length = 0;
};

const resize = () => charts.forEach((c) => c && c.resize());

const adoptJob = (job) => {
  router.push({ path: "/enterprise/jobs/create", query: { from: "emerging", jobId: job.id } });
};
const goSettings = () => router.push("/enterprise/settings/profile");

onMounted(() => {
  checkTip();
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  disposeCharts();
});
</script>

<style scoped lang="scss">
.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
.metric-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #64748b;
  font-size: 13px;
}
.metric-card__value {
  font-size: 30px;
  font-weight: 800;
  margin: 10px 0;
  color: #1f2d3d;
}
.metric-card__value.urgent { color: #f56c6c; }
.metric-card__foot { font-size: 12px; color: #94a3b8; }
.metric-card__foot.up { color: #67c23a; }
.metric-card__foot.down { color: #f56c6c; }
.metric-spark { height: 36px; }

.main-grid {
  display: grid;
  grid-template-columns: 6fr 4fr;
  gap: 16px;
  align-items: start;
}
.main-left, .main-right { display: flex; flex-direction: column; gap: 16px; }

.more-link { margin-left: auto; font-size: 13px; color: #409eff; text-decoration: none; }
.insight-list { list-style: none; margin: 0; padding: 0; display: grid; gap: 12px; }
.insight-list li { color: #475569; font-size: 14px; }
.insight-list li i { color: #13c2c2; font-size: 7px; vertical-align: middle; margin-right: 8px; }

.emerging-list { display: grid; gap: 12px; }
.emerging-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 12px; background: #f8fafc; border-radius: 8px; }
.emerging-item strong { margin-right: 8px; }
.heat { color: #f56c6c; font-size: 12px; margin-left: 8px; }

.chart-md { height: 260px; }
.chart-sm { height: 160px; }

.progress-items { list-style: none; margin: 12px 0 0; padding: 0; display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.progress-items li { font-size: 13px; color: #64748b; }
.progress-items .done { color: #67c23a; }
.progress-items i { margin-right: 6px; }

.tip-card { background: #ecf5ff; border-color: #d9ecff; }
.tip-card p { margin: 0 0 12px; color: #409eff; font-size: 13px; line-height: 1.6; }
.tip-actions { display: flex; gap: 10px; }

.quick-actions { display: grid; gap: 10px; }
.quick-actions button {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 14px; border: 1px solid #e6ebf2; border-radius: 8px;
  background: #fff; color: #1f2d3d; font-weight: 600; cursor: pointer; transition: all 0.2s;
}
.quick-actions button:hover { border-color: #409eff; color: #409eff; background: #f5faff; }
.quick-actions i { color: #409eff; }

@media (max-width: 1100px) {
  .metric-grid { grid-template-columns: repeat(2, 1fr); }
  .main-grid { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .metric-grid { grid-template-columns: 1fr; }
  .progress-items { grid-template-columns: 1fr; }
}
</style>
