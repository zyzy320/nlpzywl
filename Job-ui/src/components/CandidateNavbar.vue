<template>
  <header class="candidate-navbar">
    <div class="navbar-row">
      <router-link to="/candidate" class="brand" title="返回求职者首页">
        <i class="fas fa-briefcase brand-icon"></i>
        <b>职引未来 · 求职者端</b>
      </router-link>
      <nav class="feature-nav" aria-label="求职功能导航">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path" class="nav-item" active-class="active">
          {{ item.label }}
        </router-link>
      </nav>
      <router-link to="/candidate-center/profile" class="profile-link">个人中心</router-link>
      <el-dropdown trigger="click" @command="handleCommand">
        <button class="avatar" aria-label="用户菜单"><i class="fas fa-user"></i><span class="online-dot"></span></button>
        <template #dropdown><el-dropdown-menu><el-dropdown-item command="profile">个人中心</el-dropdown-item><el-dropdown-item command="logout" divided>退出登录</el-dropdown-item></el-dropdown-menu></template>
      </el-dropdown>
    </div>
  </header>
</template>
<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import useUserStore from '@/store/modules/user'
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const avatarLoadError = ref(false)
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
  if (command === 'profile') router.push('/candidate-center/profile')
  if (command === 'logout') {
    ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
      .then(() => userStore.logOut())
      .then(() => {
        router.push('/login')
      })
      .catch(() => {});
  }
};
</script>
<style scoped>
.candidate-navbar{position:sticky;top:0;z-index:100;background:#17677d;box-shadow:0 3px 14px rgba(15,50,66,.2);color:#fff}.navbar-row{height:72px;max-width:1560px;margin:auto;padding:0 24px;display:flex;align-items:center;gap:22px}.brand{display:flex;align-items:center;gap:11px;color:#fff;text-decoration:none;white-space:nowrap}.brand-icon{color:#67e8f9;font-size:25px}.brand b{font-size:19px;font-weight:800}.feature-nav{display:flex;align-items:center;gap:5px;flex:1;min-width:0;overflow-x:auto;scrollbar-width:none}.feature-nav::-webkit-scrollbar{display:none}.nav-item{flex:0 0 auto;padding:11px 13px;border-radius:9px;color:#fff;text-decoration:none;font-size:14px;font-weight:700;white-space:nowrap;transition:background .2s}.nav-item:hover,.nav-item.active{background:rgba(255,255,255,.17);color:#fff}.profile-link{flex:0 0 auto;color:#fff;text-decoration:none;font-size:14px;font-weight:700;padding:9px 10px;border-radius:8px}.profile-link:hover{background:rgba(255,255,255,.17)}.avatar{position:relative;width:43px;height:43px;border-radius:50%;border:3px solid rgba(255,255,255,.75);background:#e6f7f8;color:#17677d;display:grid;place-items:center;cursor:pointer;font-size:18px;box-shadow:0 3px 10px rgba(0,0,0,.15)}.online-dot{position:absolute;right:-1px;bottom:0;width:11px;height:11px;border-radius:50%;background:#22c55e;border:2px solid #17677d}@media(max-width:1000px){.navbar-row{padding:0 14px;gap:12px}.brand b{font-size:16px}.nav-item{padding:10px;font-size:13px}.profile-link{display:none}}
</style>
