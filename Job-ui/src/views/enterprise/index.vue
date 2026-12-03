<template>
  <div class="enterprise-page">
    <header class="enterprise-topbar">
      <div class="enterprise-topbar__inner">
        <router-link to="/enterprise" class="brand">
          <i class="fa fa-building-o"></i>
          <span>开源智学 · 企业端</span>
        </router-link>
        <nav class="top-nav">
          <button
            v-for="item in menuItems"
            :key="item.key"
            :class="{ active: activeMenu === item.key }"
            @click="switchMenu(item.key)"
          >
            {{ item.label }}
          </button>
        </nav>
        <el-dropdown trigger="hover" @command="handleCommand">
          <div class="avatar">
            <i class="fa fa-user"></i>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">企业资料</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <main class="enterprise-shell">
      <section class="content">
        <div v-if="activeMenu === 'dashboard'" class="section">
          <div class="section-head">
            <p>数据看板</p>
            <h1>岗位发布情况与招聘进度</h1>
          </div>
          <div class="metric-grid">
            <div v-for="metric in metrics" :key="metric.label" class="metric-card">
              <span>{{ metric.value }}</span>
              <p>{{ metric.label }}</p>
              <small>{{ metric.tip }}</small>
            </div>
          </div>
          <div class="panel-grid">
            <div class="panel">
              <h2>招聘漏斗</h2>
              <div class="funnel-list">
                <div v-for="item in funnel" :key="item.label" class="funnel-row">
                  <div>
                    <strong>{{ item.label }}</strong>
                    <span>{{ item.value }} 人</span>
                  </div>
                  <el-progress :percentage="item.percent" :stroke-width="10" />
                </div>
              </div>
            </div>
            <div class="panel">
              <h2>岗位热度</h2>
              <div class="job-rank">
                <div v-for="job in hotJobs" :key="job.name" class="rank-row">
                  <span>{{ job.name }}</span>
                  <strong>{{ job.count }}</strong>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="activeMenu === 'publish'" class="section">
          <div class="section-head">
            <p>发布岗位</p>
            <h1>录入岗位 JD 与招聘要求</h1>
          </div>
          <div class="panel">
            <el-form label-position="top" class="job-form">
              <div class="form-grid">
                <el-form-item label="岗位名称">
                  <el-input v-model="jobForm.name" placeholder="例如：数据分析师" />
                </el-form-item>
                <el-form-item label="工作城市">
                  <el-input v-model="jobForm.city" placeholder="例如：杭州" />
                </el-form-item>
                <el-form-item label="薪资范围">
                  <el-input v-model="jobForm.salary" placeholder="例如：12-18K" />
                </el-form-item>
                <el-form-item label="招聘人数">
                  <el-input-number v-model="jobForm.count" :min="1" style="width: 100%" />
                </el-form-item>
              </div>
              <el-form-item label="岗位描述">
                <el-input v-model="jobForm.desc" type="textarea" :rows="4" placeholder="填写岗位职责、技能要求和加分项" />
              </el-form-item>
            </el-form>
            <el-button type="primary" @click="publishJob">发布岗位</el-button>
          </div>
        </div>

        <div v-if="activeMenu === 'optimize'" class="section">
          <div class="section-head">
            <p>智能优化岗位</p>
            <h1>结合社会热点数据与趋势优化岗位信息</h1>
          </div>
          <div class="panel-grid">
            <div class="panel">
              <h2>热点趋势</h2>
              <div class="trend-list">
                <span v-for="trend in trends" :key="trend">{{ trend }}</span>
              </div>
            </div>
            <div class="panel">
              <h2>优化建议</h2>
              <ul class="suggestion-list">
                <li v-for="item in suggestions" :key="item">{{ item }}</li>
              </ul>
              <el-button type="primary" @click="optimizeJob">一键生成优化版 JD</el-button>
            </div>
          </div>
        </div>

        <div v-if="activeMenu === 'talent'" class="section">
          <div class="section-head">
            <p>知识图谱（人才画像）</p>
            <h1>查看求职者个人画像和能力标签</h1>
          </div>
          <div class="panel talent-panel">
            <div class="talent-profile">
              <div class="profile-avatar">候</div>
              <h2>李明 · 数据分析方向</h2>
              <p>简历关键词覆盖 82%，业务分析能力突出，建议补强可视化作品集。</p>
            </div>
            <div class="talent-graph">
              <span v-for="node in graphNodes" :key="node">{{ node }}</span>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import useUserStore from "@/store/modules/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();

const menuItems = [
  { key: "publish", label: "发布岗位", icon: "fa fa-plus-square-o" },
  { key: "optimize", label: "智能优化岗位", icon: "fa fa-magic" },
  { key: "talent", label: "知识图谱（人才画像）", icon: "fa fa-sitemap" },
  { key: "dashboard", label: "数据看板", icon: "fa fa-line-chart" },
];

const activeMenu = ref(route.query.menu || "dashboard");

const metrics = [
  { label: "已发布岗位", value: "18", tip: "本周新增 4 个" },
  { label: "收到简历", value: "246", tip: "较上周提升 16%" },
  { label: "进入面试", value: "42", tip: "平均匹配分 86" },
  { label: "待筛选", value: "67", tip: "建议优先处理高分简历" },
];

const funnel = [
  { label: "收到简历", value: 246, percent: 100 },
  { label: "智能推荐", value: 132, percent: 68 },
  { label: "人工复核", value: 67, percent: 42 },
  { label: "面试邀约", value: 42, percent: 28 },
];

const hotJobs = [
  { name: "数据分析师", count: 86 },
  { name: "AI 产品助理", count: 72 },
  { name: "Java 开发工程师", count: 58 },
  { name: "前端开发工程师", count: 41 },
];

const trends = ["AIGC 应用", "数据治理", "智能制造", "低代码平台", "数字化运营"];
const suggestions = [
  "补充 AIGC 工具使用场景，提升岗位对新兴能力的覆盖。",
  "把岗位职责拆成业务指标、数据链路、协作对象三类，降低理解成本。",
  "增加成长路径与作品集要求，便于系统筛选可迁移能力。",
];

const candidates = [
  { name: "李明", intent: "数据分析师", school: "软件工程", score: 94, tags: ["SQL", "Python", "指标体系"] },
  { name: "王静", intent: "AI 产品助理", school: "信息管理", score: 89, tags: ["需求分析", "原型设计", "AIGC"] },
  { name: "陈阳", intent: "前端开发", school: "计算机科学", score: 86, tags: ["Vue", "TypeScript", "组件化"] },
];

const graphNodes = ["技能标签", "项目经历", "岗位意向", "性格倾向", "题库表现", "面试反馈", "学习计划"];

const jobForm = reactive({
  name: "",
  city: "",
  salary: "",
  count: 1,
  desc: "",
});

const switchMenu = (key) => {
  activeMenu.value = key;
  router.replace({ path: "/enterprise", query: { menu: key } });
};

const publishJob = () => {
  if (!jobForm.name) {
    ElMessage.warning("请先填写岗位名称");
    return;
  }
  ElMessage.success("岗位已提交，等待后端接口接入");
};

const optimizeJob = () => {
  ElMessage.success("已生成岗位优化建议");
};

const handleCommand = (command) => {
  if (command === "profile") {
    router.push("/enterprise/profile");
    return;
  }
  if (command === "logout") {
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
  }
};
</script>

<style scoped>
.enterprise-page {
  min-height: 100vh;
  background: #f4f7fb;
  color: #132238;
}

.enterprise-topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #0f172a;
  color: #ffffff;
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.16);
}

.enterprise-topbar__inner {
  max-width: 1440px;
  height: 72px;
  margin: 0 auto;
  padding: 0 22px;
  display: flex;
  align-items: center;
  gap: 18px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: #ffffff;
  text-decoration: none;
  font-size: 18px;
  font-weight: 800;
  white-space: nowrap;
}

.brand i {
  color: #67e8f9;
}

.top-nav {
  flex: 1;
  display: flex;
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
}

.top-nav::-webkit-scrollbar {
  display: none;
}

.top-nav button,
.side-nav button {
  border: 0;
  cursor: pointer;
  font: inherit;
}

.top-nav button {
  flex: 0 0 auto;
  padding: 10px 12px;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 255, 255, 0.78);
  font-weight: 700;
}

.top-nav button:hover,
.top-nav button.active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.13);
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #1f2937;
  border: 1px solid rgba(255, 255, 255, 0.25);
  cursor: pointer;
}

.enterprise-shell {
  max-width: 1440px;
  margin: 0 auto;
  padding: 22px;
}

.content {
  width: 100%;
}

.section-head {
  margin-bottom: 18px;
}

.section-head p {
  margin: 0 0 8px;
  color: #0891b2;
  font-weight: 900;
}

.section-head h1 {
  margin: 0;
  color: #132238;
  font-size: 32px;
}

.metric-grid,
.panel-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.panel-grid {
  grid-template-columns: 1.2fr 0.8fr;
}

.metric-card,
.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 22px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.metric-card span {
  color: #0e7490;
  font-size: 34px;
  font-weight: 900;
}

.metric-card p,
.metric-card small,
.panel p,
.funnel-row span,
.talent-profile p {
  color: #64748b;
  line-height: 1.7;
}

.metric-card p {
  margin: 8px 0 2px;
  font-weight: 800;
}

.panel h2,
.candidate-card h2 {
  margin: 0 0 16px;
  color: #132238;
}

.funnel-list,
.job-rank,
.candidate-list {
  display: grid;
  gap: 14px;
}

.funnel-row div,
.rank-row,
.candidate-card,
.match-card__top {
  display: flex;
  justify-content: space-between;
  gap: 14px;
}

.rank-row,
.candidate-card {
  align-items: center;
  border-radius: 8px;
  background: #f8fafc;
  padding: 16px;
}

.rank-row strong,
.candidate-card strong {
  color: #0f766e;
  font-size: 26px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.trend-list,
.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.trend-list span,
.tag-list span,
.talent-graph span {
  border-radius: 999px;
  background: #ecfeff;
  color: #0e7490;
  padding: 8px 12px;
  font-weight: 800;
}

.suggestion-list {
  margin: 0 0 18px;
  padding-left: 18px;
  color: #475569;
  line-height: 1.8;
}

.candidate-card h2 {
  margin-bottom: 4px;
}

.talent-panel {
  display: grid;
  grid-template-columns: 0.8fr 1.2fr;
  gap: 20px;
  align-items: center;
}

.talent-profile {
  text-align: center;
}

.profile-avatar {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0e7490;
  color: #ffffff;
  font-size: 34px;
  font-weight: 900;
}

.talent-graph {
  min-height: 280px;
  border-radius: 8px;
  background: radial-gradient(circle at center, #ecfeff 0%, #f8fafc 68%);
  display: flex;
  align-items: center;
  justify-content: center;
  align-content: center;
  flex-wrap: wrap;
  gap: 14px;
  padding: 22px;
}

@media (max-width: 1100px) {
  .enterprise-shell {
    grid-template-columns: 1fr;
  }

  .side-nav {
    display: none;
  }

  .metric-grid,
  .form-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .enterprise-topbar__inner {
    gap: 12px;
  }

  .brand span {
    font-size: 15px;
  }

  .panel-grid,
  .talent-panel,
  .metric-grid,
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>