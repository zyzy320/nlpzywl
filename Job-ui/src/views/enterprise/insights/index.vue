 <template>
  <div class="ent-page ins-page">
    <el-tabs v-model="activeTab" class="ins-tabs" @tab-change="onTabChange">
      <!-- ============ 岗位趋势洞察 ============ -->
      <el-tab-pane name="trends">
        <template #label>
          <span class="ins-tab-label">
            <el-icon><DataLine /></el-icon>
            岗位趋势洞察
          </span>
        </template>
        <el-skeleton v-if="trendLoading" :rows="6" animated />
        <template v-else-if="trend">
          <section class="trend-section reveal">
            <section class="opportunity-strip reveal-item" style="--i: 0">
              <div class="opportunity-strip__intro">
                <span class="opportunity-strip__eyebrow">
                  <i></i>
                </span>
                <h1>趋势与岗位能力机会</h1>
                <p>从多源招聘信号中发现岗位变化，追踪能力增长、岗位热度与企业布局价值</p>
              </div>
              <div class="opportunity-strip__stats">
                <div class="opportunity-stat opportunity-stat--blue">
                  <span class="opportunity-stat__icon"><Promotion /></span>
                  <div>
                    <strong>{{ opportunityStats.jobs }}</strong>
                    <small>已收录岗位</small>
                  </div>
                </div>
                <el-tooltip
                  :content="opportunityIndustryTooltip"
                  placement="bottom"
                >
                <div class="opportunity-stat opportunity-stat--green opportunity-stat--industries">
                  <span class="opportunity-stat__icon"><DataLine /></span>
                  <div>
                    <strong>{{ opportunityStats.industries }}</strong>
                    <small>覆盖行业</small>
                  </div>
                </div>
                </el-tooltip>
                <div class="opportunity-stat opportunity-stat--mint">
                  <span class="opportunity-stat__icon"><TrendCharts /></span>
                  <div>
                    <strong>{{ opportunityStats.growth >= 0 ? "+" : "" }}{{ opportunityStats.growth }}%</strong>
                    <small>平均需求增长</small>
                  </div>
                </div>
              </div>
            </section>

            <!-- 招聘机会雷达 -->
            <div class="trend-chart-wrap reveal-item" style="--i: 1">
              <div class="ent-card trend-chart-card">
                <header class="section__head section__head--card">
                  <div>
                    <h2 class="section__title section__title--sm">
                      <el-icon color="#0e8297"><TrendCharts /></el-icon>
                      岗位能力机会雷达
                    </h2>
                    <p class="section__sub section__sub--sm">
                      综合增长、技能门槛、供给稀缺与证据可信度，识别值得优先定义标准的岗位
                    </p>
                  </div>
                  <div class="opportunity-radar__tools">
                    <el-select
                      v-model="opportunityIndustry"
                      clearable
                      placeholder="全部行业"
                      size="small"
                      class="opportunity-radar__industry"
                    >
                      <el-option
                        v-for="industry in opportunityIndustries"
                        :key="industry"
                        :label="industry"
                        :value="industry"
                      />
                    </el-select>
                    <span class="opportunity-radar__estimate">动态估算 · 辅助岗位决策</span>
                  </div>
                </header>
                <div v-if="opportunityRadarJobs.length" class="opportunity-radar">
                  <section class="opportunity-map" aria-label="新兴岗位招聘机会气泡图">
                    <div class="opportunity-map__legend">
                      <span v-for="item in opportunityQuadrantMeta" :key="item.key" :class="`is-${item.key}`">
                        <i></i>{{ item.title }}
                      </span>
                      <small>气泡大小表示市场招聘竞争度</small>
                    </div>
                    <div ref="opportunityMapRef" class="opportunity-map__chart"></div>
                    <p class="opportunity-map__caption">
                      分区阈值按当前筛选岗位的中位数动态计算，点击气泡查看岗位详情。
                    </p>
                  </section>

                  <aside v-if="selectedOpportunity" class="opportunity-focus">
                    <div class="opportunity-focus__head">
                      <span :class="`is-${selectedOpportunity._quadrant}`">
                        {{ selectedOpportunity._quadrantLabel }}
                      </span>
                      <small>机会指数 {{ selectedOpportunity._score }}</small>
                    </div>
                    <h3>{{ selectedOpportunity.name }}</h3>
                    <p>{{ selectedOpportunity.scenario || "岗位画像正在持续补充" }}</p>

                    <div class="opportunity-focus__radar-head">
                      <strong>五维招聘画像</strong>
                      <span>分值越高代表特征越突出</span>
                    </div>
                    <div ref="opportunityProfileRef" class="opportunity-focus__radar" aria-label="岗位五维雷达图"></div>

                    <div class="opportunity-focus__metrics">
                      <div><strong>+{{ selectedOpportunity._growth }}%</strong><span>需求增长</span></div>
                      <div><strong>{{ selectedOpportunity._scarcity }}</strong><span>稀缺度估算</span></div>
                      <div><strong>{{ selectedOpportunity.confidence || "--" }}%</strong><span>数据可信度</span></div>
                    </div>

                    <div class="opportunity-focus__facts">
                      <div><span>薪资参考</span><strong>{{ opportunitySalary(selectedOpportunity) }}</strong></div>
                      <div><span>核心技能</span><strong>{{ selectedOpportunity._skills.join(" · ") || "待补充" }}</strong></div>
                    </div>

                    <div class="opportunity-focus__note">
                      稀缺度依据技能数量、需求增速、招聘竞争和数据可信度综合估算。
                    </div>

                    <div class="opportunity-focus__actions">
                      <el-button @click="viewJob(selectedOpportunity)">查看岗位画像</el-button>
                      <el-button type="primary" @click="adoptFromOpportunity(selectedOpportunity)">
                        <el-icon><Plus /></el-icon>
                        创建岗位草稿
                      </el-button>
                    </div>
                  </aside>
                </div>
                <el-empty v-else description="暂无可分析的新兴岗位" />
              </div>
            </div>

            <!-- 市场监测与平台收录的新兴岗位 -->
            <section class="approved-emerging reveal-item" style="--i: 2">
              <header class="approved-emerging__head">
                <div>
                  <h2 class="section__title section__title--sm">
                    <el-icon color="#13c2c2"><Promotion /></el-icon>
                    岗位—能力图谱库
                  </h2>
                  <p class="section__sub section__sub--sm">
                    把市场收录与管理端发布的岗位沉淀为可追踪的岗位画像
                  </p>
                </div>
                <button
                  class="approved-emerging__link"
                  type="button"
                  @click="openEmergingTab"
                >
                  查看全部
                  <el-icon><ArrowRight /></el-icon>
                </button>
              </header>
              <div v-if="approvedEmerging.length" class="approved-job-grid">
                <article
                  v-for="(job, idx) in visibleApprovedEmerging"
                  :key="job.id"
                  class="approved-job-card"
                  :class="`approved-job-card--${idx % 4}`"
                  @click="viewJob(job)"
                >
                  <div class="approved-job-card__visual">
                    <h3>{{ job.name }}</h3>
                    <span class="approved-job-card__trend"
                      ><el-icon><TopRight /></el-icon> +{{
                        job.heatGrowth
                      }}%</span
                    >
                  </div>
                  <div class="approved-job-card__body">
                    <p class="approved-job-card__description">{{ job.scenario }}</p>
                    <p class="approved-job-card__publisher">
                      {{ job.company || job.source || "平台认证企业" }}
                      <span>·</span>
                      {{ job.location || "全国" }}
                    </p>
                    <div class="approved-job-card__foot">
                      <span class="approved-job-card__salary">{{
                        job.salary || `${job.confidence}% 可信度`
                      }}</span>
                      <span class="approved-job-card__status">
                        <el-icon><CircleCheck /></el-icon>
                        {{ job.adminPublished ? "管理端发布" : "市场收录" }}
                      </span>
                    </div>
                  </div>
                </article>
              </div>
              <div
                v-if="approvedEmerging.length"
                class="approved-emerging__pagination"
              >
                <el-pagination
                  v-model:current-page="approvedJobsPage"
                  v-model:page-size="approvedJobsPageSize"
                  :total="approvedEmerging.length"
                  :page-sizes="[8, 16, 24, 32]"
                  :layout="
                    isMobile
                      ? 'prev, pager, next'
                      : 'total, sizes, prev, pager, next, jumper'
                  "
                  :pager-count="5"
                  background
                />
              </div>
              <el-empty
                v-if="!approvedEmerging.length"
                class="approved-emerging__empty"
                description="暂无已收录的新兴岗位"
              />
            </section>

            <div class="ins-grid reveal-item" style="--i: 3">
              <!-- 左侧：信息流 -->
              <section class="ent-card ins-flow">
                <header class="ins-flow__head">
                  <div>
                    <h3 class="ins-flow__title">
                      <span
                        class="ins-flow__title-dot ins-flow__title-dot--left"
                      ></span>
                      趋势资讯与能力洞察
                    </h3>
                    <p class="ins-flow__sub">
                      行业变化背后的岗位迁移与能力升级提示
                    </p>
                  </div>
                  <div class="ins-filter">
                    <el-radio-group v-model="industryFilter" size="default">
                      <el-radio-button value="">全部</el-radio-button>
                      <el-radio-button
                        v-for="ind in trendIndustries"
                        :key="ind"
                        :value="ind"
                        >{{ ind }}</el-radio-button
                      >
                    </el-radio-group>
                  </div>
                </header>
                <div class="ins-flow__body">
                  <article
                    v-for="(n, idx) in filteredNews"
                    :key="n.id"
                    class="news-card reveal-item"
                    :class="{ 'news-card--link': getNewsUrl(n) }"
                    :style="{ '--i': idx }"
                    :tabindex="getNewsUrl(n) ? 0 : undefined"
                    :role="getNewsUrl(n) ? 'link' : undefined"
                    @click="openNewsLink(n)"
                    @keydown.enter="openNewsLink(n)"
                  >
                    <div class="news-card__head">
                      <h3 class="news-card__title">{{ n.title }}</h3>
                      <span class="ent-tag ent-tag--primary">{{
                        n.industry
                      }}</span>
                    </div>
                    <p class="news-card__summary">{{ n.summary }}</p>
                    <div class="news-card__facts">
                      <div class="news-fact">
                        <span class="news-fact__label">业务关联</span>
                        <span class="news-fact__value">{{
                          n.businessLink
                        }}</span>
                      </div>
                      <div class="news-fact">
                        <span class="news-fact__label">效率提升</span>
                        <span class="news-fact__value">{{ n.efficiency }}</span>
                      </div>
                    </div>
                    <div
                      v-if="getRelatedJobs(n).length"
                      class="news-card__related"
                    >
                      <span class="news-card__related-label">{{ relatedJobsLabel }}</span>
                      <div class="news-card__related-actions">
                        <el-button
                          v-for="job in getRelatedJobs(n)"
                          :key="job"
                          size="small"
                          type="primary"
                          plain
                          @click.stop="viewJob(job)"
                          @keydown.enter.stop
                        >
                          {{ job }}
                          <el-icon><ArrowRight /></el-icon>
                        </el-button>
                      </div>
                    </div>
                    <div
                      v-if="n.newSkills && n.newSkills.length"
                      class="news-card__skills"
                    >
                      <label class="news-card__skills-label">新增能力：</label>
                      <div class="news-card__skills-wrap">
                        <span
                          v-for="s in n.newSkills"
                          :key="s"
                          class="ent-tag ent-tag--accent"
                          >{{ s }}</span
                        >
                      </div>
                    </div>
                    <div class="news-card__foot">
                      <span class="news-card__src">
                        <el-icon><Link /></el-icon> {{ n.source }} ·
                        {{ n.publishedAt }}
                      </span>
                      <div class="news-card__jobs">
                        <el-button
                          v-for="job in n.relatedJobs"
                          :key="job"
                          size="small"
                          type="primary"
                          plain
                          @click.stop="viewJob(job)"
                          @keydown.enter.stop
                        >
                          {{ job }}
                          <el-icon><ArrowRight /></el-icon>
                        </el-button>
                      </div>
                    </div>
                  </article>
                  <el-empty
                    v-if="!filteredNews.length"
                    description="当前行业暂无资讯"
                  />
                </div>
              </section>

              <!-- 右侧：技能需求变化 -->
              <aside class="ent-card ins-side">
                <header class="ins-side__head">
                  <h3 class="ins-side__title">
                    <span class="ins-side__title-dot"></span>
                    技能需求变化
                  </h3>
                  <p class="ins-side__sub">人才市场高频技能词云</p>
                </header>
                <div class="ins-side__body">
                  <div class="skill-cloud" aria-label="人才市场技能需求词云">
                    <div class="skill-cloud__content">
                      <div
                        v-for="(row, rowIndex) in skillCloudRows"
                        :key="rowIndex"
                        class="skill-cloud__row"
                      >
                        <span
                          v-for="skill in row"
                          :key="skill.name"
                          class="skill-cloud__word"
                          :class="[
                            skill.change < 0 ? 'is-falling' : 'is-rising',
                            `skill-cloud__word--${skill.index % 4}`,
                          ]"
                          :style="{
                            '--cloud-size': `${skill.size}px`,
                            '--cloud-delay': `${skill.index * 55}ms`,
                          }"
                        >
                          {{ skill.name }}
                          <small>{{ skill.change > 0 ? '+' : '' }}{{ skill.change }}%</small>
                        </span>
                      </div>
                    </div>
                    <div class="skill-cloud__legend">
                      <span><i class="is-rising"></i>需求上升</span>
                      <span><i class="is-falling"></i>需求下降</span>
                    </div>
                  </div>
                </div>
              </aside>
            </div>
          </section>
        </template>
      </el-tab-pane>

      <!-- ============ 新兴岗位（主从布局） ============ -->
      <el-tab-pane name="emerging">
        <template #label>
          <span class="ins-tab-label">
            <el-icon><Promotion /></el-icon>
            新兴岗位
          </span>
        </template>
        <el-skeleton v-if="emergingLoading" :rows="6" animated />
        <div v-else class="emerging-wrap reveal">
          <div class="emerging-backbar reveal-item" style="--i: 0">
            <button type="button" class="emerging-back" @click="backToTrendOverview">
              <el-icon><ArrowLeft /></el-icon>
              返回新兴岗位总览
            </button>
          </div>
          <section class="emerging-hero reveal-item" style="--i: 0">
            <div class="emerging-hero__glows" aria-hidden="true">
              <span class="emerging-hero__glow emerging-hero__glow--a"></span>
              <span class="emerging-hero__glow emerging-hero__glow--b"></span>
            </div>
            <div class="emerging-hero__inner">
              <span class="emerging-hero__eyebrow">
                <el-icon><TrendCharts /></el-icon> AI 识别 · 岗位能力机会
              </span>
              <h1 class="emerging-hero__title">岗位—能力图谱</h1>
              <p class="emerging-hero__sub">
                从岗位证据到能力节点，持续追踪技术变革下的岗位演化
              </p>

              <!-- 顶部：搜索 + 行业筛选 + 结果数量 -->
              <div class="emerging-toolbar">
                <el-input
                  v-model="emergingKeyword"
                  placeholder="搜索岗位 / 技术 / 行业 / 应用场景"
                  clearable
                  class="emerging-toolbar__search"
                  size="default"
                >
                  <template #prefix
                    ><el-icon><Search /></el-icon
                  ></template>
                </el-input>
                <el-select
                  v-model="emergingIndustry"
                  placeholder="全部行业"
                  clearable
                  class="emerging-toolbar__industry"
                  size="default"
                >
                  <el-option
                    v-for="ind in emergingIndustries"
                    :key="ind"
                    :label="ind"
                    :value="ind"
                  />
                </el-select>
                <el-select
                  v-model="emergingSort"
                  class="emerging-toolbar__sort"
                  size="default"
                  aria-label="岗位排序"
                >
                  <el-option label="综合推荐" value="recommend" />
                  <el-option label="需求增长" value="growth" />
                  <el-option label="可信度" value="confidence" />
                  <el-option label="最近发布" value="recent" />
                </el-select>
                <el-button
                  size="default"
                  class="emerging-toolbar__prefs"
                  @click="
                    router.push('/enterprise/settings/profile?tab=discovery')
                  "
                >
                  <el-icon><Setting /></el-icon>
                  发现偏好
                </el-button>
                <button
                  v-if="emergingKeyword || emergingIndustry"
                  type="button"
                  class="emerging-toolbar__reset"
                  @click="resetEmergingFilters"
                >
                  清除筛选
                </button>
              </div>
              <div class="emerging-hero__stat">
                为企业发现
                <em>{{ filteredEmerging.length }}</em> 个值得关注的岗位能力机会
              </div>
            </div>
          </section>

          <div class="emerging-layout reveal-item" style="--i: 1">
            <!-- 左侧：岗位列表 -->
            <section class="ent-card emerging-list">
              <header class="emerging-list__head">
                <h3 class="emerging-list__title">
                  <span class="emerging-list__title-dot"></span>
                  岗位能力机会列表
                </h3>
                <p class="emerging-list__count">
                  共 {{ filteredEmerging.length }} 个岗位 · 点击查看详情
                </p>
              </header>
              <div ref="emergingListBodyRef" class="emerging-list__body">
                <div class="ejob-items">
                  <div
                    v-for="(job, idx) in filteredEmerging"
                    :key="job.id"
                    :data-job-id="String(job.id)"
                    class="ejob-item"
                    :class="{
                      active:
                        !isMobile && currentJob && currentJob.id === job.id,
                    }"
                    :style="{ '--i': idx }"
                    @click="selectJob(job)"
                  >
                    <div class="ejob-item__top">
                      <strong class="ejob-item__name">{{ job.name }}</strong>
                      <span class="ejob-heat">
                        <el-icon><TopRight /></el-icon> +{{ job.heatGrowth }}%
                      </span>
                    </div>
                    <div class="ejob-item__techs">
                      <span
                        v-for="t in visibleJobSkills(job)"
                        :key="`${job.id}-${t}`"
                        class="ent-tag"
                        >{{ t }}</span
                      >
                    </div>
                  </div>
                  <el-empty
                    v-if="!filteredEmerging.length"
                    description="未找到匹配的岗位能力机会"
                  >
                    <el-button type="primary" plain @click="resetEmergingFilters">
                      清除筛选
                    </el-button>
                  </el-empty>
                </div>
              </div>
            </section>

            <!-- 右侧：岗位详情（桌面端） -->
            <section v-if="!isMobile" class="ent-card emerging-detail">
              <el-empty
                v-if="!currentJob"
                description="请选择左侧岗位查看图谱与证据"
              />
              <div v-else v-loading="detailLoading" class="emerging-detail__body">
                <EmergingDetail
                  ref="detailRef"
                  :job="currentJob"
                  @adopt="adopt"
                />
              </div>
            </section>
          </div>

          <!-- 移动端：抽屉展示详情 -->
          <el-drawer
            v-model="drawerOpen"
            direction="btt"
            size="88%"
            :with-header="false"
            class="emerging-drawer"
          >
            <div v-loading="detailLoading" class="emerging-drawer__body">
              <EmergingDetail
                v-if="currentJob"
                ref="drawerDetailRef"
                :job="currentJob"
                @adopt="adopt"
              />
            </div>
          </el-drawer>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount,
  nextTick,
  watch,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";
import {
  TrendCharts,
  Link,
  ArrowRight,
  ArrowLeft,
  CircleCheck,
  Search,
  Setting,
  TopRight,
  DataLine,
  Promotion,
  Plus,
} from "@element-plus/icons-vue";
import {
  getTrendInsights,
  getEmergingJobs,
  getEmergingJobDetail,
  getSkillWordCloud,
} from "@/api/enterprise/insights";
import { saveJobDraft } from "@/api/enterprise/jobs";
import { getManagementSettings } from "@/api/enterprise/settings";
import EmergingDetail from "./EmergingDetail.vue";

const route = useRoute();
const router = useRouter();

const activeTab = ref(route.query.tab === "emerging" ? "emerging" : "trends");
const trendLoading = ref(false);
const emergingLoading = ref(false);
const detailLoading = ref(false);
const trendLoaded = ref(false);
const emergingLoaded = ref(false);
const trend = ref(null);
const emerging = ref([]);
const managementSettings = ref(null);
const industryFilter = ref("");
const rangeDays = ref(30);
const approvedJobsPage = ref(1);
const approvedJobsPageSize = ref(8);
const opportunityIndustry = ref("");
const selectedOpportunityId = ref("");
const relatedJobsLabel = "\u5173\u8054\u5c97\u4f4d";

const demandChartRef = ref(null);
const opportunityMapRef = ref(null);
const opportunityProfileRef = ref(null);
let demandChart = null;
let opportunityMapChart = null;
let opportunityProfileChart = null;
let opportunityRenderVersion = 0;
let opportunityResizeObserver = null;

// 新兴岗位主从状态
const emergingKeyword = ref("");
const emergingIndustry = ref("");
const emergingSort = ref("recommend");
const currentJob = ref(null);
const detailRef = ref(null);
const drawerDetailRef = ref(null);
const emergingListBodyRef = ref(null);

// 移动端判定 + 抽屉
const isMobile = ref(false);
const drawerOpen = ref(false);
const checkMobile = () => {
  isMobile.value = window.innerWidth <= 768;
};

// 滚动淡入动画（同 Dashboard 风格）
let revealObserver = null;
const setupReveal = () => {
  const els = document.querySelectorAll(".reveal");
  const reduce =
    window.matchMedia &&
    window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (reduce || !("IntersectionObserver" in window)) {
    els.forEach((el) => el.classList.add("in-view"));
    return;
  }
  revealObserver = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add("in-view");
          revealObserver.unobserve(entry.target);
        }
      });
    },
    { threshold: 0.08 },
  );
  els.forEach((el) => revealObserver.observe(el));
};

const trendIndustries = computed(() =>
  trend.value && trend.value.newsFlow
    ? [...new Set(trend.value.newsFlow.map((n) => n.industry))]
    : [],
);
const filteredNews = computed(() => {
  if (!trend.value || !trend.value.newsFlow) return [];
  const news = industryFilter.value
    ? trend.value.newsFlow.filter(
        (n) => n.industry === industryFilter.value,
      )
    : trend.value.newsFlow;
  return [...news].sort(
    (a, b) => Number(b.publishedTimestamp || 0) - Number(a.publishedTimestamp || 0),
  );
});

const getNewsUrl = (news) => {
  const raw = String(news?.url || news?.sourceUrl || "").trim();
  if (!raw) return "";
  if (/^https?:\/\//i.test(raw)) return raw;
  if (raw.startsWith("//")) return `${window.location?.protocol || "https:"}${raw}`;
  if (/^www\./i.test(raw)) return `https://${raw}`;
  return "";
};

const openNewsLink = (news) => {
  const url = getNewsUrl(news);
  if (!url) return;
  window.open(url, "_blank", "noopener,noreferrer");
};

const emergingIndustries = computed(() => [
  ...new Set(approvedEmerging.value.map((j) => j.industry).filter(Boolean)),
]);

const approvedEmerging = computed(() => {
  const approvedStatuses = ["published", "approved", "online", "active"];
  const excludedKeywords = (managementSettings.value?.discovery?.excludedKeywords || [])
    .map((item) => String(item).trim().toLowerCase())
    .filter(Boolean);
  return emerging.value.filter((job) => {
    // mock 岗位默认按已发布处理，管理端状态同步后以最新状态为准
    const status = job.status || "published";
    if (!(
      (job.sourceType || "emerging") === "emerging" &&
      approvedStatuses.includes(status)
    )) return false;
    if (!excludedKeywords.length) return true;
    const searchable = [
      job.name,
      job.industry,
      job.scenario,
      ...(job.techs || []),
      ...(job.requiredSkills || []),
    ].filter(Boolean).join(" ").toLowerCase();
    return !excludedKeywords.some((keyword) => searchable.includes(keyword));
  });
});

const opportunityStats = computed(() => {
  const jobs = approvedEmerging.value;
  const industries = new Set(jobs.map((job) => job.industry).filter(Boolean)).size;
  const totalGrowth = jobs.reduce(
    (sum, job) => sum + (Number(job.heatGrowth) || 0),
    0,
  );
  return {
    jobs: jobs.length,
    industries,
    growth: jobs.length ? Math.round(totalGrowth / jobs.length) : 0,
  };
});
const opportunityIndustryTooltip = computed(() => {
  const industries = [...new Set(
    approvedEmerging.value.map((job) => job.industry).filter(Boolean),
  )].sort();
  return industries.length
    ? "\u8986\u76d6\u884c\u4e1a\uff1a" + industries.join("\u3001")
    : "\u6682\u65e0\u884c\u4e1a\u6570\u636e";
});

const relatedIndustryGroups = {
  "\u673a\u5668\u4eba": ["\u667a\u80fd\u5236\u9020"],
  "\u82af\u7247\u534a\u5bfc\u4f53": ["\u667a\u80fd\u5236\u9020"],
};

function getRelatedJobs(news) {
  const directJobs = [...new Set(
    (Array.isArray(news.relatedJobs) ? news.relatedJobs : []).filter(Boolean),
  )];
  if (directJobs.length) return directJobs;

  const matchedIndustries = new Set([
    news.industry,
    ...(relatedIndustryGroups[news.industry] || []),
  ]);
  return approvedEmerging.value
    .filter((job) => matchedIndustries.has(job.industry))
    .slice(0, 3)
    .map((job) => job.name);
}

const skillCloudData = ref([]);

const skillCloudItems = computed(() => {
  const skills = skillCloudData.value.length ? skillCloudData.value : (trend.value?.skillChanges || []);
  const maxChange = Math.max(...skills.map((skill) => Math.abs(skill.change)), 1);
  return skills
    .slice()
    .sort((a, b) => Math.abs(b.change) - Math.abs(a.change))
    .map((skill, index) => ({
      ...skill,
      index,
      size: skill.value || Math.round(14 + (Math.abs(skill.change) / maxChange) * 16),
    }));
});

const skillCloudRows = computed(() => {
  const items = skillCloudItems.value;
  const rowSizes = [1, 2, 2, 3];
  const rows = [];
  let offset = 0;
  rowSizes.forEach((size) => {
    if (offset < items.length) rows.push(items.slice(offset, offset + size));
    offset += size;
  });
  while (offset < items.length) {
    rows.push(items.slice(offset, offset + 3));
    offset += 3;
  }
  return rows;
});

const visibleApprovedEmerging = computed(() => {
  const start = (approvedJobsPage.value - 1) * approvedJobsPageSize.value;
  return approvedEmerging.value.slice(start, start + approvedJobsPageSize.value);
});

const opportunityQuadrantMeta = [
  { key: "cautious", title: "谨慎投入", action: "增长偏缓 · 人才较稀缺" },
  { key: "reserve", title: "提前储备", action: "增长较快 · 人才较稀缺" },
  { key: "observe", title: "按需关注", action: "增长偏缓 · 人才供给较稳" },
  { key: "priority", title: "优先招聘", action: "增长较快 · 招聘可行性高" },
];

const opportunitySkills = (job) =>
  [...new Set([
    ...(job?.techs || []),
    ...(job?.requiredSkills || []),
    ...(job?.preferredSkills || []),
  ].filter(Boolean))].slice(0, 5);

const visibleJobSkills = (job) =>
  [...new Set([
    ...(Array.isArray(job?.techs) ? job.techs : []),
    ...(Array.isArray(job?.requiredSkills) ? job.requiredSkills : []),
    ...(Array.isArray(job?.tags) ? job.tags : []),
  ].map((item) => String(item || "").trim()).filter(Boolean))].slice(0, 5);

const medianValue = (values) => {
  const sorted = values.slice().sort((a, b) => a - b);
  if (!sorted.length) return 0;
  const middle = Math.floor(sorted.length / 2);
  return sorted.length % 2
    ? sorted[middle]
    : (sorted[middle - 1] + sorted[middle]) / 2;
};

const opportunityIndustries = computed(() =>
  [...new Set(approvedEmerging.value.map((job) => job.industry).filter(Boolean))].sort(),
);

const salaryAttractiveness = (job) => {
  const salaryText = String(
    job?.salary || job?.salaryRange || job?.payRange || "",
  ).replace(/,/g, "");
  const values = (salaryText.match(/\d+(?:\.\d+)?/g) || [])
    .slice(0, 2)
    .map(Number)
    .filter(Number.isFinite);
  if (!values.length) return 50;
  const average = values.reduce((sum, value) => sum + value, 0) / values.length;
  const monthlySalary = /k/i.test(salaryText)
    ? average * 1000
    : average < 1000
      ? average * 21.75
      : average;
  return Math.round(Math.min(96, Math.max(25, 25 + ((monthlySalary - 6000) / 44000) * 70)));
};

const opportunityRadarJobs = computed(() => {
  const sourceJobs = opportunityIndustry.value
    ? approvedEmerging.value.filter((job) => job.industry === opportunityIndustry.value)
    : approvedEmerging.value;
  const analyzed = sourceJobs.map((job) => {
    const growth = Math.max(0, Math.round(Number(job.heatGrowth) || 0));
    const growthIndex = Math.min(100, growth);
    const confidence = Math.min(100, Math.max(0, Number(job.confidence) || 0));
    const skills = opportunitySkills(job);
    const recruitingCompanies = Math.max(1, Number(job.recruitingCompanies?.count) || 1);
    const scarcity = Math.min(96, Math.max(25, Math.round(
      24 +
      skills.length * 7 +
      growthIndex * 0.35 +
      Math.min(12, recruitingCompanies * 3) -
      confidence * 0.08,
    )));
    const score = Math.round(growthIndex * 0.55 + scarcity * 0.45);
    return {
      ...job,
      _growth: growth,
      _growthIndex: growthIndex,
      _scarcity: scarcity,
      _score: score,
      _skills: skills,
      _competition: Math.min(100, Math.round(32 + recruitingCompanies * 9 + growthIndex * 0.32)),
      _salaryScore: salaryAttractiveness(job),
      _skillThreshold: Math.min(96, 35 + skills.length * 12),
    };
  });

  const sample = analyzed
    .sort((a, b) => b._score - a._score || b._growth - a._growth)
    .slice(0, 20);
  const growthThreshold = medianValue(sample.map((job) => job._growthIndex));
  const scarcityThreshold = medianValue(sample.map((job) => job._scarcity));
  const growthValues = sample.map((job) => job._growthIndex);
  const scarcityValues = sample.map((job) => job._scarcity);
  const normalizePosition = (value, values) => {
    const min = Math.min(...values);
    const max = Math.max(...values);
    if (!Number.isFinite(min) || !Number.isFinite(max) || min === max) return 50;
    return Math.round(((value - min) / (max - min)) * 100);
  };

  return sample.map((job) => {
    const highGrowth = job._growthIndex >= growthThreshold;
    const highScarcity = job._scarcity >= scarcityThreshold;
    const quadrant = highGrowth
      ? (highScarcity ? "reserve" : "priority")
      : (highScarcity ? "cautious" : "observe");
    const quadrantLabel = opportunityQuadrantMeta.find((item) => item.key === quadrant)?.title || "按需关注";
    return {
      ...job,
      _growthPosition: normalizePosition(job._growthIndex, growthValues),
      _scarcityPosition: normalizePosition(job._scarcity, scarcityValues),
      _quadrant: quadrant,
      _quadrantLabel: quadrantLabel,
    };
  });
});

const selectedOpportunity = computed(() =>
  opportunityRadarJobs.value.find((job) => String(job.id) === selectedOpportunityId.value) ||
  opportunityRadarJobs.value.find((job) => job._quadrant === "priority") ||
  opportunityRadarJobs.value[0] ||
  null,
);

const selectOpportunity = (job) => {
  selectedOpportunityId.value = String(job?.id || "");
};

const opportunitySalary = (job) =>
  job?.salary || job?.salaryRange || job?.payRange || "薪资待确认";

// 新兴岗位搜索：匹配名称 / 行业 / 技术 / 应用场景 + 行业筛选
const filteredEmerging = computed(() => {
  const kw = emergingKeyword.value.trim().toLowerCase();
  const jobs = approvedEmerging.value.filter((j) => {
    if (emergingIndustry.value && j.industry !== emergingIndustry.value) return false;
    if (!kw) return true;
    return [
      j.name,
      j.industry,
      j.scenario,
      ...(j.techs || []),
      ...(j.scenarios || []),
      ...(j.requiredSkills || []),
    ]
      .filter(Boolean)
      .join(" ")
      .toLowerCase()
      .includes(kw);
  });

  return jobs.slice().sort((a, b) => {
    if (emergingSort.value === "growth") {
      return (Number(b.heatGrowth) || 0) - (Number(a.heatGrowth) || 0);
    }
    if (emergingSort.value === "confidence") {
      return (Number(b.confidence) || 0) - (Number(a.confidence) || 0);
    }
    if (emergingSort.value === "recent") {
      return new Date(b.updatedAt || 0).getTime() - new Date(a.updatedAt || 0).getTime();
    }
    return (
      Number(Boolean(b.adminPublished)) - Number(Boolean(a.adminPublished)) ||
      (Number(b.heatGrowth) || 0) - (Number(a.heatGrowth) || 0) ||
      (Number(b.confidence) || 0) - (Number(a.confidence) || 0)
    );
  });
});

const resetEmergingFilters = () => {
  emergingKeyword.value = "";
  emergingIndustry.value = "";
};

const emptyTrend = () => ({
  weeklySummary: "暂无趋势资讯数据，请先完成新闻爬取。",
  updatedAt: new Date().toISOString().slice(0, 16).replace("T", " "),
  demandTrend: { dates: [], series: [] },
  headline: { title: "趋势资讯与业务洞察", summary: "资讯收录后将同步展示于此。", industries: [], relatedJobs: [] },
  newsFlow: [],
  skillChanges: [],
});

const defaultEnterpriseSettings = () => ({
  discovery: {},
  recruitment: {
    defaultDepartment: "",
    defaultCity: "",
    defaultSalary: "",
    defaultLevel: "P2",
    defaultHeadcount: 1,
    defaultEducation: "本科",
  },
});

let detailRequestVersion = 0;
const loadJobDetail = async (job) => {
  if (!job || job.__detailLoaded || job.jobDescription) return;
  const requestVersion = ++detailRequestVersion;
  const requestedId = String(job.id);
  detailLoading.value = true;
  try {
    const detail = await getEmergingJobDetail(job.sourceId || job.id);
    if (!detail || requestVersion !== detailRequestVersion) return;
    const merged = { ...job, ...detail, __detailLoaded: true };
    const index = emerging.value.findIndex((item) => String(item.id) === requestedId);
    if (index >= 0) emerging.value.splice(index, 1, merged);
    if (String(currentJob.value?.id) === requestedId) currentJob.value = merged;
  } catch (err) {
    console.warn("岗位详情加载失败，暂时展示列表摘要:", err);
  } finally {
    if (requestVersion === detailRequestVersion) detailLoading.value = false;
  }
};

const loadEmergingData = async () => {
  if (emergingLoading.value || emergingLoaded.value) return;
  emergingLoading.value = true;
  managementSettings.value ||= defaultEnterpriseSettings();
  getManagementSettings().then((settings) => {
    managementSettings.value = settings;
  }).catch((err) => {
    console.warn("管理端设置加载失败，使用默认值:", err);
  });
  try {
    // 岗位接口先完成就立即首屏渲染，不再等待非关键的本地设置。
    const jobs = await getEmergingJobs();
    emerging.value = Array.isArray(jobs) ? jobs : [];
    const routeJobId = String(route.query.job || "");
    currentJob.value =
      emerging.value.find((item) => String(item.id) === routeJobId) ||
      emerging.value.find((item) => String(item.id) === String(currentJob.value?.id)) ||
      emerging.value[0] ||
      null;
    emergingLoaded.value = true;
    void loadJobDetail(currentJob.value);
  } catch (err) {
    console.warn("新兴岗位加载失败:", err);
    emerging.value = [];
    emergingLoaded.value = true;
  } finally {
    emergingLoading.value = false;
  }
  await nextTick();
  setupReveal();
  if (activeTab.value === "trends") scheduleOpportunityCharts();
};

const loadTrendData = async () => {
  if (trendLoading.value || trendLoaded.value) return;
  trendLoading.value = true;
  try {
    const data = await getTrendInsights();
    trend.value = data && typeof data === "object" ? data : emptyTrend();
    trendLoaded.value = true;
  } catch (err) {
    console.warn("趋势洞察加载失败:", err);
    trend.value = emptyTrend();
    trendLoaded.value = true;
  } finally {
    trendLoading.value = false;
  }
  getSkillWordCloud().then((res) => {
    skillCloudData.value = (res.data || res) || [];
  }).catch(() => {});
  await nextTick();
  setupReveal();
  if (activeTab.value === "trends") {
    renderDemandChart();
    scheduleOpportunityCharts();
  }
};

const loadInitialData = () => {
  if (activeTab.value === "emerging") {
    void loadEmergingData();
    return;
  }
  // 趋势页会展示岗位概览，两类数据并发加载但互不阻塞。
  void loadTrendData();
  void loadEmergingData();
};

// 岗位需求趋势折线图（7/30 天）
const renderDemandChart = () => {
  if (!demandChartRef.value || !trend.value || !trend.value.demandTrend) return;
  if (demandChart) demandChart.dispose();
  demandChart = echarts.init(demandChartRef.value);
  const { dates, series } = trend.value.demandTrend;
  const sliceFrom = rangeDays.value === 7 ? dates.length - 7 : 0;
  demandChart.setOption({
    tooltip: { trigger: "axis" },
    legend: { data: series.map((s) => s.name), top: 0 },
    grid: { top: 36, bottom: 24, left: 44, right: 20 },
    xAxis: {
      type: "category",
      boundaryGap: false,
      data: dates.slice(sliceFrom),
    },
    yAxis: { type: "value", name: "需求指数" },
    series: series.map((s) => ({
      name: s.name,
      type: "line",
      smooth: true,
      symbol: "none",
      data: s.values.slice(sliceFrom),
      lineStyle: { color: s.color, width: 2 },
      itemStyle: { color: s.color },
      areaStyle: { color: echarts.color.modifyAlpha(s.color, 0.08) },
    })),
  });
};

const opportunityColorMap = {
  priority: "#18a78f",
  reserve: "#e2a43b",
  observe: "#6b8fa2",
  cautious: "#d77c67",
};

const renderOpportunityMap = () => {
  const container = opportunityMapRef.value;
  const jobs = opportunityRadarJobs.value;
  if (!container || !jobs.length) {
    opportunityMapChart?.dispose();
    opportunityMapChart = null;
    return;
  }
  if (container.clientWidth < 20 || container.clientHeight < 20) return;
  if (opportunityMapChart) opportunityMapChart.dispose();
  opportunityMapChart = echarts.init(container);
  const growthThreshold = medianValue(jobs.map((job) => job._growthPosition));
  const scarcityThreshold = medianValue(jobs.map((job) => job._scarcityPosition));
  const axisStyle = { color: "#718991", fontSize: 10 };
  const splitLine = { lineStyle: { color: "#e4edef", type: "dashed" } };
  const areas = [
    [
      { name: "重点评估", xAxis: 0, yAxis: scarcityThreshold, itemStyle: { color: "rgba(215, 124, 103, .075)" } },
      { xAxis: growthThreshold, yAxis: 100 },
    ],
    [
      { name: "提前储备", xAxis: growthThreshold, yAxis: scarcityThreshold, itemStyle: { color: "rgba(226, 164, 59, .08)" } },
      { xAxis: 100, yAxis: 100 },
    ],
    [
      { name: "持续观察", xAxis: 0, yAxis: 20, itemStyle: { color: "rgba(107, 143, 162, .065)" } },
      { xAxis: growthThreshold, yAxis: scarcityThreshold },
    ],
    [
      { name: "优先招聘", xAxis: growthThreshold, yAxis: 20, itemStyle: { color: "rgba(24, 167, 143, .08)" } },
      { xAxis: 100, yAxis: scarcityThreshold },
    ],
  ];
  opportunityMapChart.setOption({
    animationDuration: 480,
    grid: { top: 36, right: 24, bottom: 52, left: 58 },
    tooltip: {
      trigger: "item",
      renderMode: "richText",
      formatter: ({ data }) => [
        data.name,
        `${data.quadrantLabel} · 机会指数 ${data.score}`,
        `需求增长 +${data.growth}%`,
        `人才稀缺度 ${data.scarcity}（估算）`,
        `招聘竞争度 ${data.competition}（估算）`,
      ].join("\n"),
    },
    xAxis: {
      type: "value",
      min: 0,
      max: 100,
      name: "岗位增长速度",
      nameLocation: "middle",
      nameGap: 34,
      nameTextStyle: { color: "#315b66", fontSize: 11, fontWeight: 700 },
      axisLabel: { ...axisStyle, formatter: "{value}" },
      axisLine: { lineStyle: { color: "#b8cbd0" } },
      splitLine,
    },
    yAxis: {
      type: "value",
      min: 20,
      max: 100,
      name: "人才稀缺度（估算）",
      nameLocation: "middle",
      nameGap: 42,
      nameTextStyle: { color: "#315b66", fontSize: 11, fontWeight: 700 },
      axisLabel: axisStyle,
      axisLine: { show: true, lineStyle: { color: "#b8cbd0" } },
      splitLine,
    },
    series: [
      {
        type: "scatter",
        data: jobs.map((job, index) => ({
          name: job.name,
          jobId: String(job.id),
          value: [job._growthPosition, job._scarcityPosition, job._competition],
          growth: job._growth,
          scarcity: job._scarcity,
          competition: job._competition,
          score: job._score,
          quadrantLabel: job._quadrantLabel,
          symbolSize: Math.min(46, Math.max(24, 20 + job._competition * 0.22)),
          itemStyle: {
            color: opportunityColorMap[job._quadrant],
            borderColor: "#ffffff",
            borderWidth: selectedOpportunity.value?.id === job.id ? 4 : 2,
            shadowBlur: selectedOpportunity.value?.id === job.id ? 16 : 7,
            shadowColor: echarts.color.modifyAlpha(opportunityColorMap[job._quadrant], 0.33),
          },
          label: {
            show: selectedOpportunity.value?.id === job.id,
            formatter: job.name.length > 11 ? `${job.name.slice(0, 11)}…` : job.name,
          },
        })),
        label: {
          position: "top",
          distance: 7,
          color: "#274b55",
          fontSize: 9,
          fontWeight: 700,
        },
        emphasis: {
          focus: "self",
          scale: 1.15,
          label: { show: true },
        },
        labelLayout: { hideOverlap: true },
        markArea: {
          silent: true,
          label: {
            show: true,
            position: "insideTopLeft",
            color: "#82969c",
            fontSize: 10,
            fontWeight: 700,
          },
          data: areas,
        },
        markLine: {
          silent: true,
          symbol: "none",
          label: { show: false },
          lineStyle: { color: "#9fb7bd", type: "dashed", width: 1 },
          data: [{ xAxis: growthThreshold }, { yAxis: scarcityThreshold }],
        },
      },
    ],
  });
  opportunityMapChart.off("click");
  opportunityMapChart.on("click", ({ data }) => {
    const job = opportunityRadarJobs.value.find((item) => String(item.id) === data?.jobId);
    if (job) selectOpportunity(job);
  });
};

const renderOpportunityProfile = () => {
  const container = opportunityProfileRef.value;
  const job = selectedOpportunity.value;
  if (!container || !job) {
    opportunityProfileChart?.dispose();
    opportunityProfileChart = null;
    return;
  }
  if (container.clientWidth < 20 || container.clientHeight < 20) return;
  if (opportunityProfileChart) opportunityProfileChart.dispose();
  opportunityProfileChart = echarts.init(container);
  const color = opportunityColorMap[job._quadrant] || "#18a78f";
  opportunityProfileChart.setOption({
    animationDuration: 420,
    tooltip: {
      trigger: "item",
      renderMode: "richText",
      formatter: () => [
        job.name,
        `需求增长 ${job._growthIndex}`,
        `人才稀缺 ${job._scarcity}（估算）`,
        `薪资吸引 ${job._salaryScore}（估算）`,
        `技能门槛 ${job._skillThreshold}（估算）`,
        `数据可信 ${Number(job.confidence) || 0}`,
      ].join("\n"),
    },
    radar: {
      center: ["50%", "51%"],
      radius: "60%",
      splitNumber: 4,
      shape: "polygon",
      indicator: [
        { name: "需求增长", max: 100 },
        { name: "人才稀缺", max: 100 },
        { name: "薪资吸引", max: 100 },
        { name: "技能门槛", max: 100 },
        { name: "数据可信", max: 100 },
      ],
      axisName: { color: "#607a82", fontSize: 9 },
      axisLine: { lineStyle: { color: "#d8e7e9" } },
      splitLine: { lineStyle: { color: "#dce8ea" } },
      splitArea: { areaStyle: { color: ["#fbfefe", "#f5faf9"] } },
    },
    series: [
      {
        type: "radar",
        symbol: "circle",
        symbolSize: 5,
        lineStyle: { color, width: 2 },
        itemStyle: { color },
        areaStyle: { color, opacity: 0.2 },
        data: [{ value: [job._growthIndex, job._scarcity, job._salaryScore, job._skillThreshold, Number(job.confidence) || 0] }],
      },
    ],
  });
};

const scheduleOpportunityCharts = (attempt = 0) => {
  const renderVersion = ++opportunityRenderVersion;
  nextTick(() => {
    window.requestAnimationFrame(() => {
      window.requestAnimationFrame(() => {
        if (renderVersion !== opportunityRenderVersion) return;

        const mapContainer = opportunityMapRef.value;
        const profileContainer = opportunityProfileRef.value;
        const hasJobs = opportunityRadarJobs.value.length > 0;
        const containersReady =
          mapContainer?.clientWidth > 20 &&
          mapContainer?.clientHeight > 20 &&
          profileContainer?.clientWidth > 20 &&
          profileContainer?.clientHeight > 20;

        if (hasJobs && !containersReady && attempt < 8) {
          window.setTimeout(() => {
            if (renderVersion === opportunityRenderVersion) {
              scheduleOpportunityCharts(attempt + 1);
            }
          }, 80);
          return;
        }

        try {
          renderOpportunityMap();
        } catch (error) {
          console.error("招聘机会地图渲染失败:", error);
        }
        try {
          renderOpportunityProfile();
        } catch (error) {
          console.error("五维招聘画像渲染失败:", error);
        }

        opportunityResizeObserver?.disconnect();
        if (typeof ResizeObserver !== "undefined") {
          opportunityResizeObserver = new ResizeObserver(() => {
            opportunityMapChart?.resize();
            opportunityProfileChart?.resize();
          });
          if (mapContainer) opportunityResizeObserver.observe(mapContainer);
          if (profileContainer) opportunityResizeObserver.observe(profileContainer);
        }

        window.requestAnimationFrame(() => {
          opportunityMapChart?.resize();
          opportunityProfileChart?.resize();
        });
      });
    });
  });
};

const replaceInsightsRoute = (name, job = null) => {
  const query = { tab: name };
  if (name === "emerging" && job?.id != null) query.job = String(job.id);
  router
    .replace({ path: "/enterprise/insights", query })
    .catch(() => {});
};

const onTabChange = (name) => {
  if (name === "emerging") void loadEmergingData();
  if (name === "trends") void loadTrendData();
  const job = name === "emerging" ? currentJob.value || filteredEmerging.value[0] : null;
  if (job && !currentJob.value) currentJob.value = job;
  replaceInsightsRoute(name, job);
  nextTick(() => {
    setupReveal();
    if (name === "trends") {
      renderDemandChart();
      scheduleOpportunityCharts();
    }
  });
};

const selectJob = (job) => {
  currentJob.value = job;
  void loadJobDetail(job);
  replaceInsightsRoute("emerging", job);
  if (isMobile.value) drawerOpen.value = true;
};

// 保持岗位原有排序，仅滚动左侧列表，让目标岗位贴到滚动区域顶部。
const scrollJobToListTop = (job) => {
  if (!job || isMobile.value) return;
  nextTick(() => {
    requestAnimationFrame(() => {
      const container = emergingListBodyRef.value;
      if (!container) return;
      const target = Array.from(
        container.querySelectorAll("[data-job-id]"),
      ).find((element) => element.dataset.jobId === String(job.id));
      if (!target) return;
      const paddingTop = Number.parseFloat(
        window.getComputedStyle(container).paddingTop,
      ) || 0;
      const top =
        container.scrollTop +
        target.getBoundingClientRect().top -
        container.getBoundingClientRect().top -
        paddingTop;
      container.scrollTo({ top, behavior: "auto" });
    });
  });
};

// 趋势信息流中点击关联岗位：切到新兴岗位并定位
const viewJob = (jobOrName) => {
  const job =
    typeof jobOrName === "object"
      ? jobOrName
      : approvedEmerging.value.find((item) => item.name === jobOrName);
  if (job) {
    activeTab.value = "emerging";
    currentJob.value = job;
    void loadJobDetail(job);
    replaceInsightsRoute("emerging", job);
    nextTick(() => {
      setupReveal();
      scrollJobToListTop(job);
    });
    if (isMobile.value) drawerOpen.value = true;
  } else {
    ElMessage.info(`「${jobOrName}」暂无新兴岗位详情`);
  }
};

const openEmergingTab = () => {
  void loadEmergingData();
  const job = currentJob.value || approvedEmerging.value[0] || null;
  activeTab.value = "emerging";
  currentJob.value = job;
  replaceInsightsRoute("emerging", job);
  nextTick(setupReveal);
};

const backToTrendOverview = () => {
  drawerOpen.value = false;
  activeTab.value = "trends";
  replaceInsightsRoute("trends");
  nextTick(() => {
    setupReveal();
    renderDemandChart();
    scheduleOpportunityCharts();
  });
};

// 采用为企业岗位：直接写入 ent_job 草稿，确保岗位发布页读取到完整内容
const adopt = async (job) => {
  try {
    const defaults = managementSettings.value?.recruitment || {};
    const result = await saveJobDraft({
      sourceType: "emerging",
      sourceId: job.id,
      name: job.name,
      intro: job.scenario,
      description: job.jobDescription || job.scenario || "",
      responsibilities: [...(job.responsibilities || [])],
      requiredSkills: [...(job.requiredSkills || [])],
      preferredSkills: [...(job.preferredSkills || [])],
      requirements: [...(job.scenarios || [])],
      department: defaults.defaultDepartment || "",
      city: defaults.defaultCity || "",
      salary: defaults.defaultSalary || "",
      level: defaults.defaultLevel || "P2",
      headcount: defaults.defaultHeadcount || 1,
      education: defaults.defaultEducation || "本科",
    });
    const draftId = result?.id;
    if (!draftId) throw new Error("missing draft id");
    ElMessage.success(`已将「${job.name}」采用为岗位草稿`);
    router.push({
      path: "/enterprise/jobs",
      query: { status: "draft", focus: draftId },
    });
  } catch (error) {
    ElMessage.error("岗位草稿保存失败，请稍后重试");
  }
};

const adoptFromOpportunity = async (job) => {
  currentJob.value = job;
  void loadJobDetail(job);
  await adopt(job);
};

const resize = () => {
  demandChart && demandChart.resize();
  opportunityMapChart && opportunityMapChart.resize();
  opportunityProfileChart && opportunityProfileChart.resize();
  detailRef.value && detailRef.value.resize();
  drawerDetailRef.value && drawerDetailRef.value.resize();
};

const onResize = () => {
  checkMobile();
  resize();
};

watch(
  () => [route.query.tab, route.query.job],
  ([tab, jobId]) => {
    const nextTab = tab === "emerging" ? "emerging" : "trends";
    if (nextTab !== activeTab.value) activeTab.value = nextTab;
    if (nextTab === "emerging" && jobId) {
      const matched = emerging.value.find((job) => String(job.id) === String(jobId));
      if (matched && String(currentJob.value?.id) !== String(matched.id)) {
        currentJob.value = matched;
        void loadJobDetail(matched);
      }
    }
    nextTick(() => {
      setupReveal();
      if (nextTab === "trends") {
        renderDemandChart();
        scheduleOpportunityCharts();
      }
    });
  },
);

watch(filteredEmerging, (jobs) => {
  if (activeTab.value !== "emerging") return;
  const stillVisible = jobs.some(
    (job) => String(job.id) === String(currentJob.value?.id),
  );
  if (!stillVisible) {
    currentJob.value = jobs[0] || null;
    void loadJobDetail(currentJob.value);
    replaceInsightsRoute("emerging", currentJob.value);
  }
});

watch(
  opportunityRadarJobs,
  () => {
    scheduleOpportunityCharts();
  },
  { flush: "post" },
);

watch(
  selectedOpportunity,
  () => {
    scheduleOpportunityCharts();
  },
  { flush: "post" },
);

onMounted(() => {
  checkMobile();
  loadInitialData();
  window.addEventListener("resize", onResize);
});
onBeforeUnmount(() => {
  opportunityRenderVersion += 1;
  opportunityResizeObserver?.disconnect();
  window.removeEventListener("resize", onResize);
  demandChart && demandChart.dispose();
  opportunityMapChart && opportunityMapChart.dispose();
  opportunityProfileChart && opportunityProfileChart.dispose();
  if (revealObserver) revealObserver.disconnect();
});
</script>

<style scoped lang="scss">
.ins-page {
  padding-top: 4px;
  display: flex;
  flex-direction: column;
  gap: 32px;
}

/* ===== 顶部 Tab 美化（分段控制器风格） ===== */
.ins-tabs {
  :deep(.el-tabs__header) {
    display: none;
  }
  :deep(.el-tabs__nav-wrap) {
    padding: 0;
    &::after {
      display: none;
    }
  }
  :deep(.el-tabs__nav-scroll) {
    display: inline-flex;
    align-items: center;
    background: linear-gradient(135deg, #f1f5f9 0%, #eef2f7 100%);
    border-radius: 14px;
    padding: 6px;
    border: 1px solid #e2e8f0;
    box-shadow: inset 0 1px 3px rgba(15, 23, 42, 0.04);
  }
  :deep(.el-tabs__nav) {
    gap: 4px;
  }
  :deep(.el-tabs__item) {
    padding: 0 24px !important;
    height: 40px !important;
    line-height: 1 !important;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    color: #64748b;
    letter-spacing: 0.3px;
    border: none !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    text-align: center !important;
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;
    &::before {
      display: none !important;
    }
    &:hover {
      color: #334155;
      background: rgba(255, 255, 255, 0.7);
    }
    .el-icon {
      font-size: 16px;
    }
    > * {
      margin: 0 !important;
      display: inline-flex;
      align-items: center;
      justify-content: center;
    }
  }
  :deep(.el-tabs__active-bar) {
    display: none !important;
  }
  :deep(.el-tabs__item.is-active) {
    color: #fff;
    background: linear-gradient(135deg, #409eff 0%, #13c2c2 100%) !important;
    box-shadow:
      0 6px 14px rgba(64, 158, 255, 0.32),
      inset 0 1px 0 rgba(255, 255, 255, 0.3) !important;
    transform: translateY(-1px);
  }
}

.ins-tab-label {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  gap: 6px;
  white-space: nowrap;
}
.ins-tab-label .el-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  margin: 0 !important;
  padding: 0 !important;
  flex-shrink: 0;
}

/* 滚动淡入上浮（同 Dashboard 风格） */
.reveal {
  opacity: 0;
  transform: translateY(24px);
  transition:
    opacity 0.6s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}
.reveal.in-view {
  opacity: 1;
  transform: none;
}
.reveal-item {
  opacity: 0;
  transform: translateY(20px);
  transition:
    opacity 0.5s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  transition-delay: calc(var(--i, 0) * 100ms);
}
.reveal.in-view .reveal-item {
  opacity: 1;
  transform: none;
}

/* 通用区块标题（复用 Dashboard 体系） */
.section__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 28px;
}
.section__head--center {
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 10px;
}
.section__head--card {
  margin-bottom: 20px;
}
.section__head--flow {
  margin-bottom: 18px;
}
.section__title {
  margin: 0;
  font-size: 28px;
  font-weight: 800;
  color: #1f2d3d;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  :deep(.el-icon) {
    flex-shrink: 0;
  }
}
.section__title--sm {
  font-size: 19px;
}
.section__sub {
  margin: 6px 0 0;
  font-size: 15px;
  color: #64748b;
}
.section__sub--sm {
  font-size: 13px;
  margin-top: 4px;
}

.trend-section {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.opportunity-strip {
  position: relative;
  order: 0;
  min-height: 108px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 30px;
  padding: 20px 26px;
  border: 1px solid #dcefeb;
  border-radius: 18px;
  background:
    radial-gradient(circle at 8% 0%, rgba(134, 220, 235, 0.22), transparent 32%),
    radial-gradient(circle at 82% 110%, rgba(147, 230, 189, 0.22), transparent 36%),
    linear-gradient(118deg, #f8fdff 0%, #f3fbfa 48%, #f8fdf9 100%);
  box-shadow: 0 8px 26px rgba(42, 126, 129, 0.07);
}
.opportunity-strip::after {
  content: "";
  position: absolute;
  top: -54px;
  right: 31%;
  width: 130px;
  height: 130px;
  border: 1px solid rgba(73, 190, 181, 0.12);
  border-radius: 50%;
}
.opportunity-strip__intro {
  position: relative;
  z-index: 1;
  min-width: 330px;
}
.opportunity-strip__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #3f8b94;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 1.4px;
}
.opportunity-strip__eyebrow i {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #43c7b2;
  box-shadow: 0 0 0 5px rgba(67, 199, 178, 0.12);
}
.opportunity-strip__intro h1 {
  margin: 6px 0 3px;
  color: #193b49;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: -0.4px;
}
.opportunity-strip__intro p {
  margin: 0;
  color: #718995;
  font-size: 12px;
}
.opportunity-strip__stats {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, minmax(138px, 1fr));
  gap: 10px;
}
.opportunity-stat {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border: 1px solid rgba(255, 255, 255, 0.9);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.78);
  box-shadow: 0 5px 16px rgba(53, 112, 126, 0.06);
  backdrop-filter: blur(8px);
}

.opportunity-stat--industries {
  cursor: help;
}
.opportunity-stat__icon {
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 11px;
  color: #438fc5;
  background: #e9f5ff;
  font-size: 17px;
}
.opportunity-stat--green .opportunity-stat__icon {
  color: #3f9b70;
  background: #e9f8ef;
}
.opportunity-stat--mint .opportunity-stat__icon {
  color: #299c9c;
  background: #e7f8f6;
}
.opportunity-stat strong,
.opportunity-stat small {
  display: block;
}
.opportunity-stat strong {
  color: #244654;
  font-size: 19px;
  line-height: 1.1;
}
.opportunity-stat small {
  margin-top: 4px;
  color: #869aa3;
  font-size: 11px;
  white-space: nowrap;
}

/* ===== 1. 趋势洞察 Hero 头部（深色渐变 + 发光） ===== */
.trend-hero {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  min-height: 240px;
  display: flex;
  align-items: center;
  color: #fff;
  background:
    linear-gradient(
      100deg,
      rgba(15, 47, 58, 0.92) 0%,
      rgba(23, 34, 63, 0.76) 48%,
      rgba(16, 22, 46, 0.6) 100%
    ),
    url("https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=1800&q=80");
  background-size: cover;
  background-position: center;
  box-shadow: 0 8px 30px rgba(15, 47, 58, 0.25);
}
.trend-hero__glows {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.trend-hero__glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.45;
}
.trend-hero__glow--a {
  width: 320px;
  height: 320px;
  background: #13c2c2;
  top: -80px;
  right: 10%;
}
.trend-hero__glow--b {
  width: 280px;
  height: 280px;
  background: #409eff;
  bottom: -120px;
  left: 10%;
  opacity: 0.34;
}
.trend-hero__inner {
  position: relative;
  padding: 44px 48px;
  max-width: 900px;
}
.trend-hero__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  letter-spacing: 1px;
  padding: 5px 14px;
  border-radius: 999px;
  color: #a5f3fc;
  background: rgba(19, 194, 194, 0.12);
  border: 1px solid rgba(94, 234, 212, 0.35);
  margin-bottom: 18px;
}
.trend-hero__title {
  margin: 0;
  font-size: 28px;
  line-height: 1.5;
  font-weight: 700;
}
.trend-hero__meta {
  margin-top: 18px;
}
.trend-hero__time {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.72);
}

/* 图表卡 */
.trend-chart-wrap {
  order: 3;
}
.trend-chart-card {
  padding: 28px;
}
.opportunity-radar__estimate {
  display: inline-flex;
  align-items: center;
  min-height: 30px;
  padding: 0 11px;
  border: 1px solid #d9e9e7;
  border-radius: 999px;
  color: #58747a;
  background: #f5fbfa;
  font-size: 11px;
  font-weight: 750;
  white-space: nowrap;
}
.opportunity-radar__tools {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}
.opportunity-radar__industry {
  width: 142px;
}
.opportunity-radar {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(300px, 0.72fr);
  gap: 18px;
  align-items: stretch;
}
.opportunity-map {
  min-width: 0;
  display: flex;
  flex-direction: column;
  padding: 14px 16px 10px;
  border: 1px solid #dfeaed;
  border-radius: 18px;
  background: linear-gradient(160deg, #fbfefe 0%, #f6fafb 100%);
}
.opportunity-map__legend {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 24px;
  padding: 0 4px;
  flex-wrap: wrap;
}
.opportunity-map__legend > span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #607980;
  font-size: 9px;
  font-weight: 800;
}
.opportunity-map__legend > span i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #6b8fa2;
}
.opportunity-map__legend > span.is-priority i { background: #18a78f; }
.opportunity-map__legend > span.is-reserve i { background: #e2a43b; }
.opportunity-map__legend > span.is-cautious i { background: #d77c67; }
.opportunity-map__legend > small {
  margin-left: auto;
  color: #92a4a9;
  font-size: 9px;
}
.opportunity-map__chart {
  width: 100%;
  height: 430px;
  min-height: 430px;
}
.opportunity-map__caption {
  margin: -2px 0 0;
  color: #879ba1;
  font-size: 9px;
  line-height: 1.5;
  text-align: center;
}
.opportunity-focus {
  min-width: 0;
  display: flex;
  flex-direction: column;
  padding: 20px;
  border: 1px solid #d8e8e7;
  border-radius: 18px;
  background:
    radial-gradient(circle at 100% 0%, rgba(46, 189, 182, 0.12), transparent 38%),
    linear-gradient(155deg, #f8fdfc 0%, #ffffff 65%);
}
.opportunity-focus__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.opportunity-focus__head > span {
  padding: 5px 9px;
  border-radius: 999px;
  color: #0f766e;
  background: #dff8f2;
  font-size: 10px;
  font-weight: 900;
}
.opportunity-focus__head > span.is-reserve { color: #a75409; background: #fff1d6; }
.opportunity-focus__head > span.is-cautious { color: #b4533b; background: #fff0eb; }
.opportunity-focus__head > span.is-observe { color: #526d78; background: #edf3f5; }
.opportunity-focus__head small {
  color: #728990;
  font-size: 10px;
  font-weight: 800;
}
.opportunity-focus h3 {
  margin: 15px 0 7px;
  color: #183f4b;
  font-size: 20px;
  line-height: 1.3;
}
.opportunity-focus > p {
  display: -webkit-box;
  min-height: 42px;
  margin: 0;
  overflow: hidden;
  color: #71868e;
  font-size: 11px;
  line-height: 1.7;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.opportunity-focus__radar-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e5eeee;
}
.opportunity-focus__radar-head strong {
  color: #365a64;
  font-size: 11px;
  font-weight: 900;
}
.opportunity-focus__radar-head span {
  color: #91a2a7;
  font-size: 8px;
}
.opportunity-focus__radar {
  width: 100%;
  height: 190px;
  min-height: 190px;
  margin-top: 0;
}
.opportunity-focus__metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 7px;
  margin-top: 2px;
}
.opportunity-focus__metrics div {
  padding: 10px 5px;
  border: 1px solid #e2ecee;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.8);
  text-align: center;
}
.opportunity-focus__metrics strong,
.opportunity-focus__metrics span {
  display: block;
}
.opportunity-focus__metrics strong {
  color: #0e8297;
  font-size: 15px;
  font-weight: 900;
}
.opportunity-focus__metrics span {
  margin-top: 3px;
  color: #82969d;
  font-size: 8px;
}
.opportunity-focus__facts {
  display: grid;
  gap: 8px;
  margin-top: 15px;
}
.opportunity-focus__facts div {
  display: grid;
  grid-template-columns: 58px minmax(0, 1fr);
  gap: 9px;
  color: #789098;
  font-size: 10px;
}
.opportunity-focus__facts strong {
  color: #365a64;
  font-weight: 800;
  overflow-wrap: anywhere;
}
.opportunity-focus__note {
  margin-top: 14px;
  padding: 9px 10px;
  border-radius: 9px;
  color: #71868e;
  background: #f1f7f7;
  font-size: 9px;
  line-height: 1.55;
}
.opportunity-focus__actions {
  display: grid;
  grid-template-columns: 1fr 1.2fr;
  gap: 8px;
  margin-top: auto;
  padding-top: 16px;
}
.opportunity-focus__actions .el-button {
  width: 100%;
  min-height: 36px;
  margin: 0;
  border-radius: 9px;
  font-size: 10px;
  font-weight: 800;
}
.chart-lg {
  display: none;
}
.skill-cloud {
  position: relative;
  min-height: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 38px 22px 70px;
  overflow: hidden;
  border: 1px solid #e4edf1;
  border-radius: 16px;
  background:
    radial-gradient(ellipse at 50% 46%, rgba(204, 239, 235, 0.68) 0%, rgba(231, 246, 246, 0.48) 43%, transparent 68%),
    linear-gradient(160deg, #fbfdfd 0%, #f5f9fb 100%);
}
.skill-cloud::before {
  content: "";
  position: absolute;
  width: 260px;
  height: 260px;
  left: 50%;
  top: 48%;
  border-radius: 50%;
  border: 1px dashed rgba(53, 159, 164, 0.13);
  transform: translate(-50%, -50%);
}
.skill-cloud__content {
  position: relative;
  z-index: 2;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}
.skill-cloud__row {
  width: 100%;
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 18px;
  flex-wrap: wrap;
}
.skill-cloud__word {
  display: inline-flex;
  align-items: baseline;
  gap: 4px;
  padding: 3px 2px;
  color: #168f91;
  font-size: var(--cloud-size);
  font-weight: 800;
  line-height: 1.15;
  letter-spacing: -0.6px;
  white-space: nowrap;
  opacity: 0;
  transform: translateY(8px);
  animation: cloud-word-in .42s ease forwards;
  animation-delay: var(--cloud-delay);
  transition: color .2s ease, transform .2s ease;
}
.skill-cloud__word:hover { transform: translateY(-2px); }
.skill-cloud__word--1 { color: #347fc0; }
.skill-cloud__word--2 { color: #36916c; }
.skill-cloud__word--3 { color: #26749c; }
.skill-cloud__word small {
  padding: 2px 5px;
  border-radius: 999px;
  color: #288f83;
  background: rgba(213, 241, 236, .9);
  font-size: 10px;
  font-weight: 750;
  letter-spacing: 0;
}
.skill-cloud__word.is-falling { color: #bf735e; }
.skill-cloud__word.is-falling small { color: #c86959; background: #fae7e1; }
.skill-cloud__legend {
  position: absolute;
  z-index: 3;
  left: 50%;
  bottom: 17px;
  display: flex;
  gap: 16px;
  padding: 7px 12px;
  border: 1px solid rgba(211, 229, 233, .9);
  border-radius: 999px;
  color: #82939c;
  background: rgba(255,255,255,.72);
  font-size: 11px;
  transform: translateX(-50%);
  backdrop-filter: blur(6px);
}
.skill-cloud__legend span { display: inline-flex; align-items: center; gap: 5px; white-space: nowrap; }
.skill-cloud__legend i { width: 7px; height: 7px; border-radius: 50%; background: #269d91; }
.skill-cloud__legend i.is-falling { background: #d9836d; }
@keyframes cloud-word-in {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ----- 已通过的新兴岗位卡片 ----- */
.approved-emerging {
  order: 1;
  padding: 24px 26px 26px;
  border: 1px solid #e5eef2;
  border-radius: 18px;
  background: linear-gradient(145deg, #fbffff 0%, #f5fbfb 100%);
  box-shadow: 0 8px 24px rgba(38, 120, 128, 0.06);
}
.approved-emerging__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}
.approved-emerging__link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 0;
  background: transparent;
  color: #159a9c;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  padding: 5px 0;
}
.approved-emerging__link:hover {
  color: #0f766e;
}
.approved-job-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 22px 18px;
}
.approved-job-card {
  position: relative;
  overflow: hidden;
  min-width: 0;
  border: 1px solid #e2e8ee;
  border-radius: 10px;
  background: #fff;
  cursor: pointer;
  transition:
    transform 0.22s ease,
    box-shadow 0.22s ease;
  box-shadow: 0 5px 14px rgba(34, 55, 73, 0.12);
}
.approved-job-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 14px 28px rgba(35, 64, 84, 0.2);
}
.approved-job-card__visual {
  position: relative;
  height: 76px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 58px 0 22px;
  background: linear-gradient(135deg, #ff9d2e, #ffc438);
  color: #fff;
}
.approved-job-card--1 .approved-job-card__visual { background: linear-gradient(135deg, #4395e5, #62b4ed); }
.approved-job-card--2 .approved-job-card__visual { background: linear-gradient(135deg, #d95d78, #e999b3); }
.approved-job-card--3 .approved-job-card__visual { background: linear-gradient(135deg, #75c96d, #3da838); }
.approved-job-card__visual::after {
  content: "";
  position: absolute;
  left: -8%;
  right: -8%;
  bottom: -42px;
  height: 72px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  pointer-events: none;
}
.approved-job-card__visual h3 {
  position: relative;
  z-index: 2;
  overflow: hidden;
  margin: 0;
  color: #fff;
  font-size: 16px;
  font-weight: 750;
  line-height: 1.35;
  text-align: center;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.approved-job-card__trend {
  position: absolute;
  z-index: 3;
  top: 12px;
  right: 12px;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  padding: 4px 8px;
  border-radius: 4px;
  color: rgba(255, 255, 255, 0.95);
  background: rgba(18, 48, 65, 0.2);
  font-size: 11px;
  font-weight: 800;
}
.approved-job-card__body {
  position: relative;
  min-height: 178px;
  padding: 17px 18px 14px;
  display: flex;
  flex-direction: column;
}
.approved-job-card__status {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: #1c9b79;
  font-size: 11px;
  white-space: nowrap;
}
.approved-job-card__description {
  display: -webkit-box;
  overflow: hidden;
  min-height: 76px;
  margin: 0 0 12px;
  color: #6f7c84;
  font-size: 13px;
  line-height: 1.75;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
}
.approved-job-card__body .approved-job-card__publisher {
  display: block;
  overflow: hidden;
  min-height: 18px;
  margin: 0;
  color: #7c8993;
  font-size: 12px;
  line-height: 1.5;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.approved-job-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 10px;
  color: #9aa5ac;
  font-size: 12px;
}
.approved-job-card__salary {
  overflow: hidden;
  color: #60737e;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.approved-emerging__empty {
  padding: 12px 0 0;
}
.approved-emerging__pagination {
  display: flex;
  justify-content: center;
  margin: 24px auto 0;
  padding-top: 2px;
}

/* ===== 2. 信息流 + 技能侧栏 ===== */
.ins-grid {
  order: 2;
  display: grid;
  grid-template-columns: minmax(0, 2.2fr) minmax(0, 1fr);
  gap: 20px;
  align-items: stretch;
}

/* ----- 左侧信息流卡片（等高） ----- */
.ins-flow {
  position: sticky;
  top: 76px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}
.ins-flow__head {
  padding: 16px 22px 16px;
  border-bottom: 1px solid #eef2f7;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 14px;
  flex-wrap: wrap;
}
.ins-flow__title {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #1f2d3d;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.ins-flow__title-dot {
  width: 10px;
  height: 10px;
  border-radius: 4px;
  box-shadow: 0 3px 8px rgba(0, 0, 0, 0.18);
}
.ins-flow__title-dot--left {
  background: linear-gradient(135deg, #409eff, #13c2c2);
  box-shadow: 0 3px 8px rgba(64, 158, 255, 0.28);
}
.ins-flow__sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
.ins-flow__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 18px 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.ins-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.news-card {
  padding: 20px 22px;
  border-radius: 12px;
  border: 1px solid #e6ebf2;
  background: #fff;
  transition:
    transform 0.22s,
    box-shadow 0.22s,
    border-color 0.22s,
    background 0.22s;
}
.news-card--link {
  cursor: pointer;
}
.news-card--link:focus-visible {
  outline: 2px solid #409eff;
  outline-offset: 3px;
}
.news-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 26px rgba(31, 45, 61, 0.09);
  border-color: #bcd6f5;
  background: linear-gradient(135deg, #ffffff 0%, #f6faff 100%);
}
.news-card__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}
.news-card__title {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: #1f2d3d;
  line-height: 1.5;
}
.news-card__summary {
  color: #475569;
  margin: 10px 0 0;
  line-height: 1.75;
  font-size: 14px;
}
.news-card__facts {
  display: none;
}
.news-fact {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.news-fact__label {
  font-size: 12px;
  color: #94a3b8;
}
.news-fact__value {
  font-size: 14px;
  color: #1f2d3d;
  font-weight: 600;
}

.news-card__related {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin: 12px 0;
  padding: 10px 12px;
  border: 1px solid #dcecf8;
  border-radius: 8px;
  background: #f6fbff;
}
.news-card__related-label {
  padding-top: 5px;
  color: #64748b;
  font-size: 13px;
  white-space: nowrap;
}
.news-card__related-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.news-card__skills {
  margin: 4px 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: flex-start;
}
.news-card__skills-label {
  font-size: 13px;
  color: #64748b;
  padding-top: 4px;
  flex-shrink: 0;
}
.news-card__skills-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.news-card__foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
  border-top: 1px solid #eef2f7;
  padding-top: 12px;
  margin-top: 8px;
}
.news-card__src {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
}
.news-card__jobs {
  display: none;
}

/* ----- 右侧技能卡片（等高） ----- */
.ins-side {
  position: sticky;
  top: 76px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}
.ins-side__head {
  padding: 16px 20px 12px;
  border-bottom: 1px solid #eef2f7;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  flex-shrink: 0;
}
.ins-side__title {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #1f2d3d;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.ins-side__title-dot {
  width: 10px;
  height: 10px;
  border-radius: 4px;
  background: linear-gradient(135deg, #409eff, #13c2c2);
  box-shadow: 0 3px 8px rgba(64, 158, 255, 0.28);
}
.ins-side__sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
.ins-side__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 16px 18px 18px;
}

/* ===== 3. 新兴岗位 Hero ===== */
.emerging-wrap {
  display: flex;
  flex-direction: column;
  gap: 28px;
}
.emerging-backbar {
  display: flex;
  align-items: center;
  margin-bottom: -12px;
}
.emerging-back {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 9px 14px;
  border: 1px solid #d7e5ec;
  border-radius: 9px;
  color: #436273;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 4px 14px rgba(39, 77, 96, 0.08);
  font-size: 13px;
  font-weight: 650;
  cursor: pointer;
  transition: all .2s ease;
}
.emerging-back:hover {
  color: #168f91;
  border-color: #91d7d0;
  background: #f3fbfa;
  transform: translateX(-2px);
}
.emerging-hero {
  position: relative;
  overflow: hidden;
  border-radius: 18px;
  color: #193b49;
  background:
    radial-gradient(circle at 86% 14%, rgba(128, 213, 238, 0.34), transparent 30%),
    radial-gradient(circle at 62% 120%, rgba(136, 226, 184, 0.32), transparent 36%),
    linear-gradient(120deg, #f5fbff 0%, #effbfa 52%, #f5fcf7 100%);
  border: 1px solid #d9efeb;
  box-shadow: 0 8px 28px rgba(43, 122, 130, 0.09);
}
.emerging-hero__glows {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.emerging-hero__glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.45;
}
.emerging-hero__glow--a {
  width: 380px;
  height: 380px;
  background: #a8ddf3;
  top: -120px;
  right: 6%;
}
.emerging-hero__glow--b {
  width: 320px;
  height: 320px;
  background: #b9ebd1;
  bottom: -140px;
  left: 14%;
  opacity: 0.36;
}
.emerging-hero__inner {
  position: relative;
  padding: 22px 32px 20px;
}
.emerging-hero__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  letter-spacing: 1px;
  padding: 3px 10px;
  border-radius: 999px;
  color: #2e858b;
  background: rgba(220, 247, 243, 0.82);
  border: 1px solid #bfe8df;
  margin-bottom: 8px;
}
.emerging-hero__title {
  margin: 0;
  font-size: 28px;
  line-height: 1.2;
  font-weight: 800;
}
.emerging-hero__sub {
  margin: 6px 0 16px;
  font-size: 14px;
  color: #6e8792;
}

.emerging-toolbar {
  display: flex;
  align-items: stretch;
  gap: 12px;
  flex-wrap: wrap;
}
.emerging-toolbar__search {
  width: 380px;
  max-width: 100%;
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.82);
    border: 1px solid #d7e9ea;
    box-shadow: 0 4px 12px rgba(56, 119, 129, 0.04);
    .el-input__inner {
      color: #314e5c;
    }
    .el-input__inner::placeholder {
      color: #98a9b0;
    }
    .el-input__prefix {
      color: #56a5aa;
    }
  }
}
.emerging-toolbar__industry {
  width: 200px;
  :deep(.el-select__wrapper) {
    background: rgba(255, 255, 255, 0.82);
    border: 1px solid #d7e9ea;
    box-shadow: 0 4px 12px rgba(56, 119, 129, 0.04);
    color: #314e5c;
    .el-select__placeholder {
      color: #7e949e;
    }
    .el-select__caret {
      color: #56a5aa;
    }
  }
}
.emerging-toolbar__sort {
  width: 140px;
  :deep(.el-select__wrapper) {
    background: rgba(255, 255, 255, 0.82);
    border: 1px solid #d7e9ea;
    box-shadow: 0 4px 12px rgba(56, 119, 129, 0.04);
  }
}
.emerging-toolbar__prefs {
  background: rgba(255, 255, 255, 0.82);
  border-color: #cfe6e3;
  color: #39848a;
  transition: background 0.2s;
}
.emerging-toolbar__prefs:hover {
  background: #e9f8f5 !important;
  border-color: #8bd0c6 !important;
  color: #217b7f !important;
}
.emerging-toolbar__reset {
  border: 0;
  color: #62808c;
  background: transparent;
  font-size: 12px;
  cursor: pointer;
}
.emerging-toolbar__reset:hover { color: #168f91; }
.emerging-hero__stat {
  margin-top: 12px;
  font-size: 14px;
  color: #68818d;
  em {
    font-style: normal;
    font-size: 18px;
    font-weight: 800;
    color: #199c90;
    margin: 0 6px;
  }
}

/* ===== 4. 新兴岗位主从布局 ===== */
.emerging-layout {
  display: grid;
  grid-template-columns: minmax(0, 360px) minmax(0, 1fr);
  gap: 20px;
  align-items: stretch;
}
.emerging-list {
  position: sticky;
  top: 76px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}
.emerging-list__head {
  padding: 16px 18px 12px;
  border-bottom: 1px solid #eef2f7;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  flex-shrink: 0;
}
.emerging-list__title {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #1f2d3d;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.emerging-list__title-dot {
  width: 10px;
  height: 10px;
  border-radius: 4px;
  background: linear-gradient(135deg, #409eff, #13c2c2);
  box-shadow: 0 3px 8px rgba(64, 158, 255, 0.25);
}
.emerging-list__count {
  margin: 4px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
.emerging-list__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 16px;
}
.ejob-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.ejob-item {
  border: 1px solid #e6ebf2;
  border-radius: 12px;
  padding: 16px 14px;
  cursor: pointer;
  transition:
    transform 0.22s,
    box-shadow 0.22s,
    border-color 0.22s,
    background 0.22s;
  opacity: 0;
  transform: translateY(12px);
  transition:
    opacity 0.4s cubic-bezier(0.4, 0, 0.2, 1) calc(var(--i, 0) * 80ms),
    transform 0.4s cubic-bezier(0.4, 0, 0.2, 1) calc(var(--i, 0) * 80ms),
    box-shadow 0.22s,
    border-color 0.22s,
    background 0.22s;
}
.reveal.in-view .ejob-item {
  opacity: 1;
  transform: translateY(0);
}

.ejob-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 24px rgba(31, 45, 61, 0.1);
  border-color: #bcd6f5;
  background: linear-gradient(135deg, #ffffff 0%, #f6faff 100%);
}
.ejob-item.active {
  border-color: #58bec0;
  box-shadow:
    0 0 0 3px rgba(79, 190, 190, 0.11),
    0 10px 24px rgba(50, 161, 166, 0.11);
  background: linear-gradient(135deg, #f2fbff 0%, #effaf6 100%);
}
.ejob-item__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.ejob-item__name {
  font-size: 16px;
  color: #1f2d3d;
}
.ejob-item__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;
}
.ent-tag--conf {
  background: linear-gradient(135deg, #eef7f3, #ecf5ff);
  color: #0891b2;
  border-color: #bde0fe;
}
.ejob-item__scenario {
  margin: 4px 0 10px;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}
.ejob-item__techs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 26px;
  margin-top: 2px;
}
.ejob-heat {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  color: #cf745d;
  font-weight: 700;
  font-size: 13px;
  padding: 3px 8px;
  border-radius: 999px;
  background: #fff2ed;
}

.emerging-detail {
  position: sticky;
  top: 76px;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}
.emerging-detail__body {
  flex: 1;
  min-height: 0;
  overflow: hidden;
  padding: 24px 26px;
}
.emerging-detail > .el-empty {
  margin: auto;
}

.emerging-drawer__body {
  padding: 8px 4px 24px;
}

/* ===== 响应式 ===== */
@media (max-width: 1100px) {
  .opportunity-strip {
    align-items: flex-start;
    flex-direction: column;
    gap: 16px;
  }
  .opportunity-strip__stats {
    width: 100%;
  }
  .approved-job-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
  .ins-grid {
    grid-template-columns: 1fr;
  }
  .ins-flow,
  .ins-side {
    position: static;
    height: auto;
  }
  .ins-flow__body,
  .ins-side__body {
    overflow: visible;
  }
}
@media (max-width: 768px) {
  .ins-page {
    gap: 24px;
  }
  .section__title {
    font-size: 22px;
  }
  .section__title--sm {
    font-size: 17px;
  }
  .opportunity-strip {
    padding: 18px;
  }
  .opportunity-strip__intro {
    min-width: 0;
  }
  .opportunity-strip__intro h1 {
    font-size: 20px;
  }
  .opportunity-strip__stats {
    grid-template-columns: 1fr;
  }
  .trend-hero__inner {
    padding: 36px 24px;
  }
  .trend-hero__title {
    font-size: 20px;
  }
  .trend-chart-card {
    padding: 20px;
  }
  .opportunity-radar__estimate {
    align-self: flex-start;
  }
  .opportunity-radar__tools {
    width: 100%;
    justify-content: flex-start;
  }
  .opportunity-radar {
    grid-template-columns: 1fr;
  }
  .opportunity-focus__actions {
    margin-top: 16px;
  }
  .skill-cloud {
    min-height: 380px;
  }
  .approved-emerging {
    padding: 20px 16px;
  }
  .approved-emerging__head {
    align-items: center;
  }
  .approved-job-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .ins-flow__head {
    padding: 14px 16px;
  }
  .ins-flow__body {
    padding: 14px;
  }
  .emerging-hero__inner {
    padding: 20px 18px;
  }
  .emerging-hero__title {
    font-size: 24px;
  }
  .emerging-toolbar__search {
    width: 100%;
  }
  .emerging-toolbar__industry {
    width: 100%;
  }
  .emerging-toolbar__sort {
    width: 100%;
  }
  .emerging-toolbar__prefs {
    width: 100%;
    justify-content: center;
  }
  .emerging-layout {
    grid-template-columns: 1fr;
  }
  .emerging-list,
  .emerging-detail {
    position: static;
    height: auto;
  }
  .emerging-list__body {
    overflow: visible;
  }
  .emerging-detail__body {
    overflow: visible;
    padding: 20px;
  }
  .news-card {
    padding: 18px;
  }
  .news-card__facts {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 560px) {
  .approved-job-grid { grid-template-columns: 1fr; }
  .skill-cloud__word { font-size: calc(var(--cloud-size) * .78); }
  .opportunity-radar__industry {
    width: 100%;
  }
  .opportunity-radar__estimate {
    width: 100%;
    justify-content: center;
  }
  .opportunity-map {
    padding: 12px 8px 8px;
  }
  .opportunity-map__legend > small {
    width: 100%;
    margin-left: 0;
  }
  .opportunity-map__chart {
    height: 360px;
    min-height: 360px;
  }
  .opportunity-focus__actions {
    grid-template-columns: 1fr;
  }
}
</style>
