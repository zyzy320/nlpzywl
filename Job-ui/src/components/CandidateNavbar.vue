<template>
  <header class="candidate-navbar">
    <div class="candidate-navbar__container">
      <router-link to="/candidate" class="candidate-navbar__logo">
        <i class="fas fa-briefcase"></i>
        <span>职引未来 · 求职者端</span>
      </router-link>

      <nav class="candidate-navbar__main">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="candidate-navbar__item"
          :class="{ active: isActive(item) }"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <el-dropdown class="candidate-navbar__avatar" trigger="hover" @command="handleCommand">
        <div class="candidate-navbar__avatar-wrapper">
          <img
            v-if="avatarSrc && !avatarLoadError"
            :src="avatarSrc"
            class="candidate-navbar__avatar-image"
            @error="avatarLoadError = true"
          />
          <i v-else class="fas fa-user candidate-navbar__avatar-icon"></i>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <router-link to="/candidate-center/profile">
              <el-dropdown-item>个人中心</el-dropdown-item>
            </router-link>
            <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { ElMessageBox } from "element-plus";
import { computed, ref, watch } from "vue";
import { useRoute } from "vue-router";
import useUserStore from "@/store/modules/user";

const route = useRoute();
const userStore = useUserStore();
const avatarLoadError = ref(false);

const navItems = [
  { label: "首页", path: "/candidate", match: ["/candidate"] },
  { label: "岗位列表", path: "/jobs", match: ["/jobs", "/competition"] },
  { label: "上传简历/意向", path: "/candidate/resume-intent", match: ["/candidate/resume-intent"] },
  { label: "上传岗位", path: "/candidate/jobUpload", match: ["/candidate/jobUpload"] },
  { label: "岗位解析", path: "/candidate/jobParse", match: ["/candidate/jobParse"] },
  { label: "新型岗位匹配度", path: "/candidate/emergingJobMatch", match: ["/candidate/emergingJobMatch"] },
  { label: "个人技能画像", path: "/candidate/skillProfile", match: ["/candidate/skillProfile"] },
  { label: "目标岗位选择", path: "/candidate/targetJob", match: ["/candidate/targetJob"] },
  { label: "人岗匹配", path: "/candidate/jobMatch", match: ["/candidate/jobMatch", "/job-matching", "/team-matching"] },
  { label: "差距诊断", path: "/candidate/gapDiagnosis", match: ["/candidate/gapDiagnosis"] },
  { label: "个性化学习路线", path: "/candidate/learningPath", match: ["/candidate/learningPath"] },
  { label: "模拟题库", path: "/mock-exam", match: ["/mock-exam", "/practice"] },
  { label: "性格测试/岗位推荐", path: "/candidate/personality", match: ["/candidate/personality"] },
];

const avatarSrc = computed(() => userStore.avatar || "");

watch(avatarSrc, () => {
  avatarLoadError.value = false;
});

const isActive = (item) => {
  if (item.path === "/candidate") {
    return route.path === "/candidate" || route.path === "/student";
  }
  return item.match.some((path) => route.path.startsWith(path));
};

const handleCommand = (command) => {
  if (command !== "logout") {
    return;
  }

  ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => userStore.logOut())
    .then(() => {
      location.href = "/login";
    })
    .catch(() => {});
};
</script>

<style scoped>
.candidate-navbar {
  background: #155e75;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.12);
  position: sticky;
  top: 0;
  z-index: 100;
}

.candidate-navbar__container {
  max-width: 1440px;
  margin: 0 auto;
  padding: 0 22px;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 18px;
}

.candidate-navbar__logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: #ffffff;
  text-decoration: none;
  font-size: 18px;
  font-weight: 700;
  white-space: nowrap;
}

.candidate-navbar__logo i {
  font-size: 22px;
  color: #67e8f9;
}

.candidate-navbar__main {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.candidate-navbar__main::-webkit-scrollbar {
  display: none;
}

.candidate-navbar__item {
  flex: 0 0 auto;
  padding: 10px 12px;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
  font-weight: 600;
  line-height: 1;
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
}

.candidate-navbar__item:hover,
.candidate-navbar__item.active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.15);
}

.candidate-navbar__avatar {
  flex: 0 0 auto;
  cursor: pointer;
  position: relative;
  padding: 4px;
}

.candidate-navbar__avatar-wrapper {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid rgba(255, 255, 255, 0.65);
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #67e8f9 0%, #22d3ee 100%);
  box-shadow: 0 4px 12px rgba(103, 232, 249, 0.35);
  transition: all 0.3s ease;
}

.candidate-navbar__avatar:hover .candidate-navbar__avatar-wrapper {
  transform: scale(1.08);
  box-shadow: 0 6px 16px rgba(103, 232, 249, 0.5);
  border-color: rgba(255, 255, 255, 0.9);
}

.candidate-navbar__avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.candidate-navbar__avatar-icon {
  color: #155e75;
  font-size: 20px;
  font-weight: 600;
}

.candidate-navbar__avatar::after {
  content: '';
  position: absolute;
  bottom: 6px;
  right: 6px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #22c55e;
  border: 3px solid #155e75;
}

@media (max-width: 900px) {
  .candidate-navbar__container {
    padding: 0 14px;
    gap: 12px;
  }

  .candidate-navbar__logo span {
    font-size: 16px;
  }

  .candidate-navbar__item {
    padding: 9px 10px;
    font-size: 13px;
  }
}
</style>