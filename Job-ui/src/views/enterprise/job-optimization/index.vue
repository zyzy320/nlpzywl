<template>
  <div class="ent-page opt-page">
    <PageHeader title="岗位智能优化" subtitle="结合行业趋势生成岗位能力标准，人机协同、结果可编辑" />

    <div class="opt-layout">
      <!-- ============ 左侧：输入区 ============ -->
      <div class="opt-panel opt-panel--input">
        <div class="opt-panel__bar opt-panel__bar--input">
          <span class="opt-panel__bar-title"><el-icon><EditPen /></el-icon> 岗位信息输入</span>
          <span class="opt-panel__bar-tip">选择或新建，AI 为你生成能力标准</span>
        </div>

        <div class="opt-panel__body">
          <el-segmented v-model="inputMode" :options="modeOptions" block class="opt-seg">
            <template #default="{ item }">
              <span class="opt-seg__item">
                <el-icon><component :is="item.icon" /></el-icon>
                {{ item.label }}
              </span>
            </template>
          </el-segmented>

          <!-- 已有岗位：选择 + 原岗位信息预览 -->
          <template v-if="inputMode === 'existing'">
            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-blue"><Briefcase /></el-icon> 选择岗位</label>
              <el-select v-model="selectedJobId" placeholder="请选择要优化的企业岗位" class="opt-full" size="large">
                <el-option v-for="j in jobOptions" :key="j.id" :label="`${j.name}（${j.version}）`" :value="j.id" />
              </el-select>
            </div>

            <div v-if="currentJob" class="opt-origin">
              <div class="opt-origin__title"><el-icon><Document /></el-icon> 当前岗位信息</div>
              <p class="opt-origin__intro">{{ currentJob.intro }}</p>
              <div class="opt-origin__skills">
                <span v-for="s in currentJob.requiredSkills" :key="s" class="ent-tag ent-tag--primary">{{ s }}</span>
                <span v-for="s in currentJob.preferredSkills" :key="s" class="ent-tag ent-tag--accent">{{ s }}</span>
              </div>
            </div>

            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-teal"><MagicStick /></el-icon> 业务变化 / 优化需求</label>
              <el-input
                v-model="requirement"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 8 }"
                placeholder="例如：我们正在增加大模型应用能力，希望岗位覆盖知识库和智能体开发。"
              />
            </div>
          </template>

          <!-- 新建岗位：仅需岗位描述 + 业务需求 -->
          <template v-else>
            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-purple"><Document /></el-icon> 岗位描述</label>
              <el-input
                v-model="newJob.desc"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 8 }"
                placeholder="简要描述该岗位的定位、核心目标与业务场景。例如：面向企业后端团队，负责将大模型能力集成到业务系统。"
              />
              <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 岗位名称将由 AI 根据描述自动生成，生成后可在右侧编辑修改</p>
            </div>
            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-teal"><MagicStick /></el-icon> 业务需求</label>
              <el-input
                v-model="requirement"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 8 }"
                placeholder="例如：希望岗位覆盖知识库与智能体开发能力。"
              />
            </div>
          </template>
        </div>

        <div class="opt-panel__foot">
          <span class="opt-hint"><el-icon><InfoFilled /></el-icon> AI 结果仅供参考，请编辑后使用</span>
          <el-button type="primary" size="large" round :loading="generating" @click="generate">
            <el-icon v-if="!generating"><MagicStick /></el-icon>
            {{ generating ? "AI 分析中..." : "生成优化方案" }}
          </el-button>
        </div>
      </div>

      <!-- ============ 右侧：优化结果 ============ -->
      <div class="opt-panel opt-panel--output">
        <div class="opt-panel__bar opt-panel__bar--output">
          <span class="opt-panel__bar-title"><el-icon><MagicStick /></el-icon> AI 优化结果</span>
          <div v-if="result" class="opt-panel__bar-ops">
            <el-button size="small" :type="editMode ? 'primary' : 'default'" round @click="editMode = !editMode">
              <el-icon><EditPen /></el-icon> {{ editMode ? "完成编辑" : "编辑" }}
            </el-button>
            <el-button size="small" round @click="copyResult"><el-icon><CopyDocument /></el-icon> 复制内容</el-button>
          </div>
        </div>

        <div class="opt-panel__body">
          <el-skeleton v-if="generating" :rows="10" animated />

          <div v-else-if="result" class="opt-result">
            <div class="opt-result__meta">
              <ConfidenceTag :value="result.confidence" />
              <span class="opt-src"><el-icon><Link /></el-icon> 参考：{{ result.sources.join(" · ") }}</span>
            </div>

            <!-- 岗位名称 -->
            <div class="opt-block">
              <label class="opt-label opt-label--blue"><el-icon><Briefcase /></el-icon> 岗位名称</label>
              <el-input v-if="editMode" v-model="result.name" size="large" />
              <p v-else class="opt-text opt-text--title">{{ result.name }}</p>
            </div>

            <!-- 岗位介绍 -->
            <div class="opt-block">
              <label class="opt-label opt-label--teal"><el-icon><Document /></el-icon> 岗位介绍</label>
              <el-input v-if="editMode" v-model="result.intro" type="textarea" :autosize="{ minRows: 3, maxRows: 6 }" />
              <p v-else class="opt-text">{{ result.intro }}</p>
            </div>

            <!-- 岗位职责 -->
            <div class="opt-block">
              <label class="opt-label opt-label--purple"><el-icon><List /></el-icon> 岗位职责</label>
              <template v-if="editMode">
                <el-input
                  v-model="responsibilitiesText"
                  type="textarea"
                  :autosize="{ minRows: 4, maxRows: 12 }"
                  placeholder="每行一条职责"
                />
                <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
              </template>
              <ul v-else class="opt-ul opt-ul--purple">
                <li v-for="(r, i) in result.responsibilities" :key="i">{{ r }}</li>
              </ul>
            </div>

            <!-- 任职要求 -->
            <div class="opt-block">
              <label class="opt-label opt-label--orange"><el-icon><Checked /></el-icon> 任职要求</label>
              <template v-if="editMode">
                <el-input
                  v-model="requirementsText"
                  type="textarea"
                  :autosize="{ minRows: 4, maxRows: 12 }"
                  placeholder="每行一条要求"
                />
                <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
              </template>
              <ul v-else class="opt-ul opt-ul--orange">
                <li v-for="(r, i) in result.requirements" :key="i">{{ r }}</li>
              </ul>
            </div>

            <!-- 必备技能 -->
            <div class="opt-block">
              <label class="opt-label opt-label--blue"><el-icon><Star /></el-icon> 必备技能</label>
              <div class="opt-tags">
                <el-tag
                  v-for="(s, i) in result.requiredSkills"
                  :key="s"
                  :closable="editMode"
                  type="primary"
                  effect="light"
                  round
                  @close="result.requiredSkills.splice(i, 1)"
                >{{ s }}</el-tag>
                <el-input
                  v-if="editMode"
                  v-model="newRequiredSkill"
                  size="small"
                  class="opt-tag-input"
                  placeholder="+ 技能"
                  @keyup.enter="addSkill('requiredSkills', 'newRequiredSkill')"
                  @blur="addSkill('requiredSkills', 'newRequiredSkill')"
                />
              </div>
            </div>

            <!-- 加分技能 -->
            <div class="opt-block">
              <label class="opt-label opt-label--teal"><el-icon><Promotion /></el-icon> 加分技能</label>
              <div class="opt-tags">
                <el-tag
                  v-for="(s, i) in result.preferredSkills"
                  :key="s"
                  :closable="editMode"
                  type="success"
                  effect="light"
                  round
                  @close="result.preferredSkills.splice(i, 1)"
                >{{ s }}</el-tag>
                <el-input
                  v-if="editMode"
                  v-model="newPreferredSkill"
                  size="small"
                  class="opt-tag-input"
                  placeholder="+ 技能"
                  @keyup.enter="addSkill('preferredSkills', 'newPreferredSkill')"
                  @blur="addSkill('preferredSkills', 'newPreferredSkill')"
                />
              </div>
            </div>
          </div>

          <div v-else class="opt-empty">
            <el-empty description="填写左侧信息并生成优化方案" />
          </div>
        </div>

        <!-- 底部操作 -->
        <div v-if="result && !generating" class="opt-panel__foot opt-panel__foot--actions">
          <el-button round @click="generate"><el-icon><Refresh /></el-icon> 重新生成</el-button>
          <el-button round @click="saveDraft"><el-icon><Document /></el-icon> 保存草稿</el-button>
          <el-button type="primary" round @click="saveAndPublish">
            <el-icon><Promotion /></el-icon> 保存并去发布
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  InfoFilled,
  MagicStick,
  Link,
  EditPen,
  CopyDocument,
  Refresh,
  Promotion,
  Document,
  Briefcase,
  List,
  Checked,
  Star,
  CirclePlus,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import ConfidenceTag from "@/views/enterprise/components/ConfidenceTag.vue";
import { getOptimizableJobs, generateOptimizedJob, saveOptimizedVersion } from "@/api/enterprise/jobOptimization";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

const router = useRouter();
const draftStore = useEnterpriseJobDraftStore();

const modeOptions = [
  { label: "已有岗位", value: "existing", icon: Briefcase },
  { label: "新建岗位", value: "new", icon: CirclePlus },
];
const inputMode = ref("existing");
const selectedJobId = ref("");
const newJob = ref({
  desc: "面向企业后端团队，负责将大模型能力集成到业务系统，构建知识库问答与智能体应用，推动业务智能化升级。",
});
const requirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
const generating = ref(false);
const editMode = ref(false);
const jobOptions = ref([]);
const result = ref(null);

const newRequiredSkill = ref("");
const newPreferredSkill = ref("");

const currentJob = computed(() => jobOptions.value.find((j) => j.id === selectedJobId.value) || null);

// 岗位职责 / 任职要求：编辑态用整块文本域，按行 <-> 数组互转
const responsibilitiesText = computed({
  get: () => (result.value?.responsibilities || []).join("\n"),
  set: (val) => {
    if (result.value) result.value.responsibilities = val.split("\n").map((s) => s.trim()).filter(Boolean);
  },
});
const requirementsText = computed({
  get: () => (result.value?.requirements || []).join("\n"),
  set: (val) => {
    if (result.value) result.value.requirements = val.split("\n").map((s) => s.trim()).filter(Boolean);
  },
});

// 切换「已有岗位 / 新建岗位」时，清空右侧 AI 优化结果，避免跨模式残留
watch(inputMode, () => {
  result.value = null;
  editMode.value = false;
});

// 初始化可优化岗位下拉
getOptimizableJobs().then((list) => {
  jobOptions.value = list;
  if (list.length) selectedJobId.value = list[0].id;
});

// 生成优化方案
const generate = async () => {
  if (inputMode.value === "existing" && !selectedJobId.value) {
    ElMessage.warning("请先选择要优化的岗位");
    return;
  }
  if (inputMode.value === "new" && !newJob.value.desc.trim()) {
    ElMessage.warning("请输入岗位描述");
    return;
  }
  if (!requirement.value.trim()) {
    ElMessage.warning("请输入业务需求");
    return;
  }
  generating.value = true;
  editMode.value = false;
  try {
    result.value = await generateOptimizedJob({
      mode: inputMode.value,
      jobId: selectedJobId.value,
      // 关联左侧信息：已有岗位带上原岗位内容，新建岗位带上描述
      originJob: inputMode.value === "existing" ? currentJob.value : null,
      requirement: requirement.value,
      newJob: { ...newJob.value },
    });
  } finally {
    generating.value = false;
  }
};

// 追加技能标签（去重 + 清空输入）
const addSkill = (field, inputRefName) => {
  const map = { newRequiredSkill, newPreferredSkill };
  const val = map[inputRefName].value.trim();
  if (val && !result.value[field].includes(val)) {
    result.value[field].push(val);
  }
  map[inputRefName].value = "";
};

// 复制优化结果为可直接粘贴到 BOSS 直聘等平台的纯文本
const copyResult = async () => {
  const r = result.value;
  const num = (arr) => arr.map((i, idx) => `${idx + 1}. ${i}`).join("\n");
  const parts = [
    r.name,
    "",
    r.intro,
    "",
    "岗位职责：",
    num(r.responsibilities),
    "",
    "任职要求：",
    num(r.requirements),
    "",
    `技能要求：必备 ${r.requiredSkills.join("、")}；加分 ${r.preferredSkills.join("、")}`,
  ];
  try {
    await navigator.clipboard.writeText(parts.join("\n"));
    ElMessage.success("已复制，可直接粘贴到招聘平台");
  } catch (e) {
    ElMessage.warning("当前环境不支持自动复制，请手动选择文本");
  }
};

// 组装草稿数据（status 默认草稿，「保存并发布」时传 recruiting）
const buildDraft = (status = "draft") => {
  const r = result.value;
  return {
    sourceType: "optimization",
    sourceId: inputMode.value === "existing" ? selectedJobId.value : "",
    name: r.name,
    intro: r.intro,
    responsibilities: [...r.responsibilities],
    requirements: [...r.requirements],
    requiredSkills: [...r.requiredSkills],
    preferredSkills: [...r.preferredSkills],
    businessRequirement: requirement.value,
    status,
  };
};

// 保存为草稿并跳转到「岗位发布」的草稿列表，定位高亮
const saveDraft = () => {
  const draftId = draftStore.saveDraft(buildDraft("draft"));
  saveOptimizedVersion({ name: result.value.name });
  ElMessage.success("已保存为岗位草稿，正在前往岗位发布");
  router.push({ path: "/enterprise/jobs", query: { status: "draft", focus: draftId } });
};

// 直接发布：写入招聘中岗位并跳转到「岗位发布」招聘中列表定位高亮
const saveAndPublish = () => {
  const jobId = draftStore.saveDraft(buildDraft("recruiting"));
  saveOptimizedVersion({ name: result.value.name });
  ElMessage.success("岗位已发布，正在前往岗位发布");
  router.push({ path: "/enterprise/jobs", query: { status: "recruiting", focus: jobId } });
};
</script>

<style scoped lang="scss">
.opt-page { padding-bottom: 24px; }

/* ============ 双栏布局：左右等高，各自内部滚动 ============ */
.opt-layout {
  display: grid;
  grid-template-columns: minmax(0, 420px) minmax(0, 1fr);
  gap: 22px;
  align-items: stretch;
  height: calc(100vh - 188px);
  min-height: 560px;
}

/* 通用面板：头部固定 + 主体滚动 + 底部固定 */
.opt-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 20px;
  box-shadow: 0 8px 28px rgba(64, 120, 220, 0.08);
  overflow: hidden;
}

/* 顶部彩色条 */
.opt-panel__bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 22px;
  color: #fff;
}
.opt-panel__bar--input {
  background: linear-gradient(115deg, #1a2340 0%, #163a4e 55%, #12a3a8 100%);
}
.opt-panel__bar--output {
  background: linear-gradient(115deg, #17213f 0%, #1c4a55 55%, #13c2c2 100%);
}
.opt-panel__bar-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 800;
  letter-spacing: 0.5px;
}
.opt-panel__bar-title .el-icon { font-size: 20px; }
.opt-panel__bar-tip { font-size: 12px; opacity: 0.9; }
.opt-panel__bar-ops { display: flex; gap: 8px; }
.opt-panel__bar-ops :deep(.el-button) { border: 0; }

/* 可滚动主体 */
.opt-panel__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 22px;
  scrollbar-width: thin;
}
.opt-panel__body::-webkit-scrollbar { width: 8px; }
.opt-panel__body::-webkit-scrollbar-thumb {
  background: #d7e0ee;
  border-radius: 8px;
}
.opt-panel__body::-webkit-scrollbar-thumb:hover { background: #c2cede; }

/* 底部操作栏 */
.opt-panel__foot {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 22px;
  border-top: 1px solid #eef2f7;
  background: #fbfcfe;
}
.opt-panel__foot--actions { justify-content: flex-end; }
.opt-hint { display: inline-flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }

/* ============ 左侧输入 ============ */
.opt-seg { margin-bottom: 20px; border-radius: 14px; }
.opt-seg :deep(.el-segmented) { border-radius: 14px; }
.opt-seg :deep(.el-segmented__item) { border-radius: 12px; }
.opt-seg :deep(.el-segmented__item-selected) { border-radius: 12px; }
.opt-seg__item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 700;
  font-size: 14px;
}
.opt-seg__item .el-icon { font-size: 16px; }

.opt-field { margin-bottom: 18px; }
.opt-field__label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #1f2d3d;
  margin-bottom: 9px;
}
.opt-full { width: 100%; }
.c-blue { color: #409eff; }
.c-teal { color: #13c2c2; }
.c-purple { color: #7c5cff; }
.c-orange { color: #ff8f3f; }

:deep(.el-textarea__inner),
:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  border-radius: 12px;
}

.opt-origin {
  padding: 16px 18px;
  background: linear-gradient(135deg, #f0f7ff 0%, #eefcfb 100%);
  border: 1px solid #d9ecff;
  border-radius: 16px;
  margin-bottom: 18px;
}
.opt-origin__title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 800;
  color: #409eff;
  margin-bottom: 10px;
}
.opt-origin__intro { margin: 0 0 12px; font-size: 13px; line-height: 1.7; color: #475569; }
.opt-origin__skills { display: flex; flex-wrap: wrap; gap: 7px; }

/* ============ 右侧结果 ============ */
.opt-empty { display: flex; align-items: center; justify-content: center; min-height: 380px; }
.opt-result__meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  padding-bottom: 16px;
  margin-bottom: 4px;
  border-bottom: 1px dashed #e6ebf2;
}
.opt-src { display: inline-flex; align-items: center; gap: 4px; color: #94a3b8; font-size: 12px; }

.opt-block {
  margin: 18px 0;
  padding: 16px 18px;
  background: #fbfcfe;
  border: 1px solid #eef2f7;
  border-radius: 16px;
}
.opt-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 800;
  color: #1f2d3d;
  margin-bottom: 10px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
  border-radius: 2px;
}
.opt-label--blue { border-left-color: #409eff; }
.opt-label--blue .el-icon { color: #409eff; }
.opt-label--teal { border-left-color: #13c2c2; }
.opt-label--teal .el-icon { color: #13c2c2; }
.opt-label--purple { border-left-color: #7c5cff; }
.opt-label--purple .el-icon { color: #7c5cff; }
.opt-label--orange { border-left-color: #ff8f3f; }
.opt-label--orange .el-icon { color: #ff8f3f; }

.opt-text { margin: 0; color: #475569; line-height: 1.85; font-size: 14px; }
.opt-text--title { font-size: 19px; font-weight: 800; color: #1f2d3d; }
.opt-ul { margin: 0; padding-left: 20px; color: #475569; line-height: 1.95; font-size: 14px; }
.opt-ul--purple li::marker { color: #7c5cff; }
.opt-ul--orange li::marker { color: #ff8f3f; }
.opt-edit-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 8px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
.opt-tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.opt-tag-input { width: 110px; }

/* 窄屏：回归单列、放开高度 */
@media (max-width: 1024px) {
  .opt-layout {
    grid-template-columns: 1fr;
    height: auto;
    min-height: 0;
  }
  .opt-panel { max-height: none; }
  .opt-panel__body { overflow-y: visible; }
}
</style>
