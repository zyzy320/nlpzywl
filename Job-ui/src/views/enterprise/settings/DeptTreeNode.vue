<template>
  <div class="org-node" :class="levelClass">
    <div class="org-node__card" :class="{ 'is-default': isDefault }">
      <div class="org-node__head">
        <span class="org-node__avatar">
          <el-icon><OfficeBuilding /></el-icon>
        </span>
        <span class="org-node__tag">L{{ level }}</span>
        <span v-if="isDefault" class="org-node__default" title="默认部门">
          <el-icon><Star /></el-icon>
          默认
        </span>
      </div>

      <!-- 定高容器：单行名称居中，超两行截断，保证所有卡片等高 -->
      <div class="org-node__name-wrap">
        <strong class="org-node__name" :title="displayName">
          {{ displayName }}
        </strong>
      </div>

      <div class="org-node__owner" :class="{ 'is-empty': !ownerName }">
        <i class="org-node__owner-avatar">{{ ownerInitial }}</i>
        <span class="org-node__owner-name">
          {{ ownerName || "未指派负责人" }}
        </span>
      </div>

      <div class="org-node__count">
        <template v-if="hasChildren">
          {{ children.length }} 个直属 · {{ totalDescendants }} 个下属
        </template>
        <template v-else>末级部门</template>
      </div>

      <div class="org-node__actions">
        <el-button link title="编辑部门" @click="emit('edit', path, data)">
          <el-icon><EditPen /></el-icon>
        </el-button>
        <el-button
          link
          title="新增子部门"
          @click="emit('add-child', path, data)"
        >
          <el-icon><Plus /></el-icon>
        </el-button>
        <el-button
          v-if="data.label?.trim() && !isDefault"
          link
          title="设为默认部门"
          @click="emit('set-default', data.label.trim())"
        >
          <el-icon><Star /></el-icon>
        </el-button>
        <el-button
          link
          class="org-node__danger"
          title="删除部门"
          @click="emit('remove', path, data)"
        >
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>

      <button
        v-if="hasChildren"
        type="button"
        class="org-node__toggle"
        :class="{ 'is-collapsed': collapsed }"
        :aria-label="collapsed ? '展开下级部门' : '收起下级部门'"
        @click="emit('toggle', nodeKey)"
      >
        <el-icon v-if="collapsed"><Plus /></el-icon>
        <el-icon v-else><Minus /></el-icon>
      </button>
    </div>

    <!-- 折叠时提示被隐藏的下级数量，避免信息丢失 -->
    <span v-if="hasChildren && collapsed" class="org-node__folded">
      已折叠 {{ totalDescendants }} 个下级
    </span>

    <div v-if="hasChildren && !collapsed" class="org-node__children">
      <div
        v-for="(child, index) in children"
        :key="child.id || `${nodeKey}-${index}`"
        class="org-node__branch"
      >
        <DeptTreeNode
          :data="child"
          :level="level + 1"
          :path="[...path, index]"
          :default-dept="defaultDept"
          :collapsed-map="collapsedMap"
          @toggle="(key) => emit('toggle', key)"
          @edit="(...payload) => emit('edit', ...payload)"
          @add-child="(...payload) => emit('add-child', ...payload)"
          @set-default="(label) => emit('set-default', label)"
          @remove="(...payload) => emit('remove', ...payload)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import {
  Delete,
  EditPen,
  Minus,
  OfficeBuilding,
  Plus,
  Star,
} from "@element-plus/icons-vue";

defineOptions({ name: "DeptTreeNode" });

const props = defineProps({
  data: { type: Object, required: true },
  level: { type: Number, default: 1 },
  path: { type: Array, default: () => [] },
  defaultDept: { type: String, default: "" },
  collapsedMap: { type: Object, default: () => ({}) },
});

const emit = defineEmits([
  "toggle",
  "edit",
  "add-child",
  "set-default",
  "remove",
]);

const nodeKey = computed(() => props.path.join("-"));
const children = computed(() => props.data.children || []);
const hasChildren = computed(() => children.value.length > 0);
const collapsed = computed(() => Boolean(props.collapsedMap[nodeKey.value]));

const displayName = computed(() => props.data.label?.trim() || "未命名部门");

const isDefault = computed(() => {
  const label = props.data.label?.trim();
  return Boolean(label && label === props.defaultDept);
});

const ownerName = computed(() => props.data.owner?.trim() || "");
const ownerInitial = computed(() =>
  ownerName.value ? ownerName.value.slice(0, 1) : "?",
);

const levelClass = computed(() => `org-node--l${Math.min(props.level, 3)}`);

// 递归统计所有后代数量（含孙级）
const totalDescendants = computed(() => {
  const count = (list) =>
    (list || []).reduce((sum, item) => sum + 1 + count(item.children), 0);
  return count(children.value);
});
</script>

<style scoped>
/* 自上而下的组织架构图：节点居中，子级横向铺开 */
.org-node {
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 所有卡片严格等宽等高，不能用 min-height，
   否则内容差异会让同级子树顶端错位。
   高度 = 上下内边距 16+18 + 各行 30+40+20+16 + 3 个 8px 间距 = 164 */
.org-node__card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  width: 208px;
  height: 164px;
  padding: 16px 16px 18px;
  border-radius: 18px;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.05);
  transition:
    transform 0.22s ease,
    border-color 0.22s ease,
    box-shadow 0.22s ease;
}

/* 顶部色条按层级区分 */
.org-node__card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 18px;
  right: 18px;
  height: 4px;
  border-radius: 0 0 4px 4px;
}

.org-node--l1 > .org-node__card::before {
  background: linear-gradient(90deg, #0e8297 0%, #38bdf8 100%);
}

.org-node--l2 > .org-node__card::before {
  background: linear-gradient(90deg, #0d9488 0%, #5eead4 100%);
}

.org-node--l3 > .org-node__card::before {
  background: linear-gradient(90deg, #b45309 0%, #f59e0b 100%);
}

.org-node__card:hover {
  transform: translateY(-2px);
  border-color: #d0e3ec;
  box-shadow: 0 16px 32px rgba(15, 23, 42, 0.09);
}

.org-node__card.is-default {
  border-color: #f4d79f;
  background: linear-gradient(180deg, #fffdf7 0%, #fffaf0 100%);
}

.org-node__head {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 30px;
  flex: none;
}

.org-node__avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  flex: none;
  border-radius: 10px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 14px;
}

.org-node--l2 > .org-node__card .org-node__avatar {
  background: #edfaf6;
  color: #10826f;
}

.org-node--l3 > .org-node__card .org-node__avatar {
  background: #fdf5e9;
  color: #b4750d;
}

.org-node__tag {
  display: inline-flex;
  align-items: center;
  min-height: 20px;
  padding: 0 8px;
  border-radius: 999px;
  background: #eef5f8;
  border: 1px solid #dce8ee;
  color: #5d8ea8;
  font-size: 10px;
  font-weight: 800;
  font-family: "SF Mono", "Consolas", monospace;
}

/* 两行文字的高度：14.5px × 1.35 × 2 ≈ 40px */
.org-node__name-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  flex: none;
  width: 100%;
}

.org-node__name {
  color: #204454;
  font-size: 14.5px;
  font-weight: 800;
  line-height: 1.35;
  text-align: center;
  word-break: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.org-node__default {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  height: 20px;
  padding: 0 8px;
  flex: none;
  border-radius: 999px;
  background: linear-gradient(135deg, #fff9ec 0%, #fffdf7 100%);
  border: 1px solid #f4d79f;
  color: #c98913;
  font-size: 10.5px;
  font-weight: 800;
  white-space: nowrap;
}

.org-node__default .el-icon {
  font-size: 11px;
}

.org-node__owner {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 20px;
  flex: none;
  max-width: 100%;
  color: #4f6675;
  font-size: 12px;
  font-weight: 700;
}

.org-node__owner-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 19px;
  height: 19px;
  flex: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #0e8297 0%, #38bdf8 100%);
  color: #ffffff;
  font-size: 10px;
  font-weight: 800;
  font-style: normal;
}

.org-node__owner-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.org-node__owner.is-empty {
  color: #9aabb6;
}

.org-node__owner.is-empty .org-node__owner-avatar {
  background: #dbe6ec;
  color: #8ba0ac;
}

.org-node__count {
  display: flex;
  align-items: center;
  height: 16px;
  flex: none;
  color: #8093a0;
  font-size: 11px;
  font-weight: 600;
  text-align: center;
  white-space: nowrap;
}

/* 操作区：悬停时覆盖在卡片底部，避免撑高卡片导致连线错位 */
.org-node__actions {
  position: absolute;
  left: 50%;
  bottom: 8px;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 3px 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid #e4edf2;
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.1);
  opacity: 0;
  pointer-events: none;
  transition:
    opacity 0.2s ease,
    transform 0.2s ease;
}

.org-node__card:hover .org-node__actions,
.org-node__card:focus-within .org-node__actions {
  opacity: 1;
  pointer-events: auto;
}

.org-node__actions :deep(.el-button) {
  width: 26px;
  height: 26px;
  min-height: 26px !important;
  padding: 0 !important;
  margin-left: 0 !important;
  border-radius: 50% !important;
  color: #4b7f92 !important;
}

.org-node__actions :deep(.el-button:hover) {
  background: rgba(14, 130, 151, 0.1) !important;
}

.org-node__actions :deep(.org-node__danger) {
  color: #c76868 !important;
}

.org-node__actions :deep(.org-node__danger:hover) {
  background: rgba(239, 68, 68, 0.1) !important;
}

/* 折叠开关：吸附在卡片底边中点，正好落在连线起点上 */
.org-node__toggle {
  position: absolute;
  left: 50%;
  bottom: -11px;
  transform: translateX(-50%);
  z-index: 2;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 1px solid #dce8ee;
  background: #ffffff;
  color: #5d8ea8;
  cursor: pointer;
  transition:
    border-color 0.22s ease,
    color 0.22s ease,
    box-shadow 0.22s ease;
}

.org-node__toggle .el-icon {
  font-size: 11px;
}

.org-node__toggle:hover {
  border-color: #b8d5e2;
  color: #0e8297;
  box-shadow: 0 4px 12px rgba(14, 130, 151, 0.18);
}

.org-node__folded {
  margin-top: 14px;
  padding: 3px 10px;
  border-radius: 999px;
  background: #f2f7fa;
  border: 1px dashed #cfe0e8;
  color: #7d94a2;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}

/* === 连线 === */
.org-node__children {
  position: relative;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding-top: 34px;
}

/* 父节点向下的主干 */
.org-node__children::before {
  content: "";
  position: absolute;
  top: 0;
  left: 50%;
  width: 2px;
  height: 17px;
  margin-left: -1px;
  background: #d3e3ea;
}

.org-node__branch {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 10px;
}

/* 横向汇流线：逐个子节点拼接，首尾各截掉一半 */
.org-node__branch::before {
  content: "";
  position: absolute;
  top: -17px;
  left: 0;
  right: 0;
  height: 2px;
  background: #d3e3ea;
}

.org-node__branch:first-child::before {
  left: calc(50% - 1px);
  border-radius: 2px 0 0 2px;
}

.org-node__branch:last-child::before {
  right: calc(50% - 1px);
  border-radius: 0 2px 2px 0;
}

/* 独子：不需要横线，主干直接下探 */
.org-node__branch:only-child::before {
  display: none;
}

/* 从汇流线下探到子节点卡片 */
.org-node__branch::after {
  content: "";
  position: absolute;
  top: -17px;
  left: 50%;
  width: 2px;
  height: 17px;
  margin-left: -1px;
  background: #d3e3ea;
}

/* 触屏设备没有 hover，操作区常驻显示 */
@media (hover: none) {
  .org-node__actions {
    opacity: 1;
    pointer-events: auto;
  }
}

@media (max-width: 760px) {
  /* 窄屏收窄卡片，高度同步减去上下各 2px 内边距 */
  .org-node__card {
    width: 176px;
    height: 160px;
    padding: 14px 12px 16px;
  }

  .org-node__branch {
    padding: 0 6px;
  }
}
</style>
