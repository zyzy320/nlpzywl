<template>
  <div class="ent-page">
    <PageHeader title="组织体系" subtitle="维护部门架构与职级体系" @refresh="loadData">
      <template #actions>
        <el-button @click="goProfile">
          <i class="fa fa-building"></i>
          企业管理设置
        </el-button>
      </template>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="10" animated />

    <div v-else class="org-shell">
      <section class="ent-card org-hero">
        <div class="org-hero__main">
          <div>
            <p class="org-eyebrow">企业设置 / 组织体系</p>
            <h2>把组织架构和职级规则放到一个界面里维护</h2>
            <p class="org-summary">
              你可以在这里直接编辑部门、完善职级要求，保存前页面会自动检查明显遗漏。
            </p>
          </div>
          <div class="org-health" :class="{ ready: criticalPendingCount === 0 }">
            <div class="org-health__value">
              {{ criticalPendingCount === 0 ? "配置完整" : `${criticalPendingCount} 项待处理` }}
            </div>
            <p>
              {{ criticalPendingCount === 0 ? "当前部门与职级配置完整。" : readinessText }}
            </p>
          </div>
        </div>

        <div class="org-metrics">
          <article class="org-metric org-metric--blue">
            <span class="org-metric__label">部门数量</span>
            <strong>{{ departmentCount }}</strong>
            <em>{{ rootDepartmentCount }} 个一级部门</em>
          </article>
          <article class="org-metric org-metric--amber">
            <span class="org-metric__label">职级数量</span>
            <strong>{{ levelCount }}</strong>
            <em>{{ levelCoverageText }}</em>
          </article>
          <article class="org-metric org-metric--slate">
            <span class="org-metric__label">负责人待补充</span>
            <strong>{{ ownerMissingCount }}</strong>
            <em>{{ ownerMissingCount ? "建议补全负责人与汇报关系" : "已全部补齐" }}</em>
          </article>
        </div>

        <div class="org-checklist">
          <div class="org-checklist__head">
            <span>当前检查结果</span>
            <span class="org-checklist__status">
              <i :class="criticalPendingCount === 0 ? 'fa fa-check-circle' : 'fa fa-exclamation-circle'"></i>
              {{ criticalPendingCount === 0 ? "已通过" : "仍需处理" }}
            </span>
          </div>
          <ul>
            <li :class="{ done: validationSummary.emptyDepartmentNames === 0 }">
              <i :class="validationSummary.emptyDepartmentNames === 0 ? 'fa fa-check-circle' : 'fa fa-circle-o'"></i>
              部门名称完整
            </li>
            <li :class="{ done: validationSummary.invalidLevels === 0 && validationSummary.duplicateLevels === 0 }">
              <i
                :class="
                  validationSummary.invalidLevels === 0 && validationSummary.duplicateLevels === 0
                    ? 'fa fa-check-circle'
                    : 'fa fa-circle-o'
                "
              ></i>
              职级规则已填写完整且无重名
            </li>
          </ul>
        </div>
      </section>

      <el-tabs v-model="activeTab" class="ent-card org-tabs">
        <el-tab-pane name="dept">
          <template #label>
            <span class="org-tab-label">部门架构 <em>{{ departmentCount }}</em></span>
          </template>

          <section class="org-panel">
            <div class="org-panel__head">
              <div>
                <h3>部门架构</h3>
                <p>支持直接编辑部门名称和负责人，适合先搭骨架再逐步补齐责任人。</p>
              </div>
              <div class="org-toolbar">
                <el-input
                  v-model="deptSearch"
                  class="org-search"
                  clearable
                  placeholder="搜索部门或负责人"
                >
                  <template #prefix><i class="fa fa-search"></i></template>
                </el-input>
                <el-button plain @click="toggleTreeExpanded(true)">
                  <i class="fa fa-angle-double-down"></i>
                  展开全部
                </el-button>
                <el-button plain @click="toggleTreeExpanded(false)">
                  <i class="fa fa-angle-double-up"></i>
                  收起全部
                </el-button>
                <el-button type="primary" @click="addRootDept">
                  <i class="fa fa-plus"></i>
                  新增一级部门
                </el-button>
              </div>
            </div>

            <div class="org-tree-wrap">
              <el-empty
                v-if="!org.departments.length"
                description="还没有部门架构，先新增一个一级部门吧"
              >
                <el-button type="primary" @click="addRootDept">新增一级部门</el-button>
              </el-empty>

              <el-tree
                v-else
                ref="treeRef"
                :data="org.departments"
                :props="{ label: 'label', children: 'children' }"
                node-key="id"
                default-expand-all
                :expand-on-click-node="false"
                :filter-node-method="filterDeptNode"
              >
                <template #default="{ node, data }">
                  <div class="dept-card" :class="{ 'dept-card--warning': !data.label?.trim() || !data.owner?.trim() }">
                    <div class="dept-card__badge">
                      <span :class="getDeptLevelClass(node.level)">Lv{{ node.level }}</span>
                    </div>
                    <div class="dept-card__fields">
                      <el-input
                        v-model="data.label"
                        placeholder="部门名称"
                        maxlength="20"
                        class="dept-card__input dept-card__input--name"
                      />
                      <el-input
                        v-model="data.owner"
                        placeholder="负责人姓名"
                        maxlength="12"
                        class="dept-card__input"
                      />
                    </div>
                    <div class="dept-card__meta">
                      <span class="dept-card__hint" :class="{ empty: !data.owner?.trim() }">
                        {{ data.owner?.trim() ? `负责人：${data.owner}` : "负责人待补充" }}
                      </span>
                    </div>
                    <div class="dept-card__ops">
                      <el-button link type="primary" @click.stop="addChild(data)">
                        添加子部门
                      </el-button>
                      <el-button link type="danger" @click.stop="removeDept(node, data)">
                        删除
                      </el-button>
                    </div>
                  </div>
                </template>
              </el-tree>
            </div>
          </section>
        </el-tab-pane>

        <el-tab-pane name="level">
          <template #label>
            <span class="org-tab-label">职级体系 <em>{{ levelCount }}</em></span>
          </template>

          <section class="org-panel">
            <div class="org-panel__head">
              <div>
                <h3>职级体系</h3>
                <p>建议把“等级名称 + 关键能力要求 + 对应标准等级”一起维护，便于岗位要求复用。</p>
              </div>
              <div class="org-toolbar">
                <el-button type="primary" @click="addLevel">
                  <i class="fa fa-plus"></i>
                  新增职级
                </el-button>
              </div>
            </div>

            <el-alert
              class="level-alert"
              type="info"
              :closable="false"
              show-icon
              title="小建议：职级名称尽量保持连续，如 P1 / P2 / P3；能力要求尽量写成可区分的职责或复杂度。"
            />

            <el-table :data="org.levels" style="width: 100%" empty-text="暂无职级，请先新增">
              <el-table-column label="企业职级" width="140">
                <template #default="{ row }">
                  <el-input
                    v-model="row.level"
                    maxlength="12"
                    placeholder="如 P3"
                    @blur="row.level = row.level?.trim?.() || ''"
                  />
                </template>
              </el-table-column>
              <el-table-column label="能力要求" min-width="320">
                <template #default="{ row }">
                  <el-input
                    v-model="row.requirement"
                    type="textarea"
                    :autosize="{ minRows: 2, maxRows: 4 }"
                    maxlength="120"
                    show-word-limit
                    placeholder="填写该职级应具备的职责、复杂度或影响范围"
                    @blur="row.requirement = row.requirement?.trim?.() || ''"
                  />
                </template>
              </el-table-column>
              <el-table-column label="对应标准等级" width="180">
                <template #default="{ row }">
                  <el-select v-model="row.standardLevel" placeholder="选择标准等级" style="width: 100%">
                    <el-option v-for="item in standardLevelOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <span
                    class="ent-tag"
                    :class="isLevelComplete(row) ? 'ent-tag--success' : 'ent-tag--warning'"
                  >
                    {{ isLevelComplete(row) ? "完整" : "待补充" }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column width="90" fixed="right">
                <template #default="{ $index }">
                  <el-button link type="danger" @click="removeLevel($index)">
                    <i class="fa fa-trash"></i>
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </section>
        </el-tab-pane>
      </el-tabs>

      <div class="settings-actions">
        <div class="settings-actions__hint">
          <i class="fa fa-clock-o"></i>
          <span>{{ lastSavedAt ? `最近保存于 ${lastSavedAt}` : "修改后记得保存，页面会检查部门与职级信息。" }}</span>
        </div>
        <div class="settings-actions__buttons">
          <el-button @click="save">
            <i class="fa fa-save"></i>
            保存组织体系
          </el-button>
          <el-button type="primary" @click="saveAndGoJobs">
            <i class="fa fa-paper-plane"></i>
            保存并去发布岗位
          </el-button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getOrganization, saveOrganization } from "@/api/enterprise/settings";

const router = useRouter();
const loading = ref(true);
const activeTab = ref("dept");
const treeRef = ref(null);
const org = ref({ departments: [], levels: [] });
const deptSearch = ref("");
const lastSavedAt = ref("");
const standardLevelOptions = ["初级", "中级", "高级", "专家"];
let idSeed = 1;

const cloneData = (data) => JSON.parse(JSON.stringify(data));

const walkDepartments = (list, handler) => {
  list.forEach((item) => {
    handler(item);
    if (item.children?.length) {
      walkDepartments(item.children, handler);
    }
  });
};

const departmentCount = computed(() => {
  let count = 0;
  walkDepartments(org.value.departments, () => {
    count += 1;
  });
  return count;
});

const rootDepartmentCount = computed(() => org.value.departments.length);
const ownerMissingCount = computed(() => {
  let count = 0;
  walkDepartments(org.value.departments, (item) => {
    if (!item.owner?.trim()) count += 1;
  });
  return count;
});

const levelCount = computed(() => org.value.levels.length);
const levelCoverageText = computed(() => {
  const complete = org.value.levels.filter((item) => isLevelComplete(item)).length;
  return `${complete}/${levelCount.value} 条规则完整`;
});

const validationSummary = computed(() => {
  let emptyDepartmentNames = 0;
  walkDepartments(org.value.departments, (item) => {
    if (!item.label?.trim()) emptyDepartmentNames += 1;
  });

  const invalidLevels = org.value.levels.filter((item) => !isLevelComplete(item)).length;

  const levelNames = org.value.levels.map((item) => item.level?.trim()).filter(Boolean);
  const duplicateLevels = levelNames.length - new Set(levelNames).size;

  return {
    emptyDepartmentNames,
    invalidLevels,
    duplicateLevels,
  };
});

const criticalPendingCount = computed(
  () =>
    validationSummary.value.emptyDepartmentNames +
    validationSummary.value.invalidLevels +
    validationSummary.value.duplicateLevels
);

const readinessText = computed(() => {
  const issues = [];
  if (validationSummary.value.emptyDepartmentNames) issues.push("补齐部门名称");
  if (validationSummary.value.invalidLevels || validationSummary.value.duplicateLevels) issues.push("修正职级规则");
  return issues.length ? `建议优先处理：${issues.join("、")}。` : "当前配置完整。";
});

const isLevelComplete = (row) =>
  !!row.level?.trim() && !!row.requirement?.trim() && !!row.standardLevel?.trim();

const getDeptLevelClass = (level) => {
  if (level <= 1) return "dept-card__level--root";
  if (level === 2) return "dept-card__level--child";
  return "dept-card__level--deep";
};

const buildSaveTime = () =>
  new Date().toLocaleTimeString("zh-CN", {
    hour: "2-digit",
    minute: "2-digit",
  });

const resetIdSeed = () => {
  idSeed = departmentCount.value + levelCount.value + 1;
};

const loadData = async () => {
  loading.value = true;
  try {
    org.value = cloneData(await getOrganization());
    resetIdSeed();
    await nextTick();
    toggleTreeExpanded(true);
  } finally {
    loading.value = false;
  }
};

const toggleTreeExpanded = (expanded) => {
  const nodes = treeRef.value?.store?.nodesMap;
  if (!nodes) return;
  Object.values(nodes).forEach((node) => {
    if (node.level > 0) {
      node.expanded = expanded;
    }
  });
};

const filterDeptNode = (value, data) => {
  if (!value) return true;
  return data.label?.includes(value) || data.owner?.includes(value);
};

watch(deptSearch, (value) => {
  treeRef.value?.filter(value);
});

const addRootDept = () => {
  org.value.departments.push({
    id: `d-new-${idSeed++}`,
    label: "",
    owner: "",
    children: [],
  });
  nextTick(() => toggleTreeExpanded(true));
};

const addChild = (parent) => {
  if (!parent.children) parent.children = [];
  parent.children.push({
    id: `d-new-${idSeed++}`,
    label: "",
    owner: "",
    children: [],
  });
  nextTick(() => toggleTreeExpanded(true));
};

const removeDept = async (node, data) => {
  const confirmed = await ElMessageBox.confirm(`确认删除部门“${data.label || "未命名部门"}”吗？`, "删除确认", {
    type: "warning",
    confirmButtonText: "删除",
    cancelButtonText: "取消",
  })
    .then(() => true)
    .catch(() => false);
  if (!confirmed) return;

  const parent = node.parent;
  const arr = parent.data.children || parent.data;
  const idx = arr.findIndex((item) => item.id === data.id);
  if (idx > -1) arr.splice(idx, 1);
};

const addLevel = () => {
  org.value.levels.push({
    level: `P${org.value.levels.length + 1}`,
    requirement: "",
    standardLevel: "中级",
  });
  activeTab.value = "level";
};

const removeLevel = (index) => {
  org.value.levels.splice(index, 1);
};

const validateBeforeSave = () => {
  const summary = validationSummary.value;

  if (summary.emptyDepartmentNames) {
    activeTab.value = "dept";
    ElMessage.warning("请补齐所有部门名称后再保存");
    return false;
  }

  if (summary.invalidLevels) {
    activeTab.value = "level";
    ElMessage.warning("请补齐所有职级的名称、能力要求和标准等级");
    return false;
  }

  if (summary.duplicateLevels) {
    activeTab.value = "level";
    ElMessage.warning("企业职级名称存在重复，请调整后再保存");
    return false;
  }

  return true;
};

const save = async () => {
  const passed = validateBeforeSave();
  if (!passed) return;

  await saveOrganization(org.value);
  lastSavedAt.value = buildSaveTime();
  ElMessage.success("组织体系已保存");
};

const saveAndGoJobs = async () => {
  const passed = validateBeforeSave();
  if (!passed) return;

  await saveOrganization(org.value);
  lastSavedAt.value = buildSaveTime();
  ElMessage.success("组织体系已保存，去发布岗位");
  router.push("/enterprise/jobs");
};

const goProfile = () => router.push("/enterprise/settings/profile");

onMounted(loadData);
</script>

<style scoped lang="scss">
.org-shell {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.org-hero {
  padding: 28px;
  border: 1px solid rgba(47, 125, 246, 0.1);
  background:
    radial-gradient(circle at top right, rgba(47, 125, 246, 0.16), transparent 28%),
    linear-gradient(135deg, #f8fbff 0%, #ffffff 48%, #f7f8fc 100%);
}

.org-hero__main {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.org-eyebrow {
  margin: 0 0 10px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: #2f7df6;
}

.org-hero h2 {
  margin: 0;
  font-size: 28px;
  line-height: 1.25;
  color: #1f2d3d;
}

.org-summary {
  max-width: 760px;
  margin: 12px 0 0;
  font-size: 14px;
  line-height: 1.8;
  color: #5b6b82;
}

.org-health {
  min-width: 240px;
  padding: 18px 20px;
  border-radius: 18px;
  background: #fff6e8;
  border: 1px solid rgba(230, 162, 60, 0.24);
  box-shadow: 0 14px 30px rgba(31, 45, 61, 0.05);
}

.org-health.ready {
  background: #effaf5;
  border-color: rgba(33, 181, 111, 0.22);
}

.org-health__value {
  font-size: 22px;
  font-weight: 800;
  color: #1f2d3d;
}

.org-health p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: #6a788d;
}

.org-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.org-metric {
  position: relative;
  padding: 18px;
  border-radius: 18px;
  overflow: hidden;
  background: #fff;
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.org-metric::after {
  content: "";
  position: absolute;
  inset: auto -18px -18px auto;
  width: 78px;
  height: 78px;
  border-radius: 50%;
  opacity: 0.16;
}

.org-metric--blue::after {
  background: #2f7df6;
}

.org-metric--amber::after {
  background: #f59e0b;
}

.org-metric--slate::after {
  background: #475569;
}

.org-metric__label {
  display: block;
  margin-bottom: 10px;
  font-size: 13px;
  color: #64748b;
}

.org-metric strong {
  display: block;
  margin-bottom: 6px;
  font-size: 28px;
  line-height: 1;
  color: #0f172a;
}

.org-metric em {
  font-style: normal;
  font-size: 12px;
  color: #7b8798;
}

.org-checklist {
  padding: 18px 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.15);
}

.org-checklist__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 700;
  color: #24364a;
}

.org-checklist__status {
  font-size: 13px;
  color: #64748b;
}

.org-checklist ul {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 18px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.org-checklist li {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 38px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f8fafc;
  color: #6b7280;
}

.org-checklist li.done {
  color: #1f8f5f;
  background: #f0fdf4;
}

.org-tabs {
  padding: 6px 20px 22px;
}

.org-tab-label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.org-tab-label em {
  min-width: 22px;
  padding: 2px 6px;
  border-radius: 999px;
  background: #eef4ff;
  color: #2f7df6;
  font-size: 12px;
  font-style: normal;
  text-align: center;
}

.org-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.org-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.org-panel__head h3 {
  margin: 0;
  font-size: 18px;
  color: #1f2d3d;
}

.org-panel__head p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.7;
  color: #6b7b90;
}

.org-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.org-search {
  width: 260px;
}

.org-tree-wrap {
  min-height: 240px;
  border-radius: 18px;
  padding: 8px;
  background: #f8fafc;
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.dept-card {
  display: grid;
  grid-template-columns: auto minmax(280px, 1.4fr) minmax(120px, 0.7fr) auto;
  align-items: center;
  gap: 14px;
  width: 100%;
  padding: 14px 16px;
  margin: 6px 0;
  border-radius: 16px;
  background: #fff;
  border: 1px solid rgba(148, 163, 184, 0.16);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.04);
}

.dept-card--warning {
  border-color: rgba(245, 158, 11, 0.35);
  background: linear-gradient(180deg, #fffef8 0%, #ffffff 100%);
}

.dept-card__badge span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 52px;
  height: 34px;
  padding: 0 10px;
  border-radius: 999px;
  background: #edf4ff;
  color: #2f7df6;
  font-size: 12px;
  font-weight: 700;
}

.dept-card__badge .dept-card__level--root {
  background: #edf4ff;
  color: #2f7df6;
}

.dept-card__badge .dept-card__level--child {
  background: #e8fbf6;
  color: #0f9f8c;
}

.dept-card__badge .dept-card__level--deep {
  background: #f2edff;
  color: #6d4aff;
}

.dept-card__fields {
  display: grid;
  grid-template-columns: minmax(160px, 1.2fr) minmax(120px, 0.9fr);
  gap: 12px;
}

.dept-card__meta {
  display: flex;
  justify-content: flex-start;
}

.dept-card__hint {
  font-size: 12px;
  color: #64748b;
}

.dept-card__hint.empty {
  color: #d97706;
}

.dept-card__ops {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: flex-end;
}

.level-alert {
  margin-bottom: 4px;
}

.settings-actions {
  position: sticky;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 20px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid rgba(226, 232, 240, 0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 -6px 18px rgba(15, 23, 42, 0.04);
}

.settings-actions__hint {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}

.settings-actions__buttons {
  display: flex;
  align-items: center;
  gap: 12px;
}

:deep(.el-tree-node__content) {
  height: auto;
  padding: 0;
  background: transparent !important;
}

:deep(.el-tree-node__expand-icon) {
  color: #64748b;
}

:deep(.el-tabs__header) {
  margin-bottom: 20px;
}

:deep(.el-table .cell) {
  padding-top: 10px;
  padding-bottom: 10px;
}

@media (max-width: 1200px) {
  .org-metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dept-card {
    grid-template-columns: auto minmax(0, 1fr);
  }

  .dept-card__meta,
  .dept-card__ops {
    grid-column: 2;
  }
}

@media (max-width: 900px) {
  .org-hero {
    padding: 22px 18px;
  }

  .org-hero__main,
  .settings-actions {
    grid-template-columns: 1fr;
    display: grid;
  }

  .org-checklist ul,
  .org-metrics {
    grid-template-columns: 1fr;
  }

  .org-search {
    width: 100%;
  }

  .org-toolbar,
  .settings-actions__buttons {
    width: 100%;
  }

  .dept-card__fields {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .org-tabs {
    padding: 6px 12px 18px;
  }

  .dept-card {
    padding: 12px;
  }

  .dept-card__ops {
    justify-content: flex-start;
    flex-wrap: wrap;
  }
}
</style>
