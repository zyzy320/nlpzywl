<template>
  <div class="jobs-page">
    <CandidateNavbar />

    <!-- 筛选区域 -->
    <div class="filter-bar">
      <div class="container">
        <div class="filter-row">
          <div class="filter-group">
            <label class="filter-label">岗位类型：</label>
            <select v-model="filterType" class="filter-select" @change="applyFilters">
              <option value="">全部</option>
              <option v-for="type in jobTypeOptions" :key="type" :value="type">{{ type }}</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">投递状态：</label>
            <select v-model="filterStatus" class="filter-select" @change="applyFilters">
              <option value="">全部</option>
              <option value="open">投递中</option>
              <option value="closed">非投递期</option>
            </select>
          </div>
          <button class="btn-reset" @click="resetFilters">
            <i class="fa fa-refresh"></i>
            <span>重置筛选</span>
          </button>
        </div>
      </div>
    </div>

    <!-- 主体内容区 -->
    <main class="main-content">
      <div class="container">
        <div class="content-wrapper">
          <!-- 左侧主区域 -->
          <div class="left-panel">
            <!-- 统计信息 -->
            <div class="stats-bar">
              <span>共计 {{ jobList.length }} 个符合条件的岗位</span>
            </div>

            <!-- 热门岗位 -->
            <div class="section">
              <div class="section-header">
                <div class="section-title">
                  <i class="fa fa-fire hot-icon"></i>
                  <h2>热门岗位</h2>
                </div>
              </div>

              <div class="job-list">
                <div
                  v-for="job in jobList"
                  :key="job.id"
                  class="job-card"
                  @click="viewJobDetail(job)"
                >
                  <div class="job-header">
                    <div class="job-icon">
                      <i class="fa fa-briefcase"></i>
                    </div>
                    <span
                      class="status-badge"
                      :class="job.status === 'open' ? 'status-open' : 'status-closed'"
                    >
                      {{ job.status === 'open' ? '投递中' : '非投递期' }}
                    </span>
                  </div>

                  <h3 class="job-title">{{ job.title }}</h3>

                  <div class="job-tags">
                    <span class="tag tag-type">{{ job.type }}</span>
                    <span class="tag tag-salary">{{ job.salary }}</span>
                  </div>

                  <div class="job-info">
                    <span class="info-item">
                      <i class="fa fa-building"></i>
                      {{ job.company }}
                    </span>
                    <span class="info-item">
                      <i class="fa fa-map-marker"></i>
                      {{ job.city }}
                    </span>
                  </div>

                  <div class="job-desc">{{ job.description }}</div>

                  <div class="job-footer">
                    <span class="deadline">
                      <i class="fa fa-calendar"></i>
                      {{ job.deadline }}
                    </span>
                    <button
                      class="btn-apply"
                      :class="{ disabled: job.status !== 'open' }"
                      @click.stop="handleApply(job)"
                    >
                      {{ job.status === 'open' ? '立即投递' : '已截止' }}
                    </button>
                  </div>
                </div>
              </div>

              <!-- 加载更多 -->
              <div v-if="hasMore" class="load-more">
                <button class="btn-load-more" @click="loadMore">
                  <i class="fa fa-chevron-down"></i>
                  <span>加载更多</span>
                </button>
              </div>
              <div v-else-if="jobList.length > 0" class="no-more">
                <i class="fa fa-check-circle"></i>
                <span>已加载全部岗位</span>
              </div>

              <!-- 空状态 -->
              <div v-if="jobList.length === 0" class="empty-state">
                <i class="fa fa-search"></i>
                <p>暂无符合条件的岗位</p>
                <button class="btn-primary" @click="resetFilters">重置筛选条件</button>
              </div>
            </div>
          </div>

          <!-- 右侧边栏 -->
          <aside class="right-sidebar">
            <!-- 近期投递 -->
            <div class="sidebar-card">
              <div class="sidebar-header">
                <i class="fa fa-history"></i>
                <h3>近期投递</h3>
              </div>
              <div class="recent-list" v-if="recentApplications.length > 0">
                <div v-for="(item, idx) in recentApplications" :key="idx" class="recent-item">
                  <div class="recent-dot"></div>
                  <div class="recent-content">
                    <p class="recent-title">{{ item.title }}</p>
                    <p class="recent-time">{{ item.time }}</p>
                  </div>
                </div>
              </div>
              <div v-else class="empty-recent">
                <p>暂无投递记录</p>
              </div>
            </div>

            <!-- 热门标签 -->
            <div class="sidebar-card">
              <div class="sidebar-header">
                <i class="fa fa-tags"></i>
                <h3>热门标签</h3>
              </div>
              <div class="tag-cloud">
                <span
                  v-for="tag in hotTags"
                  :key="tag"
                  class="cloud-tag"
                  @click="filterByTag(tag)"
                >
                  {{ tag }}
                </span>
              </div>
            </div>
          </aside>
        </div>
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
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";

// 筛选条件
const filterType = ref("");
const filterStatus = ref("open");
const selectedTag = ref("");

// 岗位列表
const jobList = ref([]);
const pageNum = ref(1);
const pageSize = ref(10);
const hasMore = ref(true);

// 岗位类型选项
const jobTypeOptions = ref(["软件设计", "算法设计", "前端开发", "后端开发", "数据分析", "产品经理"]);

// 热门标签
const hotTags = ref(["软件设计", "算法设计", "创新创业", "数学建模", "Java开发", "前端技术", "AI算法", "数据结构"]);

// 近期投递
const recentApplications = ref([
  { title: "AI产品助理 - 星图智能", time: "2天前" },
  { title: "数据分析师 - 数策科技", time: "5天前" },
]);

// 模拟岗位数据
const mockJobs = [
  {
    id: 1,
    title: "AI 产品助理",
    company: "星图智能",
    city: "杭州",
    salary: "12-18K",
    type: "产品",
    status: "open",
    description: "负责AI产品的需求分析、产品设计和项目管理，推动产品迭代优化。",
    deadline: "2024-02-28",
  },
  {
    id: 2,
    title: "数据分析师",
    company: "数策科技",
    city: "上海",
    salary: "14-22K",
    type: "数据",
    status: "open",
    description: "负责业务数据的收集、清洗和分析，提供数据驱动的业务洞察。",
    deadline: "2024-03-05",
  },
  {
    id: 3,
    title: "前端开发工程师",
    company: "云启网络",
    city: "深圳",
    salary: "15-25K",
    type: "技术",
    status: "open",
    description: "负责公司核心产品的前端开发，使用Vue/React等现代前端技术栈。",
    deadline: "2024-02-25",
  },
  {
    id: 4,
    title: "Java后端开发",
    company: "智联科技",
    city: "北京",
    salary: "18-30K",
    type: "技术",
    status: "closed",
    description: "负责后端系统架构设计和开发，保障系统稳定性和性能。",
    deadline: "2024-01-30",
  },
  {
    id: 5,
    title: "算法工程师",
    company: "深思考AI",
    city: "杭州",
    salary: "25-40K",
    type: "算法",
    status: "open",
    description: "负责机器学习算法的研究与实现，优化推荐系统和NLP模型。",
    deadline: "2024-03-10",
  },
];

// 加载岗位列表
function loadJobs() {
  // 模拟分页加载
  const start = (pageNum.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  
  let filtered = [...mockJobs];
  
  // 按类型筛选
  if (filterType.value) {
    filtered = filtered.filter(job => job.type === filterType.value);
  }
  
  // 按状态筛选
  if (filterStatus.value) {
    filtered = filtered.filter(job => job.status === filterStatus.value);
  }
  
  // 按标签筛选
  if (selectedTag.value) {
    filtered = filtered.filter(job => job.title.includes(selectedTag.value) || job.type.includes(selectedTag.value));
  }
  
  const pageData = filtered.slice(start, end);
  jobList.value = [...jobList.value, ...pageData];
  hasMore.value = end < filtered.length;
}

// 应用筛选
function applyFilters() {
  pageNum.value = 1;
  jobList.value = [];
  hasMore.value = true;
  loadJobs();
}

// 重置筛选
function resetFilters() {
  filterType.value = "";
  filterStatus.value = "";
  selectedTag.value = "";
  applyFilters();
}

// 按标签筛选
function filterByTag(tag) {
  selectedTag.value = selectedTag.value === tag ? "" : tag;
  applyFilters();
}

// 加载更多
function loadMore() {
  pageNum.value++;
  loadJobs();
}

// 查看岗位详情
function viewJobDetail(job) {
  ElMessage.info(`查看岗位详情: ${job.title}`);
}

// 投递岗位
function handleApply(job) {
  if (job.status !== 'open') {
    ElMessage.warning('该岗位已截止投递');
    return;
  }
  ElMessage.success(`已投递岗位: ${job.title}`);
}

onMounted(() => {
  loadJobs();
});
</script>

<style scoped>
/* 全局样式 */
.jobs-page {
  min-height: 100vh;
  background: #f8fafc;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 筛选栏 */
.filter-bar {
  background: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  padding: 16px 0;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 24px;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  color: #334155;
  background: #ffffff;
  cursor: pointer;
  min-width: 140px;
  outline: none;
  transition: border-color 0.2s;
}

.filter-select:focus {
  border-color: #0891b2;
}

.btn-reset {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #8b5cf6;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  margin-left: auto;
}

.btn-reset:hover {
  background: #7c3aed;
}

/* 主体内容 */
.main-content {
  padding: 24px 0;
}

.content-wrapper {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
}

/* 左侧面板 */
.left-panel {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.stats-bar {
  font-size: 14px;
  color: #64748b;
}

.section {
  background: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.hot-icon {
  color: #f59e0b;
}

/* 岗位列表 */
.job-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.job-card {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.job-card:hover {
  border-color: #0891b2;
  box-shadow: 0 4px 12px rgba(8, 145, 178, 0.1);
}

.job-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 12px;
}

.job-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #ecfeff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #0891b2;
  font-size: 18px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-open {
  background: #dcfce7;
  color: #16a34a;
}

.status-closed {
  background: #fef2f2;
  color: #dc2626;
}

.job-title {
  margin: 0 0 12px;
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.job-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.tag-type {
  background: #f1f5f9;
  color: #64748b;
}

.tag-salary {
  background: #fef3c7;
  color: #d97706;
}

.job-info {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #64748b;
}

.job-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.job-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.deadline {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #94a3b8;
}

.btn-apply {
  padding: 8px 20px;
  background: #0891b2;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.btn-apply:hover:not(.disabled) {
  background: #0e7490;
}

.btn-apply.disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

/* 加载更多 */
.load-more,
.no-more {
  text-align: center;
  padding: 20px;
}

.btn-load-more {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 12px 32px;
  background: #f1f5f9;
  color: #64748b;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-load-more:hover {
  background: #e2e8f0;
  color: #334155;
}

.no-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #94a3b8;
  font-size: 14px;
}

.no-more i {
  color: #10b981;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-state i {
  font-size: 48px;
  color: #cbd5e1;
  margin-bottom: 16px;
}

.empty-state p {
  color: #94a3b8;
  font-size: 14px;
  margin-bottom: 20px;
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

/* 右侧边栏 */
.right-sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 90px;
}

.sidebar-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.sidebar-header i {
  color: #8b5cf6;
}

/* 近期投递 */
.recent-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recent-item {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.recent-item:hover {
  background: #f8fafc;
}

.recent-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #0891b2;
  margin-top: 8px;
  flex-shrink: 0;
}

.recent-content {
  flex: 1;
  min-width: 0;
}

.recent-title {
  margin: 0 0 4px;
  font-size: 13px;
  font-weight: 500;
  color: #334155;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recent-time {
  margin: 0;
  font-size: 12px;
  color: #94a3b8;
}

.empty-recent {
  text-align: center;
  padding: 20px;
  color: #94a3b8;
  font-size: 13px;
}

/* 标签云 */
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.cloud-tag {
  padding: 6px 12px;
  background: #f1f5f9;
  color: #64748b;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.cloud-tag:hover {
  background: #0891b2;
  color: #ffffff;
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
@media (max-width: 1024px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .right-sidebar {
    position: static;
  }
}

@media (max-width: 640px) {
  .filter-row {
    flex-wrap: wrap;
  }
  
  .btn-reset {
    margin-left: 0;
  }
  
  .footer-content {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
</style>