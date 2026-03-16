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

    <div class="content-box">
      <div class="page-header">
        <h1>材料优化</h1>
      </div>
      <div class="card-container">
        <!-- Word 优化卡片 -->
        <div class="optim-card word-card" @click="handleWordOptimize">
          <div
            class="card-icon word-icon"
            v-if="!showWordUpload || activeCard !== 'word'"
          >
            <div class="word-logo">Word</div>
          </div>
          <h3>Word优化</h3>
          <div
            class="upload-area"
            v-if="showWordUpload && activeCard === 'word'"
          >
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              accept=".docx"
              :limit="1"
              :file-list="fileList"
            >
              <el-button type="primary">上传Word文件</el-button>
            </el-upload>
            <el-button
              type="success"
              :loading="optimLoading"
              @click="startWordOptimize"
              :disabled="!selectedFile"
            >
              开始优化
            </el-button>
          </div>
        </div>

        <!-- PPT 优化卡片 -->
        <div class="optim-card ppt-card" @click="handlePptOptimize">
          <div
            class="card-icon ppt-icon"
            v-if="!showPptUpload || activeCard !== 'ppt'"
          >
            <div class="ppt-logo">PPT</div>
          </div>
          <h3>PPT优化</h3>
          <div class="upload-area" v-if="showPptUpload && activeCard === 'ppt'">
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              accept=".pptx"
              :limit="1"
              :file-list="fileList"
            >
              <el-button type="primary">上传PPT文件</el-button>
            </el-upload>
            <el-button
              type="success"
              :loading="optimLoading"
              @click="startPptOptimize"
              :disabled="!selectedFile"
            >
              开始优化
            </el-button>
          </div>
        </div>
      </div>

      <!-- 结果展示 -->
      <div v-if="optimResult.docUrl || optimResult.pptUrl" class="result-box">
        <h4>✅ 优化完成</h4>
        <div class="result-links">
          <a
            v-if="optimResult.docUrl"
            :href="optimResult.docUrl"
            target="_blank"
            class="download-link word-link"
          >
            <i class="fa fa-download"></i> 下载优化后的Word
          </a>
          <a
            v-if="optimResult.pptUrl"
            :href="optimResult.pptUrl"
            target="_blank"
            class="download-link ppt-link"
          >
            <i class="fa fa-download"></i> 下载优化后的PPT
          </a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="MaterialOptimization">
import { ref, reactive } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import useUserStore from "@/store/modules/user";
import axios from "axios";

const userStore = useUserStore();

// Coze 配置（已填好你的信息）
const COZE_CONFIG = {
  API_TOKEN:
    "pat_Cf6QOkQ2vP1DRy2oV5VqCSjiVXiy59j5snf1DJ7PEgZHbmjJi7Oa6hAa89VQirFX",
  WORKFLOW_ID: "7617000212753760310",
  UPLOAD_URL: "https://api.coze.cn/v1/files/upload",
  WORKFLOW_URL: "https://api.coze.cn/v1/workflow/run",
};

// 响应式数据
const showWordUpload = ref(false);
const showPptUpload = ref(false);
const activeCard = ref("");
const optimLoading = ref(false);
const selectedFile = ref(null);
const fileList = ref([]);
const optimResult = reactive({ docUrl: "", pptUrl: "" });

// 卡片切换
function handleWordOptimize() {
  showWordUpload.value = true;
  showPptUpload.value = false;
  activeCard.value = "word";
  selectedFile.value = null;
  fileList.value = [];
}
function handlePptOptimize() {
  showPptUpload.value = true;
  showWordUpload.value = false;
  activeCard.value = "ppt";
  selectedFile.value = null;
  fileList.value = [];
}

// 文件选择
function handleFileChange(uploadFile) {
  selectedFile.value = uploadFile.raw;
  fileList.value = [uploadFile];
  ElMessage.success(`已选择：${uploadFile.name}`);
}

// ------------------------------
// 核心函数：上传文件到Coze获取file_id
// ------------------------------
async function uploadFileToCoze(file) {
  try {
    const formData = new FormData();
    formData.append("file", file);

    const res = await axios.post(COZE_CONFIG.UPLOAD_URL, formData, {
      headers: {
        Authorization: `Bearer ${COZE_CONFIG.API_TOKEN}`,
        "Content-Type": "multipart/form-data",
      },
    });

    if (res.data.code === 0 && res.data.data?.id) {
      return res.data.data.id; // 返回file_id
    } else {
      throw new Error(`文件上传失败：${res.data.msg || "未知错误"}`);
    }
  } catch (e) {
    console.error("文件上传到Coze失败：", e);
    throw e; // 抛出错误让上层处理
  }
}

// ------------------------------
// Word 优化（上传文件+调用工作流）
// ------------------------------
async function startWordOptimize() {
  // 前置校验
  if (!selectedFile.value) {
    return ElMessage.warning("请先上传Word文件");
  }
  if (!selectedFile.value.name.endsWith(".docx")) {
    return ElMessage.warning("仅支持.docx格式的Word文件");
  }

  optimLoading.value = true;
  try {
    // 1. 上传文件到Coze，获取file_id
    ElMessage.info("正在上传文件到Coze...");
    const fileId = await uploadFileToCoze(selectedFile.value);

    // 2. 调用Coze工作流（核心修复：文件参数格式 {file_id: xxx}）
    ElMessage.info("正在调用优化工作流...");
    const res = await axios({
      method: "post",
      url: COZE_CONFIG.WORKFLOW_URL,
      headers: {
        Authorization: `Bearer ${COZE_CONFIG.API_TOKEN}`,
        "Content-Type": "application/json",
      },
      data: {
        workflow_id: COZE_CONFIG.WORKFLOW_ID,
        parameters: {
          doc: { file_id: fileId }, // ✅ 正确的文件参数格式
        },
        response_format: "json",
      },
    });

    // 3. 处理响应结果
    console.log("Word优化响应：", res.data);
    if (res.data.code === 0 && res.data.data) {
      const resultData = JSON.parse(res.data.data); // 解析字符串为JSON对象
      optimResult.docUrl = resultData.doc_file_url || "";
      if (optimResult.docUrl) {
        ElMessage.success("Word 优化完成！");
      } else {
        ElMessage.warning("Word优化成功，但未返回下载链接");
      }
    } else {
      ElMessage.error(`Word优化失败：${res.data.msg || "未知错误"}`);
    }
  } catch (e) {
    // 详细错误提示
    console.error("Word优化报错详情：", e);
    let errorMsg = "Word优化失败";
    if (e.response) {
      errorMsg += `：${e.response.status} - ${JSON.stringify(e.response.data)}`;
    } else if (e.message) {
      errorMsg += `：${e.message}`;
    }
    ElMessage.error(errorMsg);
  } finally {
    optimLoading.value = false;
  }
}

// ------------------------------
// PPT 优化（上传文件+调用工作流）
// ------------------------------
async function startPptOptimize() {
  // 前置校验
  if (!selectedFile.value) {
    return ElMessage.warning("请先上传PPT文件");
  }
  if (!selectedFile.value.name.endsWith(".pptx")) {
    return ElMessage.warning("仅支持.pptx格式的PPT文件");
  }

  optimLoading.value = true;
  try {
    // 1. 上传文件到Coze，获取file_id
    ElMessage.info("正在上传文件到Coze...");
    const fileId = await uploadFileToCoze(selectedFile.value);

    // 2. 调用Coze工作流（核心修复：文件参数格式 {file_id: xxx}）
    ElMessage.info("正在调用优化工作流...");
    const res = await axios({
      method: "post",
      url: COZE_CONFIG.WORKFLOW_URL,
      headers: {
        Authorization: `Bearer ${COZE_CONFIG.API_TOKEN}`,
        "Content-Type": "application/json",
      },
      data: {
        workflow_id: COZE_CONFIG.WORKFLOW_ID,
        parameters: {
          ppt: { file_id: fileId }, // ✅ 正确的文件参数格式
        },
        response_format: "json",
      },
    });

    // 3. 处理响应结果
    console.log("PPT优化响应：", res.data);
    if (res.data.code === 0 && res.data.data) {
      const resultData = JSON.parse(res.data.data);
      optimResult.pptUrl = res.data.data.ppt_file_url || "";
      if (optimResult.pptUrl) {
        ElMessage.success("PPT 优化完成！");
      } else {
        ElMessage.warning("PPT优化成功，但未返回下载链接");
      }
    } else {
      ElMessage.error(`PPT优化失败：${res.data.msg || "未知错误"}`);
    }
  } catch (e) {
    // 详细错误提示
    console.error("PPT优化报错详情：", e);
    let errorMsg = "PPT优化失败";
    if (e.response) {
      errorMsg += `：${e.response.status} - ${JSON.stringify(e.response.data)}`;
    } else if (e.message) {
      errorMsg += `：${e.message}`;
    }
    ElMessage.error(errorMsg);
  } finally {
    optimLoading.value = false;
  }
}

// 退出登录逻辑
function handleCommand(command) {
  if (command === "logout") {
    ElMessageBox.confirm("确定退出登录？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => {
        userStore.logOut().then(() => (location.href = "/login"));
      })
      .catch(() => {});
  }
}
</script>

<style scoped>
/* 样式部分完全保留你的原有代码，无修改 */
.student-page {
  min-height: 100vh;
  background-color: white;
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
.content-box {
  max-width: 1400px;
  margin: 24px auto;
  padding: 24px;
  background: white;
  min-height: calc(100vh - 112px);
  border-radius: 16px;
  box-shadow:
    0 4px 20px rgba(0, 0, 0, 0.12),
    0 2px 8px rgba(0, 0, 0, 0.08);
  position: relative;
  overflow: hidden;
}

.page-header {
  text-align: center;
  margin-bottom: 60px;
  padding-top: 40px;
}
.page-header h1 {
  color: #333;
  font-size: 48px;
  font-weight: 700;
  margin: 0;
  font-family: "Microsoft YaHei", sans-serif;
  letter-spacing: 2px;
}
.card-container {
  display: flex;
  gap: 100px;
  justify-content: center;
  flex-wrap: wrap;
  margin-top: 40px;
}
.optim-card {
  width: 420px;
  height: 420px;
  background: white;
  border-radius: 24px;
  padding: 60px 32px;
  text-align: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.12),
    0 4px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid #e2e8f0;
  position: relative;
  overflow: hidden;
  background: linear-gradient(145deg, #ffffff, #f8f9fa);
  transform-style: preserve-3d;
  perspective: 1000px;
}

.optim-card::before {
  content: "";
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    45deg,
    transparent,
    rgba(255, 255, 255, 0.2),
    transparent
  );
  transform: rotate(45deg);
  animation: shine 6s linear infinite;
  opacity: 0;
  transition: opacity 0.3s;
}
.optim-card:hover::before {
  opacity: 1;
}
@keyframes shine {
  0% {
    transform: translateX(-100%) rotate(45deg);
  }
  100% {
    transform: translateX(100%) rotate(45deg);
  }
}
.optim-card:hover {
  transform: translateY(-12px) scale(1.02);
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.15);
  border-color: transparent;
}
.word-card {
  background: white;
  border: 3px solid #2b579a;
  box-shadow: 0 8px 24px rgba(43, 87, 154, 0.15);
}
.word-card:hover {
  background: #f8faff;
  box-shadow: 0 12px 32px rgba(43, 87, 154, 0.25);
}
.ppt-card {
  background: white;
  border: 3px solid #d24726;
  box-shadow: 0 8px 24px rgba(210, 71, 38, 0.15);
}
.ppt-card:hover {
  background: #fff8f0;
  box-shadow: 0 12px 32px rgba(210, 71, 38, 0.25);
}
.card-icon {
  width: 120px;
  height: 80px;
  margin: 0 auto 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition:
    transform 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275),
    box-shadow 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  user-select: none;
  pointer-events: none;
  position: relative;
  z-index: 1;
}
.card-icon:hover {
  transform: scale(1.1);
}
.word-icon {
  background: #2b579a;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(43, 87, 154, 0.3);
}
.ppt-icon {
  background: #d24726;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(210, 71, 38, 0.3);
}
.word-logo {
  color: white;
  font-size: 32px;
  font-weight: bold;
  font-family: "Microsoft YaHei", sans-serif;
  padding: 16px 24px;
}
.ppt-logo {
  color: white;
  font-size: 32px;
  font-weight: bold;
  font-family: "Microsoft YaHei", sans-serif;
  padding: 16px 24px;
}
.optim-card h3 {
  font-size: 38px;
  font-weight: 700;
  color: #333;
  margin: 0 0 36px;
  font-family: "Microsoft YaHei", sans-serif;
  text-shadow: 0 3px 6px rgba(0, 0, 0, 0.1);
  transition:
    transform 0.3s,
    color 0.3s;
  position: relative;
  z-index: 1;
}
.optim-card:hover h3 {
  transform: translateY(-4px);
  color: #2b579a;
}
.ppt-card:hover h3 {
  color: #d24726;
}
.upload-area {
  margin-top: 36px;
  padding-top: 36px;
  border-top: 2px solid rgba(0, 0, 0, 0.1);
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  transition: all 0.3s;
  opacity: 0;
  transform: translateY(20px);
  animation: fadeInUp 0.5s ease forwards;
}
@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.upload-area .el-button {
  padding: 14px 28px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  box-shadow:
    0 6px 16px rgba(0, 0, 0, 0.12),
    0 3px 8px rgba(0, 0, 0, 0.08);
  border: none;
  position: relative;
  overflow: hidden;
  transform-style: preserve-3d;
  perspective: 1000px;
}
.upload-area .el-button:hover {
  transform: translateY(-4px) scale(1.05);
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.18),
    0 4px 12px rgba(0, 0, 0, 0.12);
}
.upload-area .el-button:active {
  transform: translateY(-2px) scale(0.98);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.upload-area .el-button--primary {
  background: linear-gradient(135deg, #2b579a 0%, #1e40af 100%);
}
.upload-area .el-button--primary:hover {
  background: linear-gradient(135deg, #1e40af 0%, #1e3a8a 100%);
}
.upload-area .el-button--success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}
.upload-area .el-button--success:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
}
.result-box {
  margin-top: 80px;
  padding: 40px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 20px;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  border: 2px solid #e2e8f0;
  text-align: center;
  transition: all 0.3s;
  animation: slideInUp 0.6s ease;
}
@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.result-box h4 {
  margin: 0 0 32px;
  color: #333;
  font-size: 28px;
  font-weight: 700;
  text-align: center;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
.result-links {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
  justify-content: center;
}
.download-link {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 16px 32px;
  color: white;
  text-decoration: none;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  font-weight: 600;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
  font-size: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
}
.download-link:hover {
  transform: translateY(-4px) scale(1.05);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
}
.word-link {
  background: linear-gradient(135deg, #2b579a 0%, #1e40af 100%);
}
.word-link:hover {
  background: linear-gradient(135deg, #1e40af 0%, #1e3a8a 100%);
}
.ppt-link {
  background: linear-gradient(135deg, #d24726 0%, #b45309 100%);
}
.ppt-link:hover {
  background: linear-gradient(135deg, #b45309 0%, #92400e 100%);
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
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 12px;
  min-width: 200px;
  display: none;
  z-index: 1000;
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
  padding: 8px 12px;
  color: #4b5563;
  text-decoration: none;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s;
}
.dropdown-menu a:hover {
  background: #f3f4f6;
  color: #6366f1;
}
</style>
