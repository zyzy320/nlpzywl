<template>
  <div class="source-manage-page">
    <section class="stats-grid">
      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--blue">
          <i class="fa fa-database"></i>
        </div>
        <div>
          <p class="stat-card__label">总接入数据源</p>
          <strong class="stat-card__value">{{ totalSources }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--green">
          <i class="fa fa-download"></i>
        </div>
        <div>
          <p class="stat-card__label">今日抓取数据</p>
          <strong class="stat-card__value">{{ todayData }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <div class="stat-card__icon stat-card__icon--orange">
          <i class="fa fa-check-circle-o"></i>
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
            <h3>今日数据抓取趋势</h3>
            <p>按小时查看采集任务的运行节奏和抓取量变化。</p>
          </div>
        </div>
        <div class="panel-card__body panel-card__body--chart">
          <div ref="trendChartRef" class="chart-box"></div>
        </div>
      </div>

      <div class="panel-card">
        <div class="panel-card__header">
          <div>
            <h3>数据源分布占比</h3>
            <p>查看不同来源类型当前接入数量。</p>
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
          <h3>数据接入动态</h3>
          <p>实时展示最近一次采集与状态变化。</p>
        </div>
        <span class="live-badge">
          <span class="live-badge__dot"></span>
          实时更新
        </span>
      </div>
      <div class="panel-card__body">
        <div class="timeline">
          <div
            v-for="(item, index) in accessLogs"
            :key="`${item.time}-${index}`"
            class="timeline-item"
          >
            <span :class="['timeline-item__dot', `is-${item.type}`]"></span>
            <div class="timeline-item__content">
              <span :class="['timeline-item__time', `is-${item.type}`]">{{ item.time }}</span>
              <p>{{ item.message }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section id="source-status" ref="sourceStatusSectionRef" class="panel-card">
      <div class="panel-card__header panel-card__header--source">
        <div>
          <h3>信源状态列表</h3>
          <p>支持勾选多个来源类型批量抓取，也可以进入详情页查看该类型下的完整网站列表。</p>
        </div>
        <div class="source-actions">
          <span class="source-actions__count">共 {{ sources.length }} 个数据源</span>
          <span v-if="selectedTypeCount" class="source-actions__selected">
            已选 {{ selectedTypeCount }} 个类型
          </span>
          <button type="button" class="btn btn--ghost" @click="handleCollectSelectedTypes">
            <i :class="['fa', selectedTypeCount ? 'fa-bolt' : 'fa-refresh']"></i>
            {{ selectedTypeCount ? `抓取已选 (${selectedTypeCount})` : "立即抓取" }}
          </button>
          <button type="button" class="btn btn--soft" @click="openTypeModal">
            <i class="fa fa-tags"></i>
            新增数据源类型
          </button>
          <button type="button" class="btn btn--primary" @click="openAddModal()">
            <i class="fa fa-plus"></i>
            新增数据源
          </button>
        </div>
      </div>

      <div class="panel-card__body">
        <div v-if="sourceTypeCards.length" class="source-type-grid">
          <button
            v-for="item in sourceTypeCards"
            :key="item.type"
            type="button"
            :class="[
              'source-type-card',
              getTypeCardClass(item.type),
              isTypeSelected(item.type) ? 'is-selected' : '',
            ]"
            @click="openTypeDetail(item.type)"
          >
            <div class="source-type-card__top">
              <span :class="['type-tag', getTypeClass(item.type)]">
                {{ item.label }}
              </span>
              <div class="source-type-card__tools" @click.stop>
                <button
                  type="button"
                  :class="['card-check-btn', isTypeSelected(item.type) ? 'is-active' : '']"
                  :title="isTypeSelected(item.type) ? '取消选择' : '选择该类型'"
                  @click.stop="toggleTypeSelection(item.type)"
                >
                  <i class="fa fa-check"></i>
                </button>
                <button
                  type="button"
                  class="card-tool-btn is-danger"
                  title="删除该类型"
                  @click.stop="handleDeleteType(item)"
                >
                  <i class="fa fa-trash"></i>
                </button>
              </div>
            </div>

            <div class="source-type-card__value">{{ item.count }}</div>
            <div class="source-type-card__title">{{ item.description }}</div>

            <div class="source-type-card__meta">
              <span>正常 {{ item.normal }}</span>
              <span>采集中 {{ item.collecting }}</span>
              <span>异常 {{ item.error }}</span>
            </div>

            <div class="source-type-card__footer">
              <span>今日抓取 {{ item.todayCount }}</span>
              <span class="source-type-card__detail-link">
                查看详情
                <i class="fa fa-arrow-right"></i>
              </span>
            </div>
          </button>
        </div>

        <div v-else class="empty-state">
          <div class="empty-state__icon">
            <i class="fa fa-folder-open-o"></i>
          </div>
          <p class="empty-state__title">暂无可展示的来源类型</p>
          <p class="empty-state__desc">新增数据源类型后，这里会生成对应的分类入口卡片。</p>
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
            <el-select v-model="formData.type" placeholder="请选择数据源类型" class="dialog-field">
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
          <button type="button" class="btn btn--ghost" @click="modalVisible = false">取消</button>
          <button type="button" class="btn btn--primary" @click="saveSource">保存</button>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="typeModalVisible"
      title="新增数据源类型"
      width="520px"
      :show-close="false"
    >
      <div class="dialog-shell">
        <div class="dialog-shell__icon dialog-shell__icon--type">
          <i class="fa fa-tags"></i>
        </div>

        <el-form :model="typeFormData" label-width="96px">
          <el-form-item label="类型名称" required>
            <el-input v-model="typeFormData.label" placeholder="请输入数据源类型名称" />
          </el-form-item>

          <el-form-item label="配色主题" required>
            <el-select v-model="typeFormData.theme" placeholder="请选择配色主题" class="dialog-field">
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
              placeholder="请输入该类型的说明文案"
            />
          </el-form-item>
        </el-form>

        <div class="dialog-actions">
          <button type="button" class="btn btn--ghost" @click="typeModalVisible = false">取消</button>
          <button type="button" class="btn btn--primary" @click="handleSaveType">保存</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onActivated, onMounted, onUnmounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import { addDataSource, listDataSource, updateDataSource } from "@/api/system/datasource";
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
  label: "",
  description: "",
  theme: "blue",
});

const trendChartRef = ref(null);
const pieChartRef = ref(null);
const sourceStatusSectionRef = ref(null);
const sources = ref([]);
const sourceTypes = ref([]);
const selectedTypeKeys = ref([]);

let trendChart = null;
let pieChart = null;

const sourceTypeMap = computed(() => buildSourceTypeMap(sourceTypes.value));

const totalSources = computed(() => sources.value.length);
const todayData = computed(() =>
  sources.value.reduce((sum, item) => sum + (Number(item.todayCount) || 0), 0),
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
      todayCount: items.reduce((sum, item) => sum + (Number(item.todayCount) || 0), 0),
      normal: items.filter((item) => item.status === "normal").length,
      collecting: items.filter((item) => item.status === "collecting").length,
      error: items.filter((item) => item.status === "error").length,
    };
  }),
);

const selectedTypeCount = computed(() => selectedTypeKeys.value.length);
const sourceTypeDistribution = computed(() =>
  sourceTypeCards.value.filter((item) => item.count > 0),
);

const accessLogs = computed(() => {
  if (!sources.value.length) {
    return [{ time: "刚刚", type: "info", message: "等待接入数据源后生成采集动态。" }];
  }
  return sources.value.slice(0, 6).map((source) => ({
    time: source.lastCollectTime ? String(source.lastCollectTime).slice(11, 16) : "刚刚",
    type:
      source.status === "error"
        ? "error"
        : source.status === "collecting"
          ? "warning"
          : "success",
    message: `${source.name} 当前状态为 ${getStatusName(source.status)}，今日抓取 ${source.todayCount || 0} 条。`,
  }));
});

function getStatusName(status) {
  const statuses = {
    normal: "正常",
    collecting: "采集中",
    error: "异常",
  };
  return statuses[status] || status || "未知";
}

function getTypeClass(type) {
  return sourceTypeMap.value[type]?.typeClass || "type-default";
}

function getTypeCardClass(type) {
  return sourceTypeMap.value[type]?.cardClass || "source-type-card--default";
}

function isTypeSelected(type) {
  return selectedTypeKeys.value.includes(type);
}

function toggleTypeSelection(type) {
  if (isTypeSelected(type)) {
    selectedTypeKeys.value = selectedTypeKeys.value.filter((item) => item !== type);
    return;
  }
  selectedTypeKeys.value = [...selectedTypeKeys.value, type];
}

function openTypeDetail(type) {
  router.push(`/sys-admin/source-management/type/${type}`);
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
    label: "",
    description: "",
    theme: "blue",
  };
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
  const res = await listDataSource({});
  sources.value = res.rows || res.data || [];
}

async function refreshSourceTypes() {
  sourceTypes.value = getSourceTypeList();
}

async function handleCollectSelectedTypes() {
  const targets = selectedTypeCount.value
    ? sourceTypeCards.value.filter((item) => selectedTypeKeys.value.includes(item.type))
    : sourceTypeCards.value;

  if (!targets.length) {
    ElMessage.warning("暂无可执行抓取的来源类型。");
    return;
  }

  const typeSet = new Set(targets.map((item) => item.type));
  const now = new Date().toISOString().slice(0, 19).replace("T", " ");
  sources.value = sources.value.map((item) =>
    typeSet.has(item.type)
      ? {
          ...item,
          status: "collecting",
          lastCollectTime: now,
          todayCount: Number(item.todayCount || 0) + 1,
        }
      : item,
  );

  ElMessage.success(selectedTypeCount.value ? "已触发所选类型采集" : "已触发全部类型采集");
}

async function handleDeleteType(item) {
  if (!window.confirm(`确定删除来源类型“${item.label}”吗？`)) {
    return;
  }

  try {
    removeSourceType(item.type);
    selectedTypeKeys.value = selectedTypeKeys.value.filter((type) => type !== item.type);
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
    const createdType = saveSourceType({
      type: createSourceTypeKey(typeFormData.value.label),
      label: typeFormData.value.label,
      description: typeFormData.value.description,
      theme: typeFormData.value.theme,
      sortNum: sourceTypes.value.length + 1,
    });
    typeModalVisible.value = false;
    await refreshSourceTypes();
    ElMessage.success("数据源类型新增成功");
    if (!formData.value.type) {
      formData.value.type = createdType.type;
    }
  } catch (error) {
    ElMessage.error(error?.message || "数据源类型新增失败");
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

  const total = todayData.value || 0;
  const points = total
    ? [0.1, 0.24, 0.36, 0.52, 0.71, 0.88, 1].map((ratio) => Math.round(total * ratio))
    : [0, 0, 0, 0, 0, 0, 0];

  trendChart.setOption({
    tooltip: { trigger: "axis" },
    grid: { left: "3%", right: "4%", bottom: "3%", containLabel: true },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: ["08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00"],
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
    if ((overflowY === "auto" || overflowY === "scroll") && parent.scrollHeight > parent.clientHeight) {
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
  if (storageTarget !== "source-status" && queryTarget !== "source-status") return;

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

watch([sources, sourceTypes], refreshCharts, { deep: true });
watch(
  sourceTypes,
  (list) => {
    const validTypes = new Set(list.map((item) => item.type));
    selectedTypeKeys.value = selectedTypeKeys.value.filter((item) => validTypes.has(item));
  },
  { deep: true },
);

onMounted(async () => {
  await Promise.all([refreshSourceTypes(), getList()]);
  await refreshCharts();
  await restoreScrollPosition();
  window.addEventListener("resize", handleResize);
});

onActivated(async () => {
  await refreshSourceTypes();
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

.timeline {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.timeline-item {
  display: flex;
  gap: 12px;
}

.timeline-item__dot {
  width: 11px;
  height: 11px;
  margin-top: 8px;
  border-radius: 999px;
  flex-shrink: 0;
}

.timeline-item__dot.is-success {
  background: #22c55e;
}

.timeline-item__dot.is-warning {
  background: #fb923c;
}

.timeline-item__dot.is-error {
  background: #ef4444;
}

.timeline-item__dot.is-info {
  background: #64748b;
}

.timeline-item__content {
  flex: 1;
  padding: 14px 16px;
  border-radius: 18px;
  background: #f8fafc;
  border: 1px solid #edf2f7;
}

.timeline-item__time {
  display: inline-flex;
  margin-bottom: 6px;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.timeline-item__time.is-success {
  background: #ecfdf3;
  color: #16a34a;
}

.timeline-item__time.is-warning {
  background: #fff6ea;
  color: #ea580c;
}

.timeline-item__time.is-error {
  background: #fff1f2;
  color: #dc2626;
}

.timeline-item__time.is-info {
  background: #f1f5f9;
  color: #475569;
}

.timeline-item__content p {
  margin: 0;
  color: #334155;
  line-height: 1.7;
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
  transition: transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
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

.source-type-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.source-type-card {
  position: relative;
  border: 1px solid #e7ecf4;
  border-radius: 24px;
  padding: 22px 22px 20px;
  text-align: left;
  background: #fff;
  box-shadow: 0 16px 34px rgba(15, 23, 42, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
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
