<template>
  <main class="agent-workbench agent-workbench--recruitment">
    <AgentHero title="企业招聘顾问 Agent" description="从业务需求出发，连接企业岗位与市场趋势，生成可发布、可筛选且可编辑的岗位方案。" icon="fas fa-user-tie" theme="recruitment" back-path="/enterprise/agents" />

    <div class="agent-workbench__layout">
      <aside class="task-panel">
        <div class="task-panel__title"><span>01</span><div><h2>描述招聘任务</h2><p>结构化信息会让方案更稳定</p></div></div>
        <el-form label-position="top" class="task-form">
          <el-form-item label="任务模式"><el-segmented v-model="form.mode" :options="modeOptions" block /></el-form-item>
          <el-form-item v-if="form.mode === 'optimize'" label="选择已有岗位">
            <el-select v-model="form.existingJobId" filterable placeholder="选择要优化的岗位" style="width:100%" @change="applyExistingJob"><el-option v-for="job in enterpriseJobs" :key="job.id" :label="job.name" :value="job.id" /></el-select>
          </el-form-item>
          <el-form-item label="岗位名称"><el-input v-model="form.jobName" placeholder="例如：大模型应用工程师" /></el-form-item>
          <el-form-item label="核心业务场景"><el-input v-model="form.businessScenario" type="textarea" :rows="3" placeholder="这个岗位要解决什么业务问题？" /></el-form-item>
          <div class="task-form__row"><el-form-item label="部门"><el-input v-model="form.department" placeholder="技术研发部" /></el-form-item><el-form-item label="职级"><el-select v-model="form.level" style="width:100%"><el-option v-for="level in ['P1/P2','P2/P3','P3/P4','专家']" :key="level" :label="level" :value="level" /></el-select></el-form-item></div>
          <div class="task-form__row"><el-form-item label="城市"><el-input v-model="form.city" placeholder="杭州" /></el-form-item><el-form-item label="薪资范围"><el-input v-model="form.salary" placeholder="15-25K" /></el-form-item></div>
          <div class="task-form__row"><el-form-item label="招聘人数"><el-input-number v-model="form.headcount" :min="1" :max="99" style="width:100%" /></el-form-item><el-form-item label="到岗周期"><el-select v-model="form.urgency" style="width:100%"><el-option v-for="item in ['两周内','一个月内','两个月内','不紧急']" :key="item" :label="item" :value="item" /></el-select></el-form-item></div>
          <el-form-item label="技能偏好"><el-input v-model="form.skills" placeholder="Java、Python、RAG、向量数据库" /></el-form-item>
          <el-form-item label="补充约束"><el-input v-model="form.constraints" type="textarea" :rows="2" placeholder="例如：可接受应届生，必须有项目经验" /></el-form-item>
        </el-form>
        <button class="agent-primary" type="button" :disabled="generating" @click="generate"><i :class="generating ? 'fas fa-spinner fa-spin' : 'fas fa-wand-magic-sparkles'"></i>{{ generating ? 'Agent 正在设计岗位' : result ? '重新生成方案' : '生成招聘方案' }}</button>
        <p class="task-panel__safe"><i class="fas fa-user-check"></i> Agent 不会直接发布或删除岗位</p>
      </aside>

      <section v-loading="generating" element-loading-text="Agent 正在查询趋势、设计 JD 并执行发布检查…" class="result-panel">
        <template v-if="result">
          <div class="result-panel__top"><div><span class="section-kicker">RECRUITMENT BLUEPRINT</span><h2>招聘岗位方案</h2><p>生成于 {{ run.generatedAt }} · 保存前可继续编辑</p></div><div class="recruit-actions"><button type="button" @click="editing = !editing"><i :class="editing ? 'fas fa-eye' : 'fas fa-pen'"></i>{{ editing ? '完成编辑' : '编辑方案' }}</button><button class="is-primary" type="button" @click="confirmSave"><i class="fas fa-floppy-disk"></i>保存草稿</button></div></div>
          <AgentTrace :items="run.toolTrace || []" />

          <section class="recruit-summary"><div><span>方案建议</span><h3>{{ draft.name }}</h3><p>{{ result.summary }}</p></div><div class="difficulty"><span>招聘难度</span><strong>{{ result.marketInsight?.difficulty || '待评估' }}</strong><small>{{ result.publishCheck?.completenessScore || 0 }} 分完整度</small></div></section>

          <section class="result-card result-card--wide job-draft-card">
            <div class="result-card__head primary"><span><i class="fas fa-briefcase"></i></span><div><h3>可编辑岗位草稿</h3><p>职责、要求与技能已分层整理</p></div><span v-if="editing" class="editing-badge"><i class="fas fa-pen"></i>编辑中</span></div>
            <div v-if="editing" class="draft-editor">
              <div class="draft-editor__row"><el-input v-model="draft.name" placeholder="岗位名称" /><el-input v-model="draft.department" placeholder="部门" /><el-input v-model="draft.level" placeholder="职级" /></div>
              <el-input v-model="draft.intro" type="textarea" :rows="3" placeholder="岗位介绍" />
              <div class="draft-editor__row"><el-input v-model="draft.city" placeholder="城市" /><el-input v-model="draft.salary" placeholder="薪资" /><el-input-number v-model="draft.headcount" :min="1" style="width:100%" /></div>
              <label>岗位职责（每行一项）</label><el-input v-model="responsibilitiesText" type="textarea" :rows="5" />
              <label>任职要求（每行一项）</label><el-input v-model="requirementsText" type="textarea" :rows="5" />
              <label>必备技能（用逗号分隔）</label><el-input v-model="requiredSkillsText" />
              <label>加分技能（用逗号分隔）</label><el-input v-model="preferredSkillsText" />
            </div>
            <div v-else class="job-draft-view">
              <div class="job-draft-view__meta"><span><i class="fas fa-building"></i>{{ draft.department }}</span><span><i class="fas fa-layer-group"></i>{{ draft.level }}</span><span><i class="fas fa-location-dot"></i>{{ draft.city }}</span><span><i class="fas fa-coins"></i>{{ draft.salary }}</span><span><i class="fas fa-users"></i>{{ draft.headcount }} 人</span></div>
              <p class="job-draft-view__intro">{{ draft.intro }}</p>
              <div class="jd-columns"><div><h4>岗位职责</h4><ol><li v-for="item in draft.responsibilities || []" :key="item">{{ item }}</li></ol></div><div><h4>任职要求</h4><ol><li v-for="item in draft.requirements || []" :key="item">{{ item }}</li></ol></div></div>
              <div class="skill-groups"><div><b>必备技能</b><span v-for="skill in draft.requiredSkills || []" :key="skill">{{ skill }}</span></div><div><b>加分技能</b><span v-for="skill in draft.preferredSkills || []" :key="skill" class="preferred">{{ skill }}</span></div></div>
            </div>
          </section>

          <div class="result-grid result-grid--two">
            <section class="result-card"><div class="result-card__head primary"><span><i class="fas fa-chart-line"></i></span><div><h3>市场洞察</h3><p>来自平台趋势信号与岗位样本</p></div></div><div class="hot-skills"><span v-for="skill in result.marketInsight?.hotSkills || []" :key="skill">{{ skill }}</span></div><p class="insight-copy">{{ result.marketInsight?.reason }}</p></section>
            <section class="result-card"><div class="result-card__head warning"><span><i class="fas fa-clipboard-check"></i></span><div><h3>发布前检查</h3><p>降低信息缺失与筛选风险</p></div></div><div class="completion"><el-progress :percentage="result.publishCheck?.completenessScore || 0" :stroke-width="9" :color="progressColor" /><span>{{ result.publishCheck?.completenessScore || 0 }} 分</span></div><div v-if="result.publishCheck?.missingFields?.length" class="risk-row"><b>待补字段</b><span v-for="item in result.publishCheck.missingFields" :key="item">{{ item }}</span></div><ul class="compact-list"><li v-for="risk in result.publishCheck?.risks || []" :key="risk">{{ risk }}</li></ul></section>
          </div>

          <section class="result-card result-card--wide"><div class="result-card__head neutral"><span><i class="fas fa-filter-circle-dollar"></i></span><div><h3>候选人筛选指南</h3><p>从简历初筛到结构化面试</p></div></div><div class="screening-grid"><div><b>必须具备</b><span v-for="item in result.screeningGuide?.mustHave || []" :key="item"><i class="fas fa-check"></i>{{ item }}</span></div><div><b>优先考虑</b><span v-for="item in result.screeningGuide?.niceToHave || []" :key="item"><i class="fas fa-plus"></i>{{ item }}</span></div><div class="questions"><b>建议面试问题</b><ol><li v-for="item in result.screeningGuide?.interviewQuestions || []" :key="item">{{ item }}</li></ol></div></div></section>
        </template>
        <div v-else class="result-empty"><span><i class="fas fa-user-tie"></i></span><h2>把用人需求变成招聘方案</h2><p>Agent 会读取企业已有岗位与行业趋势，协助定义职责、能力标准、招聘难度和筛选问题。</p><div><b><i class="fas fa-lightbulb"></i> 业务需求</b><i class="fas fa-arrow-right"></i><b><i class="fas fa-chart-line"></i> 市场洞察</b><i class="fas fa-arrow-right"></i><b><i class="fas fa-file-signature"></i> 岗位草稿</b></div></div>
      </section>
    </div>

    <AgentChat v-if="result" agent-type="recruitment-advisor" :context="result" :suggestions="['把要求调整到应届生可投', '如何降低这个岗位的招聘难度？', '再补充三道场景面试题']" placeholder="例如：保留核心能力，但把工作年限要求降低…" />
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import AgentHero from "@/views/agents/components/AgentHero.vue";
import AgentTrace from "@/views/agents/components/AgentTrace.vue";
import AgentChat from "@/views/agents/components/AgentChat.vue";
import { runRecruitmentAdvisor } from "@/api/agents";
import { getEnterpriseJobs, saveJobDraft } from "@/api/enterprise/jobs";

const modeOptions = [{ label: "设计新岗位", value: "new" }, { label: "优化已有岗位", value: "optimize" }];
const enterpriseJobs = ref([]);
const generating = ref(false);
const editing = ref(false);
const result = ref(null);
const run = ref({});
const draft = reactive({});
const form = reactive({ mode: "new", existingJobId: "", jobName: "大模型应用工程师", businessScenario: "建设企业知识库问答与智能体应用，推动业务流程智能化。", department: "技术研发部", level: "P2/P3", city: "杭州", salary: "15-25K", headcount: 2, urgency: "一个月内", skills: "Java、Python、RAG、向量数据库", constraints: "重视真实项目经历，优秀应届生可投。" });

const listText = (key, separator = "\n") => computed({ get: () => (draft[key] || []).join(separator), set: (value) => { draft[key] = value.split(separator === "\n" ? /[\r\n]+/ : /[,，、]+/).map((item) => item.trim()).filter(Boolean); } });
const responsibilitiesText = listText("responsibilities");
const requirementsText = listText("requirements");
const requiredSkillsText = listText("requiredSkills", "、");
const preferredSkillsText = listText("preferredSkills", "、");
const progressColor = (percentage) => percentage >= 85 ? "#2d9b72" : percentage >= 70 ? "#d29a45" : "#d96464";

function applyExistingJob(id) {
  const job = enterpriseJobs.value.find((item) => String(item.id) === String(id));
  if (!job) return;
  Object.assign(form, { jobName: job.name, businessScenario: job.description || job.intro || "", department: job.department || "", level: job.level || "", city: job.city || "", salary: job.salary || "", headcount: job.headcount || 1, skills: (job.requiredSkills || job.skills || []).join("、") });
}

async function generate() {
  if (!form.jobName.trim()) return ElMessage.warning("请填写岗位名称");
  if (!form.businessScenario.trim()) return ElMessage.warning("请描述核心业务场景");
  generating.value = true;
  try {
    const response = await runRecruitmentAdvisor({ ...form, existingJob: enterpriseJobs.value.find((item) => String(item.id) === String(form.existingJobId)) || null });
    run.value = response;
    result.value = response.result || {};
    Object.keys(draft).forEach((key) => delete draft[key]);
    Object.assign(draft, JSON.parse(JSON.stringify(result.value.jobDraft || {})));
    editing.value = false;
    ElMessage.success("招聘方案已生成");
  } finally { generating.value = false; }
}

async function confirmSave() {
  await ElMessageBox.confirm(`确认将“${draft.name}”保存为岗位草稿吗？保存后仍不会自动发布。`, "保存岗位草稿", { confirmButtonText: "确认保存", cancelButtonText: "再检查一下", type: "warning" });
  await saveJobDraft({ ...draft, publishStatus: "draft", sourceType: "agent", description: draft.intro });
  ElMessage.success("岗位草稿已保存，可在岗位发布中继续编辑");
}

watch(() => form.mode, (mode) => { if (mode === "new") form.existingJobId = ""; });
onMounted(async () => { try { enterpriseJobs.value = await getEnterpriseJobs(); } catch (_) { enterpriseJobs.value = []; } });
</script>

<style scoped src="../../../assets/styles/agent-workbench.css"></style>
<style scoped>
.recruit-actions { display:flex; gap:8px; }.recruit-actions .is-primary { color:#fff; background:var(--accent); border-color:var(--accent); }
.recruit-summary { display:flex; align-items:center; justify-content:space-between; gap:20px; margin-bottom:16px; padding:21px 23px; background:linear-gradient(120deg,#f3f7fc,#fafcfe); border:1px solid #dce7f2; border-radius:16px; }
.recruit-summary span { color:#698091; font-size:10px; font-weight:750; }.recruit-summary h3 { margin:4px 0 7px; font-size:22px; }.recruit-summary p { max-width:760px; margin:0; color:#607887; font-size:12px; line-height:1.7; }
.difficulty { flex:0 0 112px; padding:13px; text-align:center; background:#fff; border:1px solid #dbe5ef; border-radius:12px; }.difficulty strong,.difficulty small { display:block; }.difficulty strong { margin:4px 0; color:var(--accent); font-size:20px; }.difficulty small { color:#8a9aa3; font-size:9px; }
.job-draft-card .result-card__head { position:relative; }.editing-badge { margin-left:auto; width:auto!important; padding:5px 8px; color:#3e70a4!important; font-size:10px; background:#eef4fb!important; }
.draft-editor { display:grid; gap:11px; }.draft-editor__row { display:grid; grid-template-columns:2fr 1fr 1fr; gap:9px; }.draft-editor label { margin:4px 0 -5px; color:#5b7180; font-size:11px; font-weight:700; }
.job-draft-view__meta { display:flex; flex-wrap:wrap; gap:8px; }.job-draft-view__meta span { padding:6px 9px; color:#587080; font-size:10px; background:#f5f8fa; border-radius:7px; }.job-draft-view__meta i { margin-right:6px; color:var(--accent); }.job-draft-view__intro { margin:15px 0; padding:13px; color:#546c79; font-size:12px; line-height:1.7; background:#f8fafc; border-left:3px solid var(--accent); border-radius:0 9px 9px 0; }
.jd-columns { display:grid; grid-template-columns:1fr 1fr; gap:16px; }.jd-columns > div { padding:14px; background:#f9fbfc; border:1px solid #e5ebef; border-radius:11px; }.jd-columns h4 { margin:0 0 9px; color:#3e5765; font-size:12px; }.jd-columns ol { margin:0; padding-left:20px; color:#627984; font-size:11px; line-height:1.8; }
.skill-groups { display:grid; gap:9px; margin-top:14px; }.skill-groups > div { display:flex; flex-wrap:wrap; align-items:center; gap:7px; }.skill-groups b { width:64px; color:#506674; font-size:10px; }.skill-groups span,.hot-skills span { padding:5px 8px; color:#376a92; font-size:10px; background:#edf5fc; border:1px solid #dae9f6; border-radius:6px; }.skill-groups span.preferred { color:#6f5a92; background:#f3eff9; border-color:#e5dcf1; }
.hot-skills { display:flex; flex-wrap:wrap; gap:7px; }.insight-copy { margin:13px 0 0; color:#687e8a; font-size:11px; line-height:1.7; }.completion { display:flex; align-items:center; gap:10px; }.completion .el-progress { flex:1; }.completion > span { color:#566e7a; font-size:11px; font-weight:800; }.risk-row { display:flex; flex-wrap:wrap; align-items:center; gap:7px; margin-top:11px; }.risk-row b { color:#687e88; font-size:10px; }.risk-row span { padding:4px 7px; color:#b6732e; font-size:9px; background:#fff1df; border-radius:5px; }.compact-list { margin:11px 0 0; padding-left:17px; color:#7a6d61; font-size:10px; line-height:1.7; }
.screening-grid { display:grid; grid-template-columns:1fr 1fr 1.6fr; gap:13px; }.screening-grid > div { display:flex; flex-direction:column; gap:7px; padding:12px; background:#f8fafb; border-radius:10px; }.screening-grid b { color:#48606c; font-size:11px; }.screening-grid span { color:#607682; font-size:10px; }.screening-grid span i { margin-right:6px; color:#3d9a75; }.screening-grid .questions ol { margin:0; padding-left:18px; color:#607682; font-size:10px; line-height:1.75; }
@media(max-width:1100px){.screening-grid{grid-template-columns:1fr}.jd-columns{grid-template-columns:1fr}.draft-editor__row{grid-template-columns:1fr}}
@media(max-width:620px){.result-panel__top{flex-direction:column}.recruit-summary{align-items:flex-start; flex-direction:column}.difficulty{width:100%; box-sizing:border-box}.recruit-actions{width:100%}.recruit-actions button{flex:1}.screening-grid{grid-template-columns:1fr}}
</style>
