<template>
  <div class="gap-diagnosis-page">
    <CandidateNavbar />
    <!-- 顶部信息栏 -->
    <header class="page-topbar">
      <div class="page-topbar__left">
        <span class="page-topbar__label">目标岗位：</span>
        <el-tag type="primary" size="large" effect="dark">{{ targetJob }}</el-tag>
        <span class="page-topbar__divider">|</span>
        <span class="page-topbar__label">当前匹配度：</span>
        <span class="page-topbar__score">{{ currentMatch }}%</span>
      </div>
      <div class="page-topbar__right">
        <el-button :icon="Back" @click="goBack" type="default">返回人岗匹配</el-button>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="page-body">
      <!-- 顶部数据概览栏 -->
      <section class="overview-cards">
        <div class="overview-card">
          <div class="overview-card__icon overview-card__icon--blue"><i class="fas fa-bullseye"></i></div>
          <div class="overview-card__body">
            <p class="overview-card__value">{{ targetJob }}</p>
            <p class="overview-card__label">目标岗位</p>
          </div>
        </div>
        <div class="overview-card">
          <div class="overview-card__icon overview-card__icon--brand"><i class="fas fa-percent"></i></div>
          <div class="overview-card__body">
            <p class="overview-card__value">{{ currentMatch }}%</p>
            <p class="overview-card__label">当前总匹配度</p>
          </div>
        </div>
        <div class="overview-card">
          <div class="overview-card__icon overview-card__icon--warning"><i class="fas fa-triangle-exclamation"></i></div>
          <div class="overview-card__body">
            <p class="overview-card__value">{{ totalGapSkills }}</p>
            <p class="overview-card__label">差距技能总数量</p>
          </div>
        </div>
        <div class="overview-card">
          <div class="overview-card__icon overview-card__icon--success"><i class="fas fa-clock"></i></div>
          <div class="overview-card__body">
            <p class="overview-card__value">{{ estimatedPeriod }}</p>
            <p class="overview-card__label">预计提升周期</p>
          </div>
        </div>
      </section>

      <!-- 差距分类统计区 -->
      <section class="category-cards">
        <div
          v-for="cat in categories"
          :key="cat.key"
          class="category-card"
          :class="{ 'category-card--active': activeCategory === cat.key }"
          @click="filterByCategory(cat.key)"
        >
          <div class="category-card__count" :style="{ color: cat.color }">{{ cat.count }}</div>
          <div class="category-card__label">{{ cat.label }}</div>
          <div class="category-card__bar">
            <div class="category-card__bar-fill" :style="{ width: cat.percent + '%', background: cat.color }"></div>
          </div>
          <span class="category-card__percent">{{ cat.percent }}%</span>
        </div>
      </section>

      <!-- 技能差距表格 -->
      <section class="table-section">
        <div class="table-section__header">
          <h3>
            <i class="fas fa-table-list" style="color:#165DFF"></i>
            技能差距明细
            <el-tag v-if="activeCategory !== 'all'" size="small" closable @close="clearFilter" style="margin-left:8px">
              {{ getCategoryLabel(activeCategory) }}
            </el-tag>
          </h3>
        </div>

        <el-table
          :data="filteredTableData"
          stripe
          border
          style="width: 100%"
          :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600 }"
          :default-sort="{ prop: 'priority', order: 'ascending' }"
        >
          <template #empty>
            <el-empty description="暂无差距数据" />
          </template>
          <el-table-column prop="skillName" label="技能名称" min-width="140">
            <template #default="{ row }">
              <span class="table-skill-name">{{ row.skillName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="requiredLevel" label="岗位要求等级" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="levelTagType(row.requiredLevel)" size="small">{{ row.requiredLevel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="currentLevel" label="当前技能等级" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="levelTagType(row.currentLevel)" size="small" effect="plain">{{ row.currentLevel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="gapLevel" label="差距等级" width="120" align="center" sortable>
            <template #default="{ row }">
              <span class="gap-dot" :class="`gap-dot--${row.gapLevelColor}`"></span>
              {{ row.gapLevel }}
            </template>
          </el-table-column>
          <el-table-column prop="importance" label="技能重要性" width="140" align="center">
            <template #default="{ row }">
              <el-rate :model-value="row.importanceStars" disabled show-score text-color="#f59e0b" />
            </template>
          </el-table-column>
          <el-table-column prop="priority" label="提升优先级" width="110" align="center" sortable>
            <template #default="{ row }">
              <el-tag :type="priorityTagType(row.priority)" size="small" effect="dark">{{ row.priority }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="showDetail(row)">
                <i class="fas fa-magnifying-glass"></i> 查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </section>

      <!-- 底部跳转 -->
      <section class="bottom-actions">
        <el-button type="primary" size="large" @click="goToLearningPath">
          生成个性化学习路线 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </section>
    </main>

    <!-- 差距详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="技能差距详情"
      direction="rtl"
      size="520px"
      :before-close="closeDrawer"
    >
      <template v-if="currentDetail">
        <div class="drawer-block">
          <h4><i class="fas fa-question-circle" style="color:#165DFF"></i> 岗位为什么需要该技能</h4>
          <p>{{ currentDetail.whyNeeded }}</p>
        </div>
        <div class="drawer-block">
          <h4><i class="fas fa-file-lines" style="color:#22c55e"></i> 用户当前技能证据</h4>
          <p>{{ currentDetail.currentEvidence }}</p>
        </div>
        <div class="drawer-block">
          <h4><i class="fas fa-grip-lines" style="color:#f59e0b"></i> 具体差距描述</h4>
          <p>{{ currentDetail.gapDesc }}</p>
        </div>
        <div class="drawer-block">
          <h4><i class="fas fa-book-open" style="color:#8b5cf6"></i> 建议学习内容</h4>
          <ul>
            <li v-for="(item, idx) in currentDetail.suggestedContent" :key="idx">{{ item }}</li>
          </ul>
        </div>
        <div class="drawer-block">
          <h4><i class="fas fa-laptop-code" style="color:#06b6d4"></i> 推荐实践项目</h4>
          <ul>
            <li v-for="(item, idx) in currentDetail.practiceProjects" :key="idx">{{ item }}</li>
          </ul>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, ArrowRight } from '@element-plus/icons-vue'

import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()

// ==================== Mock 数据 ====================
const targetJob = ref('Java高级开发工程师')
const currentMatch = ref(78)
const estimatedPeriod = ref('3-6 个月')

interface GapSkill {
  skillName: string
  requiredLevel: string
  currentLevel: string
  gapLevel: string
  gapLevelColor: 'green' | 'orange' | 'red'
  importanceStars: number
  priority: string
  category: 'matched' | 'toImprove' | 'missing' | 'transferable'
  whyNeeded: string
  currentEvidence: string
  gapDesc: string
  suggestedContent: string[]
  practiceProjects: string[]
}

const tableData: GapSkill[] = reactive([
  {
    skillName: 'Java',
    requiredLevel: '精通',
    currentLevel: '精通',
    gapLevel: '无差距',
    gapLevelColor: 'green',
    importanceStars: 5,
    priority: '无需提升',
    category: 'matched',
    whyNeeded: 'Java 是后端开发的核心编程语言，岗位要求候选人能够独立完成复杂的业务逻辑开发、性能调优以及代码审查工作。',
    currentEvidence: '候选人已参与 3 个大型 Java 项目开发与交付，在团队中担任核心开发角色，代码评审通过率 95% 以上。',
    gapDesc: '当前水平与岗位要求高度一致，无需额外提升，建议保持对新版本特性的关注。',
    suggestedContent: ['JVM 调优与性能监控进阶', 'Java 21 新特性实践'],
    practiceProjects: ['参与知名开源项目贡献代码', '对现有系统进行性能瓶颈分析与优化'],
  },
  {
    skillName: 'Spring Boot',
    requiredLevel: '熟练',
    currentLevel: '熟练',
    gapLevel: '无差距',
    gapLevelColor: 'green',
    importanceStars: 5,
    priority: '无需提升',
    category: 'matched',
    whyNeeded: 'Spring Boot 是构建微服务应用的主流框架，岗位要求熟练使用其生态组件进行 RESTful API 开发与微服务治理。',
    currentEvidence: '候选人使用 Spring Boot 完成了多个微服务模块开发，熟练运用自动配置、AOP 切面、拦截器等高级特性。',
    gapDesc: '与岗位要求匹配良好，建议进一步深入 Spring Cloud 微服务治理体系。',
    suggestedContent: ['Spring Boot 核心源码解读', 'Spring Cloud 微服务治理实战'],
    practiceProjects: ['搭建一套完整的微服务脚手架模板'],
  },
  {
    skillName: 'Redis',
    requiredLevel: '熟练',
    currentLevel: '掌握',
    gapLevel: '中等差距',
    gapLevelColor: 'orange',
    importanceStars: 4,
    priority: '高',
    category: 'toImprove',
    whyNeeded: 'Redis 在分布式系统中用于缓存加速、分布式锁、消息队列等场景，是高并发系统的必备中间件。',
    currentEvidence: '候选人了解 Redis 基本数据结构与常用命令，曾在项目中使用 Redis 做简单缓存，但缺乏集群部署与哨兵模式经验。',
    gapDesc: '缓存穿透/击穿/雪崩防护策略不熟悉，Redis 集群与持久化方案了解不足，需要系统学习高阶特性。',
    suggestedContent: [
      'Redis 核心数据结构深入理解与选型',
      'Redis Cluster 集群部署与哨兵模式',
      '缓存穿透、击穿、雪崩解决方案',
      'Redis 持久化机制 RDB/AOF 深入',
    ],
    practiceProjects: ['为现有业务系统引入 Redis 缓存层', '搭建 Redis Cluster 并进行压力与故障转移测试'],
  },
  {
    skillName: 'Linux 服务器运维',
    requiredLevel: '掌握',
    currentLevel: '了解',
    gapLevel: '中等差距',
    gapLevelColor: 'orange',
    importanceStars: 3,
    priority: '中',
    category: 'toImprove',
    whyNeeded: '线上问题排查、服务部署、环境配置、日志分析都需要 Linux 运维能力，这是后端开发工程师的基本功。',
    currentEvidence: '候选人掌握常用 Linux 命令（ls/cd/top/ps/grep），能进行简单日志查看与文件操作，但缺乏线上排障经验。',
    gapDesc: 'Shell 脚本编写能力不足，对系统监控（CPU/内存/磁盘）、网络诊断等高级操作不熟悉。',
    suggestedContent: [
      'Shell 脚本编程实战',
      'Linux 网络诊断工具（tcpdump/netstat/ss）',
      '系统性能监控（Prometheus + Grafana）',
    ],
    practiceProjects: ['编写自动化部署与健康检查脚本', '模拟线上故障场景并完成排查演练'],
  },
  {
    skillName: 'Kubernetes (K8s)',
    requiredLevel: '掌握',
    currentLevel: '未掌握',
    gapLevel: '较大差距',
    gapLevelColor: 'red',
    importanceStars: 4,
    priority: '高',
    category: 'missing',
    whyNeeded: 'Kubernetes 是容器化部署的行业标准，岗位需要候选人能独立完成服务的容器化部署与编排管理。',
    currentEvidence: '候选人尚未接触 K8s 相关知识，对容器编排概念了解较少，需从零开始学习。',
    gapDesc: '需要系统学习 Docker 容器化基础、K8s 核心架构概念以及常用资源对象的管理与配置。',
    suggestedContent: [
      'Docker 容器化基础与最佳实践',
      'Kubernetes 核心概念与架构设计',
      'Pod、Service、Deployment、ConfigMap 等核心资源',
      'Helm Chart 包管理与模板化部署',
    ],
    practiceProjects: ['将现有微服务项目容器化并部署到 K8s 集群', '搭建本地 K8s 开发环境（minikube/k3s）'],
  },
  {
    skillName: 'Elasticsearch',
    requiredLevel: '了解',
    currentLevel: '未掌握',
    gapLevel: '较小差距',
    gapLevelColor: 'orange',
    importanceStars: 2,
    priority: '低',
    category: 'missing',
    whyNeeded: 'ES 用于日志检索与全文搜索场景，岗位要求了解基本原理即可，不需要深入掌握。',
    currentEvidence: '候选人尚未接触 Elasticsearch，但具备 SQL 与数据库基础，学习曲线相对平缓。',
    gapDesc: '需了解 ES 的基本概念（索引/文档/分片/副本）以及基础的 RESTful 查询语法。',
    suggestedContent: ['Elasticsearch 基础入门', 'Kibana 日志查询与可视化'],
    practiceProjects: ['搭建 ELK 日志收集与分析系统'],
  },
  {
    skillName: 'Python 数据分析',
    requiredLevel: '了解',
    currentLevel: '熟练',
    gapLevel: '已超出要求',
    gapLevelColor: 'green',
    importanceStars: 3,
    priority: '无需提升',
    category: 'transferable',
    whyNeeded: '岗位偶尔需要编写数据统计脚本，Python 可用于此类辅助性任务。',
    currentEvidence: '候选人具备扎实的 Python 编程基础，曾使用 Pandas/NumPy 进行数据清洗、分析与可视化。',
    gapDesc: '当前水平已超过岗位要求，该技能可作为迁移优势，用于数据驱动的业务优化与自动化脚本编写。',
    suggestedContent: ['将 Python 技能应用于后端日志分析与监控告警'],
    practiceProjects: ['编写自动化数据报表生成与异常检测工具'],
  },
  {
    skillName: '团队管理经验',
    requiredLevel: '了解',
    currentLevel: '熟练',
    gapLevel: '已超出要求',
    gapLevelColor: 'green',
    importanceStars: 3,
    priority: '无需提升',
    category: 'transferable',
    whyNeeded: '高级开发工程师需要具备一定的技术领导力，能够指导初级工程师完成任务并进行 Code Review。',
    currentEvidence: '候选人曾带领 3 人小组完成项目交付，具备任务分解、进度管理与跨部门沟通能力。',
    gapDesc: '管理能力已超出岗位要求，可在入职后快速承担 Tech Lead 角色，带领小团队完成迭代目标。',
    suggestedContent: ['敏捷开发方法论（Scrum/Kanban）', '技术方案设计与评审流程规范'],
    practiceProjects: ['主导一次团队技术分享会', '设计并推动 Code Review 流程优化'],
  },
])

const activeCategory = ref('all')
const drawerVisible = ref(false)
const currentDetail = ref<GapSkill | null>(null)

// ==================== 计算属性 ====================
const categories = computed(() => {
  const total = tableData.length
  return [
    {
      key: 'matched',
      label: '已满足技能',
      count: tableData.filter((d) => d.category === 'matched').length,
      color: '#22c55e',
      percent: Math.round((tableData.filter((d) => d.category === 'matched').length / total) * 100),
    },
    {
      key: 'toImprove',
      label: '待提升技能',
      count: tableData.filter((d) => d.category === 'toImprove').length,
      color: '#f59e0b',
      percent: Math.round((tableData.filter((d) => d.category === 'toImprove').length / total) * 100),
    },
    {
      key: 'missing',
      label: '缺失技能',
      count: tableData.filter((d) => d.category === 'missing').length,
      color: '#ef4444',
      percent: Math.round((tableData.filter((d) => d.category === 'missing').length / total) * 100),
    },
    {
      key: 'transferable',
      label: '可迁移技能',
      count: tableData.filter((d) => d.category === 'transferable').length,
      color: '#165DFF',
      percent: Math.round((tableData.filter((d) => d.category === 'transferable').length / total) * 100),
    },
  ]
})

const totalGapSkills = computed(
  () => tableData.filter((d) => d.category === 'toImprove' || d.category === 'missing').length
)

const filteredTableData = computed(() => {
  if (activeCategory.value === 'all') return tableData
  return tableData.filter((d) => d.category === activeCategory.value)
})

// ==================== 方法 ====================
function levelTagType(level: string): 'success' | 'primary' | 'warning' | 'info' | 'danger' {
  const map: Record<string, 'success' | 'primary' | 'warning' | 'info' | 'danger'> = {
    '精通': 'success',
    '熟练': 'primary',
    '掌握': 'warning',
    '了解': 'info',
    '未掌握': 'danger',
  }
  return map[level] || 'info'
}

function priorityTagType(priority: string): 'danger' | 'warning' | 'info' | 'success' {
  const map: Record<string, 'danger' | 'warning' | 'info' | 'success'> = {
    '高': 'danger',
    '中': 'warning',
    '低': 'info',
    '无需提升': 'success',
  }
  return map[priority] || 'info'
}

function getCategoryLabel(key: string): string {
  const map: Record<string, string> = {
    matched: '已满足技能',
    toImprove: '待提升技能',
    missing: '缺失技能',
    transferable: '可迁移技能',
  }
  return map[key] || key
}

function filterByCategory(key: string): void {
  activeCategory.value = activeCategory.value === key ? 'all' : key
}

function clearFilter(): void {
  activeCategory.value = 'all'
}

function showDetail(row: GapSkill): void {
  currentDetail.value = row
  drawerVisible.value = true
}

function closeDrawer(): void {
  drawerVisible.value = false
  currentDetail.value = null
}

function goBack(): void {
  router.push('/candidate/jobMatch')
}

function goToLearningPath(): void {
  router.push('/candidate/learningPath')
}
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

.gap-diagnosis-page {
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

  &__score {
    font-size: 22px;
    font-weight: 800;
    color: $brand-blue;
  }

  &__divider {
    color: #cbd5e1;
    margin: 0 4px;
  }

  &__right {
    display: flex;
    gap: 12px;
  }
}

// ==================== 页面主体 ====================
.page-body {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 24px 0 48px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

// ==================== 数据概览卡片 ====================
.overview-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;

  @media (max-width: 900px) { grid-template-columns: repeat(2, 1fr); }
  @media (max-width: 500px) { grid-template-columns: 1fr; }
}

.overview-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-radius: $radius;
  border: 1px solid $border-color;
  background: $bg-card;
  box-shadow: $shadow;
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &__icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;

    &--brand { background: #eff6ff; color: $brand-blue; }
    &--blue { background: #eff6ff; color: $brand-blue; }
    &--warning { background: #fffbeb; color: #f59e0b; }
    &--success { background: #f0fdf4; color: #22c55e; }
  }

  &__body { flex: 1; min-width: 0; }

  &__value {
    margin: 0;
    font-size: 20px;
    font-weight: 700;
    color: $text-primary;
    word-break: break-all;
  }

  &__label {
    margin: 4px 0 0;
    font-size: 13px;
    color: $text-secondary;
  }
}

// ==================== 分类统计卡片 ====================
.category-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;

  @media (max-width: 900px) { grid-template-columns: repeat(2, 1fr); }
  @media (max-width: 500px) { grid-template-columns: 1fr; }
}

.category-card {
  background: $bg-card;
  border: 2px solid $border-color;
  border-radius: $radius;
  padding: 20px;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: $shadow;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  &--active {
    border-color: $brand-blue;
    box-shadow: 0 0 0 3px rgba(22, 93, 255, 0.1);
  }

  &__count {
    font-size: 36px;
    font-weight: 800;
    line-height: 1;
    margin-bottom: 4px;
  }

  &__label {
    font-size: 14px;
    color: $text-secondary;
    margin-bottom: 12px;
  }

  &__bar {
    height: 6px;
    background: #e2e8f0;
    border-radius: 3px;
    overflow: hidden;
    margin-bottom: 6px;
  }

  &__bar-fill {
    height: 100%;
    border-radius: 3px;
    transition: width 0.5s ease;
  }

  &__percent {
    font-size: 12px;
    color: #94a3b8;
  }
}

// ==================== 表格区域 ====================
.table-section {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius;
  padding: 24px;
  box-shadow: $shadow;

  &__header {
    margin-bottom: 16px;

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
}

.table-skill-name {
  font-weight: 600;
  color: $text-primary;
}

.gap-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
  vertical-align: middle;

  &--green { background: #22c55e; }
  &--orange { background: #f59e0b; }
  &--red { background: #ef4444; }
}

// ==================== 抽屉样式 ====================
.drawer-block {
  margin-bottom: 24px;

  h4 {
    margin: 0 0 10px;
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  p {
    margin: 0;
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.7;
    padding-left: 24px;
  }

  ul {
    margin: 0;
    padding-left: 40px;

    li {
      font-size: 14px;
      color: $text-secondary;
      line-height: 1.7;
      padding: 2px 0;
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
