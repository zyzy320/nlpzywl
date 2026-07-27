<template>
  <div class="ent-page">
    <!-- Hero Banner（全屏宽，参考北森官网） -->
    <section class="jobs-hero">
      <!-- 背景视觉层 -->
      <div class="jobs-hero__bg">
        <div class="hero-grid"></div>
        <span class="hero-bubble hero-bubble--1"></span>
        <span class="hero-bubble hero-bubble--2"></span>
        <span class="hero-bubble hero-bubble--3"></span>
        <!-- SVG 折线图 -->
        <svg class="hero-deco hero-deco--line" viewBox="0 0 240 100" fill="none">
          <polyline points="20,72 60,42 100,55 140,22 180,35 222,12" stroke="rgba(19,194,194,0.35)" stroke-width="2"/>
          <polyline points="20,88 60,68 100,74 140,48 180,56 222,38" stroke="rgba(64,158,255,0.22)" stroke-width="2"/>
          <circle cx="140" cy="22" r="3" fill="rgba(19,194,194,0.5)"/>
          <circle cx="222" cy="12" r="3" fill="rgba(19,194,194,0.5)"/>
        </svg>
        <!-- SVG 柱图 -->
        <svg class="hero-deco hero-deco--bars" viewBox="0 0 200 80">
          <rect x="6"  y="42" width="13" height="38" fill="rgba(64,158,255,0.16)" rx="2"/>
          <rect x="28" y="22" width="13" height="58" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="50" y="36" width="13" height="44" fill="rgba(64,158,255,0.13)" rx="2"/>
          <rect x="72" y="14" width="13" height="66" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="94" y="30" width="13" height="50" fill="rgba(64,158,255,0.12)" rx="2"/>
          <rect x="116" y="20" width="13" height="60" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="138" y="38" width="13" height="42" fill="rgba(64,158,255,0.1)"  rx="2"/>
          <rect x="160" y="28" width="13" height="52" fill="rgba(19,194,194,0.13)" rx="2"/>
        </svg>
        <!-- SVG 雷达图 -->
        <svg class="hero-deco hero-deco--radar" viewBox="0 0 140 140">
          <circle cx="70" cy="70" r="60" fill="none" stroke="rgba(255,255,255,0.07)"/>
          <circle cx="70" cy="70" r="42" fill="none" stroke="rgba(255,255,255,0.05)"/>
          <circle cx="70" cy="70" r="24" fill="none" stroke="rgba(255,255,255,0.04)"/>
          <line x1="10" y1="70" x2="130" y2="70" stroke="rgba(255,255,255,0.04)"/>
          <line x1="70" y1="10" x2="70" y2="130" stroke="rgba(255,255,255,0.04)"/>
          <polygon points="70,16 118,70 92,122 34,102 22,48" fill="rgba(19,194,194,0.09)" stroke="rgba(19,194,194,0.3)"/>
        </svg>
        <!-- 浮动数据 -->
        <div class="hero-deco hero-deco--numbers">
          <span style="top:14%;right:5%">10,212</span>
          <span style="top:46%;right:22%">12,202</span>
          <span style="top:26%;right:36%">21,324</span>
          <span style="top:66%;right:8%">45,012</span>
        </div>
      </div>
      <!-- 内容层 -->
      <div class="jobs-hero__inner">
        <div class="jobs-hero__text">
          <h2 class="jobs-hero__title">岗位发布中心</h2>
          <p class="jobs-hero__desc">从岗位创建、智能优化到候选人筛选，一站式管控企业招聘全流程，AI 赋能精准人岗匹配</p>
          <el-button class="hero-cta" @click="router.push('/enterprise/jobs/create')">
            <el-icon><Plus /></el-icon> 立即发布岗位
          </el-button>
        </div>
        <div class="jobs-hero__stats">
          <div class="hero-stat">
            <strong>{{ jobs.length }}</strong>
            <span>在管岗位</span>
          </div>
          <div class="hero-stat-sep"></div>
          <div class="hero-stat">
            <strong>{{ recruitingCount }}</strong>
            <span>招聘中</span>
          </div>
          <div class="hero-stat-sep"></div>
          <div class="hero-stat">
            <strong>{{ totalApplicants }}</strong>
            <span>累计应聘</span>
          </div>
        </div>
        <div class="jobs-hero__partners">
          <span class="partners-label">合作企业</span>
          <div class="partners-row">
            <span class="partner-item">字节跳动</span>
            <span class="partner-item">腾讯</span>
            <span class="partner-item">美团</span>
            <span class="partner-item">百度</span>
            <span class="partner-item">京东</span>
            <span class="partner-item">网易</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 顶栏：标题 + 发布岗位按钮（sticky 吸顶） -->
    <div class="jobs-topbar">
      <div class="jobs-topbar__info">
        <h1>岗位发布</h1>
        <span class="jobs-topbar__count">共 {{ jobs.length }} 个岗位</span>
      </div>
      <el-button
        type="primary"
        class="publish-btn"
        @click="router.push('/enterprise/jobs/create')"
      >
        <el-icon><Plus /></el-icon> 发布岗位
      </el-button>
    </div>

    <!-- 筛选标签 + 搜索栏 -->
    <div class="ent-card jobs-toolbar">
      <div class="jobs-filters">
        <button
          v-for="opt in statusOptions"
          :key="opt.value"
          class="filter-tag"
          :class="{
            'filter-tag--active': statusFilter === opt.value,
            'filter-tag--jumped': statusJumpHint === opt.value,
          }"
          @click="statusFilter = opt.value"
        >
          {{ opt.label }}
          <span class="filter-count">{{ countByStatus(opt.value) }}</span>
        </button>
      </div>
      <div class="jobs-search">
        <el-input
          v-model="keyword"
          placeholder="搜索岗位名称"
          clearable
          class="jobs-search__input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select
          v-model="deptFilter"
          placeholder="全部部门"
          clearable
          class="jobs-search__dept"
        >
          <el-option label="全部部门" value="" />
          <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
        </el-select>
      </div>
    </div>

    <!-- 岗位卡片网格 -->
    <div v-loading="loading" class="jobs-grid">
      <JobCard
        v-for="job in pagedJobs"
        :key="job.id"
        :ref="(el) => setCardRef(job.id, el)"
        :job="job"
        :focus="focusId === job.id"
        :changed="changedId === job.id ? changedAction : ''"
        @detail="(j) => router.push(`/enterprise/jobs/${j.id}`)"
        @publish="(j) => changeStatus(j, 'publish')"
        @pause="(j) => changeStatus(j, 'pause')"
        @close="(j) => changeStatus(j, 'close')"
        @candidates="viewCandidates"
        @delete="removeJob"
      />
      <div v-if="!loading && !filteredJobs.length" class="jobs-empty">
        <el-empty description="暂无符合条件的岗位" />
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="filteredJobs.length" class="jobs-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredJobs.length"
        :page-sizes="[6, 9, 12, 15]"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Search } from "@element-plus/icons-vue";
import JobCard from "@/views/enterprise/components/JobCard.vue";
import { getEnterpriseJobs, updateJobStatus, deleteJob } from "@/api/enterprise/jobs";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const jobs = ref([]);
const keyword = ref(route.query.q || "");
const statusFilter = ref(route.query.status || "");
const deptFilter = ref("");
const currentPage = ref(1);
const pageSize = ref(6);
const focusId = ref(route.query.focus || "");
const changedId = ref("");
const changedAction = ref("");
const statusJumpHint = ref(null);
const cardRefs = {};
let changedTimer = null;
let statusJumpTimer = null;

const statusOptions = [
  { label: "全部", value: "" },
  { label: "招聘中", value: "recruiting" },
  { label: "草稿", value: "draft" },
  { label: "已暂停", value: "paused" },
  { label: "已关闭", value: "closed" },
];

const departments = computed(() => [...new Set(jobs.value.map((j) => j.department))]);

const filteredJobs = computed(() =>
  jobs.value.filter((j) => {
    if (keyword.value && !j.name.includes(keyword.value)) return false;
    if (statusFilter.value && j.status !== statusFilter.value) return false;
    if (deptFilter.value && j.department !== deptFilter.value) return false;
    return true;
  })
);

const pagedJobs = computed(() =>
  filteredJobs.value.slice(
    (currentPage.value - 1) * pageSize.value,
    currentPage.value * pageSize.value
  )
);

watch([keyword, statusFilter, deptFilter], () => {
  currentPage.value = 1;
});

const countByStatus = (status) =>
  status
    ? jobs.value.filter((j) => j.status === status).length
    : jobs.value.length;

// Hero Banner 实时数据
const recruitingCount = computed(
  () => jobs.value.filter((j) => j.status === "recruiting").length
);
const totalApplicants = computed(() =>
  jobs.value.reduce((sum, j) => sum + (j.applicants || 0), 0)
);

// JobCard 是组件，function ref 拿到的是组件实例，$el 指向根 DOM
const setCardRef = (id, el) => {
  if (el) cardRefs[id] = el.$el || el;
};

const loadData = async () => {
  loading.value = true;
  try {
    jobs.value = await getEnterpriseJobs();
    if (focusId.value) {
      await nextTick();
      const el = cardRefs[focusId.value];
      if (el) el.scrollIntoView({ behavior: "smooth", block: "center" });
      setTimeout(() => (focusId.value = ""), 3000);
    }
  } finally {
    loading.value = false;
  }
};

const markChanged = (row, action) => {
  changedId.value = row.id;
  changedAction.value = action;
  clearTimeout(changedTimer);
  changedTimer = setTimeout(() => {
    changedId.value = "";
    changedAction.value = "";
  }, 2200);
};

const markStatusJump = (action) => {
  const targetStatus = {
    publish: "recruiting",
    pause: "paused",
    close: "closed",
  }[action];

  statusJumpHint.value = targetStatus || null;
  clearTimeout(statusJumpTimer);
  statusJumpTimer = setTimeout(() => {
    statusJumpHint.value = null;
  }, 2200);
};

const changeStatus = async (row, action) => {
  const labels = { publish: "发布", pause: "暂停", close: "关闭" };
  if (action === "close") {
    const ok = await ElMessageBox.confirm(
      `确认关闭岗位「${row.name}」？关闭后将停止接收简历。`,
      "提示",
      { type: "warning" }
    ).catch(() => false);
    if (!ok) return;
  }
  await updateJobStatus(row.id, action);
  if (action === "publish" && row.isDraft) {
    await loadData();
  } else {
    row.status = action === "publish" ? "recruiting" : action === "pause" ? "paused" : "closed";
  }
  markChanged(row, action);
  markStatusJump(action);
  ElMessage.success(`已${labels[action]}`);
};

const removeJob = async (row) => {
  const ok = await ElMessageBox.confirm(`确认删除岗位「${row.name}」？删除后不可恢复。`, "提示", {
    type: "warning",
  }).catch(() => false);
  if (!ok) return;
  await deleteJob(row.id);
  jobs.value = jobs.value.filter((j) => j.id !== row.id);
  ElMessage.success("已删除");
};

const viewCandidates = (row) => {
  router.push({ path: "/enterprise/talent", query: { job: row.name } });
};

onMounted(loadData);
onUnmounted(() => {
  clearTimeout(changedTimer);
  clearTimeout(statusJumpTimer);
});
</script>

<style scoped lang="scss">
/* ── Hero Banner（全屏宽，参考 PageHeader 青绿渐变） ── */
.jobs-hero {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 40%, #0f766e 100%);
  min-height: 420px;
  border: 1px solid rgba(34, 184, 199, 0.3);
  box-shadow: 0 20px 50px rgba(14, 130, 151, 0.22), 0 8px 20px rgba(14, 130, 151, 0.12);
}

/* 背景视觉层 */
.jobs-hero__bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

/* 网格底纹 */
.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 44px 44px;
}

/* 光斑（径向辉光，同 PageHeader） */
.hero-bubble {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}
.hero-bubble--1 {
  width: 320px;
  height: 320px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 65%);
  top: -80px;
  right: 3%;
}
.hero-bubble--2 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, #14b8a6 0%, transparent 65%);
  bottom: -60px;
  right: 20%;
}
.hero-bubble--3 {
  width: 180px;
  height: 180px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 65%);
  top: 30%;
  right: 40%;
}

/* SVG 数据装饰 */
.hero-deco {
  position: absolute;
  pointer-events: none;
}
.hero-deco--line {
  width: 240px;
  top: 15%;
  right: 4%;
}
.hero-deco--bars {
  width: 200px;
  bottom: 16%;
  right: 8%;
}
.hero-deco--radar {
  width: 130px;
  top: 18%;
  right: 28%;
}
.hero-deco--numbers {
  inset: 0;
}
.hero-deco--numbers span {
  position: absolute;
  font-size: 13px;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.3);
  font-family: "Courier New", monospace;
}

/* 内容层 */
.jobs-hero__inner {
  position: relative;
  z-index: 1;
  padding: 48px 48px 40px;
  display: flex;
  flex-direction: column;
  gap: 28px;
  max-width: 640px;
  min-height: 420px;
}

.jobs-hero__text {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.jobs-hero__title {
  margin: 0;
  font-size: 40px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 2px;
  line-height: 1.2;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.jobs-hero__desc {
  margin: 0;
  font-size: 16px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
  max-width: 520px;
}

.hero-cta {
  align-self: flex-start;
  margin-top: 6px;
  height: 46px;
  padding: 0 28px;
  font-weight: 600;
  font-size: 16px;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  color: #0e8297;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transition: all 0.25s ease;
}
.hero-cta:hover {
  transform: translateY(-2px);
  background: #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
  color: #0e8297;
}
.hero-cta:active {
  transform: translateY(0);
}

.jobs-hero__stats {
  display: flex;
  align-items: center;
  gap: 28px;
}
.hero-stat {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.hero-stat strong {
  font-size: 28px;
  font-weight: 800;
  color: #fff;
  line-height: 1;
}
.hero-stat span {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
}
.hero-stat-sep {
  width: 1px;
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
}

/* 合作企业 */
.jobs-hero__partners {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-top: auto;
}
.partners-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  white-space: nowrap;
}
.partners-row {
  display: flex;
  flex-wrap: wrap;
  gap: 22px;
}
.partner-item {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.6);
  transition: color 0.2s;
  cursor: default;
}
.partner-item:hover {
  color: rgba(255, 255, 255, 0.9);
}

/* ── 顶栏（sticky 吸顶） ── */
.jobs-topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 4px;
  background: rgba(245, 247, 250, 0.88);
  backdrop-filter: blur(10px);
}
.jobs-topbar__info {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.jobs-topbar__info h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #1f2d3d;
}
.jobs-topbar__count {
  font-size: 14px;
  color: #94a3b8;
}

/* ── 发布按钮（渐变主色） ── */
.publish-btn {
  font-weight: 600;
  height: 40px;
  padding: 0 20px;
  border: none;
  background: linear-gradient(135deg, #409eff 0%, #13c2c2 100%);
  box-shadow: 0 4px 12px rgba(19, 194, 194, 0.25);
  transition: all 0.25s ease;
}
.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(19, 194, 194, 0.35);
  background: linear-gradient(135deg, #66b1ff 0%, #2ddbdb 100%);
}
.publish-btn:active {
  transform: translateY(0);
}

/* ── 工具栏 ── */
.jobs-toolbar {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

/* ── 筛选标签 ── */
.jobs-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.filter-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  font-size: 14px;
  border: 1px solid #e6ebf2;
  background: #fff;
  color: #64748b;
  border-radius: 18px;
  cursor: pointer;
  transition: all 0.25s ease;
}
.filter-tag:hover {
  border-color: #409eff;
  color: #409eff;
}
.filter-tag--active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}
.filter-tag--active:hover {
  background: #337ecc;
  color: #fff;
}
.filter-tag--jumped {
  background: #ef4444;
  border-color: #ef4444;
  color: #fff;
  box-shadow: 0 8px 18px rgba(239, 68, 68, 0.28);
}
.filter-tag--jumped:hover {
  background: #dc2626;
  border-color: #dc2626;
  color: #fff;
}
.filter-count {
  font-size: 12px;
  padding: 1px 7px;
  border-radius: 10px;
  background: #f0f2f5;
  color: #64748b;
  font-weight: 600;
  transition: all 0.25s ease;
}
.filter-tag--active .filter-count {
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
}

/* ── 搜索栏 ── */
.filter-tag--jumped .filter-count {
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
}

.jobs-search {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.jobs-search__input { width: 240px; }
.jobs-search__dept { width: 180px; }

/* ── 卡片网格 ── */
.jobs-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  min-height: 200px;
}
.jobs-empty {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ── 分页 ── */
.jobs-pagination {
  display: flex;
  justify-content: center;
  padding: 8px 0 4px;
}

/* ── 响应式 ── */
@media (max-width: 1200px) {
  .jobs-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hero-deco--radar { display: none; }
}
@media (max-width: 768px) {
  .hero-deco--line,
  .hero-deco--bars,
  .hero-deco--numbers { display: none; }
  .jobs-hero__inner { padding: 32px 24px 28px; max-width: 100%; }
  .jobs-hero__title { font-size: 28px; }
  .jobs-hero__desc { font-size: 14px; }
}
@media (max-width: 640px) {
  .jobs-grid { grid-template-columns: 1fr; }
  .jobs-search__input,
  .jobs-search__dept { width: 100%; }
  .jobs-topbar {
    flex-direction: column;
    align-items: flex-start;
  }
  .jobs-hero__inner { padding: 24px 16px; min-height: 360px; }
  .jobs-hero__title { font-size: 22px; letter-spacing: 1px; }
  .jobs-hero__stats { flex-wrap: wrap; gap: 16px; }
  .hero-stat-sep { display: none; }
  .jobs-hero__partners { flex-direction: column; align-items: flex-start; gap: 8px; }
}
</style>
