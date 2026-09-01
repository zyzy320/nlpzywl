<template>
  <section class="match-evaluator">
    <header class="eval-header">
      <div class="header-left">
        <h2>人岗匹配智能评测</h2>
      </div>
      <div class="header-right">
        <span class="threshold-label">判定阈值</span>
        <el-slider v-model="threshold" :min="0" :max="100" show-input :show-input-controls="true" input-size="small" style="width:220px" />
        <el-button type="primary" :loading="linkedRunning" @click="runLatestParsedEvaluation">
          {{ linkedRunning ? '匹配中...' : '匹配上方解析结果' }}
        </el-button>
      </div>
    </header>

    <el-alert v-if="errorMessage" type="error" :title="errorMessage" :closable="false" show-icon style="margin-bottom:16px" />

    <div v-if="!result" class="empty-state">
      <el-icon :size="48" color="#c0c4cc"><DataAnalysis /></el-icon>
      <p>先完成上方简历解析和JD解析后点击「匹配上方解析结果」，系统只判断简历求职岗位与JD岗位是否匹配。</p>
    </div>

    <template v-if="result">
      <div v-if="result.linkedFromLatestParse" class="metrics-row linked-metrics">
        <article class="metric-card">
          <div class="metric-label">技能匹配准确率</div>
          <div class="metric-value">{{ percent(result.metrics.matchRate) }}</div>
          <div class="metric-tag"><span>达到阈值 {{ result.metrics.reachedThreshold || 0 }} / {{ result.total }}</span></div>
        </article>
        <article class="metric-card">
          <div class="metric-label">简历来源</div>
          <div class="metric-value">{{ result.resumeCount || 0 }}</div>
          <div class="metric-tag"><span>{{ taskLabel(result.resumeTask) }}</span></div>
        </article>
        <article class="metric-card">
          <div class="metric-label">JD来源</div>
          <div class="metric-value">{{ result.jobCount || 0 }}</div>
          <div class="metric-tag"><span>{{ taskLabel(result.jdTask) }}</span></div>
        </article>
      </div>
      <div v-else class="metrics-row">
        <article class="metric-card" :class="result.passed ? 'pass' : 'fail'">
          <div class="metric-label">Accuracy 准确率</div>
          <div class="metric-value">{{ percent(result.metrics.accuracy) }}</div>
          <div class="metric-tag">
            <el-tag :type="result.passed ? 'success' : 'danger'" effect="dark" size="small">
              {{ result.passed ? '达标' : '未达标' }}
            </el-tag>
            <span>≥ 90%</span>
          </div>
        </article>
        <article class="metric-card">
          <div class="metric-label">Precision 精确率</div>
          <div class="metric-value">{{ percent(result.metrics.precision) }}</div>
          <div class="metric-tag"><span>TP / (TP + FP)</span></div>
        </article>
        <article class="metric-card">
          <div class="metric-label">Recall 召回率</div>
          <div class="metric-value">{{ percent(result.metrics.recall) }}</div>
          <div class="metric-tag"><span>TP / (TP + FN)</span></div>
        </article>
        <article class="metric-card">
          <div class="metric-label">F1 综合</div>
          <div class="metric-value">{{ percent(result.metrics.f1) }}</div>
          <div class="metric-tag"><span>2PR / (P+R)</span></div>
        </article>
      </div>

      <div class="detail-grid">
        <div class="col-left">
          <div v-if="!result.linkedFromLatestParse" class="panel">
            <h3>混淆矩阵</h3>
            <table class="matrix">
              <thead>
                <tr><th></th><th class="col-idx">人工匹配</th><th class="col-idx">人工不匹配</th></tr>
              </thead>
              <tbody>
                <tr>
                  <th class="row-idx">系统匹配</th>
                  <td class="good">
                    <div class="cell-val">{{ result.confusionMatrix.tp }}</div>
                    <div class="cell-label">TP 正确命中</div>
                  </td>
                  <td class="bad">
                    <div class="cell-val">{{ result.confusionMatrix.fp }}</div>
                    <div class="cell-label">FP 误报</div>
                  </td>
                </tr>
                <tr>
                  <th class="row-idx">系统不匹配</th>
                  <td class="bad">
                    <div class="cell-val">{{ result.confusionMatrix.fn }}</div>
                    <div class="cell-label">FN 漏报</div>
                  </td>
                  <td class="good">
                    <div class="cell-val">{{ result.confusionMatrix.tn }}</div>
                    <div class="cell-label">TN 正确拒绝</div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="panel">
            <h3>{{ result.restoredFromHistory ? '历史评测' : '本次评测' }}</h3>
            <div class="info-list">
              <div v-if="result.createTime" class="info-item"><span>测评时间</span><b>{{ formatTime(result.createTime) }}</b></div>
              <div class="info-item"><span>总样本数</span><b>{{ result.total }}</b></div>
              <div v-if="!result.linkedFromLatestParse" class="info-item"><span>判断正确</span><b class="good-text">{{ result.correct }}</b></div>
              <div v-if="!result.linkedFromLatestParse" class="info-item"><span>判断错误</span><b class="bad-text">{{ result.incorrect }}</b></div>
              <div v-if="result.linkedFromLatestParse" class="info-item"><span>平均技能匹配分</span><b>{{ scoreValue(result.metrics.averageScore) }}</b></div>
              <div v-if="result.linkedFromLatestParse" class="info-item"><span>技能匹配成功</span><b>{{ result.metrics.reachedThreshold || 0 }} 份</b></div>
              <div class="info-item"><span>算法版本</span><b>{{ result.algorithmVersion }}</b></div>
              <div class="info-item"><span>判定阈值</span><b>{{ result.threshold }} 分</b></div>
              <div class="info-item" v-if="result.resumeCount != null"><span>简历来源</span><b>{{ result.resumeCount }} 份</b></div>
              <div class="info-item" v-if="result.jobCount != null"><span>岗位来源</span><b>{{ result.jobCount }} 个</b></div>
              <div class="info-item" v-if="result.truncated"><span>展示限制</span><b>前 300 组</b></div>
            </div>
          </div>
        </div>

        <div class="col-right">
          <div class="panel table-panel">
            <h3>评测明细 <span class="panel-sub">共 {{ result.results.length }} 组</span></h3>
            <el-table ref="matchTable" :data="result.results" stripe height="560" row-key="sampleId" :header-cell-style="{background:'#f5f7fa',color:'#606266'}">
              <el-table-column type="expand" width="48">
                <template #default="{ row }">
                  <div v-if="result.linkedFromLatestParse" class="match-detail">
                    <div class="match-detail-summary">
                      <span><b>岗位匹配度</b>{{ row.roleMatchScore ?? 0 }} 分</span>
                      <span><b>技能覆盖</b>{{ row.matchedSkillCount || 0 }} / {{ row.requiredSkillCount || 0 }} 项</span>
                      <span><b>判断结论</b>{{ row.matchReason || '--' }}</span>
                    </div>
                    <div class="skill-detail-grid">
                      <section>
                        <h4>简历技能</h4>
                        <div class="skill-tags">
                          <el-tag v-for="skill in skillItems(row.resumeSkills)" :key="'resume-' + skill" size="small">{{ skill }}</el-tag>
                          <span v-if="!skillItems(row.resumeSkills).length" class="empty-detail">未识别到技能</span>
                        </div>
                      </section>
                      <section>
                        <h4>JD要求技能</h4>
                        <div class="skill-tags">
                          <el-tag v-for="skill in skillItems(row.requiredSkills)" :key="'required-' + skill" size="small" type="info">{{ skill }}</el-tag>
                          <span v-if="!skillItems(row.requiredSkills).length" class="empty-detail">未识别到技能要求</span>
                        </div>
                      </section>
                      <section class="matched-detail">
                        <h4>已匹配技能</h4>
                        <div class="skill-tags">
                          <el-tag v-for="skill in skillItems(row.matchedSkills)" :key="'matched-' + skill" size="small" type="success">{{ skill }}</el-tag>
                          <span v-if="!skillItems(row.matchedSkills).length" class="empty-detail">暂无匹配技能</span>
                        </div>
                      </section>
                      <section class="missing-detail">
                        <h4>缺失技能</h4>
                        <div class="skill-tags">
                          <el-tag v-for="skill in skillItems(row.missingSkills)" :key="'missing-' + skill" size="small" type="danger">{{ skill }}</el-tag>
                          <span v-if="!skillItems(row.missingSkills).length" class="empty-detail">无缺失技能</span>
                        </div>
                      </section>
                    </div>
                    <p v-if="row.jobDescription" class="job-description"><b>JD摘要：</b>{{ row.jobDescription }}</p>
                  </div>
                  <div v-else class="expand-detail">
                    <p><b>维度得分：</b>{{ dimensions(row.dimensionScores) }}</p>
                    <p><b>已匹配技能：</b>{{ list(row.matchedSkills) }}</p>
                    <p><b>缺失技能：</b>{{ list(row.missingSkills) }}</p>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="sampleId" label="样本ID" width="110" />
              <el-table-column prop="resumeName" label="简历" min-width="120" show-overflow-tooltip />
              <el-table-column v-if="result.linkedFromLatestParse" prop="resumeTargetPosition" label="简历求职岗位" min-width="150" show-overflow-tooltip />
              <el-table-column prop="jobTitle" label="岗位" min-width="130" show-overflow-tooltip />
              <el-table-column label="技能匹配分" width="100" align="center">
                <template #default="{ row }">
                  <span class="score">{{ row.score }}</span>
                </template>
              </el-table-column>
              <el-table-column v-if="!result.linkedFromLatestParse" label="人工" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.goldMatch ? 'success' : 'info'" size="small">{{ row.goldMatch ? '匹配' : '不匹配' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="技能判断" width="90" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.predictedMatch ? 'primary' : 'info'" size="small">{{ row.predictedMatch ? '匹配' : '不匹配' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column v-if="!result.linkedFromLatestParse" label="结果" width="70" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.correct ? 'success' : 'danger'" size="small" effect="dark">{{ row.correct ? '正确' : '误判' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="详情" width="78" align="center">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" title="查看详情" @click="showDetail(row)">
                    <el-icon><View /></el-icon>
                    查看
                  </el-button>
                </template>
              </el-table-column>
              <el-table-column label="判断说明" min-width="220" show-overflow-tooltip>
                <template #default="{ row }">
                  <span>{{ result.linkedFromLatestParse ? row.matchReason : (row.correct ? '系统判断与人工标注一致' : '系统判断与人工标注不一致') }}</span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </template>

    <div class="detail-toggle history-toggle">
      <div><b>历史评测记录</b><span>页面刷新后自动恢复最近一次人岗匹配评测，最多展示100次</span></div>
      <el-button type="primary" plain @click="historyExpanded = !historyExpanded">
        {{ historyExpanded ? '收起评测记录' : '展开评测记录' }}
      </el-button>
    </div>
    <div v-show="historyExpanded" class="history-panel">
      <div class="history-title">
        <div><h3>任务列表</h3><p>记录每次使用简历解析与JD解析结果进行匹配的完整数据。</p></div>
        <el-button :loading="historyLoading" @click="loadHistories(false)">刷新记录</el-button>
      </div>
      <el-table v-loading="historyLoading" :data="histories" size="small" max-height="320" stripe highlight-current-row>
        <el-table-column prop="historyCode" label="任务编号" min-width="205" />
        <el-table-column label="测评时间" width="170"><template #default="{ row }">{{ formatTime(row.createTime) }}</template></el-table-column>
        <el-table-column prop="totalCount" label="简历数" width="80" align="center" />
        <el-table-column prop="jobCount" label="JD数" width="72" align="center" />
        <el-table-column label="平均匹配分" width="110" align="center"><template #default="{ row }">{{ scoreValue(row.averageScore) }}</template></el-table-column>
        <el-table-column label="达到阈值" width="105" align="center"><template #default="{ row }">{{ row.matchedCount }}/{{ row.totalCount }}</template></el-table-column>
        <el-table-column label="匹配率" width="90" align="center"><template #default="{ row }">{{ percent(row.matchRate) }}</template></el-table-column>
        <el-table-column prop="thresholdValue" label="阈值" width="70" align="center" />
        <el-table-column prop="algorithmVersion" label="算法版本" min-width="115" />
        <el-table-column label="操作" width="145" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :loading="historyLoadingId === row.id" @click="restoreHistory(row.id, true)">查看</el-button>
            <el-button link type="danger" :loading="historyDeletingId === row.id" @click="removeHistory(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!historyLoading && !histories.length" description="暂无人岗匹配评测记录，请先运行一次匹配" :image-size="70" />
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { DataAnalysis, View } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteJobMatchHistory, getJobMatchHistory, listJobMatchHistories, runLatestParsedJobMatchEvaluation } from '@/api/enterprise/evaluationBackend'

const threshold = ref(60)
const emit = defineEmits(['result-updated'])
const linkedRunning = ref(false)
const result = ref(null)
const errorMessage = ref('')
const matchTable = ref(null)
const histories = ref([])
const historyExpanded = ref(false)
const historyLoading = ref(false)
const historyLoadingId = ref(null)
const historyDeletingId = ref(null)

async function runLatestParsedEvaluation() {
  linkedRunning.value = true
  errorMessage.value = ''
  try {
    const response = await runLatestParsedJobMatchEvaluation(threshold.value)
    result.value = response.data
    emit('result-updated', result.value)
    await loadHistories(false)
    ElMessage.success('技能匹配完成，共' + result.value.total + '份简历，匹配率' + percent(result.value.metrics.matchRate))
  } catch (error) {
    errorMessage.value = error.message || '匹配上方解析结果失败'
  } finally {
    linkedRunning.value = false
  }

}

async function loadHistories(restoreLatest = false) {
  historyLoading.value = true
  try {
    const response = await listJobMatchHistories(100)
    histories.value = response.data || []
    if (restoreLatest && histories.value.length && !result.value) await restoreHistory(histories.value[0].id, false)
  } catch (error) {
    if (restoreLatest) errorMessage.value = error.message || '读取历史匹配记录失败'
  } finally {
    historyLoading.value = false
  }
}

async function restoreHistory(historyId, notify) {
  historyLoadingId.value = historyId
  errorMessage.value = ''
  try {
    const response = await getJobMatchHistory(historyId)
    result.value = response.data
    threshold.value = Number(result.value.threshold ?? threshold.value)
    emit('result-updated', result.value)
    if (notify) {
      ElMessage.success('已恢复该次人岗匹配结果')
    }
  } catch (error) {
    errorMessage.value = error.message || '读取历史匹配结果失败'
  } finally {
    historyLoadingId.value = null
  }
}

async function removeHistory(row) {
  try {
    await ElMessageBox.confirm(`删除人岗匹配评测 ${row.historyCode}？该批次的全部匹配明细也会一起删除。`, '删除确认', {
      type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消'
    })
    historyDeletingId.value = row.id
    await deleteJobMatchHistory(row.id)
    const deletingCurrent = Number(result.value?.historyId) === Number(row.id)
    if (deletingCurrent) {
      result.value = null
      emit('result-updated', null)
    }
    await loadHistories(deletingCurrent)
    ElMessage.success('人岗匹配评测记录已删除')
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') errorMessage.value = error.message || '删除人岗匹配评测记录失败'
  } finally {
    historyDeletingId.value = null
  }
}

function percent(value) { return value == null ? '--' : (Number(value) * 100).toFixed(1) + '%' }
function scoreValue(value) { return value == null ? '--' : Number(value).toFixed(1) + '分' }
function taskLabel(value) { return value && value.taskName ? value.taskName : '--' }
function list(value) { return Array.isArray(value) && value.length ? value.join('、') : '--' }
function skillItems(value) {
  if (Array.isArray(value)) return value.filter(item => item != null && String(item).trim()).map(item => String(item).trim())
  if (typeof value === 'string' && value.trim()) return value.split(/[,，、;；|\n]+/).map(item => item.trim()).filter(Boolean)
  return []
}
function dimensions(value) { return Array.isArray(value) && value.length ? value.map(item => item.name + ' ' + item.score + '分').join('；') : '--' }
function showDetail(row) { matchTable.value?.toggleRowExpansion(row) }
function formatTime(value) {
  if (!value) return '--'
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? String(value) : date.toLocaleString('zh-CN', { hour12: false })
}
onMounted(() => loadHistories(true))
</script>

<style scoped>
.match-evaluator{box-sizing:border-box;width:100%;max-width:100%;min-width:0;overflow:hidden;padding:24px;border-radius:16px;background:#fff;box-shadow:0 2px 12px rgba(0,0,0,.06)}
.eval-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid #ebeef5}
.eval-header h2{margin:0;font-size:20px;color:#1f2d3d;font-weight:600}
.header-right{display:flex;align-items:center;gap:12px}
.threshold-label{font-size:14px;color:#606266;font-weight:500}
.empty-state{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:60px 20px;color:#909399}
.empty-state p{margin-top:16px;font-size:14px;text-align:center;max-width:420px;line-height:1.6}
.detail-toggle{display:flex;align-items:center;justify-content:space-between;gap:16px;margin:18px 0 0;padding:14px 16px;border:1px solid #e1e8ee;border-radius:11px;background:#f8fafc}
.detail-toggle>div{display:flex;flex-direction:column}.detail-toggle b{color:#33485b;font-size:14px}.detail-toggle span{margin-top:3px;color:#84919e;font-size:11px}
.history-panel{margin-top:12px;padding:16px;border:1px solid #e5ebf0;border-radius:12px;background:#fff}
.history-title{display:flex;align-items:center;justify-content:space-between;margin-bottom:12px}
.history-title h3{margin:0 0 4px;color:#1f2d3d;font-size:15px}.history-title p{margin:0;color:#8793a1;font-size:12px}
.metrics-row{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-bottom:20px}.linked-metrics{grid-template-columns:repeat(3,1fr)}
.metric-card{padding:20px;border-radius:12px;background:#f8fafc;border:1px solid #eef2f6;transition:all .2s}
.metric-card:hover{box-shadow:0 4px 16px rgba(0,0,0,.08)}
.metric-card.pass{border-color:#23a577;background:linear-gradient(135deg,#fff 0%,#eefaf5 100%)}
.metric-card.fail{border-color:#de5961;background:linear-gradient(135deg,#fff 0%,#fff1f2 100%)}
.metric-label{font-size:13px;color:#718091;margin-bottom:8px}
.metric-value{font-size:32px;font-weight:700;color:#1f2d3d;line-height:1.1}
.metric-tag{margin-top:8px;display:flex;align-items:center;gap:8px;font-size:12px;color:#909399}
.detail-grid{display:grid;grid-template-columns:minmax(0,1fr);gap:20px;min-width:0;max-width:100%}
.col-left{display:flex;flex-direction:column;gap:16px}
.col-right,.panel{box-sizing:border-box;min-width:0;max-width:100%}
.panel{padding:16px;border:1px solid #ebeef5;border-radius:12px;background:#fff}
.panel h3{margin:0 0 12px;font-size:15px;color:#1f2d3d;font-weight:600}
.panel-sub{font-size:12px;color:#909399;font-weight:400;margin-left:8px}
.table-panel{padding:0;overflow:hidden}
.table-panel h3{padding:16px 16px 12px;margin:0;border-bottom:1px solid #ebeef5}
:deep(.table-panel .el-table),:deep(.table-panel .el-table__inner-wrapper),:deep(.table-panel .el-table__header-wrapper),:deep(.table-panel .el-table__body-wrapper){box-sizing:border-box;max-width:100%;min-width:0}
:deep(.table-panel .el-table__header),:deep(.table-panel .el-table__body){table-layout:fixed;max-width:100%}
:deep(.table-panel .el-table__cell){min-width:0}
.matrix{width:100%;border-collapse:collapse}
.matrix th,.matrix td{padding:0;text-align:center;border:1px solid #ebeef5}
.matrix th{background:#f5f7fa;padding:10px 8px;font-size:12px;color:#606266;font-weight:500}
.matrix .col-idx{width:120px}
.matrix .row-idx{width:90px;background:#f5f7fa;font-size:12px;color:#606266;font-weight:500;padding:12px 8px}
.matrix td{padding:14px 8px}
.matrix .good{background:#eefaf5}
.matrix .good .cell-val{color:#16845d}
.matrix .bad{background:#fff1f2}
.matrix .bad .cell-val{color:#c6414b}
.cell-val{font-size:24px;font-weight:700}
.cell-label{font-size:11px;color:#909399;margin-top:4px}
.info-list{display:flex;flex-direction:column}
.info-item{display:flex;justify-content:space-between;align-items:center;padding:10px 0;border-bottom:1px solid #f0f2f5;font-size:13px}
.info-item:last-child{border-bottom:none}
.info-item span{color:#718091}
.info-item b{color:#1f2d3d;font-weight:600}
.good-text{color:#16845d !important}
.bad-text{color:#c6414b !important}
.score{font-weight:600;color:#1f2d3d}
.expand-detail{padding:12px 20px;line-height:1.8;font-size:13px}
.expand-detail p{margin:4px 0}
.match-detail{box-sizing:border-box;max-width:100%;min-width:0;overflow:hidden;padding:16px 22px;background:#fbfcfe;border-top:1px solid #edf1f5}
.match-detail-summary{display:flex;flex-wrap:wrap;gap:12px 28px;min-width:0;max-width:100%;padding-bottom:13px;border-bottom:1px solid #e9eef3;color:#536576;font-size:13px}
.match-detail-summary span{display:flex;align-items:center;gap:6px;min-width:0;max-width:100%;overflow-wrap:anywhere}
.match-detail-summary b{color:#263d50}
.skill-detail-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;min-width:0;max-width:100%;margin-top:13px}
.skill-detail-grid section{box-sizing:border-box;min-width:0;max-width:100%;overflow:hidden;padding:12px;border:1px solid #e5ebf0;border-radius:8px;background:#fff}
.skill-detail-grid h4{margin:0 0 9px;color:#526576;font-size:12px}
.skill-tags{display:flex;flex-wrap:wrap;gap:6px;min-width:0;max-width:100%;min-height:24px;overflow:hidden}
:deep(.skill-tags .el-tag){box-sizing:border-box;max-width:100%;overflow-wrap:anywhere;white-space:normal}
.empty-detail{color:#9aa7b3;font-size:12px;line-height:22px}
.job-description{max-width:100%;margin:13px 0 0;padding-top:12px;border-top:1px solid #e9eef3;color:#637586;font-size:12px;line-height:1.7;white-space:pre-wrap;overflow-wrap:anywhere;word-break:break-word}
.matched-detail{border-color:#d9eee5!important}
.missing-detail{border-color:#f3d9dd!important}
@media(max-width:800px){.skill-detail-grid{grid-template-columns:1fr}.match-detail-summary{gap:8px 16px}}
@media(max-width:1100px){.detail-grid{grid-template-columns:1fr}}
@media(max-width:700px){.metrics-row{grid-template-columns:repeat(2,1fr)}.eval-header{flex-direction:column;gap:12px;align-items:flex-start}}
</style>
