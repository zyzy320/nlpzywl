<template>
  <div
    class="org-node"
    :class="[
      levelClass,
      { 'org-node--last': isLast, 'org-node--child': level > 1 },
    ]"
  >
    <div class="org-node__entry">
      <button
        v-if="hasChildren"
        type="button"
        class="org-node__toggle"
        :class="{ 'is-collapsed': collapsed }"
        :aria-label="collapsed ? '展开子部门' : '收起子部门'"
        @click="emit('toggle', nodeKey)"
      >
        <el-icon><ArrowRight /></el-icon>
      </button>
      <span v-else class="org-node__leaf-dot"></span>

      <div class="org-node__card" :class="{ 'is-default': isDefault }">
        <div class="org-node__main">
          <span class="org-node__avatar">
            <el-icon><OfficeBuilding /></el-icon>
          </span>
          <div class="org-node__identity">
            <div class="org-node__title">
              <strong>{{ data.label?.trim() || "未命名部门" }}</strong>
              <span class="org-node__tag">L{{ level }}</span>
              <span
                v-if="isDefault"
                class="org-node__tag org-node__tag--default"
              >
                <el-icon><Star /></el-icon>
                默认部门
              </span>
            </div>
            <div class="org-node__meta">
              <span
                class="org-node__owner"
                :class="{ 'is-empty': !ownerName }"
              >
                <i class="org-node__owner-avatar">{{ ownerInitial }}</i>
                {{ ownerName || "未指派负责人" }}
              </span>
              <span v-if="hasChildren" class="org-node__count">
                {{ children.length }} 个直属 · {{ totalDescendants }} 个下属
              </span>
              <span v-else class="org-node__count org-node__count--leaf">
                末级部门
              </span>
            </div>
          </div>
        </div>

        <div class="org-node__actions">
          <el-button link size="small" @click="emit('edit', path, data)">
            <el-icon><EditPen /></el-icon>
            编辑
          </el-button>
          <el-button link size="small" @click="emit('add-child', path, data)">
            <el-icon><Plus /></el-icon>
            子部门
          </el-button>
          <el-button
            v-if="data.label?.trim() && !isDefault"
            link
            size="small"
            @click="emit('set-default', data.label.trim())"
          >
            <el-icon><Star /></el-icon>
            设为默认
          </el-button>
          <el-button
            link
            size="small"
            class="org-node__danger"
            @click="emit('remove', path, data)"
          >
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
    </div>

    <div v-if="hasChildren && !collapsed" class="org-node__children">
      <DeptTreeNode
        v-for="(child, index) in children"
        :key="child.id || `${nodeKey}-${index}`"
        :data="child"
        :level="level + 1"
        :path="[...path, index]"
        :is-last="index === children.length - 1"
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
</template>

<script setup>
import { computed } from "vue";
import {
  ArrowRight,
  Delete,
  EditPen,
  OfficeBuilding,
  Plus,
  Star,
} from "@element-plus/icons-vue";

defineOptions({ name: "DeptTreeNode" });

const props = defineProps({
  data: { type: Object, required: true },
  level: { type: Number, default: 1 },
  path: { type: Array, default: () => [] },
  isLast: { type: Boolean, default: false },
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

const isDefault = computed(() => {
  const label = props.data.label?.trim();
  return Boolean(label && label === props.defaultDept);
});

const ownerName = computed(() => props.data.owner?.trim() || "");
const ownerInitial = computed(() =>
  ownerName.value ? ownerName.value.slice(0, 1) : "?",
);

const levelClass = computed(() => `org-node--l${Math.min(props.level, 3)}`);

// 递归统计所有后代数量（含孙级），用于节点上的“N 个下属”
const totalDescendants = computed(() => {
  const count = (list) =>
    (list || []).reduce((sum, item) => sum + 1 + count(item.children), 0);
  return count(children.value);
});
</script>

<style scoped>
.org-node {
  position: relative;
  display: flex;
  flex-direction: column;
}

/* 子节点：绘制层级连接线。
   缩进需大于「展开按钮 24px + 间距 8px」，否则子卡片会顶到父卡片左侧之前 */
.org-node--child {
  padding-left: 46px;
}

.org-node--child::before {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  left: 12px;
  width: 2px;
  background: linear-gradient(180deg, #dbe8ee 0%, #e8f1f5 100%);
}

/* 最后一个子节点：竖线只画到自身横线处 */
.org-node--child.org-node--last::before {
  bottom: auto;
  height: 30px;
}

.org-node--child::after {
  content: "";
  position: absolute;
  top: 30px;
  left: 12px;
  width: 34px;
  height: 2px;
  background: #dbe8ee;
  border-radius: 2px;
}

.org-node__entry {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  min-width: 0;
}

.org-node__toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  margin-top: 18px;
  flex: none;
  border-radius: 8px;
  border: 1px solid #dce8ee;
  background: #ffffff;
  color: #5d8ea8;
  cursor: pointer;
  transition:
    transform 0.22s ease,
    border-color 0.22s ease,
    color 0.22s ease,
    box-shadow 0.22s ease;
}

.org-node__toggle .el-icon {
  font-size: 12px;
  transition: transform 0.22s ease;
  transform: rotate(90deg);
}

.org-node__toggle.is-collapsed .el-icon {
  transform: rotate(0deg);
}

.org-node__toggle:hover {
  border-color: #b8d5e2;
  color: #0e8297;
  box-shadow: 0 6px 14px rgba(14, 130, 151, 0.12);
}

.org-node__leaf-dot {
  width: 24px;
  height: 24px;
  margin-top: 18px;
  flex: none;
  position: relative;
}

.org-node__leaf-dot::after {
  content: "";
  position: absolute;
  top: 50%;
  left: 50%;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #cddde5;
  transform: translate(-50%, -50%);
}

.org-node__card {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex: 1;
  min-width: 0;
  padding: 14px 18px;
  border-radius: 18px;
  overflow: hidden;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
  transition:
    transform 0.22s ease,
    border-color 0.22s ease,
    box-shadow 0.22s ease;
}

/* 左侧色条按层级区分 */
.org-node__card::before {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 4px;
}

.org-node--l1 > .org-node__entry > .org-node__card::before {
  background: linear-gradient(180deg, #0e8297 0%, #38bdf8 100%);
}

.org-node--l2 > .org-node__entry > .org-node__card::before {
  background: linear-gradient(180deg, #0d9488 0%, #5eead4 100%);
}

.org-node--l3 > .org-node__entry > .org-node__card::before {
  background: linear-gradient(180deg, #b45309 0%, #f59e0b 100%);
}

.org-node__card:hover {
  transform: translateY(-1px);
  border-color: #d0e3ec;
  box-shadow: 0 14px 28px rgba(15, 23, 42, 0.07);
}

.org-node__card.is-default {
  border-color: #f4d79f;
  background: linear-gradient(180deg, #fffdf7 0%, #fffaf0 100%);
}

.org-node__main {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
  flex: 1;
}

.org-node__avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  flex: none;
  border-radius: 13px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 17px;
}

.org-node--l2 > .org-node__entry > .org-node__card .org-node__avatar {
  background: #edfaf6;
  color: #10826f;
}

.org-node--l3 > .org-node__entry > .org-node__card .org-node__avatar {
  background: #fdf5e9;
  color: #b4750d;
}

.org-node__identity {
  display: flex;
  flex-direction: column;
  gap: 7px;
  min-width: 0;
}

.org-node__title {
  display: flex;
  align-items: center;
  gap: 9px;
  flex-wrap: wrap;
}

.org-node__title strong {
  color: #204454;
  font-size: 15px;
  font-weight: 800;
  line-height: 1.3;
  word-break: break-word;
}

.org-node__tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-height: 22px;
  padding: 0 9px;
  border-radius: 999px;
  background: #eef5f8;
  border: 1px solid #dce8ee;
  color: #5d8ea8;
  font-size: 10.5px;
  font-weight: 800;
  font-family: "SF Mono", "Consolas", monospace;
}

.org-node__tag--default {
  background: linear-gradient(135deg, #fff9ec 0%, #fffdf7 100%);
  border-color: #f4d79f;
  color: #c98913;
  font-family: inherit;
}

.org-node__tag--default .el-icon {
  font-size: 11px;
}

.org-node__meta {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.org-node__owner {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #4f6675;
  font-size: 12px;
  font-weight: 700;
}

.org-node__owner-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  flex: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #0e8297 0%, #38bdf8 100%);
  color: #ffffff;
  font-size: 10.5px;
  font-weight: 800;
  font-style: normal;
}

.org-node__owner.is-empty {
  color: #9aabb6;
}

.org-node__owner.is-empty .org-node__owner-avatar {
  background: #dbe6ec;
  color: #8ba0ac;
}

.org-node__count {
  color: #8093a0;
  font-size: 11.5px;
  font-weight: 600;
}

.org-node__count--leaf {
  color: #a2b2bd;
}

.org-node__actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: none;
  opacity: 0;
  transition: opacity 0.22s ease;
}

.org-node__card:hover .org-node__actions,
.org-node__card:focus-within .org-node__actions {
  opacity: 1;
}

.org-node__actions :deep(.el-button) {
  min-height: 30px !important;
  padding: 0 10px !important;
  margin-left: 0 !important;
  border-radius: 999px !important;
  color: #4b7f92 !important;
  font-size: 12px !important;
  font-weight: 700 !important;
}

.org-node__actions :deep(.el-button:hover) {
  background: rgba(14, 130, 151, 0.08) !important;
}

.org-node__actions :deep(.org-node__danger) {
  color: #c76868 !important;
}

.org-node__actions :deep(.org-node__danger:hover) {
  background: rgba(239, 68, 68, 0.08) !important;
}

.org-node__children {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 10px;
}

/* 触屏设备没有 hover，操作区常驻显示 */
@media (hover: none) {
  .org-node__actions {
    opacity: 1;
  }
}

@media (max-width: 1180px) {
  .org-node__card {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .org-node__actions {
    opacity: 1;
    flex-wrap: wrap;
    padding-left: 54px;
  }
}

@media (max-width: 760px) {
  .org-node--child {
    padding-left: 34px;
  }

  .org-node--child::after {
    width: 22px;
  }

  .org-node__card {
    padding: 13px 14px;
  }

  .org-node__actions {
    padding-left: 0;
  }
}
</style>
