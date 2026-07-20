<template>
  <div class="profile-page">
    <CandidateNavbar />
    <main>
      <header class="profile-hero">
        <div class="user">
          <span class="avatar">林</span>
          <div>
            <small>PERSONAL SKILL PORTRAIT</small>
            <h1>林晓 · 个人技能画像</h1>
            <p>求职方向：Java 后端开发 / AI 应用工程师</p>
          </div>
        </div>
        <div class="updated">
          <i class="fas fa-clock"></i> 画像更新于 2026-07-16 15:20
        </div>
      </header>
      <section class="profile-actions">
        <div>
          <b>个人画像已生成</b>
          <p>基于技能、项目经历和职业偏好生成完整简历内容。</p>
        </div>
        <button type="button" @click="generateResume">
          <i class="fas fa-file-pen"></i> 根据画像生成完整简历
        </button>
      </section>

      <section class="metrics">
        <article v-for="m in metrics" :key="m.label">
          <span :style="{ background: m.color }">
            <i :class="m.icon"></i>
          </span>
          <div>
            <b>{{ m.value }}</b>
            <p>{{ m.label }}</p>
          </div>
        </article>
      </section>

      <section class="emerging-recommendations">
        <div class="section-head">
          <div>
            <span>EMERGING JOBS</span>
            <h2>基于画像推荐的新型岗位</h2>
            <p>综合技能、项目经历和职业性格，推荐更有发展潜力的岗位方向。</p>
          </div>
          <router-link to="/jobs">查看全部岗位</router-link>
        </div>
        <div class="recommend-switch" role="tablist">
          <button type="button" :class="{ active: recommendationType === 'regular' }" @click="recommendationType = 'regular'">
            普通岗位
          </button>
          <button type="button" :class="{ active: recommendationType === 'emerging' }" @click="recommendationType = 'emerging'">
            <i class="fas fa-star"></i> 新型岗位
          </button>
        </div>
        <h3 v-if="recommendationType === 'regular'" class="recommend-module-title">普通岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'regular'">
            <article v-for="job in regularJobs" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em :class="job.trend > 0 ? 'rise' : 'fall'">
                {{ job.trend > 0 ? '↑' : '↓' }} {{ Math.abs(job.trend) }}%
              </em>
            </header>
            <h3>{{ job.name }}</h3>
            <p>{{ job.reason }}</p>
            <div class="job-fit"><span>画像适配度</span><b>{{ job.match }}%</b></div>
              <router-link :to="{ path: '/jobs', query: { jobId: job.id } }">查看岗位详情</router-link>
            </article>
          </template>
        </div>
        <h3 v-if="recommendationType === 'emerging'" class="recommend-module-title emerging-title">新型岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'emerging'">
            <article v-for="job in emergingJobs" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em :class="job.trend > 0 ? 'rise' : 'fall'">
                {{ job.trend > 0 ? '↑' : '↓' }} {{ Math.abs(job.trend) }}%
              </em>
            </header>
            <h3>{{ job.name }}</h3>
            <p>{{ job.reason }}</p>
            <div class="job-fit">
              <span>画像适配度</span>
              <b>{{ job.match }}%</b>
            </div>
              <router-link :to="{ path: '/jobs', query: { jobId: job.id } }">查看岗位详情</router-link>
            </article>
          </template>
        </div>
      </section>

      <section class="visual-grid">
        <article>
          <header>
            <h2>技能雷达图</h2>
            <span>六维能力评估</span>
          </header>
          <div ref="radarChart" class="chart"></div>
        </article>
        <article>
          <header>
            <h2>技能分类环形图</h2>
            <span>技能结构分布</span>
          </header>
          <div ref="pieChart" class="chart"></div>
        </article>
        <article>
          <header>
            <h2>技能熟练度</h2>
            <span>TOP 8 核心技能</span>
          </header>
          <div ref="barChart" class="chart"></div>
        </article>
        <article>
          <header>
            <h2>技能成长趋势</h2>
            <span>近 6 个月</span>
          </header>
          <div ref="trendChart" class="chart"></div>
        </article>
        <article class="graph-panel">
          <header>
            <h2>个人技能关系图谱</h2>
            <span>技能关联与能力辐射</span>
          </header>
          <div ref="graphChart" class="graph"></div>
        </article>
      </section>

      <section class="skill-section">
        <div class="section-head">
          <div>
            <span>SKILL LIBRARY</span>
            <h2>技能列表</h2>
            <p>共 28 项技能，其中 9 项已通过项目或证书验证。</p>
          </div>
          <div class="legend">
            <i></i> 已确认 <i></i> 待确认
          </div>
        </div>

        <div class="category-tabs">
          <button
            v-for="cat in categories"
            :key="cat"
            :class="{ active: activeCategory === cat }"
            @click="activeCategory = cat"
          >
            {{ cat }}
          </button>
        </div>

        <div class="skill-table">
          <div class="table-head">
            <span>技能名称</span>
            <span>熟练度</span>
            <span>使用年限</span>
            <span>技能来源</span>
            <span>确认状态</span>
            <span>技能证据</span>
          </div>
          <div
            v-for="skill in displayedSkills"
            :key="skill.name"
            class="table-row"
          >
            <b>{{ skill.name }}</b>
            <div class="level">
              <i :style="{ width: skill.level + '%' }"></i>
              <em>{{ skill.level }}%</em>
            </div>
            <span>{{ skill.years }}</span>
            <span class="source">{{ skill.source }}</span>
            <span :class="['confirm', skill.confirmed ? 'yes' : 'no']">
              {{ skill.confirmed ? '● 已确认' : '○ 待确认' }}
            </span>
            <button @click="showEvidence(skill)">查看证据</button>
          </div>
        </div>
      </section>
    </main>

    <el-dialog v-model="evidenceVisible" title="技能证据" width="520px">
      <div v-if="selectedSkill" class="evidence">
        <h2>{{ selectedSkill.name }}</h2>
        <p>来源：{{ selectedSkill.source }}</p>
        <div>
          <i class="fas fa-folder-open"></i>
          <span>
            <b>企业级项目实践记录</b>
            <small>负责核心模块开发与性能优化，持续使用 {{ selectedSkill.years }}</small>
          </span>
        </div>
        <div>
          <i class="fas fa-certificate"></i>
          <span>
            <b>技能评估结果</b>
            <small>综合熟练度 {{ selectedSkill.level }}%，能力表现稳定</small>
          </span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const metrics = [
  { label: '技能数量', value: '28', icon: 'fas fa-layer-group', color: '#0e8297' },
  { label: '核心技能数量', value: '9', icon: 'fas fa-star', color: '#695bd7' },
  { label: '平均熟练度', value: '76%', icon: 'fas fa-chart-line', color: '#e69a39' },
  { label: '资料完整度', value: '88%', icon: 'fas fa-circle-check', color: '#1b9b6a' },
];
const emergingJobs = [
  {
    id: 2,
    name: '生成式 AI 应用工程师',
    tag: '高增长岗位',
    trend: 42,
    match: 86,
    reason: '你的 Python、工程实践与业务分析能力适合大模型应用落地。',
  },
  {
    id: 4,
    name: '云原生平台工程师',
    tag: '稳定增长',
    trend: 28,
    match: 81,
    reason: 'Java、微服务和 Docker 能力可平滑迁移到平台工程方向。',
  },
  {
    id: 3,
    name: '传统报表开发工程师',
    tag: '谨慎推荐',
    trend: -8,
    match: 72,
    reason: '基础技能匹配，但岗位增长放缓，建议优先考虑数据智能方向。',
  },
];
const regularJobs = [
  {
    id: 1,
    name: 'Java 后端开发工程师',
    tag: '成熟岗位',
    trend: 12,
    match: 91,
    reason: '你的 Java、Spring Boot 和数据库经验与岗位要求高度匹配。',
  },
  {
    id: 3,
    name: '数据分析师',
    tag: '稳定岗位',
    trend: 8,
    match: 84,
    reason: '你的 SQL、Python 和业务分析能力适合数据驱动型团队。',
  },
];
const router = useRouter();
const recommendationType = ref('regular');

/**
 * 根据当前个人技能画像生成完整简历。
 * @returns {void} 跳转到简历意向页面并预填求职方向。
 */
function generateResume() {
  ElMessage.success('正在根据个人画像整理完整简历');
  router.push({
    path: '/candidate/resume-intent',
    query: { job: 'Java 后端开发工程师' },
  });
}

const categories = [
  '编程语言',
  '开发框架',
  '数据库',
  '中间件',
  '开发工具',
  '算法与理论',
  '行业能力',
  '通用能力',
];

const activeCategory = ref('编程语言');

const skillData = {
  编程语言: [
    ['Java', 92, '4 年', '项目经历', true],
    ['Python', 78, '2 年', '课程 + 项目', true],
    ['JavaScript', 72, '2 年', '项目经历', true],
    ['Go', 55, '6 个月', '自主学习', false],
  ],
  开发框架: [
    ['Spring Boot', 90, '3 年', '项目经历', true],
    ['Vue', 76, '2 年', '项目经历', true],
    ['MyBatis', 85, '3 年', '项目经历', true],
  ],
  数据库: [
    ['MySQL', 88, '4 年', '项目经历', true],
    ['Redis', 79, '2 年', '项目经历', true],
    ['MongoDB', 62, '1 年', '实验项目', false],
  ],
  中间件: [
    ['RabbitMQ', 73, '1 年', '项目经历', true],
    ['Kafka', 58, '6 个月', '自主学习', false],
  ],
  开发工具: [
    ['Git', 90, '4 年', '日常开发', true],
    ['Docker', 75, '2 年', '项目经历', true],
    ['Linux', 78, '3 年', '项目经历', true],
  ],
  算法与理论: [
    ['数据结构', 82, '3 年', '课程 + 笔试', true],
    ['机器学习', 65, '1 年', '课程项目', false],
  ],
  行业能力: [
    ['业务建模', 72, '2 年', '项目经历', true],
    ['需求分析', 76, '2 年', '项目经历', true],
  ],
  通用能力: [
    ['团队协作', 88, '4 年', '项目经历', true],
    ['沟通表达', 80, '4 年', '实践评价', true],
    ['问题解决', 86, '4 年', '项目经历', true],
  ],
};

/**
 * 根据当前选中的分类，计算展示的技能列表
 * @returns {Array} 转换为对象数组的技能数据
 */
const displayedSkills = computed(() => {
  return (skillData[activeCategory.value] || []).map(
    ([name, level, years, source, confirmed]) => ({
      name,
      level,
      years,
      source,
      confirmed,
    })
  );
});

const evidenceVisible = ref(false);
const selectedSkill = ref();

/**
 * 展示技能证据弹窗
 * @param {Object} skill - 技能数据对象
 */
const showEvidence = (skill) => {
  selectedSkill.value = skill;
  evidenceVisible.value = true;
};

const radarChart = ref();
const pieChart = ref();
const barChart = ref();
const trendChart = ref();
const graphChart = ref();
const charts = [];

/**
 * 初始化所有 ECharts 图表
 * 包括：雷达图、环形图、柱状图、趋势折线图、关系图谱
 */
const initCharts = () => {
  const palette = [
    '#0e8297',
    '#5e6bd7',
    '#22a778',
    '#eca33e',
    '#4ba3e3',
    '#a766cf',
  ];

  // 技能雷达图
  const radar = echarts.init(radarChart.value);
  radar.setOption({
    radar: {
      indicator: [
        { name: '工程实践', max: 100 },
        { name: '编程基础', max: 100 },
        { name: '架构设计', max: 100 },
        { name: '数据能力', max: 100 },
        { name: '算法理论', max: 100 },
        { name: '通用能力', max: 100 },
      ],
      splitArea: {
        areaStyle: { color: ['#fff', '#f2fafb'] },
      },
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: [88, 90, 75, 78, 68, 85],
            areaStyle: { color: 'rgba(14, 130, 151, 0.22)' },
            lineStyle: { color: '#0e8297' },
          },
        ],
      },
    ],
  });
  charts.push(radar);

  // 技能分类环形图
  const pie = echarts.init(pieChart.value);
  pie.setOption({
    color: palette,
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['44%', '68%'],
        center: ['50%', '43%'],
        label: { show: false },
        data: categories.slice(0, 6).map((name, i) => ({
          name,
          value: [4, 5, 3, 3, 5, 3][i],
        })),
      },
    ],
  });
  charts.push(pie);

  // 技能熟练度柱状图
  const bar = echarts.init(barChart.value);
  bar.setOption({
    grid: { left: 70, right: 30, top: 15, bottom: 25 },
    xAxis: { type: 'value', max: 100 },
    yAxis: {
      type: 'category',
      data: ['Redis', 'Vue', 'Python', 'MySQL', 'Spring', 'Java'],
    },
    series: [
      {
        type: 'bar',
        data: [79, 76, 78, 88, 90, 92],
        itemStyle: { color: '#1591a6', borderRadius: [0, 7, 7, 0] },
        label: { show: true, position: 'right', formatter: '{c}%' },
      },
    ],
  });
  charts.push(bar);

  // 技能成长趋势折线图
  const trend = echarts.init(trendChart.value);
  trend.setOption({
    grid: { left: 40, right: 20, top: 18, bottom: 28 },
    xAxis: {
      type: 'category',
      data: ['2月', '3月', '4月', '5月', '6月', '7月'],
    },
    yAxis: { type: 'value', min: 50, max: 100 },
    series: [
      {
        type: 'line',
        smooth: true,
        data: [61, 64, 68, 70, 74, 76],
        symbolSize: 8,
        lineStyle: { color: '#6c5dd3', width: 3 },
        areaStyle: { color: 'rgba(108, 93, 211, 0.15)' },
      },
    ],
  });
  charts.push(trend);

  // 个人技能关系图谱
  const graph = echarts.init(graphChart.value);
  const nodes = [
    ['个人技能', 58, 0],
    ['Java', 42, 1],
    ['Spring', 38, 1],
    ['数据库', 38, 2],
    ['工程能力', 40, 2],
    ['AI应用', 38, 3],
    ['Python', 34, 3],
    ['团队协作', 34, 4],
    ['微服务', 31, 1],
    ['Redis', 29, 2],
    ['Docker', 29, 2],
    ['机器学习', 28, 3],
  ].map(([name, symbolSize, category]) => ({ name, symbolSize, category }));

  const categoryNames = ['核心', '后端', '工程', 'AI', '通用'];

  graph.setOption({
    color: palette,
    legend: { data: categoryNames, bottom: 5 },
    series: [
      {
        type: 'graph',
        layout: 'force',
        roam: true,
        categories: categoryNames.map((name) => ({ name })),
        data: nodes,
        links: nodes.slice(1).map((n) => ({
          source: '个人技能',
          target: n.name,
        })),
        force: { repulsion: 180, edgeLength: 80 },
        label: { show: true, color: '#284956' },
        lineStyle: { color: '#bfd5d9' },
      },
    ],
  });
  charts.push(graph);
};

/**
 * 调整全部画像图表尺寸，使其在全屏和窗口缩放时保持居中。
 * @returns {void} 重新计算全部 ECharts 实例尺寸。
 */
function resizeCharts() {
  charts.forEach((chart) => chart.resize());
}

onMounted(() => {
  nextTick(() => {
    initCharts();
    resizeCharts();
    window.addEventListener('resize', resizeCharts);
  });
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts);
  charts.forEach((chart) => chart.dispose());
});
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f3f7f9;
  color: #173443;
}

.profile-page main {
  max-width: 1440px;
  margin: auto;
  padding: 30px 24px 60px;
}

.profile-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 25px 30px;
  background: linear-gradient(120deg, #e2f7f9, #fff);
  border: 1px solid #cee7ea;
  border-radius: 17px;
}

.user {
  display: flex;
  gap: 16px;
  align-items: center;
}

.avatar {
  width: 62px;
  height: 62px;
  border-radius: 18px;
  display: grid;
  place-items: center;
  background: #0e8297;
  color: #fff;
  font-size: 26px;
  font-weight: 800;
}

.user small,
.section-head > div > span {
  color: #0e8297;
  font-weight: 700;
}

.user h1 {
  margin: 5px 0;
}

.user p,
.updated {
  color: #6e838c;
}

.metrics {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 18px 0;
}

.profile-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin: 16px 0;
  padding: 18px 22px;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 14px;
}

.profile-actions p {
  margin: 5px 0 0;
  color: #d8f4f7;
}

.profile-actions button {
  padding: 11px 17px;
  color: #0e7183;
  font-weight: 700;
  cursor: pointer;
  background: #fff;
  border: 0;
  border-radius: 9px;
}

.metrics article {
  background: #fff;
  border: 1px solid #e0e9eb;
  border-radius: 14px;
  padding: 18px;
  display: flex;
  gap: 13px;
  align-items: center;
}

.metrics article > span {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  color: #fff;
  display: grid;
  place-items: center;
}

.metrics b {
  font-size: 24px;
}

.metrics p {
  margin: 4px 0 0;
  color: #7a8e97;
  font-size: 12px;
}

.emerging-recommendations {
  padding: 22px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid #d6e8eb;
  border-radius: 15px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.06);
}

.emerging-recommendations .section-head a {
  color: #0e8297;
  font-weight: 700;
  text-decoration: none;
}

.emerging-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-top: 20px;
}

.recommend-module-title {
  padding-left: 10px;
  margin: 22px 0 0;
  color: #28515d;
  font-size: 16px;
  border-left: 4px solid #6b7bd6;
}

.recommend-switch {
  display: flex;
  gap: 8px;
  margin-top: 20px;
  padding: 5px;
  width: fit-content;
  background: #e9f5f6;
  border-radius: 10px;
}

.recommend-switch button {
  padding: 9px 16px;
  color: #5c747d;
  font-weight: 700;
  cursor: pointer;
  background: transparent;
  border: 0;
  border-radius: 7px;
}

.recommend-switch button.active {
  color: #fff;
  background: #0e8297;
  box-shadow: 0 3px 8px rgba(14, 130, 151, 0.2);
}

.recommend-module-title.emerging-title {
  margin-top: 28px;
  border-left-color: #0e8297;
}

.emerging-grid article {
  padding: 18px;
  background: linear-gradient(145deg, #f5fbfc, #eaf6f7);
  border: 1px solid #d5e9ec;
  border-radius: 12px;
}

.emerging-grid header,
.job-fit {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.emerging-grid header > span {
  padding: 5px 8px;
  color: #08798c;
  font-size: 11px;
  background: #dff5f7;
  border-radius: 6px;
}

.emerging-grid em {
  font-style: normal;
  font-weight: 800;
}

.emerging-grid .rise {
  color: #159463;
}

.emerging-grid .fall {
  color: #d05b55;
}

.emerging-grid h3 {
  margin: 16px 0 8px;
}

.emerging-grid p {
  min-height: 48px;
  color: #657b85;
  line-height: 1.6;
}

.job-fit {
  padding: 10px 0;
  margin: 13px 0;
  border-top: 1px solid #dcebed;
}

.job-fit b {
  color: #0e8297;
  font-size: 20px;
}

.emerging-grid article > a {
  display: block;
  padding: 9px;
  color: #fff;
  font-weight: 700;
  text-align: center;
  text-decoration: none;
  background: #0e8297;
  border-radius: 8px;
}

.visual-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.visual-grid article,
.skill-section {
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 15px;
  padding: 19px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.05);
}

.visual-grid header {
  display: flex;
  justify-content: space-between;
}

.visual-grid h2 {
  font-size: 17px;
  margin: 0;
}

.visual-grid header span {
  font-size: 12px;
  color: #82959d;
}

.chart {
  width: 100%;
  max-width: 620px;
  height: 280px;
  margin: 0 auto;
}

.graph-panel {
  grid-column: 1 / -1;
}

.graph {
  width: 100%;
  max-width: 1050px;
  height: 400px;
  margin: 0 auto;
}

.skill-section {
  margin-top: 18px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: end;
}

.section-head h2 {
  margin: 5px 0;
}

.section-head p {
  color: #71858e;
  margin: 0;
}

.legend {
  color: #71858e;
  font-size: 12px;
}

.legend i {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #179a68;
  margin: 0 5px 0 12px;
}

.legend i:nth-child(2) {
  background: #a2b0b6;
}

.category-tabs {
  display: flex;
  gap: 7px;
  overflow: auto;
  margin: 20px 0;
}

.category-tabs button {
  border: 0;
  border-radius: 8px;
  background: #eef4f5;
  color: #526c77;
  padding: 9px 13px;
  white-space: nowrap;
  cursor: pointer;
}

.category-tabs button.active {
  background: #0e8297;
  color: #fff;
}

.table-head,
.table-row {
  display: grid;
  grid-template-columns: 1.1fr 1.5fr 0.7fr 1fr 0.8fr 0.6fr;
  gap: 12px;
  align-items: center;
  padding: 13px;
}

.table-head {
  background: #f3f8f9;
  color: #71858e;
  font-size: 12px;
  border-radius: 9px;
}

.table-row {
  border-bottom: 1px solid #edf2f3;
}

.level {
  display: flex;
  gap: 8px;
  align-items: center;
  height: 7px;
  background: #e8eff1;
  border-radius: 5px;
}

.level i {
  height: 100%;
  background: #13a0b6;
  border-radius: 5px;
}

.level em {
  font-style: normal;
  font-size: 11px;
  color: #536e78;
}

.source {
  color: #687e88;
}

.confirm {
  font-size: 12px;
}

.confirm.yes {
  color: #138b61;
}

.confirm.no {
  color: #a47b3c;
}

.table-row button {
  border: 1px solid #a4d4db;
  background: #fff;
  color: #087b8f;
  border-radius: 7px;
  padding: 7px;
  cursor: pointer;
}

.evidence > div {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 14px;
  background: #f4f9fa;
  margin-top: 10px;
  border-radius: 10px;
}

.evidence > div i {
  color: #0e8297;
  font-size: 20px;
}

.evidence small {
  display: block;
  color: #748892;
  margin-top: 5px;
}

@media (max-width: 800px) {
  .metrics,
  .visual-grid {
    grid-template-columns: 1fr;
  }

  .graph-panel {
    grid-column: auto;
  }

  .profile-hero {
    align-items: flex-start;
  }

  .emerging-grid {
    grid-template-columns: 1fr;
  }

  .updated {
    display: none;
  }

  .skill-table {
    overflow: auto;
  }

  .table-head,
  .table-row {
    min-width: 850px;
  }
}
</style>
