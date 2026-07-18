<template>
  <div class="ent-page">
    <PageHeader title="岗位能力标准" subtitle="覆盖存量岗位、新兴岗位与企业自定义岗位的能力图谱与标准" @refresh="loadData" />

    <div class="std-layout">
      <!-- 左侧：岗位树与筛选 -->
      <aside class="ent-card std-left">
        <el-input v-model="keyword" placeholder="搜索岗位" clearable size="small">
          <template #prefix><i class="fa fa-search"></i></template>
        </el-input>

        <div class="std-filter">
          <p class="std-filter__label">行业</p>
          <el-checkbox-group v-model="industryFilter">
            <el-checkbox v-for="ind in industries" :key="ind" :value="ind" size="small">{{ ind }}</el-checkbox>
          </el-checkbox-group>
        </div>
        <div class="std-filter">
          <p class="std-filter__label">级别</p>
          <el-checkbox-group v-model="levelFilter">
            <el-checkbox v-for="lv in levels" :key="lv" :value="lv" size="small">{{ lv }}</el-checkbox>
          </el-checkbox-group>
        </div>

        <el-skeleton v-if="loading" :rows="6" animated />
        <el-tree
          v-else
          :data="treeData"
          :props="{ label: 'label', children: 'children' }"
          node-key="id"
          highlight-current
          default-expand-all
          @node-click="onNodeClick"
        >
          <template #default="{ data: node }">
            <span class="tree-node">
              <span>{{ node.label }}</span>
              <span v-if="node.jobType" class="ent-tag" :class="typeTagClass(node.jobType)">{{ typeText(node.jobType) }}</span>
            </span>
          </template>
        </el-tree>
      </aside>

      <!-- 中间：岗位定义与能力标准 -->
      <section class="ent-card std-mid">
        <el-empty v-if="!current" description="请选择左侧岗位查看能力标准" />
        <template v-else>
          <div class="std-mid__head">
            <div>
              <h2>{{ current.name }}</h2>
              <div class="std-tags">
                <span class="ent-tag ent-tag--primary">{{ current.industry }}</span>
                <span class="ent-tag">{{ current.level }}</span>
                <span class="ent-tag" :class="typeTagClass(current.type)">{{ typeText(current.type) }}</span>
              </div>
            </div>
            <el-button type="primary" plain @click="createVersion"><i class="fa fa-copy"></i> 创建企业版本</el-button>
          </div>
          <p class="std-desc">{{ current.description }}</p>

          <div class="std-block">
            <h4>核心职责</h4>
            <ul class="std-resp">
              <li v-for="(r, i) in current.responsibilities" :key="i">{{ r }}</li>
            </ul>
          </div>

          <div class="std-block">
            <h4>必备技能</h4>
            <div v-for="s in current.requiredSkills" :key="s.name" class="std-skill">
              <span class="std-skill__name">{{ s.name }} <em v-if="s.level">· {{ s.level }}</em></span>
              <el-progress :percentage="s.weight" :stroke-width="8" color="#409eff" />
            </div>
          </div>

          <div class="std-block">
            <h4>加分技能</h4>
            <div v-for="s in current.preferredSkills" :key="s.name" class="std-skill">
              <span class="std-skill__name">{{ s.name }}</span>
              <el-progress :percentage="s.weight" :stroke-width="8" color="#13c2c2" />
            </div>
          </div>

          <div class="std-block">
            <h4>软技能</h4>
            <span v-for="s in current.softSkills" :key="s" class="ent-tag" style="margin: 0 6px 6px 0">{{ s }}</span>
          </div>

          <div class="std-block">
            <h4>证书要求</h4>
            <span v-for="c in current.certificates" :key="c.name" class="ent-tag ent-tag--warning" style="margin: 0 6px 6px 0">
              {{ c.name }} · {{ c.level }}
            </span>
          </div>

          <div class="std-block">
            <h4>能力成长路径</h4>
            <el-timeline>
              <el-timeline-item v-for="p in current.growthPath" :key="p.level" :timestamp="`${p.level} · ${p.title}`" placement="top">
                {{ p.requirement }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </template>
      </section>

      <!-- 右侧：能力图谱与版本 -->
      <aside class="ent-card std-right">
        <div class="std-right__head">
          <h4><i class="fa fa-share-alt" style="color: #13c2c2"></i> 岗位能力图谱</h4>
          <el-switch v-model="showDiff" active-text="标准对比" inline-prompt />
        </div>
        <div ref="graphRef" class="graph-box"></div>
        <p class="graph-tip">提示：拖拽节点可调整布局，滚轮缩放，点击技能节点可下钻查看关联岗位。</p>

        <div class="std-block" v-if="current">
          <h4>版本变化</h4>
          <el-timeline>
            <el-timeline-item
              v-for="v in current.versions"
              :key="v.version"
              :timestamp="v.date"
              :type="v.version === activeVersion ? 'primary' : ''"
              @click="activeVersion = v.version"
            >
              <span class="version-item" :class="{ active: v.version === activeVersion }">
                <strong>v{{ v.version }}</strong> · {{ v.note }}
              </span>
            </el-timeline-item>
          </el-timeline>
        </div>

        <div class="std-block" v-if="current">
          <h4>数据来源</h4>
          <ul class="src-list">
            <li v-for="(s, i) in current.sources" :key="i"><i class="fa fa-link"></i> {{ s }}</li>
          </ul>
        </div>
      </aside>
    </div>

    <!-- 技能下钻弹窗 -->
    <el-dialog v-model="drillVisible" :title="`技能「${drillSkill}」关联岗位`" width="420px">
      <ul class="drill-list">
        <li v-for="j in drillJobs" :key="j">{{ j }}</li>
      </ul>
      <el-empty v-if="!drillJobs.length" description="暂无关联岗位" :image-size="60" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick, watch } from "vue";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getJobStandards, getAbilityGraph, createEnterpriseVersion } from "@/api/enterprise/abilityStandards";

const loading = ref(true);
const standards = ref([]);
const graph = ref(null);
const current = ref(null);
const keyword = ref("");
const industryFilter = ref([]);
const levelFilter = ref([]);
const activeVersion = ref("");
const showDiff = ref(false);
const graphRef = ref(null);
let chart = null;

const drillVisible = ref(false);
const drillSkill = ref("");
const drillJobs = ref([]);

const industries = computed(() => [...new Set(standards.value.map((s) => s.industry))]);
const levels = ["初级", "中级", "高级", "专家"];

const typeText = (t) => ({ existing: "存量", emerging: "新兴", custom: "自定义" }[t] || t);
const typeTagClass = (t) => ({ existing: "", emerging: "ent-tag--accent", custom: "ent-tag--primary" }[t] || "");

// 过滤后的岗位
const filtered = computed(() =>
  standards.value.filter((s) => {
    if (keyword.value && !s.name.includes(keyword.value)) return false;
    if (industryFilter.value.length && !industryFilter.value.includes(s.industry)) return false;
    if (levelFilter.value.length && !levelFilter.value.includes(s.level)) return false;
    return true;
  })
);

// 岗位树：行业 → 技术栈 → 岗位
const treeData = computed(() => {
  const map = {};
  filtered.value.forEach((s) => {
    map[s.industry] = map[s.industry] || {};
    map[s.industry][s.stack] = map[s.industry][s.stack] || [];
    map[s.industry][s.stack].push({ id: s.id, label: s.name, jobType: s.type, isJob: true });
  });
  return Object.keys(map).map((ind) => ({
    id: `ind-${ind}`,
    label: ind,
    children: Object.keys(map[ind]).map((stack) => ({
      id: `stack-${ind}-${stack}`,
      label: stack,
      children: map[ind][stack],
    })),
  }));
});

const onNodeClick = (node) => {
  if (node.isJob) {
    current.value = standards.value.find((s) => s.id === node.id);
    activeVersion.value = current.value?.versions?.[current.value.versions.length - 1]?.version || "";
    nextTick(renderGraph);
  }
};

const loadData = async () => {
  loading.value = true;
  try {
    const [list, g] = await Promise.all([getJobStandards(), getAbilityGraph()]);
    standards.value = list;
    graph.value = g;
    if (list.length) {
      current.value = list.find((s) => s.type === "emerging") || list[0];
      activeVersion.value = current.value.versions[current.value.versions.length - 1].version;
    }
    await nextTick();
    renderGraph();
  } finally {
    loading.value = false;
  }
};

const renderGraph = () => {
  if (!graphRef.value || !graph.value) return;
  if (chart) chart.dispose();
  chart = echarts.init(graphRef.value);
  const colors = ["#409eff", "#13c2c2", "#e6a23c"];
  chart.setOption({
    tooltip: {},
    legend: [{ data: graph.value.categories.map((c) => c.name), bottom: 0 }],
    series: [{
      type: "graph",
      layout: "force",
      roam: true,
      draggable: true,
      label: { show: true, position: "right", fontSize: 11 },
      force: { repulsion: 180, edgeLength: 90 },
      categories: graph.value.categories,
      data: graph.value.nodes.map((n) => ({
        id: n.id, name: n.name, category: n.category,
        symbolSize: 14 + n.value / 6,
        itemStyle: { color: colors[n.category] },
      })),
      links: graph.value.links.map((l) => ({
        source: l.source, target: l.target,
        lineStyle: {
          color: l.relation === "require" ? "#409eff" : "#c0c4cc",
          width: l.relation === "require" ? 2 : 1,
          type: l.relation === "prefer" ? "dashed" : "solid",
        },
      })),
    }],
  });
  // 点击技能节点下钻
  chart.off("click");
  chart.on("click", (params) => {
    if (params.dataType === "node" && String(params.data.id).startsWith("s-")) {
      drillSkill.value = params.data.name;
      const related = graph.value.links
        .filter((l) => l.target === params.data.id)
        .map((l) => graph.value.nodes.find((n) => n.id === l.source))
        .filter((n) => n && String(n.id).startsWith("n-"))
        .map((n) => n.name);
      drillJobs.value = [...new Set(related)];
      drillVisible.value = true;
    }
  });
};

const createVersion = async () => {
  if (!current.value) return;
  await createEnterpriseVersion(current.value.id);
  ElMessage.success(`已基于「${current.value.name}」创建企业版本，可在岗位智能优化中编辑`);
};

const resize = () => chart && chart.resize();

watch(showDiff, (val) => {
  ElMessage.info(val ? "已开启全局标准与企业标准差异对比" : "已关闭差异对比");
});

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  if (chart) chart.dispose();
});
</script>

<style scoped lang="scss">
.std-layout {
  display: grid;
  grid-template-columns: 20% 45% 35%;
  gap: 16px;
  align-items: start;
}
.std-left {
  position: sticky;
  top: 80px;
}
.std-filter {
  margin: 14px 0;
}
.std-filter__label {
  margin: 0 0 6px;
  font-weight: 700;
  font-size: 13px;
  color: #1f2d3d;
}
.std-filter :deep(.el-checkbox) {
  display: block;
  margin: 0 0 2px;
}
.tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}
.std-mid__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}
.std-mid__head h2 {
  margin: 0 0 8px;
  font-size: 18px;
}
.std-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.std-desc {
  color: #64748b;
  line-height: 1.7;
  margin: 12px 0;
}
.std-block {
  margin-top: 20px;
}
.std-block h4 {
  margin: 0 0 12px;
  font-size: 14px;
  color: #1f2d3d;
  border-left: 3px solid #409eff;
  padding-left: 8px;
}
.std-resp {
  margin: 0;
  padding-left: 18px;
  color: #475569;
  line-height: 1.9;
}
.std-skill {
  margin-bottom: 10px;
}
.std-skill__name {
  display: block;
  font-size: 13px;
  margin-bottom: 2px;
}
.std-skill__name em {
  color: #909399;
  font-style: normal;
}
.std-right {
  position: sticky;
  top: 80px;
}
.std-right__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.std-right__head h4 {
  margin: 0;
  font-size: 14px;
}
.graph-box {
  width: 100%;
  height: 320px;
}
.graph-tip {
  font-size: 12px;
  color: #909399;
  margin: 4px 0 0;
}
.version-item {
  cursor: pointer;
  font-size: 13px;
}
.version-item.active {
  color: #409eff;
}
.src-list {
  margin: 0;
  padding-left: 4px;
  list-style: none;
  color: #64748b;
  font-size: 13px;
  line-height: 1.9;
}
.drill-list {
  padding-left: 18px;
  line-height: 2;
}
@media (max-width: 1100px) {
  .std-layout {
    grid-template-columns: 1fr;
  }
  .std-left,
  .std-right {
    position: static;
  }
}
</style>
