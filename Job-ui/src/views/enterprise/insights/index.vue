<template>
  <div class="ent-page">
    <PageHeader title="岗位洞察" subtitle="行业趋势解读与新兴岗位发现" @refresh="loadData" />

    <el-tabs v-model="activeTab" class="ins-tabs" @tab-change="onTabChange">
      <!-- 趋势洞察 -->
      <el-tab-pane label="趋势洞察" name="trends">
        <el-skeleton v-if="loading" :rows="6" animated />
        <template v-else-if="trend">
          <!-- 头条 -->
          <div class="ent-card ins-headline">
            <span class="ins-headline__badge"><i class="fa fa-bolt"></i> 本周头条</span>
            <h2>{{ trend.headline.title }}</h2>
            <p>{{ trend.headline.summary }}</p>
            <div class="ins-headline__tags">
              <span v-for="ind in trend.headline.industries" :key="ind" class="ent-tag ent-tag--primary">{{ ind }}</span>
              <span v-for="job in trend.headline.relatedJobs" :key="job" class="ent-tag ent-tag--accent">{{ job }}</span>
            </div>
            <small class="ins-updated">更新于 {{ trend.updatedAt }}</small>
          </div>

          <!-- 行业过滤 -->
          <div class="ins-filter">
            <span>行业筛选：</span>
            <el-radio-group v-model="industryFilter" size="small">
              <el-radio-button value="">全部</el-radio-button>
              <el-radio-button v-for="ind in trendIndustries" :key="ind" :value="ind">{{ ind }}</el-radio-button>
            </el-radio-group>
          </div>

          <div class="ins-grid">
            <!-- 信息流 -->
            <div class="ins-flow">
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
                  <span class="src"><i class="fa fa-link"></i> {{ n.source }} · {{ n.publishedAt }}</span>
                  <div class="news-card__jobs">
                    <el-button
                      v-for="job in n.relatedJobs"
                      :key="job"
                      size="small"
                      type="primary"
                      plain
                      @click="viewJob(job)"
                    >
                      {{ job }} <i class="fa fa-angle-right"></i>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 侧栏：技能变化 -->
            <aside class="ins-side">
              <div class="ent-card">
                <h3 class="ent-card__title"><i class="fa fa-bar-chart" style="color: #409eff"></i> 技能需求变化</h3>
                <div ref="skillChartRef" class="chart-tall"></div>
              </div>
              <div class="ent-card">
                <h3 class="ent-card__title"><i class="fa fa-info-circle" style="color: #13c2c2"></i> 周报摘要</h3>
                <p class="ins-summary">{{ trend.weeklySummary }}</p>
              </div>
            </aside>
          </div>
        </template>
      </el-tab-pane>

      <!-- 新兴岗位 -->
      <el-tab-pane label="新兴岗位" name="emerging">
        <el-skeleton v-if="loading" :rows="6" animated />
        <div v-else class="emerging-grid">
          <div v-for="job in emerging" :key="job.id" class="ent-card ejob-card">
            <div class="ejob-card__head">
              <h3>{{ job.name }}</h3>
              <span class="ejob-heat"><i class="fa fa-fire"></i> +{{ job.heatGrowth }}%</span>
            </div>
            <span class="ent-tag ent-tag--primary">{{ job.industry }}</span>
            <div class="ejob-card__techs">
              <span v-for="t in job.techs" :key="t" class="ent-tag ent-tag--accent">{{ t }}</span>
            </div>
            <p class="ejob-card__scenario">{{ job.scenario }}</p>
            <div class="ejob-card__conf">
              <span>识别可信度</span>
              <el-progress :percentage="job.confidence" :stroke-width="6" :color="job.confidence >= 85 ? '#67c23a' : '#e6a23c'" />
            </div>
            <div class="ejob-card__foot">
              <small><i class="fa fa-link"></i> {{ job.source }}</small>
              <div>
                <el-button size="small" @click="openDetail(job)">查看详情</el-button>
                <el-button size="small" type="primary" @click="adopt(job)">采用为岗位</el-button>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新兴岗位详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="detailJob?.name" size="440px">
      <template v-if="detailJob">
        <div class="drawer-block">
          <span class="ent-tag ent-tag--primary">{{ detailJob.industry }}</span>
          <span class="ejob-heat"><i class="fa fa-fire"></i> +{{ detailJob.heatGrowth }}%</span>
        </div>
        <div class="drawer-block">
          <h4>典型场景</h4>
          <p>{{ detailJob.scenario }}</p>
        </div>
        <div class="drawer-block">
          <h4>核心职责</h4>
          <ul><li v-for="(r, i) in detailJob.responsibilities" :key="i">{{ r }}</li></ul>
        </div>
        <div class="drawer-block">
          <h4>必备技能</h4>
          <span v-for="s in detailJob.requiredSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
        </div>
        <div class="drawer-block">
          <h4>加分技能</h4>
          <span v-for="s in detailJob.preferredSkills" :key="s" class="ent-tag">{{ s }}</span>
        </div>
        <el-button type="primary" style="width: 100%; margin-top: 12px" @click="adopt(detailJob)">采用为企业岗位</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getTrendInsights, getEmergingJobs } from "@/api/enterprise/insights";

const route = useRoute();
const router = useRouter();

const activeTab = ref(route.query.tab === "emerging" ? "emerging" : "trends");
const loading = ref(true);
const trend = ref(null);
const emerging = ref([]);
const industryFilter = ref("");
const skillChartRef = ref(null);
let skillChart = null;

const detailVisible = ref(false);
const detailJob = ref(null);

const trendIndustries = computed(() => (trend.value ? [...new Set(trend.value.newsFlow.map((n) => n.industry))] : []));
const filteredNews = computed(() => {
  if (!trend.value) return [];
  if (!industryFilter.value) return trend.value.newsFlow;
  return trend.value.newsFlow.filter((n) => n.industry === industryFilter.value);
});

const loadData = async () => {
  loading.value = true;
  try {
    const [t, e] = await Promise.all([getTrendInsights(), getEmergingJobs()]);
    trend.value = t;
    emerging.value = e;
    await nextTick();
    if (activeTab.value === "trends") renderSkillChart();
  } finally {
    loading.value = false;
  }
};

const renderSkillChart = () => {
  if (!skillChartRef.value || !trend.value) return;
  if (skillChart) skillChart.dispose();
  skillChart = echarts.init(skillChartRef.value);
  const sorted = [...trend.value.skillChanges].sort((a, b) => a.change - b.change);
  skillChart.setOption({
    tooltip: { trigger: "axis", formatter: (p) => `${p[0].name}: ${p[0].value > 0 ? "+" : ""}${p[0].value}%` },
    grid: { top: 10, bottom: 20, left: 90, right: 30 },
    xAxis: { type: "value", axisLabel: { formatter: "{value}%" } },
    yAxis: { type: "category", data: sorted.map((s) => s.name) },
    series: [{
      type: "bar",
      data: sorted.map((s) => ({
        value: s.change,
        itemStyle: { color: s.change >= 0 ? "#67c23a" : "#f56c6c", borderRadius: 4 },
      })),
      label: { show: true, position: "right", formatter: (p) => `${p.value > 0 ? "+" : ""}${p.value}%`, fontSize: 11 },
    }],
  });
};

const onTabChange = (name) => {
  router.replace({ path: "/enterprise/insights", query: { tab: name } }).catch(() => {});
  if (name === "trends") nextTick(renderSkillChart);
};

const viewJob = (jobName) => {
  const job = emerging.value.find((e) => e.name === jobName);
  if (job) {
    activeTab.value = "emerging";
    onTabChange("emerging");
    nextTick(() => openDetail(job));
  } else {
    ElMessage.info(`「${jobName}」暂无新兴岗位详情`);
  }
};

const openDetail = (job) => {
  detailJob.value = job;
  detailVisible.value = true;
};

const adopt = (job) => {
  router.push({ path: "/enterprise/jobs/create", query: { from: "emerging", jobId: job.id } });
};

const resize = () => skillChart && skillChart.resize();

watch(() => route.query.tab, (t) => {
  if (t && t !== activeTab.value) activeTab.value = t === "emerging" ? "emerging" : "trends";
});

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  if (skillChart) skillChart.dispose();
});
</script>

<style scoped lang="scss">
.ins-headline {
  background: linear-gradient(135deg, #1a1a2e 0%, #2d2d5a 100%);
  color: #fff;
  border: none;
}
.ins-headline__badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(255, 255, 255, 0.15);
  padding: 3px 12px;
  border-radius: 12px;
  font-size: 12px;
}
.ins-headline h2 { margin: 12px 0 8px; font-size: 20px; }
.ins-headline p { margin: 0 0 12px; color: #c7d2e5; line-height: 1.7; }
.ins-headline__tags { display: flex; flex-wrap: wrap; gap: 6px; }
.ins-updated { display: block; margin-top: 10px; color: #8a94ad; }

.ins-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 4px 0;
  flex-wrap: wrap;
  font-size: 13px;
  color: #64748b;
}
.ins-grid { display: grid; grid-template-columns: 1fr 340px; gap: 16px; align-items: start; }
.ins-flow { display: flex; flex-direction: column; gap: 14px; }

.news-card__head { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; }
.news-card__head h3 { margin: 0; font-size: 16px; }
.news-card__summary { color: #475569; margin: 8px 0; line-height: 1.7; }
.news-card__facts { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin: 10px 0; }
.news-card__facts label { display: block; font-size: 12px; color: #94a3b8; }
.news-card__facts span { font-size: 13px; color: #1f2d3d; }
.news-card__skills { margin: 8px 0; display: flex; flex-wrap: wrap; gap: 6px; align-items: center; }
.news-card__skills label { font-size: 12px; color: #94a3b8; }
.news-card__foot { display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; border-top: 1px solid #eef2f7; padding-top: 10px; margin-top: 6px; }
.news-card__foot .src { font-size: 12px; color: #94a3b8; }
.news-card__jobs { display: flex; gap: 8px; flex-wrap: wrap; }

.ins-side { display: flex; flex-direction: column; gap: 16px; position: sticky; top: 84px; }
.chart-tall { height: 320px; }
.ins-summary { color: #475569; line-height: 1.8; margin: 0; }

.emerging-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 16px; }
.ejob-card__head { display: flex; justify-content: space-between; align-items: center; }
.ejob-card__head h3 { margin: 0; font-size: 17px; }
.ejob-heat { color: #f56c6c; font-weight: 700; font-size: 13px; }
.ejob-card__techs { display: flex; flex-wrap: wrap; gap: 6px; margin: 10px 0; }
.ejob-card__scenario { color: #475569; line-height: 1.7; min-height: 44px; }
.ejob-card__conf { display: flex; align-items: center; gap: 10px; font-size: 12px; color: #64748b; margin: 8px 0; }
.ejob-card__conf :deep(.el-progress) { flex: 1; }
.ejob-card__foot { display: flex; justify-content: space-between; align-items: center; gap: 8px; flex-wrap: wrap; margin-top: 10px; }
.ejob-card__foot small { color: #94a3b8; font-size: 12px; }

.drawer-block { margin-bottom: 18px; }
.drawer-block h4 { margin: 0 0 8px; }
.drawer-block ul { margin: 0; padding-left: 18px; color: #475569; line-height: 1.8; }
.drawer-block span { margin: 0 6px 6px 0; }

@media (max-width: 1100px) {
  .ins-grid { grid-template-columns: 1fr; }
  .ins-side { position: static; }
}
</style>
