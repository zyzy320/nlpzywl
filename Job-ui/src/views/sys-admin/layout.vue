<template>
  <div class="admin-page">
    <header class="admin-topbar">
      <div class="admin-topbar__inner">
        <button class="menu-button" @click="sidebarOpen = !sidebarOpen">
          <i class="fa fa-bars"></i>
        </button>
        <div class="brand">
          <i class="fa fa-database"></i>
          <span>职引未来 · 管理员端</span>
          <small>新兴岗位数据与用户治理</small>
        </div>
        <el-dropdown trigger="hover" @command="handleCommand">
          <div class="admin-user">
            <span>系统管理员</span>
            <b>管</b>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/sys-admin/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <div class="admin-shell">
      <aside class="admin-sidebar" :class="{ open: sidebarOpen }">
        <p class="sidebar-title">管理员功能</p>
        <nav>
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="sidebar-item"
            @click="sidebarOpen = false"
          >
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
          </router-link>
        </nav>
      </aside>

      <main class="admin-content">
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
import { ref } from "vue";
import useUserStore from "@/store/modules/user";
import "@/assets/styles/admin.scss";

const userStore = useUserStore();
const sidebarOpen = ref(false);

const navItems = [
  { label: "新兴岗位数据", path: "/sys-admin/competition-list", icon: "fa fa-line-chart" },
  { label: "采集任务", path: "/sys-admin/index", icon: "fa fa-calendar-check-o" },
  { label: "企业管理", path: "/sys-admin/enterprise-management", icon: "fa fa-building-o" },
  { label: "求职者管理", path: "/sys-admin/candidate-management", icon: "fa fa-address-card-o" },
  { label: "简历筛选策略", path: "/sys-admin/competition-screening", icon: "fa fa-filter" },
  { label: "岗位发布审核", path: "/sys-admin/competition-management", icon: "fa fa-briefcase" },
  { label: "系统用户管理", path: "/sys-admin/user-management", icon: "fa fa-users" },
];

const handleCommand = async (command) => {
  if (command !== "logout") {
    return;
  }
  await userStore.logOut();
  location.href = "/index";
};
</script>

<style scoped lang="scss">
.admin-page {
  min-height: 100vh;
  background: #f4f7fb;
  color: #132238;
}

.admin-topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #0f172a;
  color: #ffffff;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.16);
}

.admin-topbar__inner {
  height: 72px;
  padding: 0 22px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.menu-button {
  display: none;
  width: 40px;
  height: 40px;
  border: 0;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
  cursor: pointer;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  min-width: 0;
}

.brand i {
  color: #67e8f9;
  font-size: 22px;
}

.brand span {
  font-size: 18px;
  font-weight: 900;
  white-space: nowrap;
}

.brand small {
  color: #a5f3fc;
  white-space: nowrap;
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.admin-user b {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #1f2937;
  color: #ffffff;
}

.admin-shell {
  display: grid;
  grid-template-columns: 250px 1fr;
  min-height: calc(100vh - 72px);
}

.admin-sidebar {
  background: #ffffff;
  border-right: 1px solid #e5edf5;
  padding: 22px 14px;
}

.sidebar-title {
  margin: 0 0 14px 10px;
  color: #94a3b8;
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0;
}

.admin-sidebar nav {
  display: grid;
  gap: 8px;
}

.sidebar-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 14px;
  border-radius: 8px;
  color: #475569;
  text-decoration: none;
  font-weight: 800;
}

.sidebar-item:hover,
.sidebar-item.router-link-active {
  color: #0e7490;
  background: #ecfeff;
}

.admin-content {
  min-width: 0;
  padding: 24px;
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

@media (max-width: 900px) {
  .menu-button {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .brand small {
    display: none;
  }

  .admin-shell {
    grid-template-columns: 1fr;
  }

  .admin-sidebar {
    position: fixed;
    top: 72px;
    bottom: 0;
    left: 0;
    width: 250px;
    z-index: 90;
    transform: translateX(-100%);
    transition: transform 0.2s ease;
    box-shadow: 12px 0 28px rgba(15, 23, 42, 0.14);
  }

  .admin-sidebar.open {
    transform: translateX(0);
  }
}
</style>
