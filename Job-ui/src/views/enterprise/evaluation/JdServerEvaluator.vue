<template>
  <section class="server-evaluator">
    <header class="heading">
      <div><small>SERVER-SIDE JD EVALUATION</small><h3>上传金标准并由后端执行评测</h3><p>浏览器只选择文件；后端负责保存、预检、解析、评分和结果留痕。</p></div>
      <el-tag type="success" effect="plain">真实后端评测</el-tag>
    </header>

    <div class="uploads">
      <article :class="{ ready: rawFile }"><b>① 原始JD输入</b><p>选择 <code>jd_raw_v1.0.xlsx</code>（需含 raw_jd 和 requirements）</p><el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx" @change="file => selectFile(file, 'raw')"><el-button><el-icon><Upload /></el-icon>{{ rawFile?.name || '选择JD Excel' }}</el-button></el-upload></article>
      <article :class="{ ready: goldFile }"><b>② 人工金标准</b><p>选择 <code>jd_gold_v1.0.json</code></p><el-upload :auto-upload="false" :show-file-list="false" accept=".json" @change="file => selectFile(file, 'gold')"><el-button><el-icon><Upload /></el-icon>{{ goldFile?.name || '选择金标准 JSON' }}</el-button></el-upload></article>
    </div>

    <div class="toolbar">
      <el-input v-model="datasetName" placeholder="数据集名称" style="width:220px" />
      <el-input v-model="version" placeholder="版本" style="width:120px" />
      <el-button type="primary" :disabled="!rawFile || !goldFile" :loading="uploading" @click="upload"><el-icon><UploadFilled /></el-icon>上传并预检</el-button>
      <span>文件保存在服务端，数据库保存摘要和评测记录</span>
    </div>

    <el-alert v-if="notice.message" :type="notice.type" :closable="false" show-icon class="notice"><template #title>{{ notice.message }}</template><div class="checks"><i v-for="item in notice.details" :key="item">{{ item }}</i></div></el-alert>

    <div v-if="dataset" class="summary"><span><small>数据集</small><b>{{ dataset.datasetCode }}</b></span><span><small>总样本</small><b>{{ dataset.sampleCount }}</b></span><span><small>dev</small><b>{{ dataset.devCount }}</b></span><span><small>regression</small><b>{{ dataset.regressionCount }}</b></span><span><small>blind_test</small><b>{{ dataset.blindCount }}</b></span><span><small>状态</small><b>{{ dataset.status }}</b></span></div>

    <div class="toolbar runbar">
      <el-select v-model="split" style="width:185px" :disabled="!dataset || running"><el-option label="全部样本" value="all" /><el-option label="开发集 dev" value="dev" /><el-option label="回归集 regression" value="regression" /><el-option label="冻结盲测集 blind_test" value="blind_test" /></el-select>
      <el-input v-model="algorithmVersion" placeholder="算法版本" style="width:190px" />
      <el-button type="primary" :disabled="!dataset || running" :loading="running" @click="start"><el-icon><VideoPlay /></el-icon>{{ running ? '后端正在评测' : '开始测试' }}</el-button>
      <span v-if="task">{{ task.taskCode }} · {{ statusText }}</span>
    </div>
    <el-progress v-if="task && running" :percentage="progress" />
    <div class="panel history-panel">
      <div class="panel-head">
        <div><h3>历史评测记录</h3><span>页面刷新后自动恢复最近一次任务，最多展示100次</span></div>
        <el-button :loading="historyLoading" @click="loadHistory(false)">刷新记录</el-button>
      </div>
      <el-table v-loading="historyLoading" :data="history" size="small" stripe max-height="320" highlight-current-row @row-click="selectHistoryTask">
        <el-table-column prop="taskCode" label="任务编号" min-width="185" />
        <el-table-column prop="datasetName" label="数据集" min-width="160" show-overflow-tooltip />
        <el-table-column prop="datasetSplit" label="分组" width="110" />
        <el-table-column prop="algorithmVersion" label="算法版本" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="statusType(row.status)">{{ taskStatus(row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="进度" width="105"><template #default="{ row }">{{ row.completedCount || 0 }}/{{ row.totalCount || 0 }}</template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="145"><template #default="{ row }"><el-button link type="primary" @click.stop="selectHistoryTask(row)">查看</el-button><el-button link type="danger" :disabled="[&quot;PENDING&quot;, &quot;RUNNING&quot;].includes(row.status)" @click.stop="removeHistoryTask(row)">删除</el-button></template></el-table-column>
      </el-table>
      <el-empty v-if="!historyLoading && !history.length" description="暂无评测记录，请先上传数据集并开始测试" :image-size="70" />
    </div>

    <template v-if="task">
      <div class="cards"><article :class="tone(overall?.metricValue)"><span>JD综合得分</span><strong>{{ percent(overall?.metricValue) }}</strong><small>验收阈值90%</small></article><article><span>技能Precision</span><strong>{{ percent(overall?.precisionValue) }}</strong><small>TP/(TP+FP)</small></article><article><span>技能Recall / F1</span><strong>{{ percent(overall?.recallValue) }} / {{ percent(overall?.f1Value) }}</strong><small>集合匹配</small></article><article><span>执行进度</span><strong>{{ task.completedCount || 0 }}/{{ task.totalCount || 0 }}</strong><small>异常 {{ task.failedCount || 0 }}</small></article></div>
      <div class="panel"><div class="panel-head"><h3>字段级指标</h3><span>只统计金标准非空字段；当前暂不评测薪资</span></div><el-table :data="fieldMetrics" size="small" stripe><el-table-column prop="groupName" label="字段" min-width="150" /><el-table-column label="准确率 / F1" width="150"><template #default="{ row }"><b :class="row.metricValue >= .9 ? 'good' : 'bad'">{{ percent(row.metricValue) }}</b></template></el-table-column><el-table-column prop="correctCount" label="正确数" width="90" /><el-table-column prop="evaluatedCount" label="有效数" width="90" /><el-table-column label="验收" width="90"><template #default="{ row }"><el-tag :type="row.passed ? 'success' : 'danger'">{{ row.passed ? '达标' : '未达标' }}</el-tag></template></el-table-column></el-table></div>
      <div class="panel"><div class="panel-head"><h3>失败案例与错误原因</h3><span>最多显示100条</span></div><el-table :data="errors" size="small" stripe max-height="420"><el-table-column prop="sampleId" label="样本ID" width="110" /><el-table-column prop="datasetSplit" label="分组" width="110" /><el-table-column prop="jobCategory" label="岗位类型" width="120" /><el-table-column prop="errorFieldCount" label="差异数" width="80" /><el-table-column label="差异字段" min-width="220" show-overflow-tooltip><template #default="{ row }">{{ errorFields(row.comparisonJson) }}</template></el-table-column><el-table-column prop="errorMessage" label="执行异常" min-width="160" /></el-table></div>
    </template>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Upload, UploadFilled, VideoPlay } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteEvaluationTask, getEvaluationTask, listEvaluationTasks, startJdEvaluation, uploadEvaluationDataset } from '@/api/enterprise/evaluationBackend'

const rawFile = ref(null), goldFile = ref(null), uploading = ref(false), running = ref(false), dataset = ref(null), task = ref(null), metrics = ref([]), errors = ref([]), timer = ref(null), history = ref([]), historyLoading = ref(false), completionNoticeTaskId = ref(null)
const datasetName = ref('岗位JD金标准数据集'), version = ref('v1.0'), split = ref('all'), algorithmVersion = ref('jd-rule-parser-v1.0')
const notice = reactive({ type: 'info', message: '', details: [] })
const progress = computed(() => !task.value?.totalCount ? 0 : Math.round(task.value.completedCount / task.value.totalCount * 100))
const overall = computed(() => metrics.value.find(item => item.metricScope === 'OVERALL'))
const fieldMetrics = computed(() => metrics.value.filter(item => item.metricScope === 'FIELD'))
const statusText = computed(() => ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[task.value?.status] || ''))

function selectFile(file, type) { type === 'raw' ? rawFile.value = file.raw : goldFile.value = file.raw; dataset.value = null; task.value = null; notice.message = '' }
async function upload() {
  uploading.value = true
  try { const form = new FormData(); form.append('rawFile', rawFile.value); form.append('goldFile', goldFile.value); form.append('datasetName', datasetName.value); form.append('version', version.value); const response = await uploadEvaluationDataset(form); dataset.value = response.data.dataset; const checked = response.data.validation; notice.type = 'success'; notice.message = `服务端预检通过：${checked.sampleCount}条JD与金标准完全对应`; notice.details = [...(checked.checks || []), `dev ${dataset.value.devCount}`, `regression ${dataset.value.regressionCount}`, `blind_test ${dataset.value.blindCount}`]; ElMessage.success('数据集已保存，可以开始评测') }
  catch (error) { notice.type = 'error'; notice.message = error.message || '上传预检失败'; notice.details = [] }
  finally { uploading.value = false }
}
async function start() { try { clearTimer(); const response = await startJdEvaluation({ datasetId: dataset.value.id, datasetSplit: split.value, algorithmVersion: algorithmVersion.value }); task.value = response.data; metrics.value = []; errors.value = []; completionNoticeTaskId.value = null; running.value = true; await refresh(); if (running.value) timer.value = window.setInterval(() => refresh(true), 1500) } catch (error) { ElMessage.error(error.message || '启动失败') } }
async function refresh(showCompletionMessage = true) { try { const response = await getEvaluationTask(task.value.id); task.value = response.data.task; metrics.value = response.data.metrics || []; errors.value = response.data.errors || []; running.value = ['PENDING', 'RUNNING'].includes(task.value.status); if (!running.value) { clearTimer(); await loadHistory(); if (showCompletionMessage && completionNoticeTaskId.value !== task.value.id) { completionNoticeTaskId.value = task.value.id; task.value.status === 'COMPLETED' ? ElMessage.success('评测完成，结果已入库') : ElMessage.error(task.value.errorMessage || '评测失败') } } } catch (error) { running.value = false; clearTimer(); ElMessage.error(error.message || '读取任务失败') } }
async function loadHistory(restoreLatest = false) {
  historyLoading.value = true
  try {
    const response = await listEvaluationTasks()
    history.value = response.data || []
    if (restoreLatest && !task.value && history.value.length) await selectHistoryTask(history.value[0], false)
  } catch (error) { ElMessage.error(error.message || '读取历史评测记录失败') }
  finally { historyLoading.value = false }
}
async function selectHistoryTask(row, notify = true) {
  clearTimer()
  task.value = { ...row }
  await refresh(false)
  if (['PENDING', 'RUNNING'].includes(task.value.status)) timer.value = window.setInterval(() => refresh(false), 1500)
  if (notify) ElMessage.success('已加载 ' + row.taskCode + ' 的评测结果')
}
async function removeHistoryTask(row) {
  if (['PENDING', 'RUNNING'].includes(row.status)) return ElMessage.warning('任务正在执行，不能删除')
  try {
    await ElMessageBox.confirm('删除评测任务 ' + row.taskCode + '？指标和逐样本结果也会一起删除。', '删除确认', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteEvaluationTask(row.id)
    if (task.value?.id === row.id) {
      clearTimer()
      task.value = null
      metrics.value = []
      errors.value = []
      running.value = false
    }
    await loadHistory(true)
    ElMessage.success('评测记录已删除')
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') ElMessage.error(error.message || '删除评测记录失败')
  }
}
function clearTimer() { if (timer.value) window.clearInterval(timer.value); timer.value = null }
function percent(value) { return value == null ? '--' : `${(Number(value) * 100).toFixed(1)}%` }
function tone(value) { return value >= .9 ? 'pass' : value >= .8 ? 'warn' : value == null ? '' : 'fail' }
function errorFields(value) { try { const data = typeof value === 'string' ? JSON.parse(value) : value; return (data?.errors || []).map(item => item.field).join('、') || '无字段差异' } catch { return value || '' } }
function taskStatus(status) { return ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[status] || status || '--') }
function statusType(status) { return ({ PENDING: 'info', RUNNING: 'warning', COMPLETED: 'success', FAILED: 'danger' }[status] || 'info') }
onMounted(() => loadHistory(true))
onBeforeUnmount(clearTimer)
</script>

<style scoped>
.server-evaluator{margin:16px 0 20px;padding:20px;border:1px solid #d9e4ea;border-radius:14px;background:linear-gradient(145deg,#fbfefe,#f4f9fb)}.heading,.toolbar,.panel-head{display:flex;align-items:center;justify-content:space-between;gap:14px}.heading h3,.panel-head h3{margin:3px 0}.heading p{margin:0;color:#66778a;font-size:12px}.heading small{color:#16868b;font-weight:700;letter-spacing:1px}.uploads{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin:18px 0}.uploads article{padding:15px;border:1px dashed #bdcbd5;border-radius:10px;background:#fff}.uploads article.ready{border-color:#58af8d;background:#f4fcf8}.uploads p,.toolbar span,.panel-head span{color:#738295;font-size:12px}.uploads code{color:#156f75}.toolbar{justify-content:flex-start}.toolbar span{margin-left:auto}.notice{margin:14px 0}.checks{display:flex;flex-wrap:wrap;gap:7px;margin-top:6px}.checks i{padding:3px 7px;border-radius:5px;background:#fff;font-style:normal}.summary{display:grid;grid-template-columns:2fr repeat(5,1fr);gap:8px;margin:14px 0}.summary span{padding:10px;border-radius:7px;background:#fff}.summary small,.summary b{display:block}.summary small{color:#8290a0}.summary b{margin-top:4px;color:#17365d}.runbar{margin:16px 0}.history-panel{border:1px solid #e0e9ee}.history-panel .panel-head{margin-bottom:12px}.history-panel .panel-head>div span{display:block;margin-top:3px}.cards{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin-top:18px}.cards article{padding:16px;border-left:4px solid #2f75b5;border-radius:9px;background:#fff}.cards article.pass{border-color:#28a779}.cards article.warn{border-color:#e6a23c}.cards article.fail{border-color:#e05b64}.cards span,.cards small{display:block;color:#708093;font-size:11px}.cards strong{display:block;margin:7px 0;color:#17365d;font-size:24px}.panel{margin-top:18px;padding:15px;border-radius:10px;background:#fff}.good{color:#15966f}.bad{color:#d84f5a}@media(max-width:900px){.uploads,.cards,.summary{grid-template-columns:1fr}.heading,.toolbar{align-items:flex-start;flex-direction:column}.toolbar span{margin-left:0}}
</style>
