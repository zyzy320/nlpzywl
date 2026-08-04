<template>
  <header class="profile-hero">
    <div class="user">
      <span class="avatar">{{ displayName[0] }}</span>
      <div class="user-copy">
        <small>PERSONAL SKILL PORTRAIT</small>
        <div class="title-line">
          <h1>{{ displayName }} · 个人技能画像</h1>
          <span class="beta-badge">测试版</span>
        </div>
      </div>
    </div>

    <div class="hero-right">
      <div class="hero-stats" aria-label="个人经历统计">
        <div><b>{{ yearsText }}</b><span>从业经验</span></div>
        <div><b>{{ metrics.experienceCount || 0 }}段</b><span>工作经历</span></div>
        <div><b>{{ metrics.projectCount || 0 }}个</b><span>核心项目</span></div>
      </div>
      <div class="resume-switch">
        <label>画像范围</label>
        <el-select :model-value="modelValue" :disabled="loading" @change="$emit('update:modelValue', $event)">
          <el-option :label="`全部简历（${overview.resumeOptions?.length || 0}份）`" value="ALL" />
          <el-option
            v-for="resume in overview.resumeOptions || []"
            :key="resume.id"
            :label="resume.name"
            :value="String(resume.id)"
          />
        </el-select>
      </div>
      <div class="updated">
        <i class="fas fa-clock"></i>
        {{ scopeText }} · 画像更新于 {{ overview.updatedAt || '暂无' }}
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  overview: { type: Object, default: () => ({}) },
  modelValue: { type: String, default: '' },
  loading: { type: Boolean, default: false },
});

defineEmits(['update:modelValue']);

const displayName = computed(() => props.overview.basicInfo?.realName || '求职者');
const metrics = computed(() => props.overview.metrics || {});
const yearsText = computed(() => `${Number(metrics.value.workYears || 0).toString()}年`);
const scopeText = computed(() => props.modelValue === 'ALL' ? '全部简历技能汇总' : '当前简历画像');
</script>

<style scoped>
.profile-hero {
  display: grid;
  grid-template-columns: minmax(360px, 1fr) auto;
  align-items: center;
  gap: 36px;
  min-height: 190px;
  padding: 25px 30px;
  background: linear-gradient(120deg, #e2f7f9, #fff);
  border: 1px solid #cee7ea;
  border-radius: 17px;
}
.user { display: flex; align-items: center; gap: 18px; min-width: 0; }
.avatar {
  display: grid; place-items: center; width: 72px; height: 72px; flex: 0 0 auto;
  color: #fff; background: #0e8297; border-radius: 20px; font-size: 29px; font-weight: 800;
}
.user-copy { min-width: 0; }
.user small { color: #0e8297; font-size: 12px; font-weight: 700; }
.title-line { display: flex; align-items: center; gap: 10px; margin-top: 7px; }
.title-line h1 { margin: 0; font-size: 31px; letter-spacing: 0; }
.beta-badge { padding: 4px 7px; color: #8a5b00; background: #fff2cc; border-radius: 5px; font-size: 11px; white-space: nowrap; }
.hero-right { display: flex; flex-direction: column; align-items: flex-end; gap: 12px; min-width: 490px; }
.hero-stats {
  display: grid; grid-template-columns: repeat(3, 1fr); width: 390px; overflow: hidden;
  background: rgba(14, 130, 151, 0.07); border: 1px solid #bcdfe4; border-radius: 13px;
}
.hero-stats > div { padding: 12px 14px; text-align: center; }
.hero-stats > div + div { border-left: 1px solid #cce7ea; }
.hero-stats b { display: block; color: #11495a; font-size: 23px; line-height: 1.15; }
.hero-stats span { display: block; margin-top: 5px; color: #6e838c; font-size: 12px; }
.resume-switch { display: flex; align-items: center; justify-content: flex-end; gap: 10px; width: 100%; }
.resume-switch label { color: #0e8297; font-size: 15px; font-weight: 700; white-space: nowrap; }
.resume-switch :deep(.el-select) { width: 390px; }
.resume-switch :deep(.el-select__wrapper) { min-height: 42px; border-radius: 7px; box-shadow: 0 0 0 1px #a9d7dd inset; }
.updated { color: #81959d; font-size: 12px; }
@media (max-width: 1050px) {
  .profile-hero { grid-template-columns: 1fr; }
  .hero-right { align-items: stretch; min-width: 0; }
  .hero-stats { width: 100%; }
  .resume-switch { justify-content: flex-start; }
  .resume-switch :deep(.el-select) { width: min(480px, 100%); }
}
@media (max-width: 760px) {
  .profile-hero { min-height: 0; padding: 20px; gap: 22px; }
  .avatar { width: 60px; height: 60px; border-radius: 17px; font-size: 24px; }
  .title-line { align-items: flex-start; flex-direction: column; gap: 6px; }
  .title-line h1 { font-size: 24px; }
  .hero-stats > div { padding: 11px 6px; }
  .hero-stats b { font-size: 19px; }
  .resume-switch { align-items: stretch; flex-direction: column; }
  .resume-switch :deep(.el-select) { width: 100%; }
}
</style>
