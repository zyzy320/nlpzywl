<template>
  <div class="skill-profile-page">
    <CandidateNavbar />

    <main class="skill-profile-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>个人技能画像</h1>
          <p>全面分析你的技能掌握情况，了解自身优势与不足</p>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="overview-card">
            <div class="overview-card__header">
              <h3>技能画像概览</h3>
              <button class="overview-card__btn" @click="refreshProfile">
                <i class="fas fa-sync-alt"></i>
                刷新分析
              </button>
            </div>

            <div class="overview-stats">
              <div class="overview-stat">
                <span class="overview-stat__value">{{ profileStats.totalSkills }}</span>
                <span class="overview-stat__label">技能总数</span>
              </div>
              <div class="overview-stat">
                <span class="overview-stat__value">{{ profileStats.avgProficiency }}%</span>
                <span class="overview-stat__label">平均熟练度</span>
              </div>
              <div class="overview-stat">
                <span class="overview-stat__value">{{ profileStats.expertCount }}</span>
                <span class="overview-stat__label">精通技能</span>
              </div>
              <div class="overview-stat">
                <span class="overview-stat__value">{{ profileStats.developingCount }}</span>
                <span class="overview-stat__label">待提升技能</span>
              </div>
            </div>
          </div>

          <div class="skill-categories">
            <div class="skill-categories__header">
              <h3>技能分类</h3>
            </div>

            <div class="category-tabs">
              <button
                v-for="category in categories"
                :key="category.id"
                class="category-tab"
                :class="{ 'category-tab--active': activeCategory === category.id }"
                @click="activeCategory = category.id"
              >
                <i :class="category.icon"></i>
                {{ category.name }}
              </button>
            </div>

            <div class="category-content">
              <div v-for="skill in filteredSkills" :key="skill.id" class="skill-item">
                <div class="skill-item__header">
                  <div class="skill-item__title-wrapper">
                    <h4 class="skill-item__name">{{ skill.name }}</h4>
                    <span :class="['skill-item__level', skill.level]">{{ getLevelText(skill.level) }}</span>
                  </div>
                  <span class="skill-item__proficiency">{{ skill.proficiency }}%</span>
                </div>

                <div class="skill-item__progress">
                  <div class="skill-item__progress-bar" :style="{ width: skill.proficiency + '%' }"></div>
                </div>

                <div class="skill-item__info">
                  <span class="skill-item__info-item">
                    <i class="fas fa-calendar"></i>
                    使用时长: {{ skill.experience }}
                  </span>
                  <span class="skill-item__info-item">
                    <i class="fas fa-award"></i>
                    证书: {{ skill.certifications }}
                  </span>
                  <span class="skill-item__info-item">
                    <i class="fas fa-project-diagram"></i>
                    项目数: {{ skill.projects }}
                  </span>
                </div>

                <div class="skill-item__tags">
                  <span v-for="tag in skill.tags" :key="tag" class="skill-item__tag">{{ tag }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="skill-radar">
            <div class="skill-radar__header">
              <h3>技能雷达图</h3>
            </div>
            <div class="radar-chart">
              <svg viewBox="0 0 300 300" class="radar-svg">
                <polygon
                  v-for="(level, index) in radarLevels"
                  :key="index"
                  :points="getPolygonPoints(level)"
                  class="radar-polygon"
                  :class="'radar-polygon--level-' + index"
                />
                <line
                  v-for="(axis, index) in radarAxes"
                  :key="'line-' + index"
                  x1="150"
                  y1="150"
                  :x2="getAxisPoint(axis.angle, 100).x"
                  :y2="getAxisPoint(axis.angle, 100).y"
                  class="radar-line"
                />
                <polygon
                  :points="getDataPoints()"
                  class="radar-data"
                />
                <text
                  v-for="(axis, index) in radarAxes"
                  :key="'label-' + index"
                  :x="getAxisPoint(axis.angle, 120).x"
                  :y="getAxisPoint(axis.angle, 120).y"
                  class="radar-label"
                  :text-anchor="axis.textAnchor"
                  :dy="axis.dy"
                >
                  {{ axis.label }}
                </text>
              </svg>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="strengths-card">
            <h3>
              <i class="fas fa-trophy"></i>
              优势技能
            </h3>
            <div class="strengths-card__list">
              <div v-for="skill in topSkills" :key="skill.id" class="strengths-card__item">
                <div class="strengths-card__rank">{{ skill.rank }}</div>
                <div class="strengths-card__content">
                  <span class="strengths-card__name">{{ skill.name }}</span>
                  <span class="strengths-card__proficiency">{{ skill.proficiency }}%</span>
                </div>
              </div>
            </div>
          </div>

          <div class="weaknesses-card">
            <h3>
              <i class="fas fa-target"></i>
              待提升技能
            </h3>
            <div class="weaknesses-card__list">
              <div v-for="skill in weakSkills" :key="skill.id" class="weaknesses-card__item">
                <div class="weaknesses-card__icon">
                  <i class="fas fa-arrow-up"></i>
                </div>
                <div class="weaknesses-card__content">
                  <span class="weaknesses-card__name">{{ skill.name }}</span>
                  <span class="weaknesses-card__proficiency">当前 {{ skill.proficiency }}%</span>
                </div>
              </div>
            </div>
          </div>

          <div class="recommendation-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              技能提升建议
            </h3>
            <ul class="recommendation-card__list">
              <li v-for="(rec, index) in recommendations" :key="index">
                <span class="recommendation-card__number">{{ index + 1 }}</span>
                {{ rec }}
              </li>
            </ul>
          </div>

          <div class="action-card">
            <button class="action-card__btn" @click="$router.push('/candidate/learningPath')">
              <i class="fas fa-graduation-cap"></i>
              生成学习路线
            </button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const activeCategory = ref('programming')

const categories = [
  { id: 'programming', name: '编程语言', icon: 'fas fa-code' },
  { id: 'framework', name: '开发框架', icon: 'fas fa-cubes' },
  { id: 'database', name: '数据库', icon: 'fas fa-database' },
  { id: 'tools', name: '开发工具', icon: 'fas fa-wrench' },
  { id: 'soft', name: '软技能', icon: 'fas fa-users' }
]

const skills = ref([
  { id: 1, name: 'Java', category: 'programming', proficiency: 85, level: 'expert', experience: '3年', certifications: 'Oracle OCP', projects: 8, tags: ['后端', '企业级'] },
  { id: 2, name: 'Python', category: 'programming', proficiency: 72, level: 'advanced', experience: '2年', certifications: '无', projects: 5, tags: ['数据分析', 'AI'] },
  { id: 3, name: 'JavaScript', category: 'programming', proficiency: 65, level: 'intermediate', experience: '1.5年', certifications: '无', projects: 4, tags: ['前端', 'Node.js'] },
  { id: 4, name: 'Spring Boot', category: 'framework', proficiency: 82, level: 'expert', experience: '2.5年', certifications: '无', projects: 6, tags: ['后端', '微服务'] },
  { id: 5, name: 'Vue.js', category: 'framework', proficiency: 60, level: 'intermediate', experience: '1年', certifications: '无', projects: 3, tags: ['前端', 'UI'] },
  { id: 6, name: 'MySQL', category: 'database', proficiency: 78, level: 'advanced', experience: '3年', certifications: 'MySQL DBA', projects: 7, tags: ['关系型', '性能优化'] },
  { id: 7, name: 'Redis', category: 'database', proficiency: 68, level: 'intermediate', experience: '2年', certifications: '无', projects: 4, tags: ['缓存', '分布式'] },
  { id: 8, name: 'Git', category: 'tools', proficiency: 80, level: 'expert', experience: '3年', certifications: '无', projects: 10, tags: ['版本控制', '协作'] },
  { id: 9, name: 'Docker', category: 'tools', proficiency: 55, level: 'beginner', experience: '6个月', certifications: '无', projects: 2, tags: ['容器化', 'DevOps'] },
  { id: 10, name: 'Kubernetes', category: 'tools', proficiency: 45, level: 'beginner', experience: '3个月', certifications: 'CKA备考中', projects: 1, tags: ['编排', '云原生'] },
  { id: 11, name: '团队协作', category: 'soft', proficiency: 75, level: 'advanced', experience: '3年', certifications: '无', projects: 0, tags: ['沟通', '敏捷'] },
  { id: 12, name: '项目管理', category: 'soft', proficiency: 58, level: 'intermediate', experience: '1年', certifications: 'PMP备考中', projects: 0, tags: ['计划', '协调'] }
])

const filteredSkills = computed(() => {
  return skills.value.filter(s => s.category === activeCategory.value)
})

const profileStats = computed(() => {
  const total = skills.value.length
  const avg = Math.round(skills.value.reduce((acc, s) => acc + s.proficiency, 0) / total)
  const expert = skills.value.filter(s => s.level === 'expert').length
  const developing = skills.value.filter(s => s.level === 'beginner' || s.level === 'intermediate').length
  return { totalSkills: total, avgProficiency: avg, expertCount: expert, developingCount: developing }
})

const topSkills = computed(() => {
  return skills.value
    .sort((a, b) => b.proficiency - a.proficiency)
    .slice(0, 5)
    .map((s, i) => ({ ...s, rank: i + 1 }))
})

const weakSkills = computed(() => {
  return skills.value
    .sort((a, b) => a.proficiency - b.proficiency)
    .slice(0, 5)
})

const recommendations = [
  '建议重点提升Docker和Kubernetes技能，云原生是未来趋势',
  'JavaScript熟练度需加强，可学习ES6+新特性',
  'Vue.js可深入学习组合式API和性能优化',
  '考虑获取CKA认证提升云原生能力',
  '项目管理能力可通过实际项目锻炼提升'
]

const radarLevels = [20, 40, 60, 80, 100]
const radarAxes = [
  { label: '编程语言', angle: 0, textAnchor: 'middle', dy: '-10' },
  { label: '开发框架', angle: 72, textAnchor: 'middle', dy: '-10' },
  { label: '数据库', angle: 144, textAnchor: 'middle', dy: '-10' },
  { label: '开发工具', angle: 216, textAnchor: 'middle', dy: '20' },
  { label: '软技能', angle: 288, textAnchor: 'middle', dy: '20' }
]

const getLevelText = (level) => {
  const map = { expert: '精通', advanced: '熟练', intermediate: '掌握', beginner: '入门' }
  return map[level] || level
}

const getAxisPoint = (angle, radius) => {
  const rad = (angle * Math.PI) / 180
  return {
    x: 150 + radius * Math.cos(rad),
    y: 150 + radius * Math.sin(rad)
  }
}

const getPolygonPoints = (radius) => {
  return radarAxes
    .map(axis => {
      const point = getAxisPoint(axis.angle, radius)
      return `${point.x},${point.y}`
    })
    .join(' ')
}

const getDataPoints = () => {
  const categoryData = {}
  skills.value.forEach(s => {
    if (!categoryData[s.category]) categoryData[s.category] = []
    categoryData[s.category].push(s.proficiency)
  })

  const avgData = radarAxes.map(axis => {
    const categoryId = categories.find(c => c.name === axis.label)?.id
    const data = categoryData[categoryId] || []
    if (data.length === 0) return 50
    return Math.round(data.reduce((a, b) => a + b, 0) / data.length)
  })

  return avgData.map((val, i) => {
    const point = getAxisPoint(radarAxes[i].angle, val)
    return `${point.x},${point.y}`
  }).join(' ')
}

const refreshProfile = () => {
  ElMessage.info('技能画像已刷新')
}
</script>

<style scoped>
.skill-profile-page { min-height: 100vh; background: #f4f7fb; }

.skill-profile-page__main {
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
.overview-card__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 600;
  cursor: pointer;
}
.overview-card__btn:hover { background: #0e7490; }

.overview-stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.overview-stat { text-align: center; padding: 16px; background: #f8fafc; border-radius: 8px; }
.overview-stat__value { font-size: 32px; font-weight: 900; color: #0f766e; display: block; }
.overview-stat__label { font-size: 13px; color: #64748b; }

.skill-categories {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.skill-categories__header h3 { margin: 0 0 16px; font-size: 18px; font-weight: 700; color: #132238; }

.category-tabs { display: flex; gap: 8px; margin-bottom: 20px; flex-wrap: wrap; }
.category-tab {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; background: #f1f5f9; color: #64748b;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 600;
  cursor: pointer; transition: all 0.2s ease;
}
.category-tab:hover { background: #e2e8f0; }
.category-tab--active { background: #0891b2; color: #ffffff; }

.category-content { display: flex; flex-direction: column; gap: 16px; }

.skill-item {
  padding: 16px; background: #f8fafc; border-radius: 8px;
  border-left: 4px solid #0891b2;
}
.skill-item__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.skill-item__title-wrapper { display: flex; align-items: center; gap: 10px; }
.skill-item__name { margin: 0; font-size: 16px; font-weight: 700; color: #132238; }
.skill-item__level { padding: 3px 8px; border-radius: 4px; font-size: 11px; font-weight: 600; }
.skill-item__level.expert { background: #dcfce7; color: #16a34a; }
.skill-item__level.advanced { background: #dbeafe; color: #2563eb; }
.skill-item__level.intermediate { background: #fef3c7; color: #d97706; }
.skill-item__level.beginner { background: #fee2e2; color: #dc2626; }

.skill-item__proficiency { font-size: 18px; font-weight: 700; color: #0f766e; }

.skill-item__progress { height: 6px; background: #e2e8f0; border-radius: 3px; margin-bottom: 10px; overflow: hidden; }
.skill-item__progress-bar { height: 100%; background: linear-gradient(90deg, #0891b2 0%, #22d3ee 100%); border-radius: 3px; transition: width 0.5s ease; }

.skill-item__info { display: flex; gap: 16px; margin-bottom: 10px; flex-wrap: wrap; }
.skill-item__info-item { display: flex; align-items: center; gap: 4px; font-size: 12px; color: #64748b; }

.skill-item__tags { display: flex; flex-wrap: wrap; gap: 6px; }
.skill-item__tag { padding: 3px 8px; background: #e0f2fe; color: #0284c7; border-radius: 4px; font-size: 11px; font-weight: 500; }

.skill-radar {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.skill-radar__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }
.radar-chart { display: flex; justify-content: center; }
.radar-svg { width: 100%; max-width: 300px; }
.radar-polygon { fill: none; stroke: #e2e8f0; }
.radar-polygon--level-0 { stroke: #f1f5f9; }
.radar-polygon--level-1 { stroke: #e2e8f0; }
.radar-polygon--level-2 { stroke: #cbd5e1; }
.radar-polygon--level-3 { stroke: #94a3b8; }
.radar-polygon--level-4 { stroke: #64748b; }
.radar-line { stroke: #cbd5e1; }
.radar-data { fill: rgba(8, 145, 178, 0.3); stroke: #0891b2; stroke-width: 2; }
.radar-label { font-size: 12px; fill: #64748b; }

.strengths-card {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  border: 1px solid #86efac;
  border-radius: 8px; padding: 20px;
}
.strengths-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #166534; display: flex; align-items: center; gap: 8px;
}
.strengths-card__list { display: flex; flex-direction: column; gap: 12px; }
.strengths-card__item { display: flex; align-items: center; gap: 12px; }
.strengths-card__rank {
  width: 28px; height: 28px; border-radius: 50%;
  background: #16a34a; color: #ffffff;
  display: flex; align-items: center; justify-content: center;
  font-size: 13px; font-weight: 700;
}
.strengths-card__content { flex: 1; }
.strengths-card__name { font-size: 14px; font-weight: 600; color: #166534; display: block; }
.strengths-card__proficiency { font-size: 12px; color: #15803d; }

.weaknesses-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.weaknesses-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.weaknesses-card__list { display: flex; flex-direction: column; gap: 12px; }
.weaknesses-card__item { display: flex; align-items: center; gap: 12px; }
.weaknesses-card__icon {
  width: 28px; height: 28px; border-radius: 50%;
  background: #fef3c7; color: #d97706;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px;
}
.weaknesses-card__content { flex: 1; }
.weaknesses-card__name { font-size: 14px; font-weight: 600; color: #334155; display: block; }
.weaknesses-card__proficiency { font-size: 12px; color: #64748b; }

.recommendation-card {
  background: #fefce8; border: 1px solid #fde047;
  border-radius: 8px; padding: 20px;
}
.recommendation-card h3 {
  margin: 0 0 12px; font-size: 15px; font-weight: 700;
  color: #854d0e; display: flex; align-items: center; gap: 8px;
}
.recommendation-card__list { margin: 0; padding: 0; list-style: none; }
.recommendation-card__list li {
  padding: 8px 0; font-size: 13px; color: #92400e;
  display: flex; gap: 8px;
}
.recommendation-card__number {
  width: 20px; height: 20px; border-radius: 50%;
  background: #fde047; color: #854d0e;
  display: flex; align-items: center; justify-content: center;
  font-size: 11px; font-weight: 700;
  flex-shrink: 0;
}

.action-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.action-card__btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  width: 100%; padding: 12px 24px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.action-card__btn:hover { background: #0e7490; }

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .overview-stats { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .overview-stats { grid-template-columns: 1fr; }
}
</style>

