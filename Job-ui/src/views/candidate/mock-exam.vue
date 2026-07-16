<template>
  <div class="exam-page">
    <CandidateNavbar />

    <main class="main-content">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <div class="page-icon-wrapper">
            <i class="fa fa-file-alt page-icon"></i>
          </div>
          <div class="page-info">
            <h1 class="page-title">模拟题库</h1>
            <p class="page-desc">提供全面的在线测评服务，包括模拟测评、正式测评、错题分析等功能，助力你的学习与成长。</p>
          </div>
        </div>

        <!-- 次级导航 -->
        <div class="sub-tabs">
          <button
            :class="['sub-tab', { active: examTab === 'hall' }]"
            @click="examTab = 'hall'"
          >
            <i class="fa fa-home"></i>
            <span>测评大厅</span>
          </button>
          <button
            :class="['sub-tab', { active: examTab === 'mine' }]"
            @click="examTab = 'mine'"
          >
            <i class="fa fa-history"></i>
            <span>我的测评</span>
          </button>
        </div>

        <template v-if="examTab === 'hall'">
          <!-- 推荐测评 -->
          <section class="section">
            <div class="section-header">
              <h2 class="section-title">
                <i class="fa fa-star"></i>
                推荐测评
              </h2>
            </div>
            <div class="exam-cards">
              <div
                v-for="exam in recommendedExams"
                :key="exam.id"
                class="exam-card"
                @click="joinExam(exam)"
              >
                <div class="card-header">
                  <div class="card-icon">
                    <i :class="exam.icon || 'fa fa-file-text-o'"></i>
                  </div>
                  <span class="card-badge">{{ exam.difficulty }}</span>
                </div>
                <h3 class="card-title">{{ exam.title }}</h3>
                <p class="card-desc">{{ exam.desc }}</p>
                <div class="card-meta">
                  <span class="meta-item">
                    <i class="fa fa-clock-o"></i>
                    {{ exam.duration }}分钟
                  </span>
                  <span class="meta-item">
                    <i class="fa fa-star"></i>
                    {{ exam.score }}分
                  </span>
                  <span class="meta-item">
                    <i class="fa fa-users"></i>
                    {{ exam.attendCount }}人已考
                  </span>
                </div>
                <button class="btn-start">
                  <i class="fa fa-play-circle"></i>
                  开始测评
                </button>
              </div>
            </div>
          </section>

          <!-- 测评分类 -->
          <section class="section">
            <div class="section-header">
              <h2 class="section-title">
                <i class="fa fa-th-large"></i>
                测评分类
              </h2>
            </div>
            <div class="category-grid">
              <div
                v-for="cat in categories"
                :key="cat.id"
                class="category-card"
                @click="filterByCategory(cat)"
              >
                <div class="category-icon" :class="cat.iconClass">
                  <i :class="cat.icon"></i>
                </div>
                <div class="category-info">
                  <div class="category-name">{{ cat.name }}</div>
                  <div class="category-count">{{ cat.count }}门测评</div>
                </div>
                <i class="fa fa-arrow-right arrow-icon"></i>
              </div>
            </div>
          </section>

          <!-- 全部测评 -->
          <section class="section">
            <div class="section-header">
              <h2 class="section-title">
                <i class="fa fa-list"></i>
                全部测评
              </h2>
              <span class="exam-count">共 {{ allExams.length }} 门测评</span>
            </div>
            <div class="exam-list">
              <div
                v-for="exam in allExams"
                :key="exam.id"
                class="exam-list-item"
              >
                <div class="list-left">
                  <div class="list-icon">
                    <i :class="exam.icon || 'fa fa-file-text-o'"></i>
                  </div>
                  <div class="list-content">
                    <h3 class="list-title">{{ exam.title }}</h3>
                    <p class="list-desc">{{ exam.desc }}</p>
                    <div class="list-meta">
                      <span class="meta-tag">{{ exam.category }}</span>
                      <span class="meta-item">
                        <i class="fa fa-clock-o"></i>
                        {{ exam.duration }}分钟
                      </span>
                      <span class="meta-item">
                        <i class="fa fa-star"></i>
                        {{ exam.score }}分
                      </span>
                      <span class="meta-item">
                        <i class="fa fa-users"></i>
                        {{ exam.attendCount }}人已考
                      </span>
                    </div>
                  </div>
                </div>
                <button class="btn-action" @click="joinExam(exam)">
                  <span>参加测评</span>
                  <i class="fa fa-arrow-right"></i>
                </button>
              </div>
            </div>

            <!-- 空状态 -->
            <div v-if="allExams.length === 0" class="empty-state">
              <i class="fa fa-search"></i>
              <p>暂无测评内容</p>
            </div>
          </section>
        </template>

        <template v-else>
          <!-- 我的测评 -->
          <section class="section">
            <div class="section-header">
              <h2 class="section-title">
                <i class="fa fa-history"></i>
                我的测评记录
              </h2>
            </div>
            <div class="exam-list" v-if="myExams.length">
              <div
                v-for="item in myExams"
                :key="item.id"
                class="exam-list-item"
              >
                <div class="list-left">
                  <div class="list-icon">
                    <i :class="item.icon || 'fa fa-file-text-o'"></i>
                  </div>
                  <div class="list-content">
                    <h3 class="list-title">{{ item.title }}</h3>
                    <p class="list-desc">{{ item.desc }}</p>
                    <div class="list-meta">
                      <span class="meta-tag">{{ item.category }}</span>
                      <span class="meta-item">
                        <i class="fa fa-clock-o"></i>
                        {{ item.duration }}分钟
                      </span>
                      <span class="meta-item result" :class="getScoreClass(item.myScore, item.score)">
                        <i class="fa fa-trophy"></i>
                        得分 {{ item.myScore }}/{{ item.score }}
                      </span>
                      <span class="meta-item">
                        <i class="fa fa-calendar"></i>
                        {{ item.finishTime }}
                      </span>
                    </div>
                  </div>
                </div>
                <button class="btn-action btn-secondary" @click="viewReport(item)">
                  <span>查看报告</span>
                  <i class="fa fa-eye"></i>
                </button>
              </div>
            </div>
            <div v-else class="empty-state">
              <i class="fa fa-file-text-o"></i>
              <p>暂无测评记录</p>
              <button class="btn-primary" @click="examTab = 'hall'">去参加测评</button>
            </div>
          </section>
        </template>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="page-footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-section">
            <h4>职引未来</h4>
            <p>专注为就业求职者提供全方位的岗位管理与培训服务，助力求职者在各类编程岗位中取得优异评估结果。</p>
          </div>
          <div class="footer-section">
            <h4>快速链接</h4>
            <ul>
              <li><a href="/candidate">首页</a></li>
              <li><a href="/jobs">岗位列表</a></li>
              <li><a href="/mock-exam">模拟题库</a></li>
            </ul>
          </div>
          <div class="footer-section">
            <h4>关于我们</h4>
            <div class="social-links">
              <a href="#"><i class="fa fa-weixin"></i></a>
              <a href="#"><i class="fa fa-weibo"></i></a>
              <a href="#"><i class="fa fa-qq"></i></a>
            </div>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import CandidateNavbar from "@/components/CandidateNavbar.vue";
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const examTab = ref('hall')

// 分类图标映射
const categoryIconMap = {
  programming: { icon: 'fa fa-code', iconClass: 'icon-code' },
  database: { icon: 'fa fa-database', iconClass: 'icon-db' },
  cs_basic: { icon: 'fa fa-desktop', iconClass: 'icon-pc' },
  ai: { icon: 'fa fa-brain', iconClass: 'icon-ai' }
}

// 模拟数据
const recommendedExams = ref([
  {
    id: 1,
    title: 'Java 基础能力测评',
    desc: '涵盖 Java 基础语法、面向对象、集合框架、异常处理等核心知识点',
    duration: 60,
    score: 100,
    difficulty: '中等',
    attendCount: 1258,
    icon: 'fa fa-coffee'
  },
  {
    id: 2,
    title: '前端开发综合测评',
    desc: '考察 HTML、CSS、JavaScript 及主流框架的综合应用能力',
    duration: 90,
    score: 150,
    difficulty: '困难',
    attendCount: 892,
    icon: 'fa fa-code'
  },
  {
    id: 3,
    title: '数据结构与算法',
    desc: '经典算法与数据结构题目，检验你的编程思维能力',
    duration: 120,
    score: 200,
    difficulty: '困难',
    attendCount: 654,
    icon: 'fa fa-sitemap'
  }
])

const categories = ref([
  { id: 1, name: '编程基础', code: 'programming', count: 24, ...categoryIconMap.programming },
  { id: 2, name: '数据库', code: 'database', count: 18, ...categoryIconMap.database },
  { id: 3, name: '计算机基础', code: 'cs_basic', count: 32, ...categoryIconMap.cs_basic },
  { id: 4, name: '人工智能', code: 'ai', count: 15, ...categoryIconMap.ai }
])

const allExams = ref([
  {
    id: 1,
    title: 'Java 基础能力测评',
    desc: '涵盖 Java 基础语法、面向对象、集合框架、异常处理等核心知识点',
    duration: 60,
    score: 100,
    category: '编程基础',
    attendCount: 1258,
    icon: 'fa fa-coffee'
  },
  {
    id: 2,
    title: 'MySQL 数据库进阶',
    desc: '深入理解 MySQL 索引优化、事务处理、存储引擎等高级特性',
    duration: 45,
    score: 80,
    category: '数据库',
    attendCount: 786,
    icon: 'fa fa-database'
  },
  {
    id: 3,
    title: '操作系统原理',
    desc: '进程管理、内存管理、文件系统等操作系统核心概念',
    duration: 60,
    score: 100,
    category: '计算机基础',
    attendCount: 523,
    icon: 'fa fa-server'
  },
  {
    id: 4,
    title: '机器学习入门',
    desc: '监督学习、无监督学习基础算法及应用场景',
    duration: 90,
    score: 120,
    category: '人工智能',
    attendCount: 445,
    icon: 'fa fa-brain'
  },
  {
    id: 5,
    title: 'Vue.js 实战测评',
    desc: 'Vue3 组合式 API、响应式原理、组件通信等实战技能',
    duration: 60,
    score: 100,
    category: '编程基础',
    attendCount: 678,
    icon: 'fa fa-vuejs'
  },
  {
    id: 6,
    title: 'Redis 缓存技术',
    desc: 'Redis 数据结构、持久化方案、分布式锁等核心技术',
    duration: 45,
    score: 80,
    category: '数据库',
    attendCount: 398,
    icon: 'fa fa-redis'
  }
])

const myExams = ref([
  {
    id: 1,
    paperId: 1,
    title: 'Java 基础能力测评',
    desc: '涵盖 Java 基础语法、面向对象、集合框架、异常处理等核心知识点',
    duration: 60,
    score: 100,
    myScore: 85,
    category: '编程基础',
    finishTime: '2024-01-15 14:30'
  },
  {
    id: 2,
    paperId: 2,
    title: 'MySQL 数据库进阶',
    desc: '深入理解 MySQL 索引优化、事务处理、存储引擎等高级特性',
    duration: 45,
    score: 80,
    myScore: 72,
    category: '数据库',
    finishTime: '2024-01-10 10:00'
  }
])

function joinExam(exam) {
  if (!exam || !exam.id) return
  ElMessage.info(`开始测评: ${exam.title}`)
  router.push({
    path: `/mock-exam/take/${exam.id}`,
    query: {
      title: exam.title || '',
      duration: exam.duration || '',
      score: exam.score || ''
    }
  })
}

function viewReport(item) {
  if (!item || !item.paperId) {
    ElMessage.warning('缺少测评卷信息，暂时无法查看报告')
    return
  }
  ElMessage.info(`查看测评报告: ${item.title}`)
  router.push({
    path: `/mock-exam/take/${item.paperId}`,
    query: { recordId: item.id }
  })
}

function filterByCategory(cat) {
  if (!cat || !cat.code) return
  ElMessage.info(`筛选分类: ${cat.name}`)
}

function getScoreClass(score, total) {
  const percent = (score / total) * 100
  if (percent >= 90) return 'excellent'
  if (percent >= 70) return 'good'
  if (percent >= 60) return 'pass'
  return 'fail'
}

onMounted(() => {})
</script>

<style scoped>
/* 全局样式 */
.exam-page {
  min-height: 100vh;
  background: #f8fafc;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

/* 页面头部 */
.main-content {
  padding: 32px 0;
}

.page-header {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 32px;
}

.page-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, #0891b2 0%, #06b6d4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.page-icon {
  font-size: 28px;
  color: #ffffff;
}

.page-info {
  flex: 1;
}

.page-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.page-desc {
  margin: 0;
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  max-width: 600px;
}

/* 次级导航 */
.sub-tabs {
  display: flex;
  gap: 0;
  background: #ffffff;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 32px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.sub-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 24px;
  font-size: 14px;
  font-weight: 500;
  color: #64748b;
  background: transparent;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.sub-tab:hover {
  color: #0891b2;
  background: #f0fdfa;
}

.sub-tab.active {
  color: #ffffff;
  background: #0891b2;
}

/* 区块 */
.section {
  margin-bottom: 32px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.section-title i {
  color: #0891b2;
}

.exam-count {
  font-size: 13px;
  color: #94a3b8;
}

/* 推荐测评卡片 */
.exam-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.exam-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s;
}

.exam-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(8, 145, 178, 0.15);
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #ecfeff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #0891b2;
}

.card-badge {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: #f1f5f9;
  color: #64748b;
}

.card-title {
  margin: 0 0 10px;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.card-desc {
  margin: 0 0 16px;
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
}

.meta-tag {
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  background: #f1f5f9;
  color: #64748b;
  margin-right: 8px;
}

.btn-start {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 12px;
  background: #0891b2;
  color: #ffffff;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-start:hover {
  background: #0e7490;
}

/* 分类网格 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.category-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.2s;
}

.category-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateX(4px);
}

.category-icon {
  width: 44px;
  height: 44px;
  border-radius: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.icon-code { background: #ede9fe; color: #7c3aed; }
.icon-db { background: #dbeafe; color: #2563eb; }
.icon-pc { background: #dcfce7; color: #16a34a; }
.icon-ai { background: #fce7f3; color: #db2777; }

.category-info {
  flex: 1;
  min-width: 0;
}

.category-name {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 2px;
}

.category-count {
  font-size: 12px;
  color: #94a3b8;
}

.arrow-icon {
  font-size: 14px;
  color: #cbd5e1;
  flex-shrink: 0;
}

.category-card:hover .arrow-icon {
  color: #0891b2;
}

/* 测评列表 */
.exam-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.exam-list-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  transition: all 0.2s;
}

.exam-list-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.list-left {
  display: flex;
  gap: 14px;
  flex: 1;
  min-width: 0;
}

.list-icon {
  width: 44px;
  height: 44px;
  border-radius: 11px;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #64748b;
  flex-shrink: 0;
}

.list-content {
  flex: 1;
  min-width: 0;
}

.list-title {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.list-desc {
  margin: 0 0 10px;
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.list-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.meta-item.result {
  font-weight: 600;
}

.meta-item.result.excellent { color: #10b981; }
.meta-item.result.good { color: #0891b2; }
.meta-item.result.pass { color: #f59e0b; }
.meta-item.result.fail { color: #ef4444; }

.btn-action {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #0891b2;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.btn-action:hover {
  background: #0e7490;
}

.btn-action.btn-secondary {
  background: #f1f5f9;
  color: #64748b;
}

.btn-action.btn-secondary:hover {
  background: #e2e8f0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #ffffff;
  border-radius: 12px;
}

.empty-state i {
  font-size: 48px;
  color: #cbd5e1;
  margin-bottom: 16px;
}

.empty-state p {
  margin: 0 0 20px;
  color: #94a3b8;
  font-size: 14px;
}

.btn-primary {
  padding: 10px 24px;
  background: #0891b2;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-primary:hover {
  background: #0e7490;
}

/* 页脚 */
.page-footer {
  background: #1e293b;
  color: #cbd5e1;
  padding: 40px 0;
  margin-top: 40px;
}

.footer-content {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}

.footer-section h4 {
  margin: 0 0 16px;
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
}

.footer-section p {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
}

.footer-section ul {
  margin: 0;
  padding: 0;
  list-style: none;
}

.footer-section li {
  margin-bottom: 8px;
}

.footer-section a {
  color: #cbd5e1;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s;
}

.footer-section a:hover {
  color: #ffffff;
}

.social-links {
  display: flex;
  gap: 12px;
}

.social-links a {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.social-links a:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 响应式 */
@media (max-width: 900px) {
  .exam-cards {
    grid-template-columns: repeat(2, 1fr);
  }
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .exam-cards {
    grid-template-columns: 1fr;
  }
  .category-grid {
    grid-template-columns: 1fr;
  }
  .exam-list-item {
    flex-direction: column;
    align-items: flex-start;
  }
  .btn-action {
    width: 100%;
    justify-content: center;
  }
  .footer-content {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>