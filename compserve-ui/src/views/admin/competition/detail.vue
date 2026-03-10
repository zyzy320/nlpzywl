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
            <img
                :src="info.bannerImage || 'https://placehold.co/1200x400?text=Background'"
                class="w-full h-full object-cover opacity-[0.12]"
            />
            <div class="absolute inset-0 bg-white/40"></div>
          </div>

          <div class="relative flex-shrink-0 z-10">
            <div class="w-44 h-44 rounded-3xl border-4 border-white shadow-2xl overflow-hidden p-1 bg-white">
              <img :src="info.bannerImage || 'https://placehold.co/400x400?text=Logo'" class="w-full h-full object-cover rounded-2xl" />
            </div>
          </div>

          <div class="relative flex-1 z-10">
            <span class="text-blue-600 font-black text-xs uppercase tracking-widest mb-2 block">National Competition Platform</span>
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

        <div>
          <h3 class="text-2xl font-black text-gray-900 mb-6 flex items-center justify-between">
            <div class="flex items-center gap-3">
              <div class="w-2 h-8 bg-blue-600 rounded-full"></div>
              已报名队伍展示
            </div>
            <div class="text-sm font-bold text-blue-600 bg-blue-50 px-4 py-2 rounded-2xl ring-1 ring-blue-100">
              {{ teamList.length }} 活跃团队
            </div>
          </h3>

          <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6">
            <div v-for="team in teamList" :key="team.teamId" class="bg-white p-6 rounded-[2.5rem] border border-gray-100 shadow-sm hover:shadow-2xl hover:-translate-y-2 transition-all duration-500 group">
              <div class="flex justify-between items-start mb-4">
                <div class="w-12 h-12 bg-blue-50 rounded-2xl flex items-center justify-center text-blue-600 font-bold text-xl group-hover:bg-blue-600 group-hover:text-white transition-colors">
                  {{ team.team_name.charAt(0) }}
                </div>
                <div class="text-[10px] font-mono text-gray-300 uppercase tracking-tighter">{{ formatDate(team.create_time) }}</div>
              </div>
              <h4 class="font-black text-gray-800 text-lg mb-3">{{ team.team_name }}</h4>
              <div class="flex flex-wrap gap-2">
                <span v-for="(m, i) in parseMembers(team.team_members)" :key="i" class="px-3 py-1 bg-gray-50 rounded-lg text-[11px] text-gray-600 flex items-center gap-1.5 border border-transparent group-hover:border-blue-50">
                  <i class="fa fa-user text-blue-300 text-[10px]"></i> {{ m.name || m }}
                </span>
              </div>
            </div>
          </div>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCompetitionDetail } from '@/api/admin/competition'

const route = useRoute()
const router = useRouter()
const info = ref({})
const teamList = ref([])

const parseMembers = (s) => { try { return typeof s === 'string' ? JSON.parse(s) : s } catch { return [] } }
const formatDate = (t) => t ? t.split(' ')[0] : 'TBD'

onMounted(() => {
  getCompetitionDetail(route.params.id).then(res => {
    info.value = res.competition || {}
    teamList.value = res.teams || []
  })
})
</script>

<style scoped>
/* 滚动条美化 */
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #f1f1f1; border-radius: 10px; }
.rich-content :deep(p) { margin-bottom: 0.8rem; }
.rich-content :deep(img) { max-width: 100%; border-radius: 1rem; margin: 1rem 0; }
</style>