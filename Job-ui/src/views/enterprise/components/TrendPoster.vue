<template>
  <div class="trend-poster">
    <header class="trend-poster__header">
      <div class="tp-brand">
        <span class="tp-brand__mark">◈</span>岗位与能力图谱平台<em>TREND INSIGHT BRIEF</em>
      </div>
      <h1>{{ topic || "趋势研究简报" }}</h1>
      <div class="tp-meta">
        <span>{{ industry }}</span><span>{{ horizon }}</span
        ><span>生成于 {{ generatedAt || "--" }}</span>
      </div>
      <div class="tp-stamp" :class="confidenceClass">
        <span>结论置信度</span><strong>{{ result.confidence || "待评估" }}</strong
        ><small>基于当前样本</small>
      </div>
    </header>

    <div class="trend-poster__body">
      <section class="tp-block">
        <span class="tp-kicker">研究摘要 · SUMMARY</span>
        <div class="tp-summary">
          {{ result.summary || "暂无摘要" }}
          <div class="tp-stats">
            <b>{{ result.signalCount || 0 }} 条资讯信号</b
            ><b>{{ opportunityJobs.length }} 个机会岗位</b
            ><b>{{ hotSkillsAll.length }} 个重点技能</b
            ><b>{{ evidence.length }} 条证据</b>
          </div>
        </div>
      </section>

      <section v-if="keyFindings.length" class="tp-block">
        <span class="tp-kicker">关键发现 · KEY FINDINGS</span>
        <ol class="tp-findings">
          <li v-for="(finding, index) in keyFindings" :key="finding.title || index">
            <b>0{{ index + 1 }}</b>
            <div>
              <h3>{{ finding.title }}</h3>
              <p>{{ finding.insight }}</p>
              <p v-if="finding.impact" class="tp-findings__impact">
                → {{ finding.impact }}
              </p>
            </div>
            <span class="tp-conf">{{ confLabel(finding.confidence) }}</span>
          </li>
        </ol>
      </section>

      <section
        v-if="hotSkills.length || risks.length"
        class="tp-block tp-two-col"
      >
        <div v-if="hotSkills.length">
          <span class="tp-kicker">热点技能 · HOT SKILLS</span>
          <div class="tp-tags">
            <b
              v-for="(skill, index) in hotSkills"
              :key="skill"
              :class="{ hot: index < 3 }"
              >{{ skill }}</b
            >
          </div>
        </div>
        <div v-if="risks.length">
          <span class="tp-kicker">研究风险 · RISKS</span>
          <ul class="tp-risks">
            <li v-for="risk in risks" :key="risk">
              <i>!</i><span>{{ risk }}</span>
            </li>
          </ul>
        </div>
      </section>

      <section v-if="opportunityJobs.length" class="tp-block">
        <span class="tp-kicker">机会岗位 · OPPORTUNITIES</span>
        <div class="tp-jobs-grid">
          <article v-for="job in opportunityJobs" :key="job.name">
            <div>
              <strong>{{ job.name }}</strong
              ><span>热度 {{ job.heatGrowth || "--" }}</span>
            </div>
            <p v-if="job.industry" class="tp-jobs-grid__industry">
              {{ job.industry }}
            </p>
            <p v-if="job.reason" class="tp-jobs-grid__reason">{{ job.reason }}</p>
            <div v-if="jobSkills(job).length" class="tp-jobs-grid__skills">
              <b v-for="skill in jobSkills(job)" :key="skill">{{ skill }}</b>
            </div>
          </article>
        </div>
      </section>

      <section
        v-if="actionPlan.length || evidenceList.length"
        class="tp-block tp-two-col"
      >
        <div v-if="actionPlan.length">
          <span class="tp-kicker">建议行动 · ACTION PLAN</span>
          <ol class="tp-actions">
            <li v-for="(action, index) in actionPlan" :key="action">
              <b>{{ index + 1 }}</b><span>{{ action }}</span>
            </li>
          </ol>
        </div>
        <div v-if="evidenceList.length">
          <span class="tp-kicker">证据索引 · EVIDENCE</span>
          <ul class="tp-evidence">
            <li v-for="item in evidenceList" :key="item.title">
              <b>{{ item.title || "未命名资讯" }}</b>
              <p>
                {{ item.source || "资讯采集" }} ·
                {{ item.publishedAt || "时间待补充" }}
              </p>
            </li>
          </ul>
        </div>
      </section>
    </div>

    <footer class="trend-poster__footer">
      <div>
        <b>趋势洞察研究 Agent 生成</b>
        <p>每项事实结论尽量保留来源证据</p>
      </div>
      <span>岗位与能力图谱平台</span>
    </footer>
  </div>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  result: { type: Object, default: () => ({}) },
  topic: { type: String, default: "" },
  industry: { type: String, default: "全部行业" },
  horizon: { type: String, default: "近3个月" },
  generatedAt: { type: String, default: "" },
});

// 海报数据与页面完全一致，不做截断，避免“比页面少一条”。
const keyFindings = computed(() => props.result.keyFindings || []);
const hotSkillsAll = computed(() => props.result.hotSkills || []);
const hotSkills = computed(() => hotSkillsAll.value);
const risks = computed(() => props.result.risks || []);
const opportunityJobs = computed(() => props.result.opportunityJobs || []);
const actionPlan = computed(() => props.result.actionPlan || []);
const evidence = computed(() => props.result.evidence || []);
const evidenceList = computed(() => evidence.value);

function jobSkills(job) {
  return (job.skills || []).slice(0, 4);
}
const confidenceClass = computed(() => {
  const value = props.result.confidence;
  return value === "高" ? "high" : value === "低" ? "low" : "medium";
});

function confLabel(value) {
  if (value === null || value === undefined || String(value).trim() === "")
    return "";
  const text = String(value).trim();
  if (/^\d+(\.\d+)?$/.test(text)) {
    const num = parseFloat(text);
    return `${num <= 1 ? Math.round(num * 100) : Math.round(num)}%`;
  }
  return `${text}置信`;
}
</script>

<style scoped>
.trend-poster {
  width: 750px;
  margin: 0 auto;
  overflow: hidden;
  font-family: "PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial,
    sans-serif;
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 24px 60px rgba(70, 55, 110, 0.18);
}
/* 头部 */
.trend-poster__header {
  position: relative;
  padding: 40px 46px 34px;
  color: #fff;
  background: linear-gradient(135deg, #4e3f78, #7562a3 58%, #9b87c6);
}
.trend-poster__header::after {
  position: absolute;
  right: -60px;
  top: -80px;
  width: 260px;
  height: 260px;
  border: 26px solid rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  content: "";
}
.tp-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 1px;
  opacity: 0.92;
}
.tp-brand em {
  margin-left: auto;
  font-style: normal;
  font-size: 10px;
  letter-spacing: 2.4px;
  opacity: 0.75;
}
.tp-brand__mark {
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  font-size: 13px;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 8px;
}
.trend-poster__header h1 {
  max-width: 520px;
  margin: 20px 0 14px;
  font-size: 30px;
  line-height: 1.35;
}
.tp-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tp-meta span {
  padding: 5px 11px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 999px;
}
.tp-stamp {
  position: absolute;
  right: 42px;
  bottom: 34px;
  width: 108px;
  padding: 13px 10px;
  text-align: center;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 14px;
  box-shadow: 0 8px 20px rgba(40, 28, 74, 0.25);
}
.tp-stamp span {
  display: block;
  color: #8a819c;
  font-size: 9px;
}
.tp-stamp strong {
  display: block;
  margin: 4px 0;
  color: #b17c2e;
  font-size: 26px;
}
.tp-stamp.high strong {
  color: #2e9871;
}
.tp-stamp.low strong {
  color: #cc6262;
}
.tp-stamp small {
  display: block;
  color: #a39cac;
  font-size: 8px;
}
/* 内容区 */
.trend-poster__body {
  padding: 30px 46px 8px;
}
.tp-kicker {
  display: inline-block;
  margin-bottom: 12px;
  color: #7562a3;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.8px;
}
.tp-block {
  margin-bottom: 26px;
}
.tp-summary {
  padding: 18px 20px;
  color: #4c4362;
  font-size: 13px;
  line-height: 1.8;
  background: #f7f4fc;
  border: 1px solid #e6def2;
  border-radius: 14px;
}
.tp-stats {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
.tp-stats b {
  flex: 1;
  padding: 8px 6px;
  color: #675981;
  font-size: 11px;
  text-align: center;
  background: #fff;
  border: 1px solid #e4dfee;
  border-radius: 9px;
}
.tp-findings {
  margin: 0;
  padding: 0;
  list-style: none;
}
.tp-findings li {
  display: flex;
  align-items: flex-start;
  gap: 13px;
  padding: 14px 16px;
  background: #faf9fd;
  border: 1px solid #e8e3f1;
  border-radius: 13px;
}
.tp-findings li + li {
  margin-top: 10px;
}
.tp-findings b {
  flex: 0 0 auto;
  color: #d4cede;
  font-size: 20px;
  font-weight: 800;
}
.tp-findings h3 {
  margin: 0 0 5px;
  color: #37304a;
  font-size: 14px;
}
.tp-findings p {
  margin: 0;
  color: #6d6480;
  font-size: 11.5px;
  line-height: 1.7;
}
.tp-findings__impact {
  margin-top: 6px;
  color: #755f99;
}
.tp-conf {
  flex: 0 0 auto;
  margin-left: auto;
  padding: 4px 8px;
  color: #278664;
  font-size: 10px;
  font-weight: 800;
  background: #e8f6f0;
  border-radius: 6px;
}
.tp-two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 22px;
}
.tp-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tp-tags b {
  padding: 6px 11px;
  color: #71618d;
  font-size: 11px;
  background: #f1eef6;
  border-radius: 999px;
}
.tp-tags b.hot {
  color: #fff;
  background: linear-gradient(135deg, #7562a3, #9b87c6);
}
.tp-risks {
  margin: 0;
  padding: 0;
  list-style: none;
}
.tp-risks li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px;
  color: #776d61;
  font-size: 10.5px;
  line-height: 1.6;
  background: #fff9f1;
  border: 1px solid #f3e7d5;
  border-radius: 8px;
}
.tp-risks li + li {
  margin-top: 8px;
}
.tp-risks i {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 16px;
  height: 16px;
  margin-top: 1px;
  color: #fff;
  font-style: normal;
  font-size: 9px;
  font-weight: 800;
  background: #cf8d39;
  border-radius: 50%;
}
.tp-jobs-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.tp-jobs-grid article {
  padding: 12px;
  background: #faf9fd;
  border: 1px solid #e8e3f1;
  border-radius: 12px;
}
.tp-jobs-grid article > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.tp-jobs-grid strong {
  color: #37304a;
  font-size: 12px;
}
.tp-jobs-grid article > div > span {
  color: #7562a3;
  font-size: 10px;
  font-weight: 800;
  white-space: nowrap;
}
.tp-jobs-grid__industry {
  margin: 4px 0 0;
  color: #948ba0;
  font-size: 9.5px;
}
.tp-jobs-grid__reason {
  margin: 8px 0 0;
  color: #6d7c87;
  font-size: 10px;
  line-height: 1.6;
}
.tp-jobs-grid__skills {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 8px;
}
.tp-jobs-grid__skills b {
  padding: 3px 6px;
  color: #71618d;
  font-size: 8.5px;
  background: #f1eef6;
  border-radius: 4px;
}
.tp-actions {
  margin: 0;
  padding: 0;
  list-style: none;
}
.tp-actions li {
  display: flex;
  align-items: flex-start;
  gap: 9px;
}
.tp-actions li + li {
  margin-top: 8px;
}
.tp-actions b {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 20px;
  height: 20px;
  color: #fff;
  font-size: 9px;
  background: #439276;
  border-radius: 6px;
}
.tp-actions span {
  color: #5d736d;
  font-size: 10.5px;
  line-height: 1.6;
}
.tp-evidence {
  margin: 0;
  padding: 0;
  list-style: none;
}
.tp-evidence li {
  padding: 9px 10px;
  background: #f8fafb;
  border: 1px solid #e5eaed;
  border-radius: 9px;
}
.tp-evidence li + li {
  margin-top: 7px;
}
.tp-evidence b {
  display: block;
  color: #536874;
  font-size: 10.5px;
}
.tp-evidence p {
  margin: 3px 0 0;
  color: #98a3a9;
  font-size: 9px;
}
/* 页脚 */
.trend-poster__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 46px;
  background: #37304a;
  color: #cfc7e2;
}
.trend-poster__footer b {
  display: block;
  color: #fff;
  font-size: 12px;
}
.trend-poster__footer p {
  margin-top: 3px;
  font-size: 10px;
}
.trend-poster__footer span {
  font-size: 10px;
  letter-spacing: 1px;
}
</style>
