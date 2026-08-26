<template>
  <div class="candidate-agent-page">
    <CandidateNavbar />
    <main class="agent-workbench agent-workbench--career">
      <AgentHero
        title="职业规划 Agent"
        description="连接你的简历、目标岗位与平台技能数据，生成可解释的职业定位和阶段成长方案。"
        icon="fas fa-route"
        theme="career"
        back-path="/candidate/agents"
      />

      <div class="agent-workbench__layout">
        <aside class="task-panel">
          <div class="task-panel__title">
            <span>01</span>
            <div>
              <h2>设置规划目标</h2>
                <p>智能体将据此限定分析范围</p>
            </div>
          </div>
          <el-form label-position="top" class="task-form">
            <el-form-item label="选择简历">
              <el-select
                v-model="form.resumeId"
                placeholder="选择一份简历"
                style="width: 100%"
              >
                <el-option
                  v-for="resume in resumes"
                  :key="resume.id"
                  :label="resume.resumeName || '未命名简历'"
                  :value="resume.id"
                >
                  <span>{{ resume.resumeName || "未命名简历" }}</span
                  ><small v-if="resume.isDefault" class="option-badge"
                    >默认</small
                  >
                </el-option>
              </el-select>
              <router-link
                v-if="!resumes.length"
                class="task-form__hint"
                to="/candidate/resume-intent"
                >还没有简历？先去创建</router-link
              >
            </el-form-item>
            <el-form-item label="目标岗位">
              <el-select
                v-model="form.targetJobId"
                filterable
                clearable
                placeholder="选择岗位，或在下方输入方向"
                style="width: 100%"
                @change="syncTargetJob"
              >
                <el-option
                  v-for="job in jobs"
                  :key="job.id"
                  :label="job.title"
                  :value="job.id"
                  ><span>{{ job.title }}</span
                  ><small class="option-company">{{
                    job.company
                  }}</small></el-option
                >
              </el-select>
            </el-form-item>
            <el-form-item label="职业方向">
              <el-input
                v-model="form.targetPosition"
                placeholder="例如：Java 后端开发工程师"
              />
            </el-form-item>
            <div class="task-form__row">
              <el-form-item label="期望城市"
                ><el-input v-model="form.city" placeholder="杭州"
              /></el-form-item>
              <el-form-item label="期望薪资"
                ><el-input v-model="form.salary" placeholder="12-18K"
              /></el-form-item>
            </div>
            <el-form-item label="规划周期">
              <el-segmented
                v-model="form.period"
                :options="['1个月', '3个月', '6个月']"
                block
              />
            </el-form-item>
            <el-form-item label="本次最想解决的问题">
              <el-input
                v-model="form.focus"
                type="textarea"
                :rows="3"
                placeholder="例如：我想在三个月内达到可投递水平"
              />
            </el-form-item>
          </el-form>
          <button
            class="agent-primary"
            type="button"
            :disabled="generating"
            @click="generatePlan"
          >
            <i
              :class="
                generating
                  ? 'fas fa-spinner fa-spin'
                  : 'fas fa-wand-magic-sparkles'
              "
            ></i
            >{{
              generating
                ? "Agent 正在分析"
                : result
                  ? "重新生成规划"
                  : "生成职业规划"
            }}
          </button>
          <p class="task-panel__safe">
            <i class="fas fa-lock"></i> 只读取简历，不会自动修改或投递
          </p>
        </aside>

        <section
          v-loading="generating"
          element-loading-text="Agent 正在读取简历、匹配岗位并生成学习路径…"
          class="result-panel"
        >
          <template v-if="result">
            <div class="result-panel__top">
              <div>
          <span class="section-kicker">职业规划报告</span>
                <h2>你的职业成长方案</h2>
                <p>
                  生成于 {{ run.generatedAt }} ·
                  {{
                    run.modelMode === "llm" ? "大模型增强分析" : "业务规则分析"
                  }}
                </p>
              </div>
              <button type="button" @click="copyReport">
                <i class="far fa-copy"></i> 复制摘要
              </button>
            </div>
            <AgentTrace :items="run.toolTrace || []" />

            <section class="career-summary">
              <div
                class="score-ring"
                :style="{ '--score': `${result.matchScore || 0}%` }"
              >
                <div>
                  <strong>{{ result.matchScore || 0 }}</strong
                  ><span>综合匹配度</span>
                </div>
              </div>
              <div class="career-summary__content">
                <span>推荐职业方向</span>
                <h3>{{ result.targetDirection }}</h3>
                <p>{{ result.summary }}</p>
                <div class="career-summary__tags">
                  <b>规划周期 {{ form.period }}</b
                  ><b>{{ form.city || "城市不限" }}</b
                  ><b>{{ form.salary || "薪资待定" }}</b>
                </div>
              </div>
            </section>

            <div class="result-grid result-grid--two">
              <section class="result-card">
                <div class="result-card__head success">
                  <span><i class="fas fa-circle-check"></i></span>
                  <div><h3>当前优势</h3></div>
                </div>
                <ul class="check-list success">
                  <li v-for="item in result.advantages || []" :key="item">
                    <i class="fas fa-check"></i><span>{{ item }}</span>
                  </li>
                </ul>
              </section>
              <section class="result-card">
                <div class="result-card__head warning">
                  <span><i class="fas fa-arrow-trend-up"></i></span>
                  <div>
                    <h3>优先补齐</h3>
                  </div>
                </div>
                <div class="gap-list">
                  <div v-for="gap in result.gaps || []" :key="gap.name">
                    <span>{{ gap.name }}</span
                    ><b>{{ levelLabel(gap.level) }}</b>
                    <p>{{ gap.reason }}</p>
                  </div>
                </div>
              </section>
            </div>

            <section class="result-card result-card--wide">
              <div class="result-card__head primary">
                <span><i class="fas fa-timeline"></i></span>
                <div>
                  <h3>{{ form.period }}行动路线</h3>
                </div>
              </div>
              <div class="timeline">
                <div
                  v-for="(stage, index) in result.learningPlan || []"
                  :key="stage.stage"
                >
                  <span>{{ index + 1 }}</span>
                  <div>
                    <b>{{ stage.stage }}</b>
                    <h4>{{ stage.goal }}</h4>
                    <ul>
                      <li v-for="task in stage.tasks || []" :key="task">
                        {{ task }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>
            </section>

            <section class="result-card result-card--wide">
              <div class="result-card__head primary">
                <span><i class="fas fa-briefcase"></i></span>
                <div>
                  <h3>推荐岗位</h3>
                </div>
              </div>
              <div
                v-if="result.recommendedJobs?.length"
                class="job-recommendations"
              >
                <article v-for="job in result.recommendedJobs" :key="job.jobId">
                  <div>
                    <span>{{ job.matchScore }}%</span>
                    <div>
                      <h4>{{ job.title }}</h4>
                      <p>{{ job.company }}</p>
                    </div>
                  </div>
                  <p>{{ job.reason }}</p>
                  <router-link
                    :to="{
                      path: '/candidate/jobParse',
                      query: { jobId: job.jobId, resumeId: form.resumeId },
                    }"
                    >查看匹配详情 <i class="fas fa-arrow-right"></i
                  ></router-link>
                </article>
              </div>
              <el-empty
                v-else
                description="暂无可推荐岗位，仍可按学习路径提升"
                :image-size="70"
              />
            </section>

            <div class="result-grid result-grid--two">
              <section class="result-card">
                <div class="result-card__head neutral">
                  <span><i class="fas fa-file-lines"></i></span>
                  <div>
                    <h3>简历优化建议</h3>
                  </div>
                </div>
                <ol class="number-list">
                  <li
                    v-for="(item, index) in textList(result.resumeSuggestions)"
                    :key="`resume-${index}`"
                  >
                    {{ item }}
                  </li>
                </ol>
              </section>
              <section class="result-card">
                <div class="result-card__head neutral">
                  <span><i class="fas fa-paper-plane"></i></span>
                  <div>
                    <h3>投递策略</h3>
                  </div>
                </div>
                <ol class="number-list">
                  <li
                    v-for="(item, index) in textList(result.deliveryStrategy)"
                    :key="`delivery-${index}`"
                  >
                    {{ item }}
                  </li>
                </ol>
              </section>
            </div>
          </template>

          <div v-else class="result-empty">
            <span><i class="fas fa-route"></i></span>
            <h2>从一份清晰的职业计划开始</h2>
            <p>
              完成左侧任务配置后，Agent
              会依次读取简历、检索岗位、分析能力差距，并生成阶段成长路线。
            </p>
            <div>
              <b><i class="fas fa-id-card"></i> 简历画像</b
              ><i class="fas fa-arrow-right"></i
              ><b><i class="fas fa-bullseye"></i> 岗位匹配</b
              ><i class="fas fa-arrow-right"></i
              ><b><i class="fas fa-stairs"></i> 学习路径</b>
            </div>
          </div>
        </section>
      </div>

    </main>

    <button
      v-if="result"
      type="button"
      class="agent-fab"
      title="继续和 Agent 讨论"
      @click="chatVisible = true"
    >
      <i class="fas fa-comments"></i>Agent小助手
    </button>
    <el-dialog
      v-model="chatVisible"
      width="760px"
      align-center
      class="agent-assistant-dialog"
    >
      <template #header>
        <span class="agent-assistant-dialog__title"
          ><i class="fas fa-robot"></i>Agent小助手</span
        >
      </template>
      <AgentChat
        agent-type="career-planner"
        :context="result"
        :suggestions="[
          '我三个月内最该先学什么？',
          '哪一个推荐岗位最适合我？',
          '怎么把项目经历写得更有说服力？',
        ]"
        placeholder="例如：如果我每天只能学习两小时，怎么调整计划？"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import CandidateNavbar from "@/components/CandidateNavbar.vue";
import AgentHero from "@/views/agents/components/AgentHero.vue";
import AgentTrace from "@/views/agents/components/AgentTrace.vue";
import AgentChat from "@/views/agents/components/AgentChat.vue";
import { listCandidateResumes } from "@/api/candidate/resume";
import { listApprovedJobs } from "@/api/candidate/jobs";
import { runCareerPlanner } from "@/api/agents";

const resumes = ref([]);
const jobs = ref([]);
const generating = ref(false);
const result = ref(null);
const run = ref({});
const chatVisible = ref(false);
const form = reactive({
  resumeId: null,
  targetJobId: null,
  targetPosition: "",
  city: "",
  salary: "",
  period: "3个月",
  focus: "希望明确当前差距，并获得可以执行的学习与投递计划。",
});

function syncTargetJob(id) {
  const selected = jobs.value.find((job) => String(job.id) === String(id));
  if (selected) form.targetPosition = selected.title;
}

async function loadOptions() {
  try {
    const [resumeResponse, jobResponse] = await Promise.all([
      listCandidateResumes(),
      listApprovedJobs(),
    ]);
    resumes.value = resumeResponse.data || [];
    jobs.value = jobResponse.rows || [];
    const defaultResume =
      resumes.value.find((item) => item.isDefault) || resumes.value[0];
    if (defaultResume) {
      form.resumeId = defaultResume.id;
      form.city = defaultResume.city || "";
      form.targetPosition = defaultResume.targetPositions || "";
    }
  } catch (_) {
    ElMessage.warning("简历或岗位选项加载失败，你仍可手动填写职业方向");
  }
}

async function generatePlan() {
  if (!form.resumeId && !form.targetPosition.trim())
    return ElMessage.warning("请选择简历或填写职业方向");
  generating.value = true;
  try {
    const response = await runCareerPlanner({ ...form });
    run.value = response;
    result.value = response.result || {};
    ElMessage.success("职业规划已生成");
  } finally {
    generating.value = false;
  }
}

function levelLabel(level) {
  return { high: "高优先", medium: "中优先", low: "可延后" }[level] || "待补齐";
}
function itemText(item) {
  if (item == null) return "";
  if (typeof item !== "object") return String(item).trim();
  const name =
    item.name || item.title || item.label || item.goal || item.action || "";
  const reason =
    item.reason ||
    item.description ||
    item.detail ||
    item.suggestion ||
    item.content ||
    "";
  if (!name) return String(reason).trim();
  return reason && reason !== name ? `${name}：${reason}` : String(name).trim();
}
function textList(value) {
  if (Array.isArray(value)) return value.map(itemText).filter(Boolean);
  if (value == null) return [];
  const text = String(value).trim();
  if (!text) return [];
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed)) return parsed.map(itemText).filter(Boolean);
  } catch (_) {}
  return text
    .replace(/^\s*\d+[.、)）]\s*/gm, "")
    .split(/[\r\n；;]+|(?=\s*\d+[.、)）]\s*)/)
    .map((item) => item.trim())
    .filter(Boolean);
}
async function copyReport() {
  await navigator.clipboard.writeText(
    `${result.value.targetDirection}\n匹配度：${result.value.matchScore}%\n${result.value.summary}`,
  );
  ElMessage.success("规划摘要已复制");
}

onMounted(loadOptions);
</script>

<style scoped src="../../../assets/styles/agent-workbench.css"></style>

<style scoped>
.agent-fab {
  position: fixed;
  right: 18px;
  bottom: 18px;
  z-index: 900;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 13px;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  background: linear-gradient(145deg, #16869b, #42b7bd);
  border: 0;
  border-radius: 999px;
  box-shadow: 0 6px 16px rgba(22, 134, 155, 0.3);
}

.agent-fab:hover {
  filter: brightness(0.96);
}

.agent-assistant-dialog :deep(.el-dialog__header) {
  padding-bottom: 12px;
  border-bottom: 1px solid #edf0f4;
}

.agent-assistant-dialog :deep(.el-dialog__body) {
  padding-top: 16px;
}

.agent-assistant-dialog__title {
  color: #213c4b;
  font-size: 15px;
  font-weight: 800;
}

.agent-assistant-dialog__title i {
  margin-right: 7px;
  color: #16869b;
}

@media (max-width: 600px) {
  .agent-fab {
    right: 14px;
    bottom: 14px;
  }
}
</style>
