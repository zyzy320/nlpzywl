<template>
  <section class="agent-trace" :class="{ open: expanded }">
    <button class="agent-trace__toggle" type="button" @click="expanded = !expanded">
      <span><i class="fas fa-wand-magic-sparkles"></i> Agent 已调用 {{ items.length }} 项业务能力</span>
      <span class="agent-trace__status"><b></b>分析完成 <i :class="expanded ? 'fas fa-angle-up' : 'fas fa-angle-down'"></i></span>
    </button>
    <div v-if="expanded" class="agent-trace__steps">
      <div v-for="(item, index) in items" :key="item.tool || index" class="agent-trace__step">
        <span class="agent-trace__index"><i class="fas fa-check"></i></span>
        <div>
          <strong>{{ item.label }}</strong>
          <p>{{ item.summary }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref } from "vue";

defineProps({
  items: { type: Array, default: () => [] },
});

const expanded = ref(false);
</script>

<style scoped>
.agent-trace { margin-bottom: 18px; overflow: hidden; background: #f7fafc; border: 1px solid #dfe8ee; border-radius: 14px; }
.agent-trace__toggle { display: flex; align-items: center; justify-content: space-between; width: 100%; padding: 13px 16px; color: #355062; font: inherit; font-size: 13px; font-weight: 700; cursor: pointer; background: transparent; border: 0; }
.agent-trace__toggle > span:first-child { display: flex; align-items: center; gap: 9px; }
.agent-trace__toggle > span:first-child i { color: #14869a; }
.agent-trace__status { display: flex; align-items: center; gap: 7px; color: #66808d; font-weight: 600; }
.agent-trace__status b { width: 7px; height: 7px; background: #2eb67d; border-radius: 50%; box-shadow: 0 0 0 4px rgba(46, 182, 125, .12); }
.agent-trace__steps { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 0; padding: 2px 16px 15px; }
.agent-trace__step { display: flex; gap: 10px; min-width: 0; padding: 9px 12px; border-left: 1px solid #dce7ec; }
.agent-trace__index { display: grid; place-items: center; flex: 0 0 auto; width: 23px; height: 23px; color: #fff; font-size: 10px; background: #27a777; border-radius: 50%; }
.agent-trace__step strong { color: #263f4e; font-size: 13px; }
.agent-trace__step p { margin: 3px 0 0; color: #718693; font-size: 12px; line-height: 1.5; }
@media (max-width: 680px) { .agent-trace__status { font-size: 0; } .agent-trace__status i { font-size: 13px; } }
</style>
