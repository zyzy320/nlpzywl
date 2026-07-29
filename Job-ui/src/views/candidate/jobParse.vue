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
            <el-select
              v-model="currentJobId"
              class="job-select"
              size="large"
              filterable
              placeholder="请选择或搜索岗位"
              no-match-text="未找到匹配岗位"
              @change="onJobChange"
            >
              <el-option
                v-for="job in jobOptions"
                :key="job.id"
                :label="job.name"
                :value="job.id"
              >
                <div class="job-option">
                  <span>{{ job.name }}</span>
                  <small>{{ job.company }} · {{ job.city }}</small>
                </div>
              </el-option>
            </el-select>
          </div>
        </div>
        <div class="ctx-item">
          <i class="fas fa-file-lines"></i>
          <div>
            <small>当前简历</small>
            <el-select v-model="currentResumeId" size="large" @change="onResumeChange" class="resume-select">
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
              <dd>{{ selectedJob?.createTime || selectedJob?.publishDate || '暂无' }}</dd>
            </div>
            <div>
              <dt>数据来源</dt>
              <dd>{{ selectedJob?.source || '岗位数据库' }}</dd>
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
          <div><span>01</span><div><h2>总体评估</h2><p>岗位与简历的综合匹配评估</p></div></div>
        </div>
        <div class="overall-score">
          <div class="score-radar-card">
            <div class="radar-heading">
              <h3>岗位能力图谱</h3>
              <span>综合匹配度 <b>{{ profileMatch }}%</b></span>
            </div>
            <svg class="score-radar" viewBox="0 0 320 280" aria-label="岗位能力雷达图">
              <g class="radar-grid">
                <polygon v-for="ratio in [1, .75, .5, .25]" :key="ratio" :points="radarGridPoints(ratio)" />
                <line v-for="(_, index) in matchDimensions" :key="index" x1="160" y1="138" :x2="radarAxisPoint(index).x" :y2="radarAxisPoint(index).y" />
              </g>
              <polygon class="radar-value-shape" :points="radarScorePoints" />
              <circle v-for="(point, index) in radarScoreDots" :key="index" :cx="point.x" :cy="point.y" r="4" />
              <g v-for="(item, index) in matchDimensions" :key="item.name" class="radar-label">
                <text :x="radarLabelPoint(index).x" :y="radarLabelPoint(index).y" text-anchor="middle">{{ item.name }}</text>
                <text :x="radarLabelPoint(index).x" :y="radarLabelPoint(index).y + 16" text-anchor="middle">{{ item.available ? `${item.score}%` : '未设置' }}</text>
              </g>
            </svg>
          </div>
          <div class="score-summary score-module-card">
            <small class="module-kicker">MATCH OVERVIEW</small>
            <h3>{{ matchVerdict }}</h3>
            <p>{{ matchSummary }}</p>
            <div class="score-module-list">
              <div v-for="item in matchDimensions" :key="item.name">
                <span><b>{{ item.name }}</b><em>{{ item.available ? `${item.score}%` : '未设置' }}</em></span>
                <i><u :style="{ width: `${item.available ? item.score : 0}%` }"></u></i>
              </div>
            </div>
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
              <div><b>{{ item.name }}</b><strong>{{ item.available ? `${item.score}%` : '未设置' }}</strong></div>
              <div class="dimension-track"><i :style="{ width: `${item.available ? item.score : 0}%` }"></i></div>
            </div>
          </article>
          <article class="gap-panel">
            <h3>差距分析</h3>
            <div class="gap-line"><b>已满足技能</b><span v-for="skill in matchedSkills" :key="skill" class="gap-met">{{ skill }}</span></div>
            <div class="gap-line"><b>需要补齐</b><span v-for="skill in missingSkills" :key="skill" class="gap-missing">{{ skill }}</span></div>
            <p><i class="fas fa-lightbulb"></i> {{ gapSuggestion }}</p>
          </article>
        </div>
      </section>

      <section v-reveal id="learning-plan" class="match-result-section">
        <div class="match-section-title">
          <div><span>03</span><div><h2>学习计划</h2><p>围绕能力差距安排阶段目标，完成后可适配更多岗位</p></div></div>
          <strong>预计周期：{{ learningPlanWeeks }} 周</strong>
        </div>
        <div class="learning-roadmap">
          <article v-for="(stage, index) in learningPlan" :key="stage.title" class="roadmap-stage">
            <div class="stage-axis">
              <span><b>{{ String(index + 1).padStart(2, '0') }}</b></span>
            </div>
            <div class="stage-content">
              <header>
                <div>
                  <small>{{ stage.period }}</small>
                  <h3>{{ stage.title }}</h3>
                  <p>{{ stage.goal }}</p>
                </div>
                <div class="stage-stats">
                  <span><i class="fas fa-display"></i> {{ stage.resources.filter(item => item.type === '课程').length }} 个课程</span>
                  <span><i class="fas fa-layer-group"></i> {{ stage.resources.filter(item => item.type === '专题').length }} 个专题</span>
                  <span><i class="fas fa-laptop-code"></i> {{ stage.resources.filter(item => item.type === '实战').length }} 个实战</span>
                </div>
              </header>
              <div class="resource-list">
                <div v-for="(resource, resourceIndex) in stage.resources" :key="resource.title" class="resource-item">
                  <div class="resource-cover" :class="`cover-${(index + resourceIndex) % 4}`">
                    <i :class="resource.icon"></i>
                    <small>岗位能力学习资源</small>
                  </div>
                  <div class="resource-copy">
                    <div><h4>{{ resource.title }}</h4><span :class="`type-${resource.type}`">{{ resource.type }}</span></div>
                    <p>{{ resource.description }}</p>
                  </div>
                  <button
                    type="button"
                    :class="{ joined: learningStatus(index, resourceIndex) !== 'new', completed: learningStatus(index, resourceIndex) === 'completed' }"
                    @click="enterCourse(index, resourceIndex, resource)"
                  >
                    {{ learningButtonText(index, resourceIndex) }}
                  </button>
                </div>
              </div>
            </div>
          </article>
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
import { listApprovedJobs } from '@/api/candidate/jobs';
import { listCandidateResumes } from '@/api/candidate/resume';

const route = useRoute();
const router = useRouter();

const navItems = [
  { id: 'job-content', label: '岗位内容', index: '01', icon: 'fas fa-file-lines', tone: '#0e8fa8', soft: '#e7f8fb' },
  { id: 'match-results', label: '总体评估', index: '02', icon: 'fas fa-gauge-high', tone: '#6c5ce7', soft: '#f0edff' },
  { id: 'ability-analysis', label: '能力分析', index: '03', icon: 'fas fa-chart-simple', tone: '#20a66a', soft: '#e9f9f1' },
  { id: 'learning-plan', label: '学习计划', index: '04', icon: 'fas fa-route', tone: '#f08a24', soft: '#fff3e7' },
];
const activeSection = ref('job-content');
let sectionObserver = null;

function scrollToSection(id) {
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth' });
}

onMounted(() => {
  loadDatabaseJobs();
  loadDatabaseResumes();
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
const resumeList = ref([]);
const currentResumeId = ref(null);
const currentResume = ref(null);
const currentResumeName = computed(() => {
  const r = resumeList.value.find((item) => item.id === currentResumeId.value);
  return r ? r.name : '未选择简历';
});
const currentResumeType = computed(() => {
  const r = resumeList.value.find((item) => item.id === currentResumeId.value);
  if (!r) return '';
  return r.isDefault ? '默认简历' : '结构化简历';
});
const jobOptions = ref([]);
const currentJobId = ref(null);
const currentJobName = ref('');
const selectedJob = ref(null);

function onResumeChange(val) {
  const resume = resumeList.value.find((item) => item.id === val);
  if (!resume) return;
  currentResume.value = resume;
  saveMatchSelection();
  updateResumeMatch();
  ElMessage.success(`已切换至「${resume.name}」`);
}

function onJobChange(jobId) {
  const job = jobOptions.value.find((item) => String(item.id) === String(jobId));
  if (!job) return;
  applyDatabaseJob(job);
  saveMatchSelection();
  ElMessage.success(`已切换至「${job.name}」`);
}

function saveMatchSelection() {
  const previous = JSON.parse(localStorage.getItem('candidate-match-selection') || '{}');
  localStorage.setItem('candidate-match-selection', JSON.stringify({
    jobId: currentJobId.value ?? previous.jobId,
    resumeId: currentResumeId.value ?? previous.resumeId,
  }));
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

function parseJobItems(value) {
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) {
      return parsed
        .map((item) => typeof item === 'string' ? item : item.name || item.label || item.content || '')
        .map((item) => String(item).trim())
        .filter(Boolean);
    }
  } catch {
    // job_position 同时兼容 JSON 数组和普通文本。
  }
  return String(value)
    .replace(/\r/g, '')
    .split(/\n+|[；;]/)
    .map((item) => item.replace(/^\s*\d+\s*[.、．]\s*/, '').trim())
    .filter(Boolean);
}

function parseJobTags(value) {
  if (Array.isArray(value)) return value.map(String).map((item) => item.trim()).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) {
      return parsed.map(String).map((item) => item.trim()).filter(Boolean);
    }
  } catch {
    // 兼容旧数据中的逗号、顿号或竖线分隔文本。
  }
  return String(value)
    .split(/[,，、|\n]/)
    .map((item) => item.replace(/^[\s"'\[]+|[\s"'\]]+$/g, '').trim())
    .filter(Boolean);
}

function parseResumeArray(value) {
  if (Array.isArray(value)) return value.map(String).map((item) => item.trim()).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    return Array.isArray(parsed) ? parsed.map(String).map((item) => item.trim()).filter(Boolean) : [];
  } catch {
    return String(value).split(/[,，、|\n]/).map((item) => item.trim()).filter(Boolean);
  }
}

function normalizeSkill(value) {
  return String(value).toLowerCase().replace(/[\s._-]+/g, '');
}

function applyDatabaseJob(job) {
  const duties = parseJobItems(job.jd);
  const requirements = parseJobItems(job.requirements);
  const skills = parseJobTags(job.tags);

  selectedJob.value = job;
  currentJobId.value = job.id;
  currentJobName.value = job.name;
  result.name = job.name;
  result.level = job.name.includes('高级') || job.name.includes('资深') ? '高级' : '不限';
  result.experience = requirements.find((item) => /经验|年/.test(item)) || '以岗位要求为准';
  result.education = requirements.find((item) => /学历|本科|硕士|博士|大专/.test(item)) || '以岗位要求为准';
  result.industry = job.source || '暂无';
  result.scene = [job.company, job.location].filter(Boolean).join(' · ') || '暂无';
  result.duties = duties;
  result.required = skills;
  result.bonus = [];
  sourceText.value = [
    `岗位：${job.name}`,
    `公司：${job.company || '暂无'}｜地点：${job.location || '暂无'}｜薪资：${job.salary || '面议'}`,
    job.jd ? `岗位职责：\n${job.jd}` : '',
    job.requirements ? `岗位要求：\n${job.requirements}` : '',
    skills.length ? `技能标签：${skills.join('、')}` : '',
  ].filter(Boolean).join('\n\n');
  originalResult.value = JSON.parse(JSON.stringify(result));
  updateResumeMatch();
}

async function loadDatabaseJobs() {
  try {
    const response = await listApprovedJobs();
    jobOptions.value = (response.rows || []).map((job) => ({
      ...job,
      name: job.title || '未命名岗位',
      city: job.location || '地点不限',
    }));
    const savedSelection = JSON.parse(localStorage.getItem('candidate-match-selection') || '{}');
    const routeId = route.query.jobId;
    const routeName = String(route.query.job || '');
    const selected = jobOptions.value.find((job) => routeId && String(job.id) === String(routeId))
      || jobOptions.value.find((job) => routeName && job.name === routeName)
      || jobOptions.value.find((job) => String(job.id) === String(savedSelection.jobId))
      || jobOptions.value[0];
    if (selected) {
      applyDatabaseJob(selected);
      saveMatchSelection();
      status.value = 'success';
    } else {
      status.value = 'empty';
    }
  } catch {
    jobOptions.value = [];
    status.value = 'empty';
    ElMessage.error('岗位数据加载失败，请稍后重试');
  }
}

async function loadDatabaseResumes() {
  try {
    const response = await listCandidateResumes();
    resumeList.value = (response.data || []).map((resume) => ({
      ...resume,
      name: resume.resumeName || '未命名简历',
    }));
    const savedSelection = JSON.parse(localStorage.getItem('candidate-match-selection') || '{}');
    const routeResumeId = route.query.resumeId;
    const selected = resumeList.value.find((resume) => routeResumeId && String(resume.id) === String(routeResumeId))
      || resumeList.value.find((resume) => String(resume.id) === String(savedSelection.resumeId))
      || resumeList.value.find((resume) => resume.isDefault)
      || resumeList.value[0];
    if (selected) {
      currentResumeId.value = selected.id;
      currentResume.value = selected;
      saveMatchSelection();
      updateResumeMatch();
    } else {
      currentResumeId.value = null;
      currentResume.value = null;
    }
  } catch {
    resumeList.value = [];
    currentResume.value = null;
    ElMessage.error('简历数据加载失败，请稍后重试');
  }
}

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
const matchDimensions = reactive([
  { name: '必备技能', score: 0, available: true, weight: 0.4 },
  { name: '项目经验', score: 0, available: true, weight: 0.2 },
  { name: '工作经验', score: 0, available: false, weight: 0.15 },
  { name: '学历要求', score: 0, available: false, weight: 0.15 },
  { name: '岗位方向', score: 0, available: false, weight: 0.1 },
]);
const matchedSkills = ref([]);
const missingSkills = ref([]);

function setDimension(index, score, available = true) {
  matchDimensions[index].score = Math.max(0, Math.min(100, Math.round(score || 0)));
  matchDimensions[index].available = available;
}

function extractRequiredYears(value) {
  const text = String(value || '');
  const range = text.match(/(\d+(?:\.\d+)?)\s*[-~—至]\s*(\d+(?:\.\d+)?)\s*年/);
  if (range) return Number(range[1]);
  const minimum = text.match(/(\d+(?:\.\d+)?)\s*年(?:以上|\+|及以上)/);
  if (minimum) return Number(minimum[1]);
  const simple = text.match(/(?:经验|工作)\D{0,8}(\d+(?:\.\d+)?)\s*年/);
  return simple ? Number(simple[1]) : null;
}

function educationRank(value) {
  const text = String(value || '');
  if (/博士/.test(text)) return 5;
  if (/硕士|研究生/.test(text)) return 4;
  if (/本科|学士/.test(text)) return 3;
  if (/大专|专科/.test(text)) return 2;
  if (/高中|中专/.test(text)) return 1;
  return null;
}

function calculateDirectionScore(job, resume) {
  const targets = parseResumeArray(resume?.targetPositions);
  if (!targets.length || !job?.name) return { score: 0, available: false };
  const jobName = normalizeSkill(job.name);
  if (targets.some((target) => {
    const normalized = normalizeSkill(target);
    return normalized.includes(jobName) || jobName.includes(normalized);
  })) {
    return { score: 100, available: true };
  }
  const directionWords = [
    'java', 'python', 'ai', '人工智能', '大模型', '前端', '后端', '数据',
    '嵌入式', '测试', '产品', '云原生', '架构', '运维', '算法', '物联网',
  ];
  const jobWords = directionWords.filter((word) => jobName.includes(normalizeSkill(word)));
  if (!jobWords.length) return { score: 0, available: false };
  const targetText = normalizeSkill(targets.join(' '));
  const matched = jobWords.filter((word) => targetText.includes(normalizeSkill(word))).length;
  return { score: (matched / jobWords.length) * 100, available: true };
}

function updateResumeMatch() {
  const requiredSkills = Array.isArray(result.required) ? result.required : [];
  const resumeSkills = parseResumeArray(currentResume.value?.skills);
  const resumeSkillSet = new Set(resumeSkills.map(normalizeSkill));
  matchedSkills.value = requiredSkills.filter((skill) => resumeSkillSet.has(normalizeSkill(skill)));
  missingSkills.value = requiredSkills.filter((skill) => !resumeSkillSet.has(normalizeSkill(skill)));

  setDimension(0, requiredSkills.length
    ? (matchedSkills.value.length / requiredSkills.length) * 100
    : 0, requiredSkills.length > 0);

  const projectText = normalizeSkill(currentResume.value?.projectExperience || '');
  const projectMatched = requiredSkills.filter((skill) => projectText.includes(normalizeSkill(skill)));
  setDimension(1, requiredSkills.length
    ? (projectMatched.length / requiredSkills.length) * 100
    : 0, requiredSkills.length > 0 && Boolean(projectText));

  const requirementText = selectedJob.value?.requirements || '';
  const requiredYears = extractRequiredYears(requirementText);
  const resumeYears = Number(currentResume.value?.workYears);
  setDimension(2, requiredYears
    ? (resumeYears / requiredYears) * 100
    : 0, requiredYears != null && Number.isFinite(resumeYears));

  const requiredEducation = educationRank(requirementText);
  const resumeEducation = educationRank(currentResume.value?.education);
  setDimension(3, requiredEducation
    ? (resumeEducation / requiredEducation) * 100
    : 0, requiredEducation != null && resumeEducation != null);

  const direction = calculateDirectionScore(selectedJob.value, currentResume.value);
  setDimension(4, direction.score, direction.available);

  const availableDimensions = matchDimensions.filter((item) => item.available);
  const totalWeight = availableDimensions.reduce((total, item) => total + item.weight, 0);
  profileMatch.value = totalWeight
    ? Math.round(availableDimensions.reduce((total, item) => total + item.score * item.weight, 0) / totalWeight)
    : 0;
}
const radarCenter = { x: 160, y: 138 };
const radarRadius = 92;

function radarPoint(index, ratio = 1, radius = radarRadius) {
  const angle = -Math.PI / 2 + (Math.PI * 2 * index) / matchDimensions.length;
  return {
    x: radarCenter.x + Math.cos(angle) * radius * ratio,
    y: radarCenter.y + Math.sin(angle) * radius * ratio,
  };
}

function radarAxisPoint(index) {
  return radarPoint(index);
}

function radarLabelPoint(index) {
  return radarPoint(index, 1, radarRadius + 34);
}

function radarGridPoints(ratio) {
  return matchDimensions.map((_, index) => {
    const point = radarPoint(index, ratio);
    return `${point.x},${point.y}`;
  }).join(' ');
}

const radarScoreDots = computed(() =>
  matchDimensions.map((item, index) => radarPoint(index, item.available ? item.score / 100 : 0))
);
const radarScorePoints = computed(() =>
  radarScoreDots.value.map((point) => `${point.x},${point.y}`).join(' ')
);

const matchVerdict = computed(() => {
  if (profileMatch.value >= 85) return '匹配良好，建议投递';
  if (profileMatch.value >= 75) return '基本匹配，建议补齐短板';
  return '匹配度较低，建议加强学习';
});
const matchSummary = computed(() =>
  `「${currentJobName.value}」与「${currentResumeName.value}」的综合匹配度为 ${profileMatch.value}%。岗位技能已匹配 ${matchedSkills.value.length} 项、待补齐 ${missingSkills.value.length} 项；经验和学历仅在岗位明确设置要求时参与计算。`
);
const finalMatchPrediction = computed(() => Math.min(95, profileMatch.value + 8));
const gapSuggestion = computed(() => {
  if (missingSkills.value.length) {
    return `建议优先补齐 ${missingSkills.value.slice(0, 3).join('、')}，并在项目经历中补充对应实践证据。`;
  }
  if (!currentResume.value?.projectExperience) {
    return '岗位技能已覆盖，建议补充与目标岗位相关的项目经历，增强能力证明。';
  }
  return '当前基础条件与岗位要求较匹配，建议继续完善可量化的项目成果和面试案例。';
});

function refreshProfileMatch() {
  updateResumeMatch();
  ElMessage.success(`已重新匹配，当前匹配度为 ${profileMatch.value}%`);
}

function runMatch() {
  ElMessage.success(`「${currentJobName.value}」与「${currentResumeName.value}」技能匹配完成，匹配度 ${profileMatch.value}%`);
  document.getElementById('match-results')?.scrollIntoView({ behavior: 'smooth' });
}

const learningPlanWeeks = computed(() => {
  const gapCount = missingSkills.value.length
    + matchDimensions.filter((item) => item.available && item.score < 70).length;
  return Math.max(6, Math.min(10, 6 + Math.min(4, gapCount)));
});

function dimensionLearningResource(dimension) {
  const jobName = currentJobName.value || '目标岗位';
  const resources = {
    项目经验: {
      title: `${jobName}项目实战`,
      type: '实战',
      description: `围绕岗位技能完成一个可运行项目，并记录架构、难点和量化结果。`,
      icon: 'fas fa-diagram-project',
    },
    工作经验: {
      title: '工程经验强化专题',
      type: '专题',
      description: '通过完整需求、开发、测试和复盘流程补充可证明的工程经验。',
      icon: 'fas fa-briefcase',
    },
    学历要求: {
      title: '岗位能力证明与认证',
      type: '课程',
      description: '针对学历差距补充专业认证、作品集和可验证的项目成果。',
      icon: 'fas fa-certificate',
    },
    岗位方向: {
      title: `${jobName}岗位认知与核心能力`,
      type: '课程',
      description: '理解目标岗位职责、典型业务场景和面试考察重点。',
      icon: 'fas fa-compass',
    },
  };
  return resources[dimension.name];
}

const learningPlan = computed(() => {
  const prioritySkills = missingSkills.value.slice(0, 3);
  const skillTopics = prioritySkills.length ? prioritySkills : matchedSkills.value.slice(0, 3);
  const skillResources = skillTopics.map((skill, index) => ({
    title: `${skill}核心知识与实践`,
    type: index === skillTopics.length - 1 ? '实战' : '课程',
    description: prioritySkills.length
      ? `针对岗位缺失技能 ${skill}，完成基础学习、练习和可验证成果。`
      : `巩固岗位核心技能 ${skill}，补充进阶用法和工程实践证据。`,
    icon: index === skillTopics.length - 1 ? 'fas fa-laptop-code' : 'fas fa-book-open',
  }));
  if (!skillResources.length) {
    skillResources.push({
      title: '岗位技能要求梳理',
      type: '专题',
      description: '当前岗位未维护技能标签，先从岗位职责和任职要求提炼学习重点。',
      icon: 'fas fa-list-check',
    });
  }

  const weakDimensions = matchDimensions
    .filter((item, index) => index > 0 && item.available && item.score < 80)
    .sort((left, right) => left.score - right.score)
    .slice(0, 3);
  const abilityResources = weakDimensions
    .map(dimensionLearningResource)
    .filter(Boolean);
  if (!abilityResources.length) {
    abilityResources.push({
      title: `${currentJobName.value || '目标岗位'}综合项目进阶`,
      type: '实战',
      description: '将已掌握技能组合到完整项目中，强化工程质量和问题解决能力。',
      icon: 'fas fa-layer-group',
    });
  }

  return [
    {
      period: '第 1-2 周',
      title: prioritySkills.length ? '岗位技能差距补齐' : '核心技能巩固',
      goal: prioritySkills.length
        ? `优先掌握 ${prioritySkills.join('、')}。`
        : '巩固当前岗位核心技能并形成练习成果。',
      tasks: skillTopics.length
        ? skillTopics.map((skill) => `${prioritySkills.length ? '学习并实践' : '复习并进阶'} ${skill}`)
        : ['梳理岗位职责与任职要求', '提炼岗位核心技能', '制定技能学习清单'],
      resources: skillResources,
    },
    {
      period: `第 3-${Math.max(4, learningPlanWeeks.value - 2)} 周`,
      title: weakDimensions.length ? '薄弱维度专项提升' : '岗位综合实践',
      goal: weakDimensions.length
        ? `重点提升 ${weakDimensions.map((item) => item.name).join('、')}。`
        : '通过综合项目把技能转化为岗位胜任证据。',
      tasks: weakDimensions.length
        ? weakDimensions.map((item) => `完成${item.name}专项提升并记录成果`)
        : ['完成一个岗位相关综合项目', '记录关键技术决策', '整理项目复盘材料'],
      resources: abilityResources,
    },
    {
      period: `第 ${Math.max(5, learningPlanWeeks.value - 1)}-${learningPlanWeeks.value} 周`,
      title: '成果沉淀与求职准备',
      goal: `把学习成果转化为「${currentJobName.value || '目标岗位'}」的简历和面试证据。`,
      tasks: ['量化项目成果并更新结构化简历', '整理岗位技能案例与常见问题', '完成目标岗位模拟面试和复盘'],
      resources: [
        { title: '项目成果量化表达', type: '专题', description: '将学习成果整理为可验证、可量化的简历内容。', icon: 'fas fa-chart-line' },
        { title: `${currentJobName.value || '目标岗位'}模拟面试`, type: '实战', description: '围绕当前岗位职责、缺失技能和项目经历进行针对性演练。', icon: 'fas fa-comments' },
        { title: '技能画像与简历更新', type: '课程', description: '同步新增技能和项目证据，重新进行人岗匹配。', icon: 'fas fa-file-pen' },
      ],
    },
  ];
});
const expandedStage = ref(0);
const taskDone = reactive({});
const courseProgress = reactive(JSON.parse(localStorage.getItem('candidate-course-progress') || '{}'));
const totalLearningTasks = computed(() => learningPlan.value.reduce((total, stage) => total + stage.tasks.length, 0));
const completedTaskTotal = computed(() => Object.values(taskDone).filter(Boolean).length);
const remainingTaskTotal = computed(() => totalLearningTasks.value - completedTaskTotal.value);
const profileLearningProgress = computed(() => totalLearningTasks.value
  ? Math.round(completedTaskTotal.value / totalLearningTasks.value * 100)
  : 0);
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

function learningProgressKey(stageIndex, resourceIndex) {
  return [
    currentResumeId.value || 'resume',
    currentJobId.value || 'job',
    stageIndex,
    resourceIndex,
  ].join('-');
}

function learningStatus(stageIndex, resourceIndex) {
  return courseProgress[learningProgressKey(stageIndex, resourceIndex)]?.status || 'new';
}

function learningButtonText(stageIndex, resourceIndex) {
  const status = learningStatus(stageIndex, resourceIndex);
  if (status === 'completed') return '已完成';
  if (status === 'learning') return '继续学习';
  return '加入学习';
}

function enterCourse(stageIndex, resourceIndex, resource) {
  const key = learningProgressKey(stageIndex, resourceIndex);
  if (!courseProgress[key]) {
    courseProgress[key] = { status: 'learning', lessonProgress: 0, bestScore: 0 };
    localStorage.setItem('candidate-course-progress', JSON.stringify(courseProgress));
  }
  const courseMeta = JSON.parse(localStorage.getItem('candidate-course-meta') || '{}');
  courseMeta[key] = {
    title: resource.title,
    type: resource.type,
    stage: learningPlan.value[stageIndex].title,
    description: resource.description,
  };
  localStorage.setItem('candidate-course-meta', JSON.stringify(courseMeta));
  router.push({ name: 'CandidateCourseLearning', params: { key } });
}

function completedCount(stageIndex) {
  return learningPlan.value[stageIndex].tasks.filter((_, taskIndex) => isTaskDone(stageIndex, taskIndex)).length;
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
  gap: 18px;
  min-height: 112px;
  padding: 22px 30px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 12px;
  box-shadow: 0 4px 14px rgba(23, 70, 83, 0.05);
}

.ctx-item i {
  font-size: 30px;
  color: #0e8297;
}

.ctx-item small {
  display: block;
  color: #81939b;
  margin-bottom: 5px;
  font-size: 14px;
  font-weight: 700;
}

.ctx-item b {
  color: #173443;
  font-size: 15px;
}

.resume-select {
  width: 480px;
  max-width: 100%;
}

.job-select {
  width: 480px;
  max-width: 100%;
}

.job-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  width: 100%;
}

.job-option > span {
  color: #173443;
  font-size: 15px;
  font-weight: 700;
}

.job-option > small {
  color: #8a9aa1;
  font-size: 13px;
}

.ctx-item > div {
  min-width: 0;
  flex: 1;
}

.ctx-item :deep(.el-select__wrapper) {
  min-height: 40px;
  font-size: 15px;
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

.overall-score {
  display: grid;
  grid-template-columns: minmax(360px, 0.9fr) minmax(420px, 1.1fr);
  gap: 26px;
  padding: 24px;
  background: linear-gradient(135deg, #f4fbfc, #edf8f9);
  border: 1px solid #d9ecef;
}

.score-radar-card,
.score-module-card {
  min-width: 0;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #dcebed;
  border-radius: 13px;
}

.radar-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.radar-heading h3 {
  margin: 0;
  color: #17485b;
  font-size: 18px;
}

.radar-heading span {
  color: #71858e;
  font-size: 13px;
}

.radar-heading b {
  margin-left: 4px;
  color: #0e8297;
  font-size: 18px;
}

.score-radar {
  display: block;
  width: 100%;
  max-width: 390px;
  height: 280px;
  margin: 2px auto -8px;
  overflow: visible;
}

.radar-grid polygon,
.radar-grid line {
  fill: rgba(14, 130, 151, 0.018);
  stroke: #d5e4e7;
  stroke-width: 1;
}

.radar-value-shape {
  fill: rgba(48, 192, 164, 0.22);
  stroke: #21ad91;
  stroke-width: 2.5;
  transition: all 0.45s ease;
}

.score-radar > circle {
  fill: #fff;
  stroke: #21ad91;
  stroke-width: 2.5;
}

.radar-label text:first-child {
  fill: #365c68;
  font-size: 12px;
  font-weight: 700;
}

.radar-label text:last-child {
  fill: #0e8297;
  font-size: 12px;
  font-weight: 800;
}

.score-module-card {
  align-self: stretch;
}

.module-kicker {
  color: #0e8297;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.4px;
}

.score-module-list {
  display: grid;
  gap: 10px;
  margin: 18px 0;
}

.score-module-list span {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
  color: #4f6973;
  font-size: 12px;
}

.score-module-list em {
  color: #0e8297;
  font-style: normal;
  font-weight: 800;
}

.score-module-list i {
  display: block;
  height: 6px;
  overflow: hidden;
  background: #e3eff1;
  border-radius: 10px;
}

.score-module-list u {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, #31c9ad, #0e8297);
  border-radius: inherit;
  text-decoration: none;
}

.learning-roadmap {
  position: relative;
  margin-top: 28px;
  padding-left: 46px;
}

.learning-roadmap::before {
  position: absolute;
  top: 34px;
  bottom: 34px;
  left: 28px;
  width: 2px;
  content: '';
  background: #cce7ea;
}

.roadmap-stage {
  position: relative;
  display: grid;
  grid-template-columns: 76px 1fr;
  margin-bottom: 34px;
}

.roadmap-stage:last-child {
  margin-bottom: 0;
}

.stage-axis {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 12px;
}

.stage-axis span {
  display: grid;
  width: 62px;
  height: 62px;
  color: #fff;
  font-size: 22px;
  font-weight: 800;
  background: linear-gradient(145deg, #38bdc8, #0e8297);
  border: 6px solid #fff;
  box-shadow: 0 5px 16px rgba(14, 130, 151, 0.2);
  place-items: center;
  transform: rotate(45deg);
}

.stage-axis span b {
  line-height: 1;
  transform: rotate(-45deg);
}

.stage-content {
  min-width: 0;
}

.stage-content > header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  min-height: 76px;
  padding: 4px 4px 16px;
  border-bottom: 3px solid #58bdc9;
}

.stage-content header small {
  color: #0e8297;
  font-weight: 700;
}

.stage-content header h3 {
  margin: 4px 0;
  color: #173f4c;
  font-size: 21px;
}

.stage-content header p {
  margin: 0;
  color: #71858e;
  font-size: 13px;
}

.stage-stats {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 13px;
  padding-bottom: 4px;
  color: #526d77;
  font-size: 12px;
}

.stage-stats i {
  margin-right: 4px;
  color: #7c9ba4;
}

.resource-item {
  display: grid;
  grid-template-columns: 138px minmax(0, 1fr) auto;
  align-items: center;
  gap: 18px;
  min-height: 112px;
  padding: 14px 6px;
  border-bottom: 1px solid #e5edef;
}

.resource-cover {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  height: 76px;
  padding: 12px;
  overflow: hidden;
  color: rgba(255, 255, 255, 0.9);
  background: linear-gradient(135deg, #24aebd, #60ced4);
  border-radius: 7px;
  box-sizing: border-box;
}

.resource-cover::after {
  position: absolute;
  right: -24px;
  bottom: -42px;
  width: 100px;
  height: 100px;
  content: '';
  border: 14px solid rgba(255, 255, 255, 0.13);
  border-radius: 50%;
}

.resource-cover i {
  position: relative;
  z-index: 1;
  font-size: 31px;
}

.resource-cover small {
  position: absolute;
  bottom: 8px;
  left: 9px;
  font-size: 9px;
}

.resource-cover.cover-1 { background: linear-gradient(135deg, #168ea4, #43c2bd); }
.resource-cover.cover-2 { background: linear-gradient(135deg, #4ba9b8, #0e8297); }
.resource-cover.cover-3 { background: linear-gradient(135deg, #38b59c, #72d1ba); }

.resource-copy {
  min-width: 0;
}

.resource-copy > div {
  display: flex;
  align-items: center;
  gap: 10px;
}

.resource-copy h4 {
  margin: 0;
  color: #183d49;
  font-size: 16px;
}

.resource-copy span {
  padding: 3px 7px;
  font-size: 11px;
  border: 1px solid;
  border-radius: 3px;
}

.resource-copy .type-课程 { color: #bd711d; background: #fff9ef; border-color: #efbd74; }
.resource-copy .type-专题 { color: #087f96; background: #eefafd; border-color: #8cd4df; }
.resource-copy .type-实战 { color: #247854; background: #effaf5; border-color: #87cfad; }

.resource-copy p {
  margin: 10px 0 0;
  overflow: hidden;
  color: #71858e;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-item > button {
  min-width: 86px;
  padding: 9px 14px;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  background: #0e8297;
  border: 1px solid #0e8297;
  border-radius: 18px;
}

.resource-item > button.joined {
  color: #0e8297;
  background: #edf8f9;
}

.resource-item > button.completed {
  color: #fff;
  background: #20a66a;
  border-color: #20a66a;
  cursor: default;
}

@media (max-width: 900px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .overall-score {
    grid-template-columns: 1fr;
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

  .learning-roadmap {
    padding-left: 0;
  }

  .learning-roadmap::before {
    display: none;
  }

  .roadmap-stage {
    grid-template-columns: 1fr;
  }

  .stage-axis {
    justify-content: flex-start;
    margin-bottom: 16px;
  }

  .stage-content > header {
    align-items: flex-start;
    flex-direction: column;
  }

  .stage-stats {
    justify-content: flex-start;
  }

  .resource-item {
    grid-template-columns: 110px minmax(0, 1fr);
  }

  .resource-item > button {
    grid-column: 2;
    justify-self: start;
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
