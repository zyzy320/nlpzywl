<template>
  <div class="match-page">
    <CandidateNavbar />
    <main>
      <header class="page-hero">
        <div>
          <span>PERSON-JOB FIT</span>
          <h1>人岗匹配与成长计划</h1>
          <p>用能力证据连接岗位要求、趋势机会与学习行动，形成个人求职闭环。</p>
        </div>
        <div class="target-job">
          <small>当前目标岗位</small>
          <b>{{ targetJob }}</b>
          <router-link to="/candidate/targetJob">切换岗位</router-link>
        </div>
      </header>

      <nav class="section-nav">
        <a href="#match-result">人岗匹配</a>
        <a href="#emerging-jobs">推荐新兴岗位</a>
        <a href="#learning-plan">学习计划</a>
      </nav>

      <section id="match-result" class="content-section">
        <div class="section-title">
          <div><span>01</span><div><h2>人岗匹配</h2><p>结合最新学习证据，动态评估个人能力与岗位要求的契合度</p></div></div>
          <button type="button" @click="refreshMatch">根据学习进度重新匹配</button>
        </div>
        <div class="match-overview">
          <article class="score-card">
            <div class="score-ring"><strong>{{ matchScore }}</strong><small>综合匹配度</small></div>
            <h3>匹配良好，建议投递</h3>
            <p>核心技术栈已形成基础优势；补齐云原生实践，可进一步提升岗位竞争力。</p>
          </article>
          <article class="dimension-card">
            <div v-for="item in dimensions" :key="item.name" class="dimension-row">
              <div><span>{{ item.name }}</span><b>{{ item.score }}%</b></div>
              <div class="progress"><i :style="{ width: `${item.score}%` }"></i></div>
            </div>
          </article>
          <article class="gap-card">
            <h3>能力差距摘要</h3>
            <div class="gap-group"><b>已满足技能</b><span v-for="skill in matchedSkills" :key="skill" class="met">{{ skill }}</span></div>
            <div class="gap-group"><b>需要补齐</b><span v-for="skill in missingSkills" :key="skill" class="missing">{{ skill }}</span></div>
            <p><i class="fas fa-lightbulb"></i> 优先补强 Kubernetes 与系统设计，预计匹配度可提升 8%。</p>
          </article>
        </div>
      </section>

      <section id="emerging-jobs" class="content-section">
        <div class="section-title"><div><span>02</span><div><h2>推荐新兴岗位</h2><p>结合技能可迁移性与市场增量，发现更适合你的新机会</p></div></div></div>
        <div class="job-grid">
          <article v-for="job in emergingJobs" :key="job.id">
            <header><span>{{ job.tag }}</span><em :class="job.trend > 0 ? 'rise' : 'fall'">{{ job.trend > 0 ? '↑' : '↓' }} {{ Math.abs(job.trend) }}%</em></header>
            <h3>{{ job.name }}</h3>
            <p>{{ job.reason }}</p>
            <div class="job-meta"><span>当前匹配度 <b>{{ job.match }}%</b></span><span>转型难度 <b>{{ job.difficulty }}</b></span></div>
            <div class="skill-tags"><span v-for="skill in job.skills" :key="skill">{{ skill }}</span></div>
            <router-link :to="{ path: '/jobs', query: { jobId: job.id } }">查看岗位详情</router-link>
          </article>
        </div>
      </section>

      <section id="learning-plan" class="content-section">
        <div class="section-title"><div><span>03</span><div><h2>个性化学习计划</h2><p>围绕关键差距安排阶段目标，用实践成果完成能力升级</p></div></div><strong>预计周期：8 周</strong></div>
        <div class="plan-layout">
          <div class="timeline">
            <article v-for="(stage, index) in learningPlan" :key="stage.title" :class="{ expanded: expandedStage === index }">
              <span>{{ index + 1 }}</span>
              <div>
                <header @click="toggleStage(index)"><div><small>{{ stage.period }}</small><h3>{{ stage.title }}</h3></div><em>{{ completedCount(index) }}/{{ stage.tasks.length }} 完成 <i class="fas" :class="expandedStage === index ? 'fa-angle-up' : 'fa-angle-down'"></i></em></header>
                <div v-if="expandedStage === index" class="stage-detail"><p>{{ stage.goal }}</p><label v-for="(task, taskIndex) in stage.tasks" :key="task"><input type="checkbox" :checked="isTaskDone(index, taskIndex)" @change="toggleTask(index, taskIndex)"><span>{{ task }}</span></label></div>
              </div>
            </article>
          </div>
          <aside>
            <h3>学习进度</h3>
            <div class="progress-ring" :aria-label="`学习计划已完成 ${planProgress}%`">
              <svg viewBox="0 0 128 128" role="img">
                <circle class="ring-track" cx="64" cy="64" r="52"></circle>
                <circle
                  class="ring-value"
                  cx="64"
                  cy="64"
                  r="52"
                  :style="{ strokeDashoffset: ringOffset }"
                ></circle>
              </svg>
              <div class="ring-label">
                <b>{{ planProgress }}%</b>
                <span>完成率</span>
              </div>
            </div>
            <div class="progress-legend">
              <span><i class="done"></i>已完成 ({{ completedTaskTotal }})</span>
              <span><i class="todo"></i>未开始 ({{ remainingTaskTotal }})</span>
            </div>
            <p>完成关键任务后，预计匹配度可提升至 92%。</p>
            <button type="button" @click="startLearning">
              {{ planProgress ? '继续学习' : '开始学习计划' }}
            </button>
          </aside>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const targetJob = ref('Java 高级开发工程师');
const matchScore = ref(84);
const dimensions = [
  { name: '必备技能', score: 90 },
  { name: '项目经验', score: 82 },
  { name: '工作经验', score: 86 },
  { name: '学历要求', score: 100 },
  { name: '行业场景', score: 72 },
];
const matchedSkills = ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'];
const missingSkills = ['Kubernetes', '分布式设计', '消息队列调优'];
const emergingJobs = [
  { id: 2, name: 'AI 应用工程师', tag: '高增长', trend: 42, match: 82, difficulty: '中等', reason: '工程能力可迁移到大模型应用开发，补充 RAG 技能即可快速转型。', skills: ['Python', 'RAG', '智能体'] },
  { id: 4, name: '云原生平台工程师', tag: '强相关', trend: 31, match: 88, difficulty: '较低', reason: 'Java、微服务和 Docker 与平台工程岗位高度相关。', skills: ['Kubernetes', 'DevOps', '可观测性'] },
  { id: 3, name: '数据智能工程师', tag: '潜力方向', trend: 26, match: 76, difficulty: '中高', reason: '具备数据库与业务系统经验，可逐步迁移到数据智能场景。', skills: ['Python', '数据建模', '机器学习'] },
];
const learningPlan = [
  { period: '第 1-2 周', title: '云原生基础补齐', status: '待开始', goal: '掌握容器编排和服务部署基础。', tasks: ['完成 Kubernetes 核心概念学习', '部署一个 Spring Boot 微服务', '整理部署过程和故障记录'] },
  { period: '第 3-5 周', title: '分布式系统实践', status: '待开始', goal: '提升系统设计和稳定性建设能力。', tasks: ['学习限流、熔断与降级方案', '完成消息队列异步化改造', '输出一份系统架构设计文档'] },
  { period: '第 6-8 周', title: '项目证据与面试准备', status: '待开始', goal: '把学习成果转化为简历和面试证据。', tasks: ['完善项目性能指标和业务成果', '更新个人技能画像与完整简历', '完成两轮岗位模拟面试'] },
];
const expandedStage = ref(0);
const taskDone = reactive({ '0-0': true, '0-1': true, '1-0': false, '1-1': false, '1-2': false, '2-0': false, '2-1': false, '2-2': false });
const totalTasks = learningPlan.reduce((total, stage) => total + stage.tasks.length, 0);
const completedTaskTotal = computed(() => Object.values(taskDone).filter(Boolean).length);
const planProgress = computed(() => Math.round(completedTaskTotal.value / totalTasks * 100));
const remainingTaskTotal = computed(() => totalTasks - completedTaskTotal.value);
const ringOffset = computed(() => 326.73 * (1 - planProgress.value / 100));

/**
 * 展开或收起学习阶段详情。
 * @param {number} index 学习阶段索引。
 * @returns {void} 更新当前展开阶段。
 */
function toggleStage(index) {
  expandedStage.value = expandedStage.value === index ? -1 : index;
}

/**
 * 切换单项学习任务的完成状态。
 * @param {number} stageIndex 阶段索引。
 * @param {number} taskIndex 任务索引。
 * @returns {void} 更新任务状态。
 */
function toggleTask(stageIndex, taskIndex) {
  const key = `${stageIndex}-${taskIndex}`;
  taskDone[key] = !taskDone[key];
}

/**
 * 统计某个阶段已完成的任务数量。
 * @param {number} stageIndex 阶段索引。
 * @returns {number} 已完成任务数量。
 */
function completedCount(stageIndex) {
  return learningPlan[stageIndex].tasks.filter((_, taskIndex) => isTaskDone(stageIndex, taskIndex)).length;
}

/**
 * 查询单项任务是否已完成。
 * @param {number} stageIndex 阶段索引。
 * @param {number} taskIndex 任务索引。
 * @returns {boolean} 任务完成状态。
 */
function isTaskDone(stageIndex, taskIndex) {
  return Boolean(taskDone[`${stageIndex}-${taskIndex}`]);
}

/**
 * 重新计算当前个人画像与目标岗位的匹配度。
 * @returns {void} 更新匹配分并显示完成提示。
 */
function refreshMatch() {
  matchScore.value = Math.min(92, 84 + completedTaskTotal.value);
  ElMessage.success(`已根据学习情况重新匹配，当前匹配度为 ${matchScore.value}%`);
}

/**
 * 启动当前个性化学习计划。
 * @returns {void} 显示计划启动提示。
 */
function startLearning() {
  ElMessage.success('学习计划已启动，第一阶段任务已加入待办');
}
</script>

<style scoped>
.match-page{min-height:100vh;background:#eef6f7;color:#173d49}.match-page main{max-width:1280px;margin:auto;padding:30px 24px 60px}.page-hero{display:flex;align-items:center;justify-content:space-between;padding:28px 32px;color:#fff;background:linear-gradient(120deg,#17677d,#0e8297);border-radius:16px}.page-hero span{color:#a5f3fc;font-size:12px;font-weight:800}.page-hero h1{margin:6px 0}.page-hero p{margin:0;color:#d4f0f3}.target-job{text-align:right}.target-job small,.target-job b{display:block}.target-job b{margin:6px 0;font-size:19px}.target-job a{color:#a5f3fc}.section-nav{display:flex;gap:8px;padding:12px;margin:16px 0;background:#fff;border:1px solid #d9e9eb;border-radius:12px;position:sticky;top:82px;z-index:10}.section-nav a{padding:9px 14px;color:#44636e;text-decoration:none;border-radius:8px}.section-nav a:hover{color:#fff;background:#0e8297}.content-section{padding:24px;margin-top:16px;background:#fff;border:1px solid #d9e9eb;border-radius:15px;box-shadow:0 8px 24px rgba(23,70,83,.06);scroll-margin-top:145px}.section-title,.section-title>div{display:flex;align-items:center;justify-content:space-between}.section-title>div{gap:12px}.section-title>div>span{display:grid;place-items:center;width:38px;height:38px;color:#fff;font-weight:800;background:#0e8297;border-radius:11px}.section-title h2,.section-title p{margin:3px}.section-title p{color:#71858e}.section-title button{padding:9px 14px;color:#fff;background:#0e8297;border:0;border-radius:8px;cursor:pointer}.match-overview{display:grid;grid-template-columns:.7fr 1fr 1fr;gap:14px;margin-top:20px}.match-overview>article{padding:20px;background:#f5fafb;border-radius:12px}.score-ring{display:flex;flex-direction:column;align-items:center;justify-content:center;width:140px;height:140px;margin:auto;border:13px solid #20a2b4;border-radius:50%}.score-ring strong{font-size:42px;color:#0e8297}.score-card{text-align:center}.score-card p,.gap-card p{color:#637a84;line-height:1.6}.dimension-row{margin-bottom:16px}.dimension-row>div:first-child{display:flex;justify-content:space-between}.progress{height:8px;margin-top:7px;overflow:hidden;background:#dfeaec;border-radius:8px}.progress i{display:block;height:100%;background:linear-gradient(90deg,#22c4d6,#0e8297)}.gap-group{display:flex;flex-wrap:wrap;gap:7px;margin:14px 0}.gap-group b{width:100%}.gap-group span,.skill-tags span{padding:6px 8px;font-size:11px;border-radius:6px}.met{color:#12825b;background:#e4f8ef}.missing{color:#b25e31;background:#fff0e6}.job-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:14px;margin-top:20px}.job-grid article{padding:18px;background:linear-gradient(145deg,#f5fbfc,#e8f5f6);border:1px solid #d6e9eb;border-radius:12px}.job-grid header,.job-meta{display:flex;justify-content:space-between}.job-grid header span{padding:5px 8px;color:#08798c;background:#d9f2f4;border-radius:6px}.job-grid em{font-style:normal;font-weight:800}.rise{color:#158d60}.fall{color:#cc5a53}.job-grid p{min-height:66px;color:#617781;line-height:1.6}.job-meta{padding:11px 0;border-top:1px solid #d7e8ea}.skill-tags{display:flex;gap:6px;margin:12px 0}.skill-tags span{color:#08798c;background:#fff}.job-grid article>a{display:block;padding:9px;color:#fff;text-align:center;text-decoration:none;background:#0e8297;border-radius:8px}.plan-layout{display:grid;grid-template-columns:1fr 280px;gap:20px;margin-top:20px}.timeline article{display:grid;grid-template-columns:42px 1fr;gap:14px;padding-bottom:20px}.timeline article>span{display:grid;place-items:center;width:38px;height:38px;color:#fff;font-weight:800;background:#0e8297;border-radius:50%}.timeline article>div{padding:17px;background:#f5fafb;border-radius:11px}.timeline header{display:flex;justify-content:space-between}.timeline h3{margin:4px 0}.timeline small{color:#0e8297}.timeline em{color:#bd7629;font-style:normal}.timeline p,.timeline li{color:#617781;line-height:1.7}.plan-layout aside{padding:22px;text-align:center;background:linear-gradient(150deg,#e4f7f9,#f7fcfc);border-radius:12px}.plan-layout aside div{padding:14px;background:#fff;border-radius:9px}.plan-layout aside span,.plan-layout aside b{display:block}.plan-layout aside b{margin-top:5px;color:#0e8297;font-size:28px}.plan-layout aside>i{margin:12px;color:#0e8297}.plan-layout aside p{color:#637a84;line-height:1.7}.plan-layout aside button{width:100%;padding:11px;color:#fff;background:#0e8297;border:0;border-radius:8px;cursor:pointer}@media(max-width:900px){.match-overview,.job-grid,.plan-layout{grid-template-columns:1fr}.page-hero{align-items:flex-start}.target-job{display:none}}
/* Compact interactive learning plan overrides. */
.timeline article{grid-template-columns:36px 1fr;gap:10px;padding-bottom:10px}.timeline article>span{width:32px;height:32px}.timeline article>div{padding:12px}.timeline header{align-items:center;cursor:pointer}.timeline h3{font-size:15px}.timeline em{font-size:12px}.stage-detail{padding-top:8px}.stage-detail p{margin:4px 0 8px;font-size:13px}.stage-detail label{display:flex;gap:8px;align-items:center;padding:7px 9px;margin-top:5px;color:#526c76;font-size:13px;background:#fff;border-radius:7px}.stage-detail input{accent-color:#0e8297}.stage-detail input:checked+span{text-decoration:line-through;color:#8aa0a7}.plan-layout aside{padding:18px}.mini-progress{height:14px;overflow:hidden;background:#dcebed;border-radius:8px;box-shadow:inset 0 0 0 1px #c8e0e4}.mini-progress i{display:block;height:100%;background:linear-gradient(90deg,#22c4d6,#0e8297);border-radius:8px;transition:width .35s ease}.plan-layout aside .plan-percent{display:block;margin:10px 0;color:#0e8297;font-size:28px}.plan-layout aside>div:not(.mini-progress){padding:0;background:transparent}.plan-layout aside>i{display:none}
.mini-progress .progress-fill{
  display:block;
  height:100%;
  min-width:0;
  background:linear-gradient(90deg,#35c86f,#16a45a);
  border-radius:8px;
  box-shadow:0 0 8px rgba(22,164,90,.35);
  transition:width .35s ease;
}
.task-progress{
  display:block;
  margin-top:-4px;
  color:#5c7a83;
  font-size:13px;
}
.plan-layout aside .progress-ring{
  position:relative;
  width:150px;
  height:150px;
  padding:0;
  margin:18px auto 12px;
  background:transparent;
}
.progress-ring svg{
  display:block;
  width:100%;
  height:100%;
  transform:rotate(-90deg);
}
.progress-ring circle{
  fill:none;
  stroke-width:12;
}
.progress-ring .ring-track{
  stroke:#dfe7f1;
}
.progress-ring .ring-value{
  stroke:#20bf6b;
  stroke-linecap:round;
  stroke-dasharray:326.73;
  transition:stroke-dashoffset .45s ease;
}
.plan-layout aside .ring-label{
  position:absolute;
  inset:0;
  display:flex;
  flex-direction:column;
  align-items:center;
  justify-content:center;
  padding:0;
  background:transparent;
}
.ring-label b{
  color:#1769ff;
  font-size:28px;
}
.ring-label span{
  color:#6d8293;
  font-size:14px;
}
.plan-layout aside .progress-legend{
  display:flex;
  justify-content:center;
  gap:18px;
  padding:0;
  margin-bottom:18px;
  color:#617786;
  font-size:12px;
  background:transparent;
}
.progress-legend span{
  display:flex;
  align-items:center;
  gap:6px;
  white-space:nowrap;
}
.progress-legend i{
  width:10px;
  height:10px;
  border-radius:50%;
}
.progress-legend .done{
  background:#20bf6b;
}
.progress-legend .todo{
  background:#cbd7e4;
}
</style>
