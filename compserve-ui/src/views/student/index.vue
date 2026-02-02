<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="header-nav">
      <div class="nav-container">
        <div class="logo-section">
          <i class="fas fa-trophy"></i>
          <span class="logo-text">智启赛途</span>
        </div>

        <nav class="main-nav">
          <router-link to="/student" class="nav-item active">首页</router-link>
         <!--
          <div class="nav-item dropdown">
            <span>智能功能 <i class="fas fa-angle-down"></i></span>
            <div class="dropdown-menu">
              <div class="dropdown-header">AI赋能竞赛管理</div>
              <a href="#" v-for="item in intelligentFeatures" :key="item.name">
                <i :class="item.icon"></i> {{ item.name }}
              </a>
            </div>
          </div>
          -->
         <router-link to="/competition" class="nav-item">竞赛</router-link>
          <!--
          <a href="#" class="nav-item">经验圈</a>
          <a href="#" class="nav-item">模拟考试</a>
          <a href="#" class="nav-item">刷题训练</a>
          -->
        </nav>

       <div class="nav-actions">
         <el-dropdown @command="handleCommand" class="avatar-container" trigger="hover">
           <div class="avatar-wrapper">
             <img :src="userStore.avatar" class="user-avatar-circle" />
           </div>
           <template #dropdown>
             <el-dropdown-menu>
               <router-link to="/student-center/profile">
                 <el-dropdown-item>个人中心</el-dropdown-item>
               </router-link>
               <el-dropdown-item divided command="logout">
                 <span>退出登录</span>
               </el-dropdown-item>
             </el-dropdown-menu>
           </template>
         </el-dropdown>
       </div>
      </div>
    </header>

    <!-- 轮播图 -->
    <div class="slider" @mouseenter="pauseSlider" @mouseleave="resumeSlider">
      <div class="slider-track" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
        
        <!-- 第一张轮播图 -->
        <div class="slide">
          <div class="slide-content slide-1">
            <span class="slide-badge">热门赛事</span>
            <h1>高校程序设计训练平台</h1>
            <p class="subtitle">暨蓝桥杯大赛备赛SaaS平台</p>
            <p class="description">一站式竞赛学习平台，提供学·练·测·评全流程服务，助力你在编程竞赛中脱颖而出</p>
          </div>
        </div>

        <!-- 第二张轮播图 -->
        <div class="slide">
          <div class="slide-content slide-2">
            <span class="slide-badge">最新赛事</span>
            <h1>AI创新挑战赛2025</h1>
            <p class="subtitle">探索人工智能前沿技术</p>
            <p class="description">与顶尖AI开发者同台竞技，赢取高额奖金和名企实习机会</p>
          </div>
        </div>
      </div>

      <!-- 轮播指示器 -->
      <div class="slider-indicators">
        <button 
          v-for="index in 2" 
          :key="index"
          :class="['indicator', { 'active': currentSlide === index-1 }]"
          @click="goToSlide(index-1)"
        ></button>
      </div>

      <!-- 导航箭头 -->
      <button class="slider-nav prev" @click="prevSlide">
        <i class="fa fa-chevron-left"></i>
      </button>
      <button class="slider-nav next" @click="nextSlide">
        <i class="fa fa-chevron-right"></i>
      </button>
    </div>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <div class="content-grid">
        <!-- 竞赛活动流程 -->
        <div class="card competition-flow">
          <div class="card-header">
            <i class="fa fa-calendar-alt"></i>
            <h2>竞赛活动流程</h2>
          </div>
          <div class="flow-steps">
            <div class="step">
              <div class="step-icon">
                <i class="fa fa-user-plus"></i>
              </div>
              <div class="step-content">
                <h3>报名阶段</h3>
                <p>填写报名信息并提交相关材料，审核通过后获得参赛资格。</p>
              </div>
            </div>
            <div class="step">
              <div class="step-icon">
                <i class="fa fa-play"></i>
              </div>
              <div class="step-content">
                <h3>竞赛开始</h3>
                <p>线上竞赛平台开放，参赛者可登录系统开始答题或提交相关资料。</p>
              </div>
            </div>
            <div class="step">
              <div class="step-icon">
                <i class="fa fa-flag-checkered"></i>
              </div>
              <div class="step-content">
                <h3>竞赛结束</h3>
                <p>系统自动提交所有答案，停止答题功能或停止提交相关资料。</p>
              </div>
            </div>
            <div class="step">
              <div class="step-icon">
                <i class="fa fa-trophy"></i>
              </div>
              <div class="step-content">
                <h3>结果公布</h3>
                <p>官网公布获奖名单，并发送获奖通知至注册邮箱。</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 近期报名 -->
        <div class="card recent-registrations">
          <div class="card-header">
            <i class="fa fa-clipboard"></i>
            <h2>近期报名</h2>
          </div>
          <div class="registration-list">
            <div 
              v-for="item in registrationItems" 
              :key="item.id"
              class="registration-item"
              :class="`type-${item.type}`"
              @click="showRegistrationDetails(item.id)"
            >
              <div class="item-icon" :class="item.color">
                <i :class="item.icon"></i>
              </div>
              <div class="item-content">
                <h3>{{ item.title }}</h3>
                <div class="item-meta">
                  <span><i class="fa fa-calendar-alt"></i> {{ item.date }}</span>
                  <span><i :class="item.teamIcon"></i> {{ item.teamType }}</span>
                </div>
              </div>
              <div class="item-arrow">
                <i class="fa fa-chevron-right" :class="item.arrowColor"></i>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!--页脚-->
    <footer class="page-footer">
      <div class="footer-container">
        <div class="footer-section">
          <h4><i class="fas fa-trophy"></i> 智启赛途</h4>
          <p>专注为高校学生提供全方位的竞赛管理与培训服务，助力学生在各类编程竞赛中取得优异成绩。</p>
          </div>
        <div class="footer-section">
          <h4>快速链接</h4>
          <div class="footer-links">
            <router-link to="/student" class="nav-item">首页</router-link>
            <router-link to="/competition" class="nav-item">竞赛</router-link>
           <!--
            <a href="#">经验圈</a>
            <a href="#">关于我们</a>
            -->
          </div>
        </div>
       
        <!--
        <div class="footer-section">
          <h4>快捷链接</h4>
          <div class="footer-links">
            <router-link to="/student" class="nav-item">首页</router-link>
            <router-link to="/competition" class="nav-item">竞赛</router-link>
            <a href="#">经验圈</a>
            <a href="#">模拟考试</a>
            <a href="#">刷题训练</a>
          </div>
        </div>
    -->
        <div class="footer-section">
          <h4>关于我们</h4>
          <div class="social-links">
            <a href="#"><i class="fab fa-weixin"></i></a>
            <a href="#"><i class="fab fa-weibo"></i></a>
            <a href="#"><i class="fab fa-qq"></i></a>
          </div>
        </div>
      </div>
    </footer>

    <!-- 近期报名详情弹窗 -->
    <div class="modal-overlay" :class="{ 'active': showRegistrationModal }" @click="closeModal">
      <div class="modal" @click.stop>
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
          <button class="close-btn" @click="closeModal">
            <i class="fa fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="team-list">
            <div v-for="team in selectedTeams" :key="team.name" class="team-item">
              <div class="team-header">
                <span class="team-name">{{ team.name }}</span>
                <span class="team-competition">{{ team.competition }}</span>
                <span class="team-date">{{ team.date }}</span>
                <span class="team-status" :class="team.status === '已报名' ? 'approved' : 'pending'">
                  {{ team.status }}
                </span>
              </div>
              <div class="team-members">
                <span>队员：</span>
                <span v-for="member in team.members" :key="member" class="member-tag">
                  {{ member }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import useUserStore from '@/store/modules/user'
import { ElMessageBox } from 'element-plus'
export default {
  name: 'HomePage',
  data() {
    return {
      userStore: useUserStore(),
      currentSlide: 0,
      slideInterval: null,
      mobileMenuOpen: false,
      showRegistrationModal: false,
      modalTitle: '',
      selectedTeams: [],
      registrationItems: [
        {
          id: 1,
          title: '"大"项目有了个大项目素材',
          date: '2025.7.15',
          teamType: '团队赛',
          type: 'team',
          icon: 'fa fa-project-diagram',
          color: 'purple',
          arrowColor: 'purple'
        },
        {
          id: 2,
          title: '"小"项目有了个小项目素材',
          date: '2025.7.20',
          teamType: '个人赛',
          type: 'individual',
          icon: 'fa fa-laptop-code',
          color: 'blue',
          arrowColor: 'blue'
        },
        {
          id: 3,
          title: 'AI创新挑战赛2025',
          date: '2025.7.25',
          teamType: '团队赛',
          type: 'team',
          icon: 'fa fa-brain',
          color: 'green',
          arrowColor: 'green'
        }
      ],
      registrationData: {
        1: {
          title: '"大"项目有了个大项目素材',
          teams: [
            {
              name: '创新先锋队',
              competition: '全国大学生程序设计大赛',
              status: '已报名',
              members: ['张三', '李四', '王五'],
              date: '2025-07-10'
            },
            {
              name: '代码艺术家',
              competition: '高校计算机创新大赛',
              status: '已报名',
              members: ['赵六', '钱七', '孙八'],
              date: '2025-07-11'
            }
          ]
        },
        2: {
          title: '"小"项目有了个小项目素材',
          teams: [
            {
              name: '个人挑战者',
              competition: '个人编程能力挑战赛',
              status: '已报名',
              members: ['李明'],
              date: '2025-07-15'
            }
          ]
        },
        3: {
          title: 'AI创新挑战赛2025',
          teams: [
            {
              name: 'AI探索者',
              competition: '全国AI创新大赛',
              status: '已报名',
              members: ['陈明', '刘洋', '张伟'],
              date: '2025-07-18'
            }
          ]
        }
      }
    }
  },
  mounted() {
    this.startSlider()
  },
  beforeUnmount() {
    this.stopSlider()
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.userStore.logOut().then(() => {
            location.href = '/login'
          })
        }).catch(() => {})
      }
    },
    startSlider() {
      this.slideInterval = setInterval(this.nextSlide, 5000)
    },
    stopSlider() {
      if (this.slideInterval) {
        clearInterval(this.slideInterval)
      }
    },
    pauseSlider() {
      this.stopSlider()
    },
    resumeSlider() {
      this.startSlider()
    },
    nextSlide() {
      this.currentSlide = (this.currentSlide + 1) % 2
    },
    prevSlide() {
      this.currentSlide = (this.currentSlide - 1 + 2) % 2
    },
    goToSlide(index) {
      this.currentSlide = index
    },
    toggleMobileMenu() {
      this.mobileMenuOpen = !this.mobileMenuOpen
    },
    goToIntelligent() {
      window.location.href = 'intelligent.html'
    },
    goToCompetition() {
      window.location.href = 'competition.html'
    },
    showRegistrationDetails(id) {
      const data = this.registrationData[id]
      if (data) {
        this.modalTitle = data.title
        this.selectedTeams = data.teams
        this.showRegistrationModal = true
      }
    },
    closeModal() {
      this.showRegistrationModal = false
    }
  }
}
</script>

<style scoped>
/* 基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', 'system-ui', sans-serif;
  background-color: #f9fafb;
  line-height: 1.6;
}

.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ==================== 顶部导航 ==================== */
.header-nav {
  background: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  height: 64px;
  gap: 40px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  font-size: 20px;
  font-weight: 600;
}

.logo-text {
  font-size: 18px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 0;
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
}

.nav-item:hover,
.nav-item.active {
  color: white;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: white;
  border-radius: 2px;
}

.dropdown {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  margin-top: 8px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 12px;
  min-width: 200px;
  display: none;
  z-index: 1000;
}

.dropdown:hover .dropdown-menu {
  display: block;
}

.dropdown-header {
  color: #6366f1;
  font-weight: 600;
  font-size: 13px;
  margin-bottom: 8px;
  padding: 4px 8px;
}

.dropdown-menu a {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  color: #4b5563;
  text-decoration: none;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s;
}

.dropdown-menu a:hover {
  background: #f3f4f6;
  color: #6366f1;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-box {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  padding: 6px 16px;
  gap: 8px;
  transition: all 0.3s;
}

.search-box:focus-within {
  background: rgba(255, 255, 255, 0.3);
}

.search-box i {
  color: white;
  font-size: 14px;
}

.search-box input {
  background: transparent;
  border: none;
  outline: none;
  color: white;
  font-size: 14px;
  width: 200px;
}

.search-box input::placeholder {
  color: rgba(255, 255, 255, 0.7);
}

.avatar-container {
  display: flex;
  align-items: center;
}
.avatar-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 2px rgba(255,255,255,0.3);
}

/* 移动端菜单 */
.mobile-menu {
  display: none;
  background: white;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  padding: 0.75rem 1rem;
  flex-direction: column;
  gap: 0.75rem;
}

.mobile-menu.active {
  display: flex;
}

.mobile-nav-item {
  color: #6b7280;
  text-decoration: none;
  padding: 0.5rem 0;
  transition: color 0.3s;
}

.mobile-nav-item:hover,
.mobile-nav-item.active {
  color: #7c3aed;
}

.mobile-smart-features h4 {
  color: #7c3aed;
  font-weight: 500;
  margin-bottom: 0.5rem;
}

.mobile-smart-features ul {
  list-style: none;
  padding-left: 1rem;
}

.mobile-smart-features li {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
  color: #6b7280;
  font-size: 0.875rem;
}

.mobile-search {
  position: relative;
  margin: 0.5rem 0;
}

.mobile-search i {
  position: absolute;
  left: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
}

.mobile-search input {
  width: 100%;
  padding: 0.5rem 0.5rem 0.5rem 2.5rem;
  border: 1px solid #d1d5db;
  border-radius: 9999px;
  outline: none;
}

.mobile-login-btn {
  border: 1px solid #7c3aed;
  color: #7c3aed;
  background: none;
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  font-weight: 500;
  margin-top: 0.5rem;
}

/* 轮播图样式 */
.slider {
  height: 28rem;
  position: relative;
  overflow: hidden;
}

.slider-track {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease;
}

.slide {
  flex: 0 0 100%;
  position: relative;
}

.slide-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 1rem;
  max-width: 1200px;
  margin: 0 auto;
}

.slide-1 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  align-items: flex-start;
  text-align: left;
}

.slide-2 {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  align-items: flex-end;
  text-align: right;
}

.slide-badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
  border-radius: 50px;
  font-size: 0.75rem;
  font-weight: 600;
  margin-bottom: 1rem;
}

.slide-1 .slide-badge {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}

.slide-2 .slide-badge {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.slide h1 {
  font-size: 3rem;
  font-weight: bold;
  margin-bottom: 1rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.subtitle {
  font-size: 1.5rem;
  opacity: 0.9;
  margin-bottom: 1.5rem;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.description {
  font-size: 1.125rem;
  margin-bottom: 2rem;
  max-width: 32rem;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.cta-button {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
  border: none;
  padding: 0.75rem 2rem;
  border-radius: 0.5rem;
  font-weight: 500;
  font-size: 1.125rem;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.cta-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}

.slider-indicators {
  position: absolute;
  bottom: 2rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.5rem;
}

.indicator {
  width: 0.75rem;
  height: 0.75rem;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  border: none;
  cursor: pointer;
  transition: all 0.3s;
}

.indicator.active {
  width: 1.5rem;
  border-radius: 0.5rem;
  background: white;
}

.slider-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.3);
  color: white;
  border: none;
  width: 3rem;
  height: 3rem;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.slider-nav:hover {
  background: rgba(255, 255, 255, 0.5);
}

.prev {
  left: 1rem;
}

.next {
  right: 1rem;
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 3rem 1rem;
  width: 100%;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2rem;
}

.card {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
  padding: 1.5rem;
  transition: all 0.3s ease;
}

.card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px -5px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.card-header i {
  color: #7c3aed;
  font-size: 1.5rem;
}

.card-header h2 {
  font-size: 1.5rem;
  font-weight: bold;
  color: #1f2937;
}


/* 竞赛流程样式 */
.flow-steps {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.step {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
}

.step-icon {
  width: 2rem;
  height: 2rem;
  border-radius: 50%;
  background: #e0e7ff;
  color: #4f46e5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.step-content h3 {
  font-size: 1.125rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.step-content p {
  color: #6b7280;
  font-size: 0.875rem;
  line-height: 1.5;
}

/* 近期报名样式 */
.registration-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.registration-item {
  display: flex;
  align-items: center;
  padding: 1rem;
  background: #f9fafb;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
}

.registration-item:hover {
  background: #f3f4f6;
  transform: translateX(4px);
}

.type-team {
  border-left-color: #8b5cf6;
}

.type-individual {
  border-left-color: #3b82f6;
}

.item-icon {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 1rem;
  flex-shrink: 0;
}

.item-icon.purple {
  background: #ede9fe;
  color: #7c3aed;
}

.item-icon.blue {
  background: #dbeafe;
  color: #2563eb;
}

.item-icon.green {
  background: #dcfce7;
  color: #16a34a;
}

.item-content {
  flex: 1;
}

.item-content h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0.5rem;
}

.item-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.875rem;
  color: #6b7280;
}

.item-meta span {
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.item-arrow {
  color: #6b7280;
  transition: color 0.3s;
}

.registration-item:hover .item-arrow {
  color: #374151;
}

.item-arrow.purple {
  color: #7c3aed;
}

.item-arrow.blue {
  color: #2563eb;
}

.item-arrow.green {
  color: #16a34a;
}

/* 页脚样式 */
/* ==================== 页脚 ==================== */
.page-footer {
  background: #1f2937;
  color: white;
  padding: 40px 24px 24px;
  margin-top: 60px;
}

.footer-container {
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
}

.footer-section h4 {
  font-size: 16px;
  margin: 0 0 16px 0;
  font-weight: 600;
}

.footer-section p {
  font-size: 14px;
  color: #9ca3af;
  line-height: 1.6;
}

.footer-links {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-links a {
  color: #9ca3af;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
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
  color: white;
  text-decoration: none;
  transition: all 0.3s;
}

.social-links a:hover {
  background: #8b5cf6;
  transform: translateY(-2px);
}

/* ==================== 响应式 ==================== */
@media (max-width: 900px) {
  .comp-grid {
    grid-template-columns: 1fr;
  }
  
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  
  .footer-container {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .nav-container {
    flex-wrap: wrap;
    height: auto;
    padding: 12px 16px;
  }
  
  .main-nav {
    flex-wrap: wrap;
    gap: 16px;
  }
  
  .search-box input {
    width: 150px;
  }
  
  .filter-container {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-item {
    width: 100%;
  }
  
  .footer-container {
    grid-template-columns: 1fr;
  }
}
/* 导航链接下划线动画 */
.nav-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: #8b5cf6;
  transition: width 0.3s ease;
}

.nav-item:hover::after {
  width: 100%;
}

/* 卡片悬停效果增强 */
.card {
  position: relative;
  overflow: hidden;
}

.card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(139, 92, 246, 0.04), transparent);
  transition: left 0.6s ease;
}

.card:hover::before {
  left: 100%;
}

/* 按钮悬停效果 */
.cta-button {
  position: relative;
  overflow: hidden;
}

.cta-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.cta-button:hover::before {
  left: 100%;
}

/* 滚动条样式 */
.modal-body::-webkit-scrollbar {
  width: 6px;
}

.modal-body::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.modal-body::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.modal-body::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 加载动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card {
  animation: fadeIn 0.6s ease-out;
}

.registration-item {
  animation: fadeIn 0.6s ease-out;
}

.registration-item:nth-child(1) { animation-delay: 0.1s; }
.registration-item:nth-child(2) { animation-delay: 0.2s; }
.registration-item:nth-child(3) { animation-delay: 0.3s; }

/* 确保图片覆盖整个轮播图区域 */
.slide::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  z-index: -1;
}

.btn-white {
  background-color: white;
  color: #333; /* 文字颜色 */
  border: 1px solid #ddd;
  padding: 8px 16px;
  border-radius: 4px;
  text-decoration: none;
  display: inline-block;
  transition: all 0.3s;
}

.btn-white:hover {
  background-color: #f5f5f5;
  border-color: #ccc;
}

/* 轮播图内容层级调整 */
.slide-content {
  z-index: 2;
}

/* 移动端优化 */
@media (max-width: 480px) {
  .header-container {
    padding: 0.5rem 1rem;
  }
  
  .logo {
    font-size: 1.25rem;
  }
  
  .slider {
    height: 16rem;
  }
  
  .slide h1 {
    font-size: 1.5rem;
  }
  
  .subtitle {
    font-size: 1rem;
  }
  
  .description {
    font-size: 0.875rem;
  }
  
  .cta-button {
    padding: 0.5rem 1.5rem;
    font-size: 1rem;
  }
  
  .main-content {
    padding: 1.5rem 1rem;
  }
  
  .card {
    padding: 1rem;
  }
  
  .step {
    gap: 0.75rem;
  }
  
  .step-icon {
    width: 1.75rem;
    height: 1.75rem;
  }
  
  .registration-item {
    padding: 0.75rem;
  }
  
  .item-icon {
    width: 2rem;
    height: 2rem;
    margin-right: 0.75rem;
  }
}

/* 高对比度模式支持 */
@media (prefers-contrast: high) {
  .card {
    border: 1px solid #e5e7eb;
  }
  
  .registration-item {
    border-left-width: 3px;
  }
  
  .nav-item.active {
    border-bottom-width: 3px;
  }
}

/* 减少动画支持 */
@media (prefers-reduced-motion: reduce) {
  .card,
  .registration-item,
  .slider-track,
  .modal {
    transition: none;
    animation: none;
  }
  
  .nav-item::after,
  .card::before,
  .cta-button::before {
    display: none;
  }
}
</style>
