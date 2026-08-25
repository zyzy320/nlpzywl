<template>
  <div class="matching-page">
    <CandidateNavbar />

    <main class="matching-shell">
      <section class="page-head">
        <p>人岗匹配画像</p>
        <h1>岗位适配度与学习计划</h1>
        <span>融合简历证据、岗位要求与测评结果，输出可解释的匹配结论和下一步行动。</span>
      </section>

      <section class="summary-grid">
        <div v-for="item in summary" :key="item.label" class="summary-card">
          <span>{{ item.value }}</span>
          <p>{{ item.label }}</p>
        </div>
      </section>

      <section class="content-grid">
        <div class="panel">
          <div class="panel-head">
            <div>
              <h2>匹配岗位</h2>
              <p>按能力覆盖度与岗位趋势，筛选当前最值得投递的机会</p>
            </div>
            <router-link to="/candidate/resume-intent">更新意向</router-link>
          </div>
          <div class="match-list">
            <article v-for="job in jobs" :key="job.name" class="match-card">
              <div class="match-card__top">
                <div>
                  <h3>{{ job.name }}</h3>
                  <p>{{ job.company }} · {{ job.city }}</p>
                </div>
                <strong>{{ job.score }}%</strong>
              </div>
              <el-progress :percentage="job.score" :stroke-width="10" />
              <div class="tag-list">
                <span v-for="tag in job.tags" :key="tag">{{ tag }}</span>
              </div>
            </article>
          </div>
        </div>

        <div class="panel graph-panel">
          <h2>知识图谱标签</h2>
          <div class="graph">
            <div class="graph-node core">目标岗位</div>
            <div v-for="node in graphNodes" :key="node" class="graph-node">{{ node }}</div>
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <div>
            <h2>学习计划</h2>
            <p>围绕关键差距生成阶段任务，把能力短板转化为可执行的成长路径。</p>
          </div>
          <router-link to="/ai-assistant/mock-defense">开始模拟面试</router-link>
        </div>
        <div class="plan-grid">
          <article v-for="step in plan" :key="step.week" class="plan-card">
            <span>{{ step.week }}</span>
            <h3>{{ step.title }}</h3>
            <p>{{ step.desc }}</p>
            <el-progress :percentage="step.progress" />
          </article>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import CandidateNavbar from "@/components/CandidateNavbar.vue";

const summary = [
  { label: "最高匹配岗位", value: "93%" },
  { label: "关键技能覆盖", value: "76%" },
  { label: "待补强能力", value: "5项" },
  { label: "学习计划周期", value: "4周" },
];

const jobs = [
  { name: "数据分析师", company: "数策科技", city: "上海", score: 93, tags: ["SQL", "Python", "商业分析"] },
  { name: "AI 产品助理", company: "星图智能", city: "杭州", score: 88, tags: ["需求分析", "AIGC", "原型设计"] },
  { name: "前端开发工程师", company: "云启网络", city: "深圳", score: 84, tags: ["Vue", "工程化", "组件设计"] },
];

const graphNodes = ["简历关键词", "项目经历", "技能标签", "测评结果", "岗位JD", "学习计划"];

const plan = [
  { week: "第1周", title: "补齐岗位关键词", desc: "把目标岗位高频技能词补充到简历与项目说明中。", progress: 70 },
  { week: "第2周", title: "专项题库练习", desc: "完成 SQL、业务分析和结构化表达专项训练。", progress: 45 },
  { week: "第3周", title: "项目经历复盘", desc: "整理 STAR 案例，突出量化成果与协作角色。", progress: 30 },
  { week: "第4周", title: "模拟面试复盘", desc: "完成岗位模拟面试并根据反馈更新求职画像。", progress: 15 },
];
</script>

<style scoped>
.matching-page {
  min-height: 100vh;
  background: #f4f7fb;
}

.matching-shell {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 48px;
}

.page-head {
  margin-bottom: 22px;
}

.page-head p {
  margin: 0 0 8px;
  color: #0891b2;
  font-weight: 800;
}

.page-head h1 {
  margin: 0;
  color: #132238;
  font-size: 32px;
}

.page-head span,
.panel p,
.summary-card p {
  color: #64748b;
  line-height: 1.7;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.summary-card,
.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 22px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.summary-card span {
  color: #0e7490;
  font-size: 32px;
  font-weight: 900;
}

.summary-card p {
  margin: 8px 0 0;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 18px;
  margin-bottom: 18px;
}

.panel h2,
.match-card h3,
.plan-card h3 {
  margin: 0;
  color: #132238;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.panel-head a {
  color: #0891b2;
  font-weight: 800;
  text-decoration: none;
  white-space: nowrap;
}

.match-list {
  display: grid;
  gap: 14px;
}

.match-card {
  border-radius: 8px;
  background: #f8fafc;
  padding: 16px;
}

.match-card__top {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.match-card__top strong {
  color: #0f766e;
  font-size: 28px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.tag-list span {
  border-radius: 999px;
  background: #ecfeff;
  color: #0e7490;
  padding: 7px 10px;
  font-weight: 700;
  font-size: 12px;
}

.graph-panel {
  min-height: 420px;
}

.graph {
  height: 340px;
  position: relative;
  border-radius: 8px;
  background: radial-gradient(circle at center, #ecfeff 0%, #f8fafc 68%);
  overflow: hidden;
}

.graph-node {
  position: absolute;
  border-radius: 999px;
  background: #ffffff;
  border: 1px solid #bae6fd;
  color: #0e7490;
  padding: 10px 14px;
  font-weight: 800;
  box-shadow: 0 10px 24px rgba(8, 145, 178, 0.12);
}

.graph-node.core {
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  background: #0e7490;
  color: #ffffff;
}

.graph-node:nth-child(2) { left: 12%; top: 16%; }
.graph-node:nth-child(3) { right: 12%; top: 18%; }
.graph-node:nth-child(4) { left: 8%; bottom: 24%; }
.graph-node:nth-child(5) { right: 10%; bottom: 22%; }
.graph-node:nth-child(6) { left: 38%; top: 8%; }
.graph-node:nth-child(7) { left: 38%; bottom: 10%; }

.plan-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.plan-card {
  border-radius: 8px;
  background: #f8fafc;
  padding: 18px;
}

.plan-card span {
  display: inline-block;
  margin-bottom: 12px;
  color: #0e7490;
  font-weight: 900;
}

@media (max-width: 980px) {
  .summary-grid,
  .plan-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .summary-grid,
  .plan-grid {
    grid-template-columns: 1fr;
  }
}
</style>
