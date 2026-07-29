<template>
  <div class="candidate-page">
    <CandidateNavbar />

    <section class="hero">
      <div class="hero__overlay">
        <p class="hero__eyebrow">AI 求职成长平台 · 新职业发现中心</p>
        <h1>发现新兴岗位，找到更适合你的职业方向</h1>
        <p class="hero__text">
          从简历解析、技能画像到人岗匹配和学习路线，让每一次投递都有清晰依据。
        </p>
        <div class="hero__actions">
          <router-link to="/candidate/resume-intent" class="primary-action">生成简历</router-link>
          <router-link to="/jobs" class="secondary-action">查看岗位</router-link>
        </div>
      </div>
    </section>

    <main class="workspace">
      <section class="section-heading section-heading--center">
        <div>
          <span>CORE FEATURES</span>
          <h2>开始你的智能求职旅程</h2>
          <p>按照求职流程逐步完善数据，系统会持续提升岗位推荐准确度。</p>
        </div>
      </section>
      <section class="quick-grid">
        <router-link
          v-for="item in featureCards"
          :key="item.title"
          :to="item.path"
          class="quick-card"
        >
          <div class="quick-card__icon">
            <i :class="item.icon"></i>
          </div>
          <div class="quick-card__body">
            <h2>{{ item.title }}</h2>
            <p>{{ item.desc }}</p>
            <span>查看详情 <i class="fas fa-angle-right"></i></span>
          </div>
        </router-link>
      </section>

      <div class="journey-action">
        <router-link to="/candidate/resume-intent">立即体验 <i class="fas fa-arrow-right"></i></router-link>
      </div>

      <section class="news-section">
        <div class="news-showcase-head"><div><span class="section-tag">岗位趋势</span><h2>新兴岗位与行业快讯</h2><p>关注技术变革带来的新职业机会和能力要求变化</p></div><router-link to="/candidate/skillProfile#emerging-jobs">查看新兴岗位匹配度</router-link></div>
        <div class="news-showcase">
          <article v-for="(news, index) in newsItems" :key="news.title" class="news-feature" :class="{ reverse: index % 2 === 1 }">
            <div class="news-visual" :class="`visual-${index + 1}`">
              <img :src="news.image" :alt="news.title" />
            </div>
            <div class="news-feature-content"><span>{{ news.category }} · {{ news.date }}</span><h3>{{ news.title }}</h3><p>{{ news.summary }}</p><div class="news-points"><b v-for="point in news.points" :key="point"><i class="fas fa-check"></i>{{ point }}</b></div><router-link to="/candidate/skillProfile#emerging-jobs">查看岗位方向 <i class="fas fa-arrow-right"></i></router-link></div>
          </article>
        </div>
        <aside class="trend-card">
          <div class="trend-head">
            <h2><i class="fas fa-fire"></i> 新职业热度</h2>
            <a class="trend-refresh" :class="{ 'is-loading': trendsRefreshing }" @click="fetchTrends()"><i class="fas fa-rotate"></i> 换一换</a>
          </div>
          <p class="trend-topic"><i class="fas fa-arrow-up"></i> 本周增长榜</p>
          <div v-if="trendsLoading && trends.length === 0" class="trend-loading">
            <div class="loading-spinner"></div>
            <span>加载热门岗位数据...</span>
          </div>
          <template v-else>
            <div v-if="trendsError" class="trend-error-banner">
              <i class="fas fa-info-circle"></i>
              <span>暂未连接到最新数据，展示参考排行</span>
            </div>
            <div class="trend-list">
              <div v-for="(trend,index) in trends" :key="trend.name" class="trend-row">
                <b>{{ index + 1 }}</b>
                <div>
                  <strong>{{ trend.name }}<span v-if="trend.hot">热</span></strong>
                  <small>{{ trend.skills }}</small>
                </div>
                <em>↗ {{ trend.growth }}</em>
              </div>
            </div>
          </template>
          <router-link class="trend-more" to="/candidate/skillProfile#emerging-jobs">查看画像推荐岗位</router-link>
        </aside>
      </section>

      <section class="layout-grid">
        <div class="panel">
          <div class="panel__head">
            <div>
              <h2>推荐岗位</h2>
              <p>根据当前画像和意向岗位生成的高匹配机会</p>
            </div>
            <router-link to="/jobs">全部岗位</router-link>
          </div>
          <div class="job-list">
            <router-link
              v-for="job in jobs"
              :key="job.id"
              class="job-row"
              :to="{ path: '/candidate/jobParse', query: { jobId: job.id, resumeId: activeResumeId } }"
            >
              <div>
                <h3>{{ job.name }}</h3>
                <p>{{ job.company }} · {{ job.city }} · {{ job.salary }}</p>
              </div>
              <span>{{ job.score }}%</span>
            </router-link>
          </div>
        </div>

        <div class="panel plan-panel">
          <div class="panel__head">
            <div>
              <h2>学习计划</h2>
              <p>围绕目标岗位自动拆解能力短板</p>
            </div>
            <router-link :to="{ path: '/candidate/jobParse', query: { resumeId: activeResumeId }, hash: '#learning-plan' }">查看计划</router-link>
          </div>
          <div class="plan-list">
            <div v-for="step in learningPlan" :key="step.name" class="plan-step">
              <span>{{ step.week }}</span>
              <div>
                <h3>{{ step.name }}</h3>
                <p>{{ step.detail }}</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section ref="insightBandRef" class="insight-band">
        <div v-for="item in insightMetrics" :key="item.label" class="insight-item">
          <p>{{ item.label }}</p>
          <span class="metric">{{ item.display }}{{ item.suffix }}</span>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue';
import { getEmergingJobTrends, getWeeklyNewJobCount, listApprovedJobs } from '@/api/candidate/jobs';
import { listCandidateResumes } from '@/api/candidate/resume';
import { calculateCandidateMatch } from '@/utils/candidateMatch';
import CandidateNavbar from '@/components/CandidateNavbar.vue';
import newsVisual1 from '@/assets/images/home-news/news-visual-1.jpg';
import newsVisual2 from '@/assets/images/home-news/news-visual-2.jpg';
import newsVisual3 from '@/assets/images/home-news/news-visual-3.jpg';

let revealObserver;
let metricObserver;
let metricFrame;
const insightBandRef = ref(null);

onMounted(() => {
  fetchTrends();
  loadHomeMatchMetrics();
  
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const elements = document.querySelectorAll(
    '.workspace > section, .quick-card, .news-feature, .trend-card, .layout-grid > .panel, .job-row, .plan-step, .insight-band > div'
  );

  elements.forEach((element, index) => {
    element.classList.add('scroll-reveal');
    element.style.setProperty('--reveal-delay', `${Math.min(index % 4, 3) * 70}ms`);
  });

  if (reduceMotion || !('IntersectionObserver' in window)) {
    elements.forEach((element) => element.classList.add('is-visible'));
    insightMetrics.value.forEach((item) => {
      item.display = item.target;
    });
    return;
  }

  revealObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      entry.target.classList.add('is-visible');
      revealObserver.unobserve(entry.target);
    });
  }, { threshold: 0.12, rootMargin: '0px 0px -8% 0px' });

  elements.forEach((element) => revealObserver.observe(element));

  metricObserver = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      animateInsightMetrics();
      metricObserver.unobserve(entry.target);
    });
  }, { threshold: 0.35 });

  if (insightBandRef.value) {
    metricObserver.observe(insightBandRef.value);
  }
});

onBeforeUnmount(() => {
  revealObserver?.disconnect();
  metricObserver?.disconnect();
  if (metricFrame) cancelAnimationFrame(metricFrame);
});

const featureCards = [
  {
    title: '生成简历',
    desc: '上传素材，快速形成可投递的简历初稿。',
    icon: 'fa fa-upload',
    path: '/candidate/resume-intent',
  },
  {
    title: '个人技能画像',
    desc: '查看技能结构、熟练度、成长趋势和能力证据。',
    icon: 'fa fa-chart-pie',
    path: '/candidate/skillProfile',
  },
  {
    title: '人岗匹配',
    desc: '结合当前画像，计算与目标岗位的契合度。',
    icon: 'fa fa-compass',
    path: '/candidate/skillProfile#profile-match',
  },
  {
    title: '目标岗位推荐',
    desc: '基于画像筛选更适合你的岗位方向。',
    icon: 'fa fa-project-diagram',
    path: '/candidate/skillProfile#emerging-jobs',
  },
  {
    title: '新兴岗位快讯',
    desc: '查看趋势更强的新兴岗位和行业变化。',
    icon: 'fa fa-fire',
    path: '/candidate/skillProfile#emerging-jobs',
  },
  {
    title: '学习计划',
    desc: '围绕目标岗位，补齐能力差距与短板。',
    icon: 'fa fa-book-open',
    path: '/candidate/jobParse#learning-plan',
  },
];

const newsItems = [
  { category: '人工智能', title: '智能体开发成为 AI 应用岗位的新增长方向', summary: '岗位更强调工具调用、工作流编排与业务系统集成，工程落地能力正在成为新的竞争门槛。', date: '07-17', image: newsVisual1, points: ['智能体工作流', 'RAG 知识库', '业务系统集成'] },
  { category: '云原生', title: '平台工程岗位关注研发效能和稳定性建设', summary: 'Kubernetes、DevOps 和可观测性仍是核心能力组合，企业更加关注平台化建设经验。', date: '07-16', image: newsVisual2, points: ['云原生架构', 'DevOps 流程', '可观测性建设'] },
  { category: '智能制造', title: '工业数据智能人才需求呈现复合化趋势', summary: '数据分析能力与制造行业知识需要同步积累，能够连接业务与技术的人才更受欢迎。', date: '07-15', image: newsVisual3, points: ['工业数据治理', 'IoT 场景', '业务分析能力'] },
];

const trends = ref([]);
const trendsLoading = ref(true);
const trendsRefreshing = ref(false);
const trendsError = ref(false);

const formatSkills = (item) => {
  const raw = item.tags || item.skills || item.tech_stack || '';
  if (!raw) return '';
  try {
    const arr = typeof raw === 'string' ? JSON.parse(raw) : raw;
    if (Array.isArray(arr)) return arr.join(' · ');
  } catch (e) {}
  return String(raw).replace(/[,，]/g, ' · ');
};

const fetchTrends = async () => {
  try {
    trendsRefreshing.value = true;
    trendsLoading.value = true;
    trendsError.value = false;
    const res = await getEmergingJobTrends({ limit: 10 });
    const data = res.data || res.rows || res || [];
    
    trends.value = data.map((item) => {
      const score = item.emerging_score ?? item.emergingScore ?? item.score ?? 0;
      return {
        name: item.title || '未知岗位',
        skills: formatSkills(item),
        growth: `${score}%`,
        hot: score >= 70,
        score: score,
        company: item.company || '',
        location: item.location || ''
      };
    });
  } catch (error) {
    console.warn('获取新兴岗位热度失败，使用默认数据', error);
    trendsError.value = true;
    trends.value = getDefaultTrends();
  } finally {
    trendsLoading.value = false;
    trendsRefreshing.value = false;
  }
};

const getDefaultTrends = () => [
  { name: '智能体应用开发工程师', skills: 'Python · RAG · 工作流编排', growth: '42%', hot: true, score: 42 },
  { name: '云原生平台工程师', skills: 'Kubernetes · DevOps', growth: '31%', hot: true, score: 31 },
  { name: '工业数据智能工程师', skills: 'IoT · 时序数据 · 数据治理', growth: '28%', hot: false, score: 28 },
  { name: '大模型数据工程师', skills: '向量数据库 · 知识库建设', growth: '25%', hot: false, score: 25 },
  { name: '智能制造解决方案师', skills: '数字孪生 · MES · 数据分析', growth: '22%', hot: true, score: 22 },
  { name: 'AI 产品运营经理', skills: '数据分析 · 提示词 · 增长', growth: '18%', hot: false, score: 18 },
  { name: '低代码流程架构师', skills: '业务建模 · 自动化流程', growth: '16%', hot: false, score: 16 },
  { name: '安全大模型评测工程师', skills: '模型评估 · 安全测试', growth: '14%', hot: true, score: 14 },
  { name: '数据资产治理顾问', skills: '数据标准 · 指标体系', growth: '12%', hot: false, score: 12 },
  { name: '企业智能化实施顾问', skills: 'AI 工具链 · 业务落地', growth: '10%', hot: false, score: 10 },
];

const jobs = ref([]);
const learningPlan = ref([]);
const activeResumeId = ref(null);

const insightMetrics = ref([
  { label: '综合匹配分', target: 0, display: 0, suffix: '' },
  { label: '建议补强技能', target: 0, display: 0, suffix: '' },
  { label: '本周新增岗位', target: 0, display: 0, suffix: '' },
]);

const setInsightMetric = (label, value) => {
  const item = insightMetrics.value.find(metric => metric.label === label);
  if (!item) return;
  item.target = Number(value) || 0;
  item.display = item.target;
};

async function loadHomeMatchMetrics() {
  try {
    const [jobsResponse, resumesResponse, weeklyResponse] = await Promise.all([
      listApprovedJobs(),
      listCandidateResumes(),
      getWeeklyNewJobCount(),
    ]);
    const allJobs = jobsResponse.rows || [];
    const allResumes = resumesResponse.data || [];
    const saved = JSON.parse(localStorage.getItem('candidate-match-selection') || '{}');
    const job = allJobs.find(item => String(item.id) === String(saved.jobId)) || allJobs[0];
    const resume = allResumes.find(item => String(item.id) === String(saved.resumeId))
      || allResumes.find(item => item.isDefault)
      || allResumes[0];
    const result = calculateCandidateMatch(job, resume);
    activeResumeId.value = resume?.id || null;
    jobs.value = allJobs
      .map(item => {
        const match = calculateCandidateMatch(item, resume);
        return {
          id: item.id,
          name: item.title || '未命名岗位',
          company: item.company || '公司待补充',
          city: item.location || '地点不限',
          salary: item.salary || '薪资面议',
          score: match.score,
        };
      })
      .sort((left, right) => right.score - left.score)
      .slice(0, 7);
    learningPlan.value = buildHomeLearningPlan(job, result);
    setInsightMetric('综合匹配分', result.score);
    setInsightMetric('建议补强技能', result.missingSkills.length);
    setInsightMetric('本周新增岗位', weeklyResponse.data);
  } catch (error) {
    console.warn('首页岗位匹配指标加载失败', error);
  }
}

function buildHomeLearningPlan(job, match) {
  const plan = [];
  match.missingSkills.slice(0, 3).forEach(skill => {
    plan.push({
      name: `${skill} 核心知识与实践`,
      detail: `针对「${job?.title || '目标岗位'}」缺失技能完成基础学习、练习和项目证据。`,
    });
  });
  match.dimensions
    .filter(item => item.name !== '必备技能' && item.score < 80)
    .sort((left, right) => left.score - right.score)
    .slice(0, 3)
    .forEach(item => {
      const details = {
        项目经验: `围绕岗位技能完成一个可运行项目，并记录架构、难点和量化结果。`,
        工作经验: '通过完整需求、开发、测试和复盘流程补充可证明的工程经验。',
        学历要求: '补充专业认证、作品集和可验证的项目成果。',
        岗位方向: `理解「${job?.title || '目标岗位'}」职责、业务场景和面试重点。`,
      };
      plan.push({ name: `${item.name}专项提升`, detail: details[item.name] });
    });
  if (!plan.length) {
    plan.push({
      name: `${job?.title || '目标岗位'}综合项目进阶`,
      detail: '将已掌握技能组合到完整项目中，形成岗位胜任证据。',
    });
  }
  plan.push(
    { name: '项目成果量化表达', detail: '将学习成果整理成可验证、可量化的简历内容。' },
    { name: `${job?.title || '目标岗位'}模拟面试`, detail: '围绕岗位职责、技能差距和项目经历进行针对性演练。' },
    { name: '技能画像与简历更新', detail: '同步新增技能与项目证据，重新进行人岗匹配。' },
  );
  return plan.slice(0, 10).map((item, index) => ({ ...item, week: `W${index + 1}` }));
}

const animateInsightMetrics = () => {
  const duration = 1300;
  const startTime = performance.now();

  const tick = (currentTime) => {
    const progress = Math.min((currentTime - startTime) / duration, 1);
    const eased = 1 - Math.pow(1 - progress, 3);

    insightMetrics.value.forEach((item) => {
      item.display = Math.round(item.target * eased);
    });

    if (progress < 1) {
      metricFrame = requestAnimationFrame(tick);
    }
  };

  metricFrame = requestAnimationFrame(tick);
};
</script>

<style scoped>
.candidate-page {
  min-height: 100vh;
  background: #f4f7fb;
  color: #132238;
}

.hero {
  min-height: 420px;
  background:
    linear-gradient(90deg, rgba(6, 78, 92, 0.88), rgba(14, 116, 144, 0.62)),
    url("https://images.unsplash.com/photo-1551836022-d5d88e9218df?auto=format&fit=crop&w=1800&q=80");
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
}

.hero__overlay {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  color: #ffffff;
}

.hero__eyebrow {
  margin: 0 0 12px;
  color: #a5f3fc;
  font-weight: 700;
}

.hero h1 {
  margin: 0;
  max-width: none;
  font-size: 44px;
  line-height: 1.16;
  letter-spacing: 0;
  white-space: nowrap;
}

.hero__text {
  max-width: 680px;
  margin: 18px 0 0;
  color: rgba(255, 255, 255, 0.86);
  font-size: 17px;
  line-height: 1.8;
}

.hero__actions {
  margin-top: 28px;
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.primary-action,
.secondary-action {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 42px;
  padding: 0 18px;
  border-radius: 8px;
  font-weight: 700;
  text-decoration: none;
}

.primary-action {
  background: #22d3ee;
  color: #083344;
}

.secondary-action {
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.56);
}

.workspace {
  width: min(1280px, calc(100% - 40px));
  margin: 30px auto 0;
  padding-bottom: 48px;
}

.section-heading {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 18px;
}

.section-heading--center {
  justify-content: center;
  text-align: center;
  margin-bottom: 26px;
}

.section-heading--center > div {
  max-width: 760px;
}

.section-heading--center p {
  max-width: 560px;
  margin: 10px auto 0;
}

.section-heading span,
.section-tag {
  color: #0e8297;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.section-heading h2 {
  margin: 5px 0 0;
  color: #164957;
  font-size: 25px;
}

.section-heading p {
  max-width: 440px;
  margin: 0;
  color: #71858e;
  line-height: 1.6;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
  justify-content: center;
}

.quick-card,
.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.08);
}

.quick-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  min-height: 238px;
  padding: 34px 24px 28px;
  border-radius: 14px;
  color: inherit;
  text-decoration: none;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.quick-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.12);
}

.quick-card__icon {
  width: 72px;
  height: 72px;
  border-radius: 22px;
  background: linear-gradient(180deg, #ecfeff, #d9f7fb);
  color: #0e8297;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  font-size: 30px;
  box-shadow: 0 12px 26px rgba(14, 130, 151, 0.14);
}

.quick-card__body {
  width: 100%;
  text-align: center;
}

.quick-card h2,
.panel h2,
.job-row h3,
.plan-step h3 {
  margin: 0;
}

.quick-card h2 {
  font-size: 22px;
  font-weight: 700;
}

.quick-card p,
.panel__head p,
.job-row p,
.plan-step p,
.insight-band p {
  margin: 8px 0 0;
  color: #64748b;
  line-height: 1.6;
}

.quick-card__body span {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
  color: #22a6bf;
  font-weight: 700;
}

.journey-action {
  display: flex;
  justify-content: center;
  margin: 30px 0 8px;
}

.journey-action > a {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-height: 48px;
  padding: 0 22px;
  border-radius: 24px;
  color: #fff;
  font-weight: 700;
  text-decoration: none;
  background: linear-gradient(135deg, #22b8c7, #1aa0b8);
  box-shadow: 0 12px 28px rgba(26, 160, 184, 0.22);
}

.layout-grid {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 18px;
  margin-top: 18px;
}

.news-section {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(280px, 0.45fr);
  gap: 18px;
  margin-top: 20px;
}

.news-main,
.trend-card {
  padding: 24px;
  background: #fff;
  border: 1px solid #dcebed;
  border-radius: 14px;
  box-shadow: 0 12px 30px rgba(20, 73, 87, 0.08);
}

.headline-news {
  display: flex;
  gap: 16px;
  padding: 20px;
  margin-bottom: 12px;
  background: linear-gradient(120deg, #e3f7f9, #f4fbfc);
  border-radius: 12px;
}

.headline-icon {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 54px;
  height: 54px;
  color: #fff;
  font-size: 24px;
  background: #0e8297;
  border-radius: 14px;
}

.headline-news span {
  color: #e28b25;
  font-size: 12px;
  font-weight: 700;
}

.headline-news h3 {
  margin: 6px 0;
  color: #164957;
}

.headline-news p,
.news-list p {
  margin: 0;
  color: #6d828b;
  line-height: 1.6;
}

.news-list article {
  display: grid;
  grid-template-columns: 72px 1fr 46px;
  gap: 12px;
  align-items: start;
  padding: 14px 5px;
  border-bottom: 1px solid #edf2f3;
}

.news-list article > span {
  padding: 5px 7px;
  color: #08798c;
  font-size: 11px;
  text-align: center;
  background: #e7f7f8;
  border-radius: 6px;
}

.news-list h3 {
  margin: 0 0 5px;
  font-size: 15px;
}

.news-list time {
  color: #91a0a6;
  font-size: 11px;
}

.trend-card {
  color: #fff;
  background: linear-gradient(150deg, #17677d, #0f8293);
}

.trend-card > span {
  color: #a5f3fc;
  font-size: 12px;
  font-weight: 700;
}

.trend-card h2 {
  margin: 6px 0 18px;
}

.trend-row {
  display: flex;
  gap: 9px;
  align-items: flex-start;
  min-height: 58px;
  padding: 10px 0;
  box-sizing: border-box;
  border-bottom: 1px solid rgba(255, 255, 255, 0.14);
}

.trend-row > b {
  min-width: 26px;
  color: #67e8f9;
  font-size: 18px;
  line-height: 22px;
}

.trend-row div {
  flex: 1;
}

.trend-row strong,
.trend-row small {
  display: block;
}

.trend-row strong {
  line-height: 22px;
}

.trend-row small {
  margin-top: 1px;
  color: #cceef2;
  line-height: 1.35;
}

.trend-row em {
  min-width: 54px;
  color: #86efac;
  font-style: normal;
  font-weight: 700;
  line-height: 22px;
  text-align: right;
}

.trend-card > a {
  display: block;
  padding: 11px;
  margin-top: 18px;
  color: #0c6d7d;
  font-weight: 700;
  text-align: center;
  text-decoration: none;
  background: #fff;
  border-radius: 8px;
}

.panel {
  border-radius: 8px;
  padding: 24px;
}

.panel__head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.panel__head a {
  color: #0891b2;
  font-weight: 700;
  text-decoration: none;
  white-space: nowrap;
}

.job-list,
.plan-list {
  display: grid;
  max-height: 324px;
  padding-right: 8px;
  gap: 12px;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-width: thin;
  scrollbar-color: rgba(14, 130, 151, 0.45) rgba(231, 246, 248, 0.85);
}

.job-list::-webkit-scrollbar,
.plan-list::-webkit-scrollbar {
  width: 6px;
}

.job-list::-webkit-scrollbar-track,
.plan-list::-webkit-scrollbar-track {
  background: rgba(231, 246, 248, 0.85);
  border-radius: 999px;
}

.job-list::-webkit-scrollbar-thumb,
.plan-list::-webkit-scrollbar-thumb {
  background: rgba(14, 130, 151, 0.45);
  border-radius: 999px;
}

.panel {
  position: relative;
}

.panel::after {
  content: '';
  position: absolute;
  left: 24px;
  right: 24px;
  bottom: 24px;
  height: 40px;
  pointer-events: none;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0), rgba(255, 255, 255, 0.94));
}

.job-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: 8px;
    background: #f8fafc;
    color: inherit;
    text-decoration: none;
    transition: transform .2s, box-shadow .2s;
  }

  .job-row:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 18px rgba(15, 118, 110, .1);
  }

.job-row span {
  color: #0f766e;
  font-size: 24px;
  font-weight: 800;
}

.plan-step {
  display: flex;
  gap: 14px;
  padding: 15px;
  border-radius: 8px;
  background: #f8fafc;
}

.plan-step span {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: #0f766e;
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  flex: 0 0 auto;
}

.insight-band {
  margin-top: 18px;
  padding: 34px 0;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  background: #ffffff;
  border-top: 1px solid #e5edf5;
  border-bottom: 1px solid #e5edf5;
}

.insight-item {
  min-height: 108px;
  padding: 0 34px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  border-right: 1px solid #e5edf5;
}

.insight-item:last-child {
  border-right: 0;
}

.insight-item p {
  order: 1;
  margin: 0 0 10px;
  color: #4b5563;
  font-size: 20px;
  line-height: 1.35;
}

.metric {
  order: 2;
  color: #28c4cf;
  font-size: 54px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: 0;
}

@media (max-width: 1040px) {
  .quick-grid,
  .insight-band {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .insight-item:nth-child(2n) {
    border-right: 0;
  }

  .layout-grid {
    grid-template-columns: 1fr;
  }

  .news-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .hero h1 {
    font-size: 32px;
    white-space: normal;
  }

  .quick-grid,
  .insight-band {
    grid-template-columns: 1fr;
  }

  .insight-item {
    border-right: 0;
    border-bottom: 1px solid #e5edf5;
  }

  .insight-item:last-child {
    border-bottom: 0;
  }

  .quick-card {
    min-height: 220px;
  }
}

/* 参考品牌官网的分段滚动节奏：进入视口后依次上移渐显。 */
.news-section {
  display: block;
  padding: 58px 44px 44px;
  background: linear-gradient(90deg, #ffffff 0%, #ffffff 78%, #ecfeff 100%);
  border: 0;
  border-radius: 0;
  box-shadow: none;
}

.news-showcase-head {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 42px;
  text-align: center;
}

.news-showcase-head h2 { margin: 5px 0; }
.news-showcase-head p { margin: 0; color: #6d828b; }
.news-showcase-head > a { display: none; }
.news-showcase { display: grid; gap: 28px; }
.news-feature { display: grid; grid-template-columns: minmax(320px, .86fr) minmax(0, 1.14fr); gap: 28px; align-items: stretch; min-height: 0; padding: 0; background: transparent; border-radius: 0; }
.news-feature.reverse .news-visual { order: 2; }
.news-feature.reverse .news-feature-content { order: 1; }
.news-visual { position: relative; min-height: 250px; overflow: hidden; background: #eef9fb; border-radius: 10px; box-shadow: 0 18px 42px rgba(20, 184, 166, 0.13); }
.news-visual.visual-2 { background: linear-gradient(135deg, #4158a6, #41b8c5); }
.news-visual.visual-3 { background: linear-gradient(135deg, #0f766e, #35b77f); }
.news-visual > img { width: 100%; height: 100%; display: block; object-fit: cover; object-position: center; }
.news-feature-content { position: relative; padding: 34px 38px; background: rgba(255, 255, 255, 0.86); border-radius: 10px; box-shadow: 0 16px 42px rgba(20, 73, 87, 0.08); overflow: hidden; }
.news-feature-content > span,
.news-feature-content h3,
.news-feature-content > p,
.news-points,
.news-feature-content > a { position: relative; z-index: 1; }
.news-feature-content > span { display: inline-flex; gap: 8px; padding: 6px 11px; color: #0e8297; font-size: 12px; font-weight: 800; background: #edf9fb; border-radius: 6px; }
.news-feature-content h3 { margin: 18px 0 14px; color: #233642; font-size: 23px; line-height: 1.36; }
.news-feature-content > p { color: #5f7078; font-size: 15px; line-height: 1.95; }
.news-feature-content::before { content: "“"; position: absolute; left: 32px; top: 124px; color: #28c4cf; font-size: 40px; line-height: 1; opacity: .18; pointer-events: none; }
.news-feature-content::after { content: "”"; position: absolute; right: 30px; bottom: 18px; color: #28c4cf; font-size: 50px; line-height: 1; opacity: .28; pointer-events: none; }
.news-points { display: flex; flex-wrap: wrap; gap: 10px; margin: 18px 0 0; }
.news-points b { display: inline-flex; align-items: center; padding: 7px 11px; color: #3f5c67; font-size: 13px; background: #f3fafb; border: 0; border-radius: 6px; }
.news-points i { margin-right: 7px; color: #22b8c7; }
.news-feature-content > a { display: inline-flex; align-items: center; gap: 8px; margin-top: 18px; padding: 0; color: #0e8297; font-weight: 700; text-decoration: none; background: transparent; border-radius: 0; }
.news-section > .trend-card { margin-top: 30px; }
.news-section .trend-list {
  display: grid;
  max-height: 282px;
  padding-right: 8px;
  gap: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-width: thin;
  scrollbar-color: rgba(14, 130, 151, 0.45) rgba(231, 246, 248, 0.85);
}

.news-section .trend-list::-webkit-scrollbar {
  width: 6px;
}

.news-section .trend-list::-webkit-scrollbar-track {
  background: rgba(231, 246, 248, 0.85);
  border-radius: 999px;
}

.news-section .trend-list::-webkit-scrollbar-thumb {
  background: rgba(14, 130, 151, 0.45);
  border-radius: 999px;
}

.news-section .trend-card {
  position: relative;
}

.news-section .trend-card::after {
  content: '';
  position: absolute;
  left: 18px;
  right: 18px;
  bottom: 62px;
  height: 42px;
  pointer-events: none;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0), rgba(255, 255, 255, 0.92));
}

.news-section .trend-card {
  color: #274653;
  padding: 22px 24px 20px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(208, 232, 236, 0.95);
  border-radius: 14px;
  box-shadow: 0 10px 28px rgba(13, 70, 84, 0.06);
}

.trend-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.trend-head h2 {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  margin: 0;
  color: #173443;
  font-size: 21px;
  font-weight: 800;
}

.trend-head h2 i {
  color: #f97316;
}

.trend-head > a {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #8aa0a7;
  font-weight: 600;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.2s;
}

.trend-head > a:hover {
  color: #17677d;
}

.trend-head > a.is-loading i {
  animation: trend-spin 0.8s linear infinite;
}

.trend-topic {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin: 16px 0 10px;
  color: #0e8297;
  font-size: 18px;
  font-weight: 800;
}

.trend-topic i {
  color: #0e8297;
}

.news-section .trend-row {
  display: grid;
  grid-template-columns: 34px minmax(0, 1fr) 72px;
  align-items: start;
  gap: 10px;
  min-height: auto;
  padding: 11px 0;
  border-bottom: 1px solid rgba(228, 240, 242, 0.9);
}

.news-section .trend-row:last-child {
  border-bottom: 0;
}

.news-section .trend-row b {
  color: #98a8ae;
  font-size: 19px;
  line-height: 26px;
  font-weight: 700;
}

.news-section .trend-row:nth-child(1) b,
.news-section .trend-row:nth-child(2) b,
.news-section .trend-row:nth-child(3) b {
  color: #0e8297;
}

.news-section .trend-row strong {
  display: flex;
  align-items: center;
  gap: 7px;
  min-width: 0;
  color: #173443;
  font-size: 17px;
  line-height: 1.45;
  font-weight: 700;
}

.news-section .trend-row strong span {
  flex: 0 0 auto;
  padding: 1px 5px;
  color: #0e8297;
  font-size: 11px;
  font-weight: 800;
  background: #e4f7f9;
  border-radius: 999px;
}

.news-section .trend-row small {
  display: block;
  margin-top: 2px;
  color: #6d828b;
  line-height: 1.45;
}

.news-section .trend-row em {
  justify-self: end;
  color: #16a34a;
  font-style: normal;
  font-weight: 800;
  line-height: 26px;
}

.trend-more {
  display: block;
  width: 100%;
  margin-top: 16px;
  padding: 12px 16px;
  color: #0e8297;
  font-weight: 700;
  text-align: center;
  text-decoration: none;
  background: #f8fcfd;
  border: 1px solid #d8edf0;
  border-radius: 12px;
}

@media (max-width: 900px) {
  .news-feature { grid-template-columns: 1fr; gap: 22px; }
  .news-feature.reverse .news-visual, .news-feature.reverse .news-feature-content { order: initial; }
  .news-section > .trend-card { grid-template-columns: 1fr; }
  .news-section .trend-row { grid-template-columns: 30px minmax(0, 1fr); }
  .news-section .trend-row em { grid-column: 2; justify-self: start; line-height: 1.2; }
}

.scroll-reveal {
  opacity: 0;
  filter: blur(2px);
  transform: translate3d(0, 32px, 0) scale(0.992);
  transition:
    opacity 700ms cubic-bezier(0.22, 1, 0.36, 1) var(--reveal-delay, 0ms),
    transform 700ms cubic-bezier(0.22, 1, 0.36, 1) var(--reveal-delay, 0ms),
    filter 560ms ease var(--reveal-delay, 0ms);
  will-change: opacity, transform, filter;
}

.scroll-reveal.is-visible {
  opacity: 1;
  filter: blur(0);
  transform: translate3d(0, 0, 0) scale(1);
}

@media (prefers-reduced-motion: reduce) {
  .scroll-reveal {
    opacity: 1;
    filter: none;
    transform: none;
    transition: none;
  }
}

.trend-loading,
.trend-error {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 32px 16px;
  color: #5c7a85;
  font-size: 14px;
}

.trend-loading .loading-spinner {
  width: 20px;
  height: 20px;
  border: 2.5px solid rgba(23, 103, 125, 0.15);
  border-top-color: #17677d;
  border-radius: 50%;
  animation: trend-spin 0.8s linear infinite;
}

@keyframes trend-spin {
  to {
    transform: rotate(360deg);
  }
}

.trend-error-banner {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  margin-bottom: 10px;
  color: #0369a1;
  background: rgba(14, 165, 233, 0.08);
  border-radius: 6px;
  font-size: 12px;
  line-height: 1.4;
}

.trend-error-banner i {
  font-size: 13px;
  color: #0284c7;
  flex-shrink: 0;
}
</style>
