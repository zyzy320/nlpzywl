<template>
  <div class="evaluation-workbench">
    <nav class="side-nav">
      <a v-for="item in navItems" :key="item.id" :class="{ active: activeSection === item.id }" :style="{ '--nav-tone': item.tone, '--nav-soft': item.soft }" @click="scrollToSection(item.id)">
        <span class="side-nav__icon"><el-icon><component :is="item.icon" /></el-icon></span>
        <span class="side-nav__label">{{ item.label }}</span>
        <span class="side-nav__index">{{ item.index }}</span>
      </a>
    </nav>

    <main>
      <header class="hero">
        <div><span>VERIFIABLE JOB INTELLIGENCE</span><h1>岗位智能可验证中心</h1><p>用真实数据集验证 JD 解析、能力抽取与人岗匹配，让岗位—能力图谱可测、可解释、可迭代。</p></div>
        <div class="hero-status"><i></i><span>真实数据集评测</span></div>
      </header>

      <EvaluationOverviewSection />
      <section v-if="false" id="evaluation-overview" class="page-section overview-section">
        <div class="section-title"><span>01</span><div><small>EVALUATION OVERVIEW</small><h2>评测总览</h2><p>汇总最近一次真实JD评测结果与简历批量解析能力状态。</p></div><el-button :loading="loading" @click="loadOverview"><el-icon><Refresh /></el-icon>刷新数据</el-button></div>
        <div class="overview-cards">
          <article :class="scoreTone(jdOverall?.metricValue)"><header><span>JD综合得分</span><el-tag :type="passType(jdOverall?.metricValue)">{{ passText(jdOverall?.metricValue) }}</el-tag></header><strong>{{ percent(jdOverall?.metricValue) }}</strong><p>岗位名称、地点、学历、经验与技能综合评分</p><footer>{{ latestTask?.taskCode || '暂无真实任务' }}</footer></article>
          <article><header><span>技能 Precision</span><el-tag type="info">JD解析</el-tag></header><strong>{{ percent(jdOverall?.precisionValue) }}</strong><p>系统识别的技能中，人工金标准确认正确的比例</p><footer>验收阈值 ≥90%</footer></article>
          <article><header><span>技能 Recall / F1</span><el-tag type="info">JD解析</el-tag></header><strong class="double">{{ percent(jdOverall?.recallValue) }} / {{ percent(jdOverall?.f1Value) }}</strong><p>技能覆盖能力与Precision、Recall调和平均值</p><footer>薪资字段当前暂不参与评分</footer></article>
          <article class="pass"><header><span>简历解析评测</span></header><strong>金标准对比</strong><p>上传简历ZIP与人工标注JSON，输出字段准确率及技能P/R/F1</p><footer>支持PDF / DOC / DOCX，最多200份</footer></article>
        </div>
        <div v-if="latestTask" class="latest-run"><span><small>数据集</small><b>{{ latestTask.datasetName }}</b></span><span><small>算法版本</small><b>{{ latestTask.algorithmVersion }}</b></span><span><small>评测分组</small><b>{{ latestTask.datasetSplit }}</b></span><span><small>样本进度</small><b>{{ latestTask.completedCount }}/{{ latestTask.totalCount }}</b></span><span><small>任务状态</small><b>{{ taskStatus(latestTask.status) }}</b></span><el-button link type="primary" @click="scrollToSection('jd-evaluation')">查看JD评测详情</el-button></div>
      </section>

      <section id="jd-evaluation" class="page-section jd-section">
        <div class="section-title"><span>02</span><div><small>JD PARSING EVALUATION</small><h2>JD 解析与能力抽取</h2><p>对齐算法结果与人工标注，验证岗位字段、能力实体与技能 F1，保留可回看的错误证据。</p></div></div>
        <JdServerEvaluator />
      </section>

      <section id="resume-evaluation" class="page-section resume-section">
        <div class="section-title"><span>03</span><div><small>RESUME PARSING</small><h2>简历解析</h2><p>上传原始简历ZIP与人工标注JSON，运行正式解析算法并逐字段计算准确率。</p></div></div>
        <ResumeBatchEvaluator />
      </section>

      <section id="job-match-evaluation" class="page-section match-section">
        <div class="section-title"><span>04</span><div><small>JOB MATCH EVALUATION</small><h2>岗位—能力匹配验证</h2><p>用人工标注的简历—岗位样本验证匹配算法，输出准确率、P/R/F1及混淆矩阵。</p></div></div>
        <JobMatchEvaluator />
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { Connection, DataAnalysis, Document, Refresh, UserFilled } from '@element-plus/icons-vue'
import { getEvaluationTask, listEvaluationTasks } from '@/api/enterprise/evaluationBackend'
import JdServerEvaluator from './JdServerEvaluator.vue'
import ResumeBatchEvaluator from './ResumeBatchEvaluator.vue'
import JobMatchEvaluator from './JobMatchEvaluator.vue'
import EvaluationOverviewSection from './EvaluationOverviewSection.vue'

const navItems = [
  { id: 'evaluation-overview', label: '评测总览', index: '01', icon: DataAnalysis, tone: '#0e8fa8', soft: '#e7f8fb' },
  { id: 'jd-evaluation', label: 'JD解析', index: '02', icon: Document, tone: '#20a66a', soft: '#e9f9f1' },
  { id: 'resume-evaluation', label: '简历解析', index: '03', icon: UserFilled, tone: '#6c5ce7', soft: '#f0edff' },
  { id: 'job-match-evaluation', label: '人岗匹配', index: '04', icon: Connection, tone: '#d17818', soft: '#fff4df' }
]
const activeSection = ref('evaluation-overview'), loading = ref(false), latestTask = ref(null), latestMetrics = ref([])
let sectionObserver = null
const jdOverall = computed(() => latestMetrics.value.find(item => item.metricScope === 'OVERALL'))
function scrollToSection(id) { document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' }) }
async function loadOverview() {
  loading.value = true
  try {
    const response = await listEvaluationTasks()
    const tasks = response.data || []
    latestTask.value = tasks.find(item => item.status === 'COMPLETED') || tasks[0] || null
    if (latestTask.value) {
      const detail = await getEvaluationTask(latestTask.value.id)
      latestTask.value = detail.data.task
      latestMetrics.value = detail.data.metrics || []
    } else latestMetrics.value = []
  } finally { loading.value = false }
}
function percent(value) { return value == null ? '--' : (Number(value) * 100).toFixed(1) + '%' }
function passText(value) { return value == null ? '暂无数据' : value >= .9 ? '达标' : '未达标' }
function passType(value) { return value == null ? 'info' : value >= .9 ? 'success' : 'danger' }
function scoreTone(value) { return value == null ? 'empty' : value >= .9 ? 'pass' : 'fail' }
function taskStatus(status) { return ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[status] || status) }
onMounted(() => {
  loadOverview()
  sectionObserver = new IntersectionObserver(entries => entries.forEach(entry => { if (entry.isIntersecting) activeSection.value = entry.target.id }), { rootMargin: '-18% 0px -62% 0px', threshold: 0 })
  navItems.forEach(item => { const el = document.getElementById(item.id); if (el) sectionObserver.observe(el) })
})
onBeforeUnmount(() => sectionObserver?.disconnect())
</script>

<style scoped>
.evaluation-workbench{box-sizing:border-box;width:100%;min-width:0;min-height:100vh;overflow-x:hidden;color:#172c43}.evaluation-workbench main{box-sizing:border-box;width:100%;max-width:none;min-width:0;margin:0;padding:26px 0 80px}.side-nav{position:fixed;z-index:20;left:calc(50% - 860px);top:50%;display:flex;width:150px;transform:translateY(-50%);flex-direction:column;gap:9px}.side-nav a{position:relative;display:grid;grid-template-columns:30px 1fr auto;align-items:center;gap:7px;min-height:44px;padding:8px;overflow:hidden;border:1px solid #e2ebef;border-radius:13px;color:#61717f;background:rgba(255,255,255,.92);box-shadow:0 7px 20px rgba(23,70,83,.07);cursor:pointer;transition:.2s}.side-nav a::before{position:absolute;inset:0;content:'';background:linear-gradient(135deg,var(--nav-soft),rgba(255,255,255,.92));opacity:0;transition:.2s}.side-nav a::after{position:absolute;top:10px;bottom:10px;left:0;width:3px;content:'';border-radius:0 999px 999px 0;background:var(--nav-tone);opacity:0}.side-nav a:hover,.side-nav a.active{color:#173443;transform:translateX(6px);box-shadow:0 12px 26px rgba(23,70,83,.14)}.side-nav a:hover::before,.side-nav a.active::before,.side-nav a.active::after{opacity:1}.side-nav__icon,.side-nav__label,.side-nav__index{position:relative;z-index:1}.side-nav__icon{display:grid;place-items:center;width:30px;height:30px;border-radius:10px;color:var(--nav-tone);background:var(--nav-soft)}.side-nav a.active .side-nav__icon{color:#fff;background:var(--nav-tone)}.side-nav__label{font-size:13px;font-weight:700;white-space:nowrap}.side-nav__index{color:#9cabb5;font-size:10px;font-weight:800}.hero{display:flex;align-items:flex-end;justify-content:space-between;padding:30px 34px;border-radius:20px;color:#fff;background:linear-gradient(125deg,#102b46,#164a64 58%,#087d83);box-shadow:0 16px 38px rgba(18,58,78,.2)}.hero span{font-size:11px;font-weight:800;letter-spacing:.14em}.hero h1{margin:7px 0;font-size:34px}.hero p{margin:0;color:#d4e4ea}.hero-status{display:flex;align-items:center;gap:8px;padding:9px 13px;border:1px solid rgba(255,255,255,.25);border-radius:999px;background:rgba(255,255,255,.1)}.hero-status i{width:8px;height:8px;border-radius:50%;background:#55e1b2;box-shadow:0 0 0 5px rgba(85,225,178,.15)}.page-section{box-sizing:border-box;max-width:100%;min-width:0;scroll-margin-top:100px;margin-top:24px;padding:24px;border:1px solid #dfe9ee;border-radius:18px;background:#f8fbfc;box-shadow:0 10px 30px rgba(25,58,79,.06)}.section-title{display:flex;align-items:flex-start;gap:14px;margin-bottom:18px}.section-title>span{display:grid;place-items:center;width:42px;height:42px;border-radius:13px;color:#0d838d;background:#e4f6f7;font-size:15px;font-weight:900}.section-title>div{flex:1;min-width:0}.section-title small{color:#14828b;font-size:10px;font-weight:800;letter-spacing:.1em}.section-title h2{margin:3px 0;font-size:25px}.section-title p{margin:0;color:#7d8998;font-size:13px}.overview-cards{display:grid;grid-template-columns:repeat(4,1fr);gap:13px}.overview-cards article{padding:17px;border-top:4px solid #467eb5;border-radius:12px;background:#fff;box-shadow:0 6px 17px rgba(23,52,70,.06)}.overview-cards article.pass{border-color:#20a276}.overview-cards article.fail{border-color:#df5962}.overview-cards article.pending{border-color:#765ddd}.overview-cards header{display:flex;align-items:center;justify-content:space-between}.overview-cards strong{display:block;margin:13px 0 7px;font-size:29px}.overview-cards strong.double{font-size:22px}.overview-cards p{min-height:38px;margin:0;color:#7d8998;font-size:11px;line-height:1.6}.overview-cards footer{margin-top:12px;padding-top:10px;border-top:1px solid #edf2f4;color:#657789;font-size:11px}.latest-run{display:flex;align-items:center;gap:28px;margin:15px 0;padding:14px 17px;border-radius:11px;background:#edf5f7}.latest-run span{display:flex;flex-direction:column}.latest-run small{color:#81909d;font-size:10px}.latest-run b{font-size:12px}.latest-run .el-button{margin-left:auto}.jd-section :deep(.server-evaluator){margin:0}.resume-section{background:#f9f8ff}.match-section{background:#fffcf6}@media(max-width:1750px){.side-nav{display:none}.evaluation-workbench main{width:100%;max-width:none;margin:0;padding-left:16px;padding-right:16px}}@media(max-width:1050px){.overview-cards{grid-template-columns:1fr 1fr}.latest-run{align-items:flex-start;flex-wrap:wrap}}@media(max-width:800px){.side-nav{display:flex;position:sticky;top:72px;left:auto;width:auto;margin:0 12px;padding:8px;overflow-x:auto;transform:none;flex-direction:row;background:#f4f8fa}.side-nav a{min-width:140px}.evaluation-workbench main{margin:0;padding:16px 12px 50px}.overview-cards{grid-template-columns:1fr}.hero{align-items:flex-start;flex-direction:column;gap:18px}.page-section{padding:15px}.latest-run{flex-direction:column;gap:10px}.latest-run .el-button{margin-left:0}}
@media(min-width:801px){.side-nav{display:flex;left:18px}.evaluation-workbench main{width:calc(100% - 190px);max-width:none;margin:0 0 0 190px;padding-left:16px;padding-right:16px}}
@media(max-width:800px){.evaluation-workbench main{width:100%;margin:0;padding:16px 12px 50px}}
</style>
