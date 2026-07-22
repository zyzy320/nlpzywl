<template>
  <div class="detail-page">
    <CandidateNavbar />
    <main>
      <router-link to="/candidate/jobMatch" class="back-link">← 返回人岗匹配</router-link>
      <section class="hero-card"><div><span class="tag">新兴岗位推荐</span><h1>{{ job.name }}</h1><p>{{ job.summary }}</p></div><div class="score"><b>{{ job.match }}%</b><small>画像匹配度</small></div></section>
      <section class="content-grid"><article class="card"><h2>岗位简介</h2><p>{{ job.description }}</p><h2>核心职责</h2><ul><li v-for="item in job.duties" :key="item">{{ item }}</li></ul></article><aside class="card"><h2>核心技能</h2><div class="skills"><span v-for="skill in job.skills" :key="skill">{{ skill }}</span></div><h2>推荐原因</h2><p>你的个人技能画像与该岗位的工程基础、业务理解和成长方向较为匹配，建议先通过人岗匹配结果制定补强计划。</p><button type="button" @click="chooseJob">设为目标岗位</button></aside></section>
      <section class="coming-card"><i class="fas fa-layer-group"></i><div><h2>更多岗位详情即将开放</h2><p>后续将补充薪资区间、企业信息、市场趋势和岗位投递入口。</p></div></section>
    </main>
  </div>
</template>
<script setup>
import { computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const route = useRoute();
const router = useRouter();
const jobs = {
  2: { name: 'AI 应用工程师', match: 82, summary: '面向大模型应用落地的新兴技术岗位。', description: '负责将生成式 AI、大模型和知识库能力应用到真实业务场景中。', skills: ['Python', 'RAG', '智能体', 'Prompt'], duties: ['参与智能体和 AI 应用方案设计', '建设知识库与模型评估流程', '推动 AI 能力与业务系统集成'] },
  3: { name: '数据智能工程师', match: 76, summary: '连接业务数据与智能决策的数据岗位。', description: '通过数据建模、分析和算法能力帮助企业提升业务决策效率。', skills: ['Python', '数据建模', 'SQL', '机器学习'], duties: ['建设业务指标和数据模型', '完成数据分析与智能预测', '输出可落地的数据产品方案'] },
  4: { name: '云原生平台工程师', match: 88, summary: '负责现代化研发平台和稳定性建设。', description: '围绕容器、微服务和可观测性建设高效、稳定的研发平台。', skills: ['Kubernetes', 'DevOps', 'Docker', '可观测性'], duties: ['建设云原生部署和交付平台', '推进服务治理与稳定性建设', '提升研发团队交付效率'] },
};
const job = computed(() => jobs[route.params.id] || jobs[2]);

/**
 * 将当前新兴岗位设为目标岗位并返回匹配页面。
 * @returns {Promise<void>} 路由跳转结果。
 */
function chooseJob() {
  ElMessage.success(`已将“${job.value.name}”设为目标岗位`);
  router.push({ path: '/candidate/jobMatch', query: { job: job.value.name } });
}
</script>
  <style scoped>
.detail-page{min-height:100vh;background:#eef6f7;color:#173d49}.detail-page main{max-width:1120px;margin:auto;padding:30px 24px 60px}.back-link{color:#0e8297;text-decoration:none}.hero-card{display:flex;align-items:center;justify-content:space-between;padding:30px;margin-top:18px;color:#fff;background:linear-gradient(120deg,#17677d,#0e8297);border-radius:16px}.tag{color:#a5f3fc;font-size:12px;font-weight:800}.hero-card h1{margin:8px 0}.hero-card p{color:#d7f0f3}.score{text-align:center}.score b,.score small{display:block}.score b{font-size:44px}.score small{color:#bcebf0}.content-grid{display:grid;grid-template-columns:1.2fr .8fr;gap:18px;margin-top:18px}.card,.coming-card{padding:24px;background:#fff;border:1px solid #d9e9eb;border-radius:14px;box-shadow:0 8px 24px #1746530d}.card h2{margin:0 0 10px;color:#155e6d;font-size:18px}.card p,.card li{color:#637a84;line-height:1.8}.skills{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:22px}.skills span{padding:7px 10px;color:#08798c;background:#e2f5f6;border-radius:7px}.card button{width:100%;padding:11px;color:#fff;background:#0e8297;border:0;border-radius:8px;cursor:pointer}.coming-card{display:flex;align-items:center;gap:15px;margin-top:18px;background:#e6f7f8}.coming-card i{font-size:28px;color:#0e8297}.coming-card h2{margin:0;color:#155e6d}.coming-card p{margin-bottom:0;color:#6c838c}@media(max-width:700px){.content-grid{grid-template-columns:1fr}.score{display:none}}
</style>
