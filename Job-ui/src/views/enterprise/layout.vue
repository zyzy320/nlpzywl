<template>
  <div class="ent-layout">
    <!-- 顶部深色导航栏：品牌 + 横向一级导航 + 搜索 + 用户 -->
    <header class="ent-topbar">
      <router-link to="/enterprise" class="ent-brand">
        <el-icon><OfficeBuilding /></el-icon>
        <span class="ent-brand__sys">职引未来 · 企业端</span>
        <em class="ent-brand__ent">{{ enterpriseName }}</em>
      </router-link>

      <!-- 横向一级导航 -->
      <nav class="ent-nav">
        <template v-for="item in navItems" :key="item.key">
          <!-- 含二级菜单：hover 下拉 -->
          <el-dropdown
            v-if="item.children"
            trigger="hover"
            placement="bottom-start"
            @command="onNavCommand"
          >
            <button class="ent-nav__item" :class="{ active: isGroupActive(item) }">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
              <el-icon class="ent-nav__caret"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="child in item.children"
                  :key="child.path"
                  :command="child"
                  :disabled="child.disabled"
                >
                  {{ child.label }}
                  <span v-if="child.disabled" class="ent-nav__soon">待开放</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <!-- 直接跳转项 -->
          <button
            v-else
            class="ent-nav__item"
            :class="{ active: isGroupActive(item) }"
            @click="router.push(item.path)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </button>
        </template>
      </nav>

      <div class="ent-topbar__right">
        <!-- 全局搜索 -->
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
        <!-- 消息提醒 -->
        <el-badge :is-dot="hasUnread" class="ent-bell">
          <button class="ent-icon-btn" title="消息提醒" @click="showMessages">
            <el-icon><Bell /></el-icon>
          </button>
        </el-badge>
        <!-- 用户菜单 -->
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
    </header>

    <!-- 主内容区（全宽） -->
    <main class="ent-main">
      <el-breadcrumb class="ent-breadcrumb" separator="/">
        <el-breadcrumb-item :to="{ path: '/enterprise' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-for="(bc, idx) in breadcrumbs" :key="idx">
          {{ bc }}
        </el-breadcrumb-item>
      </el-breadcrumb>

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
import { enterprises, currentEnterpriseId } from "@/mock/enterpriseData";
import "@/assets/styles/enterprise.scss";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

// 当前企业名称（数据隔离演示：取当前企业）
const enterpriseName = computed(() => {
  const ent = enterprises.find((e) => e.id === currentEnterpriseId);
  return ent ? ent.shortName : "企业工作台";
});
const userName = computed(() => userStore.nickName || userStore.name || "企业用户");

const keyword = ref("");
const hasUnread = ref(true);

// 横向一级导航（图标统一使用 @element-plus/icons-vue）
const navItems = [
  { key: "dashboard", label: "工作台首页", icon: HomeFilled, path: "/enterprise" },
  {
    key: "insights",
    label: "岗位洞察",
    icon: TrendCharts, // 明显的趋势图图标
    path: "/enterprise/insights",
    children: [
      { label: "趋势洞察", path: "/enterprise/insights?tab=trends" },
      { label: "新兴岗位", path: "/enterprise/insights?tab=emerging" },
    ],
  },
  { key: "optimize", label: "岗位智能优化", icon: MagicStick, path: "/enterprise/job-optimization" },
  { key: "jobs", label: "岗位发布", icon: Briefcase, path: "/enterprise/jobs" },
  { key: "talent", label: "人才管理", icon: UserFilled, path: "/enterprise/talent" },
  {
    key: "settings",
    label: "企业设置",
    icon: Setting,
    path: "/enterprise/settings/organization",
    children: [
      { label: "组织体系", path: "/enterprise/settings/organization" },
      { label: "企业画像", path: "/enterprise/settings/profile" },
    ],
  },
];

// 根据路由匹配所属分组，用于高亮
const matchGroup = () => {
  const path = route.path;
  if (path === "/enterprise") return "dashboard";
  if (path.startsWith("/enterprise/insights")) return "insights";
  if (path.startsWith("/enterprise/job-optimization")) return "optimize";
  if (path.startsWith("/enterprise/jobs")) return "jobs";
  if (path.startsWith("/enterprise/talent")) return "talent";
  if (path.startsWith("/enterprise/settings")) return "settings";
  return "";
};

const isGroupActive = (item) => matchGroup() === item.key;

// 二级菜单点击跳转（支持带 query 的路径）
const onNavCommand = (child) => {
  if (child.disabled) return;
  router.push(child.path);
};

// 面包屑：一级模块 > 二级操作
const breadcrumbs = computed(() => {
  const g = matchGroup();
  const item = navItems.find((i) => i.key === g);
  const result = [];
  if (item && item.key !== "dashboard") {
    result.push(item.label);
  }
  if (route.meta && route.meta.title && route.meta.title !== item?.label) {
    result.push(route.meta.title);
  }
  return result;
});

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
    router.push("/enterprise/settings/organization");
  } else if (command === "switch") {
    ElMessage.info("当前账号仅具备企业端权限");
  } else if (command === "logout") {
    await ElMessageBox.confirm("确定退出登录？", "提示", { type: "warning" }).catch(() => {});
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

/* 顶部横向导航栏 */
.ent-topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 24px;
  background: #1a1a2e;
  color: #fff;
  box-shadow: 0 2px 12px rgba(26, 26, 46, 0.2);
}

.ent-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  text-decoration: none;
  white-space: nowrap;
  flex-shrink: 0;
}
.ent-brand .el-icon {
  color: #13c2c2;
  font-size: 20px;
}
.ent-brand__sys {
  font-size: 16px;
  font-weight: 800;
}
.ent-brand__ent {
  font-style: normal;
  font-size: 12px;
  color: #a5f3fc;
  padding-left: 10px;
  border-left: 1px solid rgba(255, 255, 255, 0.2);
}

/* 横向一级导航 */
.ent-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}
.ent-nav::-webkit-scrollbar { display: none; }

.ent-nav__item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 60px;
  padding: 0 14px;
  border: 0;
  background: transparent;
  color: rgba(255, 255, 255, 0.78);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
  border-bottom: 2px solid transparent;
  transition: color 0.15s, border-color 0.15s;
}
.ent-nav__item:hover { color: #fff; }
.ent-nav__item.active {
  color: #fff;
  border-bottom-color: #13c2c2;
}
.ent-nav__item .el-icon { font-size: 16px; }
.ent-nav__caret { font-size: 12px; opacity: 0.7; }
.ent-nav__soon {
  margin-left: 6px;
  font-size: 11px;
  color: #e6a23c;
}

/* 右侧：搜索 + 消息 + 用户 */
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
.ent-search :deep(.el-input__inner) { color: #fff; }
.ent-search :deep(.el-input__inner::placeholder) { color: rgba(255, 255, 255, 0.6); }
.ent-search :deep(.el-icon) { color: rgba(255, 255, 255, 0.7); }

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

/* 主内容区：全宽 */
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

/* 平板与窄屏：品牌简化、搜索收窄 */
@media (max-width: 1024px) {
  .ent-topbar { gap: 12px; padding: 0 16px; }
  .ent-brand__ent { display: none; }
  .ent-search { width: 160px; }
}

/* 移动端 390px：品牌文字精简、隐藏搜索、导航横向滚动 */
@media (max-width: 640px) {
  .ent-topbar { gap: 8px; padding: 0 12px; }
  .ent-brand__sys { display: none; }
  .ent-search { display: none; }
  .ent-user__name { display: none; }
  .ent-nav__item { padding: 0 10px; font-size: 13px; }
  .ent-main { padding: 14px 12px; }
}
</style>
