<template>
  <div class="ent-layout">
    <!-- 顶部深色导航栏 -->
    <header class="ent-topbar">
      <button class="ent-topbar__menu" @click="toggleSidebar">
        <i class="fa fa-bars"></i>
      </button>
      <router-link to="/enterprise" class="ent-brand">
        <i class="fa fa-building-o"></i>
        <span class="ent-brand__sys">职引未来 · 企业端</span>
        <em class="ent-brand__ent">{{ enterpriseName }}</em>
      </router-link>

      <!-- 全局搜索（仅前端过滤 mock 数据，跳转对应模块） -->
      <div class="ent-search">
        <el-input
          v-model="keyword"
          placeholder="搜索岗位、人才、能力标准"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix><i class="fa fa-search"></i></template>
        </el-input>
      </div>

      <div class="ent-topbar__right">
        <!-- 消息提醒 -->
        <el-badge :is-dot="hasUnread" class="ent-bell">
          <button class="ent-icon-btn" @click="showMessages">
            <i class="fa fa-bell-o"></i>
          </button>
        </el-badge>
        <!-- 用户菜单 -->
        <el-dropdown trigger="hover" @command="handleCommand">
          <div class="ent-user">
            <i class="fa fa-user"></i>
            <span>{{ userName }}</span>
            <i class="fa fa-angle-down"></i>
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

    <div class="ent-body">
      <!-- 左侧企业工作栏 -->
      <aside class="ent-sidebar" :class="{ collapsed, open: mobileOpen }">
        <nav>
          <div v-for="item in navItems" :key="item.key" class="nav-group">
            <button
              class="nav-item"
              :class="{ active: isGroupActive(item) }"
              @click="handleNavClick(item)"
            >
              <i :class="item.icon"></i>
              <span v-show="!collapsed" class="nav-item__label">{{ item.label }}</span>
              <i
                v-if="item.children && !collapsed"
                class="fa nav-item__arrow"
                :class="expandedKey === item.key ? 'fa-angle-up' : 'fa-angle-down'"
              ></i>
            </button>
            <!-- 二级菜单：点击展开 -->
            <div
              v-if="item.children && expandedKey === item.key && !collapsed"
              class="nav-children"
            >
              <router-link
                v-for="child in item.children"
                :key="child.path"
                :to="child.path"
                class="nav-child"
                :class="{ active: isChildActive(child.path) }"
                @click="mobileOpen = false"
              >
                {{ child.label }}
              </router-link>
            </div>
          </div>
        </nav>
      </aside>

      <!-- 移动端遮罩：点击外部收起 -->
      <div v-if="mobileOpen" class="ent-mask" @click="mobileOpen = false"></div>

      <!-- 主内容区 -->
      <main class="ent-main">
        <!-- 面包屑导航 -->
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
  </div>
</template>

<script setup>
import { ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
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

const collapsed = ref(false); // 桌面端折叠
const mobileOpen = ref(false); // 移动端抽屉
const keyword = ref("");
const hasUnread = ref(true);

// 左侧导航（7 项，部分含二级菜单）
const navItems = [
  { key: "dashboard", label: "工作台首页", icon: "fa fa-th-large", path: "/enterprise" },
  {
    key: "insights",
    label: "岗位洞察",
    icon: "fa fa-lightbulb-o",
    path: "/enterprise/insights",
    children: [
      { label: "趋势洞察", path: "/enterprise/insights?tab=trends" },
      { label: "新兴岗位", path: "/enterprise/insights?tab=emerging" },
    ],
  },
  { key: "ability", label: "岗位能力标准", icon: "fa fa-sitemap", path: "/enterprise/ability-standards" },
  { key: "optimize", label: "岗位智能优化", icon: "fa fa-magic", path: "/enterprise/job-optimization" },
  { key: "jobs", label: "岗位发布", icon: "fa fa-briefcase", path: "/enterprise/jobs" },
  { key: "talent", label: "人才管理", icon: "fa fa-users", path: "/enterprise/talent" },
  {
    key: "settings",
    label: "企业设置",
    icon: "fa fa-cog",
    path: "/enterprise/settings/profile",
    children: [
      { label: "企业画像", path: "/enterprise/settings/profile" },
      { label: "组织体系", path: "/enterprise/settings/organization" },
    ],
  },
];

// 当前展开的二级菜单
const expandedKey = ref("");

// 根据路由匹配所属分组，用于高亮
const matchGroup = () => {
  const path = route.path;
  if (path === "/enterprise") return "dashboard";
  if (path.startsWith("/enterprise/insights")) return "insights";
  if (path.startsWith("/enterprise/ability-standards")) return "ability";
  if (path.startsWith("/enterprise/job-optimization")) return "optimize";
  if (path.startsWith("/enterprise/jobs")) return "jobs";
  if (path.startsWith("/enterprise/talent")) return "talent";
  if (path.startsWith("/enterprise/settings")) return "settings";
  return "";
};

// 初始化时展开当前分组
watch(
  () => route.path,
  () => {
    const g = matchGroup();
    const item = navItems.find((i) => i.key === g);
    if (item && item.children) {
      expandedKey.value = g;
    }
  },
  { immediate: true }
);

const isGroupActive = (item) => matchGroup() === item.key;
const isChildActive = (path) => {
  const [p, q] = path.split("?");
  if (route.path !== p) return false;
  if (!q) return true;
  const tab = new URLSearchParams(q).get("tab");
  return route.query.tab === tab || (!route.query.tab && tab === "trends");
};

const handleNavClick = (item) => {
  if (item.children) {
    // 点击展开/收起二级菜单
    if (expandedKey.value === item.key) {
      // 已展开则跳转到第一个子项
      router.push(item.children[0].path);
    } else {
      expandedKey.value = item.key;
    }
  } else {
    expandedKey.value = "";
    router.push(item.path);
    mobileOpen.value = false;
  }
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
  // 简单前端跳转：默认到岗位发布并带查询词
  router.push({ path: "/enterprise/jobs", query: { q: kw } });
  mobileOpen.value = false;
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
    await ElMessageBox.confirm("确定退出登录？", "提示", { type: "warning" }).catch(() => {});
    await userStore.logOut();
    location.href = "/index";
  }
};

// 顶部按钮：移动端控制抽屉开合，桌面端控制侧边栏折叠
const toggleSidebar = () => {
  if (window.innerWidth <= 900) {
    mobileOpen.value = !mobileOpen.value;
  } else {
    collapsed.value = !collapsed.value;
  }
};
</script>

<style scoped lang="scss">
.ent-layout {
  min-height: 100vh;
  background: #f5f7fa;
  color: #1f2d3d;
}

/* 顶部栏 */
.ent-topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 0 20px;
  background: #1a1a2e;
  color: #fff;
  box-shadow: 0 2px 12px rgba(26, 26, 46, 0.2);
}

.ent-topbar__menu {
  display: none;
  width: 38px;
  height: 38px;
  border: 0;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  cursor: pointer;
}

.ent-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
  text-decoration: none;
  white-space: nowrap;
}

.ent-brand i {
  color: #13c2c2;
  font-size: 20px;
}

.ent-brand__sys {
  font-size: 17px;
  font-weight: 800;
}

.ent-brand__ent {
  font-style: normal;
  font-size: 13px;
  color: #a5f3fc;
  padding-left: 10px;
  border-left: 1px solid rgba(255, 255, 255, 0.2);
}

.ent-search {
  flex: 1;
  max-width: 360px;
  margin: 0 auto 0 12px;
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

.ent-search :deep(.fa) {
  color: rgba(255, 255, 255, 0.7);
}

.ent-topbar__right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.ent-icon-btn {
  border: 0;
  background: transparent;
  color: #fff;
  font-size: 18px;
  cursor: pointer;
}

.ent-user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #fff;
  font-weight: 600;
}

.ent-user > .fa-user {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 主体 */
.ent-body {
  display: flex;
  min-height: calc(100vh - 64px);
}

/* 侧边栏 */
.ent-sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #e6ebf2;
  padding: 16px 12px;
  transition: width 0.2s ease;
  position: sticky;
  top: 64px;
  height: calc(100vh - 64px);
  overflow-y: auto;
}

.ent-sidebar.collapsed {
  width: 64px;
}

.nav-group {
  margin-bottom: 4px;
}

.nav-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: #475569;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  text-align: left;
}

.nav-item:hover {
  background: #f0f5ff;
  color: #409eff;
}

.nav-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.nav-item i:first-child {
  width: 18px;
  text-align: center;
  font-size: 16px;
}

.nav-item__label {
  flex: 1;
}

.nav-item__arrow {
  font-size: 12px;
}

.nav-children {
  padding: 4px 0 4px 44px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-child {
  padding: 8px 12px;
  border-radius: 6px;
  color: #64748b;
  text-decoration: none;
  font-size: 13px;
}

.nav-child:hover,
.nav-child.active {
  color: #13c2c2;
  background: #e6fffb;
}

/* 主内容 */
.ent-main {
  flex: 1;
  min-width: 0;
  padding: 20px 24px;
}

.ent-breadcrumb {
  margin-bottom: 16px;
}

.ent-mask {
  display: none;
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

/* 移动端 390px 适配：侧边栏折叠为抽屉，内容全宽 */
@media (max-width: 900px) {
  .ent-topbar__menu {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .ent-search {
    display: none;
  }

  .ent-brand__ent {
    display: none;
  }

  .ent-sidebar {
    position: fixed;
    top: 64px;
    bottom: 0;
    left: 0;
    z-index: 90;
    width: 240px;
    transform: translateX(-100%);
    transition: transform 0.2s ease;
    box-shadow: 12px 0 28px rgba(15, 23, 42, 0.14);
  }

  .ent-sidebar.open {
    transform: translateX(0);
  }

  .ent-mask {
    display: block;
    position: fixed;
    top: 64px;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 80;
    background: rgba(15, 23, 42, 0.4);
  }

  .ent-main {
    padding: 16px;
  }
}
</style>
