<template>
  <div class="ent-page">
    <PageHeader title="创建岗位" subtitle="基于能力标准或优化方案快速发布岗位" show-back :show-refresh="false" />

    <div class="create-grid">
      <!-- 左侧表单 -->
      <div class="ent-card">
        <el-alert v-if="sourceHint" :title="sourceHint" type="success" :closable="false" show-icon style="margin-bottom: 16px" />

        <el-form :model="form" label-width="96px" label-position="top">
          <el-form-item label="岗位来源">
            <el-radio-group v-model="form.source">
              <el-radio value="standard">能力标准库</el-radio>
              <el-radio value="optimization">优化方案</el-radio>
              <el-radio value="scratch">从零创建</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item v-if="form.source !== 'scratch'" label="选择岗位标准">
            <el-select v-model="form.standardJobId" placeholder="选择岗位标准" style="width: 100%" @change="applyStandard">
              <el-option v-for="o in jobOptions" :key="o.id" :label="o.name" :value="o.id" />
            </el-select>
          </el-form-item>

          <el-form-item label="岗位名称" required>
            <el-input v-model="form.name" placeholder="请输入岗位名称" />
          </el-form-item>

          <div class="form-row">
            <el-form-item label="所属部门">
              <el-select
                v-model="form.department"
                filterable
                allow-create
                default-first-option
                placeholder="选择所属部门"
                style="width: 100%"
              >
                <el-option v-for="item in departmentOptions" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
            <el-form-item label="职级">
              <el-select v-model="form.level" style="width: 100%">
                <el-option v-for="lv in levelOptions" :key="lv" :label="lv" :value="lv" />
              </el-select>
            </el-form-item>
          </div>

          <div class="form-row">
            <el-form-item label="工作城市">
              <el-input v-model="form.city" placeholder="杭州" />
            </el-form-item>
            <el-form-item label="招聘人数">
              <el-input-number v-model="form.headcount" :min="1" :max="99" style="width: 100%" />
            </el-form-item>
          </div>

          <div class="form-row">
            <el-form-item label="薪资范围">
              <el-input v-model="form.salary" placeholder="18-28K" />
            </el-form-item>
            <el-form-item label="学历要求">
              <el-select v-model="form.education" style="width: 100%">
                <el-option v-for="e in ['大专', '本科', '硕士', '博士']" :key="e" :label="e" :value="e" />
              </el-select>
            </el-form-item>
          </div>

          <el-form-item label="岗位描述">
            <el-input v-model="form.description" type="textarea" :rows="4" placeholder="岗位职责与要求" />
          </el-form-item>

          <el-form-item label="必备技能">
            <div class="skill-editor">
              <div v-for="(s, i) in form.requiredSkills" :key="i" class="skill-editor__row">
                <el-input v-model="s.name" placeholder="技能名称" style="flex: 1" />
                <el-slider v-model="s.weight" :min="0" :max="100" style="flex: 1.4; margin: 0 12px" />
                <span class="weight-val">{{ s.weight }}</span>
                <el-button link type="danger" @click="form.requiredSkills.splice(i, 1)"><i class="fa fa-trash"></i></el-button>
              </div>
              <el-button size="small" plain @click="form.requiredSkills.push({ name: '', weight: 60 })">
                <i class="fa fa-plus"></i> 添加技能
              </el-button>
            </div>
          </el-form-item>
        </el-form>

        <div class="create-actions">
          <el-button @click="saveDraft"><i class="fa fa-save"></i> 存草稿</el-button>
          <el-button type="primary" @click="publish"><i class="fa fa-paper-plane"></i> 发布岗位</el-button>
        </div>
      </div>

      <!-- 右侧预览 -->
      <div class="ent-card create-preview">
        <h3 class="ent-card__title"><i class="fa fa-eye" style="color: #409eff"></i> 发布预览</h3>
        <div class="preview-job">
          <h2>{{ form.name || "岗位名称" }}</h2>
          <div class="preview-tags">
            <span class="ent-tag ent-tag--primary">{{ form.department || "部门" }}</span>
            <span class="ent-tag">{{ form.level }}</span>
            <span class="ent-tag">{{ form.city || "城市" }}</span>
            <span class="ent-tag ent-tag--warning">{{ form.salary || "薪资面议" }}</span>
          </div>
          <p class="preview-desc">{{ form.description || "暂无岗位描述" }}</p>
          <div class="preview-skills">
            <label>必备技能</label>
            <div v-for="s in validSkills" :key="s.name" class="preview-skill">
              <span>{{ s.name }}</span>
              <el-progress :percentage="s.weight" :stroke-width="6" :show-text="false" style="width: 120px" />
            </div>
          </div>
        </div>

        <div class="preview-forecast">
          <h4><i class="fa fa-line-chart" style="color: #13c2c2"></i> 招聘预测</h4>
          <div class="forecast-grid">
            <div><span class="big">{{ preview.recommendCount }}</span><small>预计推荐候选人</small></div>
            <div><span class="big">{{ preview.difficulty }}</span><small>招聘难度</small></div>
          </div>
          <el-button link type="primary" size="small" @click="refreshPreview"><i class="fa fa-refresh"></i> 刷新预测</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getJobOptions, saveJobDraft, updateJobStatus, getPublishPreview } from "@/api/enterprise/jobs";
import { getJobStandardDetail } from "@/api/enterprise/abilityStandards";
import { getManagementSettings, getOrganization } from "@/api/enterprise/settings";

const route = useRoute();
const router = useRouter();

const jobOptions = ref([]);
const organization = ref({ departments: [], levels: [] });
const preview = ref({ recommendCount: 0, difficulty: "-" });

const form = ref({
  source: "standard",
  standardJobId: "",
  name: "",
  department: "",
  level: "",
  city: "",
  headcount: 1,
  salary: "",
  education: "本科",
  description: "",
  requiredSkills: [],
});

const sourceHint = computed(() => {
  if (route.query.from === "optimization") return "已从岗位智能优化方案带入内容，可继续编辑后发布。";
  if (route.query.from === "emerging") return "已从新兴岗位带入能力要求，可继续编辑后发布。";
  return "";
});

const validSkills = computed(() => form.value.requiredSkills.filter((s) => s.name.trim()));

const flattenDepartments = (list, result = []) => {
  list.forEach((item) => {
    if (item.label?.trim()) result.push(item.label.trim());
    if (item.children?.length) flattenDepartments(item.children, result);
  });
  return result;
};

const departmentOptions = computed(() => flattenDepartments(organization.value.departments || []));
const levelOptions = computed(() => {
  const levels = (organization.value.levels || []).map((item) => item.level?.trim()).filter(Boolean);
  return levels.length ? levels : ["P1", "P2", "P3", "P4"];
});

const applyStandard = async (id) => {
  const detail = await getJobStandardDetail(id);
  if (!detail) return;
  form.value.name = detail.name;
  form.value.level = { 初级: "P1", 中级: "P2", 高级: "P3", 专家: "P4" }[detail.level] || "P2";
  form.value.description = detail.description;
  form.value.requiredSkills = detail.requiredSkills.map((s) => ({ name: s.name, weight: s.weight }));
  refreshPreview();
};

const refreshPreview = async () => {
  preview.value = await getPublishPreview(form.value.standardJobId || "new");
};

const validate = () => {
  if (!form.value.name.trim()) {
    ElMessage.warning("请填写岗位名称");
    return false;
  }
  return true;
};

const saveDraft = async () => {
  if (!validate()) return;
  await saveJobDraft(form.value);
  ElMessage.success("已保存为草稿");
  router.push("/enterprise/jobs");
};

const publish = async () => {
  if (!validate()) return;
  const res = await saveJobDraft(form.value);
  await updateJobStatus(res.id, "publish");
  ElMessage.success("岗位已发布");
  router.push("/enterprise/jobs");
};

onMounted(async () => {
  const [options, organizationData, managementSettings] = await Promise.all([
    getJobOptions(),
    getOrganization(),
    getManagementSettings(),
  ]);
  jobOptions.value = options;
  organization.value = organizationData;

  const defaults = managementSettings.recruitment;
  Object.assign(form.value, {
    department: defaults.defaultDepartment || departmentOptions.value[0] || "",
    level: defaults.defaultLevel || levelOptions.value[0] || "P1",
    city: defaults.defaultCity || "",
    headcount: defaults.defaultHeadcount || 1,
    salary: defaults.defaultSalary || "",
    education: defaults.defaultEducation || "本科",
  });

  // 依据来源预选岗位
  const jobId = route.query.jobId;
  if (jobId && jobOptions.value.find((o) => o.id === jobId)) {
    form.value.standardJobId = jobId;
    if (route.query.from === "emerging") form.value.source = "standard";
    if (route.query.from === "optimization") form.value.source = "optimization";
    await applyStandard(jobId);
  } else {
    refreshPreview();
  }
});
</script>

<style scoped lang="scss">
.create-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 16px;
  align-items: start;
}
.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.skill-editor {
  width: 100%;
}
.skill-editor__row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.weight-val {
  width: 32px;
  text-align: right;
  color: #64748b;
  font-size: 13px;
}
.create-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}
.create-preview {
  position: sticky;
  top: 88px;
}
.preview-job h2 {
  margin: 0 0 10px;
  font-size: 18px;
}
.preview-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}
.preview-desc {
  color: #64748b;
  font-size: 13px;
  line-height: 1.6;
  min-height: 40px;
}
.preview-skills label {
  font-size: 13px;
  font-weight: 600;
  color: #1f2d3d;
}
.preview-skill {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 8px 0;
  font-size: 13px;
}
.preview-forecast {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e6ebf2;
}
.preview-forecast h4 {
  margin: 0 0 12px;
}
.forecast-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 10px;
}
.forecast-grid > div {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}
.forecast-grid .big {
  display: block;
  font-size: 22px;
  font-weight: 800;
  color: #409eff;
}
.forecast-grid small {
  color: #64748b;
  font-size: 12px;
}
@media (max-width: 1000px) {
  .create-grid {
    grid-template-columns: 1fr;
  }
  .create-preview {
    position: static;
  }
}
</style>
