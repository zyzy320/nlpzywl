<template>
  <div class="target-job-page">
    <CandidateNavbar />

    <main class="target-job-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>目标岗位选择</h1>
          <p>筛选岗位并选择目标岗位，系统将进行人岗匹配分析</p>
        </div>

        <div class="step-nav">
          <div class="step-nav__item">
            <span class="step-nav__number">1</span>
            <span class="step-nav__label">岗位上传</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">2</span>
            <span class="step-nav__label">人岗匹配</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item step-nav__item--active">
            <span class="step-nav__number">3</span>
            <span class="step-nav__label">目标岗位选择</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">4</span>
            <span class="step-nav__label">人岗匹配</span>
          </div>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="search-filter">
            <div class="search-filter__input-group">
              <div class="search-filter__input-wrapper">
                <i class="fas fa-search search-filter__icon"></i>
                <input
                  v-model="filters.keyword"
                  type="text"
                  class="search-filter__input"
                  placeholder="搜索岗位名称、技能关键词..."
                  @keyup.enter="handleSearch"
                />
              </div>
              <button class="search-filter__btn" @click="handleSearch">
                <i class="fas fa-search"></i>
                搜索
              </button>
            </div>

            <div class="search-filter__options">
              <div class="search-filter__option">
                <label class="search-filter__label">技术领域</label>
                <el-select
                  v-model="filters.techDomain"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option
                    v-for="option in techDomainOptions"
                    :key="option"
                    :label="option"
                    :value="option"
                  />
                </el-select>
              </div>

              <div class="search-filter__option">
                <label class="search-filter__label">行业</label>
                <el-select
                  v-model="filters.industry"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option
                    v-for="option in industryOptions"
                    :key="option"
                    :label="option"
                    :value="option"
                  />
                </el-select>
              </div>

              <div class="search-filter__option">
                <label class="search-filter__label">岗位级别</label>
                <el-select
                  v-model="filters.level"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option
                    v-for="option in levelOptions"
                    :key="option"
                    :label="option"
                    :value="option"
                  />
                </el-select>
              </div>

              <div class="search-filter__option">
                <label class="search-filter__label">工作地点</label>
                <el-select
                  v-model="filters.location"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option
                    v-for="option in locationOptions"
                    :key="option"
                    :label="option"
                    :value="option"
                  />
                </el-select>
              </div>

              <div class="search-filter__option">
                <label class="search-filter__label">新兴岗位</label>
                <el-select
                  v-model="filters.isEmerging"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option label="新兴岗位" :value="true" />
                  <el-option label="既有岗位" :value="false" />
                </el-select>
              </div>

              <div class="search-filter__option">
                <label class="search-filter__label">匹配度</label>
                <el-select
                  v-model="filters.matchRange"
                  placeholder="全部"
                  class="search-filter__select"
                  @change="handleFilterChange"
                >
                  <el-option
                    v-for="option in matchRangeOptions"
                    :key="option.label"
                    :label="option.label"
                    :value="option.value"
                  />
                </el-select>
              </div>

              <button class="search-filter__reset" @click="handleReset">
                <i class="fas fa-rotate-right"></i>
                重置
              </button>
            </div>
          </div>

          <div class="job-list">
            <div class="job-list__header">
              <h2>岗位列表</h2>
              <span class="job-list__count">共 {{ filteredJobs.length }} 个岗位</span>
            </div>

            <div v-if="loading" class="loading-state">
              <i class="fas fa-spinner fa-spin"></i>
              <span>加载中...</span>
            </div>

            <div v-else-if="filteredJobs.length === 0" class="empty-state">
              <i class="fas fa-search"></i>
              <p>未找到匹配的岗位</p>
              <button @click="handleReset">重置筛选条件</button>
            </div>

            <div v-else class="job-card-grid">
              <div
                v-for="job in displayJobs"
                :key="job.id"
                class="job-card"
                :class="{ 'job-card--selected': isJobSelected(job.id) }"
              >
                <div class="job-card__header">
                  <div class="job-card__title-wrapper">
                    <h3 class="job-card__title">{{ job.name }}</h3>
                    <span v-if="job.isEmerging" class="job-card__emerging-badge">
                      <i class="fas fa-flame"></i>
                      新兴岗位
                    </span>
                  </div>
                  <div class="job-card__score">
                    <span class="job-card__score-value">{{ job.matchScore }}</span>
                    <span class="job-card__score-unit">%</span>
                  </div>
                </div>

                <div class="job-card__meta">
                  <span class="job-card__meta-item">
                    <i class="fas fa-layer-group"></i>
                    {{ job.level }}
                  </span>
                  <span class="job-card__meta-item">
                    <i class="fas fa-building"></i>
                    {{ job.industry }}
                  </span>
                  <span class="job-card__meta-item">
                    <i class="fas fa-map-marker"></i>
                    {{ job.location }}
                  </span>
                </div>

                <div class="job-card__skills">
                  <span
                    v-for="skill in job.skills"
                    :key="skill"
                    class="job-card__skill-tag"
                  >
                    {{ skill }}
                  </span>
                </div>

                <div class="job-card__trend">
                  <i class="fas fa-trending-up"></i>
                  <span>招聘涨幅 {{ job.trend }}</span>
                </div>

                <div class="job-card__description">{{ job.description }}</div>

                <div class="job-card__actions">
                  <button class="job-card__btn job-card__btn--primary" @click="handleViewJob(job)">
                    <i class="fas fa-eye"></i>
                    查看详情
                  </button>
                  <button
                    class="job-card__btn job-card__btn--secondary"
                    @click="handleSelectJob(job)"
                    :class="{ 'job-card__btn--selected': isJobSelected(job.id) }"
                  >
                    <i v-if="isJobSelected(job.id)" class="fas fa-check"></i>
                    <i v-else class="fas fa-star"></i>
                    {{ isJobSelected(job.id) ? '已选目标岗位' : '设为目标岗位' }}
                  </button>
                </div>
              </div>
            </div>

            <div v-if="hasMore && !loading" class="load-more">
              <button @click="loadMoreJobs">
                <i class="fas fa-chevron-down"></i>
                加载更多
              </button>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="selected-jobs-bar">
            <div class="selected-jobs-bar__header">
              <h3>已选目标岗位</h3>
              <span class="selected-jobs-bar__count">{{ selectedJobs.length }} / 3</span>
            </div>

            <div v-if="selectedJobs.length === 0" class="selected-jobs-bar__empty">
              <i class="fas fa-star"></i>
              <p>请选择目标岗位（1个主目标+最多2个备选）</p>
            </div>

            <div v-else class="selected-jobs-bar__list">
              <div
                v-for="(job, index) in selectedJobs"
                :key="job.id"
                class="selected-jobs-bar__item"
                :class="{
                  'selected-jobs-bar__item--primary': index === 0,
                  'selected-jobs-bar__item--alternate': index > 0
                }"
              >
                <div class="selected-jobs-bar__badge">
                  {{ index === 0 ? '主目标' : `备选${index}` }}
                </div>
                
                <div class="selected-jobs-bar__content">
                  <h4>{{ job.name }}</h4>
                  <p>{{ job.industry }} · {{ job.level }}</p>
                  <div class="selected-jobs-bar__score">
                    <span class="selected-jobs-bar__score-value">{{ job.matchScore }}%</span>
                    <span class="selected-jobs-bar__score-label">匹配度</span>
                  </div>
                </div>

                <div class="selected-jobs-bar__actions">
                  <button
                    v-if="index > 0"
                    class="selected-jobs-bar__btn selected-jobs-bar__btn--promote"
                    @click="handlePromoteJob(job)"
                  >
                    <i class="fas fa-arrow-up"></i>
                    设为主目标
                  </button>
                  <button
                    class="selected-jobs-bar__btn selected-jobs-bar__btn--remove"
                    @click="handleRemoveJob(job)"
                  >
                    <i class="fas fa-times"></i>
                  </button>
                </div>
              </div>
            </div>

            <div class="selected-jobs-bar__footer">
              <button
                class="selected-jobs-bar__match-btn"
                :class="{ 'selected-jobs-bar__match-btn--disabled': selectedJobs.length === 0 }"
                @click="handleStartMatching"
                :disabled="selectedJobs.length === 0"
              >
                <i class="fas fa-rocket"></i>
                开始匹配
              </button>
            </div>
          </div>

          <div class="tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              选择提示
            </h3>
            <ul>
              <li>选择1个主目标岗位，最多2个备选岗位</li>
              <li>匹配度高的岗位优先考虑</li>
              <li>新兴岗位具有较好的发展潜力</li>
              <li>点击"开始匹配"进入分析页面</li>
            </ul>
          </div>
        </div>
      </section>

      <el-drawer
        v-model="drawerVisible"
        title="岗位详情"
        :size="560"
        class="job-detail-drawer"
        @close="drawerVisible = false"
      >
        <div v-if="currentJob" class="job-detail">
          <div class="job-detail__header">
            <div class="job-detail__title-wrapper">
              <h2 class="job-detail__title">{{ currentJob.name }}</h2>
              <span v-if="currentJob.isEmerging" class="job-detail__emerging-badge">
                <i class="fas fa-flame"></i>
                新兴岗位
              </span>
            </div>
            <div class="job-detail__type">{{ currentJob.type }}</div>
          </div>

          <div class="job-detail__score-card">
            <div class="job-detail__score-value">{{ currentJob.matchScore }}%</div>
            <div class="job-detail__score-label">人岗匹配度</div>
            <el-progress :percentage="currentJob.matchScore" :stroke-width="12" />
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">基本信息</h3>
            <div class="job-detail__info-grid">
              <div class="job-detail__info-item">
                <i class="fas fa-layer-group"></i>
                <span>岗位级别</span>
                <span class="job-detail__info-value">{{ currentJob.level }}</span>
              </div>
              <div class="job-detail__info-item">
                <i class="fas fa-building"></i>
                <span>所属行业</span>
                <span class="job-detail__info-value">{{ currentJob.industry }}</span>
              </div>
              <div class="job-detail__info-item">
                <i class="fas fa-map-marker"></i>
                <span>工作地点</span>
                <span class="job-detail__info-value">{{ currentJob.location }}</span>
              </div>
              <div class="job-detail__info-item">
                <i class="fas fa-briefcase"></i>
                <span>工作经验</span>
                <span class="job-detail__info-value">{{ currentJob.experience }}</span>
              </div>
              <div class="job-detail__info-item">
                <i class="fas fa-graduation-cap"></i>
                <span>学历要求</span>
                <span class="job-detail__info-value">{{ currentJob.education }}</span>
              </div>
              <div class="job-detail__info-item">
                <i class="fas fa-trending-up"></i>
                <span>招聘涨幅</span>
                <span class="job-detail__info-value">{{ currentJob.trend }}</span>
              </div>
            </div>
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">岗位简介</h3>
            <p class="job-detail__description">{{ currentJob.description }}</p>
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">核心职责</h3>
            <ul class="job-detail__list">
              <li v-for="(item, index) in currentJob.responsibilities" :key="index">
                <i class="fas fa-check-circle"></i>
                {{ item }}
              </li>
            </ul>
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">技能要求</h3>
            <div class="job-detail__skills">
              <span
                v-for="skill in currentJob.skills"
                :key="skill"
                class="job-detail__skill-tag"
              >
                {{ skill }}
              </span>
            </div>
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">技术栈</h3>
            <div class="job-detail__tech-stack">
              <span
                v-for="tech in currentJob.techStack"
                :key="tech"
                class="job-detail__tech-tag"
              >
                {{ tech }}
              </span>
            </div>
          </div>

          <div class="job-detail__footer">
            <button class="job-detail__btn job-detail__btn--primary" @click="handleSelectJobFromDrawer(currentJob)">
              <i class="fas fa-star"></i>
              选择岗位
            </button>
            <button class="job-detail__btn job-detail__btn--secondary" @click="drawerVisible = false">
              关闭
            </button>
          </div>
        </div>
      </el-drawer>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()

const jobs = ref([
  { id: 1001, name: 'Java开发工程师', level: '中级', industry: '互联网', type: '既有岗位', matchScore: 82, trend: '+18%', skills: ['Java', 'Spring Boot', 'MySQL', 'Redis'], isEmerging: false, location: '北京', experience: '3-5年', education: '本科', description: '负责核心业务系统的后端开发，参与架构设计和技术选型。', responsibilities: ['负责后端服务开发和维护', '参与技术方案设计', '优化系统性能', '指导初级工程师'], techStack: ['Java 8+', 'Spring Boot', 'MySQL', 'Redis', 'RabbitMQ'] },
  { id: 1002, name: 'AI智能体开发工程师', level: '初级/中级', industry: '人工智能', type: '新兴岗位', matchScore: 68, trend: '+42%', skills: ['Python', '大模型', 'RAG', 'Agent'], isEmerging: true, location: '上海', experience: '1-3年', education: '硕士', description: '负责AI智能体产品的技术研发，包括大模型应用、RAG系统构建等。', responsibilities: ['设计和实现AI智能体架构', '开发RAG检索系统', '优化大模型调用策略', '参与产品迭代'], techStack: ['Python', 'LangChain', 'LLM', 'Vector DB', 'FastAPI'] },
  { id: 1003, name: '前端开发工程师', level: '中级', industry: '互联网', type: '既有岗位', matchScore: 75, trend: '+12%', skills: ['Vue', 'React', 'TypeScript', 'Webpack'], isEmerging: false, location: '深圳', experience: '2-4年', education: '本科', description: '负责公司核心产品的前端开发，构建高性能、可扩展的用户界面。', responsibilities: ['开发和维护前端应用', '优化页面性能', '参与技术方案讨论', '编写单元测试'], techStack: ['Vue 3', 'React', 'TypeScript', 'Vite', 'Tailwind CSS'] },
  { id: 1004, name: '数据分析师', level: '初级/中级', industry: '金融科技', type: '既有岗位', matchScore: 88, trend: '+25%', skills: ['SQL', 'Python', '数据分析', '可视化'], isEmerging: false, location: '杭州', experience: '1-3年', education: '本科', description: '负责业务数据的收集、清洗和分析，提供数据驱动的业务洞察。', responsibilities: ['数据清洗和处理', '构建数据分析模型', '制作数据报表', '撰写分析报告'], techStack: ['SQL', 'Python', 'Pandas', 'Tableau', 'Excel'] },
  { id: 1005, name: '全栈开发工程师', level: '中级', industry: '电子商务', type: '既有岗位', matchScore: 70, trend: '+8%', skills: ['Node.js', 'React', 'MongoDB', 'Docker'], isEmerging: false, location: '广州', experience: '3-5年', education: '本科', description: '负责产品的前后端开发，独立完成功能模块的设计和实现。', responsibilities: ['前后端功能开发', '数据库设计', '接口开发', '代码审查'], techStack: ['Node.js', 'React', 'MongoDB', 'Docker', 'AWS'] },
  { id: 1006, name: '机器学习工程师', level: '中级/高级', industry: '人工智能', type: '新兴岗位', matchScore: 62, trend: '+35%', skills: ['Python', '机器学习', '深度学习', 'TensorFlow'], isEmerging: true, location: '北京', experience: '3-5年', education: '硕士', description: '负责机器学习模型的研发和部署，推动AI技术在业务中的应用。', responsibilities: ['模型训练和调优', '特征工程', '模型部署', '算法优化'], techStack: ['Python', 'TensorFlow', 'PyTorch', 'Scikit-learn', 'Kubernetes'] },
  { id: 1007, name: '产品经理', level: '中级', industry: '互联网', type: '既有岗位', matchScore: 78, trend: '+15%', skills: ['需求分析', '产品设计', '项目管理', '数据分析'], isEmerging: false, location: '上海', experience: '2-4年', education: '本科', description: '负责产品规划、需求分析和产品设计，推动产品迭代优化。', responsibilities: ['产品规划和设计', '需求文档编写', '项目推进', '数据分析'], techStack: ['Axure', 'Figma', 'Jira', 'Excel', 'SQL'] },
  { id: 1008, name: '云原生架构师', level: '高级', industry: '云计算', type: '新兴岗位', matchScore: 55, trend: '+52%', skills: ['Kubernetes', 'Docker', '微服务', 'DevOps'], isEmerging: true, location: '深圳', experience: '5-8年', education: '本科', description: '负责云原生架构设计和实施，推动企业数字化转型。', responsibilities: ['云原生架构设计', '容器化改造', '微服务治理', 'CI/CD流程搭建'], techStack: ['Kubernetes', 'Docker', 'Istio', 'Jenkins', 'AWS/GCP'] },
  { id: 1009, name: '测试开发工程师', level: '初级/中级', industry: '互联网', type: '既有岗位', matchScore: 72, trend: '+10%', skills: ['Python', '自动化测试', '性能测试', 'Selenium'], isEmerging: false, location: '成都', experience: '1-3年', education: '本科', description: '负责测试策略制定和自动化测试框架开发，保障产品质量。', responsibilities: ['编写测试用例', '开发自动化测试', '性能测试', '缺陷管理'], techStack: ['Python', 'Selenium', 'Appium', 'JMeter', 'TestNG'] },
  { id: 1010, name: '大数据开发工程师', level: '中级/高级', industry: '大数据', type: '新兴岗位', matchScore: 65, trend: '+28%', skills: ['Spark', 'Hadoop', 'Kafka', 'Hive'], isEmerging: true, location: '杭州', experience: '3-5年', education: '本科', description: '负责大数据平台建设和数据处理开发，支撑业务数据分析需求。', responsibilities: ['数据仓库建设', 'ETL开发', '实时数据处理', '性能优化'], techStack: ['Spark', 'Hadoop', 'Kafka', 'Hive', 'Flink'] }
])

const filters = ref({
  keyword: '',
  techDomain: '',
  industry: '',
  level: '',
  location: '',
  isEmerging: '',
  matchRange: ''
})

const loading = ref(false)
const pageSize = 6
const currentPage = ref(1)
const drawerVisible = ref(false)
const currentJob = ref(null)
const selectedJobs = ref([])

const industryOptions = ['互联网', '人工智能', '金融科技', '电子商务', '云计算', '大数据', '教育培训', '医疗健康', '游戏', '其他']
const levelOptions = ['初级', '初级/中级', '中级', '中级/高级', '高级', '资深', '专家']
const locationOptions = ['北京', '上海', '深圳', '杭州', '广州', '成都', '武汉', '西安', '南京', '其他']
const techDomainOptions = ['后端开发', '前端开发', '人工智能', '数据分析', '大数据', '云计算', '产品设计', '测试开发', '运维/DevOps']
const matchRangeOptions = [
  { label: '0-50%', value: [0, 50] },
  { label: '50-70%', value: [50, 70] },
  { label: '70-90%', value: [70, 90] },
  { label: '90%以上', value: [90, 100] }
]

const filteredJobs = computed(() => {
  let result = [...jobs.value]

  if (filters.value.keyword) {
    const keyword = filters.value.keyword.toLowerCase()
    result = result.filter(job =>
      job.name.toLowerCase().includes(keyword) ||
      job.skills.some(skill => skill.toLowerCase().includes(keyword))
    )
  }

  if (filters.value.industry) {
    result = result.filter(job => job.industry === filters.value.industry)
  }

  if (filters.value.level) {
    result = result.filter(job => job.level === filters.value.level)
  }

  if (filters.value.location) {
    result = result.filter(job => job.location === filters.value.location)
  }

  if (filters.value.isEmerging !== '') {
    result = result.filter(job => job.isEmerging === filters.value.isEmerging)
  }

  if (filters.value.matchRange) {
    const [min, max] = filters.value.matchRange
    result = result.filter(job => job.matchScore >= min && job.matchScore <= max)
  }

  return result.sort((a, b) => b.matchScore - a.matchScore)
})

const displayJobs = computed(() => {
  return filteredJobs.value.slice(0, currentPage.value * pageSize)
})

const hasMore = computed(() => {
  return displayJobs.value.length < filteredJobs.value.length
})

const isJobSelected = (jobId) => {
  return selectedJobs.value.some(job => job.id === jobId)
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleFilterChange = () => {
  currentPage.value = 1
}

const handleReset = () => {
  filters.value = {
    keyword: '',
    techDomain: '',
    industry: '',
    level: '',
    location: '',
    isEmerging: '',
    matchRange: ''
  }
  currentPage.value = 1
}

const handleViewJob = (job) => {
  currentJob.value = job
  drawerVisible.value = true
}

const handleSelectJob = (job) => {
  if (isJobSelected(job.id)) {
    handleRemoveJob(job)
    return
  }

  if (selectedJobs.value.length >= 3) {
    ElMessage.warning('最多只能选择3个岗位（1个主目标+2个备选）')
    return
  }

  selectedJobs.value.push(job)
  ElMessage.success(`已选择「${job.name}」作为目标岗位`)
}

const handleSelectJobFromDrawer = (job) => {
  drawerVisible.value = false
  
  if (isJobSelected(job.id)) {
    return
  }

  if (selectedJobs.value.length >= 3) {
    ElMessage.warning('最多只能选择3个岗位（1个主目标+2个备选）')
    return
  }

  selectedJobs.value.push(job)
  ElMessage.success(`已选择「${job.name}」作为目标岗位`)
}

const handleRemoveJob = (job) => {
  const index = selectedJobs.value.findIndex(j => j.id === job.id)
  if (index > -1) {
    selectedJobs.value.splice(index, 1)
    ElMessage.info(`已取消选择「${job.name}」`)
  }
}

const handlePromoteJob = (job) => {
  const index = selectedJobs.value.findIndex(j => j.id === job.id)
  if (index > -1 && index !== 0) {
    const [removed] = selectedJobs.value.splice(index, 1)
    selectedJobs.value.unshift(removed)
    ElMessage.success(`已将「${job.name}」设为主目标岗位`)
  }
}

const handleStartMatching = () => {
  if (selectedJobs.value.length === 0) {
    ElMessage.warning('请先选择目标岗位')
    return
  }

  ElMessage.success('即将进入人岗匹配分析页面')
  
  setTimeout(() => {
    router.push('/candidate/jobMatch')
  }, 500)
}

const loadMoreJobs = () => {
  loading.value = true
  
  setTimeout(() => {
    currentPage.value++
    loading.value = false
  }, 500)
}

onMounted(() => {
  loading.value = true
  
  setTimeout(() => {
    loading.value = false
  }, 800)
})
</script>

<style scoped>
.target-job-page { min-height: 100vh; background: #f4f7fb; }

.target-job-page__main {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 30px 0 48px;
}

.page-head { margin-bottom: 30px; }
.page-head__header { margin-bottom: 24px; }
.page-head__header h1 { margin: 0 0 8px; font-size: 32px; font-weight: 800; color: #132238; }
.page-head__header p { margin: 0; font-size: 16px; color: #64748b; }

.step-nav {
  display: flex; align-items: center; justify-content: center; gap: 0;
  padding: 20px; background: #ffffff; border-radius: 8px; border: 1px solid #e5edf5;
}
.step-nav__item { display: flex; flex-direction: column; align-items: center; gap: 6px; }
.step-nav__number {
  width: 36px; height: 36px; border-radius: 50%;
  background: #e5edf5; color: #94a3b8;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 700;
}
.step-nav__label { font-size: 13px; color: #94a3b8; font-weight: 500; }

.step-nav__item--active .step-nav__number { background: linear-gradient(135deg, #0891b2 0%, #0e7490 100%); color: #ffffff; }
.step-nav__item--active .step-nav__label { color: #0891b2; }
.step-nav__line { width: 60px; height: 2px; background: #e5edf5; margin: 0 16px; }

.content-layout { display: grid; grid-template-columns: 1fr 360px; gap: 24px; }
.content-layout__main { display: flex; flex-direction: column; gap: 20px; }
.content-layout__sidebar { display: flex; flex-direction: column; gap: 20px; position: sticky; top: 90px; height: fit-content; }

.search-filter {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.search-filter__input-group { display: flex; gap: 12px; margin-bottom: 16px; }
.search-filter__input-wrapper { flex: 1; position: relative; }
.search-filter__input {
  width: 100%; padding: 12px 16px 12px 44px;
  border: 1px solid #e5edf5; border-radius: 6px;
  font-size: 14px; color: #334155; box-sizing: border-box;
}
.search-filter__input:focus { outline: none; border-color: #0891b2; box-shadow: 0 0 0 3px rgba(8, 145, 178, 0.1); }
.search-filter__icon { position: absolute; left: 14px; top: 50%; transform: translateY(-50%); color: #94a3b8; font-size: 14px; }
.search-filter__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 12px 24px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.search-filter__btn:hover { background: #0e7490; }

.search-filter__options { display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end; }
.search-filter__option { display: flex; flex-direction: column; gap: 6px; min-width: 140px; }
.search-filter__label { font-size: 13px; font-weight: 600; color: #64748b; }
.search-filter__select { width: 140px; }
.search-filter__reset {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 10px 16px; background: #f1f5f9; color: #64748b;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 500;
  cursor: pointer; margin-left: auto;
}
.search-filter__reset:hover { background: #e2e8f0; color: #334155; }

.job-list {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.job-list__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.job-list__header h2 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.job-list__count { font-size: 13px; color: #64748b; font-weight: 500; }

.loading-state, .empty-state {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 60px 20px; gap: 12px;
}
.loading-state i { font-size: 32px; color: #0891b2; }
.loading-state span, .empty-state p { font-size: 14px; color: #64748b; margin: 0; }
.empty-state i { font-size: 48px; color: #cbd5e1; }
.empty-state button {
  padding: 10px 24px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.empty-state button:hover { background: #0e7490; }

.job-card-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }

.job-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px; transition: all 0.2s ease;
}
.job-card:hover { border-color: #0891b2; box-shadow: 0 8px 24px rgba(8, 145, 178, 0.1); transform: translateY(-2px); }
.job-card--selected { border-color: #0891b2; background: linear-gradient(135deg, #f0fdfa 0%, #ffffff 100%); }

.job-card__header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.job-card__title-wrapper { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.job-card__title { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.job-card__emerging-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 3px 8px; background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706; border-radius: 4px; font-size: 11px; font-weight: 600;
}
.job-card__score { display: flex; align-items: baseline; gap: 2px; }
.job-card__score-value { font-size: 32px; font-weight: 900; color: #0f766e; }
.job-card__score-unit { font-size: 14px; font-weight: 600; color: #0f766e; }

.job-card__meta { display: flex; gap: 16px; margin-bottom: 14px; flex-wrap: wrap; }
.job-card__meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #64748b; }
.job-card__meta-item i { font-size: 12px; color: #94a3b8; }

.job-card__skills { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.job-card__skill-tag { padding: 4px 10px; background: #ecfeff; color: #0891b2; border-radius: 4px; font-size: 12px; font-weight: 500; }

.job-card__trend { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #10b981; font-weight: 500; margin-bottom: 14px; }

.job-card__description {
  font-size: 14px; color: #64748b; line-height: 1.5;
  margin-bottom: 16px; display: -webkit-box;
  -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

.job-card__actions { display: flex; gap: 10px; }
.job-card__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; border-radius: 6px;
  font-size: 13px; font-weight: 600;
  cursor: pointer; border: none;
}
.job-card__btn--primary { background: #0891b2; color: #ffffff; }
.job-card__btn--primary:hover { background: #0e7490; }
.job-card__btn--secondary { background: #f1f5f9; color: #64748b; }
.job-card__btn--secondary:hover { background: #e2e8f0; color: #334155; }
.job-card__btn--selected { background: #dcfce7; color: #16a34a; }
.job-card__btn--selected:hover { background: #bbf7d0; }

.load-more { text-align: center; padding: 20px 0; }
.load-more button {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 12px 32px; background: #f1f5f9; color: #64748b;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.load-more button:hover { background: #e2e8f0; color: #334155; }

.selected-jobs-bar {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.selected-jobs-bar__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.selected-jobs-bar__header h3 { margin: 0; font-size: 16px; font-weight: 700; color: #132238; }
.selected-jobs-bar__count { padding: 4px 10px; background: #ecfeff; color: #0891b2; border-radius: 4px; font-size: 12px; font-weight: 600; }

.selected-jobs-bar__empty { text-align: center; padding: 40px 20px; }
.selected-jobs-bar__empty i { font-size: 36px; color: #cbd5e1; margin-bottom: 12px; }
.selected-jobs-bar__empty p { margin: 0; font-size: 14px; color: #94a3b8; }

.selected-jobs-bar__list { display: flex; flex-direction: column; gap: 12px; margin-bottom: 16px; }
.selected-jobs-bar__item {
  display: flex; align-items: center; gap: 12px;
  padding: 14px; border-radius: 6px;
}
.selected-jobs-bar__item--primary { background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%); border: 1px solid #67e8f9; }
.selected-jobs-bar__item--alternate { background: #f8fafc; border: 1px solid #e5edf5; }

.selected-jobs-bar__badge {
  padding: 6px 10px; border-radius: 4px; font-size: 11px; font-weight: 700;
}
.selected-jobs-bar__item--primary .selected-jobs-bar__badge { background: #0891b2; color: #ffffff; }
.selected-jobs-bar__item--alternate .selected-jobs-bar__badge { background: #f1f5f9; color: #64748b; }

.selected-jobs-bar__content { flex: 1; min-width: 0; }
.selected-jobs-bar__content h4 { margin: 0 0 4px; font-size: 14px; font-weight: 600; color: #132238; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.selected-jobs-bar__content p { margin: 0 0 6px; font-size: 12px; color: #64748b; }
.selected-jobs-bar__score { display: flex; align-items: baseline; gap: 4px; }
.selected-jobs-bar__score-value { font-size: 18px; font-weight: 800; color: #0f766e; }
.selected-jobs-bar__score-label { font-size: 11px; color: #0e7490; }

.selected-jobs-bar__actions { display: flex; flex-direction: column; gap: 6px; }
.selected-jobs-bar__btn {
  display: inline-flex; align-items: center; justify-content: center;
  padding: 6px; border-radius: 4px; cursor: pointer; border: none;
}
.selected-jobs-bar__btn--promote { background: #fffbeb; color: #d97706; }
.selected-jobs-bar__btn--promote:hover { background: #fef3c7; }
.selected-jobs-bar__btn--remove { background: #fee2e2; color: #dc2626; }
.selected-jobs-bar__btn--remove:hover { background: #fecaca; }

.selected-jobs-bar__footer { padding-top: 16px; border-top: 1px solid #e5edf5; }
.selected-jobs-bar__match-btn {
  width: 100%; display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  padding: 12px 24px; background: linear-gradient(135deg, #0891b2 0%, #0e7490 100%);
  color: #ffffff; border: none; border-radius: 6px;
  font-size: 14px; font-weight: 600; cursor: pointer;
}
.selected-jobs-bar__match-btn:hover:not(:disabled) { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(8, 145, 178, 0.3); }
.selected-jobs-bar__match-btn--disabled { background: #cbd5e1; cursor: not-allowed; }

.tips-card {
  background: #fefce8; border: 1px solid #fde047;
  border-radius: 8px; padding: 20px;
}
.tips-card h3 {
  margin: 0 0 12px; font-size: 15px; font-weight: 700;
  color: #854d0e; display: flex; align-items: center; gap: 8px;
}
.tips-card h3 i { font-size: 16px; color: #eab308; }
.tips-card ul { margin: 0; padding: 0; list-style: none; }
.tips-card li {
  padding: 6px 0; font-size: 13px; color: #92400e;
  display: flex; align-items: flex-start; gap: 8px;
}
.tips-card li::before { content: '•'; color: #eab308; flex-shrink: 0; }

.job-detail-drawer .el-drawer__body { padding: 24px; }
.job-detail { height: 100%; overflow-y: auto; }
.job-detail__header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.job-detail__title-wrapper { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.job-detail__title { margin: 0; font-size: 22px; font-weight: 700; color: #132238; }
.job-detail__emerging-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 4px 10px; background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706; border-radius: 4px; font-size: 12px; font-weight: 600;
}
.job-detail__type { padding: 6px 12px; background: #f1f5f9; color: #64748b; border-radius: 4px; font-size: 13px; font-weight: 500; }

.job-detail__score-card {
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  border-radius: 8px; padding: 20px; margin-bottom: 20px; text-align: center;
}
.job-detail__score-value { font-size: 48px; font-weight: 900; color: #0f766e; margin-bottom: 4px; }
.job-detail__score-label { font-size: 14px; color: #0e7490; font-weight: 500; margin-bottom: 12px; }

.job-detail__section { margin-bottom: 20px; }
.job-detail__section-title {
  margin: 0 0 12px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.job-detail__section-title::before {
  content: ''; width: 4px; height: 16px;
  background: #0891b2; border-radius: 2px;
}

.job-detail__info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.job-detail__info-item {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 12px; background: #f8fafc; border-radius: 6px;
}
.job-detail__info-item i { font-size: 14px; color: #0891b2; }
.job-detail__info-item span:nth-child(2) { font-size: 13px; color: #64748b; }
.job-detail__info-value { margin-left: auto; font-size: 13px; font-weight: 600; color: #334155; }

.job-detail__description { margin: 0; font-size: 14px; color: #64748b; line-height: 1.6; }

.job-detail__list { margin: 0; padding: 0; list-style: none; }
.job-detail__list li {
  display: flex; align-items: flex-start; gap: 8px;
  padding: 8px 0; font-size: 14px; color: #334155;
  border-bottom: 1px dashed #e5edf5;
}
.job-detail__list li:last-child { border-bottom: none; }
.job-detail__list li i { font-size: 14px; color: #16a34a; flex-shrink: 0; }

.job-detail__skills, .job-detail__tech-stack { display: flex; flex-wrap: wrap; gap: 8px; }
.job-detail__skill-tag { padding: 6px 12px; background: #ecfeff; color: #0891b2; border-radius: 4px; font-size: 13px; font-weight: 500; }
.job-detail__tech-tag { padding: 6px 12px; background: #f3e8ff; color: #8b5cf6; border-radius: 4px; font-size: 13px; font-weight: 500; }

.job-detail__footer {
  display: flex; gap: 12px; padding-top: 20px;
  border-top: 1px solid #e5edf5;
}
.job-detail__btn {
  flex: 1; display: inline-flex; align-items: center; justify-content: center; gap: 6px;
  padding: 12px 24px; border-radius: 6px;
  font-size: 14px; font-weight: 600;
  cursor: pointer; border: none;
}
.job-detail__btn--primary { background: #0891b2; color: #ffffff; }
.job-detail__btn--primary:hover { background: #0e7490; }
.job-detail__btn--secondary { background: #f1f5f9; color: #64748b; }
.job-detail__btn--secondary:hover { background: #e2e8f0; }

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .job-card-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .step-nav { flex-wrap: wrap; gap: 16px; }
  .step-nav__line { display: none; }
  .step-nav__item { flex-direction: row; gap: 8px; }
  .step-nav__label { font-size: 12px; }
  
  .search-filter__input-group { flex-direction: column; }
  .search-filter__options { gap: 12px; }
  .search-filter__option { min-width: 120px; }
  .search-filter__select { width: 120px; }
  .search-filter__reset { margin-left: 0; margin-top: 8px; }
  
  .job-card__actions { flex-direction: column; }
  .job-card__btn { width: 100%; justify-content: center; }
  
  .job-detail__info-grid { grid-template-columns: 1fr; }
  .job-detail__footer { flex-direction: column; }
}
</style>

