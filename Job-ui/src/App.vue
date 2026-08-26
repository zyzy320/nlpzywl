<template>
  <router-view />
  <CandidateAiAssistant v-if="showCandidateAssistant" />
</template>

<script setup>
import { computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import useSettingsStore from '@/store/modules/settings'
import { handleThemeStyle } from '@/utils/theme'
import CandidateAiAssistant from '@/components/CandidateAiAssistant.vue'

const route = useRoute()
const candidatePrefixes = [
  '/candidate', '/student', '/jobs', '/job-guide', '/job-matching',
  '/team-matching', '/ability-profile', '/ai-assistant', '/candidate-center'
]
const showCandidateAssistant = computed(() =>
  !route.path.startsWith('/candidate/agents/career-planner') &&
  candidatePrefixes.some((prefix) => route.path === prefix || route.path.startsWith(`${prefix}/`))
)

onMounted(() => {
  nextTick(() => {
    // 初始化主题样式
    handleThemeStyle(useSettingsStore().theme)
  })
})
</script>
