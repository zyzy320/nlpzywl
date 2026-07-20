<template>
  <div class="candidate-page">
    <CandidateNavbar />

    <section class="hero">
      <div class="hero__overlay">
        <p class="hero__eyebrow">AI 求职成长平台 · 新职业发现中心</p>
        <h1>发现新型岗位，找到更适合你的职业方向</h1>
        <p class="hero__text">
          从简历解析、技能画像到人岗匹配和学习路线，让每一次投递都有清晰依据。
        </p>
        <div class="hero__actions">
          <router-link to="/candidate/resume-intent" class="primary-action">上传简历/意向</router-link>
          <router-link to="/jobs" class="secondary-action">查看岗位</router-link>
        </div>
      </div>
    </section>

    <main class="workspace">
      <section class="section-heading">
        <div><span>CORE FEATURES</span><h2>开始你的智能求职旅程</h2></div>
        <p>按照求职流程逐步完善数据，系统会持续提升岗位推荐准确度。</p>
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
          <div>
            <h2>{{ item.title }}</h2>
            <p>{{ item.desc }}</p>
          </div>
        </router-link>
      </section>

      <section class="news-section">
        <div class="news-main">
          <div class="panel__head">
            <div><span class="section-tag">岗位趋势</span><h2>新型岗位与行业快讯</h2><p>关注技术变革带来的新职业机会和能力要求变化</p></div>
            <router-link to="/candidate/jobMatch">查看新型岗位匹配度</router-link>
          </div>
          <article class="headline-news">
            <div class="headline-icon"><i class="fas fa-robot"></i></div>
            <div><span>本周焦点</span><h3>生成式 AI 应用岗位持续扩展，工程落地能力成为关键</h3><p>企业更关注大模型应用开发、知识库构建、智能体编排和业务场景理解等复合能力。</p></div>
          </article>
          <div class="news-list"><article v-for="news in newsItems" :key="news.title"><span>{{ news.category }}</span><div><h3>{{ news.title }}</h3><p>{{ news.summary }}</p></div><time>{{ news.date }}</time></article></div>
        </div>
        <aside class="trend-card"><span>新职业热度</span><h2>本周增长榜</h2><div v-for="(trend,index) in trends" :key="trend.name" class="trend-row"><b>0{{ index+1 }}</b><div><strong>{{ trend.name }}</strong><small>{{ trend.skills }}</small></div><em>↗ {{ trend.growth }}</em></div><router-link to="/candidate/targetJob">根据画像选择目标岗位</router-link></aside>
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
            <article v-for="job in jobs" :key="job.name" class="job-row">
              <div>
                <h3>{{ job.name }}</h3>
                <p>{{ job.company }} · {{ job.city }} · {{ job.salary }}</p>
              </div>
              <span>{{ job.score }}%</span>
            </article>
          </div>
        </div>

        <div class="panel plan-panel">
          <div class="panel__head">
            <div>
              <h2>学习计划</h2>
              <p>围绕目标岗位自动拆解能力短板</p>
            </div>
            <router-link to="/candidate/jobMatch">查看计划</router-link>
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

      <section class="insight-band">
        <div>
          <span class="metric">86</span>
          <p>综合匹配分</p>
        </div>
        <div>
          <span class="metric">12</span>
          <p>建议补强技能</p>
        </div>
        <div>
          <span class="metric">7</span>
          <p>本周新增岗位</p>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import CandidateNavbar from '@/components/CandidateNavbar.vue';

const featureCards = [
  {
    title: '上传并解析简历',
    desc: '提取经历、项目和技能，生成完整的个人能力数据。',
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
    title: '目标岗位推荐',
    desc: '结合技能画像和职业倾向，筛选更适合的岗位。',
    icon: 'fa fa-compass',
    path: '/candidate/targetJob',
  },
  {
    title: '人岗匹配',
    desc: '查看匹配结果、推荐新兴岗位，并在同一页面跟进学习计划。',
    icon: 'fa fa-project-diagram',
    path: '/candidate/jobMatch',
  },
];

const newsItems = [
  { category: '人工智能', title: '智能体开发成为 AI 应用岗位的新增长方向', summary: '岗位更强调工具调用、工作流编排与业务系统集成。', date: '07-17' },
  { category: '云原生', title: '平台工程岗位关注研发效能和稳定性建设', summary: 'Kubernetes、DevOps 和可观测性仍是核心能力组合。', date: '07-16' },
  { category: '智能制造', title: '工业数据智能人才需求呈现复合化趋势', summary: '数据分析能力与制造行业知识需要同步积累。', date: '07-15' },
];

const trends = [
  { name: 'AI 应用工程师', skills: 'Python · RAG · 智能体', growth: '42%' },
  { name: '平台工程师', skills: '云原生 · DevOps', growth: '31%' },
  { name: '工业数据工程师', skills: 'IoT · 时序数据', growth: '28%' },
];

const jobs = [
  { name: "AI 产品助理", company: "星图智能", city: "杭州", salary: "12-18K", score: 94 },
  { name: "数据分析师", company: "数策科技", city: "上海", salary: "14-22K", score: 89 },
  { name: "前端开发工程师", company: "云启网络", city: "深圳", salary: "15-25K", score: 86 },
];

const learningPlan = [
  { week: "W1", name: "简历关键词补强", detail: "补齐目标岗位 JD 中高频技能词和项目成果表达。" },
  { week: "W2", name: "题库专项训练", detail: "围绕笔试题和结构化面试题完成定向练习。" },
  { week: "W3", name: "项目经历复盘", detail: "整理 STAR 案例，形成可直接用于面试的回答素材。" },
];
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
  width: min(1180px, calc(100% - 40px));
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
  width: min(1180px, calc(100% - 40px));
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
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.quick-card,
.panel,
.insight-band {
  background: #ffffff;
  border: 1px solid #e5edf5;
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.08);
}

.quick-card {
  display: flex;
  gap: 14px;
  min-height: 144px;
  padding: 20px;
  border-radius: 8px;
  color: inherit;
  text-decoration: none;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.quick-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 18px 42px rgba(15, 23, 42, 0.12);
}

.quick-card__icon {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: #ecfeff;
  color: #0891b2;
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  font-size: 20px;
}

.quick-card h2,
.panel h2,
.job-row h3,
.plan-step h3 {
  margin: 0;
}

.quick-card h2 {
  font-size: 17px;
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
  gap: 10px;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.14);
}

.trend-row > b {
  color: #67e8f9;
  font-size: 18px;
}

.trend-row div {
  flex: 1;
}

.trend-row strong,
.trend-row small {
  display: block;
}

.trend-row small {
  margin-top: 4px;
  color: #cceef2;
}

.trend-row em {
  color: #86efac;
  font-style: normal;
  font-weight: 700;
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
  gap: 12px;
}

.job-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  border-radius: 8px;
  background: #f8fafc;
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
  border-radius: 8px;
  padding: 22px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.metric {
  color: #0e7490;
  font-size: 34px;
  font-weight: 800;
}

@media (max-width: 1040px) {
  .quick-grid,
  .insight-band {
    grid-template-columns: repeat(2, minmax(0, 1fr));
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
}
</style>
