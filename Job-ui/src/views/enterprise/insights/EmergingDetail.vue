<template>
  <div v-if="job" class="emerging-detail-inner">
    <!-- 详情头部 Hero（渐变 + 发光） -->
    <div class="detail-hero">
      <div class="detail-hero__glows" aria-hidden="true">
        <span class="detail-hero__glow detail-hero__glow--a"></span>
        <span class="detail-hero__glow detail-hero__glow--b"></span>
      </div>
      <div class="detail-hero__inner">
        <div class="detail-hero__main">
          <span class="detail-hero__eyebrow">
            <el-icon><TrendCharts /></el-icon> 新兴岗位 · {{ job.industry }}
          </span>
          <h2 class="detail-hero__title">{{ job.name }}</h2>
          <div class="detail-hero__tags">
            <span class="heat-pill"><el-icon><TopRight /></el-icon> 需求增长 +{{ job.heatGrowth }}%</span>
            <span class="conf-pill">识别可信度 {{ job.confidence }}%</span>
          </div>
        </div>
        <el-button type="primary" size="large" class="detail-hero__btn" @click="$emit('adopt', job)">
          <el-icon><Plus /></el-icon> 采用为企业岗位
        </el-button>
      </div>
    </div>

    <div ref="detailScrollRef" class="detail-scroll">
      <section class="detail-section">
        <h3 class="detail-section__heading"><el-icon><Document /></el-icon>岗位详情</h3>
        <div class="detail-block ent-card">
          <h4 class="detail-block__title">
            <span class="detail-block__dot" style="background: linear-gradient(135deg, #409eff, #13c2c2);"></span>
            岗位说明
          </h4>
          <div class="job-description-lines">
            <p
              v-for="(line, index) in scenarioLines"
              :key="`${job.id || 'scenario'}-${index}`"
              class="job-description-line"
              :class="{ 'job-description-line--heading': isScenarioHeading(line) }"
            >
              {{ line }}
            </p>
          </div>
        </div>
        <div v-if="job.source || job.updatedAt" class="detail-block ent-card detail-src">
          <el-icon color="#409eff"><Link /></el-icon>
          <span>
            数据来源：{{ job.source || "市场监测" }}
            <template v-if="job.updatedAt"> · 更新于 {{ job.updatedAt }}</template>
          </span>
        </div>
      </section>

      <section
        v-if="job.responsibilities?.length || job.requiredSkills?.length || job.preferredSkills?.length"
        class="detail-section"
      >
        <h3 class="detail-section__heading"><el-icon><Medal /></el-icon>能力标准</h3>
        <div v-if="responsibilityItems.length" class="detail-block ent-card">
          <h4 class="detail-block__title">
            <span class="detail-block__dot" style="background: linear-gradient(135deg, #6366f1, #409eff);"></span>
            核心职责
          </h4>
          <ul class="responsibility-list">
            <li v-for="(item, index) in responsibilityItems" :key="`${job.id || 'responsibility'}-${index}`">
              <span class="responsibility-index">{{ String(index + 1).padStart(2, "0") }}</span>
              <div class="responsibility-content">
                <span v-if="item.keyword" class="responsibility-keyword">{{ item.keyword }}</span>
                <span class="responsibility-sentence">{{ item.sentence }}</span>
              </div>
            </li>
          </ul>
        </div>
        <div v-if="job.requiredSkills?.length" class="detail-block ent-card">
          <h4 class="detail-block__title">
            <span class="detail-block__dot" style="background: linear-gradient(135deg, #409eff, #13c2c2);"></span>
            必备技能
          </h4>
          <div class="scene-tags">
            <span v-for="s in job.requiredSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
          </div>
        </div>
        <div v-if="job.preferredSkills?.length" class="detail-block ent-card">
          <h4 class="detail-block__title">
            <span class="detail-block__dot" style="background: linear-gradient(135deg, #13c2c2, #67c23a);"></span>
            加分技能
          </h4>
          <div class="scene-tags">
            <span v-for="s in job.preferredSkills" :key="s" class="ent-tag">{{ s }}</span>
          </div>
        </div>
      </section>

      <section ref="candidateSectionRef" v-loading="candidateLoading" class="detail-section">
        <h3 class="detail-section__heading"><el-icon><User /></el-icon>候选人</h3>
        <p class="cand-hint">
          <el-icon color="#13c2c2"><Promotion /></el-icon>
          按综合匹配分排名，点击候选人查看人岗匹配诊断
        </p>
        <div class="cand-mini-list">
          <div
            v-for="(c, i) in rankedCandidates"
            :key="c.id"
            class="cand-mini ent-card"
            @click="goCandidate(c)"
          >
            <span class="cand-mini__rank" :class="rankClass(i)">{{ i + 1 }}</span>
            <div class="cand-mini__info">
              <div class="cand-mini__top">
                <strong class="cand-mini__name">{{ c.name }}</strong>
                <span class="ent-tag" :class="stageTag(c.stage)">{{ stageText(c.stage) }}</span>
              </div>
              <p class="cand-mini__job">应聘：{{ c.applyJob }}</p>
            </div>
            <div class="cand-mini__score">
              <span class="cand-mini__num" :style="{ color: matchColor(c.matchScore) }">{{ c.matchScore }}</span>
              <small>匹配分</small>
            </div>
            <el-icon class="cand-mini__go"><ArrowRight /></el-icon>
          </div>
          <el-empty
            v-if="candidatesLoaded && !rankedCandidates.length"
            description="暂无与当前岗位匹配的候选人"
          />
        </div>
      </section>

      <section class="detail-section">
        <h3 class="detail-section__heading"><el-icon><Connection /></el-icon>知识图谱</h3>
        <div class="ent-card graph-card">
          <p class="graph-hint">
            <el-icon color="#6366f1"><DataAnalysis /></el-icon>
            岗位与行业、技能标签、招聘企业的关联图谱（可拖拽节点 / 滚轮缩放）
          </p>
          <div v-loading="graphLoading" class="graph-canvas-wrap">
            <div ref="graphRef" class="chart-graph"></div>
          </div>
        </div>
      </section>

      <section class="detail-section">
        <h3 class="detail-section__heading"><el-icon><OfficeBuilding /></el-icon>招聘企业</h3>
        <div class="detail-block ent-card">
          <p class="company-count">
            近 30 天约
            <strong class="company-count__num">{{ job.recruitingCompanies?.count || 0 }}</strong>
            家企业在招此类岗位（样本数据）
          </p>
          <el-table :data="job.recruitingCompanies?.samples || []" size="default" class="company-table" stripe>
            <el-table-column prop="name" label="企业" min-width="140">
              <template #default="{ row }">
                <span class="company-name">
                  <span class="company-dot"></span>{{ row.name }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="city" label="城市" width="90">
              <template #default="{ row }">
                <span class="ent-tag ent-tag--accent">{{ row.city }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="salary" label="薪资范围" width="140">
              <template #default="{ row }">
                <span class="salary-pill">{{ row.salary }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="collectedAt" label="采集日期" width="130" />
          </el-table>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import {
  TopRight,
  Plus,
  Link,
  ArrowRight,
  TrendCharts,
  Promotion,
  DataAnalysis,
  Document,
  Medal,
  User,
  Connection,
  OfficeBuilding,
} from "@element-plus/icons-vue";
import { getEmergingJobGraph } from "@/api/enterprise/insights";
import { getCandidates } from "@/api/enterprise/talent";
import { candidates as mockCandidates, buildEmergingGraph } from "@/mock/enterpriseData";

const props = defineProps({
  job: { type: Object, default: null },
});
defineEmits(["adopt"]);

const normalizeContentText = (value) => {
  const text = Array.isArray(value)
    ? value.map((item) => String(item || "").trim()).filter(Boolean).join("\n")
    : String(value || "");

  return text
    .replace(/\\r\\n|\\n|\\r/g, "\n")
    .replace(/\r\n?/g, "\n")
    .replace(/\[([^\]]+)]\([^\s)]+\)/g, "$1")
    .replace(/\\([\\`*_[\]{}()#+\-.!>])/g, "$1")
    .replace(/(^|\n)\s{0,3}#{1,6}\s*/g, "$1")
    .replace(/\*{1,3}([^*\n]+)\*{1,3}/g, "$1")
    .replace(/_{1,3}([^_\n]+)_{1,3}/g, "$1")
    .replace(/`{1,3}([^`\n]+)`{1,3}/g, "$1")
    .replace(/(^|\n)\s*(?:[-+*•·]\s*)+/g, "$1")
    .replace(/\\/g, "")
    .replace(/[\*_`#~]+/g, "")
    .replace(/[�\u200B-\u200D\uFEFF]/g, "")
    .replace(/\u3000/g, " ")
    .replace(/[ \t]+/g, " ")
    .replace(/\n{2,}/g, "\n")
    .trim();
};

const stripTrailingMetadata = (value) => {
  const boundary = value.search(/(?:其他信息|行业要求|公司简介\s*[-—]*\s*公司简介|公司简介|公司介绍|关于我们)[：:]?/u);
  return boundary >= 0 ? value.slice(0, boundary).trim() : value;
};

const isDecorationOnly = (value) => /^[\[\]【】（）(){}<>《》「」『』"'“”‘’、,，:：;；.．·•\-—–]+$/u.test(value);
const isEmptyNumberedLine = (value) => /^(?:(?:[1-9]|1\d|20)[、.．]|[一二三四五六七八九十]+、)$/u.test(value);
const listMarkerPattern = /^(?:(?:[1-9]|[1-9]\d)[、.．)）]|[（(](?:[1-9]|[1-9]\d)[)）]|[一二三四五六七八九十]+、)\s*/u;

const splitNumberedContent = (value) => value
  .replace(
    /(^|[\s。；;！？!?])((?:(?:[1-9]|1\d|20)[、．]|(?:[1-9]|1\d|20)\.(?!\d)|[一二三四五六七八九十]+、)\s*)/gu,
    (_, boundary, marker) => `${boundary.trim()}\n${marker}`,
  )
  .split(/\n+/)
  .map((line) => line.replace(/\s+/g, " ").trim())
  .filter((line) => line && !isDecorationOnly(line) && !isEmptyNumberedLine(line));

const splitTextLines = (value) => {
  let normalized = stripTrailingMetadata(normalizeContentText(value))
    .replace(/^岗位说明[：:]\s*/u, "")
    .replace(/\s*[●○◆◇■□▪▫▶►•]\s*/gu, "\n")
    .trim();

  if (!normalized) return [];

  normalized = normalized.replace(
    /[\[【]?\s*(工作职责|岗位职责|核心职责|职责描述|工作内容|岗位描述|职位描述|任职要求|岗位要求|职位要求|工作要求|招聘要求|任职资格|能力要求|优先条件\s*[（(]?加分项[）)]?|加分项)\s*[\]】]?[：:]?/gu,
    "\n$1\n",
  );
  return splitNumberedContent(normalized).flatMap((line) => {
    const cleaned = line.replace(listMarkerPattern, "").trim();
    if (!cleaned || isDecorationOnly(cleaned)) return [];
    if (isScenarioHeading(cleaned)) return [cleaned];

    // Unnumbered paragraphs are divided by sentence boundaries so every JD is consistently point-based.
    return (cleaned.match(/[^。！？!?；;]+[。！？!?；;]?/gu) || [cleaned])
      .map((item) => item.trim())
      .filter((item) => item && !isDecorationOnly(item));
  });
};

const isScenarioHeading = (line) => /^(?:工作职责|岗位职责|核心职责|职责描述|工作内容|岗位描述|职位描述|任职要求|岗位要求|职位要求|工作要求|招聘要求|任职资格|能力要求|优先条件\s*[（(]?加分项[）)]?|加分项)$/u.test(line);

const scenarioLines = computed(() => {
  const source = props.job?.jobDescription || props.job?.scenario || props.job?.responsibilities;
  const lines = splitTextLines(source);
  if (lines.length) return lines;
  return ["该岗位的详细说明正在完善中。"];
});

const responsibilityItems = computed(() => {
  const source = props.job?.responsibilities;
  if (!source) return [];

  const sourceLines = (Array.isArray(source) ? source : [source])
    .map((item) => normalizeContentText(item))
    .filter(Boolean);
  const sourceText = sourceLines.join("\n");
  let normalized = stripTrailingMetadata(sourceText);
  const metadataStripped = normalized.length < sourceText.length;

  if (!normalized) return [];

  const responsibilityHeading = normalized.match(/[\[【]?\s*(?:工作职责|岗位职责|核心职责|职责描述)\s*[\]】]?[：:]?/u);
  if (responsibilityHeading) {
    normalized = normalized.slice(responsibilityHeading.index + responsibilityHeading[0].length).trim();
  }

  const stopAt = normalized.search(/[\[【]?\s*(?:任职要求|岗位要求|职位要求|任职资格|能力要求|优先条件\s*[（(]?加分项[）)]?|加分项)\s*[\]】]?[：:]?/u);
  if (stopAt >= 0) normalized = normalized.slice(0, stopAt).trim();

  const numberedLines = splitNumberedContent(normalized);
  const lines = numberedLines.length > 1 || responsibilityHeading || stopAt >= 0 || metadataStripped
    ? numberedLines
    : sourceLines;

  return lines.map((line) => {
    const cleaned = line
      .replace(/^(工作职责|核心职责|职责描述)[：:]\s*/u, "")
      .replace(/^(?:(?:[1-9]|1\d|20)[、.．]|[一二三四五六七八九十]+、)\s*/u, "")
      .trim();
    const matched = cleaned.match(/^([^：:]{2,24})[：:]\s*(.+)$/u);

    return matched
      ? { keyword: matched[1].trim(), sentence: matched[2].trim() }
      : { keyword: "", sentence: cleaned };
  }).filter((item) => item.sentence && !isDecorationOnly(item.sentence));
});

const router = useRouter();
const detailScrollRef = ref(null);
const candidateSectionRef = ref(null);
const graphRef = ref(null);
const graphLoading = ref(false);
const candidateLoading = ref(false);
const candidatesLoaded = ref(false);
let graphChart = null;
let graphObserver = null;
let graphResizeObserver = null;
let candidateObserver = null;
let graphRenderVersion = 0;
let renderedGraphJobId = null;
let graphVisible = false;

// 仅展示投递当前岗位的候选人，避免把其他岗位的人才混入推荐。
const candidates = ref([]);
const rankedCandidates = computed(() => {
  const jobId = String(props.job?.id || "");
  const jobName = String(props.job?.name || "")
    .replace(/\s+/g, "")
    .toLowerCase();
  return candidates.value
    .filter((candidate) => {
      if (jobId && String(candidate.applyJobId || "") === jobId) return true;
      const applyJob = String(candidate.applyJob || "")
        .replace(/\s+/g, "")
        .toLowerCase();
      return Boolean(
        jobName && applyJob && (applyJob === jobName || applyJob.includes(jobName)),
      );
    })
    .sort((a, b) => b.matchScore - a.matchScore);
});
const rankClass = (i) => (i === 0 ? "rank-1" : i === 1 ? "rank-2" : i === 2 ? "rank-3" : "");
const matchColor = (v) => (v >= 85 ? "#67c23a" : v >= 70 ? "#409eff" : v >= 60 ? "#e6a23c" : "#f56c6c");
const stageText = (s) => ({ screening: "待筛选", interview: "面试中", candidate: "备选", rejected: "淘汰" }[s] || s);
const stageTag = (s) => ({ screening: "ent-tag--warning", interview: "ent-tag--primary", candidate: "ent-tag--accent", rejected: "ent-tag--danger" }[s] || "");

// 点击候选人：跳转至人才管理右侧诊断详情
const goCandidate = (c) => {
  router.push(`/enterprise/talent/${c.id}`);
};

const renderGraph = async () => {
  if (!graphRef.value || !props.job) return;
  const jobId = props.job.id;
  if (graphChart && renderedGraphJobId === jobId) {
    graphChart.resize();
    return;
  }
  const renderVersion = ++graphRenderVersion;
  graphLoading.value = true;
  let data;
  try {
    data = await getEmergingJobGraph(props.job);
  } catch (err) {
    console.warn("知识图谱 API 加载失败，使用本地构建:", err);
    data = JSON.parse(JSON.stringify(buildEmergingGraph(props.job)));
  }
  if (renderVersion !== graphRenderVersion || props.job?.id !== jobId) return;
  if (!data || !data.categories || !data.nodes) {
    graphLoading.value = false;
    return;
  }
  const dom = graphRef.value;
  if (!dom) { graphLoading.value = false; return; }
  // 等一帧确保 DOM 布局完成
  await new Promise(resolve => requestAnimationFrame(resolve));
  if (!dom.clientWidth || !dom.clientHeight) {
    graphLoading.value = false;
    return;
  }
  if (graphChart) graphChart.dispose();
  graphChart = echarts.init(dom);
  graphChart.setOption({
    tooltip: {},
    legend: [{ data: data.categories.map((c) => c.name), bottom: 0 }],
    series: [{
      type: "graph",
      layout: "force",
      roam: true,
      draggable: true,
      label: { show: true, position: "right", fontSize: 12 },
      force: { repulsion: 180, edgeLength: [60, 140] },
      categories: data.categories,
      data: data.nodes,
      links: data.links,
      lineStyle: { color: "#c0c4cc", curveness: 0.1 },
      emphasis: { focus: "adjacency", lineStyle: { width: 3 } },
    }],
  });
  renderedGraphJobId = jobId;
  graphLoading.value = false;
  requestAnimationFrame(() => graphChart?.resize());
};

const observeGraph = () => {
  if (!graphRef.value) return;
  graphObserver = new IntersectionObserver(
    ([entry]) => {
      graphVisible = entry.isIntersecting;
      if (graphVisible) renderGraph();
    },
    { root: detailScrollRef.value, rootMargin: "120px 0px" }
  );
  graphObserver.observe(graphRef.value);

  graphResizeObserver = new ResizeObserver(() => graphChart?.resize());
  graphResizeObserver.observe(graphRef.value);
};

const loadCandidates = async () => {
  if (candidateLoading.value || candidatesLoaded.value) return;
  candidateLoading.value = true;
  try {
    candidates.value = await getCandidates();
  } catch (err) {
    console.warn("候选人列表加载失败，使用 mock 数据:", err);
    candidates.value = JSON.parse(JSON.stringify(mockCandidates));
  } finally {
    candidateLoading.value = false;
    candidatesLoaded.value = true;
  }
};

const observeCandidates = () => {
  if (!candidateSectionRef.value) return;
  if (!("IntersectionObserver" in window)) {
    void loadCandidates();
    return;
  }
  candidateObserver = new IntersectionObserver(
    ([entry]) => {
      if (!entry.isIntersecting) return;
      candidateObserver?.disconnect();
      void loadCandidates();
    },
    { root: detailScrollRef.value, rootMargin: "160px 0px" },
  );
  candidateObserver.observe(candidateSectionRef.value);
};

const resize = () => graphChart && graphChart.resize();
defineExpose({ resize });

// 切换岗位时回到详情顶部并重绘图谱
watch(
  () => props.job && props.job.id,
  () => {
    graphRenderVersion += 1;
    graphVisible = false;
    graphLoading.value = false;
    renderedGraphJobId = null;
    if (graphChart) {
      graphChart.dispose();
      graphChart = null;
    }
    nextTick(() => {
      detailScrollRef.value?.scrollTo({ top: 0 });
    });
  }
);

onMounted(() => {
  nextTick(() => {
    observeGraph();
    observeCandidates();
  });
});

onBeforeUnmount(() => {
  graphRenderVersion += 1;
  graphObserver?.disconnect();
  graphResizeObserver?.disconnect();
  candidateObserver?.disconnect();
  if (graphChart) graphChart.dispose();
});
</script>

<style scoped lang="scss">
.emerging-detail-inner {
  display: flex;
  flex-direction: column;
  gap: 24px;
  height: 100%;
  min-height: 0;
}

/* ===== 1. 详情 Hero 头部（浅蓝薄荷果冻色） ===== */
.detail-hero {
  position: relative;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 16px;
  color: #193b49;
  background:
    radial-gradient(circle at 83% 0%, rgba(127, 211, 237, 0.38), transparent 34%),
    radial-gradient(circle at 58% 125%, rgba(135, 225, 182, 0.34), transparent 38%),
    linear-gradient(120deg, #f5fbff 0%, #eefafa 52%, #f4fcf7 100%);
  border: 1px solid #d8ede9;
  box-shadow: 0 8px 24px rgba(43, 122, 130, 0.09);
}
.detail-hero__glows { position: absolute; inset: 0; pointer-events: none; }
.detail-hero__glow { position: absolute; border-radius: 50%; filter: blur(70px); opacity: 0.48; }
.detail-hero__glow--a { width: 300px; height: 300px; background: #a7dcf2; top: -80px; right: 8%; }
.detail-hero__glow--b { width: 260px; height: 260px; background: #b9ead0; bottom: -100px; left: 12%; opacity: 0.34; }
.detail-hero__inner {
  position: relative;
  padding: 18px 24px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  flex-wrap: wrap;
}
.detail-hero__main { flex: 1; min-width: 0; max-width: 720px; }
.detail-hero__eyebrow {
  display: inline-flex; align-items: center; gap: 6px;
  font-size: 12px; letter-spacing: 1px;
  padding: 3px 10px; border-radius: 999px;
  color: #2f858b; background: rgba(231, 248, 245, 0.9);
  border: 1px solid #bfe6df;
  margin-bottom: 8px;
}
.detail-hero__title {
  margin: 0;
  font-size: 24px;
  line-height: 1.25;
  font-weight: 800;
}
.detail-hero__tags { display: flex; flex-wrap: wrap; gap: 8px; margin: 10px 0 8px; }
.heat-pill {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 5px 12px; border-radius: 999px;
  font-size: 13px; font-weight: 600;
  background: rgba(255, 243, 235, 0.92);
  color: #ce7258;
  border: 1px solid #f4d1c4;
}
.conf-pill {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 5px 12px; border-radius: 999px;
  font-size: 13px; font-weight: 600;
  background: rgba(232, 248, 241, 0.94);
  color: #319273;
  border: 1px solid #c2e8d5;
}
.detail-hero__btn {
  height: 40px;
  padding: 0 16px;
  border-radius: 8px;
  font-weight: 600;
  background: linear-gradient(135deg, #50a8df, #35c3ae);
  border: none;
  box-shadow: 0 8px 20px rgba(52, 179, 177, 0.24);
  transition: transform 0.2s, box-shadow 0.2s;
}
.detail-hero__btn:hover { transform: translateY(-2px); box-shadow: 0 12px 26px rgba(52, 179, 177, 0.34); }

.detail-scroll {
  flex: 1;
  min-height: 0;
  overflow-x: hidden;
  overflow-y: auto;
  overscroll-behavior: contain;
  padding: 0 6px 2px 0;
  scrollbar-width: thin;
  scrollbar-color: #b8c9d8 transparent;
}
.detail-scroll::-webkit-scrollbar { width: 6px; }
.detail-scroll::-webkit-scrollbar-thumb {
  border-radius: 3px;
  background: #b8c9d8;
}
.detail-scroll::-webkit-scrollbar-track { background: transparent; }

.detail-section {
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid #e8eef3;
}
.detail-section:last-child {
  margin-bottom: 0;
  border-bottom: none;
}
.detail-section__heading {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 14px;
  color: #334155;
  font-size: 17px;
  font-weight: 700;
}
.detail-section__heading .el-icon {
  color: #409eff;
  font-size: 19px;
}

/* ===== 2. 通用内容块卡片 ===== */
.detail-block {
  margin: 0 0 16px;
  padding: 20px 22px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.03);
  transition: transform 0.22s, box-shadow 0.22s, border-color 0.22s;
}
.detail-block:hover {
  box-shadow: 0 12px 30px rgba(31, 45, 61, 0.08);
}
.detail-block__title {
  margin: 0 0 14px;
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
  display: inline-flex;
  align-items: center;
  gap: 10px;
}
.detail-block__dot {
  flex-shrink: 0;
  width: 10px; height: 10px;
  border-radius: 4px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.15);
}
.detail-block p { margin: 0; color: #475569; line-height: 1.8; font-size: 14px; }
.job-description-lines {
  display: flex;
  flex-direction: column;
  gap: 10px;
  counter-reset: job-description-point;
}
.job-description-line {
  margin: 0;
  color: #475569;
  line-height: 1.9;
  font-size: 14px;
  word-break: break-word;
}
.job-description-line:not(.job-description-line--heading)::before {
  counter-increment: job-description-point;
  content: counter(job-description-point) ".";
  margin-right: 4px;
  color: #64748b;
  font-variant-numeric: tabular-nums;
}
.job-description-line--heading {
  width: fit-content;
  margin-top: 6px;
  padding: 2px 10px;
  color: #087f9b;
  font-size: 13px;
  font-weight: 700;
  line-height: 24px;
  background: #e6f9fb;
  border-radius: 6px;
}
.detail-list {
  margin: 0;
  padding-left: 0;
  list-style: none;
  color: #475569;
  line-height: 1.9;
  font-size: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.detail-list li {
  position: relative;
  padding-left: 22px;
}
.detail-list li::before {
  content: '';
  position: absolute;
  left: 2px; top: 11px;
  width: 10px; height: 2px;
  background: linear-gradient(90deg, #409eff, #13c2c2);
  border-radius: 2px;
}
.responsibility-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}
.responsibility-list li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 14px;
  background: linear-gradient(135deg, #f8fbff 0%, #f7fcfc 100%);
  border: 1px solid #e6f0f7;
  border-radius: 10px;
}
.responsibility-index {
  flex: 0 0 auto;
  color: #409eff;
  font-size: 12px;
  font-weight: 700;
  line-height: 24px;
  letter-spacing: 0.04em;
}
.responsibility-content {
  display: flex;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 7px 10px;
  min-width: 0;
}
.responsibility-keyword {
  flex: 0 0 auto;
  padding: 2px 9px;
  color: #087f9b;
  font-size: 13px;
  font-weight: 700;
  line-height: 22px;
  background: #e6f9fb;
  border-radius: 6px;
}
.responsibility-sentence {
  flex: 1 1 360px;
  min-width: 0;
  color: #475569;
  font-size: 14px;
  line-height: 26px;
  word-break: break-word;
}
.scene-tags { display: flex; flex-wrap: wrap; gap: 8px; }

.detail-src {
  display: flex; align-items: center; gap: 8px;
  color: #94a3b8; font-size: 13px;
  padding: 14px 18px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
}

/* ===== 3. 候选人列表 ===== */
.cand-hint {
  display: inline-flex; align-items: center; gap: 6px;
  color: #64748b; font-size: 14px; margin: 0 0 14px;
}
.cand-mini-list { display: flex; flex-direction: column; gap: 12px; }
.cand-mini {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 18px;
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  cursor: pointer;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.03);
  transition: transform 0.22s, box-shadow 0.22s, border-color 0.22s, background 0.22s;
}
.cand-mini:hover {
  transform: translateX(3px) translateY(-2px);
  box-shadow: 0 14px 30px rgba(31, 45, 61, 0.1);
  border-color: #bcd6f5;
  background: linear-gradient(135deg, #ffffff 0%, #f6faff 100%);
}
.cand-mini__rank {
  flex-shrink: 0;
  width: 34px; height: 34px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 50%;
  font-size: 14px; font-weight: 800;
  background: linear-gradient(135deg, #eef2f7, #e2e8f0);
  color: #64748b;
  box-shadow: 0 3px 8px rgba(0,0,0,0.06);
}
.cand-mini__rank.rank-1 {
  background: linear-gradient(135deg, #fde68a, #f59e0b);
  color: #78350f;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.25);
}
.cand-mini__rank.rank-2 {
  background: linear-gradient(135deg, #e5e7eb, #9ca3af);
  color: #1f2937;
  box-shadow: 0 4px 12px rgba(156, 163, 175, 0.22);
}
.cand-mini__rank.rank-3 {
  background: linear-gradient(135deg, #fed7aa, #ea580c);
  color: #7c2d12;
  box-shadow: 0 4px 12px rgba(234, 88, 12, 0.22);
}
.cand-mini__info { flex: 1; min-width: 0; }
.cand-mini__top { display: flex; align-items: center; gap: 10px; }
.cand-mini__name { font-size: 16px; color: #1f2d3d; font-weight: 700; }
.cand-mini__job { margin: 5px 0 0; font-size: 13px; color: #64748b; }
.cand-mini__score { text-align: center; flex-shrink: 0; }
.cand-mini__num { font-size: 26px; font-weight: 800; line-height: 1; letter-spacing: -0.5px; }
.cand-mini__score small { display: block; font-size: 11px; color: #94a3b8; margin-top: 3px; letter-spacing: 0.5px; }
.cand-mini__go { color: #94a3b8; flex-shrink: 0; transition: transform 0.2s, color 0.2s; }
.cand-mini:hover .cand-mini__go { color: #409eff; transform: translateX(3px); }

/* ===== 4. 知识图谱 ===== */
.graph-card {
  padding: 20px 22px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.03);
}
.graph-hint {
  display: inline-flex; align-items: center; gap: 6px;
  color: #64748b; font-size: 14px; margin: 0 0 14px;
}
.graph-canvas-wrap { min-height: 360px; }
.chart-graph { height: 360px; width: 100%; }

/* ===== 5. 招聘企业表格 ===== */
.company-count {
  display: inline-flex;
  align-items: center;
  color: #475569;
  font-size: 14px;
  margin: 0 0 16px;
  padding: 10px 14px;
  background: linear-gradient(135deg, #eff6ff 0%, #ecfdf5 100%);
  border-radius: 10px;
}
.company-count__num {
  color: #409eff;
  font-size: 20px;
  font-weight: 800;
  margin: 0 6px;
}
.company-table {
  :deep(.el-table__header th) { background: #f8fafc; color: #64748b; font-weight: 700; }
  :deep(.el-table__row) { transition: background 0.2s; }
  :deep(.el-table__row:hover td) { background: #f6faff !important; }
}
.company-name {
  display: inline-flex; align-items: center; gap: 8px;
  font-weight: 600; color: #1f2d3d;
}
.company-dot {
  width: 10px; height: 10px;
  border-radius: 3px;
  background: linear-gradient(135deg, #409eff, #13c2c2);
  box-shadow: 0 2px 6px rgba(64,158,255,0.25);
}
.salary-pill {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 6px;
  background: linear-gradient(135deg, #fff7ed, #ecfeff);
  color: #c2410c;
  font-weight: 600;
  font-size: 13px;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .emerging-detail-inner { height: auto; }
  .detail-scroll {
    overflow: visible;
    padding-right: 0;
  }
  .detail-hero__inner { padding: 18px; }
  .detail-hero__title { font-size: 22px; }
  .detail-hero__btn { width: 100%; }
  .detail-block { padding: 18px; }
  .cand-mini { padding: 14px; gap: 12px; flex-wrap: wrap; }
  .cand-mini__score { margin-left: auto; }
  .graph-canvas-wrap { min-height: 300px; }
  .chart-graph { height: 300px; }
}
</style>
