<template>
  <div class="profile-beta-page">
    <CandidateNavbar />
    <main ref="mainRef" v-loading="initialLoading">
      <ProfileHero
        :overview="overview"
        :model-value="selection"
        :loading="initialLoading"
        @update:model-value="changeScope"
      />

      <section class="profile-actions">
        <div>
          <b>个人画像已生成</b>
          <p>{{ scopeDescription }}</p>
        </div>
        <button type="button" @click="generateResume">
          <i class="fas fa-file-pen"></i> 根据画像生成完整简历
        </button>
      </section>

      <ProfileOverview
        :info="overview.basicInfo"
        :education="overview.education"
        :certifications="overview.certifications"
      />
      <JobRecommendations :jobs="recommendations" :loading="recommendationLoading" />
      <CareerTimeline :items="overview.timeline" />
      <SkillGraph :skills="overview.graphSkills" />
      <SkillTable
        :rows="skillPage.rows"
        :categories="skillPage.categories"
        :category="activeCategory"
        :total="Number(skillPage.total || 0)"
        :page-num="Number(skillPage.pageNum || pageNum)"
        :page-size="Number(skillPage.pageSize || pageSize)"
        :scope="scope"
        :resume-count="Number(overview.resumeCount || 0)"
        :loading="skillLoading"
        @category-change="changeCategory"
        @page-change="changePage"
        @page-size-change="changePageSize"
        @evidence="showEvidence"
      />
    </main>

    <el-dialog v-model="evidenceVisible" :title="evidence.skillName || '技能证据'" width="min(560px, 92vw)">
      <div v-loading="evidenceLoading" class="evidence-list">
        <article v-for="item in evidence.evidence || []" :key="item.resumeName">
          <i class="fas fa-file-lines"></i>
          <div><b>{{ item.resumeName }}</b><p>{{ item.excerpt }}</p></div>
        </article>
        <el-empty v-if="!evidenceLoading && !(evidence.evidence || []).length" description="暂无可展示的技能证据" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import {
  getProfileBetaOverview,
  getProfileBetaRecommendations,
  getProfileBetaSkillEvidence,
  getProfileBetaSkills,
} from '@/api/candidate/profileBeta';
import CareerTimeline from './components/CareerTimeline.vue';
import JobRecommendations from './components/JobRecommendations.vue';
import ProfileHero from './components/ProfileHero.vue';
import ProfileOverview from './components/ProfileOverview.vue';
import SkillGraph from './components/SkillGraph.vue';
import SkillTable from './components/SkillTable.vue';

const router = useRouter();
const mainRef = ref();
const selection = ref('');
const overview = reactive({
  basicInfo: {}, metrics: {}, resumeOptions: [], education: [], certifications: [], timeline: [], graphSkills: [],
});
const skillPage = reactive({ rows: [], categories: ['全部'], total: 0, pageNum: 1, pageSize: 5 });
const recommendations = ref([]);
const activeCategory = ref('全部');
const pageNum = ref(1);
const pageSize = ref(5);
const initialLoading = ref(false);
const skillLoading = ref(false);
const recommendationLoading = ref(false);
const evidenceLoading = ref(false);
const evidenceVisible = ref(false);
const evidence = reactive({ skillName: '', evidence: [] });
const revealedElements = new WeakSet();
let revealObserver;
let revealMutationObserver;
let revealFrame;

const scope = computed(() => selection.value === 'ALL' ? 'ALL' : 'SINGLE');
const scopeDescription = computed(() => scope.value === 'ALL'
  ? `基于全部 ${overview.resumeCount || 0} 份简历中的技能、项目经历和职业信息生成个人画像。`
  : '基于当前简历的技能、项目经历和职业信息生成个人画像。');

function requestScope() {
  const params = { scope: scope.value };
  if (scope.value === 'SINGLE' && selection.value) params.resumeId = Number(selection.value);
  return params;
}

function assignOverview(data = {}) {
  Object.assign(overview, {
    ...data,
    basicInfo: data.basicInfo || {},
    metrics: data.metrics || {},
    resumeOptions: data.resumeOptions || [],
    education: data.education || [],
    certifications: data.certifications || [],
    timeline: data.timeline || [],
    graphSkills: data.graphSkills || [],
  });
}

async function loadOverview() {
  const response = await getProfileBetaOverview(requestScope());
  assignOverview(response.data || {});
  if (!selection.value && response.data?.selectedResumeId) selection.value = String(response.data.selectedResumeId);
}

async function loadSkills() {
  skillLoading.value = true;
  try {
    const response = await getProfileBetaSkills({
      ...requestScope(),
      category: activeCategory.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value,
    });
    Object.assign(skillPage, response.data || { rows: [], categories: ['全部'], total: 0 });
    pageNum.value = Number(skillPage.pageNum || 1);
    pageSize.value = Number(skillPage.pageSize || 5);
  } finally {
    skillLoading.value = false;
  }
}

async function loadRecommendations() {
  recommendationLoading.value = true;
  try {
    const response = await getProfileBetaRecommendations({ ...requestScope(), limit: 100 });
    recommendations.value = response.data || [];
  } finally {
    recommendationLoading.value = false;
  }
}

async function loadPage() {
  initialLoading.value = true;
  try {
    await loadOverview();
    await Promise.all([loadSkills(), loadRecommendations()]);
  } catch (error) {
    recommendations.value = [];
    Object.assign(skillPage, { rows: [], categories: ['全部'], total: 0, pageNum: 1, pageSize: 5 });
    ElMessage.error(error?.msg || error?.message || '测试版个人画像加载失败');
  } finally {
    initialLoading.value = false;
  }
}

async function changeScope(value) {
  selection.value = value;
  activeCategory.value = '全部';
  pageNum.value = 1;
  await loadPage();
}

async function changeCategory(value) {
  activeCategory.value = value;
  pageNum.value = 1;
  try { await loadSkills(); }
  catch (error) { ElMessage.error(error?.msg || error?.message || '技能分类加载失败'); }
}

async function changePage(value) {
  pageNum.value = value;
  try { await loadSkills(); }
  catch (error) { ElMessage.error(error?.msg || error?.message || '技能分页加载失败'); }
}

async function changePageSize(value) {
  pageSize.value = value;
  pageNum.value = 1;
  try { await loadSkills(); }
  catch (error) { ElMessage.error(error?.msg || error?.message || '技能分页加载失败'); }
}

async function showEvidence(skill) {
  evidenceVisible.value = true;
  evidenceLoading.value = true;
  Object.assign(evidence, { skillName: skill.name, evidence: [] });
  try {
    const response = await getProfileBetaSkillEvidence({ ...requestScope(), skillKey: skill.key });
    Object.assign(evidence, response.data || {});
  } catch (error) {
    ElMessage.error(error?.msg || error?.message || '技能证据加载失败');
  } finally {
    evidenceLoading.value = false;
  }
}

function generateResume() {
  router.push({ path: '/candidate/resume-intent', query: { job: overview.primaryTarget || '' } });
}

function setupScrollReveal() {
  if (!mainRef.value) return;

  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const elements = [
    ...mainRef.value.children,
    ...mainRef.value.querySelectorAll([
      '.overview-grid > .panel',
      '.recommendations .job-grid > article',
      '.timeline .time-item',
      '.skill-section .table-row',
    ].join(', ')),
  ];

  if (!revealObserver && !reduceMotion && 'IntersectionObserver' in window) {
    revealObserver = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        entry.target.classList.add('is-visible');
        revealObserver.unobserve(entry.target);
      });
    }, { threshold: 0.12, rootMargin: '0px 0px -8% 0px' });
  }

  elements.forEach((element, index) => {
    if (revealedElements.has(element)) return;
    revealedElements.add(element);
    element.classList.add('beta-scroll-reveal');
    element.style.setProperty('--reveal-delay', `${Math.min(index % 5, 4) * 60}ms`);

    if (reduceMotion || !revealObserver) {
      element.classList.add('is-visible');
    } else {
      revealObserver.observe(element);
    }
  });
}

function scheduleScrollReveal() {
  cancelAnimationFrame(revealFrame);
  revealFrame = requestAnimationFrame(setupScrollReveal);
}

onMounted(async () => {
  await loadPage();
  await nextTick();
  setupScrollReveal();
  revealMutationObserver = new MutationObserver(scheduleScrollReveal);
  revealMutationObserver.observe(mainRef.value, { childList: true, subtree: true });
});

onBeforeUnmount(() => {
  cancelAnimationFrame(revealFrame);
  revealMutationObserver?.disconnect();
  revealObserver?.disconnect();
});
</script>

<style scoped>
.profile-beta-page { min-height: 100vh; color: #173443; background: #f3f7f9; }
main { display: flex; flex-direction: column; gap: 18px; width: min(1280px, calc(100% - 48px)); min-height: 500px; margin: 0 auto; padding: 30px 0 60px; }
:deep(.beta-scroll-reveal) {
  opacity: 0;
  transform: translateY(28px);
  filter: blur(8px);
  transition:
    opacity .72s ease,
    transform .72s cubic-bezier(.22, 1, .36, 1),
    filter .72s ease;
  transition-delay: var(--reveal-delay, 0ms);
  will-change: opacity, transform, filter;
}
:deep(.beta-scroll-reveal.is-visible) { opacity: 1; transform: translateY(0); filter: blur(0); }
.profile-actions { display: flex; align-items: center; justify-content: space-between; gap: 20px; padding: 18px 22px; color: #fff; background: linear-gradient(120deg,#17677d,#0e8297); border-radius: 14px; }
.profile-actions b { font-size: 17px; }
.profile-actions p { margin: 5px 0 0; color: #d8f4f7; line-height: 1.6; }
.profile-actions button { flex: 0 0 auto; padding: 11px 17px; color: #0e7183; background: #fff; border: 0; border-radius: 9px; font-weight: 700; cursor: pointer; }
.evidence-list { display: grid; gap: 12px; min-height: 100px; }
.evidence-list article { display: grid; grid-template-columns: 36px minmax(0,1fr); gap: 12px; padding: 14px; background: #f4f9fa; border-radius: 10px; }
.evidence-list article > i { display: grid; place-items: center; width: 36px; height: 36px; color: #0e8297; background: #dff5f7; border-radius: 9px; }
.evidence-list b { color: #28515d; }
.evidence-list p { margin: 6px 0 0; color: #647b85; line-height: 1.65; }
@media (prefers-reduced-motion: reduce) {
  :deep(.beta-scroll-reveal) { opacity: 1; transform: none; filter: none; transition: none; }
}
@media (max-width: 760px) {
  main { width: min(100% - 28px, 1280px); padding-top: 18px; }
  .profile-actions { align-items: stretch; flex-direction: column; }
  .profile-actions button { width: 100%; }
}
</style>
