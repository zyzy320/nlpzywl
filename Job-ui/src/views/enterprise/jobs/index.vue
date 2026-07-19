<template>
  <div class="ent-page">
    <PageHeader title="岗位发布" subtitle="管理企业岗位的发布、招聘状态与候选人">
      <template #actions>
        <el-button type="primary" @click="$router.push('/enterprise/jobs/create')">
          <i class="fa fa-plus"></i> 发布岗位
        </el-button>
      </template>
    </PageHeader>

    <!-- 筛选栏 -->
    <div class="ent-card jobs-filter">
      <el-input v-model="keyword" placeholder="搜索岗位名称" clearable style="width: 220px">
        <template #prefix><i class="fa fa-search"></i></template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="状态" clearable style="width: 140px">
        <el-option label="草稿" value="draft" />
        <el-option label="招聘中" value="recruiting" />
        <el-option label="已暂停" value="paused" />
        <el-option label="已关闭" value="closed" />
      </el-select>
      <el-select v-model="deptFilter" placeholder="部门" clearable style="width: 160px">
        <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
      </el-select>
    </div>

    <!-- 岗位表格 -->
    <div class="ent-card">
      <el-table v-loading="loading" :data="filteredJobs" style="width: 100%">
        <el-table-column prop="name" label="岗位名称" min-width="150">
          <template #default="{ row }">
            <router-link class="job-link" :to="`/enterprise/jobs/${row.id}`">{{ row.name }}</router-link>
            <span v-if="row.scope === 'enterprise'" class="ent-tag ent-tag--accent">企业版</span>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="level" label="职级" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="ent-tag" :class="statusTag(row.status)">{{ statusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="应聘/匹配" width="130">
          <template #default="{ row }">
            <span v-if="row.status !== 'draft'">{{ row.applicants }} 人 · {{ row.avgMatch }}%</span>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column prop="city" label="城市" width="90" />
        <el-table-column prop="salary" label="薪资" width="110" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="$router.push(`/enterprise/jobs/${row.id}`)">详情</el-button>
            <el-button
              v-if="row.status === 'draft' || row.status === 'paused'"
              link type="success" size="small" @click="changeStatus(row, 'publish')"
            >发布</el-button>
            <el-button
              v-if="row.status === 'recruiting'"
              link type="warning" size="small" @click="changeStatus(row, 'pause')"
            >暂停</el-button>
            <el-button
              v-if="row.status === 'recruiting' || row.status === 'paused'"
              link type="info" size="small" @click="changeStatus(row, 'close')"
            >关闭</el-button>
            <el-button link type="primary" size="small" @click="viewCandidates(row)">候选人</el-button>
            <el-button
              v-if="row.status === 'draft'"
              link type="danger" size="small" @click="removeJob(row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getEnterpriseJobs, updateJobStatus, deleteJob } from "@/api/enterprise/jobs";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const jobs = ref([]);
const keyword = ref(route.query.q || "");
const statusFilter = ref("");
const deptFilter = ref("");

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

const loadData = async () => {
  loading.value = true;
  try {
    jobs.value = await getEnterpriseJobs();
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
  row.status = action === "publish" ? "recruiting" : action === "pause" ? "paused" : "closed";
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
  gap: 12px;
  flex-wrap: wrap;
}
.job-link {
  color: #409eff;
  font-weight: 600;
  text-decoration: none;
  margin-right: 6px;
}
.job-link:hover {
  text-decoration: underline;
}
.muted {
  color: #c0c4cc;
}
</style>
