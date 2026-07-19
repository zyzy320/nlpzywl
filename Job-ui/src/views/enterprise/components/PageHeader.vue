<template>
  <!-- 页面标题栏：左侧标题/副标题，右侧刷新与返回按钮 -->
  <div class="page-header">
    <div class="page-header__left">
      <h1>{{ title }}</h1>
      <p v-if="subtitle">{{ subtitle }}</p>
    </div>
    <div class="page-header__actions">
      <slot name="actions"></slot>
      <el-button v-if="showRefresh" :icon="Refresh" circle @click="$emit('refresh')" />
      <el-button v-if="showBack" :icon="Back" @click="goBack">返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { Refresh, Back } from "@element-plus/icons-vue";
import { useRouter } from "vue-router";

const props = defineProps({
  title: { type: String, default: "" },
  subtitle: { type: String, default: "" },
  showRefresh: { type: Boolean, default: true },
  showBack: { type: Boolean, default: false },
});

defineEmits(["refresh"]);

const router = useRouter();
const goBack = () => {
  if (window.history.length > 1) {
    router.back();
  } else {
    router.push("/enterprise");
  }
};
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.page-header__left h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  color: #1f2d3d;
}

.page-header__left p {
  margin: 6px 0 0;
  font-size: 13px;
  color: #64748b;
}

.page-header__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>
