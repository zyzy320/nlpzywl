
<template>
  <div class="ent-layout">
    <header class="ent-topbar">
      <div class="ent-topbar__inner">
        <router-link to="/enterprise" class="ent-brand">
          <el-icon><OfficeBuilding /></el-icon>
          <span class="ent-brand__sys">职引未来 · 企业端</span>
        </router-link>

        <nav class="ent-nav">
          <template v-for="item in navItems" :key="item.key">
            <router-link
              :to="item.path"
              class="ent-nav__item"
              :class="{ active: isGroupActive(item) }"
            >
              <span>{{ item.label }}</span>
            </router-link>
          </template>
        </nav>

        <div class="ent-topbar__right">
          <div class="ent-search">
            <el-input
              v-model="keyword"
              placeholder="搜索岗位、人才"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </div>

          <el-badge :is-dot="hasUnread" class="ent-bell">
            <button class="ent-icon-btn" title="消息提醒" @click="showMessages">
              <el-icon><Bell /></el-icon>
            </button>
          </el-badge>

          <el-dropdown trigger="hover" @command="handleCommand">
            <div class="ent-user">
              <el-icon class="ent-user__avatar"><User /></el-icon>
              <span class="ent-user__name">{{ userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="settings">企业设置</el-dropdown-item>
                <el-dropdown-item command="switch">切换角色</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="ent-main">
      <router-view v-slot="{ Component }">
        <transition name="fade-transform" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  OfficeBuilding,
  ArrowDown,
  Search,
  Bell,
  User,
  HomeFilled,
  TrendCharts,
  MagicStick,
  Briefcase,
  UserFilled,
  Setting,
} from "@element-plus/icons-vue";
import useUserStore from "@/store/modules/user";
import "@/assets/styles/enterprise.scss";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const userName = computed(() => userStore.nickName || userStore.name || "企业用户");

const keyword = ref("");
const hasUnread = ref(true);

const navItems = [
  { key: "dashboard", label: "工作台首页", icon: HomeFilled, path: "/enterprise" },
  { key: "emerging", label: "新兴岗位", icon: TrendCharts, path: "/enterprise/insights?tab=trends" },
  { key: "agents", label: "智能招聘助手", icon: MagicStick, path: "/enterprise/agents" },
  { key: "optimize", label: "岗位智能优化", icon: MagicStick, path: "/enterprise/job-optimization" },
  { key: "jobs", label: "岗位管理与AI优化", icon: Briefcase, path: "/enterprise/jobs" },
  { key: "talent", label: "人才管理", icon: UserFilled, path: "/enterprise/talent" },
  { key: "settings", label: "企业设置", icon: Setting, path: "/enterprise/settings/profile" },
];

const matchGroup = () => {
  const path = route.path;
  if (path === "/enterprise") return "dashboard";
  if (path.startsWith("/enterprise/insights")) {
    return "emerging";
  }
  if (path.startsWith("/enterprise/agents")) return "agents";
  if (path.startsWith("/enterprise/job-optimization")) return "optimize";
  if (path.startsWith("/enterprise/jobs")) return "jobs";
  if (path.startsWith("/enterprise/talent")) return "talent";
  if (path.startsWith("/enterprise/settings")) return "settings";
  return "";
};

const isGroupActive = (item) => matchGroup() === item.key;

const handleSearch = () => {
  const kw = keyword.value.trim();
  if (!kw) return;
  router.push({ path: "/enterprise/jobs", query: { q: kw } });
};

const showMessages = () => {
  hasUnread.value = false;
  ElMessage.info("暂无新的消息提醒");
};

const handleCommand = async (command) => {
  if (command === "profile") {
    router.push("/enterprise/profile");
  } else if (command === "settings") {
    router.push("/enterprise/settings/profile");
  } else if (command === "switch") {
    ElMessage.info("当前账号仅具备企业端权限");
  } else if (command === "logout") {
    await ElMessageBox.confirm("确定退出登录吗？", "提示", { type: "warning" }).catch(() => {});
    await userStore.logOut();
    location.href = "/index";
  }
};
</script>

<style scoped lang="scss">
.ent-layout {
  min-height: 100vh;
  background: #f5f7fa;
  color: #1f2d3d;
}

.ent-topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #1a1a2e;
  color: #fff;
  box-shadow: 0 2px 12px rgba(26, 26, 46, 0.2);
}

.ent-topbar__inner {
  display: flex;
  align-items: center;
  gap: 22px;
  height: 68px;
  max-width: 1560px;
  margin: 0 auto;
  padding: 0 28px;
}

.ent-brand {
  display: flex;
  align-items: center;
  gap: 11px;
  color: #fff;
  text-decoration: none;
  white-space: nowrap;
  flex-shrink: 0;
}

.ent-brand .el-icon {
  color: #13c2c2;
  font-size: 25px;
}

.ent-brand__sys {
  font-size: 19px;
  font-weight: 800;
}

.ent-nav {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.ent-nav::-webkit-scrollbar {
  display: none;
}

.ent-nav__item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 11px 13px;
  border: 0;
  background: transparent;
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
  border-radius: 9px;
  transition: background 0.15s;
}

.ent-nav__item:hover,
.ent-nav__item.active {
  background: rgba(255, 255, 255, 0.17);
}

.ent-topbar__right {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;
}

.ent-search {
  width: 220px;
}

.ent-search :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.12);
  box-shadow: none;
  border-radius: 8px;
}

.ent-search :deep(.el-input__inner) {
  color: #fff;
}

.ent-search :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.6);
}

.ent-search :deep(.el-icon) {
  color: rgba(255, 255, 255, 0.7);
}

.ent-icon-btn {
  border: 0;
  background: transparent;
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.ent-user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #fff;
  font-weight: 600;
}

.ent-user__avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
}

.ent-main {
  flex: 1;
  min-width: 0;
  padding: 20px 24px;
  max-width: 1600px;
  margin: 0 auto;
  width: 100%;
}

.ent-breadcrumb {
  margin-bottom: 16px;
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.25s ease;
}

.fade-transform-enter-from,
.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 1024px) {
  .ent-topbar__inner {
    gap: 12px;
    padding: 0 16px;
  }

  .ent-search {
    width: 160px;
  }
}

@media (max-width: 640px) {
  .ent-topbar__inner {
    gap: 8px;
    padding: 0 12px;
  }

  .ent-brand__sys {
    display: none;
  }

  .ent-search {
    display: none;
  }

  .ent-user__name {
    display: none;
  }

  .ent-nav__item {
    padding: 10px;
    font-size: 13px;
  }

  .ent-main {
    padding: 14px 12px;
  }
}
</style>
