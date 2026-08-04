<template>
  <div
    class="job-card"
    :class="[
      `job-card--${job.status}`,
      changed ? `job-card--changed-${changed}` : '',
      { 'job-card--focus': focus, 'job-card--changed': changed },
    ]"
  >
    <!-- 顶部彩色状态条 -->
    <div class="job-card__bar"></div>

    <div class="job-card__body">
      <!-- 定位提示（从优化/采用页跳转来时显示） -->
      <div v-if="focus && focusHint" class="job-card__hint">
        <el-icon><Position /></el-icon>
        <span>{{ focusHint }}</span>
      </div>

      <!-- 首行：岗位名称 + 状态标签 -->
      <div class="job-card__header">
        <router-link :to="`/enterprise/jobs/${job.id}`" class="job-card__name">
          {{ job.name }}
        </router-link>
        <span class="job-card__status" :class="`status--${job.status}`">
          {{ statusText }}
        </span>
      </div>

      <!-- 来源标识（非手动创建时显示） -->
      <div
        v-if="job.sourceType && job.sourceType !== 'manual'"
        class="job-card__source"
      >
        <el-icon><component :is="sourceIcon" /></el-icon>
        <span>{{ sourceText }}</span>
      </div>

      <!-- 关键信息行：薪资 · 城市 · 部门 · 职级 -->
      <div class="job-card__info">
        <span class="info-salary">{{ job.salary }}</span>
        <span class="info-sep"></span>
        <span class="info-item">{{ job.city }}</span>
        <span class="info-sep"></span>
        <span class="info-item">{{ job.department }}</span>
        <span class="info-sep"></span>
        <span class="info-item">{{ job.level }}</span>
      </div>

      <!-- 核心数据：应聘人数 + 平均匹配度（含进度条） -->
      <div v-if="job.status !== 'draft'" class="job-card__stats">
        <div class="stat-block">
          <span class="stat-num">{{ job.applicants }}</span>
          <span class="stat-label">应聘人数</span>
        </div>
        <div class="stat-sep"></div>
        <div class="stat-block stat-block--match">
          <div class="stat-match-row">
            <span class="stat-num">{{ job.avgMatch }}<i>%</i></span>
            <span class="stat-label">平均匹配</span>
          </div>
          <div class="stat-bar">
            <i :style="{ width: `${job.avgMatch}%` }" :class="`bar--${job.status}`"></i>
          </div>
        </div>
      </div>
      <div v-else class="job-card__draft">
        草稿未发布 · 更新于 {{ job.updatedAt }}
      </div>

      <!-- 折叠式技能标签 -->
      <div v-if="job.skills && job.skills.length" class="job-card__skills">
        <span v-for="s in displaySkills" :key="s" class="skill-tag">{{ s }}</span>
        <button
          v-if="hiddenCount > 0"
          class="skill-toggle"
          @click="expanded = !expanded"
        >
          {{ expanded ? '收起' : `+${hiddenCount}` }}
        </button>
      </div>

      <!-- 底部图标式操作按钮 -->
      <div class="job-card__actions">
        <button class="act-btn" @click.stop="$emit('detail', job)">
          <el-icon><View /></el-icon><span>详情</span>
        </button>
        <button class="act-btn act-btn--accent" @click.stop="$emit('optimize', job)">
          <el-icon><MagicStick /></el-icon><span>优化</span>
        </button>
        <button
          v-if="job.status === 'draft' || job.status === 'paused' || job.status === 'closed'"
          class="act-btn act-btn--success"
          @click.stop="$emit('publish', job)"
        >
          <el-icon><Promotion /></el-icon><span>{{ job.status === 'closed' ? '重新发布' : '发布' }}</span>
        </button>
        <button
          v-if="job.status === 'recruiting'"
          class="act-btn act-btn--warning"
          @click.stop="$emit('pause', job)"
        >
          <el-icon><VideoPause /></el-icon><span>暂停</span>
        </button>
        <button
          v-if="job.status === 'recruiting' || job.status === 'paused'"
          class="act-btn act-btn--info"
          @click.stop="$emit('close', job)"
        >
          <el-icon><CircleClose /></el-icon><span>关闭</span>
        </button>
        <button
          v-if="job.status !== 'draft'"
          class="act-btn act-btn--primary"
          @click.stop="$emit('candidates', job)"
        >
          <el-icon><User /></el-icon><span>候选人</span>
        </button>
        <button
          class="act-btn act-btn--danger"
          @click.stop="$emit('delete', job)"
        >
          <el-icon><Delete /></el-icon><span>删除</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import {
  View,
  Promotion,
  VideoPause,
  CircleClose,
  User,
  Delete,
  Position,
  EditPen,
  MagicStick,
  TrendCharts,
} from "@element-plus/icons-vue";

const props = defineProps({
  job: { type: Object, required: true },
  focus: { type: Boolean, default: false },
  changed: { type: String, default: "" },
});

defineEmits(["detail", "publish", "pause", "close", "candidates", "delete", "optimize"]);

const MAX_SKILLS = 4;
const expanded = ref(false);

const statusText = computed(
  () =>
    ({
      draft: "草稿",
      recruiting: "招聘中",
      paused: "已暂停",
      closed: "已关闭",
    }[props.job.status] || props.job.status)
);

const sourceText = computed(
  () =>
    ({
      manual: "手动创建",
      standard: "能力标准",
      optimization: "AI优化",
      emerging: "新兴岗位",
    }[props.job.sourceType] || "")
);

const sourceIcon = computed(
  () =>
    ({
      manual: EditPen,
      standard: EditPen,
      optimization: MagicStick,
      emerging: TrendCharts,
    }[props.job.sourceType] || EditPen)
);

const focusHint = computed(
  () =>
    ({
      optimization: "该草稿来自「岗位智能优化」，请确认内容后发布",
      emerging: "该草稿来自「新兴岗位」采用，请确认内容后发布",
    }[props.job.sourceType] || "已为你定位到该岗位")
);

const displaySkills = computed(() =>
  expanded.value
    ? props.job.skills
    : (props.job.skills || []).slice(0, MAX_SKILLS)
);

const hiddenCount = computed(() =>
  Math.max(0, (props.job.skills || []).length - MAX_SKILLS)
);
</script>

<style scoped lang="scss">
/* ── 卡片容器 ── */
.job-card {
  background: #fff;
  border: 1px solid #e6ebf2;
  border-radius: 10px;
  overflow: hidden;
  transition: box-shadow 0.3s ease, transform 0.3s ease, border-color 0.3s ease;
  animation: cardEnter 0.35s ease both;
}

@keyframes cardEnter {
  from { opacity: 0; transform: translateY(14px); }
  to { opacity: 1; transform: translateY(0); }
}

.job-card:hover {
  box-shadow:
    0 30px 66px rgba(15, 23, 42, 0.24),
    0 14px 28px rgba(15, 23, 42, 0.14),
    0 4px 10px rgba(15, 23, 42, 0.08);
  transform: translateY(-7px);
  border-color: #d8dfeb;
}

.job-card--recruiting:hover {
  box-shadow:
    0 30px 66px rgba(16, 185, 129, 0.3),
    0 14px 28px rgba(15, 23, 42, 0.14),
    0 4px 10px rgba(16, 185, 129, 0.12);
  border-color: rgba(16, 185, 129, 0.32);
}

.job-card--draft:hover {
  box-shadow:
    0 30px 66px rgba(59, 130, 246, 0.3),
    0 14px 28px rgba(15, 23, 42, 0.14),
    0 4px 10px rgba(59, 130, 246, 0.12);
  border-color: rgba(59, 130, 246, 0.3);
}

.job-card--paused:hover {
  box-shadow:
    0 30px 66px rgba(245, 158, 11, 0.32),
    0 14px 28px rgba(15, 23, 42, 0.14),
    0 4px 10px rgba(245, 158, 11, 0.14);
  border-color: rgba(245, 158, 11, 0.35);
}

.job-card--closed:hover {
  box-shadow:
    0 30px 66px rgba(100, 116, 139, 0.24),
    0 14px 28px rgba(15, 23, 42, 0.14),
    0 4px 10px rgba(100, 116, 139, 0.1);
  border-color: rgba(148, 163, 184, 0.4);
}

.job-card--focus {
  box-shadow: 0 0 0 2px #409eff, 0 10px 28px rgba(64, 158, 255, 0.18);
  border-color: transparent;
}

.job-card--focus:hover {
  box-shadow:
    0 0 0 2px #409eff,
    0 30px 66px rgba(64, 158, 255, 0.34),
    0 14px 28px rgba(15, 23, 42, 0.14);
}

.job-card--changed {
  animation: cardChanged 1.8s ease both;
}

.job-card--changed-publish {
  box-shadow:
    0 0 0 2px rgba(16, 185, 129, 0.46),
    0 20px 42px rgba(16, 185, 129, 0.18);
  border-color: rgba(16, 185, 129, 0.38);
}

.job-card--changed-pause {
  box-shadow:
    0 0 0 2px rgba(245, 158, 11, 0.5),
    0 20px 42px rgba(245, 158, 11, 0.2);
  border-color: rgba(245, 158, 11, 0.42);
}

.job-card--changed-close {
  box-shadow:
    0 0 0 2px rgba(239, 68, 68, 0.46),
    0 20px 42px rgba(239, 68, 68, 0.18);
  border-color: rgba(239, 68, 68, 0.38);
}

.job-card--changed-publish:hover {
  box-shadow:
    0 0 0 2px rgba(16, 185, 129, 0.5),
    0 32px 68px rgba(16, 185, 129, 0.32),
    0 14px 28px rgba(15, 23, 42, 0.14);
  border-color: rgba(16, 185, 129, 0.42);
}

.job-card--changed-pause:hover {
  box-shadow:
    0 0 0 2px rgba(245, 158, 11, 0.54),
    0 32px 68px rgba(245, 158, 11, 0.34),
    0 14px 28px rgba(15, 23, 42, 0.14);
  border-color: rgba(245, 158, 11, 0.46);
}

.job-card--changed-close:hover {
  box-shadow:
    0 0 0 2px rgba(239, 68, 68, 0.5),
    0 32px 68px rgba(239, 68, 68, 0.32),
    0 14px 28px rgba(15, 23, 42, 0.14);
  border-color: rgba(239, 68, 68, 0.42);
}

@keyframes cardChanged {
  0% { transform: translateY(-2px); }
  45% { transform: translateY(-7px); }
  100% { transform: translateY(0); }
}

/* ── 顶部状态条 ── */
.job-card__bar {
  height: 4px;
  width: 100%;
}
.job-card--recruiting .job-card__bar { background: #10b981; }
.job-card--draft .job-card__bar { background: #3b82f6; }
.job-card--paused .job-card__bar { background: #f59e0b; }
.job-card--closed .job-card__bar { background: #94a3b8; }

/* ── 卡片内容区 ── */
.job-card__body {
  padding: 18px 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* ── 定位提示 ── */
.job-card__hint {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 7px 12px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 6px;
  color: #409eff;
  font-size: 13px;
}

/* ── 首行：名称 + 状态 ── */
.job-card__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}
.job-card__name {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
  text-decoration: none;
  transition: color 0.2s;
}
.job-card__name:hover { color: #409eff; }

.job-card__status {
  font-size: 12px;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: 10px;
  white-space: nowrap;
  flex-shrink: 0;
}
.status--recruiting { background: #ecfdf5; color: #10b981; }
.status--draft { background: #eff6ff; color: #3b82f6; }
.status--paused { background: #fffbeb; color: #f59e0b; }
.status--closed { background: #f8fafc; color: #94a3b8; }

/* ── 来源标识 ── */
.job-card__source {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
  margin-top: -6px;
}

/* ── 关键信息行 ── */
.job-card__info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #64748b;
}
.info-salary {
  font-size: 15px;
  font-weight: 700;
  color: #13c2c2;
}
.info-sep {
  width: 1px;
  height: 12px;
  background: #e2e8f0;
}
.info-item { white-space: nowrap; }

/* ── 核心数据 ── */
.job-card__stats {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 12px 0;
  border-top: 1px solid #f1f5f9;
  border-bottom: 1px solid #f1f5f9;
}
.stat-block {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.stat-block--match { flex: 1; min-width: 0; }
.stat-num {
  font-size: 22px;
  font-weight: 800;
  color: #1f2d3d;
  line-height: 1;
}
.stat-num i {
  font-size: 14px;
  font-weight: 600;
  font-style: normal;
}
.stat-label {
  font-size: 12px;
  color: #94a3b8;
}
.stat-sep {
  width: 1px;
  height: 32px;
  background: #f1f5f9;
  flex-shrink: 0;
}
.stat-match-row {
  display: flex;
  align-items: baseline;
  gap: 6px;
  margin-bottom: 6px;
}
.stat-bar {
  height: 6px;
  background: #f1f5f9;
  border-radius: 3px;
  overflow: hidden;
}
.stat-bar i {
  display: block;
  height: 100%;
  border-radius: 3px;
  transition: width 0.6s ease;
}
.bar--recruiting { background: #10b981; }
.bar--draft { background: #3b82f6; }
.bar--paused { background: #f59e0b; }
.bar--closed { background: #94a3b8; }

/* ── 草稿提示 ── */
.job-card__draft {
  font-size: 13px;
  color: #94a3b8;
  padding: 10px 0;
  border-top: 1px solid #f1f5f9;
  border-bottom: 1px solid #f1f5f9;
}

/* ── 技能标签 ── */
.job-card__skills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.skill-tag {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 6px;
  background: #f8fafc;
  color: #475569;
  border: 1px solid #e2e8f0;
}
.skill-toggle {
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 6px;
  background: transparent;
  border: 1px dashed #cbd5e1;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}
.skill-toggle:hover {
  background: #f1f5f9;
  color: #409eff;
  border-color: #409eff;
}

/* ── 操作按钮 ── */
.job-card__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 2px;
  padding-top: 10px;
  border-top: 1px solid #f1f5f9;
  margin-top: 2px;
}
.act-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  font-size: 13px;
  border: none;
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  color: #64748b;
  transition: all 0.2s;
}
.act-btn:hover { background: #f1f5f9; }
.act-btn:active { transform: scale(0.95); }
.act-btn--success:hover { background: #ecfdf5; color: #10b981; }
.act-btn--warning:hover { background: #fffbeb; color: #f59e0b; }
.act-btn--info:hover { background: #f8fafc; color: #475569; }
.act-btn--primary:hover { background: #ecf5ff; color: #409eff; }
.act-btn--danger:hover { background: #fef2f2; color: #ef4444; }
.act-btn--accent:hover { background: #fdf6ec; color: #e6a23c; }
</style>
