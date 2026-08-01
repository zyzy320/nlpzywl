<template>
  <div class="ent-page">
    <PageHeader title="人才管理" subtitle="简历解析与人岗匹配诊断" @refresh="loadData" />

    <div class="talent-layout">
      <!-- 左侧：候选人列表 -->
      <section class="ent-card talent-left">
        <!-- 筛选栏（已增强视觉与紧凑度） -->
        <div class="talent-filter">
          <el-select v-model="stageFilter" placeholder="招聘阶段" size="large" clearable>
            <el-option label="待筛选" value="screening" />
            <el-option label="面试中" value="interview" />
            <el-option label="备选" value="candidate" />
            <el-option label="淘汰" value="rejected" />
          </el-select>
          <el-select v-model="jobFilter" placeholder="应聘岗位" size="large" clearable>
            <el-option label="全部岗位" value="" />
            <el-option v-for="j in jobOptions" :key="j" :label="j" :value="j" />
          </el-select>
          <el-select v-model="sortBy" size="large">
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
        <el-empty v-if="!diagnosis" description="请选择候选人查看诊断" />
        <div v-else class="diag">
          <!-- 候选人信息 -->
          <div class="diag__head">
            <div class="diag__head-main">
              <div class="diag__name-row">
                <h2>{{ diagnosis.name }}</h2>
                <span v-if="diagnosis.profile?.currentTitle" class="diag__title">{{ diagnosis.profile.currentTitle }}</span>
                <span class="reco-badge" :class="current.conclusion">
                  <i class="fa fa-star"></i> {{ conclusionText(current.conclusion) }}
                </span>
              </div>
              <div class="diag__sub">
                <span class="diag__job"><i class="fa fa-briefcase"></i> 应聘 {{ current.applyJob }}</span>
                <span class="ent-tag" :class="stageTag(current.stage)">{{ stageText(current.stage) }}</span>
              </div>
              <div v-if="diagnosis.profile" class="diag__basics">
                <span><i class="fa fa-graduation-cap"></i> {{ diagnosis.profile.education }}</span>
                <span><i class="fa fa-clock-o"></i> {{ diagnosis.profile.experience }}经验</span>
                <span><i class="fa fa-map-marker"></i> {{ diagnosis.profile.location }}</span>
                <span v-if="diagnosis.profile.expectedSalary"><i class="fa fa-jpy"></i> 期望 {{ diagnosis.profile.expectedSalary }}</span>
              </div>
              <div class="diag__actions">
                <el-button type="primary" plain size="small" @click="previewResume">
                  <i class="fa fa-eye"></i> 预览简历
                </el-button>
                <el-button type="primary" size="small" :loading="downloading" @click="handleDownload">
                  <i class="fa fa-download"></i> {{ downloading ? "下载中…" : "下载简历" }}
                </el-button>
              </div>
            </div>
            <div class="diag__score">
              <el-progress
                type="dashboard"
                :percentage="currentScore"
                :width="120"
                :stroke-width="10"
                :color="matchColor(currentScore)"
              >
                <template #default="{ percentage }">
                  <span class="diag__score-num" :style="{ color: matchColor(currentScore) }">{{ percentage }}</span>
                  <span class="diag__score-label">综合匹配</span>
                </template>
              </el-progress>
              <div class="diag__reco-line" :class="current.conclusion">{{ recoDesc(current.conclusion) }}</div>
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
              <div v-if="diagnosis?.radar?.indicators" class="radar-legend">
                <div v-for="ind in diagnosis.radar.indicators" :key="ind.name" class="radar-legend__item">
                  <span class="radar-legend__dot"></span>
                  <b>{{ ind.name }}</b>
                  <em v-if="ind.desc">{{ ind.desc }}</em>
                </div>
              </div>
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

    <!-- 简历预览弹窗 -->
    <el-dialog v-model="previewVisible" title="简历预览" width="660px" class="resume-preview-dialog" append-to-body>
      <div v-if="diagnosis" class="resume-paper">
        <div class="resume-paper__head">
          <div>
            <h3>{{ diagnosis.name }}</h3>
            <p v-if="diagnosis.profile?.currentTitle" class="resume-paper__title">{{ diagnosis.profile.currentTitle }}</p>
          </div>
          <div v-if="diagnosis.profile" class="resume-paper__contact">
            <span v-if="diagnosis.profile.phone"><i class="fa fa-phone"></i> {{ diagnosis.profile.phone }}</span>
            <span v-if="diagnosis.profile.email"><i class="fa fa-envelope-o"></i> {{ diagnosis.profile.email }}</span>
            <span v-if="diagnosis.profile.location"><i class="fa fa-map-marker"></i> {{ diagnosis.profile.location }}</span>
          </div>
        </div>

        <div v-if="diagnosis.profile" class="resume-paper__basics">
          <div><label>学历</label><span>{{ diagnosis.profile.education }}</span></div>
          <div><label>工作经验</label><span>{{ diagnosis.profile.experience }}</span></div>
          <div><label>应聘岗位</label><span>{{ current.applyJob }}</span></div>
          <div v-if="diagnosis.profile.expectedSalary"><label>期望薪资</label><span>{{ diagnosis.profile.expectedSalary }}</span></div>
        </div>

        <div class="resume-paper__section">
          <h4>技能标签</h4>
          <div class="resume-paper__skills">
            <span v-for="t in diagnosis.skillTags" :key="t.name" class="ent-tag ent-tag--primary">{{ t.name }}</span>
          </div>
        </div>

        <div v-if="diagnosis.projects?.length" class="resume-paper__section">
          <h4>项目经历</h4>
          <div v-for="p in diagnosis.projects" :key="p.name" class="resume-paper__project">
            <span class="proj-name">{{ p.name }}</span>
            <span class="proj-match">匹配 {{ p.match }}%</span>
          </div>
        </div>

        <p class="resume-paper__tip">* 在线预览为结构化摘要，完整版请下载 PDF 查看。</p>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" :loading="downloading" @click="handleDownload">
          <i class="fa fa-download"></i> 下载完整简历
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getCandidates, getCandidateDiagnosis, saveRemark, downloadResume } from "@/api/enterprise/talent";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const candidates = ref([]);
const current = ref(null);
const diagnosis = ref(null);
const newRemark = ref("");
const remarks = ref([]);
const downloading = ref(false);
const previewVisible = ref(false);

const jobFilter = ref("");
const stageFilter = ref("");
const sortBy = ref("match");

const radarRef = ref(null);
const donutRef = ref(null);
const barRef = ref(null);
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
const recoDesc = (c) => ({ strong: "高度契合，优先安排面试", recommend: "整体匹配良好，可进入面试", pending: "存在能力差距，建议进一步评估", reject: "关键要求不满足，暂不推荐" }[c] || "");
const confClass = (v) => (v >= 85 ? "conf-high" : v >= 70 ? "conf-mid" : "conf-low");

const loadData = async () => {
  loading.value = true;
  try {
    candidates.value = await getCandidates();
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
    const indicatorDescMap = {};
    (d.radar.indicators || []).forEach((ind) => {
      if (ind.desc) indicatorDescMap[ind.name] = ind.desc;
    });
    const c = echarts.init(radarRef.value);
    c.setOption({
      tooltip: {
        formatter: (params) => {
          if (!params?.value) return "";
          const isAxisHover = typeof params.value === "number";
          
          if (isAxisHover) {
            const indName = params.name;
            const indIndex = d.radar.indicators.findIndex((ind) => ind.name === indName);
            if (indIndex === -1) return "";
            const candVal = d.radar.candidate[indIndex];
            const reqVal = d.radar.requirement[indIndex];
            const desc = d.radar.indicators[indIndex].desc || "";
            const gap = candVal - reqVal;
            const gapText = gap >= 0 
              ? `<span style="color:#67c23a;">达标 +${gap}</span>` 
              : `<span style="color:#f56c6c;">缺口 ${gap}</span>`;
            return `<div style="font-weight:bold;margin-bottom:6px;font-size:13px;">${indName}</div>
              <div style="color:#999;font-size:11px;margin-bottom:8px;">${desc}</div>
              <div style="display:flex;gap:12px;margin-bottom:6px;">
                <div><span style="color:#409eff;font-size:11px;">候选人</span><br/><b style="color:#409eff;font-size:14px;">${candVal}</b></div>
                <div><span style="color:#13c2c2;font-size:11px;">岗位要求</span><br/><b style="color:#13c2c2;font-size:14px;">${reqVal}</b></div>
              </div>
              <div style="font-size:11px;">${gapText}</div>`;
          }
          
          const labels = d.radar.indicators.map((ind, i) => {
            const candVal = d.radar.candidate[i];
            const reqVal = d.radar.requirement[i];
            const gap = candVal - reqVal;
            const gapColor = gap >= 0 ? "#67c23a" : "#f56c6c";
            return `<div style="margin:3px 0;">
              <b>${ind.name}</b>
              <span style="float:right;color:${gapColor};font-size:11px;">${gap >= 0 ? "+" : ""}${gap}</span><br/>
              <span style="color:#409eff;font-size:11px;">候选人 ${candVal}</span>　
              <span style="color:#13c2c2;font-size:11px;">要求 ${reqVal}</span>
            </div>`;
          });
          return `<div style="font-weight:bold;margin-bottom:6px;">能力匹配概览</div>${labels.join("")}`;
        },
      },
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
};

const disposeCharts = () => {
  charts.forEach((c) => c && c.dispose());
  charts.length = 0;
};
const resize = () => charts.forEach((c) => c && c.resize());

const resetSelection = () => {
  current.value = null;
  diagnosis.value = null;
  remarks.value = [];
  previewVisible.value = false;
  disposeCharts();
};
watch([jobFilter, stageFilter, sortBy], resetSelection);

const previewResume = () => {
  if (!diagnosis.value) {
    ElMessage.warning("暂无可预览的简历");
    return;
  }
  previewVisible.value = true;
};

const handleDownload = async () => {
  if (!current.value || downloading.value) return;
  downloading.value = true;
  const msg = ElMessage({ message: "正在准备简历下载…", type: "info", duration: 0 });
  try {
    await downloadResume(current.value.id);
    msg.close();
    ElMessage.success(`${diagnosis.value?.name || "候选人"} 的简历已开始下载`);
  } catch (e) {
    msg.close();
    ElMessage.error("简历下载失败，请稍后重试");
  } finally {
    downloading.value = false;
  }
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
  grid-template-columns: 380px 1fr;
  gap: 16px;
  align-items: start;
}

.talent-left {
  position: sticky;
  top: 80px;
  max-height: calc(100vh - 100px);
  overflow-y: auto;
  padding: 0 !important; /* 清除默认卡片边距，实现顶部吸顶 */
  display: flex;
  flex-direction: column;
}

/* 筛选栏容器改造：增加背景色、上移并拉大控件尺寸 */
.talent-filter {
  display: flex;
  gap: 8px;
  padding: 12px;
  margin: 0;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  position: sticky;
  top: 0;
  z-index: 10;

  .el-select {
    flex: 1;
    min-width: 0;

    :deep(.el-input__wrapper) {
      padding: 4px 10px;
      border-radius: 6px;
    }

    :deep(.el-input__inner) {
      font-size: 14px;
      font-weight: 500;
    }
  }
}

.cand-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px;
}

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
  gap: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f6faff 0%, #eef4ff 100%);
  border: 1px solid #e2ecff;
  border-radius: 12px;
}
.diag__head-main { flex: 1; min-width: 0; }
.diag__name-row { display: flex; align-items: center; flex-wrap: wrap; gap: 10px; }
.diag__name-row h2 { margin: 0; font-size: 22px; }
.diag__title { color: #475569; font-size: 14px; }
.reco-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 2px 10px; border-radius: 12px; font-size: 12px; font-weight: 700;
}
.reco-badge.strong { background: #e7f6e7; color: #4caf50; }
.reco-badge.recommend { background: #e8f2ff; color: #409eff; }
.reco-badge.pending { background: #fdf3e2; color: #e6a23c; }
.reco-badge.reject { background: #fdecec; color: #f56c6c; }

.diag__sub { display: flex; align-items: center; flex-wrap: wrap; gap: 10px; margin: 10px 0 8px; }
.diag__job { font-size: 14px; color: #334155; font-weight: 600; i { color: #409eff; margin-right: 4px; } }

.diag__basics {
  display: flex; flex-wrap: wrap; gap: 16px;
  font-size: 13px; color: #64748b;
  i { color: #94a3b8; margin-right: 4px; }
}
.diag__actions { display: flex; gap: 10px; margin-top: 14px; i { margin-right: 4px; } }

.diag__score { text-align: center; flex-shrink: 0; }
.diag__score-num { display: block; font-size: 30px; font-weight: 800; line-height: 1.1; }
.diag__score-label { display: block; font-size: 12px; color: #64748b; margin-top: 2px; }
.diag__reco-line {
  margin-top: 6px; font-size: 12px; font-weight: 600; max-width: 130px;
}
.diag__reco-line.strong { color: #4caf50; }
.diag__reco-line.recommend { color: #409eff; }
.diag__reco-line.pending { color: #e6a23c; }
.diag__reco-line.reject { color: #f56c6c; }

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

.radar-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 14px;
  margin-top: 8px;
  padding: 8px 10px;
  background: #f8fafb;
  border-radius: 6px;
}
.radar-legend__item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}
.radar-legend__item b {
  font-weight: 600;
  color: #303133;
}
.radar-legend__item em {
  font-style: normal;
  color: #909399;
}

.diag__dims { margin: 16px 0; }
.dim-row { display: grid; grid-template-columns: 130px 1fr; align-items: center; gap: 10px; margin-bottom: 8px; font-size: 13px; }

.diag__skills { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 16px 0; }
.skill-group h4 { margin: 0 0 8px; font-size: 14px; }
.skill-group .ent-tag { margin: 0 6px 6px 0; }

.diag__note { background: #f6faff; border-radius: 8px; padding: 12px; margin-bottom: 16px; }
.diag__note p { margin: 4px 0; font-size: 13px; line-height: 1.6; }

.diag__remark h4 { margin: 0 0 10px; font-size: 15px; }

/* 简历预览弹窗 */
.resume-paper {
  font-size: 13px;
  color: #334155;
}
.resume-paper__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 2px solid #409eff;
  h3 { margin: 0; font-size: 20px; color: #1e293b; }
}
.resume-paper__title { margin: 4px 0 0; color: #64748b; font-size: 13px; }
.resume-paper__contact {
  display: flex; flex-direction: column; gap: 4px; text-align: right;
  font-size: 12px; color: #64748b;
  i { color: #94a3b8; margin-right: 4px; }
}
.resume-paper__basics {
  display: grid; grid-template-columns: 1fr 1fr; gap: 10px 24px;
  margin: 16px 0;
  div { display: flex; gap: 8px; }
  label { color: #94a3b8; min-width: 56px; }
  span { color: #334155; font-weight: 600; }
}
.resume-paper__section { margin: 16px 0; }
.resume-paper__section h4 {
  margin: 0 0 10px; font-size: 14px; color: #1e293b;
  padding-left: 8px; border-left: 3px solid #409eff;
}
.resume-paper__skills { display: flex; flex-wrap: wrap; gap: 6px; }
.resume-paper__project {
  display: flex; align-items: center; justify-content: space-between;
  padding: 8px 12px; margin-bottom: 6px;
  background: #f8fafc; border-radius: 6px;
  .proj-name { font-weight: 600; }
  .proj-match { color: #409eff; font-size: 12px; }
}
.resume-paper__tip { margin: 12px 0 0; font-size: 12px; color: #94a3b8; }

@media (max-width: 1100px) {
  .talent-layout { grid-template-columns: 1fr; }
  .talent-left { position: static; max-height: none; }
  .diag__charts, .diag__skills { grid-template-columns: 1fr; }
  .diag__head { flex-direction: column; align-items: stretch; }
  .diag__score { align-self: center; }
}
</style>