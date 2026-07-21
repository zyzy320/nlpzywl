<template>
  <div class="ent-page">
    <PageHeader title="岗位发布" subtitle="管理企业岗位的发布、招聘状态与候选人">
      <template #actions>
        <el-button type="primary" @click="$router.push('/enterprise/jobs/create')">
          <el-icon><Plus /></el-icon> 发布岗位
        </el-button>
      </template>
    </PageHeader>

    <!-- 筛选栏：状态分段 + 搜索 + 部门 -->
    <div class="ent-card jobs-filter">
      <el-segmented v-model="statusFilter" :options="statusOptions" />
      <div class="jobs-filter__right">
        <el-input v-model="keyword" placeholder="搜索岗位名称" clearable class="jobs-filter__search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="deptFilter" placeholder="全部部门" clearable class="jobs-filter__dept">
          <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
        </el-select>
      </div>
    </div>

    <!-- 岗位卡片网格 -->
    <div v-loading="loading" class="jobs-grid">
      <div
        v-for="job in filteredJobs"
        :key="job.id"
        :ref="(el) => setCardRef(job.id, el)"
        class="ent-card job-card"
        :class="{ 'job-card--focus': focusId === job.id }"
      >
        <div class="job-card__head">
          <router-link class="job-card__name" :to="`/enterprise/jobs/${job.id}`">{{ job.name }}</router-link>
          <span class="ent-tag" :class="statusTag(job.status)">{{ statusText(job.status) }}</span>
        </div>

        <!-- 来源标签 -->
        <div class="job-card__badges">
          <span class="src-badge" :class="`src-${job.sourceType}`">
            <el-icon><component :is="sourceIcon(job.sourceType)" /></el-icon>
            {{ sourceText(job.sourceType) }}
          </span>
          <span v-if="job.scope === 'enterprise'" class="ent-tag ent-tag--accent">企业版</span>
          <span v-else class="ent-tag ent-tag--primary">平台标准</span>
        </div>

        <!-- 定位来源提示 -->
        <div v-if="focusId === job.id" class="job-card__focus-hint">
          <el-icon><Position /></el-icon> {{ focusHint(job) }}
        </div>

        <!-- 基本信息 -->
        <div class="job-card__meta">
          <span><el-icon><OfficeBuilding /></el-icon> {{ job.department }}</span>
          <span><el-icon><Medal /></el-icon> {{ job.level }}</span>
          <span><el-icon><Location /></el-icon> {{ job.city }}</span>
          <span><el-icon><Money /></el-icon> {{ job.salary }}</span>
        </div>

        <!-- 技能标签 -->
        <div class="job-card__skills">
          <span v-for="s in job.skills" :key="s" class="ent-tag">{{ s }}</span>
        </div>

        <!-- 应聘与匹配 -->
        <div class="job-card__stat">
          <template v-if="job.status !== 'draft'">
            <div class="job-card__stat-item"><strong>{{ job.applicants }}</strong><label>应聘人数</label></div>
            <div class="job-card__stat-item"><strong>{{ job.avgMatch }}%</strong><label>平均匹配</label></div>
          </template>
          <span v-else class="job-card__draft-hint">草稿未发布 · 更新于 {{ job.updatedAt }}</span>
        </div>

        <!-- 操作栏 -->
        <div class="job-card__ops">
          <el-button link type="primary" size="small" @click="$router.push(`/enterprise/jobs/${job.id}`)">详情</el-button>
          <el-button
            v-if="job.status === 'draft' || job.status === 'paused'"
            link type="success" size="small" @click="changeStatus(job, 'publish')"
          >发布</el-button>
          <el-button
            v-if="job.status === 'recruiting'"
            link type="warning" size="small" @click="changeStatus(job, 'pause')"
          >暂停</el-button>
          <el-button
            v-if="job.status === 'recruiting' || job.status === 'paused'"
            link type="info" size="small" @click="changeStatus(job, 'close')"
          >关闭</el-button>
          <el-button
            v-if="job.status !== 'draft'"
            link type="primary" size="small" @click="viewCandidates(job)"
          >候选人</el-button>
          <el-button
            v-if="job.status === 'draft'"
            link type="danger" size="small" @click="removeJob(job)"
          >删除</el-button>
        </div>
      </div>

      <el-empty v-if="!loading && !filteredJobs.length" description="暂无符合条件的岗位" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Plus,
  Search,
  OfficeBuilding,
  Medal,
  Location,
  Money,
  EditPen,
  MagicStick,
  TrendCharts,
  Position,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getEnterpriseJobs, updateJobStatus, deleteJob } from "@/api/enterprise/jobs";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const jobs = ref([]);
const keyword = ref(route.query.q || "");
const statusFilter = ref(route.query.status || "");
const deptFilter = ref("");
const focusId = ref(route.query.focus || "");
const cardRefs = {};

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

const statusText = (s) => ({ draft: "草稿", recruiting: "招聘中", paused: "已暂停", closed: "已关闭" }[s] || s);
const statusTag = (s) =>
  ({ draft: "", recruiting: "ent-tag--success", paused: "ent-tag--warning", closed: "ent-tag--danger" }[s] || "");

// 岗位来源：手动 / AI优化 / 新兴岗位采用
const sourceText = (t) => ({ manual: "手动创建", optimization: "AI优化", emerging: "新兴岗位" }[t] || "手动创建");
const sourceIcon = (t) => ({ manual: EditPen, optimization: MagicStick, emerging: TrendCharts }[t] || EditPen);

// 定位卡片的来源提示（从优化 / 采用页跳转而来）
const focusHint = (job) =>
  ({
    optimization: "该草稿来自「岗位智能优化」，请确认内容后发布",
    emerging: "该草稿来自「新兴岗位」采用，请确认内容后发布",
  }[job.sourceType] || "已为你定位到该岗位");

const setCardRef = (id, el) => {
  if (el) cardRefs[id] = el;
};

const loadData = async () => {
  loading.value = true;
  try {
    jobs.value = await getEnterpriseJobs();
    // 从优化 / 采用页跳转而来：高亮并滚动定位
    if (focusId.value) {
      await nextTick();
      const el = cardRefs[focusId.value];
      if (el) el.scrollIntoView({ behavior: "smooth", block: "center" });
      // 3 秒后取消高亮
      setTimeout(() => (focusId.value = ""), 3000);
    }
  } finally {
    loading.value = false;
  }
};

const changeStatus = async (row, action) => {
  const labels = { publish: "发布", pause: "暂停", close: "关闭" };
  if (action === "close") {
    const ok = await ElMessageBox.confirm(`确认关闭岗位「${row.name}」？关闭后将停止接收简历。`, "提示", {
      type: "warning",
    }).catch(() => false);
    if (!ok) return;
  }
  await updateJobStatus(row.id, action);
  if (action === "publish" && row.isDraft) {
    // 草稿发布后转为正式岗位，重新拉取列表
    await loadData();
  } else {
    row.status = action === "publish" ? "recruiting" : action === "pause" ? "paused" : "closed";
  }
  ElMessage.success(`已${labels[action]}`);
};

const removeJob = async (row) => {
  const ok = await ElMessageBox.confirm(`确认删除草稿岗位「${row.name}」？`, "提示", { type: "warning" }).catch(() => false);
  if (!ok) return;
  await deleteJob(row.id);
  jobs.value = jobs.value.filter((j) => j.id !== row.id);
  ElMessage.success("已删除");
};

const viewCandidates = (row) => {
  router.push({ path: "/enterprise/talent", query: { job: row.name } });
};

onMounted(loadData);
</script>

<style scoped lang="scss">
.jobs-filter {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.jobs-filter__right { display: flex; gap: 12px; flex-wrap: wrap; }
.jobs-filter__search { width: 220px; }
.jobs-filter__dept { width: 160px; }

.jobs-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  min-height: 200px;
}

.job-card__focus-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 8px;
  color: #409eff;
  font-size: 13px;
}

.job-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: box-shadow 0.25s, transform 0.25s;
}
.job-card--focus {
  box-shadow: 0 0 0 2px #409eff, 0 8px 24px rgba(64, 158, 255, 0.25);
  transform: translateY(-2px);
}

.job-card__head { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.job-card__name { font-size: 17px; font-weight: 700; color: #1f2d3d; text-decoration: none; }
.job-card__name:hover { color: #409eff; }

.job-card__badges { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.src-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 2px 10px; border-radius: 12px; font-size: 12px; font-weight: 600;
}
.src-manual { background: #f0f2f5; color: #64748b; }
.src-optimization { background: #f9f0ff; color: #722ed1; }
.src-emerging { background: #fff7e6; color: #fa8c16; }

.job-card__meta {
  display: grid; grid-template-columns: 1fr 1fr; gap: 8px;
  font-size: 13px; color: #64748b;
}
.job-card__meta span { display: inline-flex; align-items: center; gap: 6px; }

.job-card__skills { display: flex; flex-wrap: wrap; gap: 6px; min-height: 26px; }

.job-card__stat {
  display: flex; gap: 24px; align-items: center;
  padding: 10px 0; border-top: 1px solid #eef2f7; border-bottom: 1px solid #eef2f7;
}
.job-card__stat-item strong { font-size: 20px; font-weight: 800; color: #1f2d3d; }
.job-card__stat-item label { display: block; font-size: 12px; color: #94a3b8; margin-top: 2px; }
.job-card__draft-hint { font-size: 13px; color: #94a3b8; }

.job-card__ops { display: flex; flex-wrap: wrap; gap: 4px; }

@media (max-width: 1200px) {
  .jobs-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 640px) {
  .jobs-grid { grid-template-columns: 1fr; }
  .jobs-filter__search, .jobs-filter__dept { width: 100%; }
}
</style>
