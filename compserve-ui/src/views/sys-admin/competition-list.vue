<template>
  <div class="space-y-8">
    <!-- 页面标题 -->
    <div class="flex items-center justify-between">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">智能赛事管理</h2>
        <p class="text-gray-500 mt-1">全生命周期赛事管理，高效处理赛事事务</p>
      </div>
      <div class="flex gap-3">
        <button class="btn-admin-primary flex items-center gap-2">
          <i class="fa fa-eye"></i>
          <span>查看已发布赛事信息</span>
        </button>
        <div class="status-selector relative">
          <button @click="toggleStatusDropdown" class="btn-admin-outline flex items-center gap-2">
            <i class="fa fa-filter"></i>
            <span>筛选</span>
            <i class="fa fa-caret-down"></i>
          </button>
          <transition name="fade">
            <div v-if="statusDropdownOpen" class="status-dropdown absolute right-0 mt-2 w-40 bg-white rounded-lg shadow-lg z-10 py-1 border border-gray-100">
              <div class="px-4 py-2 hover:bg-gray-50 cursor-pointer text-sm text-gray-700" @click="filterStatus('all')">全部状态</div>
              <div class="px-4 py-2 hover:bg-gray-50 cursor-pointer text-sm text-gray-700" @click="filterStatus('preparing')">筹备中</div>
              <div class="px-4 py-2 hover:bg-gray-50 cursor-pointer text-sm text-gray-700" @click="filterStatus('ongoing')">进行中</div>
              <div class="px-4 py-2 hover:bg-gray-50 cursor-pointer text-sm text-gray-700" @click="filterStatus('finished')">已结束</div>
            </div>
          </transition>
        </div>
      </div>
    </div>

    <!-- 所有赛事列表 -->
    <section class="space-y-6">
      <div class="flex items-center justify-between">
        <h3 class="text-xl font-semibold flex items-center gap-2 text-gray-800">
          <div class="p-1.5 bg-admin-100 rounded-lg text-admin-600">
            <i class="fa fa-list-ol"></i>
          </div>
          所有赛事列表
        </h3>
        <div class="flex items-center gap-3">
          <div class="relative">
            <input type="text" placeholder="搜索赛事..." class="admin-input pl-10 pr-4 py-2 w-64">
            <i class="fa fa-search absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400"></i>
          </div>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="i in 3" :key="i" class="bg-white rounded-xl overflow-hidden shadow-sm border border-gray-100 animate-pulse">
          <div class="h-40 bg-gray-200"></div>
          <div class="p-6 space-y-4">
            <div class="h-6 bg-gray-200 rounded w-3/4"></div>
            <div class="h-4 bg-gray-200 rounded w-full"></div>
            <div class="h-4 bg-gray-200 rounded w-1/2"></div>
            <div class="pt-4 border-t border-gray-100 flex justify-between">
              <div class="h-8 bg-gray-200 rounded w-24"></div>
              <div class="h-8 bg-gray-200 rounded w-16"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-else-if="competitionList.length === 0" class="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center">
        <div class="w-24 h-24 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-6 text-gray-300">
          <i class="fa fa-inbox text-4xl"></i>
        </div>
        <h3 class="text-lg font-medium text-gray-900 mb-2">暂无赛事数据</h3>
        <p class="text-gray-500 mb-6">当前没有任何赛事记录，您可以点击右上角按钮创建新赛事</p>
        <button class="btn-admin-primary">
          <i class="fa fa-plus mr-2"></i>创建新赛事
        </button>
      </div>

      <!-- Data State -->
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="(item, index) in competitionList" :key="index" class="admin-card group hover:-translate-y-1 transition-all duration-300">
          <div class="relative">
            <div class="h-40 bg-gray-200 bg-cover bg-center" :style="{ backgroundImage: `url(${item.image || 'https://placehold.co/800x600?text=Event'})` }"></div>
            <div class="absolute top-0 right-0" v-if="item.isHot">
               <div class="bg-yellow-500 text-white text-xs font-bold px-3 py-1 rounded-bl-lg shadow-md">
                 <i class="fa fa-fire mr-1"></i>热门
               </div>
            </div>
          </div>
          <div class="p-6">
            <div class="flex justify-between items-start mb-3">
              <h4 class="text-lg font-bold text-gray-800 line-clamp-1" :title="item.name">{{ item.name }}</h4>
              <span class="admin-badge" :class="getStatusClass(item.status)">{{ getStatusLabel(item.status) }}</span>
            </div>
            <p class="text-sm text-gray-600 mb-4 line-clamp-2 h-10">{{ item.description }}</p>
            <div class="flex justify-between items-center text-sm text-gray-500 mb-4">
              <span class="flex items-center"><i class="fa fa-calendar-o mr-2 text-admin-400"></i>{{ item.date }}</span>
              <span class="flex items-center"><i class="fa fa-users mr-2 text-admin-400"></i>{{ item.applicants }}人报名</span>
            </div>
            <div class="pt-4 border-t border-gray-100 flex justify-between items-center">
              <button class="text-admin-600 hover:text-admin-800 font-medium text-sm flex items-center gap-1 transition-colors">
                <i class="fa fa-eye"></i>
                <span>查看详情</span>
              </button>
              <div class="flex gap-3">
                <button class="text-gray-400 hover:text-admin-600 transition-colors" title="分享">
                  <i class="fa fa-share-alt"></i>
                </button>
                <button class="text-gray-400 hover:text-admin-600 transition-colors" title="收藏">
                  <i class="fa fa-bookmark-o"></i>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="!loading && competitionList.length > 0" class="flex items-center justify-between pt-6">
        <div class="text-sm text-gray-500">显示 1 至 {{ competitionList.length }} 条，共 {{ competitionList.length }} 条</div>
        <div class="flex gap-2">
          <button class="w-8 h-8 flex items-center justify-center border border-gray-200 rounded-lg bg-white text-gray-400 hover:bg-gray-50 disabled:opacity-50 transition-colors" disabled>
            <i class="fa fa-chevron-left text-xs"></i>
          </button>
          <button class="w-8 h-8 flex items-center justify-center border border-admin-500 bg-admin-50 text-admin-600 font-medium rounded-lg shadow-sm">1</button>
          <button class="w-8 h-8 flex items-center justify-center border border-gray-200 rounded-lg bg-white text-gray-400 hover:bg-gray-50 disabled:opacity-50 transition-colors" disabled>
            <i class="fa fa-chevron-right text-xs"></i>
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const statusDropdownOpen = ref(false)
const loading = ref(true)

const competitionList = ref([])

const mockData = [
  {
    name: '全国大学生程序设计大赛',
    status: 'ongoing',
    description: '面向全国高校的年度程序设计竞赛，提升算法设计与编程能力，选拔优秀IT人才。',
    date: '2023-11-15',
    applicants: 328,
    isHot: true,
    image: 'https://placehold.co/800x600/e0e7ff/4f46e5?text=ACM'
  },
  {
    name: '人工智能创新挑战赛',
    status: 'preparing',
    description: '探索AI前沿技术，解决实际问题的创新竞赛平台，鼓励跨学科融合创新。',
    date: '2023-12-05',
    applicants: 156,
    isHot: false,
    image: 'https://placehold.co/800x600/d1fae5/059669?text=AI'
  },
  {
    name: '创新创业大赛',
    status: 'finished',
    description: '年度创新创业盛会，发掘优秀创业项目和团队，对接投资机构与孵化资源。',
    date: '2023-09-20',
    applicants: 89,
    isHot: false,
    image: 'https://placehold.co/800x600/fee2e2/dc2626?text=Startup'
  }
]

onMounted(() => {
  // Simulate loading
  setTimeout(() => {
    competitionList.value = mockData
    loading.value = false
  }, 1000)
})

const toggleStatusDropdown = () => {
  statusDropdownOpen.value = !statusDropdownOpen.value
}

const filterStatus = (status) => {
  console.log('Filter status:', status)
  statusDropdownOpen.value = false
  loading.value = true
  // Simulate API call
  setTimeout(() => {
    if (status === 'all') {
      competitionList.value = mockData
    } else {
      competitionList.value = mockData.filter(item => item.status === status)
    }
    loading.value = false
  }, 500)
}

const getStatusLabel = (status) => {
  const map = {
    preparing: '筹备中',
    ongoing: '进行中',
    finished: '已结束'
  }
  return map[status] || status
}

const getStatusClass = (status) => {
  const map = {
    preparing: 'admin-badge-success',
    ongoing: 'admin-badge-primary',
    finished: 'admin-badge-danger'
  }
  return map[status] || 'admin-badge-gray'
}
</script>

<style scoped>
/* Scoped styles can be minimal now as we use admin.scss */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
