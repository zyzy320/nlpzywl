<template>
  <div class="ent-page">
    <PageHeader :title="job ? job.name : '岗位详情'" subtitle="岗位信息、能力标准与版本记录" show-back @refresh="loadData" />

    <el-skeleton v-if="loading" :rows="8" animated />

    <template v-else-if="job">
      <!-- 概览 -->
      <div class="ent-card">
        <div class="detail-head">
          <div class="detail-tags">
            <span class="ent-tag" :class="statusTag(job.status)">{{ statusText(job.status) }}</span>
            <span class="ent-tag ent-tag--primary">{{ job.department }}</span>
            <span class="ent-tag">{{ job.level }}</span>
            <span v-if="job.scope === 'enterprise'" class="ent-tag ent-tag--accent">企业版</span>
          </div>
          <div class="detail-actions">
            <el-button
              v-if="job.status === 'draft' || job.status === 'paused'"
              type="success" plain size="small" @click="changeStatus('publish')"
            >发布</el-button>
            <el-button
              v-if="job.status === 'recruiting'"
              type="warning" plain size="small" @click="changeStatus('pause')"
            >暂停</el-button>
            <el-button type="primary" plain size="small" @click="goOptimize"><i class="fa fa-magic"></i> 智能优化</el-button>
            <el-button type="primary" size="small" @click="viewCandidates">查看候选人</el-button>
          </div>
        </div>

        <div class="detail-meta">
          <div><label>工作城市</label><span>{{ job.city }}</span></div>
          <div><label>薪资范围</label><span>{{ job.salary }}</span></div>
          <div><label>招聘人数</label><span>{{ job.headcount }} 人</span></div>
          <div><label>学历要求</label><span>{{ job.education }}</span></div>
          <div><label>经验要求</label><span>{{ job.experience }}</span></div>
          <div v-if="job.status !== 'draft'"><label>应聘人数</label><span>{{ job.applicants }} 人</span></div>
          <div v-if="job.status !== 'draft'"><label>平均匹配</label><span>{{ job.avgMatch }}%</span></div>
        </div>
      </div>

      <!-- 能力标准 -->
      <div v-if="standard" class="ent-card">
        <h3 class="ent-card__title"><i class="fa fa-sitemap" style="color: #13c2c2"></i> 关联能力标准</h3>
        <p class="std-desc">{{ standard.description }}</p>
        <div class="detail-cols">
          <div>
            <h4>核心职责</h4>
            <ul><li v-for="(r, i) in standard.responsibilities" :key="i">{{ r }}</li></ul>
          </div>
          <div>
            <h4>必备技能</h4>
            <div v-for="s in standard.requiredSkills" :key="s.name" class="detail-skill">
              <span>{{ s.name }} <em>{{ s.level }}</em></span>
              <el-progress :percentage="s.weight" :stroke-width="6" :show-text="false" style="width: 120px" />
            </div>
          </div>
        </div>
      </div>

      <!-- 版本记录 -->
      <div v-if="standard" class="ent-card">
        <h3 class="ent-card__title"><i class="fa fa-history" style="color: #409eff"></i> 版本记录</h3>
        <el-timeline>
          <el-timeline-item
            v-for="(v, i) in [...standard.versions].reverse()"
            :key="v.version"
            :timestamp="v.date"
            :type="i === 0 ? 'primary' : ''"
          >
            <strong>v{{ v.version }}</strong>
            <span v-if="i === 0" class="ent-tag ent-tag--success" style="margin-left: 8px">当前</span>
            <p style="margin: 4px 0 0; color: #64748b">{{ v.note }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
    </template>

    <el-empty v-else description="岗位不存在" />
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getEnterpriseJobDetail, updateJobStatus } from "@/api/enterprise/jobs";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const job = ref(null);
const standard = ref(null);

const statusText = (s) => ({ draft: "草稿", recruiting: "招聘中", paused: "已暂停", closed: "已关闭" }[s] || s);
const statusTag = (s) =>
  ({ draft: "", recruiting: "ent-tag--success", paused: "ent-tag--warning", closed: "ent-tag--danger" }[s] || "");

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getEnterpriseJobDetail(route.params.id);
    job.value = res.job;
    standard.value = res.standard;
  } finally {
    loading.value = false;
  }
};

const changeStatus = async (action) => {
  await updateJobStatus(job.value.id, action);
  job.value.status = action === "publish" ? "recruiting" : "paused";
  ElMessage.success(action === "publish" ? "已发布" : "已暂停");
};

const goOptimize = () => router.push("/enterprise/job-optimization");
const viewCandidates = () => router.push({ path: "/enterprise/talent", query: { job: job.value.name } });

onMounted(loadData);
</script>

<style scoped lang="scss">
.detail-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}
.detail-tags,
.detail-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.detail-meta {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.detail-meta div {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.detail-meta label {
  font-size: 12px;
  color: #94a3b8;
}
.detail-meta span {
  font-size: 15px;
  font-weight: 600;
  color: #1f2d3d;
}
.std-desc {
  color: #475569;
  margin: 0 0 16px;
  line-height: 1.7;
}
.detail-cols {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}
.detail-cols h4 {
  margin: 0 0 10px;
  font-size: 14px;
}
.detail-cols ul {
  margin: 0;
  padding-left: 18px;
  color: #475569;
  line-height: 1.9;
}
.detail-skill {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.detail-skill em {
  font-style: normal;
  color: #94a3b8;
  font-size: 12px;
  margin-left: 4px;
}
@media (max-width: 900px) {
  .detail-meta {
    grid-template-columns: repeat(2, 1fr);
  }
  .detail-cols {
    grid-template-columns: 1fr;
  }
}
</style>
