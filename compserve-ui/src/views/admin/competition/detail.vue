<template>
  <div class="min-h-screen bg-gray-50 font-sans text-left">

    <nav class="fixed top-0 left-0 right-0 h-16 bg-[#722ed1] z-[100] flex items-center justify-between px-8 shadow-lg">
      <div class="flex items-center gap-3">
        <div class="w-8 h-8 bg-yellow-400 rounded-lg flex items-center justify-center shadow-inner">
          <i class="fa fa-trophy text-white text-sm"></i>
        </div>
        <div class="flex flex-col">
          <span class="text-white font-black tracking-widest text-lg leading-none mb-1">“智启赛途”</span>
          <span class="text-white/60 text-[10px] font-bold uppercase tracking-tighter">高校竞赛AI智驭平台</span>
        </div>
      </div>

      <div class="flex items-center gap-6">
        <button
            @click="handleExport"
            class="flex items-center gap-2 px-5 py-2 bg-white/10 hover:bg-white/20 text-white rounded-xl border border-white/20 transition-all active:scale-95 text-xs font-bold"
        >
          <i class="fa fa-cloud-download text-yellow-400"></i>
          导出参赛名册 (Excel)
        </button>

        <div class="flex items-center gap-4 bg-white/10 px-4 py-1.5 rounded-xl border border-white/10">
          <div class="text-right hidden md:block">
            <p class="text-white text-xs font-black leading-none">系统管理员</p>
            <p class="text-white/50 text-[10px] font-mono">admin</p>
          </div>
          <div class="w-8 h-8 bg-white rounded-full flex items-center justify-center border-2 border-white/20">
            <i class="fa fa-user-circle text-[#722ed1]"></i>
          </div>
        </div>
      </div>
    </nav>

    <div class="p-6 pt-24">
      <div class="mb-6">
        <button @click="router.back()" class="flex items-center gap-2 px-4 py-2 bg-white hover:bg-gray-50 text-[#722ed1] rounded-full shadow-sm border border-gray-100 transition-all">
          <i class="fa fa-arrow-left"></i>
          <span class="text-sm font-semibold">返回列表</span>
        </button>
      </div>

      <div class="grid grid-cols-12 gap-8">
        <div class="col-span-12 space-y-8">

          <div class="relative rounded-[3rem] shadow-xl overflow-hidden h-[400px] mb-8">
            <div class="absolute inset-0">
              <img :src="info.bannerImage || 'https://placehold.co/1200x600?text=Competition+Banner'" class="w-full h-full object-cover" />
              <div class="absolute inset-0 bg-gradient-to-r from-black/70 via-black/50 to-black/30"></div>
            </div>

            <div class="absolute inset-0 flex items-center">
              <div class="container mx-auto px-8">
                <div class="max-w-3xl">
                  <span class="text-white/80 font-black text-xs uppercase tracking-widest mb-3 block">
                    NATIONAL COMPETITION PLATFORM
                  </span>
                  <h1 class="text-4xl md:text-5xl font-black text-white mb-4 tracking-tight drop-shadow-lg">
                    {{ info.competitionName }}
                  </h1>
                  <div class="flex flex-wrap gap-4">
                    <span class="flex items-center gap-2 bg-white/20 backdrop-blur-sm px-4 py-2 rounded-lg text-white text-sm">
                      <i class="fa fa-calendar-check-o"></i>
                      {{ formatDate(info.registerStartTime) }} — {{ formatDate(info.registerEndTime) }}
                    </span>
                    <span class="flex items-center gap-2 bg-[#722ed1] px-4 py-2 rounded-lg text-white text-sm">
                      <i class="fa fa-flash"></i> 正在报名中
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="flex items-center justify-between">
            <h3 class="text-2xl font-black text-gray-900 flex items-center gap-3">
              <div class="w-2 h-8 bg-[#722ed1] rounded-full"></div>
              已报名队伍展示
            </h3>

            <div class="flex items-center gap-4">
              <div class="flex items-center gap-2">
                <input v-model="filterRange.min" type="number" class="w-24 px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-[#722ed1] text-sm" placeholder="最低分">
                <input v-model="filterRange.max" type="number" class="w-24 px-3 py-1.5 bg-gray-50 border border-gray-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-[#722ed1] text-sm" placeholder="最高分">
                <button @click="applyRangeFilter" class="px-3 py-1.5 bg-[#722ed1] text-white rounded-xl font-bold hover:bg-[#5c1ed1] transition-all text-sm">
                  查询
                </button>
              </div>

              <div class="text-sm font-bold text-[#722ed1] bg-purple-50 px-4 py-2 rounded-2xl ring-1 ring-purple-100">
                {{ sortedTeamList.length }} 支队伍
              </div>
            </div>
          </div>

          <div class="bg-white rounded-[2.5rem] border border-gray-100 shadow-sm overflow-hidden text-left">
            <div class="grid grid-cols-12 gap-4 px-8 py-5 bg-gray-50/50 border-b border-gray-100 text-[11px] font-black text-gray-400 uppercase tracking-widest text-left">
              <div class="col-span-3">队伍名称</div>
              <div class="col-span-3">作品名称</div>
              <div class="col-span-2 text-center">负责人</div>
              <div class="col-span-2 text-center">指导老师</div>
              <div class="col-span-1 text-center">
                <div class="flex items-center justify-center gap-2">
                  <span>平均分</span>
                  <button @click="toggleSort" class="cursor-pointer text-gray-300 hover:text-[#722ed1] transition-colors p-0 border-none bg-transparent">
                    <i class="fa fa-filter" :class="{ 'text-[#722ed1]': currentSort !== '', 'rotate-180': currentSort === 'asc' }"></i>
                  </button>
                </div>
              </div>
              <div class="col-span-1 text-center">详情</div>
            </div>

            <div v-for="team in sortedTeamList" :key="team.register_id"
                 class="grid grid-cols-12 gap-4 px-8 py-6 items-center border-b border-gray-50 hover:bg-purple-50/40 transition-all group">
              <div class="col-span-3 font-bold text-gray-800">{{ team.team_name }}</div>
              <div class="col-span-3 text-gray-500 text-sm truncate">《{{ team.work_name || '待提交作品' }}》</div>
              <div class="col-span-2 flex justify-center text-center">
                <div class="flex items-center gap-2">
                  <div class="w-6 h-6 bg-purple-100 rounded-full flex items-center justify-center text-[10px] text-[#722ed1] font-black">{{ getLeader(team.team_members).charAt(0) }}</div>
                  <span class="text-sm text-gray-600">{{ getLeader(team.team_members) }}</span>
                </div>
              </div>
              <div class="col-span-2 text-center text-gray-600 text-sm">{{ team.teacher_name || '未指定' }}</div>
              <div class="col-span-1 text-center">
                <span class="px-3 py-1 bg-white ring-1 ring-purple-100 text-[#722ed1] rounded-full font-mono font-black shadow-sm">
                  {{ team.avg_score ? parseFloat(team.avg_score).toFixed(2) : '0.00' }}
                </span>
              </div>
              <div class="col-span-1 flex justify-center">
                <button @click="handleTeamJump(team)" class="w-10 h-10 rounded-full hover:bg-white hover:shadow-md flex items-center justify-center text-gray-400 hover:text-[#722ed1] transition-all">
                  <i class="fa fa-arrow-right text-lg"></i>
                </button>
              </div>
            </div>
            <div v-if="sortedTeamList.length === 0" class="py-20 text-center text-gray-300 italic">暂无参赛队伍数据</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCompetitionDetail } from '@/api/admin/competition'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const info = ref({})
const teamList = ref([])

// 状态管理：移除了弹窗相关的状态变量
const filterRange = reactive({ min: null, max: null })
const currentSort = ref('')

/** * 前端即时排序逻辑 */
const sortedTeamList = computed(() => {
  if (!teamList.value) return []
  let list = [...teamList.value]

  // 首先应用范围筛选
  if (filterRange.min !== null && filterRange.min !== '') {
    list = list.filter(item => (parseFloat(item.avg_score) || 0) >= parseFloat(filterRange.min))
  }
  if (filterRange.max !== null && filterRange.max !== '') {
    list = list.filter(item => (parseFloat(item.avg_score) || 0) <= parseFloat(filterRange.max))
  }

  // 然后应用排序
  if (currentSort.value === 'asc') {
    return list.sort((a, b) => (parseFloat(a.avg_score) || 0) - (parseFloat(b.avg_score) || 0))
  } else if (currentSort.value === 'desc') {
    return list.sort((a, b) => (parseFloat(b.avg_score) || 0) - (parseFloat(a.avg_score) || 0))
  }
  return list
})

const formatDate = (t) => t ? t.split(' ')[0] : 'TBD'
const parseMembers = (s) => { try { return typeof s === 'string' ? JSON.parse(s) : s } catch { return [] } }
const getLeader = (s) => {
  const m = parseMembers(s)
  return m.length > 0 ? m[0].name : '未知'
}

/** 1. 加载数据逻辑 */
const loadData = (params = {}) => {
  getCompetitionDetail(route.params.id, params).then(res => {
    info.value = res.competition || {}
    teamList.value = res.teams || []
  })
}

/** 2. 导出 Excel */
const handleExport = () => {
  if (confirm(`确认要导出《${info.value.competitionName}》的参赛名册吗？`)) {
    request({
      url: '/admin/competition/export',
      method: 'post',
      data: { competitionId: route.params.id, sortType: currentSort.value, minScore: filterRange.min, maxScore: filterRange.max },
      responseType: 'blob'
    }).then(res => {
      const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      const link = document.createElement('a')
      link.href = window.URL.createObjectURL(blob)
      link.download = `${info.value.competitionName}_参赛名册.xlsx`
      link.click()
    })
  }
}

/** 3. 排序与筛选动作 */
const toggleSort = () => {
  if (currentSort.value === 'desc') {
    currentSort.value = 'asc'
  } else {
    currentSort.value = 'desc'
  }
  // 重置分数筛选范围，显示全部队伍
  filterRange.min = null
  filterRange.max = null
}

const applyRangeFilter = () => {
  // 不需要调用loadData，因为筛选在前端计算属性中处理
}

/** 4. 修改点：执行页面跳转逻辑 */
const handleTeamJump = (team) => {
  // 官僚逻辑：直接拿着比赛ID和报名记录ID跳转至独立详情页
  router.push(`/admin/competition-team/${route.params.id}/${team.register_id}/index`)
}

onMounted(() => loadData())
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #e5e7eb; border-radius: 10px; }
* { -webkit-font-smoothing: antialiased; }
</style>