<template>
  <div class="candidate-agent-page"><CandidateNavbar /><AgentPlaza mode="candidate" /></div>
</template>

<script setup>
import CandidateNavbar from "@/components/CandidateNavbar.vue";
import AgentPlaza from "@/views/agents/components/AgentPlaza.vue";
</script>

<style scoped>
.candidate-agent-page { min-height: 100vh; background: #f3f7f8; }
</style>
