<template>
  <div class="learning-path-page">
    <CandidateNavbar />
    <!-- 顶部信息栏 -->
    <header class="page-topbar">
      <div class="page-topbar__left">
        <el-tag type="primary" size="large" effect="dark">{{ targetJob }}</el-tag>
        <span class="page-topbar__meta">
          当前匹配度 <strong>{{ currentMatch }}%</strong>
        </span>
        <span class="page-topbar__meta">
          目标匹配度 <strong style="color:#22c55e">{{ targetMatch }}%</strong>
        </span>
        <span class="page-topbar__meta">
          总学习周期 <strong>{{ totalPeriod }}</strong>
        </span>
        <el-progress
          :percentage="overallProgress"
          :stroke-width="10"
          :color="'#165DFF'"
          style="width:200px"
        >
          <span style="font-size:12px;font-weight:600">总体进度 {{ overallProgress }}%</span>
        </el-progress>
      </div>
      <div class="page-topbar__right">
        <el-button :icon="Back" @click="goBack" type="default">返回差距诊断</el-button>
        <el-button type="primary" :icon="RefreshRight" @click="regenerate" :loading="isRegenerating">
          重新生成路线
        </el-button>
      </div>
    </header>

    <!-- 主内容区：左右分栏 -->
    <main class="page-body">
      <!-- 加载状态 -->
      <div v-if="isRegenerating" class="loading-overlay">
        <el-icon class="loading-spin" :size="56"><Loading /></el-icon>
        <p>正在重新生成个性化学习路线...</p>
      </div>

      <!-- 左侧：学习路线时间轴 -->
      <div class="main-content" v-if="!isRegenerating">
        <section class="timeline-section">
          <div class="section-header">
            <h3><i class="fas fa-road" style="color:#165DFF"></i> 学习路线时间轴</h3>
          </div>

          <div class="timeline">
            <div
              v-for="(stage, stageIdx) in learningStages"
              :key="stage.id"
              class="timeline-stage"
              :class="{ 'timeline-stage--active': stage.active }"
            >
              <!-- 阶段节点 -->
              <div class="timeline-stage__node">
                <div class="timeline-stage__dot" :style="{ background: stage.color }">
                  <i :class="stage.icon"></i>
                </div>
                <div class="timeline-stage__line" v-if="stageIdx < learningStages.length - 1"></div>
              </div>

              <!-- 阶段内容 -->
              <div class="timeline-stage__body">
                <div class="timeline-stage__header">
                  <div>
                    <h4>{{ stage.name }}</h4>
                    <p>{{ stage.desc }}</p>
                  </div>
                  <el-tag :type="stageStatusType(stage)" size="small" effect="dark">
                    {{ stageStatusText(stage) }}
                  </el-tag>
                </div>

                <!-- 任务卡片列表 -->
                <div class="task-cards">
                  <div
                    v-for="task in stage.tasks"
                    :key="task.id"
                    class="task-card"
                    :class="`task-card--${task.status}`"
                  >
                    <div class="task-card__header">
                      <div class="task-card__title-row">
                        <span class="task-card__skill">{{ task.skillName }}</span>
                        <el-tag
                          :type="taskStatusTagType(task.status)"
                          size="small"
                          effect="plain"
                        >
                          {{ taskStatusLabel(task.status) }}
                        </el-tag>
                      </div>
                      <p class="task-card__goal"><strong>学习目标：</strong>{{ task.goal }}</p>
                    </div>

                    <div class="task-card__body">
                      <div class="task-card__info-grid">
                        <div class="task-card__info-item">
                          <i class="fas fa-link" style="color:#165DFF"></i>
                          <label>前置技能</label>
                          <span>{{ task.prerequisite || '无' }}</span>
                        </div>
                        <div class="task-card__info-item">
                          <i class="fas fa-book" style="color:#22c55e"></i>
                          <label>推荐课程</label>
                          <span>{{ task.recommendedCourse }}</span>
                        </div>
                        <div class="task-card__info-item">
                          <i class="fas fa-laptop-code" style="color:#8b5cf6"></i>
                          <label>实践项目</label>
                          <span>{{ task.practiceProject }}</span>
                        </div>
                        <div class="task-card__info-item">
                          <i class="fas fa-hourglass-half" style="color:#f59e0b"></i>
                          <label>预计时间</label>
                          <span>{{ task.estimatedTime }}</span>
                        </div>
                      </div>
                    </div>

                    <div class="task-card__footer">
                      <el-button
                        v-if="task.status === 'not_started'"
                        type="primary"
                        size="small"
                        :icon="Check"
                        @click="markComplete(stage, task)"
                      >
                        标记完成
                      </el-button>
                      <el-button
                        v-if="task.status === 'in_progress'"
                        type="success"
                        size="small"
                        :icon="Check"
                        @click="markComplete(stage, task)"
                      >
                        标记完成
                      </el-button>
                      <span v-if="task.status === 'completed'" class="task-card__completed-badge">
                        <i class="fas fa-check-circle" style="color:#22c55e"></i> 已完成
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 底部预测模块 -->
          <section class="prediction-section">
            <div class="prediction-card">
              <div class="prediction-card__icon">
                <i class="fas fa-chart-line"></i>
              </div>
              <div class="prediction-card__body">
                <h4>全部学习完成后预测匹配度</h4>
                <div class="prediction-card__compare">
                  <div class="prediction-card__item">
                    <span class="prediction-card__label">当前匹配度</span>
                    <span class="prediction-card__value prediction-card__value--current">{{ currentMatch }}%</span>
                  </div>
                  <div class="prediction-card__arrow">
                    <i class="fas fa-arrow-right"></i>
                  </div>
                  <div class="prediction-card__item">
                    <span class="prediction-card__label">预测匹配度</span>
                    <span class="prediction-card__value prediction-card__value--target">{{ targetMatch }}%</span>
                  </div>
                  <div class="prediction-card__item">
                    <span class="prediction-card__label">提升幅度</span>
                    <span class="prediction-card__value prediction-card__value--gain">+{{ targetMatch - currentMatch }}%</span>
                  </div>
                </div>
              </div>
            </div>
          </section>
        </section>
      </div>

      <!-- 右侧侧边栏 -->
      <aside class="sidebar" v-if="!isRegenerating">
        <!-- 学习进度环形图 -->
        <div class="sidebar-card">
          <div class="sidebar-card__title">学习进度</div>
          <div ref="donutChartRef" class="donut-chart"></div>
          <div class="donut-legend">
            <div class="donut-legend__item">
              <span class="donut-legend__dot donut-legend__dot--completed"></span>
              已完成 ({{ completedTaskCount }})
            </div>
            <div class="donut-legend__item">
              <span class="donut-legend__dot donut-legend__dot--progress"></span>
              进行中 ({{ inProgressTaskCount }})
            </div>
            <div class="donut-legend__item">
              <span class="donut-legend__dot donut-legend__dot--pending"></span>
              未开始 ({{ notStartedTaskCount }})
            </div>
          </div>
        </div>

        <!-- 学习日历 -->
        <div class="sidebar-card">
          <div class="sidebar-card__title">本周学习日历</div>
          <div class="week-calendar">
            <div
              v-for="day in weekDays"
              :key="day.name"
              class="week-calendar__day"
              :class="{ 'week-calendar__day--studied': day.studied, 'week-calendar__day--today': day.isToday }"
            >
              <span class="week-calendar__day-name">{{ day.name }}</span>
              <div class="week-calendar__day-indicator">
                <i v-if="day.studied" class="fas fa-check" style="color:#22c55e;font-size:11px"></i>
                <span v-else style="color:#cbd5e1;font-size:11px">—</span>
              </div>
            </div>
          </div>
          <p class="week-calendar__summary">本周已学习 <strong>{{ studiedDays }}</strong> 天</p>
        </div>

        <!-- 功能按钮区 -->
        <div class="sidebar-card">
          <div class="sidebar-card__title">快捷操作</div>
          <div class="action-buttons">
            <el-button type="primary" plain block :icon="RefreshRight" @click="regenerate">
              重新生成路线
            </el-button>
            <el-button type="default" block :icon="Switch" @click="adjustOrder">
              调整学习顺序
            </el-button>
            <el-button type="default" block :icon="View" @click="viewDetail">
              查看学习详情
            </el-button>
          </div>
        </div>
      </aside>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, RefreshRight, Check, Switch, View, Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()

// ==================== Mock 数据 ====================
const targetJob = ref('Java高级开发工程师')
const currentMatch = ref(78)
const targetMatch = ref(92)
const totalPeriod = ref('12 周')
const isRegenerating = ref(false)

interface LearningTask {
  id: number
  skillName: string
  goal: string
  status: 'not_started' | 'in_progress' | 'completed'
  prerequisite: string
  recommendedCourse: string
  practiceProject: string
  estimatedTime: string
}

interface LearningStage {
  id: number
  name: string
  desc: string
  color: string
  icon: string
  active: boolean
  tasks: LearningTask[]
}

const learningStages: LearningStage[] = reactive([
  {
    id: 1,
    name: '基础技能阶段',
    desc: '夯实必备的基础知识与工具链，为后续学习打好地基',
    color: '#165DFF',
    icon: 'fas fa-layer-group',
    active: false,
    tasks: [
      {
        id: 101,
        skillName: 'Linux 运维基础',
        goal: '掌握常用 Linux 命令、Shell 脚本编写与线上排障能力',
        status: 'completed',
        prerequisite: '',
        recommendedCourse: '《Linux 实战技能 100 讲》- 极客时间',
        practiceProject: '编写一套自动化部署与日志收集脚本',
        estimatedTime: '2 周',
      },
      {
        id: 102,
        skillName: 'Git 高级用法',
        goal: '熟练使用 Git Flow 工作流，掌握分支管理与代码回滚策略',
        status: 'completed',
        prerequisite: 'Git 基础操作',
        recommendedCourse: '《Git 进阶与团队协作》- Udemy',
        practiceProject: '模拟多人协作场景，完成一次完整的功能分支合并',
        estimatedTime: '1 周',
      },
      {
        id: 103,
        skillName: 'Docker 容器化',
        goal: '掌握 Dockerfile 编写、镜像构建与 Docker Compose 编排',
        status: 'in_progress',
        prerequisite: 'Linux 运维基础',
        recommendedCourse: '《Docker 从入门到实践》- B站',
        practiceProject: '将现有 Java 项目容器化并编写 Docker Compose 配置',
        estimatedTime: '2 周',
      },
    ],
  },
  {
    id: 2,
    name: '核心技能阶段',
    desc: '深度学习岗位核心要求技能，重点是分布式中间件与微服务治理',
    color: '#22c55e',
    icon: 'fas fa-cubes',
    active: false,
    tasks: [
      {
        id: 201,
        skillName: 'Redis 深入实战',
        goal: '掌握 Redis 集群部署、缓存策略与常见问题解决方案',
        status: 'in_progress',
        prerequisite: 'Docker 容器化',
        recommendedCourse: '《Redis 核心技术与实战》- 极客时间',
        practiceProject: '搭建 Redis Cluster + Sentinel 高可用方案',
        estimatedTime: '3 周',
      },
      {
        id: 202,
        skillName: 'Spring Cloud 微服务',
        goal: '熟练使用 Nacos、Gateway、Feign、Sentinel 等微服务组件',
        status: 'not_started',
        prerequisite: 'Spring Boot 熟练',
        recommendedCourse: '《Spring Cloud Alibaba 实战》',
        practiceProject: '将单体应用拆分为微服务架构并实现服务治理',
        estimatedTime: '3 周',
      },
      {
        id: 203,
        skillName: 'MySQL 性能优化',
        goal: '掌握索引优化、慢查询分析、分库分表方案设计',
        status: 'not_started',
        prerequisite: 'MySQL 基础 CRUD',
        recommendedCourse: '《MySQL 实战 45 讲》- 极客时间',
        practiceProject: '对现有慢查询进行优化，设计分库分表方案',
        estimatedTime: '2 周',
      },
    ],
  },
  {
    id: 3,
    name: '进阶技能阶段',
    desc: '学习架构设计与容器编排，从高级开发向架构师方向成长',
    color: '#f59e0b',
    icon: 'fas fa-rocket',
    active: false,
    tasks: [
      {
        id: 301,
        skillName: 'Kubernetes 入门到实战',
        goal: '理解 K8s 核心架构，掌握 Pod/Service/Deployment 等资源管理',
        status: 'not_started',
        prerequisite: 'Docker 容器化',
        recommendedCourse: '《Kubernetes 权威指南》+ K8s 官方教程',
        practiceProject: '在 K8s 集群上部署完整的微服务应用',
        estimatedTime: '4 周',
      },
      {
        id: 302,
        skillName: '系统设计与架构思维',
        goal: '掌握高并发系统设计原则、常见架构模式与技术选型方法论',
        status: 'not_started',
        prerequisite: 'Spring Cloud 微服务',
        recommendedCourse: '《系统设计面试》- Alex Xu',
        practiceProject: '设计一个支持百万 QPS 的短链接服务',
        estimatedTime: '3 周',
      },
    ],
  },
  {
    id: 4,
    name: '项目实践阶段',
    desc: '通过真实项目整合所有学习内容，产出可用于求职的作品',
    color: '#ef4444',
    icon: 'fas fa-trophy',
    active: false,
    tasks: [
      {
        id: 401,
        skillName: '全栈项目实战',
        goal: '从零搭建一个包含前端、后端、中间件、CI/CD 的完整项目',
        status: 'not_started',
        prerequisite: '上述所有阶段技能',
        recommendedCourse: '《全栈项目实战训练营》- 拉勾教育',
        practiceProject: '开发一个在线教育平台的微服务版本并部署到 K8s',
        estimatedTime: '4 周',
      },
      {
        id: 402,
        skillName: '技术面试准备',
        goal: '系统梳理常见面试考点，完成算法刷题与模拟面试训练',
        status: 'not_started',
        prerequisite: '核心技能阶段',
        recommendedCourse: '《剑指 Offer》+ LeetCode Hot 100',
        practiceProject: '完成 5 次模拟面试，整理个人技术文档与项目亮点',
        estimatedTime: '2 周',
      },
    ],
  },
])

// 设置第一个阶段为活跃
if (learningStages.length > 0) {
  learningStages[0].active = true
}

const weekDays = reactive([
  { name: '一', studied: true, isToday: false },
  { name: '二', studied: true, isToday: false },
  { name: '三', studied: false, isToday: false },
  { name: '四', studied: true, isToday: false },
  { name: '五', studied: false, isToday: true },
  { name: '六', studied: false, isToday: false },
  { name: '日', studied: false, isToday: false },
])

const studiedDays = computed(() => weekDays.filter((d) => d.studied).length)

// ==================== 计算属性 ====================
const allTasks = computed(() => learningStages.flatMap((s) => s.tasks))
const completedTaskCount = computed(() => allTasks.value.filter((t) => t.status === 'completed').length)
const inProgressTaskCount = computed(() => allTasks.value.filter((t) => t.status === 'in_progress').length)
const notStartedTaskCount = computed(() => allTasks.value.filter((t) => t.status === 'not_started').length)
const overallProgress = computed(() => {
  const total = allTasks.value.length
  if (total === 0) return 0
  // 完成=100%，进行中=50%，未开始=0%
  const score = allTasks.value.reduce((acc, t) => {
    return acc + (t.status === 'completed' ? 1 : t.status === 'in_progress' ? 0.5 : 0)
  }, 0)
  return Math.round((score / total) * 100)
})

// ==================== ECharts 环形图 ====================
const donutChartRef = ref<HTMLDivElement | null>(null)
let donutChart: echarts.ECharts | null = null

function initDonutChart(): void {
  if (!donutChartRef.value) return
  if (donutChart) donutChart.dispose()
  donutChart = echarts.init(donutChartRef.value)
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 项 ({d}%)',
      backgroundColor: '#fff',
      borderColor: '#e5edf5',
      textStyle: { color: '#334155' },
    },
    legend: { show: false },
    series: [
      {
        name: '学习进度',
        type: 'pie',
        radius: ['55%', '78%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
        label: {
          show: true,
          position: 'center',
          formatter: () => `{big|${overallProgress.value}%}\n{small|完成率}`,
          rich: {
            big: { fontSize: 28, fontWeight: 'bold', color: '#165DFF', lineHeight: 36 },
            small: { fontSize: 13, color: '#64748b', lineHeight: 20 },
          },
        },
        emphasis: {
          label: { fontSize: 18, fontWeight: 'bold' },
          scaleSize: 8,
        },
        data: [
          { value: completedTaskCount.value, name: '已完成', itemStyle: { color: '#22c55e' } },
          { value: inProgressTaskCount.value, name: '进行中', itemStyle: { color: '#165DFF' } },
          { value: notStartedTaskCount.value, name: '未开始', itemStyle: { color: '#e2e8f0' } },
        ],
      },
    ],
  }
  donutChart.setOption(option)
}

// ==================== 方法 ====================
function stageStatusType(stage: LearningStage): string {
  const allDone = stage.tasks.every((t) => t.status === 'completed')
  const hasProgress = stage.tasks.some((t) => t.status === 'in_progress' || t.status === 'completed')
  if (allDone) return 'success'
  if (hasProgress) return 'primary'
  return 'info'
}

function stageStatusText(stage: LearningStage): string {
  const allDone = stage.tasks.every((t) => t.status === 'completed')
  const hasProgress = stage.tasks.some((t) => t.status === 'in_progress' || t.status === 'completed')
  if (allDone) return '已完成'
  if (hasProgress) return '进行中'
  return '待开始'
}

function taskStatusTagType(status: string): string {
  const map: Record<string, string> = { completed: 'success', in_progress: 'primary', not_started: 'info' }
  return map[status] || 'info'
}

function taskStatusLabel(status: string): string {
  const map: Record<string, string> = { completed: '已完成', in_progress: '进行中', not_started: '未开始' }
  return map[status] || status
}

function markComplete(stage: LearningStage, task: LearningTask): void {
  if (task.status === 'completed') return
  task.status = 'completed'
  // 如果该阶段所有任务完成，标记下一阶段为活跃
  const stageIdx = learningStages.indexOf(stage)
  if (stage.tasks.every((t) => t.status === 'completed')) {
    stage.active = false
    if (stageIdx < learningStages.length - 1) {
      learningStages[stageIdx + 1].active = true
    }
  }
  nextTick(() => initDonutChart())
  ElMessage.success(`「${task.skillName}」已标记为完成！`)
}

function regenerate(): void {
  isRegenerating.value = true
  ElMessage.info('正在重新生成学习路线...')

  setTimeout(() => {
    isRegenerating.value = false
    // 重置所有阶段和任务
    learningStages.forEach((s, i) => {
      s.active = i === 0
      s.tasks.forEach((t) => { t.status = 'not_started' })
    })
    // 保留一些初始完成状态
    if (learningStages[0]?.tasks[0]) learningStages[0].tasks[0].status = 'completed'
    if (learningStages[0]?.tasks[1]) learningStages[0].tasks[1].status = 'completed'
    if (learningStages[0]?.tasks[2]) learningStages[0].tasks[2].status = 'in_progress'
    if (learningStages[1]?.tasks[0]) learningStages[1].tasks[0].status = 'in_progress'

    nextTick(() => initDonutChart())
    ElMessage.success('个性化学习路线已重新生成！')
  }, 2000)
}

function adjustOrder(): void {
  ElMessage.info('学习顺序调整功能开发中，敬请期待...')
}

function viewDetail(): void {
  ElMessage.info('学习详情报告生成中，请稍候...')
}

function goBack(): void {
  router.push('/candidate/gapDiagnosis')
}

// ==================== 生命周期 ====================
let resizeObserver: ResizeObserver | null = null

onMounted(() => {
  nextTick(() => initDonutChart())

  resizeObserver = new ResizeObserver(() => {
    donutChart?.resize()
  })
  if (donutChartRef.value) resizeObserver.observe(donutChartRef.value)
})

onBeforeUnmount(() => {
  donutChart?.dispose()
  resizeObserver?.disconnect()
})
</script>

<style scoped lang="scss">
$brand-blue: #165DFF;
$bg-page: #f4f7fb;
$bg-card: #ffffff;
$border-color: #e5edf5;
$text-primary: #1e293b;
$text-secondary: #64748b;
$radius: 8px;
$shadow: 0 1px 3px rgba(15, 23, 42, 0.06);

.learning-path-page {
  min-height: 100vh;
  background: $bg-page;
}

// ==================== 顶部信息栏 ====================
.page-topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: $bg-card;
  border-bottom: 1px solid $border-color;
  box-shadow: $shadow;
  flex-wrap: wrap;
  gap: 12px;

  &__left {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;
  }

  &__meta {
    font-size: 13px;
    color: $text-secondary;

    strong {
      font-size: 16px;
      margin-left: 4px;
    }
  }

  &__right {
    display: flex;
    gap: 12px;
  }
}

// ==================== 加载状态 ====================
.loading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  gap: 16px;
  background: $bg-card;
  border-radius: $radius;

  .loading-spin {
    color: $brand-blue;
    animation: spin 1.5s linear infinite;
  }

  p {
    font-size: 16px;
    color: $text-secondary;
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

// ==================== 页面主体 ====================
.page-body {
  width: min(1400px, calc(100% - 48px));
  margin: 0 auto;
  padding: 24px 0 48px;
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  align-items: start;

  @media (max-width: 1100px) { grid-template-columns: 1fr; }
}

// ==================== 时间轴 ====================
.main-content { display: flex; flex-direction: column; gap: 20px; }

.section-header {
  margin-bottom: 8px;

  h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 700;
    color: $text-primary;
    display: flex;
    align-items: center;
    gap: 10px;
  }
}

.timeline {
  display: flex;
  flex-direction: column;
}

.timeline-stage {
  display: flex;
  gap: 20px;

  &--active .timeline-stage__body {
    border-color: $brand-blue;
    box-shadow: 0 0 0 3px rgba(22, 93, 255, 0.06);
  }

  &__node {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 48px;
    flex-shrink: 0;
  }

  &__dot {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 16px;
    flex-shrink: 0;
    z-index: 1;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  }

  &__line {
    width: 3px;
    flex: 1;
    min-height: 30px;
    background: linear-gradient(to bottom, $brand-blue, #e2e8f0);
    margin: 4px 0;
  }

  &__body {
    flex: 1;
    background: $bg-card;
    border: 1px solid $border-color;
    border-radius: $radius;
    padding: 20px 24px;
    margin-bottom: 20px;
    box-shadow: $shadow;
    transition: border-color 0.25s, box-shadow 0.25s;
  }

  &__header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;

    h4 {
      margin: 0 0 4px;
      font-size: 17px;
      font-weight: 700;
      color: $text-primary;
    }

    p {
      margin: 0;
      font-size: 13px;
      color: $text-secondary;
    }
  }
}

// ==================== 任务卡片 ====================
.task-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-card {
  border-radius: $radius;
  border: 1px solid $border-color;
  overflow: hidden;
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

  &--completed {
    background: #f0fdf4;
    border-left: 4px solid #22c55e;
  }
  &--in_progress {
    background: #eff6ff;
    border-left: 4px solid $brand-blue;
  }
  &--not_started {
    background: #f8fafc;
    border-left: 4px solid #cbd5e1;
  }

  &__header {
    padding: 14px 16px 0;
  }

  &__title-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
  }

  &__skill {
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
  }

  &__goal {
    margin: 0 0 8px;
    font-size: 13px;
    color: $text-secondary;
    line-height: 1.5;
  }

  &__body {
    padding: 0 16px;
  }

  &__info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;

    @media (max-width: 700px) { grid-template-columns: 1fr; }
  }

  &__info-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    padding: 6px 8px;
    background: rgba(255, 255, 255, 0.6);
    border-radius: 4px;

    i { flex-shrink: 0; width: 14px; text-align: center; }

    label {
      color: $text-secondary;
      flex-shrink: 0;
      font-weight: 500;
    }

    span {
      color: #475569;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  &__footer {
    display: flex;
    justify-content: flex-end;
    padding: 10px 16px;
    border-top: 1px solid rgba(0, 0, 0, 0.05);
  }

  &__completed-badge {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #22c55e;
    font-weight: 600;
  }
}

// ==================== 预测模块 ====================
.prediction-section {
  margin-top: 8px;
}

.prediction-card {
  background: linear-gradient(135deg, #eff6ff 0%, #e0f2fe 100%);
  border: 2px solid $brand-blue;
  border-radius: $radius;
  padding: 24px;
  display: flex;
  gap: 20px;
  align-items: center;
  box-shadow: 0 4px 16px rgba(22, 93, 255, 0.1);

  &__icon {
    width: 56px;
    height: 56px;
    border-radius: 50%;
    background: $brand-blue;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    flex-shrink: 0;
  }

  &__body {
    flex: 1;

    h4 {
      margin: 0 0 16px;
      font-size: 16px;
      font-weight: 700;
      color: $text-primary;
    }
  }

  &__compare {
    display: flex;
    align-items: center;
    gap: 24px;
    flex-wrap: wrap;
  }

  &__item {
    text-align: center;
  }

  &__label {
    display: block;
    font-size: 12px;
    color: $text-secondary;
    margin-bottom: 4px;
  }

  &__value {
    font-size: 28px;
    font-weight: 800;

    &--current { color: #475569; }
    &--target { color: #22c55e; }
    &--gain { color: $brand-blue; font-size: 22px; }
  }

  &__arrow {
    font-size: 20px;
    color: $brand-blue;
  }
}

// ==================== 侧边栏 ====================
.sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 16px;
}

.sidebar-card {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 20px;
  box-shadow: $shadow;

  &__title {
    font-size: 15px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 8px;

    &::before {
      content: '';
      width: 3px;
      height: 16px;
      background: $brand-blue;
      border-radius: 2px;
    }
  }
}

.donut-chart {
  width: 100%;
  height: 220px;
}

.donut-legend {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;

  &__item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: $text-secondary;
  }

  &__dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;

    &--completed { background: #22c55e; }
    &--progress { background: $brand-blue; }
    &--pending { background: #cbd5e1; }
  }
}

// ==================== 学习日历 ====================
.week-calendar {
  display: flex;
  gap: 6px;

  &__day {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6px;
    padding: 8px 4px;
    border-radius: 6px;
    background: #f8fafc;
    border: 1px solid transparent;
    transition: all 0.2s;

    &--studied {
      background: #f0fdf4;
      border-color: #bbf7d0;
    }

    &--today {
      border-color: $brand-blue;
      box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.12);
    }
  }

  &__day-name {
    font-size: 12px;
    color: $text-secondary;
    font-weight: 500;
  }

  &__day-indicator {
    width: 20px;
    height: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: #fff;
  }

  &__summary {
    margin: 12px 0 0;
    font-size: 13px;
    color: $text-secondary;
    text-align: center;

    strong { color: $brand-blue; }
  }
}

// ==================== 快捷操作 ====================
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
</style>
