<template>
  <section class="jd-evaluator">
    <div class="runner-head">
      <div>
        <small>JD DATASET RUNNER</small>
        <h3>上传金标准并运行真实评测</h3>
        <p>左侧读取算法抽取字段，右侧读取人工标注金标准，按 sample_id 对齐后计算字段准确率和技能 F1。</p>
      </div>
      <el-tag type="warning" effect="plain">浏览器规则基线 v1.0</el-tag>
    </div>

    <div class="upload-grid">
      <article :class="{ ready: rawRows.length }">
        <header><b>① 原始JD输入</b><el-tag v-if="rawRows.length" type="success">{{ rawRows.length }}条</el-tag></header>
        <p>上传算法抽取结果 Excel，必须包含 sample_id、岗位名称、学历、专业、工作年限、技能、动词+技能。</p>
        <el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx,.xls" @change="handleRawFile">
          <el-button :loading="readingRaw"><el-icon><Upload /></el-icon>{{ rawFileName || '选择算法结果 Excel' }}</el-button>
        </el-upload>
      </article>
      <article :class="{ ready: goldSamples.length }">
        <header><b>② 人工金标准</b><el-tag v-if="goldSamples.length" type="success">{{ goldSamples.length }}条</el-tag></header>
        <p>上传与 sample_id 对应的人工标注 JSON，作为金标准参与评分。</p>
        <el-upload :auto-upload="false" :show-file-list="false" accept=".json" @change="handleGoldFile">
          <el-button :loading="readingGold"><el-icon><Upload /></el-icon>{{ goldFileName || '选择金标准 JSON' }}</el-button>
        </el-upload>
      </article>
    </div>

    <el-alert v-if="validation.message" :type="validation.type" :closable="false" show-icon class="validation-alert">
      <template #title>{{ validation.message }}</template>
      <div v-if="validation.details.length" class="validation-details"><span v-for="item in validation.details" :key="item">{{ item }}</span></div>
    </el-alert>

    <div class="runner-toolbar">
      <el-select v-model="selectedSplit" style="width:190px" :disabled="!canRun">
        <el-option label="全部样本" value="all" />
        <el-option label="开发集 dev" value="dev" />
        <el-option label="回归集 regression" value="regression" />
        <el-option label="冻结盲测集 blind_test" value="blind_test" />
      </el-select>
      <span v-if="canRun">本次将执行 <b>{{ runnableCount }}</b> 条</span>
      <el-button type="primary" :disabled="!canRun" :loading="running" @click="runEvaluation">
        <el-icon><VideoPlay /></el-icon>{{ running ? `正在评测 ${progress}%` : '开始测试我的数据' }}
      </el-button>
      <el-button v-if="result" @click="exportPredictions"><el-icon><Download /></el-icon>导出预测结果</el-button>
    </div>
    <el-progress v-if="running" :percentage="progress" :stroke-width="10" />

    <template v-if="result">
      <div class="result-cards">
        <article :class="tone(result.overall)"><span>JD综合得分</span><strong>{{ result.overall }}%</strong><small>字段准确率与技能F1综合</small></article>
        <article :class="tone(result.scalarAccuracy)"><span>字段准确率</span><strong>{{ result.scalarAccuracy }}%</strong><small>{{ result.scalarCorrect }}/{{ result.scalarTotal }}个有标注字段</small></article>
        <article :class="tone(result.skillF1)"><span>技能 F1</span><strong>{{ result.skillF1 }}%</strong><small>P {{ result.skillPrecision }}% / R {{ result.skillRecall }}%</small></article>
        <article><span>样本结果</span><strong>{{ result.passed }}/{{ result.count }}</strong><small>{{ result.failed }}条存在字段差异</small></article>
      </div>

      <div class="field-result">
        <div class="panel-title"><h3>字段级评测</h3><span>仅统计金标准非空字段，避免空值抬高准确率</span></div>
        <el-table :data="result.fields" size="small" stripe>
          <el-table-column prop="label" label="字段" min-width="130" />
          <el-table-column prop="evaluated" label="有效样本" width="95" />
          <el-table-column prop="correct" label="正确" width="80" />
          <el-table-column prop="accuracy" label="准确率" width="100"><template #default="{ row }"><b :class="row.accuracy >= 90 ? 'good-text' : 'bad-text'">{{ row.accuracy }}%</b></template></el-table-column>
        </el-table>
      </div>

      <div class="error-result">
        <div class="panel-title"><h3>本次失败案例</h3><span>显示前100条字段差异</span></div>
        <el-table :data="result.errors" size="small" stripe max-height="420">
          <el-table-column prop="sampleId" label="样本" width="95" />
          <el-table-column prop="split" label="分组" width="105" />
          <el-table-column prop="field" label="错误字段" width="115" />
          <el-table-column prop="expected" label="人工标准" min-width="190" show-overflow-tooltip />
          <el-table-column prop="actual" label="系统预测" min-width="190" show-overflow-tooltip />
        </el-table>
      </div>
    </template>
  </section>
</template>

<script setup>
import { computed, reactive, ref } from "vue";
import { Download, Upload, VideoPlay } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import * as XLSX from "xlsx";
import { saveAs } from "file-saver";

const rawRows = ref([]), goldSamples = ref([]), rawFileName = ref(""), goldFileName = ref("");
const readingRaw = ref(false), readingGold = ref(false), running = ref(false), progress = ref(0), result = ref(null);
const selectedSplit = ref("all");
const validation = reactive({ type: "info", message: "", details: [] });

const normalizedGold = computed(() => new Map(goldSamples.value.map(item => [String(item.sample_id || "").trim(), item])));
const canRun = computed(() => rawRows.value.length > 0 && goldSamples.value.length > 0 && validation.type === "success");
const runnableRows = computed(() => selectedSplit.value === "all" ? rawRows.value : rawRows.value.filter(row => row.dataset_split === selectedSplit.value));
const runnableCount = computed(() => runnableRows.value.length);

async function handleRawFile(file) {
  readingRaw.value = true; result.value = null;
  try {
    const buffer = await file.raw.arrayBuffer();
    const workbook = XLSX.read(buffer, { type: "array" });
    const sheetName = workbook.SheetNames.includes("JD输入") ? "JD输入" : workbook.SheetNames[0];
    const rows = XLSX.utils.sheet_to_json(workbook.Sheets[sheetName], { defval: "" });
    rawRows.value = rows.map(row => ({
      sample_id: String(row.sample_id || row["样本编号"] || "").trim(),
      dataset_split: String(row.dataset_split || row["数据集分组"] || "").trim(),
      job_name: row["岗位名称"] ?? row.job_name ?? row.job_title ?? "",
      education: row["学历"] ?? row.education ?? "",
      major: row["专业"] ?? row.major ?? "",
      experience: row["工作年限"] ?? row.experience ?? "",
      skills: row["技能"] ?? row.skills ?? "",
      action_skills: row["动词+技能"] ?? row.action_skills ?? ""
    }));
    rawFileName.value = file.name;
    validateFiles();
  } catch (error) { rawRows.value = []; ElMessage.error(`Excel读取失败：${error.message}`); }
  finally { readingRaw.value = false; }
}

async function handleGoldFile(file) {
  readingGold.value = true; result.value = null;
  try {
    const json = JSON.parse(await file.raw.text());
    const samples = Array.isArray(json) ? json : json.samples;
    if (!Array.isArray(samples)) throw new Error("JSON中未找到samples数组");
    goldSamples.value = samples;
    goldFileName.value = file.name;
    validateFiles();
  } catch (error) { goldSamples.value = []; ElMessage.error(`JSON读取失败：${error.message}`); }
  finally { readingGold.value = false; }
}

function validateFiles() {
  validation.details = [];
  if (!rawRows.value.length || !goldSamples.value.length) {
    validation.type = "info"; validation.message = "请分别上传算法结果 Excel 和人工标注 JSON"; return;
  }
  const required = ["sample_id", "job_name", "education", "major", "experience", "skills", "action_skills"];
  const missingColumns = required.filter(key => !Object.prototype.hasOwnProperty.call(rawRows.value[0], key));
  const rawIds = rawRows.value.map(row => row.sample_id).filter(Boolean);
  const goldIds = goldSamples.value.map(row => String(row.sample_id || "").trim()).filter(Boolean);
  const duplicates = rawIds.filter((id, index) => rawIds.indexOf(id) !== index);
  const unmatched = rawIds.filter(id => !new Set(goldIds).has(id));
  const leaked = Object.keys(rawRows.value[0] || {}).filter(key => /gold|expected/i.test(key));
  if (missingColumns.length || duplicates.length || unmatched.length || leaked.length) {
    validation.type = "error"; validation.message = "数据预检未通过，暂不能执行";
    if (missingColumns.length) validation.details.push(`缺少列：${missingColumns.join("、")}`);
    if (duplicates.length) validation.details.push(`重复ID：${[...new Set(duplicates)].slice(0, 5).join("、")}`);
    if (unmatched.length) validation.details.push(`${unmatched.length}条算法结果找不到金标准`);
    if (leaked.length) validation.details.push(`原始输入存在答案泄漏列：${leaked.join("、")}`);
    return;
  }
  const splitCount = type => rawRows.value.filter(row => row.dataset_split === type).length;
  validation.type = "success"; validation.message = `预检通过：${rawRows.value.length}条算法结果与${goldSamples.value.length}条金标准可一一匹配`;
  validation.details.push(`dev ${splitCount("dev")}条`, `regression ${splitCount("regression")}条`, `blind_test ${splitCount("blind_test")}条`, "未发现答案泄漏列");
}

const skills = ["Java","Python","C++","C","Go","JavaScript","TypeScript","Spring Boot","Spring Cloud","MyBatis","Vue","React","MySQL","PostgreSQL","Redis","MongoDB","Neo4j","Hadoop","Spark","Flink","Kafka","Hive","Docker","Kubernetes","Linux","Git","PyTorch","TensorFlow","机器学习","深度学习","LLM","RAG","Agent","NLP","CV","ROS","SLAM","RTOS","AUTOSAR","MCU","FPGA","ASIC","CAN","LIN","UART","I2C","SPI","MQTT","WiFi","蓝牙","PCB","CUDA","OpenCV","FastAPI","Django"];
const aliases = { "springboot":"Spring Boot", "k8s":"Kubernetes", "golang":"Go", "大模型":"LLM", "智能体":"Agent", "自然语言处理":"NLP", "计算机视觉":"CV" };
const normalizeSkill = value => aliases[String(value).toLowerCase().replace(/\s+/g, "")] || String(value).trim();
const list = value => {
  if (Array.isArray(value)) return value.flatMap(item => list(item));
  if (value === undefined || value === null || value === "") return [];
  const text = String(value).trim();
  if (!text) return [];
  try { const parsed = JSON.parse(text); if (Array.isArray(parsed)) return list(parsed); } catch (_) {}
  return text.split(/[;；、,，\n]/).map(normalizeSkill).filter(Boolean);
};
const scalar = value => value === undefined || value === null || value === "" || value === "未明确" ? null : String(value).trim();
const number = value => { const match = String(value ?? "").match(/\d+(?:\.\d+)?/); return match ? Number(match[0]) : null; };

function parseJd(raw) {
  const text = String(raw || "").replace(/\s+/g, " ");
  const education = /博士/.test(text) ? "博士" : /硕士|研究生/.test(text) ? "硕士" : /本科|学士/.test(text) ? "本科" : /大专|专科/.test(text) ? "大专" : null;
  const years = text.match(/(\d{1,2})\s*[-–—至到]\s*(\d{1,2})\s*年/) || text.match(/(\d{1,2})\s*年(?:以上|及以上|工作|开发|相关)/);
  const salary = text.match(/(\d+(?:\.\d+)?)\s*[-–—至到]\s*(\d+(?:\.\d+)?)\s*[kK]/);
  const titleMatch = text.slice(0, 120).match(/[\u4e00-\u9fa5A-Za-z0-9+.#/ -]{2,35}(?:工程师|架构师|研究员|开发|专家|负责人)/);
  const locationMatch = text.match(/(?:工作地点|地点|坐标)[:：]?\s*([\u4e00-\u9fa5]{2,8})/);
  const foundSkills = new Set();
  skills.forEach(skill => { if (new RegExp(skill.replace(/[.*+?^${}()|[\]\\]/g, "\\$&"), "i").test(text)) foundSkills.add(skill); });
  Object.entries(aliases).forEach(([alias, name]) => { if (text.toLowerCase().includes(alias)) foundSkills.add(name); });
  return {
    job_name: titleMatch ? titleMatch[0].trim() : null, education,
    experience: { min_years: years ? Number(years[1]) : null, max_years: years && years[2] ? Number(years[2]) : null },
    location: locationMatch ? locationMatch[1] : null,
    salary: { min: salary ? Math.round(Number(salary[1]) * 1000) : null, max: salary ? Math.round(Number(salary[2]) * 1000) : null },
    required_skills: [...foundSkills], preferred_skills: []
  };
}

const fieldDefs = [
  ["job_name", "岗位名称", g => scalar(g.job_name ?? g.job_title ?? g["岗位名称"]), p => scalar(p.job_name)],
  ["education", "学历", g => scalar(g.education ?? g["学历"]), p => scalar(p.education)],
  ["major", "专业", g => list(g.major ?? g["专业"]), p => list(p.major)],
  ["experience", "工作年限", g => number(g.experience ?? g["工作年限"]), p => number(p.experience)],
  ["skills", "技能", g => list(g.skills ?? g["技能"]), p => list(p.required_skills)],
];
const equal = (a,b) => typeof a === "string" ? a.replace(/\s+/g, "").toLowerCase() === String(b || "").replace(/\s+/g, "").toLowerCase() : a === b;
const show = value => value === null || value === undefined ? "未识别" : Array.isArray(value) ? value.join(" / ") || "空集合" : String(value);
const equalList = (a, b) => JSON.stringify([...new Set(list(a))].sort()) === JSON.stringify([...new Set(list(b))].sort());

async function runEvaluation() {
  if (!canRun.value || !runnableRows.value.length) return;
  running.value = true; progress.value = 0; result.value = null;
  const predictions = [], errors = [], fieldStats = Object.fromEntries(fieldDefs.map(([key,label]) => [key,{ key,label,evaluated:0,correct:0,accuracy:0 }]));
  let tp=0,fp=0,fn=0, passed=0;
  for (let i=0;i<runnableRows.value.length;i++) {
    const row=runnableRows.value[i], goldItem=normalizedGold.value.get(row.sample_id), gold=goldItem?.gold || goldItem || {}, prediction={job_name:row.job_name,education:row.education,major:row.major,experience:row.experience,required_skills:row.skills,preferred_skills:row.action_skills};
    let sampleOk=true;
    fieldDefs.forEach(([key,,getGold,getPred])=>{const expected=getGold(gold);if(expected===null || (Array.isArray(expected) && !expected.length))return;const actual=getPred(prediction);fieldStats[key].evaluated++;const matched=Array.isArray(expected)?equalList(expected,actual):equal(expected,actual);if(matched)fieldStats[key].correct++;else{sampleOk=false;errors.push({sampleId:row.sample_id,split:row.dataset_split,field:fieldStats[key].label,expected:show(expected),actual:show(actual)});}});
    const expectedSkills=new Set([...list(gold.skills ?? gold["技能"]),...list(gold.required_skills),...list(gold.preferred_skills),...list(gold.action_skills ?? gold["动词+技能"])]), predictedSkills=new Set([...list(prediction.required_skills),...list(prediction.preferred_skills)]);
    expectedSkills.forEach(skill=>{if(predictedSkills.has(skill))tp++;else{fn++;sampleOk=false;errors.push({sampleId:row.sample_id,split:row.dataset_split,field:"技能漏提",expected:skill,actual:"未识别"});}});
    predictedSkills.forEach(skill=>{if(!expectedSkills.has(skill)){fp++;sampleOk=false;errors.push({sampleId:row.sample_id,split:row.dataset_split,field:"技能误提",expected:"不应提取",actual:skill});}});
    if(sampleOk)passed++;
    predictions.push({sample_id:row.sample_id,dataset_split:row.dataset_split,prediction});
    progress.value=Math.round((i+1)/runnableRows.value.length*100);
    if(i%8===0) await new Promise(resolve=>setTimeout(resolve,0));
  }
  const fields=Object.values(fieldStats).map(item=>({...item,accuracy:item.evaluated?Number((item.correct/item.evaluated*100).toFixed(1)):0}));
  const scalarTotal=fields.reduce((sum,item)=>sum+item.evaluated,0),scalarCorrect=fields.reduce((sum,item)=>sum+item.correct,0);
  const scalarAccuracy=scalarTotal?Number((scalarCorrect/scalarTotal*100).toFixed(1)):0,skillPrecision=tp+fp?Number((tp/(tp+fp)*100).toFixed(1)):0,skillRecall=tp+fn?Number((tp/(tp+fn)*100).toFixed(1)):0;
  const skillF1=skillPrecision+skillRecall?Number((2*skillPrecision*skillRecall/(skillPrecision+skillRecall)).toFixed(1)):0;
  result.value={count:runnableRows.value.length,passed,failed:runnableRows.value.length-passed,fields,scalarTotal,scalarCorrect,scalarAccuracy,skillPrecision,skillRecall,skillF1,overall:Number(((scalarAccuracy+skillF1)/2).toFixed(1)),errors:errors.slice(0,100),predictions,executedAt:new Date().toISOString(),split:selectedSplit.value};
  running.value=false; ElMessage.success("评测完成，结果已按真实预测与金标准计算");
}

function tone(value){return value>=90?"pass":value>=80?"warn":"fail";}
function exportPredictions(){if(!result.value)return;const payload={task:{algorithm:"browser-rule-baseline-v1.0",split:result.value.split,executed_at:result.value.executedAt,metrics:{overall:result.value.overall,scalar_accuracy:result.value.scalarAccuracy,skill_precision:result.value.skillPrecision,skill_recall:result.value.skillRecall,skill_f1:result.value.skillF1}},predictions:result.value.predictions,errors:result.value.errors};saveAs(new Blob([JSON.stringify(payload,null,2)],{type:"application/json;charset=utf-8"}),`jd_predictions_${result.value.split}_v1.0.json`);}
</script>

<style scoped>
.jd-evaluator{margin:16px 0 20px;padding:20px;border:1px solid #d9e4ea;border-radius:14px;background:linear-gradient(145deg,#fbfefe,#f4f9fb)}
.runner-head,.runner-toolbar,.panel-title{display:flex;align-items:center;justify-content:space-between;gap:16px}.runner-head h3,.panel-title h3{margin:3px 0}.runner-head p{margin:0;color:#66778a;font-size:12px}.runner-head small{color:#16868b;font-weight:700;letter-spacing:1px}
.upload-grid{display:grid;grid-template-columns:1fr 1fr;gap:14px;margin:18px 0}.upload-grid article{padding:15px;border:1px dashed #bdcbd5;border-radius:10px;background:#fff}.upload-grid article.ready{border-color:#58af8d;background:#f4fcf8}.upload-grid header{display:flex;justify-content:space-between;align-items:center}.upload-grid p{min-height:34px;color:#738295;font-size:12px}.upload-grid code{color:#156f75}
.validation-alert{margin:12px 0}.validation-details{display:flex;flex-wrap:wrap;gap:8px;margin-top:6px}.validation-details span{padding:3px 7px;border-radius:5px;background:rgba(255,255,255,.65)}.runner-toolbar{justify-content:flex-start;margin:16px 0}.runner-toolbar>span{margin-right:auto;color:#66778a;font-size:12px}
.result-cards{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin-top:18px}.result-cards article{padding:16px;border-left:4px solid #2f75b5;border-radius:9px;background:#fff;box-shadow:0 4px 15px rgba(31,60,75,.06)}.result-cards article.pass{border-color:#28a779}.result-cards article.warn{border-color:#e6a23c}.result-cards article.fail{border-color:#e05b64}.result-cards span,.result-cards small{display:block;color:#708093;font-size:11px}.result-cards strong{display:block;margin:7px 0;color:#17365d;font-size:27px}
.field-result,.error-result{margin-top:18px;padding:15px;border-radius:10px;background:#fff}.panel-title span{color:#8290a0;font-size:11px}.good-text{color:#15966f}.bad-text{color:#d84f5a}@media(max-width:900px){.upload-grid,.result-cards{grid-template-columns:1fr}.runner-head,.runner-toolbar{align-items:flex-start;flex-direction:column}.runner-toolbar>span{margin-right:0}}
</style>
