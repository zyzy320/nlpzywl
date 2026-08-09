<template>
  <div class="ent-page job-detail-page">
    <el-skeleton v-if="loading" class="detail-skeleton" :rows="10" animated />

    <template v-else-if="job">
      <section class="job-hero">
        <div class="hero-orb hero-orb--one"></div>
        <div class="hero-orb hero-orb--two"></div>
        <button class="back-btn" type="button" @click="router.back()">
          <i class="fas fa-arrow-left"></i> 返回岗位列表
        </button>
        <div class="hero-main">
          <div>
            <div class="hero-tags">
              <span class="status-pill" :class="`status-pill--${job.status}`"><i></i>{{ statusText(job.status) }}</span>
              <span>{{ job.department }}</span>
              <span>{{ job.level }}</span>
            </div>
            <h1>{{ job.name }}</h1>
            <p>{{ job.intro || job.description || standard?.description || `面向${job.department}核心业务，负责关键项目建设与持续优化，推动团队高质量交付。` }}</p>
            <div class="hero-meta">
              <span><i class="fas fa-location-dot"></i>{{ job.city }}</span>
              <span><i class="fas fa-briefcase"></i>{{ job.experience }}</span>
              <span><i class="fas fa-graduation-cap"></i>{{ job.education }}</span>
              <span><i class="fas fa-users"></i>招聘 {{ job.headcount }} 人</span>
            </div>
          </div>
          <div class="hero-actions">
            <el-button
              v-if="job.status === 'draft' || job.status === 'paused' || job.status === 'closed'"
              class="hero-btn hero-btn--light"
              @click="changeStatus('publish')"
            ><i class="fas fa-paper-plane"></i>{{ job.status === 'closed' ? '重新发布' : '发布岗位' }}</el-button>
            <el-button v-if="job.status === 'recruiting'" class="hero-btn hero-btn--light" @click="changeStatus('pause')">
              <i class="fas fa-pause"></i>暂停招聘
            </el-button>
            <el-button class="hero-btn hero-btn--ghost" @click="goOptimize"><i class="fas fa-wand-magic-sparkles"></i>智能优化</el-button>
            <el-button class="hero-btn hero-btn--primary" @click="viewCandidates"><i class="fas fa-user-group"></i>查看候选人</el-button>
          </div>
        </div>
      </section>

      <div class="metric-strip">
        <article>
          <i class="fas fa-money-bill-trend-up"></i>
          <div><small>薪资范围</small><strong>{{ job.salary }}</strong></div>
        </article>
        <article>
          <i class="fas fa-file-circle-check"></i>
          <div><small>收到简历</small><strong>{{ job.applicants || 0 }}<em> 份</em></strong></div>
        </article>
        <article>
          <i class="fas fa-chart-line"></i>
          <div><small>平均匹配度</small><strong>{{ job.avgMatch || 0 }}<em>%</em></strong></div>
        </article>
        <article>
          <i class="fas fa-clock-rotate-left"></i>
          <div><small>最近更新</small><strong>{{ job.updatedAt || '刚刚' }}</strong></div>
        </article>
      </div>

      <div class="detail-layout">
        <main class="detail-content">
          <section class="info-section info-section--intro">
            <header><span><i class="fas fa-file-lines"></i></span><div><small>ABOUT THE ROLE</small><h2>岗位介绍</h2></div></header>
            <p class="intro-copy">{{ standard?.description || `负责${job.department}相关系统与产品的设计、建设和持续优化，参与核心业务模块落地，以专业能力保障项目质量和交付效率。` }}</p>
          </section>

          <section class="info-section info-section--duties">
            <header><span><i class="fas fa-list-check"></i></span><div><small>RESPONSIBILITIES</small><h2>岗位职责</h2></div></header>
            <ol class="number-list">
              <li v-for="(item, index) in responsibilities" :key="index"><b>{{ String(index + 1).padStart(2, '0') }}</b><span>{{ item }}</span></li>
            </ol>
          </section>

          <section class="info-section info-section--requirements">
            <header><span><i class="fas fa-clipboard-check"></i></span><div><small>REQUIREMENTS</small><h2>任职要求</h2></div></header>
            <ul class="requirement-list">
              <li v-for="item in requirements" :key="item"><i class="fas fa-check"></i><span>{{ item }}</span></li>
            </ul>
          </section>

          <section class="info-section info-section--skills">
            <header><span><i class="fas fa-bolt"></i></span><div><small>CORE SKILLS</small><h2>核心技能</h2></div></header>
            <div class="skill-grid">
              <article v-for="skill in requiredSkills" :key="skill.name">
                <div><b>{{ skill.name }}</b><span>{{ skill.level }}</span></div>
                <div class="skill-track"><i :style="{ width: `${skill.weight}%` }"></i></div>
                <small>岗位权重 {{ skill.weight }}%</small>
              </article>
            </div>
            <div v-if="preferredSkills.length" class="bonus-skills">
              <b>加分技能</b>
              <span v-for="skill in preferredSkills" :key="skill.name">{{ skill.name }}</span>
            </div>
          </section>

          <section v-if="standard?.versions?.length" class="info-section info-section--history">
            <header><span><i class="fas fa-code-branch"></i></span><div><small>VERSION HISTORY</small><h2>版本记录</h2></div></header>
            <div class="version-list">
              <article v-for="(version, index) in [...standard.versions].reverse()" :key="version.version">
                <i></i><div><b>v{{ version.version }} <em v-if="index === 0">当前版本</em></b><p>{{ version.note }}</p></div><time>{{ version.date }}</time>
              </article>
            </div>
          </section>
        </main>

        <aside class="detail-aside">
          <section>
            <div class="aside-title"><i class="fas fa-gauge-high"></i><h3>招聘概览</h3></div>
            <div class="match-gauge" :style="{ '--score': `${job.avgMatch || 0}%` }">
              <div><strong>{{ job.avgMatch || 0 }}%</strong><span>候选人平均匹配</span></div>
            </div>
            <div class="aside-data"><span>岗位状态<b>{{ statusText(job.status) }}</b></span><span>岗位来源<b>{{ sourceLabel }}</b></span><span>能力标准<b>{{ standard ? '已关联' : '待关联' }}</b></span></div>
            <el-button type="primary" class="aside-primary" @click="viewCandidates">进入候选人库</el-button>
          </section>
          <section>
            <div class="aside-title"><i class="fas fa-lightbulb"></i><h3>招聘建议</h3></div>
            <p>优先关注核心技能匹配度达到 80% 以上的候选人，并结合项目经历判断实际交付能力。</p>
            <button type="button" class="text-action" @click="goOptimize">使用 AI 优化岗位描述 <i class="fas fa-arrow-right"></i></button>
          </section>
        </aside>
      </div>
    </template>

    <el-empty v-else class="detail-empty" description="岗位不存在" />
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { getEnterpriseJobDetail, updateJobStatus } from "@/api/enterprise/jobs";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const job = ref(null);
const standard = ref(null);

const statusText = (s) => ({ draft: "草稿", recruiting: "招聘中", paused: "已暂停", closed: "已关闭" }[s] || s);
const sourceLabel = computed(() =>
  ({ manual: "手动创建", optimization: "AI 智能优化", emerging: "新兴岗位采用" }[job.value?.sourceType] || "企业岗位")
);
const responsibilities = computed(() =>
  job.value?.responsibilities?.length
    ? job.value.responsibilities
    : standard.value?.responsibilities?.length
    ? standard.value.responsibilities
    : [
        `负责${job.value?.department || "业务团队"}核心项目的设计、开发与持续维护`,
        "参与需求分析和技术方案评审，保障方案可落地、可扩展",
        "推动代码质量、交付效率和系统稳定性的持续提升",
        "协同产品、测试及相关团队完成项目上线与复盘",
      ]
);
const requirements = computed(() =>
  job.value?.requirements?.length
    ? job.value.requirements
    : [
        `${job.value?.education || "本科"}及以上学历，计算机或相关专业优先`,
        `具备 ${job.value?.experience || "相关"}工作经验和完整项目实践`,
        `熟练掌握 ${(job.value?.skills || []).slice(0, 4).join("、") || "岗位相关核心技能"}`,
        "具备良好的问题拆解、跨团队协作与沟通表达能力",
      ]
);
const requiredSkills = computed(() =>
  job.value?.requiredSkills?.length
    ? job.value.requiredSkills.map((skill, index) =>
        typeof skill === "string"
          ? { name: skill, level: index < 2 ? "熟练" : "掌握", weight: Math.max(60, 92 - index * 7) }
          : skill
      )
    : standard.value?.requiredSkills?.length
    ? standard.value.requiredSkills
    : (job.value?.skills || []).map((name, index) => ({
        name,
        level: index < 2 ? "熟练" : "掌握",
        weight: Math.max(60, 92 - index * 7),
      }))
);
const preferredSkills = computed(() =>
  job.value?.preferredSkills?.length ? job.value.preferredSkills : standard.value?.preferredSkills || []
);

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getEnterpriseJobDetail(route.params.id);
    job.value = res.job;
    standard.value = res.standard;
  } finally {
    loading.value = false;
  }
};

const changeStatus = async (action) => {
  await updateJobStatus(job.value.id, action);
  job.value.status = action === "publish" ? "recruiting" : "paused";
  ElMessage.success(action === "publish" ? "已发布" : "已暂停");
};

const goOptimize = () =>
  router.push({
    path: "/enterprise/jobs",
    query: { workbench: "optimization", focus: job.value?.id },
  });
const viewCandidates = () => router.push({ path: "/enterprise/talent", query: { job: job.value.name } });

onMounted(loadData);
</script>

<style scoped lang="scss">
.job-detail-page {
  min-height: 100vh;
  padding-bottom: 48px;
  background:
    radial-gradient(circle at 96% 10%, rgba(19, 194, 194, 0.08), transparent 24%),
    #f3f7f9;
}

.detail-skeleton,
.detail-empty {
  padding: 40px;
  background: #fff;
  border-radius: 16px;
}

.job-hero {
  position: relative;
  padding: 26px 34px 34px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(125deg, #103c56 0%, #126c7f 58%, #13a3a5 100%);
  border-radius: 18px;
  box-shadow: 0 16px 34px rgba(17, 86, 105, 0.2);
}

.hero-orb {
  position: absolute;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 50%;
}

.hero-orb--one { top: -100px; right: 10%; width: 300px; height: 300px; }
.hero-orb--two { right: -60px; bottom: -120px; width: 250px; height: 250px; }

.back-btn {
  position: relative;
  z-index: 1;
  padding: 0;
  color: rgba(255, 255, 255, 0.78);
  cursor: pointer;
  background: transparent;
  border: 0;
}

.back-btn i { margin-right: 7px; }

.hero-main {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
  margin-top: 28px;
}

.hero-main > div:first-child { max-width: 780px; }

.hero-tags,
.hero-meta,
.hero-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.hero-tags > span {
  padding: 5px 10px;
  color: #dceff2;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.11);
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 16px;
}

.hero-tags .status-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #fff;
}

.status-pill i {
  width: 7px;
  height: 7px;
  background: #75e4ad;
  border-radius: 50%;
  box-shadow: 0 0 0 4px rgba(117, 228, 173, 0.15);
}

.status-pill--paused i { background: #ffd27d; box-shadow: 0 0 0 4px rgba(255, 210, 125, 0.15); }
.status-pill--closed i { background: #ff9b9b; box-shadow: 0 0 0 4px rgba(255, 155, 155, 0.15); }
.status-pill--draft i { background: #bdc9ce; box-shadow: 0 0 0 4px rgba(189, 201, 206, 0.15); }

.hero-main h1 {
  margin: 15px 0 9px;
  font-size: clamp(26px, 3vw, 38px);
  line-height: 1.25;
}

.hero-main p {
  margin: 0;
  color: rgba(235, 249, 250, 0.8);
  line-height: 1.75;
}

.hero-meta { margin-top: 20px; gap: 22px; color: #e5f3f5; font-size: 13px; }
.hero-meta i { margin-right: 7px; color: #66e2dd; }
.hero-actions { justify-content: flex-end; min-width: 260px; }

.hero-btn {
  height: 38px;
  margin: 0 !important;
  font-weight: 700;
  border: 0;
}

.hero-btn i { margin-right: 6px; }
.hero-btn--light { color: #126c7f; background: #fff; }
.hero-btn--ghost { color: #fff; background: rgba(255,255,255,.1); border: 1px solid rgba(255,255,255,.3); }
.hero-btn--primary { color: #fff; background: #17b6ae; box-shadow: 0 7px 18px rgba(0, 46, 55, .18); }

.metric-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 18px 0;
}

.metric-strip article {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 17px 20px;
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 13px;
  box-shadow: 0 5px 16px rgba(23, 70, 83, 0.05);
}

.metric-strip article > i {
  display: grid;
  width: 40px;
  height: 40px;
  color: #0e8fa0;
  background: #e8f8f8;
  border-radius: 11px;
  place-items: center;
}

.metric-strip small,
.metric-strip strong { display: block; }
.metric-strip small { margin-bottom: 4px; color: #8a9ca4; font-size: 11px; }
.metric-strip strong { color: #173f4c; font-size: 17px; }
.metric-strip em { color: #71858e; font-size: 12px; font-style: normal; }

.detail-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 18px;
  align-items: start;
}

.detail-content { display: grid; gap: 18px; }

.info-section,
.detail-aside section {
  padding: 25px 28px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid #dfeaec;
  border-radius: 15px;
  box-shadow: 0 7px 20px rgba(23, 70, 83, 0.05);
}

.info-section {
  position: relative;
  overflow: hidden;
}

.info-section::before {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 4px;
  content: '';
  background: #13b9b8;
}

.info-section--duties::before { background: #5d8cf5; }
.info-section--requirements::before { background: #f29a4a; }
.info-section--skills::before { background: #32b879; }
.info-section--history::before { background: #7c69dd; }

.info-section > header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.info-section > header > span {
  display: grid;
  width: 38px;
  height: 38px;
  color: #0e8fa0;
  background: #e9f8f8;
  border-radius: 10px;
  place-items: center;
}

.info-section header small { color: #8aa0a8; font-size: 9px; font-weight: 800; letter-spacing: 1.2px; }
.info-section header h2 { margin: 2px 0 0; color: #193d4b; font-size: 19px; }
.intro-copy { margin: 0; color: #536d78; font-size: 15px; line-height: 1.95; }

.number-list,
.requirement-list {
  display: grid;
  gap: 10px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.number-list li {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 12px 14px;
  color: #4f6974;
  background: #f7fafb;
  border-radius: 9px;
}

.number-list b { color: #5d8cf5; font-size: 12px; font-weight: 800; }

.requirement-list { grid-template-columns: 1fr 1fr; }
.requirement-list li {
  display: flex;
  gap: 10px;
  padding: 13px 14px;
  color: #526c77;
  line-height: 1.55;
  background: #fffaf5;
  border: 1px solid #f7eadc;
  border-radius: 9px;
}
.requirement-list i { margin-top: 4px; color: #ef9140; }

.skill-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.skill-grid article {
  padding: 14px;
  background: #f5faf8;
  border: 1px solid #dfefe8;
  border-radius: 10px;
}

.skill-grid article > div:first-child { display: flex; justify-content: space-between; }
.skill-grid b { color: #254d49; }
.skill-grid span { color: #27946c; font-size: 11px; }
.skill-grid small { color: #8a9d98; font-size: 10px; }
.skill-track { height: 6px; margin: 10px 0 7px; overflow: hidden; background: #dcebe5; border-radius: 8px; }
.skill-track i { display: block; height: 100%; background: linear-gradient(90deg, #4bd0a0, #20a66a); border-radius: inherit; }

.bonus-skills { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 18px; padding-top: 17px; border-top: 1px dashed #dce8e4; }
.bonus-skills b { margin-right: 4px; color: #59716d; font-size: 12px; }
.bonus-skills span { padding: 5px 9px; color: #257658; font-size: 11px; background: #e8f7f0; border-radius: 14px; }

.version-list article { position: relative; display: grid; grid-template-columns: 12px 1fr auto; gap: 12px; padding: 5px 0 18px; }
.version-list article > i { width: 9px; height: 9px; margin-top: 5px; background: #7c69dd; border: 3px solid #ebe8fb; border-radius: 50%; box-sizing: content-box; }
.version-list b { color: #3d4f64; }
.version-list em { padding: 2px 6px; margin-left: 6px; color: #fff; font-size: 9px; font-style: normal; background: #13a3a5; border-radius: 8px; }
.version-list p { margin: 5px 0 0; color: #72838c; font-size: 12px; }
.version-list time { color: #9aa9b0; font-size: 11px; }

.detail-aside {
  position: sticky;
  top: 82px;
  display: grid;
  gap: 18px;
}

.aside-title { display: flex; align-items: center; gap: 9px; }
.aside-title i { color: #0e8fa0; }
.aside-title h3 { margin: 0; color: #234754; font-size: 16px; }

.match-gauge {
  display: grid;
  width: 146px;
  height: 146px;
  margin: 22px auto;
  background: conic-gradient(#13b6ad var(--score), #e4eff0 0);
  border-radius: 50%;
  place-items: center;
}

.match-gauge::before {
  grid-area: 1 / 1;
  width: 116px;
  height: 116px;
  content: '';
  background: #fff;
  border-radius: 50%;
}

.match-gauge > div { z-index: 1; grid-area: 1 / 1; text-align: center; }
.match-gauge strong,
.match-gauge span { display: block; }
.match-gauge strong { color: #0e8297; font-size: 28px; }
.match-gauge span { margin-top: 4px; color: #8a9da4; font-size: 10px; }

.aside-data { display: grid; gap: 11px; padding: 14px 0; border-top: 1px solid #edf2f3; border-bottom: 1px solid #edf2f3; }
.aside-data span { display: flex; justify-content: space-between; color: #81929a; font-size: 12px; }
.aside-data b { color: #3b5964; }
.aside-primary { width: 100%; margin-top: 17px; background: #0e8fa0; border-color: #0e8fa0; }
.detail-aside section > p { color: #6c8189; font-size: 12px; line-height: 1.75; }
.text-action { padding: 0; color: #0e8fa0; font-size: 12px; font-weight: 700; cursor: pointer; background: transparent; border: 0; }
.text-action i { margin-left: 5px; }

@media (max-width: 1050px) {
  .detail-layout { grid-template-columns: 1fr; }
  .detail-aside { position: static; grid-template-columns: 1fr 1fr; }
}

@media (max-width: 760px) {
  .job-hero { padding: 22px; }
  .hero-main { align-items: flex-start; flex-direction: column; }
  .hero-actions { justify-content: flex-start; }
  .metric-strip { grid-template-columns: 1fr 1fr; }
  .requirement-list,
  .skill-grid { grid-template-columns: 1fr; }
  .detail-aside { grid-template-columns: 1fr; }
}

@media (max-width: 480px) {
  .metric-strip { grid-template-columns: 1fr; }
  .info-section { padding: 21px 19px; }
}
</style>
