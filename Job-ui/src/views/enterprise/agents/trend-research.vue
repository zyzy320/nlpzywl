<template>
  <main class="agent-workbench agent-workbench--trend">
    <AgentHero
      title="趋势洞察研究 Agent"
      description="把资讯信号、新兴岗位和技能变化组织成可追溯的研究简报，帮助你发现机会并识别不确定性。"
      icon="fas fa-chart-line"
      theme="trend"
      back-path="/enterprise/agents"
    />

    <div class="agent-workbench__layout">
      <aside class="task-panel">
        <div class="task-panel__title">
          <span>01</span>
          <div>
            <h2>定义研究范围</h2>
            <p>范围越清晰，结论越有参考价值</p>
          </div>
        </div>
        <el-form label-position="top" class="task-form">
          <el-form-item label="研究主题"
            ><el-input
              v-model="form.topic"
              placeholder="例如：AI 应用岗位需求变化"
          /></el-form-item>
          <el-form-item label="关注行业"
            ><el-select v-model="form.industry" filterable style="width: 100%"
              ><el-option label="全部行业" value="全部行业" /><el-option
                v-for="item in industries"
                :key="item"
                :label="item"
                :value="item" /></el-select
          ></el-form-item>
          <el-form-item label="观察周期"
            ><el-segmented
              v-model="form.horizon"
              :options="['近30天', '近3个月', '近6个月']"
              block
          /></el-form-item>
          <el-form-item label="分析维度"
            ><el-checkbox-group v-model="form.dimensions" class="dimension-list"
              ><el-checkbox value="demand">岗位需求</el-checkbox
              ><el-checkbox value="skills">技能变化</el-checkbox
              ><el-checkbox value="opportunities">机会岗位</el-checkbox
              ><el-checkbox value="risks"
                >风险信号</el-checkbox
              ></el-checkbox-group
            ></el-form-item
          >
          <el-form-item label="需要回答的问题"
            ><el-input
              v-model="form.question"
              type="textarea"
              :rows="4"
              placeholder="例如：未来三个月哪些岗位和技能值得提前布局？"
          /></el-form-item>
          <el-form-item label="研究用途"
            ><el-select v-model="form.purpose" style="width: 100%"
              ><el-option
                v-for="item in [
                  '招聘规划',
                  '岗位设计',
                  '人才培养',
                  '管理层汇报',
                ]"
                :key="item"
                :label="item"
                :value="item" /></el-select
          ></el-form-item>
        </el-form>
        <button
          class="agent-primary"
          type="button"
          :disabled="generating"
          @click="generate"
        >
          <i
            :class="
              generating
                ? 'fas fa-spinner fa-spin'
                : 'fas fa-magnifying-glass-chart'
            "
          ></i
          >{{
            generating
              ? "Agent 正在研究"
              : result
                ? "更新研究简报"
                : "生成趋势简报"
          }}
        </button>
        <p class="task-panel__safe">
          <i class="fas fa-link"></i> 每项事实结论尽量保留来源证据
        </p>
      </aside>

      <section
        v-loading="generating"
        element-loading-text="Agent 正在读取趋势信号、聚合技能并校验证据…"
        class="result-panel"
      >
        <template v-if="result">
          <div class="result-panel__top">
            <div>
              <span class="section-kicker">TREND RESEARCH BRIEF</span>
              <h2>{{ form.topic || "趋势研究简报" }}</h2>
              <p>
                {{ form.industry }} · {{ form.horizon }} · 生成于
                {{ run.generatedAt }}
              </p>
            </div>
            <button type="button" @click="copyBrief">
              <i class="far fa-copy"></i>复制简报
            </button>
          </div>
          <AgentTrace :items="run.toolTrace || []" />

          <section class="trend-summary">
            <div class="trend-summary__main">
              <span>研究摘要</span>
              <h3>{{ result.summary }}</h3>
              <div>
                <b
                  ><i class="fas fa-wave-square"></i
                  >{{ result.signalCount || 0 }} 条资讯信号</b
                ><b
                  ><i class="fas fa-briefcase"></i
                  >{{ result.opportunityJobs?.length || 0 }} 个机会岗位</b
                ><b
                  ><i class="fas fa-tags"></i
                  >{{ result.hotSkills?.length || 0 }} 个重点技能</b
                >
              </div>
            </div>
            <div class="confidence-stamp" :class="confidenceClass">
              <span>结论置信度</span
              ><strong>{{ result.confidence || "待评估" }}</strong
              ><small>基于当前样本</small>
            </div>
          </section>

          <section class="result-card result-card--wide">
            <div class="result-card__head primary">
              <span><i class="fas fa-binoculars"></i></span>
              <div><h3>关键发现</h3></div>
            </div>
            <div class="finding-grid">
              <article
                v-for="(finding, index) in result.keyFindings || []"
                :key="finding.title"
              >
                <div>
                  <b>0{{ index + 1 }}</b
                  ><span :class="confidenceTag(finding.confidence)"
                    >{{ finding.confidence }}置信</span
                  >
                </div>
                <h4>{{ finding.title }}</h4>
                <p>{{ finding.insight }}</p>
                <footer>
                  <i class="fas fa-arrow-right"></i>{{ finding.impact }}
                </footer>
              </article>
            </div>
          </section>

          <div class="result-grid result-grid--two">
            <section class="result-card">
              <div class="result-card__head primary">
                <span><i class="fas fa-fire-flame-curved"></i></span>
                <div>
                  <h3>热点技能雷达</h3>
                </div>
              </div>
              <div class="skill-radar">
                <div
                  v-for="(skill, index) in result.hotSkills || []"
                  :key="skill"
                >
                  <span>{{ skill }}</span>
                  <div>
                    <b
                      :style="{ width: `${Math.max(20, 100 - index * 8)}%` }"
                    ></b>
                  </div>
                  <small>{{ index < 3 ? "重点关注" : "持续观察" }}</small>
                </div>
              </div>
            </section>
            <section class="result-card">
              <div class="result-card__head warning">
                <span><i class="fas fa-triangle-exclamation"></i></span>
                <div>
                  <h3>研究风险</h3>
                </div>
              </div>
              <ul class="risk-list">
                <li v-for="risk in result.risks || []" :key="risk">
                  <i class="fas fa-circle-exclamation"></i
                  ><span>{{ risk }}</span>
                </li>
              </ul>
            </section>
          </div>

          <section class="result-card result-card--wide">
            <div class="result-card__head primary">
              <span><i class="fas fa-arrow-up-right-dots"></i></span>
              <div>
                <h3>机会岗位</h3>
              </div>
            </div>
            <div v-if="result.opportunityJobs?.length" class="opportunity-grid">
              <article v-for="job in result.opportunityJobs" :key="job.name">
                <div>
                  <span>{{ job.heatGrowth || "--" }}<small>热度</small></span>
                  <div>
                    <h4>{{ job.name }}</h4>
                    <p>{{ job.industry }}</p>
                  </div>
                </div>
                <p>{{ job.reason }}</p>
                <div class="opportunity-skills">
                  <b
                    v-for="skill in (job.skills || []).slice(0, 4)"
                    :key="skill"
                    >{{ skill }}</b
                  >
                </div>
              </article>
            </div>
            <el-empty
              v-else
              description="当前范围内暂无机会岗位样本"
              :image-size="70"
            />
          </section>

          <div class="result-grid result-grid--two">
            <section class="result-card">
              <div class="result-card__head success">
                <span><i class="fas fa-list-check"></i></span>
                <div>
                  <h3>建议行动</h3>
                </div>
              </div>
              <ol class="action-list">
                <li
                  v-for="(action, index) in result.actionPlan || []"
                  :key="action"
                >
                  <b>{{ index + 1 }}</b
                  ><span>{{ action }}</span>
                </li>
              </ol>
            </section>
            <section class="result-card">
              <div class="result-card__head neutral">
                <span><i class="fas fa-book-open"></i></span>
                <div>
                  <h3>证据索引</h3>
                </div>
              </div>
              <div v-if="result.evidence?.length" class="evidence-list">
                <a
                  v-for="item in result.evidence"
                  :key="item.title"
                  :href="safeUrl(item.url)"
                  :target="item.url ? '_blank' : undefined"
                  :class="{ disabled: !item.url }"
                  ><span><i class="fas fa-newspaper"></i></span>
                  <div>
                    <b>{{ item.title || "未命名资讯" }}</b>
                    <p>
                      {{ item.source || "资讯采集" }} ·
                      {{ item.publishedAt || "时间待补充" }}
                    </p>
                  </div>
                  <i class="fas fa-arrow-up-right-from-square"></i
                ></a>
              </div>
              <el-empty
                v-else
                description="当前暂无资讯证据，请先完成趋势数据采集"
                :image-size="60"
              />
            </section>
          </div>
        </template>

        <div v-else class="result-empty">
          <span><i class="fas fa-magnifying-glass-chart"></i></span>
          <h2>从数据中提炼可验证的趋势</h2>
          <p>
            Agent
            会检索行业资讯、新兴岗位和技能变化，输出研究发现、机会判断、风险说明与证据索引。
          </p>
          <div>
            <b><i class="fas fa-newspaper"></i> 资讯信号</b
            ><i class="fas fa-arrow-right"></i
            ><b><i class="fas fa-gears"></i> 聚合研究</b
            ><i class="fas fa-arrow-right"></i
            ><b><i class="fas fa-file-circle-check"></i> 证据简报</b>
          </div>
        </div>
      </section>
    </div>

    <AgentChat
      v-if="result"
      agent-type="trend-research"
      :context="result"
      :suggestions="[
        '哪些结论证据最充分？',
        '把机会岗位按优先级排序',
        '这份趋势简报如何用于招聘规划？',
      ]"
      placeholder="例如：只看人工智能行业，未来三个月最值得关注什么？"
    />
  </main>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import AgentHero from "@/views/agents/components/AgentHero.vue";
import AgentTrace from "@/views/agents/components/AgentTrace.vue";
import AgentChat from "@/views/agents/components/AgentChat.vue";
import { runTrendResearch } from "@/api/agents";
import { getIndustryCategories } from "@/api/enterprise/insights";

const industries = ref([]);
const generating = ref(false);
const result = ref(null);
const run = ref({});
const form = reactive({
  topic: "AI 应用岗位需求与技能变化",
  industry: "全部行业",
  horizon: "近3个月",
  dimensions: ["demand", "skills", "opportunities", "risks"],
  question: "未来三个月哪些岗位和技能值得提前布局？",
  purpose: "招聘规划",
});
const confidenceClass = computed(() => confidenceTag(result.value?.confidence));

async function generate() {
  if (!form.topic.trim()) return ElMessage.warning("请填写研究主题");
  generating.value = true;
  try {
    const response = await runTrendResearch({ ...form });
    run.value = response;
    result.value = response.result || {};
    ElMessage.success("趋势研究简报已生成");
  } finally {
    generating.value = false;
  }
}

function confidenceTag(value) {
  return value === "高" ? "high" : value === "低" ? "low" : "medium";
}
function safeUrl(url) {
  return /^https?:\/\//i.test(url || "") ? url : undefined;
}
async function copyBrief() {
  const findings = (result.value.keyFindings || [])
    .map((item, index) => `${index + 1}. ${item.title}：${item.insight}`)
    .join("\n");
  await navigator.clipboard.writeText(
    `${form.topic}\n${result.value.summary}\n\n${findings}`,
  );
  ElMessage.success("研究简报已复制");
}

onMounted(async () => {
  try {
    industries.value = await getIndustryCategories();
  } catch (_) {
    industries.value = [];
  }
});
</script>

<style scoped src="../../../assets/styles/agent-workbench.css"></style>
<style scoped>
.dimension-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  width: 100%;
}
.dimension-list :deep(.el-checkbox) {
  margin-right: 0;
  color: #536b78;
  font-size: 11px;
}
.trend-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 16px;
  padding: 21px 23px;
  background: linear-gradient(120deg, #f5f2fb, #fbfafd);
  border: 1px solid #e4ddf0;
  border-radius: 16px;
}
.trend-summary__main > span {
  color: #7562a3;
  font-size: 10px;
  font-weight: 800;
}
.trend-summary h3 {
  max-width: 790px;
  margin: 7px 0 13px;
  font-size: 16px;
  line-height: 1.65;
}
.trend-summary__main > div {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.trend-summary__main b {
  padding: 6px 8px;
  color: #675981;
  font-size: 10px;
  background: #fff;
  border: 1px solid #e4dfee;
  border-radius: 7px;
}
.trend-summary__main b i {
  margin-right: 6px;
  color: #7c68a9;
}
.confidence-stamp {
  flex: 0 0 105px;
  padding: 14px;
  text-align: center;
  background: #fff;
  border: 1px solid #e2dcec;
  border-radius: 14px;
}
.confidence-stamp span,
.confidence-stamp small,
.confidence-stamp strong {
  display: block;
}
.confidence-stamp span {
  color: #8a819c;
  font-size: 9px;
}
.confidence-stamp strong {
  margin: 4px 0;
  color: #b17c2e;
  font-size: 24px;
}
.confidence-stamp.high strong {
  color: #2e9871;
}
.confidence-stamp.low strong {
  color: #cc6262;
}
.confidence-stamp small {
  color: #a39cac;
  font-size: 8px;
}
.finding-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}
.finding-grid article {
  padding: 15px;
  background: #f9fafc;
  border: 1px solid #e4e8ee;
  border-radius: 12px;
}
.finding-grid article > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.finding-grid article > div > b {
  color: #d4cede;
  font-size: 24px;
}
.finding-grid article > div > span {
  padding: 3px 6px;
  font-size: 8px;
  font-weight: 800;
  border-radius: 5px;
}
.finding-grid .high {
  color: #278664;
  background: #e8f6f0;
}
.finding-grid .medium {
  color: #a87227;
  background: #fff2df;
}
.finding-grid .low {
  color: #b75555;
  background: #fdecec;
}
.finding-grid h4 {
  margin: 7px 0;
  font-size: 13px;
}
.finding-grid p {
  margin: 0;
  color: #667c88;
  font-size: 11px;
  line-height: 1.7;
}
.finding-grid footer {
  margin-top: 11px;
  padding-top: 9px;
  color: #755f99;
  font-size: 10px;
  line-height: 1.55;
  border-top: 1px solid #e8e4ef;
}
.finding-grid footer i {
  margin-right: 7px;
}
.skill-radar {
  display: grid;
  gap: 9px;
}
.skill-radar > div {
  display: grid;
  grid-template-columns: 90px 1fr 52px;
  align-items: center;
  gap: 8px;
}
.skill-radar span {
  overflow: hidden;
  color: #526b78;
  font-size: 10px;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.skill-radar > div > div {
  height: 7px;
  overflow: hidden;
  background: #eeeaf5;
  border-radius: 999px;
}
.skill-radar > div > div b {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, #7662a4, #a68ac8);
  border-radius: 999px;
}
.skill-radar small {
  color: #9487a9;
  font-size: 8px;
}
.risk-list {
  display: grid;
  gap: 9px;
  margin: 0;
  padding: 0;
  list-style: none;
}
.risk-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  color: #776d61;
  font-size: 10px;
  line-height: 1.6;
  background: #fff9f1;
  border: 1px solid #f3e7d5;
  border-radius: 8px;
}
.risk-list i {
  margin-top: 2px;
  color: #cf8d39;
}
.opportunity-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 11px;
}
.opportunity-grid article {
  display: flex;
  flex-direction: column;
  padding: 14px;
  background: #f9fafc;
  border: 1px solid #e5e8ee;
  border-radius: 11px;
}
.opportunity-grid article > div:first-child {
  display: flex;
  align-items: center;
  gap: 10px;
}
.opportunity-grid article > div:first-child > span {
  display: grid;
  place-items: center;
  width: 45px;
  height: 45px;
  color: #7562a3;
  font-size: 13px;
  font-weight: 850;
  background: #f0ecf7;
  border-radius: 12px;
}
.opportunity-grid article > div:first-child > span small {
  display: block;
  font-size: 7px;
}
.opportunity-grid h4 {
  margin: 0;
  font-size: 12px;
}
.opportunity-grid article > div p {
  margin: 3px 0 0;
  color: #948ba0;
  font-size: 9px;
}
.opportunity-grid article > p {
  flex: 1;
  margin: 10px 0;
  color: #6d7c87;
  font-size: 10px;
  line-height: 1.6;
}
.opportunity-skills {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}
.opportunity-skills b {
  padding: 3px 5px;
  color: #71618d;
  font-size: 8px;
  background: #f1eef6;
  border-radius: 4px;
}
.action-list {
  display: grid;
  gap: 9px;
  margin: 0;
  padding: 0;
  list-style: none;
}
.action-list li {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 10px;
  background: #f7faf9;
  border-radius: 9px;
}
.action-list li b {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 22px;
  height: 22px;
  color: #fff;
  font-size: 9px;
  background: #439276;
  border-radius: 7px;
}
.action-list li span {
  color: #5d736d;
  font-size: 10px;
  line-height: 1.6;
}
.evidence-list {
  display: grid;
  gap: 7px;
  max-height: 280px;
  overflow-y: auto;
}
.evidence-list a {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 9px;
  color: inherit;
  text-decoration: none;
  background: #f8fafb;
  border: 1px solid #e5eaed;
  border-radius: 9px;
}
.evidence-list a:hover {
  border-color: #a99bc1;
}
.evidence-list a.disabled {
  pointer-events: none;
}
.evidence-list a > span {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 28px;
  height: 28px;
  color: #7562a3;
  background: #f0edf6;
  border-radius: 8px;
}
.evidence-list a > div {
  min-width: 0;
  flex: 1;
}
.evidence-list b {
  display: block;
  overflow: hidden;
  color: #536874;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.evidence-list p {
  margin: 3px 0 0;
  color: #98a3a9;
  font-size: 8px;
}
.evidence-list a > i {
  color: #a9a1b4;
  font-size: 9px;
}
@media (max-width: 1100px) {
  .finding-grid,
  .opportunity-grid {
    grid-template-columns: 1fr;
  }
  .trend-summary {
    align-items: flex-start;
    flex-direction: column;
  }
  .confidence-stamp {
    width: 100%;
    box-sizing: border-box;
  }
}
@media (max-width: 560px) {
  .dimension-list {
    grid-template-columns: 1fr;
  }
  .skill-radar > div {
    grid-template-columns: 70px 1fr;
  }
  .skill-radar small {
    display: none;
  }
}
</style>
