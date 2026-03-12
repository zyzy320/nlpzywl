<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6">
      <button @click="router.back()" class="flex items-center gap-2 px-4 py-2 bg-white hover:bg-gray-50 text-gray-600 rounded-full shadow-sm border border-gray-100 transition-all">
        <i class="fa fa-arrow-left text-blue-500"></i>
        <span class="text-sm font-semibold">返回列表</span>
      </button>
    </div>

    <div class="grid grid-cols-12 gap-8">
      <div class="col-span-12 lg:col-span-9 space-y-8">

        <div class="relative bg-white p-8 rounded-[3rem] shadow-xl border border-gray-50 overflow-hidden flex items-center gap-10">
          <div class="absolute inset-0 z-0">
            <img :src="info.bannerImage || 'https://placehold.co/1200x400?text=Background'" class="w-full h-full object-cover opacity-[0.12]" />
            <div class="absolute inset-0 bg-white/40"></div>
          </div>
          <div class="relative flex-shrink-0 z-10">
            <div class="w-44 h-44 rounded-3xl border-4 border-white shadow-2xl overflow-hidden p-1 bg-white">
              <img :src="info.bannerImage || 'https://placehold.co/400x400?text=Logo'" class="w-full h-full object-cover rounded-2xl" />
            </div>
          </div>
          <div class="relative flex-1 z-10">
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
            <div class="relative group">
              <button class="flex items-center gap-2 px-6 py-2.5 bg-white border border-blue-100 rounded-2xl text-sm font-bold text-blue-600 shadow-sm hover:shadow-md hover:bg-blue-50/50 hover:scale-105 active:scale-95 transition-all duration-300">
                <i class="fa fa-filter animate-pulse"></i>
                <span>筛选排序</span>
              </button>

              <div class="absolute right-0 mt-3 w-48 bg-white/95 backdrop-blur-md rounded-[1.5rem] shadow-2xl border border-gray-100 py-3 z-50 hidden group-hover:block animate-in fade-in slide-in-from-top-4 duration-300">
                <button @click="handleSort('desc')"
                        class="w-[90%] mx-auto mb-1 flex items-center gap-3 px-4 py-3 text-sm font-medium text-gray-700 rounded-xl hover:bg-blue-600 hover:text-white hover:scale-[1.03] transition-all duration-200">
                  <i class="fa fa-sort-amount-desc opacity-70"></i> 从高到低
                </button>

                <button @click="handleSort('asc')"
                        class="w-[90%] mx-auto mb-1 flex items-center gap-3 px-4 py-3 text-sm font-medium text-gray-700 rounded-xl hover:bg-blue-600 hover:text-white hover:scale-[1.03] transition-all duration-200">
                  <i class="fa fa-sort-amount-asc opacity-70"></i> 从低到高
                </button>

                <div class="h-px bg-gray-100 my-2 w-[80%] mx-auto"></div>

                <button @click="showRangeModal = true"
                        class="w-[90%] mx-auto flex items-center gap-3 px-4 py-3 text-sm font-bold text-blue-600 rounded-xl hover:bg-blue-50 hover:scale-[1.03] transition-all duration-200">
                  <i class="fa fa-sliders"></i> 自定义范围
                </button>
              </div>
            </div>

            <div class="text-sm font-bold text-blue-600 bg-blue-50 px-4 py-2 rounded-2xl ring-1 ring-blue-100">
              {{ teamList.length }} 活跃团队
            </div>
          </div>
        </div>

        <div class="bg-white rounded-[2.5rem] border border-gray-100 shadow-sm overflow-hidden">
          <div class="grid grid-cols-12 gap-4 px-8 py-5 bg-gray-50/50 border-b border-gray-100 text-[11px] font-black text-gray-400 uppercase tracking-widest">
            <div class="col-span-3">队伍名称</div>
            <div class="col-span-3">作品名称</div>
            <div class="col-span-2">负责人</div>
            <div class="col-span-2">指导老师</div>
            <div class="col-span-1 text-center">平均分</div>
            <div class="col-span-1 text-right">详情</div>
          </div>

          <div v-for="team in teamList" :key="team.register_id"
               class="grid grid-cols-12 gap-4 px-8 py-6 items-center border-b border-gray-50 hover:bg-blue-50/40 transition-all group">
            <div class="col-span-3 font-bold text-gray-800">{{ team.team_name }}</div>
            <div class="col-span-3 text-gray-500 text-sm truncate">《{{ team.work_name || '待提交作品' }}》</div>
            <div class="col-span-2 text-gray-600 text-sm">{{ getLeader(team.team_members) }}</div>
            <div class="col-span-2 text-gray-600 text-sm">{{ team.teacher_name || '未指定' }}</div>
            <div class="col-span-1 text-center">
              <span class="px-3 py-1 bg-white ring-1 ring-blue-100 text-blue-600 rounded-full font-mono font-black shadow-sm">
                {{ team.avg_score ? parseFloat(team.avg_score).toFixed(1) : '0.0' }}
              </span>
            </div>
            <div class="col-span-1 text-right">
              <button @click="fetchTeamDetail(team)" class="w-10 h-10 rounded-full hover:bg-white hover:shadow-md flex items-center justify-center text-gray-400 hover:text-blue-600 transition-all">
                <i class="fa fa-ellipsis-h text-lg"></i>
              </button>
            </div>
          </div>

          <div v-if="teamList.length === 0" class="py-20 text-center text-gray-300 italic">暂无参赛队伍数据</div>
        </div>
      </div>

      <div class="col-span-12 lg:col-span-3">
        <div class="bg-white p-8 rounded-[2.5rem] shadow-lg border border-gray-50 sticky top-6">
          <h3 class="text-lg font-bold text-gray-900 mb-6 flex items-center gap-2">
            <i class="fa fa-bullhorn text-blue-500"></i>
            赛事公告收纳
          </h3>
          <div class="max-h-[500px] overflow-y-auto pr-2 custom-scrollbar text-sm text-gray-500 leading-relaxed rich-content">
            <div v-html="info.announcement"></div>
            <div v-if="!info.announcement" class="italic text-gray-300 py-10 text-center">暂无内容</div>
          </div>
          <div class="mt-6 pt-6 border-t border-gray-50">
            <button class="w-full py-4 bg-gray-900 text-white rounded-[1.2rem] font-bold text-sm hover:bg-blue-600 transition-all shadow-lg active:scale-95">
              导出参赛名册 (CSV)
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showRangeModal" class="fixed inset-0 z-[110] flex items-center justify-center p-4">
      <div class="absolute inset-0 bg-gray-900/40 backdrop-blur-sm" @click="showRangeModal = false"></div>
      <div class="relative bg-white rounded-[2rem] p-8 w-80 shadow-2xl animate-in zoom-in duration-200">
        <h4 class="text-lg font-bold mb-6">设置分值筛选范围</h4>
        <div class="space-y-4">
          <div>
            <label class="text-xs text-gray-400 font-bold uppercase">最低平均分</label>
            <input v-model="filterRange.min" type="number" class="w-full mt-1 px-4 py-3 bg-gray-50 border-none rounded-xl focus:ring-2 focus:ring-blue-500" placeholder="0">
          </div>
          <div>
            <label class="text-xs text-gray-400 font-bold uppercase">最高平均分</label>
            <input v-model="filterRange.max" type="number" class="w-full mt-1 px-4 py-3 bg-gray-50 border-none rounded-xl focus:ring-2 focus:ring-blue-500" placeholder="100">
          </div>
          <button @click="applyRangeFilter" class="w-full py-4 bg-blue-600 text-white rounded-xl font-bold shadow-lg shadow-blue-100 hover:bg-blue-700 transition-all">应用筛选</button>
        </div>
      </div>
    </div>

    <div v-if="showDetailModal" class="fixed inset-0 z-[120] flex items-center justify-center p-4">
      <div class="absolute inset-0 bg-gray-900/60 backdrop-blur-md" @click="showDetailModal = false"></div>
      <div class="relative bg-white w-full max-w-4xl max-h-[92vh] rounded-[3rem] shadow-2xl overflow-hidden flex flex-col animate-in slide-in-from-bottom-4 duration-300">
        <button @click="showDetailModal = false" class="absolute top-8 left-8 w-12 h-12 bg-gray-50 hover:bg-red-50 hover:text-red-500 rounded-2xl flex items-center justify-center transition-all z-20">
          <i class="fa fa-times text-xl"></i>
        </button>

        <div class="p-12 overflow-y-auto custom-scrollbar">
          <div class="flex justify-between items-start mb-10 mt-6 border-b border-gray-50 pb-8">
            <div class="space-y-3">
              <h2 class="text-4xl font-black text-gray-900 tracking-tight">{{ currentTeam.team_name }}</h2>
              <div class="inline-flex items-center gap-2 px-4 py-1.5 bg-blue-50 text-blue-700 rounded-full text-sm font-bold">
                <i class="fa fa-trophy"></i> 综合评审得分：{{ currentTeam.avg_score || '0.0' }}
              </div>
            </div>
            <div class="text-right">
              <div class="text-sm text-gray-400 font-medium">指导老师：<span class="text-gray-900 font-black ml-1">{{ currentTeam.teacher_name || '无' }}</span></div>
              <div class="text-sm text-gray-400 mt-1 font-medium">负责人：<span class="text-gray-900 font-black ml-1">{{ getLeader(currentTeam.team_members) }}</span></div>
              <div class="text-xs text-gray-400 mt-3 max-w-[240px] leading-relaxed">队伍成员：{{ getMemberNames(currentTeam.team_members) }}</div>
            </div>
          </div>

          <div class="bg-blue-50/30 rounded-[2rem] p-8 border border-blue-100/50 mb-10">
            <div class="text-[10px] font-black text-blue-600 uppercase tracking-[0.2em] mb-3">Project Detail / 作品详情</div>
            <h3 class="text-xl font-bold text-gray-800 mb-4">《{{ currentTeam.work_name || '未提交作品' }}》</h3>
            <p class="text-gray-600 leading-relaxed text-sm">
              {{ currentTeam.work_description || '该团队暂未上传详细的作品描述信息。' }}
            </p>
          </div>

          <h4 class="text-lg font-black text-gray-900 mb-6 flex items-center gap-2">
            <i class="fa fa-comments text-blue-500"></i> 专家评审明细
          </h4>
          <div class="grid gap-4">
            <div v-for="score in teamScores" :key="score.score_id"
                 class="flex items-center gap-6 p-6 bg-white border border-gray-100 rounded-3xl hover:border-blue-200 transition-all shadow-sm">
              <div class="flex-shrink-0 w-20 text-center">
                <div class="text-[10px] text-gray-400 font-black uppercase mb-1">评审专家</div>
                <div class="font-bold text-gray-800">{{ score.reviewer_name }}</div>
              </div>
              <div class="flex-shrink-0 w-24 text-center border-x border-gray-100 px-4">
                <div class="text-[10px] text-gray-400 font-black uppercase mb-1">给分</div>
                <div class="text-2xl font-mono font-black text-blue-600">{{ score.score }}</div>
              </div>
              <div class="flex-grow pl-2">
                <div class="text-[10px] text-gray-400 font-black uppercase mb-1">专家评语</div>
                <div class="text-sm text-gray-600 italic font-medium">“ {{ score.comment || '无详细评价内容' }} ”</div>
              </div>
            </div>
          </div>

          <div class="mt-12 flex justify-end">
            <button class="px-10 py-4 bg-gray-900 text-white rounded-2xl font-bold flex items-center gap-3 hover:bg-blue-600 shadow-xl transition-all active:scale-95">
              <i class="fa fa-cloud-download"></i> 下载队伍报告 (PDF)
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCompetitionDetail } from '@/api/admin/competition'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const info = ref({})
const teamList = ref([])

// 状态管理
const showRangeModal = ref(false)
const showDetailModal = ref(false)
const filterRange = reactive({ min: null, max: null })
const currentTeam = ref({})
const teamScores = ref([])

// 工具函数
const parseMembers = (s) => { try { return typeof s === 'string' ? JSON.parse(s) : s } catch { return [] } }
const formatDate = (t) => t ? t.split(' ')[0] : 'TBD'
const getLeader = (s) => {
  const m = parseMembers(s)
  return m.length > 0 ? m[0].name : '未知'
}
const getMemberNames = (s) => {
  const m = parseMembers(s)
  return m.map(item => item.name).join('、') || '暂无成员信息'
}

/** 1. 获取基础列表数据 */
const loadData = (params = {}) => {
  getCompetitionDetail(route.params.id, params).then(res => {
    info.value = res.competition || {}
    teamList.value = res.teams || []
  })
}

/** 2. 处理排序 */
const handleSort = (sortType) => {
  loadData({ sortType })
}

/** 3. 处理范围筛选 */
const applyRangeFilter = () => {
  loadData({
    minScore: filterRange.min,
    maxScore: filterRange.max
  })
  showRangeModal.value = false
}

/** 4. 获取详情并弹窗 */
const fetchTeamDetail = async (team) => {
  currentTeam.value = team
  try {
    const res = await request.get(`/admin/competition/team-scores/${team.register_id}`)
    teamScores.value = res.data
    showDetailModal.value = true
  } catch (error) {
    console.error('获取评审明细失败', error)
    teamScores.value = [
      { reviewer_name: '系统评分', score: team.avg_score || 0, comment: '暂无专家详细评语' }
    ]
    showDetailModal.value = true
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #e5e7eb; border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }

.rich-content :deep(p) { margin-bottom: 0.8rem; }
.rich-content :deep(img) { max-width: 100%; border-radius: 1rem; margin: 1rem 0; }

.animate-in { animation: fadeIn 0.3s ease-out; }
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>