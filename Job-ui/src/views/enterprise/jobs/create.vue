<template>
  <div class="ent-page">
    <!-- 头部卡片 -->
    <div class="create-header">
      <div class="create-header__left">
        <div class="create-header__title-row">
          <button class="back-btn" @click="goBack">
            <el-icon><Back /></el-icon>
          </button>
          <h1>创建岗位</h1>
          <span class="create-header__badge">新建</span>
        </div>
        <p class="create-header__sub">基于能力标准或优化方案快速发布岗位</p>
      </div>
      <div class="create-header__deco">
        <el-icon><EditPen /></el-icon>
      </div>
    </div>

    <div class="create-grid">
      <!-- 左侧：表单 -->
      <div class="ent-card create-form">
        <el-alert
          v-if="sourceHint"
          :title="sourceHint"
          type="success"
          :closable="false"
          show-icon
          style="margin-bottom: 20px"
        />

        <el-form :model="form" label-position="top">
          <!-- 01 岗位来源 -->
          <div class="form-section">
            <h4 class="form-section__title">
              <span class="section-num">01</span> 岗位来源
            </h4>
            <el-form-item label="来源方式">
              <el-radio-group v-model="form.source">
                <el-radio-button value="standard">能力标准库</el-radio-button>
                <el-radio-button value="optimization">优化方案</el-radio-button>
                <el-radio-button value="scratch">从零创建</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item v-if="form.source !== 'scratch'" label="选择岗位标准">
              <el-select
                v-model="form.standardJobId"
                placeholder="选择岗位标准"
                style="width: 100%"
                @change="applyStandard"
              >
                <el-option v-for="o in jobOptions" :key="o.id" :label="o.name" :value="o.id" />
              </el-select>
            </el-form-item>
          </div>

          <!-- 02 基本信息 -->
          <div class="form-section">
            <h4 class="form-section__title">
              <span class="section-num">02</span> 基本信息
            </h4>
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
                  placeholder="选择部门"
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
          </div>

          <!-- 03 岗位描述 -->
          <div class="form-section">
            <h4 class="form-section__title">
              <span class="section-num">03</span> 岗位描述
            </h4>
            <el-form-item label="岗位职责与要求">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="5"
                placeholder="详细描述岗位职责、任职要求、工作内容等"
              />
            </el-form-item>
          </div>

          <!-- 04 技能要求 -->
          <div class="form-section">
            <h4 class="form-section__title">
              <span class="section-num">04</span> 技能要求
            </h4>
            <el-form-item label="必备技能">
              <div class="skill-editor">
                <div
                  v-for="(s, i) in form.requiredSkills"
                  :key="i"
                  class="skill-editor__row"
                >
                  <el-input v-model="s.name" placeholder="技能名称" style="flex: 1" />
                  <el-slider v-model="s.weight" :min="0" :max="100" style="flex: 1.4; margin: 0 12px" />
                  <span class="weight-val">{{ s.weight }}</span>
                  <el-button link type="danger" @click="form.requiredSkills.splice(i, 1)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                <el-button
                  size="small"
                  plain
                  @click="form.requiredSkills.push({ name: '', weight: 60 })"
                >
                  <el-icon><Plus /></el-icon> 添加技能
                </el-button>
              </div>
            </el-form-item>
          </div>
        </el-form>

        <!-- 操作按钮 -->
        <div class="create-actions">
          <el-button @click="saveDraft">
            <el-icon><Document /></el-icon> 存草稿
          </el-button>
          <el-button plain @click="saveAsTemplate">
            <el-icon><Files /></el-icon> 存为模板
          </el-button>
          <el-button type="primary" @click="publish">
            <el-icon><Promotion /></el-icon> 发布岗位
          </el-button>
        </div>
      </div>

      <!-- 右侧：模板 + 预览 + 预测 -->
      <div class="create-side">
        <!-- 岗位模板 -->
        <div class="ent-card">
          <div class="side-card__head">
            <h3><el-icon><Files /></el-icon> 岗位模板</h3>
            <span class="side-card__hint">{{ templates.length }} 个模板</span>
          </div>
          <div class="template-list">
            <div
              v-for="t in templates"
              :key="t.id"
              class="template-chip"
              @click="loadTemplate(t)"
            >
              <span>{{ t.name }}</span>
              <el-icon class="tpl-close" @click.stop="removeTemplate(t)"><Close /></el-icon>
            </div>
            <span v-if="!templates.length" class="template-empty">
              暂无模板，填写岗位信息后点击「存为模板」即可保存
            </span>
          </div>
        </div>

        <!-- 发布预览 -->
        <div class="ent-card">
          <div class="side-card__head">
            <h3><el-icon><View /></el-icon> 发布预览</h3>
          </div>
          <div class="preview-job">
            <h2>{{ form.name || "岗位名称" }}</h2>
            <div class="preview-tags">
              <span class="ent-tag ent-tag--primary">{{ form.department || "部门" }}</span>
              <span class="ent-tag">{{ form.level }}</span>
              <span class="ent-tag">{{ form.city || "城市" }}</span>
              <span class="ent-tag ent-tag--warning">{{ form.salary || "薪资面议" }}</span>
            </div>
            <p class="preview-desc">{{ form.description || "暂无岗位描述" }}</p>
            <div v-if="validSkills.length" class="preview-skills">
              <label>必备技能</label>
              <div v-for="s in validSkills" :key="s.name" class="preview-skill">
                <span>{{ s.name }}</span>
                <el-progress :percentage="s.weight" :stroke-width="6" :show-text="false" style="width: 120px" />
              </div>
            </div>
          </div>
        </div>

        <!-- 招聘预测 -->
        <div class="ent-card">
          <div class="side-card__head">
            <h3><el-icon><TrendCharts /></el-icon> 招聘预测</h3>
            <el-button link type="primary" size="small" @click="refreshPreview">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          <div class="forecast-grid">
            <div class="forecast-item">
              <span class="big">{{ preview.recommendCount }}</span>
              <small>预计推荐候选人</small>
            </div>
            <div class="forecast-item">
              <span class="big">{{ preview.difficulty }}</span>
              <small>招聘难度</small>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Back,
  EditPen,
  Document,
  Files,
  Promotion,
  View,
  TrendCharts,
  Close,
  Plus,
  Delete,
  Refresh,
} from "@element-plus/icons-vue";
import {
  getJobOptions,
  saveJobDraft,
  updateJobStatus,
  getPublishPreview,
} from "@/api/enterprise/jobs";
import {
  getJobTemplates,
  saveJobTemplate,
  deleteJobTemplate,
} from "@/api/enterprise/jobTemplates";
import { getJobStandardDetail } from "@/api/enterprise/abilityStandards";
import { getManagementSettings, getOrganization } from "@/api/enterprise/settings";

const route = useRoute();
const router = useRouter();

const jobOptions = ref([]);
const organization = ref({ departments: [], levels: [] });
const preview = ref({ recommendCount: 0, difficulty: "-" });
const templates = ref([]);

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

// ── 岗位模板 ──
const loadTemplates = async () => {
  templates.value = await getJobTemplates();
};

const saveAsTemplate = async () => {
  if (!form.value.name.trim()) {
    ElMessage.warning("请先填写岗位名称");
    return;
  }
  try {
    const { value: tplName } = await ElMessageBox.prompt("请输入模板名称", "保存为模板", {
      inputValue: form.value.name,
      confirmButtonText: "保存",
      cancelButtonText: "取消",
      inputValidator: (val) => (val?.trim() ? true : "模板名称不能为空"),
    });
    await saveJobTemplate({
      name: tplName.trim(),
      department: form.value.department,
      level: form.value.level,
      city: form.value.city,
      salary: form.value.salary,
      education: form.value.education,
      headcount: form.value.headcount,
      description: form.value.description,
      requiredSkills: form.value.requiredSkills.map((s) => ({ ...s })),
    });
    ElMessage.success("模板已保存");
    await loadTemplates();
  } catch (e) {
    /* user cancelled */
  }
};

const loadTemplate = (tpl) => {
  Object.assign(form.value, {
    name: tpl.name,
    department: tpl.department || "",
    level: tpl.level || "",
    city: tpl.city || "",
    salary: tpl.salary || "",
    education: tpl.education || "本科",
    headcount: tpl.headcount || 1,
    description: tpl.description || "",
    requiredSkills: (tpl.requiredSkills || []).map((s) => ({ ...s })),
    source: "scratch",
    standardJobId: "",
  });
  ElMessage.success(`已套用模板「${tpl.name}」`);
};

const removeTemplate = async (tpl) => {
  await deleteJobTemplate(tpl.id);
  await loadTemplates();
  ElMessage.success("模板已删除");
};

const goBack = () => {
  if (window.history.length > 1) {
    router.back();
  } else {
    router.push("/enterprise/jobs");
  }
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

  const jobId = route.query.jobId;
  if (jobId && jobOptions.value.find((o) => o.id === jobId)) {
    form.value.standardJobId = jobId;
    if (route.query.from === "emerging") form.value.source = "standard";
    if (route.query.from === "optimization") form.value.source = "optimization";
    await applyStandard(jobId);
  } else {
    refreshPreview();
  }

  loadTemplates();
});
</script>

<style scoped lang="scss">
/* ── 头部卡片 ── */
.create-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  background: linear-gradient(135deg, #eef5ff 0%, #e6fffb 100%);
  border: 1px solid #d6eaf8;
  border-radius: 12px;
}
.create-header__left {
  flex: 1;
}
.create-header__title-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.create-header__title-row h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #1f2d3d;
}
.create-header__badge {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  background: #13c2c2;
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  border-radius: 6px;
}
.create-header__sub {
  margin: 8px 0 0 48px;
  font-size: 14px;
  color: #64748b;
}
.create-header__deco .el-icon {
  font-size: 48px;
  color: rgba(19, 194, 194, 0.2);
}
.back-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid #d6eaf8;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.6);
  color: #409eff;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}
.back-btn:hover {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

/* ── 网格布局 ── */
.create-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  align-items: start;
}

/* ── 表单卡片 ── */
.create-form {
  border-radius: 12px;
}

/* ── 表单分区 ── */
.form-section {
  margin-bottom: 28px;
}
.form-section:last-of-type {
  margin-bottom: 0;
}
.form-section__title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 700;
  color: #1f2d3d;
  margin: 0 0 18px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}
.section-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, #409eff, #13c2c2);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  border-radius: 6px;
  flex-shrink: 0;
}

/* ── 表单行 ── */
.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* ── 技能编辑器 ── */
.skill-editor {
  width: 100%;
}
.skill-editor__row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.weight-val {
  width: 32px;
  text-align: right;
  color: #64748b;
  font-size: 13px;
}

/* ── 操作按钮 ── */
.create-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}

/* ── 右侧栏 ── */
.create-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 88px;
}
.create-side .ent-card {
  border-radius: 12px;
}

/* ── 侧栏卡片头部 ── */
.side-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.side-card__head h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #1f2d3d;
}
.side-card__head h3 .el-icon {
  color: #13c2c2;
  font-size: 18px;
}
.side-card__hint {
  font-size: 13px;
  color: #94a3b8;
}

/* ── 模板芯片 ── */
.template-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.template-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  background: #f0f7ff;
  border: 1px solid #d6eaf8;
  border-radius: 18px;
  font-size: 13px;
  font-weight: 600;
  color: #409eff;
  cursor: pointer;
  transition: all 0.2s;
}
.template-chip:hover {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
  transform: translateY(-1px);
}
.tpl-close {
  font-size: 12px;
  opacity: 0.5;
  transition: opacity 0.2s;
}
.tpl-close:hover {
  opacity: 1;
}
.template-empty {
  font-size: 13px;
  color: #94a3b8;
  line-height: 1.6;
}

/* ── 预览 ── */
.preview-job {
  background: #f8fafc;
  border: 1px solid #f1f5f9;
  border-radius: 10px;
  padding: 18px;
}
.preview-job h2 {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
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
  line-height: 1.7;
  margin: 0 0 12px;
  min-height: 40px;
}
.preview-skills label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 8px;
}
.preview-skill {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 6px 0;
  font-size: 13px;
  color: #475569;
}

/* ── 招聘预测 ── */
.forecast-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.forecast-item {
  background: #f8fafc;
  border: 1px solid #f1f5f9;
  border-radius: 10px;
  padding: 16px;
  text-align: center;
}
.forecast-item .big {
  display: block;
  font-size: 24px;
  font-weight: 800;
  color: #409eff;
  margin-bottom: 4px;
}
.forecast-item small {
  color: #64748b;
  font-size: 12px;
}

/* ── 响应式 ── */
@media (max-width: 1000px) {
  .create-grid {
    grid-template-columns: 1fr;
  }
  .create-side {
    position: static;
  }
}
@media (max-width: 640px) {
  .form-row {
    grid-template-columns: 1fr;
  }
  .create-actions {
    flex-direction: column;
  }
  .create-actions .el-button {
    width: 100%;
    margin: 0;
  }
}
</style>
