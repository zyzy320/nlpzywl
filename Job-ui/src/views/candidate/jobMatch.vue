<template>
  <div class="job-match-page">
    <CandidateNavbar />
    <!-- 顶部信息栏 -->
    <header class="page-topbar">
      <div class="page-topbar__left">
        <span class="page-topbar__label">当前简历：</span>
        <el-tag type="info" size="large" effect="plain">张三_Java开发工程师_3年经验</el-tag>
        <span class="page-topbar__divider">|</span>
        <span class="page-topbar__label">目标岗位：</span>
        <el-tag type="primary" size="large" effect="dark">{{ currentJob.name }}</el-tag>
        <span class="page-topbar__last-match" v-if="lastMatchTime">
          <i class="fas fa-clock"></i> 最近匹配时间：{{ lastMatchTime }}
        </span>
      </div>
      <div class="page-topbar__right">
        <el-dropdown trigger="click" @command="handleSwitchJob">
          <el-button :icon="Switch" type="default" :disabled="isLoading">
            切换岗位
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                v-for="job in optionalJobs"
                :key="job.id"
                :command="job"
                :class="{ 'is-active': job.id === currentJob.id }"
              >
                {{ job.name }}
                <el-tag size="small" :type="job.id === currentJob.id ? 'primary' : 'info'" style="margin-left:8px">
                  {{ job.level }}
                </el-tag>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button type="primary" :icon="Search" @click="startMatch" :loading="isLoading" size="large">
          {{ isLoading ? '匹配中...' : '开始匹配' }}
        </el-button>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="page-body">
      <!-- 匹配结果概览区 -->
      <section class="overview-section" v-if="matchCompleted">
        <div class="overview-left">
          <div class="gauge-card">
            <div class="gauge-card__title">综合匹配度</div>
            <div ref="gaugeChartRef" class="gauge-chart"></div>
            <div class="gauge-card__footer">
              <el-tag
                :type="matchLevelTagType"
                size="large"
                effect="dark"
                class="gauge-card__tag"
              >
                匹配等级：{{ matchLevel }}
              </el-tag>
              <el-tag
                :type="recommendTagType"
                size="large"
                effect="plain"
                class="gauge-card__tag"
              >
                {{ recommendText }}
              </el-tag>
            </div>
          </div>
        </div>
        <div class="overview-right">
          <div class="recommend-card">
            <div class="recommend-card__title">
              <i class="fas fa-star" style="color:#165DFF"></i> 匹配亮点
            </div>
            <ul class="recommend-card__list">
              <li v-for="(item, idx) in matchHighlights" :key="idx">
                <i class="fas fa-check-circle" style="color:#22c55e"></i>
                <span>{{ item }}</span>
              </li>
            </ul>
            <el-divider />
            <div class="recommend-card__desc">
              <p v-for="(text, idx) in matchDesc" :key="idx">{{ text }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- 加载/空状态 -->
      <section class="empty-section" v-if="!matchCompleted && !isLoading">
        <el-empty description="请点击「开始匹配」按钮进行人岗匹配分析" :image-size="160">
          <el-button type="primary" @click="startMatch">开始匹配</el-button>
        </el-empty>
      </section>

      <section class="loading-section" v-if="isLoading">
        <div class="loading-mask">
          <el-icon class="loading-icon is-loading" :size="64"><Loading /></el-icon>
          <p class="loading-text">正在进行人岗匹配分析，请稍候...</p>
        </div>
      </section>

      <!-- 多维匹配图表区 -->
      <section class="radar-section" v-if="matchCompleted">
        <div class="card-header">
          <h3><i class="fas fa-chart-pie"></i> 多维匹配雷达图</h3>
        </div>
        <div class="radar-wrapper">
          <div ref="radarChartRef" class="radar-chart"></div>
          <div class="radar-legend">
            <div v-for="dim in radarDimensions" :key="dim.name" class="radar-legend__item">
              <span class="radar-legend__dot" :style="{ background: dim.color }"></span>
              <span class="radar-legend__name">{{ dim.name }}</span>
              <span class="radar-legend__value" :style="{ color: dim.color }">{{ dim.score }}%</span>
            </div>
          </div>
        </div>
      </section>

      <!-- 技能匹配列表区 -->
      <section class="skills-section" v-if="matchCompleted">
        <div class="card-header">
          <h3><i class="fas fa-list-check"></i> 技能匹配详情</h3>
        </div>
        <el-tabs v-model="activeSkillTab" type="border-card" @tab-change="handleSkillTabChange">
          <el-tab-pane name="full" label="完全匹配">
            <template #label>
              <span>完全匹配 <el-badge :value="skillGroups.full.length" :max="99" type="success" /></span>
            </template>
            <div class="skill-cards" v-if="skillGroups.full.length">
              <div class="skill-card skill-card--full" v-for="sk in skillGroups.full" :key="sk.name">
                <div class="skill-card__head">
                  <span class="skill-card__name">{{ sk.name }}</span>
                  <el-tag type="success" size="small" effect="dark">{{ sk.matchPercent }}% 匹配</el-tag>
                </div>
                <p class="skill-card__desc">{{ sk.desc }}</p>
                <div class="skill-card__meta">
                  <span>岗位要求：{{ sk.required }}</span>
                  <span>当前水平：{{ sk.current }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无完全匹配的技能" />
          </el-tab-pane>
          <el-tab-pane name="partial" label="部分匹配">
            <template #label>
              <span>部分匹配 <el-badge :value="skillGroups.partial.length" :max="99" type="warning" /></span>
            </template>
            <div class="skill-cards" v-if="skillGroups.partial.length">
              <div class="skill-card skill-card--partial" v-for="sk in skillGroups.partial" :key="sk.name">
                <div class="skill-card__head">
                  <span class="skill-card__name">{{ sk.name }}</span>
                  <el-tag type="warning" size="small" effect="dark">{{ sk.matchPercent }}% 匹配</el-tag>
                </div>
                <p class="skill-card__desc">{{ sk.desc }}</p>
                <div class="skill-card__meta">
                  <span>岗位要求：{{ sk.required }}</span>
                  <span>当前水平：{{ sk.current }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无部分匹配的技能" />
          </el-tab-pane>
          <el-tab-pane name="none" label="未匹配">
            <template #label>
              <span>未匹配 <el-badge :value="skillGroups.none.length" :max="99" type="danger" /></span>
            </template>
            <div class="skill-cards" v-if="skillGroups.none.length">
              <div class="skill-card skill-card--none" v-for="sk in skillGroups.none" :key="sk.name">
                <div class="skill-card__head">
                  <span class="skill-card__name">{{ sk.name }}</span>
                  <el-tag type="danger" size="small" effect="dark">{{ sk.matchPercent }}% 匹配</el-tag>
                </div>
                <p class="skill-card__desc">{{ sk.desc }}</p>
                <div class="skill-card__meta">
                  <span>岗位要求：{{ sk.required }}</span>
                  <span>当前水平：{{ sk.current }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无未匹配的技能" />
          </el-tab-pane>
          <el-tab-pane name="transferable" label="可迁移技能">
            <template #label>
              <span>可迁移技能 <el-badge :value="skillGroups.transferable.length" :max="99" type="primary" /></span>
            </template>
            <div class="skill-cards" v-if="skillGroups.transferable.length">
              <div class="skill-card skill-card--transferable" v-for="sk in skillGroups.transferable" :key="sk.name">
                <div class="skill-card__head">
                  <span class="skill-card__name">{{ sk.name }}</span>
                  <el-tag type="primary" size="small" effect="dark">{{ sk.matchPercent }}% 迁移</el-tag>
                </div>
                <p class="skill-card__desc">{{ sk.desc }}</p>
                <div class="skill-card__meta">
                  <span>岗位要求：{{ sk.required }}</span>
                  <span>当前水平：{{ sk.current }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无可迁移的技能" />
          </el-tab-pane>
        </el-tabs>
      </section>

      <!-- 底部跳转按钮 -->
      <section class="bottom-actions" v-if="matchCompleted">
        <el-button type="primary" size="large" @click="goToGapDiagnosis">
          查看能力差距 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Switch, Search, Loading, ArrowRight } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()

// ==================== Mock 数据 ====================
interface Job {
  id: number
  name: string
  level: string
  industry: string
}

interface SkillItem {
  name: string
  matchPercent: number
  desc: string
  required: string
  current: string
  category: 'full' | 'partial' | 'none' | 'transferable'
}

interface RadarDim {
  name: string
  score: number
  color: string
}

const optionalJobs: Job[] = [
  { id: 1, name: 'Java高级开发工程师', level: 'P6', industry: '互联网/电商' },
  { id: 2, name: 'Python数据开发工程师', level: 'P5', industry: '人工智能' },
  { id: 3, name: '前端架构师', level: 'P7', industry: '企业服务' },
]

const currentJob = reactive<Job>({ ...optionalJobs[0] })
const isLoading = ref(false)
const matchCompleted = ref(false)
const lastMatchTime = ref('')

const matchPercent = ref(0)
const matchLevel = ref('')
const recommendText = ref('')
const matchHighlights: string[] = reactive([
  'Java 基础扎实，精通 Spring Boot / MyBatis 框架',
  '拥有 3 年企业级后端开发经验，熟悉高并发场景',
  '计算机科学与技术本科学历，理论基础好',
  '具备良好的团队协作与项目管理能力',
])
const matchDesc: string[] = reactive([
  '您的综合匹配度达到 78%，属于 B 级匹配水平，建议投递。',
  '核心技能方面表现优秀，Java 和 Spring 生态掌握程度达到岗位要求的精通水平。',
  '在分布式系统设计与微服务架构方面仍有提升空间，建议系统学习后可冲击 S 级匹配。',
])

const radarDimensions: RadarDim[] = reactive([
  { name: '必备技能匹配度', score: 85, color: '#165DFF' },
  { name: '加分技能匹配度', score: 62, color: '#22c55e' },
  { name: '工作经验匹配度', score: 78, color: '#f59e0b' },
  { name: '项目经历匹配度', score: 70, color: '#8b5cf6' },
  { name: '学历证书匹配度', score: 90, color: '#06b6d4' },
  { name: '岗位级别匹配度', score: 72, color: '#ec4899' },
])

// 技能分组数据
const skillGroups = reactive<Record<string, SkillItem[]>>({
  full: [
    { name: 'Java', matchPercent: 92, desc: '面向对象编程语言，企业级开发核心技术栈', required: '精通', current: '精通', category: 'full' },
    { name: 'Spring Boot', matchPercent: 88, desc: '主流的 Java 微服务开发框架', required: '熟练', current: '熟练', category: 'full' },
    { name: 'MySQL', matchPercent: 85, desc: '关系型数据库，数据存储与查询优化', required: '熟练', current: '熟练', category: 'full' },
    { name: 'Git 版本控制', matchPercent: 90, desc: '代码版本管理与团队协作工具', required: '掌握', current: '精通', category: 'full' },
  ],
  partial: [
    { name: 'Redis', matchPercent: 65, desc: '高性能缓存数据库，用于分布式缓存与消息队列', required: '熟练', current: '掌握', category: 'partial' },
    { name: 'Linux 服务器运维', matchPercent: 60, desc: '服务器环境部署与运维管理', required: '掌握', current: '了解', category: 'partial' },
    { name: 'Docker', matchPercent: 55, desc: '容器化部署技术，实现环境一致性', required: '掌握', current: '入门', category: 'partial' },
  ],
  none: [
    { name: 'Kubernetes (K8s)', matchPercent: 10, desc: '容器编排平台，管理大规模微服务集群', required: '掌握', current: '未掌握', category: 'none' },
    { name: 'Elasticsearch', matchPercent: 15, desc: '分布式搜索引擎，用于日志分析与全文检索', required: '了解', current: '未掌握', category: 'none' },
  ],
  transferable: [
    { name: 'Python 数据分析', matchPercent: 75, desc: 'Python 编程能力可迁移至数据处理与脚本编写', required: '了解', current: '熟练', category: 'transferable' },
    { name: '团队管理经验', matchPercent: 80, desc: '曾带领 3 人小组完成项目交付', required: '了解', current: '熟练', category: 'transferable' },
  ],
})

const activeSkillTab = ref('full')

// ==================== 计算属性 ====================
const matchLevelTagType = computed(() => {
  const map: Record<string, string> = { S: 'success', A: 'success', B: 'primary', C: 'warning', D: 'danger' }
  return map[matchLevel.value] || 'info'
})
const recommendTagType = computed(() => {
  const map: Record<string, string> = { '强烈建议': 'success', '建议': 'primary', '谨慎': 'warning', '不建议': 'danger' }
  return map[recommendText.value] || 'info'
})

// ==================== ECharts 实例 ====================
const gaugeChartRef = ref<HTMLDivElement | null>(null)
const radarChartRef = ref<HTMLDivElement | null>(null)
let gaugeChart: echarts.ECharts | null = null
let radarChart: echarts.ECharts | null = null

function initGaugeChart(): void {
  if (!gaugeChartRef.value) return
  if (gaugeChart) gaugeChart.dispose()
  gaugeChart = echarts.init(gaugeChartRef.value)
  const option: echarts.EChartsOption = {
    series: [
      {
        type: 'gauge',
        startAngle: 210,
        endAngle: -30,
        center: ['50%', '55%'],
        radius: '90%',
        min: 0,
        max: 100,
        splitNumber: 10,
        axisLine: {
          show: true,
          lineStyle: {
            width: 20,
            color: [
              [0.3, '#ef4444'],
              [0.6, '#f59e0b'],
              [0.8, '#165DFF'],
              [1, '#22c55e'],
            ],
          },
        },
        pointer: {
          icon: 'path://M12.8,0.7l12,40.1H0.7L12.8,0.7z',
          length: '65%',
          width: 8,
          offsetCenter: [0, '-10%'],
          itemStyle: { color: 'auto' },
        },
        axisTick: { length: 8, lineStyle: { color: 'auto', width: 2 } },
        splitLine: { length: 20, lineStyle: { color: 'auto', width: 4 } },
        axisLabel: {
          color: '#64748b',
          fontSize: 12,
          distance: 20,
          formatter: (val: number) => `${val}%`,
        },
        title: {
          offsetCenter: [0, '85%'],
          fontSize: 14,
          color: '#475569',
        },
        detail: {
          valueAnimation: true,
          formatter: '{value}%',
          color: '#165DFF',
          fontSize: 36,
          fontWeight: 'bold',
          offsetCenter: [0, '45%'],
        },
        data: [{ value: matchPercent.value, name: '综合匹配度' }],
      },
    ],
  }
  gaugeChart.setOption(option)
}

function initRadarChart(): void {
  if (!radarChartRef.value) return
  if (radarChart) radarChart.dispose()
  radarChart = echarts.init(radarChartRef.value)
  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => {
        return `<strong>${params.name}</strong><br/>匹配度：<span style="color:#165DFF;font-size:18px;font-weight:bold">${params.value}%</span>`
      },
      backgroundColor: '#fff',
      borderColor: '#e5edf5',
      textStyle: { color: '#334155' },
    },
    legend: { show: false },
    radar: {
      center: ['50%', '50%'],
      radius: '70%',
      indicator: radarDimensions.map((d) => ({ name: d.name, max: 100 })),
      axisName: { color: '#475569', fontSize: 12, borderRadius: 3, padding: [3, 5] },
      shape: 'polygon',
      splitNumber: 4,
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      splitLine: { lineStyle: { color: '#e2e8f0' } },
      splitArea: {
        areaStyle: { color: ['#fff', '#f8fafc'] },
      },
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: radarDimensions.map((d) => d.score),
            name: '匹配度',
            areaStyle: { color: 'rgba(22, 93, 255, 0.15)' },
            lineStyle: { color: '#165DFF', width: 2 },
            itemStyle: { color: '#165DFF' },
            symbol: 'circle',
            symbolSize: 6,
          },
        ],
      },
    ],
  }
  radarChart.setOption(option)
}

// ==================== 方法 ====================
function startMatch(): void {
  if (isLoading.value) return
  isLoading.value = true
  matchCompleted.value = false
  ElMessage.info('正在为您进行人岗匹配分析，请稍候...')

  setTimeout(() => {
    // 模拟匹配结果
    matchPercent.value = 78
    matchLevel.value = 'B'
    recommendText.value = '建议'
    lastMatchTime.value = new Date().toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    })
    isLoading.value = false
    matchCompleted.value = true
    ElMessage.success('人岗匹配分析完成！')

    nextTick(() => {
      initGaugeChart()
      initRadarChart()
    })
  }, 2000)
}

function handleSwitchJob(job: Job): void {
  Object.assign(currentJob, job)
  ElMessage.success(`已切换到「${job.name}」`)
  // 切换岗位后自动重新匹配
  startMatch()
}

function handleSkillTabChange(): void {
  // tab 切换逻辑
}

function goToGapDiagnosis(): void {
  router.push('/candidate/gapDiagnosis')
}

// ==================== 生命周期 ====================
let resizeObserver: ResizeObserver | null = null

onMounted(() => {
  // 自动执行首次匹配
  startMatch()

  // 监听容器大小变化自适应图表
  resizeObserver = new ResizeObserver(() => {
    gaugeChart?.resize()
    radarChart?.resize()
  })
  if (gaugeChartRef.value) resizeObserver.observe(gaugeChartRef.value)
  if (radarChartRef.value) resizeObserver.observe(radarChartRef.value)
})

onBeforeUnmount(() => {
  gaugeChart?.dispose()
  radarChart?.dispose()
  resizeObserver?.disconnect()
})
</script>

<style scoped lang="scss">
// ==================== 变量 ====================
$brand-blue: #165DFF;
$bg-page: #f4f7fb;
$bg-card: #ffffff;
$border-color: #e5edf5;
$text-primary: #1e293b;
$text-secondary: #64748b;
$radius: 8px;
$shadow: 0 1px 3px rgba(15, 23, 42, 0.06);

.job-match-page {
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
    gap: 10px;
    flex-wrap: wrap;
  }

  &__label {
    font-size: 14px;
    color: $text-secondary;
    font-weight: 500;
  }

  &__divider {
    color: #cbd5e1;
    margin: 0 4px;
  }

  &__last-match {
    font-size: 12px;
    color: #94a3b8;
    i { margin-right: 4px; }
  }

  &__right {
    display: flex;
    align-items: center;
    gap: 12px;
  }
}

// ==================== 页面主体 ====================
.page-body {
  width: min(1400px, calc(100% - 48px));
  margin: 0 auto;
  padding: 24px 0 48px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

// ==================== 加载/空状态 ====================
.empty-section,
.loading-section {
  background: $bg-card;
  border-radius: $radius;
  padding: 80px 20px;
  text-align: center;
  border: 1px solid $border-color;
}

.loading-mask {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.loading-icon {
  color: $brand-blue;
  animation: rotating 1.5s linear infinite;
}

.loading-text {
  font-size: 16px;
  color: $text-secondary;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

// ==================== 概览区 ====================
.overview-section {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 20px;

  @media (max-width: 1000px) {
    grid-template-columns: 1fr;
  }
}

.overview-left {
  .gauge-card {
    background: $bg-card;
    border: 1px solid $border-color;
    border-radius: $radius;
    padding: 24px;
    box-shadow: $shadow;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;

    &__title {
      font-size: 16px;
      font-weight: 700;
      color: $text-primary;
      margin-bottom: 8px;
    }

    &__footer {
      display: flex;
      gap: 12px;
      margin-top: 8px;
    }

    &__tag {
      font-size: 13px;
    }
  }

  .gauge-chart {
    width: 100%;
    height: 280px;
  }
}

.overview-right {
  .recommend-card {
    background: $bg-card;
    border: 1px solid $border-color;
    border-radius: $radius;
    padding: 24px;
    box-shadow: $shadow;
    height: 100%;

    &__title {
      font-size: 16px;
      font-weight: 700;
      color: $text-primary;
      margin-bottom: 16px;
      display: flex;
      align-items: center;
      gap: 8px;
    }

    &__list {
      list-style: none;
      padding: 0;
      margin: 0;
      display: flex;
      flex-direction: column;
      gap: 12px;

      li {
        display: flex;
        align-items: flex-start;
        gap: 10px;
        font-size: 14px;
        color: #475569;
        line-height: 1.6;

        i {
          margin-top: 2px;
          flex-shrink: 0;
        }
      }
    }

    &__desc {
      p {
        margin: 0 0 8px;
        font-size: 14px;
        color: $text-secondary;
        line-height: 1.7;
      }
    }
  }
}

// ==================== 雷达图区 ====================
.radar-section {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 24px;
  box-shadow: $shadow;
}

.card-header {
  h3 {
    margin: 0 0 20px;
    font-size: 18px;
    font-weight: 700;
    color: $text-primary;
    display: flex;
    align-items: center;
    gap: 8px;

    i { color: $brand-blue; }
  }
}

.radar-wrapper {
  display: grid;
  grid-template-columns: 1fr 240px;
  gap: 20px;
  align-items: center;

  @media (max-width: 900px) {
    grid-template-columns: 1fr;
  }
}

.radar-chart {
  width: 100%;
  height: 420px;
}

.radar-legend {
  display: flex;
  flex-direction: column;
  gap: 14px;

  &__item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 14px;
    background: #f8fafc;
    border-radius: 6px;
    transition: background 0.2s;

    &:hover { background: #f1f5f9; }
  }

  &__dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
    flex-shrink: 0;
  }

  &__name {
    flex: 1;
    font-size: 13px;
    color: #475569;
    font-weight: 500;
  }

  &__value {
    font-size: 18px;
    font-weight: 700;
  }
}

// ==================== 技能列表区 ====================
.skills-section {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 24px;
  box-shadow: $shadow;

  :deep(.el-tabs--border-card) {
    border: none;
    box-shadow: none;
  }

  :deep(.el-tabs__header) {
    background: #f8fafc;
    border-radius: 6px;
  }
}

.skill-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 12px;
  padding: 8px 0;
}

.skill-card {
  padding: 16px;
  border-radius: $radius;
  border-left: 4px solid;
  background: #f8fafc;
  transition: all 0.25s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

  &--full {
    border-color: #22c55e;
    background: #f0fdf4;
  }
  &--partial {
    border-color: #f59e0b;
    background: #fffbeb;
  }
  &--none {
    border-color: #ef4444;
    background: #fef2f2;
  }
  &--transferable {
    border-color: $brand-blue;
    background: #eff6ff;
  }

  &__head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
  }

  &__name {
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
  }

  &__desc {
    margin: 0 0 10px;
    font-size: 13px;
    color: $text-secondary;
    line-height: 1.5;
  }

  &__meta {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: #94a3b8;

    span {
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}

// ==================== 底部操作 ====================
.bottom-actions {
  display: flex;
  justify-content: center;
  padding: 8px 0 24px;
}
</style>
