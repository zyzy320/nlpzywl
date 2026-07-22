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

      <section id="profile-match" class="profile-match-section">
        <div class="match-section-title">
          <div><span>01</span><div><h2>人岗匹配</h2><p>结合已完成的学习任务，重新评估个人能力与岗位要求</p></div></div>
          <button type="button" @click="refreshProfileMatch">根据学习进度重新匹配</button>
        </div>
        <div class="profile-match-overview">
          <article class="profile-score-card">
            <div class="profile-score-ring"><strong>{{ profileMatch }}</strong><small>综合匹配度</small></div>
            <h3>匹配良好，建议投递</h3>
            <p>核心技术栈基本满足岗位要求，补齐云原生实践后竞争力会明显提升。</p>
          </article>
          <article class="match-dimensions">
          <div v-for="item in matchDimensions" :key="item.name" class="match-dimension">
            <div><b>{{ item.name }}</b><strong>{{ item.score }}%</strong></div>
            <div class="dimension-track"><i :style="{ width: `${item.score}%` }"></i></div>
          </div>
        </article>
        <article class="profile-gap-card">
          <h3>能力差距摘要</h3>
          <div class="gap-line"><b>已满足技能</b><span v-for="skill in matchedProfileSkills" :key="skill" class="gap-met">{{ skill }}</span></div>
          <div class="gap-line"><b>需要补齐</b><span v-for="skill in missingProfileSkills" :key="skill" class="gap-missing">{{ skill }}</span></div>
          <p><i class="fas fa-lightbulb"></i> 优先学习 Kubernetes 和系统设计，预计可提升 8% 匹配度。</p>
          <router-link class="gap-learning-link" to="#learning-plan">进入学习计划 <i class="fas fa-arrow-right"></i></router-link>
        </article>
        </div>
      </section>

      <section id="emerging-jobs" class="emerging-recommendations">
        <div class="section-head">
          <div class="section-title-with-index">
            <span class="section-index">02</span>
            <div>
              <span>EMERGING JOBS</span>
              <h2>基于画像推荐的新兴岗位</h2>
              <p>综合技能、项目经历和职业性格，推荐更有发展潜力的岗位方向。</p>
            </div>
          </div>
          <router-link to="/jobs">查看全部岗位</router-link>
        </div>
        <div class="recommend-switch" role="tablist">
          <button type="button" :class="{ active: recommendationType === 'regular' }" @click="selectRecommendation('regular')">
            普通岗位
          </button>
          <button type="button" :class="{ active: recommendationType === 'emerging' }" @click="selectRecommendation('emerging')">
            <i class="fas fa-star"></i> 新兴岗位
          </button>
        </div>
        <h3 v-if="recommendationType === 'regular'" class="recommend-module-title">普通岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'regular'">
            <article v-for="job in (showAllRecommendations ? regularJobs : regularJobs.slice(0, 3))" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em :class="job.trend > 0 ? 'rise' : 'fall'">
                {{ job.trend > 0 ? '↑' : '↓' }} {{ Math.abs(job.trend) }}%
              </em>
            </header>
            <h3>{{ job.name }}<i v-if="job.trend >= 20" class="fas fa-fire trend-fire" title="高增长岗位"></i></h3>
            <p>{{ job.reason }}</p>
            <div class="job-fit"><span>画像适配度</span><b>{{ job.match }}%</b></div>
              <router-link :to="{ path: '/jobs', query: { jobId: job.id } }">查看岗位详情</router-link>
            </article>
          </template>
        </div>
        <button v-if="recommendationType === 'regular' && regularJobs.length > 3" type="button" class="recommend-expand" @click="showAllRecommendations = !showAllRecommendations"><i class="fas" :class="showAllRecommendations ? 'fa-angle-up' : 'fa-angle-down'"></i>{{ showAllRecommendations ? '收起岗位' : '展开更多岗位' }}</button>
        <h3 v-if="recommendationType === 'emerging'" class="recommend-module-title emerging-title">新兴岗位</h3>
        <div class="emerging-grid">
          <template v-if="recommendationType === 'emerging'">
            <article v-for="job in (showAllRecommendations ? emergingJobs : emergingJobs.slice(0, 3))" :key="job.id">
            <header>
              <span>{{ job.tag }}</span>
              <em :class="job.trend > 0 ? 'rise' : 'fall'">
                {{ job.trend > 0 ? '↑' : '↓' }} {{ Math.abs(job.trend) }}%
              </em>
            </header>
            <h3>{{ job.name }}<i v-if="job.trend >= 20" class="fas fa-fire trend-fire" title="高增长岗位"></i></h3>
            <p>{{ job.reason }}</p>
            <div class="job-fit">
              <span>画像适配度</span>
              <b>{{ job.match }}%</b>
            </div>
              <router-link :to="{ path: '/jobs', query: { jobId: job.id } }">查看岗位详情</router-link>
            </article>
          </template>
        </div>
        <button v-if="recommendationType === 'emerging' && emergingJobs.length > 3" type="button" class="recommend-expand" @click="showAllRecommendations = !showAllRecommendations"><i class="fas" :class="showAllRecommendations ? 'fa-angle-up' : 'fa-angle-down'"></i>{{ showAllRecommendations ? '收起岗位' : '展开更多岗位' }}</button>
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

      <!-- <section class="ability-gap-section">
        <div class="section-head">
          <div>
            <span>ABILITY GAP</span>
            <h2>能力差距</h2>
            <p>根据目标岗位要求识别当前能力短板，明确下一步提升方向。</p>
          </div>
          <strong class="gap-improvement">预计提升 8%</strong>
        </div>
        <div class="ability-gap-grid">
          <article>
            <h3><i class="fas fa-circle-check"></i> 已掌握技能</h3>
            <div class="ability-tags"><span v-for="skill in matchedProfileSkills" :key="skill" class="gap-met">{{ skill }}</span></div>
          </article>
          <article>
            <h3><i class="fas fa-arrow-trend-up"></i> 需要补齐</h3>
            <div class="ability-tags"><span v-for="skill in missingProfileSkills" :key="skill" class="gap-missing">{{ skill }}</span></div>
          </article>
          <article class="gap-suggestion">
            <h3><i class="fas fa-lightbulb"></i> 提升建议</h3>
            <p>优先学习 Kubernetes 和系统设计，通过项目实践沉淀可展示的岗位证据。</p>
            <a href="#learning-plan">进入学习计划 <i class="fas fa-arrow-right"></i></a>
          </article>
        </div>
      </section> -->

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

      <section id="learning-plan" class="profile-learning-section">
        <div class="section-title"><div><span>03</span><div><h2>个性化学习计划</h2><p>围绕能力差距安排阶段目标和实践任务</p></div></div><strong>预计周期：8 周</strong></div>
        <div class="plan-layout">
          <div class="timeline">
            <article v-for="(stage, index) in learningPlan" :key="stage.title">
              <span>{{ index + 1 }}</span>
              <div>
                <header @click="toggleStage(index)"><div><small>{{ stage.period }}</small><h3>{{ stage.title }}</h3></div><em>{{ completedCount(index) }}/{{ stage.tasks.length }} 完成 <i class="fas" :class="expandedStage === index ? 'fa-angle-up' : 'fa-angle-down'"></i></em></header>
                <div v-if="expandedStage === index" class="stage-detail"><p>{{ stage.goal }}</p><label v-for="(task, taskIndex) in stage.tasks" :key="task"><input type="checkbox" :checked="isTaskDone(index, taskIndex)" @change="toggleTask(index, taskIndex)"><span>{{ task }}</span></label></div>
              </div>
            </article>
          </div>
          <aside>
            <h3>学习进度</h3>
            <div class="progress-ring"><svg viewBox="0 0 128 128"><circle class="ring-track" cx="64" cy="64" r="52"/><circle class="ring-value" cx="64" cy="64" r="52" :style="{ strokeDashoffset: ringOffset }"/></svg><div class="ring-label"><b>{{ profileLearningProgress }}%</b><span>完成率</span></div></div>
            <div class="progress-legend"><span>已完成 ({{ completedTaskTotal }})</span><span>未开始 ({{ remainingTaskTotal }})</span></div>
            <p>完成计划后预计匹配度可提升至 92%。</p><button type="button" @click="startLearning">继续学习</button>
          </aside>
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
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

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
  { id: 6, name: '大模型数据工程师', tag: '快速增长', trend: 35, match: 79, reason: '数据库、Python 与工程经验适合向模型数据治理和知识库建设迁移。' },
  { id: 7, name: '智能体开发工程师', tag: '前沿岗位', trend: 48, match: 77, reason: '补充工具调用和工作流编排能力后，可进入智能体应用开发方向。' },
  { id: 8, name: '工业数据智能工程师', tag: '潜力方向', trend: 26, match: 75, reason: '业务分析和数据能力可迁移到工业数据采集、治理与智能分析场景。' },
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
  { id: 4, name: '前端开发工程师', tag: '成熟岗位', trend: 10, match: 80, reason: 'JavaScript、Vue 和项目实践能力能够满足多数企业前端岗位要求。' },
  { id: 5, name: '工业互联网产品经理', tag: '复合岗位', trend: 15, match: 76, reason: '技术背景与业务分析能力适合产品规划和跨团队协作场景。' },
  { id: 9, name: '测试开发工程师', tag: '稳定岗位', trend: 7, match: 74, reason: '编程基础和系统理解能力可用于自动化测试与质量平台建设。' },
];
const router = useRouter();
const route = useRoute();
const targetJob = ref(route.query.job ? String(route.query.job) : 'Java 高级开发工程师');
const profileMatch = ref(86);
const matchDimensions = [
  { name: '必备技能', score: 90 },
  { name: '项目经验', score: 82 },
  { name: '工作经验', score: 86 },
  { name: '学历要求', score: 100 },
  { name: '行业场景', score: 72 },
];
const matchedProfileSkills = ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'];
const missingProfileSkills = ['Kubernetes', '分布式设计', '消息队列调优'];
const learningPlan = [
  { period: '第 1-2 周', title: '云原生基础补齐', goal: '掌握容器编排和服务部署基础。', tasks: ['完成 Kubernetes 核心概念学习', '部署一个 Spring Boot 微服务', '整理部署过程和故障记录'] },
  { period: '第 3-5 周', title: '分布式系统实践', goal: '提升系统设计和稳定性建设能力。', tasks: ['学习限流、熔断与降级方案', '完成消息队列异步化改造', '输出一份系统架构设计文档'] },
  { period: '第 6-8 周', title: '项目证据与面试准备', goal: '把学习成果转化为简历和面试证据。', tasks: ['完善项目性能指标和业务成果', '更新个人技能画像与完整简历', '完成两轮岗位模拟面试'] },
];
const expandedStage = ref(0);
const taskDone = reactive({ '0-0': true, '0-1': true });
const totalLearningTasks = learningPlan.reduce((total, stage) => total + stage.tasks.length, 0);
const completedTaskTotal = computed(() => Object.values(taskDone).filter(Boolean).length);
const remainingTaskTotal = computed(() => totalLearningTasks - completedTaskTotal.value);
const profileLearningProgress = computed(() => Math.round(completedTaskTotal.value / totalLearningTasks * 100));
const ringOffset = computed(() => 326.73 * (1 - profileLearningProgress.value / 100));

function toggleStage(index) {
  expandedStage.value = expandedStage.value === index ? -1 : index;
}

function isTaskDone(stageIndex, taskIndex) {
  return Boolean(taskDone[`${stageIndex}-${taskIndex}`]);
}

function toggleTask(stageIndex, taskIndex) {
  const key = `${stageIndex}-${taskIndex}`;
  taskDone[key] = !taskDone[key];
}

function completedCount(stageIndex) {
  return learningPlan[stageIndex].tasks.filter((_, taskIndex) => isTaskDone(stageIndex, taskIndex)).length;
}

function startLearning() {
  ElMessage.success('学习计划已启动，第一阶段任务已加入待办');
}

function refreshProfileMatch() {
  profileMatch.value = Math.min(92, 84 + completedTaskTotal.value);
  ElMessage.success(`已根据学习情况重新匹配，当前匹配度为 ${profileMatch.value}%`);
}
const recommendationType = ref('regular');
const showAllRecommendations = ref(false);

function selectRecommendation(type) {
  recommendationType.value = type;
  showAllRecommendations.value = false;
  nextTick(() => setupScrollReveal());
}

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
let revealObserver;
const revealedElements = new WeakSet();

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

function setupScrollReveal() {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const elements = document.querySelectorAll(
    '.profile-page main > header, .profile-page main > section, .metrics article, .profile-match-overview > article, .emerging-grid article, .visual-grid > article, .ability-gap-grid article, .table-row, .timeline article'
  );

  elements.forEach((element, index) => {
    if (revealedElements.has(element)) return;
    revealedElements.add(element);
    element.classList.add('profile-scroll-reveal');
    element.style.setProperty('--reveal-delay', `${Math.min(index % 5, 4) * 60}ms`);
  });

  if (reduceMotion || !('IntersectionObserver' in window)) {
    elements.forEach((element) => element.classList.add('is-visible'));
    return;
  }

  revealObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      entry.target.classList.add('is-visible');
      revealObserver.unobserve(entry.target);
    });
  }, { threshold: 0.12, rootMargin: '0px 0px -8% 0px' });

  elements.forEach((element) => {
    if (element.classList.contains('is-visible')) return;
    revealObserver.observe(element);
  });
}

onMounted(() => {
  nextTick(() => {
    initCharts();
    resizeCharts();
    setupScrollReveal();
    window.addEventListener('resize', resizeCharts);
  });
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts);
  revealObserver?.disconnect();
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
  max-width: 1280px;
  margin: auto;
  padding: 30px 24px 60px;
  display: flex;
  flex-direction: column;
}

.profile-page main > header { order: 1; }
.profile-page main > .profile-actions { order: 2; }
.profile-page main > .metrics { order: 3; }
.profile-page main > .profile-match-section { order: 4; }
.profile-page main > .emerging-recommendations { order: 5; }
.profile-page main > .visual-grid { order: 6; }
.profile-page main > .skill-section { order: 7; }
.profile-page main > .ability-gap-section { order: 8; }
.profile-page main > .profile-learning-section { order: 9; }

.profile-scroll-reveal {
  opacity: 0;
  transform: translateY(28px);
  filter: blur(8px);
  transition:
    opacity 0.72s ease,
    transform 0.72s cubic-bezier(0.22, 1, 0.36, 1),
    filter 0.72s ease;
  transition-delay: var(--reveal-delay, 0ms);
  will-change: opacity, transform, filter;
}

.profile-scroll-reveal.is-visible {
  opacity: 1;
  transform: translateY(0);
  filter: blur(0);
}

@media (prefers-reduced-motion: reduce) {
  .profile-scroll-reveal {
    opacity: 1;
    transform: none;
    filter: none;
    transition: none;
  }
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

.profile-match-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  padding: 22px 26px;
  margin: 18px 0;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 14px;
}

.profile-match-card > div:first-child span {
  color: #a5f3fc;
  font-size: 11px;
  font-weight: 800;
}

.profile-match-card h2 {
  margin: 5px 0;
}

.profile-match-card p {
  margin: 0;
  color: #d4f0f3;
}

.match-score {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.match-score strong {
  font-size: 36px;
}

.match-score small {
  color: #c3edf1;
}

.profile-match-card > a {
  padding: 10px 14px;
  color: #0e7486;
  font-weight: 700;
  text-decoration: none;
  background: #fff;
  border-radius: 8px;
}

.profile-match-section {
  padding: 24px;
  margin: 18px 0 20px;
  background: #fff;
  border: 1px solid #d9e9eb;
  border-radius: 15px;
  box-shadow: 0 8px 24px rgba(23, 70, 83, 0.06);
}

.match-section-title,
.match-section-title > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.match-section-title > div { gap: 12px; }
.match-section-title > div > span { display: grid; place-items: center; width: 38px; height: 38px; color: #fff; font-weight: 800; background: #0e8297; border-radius: 11px; }
.match-section-title h2, .match-section-title p { margin: 3px; }
.match-section-title p { color: #71858e; }
.match-section-title button { padding: 11px 15px; color: #fff; font-weight: 700; cursor: pointer; background: #0e8297; border: 0; border-radius: 9px; }
.profile-match-overview { display: grid; grid-template-columns: 0.78fr 1.12fr 1.12fr; gap: 14px; margin-top: 20px; }
.profile-match-overview > article { padding: 20px; background: #f5fafb; border-radius: 12px; }
.profile-score-card { text-align: center; }
.profile-score-ring { display: flex; flex-direction: column; align-items: center; justify-content: center; width: 140px; height: 140px; margin: 0 auto 16px; border: 13px solid #20a2b4; border-radius: 50%; }
.profile-score-ring strong { color: #0e8297; font-size: 42px; line-height: 1; }
.profile-score-ring small { margin-top: 6px; color: #43636e; }
.profile-score-card h3 { margin: 0 0 12px; color: #17485b; }
.profile-score-card p { margin: 0; color: #637a84; line-height: 1.65; }
.profile-match-overview .match-dimension { margin-bottom: 17px; }
.profile-match-overview .match-dimension:last-child { margin-bottom: 0; }
.profile-match-overview .dimension-track { height: 8px; }
.profile-match-overview .profile-gap-card h3 { margin: 15px 0 20px; color: #28515d; }

.match-detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.match-detail-grid article {
  padding: 20px;
  background: #fff;
  border: 1px solid #dcebed;
  border-radius: 12px;
}

.match-detail-grid header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.match-detail-grid h3 {
  margin: 0;
  color: #28515d;
}

.match-detail-grid header span {
  color: #849aa1;
  font-size: 12px;
}

.match-dimension {
  margin-bottom: 12px;
}

.match-dimension > div:first-child {
  display: flex;
  justify-content: space-between;
  color: #607983;
  font-size: 13px;
}

.match-dimension strong {
  color: #0e8297;
}

.dimension-track {
  height: 7px;
  margin-top: 6px;
  overflow: hidden;
  background: #e1edef;
  border-radius: 8px;
}

.dimension-track i {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, #32c4ce, #0e8297);
  border-radius: 8px;
}

.gap-line {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin: 13px 0;
}

.gap-line b {
  width: 100%;
  color: #526d77;
  font-size: 13px;
}

.gap-line span {
  padding: 6px 9px;
  font-size: 12px;
  border-radius: 6px;
}

.gap-met {
  color: #147953;
  background: #e4f8ef;
}

.gap-missing {
  color: #b35d31;
  background: #fff0e6;
}

.profile-gap-card p {
  color: #647d85;
  line-height: 1.6;
}

.profile-gap-card p i {
  margin-right: 6px;
  color: #e59b38;
}

.gap-learning-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
  color: #0e8297;
  font-weight: 700;
  text-decoration: none;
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
  margin: 30px 0 0;
  color: #28515d;
  font-size: 16px;
  border-left: 4px solid #0e8297;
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

.emerging-grid article {
    display: flex;
    flex-direction: column;
    min-height: 276px;
    box-sizing: border-box;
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

.emerging-grid h3 .trend-fire {
  display: inline-block;
  margin-left: 8px;
  color: #f59e0b;
  font-size: 20px;
  vertical-align: -1px;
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
    margin-top: auto;
}

/* 两个页签共用两组网格，隐藏未激活的空网格，避免标题位置被空容器撑开。 */
.emerging-grid:empty {
  display: none;
}

.recommend-expand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 190px;
  padding: 10px 18px;
  margin: 18px auto 2px;
  color: #0e8297;
  font-weight: 700;
  cursor: pointer;
  background: #e9f5f6;
  border: 1px solid #cfe7ea;
  border-radius: 9px;
}

.recommend-expand:hover {
  color: #fff;
  background: #0e8297;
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

.ability-gap-section {
  padding: 22px;
  margin-top: 18px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 15px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, 0.05);
}

.gap-improvement {
  padding: 8px 12px;
  color: #138b61;
  font-size: 13px;
  background: #e4f8ef;
  border-radius: 8px;
}

.ability-gap-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr;
  gap: 14px;
  margin-top: 18px;
}

.ability-gap-grid article {
  padding: 16px;
  background: #f5fafb;
  border-radius: 11px;
}

.ability-gap-grid h3 {
  margin: 0 0 14px;
  color: #28515d;
  font-size: 15px;
}

.ability-gap-grid h3 i { margin-right: 7px; color: #0e8297; }
.ability-gap-grid .gap-suggestion h3 i { color: #e59b38; }
.ability-tags { display: flex; flex-wrap: wrap; gap: 7px; }
.ability-tags span { padding: 7px 9px; font-size: 12px; border-radius: 6px; }
.gap-suggestion p { margin: 0 0 12px; color: #647d85; line-height: 1.65; }
.gap-suggestion a { color: #0e8297; font-size: 13px; font-weight: 700; text-decoration: none; }

@media (max-width: 900px) {
  .ability-gap-grid { grid-template-columns: 1fr; }
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: end;
}

.section-title-with-index {
  display: flex;
  align-items: center;
  gap: 14px;
}

.section-title-with-index .section-index {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  flex: 0 0 auto;
  color: #fff;
  font-weight: 800;
  background: #0e8297;
  border-radius: 11px;
}

.section-title-with-index > div > span {
  color: #0e8297;
  font-weight: 700;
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
.profile-learning-section {
  padding: 24px;
  margin-top: 20px;
  background: #fff;
  border: 1px solid #dcebed;
  border-radius: 14px;
  box-shadow: 0 10px 26px rgba(20, 73, 87, 0.06);
}

.profile-learning-section .section-title,
.profile-learning-section .section-title > div { display:flex; align-items:center; justify-content:space-between; }
.profile-learning-section .section-title > div { gap:12px; }
.profile-learning-section .section-title > div > span { display:grid; place-items:center; width:38px; height:38px; color:#fff; font-weight:800; background:#0e8297; border-radius:50%; }
.profile-learning-section .section-title h2 { margin:3px 0; }
.profile-learning-section .section-title p { margin:3px; color:#71858e; }
.profile-learning-section .section-title > strong { color:#17485b; }
.plan-layout { display:grid; grid-template-columns:1fr 280px; gap:20px; margin-top:20px; }
.timeline article { display:grid; grid-template-columns:36px 1fr; gap:10px; padding-bottom:10px; }
.timeline article > span { display:grid; place-items:center; width:32px; height:32px; color:#fff; font-weight:800; background:#0e8297; border-radius:50%; }
.timeline article > div { padding:12px; background:#f5fafb; border-radius:11px; }
.timeline header { display:flex; align-items:center; justify-content:space-between; cursor:pointer; }
.timeline h3 { margin:4px 0; font-size:15px; }
.timeline small { color:#0e8297; }
.timeline em { color:#bd7629; font-size:12px; font-style:normal; }
.stage-detail { padding-top:8px; }
.stage-detail p { margin:4px 0 8px; color:#617781; font-size:13px; }
.stage-detail label { display:flex; gap:8px; align-items:center; padding:7px 9px; margin-top:5px; color:#526c76; font-size:13px; background:#fff; border-radius:7px; }
.stage-detail input { accent-color:#0e8297; }
.stage-detail input:checked + span { color:#8aa0a7; text-decoration:line-through; }
.plan-layout aside { padding:18px; text-align:center; background:linear-gradient(150deg,#e4f7f9,#f7fcfc); border-radius:12px; }
.progress-ring { position:relative; width:150px; height:150px; margin:18px auto 12px; }
.progress-ring svg { display:block; width:100%; height:100%; transform:rotate(-90deg); }
.progress-ring circle { fill:none; stroke-width:12; }
.ring-track { stroke:#dfe7f1; }
.ring-value { stroke:#20bf6b; stroke-linecap:round; stroke-dasharray:326.73; transition:stroke-dashoffset .45s ease; }
.ring-label { position:absolute; inset:0; display:flex; flex-direction:column; align-items:center; justify-content:center; }
.ring-label b { color:#0e8297; font-size:28px; }
.ring-label span { color:#6d8293; font-size:14px; }
.progress-legend { display:flex; justify-content:center; gap:18px; color:#617786; font-size:12px; }
.plan-layout aside p { color:#637a84; line-height:1.7; }
.plan-layout aside button { width:100%; padding:11px; color:#fff; background:#0e8297; border:0; border-radius:8px; cursor:pointer; }

.learning-progress {
  color: #0e8297;
  font-size: 26px;
}

.profile-learning-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 18px;
}

.learning-task {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 15px;
  background: #f3fafb;
  border: 1px solid #d9ebed;
  border-radius: 10px;
  cursor: pointer;
}

.learning-task input {
  width: 17px;
  height: 17px;
  margin-top: 2px;
  accent-color: #20a568;
}

.learning-task span {
  flex: 1;
}

.learning-task b,
.learning-task small {
  display: block;
}

.learning-task b {
  color: #28515d;
  font-size: 14px;
}

.learning-task small {
  margin-top: 5px;
  color: #71888f;
  line-height: 1.5;
}

.learning-task em {
  color: #0e8297;
  font-size: 11px;
  font-style: normal;
  white-space: nowrap;
}

@media (max-width: 900px) {
  .match-detail-grid {
    grid-template-columns: 1fr;
  }

  .profile-learning-grid {
    grid-template-columns: 1fr;
  }

  .plan-layout { grid-template-columns: 1fr; }
  .profile-match-overview { grid-template-columns: 1fr; }
  .match-section-title { align-items: flex-start; gap: 14px; }
  .emerging-grid article { min-height: 0; }
}
</style>
