<template>
  <div class="parse-page">
    <CandidateNavbar />
    <nav class="side-nav">
      <a
        v-for="item in navItems"
        :key="item.id"
        :class="{ active: activeSection === item.id }"
        :style="{ '--nav-tone': item.tone, '--nav-soft': item.soft }"
        @click="scrollToSection(item.id)"
      >
        <span class="side-nav__icon"><i :class="item.icon"></i></span>
        <span class="side-nav__label">{{ item.label }}</span>
        <span class="side-nav__index">{{ item.index }}</span>
      </a>
    </nav>
    <main>
      <header class="page-head">
        <div>
          <span>岗位智能解析</span>
          <h1>人岗匹配工作台</h1>
          <p>将原始岗位描述转化为可编辑、可追踪的结构化岗位画像。</p>
        </div>
      </header>

      <div class="context-bar">
        <div class="ctx-item">
          <i class="fas fa-briefcase"></i>
          <div>
            <small>当前岗位</small>
            <b>{{ currentJobName }}</b>
          </div>
        </div>
        <div class="ctx-item">
          <i class="fas fa-file-lines"></i>
          <div>
            <small>当前简历</small>
            <el-select v-model="currentResumeId" size="small" @change="onResumeChange" class="resume-select">
              <el-option v-for="r in resumeList" :key="r.id" :label="r.name" :value="r.id" />
            </el-select>
          </div>
        </div>
      </div>

      <div v-if="status === 'empty'" class="state-card">
        <i class="fas fa-folder-open"></i>
        <h2>暂无岗位数据</h2>
        <p>请先前往"上传岗位"页面上传岗位描述或文件。</p>
        <router-link to="/candidate/jobUpload">上传岗位</router-link>
      </div>

      <div v-else-if="status === 'unparsed'" class="state-card">
        <i class="fas fa-file-circle-question"></i>
        <h2>岗位尚未解析</h2>
        <p>已检测到岗位原文，点击下方按钮开始智能解析。</p>
        <button @click="startParse">开始解析</button>
      </div>

      <div v-else-if="status === 'parsing'" class="state-card loading">
        <span class="spinner"></span>
        <h2>正在解析岗位内容</h2>
        <p>正在识别职责、技能和任职要求，请稍候……</p>
      </div>

      <div v-else-if="status === 'failed'" class="state-card failed">
        <i class="fas fa-triangle-exclamation"></i>
        <h2>解析失败</h2>
        <p>岗位文本格式异常或服务暂时不可用，请检查原文后重试。</p>
        <button @click="startParse">重新解析</button>
      </div>

      <section v-else class="workspace" id="job-content">
        <article class="panel source-panel">
          <div class="panel-head">
            <div>
              <small>ORIGINAL JD</small>
              <h2>岗位内容</h2>
            </div>
            <span class="success-dot">原文已就绪</span>
          </div>

          <dl class="meta">
            <div>
              <dt>上传时间</dt>
              <dd>2026-07-16 14:32</dd>
            </div>
            <div>
              <dt>数据来源</dt>
              <dd>{{ route.query.company ? '岗位列表选择' : '本地文件上传' }}</dd>
            </div>
          </dl>

          <div class="job-detail-block">
            <div class="form-grid">
              <label>岗位名称<input v-model="result.name" :disabled="!editing"></label>
              <label>岗位级别<input v-model="result.level" :disabled="!editing"></label>
              <label>工作经验<input v-model="result.experience" :disabled="!editing"></label>
              <label>学历要求<input v-model="result.education" :disabled="!editing"></label>
              <label>行业领域<input v-model="result.industry" :disabled="!editing"></label>
              <label>应用场景<input v-model="result.scene" :disabled="!editing"></label>
            </div>
            <section class="result-block">
              <h3>核心职责</h3>
              <ol>
                <li v-for="item in result.duties" :key="item">{{ item }}</li>
              </ol>
            </section>
            <section class="result-block">
              <h3>
                必备技能
                <button v-if="editing" @click="addSkill('required')">＋ 新增</button>
              </h3>
              <div class="tags">
                <span
                  v-for="skill in result.required"
                  :key="skill"
                  @click="showSkill(skill)"
                >
                  {{ skill }}
                  <i v-if="editing" @click.stop="removeSkill('required', skill)">×</i>
                </span>
              </div>
            </section>
            <section class="result-block">
              <h3>
                加分技能
                <button v-if="editing" @click="addSkill('bonus')">＋ 新增</button>
              </h3>
              <div class="tags bonus">
                <span
                  v-for="skill in result.bonus"
                  :key="skill"
                  @click="showSkill(skill)"
                >
                  {{ skill }}
                  <i v-if="editing" @click.stop="removeSkill('bonus', skill)">×</i>
                </span>
              </div>
            </section>
          </div>

          <textarea v-model="sourceText" :readonly="!sourceEditing"></textarea>
          <div class="actions">
            <button class="ghost" @click="startParse">
              <i class="fas fa-rotate"></i> 重新解析
            </button>
            <button class="outline" @click="sourceEditing = !sourceEditing">
              <i class="fas fa-pen"></i> {{ sourceEditing ? '完成编辑' : '编辑原文' }}
            </button>
          </div>

          <button class="match-action-btn" @click="runMatch">
            <i class="fas fa-handshake"></i> 进行人岗匹配
          </button>
        </article>
      </section>

      <section v-reveal id="match-results" class="match-result-section">
        <div class="match-section-title">
          <div><span>01</span><div><h2>总体评分</h2><p>岗位与简历的综合匹配评估</p></div></div>
        </div>
        <div class="overall-score">
          <div class="score-ring-big">
            <svg viewBox="0 0 140 140">
              <circle class="ring-track-big" cx="70" cy="70" r="60"/>
              <circle class="ring-value-big" cx="70" cy="70" r="60" :style="{ strokeDashoffset: 376.99 * (1 - profileMatch / 100) }"/>
            </svg>
            <div class="ring-label-big"><strong>{{ profileMatch }}%</strong><small>综合匹配度</small></div>
          </div>
          <div class="score-summary">
            <h3>{{ matchVerdict }}</h3>
            <p>{{ matchSummary }}</p>
            <button type="button" class="rematch-btn" @click="refreshProfileMatch">
              <i class="fas fa-rotate"></i> 重新匹配
            </button>
          </div>
        </div>
      </section>

      <section v-reveal id="ability-analysis" class="match-result-section">
        <div class="match-section-title">
          <div><span>02</span><div><h2>能力分析</h2><p>多维度评估能力匹配情况与差距</p></div></div>
        </div>
        <div class="ability-analysis">
          <article class="dimension-panel">
            <h3>维度评分</h3>
            <div v-for="item in matchDimensions" :key="item.name" class="match-dimension">
              <div><b>{{ item.name }}</b><strong>{{ item.score }}%</strong></div>
              <div class="dimension-track"><i :style="{ width: `${item.score}%` }"></i></div>
            </div>
          </article>
          <article class="gap-panel">
            <h3>差距分析</h3>
            <div class="gap-line"><b>已满足技能</b><span v-for="skill in matchedSkills" :key="skill" class="gap-met">{{ skill }}</span></div>
            <div class="gap-line"><b>需要补齐</b><span v-for="skill in missingSkills" :key="skill" class="gap-missing">{{ skill }}</span></div>
            <p><i class="fas fa-lightbulb"></i> 优先学习 Kubernetes 和系统设计，预计可提升 8% 匹配度。</p>
          </article>
        </div>
      </section>

      <section v-reveal id="learning-plan" class="match-result-section">
        <div class="match-section-title">
          <div><span>03</span><div><h2>学习计划</h2><p>围绕能力差距安排阶段目标，完成后可适配更多岗位</p></div></div>
          <strong>预计周期：8 周</strong>
        </div>
        <div class="plan-layout">
          <div class="timeline">
            <article v-for="(stage, index) in learningPlan" :key="stage.title">
              <span>{{ index + 1 }}</span>
              <div>
                <header @click="toggleStage(index)"><div><small>{{ stage.period }}</small><h3>{{ stage.title }}</h3></div><em>{{ completedCount(index) }}/{{ stage.tasks.length }} 完成 <i class="fas" :class="expandedStage === index ? 'fa-angle-up' : 'fa-angle-down'"></i></em></header>
                <div v-if="expandedStage === index" class="stage-detail">
                  <p>{{ stage.goal }}</p>
                  <label v-for="(task, taskIndex) in stage.tasks" :key="task"><input type="checkbox" :checked="isTaskDone(index, taskIndex)" @change="toggleTask(index, taskIndex)"><span>{{ task }}</span></label>
                  <div class="stage-recommendation" v-if="stage.recommendation">
                    <div class="rec-head"><i class="fas fa-arrow-trend-up"></i> 完成本阶段后可适配</div>
                    <div class="rec-job"><b>{{ stage.recommendation.job }}</b><span>预计匹配度 {{ stage.recommendation.match }}%</span></div>
                    <p>{{ stage.recommendation.reason }}</p>
                  </div>
                </div>
              </div>
            </article>
          </div>
          <aside>
            <h3>学习进度</h3>
            <div class="progress-ring"><svg viewBox="0 0 128 128"><circle class="ring-track" cx="64" cy="64" r="52"/><circle class="ring-value" cx="64" cy="64" r="52" :style="{ strokeDashoffset: ringOffset }"/></svg><div class="ring-label"><b>{{ profileLearningProgress }}%</b><span>完成率</span></div></div>
            <div class="progress-legend"><span>已完成 ({{ completedTaskTotal }})</span><span>未开始 ({{ remainingTaskTotal }})</span></div>
            <p>完成计划后预计匹配度可提升至 {{ finalMatchPrediction }}%。</p><button type="button" @click="startLearning">继续学习</button>
          </aside>
        </div>
      </section>
    </main>

    <el-dialog v-model="skillDialog" title="技能详情" width="420px">
      <h3>{{ selectedSkill }}</h3>
      <p>该技能来自岗位任职要求，建议结合项目经历和作品证明掌握程度。</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import useResumeStore from '@/store/modules/resume';

const resumeStore = useResumeStore();

const navItems = [
  { id: 'job-content', label: '岗位内容', index: '01', icon: 'fas fa-file-lines', tone: '#0e8fa8', soft: '#e7f8fb' },
  { id: 'match-results', label: '总体评分', index: '02', icon: 'fas fa-gauge-high', tone: '#6c5ce7', soft: '#f0edff' },
  { id: 'ability-analysis', label: '能力分析', index: '03', icon: 'fas fa-chart-simple', tone: '#20a66a', soft: '#e9f9f1' },
  { id: 'learning-plan', label: '学习计划', index: '04', icon: 'fas fa-route', tone: '#f08a24', soft: '#fff3e7' },
];
const activeSection = ref('job-content');
let sectionObserver = null;

function scrollToSection(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
}

onMounted(() => {
  sectionObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          activeSection.value = entry.target.id;
        }
      });
    },
    { rootMargin: '-20% 0px -60% 0px', threshold: 0 }
  );
  navItems.forEach((item) => {
    const el = document.getElementById(item.id);
    if (el) sectionObserver.observe(el);
  });
});

onBeforeUnmount(() => {
  if (sectionObserver) sectionObserver.disconnect();
});
const resumeList = computed(() => resumeStore.resumeList);
const currentResumeId = computed({
  get: () => resumeStore.currentResumeId,
  set: (val) => resumeStore.setCurrentResume(val),
});
const currentResumeName = computed(() => {
  const r = resumeStore.resumeList.find((r) => r.id === resumeStore.currentResumeId);
  return r ? r.name : '未选择简历';
});
const currentResumeType = computed(() => {
  const r = resumeStore.resumeList.find((r) => r.id === resumeStore.currentResumeId);
  if (!r) return '';
  const map = { generated: '智能生成', uploaded: '上传简历', original: '原始简历' };
  return map[r.type] || r.type;
});
const currentJobName = computed(() => route.query.job || result.name);

function onResumeChange(val) {
  ElMessage.success(`已切换至「${resumeStore.resumeList.find((r) => r.id === val)?.name || ''}」`);
}

const vReveal = {
  mounted(el) {
    el.classList.add('reveal');
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('reveal-active');
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12, rootMargin: '0px 0px -40px 0px' }
    );
    observer.observe(el);
  },
};

const states = [
  { label: '解析成功', value: 'success' },
  { label: '未解析', value: 'unparsed' },
  { label: '解析中', value: 'parsing' },
  { label: '解析失败', value: 'failed' },
  { label: '无数据', value: 'empty' },
];

const status = ref('success');
const editing = ref(false);
const sourceEditing = ref(false);
const skillDialog = ref(false);
const selectedSkill = ref('');
const route = useRoute();
const router = useRouter();

const sourceText = ref(
  '负责企业级业务系统的架构设计与核心模块开发；' +
    '参与需求分析、技术方案评审和性能优化；' +
    '建设高可用微服务体系，保障系统稳定性。' +
    '要求熟悉 Java、Spring Boot、MySQL、Redis，3 年以上开发经验。'
);

const initial = {
  name: '高级 Java 开发工程师',
  level: '高级',
  experience: '3-5 年',
  education: '本科及以上',
  industry: '企业数字化 / 软件服务',
  scene: '高并发业务系统、微服务平台',
  duties: [
    '负责核心业务系统设计与开发',
    '推进微服务架构升级与性能优化',
    '参与技术评审并保障系统稳定性',
  ],
  required: ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'],
  bonus: ['Docker', 'Kubernetes', '消息队列'],
};

const result = reactive(JSON.parse(JSON.stringify(initial)));
const originalResult = ref(JSON.parse(JSON.stringify(initial)));

function loadSelectedJob() {
  const query = route.query;
  if (!query.job) return;
  let duties = initial.duties;
  try {
    duties = query.duties ? JSON.parse(String(query.duties)) : initial.duties;
  } catch {
    duties = initial.duties;
  }
  const skills = query.skills ? String(query.skills).split('|').filter(Boolean) : initial.required;
  result.name = String(query.job);
  result.level = String(query.job).includes('高级') ? '高级' : '中级';
  result.experience = String(query.experience || initial.experience);
  result.education = String(query.education || initial.education);
  result.industry = String(query.industry || initial.industry);
  result.scene = `${String(query.company || '目标企业')}业务系统与技术平台`;
  result.duties = duties;
  result.required = skills;
  result.bonus = initial.bonus.filter((skill) => !skills.includes(skill));
  if (query.reason) {
    sourceText.value = [
      `岗位：${result.name}`,
      `岗位描述：${String(query.reason)}`,
      `任职要求：${result.experience}，${result.education}。`,
      `核心技能：${skills.join('、')}。`,
      '岗位职责：',
      ...duties.map((duty, index) => `${index + 1}. ${duty}`),
    ].join('\n');
  } else {
    sourceText.value = [
      `岗位：${result.name}`,
      `公司：${query.company || '目标企业'}｜地点：${query.city || '不限'}｜薪资：${query.salary || '面议'}`,
      `任职要求：${result.experience}，${result.education}。`,
      `核心技能：${skills.join('、')}。`,
      '岗位职责：',
      ...duties.map((duty, index) => `${index + 1}. ${duty}`),
    ].join('\n');
  }
}

loadSelectedJob();
originalResult.value = JSON.parse(JSON.stringify(result));

/**
 * 开始解析岗位内容，模拟异步解析过程
 */
const startParse = () => {
  status.value = 'parsing';
  setTimeout(() => {
    status.value = 'success';
  }, 900);
};

/**
 * 从指定技能列表中移除某项技能
 * @param {string} type - 技能类型，'required' 或 'bonus'
 * @param {string} skill - 要移除的技能名称
 */
const removeSkill = (type, skill) => {
  result[type].splice(result[type].indexOf(skill), 1);
};

/**
 * 向指定技能列表中添加新技能
 * @param {string} type - 技能类型，'required' 或 'bonus'
 */
const addSkill = (type) => {
  result[type].push(type === 'required' ? '新技能' : '加分技能');
};

/**
 * 展示技能详情弹窗
 * @param {string} skill - 技能名称
 */
const showSkill = (skill) => {
  selectedSkill.value = skill;
  skillDialog.value = true;
};

/**
 * 恢复解析结果为初始值
 */
const restore = () => {
  Object.assign(result, JSON.parse(JSON.stringify(originalResult.value)));
};

/**
 * 保存解析结果，退出编辑模式
 */
const save = () => {
  editing.value = false;
  ElMessage.success('解析结果已保存');
};

/**
 * 将解析后的岗位要求带入个人画像页面，继续完成人岗匹配与学习计划。
 * @returns {Promise<import('vue-router').NavigationFailure|void|undefined>} 页面跳转结果。
 */
const goToProfile = () => router.push({
  path: '/candidate/skillProfile',
  query: { job: result.name },
});

const profileMatch = ref(86);
const matchDimensions = [
  { name: '必备技能', score: 90 },
  { name: '项目经验', score: 82 },
  { name: '工作经验', score: 86 },
  { name: '学历要求', score: 100 },
  { name: '行业场景', score: 72 },
];
const matchedSkills = ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'];
const missingSkills = ['Kubernetes', '分布式设计', '消息队列调优'];

const matchVerdict = computed(() => {
  if (profileMatch.value >= 85) return '匹配良好，建议投递';
  if (profileMatch.value >= 75) return '基本匹配，建议补齐短板';
  return '匹配度较低，建议加强学习';
});
const matchSummary = computed(() =>
  `「${currentJobName.value}」与「${currentResumeName.value}」的综合匹配度为 ${profileMatch.value}%，核心技术栈基本满足岗位要求，补齐相关技能后竞争力会明显提升。`
);
const finalMatchPrediction = computed(() => Math.min(95, profileMatch.value + 8));

function refreshProfileMatch() {
  profileMatch.value = Math.min(92, 84 + Math.floor(Math.random() * 5));
  ElMessage.success(`已重新匹配，当前匹配度为 ${profileMatch.value}%`);
}

function runMatch() {
  ElMessage.success(`「${currentJobName.value}」与「${currentResumeName.value}」人岗匹配完成，匹配度 ${profileMatch.value}%`);
  document.getElementById('match-results')?.scrollIntoView({ behavior: 'smooth' });
}

const learningPlan = [
  {
    period: '第 1-2 周',
    title: '云原生基础补齐',
    goal: '掌握容器编排和服务部署基础。',
    tasks: ['完成 Kubernetes 核心概念学习', '部署一个 Spring Boot 微服务', '整理部署过程和故障记录'],
    recommendation: { job: '云原生平台工程师', match: 88, reason: '掌握 Kubernetes 后可胜任云原生平台的运维与开发工作。' },
  },
  {
    period: '第 3-5 周',
    title: '分布式系统实践',
    goal: '提升系统设计和稳定性建设能力。',
    tasks: ['学习限流、熔断与降级方案', '完成消息队列异步化改造', '输出一份系统架构设计文档'],
    recommendation: { job: '分布式架构师', match: 91, reason: '分布式设计能力补齐后可胜任高级架构岗位。' },
  },
  {
    period: '第 6-8 周',
    title: '项目证据与面试准备',
    goal: '把学习成果转化为简历和面试证据。',
    tasks: ['完善项目性能指标和业务成果', '更新个人技能画像与完整简历', '完成两轮岗位模拟面试'],
    recommendation: { job: '资深 Java 架构师', match: 94, reason: '技能完整度与项目证据齐备，可冲击资深架构岗位。' },
  },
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
</script>

<style scoped>
.parse-page {
  min-height: 100vh;
  background: #f3f7f9;
  color: #173443;
  font-size: 15px;
}

.side-nav {
  position: fixed;
  left: calc(50% - 810px);
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 142px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(210, 229, 236, 0.86);
  border-radius: 18px;
  box-shadow: 0 18px 42px rgba(23, 70, 83, 0.12);
  backdrop-filter: blur(14px);
  z-index: 50;
}

.side-nav a {
  position: relative;
  display: grid;
  grid-template-columns: 28px 1fr auto;
  align-items: center;
  gap: 6px;
  min-height: 40px;
  padding: 7px;
  overflow: hidden;
  color: #66818d;
  cursor: pointer;
  background: rgba(247, 251, 252, 0.72);
  border: 1px solid transparent;
  border-radius: 12px;
  transition: transform 0.22s ease, box-shadow 0.22s ease, color 0.22s ease, border-color 0.22s ease;
  user-select: none;
}

.side-nav a::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: '';
  background: linear-gradient(135deg, var(--nav-soft), rgba(255, 255, 255, 0.9));
  opacity: 0;
  transition: opacity 0.22s ease;
}

.side-nav a::after {
  position: absolute;
  top: 10px;
  bottom: 10px;
  left: 0;
  width: 3px;
  content: '';
  background: var(--nav-tone);
  border-radius: 0 999px 999px 0;
  opacity: 0;
  transition: opacity 0.22s ease;
}

.side-nav__icon,
.side-nav__label,
.side-nav__index {
  position: relative;
  z-index: 1;
}

.side-nav__icon {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  color: var(--nav-tone);
  background: var(--nav-soft);
  border-radius: 10px;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.65);
}

.side-nav__label {
  min-width: 0;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
}

.side-nav__index {
  color: #a9bac2;
  font-size: 11px;
  font-weight: 800;
}

.side-nav a:hover {
  color: #214957;
  border-color: rgba(14, 143, 168, 0.14);
  box-shadow: 0 10px 22px rgba(23, 70, 83, 0.1);
  transform: translateX(4px);
}

.side-nav a:hover::before {
  opacity: 0.72;
}

.side-nav a.active {
  color: #173443;
  font-weight: 700;
  background: #fff;
  border-color: rgba(255, 255, 255, 0.8);
  box-shadow: 0 12px 26px rgba(23, 70, 83, 0.14);
  transform: translateX(6px);
}

.side-nav a.active::before,
.side-nav a.active::after {
  opacity: 1;
}

.side-nav a.active .side-nav__icon {
  color: #fff;
  background: var(--nav-tone);
  box-shadow: 0 8px 16px rgba(23, 70, 83, 0.16);
}

.side-nav a.active .side-nav__index {
  color: var(--nav-tone);
}

.parse-page main {
  max-width: 1280px;
  margin: auto;
  padding: 30px 0 60px;
}

@media (max-width: 1700px) {
  .side-nav {
    left: 18px;
  }

  .parse-page main {
    max-width: 1280px;
    margin-left: 185px;
    margin-right: auto;
    padding: 30px 0 60px;
  }
}

@media (max-width: 900px) {
  .side-nav {
    position: sticky;
    top: 72px;
    left: auto;
    width: auto;
    flex-direction: row;
    margin: 0 14px;
    overflow-x: auto;
    transform: none;
  }

  .side-nav a {
    min-width: 138px;
  }

  .parse-page main {
    margin-left: auto;
    padding: 18px 14px 48px;
  }
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 142px;
  padding: 26px 32px;
  margin-bottom: 22px;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 16px;
  box-shadow: 0 10px 26px rgba(23, 103, 125, 0.16);
}

.page-head span,
.panel-head small {
  color: #0e91a6;
  font-weight: 700;
}

.page-head > div > span {
  color: #a5f3fc;
  font-size: 12px;
  font-weight: 800;
}

.page-head h1 {
  margin: 6px 0;
  color: #fff;
  font-size: 32px;
}

.page-head p {
  margin: 0;
  color: #d4f0f3;
}

.context-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.ctx-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 22px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 12px;
  box-shadow: 0 4px 14px rgba(23, 70, 83, 0.05);
}

.ctx-item i {
  font-size: 24px;
  color: #0e8297;
}

.ctx-item small {
  display: block;
  color: #81939b;
  font-size: 11px;
  font-weight: 700;
}

.ctx-item b {
  color: #173443;
  font-size: 15px;
}

.resume-select {
  width: 400px;
  max-width: 100%;
}

.resume-block {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 2px dashed #e2edf0;
}

.job-detail-block {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 2px dashed #e2edf0;
}

.resume-type-tag {
  padding: 4px 10px;
  font-size: 11px;
  font-weight: 700;
  color: #08778b;
  background: #e8f8fa;
  border-radius: 6px;
}

.match-action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  padding: 13px;
  margin-top: 18px;
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  background: linear-gradient(135deg, #0e8297, #17667d);
  border: 0;
  border-radius: 10px;
  box-shadow: 0 4px 14px rgba(14, 130, 151, 0.3);
  transition: transform 0.15s, box-shadow 0.15s;
}

.match-action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 18px rgba(14, 130, 151, 0.4);
}

.workspace {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.panel {
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 16px;
  padding: 22px;
  box-shadow: 0 8px 26px rgba(23, 70, 83, 0.07);
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head h2 {
  margin: 4px 0;
}

.success-dot,
.confidence {
  padding: 7px 10px;
  border-radius: 8px;
  background: #ecfdf5;
  color: #07845b;
  font-size: 12px;
}

.file-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: #f0f9fa;
  border-radius: 12px;
}

.file-card > i {
  font-size: 25px;
  color: #0e91a6;
}

.file-card span {
  display: block;
  color: #81939b;
  font-size: 12px;
  margin-top: 4px;
}

.meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.meta div {
  padding: 18px;
  background: #fafcfc;
  border: 1px solid #edf2f3;
  border-radius: 11px;
}

.meta dt {
  font-size: 14px;
  color: #82949d;
}

.meta dd {
  margin: 7px 0 0;
  font-weight: 600;
  font-size: 16px;
}

.source-panel textarea {
  width: 100%;
  height: 240px;
  margin-top: 20px;
  resize: none;
  padding: 16px;
  border: 1px solid #dce7e9;
  border-radius: 12px;
  line-height: 2;
  font-size: 15px;
  color: #3c5662;
  box-sizing: border-box;
  background: #fbfdfd;
}

.actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 18px;
}

.actions button,
.state-card button,
.state-card a {
  border: 0;
  padding: 10px 15px;
  border-radius: 9px;
  cursor: pointer;
  text-decoration: none;
}

.ghost {
  background: #edf3f4;
  color: #48616c;
}

.outline {
  background: #fff;
  color: #087d91;
  border: 1px solid #8bd4df !important;
}

.primary,
.state-card button,
.state-card a {
  background: #0e8297;
  color: #fff;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-grid label {
  font-size: 14px;
  color: #71848e;
}

.form-grid input {
  display: block;
  width: 100%;
  box-sizing: border-box;
  margin-top: 6px;
  padding: 10px;
  border: 1px solid #dce7e9;
  border-radius: 8px;
  font-size: 15px;
  color: #294957;
  background: #fff;
}

.form-grid input:disabled {
  background: #f7fafb;
}

.result-block {
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid #edf2f3;
}

.result-block h3 {
  font-size: 16px;
}

.result-block h3 button {
  border: 0;
  background: none;
  color: #0e8297;
  cursor: pointer;
}

.result-block ol {
  padding-left: 22px;
  color: #526b76;
  line-height: 1.9;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tags span {
  padding: 7px 11px;
  background: #e8f8fa;
  color: #08778b;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
}

.tags.bonus span {
  background: #fff6df;
  color: #a76300;
}

.tags i {
  margin-left: 7px;
  font-style: normal;
}

.state-card {
  max-width: 720px;
  margin: 80px auto;
  text-align: center;
  background: #fff;
  border-radius: 18px;
  padding: 60px;
  box-shadow: 0 8px 26px #17465312;
}

.state-card > i {
  font-size: 46px;
  color: #0e91a6;
}

.state-card.failed > i {
  color: #dc5a5a;
}

.spinner {
  display: block;
  width: 48px;
  height: 48px;
  margin: auto;
  border: 5px solid #d5eef2;
  border-top-color: #0e8297;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.match-loading {
  max-width: 480px;
  margin: 60px auto;
  text-align: center;
  background: #fff;
  border-radius: 16px;
  padding: 50px;
  box-shadow: 0 8px 26px #17465312;
}

.match-loading h2 {
  margin: 18px 0 8px;
  color: #173443;
}

.match-loading p {
  color: #71858e;
}

.match-result-section {
  padding: 24px;
  margin-bottom: 32px;
  background: #fff;
  border: 1px solid #d9e9eb;
  border-radius: 15px;
  box-shadow: 0 8px 24px rgba(23, 70, 83, 0.06);
}

#match-results {
  margin-top: 32px;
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
.match-section-title > strong { color: #17485b; }

.overall-score {
  display: flex;
  align-items: center;
  gap: 32px;
  margin-top: 22px;
  padding: 20px;
  background: linear-gradient(135deg, #f0f9fa, #eaf6f7);
  border-radius: 14px;
}

.score-ring-big {
  position: relative;
  width: 140px;
  height: 140px;
  flex-shrink: 0;
}

.score-ring-big svg {
  display: block;
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.score-ring-big circle {
  fill: none;
  stroke-width: 12;
}

.ring-track-big { stroke: #dfe7f1; }
.ring-value-big {
  stroke: #0e8297;
  stroke-linecap: round;
  stroke-dasharray: 376.99;
  transition: stroke-dashoffset 0.6s ease;
}

.ring-label-big {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.ring-label-big strong {
  color: #0e8297;
  font-size: 34px;
  line-height: 1;
}

.ring-label-big small {
  margin-top: 4px;
  color: #6d8293;
  font-size: 13px;
}

.score-summary {
  flex: 1;
}

.score-summary h3 {
  margin: 0 0 10px;
  color: #17485b;
  font-size: 20px;
}

.score-summary p {
  margin: 0 0 16px;
  color: #637a84;
  line-height: 1.65;
}

.rematch-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  background: #0e8297;
  border: 0;
  border-radius: 9px;
}

.ability-analysis {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-top: 20px;
}

.ability-analysis > article {
  padding: 20px;
  background: #f5fafb;
  border-radius: 12px;
}

.ability-analysis h3 {
  margin: 0 0 16px;
  color: #28515d;
  font-size: 16px;
}

.match-dimension {
  margin-bottom: 14px;
}

.match-dimension:last-child {
  margin-bottom: 0;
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

.gap-panel p {
  color: #647d85;
  line-height: 1.6;
}

.gap-panel p i {
  margin-right: 6px;
  color: #e59b38;
}

.plan-layout { display: grid; grid-template-columns: 1fr 280px; gap: 20px; margin-top: 20px; }
.timeline article { display: grid; grid-template-columns: 36px 1fr; gap: 10px; padding-bottom: 10px; }
.timeline article > span { display: grid; place-items: center; width: 32px; height: 32px; color: #fff; font-weight: 800; background: #0e8297; border-radius: 50%; }
.timeline article > div { padding: 12px; background: #f5fafb; border-radius: 11px; }
.timeline header { display: flex; align-items: center; justify-content: space-between; cursor: pointer; }
.timeline h3 { margin: 4px 0; font-size: 15px; }
.timeline small { color: #0e8297; }
.timeline em { color: #bd7629; font-size: 12px; font-style: normal; }

.stage-detail { padding-top: 8px; }
.stage-detail > p { margin: 4px 0 8px; color: #617781; font-size: 13px; }
.stage-detail label { display: flex; gap: 8px; align-items: center; padding: 7px 9px; margin-top: 5px; color: #526c76; font-size: 13px; background: #fff; border-radius: 7px; }
.stage-detail input { accent-color: #0e8297; }
.stage-detail input:checked + span { color: #8aa0a7; text-decoration: line-through; }

.stage-recommendation {
  margin-top: 12px;
  padding: 14px;
  background: linear-gradient(135deg, #eef7ff, #f0f9fa);
  border: 1px solid #d5e9ec;
  border-radius: 10px;
}

.rec-head {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #08798c;
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 8px;
}

.rec-job {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.rec-job b {
  color: #17485b;
  font-size: 15px;
}

.rec-job span {
  color: #0e8297;
  font-weight: 700;
  font-size: 14px;
}

.stage-recommendation p {
  margin: 0;
  color: #617781;
  font-size: 12px;
  line-height: 1.5;
}

.plan-layout aside { padding: 18px; text-align: center; background: linear-gradient(150deg, #e4f7f9, #f7fcfc); border-radius: 12px; }
.progress-ring { position: relative; width: 150px; height: 150px; margin: 18px auto 12px; }
.progress-ring svg { display: block; width: 100%; height: 100%; transform: rotate(-90deg); }
.progress-ring circle { fill: none; stroke-width: 12; }
.ring-track { stroke: #dfe7f1; }
.ring-value { stroke: #20bf6b; stroke-linecap: round; stroke-dasharray: 326.73; transition: stroke-dashoffset .45s ease; }
.ring-label { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.ring-label b { color: #0e8297; font-size: 28px; }
.ring-label span { color: #6d8293; font-size: 14px; }
.progress-legend { display: flex; justify-content: center; gap: 18px; color: #617786; font-size: 12px; }
.plan-layout aside p { color: #637a84; line-height: 1.7; }
.plan-layout aside button { width: 100%; padding: 11px; color: #fff; background: #0e8297; border: 0; border-radius: 8px; cursor: pointer; }

@media (max-width: 900px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .overall-score {
    flex-direction: column;
    text-align: center;
  }

  .ability-analysis {
    grid-template-columns: 1fr;
  }

  .match-section-title {
    align-items: flex-start;
    gap: 14px;
  }

  .plan-layout {
    grid-template-columns: 1fr;
  }
}

.reveal {
  opacity: 0;
  transform: translateY(36px);
  transition: opacity 0.6s ease, transform 0.6s ease;
}

.reveal.reveal-active {
  opacity: 1;
  transform: translateY(0);
}

.reveal .match-section-title {
  transition-delay: 0.05s;
}

.reveal .overall-score,
.reveal .ability-analysis,
.reveal .plan-layout {
  transition-delay: 0.15s;
}
</style>
