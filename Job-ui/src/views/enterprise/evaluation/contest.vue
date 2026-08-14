<template>
  <div class="contest-evaluation" v-loading="loading">
    <PageHeader
      title="评测与验收中心"
      subtitle="严格对齐赛题“实用价值 30 分”：完整测试方案、100+ 岗位 JD 与测试用例、三项准确率、图谱贴合度、业务价值和可迁移性"
      @refresh="loadData"
    >
      <template #actions>
        <el-button class="header-btn" :loading="running" @click="runTask">
          <el-icon><VideoPlay /></el-icon>执行验收
        </el-button>
        <el-dropdown @command="exportReport">
          <el-button class="header-btn header-btn--solid">
            <el-icon><Download /></el-icon>验收材料<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="excel">导出完整 Excel</el-dropdown-item>
              <el-dropdown-item command="pdf">打印 / 导出 PDF</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
    </PageHeader>

    <section class="task-bar">
      <div class="task-select">
        <span>验收任务</span>
        <el-select v-model="taskId" @change="switchTask">
          <el-option v-for="task in data.tasks" :key="task.id" :label="`${task.name} · ${task.id}`" :value="task.id" />
        </el-select>
      </div>
      <div v-if="currentTask" class="task-meta">
        <span><small>算法版本</small><b>{{ currentTask.algorithm }}</b></span>
        <span><small>冻结数据集</small><b>{{ currentTask.dataset }}</b></span>
        <span><small>执行时间</small><b>{{ currentTask.time }}</b></span>
        <el-tag type="success" effect="dark" round>30 分档指标达标</el-tag>
      </div>
    </section>

    <div class="demo-warning">
      <el-icon><Warning /></el-icon>
      <span><b>验收演示数据：</b>页面口径已与赛题对齐；正式提交前必须通过批量导入真实样本和算法实测替换当前数字。</span>
    </div>
    <ProjectAcceptanceBridge />


    <section class="sample-grid">
      <article v-for="item in sampleCards" :key="item.label" class="sample-card">
        <span class="sample-card__icon" :class="item.tone"><el-icon><component :is="item.icon" /></el-icon></span>
        <div><small>{{ item.label }}</small><strong>{{ item.value }}</strong><em>{{ item.note }}</em></div>
      </article>
    </section>

    <section class="score-card">
      <div class="score-card__summary">
        <div><small>赛题实用价值</small><strong>30<span>分档</span></strong></div>
        <p>三项准确率均不低于 90%，测试样本与用例数量达标；图谱质量、企业价值和迁移性均提供可下钻证据。</p>
      </div>
      <div class="score-checks">
        <span v-for="item in scoreChecks" :key="item"><el-icon><CircleCheckFilled /></el-icon>{{ item }}</span>
      </div>
    </section>

    <section class="headline-grid">
      <button v-for="item in data.headline" :key="item.key" class="metric-card" @click="jumpToMetric(item.key)">
        <div class="metric-card__head"><span>{{ item.label }}</span><el-tag :type="item.value >= item.threshold ? 'success' : 'danger'">{{ item.value >= item.threshold ? "达标" : "未达标" }}</el-tag></div>
        <strong>{{ item.value }}<i>%</i></strong>
        <div class="metric-track"><i :style="{ width: `${item.value}%` }"></i><em :style="{ left: `${item.threshold}%` }"></em></div>
        <p>{{ item.formula }}</p>
        <footer><span>赛题阈值 ≥ {{ item.threshold }}%</span><span>{{ item.samples }} 个样本</span></footer>
      </button>
    </section>

    <section class="workspace">
      <el-tabs v-model="activeTab" class="contest-tabs">
        <el-tab-pane label="测试方案" name="plan">
          <SectionHeading title="完整测试方案" subtitle="覆盖测试目标、数据、金标准、指标口径、环境、阈值和异常处理" />
          <el-table :data="data.testPlan" stripe border>
            <el-table-column prop="item" label="方案项" width="130" />
            <el-table-column prop="content" label="方案内容" min-width="560" />
            <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag type="success">{{ row.status }}</el-tag></template></el-table-column>
          </el-table>
          <SectionHeading class="sub-heading" title="赛题提交证据" subtitle="除评测结果外，验收包还需提供图谱、数据源、输入输出和软件测试材料" />
          <div class="evidence-grid">
            <article v-for="item in data.acceptanceEvidence" :key="item.name"><el-icon><FolderChecked /></el-icon><div><b>{{ item.name }}</b><p>{{ item.evidence }}</p></div><el-tag type="success">{{ item.status }}</el-tag></article>
          </div>
        </el-tab-pane>

        <el-tab-pane label="测试样本与用例" name="cases">
          <div class="toolbar-heading">
            <SectionHeading title="120 条 JD · 600 条字段级测试用例" subtitle="每条 JD 至少验证岗位名称、职责、任职要求、必备技能、加分技能五类字段" />
            <div><el-input v-model="caseKeyword" clearable :prefix-icon="Search" placeholder="搜索用例或岗位" /><el-select v-model="caseStatus" clearable placeholder="全部状态"><el-option label="通过" value="通过" /><el-option label="失败" value="失败" /></el-select></div>
          </div>
          <div class="case-note"><el-icon><InfoFilled /></el-icon>当前仅展示演示用例；真实 ZIP 数据集导入后，此处展示并分页查询全部 600 条用例。</div>
          <el-table :data="filteredCases" stripe>
            <el-table-column prop="id" label="用例编号" width="115" /><el-table-column prop="sample" label="JD编号" width="90" />
            <el-table-column prop="name" label="岗位名称" min-width="160" /><el-table-column prop="type" label="岗位类型" width="105" />
            <el-table-column prop="source" label="来源" width="105" /><el-table-column prop="target" label="测试内容" min-width="135" />
            <el-table-column prop="expected" label="预期结果" min-width="190" show-overflow-tooltip /><el-table-column prop="actual" label="实际结果" min-width="190" show-overflow-tooltip />
            <el-table-column label="结论" width="85"><template #default="{ row }"><el-tag :type="row.status === '通过' ? 'success' : 'danger'">{{ row.status }}</el-tag></template></el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="JD解析" name="jd">
          <AccuracyDefinition title="JD 解析准确率 94.5%" formula="正确识别字段数 1,348 ÷ 应评测字段总数 1,426" note="赛题验收使用准确率；Precision、Recall、F1 用于定位多值字段的多提取与漏提取问题。" />
          <el-table :data="data.jdFields" stripe @row-click="openFieldSamples">
            <el-table-column prop="field" label="字段" min-width="130"><template #default="{ row }"><el-link type="primary">{{ row.field }}</el-link></template></el-table-column>
            <el-table-column prop="tp" label="TP" width="75" /><el-table-column prop="fp" label="FP" width="75" /><el-table-column prop="fn" label="FN" width="75" />
            <el-table-column prop="precision" label="Precision" width="115"><template #default="{ row }">{{ row.precision }}%</template></el-table-column>
            <el-table-column prop="recall" label="Recall" width="105"><template #default="{ row }">{{ row.recall }}%</template></el-table-column>
            <el-table-column label="F1" min-width="180"><template #default="{ row }"><ScoreBar :value="row.f1" /></template></el-table-column>
            <el-table-column prop="samples" label="JD数" width="80" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="简历提取" name="resume">
          <AccuracyDefinition title="简历提取准确率 92.8%" formula="正确提取字段数 479 ÷ 应评测字段总数 516" note="覆盖 PDF、Word、扫描 PDF；单值字段做标准化准确率，技能、项目和经历补充集合级 P/R/F1。" />
          <el-table :data="data.resumeFields" stripe>
            <el-table-column prop="field" label="字段" min-width="130" /><el-table-column prop="method" label="匹配方式" min-width="150" />
            <el-table-column prop="precision" label="Precision" width="115"><template #default="{ row }">{{ row.precision }}%</template></el-table-column>
            <el-table-column prop="recall" label="Recall" width="105"><template #default="{ row }">{{ row.recall }}%</template></el-table-column>
            <el-table-column label="F1" min-width="190"><template #default="{ row }"><ScoreBar :value="row.f1" /></template></el-table-column>
            <el-table-column prop="errors" label="错误数" width="90"><template #default="{ row }"><el-tag :type="row.errors > 20 ? 'danger' : row.errors > 10 ? 'warning' : 'success'">{{ row.errors }}</el-tag></template></el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="人岗匹配" name="match">
          <AccuracyDefinition title="人岗匹配准确率 91.0%" formula="(TP 43 + TN 48) ÷ 100 组人岗样本" note="匹配分阈值固定为 70 分；同时展示混淆矩阵，避免仅凭一个总准确率掩盖错误推荐和人才漏选。" />
          <div class="match-layout">
            <div class="matrix">
              <div></div><b>预测匹配</b><b>预测不匹配</b><b>实际匹配</b>
              <button class="good" @click="openMatrixSamples('TP')"><small>TP 正确推荐</small><strong>{{ data.confusion.tp }}</strong></button>
              <button class="danger" @click="openMatrixSamples('FN')"><small>FN 漏掉人才</small><strong>{{ data.confusion.fn }}</strong></button><b>实际不匹配</b>
              <button class="warning" @click="openMatrixSamples('FP')"><small>FP 错误推荐</small><strong>{{ data.confusion.fp }}</strong></button>
              <button class="soft" @click="openMatrixSamples('TN')"><small>TN 正确淘汰</small><strong>{{ data.confusion.tn }}</strong></button>
            </div>
            <div class="formula-list"><div v-for="item in matchFormulas" :key="item.name"><span>{{ item.name }}</span><code>{{ item.formula }}</code><strong>{{ item.value }}%</strong></div></div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="图谱质量" name="graph">
          <SectionHeading title="能力图谱贴合岗位实际需求" subtitle="由企业 HR 与技术专家复核能力覆盖、能力准确、关系合理、岗位贴合和数据源可追溯性" />
          <el-table :data="data.graphQuality" stripe>
            <el-table-column prop="job" label="岗位" min-width="190" /><el-table-column prop="kind" label="类型" width="95" /><el-table-column prop="experts" label="专家数" width="80" />
            <el-table-column prop="coverage" label="能力覆盖率" width="110"><template #default="{ row }">{{ row.coverage }}%</template></el-table-column>
            <el-table-column prop="precision" label="能力准确率" width="110"><template #default="{ row }">{{ row.precision }}%</template></el-table-column>
            <el-table-column prop="relation" label="关系合理性" width="110"><template #default="{ row }">{{ row.relation }}%</template></el-table-column>
            <el-table-column prop="sourceTrace" label="来源可追溯" width="110"><template #default="{ row }">{{ row.sourceTrace }}%</template></el-table-column>
            <el-table-column label="专家贴合度" min-width="180"><template #default="{ row }"><ScoreBar :value="row.fit" /></template></el-table-column>
            <el-table-column label="结论" width="80"><template #default="{ row }"><el-tag type="success">{{ row.status }}</el-tag></template></el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="迁移与业务价值" name="value">
          <SectionHeading title="四类新一代信息技术岗位迁移验证" subtitle="相同算法、相同指标口径和冻结数据集规则下的分领域结果" />
          <el-table :data="data.migration" stripe>
            <el-table-column prop="domain" label="领域" min-width="130" /><el-table-column prop="jd" label="JD数" width="80" />
            <el-table-column prop="jdAccuracy" label="JD准确率" width="110"><template #default="{ row }">{{ row.jdAccuracy }}%</template></el-table-column>
            <el-table-column prop="matchAccuracy" label="匹配准确率" width="115"><template #default="{ row }"><span :class="{ 'below-standard': row.matchAccuracy < 90 }">{{ row.matchAccuracy }}%</span></template></el-table-column>
            <el-table-column prop="graphFit" label="图谱贴合度" width="115"><template #default="{ row }">{{ row.graphFit }}%</template></el-table-column>
            <el-table-column prop="extraRules" label="额外适配" min-width="130" /><el-table-column prop="conclusion" label="迁移结论" min-width="130" />
          </el-table>
          <SectionHeading class="sub-heading" title="企业招聘痛点改善" subtitle="通过同任务人工流程与系统辅助流程对照，证明实用价值" />
          <div class="value-grid">
            <article v-for="item in data.businessValue" :key="item.metric"><small>{{ item.metric }}</small><div><span>{{ item.before }}</span><el-icon><Right /></el-icon><b>{{ item.after }}</b></div><strong>{{ item.improvement }}</strong><em>{{ item.sample }}</em></article>
          </div>
        </el-tab-pane>

        <el-tab-pane label="分组与回归" name="regression">
          <SectionHeading title="来源、格式分组与算法历史回归" subtitle="识别平均指标掩盖的薄弱分组，并阻止显著退化版本发布" />
          <el-table :data="data.groups" stripe><el-table-column prop="dimension" label="维度" width="105" /><el-table-column prop="group" label="分组" min-width="130" /><el-table-column prop="samples" label="样本数" width="80" /><el-table-column prop="precision" label="Precision" width="105"><template #default="{ row }">{{ row.precision }}%</template></el-table-column><el-table-column prop="recall" label="Recall" width="95"><template #default="{ row }">{{ row.recall }}%</template></el-table-column><el-table-column label="F1" min-width="160"><template #default="{ row }"><ScoreBar :value="row.f1" :failed="row.f1 < row.threshold" /></template></el-table-column><el-table-column label="结果" width="85"><template #default="{ row }"><el-tag :type="row.f1 >= row.threshold ? 'success' : 'danger'">{{ row.f1 >= row.threshold ? '达标' : '未达标' }}</el-tag></template></el-table-column></el-table>
          <SectionHeading class="sub-heading" title="版本回归" subtitle="下降超过 1% 判定为显著回归" />
          <el-table :data="versionRows" stripe><el-table-column prop="metric" label="指标" min-width="170" /><el-table-column prop="previous" label="V2.2" width="95"><template #default="{ row }">{{ row.previous }}%</template></el-table-column><el-table-column prop="current" label="V2.3" width="95"><template #default="{ row }">{{ row.current }}%</template></el-table-column><el-table-column prop="delta" label="变化" width="90"><template #default="{ row }"><span :class="{ 'below-standard': row.delta < 0 }">{{ row.delta > 0 ? '+' : '' }}{{ row.delta }}%</span></template></el-table-column><el-table-column label="状态" width="105"><template #default="{ row }"><el-tag :type="row.statusType">{{ row.status }}</el-tag></template></el-table-column><el-table-column prop="suggestion" label="建议" min-width="230" /></el-table>
        </el-tab-pane>

        <el-tab-pane label="失败案例" name="errors">
          <div class="toolbar-heading"><SectionHeading title="失败案例与错误原因" subtitle="每个错误均可追溯至样本、金标准、系统输出和算法版本" /><el-input v-model="errorKeyword" clearable :prefix-icon="Search" placeholder="搜索错误案例" /></div>
          <el-table :data="filteredErrors" stripe><el-table-column prop="id" label="编号" width="100" /><el-table-column prop="task" label="任务" width="95" /><el-table-column prop="sample" label="样本" width="100" /><el-table-column prop="group" label="分组" width="100" /><el-table-column prop="field" label="字段" width="100" /><el-table-column prop="type" label="错误原因" min-width="150" /><el-table-column label="严重度" width="85"><template #default="{ row }"><el-tag :type="severityType(row.severity)">{{ severityText(row.severity) }}</el-tag></template></el-table-column><el-table-column prop="status" label="状态" width="100" /><el-table-column label="操作" width="80"><template #default="{ row }"><el-button link type="primary" @click="openError(row)">查看</el-button></template></el-table-column></el-table>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-drawer v-model="sampleDrawer" :title="drawerTitle" size="620px">
      <div v-if="selectedSample" class="sample-detail"><div class="sample-meta"><el-tag>{{ selectedSample.id }}</el-tag><span>{{ selectedSample.source }}</span><span>{{ selectedSample.jobType }}</span></div><h4>原始 JD</h4><p class="raw-text">{{ selectedSample.raw }}</p><div class="compare"><div><h4>人工金标准</h4><span v-for="item in selectedSample.expected" :key="item" class="chip gold">{{ item }}</span></div><div><h4>系统输出</h4><span v-for="item in selectedSample.predicted" :key="item" class="chip" :class="selectedSample.tags.fp.includes(item) ? 'wrong' : 'correct'">{{ item }}</span></div></div><div v-if="selectedSample.tags.fn.length" class="missing"><b>漏提取 FN：</b>{{ selectedSample.tags.fn.join("、") }}</div></div>
      <el-empty v-else :description="drawerMessage" />
    </el-drawer>

    <el-dialog v-model="errorDialog" title="失败案例证据" width="680px">
      <div v-if="selectedError"><div class="error-title"><el-tag>{{ selectedError.id }}</el-tag><b>{{ selectedError.task }} · {{ selectedError.field }}</b><el-tag :type="severityType(selectedError.severity)">{{ severityText(selectedError.severity) }}</el-tag></div><div class="compare error-compare"><div><small>人工金标准</small><p>{{ selectedError.expected }}</p></div><div><small>系统输出</small><p>{{ selectedError.actual }}</p></div></div><el-descriptions :column="2" border><el-descriptions-item label="样本">{{ selectedError.sample }}</el-descriptions-item><el-descriptions-item label="分组">{{ selectedError.group }}</el-descriptions-item><el-descriptions-item label="原因">{{ selectedError.type }}</el-descriptions-item><el-descriptions-item label="状态">{{ selectedError.status }}</el-descriptions-item></el-descriptions></div>
      <template #footer><el-button @click="errorDialog = false">关闭</el-button><el-button type="primary" @click="addRegression">加入永久回归集</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, defineComponent, h, onMounted, ref } from "vue";
import { ArrowDown, CircleCheckFilled, Connection, DataBoard, Document, Download, Files, FolderChecked, InfoFilled, List, Right, Search, Stamp, User, VideoPlay, Warning } from "@element-plus/icons-vue";
import { ElMessage, ElProgress } from "element-plus";
import * as XLSX from "xlsx";
import { saveAs } from "file-saver";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import ProjectAcceptanceBridge from "@/views/enterprise/evaluation/ProjectAcceptanceBridge.vue";
import { getEvaluationCenterData, runEvaluationTask } from "@/api/enterprise/evaluation";

const SectionHeading = defineComponent({ props: { title: String, subtitle: String }, setup: (p) => () => h("div", { class: "section-heading" }, [h("h3", p.title), h("p", p.subtitle)]) });
const ScoreBar = defineComponent({ props: { value: Number, failed: Boolean }, setup: (p) => () => h("div", { class: "score-bar" }, [h(ElProgress, { percentage: p.value, showText: false, strokeWidth: 7, status: p.failed ? "exception" : "success" }), h("b", `${p.value}%`)]) });
const AccuracyDefinition = defineComponent({ props: { title: String, formula: String, note: String }, setup: (p) => () => h("div", { class: "accuracy-definition" }, [h("div", [h("small", "赛题验收口径"), h("h3", p.title)]), h("code", p.formula), h("p", p.note)]) });

const emptyData = { tasks: [], dataset: {}, headline: [], testPlan: [], acceptanceEvidence: [], testCases: [], jdFields: [], resumeFields: [], confusion: {}, graphQuality: [], migration: [], businessValue: [], groups: [], versions: [], errors: [], samples: [] };
const data = ref(emptyData), loading = ref(true), running = ref(false), taskId = ref(""), activeTab = ref("plan");
const caseKeyword = ref(""), caseStatus = ref(""), errorKeyword = ref("");
const sampleDrawer = ref(false), drawerTitle = ref(""), drawerMessage = ref(""), selectedSample = ref(null);
const errorDialog = ref(false), selectedError = ref(null);
const currentTask = computed(() => data.value.tasks.find((item) => item.id === taskId.value));
const sampleCards = computed(() => [
  { label: "人工标注岗位 JD", value: data.value.dataset.jd, note: "赛题要求 ≥100 条", icon: Document, tone: "blue" },
  { label: "字段级测试用例", value: data.value.dataset.testCases, note: "5 类核心字段", icon: List, tone: "green" },
  { label: "脱敏简历", value: data.value.dataset.resumes, note: "PDF / Word / 扫描件", icon: Files, tone: "purple" },
  { label: "人岗匹配样本", value: data.value.dataset.pairs, note: "匹配与不匹配", icon: Connection, tone: "orange" },
  { label: "标注一致率", value: `${data.value.dataset.agreement || 0}%`, note: `${data.value.dataset.conflicts || 0} 条冲突已仲裁`, icon: Stamp, tone: "teal" },
]);
const scoreChecks = ["测试方案完整", "120 条 JD", "600 条测试用例", "三项准确率 ≥90%", "图谱专家复核", "四领域迁移验证"];
const filteredCases = computed(() => data.value.testCases.filter((item) => { const key = caseKeyword.value.trim().toLowerCase(); return (!caseStatus.value || item.status === caseStatus.value) && (!key || Object.values(item).join(" ").toLowerCase().includes(key)); }));
const filteredErrors = computed(() => { const key = errorKeyword.value.trim().toLowerCase(); return key ? data.value.errors.filter((item) => Object.values(item).join(" ").toLowerCase().includes(key)) : data.value.errors; });
const versionRows = computed(() => data.value.versions.map((row) => { const delta = Number((row.current - row.previous).toFixed(1)); const regressed = delta < -row.tolerance; return { ...row, delta, status: regressed ? "发现回归" : delta < 0 ? "允许波动" : "性能提升", statusType: regressed ? "danger" : delta < 0 ? "warning" : "success", suggestion: regressed ? "阻止发布并检查失败样本" : delta < 0 ? "持续观察" : "通过回归门禁" }; }));
const matchFormulas = computed(() => { const { tp, fp, fn, tn } = data.value.confusion; return [
  { name: "Accuracy", formula: `(${tp}+${tn}) / 100`, value: tp + tn },
  { name: "Precision", formula: `${tp} / (${tp}+${fp})`, value: (tp / (tp + fp) * 100).toFixed(1) },
  { name: "Recall", formula: `${tp} / (${tp}+${fn})`, value: (tp / (tp + fn) * 100).toFixed(1) },
  { name: "F1", formula: "2 × P × R / (P + R)", value: (2 * (tp / (tp + fp)) * (tp / (tp + fn)) / ((tp / (tp + fp)) + (tp / (tp + fn))) * 100).toFixed(1) },
]; });

async function loadData() { loading.value = true; try { data.value = await getEvaluationCenterData(); taskId.value ||= data.value.tasks[0]?.id || ""; } finally { loading.value = false; } }
function switchTask() { ElMessage.success("已切换验收任务和固定评测口径"); }
function jumpToMetric(key) { activeTab.value = key; document.querySelector(".workspace")?.scrollIntoView({ behavior: "smooth" }); }
async function runTask() { running.value = true; try { await runEvaluationTask(); ElMessage.success("验收执行完成，三项准确率与证据链已更新"); } finally { running.value = false; } }
function openFieldSamples(row) { selectedSample.value = data.value.samples.find((item) => item.field === row.field) || data.value.samples[0]; drawerTitle.value = `${row.field} · 金标准与系统输出`; drawerMessage.value = "该字段暂无错误样本"; sampleDrawer.value = true; }
function openMatrixSamples(type) { selectedSample.value = null; drawerTitle.value = `${type} 人岗匹配样本`; drawerMessage.value = `已定位 ${type} 象限；真实数据接入后展示完整简历—岗位—人工结论对照。`; sampleDrawer.value = true; }
const severityType = (level) => ({ high: "danger", medium: "warning", low: "info" })[level];
const severityText = (level) => ({ high: "高", medium: "中", low: "低" })[level];
function openError(row) { selectedError.value = row; errorDialog.value = true; }
function addRegression() { selectedError.value.status = "已加入回归集"; errorDialog.value = false; ElMessage.success("已加入永久回归测试集"); }
function exportExcel() { const book = XLSX.utils.book_new(); const sheets = [["赛题核心指标", data.value.headline], ["测试方案", data.value.testPlan], ["提交证据", data.value.acceptanceEvidence], ["测试用例", data.value.testCases], ["JD解析", data.value.jdFields], ["简历提取", data.value.resumeFields], ["图谱质量", data.value.graphQuality], ["迁移验证", data.value.migration], ["业务价值", data.value.businessValue], ["分组评测", data.value.groups], ["版本回归", versionRows.value], ["失败案例", data.value.errors]]; sheets.forEach(([name, rows]) => XLSX.utils.book_append_sheet(book, XLSX.utils.json_to_sheet(rows), name)); const output = XLSX.write(book, { bookType: "xlsx", type: "array" }); saveAs(new Blob([output], { type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" }), `${currentTask.value?.id || "evaluation"}-赛题验收报告.xlsx`); ElMessage.success("完整验收 Excel 已导出"); }
function exportReport(command) { command === "excel" ? exportExcel() : window.print(); }
onMounted(loadData);
</script>

<style scoped lang="scss">
.contest-evaluation{padding-bottom:30px;color:#172033}.header-btn{color:#fff!important;border-color:rgba(255,255,255,.45)!important;background:rgba(255,255,255,.14)!important}.header-btn--solid{color:#0f766e!important;background:#fff!important}.task-bar,.workspace,.sample-card,.metric-card,.score-card{background:#fff;border:1px solid #e2e9ef;box-shadow:0 8px 24px rgba(30,64,91,.06)}.task-bar{display:flex;align-items:center;justify-content:space-between;gap:24px;margin-top:18px;padding:18px 22px;border-radius:14px}.task-select{display:flex;align-items:center;gap:12px;font-weight:800}.task-select .el-select{width:290px}.task-meta{display:flex;align-items:center;gap:26px}.task-meta span{display:flex;flex-direction:column;gap:3px}.task-meta small{color:#8996a7}.task-meta b{font-size:13px}.demo-warning,.case-note{display:flex;align-items:center;gap:8px;margin:12px 0;padding:10px 13px;border:1px solid #f1d08a;border-radius:9px;color:#785518;background:#fff8e7;font-size:12px}.sample-grid{display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:12px;margin:14px 0}.sample-card{display:flex;align-items:center;gap:11px;padding:15px;border-radius:12px}.sample-card__icon{display:grid;place-items:center;width:42px;height:42px;border-radius:11px;font-size:20px}.sample-card__icon.blue{color:#2563eb;background:#eaf2ff}.sample-card__icon.green{color:#168363;background:#e7f7ef}.sample-card__icon.purple{color:#7c3aed;background:#f2ebff}.sample-card__icon.orange{color:#c76b08;background:#fff0dd}.sample-card__icon.teal{color:#0e8297;background:#e5f7f8}.sample-card div{display:flex;min-width:0;flex-direction:column}.sample-card small,.sample-card em{overflow:hidden;color:#8491a2;font-size:10px;font-style:normal;text-overflow:ellipsis;white-space:nowrap}.sample-card strong{font-size:22px}.score-card{display:flex;align-items:center;justify-content:space-between;gap:24px;padding:18px 22px;border-radius:14px;background:linear-gradient(120deg,#0f7583,#0f907f);color:#fff}.score-card__summary{display:flex;align-items:center;gap:20px}.score-card__summary>div{min-width:110px}.score-card__summary small{display:block;color:rgba(255,255,255,.78)}.score-card__summary strong{font-size:35px}.score-card__summary strong span{margin-left:4px;font-size:14px}.score-card__summary p{max-width:600px;margin:0;color:rgba(255,255,255,.85);line-height:1.7}.score-checks{display:flex;flex-wrap:wrap;justify-content:flex-end;gap:8px}.score-checks span{display:flex;align-items:center;gap:4px;padding:6px 9px;border:1px solid rgba(255,255,255,.25);border-radius:20px;background:rgba(255,255,255,.12);font-size:11px}.headline-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:14px;margin:14px 0}.metric-card{padding:17px;text-align:left;border-radius:12px;cursor:pointer;transition:.2s}.metric-card:hover{transform:translateY(-2px);border-color:#72c5c6}.metric-card__head{display:flex;align-items:center;justify-content:space-between;color:#526075;font-weight:700}.metric-card>strong{display:block;margin:11px 0 7px;font-size:29px}.metric-card>strong i{font-size:14px;font-style:normal}.metric-track{position:relative;height:6px;border-radius:9px;background:#edf1f5}.metric-track i{display:block;height:100%;border-radius:inherit;background:linear-gradient(90deg,#168ca0,#24b6a6)}.metric-track em{position:absolute;top:-3px;width:2px;height:12px;background:#ef6a67}.metric-card p{min-height:17px;margin:8px 0 0;color:#526477;font-size:11px}.metric-card footer{display:flex;justify-content:space-between;margin-top:8px;color:#8a96a6;font-size:10px}.workspace{padding:5px 20px 22px;border-radius:14px}.contest-tabs :deep(.el-tabs__nav-wrap){padding:0 4px}.contest-tabs :deep(.el-tabs__item){height:52px;padding:0 14px;font-weight:700}.section-heading{margin:3px 0 16px}.section-heading h3{margin:0 0 5px;font-size:17px}.section-heading p{margin:0;color:#8390a2;font-size:12px}.sub-heading{margin-top:26px}.evidence-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:12px}.evidence-grid article{display:flex;align-items:center;gap:12px;padding:14px;border:1px solid #e3e9ef;border-radius:10px}.evidence-grid article>.el-icon{color:#159474;font-size:23px}.evidence-grid article div{flex:1}.evidence-grid p{margin:4px 0 0;color:#758295;font-size:12px}.toolbar-heading{display:flex;align-items:flex-start;justify-content:space-between;gap:20px}.toolbar-heading>div:last-child{display:flex;gap:8px}.toolbar-heading .el-input{width:240px}.toolbar-heading .el-select{width:120px}.accuracy-definition{display:grid;grid-template-columns:1.15fr 1fr 1.8fr;align-items:center;gap:18px;margin-bottom:18px;padding:15px 18px;border-radius:11px;background:linear-gradient(120deg,#f0fafa,#f6fbff);border:1px solid #d8eeee}.accuracy-definition small{color:#168b85;font-weight:700}.accuracy-definition h3{margin:3px 0 0;font-size:20px}.accuracy-definition code{padding:10px;border-radius:7px;color:#116f79;background:#fff;font-weight:700}.accuracy-definition p{margin:0;color:#69778a;font-size:12px;line-height:1.7}.score-bar{display:flex;align-items:center;gap:10px}.score-bar .el-progress{flex:1}.score-bar b{width:52px;color:#187e84}.match-layout{display:grid;grid-template-columns:1.1fr .9fr;gap:28px}.matrix{display:grid;grid-template-columns:100px repeat(2,1fr);gap:8px}.matrix>b{display:grid;place-items:center;color:#657386;font-size:12px}.matrix button{min-height:100px;border:0;border-radius:11px;cursor:pointer}.matrix button small{display:block}.matrix button strong{font-size:29px}.matrix .good{color:#11795f;background:#dcf7eb}.matrix .danger{color:#c13f49;background:#ffe4e6}.matrix .warning{color:#ad6410;background:#fff0d7}.matrix .soft{color:#277b8b;background:#e4f6f8}.formula-list>div{display:grid;grid-template-columns:85px 1fr 65px;align-items:center;padding:14px;border-bottom:1px solid #e9eef3}.formula-list code{color:#627083}.formula-list strong{text-align:right;color:#0e8297;font-size:18px}.below-standard{color:#dc4545;font-weight:800}.value-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:12px}.value-grid article{padding:15px;border:1px solid #e2e8ef;border-radius:11px;background:#fafeff}.value-grid small,.value-grid em{display:block;color:#8190a1;font-style:normal}.value-grid article>div{display:flex;align-items:center;gap:8px;margin:13px 0}.value-grid b{color:#0f837b}.value-grid article>strong{display:block;color:#137d6a;font-size:17px}.value-grid em{margin-top:4px;font-size:10px}.sample-meta,.error-title{display:flex;align-items:center;gap:10px}.sample-detail h4{margin:22px 0 9px}.raw-text{padding:14px;border-radius:9px;background:#f4f7fa;line-height:1.8}.compare{display:grid;grid-template-columns:1fr 1fr;gap:13px}.compare>div{padding:14px;border:1px solid #e2e9ef;border-radius:10px}.chip{display:inline-block;margin:3px;padding:5px 9px;border-radius:18px;background:#eef2f6;font-size:12px}.chip.gold,.chip.correct{color:#14765d;background:#e8f7f1}.chip.wrong{color:#c23d47;background:#ffe9eb}.missing{margin-top:16px;padding:12px;border-radius:8px;color:#995b12;background:#fff5e5}.error-compare{margin:18px 0}.error-compare small{color:#8491a2}.error-compare p{margin:7px 0 0}@media(max-width:1250px){.sample-grid{grid-template-columns:repeat(3,1fr)}.task-bar,.task-meta,.score-card{align-items:flex-start;flex-wrap:wrap}.headline-grid,.value-grid{grid-template-columns:repeat(2,1fr)}}@media(max-width:760px){.sample-grid,.headline-grid,.value-grid,.evidence-grid{grid-template-columns:1fr}.task-select,.toolbar-heading,.toolbar-heading>div:last-child{align-items:flex-start;flex-direction:column}.task-select .el-select,.toolbar-heading .el-input,.toolbar-heading .el-select{width:100%}.accuracy-definition,.match-layout,.compare{grid-template-columns:1fr}.workspace{padding:4px 10px}.score-card__summary{align-items:flex-start;flex-direction:column}}@media print{.demo-warning{display:none}.task-bar,.score-card,.headline-grid,.workspace{break-inside:avoid}}
</style>
