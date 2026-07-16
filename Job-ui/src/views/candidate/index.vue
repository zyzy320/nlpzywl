<template>
  <div class="candidate-page">
    <CandidateNavbar />

    <section class="hero">
      <div class="hero__overlay">
        <p class="hero__eyebrow">AI 求职成长平台</p>
        <h1>求职者能力画像与岗位匹配中心</h1>
        <p class="hero__text">
          上传简历和岗位意向后，系统将生成匹配画像、学习计划、模拟题库和岗位推荐，帮助你把求职准备变成清晰路线。
        </p>
        <div class="hero__actions">
          <router-link to="/candidate/resume-intent" class="primary-action">上传简历/意向</router-link>
          <router-link to="/jobs" class="secondary-action">查看岗位</router-link>
        </div>
      </div>
    </section>

    <main class="workspace">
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
            <router-link to="/job-matching">查看计划</router-link>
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
          <span class="metric">24</span>
          <p>模拟题库练习</p>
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
import CandidateNavbar from "@/components/CandidateNavbar.vue";

const featureCards = [
  {
    title: "上传简历/岗位意向",
    desc: "沉淀基础信息，生成后续匹配和画像所需的数据入口。",
    icon: "fa fa-upload",
    path: "/candidate/resume-intent",
  },
  {
    title: "人岗匹配/学习计划",
    desc: "输出匹配画像、技能差距和阶段性学习任务。",
    icon: "fa fa-project-diagram",
    path: "/job-matching",
  },
  {
    title: "模拟题库",
    desc: "按目标岗位练习笔试、面试和综合测评题。",
    icon: "fa fa-question-circle",
    path: "/mock-exam",
  },
  {
    title: "性格测试/岗位推荐",
    desc: "结合职业倾向和能力标签推荐更适合的岗位方向。",
    icon: "fa fa-compass",
    path: "/candidate/personality",
  },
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
  max-width: 760px;
  font-size: 44px;
  line-height: 1.16;
  letter-spacing: 0;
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
}

@media (max-width: 640px) {
  .hero h1 {
    font-size: 32px;
  }

  .quick-grid,
  .insight-band {
    grid-template-columns: 1fr;
  }
}
</style>