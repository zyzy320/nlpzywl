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
                  <span class="job-option__title">
                    {{ job.name }}
                    <em class="job-source-badge" :class="{ 'is-enterprise': isEnterprisePublished(job) }">
                      {{ jobSourceLabel(job) }}
                    </em>
                  </span>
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

      <section v-else class="workspace comparison-workspace" id="job-content">
        <div class="job-resume-comparison">
        <article class="panel comparison-panel job-requirement-panel">
          <div class="panel-head">
            <div>
              <small>岗位能力标准</small>
              <h2>岗位要求</h2>
            </div>
            <span class="comparison-badge job-badge">岗位标准</span>
          </div>

          <div class="comparison-identity job-identity">
            <span class="identity-icon"><i class="fas fa-briefcase"></i></span>
            <div><strong>{{ result.name || '未命名岗位' }}</strong><small>{{ selectedJob?.source || '新兴岗位库' }} · {{ selectedJob?.createTime || selectedJob?.publishDate || '岗位数据已同步' }}</small></div>
          </div>

          <div class="comparison-scroll">
            <section class="compare-section basics-section">
              <div class="compare-section-title"><span>01</span><div><h3>基础门槛</h3><small>岗位侧筛选标准</small></div></div>
              <div class="fact-grid">
                <div><small>岗位级别</small><strong>{{ result.level || '不限' }}</strong></div>
                <div><small>工作经验</small><strong>{{ result.experience || '不限' }}</strong></div>
                <div><small>学历要求</small><strong>{{ result.education || '不限' }}</strong></div>
                <div><small>行业场景</small><strong>{{ result.industry || result.scene || '不限' }}</strong></div>
              </div>
            </section>

            <section class="compare-section experience-section">
              <div class="compare-section-title"><span>02</span><div><h3>职责与要求</h3><small>需要承担的工作与任职条件</small></div></div>
              <div class="compare-copy-block">
                <b>岗位职责</b>
                <ol v-if="result.duties.length"><li v-for="item in result.duties" :key="`duty-${item}`">{{ item }}</li></ol>
                <p v-else class="empty-copy">暂无岗位职责说明</p>
              </div>
              <div class="compare-copy-block requirement-copy">
                <b>任职要求</b>
                <ol v-if="result.requirements.length"><li v-for="item in result.requirements" :key="`requirement-${item}`">{{ item }}</li></ol>
                <p v-else class="empty-copy">暂无任职要求说明</p>
              </div>
            </section>

            <section class="compare-section skill-section">
              <div class="compare-section-title"><span>03</span><div><h3>技能标准</h3><small>匹配时重点核验的能力</small></div></div>
              <div class="skill-compare-row"><b>必备技能</b><div v-if="result.required.length" class="tags"><span v-for="skill in result.required" :key="skill">{{ skill }}</span></div><p v-else class="empty-copy">暂未提取必备技能</p></div>
              <div class="skill-compare-row"><b>加分技能</b><div v-if="result.bonus.length" class="tags bonus"><span v-for="skill in result.bonus" :key="skill">{{ skill }}</span></div><p v-else class="empty-copy">暂无加分技能</p></div>
            </section>
          </div>
        </article>

        <article class="panel comparison-panel resume-content-panel">
          <div class="panel-head">
            <div><small>简历能力证据</small><h2>简历内容</h2></div>
            <span class="comparison-badge resume-badge">{{ currentResumeType || '个人材料' }}</span>
          </div>

          <div class="comparison-identity resume-identity">
            <span class="identity-icon"><i class="fas fa-file-lines"></i></span>
            <div><strong>{{ currentResumeName }}</strong><small>{{ resumeTargetPositions.length ? `求职方向：${resumeTargetPositions.join(' / ')}` : '暂未填写求职方向' }}</small></div>
          </div>

          <div class="comparison-scroll">
            <section class="compare-section basics-section">
              <div class="compare-section-title"><span>01</span><div><h3>个人条件</h3><small>与岗位基础门槛逐项对应</small></div></div>
              <div class="fact-grid resume-facts">
                <div><small>求职方向</small><strong>{{ resumeTargetPositions[0] || '待完善' }}</strong></div>
                <div><small>工作经验</small><strong>{{ currentResume?.workYears ?? 0 }} 年</strong></div>
                <div><small>最高学历</small><strong>{{ currentResume?.education || '待完善' }}</strong></div>
                <div><small>期望城市</small><strong>{{ currentResume?.city || currentResume?.expectedCity || '待完善' }}</strong></div>
              </div>
            </section>

            <section class="compare-section experience-section">
              <div class="compare-section-title"><span>02</span><div><h3>经历证据</h3><small>用于证明岗位职责胜任能力</small></div></div>
              <div class="compare-copy-block resume-copy"><b>工作经历</b><p v-if="currentResume?.workExperience">{{ currentResume.workExperience }}</p><p v-else class="empty-copy">简历暂未填写工作经历</p></div>
              <div class="compare-copy-block resume-copy project-copy"><b>项目经历</b><p v-if="currentResume?.projectExperience">{{ currentResume.projectExperience }}</p><p v-else class="empty-copy">简历暂未填写项目经历</p></div>
            </section>

            <section class="compare-section skill-section">
              <div class="compare-section-title"><span>03</span><div><h3>个人技能</h3><small>与岗位技能标准直接比对</small></div></div>
              <div v-if="resumeSkillsForComparison.length" class="tags resume-skill-tags"><span v-for="skill in resumeSkillsForComparison" :key="`resume-${skill}`">{{ skill }}</span></div>
              <p v-else class="empty-copy">简历暂未填写技能标签</p>
              <div v-if="currentResume?.professionalSummary" class="resume-summary"><b>个人总结</b><p>{{ currentResume.professionalSummary }}</p></div>
            </section>
          </div>
        </article>
        </div>

        <div class="comparison-footer">
          <p><i class="fas fa-link"></i><span><b>同维度联动对照</b> 左右内容按基础条件、经历证据和技能能力排列，匹配结果将沿用企业端人才诊断标准。</span></p>
          <div><button class="ghost" @click="startParse"><i class="fas fa-rotate"></i> 重新解析</button><button class="match-action-btn" @click="runMatch"><i class="fas fa-handshake"></i> 进行人岗匹配</button></div>
        </div>
      </section>

      <section v-reveal id="match-results" class="match-result-section">
        <div class="match-section-title">
          <div><span>02</span><div><h2>总体评估</h2><p>岗位与简历的综合匹配评估</p></div></div>
        </div>
        <div class="overall-score">
          <div class="assessment-overview-card score-module-card">
            <div class="evaluation-card-head">
              <div><small>综合匹配概览</small><h3>匹配维度总览</h3></div>
              <span>综合得分 <b>{{ profileMatch }}</b><small v-if="hrCalibrated" class="score-source-note">企业 HR 已复核，不影响你的匹配分</small></span>
            </div>
            <div class="assessment-dimensions">
              <div v-for="item in assessmentMetrics" :key="`overview-${item.name}`" class="assessment-dimension">
                <div class="assessment-dimension__top">
                  <strong>{{ item.name }}</strong>
                  <b :style="{ color: item.color }">{{ item.score }}</b>
                </div>
                <div class="assessment-dimension__track">
                  <i :style="{ width: `${item.score}%`, background: item.color }"></i>
                  <em :style="{ left: `${item.target}%` }" :title="`岗位基准 ${item.target}`"></em>
                </div>
                <span :class="item.statusClass">{{ item.status }}</span>
              </div>
              <div v-if="!assessmentMetrics.length" class="assessment-empty">
                <i class="fas fa-rotate"></i>
                <span>企业人才诊断数据加载中，请稍候</span>
              </div>
            </div>
            <div class="assessment-legend">
              <span><i class="candidate"></i>候选人得分</span>
              <span><i class="target"></i>岗位基准</span>
            </div>
          </div>

          <div class="assessment-detail-card score-module-card">
            <div class="evaluation-card-head">
              <div><small>评估详情</small><h3>指标明细</h3></div>
              <span>{{ assessmentMetrics.length }}项</span>
            </div>
            <div class="assessment-detail-table">
              <header><span>评估项</span><span>岗位达标基准</span><span>候选人情况</span><span>基础分</span><span>候选人分</span><span>判断</span></header>
              <div v-for="item in assessmentMetrics" :key="`detail-${item.name}`" class="assessment-detail-row">
                <strong>{{ item.name }}</strong>
                <span :title="item.jobStandard">{{ item.jobStandard }}</span>
                <span :title="item.candidateFact">{{ item.candidateFact }}</span>
                <b class="target-score">{{ item.target }}</b>
                <b class="candidate-score">{{ item.score }}</b>
                <em :class="item.statusClass">{{ item.status }}</em>
              </div>
              <div v-if="!assessmentMetrics.length" class="assessment-empty assessment-empty--table">
                <span>正在同步岗位评判标准与候选人得分</span>
              </div>
            </div>
          </div>

          <div class="skill-funnel-card">
            <div class="funnel-heading">
              <div><small>技能差距分析</small><h3>技能缺口漏斗</h3></div>
              <span>综合匹配度 <b>{{ profileMatch }}%</b></span>
            </div>
            <div v-if="skillFunnelStages.length" class="skill-funnel" aria-label="技能缺口漏斗图">
              <div
                v-for="stage in skillFunnelStages"
                :key="stage.key"
                class="funnel-stage"
                :class="stage.tone"
              >
                <div class="funnel-stage__meta">
                  <span>{{ stage.label }}</span>
                  <strong>{{ stage.count }} 项</strong>
                </div>
                <div class="funnel-bar-track">
                  <i :style="{ width: `${stage.width}%` }"></i>
                </div>
                <div class="funnel-skills">
                  <span v-for="skill in stage.skills" :key="`${stage.key}-${skill}`">{{ skill }}</span>
                  <em v-if="!stage.skills.length">{{ stage.emptyText }}</em>
                  <button
                    v-if="stage.hasMore"
                    type="button"
                    class="funnel-expand-button"
                    :aria-expanded="stage.expanded"
                    @click="toggleFunnelStage(stage.key)"
                  >
                    <template v-if="stage.expanded">收起</template>
                    <template v-else>展开其余 {{ stage.moreCount }} 项</template>
                  </button>
                </div>
              </div>
            </div>
            <p v-else class="matrix-empty">当前岗位暂未提取到明确的技能要求</p>
            <div class="funnel-summary">
              <div>
                <span>命中率</span>
                <strong>{{ skillCoveragePercent }}%</strong>
              </div>
              <div>
                <span>优先补齐</span>
                <strong>{{ missingSkills.slice(0, 3).join('、') || '暂无缺口' }}</strong>
              </div>
            </div>
          </div>
          <div class="skill-matrix-card score-module-card">
            <div class="evaluation-card-head">
              <div><small>技能逐项对照</small><h3>技能匹配矩阵</h3></div>
              <span>{{ coveredSkillCount }}/{{ skillMatrixRows.length }} 项覆盖</span>
            </div>
            <div class="skill-matrix-table">
              <header><span>技能</span><span>岗位要求</span><span>候选人掌握</span><span>差距</span><span>匹配状态</span></header>
              <div v-for="item in skillMatrixRows" :key="item.skill" class="skill-matrix-row">
                <strong>{{ item.skill }}</strong>
                <span>{{ item.requiredLevel }}</span>
                <span>{{ item.candidateLevel }}</span>
                <span>{{ formatSkillGap(item.gap) }}</span>
                <em :class="item.statusClass"><i></i>{{ item.status }}</em>
              </div>
              <p v-if="!skillMatrixRows.length" class="matrix-empty">当前岗位暂未提取到明确的技能要求</p>
            </div>
          </div>
        </div>
      </section>

      <section v-reveal id="ability-analysis" class="match-result-section">
        <div class="match-section-title">
          <div><span>03</span><div><h2>能力诊断</h2><p>从匹配结果中提炼优势证据、提升顺序和下一步行动</p></div></div>
        </div>
        <div class="diagnosis-board">
          <div class="diagnosis-summary">
            <div><span>优势维度</span><strong>{{ strongestAbilities.length }}</strong><small>{{ strongestAbilities.map(item => item.name).join('、') }}</small></div>
            <div><span>待补技能</span><strong>{{ missingSkills.length }}</strong><small>{{ missingSkills.slice(0, 3).join('、') || '核心技能已覆盖' }}</small></div>
            <div><span>计划后预计</span><strong>{{ finalMatchPrediction }}%</strong><small>随学习成果动态更新</small></div>
          </div>
          <div class="diagnosis-table">
            <header>
              <span>优先级</span><span>提升方向</span><span>具体行动</span><span>目标</span>
            </header>
            <div v-for="(item, index) in improvementPriorities" :key="item.name" class="diagnosis-row">
              <span><b>P{{ index + 1 }}</b></span>
              <span><strong>{{ item.name }}</strong><small>当前 {{ item.score }}%</small></span>
              <p>{{ item.action }}</p>
              <span class="target-score">{{ item.targetScore }}%</span>
            </div>
          </div>
          <p class="diagnosis-note"><i class="fas fa-circle-info"></i> 建议按优先级依次完成下方学习计划，并用项目成果更新简历后重新匹配。</p>
        </div>
      </section>

      <section v-reveal id="learning-plan" class="match-result-section">
        <div class="match-section-title">
          <div><span>04</span><div><h2>学习计划</h2><p>围绕能力差距安排阶段目标，完成后可适配更多岗位</p></div></div>
          <strong>预计周期：{{ learningPlanWeeks }} 周</strong>
        </div>
        <div class="learning-roadmap">
          <article v-for="(stage, index) in backendLearningPlan" :key="stage.title" class="roadmap-stage">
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
                    <img v-if="resource.cover" :src="resource.cover" :alt="resource.title" referrerpolicy="no-referrer">
                    <template v-else>
                      <i :class="resource.icon"></i>
                      <small>岗位能力学习资源</small>
                    </template>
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

    <el-dialog v-model="jobExploreDialog" title="发现更适合你的岗位" width="720px">
      <p class="explore-intro">你已完成一个学习阶段，系统结合新增能力重新评估后，发现以下岗位的当前匹配度更高。请选择感兴趣的方向继续探索。</p>
      <div class="explore-jobs">
        <article v-for="item in stageJobRecommendations" :key="item.jobId" class="explore-job-card">
          <div>
            <h3>{{ item.job?.title }}</h3>
            <p>{{ item.job?.company || '企业信息暂无' }} · {{ item.job?.location || '地点不限' }}</p>
            <small>{{ item.reason }}</small>
          </div>
          <div class="explore-score">
            <strong>{{ item.compositeScore }}%</strong>
            <span>比当前岗位高 {{ item.scoreDelta }} 分</span>
            <button type="button" @click="switchToRecommendedJob(item)">查看并切换</button>
          </div>
        </article>
      </div>
    </el-dialog>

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
import { isEnterprisePublished, jobSourceLabel } from '@/utils/matchDisplay';
import { listApprovedJobs } from '@/api/candidate/jobs';
import { getCandidateTalentDiagnosis, listCandidateResumes } from '@/api/candidate/resume';
import {
  computeCandidateMatch,
  getLatestCandidateMatch,
  getStageJobRecommendations,
  updateCandidateLearningItem,
} from '@/api/candidate/match';

const route = useRoute();
const router = useRouter();

const navItems = [
  { id: 'job-content', label: '岗位内容', index: '01', icon: 'fas fa-file-lines', tone: '#0e8fa8', soft: '#e7f8fb' },
  { id: 'match-results', label: '总体评估', index: '02', icon: 'fas fa-gauge-high', tone: '#6c5ce7', soft: '#f0edff' },
  { id: 'ability-analysis', label: '能力诊断', index: '03', icon: 'fas fa-chart-simple', tone: '#20a66a', soft: '#e9f9f1' },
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
const resumeTargetPositions = computed(() => parseJobTags(currentResume.value?.targetPositions));
const resumeSkillsForComparison = computed(() => parseJobTags(currentResume.value?.skills));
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
const skillDialog = ref(false);
const selectedSkill = ref('');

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
  requirements: [
    '本科及以上学历，计算机相关专业',
    '具备 3-5 年 Java 开发经验',
    '具备良好的沟通协作与问题解决能力',
  ],
  required: ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'],
  bonus: ['Docker', 'Kubernetes', '消息队列'],
};

const result = reactive(JSON.parse(JSON.stringify(initial)));
const originalResult = ref(JSON.parse(JSON.stringify(initial)));

function cleanJobMarkup(text) {
  return String(text || '')
    // Crawled job descriptions may contain literal Markdown escapes.
    .replace(/\\([\\`*_{}[\]()#+\-.!>])/g, '$1')
    .replace(/&nbsp;|&#160;/gi, ' ')
    .replace(/&amp;/gi, '&')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/<[^>]*>/g, ' ')
    .replace(/^\s{0,3}#{1,6}\s*/g, '')
    .replace(/(\*\*|__)(.*?)\1/g, '$2')
    .replace(/^\s*(?:[-+*•·▪◦]|[–—])\s+/g, '')
    .replace(/^\s*\d{1,2}\s*[.)、．]\s*/g, '')
    .replace(/\s+/g, ' ')
    .trim();
}

function parseJobItems(value) {
  if (!value) return [];
  let sourceItems = [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) {
      sourceItems = parsed
        .map((item) => typeof item === 'string' ? item : item.name || item.label || item.content || '')
        .map((item) => String(item).trim())
        .filter(Boolean);
    }
  } catch {
    // job_position 同时兼容 JSON 数组和普通文本。
  }

  if (!sourceItems.length) sourceItems = [String(value)];

  const listMarkerPattern = /^(?:(?:[1-9]|[1-9]\d)[、.．)）]|[（(](?:[1-9]|[1-9]\d)[)）]|[一二三四五六七八九十]+、)\s*/u;
  const headingPattern = /^[【\[]?\s*(?:工作职责|岗位职责|核心职责|职责描述|工作内容|岗位描述|职位描述|任职要求|岗位要求|职位要求|工作要求|招聘要求|任职资格|能力要求|硬性条件|软件条件|软性条件|加分项)\s*[】\]]?[：:]?\s*$/u;

  const items = sourceItems.flatMap((source) => {
    let normalized = String(source)
      .replace(/\r/g, '')
      .replace(/\u3000/g, ' ')
      .replace(/[ \t]+/g, ' ')
      .trim();
    const metadataBoundary = normalized.search(/(?:其他信息|行业要求|公司简介\s*[-—]*\s*公司简介|公司简介|公司介绍|关于我们)[：:]?/u);
    if (metadataBoundary >= 0) normalized = normalized.slice(0, metadataBoundary);

    normalized = normalized
      .replace(/\s*[●○◆◇■□▪▫▶►•]\s*/gu, '\n')
      .replace(
        /[【\[]?\s*(工作职责|岗位职责|核心职责|职责描述|工作内容|岗位描述|职位描述|任职要求|岗位要求|职位要求|工作要求|招聘要求|任职资格|能力要求|硬性条件|软件条件|软性条件|加分项)\s*[】\]]?[：:]?/gu,
        '\n$1\n'
      )
      .replace(
        /(^|[\s。；;！？!?])((?:(?:[1-9]|1\d|20)[、．]|(?:[1-9]|1\d|20)\.(?!\d)|[一二三四五六七八九十]+、)\s*)/gu,
        (_, boundary, marker) => `${boundary.trim()}\n${marker}`
      )
      .trim();

    if (!normalized) return [];

    return normalized
      .split(/\n+|[；;]/)
      .flatMap((line) => {
        const cleaned = line
          .replace(listMarkerPattern, '')
          .replace(/^[\s"'“”‘’\[\]【】（）(){}<>《》「」『』、,，:：;；.．·•\-—–]+|[\s"'“”‘’\[\]【】（）(){}<>《》「」『』、,，:：;；.．·•\-—–]+$/gu, '')
          .trim();
        if (!cleaned || headingPattern.test(cleaned)) return [];
        return (cleaned.match(/[^。！？!?]+[。！？!?]?/gu) || [cleaned])
          .map((item) => item
            .replace(/^[\s"'“”‘’\[\]【】（）(){}<>《》「」『』、,，:：;；.．·•\-—–]+|[\s"'“”‘’\[\]【】（）(){}<>《》「」『』、,，:：;；.．·•\-—–]+$/gu, '')
            .trim())
          .filter((item) => {
            const meaningfulText = item.replace(/[^\p{L}\p{N}]/gu, '');
            return meaningfulText.length >= 2 && !headingPattern.test(item);
          });
      });
  });

  // 过滤重复和残缺内容，并限制异常岗位文本撑满页面。
  return [...new Set(items)].slice(0, 20);
}

function parseJobTags(value) {
  if (Array.isArray(value)) {
    return [...new Set(value.map(String).map((item) => item.trim()).filter(Boolean))].slice(0, 20);
  }
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    if (Array.isArray(parsed)) {
      return [...new Set(parsed.map(String).map((item) => item.trim()).filter(Boolean))].slice(0, 20);
    }
  } catch {
    // 兼容旧数据中的逗号、顿号或竖线分隔文本。
  }
  return [...new Set(String(value)
    .split(/[,，、|\n]/)
    .map((item) => item.replace(/^[\s"'\[]+|[\s"'\]]+$/g, '').trim())
    .filter(Boolean))].slice(0, 20);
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
  const duties = parseJobItems(job.jd).map(cleanJobMarkup).filter(Boolean);
  const requirements = parseJobItems(job.requirements).map(cleanJobMarkup).filter(Boolean);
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
  result.requirements = requirements;
  result.required = skills;
  result.bonus = [];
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

const profileMatch = ref(0);
const hrCalibrated = ref(false);
const matchDimensions = reactive([]);
const matchedSkills = ref([]);
const missingSkills = ref([]);
const talentDiagnosis = ref(null);
const talentSkillCoverage = ref(0);
const expandedFunnelStages = ref([]);

function normalizeAssessmentScore(value, fallback = 70) {
  const number = Number(value);
  const resolved = Number.isFinite(number) ? number : Number(fallback);
  return Math.max(0, Math.min(100, Math.round(Number.isFinite(resolved) ? resolved : 70)));
}

function assessmentMetricStatus(score, target, pending = false) {
  if (pending) return { status: '待核验', statusClass: 'status-neutral' };
  const gap = score - target;
  if (gap >= 8) return { status: '优势', statusClass: 'status-strong' };
  if (gap >= 0) return { status: '达标', statusClass: 'status-pass' };
  if (gap >= -10) return { status: '可补强', statusClass: 'status-watch' };
  return { status: '风险', statusClass: 'status-risk' };
}

function assessmentMatchColor(score) {
  if (score >= 85) return '#67c23a';
  if (score >= 70) return '#409eff';
  if (score >= 60) return '#e6a23c';
  return '#f56c6c';
}

function normalizeEducationDisplay(value) {
  const text = String(value || '').trim();
  if (!text || /待补充|待核验|未识别|未知/.test(text)) return '';
  if (/本科及以上/.test(text)) return '本科及以上';
  if (/博士|硕士|研究生/.test(text)) return '本科及以上';
  if (/本科|学士/.test(text)) return '本科';
  return text;
}

const assessmentMetrics = computed(() => {
  const diagnosis = talentDiagnosis.value;
  if (!diagnosis) return [];
  const profile = diagnosis.profile || {};
  const radar = diagnosis.radar || {};
  const indicators = radar.indicators || [];
  const candidateValues = radar.candidate || [];
  const requirementValues = radar.requirement || [];
  const skillCoverage = talentSkillCoverage.value ?? profileMatch.value;
  const jobStandards = diagnosis.jobStandards || {};
  const jobStandardFor = (label) => String(jobStandards[label] || '\\');
  const savedMetrics = Array.isArray(diagnosis.assessmentMetrics) ? diagnosis.assessmentMetrics : [];
  const savedMetricMap = savedMetrics.reduce((map, item) => {
    if (item?.label) map[item.label] = item;
    return map;
  }, {});
  const baseScore = profileMatch.value || 0;
  const pickRadarMetric = (keywords, fallbackScore, fallbackTarget = 80) => {
    const index = indicators.findIndex((indicator) => keywords.some((keyword) => String(indicator?.name || '').includes(keyword)));
    return {
      score: normalizeAssessmentScore(candidateValues[index], fallbackScore),
      target: normalizeAssessmentScore(requirementValues[index], fallbackTarget),
    };
  };
  const education = pickRadarMetric(['学历', '专业'], Math.min(90, baseScore + 2), 80);
  const project = pickRadarMetric(['项目'], Math.max(68, baseScore - 2), 80);
  const experience = pickRadarMetric(['工作经验', '工作年限'], Math.max(65, baseScore - 6), 75);
  const coreSkill = pickRadarMetric(['核心技能'], skillCoverage, 88);
  const extraSkill = pickRadarMetric(['扩展技能'], skillCoverage, 75);
  const skill = {
    score: normalizeAssessmentScore(Math.round((coreSkill.score + extraSkill.score) / 2), skillCoverage),
    target: normalizeAssessmentScore(Math.round((coreSkill.target + extraSkill.target) / 2), 82),
  };
  const rawJobChangeCount = Number(diagnosis.stability?.jobChangeCount);
  const hasJobChangeCount = Number.isFinite(rawJobChangeCount) && rawJobChangeCount >= 0;
  const jobChangeCount = hasJobChangeCount ? Math.round(rawJobChangeCount) : null;
  const stability = {
    score: normalizeAssessmentScore(diagnosis.stability?.score ?? diagnosis.stabilityScore, Math.max(60, Math.min(82, baseScore - 8))),
    target: normalizeAssessmentScore(diagnosis.stability?.target, 75),
    pending: !hasJobChangeCount,
  };
  const educationDisplay = normalizeEducationDisplay(profile.education);
  const rows = [
    { name: '学历专业', ...education, jobStandard: jobStandardFor('学历专业'), candidateFact: educationDisplay || '学历、专业信息待补充' },
    { name: '项目经历', ...project, jobStandard: jobStandardFor('项目经历'), candidateFact: diagnosis.projects?.length ? `${diagnosis.projects.length}段相关项目，最高匹配${Math.max(...diagnosis.projects.map((item) => Number(item.match) || 0))}%` : '项目经历待补充' },
    { name: '工作年限', ...experience, jobStandard: jobStandardFor('工作年限'), candidateFact: profile.experience || '工作年限待补充' },
    { name: '稳定性', ...stability, jobStandard: jobStandardFor('稳定性'), candidateFact: stability.pending ? '跳槽公司数：待核验' : `跳槽公司数：${jobChangeCount}家` },
    { name: '专业技能', ...skill, jobStandard: jobStandardFor('专业技能'), candidateFact: diagnosis.skillTags?.length ? `识别${diagnosis.skillTags.length}项技能，覆盖率${skillCoverage}%` : `技能覆盖率${skillCoverage}%` },
  ];
  return rows.map((row) => {
    const saved = savedMetricMap[row.name] || {};
    const edited = saved.score !== undefined || saved.target !== undefined;
    const score = saved.score !== undefined ? normalizeAssessmentScore(saved.score, row.score) : row.score;
    const target = saved.target !== undefined ? normalizeAssessmentScore(saved.target, row.target) : row.target;
    return {
      ...row,
      jobStandard: saved.jobStandard || row.jobStandard,
      candidateFact: saved.candidateFact || row.candidateFact,
      score,
      target,
      baseScore: target,
      color: assessmentMatchColor(score),
      ...assessmentMetricStatus(score, target, row.pending && !edited),
    };
  });
});
const skillMatrixRows = computed(() => {
  const diagnosis = talentDiagnosis.value || {};
  const enterpriseSkills = Array.isArray(diagnosis.topSkills) ? diagnosis.topSkills : [];
  const normalizeDiagnosisSkills = (value) => (Array.isArray(value) ? value : [])
    .map((item) => typeof item === 'string' ? item : item?.name || item?.skill || item?.label)
    .map((item) => String(item || '').trim())
    .filter(Boolean);
  const fullMatch = normalizeDiagnosisSkills(diagnosis.fullMatch);
  const partialMatch = normalizeDiagnosisSkills(diagnosis.partialMatch);
  const noMatch = normalizeDiagnosisSkills(diagnosis.noMatch);
  const transferSkills = normalizeDiagnosisSkills(diagnosis.transferSkills);
  const fullSet = new Set(fullMatch.map(normalizeSkill));
  const partialSet = new Set(partialMatch.map(normalizeSkill));
  const transferSet = new Set(transferSkills.map(normalizeSkill));
  const matched = new Set(matchedSkills.value.map(normalizeSkill));
  const resumeSkillSet = new Set(parseJobTags(currentResume.value?.skills).map(normalizeSkill));
  const resumeSearchText = normalizeSkill([
    currentResume.value?.skills,
    currentResume.value?.projectExperience,
  ].filter(Boolean).join(' '));
  const projectText = normalizeSkill(currentResume.value?.projectExperience || '');
  const bonusSkillSet = new Set(result.bonus.map(normalizeSkill));
  const rows = [];
  const seen = new Set();
  const appendRow = (skill, index, source = null) => {
      if (!skill) return;
      const normalizedSkill = normalizeSkill(skill);
      if (!normalizedSkill || seen.has(normalizedSkill)) return;
      seen.add(normalizedSkill);
      const isMatched = matched.has(normalizedSkill) || fullSet.has(normalizedSkill);
      const isPartial = partialSet.has(normalizedSkill);
      const isTransfer = transferSet.has(normalizedSkill);
      const resumeHit = resumeSkillSet.has(normalizedSkill) || resumeSearchText.includes(normalizedSkill);
      const projectHit = projectText.includes(normalizedSkill);
      const requiredLevel = source
        ? Math.max(1, Math.min(5, Math.round(normalizeAssessmentScore(source.requirement, Math.max(60, 90 - index * 3)) / 20)))
        : bonusSkillSet.has(normalizedSkill) ? 3 : Math.max(3, 4 - Math.floor(index / 8));
      const candidateLevel = source
        ? Math.max(1, Math.min(5, Math.round(normalizeAssessmentScore(source.candidate, 40) / 20)))
        : isMatched ? (projectHit ? 5 : 4)
          : isPartial ? (projectHit ? 4 : 3)
            : isTransfer ? 3
              : (resumeHit ? 3 : 2);
      const gap = candidateLevel - requiredLevel;

      let status = '待提升';
      let statusClass = 'missing';
      if (gap > 0) {
        status = '超出要求';
        statusClass = 'exceed';
      } else if (gap === 0) {
        status = '匹配';
        statusClass = 'matched';
      } else if (gap === -1) {
        status = '基本匹配';
        statusClass = 'basic';
      }

      rows.push({
        skill,
        matched: isMatched,
        requiredLevel,
        candidateLevel,
        gap,
        status,
        statusClass,
      });
  };

  // 与企业端人才诊断保持同一口径：优先使用统一诊断结果，缺口行使用相同的默认等级。
  enterpriseSkills.forEach((item, index) => appendRow(item?.name || item?.skill, index, item));
  if (enterpriseSkills.length) {
    [...noMatch, ...missingSkills.value].forEach((skill, index) => appendRow(
      typeof skill === 'string' ? skill : skill?.name,
      enterpriseSkills.length + index,
      { requirement: 80, candidate: 40 },
    ));
  } else {
    fullMatch.forEach((skill, index) => appendRow(skill, index, { requirement: 90, candidate: 90 }));
    partialMatch.forEach((skill, index) => appendRow(skill, fullMatch.length + index, { requirement: 82, candidate: 68 }));
    transferSkills.forEach((skill, index) => appendRow(skill, fullMatch.length + partialMatch.length + index, { requirement: 72, candidate: 65 }));
    noMatch.forEach((skill, index) => appendRow(skill, fullMatch.length + partialMatch.length + transferSkills.length + index, { requirement: 80, candidate: 40 }));
    missingSkills.value.forEach((skill, index) => appendRow(skill, fullMatch.length + partialMatch.length + transferSkills.length + noMatch.length + index, { requirement: 80, candidate: 40 }));
  }
  return rows;
});

const coveredSkillCount = computed(() => skillMatrixRows.value.filter((item) => item.gap >= -1).length);

function formatSkillGap(gap) {
  if (gap > 0) return `+${gap}`;
  return String(gap);
}
const skillCoveragePercent = computed(() => {
  const total = skillMatrixRows.value.length;
  return total ? Math.round(coveredSkillCount.value / total * 100) : 0;
});
const projectEvidenceSkills = computed(() => {
  if (!talentDiagnosis.value?.projects?.length) return [];
  return skillMatrixRows.value
    .filter((item) => item.candidateLevel >= 4)
    .map((item) => item.skill)
    .slice(0, 3);
});
const skillFunnelStages = computed(() => {
  const requiredSkills = skillMatrixRows.value.map((item) => item.skill);
  if (!requiredSkills.length) return [];
  const matched = skillMatrixRows.value.filter((item) => item.gap >= -1).map((item) => item.skill);
  const missing = skillMatrixRows.value.filter((item) => item.gap < -1).map((item) => item.skill);
  const maxCount = Math.max(requiredSkills.length, 1);
  const stages = [
    {
      key: 'required',
      label: '岗位要求',
      count: requiredSkills.length,
      skills: requiredSkills,
      emptyText: '暂无岗位技能要求',
      tone: 'required',
    },
    {
      key: 'matched',
      label: '简历命中',
      count: matched.length,
      skills: matched,
      emptyText: '简历暂未命中技能',
      tone: 'matched',
    },
    {
      key: 'project',
      label: '项目证据',
      count: projectEvidenceSkills.value.length,
      skills: projectEvidenceSkills.value,
      emptyText: '暂无明确项目证据',
      tone: 'project',
    },
    {
      key: 'missing',
      label: '建议补齐',
      count: missing.length,
      skills: missing,
      emptyText: '技能已全部覆盖',
      tone: 'missing',
    },
  ];

  return stages.map((stage) => {
    const expanded = expandedFunnelStages.value.includes(stage.key);
    const total = stage.skills.length;
    return {
      ...stage,
      skills: expanded ? stage.skills : stage.skills.slice(0, 5),
      expanded,
      hasMore: total > 5,
      moreCount: Math.max(0, total - 5),
      width: Math.max(14, Math.round(stage.count / maxCount * 100)),
    };
  });
});

function toggleFunnelStage(stageKey) {
  expandedFunnelStages.value = expandedFunnelStages.value.includes(stageKey)
    ? expandedFunnelStages.value.filter((key) => key !== stageKey)
    : [...expandedFunnelStages.value, stageKey];
}
const coverageHoverType = ref('');
const coverageTooltipPosition = reactive({ x: 0, y: 0 });
const coverageTooltipSkills = computed(() => (
  coverageHoverType.value === 'matched' ? matchedSkills.value : missingSkills.value
));

function handleCoverageHover(event) {
  const rect = event.currentTarget.getBoundingClientRect();
  const offsetX = event.clientX - rect.left;
  const offsetY = event.clientY - rect.top;
  const centerX = rect.width / 2;
  const centerY = rect.height / 2;
  const distance = Math.hypot(offsetX - centerX, offsetY - centerY);
  if (distance < rect.width * .31) {
    coverageHoverType.value = '';
    return;
  }
  const clockwiseAngleFromTop = (Math.atan2(offsetY - centerY, offsetX - centerX) * 180 / Math.PI + 450) % 360;
  coverageHoverType.value = clockwiseAngleFromTop < skillCoveragePercent.value * 3.6 ? 'matched' : 'missing';
  coverageTooltipPosition.x = Math.min(rect.width + 12, offsetX + 18);
  coverageTooltipPosition.y = Math.max(8, Math.min(rect.height - 92, offsetY - 42));
}
const skillHoverDetails = computed(() => ({
  required: [...new Set([...matchedSkills.value, ...missingSkills.value])],
  owned: matchedSkills.value,
  missing: missingSkills.value,
}));

function dimensionHoverDetails(item) {
  const requiredSkills = skillHoverDetails.value.required;
  const projectText = normalizeSkill(currentResume.value?.projectExperience || '');
  const projectCovered = requiredSkills.filter((skill) => projectText.includes(normalizeSkill(skill)));
  const projectMissing = requiredSkills.filter((skill) => !projectText.includes(normalizeSkill(skill)));
  const targetPositions = parseJobTags(currentResume.value?.targetPositions);
  const resumeSkills = parseJobTags(currentResume.value?.skills);
  const gapPercent = Math.max(0, 100 - Number(item.score || 0));

  switch (item.name) {
    case '必备技能':
      return [
        { label: '岗位需要', values: requiredSkills, text: '岗位暂未提取到技能标签' },
        { label: '当前已拥有', tone: 'owned', values: matchedSkills.value, text: '暂未匹配到岗位必备技能' },
        { label: '还需学习', tone: 'missing', values: missingSkills.value, text: '岗位必备技能已全部覆盖' },
      ];
    case '项目经验':
      return [
        { label: '岗位项目需要', values: requiredSkills, text: '以岗位职责中的项目场景为准' },
        { label: '项目中已体现', tone: 'owned', values: projectCovered, text: '当前项目经历暂未体现岗位技能' },
        { label: '建议补充实践', tone: 'missing', values: projectMissing, text: '项目技能覆盖较完整' },
      ];
    case '工作经验':
      return [
        { label: '岗位要求', values: [], text: result.experience || '以岗位要求为准' },
        { label: '简历现状', tone: 'owned', values: [], text: `${currentResume.value?.workYears ?? 0} 年工作经验` },
        { label: '当前差距', tone: 'missing', values: [], text: gapPercent ? `仍需提升约 ${gapPercent}% 的经验匹配度` : '工作经验已满足要求' },
      ];
    case '学历要求':
      return [
        { label: '岗位要求', values: [], text: result.education || '以岗位要求为准' },
        { label: '简历现状', tone: 'owned', values: [], text: currentResume.value?.education || '简历未填写学历' },
        { label: '可补强方向', tone: 'missing', values: [], text: gapPercent ? '可通过认证、作品集和项目成果增强证明' : '学历要求已满足' },
      ];
    case '岗位方向':
      return [
        { label: '当前岗位方向', values: [currentJobName.value, ...requiredSkills.slice(0, 4)].filter(Boolean), text: '以岗位名称和职责为准' },
        { label: '个人求职方向', tone: 'owned', values: targetPositions, text: '简历暂未填写目标岗位' },
        { label: '可迁移能力', tone: 'missing', values: resumeSkills.slice(0, 6), text: '可通过学习计划补充方向技能' },
      ];
    default:
      return [{ label: '当前评估', values: [], text: `当前匹配度 ${item.score}%` }];
  }
}
const currentMatchId = ref(null);
const backendPlan = ref(null);
const jobExploreDialog = ref(false);
const stageJobRecommendations = ref([]);
let matchRequestSequence = 0;

async function updateResumeMatch(forceRecompute = false) {
  if (!currentResumeId.value || !currentJobId.value) return;
  const sequence = ++matchRequestSequence;
  try {
    let response = forceRecompute
      ? null
      : await getLatestCandidateMatch({
        resumeId: currentResumeId.value,
        jobId: currentJobId.value,
      });
    if (!response?.data) {
      response = await computeCandidateMatch({
        resumeId: currentResumeId.value,
        jobId: currentJobId.value,
        regeneratePlan: true,
      });
    }
    if (sequence !== matchRequestSequence) return;
    const data = response.data || {};
    currentMatchId.value = data.matchId;
    profileMatch.value = Number(data.compositeScore || 0);
    matchedSkills.value = Array.isArray(data.matchedSkills) ? data.matchedSkills : [];
    missingSkills.value = Array.isArray(data.missingSkills) ? data.missingSkills : [];
    const comparableDimensions = (data.dimensionScores || [])
      .filter((item) => item && item.available !== false);
    matchDimensions.splice(0, matchDimensions.length, ...comparableDimensions);
    backendPlan.value = data.plan || null;

    // 诊断复用企业人才管理的 TalentService 口径（已投递岗位读同一份快照）；
    // CandidateMatchService 仍负责学习计划与成长进度，两者职责分开。
    try {
      const talentResponse = await getCandidateTalentDiagnosis({
        resumeId: currentResumeId.value,
        jobId: currentJobId.value,
      });
      if (sequence !== matchRequestSequence) return;
      const talentData = talentResponse?.data || {};
      const diagnosis = talentData.diagnosis || null;
      hrCalibrated.value = Boolean(diagnosis && talentData.hrCalibrated);
      if (diagnosis) {
        talentDiagnosis.value = diagnosis;
        talentSkillCoverage.value = Number(talentData.skillCoverage || 0);
        const normalizeDiagnosisItems = (items) => (Array.isArray(items) ? items : [])
          .map((item) => typeof item === 'string' ? item : item?.name || item?.skill || item?.label)
          .filter(Boolean);
        const fullMatch = normalizeDiagnosisItems(diagnosis.fullMatch);
        const partialMatch = normalizeDiagnosisItems(diagnosis.partialMatch);
        const noMatch = Array.isArray(diagnosis.noMatch)
          ? diagnosis.noMatch.map((item) => typeof item === 'string' ? item : item?.name).filter(Boolean)
          : [];
        matchedSkills.value = [...new Set([...fullMatch, ...partialMatch])];
        missingSkills.value = noMatch;
        const enterpriseDimensions = Array.isArray(diagnosis.dimensions)
          ? diagnosis.dimensions.map((item) => ({ name: item.label, score: Number(item.value || 0), available: true }))
          : [];
        if (enterpriseDimensions.length) {
          matchDimensions.splice(0, matchDimensions.length, ...enterpriseDimensions);
        }
        const machineScore = Number(talentData.machineScore ?? diagnosis.matchScore);
        if (Number.isFinite(machineScore)) profileMatch.value = Math.round(machineScore);
      }
    } catch {
      // 聚类岗位暂不可用时保留原求职者匹配结果。
      talentDiagnosis.value = null;
      talentSkillCoverage.value = skillCoveragePercent.value;
    }
    localStorage.setItem('candidate-match-selection', JSON.stringify({
      jobId: currentJobId.value,
      resumeId: currentResumeId.value,
      matchId: currentMatchId.value,
    }));
    await showStageJobRecommendations();
  } catch (error) {
    if (sequence === matchRequestSequence) {
      const detail = error?.message && !/timeout|Network Error|Request failed/i.test(error.message)
        ? `：${error.message}`
        : '';
      ElMessage.error(`后端匹配计算失败${detail}，请稍后重试`);
    }
  }
}

async function showStageJobRecommendations() {
  if (!currentMatchId.value) return;
  const planItems = Array.isArray(backendPlan.value?.items) ? backendPlan.value.items : [];
  const stageGroups = new Map();
  planItems.forEach((item) => {
    if (!stageGroups.has(item.stageNo)) stageGroups.set(item.stageNo, []);
    stageGroups.get(item.stageNo).push(item);
  });
  const completedStages = [...stageGroups.entries()]
    .filter(([, items]) => items.length && items.every((item) => Number(item.progress) >= 100))
    .map(([stageNo]) => stageNo);
  if (!completedStages.length) return;
  const promptKey = `candidate-stage-job-prompt:${currentMatchId.value}:${completedStages.join('-')}`;
  if (sessionStorage.getItem(promptKey)) return;

  const waitingMessage = ElMessage({
    type: 'info',
    message: '阶段学习成果已同步，正在重新匹配更适合你的岗位，请耐心等待…',
    duration: 0,
    showClose: true,
  });
  try {
    const response = await getStageJobRecommendations(currentMatchId.value, { limit: 5 });
    const recommendations = Array.isArray(response.data) ? response.data : [];
    sessionStorage.setItem(promptKey, '1');
    if (!recommendations.length) return;
    stageJobRecommendations.value = recommendations;
    jobExploreDialog.value = true;
  } catch {
    // 推荐属于辅助功能，失败时不影响当前匹配结果展示。
  } finally {
    waitingMessage.close();
  }
}

function switchToRecommendedJob(item) {
  const job = jobOptions.value.find((option) => String(option.id) === String(item.jobId))
    || { ...item.job, id: item.jobId, name: item.job?.title || '推荐岗位' };
  jobExploreDialog.value = false;
  applyDatabaseJob(job);
  saveMatchSelection();
  ElMessage.success(`已切换到「${job.name}」，正在生成新的匹配结果和学习计划`);
  document.getElementById('match-results')?.scrollIntoView({ behavior: 'smooth' });
}
const matchVerdict = computed(() => {
  if (profileMatch.value >= 85) return '匹配良好，建议投递';
  if (profileMatch.value >= 75) return '基本匹配，建议补齐短板';
  return '匹配度较低，建议加强学习';
});
const matchSummary = computed(() =>
  `「${currentJobName.value}」与「${currentResumeName.value}」的综合匹配度为 ${profileMatch.value}%。岗位技能已匹配 ${matchedSkills.value.length} 项、待补齐 ${missingSkills.value.length} 项；经验和学历仅在岗位明确设置要求时参与计算。`
);
const finalMatchPrediction = computed(() => Math.min(95, profileMatch.value + 8));
const strongestAbilities = computed(() => {
  const evidenceMap = {
    必备技能: matchedSkills.value.length
      ? `简历已覆盖 ${matchedSkills.value.length} 项岗位技能`
      : '暂未形成明确的技能匹配证据',
    项目经验: currentResume.value?.projectExperience
      ? '简历中已有项目经历，可继续补充量化成果'
      : '需要通过实践项目建立能力证据',
    工作经验: `${currentResume.value?.workYears ?? 0} 年工作经历已参与岗位评估`,
    学历要求: currentResume.value?.education || '简历暂未填写学历信息',
    岗位方向: parseJobTags(currentResume.value?.targetPositions).length
      ? `求职方向：${parseJobTags(currentResume.value?.targetPositions).join('、')}`
      : '建议补充明确的目标岗位方向',
  };
  return [...matchDimensions]
    .sort((left, right) => right.score - left.score)
    .slice(0, 3)
    .map((item) => ({ ...item, evidence: evidenceMap[item.name] || '该维度具备一定匹配基础' }));
});

const improvementPriorities = computed(() => {
  const actionMap = {
    必备技能: missingSkills.value.length
      ? `优先学习 ${missingSkills.value.slice(0, 3).join('、')}，并完成对应练习`
      : '通过进阶练习和项目应用巩固现有技能',
    项目经验: '完成一个与岗位场景一致的可运行项目，记录难点、方案和量化结果',
    工作经验: '用完整的需求、开发、测试和复盘流程补充可验证的工程经历',
    学历要求: '使用专业认证、作品集和项目成果增强岗位胜任证明',
    岗位方向: `梳理${currentJobName.value}的典型职责、业务场景和面试重点`,
  };
  return [...matchDimensions]
    .sort((left, right) => left.score - right.score)
    .slice(0, 3)
    .map((item, index) => ({
      ...item,
      targetScore: Math.min(90, Math.max(70, item.score + 20)),
      action: actionMap[item.name] || '完成对应专项学习并形成可验证成果',
      impact: index === 0 ? '最高优先级 · 对综合匹配度影响最大' : `第 ${index + 1} 优先级 · 建议阶段性补强`,
    }));
});
const gapSuggestion = computed(() => {
  if (missingSkills.value.length) {
    return `建议优先补齐 ${missingSkills.value.slice(0, 3).join('、')}，并在项目经历中补充对应实践证据。`;
  }
  if (!currentResume.value?.projectExperience) {
    return '岗位技能已覆盖，建议补充与目标岗位相关的项目经历，增强能力证明。';
  }
  return '当前基础条件与岗位要求较匹配，建议继续完善可量化的项目成果和面试案例。';
});

async function refreshProfileMatch() {
  await updateResumeMatch(true);
  ElMessage.success(`已重新匹配，当前匹配度为 ${profileMatch.value}%`);
}

async function runMatch() {
  await updateResumeMatch(true);
  ElMessage.success(`「${currentJobName.value}」与「${currentResumeName.value}」技能匹配完成，匹配度 ${profileMatch.value}%`);
  document.getElementById('match-results')?.scrollIntoView({ behavior: 'smooth' });
}

const learningPlanWeeks = computed(() => Number(backendPlan.value?.totalWeeks || 6));

const backendLearningPlan = computed(() => {
  const items = Array.isArray(backendPlan.value?.items) ? backendPlan.value.items : [];
  const groups = new Map();
  items.forEach((item) => {
    const key = `${item.stageNo}-${item.stageName}`;
    if (!groups.has(key)) groups.set(key, []);
    groups.get(key).push(item);
  });
  return [...groups.values()].map((stageItems) => {
    const weeks = stageItems.map((item) => Number(item.weekNo || 1));
    const firstWeek = Math.min(...weeks);
    const lastWeek = Math.max(...weeks);
    return {
      period: firstWeek === lastWeek ? `第 ${firstWeek} 周` : `第 ${firstWeek}-${lastWeek} 周`,
      title: stageItems[0].stageName,
      goal: stageItems.map((item) => item.description).filter(Boolean)[0] || '完成本阶段学习任务。',
      tasks: stageItems.map((item) => item.taskName),
      resources: stageItems.map((item) => ({
        id: item.id,
        title: item.resourceTitle || item.taskName,
        type: item.resourceType || '课程',
        description: item.description,
        status: item.status,
        progress: item.progress,
        keyword: item.resourceKeyword,
        url: item.resourceUrl,
        cover: item.resourceCover,
        icon: item.resourceType === '实战' ? 'fas fa-laptop-code'
          : item.resourceType === '专题' ? 'fas fa-layer-group' : 'fas fa-book-open',
      })),
    };
  });
});
function learningStatus(stageIndex, resourceIndex) {
  const status = backendLearningPlan.value[stageIndex]?.resources[resourceIndex]?.status;
  if (status === 'completed') return 'completed';
  if (status === 'learning') return 'learning';
  return 'new';
}

function learningButtonText(stageIndex, resourceIndex) {
  const status = learningStatus(stageIndex, resourceIndex);
  if (status === 'completed') return '已完成';
  if (status === 'learning') return '继续学习';
  return '加入学习';
}

async function enterCourse(stageIndex, resourceIndex, resource) {
  const key = String(resource.id);
  if (resource.status === 'not_started') {
    const response = await updateCandidateLearningItem(resource.id, { status: 'learning', progress: 0 });
    backendPlan.value = response.data;
  }
  const courseMeta = JSON.parse(localStorage.getItem('candidate-course-meta') || '{}');
  courseMeta[key] = {
    title: resource.title,
    type: resource.type,
    stage: backendLearningPlan.value[stageIndex].title,
    description: resource.description,
    planItemId: resource.id,
    progress: resource.progress,
    status: resource.status,
    resourceKeyword: resource.keyword,
    resourceTitle: resource.title,
    resourceUrl: resource.url,
    resourceCover: resource.cover,
  };
  localStorage.setItem('candidate-course-meta', JSON.stringify(courseMeta));
  router.push({ name: 'CandidateCourseLearning', params: { key } });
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

.job-option__title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.job-source-badge {
  flex: none;
  padding: 1px 7px;
  border-radius: 999px;
  font-size: 11px;
  font-style: normal;
  font-weight: 600;
  color: #6b7c85;
  background: #eef3f5;
}

.job-source-badge.is-enterprise {
  color: #0f6b5c;
  background: #e2f4ef;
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

.job-overview {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  grid-template-rows: repeat(2, minmax(58px, 1fr));
  box-sizing: border-box;
  width: 100%;
  margin: 0;
  padding: 0;
  color: #294957;
  font-family: inherit;
  font-size: 14px;
  font-weight: 400;
  background: #f6fafb;
  border: 1px solid #dce9ec;
  border-radius: 8px;
  overflow: hidden;
}

.job-overview span {
  display: flex;
  align-items: center;
  min-width: 0;
  padding: 12px 14px;
  line-height: 1.65;
  overflow-wrap: anywhere;
}

.job-overview span:not(:nth-child(3n + 1)) {
  border-left: 1px solid #dce9ec;
}

.job-overview span:nth-child(n + 4) {
  border-top: 1px solid #dce9ec;
}

.job-content-sections {
  display: grid;
  grid-template-columns: 1fr;
  gap: 14px;
  margin-top: 18px;
}

.result-block {
  min-width: 0;
  padding: 0;
  margin: 0;
  background: transparent;
  border: 0;
}

.result-block h3 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin: 0 0 14px;
  font-size: 16px;
}

.result-block h3 > span {
  display: inline-flex;
  align-items: center;
}

.result-block h3 button {
  border: 0;
  background: none;
  color: #0e8297;
  cursor: pointer;
}

.result-block ol {
  display: grid;
  gap: 9px;
  list-style: none;
  margin: 0;
  padding: 0;
  color: #526b76;
  line-height: 1.65;
}

.result-block ol li {
  position: relative;
  padding: 11px 14px 11px 38px;
  background: #fff;
  border: 1px solid #e7eef0;
  border-radius: 9px;
}

.result-block ol li::before {
  content: "";
  position: absolute;
  top: 18px;
  left: 17px;
  width: 7px;
  height: 7px;
  background: #19a0b5;
  border-radius: 50%;
}

.narrative-block h3 {
  justify-content: flex-start;
}

.narrative-content {
  padding: 18px 20px 8px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 14px;
}

.content-label {
  display: inline-flex;
  padding: 7px 12px;
  margin-bottom: 8px;
  color: #08778b;
  font-size: 14px;
  font-weight: 700;
  background: #e8f8fa;
  border-radius: 8px;
}

.requirement-label {
  color: #5269a8;
  background: #eef2ff;
}

.narrative-block ol {
  display: block;
  padding-left: 25px;
  color: #52647c;
  line-height: 1.8;
  list-style: decimal;
}

.narrative-block ol li {
  padding: 10px 0;
  background: transparent;
  border: 0;
  border-radius: 0;
}

.narrative-block ol li::before {
  content: none;
}

.empty-content {
  margin: 0;
  color: #9aabb2;
  font-size: 14px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
}

.tags span {
  position: relative;
  display: inline-flex;
  align-items: center;
  padding: 7px 34px 7px 24px;
  background: #fff;
  color: #08778b;
  border: 1px solid #dcecef;
  border-radius: 999px;
  font-size: 14px;
  cursor: default;
}

.tags span::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 12px;
  transform: translateY(-50%);
  width: 6px;
  height: 6px;
  background: #19a0b5;
  border-radius: 50%;
}

.tags.bonus span {
  background: #fff;
  color: #a76300;
  border-color: #f0e3c3;
}

.tags.bonus span::before {
  background: #e1a42d;
}

.tags i {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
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
  grid-template-columns: minmax(0, .92fr) minmax(0, 1.08fr);
  gap: 20px;
  margin-top: 20px;
}

.diagnosis-board {
  margin-top: 20px;
  overflow: hidden;
  border: 1px solid #dce8ec;
  border-radius: 14px;
  background: #fff;
}

.diagnosis-summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  border-bottom: 1px solid #e4edef;
  background: #f8fbfc;
}

.diagnosis-summary > div {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 2px 14px;
  padding: 18px 22px;
}

.diagnosis-summary > div:not(:last-child) {
  border-right: 1px solid #e4edef;
}

.diagnosis-summary span {
  color: #607781;
  font-size: 13px;
}

.diagnosis-summary strong {
  grid-row: span 2;
  color: #0b8298;
  font-size: 26px;
}

.diagnosis-summary small {
  max-width: 220px;
  overflow: hidden;
  color: #8a9ba2;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.diagnosis-table > header,
.diagnosis-row {
  display: grid;
  grid-template-columns: 82px 150px minmax(0, 1fr) 70px;
  align-items: center;
  gap: 16px;
}

.diagnosis-table > header {
  padding: 11px 22px;
  color: #87989f;
  background: #fbfcfd;
  font-size: 12px;
}

.diagnosis-row {
  min-height: 72px;
  margin: 0 22px;
  border-top: 1px solid #edf2f3;
}

.diagnosis-row > span:first-child b {
  display: inline-block;
  min-width: 36px;
  padding: 4px 7px;
  border-radius: 5px;
  color: #0b8298;
  background: #eaf7f9;
  text-align: center;
  font-size: 12px;
}

.diagnosis-row > span:nth-child(2) {
  display: grid;
  gap: 4px;
  color: #2e505c;
}

.diagnosis-row small {
  color: #91a0a6;
}

.diagnosis-row p {
  margin: 0;
  color: #5f747d;
  font-size: 13px;
  line-height: 1.55;
}

.target-score {
  color: #168b72;
  text-align: right;
  font-weight: 700;
}

.diagnosis-note {
  margin: 0;
  padding: 12px 22px;
  color: #70838b;
  background: #f8fbfc;
  font-size: 12px;
}

.diagnosis-note i {
  margin-right: 6px;
  color: #0e8fa8;
}

.ability-analysis > article {
  position: relative;
  padding: 24px;
  overflow: hidden;
  border: 1px solid #dce9ed;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(26, 76, 91, 0.06);
}

.ability-analysis > article::before {
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a085, #2fc5b2);
  content: '';
}

.ability-analysis > .priority-panel::before {
  background: linear-gradient(90deg, #0e8fa8, #55b9d1);
}

.ability-analysis h3 {
  margin: 0 0 20px;
  color: #173f4d;
  font-size: 17px;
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
  grid-template-columns: minmax(390px, 0.82fr) minmax(560px, 1.18fr);
  grid-template-areas:
    "overview details"
    "funnel matrix";
  grid-template-rows: minmax(380px, auto) minmax(360px, auto);
  align-items: stretch;
  gap: 18px;
  padding: 18px;
  background: linear-gradient(135deg, #f4fbfc, #edf8f9);
  border: 1px solid #d9ecef;
}

.skill-funnel-card,
.score-module-card {
  box-sizing: border-box;
  height: 100%;
  min-width: 0;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #dcebed;
  border-radius: 13px;
}

.funnel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.funnel-heading small {
  color: #0e8297;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.4px;
}

.funnel-heading h3 {
  margin: 0;
  color: #17485b;
  font-size: 18px;
}

.funnel-heading span {
  flex: 0 0 auto;
  color: #71858e;
  font-size: 13px;
}

.funnel-heading b {
  margin-left: 4px;
  color: #0e8297;
  font-size: 18px;
}

.skill-funnel {
  display: grid;
  gap: 10px;
  min-height: 250px;
  padding: 2px 0;
}

.funnel-stage {
  display: grid;
  grid-template-columns: 88px minmax(0, 1fr);
  gap: 8px 12px;
  align-items: center;
  min-height: 50px;
}

.funnel-stage__meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.funnel-stage__meta span {
  color: #617781;
  font-size: 11px;
  font-weight: 800;
}

.funnel-stage__meta strong {
  color: #17485b;
  font-size: 15px;
  line-height: 1.15;
}

.funnel-bar-track {
  position: relative;
  height: 30px;
  overflow: hidden;
  background: #eef6f8;
  border: 1px solid #e0edf0;
  border-radius: 8px;
}

.funnel-bar-track i {
  position: absolute;
  top: 0;
  left: 0;
  display: block;
  height: 100%;
  min-width: 36px;
  border-radius: inherit;
  transition: width .35s ease;
}

.funnel-stage.required .funnel-bar-track i {
  background: linear-gradient(90deg, #0e8297, #28b4a6);
}

.funnel-stage.matched .funnel-bar-track i {
  background: linear-gradient(90deg, #3b8fb8, #7fc9d5);
}

.funnel-stage.project .funnel-bar-track i {
  background: linear-gradient(90deg, #8b7ad8, #b7a9ef);
}

.funnel-stage.missing .funnel-bar-track i {
  background: linear-gradient(90deg, #f08a24, #f7bf6a);
}

.funnel-skills {
  grid-column: 2;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  min-width: 0;
}

.funnel-skills span,
.funnel-skills em {
  max-width: 100%;
  padding: 3px 7px;
  overflow: hidden;
  color: #5a7079;
  font-size: 10px;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: #f7fbfc;
  border: 1px solid #e2ecee;
  border-radius: 999px;
}

.funnel-skills em {
  color: #8a9aa1;
  font-style: normal;
  background: #fbfcfd;
}
.funnel-expand-button {
  flex: 0 0 auto;
  padding: 3px 7px;
  color: #1684a0;
  font-size: 10px;
  line-height: 1.2;
  white-space: nowrap;
  background: #eef8fb;
  border: 1px solid #c9e8ee;
  border-radius: 999px;
  cursor: pointer;
}
.funnel-expand-button:hover {
  color: #0e6176;
  background: #e2f3f7;
}

.funnel-summary {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 12px;
}

.funnel-summary div {
  min-width: 0;
  padding: 9px 11px;
  background: #f7fbfc;
  border: 1px solid #e1ecef;
  border-radius: 8px;
}

.funnel-summary span {
  display: block;
  margin-bottom: 3px;
  color: #71858e;
  font-size: 10px;
}

.funnel-summary strong {
  display: block;
  overflow: hidden;
  color: #294d5b;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.assessment-overview-card { grid-area: overview; }
.assessment-detail-card { grid-area: details; }
.skill-funnel-card { grid-area: funnel; }
.skill-matrix-card { grid-area: matrix; }

.skill-matrix-card,
.skill-coverage-card,
.match-insight-card {
  display: flex;
  flex-direction: column;
}

.comparison-workspace {
  gap: 16px;
}

.job-resume-comparison {
  position: relative;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.job-resume-comparison::after {
  content: "⇄";
  position: absolute;
  z-index: 3;
  top: 76px;
  left: 50%;
  display: grid;
  width: 38px;
  height: 38px;
  color: #fff;
  font-size: 19px;
  font-weight: 800;
  background: linear-gradient(135deg, #1192a7, #6670d8);
  border: 5px solid #f3f8f9;
  border-radius: 50%;
  place-items: center;
  transform: translateX(-50%);
  box-shadow: 0 7px 18px rgba(38, 93, 112, .2);
}

.comparison-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  height: 760px;
  padding: 22px 20px 18px;
  overflow: hidden;
}

.comparison-panel::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #0f91a6, #31b8b1);
}

.resume-content-panel::before {
  background: linear-gradient(90deg, #6170d8, #8d79dd);
}

.comparison-panel .panel-head {
  margin-bottom: 14px;
}

.comparison-panel .panel-head small {
  color: #78909a;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.2px;
}

.comparison-panel .panel-head h2 {
  margin: 4px 0 0;
  color: #193947;
  font-size: 22px;
}

.comparison-badge {
  padding: 7px 11px;
  font-size: 12px;
  font-weight: 700;
  border-radius: 999px;
}

.job-badge { color: #08778b; background: #e7f8fa; }
.resume-badge { color: #5963bd; background: #f0efff; }

.comparison-identity {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 68px;
  padding: 12px 14px;
  margin-bottom: 14px;
  background: linear-gradient(135deg, #eff9fa, #f8fcfc);
  border: 1px solid #d9ecef;
  border-radius: 13px;
}

.resume-identity {
  background: linear-gradient(135deg, #f4f3ff, #fafaff);
  border-color: #e3e1f7;
}

.identity-icon {
  display: grid;
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  color: #0e8da1;
  background: #fff;
  border-radius: 11px;
  place-items: center;
  box-shadow: 0 5px 13px rgba(25, 85, 100, .1);
}

.resume-identity .identity-icon { color: #6972cf; }
.comparison-identity > div { min-width: 0; }
.comparison-identity strong { display: block; color: #203c49; font-size: 16px; }
.comparison-identity small { display: block; margin-top: 5px; color: #78909a; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.comparison-scroll {
  flex: 1;
  min-height: 0;
  padding-right: 6px;
  overflow-y: auto;
  scrollbar-color: #c9dadd transparent;
  scrollbar-width: thin;
}

.compare-section {
  padding: 15px;
  margin-bottom: 12px;
  background: #fbfdfd;
  border: 1px solid #e4edef;
  border-radius: 13px;
}

.resume-content-panel .compare-section { background: #fcfcff; border-color: #e8e7f3; }
.compare-section-title { display: flex; align-items: center; gap: 10px; margin-bottom: 13px; }
.compare-section-title > span { display: grid; width: 28px; height: 28px; color: #0e879b; font-size: 11px; font-weight: 800; background: #e6f6f8; border-radius: 8px; place-items: center; }
.resume-content-panel .compare-section-title > span { color: #626bc3; background: #eeedff; }
.compare-section-title h3 { margin: 0; color: #294652; font-size: 15px; }
.compare-section-title small { display: block; margin-top: 2px; color: #92a2a9; font-size: 11px; }

.fact-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.fact-grid > div { min-width: 0; padding: 10px 12px; background: #fff; border: 1px solid #e5eef0; border-radius: 9px; }
.fact-grid small { display: block; color: #8a9ba3; font-size: 11px; }
.fact-grid strong { display: block; margin-top: 4px; color: #274451; font-size: 13px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.resume-facts > div { border-color: #e8e7f4; }

.compare-copy-block { padding: 12px 13px; background: #fff; border: 1px solid #e5edef; border-left: 3px solid #24a6b4; border-radius: 9px; }
.compare-copy-block + .compare-copy-block { margin-top: 9px; }
.compare-copy-block > b, .skill-compare-row > b, .resume-summary > b { color: #294651; font-size: 13px; }
.compare-copy-block ol { margin: 8px 0 0; padding-left: 19px; color: #58707a; font-size: 12px; line-height: 1.7; }
.requirement-copy { border-left-color: #6d7bd1; }
.resume-copy { border-left-color: #7880d5; }
.resume-copy p, .resume-summary p { margin: 8px 0 0; color: #58707a; font-size: 12px; line-height: 1.75; white-space: pre-line; }
.project-copy { border-left-color: #25a7ae; }
.empty-copy { margin: 8px 0 0; color: #a1afb5 !important; font-size: 12px; }

.skill-compare-row + .skill-compare-row { margin-top: 12px; }
.skill-compare-row .tags, .resume-skill-tags { margin-top: 8px; }
.resume-skill-tags span { color: #5964bd; background: #f0efff; border-color: #dfddf6; }
.resume-summary { padding-top: 12px; margin-top: 13px; border-top: 1px dashed #dfe4eb; }

.comparison-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 14px 16px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 14px;
  box-shadow: 0 7px 22px rgba(23, 70, 83, .06);
}

.comparison-footer > p { display: flex; align-items: center; gap: 10px; margin: 0; color: #6c818a; font-size: 12px; }
.comparison-footer > p i { display: grid; flex: 0 0 32px; width: 32px; height: 32px; color: #0d8ba0; background: #eaf8fa; border-radius: 9px; place-items: center; }
.comparison-footer > p b { display: block; margin-bottom: 2px; color: #294651; font-size: 13px; }
.comparison-footer > div { display: flex; align-items: center; gap: 9px; flex: 0 0 auto; }
.comparison-footer button { min-height: 42px; padding: 0 16px; border: 0; border-radius: 9px; cursor: pointer; }
.comparison-footer .match-action-btn { width: auto; min-width: 178px; padding: 0 18px; margin: 0; }

.assessment-overview-card,
.assessment-detail-card {
  display: flex;
  flex-direction: column;
}

.assessment-overview-card .evaluation-card-head > span b {
  margin-left: 3px;
  color: #348ff2;
  font-size: 18px;
}

.assessment-dimensions {
  display: grid;
  gap: 13px;
  flex: 1;
}

.assessment-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 10px;
  min-height: 210px;
  color: #8194a3;
  font-size: 12px;
}

.assessment-empty i { color: #0e8297; font-size: 20px; }
.assessment-empty--table { min-width: 700px; min-height: 230px; }

.assessment-dimension__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.assessment-dimension__top strong {
  color: #344b5f;
  font-size: 13px;
}

.assessment-dimension__top b {
  font-size: 16px;
  font-variant-numeric: tabular-nums;
}

.assessment-dimension__track {
  position: relative;
  height: 8px;
  overflow: visible;
  background: #eaf0f5;
  border-radius: 99px;
}

.assessment-dimension__track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  transition: width .35s ease;
}

.assessment-dimension__track em {
  position: absolute;
  top: -4px;
  width: 2px;
  height: 16px;
  background: #11b8bd;
  border-radius: 2px;
  transform: translateX(-1px);
}

.assessment-dimension > span {
  display: inline-block;
  margin-top: 5px;
  font-size: 11px;
  font-weight: 700;
}

.assessment-dimension > span.status-strong { color: #67c23a; }
.assessment-dimension > span.status-pass { color: #409eff; }
.assessment-dimension > span.status-watch { color: #d99021; }
.assessment-dimension > span.status-risk { color: #ef646d; }
.assessment-dimension > span.status-neutral { color: #8393a3; }

.assessment-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding-top: 12px;
  margin-top: 10px;
  color: #6f8395;
  font-size: 11px;
  border-top: 1px dashed #dfe8ef;
}

.assessment-legend span { display: inline-flex; align-items: center; gap: 6px; }
.assessment-legend i.candidate { width: 9px; height: 9px; background: #3b96ed; border-radius: 50%; }
.assessment-legend i.target { width: 10px; height: 3px; background: #11b8bd; border-radius: 2px; }

.assessment-detail-table {
  flex: 1;
  overflow: auto;
  border: 1px solid #e4ebf1;
  border-radius: 10px;
}

.assessment-detail-table header,
.assessment-detail-row {
  display: grid;
  grid-template-columns: .85fr 1.55fr 1.45fr .7fr .76fr .78fr;
  align-items: center;
  min-width: 700px;
  min-height: 48px;
  padding: 0 12px;
  column-gap: 10px;
}

.assessment-detail-table header {
  color: #66788c;
  font-size: 12px;
  font-weight: 800;
  background: #f5f8fb;
}

.assessment-detail-row {
  color: #52677a;
  font-size: 11px;
  border-top: 1px solid #edf1f5;
}

.assessment-detail-row:last-of-type {
  border-bottom: 1px solid #edf1f5;
}

.assessment-detail-row > span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.assessment-detail-row > strong { color: #263a4c; font-size: 12px; }
.assessment-detail-row > b { padding: 5px 7px; text-align: center; background: #f8fbfd; border: 1px solid #dce5ed; border-radius: 6px; }
.assessment-detail-row > b.target-score { color: #0eb5b8; }
.assessment-detail-row > b.candidate-score { color: #348ff2; }
.assessment-detail-row > em { justify-self: start; padding: 5px 8px; font-style: normal; font-weight: 700; border-radius: 999px; }
.assessment-detail-row > em.status-strong { color: #4f9d31; background: #edf8e8; }
.assessment-detail-row > em.status-pass { color: #348ff2; background: #eaf4ff; }
.assessment-detail-row > em.status-watch { color: #d99021; background: #fff5df; }
.assessment-detail-row > em.status-risk { color: #ef646d; background: #ffeaec; }
.assessment-detail-row > em.status-neutral { color: #718192; background: #eef2f6; }

.evaluation-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 15px;
}

.evaluation-card-head small {
  color: #0e8297;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.3px;
}

.evaluation-card-head h3 {
  margin: 3px 0 0;
  color: #17485b;
  font-size: 18px;
}

.evaluation-card-head > span {
  padding: 5px 9px;
  color: #58717b;
  font-size: 12px;
  background: #eef7f8;
  border-radius: 6px;
}

.evaluation-card-head > span .score-source-note {
  display: block;
  margin-top: 2px;
  color: #7b95a0;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0;
}

.skill-matrix-table {
  display: flex;
  flex-direction: column;
  flex: 0 0 auto;
  min-height: 0;
  max-height: 316px;
  overflow-x: hidden;
  overflow-y: auto;
  border: 1px solid #e7eef0;
  border-radius: 8px;
}

.skill-matrix-table header,
.skill-matrix-row {
  display: grid;
  grid-template-columns: 1.15fr .9fr 1.1fr .8fr 1.15fr;
  align-items: center;
  min-height: 46px;
  padding: 0 14px;
  column-gap: 10px;
}

.skill-matrix-table header {
  flex: 0 0 46px;
  color: #2e4852;
  font-size: 13px;
  font-weight: 800;
  background: #f6fafb;
  border-bottom: 1px solid #e2ecee;
}

.skill-matrix-row {
  flex: 0 0 54px;
  color: #314f5a;
  font-size: 13px;
  border-top: 1px solid #eef3f4;
}

.skill-matrix-row:first-of-type {
  border-top: 0;
}

.skill-matrix-row strong {
  color: #263f49;
  font-size: 13px;
}

.skill-matrix-row > span {
  font-variant-numeric: tabular-nums;
}

.skill-matrix-row em {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #263f49;
  font-style: normal;
  font-weight: 700;
}

.skill-matrix-row em i {
  width: 11px;
  height: 11px;
  border-radius: 50%;
  box-shadow: 0 2px 6px rgba(30, 62, 74, .15);
}

.skill-matrix-row em.basic i {
  background: linear-gradient(135deg, #f6c86a, #d69a25);
}

.skill-matrix-row em.matched i {
  background: linear-gradient(135deg, #74d9a8, #28ad70);
}

.skill-matrix-row em.missing i {
  background: linear-gradient(135deg, #ef6b78, #c72f48);
}

.skill-matrix-row em.exceed i {
  background: linear-gradient(135deg, #6ca7f1, #2f6dcc);
}
.matrix-empty { padding: 28px 16px; margin: 0; color: #82939a; text-align: center; }

.coverage-content {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 1;
  min-height: 210px;
  padding: 8px 4px 2px;
}

.coverage-chart-stage {
  position: relative;
  width: 220px;
}

.coverage-donut {
  position: relative;
  display: grid;
  place-items: center;
  width: 220px;
  height: 220px;
  margin: auto;
  border-radius: 50%;
  cursor: help;
}

.coverage-donut svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}

.coverage-segment {
  fill: none;
  stroke-width: 40;
  transform: rotate(-90deg);
  transform-origin: 100px 100px;
  transition: stroke-width .18s ease, filter .18s ease;
  pointer-events: stroke;
}

.coverage-segment.matched { stroke: #3b8fb8; }
.coverage-segment.missing { stroke: #8878cf; }
.coverage-segment:hover { stroke-width: 47; filter: drop-shadow(0 5px 5px rgba(30, 76, 90, .18)); }

.coverage-donut > div { position: relative; z-index: 1; display: flex; align-items: center; flex-direction: column; pointer-events: none; }
.coverage-donut strong { color: #17485b; font-size: 32px; }
.coverage-donut span { color: #758991; font-size: 11px; }
.coverage-donut small { margin-top: 5px; color: #91a0a6; font-size: 9px; }
.coverage-legend { display: grid; gap: 10px; }
.coverage-legend p { display: grid; grid-template-columns: 11px 1fr; align-items: start; gap: 10px; padding: 12px; margin: 0; background: #f7fafb; border: 1px solid #e4edef; border-radius: 8px; }
.coverage-legend > p > i { width: 11px; height: 11px; margin-top: 4px; border-radius: 50%; }
.coverage-legend > p > i.matched { background: #3b8fb8; }
.coverage-legend > p > i.missing { background: #8878cf; }
.coverage-legend p span { display: grid; gap: 4px; min-width: 0; }
.coverage-legend b { color: #294d5b; font-size: 13px; }
.coverage-legend small { overflow: hidden; color: #778b93; font-size: 11px; line-height: 1.5; text-overflow: ellipsis; }

.coverage-segment-tooltip {
  position: absolute;
  z-index: 8;
  width: 250px;
  box-sizing: border-box;
  padding: 13px;
  color: #49636e;
  background: rgba(255, 255, 255, 0.98);
  border: 1px solid #dce8eb;
  border-radius: 9px;
  box-shadow: 0 12px 30px rgba(30, 76, 90, 0.16);
  pointer-events: none;
}

.coverage-segment-tooltip header { display: flex; align-items: center; gap: 8px; }
.coverage-segment-tooltip header i { width: 9px; height: 9px; border-radius: 50%; }
.coverage-segment-tooltip.matched header i { background: #3b8fb8; }
.coverage-segment-tooltip.missing header i { background: #8878cf; }
.coverage-segment-tooltip header strong { color: #294d5b; font-size: 13px; }
.coverage-segment-tooltip > div { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 10px; }
.coverage-segment-tooltip > div span { padding: 4px 7px; font-size: 11px; background: #f1f7f8; border-radius: 5px; }
.coverage-segment-tooltip > p { margin: 9px 0 0; color: #7b8d94; font-size: 11px; }
.coverage-segment-tooltip footer { display: flex; align-items: flex-start; gap: 7px; padding-top: 9px; margin-top: 10px; font-size: 10px; line-height: 1.55; border-top: 1px solid #e8eff1; }
.coverage-segment-tooltip footer i { margin-top: 2px; color: #d89435; }

.match-insight-card .evaluation-card-head > b { color: #0e8297; font-size: 20px; }
.match-insight-card > h4 { margin: 2px 0 8px; color: #173f50; font-size: 17px; }
.match-insight-card > p { margin: 0 0 14px; color: #637b85; font-size: 12px; line-height: 1.7; }
.insight-rows { flex: 1; overflow: hidden; background: #f7fafb; border: 1px solid #e2ecee; border-radius: 9px; }
.insight-rows div { position: relative; display: grid; grid-template-columns: 82px 1fr; align-items: start; gap: 10px; min-height: 48px; padding: 11px 12px 11px 16px; border-top: 1px solid #e7eff1; }
.insight-rows div:first-child { border-top: 0; }
.insight-rows div::before { position: absolute; top: 12px; bottom: 12px; left: 0; width: 3px; content: ''; background: #3b8fb8; border-radius: 0 3px 3px 0; }
.insight-rows div:nth-child(2)::before { background: #8878cf; }
.insight-rows div:nth-child(3)::before { background: #3f7cac; }
.insight-rows span { color: #71858e; font-size: 11px; }
.insight-rows strong { color: #365964; font-size: 12px; line-height: 1.55; }
.match-insight-card .rematch-btn { margin-top: 14px; }

.coverage-hover-detail header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 11px;
  border-bottom: 1px solid #e6edef;
}

.coverage-hover-detail header small { color: #0e8297; font-size: 9px; font-weight: 800; letter-spacing: 1px; }
.coverage-hover-detail header h4 { margin: 3px 0 0; color: #244a58; font-size: 15px; }
.coverage-hover-detail header > strong { color: #0e8297; font-size: 23px; }
.coverage-hover-detail section { padding: 11px 0 2px; }
.coverage-hover-detail section b { display: flex; align-items: center; gap: 7px; color: #365963; font-size: 12px; }
.coverage-hover-detail section b i { width: 8px; height: 8px; border-radius: 50%; }
.coverage-hover-detail section.matched b i { background: #3b8fb8; }
.coverage-hover-detail section.missing b i { background: #8878cf; }
.coverage-hover-detail section div { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
.coverage-hover-detail section span { padding: 4px 7px; color: #496772; font-size: 11px; background: #f2f7f8; border-radius: 5px; }
.coverage-hover-detail section p { margin: 7px 0 0; color: #819198; font-size: 11px; }
.coverage-hover-detail footer { display: flex; align-items: flex-start; gap: 8px; padding: 9px 10px; margin-top: 10px; color: #637780; font-size: 11px; line-height: 1.55; background: #fff8eb; border-radius: 7px; }
.coverage-hover-detail footer i { margin-top: 2px; color: #d89435; }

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
  .job-resume-comparison {
    grid-template-columns: 1fr;
  }

  .job-resume-comparison::after {
    top: 50%;
    transform: translate(-50%, -50%) rotate(90deg);
  }

  .comparison-panel {
    height: 680px;
  }

  .comparison-footer {
    align-items: stretch;
    flex-direction: column;
  }

  .comparison-footer > div,
  .comparison-footer button,
  .comparison-footer .match-action-btn {
    width: 100%;
  }

  .job-overview {
    grid-template-columns: 1fr;
    grid-template-rows: none;
    grid-auto-rows: minmax(52px, auto);
  }

  .job-overview span:not(:first-child) {
    border-top: 1px solid #dce9ec;
  }

  .job-overview span:not(:nth-child(3n + 1)) {
    border-left: 0;
  }

  .job-content-sections {
    grid-template-columns: 1fr;
  }

  .overall-score {
    grid-template-columns: 1fr;
    grid-template-areas:
      "overview"
      "details"
      "funnel"
      "matrix";
    grid-template-rows: none;
    grid-auto-rows: auto;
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

<style scoped>
.explore-intro {
  margin: 0 0 16px;
  color: #607887;
  line-height: 1.7;
}

.resource-cover img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.resource-cover:has(img)::after {
  display: none;
}

.ability-analysis h3 i {
  margin-right: 7px;
  color: #0e8fa8;
}

.strength-list {
  display: grid;
  gap: 0;
}

.strength-item {
  position: relative;
  min-height: 68px;
  padding: 13px 62px 13px 4px;
  border-bottom: 1px solid #e7eff1;
}

.strength-item > span {
  color: #294f5d;
  font-size: 14px;
  font-weight: 700;
}

.strength-item > strong {
  position: absolute;
  top: 17px;
  right: 4px;
  color: #159578;
  font-size: 20px;
}

.strength-item p {
  margin: 7px 0 0;
  color: #758991;
  font-size: 13px;
  line-height: 1.45;
}

.strength-item:last-child {
  border-bottom: 0;
}

.evidence-skills {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 14px;
}

.evidence-skills span {
  padding: 5px 9px;
  border: 1px solid #ccecdf;
  border-radius: 7px;
  color: #168257;
  background: #f0fbf6;
  font-size: 12px;
}

.evidence-skills small {
  color: #7b8e96;
  line-height: 1.6;
}

.priority-list {
  display: grid;
  gap: 0;
  margin: 0;
  padding: 0;
  list-style: none;
}

.priority-list li {
  position: relative;
  display: grid;
  grid-template-columns: 34px 1fr;
  gap: 12px;
  padding-bottom: 18px;
}

.priority-list li:not(:last-child)::after {
  position: absolute;
  top: 31px;
  bottom: 3px;
  left: 14px;
  width: 2px;
  background: #d8e9ed;
  content: '';
}

.priority-list li > b {
  display: grid;
  z-index: 1;
  width: 30px;
  height: 30px;
  border: 3px solid #e4f5f8;
  border-radius: 50%;
  place-items: center;
  color: #fff;
  background: #0e8fa8;
  font-size: 12px;
}

.priority-list header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #2b505d;
}

.priority-list header span {
  color: #0e8297;
  font-size: 12px;
}

.priority-list p {
  margin: 6px 0 5px;
  color: #607982;
  font-size: 13px;
  line-height: 1.55;
}

.priority-list small {
  color: #d67d27;
  font-size: 11px;
}

.ability-forecast {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 4px 14px;
  margin-top: 2px;
  padding: 16px 18px;
  border: 1px solid #cce8ee;
  border-radius: 12px;
  color: #35606d;
  background: linear-gradient(135deg, #f1fbfd, #e6f6fa);
}

.ability-forecast strong {
  grid-row: span 2;
  align-self: center;
  color: #087f96;
  font-size: 30px;
}

.ability-forecast small {
  color: #728991;
}

.skill-hover-row {
  cursor: help;
}

:global(.skill-match-popover) {
  padding: 16px 18px !important;
  border: 1px solid #cfe6eb !important;
  border-radius: 12px !important;
}

:global(.skill-match-popover .skill-hover-card h4) {
  margin: 0 0 12px;
  color: #123f52;
  font-size: 16px;
}

:global(.skill-match-popover .skill-hover-card section) {
  margin-top: 11px;
}

:global(.skill-match-popover .skill-hover-card section > b) {
  display: block;
  margin-bottom: 7px;
  color: #435f6d;
  font-size: 13px;
}

:global(.skill-match-popover .skill-hover-card section div) {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

:global(.skill-match-popover .skill-hover-card section span) {
  padding: 4px 9px;
  border-radius: 999px;
  color: #087d91;
  background: #e6f7fa;
  font-size: 12px;
}

:global(.skill-match-popover .skill-hover-card .owned span) {
  color: #168257;
  background: #e8f8f0;
}

:global(.skill-match-popover .skill-hover-card .missing span) {
  color: #bd681b;
  background: #fff2e5;
}

:global(.skill-match-popover .skill-hover-card small) {
  color: #81939c;
}

.explore-jobs {
  display: grid;
  gap: 12px;
  max-height: 56vh;
  overflow-y: auto;
}

.explore-job-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 18px;
  border: 1px solid #d8e9ed;
  border-radius: 12px;
  background: #f8fcfd;
}

.explore-job-card h3 {
  margin: 0 0 6px;
  color: #123d50;
}

.explore-job-card p,
.explore-job-card small {
  display: block;
  margin: 3px 0;
  color: #6b818d;
}

.explore-score {
  display: grid;
  flex: 0 0 150px;
  gap: 5px;
  text-align: right;
}

.explore-score strong {
  color: #0e8fa8;
  font-size: 25px;
}

.explore-score span {
  color: #20a66a;
  font-size: 12px;
}

.explore-score button {
  margin-top: 5px;
  padding: 8px 12px;
  border: 0;
  border-radius: 8px;
  color: #fff;
  background: #0e8fa8;
  cursor: pointer;
}

@media (max-width: 640px) {
  .comparison-panel {
    height: auto;
    max-height: none;
  }

  .comparison-scroll {
    overflow: visible;
  }

  .fact-grid {
    grid-template-columns: 1fr;
  }

  .job-resume-comparison::after {
    display: none;
  }

  .comparison-footer > div {
    flex-direction: column;
  }

  .diagnosis-summary {
    grid-template-columns: 1fr;
  }

  .diagnosis-summary > div:not(:last-child) {
    border-right: 0;
    border-bottom: 1px solid #e4edef;
  }

  .diagnosis-table > header {
    display: none;
  }

  .diagnosis-row {
    grid-template-columns: 48px 1fr auto;
    gap: 10px;
    padding: 14px 0;
  }

  .diagnosis-row p {
    grid-column: 2 / -1;
  }

  .explore-job-card {
    align-items: flex-start;
    flex-direction: column;
  }

  .explore-score {
    width: 100%;
    text-align: left;
  }
}
</style>
