<template>
  <header class="candidate-navbar">
    <div class="navbar-row">
      <router-link to="/candidate" class="brand">
        <i class="fas fa-briefcase"></i>
        <b>职引未来 · 求职者端</b>
      </router-link>

      <nav>
        <template v-for="item in navItems" :key="item.label">
          <el-dropdown
            v-if="item.children"
            trigger="hover"
            @command="handleNavCommand"
          >
            <span class="nav-link nav-menu" :class="{ active: isActive(item) }">
              {{ item.label }}
              <i class="fas fa-angle-down"></i>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="child in item.children"
                  :key="child.path"
                  :command="child.path"
                >
                  <div class="nav-menu-item">
                    <i :class="child.icon"></i>
                    <span>
                      <b>{{ child.label }}</b>
                      <small>{{ child.description }}</small>
                    </span>
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <router-link
            v-else
            :to="item.path"
            class="nav-link"
            :class="{ active: isActive(item) }"
          >
            {{ item.label }}
          </router-link>
        </template>
      </nav>

      <el-dropdown trigger="click" @command="handleCommand">
        <button class="user-avatar" aria-label="打开用户菜单">
          <img
            v-if="avatarSrc && !avatarError"
            :src="avatarSrc"
            alt="用户头像"
            @error="avatarError = true"
          />
          <i v-else class="fas fa-user"></i>
          <span></span>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed, ref, watch } from 'vue';
import { ElMessageBox } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import useUserStore from '@/store/modules/user';

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const avatarError = ref(false);

const avatarSrc = computed(() => userStore.avatar || '');

const navItems = [
  { label: '首页', path: '/candidate', match: ['/candidate'] },
  { label: '岗位列表', path: '/jobs', match: ['/jobs', '/competition'] },
  {
    label: '上传简历/意向',
    path: '/candidate/resume-intent',
    match: ['/candidate/resume-intent', '/candidate/jobUpload'],
  },
  {
    label: '岗位解析与目标岗位',
    match: ['/candidate/jobParse', '/candidate/targetJob'],
    children: [
      {
        label: '岗位解析',
        path: '/candidate/jobParse',
        icon: 'fas fa-file-lines',
        description: '提取岗位职责与技能要求',
      },
      {
        label: '目标岗位选择',
        path: '/candidate/targetJob',
        icon: 'fas fa-bullseye',
        description: '根据画像选择适合的岗位',
      },
    ],
  },
  {
    label: '人岗匹配/学习计划',
    match: [
      '/candidate/jobMatch',
      '/candidate/gapDiagnosis',
      '/candidate/learningPath',
    ],
    children: [
      {
        label: '人岗匹配',
        path: '/candidate/jobMatch',
        icon: 'fas fa-scale-balanced',
        description: '查看个人能力与岗位要求的匹配情况',
      },
      {
        label: '查看能力差距',
        path: '/candidate/gapDiagnosis',
        icon: 'fas fa-magnifying-glass-chart',
        description: '定位缺失技能与需要优先提升的能力',
      },
      {
        label: '个性化学习路线',
        path: '/candidate/learningPath',
        icon: 'fas fa-route',
        description: '根据能力差距生成阶段学习计划',
      },
    ],
  },
  {
    label: '求职画像',
    match: ['/candidate/skillProfile', '/ability-profile', '/candidate/personality'],
    children: [
      {
        label: '个人技能画像',
        path: '/candidate/skillProfile',
        icon: 'fas fa-chart-radar',
        description: '查看技能结构、熟练度与能力证据',
      },
      {
        label: '性格测试/岗位推荐',
        path: '/candidate/personality',
        icon: 'fas fa-compass',
        description: '结合职业偏好生成岗位推荐',
      },
    ],
  },
];

watch(avatarSrc, () => {
  avatarError.value = false;
});

/**
 * 判断导航项是否为当前激活项。
 * @param {Object} item 导航配置项。
 * @returns {boolean} 当前路由是否命中导航项。
 */
function isActive(item) {
  if (item.path === '/candidate') {
    return route.path === '/candidate' || route.path === '/student';
  }
  return item.match.some((path) => route.path.startsWith(path));
}

/**
 * 处理组合导航菜单的页面跳转。
 * @param {string} path 目标页面路由。
 * @returns {Promise<import('vue-router').NavigationFailure|void|undefined>} 路由跳转结果。
 */
function handleNavCommand(path) {
  return router.push(path);
}

/**
 * 处理用户菜单操作。
 * @param {string} command 菜单指令。
 * @returns {Promise<void>|void} 退出时返回异步操作，否则无返回值。
 */
function handleCommand(command) {
  if (command === 'profile') {
    router.push('/candidate-center/profile');
    return;
  }

  if (command === 'logout') {
    return ElMessageBox.confirm('确定注销并退出系统吗？', '提示', { type: 'warning' })
      .then(() => userStore.logOut())
      .then(() => router.push('/login'))
      .catch(() => {});
  }
}
</script>

<style scoped>
.candidate-navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #17677d;
  box-shadow: 0 3px 14px rgba(15, 50, 66, 0.2);
}

.navbar-row {
  display: flex;
  align-items: center;
  gap: 22px;
  max-width: 1560px;
  height: 72px;
  margin: auto;
  padding: 0 28px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  color: #fff;
  text-decoration: none;
  white-space: nowrap;
}

.brand i {
  color: #67e8f9;
  font-size: 25px;
}

.brand b {
  font-size: 19px;
  font-weight: 800;
}

nav {
  display: flex;
  flex: 1;
  align-items: center;
  gap: 6px;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
}

nav::-webkit-scrollbar {
  display: none;
}

nav :deep(.el-dropdown) {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
}

.nav-link {
  flex: 0 0 auto;
  padding: 11px 13px;
  color: #fff !important;
  font-size: 14px;
  font-weight: 700;
  text-decoration: none !important;
  white-space: nowrap;
  border-radius: 9px;
}

.nav-link:hover,
.nav-link.active {
  background: rgba(255, 255, 255, 0.17);
}

.nav-menu {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  outline: none;
  cursor: pointer;
}

.nav-menu i {
  color: #9fe7ef;
  font-size: 10px;
}

.nav-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 250px;
  padding: 5px 2px;
}

.nav-menu-item > i {
  width: 28px;
  color: #0e8297;
  font-size: 17px;
  text-align: center;
}

.nav-menu-item b,
.nav-menu-item small {
  display: block;
}

.nav-menu-item small {
  margin-top: 4px;
  color: #7d9098;
  font-weight: 400;
}

.user-avatar {
  position: relative !important;
  display: grid !important;
  place-items: center !important;
  width: 43px !important;
  min-width: 43px !important;
  height: 43px !important;
  padding: 0 !important;
  overflow: hidden !important;
  color: #17677d !important;
  cursor: pointer;
  background: #e6f7f8 !important;
  border: 3px solid rgba(255, 255, 255, 0.8) !important;
  border-radius: 50% !important;
}

.user-avatar img {
  position: absolute !important;
  inset: 0 !important;
  width: 37px !important;
  max-width: 37px !important;
  height: 37px !important;
  max-height: 37px !important;
  object-fit: cover !important;
  border-radius: 50% !important;
}

.user-avatar span {
  position: absolute;
  right: 0;
  bottom: 0;
  z-index: 2;
  width: 9px;
  height: 9px;
  background: #22c55e;
  border: 2px solid #17677d;
  border-radius: 50%;
}

@media (max-width: 900px) {
  .navbar-row {
    padding: 0 14px;
  }

  .brand b {
    font-size: 16px;
  }

  .nav-link {
    padding: 10px;
    font-size: 13px;
  }
}
</style>
