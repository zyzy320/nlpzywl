<template>
  <div class="gap-diagnosis-page">
    <CandidateNavbar />

    <main class="gap-diagnosis-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>差距诊断</h1>
          <p>深入分析你与目标岗位之间的差距，制定针对性提升方案</p>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="diagnosis-overview">
            <div class="diagnosis-overview__header">
              <h3>差距概览</h3>
              <span class="diagnosis-overview__target">
                <i class="fas fa-bullseye"></i>
                目标岗位：{{ targetJob }}
              </span>
            </div>

            <div class="gap-stats">
              <div class="gap-stat gap-stat--high">
                <span class="gap-stat__value">{{ highPriorityGaps.length }}</span>
                <span class="gap-stat__label">高优先级差距</span>
              </div>
              <div class="gap-stat gap-stat--medium">
                <span class="gap-stat__value">{{ mediumPriorityGaps.length }}</span>
                <span class="gap-stat__label">中优先级差距</span>
              </div>
              <div class="gap-stat gap-stat--low">
                <span class="gap-stat__value">{{ lowPriorityGaps.length }}</span>
                <span class="gap-stat__label">低优先级差距</span>
              </div>
            </div>
          </div>

          <div class="gap-list">
            <div class="gap-list__header">
              <h3>差距详情</h3>
              <div class="gap-list__filters">
                <button
                  v-for="filter in filters"
                  :key="filter.id"
                  class="gap-list__filter"
                  :class="{ 'gap-list__filter--active': activeFilter === filter.id }"
                  @click="activeFilter = filter.id"
                >
                  {{ filter.name }}
                </button>
              </div>
            </div>

            <div class="gap-cards">
              <div
                v-for="gap in filteredGaps"
                :key="gap.id"
                class="gap-card"
                :class="['gap-card--' + gap.priority]"
              >
                <div class="gap-card__header">
                  <div class="gap-card__priority">
                    <span :class="['gap-card__priority-badge', gap.priority]">
                      {{ getPriorityText(gap.priority) }}
                    </span>
                    <span class="gap-card__category">{{ gap.category }}</span>
                  </div>
                  <div class="gap-card__progress">
                    <span class="gap-card__progress-value">{{ gap.gap }}%</span>
                    <span class="gap-card__progress-label">差距</span>
                  </div>
                </div>

                <h4 class="gap-card__title">{{ gap.title }}</h4>
                <p class="gap-card__description">{{ gap.description }}</p>

                <div class="gap-card__comparison">
                  <div class="gap-card__comparison-item">
                    <span class="gap-card__comparison-label">岗位要求</span>
                    <span class="gap-card__comparison-value">{{ gap.required }}</span>
                  </div>
                  <div class="gap-card__comparison-arrow">
                    <i class="fas fa-arrow-right"></i>
                  </div>
                  <div class="gap-card__comparison-item">
                    <span class="gap-card__comparison-label">当前水平</span>
                    <span class="gap-card__comparison-value gap-card__comparison-value--current">{{ gap.current }}</span>
                  </div>
                </div>

                <div class="gap-card__bar-wrapper">
                  <div class="gap-card__bar-bg"></div>
                  <div class="gap-card__bar-current" :style="{ width: (100 - gap.gap) + '%' }"></div>
                </div>

                <div class="gap-card__actions">
                  <button class="gap-card__btn gap-card__btn--primary" @click="handleLearn(gap)">
                    <i class="fas fa-book"></i>
                    开始学习
                  </button>
                  <button class="gap-card__btn gap-card__btn--secondary">
                    <i class="fas fa-check-circle"></i>
                    标记掌握
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div class="diagnosis-chart">
            <div class="diagnosis-chart__header">
              <h3>差距分布分析</h3>
            </div>
            <div class="chart-container">
              <div class="chart-ring">
                <svg viewBox="0 0 200 200" class="ring-svg">
                  <circle cx="100" cy="100" r="70" fill="none" stroke="#e2e8f0" stroke-width="20" />
                  <circle cx="100" cy="100" r="70" fill="none" stroke="#ef4444" stroke-width="20" stroke-dasharray="330 1000" stroke-dashoffset="0" stroke-linecap="round" />
                  <circle cx="100" cy="100" r="70" fill="none" stroke="#f59e0b" stroke-width="20" stroke-dasharray="220 1000" stroke-dashoffset="-330" stroke-linecap="round" />
                  <circle cx="100" cy="100" r="70" fill="none" stroke="#22c55e" stroke-width="20" stroke-dasharray="110 1000" stroke-dashoffset="-550" stroke-linecap="round" />
                  <text x="100" y="95" text-anchor="middle" class="ring-center-text">差距</text>
                  <text x="100" y="115" text-anchor="middle" class="ring-center-value">{{ totalGap }}%</text>
                </svg>
              </div>
              <div class="chart-legend">
                <div class="chart-legend__item">
                  <span class="chart-legend__color chart-legend__color--high"></span>
                  <span class="chart-legend__label">高优先级 ({{ highPercentage }}%)</span>
                </div>
                <div class="chart-legend__item">
                  <span class="chart-legend__color chart-legend__color--medium"></span>
                  <span class="chart-legend__label">中优先级 ({{ mediumPercentage }}%)</span>
                </div>
                <div class="chart-legend__item">
                  <span class="chart-legend__color chart-legend__color--low"></span>
                  <span class="chart-legend__label">低优先级 ({{ lowPercentage }}%)</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="action-card">
            <div class="action-card__content">
              <i class="fas fa-chart-line"></i>
              <div>
                <h4>差距分析完成</h4>
                <p>共识别 {{ allGaps.length }} 项差距</p>
              </div>
            </div>
            <router-link to="/candidate/learningPath" class="action-card__btn">
              <i class="fas fa-arrow-right"></i>
              生成学习路线
            </router-link>
          </div>

          <div class="priority-guide">
            <h3>
              <i class="fas fa-info-circle"></i>
              优先级说明
            </h3>
            <div class="priority-guide__item">
              <span class="priority-guide__badge priority-guide__badge--high"></span>
              <div>
                <span class="priority-guide__title">高优先级</span>
                <span class="priority-guide__desc">核心技能，岗位硬性要求</span>
              </div>
            </div>
            <div class="priority-guide__item">
              <span class="priority-guide__badge priority-guide__badge--medium"></span>
              <div>
                <span class="priority-guide__title">中优先级</span>
                <span class="priority-guide__desc">重要技能，提升竞争力</span>
              </div>
            </div>
            <div class="priority-guide__item">
              <span class="priority-guide__badge priority-guide__badge--low"></span>
              <div>
                <span class="priority-guide__title">低优先级</span>
                <span class="priority-guide__desc">辅助技能，锦上添花</span>
              </div>
            </div>
          </div>

          <div class="quick-stats">
            <h3>
              <i class="fas fa-trophy"></i>
              快速统计
            </h3>
            <div class="quick-stat">
              <span class="quick-stat__value">{{ totalGap }}%</span>
              <span class="quick-stat__label">总差距</span>
            </div>
            <div class="quick-stat">
              <span class="quick-stat__value">{{ avgGap }}%</span>
              <span class="quick-stat__label">平均差距</span>
            </div>
            <div class="quick-stat">
              <span class="quick-stat__value">{{ estimatedDays }}</span>
              <span class="quick-stat__label">预计提升天数</span>
            </div>
          </div>

          <div class="tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              提升建议
            </h3>
            <ul>
              <li>优先解决高优先级差距</li>
              <li>制定合理的学习计划</li>
              <li>通过实战项目巩固技能</li>
              <li>定期复盘学习进度</li>
            </ul>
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

const targetJob = ref('Java开发工程师')
const activeFilter = ref('all')

const filters = [
  { id: 'all', name: '全部' },
  { id: 'high', name: '高优先级' },
  { id: 'medium', name: '中优先级' },
  { id: 'low', name: '低优先级' }
]

const allGaps = ref([
  { id: 1, title: 'Redis深入应用', category: '技术技能', priority: 'high', gap: 40, required: '熟练掌握', current: '了解', description: '需要深入学习Redis的高级特性，包括分布式锁、缓存策略、数据结构等。' },
  { id: 2, title: '微服务架构设计', category: '技术技能', priority: 'high', gap: 35, required: '掌握', current: '了解', description: '需要学习微服务架构设计原则、服务治理、熔断降级等知识。' },
  { id: 3, title: 'Docker容器化', category: '技术技能', priority: 'medium', gap: 30, required: '掌握', current: '入门', description: '需要学习Docker的基本概念、镜像构建、容器编排等。' },
  { id: 4, title: 'Kubernetes基础', category: '技术技能', priority: 'medium', gap: 45, required: '了解', current: '零基础', description: '需要学习Kubernetes的核心概念、部署配置、服务发现等。' },
  { id: 5, title: '消息队列', category: '技术技能', priority: 'medium', gap: 25, required: '了解', current: '了解', description: '需要学习消息队列的使用场景、常见消息中间件特性。' },
  { id: 6, title: '系统设计能力', category: '综合能力', priority: 'high', gap: 30, required: '良好', current: '一般', description: '需要提升系统设计能力，包括架构选型、性能优化、扩展性设计。' },
  { id: 7, title: '代码审查', category: '软技能', priority: 'low', gap: 20, required: '熟练', current: '一般', description: '需要学习代码审查的方法和技巧，提高代码质量意识。' },
  { id: 8, title: '技术文档编写', category: '软技能', priority: 'low', gap: 15, required: '良好', current: '一般', description: '需要提升技术文档编写能力，包括设计文档、接口文档等。' }
])

const highPriorityGaps = computed(() => allGaps.value.filter(g => g.priority === 'high'))
const mediumPriorityGaps = computed(() => allGaps.value.filter(g => g.priority === 'medium'))
const lowPriorityGaps = computed(() => allGaps.value.filter(g => g.priority === 'low'))

const filteredGaps = computed(() => {
  if (activeFilter.value === 'all') return allGaps.value
  return allGaps.value.filter(g => g.priority === activeFilter.value)
})

const totalGap = computed(() => {
  const sum = allGaps.value.reduce((acc, g) => acc + g.gap, 0)
  return Math.round(sum / allGaps.value.length)
})

const avgGap = computed(() => totalGap.value)

const estimatedDays = computed(() => {
  const highDays = highPriorityGaps.value.reduce((acc, g) => acc + Math.ceil(g.gap / 5), 0)
  const mediumDays = mediumPriorityGaps.value.reduce((acc, g) => acc + Math.ceil(g.gap / 8), 0)
  const lowDays = lowPriorityGaps.value.reduce((acc, g) => acc + Math.ceil(g.gap / 10), 0)
  return highDays + mediumDays + lowDays
})

const highPercentage = computed(() => {
  const total = allGaps.value.reduce((acc, g) => acc + g.gap, 0)
  const high = highPriorityGaps.value.reduce((acc, g) => acc + g.gap, 0)
  return Math.round((high / total) * 100)
})

const mediumPercentage = computed(() => {
  const total = allGaps.value.reduce((acc, g) => acc + g.gap, 0)
  const medium = mediumPriorityGaps.value.reduce((acc, g) => acc + g.gap, 0)
  return Math.round((medium / total) * 100)
})

const lowPercentage = computed(() => {
  return 100 - highPercentage.value - mediumPercentage.value
})

const getPriorityText = (priority) => {
  const map = { high: '高优先级', medium: '中优先级', low: '低优先级' }
  return map[priority] || priority
}

const handleLearn = (gap) => {
  ElMessage.info(`开始学习「${gap.title}」`)
}
</script>

<style scoped>
.gap-diagnosis-page { min-height: 100vh; background: #f4f7fb; }

.gap-diagnosis-page__main {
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

.diagnosis-overview {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.diagnosis-overview__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.diagnosis-overview__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.diagnosis-overview__target {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 12px; background: #f0fdf4; color: #166534;
  border-radius: 6px; font-size: 13px; font-weight: 600;
}

.gap-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.gap-stat { text-align: center; padding: 20px; border-radius: 8px; }
.gap-stat--high { background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%); }
.gap-stat--medium { background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%); }
.gap-stat--low { background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%); }
.gap-stat__value { font-size: 36px; font-weight: 900; display: block; }
.gap-stat--high .gap-stat__value { color: #dc2626; }
.gap-stat--medium .gap-stat__value { color: #d97706; }
.gap-stat--low .gap-stat__value { color: #16a34a; }
.gap-stat__label { font-size: 13px; color: #64748b; }

.gap-list {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.gap-list__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.gap-list__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.gap-list__filters { display: flex; gap: 8px; }
.gap-list__filter {
  padding: 6px 14px; background: #f1f5f9; color: #64748b;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 500;
  cursor: pointer;
}
.gap-list__filter--active { background: #0891b2; color: #ffffff; }

.gap-cards { display: flex; flex-direction: column; gap: 16px; }

.gap-card { padding: 20px; border-radius: 8px; border-left: 4px solid; }
.gap-card--high { background: #fff5f5; border-color: #ef4444; }
.gap-card--medium { background: #fffbeb; border-color: #f59e0b; }
.gap-card--low { background: #f0fdf4; border-color: #22c55e; }

.gap-card__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.gap-card__priority { display: flex; gap: 8px; }
.gap-card__priority-badge { padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 600; }
.gap-card--high .gap-card__priority-badge { background: #fee2e2; color: #dc2626; }
.gap-card--medium .gap-card__priority-badge { background: #fef3c7; color: #d97706; }
.gap-card--low .gap-card__priority-badge { background: #dcfce7; color: #166534; }
.gap-card__category { padding: 4px 10px; background: rgba(255,255,255,0.8); border-radius: 4px; font-size: 12px; color: #64748b; }

.gap-card__progress { text-align: right; }
.gap-card__progress-value { font-size: 24px; font-weight: 900; display: block; }
.gap-card--high .gap-card__progress-value { color: #dc2626; }
.gap-card--medium .gap-card__progress-value { color: #d97706; }
.gap-card--low .gap-card__progress-value { color: #16a34a; }
.gap-card__progress-label { font-size: 12px; color: #64748b; }

.gap-card__title { margin: 0 0 8px; font-size: 16px; font-weight: 700; color: #132238; }
.gap-card__description { margin: 0 0 16px; font-size: 14px; color: #64748b; line-height: 1.5; }

.gap-card__comparison { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; }
.gap-card__comparison-item { flex: 1; }
.gap-card__comparison-label { font-size: 12px; color: #64748b; display: block; }
.gap-card__comparison-value { font-size: 14px; font-weight: 600; color: #334155; }
.gap-card__comparison-value--current { color: #0891b2; }
.gap-card__comparison-arrow { color: #cbd5e1; font-size: 16px; }

.gap-card__bar-wrapper { height: 8px; background: #e2e8f0; border-radius: 4px; margin-bottom: 16px; overflow: hidden; position: relative; }
.gap-card__bar-bg { position: absolute; left: 0; top: 0; bottom: 0; right: 0; background: #e2e8f0; }
.gap-card__bar-current { position: absolute; left: 0; top: 0; bottom: 0; background: #0891b2; border-radius: 4px; }

.gap-card__actions { display: flex; gap: 10px; }
.gap-card__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; border-radius: 6px;
  font-size: 13px; font-weight: 600;
  cursor: pointer; border: none;
}
.gap-card__btn--primary { background: #0891b2; color: #ffffff; }
.gap-card__btn--primary:hover { background: #0e7490; }
.gap-card__btn--secondary { background: rgba(255,255,255,0.8); color: #64748b; }

.diagnosis-chart {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.diagnosis-chart__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }
.chart-container { display: flex; align-items: center; justify-content: center; gap: 40px; }
.chart-ring { width: 200px; height: 200px; }
.ring-svg { width: 100%; height: 100%; }
.ring-center-text { font-size: 14px; fill: #64748b; }
.ring-center-value { font-size: 28px; font-weight: 900; fill: #0891b2; }
.chart-legend { display: flex; flex-direction: column; gap: 12px; }
.chart-legend__item { display: flex; align-items: center; gap: 8px; }
.chart-legend__color { width: 16px; height: 16px; border-radius: 4px; }
.chart-legend__color--high { background: #ef4444; }
.chart-legend__color--medium { background: #f59e0b; }
.chart-legend__color--low { background: #22c55e; }
.chart-legend__label { font-size: 13px; color: #64748b; }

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

.priority-guide {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.priority-guide h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.priority-guide__item { display: flex; align-items: center; gap: 12px; padding: 10px 0; }
.priority-guide__badge { width: 12px; height: 12px; border-radius: 4px; }
.priority-guide__badge--high { background: #ef4444; }
.priority-guide__badge--medium { background: #f59e0b; }
.priority-guide__badge--low { background: #22c55e; }
.priority-guide__title { font-size: 14px; font-weight: 600; color: #334155; display: block; }
.priority-guide__desc { font-size: 12px; color: #64748b; }

.quick-stats {
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  border: 1px solid #67e8f9;
  border-radius: 8px; padding: 20px;
}
.quick-stats h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #0e7490; display: flex; align-items: center; gap: 8px;
}
.quick-stat { text-align: center; padding: 12px 0; border-bottom: 1px solid #cffafe; }
.quick-stat:last-child { border-bottom: none; }
.quick-stat__value { font-size: 28px; font-weight: 900; color: #0f766e; display: block; }
.quick-stat__label { font-size: 13px; color: #0e7490; }

.tips-card {
  background: #fefce8; border: 1px solid #fde047;
  border-radius: 8px; padding: 20px;
}
.tips-card h3 {
  margin: 0 0 12px; font-size: 15px; font-weight: 700;
  color: #854d0e; display: flex; align-items: center; gap: 8px;
}
.tips-card ul { margin: 0; padding: 0; list-style: none; }
.tips-card li { padding: 6px 0; font-size: 13px; color: #92400e; }

@media (max-width: 1200px) {
  .content-layout { grid-template-columns: 1fr; }
  .content-layout__sidebar { position: static; }
  .gap-stats { grid-template-columns: repeat(3, 1fr); }
  .chart-container { flex-direction: column; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .gap-stats { grid-template-columns: 1fr; }
}
</style>

