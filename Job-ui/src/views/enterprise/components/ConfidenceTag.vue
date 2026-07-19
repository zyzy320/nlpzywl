<template>
  <!-- 置信度标签：<0.7 标黄提示人工复核 -->
  <span class="conf-tag" :class="level">
    <i class="fa" :class="level === 'low' ? 'fa-exclamation-triangle' : 'fa-shield'"></i>
    可信度 {{ percent }}%
    <em v-if="level === 'low'">建议人工复核</em>
  </span>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  // 传入 0-1 的小数或 0-100 的整数均可
  value: { type: Number, default: 0 },
});

const percent = computed(() => {
  const v = props.value <= 1 ? props.value * 100 : props.value;
  return Math.round(v);
});

const level = computed(() => {
  const v = props.value <= 1 ? props.value : props.value / 100;
  if (v < 0.7) return "low";
  if (v < 0.85) return "mid";
  return "high";
});
</script>

<style scoped>
.conf-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  padding: 1px 8px;
  border-radius: 10px;
}
.conf-tag.high {
  background: #f0f9eb;
  color: #67c23a;
}
.conf-tag.mid {
  background: #ecf5ff;
  color: #409eff;
}
.conf-tag.low {
  background: #fdf6ec;
  color: #e6a23c;
}
.conf-tag em {
  font-style: normal;
  font-weight: 700;
}
</style>
