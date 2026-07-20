<template>
  <div class="ent-page opt-page">
    <PageHeader title="岗位智能优化" subtitle="结合行业趋势生成岗位能力标准，人机协同、结果可编辑" />

    <!-- 顶部输入区：分段选择「已有岗位 / 新岗位方向」 + 业务需求 -->
    <div class="ent-card opt-input">
      <el-segmented v-model="inputMode" :options="modeOptions" class="opt-seg" />

      <div class="opt-input__row">
        <el-select
          v-if="inputMode === 'existing'"
          v-model="selectedJobId"
          placeholder="请选择要优化的企业岗位"
          class="opt-field-ctrl"
        >
          <el-option v-for="j in jobOptions" :key="j.id" :label="`${j.name}（${j.version}）`" :value="j.id" />
        </el-select>
        <el-input
          v-else
          v-model="newJobName"
          placeholder="请输入新岗位方向，例如：AI增强的后端工程师"
          class="opt-field-ctrl"
        />
      </div>

      <el-input
        v-model="requirement"
        type="textarea"
        :rows="3"
        class="opt-req"
        placeholder="请输入本次业务变化，例如：我们正在增加大模型应用能力，希望岗位覆盖知识库和智能体开发。"
      />

      <div class="opt-input__foot">
        <span class="opt-hint"><el-icon><InfoFilled /></el-icon> AI 生成结果仅供参考，请结合企业实际情况编辑后使用</span>
        <el-button type="primary" :loading="generating" @click="generate">
          <el-icon v-if="!generating"><MagicStick /></el-icon>
          {{ generating ? "AI 分析行业趋势中..." : "生成优化方案" }}
        </el-button>
      </div>
    </div>

    <!-- 生成中骨架 -->
    <el-skeleton v-if="generating" :rows="8" animated />

    <!-- 优化结果：可在线编辑 -->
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
          <el-button :type="editMode ? 'primary' : 'default'" @click="editMode = !editMode">
            <el-icon><EditPen /></el-icon> {{ editMode ? "完成编辑" : "编辑" }}
          </el-button>
          <el-button @click="copyResult"><el-icon><CopyDocument /></el-icon> 复制内容</el-button>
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
        <el-button type="primary" @click="saveAndPublish">
          <el-icon><Promotion /></el-icon> 保存并去发布
        </el-button>
      </div>
    </div>

    <el-empty v-else description="请输入业务需求并生成优化方案" />
  </div>
</template>

<script setup>
import { ref } from "vue";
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
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import ConfidenceTag from "@/views/enterprise/components/ConfidenceTag.vue";
import { getOptimizableJobs, generateOptimizedJob, saveOptimizedVersion } from "@/api/enterprise/jobOptimization";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

const router = useRouter();
const draftStore = useEnterpriseJobDraftStore();

const modeOptions = [
  { label: "优化已有岗位", value: "existing" },
  { label: "生成新岗位", value: "new" },
];
const inputMode = ref("existing");
const selectedJobId = ref("");
const newJobName = ref("");
const requirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
const generating = ref(false);
const editMode = ref(false);
const jobOptions = ref([]);
const result = ref(null);

const newRequiredSkill = ref("");
const newPreferredSkill = ref("");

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
  if (inputMode.value === "new" && !newJobName.value.trim()) {
    ElMessage.warning("请输入新岗位方向");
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
      newJob: { name: newJobName.value },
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

// 复制优化结果为纯文本
const copyResult = async () => {
  const r = result.value;
  const text = [
    `【岗位名称】${r.name}`,
    `【岗位介绍】${r.intro}`,
    `【岗位职责】\n${r.responsibilities.map((i) => `· ${i}`).join("\n")}`,
    `【任职要求】\n${r.requirements.map((i) => `· ${i}`).join("\n")}`,
    `【必备技能】${r.requiredSkills.join("、")}`,
    `【加分技能】${r.preferredSkills.join("、")}`,
  ].join("\n\n");
  try {
    await navigator.clipboard.writeText(text);
    ElMessage.success("已复制到剪贴板");
  } catch (e) {
    ElMessage.warning("当前环境不支持自动复制，请手动选择文本");
  }
};

// 保存为岗位草稿并跳转发布页定位
const saveAndPublish = () => {
  const r = result.value;
  const draftId = draftStore.saveDraft({
    sourceType: "optimization",
    sourceId: inputMode.value === "existing" ? selectedJobId.value : "",
    name: r.name,
    intro: r.intro,
    responsibilities: [...r.responsibilities],
    requirements: [...r.requirements],
    requiredSkills: [...r.requiredSkills],
    preferredSkills: [...r.preferredSkills],
    businessRequirement: requirement.value,
  });
  // 一并保存为岗位版本（mock）
  saveOptimizedVersion({ name: r.name });
  ElMessage.success("已保存为岗位草稿");
  router.push({ path: "/enterprise/jobs", query: { focus: draftId } });
};
</script>

<style scoped lang="scss">
.opt-page { padding-bottom: 24px; }

/* 输入区 */
.opt-seg { margin-bottom: 16px; }
.opt-input__row { margin-bottom: 12px; }
.opt-field-ctrl { width: 360px; max-width: 100%; }
.opt-req { margin-bottom: 12px; }
.opt-input__foot {
  display: flex; align-items: center; justify-content: space-between;
  gap: 12px; flex-wrap: wrap;
}
.opt-hint { display: inline-flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }

/* 结果区 */
.opt-result__head {
  display: flex; justify-content: space-between; align-items: flex-start;
  gap: 16px; flex-wrap: wrap; margin-bottom: 8px;
}
.opt-result__head h3 { margin: 0 0 8px; font-size: 18px; }
.opt-result__meta { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.opt-src { display: inline-flex; align-items: center; gap: 4px; color: #94a3b8; font-size: 12px; }
.opt-result__ops { display: flex; gap: 8px; }

.opt-block { margin: 18px 0; }
.opt-label {
  display: block; font-size: 13px; font-weight: 700; color: #1f2d3d;
  margin-bottom: 8px; padding-left: 8px; border-left: 3px solid #409eff;
}
.opt-text { margin: 0; color: #475569; line-height: 1.8; }
.opt-text--title { font-size: 16px; font-weight: 700; color: #1f2d3d; }
.opt-ul { margin: 0; padding-left: 18px; color: #475569; line-height: 1.9; }
.opt-listedit { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.opt-tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.opt-tag-input { width: 100px; }

.opt-actions {
  display: flex; justify-content: flex-end; gap: 12px;
  margin-top: 24px; padding-top: 16px; border-top: 1px solid #eef2f7;
}
</style>
