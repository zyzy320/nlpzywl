<template>
  <section class="resume-evaluator">


    <div class="evaluation-uploads">
      <article :class="{ ready: zipFile }">
        <header><b>① 原始简历输入</b><el-tag v-if="zipFile" type="success" size="small">已选择</el-tag></header>
        <p>将 PDF / DOC / DOCX 简历打成一个 ZIP，文件名用于关联人工标注。</p>
        <el-upload :auto-upload="false" :show-file-list="false" accept=".zip" :limit="1" @change="selectZip"><el-button><el-icon><UploadFilled /></el-icon>{{ zipFile?.name || '选择简历 ZIP' }}</el-button></el-upload>
        <small>最多200份，ZIP最大100MB，单份不超过20MB</small>
      </article>
      <article :class="{ ready: goldFile }">
        <header><b>② 人工标注金标准</b><el-tag v-if="goldFile" type="success" size="small">已选择</el-tag></header>
        <p>JSON 的 <code>file_name</code> 必须与 ZIP 内简历文件名完全对应。</p>
        <div class="gold-actions"><el-upload :auto-upload="false" :show-file-list="false" accept=".json" :limit="1" @change="selectGold"><el-button><el-icon><Files /></el-icon>{{ goldFile?.name || '选择金标准 JSON' }}</el-button></el-upload><el-button link type="primary" @click="downloadTemplate">下载标注模板</el-button></div>
        <small>只评测人工答案非空字段；正式验收建议60～100份</small>
      </article>
    </div>

    <div class="actions">
      <div v-if="zipFile || goldFile"><b>{{ zipFile?.name || '未选择ZIP' }} · {{ goldFile?.name || '未选择金标准' }}</b><span v-if="zipFile">原始包 {{ fileSize(zipFile.size) }}</span></div>
      <el-button type="primary" size="large" :disabled="!zipFile || !goldFile" :loading="parsing" @click="startParse">{{ parsing ? '正在解析并评分' : '开始准确率评测' }}</el-button>
    </div>
    <el-alert v-if="errorMessage" type="error" :title="errorMessage" :closable="false" show-icon />
    <el-alert v-if="summary" class="validation-alert" :type="summary.validation?.recommendedSampleCountReached ? 'success' : 'warning'" :closable="false" show-icon>
      <template #title>{{ summary.restored ? '已从数据库恢复最近一次评测：' : '文件预检通过：' }}{{ summary.validation?.matchedSampleCount }}份简历与人工标注完全对应</template>
      <span v-if="!summary.validation?.recommendedSampleCountReached">当前{{ summary.validation?.goldSampleCount }}份，建议补足到60～100份后用于正式验收。</span>
    </el-alert>

    <template v-if="summary">
      <div class="summary accuracy-summary">
        <article :class="scoreTone(summary.overall?.metricValue)"><span>简历解析综合得分</span><strong>{{ percent(summary.overall?.metricValue) }}</strong><small>验收阈值≥90%</small></article>
        <article><span>基础字段准确率</span><strong>{{ percent(summary.overall?.scalarAccuracy) }}</strong><small>正确字段/有效标注字段</small></article>
        <article><span>技能Precision / Recall</span><strong class="double">{{ percent(summary.overall?.skillPrecision) }} / {{ percent(summary.overall?.skillRecall) }}</strong><small>技能集合匹配</small></article>
        <article :class="scoreTone(summary.overall?.skillF1)"><span>技能F1</span><strong>{{ percent(summary.overall?.skillF1) }}</strong><small>Precision与Recall调和平均</small></article>
        <article><span>评测样本</span><strong>{{ summary.evaluated }}/{{ summary.total }}</strong><small>失败解析{{ summary.failed }}份</small></article>
      </div>

      <div class="detail-toggle"><div><b>详细评测结果</b><span>字段指标、逐份简历对比与完整解析内容</span></div><el-button type="primary" plain @click="detailsExpanded = !detailsExpanded">{{ detailsExpanded ? '收起详细结果' : '展开详细结果' }}</el-button></div>
      <div v-show="detailsExpanded" class="detail-results">
      <div class="metrics-panel">
        <header class="result-toolbar"><div><h3>字段级准确率</h3><p>基础字段归一化匹配，工作年限允许±0.1年；技能按集合计算。</p></div><el-tag type="info">{{ summary.algorithmVersion }}</el-tag></header>
        <el-table :data="summary.fieldMetrics || []" size="small" stripe>
          <el-table-column label="字段" min-width="135"><template #default="{ row }"><b>{{ row.label }}</b><small class="field-key">{{ row.field }}</small></template></el-table-column>
          <el-table-column label="准确率 / F1" width="130"><template #default="{ row }"><b :class="row.passed ? 'good' : 'bad'">{{ percent(row.metricValue) }}</b></template></el-table-column>
          <el-table-column label="Precision" width="105"><template #default="{ row }">{{ percent(row.precision) }}</template></el-table-column>
          <el-table-column label="Recall" width="95"><template #default="{ row }">{{ percent(row.recall) }}</template></el-table-column>
          <el-table-column label="F1" width="90"><template #default="{ row }">{{ percent(row.f1) }}</template></el-table-column>
          <el-table-column label="正确/有效" width="100"><template #default="{ row }">{{ row.correct }}/{{ row.evaluated }}</template></el-table-column>
          <el-table-column label="验收" width="90"><template #default="{ row }"><el-tag :type="row.passed ? 'success' : 'danger'" size="small">{{ row.passed ? '达标' : '未达标' }}</el-tag></template></el-table-column>
        </el-table>
      </div>
      <div class="result-panel">
        <header class="result-toolbar">
          <div><h3>逐简历算法—人工对比</h3><p>展开查看不一致字段；点击五维卡片查看完整算法内容与人工答案。</p></div>
          <div class="filters">
            <el-input v-model="keyword" clearable placeholder="搜索文件名或姓名" :prefix-icon="Search" />
            <el-select v-model="statusFilter" style="width:140px"><el-option label="全部样本" value="ALL" /><el-option label="完全正确" value="PASSED" /><el-option label="存在差异" value="FAILED" /></el-select>
          </div>
        </header>

        <el-empty v-if="!filteredResults.length" description="没有符合条件的解析结果" />
        <el-collapse v-else v-model="activeItems" class="resume-list">
          <el-collapse-item v-for="(row, index) in filteredResults" :key="row.fileName + index" :name="row.fileName + index">
            <template #title>
              <div class="resume-row">
                <span class="status-dot" :class="{ success: row.passed }"></span>
                <div class="resume-file"><b>{{ row.fields?.name || row.fileName }}</b><small>{{ row.fileName }}</small></div>
                <div class="row-meta"><el-tag :type="row.passed ? 'success' : 'danger'" size="small">{{ row.passed ? '完全一致' : (row.errorCount || 0) + '项差异' }}</el-tag><span v-if="row.status === 'SUCCESS'">字段准确率 {{ percent(row.fieldAccuracy) }}</span><span>{{ row.durationMs }}ms</span></div>
              </div>
            </template>

            <div v-if="row.status === 'FAILED'" class="failure-detail"><b>失败原因</b><p>{{ row.message || '未返回失败原因' }}</p></div>
            <div v-else class="resume-detail">
              <div class="identity-strip">
                <span><small>求职意向</small><b>{{ row.fields?.jobIntent || '--' }}</b></span>
                <span><small>联系电话</small><b>{{ row.fields?.phone || '--' }}</b></span>
                <span><small>电子邮箱</small><b>{{ row.fields?.email || '--' }}</b></span>
                <span><small>所在城市</small><b>{{ row.fields?.city || '--' }}</b></span>
              </div>

              <div class="dimension-grid">
                <article class="dimension-card education" role="button" tabindex="0" @click="openDimension('education', row)" @keydown.enter="openDimension('education', row)">
                  <header><span>01</span><b>学历专业</b></header>
                  <strong>{{ [row.fields?.educationLevel, row.fields?.major].filter(Boolean).join(' · ') || '待补充' }}</strong>
                  <p>{{ row.fields?.school || compact(row.fields?.education, 80) }}</p>
                </article>
                <article class="dimension-card project" role="button" tabindex="0" @click="openDimension('project', row)" @keydown.enter="openDimension('project', row)">
                  <header><span>02</span><b>项目经历</b></header>
                  <strong>{{ row.fields?.projectCount || 0 }} 个项目</strong>
                  <p>{{ compact(row.fields?.project, 100) }}</p>
                </article>
                <article class="dimension-card experience" role="button" tabindex="0" @click="openDimension('experience', row)" @keydown.enter="openDimension('experience', row)">
                  <header><span>03</span><b>工作年限</b></header>
                  <strong>{{ row.fields?.workYears ? row.fields.workYears + ' 年' : '待补充' }}</strong>
                  <p>识别 {{ row.fields?.workExperienceCount || 0 }} 段任职经历</p>
                </article>
                <article class="dimension-card stability" role="button" tabindex="0" @click="openDimension('stability', row)" @keydown.enter="openDimension('stability', row)">
                  <header><span>04</span><b>稳定性</b><el-tag :type="stabilityType(row.fields?.stabilityScore)" size="small">{{ row.fields?.stabilityLevel || '待核验' }}</el-tag></header>
                  <strong>{{ Number(row.fields?.stabilityScore || 0) > 0 ? row.fields.stabilityScore + ' 分' : '暂无评分' }}</strong>
                  <p>{{ row.fields?.stabilityEvidence || '未识别到完整任职日期' }}</p>
                </article>
                <article class="dimension-card skills" role="button" tabindex="0" @click="openDimension('skills', row)" @keydown.enter="openDimension('skills', row)">
                  <header><span>05</span><b>专业技能</b></header>
                  <strong>{{ row.fields?.skillCount || 0 }} 项技能</strong>
                  <p>{{ compact(row.fields?.skills, 100) }}</p>
                </article>
              </div>

              <div class="comparison-box">
                <h4>算法解析与人工金标准差异</h4>
                <el-table v-if="row.errors?.length" :data="row.errors" size="small" stripe>
                  <el-table-column label="字段" width="130"><template #default="{ row: error }">{{ fieldLabel(error.field) }}</template></el-table-column>
                  <el-table-column label="人工金标准" min-width="220"><template #default="{ row: error }"><span class="wrap-value">{{ displayExpected(error) }}</span></template></el-table-column>
                  <el-table-column label="算法解析结果" min-width="220"><template #default="{ row: error }"><span class="wrap-value bad">{{ displayActual(error) }}</span></template></el-table-column>
                </el-table>
                <el-alert v-else title="该样本全部标注字段均与人工金标准一致" type="success" :closable="false" show-icon />
              </div>

              <el-collapse class="evidence-list">
                <el-collapse-item title="查看完整解析文本" name="evidence">
                  <dl><dt>教育经历</dt><dd>{{ row.fields?.education || '--' }}</dd><dt>工作经历</dt><dd>{{ row.fields?.work || '--' }}</dd><dt>项目经历</dt><dd>{{ row.fields?.project || '--' }}</dd><dt>专业技能</dt><dd>{{ row.fields?.skills || '--' }}</dd></dl>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
      </div>
    </template>
    <el-dialog v-model="dimensionDialogVisible" :title="dimensionDetail.title" width="min(720px, 92vw)" class="dimension-dialog" destroy-on-close>
      <div class="dialog-summary" :class="dimensionDetail.type">
        <small>{{ dimensionDetail.index }} / RESUME DIMENSION</small>
        <strong>{{ dimensionDetail.headline }}</strong>
        <p>{{ dimensionDetail.description }}</p>
      </div>
      <div v-if="dimensionDetail.metrics?.length" class="dialog-metrics">
        <span v-for="item in dimensionDetail.metrics" :key="item.label"><small>{{ item.label }}</small><b>{{ item.value }}</b></span>
      </div>
      <div class="dialog-sections">
        <section v-for="section in dimensionDetail.sections" :key="section.label">
          <h4>{{ section.label }}</h4>
          <div>{{ section.content || '未识别到相关内容' }}</div>
        </section>
      </div>
      <template #footer><el-button type="primary" @click="dimensionDialogVisible = false">关闭</el-button></template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Files, Search, UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getLatestResumeParseEvaluation, runResumeParseEvaluation } from '@/api/enterprise/evaluationBackend'

const zipFile = ref(null), goldFile = ref(null), parsing = ref(false), summary = ref(null), errorMessage = ref('')
const keyword = ref(''), statusFilter = ref('ALL'), activeItems = ref([]), detailsExpanded = ref(false)
const dimensionDialogVisible = ref(false), dimensionDetail = ref({ title: '', index: '', type: '', headline: '', description: '', metrics: [], sections: [] })
const filteredResults = computed(() => {
  const word = keyword.value.trim().toLowerCase()
  return (summary.value?.results || []).filter(row => {
    const statusMatched = statusFilter.value === 'ALL' || (statusFilter.value === 'PASSED' ? row.passed : !row.passed)
    const textMatched = !word || [row.fileName, row.fields?.name].filter(Boolean).join(' ').toLowerCase().includes(word)
    return statusMatched && textMatched
  })
})

function resetResult() { summary.value = null; errorMessage.value = ''; keyword.value = ''; statusFilter.value = 'ALL'; activeItems.value = []; detailsExpanded.value = false }
function selectZip(file) { zipFile.value = file.raw; resetResult() }
function selectGold(file) { goldFile.value = file.raw; resetResult() }
async function startParse() {
  parsing.value = true
  errorMessage.value = ''
  try {
    const form = new FormData()
    form.append('rawFile', zipFile.value)
    form.append('goldFile', goldFile.value)
    const response = await runResumeParseEvaluation(form)
    summary.value = response.data
    const firstDifference = summary.value.results?.find(row => !row.passed)
    const first = firstDifference || summary.value.results?.[0]
    activeItems.value = first ? [first.fileName + summary.value.results.indexOf(first)] : []
    ElMessage.success('评测完成：' + summary.value.evaluated + '份简历已与人工金标准对比')
  } catch (error) { errorMessage.value = error.message || '简历解析准确率评测失败' }
  finally { parsing.value = false }
}
async function restoreLatestResult() {
  try {
    const response = await getLatestResumeParseEvaluation()
    if (!response.data) return
    summary.value = response.data
    const firstDifference = summary.value.results?.find(row => !row.passed)
    const first = firstDifference || summary.value.results?.[0]
    activeItems.value = first ? [first.fileName + summary.value.results.indexOf(first)] : []
  } catch (error) {
    errorMessage.value = error.message || '读取历史简历评测结果失败'
  }
}
onMounted(restoreLatestResult)
function downloadTemplate() {
  const template = { dataset: { name: '简历解析人工金标准', version: 'v1.0' }, samples: [{ sample_id: 'RES001', file_name: 'RES001.pdf', gold: { name: '张三', phone: '13800138000', email: 'zhangsan@example.com', job_intent: 'Java开发工程师', city: '合肥', education_level: '本科', school: 'XX理工大学', major: '计算机科学与技术', project_count: 4, work_years: 0.3, work_experience_count: 1, stability_level: '风险', skills: ['Java', 'Spring Boot', 'MySQL', 'Redis', 'MyBatis', 'Git'] } }] }
  const blob = new Blob([JSON.stringify(template, null, 2)], { type: 'application/json;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = 'resume_gold_template.json'
  link.click()
  URL.revokeObjectURL(url)
}
function fileSize(size) { return size < 1024 * 1024 ? (size / 1024).toFixed(1) + 'KB' : (size / 1024 / 1024).toFixed(1) + 'MB' }
function compact(value, length = 100) { return value ? value.replace(/\s+/g, ' ').slice(0, length) : '--' }
function percent(value) { return value == null ? '--' : (Number(value) * 100).toFixed(1) + '%' }
function scoreTone(value) { return value >= .9 ? 'success' : value >= .8 ? 'warning' : 'failed' }
function stabilityType(value) { const score = Number(value || 0); return score >= 80 ? 'success' : score >= 60 ? 'warning' : score > 0 ? 'danger' : 'info' }
function fieldLabel(field) { return ({ name: '姓名', phone: '联系电话', email: '电子邮箱', jobIntent: '求职意向', city: '所在城市', educationLevel: '最高学历', school: '毕业院校', major: '所学专业', projectCount: '项目数量', workYears: '工作年限', workExperienceCount: '任职段数', stabilityLevel: '稳定性等级', skills: '专业技能', parse: '文件解析' }[field] || field) }
function stringify(value) { if (value == null || value === '') return '--'; return typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value) }
function displayExpected(error) { return error.field === 'skills' ? '缺少：' + stringify(error.missing) : stringify(error.expected) }
function displayActual(error) { return error.field === 'skills' ? '多识别：' + stringify(error.extra) : stringify(error.actual) }
function goldValue(gold, ...keys) { for (const key of keys) if (gold?.[key] !== undefined && gold?.[key] !== '') return gold[key]; return '--' }
function openDimension(type, row) {
  const fields = row.fields || {}, gold = row.gold || {}
  const detail = { type, title: '', index: '', headline: '', description: '同时展示算法解析内容与人工标注，便于人工复核。', metrics: [], sections: [] }
  if (type === 'education') Object.assign(detail, { title: '学历专业对比详情', index: '01', headline: [fields.educationLevel, fields.major].filter(Boolean).join(' · ') || '待补充', metrics: [{ label: '算法最高学历', value: fields.educationLevel || '--' }, { label: '人工最高学历', value: goldValue(gold, 'education_level', 'educationLevel') }, { label: '人工专业', value: goldValue(gold, 'major', 'specialty') }], sections: [{ label: '算法提取的完整教育经历', content: fields.education }, { label: '人工标注', content: stringify({ education_level: goldValue(gold, 'education_level', 'educationLevel'), school: goldValue(gold, 'school', 'university'), major: goldValue(gold, 'major', 'specialty') }) }] })
  if (type === 'project') Object.assign(detail, { title: '项目经历对比详情', index: '02', headline: (fields.projectCount || 0) + ' 个项目', metrics: [{ label: '算法项目数', value: fields.projectCount || 0 }, { label: '人工项目数', value: goldValue(gold, 'project_count', 'projectCount') }], sections: [{ label: '算法提取的完整项目经历', content: fields.project }, { label: '人工标注', content: stringify({ project_count: goldValue(gold, 'project_count', 'projectCount') }) }] })
  if (type === 'experience') Object.assign(detail, { title: '工作年限对比详情', index: '03', headline: fields.workYears ? fields.workYears + ' 年' : '待补充', metrics: [{ label: '算法工作年限', value: fields.workYears ? fields.workYears + ' 年' : '--' }, { label: '人工工作年限', value: goldValue(gold, 'work_years', 'workYears') }, { label: '人工任职段数', value: goldValue(gold, 'work_experience_count', 'workExperienceCount') }], sections: [{ label: '算法提取的完整工作经历', content: fields.work }, { label: '人工标注', content: stringify({ work_years: goldValue(gold, 'work_years', 'workYears'), work_experience_count: goldValue(gold, 'work_experience_count', 'workExperienceCount') }) }] })
  if (type === 'stability') Object.assign(detail, { title: '稳定性分析对比详情', index: '04', headline: Number(fields.stabilityScore || 0) > 0 ? fields.stabilityScore + ' 分 · ' + fields.stabilityLevel : '待核验', metrics: [{ label: '算法评分', value: fields.stabilityScore ? fields.stabilityScore + ' 分' : '--' }, { label: '算法等级', value: fields.stabilityLevel || '--' }, { label: '人工等级', value: goldValue(gold, 'stability_level', 'stabilityLevel') }], sections: [{ label: '算法计算证据', content: fields.stabilityEvidence }, { label: '对应工作经历', content: fields.work }] })
  if (type === 'skills') Object.assign(detail, { title: '专业技能对比详情', index: '05', headline: (fields.skillCount || 0) + ' 项技能', metrics: [{ label: '算法技能数', value: fields.skillCount || 0 }, { label: '人工技能数', value: Array.isArray(gold.skills) ? gold.skills.length : '--' }], sections: [{ label: '算法提取的完整技能', content: fields.skills }, { label: '人工标注技能', content: stringify(goldValue(gold, 'skills', 'professional_skills', 'professionalSkills')) }] })
  dimensionDetail.value = detail
  dimensionDialogVisible.value = true
}
</script>

<style scoped>
.resume-evaluator{padding:22px;border:1px solid #dce7ec;border-radius:16px;background:#fff}.block-head{display:flex;align-items:flex-start;justify-content:space-between;gap:20px}.block-head small{color:#6c5ce7;font-weight:800;letter-spacing:.09em}.block-head h2{margin:5px 0;font-size:24px}.block-head p{margin:0;color:#7d8b9c}.rules{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin:18px 0}.rules span{display:flex;align-items:center;gap:8px;padding:12px;border-radius:9px;color:#546779;background:#f5f7ff}.rules .el-icon{color:#6c5ce7}.actions{display:flex;align-items:center;justify-content:space-between;gap:15px;margin:16px 0}.actions>div{display:flex;flex-direction:column}.actions span{color:#8a97a6;font-size:12px}.summary{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin:20px 0}.summary article{padding:15px;border-left:4px solid #497db5;border-radius:9px;background:#f7fafc}.summary article.success{border-color:#25a477}.summary article.failed{border-color:#df5962}.summary span{display:block;color:#7b8898;font-size:12px}.summary strong{font-size:26px}.result-panel{padding:18px;border:1px solid #e3e9f0;border-radius:14px;background:#f8fafc}.result-toolbar{display:flex;align-items:center;justify-content:space-between;gap:20px;margin-bottom:14px}.result-toolbar h3{margin:0 0 3px}.result-toolbar p{margin:0;color:#81909d;font-size:12px}.filters{display:flex;gap:10px}.filters .el-input{width:240px}.resume-list{border-top:0}.resume-list :deep(.el-collapse-item){margin-bottom:9px;overflow:hidden;border:1px solid #e1e8ee;border-radius:11px;background:#fff}.resume-list :deep(.el-collapse-item__header){height:auto;min-height:65px;padding:10px 16px;border:0}.resume-list :deep(.el-collapse-item__wrap){border:0}.resume-list :deep(.el-collapse-item__content){padding:0}.resume-row{display:grid;width:100%;grid-template-columns:12px minmax(0,1fr) auto;align-items:center;gap:12px;padding-right:12px}.status-dot{width:9px;height:9px;border-radius:50%;background:#e05660}.status-dot.success{background:#21a677}.resume-file{display:flex;min-width:0;flex-direction:column}.resume-file b{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.resume-file small{overflow:hidden;color:#84919e;text-overflow:ellipsis;white-space:nowrap}.row-meta{display:flex;align-items:center;gap:12px;color:#778695;font-size:12px}.resume-detail{padding:4px 17px 17px}.failure-detail{margin:0 17px 17px;padding:15px;border-radius:9px;color:#b53b45;background:#fff1f2}.failure-detail p{margin:5px 0 0}.identity-strip{display:grid;grid-template-columns:repeat(4,1fr);gap:10px;margin-bottom:12px;padding:13px;border-radius:10px;background:#eef3f7}.identity-strip span{display:flex;min-width:0;flex-direction:column}.identity-strip small{color:#81909c}.identity-strip b{overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font-size:12px}.dimension-grid{display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:10px}.dimension-card{min-width:0;padding:14px;border-top:3px solid #6c5ce7;border-radius:10px;background:#fafbff;cursor:pointer;transition:transform .18s,box-shadow .18s}.dimension-card:hover,.dimension-card:focus{outline:none;transform:translateY(-3px);box-shadow:0 10px 24px rgba(48,65,92,.13)}.dimension-card.education{border-color:#409eff}.dimension-card.project{border-color:#20a66a}.dimension-card.experience{border-color:#dc9d32}.dimension-card.stability{border-color:#e0646b}.dimension-card.skills{border-color:#765ddd}.dimension-card header{display:flex;align-items:center;gap:6px;color:#607284}.dimension-card header span{font-size:10px;font-weight:900}.dimension-card header b{font-size:12px}.dimension-card header .el-tag{margin-left:auto}.dimension-card>strong{display:block;margin:12px 0 7px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font-size:17px}.dimension-card p{height:38px;margin:0;overflow:hidden;color:#7a8896;font-size:11px;line-height:19px}.evidence-list{margin-top:11px}.evidence-list :deep(.el-collapse-item__header){min-height:40px;padding:0 12px;border-radius:8px;background:#f5f7fa;font-size:12px}.evidence-list dl{display:grid;grid-template-columns:90px 1fr;gap:8px 12px;padding:13px;margin:0}.evidence-list dt{font-weight:700}.evidence-list dd{margin:0;white-space:pre-wrap;color:#536576}@media(max-width:1250px){.dimension-grid{grid-template-columns:repeat(2,1fr)}.dimension-card:last-child{grid-column:1/-1}}@media(max-width:900px){.rules,.summary,.identity-strip,.dimension-grid{grid-template-columns:1fr 1fr}.block-head,.actions,.result-toolbar{align-items:flex-start;flex-direction:column}.filters{width:100%}.filters .el-input{width:100%}.resume-row{grid-template-columns:12px minmax(0,1fr)}.row-meta{grid-column:2;flex-wrap:wrap}.dimension-card:last-child{grid-column:auto}}@media(max-width:600px){.rules,.summary,.identity-strip,.dimension-grid{grid-template-columns:1fr}.filters{flex-direction:column}.filters .el-select{width:100%!important}.dimension-card:last-child{grid-column:auto}}
.dialog-summary{padding:18px;border-left:4px solid #6c5ce7;border-radius:10px;background:#f6f5ff}.dialog-summary.education{border-color:#409eff;background:#f2f8ff}.dialog-summary.project{border-color:#20a66a;background:#f1fbf6}.dialog-summary.experience{border-color:#dc9d32;background:#fff8eb}.dialog-summary.stability{border-color:#e0646b;background:#fff4f5}.dialog-summary.skills{border-color:#765ddd}.dialog-summary small{display:block;color:#7f8c99;font-weight:800;letter-spacing:.08em}.dialog-summary strong{display:block;margin:7px 0;font-size:23px}.dialog-summary p{margin:0;color:#6d7c8a}.dialog-metrics{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;margin:14px 0}.dialog-metrics span{display:flex;min-width:0;flex-direction:column;padding:12px;border-radius:8px;background:#f3f6f8}.dialog-metrics small{color:#84919e}.dialog-metrics b{overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.dialog-sections section{margin-top:13px}.dialog-sections h4{margin:0 0 7px;color:#33485b}.dialog-sections section>div{max-height:260px;padding:14px;overflow:auto;border:1px solid #e3e9ee;border-radius:9px;color:#526476;background:#fbfcfd;line-height:1.75;white-space:pre-wrap;word-break:break-word}@media(max-width:600px){.dialog-metrics{grid-template-columns:1fr}}.evaluation-uploads{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin:18px 0}.evaluation-uploads article{padding:17px;border:1px dashed #bdcbd5;border-radius:12px;background:#fbfcfd}.evaluation-uploads article.ready{border-color:#54af8c;background:#f3fcf8}.evaluation-uploads header{display:flex;align-items:center;justify-content:space-between}.evaluation-uploads p{margin:8px 0;color:#66788a}.evaluation-uploads small{display:block;margin-top:10px;color:#8996a3}.evaluation-uploads code{color:#5f4ed0}.gold-actions{display:flex;align-items:center;gap:12px}.validation-alert{margin:14px 0}.accuracy-summary{grid-template-columns:repeat(5,1fr)}.accuracy-summary article.warning{border-color:#e6a23c}.accuracy-summary .double{font-size:18px}.accuracy-summary small{display:block;color:#84919e;font-size:11px}.metrics-panel{margin:18px 0;padding:16px;border:1px solid #e3e9f0;border-radius:14px;background:#fff}.metrics-panel .result-toolbar{margin-bottom:12px}.field-key{display:block;color:#8c99a5;font-size:10px;font-weight:400}.good{color:#15966f}.bad{color:#d84f5a}.comparison-box{margin-top:14px;padding:13px;border-radius:9px;background:#f6f8fa}.comparison-box h4{margin:0 0 9px}.wrap-value{white-space:pre-wrap;word-break:break-word}@media(max-width:1250px){.accuracy-summary{grid-template-columns:repeat(3,1fr)}}@media(max-width:900px){.evaluation-uploads,.accuracy-summary{grid-template-columns:1fr 1fr}}@media(max-width:600px){.evaluation-uploads,.accuracy-summary{grid-template-columns:1fr}.gold-actions{align-items:flex-start;flex-direction:column}}
.detail-toggle{display:flex;align-items:center;justify-content:space-between;gap:16px;margin:16px 0;padding:14px 16px;border:1px solid #e1e8ee;border-radius:11px;background:#f8fafc}.detail-toggle>div{display:flex;flex-direction:column}.detail-toggle b{color:#33485b;font-size:14px}.detail-toggle span{margin-top:3px;color:#84919e;font-size:11px}.detail-results{animation:detail-in .18s ease}@keyframes detail-in{from{opacity:0;transform:translateY(-4px)}to{opacity:1;transform:none}}@media(max-width:600px){.detail-toggle{align-items:flex-start;flex-direction:column}.detail-toggle .el-button{width:100%}}
</style>




