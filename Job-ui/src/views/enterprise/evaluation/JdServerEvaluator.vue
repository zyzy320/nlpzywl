<template>
  <section class="server-evaluator">


    <div class="uploads setup-grid">
      <article :class="{ ready: rawFile }"><b>① 原始岗位数据</b><p>上传含 sample_id、job_title、positionDetail 的原始岗位 Excel，也兼容 positionName 和中文列名</p><el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx" @change="file => selectFile(file, 'raw')"><el-button><el-icon><Upload /></el-icon>{{ rawFile?.name || '选择原始岗位 Excel' }}</el-button></el-upload></article>
      <article :class="{ ready: goldFile }"><b>② 人工标注数据</b><p>选择人工标注 JSON（与 sample_id 一一对应）</p><el-upload :auto-upload="false" :show-file-list="false" accept=".json" @change="file => selectFile(file, 'gold')"><el-button><el-icon><Upload /></el-icon>{{ goldFile?.name || '选择金标准 JSON' }}</el-button></el-upload></article>
      <article class="dataset-card">
        <b>③ 数据集信息</b>
        <p>用于标识本次评测，便于在历史记录中查找。</p>
        <div class="dataset-fields">
          <label><span>数据集名称</span><el-input v-model="datasetName" placeholder="请输入数据集名称" /></label>
          <label><span>版本</span><el-input v-model="version" placeholder="如 v1.0" /></label>
        </div>
      </article>
    </div>

    <el-alert v-if="notice.message" :type="notice.type" :closable="false" show-icon class="notice"><template #title>{{ notice.message }}</template><div class="checks"><i v-for="item in notice.details" :key="item">{{ item }}</i></div></el-alert>

    <div v-if="dataset" class="summary"><span><small>数据集</small><b>{{ dataset.datasetCode }}</b></span><span><small>总样本</small><b>{{ dataset.sampleCount }}</b></span><span><small>dev</small><b>{{ dataset.devCount }}</b></span><span><small>regression</small><b>{{ dataset.regressionCount }}</b></span><span><small>blind_test</small><b>{{ dataset.blindCount }}</b></span><span><small>状态</small><b>{{ dataset.status }}</b></span></div>

    <div class="toolbar runbar">


      <el-button type="primary" :disabled="!rawFile || !goldFile || uploading || running" :loading="uploading || running" @click="startEvaluation"><el-icon><VideoPlay /></el-icon>{{ uploading || running ? '正在读取并评测' : '开始评测' }}</el-button>
      <el-button :disabled="!canExportExcel" :loading="exporting" @click="exportParsedExcel"><el-icon><Download /></el-icon>导出测评结果</el-button>
      <span v-if="task">{{ task.taskCode }} · {{ statusText }}</span>
    </div>
    <el-progress v-if="task && running" :percentage="progress" />
    <template v-if="task">
      <div class="cards"><article :class="tone(overall?.metricValue)"><span>JD综合得分</span><strong>{{ percent(overall?.metricValue) }}</strong><small>验收阈值90%</small></article><article><span>技能Precision</span><strong>{{ percent(overall?.precisionValue) }}</strong><small>TP/(TP+FP)</small></article><article><span>技能Recall / F1</span><strong>{{ percent(overall?.recallValue) }} / {{ percent(overall?.f1Value) }}</strong><small>集合匹配</small></article><article><span>执行进度</span><strong>{{ task.completedCount || 0 }}/{{ task.totalCount || 0 }}</strong><small>异常 {{ task.failedCount || 0 }}</small></article></div>
      <div class="detail-toggle parsed-toggle"><div><b>Java 五维解析结果</b><span>{{ parsedRows.length }} 条 · {{ task.algorithmVersion || '--' }}</span></div><div class="parsed-actions"><el-button type="primary" plain :disabled="!parsedRows.length" @click="parsedExpanded = !parsedExpanded">{{ parsedExpanded ? '收起解析结果' : '查看解析结果' }}</el-button></div></div>
      <div v-show="parsedExpanded" class="panel parsed-panel">
        <div class="panel-head"><h3>岗位五维解析表</h3><span>岗位名称、学历、专业、工作年限、动词+技能</span></div>
        <el-table :data="parsedRows" size="small" stripe max-height="520">
          <el-table-column prop="sample_id" label="样本ID" width="110" fixed />
          <el-table-column prop="岗位名称" label="岗位名称" min-width="190" show-overflow-tooltip />
          <el-table-column prop="学历" label="学历" width="90" />
          <el-table-column prop="专业" label="专业" min-width="160" show-overflow-tooltip />
          <el-table-column prop="工作年限" label="工作年限" width="110" />
          <el-table-column prop="动词+技能" label="动词+技能" min-width="240" show-overflow-tooltip />
        </el-table>
      </div>
      <div class="detail-toggle"><div><b>详细评测结果</b><span>字段级指标与失败案例定位</span></div><el-button type="primary" plain @click="detailsExpanded = !detailsExpanded">{{ detailsExpanded ? '收起详细结果' : '展开详细结果' }}</el-button></div>
      <div v-show="detailsExpanded" class="detail-results">
      <div class="panel"><div class="panel-head"><h3>字段级指标</h3><span>只统计金标准非空字段；当前暂不评测薪资</span></div><el-table :data="fieldMetrics" size="small" stripe><el-table-column prop="groupName" label="字段" min-width="150" /><el-table-column label="准确率 / F1" width="150"><template #default="{ row }"><b :class="row.metricValue >= .9 ? 'good' : 'bad'">{{ percent(row.metricValue) }}</b></template></el-table-column><el-table-column prop="correctCount" label="正确数" width="90" /><el-table-column prop="evaluatedCount" label="有效数" width="90" /><el-table-column label="验收" width="90"><template #default="{ row }"><el-tag :type="row.passed ? 'success' : 'danger'">{{ row.passed ? '达标' : '未达标' }}</el-tag></template></el-table-column></el-table></div>
      <div class="panel"><div class="panel-head"><h3>失败案例与错误原因</h3><span>最多显示100条</span></div><el-table :data="errors" size="small" stripe max-height="420"><el-table-column prop="sampleId" label="样本ID" width="110" /><el-table-column prop="datasetSplit" label="分组" width="110" /><el-table-column prop="jobCategory" label="岗位类型" width="120" /><el-table-column prop="errorFieldCount" label="差异数" width="80" /><el-table-column label="差异字段" min-width="220" show-overflow-tooltip><template #default="{ row }">{{ errorFields(row.comparisonJson) }}</template></el-table-column><el-table-column prop="errorMessage" label="执行异常" min-width="160" /></el-table></div>
      </div>
    </template>
    <div class="detail-toggle history-toggle"><div><b>历史评测记录</b><span>页面刷新后自动恢复最近一次任务，最多展示100次</span></div><el-button type="primary" plain @click="historyExpanded = !historyExpanded">{{ historyExpanded ? '收起评测记录' : '展开评测记录' }}</el-button></div>
    <div v-show="historyExpanded" class="panel history-panel">
      <div class="panel-head"><h3>任务列表</h3><el-button :loading="historyLoading" @click="loadHistory(false)">刷新记录</el-button></div>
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
      <el-empty v-if="!historyLoading && !history.length" description="暂无评测记录，请选择评测文件并开始评测" :image-size="70" />
    </div>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Download, Upload, VideoPlay } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { saveAs } from 'file-saver'
import { blobValidate } from '@/utils/ruoyi'
import { deleteEvaluationTask, exportJdParsedExcel, getEvaluationTask, listEvaluationTasks, runJdEvaluationInMemory } from '@/api/enterprise/evaluationBackend'

const rawFile = ref(null), goldFile = ref(null), uploading = ref(false), running = ref(false), exporting = ref(false), dataset = ref(null), task = ref(null), metrics = ref([]), errors = ref([]), results = ref([]), timer = ref(null), history = ref([]), historyLoading = ref(false), completionNoticeTaskId = ref(null), detailsExpanded = ref(false), parsedExpanded = ref(false), historyExpanded = ref(false)
const datasetName = ref('岗位JD金标准数据集'), version = ref('v1.0')
const notice = reactive({ type: 'info', message: '', details: [] })
const progress = computed(() => !task.value?.totalCount ? 0 : Math.round(task.value.completedCount / task.value.totalCount * 100))
const overall = computed(() => metrics.value.find(item => item.metricScope === 'OVERALL'))
const fieldMetrics = computed(() => metrics.value.filter(item => item.metricScope === 'FIELD'))
const parsedRows = computed(() => results.value.map(resultRow).filter(Boolean))
const canExportExcel = computed(() => task.value?.status === 'COMPLETED' && parsedRows.value.length && rawFile.value)
const statusText = computed(() => ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[task.value?.status] || ''))

function selectFile(file, type) { type === 'raw' ? rawFile.value = file.raw : goldFile.value = file.raw; dataset.value = null; task.value = null; results.value = []; detailsExpanded.value = false; parsedExpanded.value = false; notice.message = '' }
async function startEvaluation() {
  uploading.value = true
  running.value = true
  notice.message = ''
  try {
    clearTimer()
    const form = new FormData()
    form.append('rawFile', rawFile.value)
    form.append('goldFile', goldFile.value)
    form.append('datasetName', datasetName.value)
    form.append('version', version.value)
    form.append('datasetSplit', 'all')
    const response = await runJdEvaluationInMemory(form)
    const payload = response.data
    task.value = payload.task
    metrics.value = payload.metrics || []
    errors.value = payload.errors || []
    results.value = payload.results || []
    detailsExpanded.value = false
    parsedExpanded.value = true
    completionNoticeTaskId.value = payload.task?.id
    const counts = payload.validation?.splitCounts || {}
    dataset.value = {
      datasetCode: payload.task?.taskCode,
      datasetName: payload.datasetName,
      sampleCount: payload.validation?.sampleCount || payload.task?.totalCount || 0,
      devCount: counts.dev || 0,
      regressionCount: counts.regression || 0,
      blindCount: counts.blind_test || 0,
      status: 'IN_MEMORY'
    }
    notice.type = 'success'
    notice.message = `Java解析并评测完成：${payload.validation?.sampleCount || payload.task?.totalCount || 0}条JD与金标准完全对应`
    notice.details = [...(payload.validation?.checks || []), `解析器 ${payload.parserVersion || payload.task?.algorithmVersion || '--'}`]
    await loadHistory()
    ElMessage.success('评测完成，结果已入库')
  } catch (error) {
    notice.type = 'error'
    notice.message = error.message || 'JD评测失败'
    notice.details = []
    ElMessage.error(notice.message)
  } finally {
    uploading.value = false
    running.value = false
  }
}
async function refresh(showCompletionMessage = true) { try { const response = await getEvaluationTask(task.value.id); task.value = response.data.task; metrics.value = response.data.metrics || []; errors.value = response.data.errors || []; results.value = response.data.results || []; running.value = ['PENDING', 'RUNNING'].includes(task.value.status); if (!running.value) { clearTimer(); await loadHistory(); if (showCompletionMessage && completionNoticeTaskId.value !== task.value.id) { completionNoticeTaskId.value = task.value.id; task.value.status === 'COMPLETED' ? ElMessage.success('评测完成，结果已入库') : ElMessage.error(task.value.errorMessage || '评测失败') } } } catch (error) { running.value = false; clearTimer(); ElMessage.error(error.message || '读取任务失败') } }
async function loadHistory(restoreLatest = false) {
  historyLoading.value = true
  try {
    const response = await listEvaluationTasks()
    history.value = (response.data || []).filter(item => item.taskType === 'JD_PARSE')
    if (restoreLatest && !task.value && history.value.length) await selectHistoryTask(history.value[0], false)
  } catch (error) { ElMessage.error(error.message || '读取历史评测记录失败') }
  finally { historyLoading.value = false }
}
async function selectHistoryTask(row, notify = true) {
  clearTimer()
  task.value = { ...row }
  detailsExpanded.value = false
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
      results.value = []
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
function resultRow(row) {
  try {
    const value = typeof row.predictionJson === 'string' ? JSON.parse(row.predictionJson) : row.predictionJson
    if (!value) return null
    return {
      sample_id: row.sampleId,
      岗位名称: value.job_name || '',
      学历: value.education || '',
      专业: joinValues(value.major),
      工作年限: value.experience || '',
      '动词+技能': joinValues(value.preferred_skills)
    }
  } catch { return null }
}
function joinValues(value) { return Array.isArray(value) ? value.join('；') : (value || '') }
async function exportParsedExcel() {
  if (!canExportExcel.value) return
  exporting.value = true
  try {
    const form = new FormData()
    form.append('rawFile', rawFile.value)
    form.append('goldFile', goldFile.value)
    form.append('taskId', task.value.id)
    const blob = await exportJdParsedExcel(form)
    if (!await isXlsxBlob(blob)) throw new Error(await readBlobError(blob))
    saveAs(new Blob([blob], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' }), `JD_extracted_岗位名称学历专业工作年限动词技能_${task.value.id}.xlsx`)
    ElMessage.success('JD解析结果 Excel 已导出')
  } catch (error) {
    ElMessage.error(error.message || '导出JD解析结果失败')
  } finally {
    exporting.value = false
  }
}
async function isXlsxBlob(blob) {
  if (!blobValidate(blob) || blob.size < 4) return false
  const bytes = new Uint8Array(await blob.slice(0, 4).arrayBuffer())
  return bytes[0] === 0x50 && bytes[1] === 0x4b
}
async function readBlobError(blob) {
  try {
    const value = JSON.parse(await blob.text())
    return value.msg || value.message || '导出JD解析结果失败'
  } catch {
    return '服务端没有返回有效Excel文件，请稍后重试'
  }
}
function taskStatus(status) { return ({ PENDING: '等待执行', RUNNING: '执行中', COMPLETED: '已完成', FAILED: '执行失败' }[status] || status || '--') }
function statusType(status) { return ({ PENDING: 'info', RUNNING: 'warning', COMPLETED: 'success', FAILED: 'danger' }[status] || 'info') }
onMounted(() => loadHistory(true))
onBeforeUnmount(clearTimer)
</script>

<style scoped>
.server-evaluator{margin:16px 0 20px;padding:20px;border:1px solid #d9e4ea;border-radius:14px;background:linear-gradient(145deg,#fbfefe,#f4f9fb)}.heading,.toolbar,.panel-head{display:flex;align-items:center;justify-content:space-between;gap:14px}.heading h3,.panel-head h3{margin:3px 0}.heading p{margin:0;color:#66778a;font-size:12px}.heading small{color:#16868b;font-weight:700;letter-spacing:1px}.uploads{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin:18px 0}.uploads article{padding:15px;border:1px dashed #bdcbd5;border-radius:10px;background:#fff}.uploads article.ready{border-color:#58af8d;background:#f4fcf8}.uploads p,.toolbar span,.panel-head span{color:#738295;font-size:12px}.uploads code{color:#156f75}.toolbar{justify-content:flex-start}.toolbar span{margin-left:auto}.notice{margin:14px 0}.checks{display:flex;flex-wrap:wrap;gap:7px;margin-top:6px}.checks i{padding:3px 7px;border-radius:5px;background:#fff;font-style:normal}.summary{display:grid;grid-template-columns:2fr repeat(5,1fr);gap:8px;margin:14px 0}.summary span{padding:10px;border-radius:7px;background:#fff}.summary small,.summary b{display:block}.summary small{color:#8290a0}.summary b{margin-top:4px;color:#17365d}.runbar{margin:16px 0}.history-panel{border:1px solid #e0e9ee}.history-panel .panel-head{margin-bottom:12px}.history-panel .panel-head>div span{display:block;margin-top:3px}.cards{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin-top:18px}.cards article{padding:16px;border-left:4px solid #2f75b5;border-radius:9px;background:#fff}.cards article.pass{border-color:#28a779}.cards article.warn{border-color:#e6a23c}.cards article.fail{border-color:#e05b64}.cards span,.cards small{display:block;color:#708093;font-size:11px}.cards strong{display:block;margin:7px 0;color:#17365d;font-size:24px}.panel{margin-top:18px;padding:15px;border-radius:10px;background:#fff}.good{color:#15966f}.bad{color:#d84f5a}@media(max-width:900px){.uploads,.cards,.summary{grid-template-columns:1fr}.heading,.toolbar{align-items:flex-start;flex-direction:column}.toolbar span{margin-left:0}}
.detail-toggle{display:flex;align-items:center;justify-content:space-between;gap:16px;margin:16px 0;padding:14px 16px;border:1px solid #e1e8ee;border-radius:11px;background:#f8fafc}.detail-toggle>div{display:flex;flex-direction:column}.detail-toggle b{color:#33485b;font-size:14px}.detail-toggle span{margin-top:3px;color:#84919e;font-size:11px}.detail-results{animation:detail-in .18s ease}@keyframes detail-in{from{opacity:0;transform:translateY(-4px)}to{opacity:1;transform:none}}@media(max-width:600px){.detail-toggle{align-items:flex-start;flex-direction:column}.detail-toggle .el-button{width:100%}}
.parsed-toggle{border-left:4px solid #16868b}.parsed-actions{display:flex!important;flex-direction:row!important;gap:10px}.parsed-panel{padding:0;overflow:hidden}.parsed-panel .panel-head{padding:14px 15px 0}@media(max-width:600px){.parsed-actions{width:100%;flex-direction:column!important}.parsed-actions .el-button{width:100%;margin-left:0}}
.setup-grid{grid-template-columns:repeat(3,minmax(0,1fr))}.setup-grid article{display:flex;min-width:0;flex-direction:column}.setup-grid article>.el-upload{margin-top:auto}.dataset-card{border-style:solid!important;background:#f8fafc!important}.dataset-fields{display:grid;grid-template-columns:minmax(0,2fr) minmax(90px,1fr);gap:10px;margin-top:auto}.dataset-fields label{display:flex;min-width:0;flex-direction:column;gap:6px}.dataset-fields label>span{color:#66788a;font-size:12px;font-weight:600}@media(max-width:1100px){.setup-grid{grid-template-columns:1fr 1fr}.dataset-card{grid-column:1/-1}}@media(max-width:700px){.setup-grid{grid-template-columns:1fr}.dataset-card{grid-column:auto}.dataset-fields{grid-template-columns:1fr}}
</style>
