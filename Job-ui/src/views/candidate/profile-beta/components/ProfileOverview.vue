<template>
  <section class="overview-grid">
    <article class="panel">
      <header>
        <h2><i class="fas fa-user"></i>基本信息</h2>
        <span>来自结构化简历</span>
      </header>
      <div class="basic-info">
        <div><span>姓名</span><b>{{ text(info.realName) }}</b></div>
        <div><span>所在城市</span><b>{{ text(info.city) }}</b></div>
        <div><span>工作年限</span><b>{{ Number(info.workYears || 0) }} 年</b></div>
        <div><span>联系电话</span><b>{{ maskedPhone }}</b></div>
        <div><span>电子邮箱</span><b>{{ text(info.email) }}</b></div>
        <div><span>当前状态</span><b>{{ text(info.employmentStatus) }}</b></div>
      </div>
    </article>

    <article class="panel">
      <header>
        <h2><i class="fas fa-graduation-cap"></i>教育认证</h2>
        <span>学历与专业资质</span>
      </header>
      <div
        v-if="education.length || certifications.length"
        class="education-list"
        :class="{ 'education-list--single': education.length + certifications.length === 1 }"
      >
        <div v-for="item in education.slice(0, 2)" :key="`edu-${item.title}`" class="education-item">
          <i class="edu-mark">学历</i>
          <div><h3>{{ item.title }}</h3><p>{{ item.detail || '教育经历' }}</p></div>
        </div>
        <div v-for="item in certifications.slice(0, 2)" :key="`cert-${item.name}`" class="education-item certification">
          <i class="edu-mark">认证</i>
          <div><h3>{{ item.name }}</h3><p>{{ item.detail || '专业认证' }}</p></div>
        </div>
      </div>
      <el-empty v-else :image-size="58" description="暂未解析到教育或认证信息" />
    </article>
  </section>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  info: { type: Object, default: () => ({}) },
  education: { type: Array, default: () => [] },
  certifications: { type: Array, default: () => [] },
});

const text = (value) => value || '待完善';
const maskedPhone = computed(() => {
  const value = props.info.phone || '';
  return value.replace(/(\d{3})\d{4}(\d+)/, '$1****$2') || '待完善';
});
</script>

<style scoped>
.overview-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 15px; }
.panel { padding: 20px 22px; background: #fff; border: 1px solid #dfeaec; border-radius: 15px; box-shadow: 0 7px 22px rgba(23,70,83,.05); }
header { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
h2 { display: flex; align-items: center; gap: 10px; margin: 0; font-size: 18px; }
h2 i { display: grid; place-items: center; width: 34px; height: 34px; color: #0e8297; background: #e7f7f8; border-radius: 9px; font-size: 15px; }
header > span { color: #82959d; font-size: 12px; white-space: nowrap; }
.basic-info { display: grid; grid-template-columns: repeat(3, 1fr); gap: 18px 24px; margin-top: 20px; }
.basic-info span { display: block; margin-bottom: 6px; color: #8499a1; font-size: 12px; }
.basic-info b { display: block; overflow-wrap: anywhere; color: #234655; font-size: 14px; }
.education-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-top: 18px; }
.education-list--single { grid-template-columns: 1fr; }
.education-item { display: grid; grid-template-columns: 40px minmax(0, 1fr); gap: 11px; align-items: center; min-height: 76px; padding: 12px; background: #f5fafb; border: 1px solid #e4eff1; border-radius: 10px; }
.edu-mark { display: grid; place-items: center; width: 40px; height: 40px; color: #fff; background: #0e8297; border-radius: 10px; font-size: 12px; font-style: normal; font-weight: 800; }
.certification .edu-mark { background: #695bd7; }
.education-item h3 { margin: 0 0 5px; overflow-wrap: anywhere; font-size: 14px; }
.education-item p { margin: 0; color: #7b9099; font-size: 12px; line-height: 1.5; }
@media (max-width: 860px) { .overview-grid { grid-template-columns: 1fr; } }
@media (max-width: 600px) { .basic-info { grid-template-columns: 1fr 1fr; } .education-list { grid-template-columns: 1fr; } }
</style>
