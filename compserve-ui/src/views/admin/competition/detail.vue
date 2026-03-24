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
        <button @click="router.back()" class="flex items-center gap-2 px-4 py-2 bg-white hover:bg-gray-50 text-gray-600 rounded-full shadow-sm border border-gray-100 transition-all">
          <i class="fa fa-arrow-left text-blue-500"></i>
          <span class="text-sm font-semibold">返回列表</span>
        </button>
      </div>

      <div class="grid grid-cols-12 gap-8">
        <div class="col-span-12 lg:col-span-9 space-y-8">

          <div class="relative bg-white p-8 rounded-[3rem] shadow-xl border border-gray-100 overflow-hidden flex items-center gap-10">
            <div class="absolute inset-0 z-0">
              <img :src="info.bannerImage || 'https://placehold.co/1200x400?text=Background'" class="w-full h-full object-cover opacity-[0.12]" />
              <div class="absolute inset-0 bg-white/40"></div>
            </div>
            <div class="relative flex-shrink-0 z-10">
              <div class="w-44 h-44 rounded-3xl border-4 border-white shadow-2xl overflow-hidden p-1 bg-white">
                <img :src="info.bannerImage || 'https://placehold.co/400x400?text=Logo'" class="w-full h-full object-cover rounded-2xl" />
              </div>
            </div>
            <div class="relative flex-1 z-10 text-left">
              <span class="text-blue-600 font-black text-xs uppercase tracking-widest mb-2 block">NATIONAL COMPETITION PLATFORM</span>
              <h1 class="text-5xl font-black text-gray-900 mb-4 tracking-tight drop-shadow-sm">{{ info.competitionName }}</h1>
              <div class="flex items-center gap-6 text-gray-500 text-sm">
                <span class="flex items-center gap-2">
                  <i class="fa fa-calendar-check-o text-blue-400"></i>
                  {{ formatDate(info.registerStartTime) }} — {{ formatDate(info.registerEndTime) }}
                </span>
                <span class="text-gray-200">|</span>
                <span class="flex items-center gap-2 font-bold text-blue-600 bg-blue-50/90 backdrop-blur-sm px-3 py-1 rounded-lg text-xs ring-1 ring-blue-100">
                  <i class="fa fa-flash"></i> 正在报名中
                </span>
              </div>
            </div>
          </div>

          <div class="flex items-center justify-between">
            <h3 class="text-2xl font-black text-gray-900 flex items-center gap-3">
              <div class="w-2 h-8 bg-blue-600 rounded-full"></div>
              已报名队伍展示
            </h3>

            <div class="flex items-center gap-4">
              <div class="relative">
                <button
                    @click="isDropdownOpen = !isDropdownOpen"
                    class="flex items-center gap-3 px-6 py-2.5 bg-blue-600 rounded-2xl text-sm font-bold text-white shadow-lg shadow-blue-100 hover:bg-blue-700 hover:scale-105 active:scale-95 transition-all duration-300"
                >
                  <i class="fa fa-filter" :class="{'animate-spin': isDropdownOpen}"></i>
                  <span>筛选排序</span>
                  <i class="fa fa-angle-down transition-transform duration-300" :class="{'rotate-180': isDropdownOpen}"></i>
                </button>

                <transition name="dropdown">
                  <div v-if="isDropdownOpen" class="absolute right-0 mt-3 w-52 bg-white/95 backdrop-blur-xl rounded-[2rem] shadow-2xl border border-gray-100 py-4 z-50 animate-in fade-in slide-in-from-top-2 duration-300">
                    <button @click="handleSortAction('desc')"
                            class="w-[88%] mx-auto mb-1 flex items-center gap-3 px-5 py-3.5 text-sm font-bold text-gray-700 rounded-2xl hover:bg-blue-600 hover:text-white hover:pl-7 transition-all duration-300">
                      <i class="fa fa-sort-amount-desc opacity-70"></i> 从高到低
                    </button>
                    <button @click="handleSortAction('asc')"
                            class="w-[88%] mx-auto mb-1 flex items-center gap-3 px-5 py-3.5 text-sm font-bold text-gray-700 rounded-2xl hover:bg-blue-600 hover:text-white hover:pl-7 transition-all duration-300">
                      <i class="fa fa-sort-amount-asc opacity-70"></i> 从低到高
                    </button>
                    <div class="h-px bg-gray-100 my-2 w-[70%] mx-auto"></div>
                    <button @click="openRangeModal"
                            class="w-[88%] mx-auto flex items-center gap-3 px-5 py-3.5 text-sm font-black text-blue-600 rounded-2xl hover:bg-blue-50 hover:pl-7 transition-all duration-300">
                      <i class="fa fa-sliders"></i> 自定义范围
                    </button>
                  </div>
                </transition>
              </div>
              <div class="text-sm font-bold text-blue-600 bg-blue-50 px-4 py-2 rounded-2xl ring-1 ring-blue-100">
                {{ sortedTeamList.length }} 活跃团队
              </div>
            </div>
          </div>

          <div class="bg-white rounded-[2.5rem] border border-gray-100 shadow-sm overflow-hidden text-left">
            <div class="grid grid-cols-12 gap-4 px-8 py-5 bg-gray-50/50 border-b border-gray-100 text-[11px] font-black text-gray-400 uppercase tracking-widest text-left">
              <div class="col-span-3">队伍名称</div>
              <div class="col-span-3">作品名称</div>
              <div class="col-span-2 text-center">负责人</div>
              <div class="col-span-2 text-center">指导老师</div>
              <div class="col-span-1 text-center">平均分</div>
              <div class="col-span-1 text-right">详情</div>
            </div>

            <div v-for="team in sortedTeamList" :key="team.register_id"
                 class="grid grid-cols-12 gap-4 px-8 py-6 items-center border-b border-gray-50 hover:bg-blue-50/40 transition-all group">
              <div class="col-span-3 font-bold text-gray-800">{{ team.team_name }}</div>
              <div class="col-span-3 text-gray-500 text-sm truncate">《{{ team.work_name || '待提交作品' }}》</div>
              <div class="col-span-2 flex justify-center text-center">
                <div class="flex items-center gap-2">
                  <div class="w-6 h-6 bg-blue-100 rounded-full flex items-center justify-center text-[10px] text-blue-600 font-black">{{ getLeader(team.team_members).charAt(0) }}</div>
                  <span class="text-sm text-gray-600">{{ getLeader(team.team_members) }}</span>
                </div>
              </div>
              <div class="col-span-2 text-center text-gray-600 text-sm">{{ team.teacher_name || '未指定' }}</div>
              <div class="col-span-1 text-center">
                <span class="px-3 py-1 bg-white ring-1 ring-blue-100 text-blue-600 rounded-full font-mono font-black shadow-sm">
                  {{ team.avg_score ? parseFloat(team.avg_score).toFixed(2) : '0.00' }}
                </span>
              </div>
              <div class="col-span-1 text-right">
                <button @click="fetchTeamDetail(team)" class="w-10 h-10 rounded-full hover:bg-white hover:shadow-md flex items-center justify-center text-gray-400 hover:text-blue-600 transition-all">
                  <i class="fa fa-ellipsis-h text-lg"></i>
                </button>
              </div>
            </div>
            <div v-if="sortedTeamList.length === 0" class="py-20 text-center text-gray-300 italic">暂无参赛队伍数据</div>
          </div>
        </div>

        <div class="col-span-12 lg:col-span-3">
          <div class="bg-white p-8 rounded-[2.5rem] shadow-lg border border-gray-100 sticky top-24 text-left">
            <h3 class="text-lg font-bold text-gray-900 mb-6 flex items-center gap-2">
              <i class="fa fa-bullhorn text-blue-500"></i>
              赛事公告收纳
            </h3>
            <div class="max-h-[500px] overflow-y-auto pr-2 custom-scrollbar text-sm text-gray-500 leading-relaxed rich-content" v-html="info.announcement || '暂无内容'"></div>
            <div class="mt-6 pt-6 border-t border-gray-50">
              <button @click="handleExport" class="w-full py-4 bg-gray-900 text-white rounded-[1.2rem] font-bold text-sm hover:bg-[#722ed1] transition-all shadow-lg active:scale-95">
                下载参赛名册备份
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <transition name="zoom">
      <div v-if="showDetailModal" class="fixed inset-0 z-[200] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-gray-900/60 backdrop-blur-md" @click="showDetailModal = false"></div>
        <div class="relative bg-white w-full max-w-5xl rounded-[3rem] shadow-2xl overflow-hidden flex flex-col md:flex-row max-h-[90vh] animate-in zoom-in duration-300 text-left">
          <div class="w-full md:w-64 bg-gray-900 p-8 flex flex-col justify-between text-white relative overflow-hidden shrink-0 text-left">
            <div class="absolute top-[-50px] left-[-50px] w-64 h-64 bg-blue-600/20 rounded-full blur-3xl"></div>
            <div class="relative z-10 space-y-8">
              <div class="space-y-2">
                <span class="text-[10px] font-black text-gray-500 uppercase tracking-[0.3em]">队伍名称</span>
                <h3 class="text-xl font-black leading-tight">{{ currentTeam.team_name }}</h3>
              </div>
              <div class="space-y-4">
                <div class="p-4 bg-white/5 rounded-2xl border border-white/10 backdrop-blur-sm">
                  <span class="text-[10px] font-black text-gray-500 uppercase block mb-1">指导老师</span>
                  <p class="text-sm font-bold text-blue-400">{{ currentTeam.teacher_name || '暂无指导老师' }}</p>
                </div>
                <div class="p-4 bg-white/5 rounded-2xl border border-white/10 backdrop-blur-sm">
                  <span class="text-[10px] font-black text-gray-500 uppercase block mb-1">负责人</span>
                  <p class="text-sm font-bold text-green-400">{{ getLeader(currentTeam.team_members) }}</p>
                </div>
              </div>
              <div class="space-y-4 text-left">
                <span class="text-[10px] font-black text-gray-500 uppercase tracking-widest text-left">成员</span>
                <div class="flex flex-wrap gap-2 text-left">
                  <div v-for="(m, i) in parseMembers(currentTeam.team_members)" :key="i" class="px-3 py-1.5 bg-white/10 rounded-full text-[10px] font-bold border border-white/5">
                    {{ m.name || m }}
                  </div>
                </div>
              </div>
            </div>
            <button @click="showDetailModal = false" class="mt-8 w-full py-4 bg-white text-gray-900 rounded-2xl font-black text-xs hover:bg-blue-500 hover:text-white transition-all shadow-xl active:scale-95">关闭窗口</button>
          </div>

          <div class="flex-1 bg-white flex flex-col overflow-hidden text-left">
            <div class="p-10 pb-6 border-b border-gray-50 flex justify-between items-start">
              <div class="flex-1 text-left">
                <span class="text-[10px] font-black text-blue-600 uppercase mb-2 block text-left">作品名称</span>
                <h2 class="text-3xl font-black text-gray-900 tracking-tighter text-left">《{{ currentTeam.work_name || '该作品尚未命名' }}》</h2>
              </div>
            </div>
            <div class="flex-1 overflow-y-auto p-10 space-y-12 custom-scrollbar text-left">
              <section class="space-y-4 text-left">
                <h4 class="text-xs font-black text-gray-300 uppercase tracking-[0.2em] flex items-center gap-3">
                  <div class="w-1.5 h-1.5 bg-blue-600 rounded-full"></div> 作品简介
                </h4>
                <div class="bg-blue-50/30 p-8 rounded-[2rem] border border-blue-50 text-left">
                  <p class="text-gray-600 leading-relaxed font-medium text-left">{{ currentTeam.work_description || '该团队暂未上传详细的作品说明文档。' }}</p>
                </div>
              </section>

              <section class="space-y-6 text-left">
                <h4 class="text-xs font-black text-gray-300 uppercase tracking-[0.2em] flex items-center gap-3">
                  <div class="w-1.5 h-1.5 bg-yellow-500 rounded-full"></div> 教师评分
                </h4>
                <div class="rounded-xl border border-gray-100 overflow-hidden shadow-sm">
                  <div class="flex bg-gray-50 border-b border-gray-100 text-center font-bold text-gray-400 text-sm">
                    <div class="w-[25%] px-6 py-4">教师名称</div>
                    <div class="w-[25%] px-6 py-4">教师评分</div>
                    <div class="w-[50%] px-6 py-4">评语</div>
                  </div>
                  <div class="divide-y divide-gray-50 bg-white">
                    <div v-for="(s, i) in teamScores" :key="i" class="flex items-center hover:bg-gray-50/50 transition-colors text-center">
                      <div class="w-[25%] px-6 py-5 font-bold text-gray-800">{{ s.reviewer_name }}</div>
                      <div class="w-[25%] px-6 py-5">
                        <span class="px-3 py-1 bg-yellow-100/60 text-yellow-700 rounded-md font-black">{{ s.score }} 分</span>
                      </div>
                      <div class="w-[50%] px-6 py-5 text-sm text-gray-500 italic text-left">"{{ s.comment || '无' }}"</div>
                    </div>
                    <div v-if="teamScores.length === 0" class="py-16 text-center text-gray-300 italic text-sm">暂无老师评分记录</div>
                  </div>
                </div>
              </section>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <div v-if="showRangeModal" class="fixed inset-0 z-[110] flex items-center justify-center p-4">
      <div class="absolute inset-0 bg-gray-900/40 backdrop-blur-sm" @click="showRangeModal = false"></div>
      <div class="relative bg-white rounded-[2rem] p-8 w-80 shadow-2xl text-left animate-in zoom-in duration-200">
        <h4 class="text-lg font-bold mb-6">分数筛选范围</h4>
        <div class="space-y-4">
          <input v-model="filterRange.min" type="number" class="w-full px-4 py-3 bg-gray-50 border-none rounded-xl" placeholder="最低分">
          <input v-model="filterRange.max" type="number" class="w-full px-4 py-3 bg-gray-50 border-none rounded-xl" placeholder="最高分">
          <button @click="applyRangeFilter" class="w-full py-4 bg-blue-600 text-white rounded-xl font-bold shadow-lg shadow-blue-100 active:scale-95">确认应用</button>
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

// 状态管理
const isDropdownOpen = ref(false)
const showRangeModal = ref(false)
const showDetailModal = ref(false)
const filterRange = reactive({ min: null, max: null })
const currentTeam = ref({})
const teamScores = ref([])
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

/** 1. 加载数据逻辑：必须显式地从 reactive 的 filterRange 中抓取最新值 */
const loadData = (params = {}) => {
  // 只传递必要的参数，排序和筛选在前端处理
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
const handleSortAction = (sortType) => {
  currentSort.value = sortType
  // 重置分数筛选范围，显示全部队伍
  filterRange.min = null
  filterRange.max = null
  isDropdownOpen.value = false
}

const openRangeModal = () => {
  showRangeModal.value = true
  isDropdownOpen.value = false
}

const applyRangeFilter = () => {
  // 不需要调用loadData，因为筛选在前端处理
  showRangeModal.value = false
}

/** 4. 获取队伍详情及评分明细并弹窗 */
const fetchTeamDetail = async (team) => {
  currentTeam.value = team
  try {
    const res = await request.get(`/admin/competition/team-scores/${team.register_id}`)
    teamScores.value = res.data || []
  } catch (error) {
    teamScores.value = [{ reviewer_name: '综合评分', score: team.avg_score || 0, comment: '暂无明细。' }]
  }
  showDetailModal.value = true
}

onMounted(() => loadData())
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #e5e7eb; border-radius: 10px; }
.dropdown-enter-active, .dropdown-leave-active { transition: all 0.2s ease-out; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(-10px); }
.rotate-180 { transform: rotate(180deg); }
.zoom-enter-active, .zoom-leave-active { transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1); }
.zoom-enter-from, .zoom-leave-to { opacity: 0; transform: scale(0.95) translateY(20px); }
* { -webkit-font-smoothing: antialiased; }
</style>