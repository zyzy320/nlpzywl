<template>
  <div class="student-page">
    <header class="header-nav">
      <div class="nav-container">
        <div class="logo-section">
          <i class="fas fa-trophy"></i>
          <span class="logo-text">智启赛途</span>
        </div>
        <nav class="main-nav">
          <router-link
            to="/student"
            class="nav-item"
            :class="{ active: $route.path === '/student' }"
            >首页</router-link
          >
          <router-link
            to="/competition"
            class="nav-item"
            :class="{ active: $route.path === '/competition' }"
            >赛事</router-link
          >
          <router-link
            to="/learning-resources"
            class="nav-item"
            :class="{ active: $route.path === '/learning-resources' }"
            >学习资源</router-link
          >

          <div
            class="nav-item dropdown"
            :class="{
              active:
                $route.path.includes('/mock-exam') ||
                $route.path.includes('/practice'),
            }"
          >
            <span class="dropdown-trigger"
              >备考中心 <i class="fa fa-angle-down"></i
            ></span>
            <div class="dropdown-menu">
              <router-link to="/mock-exam">模拟考试</router-link>
              <router-link to="/practice">刷题训练</router-link>
            </div>
          </div>

          <div
            class="nav-item dropdown"
            :class="{ active: $route.path.includes('/ai-assistant') }"
          >
            <span class="dropdown-trigger"
              >AI助手 <i class="fa fa-angle-down"></i
            ></span>
            <div class="dropdown-menu">
              <router-link to="/ai-assistant/mock-defense"
                >模拟答辩</router-link
              >
              <router-link to="/ai-assistant/material-optimization"
                >材料优化</router-link
              >
            </div>
          </div>
          <router-link
            to="/competition-guide"
            class="nav-item"
            :class="{ active: $route.path === '/competition-guide' }"
            >赛事指南</router-link
          >
        </nav>
        <div class="nav-actions">
          <el-dropdown
            @command="handleCommand"
            class="avatar-container"
            trigger="hover"
          >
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
    <div class="content-container">
      <div class="content-box">
        <div class="section-header">
          <h2 class="section-title">学习资源</h2>
          <p class="section-subtitle">探索精选学习资料，提升你的竞赛技能</p>
        </div>
        <div
          v-if="loading && learningResources.length === 0"
          class="loading-container"
        >
          <el-icon :size="40" class="is-loading"><Loading /></el-icon>
          <p>加载中...</p>
        </div>
        <div v-else class="learning-resources-grid">
          <div
            v-for="resource in learningResources"
            :key="resource.id"
            class="learning-card"
            @click="navigateToLink(resource.link)"
          >
            <div class="card-image-container">
              <el-image
                :src="resource.imageUrl"
                :alt="resource.title"
                class="card-image"
                lazy
                :loading="getLoadingImage(resource.theme)"
                fit="cover"
              />
              <div class="card-overlay">
                <i class="fas fa-external-link-alt"></i>
              </div>
              <div class="card-badge">
                <i class="fas fa-book-open"></i>
              </div>
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ resource.title }}</h3>
              <p class="card-description">{{ resource.description }}</p>
              <div class="card-meta">
                <div class="meta-item" v-if="resource.author !== '未知'">
                  <i class="fas fa-user-circle"></i>
                  <span>{{ resource.author }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-if="loadingMore" class="loading-more">
          <el-icon :size="20" class="is-loading"><Loading /></el-icon>
          <span>加载更多...</span>
        </div>
        <div v-if="!hasMore && learningResources.length > 0" class="no-more">
          <p>没有更多资源了</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="LearningResources">
import { ElMessageBox, ElMessage, ElImage, ElIcon } from "element-plus";
import { Loading } from "@element-plus/icons-vue";
import useUserStore from "@/store/modules/user";
import { ref, onMounted, onUnmounted } from "vue";
import { listStudentCompetitions } from "@/api/competition";

const userStore = useUserStore();
const loading = ref(false);
const loadingMore = ref(false);
const learningResources = ref([]);
const pageNum = ref(1);
const pageSize = ref(12);
const hasMore = ref(true);
let totalCompetitions = ref([]);
let processedCompetitions = ref([]);

// 导航到学习链接
const navigateToLink = (link) => {
  if (link) {
    window.open(link, "_blank", "noopener,noreferrer");
  } else {
    ElMessage.warning("该学习资源暂无链接");
  }
};

// 处理用户命令
const handleCommand = (command) => {
  if (command === "logout") {
    ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        userStore.logOut().then(() => {
          location.href = "/login";
        });
      })
      .catch(() => {});
  }
};

// 页面加载时的初始化逻辑
onMounted(() => {
  fetchLearningResources();
  window.addEventListener("scroll", handleScroll);
});

onUnmounted(() => {
  window.removeEventListener("scroll", handleScroll);
});

// 滚动加载更多
const handleScroll = () => {
  if (loadingMore.value || loading.value || !hasMore.value) return;

  const scrollTop =
    document.documentElement.scrollTop || document.body.scrollTop;
  const scrollHeight =
    document.documentElement.scrollHeight || document.body.scrollHeight;
  const clientHeight =
    document.documentElement.clientHeight || window.innerHeight;

  if (scrollTop + clientHeight >= scrollHeight - 100) {
    loadMore();
  }
};

// 加载更多数据
const loadMore = async () => {
  if (!hasMore.value) return;

  loadingMore.value = true;
  try {
    const nextPage = pageNum.value + 1;
    await loadPageResources(nextPage);
  } catch (error) {
    console.error("Failed to load more resources:", error);
    ElMessage.error("加载更多资源失败");
  } finally {
    loadingMore.value = false;
  }
};

// 获取学习资源数据
const fetchLearningResources = async () => {
  try {
    loading.value = true;
    learningResources.value = [];
    pageNum.value = 1;
    hasMore.value = true;
    processedCompetitions.value = [];

    // 调用赛事列表API，一次性获取所有数据用于排序
    const response = await listStudentCompetitions(1, 100, {});
    totalCompetitions.value = response.data.list || [];

    // 对竞赛进行排序：有学习资源的排在前面，保持原有顺序
    const sortedCompetitions = totalCompetitions.value.sort((a, b) => {
      const hasResourceA = !!(
        a.learningLink ||
        a.learningImage ||
        a.learningTitle ||
        a.learningDescription
      );
      const hasResourceB = !!(
        b.learningLink ||
        b.learningImage ||
        b.learningTitle ||
        b.learningDescription
      );

      if (hasResourceA && !hasResourceB) return -1;
      if (!hasResourceA && hasResourceB) return 1;
      return 0;
    });

    totalCompetitions.value = sortedCompetitions;

    // 加载第一页数据
    await loadPageResources(1);

    ElMessage.success("学习资源加载成功");
  } catch (error) {
    console.error("Failed to fetch learning resources:", error);
    ElMessage.error("学习资源加载失败");
    // 加载失败时显示示例资源
    learningResources.value = generateExampleResources();
    hasMore.value = false;
  } finally {
    loading.value = false;
  }
};

// 加载指定页的资源
const loadPageResources = async (page) => {
  const startIndex = (page - 1) * pageSize.value;
  const endIndex = startIndex + pageSize.value;

  if (startIndex >= totalCompetitions.value.length) {
    hasMore.value = false;
    return;
  }

  const pageCompetitions = totalCompetitions.value.slice(startIndex, endIndex);

  // 为当前页的竞赛生成学习资源卡片
  const resources = pageCompetitions.map((comp) => {
    // 处理简介
    let description = comp.learningDescription || comp.description;
    if (!description || description === "写简介") {
      description = "暂无简介";
    }

    // 检测竞赛主题
    const theme = detectCompetitionTheme(comp);

    return {
      id: comp.competitionId,
      title: comp.learningTitle || comp.competitionName,
      description: description,
      imageUrl: comp.learningImage || getThemePlaceholderImage(theme),
      link: comp.learningLink,
      author: comp.organizer || "未知",
      theme: theme,
    };
  });

  learningResources.value = [...learningResources.value, ...resources];
  processedCompetitions.value = [
    ...processedCompetitions.value,
    ...pageCompetitions,
  ];
  pageNum.value = page;

  if (endIndex >= totalCompetitions.value.length) {
    hasMore.value = false;
  }
};

// 检测竞赛主题
const detectCompetitionTheme = (competition) => {
  const { competitionName, description } = competition;
  const text = `${competitionName} ${description}`.toLowerCase();

  if (
    text.includes("算法") ||
    text.includes("程序设计") ||
    text.includes("编程竞赛")
  ) {
    return "algorithm";
  }

  if (text.includes("软件") || text.includes("开发") || text.includes("编程")) {
    return "software";
  }

  if (text.includes("创新") || text.includes("创业") || text.includes("商业")) {
    return "innovation";
  }

  if (
    text.includes("机器人") ||
    text.includes("robot") ||
    text.includes("自动化")
  ) {
    return "robot";
  }

  if (
    text.includes("设计") ||
    text.includes("ui") ||
    text.includes("ux") ||
    text.includes("创意")
  ) {
    return "design";
  }

  return "general";
};

// 获取主题占位图
const getThemePlaceholderImage = (theme) => {
  // 使用内联SVG作为占位图，减少外部请求
  const placeholders = {
    algorithm: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23667eea'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E算法设计%3C/text%3E%3C/svg%3E`,
    software: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23764ba2'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E软件开发%3C/text%3E%3C/svg%3E`,
    innovation: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23f093fb'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E创新创业%3C/text%3E%3C/svg%3E`,
    robot: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%234facfe'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E机器人%3C/text%3E%3C/svg%3E`,
    design: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%2343e97b'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E设计%3C/text%3E%3C/svg%3E`,
    general: `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23fa709a'/%3E%3Ctext x='50%25' y='50%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-family='Arial' font-size='24' font-weight='bold'%3E竞赛学习%3C/text%3E%3C/svg%3E`,
  };

  return placeholders[theme] || placeholders.general;
};

// 获取加载中图片
const getLoadingImage = (theme) => {
  // 返回与主题相关的加载中占位图
  const colors = {
    algorithm: "#667eea",
    software: "#764ba2",
    innovation: "#f093fb",
    robot: "#4facfe",
    design: "#43e97b",
    general: "#fa709a",
  };

  const color = colors[theme] || colors.general;

  return `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='300' height='200' viewBox='0 0 300 200'%3E%3Crect width='300' height='200' fill='%23f0f0f0'/%3E%3C/svg%3E`;
};

// 生成示例学习资源
const generateExampleResources = () => {
  return [
    {
      id: "example-1",
      title: "抄到国奖",
      description: "互联网+，挑战杯，三创赛，大创获奖案例直接用",
      imageUrl: getThemePlaceholderImage("innovation"),
      link: "https://example.com/resource1",
      author: "中国国际大学生创新大赛",
      theme: "innovation",
    },
    {
      id: "example-2",
      title: "只用6小时入门智能机器人创意大赛",
      description: "中国高校智能机器人创意大赛入门教程",
      imageUrl: getThemePlaceholderImage("robot"),
      link: "https://example.com/resource2",
      author: "中国高校智能机器人创意大赛组委会",
      theme: "robot",
    },
    {
      id: "example-3",
      title: "睿抗机器人开发者大赛",
      description: "RAICOM睿抗机器人开发者大赛培训入门教程",
      imageUrl: getThemePlaceholderImage("robot"),
      link: "https://example.com/resource3",
      author: "睿抗机器人开发者大赛组委会",
      theme: "robot",
    },
  ];
};
</script>

<style scoped>
:global(html, body) {
  margin: 0;
  padding: 0;
}

.student-page {
  min-height: 100vh;
  background-color: #ffffff;
}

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
  height: 64px;
  gap: 40px;
}
.logo-section {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  font-size: 20px;
  font-weight: 600;
}
.logo-text {
  font-size: 18px;
}
.main-nav {
  display: flex;
  align-items: center;
  gap: 32px;
  flex: 1;
}

.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 0;
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
}
.nav-item:hover,
.nav-item.active {
  color: white;
}

.nav-item.active::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: white;
  border-radius: 2px;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 2px rgba(255, 255, 255, 0.3);
}

.content-container {
  max-width: 1400px;
  margin: 32px auto;
  padding: 0 24px;
}

.content-box {
  background: #ffffff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #e5e7eb;
}

.section-header {
  text-align: center;
  margin-bottom: 32px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f3f4f6;
}

.section-title {
  margin: 0 0 8px 0;
  color: #111827;
  font-size: 32px;
  font-weight: 700;
}

.section-subtitle {
  margin: 0;
  color: #6b7280;
  font-size: 16px;
  font-weight: 400;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
}

.loading-container p {
  margin-top: 16px;
  color: #6b7280;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
  color: #6b7280;
  gap: 8px;
}

.no-more {
  text-align: center;
  padding: 20px 0;
  color: #9ca3af;
}

.learning-resources-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 28px;
}

.learning-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
  border: 1px solid #e5e7eb;
}

.learning-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border-color: #d1d5db;
}

.card-image-container {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: #f9fafb;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.learning-card:hover .card-image {
  transform: scale(1.05);
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
  font-size: 40px;
}

.learning-card:hover .card-overlay {
  opacity: 1;
}

.card-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: white;
  color: #8b5cf6;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-content {
  padding: 20px;
}

.card-title {
  margin: 0 0 12px 0;
  font-size: 20px;
  font-weight: 600;
  color: #111827;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-description {
  margin: 0 0 16px 0;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #9ca3af;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-item i {
  font-size: 14px;
  color: #8b5cf6;
}

.dropdown {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  margin-top: 8px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  padding: 12px;
  min-width: 200px;
  display: none;
  z-index: 1000;
  border: 1px solid #e5e7eb;
}

.dropdown-menu::before {
  content: "";
  position: absolute;
  top: -8px;
  left: 0;
  width: 100%;
  height: 8px;
}

.dropdown:hover .dropdown-menu {
  display: block;
}

.dropdown-menu a {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  color: #4b5563;
  text-decoration: none;
  border-radius: 6px;
  font-size: 13px;
  transition: all 0.2s;
}

.dropdown-menu a:hover {
  background: #f9fafb;
  color: #6366f1;
}
</style>
