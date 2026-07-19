<template>
  <div class="personality-page">
    <CandidateNavbar />
    <main class="personality-shell">
      <section class="page-head">
        <p>职业倾向评估</p>
        <h1>性格测试与岗位推荐</h1>
        <span>通过工作偏好、协作方式和问题解决风格，为求职者推荐更适合的岗位方向。</span>
      </section>

      <section class="content-grid">
        <div class="panel">
          <h2>快速测评</h2>
          <div class="question-list">
            <div v-for="question in questions" :key="question.key" class="question-item">
              <h3>{{ question.title }}</h3>
              <el-radio-group v-model="answers[question.key]">
                <el-radio-button v-for="option in question.options" :key="option" :label="option" />
              </el-radio-group>
            </div>
          </div>
          <el-button type="primary" class="submit-btn" @click="finishTest">生成岗位推荐</el-button>
        </div>

        <div class="panel result-card">
          <div class="profile-ring">
            <span>{{ profile.score }}</span>
            <small>适配分</small>
          </div>
          <h2>{{ profile.name }}</h2>
          <p>{{ profile.desc }}</p>
          <div class="tag-list">
            <span v-for="tag in profile.tags" :key="tag">{{ tag }}</span>
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel-head">
          <div>
            <h2>推荐岗位方向</h2>
            <p>后续可接入真实岗位库和新的对象存储资源，这里先保留前端推荐结构。</p>
          </div>
          <div class="recommend-actions">
            <router-link to="/jobs">查看岗位列表</router-link>
            <el-button type="primary" @click="goToMatch">进入人岗匹配，查看可投岗位</el-button>
          </div>
        </div>
        <div class="recommend-grid">
          <article v-for="job in recommendedJobs" :key="job.name" class="job-card">
            <div class="job-card__top">
              <h3>{{ job.name }}</h3>
              <span>{{ job.match }}%</span>
            </div>
            <p>{{ job.reason }}</p>
            <div class="skill-list">
              <span v-for="skill in job.skills" :key="skill">{{ skill }}</span>
            </div>
          </article>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const questions = [
  { key: "work", title: "你更喜欢怎样的工作方式？", options: ["独立深度", "团队协作", "快速迭代"] },
  { key: "problem", title: "面对复杂问题时，你通常会先做什么？", options: ["拆解数据", "访谈用户", "搭建原型"] },
  { key: "growth", title: "你最想提升哪类能力？", options: ["技术深度", "业务理解", "沟通表达"] },
];

const answers = reactive({
  work: "团队协作",
  problem: "拆解数据",
  growth: "业务理解",
});
const router = useRouter();

const profile = ref({
  name: "分析驱动型求职者",
  score: 88,
  desc: "更适合数据密集、目标清晰、需要持续优化业务指标的岗位。",
  tags: ["结构化思维", "目标感强", "善于复盘", "适合业务分析"],
});

const recommendedJobs = ref([
  {
    name: "数据分析师",
    match: 93,
    reason: "你的偏好与数据拆解、指标分析和业务复盘高度一致。",
    skills: ["SQL", "Python", "可视化"],
  },
  {
    name: "AI 产品助理",
    match: 87,
    reason: "你具备跨团队协作和需求分析倾向，适合 AI 工具型产品岗位。",
    skills: ["需求分析", "原型设计", "AIGC"],
  },
  {
    name: "运营策略专员",
    match: 82,
    reason: "你关注结果和迭代，适合增长、用户运营和策略分析方向。",
    skills: ["用户分层", "活动复盘", "数据看板"],
  },
]);

/**
 * 完成性格测试并刷新岗位推荐结果。
 * @returns {void} 显示测试完成提示。
 */
const finishTest = () => {
  ElMessage.success('测评完成，已刷新岗位推荐');
};

/**
 * 进入人岗匹配页面查看适合投递的岗位。
 * @returns {Promise<void>} 页面跳转结果。
 */
const goToMatch = () => router.push('/candidate/jobMatch');
</script>

<style scoped>
.personality-page {
  min-height: 100vh;
  background: #f4f7fb;
}

.personality-shell {
  width: min(1160px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 48px;
}

.recommend-actions {
  display: flex;
  align-items: center;
  gap: 12px;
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
.panel p {
  color: #64748b;
  line-height: 1.7;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 18px;
  margin-bottom: 18px;
}

.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.panel h2,
.question-item h3,
.job-card h3 {
  margin: 0;
  color: #132238;
}

.question-list {
  display: grid;
  gap: 22px;
}

.question-item h3 {
  margin-bottom: 12px;
  font-size: 16px;
}

.submit-btn {
  margin-top: 24px;
  width: 100%;
}

.result-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.profile-ring {
  width: 138px;
  height: 138px;
  border-radius: 50%;
  border: 12px solid #a5f3fc;
  background: #ecfeff;
  color: #0e7490;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.profile-ring span {
  font-size: 38px;
  font-weight: 900;
}

.profile-ring small {
  color: #64748b;
}

.tag-list,
.skill-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-list {
  justify-content: center;
  margin-top: 16px;
}

.tag-list span,
.skill-list span {
  border-radius: 999px;
  background: #ecfeff;
  color: #0e7490;
  padding: 7px 10px;
  font-weight: 700;
  font-size: 12px;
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

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.job-card {
  border-radius: 8px;
  background: #f8fafc;
  padding: 18px;
}

.job-card__top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.job-card__top span {
  color: #0f766e;
  font-size: 24px;
  font-weight: 900;
}

@media (max-width: 900px) {
  .content-grid,
  .recommend-grid {
    grid-template-columns: 1fr;
  }
}
</style>
