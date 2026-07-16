<template>
  <div class="page"><CandidateNavbar />
    <main>
      <section class="hero"><div><span class="eyebrow">求职者端 · 第 {{ currentIndex + 1 }} 步</span><h1>{{ title }}</h1><p>{{ description }}</p></div><div class="hero-mark">{{ currentIndex + 1 }}<small>/ 8</small></div></section>
      <section class="content-grid">
        <div class="panel main-panel"><div class="panel-title"><span>✦</span><div><h2>{{ title }}工作区</h2><p>根据页面提示完成当前求职任务</p></div></div>
          <div class="task-list"><article v-for="(item,index) in items" :key="item"><span>{{ index + 1 }}</span><div><h3>{{ item }}</h3><p>{{ taskDescriptions[index] }}</p></div><b>待完成</b></article></div>
          <div class="actions"><router-link v-if="previous" :to="previous.path" class="secondary">← 上一步：{{ previous.label }}</router-link><router-link v-else to="/candidate" class="secondary">← 返回首页</router-link><router-link v-if="next" :to="next.path" class="primary">下一步：{{ next.label }} →</router-link></div>
        </div>
        <aside><div class="panel progress"><h2>求职进度</h2><div class="progress-bar"><i :style="{width: progress + '%'}"></i></div><strong>{{ progress }}%</strong><p>按导航顺序逐步完成，系统将持续完善你的求职分析结果。</p></div><div class="tip"><b>💡 小提示</b><p>你可以随时点击顶部任一功能切换页面，已填写的内容不会影响导航使用。</p></div></aside>
      </section>
    </main>
  </div>
</template>
<script setup>
import { computed } from 'vue'; import { useRoute } from 'vue-router'
import CandidateNavbar from '@/components/CandidateNavbar.vue'
const props=defineProps({title:String,description:String,items:{type:Array,default:()=>[]}}); const route=useRoute()
const steps=[['上传岗位','/candidate/jobUpload'],['岗位解析','/candidate/jobParse'],['新型岗位匹配度','/candidate/emergingJobMatch'],['个人技能画像','/candidate/skillProfile'],['目标岗位选择','/candidate/targetJob'],['人岗匹配','/candidate/jobMatch'],['差距诊断','/candidate/gapDiagnosis'],['个性化学习路线','/candidate/learningPath']].map(([label,path])=>({label,path}))
const currentIndex=computed(()=>Math.max(0,steps.findIndex(item=>item.path===route.path))); const previous=computed(()=>steps[currentIndex.value-1]); const next=computed(()=>steps[currentIndex.value+1]); const progress=computed(()=>Math.round((currentIndex.value+1)/steps.length*100))
const taskDescriptions=['查看并补充关键信息，确保分析基础准确。','完成本环节操作，获得更清晰的求职依据。','确认结果后进入下一阶段，逐步完善求职方案。']
</script>
<style scoped>
.page{min-height:100vh;background:#f3f7f9;color:#183342}.page main{max-width:1200px;margin:auto;padding:34px 24px 60px}.hero{display:flex;align-items:center;justify-content:space-between;padding:28px 32px;border-radius:18px;background:linear-gradient(120deg,#e6f7f8,#fff);border:1px solid #d8eaed}.eyebrow{color:#07849a;font-size:13px;font-weight:700}.hero h1{font-size:32px;margin:8px 0}.hero p{color:#607682;margin:0}.hero-mark{font-size:54px;color:#0e7490;font-weight:800}.hero-mark small{font-size:16px;color:#88a1ac}.content-grid{display:grid;grid-template-columns:minmax(0,1fr) 290px;gap:20px;margin-top:20px}.panel{background:#fff;border:1px solid #e1ebee;border-radius:16px;padding:24px;box-shadow:0 7px 24px rgba(23,66,80,.06)}.panel-title{display:flex;align-items:center;gap:12px}.panel-title>span{width:42px;height:42px;display:grid;place-items:center;border-radius:12px;background:#cffafe;color:#0e7490}.panel h2,.panel h3{margin:0}.panel-title p,.progress p,.tip p{color:#718590;line-height:1.7}.task-list{margin:22px 0}.task-list article{display:flex;align-items:center;gap:14px;padding:17px 4px;border-top:1px solid #edf2f4}.task-list article>span{width:30px;height:30px;display:grid;place-items:center;border-radius:9px;background:#eef9fa;color:#0e7490;font-weight:700}.task-list article div{flex:1}.task-list h3{font-size:15px}.task-list p{margin:5px 0 0;color:#7b8f99;font-size:13px}.task-list b{color:#d97706;background:#fff7ed;padding:5px 9px;border-radius:8px;font-size:12px}.actions{display:flex;justify-content:space-between;gap:12px;border-top:1px solid #edf2f4;padding-top:20px}.actions a{text-decoration:none;padding:10px 15px;border-radius:9px}.secondary{color:#42606e;background:#edf3f5}.primary{color:#fff;background:#0e7490}.progress-bar{height:8px;background:#e7eff1;border-radius:8px;overflow:hidden;margin:20px 0 8px}.progress-bar i{display:block;height:100%;background:linear-gradient(90deg,#22d3ee,#0e7490)}.progress strong{color:#0e7490;font-size:26px}.tip{margin-top:20px;padding:20px;border-radius:15px;background:#ecfeff;border:1px solid #c8f2f5}.tip b{color:#0e7490}@media(max-width:800px){.content-grid{grid-template-columns:1fr}.hero-mark{display:none}.actions{flex-direction:column}.actions a{text-align:center}}
</style>
