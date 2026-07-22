<template>
  <div class="job-guide-page">
    <CandidateNavbar />

    <main class="guide-shell">
      <section class="guide-hero">
        <div>
          <p class="eyebrow">求职者端</p>
          <h1>岗位准备指南</h1>
          <p class="hero-copy">
            围绕简历、岗位意向、能力画像和学习计划，把求职准备拆成可执行的步骤。
          </p>
        </div>
        <button class="primary-action" @click="$router.push('/jobs')">
          查看岗位
        </button>
      </section>

      <section class="guide-grid">
        <article v-for="item in guideCards" :key="item.title" class="guide-card">
          <div class="card-icon">
            <i :class="item.icon"></i>
          </div>
          <div>
            <h2>{{ item.title }}</h2>
            <p>{{ item.desc }}</p>
          </div>
        </article>
      </section>

      <section class="guide-panel">
        <div class="panel-head">
          <div>
            <p class="eyebrow">推荐流程</p>
            <h2>从简历到投递</h2>
          </div>
        </div>
        <div class="timeline">
          <div v-for="(step, index) in steps" :key="step.title" class="timeline-step">
            <span class="step-index">{{ index + 1 }}</span>
            <div>
              <h3>{{ step.title }}</h3>
              <p>{{ step.desc }}</p>
            </div>
          </div>
        </div>
      </section>

      <section class="guide-panel two-column">
        <div>
          <p class="eyebrow">学习计划</p>
          <h2>按目标岗位补齐能力</h2>
          <p class="panel-copy">
            系统会根据岗位 JD、简历关键词和模拟测评结果生成学习方向，帮助求职者优先补齐最影响匹配度的技能。
          </p>
        </div>
        <div class="skill-list">
          <div v-for="skill in skills" :key="skill.name" class="skill-row">
            <span>{{ skill.name }}</span>
            <strong>{{ skill.level }}</strong>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import CandidateNavbar from "@/components/CandidateNavbar.vue";

const guideCards = [
  {
    title: "上传简历与岗位意向",
    desc: "完善基础信息、项目经历、技能标签和期望岗位，让系统形成初始求职画像。",
    icon: "fa fa-file-alt",
  },
  {
    title: "人岗匹配画像",
    desc: "结合岗位要求和个人能力标签，输出匹配度、短板项和优先投递建议。",
    icon: "fa fa-user-check",
  },
  {
    title: "学习计划与知识图谱",
    desc: "根据目标岗位生成学习路线，把缺口技能拆成课程、题目和练习任务。",
    icon: "fa fa-project-diagram",
  },
  {
    title: "模拟面试与笔试训练",
    desc: "通过结构化面试和岗位题库测评，提前发现表达、基础知识和解题短板。",
    icon: "fa fa-comments",
  },
];

const steps = [
  { title: "完善求职画像", desc: "上传简历，维护岗位意向、技能标签和项目经历。" },
  { title: "筛选目标岗位", desc: "查看高匹配岗位，比较岗位要求、截止时间和能力差距。" },
  { title: "优化简历表达", desc: "依据 JD 自动补全关键词，突出与岗位相关的项目成果。" },
  { title: "完成模拟测评", desc: "围绕目标方向完成笔试训练、模拟面试和复盘报告。" },
  { title: "投递与跟踪", desc: "提交简历后持续跟踪投递状态和后续面试安排。" },
];

const skills = [
  { name: "岗位关键词覆盖", level: "优先提升" },
  { name: "项目经历表达", level: "重点优化" },
  { name: "笔试基础能力", level: "持续训练" },
  { name: "面试表达能力", level: "模拟复盘" },
];
</script>

<style scoped>
.job-guide-page {
  min-height: 100vh;
  background: #f6f8fb;
}

.guide-shell {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 56px;
}

.guide-hero,
.guide-panel,
.guide-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.guide-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 34px;
}

.eyebrow {
  margin: 0 0 8px;
  color: #4f46e5;
  font-size: 13px;
  font-weight: 700;
}

h1,
h2,
h3,
p {
  margin: 0;
}

h1 {
  color: #111827;
  font-size: 34px;
}

h2 {
  color: #111827;
  font-size: 22px;
}

h3 {
  color: #111827;
  font-size: 16px;
}

.hero-copy,
.panel-copy,
.guide-card p,
.timeline-step p {
  margin-top: 10px;
  color: #64748b;
  line-height: 1.7;
}

.primary-action {
  border: 0;
  border-radius: 8px;
  padding: 12px 20px;
  color: #fff;
  background: #4f46e5;
  cursor: pointer;
  white-space: nowrap;
}

.guide-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-top: 18px;
}

.guide-card {
  padding: 22px;
}

.card-icon {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  display: grid;
  place-items: center;
  margin-bottom: 16px;
  color: #4f46e5;
  background: #eef2ff;
}

.guide-panel {
  margin-top: 18px;
  padding: 28px;
}

.timeline {
  display: grid;
  gap: 14px;
  margin-top: 20px;
}

.timeline-step {
  display: grid;
  grid-template-columns: 42px 1fr;
  gap: 14px;
  padding: 16px;
  border: 1px solid #eef2f7;
  border-radius: 8px;
  background: #fbfdff;
}

.step-index {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: #fff;
  background: #4f46e5;
  font-weight: 700;
}

.two-column {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 28px;
  align-items: start;
}

.skill-list {
  display: grid;
  gap: 12px;
}

.skill-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 8px;
  background: #f8fafc;
  color: #334155;
}

.skill-row strong {
  color: #4f46e5;
  white-space: nowrap;
}

@media (max-width: 900px) {
  .guide-hero,
  .two-column {
    grid-template-columns: 1fr;
    display: grid;
  }

  .guide-grid {
    grid-template-columns: 1fr;
  }
}
</style>
