<template>
  <section class="timeline-panel">
    <header>
      <h2><i class="fas fa-route"></i>职业经历轨迹</h2>
      <span>按时间倒序</span>
    </header>
    <div v-if="items.length" class="timeline">
      <div v-for="(item, index) in items" :key="timelineKey(item, index)" :class="['time-item', { project: item.entryType === 'PROJECT' }]">
        <div class="time">{{ item.startDate || '时间待完善' }}<br />{{ item.endDate || '' }}</div>
        <i class="node"></i>
        <div class="job">
          <div class="job-title">
            <h3>{{ item.position || (item.entryType === 'PROJECT' ? '核心项目' : '工作经历') }}</h3>
            <span>{{ item.entryType === 'PROJECT' ? '核心项目' : '工作经历' }}</span>
          </div>
          <div v-if="item.company" class="company">{{ item.company }}</div>
          <p>{{ item.description || '该段经历暂未填写详细说明。' }}</p>
          <small v-if="item.sourceResumeNames?.length > 1">汇总自 {{ item.sourceResumeNames.length }} 份简历</small>
        </div>
      </div>
    </div>
    <el-empty v-else description="暂未解析到工作经历或核心项目" />
  </section>
</template>

<script setup>
defineProps({ items: { type: Array, default: () => [] } });
const timelineKey = (item, index) => `${item.startDate}-${item.company}-${item.position}-${index}`;
</script>

<style scoped>
.timeline-panel { min-height: 370px; padding: 22px 24px; background: #fff; border: 1px solid #dfeaec; border-radius: 15px; box-shadow: 0 7px 22px rgba(23,70,83,.05); }
header { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
header h2 { display: flex; align-items: center; gap: 10px; margin: 0; font-size: 18px; }
header h2 i { display: grid; place-items: center; width: 34px; height: 34px; color: #0e8297; background: #e7f7f8; border-radius: 9px; font-size: 15px; }
header span { color: #82959d; font-size: 12px; }
.timeline { position: relative; display: grid; gap: 22px; margin-top: 22px; }
.timeline::before { content: ''; position: absolute; top: 12px; bottom: 15px; left: 132px; width: 2px; background: #e4ebf1; }
.time-item { position: relative; display: grid; grid-template-columns: 112px 18px minmax(0,1fr); gap: 12px; min-height: 78px; }
.time { padding-top: 1px; color: #7890a9; font-size: 13px; line-height: 1.7; }
.node { position: relative; z-index: 1; width: 13px; height: 13px; margin-top: 5px; background: #6671e8; border: 3px solid #fff; border-radius: 50%; box-shadow: 0 0 0 4px #e1e4ff; }
.time-item.project .node { background: #0e8297; box-shadow: 0 0 0 4px #dff3f5; }
.job-title { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; margin-bottom: 5px; }
.job-title h3 { margin: 0; font-size: 17px; }
.job-title span { padding: 3px 7px; color: #5663e7; background: #eef0ff; border-radius: 4px; font-size: 10px; font-weight: 700; }
.time-item.project .job-title span { color: #0e7688; background: #e5f5f7; }
.company { color: #5663e7; font-size: 14px; font-weight: 700; }
.time-item.project .company { color: #0e8297; }
.job p { margin: 8px 0 0; color: #647b89; line-height: 1.65; }
.job small { display: block; margin-top: 6px; color: #93a3aa; }
@media (max-width: 600px) {
  .timeline-panel { padding: 18px 16px; }
  .timeline::before { left: 84px; }
  .time-item { grid-template-columns: 65px 15px minmax(0,1fr); gap: 8px; }
  .job p { font-size: 13px; }
}
</style>
