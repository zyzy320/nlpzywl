<template>
  <header class="agent-hero" :class="`agent-hero--${theme}`">
    <div class="agent-hero__crumb">
      <router-link :to="backPath"><i class="fas fa-arrow-left"></i> 智能体广场</router-link>
      <span>/</span><span>{{ title }}</span>
    </div>
    <div class="agent-hero__main">
      <span class="agent-hero__icon"><i :class="icon"></i></span>
      <div><div class="agent-hero__title"><h1>{{ title }}</h1><span><b></b>运行中</span></div><p>{{ description }}</p></div>
    </div>
    <div class="agent-hero__meta">
      <span><i class="fas fa-shield-halved"></i> 业务数据只读分析</span>
      <span><i class="fas fa-list-check"></i> 结构化任务工作台</span>
      <span><i class="fas fa-user-check"></i> 写操作需人工确认</span>
    </div>
  </header>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  description: { type: String, required: true },
  icon: { type: String, default: "fas fa-robot" },
  theme: { type: String, default: "career" },
  backPath: { type: String, required: true },
});
</script>

<style scoped>
.agent-hero { position: relative; padding: 27px 30px 25px; overflow: hidden; color: #fff; background: linear-gradient(120deg, #176b7d, #218f9e); border-radius: 20px; box-shadow: 0 14px 34px rgba(20, 93, 109, .18); }
.agent-hero::after { position: absolute; right: -55px; bottom: -95px; width: 290px; height: 210px; content: ""; background: radial-gradient(circle, rgba(255,255,255,.22), transparent 68%); }
.agent-hero--recruitment { background: linear-gradient(120deg, #294a73, #3e72a9); box-shadow: 0 14px 34px rgba(38, 74, 118, .18); }
.agent-hero--trend { background: linear-gradient(120deg, #51447d, #7867a8); box-shadow: 0 14px 34px rgba(76, 62, 119, .18); }
.agent-hero__crumb { display: flex; align-items: center; gap: 8px; margin-bottom: 20px; color: rgba(255,255,255,.75); font-size: 12px; }
.agent-hero__crumb a { color: #fff; text-decoration: none; }
.agent-hero__crumb i { margin-right: 5px; }
.agent-hero__main { position: relative; z-index: 1; display: flex; align-items: center; gap: 17px; }
.agent-hero__icon { display: grid; place-items: center; flex: 0 0 auto; width: 58px; height: 58px; font-size: 25px; background: rgba(255,255,255,.17); border: 1px solid rgba(255,255,255,.28); border-radius: 17px; }
.agent-hero__title { display: flex; align-items: center; gap: 13px; }
.agent-hero h1 { margin: 0; font-size: clamp(24px, 3vw, 32px); letter-spacing: -.5px; }
.agent-hero__title span { display: flex; align-items: center; gap: 6px; padding: 5px 9px; font-size: 11px; font-weight: 700; background: rgba(13, 48, 56, .23); border-radius: 999px; }
.agent-hero__title b { width: 7px; height: 7px; background: #7ef1c0; border-radius: 50%; box-shadow: 0 0 0 4px rgba(126,241,192,.14); }
.agent-hero__main p { max-width: 760px; margin: 7px 0 0; color: rgba(255,255,255,.82); font-size: 14px; line-height: 1.7; }
.agent-hero__meta { position: relative; z-index: 1; display: flex; flex-wrap: wrap; gap: 16px; margin-top: 20px; padding-top: 16px; color: rgba(255,255,255,.78); font-size: 12px; border-top: 1px solid rgba(255,255,255,.17); }
.agent-hero__meta span { display: flex; align-items: center; gap: 7px; }
@media (max-width: 680px) { .agent-hero { padding: 22px 19px; border-radius: 0 0 18px 18px; } .agent-hero__main { align-items: flex-start; } .agent-hero__title { align-items: flex-start; flex-direction: column; gap: 6px; } .agent-hero__meta { gap: 9px; flex-direction: column; } }
</style>
