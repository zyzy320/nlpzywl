<template>
  <section class="skill-section">
    <div class="section-head">
      <div>
        <span>SKILL LIBRARY</span>
        <h2>技能列表</h2>
        <p>{{ summaryText }}</p>
      </div>
      <div class="legend"><i></i>{{ scope === 'ALL' ? '全部简历已汇总' : '当前简历已解析' }}</div>
    </div>

    <div class="category-tabs">
      <button
        v-for="item in categories"
        :key="item"
        type="button"
        :class="{ active: item === category }"
        @click="$emit('category-change', item)"
      >{{ item }}</button>
    </div>

    <div v-loading="loading" class="skill-table">
      <div class="table-head">
        <span>技能名称</span><span>技能分类</span><span>技能来源</span>
        <span>简历覆盖</span><span>画像占比</span><span>技能证据</span>
      </div>
      <div v-for="skill in rows" :key="skill.key" class="table-row">
        <b>{{ skill.name }}</b>
        <span>{{ skill.category }}</span>
        <span class="source">{{ scope === 'ALL' ? '全部简历汇总' : '当前结构化简历' }}</span>
        <span>{{ skill.resumeCount }} / {{ skill.resumeTotal }} 份</span>
        <span>{{ skill.coverageRate }}%</span>
        <button type="button" @click="$emit('evidence', skill)">查看证据</button>
      </div>
      <el-empty v-if="!loading && !rows.length" description="当前筛选条件下暂无技能" />
    </div>

    <div class="pagination-bar">
      <span>共 {{ total }} 条技能</span>
      <el-pagination
        background
        :current-page="pageNum"
        :page-size="pageSize"
        :page-sizes="[5, 10, 20]"
        layout="sizes, prev, pager, next"
        :total="total"
        @update:current-page="$emit('page-change', $event)"
        @update:page-size="$emit('page-size-change', $event)"
      />
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  rows: { type: Array, default: () => [] },
  categories: { type: Array, default: () => ['全部'] },
  category: { type: String, default: '全部' },
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 5 },
  scope: { type: String, default: 'SINGLE' },
  resumeCount: { type: Number, default: 1 },
  loading: { type: Boolean, default: false },
});

defineEmits(['category-change', 'page-change', 'page-size-change', 'evidence']);

const summaryText = computed(() => props.scope === 'ALL'
  ? `当前共 ${props.total} 项去重技能，汇总自全部 ${props.resumeCount} 份结构化简历。`
  : `当前共 ${props.total} 项技能，全部来自当前结构化简历。`);
</script>

<style scoped>
.skill-section { padding: 22px; background: #fff; border: 1px solid #dfeaec; border-radius: 15px; box-shadow: 0 7px 22px rgba(23,70,83,.05); }
.section-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; }
.section-head > div > span { color: #0e8297; font-size: 12px; font-weight: 700; }
.section-head h2 { margin: 5px 0; font-size: 24px; }
.section-head p { margin: 0; color: #71858e; }
.legend { color: #71858e; font-size: 12px; white-space: nowrap; }
.legend i { display: inline-block; width: 8px; height: 8px; margin-right: 6px; background: #179a68; border-radius: 50%; }
.category-tabs { display: flex; gap: 7px; margin: 20px 0; overflow-x: auto; }
.category-tabs button { flex: 0 0 auto; padding: 9px 13px; color: #526c77; background: #eef4f5; border: 0; border-radius: 8px; cursor: pointer; white-space: nowrap; }
.category-tabs button.active { color: #fff; background: #0e8297; }
.skill-table { min-height: 180px; overflow-x: auto; }
.table-head,.table-row { display: grid; grid-template-columns: 1.25fr .9fr 1.1fr .75fr .75fr .7fr; gap: 12px; align-items: center; min-width: 980px; padding: 13px 16px; }
.table-head { color: #71858e; background: #f3f8f9; border-radius: 9px; font-size: 12px; }
.table-row { min-height: 66px; border-bottom: 1px solid #edf2f3; }
.table-row b { overflow-wrap: anywhere; font-size: 14px; }
.table-row span { color: #405d69; }
.table-row .source { color: #687e88; }
.table-row button { padding: 7px 10px; color: #087b8f; background: #fff; border: 1px solid #a4d4db; border-radius: 7px; cursor: pointer; }
.pagination-bar { display: flex; align-items: center; justify-content: space-between; gap: 18px; margin-top: 18px; padding-top: 16px; color: #728891; border-top: 1px solid #edf2f3; font-size: 13px; }
@media (max-width: 650px) {
  .section-head,.pagination-bar { align-items: flex-start; flex-direction: column; }
  .pagination-bar :deep(.el-pagination) { flex-wrap: wrap; }
}
</style>
