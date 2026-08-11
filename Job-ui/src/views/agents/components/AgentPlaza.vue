<template>
  <div class="agent-plaza" :class="{ 'agent-plaza--candidate': isCandidate }">
    <section class="agent-plaza__hero">
      <div>
        <span class="agent-plaza__eyebrow"><i class="fas fa-sparkles"></i> AI AGENT WORKSPACE</span>
        <h1>{{ isCandidate ? "你的 AI 求职协作团队" : "你的智能招聘研究团队" }}</h1>
        <p>{{ isCandidate ? "从简历和目标岗位出发，把模糊的职业想法变成可执行的成长计划。" : "让专业智能体连接岗位、行业资讯和技能数据，协助你完成招聘决策。" }}</p>
      </div>
      <div class="agent-plaza__stats">
        <el-tooltip placement="bottom" effect="dark">
          <template #content>
            <div class="agent-plaza__tooltip">
              <div class="agent-plaza__tooltip-title">可用智能体 ({{ visibleAgents.length }})</div>
              <div v-for="agent in visibleAgents" :key="agent.key" class="agent-plaza__tooltip-item">
                <i :class="agentIcon(agent.key)" style="margin-right:6px;color:#a8edf0;"></i>{{ agent.name }}
              </div>
            </div>
          </template>
          <div><strong>{{ visibleAgents.length }}</strong><span>可用智能体</span></div>
        </el-tooltip>
        <el-tooltip placement="bottom" effect="dark">
          <template #content>
            <div class="agent-plaza__tooltip">
              <div class="agent-plaza__tooltip-title">业务工具 ({{ toolCount }})</div>
              <div class="agent-plaza__tooltip-list">
                <span v-for="tool in allTools" :key="tool" class="agent-plaza__tooltip-tag">{{ tool }}</span>
              </div>
            </div>
          </template>
          <div><strong>{{ toolCount }}</strong><span>业务工具</span></div>
        </el-tooltip>
        <div><strong>100%</strong><span>人工可控</span></div>
      </div>
    </section>

    <section class="agent-plaza__heading">
      <div><span>智能体广场</span><h2>选择一位专业 Agent 开始任务</h2></div>
      <div class="agent-plaza__safe"><i class="fas fa-shield-halved"></i><span><b>安全编排</b> 所有写操作由你最终确认</span></div>
    </section>

    <section v-loading="loading" class="agent-plaza__grid">
      <article v-for="agent in visibleAgents" :key="agent.key" class="agent-card" :class="`agent-card--${agent.theme}`">
        <div class="agent-card__top">
          <span class="agent-card__icon"><i :class="agentIcon(agent.key)"></i></span>
          <span class="agent-card__status"><b></b>可用</span>
        </div>
        <span class="agent-card__role">{{ agent.role }}</span>
        <h3>{{ agent.name }}</h3>
        <p>{{ agent.description }}</p>
        <div class="agent-card__tools">
          <span v-for="tool in agent.tools" :key="tool">{{ tool }}</span>
        </div>
        <div class="agent-card__foot">
          <small><i class="far fa-clock"></i> {{ agent.estimatedTime }}</small>
          <router-link :to="agentEntryTarget(agent)">进入工作台 <i class="fas fa-arrow-right"></i></router-link>
        </div>
      </article>
    </section>

    <section class="agent-plaza__how">
      <div class="agent-plaza__how-title"><span>HOW IT WORKS</span><h2>不是聊天框，而是有过程、有依据的任务协作</h2></div>
      <div class="agent-plaza__steps">
        <div><b>01</b><span><i class="fas fa-sliders"></i></span><h3>配置任务</h3><p>选择数据与目标，限定本次分析范围。</p></div>
        <i class="fas fa-arrow-right-long"></i>
        <div><b>02</b><span><i class="fas fa-gears"></i></span><h3>调用业务工具</h3><p>Agent 按白名单读取岗位、简历和趋势。</p></div>
        <i class="fas fa-arrow-right-long"></i>
        <div><b>03</b><span><i class="fas fa-chart-column"></i></span><h3>生成结构化结果</h3><p>结论、证据与行动计划分模块呈现。</p></div>
        <i class="fas fa-arrow-right-long"></i>
        <div><b>04</b><span><i class="fas fa-comments"></i></span><h3>继续协作</h3><p>围绕当前结果追问、调整和确认。</p></div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { getAgentCatalog } from "@/api/agents";

const props = defineProps({ mode: { type: String, default: "enterprise" } });
const isCandidate = computed(() => props.mode === "candidate");
const loading = ref(false);
const agents = ref([
  { key: "career-planner", name: "职业规划 Agent", role: "求职者", theme: "career", path: "/candidate/agents/career-planner", estimatedTime: "约 1-2 分钟", description: "基于简历、岗位与技能数据，生成职业定位、能力差距和阶段学习路径。", tools: ["简历查询", "岗位匹配", "差距分析", "学习路径"] },
  { key: "recruitment-advisor", name: "企业招聘顾问 Agent", role: "企业用户", theme: "recruitment", path: "/enterprise/agents/recruitment-advisor", estimatedTime: "约 1-2 分钟", description: "从业务需求出发，设计岗位、优化 JD、评估招聘难度并生成筛选指南。", tools: ["岗位查询", "趋势洞察", "JD 生成", "发布检查"] },
  { key: "trend-research", name: "趋势洞察研究 Agent", role: "企业用户", theme: "trend", path: "/enterprise/agents/trend-research", estimatedTime: "约 1-2 分钟", description: "研究行业资讯、新兴技能与岗位变化，形成带证据的机会判断和行动建议。", tools: ["趋势信号", "新兴岗位", "技能变化", "证据追溯"] },
]);

const visibleAgents = computed(() => agents.value.filter((agent) => isCandidate.value ? agent.key === "career-planner" : agent.key !== "career-planner"));
const allTools = computed(() => [...new Set(visibleAgents.value.flatMap((agent) => agent.tools || []))]);
const toolCount = computed(() => allTools.value.length);

function agentIcon(key) {
  return { "career-planner": "fas fa-route", "recruitment-advisor": "fas fa-user-tie", "trend-research": "fas fa-chart-line" }[key] || "fas fa-robot";
}

function agentEntryTarget(agent) {
  if (!isCandidate.value && agent.key === "recruitment-advisor") {
    return { path: "/enterprise/jobs", query: { workbench: "optimization" } };
  }
  return agent.path;
}

onMounted(async () => {
  loading.value = true;
  try {
    const response = await getAgentCatalog();
    if (Array.isArray(response) && response.length) agents.value = response;
  } catch (_) {
    // 后端不可用时保留页面内目录，工作台执行时再提示连接状态。
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped>
.agent-plaza { --ink: #203b49; --muted: #718690; width: min(1280px, calc(100% - 48px)); margin: 0 auto; padding: 28px 0 58px; color: var(--ink); }
.agent-plaza__hero { position: relative; display: flex; align-items: flex-end; justify-content: space-between; gap: 30px; min-height: 250px; padding: 43px 46px; overflow: hidden; color: #fff; background: linear-gradient(125deg, #113f53 0%, #176f7f 54%, #3b8f8a 100%); border-radius: 24px; box-shadow: 0 18px 42px rgba(19, 74, 88, .2); }
.agent-plaza__hero::before, .agent-plaza__hero::after { position: absolute; content: ""; border: 1px solid rgba(255,255,255,.12); border-radius: 50%; }
.agent-plaza__hero::before { top: -170px; right: -30px; width: 420px; height: 420px; }
.agent-plaza__hero::after { top: -100px; right: 40px; width: 270px; height: 270px; }
.agent-plaza__hero > * { position: relative; z-index: 1; }
.agent-plaza__eyebrow { display: inline-flex; align-items: center; gap: 8px; color: #a8edf0; font-size: 12px; font-weight: 800; letter-spacing: 1.8px; }
.agent-plaza__hero h1 { max-width: 670px; margin: 15px 0 9px; font-size: clamp(31px, 4.3vw, 47px); line-height: 1.16; letter-spacing: -1.5px; }
.agent-plaza__hero p { max-width: 670px; margin: 0; color: rgba(255,255,255,.77); font-size: 15px; line-height: 1.8; }
.agent-plaza__stats { display: flex; flex: 0 0 auto; overflow: hidden; background: rgba(8,43,52,.23); border: 1px solid rgba(255,255,255,.14); border-radius: 16px; backdrop-filter: blur(8px); }
.agent-plaza__stats div { min-width: 104px; padding: 19px 20px; text-align: center; border-right: 1px solid rgba(255,255,255,.12); }
.agent-plaza__stats div:last-child { border: 0; }
.agent-plaza__stats strong, .agent-plaza__stats span { display: block; }
.agent-plaza__stats strong { font-size: 24px; }
.agent-plaza__stats span { margin-top: 4px; color: rgba(255,255,255,.63); font-size: 11px; }
.agent-plaza__heading { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; margin: 42px 2px 20px; }
.agent-plaza__heading > div:first-child span, .agent-plaza__how-title span { color: #178499; font-size: 11px; font-weight: 800; letter-spacing: 1.7px; text-transform: uppercase; }
.agent-plaza__heading h2, .agent-plaza__how-title h2 { margin: 7px 0 0; font-size: 24px; }
.agent-plaza__safe { display: flex; align-items: center; gap: 10px; padding: 10px 13px; color: #5c7380; font-size: 12px; background: #f6faf9; border: 1px solid #dfeae6; border-radius: 12px; }
.agent-plaza__safe i { color: #2f9d75; font-size: 17px; }
.agent-plaza__safe b { display: block; color: #2d5b4b; }
.agent-plaza__grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(340px, 1fr)); gap: 20px; min-height: 260px; }
.agent-card { --accent: #17879b; --soft: #eaf7f8; position: relative; display: flex; flex-direction: column; min-height: 328px; padding: 25px; overflow: hidden; background: #fff; border: 1px solid #dfe8ec; border-radius: 20px; box-shadow: 0 11px 30px rgba(34, 61, 76, .07); transition: transform .18s, box-shadow .18s; }
.agent-card::before { position: absolute; top: 0; right: 0; left: 0; height: 4px; content: ""; background: var(--accent); }
.agent-card:hover { transform: translateY(-4px); box-shadow: 0 17px 40px rgba(34, 61, 76, .12); }
.agent-card--recruitment { --accent: #3f70a4; --soft: #eef4fb; }
.agent-card--trend { --accent: #7561a4; --soft: #f2eff9; }
.agent-card__top { display: flex; align-items: center; justify-content: space-between; }
.agent-card__icon { display: grid; place-items: center; width: 53px; height: 53px; color: var(--accent); font-size: 22px; background: var(--soft); border-radius: 16px; }
.agent-card__status { display: flex; align-items: center; gap: 6px; color: #549078; font-size: 11px; font-weight: 700; }
.agent-card__status b { width: 7px; height: 7px; background: #2db780; border-radius: 50%; box-shadow: 0 0 0 4px rgba(45,183,128,.1); }
.agent-card__role { align-self: flex-start; margin-top: 23px; padding: 5px 8px; color: var(--accent); font-size: 10px; font-weight: 800; background: var(--soft); border-radius: 6px; }
.agent-card h3 { margin: 11px 0 8px; font-size: 21px; }
.agent-card > p { min-height: 50px; margin: 0; color: var(--muted); font-size: 13px; line-height: 1.75; }
.agent-card__tools { display: flex; flex-wrap: wrap; gap: 7px; margin: 18px 0; }
.agent-card__tools span { padding: 6px 9px; color: #55717e; font-size: 11px; background: #f5f8fa; border: 1px solid #e4ebee; border-radius: 7px; }
.agent-card__foot { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-top: auto; padding-top: 17px; border-top: 1px solid #ebf0f2; }
.agent-card__foot small { color: #8a9ba3; }
.agent-card__foot a { display: inline-flex; align-items: center; gap: 8px; padding: 9px 13px; color: #fff; font-size: 12px; font-weight: 700; text-decoration: none; background: var(--accent); border-radius: 10px; }
.agent-plaza__how { margin-top: 48px; padding: 31px; background: #f5f8f9; border: 1px solid #e2eaed; border-radius: 21px; }
.agent-plaza__how-title { text-align: center; }
.agent-plaza__steps { display: flex; align-items: center; justify-content: center; gap: 21px; margin-top: 28px; }
.agent-plaza__steps > div { position: relative; flex: 1; max-width: 220px; text-align: center; }
.agent-plaza__steps > div > b { position: absolute; top: 0; right: 20%; color: #dce7ea; font-size: 31px; }
.agent-plaza__steps > div > span { position: relative; display: grid; place-items: center; width: 48px; height: 48px; margin: 0 auto; color: #177e91; font-size: 18px; background: #fff; border: 1px solid #dce8eb; border-radius: 15px; box-shadow: 0 7px 17px rgba(33,70,83,.07); }
.agent-plaza__steps h3 { margin: 12px 0 5px; font-size: 14px; }
.agent-plaza__steps p { margin: 0; color: #7b8e97; font-size: 11px; line-height: 1.6; }
.agent-plaza__steps > i { color: #b8c8ce; }
.agent-plaza__tooltip { padding: 6px 2px; min-width: 180px; }
.agent-plaza__tooltip-title { font-size: 13px; font-weight: 700; color: #a8edf0; margin-bottom: 8px; padding-bottom: 6px; border-bottom: 1px solid rgba(255,255,255,0.15); }
.agent-plaza__tooltip-item { font-size: 13px; color: #fff; line-height: 2; }
.agent-plaza__tooltip-list { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 4px; }
.agent-plaza__tooltip-tag { padding: 3px 8px; font-size: 12px; background: rgba(168, 237, 240, 0.15); border: 1px solid rgba(168, 237, 240, 0.25); color: #a8edf0; border-radius: 4px; }
.agent-plaza--candidate { padding-top: 24px; }
.agent-plaza--candidate .agent-plaza__hero { min-height: 176px; padding: 28px 34px; border-radius: 18px; box-shadow: 0 12px 30px rgba(19, 74, 88, .16); }
.agent-plaza--candidate .agent-plaza__hero h1 { max-width: 590px; margin: 10px 0 7px; font-size: clamp(30px, 3.4vw, 40px); letter-spacing: -1px; }
.agent-plaza--candidate .agent-plaza__hero p { max-width: 620px; line-height: 1.65; }
.agent-plaza--candidate .agent-plaza__stats div { min-width: 92px; padding: 15px 16px; }
.agent-plaza--candidate .agent-plaza__heading { margin: 22px 2px 14px; }
.agent-plaza--candidate .agent-plaza__heading h2 { font-size: 22px; }
.agent-plaza--candidate .agent-plaza__grid { grid-template-columns: minmax(0, 1fr); min-height: 0; }
.agent-plaza--candidate .agent-card { min-height: 220px; padding: 24px; border-radius: 16px; box-shadow: 0 8px 22px rgba(34, 61, 76, .06); }
.agent-plaza--candidate .agent-card::after { position: absolute; right: -56px; bottom: -70px; width: 220px; height: 160px; content: ""; background: var(--soft); border-radius: 50%; }
.agent-plaza--candidate .agent-card > * { position: relative; z-index: 1; }
.agent-plaza--candidate .agent-card__role { margin-top: 16px; }
.agent-plaza--candidate .agent-card h3 { font-size: 24px; }
.agent-plaza--candidate .agent-card > p { min-height: 0; max-width: 760px; font-size: 14px; line-height: 1.7; }
.agent-plaza--candidate .agent-card__tools { margin: 14px 0; }
.agent-plaza--candidate .agent-card__foot a { padding: 10px 16px; border-radius: 9px; }
.agent-plaza--candidate .agent-plaza__how { margin-top: 22px; padding: 22px 24px; background: #fff; border-radius: 16px; box-shadow: 0 8px 22px rgba(34, 61, 76, .05); }
.agent-plaza--candidate .agent-plaza__steps { margin-top: 20px; }
@media (min-width: 961px) {
  .agent-plaza:not(.agent-plaza--candidate) { padding-top: 20px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-plaza__hero { box-sizing: border-box; min-height: 190px; padding: 26px 46px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-plaza__heading { margin: 28px 2px 14px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card { min-height: 292px; padding: 22px 25px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card__role { margin-top: 16px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card h3 { margin: 8px 0 6px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card > p { min-height: 40px; line-height: 1.65; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card__tools { margin: 12px 0; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-card__foot { padding-top: 12px; }
  .agent-plaza:not(.agent-plaza--candidate) .agent-plaza__how { margin-top: 30px; }
}
@media (max-width: 960px) { .agent-plaza__hero { align-items: flex-start; flex-direction: column; } .agent-plaza__stats { width: 100%; } .agent-plaza__stats div { flex: 1; } .agent-plaza__steps { display: grid; grid-template-columns: repeat(2, 1fr); } .agent-plaza__steps > i { display: none; } }
@media (max-width: 680px) { .agent-plaza { width: min(100% - 28px, 1280px); padding: 16px 0 40px; } .agent-plaza__hero { min-height: 0; padding: 30px 22px; border-radius: 19px; } .agent-plaza__stats { display: none; } .agent-plaza__heading { align-items: flex-start; flex-direction: column; } .agent-plaza__grid { grid-template-columns: 1fr; } .agent-card { min-height: 0; padding: 21px; } .agent-plaza__how { padding: 24px 15px; } .agent-plaza__steps { grid-template-columns: 1fr; } }
</style>
