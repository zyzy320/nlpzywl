<template>
  <div class="ent-home">
    <el-skeleton v-if="loading" :rows="10" animated />

    <template v-else-if="data">
      <!-- ===== 1. Hero 首屏 ===== -->
      <section class="home-hero reveal">
        <div class="hero__glows" aria-hidden="true">
          <span class="hero__glow hero__glow--a"></span>
          <span class="hero__glow hero__glow--b"></span>
        </div>
        <div class="hero__inner">
          <span class="hero__eyebrow"><el-icon><Cpu /></el-icon> 多源数据驱动 · 岗位能力决策平台</span>
          <h1 class="hero__title">{{ data.hero.title }}</h1>
          <p class="hero__summary">{{ data.hero.summary }}</p>

          <div class="hero__actions">
            <el-button type="primary" size="large" @click="go('/enterprise/insights?tab=trends')">
              查看岗位能力洞察
            </el-button>
            <el-button size="large" class="hero__ghost" @click="go('/enterprise/insights?tab=emerging')">
              进入岗位图谱
            </el-button>
          </div>

          <!-- 核心数据指标（动态计数） -->
          <div class="hero__stats">
            <div class="hero-stat">
              <div class="hero-stat__num">{{ counter.demand }}<em>指数</em></div>
              <div class="hero-stat__label">岗位需求指数</div>
            </div>
            <span class="hero-stat__divider"></span>
            <div class="hero-stat">
              <div class="hero-stat__num">{{ counter.newJobs }}<em>+</em></div>
              <div class="hero-stat__label">本周新增岗位</div>
            </div>
            <span class="hero-stat__divider"></span>
            <div class="hero-stat">
              <div class="hero-stat__num">{{ counter.match }}<em>%</em></div>
              <div class="hero-stat__label">平均人岗匹配</div>
            </div>
          </div>
        </div>
      </section>

      <!-- ===== 2. 核心能力 ===== -->
      <section class="home-section reveal">
        <header class="section__head section__head--center">
          <h2 class="section__title">岗位—能力决策中枢</h2>
          <p class="section__sub">把市场信号、企业岗位标准与人才匹配连接成一条可解释链路</p>
        </header>

        <div class="cap-grid">
          <article
            v-for="(cap, i) in capabilities"
            :key="cap.title"
            class="cap-card reveal-item"
            :style="{ '--i': i }"
            @click="go(cap.path)"
          >
            <span class="cap-card__icon" :class="`cap-card__icon--${cap.tone}`">
              <el-icon><component :is="cap.icon" /></el-icon>
            </span>
            <h3 class="cap-card__title">{{ cap.title }}</h3>
            <p class="cap-card__desc">{{ cap.desc }}</p>
            <span class="cap-card__link">进入 <el-icon><ArrowRight /></el-icon></span>
          </article>
        </div>
      </section>

      <!-- ===== 3. 市场趋势 ===== -->
      <section class="home-section reveal">
        <header class="section__head">
          <div>
            <h2 class="section__title">行业趋势与能力信号</h2>
            <p class="section__sub">观察需求变化，定位正在上升的能力组合</p>
          </div>
          <el-radio-group v-model="trendRange" size="default" @change="renderMarketChart">
            <el-radio-button label="7">近 7 天</el-radio-button>
            <el-radio-button label="30">近 30 天</el-radio-button>
          </el-radio-group>
        </header>

        <div class="trends__body">
          <div class="ent-card trends__chart-card">
            <div ref="marketRef" class="trends__chart"></div>
          </div>
          <div class="trends__side">
            <div class="ent-card stat">
              <span class="stat__label">岗位需求指数</span>
              <span class="stat__value">{{ data.marketTrends.demandIndex }}</span>
              <span class="stat__foot up"><el-icon><Top /></el-icon> 环比 {{ data.marketTrends.demandDelta }}%</span>
            </div>
            <div class="ent-card stat">
              <span class="stat__label">趋势信号环比增长</span>
              <span class="stat__value">{{ data.marketTrends.growth }}%</span>
              <span class="stat__foot">较前7天</span>
            </div>
            <div class="ent-card stat stat--tags">
              <span class="stat__label">热门技能</span>
              <div class="stat__tags">
                <span v-for="skill in data.marketTrends.hotSkills" :key="skill" class="ent-tag ent-tag--accent">{{ skill }}</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ===== 4. 新兴岗位 ===== -->
      <section class="home-section reveal">
        <header class="section__head">
          <div>
            <h2 class="section__title">新兴岗位与能力机会</h2>
            <p class="section__sub">从多源证据中发现新岗位，提前定义企业能力标准</p>
          </div>
          <el-button link type="primary" @click="go('/enterprise/insights?tab=emerging')">
            查看更多 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </header>

        <div class="emerging__grid">
          <article
            v-for="(job, i) in data.emergingPreview.slice(0, 3)"
            :key="job.id"
            class="ent-card emerging-card reveal-item"
            :style="{ '--i': i }"
            @click="go('/enterprise/insights?tab=emerging')"
          >
            <div class="emerging-card__head">
              <h3 class="emerging-card__name">{{ job.name }}</h3>
              <span class="emerging-card__heat"><el-icon><TrendCharts /></el-icon> +{{ job.heatGrowth }}%</span>
            </div>
            <span class="ent-tag ent-tag--accent">{{ job.industry }}</span>
            <p class="emerging-card__desc">{{ job.scenario }}</p>
            <div class="emerging-card__skills">
              <span v-for="s in job.techs" :key="s" class="ent-tag">{{ s }}</span>
            </div>
          </article>
        </div>
      </section>

      <!-- ===== 5. 招聘生态数据 ===== -->
      <section class="home-data reveal">
        <div class="data__bg" aria-hidden="true"></div>
        <header class="section__head section__head--center data__head">
          <h2 class="section__title">招聘闭环数据</h2>
          <p class="section__sub">从岗位标准到人岗匹配，持续验证招聘决策质量</p>
        </header>
        <div class="data__grid">
          <div class="data-cell data-cell--click" @click="go('/enterprise/jobs?status=recruiting')">
            <div class="data-cell__num">{{ counter.recruiting }}</div>
            <div class="data-cell__label">招聘中岗位</div>
          </div>
          <div class="data-cell data-cell--click" @click="go('/enterprise/talent')">
            <div class="data-cell__num" :class="{ urgent: data.recruitment.pendingResumes > 10 }">{{ counter.pending }}</div>
            <div class="data-cell__label">待筛选简历</div>
          </div>
          <div class="data-cell">
            <div class="data-cell__num">{{ counter.avgMatch }}<em>%</em></div>
            <div class="data-cell__label">平均人岗匹配</div>
          </div>
          <div class="data-cell data-cell--click" @click="go('/enterprise/talent')">
            <div class="data-cell__num">{{ counter.interview }}</div>
            <div class="data-cell__label">面试候选人</div>
          </div>
        </div>
        <div class="ent-card data__funnel-card">
          <h3 class="ent-card__title"><el-icon color="#409eff"><Filter /></el-icon> 招聘转化漏斗</h3>
          <div ref="funnelRef" class="data__funnel"></div>
        </div>
      </section>

      <!-- ===== 6. 三步快速接入 ===== -->
      <section class="home-section reveal">
        <header class="section__head section__head--center">
          <h2 class="section__title">三步形成岗位能力闭环</h2>
          <p class="section__sub">趋势发现 → 标准定义 → 匹配验证，让岗位能力持续演化</p>
        </header>

        <div class="steps">
          <template v-for="(step, i) in steps" :key="step.title">
            <article class="step-card reveal-item" :style="{ '--i': i }" @click="go(step.path)">
              <span class="step-card__no">{{ i + 1 }}</span>
              <span class="step-card__icon"><el-icon><component :is="step.icon" /></el-icon></span>
              <h3 class="step-card__title">{{ step.title }}</h3>
              <p class="step-card__desc">{{ step.desc }}</p>
            </article>
            <el-icon v-if="i < steps.length - 1" class="step-arrow"><ArrowRight /></el-icon>
          </template>
        </div>
      </section>

      <!-- ===== 7. 企业设置完善度（非阻塞） ===== -->
      <section class="home-section reveal">
        <div class="ent-card setup__card">
          <div class="setup__head">
            <div>
              <h2 class="section__title">企业岗位画像完善度</h2>
              <p class="section__sub">补齐企业行业、组织与岗位体系，输出更贴近实际的能力标准</p>
            </div>
            <div class="setup__ring">
              <el-progress type="circle" :percentage="data.setup.overall" :width="80" color="#13c2c2" />
            </div>
          </div>
          <div class="setup__items">
            <div v-for="item in data.setup.items" :key="item.key" class="setup__item" :class="{ done: item.done }">
              <el-icon class="setup__item-icon">
                <CircleCheckFilled v-if="item.done" />
                <Warning v-else />
              </el-icon>
              <div class="setup__item-text">
                <span class="setup__item-label">{{ item.label }}</span>
                <span class="setup__item-desc">{{ item.desc }}</span>
              </div>
              <el-button v-if="!item.done" link type="primary" @click="goSetup(item.key)">去完善</el-button>
              <span v-else class="setup__item-tag">已完成</span>
            </div>
          </div>
        </div>
      </section>
    </template>

    <el-empty v-else description="暂无数据" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from "vue";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import {
  Cpu,
  Top,
  ArrowRight,
  TrendCharts,
  DataAnalysis,
  MagicStick,
  Briefcase,
  UserFilled,
  OfficeBuilding,
  Filter,
  Promotion,
  Search,
  CircleCheckFilled,
  Warning,
} from "@element-plus/icons-vue";
import { getDashboard } from "@/api/enterprise/dashboard";

const router = useRouter();
const loading = ref(true);
const data = ref(null);
const trendRange = ref("30");

const marketRef = ref(null);
const funnelRef = ref(null);
const charts = [];
let marketChart = null;
let observer = null;

// 首屏 / 数据区动态计数
const counter = reactive({
  demand: 0,
  newJobs: 0,
  match: 0,
  recruiting: 0,
  pending: 0,
  avgMatch: 0,
  interview: 0,
});

// 核心能力卡片
const capabilities = [
  { title: "趋势与能力洞察", desc: "融合多源信号，解释岗位需求与能力迁移", icon: TrendCharts, tone: "a", path: "/enterprise/insights?tab=trends" },
  { title: "新兴岗位发现", desc: "从岗位聚类与证据链中识别高潜岗位", icon: DataAnalysis, tone: "b", path: "/enterprise/insights?tab=emerging" },
  { title: "岗位标准管理", desc: "沉淀岗位职责、必备能力与应用场景", icon: Briefcase, tone: "d", path: "/enterprise/jobs" },
  { title: "岗位智能优化", desc: "AI 生成优化建议，人工确认后形成可追溯版本", icon: MagicStick, tone: "c", path: "/enterprise/jobs?workbench=optimization" },
  { title: "人岗匹配诊断", desc: "以岗位—能力图谱解释候选人优势与缺口", icon: UserFilled, tone: "e", path: "/enterprise/talent" },
  { title: "企业能力配置", desc: "用企业业务场景约束岗位能力标准", icon: OfficeBuilding, tone: "f", path: "/enterprise/settings/profile" },
];

// 三步接入
const steps = [
  { title: "发现趋势与岗位信号", desc: "汇聚多源数据，定位值得布局的岗位方向", icon: Search, path: "/enterprise/insights?tab=trends" },
  { title: "定义与更新能力标准", desc: "对比历史版本，标注新增、删除、修改并人工确认", icon: MagicStick, path: "/enterprise/jobs?workbench=optimization" },
  { title: "发布并验证匹配效果", desc: "把岗位标准用于招聘，回收结果持续迭代", icon: Promotion, path: "/enterprise/jobs" },
];

const go = (path) => router.push(path);
const goSetup = (key) => {
  if (key === "organization") {
    router.push("/enterprise/settings/organization");
  } else if (key === "discovery") {
    router.push("/enterprise/settings/profile?tab=discovery");
  } else if (key === "recruitment" || key === "jobs") {
    router.push("/enterprise/settings/profile?tab=recruitment");
  } else {
    router.push("/enterprise/settings/profile");
  }
};

// 数字滚动动画（缓出）
const animateTo = (field, to, dur = 1200) => {
  const start = performance.now();
  const tick = (now) => {
    const p = Math.min(1, (now - start) / dur);
    const eased = 1 - Math.pow(1 - p, 3);
    counter[field] = Math.round(to * eased);
    if (p < 1) requestAnimationFrame(tick);
  };
  requestAnimationFrame(tick);
};

const runCounters = () => {
  const m = data.value.marketTrends;
  const r = data.value.recruitment;
  animateTo("demand", m.demandIndex);
  animateTo("newJobs", m.newJobs);
  animateTo("match", r.avgMatch);
  animateTo("avgMatch", r.avgMatch);
  animateTo("recruiting", r.recruitingJobs);
  animateTo("pending", r.pendingResumes);
  animateTo("interview", r.interviewCandidates);
};

const loadData = async () => {
  loading.value = true;
  try {
    data.value = await getDashboard();
  } finally {
    loading.value = false;
  }
  await nextTick();
  renderCharts();
  setupReveal();
  runCounters();
};

const renderCharts = () => {
  disposeCharts();
  if (marketRef.value) {
    marketChart = echarts.init(marketRef.value);
    charts.push(marketChart);
    renderMarketChart();
  }
  if (funnelRef.value) {
    const c = echarts.init(funnelRef.value);
    c.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c} 人" },
      series: [{
        type: "funnel", orient: "horizontal", funnelAlign: "center",
        left: 24, right: 24, top: 12, bottom: 56, min: 0,
        max: data.value.recruitment.funnel[0].value,
        label: {
          formatter: "{b}\n{c}",
          fontSize: 13,
          lineHeight: 17,
          distance: 8,
        },
        labelLine: { length: 10 },
        labelLayout: { hideOverlap: false },
        color: ["#409eff", "#13c2c2", "#67c23a", "#e6a23c"],
        data: data.value.recruitment.funnel.map((f) => ({ name: f.stage, value: f.value })),
      }],
    });
    charts.push(c);
  }
};

const renderMarketChart = () => {
  if (!marketChart) return;
  const src = trendRange.value === "7" ? data.value.marketTrends.range7 : data.value.marketTrends.range30;
  marketChart.setOption({
    tooltip: { trigger: "axis" },
    grid: { top: 24, bottom: 32, left: 44, right: 20 },
    xAxis: {
      type: "category", boundaryGap: false, data: src.dates,
      axisLabel: { interval: trendRange.value === "7" ? 0 : 4, color: "#94a3b8" },
      axisLine: { lineStyle: { color: "#e6ebf2" } },
    },
    yAxis: {
      type: "value", scale: true,
      axisLabel: { color: "#94a3b8" },
      splitLine: { lineStyle: { color: "#eef2f7" } },
    },
    series: [{
      type: "line", smooth: true, symbol: "circle", symbolSize: 6, data: src.values,
      lineStyle: { color: "#409eff", width: 3 },
      itemStyle: { color: "#409eff" },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: "rgba(64,158,255,0.22)" },
          { offset: 1, color: "rgba(64,158,255,0.02)" },
        ]),
      },
    }],
  });
};

const disposeCharts = () => {
  charts.forEach((c) => c && c.dispose());
  charts.length = 0;
  marketChart = null;
};

const resize = () => charts.forEach((c) => c && c.resize());

// 滚动进入视口的淡入上浮（尊重系统减弱动画偏好）
const setupReveal = () => {
  const els = document.querySelectorAll(".reveal");
  const reduce = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (reduce || !("IntersectionObserver" in window)) {
    els.forEach((el) => el.classList.add("in-view"));
    return;
  }
  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add("in-view");
          observer.unobserve(entry.target);
        }
      });
    },
    { threshold: 0.12 }
  );
  els.forEach((el) => observer.observe(el));
};

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  disposeCharts();
  if (observer) observer.disconnect();
});
</script>

<style scoped lang="scss">
.ent-home {
  display: flex;
  flex-direction: column;
  gap: 48px;
}

/* 滚动淡入上浮 */
.reveal {
  opacity: 0;
  transform: translateY(24px);
  transition: opacity 0.6s cubic-bezier(0.4, 0, 0.2, 1), transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}
.reveal.in-view { opacity: 1; transform: none; }
/* 子项在父级进入视口后依次上浮 */
.reveal-item {
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 0.5s cubic-bezier(0.4, 0, 0.2, 1), transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  transition-delay: calc(var(--i, 0) * 100ms);
}
.reveal.in-view .reveal-item { opacity: 1; transform: none; }

/* 区块标题 */
.section__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}
.section__head--center {
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 10px;
}
.section__title { margin: 0; font-size: 24px; font-weight: 800; color: #1f2d3d; }
.section__sub { margin: 0; font-size: 14px; color: #64748b; }

/* ===== 1. Hero ===== */
.home-hero {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  min-height: 360px;
  display: flex;
  align-items: center;
  color: #fff;
  background:
    linear-gradient(100deg, rgba(16, 22, 46, 0.94) 0%, rgba(23, 34, 63, 0.72) 46%, rgba(15, 47, 58, 0.42) 100%),
    url("https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=1800&q=80");
  background-size: cover;
  background-position: center right;
}
.hero__glows { position: absolute; inset: 0; pointer-events: none; }
.hero__glow { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.45; }
.hero__glow--a { width: 380px; height: 380px; background: #13c2c2; top: -100px; right: 8%; }
.hero__glow--b { width: 320px; height: 320px; background: #409eff; bottom: -150px; left: 14%; opacity: 0.34; }

.hero__inner {
  position: relative;
  padding: 52px 48px;
  max-width: 720px;
}
.hero__eyebrow {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 13px; letter-spacing: 1px;
  padding: 5px 14px; border-radius: 999px;
  color: #a5f3fc; background: rgba(19, 194, 194, 0.12);
  border: 1px solid rgba(94, 234, 212, 0.35);
  margin-bottom: 16px;
}
.hero__title { margin: 0; font-size: 38px; line-height: 1.2; font-weight: 800; }
.hero__summary {
  margin: 16px 0 0; font-size: 15px; line-height: 1.65;
  color: rgba(255, 255, 255, 0.78); max-width: 720px;
}
.hero__actions { display: flex; gap: 12px; flex-wrap: wrap; margin: 24px 0 32px; }
.hero__ghost {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.4);
  color: #fff;
}
.hero__ghost:hover { background: rgba(255, 255, 255, 0.12); border-color: #fff; color: #fff; }

.hero__stats { display: flex; align-items: center; gap: 32px; flex-wrap: wrap; }
.hero-stat__num {
  font-size: 34px; font-weight: 800; color: #fff; line-height: 1;
  em { font-style: normal; font-size: 16px; font-weight: 600; color: #5eead4; margin-left: 4px; }
}
.hero-stat__label { margin-top: 6px; font-size: 13px; color: rgba(255, 255, 255, 0.66); }
.hero-stat__divider { width: 1px; height: 38px; background: rgba(255, 255, 255, 0.16); }

/* ===== 2. 核心能力 ===== */
.cap-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}
.cap-card {
  background: #fff;
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  padding: 22px 22px;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  transition: transform 0.25s, box-shadow 0.25s, border-color 0.25s;
}
.cap-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 34px rgba(31, 45, 61, 0.12);
  border-color: transparent;
}
.cap-card:hover .cap-card__link { color: #409eff; gap: 8px; }
.cap-card__icon {
  display: inline-flex; align-items: center; justify-content: center;
  width: 48px; height: 48px; border-radius: 12px;
  font-size: 23px; color: #fff; margin-bottom: 14px;
}
.cap-card__icon--a { background: linear-gradient(135deg, #409eff, #13c2c2); }
.cap-card__icon--b { background: linear-gradient(135deg, #13c2c2, #67c23a); }
.cap-card__icon--c { background: linear-gradient(135deg, #6366f1, #409eff); }
.cap-card__icon--d { background: linear-gradient(135deg, #409eff, #6366f1); }
.cap-card__icon--e { background: linear-gradient(135deg, #13c2c2, #409eff); }
.cap-card__icon--f { background: linear-gradient(135deg, #22b8cf, #13c2c2); }
.cap-card__title { margin: 0 0 6px; font-size: 18px; font-weight: 700; color: #1f2d3d; }
.cap-card__desc { margin: 0 0 12px; font-size: 13px; line-height: 1.6; color: #64748b; }
.cap-card__link {
  display: inline-flex; align-items: center; gap: 4px;
  font-size: 14px; font-weight: 600; color: #94a3b8;
  transition: color 0.2s, gap 0.2s;
}

/* ===== 通用统计卡 ===== */
.stat { display: flex; flex-direction: column; gap: 6px; }
.stat__label { font-size: 14px; color: #64748b; }
.stat__value { font-size: 30px; font-weight: 800; color: #1f2d3d; }
.stat__foot { font-size: 13px; color: #94a3b8; display: inline-flex; align-items: center; gap: 4px; }
.stat__foot.up { color: #67c23a; }
.stat--tags { gap: 10px; }
.stat__tags { display: flex; flex-wrap: wrap; gap: 8px; }

/* ===== 3. 市场趋势 ===== */
.trends__body {
  display: grid;
  grid-template-columns: minmax(0, 2.4fr) minmax(0, 1fr);
  gap: 20px;
  align-items: stretch;
}
.trends__chart-card { display: flex; }
.trends__chart { width: 100%; height: 280px; }
.trends__side { display: grid; grid-template-rows: repeat(3, 1fr); gap: 12px; }

/* ===== 4. 新兴岗位 ===== */
.emerging__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
}
.emerging-card {
  padding: 20px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: transform 0.2s, box-shadow 0.2s;
}
.emerging-card:hover { transform: translateY(-4px); box-shadow: 0 12px 30px rgba(31, 45, 61, 0.12); }
.emerging-card__head { display: flex; align-items: center; justify-content: space-between; }
.emerging-card__name { margin: 0; font-size: 18px; font-weight: 700; color: #1f2d3d; }
.emerging-card__heat { display: inline-flex; align-items: center; gap: 4px; color: #f56c6c; font-weight: 600; font-size: 14px; }
.emerging-card__desc { margin: 0; font-size: 14px; line-height: 1.7; color: #64748b; }
.emerging-card__skills { display: flex; flex-wrap: wrap; gap: 8px; margin-top: auto; }

/* ===== 5. 招聘生态数据 ===== */
.home-data {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  padding: 40px 32px 32px;
  background: linear-gradient(135deg, #0f2f3a 0%, #17223f 60%, #10162e 100%);
  color: #fff;
}
.data__bg {
  position: absolute; inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse at 70% 30%, #000 10%, transparent 72%);
}
.data__head { position: relative; margin-bottom: 28px; }
.data__head .section__title { color: #fff; }
.data__head .section__sub { color: rgba(255, 255, 255, 0.7); }
.data__grid {
  position: relative;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 22px;
}
.data-cell {
  text-align: center;
  padding: 18px 10px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: transform 0.2s, background 0.2s;
}
.data-cell--click { cursor: pointer; }
.data-cell--click:hover { transform: translateY(-4px); background: rgba(255, 255, 255, 0.1); }
.data-cell__num {
  font-size: 38px; font-weight: 800; line-height: 1; color: #fff;
  em { font-style: normal; font-size: 20px; color: #5eead4; margin-left: 2px; }
}
.data-cell__num.urgent { color: #ffb4b4; }
.data-cell__label { margin-top: 8px; font-size: 13px; color: rgba(255, 255, 255, 0.7); }
.data__funnel-card { position: relative; }
.data__funnel { height: 260px; }

/* ===== 6. 三步接入 ===== */
.steps {
  display: flex;
  align-items: stretch;
  gap: 8px;
}
.step-card {
  flex: 1;
  text-align: center;
  padding: 24px 18px;
  background: #fff;
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  cursor: pointer;
  position: relative;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
  transition: transform 0.25s, box-shadow 0.25s;
}
.step-card:hover { transform: translateY(-4px); box-shadow: 0 14px 34px rgba(31, 45, 61, 0.12); }
.step-card__no {
  position: absolute; top: 16px; right: 18px;
  font-size: 34px; font-weight: 800; color: #eef2f7; line-height: 1;
}
.step-card__icon {
  display: inline-flex; align-items: center; justify-content: center;
  width: 50px; height: 50px; border-radius: 14px;
  font-size: 23px; color: #fff; margin-bottom: 12px;
  background: linear-gradient(135deg, #409eff, #13c2c2);
}
.step-card__title { margin: 0 0 6px; font-size: 17px; font-weight: 700; color: #1f2d3d; }
.step-card__desc { margin: 0; font-size: 13px; line-height: 1.6; color: #64748b; }
.step-arrow { font-size: 22px; color: #c0c4cc; align-self: center; flex-shrink: 0; }

/* ===== 7. 企业设置完善度 ===== */
.setup__card { padding: 22px; }
.setup__head { display: flex; align-items: center; justify-content: space-between; gap: 24px; margin-bottom: 24px; }
.setup__items { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.setup__item {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 16px; border: 1px solid #e6ebf2; border-radius: 10px; background: #fafbfc;
}
.setup__item.done { background: #f3faf6; border-color: #dcefe4; }
.setup__item-icon { font-size: 22px; color: #e6a23c; flex-shrink: 0; }
.setup__item.done .setup__item-icon { color: #67c23a; }
.setup__item-text { display: flex; flex-direction: column; gap: 2px; flex: 1; min-width: 0; }
.setup__item-label { font-size: 15px; font-weight: 600; color: #1f2d3d; }
.setup__item-desc { font-size: 12px; color: #94a3b8; }
.setup__item-tag { font-size: 13px; color: #67c23a; }

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .ent-home { gap: 40px; }
  .cap-grid { grid-template-columns: repeat(2, 1fr); }
  .trends__body { grid-template-columns: 1fr; }
  .trends__side { grid-template-rows: none; grid-template-columns: repeat(3, 1fr); }
  .emerging__grid { grid-template-columns: 1fr 1fr; }
  .data__grid { grid-template-columns: repeat(2, 1fr); }
  .hero__title { font-size: 36px; }
  .steps { flex-direction: column; }
  .step-arrow { transform: rotate(90deg); }
}
@media (max-width: 640px) {
  .ent-home { gap: 32px; }
  .hero__inner { padding: 48px 24px 40px; }
  .hero__title { font-size: 28px; }
  .hero__summary { font-size: 15px; }
  .hero__stats { gap: 22px; }
  .hero-stat__num { font-size: 30px; }
  .hero-stat__divider { display: none; }
  .cap-grid { grid-template-columns: 1fr; }
  .trends__side { grid-template-columns: 1fr; }
  .emerging__grid { grid-template-columns: 1fr; }
  .data__grid { grid-template-columns: 1fr 1fr; }
  .data-cell__num { font-size: 34px; }
  .setup__items { grid-template-columns: 1fr; }
  .section__title { font-size: 24px; }
  .section__head { flex-direction: column; align-items: flex-start; }
  .section__head--center { align-items: center; }
  .reveal { transform: translateY(12px); transition-duration: 0.4s; }
}
</style>
