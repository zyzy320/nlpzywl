<template>
  <div class="bg-gray-50 font-sans antialiased min-h-screen">
    <!-- 导航栏 -->
    <header class="bg-gradient-purple text-white shadow-lg sticky top-0 z-50">
      <div class="container mx-auto px-4 py-3 flex justify-between items-center">
        <div class="flex items-center space-x-2">
          <div class="text-white text-2xl font-bold">
            <i class="fas fa-trophy mr-2"></i>智启赛途
          </div>
        </div>

        <!-- 桌面端导航 -->
        <nav class="hidden md:flex items-center space-x-8">
          <a href="#" class="text-white font-medium border-b-2 border-white pb-1">首页</a>
          <!-- 智能功能下拉菜单 -->
          <div class="relative group" id="dropdown-parent">
            <button class="text-white/90 hover:text-white font-medium nav-link py-1">
              <span>智能功能</span>
              <i class="fas fa-angle-down text-sm ml-1 transition-transform duration-200 group-hover:rotate-180"></i>
            </button>
            <div class="absolute left-1/2 transform -translate-x-1/2 mt-2 w-64 bg-white rounded-lg shadow-xl z-10 opacity-0 invisible transition-all duration-200 group-hover:opacity-100 group-hover:visible p-4" id="dropdown-menu">
              <h4 class="text-purple-800 font-semibold mb-2">AI赋能竞赛管理</h4>
              <ul class="space-y-2 text-sm text-gray-700">
                <li v-for="item in intelligentFeatures" :key="item.name">
                  <a href="#" class="flex items-start hover:bg-purple-50 rounded p-2 transition-colors text-gray-700 hover:text-purple-600">
                    <i :class="item.icon + ' text-purple-500 mt-0.5 mr-2'"></i>
                    <span>{{ item.name }}</span>
                  </a>
                </li>
              </ul>
            </div>
          </div>
          <a href="#" class="text-white/90 hover:text-white font-medium nav-link py-1">竞赛</a>
          <a href="#" class="text-white/90 hover:text-white font-medium nav-link py-1">经验圈</a>
          <a href="#" class="text-white/90 hover:text-white font-medium nav-link py-1">模拟考试</a>
          <a href="#" class="text-white/90 hover:text-white font-medium nav-link py-1">刷题训练</a>
        </nav>


        <!-- 搜索和登录 -->
        <div class="hidden md:flex items-center space-x-4">
          <button @click="logout" class="bg-white text-purple-600 hover:bg-gray-100 px-4 py-2 rounded-lg font-medium transition-all duration-300">退出</button>
        </div>
      </div>
    </header>

    <!-- 轮播广告条 -->
    <div class="relative slider-container overflow-hidden">
      <!-- 轮播轨道 -->
      <div class="flex h-full slider-track" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
        <div v-for="(slide, index) in slides" :key="index" class="slider-slide relative h-full w-full flex-shrink-0">
          <img :src="slide.image" class="w-full h-full object-cover" :alt="slide.title" loading="lazy">
          <div :class="['absolute inset-0', slide.gradient]">
            <div :class="['max-w-4xl mx-auto px-4 h-full flex flex-col justify-center text-white', slide.align === 'right' ? 'text-right' : '']">
              <span :class="['badge mb-4', slide.badgeClass, slide.align === 'right' ? 'self-end' : 'self-start']">{{ slide.badge }}</span>
              <h1 class="text-4xl md:text-5xl font-bold mb-4 drop-shadow-lg">{{ slide.title }}</h1>
              <p class="text-xl md:text-2xl opacity-90 mb-6 drop-shadow-md">{{ slide.subtitle }}</p>
              <p :class="['text-white text-lg mb-8 max-w-2xl drop-shadow-sm', slide.align === 'right' ? 'ml-auto' : '']">
                {{ slide.description }}
              </p>
              <div :class="['flex space-x-4', slide.align === 'right' ? 'justify-end' : '']">
                <button class="btn-primary px-8 py-3 text-lg">
                  <i :class="slide.btnIcon + ' mr-2'"></i>{{ slide.btnText }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 轮播指示器 -->
      <div class="absolute bottom-8 left-1/2 transform -translate-x-1/2 flex space-x-2">
        <button v-for="(_, index) in slides" :key="index" 
          :class="['slider-indicator transition rounded-full', currentSlide === index ? 'bg-white active' : 'bg-white/50 hover:bg-white']"
          @click="currentSlide = index"></button>
      </div>

      <!-- 导航箭头 -->
      <button class="absolute left-4 top-1/2 -translate-y-1/2 bg-white/30 hover:bg-white/50 text-white p-3 rounded-full transition shadow-md"
              @click="prevSlide">
        <i class="fas fa-chevron-left"></i>
      </button>
      <button class="absolute right-4 top-1/2 -translate-y-1/2 bg-white/30 hover:bg-white/50 text-white p-3 rounded-full transition shadow-md"
              @click="nextSlide">
        <i class="fas fa-chevron-right"></i>
      </button>
    </div>

    <!-- 主要内容 -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <!-- 竞赛活动 -->
        <div class="card bg-white rounded-lg shadow-sm p-6">
          <h2 class="text-2xl font-bold text-gray-800 mb-6 flex items-center">
            <i class="fas fa-calendar-alt text-indigo-500 mr-3"></i> 竞赛活动流程
          </h2>
          <div class="space-y-6">
            <div v-for="step in processSteps" :key="step.title" class="flex items-start">
              <div class="bg-indigo-100 text-indigo-600 rounded-full w-8 h-8 flex items-center justify-center mr-4 flex-shrink-0">
                <i :class="step.icon"></i>
              </div>
              <div>
                <h3 class="font-semibold text-gray-800">{{ step.title }}</h3>
                <p class="text-gray-500 mt-2 text-sm">{{ step.description }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 近期报名 -->
        <div class="card bg-white rounded-lg shadow-sm p-6">
          <h2 class="text-2xl font-bold text-gray-800 mb-6 flex items-center">
            <i class="fas fa-clipboard text-purple-500 mr-3"></i> 近期报名
          </h2>
          <div class="space-y-4">
            <div v-for="comp in recentCompetitions" :key="comp.title" class="flex items-start p-4 bg-gray-50 rounded-lg hover:bg-gray-100 transition duration-200">
              <div :class="[comp.iconBg, comp.iconColor, 'rounded-lg w-10 h-10 flex items-center justify-center mr-4 flex-shrink-0']">
                <i :class="comp.icon"></i>
              </div>
              <div class="flex-1">
                <h3 class="font-semibold text-gray-800">{{ comp.title }}</h3>
                <div class="flex items-center mt-2 text-sm text-gray-500">
                  <span class="mr-4"><i class="fas fa-calendar-alt mr-1"></i> {{ comp.date }}</span>
                  <span><i class="fas fa-users mr-1"></i> {{ comp.type }}</span>
                </div>
              </div>
              <button :class="[comp.btnColor, 'hover:text-opacity-80']">
                <i class="fas fa-chevron-right"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 页脚 -->
    <footer class="bg-gray-800 text-white py-12">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div>
            <h3 class="text-lg font-semibold mb-4 flex items-center">
              <i class="fas fa-trophy mr-2 text-yellow-400"></i> 智启赛途
            </h3>
            <p class="text-gray-400 text-sm">提供全面的竞赛学习、训练和评估服务，助力学生在各类编程竞赛中取得优异成绩。</p>
          </div>
          <div class="w-full">
            <h4 class="text-lg font-medium mb-4">快速链接</h4>
            <ul class="flex gap-4 whitespace-nowrap">
              <li><a href="#" class="text-gray-300 hover:text-white transition-colors">首页</a></li>
              <li><a href="#" class="text-gray-300 hover:text-white transition-colors">竞赛</a></li>
              <li><a href="#" class="text-gray-300 hover:text-white transition-colors">经验圈</a></li>
              <li><a href="#" class="text-gray-300 hover:text-white transition-colors">模拟考试</a></li>
              <li><a href="#" class="text-gray-300 hover:text-white transition-colors">刷题训练</a></li>
            </ul>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import useUserStore from '@/store/modules/user'
import { useRouter, onBeforeRouteLeave } from 'vue-router'
import { ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()

// 路由离开守卫
onBeforeRouteLeave((to, from, next) => {
  // 提示确认退出
  ElMessageBox.confirm('确定要退出当前账号吗？', '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 确认退出：执行注销并跳转登录
    userStore.logOut().then(() => {
      next('/login')
    }).catch(() => {
       // 即使注销出错，也要强制跳转
       next('/login')
    })
  }).catch(() => {
    // 取消：留在当前页
    next(false)
  })
})

// 模拟数据 - 智能功能
const intelligentFeatures = [
  { name: '学生组织管理', icon: 'fas fa-calendar-check' },
  { name: '智能组队匹配', icon: 'fas fa-calendar-check' },
  { name: '赛事进度追踪', icon: 'fas fa-calendar-check' },
  { name: '学生能力画像', icon: 'fas fa-calendar-check' },
  { name: '智能赛事推送', icon: 'fas fa-calendar-check' }
]

// 模拟数据 - 轮播图
const slides = [
  {
    image: 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=1470&q=80',
    gradient: 'bg-gradient-to-r from-purple-900/60 to-transparent',
    align: 'left',
    badge: '热门赛事',
    badgeClass: 'badge-purple',
    title: '高校程序设计训练平台',
    subtitle: '暨蓝桥杯大赛备赛SaaS平台',
    description: '一站式竞赛学习平台，提供学·练·测·评全流程服务，助力你在编程竞赛中脱颖而出',
    btnText: '立即参加',
    btnIcon: 'fas fa-rocket'
  },
  {
    image: 'https://images.unsplash.com/photo-1635070041078-e363dbe005cb?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=1470&q=80',
    gradient: 'bg-gradient-to-l from-blue-900/60 to-transparent',
    align: 'right',
    badge: '最新赛事',
    badgeClass: 'badge-blue',
    title: 'AI创新挑战赛2025',
    subtitle: '探索人工智能前沿技术',
    description: '与顶尖AI开发者同台竞技，赢取高额奖金和名企实习机会',
    btnText: '了解详情',
    btnIcon: 'fas fa-lightbulb'
  }
]

// 轮播控制
const currentSlide = ref(0)
const nextSlide = () => {
  currentSlide.value = (currentSlide.value + 1) % slides.length
}
const prevSlide = () => {
  currentSlide.value = (currentSlide.value - 1 + slides.length) % slides.length
}
// 自动轮播
let interval
onMounted(() => {
  interval = setInterval(nextSlide, 5000)
})
onUnmounted(() => {
  clearInterval(interval)
})

// 模拟数据 - 竞赛流程
const processSteps = [
  { title: '报名阶段', description: '填写报名信息并提交相关材料，审核通过后获得参赛资格。', icon: 'fas fa-user-plus' },
  { title: '竞赛开始', description: '线上竞赛平台开放，参赛者可登录系统开始答题或提交相关资料。', icon: 'fas fa-play' },
  { title: '竞赛结束', description: '系统自动提交所有答案，停止答题功能或停止提交相关资料。', icon: 'fas fa-flag-checkered' },
  { title: '结果公布', description: '官网公布获奖名单，并发送获奖通知至注册邮箱。', icon: 'fas fa-trophy' }
]

// 模拟数据 - 近期报名
const recentCompetitions = [
  {
    title: '"大"项目有了个大项目素材',
    date: '2025.7.15',
    type: '团队赛',
    icon: 'fas fa-project-diagram',
    iconBg: 'bg-purple-100',
    iconColor: 'text-purple-600',
    btnColor: 'text-purple-600'
  },
  {
    title: '"小"项目有了个小项目素材',
    date: '2025.7.20',
    type: '个人赛',
    icon: 'fas fa-laptop-code',
    iconBg: 'bg-blue-100',
    iconColor: 'text-blue-600',
    btnColor: 'text-blue-600'
  },
  {
    title: 'AI创新挑战赛2025',
    date: '2025.7.25',
    type: '团队赛',
    icon: 'fas fa-brain',
    iconBg: 'bg-green-100',
    iconColor: 'text-green-600',
    btnColor: 'text-green-600'
  }
]

function logout() {
  ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logOut().then(() => {
      // 使用 location.href 强制刷新跳转，避免路由守卫的二次拦截
      location.href = '/login';
    })
  }).catch(() => { });
}
</script>

<style scoped>
/* 自定义样式补充 */
.bg-gradient-purple {
  background: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);
}
.nav-link {
  position: relative;
}
.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background-color: #8b5cf6;
  transition: width 0.3s;
}
.nav-link:hover::after {
  width: 100%;
}
.badge {
  display: inline-block;
  padding: 0.25rem 0.75rem;
  border-radius: 50px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.badge-purple {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}
.badge-blue {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}
.btn-primary {
  background: linear-gradient(to right, #7c3aed, #8b5cf6);
  color: white;
  font-weight: 500;
  border-radius: 0.5rem;
  transition: all 0.3s;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}
.btn-primary:hover {
  background: linear-gradient(to right, #6d28d9, #7c3aed);
}
.slider-container {
  height: 28rem;
}
.slider-track {
  transition: transform 0.5s ease;
}
.slider-indicator.active {
  width: 1.5rem;
  border-radius: 0.5rem;
  background-color: white;
}
.slider-indicator {
  width: 0.75rem;
  height: 0.75rem;
}
.card {
  transition: all 0.3s ease;
}
.card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px -5px rgba(0, 0, 0, 0.15);
}
</style>