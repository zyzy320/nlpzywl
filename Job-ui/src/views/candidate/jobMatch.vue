<template>
  <div class="job-match-page">
    <CandidateNavbar />

    <main class="job-match-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>人岗匹配</h1>
          <p>分析你与目标岗位的匹配程度，生成详细匹配报告</p>
        </div>

        <div class="step-nav">
          <div class="step-nav__item">
            <span class="step-nav__number">1</span>
            <span class="step-nav__label">岗位上传</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">2</span>
            <span class="step-nav__label">岗位解析</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">3</span>
            <span class="step-nav__label">目标岗位选择</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item step-nav__item--active">
            <span class="step-nav__number">4</span>
            <span class="step-nav__label">人岗匹配</span>
          </div>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="match-overview">
            <div class="match-overview__header">
              <h3>匹配结果概览</h3>
              <button class="match-overview__btn" @click="startMatch">
                <i class="fas fa-refresh"></i>
                重新匹配
              </button>
            </div>

            <div v-if="!matchCompleted" class="match-overview__empty">
              <i class="fas fa-search"></i>
              <p>请先选择目标岗位</p>
              <router-link to="/candidate/targetJob" class="match-overview__link">
                <i class="fas fa-arrow-left"></i>
                返回选择目标岗位
              </router-link>
            </div>

            <div v-else class="match-result">
              <div class="result-header">
                <div class="result-header__job-info">
                  <h4>{{ matchedJob.name }}</h4>
                  <span class="result-header__level">{{ matchedJob.level }}</span>
                  <span class="result-header__industry">{{ matchedJob.industry }}</span>
                </div>
                <div class="result-header__score">
                  <span class="result-header__score-value">{{ matchResult.totalMatch }}</span>
                  <span class="result-header__score-unit">%</span>
                  <span class="result-header__score-label">综合匹配度</span>
                </div>
              </div>

              <div class="match-breakdown">
                <div
                  v-for="item in matchResult.breakdown"
                  :key="item.name"
                  class="match-breakdown__item"
                >
                  <div class="match-breakdown__header">
                    <span class="match-breakdown__name">{{ item.name }}</span>
                    <span class="match-breakdown__score">{{ item.score }}%</span>
                  </div>
                  <div class="match-breakdown__bar-wrapper">
                    <div
                      class="match-breakdown__bar"
                      :class="getMatchClass(item.score)"
                      :style="{ width: item.score + '%' }"
                    ></div>
                  </div>
                </div>
              </div>

              <div class="match-chart">
                <div class="match-chart__title">匹配维度分析</div>
                <div class="match-chart__bars">
                  <div
                    v-for="item in matchResult.dimensions"
                    :key="item.name"
                    class="match-chart__bar-item"
                  >
                    <span class="match-chart__label">{{ item.name }}</span>
                    <div class="match-chart__bar-wrapper">
                      <div
                        class="match-chart__bar"
                        :style="{ height: item.score + '%', background: item.color }"
                      ></div>
                    </div>
                    <span class="match-chart__value">{{ item.score }}%</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="match-details">
            <div class="match-details__header">
              <h3>技能匹配详情</h3>
            </div>

            <div class="skills-grid">
              <div
                v-for="skill in matchResult.skills"
                :key="skill.name"
                class="skill-match-card"
                :class="getSkillMatchClass(skill.match)"
              >
                <div class="skill-match-card__header">
                  <span class="skill-match-card__name">{{ skill.name }}</span>
                  <span :class="['skill-match-card__match', skill.match]">
                    {{ skill.match }}%匹配
                  </span>
                </div>
                <div class="skill-match-card__bar-wrapper">
                  <div
                    class="skill-match-card__bar"
                    :style="{ width: skill.match + '%' }"
                  ></div>
                </div>
                <div class="skill-match-card__info">
                  <span class="skill-match-card__info-item">
                    <i class="fas fa-circle"></i>
                    岗位要求: {{ skill.requiredLevel }}
                  </span>
                  <span class="skill-match-card__info-item">
                    <i class="fas fa-user"></i>
                    个人掌握: {{ skill.currentLevel }}
                  </span>
                </div>
                <div v-if="skill.gap" class="skill-match-card__gap">
                  <i class="fas fa-arrow-up"></i>
                  需提升: {{ skill.gap }}
                </div>
              </div>
            </div>
          </div>

          <div class="match-summary">
            <div class="match-summary__header">
              <h3>匹配总结</h3>
            </div>
            <div class="match-summary__content">
              <div class="match-summary__item">
                <i class="fas fa-check-circle"></i>
                <div>
                  <h4>优势项</h4>
                  <ul>
                    <li v-for="(item, index) in matchResult.advantages" :key="index">{{ item }}</li>
                  </ul>
                </div>
              </div>
              <div class="match-summary__item">
                <i class="fas fa-exclamation-circle"></i>
                <div>
                  <h4>待提升项</h4>
                  <ul>
                    <li v-for="(item, index) in matchResult.disadvantages" :key="index">{{ item }}</li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="action-card">
            <div class="action-card__content">
              <i class="fas fa-check-circle"></i>
              <div>
                <h4>匹配完成</h4>
                <p>人岗匹配分析已完成</p>
              </div>
            </div>
            <router-link to="/candidate/gapDiagnosis" class="action-card__btn">
              <i class="fas fa-arrow-right"></i>
              去差距诊断
            </router-link>
          </div>

          <div class="target-jobs-card">
            <h3>
              <i class="fas fa-bullseye"></i>
              已选目标岗位
            </h3>
            <div class="target-jobs-card__list">
              <div
                v-for="job in selectedJobs"
                :key="job.id"
                class="target-jobs-card__item"
                :class="{ 'target-jobs-card__item--active': job.id === matchedJob.id }"
                @click="selectJob(job)"
              >
                <div class="target-jobs-card__icon">
                  <i v-if="job.type === 'main'" class="fas fa-star"></i>
                  <i v-else class="fas fa-circle"></i>
                </div>
                <div class="target-jobs-card__content">
                  <span class="target-jobs-card__name">{{ job.name }}</span>
                  <span class="target-jobs-card__type">{{ job.type === 'main' ? '主目标' : '备选' }}</span>
                </div>
                <span class="target-jobs-card__match">{{ job.match }}%</span>
              </div>
            </div>
          </div>

          <div class="match-tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              匹配说明
            </h3>
            <ul>
              <li>综合匹配度是各维度加权计算结果</li>
              <li>技能匹配权重最高，占40%</li>
              <li>经验匹配权重占30%</li>
              <li>学历匹配权重占20%</li>
              <li>潜力匹配权重占10%</li>
            </ul>
          </div>

          <div class="export-card">
            <button class="export-card__btn">
              <i class="fas fa-download"></i>
              导出匹配报告
            </button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const matchCompleted = ref(false)

const matchedJob = reactive({
  name: '',
  level: '',
  industry: ''
})

const selectedJobs = ref([
  { id: 1, name: 'Java开发工程师', type: 'main', match: 78 },
  { id: 2, name: 'Python开发工程师', type: 'backup', match: 72 },
  { id: 3, name: '前端开发工程师', type: 'backup', match: 65 }
])

const matchResult = reactive({
  totalMatch: 0,
  breakdown: [],
  dimensions: [],
  skills: [],
  advantages: [],
  disadvantages: []
})

const mockMatchResult = {
  totalMatch: 78,
  breakdown: [
    { name: '技能匹配', score: 82 },
    { name: '经验匹配', score: 75 },
    { name: '学历匹配', score: 80 },
    { name: '潜力匹配', score: 65 }
  ],
  dimensions: [
    { name: '技能', score: 82, color: '#0891b2' },
    { name: '经验', score: 75, color: '#16a34a' },
    { name: '学历', score: 80, color: '#2563eb' },
    { name: '潜力', score: 65, color: '#f59e0b' }
  ],
  skills: [
    { name: 'Java', match: 88, requiredLevel: '精通', currentLevel: '精通', gap: '' },
    { name: 'Spring Boot', match: 85, requiredLevel: '熟练', currentLevel: '熟练', gap: '' },
    { name: 'MySQL', match: 78, requiredLevel: '熟练', currentLevel: '掌握', gap: '提升熟练度' },
    { name: 'Redis', match: 70, requiredLevel: '掌握', currentLevel: '了解', gap: '深入学习' },
    { name: '微服务', match: 65, requiredLevel: '掌握', currentLevel: '了解', gap: '系统学习' },
    { name: 'Docker', match: 50, requiredLevel: '了解', currentLevel: '入门', gap: '基础学习' }
  ],
  advantages: [
    'Java基础扎实，掌握Spring Boot框架',
    '有3年后端开发经验',
    '本科计算机相关专业',
    '有良好的团队协作能力'
  ],
  disadvantages: [
    'Redis使用经验不足，需深入学习',
    '微服务架构了解不够深入',
    'Docker/Kubernetes入门阶段',
    '缺乏大型项目经验'
  ]
}

const startMatch = () => {
  matchCompleted.value = false
  setTimeout(() => {
    matchedJob.name = 'Java开发工程师'
    matchedJob.level = '中级'
    matchedJob.industry = '互联网'
    Object.assign(matchResult, mockMatchResult)
    matchCompleted.value = true
    ElMessage.success('人岗匹配分析完成')
  }, 1500)
}

const selectJob = (job) => {
  matchedJob.name = job.name
  matchedJob.level = '中级'
  matchedJob.industry = '互联网'
  ElMessage.info(`已切换到「${job.name}」`)
}

const getMatchClass = (score) => {
  if (score >= 80) return 'match-breakdown__bar--high'
  if (score >= 60) return 'match-breakdown__bar--medium'
  return 'match-breakdown__bar--low'
}

const getSkillMatchClass = (match) => {
  if (match >= 80) return 'skill-match-card--high'
  if (match >= 60) return 'skill-match-card--medium'
  return 'skill-match-card--low'
}

onMounted(() => {
  startMatch()
})
</script>

<style scoped>
.job-match-page { min-height: 100vh; background: #f4f7fb; }

.job-match-page__main {
  width: min(1400px, calc(100% - 40px));
  margin: 0 auto;
  padding: 30px 0 48px;
}

.page-head { margin-bottom: 30px; }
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

.match-overview {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.match-overview__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.match-overview__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.match-overview__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 600;
  cursor: pointer;
}
.match-overview__btn:hover { background: #0e7490; }

.match-overview__empty { text-align: center; padding: 60px 20px; }
.match-overview__empty i { font-size: 48px; color: #cbd5e1; margin-bottom: 16px; }
.match-overview__empty p { margin: 0 0 16px; font-size: 14px; color: #64748b; }
.match-overview__link {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 24px; background: #0891b2; color: #ffffff;
  border-radius: 6px; font-size: 14px; font-weight: 600;
  text-decoration: none;
}

.result-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 24px; }
.result-header__job-info { display: flex; flex-direction: column; gap: 8px; }
.result-header__job-info h4 { margin: 0; font-size: 22px; font-weight: 700; color: #132238; }
.result-header__level, .result-header__industry { padding: 4px 12px; background: #e0f2fe; color: #0284c7; border-radius: 4px; font-size: 13px; font-weight: 500; }
.result-header__score { text-align: center; }
.result-header__score-value { font-size: 56px; font-weight: 900; color: #0f766e; display: block; }
.result-header__score-unit { font-size: 20px; font-weight: 700; color: #0f766e; }
.result-header__score-label { font-size: 14px; color: #0e7490; display: block; }

.match-breakdown { display: flex; flex-direction: column; gap: 16px; margin-bottom: 24px; }
.match-breakdown__item { padding: 16px; background: #f8fafc; border-radius: 8px; }
.match-breakdown__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.match-breakdown__name { font-size: 14px; font-weight: 600; color: #334155; }
.match-breakdown__score { font-size: 18px; font-weight: 700; color: #0f766e; }
.match-breakdown__bar-wrapper { height: 8px; background: #e2e8f0; border-radius: 4px; overflow: hidden; }
.match-breakdown__bar { height: 100%; border-radius: 4px; transition: width 0.5s ease; }
.match-breakdown__bar--high { background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%); }
.match-breakdown__bar--medium { background: linear-gradient(90deg, #f59e0b 0%, #fbbf24 100%); }
.match-breakdown__bar--low { background: linear-gradient(90deg, #ef4444 0%, #f87171 100%); }

.match-chart { padding: 20px; background: #f8fafc; border-radius: 8px; }
.match-chart__title { font-size: 14px; font-weight: 600; color: #334155; margin-bottom: 20px; }
.match-chart__bars { display: flex; justify-content: space-around; align-items: flex-end; height: 160px; }
.match-chart__bar-item { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.match-chart__label { font-size: 12px; color: #64748b; }
.match-chart__bar-wrapper { width: 40px; height: 120px; background: #e2e8f0; border-radius: 4px; display: flex; align-items: flex-end; overflow: hidden; }
.match-chart__bar { width: 100%; border-radius: 4px; transition: height 0.5s ease; }
.match-chart__value { font-size: 12px; font-weight: 700; color: #334155; }

.match-details {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.match-details__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }

.skills-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }

.skill-match-card { padding: 14px; border-radius: 8px; border-left: 4px solid; }
.skill-match-card--high { background: #f0fdf4; border-color: #16a34a; }
.skill-match-card--medium { background: #fffbeb; border-color: #f59e0b; }
.skill-match-card--low { background: #fef2f2; border-color: #ef4444; }

.skill-match-card__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.skill-match-card__name { font-size: 14px; font-weight: 600; color: #334155; }
.skill-match-card__match { font-size: 14px; font-weight: 700; }
.skill-match-card__match[class*="80"] { color: #16a34a; }
.skill-match-card__match[class*="70"] { color: #16a34a; }
.skill-match-card__match[class*="60"] { color: #f59e0b; }
.skill-match-card__match[class*="50"] { color: #ef4444; }

.skill-match-card__bar-wrapper { height: 6px; background: #e2e8f0; border-radius: 3px; margin-bottom: 8px; overflow: hidden; }
.skill-match-card__bar { height: 100%; border-radius: 3px; }
.skill-match-card--high .skill-match-card__bar { background: #16a34a; }
.skill-match-card--medium .skill-match-card__bar { background: #f59e0b; }
.skill-match-card--low .skill-match-card__bar { background: #ef4444; }

.skill-match-card__info { display: flex; gap: 12px; margin-bottom: 8px; }
.skill-match-card__info-item { display: flex; align-items: center; gap: 4px; font-size: 11px; color: #64748b; }
.skill-match-card__info-item i { font-size: 8px; }

.skill-match-card__gap {
  display: flex; align-items: center; gap: 6px;
  padding: 4px 8px; background: rgba(239, 68, 68, 0.1);
  color: #ef4444; border-radius: 4px; font-size: 11px; font-weight: 500;
}

.match-summary {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.match-summary__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }
.match-summary__content { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; }
.match-summary__item { display: flex; gap: 12px; }
.match-summary__item i { font-size: 20px; flex-shrink: 0; }
.match-summary__item:nth-child(1) i { color: #16a34a; }
.match-summary__item:nth-child(2) i { color: #f59e0b; }
.match-summary__item h4 { margin: 0 0 8px; font-size: 14px; font-weight: 600; color: #334155; }
.match-summary__item ul { margin: 0; padding-left: 20px; }
.match-summary__item li { font-size: 13px; color: #64748b; padding: 4px 0; }

.action-card {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  border: 1px solid #86efac;
  border-radius: 8px; padding: 20px;
}
.action-card__content { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 16px; }
.action-card__content i { font-size: 28px; color: #16a34a; flex-shrink: 0; }
.action-card__content h4 { margin: 0 0 4px; font-size: 16px; font-weight: 700; color: #166534; }
.action-card__content p { margin: 0; font-size: 14px; color: #15803d; }
.action-card__btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  width: 100%; padding: 12px 24px; background: #16a34a; color: #ffffff;
  border-radius: 6px; font-size: 14px; font-weight: 600;
  text-decoration: none;
}
.action-card__btn:hover { background: #15803d; }

.target-jobs-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.target-jobs-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.target-jobs-card__list { display: flex; flex-direction: column; gap: 10px; }
.target-jobs-card__item {
  display: flex; align-items: center; gap: 12px;
  padding: 12px; background: #f8fafc; border-radius: 6px;
  cursor: pointer; transition: all 0.2s ease;
}
.target-jobs-card__item:hover { background: #f1f5f9; }
.target-jobs-card__item--active { background: #ecfeff; border: 1px solid #67e8f9; }
.target-jobs-card__icon {
  width: 32px; height: 32px; border-radius: 50%;
  background: #e0f2fe; color: #0284c7;
  display: flex; align-items: center; justify-content: center;
}
.target-jobs-card__content { flex: 1; }
.target-jobs-card__name { font-size: 14px; font-weight: 600; color: #334155; display: block; }
.target-jobs-card__type { font-size: 12px; color: #64748b; }
.target-jobs-card__match { font-size: 18px; font-weight: 700; color: #0f766e; }

.match-tips-card {
  background: #fefce8; border: 1px solid #fde047;
  border-radius: 8px; padding: 20px;
}
.match-tips-card h3 {
  margin: 0 0 12px; font-size: 15px; font-weight: 700;
  color: #854d0e; display: flex; align-items: center; gap: 8px;
}
.match-tips-card ul { margin: 0; padding: 0; list-style: none; }
.match-tips-card li { padding: 6px 0; font-size: 13px; color: #92400e; }

.export-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.export-card__btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  width: 100%; padding: 12px 24px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.export-card__btn:hover { background: #0e7490; }

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .skills-grid { grid-template-columns: 1fr; }
  .match-summary__content { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .step-nav { flex-wrap: wrap; gap: 16px; }
  .step-nav__line { display: none; }
  .step-nav__item { flex-direction: row; gap: 8px; }
  .result-header { flex-direction: column; align-items: flex-start; }
}
</style>

