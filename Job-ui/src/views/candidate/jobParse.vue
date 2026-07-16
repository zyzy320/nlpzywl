<template>
  <div class="job-parse-page">
    <CandidateNavbar />

    <main class="job-parse-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>岗位解析</h1>
          <p>系统将自动解析岗位信息，提取关键技能和要求</p>
        </div>

        <div class="step-nav">
          <div class="step-nav__item">
            <span class="step-nav__number">1</span>
            <span class="step-nav__label">岗位上传</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item step-nav__item--active">
            <span class="step-nav__number">2</span>
            <span class="step-nav__label">岗位解析</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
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
          <div class="parse-section">
            <div class="parse-section__header">
              <h3>解析结果</h3>
              <button v-if="!isParsing" class="parse-section__btn" @click="startParse">
                <i class="fas fa-play"></i>
                重新解析
              </button>
              <div v-else class="parse-section__loading">
                <el-spinner />
                <span>正在解析中...</span>
              </div>
            </div>

            <div v-if="!parseCompleted" class="parse-section__empty">
              <i class="fas fa-file-search"></i>
              <p>请先上传岗位信息并解析</p>
              <router-link to="/candidate/jobUpload" class="parse-section__link">
                <i class="fas fa-arrow-left"></i>
                返回上传岗位
              </router-link>
            </div>

            <div v-else class="parse-result">
              <div class="result-card">
                <div class="result-card__header">
                  <div class="result-card__title-wrapper">
                    <h4>{{ parsedData.jobName }}</h4>
                    <span class="result-card__level">{{ parsedData.level }}</span>
                  </div>
                  <div class="result-card__score">
                    <span class="result-card__score-value">{{ parsedData.parseScore }}</span>
                    <span class="result-card__score-label">解析完整度</span>
                  </div>
                </div>

                <div class="result-card__info">
                  <div class="result-card__info-item">
                    <i class="fas fa-building"></i>
                    <span>所属行业</span>
                    <span class="result-card__info-value">{{ parsedData.industry }}</span>
                  </div>
                  <div class="result-card__info-item">
                    <i class="fas fa-map-marker"></i>
                    <span>工作地点</span>
                    <span class="result-card__info-value">{{ parsedData.location }}</span>
                  </div>
                  <div class="result-card__info-item">
                    <i class="fas fa-briefcase"></i>
                    <span>工作经验</span>
                    <span class="result-card__info-value">{{ parsedData.experience }}</span>
                  </div>
                  <div class="result-card__info-item">
                    <i class="fas fa-graduation-cap"></i>
                    <span>学历要求</span>
                    <span class="result-card__info-value">{{ parsedData.education }}</span>
                  </div>
                </div>
              </div>

              <div class="result-section">
                <h3 class="result-section__title">
                  <i class="fas fa-list-check"></i>
                  核心职责
                </h3>
                <ul class="result-section__list">
                  <li v-for="(item, index) in parsedData.responsibilities" :key="index">
                    <i class="fas fa-check-circle"></i>
                    {{ item }}
                  </li>
                </ul>
              </div>

              <div class="result-section">
                <h3 class="result-section__title">
                  <i class="fas fa-star"></i>
                  必备技能
                </h3>
                <div class="result-section__tags">
                  <span
                    v-for="(skill, index) in parsedData.requiredSkills"
                    :key="index"
                    class="result-section__tag result-section__tag--required"
                  >
                    <i class="fas fa-check"></i>
                    {{ skill }}
                  </span>
                </div>
              </div>

              <div class="result-section">
                <h3 class="result-section__title">
                  <i class="fas fa-plus-circle"></i>
                  加分技能
                </h3>
                <div class="result-section__tags">
                  <span
                    v-for="(skill, index) in parsedData.plusSkills"
                    :key="index"
                    class="result-section__tag result-section__tag--plus"
                  >
                    <i class="fas fa-star"></i>
                    {{ skill }}
                  </span>
                </div>
              </div>

              <div class="result-section">
                <h3 class="result-section__title">
                  <i class="fas fa-code"></i>
                  技术栈分析
                </h3>
                <div class="tech-stack">
                  <div
                    v-for="(tech, index) in parsedData.techStack"
                    :key="index"
                    class="tech-stack__item"
                  >
                    <div class="tech-stack__bar" :style="{ width: tech.percentage + '%' }"></div>
                    <div class="tech-stack__info">
                      <span class="tech-stack__name">{{ tech.name }}</span>
                      <span class="tech-stack__percentage">{{ tech.percentage }}%</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="result-section">
                <h3 class="result-section__title">
                  <i class="fas fa-chart-line"></i>
                  岗位画像标签
                </h3>
                <div class="result-section__tags">
                  <span
                    v-for="(tag, index) in parsedData.tags"
                    :key="index"
                    class="result-section__tag result-section__tag--tag"
                  >
                    {{ tag }}
                  </span>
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
                <h4>解析完成</h4>
                <p>岗位信息已成功解析</p>
              </div>
            </div>
            <router-link to="/candidate/targetJob" class="action-card__btn">
              <i class="fas fa-arrow-right"></i>
              去目标岗位选择
            </router-link>
          </div>

          <div class="tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              解析说明
            </h3>
            <ul>
              <li>系统自动提取岗位关键信息</li>
              <li>必备技能是岗位核心要求</li>
              <li>加分技能可提升竞争力</li>
              <li>技术栈分析显示技能重要程度</li>
            </ul>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()
const isParsing = ref(false)
const parseCompleted = ref(false)

const parsedData = reactive({
  jobName: '',
  level: '',
  industry: '',
  location: '',
  experience: '',
  education: '',
  parseScore: 0,
  responsibilities: [],
  requiredSkills: [],
  plusSkills: [],
  techStack: [],
  tags: []
})

const mockData = {
  jobName: 'Java开发工程师',
  level: '中级',
  industry: '互联网',
  location: '北京',
  experience: '3-5年',
  education: '本科',
  parseScore: 92,
  responsibilities: [
    '负责核心业务系统的后端开发',
    '参与架构设计和技术选型',
    '优化系统性能和稳定性',
    '指导初级工程师成长',
    '参与代码审查和质量保障'
  ],
  requiredSkills: ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'],
  plusSkills: ['Docker', 'Kubernetes', '消息队列', '分布式缓存'],
  techStack: [
    { name: 'Java', percentage: 95 },
    { name: 'Spring Boot', percentage: 90 },
    { name: 'MySQL', percentage: 85 },
    { name: 'Redis', percentage: 80 },
    { name: '微服务', percentage: 75 },
    { name: 'Docker', percentage: 60 },
    { name: 'Kafka', percentage: 50 }
  ],
  tags: ['后端开发', '微服务架构', '高并发', '性能优化', '团队协作']
}

const startParse = () => {
  isParsing.value = true
  parseCompleted.value = false

  setTimeout(() => {
    Object.assign(parsedData, mockData)
    isParsing.value = false
    parseCompleted.value = true
    ElMessage.success('岗位解析成功')
  }, 2000)
}

onMounted(() => {
  startParse()
})
</script>

<style scoped>
.job-parse-page { min-height: 100vh; background: #f4f7fb; }

.job-parse-page__main {
  width: min(1400px, calc(100% - 40px));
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

.parse-section {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.parse-section__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.parse-section__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }

.parse-section__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 10px 20px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.parse-section__btn:hover { background: #0e7490; }

.parse-section__loading { display: flex; align-items: center; gap: 10px; color: #0891b2; font-size: 14px; }

.parse-section__empty { text-align: center; padding: 60px 20px; }
.parse-section__empty i { font-size: 48px; color: #cbd5e1; margin-bottom: 16px; }
.parse-section__empty p { margin: 0 0 16px; font-size: 14px; color: #64748b; }

.parse-section__link {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 24px; background: #0891b2; color: #ffffff;
  border-radius: 6px; font-size: 14px; font-weight: 600;
  text-decoration: none;
}
.parse-section__link:hover { background: #0e7490; }

.result-card {
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  border: 1px solid #67e8f9; border-radius: 8px;
  padding: 20px; margin-bottom: 20px;
}
.result-card__header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }
.result-card__title-wrapper { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.result-card__title-wrapper h4 { margin: 0; font-size: 20px; font-weight: 700; color: #132238; }
.result-card__level { padding: 4px 12px; background: #0891b2; color: #ffffff; border-radius: 4px; font-size: 13px; font-weight: 600; }

.result-card__score { text-align: center; }
.result-card__score-value { font-size: 36px; font-weight: 900; color: #0f766e; display: block; }
.result-card__score-label { font-size: 12px; color: #0e7490; }

.result-card__info { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; }
.result-card__info-item {
  display: flex; align-items: center; gap: 8px;
  padding: 10px 12px; background: rgba(255,255,255,0.8); border-radius: 6px;
}
.result-card__info-item i { font-size: 14px; color: #0891b2; }
.result-card__info-item span:nth-child(2) { font-size: 13px; color: #64748b; }
.result-card__info-value { margin-left: auto; font-size: 13px; font-weight: 600; color: #334155; }

.result-section {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px; margin-bottom: 16px;
}
.result-section__title {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.result-section__title::before {
  content: ''; width: 4px; height: 16px;
  background: #0891b2; border-radius: 2px;
}
.result-section__title i { color: #0891b2; }

.result-section__list { margin: 0; padding: 0; list-style: none; }
.result-section__list li {
  display: flex; align-items: flex-start; gap: 8px;
  padding: 10px 0; font-size: 14px; color: #334155;
  border-bottom: 1px dashed #e5edf5;
}
.result-section__list li:last-child { border-bottom: none; }
.result-section__list li i { font-size: 14px; color: #16a34a; flex-shrink: 0; }

.result-section__tags { display: flex; flex-wrap: wrap; gap: 8px; }
.result-section__tag {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 12px; border-radius: 4px;
  font-size: 13px; font-weight: 500;
}
.result-section__tag--required { background: #fee2e2; color: #dc2626; }
.result-section__tag--plus { background: #fffbeb; color: #d97706; }
.result-section__tag--tag { background: #ecfeff; color: #0891b2; }

.tech-stack { display: flex; flex-direction: column; gap: 12px; }
.tech-stack__item { display: flex; flex-direction: column; gap: 6px; }
.tech-stack__bar {
  height: 8px; background: #e5edf5; border-radius: 4px;
  position: relative; overflow: hidden;
}
.tech-stack__bar::before {
  content: ''; position: absolute; left: 0; top: 0; bottom: 0;
  background: linear-gradient(90deg, #0891b2 0%, #22d3ee 100%);
  border-radius: 4px;
}
.tech-stack__info { display: flex; justify-content: space-between; align-items: center; }
.tech-stack__name { font-size: 13px; font-weight: 500; color: #334155; }
.tech-stack__percentage { font-size: 12px; color: #64748b; }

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

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .result-card__info { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .step-nav { flex-wrap: wrap; gap: 16px; }
  .step-nav__line { display: none; }
  .step-nav__item { flex-direction: row; gap: 8px; }
}
</style>

