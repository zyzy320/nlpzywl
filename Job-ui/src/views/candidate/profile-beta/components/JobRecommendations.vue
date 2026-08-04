<template>
  <section id="beta-emerging-jobs" class="recommendations">
    <div class="section-head">
      <div>
        <span>EMERGING JOBS</span>
        <h2>岗位推荐</h2>
        <p>岗位来自岗位库，匹配度按当前结构化简历技能与岗位技能标签计算。</p>
      </div>
      <router-link to="/jobs">查看全部岗位</router-link>
    </div>

    <div class="recommend-switch" role="tablist">
      <button type="button" :class="{ active: activeType === 'regular' }" @click="selectType('regular')">普通岗位</button>
      <button type="button" :class="{ active: activeType === 'emerging' }" @click="selectType('emerging')">
        <i class="fas fa-star"></i> 新兴岗位
      </button>
    </div>
    <h3 class="module-title">{{ activeType === 'regular' ? '普通岗位' : '新兴岗位' }}</h3>

    <div v-loading="loading" class="job-grid">
      <article
        v-for="job in displayedJobs"
        :key="job.id"
        role="link"
        tabindex="0"
        @click="openJobList(job)"
        @keydown.enter="openJobList(job)"
      >
        <header><span>{{ job.tag }}</span><em>新兴度 {{ job.emergingScore }}</em></header>
        <h3>{{ job.title }}<i v-if="job.emergingScore >= 80" class="fas fa-fire trend-fire"></i></h3>
        <p>{{ job.reason }}</p>
        <b class="match-percent">{{ job.match }}%</b>
        <div class="job-match-wrap">
          <button
            type="button"
            class="job-match-btn"
            @click.stop="openJobList(job)"
          >查看岗位内容</button>
        </div>
      </article>
      <el-empty v-if="!loading && !displayedJobs.length" description="当前分类暂无推荐岗位" />
    </div>

    <button v-if="currentJobs.length > 3" type="button" class="recommend-expand" @click="expanded = !expanded">
      <i class="fas" :class="expanded ? 'fa-angle-up' : 'fa-angle-down'"></i>
      {{ expanded ? '收起岗位' : '展开更多岗位' }}
    </button>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

const props = defineProps({
  jobs: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
});

const activeType = ref('regular');
const expanded = ref(false);
const currentJobs = computed(() => props.jobs.filter((job) => activeType.value === 'emerging'
  ? Number(job.emergingScore || 0) >= 70
  : Number(job.emergingScore || 0) < 70));
const displayedJobs = computed(() => expanded.value ? currentJobs.value : currentJobs.value.slice(0, 3));

function selectType(type) {
  activeType.value = type;
  expanded.value = false;
}

function openJobList(job) {
  const orderedIds = currentJobs.value
    .slice(0, 9)
    .map((item) => item.id)
    .filter((id) => id !== null && id !== undefined);

  router.push({
    path: '/jobs',
    query: {
      jobId: job.id,
      from: 'profile-beta',
      recommendationType: activeType.value,
      recommendationOrder: orderedIds.join(','),
    },
  });
}
</script>

<style scoped>
.recommendations { padding: 22px; background: #fff; border: 1px solid #d6e8eb; border-radius: 15px; box-shadow: 0 7px 22px rgba(23,70,83,.06); }
.section-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 20px; }
.section-head span { color: #0e8297; font-size: 12px; font-weight: 700; }
.section-head h2 { margin: 5px 0; font-size: 24px; }
.section-head p { margin: 0; color: #71858e; line-height: 1.6; }
.section-head a { color: #0e8297; font-weight: 700; text-decoration: none; white-space: nowrap; }
.recommend-switch { display: flex; gap: 8px; width: fit-content; margin-top: 20px; padding: 5px; background: #e9f5f6; border-radius: 10px; }
.recommend-switch button { padding: 9px 16px; color: #5c747d; background: transparent; border: 0; border-radius: 7px; font-weight: 700; cursor: pointer; }
.recommend-switch button.active { color: #fff; background: #0e8297; box-shadow: 0 3px 8px rgba(14,130,151,.2); }
.module-title { margin: 25px 0 0; padding-left: 10px; color: #28515d; border-left: 4px solid #0e8297; font-size: 16px; }
.job-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; min-height: 160px; margin-top: 16px; }
.job-grid article { position: relative; display: flex; flex-direction: column; min-height: 276px; padding: 18px; background: linear-gradient(145deg,#f5fbfc,#eaf6f7); border: 1px solid #d5e9ec; border-radius: 12px; cursor: pointer; }
.job-grid article:focus-visible { outline: 3px solid rgba(14,130,151,.28); outline-offset: 2px; }
.job-grid article > header { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.job-grid header span { padding: 5px 8px; color: #08798c; background: #dff5f7; border-radius: 6px; font-size: 11px; }
.job-grid header em { color: #159463; font-size: 12px; font-style: normal; font-weight: 800; }
.job-grid h3 { margin: 16px 0 8px; font-size: 18px; }
.trend-fire { margin-left: 8px; color: #f59e0b; }
.job-grid p { margin: 0 0 50px; color: #657b85; line-height: 1.65; }
.match-percent { position: absolute; right: 18px; bottom: 61px; color: #0e8297; font-size: 20px; }
.job-match-wrap { margin-top: auto; }
.job-match-btn { display: block; width: 100%; padding: 10px; color: #fff; background: rgba(14,130,151,.85); border: 0; border-radius: 8px; font-size: 14px; font-weight: 700; text-align: center; cursor: pointer; }
.job-match-btn:hover { background: #3db8ca; }
.recommend-expand { display: flex; align-items: center; justify-content: center; gap: 8px; width: 190px; padding: 10px 18px; margin: 18px auto 2px; color: #0e8297; font-weight: 700; cursor: pointer; background: #e9f5f6; border: 1px solid #cfe7ea; border-radius: 9px; }
@media (max-width: 900px) { .job-grid { grid-template-columns: 1fr; } .job-grid article { min-height: 0; } }
@media (max-width: 600px) { .section-head { flex-direction: column; } }
</style>
