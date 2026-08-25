﻿﻿﻿<template>
  <div class="source-manage-page">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--blue">
          <i class="fa fa-database"></i>
        </div>
        <div>
          <p class="stat-card__label">总接入信源</p>
          <strong class="stat-card__value">{{ totalSources }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--green">
          <i class="fa fa-download"></i>
        </div>
        <div>
          <p class="stat-card__label">{{ crawlDataLabel }}</p>
          <strong class="stat-card__value">{{ todayData }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--orange">
          <i class="fa fa-check-circle"></i>
        </div>
        <div>
          <p class="stat-card__label">正常运行信源</p>
          <strong class="stat-card__value">{{ normalSources }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--red">
          <i class="fa fa-exclamation-circle"></i>
        </div>
        <div>
          <p class="stat-card__label">异常信源</p>
          <strong class="stat-card__value">{{ errorSources }}</strong>
        </div>
      </article>
    </section>

    <section class="chart-grid">
      <div class="panel-card">
        <div class="panel-card__header">
          <div>
            <h3>{{ trendTitle }}</h3>
          </div>
          <div class="trend-date-control">
            <el-date-picker
              v-model="selectedTrendDate"
              class="trend-date-picker"
              type="date"
              value-format="YYYY-MM-DD"
              format="YYYY-MM-DD"
              :clearable="false"
              :disabled-date="disableFutureDate"
              @change="handleTrendDateChange"
            />
          </div>
        </div>
        <div class="panel-card__body panel-card__body--chart">
          <div ref="trendChartRef" class="chart-box"></div>
        </div>
      </div>

      <div class="panel-card">
        <div class="panel-card__header">
          <div>
            <h3>多源信源分布</h3>
          </div>
        </div>
        <div class="panel-card__body panel-card__body--chart">
          <div ref="pieChartRef" class="chart-box chart-box--pie"></div>
        </div>
      </div>
    </section>

    <section class="panel-card">
      <div class="panel-card__header">
        <div>
            <h3>多源数据接入动态</h3>
        </div>
        <span class="live-badge">
          <span class="live-badge__dot"></span>
          实时更新
        </span>
      </div>
      <div class="panel-card__body">
        <div class="status-columns">
          <div class="status-column">
            <h4 class="status-column__title status-column__title--normal">
              <span
                class="status-column__dot status-column__dot--normal"
              ></span>
              正常
            </h4>
            <div class="status-column__list">
              <div
                v-for="(item, index) in normalLogs"
                :key="`normal-${index}`"
                class="log-item"
              >
                <span class="log-item__time">{{ item.time }}</span>
                <p class="log-item__message">{{ item.message }}</p>
              </div>
              <div v-if="!normalLogs.length" class="log-item log-item--empty">
                <p>暂无正常数据源</p>
              </div>
            </div>
          </div>

          <div class="status-column">
            <h4 class="status-column__title status-column__title--collecting">
              <span
                class="status-column__dot status-column__dot--collecting"
              ></span>
              采集中
            </h4>
            <div class="status-column__list">
              <div
                v-for="(item, index) in collectingLogs"
                :key="`collecting-${index}`"
                class="log-item"
              >
                <span class="log-item__time">{{ item.time }}</span>
                <p class="log-item__message">{{ item.message }}</p>
              </div>
              <div
                v-if="!collectingLogs.length"
                class="log-item log-item--empty"
              >
                <p>暂无采集中数据源</p>
              </div>
            </div>
          </div>

          <div class="status-column">
            <h4 class="status-column__title status-column__title--error">
              <span class="status-column__dot status-column__dot--error"></span>
              异常
            </h4>
            <div class="status-column__list">
              <div
                v-for="(item, index) in errorLogs"
                :key="`error-${index}`"
                class="log-item"
              >
                <span class="log-item__time">{{ item.time }}</span>
                <p class="log-item__message">{{ item.message }}</p>
              </div>
              <div v-if="!errorLogs.length" class="log-item log-item--empty">
                <p>暂无异常数据源</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section id="source-status" ref="sourceStatusSectionRef" class="panel-card panel-card--source-list">
      <div class="panel-card__header panel-card__header--source">
        <div>
          <h3>信源健康状态与采集任务</h3>
        </div>
        <div class="source-actions">
          <span class="source-actions__count"
            >共 {{ filteredSources.length }} 个数据源</span
          >
          <span v-if="selectedSourceIds.length" class="source-actions__selected">
            已选 {{ selectedSourceIds.length }} 个数据源
          </span>
          <button
            type="button"
            :class="['btn btn--ghost', isCollecting ? 'is-loading' : '']"
            :disabled="isCollecting"
            @click="handleCollectAll"
          >
            <i :class="['fa', isCollecting ? 'fa-spinner fa-spin' : 'fa-refresh']"></i>
            {{ collectButtonText }}
          </button>
          <button type="button" class="btn btn--soft" @click="openTypeModal">
            <i class="fa fa-tags"></i>
            编辑数据源类型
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

      <div class="panel-card__body">
        <div v-if="sourceTypeCards.length" class="source-tabs">
          <button
            type="button"
            :class="['source-tab', 'type-default', !activeSourceType ? 'is-active' : '']"
            @click="activeSourceType = ''"
          >
            <span class="source-tab__label">全部</span>
            <span class="source-tab__count">{{ totalSources }}</span>
          </button>
          <button
            v-for="item in sourceTypeCards"
            :key="item.type"
            type="button"
            :class="[
              'source-tab',
              getTypeClass(item.type),
              activeSourceType === item.type ? 'is-active' : '',
            ]"
            @click="activeSourceType = item.type"
          >
            <span class="source-tab__label">{{ item.label }}</span>
            <span class="source-tab__count">{{ item.count }}</span>
          </button>
        </div>

        <div v-if="filteredSources.length" class="source-table-wrapper">
          <table class="source-table">
            <colgroup>
              <col class="col--checkbox" />
              <col class="col--index" />
              <col class="col--type" />
              <col class="col--name" />
              <col class="col--url" />
              <col class="col--status" />
              <col class="col--time" />
              <col class="col--count" />
              <col class="col--action" />
            </colgroup>
            <thead>
              <tr>
                <th class="source-table__col--checkbox">
                  <input
                    type="checkbox"
                    :checked="isAllSelected"
                    @change="toggleSelectAll"
                  />
                </th>
                <th class="source-table__col--index">序号</th>
                <th class="source-table__col--type">来源类型</th>
                <th class="source-table__col--name">名称</th>
                <th class="source-table__url">网址</th>
                <th class="source-table__col--status">状态</th>
                <th class="source-table__col--time">最后采集时间</th>
                <th class="source-table__col--count">今日抓取量</th>
                <th class="source-table__col--action">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="(item, index) in filteredSources"
                :key="item.id"
                :class="isSourceSelected(item.id) ? 'is-selected' : ''"
              >
                <td class="source-table__col--checkbox">
                  <input
                    type="checkbox"
                    :checked="isSourceSelected(item.id)"
                    @change="toggleSourceSelection(item.id)"
                  />
                </td>
                <td class="source-table__col--index">{{ index + 1 }}</td>
                <td class="source-table__col--type">
                  <span :class="['type-tag', getTypeClass(item.type)]">
                    {{ getSourceTypeLabel(item.type) }}
                  </span>
                </td>
                <td class="source-table__col--name source-table__cell--ellipsis">{{ item.name }}</td>
                <td class="source-table__url">
                  <a :href="normalizeUrl(item.url)" target="_blank" rel="noreferrer" class="url-ellipsis">
                    {{ item.url || "-" }}
                  </a>
                </td>
                <td class="source-table__col--status">
                  <span :class="['status-badge', `status-${item.status}`]">
                    <span class="status-badge__dot"></span>
                    {{ getStatusName(item.status) }}
                  </span>
                </td>
                <td class="source-table__col--time">{{ item.lastCollectTime || "-" }}</td>
                <td class="source-table__col--count">{{ item.todayCount || 0 }}</td>
                <td class="source-table__col--action">
                  <button
                    type="button"
                    class="table-action-btn table-action-btn--edit"
                    @click="handleEditSource(item)"
                  >
                    <i class="fa fa-pencil"></i>
                  </button>
                  <button
                    type="button"
                    class="table-action-btn table-action-btn--collect"
                    :disabled="isCollecting"
                    @click="handleCollectSource(item)"
                  >
                    <i class="fa fa-bolt"></i>
                  </button>
                  <button
                    type="button"
                    class="table-action-btn table-action-btn--delete"
                    @click="handleDeleteSource(item)"
                  >
                    <i class="fa fa-trash"></i>
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-else class="empty-state">
          <div class="empty-state__icon">
            <i class="fa fa-folder-open-o"></i>
          </div>
          <p class="empty-state__title">暂无数据源</p>
          <p class="empty-state__desc">
            新增数据源后，这里会显示对应的数据源列表。
          </p>
        </div>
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
            <el-select
              v-model="formData.type"
              placeholder="请选择数据源类型"
              class="dialog-field"
            >
              <el-option
                v-for="item in sourceTypes"
                :key="item.type"
                :label="item.label"
                :value="item.type"
              />
            </el-select>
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
          <button
            type="button"
            class="btn btn--ghost"
            @click="modalVisible = false"
          >
            取消
          </button>
          <button type="button" class="btn btn--primary" @click="saveSource">
            保存
          </button>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="typeModalVisible"
      title="编辑数据源类型"
      width="680px"
      :show-close="false"
    >
      <div class="dialog-shell">
        <div class="dialog-shell__icon dialog-shell__icon--type">
          <i class="fa fa-tags"></i>
        </div>

        <div v-if="!isEditType && !isAddingType" class="type-list-section">
          <div class="type-list-header">
            <span class="type-list-title">已有类型列表</span>
            <div class="type-list-header-actions">
              <span class="type-list-count"
                >共 {{ sourceTypes.length }} 个类型</span
              >
              <button
                type="button"
                class="type-list-add-btn"
                @click="startAddType"
              >
                <i class="fa fa-plus"></i>
                添加
              </button>
            </div>
          </div>
          <div class="type-list">
            <div
              v-for="item in sourceTypes"
              :key="item.type"
              class="type-list-item"
            >
              <div class="type-list-item__info">
                <span :class="['type-tag', getTypeClass(item.type)]">
                  {{ item.label }}
                </span>
                <span class="type-list-item__count">{{
                  getSourceCount(item.type)
                }}</span>
              </div>
              <div class="type-list-item__actions">
                <button
                  type="button"
                  class="type-list-action-btn type-list-action-btn--edit"
                  @click="handleEditType(item)"
                >
                  <i class="fa fa-pencil"></i>
                  编辑
                </button>
                <button
                  type="button"
                  class="type-list-action-btn type-list-action-btn--delete"
                  @click="handleDeleteType(item)"
                >
                  <i class="fa fa-trash"></i>
                  删除
                </button>
              </div>
            </div>
          </div>
        </div>

        <el-form
          v-else
          :model="typeFormData"
          label-width="96px"
          class="type-form"
        >
          <el-form-item label="类型名称" required>
            <el-input
              v-model="typeFormData.label"
              :placeholder="
                isEditType ? '请输入新的类型名称' : '请输入数据源类型名称'
              "
            />
          </el-form-item>

          <el-form-item label="配色主题" required>
            <el-select
              v-model="typeFormData.theme"
              placeholder="请选择配色主题"
              class="dialog-field"
            >
              <el-option
                v-for="item in SOURCE_TYPE_THEME_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="类型说明">
            <el-input
              v-model="typeFormData.description"
              type="textarea"
              :rows="3"
              :placeholder="
                isEditType ? '请输入新的说明文案' : '请输入该类型的说明文案'
              "
            />
          </el-form-item>
        </el-form>

        <div class="dialog-actions">
          <button
            v-if="isEditType || isAddingType"
            type="button"
            class="btn btn--ghost"
            @click="backToList"
          >
            返回列表
          </button>
          <button
            type="button"
            class="btn btn--ghost"
            @click="typeModalVisible = false"
          >
            取消
          </button>
          <button
            v-if="isEditType || isAddingType"
            type="button"
            class="btn btn--primary"
            @click="handleSaveType"
          >
            {{ isEditType ? "保存修改" : "保存" }}
          </button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import {
  computed,
  nextTick,
  onActivated,
  onMounted,
  onUnmounted,
  ref,
  watch,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import { parseTime } from "@/utils/ruoyi";
import {
  addDataSource,
  crawlDataSource,
  getTodayCrawlTrend,
  listDataSource,
  updateDataSource,
} from "@/api/system/datasource";
import {
  SOURCE_TYPE_THEME_OPTIONS,
  buildSourceTypeMap,
  getSourceTypeList,
  removeSourceType,
  saveSourceType,
} from "@/utils/source-types";

const route = useRoute();
const router = useRouter();
const RETURN_SCROLL_KEY = "sys-admin-source-management-scroll-target";

const modalVisible = ref(false);
const typeModalVisible = ref(false);
const isEdit = ref(false);
const formData = ref({
  id: null,
  name: "",
  type: "",
  url: "",
  description: "",
});
const typeFormData = ref({
  type: "",
  label: "",
  description: "",
  theme: "blue",
});
const isEditType = ref(false);
const isAddingType = ref(false);
const editingTypeKey = ref("");
const isCollecting = ref(false);

const trendChartRef = ref(null);
const pieChartRef = ref(null);
const sourceStatusSectionRef = ref(null);
const sources = ref([]);
const sourceTypes = ref([]);
const activeSourceType = ref("");
const selectedSourceIds = ref([]);
const todayCrawlTrend = ref([]);
const selectedTrendDate = ref(parseTime(new Date(), "{y}-{m}-{d}"));

let trendChart = null;
let pieChart = null;

const sourceTypeMap = computed(() => buildSourceTypeMap(sourceTypes.value));

const totalSources = computed(() => sources.value.length);
const todayData = computed(() =>
  todayCrawlTrend.value.reduce(
    (sum, item) => sum + (Number(item.count) || 0),
    0,
  ),
);
const currentDate = parseTime(new Date(), "{y}-{m}-{d}");
const crawlDataLabel = computed(() =>
  selectedTrendDate.value === currentDate ? "今日抓取数据" : "所选日期抓取数据",
);
const trendTitle = computed(() =>
  selectedTrendDate.value
    ? `${selectedTrendDate.value} 数据抓取趋势`
    : "数据抓取趋势",
);
const normalSources = computed(
  () => sources.value.filter((item) => item.status === "normal").length,
);
const errorSources = computed(
  () => sources.value.filter((item) => item.status === "error").length,
);

const sourceTypeCards = computed(() =>
  sourceTypes.value.map((meta) => {
    const items = sources.value.filter((source) => source.type === meta.type);
    return {
      ...meta,
      count: items.length,
      todayCount: items.reduce(
        (sum, item) => sum + (Number(item.todayCount) || 0),
        0,
      ),
      normal: items.filter((item) => item.status === "normal").length,
      collecting: items.filter((item) => item.status === "collecting").length,
      error: items.filter((item) => item.status === "error").length,
    };
  }),
);

const filteredSources = computed(() => {
  if (!activeSourceType.value) return sources.value;
  return sources.value.filter(
    (source) => source.type === activeSourceType.value,
  );
});

const isAllSelected = computed(() => {
  if (!filteredSources.value.length) return false;
  return filteredSources.value.every((item) =>
    selectedSourceIds.value.includes(item.id),
  );
});

const collectButtonText = computed(() => {
  if (isCollecting.value) return "抓取中...";
  if (selectedSourceIds.value.length) {
    return `抓取已选 (${selectedSourceIds.value.length})`;
  }
  return activeSourceType.value ? "抓取当前类型" : "全部抓取";
});
const sourceTypeDistribution = computed(() =>
  sourceTypeCards.value.filter((item) => item.count > 0),
);

const accessLogs = computed(() => {
  if (!sources.value.length) {
    return [];
  }
  return sources.value.map((source) => ({
    time: formatLastCollectDate(source.lastCollectTime),
    type:
      source.status === "error"
        ? "error"
        : source.status === "collecting"
          ? "warning"
          : "success",
    message: `${source.name} 当前状态为 ${getStatusName(source.status)}，今日抓取 ${source.todayCount || 0} 条。`,
  }));
});

const normalLogs = computed(() =>
  accessLogs.value.filter((item) => item.type === "success"),
);
const collectingLogs = computed(() =>
  accessLogs.value.filter((item) => item.type === "warning"),
);
const errorLogs = computed(() =>
  accessLogs.value.filter((item) => item.type === "error"),
);

function getStatusName(status) {
  const statuses = {
    normal: "正常",
    collecting: "采集中",
    error: "异常",
  };
  return statuses[status] || status || "未知";
}

function formatLastCollectDate(time) {
  return parseTime(time, "{y}-{m}-{d} {h}:{i}") || "-";
}

function normalizeUrl(url) {
  if (!url) return "#";
  if (/^https?:\/\//i.test(url)) return url;
  return `https://${url}`;
}

function getTypeClass(type) {
  return sourceTypeMap.value[type]?.typeClass || "type-default";
}

function getTypeCardClass(type) {
  return sourceTypeMap.value[type]?.cardClass || "source-type-card--default";
}

function getSourceTypeLabel(type) {
  return sourceTypeMap.value[type]?.label || type;
}

function isSourceSelected(id) {
  return selectedSourceIds.value.includes(id);
}

function toggleSourceSelection(id) {
  if (isSourceSelected(id)) {
    selectedSourceIds.value = selectedSourceIds.value.filter(
      (item) => item !== id,
    );
    return;
  }
  selectedSourceIds.value = [...selectedSourceIds.value, id];
}

function toggleSelectAll() {
  if (isAllSelected.value) {
    selectedSourceIds.value = selectedSourceIds.value.filter(
      (id) => !filteredSources.value.some((item) => item.id === id),
    );
    return;
  }
  const filteredIds = filteredSources.value.map((item) => item.id);
  selectedSourceIds.value = [
    ...new Set([...selectedSourceIds.value, ...filteredIds]),
  ];
}

function handleEditSource(item) {
  isEdit.value = true;
  formData.value = {
    id: item.id,
    name: item.name,
    type: item.type,
    url: item.url,
    description: item.description || "",
  };
  modalVisible.value = true;
}

async function handleCollectSource(item) {
  await executeCrawl({ sourceIds: [item.id] }, [item.id], item.name);
}

async function handleDeleteSource(item) {
  if (!window.confirm(`确定删除数据源"${item.name}"吗？`)) {
    return;
  }
  try {
    const { deleteDataSource } = await import("@/api/system/datasource");
    await deleteDataSource(item.id);
    selectedSourceIds.value = selectedSourceIds.value.filter(
      (id) => id !== item.id,
    );
    await getList();
    ElMessage.success("数据源删除成功");
  } catch (error) {
    ElMessage.error(error?.message || "数据源删除失败");
  }
}

function resetSourceForm(defaultType = "") {
  formData.value = {
    id: null,
    name: "",
    type: defaultType,
    url: "",
    description: "",
  };
}

function resetTypeForm() {
  typeFormData.value = {
    type: "",
    label: "",
    description: "",
    theme: "blue",
  };
  isEditType.value = false;
  isAddingType.value = false;
  editingTypeKey.value = "";
}

function getSourceCount(type) {
  return sources.value.filter((source) => source.type === type).length;
}

function handleEditType(item) {
  isEditType.value = true;
  isAddingType.value = false;
  editingTypeKey.value = item.type;
  typeFormData.value = {
    type: item.type,
    label: item.label,
    description: item.description || "",
    theme: item.theme || "blue",
  };
}

function startAddType() {
  isEditType.value = false;
  isAddingType.value = true;
  editingTypeKey.value = "";
  typeFormData.value = {
    type: "",
    label: "",
    description: "",
    theme: "blue",
  };
}

function backToList() {
  isEditType.value = false;
  isAddingType.value = false;
  editingTypeKey.value = "";
  resetTypeForm();
}

function openAddModal(defaultType = "") {
  isEdit.value = false;
  resetSourceForm(defaultType);
  modalVisible.value = true;
}

function openTypeModal() {
  resetTypeForm();
  typeModalVisible.value = true;
}

function createSourceTypeKey(label) {
  const base = String(label || "")
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9\u4e00-\u9fa5]+/g, "_")
    .replace(/^_+|_+$/g, "");
  return `custom_${base || "type"}_${Date.now()}`;
}

async function getList() {
  const res = await listDataSource({ pageNum: 1, pageSize: 1000 });
  sources.value = res.rows || res.data || [];
  syncSourceTypesFromSources();
}

function syncSourceTypesFromSources() {
  const existingTypeSet = new Set(sourceTypes.value.map((item) => item.type));
  const typeLabelFallbackMap = {
    recruitment_site: "招聘网站",
    company_official: "企业官方招聘",
    news_media: "新闻媒体",
    government_public_recruitment: "政务公共招聘平台",
    policy_report: "政策与行业报告",
    tech_community: "技术与开源社区",
    api_data: "Excel CSV JSON API",
    job_site: "招聘网站 JD",
    company_site: "企业招聘官网",
  };
  const missingTypes = [];
  sources.value.forEach((source) => {
    const typeKey = source.type;
    if (!typeKey) return;
    if (existingTypeSet.has(typeKey)) return;
    existingTypeSet.add(typeKey);
    missingTypes.push({
      id: null,
      type: typeKey,
      label: typeLabelFallbackMap[typeKey] || source.type,
      description: "从数据源自动识别的类型",
      theme: "blue",
      sortNum: sourceTypes.value.length + missingTypes.length + 1,
      isDeletable: false,
      typeClass: "type-default",
      cardClass: "source-type-card--default",
      heroClass: "",
    });
  });
  if (missingTypes.length) {
    sourceTypes.value = [...sourceTypes.value, ...missingTypes];
  }
  if (activeSourceType.value && !existingTypeSet.has(activeSourceType.value)) {
    activeSourceType.value = "";
  }
}

async function loadTodayCrawlTrend() {
  const res = await getTodayCrawlTrend(selectedTrendDate.value);
  todayCrawlTrend.value = Array.isArray(res.data) ? res.data : [];
}

function disableFutureDate(date) {
  return date.getTime() > Date.now();
}

async function handleTrendDateChange() {
  // Prevent the previous date's curve from remaining visible while new data loads.
  todayCrawlTrend.value = [];
  await nextTick();
  initTrendChart();
  await loadTodayCrawlTrend();
}

async function refreshSourceTypes() {
  sourceTypes.value = getSourceTypeList();
}

async function handleCollectAll() {
  const selectedIds = selectedSourceIds.value;
  if (selectedIds.length) {
    await executeCrawl(
      { sourceIds: selectedIds },
      selectedIds,
      `${selectedIds.length} 个已选数据源`,
    );
    return;
  }

  const sourceType = activeSourceType.value;
  const targetIds = sources.value
    .filter((item) => !sourceType || item.type === sourceType)
    .map((item) => item.id);
  const scopeName = sourceType
    ? getSourceTypeLabel(sourceType)
    : "全部数据源";
  await executeCrawl(
    sourceType ? { sourceType } : {},
    targetIds,
    scopeName,
  );
}

async function executeCrawl(payload, targetIds, scopeName) {
  if (isCollecting.value) return;
  if (!targetIds.length) {
    ElMessage.warning(`${scopeName}下暂无可执行抓取的数据源。`);
    return;
  }

  const idSet = new Set(targetIds);
  sources.value = sources.value.map((item) =>
    idSet.has(item.id)
      ? {
          ...item,
          status: "collecting",
        }
      : item,
  );

  isCollecting.value = true;
  try {
    const response = await crawlDataSource(payload);
    const result = response?.data || {};
    const targetCount = Number(result.targetCount || 0);
    const successCount = Number(result.successCount || 0);
    const failedCount = Number(result.failedCount || 0);
    const jobCount = Number(result.jobCount || 0);
    const insertedCount = Number(result.insertedCount || 0);
    const jobFailedCount = Number(result.jobFailedCount || 0);
    const jobSummary = jobCount
      ? ` Python爬虫共处理 ${jobCount} 个岗位，成功写入 ${insertedCount} 个，未写入 ${jobFailedCount} 个。`
      : "";

    await Promise.all([getList(), loadTodayCrawlTrend()]);
    if (!targetCount) {
      ElMessage.warning(`${scopeName}下暂无已启用的数据源。`);
    } else if (failedCount) {
      const failures = (result.details || [])
        .filter((item) => !item.success)
        .map((item) => `${item.name || item.id}：${item.error || "未知错误"}`)
        .join("；");
      ElMessage({
        type: "warning",
        message: `${scopeName}抓取完成：成功 ${successCount} 个，失败 ${failedCount} 个。${jobSummary}${failures ? ` ${failures}` : ""}`,
        duration: 8000,
        showClose: true,
      });
    } else {
      ElMessage.success(
        `${scopeName}抓取完成，共成功 ${successCount} 个。${jobSummary}`,
      );
    }
  } catch (error) {
    await Promise.all([getList(), loadTodayCrawlTrend()]);
    ElMessage.error(error?.message || `${scopeName}抓取失败`);
  } finally {
    isCollecting.value = false;
  }
}

async function handleDeleteType(item) {
  if (!window.confirm(`确定删除来源类型“${item.label}”吗？`)) {
    return;
  }

  try {
    removeSourceType(item.type);
    await refreshSourceTypes();
    ElMessage.success("来源类型删除成功");
  } catch (error) {
    ElMessage.error(error?.message || "来源类型删除失败");
  }
}

async function handleSaveType() {
  if (!typeFormData.value.label) {
    ElMessage.warning("请输入数据源类型名称");
    return;
  }

  try {
    if (isEditType.value && editingTypeKey.value) {
      const { updateSourceType } = await import("@/utils/source-types");
      updateSourceType(editingTypeKey.value, {
        label: typeFormData.value.label,
        description: typeFormData.value.description,
        theme: typeFormData.value.theme,
      });
      backToList();
      await refreshSourceTypes();
      ElMessage.success("数据源类型修改成功");
    } else {
      const createdType = saveSourceType({
        type: createSourceTypeKey(typeFormData.value.label),
        label: typeFormData.value.label,
        description: typeFormData.value.description,
        theme: typeFormData.value.theme,
        sortNum: sourceTypes.value.length + 1,
      });
      backToList();
      await refreshSourceTypes();
      ElMessage.success("数据源类型新增成功");
      if (!formData.value.type) {
        formData.value.type = createdType.type;
      }
    }
  } catch (error) {
    ElMessage.error(error?.message || "数据源类型保存失败");
  }
}

async function saveSource() {
  if (!formData.value.name || !formData.value.type || !formData.value.url) {
    ElMessage.warning("请填写完整的数据源信息。");
    return;
  }

  try {
    if (isEdit.value) {
      await updateDataSource(formData.value);
      ElMessage.success("数据源编辑成功");
    } else {
      await addDataSource(formData.value);
      ElMessage.success("数据源新增成功");
    }
    modalVisible.value = false;
    await getList();
  } catch (error) {
    ElMessage.error(error?.message || "数据源保存失败");
  }
}

function initTrendChart() {
  if (!trendChartRef.value) return;
  trendChart?.dispose();
  trendChart = echarts.init(trendChartRef.value);

  const hourlyCounts = new Map(
    todayCrawlTrend.value.map((item) => [item.time, Number(item.count) || 0]),
  );
  const hours = Array.from(
    { length: 24 },
    (_, hour) => `${String(hour).padStart(2, "0")}:00`,
  );
  const points = hours.map((hour) => hourlyCounts.get(hour) || 0);

  trendChart.setOption({
    tooltip: { trigger: "axis" },
    grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: hours,
      axisLabel: { interval: 2 },
    },
    yAxis: { type: "value" },
    series: [
      {
        name: "抓取量",
        type: "line",
        smooth: true,
        data: points,
        lineStyle: { color: "#356df3", width: 3 },
        itemStyle: { color: "#356df3" },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(53, 109, 243, 0.24)" },
            { offset: 1, color: "rgba(53, 109, 243, 0.03)" },
          ]),
        },
      },
    ],
  });
}

function initPieChart() {
  if (!pieChartRef.value) return;
  pieChart?.dispose();
  pieChart = echarts.init(pieChartRef.value);

  pieChart.setOption({
    tooltip: { trigger: "item", formatter: "{b}: {c} ({d}%)" },
    legend: {
      orient: "vertical",
      left: "left",
      bottom: 0,
      itemGap: 10,
    },
    series: [
      {
        name: "来源类型",
        type: "pie",
        radius: ["48%", "72%"],
        center: ["60%", "42%"],
        avoidLabelOverlap: false,
        label: { show: false },
        itemStyle: {
          borderColor: "#ffffff",
          borderWidth: 3,
          borderRadius: 6,
        },
        emphasis: {
          label: { show: true, fontSize: 12, fontWeight: 700 },
        },
        data: sourceTypeDistribution.value.map((item) => ({
          value: item.count,
          name: item.label,
        })),
      },
    ],
  });
}

async function refreshCharts() {
  await nextTick();
  initTrendChart();
  initPieChart();
}

function getScrollParent(element) {
  if (!element || typeof window === "undefined") return null;
  let parent = element.parentElement;
  while (parent) {
    const style = window.getComputedStyle(parent);
    const overflowY = style.overflowY;
    if (
      (overflowY === "auto" || overflowY === "scroll") &&
      parent.scrollHeight > parent.clientHeight
    ) {
      return parent;
    }
    parent = parent.parentElement;
  }
  return null;
}

function scrollToSourceStatusSection() {
  const section = sourceStatusSectionRef.value;
  if (!section || typeof window === "undefined") return;

  const container = getScrollParent(section);
  const offset = 18;

  if (container) {
    container.scrollTo({ top: section.offsetTop - offset, behavior: "auto" });
    return;
  }

  const top = section.getBoundingClientRect().top + window.pageYOffset - offset;
  window.scrollTo({ top, behavior: "auto" });
}

async function restoreScrollPosition() {
  if (typeof window === "undefined") return;

  const storageTarget = window.sessionStorage?.getItem(RETURN_SCROLL_KEY);
  const queryTarget = route.query.focus;
  if (storageTarget !== "source-status" && queryTarget !== "source-status")
    return;

  await nextTick();
  scrollToSourceStatusSection();
  window.requestAnimationFrame(() => scrollToSourceStatusSection());
  window.setTimeout(() => scrollToSourceStatusSection(), 120);

  window.sessionStorage?.removeItem(RETURN_SCROLL_KEY);
  if (queryTarget === "source-status") {
    const { focus, ...restQuery } = route.query;
    router.replace({ path: route.path, query: restQuery, hash: "" });
  }
}

function handleResize() {
  trendChart?.resize();
  pieChart?.resize();
}

watch([sources, sourceTypes, todayCrawlTrend], refreshCharts, { deep: true });

onMounted(async () => {
  await Promise.all([
    refreshSourceTypes(),
    getList(),
    loadTodayCrawlTrend(),
  ]);
  await refreshCharts();
  await restoreScrollPosition();
  window.addEventListener("resize", handleResize);
});

onActivated(async () => {
  await Promise.all([refreshSourceTypes(), loadTodayCrawlTrend()]);
  await restoreScrollPosition();
});

onUnmounted(() => {
  window.removeEventListener("resize", handleResize);
  trendChart?.dispose();
  pieChart?.dispose();
});
</script>

<style scoped>
.source-manage-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 24px;
  border-radius: 22px;
  background: #fff;
  border: 1px solid #e8edf5;
  box-shadow: 0 16px 36px rgba(15, 23, 42, 0.05);
}

.stat-card__icon {
  width: 52px;
  height: 52px;
  border-radius: 18px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-card__icon--blue {
  background: #e8f0ff;
  color: #356df3;
}

.stat-card__icon--green {
  background: #e9fbf2;
  color: #18b36b;
}

.stat-card__icon--orange {
  background: #fff3e8;
  color: #f58a22;
}

.stat-card__icon--red {
  background: #fff0f1;
  color: #ef5d73;
}

.stat-card__label {
  margin: 0 0 8px;
  color: #64748b;
  font-size: 13px;
}

.stat-card__value {
  font-size: 34px;
  line-height: 1;
  color: #0f172a;
}

.chart-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 18px;
}

.panel-card {
  border-radius: 24px;
  background: #fff;
  border: 1px solid #e8edf5;
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.06);
  overflow: hidden;
}

.panel-card__header {
  padding: 24px 24px 18px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.panel-card__header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  color: #0f172a;
}

.panel-card__header p {
  margin: 8px 0 0;
  font-size: 13px;
  color: #64748b;
}

.panel-card__header--source {
  align-items: center;
}

.trend-date-control {
  width: 166px;
  flex: 0 0 auto;
}

.trend-date-control :deep(.trend-date-picker.el-date-editor) {
  width: 100% !important;
}

.panel-card__body {
  padding: 0 24px 24px;
}

.panel-card__body--chart {
  padding-top: 4px;
}

.chart-box {
  width: 100%;
  height: 320px;
}

.chart-box--pie {
  height: 320px;
}

.live-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #16a34a;
  background: #ecfdf3;
}

.live-badge__dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: #22c55e;
}

.status-columns {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.status-column {
  display: flex;
  flex-direction: column;
  min-height: 320px;
}

.status-column__title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 14px;
  font-size: 18px;
  font-weight: 800;
}

.status-column__dot {
  width: 10px;
  height: 10px;
  border-radius: 999px;
  flex-shrink: 0;
}

.status-column__dot--normal {
  background: #22c55e;
}

.status-column__title--normal {
  color: #16a34a;
}

.status-column__dot--collecting {
  background: #fb923c;
}

.status-column__title--collecting {
  color: #ea580c;
}

.status-column__dot--error {
  background: #ef4444;
}

.status-column__title--error {
  color: #dc2626;
}

.status-column__list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 320px;
  overflow-y: auto;
  padding-right: 6px;
}

.status-column__list::-webkit-scrollbar {
  width: 6px;
}

.status-column__list::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 999px;
}

.status-column__list::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 999px;
}

.status-column__list::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

.log-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: #f8fafc;
  border: 1px solid #edf2f7;
  transition: all 0.15s ease;
}

.log-item:hover {
  background: #f1f5f9;
  border-color: #d1d5db;
}

.log-item--empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 120px;
  color: #94a3b8;
  font-size: 13px;
}

.log-item--empty p {
  margin: 0;
}

.log-item__time {
  display: inline-flex;
  margin-bottom: 6px;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  background: #fff6ea;
  color: #ea580c;
}

.log-item__message {
  margin: 0;
  color: #334155;
  line-height: 1.7;
  font-size: 13px;
}

.source-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.source-actions__count {
  font-size: 13px;
  color: #64748b;
}

.source-actions__selected {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  color: #2563eb;
  background: #eff6ff;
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
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    background 0.2s ease;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 20px rgba(15, 23, 42, 0.08);
}

.btn--primary {
  color: #fff;
  background: linear-gradient(135deg, #356df3 0%, #578aff 100%);
}

.btn--ghost {
  color: #356df3;
  background: #eef4ff;
}

.btn--soft {
  color: #0f766e;
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  border: 1px solid #c9f2ee;
}

.btn.is-loading {
  opacity: 0.7;
  cursor: not-allowed;
  pointer-events: none;
}

.btn.is-loading:hover {
  transform: none;
  box-shadow: none;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn:disabled:hover {
  transform: none;
  box-shadow: none;
}

.source-type-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.source-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.source-tab {
  position: relative;
  border: 1px solid #e7ecf4;
  border-radius: 12px;
  padding: 8px 14px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.03);
  transition: all 0.2s ease;
  cursor: pointer;
}

.source-tab:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.06);
}

.source-tab.is-active {
  border-color: #3b82f6;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.12);
  background: linear-gradient(135deg, #eff6ff 0%, #fff 100%);
}

.source-tab__label {
  font-size: 13px;
  font-weight: 600;
  color: #0f172a;
}

.source-tab__count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  background: #f1f5f9;
}

.source-tab.is-active .source-tab__count {
  color: #2563eb;
  background: #dbeafe;
}

.panel-card--source-list {
  overflow: visible;
}

.panel-card--source-list .panel-card__body {
  padding: 0 24px 24px;
}

.source-table-wrapper {
  width: 100%;
  overflow: visible;
}

.source-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
  table-layout: fixed;
}

.source-table__col--checkbox {
  width: 48px;
  text-align: center;
}

.source-table__col--checkbox input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #3b82f6;
}

.source-table__col--index {
  width: 60px;
  text-align: center;
  color: #94a3b8;
  font-weight: 600;
}

.source-table__col--action {
  width: 140px;
  text-align: center;
}

.source-table thead {
  background: #f8fafc;
}

.source-table td,
.source-table th {
  padding: 14px 12px;
  vertical-align: middle;
  white-space: nowrap;
  overflow: visible;
}

.source-table td {
  color: #334155;
  border-bottom: 1px solid #f1f5f9;
}

.source-table th {
  text-align: left;
  font-weight: 700;
  color: #64748b;
  font-size: 13px;
  border-bottom: 1px solid #e7ecf4;
}

.source-table__cell--ellipsis {
  overflow: hidden !important;
  text-overflow: ellipsis !important;
}

.source-table__col--checkbox,
.source-table__col--index,
.source-table__col--count,
.source-table__col--action {
  text-align: center;
}

.source-table colgroup col.col--checkbox {
  width: 56px;
}

.source-table colgroup col.col--index {
  width: 72px;
}

.source-table colgroup col.col--type {
  width: 156px;
}

.source-table colgroup col.col--name {
  width: auto;
}

.source-table colgroup col.col--url {
  width: 24%;
}

.source-table colgroup col.col--status {
  width: 90px;
}

.source-table colgroup col.col--time {
  width: 170px;
}

.source-table colgroup col.col--count {
  width: 96px;
}

.source-table colgroup col.col--action {
  width: 150px;
}

.source-table tbody tr {
  transition: background 0.15s ease;
}

.source-table tbody tr:hover {
  background: #f8fafc;
}

.source-table tbody tr.is-selected {
  background: #eff6ff;
}

.source-table__url {
  text-align: left;
}

.source-table__url a {
  color: #2563eb;
  text-decoration: none;
}

.url-ellipsis {
  display: block;
  width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
}

.source-table__url a:hover {
  text-decoration: underline;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.status-badge__dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
}

.status-normal {
  background: #ecfdf3;
  color: #16a34a;
}

.status-normal .status-badge__dot {
  background: #22c55e;
}

.status-collecting {
  background: #fff6ea;
  color: #ea580c;
}

.status-collecting .status-badge__dot {
  background: #fb923c;
  animation: pulse 1.5s ease-in-out infinite;
}

.status-error {
  background: #fff1f2;
  color: #dc2626;
}

.status-error .status-badge__dot {
  background: #ef4444;
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.4;
  }
}

.table-action-btn {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
}

.table-action-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
  transform: none;
}

.table-action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 12px rgba(15, 23, 42, 0.1);
}

.table-action-btn--edit {
  background: #eff6ff;
  color: #3b82f6;
}

.table-action-btn--edit:hover {
  background: #dbeafe;
}

.table-action-btn--collect {
  background: #ecfdf3;
  color: #16a34a;
}

.table-action-btn--collect:hover {
  background: #dcfce7;
}

.table-action-btn--delete {
  background: #fff1f2;
  color: #ef4444;
}

.table-action-btn--delete:hover {
  background: #fecaca;
}

.source-type-card {
  position: relative;
  border: 1px solid #e7ecf4;
  border-radius: 24px;
  padding: 22px 22px 20px;
  text-align: left;
  background: #fff;
  box-shadow: 0 16px 34px rgba(15, 23, 42, 0.06);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.source-type-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 22px 44px rgba(15, 23, 42, 0.1);
}

.source-type-card.is-selected {
  border-color: #3b82f6;
  box-shadow: 0 20px 40px rgba(59, 130, 246, 0.18);
}

.source-type-card--job {
  background: linear-gradient(180deg, rgba(238, 244, 255, 0.7) 0%, #fff 38%);
}

.source-type-card--company {
  background: linear-gradient(180deg, rgba(238, 251, 243, 0.74) 0%, #fff 38%);
}

.source-type-card--policy {
  background: linear-gradient(180deg, rgba(248, 241, 255, 0.78) 0%, #fff 38%);
}

.source-type-card--tech {
  background: linear-gradient(180deg, rgba(238, 251, 251, 0.78) 0%, #fff 38%);
}

.source-type-card--api {
  background: linear-gradient(180deg, rgba(255, 244, 234, 0.78) 0%, #fff 38%);
}

.source-type-card--default {
  background: linear-gradient(180deg, rgba(248, 250, 252, 0.9) 0%, #fff 38%);
}

.source-type-card__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.source-type-card__tools {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-check-btn,
.card-tool-btn {
  width: 34px;
  height: 34px;
  border-radius: 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #d7e4f3;
  background: rgba(255, 255, 255, 0.92);
  color: #94a3b8;
  transition: all 0.2s ease;
}

.card-check-btn:hover,
.card-tool-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 20px rgba(15, 23, 42, 0.08);
}

.card-check-btn i {
  font-size: 14px;
  opacity: 0;
  transform: scale(0.7);
  transition: all 0.18s ease;
}

.card-check-btn.is-active {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  color: #2563eb;
}

.card-check-btn.is-active i {
  opacity: 1;
  transform: scale(1);
}

.card-tool-btn.is-danger {
  color: #ef4444;
}

.card-tool-btn.is-danger:hover {
  border-color: #fecaca;
  background: #fff1f2;
}

.source-type-card__value {
  margin-top: 18px;
  font-size: 64px;
  font-weight: 800;
  line-height: 1;
  color: #0f172a;
}

.source-type-card__title {
  margin-top: 12px;
  min-height: 44px;
  color: #64748b;
  font-size: 14px;
  line-height: 1.65;
}

.source-type-card__meta {
  margin-top: 24px;
  padding-top: 16px;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  color: #64748b;
  font-size: 13px;
  border-top: 1px solid rgba(226, 232, 240, 0.9);
}

.source-type-card__footer {
  margin-top: 16px;
  padding-top: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 14px;
  font-weight: 700;
  color: #356df3;
  border-top: 1px solid rgba(226, 232, 240, 0.9);
}

.source-type-card__detail-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.type-tag {
  padding: 6px 12px;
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

.empty-state {
  padding: 56px 24px 64px;
  text-align: center;
}

.empty-state__icon {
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

.empty-state__title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}

.empty-state__desc {
  margin: 6px 0 0;
  color: #64748b;
  font-size: 13px;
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

.dialog-shell__icon--type {
  color: #0f766e;
  background: #ecfeff;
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

.type-list-section {
  margin-bottom: 20px;
}

.type-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.type-list-header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.type-list-title {
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}

.type-list-count {
  font-size: 12px;
  color: #64748b;
}

.type-list-add-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #3b82f6;
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  cursor: pointer;
  transition: all 0.15s ease;
}

.type-list-add-btn:hover {
  background: #dbeafe;
  border-color: #93c5fd;
  transform: translateY(-1px);
}

.type-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.type-list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e7ecf4;
  transition: all 0.15s ease;
}

.type-list-item:hover {
  background: #f1f5f9;
  border-color: #d1d5db;
}

.type-list-item__info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.type-list-item__count {
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
}

.type-list-item__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.type-list-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.15s ease;
}

.type-list-action-btn:hover {
  transform: translateY(-1px);
}

.type-list-action-btn--edit {
  background: #eff6ff;
  color: #3b82f6;
}

.type-list-action-btn--edit:hover {
  background: #dbeafe;
}

.type-list-action-btn--delete {
  background: #fff1f2;
  color: #ef4444;
}

.type-list-action-btn--delete:hover {
  background: #fecaca;
}

@media (max-width: 1280px) {
  .source-type-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 1024px) {
  .stats-grid,
  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .source-type-grid {
    grid-template-columns: 1fr;
  }

  .panel-card__header,
  .panel-card__header--source {
    align-items: flex-start;
    flex-direction: column;
  }

  .source-actions {
    justify-content: flex-start;
  }

  .source-type-card__footer {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
