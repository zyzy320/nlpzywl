<template>
  <div class="page-header">
    <div class="page-header__bg">
      <div class="page-header__glow page-header__glow--1"></div>
      <div class="page-header__glow page-header__glow--2"></div>
    </div>
    <div class="page-header__content">
      <div class="page-header__left">
        <div v-if="showEyebrow" class="page-header__eyebrow">
          <span class="page-header__dot"></span>
          <span>企业管理控制台</span>
        </div>
        <h1 class="page-header__title">{{ title }}</h1>
        <p v-if="subtitle" class="page-header__subtitle">{{ subtitle }}</p>
        <slot name="subtitle-extra"></slot>
      </div>
      <div class="page-header__actions">
        <template v-if="progress >= 0">
          <div class="page-header__progress">
            <svg class="progress-ring" viewBox="0 0 200 110" aria-hidden="true">
              <defs>
                <linearGradient id="progressGradient" x1="0%" y1="0%" x2="100%" y2="0%">
                  <stop offset="0%" stop-color="#a7f3d0" stop-opacity="0.6" />
                  <stop offset="50%" stop-color="#22d3ee" stop-opacity="0.9" />
                  <stop offset="100%" stop-color="#ffffff" />
                </linearGradient>
              </defs>
              <path
                class="progress-ring__bg"
                d="M 25 100 A 75 75 0 0 1 175 100"
                fill="none"
                stroke="rgba(255,255,255,0.18)"
                stroke-width="16"
                stroke-linecap="round"
              />
              <path
                class="progress-ring__bar"
                d="M 25 100 A 75 75 0 0 1 175 100"
                fill="none"
                stroke="url(#progressGradient)"
                stroke-width="16"
                stroke-linecap="round"
                :stroke-dasharray="progressDashArray"
                stroke-dashoffset="0"
                transform="rotate(0, 100, 100)"
              />
            </svg>
            <div class="progress-ring__info">
              <span class="progress-ring__value">{{ progress }}%</span>
              <span class="progress-ring__label">配置完整度</span>
            </div>
          </div>
        </template>
        <slot name="actions"></slot>
        <el-button
          v-if="showRefresh"
          class="page-header__btn"
          :icon="Refresh"
          circle
          @click="$emit('refresh')"
        />
        <el-button
          v-if="showBack"
          class="page-header__btn page-header__btn--text"
          :icon="Back"
          @click="goBack"
          >返回</el-button
        >
      </div>
    </div>
    <slot v-if="$slots.stats" name="stats"></slot>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { Refresh, Back } from "@element-plus/icons-vue";
import { useRouter } from "vue-router";

const HALF_RING_LENGTH = 235.62;

const props = defineProps({
  title: { type: String, default: "" },
  subtitle: { type: String, default: "" },
  showEyebrow: { type: Boolean, default: true },
  showRefresh: { type: Boolean, default: true },
  showBack: { type: Boolean, default: false },
  progress: { type: Number, default: -1 },
});

const progressDashArray = computed(() => {
  const p = Math.max(0, Math.min(100, props.progress));
  const filled = (HALF_RING_LENGTH * p) / 100;
  return `${filled} ${HALF_RING_LENGTH - filled}`;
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

<style scoped lang="scss">
.page-header {
  position: relative;
  overflow: hidden;
  margin-bottom: 6px;
  border-radius: 20px;
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 40%, #0f766e 100%);
  border: 1px solid rgba(34, 184, 199, 0.3);
  box-shadow:
    0 20px 50px rgba(14, 130, 151, 0.22),
    0 8px 20px rgba(14, 130, 151, 0.12);
}

.page-header__bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.page-header__glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}

.page-header__glow--1 {
  top: -100px;
  right: -80px;
  width: 360px;
  height: 360px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 65%);
}

.page-header__glow--2 {
  bottom: -120px;
  left: 10%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, #14b8a6 0%, transparent 65%);
}

.page-header__content {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
  padding: 36px 36px 32px;
}

.page-header__left {
  flex: 1;
  min-width: 280px;
}

.page-header__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  margin-bottom: 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(10px);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.05em;
  color: #ffffff;
}

.page-header__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffffff 0%, #a7f3d0 100%);
  box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.2);
  animation: pulse-glow 2s ease-in-out infinite;
}

@keyframes pulse-glow {
  0%,
  100% {
    box-shadow: 0 0 0 4px rgba(255, 255, 255, 0.2);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(255, 255, 255, 0.35);
  }
}

.page-header__title {
  margin: 0;
  font-size: 32px;
  font-weight: 800;
  line-height: 1.2;
  letter-spacing: -0.01em;
  color: #ffffff;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.page-header__subtitle {
  margin: 12px 0 0;
  font-size: 14px;
  line-height: 1.75;
  color: rgba(255, 255, 255, 0.85);
  max-width: 640px;
}

.page-header__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 6px;
}

.page-header__btn {
  border-radius: 999px !important;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1) !important;
  color: #ffffff !important;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.18) 0%,
    rgba(255, 255, 255, 0.08) 100%
  ) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.12);
  font-weight: 600 !important;
  min-height: 40px;
}

.page-header__btn:hover {
  transform: translateY(-2px);
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.3) 0%,
    rgba(255, 255, 255, 0.18) 100%
  ) !important;
  border-color: rgba(255, 255, 255, 0.45) !important;
  box-shadow: 0 14px 30px rgba(0, 0, 0, 0.22);
}

.page-header__btn--text {
  border-radius: 999px !important;
  padding: 0 22px !important;
  font-weight: 700 !important;
  min-height: 40px;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.96) 0%,
    rgba(240, 253, 250, 0.92) 100%
  ) !important;
  color: var(--mgmt-primary-5, #0f766e) !important;
  border: 1px solid rgba(255, 255, 255, 0.6) !important;
  box-shadow: 0 8px 22px rgba(0, 0, 0, 0.18);
}

.page-header__btn--text:hover {
  background: linear-gradient(135deg, #ffffff 0%, #ecfeff 100%) !important;
  transform: translateY(-2px);
  box-shadow: 0 16px 36px rgba(0, 0, 0, 0.22);
}

.page-header__progress {
  position: relative;
  width: 180px;
  min-height: 110px;
  margin-right: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.progress-ring {
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 180px;
  height: 110px;
  filter: drop-shadow(0 6px 14px rgba(0, 0, 0, 0.14));
}

.progress-ring__bar {
  transition: stroke-dasharray 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.progress-ring__info {
  position: relative;
  z-index: 1;
  margin-top: 38px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  line-height: 1;
}

.progress-ring__value {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: #ffffff;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.12);
}

.progress-ring__label {
  font-size: 11px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.85);
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(8px);
}

.page-header > :deep(.page-header__stats) {
  position: relative;
  z-index: 1;
  margin: 0 20px 20px;
  padding: 30px 36px;
  border-radius: 18px;
  background: linear-gradient(180deg, #ffffff 0%, #fafdff 100%);
  border: 1px solid rgba(14, 130, 151, 0.10);
  box-shadow:
    0 18px 40px rgba(14, 130, 151, 0.12),
    0 6px 14px rgba(14, 130, 151, 0.06);
}

@media (max-width: 760px) {
  .page-header__content {
    padding: 28px 22px 24px;
  }

  .page-header__title {
    font-size: 24px;
  }

  .page-header > :deep(.page-header__stats) {
    margin: 0 14px 14px;
    padding: 22px 18px;
    border-radius: 14px;
  }

  .page-header__progress {
    width: 150px;
    min-height: 95px;
  }

  .progress-ring {
    width: 150px;
    height: 92px;
  }

  .progress-ring__value {
    font-size: 22px;
  }
}
</style>
