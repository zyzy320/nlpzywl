<template>
  <div class="candidate-skill-graph-page">
    <CandidateNavbar />
    <SkillGraph :readonly="true" />
  </div>
</template>

<script setup>
import CandidateNavbar from "@/components/CandidateNavbar.vue";
import SkillGraph from "@/views/sys-admin/skill-graph.vue";
</script>

<style scoped>
.candidate-skill-graph-page {
  min-height: 100vh;
  background: #f4f8fb;
}

.candidate-skill-graph-page :deep(.admin-page-container) {
  padding: 28px;
}

@media (max-width: 720px) {
  .candidate-skill-graph-page :deep(.admin-page-container) {
    padding: 12px;
  }
}
</style>
