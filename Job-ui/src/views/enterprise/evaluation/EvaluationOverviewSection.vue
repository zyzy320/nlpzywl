<template>
  <section id="evaluation-overview" v-loading="loading" class="overview-section">
    <header class="overview-head"><div><small>EVALUATION OVERVIEW</small><h1>评测总览</h1><p>集中查看三个核心评测的验收状态、成功率和待优化项。</p></div><div class="refresh"><span>数据更新于 {{ updatedAt || '--' }}</span><el-button :loading="loading" @click="load"><el-icon><Refresh /></el-icon>刷新</el-button></div></header>
    <section class="banner"><div><small><i></i> 本轮综合验收结果</small><h2>{{ passed }} 项通过验收，{{ 3 - passed }} 项待补充数据</h2><p>{{ issue }}</p></div><div class="health"><small>整体健康度</small><strong>{{ health }}<em v-if="health !== '--'">/100</em></strong></div></section>
    <div class="modules">
      <article v-for="item in modules" :key="item.id" :style="{ '--tone': item.tone, '--soft': item.soft }">
        <header><span class="module-icon">{{ item.short }}</span><div><h3>{{ item.title }}</h3><p>{{ item.sub }}</p></div><el-tag :type="item.tag" size="small">{{ item.status }}</el-tag></header>
        <div class="scores"><div><small>综合得分</small><strong>{{ item.score }}</strong></div><div><small>运行成功率</small><strong>{{ item.success }}</strong></div></div>
        <div class="track"><i v-for="n in 4" :key="n" :class="{ on: n <= item.level }"></i></div>
        <div class="meta"><span>样本数 <b>{{ item.samples }}</b></span><span>最近评测 <b>{{ item.time }}</b></span></div>
        <div class="attention"><small>需关注</small><span>{{ item.issue }}</span></div>
        <button class="detail" @click="goTo(item.target)">进入{{ item.title }}详情 <span>→</span></button>
      </article>
    </div>
    <div class="bottom">
      <section class="panel risks"><header><h3>跨模块风险聚合</h3><p>按对最终验收结果的影响程度排序</p></header><el-empty v-if="!riskRows.length" description="暂无低于阈值的真实指标" :image-size="48" /><ol v-else><li v-for="(row, i) in riskRows" :key="row.label"><span>0{{ i + 1 }}</span><i></i><div><small>JD 解析</small><b>{{ row.label }}</b></div><strong>{{ row.value }}</strong><el-tag :type="row.tag" size="small">{{ row.level }}</el-tag></li></ol></section>
      <section class="panel recent"><header><h3>最近评测</h3><p>服务端已留痕的真实任务</p></header><el-empty v-if="!tasks.length" description="暂无真实评测记录" :image-size="48" /><ul v-else><li v-for="row in tasks.slice(0, 4)" :key="row.id"><i :class="String(row.status).toLowerCase()"></i><div><b>{{ row.datasetName || row.taskCode }}</b><small>{{ row.totalCount || 0 }} 个样本 · {{ row.createTime || '--' }}</small></div><el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag></li></ul></section>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getEvaluationOverview } from '@/api/enterprise/evaluationBackend'
const loading = ref(false), overview = ref(null), updatedAt = ref('')

function getTask(type) { return overview.value?.[type]?.task || null }
function getMetrics(type) { return overview.value?.[type]?.metrics || [] }

function scoreOf(type) {
  const metrics = getMetrics(type)
  const overall = metrics.find(m => m.metricScope === 'OVERALL')
  return overall?.metricValue == null ? null : Number(overall.metricValue) * 100
}
function successOf(type) {
  const task = getTask(type)
  if (!task?.totalCount) return null
  return (task.totalCount - (task.failedCount || 0)) / task.totalCount * 100
}
function weakOf(type) {
  const metrics = getMetrics(type)
  return metrics.filter(m => m.metricScope === 'FIELD' && Number(m.metricValue) < .9).sort((a, b) => a.metricValue - b.metricValue)
}
function issueOf(type) {
  const task = getTask(type)
  if (!task) return '尚未执行评测'
  if (task.status === 'FAILED') return task.errorMessage || '最近一次评测运行失败'
  const weak = weakOf(type)
  return weak[0] ? `${weak[0].groupName} 指标低于 90%` : '未发现低于验收阈值的字段'
}
function statusOf(type) {
  const task = getTask(type)
  if (!task) return '暂无数据'
  const score = scoreOf(type)
  return score != null && score >= 90 ? '已达标' : '未达标'
}
function tagOf(type) {
  const task = getTask(type)
  if (!task) return 'info'
  const score = scoreOf(type)
  return score != null && score >= 90 ? 'success' : 'danger'
}
function samplesOf(type) {
  const task = getTask(type)
  return task?.totalCount ?? '--'
}
function timeOf(type) {
  const task = getTask(type)
  return shortTime(task?.createTime)
}

const modules = computed(() => [
  { id: 'jd', target: 'jd-evaluation', short: 'JD', title: 'JD 解析', sub: '岗位描述结构化', tone: '#0e9f8e', soft: '#e8faf4',
    score: show(scoreOf('JD_PARSE'), '分'), success: show(successOf('JD_PARSE'), '%'),
    status: statusOf('JD_PARSE'), tag: tagOf('JD_PARSE'), samples: samplesOf('JD_PARSE'),
    time: timeOf('JD_PARSE'), issue: issueOf('JD_PARSE'), level: scoreLevel(scoreOf('JD_PARSE')) },
  { id: 'resume', target: 'resume-evaluation', short: 'CV', title: '简历解析', sub: '候选人信息提取', tone: '#7057e8', soft: '#efedff',
    score: show(scoreOf('RESUME_PARSE'), '分'), success: show(successOf('RESUME_PARSE'), '%'),
    status: statusOf('RESUME_PARSE'), tag: tagOf('RESUME_PARSE'), samples: samplesOf('RESUME_PARSE'),
    time: timeOf('RESUME_PARSE'), issue: issueOf('RESUME_PARSE'), level: scoreLevel(scoreOf('RESUME_PARSE')) },
  { id: 'match', target: 'job-match-evaluation', short: 'AI', title: '人岗匹配', sub: '岗位与人才适配', tone: '#dc841b', soft: '#fff3e2',
    score: show(scoreOf('JOB_MATCH'), '分'), success: show(successOf('JOB_MATCH'), '%'),
    status: statusOf('JOB_MATCH'), tag: tagOf('JOB_MATCH'), samples: samplesOf('JOB_MATCH'),
    time: timeOf('JOB_MATCH'), issue: issueOf('JOB_MATCH'), level: scoreLevel(scoreOf('JOB_MATCH')) }
])

const issue = computed(() => {
  const jdIssue = issueOf('JD_PARSE')
  const resumeTask = getTask('RESUME_PARSE')
  const matchTask = getTask('JOB_MATCH')
  const parts = [jdIssue]
  if (!resumeTask) parts.push('简历解析尚无评测数据')
  if (!matchTask) parts.push('人岗匹配尚无评测数据')
  return parts.join('；')
})

const jdWeak = computed(() => weakOf('JD_PARSE'))
const riskRows = computed(() => jdWeak.value.slice(0, 3).map(row => ({
  label: `${row.groupName}低于验收阈值`,
  value: show(Number(row.metricValue) * 100, '%'),
  level: Number(row.metricValue) < .8 ? '高风险' : '中风险',
  tag: Number(row.metricValue) < .8 ? 'danger' : 'warning'
})))

const tasks = computed(() => overview.value?.recentTasks || [])
const passed = computed(() => modules.value.filter(item => item.status === '已达标').length)
const health = computed(() => {
  const s = scoreOf('JD_PARSE')
  return s == null ? '--' : s.toFixed(1)
})

function goTo(id) { document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' }) }

async function load() {
  loading.value = true
  try {
    const response = await getEvaluationOverview()
    overview.value = response.data || {}
    updatedAt.value = new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } finally {
    loading.value = false
  }
}
function show(value, suffix) { return value == null ? '--' : value.toFixed(1) + suffix }
function scoreLevel(value) { return value == null ? 0 : Math.max(1, Math.min(4, Math.ceil(value / 25))) }
function shortTime(value) { return value ? String(value).replace(/^\d{4}-/, '').slice(0, 11) : '--' }
function statusText(status) { return ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[status] || status || '--') }
function statusType(status) { return ({ PENDING: 'info', RUNNING: 'warning', COMPLETED: 'success', FAILED: 'danger' }[status] || 'info') }
onMounted(load)
</script>

<style scoped>
.overview-section{scroll-margin-top:100px}.overview-head{display:flex;align-items:flex-end;justify-content:space-between;gap:20px;margin-bottom:18px}.overview-head>div>small{color:var(--ent-primary);font-size:9px;font-weight:900;letter-spacing:.15em}.overview-head h1{margin:7px 0 5px;color:#102a43;font-size:28px;font-weight:600}.overview-head p{margin:0;color:#78899b;font-size:12px}.refresh{display:flex;align-items:center;gap:11px;color:#93a0aa;font-size:10px}.banner{display:flex;align-items:center;justify-content:space-between;min-height:126px;padding:23px 27px;border-radius:14px;color:#fff;background:linear-gradient(120deg,#0c3d5c,#0a6e72);box-shadow:0 12px 26px rgba(18,77,92,.16)}.banner small{font-size:10px}.banner small i{display:inline-block;width:7px;height:7px;border-radius:50%;background:#31ddb5;box-shadow:0 0 0 5px rgba(49,221,181,.14)}.banner h2{margin:8px 0;font-size:20px}.banner p{margin:0;color:#d6e7ea;font-size:11px}.health{text-align:right}.health strong{display:block;margin-top:6px;font-size:36px}.health em{font-size:11px;font-style:normal}.modules{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:15px;margin:17px 0}.modules>article{min-width:0;padding:17px;border-top:2px solid var(--tone);border-radius:12px;background:#fff;box-shadow:0 6px 20px rgba(22,60,78,.06)}.modules article>header{display:grid;grid-template-columns:32px 1fr auto;align-items:center;gap:9px}.module-icon{display:grid;place-items:center;width:32px;height:32px;border-radius:8px;color:var(--tone);background:var(--soft);font-size:10px;font-weight:800}.modules h3,.modules p{margin:0}.modules h3{font-size:15px}.modules p{margin-top:3px;color:#99a5ae;font-size:9px}.scores{display:grid;grid-template-columns:1fr 1fr;margin:18px 0 9px}.scores>div+div{padding-left:16px;border-left:1px solid #e4eaee}.scores small{display:block;color:#8c99a5;font-size:9px}.scores strong{display:block;margin-top:6px;font-size:21px}.track{display:grid;grid-template-columns:repeat(4,1fr);gap:4px;padding:4px;border-radius:5px;background:#edf2f4}.track i{height:11px;border-radius:2px;background:#dfe6e9}.track i.on{background:var(--tone)}.meta{display:flex;justify-content:space-between;margin:11px 0;color:#8a98a4;font-size:9px}.meta b{color:#425a6b}.attention{display:flex;gap:8px;padding:9px;border-radius:6px;background:#f5f7f9;color:#586e7e;font-size:9px}.attention small{color:#9aa5ad}.detail{display:flex;width:100%;justify-content:space-between;margin-top:10px;padding:10px 0 0;border:0;border-top:1px solid #edf1f3;color:var(--tone);background:transparent;font-size:10px;font-weight:800;cursor:pointer}.bottom{display:grid;grid-template-columns:minmax(0,1.55fr) minmax(270px,.8fr);gap:15px}.panel{padding:17px;border:1px solid var(--ent-border);border-radius:12px;background:#fff}.panel header h3,.panel header p{margin:0}.panel header h3{font-size:14px}.panel header p{margin-top:4px;color:#98a4ae;font-size:9px}.panel ol,.panel ul{margin:11px 0 0;padding:0;list-style:none}.risks li{display:grid;grid-template-columns:20px 6px 1fr auto auto;align-items:center;gap:9px;padding:9px 0;border-top:1px solid #eef2f4}.risks li>span{color:#a4adb5;font-size:9px}.risks li>i{width:6px;height:6px;border-radius:50%;background:#0e9f8e}.risks small,.risks b{display:block}.risks small{color:#9aa5ae;font-size:8px}.risks b{font-size:10px}.recent li{display:grid;grid-template-columns:7px 1fr auto;align-items:center;gap:9px;padding:9px 0;border-top:1px solid #eef2f4}.recent li>i{width:6px;height:6px;border-radius:50%;background:#adb7bf}.recent li>i.completed{background:#17a477}.recent li>i.failed{background:#df5962}.recent li>i.running{background:#dc841b}.recent b,.recent small{display:block}.recent b{font-size:10px}.recent small{margin-top:3px;color:#97a3ad;font-size:8px}@media(max-width:1050px){.modules{grid-template-columns:1fr 1fr}.modules>article:last-child{grid-column:1/-1}.bottom{grid-template-columns:1fr}}@media(max-width:760px){.overview-head,.banner{align-items:flex-start;flex-direction:column}.refresh{width:100%;justify-content:space-between}.modules{grid-template-columns:1fr}.modules>article:last-child{grid-column:auto}.health{text-align:left}}@media(max-width:460px){.scores{grid-template-columns:1fr}.scores>div+div{margin-top:10px;padding:10px 0 0;border-top:1px solid #e4eaee;border-left:0}}
</style>