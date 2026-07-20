<template>
  <div class="type-detail-page">
    <section class="type-hero" :class="heroClass">
      <div class="type-hero__content">
        <div class="type-hero__top">
          <button
            type="button"
            class="type-back-btn"
            @click="handleBackToSourceManagement"
          >
            <i class="fa fa-arrow-left"></i>
            返回信源管理
          </button>
        </div>
        <span :class="['type-hero__badge', getTypeClass(currentType)]">
          {{ typeMeta.label }}
        </span>
        <h1>{{ typeMeta.label }}</h1>
        <p>{{ typeMeta.description }}</p>
      </div>

      <div class="type-hero__panel">
        <div class="type-hero__panel-label">当前类型数据量</div>
        <div class="type-hero__panel-value">{{ totalCount }}</div>
        <div class="type-hero__panel-meta">
          <span>今日抓取 {{ todayCount }}</span>
          <span>最近更新 {{ latestCollectTime }}</span>
        </div>
      </div>
    </section>

    <section class="type-stats">
      <div class="type-stat-card">
        <span class="type-stat-card__label">来源数量</span>
        <strong>{{ totalCount }}</strong>
      </div>
      <div class="type-stat-card">
        <span class="type-stat-card__label">正常运行</span>
        <strong>{{ normalCount }}</strong>
      </div>
      <div class="type-stat-card">
        <span class="type-stat-card__label">采集中</span>
        <strong>{{ collectingCount }}</strong>
      </div>
      <div class="type-stat-card">
        <span class="type-stat-card__label">异常来源</span>
        <strong>{{ errorCount }}</strong>
      </div>
    </section>

    <section class="type-detail-card">
      <div class="type-detail-card__header">
        <div class="type-detail-card__toolbar">
          <label class="type-search">
            <i class="fa fa-search"></i>
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索名称或网址"
            />
          </label>

          <div class="type-status-tabs">
            <button
              v-for="item in statusOptions"
              :key="item.value"
              type="button"
              :class="[
                'type-status-tabs__item',
                statusFilter === item.value ? 'is-active' : '',
              ]"
              @click="statusFilter = item.value"
            >
              {{ item.label }}
            </button>
          </div>

          <span v-if="selectedSourceCount" class="selected-pill">
            已选 {{ selectedSourceCount }} 个网站
          </span>

          <button
            type="button"
            class="btn btn--ghost"
            @click="collectSelectedSources"
          >
            <i class="fa fa-bolt"></i>
            {{ selectedSourceCount ? `采集已选 (${selectedSourceCount})` : "采集全部" }}
          </button>

          <button
            type="button"
            class="btn btn--primary"
            @click="openAddModal()"
          >
            <i class="fa fa-plus"></i>
            新增数据源
          </button>
        </div>
      </div>

      <div v-if="filteredSources.length === 0" class="type-empty-state">
        <div class="type-empty-state__icon">
          <i class="fa fa-folder-open-o"></i>
        </div>
        <p class="type-empty-state__title">没有匹配的数据</p>
        <p class="type-empty-state__desc">
          可以调整状态筛选或搜索关键词，再查看该类型下的信源记录。
        </p>
      </div>

      <div v-else class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th class="select-col">
                <button
                  type="button"
                  :class="['row-check', allSelected ? 'is-active' : '']"
                  @click="toggleSelectAll"
                >
                  <i class="fa fa-check"></i>
                </button>
              </th>
              <th>序号</th>
              <th>来源类型</th>
              <th>名称</th>
              <th>网址</th>
              <th>状态</th>
              <th>最后采集时间</th>
              <th>今日抓取量</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(source, index) in filteredSources"
              :key="source.id || `${source.type}-${index}`"
              class="table-row"
            >
              <td class="select-col">
                <button
                  type="button"
                  :class="['row-check', isSourceSelected(source.id) ? 'is-active' : '']"
                  @click="toggleSourceSelection(source.id)"
                >
                  <i class="fa fa-check"></i>
                </button>
              </td>
              <td class="type-table__index">{{ index + 1 }}</td>
              <td>
                <span :class="['type-tag', getTypeClass(source.type)]">
                  {{ getTypeName(source.type) }}
                </span>
              </td>
              <td class="type-table__name">{{ source.name || "-" }}</td>
              <td class="type-table__link">
                <a :href="normalizeUrl(source.url)" target="_blank" rel="noreferrer">
                  {{ source.url || "-" }}
                </a>
              </td>
              <td>
                <span :class="['status-tag', getStatusClass(source.status)]">
                  <span :class="['status-dot', getStatusDotClass(source.status)]"></span>
                  {{ getStatusName(source.status) }}
                </span>
              </td>
              <td class="type-table__time">{{ source.lastCollectTime || "-" }}</td>
              <td class="type-table__count">{{ source.todayCount || 0 }}</td>
              <td>
                <div class="type-table__actions">
                  <button class="action-btn edit" title="编辑" @click="openEditModal(source)">
                    <i class="fa fa-pencil"></i>
                  </button>
                  <button class="action-btn collect" title="立即采集" @click="collectSingleSource(source)">
                    <i class="fa fa-bolt"></i>
                  </button>
                  <button class="action-btn delete" title="删除" @click="deleteSource(source)">
                    <i class="fa fa-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <el-dialog
      v-model="modalVisible"
      :title="isEdit ? '编辑数据源' : '新增数据源'"
      width="520px"
      :show-close="false"
    >
      <div class="dialog-shell">
        <div class="dialog-shell__icon">
          <i class="fa fa-database"></i>
        </div>

        <el-form :model="formData" label-width="96px">
          <el-form-item label="数据源名称" required>
            <el-input v-model="formData.name" placeholder="请输入数据源名称" />
          </el-form-item>

          <el-form-item label="数据源类型" required>
            <el-input :model-value="typeMeta.label" class="dialog-field" readonly />
          </el-form-item>

          <el-form-item label="网址" required>
            <el-input v-model="formData.url" placeholder="请输入数据源网址" />
          </el-form-item>

          <el-form-item label="描述">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="3"
              placeholder="请输入数据源描述"
            />
          </el-form-item>
        </el-form>

        <div class="dialog-actions">
          <button type="button" class="btn btn--light" @click="modalVisible = false">
            取消
          </button>
          <button type="button" class="btn btn--primary" @click="saveSource">
            保存
          </button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { addDataSource, delDataSource, listDataSource, updateDataSource } from "@/api/system/datasource";
import { buildSourceTypeMap, getSourceTypeList } from "@/utils/source-types";

const route = useRoute();
const router = useRouter();
const RETURN_SCROLL_KEY = "sys-admin-source-management-scroll-target";

const statusOptions = [
  { label: "全部", value: "" },
  { label: "正常", value: "normal" },
  { label: "采集中", value: "collecting" },
  { label: "异常", value: "error" },
];

const allSources = ref([]);
const sourceTypes = ref([]);
const searchKeyword = ref("");
const statusFilter = ref("");
const modalVisible = ref(false);
const isEdit = ref(false);
const selectedSourceIds = ref([]);
const formData = ref({
  id: null,
  name: "",
  type: "",
  url: "",
  description: "",
});

const currentType = computed(() => String(route.params.type || ""));
const sourceTypeMap = computed(() => buildSourceTypeMap(sourceTypes.value));

const typeMeta = computed(
  () =>
    sourceTypeMap.value[currentType.value] || {
      type: currentType.value,
      label: "未知来源类型",
      description: "当前类型未被识别，请返回来源管理重新选择。",
      heroClass: "type-hero--default",
      typeClass: "type-default",
    },
);

const heroClass = computed(() => typeMeta.value.heroClass || "type-hero--default");

const typeSources = computed(() =>
  allSources.value.filter((item) => item.type === currentType.value),
);

const filteredSources = computed(() =>
  typeSources.value.filter((item) => {
    const keyword = searchKeyword.value.trim().toLowerCase();
    const name = String(item.name || "").toLowerCase();
    const url = String(item.url || "").toLowerCase();
    const matchKeyword = !keyword || name.includes(keyword) || url.includes(keyword);
    const matchStatus = !statusFilter.value || item.status === statusFilter.value;
    return matchKeyword && matchStatus;
  }),
);

const totalCount = computed(() => typeSources.value.length);
const todayCount = computed(() =>
  typeSources.value.reduce((sum, item) => sum + (Number(item.todayCount) || 0), 0),
);
const normalCount = computed(
  () => typeSources.value.filter((item) => item.status === "normal").length,
);
const collectingCount = computed(
  () => typeSources.value.filter((item) => item.status === "collecting").length,
);
const errorCount = computed(
  () => typeSources.value.filter((item) => item.status === "error").length,
);
const latestCollectTime = computed(
  () =>
    typeSources.value
      .map((item) => item.lastCollectTime)
      .filter(Boolean)
      .sort()
      .reverse()[0] || "-",
);

const selectedSourceCount = computed(() => selectedSourceIds.value.length);
const allSelected = computed(
  () =>
    !!filteredSources.value.length &&
    filteredSources.value.every((item) => selectedSourceIds.value.includes(item.id)),
);

function getTypeName(type) {
  return sourceTypeMap.value[type]?.label || type || "-";
}

function getTypeClass(type) {
  return sourceTypeMap.value[type]?.typeClass || "type-default";
}

function getStatusName(status) {
  const statuses = {
    normal: "正常",
    collecting: "采集中",
    error: "异常",
  };
  return statuses[status] || status || "-";
}

function getStatusClass(status) {
  const classes = {
    normal: "status-normal",
    collecting: "status-collecting",
    error: "status-error",
  };
  return classes[status] || "status-default";
}

function getStatusDotClass(status) {
  const classes = {
    normal: "dot-green",
    collecting: "dot-orange",
    error: "dot-red",
  };
  return classes[status] || "dot-gray";
}

function normalizeUrl(url) {
  if (!url) return "#";
  if (/^https?:\/\//i.test(url)) return url;
  return `https://${url}`;
}

function resetSourceForm() {
  formData.value = {
    id: null,
    name: "",
    type: currentType.value,
    url: "",
    description: "",
  };
}

function openAddModal() {
  isEdit.value = false;
  resetSourceForm();
  modalVisible.value = true;
}

function openEditModal(source) {
  isEdit.value = true;
  formData.value = {
    id: source.id,
    name: source.name || "",
    type: currentType.value,
    url: source.url || "",
    description: source.description || "",
  };
  modalVisible.value = true;
}

function isSourceSelected(id) {
  return selectedSourceIds.value.includes(id);
}

function toggleSourceSelection(id) {
  if (!id) return;
  if (isSourceSelected(id)) {
    selectedSourceIds.value = selectedSourceIds.value.filter((item) => item !== id);
    return;
  }
  selectedSourceIds.value = [...selectedSourceIds.value, id];
}

function toggleSelectAll() {
  if (allSelected.value) {
    const visibleIds = new Set(filteredSources.value.map((item) => item.id));
    selectedSourceIds.value = selectedSourceIds.value.filter((item) => !visibleIds.has(item));
    return;
  }
  selectedSourceIds.value = Array.from(
    new Set([
      ...selectedSourceIds.value,
      ...filteredSources.value.map((item) => item.id).filter(Boolean),
    ]),
  );
}

function handleBackToSourceManagement() {
  if (typeof window !== "undefined" && window.sessionStorage) {
    window.sessionStorage.setItem(RETURN_SCROLL_KEY, "source-status");
  }
  router.push({
    path: "/sys-admin/source-management",
    query: { focus: "source-status" },
    hash: "#source-status",
  });
}

async function refreshSourceTypes() {
  sourceTypes.value = getSourceTypeList();
}

async function fetchSources() {
  const res = await listDataSource({});
  allSources.value = res.rows || res.data || [];
}

function ensureCurrentType() {
  if (!sourceTypeMap.value[currentType.value]) {
    router.replace("/sys-admin/source-management");
    return false;
  }
  return true;
}

function simulateCollect(ids) {
  const idSet = new Set(ids);
  const now = new Date().toISOString().slice(0, 19).replace("T", " ");
  allSources.value = allSources.value.map((item) =>
    idSet.has(item.id)
      ? {
          ...item,
          status: "collecting",
          lastCollectTime: now,
          todayCount: Number(item.todayCount || 0) + 1,
        }
      : item,
  );
}

async function collectSelectedSources() {
  const ids = selectedSourceCount.value
    ? selectedSourceIds.value
    : filteredSources.value.map((item) => item.id).filter(Boolean);

  if (!ids.length) {
    ElMessage.warning("暂无可采集的网站");
    return;
  }

  simulateCollect(ids);
  ElMessage.success(selectedSourceCount.value ? "已触发所选网站采集" : "已触发当前类型全部网站采集");
}

async function collectSingleSource(source) {
  if (!source?.id) {
    ElMessage.warning("未找到可采集的网站");
    return;
  }

  simulateCollect([source.id]);
  ElMessage.success(`已触发 ${source.name || "该网站"} 采集`);
}

async function saveSource() {
  if (!formData.value.name || !formData.value.url) {
    ElMessage.warning("请填写完整的数据源信息。");
    return;
  }

  try {
    const payload = {
      ...formData.value,
      type: currentType.value,
    };
    if (isEdit.value) {
      await updateDataSource(payload);
      ElMessage.success("数据源编辑成功");
    } else {
      await addDataSource(payload);
      ElMessage.success("数据源新增成功");
    }
    modalVisible.value = false;
    await fetchSources();
  } catch (error) {
    ElMessage.error(error?.message || "数据源保存失败");
  }
}

async function deleteSource(source) {
  if (!source?.id) {
    ElMessage.warning("未找到可删除的数据源");
    return;
  }

  if (!window.confirm(`确定删除信源“${source.name || "-"}”吗？`)) {
    return;
  }

  try {
    await delDataSource(source.id);
    selectedSourceIds.value = selectedSourceIds.value.filter((item) => item !== source.id);
    ElMessage.success("删除成功");
    await fetchSources();
  } catch (error) {
    ElMessage.error(error?.message || "删除失败");
  }
}

watch(
  () => route.params.type,
  async () => {
    searchKeyword.value = "";
    statusFilter.value = "";
    modalVisible.value = false;
    selectedSourceIds.value = [];
    await refreshSourceTypes();
    if (!ensureCurrentType()) return;
    await fetchSources();
  },
);

watch(filteredSources, (list) => {
  const validIds = new Set(list.map((item) => item.id));
  selectedSourceIds.value = selectedSourceIds.value.filter((item) => validIds.has(item));
});

onMounted(async () => {
  await refreshSourceTypes();
  if (!ensureCurrentType()) return;
  await fetchSources();
});
</script>

<style scoped>
.type-detail-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.type-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 24px;
  border-radius: 24px;
  padding: 28px;
  color: #0f172a;
  border: 1px solid rgba(255, 255, 255, 0.72);
  box-shadow: 0 20px 44px rgba(15, 23, 42, 0.08);
}

.type-hero--job {
  background: linear-gradient(135deg, #eef4ff 0%, #f8fbff 58%, #fff 100%);
}

.type-hero--company {
  background: linear-gradient(135deg, #eefbf3 0%, #f9fdfb 58%, #fff 100%);
}

.type-hero--policy {
  background: linear-gradient(135deg, #f8f1ff 0%, #fcf9ff 58%, #fff 100%);
}

.type-hero--tech {
  background: linear-gradient(135deg, #eefbfb 0%, #f8fdff 58%, #fff 100%);
}

.type-hero--api {
  background: linear-gradient(135deg, #fff4ea 0%, #fffaf5 58%, #fff 100%);
}

.type-hero--default {
  background: linear-gradient(135deg, #f8fafc 0%, #fff 100%);
}

.type-hero__content {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.type-hero__top {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 16px;
  flex-wrap: wrap;
}

.type-back-btn {
  width: fit-content;
  border: 1px solid #d8e5ff;
  background: rgba(255, 255, 255, 0.84);
  color: #1d4ed8;
  border-radius: 999px;
  padding: 8px 14px;
  font-size: 13px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.type-back-btn:hover {
  background: #fff;
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(37, 99, 235, 0.12);
}

.type-hero__badge {
  width: fit-content;
}

.type-hero h1 {
  margin: 0;
  font-size: 32px;
  line-height: 1.1;
  font-weight: 800;
}

.type-hero p {
  margin: 0;
  color: #475569;
  line-height: 1.75;
  max-width: 720px;
}

.type-hero__panel {
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(226, 232, 240, 0.9);
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 10px;
  text-align: center;
}

.type-hero__panel-label {
  font-size: 13px;
  color: #64748b;
}

.type-hero__panel-value {
  font-size: 42px;
  line-height: 1;
  font-weight: 800;
  color: #0f172a;
}

.type-hero__panel-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #475569;
  align-items: center;
}

.type-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.type-stat-card {
  background: #fff;
  border: 1px solid #e8edf5;
  border-radius: 20px;
  padding: 20px 22px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.05);
  text-align: center;
}

.type-stat-card__label {
  font-size: 13px;
  color: #64748b;
}

.type-stat-card strong {
  font-size: 32px;
  line-height: 1;
  color: #0f172a;
}

.type-detail-card {
  background: #fff;
  border: 1px solid #e8edf5;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.06);
}

.type-detail-card__header {
  padding: 28px 28px 22px;
}

.type-detail-card__toolbar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 14px;
}

.type-search {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 320px;
  padding: 12px 16px;
  border-radius: 16px;
  border: 1px solid #dbe5f1;
  background: #fff;
  color: #94a3b8;
}

.type-search input {
  width: 100%;
  border: 0;
  outline: none;
  background: transparent;
  color: #0f172a;
  font-size: 14px;
}

.type-status-tabs {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.type-status-tabs__item {
  border: 1px solid #dbe4f0;
  background: #f8fafc;
  color: #475569;
  border-radius: 999px;
  padding: 10px 18px;
  font-size: 14px;
  font-weight: 700;
  transition: all 0.2s ease;
}

.type-status-tabs__item.is-active {
  background: linear-gradient(135deg, #2f6df6 0%, #3f7dff 100%);
  color: #fff;
  border-color: #2f6df6;
}

.selected-pill {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #2563eb;
  background: #eff6ff;
}

.type-empty-state {
  padding: 56px 24px 64px;
  text-align: center;
}

.type-empty-state__icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 14px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #eff6ff;
  color: #2563eb;
  font-size: 24px;
}

.type-empty-state__title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.type-empty-state__desc {
  margin: 6px 0 0;
  color: #64748b;
  font-size: 13px;
}

.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  min-width: 980px;
  border-collapse: separate;
  border-spacing: 0;
}

.data-table thead {
  background: linear-gradient(to right, #f9fafb, #f3f4f6);
}

.data-table th,
.data-table td {
  padding: 16px 18px;
  text-align: center;
  border-bottom: 1px solid #f3f4f6;
}

.data-table th {
  font-size: 14px;
  font-weight: 600;
  color: #4b5563;
  border-bottom: 2px solid #e5e7eb;
}

.table-row:hover td {
  background: #eff6ff;
}

.select-col {
  width: 58px;
}

.row-check {
  width: 28px;
  height: 28px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #d7e4f3;
  background: rgba(255, 255, 255, 0.92);
  color: #94a3b8;
}

.row-check i {
  opacity: 0;
  transform: scale(0.7);
  transition: all 0.18s ease;
}

.row-check.is-active {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  color: #2563eb;
}

.row-check.is-active i {
  opacity: 1;
  transform: scale(1);
}

.type-table__actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  width: fit-content;
  margin: 0 auto;
}

.type-tag {
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  white-space: nowrap;
}

.type-job {
  background: #dbeafe;
  color: #2563eb;
}

.type-company {
  background: #dcfce7;
  color: #16a34a;
}

.type-policy {
  background: #f3e8ff;
  color: #9333ea;
}

.type-tech {
  background: #cffafe;
  color: #0891b2;
}

.type-api {
  background: #ffedd5;
  color: #ea580c;
}

.type-default {
  background: #f1f5f9;
  color: #475569;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.status-normal {
  background: #dcfce7;
  color: #16a34a;
}

.status-collecting {
  background: #ffedd5;
  color: #ea580c;
}

.status-error {
  background: #fee2e2;
  color: #dc2626;
}

.status-default {
  background: #f1f5f9;
  color: #475569;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
}

.dot-green {
  background: #22c55e;
}

.dot-orange {
  background: #f97316;
}

.dot-red {
  background: #ef4444;
}

.dot-gray {
  background: #94a3b8;
}

.action-btn {
  width: 36px;
  height: 36px;
  padding: 0;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 0;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, background 0.18s ease, color 0.18s ease;
}

.action-btn i {
  font-size: 15px;
  line-height: 1;
}

.action-btn:hover {
  transform: translateY(-1px);
}

.action-btn.edit {
  color: #69a8ff;
  background: #edf5ff;
  box-shadow: 0 6px 14px rgba(96, 165, 250, 0.08);
}

.action-btn.collect {
  color: #3adcb0;
  background: #e9fff8;
  box-shadow: 0 6px 14px rgba(52, 211, 153, 0.08);
}

.action-btn.delete {
  color: #ff7378;
  background: #fff0f2;
  box-shadow: 0 6px 14px rgba(251, 113, 133, 0.08);
}

.action-btn.edit:hover {
  background: #e7f1ff;
  box-shadow: 0 10px 18px rgba(96, 165, 250, 0.14);
}

.action-btn.collect:hover {
  background: #ddfbf2;
  box-shadow: 0 10px 18px rgba(52, 211, 153, 0.14);
}

.action-btn.delete:hover {
  background: #ffe7eb;
  box-shadow: 0 10px 18px rgba(251, 113, 133, 0.14);
}

.btn {
  border: 0;
  border-radius: 14px;
  padding: 11px 16px;
  font-size: 14px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn--primary {
  color: #fff;
  background: linear-gradient(135deg, #356df3 0%, #578aff 100%);
}

.btn--ghost {
  color: #356df3;
  background: #eef4ff;
}

.btn--light {
  color: #475569;
  background: #f1f5f9;
}

.dialog-shell {
  padding-top: 6px;
}

.dialog-shell__icon {
  width: 56px;
  height: 56px;
  border-radius: 18px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #356df3;
  background: #eef4ff;
}

.dialog-field {
  width: 100%;
}

.dialog-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
