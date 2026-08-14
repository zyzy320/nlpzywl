<template>
  <section class="match-evaluator">
    <header class="block-head"><div><small>JOB MATCH ACCURACY EVALUATION</small><h2>人岗匹配准确率评测</h2><p>上传人工标注的简历—岗位样本，调用项目正式匹配算法并计算分类指标。</p></div><el-tag type="success" effect="plain">真实算法评测</el-tag></header>
    <div class="rules"><span>至少100组测试用例</span><span>正负样本建议接近1:1</span><span>默认匹配阈值60分</span><span>验收准确率≥90%</span></div>
    <div class="upload-panel">
      <el-upload drag :auto-upload="false" :show-file-list="false" accept=".xlsx" :limit="1" @change="selectFile">
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">拖拽人岗匹配评测Excel到这里，或<em>点击选择</em></div>
        <template #tip><div class="el-upload__tip">每行是一组结构化简历、岗位和人工gold_match标签；评测过程不写入业务数据库。</div></template>
      </el-upload>
      <aside><h3>运行参数</h3><label>判定为匹配的最低分</label><el-slider v-model="threshold" :min="0" :max="100" show-input /><el-button @click="downloadTemplateFile">下载标准Excel模板</el-button><el-button type="primary" :disabled="!file" :loading="running" @click="runEvaluation">{{ running ? '正在评测' : '开始准确率评测' }}</el-button><div v-if="file" class="chosen"><b>{{ file.name }}</b><span>{{ fileSize(file.size) }}</span></div></aside>
    </div>
    <el-alert v-if="errorMessage" type="error" :title="errorMessage" :closable="false" show-icon />
    <template v-if="result">
      <div class="metrics">
        <article :class="result.passed ? 'pass' : 'fail'"><span>Accuracy</span><strong>{{ percent(result.metrics.accuracy) }}</strong><small>{{ result.passed ? '达到赛题90%验收线' : '未达到赛题90%验收线' }}</small></article>
        <article><span>Precision</span><strong>{{ percent(result.metrics.precision) }}</strong><small>TP / (TP + FP)</small></article>
        <article><span>Recall</span><strong>{{ percent(result.metrics.recall) }}</strong><small>TP / (TP + FN)</small></article>
        <article><span>F1</span><strong>{{ percent(result.metrics.f1) }}</strong><small>Precision与Recall调和平均</small></article>
      </div>
      <div class="evidence">
        <div class="matrix"><h3>混淆矩阵</h3><table><thead><tr><th></th><th>人工匹配</th><th>人工不匹配</th></tr></thead><tbody><tr><th>系统匹配</th><td class="good">TP {{ result.confusionMatrix.tp }}</td><td class="bad">FP {{ result.confusionMatrix.fp }}</td></tr><tr><th>系统不匹配</th><td class="bad">FN {{ result.confusionMatrix.fn }}</td><td class="good">TN {{ result.confusionMatrix.tn }}</td></tr></tbody></table></div>
        <div class="run-info"><h3>本次评测</h3><p><span>总样本</span><b>{{ result.total }}</b></p><p><span>判断正确</span><b>{{ result.correct }}</b></p><p><span>判断错误</span><b>{{ result.incorrect }}</b></p><p><span>算法版本 / 阈值</span><b>{{ result.algorithmVersion }} / {{ result.threshold }}分</b></p></div>
      </div>
      <el-table :data="result.results" stripe max-height="560" row-key="sampleId">
        <el-table-column prop="sampleId" label="样本ID" width="115" />
        <el-table-column prop="datasetSplit" label="分组" width="105" />
        <el-table-column prop="resumeName" label="简历" min-width="140" show-overflow-tooltip />
        <el-table-column prop="jobTitle" label="岗位" min-width="150" show-overflow-tooltip />
        <el-table-column label="系统得分" width="100"><template #default="{ row }"><b>{{ row.score }}</b></template></el-table-column>
        <el-table-column label="人工标签" width="105"><template #default="{ row }"><el-tag :type="row.goldMatch ? 'success' : 'info'">{{ row.goldMatch ? '匹配' : '不匹配' }}</el-tag></template></el-table-column>
        <el-table-column label="系统判断" width="105"><template #default="{ row }"><el-tag :type="row.predictedMatch ? 'primary' : 'info'">{{ row.predictedMatch ? '匹配' : '不匹配' }}</el-tag></template></el-table-column>
        <el-table-column label="结果" width="90"><template #default="{ row }"><el-tag :type="row.correct ? 'success' : 'danger'">{{ row.correct ? '正确' : '误判' }}</el-tag></template></el-table-column>
        <el-table-column type="expand" width="50"><template #default="{ row }"><div class="detail"><p><b>维度得分：</b>{{ dimensions(row.dimensionScores) }}</p><p><b>已匹配技能：</b>{{ list(row.matchedSkills) }}</p><p><b>缺失技能：</b>{{ list(row.missingSkills) }}</p></div></template></el-table-column>
      </el-table>
    </template>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { downloadJobMatchTemplate, runJobMatchEvaluation } from '@/api/enterprise/evaluationBackend'
const file = ref(null), threshold = ref(60), running = ref(false), result = ref(null), errorMessage = ref('')
function selectFile(item) { file.value = item.raw; result.value = null; errorMessage.value = '' }
async function runEvaluation() { running.value = true; errorMessage.value = ''; try { const form = new FormData(); form.append('file', file.value); form.append('threshold', threshold.value); const response = await runJobMatchEvaluation(form); result.value = response.data; ElMessage.success('人岗匹配评测完成，准确率' + percent(result.value.metrics.accuracy)) } catch (error) { errorMessage.value = error.message || '人岗匹配评测失败' } finally { running.value = false } }
async function downloadTemplateFile() { try { const response = await downloadJobMatchTemplate(); const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' }); const url = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = 'job_match_evaluation_template.xlsx'; a.click(); URL.revokeObjectURL(url) } catch (error) { ElMessage.error(error.message || '模板下载失败') } }
function percent(value) { return value == null ? '--' : (Number(value) * 100).toFixed(1) + '%' }
function fileSize(size) { return size < 1024 * 1024 ? (size / 1024).toFixed(1) + 'KB' : (size / 1024 / 1024).toFixed(1) + 'MB' }
function list(value) { return Array.isArray(value) && value.length ? value.join('、') : '--' }
function dimensions(value) { return Array.isArray(value) && value.length ? value.map(item => item.name + ' ' + item.score + '分').join('；') : '--' }
</script>

<style scoped>
.match-evaluator{padding:22px;border:1px solid #dce7ec;border-radius:16px;background:#fff}.block-head{display:flex;justify-content:space-between;gap:20px}.block-head small{color:#d17818;font-weight:800;letter-spacing:.09em}.block-head h2{margin:5px 0;font-size:24px}.block-head p{margin:0;color:#7d8b9c}.rules{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin:18px 0}.rules span{padding:12px;border-radius:9px;color:#6c5942;background:#fff7e9}.upload-panel{display:grid;grid-template-columns:minmax(0,1fr) 340px;gap:18px}.upload-panel aside{display:flex;flex-direction:column;gap:10px;padding:18px;border-radius:12px;background:#f8fafc}.upload-panel h3{margin:0}.upload-panel label{color:#718091;font-size:12px}.chosen{display:flex;flex-direction:column;padding:10px;border-radius:8px;background:#edf4f7}.chosen span{color:#8493a2;font-size:11px}.metrics{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin:20px 0}.metrics article{padding:17px;border-top:4px solid #4b7fb0;border-radius:10px;background:#f8fafc}.metrics article.pass{border-color:#23a577}.metrics article.fail{border-color:#de5961}.metrics span,.metrics small{display:block;color:#778899}.metrics strong{display:block;margin:8px 0;font-size:27px}.evidence{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:18px}.matrix,.run-info{padding:16px;border:1px solid #e4ebef;border-radius:11px}.matrix h3,.run-info h3{margin:0 0 12px}.matrix table{width:100%;border-collapse:collapse}.matrix th,.matrix td{padding:12px;border:1px solid #e4ebef;text-align:center}.matrix .good{color:#16845d;background:#eefaf5}.matrix .bad{color:#c6414b;background:#fff1f2}.run-info p{display:flex;justify-content:space-between;margin:0;padding:9px;border-bottom:1px solid #edf1f3}.detail{padding:5px 24px;line-height:1.8}@media(max-width:900px){.rules,.metrics,.evidence,.upload-panel{grid-template-columns:1fr}.block-head{flex-direction:column}}
</style>