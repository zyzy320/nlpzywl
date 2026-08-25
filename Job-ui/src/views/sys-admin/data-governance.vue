<template>
  <div v-loading="loading" class="governance-page">
    <section class="governance-hero">
      <div>
        <span class="hero-kicker">MULTI-SOURCE JOB INTELLIGENCE</span>
        <h1>多源岗位数据治理引擎</h1>
        <p>汇聚招聘 JD、企业官网与行业趋势，完成清洗、交叉验证、岗位标准化与证据留痕。</p>
      </div>
      <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
        <button type="button" class="narrator-quick-btn" @click="openNarrator">
          <i class="fas fa-cat"></i>
          <span>让小职为您讲解</span>
        </button>
        <button type="button" class="refresh-btn" @click="loadOverview">
          <i class="fa fa-refresh"></i>
          刷新数据
        </button>
      </div>
    </section>

    <section class="metric-grid">
      <article v-for="item in metrics" :key="item.label" class="metric-card">
        <span :class="['metric-card__icon', item.tone]">
          <i :class="item.icon"></i>
        </span>
        <div>
          <p>{{ item.label }}</p>
          <strong>{{ formatNumber(item.value) }}</strong>
          <small>{{ item.sub }}</small>
        </div>
      </article>
    </section>

    <section class="panel pipeline-panel">
      <div class="panel-head">
        <div>
            <h2>多源异构数据 → 可用岗位知识</h2>
          <!-- <p>每一步都保留来源追溯，便于检查原始页面、清洗结果和评分依据。</p> -->
        </div>
        <span class="time-badge"
          >最近入库：{{ overview.lastCrawlTime || "暂无" }}</span
        >
      </div>
      <div class="pipeline">
        <article
          v-for="step in data.pipeline"
          :key="step.code"
          class="pipeline-step"
        >
          <span class="pipeline-step__code">{{ step.code }}</span>
          <h3>{{ step.title }}</h3>
          <strong>{{ formatNumber(step.count) }}</strong>
          <small>{{ step.unit }}</small>
          <p>{{ step.desc }}</p>
        </article>
      </div>
      <figure class="governance-loop">
        <div class="governance-loop__head">
          <div>
            <h3>岗位数据治理闭环 · 采集—清洗—验证—入库—发布</h3>
          </div>
        </div>
        <img
          :src="dataGovernanceLoopGif"
          alt="岗位数据从新闻关键词趋势采集、招聘网站和企业官网岗位爬取、原始入库、清洗结构化、趋势质量评分、岗位库写入到管理员审核发布的动态闭环"
          loading="lazy"
        />
        <!--        <figcaption>节点顺序与上方数据治理流程保持一致，每轮开始前短暂停顿，审核发布是岗位治理链路的最终节点。</figcaption>-->
      </figure>
      <div class="cleaning-compare">
        <div class="compare-head">
          <div>
            <h3>不同原始格式清洗前后对照</h3>
          </div>
        </div>
        <div v-if="displayCleaningSamples.length" class="compare-scrollbox">
          <article
            v-for="item in displayCleaningSamples"
            :key="`${item.rawFormat}-${item.rawId}`"
            :class="['compare-card', `compare-card--${item.sourceType}`]"
          >
            <div class="compare-side compare-side--raw">
              <div class="compare-side__head">
                <span>真实原始载荷 · {{ rawFormatLabel(item.rawFormat) }}</span>
                <small>
                  <i :class="sourceTypeIcon(item.sourceType)"></i>
                  {{ sourceTypeLabel(item.sourceType) }} ·
                  {{ item.sourceName || "未知信源" }}
                </small>
              </div>
              <h4>{{ item.rawTitle || "未命名原始标题" }}</h4>
              <pre class="raw-snippet">{{
                item.rawSnippet || "暂无原始内容片段"
              }}</pre>
              <div class="compare-meta">
                <span>真实清洗记录</span>
                <span>{{ statusLabel(item.rawStatus) }}</span>
                <span>{{ item.crawlTime || "暂无时间" }}</span>
              </div>
            </div>
            <div class="compare-arrow">
              <i class="fa fa-long-arrow-right"></i>
              <span>清洗转换</span>
              <small v-for="step in cleanSteps(item)" :key="step">{{
                step
              }}</small>
            </div>
            <div class="compare-side compare-side--clean">
              <div class="compare-side__head">
                <span>标准化岗位—能力要素</span>
                <small
                  >新兴度 {{ item.emergingScore || 0 }} / 质量
                  {{ item.qualityScore || 0 }}</small
                >
              </div>
              <h4>{{ item.jobTitle || "未命名岗位" }}</h4>
              <dl class="clean-fields">
                <div>
                  <dt>公司</dt>
                  <dd>{{ item.company || "未披露" }}</dd>
                </div>
                <div>
                  <dt>地点</dt>
                  <dd>{{ item.location || "未披露" }}</dd>
                </div>
                <div>
                  <dt>薪资</dt>
                  <dd>{{ item.salary || "未披露" }}</dd>
                </div>
                <div>
                  <dt>状态</dt>
                  <dd>{{ item.jobStatus || "待审核" }}</dd>
                </div>
              </dl>
              <div class="tag-line">
                <span
                  v-for="tag in parseTags(item.tags).slice(0, 5)"
                  :key="tag"
                >
                  {{ tag }}
                </span>
                <span v-if="!parseTags(item.tags).length">暂无标签</span>
              </div>
            </div>
          </article>
        </div>
        <p v-if="!displayCleaningSamples.length" class="empty-text">
          当前暂无真实的岗位清洗对照记录
        </p>
      </div>
    </section>

    <section class="two-column">
      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>多源异构数据接入</h2>
            <p>招聘平台提供真实需求，企业官网提供一手岗位，新闻与政策提供趋势信号；多源交叉验证，降低单一来源偏差。</p>
          </div>
        </div>
        <div class="source-table">
          <div class="source-table__row source-table__row--head">
            <span>来源类型</span>
            <span>信源</span>
            <span>原始数据</span>
            <span>岗位</span>
            <span>趋势</span>
          </div>
          <div
            v-for="item in displaySourceTypes"
            :key="item.sourceType"
            class="source-table__row"
          >
            <span>
              <b>{{ sourceTypeLabel(item.sourceType) }}</b>
              <small>{{ sourceTypeHint(item) }}</small>
            </span>
            <span>{{ formatNumber(item.sourceCount) }}</span>
            <span>{{ formatNumber(item.rawCount) }}</span>
            <span>{{ formatNumber(item.jobCount) }}</span>
            <span>{{ formatNumber(item.signalCount) }}</span>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>岗位与能力评分逻辑</h2>
            <p>
              趋势命中、字段质量、多源一致性与标准化结果共同形成可解释评分，不把黑盒结论直接交给管理员。
            </p>
          </div>
        </div>
        <div class="score-rule-list">
          <div v-for="rule in scoreRules" :key="rule.title" class="score-rule">
            <span>{{ rule.weight }}</span>
            <div>
              <h3>{{ rule.title }}</h3>
              <p>{{ rule.desc }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="two-column">
      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>原始数据质量状态</h2>
            <p>
              保留原文、链接与处理状态，让每条岗位结论可回溯，失败数据不会直接进入可用岗位。
            </p>
          </div>
        </div>
        <div class="bar-list">
          <div
            v-for="item in rawStatusWithRate"
            :key="item.status"
            class="bar-item"
          >
            <div class="bar-item__top">
              <span>{{ statusLabel(item.status) }}</span>
              <strong>{{ formatNumber(item.count) }}</strong>
            </div>
            <div class="bar-track">
              <i :style="{ width: `${item.rate}%` }"></i>
            </div>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>岗位潜力分布</h2>
            <p>识别高潜岗位与能力信号，为后续图谱构建和标准更新提供优先级。</p>
          </div>
        </div>
        <div class="score-bars">
          <div
            v-for="item in scoreBandsWithRate"
            :key="item.band"
            class="score-band"
          >
            <span>{{ item.band }}</span>
            <div class="score-band__bar">
              <i :style="{ width: `${item.rate}%` }"></i>
            </div>
            <strong>{{ formatNumber(item.count) }}</strong>
          </div>
        </div>
        <div class="score-summary">
          <span>平均新兴度 {{ overview.avgEmergingScore || 0 }}</span>
          <span>平均质量分 {{ overview.avgQualityScore || 0 }}</span>
        </div>
      </div>
    </section>

    <section class="panel">
      <div class="panel-head">
        <div>
          <h2>趋势信号与原始证据</h2>
          <p>从新闻趋势、岗位标签与来源页面提取信号，支持回看、核验与人工修正。</p>
        </div>
      </div>
      <div class="detail-grid">
        <div>
          <div class="col-title">热点关键词</div>
          <div class="keyword-cloud">
            <span
              v-for="item in displayKeywords"
              :key="item.name"
              :style="{ '--size': keywordSize(item.count) }"
            >
              {{ item.name }}
              <small>{{ item.count }}</small>
            </span>
            <p v-if="!displayKeywords.length" class="empty-text">
              暂无关键词数据
            </p>
          </div>
        </div>
        <div>
          <div class="col-title">最近原始数据</div>
          <div class="raw-list">
            <article
              v-for="item in data.recentRaw"
              :key="item.id"
              :class="['raw-item', item.url ? 'raw-item--link' : '']"
              @click="openRawLink(item)"
            >
              <div>
                <h3>{{ item.title || "未命名原始数据" }}</h3>
                <p>
                  {{ sourceTypeLabel(item.sourceType) }} ·
                  {{ item.sourceName || "未知来源" }}
                </p>
              </div>
              <span>{{ item.crawlTime || "暂无时间" }}</span>
            </article>
            <p v-if="!data.recentRaw.length" class="empty-text">暂无原始数据</p>
          </div>
        </div>
      </div>
    </section>

    <DigitalHumanNarrator
      ref="narratorRef"
      :overview="overview"
      :pipeline="data.pipeline"
      :source-types="data.sourceTypes"
    />
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import { getDataProcessingOverview } from "@/api/system/datasource";
import dataGovernanceLoopGif from "@/assets/images/data-governance-loop.gif";
import DigitalHumanNarrator from "@/components/DigitalHumanNarrator.vue";

const loading = ref(false);
const data = ref({
  overview: {},
  pipeline: [],
  sourceTypes: [],
  rawStatus: [],
  scoreBands: [],
  recentRaw: [],
  cleaningSamples: [],
  keywords: [],
});

const overview = computed(() => data.value.overview || {});

// 统一去关键词首尾包裹符：【】「」『』[]（）()《》""'' 等，并对同名关键词合并计数
// 如合并后展示不足，再按原始顺序补充去壳后的"新面孔"，最多显示 24 条
const displayKeywords = computed(() => {
  const stripWrappers = (s) =>
    String(s || "")
      .replace(/^[\[【（(《「『"“'`]+/, "")
      .replace(/[\]】）)》」』"”'`]+$/, "")
      .trim();

  const MIN_COUNT = 18;
  const MAX_COUNT = 24;

  // 1) 先按"去壳后同名"合并加总，保证主流词不重复
  const counter = new Map();
  const firstSeenOrder = [];
  (data.value.keywords || []).forEach((item) => {
    const name = stripWrappers(item.name);
    if (!name || name.length < 2) return;
    if (!counter.has(name)) firstSeenOrder.push(name);
    counter.set(name, (counter.get(name) || 0) + Number(item.count || 0));
  });
  const merged = [...counter.entries()]
    .sort((a, b) => b[1] - a[1])
    .map(([name, count]) => ({ name, count, __merged: true }));

  // 2) 如果合并后数量太少，用原始"去壳"过的词逐个补齐（只加没出现过的新面孔）
  const result = merged.slice(0, MAX_COUNT);
  const usedNames = new Set(result.map((r) => r.name));
  if (result.length < MIN_COUNT) {
    for (const item of data.value.keywords || []) {
      if (result.length >= MIN_COUNT) break;
      const name = stripWrappers(item.name);
      if (!name || name.length < 2 || usedNames.has(name)) continue;
      usedNames.add(name);
      result.push({ name, count: Number(item.count || 0), __merged: false });
    }
  }
  // 3) 最后再整体排一下（补齐的项也按热度排，但保留合并过的词天然靠前）
  return result
    .sort((a, b) => {
      if (a.__merged !== b.__merged) return a.__merged ? -1 : 1;
      return b.count - a.count;
    })
    .slice(0, MAX_COUNT)
    .map(({ name, count }) => ({ name, count }));
});

// 页面端保持与后端相同的优先级：先覆盖格式，再用未展示渠道补足，最多十条。
const displayCleaningSamples = computed(() => {
  const formatPriority = [
    "api_json",
    "html",
    "markdown",
    "plain_text",
    "ocr_text",
    "vision_json",
    "structured_json",
    "unknown",
  ];
  const priorityOf = (format) => {
    const index = formatPriority.indexOf(format);
    return index < 0 ? formatPriority.length : index;
  };
  const candidates = (data.value.cleaningSamples || [])
    .map((item, index) => ({
      ...item,
      rawFormat: resolveRawFormat(item),
      __sourceIndex: index,
    }))
    .sort(
      (a, b) =>
        priorityOf(a.rawFormat) - priorityOf(b.rawFormat) ||
        a.__sourceIndex - b.__sourceIndex,
    );
  const selected = [];
  const selectedFormats = new Set();
  const selectedChannels = new Set();
  const selectedSamples = new Set();

  const append = (item) => {
    const sampleKey = `${item.rawFormat}|${item.rawId}`;
    if (selectedSamples.has(sampleKey) || selected.length >= 10) return false;
    selected.push(item);
    selectedSamples.add(sampleKey);
    selectedFormats.add(item.rawFormat);
    selectedChannels.add(
      `${item.sourceType || "unknown"}|${item.sourceName || "未知信源"}`,
    );
    return true;
  };

  candidates.forEach((item) => {
    if (!selectedFormats.has(item.rawFormat)) append(item);
  });
  candidates.forEach((item) => {
    const channelKey = `${item.sourceType || "unknown"}|${item.sourceName || "未知信源"}`;
    if (!selectedChannels.has(channelKey)) append(item);
  });
  return selected.map(({ __sourceIndex, ...item }) => item);
});

const displayedChannels = computed(() =>
  displayCleaningSamples.value.map((item) => ({
    key: `${item.rawFormat}-${item.rawId}`,
    type: item.sourceType || "unknown",
    format: item.rawFormat,
    label: `${sourceTypeLabel(item.sourceType)} · ${item.sourceName || "未知信源"}`,
  })),
);

function resolveRawFormat(item) {
  const declared = String(item?.rawFormat || "").toLowerCase();
  const supportedFormats = [
    "api_json",
    "html",
    "markdown",
    "plain_text",
    "ocr_text",
    "vision_json",
    "structured_json",
    "unknown",
  ];
  if (supportedFormats.includes(declared) && declared !== "unknown") {
    return declared;
  }
  // 兼容迁移前接口仍可能返回的旧格式值。
  if (declared === "json") return "structured_json";
  if (declared === "text") return "plain_text";

  const snippet = String(item?.rawSnippet || "").trim();
  if (snippet.startsWith("{") || snippet.startsWith("[")) return "api_json";
  if (snippet.startsWith("<")) return "html";
  return snippet ? "plain_text" : "unknown";
}

function rawFormatLabel(format) {
  return (
    {
      api_json: "API JSON",
      html: "原始 HTML",
      markdown: "原始 Markdown",
      ocr_text: "OCR 文本",
      vision_json: "视觉识别 JSON",
      plain_text: "原始文本",
      structured_json: "结构化 JSON",
      unknown: "未知格式",
    }[format] || "未知格式"
  );
}

const typeLabels = {
  recruitment_site: "招聘网站",
  company_official: "企业官网",
  news_media: "新闻媒体",
  policy_report: "政策报告",
  api_data: "API 数据",
};

const statusLabels = {
  processed: "已清洗",
  failed: "解析失败",
  pending: "待处理",
  unknown: "未知状态",
};

const primarySourceTypes = [
  "company_official",
  "news_media",
  "recruitment_site",
];

const scoreRules = [
  {
    weight: "关键词",
    title: "新闻趋势与岗位关键词命中",
    desc: "新闻关键词、岗位标题、岗位标签中出现 AI、机器人、芯片、低空经济等新兴词时提高新兴度。",
  },
  {
    weight: "完整度",
    title: "字段完整和可读性",
    desc: "公司、地点、薪资、职责、要求、标签越完整，质量分越高，低质量原始数据不会直接展示。",
  },
  {
    weight: "来源",
    title: "多源交叉验证",
    desc: "招聘网站提供市场招聘需求，企业官网提供真实岗位供给，新闻媒体提供趋势背景。",
  },
  {
    weight: "去重",
    title: "标准化与去重",
    desc: "岗位名称、公司和地点会归一化生成去重键，避免同一岗位重复进入可用数据。",
  },
];

const metrics = computed(() => [
  {
    label: "接入数据源",
    value: overview.value.sourceCount,
    sub: `启用 ${formatNumber(overview.value.enabledSourceCount)} 个`,
    icon: "fa fa-database",
    tone: "tone-blue",
  },
  {
    label: "原始爬取数据",
    value: overview.value.rawCount,
    sub: `已清洗 ${overview.value.rawProcessedRate || 0}%`,
    icon: "fa fa-download",
    tone: "tone-green",
  },
  {
    label: "可用岗位数据",
    value: overview.value.jobCount,
    sub: `已发布 ${formatNumber(overview.value.publishedJobCount)} 条`,
    icon: "fa fa-briefcase",
    tone: "tone-orange",
  },
  {
    label: "趋势新闻信号",
    value: overview.value.trendSignalCount,
    sub: `高新兴岗位 ${formatNumber(overview.value.highEmergingJobCount)} 条`,
    icon: "fa fa-line-chart",
    tone: "tone-purple",
  },
]);

const rawStatusWithRate = computed(() => {
  const max = Math.max(
    ...data.value.rawStatus.map((item) => Number(item.count) || 0),
    1,
  );
  return data.value.rawStatus.map((item) => ({
    ...item,
    rate: Math.round(((Number(item.count) || 0) / max) * 100),
  }));
});

const displaySourceTypes = computed(() =>
  data.value.sourceTypes.filter((item) => {
    if (primarySourceTypes.includes(item.sourceType)) return true;
    return (
      Number(item.rawCount || 0) +
        Number(item.jobCount || 0) +
        Number(item.signalCount || 0) >
      0
    );
  }),
);

const scoreBandsWithRate = computed(() => {
  const max = Math.max(
    ...data.value.scoreBands.map((item) => Number(item.count) || 0),
    1,
  );
  return data.value.scoreBands.map((item) => ({
    ...item,
    rate: Math.round(((Number(item.count) || 0) / max) * 100),
  }));
});

async function loadOverview() {
  loading.value = true;
  try {
    const res = await getDataProcessingOverview();
    data.value = {
      ...data.value,
      ...(res.data || {}),
    };
  } catch (error) {
    ElMessage.error(error?.message || "数据治理概览加载失败");
  } finally {
    loading.value = false;
  }
}

function formatNumber(value) {
  const num = Number(value || 0);
  return Number.isFinite(num) ? num.toLocaleString("zh-CN") : "0";
}

function sourceTypeLabel(type) {
  return typeLabels[type] || type || "未知类型";
}

function sourceTypeIcon(type) {
  return (
    {
      recruitment_site: "fa fa-users",
      company_official: "fa fa-building",
      api_data: "fa fa-code",
      news_media: "fa fa-newspaper-o",
      policy_report: "fa fa-file-text-o",
    }[type] || "fa fa-database"
  );
}

function cleanSteps(item) {
  const steps = ["噪声清理", "字段抽取"];
  if (item?.company || item?.location || item?.salary) steps.push("字段规范");
  if (item?.dedupKey) steps.push("岗位去重");
  if (item?.qualityScore != null || item?.emergingScore != null)
    steps.push("质量评分");
  return steps;
}

function sourceTypeHint(item) {
  const type = item?.sourceType;
  if (type === "news_media") return "趋势关键词来源";
  if (type === "recruitment_site") return "招聘岗位来源";
  if (type === "company_official") return "企业官网岗位来源";
  return item?.lastTime || "补充数据来源";
}

function statusLabel(status) {
  return statusLabels[status] || status || "未知状态";
}

function parseTags(value) {
  if (!value) return [];
  if (Array.isArray(value)) return value.filter(Boolean);
  const text = String(value).trim();
  if (!text) return [];
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed))
      return parsed.map((item) => String(item).trim()).filter(Boolean);
  } catch (error) {
    // fall through to delimiter split
  }
  return text
    .split(/[,，;；、\n\r\t/]+/)
    .map((item) => item.trim())
    .filter(Boolean);
}

function keywordSize(count) {
  const max = Math.max(
    ...displayKeywords.value.map((item) => Number(item.count) || 0),
    1,
  );
  const size = 13 + ((Number(count) || 0) / max) * 13;
  return `${Math.round(size)}px`;
}

function normalizedUrl(url) {
  const raw = String(url || "").trim();
  if (!raw) return "";
  if (/^https?:\/\//i.test(raw)) return raw;
  if (raw.startsWith("//"))
    return `${window.location?.protocol || "https:"}${raw}`;
  if (/^www\./i.test(raw)) return `https://${raw}`;
  return "";
}

function openRawLink(item) {
  const url = normalizedUrl(item?.url);
  if (!url) return;
  window.open(url, "_blank", "noopener,noreferrer");
}

const narratorRef = ref(null);

function openNarrator() {
  if (narratorRef.value) {
    narratorRef.value.togglePanel?.();
    nextTick(() => {
      setTimeout(() => {
        narratorRef.value?.playAllScripts?.();
      }, 500);
    });
  }
}

onMounted(loadOverview);
</script>

<style scoped lang="scss">
.governance-page {
  min-height: 100%;
  color: #172033;
}

.governance-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 30px;
  border-radius: 12px;
  background:
    linear-gradient(120deg, rgba(15, 118, 110, 0.88), rgba(30, 64, 175, 0.82)),
    url("https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1600&q=80");
  background-size: cover;
  background-position: center;
  color: #fff;
  box-shadow: 0 12px 30px rgba(18, 49, 91, 0.16);
}

.hero-kicker {
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 1.8px;
  color: #bff7ff;
}

.governance-hero h1 {
  margin: 8px 0 8px;
  font-size: 28px;
  line-height: 1.25;
}

.governance-hero p {
  max-width: 850px;
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
  line-height: 1.8;
}

.refresh-btn {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 38px;
  padding: 0 16px;
  border: 1px solid rgba(255, 255, 255, 0.46);
  border-radius: 8px;
  color: #fff;
  background: rgba(255, 255, 255, 0.13);
  cursor: pointer;
}

.narrator-quick-btn {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 18px;
  border: 1px solid rgba(15, 135, 155, 0.3);
  border-radius: 12px;
  color: #0f5f6e;
  background: linear-gradient(135deg, #ffffff 0%, #e7f5f7 60%, #edf5fb 100%);
  box-shadow: 0 5px 15px rgba(15, 135, 155, 0.15);
  cursor: pointer;
  font-weight: 800;
  font-size: 13px;
  letter-spacing: 0.3px;
  transition: all 0.25s cubic-bezier(0.16, 1, 0.3, 1);

  i {
    color: #0f879b;
    font-size: 16px;
    transition: transform 0.3s ease;
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(15, 135, 155, 0.25);
    background: linear-gradient(135deg, #ffffff 0%, #d4eef1 60%, #daeef8 100%);
    border-color: rgba(15, 135, 155, 0.5);

    i {
      transform: rotate(-8deg) scale(1.1);
    }
  }

  &:active {
    transform: translateY(0);
  }
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin: 18px 0;
}

.metric-card,
.panel {
  border: 1px solid #e3ebf4;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 8px 22px rgba(31, 45, 61, 0.06);
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
  padding: 18px;
}

.metric-card__icon {
  width: 46px;
  height: 46px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #fff;
  font-size: 18px;
}

.tone-blue {
  background: linear-gradient(135deg, #2563eb, #60a5fa);
}
.tone-green {
  background: linear-gradient(135deg, #0f9f8f, #43c6ac);
}
.tone-orange {
  background: linear-gradient(135deg, #f59e0b, #f97316);
}
.tone-purple {
  background: linear-gradient(135deg, #7c3aed, #a78bfa);
}

.metric-card p,
.metric-card small {
  margin: 0;
  color: #718096;
  font-size: 12px;
}

.metric-card strong {
  display: block;
  margin: 2px 0;
  color: #111827;
  font-size: 26px;
  line-height: 1.1;
}

.panel {
  padding: 22px;
  margin-bottom: 18px;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.panel-head h2 {
  margin: 0;
  color: #162033;
  font-size: 18px;
}

.panel-head p {
  margin: 6px 0 0;
  color: #718096;
  font-size: 13px;
}

.time-badge {
  flex-shrink: 0;
  padding: 7px 11px;
  border-radius: 999px;
  color: #0f766e;
  background: #ecfdf5;
  font-size: 12px;
  font-weight: 800;
}

.pipeline {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
}

.pipeline-step {
  position: relative;
  min-height: 208px;
  padding: 18px;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  background: linear-gradient(180deg, #fbfdff 0%, #f6fafc 100%);
}

.pipeline-step__code {
  color: #0e7490;
  font-weight: 900;
  font-size: 12px;
}

.pipeline-step h3 {
  margin: 8px 0 12px;
  font-size: 16px;
}

.pipeline-step strong {
  display: block;
  color: #0f172a;
  font-size: 24px;
}

.pipeline-step small {
  color: #64748b;
}

.pipeline-step p {
  margin: 14px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.65;
}

.governance-loop {
  margin: 18px 0 0;
  padding: 16px;
  border: 1px solid #dcebf1;
  border-radius: 12px;
  background: linear-gradient(180deg, #fbfeff 0%, #f5fafc 100%);
}

.governance-loop__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.governance-loop__head span {
  color: #0e7490;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.08em;
}

.governance-loop__head h3 {
  margin: 4px 0 0;
  color: #0f172a;
  font-size: 17px;
}

.governance-loop__head small {
  flex: 0 0 auto;
  padding: 7px 10px;
  border-radius: 999px;
  color: #0f766e;
  background: #e9fbf7;
  font-weight: 800;
}

.governance-loop__head small i {
  margin-right: 5px;
}

.governance-loop img {
  display: block;
  width: 100%;
  height: auto;
  border: 1px solid #d9edf1;
  border-radius: 10px;
  background: #f8fbfe;
}

.governance-loop figcaption {
  margin-top: 9px;
  color: #64748b;
  font-size: 12px;
  line-height: 1.6;
}

.cleaning-compare {
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px solid #e5edf5;
}

.compare-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 14px;
}

.compare-head h3 {
  margin: 0;
  color: #172033;
  font-size: 16px;
}

.compare-head p {
  margin: 5px 0 0;
  color: #718096;
  font-size: 13px;
}

.channel-legend {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.channel-legend span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 9px;
  border: 1px solid #dce6ee;
  border-radius: 999px;
  color: #526477;
  background: #f8fafc;
  font-size: 11px;
  font-weight: 800;
}

.channel-legend .channel-tone--recruitment_site {
  color: #1d4ed8;
  border-color: #bfdbfe;
  background: #eff6ff;
}

.channel-legend .channel-tone--company_official {
  color: #0f766e;
  border-color: #bfe9df;
  background: #effaf7;
}

.channel-legend .channel-tone--api_data {
  color: #7c3aed;
  border-color: #ddd0fa;
  background: #f6f2ff;
}

.compare-scrollbox {
  margin-top: 12px;
  max-height: 440px;
  padding: 14px;
  overflow-y: auto;
  overscroll-behavior: contain;
  border: 1px solid #e5edf5;
  border-radius: 12px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fbfd 100%);
}

.compare-scrollbox::-webkit-scrollbar {
  width: 8px;
}

.compare-scrollbox::-webkit-scrollbar-track {
  border-radius: 999px;
  background: #edf2f7;
}

.compare-scrollbox::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: #9cc7d6;
}

.compare-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 92px minmax(0, 1fr);
  gap: 14px;
  align-items: stretch;
  min-height: 0;
  margin-bottom: 14px;
}

.compare-card:last-child {
  margin-bottom: 0;
}

.compare-card--recruitment_site .compare-side--raw {
  border-left: 4px solid #3b82f6;
}

.compare-card--company_official .compare-side--raw {
  border-left: 4px solid #14b8a6;
}

.compare-card--api_data .compare-side--raw {
  border-left: 4px solid #8b5cf6;
}

.compare-side {
  min-width: 0;
  padding: 16px;
  border-radius: 10px;
  border: 1px solid #e5edf5;
  overflow: visible;
}

.compare-side--raw {
  background: #f8fafc;
}

.compare-side--clean {
  border-color: #cceee4;
  background: #f2fbf8;
}

.compare-side__head {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  color: #64748b;
  font-size: 12px;
  font-weight: 900;
}

.compare-side__head small {
  overflow: hidden;
  max-width: 58%;
  color: #0f766e;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.compare-side__head small i {
  margin-right: 4px;
}

.compare-side h4 {
  margin: 12px 0;
  overflow-wrap: anywhere;
  color: #111827;
  font-size: 15px;
  line-height: 1.45;
}

.raw-snippet {
  max-height: 116px;
  overflow-y: auto;
  margin: 0;
  padding: 10px;
  border-radius: 8px;
  color: #64748b;
  background: rgba(226, 232, 240, 0.45);
  font-family: Consolas, "Courier New", monospace;
  font-size: 12px;
  line-height: 1.55;
  overflow-wrap: anywhere;
  white-space: pre-wrap;
}

.compare-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.compare-meta span,
.tag-line span {
  padding: 5px 8px;
  border-radius: 999px;
  color: #475569;
  background: #e2e8f0;
  font-size: 12px;
  font-weight: 800;
}

.compare-arrow {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #0e7490;
  font-size: 12px;
  font-weight: 900;
}

.compare-arrow i {
  width: 38px;
  height: 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #fff;
  background: linear-gradient(135deg, #0ea5e9, #14b8a6);
}

.compare-arrow small {
  padding: 3px 6px;
  border-radius: 999px;
  color: #587181;
  background: #edf4f7;
  font-size: 9px;
  font-weight: 700;
  white-space: nowrap;
}

.clean-fields {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px 12px;
  margin: 0;
}

.clean-fields div {
  min-width: 0;
}

.clean-fields dt {
  color: #64748b;
  font-size: 12px;
}

.clean-fields dd {
  margin: 3px 0 0;
  color: #172033;
  font-size: 13px;
  font-weight: 900;
  overflow-wrap: anywhere;
}

.tag-line {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.tag-line span {
  color: #0f766e;
  background: #ccfbf1;
}

.two-column {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(0, 1fr);
  gap: 18px;
}

.source-table {
  display: grid;
  gap: 8px;
}

.source-table__row {
  display: grid;
  grid-template-columns: 1.5fr repeat(4, minmax(68px, 0.7fr));
  gap: 12px;
  align-items: center;
  padding: 12px 14px;
  border-radius: 8px;
  background: #f8fafc;
  color: #334155;
  font-size: 13px;
}

.source-table__row--head {
  color: #64748b;
  background: #eef6fb;
  font-weight: 900;
}

.source-table b,
.source-table small {
  display: block;
}

.source-table small {
  margin-top: 3px;
  color: #94a3b8;
  font-size: 11px;
}

.bar-list,
.score-bars,
.score-rule-list {
  display: grid;
  gap: 13px;
}

.bar-item__top,
.score-band {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: #334155;
  font-size: 13px;
}

.bar-track,
.score-band__bar {
  height: 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #edf2f7;
}

.bar-track i,
.score-band__bar i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #0ea5e9, #14b8a6);
}

.score-band span {
  width: 62px;
  color: #64748b;
}

.score-band__bar {
  flex: 1;
}

.score-band strong {
  width: 54px;
  text-align: right;
}

.score-rule {
  display: grid;
  grid-template-columns: 62px 1fr;
  gap: 12px;
  padding: 13px;
  border-radius: 8px;
  background: #f8fafc;
}

.score-rule span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 30px;
  border-radius: 6px;
  color: #0f766e;
  background: #ccfbf1;
  font-weight: 900;
  font-size: 12px;
}

.score-rule h3 {
  margin: 0 0 4px;
  color: #172033;
  font-size: 14px;
}

.score-rule p {
  margin: 0;
  color: #64748b;
  font-size: 12px;
  line-height: 1.65;
}

.score-summary {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

.score-summary span {
  padding: 7px 10px;
  border-radius: 999px;
  color: #1e40af;
  background: #eff6ff;
  font-size: 12px;
  font-weight: 800;
}

.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.4fr);
  gap: 18px;
}

.col-title {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  margin-bottom: 12px;
  border-radius: 6px;
  color: #0f766e;
  background: #ecfdf5;
  font-size: 13px;
  font-weight: 800;
}

.keyword-cloud {
  align-content: start;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.keyword-cloud span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 9px;
  border-radius: 8px;
  color: #0f766e;
  background: #ecfdf5;
  font-size: var(--size);
  font-weight: 900;
}

.keyword-cloud small {
  color: #64748b;
  font-size: 11px;
}

.raw-list {
  display: grid;
  gap: 10px;
}

.raw-item {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 14px;
  align-items: center;
  padding: 13px 14px;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  background: #fff;
}

.raw-item--link {
  cursor: pointer;
}

.raw-item--link:hover {
  border-color: #7dd3fc;
  background: #f0f9ff;
}

.raw-item h3 {
  overflow: hidden;
  margin: 0;
  color: #172033;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.raw-item p {
  margin: 5px 0 0;
  color: #64748b;
  font-size: 12px;
}

.raw-item span {
  color: #94a3b8;
  font-size: 12px;
  white-space: nowrap;
}

.empty-text {
  margin: 0;
  color: #94a3b8;
  font-size: 13px;
}

@media (max-width: 1180px) {
  .metric-grid,
  .pipeline,
  .compare-card,
  .two-column,
  .detail-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .compare-arrow {
    display: none;
  }
}

@media (max-width: 760px) {
  .governance-hero,
  .panel-head,
  .compare-head,
  .governance-loop__head {
    display: block;
  }

  .governance-loop__head small {
    display: inline-block;
    margin-top: 10px;
  }

  .channel-legend {
    justify-content: flex-start;
    margin-top: 12px;
  }

  .refresh-btn,
  .time-badge {
    margin-top: 14px;
  }

  .metric-grid,
  .pipeline,
  .compare-card,
  .two-column,
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .compare-scrollbox {
    max-height: 560px;
    padding: 12px;
  }

  .source-table__row {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
