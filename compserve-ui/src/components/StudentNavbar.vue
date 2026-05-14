<template>
  <!-- 顶部导航栏 -->
  <header class="header-nav">
    <div class="nav-container">
      <div class="logo-section">
        <i class="fas fa-trophy"></i>
        <span class="logo-text">智启赛途</span>
      </div>

      <nav class="main-nav">
        <router-link to="/student" class="nav-item" :class="{ active: $route.path === '/student' }">首页</router-link>
        <router-link to="/competition" class="nav-item" :class="{ active: $route.path === '/competition' }">赛事</router-link>
        <router-link to="/learning-resources" class="nav-item" :class="{ active: $route.path === '/learning-resources' }">学习资源</router-link>
        
        <div class="nav-item dropdown" :class="{ active: $route.path.includes('/mock-exam') || $route.path.includes('/practice') }">
          <span class="dropdown-trigger">备考中心 <i class="fa fa-angle-down"></i></span>
          <div class="dropdown-menu">
            <router-link to="/mock-exam">模拟考试</router-link>
            <router-link to="/practice">刷题训练</router-link>
          </div>
        </div>

        <div class="nav-item dropdown" :class="{ active: $route.path.includes('/ai-assistant') }">
          <span class="dropdown-trigger">AI助手 <i class="fa fa-angle-down"></i></span>
          <div class="dropdown-menu">
            <router-link to="/ai-assistant/mock-defense">模拟答辩</router-link>
            <router-link to="/ai-assistant/material-optimization">材料优化</router-link>
          </div>
        </div>
        <router-link to="/team-matching" class="nav-item" :class="{ active: $route.path === '/team-matching' }">智能组队</router-link>
        <router-link to="/ability-profile" class="nav-item" :class="{ active: $route.path === '/ability-profile' }">能力画像</router-link>
        <router-link to="/competition-guide" class="nav-item" :class="{ active: $route.path === '/competition-guide' }">赛事指南</router-link>
      </nav>

      <div class="nav-actions">
        <el-dropdown @command="handleCommand" class="avatar-container" trigger="hover">
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar-circle" />
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/student-center/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <el-dropdown-item divided command="logout">
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router';
import useUserStore from '@/store/modules/user';

const router = useRouter();
const userStore = useUserStore();

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout();
    router.push('/login');
  }
};
</script>

<style scoped>
/* 顶部导航栏 */
.header-nav {
  background: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-section i {
  font-size: 26px;
  color: #fff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 2px;
}

.nav-item {
  position: relative;
  padding: 12px 20px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.nav-item:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.15);
}

.nav-item.active {
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 4px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: #fff;
  border-radius: 2px;
}

/* 下拉菜单 */
.dropdown {
  position: relative;
}

.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 4px;
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  min-width: 160px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s ease;
  z-index: 100;
}

.dropdown:hover .dropdown-menu {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.dropdown-menu router-link {
  display: block;
  padding: 12px 16px;
  color: #333;
  font-size: 14px;
  text-decoration: none;
  transition: background 0.2s ease;
}

.dropdown-menu router-link:hover {
  background: #f5f3ff;
}

.dropdown-menu router-link:first-child {
  border-radius: 12px 12px 0 0;
}

.dropdown-menu router-link:last-child {
  border-radius: 0 0 12px 12px;
}

/* 用户头像 */
.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-container {
  cursor: pointer;
}

.avatar-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.5);
  transition: border-color 0.3s ease;
}

.avatar-wrapper:hover {
  border-color: #fff;
}

.user-avatar-circle {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 响应式 */
@media (max-width: 900px) {
  .main-nav {
    display: none;
  }
  
  .nav-container {
    padding: 0 16px;
  }
}
</style>