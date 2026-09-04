<template>
  <div class="jobs-page">
    <CandidateNavbar />
    <section class="search-area">
      <div class="search-box">
        <i class="fas fa-magnifying-glass"></i>
        <input v-model="keyword" placeholder="搜索职位、公司或技能">
        <button>搜索</button>
      </div>
      <div class="hot">
        热门搜索：
        <span
          v-for="tag in ['Java', 'AI应用', '数据分析', '产品经理']"
          :key="tag"
          @click="keyword = tag"
        >
          {{ tag }}
        </span>
      </div>
    </section>

    <section class="filter-area">
      <div
        v-for="filter in filters"
        :key="filter.label"
        class="filter-row"
        :class="{ 'filter-row--industry': filter.key === 'industry' }"
      >
        <b>{{ filter.label }}</b>
        <div class="filter-options" :class="{ expanded: expandedFilters[filter.key] }">
          <button
            v-for="item in visibleFilterItems(filter)"
            :key="item"
            :class="{ active: selected[filter.key] === item }"
            @click="selected[filter.key] = item"
          >
            {{ item }}
          </button>
          <button
            v-if="hasMoreFilterItems(filter)"
            type="button"
            class="filter-more"
            @click="expandedFilters[filter.key] = !expandedFilters[filter.key]"
          >
            {{ expandedFilters[filter.key] ? '收起' : '更多' }}
            <i class="fas fa-chevron-down" :class="{ open: expandedFilters[filter.key] }"></i>
          </button>
        </div>
      </div>
    </section>

    <main class="job-layout">
      <section class="list-panel">
        <header>
          <b>推荐职位</b>
          <span>共 {{ filteredJobs.length }} 个职位</span>
          <select v-model="sort">
            <option>推荐排序</option>
            <option>最新发布</option>
            <option>薪资优先</option>
          </select>
        </header>
        <div class="job-list">
          <article
            v-for="job in filteredJobs"
            :key="job.id"
            :class="{ active: current.id === job.id }"
            @click="current = job"
          >
            <div class="job-title">
              <h2>
                {{ job.title }}
                <span v-if="job.isEnterprisePublished" class="enterprise-job-badge">
                  企业端发布
                </span>
                <span v-if="job.hot" class="hot-job-mark" title="高新兴度岗位">
                  <i class="fas fa-fire"></i>
                </span>
              </h2>
              <!-- 薪资：值为"未披露"或为空则不显示 -->
              <strong v-if="job.salary && job.salary !== '未披露'">{{ job.salary }}</strong>
            </div>
            <div v-if="job.skills.length" class="tags">
              <span v-for="s in job.skills.slice(0, 4)" :key="s">{{ s }}</span>
            </div>
            <!-- 列表卡片：公司名可保留（爬到的真实公司名），行业/规模/logo 不展示 -->
            <div class="company">
              <span v-if="job.company">{{ job.company }}</span>
              <em v-if="job.city">{{ job.city }}<template v-if="job.district"> · {{ job.district }}</template></em>
            </div>
            <footer>
              <span>
                <i class="fas fa-user-tie"></i>
                {{ job.recruiter }} · {{ job.position }}
              </span>
              <time>{{ job.time }}</time>
            </footer>
          </article>
        </div>
      </section>

      <aside ref="detailPanelRef" class="detail-panel">
        <div class="detail-head">
          <div>
            <h1>
              {{ detailDisplay.title }}
              <span v-if="current.isEnterprisePublished" class="enterprise-job-badge enterprise-job-badge--detail">
                企业端发布 · 可投递
              </span>
              <span v-if="current.hot" class="hot-job-mark detail-hot" title="高新兴度岗位">
                <i class="fas fa-fire"></i>
              </span>
            </h1>
            <!-- 薪资：值为"未披露"或为空则不显示 -->
            <strong v-if="detailDisplay.salary && detailDisplay.salary !== '未披露'">{{ detailDisplay.salary }}</strong>
          </div>
          <div class="detail-actions">
            <button class="parse" @click="parseJob">人岗匹配</button>
            <button class="copy" @click="copyJobDetail"><i class="fas fa-copy"></i>复制详情</button>
            <button
              class="apply-btn"
              :class="{ delivered: hasDeliveredCurrent, disabled: !canApplyCurrent }"
              :disabled="!canApplyCurrent"
              @click="apply"
            >
              {{ !canApplyCurrent ? '不可投递' : (hasDeliveredCurrent ? '再次投递' : '投递简历') }}
            </button>
          </div>
        </div>

        <div class="recruiter">
          <span>{{ (detailDisplay.company || '岗')[0] }}</span>
          <div>
            <b>{{ detailDisplay.company || '来源未注明' }}</b>
            <p>{{ [current.isEnterprisePublished ? '企业端发布' : '', detailDisplay.location, detailDisplay.source].filter(Boolean).join(' · ') || '岗位聚类来源' }}</p>
          </div>
        </div>

        <section v-if="current.sourceType === 'emerging_cluster'" class="source-jobs">
          <div class="source-jobs-heading">
            <b>来源岗位</b>
            <small>共 {{ sourceJobs.length }} 个来源，点击切换岗位信息</small>
          </div>
          <div class="source-jobs-list">
            <p v-if="sourceJobsLoading" class="source-jobs-state">正在读取来源岗位…</p>
            <p v-else-if="!sourceJobs.length" class="source-jobs-state">暂无可展示的来源明细</p>
            <template v-else>
              <article
                v-for="item in sourceJobs"
                :key="item.id"
                class="source-job-item"
                :class="{ selected: selectedSourceJobId === item.id }"
                @click="selectSourceJob(item)"
              >
                <div class="source-job-card">
                  <span class="source-job-index">{{ item.isRepresentative ? '主' : sourceJobs.indexOf(item) + 1 }}</span>
                  <span class="source-job-name">
                    <b>{{ item.company || '公司未注明' }}</b>
                    <small>
                      <span>{{ item.location || '城市未注明' }}</span>
                      <span>{{ formatEvidenceDate(item.lastDiscoveredAt || item.discoveredAt) || '发现时间未注明' }}</span>
                      <a v-if="item.sourceUrl" :href="item.sourceUrl" target="_blank" rel="noopener noreferrer" @click.stop>{{ evidenceSourceLabel(item) }}</a>
                      <span v-else>{{ evidenceSourceLabel(item) }}</span>
                    </small>
                  </span>
                  <span v-if="item.salary" class="source-job-salary">{{ item.salary }}</span>
                  <i class="fas fa-check" aria-hidden="true"></i>
                </div>
              </article>
            </template>
          </div>
        </section>

        <section v-if="current.skills.length || current.duties.length">
          <h2>职位描述</h2>
          <div v-if="current.skills.length" class="skill-tags">
            <span v-for="skill in current.skills" :key="skill">{{ skill }}</span>
          </div>
          <ol v-if="current.duties.length">
            <li v-for="duty in current.duties" :key="duty">{{ duty }}</li>
          </ol>
        </section>

        <section v-if="current.requirements.length">
          <h2>岗位要求</h2>
          <ol>
            <li v-for="item in current.requirements" :key="item">{{ item }}</li>
          </ol>
        </section>

        <section v-if="current.isEnterprisePublished" class="standard-profile">
          <h2 class="standard-profile-head" @click="toggleStandardProfile">
            <span>岗位标准画像（平台聚合）</span>
            <small>{{ standardProfileOpen ? '收起' : '展开' }}</small>
          </h2>
          <template v-if="standardProfileOpen">
            <p v-if="standardProfileLoading" class="standard-profile-state">正在读取平台聚合画像…</p>
            <p v-else-if="!standardProfileView" class="standard-profile-state">暂无此岗位的平台标准画像</p>
            <template v-else>
              <div v-if="standardProfileView.required.length" class="skill-tags">
                <span v-for="skill in standardProfileView.required" :key="skill">{{ skill }}</span>
              </div>
              <p v-if="standardProfileView.bonus.length" class="standard-profile-bonus">
                加分项：{{ standardProfileView.bonus.join('、') }}
              </p>
              <ol v-if="standardProfileView.duties.length">
                <li v-for="duty in standardProfileView.duties" :key="duty">{{ duty }}</li>
              </ol>
            </template>
          </template>
        </section>

        <section v-if="detailDisplay.company || detailDisplay.source">
          <h2>{{ current.isEnterprisePublished ? "发布企业" : "当前来源" }}：{{ detailDisplay.company || detailDisplay.source }}<span v-if="detailDisplay.location"> · {{ detailDisplay.location }}</span></h2>
        </section>
      </aside>
    </main>

    <el-dialog
      v-model="applyDialogVisible"
      title="选择投递简历"
      width="680px"
      class="resume-apply-dialog"
      append-to-body
    >
      <div class="apply-target-card">
        <span>投递岗位</span>
        <strong>{{ current.title }}</strong>
        <p>{{ current.company || '企业' }} · {{ current.city }} {{ current.district }}</p>
      </div>

      <el-skeleton v-if="resumesLoading" :rows="4" animated />
      <div v-else-if="resumeOptions.length" class="resume-pick-list">
        <article
          v-for="resume in resumeOptions"
          :key="resume.id"
          class="resume-pick-card"
          :class="{ active: selectedResumeId === resume.id }"
          @click="selectedResumeId = resume.id"
        >
          <div class="resume-pick-icon">
            <i class="fas fa-file-lines"></i>
          </div>
          <div class="resume-pick-main">
            <div class="resume-pick-title">
              <strong>{{ resume.resumeName }}</strong>
              <span>{{ resume.type === 'uploaded' ? '上传简历' : '在线简历' }}</span>
            </div>
            <p>{{ resume.realName }} · {{ resume.targetJob }} · {{ resume.city }}</p>
            <div class="resume-pick-meta">
              <span>完整度 {{ resume.completeness }}%</span>
              <span v-if="resume.skills.length">技能 {{ resume.skills.slice(0, 4).join('、') }}</span>
              <span v-else>技能待补充</span>
            </div>
          </div>
          <i class="fas fa-circle-check resume-pick-check"></i>
        </article>
      </div>
      <el-empty v-else description="暂无可投递简历，请先创建或上传简历" />

      <template #footer>
        <el-button @click="goCreateResume">去我的简历</el-button>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submittingApplication"
          :disabled="!selectedResumeId || !resumeOptions.length"
          @click="confirmApply"
        >
          确认投递
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { ENTERPRISE_JOB_ID_OFFSET, isEnterprisePublished as resolveEnterprisePublished } from '@/utils/matchDisplay';
import { getClusterJobEvidences, getJobProfileByTitle, listApprovedJobs } from '@/api/candidate/jobs';
import { listCandidateResumes } from '@/api/candidate/resume';
import {
  listBackendResumeDeliveries,
  normalizeDeliveryResume,
  submitResumeDelivery,
} from '@/api/shared/delivery';

const router = useRouter();
const route = useRoute();
const detailPanelRef = ref(null);
const keyword = ref('');
const sort = ref('推荐排序');
const applyDialogVisible = ref(false);
const resumesLoading = ref(false);
const submittingApplication = ref(false);
const resumeOptions = ref([]);
const selectedResumeId = ref('');
const deliveredJobKeys = ref([]);
const sourceJobs = ref([]);
const sourceJobsLoading = ref(false);
const selectedSourceJobId = ref(null);
let sourceJobsRequestId = 0;

const standardProfile = ref(null);
const standardProfileLoading = ref(false);
const standardProfileOpen = ref(false);
let standardProfileRequestId = 0;

const standardProfileView = computed(() => {
  const job = standardProfile.value;
  if (!job) return null;
  return {
    title: job.title || '',
    required: parseArray(job.tags).map(String),
    bonus: parseArray(job.preferredSkills || job.requirements).map(String),
    duties: parseDuties(job.jd || job.introduction),
    emergingScore: Number(job.emergingScore || 0),
  };
});

/** 列表抑制了同名画像，展开时再按标题精确回读，避免每次切换岗位都多发一次请求。 */
async function toggleStandardProfile() {
  standardProfileOpen.value = !standardProfileOpen.value;
  if (!standardProfileOpen.value || standardProfile.value || standardProfileLoading.value) return;
  const requestId = ++standardProfileRequestId;
  const title = current.value.title;
  standardProfileLoading.value = true;
  try {
    const response = await getJobProfileByTitle(title);
    if (requestId !== standardProfileRequestId) return;
    standardProfile.value = response.data || null;
  } catch {
    if (requestId === standardProfileRequestId) standardProfile.value = null;
  } finally {
    if (requestId === standardProfileRequestId) standardProfileLoading.value = false;
  }
}

function selectSourceJob(item) {
  selectedSourceJobId.value = item.id;
}

const selectedSourceJob = computed(() => (
  sourceJobs.value.find((item) => item.id === selectedSourceJobId.value) || sourceJobs.value[0] || null
));

const detailDisplay = computed(() => {
  const evidence = selectedSourceJob.value;
  return {
    title: current.value.title || evidence?.originalTitle,
    company: evidence?.company || current.value.company,
    location: evidence?.location || current.value.city || '',
    salary: evidence?.salary || current.value.salary,
    source: evidence?.source || current.value.source,
  };
});

function formatEvidenceDate(value) {
  if (!value) return '';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? String(value || '') : date.toLocaleDateString('zh-CN');
}

function evidenceSourceLabel(item) {
  const location = String(item?.location || '').trim();
  const city = location.match(/(北京|上海|广州|深圳|杭州|南京|苏州|合肥|武汉|成都|重庆|西安|郑州|天津|长沙|厦门|宁波|青岛|济南)/)?.[1] || '';
  const source = String(item?.source || '').trim();
  const type = String(item?.sourceType || '').toLowerCase();
  const channel = type.includes('recruitment') ? '招聘网站'
    : type.includes('official') ? '企业官网'
      : type.includes('news') ? '新闻媒体' : '';
  if (channel) return `${city}${channel}` || channel;
  if (source && city && !source.includes(city)) return `${city}${source}`;
  return source || (city ? `${city}招聘网站` : '招聘网站来源');
}

async function loadSourceJobs(job) {
  const requestId = ++sourceJobsRequestId;
  sourceJobs.value = [];
  selectedSourceJobId.value = null;
  if (!job?.id || job.sourceType !== 'emerging_cluster') return;
  sourceJobsLoading.value = true;
  try {
    const response = await getClusterJobEvidences(job.id);
    if (requestId !== sourceJobsRequestId) return;
    sourceJobs.value = Array.isArray(response?.data) ? response.data : [];
    selectedSourceJobId.value = sourceJobs.value[0]?.id || null;
  } catch {
    if (requestId === sourceJobsRequestId) sourceJobs.value = [];
  } finally {
    if (requestId === sourceJobsRequestId) sourceJobsLoading.value = false;
  }
}

const selected = reactive({
  industry: '全部',
  city: '全国',
  skill: '不限',
  publishTime: '不限',
  emergingLevel: '全部',
});

const mockJobs = [
  {
    id: 1,
    hot: true,
    title: 'Java 后端开发工程师',
    salary: '18-30K·14薪',
    experience: '3-5年',
    education: '本科',
    skills: ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'],
    company: '云启科技',
    industry: '企业服务',
    size: '500-999人',
    stage: 'B轮',
    city: '杭州',
    district: '余杭区',
    recruiter: '陈女士',
    position: '技术招聘经理',
    time: '刚刚活跃',
    duties: [
      '负责核心业务系统的设计、开发和持续优化',
      '参与微服务架构建设，保障系统高可用与可扩展',
      '沉淀技术规范并推动团队工程效率提升',
    ],
  },
  {
    id: 2,
    hot: true,
    title: '生成式 AI 应用工程师',
    salary: '22-40K·15薪',
    experience: '1-3年',
    education: '本科',
    skills: ['Python', '大模型', 'RAG', 'Prompt', '向量数据库'],
    company: '智源未来',
    industry: '人工智能',
    size: '100-499人',
    stage: 'C轮',
    city: '北京',
    district: '海淀区',
    recruiter: '王先生',
    position: '招聘负责人',
    time: '今日活跃',
    duties: [
      '负责大模型应用和智能体产品研发',
      '建设知识库、RAG 与模型评估流程',
      '跟进前沿技术并完成业务场景落地',
    ],
  },
  {
    id: 3,
    title: '数据分析师',
    salary: '15-25K',
    experience: '1-3年',
    education: '本科',
    skills: ['SQL', 'Python', 'Tableau', '业务分析'],
    company: '数途网络',
    industry: '互联网',
    size: '1000-9999人',
    stage: '已上市',
    city: '上海',
    district: '徐汇区',
    recruiter: '李女士',
    position: 'HRBP',
    time: '1小时前活跃',
    duties: [
      '搭建业务指标体系和数据看板',
      '完成专题分析并输出决策建议',
      '与产品、运营团队共同推进数据驱动增长',
    ],
  },
  {
    id: 4,
    hot: true,
    title: '前端开发工程师',
    salary: '16-28K·13薪',
    experience: '3-5年',
    education: '本科',
    skills: ['Vue', 'TypeScript', '工程化', '性能优化'],
    company: '星河软件',
    industry: '企业服务',
    size: '500-999人',
    stage: 'A轮',
    city: '深圳',
    district: '南山区',
    recruiter: '赵先生',
    position: '研发经理',
    time: '今日活跃',
    duties: [
      '负责企业级 Web 产品开发',
      '建设前端组件库与工程体系',
      '持续优化产品体验和页面性能',
    ],
  },
  {
    id: 5,
    title: '工业互联网产品经理',
    salary: '20-35K',
    experience: '3-5年',
    education: '本科',
    skills: ['产品规划', '需求分析', '智能制造', '数据产品'],
    company: '工联智造',
    industry: '智能制造',
    size: '1000-9999人',
    stage: 'D轮及以上',
    city: '成都',
    district: '高新区',
    recruiter: '周女士',
    position: '高级招聘顾问',
    time: '昨天活跃',
    duties: [
      '负责工业互联网产品规划和需求管理',
      '深入制造场景，抽象标准化产品能力',
      '协调研发、设计和交付团队推进产品落地',
    ],
  },
];

const jobs = ref([]);
const filters = computed(() => {
  const excludedCityTokens = new Set([
    '地点面议', '面议', '地址面议', '位置面议', '工作地点面议', '全国', '全部', '不限', '异地', '远程', '多地', '各地',
  ]);
  const isCityLabel = (s) => {
    const x = String(s || '').trim();
    if (!x) return false;
    if (excludedCityTokens.has(x)) return false;
    if (/\d/.test(x)) return false;
    if (/(路|街|号|弄|层|栋|室|楼|广场|中心|大厦|园区|产业园|科技园|工业区|大道|胡同|里|座|单元)/.test(x)) return false;
    return true;
  };
  const cities = [...new Set(
    jobs.value
      .flatMap((job) => (Array.isArray(job.cities) ? job.cities : [job.city]))
      .filter(Boolean)
      .filter(isCityLabel),
  )];
  const industries = [...new Set(
    jobs.value
      .map((job) => String(job.industry || '').trim())
      .filter((industry) => industry && industry !== '未分类'),
  )].sort((a, b) => a.localeCompare(b, 'zh-CN'));
  const skillFrequency = new Map();

  jobs.value.forEach((job) => {
    job.skills.forEach((skill) => {
      skillFrequency.set(skill, (skillFrequency.get(skill) || 0) + 1);
    });
  });

  const skills = [...skillFrequency.entries()]
    .sort((a, b) => b[1] - a[1] || a[0].localeCompare(b[0], 'zh-CN'))
    .slice(0, 8)
    .map(([skill]) => skill);

  return [
    {
      label: '所属行业',
      key: 'industry',
      items: ['全部', ...industries],
    },
    {
      label: '工作城市',
      key: 'city',
      items: ['全国', ...cities],
    },
    {
      label: '技能方向',
      key: 'skill',
      items: ['不限', ...skills],
    },
    {
      label: '发布时间',
      key: 'publishTime',
      items: ['不限', '近7天', '近30天'],
    },
    {
      label: '新兴程度',
      key: 'emergingLevel',
      items: ['全部', '高新兴度'],
    },
  ];
});

const current = ref({
  id: '', title: '', salary: '', experience: '不限', education: '不限',
  skills: [], duties: [], requirements: [], company: '', industry: '', size: '', stage: '',
  city: '', cities: [], district: '', recruiter: '招聘负责人', position: '招聘负责人', time: '',
  introduction: '', companyIntro: '', location: '', source: '',
});

const expandedFilters = reactive({
  industry: false,
  city: false,
  skill: false,
  publishTime: false,
  emergingLevel: false,
});

const collapsedFilterLimits = {
  industry: 10,
  city: 14,
  skill: 8,
};

function filterLimit(filter) {
  return collapsedFilterLimits[filter.key] || filter.items.length;
}

function hasMoreFilterItems(filter) {
  return filter.items.length > filterLimit(filter);
}

function visibleFilterItems(filter) {
  if (expandedFilters[filter.key] || !hasMoreFilterItems(filter)) return filter.items;
  const visible = filter.items.slice(0, filterLimit(filter));
  const selectedItem = selected[filter.key];
  if (selectedItem && !visible.includes(selectedItem)) visible[visible.length - 1] = selectedItem;
  return visible;
}

watch(() => [current.value.id, current.value.sourceType], () => {
  loadSourceJobs(current.value);
  standardProfile.value = null;
  standardProfileOpen.value = false;
  standardProfileRequestId += 1;
}, { immediate: true });

function jobDeliveryKeys(job) {
  const keys = new Set();
  const id = Number(job?.id);
  if (job?.id !== undefined && job?.id !== null && job?.id !== '') keys.add(String(job.id));
  if (job?.sourceId !== undefined && job?.sourceId !== null && job?.sourceId !== '') keys.add(String(job.sourceId));
  if (Number.isFinite(id) && id >= ENTERPRISE_JOB_ID_OFFSET) keys.add(String(id - ENTERPRISE_JOB_ID_OFFSET));
  return keys;
}

const hasDeliveredCurrent = computed(() => {
  const currentKeys = jobDeliveryKeys(current.value);
  return deliveredJobKeys.value.some((key) => currentKeys.has(String(key)));
});
const canApplyCurrent = computed(() => Boolean(current.value.isEnterprisePublished));

function parseArray(value) {
  if (Array.isArray(value)) return value;
  if (!value) return [];
  try {
    const parsed = JSON.parse(value);
    if (Array.isArray(parsed)) return parsed;
  } catch {
    // 兼容旧数据中的分隔文本。
  }
  return String(value).split(/[,，、\n]/).map((item) => item.trim()).filter(Boolean);
}

const skillKeywordGroups = [
  ['Java', /\bjava\b|spring|spring\s*boot|mybatis|redis|mysql|微服务/i],
  ['Spring Boot', /spring\s*boot/i],
  ['MySQL', /\bmysql\b|数据库/i],
  ['Redis', /\bredis\b/i],
  ['Python', /\bpython\b/i],
  ['大模型', /大模型|llm|AIGC|生成式\s*AI/i],
  ['RAG', /\bRAG\b|检索增强|向量数据库/i],
  ['Prompt', /prompt|提示词/i],
  ['Agent', /agent|智能体/i],
  ['Vue', /\bvue\b|前端|typescript|javascript/i],
  ['TypeScript', /typescript|\bts\b/i],
  ['React', /\breact\b/i],
  ['数据分析', /数据分析|SQL|BI|Tableau|指标/i],
  ['机器学习', /机器学习|深度学习|TensorFlow|PyTorch|算法/i],
  ['自然语言处理', /自然语言处理|NLP|文本分析/i],
  ['计算机视觉', /计算机视觉|CV|图像识别/i],
  ['产品规划', /产品规划|需求分析|产品经理/i],
  ['云原生', /云原生|kubernetes|k8s|docker/i],
  ['可观测', /可观测|OpenTelemetry|日志|指标|链路追踪/i],
];

function resolveJobSkills(job) {
  const manualSkills = parseArray(job.tags);
  if (manualSkills.length) return manualSkills;

  const text = [job.title, job.jd, job.requirements, job.introduction]
    .filter(Boolean)
    .join('\n');
  return skillKeywordGroups
    .filter(([, pattern]) => pattern.test(text))
    .map(([skill]) => skill)
    .slice(0, 5);
}

function isHotJob(job, skills = []) {
  if (Number(job.emergingScore || 0) >= 80) return true;
  const text = [job.title, job.jd, job.requirements, job.tags, ...skills]
    .filter(Boolean)
    .join(' ');
  return /AI|人工智能|大模型|LLM|RAG|Agent|Java|算法|深度学习|机器学习|PyTorch|TensorFlow|云原生|Kubernetes|Docker/i.test(text);
}

const industryRules = [
  ['人工智能', /人工智能|大模型|LLM|AIGC|RAG|Agent|机器学习|深度学习/i],
  ['互联网与软件', /互联网|软件|前端|后端|Java|Vue|React|微服务|云原生/i],
  ['数据服务', /大数据|数据分析|数据开发|数据仓库|BI|Tableau|Spark|Flink/i],
  ['集成电路', /半导体|芯片|IC设计|FPGA|MEMS|版图/i],
  ['智能制造', /智能制造|工业互联网|自动化|机器人|生产线/i],
  ['金融科技', /金融|银行|证券|保险|量化|风控/i],
  ['医疗健康', /医疗|医药|健康|生物|临床/i],
  ['新能源', /新能源|光伏|储能|锂电|电池|风电/i],
  ['教育科技', /教育|在线学习|教学|培训/i],
];

function resolveIndustry(job, skills = []) {
  const explicit = String(job.industry || '').trim();
  if (explicit) return explicit;
  const text = [job.title, job.jd, job.requirements, job.introduction, job.tags, ...skills]
    .filter(Boolean)
    .join(' ');
  return industryRules.find(([, pattern]) => pattern.test(text))?.[0] || '未分类';
}

function parseDuties(value) {
  if (Array.isArray(value)) return value.map(String).map(cleanDuty).filter(Boolean);
  if (!value) return [];

  const text = String(value).trim();
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed)) {
      return parsed.map(String).map(cleanDuty).filter(Boolean);
    }
  } catch {
    // 兼容数据库中的普通文本职位描述。
  }

  const normalized = text
    .replace(/\r/g, '')
    .replace(/^\s*(?:工作职责|岗位职责|职位描述)\s*[:：]?\s*/i, '')
    .replace(/([；;。])\s*(?=\d+\s*[.、．])/g, '\n')
    .replace(/\n+\s*(?=\d+\s*[.、．])/g, '\n');

  let items = normalized
    .split(/\n+|(?=\d+\s*[.、．]\s*)/)
    .map(cleanDuty)
    .filter(Boolean);

  // 没有明确序号时，只按分号或换行分段，不按逗号拆句。
  if (items.length <= 1) {
    items = normalized.split(/[；;\n]+/).map(cleanDuty).filter(Boolean);
  }
  return [...new Set(items)];
}

function isMeaningfulDuty(value) {
  const text = String(value || '').trim();
  if (!text) return false;
  if (/^(null|undefined|none|暂无|无|空|未填写|待补充)$/i.test(text)) return false;
  if (/^[\[\]{}()（）【】<>《》,，、.。;；:：\-—_\s]+$/.test(text)) return false;
  return /[\u4e00-\u9fa5A-Za-z0-9]/.test(text);
}

function cleanDuty(value) {
  const text = String(value)
    .replace(/^\s*(?:工作职责|岗位职责|职位描述)\s*[:：]?\s*/i, '')
    .replace(/^\s*\d+\s*[.、．]\s*/, '')
    .replace(/^\s*[-•·]\s*/, '')
    .replace(/\s+/g, ' ')
    .replace(/[；;]\s*$/, '')
    .trim();
  return isMeaningfulDuty(text) ? text : '';
}

function normalizeJob(job) {
  const rawLocation = String(job.location || '').trim();
  const cityCandidates = [];
  const appendCity = (x) => {
    const s = String(x || '').trim();
    if (!s || s === '地点面议' || s.startsWith('面议')) return;
    if (/^(全国|北京|上海|广州|深圳|杭州|南京|苏州|无锡|合肥|武汉|成都|重庆|西安|郑州|济南|青岛|天津|长沙|福州|厦门|宁波|东莞|珠海|佛山|沈阳|大连|昆明|贵阳|南宁|南昌|太原|石家庄|呼和浩特|乌鲁木齐|兰州|西宁|银川|拉萨|海口|三亚)$/.test(s)) {
      if (!cityCandidates.includes(s)) cityCandidates.push(s);
      return;
    }
    const m = s.match(/(北京|上海|广州|深圳|杭州|南京|苏州|无锡|合肥|武汉|成都|重庆|西安|郑州|济南|青岛|天津|长沙|福州|厦门|宁波|东莞|珠海|佛山|沈阳|大连|昆明|贵阳|南宁|南昌|太原|石家庄|呼和浩特|乌鲁木齐|兰州|西宁|银川|拉萨|海口|三亚)/);
    if (m && !cityCandidates.includes(m[1])) cityCandidates.push(m[1]);
  };
  appendCity(job.city);
  if (rawLocation) {
    rawLocation.split(/[-—·,，\s]+/).filter(Boolean).forEach(appendCity);
  }
  const city = cityCandidates[0] || '';
  const district = '';
  const publishDate = job.publishDate || job.createTime || '';
  // 只有后端明确标记的 ent_job 岗位允许投递，判定唯一归属在 utils/matchDisplay。
  const isEnterprisePublished = resolveEnterprisePublished(job);
  const skills = resolveJobSkills(job);
  const industry = resolveIndustry(job, skills);
  return {
    id: job.id,
    emergingScore: Number(job.emergingScore || 0),
    hot: isHotJob(job, skills),
    title: job.title || '未命名岗位',
    salary: job.salary || '薪资面议',
    skills,
    company: job.company || '企业',
    industry,
    size: '',
    stage: '',
    city: city || '地点面议',
    cities: cityCandidates,
    district,
    recruiter: '招聘负责人',
    position: '招聘负责人',
    time: publishDate,
    publishDate,
    duties: parseDuties(job.jd || job.requirements),
    // --- 新增：负责人新模板需要的新字段 ---
    requirements: parseDuties(job.requirements),
    introduction: String(job.introduction || '').trim(),
    companyIntro: String(job.companyIntro || '').trim(),
    location: rawLocation,
    source: job.source || '',
    sourceId: job.sourceId,
    sourceType: job.sourceType || '',
    enterprisePublished: isEnterprisePublished,
    isEnterprisePublished,
  };
}

async function loadJobs() {
  try {
    const response = await listApprovedJobs();
    jobs.value = (response.rows || []).map(normalizeJob);
    current.value = jobs.value[0] || current.value;
    await selectJobFromRoute(route.query.jobId);
  } catch {
    jobs.value = [];
    ElMessage.error('岗位列表加载失败，请稍后重试');
  }
}

onMounted(() => {
  refreshDeliveredJobs();
  loadJobs();
});

/**
 * 根据页面查询参数选中对应岗位并展示详情。
 * @returns {void} 更新当前选中的岗位。
 */
/**
 * 根据路由中的岗位编号选中岗位，并将岗位详情移动到可视区域。
 * @param {string|string[]|undefined} jobId 路由携带的岗位编号。
 * @returns {Promise<void>} 岗位选中和页面定位完成后结束。
 */
async function selectJobFromRoute(jobId) {
  const selectedJob = jobs.value.find((job) => String(job.id) === String(jobId));
  if (!selectedJob) return;

  current.value = selectedJob;
  if (['profile-beta', 'personality'].includes(String(route.query.from || ''))) return;

  await nextTick();
  detailPanelRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

watch(
  () => route.query.jobId,
  (jobId) => {
    selectJobFromRoute(jobId);
  },
  { immediate: true },
);

/**
 * 根据关键字和筛选条件过滤职位列表
 * @returns {Array} 过滤后的职位数组
 */
const filteredJobs = computed(() => {
  const result = jobs.value.filter((j) => {
    const keywordMatch = (
      !keyword.value ||
      [j.title, j.company, j.industry, ...j.skills]
        .join('')
        .toLowerCase()
        .includes(keyword.value.toLowerCase())
    );
    const industryMatch = (
      selected.industry === '全部' || j.industry === selected.industry
    );
    const cityMatch = (
      selected.city === '全国'
      || j.city === selected.city
      || (Array.isArray(j.cities) && j.cities.includes(selected.city))
    );
    const skillMatch = (
      selected.skill === '不限' || j.skills.includes(selected.skill)
    );
    const publishDate = j.publishDate ? new Date(j.publishDate).getTime() : Number.NaN;
    const elapsedDays = (Date.now() - publishDate) / (24 * 60 * 60 * 1000);
    const publishTimeMatch = (
      selected.publishTime === '不限'
      || (selected.publishTime === '近7天' && elapsedDays >= 0 && elapsedDays <= 7)
      || (selected.publishTime === '近30天' && elapsedDays >= 0 && elapsedDays <= 30)
    );
    const emergingLevelMatch = (
      selected.emergingLevel === '全部' || j.hot
    );

    return keywordMatch && industryMatch && cityMatch && skillMatch && publishTimeMatch && emergingLevelMatch;
  });

  const recommendationSources = ['profile-beta', 'personality'];
  const isRecommendationEntry = recommendationSources.includes(String(route.query.from || ''));

  function parseSalary(value) {
    if (!value || value === '薪资面议' || value === '未披露') return -1;
    const match = String(value).match(/(\d+(?:\.\d+)?)\s*[-~至到]\s*(\d+(?:\.\d+)?)/);
    if (!match) return -1;
    const low = Number(match[1]);
    const high = Number(match[2]);
    return (low + high) / 2;
  }

  function priorityCompare(a, b) {
    const aPublished = a.isEnterprisePublished ? 1 : 0;
    const bPublished = b.isEnterprisePublished ? 1 : 0;
    return bPublished - aPublished;
  }

  if (sort.value === '最新发布') {
    return [...result].sort((a, b) => {
      const priority = priorityCompare(a, b);
      if (priority !== 0) return priority;
      const aTime = a.publishDate ? new Date(a.publishDate).getTime() : 0;
      const bTime = b.publishDate ? new Date(b.publishDate).getTime() : 0;
      return bTime - aTime || (b.id || 0) - (a.id || 0);
    });
  }

  if (sort.value === '薪资优先') {
    return [...result].sort((a, b) => {
      const priority = priorityCompare(a, b);
      if (priority !== 0) return priority;
      return parseSalary(b.salary) - parseSalary(a.salary);
    });
  }

  if (sort.value !== '推荐排序' || !isRecommendationEntry) {
    return [...result].sort((a, b) => {
      const priority = priorityCompare(a, b);
      if (priority !== 0) return priority;
      const aTime = a.publishDate ? new Date(a.publishDate).getTime() : 0;
      const bTime = b.publishDate ? new Date(b.publishDate).getTime() : 0;
      const scoreDiff = (b.emergingScore || 0) - (a.emergingScore || 0);
      if (Math.abs(scoreDiff) >= 10) return scoreDiff;
      return bTime - aTime || (b.id || 0) - (a.id || 0);
    });
  }

  const rawOrder = Array.isArray(route.query.recommendationOrder)
    ? route.query.recommendationOrder[0]
    : route.query.recommendationOrder;
  const order = String(rawOrder || '')
    .split(',')
    .map((id) => id.trim())
    .filter(Boolean)
    .slice(0, route.query.from === 'personality' ? 6 : 9);
  if (!order.length) {
    return [...result].sort((a, b) => {
      const priority = priorityCompare(a, b);
      if (priority !== 0) return priority;
      const aTime = a.publishDate ? new Date(a.publishDate).getTime() : 0;
      const bTime = b.publishDate ? new Date(b.publishDate).getTime() : 0;
      return bTime - aTime || (b.id || 0) - (a.id || 0);
    });
  }

  const rank = new Map(order.map((id, index) => [id, index]));
  return result
    .map((job, index) => ({ job, index }))
    .sort((left, right) => {
      const leftRank = rank.get(String(left.job.id));
      const rightRank = rank.get(String(right.job.id));
      const leftRecommended = leftRank !== undefined;
      const rightRecommended = rightRank !== undefined;
      const priority = priorityCompare(left.job, right.job);

      if (leftRecommended && rightRecommended) {
        if (priority !== 0) return priority;
        return leftRank - rightRank;
      }
      if (leftRecommended) return -1;
      if (rightRecommended) return 1;
      if (priority !== 0) return priority;
      return left.index - right.index;
    })
    .map(({ job }) => job);
});

/**
 * 发起与招聘方的一键沟通
 */
const contact = () => {
  ElMessage.success(`已向 ${current.value.recruiter} 发起沟通`);
};

/**
 * 打开简历投递弹窗，加载“我的简历”列表。
 */
const apply = async () => {
  if (!canApplyCurrent.value) {
    ElMessage.warning('该岗位尚未由企业端发布，暂不支持投递简历');
    return;
  }
  applyDialogVisible.value = true;
  if (!resumeOptions.value.length) await loadResumeOptions();
};

async function refreshDeliveredJobs() {
  try {
    const response = await listBackendResumeDeliveries();
    const rows = Array.isArray(response?.data) ? response.data : [];
    deliveredJobKeys.value = [...new Set(rows.flatMap((item) => {
      const keys = [];
      const applyJobId = Number(item.applyJobId);
      if (item.applyJobId !== undefined && item.applyJobId !== null && item.applyJobId !== '') {
        keys.push(String(item.applyJobId));
      }
      if (Number.isFinite(applyJobId)) {
        keys.push(String(applyJobId + ENTERPRISE_JOB_SYNTHETIC_OFFSET));
      }
      return keys;
    }))];
  } catch {
    deliveredJobKeys.value = [];
  }
}

async function loadResumeOptions() {
  resumesLoading.value = true;
  try {
    const response = await listCandidateResumes();
    const rows = Array.isArray(response?.data) ? response.data : [];
    resumeOptions.value = rows.map(normalizeDeliveryResume);
    selectedResumeId.value = resumeOptions.value[0]?.id || '';
  } catch {
    resumeOptions.value = [];
    selectedResumeId.value = '';
    ElMessage.error('我的简历加载失败，请稍后重试');
  } finally {
    resumesLoading.value = false;
  }
}

async function confirmApply() {
  if (!canApplyCurrent.value) {
    applyDialogVisible.value = false;
    ElMessage.warning('该岗位尚未由企业端发布，暂不支持投递简历');
    return;
  }
  const resume = resumeOptions.value.find((item) => item.id === selectedResumeId.value);
  if (!resume) {
    ElMessage.warning('请先选择一份简历');
    return;
  }

  submittingApplication.value = true;
  const wasDelivered = hasDeliveredCurrent.value;
  try {
    await submitResumeDelivery({ job: current.value, resume });
    await refreshDeliveredJobs();
    applyDialogVisible.value = false;
    ElMessage.success(wasDelivered ? '再次投递成功，企业端人才管理已更新' : '投递成功，企业端人才管理已收到该简历');
  } finally {
    submittingApplication.value = false;
  }
}

function goCreateResume() {
  router.push({
    path: '/candidate/resume-intent',
    query: { job: current.value.title, city: current.value.city },
  });
}

/**
 * 跳转到人岗匹配页面
 */
const parseJob = () => {
  router.push({
    path: '/candidate/jobParse',
    query: {
      jobId: current.value.id,
      job: current.value.title,
      city: current.value.city,
      company: current.value.company,
      salary: current.value.salary,
      industry: current.value.industry,
      skills: current.value.skills.join('|'),
      duties: JSON.stringify(current.value.duties),
    },
  });
};

/**
 * 将当前岗位的核心信息复制到剪贴板，方便转发或保存。
 * @returns {Promise<void>} 复制完成后结束。
 */
async function copyJobDetail() {
  const job = current.value;
  const detail = [
    job.salary && job.salary !== '未披露'
      ? `${job.title}｜${job.salary}`
      : job.title,
    `公司：${job.company || '未公开'}`,
    `地点：${job.city} ${job.district}`,
    `技能：${job.skills.join('、')}`,
    '职位描述：',
    ...job.duties.map((duty, index) => `${index + 1}. ${duty}`),
  ].join('\n');

  try {
    await navigator.clipboard.writeText(detail);
    ElMessage.success('岗位详情已复制');
  } catch {
    const textarea = document.createElement('textarea');
    textarea.value = detail;
    textarea.style.position = 'fixed';
    textarea.style.opacity = '0';
    document.body.appendChild(textarea);
    textarea.select();
    document.execCommand('copy');
    textarea.remove();
    ElMessage.success('岗位详情已复制');
  }
}
</script>

<style scoped>
.jobs-page {
  min-height: 100vh;
  background: #f5f7f8;
  color: #263e49;
}

.search-area {
  background: #fff;
  padding: 24px max(24px, calc((100% - 1240px) / 2));
  border-bottom: 1px solid #e8edef;
}

.search-box {
  max-width: 780px;
  height: 48px;
  border: 2px solid #19a0ae;
  border-radius: 9px;
  display: flex;
  align-items: center;
  overflow: hidden;
}

.search-box i {
  margin: 0 14px;
  color: #7d929a;
}

.search-box input {
  border: 0;
  outline: 0;
  flex: 1;
  font-size: 15px;
}

.search-box button {
  height: 100%;
  width: 100px;
  border: 0;
  background: #16a0ae;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
}

.hot {
  font-size: 12px;
  color: #82949c;
  margin-top: 10px;
}

.hot span {
  margin-left: 12px;
  color: #0b8392;
  cursor: pointer;
}

.forecast-strip {
  display: flex;
  align-items: stretch;
  gap: 8px;
  max-width: 1120px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #e8edef;
}

.forecast-label {
  display: grid;
  grid-template-columns: 20px auto;
  align-content: center;
  min-width: 190px;
  padding-right: 10px;
}

.forecast-label i {
  grid-row: 1 / 3;
  align-self: center;
  color: #d18a20;
}

.forecast-label span {
  color: #28505c;
  font-size: 13px;
  font-weight: 800;
}

.forecast-label small {
  color: #809198;
  font-size: 11px;
}

.forecast-strip > button {
  position: relative;
  display: grid;
  min-width: 155px;
  padding: 9px 34px 9px 11px;
  text-align: left;
  border: 1px solid #dce8ea;
  border-radius: 6px;
  color: #244a55;
  background: #f8fbfb;
  cursor: pointer;
}

.forecast-strip > button:hover {
  border-color: #79bdc5;
  background: #f0f9fa;
}

.forecast-strip button span {
  color: #7d9198;
  font-size: 10px;
}

.forecast-strip button b {
  margin-top: 3px;
  font-size: 12px;
}

.forecast-strip button em {
  position: absolute;
  top: 9px;
  right: 9px;
  color: #14845e;
  font-size: 11px;
  font-style: normal;
  font-weight: 800;
}

.forecast-strip .view-evolution {
  display: flex;
  min-width: 130px;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 9px 11px;
  color: #fff;
  background: #17677d;
  border-color: #17677d;
  font-weight: 700;
}

.forecast-strip .view-evolution:hover {
  color: #fff;
  background: #12586a;
  border-color: #12586a;
}

.filter-area {
  max-width: 1280px;
  margin: 14px auto 0;
  background: #fff;
  border-radius: 10px;
  padding: 12px 20px;
}

.filter-row {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  padding: 9px 0;
}

.filter-row b {
  flex: 0 0 78px;
  padding-top: 7px;
  font-size: 13px;
  line-height: 20px;
}

.filter-options {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 7px;
}

.filter-row button {
  flex: 0 0 auto;
  border: 0;
  background: none;
  color: #647984;
  padding: 7px 12px;
  border-radius: 8px;
  line-height: 20px;
  white-space: nowrap;
  cursor: pointer;
  transition: color .18s ease, background-color .18s ease;
}

.filter-row button:hover {
  background: #f1f8f9;
  color: #087f8c;
}

.filter-row button.active {
  background: #e6f7f8;
  color: #078493;
  font-weight: 600;
}

.filter-row button.filter-more {
  color: #168b97;
  background: #f3f9fa;
}

.filter-more i {
  margin-left: 4px;
  font-size: 10px;
  transition: transform .18s ease;
}

.filter-more i.open {
  transform: rotate(180deg);
}

.filter-row--industry {
  padding-bottom: 11px;
  border-bottom: 1px solid #edf3f4;
}

.job-layout {
  max-width: 1280px;
  margin: 14px auto 50px;
  display: grid;
  grid-template-columns: 470px 1fr;
  gap: 14px;
  align-items: start;
  height: calc(100vh - 180px);
  min-height: 720px;
}

.list-panel,
.detail-panel {
  background: #fff;
  border-radius: 11px;
  box-shadow: 0 3px 14px #173e4912;
  min-height: 0;
}

.list-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.list-panel > header {
  height: 50px;
  padding: 0 18px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #edf1f2;
}

.list-panel > header span {
  font-size: 12px;
  color: #83959c;
  margin-left: 10px;
}

.list-panel select {
  margin-left: auto;
  border: 0;
  color: #6e8189;
}

.job-list article {
  padding: 18px;
  border-bottom: 1px solid #edf1f2;
  cursor: pointer;
  border-left: 3px solid transparent;
}

.job-list {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: #b8cbd2 transparent;
}

.job-list::-webkit-scrollbar,
.detail-panel::-webkit-scrollbar {
  width: 7px;
}

.job-list::-webkit-scrollbar-thumb,
.detail-panel::-webkit-scrollbar-thumb {
  border-radius: 10px;
  background: #b8cbd2;
}

.job-list::-webkit-scrollbar-track,
.detail-panel::-webkit-scrollbar-track {
  background: transparent;
}

.job-list article:hover,
.job-list article.active {
  background: #f1fafb;
  border-left-color: #16a0ae;
}

.job-title {
  display: flex;
  justify-content: space-between;
}

.job-title h2 {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 17px;
  margin: 0;
  font-weight: 700;
}

.enterprise-job-badge {
  display: inline-flex;
  align-items: center;
  flex: 0 0 auto;
  padding: 3px 7px;
  border: 1px solid #b7e4d5;
  border-radius: 5px;
  background: #effbf6;
  color: #168568;
  font-size: 10px;
  font-weight: 700;
  line-height: 1.2;
  white-space: nowrap;
}

.enterprise-job-badge--detail {
  padding: 4px 8px;
  font-size: 11px;
}

.job-list .company > span {
  font-weight: 400;
  color: #1f323a;
}

.hot-job-mark {
  display: inline-flex;
  align-items: center;
  width: auto;
  height: auto;
  color: #ff8a00;
  background: none;
  border: 0;
  box-shadow: none;
}

.hot-job-mark i {
  font-size: 17px;
  filter: drop-shadow(0 2px 2px rgba(255, 104, 0, .14));
}

.detail-head h1 {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hot-job-mark.detail-hot {
  width: auto;
  height: auto;
  padding: 0;
}

.job-title strong,
.detail-head strong {
  color: #f06436;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 12px 0;
}

.tags span,
.skill-tags span {
  flex: 0 0 auto;
  padding: 5px 8px;
  background: #f0f4f5;
  border-radius: 5px;
  font-size: 11px;
  line-height: 20px;
  white-space: nowrap;
}

.company {
  display: flex;
  align-items: center;
  gap: 9px;
}

.logo {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background: #dff4f6;
  color: #078493;
  display: grid;
  place-items: center;
  font-weight: 800;
}

.company div {
  flex: 1;
}

.company small {
  display: block;
  color: #81939a;
  margin-top: 3px;
}

.company em {
  font-style: normal;
  color: #6d8189;
  font-size: 12px;
}

.job-list footer {
  display: flex;
  justify-content: space-between;
  margin-top: 13px;
  font-size: 11px;
  color: #8a9ba1;
}

.detail-panel {
  padding: 25px;
  height: 100%;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: #b8cbd2 transparent;
}

.detail-head {
  display: flex;
  justify-content: space-between;
  gap: 22px;
  align-items: flex-start;
  border-bottom: 1px solid #edf1f2;
  padding-bottom: 20px;
}

.detail-head > div:first-child {
  flex: 1;
  min-width: 0;
}

.detail-head h1 {
  margin: 0 0 8px;
  max-width: 100%;
  overflow: hidden;
  font-size: clamp(20px, 1.8vw, 27px);
  line-height: 1.2;
  word-break: break-word;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.detail-head p {
  color: #647a84;
}

.detail-actions {
  display: flex;
  flex: 0 0 auto;
  flex-wrap: nowrap;
  gap: 8px;
  align-items: center;
}

.detail-actions button {
  flex: 0 0 auto;
  min-width: 96px;
  padding: 11px 17px;
  border: 0;
  border-radius: 7px;
  background: #16a0ae;
  color: #fff;
  white-space: nowrap;
  cursor: pointer;
}

.detail-actions .chat {
  color: #078493;
  background: #e5f7f8;
}

.detail-actions .copy {
  color: #0e8297;
  background: #eef8f9;
}

.detail-actions .apply-btn.delivered {
  color: #0e8297;
  background: #eef8f9;
  box-shadow: inset 0 0 0 1px #ccecef;
}

.detail-actions .apply-btn.delivered:hover {
  background: #e2f5f7;
}

.detail-actions .apply-btn.disabled,
.detail-actions button:disabled {
  color: #8797a0;
  background: #edf1f3;
  cursor: not-allowed;
  box-shadow: none;
}

.recruiter {
  display: flex;
  gap: 11px;
  align-items: center;
  padding: 18px 0;
  border-bottom: 1px solid #edf1f2;
}

.recruiter > span {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: #17677d;
  color: #fff;
}

.recruiter p {
  margin: 4px 0 0;
  color: #799099;
  font-size: 12px;
}

.detail-panel .source-jobs {
  padding: 14px 0;
  border-bottom: 1px solid #edf1f2;
}

.source-jobs-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 13px 15px;
  border-radius: 10px;
  background: #f1f8f9;
}

.source-jobs-heading b {
  font-size: 16px;
}

.source-jobs-heading small,
.source-job-name small,
.source-jobs-state {
  color: #718992;
}

.source-jobs-list {
  display: grid;
  gap: 8px;
  margin-top: 9px;
}

.source-jobs-state {
  margin: 8px 4px;
  font-size: 13px;
}

.source-job-item {
  border: 1px solid #d9eef1;
  border-radius: 9px;
  background: #f1f9fa;
  color: #173e49;
  cursor: pointer;
  transition: background-color .18s ease, border-color .18s ease;
}

.source-job-card {
  display: grid;
  grid-template-columns: 28px minmax(0, 1fr) auto 14px;
  align-items: center;
  gap: 10px;
  padding: 13px 14px;
}

.source-job-item:hover {
  background: #eaf6f8;
}

.source-job-item.selected {
  background: #e7f5f7;
  border-color: #bfe4e8;
}

.source-job-card > .fa-check {
  color: #1597a4;
  opacity: 0;
}

.source-job-item.selected .source-job-card > .fa-check {
  opacity: 1;
}

.source-job-index {
  width: 27px;
  height: 27px;
  display: grid;
  place-items: center;
  border-radius: 7px;
  background: #e7f6f7;
  color: #078493;
  font-size: 12px;
  font-weight: 700;
}

.source-job-name {
  min-width: 0;
  display: grid;
  gap: 3px;
}

.source-job-name b,
.source-job-name small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.source-job-name b {
  font-size: 14px;
}

.source-job-name small,
.source-job-salary {
  font-size: 12px;
}

.source-job-name small {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 12px;
}

.source-job-name a {
  color: #078493;
  text-decoration: none;
}

.source-job-salary {
  color: #d86842;
  font-weight: 700;
}


.detail-panel section {
  padding-top: 14px;
}

.detail-panel h2 {
  font-size: 17px;
}

.standard-profile-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  cursor: pointer;
  user-select: none;
}

.standard-profile-head small {
  color: #2b7a8f;
  font-size: 13px;
  font-weight: 600;
}

.standard-profile-state {
  margin: 8px 4px;
  color: #7c8f98;
  font-size: 13px;
}

.standard-profile-bonus {
  margin: 10px 0;
  color: #536b75;
  font-size: 14px;
}

.detail-panel li {
  line-height: 1.9;
  color: #536b75;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.company-card {
  display: flex;
  gap: 11px;
  align-items: center;
}

.logo.large {
  width: 48px;
  height: 48px;
}

.company-card h3,
.company-card p {
  margin: 3px;
}

.company-desc {
  color: #657b85;
  line-height: 1.7;
}

.map {
  height: 80px;
  background: #e8f4f5;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #3f6874;
}

:deep(.resume-apply-dialog) {
  border-radius: 10px;
}

.apply-target-card {
  padding: 14px 16px;
  margin-bottom: 16px;
  border: 1px solid #dcecef;
  border-radius: 8px;
  background: linear-gradient(135deg, #f5fcfd 0%, #ffffff 72%);
}

.apply-target-card span {
  display: block;
  margin-bottom: 6px;
  color: #7a929b;
  font-size: 12px;
}

.apply-target-card strong {
  color: #173f4a;
  font-size: 18px;
}

.apply-target-card p {
  margin: 6px 0 0;
  color: #647a84;
}

.resume-pick-list {
  display: grid;
  gap: 10px;
  max-height: 420px;
  overflow: auto;
  padding-right: 4px;
}

.resume-pick-card {
  display: grid;
  grid-template-columns: 44px 1fr 22px;
  gap: 12px;
  align-items: center;
  padding: 13px;
  border: 1px solid #e3ecef;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.resume-pick-card:hover,
.resume-pick-card.active {
  border-color: #16a0ae;
  box-shadow: 0 10px 24px rgba(22, 160, 174, 0.12);
  transform: translateY(-1px);
}

.resume-pick-icon {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: #0f91a1;
  background: #e8f7f9;
}

.resume-pick-title {
  display: flex;
  gap: 8px;
  align-items: center;
  min-width: 0;
}

.resume-pick-title strong {
  overflow: hidden;
  color: #173f4a;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resume-pick-title span,
.resume-pick-meta span {
  flex: 0 0 auto;
  padding: 3px 7px;
  border-radius: 6px;
  color: #0e8297;
  font-size: 12px;
  background: #eef8f9;
}

.resume-pick-main p {
  margin: 6px 0 8px;
  color: #657b85;
  font-size: 13px;
}

.resume-pick-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.resume-pick-check {
  color: #d2dde1;
}

.resume-pick-card.active .resume-pick-check {
  color: #16a0ae;
}

@media (max-width: 900px) {
  .forecast-strip {
    overflow-x: auto;
  }

  .forecast-label {
    min-width: 170px;
  }

  .job-layout {
    grid-template-columns: 1fr;
    margin: 12px;
    height: auto;
  }

  .list-panel,
  .detail-panel {
    height: 760px;
  }

  .filter-area {
    margin: 12px;
  }

  .filter-row {
    overflow: auto;
  }
}
</style>
