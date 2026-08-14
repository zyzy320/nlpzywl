<template>
  <section class="project-bridge" v-loading="loading">
    <header class="bridge-head">
      <div>
        <span class="bridge-eyebrow"><i></i> LIVE PROJECT PIPELINE</span>
        <h2>项目全流程验收链</h2>
        <p>直接读取当前项目的岗位、图谱、简历和匹配数据；评测失败可回到对应业务模块复核与修正。</p>
      </div>
      <div class="bridge-status">
        <el-tag :type="connectedCount === modules.length ? 'success' : 'warning'" effect="plain">
          {{ connectedCount }}/{{ modules.length }} 个环节已连接
        </el-tag>
        <el-button link type="primary" @click="loadContext"><el-icon><Refresh /></el-icon>刷新实时数据</el-button>
      </div>
    </header>

    <div class="pipeline">
      <template v-for="(item, index) in modules" :key="item.key">
        <article class="pipeline-card" :class="{ disconnected: !item.connected }" @click="go(item.path)">
          <div class="pipeline-card__top">
            <span class="pipeline-index">0{{ index + 1 }}</span>
            <el-tag :type="item.connected ? 'success' : 'info'" size="small">{{ item.connected ? "实时数据" : "待连接" }}</el-tag>
          </div>
          <el-icon class="pipeline-icon"><component :is="item.icon" /></el-icon>
          <h3>{{ item.name }}</h3>
          <p>{{ item.description }}</p>
          <div class="pipeline-value"><strong>{{ item.value }}</strong><span>{{ item.unit }}</span></div>
          <footer><span>{{ item.evidence }}</span><el-icon><ArrowRight /></el-icon></footer>
        </article>
        <div v-if="index < modules.length - 1" class="pipeline-arrow"><el-icon><Right /></el-icon></div>
      </template>
    </div>

    <div class="matrix-block">
      <div class="matrix-title">
        <h3>现有功能与赛题验收映射</h3>
        <p>评测中心不另造业务结果，而是对项目已有输出建立金标准、计算指标并形成修复闭环。</p>
      </div>
      <el-table :data="acceptanceMatrix" stripe>
        <el-table-column prop="module" label="项目功能" min-width="150" />
        <el-table-column prop="output" label="真实业务输出" min-width="210" />
        <el-table-column prop="evaluation" label="验收方式" min-width="230" />
        <el-table-column prop="metric" label="核心指标" min-width="160" />
        <el-table-column prop="feedback" label="失败回流" min-width="180" />
        <el-table-column label="业务入口" width="100">
          <template #default="{ row }"><el-button link type="primary" @click="go(row.path)">前往复核</el-button></template>
        </el-table-column>
      </el-table>
    </div>

    <div class="boundary-note">
      <el-icon><InfoFilled /></el-icon>
      <div><b>数据边界说明</b><p>上方数量来自项目实时接口；下方准确率必须来自冻结测试集与人工金标准。接口不可用时显示“待连接”，不会用演示数字冒充实时数据。</p></div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ArrowRight, Briefcase, Connection, DataAnalysis, DocumentChecked, InfoFilled, MagicStick, Refresh, Right, TrendCharts, UserFilled } from "@element-plus/icons-vue";
import { getEnterpriseJobs } from "@/api/enterprise/jobs";
import { getEmergingJobs } from "@/api/enterprise/insights";
import { getCandidates } from "@/api/enterprise/talent";
import { getEnterpriseInsightsGraph } from "@/api/enterprise/graph";

const router = useRouter();
const loading = ref(false);
const context = ref({ emerging: null, jobs: null, candidates: null, graphNodes: null, sourceKinds: null, parsed: null, matched: null });

const settledValue = (result, fallback = []) => result.status === "fulfilled" ? result.value : fallback;
const unwrap = (response) => response?.data?.data ?? response?.data ?? response ?? {};

async function loadContext() {
  loading.value = true;
  try {
    const [emergingResult, jobsResult, candidatesResult, graphResult] = await Promise.allSettled([
      getEmergingJobs(), getEnterpriseJobs(), getCandidates(), getEnterpriseInsightsGraph(),
    ]);
    const emerging = settledValue(emergingResult, null);
    const jobs = settledValue(jobsResult, null);
    const candidates = settledValue(candidatesResult, null);
    const graph = graphResult.status === "fulfilled" ? unwrap(graphResult.value) : null;
    const sourceKinds = Array.isArray(emerging)
      ? new Set(emerging.map((item) => item.source || item.sourceType).filter(Boolean)).size
      : null;
    const graphNodes = graph
      ? (graph.nodes?.length ?? graph.nodeCount ?? graph.statistics?.nodeCount ?? 0)
      : null;
    context.value = {
      emerging: Array.isArray(emerging) ? emerging.length : null,
      jobs: Array.isArray(jobs) ? jobs.length : null,
      candidates: Array.isArray(candidates) ? candidates.length : null,
      sourceKinds,
      graphNodes,
      parsed: Array.isArray(candidates) ? candidates.filter((item) => item.parseStatus === "success").length : null,
      matched: Array.isArray(candidates) ? candidates.filter((item) => Number.isFinite(Number(item.matchScore))).length : null,
    };
  } finally {
    loading.value = false;
  }
}

const display = (value) => value === null || value === undefined ? "--" : value;
const modules = computed(() => [
  { key: "source", name: "多源岗位数据", description: "招聘岗位采集、清洗与来源融合", value: display(context.value.sourceKinds), unit: "类来源", evidence: "检验时效、噪声与来源覆盖", connected: context.value.sourceKinds !== null, icon: DataAnalysis, path: "/enterprise/insights?tab=trends" },
  { key: "emerging", name: "新兴岗位发现", description: "识别并定义正在兴起的新岗位", value: display(context.value.emerging), unit: "个岗位", evidence: "验证岗位发现与定义质量", connected: context.value.emerging !== null, icon: TrendCharts, path: "/enterprise/insights?tab=emerging" },
  { key: "optimization", name: "AI岗位优化", description: "生成、编辑并保存企业岗位版本", value: display(context.value.jobs), unit: "个岗位", evidence: "验证新增/删除/修改能力项", connected: context.value.jobs !== null, icon: MagicStick, path: "/enterprise/jobs" },
  { key: "graph", name: "岗位能力图谱", description: "岗位、能力和技能关系可视化", value: display(context.value.graphNodes), unit: "个节点", evidence: "专家复核覆盖与关系合理性", connected: context.value.graphNodes !== null, icon: Connection, path: "/enterprise/insights?tab=emerging" },
  { key: "resume", name: "简历解析", description: "PDF/Word简历解析与人才画像", value: display(context.value.parsed), unit: "份成功", evidence: "字段准确率与错误样本", connected: context.value.parsed !== null, icon: DocumentChecked, path: "/enterprise/talent" },
  { key: "matching", name: "人岗匹配诊断", description: "技能差距、综合匹配和人工审核", value: display(context.value.matched), unit: "份诊断", evidence: "准确率、混淆矩阵与业务价值", connected: context.value.matched !== null, icon: UserFilled, path: "/enterprise/talent" },
]);
const connectedCount = computed(() => modules.value.filter((item) => item.connected).length);
const acceptanceMatrix = [
  { module: "新兴岗位发现与定义", output: "岗位名称、职责、技能、应用场景、来源", evaluation: "人工确认岗位是否真实新兴，逐字段对照金标准", metric: "定义完整率、专家认可率", feedback: "岗位洞察 / 人工优化", path: "/enterprise/insights?tab=emerging" },
  { module: "既有岗位 AI 优化", output: "优化前后职责、要求、必备与加分技能", evaluation: "标注能力项新增、删除、修改及来源证据", metric: "变更识别准确率、来源覆盖率", feedback: "岗位管理与AI优化", path: "/enterprise/jobs" },
  { module: "岗位能力图谱", output: "岗位—能力—技能点节点与关系", evaluation: "HR与技术专家复核节点覆盖、准确性和关系合理性", metric: "图谱贴合度、能力覆盖率", feedback: "新兴岗位图谱", path: "/enterprise/insights?tab=emerging" },
  { module: "简历解析与人才画像", output: "姓名、联系方式、学历、技能、项目、经历", evaluation: "系统字段与双人标注仲裁后的金标准对照", metric: "简历提取准确率 ≥90%", feedback: "人才管理 / 简历预览", path: "/enterprise/talent" },
  { module: "人岗匹配与差距诊断", output: "匹配分、结论、技能缺口、推荐理由", evaluation: "100组人工匹配结论与系统结论构建混淆矩阵", metric: "人岗匹配准确率 ≥90%", feedback: "人才管理 / 人工校准", path: "/enterprise/talent" },
  { module: "岗位发布与招聘闭环", output: "岗位发布状态、候选人投递、审核阶段", evaluation: "记录人工流程与系统流程耗时及结果完整率", metric: "效率提升、用户满意度", feedback: "岗位管理 / 人才管理", path: "/enterprise/jobs" },
];

function go(path) { router.push(path); }
onMounted(loadContext);
</script>

<style scoped lang="scss">
.project-bridge{margin:14px 0;padding:20px;border:1px solid #dfe9ef;border-radius:15px;background:#fff;box-shadow:0 8px 24px rgba(30,64,91,.06)}.bridge-head{display:flex;align-items:flex-start;justify-content:space-between;gap:20px;margin-bottom:18px}.bridge-eyebrow{display:flex;align-items:center;gap:7px;color:#0e8297;font-size:10px;font-weight:800;letter-spacing:.08em}.bridge-eyebrow i{width:7px;height:7px;border-radius:50%;background:#18a47d;box-shadow:0 0 0 4px #dcf7ed}.bridge-head h2{margin:6px 0;font-size:20px}.bridge-head p,.matrix-title p,.boundary-note p{margin:0;color:#7b899b;font-size:12px;line-height:1.6}.bridge-status{display:flex;align-items:center;gap:12px}.pipeline{display:flex;align-items:stretch;gap:7px}.pipeline-card{flex:1;min-width:0;padding:13px;border:1px solid #dfebef;border-radius:11px;background:linear-gradient(180deg,#fff,#f8fcfd);cursor:pointer;transition:.2s}.pipeline-card:hover{transform:translateY(-2px);border-color:#66bdc1;box-shadow:0 9px 20px rgba(18,126,137,.11)}.pipeline-card.disconnected{filter:saturate(.65)}.pipeline-card__top{display:flex;align-items:center;justify-content:space-between}.pipeline-index{color:#b2becb;font-size:11px;font-weight:800}.pipeline-icon{margin-top:13px;color:#0e8297;font-size:23px}.pipeline-card h3{margin:8px 0 5px;font-size:14px}.pipeline-card p{min-height:36px;margin:0;color:#8390a1;font-size:10px;line-height:1.6}.pipeline-value{margin-top:11px}.pipeline-value strong{font-size:22px}.pipeline-value span{margin-left:4px;color:#8090a1;font-size:10px}.pipeline-card footer{display:flex;align-items:center;justify-content:space-between;gap:5px;margin-top:11px;padding-top:9px;border-top:1px solid #e7eef2;color:#607384;font-size:9px}.pipeline-arrow{display:grid;place-items:center;color:#91a6ad}.matrix-block{margin-top:24px}.matrix-title{margin-bottom:13px}.matrix-title h3{margin:0 0 4px;font-size:16px}.boundary-note{display:flex;align-items:flex-start;gap:10px;margin-top:14px;padding:12px;border:1px solid #dbecef;border-radius:9px;color:#196f78;background:#f2fbfc}.boundary-note>.el-icon{margin-top:2px}.boundary-note b{font-size:12px}.boundary-note p{margin-top:3px}@media(max-width:1300px){.pipeline{display:grid;grid-template-columns:repeat(3,1fr)}.pipeline-arrow{display:none}}@media(max-width:760px){.bridge-head,.bridge-status{align-items:flex-start;flex-direction:column}.pipeline{grid-template-columns:1fr}}
</style>
