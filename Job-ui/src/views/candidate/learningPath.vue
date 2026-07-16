<template>
  <div class="learning-path-page">
    <CandidateNavbar />

    <main class="learning-path-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>个性化学习路线</h1>
          <p>基于差距诊断结果，为你定制专属学习计划</p>
        </div>
      </section>

      <section class="content-layout">
        <div class="content-layout__main">
          <div class="path-overview">
            <div class="path-overview__header">
              <h3>学习路线概览</h3>
              <button class="path-overview__btn" @click="regeneratePath">
                <i class="fas fa-refresh"></i>
                重新生成
              </button>
            </div>

            <div class="path-stats">
              <div class="path-stat">
                <span class="path-stat__value">{{ learningPath.duration }}</span>
                <span class="path-stat__label">预计时长</span>
              </div>
              <div class="path-stat">
                <span class="path-stat__value">{{ learningPath.totalModules }}</span>
                <span class="path-stat__label">学习模块</span>
              </div>
              <div class="path-stat">
                <span class="path-stat__value">{{ learningPath.totalHours }}</span>
                <span class="path-stat__label">总学时</span>
              </div>
              <div class="path-stat">
                <span class="path-stat__value">{{ completedModules }}</span>
                <span class="path-stat__label">已完成</span>
              </div>
            </div>

            <div class="progress-bar-wrapper">
              <div class="progress-bar-bg"></div>
              <div class="progress-bar-fill" :style="{ width: progressPercentage + '%' }"></div>
              <span class="progress-bar-text">{{ progressPercentage }}% 完成</span>
            </div>
          </div>

          <div class="learning-phases">
            <div class="learning-phases__header">
              <h3>学习阶段</h3>
            </div>

            <div class="phases-timeline">
              <div
                v-for="(phase, phaseIndex) in learningPath.phases"
                :key="phase.id"
                class="phase-item"
                :class="{ 'phase-item--active': currentPhase === phaseIndex, 'phase-item--completed': phase.completed }"
              >
                <div class="phase-item__connector">
                  <div class="phase-item__dot"></div>
                  <div v-if="phaseIndex < learningPath.phases.length - 1" class="phase-item__line"></div>
                </div>
                <div class="phase-item__content">
                  <div class="phase-item__header">
                    <span class="phase-item__number">阶段 {{ phaseIndex + 1 }}</span>
                    <span :class="['phase-item__status', phase.completed ? 'completed' : phaseIndex === currentPhase ? 'active' : 'pending']">
                      {{ phase.completed ? '已完成' : phaseIndex === currentPhase ? '进行中' : '未开始' }}
                    </span>
                  </div>
                  <h4 class="phase-item__title">{{ phase.title }}</h4>
                  <p class="phase-item__description">{{ phase.description }}</p>
                  <div class="phase-item__meta">
                    <span class="phase-item__meta-item">
                      <i class="fas fa-clock"></i>
                      {{ phase.duration }}
                    </span>
                    <span class="phase-item__meta-item">
                      <i class="fas fa-book"></i>
                      {{ phase.modules }} 个模块
                    </span>
                  </div>

                  <div class="phase-item__modules">
                    <div
                      v-for="module in phase.modules"
                      :key="module.id"
                      class="module-card"
                      :class="{ 'module-card--completed': module.completed }"
                    >
                      <div class="module-card__checkbox" @click="toggleModule(module)">
                        <i v-if="module.completed" class="fas fa-check"></i>
                      </div>
                      <div class="module-card__info">
                        <h5 class="module-card__title">{{ module.title }}</h5>
                        <div class="module-card__meta">
                          <span class="module-card__time">{{ module.hours }}小时</span>
                          <span class="module-card__type">{{ module.type }}</span>
                        </div>
                      </div>
                      <button class="module-card__btn" @click="startModule(module)">
                        <i class="fas fa-play"></i>
                        开始
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="learning-resources">
            <div class="learning-resources__header">
              <h3>推荐学习资源</h3>
            </div>
            <div class="resources-grid">
              <div
                v-for="resource in recommendedResources"
                :key="resource.id"
                class="resource-card"
              >
                <div class="resource-card__icon">
                  <i :class="resource.icon"></i>
                </div>
                <div class="resource-card__content">
                  <h4 class="resource-card__title">{{ resource.title }}</h4>
                  <p class="resource-card__description">{{ resource.description }}</p>
                  <div class="resource-card__meta">
                    <span class="resource-card__source">{{ resource.source }}</span>
                    <span class="resource-card__type">{{ resource.type }}</span>
                  </div>
                </div>
                <button class="resource-card__btn" @click="openResource(resource)">
                  <i class="fas fa-external-link-alt"></i>
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="content-layout__sidebar">
          <div class="action-card">
            <div class="action-card__content">
              <i class="fas fa-rocket"></i>
              <div>
                <h4>开始学习</h4>
                <p>按计划学习，早日达成目标</p>
              </div>
            </div>
            <button class="action-card__btn" @click="startLearning">
              <i class="fas fa-play"></i>
              开始今日学习
            </button>
          </div>

          <div class="milestone-card">
            <h3>
              <i class="fas fa-flag"></i>
              里程碑
            </h3>
            <div class="milestone-card__list">
              <div
                v-for="milestone in milestones"
                :key="milestone.id"
                class="milestone-card__item"
                :class="{ 'milestone-card__item--completed': milestone.completed }"
              >
                <div class="milestone-card__checkbox">
                  <i v-if="milestone.completed" class="fas fa-check"></i>
                </div>
                <div class="milestone-card__content">
                  <span class="milestone-card__name">{{ milestone.name }}</span>
                  <span class="milestone-card__date">{{ milestone.date }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="schedule-card">
            <h3>
              <i class="fas fa-calendar"></i>
              学习安排
            </h3>
            <div class="schedule-card__list">
              <div
                v-for="day in weeklySchedule"
                :key="day.id"
                class="schedule-card__item"
              >
                <span class="schedule-card__day">{{ day.day }}</span>
                <span class="schedule-card__hours">{{ day.hours }}小时</span>
                <span class="schedule-card__content">{{ day.content }}</span>
              </div>
            </div>
          </div>

          <div class="tips-card">
            <h3>
              <i class="fas fa-lightbulb"></i>
              学习建议
            </h3>
            <ul>
              <li>每天保持1-2小时学习时间</li>
              <li>理论学习与实践相结合</li>
              <li>定期回顾复习已学内容</li>
              <li>通过项目实践巩固技能</li>
              <li>遇到问题及时记录和解决</li>
            </ul>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const currentPhase = ref(0)

const learningPath = reactive({
  duration: '8周',
  totalModules: 12,
  totalHours: 48,
  phases: [
    {
      id: 1,
      title: '基础巩固',
      description: '巩固核心技术基础，为后续学习打下坚实基础',
      duration: '2周',
      modules: [
        { id: 1, title: 'Redis高级特性', hours: 8, type: '视频课程', completed: true },
        { id: 2, title: 'Redis实战案例', hours: 6, type: '实战项目', completed: false },
        { id: 3, title: 'MySQL性能优化', hours: 6, type: '视频课程', completed: false }
      ],
      completed: false
    },
    {
      id: 2,
      title: '进阶提升',
      description: '学习微服务架构和容器化技术',
      duration: '3周',
      modules: [
        { id: 4, title: '微服务架构设计', hours: 8, type: '视频课程', completed: false },
        { id: 5, title: 'Spring Cloud实战', hours: 8, type: '实战项目', completed: false },
        { id: 6, title: 'Docker容器化', hours: 6, type: '视频课程', completed: false },
        { id: 7, title: 'Docker实战', hours: 4, type: '实战项目', completed: false }
      ],
      completed: false
    },
    {
      id: 3,
      title: '高级进阶',
      description: '深入学习Kubernetes和云原生技术',
      duration: '2周',
      modules: [
        { id: 8, title: 'Kubernetes基础', hours: 6, type: '视频课程', completed: false },
        { id: 9, title: 'K8s实战部署', hours: 6, type: '实战项目', completed: false },
        { id: 10, title: '消息队列应用', hours: 4, type: '视频课程', completed: false }
      ],
      completed: false
    },
    {
      id: 4,
      title: '综合实战',
      description: '完成综合项目，提升系统设计能力',
      duration: '1周',
      modules: [
        { id: 11, title: '系统设计实战', hours: 6, type: '实战项目', completed: false },
        { id: 12, title: '项目答辩', hours: 2, type: '考核', completed: false }
      ],
      completed: false
    }
  ]
})

const completedModules = computed(() => {
  return learningPath.phases.reduce((acc, phase) => {
    return acc + phase.modules.filter(m => m.completed).length
  }, 0)
})

const progressPercentage = computed(() => {
  return Math.round((completedModules.value / learningPath.totalModules) * 100)
})

const recommendedResources = [
  { id: 1, title: 'Redis设计与实现', description: '深入理解Redis内部机制', source: '书籍', type: '理论', icon: 'fas fa-book' },
  { id: 2, title: 'Spring Cloud微服务实战', description: '微服务架构落地实践', source: '课程', type: '视频', icon: 'fas fa-video' },
  { id: 3, title: 'Docker从入门到精通', description: '容器化技术全面讲解', source: '课程', type: '视频', icon: 'fas fa-video' },
  { id: 4, title: 'Kubernetes权威指南', description: 'K8s官方认证学习资料', source: '书籍', type: '理论', icon: 'fas fa-book' }
]

const milestones = [
  { id: 1, name: '完成Redis学习', date: '第2周', completed: false },
  { id: 2, name: '完成微服务模块', date: '第5周', completed: false },
  { id: 3, name: '完成K8s学习', date: '第7周', completed: false },
  { id: 4, name: '完成综合项目', date: '第8周', completed: false }
]

const weeklySchedule = [
  { id: 1, day: '周一', hours: 1.5, content: 'Redis学习' },
  { id: 2, day: '周二', hours: 1.5, content: 'MySQL优化' },
  { id: 3, day: '周三', hours: 2, content: '微服务架构' },
  { id: 4, day: '周四', hours: 1.5, content: 'Docker学习' },
  { id: 5, day: '周五', hours: 1.5, content: '实战项目' },
  { id: 6, day: '周六', hours: 2, content: '复习总结' },
  { id: 7, day: '周日', hours: 1, content: '休息' }
]

const toggleModule = (module) => {
  module.completed = !module.completed
  if (module.completed) {
    ElMessage.success(`已标记「${module.title}」为完成`)
  }
}

const startModule = (module) => {
  ElMessage.info(`开始学习「${module.title}」`)
}

const regeneratePath = () => {
  ElMessage.info('学习路线已重新生成')
}

const startLearning = () => {
  ElMessage.success('开始今日学习！加油！')
}

const openResource = (resource) => {
  ElMessage.info(`打开资源「${resource.title}」`)
}
</script>

<style scoped>
.learning-path-page { min-height: 100vh; background: #f4f7fb; }

.learning-path-page__main {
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

.path-overview {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.path-overview__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.path-overview__header h3 { margin: 0; font-size: 18px; font-weight: 700; color: #132238; }
.path-overview__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 13px; font-weight: 600;
  cursor: pointer;
}
.path-overview__btn:hover { background: #0e7490; }

.path-stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.path-stat { text-align: center; padding: 16px; background: #f8fafc; border-radius: 8px; }
.path-stat__value { font-size: 28px; font-weight: 900; color: #0f766e; display: block; }
.path-stat__label { font-size: 13px; color: #64748b; }

.progress-bar-wrapper { position: relative; height: 12px; background: #e2e8f0; border-radius: 6px; overflow: hidden; }
.progress-bar-bg { position: absolute; left: 0; top: 0; bottom: 0; right: 0; background: #e2e8f0; }
.progress-bar-fill { position: absolute; left: 0; top: 0; bottom: 0; background: linear-gradient(90deg, #0891b2 0%, #22d3ee 100%); border-radius: 6px; }
.progress-bar-text { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); font-size: 12px; font-weight: 600; color: #0f766e; }

.learning-phases {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.learning-phases__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }

.phases-timeline { position: relative; }

.phase-item { display: flex; gap: 24px; margin-bottom: 32px; }
.phase-item:last-child { margin-bottom: 0; }
.phase-item--active .phase-item__dot { background: linear-gradient(135deg, #0891b2 0%, #0e7490 100%); }
.phase-item--completed .phase-item__dot { background: #16a34a; }
.phase-item--completed .phase-item__line { background: #16a34a; }

.phase-item__connector { display: flex; flex-direction: column; align-items: center; width: 24px; flex-shrink: 0; }
.phase-item__dot {
  width: 20px; height: 20px; border-radius: 50%;
  background: #cbd5e1; border: 3px solid #ffffff;
  box-shadow: 0 0 0 2px #cbd5e1;
}
.phase-item__line { flex: 1; width: 2px; background: #e2e8f0; margin-top: 8px; }

.phase-item__content { flex: 1; }
.phase-item__header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.phase-item__number { padding: 4px 10px; background: #f1f5f9; color: #64748b; border-radius: 4px; font-size: 12px; font-weight: 600; }
.phase-item__status { padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: 600; }
.phase-item__status.completed { background: #dcfce7; color: #16a34a; }
.phase-item__status.active { background: #e0f2fe; color: #0284c7; }
.phase-item__status.pending { background: #f1f5f9; color: #94a3b8; }

.phase-item__title { margin: 0 0 8px; font-size: 18px; font-weight: 700; color: #132238; }
.phase-item__description { margin: 0 0 12px; font-size: 14px; color: #64748b; }
.phase-item__meta { display: flex; gap: 16px; margin-bottom: 16px; }
.phase-item__meta-item { display: flex; align-items: center; gap: 4px; font-size: 13px; color: #64748b; }

.phase-item__modules { display: flex; flex-direction: column; gap: 10px; }

.module-card {
  display: flex; align-items: center; gap: 12px;
  padding: 14px; background: #f8fafc; border-radius: 8px;
  border-left: 3px solid #e2e8f0;
}
.module-card--completed { background: #f0fdf4; border-color: #16a34a; }

.module-card__checkbox {
  width: 22px; height: 22px; border-radius: 4px;
  border: 2px solid #cbd5e1; background: #ffffff;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
}
.module-card--completed .module-card__checkbox { background: #16a34a; border-color: #16a34a; }
.module-card__checkbox i { font-size: 12px; color: #ffffff; }

.module-card__info { flex: 1; }
.module-card__title { margin: 0 0 4px; font-size: 14px; font-weight: 600; color: #334155; }
.module-card__meta { display: flex; gap: 12px; }
.module-card__time, .module-card__type { font-size: 12px; color: #64748b; }
.module-card__type { padding: 2px 6px; background: #e0f2fe; color: #0284c7; border-radius: 4px; }

.module-card__btn {
  padding: 6px 14px; background: #0891b2; color: #ffffff;
  border: none; border-radius: 6px; font-size: 12px; font-weight: 600;
  cursor: pointer; display: inline-flex; align-items: center; gap: 4px;
}

.learning-resources {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
}
.learning-resources__header h3 { margin: 0 0 20px; font-size: 18px; font-weight: 700; color: #132238; }

.resources-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }

.resource-card {
  display: flex; gap: 14px; padding: 16px;
  background: #f8fafc; border-radius: 8px;
}
.resource-card__icon {
  width: 48px; height: 48px; border-radius: 8px;
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  display: flex; align-items: center; justify-content: center;
  font-size: 20px; color: #0284c7;
  flex-shrink: 0;
}
.resource-card__content { flex: 1; }
.resource-card__title { margin: 0 0 4px; font-size: 14px; font-weight: 600; color: #334155; }
.resource-card__description { margin: 0 0 8px; font-size: 13px; color: #64748b; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.resource-card__meta { display: flex; gap: 10px; }
.resource-card__source, .resource-card__type { font-size: 11px; padding: 2px 6px; border-radius: 4px; }
.resource-card__source { background: #f1f5f9; color: #64748b; }
.resource-card__type { background: #dbeafe; color: #2563eb; }
.resource-card__btn {
  width: 32px; height: 32px; border-radius: 8px;
  background: #0891b2; color: #ffffff;
  border: none; display: flex; align-items: center; justify-content: center;
  cursor: pointer; flex-shrink: 0;
}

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
  border: none; border-radius: 6px; font-size: 14px; font-weight: 600;
  cursor: pointer;
}
.action-card__btn:hover { background: #15803d; }

.milestone-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.milestone-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.milestone-card__list { display: flex; flex-direction: column; gap: 10px; }
.milestone-card__item { display: flex; align-items: center; gap: 12px; }
.milestone-card__item--completed { opacity: 0.7; }
.milestone-card__checkbox {
  width: 18px; height: 18px; border-radius: 4px;
  border: 2px solid #cbd5e1; background: #ffffff;
  display: flex; align-items: center; justify-content: center;
}
.milestone-card__item--completed .milestone-card__checkbox { background: #16a34a; border-color: #16a34a; }
.milestone-card__checkbox i { font-size: 10px; color: #ffffff; }
.milestone-card__content { flex: 1; }
.milestone-card__name { font-size: 14px; font-weight: 500; color: #334155; display: block; }
.milestone-card__date { font-size: 12px; color: #64748b; }

.schedule-card {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 20px;
}
.schedule-card h3 {
  margin: 0 0 16px; font-size: 16px; font-weight: 700;
  color: #334155; display: flex; align-items: center; gap: 8px;
}
.schedule-card__list { display: flex; flex-direction: column; gap: 8px; }
.schedule-card__item { display: flex; align-items: center; gap: 10px; }
.schedule-card__day { width: 36px; font-size: 13px; font-weight: 600; color: #334155; }
.schedule-card__hours { width: 50px; font-size: 12px; color: #0891b2; font-weight: 600; }
.schedule-card__content { font-size: 13px; color: #64748b; }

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
  .path-stats { grid-template-columns: repeat(2, 1fr); }
  .resources-grid { grid-template-columns: 1fr; }
}

@media (max-width: 768px) {
  .page-head__header h1 { font-size: 24px; }
  .path-stats { grid-template-columns: 1fr; }
}
</style>

