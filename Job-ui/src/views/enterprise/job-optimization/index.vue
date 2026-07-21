<template>
  <div class="ent-page opt-page">
    <PageHeader title="岗位智能优化" subtitle="结合行业趋势生成岗位能力标准，人机协同、结果可编辑" />

    <div class="opt-layout">
      <!-- ============ 左侧：输入区 ============ -->
      <div class="ent-card opt-input">
        <el-segmented v-model="inputMode" :options="modeOptions" block class="opt-seg" />

        <!-- 已有岗位：选择 + 原岗位信息预览 -->
        <template v-if="inputMode === 'existing'">
          <div class="opt-field">
            <label class="opt-field__label">选择岗位</label>
            <el-select v-model="selectedJobId" placeholder="请选择要优化的企业岗位" class="opt-full">
              <el-option v-for="j in jobOptions" :key="j.id" :label="`${j.name}（${j.version}）`" :value="j.id" />
            </el-select>
          </div>

          <div v-if="currentJob" class="opt-origin">
            <div class="opt-origin__title">当前岗位信息</div>
            <p class="opt-origin__intro">{{ currentJob.intro }}</p>
            <div class="opt-origin__skills">
              <span v-for="s in currentJob.requiredSkills" :key="s" class="ent-tag ent-tag--primary">{{ s }}</span>
              <span v-for="s in currentJob.preferredSkills" :key="s" class="ent-tag">{{ s }}</span>
            </div>
          </div>

          <div class="opt-field">
            <label class="opt-field__label">业务变化 / 优化需求</label>
            <el-input
              v-model="requirement"
              type="textarea"
              :rows="4"
              placeholder="例如：我们正在增加大模型应用能力，希望岗位覆盖知识库和智能体开发。"
            />
          </div>
        </template>

        <!-- 新建岗位：企业 / 名称 / 描述 / 部门 / 地点 -->
        <template v-else>
          <div class="opt-grid">
            <div class="opt-field">
              <label class="opt-field__label">企业名称</label>
              <el-input v-model="newJob.company" placeholder="如：星云智能科技" />
            </div>
            <div class="opt-field">
              <label class="opt-field__label">岗位名称</label>
              <el-input v-model="newJob.name" placeholder="如：AI增强的后端工程师" />
            </div>
            <div class="opt-field">
              <label class="opt-field__label">所属部门</label>
              <el-input v-model="newJob.dept" placeholder="如：AI创新部" />
            </div>
            <div class="opt-field">
              <label class="opt-field__label">工作地点</label>
              <el-input v-model="newJob.location" placeholder="如：杭州" />
            </div>
          </div>
          <div class="opt-field">
            <label class="opt-field__label">岗位描述</label>
            <el-input v-model="newJob.desc" type="textarea" :rows="3" placeholder="简要描述该岗位的定位与目标。" />
          </div>
          <div class="opt-field">
            <label class="opt-field__label">业务需求</label>
            <el-input
              v-model="requirement"
              type="textarea"
              :rows="3"
              placeholder="例如：希望岗位覆盖知识库与智能体开发能力。"
            />
          </div>
        </template>

        <div class="opt-input__foot">
          <span class="opt-hint"><el-icon><InfoFilled /></el-icon> AI 结果仅供参考，请编辑后使用</span>
          <el-button type="primary" :loading="generating" @click="generate">
            <el-icon v-if="!generating"><MagicStick /></el-icon>
            {{ generating ? "AI 分析中..." : "生成优化方案" }}
          </el-button>
        </div>
      </div>

      <!-- ============ 右侧：优化结果 ============ -->
      <div class="opt-output">
        <el-skeleton v-if="generating" :rows="10" animated />

        <div v-else-if="result" class="ent-card opt-result">
          <div class="opt-result__head">
            <div>
              <h3>AI 优化结果</h3>
              <div class="opt-result__meta">
                <ConfidenceTag :value="result.confidence" />
                <span class="opt-src"><el-icon><Link /></el-icon> 参考：{{ result.sources.join(" · ") }}</span>
              </div>
            </div>
            <div class="opt-result__ops">
              <el-tooltip content="在线编辑生成结果" placement="top">
                <el-button :type="editMode ? 'primary' : 'default'" @click="editMode = !editMode">
                  <el-icon><EditPen /></el-icon> {{ editMode ? "完成编辑" : "编辑" }}
                </el-button>
              </el-tooltip>
              <el-tooltip content="复制为可直接粘贴到招聘平台的格式" placement="top">
                <el-button @click="copyResult"><el-icon><CopyDocument /></el-icon> 复制内容</el-button>
              </el-tooltip>
            </div>
          </div>

          <!-- 岗位名称 -->
          <div class="opt-block">
            <label class="opt-label">岗位名称</label>
            <el-input v-if="editMode" v-model="result.name" />
            <p v-else class="opt-text opt-text--title">{{ result.name }}</p>
          </div>

          <!-- 岗位介绍 -->
          <div class="opt-block">
            <label class="opt-label">岗位介绍</label>
            <el-input v-if="editMode" v-model="result.intro" type="textarea" :rows="3" />
            <p v-else class="opt-text">{{ result.intro }}</p>
          </div>

          <!-- 岗位职责 -->
          <div class="opt-block">
            <label class="opt-label">岗位职责</label>
            <template v-if="editMode">
              <div v-for="(r, i) in result.responsibilities" :key="i" class="opt-listedit">
                <el-input v-model="result.responsibilities[i]" size="default" />
                <el-button link type="danger" @click="result.responsibilities.splice(i, 1)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <el-button size="small" @click="result.responsibilities.push('')">
                <el-icon><Plus /></el-icon> 添加职责
              </el-button>
            </template>
            <ul v-else class="opt-ul">
              <li v-for="(r, i) in result.responsibilities" :key="i">{{ r }}</li>
            </ul>
          </div>

          <!-- 任职要求 -->
          <div class="opt-block">
            <label class="opt-label">任职要求</label>
            <template v-if="editMode">
              <div v-for="(r, i) in result.requirements" :key="i" class="opt-listedit">
                <el-input v-model="result.requirements[i]" size="default" />
                <el-button link type="danger" @click="result.requirements.splice(i, 1)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
              <el-button size="small" @click="result.requirements.push('')">
                <el-icon><Plus /></el-icon> 添加要求
              </el-button>
            </template>
            <ul v-else class="opt-ul">
              <li v-for="(r, i) in result.requirements" :key="i">{{ r }}</li>
            </ul>
          </div>

          <!-- 必备技能 -->
          <div class="opt-block">
            <label class="opt-label">必备技能</label>
            <div class="opt-tags">
              <el-tag
                v-for="(s, i) in result.requiredSkills"
                :key="s"
                :closable="editMode"
                type="primary"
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
            <label class="opt-label">加分技能</label>
            <div class="opt-tags">
              <el-tag
                v-for="(s, i) in result.preferredSkills"
                :key="s"
                :closable="editMode"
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

          <!-- 底部操作 -->
          <div class="opt-actions">
            <el-button @click="generate"><el-icon><Refresh /></el-icon> 重新生成</el-button>
            <el-button @click="saveDraft"><el-icon><Document /></el-icon> 保存草稿</el-button>
            <el-button type="primary" @click="saveAndPublish">
              <el-icon><Promotion /></el-icon> 保存并去发布
            </el-button>
          </div>
        </div>

        <div v-else class="ent-card opt-empty">
          <el-empty description="填写左侧信息并生成优化方案" />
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
  Delete,
  Plus,
  Refresh,
  Promotion,
  Document,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import ConfidenceTag from "@/views/enterprise/components/ConfidenceTag.vue";
import { getOptimizableJobs, generateOptimizedJob, saveOptimizedVersion } from "@/api/enterprise/jobOptimization";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

const router = useRouter();
const draftStore = useEnterpriseJobDraftStore();

const modeOptions = [
  { label: "已有岗位", value: "existing" },
  { label: "新建岗位", value: "new" },
];
const inputMode = ref("existing");
const selectedJobId = ref("");
const newJob = ref({ company: "", name: "", dept: "", location: "", desc: "" });
const requirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
const generating = ref(false);
const editMode = ref(false);
const jobOptions = ref([]);
const result = ref(null);

const newRequiredSkill = ref("");
const newPreferredSkill = ref("");

const currentJob = computed(() => jobOptions.value.find((j) => j.id === selectedJobId.value) || null);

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
  if (inputMode.value === "new" && !newJob.value.name.trim()) {
    ElMessage.warning("请输入新岗位名称");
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

// 组装草稿数据
const buildDraft = () => {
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
  };
};

// 仅保存草稿，不跳转
const saveDraft = () => {
  draftStore.saveDraft(buildDraft());
  saveOptimizedVersion({ name: result.value.name });
  ElMessage.success("已保存为岗位草稿");
};

// 保存为岗位草稿并跳转发布页定位高亮
const saveAndPublish = () => {
  const draftId = draftStore.saveDraft(buildDraft());
  saveOptimizedVersion({ name: result.value.name });
  ElMessage.success("已保存为岗位草稿，正在前往发布页");
  router.push({ path: "/enterprise/jobs", query: { status: "draft", focus: draftId } });
};
</script>

<style scoped lang="scss">
.opt-page { padding-bottom: 24px; }

.opt-layout {
  display: grid;
  grid-template-columns: minmax(0, 400px) minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

/* 左侧输入区 */
.opt-input { position: sticky; top: 76px; }
.opt-seg { margin-bottom: 18px; }
.opt-field { margin-bottom: 16px; }
.opt-field__label { display: block; font-size: 14px; font-weight: 600; color: #1f2d3d; margin-bottom: 8px; }
.opt-full { width: 100%; }
.opt-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.opt-grid .opt-field { margin-bottom: 8px; }

.opt-origin {
  padding: 14px 16px;
  background: #f6faff;
  border: 1px solid #e0ecfb;
  border-radius: 8px;
  margin-bottom: 16px;
}
.opt-origin__title { font-size: 13px; font-weight: 600; color: #409eff; margin-bottom: 8px; }
.opt-origin__intro { margin: 0 0 10px; font-size: 13px; line-height: 1.7; color: #475569; }
.opt-origin__skills { display: flex; flex-wrap: wrap; gap: 6px; }

.opt-input__foot {
  display: flex; align-items: center; justify-content: space-between;
  gap: 12px; flex-wrap: wrap; margin-top: 8px;
}
.opt-hint { display: inline-flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }

/* 右侧结果区 */
.opt-output { min-width: 0; }
.opt-empty { display: flex; align-items: center; justify-content: center; min-height: 420px; }

.opt-result__head {
  display: flex; justify-content: space-between; align-items: flex-start;
  gap: 16px; flex-wrap: wrap; margin-bottom: 8px;
}
.opt-result__head h3 { margin: 0 0 8px; font-size: 20px; }
.opt-result__meta { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.opt-src { display: inline-flex; align-items: center; gap: 4px; color: #94a3b8; font-size: 12px; }
.opt-result__ops { display: flex; gap: 8px; }

.opt-block { margin: 18px 0; }
.opt-label {
  display: block; font-size: 14px; font-weight: 700; color: #1f2d3d;
  margin-bottom: 8px; padding-left: 8px; border-left: 3px solid #409eff;
}
.opt-text { margin: 0; color: #475569; line-height: 1.8; font-size: 14px; }
.opt-text--title { font-size: 17px; font-weight: 700; color: #1f2d3d; }
.opt-ul { margin: 0; padding-left: 18px; color: #475569; line-height: 1.9; font-size: 14px; }
.opt-listedit { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.opt-tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.opt-tag-input { width: 100px; }

.opt-actions {
  display: flex; justify-content: flex-end; gap: 12px; flex-wrap: wrap;
  margin-top: 24px; padding-top: 16px; border-top: 1px solid #eef2f7;
}

@media (max-width: 1024px) {
  .opt-layout { grid-template-columns: 1fr; }
  .opt-input { position: static; }
}
@media (max-width: 640px) {
  .opt-grid { grid-template-columns: 1fr; }
}
</style>
