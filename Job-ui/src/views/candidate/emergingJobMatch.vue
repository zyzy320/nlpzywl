<template>
  <div class="emerging-job-match-page">
    <CandidateNavbar />

    <main class="emerging-job-match-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>新型岗位匹配度</h1>
          <p>探索新兴岗位，了解你的匹配程度和发展潜力</p>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="overview-card">
            <div class="overview-card__header">
              <h3>新兴岗位趋势分析</h3>
              <span class="overview-card__badge">
                <i class="fas fa-trending-up"></i>
                热门推荐
              </span>
            </div>
            <div class="overview-card__chart">
              <div class="chart-bar-container">
                <div
                  v-for="(item, index) in trendData"
                  :key="index"
                  class="chart-bar-item"
                >
                  <div class="chart-bar-item__bar-wrapper">
                    <div
                      class="chart-bar-item__bar"
                      :style="{ height: item.growth + '%' }"
                    >
                      <span class="chart-bar-item__value">{{ item.growth }}%</span>
                    </div>
                  </div>
                  <span class="chart-bar-item__label">{{ item.name }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="job-list">
            <div class="job-list__header">
              <h3>新兴岗位列表</h3>
              <span class="job-list__count">共 {{ emergingJobs.length }} 个新兴岗位</span>
            </div>

            <div class="job-card-grid">
              <div
                v-for="job in emergingJobs"
                :key="job.id"
                class="job-card"
                :class="{ 'job-card--selected': isJobSelected(job.id) }"
              >
                <div class="job-card__header">
                  <div class="job-card__title-wrapper">
                    <h4 class="job-card__title">{{ job.name }}</h4>
                    <span class="job-card__emerging-badge">
                      <i class="fas fa-flame"></i>
                      新兴岗位
                    </span>
                  </div>
                  <div class="job-card__match-score">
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
                    <i class="fas fa-trending-up"></i>
                    涨幅 {{ job.growth }}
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

                <div class="job-card__description">{{ job.description }}</div>

                <div class="job-card__match-detail">
                  <div class="job-card__match-item">
                    <span class="job-card__match-label">技能匹配</span>
                    <el-progress :percentage="job.skillMatch" :stroke-width="6" />
                  </div>
                  <div class="job-card__match-item">
                    <span class="job-card__match-label">经验匹配</span>
                    <el-progress :percentage="job.experienceMatch" :stroke-width="6" />
                  </div>
                  <div class="job-card__match-item">
                    <span class="job-card__match-label">潜力指数</span>
                    <el-progress :percentage="job.potential" :stroke-width="6" color="#f59e0b" />
                  </div>
                </div>

                <div class="job-card__actions">
                  <button class="job-card__btn job-card__btn--primary" @click="handleViewDetail(job)">
                    <i class="fas fa-eye"></i>
                    查看详情
                  </button>
                  <button
                    class="job-card__btn job-card__btn--secondary"
                    @click="handleSelect(job)"
                    :class="{ 'job-card__btn--selected': isJobSelected(job.id) }"
                  >
                    <i v-if="isJobSelected(job.id)" class="fas fa-check"></i>
                    <i v-else class="fas fa-star"></i>
                    {{ isJobSelected(job.id) ? '已关注' : '关注' }}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="stats-card">
            <h3>
              <i class="fas fa-chart-pie"></i>
              匹配统计
            </h3>
            <div class="stats-card__item">
              <span class="stats-card__value">{{ avgMatchScore }}</span>
              <span class="stats-card__label">平均匹配度</span>
            </div>
            <div class="stats-card__item">
              <span class="stats-card__value">{{ highMatchCount }}</span>
              <span class="stats-card__label">高匹配岗位</span>
            </div>
            <div class="stats-card__item">
              <span class="stats-card__value">{{ selectedCount }}</span>
              <span class="stats-card__label">已关注岗位</span>
            </div>
          </div>

          <div class="recommend-card">
            <h3>
              <i class="fas fa-heart"></i>
              推荐关注
            </h3>
            <div class="recommend-card__list">
              <div
                v-for="job in recommendedJobs"
                :key="job.id"
                class="recommend-card__item"
                @click="handleSelect(job)"
              >
                <div class="recommend-card__icon">
                  <i class="fas fa-flame"></i>
                </div>
                <div class="recommend-card__content">
                  <span class="recommend-card__name">{{ job.name }}</span>
                  <span class="recommend-card__score">{{ job.matchScore }}%匹配</span>
                </div>
                <i v-if="isJobSelected(job.id)" class="fas fa-check recommend-card__check"></i>
              </div>
            </div>
          </div>

          <div class="tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              新兴岗位特点
            </h3>
            <ul>
              <li>招聘需求增长迅速</li>
              <li>薪资待遇高于传统岗位</li>
              <li>发展潜力大，晋升空间广</li>
              <li>技术门槛相对较低，适合转型</li>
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
              <span class="job-detail__emerging-badge">
                <i class="fas fa-flame"></i>
                新兴岗位
              </span>
            </div>
            <div class="job-detail__match-score">
              <span class="job-detail__score-value">{{ currentJob.matchScore }}%</span>
              <span class="job-detail__score-label">匹配度</span>
            </div>
          </div>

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
              <i class="fas fa-trending-up"></i>
              <span>招聘涨幅</span>
              <span class="job-detail__info-value">{{ currentJob.growth }}</span>
            </div>
            <div class="job-detail__info-item">
              <i class="fas fa-briefcase"></i>
              <span>工作经验</span>
              <span class="job-detail__info-value">{{ currentJob.experience }}</span>
            </div>
          </div>

          <div class="job-detail__section">
            <h3 class="job-detail__section-title">岗位简介</h3>
            <p class="job-detail__description">{{ currentJob.description }}</p>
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
            <h3 class="job-detail__section-title">匹配分析</h3>
            <div class="job-detail__match-analysis">
              <div class="job-detail__match-item">
                <span class="job-detail__match-label">技能匹配</span>
                <span class="job-detail__match-value">{{ currentJob.skillMatch }}%</span>
                <el-progress :percentage="currentJob.skillMatch" :stroke-width="8" />
              </div>
              <div class="job-detail__match-item">
                <span class="job-detail__match-label">经验匹配</span>
                <span class="job-detail__match-value">{{ currentJob.experienceMatch }}%</span>
                <el-progress :percentage="currentJob.experienceMatch" :stroke-width="8" />
              </div>
              <div class="job-detail__match-item">
                <span class="job-detail__match-label">潜力指数</span>
                <span class="job-detail__match-value">{{ currentJob.potential }}%</span>
                <el-progress :percentage="currentJob.potential" :stroke-width="8" color="#f59e0b" />
              </div>
            </div>
          </div>

          <div class="job-detail__footer">
            <button
              class="job-detail__btn job-detail__btn--primary"
              @click="handleSelect(currentJob); drawerVisible = false"
            >
              <i class="fas fa-star"></i>
              {{ isJobSelected(currentJob.id) ? '取消关注' : '关注岗位' }}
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
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const drawerVisible = ref(false)
const currentJob = ref(null)
const selectedJobs = ref([])

const trendData = [
  { name: 'AI智能体', growth: 120 },
  { name: '大模型', growth: 105 },
  { name: 'RAG工程', growth: 95 },
  { name: '数据智能', growth: 78 },
  { name: '云原生', growth: 65 },
  { name: '低代码', growth: 55 },
  { name: 'AIGC', growth: 88 },
  { name: '隐私计算', growth: 45 }
]

const emergingJobs = ref([
  { id: 2001, name: 'AI智能体开发工程师', level: '初级/中级', industry: '人工智能', matchScore: 72, growth: '+120%', skills: ['Python', '大模型', 'RAG', 'Agent', 'LangChain'], description: '负责AI智能体产品的技术研发，包括大模型应用、RAG系统构建等。', experience: '1-3年', skillMatch: 75, experienceMatch: 65, potential: 90 },
  { id: 2002, name: '大模型应用开发工程师', level: '中级', industry: '人工智能', matchScore: 68, growth: '+105%', skills: ['Python', 'LLM', 'Prompt', 'API', 'FastAPI'], description: '负责大模型应用的开发和优化，构建智能对话系统和自动化工具。', experience: '2-4年', skillMatch: 70, experienceMatch: 60, potential: 85 },
  { id: 2003, name: 'RAG检索工程师', level: '中级', industry: '人工智能', matchScore: 65, growth: '+95%', skills: ['Python', '向量数据库', '检索算法', 'NLP', 'FAISS'], description: '负责RAG系统的设计和优化，提升检索精度和响应速度。', experience: '2-4年', skillMatch: 68, experienceMatch: 58, potential: 82 },
  { id: 2004, name: '数据智能工程师', level: '中级/高级', industry: '大数据', matchScore: 75, growth: '+78%', skills: ['Python', 'Spark', '机器学习', '数据分析', '特征工程'], description: '负责数据智能平台的建设，开发数据驱动的智能应用。', experience: '3-5年', skillMatch: 78, experienceMatch: 70, potential: 78 },
  { id: 2005, name: '云原生架构师', level: '高级', industry: '云计算', matchScore: 58, growth: '+65%', skills: ['Kubernetes', 'Docker', '微服务', 'DevOps', 'Istio'], description: '负责云原生架构设计和实施，推动企业数字化转型。', experience: '5-8年', skillMatch: 60, experienceMatch: 50, potential: 80 },
  { id: 2006, name: 'AIGC开发工程师', level: '初级/中级', industry: '人工智能', matchScore: 70, growth: '+88%', skills: ['Python', 'Diffusion', 'Stable Diffusion', 'Midjourney', 'API'], description: '负责AIGC应用的开发，构建图像、文本生成系统。', experience: '1-3年', skillMatch: 72, experienceMatch: 65, potential: 88 }
])

const recommendedJobs = computed(() => {
  return emergingJobs.value.filter(j => j.matchScore >= 68).slice(0, 4)
})

const avgMatchScore = computed(() => {
  const sum = emergingJobs.value.reduce((acc, job) => acc + job.matchScore, 0)
  return Math.round(sum / emergingJobs.value.length)
})

const highMatchCount = computed(() => {
  return emergingJobs.value.filter(j => j.matchScore >= 70).length
})

const selectedCount = computed(() => selectedJobs.value.length)

const isJobSelected = (jobId) => {
  return selectedJobs.value.some(job => job.id === jobId)
}

const handleViewDetail = (job) => {
  currentJob.value = job
  drawerVisible.value = true
}

const handleSelect = (job) => {
  if (isJobSelected(job.id)) {
    const index = selectedJobs.value.findIndex(j => j.id === job.id)
    if (index > -1) selectedJobs.value.splice(index, 1)
    ElMessage.info(`已取消关注「${job.name}」`)
  } else {
    selectedJobs.value.push(job)
    ElMessage.success(`已关注「${job.name}」`)
  }
}
</script>

<style scoped>
.emerging-job-match-page { min-height: 100vh; background: #f4f7fb; }

.emerging-job-match-page__main {
  width: min(1400px, calc(100% - 40px));
  margin: 0 auto;
  padding: 30px 0 48px;
}

.page-head { margin-bottom: 30px; }
.page-head__header h1 { margin: 0 0 8px; font-size: 32px; font-weight: 800; color: #132238; }
.page-head__header p { margin: 0; font-size: 16px; color: #64748b; }

.content-layout { display: grid; grid-template-columns: 1fr 360px; gap: 24px; }
.content-layout__main { display: flex; flex-direction: column; gap: 20px; }
.content-layout__sidebar { display: flex; flex-direction: column; gap: 20px; position: sticky; top: 90px; height: fit-content; }

.overview-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.overview-card__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.overview-card__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.overview-card__badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 4px 10px; background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706; border-radius: 4px; font-size: 12px; font-weight: 600;
}

.chart-bar-container {
  display: flex; justify-content: space-between; align-items: flex-end;
  height: 200px; padding: 0 10px;
}
.chart-bar-item { display: flex; flex-direction: column; align-items: center; gap: 8px; flex: 1; }
.chart-bar-item__bar-wrapper {
  width: 28px; height: 160px; background: #f1f5f9; border-radius: 4px;
  display: flex; align-items: flex-end; overflow: hidden;
}
.chart-bar-item__bar {
  width: 100%; background: linear-gradient(180deg, #f97316 0%, #ea580c 100%);
  border-radius: 4px; position: relative;
  display: flex; justify-content: center;
}
.chart-bar-item__value {
  position: absolute; top: -24px; font-size: 10px; font-weight: 700; color: #ea580c;
}
.chart-bar-item__label { font-size: 11px; color: #64748b; text-align: center; }

.job-list {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.job-list__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.job-list__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.job-list__count { font-size: 13px; color: #64748b; font-weight: 500; }

.job-card-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }

.job-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px; transition: all 0.2s ease;
}
.job-card:hover { border-color: #f97316; box-shadow: 0 8px 24px rgba(249, 115, 22, 0.1); }
.job-card--selected { border-color: #f97316; background: linear-gradient(135deg, #fff7ed 0%, #ffffff 100%); }

.job-card__header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.job-card__title-wrapper { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.job-card__title { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.job-card__emerging-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 3px 8px; background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706; border-radius: 4px; font-size: 11px; font-weight: 600;
}

.job-card__match-score { display: flex; align-items: baseline; gap: 2px; }
.job-card__score-value { font-size: 28px; font-weight: 900; color: #0f766e; }
.job-card__score-unit { font-size: 12px; font-weight: 600; color: #0f766e; }

.job-card__meta { display: flex; gap: 16px; margin-bottom: 12px; flex-wrap: wrap; }
.job-card__meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #64748b; }
.job-card__meta-item i { font-size: 12px; color: #94a3b8; }

.job-card__skills { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.job-card__skill-tag { padding: 4px 10px; background: #fef3c7; color: #d97706; border-radius: 4px; font-size: 12px; font-weight: 500; }

.job-card__description {
  font-size: 13px; color: #64748b; line-height: 1.5;
  margin-bottom: 14px; display: -webkit-box;
  -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

.job-card__match-detail { display: flex; flex-direction: column; gap: 10px; margin-bottom: 16px; }
.job-card__match-item { display: flex; align-items: center; gap: 10px; }
.job-card__match-label { font-size: 12px; color: #64748b; width: 70px; }

.job-card__actions { display: flex; gap: 10px; }
.job-card__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; border-radius: 6px;
  font-size: 13px; font-weight: 600;
  cursor: pointer; border: none;
}
.job-card__btn--primary { background: #f97316; color: #ffffff; }
.job-card__btn--primary:hover { background: #ea580c; }
.job-card__btn--secondary { background: #f1f5f9; color: #64748b; }
.job-card__btn--secondary:hover { background: #e2e8f0; }
.job-card__btn--selected { background: #dcfce7; color: #16a34a; }

.stats-card {
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  border: 1px solid #67e8f9;
  border-radius: 8px; padding: 20px;
}
.stats-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #0e7490; display: flex; align-items: center; gap: 8px;
}
.stats-card__item { text-align: center; padding: 12px 0; border-bottom: 1px solid #cffafe; }
.stats-card__item:last-child { border-bottom: none; }
.stats-card__value { font-size: 32px; font-weight: 900; color: #0f766e; display: block; }
.stats-card__label { font-size: 13px; color: #0e7490; }

.recommend-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.recommend-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.recommend-card__list { display: flex; flex-direction: column; gap: 12px; }
.recommend-card__item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px; background: #f8fafc; border-radius: 6px;
  cursor: pointer; transition: all 0.2s ease;
}
.recommend-card__item:hover { background: #f1f5f9; }
.recommend-card__icon {
  width: 36px; height: 36px; border-radius: 50%;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; color: #d97706;
}
.recommend-card__content { flex: 1; min-width: 0; }
.recommend-card__name { font-size: 14px; font-weight: 600; color: #334155; display: block; }
.recommend-card__score { font-size: 12px; color: #64748b; }
.recommend-card__check { font-size: 16px; color: #16a34a; }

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
.job-detail__match-score { text-align: center; }
.job-detail__score-value { font-size: 48px; font-weight: 900; color: #0f766e; display: block; }
.job-detail__score-label { font-size: 14px; color: #0e7490; }

.job-detail__info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; margin-bottom: 20px; }
.job-detail__info-item {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 12px; background: #f8fafc; border-radius: 6px;
}
.job-detail__info-item i { font-size: 14px; color: #f97316; }
.job-detail__info-item span:nth-child(2) { font-size: 13px; color: #64748b; }
.job-detail__info-value { margin-left: auto; font-size: 13px; font-weight: 600; color: #334155; }

.job-detail__section { margin-bottom: 20px; }
.job-detail__section-title {
  margin: 0 0 12px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.job-detail__section-title::before {
  content: ''; width: 4px; height: 16px;
  background: #f97316; border-radius: 2px;
}
.job-detail__description { margin: 0; font-size: 14px; color: #64748b; line-height: 1.6; }

.job-detail__skills { display: flex; flex-wrap: wrap; gap: 8px; }
.job-detail__skill-tag { padding: 6px 12px; background: #fef3c7; color: #d97706; border-radius: 4px; font-size: 13px; font-weight: 500; }

.job-detail__match-analysis { display: flex; flex-direction: column; gap: 16px; }
.job-detail__match-item { display: flex; align-items: center; gap: 12px; }
.job-detail__match-label { font-size: 14px; color: #64748b; width: 80px; }
.job-detail__match-value { font-size: 18px; font-weight: 700; color: #0f766e; width: 50px; text-align: right; }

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
.job-detail__btn--primary { background: #f97316; color: #ffffff; }
.job-detail__btn--primary:hover { background: #ea580c; }
.job-detail__btn--secondary { background: #f1f5f9; color: #64748b; }
.job-detail__btn--secondary:hover { background: #e2e8f0; }

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .job-card-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .chart-bar-item__bar-wrapper { width: 20px; }
  .job-detail__info-grid { grid-template-columns: 1fr; }
}
</style>

