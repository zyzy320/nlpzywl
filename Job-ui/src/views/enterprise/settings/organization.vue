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
      <section class="org-hero">
        <div class="org-hero__bg">
          <div class="org-hero__glow org-hero__glow--1"></div>
          <div class="org-hero__glow org-hero__glow--2"></div>
          <div class="org-hero__grid"></div>
        </div>

        <div class="org-hero__head">
          <div>
            <div class="org-hero__breadcrumb">
              <span class="org-hero__breadcrumb-item">企业设置</span>
              <i class="fa fa-angle-right"></i>
              <span class="org-hero__breadcrumb-item org-hero__breadcrumb-item--active">组织体系</span>
            </div>
            <h1 class="org-hero__title">
              <span class="org-hero__title-accent">组织架构</span>
              与职级体系一体化管理
            </h1>
            <p class="org-hero__subtitle">
              在这里直接编辑部门、完善职级规则，系统会自动检查配置遗漏，
              为岗位发布与人才匹配提供坚实的组织基础。
            </p>
          </div>
          <div class="org-hero__status" :class="{ ready: criticalPendingCount === 0 }">
            <div class="org-hero__status-icon">
              <i :class="criticalPendingCount === 0 ? 'fa fa-check-circle' : 'fa fa-exclamation-triangle'"></i>
            </div>
            <div class="org-hero__status-info">
              <div class="org-hero__status-value">
                {{ criticalPendingCount === 0 ? "配置完整" : `${criticalPendingCount} 项待处理` }}
              </div>
              <div class="org-hero__status-desc">
                {{ criticalPendingCount === 0 ? "当前部门与职级配置完整。" : readinessText }}
              </div>
            </div>
          </div>
        </div>

        <div class="org-stats">
          <div class="org-stat org-stat--blue">
            <div class="org-stat__icon-wrap">
              <div class="org-stat__icon-bg"></div>
              <i class="fa fa-sitemap org-stat__icon"></i>
            </div>
            <div class="org-stat__info">
              <span class="org-stat__label">部门总数</span>
              <div class="org-stat__value-row">
                <strong class="org-stat__value">{{ departmentCount }}</strong>
                <span class="org-stat__badge">{{ rootDepartmentCount }} 个一级</span>
              </div>
            </div>
            <div class="org-stat__deco">
              <div class="org-stat__deco-dot"></div>
              <div class="org-stat__deco-dot org-stat__deco-dot--2"></div>
            </div>
          </div>

          <div class="org-stat org-stat--purple">
            <div class="org-stat__icon-wrap">
              <div class="org-stat__icon-bg"></div>
              <i class="fa fa-layer-group org-stat__icon"></i>
            </div>
            <div class="org-stat__info">
              <span class="org-stat__label">职级层级</span>
              <div class="org-stat__value-row">
                <strong class="org-stat__value">{{ levelCount }}</strong>
                <span class="org-stat__badge org-stat__badge--purple">{{ levelCoverageText }}</span>
              </div>
            </div>
            <div class="org-stat__deco">
              <div class="org-stat__deco-line"></div>
            </div>
          </div>

          <div class="org-stat org-stat--amber">
            <div class="org-stat__icon-wrap">
              <div class="org-stat__icon-bg"></div>
              <i class="fa fa-user-times org-stat__icon"></i>
            </div>
            <div class="org-stat__info">
              <span class="org-stat__label">负责人待补充</span>
              <div class="org-stat__value-row">
                <strong class="org-stat__value">{{ ownerMissingCount }}</strong>
                <span class="org-stat__badge org-stat__badge--amber">
                  {{ ownerMissingCount ? "建议补全" : "已全部补齐" }}
                </span>
              </div>
            </div>
            <div class="org-stat__deco">
              <div class="org-stat__deco-ring"></div>
            </div>
          </div>

          <div class="org-stat org-stat--emerald">
            <div class="org-stat__icon-wrap">
              <div class="org-stat__icon-bg"></div>
              <i class="fa fa-chart-line org-stat__icon"></i>
            </div>
            <div class="org-stat__info">
              <span class="org-stat__label">配置完整度</span>
              <div class="org-stat__value-row">
                <strong class="org-stat__value">{{ completionRate }}%</strong>
                <div class="org-stat__progress">
                  <div class="org-stat__progress-bar" :style="{ width: completionRate + '%' }"></div>
                </div>
              </div>
            </div>
            <div class="org-stat__deco">
              <div class="org-stat__deco-wave"></div>
            </div>
          </div>
        </div>

        <div class="org-check">
          <div class="org-check__head">
            <div class="org-check__title-wrap">
              <i class="fa fa-clipboard-check org-check__title-icon"></i>
              <span class="org-check__title">配置检查清单</span>
            </div>
            <div class="org-check__status" :class="{ pass: criticalPendingCount === 0 }">
              <i :class="criticalPendingCount === 0 ? 'fa fa-check-circle' : 'fa fa-exclamation-circle'"></i>
              {{ criticalPendingCount === 0 ? "全部通过" : "仍需处理" }}
            </div>
          </div>
          <div class="org-check__items">
            <div class="org-check__item" :class="{ done: validationSummary.emptyDepartmentNames === 0 }">
              <div class="org-check__indicator">
                <div class="org-check__dot"></div>
                <div class="org-check__line"></div>
              </div>
              <div class="org-check__content">
                <div class="org-check__icon">
                  <i :class="validationSummary.emptyDepartmentNames === 0 ? 'fa fa-check' : 'fa fa-circle-thin'"></i>
                </div>
                <div class="org-check__text">
                  <span class="org-check__label">部门名称完整性</span>
                  <span class="org-check__desc">
                    {{ validationSummary.emptyDepartmentNames === 0
                      ? "所有部门名称已填写"
                      : `还有 ${validationSummary.emptyDepartmentNames} 个部门未命名` }}
                  </span>
                </div>
                <div class="org-check__count">
                  {{ departmentCount - validationSummary.emptyDepartmentNames }}/{{ departmentCount }}
                </div>
              </div>
            </div>

            <div class="org-check__item" :class="{ done: validationSummary.invalidLevels === 0 && validationSummary.duplicateLevels === 0 }">
              <div class="org-check__indicator">
                <div class="org-check__dot"></div>
              </div>
              <div class="org-check__content">
                <div class="org-check__icon">
                  <i :class="
                    validationSummary.invalidLevels === 0 && validationSummary.duplicateLevels === 0
                      ? 'fa fa-check'
                      : 'fa fa-circle-thin'
                  "></i>
                </div>
                <div class="org-check__text">
                  <span class="org-check__label">职级规则有效性</span>
                  <span class="org-check__desc">
                    {{ validationSummary.invalidLevels === 0 && validationSummary.duplicateLevels === 0
                      ? "职级填写完整且无重复"
                      : `${validationSummary.invalidLevels} 条待补 + ${validationSummary.duplicateLevels} 条重名` }}
                  </span>
                </div>
                <div class="org-check__count">
                  {{ levelCount - validationSummary.invalidLevels - validationSummary.duplicateLevels }}/{{ levelCount }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="org-main-card">
        <div class="org-tabs-nav">
          <div
            class="org-tab"
            :class="{ active: activeTab === 'dept' }"
            @click="activeTab = 'dept'"
          >
            <i class="fa fa-sitemap org-tab__icon"></i>
            <span class="org-tab__text">部门架构</span>
            <span class="org-tab__count">{{ departmentCount }}</span>
            <div class="org-tab__bar"></div>
          </div>
          <div
            class="org-tab"
            :class="{ active: activeTab === 'level' }"
            @click="activeTab = 'level'"
          >
            <i class="fa fa-layer-group org-tab__icon"></i>
            <span class="org-tab__text">职级体系</span>
            <span class="org-tab__count">{{ levelCount }}</span>
            <div class="org-tab__bar"></div>
          </div>
        </div>

        <div class="org-tabs-content">
          <div v-show="activeTab === 'dept'" class="org-tab-pane">
            <div class="org-panel-head">
              <div class="org-panel-head__info">
                <h3 class="org-panel-head__title">
                  <span class="org-panel-head__title-dot"></span>
                  部门架构管理
                </h3>
                <p class="org-panel-head__desc">
                  支持直接编辑部门名称和负责人，层级化管理组织架构，适合先搭骨架再逐步补齐责任人。
                </p>
              </div>
              <div class="org-toolbar">
                <el-input
                  v-model="deptSearch"
                  class="org-search"
                  clearable
                  placeholder="搜索部门或负责人"
                  size="large"
                >
                  <template #prefix><i class="fa fa-search"></i></template>
                </el-input>
                <div class="org-toolbar__group">
                  <el-button class="org-btn" size="large" @click="toggleTreeExpanded(true)">
                    <i class="fa fa-angle-double-down"></i>
                    展开全部
                  </el-button>
                  <el-button class="org-btn" size="large" @click="toggleTreeExpanded(false)">
                    <i class="fa fa-angle-double-up"></i>
                    收起全部
                  </el-button>
                </div>
                <el-button class="org-btn org-btn--primary" size="large" @click="addRootDept">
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
                <el-button class="org-btn org-btn--primary" size="large" @click="addRootDept">
                  <i class="fa fa-plus"></i>
                  新增一级部门
                </el-button>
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
                    <div class="dept-card__level">
                      <span :class="getDeptLevelClass(node.level)">Lv {{ node.level }}</span>
                    </div>
                    <div class="dept-card__body">
                      <div class="dept-card__fields">
                        <div class="dept-field">
                          <label class="dept-field__label">部门名称</label>
                          <el-input
                            v-model="data.label"
                            placeholder="请输入部门名称"
                            maxlength="20"
                            class="dept-field__input dept-field__input--name"
                            size="large"
                          />
                        </div>
                        <div class="dept-field">
                          <label class="dept-field__label">负责人</label>
                          <el-input
                            v-model="data.owner"
                            placeholder="请输入负责人姓名"
                            maxlength="12"
                            class="dept-field__input"
                            size="large"
                          />
                        </div>
                      </div>
                      <div class="dept-card__foot">
                        <span class="dept-card__status" :class="{ empty: !data.owner?.trim() }">
                          <i :class="data.owner?.trim() ? 'fa fa-user-circle' : 'fa fa-user-o'"></i>
                          {{ data.owner?.trim() ? `负责人：${data.owner}` : "负责人待补充" }}
                        </span>
                        <div class="dept-card__ops">
                          <el-button class="dept-op dept-op--add" size="small" @click.stop="addChild(data)">
                            <i class="fa fa-plus-circle"></i>
                            添加子部门
                          </el-button>
                          <el-button class="dept-op dept-op--del" size="small" @click.stop="removeDept(node, data)">
                            <i class="fa fa-trash-o"></i>
                            删除
                          </el-button>
                        </div>
                      </div>
                    </div>
                    <div class="dept-card__accent"></div>
                  </div>
                </template>
              </el-tree>
            </div>
          </div>

          <div v-show="activeTab === 'level'" class="org-tab-pane">
            <div class="org-panel-head">
              <div class="org-panel-head__info">
                <h3 class="org-panel-head__title">
                  <span class="org-panel-head__title-dot org-panel-head__title-dot--purple"></span>
                  职级体系管理
                </h3>
                <p class="org-panel-head__desc">
                  建议把"等级名称 + 关键能力要求 + 对应标准等级"一起维护，便于岗位要求复用和人才评估。
                </p>
              </div>
              <div class="org-toolbar">
                <el-button class="org-btn org-btn--primary" size="large" @click="addLevel">
                  <i class="fa fa-plus"></i>
                  新增职级
                </el-button>
              </div>
            </div>

            <div class="level-tip">
              <div class="level-tip__icon">
                <i class="fa fa-lightbulb-o"></i>
              </div>
              <div class="level-tip__text">
                <strong>小贴士：</strong>
                职级名称尽量保持连续（如 P1 / P2 / P3），能力要求尽量写成可区分的职责或复杂度描述，便于后续岗位匹配使用。
              </div>
            </div>

            <div v-if="!org.levels.length" class="level-empty">
              <div class="level-empty__icon">
                <i class="fa fa-layer-group"></i>
              </div>
              <div class="level-empty__title">暂无职级配置</div>
              <div class="level-empty__desc">点击上方"新增职级"按钮开始创建企业职级体系</div>
              <el-button class="org-btn org-btn--primary" size="large" @click="addLevel">
                <i class="fa fa-plus"></i>
                立即创建
              </el-button>
            </div>

            <div v-else class="level-list">
              <div v-for="(row, index) in org.levels" :key="index" class="level-card" :class="{ 'level-card--warning': !isLevelComplete(row) }">
                <div class="level-card__head">
                  <div class="level-card__rank">
                    <span class="level-card__index">{{ String(index + 1).padStart(2, '0') }}</span>
                    <div class="level-card__rank-badge" :class="getRankBadgeClass(row.standardLevel)">
                      {{ row.level || '未命名' }}
                    </div>
                  </div>
                  <span class="ent-tag level-card__state" :class="isLevelComplete(row) ? 'ent-tag--success' : 'ent-tag--warning'">
                    <i :class="isLevelComplete(row) ? 'fa fa-check' : 'fa fa-exclamation'"></i>
                    {{ isLevelComplete(row) ? "完整" : "待补充" }}
                  </span>
                </div>

                <div class="level-card__body">
                  <div class="level-field">
                    <label class="level-field__label">
                      <i class="fa fa-tag"></i>
                      企业职级编码
                    </label>
                    <el-input
                      v-model="row.level"
                      maxlength="12"
                      placeholder="如 P3、M2"
                      size="large"
                      class="level-field__input level-field__input--code"
                      @blur="row.level = row.level?.trim?.() || ''"
                    />
                  </div>

                  <div class="level-field level-field--wide">
                    <label class="level-field__label">
                      <i class="fa fa-graduation-cap"></i>
                      关键能力要求
                    </label>
                    <el-input
                      v-model="row.requirement"
                      type="textarea"
                      :autosize="{ minRows: 2, maxRows: 4 }"
                      maxlength="120"
                      show-word-limit
                      placeholder="填写该职级应具备的职责、复杂度或影响范围..."
                      class="level-field__textarea"
                      @blur="row.requirement = row.requirement?.trim?.() || ''"
                    />
                  </div>

                  <div class="level-field">
                    <label class="level-field__label">
                      <i class="fa fa-balance-scale"></i>
                      对应标准等级
                    </label>
                    <el-select v-model="row.standardLevel" placeholder="选择标准等级" style="width: 100%" size="large">
                      <el-option v-for="item in standardLevelOptions" :key="item" :label="item" :value="item" />
                    </el-select>
                  </div>
                </div>

                <div class="level-card__foot">
                  <div class="level-card__progress">
                    <div class="level-card__progress-label">完整度</div>
                    <div class="level-card__progress-track">
                      <div
                        class="level-card__progress-bar"
                        :style="{ width: getLevelProgress(row) + '%' }"
                        :class="{ warn: !isLevelComplete(row) }"
                      ></div>
                    </div>
                    <div class="level-card__progress-value">{{ getLevelProgress(row) }}%</div>
                  </div>
                  <el-button class="level-card__del" type="danger" link size="small" @click="removeLevel(index)">
                    <i class="fa fa-trash"></i>
                    删除职级
                  </el-button>
                </div>

                <div class="level-card__accent"></div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <div class="org-action-bar">
        <div class="org-action-bar__bg"></div>
        <div class="org-action-bar__content">
          <div class="org-action-bar__hint">
            <div class="org-action-bar__hint-icon">
              <i class="fa fa-clock-o"></i>
            </div>
            <div class="org-action-bar__hint-text">
              <span class="org-action-bar__hint-label">
                {{ lastSavedAt ? "最近保存时间" : "操作提示" }}
              </span>
              <span class="org-action-bar__hint-value">
                {{ lastSavedAt ? lastSavedAt : "修改后记得保存，系统会自动检查配置完整性" }}
              </span>
            </div>
          </div>
          <div class="org-action-bar__buttons">
            <el-button class="org-action-btn" size="large" @click="save">
              <i class="fa fa-save"></i>
              保存组织体系
            </el-button>
            <el-button class="org-action-btn org-action-btn--primary" size="large" @click="saveAndGoJobs">
              <i class="fa fa-paper-plane"></i>
              保存并发布岗位
            </el-button>
          </div>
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
  return `${complete}/${levelCount.value} 完整`;
});

const completionRate = computed(() => {
  const totalChecks = departmentCount.value + levelCount.value;
  if (totalChecks === 0) return 0;
  const deptOk = departmentCount.value - validationSummary.value.emptyDepartmentNames;
  const levelOk = levelCount.value - validationSummary.value.invalidLevels - validationSummary.value.duplicateLevels;
  return Math.round(((deptOk + levelOk) / totalChecks) * 100);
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

const getLevelProgress = (row) => {
  let count = 0;
  if (row.level?.trim()) count++;
  if (row.requirement?.trim()) count++;
  if (row.standardLevel?.trim()) count++;
  return Math.round((count / 3) * 100);
};

const getRankBadgeClass = (standardLevel) => {
  switch (standardLevel) {
    case "初级": return "level-card__rank-badge--blue";
    case "中级": return "level-card__rank-badge--emerald";
    case "高级": return "level-card__rank-badge--purple";
    case "专家": return "level-card__rank-badge--amber";
    default: return "level-card__rank-badge--slate";
  }
};

const getDeptLevelClass = (level) => {
  if (level <= 1) return "dept-level--root";
  if (level === 2) return "dept-level--child";
  return "dept-level--deep";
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
  const confirmed = await ElMessageBox.confirm(`确认删除部门"${data.label || "未命名部门"}"吗？`, "删除确认", {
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
:root {
  /* === 设计令牌 - 与求职者端青绿色系保持一致 === */
  --org-primary: #0e8297;
  --org-primary-2: #22b8c7;
  --org-primary-3: #1aa0b8;
  --org-primary-4: #e28b25;
  --org-primary-5: #0f766e;
  --org-bg: #f4f7fb;
  --org-bg-2: #ecfeff;
  --org-card: #ffffff;
  --org-border: #e5edf5;
  --org-border-strong: #dcebed;
  --org-text: #164957;
  --org-text-2: #132238;
  --org-text-3: #71858e;
  --org-text-4: #91a0a6;
  --org-shadow-sm: 0 1px 2px rgba(15, 23, 42, 0.04), 0 1px 3px rgba(15, 23, 42, 0.03);
  --org-shadow-md: 0 14px 34px rgba(20, 73, 87, 0.08);
  --org-shadow-lg: 0 16px 38px rgba(20, 73, 87, 0.10);
  --org-shadow-xl: 0 18px 42px rgba(15, 23, 42, 0.12);
  --org-radius-sm: 8px;
  --org-radius-md: 10px;
  --org-radius-lg: 14px;
  --org-radius-xl: 14px;
}

.org-shell {
  display: flex;
  flex-direction: column;
  gap: 22px;
  padding-bottom: 100px;
}

.org-hero {
  position: relative;
  overflow: hidden;
  padding: 32px 32px 28px;
  border-radius: var(--org-radius-xl);
  background:
    linear-gradient(120deg, #ffffff 0%, #ffffff 62%, #ecfeff 100%);
  border: 1px solid var(--org-border-strong);
  box-shadow: var(--org-shadow-md);
}

.org-hero__bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.org-hero__glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.30;
}

.org-hero__glow--1 {
  top: -80px;
  right: -60px;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, #1aa0b8 0%, transparent 70%);
}

.org-hero__glow--2 {
  bottom: -100px;
  left: 10%;
  width: 340px;
  height: 340px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 70%);
}

.org-hero__grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(14, 130, 151, 0.05) 1px, transparent 1px),
    linear-gradient(90deg, rgba(14, 130, 151, 0.05) 1px, transparent 1px);
  background-size: 32px 32px;
  mask-image: radial-gradient(ellipse at center, #000 30%, transparent 75%);
}

.org-hero__head {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 28px;
}

.org-hero__breadcrumb {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  margin-bottom: 16px;
  border-radius: 999px;
  background: rgba(14, 130, 151, 0.08);
  border: 1px solid rgba(14, 130, 151, 0.18);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.03em;
  color: var(--org-primary);
}

.org-hero__breadcrumb-item--active {
  color: var(--org-primary-2);
}

.org-hero__breadcrumb i {
  color: var(--org-text-4);
  font-size: 11px;
}

.org-hero__title {
  margin: 0;
  font-size: 32px;
  font-weight: 800;
  line-height: 1.2;
  color: var(--org-text-2);
  letter-spacing: -0.02em;
}

.org-hero__title-accent {
  background: linear-gradient(135deg, var(--org-primary) 0%, var(--org-primary-2) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.org-hero__subtitle {
  max-width: 640px;
  margin: 14px 0 0;
  font-size: 15px;
  line-height: 1.8;
  color: var(--org-text-3);
}

.org-hero__status {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 280px;
  padding: 20px 22px;
  border-radius: var(--org-radius-lg);
  background: linear-gradient(120deg, #fff8ef 0%, #fef6ea 100%);
  border: 1px solid rgba(226, 139, 37, 0.2);
  box-shadow: 0 12px 28px rgba(226, 139, 37, 0.10);
  transition: all 0.3s ease;
}

.org-hero__status.ready {
  background: linear-gradient(120deg, #ecfeff 0%, #e0f2fe 100%);
  border-color: rgba(34, 184, 199, 0.22);
  box-shadow: 0 12px 28px rgba(26, 160, 184, 0.12);
}

.org-hero__status-icon {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: rgba(226, 139, 37, 0.14);
  color: #c06f14;
  font-size: 22px;
}

.org-hero__status.ready .org-hero__status-icon {
  background: rgba(33, 181, 111, 0.12);
  color: #16a34a;
}

.org-hero__status-value {
  font-size: 18px;
  font-weight: 800;
  color: var(--org-text);
  line-height: 1.2;
}

.org-hero__status-desc {
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.6;
  color: var(--org-text-3);
}

.org-stats {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.org-stat {
  position: relative;
  padding: 20px;
  border-radius: var(--org-radius-lg);
  background: var(--org-card);
  border: 1px solid var(--org-border);
  box-shadow: var(--org-shadow-md);
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}

.org-stat:hover {
  transform: translateY(-3px);
  box-shadow: var(--org-shadow-lg);
}

.org-stat__icon-wrap {
  position: relative;
  margin-bottom: 16px;
}

.org-stat__icon-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  opacity: 0.15;
}

.org-stat--blue .org-stat__icon-bg { background: var(--org-primary); }
.org-stat--purple .org-stat__icon-bg { background: var(--org-primary-2); }
.org-stat--amber .org-stat__icon-bg { background: var(--org-primary-4); }
.org-stat--emerald .org-stat__icon-bg { background: var(--org-primary-5); }

.org-stat__icon {
  position: relative;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.org-stat--blue .org-stat__icon { color: var(--org-primary); }
.org-stat--purple .org-stat__icon { color: var(--org-primary-2); }
.org-stat--amber .org-stat__icon { color: var(--org-primary-4); }
.org-stat--emerald .org-stat__icon { color: var(--org-primary-5); }

.org-stat__info {
  position: relative;
  z-index: 1;
}

.org-stat__label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--org-text-3);
  margin-bottom: 8px;
}

.org-stat__value-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.org-stat__value {
  font-size: 30px;
  font-weight: 800;
  line-height: 1;
  color: var(--org-text);
  letter-spacing: -0.02em;
}

.org-stat__badge {
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(14, 130, 151, 0.1);
  color: var(--org-primary);
  font-size: 11px;
  font-weight: 700;
}

.org-stat__badge--purple {
  background: rgba(34, 184, 199, 0.14);
  color: var(--org-primary-2);
}

.org-stat__badge--amber {
  background: rgba(226, 139, 37, 0.14);
  color: #c06f14;
}

.org-stat__progress {
  flex: 1;
  min-width: 80px;
  height: 6px;
  border-radius: 999px;
  background: #e7eff5;
  overflow: hidden;
}

.org-stat__progress-bar {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, var(--org-primary-2) 0%, var(--org-primary-3) 100%);
  transition: width 0.4s ease;
}

.org-stat__deco {
  position: absolute;
  right: -10px;
  top: 50%;
  transform: translateY(-50%);
  pointer-events: none;
  opacity: 0.2;
}

.org-stat__deco-dot {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 3px solid;
}

.org-stat--blue .org-stat__deco-dot { border-color: var(--org-primary); }
.org-stat--purple .org-stat__deco-line { border-color: var(--org-primary-2); }
.org-stat--amber .org-stat__deco-ring { border-color: var(--org-primary-4); }
.org-stat--emerald .org-stat__deco-wave { border-color: var(--org-primary-5); }

.org-stat__deco-dot--2 {
  position: absolute;
  width: 36px;
  height: 36px;
  top: 12px;
  left: 12px;
}

.org-stat__deco-line {
  width: 70px;
  height: 3px;
  border-radius: 999px;
  background: var(--org-primary-2);
  box-shadow: 0 12px 0 var(--org-primary-2), 0 -12px 0 var(--org-primary-2);
}

.org-stat__deco-ring {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  border: 4px solid var(--org-primary-4);
  border-right-color: transparent;
  animation: spin 8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.org-stat__deco-wave {
  width: 70px;
  height: 40px;
  border: 4px solid var(--org-primary-5);
  border-right: 0;
  border-top-left-radius: 60px;
  border-bottom-left-radius: 60px;
}

.org-check {
  position: relative;
  z-index: 1;
  padding: 22px 24px;
  border-radius: var(--org-radius-lg);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border: 1px solid var(--org-border);
}

.org-check__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.org-check__title-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}

.org-check__title-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, rgba(47, 125, 246, 0.12) 0%, rgba(109, 74, 255, 0.12) 100%);
  color: var(--org-primary);
  font-size: 16px;
}

.org-check__title {
  font-size: 16px;
  font-weight: 700;
  color: var(--org-text);
}

.org-check__status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  border-radius: 999px;
  background: #fef3c7;
  color: #b45309;
  font-size: 13px;
  font-weight: 600;
}

.org-check__status.pass {
  background: #dcfce7;
  color: #15803d;
}

.org-check__items {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.org-check__item {
  position: relative;
  display: flex;
  align-items: stretch;
  gap: 14px;
  padding: 16px 18px;
  border-radius: var(--org-radius-md);
  background: #f8fafc;
  transition: all 0.25s ease;
}

.org-check__item.done {
  background: linear-gradient(135deg, #f0fdf4 0%, #ecfdf5 100%);
}

.org-check__indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 4px;
}

.org-check__dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #cbd5e1;
  flex-shrink: 0;
}

.org-check__item.done .org-check__dot {
  background: #22c55e;
  box-shadow: 0 0 0 4px rgba(34, 197, 94, 0.15);
}

.org-check__line {
  flex: 1;
  width: 2px;
  margin-top: 6px;
  background: linear-gradient(180deg, #cbd5e1 0%, transparent 100%);
}

.org-check__content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.org-check__icon {
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: #e2e8f0;
  color: #94a3b8;
  font-size: 13px;
  transition: all 0.25s ease;
}

.org-check__item.done .org-check__icon {
  background: #22c55e;
  color: #fff;
}

.org-check__text {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.org-check__label {
  font-size: 14px;
  font-weight: 600;
  color: var(--org-text);
}

.org-check__desc {
  font-size: 12px;
  color: var(--org-text-3);
  line-height: 1.5;
}

.org-check__count {
  flex-shrink: 0;
  padding: 5px 12px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid var(--org-border);
  font-size: 12px;
  font-weight: 700;
  color: var(--org-text-2);
}

.org-main-card {
  border-radius: var(--org-radius-xl);
  background: var(--org-card);
  border: 1px solid var(--org-border);
  box-shadow: var(--org-shadow-lg);
  overflow: hidden;
}

.org-tabs-nav {
  position: relative;
  display: flex;
  align-items: stretch;
  padding: 0 12px;
  border-bottom: 1px solid var(--org-border);
  background: linear-gradient(180deg, #fafbff 0%, #ffffff 100%);
}

.org-tab {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 18px 22px 16px;
  cursor: pointer;
  color: var(--org-text-3);
  transition: color 0.2s ease;
}

.org-tab:hover {
  color: var(--org-text-2);
}

.org-tab.active {
  color: var(--org-primary);
}

.org-tab__icon {
  font-size: 15px;
}

.org-tab__text {
  font-size: 15px;
  font-weight: 700;
}

.org-tab__count {
  padding: 3px 10px;
  border-radius: 999px;
  background: #eef2f7;
  color: var(--org-text-3);
  font-size: 11px;
  font-weight: 700;
  transition: all 0.2s ease;
}

.org-tab.active .org-tab__count {
  background: rgba(47, 125, 246, 0.12);
  color: var(--org-primary);
}

.org-tab__bar {
  position: absolute;
  bottom: -1px;
  left: 18px;
  right: 18px;
  height: 3px;
  border-radius: 999px 999px 0 0;
  background: linear-gradient(90deg, var(--org-primary) 0%, var(--org-primary-2) 100%);
  transform: scaleX(0);
  transition: transform 0.25s ease;
}

.org-tab.active .org-tab__bar {
  transform: scaleX(1);
}

.org-tabs-content {
  padding: 28px 32px 32px;
}

.org-tab-pane {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.org-panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
}

.org-panel-head__info {
  flex: 1;
  min-width: 280px;
}

.org-panel-head__title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  color: var(--org-text-2);
}

.org-panel-head__title-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--org-primary) 0%, var(--org-primary-2) 100%);
  box-shadow: 0 0 0 4px rgba(34, 184, 199, 0.2);
}

.org-panel-head__title-dot--purple {
  background: linear-gradient(135deg, var(--org-primary-2) 0%, var(--org-primary-3) 100%);
  box-shadow: 0 0 0 4px rgba(14, 130, 151, 0.2);
}

.org-panel-head__desc {
  margin: 10px 0 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--org-text-3);
}

.org-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.org-toolbar__group {
  display: flex;
  gap: 8px;
}

.org-search {
  width: 280px;
}

.org-btn {
  border-radius: 12px;
  padding: 0 20px;
  font-weight: 600;
  border: 1px solid var(--org-border-strong);
  background: #fff;
  color: var(--org-text-2);
  transition: all 0.2s ease;
}

.org-btn:hover {
  border-color: var(--org-primary);
  color: var(--org-primary);
  background: rgba(47, 125, 246, 0.04);
}

.org-btn--primary {
  border: none;
  background: linear-gradient(135deg, var(--org-primary) 0%, var(--org-primary-2) 100%);
  color: #fff;
  box-shadow: 0 4px 14px rgba(47, 125, 246, 0.3);
}

.org-btn--primary:hover {
  background: linear-gradient(135deg, #1e6fe0 0%, #5d3af0 100%);
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(47, 125, 246, 0.35);
}

.org-tree-wrap {
  padding: 14px;
  border-radius: var(--org-radius-lg);
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
  border: 1px solid var(--org-border);
  min-height: 300px;
}

.dept-card {
  position: relative;
  display: flex;
  align-items: stretch;
  gap: 16px;
  padding: 16px 18px;
  margin: 8px 0;
  border-radius: var(--org-radius-md);
  background: #fff;
  border: 1px solid var(--org-border);
  box-shadow: var(--org-shadow-sm);
  overflow: hidden;
  transition: all 0.25s ease;
}

.dept-card:hover {
  border-color: rgba(47, 125, 246, 0.25);
  box-shadow: var(--org-shadow-md);
}

.dept-card--warning {
  border-color: rgba(245, 158, 11, 0.3);
  background: linear-gradient(180deg, #fffbeb 0%, #ffffff 100%);
}

.dept-card__accent {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, var(--org-primary) 0%, var(--org-primary-2) 100%);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.dept-card:hover .dept-card__accent,
.dept-card--warning .dept-card__accent {
  opacity: 1;
}

.dept-card--warning .dept-card__accent {
  background: linear-gradient(180deg, #f59e0b 0%, #ef4444 100%);
}

.dept-card__level {
  flex-shrink: 0;
  display: flex;
  align-items: flex-start;
  padding-top: 4px;
}

.dept-card__level span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 58px;
  height: 32px;
  padding: 0 12px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.02em;
}

.dept-level--root {
  background: linear-gradient(135deg, rgba(47, 125, 246, 0.12) 0%, rgba(47, 125, 246, 0.08) 100%);
  color: var(--org-primary);
  border: 1px solid rgba(47, 125, 246, 0.2);
}

.dept-level--child {
  background: linear-gradient(135deg, rgba(15, 159, 140, 0.12) 0%, rgba(15, 159, 140, 0.08) 100%);
  color: var(--org-primary-3);
  border: 1px solid rgba(15, 159, 140, 0.2);
}

.dept-level--deep {
  background: linear-gradient(135deg, rgba(109, 74, 255, 0.12) 0%, rgba(109, 74, 255, 0.08) 100%);
  color: var(--org-primary-2);
  border: 1px solid rgba(109, 74, 255, 0.2);
}

.dept-card__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.dept-card__fields {
  display: grid;
  grid-template-columns: minmax(180px, 1.3fr) minmax(140px, 0.9fr);
  gap: 14px;
}

.dept-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.dept-field__label {
  font-size: 12px;
  font-weight: 600;
  color: var(--org-text-3);
  padding-left: 2px;
}

.dept-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding-top: 4px;
  border-top: 1px dashed var(--org-border);
}

.dept-card__status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--org-text-3);
}

.dept-card__status i {
  font-size: 13px;
}

.dept-card__status.empty {
  color: #d97706;
}

.dept-card__ops {
  display: flex;
  align-items: center;
  gap: 6px;
}

.dept-op {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.dept-op--add {
  color: var(--org-primary);
  background: rgba(47, 125, 246, 0.06);
}

.dept-op--add:hover {
  background: rgba(47, 125, 246, 0.12);
}

.dept-op--del {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.06);
}

.dept-op--del:hover {
  background: rgba(239, 68, 68, 0.12);
}

.level-tip {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 18px 22px;
  border-radius: var(--org-radius-md);
  background: linear-gradient(135deg, #fefce8 0%, #fef9c3 100%);
  border: 1px solid rgba(234, 179, 8, 0.2);
}

.level-tip__icon {
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: rgba(234, 179, 8, 0.15);
  color: #ca8a04;
  font-size: 18px;
}

.level-tip__text {
  font-size: 13px;
  line-height: 1.7;
  color: #854d0e;
}

.level-tip__text strong {
  font-weight: 700;
}

.level-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 60px 20px;
  border-radius: var(--org-radius-lg);
  background: linear-gradient(180deg, #f8fafc 0%, #f1f5f9 100%);
  border: 2px dashed var(--org-border-strong);
}

.level-empty__icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 24px;
  background: linear-gradient(135deg, rgba(109, 74, 255, 0.12) 0%, rgba(47, 125, 246, 0.12) 100%);
  color: var(--org-primary-2);
  font-size: 32px;
}

.level-empty__title {
  font-size: 18px;
  font-weight: 700;
  color: var(--org-text);
}

.level-empty__desc {
  font-size: 14px;
  color: var(--org-text-3);
  margin-bottom: 6px;
}

.level-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.level-card {
  position: relative;
  padding: 22px 24px 20px;
  border-radius: var(--org-radius-lg);
  background: #fff;
  border: 1px solid var(--org-border-strong);
  box-shadow: var(--org-shadow-sm);
  overflow: hidden;
  transition: all 0.25s ease;
}

.level-card:hover {
  border-color: rgba(34, 184, 199, 0.30);
  box-shadow: var(--org-shadow-md);
  transform: translateY(-2px);
}

.level-card--warning {
  border-color: rgba(226, 139, 37, 0.3);
  background: linear-gradient(180deg, #fff8ef 0%, #ffffff 100%);
}

.level-card__accent {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, var(--org-primary-2) 0%, var(--org-primary) 100%);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.level-card:hover .level-card__accent,
.level-card--warning .level-card__accent {
  opacity: 1;
}

.level-card--warning .level-card__accent {
  background: linear-gradient(180deg, #e28b25 0%, #c2711a 100%);
}

.level-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--org-border-strong);
}

.level-card__rank {
  display: flex;
  align-items: center;
  gap: 14px;
}

.level-card__index {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #ecfeff 0%, #d9f7fb 100%);
  color: var(--org-primary);
  font-size: 13px;
  font-weight: 800;
  font-family: 'SF Mono', 'Consolas', monospace;
}

.level-card__rank-badge {
  padding: 8px 18px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 0.02em;
}

.level-card__rank-badge--blue {
  background: linear-gradient(135deg, rgba(14, 130, 151, 0.12) 0%, rgba(14, 130, 151, 0.06) 100%);
  color: var(--org-primary);
  border: 1px solid rgba(14, 130, 151, 0.22);
}

.level-card__rank-badge--emerald {
  background: linear-gradient(135deg, rgba(15, 118, 110, 0.12) 0%, rgba(15, 118, 110, 0.06) 100%);
  color: var(--org-primary-5);
  border: 1px solid rgba(15, 118, 110, 0.22);
}

.level-card__rank-badge--purple {
  background: linear-gradient(135deg, rgba(34, 184, 199, 0.14) 0%, rgba(34, 184, 199, 0.08) 100%);
  color: var(--org-primary-3);
  border: 1px solid rgba(34, 184, 199, 0.22);
}

.level-card__rank-badge--amber {
  background: linear-gradient(135deg, rgba(226, 139, 37, 0.14) 0%, rgba(226, 139, 37, 0.08) 100%);
  color: #c06f14;
  border: 1px solid rgba(226, 139, 37, 0.22);
}

.level-card__rank-badge--slate {
  background: linear-gradient(135deg, rgba(100, 116, 139, 0.12) 0%, rgba(100, 116, 139, 0.06) 100%);
  color: #64748b;
  border: 1px solid rgba(100, 116, 139, 0.2);
}

.level-card__state {
  display: inline-flex !important;
  align-items: center;
  gap: 5px;
}

.level-card__body {
  display: grid;
  grid-template-columns: minmax(160px, 0.9fr) minmax(0, 1.8fr) minmax(160px, 0.9fr);
  gap: 16px;
  margin-bottom: 16px;
}

.level-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.level-field--wide {
  min-width: 0;
}

.level-field__label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--org-text-3);
  padding-left: 2px;
}

.level-field__label i {
  font-size: 11px;
  color: var(--org-primary);
}

.level-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 14px;
  border-top: 1px dashed var(--org-border);
}

.level-card__progress {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.level-card__progress-label {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 600;
  color: var(--org-text-3);
}

.level-card__progress-track {
  flex: 1;
  height: 8px;
  border-radius: 999px;
  background: #eef2f7;
  overflow: hidden;
}

.level-card__progress-bar {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, var(--org-primary-5) 0%, #10b981 100%);
  transition: width 0.4s ease;
}

.level-card__progress-bar.warn {
  background: linear-gradient(90deg, #f59e0b 0%, #ef4444 100%);
}

.level-card__progress-value {
  flex-shrink: 0;
  min-width: 42px;
  font-size: 13px;
  font-weight: 800;
  color: var(--org-text-2);
  text-align: right;
}

.level-card__del {
  flex-shrink: 0;
  font-weight: 600;
}

.org-action-bar {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 48px);
  max-width: 1200px;
  z-index: 100;
  border-radius: var(--org-radius-xl);
  overflow: hidden;
  box-shadow: 0 14px 40px rgba(20, 73, 87, 0.14);
}

.org-action-bar__bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(120deg, rgba(255, 255, 255, 0.98) 0%, rgba(255, 255, 255, 0.98) 70%, rgba(236, 254, 255, 0.96) 100%);
  backdrop-filter: blur(20px);
}

.org-action-bar__content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 16px 24px;
}

.org-action-bar__hint {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.org-action-bar__hint-icon {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(14, 130, 151, 0.1) 0%, rgba(34, 184, 199, 0.1) 100%);
  color: var(--org-primary);
  font-size: 16px;
}

.org-action-bar__hint-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.org-action-bar__hint-label {
  font-size: 12px;
  font-weight: 700;
  color: var(--org-text-3);
}

.org-action-bar__hint-value {
  font-size: 14px;
  font-weight: 700;
  color: var(--org-text-2);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.org-action-bar__buttons {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.org-action-btn {
  border-radius: 999px;
  padding: 0 26px;
  height: 44px;
  font-weight: 700;
  font-size: 14px;
  border: 1px solid var(--org-border-strong);
  background: #fff;
  color: var(--org-text-2);
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.org-action-btn:hover {
  border-color: var(--org-primary);
  color: var(--org-primary);
  background: rgba(14, 130, 151, 0.05);
}

.org-action-btn--primary {
  border: none;
  background: linear-gradient(135deg, var(--org-primary-2) 0%, var(--org-primary-3) 100%);
  color: #fff;
  box-shadow: 0 12px 28px rgba(26, 160, 184, 0.26);
}

.org-action-btn--primary:hover {
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 16px 34px rgba(26, 160, 184, 0.34);
}

:deep(.el-tree-node__content) {
  height: auto;
  padding: 0;
  background: transparent !important;
}

:deep(.el-tree-node__expand-icon) {
  color: #64748b;
  margin-right: 8px;
}

:deep(.el-tree) {
  background: transparent;
}

:deep(.el-table .cell) {
  padding-top: 10px;
  padding-bottom: 10px;
}

:deep(.ent-tag) {
  display: inline-flex;
  align-items: center;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  line-height: 1.4;
}

:deep(.ent-tag--success) {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #15803d;
  border: 1px solid rgba(34, 197, 94, 0.25);
}

:deep(.ent-tag--warning) {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #b45309;
  border: 1px solid rgba(245, 158, 11, 0.25);
}

@media (max-width: 1200px) {
  .org-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .level-card__body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 900px) {
  .org-hero {
    padding: 24px 18px 20px;
  }

  .org-hero__head,
  .org-action-bar__content {
    flex-direction: column;
    align-items: stretch;
  }

  .org-hero__title {
    font-size: 24px;
  }

  .org-hero__status {
    min-width: auto;
  }

  .org-check__items,
  .org-stats {
    grid-template-columns: 1fr;
  }

  .org-tabs-content {
    padding: 20px 18px 24px;
  }

  .org-search {
    width: 100%;
  }

  .org-toolbar {
    width: 100%;
  }

  .org-toolbar__group {
    flex: 1;
  }

  .org-toolbar__group .org-btn {
    flex: 1;
  }

  .dept-card {
    flex-direction: column;
    align-items: stretch;
  }

  .dept-card__fields {
    grid-template-columns: 1fr;
  }

  .org-action-bar {
    bottom: 12px;
    width: calc(100% - 24px);
  }

  .org-action-bar__buttons {
    width: 100%;
  }

  .org-action-bar__buttons .org-action-btn {
    flex: 1;
    justify-content: center;
  }
}

@media (max-width: 640px) {
  .org-hero__breadcrumb {
    display: none;
  }

  .org-hero__title {
    font-size: 20px;
  }

  .org-hero__subtitle {
    font-size: 13px;
  }

  .org-stat__value {
    font-size: 24px;
  }

  .org-tabs-nav {
    padding: 0 8px;
  }

  .org-tab {
    padding: 14px 14px 12px;
  }

  .org-tab__text {
    font-size: 13px;
  }

  .level-card {
    padding: 18px 16px 16px;
  }

  .level-card__rank-badge {
    padding: 6px 14px;
    font-size: 14px;
  }

  .level-card__foot {
    flex-direction: column;
    align-items: stretch;
  }

  .level-card__del {
    align-self: flex-end;
  }

  .dept-op {
    flex: 1;
    justify-content: center;
  }
}
</style>