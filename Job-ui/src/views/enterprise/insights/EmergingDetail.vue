<template>
  <div v-if="job" class="emerging-detail-inner">
    <div class="detail-head">
      <div>
        <h2>{{ job.name }}</h2>
        <div class="detail-head__tags">
          <span class="ent-tag ent-tag--primary">{{ job.industry }}</span>
          <span class="ejob-heat"><el-icon><TopRight /></el-icon> 需求增长 +{{ job.heatGrowth }}%</span>
          <span class="ent-tag ent-tag--accent">识别可信度 {{ job.confidence }}%</span>
        </div>
      </div>
      <el-button type="primary" @click="$emit('adopt', job)">
        <el-icon><Plus /></el-icon> 采用为企业岗位
      </el-button>
    </div>

    <el-tabs v-model="detailTab" class="detail-tabs" @tab-change="onDetailTabChange">
      <!-- 岗位详情 -->
      <el-tab-pane label="岗位详情" name="overview">
        <div class="detail-block">
          <h4>岗位描述</h4>
          <p>{{ job.scenario }}</p>
        </div>
        <div class="detail-block">
          <h4>典型应用场景</h4>
          <div class="scene-tags">
            <span v-for="s in job.scenarios" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
          </div>
        </div>
        <div class="detail-block">
          <h4>核心技术栈</h4>
          <div class="scene-tags">
            <span v-for="t in job.techs" :key="t" class="ent-tag">{{ t }}</span>
          </div>
        </div>
        <div class="detail-block detail-src">
          <el-icon><Link /></el-icon> 数据来源：{{ job.source }} · 更新于 {{ job.updatedAt }}
        </div>
      </el-tab-pane>

      <!-- 能力标准 -->
      <el-tab-pane label="能力标准" name="skills">
        <div class="detail-block">
          <h4>核心职责</h4>
          <ul class="detail-list">
            <li v-for="(r, i) in job.responsibilities" :key="i">{{ r }}</li>
          </ul>
        </div>
        <div class="detail-block">
          <h4>必备技能</h4>
          <div class="scene-tags">
            <span v-for="s in job.requiredSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
          </div>
        </div>
        <div class="detail-block">
          <h4>加分技能</h4>
          <div class="scene-tags">
            <span v-for="s in job.preferredSkills" :key="s" class="ent-tag">{{ s }}</span>
          </div>
        </div>
      </el-tab-pane>

      <!-- 候选人（按匹配分排名，点击查看诊断） -->
      <el-tab-pane label="候选人" name="candidates">
        <p class="cand-hint">按综合匹配分排名，点击候选人查看人岗匹配诊断</p>
        <div class="cand-mini-list">
          <div
            v-for="(c, i) in rankedCandidates"
            :key="c.id"
            class="cand-mini"
            @click="goCandidate(c)"
          >
            <span class="cand-mini__rank" :class="rankClass(i)">{{ i + 1 }}</span>
            <div class="cand-mini__info">
              <div class="cand-mini__top">
                <strong>{{ c.name }}</strong>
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
          <el-empty v-if="!rankedCandidates.length" description="暂无候选人" />
        </div>
      </el-tab-pane>

      <!-- 知识图谱 -->
      <el-tab-pane label="知识图谱" name="graph">
        <p class="graph-hint">岗位与行业、技术栈、技能、应用场景的关联图谱</p>
        <div ref="graphRef" class="chart-graph"></div>
      </el-tab-pane>

      <!-- 招聘企业 -->
      <el-tab-pane label="招聘企业" name="companies">
        <div class="detail-block">
          <p class="company-count">
            近 30 天约
            <strong>{{ job.recruitingCompanies?.count || 0 }}</strong>
            家企业在招此类岗位（样本数据）
          </p>
          <el-table :data="job.recruitingCompanies?.samples || []" size="default">
            <el-table-column prop="name" label="企业" min-width="140" />
            <el-table-column prop="city" label="城市" width="90" />
            <el-table-column prop="salary" label="薪资范围" width="120" />
            <el-table-column prop="collectedAt" label="采集日期" width="120" />
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from "vue";
import { useRouter } from "vue-router";
import * as echarts from "echarts";
import { TopRight, Plus, Link, ArrowRight } from "@element-plus/icons-vue";
import { getEmergingJobGraph } from "@/api/enterprise/insights";
import { getCandidates } from "@/api/enterprise/talent";

const props = defineProps({
  job: { type: Object, default: null },
});
defineEmits(["adopt"]);

const router = useRouter();
const detailTab = ref("overview");
const graphRef = ref(null);
let graphChart = null;

// 候选人（复用人才管理候选人，按综合匹配分排名）
const candidates = ref([]);
const rankedCandidates = computed(() =>
  [...candidates.value].sort((a, b) => b.matchScore - a.matchScore)
);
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
  const data = await getEmergingJobGraph(props.job.id);
  if (graphChart) graphChart.dispose();
  graphChart = echarts.init(graphRef.value);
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
};

const onDetailTabChange = (name) => {
  if (name === "graph") nextTick(renderGraph);
};

const resize = () => graphChart && graphChart.resize();
defineExpose({ resize });

// 切换岗位时回到「岗位详情」标签，并按需重绘图谱
watch(
  () => props.job && props.job.id,
  () => {
    detailTab.value = "overview";
    if (graphChart) {
      graphChart.dispose();
      graphChart = null;
    }
  }
);

onMounted(async () => {
  candidates.value = await getCandidates();
});

onBeforeUnmount(() => {
  if (graphChart) graphChart.dispose();
});
</script>

<style scoped lang="scss">
.detail-head { display: flex; justify-content: space-between; align-items: flex-start; gap: 16px; flex-wrap: wrap; }
.detail-head h2 { margin: 0 0 8px; font-size: 22px; }
.detail-head__tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.ejob-heat { display: inline-flex; align-items: center; gap: 3px; color: #f56c6c; font-weight: 700; font-size: 13px; }
.detail-tabs { margin-top: 8px; }
.detail-block { margin-bottom: 18px; }
.detail-block h4 { margin: 0 0 10px; font-size: 16px; }
.detail-block p { margin: 0; color: #475569; line-height: 1.8; font-size: 14px; }
.detail-list { margin: 0; padding-left: 18px; color: #475569; line-height: 1.9; font-size: 14px; }
.scene-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.detail-src { display: flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }
.graph-hint { color: #64748b; font-size: 13px; margin: 0 0 8px; }
.chart-graph { height: 420px; width: 100%; }
.company-count { color: #475569; font-size: 14px; margin: 0 0 14px; }
.company-count strong { color: #409eff; font-size: 18px; margin: 0 4px; }

/* 候选人列表 */
.cand-hint { color: #64748b; font-size: 13px; margin: 0 0 12px; }
.cand-mini-list { display: flex; flex-direction: column; gap: 10px; }
.cand-mini {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.cand-mini:hover { border-color: #409eff; background: #f6faff; transform: translateX(2px); }
.cand-mini__rank {
  flex-shrink: 0;
  width: 26px; height: 26px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 50%;
  font-size: 13px; font-weight: 700;
  background: #eef2f7; color: #94a3b8;
}
.cand-mini__rank.rank-1 { background: #fff2d6; color: #e6a23c; }
.cand-mini__rank.rank-2 { background: #eaf0f6; color: #64748b; }
.cand-mini__rank.rank-3 { background: #fbe9d9; color: #d4762a; }
.cand-mini__info { flex: 1; min-width: 0; }
.cand-mini__top { display: flex; align-items: center; gap: 8px; }
.cand-mini__top strong { font-size: 15px; color: #1f2d3d; }
.cand-mini__job { margin: 4px 0 0; font-size: 13px; color: #64748b; }
.cand-mini__score { text-align: center; flex-shrink: 0; }
.cand-mini__num { font-size: 22px; font-weight: 800; line-height: 1; }
.cand-mini__score small { display: block; font-size: 11px; color: #94a3b8; margin-top: 2px; }
.cand-mini__go { color: #c0c4cc; flex-shrink: 0; }

</style>
