<template>
  <div class="ent-page">
    <PageHeader title="人才管理" subtitle="简历解析、人岗匹配诊断与培训发展建议" @refresh="loadData" />

    <div class="talent-layout">
      <!-- 左侧：候选人列表 -->
      <section class="ent-card talent-left">
        <!-- 上传区 -->
        <div class="upload-box" @click="mockUpload">
          <i class="fa fa-cloud-upload"></i>
          <span>点击上传 PDF/Word 简历</span>
          <el-progress v-if="parsing" :percentage="parseProgress" :stroke-width="6" />
          <small v-if="parsing">{{ parseStage }}</small>
        </div>

        <!-- 筛选 -->
        <div class="talent-filter">
          <el-select v-model="jobFilter" placeholder="应聘岗位" clearable size="small">
            <el-option v-for="j in jobOptions" :key="j" :label="j" :value="j" />
          </el-select>
          <el-select v-model="stageFilter" placeholder="招聘阶段" clearable size="small">
            <el-option label="待筛选" value="screening" />
            <el-option label="面试中" value="interview" />
            <el-option label="备选" value="candidate" />
            <el-option label="淘汰" value="rejected" />
          </el-select>
          <el-select v-model="sortBy" size="small">
            <el-option label="按匹配度" value="match" />
            <el-option label="按投递时间" value="time" />
          </el-select>
        </div>

        <el-skeleton v-if="loading" :rows="6" animated />
        <div v-else class="cand-list">
          <div
            v-for="c in filteredCandidates"
            :key="c.id"
            class="cand-item"
            :class="{ active: current && current.id === c.id }"
            @click="selectCandidate(c)"
          >
            <div class="cand-item__ring">
              <el-progress type="circle" :percentage="c.matchScore" :width="46" :stroke-width="5" :color="matchColor(c.matchScore)" />
            </div>
            <div class="cand-item__info">
              <div class="cand-item__top">
                <strong>{{ c.name }}</strong>
                <span class="ent-tag" :class="stageTag(c.stage)">{{ stageText(c.stage) }}</span>
              </div>
              <p class="cand-item__job">{{ c.applyJob }}</p>
              <div class="cand-item__meta">
                <span :class="parseTag(c.parseStatus)">{{ parseText(c.parseStatus) }}</span>
                <span v-if="c.parseStatus === 'success'">技能覆盖 {{ c.skillCoverage }}%</span>
              </div>
              <div v-if="c.gaps.length" class="cand-item__gaps">
                <span v-for="g in c.gaps.slice(0, 3)" :key="g" class="ent-tag ent-tag--danger">{{ g }}</span>
              </div>
              <span class="conclusion" :class="c.conclusion">{{ conclusionText(c.conclusion) }}</span>
            </div>
          </div>
          <el-empty v-if="!filteredCandidates.length" description="暂无候选人" />
        </div>
      </section>

      <!-- 右侧：诊断详情 -->
      <section class="ent-card talent-right">
        <el-empty v-if="!diagnosis" description="请选择候选人查看人岗匹配诊断" />
        <div v-else class="diag">
          <!-- 候选人信息 -->
          <div class="diag__head">
            <div>
              <h2>{{ diagnosis.name }}</h2>
              <el-button link type="primary" size="small"><i class="fa fa-download"></i> 下载简历</el-button>
            </div>
            <div class="diag__score">
              <span class="big">{{ currentScore }}</span>
              <small>综合匹配分</small>
            </div>
          </div>

          <div class="diag__tags">
            <span
              v-for="t in diagnosis.skillTags"
              :key="t.name"
              class="skill-tag"
              :class="confClass(t.confidence)"
              :title="`解析置信度 ${t.confidence}%`"
            >
              {{ t.name }} <em>{{ t.confidence }}%</em>
            </span>
          </div>

          <!-- 诊断图表 -->
          <div class="diag__charts">
            <div class="chart-cell">
              <p class="chart-cell__title">能力雷达</p>
              <div ref="radarRef" class="chart-h"></div>
            </div>
            <div class="chart-cell">
              <p class="chart-cell__title">技能覆盖</p>
              <div ref="donutRef" class="chart-h"></div>
            </div>
          </div>
          <div class="chart-cell">
            <p class="chart-cell__title">Top技能匹配对比</p>
            <div ref="barRef" class="chart-h"></div>
          </div>

          <!-- 分项进度 -->
          <div class="diag__dims">
            <div v-for="d in diagnosis.dimensions" :key="d.label" class="dim-row">
              <span>{{ d.label }}</span>
              <el-progress :percentage="d.value" :stroke-width="8" :color="matchColor(d.value)" />
            </div>
          </div>

          <!-- 技能匹配分类 -->
          <div class="diag__skills">
            <div class="skill-group">
              <h4>完全匹配</h4>
              <span v-for="s in diagnosis.fullMatch" :key="s" class="ent-tag ent-tag--success">{{ s }}</span>
            </div>
            <div class="skill-group">
              <h4>部分匹配</h4>
              <span v-for="s in diagnosis.partialMatch" :key="s" class="ent-tag ent-tag--warning">{{ s }}</span>
            </div>
            <div class="skill-group">
              <h4>未匹配</h4>
              <span v-for="s in diagnosis.noMatch" :key="s.name" class="ent-tag ent-tag--danger" :title="s.advice">{{ s.name }}</span>
            </div>
            <div class="skill-group">
              <h4>可迁移</h4>
              <span v-for="s in diagnosis.transferSkills" :key="s.name" class="ent-tag ent-tag--primary" :title="s.note">{{ s.name }}</span>
            </div>
          </div>

          <div class="diag__note">
            <p><strong>能力差距：</strong>{{ diagnosis.gapNote }}</p>
            <p><strong>面试建议：</strong>{{ diagnosis.interviewAdvice }}</p>
          </div>

          <!-- 培训发展 -->
          <div class="diag__training">
            <h4><i class="fa fa-graduation-cap" style="color: #13c2c2"></i> 培训发展建议</h4>
            <p>{{ diagnosis.training.suggestion }}</p>
            <div ref="ganttRef" class="chart-h"></div>
            <div class="course-list">
              <div v-for="c in diagnosis.training.courses" :key="c.name" class="course-card">
                <strong>{{ c.name }}</strong>
                <span>{{ c.hours }} 学时 · {{ c.source }}</span>
              </div>
            </div>
          </div>

          <!-- 人工评价 -->
          <div class="diag__remark">
            <h4><i class="fa fa-comment-o" style="color: #409eff"></i> 面试官评价</h4>
            <el-input v-model="newRemark" type="textarea" :rows="2" placeholder="填写面试官备注" />
            <el-button type="primary" size="small" style="margin-top: 8px" @click="addRemark">提交评价</el-button>
            <el-timeline style="margin-top: 14px">
              <el-timeline-item v-for="(r, i) in remarks" :key="i" :timestamp="`${r.author} · ${r.date}`">
                {{ r.content }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getCandidates, getCandidateDiagnosis, saveRemark } from "@/api/enterprise/talent";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const candidates = ref([]);
const current = ref(null);
const diagnosis = ref(null);
const newRemark = ref("");
const remarks = ref([]);

const jobFilter = ref("");
const stageFilter = ref("");
const sortBy = ref("match");

// 简历上传模拟
const parsing = ref(false);
const parseProgress = ref(0);
const parseStage = ref("");

const radarRef = ref(null);
const donutRef = ref(null);
const barRef = ref(null);
const ganttRef = ref(null);
const charts = [];

const jobOptions = computed(() => [...new Set(candidates.value.map((c) => c.applyJob))]);
const currentScore = computed(() => current.value?.matchScore || 0);

const filteredCandidates = computed(() => {
  let list = candidates.value.filter((c) => {
    if (jobFilter.value && c.applyJob !== jobFilter.value) return false;
    if (stageFilter.value && c.stage !== stageFilter.value) return false;
    return true;
  });
  if (sortBy.value === "match") {
    list = [...list].sort((a, b) => b.matchScore - a.matchScore);
  }
  return list;
});

// 文案与配色
const matchColor = (v) => (v >= 85 ? "#67c23a" : v >= 70 ? "#409eff" : v >= 60 ? "#e6a23c" : "#f56c6c");
const stageText = (s) => ({ screening: "待筛选", interview: "面试中", candidate: "备选", rejected: "淘汰" }[s] || s);
const stageTag = (s) => ({ screening: "ent-tag--warning", interview: "ent-tag--primary", candidate: "ent-tag--accent", rejected: "ent-tag--danger" }[s] || "");
const parseText = (s) => ({ success: "解析成功", failed: "解析失败", parsing: "解析中…" }[s] || s);
const parseTag = (s) => ({ success: "parse-ok", failed: "parse-fail", parsing: "parse-ing" }[s] || "");
const conclusionText = (c) => ({ strong: "强烈推荐", recommend: "推荐", pending: "待定", reject: "不推荐" }[c] || "");
const confClass = (v) => (v >= 85 ? "conf-high" : v >= 70 ? "conf-mid" : "conf-low");

const loadData = async () => {
  loading.value = true;
  try {
    candidates.value = await getCandidates();
    // 优先加载路由指定候选人，否则取第一个可诊断的
    const routeId = route.params.id;
    const target =
      candidates.value.find((c) => c.id === routeId) ||
      candidates.value.find((c) => c.parseStatus === "success");
    if (target) await selectCandidate(target);
  } finally {
    loading.value = false;
  }
};

const selectCandidate = async (c) => {
  current.value = c;
  router.replace({ path: `/enterprise/talent/${c.id}` }).catch(() => {});
  if (c.parseStatus !== "success") {
    diagnosis.value = null;
    ElMessage.info(c.parseStatus === "parsing" ? "简历解析中，请稍候" : "该简历解析失败");
    return;
  }
  const detail = await getCandidateDiagnosis(c.id);
  if (!detail) {
    diagnosis.value = null;
    ElMessage.warning("暂无该候选人的诊断数据");
    return;
  }
  diagnosis.value = detail;
  remarks.value = detail.remarks ? [...detail.remarks] : [];
  await nextTick();
  renderCharts();
};

const renderCharts = () => {
  disposeCharts();
  const d = diagnosis.value;
  if (!d) return;

  // 能力雷达
  if (radarRef.value) {
    const c = echarts.init(radarRef.value);
    c.setOption({
      tooltip: {},
      legend: { data: ["候选人", "岗位要求"], bottom: 0, textStyle: { fontSize: 11 } },
      radar: { indicator: d.radar.indicators, radius: "62%" },
      series: [{
        type: "radar",
        data: [
          { value: d.radar.candidate, name: "候选人", areaStyle: { color: "rgba(64,158,255,0.25)" }, lineStyle: { color: "#409eff" } },
          { value: d.radar.requirement, name: "岗位要求", areaStyle: { color: "rgba(19,194,194,0.15)" }, lineStyle: { color: "#13c2c2" } },
        ],
      }],
    });
    charts.push(c);
  }
  // 技能覆盖环形
  if (donutRef.value) {
    const c = echarts.init(donutRef.value);
    c.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c}%" },
      legend: { bottom: 0, textStyle: { fontSize: 11 } },
      series: [{
        type: "pie", radius: ["45%", "70%"], center: ["50%", "45%"],
        label: { show: false },
        data: [
          { value: d.coverage.full, name: "完全覆盖", itemStyle: { color: "#67c23a" } },
          { value: d.coverage.partial, name: "部分覆盖", itemStyle: { color: "#e6a23c" } },
          { value: d.coverage.none, name: "未覆盖", itemStyle: { color: "#f56c6c" } },
          { value: d.coverage.transfer, name: "可迁移", itemStyle: { color: "#409eff" } },
        ],
      }],
    });
    charts.push(c);
  }
  // Top技能对比
  if (barRef.value) {
    const c = echarts.init(barRef.value);
    c.setOption({
      tooltip: { trigger: "axis" },
      legend: { data: ["候选人", "岗位要求"], top: 0, textStyle: { fontSize: 11 } },
      grid: { top: 30, bottom: 20, left: 90, right: 20 },
      xAxis: { type: "value", max: 100 },
      yAxis: { type: "category", data: d.topSkills.map((s) => s.name), inverse: true },
      series: [
        { name: "候选人", type: "bar", data: d.topSkills.map((s) => s.candidate), itemStyle: { color: "#409eff" } },
        { name: "岗位要求", type: "bar", data: d.topSkills.map((s) => s.requirement), itemStyle: { color: "#13c2c2" } },
      ],
    });
    charts.push(c);
  }
  // 学习路径甘特（用堆叠条模拟时间轴）
  if (ganttRef.value) {
    const c = echarts.init(ganttRef.value);
    const path = d.training.path;
    c.setOption({
      tooltip: { formatter: (p) => `${path[p.dataIndex].week}<br/>${path[p.dataIndex].task}` },
      grid: { top: 10, bottom: 20, left: 70, right: 20 },
      xAxis: { type: "value", max: path.length },
      yAxis: { type: "category", data: path.map((p) => p.week), inverse: true },
      series: [
        { type: "bar", stack: "t", itemStyle: { color: "transparent" }, data: path.map((_, i) => i) },
        {
          type: "bar", stack: "t", barWidth: 16,
          label: { show: true, formatter: (p) => path[p.dataIndex].task, position: "insideLeft", color: "#fff", fontSize: 11 },
          itemStyle: { color: (p) => ["#409eff", "#13c2c2", "#67c23a"][p.dataIndex % 3], borderRadius: 4 },
          data: path.map(() => 1),
        },
      ],
    });
    charts.push(c);
  }
};

const disposeCharts = () => {
  charts.forEach((c) => c && c.dispose());
  charts.length = 0;
};
const resize = () => charts.forEach((c) => c && c.resize());

// 模拟简历上传解析进度
const mockUpload = () => {
  if (parsing.value) return;
  parsing.value = true;
  parseProgress.value = 0;
  const stages = ["上传中…", "文本提取…", "技能识别…", "人岗匹配计算…"];
  let step = 0;
  const timer = setInterval(() => {
    parseProgress.value = Math.min(100, parseProgress.value + 25);
    parseStage.value = stages[Math.min(step, stages.length - 1)];
    step += 1;
    if (parseProgress.value >= 100) {
      clearInterval(timer);
      parsing.value = false;
      ElMessage.success("简历解析完成（演示数据）");
    }
  }, 500);
};

const addRemark = async () => {
  const content = newRemark.value.trim();
  if (!content) {
    ElMessage.warning("请填写评价内容");
    return;
  }
  await saveRemark(current.value.id, content);
  remarks.value.unshift({ author: "我", date: new Date().toISOString().slice(0, 10), content });
  newRemark.value = "";
  ElMessage.success("评价已提交");
};

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  disposeCharts();
});
</script>

<style scoped lang="scss">
.talent-layout {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 16px;
  align-items: start;
}

.talent-left {
  position: sticky;
  top: 80px;
  max-height: calc(100vh - 100px);
  overflow-y: auto;
}

.upload-box {
  border: 1px dashed #c0c4cc;
  border-radius: 8px;
  padding: 18px;
  text-align: center;
  color: #64748b;
  cursor: pointer;
  transition: border-color 0.2s;
  i { font-size: 22px; display: block; margin-bottom: 6px; color: #409eff; }
  small { display: block; margin-top: 6px; }
}
.upload-box:hover { border-color: #409eff; }

.talent-filter {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin: 14px 0;
  .el-select:last-child { grid-column: 1 / -1; }
}

.cand-list { display: flex; flex-direction: column; gap: 10px; }
.cand-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.cand-item:hover { border-color: #409eff; background: #f6faff; }
.cand-item.active { border-color: #409eff; box-shadow: 0 0 0 2px rgba(64,158,255,0.15); }
.cand-item__info { flex: 1; min-width: 0; }
.cand-item__top { display: flex; align-items: center; gap: 8px; }
.cand-item__top strong { font-size: 15px; }
.cand-item__job { margin: 4px 0; color: #64748b; font-size: 13px; }
.cand-item__meta { display: flex; gap: 10px; font-size: 12px; color: #64748b; }
.cand-item__gaps { margin-top: 6px; display: flex; flex-wrap: wrap; gap: 4px; }
.parse-ok { color: #67c23a; }
.parse-fail { color: #f56c6c; }
.parse-ing { color: #e6a23c; }
.conclusion { display: inline-block; margin-top: 6px; font-size: 12px; font-weight: 700; }
.conclusion.strong { color: #67c23a; }
.conclusion.recommend { color: #409eff; }
.conclusion.pending { color: #e6a23c; }
.conclusion.reject { color: #f56c6c; }

.diag__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  h2 { margin: 0; font-size: 20px; }
}
.diag__score { text-align: center; }
.diag__score .big { font-size: 34px; font-weight: 800; color: #409eff; }
.diag__score small { display: block; color: #64748b; }

.diag__tags { display: flex; flex-wrap: wrap; gap: 8px; margin: 14px 0; }
.skill-tag {
  padding: 3px 10px; border-radius: 12px; font-size: 13px;
  em { font-style: normal; opacity: 0.7; margin-left: 4px; }
}
.skill-tag.conf-high { background: #f0f9eb; color: #67c23a; }
.skill-tag.conf-mid { background: #ecf5ff; color: #409eff; }
.skill-tag.conf-low { background: #fdf6ec; color: #e6a23c; }

.diag__charts { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.chart-cell { margin-top: 8px; }
.chart-cell__title { font-weight: 700; margin: 0 0 6px; font-size: 14px; }
.chart-h { height: 240px; width: 100%; }

.diag__dims { margin: 16px 0; }
.dim-row { display: grid; grid-template-columns: 130px 1fr; align-items: center; gap: 10px; margin-bottom: 8px; font-size: 13px; }

.diag__skills { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 16px 0; }
.skill-group h4 { margin: 0 0 8px; font-size: 14px; }
.skill-group .ent-tag { margin: 0 6px 6px 0; }

.diag__note { background: #f6faff; border-radius: 8px; padding: 12px; margin-bottom: 16px; }
.diag__note p { margin: 4px 0; font-size: 13px; line-height: 1.6; }

.diag__training h4, .diag__remark h4 { margin: 0 0 10px; font-size: 15px; }
.course-list { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 10px; }
.course-card { border: 1px solid #e6ebf2; border-radius: 8px; padding: 10px; }
.course-card strong { display: block; }
.course-card span { color: #64748b; font-size: 12px; }
.diag__training { margin-bottom: 18px; }

@media (max-width: 1100px) {
  .talent-layout { grid-template-columns: 1fr; }
  .talent-left { position: static; max-height: none; }
  .diag__charts, .diag__skills, .course-list { grid-template-columns: 1fr; }
}
</style>
...[truncated 8737 chars]