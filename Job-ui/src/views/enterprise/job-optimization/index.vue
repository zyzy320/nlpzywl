<template>
  <div class="ent-page opt-page">
    <PageHeader title="岗位智能优化" subtitle="结合行业趋势动态更新岗位能力，人机协同防控 AI 幻觉" />

    <!-- 顶部业务需求输入区 -->
    <div class="ent-card opt-input">
      <el-tabs v-model="inputMode">
        <el-tab-pane label="选择已有企业岗位" name="existing">
          <el-select v-model="selectedJobId" placeholder="请选择岗位" class="opt-select">
            <el-option v-for="j in jobOptions" :key="j.id" :label="`${j.name}（${j.version}）`" :value="j.id" />
          </el-select>
        </el-tab-pane>
        <el-tab-pane label="输入新岗位方向" name="new">
          <el-input v-model="newJobName" placeholder="请输入新岗位方向，例如：AI增强的后端工程师" class="opt-select" />
        </el-tab-pane>
      </el-tabs>

      <el-input
        v-model="requirement"
        type="textarea"
        :rows="3"
        placeholder="请输入本次业务变化，例如：我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。"
      />

      <div class="opt-input__foot">
        <div class="opt-meta">
          <span><i class="fa fa-database"></i> 参考数据源：{{ meta.sourceCount }} 个</span>
          <span><i class="fa fa-clock-o"></i> 预计生成：{{ meta.estimatedTime }}</span>
        </div>
        <el-button type="primary" :loading="generating" @click="generate">
          {{ generating ? "AI分析行业趋势中..." : "生成优化方案" }}
        </el-button>
      </div>
    </div>

    <!-- 左右分栏 Diff -->
    <div v-if="result" class="opt-diff">
      <!-- 左侧：原岗位（只读） -->
      <div class="ent-card opt-col opt-col--origin">
        <div class="opt-col__head">
          <h3>原岗位</h3>
          <span class="ent-tag">v{{ result.original.version }} · {{ result.original.updatedAt }}</span>
        </div>
        <div class="opt-field">
          <label>岗位名称</label>
          <p>{{ result.original.name }}</p>
        </div>
        <div class="opt-field">
          <label>岗位介绍</label>
          <p>{{ result.original.intro }}</p>
        </div>
        <div class="opt-field">
          <label>岗位职责</label>
          <ul>
            <li v-for="(r, i) in result.original.responsibilities" :key="i">{{ r }}</li>
          </ul>
        </div>
        <div class="opt-field">
          <label>必备技能</label>
          <div class="skill-row" v-for="s in result.original.requiredSkills" :key="s.name">
            <span>{{ s.name }}</span>
            <el-progress :percentage="s.weight" :stroke-width="6" :show-text="false" style="width: 120px" />
            <em>{{ s.level }}</em>
          </div>
        </div>
        <div class="opt-field">
          <label>加分技能</label>
          <div class="skill-row" v-for="s in result.original.preferredSkills" :key="s.name">
            <span>{{ s.name }}</span>
            <el-progress :percentage="s.weight" :stroke-width="6" :show-text="false" style="width: 120px" />
          </div>
        </div>
      </div>

      <!-- 右侧：优化建议（可编辑，逐条采纳/驳回） -->
      <div class="ent-card opt-col opt-col--suggest">
        <div class="opt-col__head">
          <h3>优化建议</h3>
          <el-switch v-model="editMode" active-text="手动编辑" inline-prompt />
        </div>

        <div class="opt-field">
          <label>新岗位名称建议</label>
          <el-input v-model="result.suggestion.name" :disabled="!editMode" />
        </div>
        <div class="opt-field">
          <label>新岗位介绍建议</label>
          <el-input v-model="result.suggestion.intro" type="textarea" :rows="3" :disabled="!editMode" />
        </div>

        <!-- 职责建议：逐条采纳/驳回 -->
        <div class="opt-field">
          <label>岗位职责建议</label>
          <div
            v-for="r in activeResponsibilities"
            :key="r.id"
            class="diff-item"
            :class="diffClass(r)"
          >
            <div class="diff-item__main">
              <span class="diff-badge" :class="diffClass(r)">{{ actionLabel(r.action) }}</span>
              <el-input v-if="editMode && r.action !== 'keep'" v-model="r.text" size="small" />
              <span v-else class="diff-text">{{ r.text }}</span>
            </div>
            <div class="diff-item__meta">
              <p><i class="fa fa-info-circle"></i> {{ r.reason }}</p>
              <p class="src"><i class="fa fa-link"></i> {{ r.source }}</p>
              <ConfidenceTag :value="r.confidence" />
            </div>
            <div v-if="r.action !== 'keep'" class="diff-item__actions">
              <el-button size="small" type="success" plain :disabled="r.decision === 'accept'" @click="decide(r, 'accept')">
                <i class="fa fa-check"></i> 采纳
              </el-button>
              <el-button size="small" type="danger" plain :disabled="r.decision === 'reject'" @click="decide(r, 'reject')">
                <i class="fa fa-times"></i> 驳回
              </el-button>
            </div>
          </div>
        </div>

        <!-- 新增技能 -->
        <div class="opt-field">
          <label>新增技能</label>
          <div v-for="s in activeAddSkills" :key="s.id" class="diff-item diff-add">
            <div class="diff-item__main">
              <span class="diff-badge diff-add">新增</span>
              <span class="diff-text">{{ s.name }}</span>
              <el-input-number v-if="editMode" v-model="s.weight" :min="0" :max="100" size="small" controls-position="right" style="width: 110px" />
              <span v-else class="skill-weight">权重 {{ s.weight }}</span>
            </div>
            <div class="diff-item__meta">
              <p><i class="fa fa-info-circle"></i> {{ s.reason }}</p>
              <p class="src"><i class="fa fa-link"></i> {{ s.source }}</p>
              <ConfidenceTag :value="s.confidence" />
            </div>
            <div class="diff-item__actions">
              <el-button size="small" type="success" plain :disabled="s.decision === 'accept'" @click="decide(s, 'accept')">
                <i class="fa fa-check"></i> 采纳
              </el-button>
              <el-button size="small" type="danger" plain :disabled="s.decision === 'reject'" @click="decide(s, 'reject')">
                <i class="fa fa-times"></i> 驳回
              </el-button>
            </div>
          </div>
        </div>

        <!-- 删除技能 -->
        <div class="opt-field">
          <label>删除技能</label>
          <div v-for="s in activeRemoveSkills" :key="s.id" class="diff-item diff-remove">
            <div class="diff-item__main">
              <span class="diff-badge diff-remove">删除</span>
              <span class="diff-text strike">{{ s.name }}</span>
            </div>
            <div class="diff-item__meta">
              <p><i class="fa fa-info-circle"></i> {{ s.reason }}</p>
              <p class="src"><i class="fa fa-link"></i> {{ s.source }}</p>
              <ConfidenceTag :value="s.confidence" />
            </div>
            <div class="diff-item__actions">
              <el-button size="small" type="success" plain :disabled="s.decision === 'accept'" @click="decide(s, 'accept')">
                <i class="fa fa-check"></i> 采纳
              </el-button>
              <el-button size="small" type="danger" plain :disabled="s.decision === 'reject'" @click="decide(s, 'reject')">
                <i class="fa fa-times"></i> 驳回
              </el-button>
            </div>
          </div>
        </div>

        <!-- 技能等级变化 -->
        <div class="opt-field">
          <label>技能等级变化</label>
          <div v-for="s in activeLevelChanges" :key="s.id" class="diff-item diff-level">
            <div class="diff-item__main">
              <span class="diff-badge diff-level">等级</span>
              <span class="diff-text">{{ s.name }}：{{ s.from }} → <strong>{{ s.to }}</strong></span>
            </div>
            <div class="diff-item__meta">
              <p><i class="fa fa-info-circle"></i> {{ s.reason }}</p>
              <p class="src"><i class="fa fa-link"></i> {{ s.source }}</p>
              <ConfidenceTag :value="s.confidence" />
            </div>
            <div class="diff-item__actions">
              <el-button size="small" type="success" plain :disabled="s.decision === 'accept'" @click="decide(s, 'accept')">
                <i class="fa fa-check"></i> 采纳
              </el-button>
              <el-button size="small" type="danger" plain :disabled="s.decision === 'reject'" @click="decide(s, 'reject')">
                <i class="fa fa-times"></i> 驳回
              </el-button>
            </div>
          </div>
        </div>

        <!-- 已忽略建议（可恢复） -->
        <div v-if="rejectedItems.length" class="opt-field">
          <el-collapse>
            <el-collapse-item :title="`已忽略建议（${rejectedItems.length}）`">
              <div v-for="item in rejectedItems" :key="item.id" class="rejected-row">
                <span class="diff-text">{{ item.text || item.name }}</span>
                <el-button size="small" link type="primary" @click="restore(item)">恢复</el-button>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>
    </div>

    <el-empty v-else-if="!generating" description="请输入业务需求并生成优化方案" />

    <!-- 底部固定操作栏 -->
    <div v-if="result" class="opt-actionbar">
      <el-button @click="editMode = !editMode"><i class="fa fa-edit"></i> {{ editMode ? "退出编辑" : "手动编辑" }}</el-button>
      <el-button @click="generate"><i class="fa fa-refresh"></i> 重新生成</el-button>
      <el-button type="primary" @click="saveVersion"><i class="fa fa-save"></i> 保存为新版本</el-button>
      <el-button type="success" @click="useForPublish"><i class="fa fa-share"></i> 直接用于岗位发布</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import ConfidenceTag from "@/views/enterprise/components/ConfidenceTag.vue";
import { getOptimizableJobs, generateOptimization, saveOptimizedVersion } from "@/api/enterprise/jobOptimization";

const router = useRouter();
const inputMode = ref("existing");
const selectedJobId = ref("");
const newJobName = ref("");
const requirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
const generating = ref(false);
const editMode = ref(false);
const jobOptions = ref([]);
const meta = ref({ sourceCount: 0, estimatedTime: "-" });
const result = ref(null);

// 初始化岗位下拉
getOptimizableJobs().then((list) => {
  jobOptions.value = list;
  if (list.length) selectedJobId.value = list[0].id;
});

// 生成优化方案
const generate = async () => {
  if (inputMode.value === "existing" && !selectedJobId.value) {
    ElMessage.warning("请先选择岗位");
    return;
  }
  if (!requirement.value.trim()) {
    ElMessage.warning("请输入业务需求");
    return;
  }
  generating.value = true;
  try {
    const res = await generateOptimization({ jobId: selectedJobId.value, requirement: requirement.value });
    // 为每条建议初始化决策状态（默认待定）
    const initDecision = (arr) => arr.forEach((i) => (i.decision = ""));
    initDecision(res.suggestion.responsibilities);
    initDecision(res.suggestion.addSkills);
    initDecision(res.suggestion.removeSkills);
    initDecision(res.suggestion.levelChanges);
    result.value = res;
    meta.value = res.meta;
  } finally {
    generating.value = false;
  }
};

// 逐条决策
const decide = (item, decision) => {
  item.decision = decision;
};
const restore = (item) => {
  item.decision = "";
};

// 未被驳回的建议
const notRejected = (arr) => arr.filter((i) => i.decision !== "reject");
const activeResponsibilities = computed(() => notRejected(result.value?.suggestion.responsibilities || []));
const activeAddSkills = computed(() => notRejected(result.value?.suggestion.addSkills || []));
const activeRemoveSkills = computed(() => notRejected(result.value?.suggestion.removeSkills || []));
const activeLevelChanges = computed(() => notRejected(result.value?.suggestion.levelChanges || []));

// 已驳回项汇总（可恢复）
const rejectedItems = computed(() => {
  if (!result.value) return [];
  const s = result.value.suggestion;
  return [...s.responsibilities, ...s.addSkills, ...s.removeSkills, ...s.levelChanges].filter(
    (i) => i.decision === "reject"
  );
});

// 未处理建议数量（keep 类无需处理）
const pendingCount = computed(() => {
  if (!result.value) return 0;
  const s = result.value.suggestion;
  const all = [
    ...s.responsibilities.filter((r) => r.action !== "keep"),
    ...s.addSkills,
    ...s.removeSkills,
    ...s.levelChanges,
  ];
  return all.filter((i) => !i.decision).length;
});

const diffClass = (item) => {
  if (item.action === "add") return "diff-add";
  if (item.action === "remove") return "diff-remove";
  if (item.action === "keep") return "diff-keep";
  return "";
};
const actionLabel = (action) => ({ add: "新增", remove: "删除", keep: "保留" }[action] || "");

const saveVersion = async () => {
  if (pendingCount.value > 0) {
    const confirmed = await ElMessageBox.confirm(
      `还有 ${pendingCount.value} 项建议未审核，确认保存？`,
      "提示",
      { type: "warning" }
    ).catch(() => false);
    if (!confirmed) return;
  }
  const name = await ElMessageBox.prompt("请输入新版本名称", "保存为新版本", {
    inputValue: `${result.value.suggestion.name} v${new Date().toISOString().slice(0, 10)}`,
  }).catch(() => null);
  if (!name) return;
  await saveOptimizedVersion({ name: name.value });
  ElMessage.success("已保存为新版本");
};

const useForPublish = () => {
  router.push({ path: "/enterprise/jobs/create", query: { from: "optimization" } });
};
</script>

<style scoped lang="scss">
.opt-page {
  padding-bottom: 72px;
}
.opt-select {
  width: 320px;
  max-width: 100%;
}
.opt-input :deep(.el-textarea) {
  margin-top: 8px;
}
.opt-input__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  flex-wrap: wrap;
  gap: 12px;
}
.opt-meta {
  display: flex;
  gap: 18px;
  color: #64748b;
  font-size: 13px;
}
.opt-diff {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  align-items: start;
}
.opt-col__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e6ebf2;
}
.opt-col__head h3 {
  margin: 0;
  font-size: 16px;
}
.opt-col--origin {
  background: #fafbfc;
}
.opt-field {
  margin-bottom: 16px;
}
.opt-field > label {
  display: block;
  font-size: 13px;
  font-weight: 700;
  color: #475569;
  margin-bottom: 6px;
}
.opt-field ul {
  margin: 0;
  padding-left: 18px;
}
.opt-field ul li {
  margin-bottom: 4px;
  color: #1f2d3d;
}
.skill-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}
.skill-row span {
  min-width: 120px;
}
.skill-row em {
  color: #64748b;
  font-style: normal;
  font-size: 12px;
}
.diff-item {
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  padding: 10px 12px;
  margin-bottom: 10px;
  background: #fff;
}
.diff-item.diff-add {
  border-left: 3px solid #67c23a;
}
.diff-item.diff-remove {
  border-left: 3px solid #f56c6c;
}
.diff-item.diff-level {
  border-left: 3px solid #e6a23c;
}
.diff-item.diff-keep {
  border-left: 3px solid #dcdfe6;
}
.diff-item__main {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.diff-badge {
  font-size: 12px;
  padding: 1px 8px;
  border-radius: 4px;
  color: #fff;
  flex-shrink: 0;
}
.diff-badge.diff-add { background: #67c23a; }
.diff-badge.diff-remove { background: #f56c6c; }
.diff-badge.diff-level { background: #e6a23c; }
.diff-badge.diff-keep { background: #c0c4cc; }
.diff-text { color: #1f2d3d; }
.diff-text.strike { text-decoration: line-through; color: #f56c6c; }
.skill-weight { color: #64748b; font-size: 12px; }
.diff-item__meta {
  margin: 8px 0;
  font-size: 12px;
  color: #64748b;
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.diff-item__meta .src { color: #909399; }
.diff-item__actions {
  display: flex;
  gap: 8px;
}
.rejected-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
}
.opt-actionbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 90;
  background: #fff;
  border-top: 1px solid #e6ebf2;
  padding: 12px 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.05);
}
@media (max-width: 900px) {
  .opt-diff { grid-template-columns: 1fr; }
  .opt-actionbar { padding: 10px 12px; flex-wrap: wrap; }
}
</style>
