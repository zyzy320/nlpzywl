<template>
  <section class="graph-panel">
    <header><h2>个人技能关系图谱</h2><span>技能关联与能力辐射</span></header>
    <div v-if="skills.length" ref="chartRef" class="graph"></div>
    <el-empty v-else description="当前画像范围暂无技能" />
  </section>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import * as echarts from 'echarts';

const props = defineProps({ skills: { type: Array, default: () => [] } });
const chartRef = ref();
let chart;

const palette = ['#0e8297', '#5e6bd7', '#22a778', '#eca33e', '#4ba3e3', '#a766cf', '#53a7a0'];

function renderGraph() {
  if (!chartRef.value || !props.skills.length) return;
  if (!chart) chart = echarts.init(chartRef.value);
  const visibleSkills = props.skills.slice(0, 48);
  const categoryNames = [...new Set(visibleSkills.map((skill) => skill.category))];
  const chartCategories = ['个人技能', ...categoryNames];
  const categoryIndex = new Map(chartCategories.map((name, index) => [name, index]));
  const grouped = new Map(categoryNames.map((name) => [name, []]));
  visibleSkills.forEach((skill) => grouped.get(skill.category)?.push(skill));
  const categoryNodes = categoryNames.map((name) => ({
    name,
    symbolSize: 36 + Math.min(24, (grouped.get(name)?.length || 0) * 2),
    category: categoryIndex.get(name),
  }));
  const skillNodes = visibleSkills.map((skill) => ({
    name: skill.name,
    symbolSize: 22 + Math.min(14, Number(skill.resumeCount || 1) * 3),
    category: categoryIndex.get(skill.category),
    value: skill.resumeCount,
  }));

  chart.setOption({
    color: palette,
    tooltip: {
      formatter: (params) => params.dataType === 'edge'
        ? `${params.data.source} → ${params.data.target}`
        : `${params.name}${params.data.value ? `<br/>覆盖 ${params.data.value} 份简历` : ''}`,
    },
    legend: { data: chartCategories, bottom: 2, type: 'scroll' },
    series: [{
      type: 'graph',
      layout: 'force',
      roam: true,
      draggable: true,
      animationDurationUpdate: 450,
      categories: chartCategories.map((name) => ({ name })),
      data: [
        { name: '个人技能', symbolSize: 60, category: 0 },
        ...categoryNodes,
        ...skillNodes,
      ],
      links: [
        ...categoryNodes.map((node) => ({ source: '个人技能', target: node.name })),
        ...visibleSkills.map((skill) => ({ source: skill.category, target: skill.name })),
      ],
      force: { repulsion: 230, edgeLength: [70, 125], gravity: 0.08, friction: 0.6 },
      label: { show: true, color: '#284956', fontSize: 11 },
      lineStyle: { color: '#bfd5d9' },
      emphasis: { focus: 'adjacency', lineStyle: { width: 3 } },
    }],
  }, true);
}

function resize() { chart?.resize(); }

watch(() => props.skills, async () => {
  await nextTick();
  if (!props.skills.length) {
    chart?.dispose();
    chart = undefined;
    return;
  }
  renderGraph();
}, { deep: true });

onMounted(async () => {
  await nextTick();
  renderGraph();
  window.addEventListener('resize', resize);
});

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize);
  chart?.dispose();
});
</script>

<style scoped>
.graph-panel { padding: 19px 19px 12px; background: #fff; border: 1px solid #dfeaec; border-radius: 15px; box-shadow: 0 7px 22px rgba(23,70,83,.05); }
header { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
header h2 { margin: 0; font-size: 18px; }
header span { color: #82959d; font-size: 12px; }
.graph { width: 100%; max-width: 1080px; height: 420px; margin: 0 auto; }
@media (max-width: 600px) { .graph { height: 340px; } }
</style>
