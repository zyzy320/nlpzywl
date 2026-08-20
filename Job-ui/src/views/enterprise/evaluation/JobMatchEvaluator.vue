<template>
  <section class="match-evaluator">
    <header class="eval-header">
      <div class="header-left">
        <h2>人岗匹配智能评测</h2>
      </div>
      <div class="header-right">
        <span class="threshold-label">判定阈值</span>
        <el-slider v-model="threshold" :min="0" :max="100" show-input :show-input-controls="true" input-size="small" style="width:220px" />
        <el-button type="success" :loading="autoRunning" @click="autoRunEvaluation">
          {{ autoRunning ? '评测中...' : '一键智能评测' }}
        </el-button>
      </div>
    </header>

    <el-alert v-if="errorMessage" type="error" :title="errorMessage" :closable="false" show-icon style="margin-bottom:16px" />

    <div v-if="!result" class="empty-state">
      <el-icon :size="48" color="#c0c4cc"><DataAnalysis /></el-icon>
      <p>调整判定阈值后点击「一键智能评测」，系统将基于真实的简历与岗位数据自动生成评测样本。</p>
    </div>

    <template v-if="result">
      <div class="metrics-row">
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
          <div class="panel">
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
            <h3>本次评测</h3>
            <div class="info-list">
              <div class="info-item"><span>总样本数</span><b>{{ result.total }}</b></div>
              <div class="info-item"><span>判断正确</span><b class="good-text">{{ result.correct }}</b></div>
              <div class="info-item"><span>判断错误</span><b class="bad-text">{{ result.incorrect }}</b></div>
              <div class="info-item"><span>算法版本</span><b>{{ result.algorithmVersion }}</b></div>
              <div class="info-item"><span>判定阈值</span><b>{{ result.threshold }} 分</b></div>
              <div class="info-item" v-if="result.resumeCount != null"><span>简历来源</span><b>{{ result.resumeCount }} 份</b></div>
              <div class="info-item" v-if="result.jobCount != null"><span>岗位来源</span><b>{{ result.jobCount }} 个</b></div>
            </div>
          </div>
        </div>

        <div class="col-right">
          <div class="panel table-panel">
            <h3>评测明细 <span class="panel-sub">共 {{ result.results.length }} 组</span></h3>
            <el-table :data="result.results" stripe height="560" row-key="sampleId" :header-cell-style="{background:'#f5f7fa',color:'#606266'}">
              <el-table-column prop="sampleId" label="样本ID" width="110" />
              <el-table-column prop="resumeName" label="简历" min-width="120" show-overflow-tooltip />
              <el-table-column prop="jobTitle" label="岗位" min-width="130" show-overflow-tooltip />
              <el-table-column label="得分" width="80" align="center">
                <template #default="{ row }">
                  <span class="score">{{ row.score }}</span>
                </template>
              </el-table-column>
              <el-table-column label="人工" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.goldMatch ? 'success' : 'info'" size="small">{{ row.goldMatch ? '匹配' : '不匹配' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="系统" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.predictedMatch ? 'primary' : 'info'" size="small">{{ row.predictedMatch ? '匹配' : '不匹配' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="结果" width="70" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.correct ? 'success' : 'danger'" size="small" effect="dark">{{ row.correct ? '正确' : '误判' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column type="expand">
                <template #default="{ row }">
                  <div class="expand-detail">
                    <p><b>维度得分：</b>{{ dimensions(row.dimensionScores) }}</p>
                    <p><b>已匹配技能：</b>{{ list(row.matchedSkills) }}</p>
                    <p><b>缺失技能：</b>{{ list(row.missingSkills) }}</p>
                  </div>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </template>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { DataAnalysis } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { autoRunJobMatchEvaluation } from '@/api/enterprise/evaluationBackend'

const threshold = ref(60)
const autoRunning = ref(false)
const result = ref(null)
const errorMessage = ref('')

async function autoRunEvaluation() {
  autoRunning.value = true
  errorMessage.value = ''
  try {
    const response = await autoRunJobMatchEvaluation(threshold.value)
    result.value = response.data
    ElMessage.success('智能评测完成，共' + result.value.total + '组样本，准确率' + percent(result.value.metrics.accuracy))
  } catch (error) {
    errorMessage.value = error.message || '智能评测失败'
  } finally {
    autoRunning.value = false
  }
}

function percent(value) { return value == null ? '--' : (Number(value) * 100).toFixed(1) + '%' }
function list(value) { return Array.isArray(value) && value.length ? value.join('、') : '--' }
function dimensions(value) { return Array.isArray(value) && value.length ? value.map(item => item.name + ' ' + item.score + '分').join('；') : '--' }
</script>

<style scoped>
.match-evaluator{padding:24px;border-radius:16px;background:#fff;box-shadow:0 2px 12px rgba(0,0,0,.06)}
.eval-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid #ebeef5}
.eval-header h2{margin:0;font-size:20px;color:#1f2d3d;font-weight:600}
.header-right{display:flex;align-items:center;gap:12px}
.threshold-label{font-size:14px;color:#606266;font-weight:500}
.empty-state{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:60px 20px;color:#909399}
.empty-state p{margin-top:16px;font-size:14px;text-align:center;max-width:420px;line-height:1.6}
.metrics-row{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-bottom:20px}
.metric-card{padding:20px;border-radius:12px;background:#f8fafc;border:1px solid #eef2f6;transition:all .2s}
.metric-card:hover{box-shadow:0 4px 16px rgba(0,0,0,.08)}
.metric-card.pass{border-color:#23a577;background:linear-gradient(135deg,#fff 0%,#eefaf5 100%)}
.metric-card.fail{border-color:#de5961;background:linear-gradient(135deg,#fff 0%,#fff1f2 100%)}
.metric-label{font-size:13px;color:#718091;margin-bottom:8px}
.metric-value{font-size:32px;font-weight:700;color:#1f2d3d;line-height:1.1}
.metric-tag{margin-top:8px;display:flex;align-items:center;gap:8px;font-size:12px;color:#909399}
.detail-grid{display:grid;grid-template-columns:340px 1fr;gap:20px}
.col-left{display:flex;flex-direction:column;gap:16px}
.panel{padding:16px;border:1px solid #ebeef5;border-radius:12px;background:#fff}
.panel h3{margin:0 0 12px;font-size:15px;color:#1f2d3d;font-weight:600}
.panel-sub{font-size:12px;color:#909399;font-weight:400;margin-left:8px}
.table-panel{padding:0;overflow:hidden}
.table-panel h3{padding:16px 16px 12px;margin:0;border-bottom:1px solid #ebeef5}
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
@media(max-width:1100px){.detail-grid{grid-template-columns:1fr}}
@media(max-width:700px){.metrics-row{grid-template-columns:repeat(2,1fr)}.eval-header{flex-direction:column;gap:12px;align-items:flex-start}}
</style>