<template>
  <div class="ent-page">
    <!-- Hero Banner（全屏宽，参考北森官网） -->
    <section class="jobs-hero">
      <!-- 背景视觉层 -->
      <div class="jobs-hero__bg">
        <div class="hero-grid"></div>
        <span class="hero-bubble hero-bubble--1"></span>
        <span class="hero-bubble hero-bubble--2"></span>
        <span class="hero-bubble hero-bubble--3"></span>
        <!-- SVG 折线图 -->
        <svg class="hero-deco hero-deco--line" viewBox="0 0 240 100" fill="none">
          <polyline points="20,72 60,42 100,55 140,22 180,35 222,12" stroke="rgba(19,194,194,0.35)" stroke-width="2"/>
          <polyline points="20,88 60,68 100,74 140,48 180,56 222,38" stroke="rgba(64,158,255,0.22)" stroke-width="2"/>
          <circle cx="140" cy="22" r="3" fill="rgba(19,194,194,0.5)"/>
          <circle cx="222" cy="12" r="3" fill="rgba(19,194,194,0.5)"/>
        </svg>
        <!-- SVG 柱图 -->
        <svg class="hero-deco hero-deco--bars" viewBox="0 0 200 80">
          <rect x="6"  y="42" width="13" height="38" fill="rgba(64,158,255,0.16)" rx="2"/>
          <rect x="28" y="22" width="13" height="58" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="50" y="36" width="13" height="44" fill="rgba(64,158,255,0.13)" rx="2"/>
          <rect x="72" y="14" width="13" height="66" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="94" y="30" width="13" height="50" fill="rgba(64,158,255,0.12)" rx="2"/>
          <rect x="116" y="20" width="13" height="60" fill="rgba(19,194,194,0.16)" rx="2"/>
          <rect x="138" y="38" width="13" height="42" fill="rgba(64,158,255,0.1)"  rx="2"/>
          <rect x="160" y="28" width="13" height="52" fill="rgba(19,194,194,0.13)" rx="2"/>
        </svg>
        <!-- SVG 雷达图 -->
        <svg class="hero-deco hero-deco--radar" viewBox="0 0 140 140">
          <circle cx="70" cy="70" r="60" fill="none" stroke="rgba(255,255,255,0.07)"/>
          <circle cx="70" cy="70" r="42" fill="none" stroke="rgba(255,255,255,0.05)"/>
          <circle cx="70" cy="70" r="24" fill="none" stroke="rgba(255,255,255,0.04)"/>
          <line x1="10" y1="70" x2="130" y2="70" stroke="rgba(255,255,255,0.04)"/>
          <line x1="70" y1="10" x2="70" y2="130" stroke="rgba(255,255,255,0.04)"/>
          <polygon points="70,16 118,70 92,122 34,102 22,48" fill="rgba(19,194,194,0.09)" stroke="rgba(19,194,194,0.3)"/>
        </svg>
      </div>
      <!-- 内容层 -->
      <div class="jobs-hero__inner">
        <div class="jobs-hero__text">
          <h2 class="jobs-hero__title">岗位发布中心</h2>
          <p class="jobs-hero__desc">从岗位创建、智能优化到候选人筛选，一站式管控企业招聘全流程，AI 赋能精准人岗匹配</p>
          <el-button class="hero-cta" @click="router.push('/enterprise/jobs/create')">
            <el-icon><Plus /></el-icon> 立即发布岗位
          </el-button>
        </div>
        <div class="jobs-hero__stats">
          <div class="hero-stat">
            <strong>{{ jobs.length }}</strong>
            <span>在管岗位</span>
          </div>
          <div class="hero-stat-sep"></div>
          <div class="hero-stat">
            <strong>{{ recruitingCount }}</strong>
            <span>招聘中</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 顶栏：标题 + 发布岗位按钮（sticky 吸顶） -->
    <div class="jobs-topbar">
      <div class="jobs-topbar__info">
        <h1>岗位发布</h1>
        <span class="jobs-topbar__count">共 {{ jobs.length }} 个岗位</span>
      </div>
      <el-button
        type="primary"
        class="publish-btn"
        @click="router.push('/enterprise/jobs/create')"
      >
        <el-icon><Plus /></el-icon> 发布岗位
      </el-button>
    </div>

    <!-- 筛选标签 + 搜索栏 -->
    <div class="ent-card jobs-toolbar">
      <div class="jobs-filters">
        <button
          v-for="opt in statusOptions"
          :key="opt.value"
          class="filter-tag"
          :class="{
            'filter-tag--active': statusFilter === opt.value,
            'filter-tag--jumped': statusJumpHints.includes(opt.value),
          }"
          @click="handleFilterClick(opt.value)"
        >
          {{ opt.label }}
          <span class="filter-count">{{ countByStatus(opt.value) }}</span>
        </button>
      </div>
      <div class="jobs-search">
        <el-input
          v-model="keyword"
          placeholder="搜索岗位名称"
          clearable
          class="jobs-search__input"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select
          v-model="deptFilter"
          placeholder="全部部门"
          clearable
          class="jobs-search__dept"
        >
          <el-option label="全部部门" value="" />
          <el-option v-for="d in departments" :key="d" :label="d" :value="d" />
        </el-select>
      </div>
    </div>

    <!-- 岗位卡片网格 -->
    <div v-loading="loading" class="jobs-grid">
      <div
        v-for="job in pagedJobs"
        :key="job.id"
        class="job-card-wrapper"
        @click="selectWbJob(job)"
      >
        <JobCard
          :ref="(el) => setCardRef(job.id, el)"
          :job="job"
          :focus="focusId === job.id"
          :changed="changedId === job.id ? changedAction : ''"
          @detail="(j) => router.push(`/enterprise/jobs/${j.id}`)"
          @publish="(j) => changeStatus(j, 'publish')"
          @pause="(j) => changeStatus(j, 'pause')"
          @close="(j) => changeStatus(j, 'close')"
          @candidates="viewCandidates"
          @delete="removeJob"
          @optimize="selectWbJob"
        />
      </div>
      <div v-if="!loading && !filteredJobs.length" class="jobs-empty">
        <el-empty description="暂无符合条件的岗位" />
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="filteredJobs.length" class="jobs-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="filteredJobs.length"
        :page-sizes="[6, 9, 12, 15]"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>
  </div>

  <!-- ==================== 岗位优化工作台 ==================== -->
  <div ref="optWorkbenchRef" class="opt-workbench ent-card">
    <div class="opt-workbench__header">
      <h2><el-icon><MagicStick /></el-icon> 岗位智能优化工作台</h2>
      <span class="opt-workbench__tip">选择左侧岗位 → 输入优化需求 → AI 生成优化方案 → 可多次迭代</span>
    </div>

    <div class="opt-workbench__body">
      <!-- 左侧：岗位列表（卡片式） -->
      <div class="opt-wb-left">
        <el-input v-model="wbKeyword" placeholder="搜索岗位" clearable class="wb-search" size="small">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <div class="wb-job-list">
          <div
            v-for="j in filteredWbJobs"
            :key="j.id"
            class="opt-jobcard"
            :class="{ 'is-active': wbSelectedId === j.id }"
            @click="selectWbJob(j)"
          >
            <div class="opt-jobcard__top">
              <strong class="opt-jobcard__name">{{ j.name }}</strong>
              <span class="opt-jobcard__ver">{{ j.version || j.publishStatus || '-' }}</span>
            </div>
            <p class="opt-jobcard__intro">{{ j.intro }}</p>
            <div class="opt-jobcard__skills">
              <span v-for="s in (j.requiredSkills || []).slice(0, 4)" :key="'r-'+s" class="opt-chip opt-chip--blue">{{ s }}</span>
              <span v-for="s in (j.preferredSkills || []).slice(0, 3)" :key="'p-'+s" class="opt-chip opt-chip--teal">{{ s }}</span>
              <span v-if="(j.requiredSkills || []).length + (j.preferredSkills || []).length > 7" class="opt-chip opt-chip--more">+{{ (j.requiredSkills || []).length + (j.preferredSkills || []).length - 7 }}</span>
            </div>
            <el-icon v-if="wbSelectedId === j.id" class="opt-jobcard__check"><CircleCheckFilled /></el-icon>
          </div>
          <el-empty v-if="!filteredWbJobs.length" description="暂无岗位" :image-size="40" />
        </div>
      </div>

      <!-- 右侧：优化区 -->
      <div class="opt-wb-right">
        <template v-if="!wbSelectedJob">
          <div class="wb-placeholder">
            <el-icon><ArrowLeft /></el-icon>
            <p>请从左侧列表中选择一个岗位开始优化</p>
          </div>
        </template>

        <template v-else>
          <!-- 结果区滚动容器 -->
          <div class="wb-result-scroll">

            <!-- 原始岗位：Hero 风格 -->
            <div class="wb-hero">
              <div class="wb-hero__inner">
                <div class="wb-hero__main">
                  <span class="wb-hero__eyebrow"><el-icon><Briefcase /></el-icon> 岗位优化工作台</span>
                  <h2 class="wb-hero__title">{{ wbDisplayJob.name }}</h2>
                  <span class="wb-hero__ver">{{ wbSelectedJob.version || '-' }}</span>
                </div>
              </div>
            </div>

            <!-- 优化需求 -->
            <section class="wb-section">
              <h3 class="wb-section__heading"><el-icon><EditPen /></el-icon> 优化需求</h3>
              <el-input v-model="wbRequirement" type="textarea" :rows="3" placeholder="描述优化方向，如：增加大模型和智能体相关技能，强化云原生能力" />
              <div class="wb-section__actions">
                <el-button type="primary" size="large" :loading="wbGenerating" @click="wbGenerate">
                  <el-icon><MagicStick /></el-icon> {{ wbGenerating ? 'AI 分析中...' : '生成优化方案' }}
                </el-button>
                <el-button v-if="wbResult" size="large" @click="wbContinueOptimize">
                  <el-icon><Refresh /></el-icon> 继续优化
                </el-button>
                <div v-if="wbVersionHistory.length > 0" class="wb-inline-versions">
                  <span class="wb-inline-versions__label">版本历史：</span>
                  <el-tag
                    v-for="(v, i) in wbVersionHistory"
                    :key="i"
                    :type="i === wbActiveVersion ? 'primary' : 'info'"
                    size="default"
                    class="wb-version-tag"
                    @click="wbSwitchVersion(i)"
                  >V{{ v.index }}</el-tag>
                </div>
              </div>
            </section>

            <!-- 岗位信息展示（优化后自动覆盖原岗位） -->
            <section class="wb-section">
              <h3 class="wb-section__heading">
                <el-icon><Document /></el-icon> {{ wbActiveVersion >= 0 ? '优化后岗位' : '岗位详情' }}
                <el-button v-if="wbActiveVersion >= 0" size="small" plain class="wb-copy-btn" @click="wbCopyResult"><el-icon><CopyDocument /></el-icon> 复制</el-button>
              </h3>
              <div class="detail-block">
                <h4 class="detail-block__title">
                  <span class="detail-block__dot" style="background:linear-gradient(135deg,#409eff,#13c2c2)"></span> 岗位简介
                  <button class="opt-btn--mini" @click="openFieldDialog('intro')"><el-icon><MagicStick /></el-icon></button>
                </h4>
                <p>{{ wbDisplayJob.intro || '暂无' }}</p>
              </div>
              <div v-if="wbDisplayJob.responsibilities?.length" class="detail-block">
                <h4 class="detail-block__title">
                  <span class="detail-block__dot" style="background:linear-gradient(135deg,#6366f1,#409eff)"></span> 岗位职责
                  <button class="opt-btn--mini" @click="openFieldDialog('responsibilities')"><el-icon><MagicStick /></el-icon></button>
                </h4>
                <ul class="detail-list"><li v-for="(r,i) in wbDisplayJob.responsibilities" :key="'r-'+i">{{ r }}</li></ul>
              </div>
              <div v-if="wbDisplayJob.requirements?.length" class="detail-block">
                <h4 class="detail-block__title">
                  <span class="detail-block__dot" style="background:linear-gradient(135deg,#13c2c2,#67c23a)"></span> 任职要求
                  <button class="opt-btn--mini" @click="openFieldDialog('requirements')"><el-icon><MagicStick /></el-icon></button>
                </h4>
                <ul class="detail-list"><li v-for="(r,i) in wbDisplayJob.requirements" :key="'q-'+i">{{ r }}</li></ul>
              </div>
              <div class="detail-block">
                <h4 class="detail-block__title">
                  <span class="detail-block__dot" style="background:linear-gradient(135deg,#409eff,#13c2c2)"></span> 必备技能
                  <button class="opt-btn--mini" @click="openFieldDialog('requiredSkills')"><el-icon><MagicStick /></el-icon></button>
                </h4>
                <div class="scene-tags"><span v-for="s in wbDisplayJob.requiredSkills" :key="'rs-'+s" class="ent-tag ent-tag--accent">{{ s }}</span></div>
              </div>
              <div v-if="wbDisplayJob.preferredSkills?.length" class="detail-block">
                <h4 class="detail-block__title">
                  <span class="detail-block__dot" style="background:linear-gradient(135deg,#13c2c2,#67c23a)"></span> 加分技能
                  <button class="opt-btn--mini" @click="openFieldDialog('preferredSkills')"><el-icon><MagicStick /></el-icon></button>
                </h4>
                <div class="scene-tags"><span v-for="s in wbDisplayJob.preferredSkills" :key="'ps-'+s" class="ent-tag">{{ s }}</span></div>
              </div>
            </section>
          </div>

          <!-- 字段优化弹窗 -->
          <el-dialog v-model="fieldDialog.visible" :title="'自动优化 — ' + fieldDialog.label" width="600px" align-center destroy-on-close>
            <!-- AI 优化结果 -->
            <div v-if="fieldDialog.result" class="field-dialog__section">
              <span class="field-dialog__label">AI 优化结果</span>
              <div class="field-dialog__content field-dialog__content--new">{{ fieldDialog.result }}</div>
            </div>
            <!-- 输入区 -->
            <div v-if="!fieldDialog.result" class="field-dialog__section">
              <span class="field-dialog__label">描述你要怎么优化「{{ fieldDialog.label }}」</span>
              <el-input v-model="fieldDialog.requirement" type="textarea" :rows="4" placeholder="例如：增加XX技能、把描述改得更简洁、加入数字安全相关内容" />
            </div>
            <template #footer>
              <template v-if="!fieldDialog.result">
                <el-button @click="fieldDialog.visible = false">取消</el-button>
                <el-button type="primary" :loading="fieldDialog.loading" @click="executeFieldOptimize">
                  <el-icon><MagicStick /></el-icon> 自动优化
                </el-button>
              </template>
              <template v-else>
                <el-button @click="fieldDialog.visible = false">取消</el-button>
                <el-button type="primary" @click="applyFieldOptimize">
                  <el-icon><Check /></el-icon> 确定替换
                </el-button>
                <el-button @click="redoFieldOptimize">
                  <el-icon><Refresh /></el-icon> 重新优化
                </el-button>
              </template>
            </template>
          </el-dialog>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted, onUnmounted, nextTick } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Search, MagicStick, Refresh, CopyDocument, ArrowLeft, CircleCheckFilled, Briefcase, Document, EditPen, Check } from "@element-plus/icons-vue";
import JobCard from "@/views/enterprise/components/JobCard.vue";
import { getEnterpriseJobs, updateJobStatus, deleteJob } from "@/api/enterprise/jobs";
import { generateOptimizedJob } from "@/api/enterprise/jobOptimization";

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const jobs = ref([]);
const keyword = ref(route.query.q || "");
const statusFilter = ref(route.query.status || "");
const deptFilter = ref("");
const currentPage = ref(1);
const pageSize = ref(6);
const focusId = ref(route.query.focus || "");
const changedId = ref("");
const changedAction = ref("");
const statusJumpHints = ref([]); // 改为数组，支持多个状态同时显示红点
const cardRefs = {};
let changedTimer = null;

const statusOptions = [
  { label: "全部", value: "" },
  { label: "招聘中", value: "recruiting" },
  { label: "草稿", value: "draft" },
  { label: "已暂停", value: "paused" },
  { label: "已关闭", value: "closed" },
];

const departments = computed(() => [...new Set(jobs.value.map((j) => j.department))]);

const filteredJobs = computed(() =>
  jobs.value.filter((j) => {
    if (keyword.value && !j.name.includes(keyword.value)) return false;
    if (statusFilter.value && j.status !== statusFilter.value) return false;
    if (deptFilter.value && j.department !== deptFilter.value) return false;
    return true;
  })
);

const pagedJobs = computed(() =>
  filteredJobs.value.slice(
    (currentPage.value - 1) * pageSize.value,
    currentPage.value * pageSize.value
  )
);

watch([keyword, statusFilter, deptFilter], () => {
  currentPage.value = 1;
});

const countByStatus = (status) =>
  status
    ? jobs.value.filter((j) => j.status === status).length
    : jobs.value.length;

// Hero Banner 实时数据
const recruitingCount = computed(
  () => jobs.value.filter((j) => j.status === "recruiting").length
);
// JobCard 是组件，function ref 拿到的是组件实例，$el 指向根 DOM
const setCardRef = (id, el) => {
  if (el) cardRefs[id] = el.$el || el;
};

const loadData = async () => {
  loading.value = true;
  try {
    jobs.value = await getEnterpriseJobs();
    if (focusId.value) {
      await nextTick();
      const el = cardRefs[focusId.value];
      if (el) el.scrollIntoView({ behavior: "smooth", block: "center" });
      setTimeout(() => (focusId.value = ""), 3000);
    }
  } finally {
    loading.value = false;
  }
};

const markChanged = (row, action) => {
  changedId.value = row.id;
  changedAction.value = action;
  clearTimeout(changedTimer);
  changedTimer = setTimeout(() => {
    changedId.value = "";
    changedAction.value = "";
  }, 2200);
};

const markStatusJump = (action) => {
  const targetStatus = {
    publish: "recruiting",
    pause: "paused",
    close: "closed",
  }[action];

  if (targetStatus && !statusJumpHints.value.includes(targetStatus)) {
    statusJumpHints.value.push(targetStatus);
  }
  // 不再自动清除，改为点击按钮时手动清除
};

const handleFilterClick = (value) => {
  statusFilter.value = value;
  // 点击时清除该按钮的红点提示
  statusJumpHints.value = statusJumpHints.value.filter((s) => s !== value);
};

const changeStatus = async (row, action) => {
  const labels = { publish: "发布", pause: "暂停", close: "关闭" };
  if (action === "close") {
    const ok = await ElMessageBox.confirm(
      `确认关闭岗位「${row.name}」？关闭后将停止接收简历。`,
      "提示",
      { type: "warning" }
    ).catch(() => false);
    if (!ok) return;
  }
  await updateJobStatus(row.id, action);
  if (action === "publish" && row.isDraft) {
    await loadData();
  } else {
    row.status = action === "publish" ? "recruiting" : action === "pause" ? "paused" : "closed";
  }
  markChanged(row, action);
  markStatusJump(action);
  ElMessage.success(`已${labels[action]}`);
};

const removeJob = async (row) => {
  const ok = await ElMessageBox.confirm(`确认删除岗位「${row.name}」？删除后不可恢复。`, "提示", {
    type: "warning",
  }).catch(() => false);
  if (!ok) return;
  await deleteJob(row.id);
  jobs.value = jobs.value.filter((j) => j.id !== row.id);
  ElMessage.success("已删除");
};

const viewCandidates = (row) => {
  router.push({ path: "/enterprise/talent", query: { job: row.name } });
};

// ==================== 优化工作台 ====================
const optWorkbenchRef = ref(null);
const wbKeyword = ref("");
const wbSelectedId = ref(null);
const wbSelectedJob = ref(null);
const wbRequirement = ref("");
const wbGenerating = ref(false);
const wbResult = ref(null);
const wbVersionHistory = ref([]);
const wbActiveVersion = ref(-1);
const wbDisplayJob = computed(() => (wbActiveVersion.value >= 0 && wbResult.value) ? wbResult.value : wbSelectedJob.value || {});

// 字段优化弹窗
const fieldDialog = reactive({ visible: false, field: '', label: '', requirement: '', loading: false, original: '', result: '' });
const fieldLabels = { intro: '岗位简介', responsibilities: '岗位职责', requirements: '任职要求', requiredSkills: '必备技能', preferredSkills: '加分技能' };
const openFieldDialog = (field) => {
  fieldDialog.field = field;
  fieldDialog.label = fieldLabels[field] || field;
  fieldDialog.requirement = wbRequirement.value;
  fieldDialog.result = '';
  fieldDialog.loading = false;
  // 获取当前字段的原始内容
  const job = wbDisplayJob.value;
  const val = job[field];
  fieldDialog.original = Array.isArray(val) ? val.join('\n') : (typeof val === 'string' ? val : JSON.stringify(val || ''));
  fieldDialog.visible = true;
};

const filteredWbJobs = computed(() => {
  const kw = wbKeyword.value.trim().toLowerCase();
  if (!kw) return jobs.value;
  return jobs.value.filter(j =>
    (j.name || "").toLowerCase().includes(kw) ||
    (j.intro || "").toLowerCase().includes(kw)
  );
});

const selectWbJob = (job) => {
  wbSelectedId.value = job.id;
  wbSelectedJob.value = job;
  wbResult.value = null;
  wbVersionHistory.value = [];
  wbActiveVersion.value = -1;
  wbRequirement.value = "";
  // 滚动到工作台
  nextTick(() => optWorkbenchRef.value?.scrollIntoView({ behavior: "smooth", block: "center" }));
};

const wbGenerate = async () => {
  if (!wbSelectedJob.value || wbGenerating.value) return;
  if (!wbRequirement.value.trim()) { ElMessage.warning("请输入优化需求"); return; }
  wbGenerating.value = true;
  try {
    const prev = wbActiveVersion.value >= 0 ? wbVersionHistory.value[wbActiveVersion.value]?.content : null;
    wbResult.value = await generateOptimizedJob({
      mode: "existing",
      jobId: wbSelectedJob.value.id,
      originJob: wbSelectedJob.value,
      requirement: wbRequirement.value,
      previousResult: prev,
    });
    wbVersionHistory.value.push({
      index: wbVersionHistory.value.length + 1,
      requirement: wbRequirement.value,
      content: JSON.parse(JSON.stringify(wbResult.value)),
      time: new Date().toLocaleString("zh-CN"),
    });
    wbActiveVersion.value = wbVersionHistory.value.length - 1;
  } finally { wbGenerating.value = false; }
};

const wbContinueOptimize = () => {
  wbRequirement.value = "";
  ElMessage.info("请在上方输入新的优化意见后再点击生成");
};

// 字段级优化：生成预览结果
const executeFieldOptimize = async () => {
  const field = fieldDialog.field;
  if (!wbSelectedJob.value) return;
  fieldDialog.loading = true;
  try {
    const prev = wbActiveVersion.value >= 0 ? { ...(wbResult.value || {}) } : { ...(wbSelectedJob.value || {}) };
    const req = fieldDialog.requirement.trim() || '请优化此字段内容';
    const res = await generateOptimizedJob({
      mode: "existing",
      jobId: wbSelectedJob.value.id,
      originJob: wbSelectedJob.value,
      requirement: req,
      previousResult: Object.keys(prev).length > 0 ? prev : null,
      focusField: field,
    });
    const val = res[field];
    fieldDialog.result = Array.isArray(val) ? val.join('\n') : (typeof val === 'string' ? val : JSON.stringify(val || ''));
  } catch (e) {
    ElMessage.error("优化失败");
  } finally {
    fieldDialog.loading = false;
  }
};

// 确认替换
const applyFieldOptimize = () => {
  const field = fieldDialog.field;
  const val = fieldDialog.result;
  if (!wbResult.value) wbResult.value = { ...wbSelectedJob.value };
  // 按字段类型还原
  if (['responsibilities', 'requirements', 'requiredSkills', 'preferredSkills'].includes(field)) {
    wbResult.value[field] = val.split('\n').map(s => s.trim()).filter(Boolean);
  } else {
    wbResult.value[field] = val;
  }
  if (wbActiveVersion.value < 0) wbActiveVersion.value = 0;
  ElMessage.success(`「${fieldDialog.label}」已替换`);
  fieldDialog.visible = false;
};

// 重新优化
const redoFieldOptimize = () => {
  fieldDialog.result = '';
  fieldDialog.requirement = '';
};

const wbSwitchVersion = (i) => {
  if (wbVersionHistory.value[i]) {
    wbActiveVersion.value = i;
    wbResult.value = JSON.parse(JSON.stringify(wbVersionHistory.value[i].content));
  }
};

const wbCopyResult = () => {
  if (!wbResult.value) return;
  const text = [
    wbResult.value.name,
    wbResult.value.intro,
    "【岗位职责】", ...(wbResult.value.responsibilities || []).map(r => "· " + r),
    "【任职要求】", ...(wbResult.value.requirements || []).map(r => "· " + r),
    "【必备技能】" + (wbResult.value.requiredSkills || []).join("、"),
    "【加分技能】" + (wbResult.value.preferredSkills || []).join("、"),
  ].join("\n");
  navigator.clipboard.writeText(text).then(() => ElMessage.success("已复制")).catch(() => ElMessage.error("复制失败"));
};

onMounted(loadData);
onUnmounted(() => {
  clearTimeout(changedTimer);
});
</script>

<style scoped lang="scss">
/* ── Hero Banner（全屏宽，参考 PageHeader 青绿渐变） ── */
.jobs-hero {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 40%, #0f766e 100%);
  min-height: 350px;
  border: 1px solid rgba(34, 184, 199, 0.3);
  box-shadow: 0 20px 50px rgba(14, 130, 151, 0.22), 0 8px 20px rgba(14, 130, 151, 0.12);
}

/* 背景视觉层 */
.jobs-hero__bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

/* 网格底纹 */
.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 44px 44px;
}

/* 光斑（径向辉光，同 PageHeader） */
.hero-bubble {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}
.hero-bubble--1 {
  width: 320px;
  height: 320px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 65%);
  top: -80px;
  right: 3%;
}
.hero-bubble--2 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, #14b8a6 0%, transparent 65%);
  bottom: -60px;
  right: 20%;
}
.hero-bubble--3 {
  width: 180px;
  height: 180px;
  background: radial-gradient(circle, #22d3ee 0%, transparent 65%);
  top: 30%;
  right: 40%;
}

/* SVG 数据装饰 */
.hero-deco {
  position: absolute;
  pointer-events: none;
}
.hero-deco--line {
  width: 240px;
  top: 15%;
  right: 4%;
}
.hero-deco--bars {
  width: 200px;
  bottom: 16%;
  right: 8%;
}
.hero-deco--radar {
  width: 130px;
  top: 18%;
  right: 28%;
}
/* 内容层 */
.jobs-hero__inner {
  position: relative;
  z-index: 1;
  padding: 36px 48px 30px;
  display: flex;
  flex-direction: column;
  gap: 22px;
  max-width: 640px;
  min-height: 350px;
}

.jobs-hero__text {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.jobs-hero__title {
  margin: 0;
  font-size: 40px;
  font-weight: 800;
  color: #fff;
  letter-spacing: 2px;
  line-height: 1.2;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.jobs-hero__desc {
  margin: 0;
  font-size: 16px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
  max-width: 520px;
}

.hero-cta {
  align-self: flex-start;
  margin-top: 6px;
  height: 46px;
  padding: 0 28px;
  font-weight: 600;
  font-size: 16px;
  border: none;
  background: rgba(255, 255, 255, 0.95);
  color: #0e8297;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transition: all 0.25s ease;
}
.hero-cta:hover {
  transform: translateY(-2px);
  background: #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.18);
  color: #0e8297;
}
.hero-cta:active {
  transform: translateY(0);
}

.jobs-hero__stats {
  display: flex;
  align-items: center;
  gap: 28px;
}
.hero-stat {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.hero-stat strong {
  font-size: 28px;
  font-weight: 800;
  color: #fff;
  line-height: 1;
}
.hero-stat span {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
}
.hero-stat-sep {
  width: 1px;
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
}

/* ── 顶栏（sticky 吸顶） ── */
.jobs-topbar {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 4px;
  background: rgba(245, 247, 250, 0.88);
  backdrop-filter: blur(10px);
}
.jobs-topbar__info {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.jobs-topbar__info h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #1f2d3d;
}
.jobs-topbar__count {
  font-size: 14px;
  color: #94a3b8;
}

/* ── 发布按钮（渐变主色） ── */
.publish-btn {
  font-weight: 600;
  height: 40px;
  padding: 0 20px;
  border: none;
  background: linear-gradient(135deg, #409eff 0%, #13c2c2 100%);
  box-shadow: 0 4px 12px rgba(19, 194, 194, 0.25);
  transition: all 0.25s ease;
}
.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(19, 194, 194, 0.35);
  background: linear-gradient(135deg, #66b1ff 0%, #2ddbdb 100%);
}
.publish-btn:active {
  transform: translateY(0);
}

/* ── 工具栏 ── */
.jobs-toolbar {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

/* ── 筛选标签 ── */
.jobs-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.filter-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  font-size: 14px;
  border: 1px solid #e6ebf2;
  background: #fff;
  color: #64748b;
  border-radius: 18px;
  cursor: pointer;
  transition: all 0.25s ease;
}
.filter-tag:hover {
  border-color: #409eff;
  color: #409eff;
}
.filter-tag--active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}
.filter-tag--active:hover {
  background: #337ecc;
  color: #fff;
}
.filter-tag--jumped {
  background: #ef4444;
  border-color: #ef4444;
  color: #fff;
  box-shadow: 0 8px 18px rgba(239, 68, 68, 0.28);
}
.filter-tag--jumped:hover {
  background: #dc2626;
  border-color: #dc2626;
  color: #fff;
}
.filter-count {
  font-size: 12px;
  padding: 1px 7px;
  border-radius: 10px;
  background: #f0f2f5;
  color: #64748b;
  font-weight: 600;
  transition: all 0.25s ease;
}
.filter-tag--active .filter-count {
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
}

/* ── 搜索栏 ── */
.filter-tag--jumped .filter-count {
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
}

.jobs-search {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.jobs-search__input { width: 240px; }
.jobs-search__dept { width: 180px; }

/* ── 卡片网格 ── */
.jobs-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  min-height: 200px;
}
.jobs-empty {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ── 分页 ── */
.jobs-pagination {
  display: flex;
  justify-content: center;
  padding: 8px 0 4px;
}

/* ── 响应式 ── */
@media (max-width: 1200px) {
  .jobs-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .hero-deco--radar { display: none; }
}
@media (max-width: 768px) {
  .hero-deco--line,
  .hero-deco--bars { display: none; }
  .jobs-hero__inner { padding: 32px 24px 28px; max-width: 100%; }
  .jobs-hero__title { font-size: 28px; }
  .jobs-hero__desc { font-size: 14px; }
}
@media (max-width: 640px) {
  .jobs-grid { grid-template-columns: 1fr; }
  .jobs-search__input,
  .jobs-search__dept { width: 100%; }
  .jobs-topbar {
    flex-direction: column;
    align-items: flex-start;
  }
  .jobs-hero__inner { padding: 24px 16px; min-height: 360px; }
  .jobs-hero__title { font-size: 22px; letter-spacing: 1px; }
  .jobs-hero__stats { flex-wrap: wrap; gap: 16px; }
  .hero-stat-sep { display: none; }
}

/* ==================== 优化工作台 ==================== */
.opt-workbench { margin-top: 32px; overflow: hidden; }
.opt-workbench__header {
  padding: 20px 24px;
  background: linear-gradient(135deg, #f0f9ff 0%, #ecfdf5 100%);
  border-bottom: 1px solid #d8ede9;
}
.opt-workbench__header h2 {
  margin: 0 0 6px;
  font-size: 20px;
  display: flex; align-items: center; gap: 8px;
}
.opt-workbench__tip { color: #64748b; font-size: 13px; }
.opt-workbench__body { display: grid; grid-template-columns: 360px 1fr; height: 600px; }

/* 左侧 */
.opt-wb-left { border-right: 1px solid #e8eef3; display: flex; flex-direction: column; overflow: hidden; }
.wb-search { margin: 12px; flex-shrink: 0; }
.wb-job-list { flex: 1; overflow-y: auto; padding: 0 8px 8px; }

/* 岗位卡片 */
.opt-jobcard {
  position: relative;
  border: 1px solid #e6ebf2;
  border-radius: 10px;
  padding: 14px 16px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all .2s;
}
.opt-jobcard:hover { border-color: #409eff; background: #f6faff; transform: translateY(-1px); box-shadow: 0 4px 12px rgba(64,158,255,.08); }
.opt-jobcard.is-active { border-color: #409eff; box-shadow: 0 0 0 2px rgba(64,158,255,.15); background: #f6faff; }
.opt-jobcard__top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.opt-jobcard__name { font-size: 15px; font-weight: 800; color: #1f2d3d; }
.opt-jobcard__ver { font-size: 11px; color: #94a3b8; padding: 2px 8px; background: #f0f3f9; border-radius: 4px; }
.opt-jobcard__intro { color: #64748b; font-size: 13px; line-height: 1.5; margin: 0 0 8px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.opt-jobcard__skills { display: flex; flex-wrap: wrap; gap: 6px; }
.opt-jobcard__check { position: absolute; top: 10px; right: 10px; color: #409eff; font-size: 20px; }
.opt-jobcard.is-active .opt-jobcard__ver { display: none; }

/* 技能标签 */
.opt-chip { display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: 600; }
.opt-chip--blue { background: #ecf5ff; color: #409eff; }
.opt-chip--teal { background: #e6fffb; color: #13c2c2; }
.opt-chip--gray { background: #f0f3f9; color: #64748b; }
.opt-chip--more { background: #f0f3f9; color: #94a3b8; }

/* 右侧 */
.opt-wb-right { padding: 0; overflow: hidden; display: flex; flex-direction: column; height: 100%; }
.wb-result-scroll { flex: 1; overflow-y: auto; padding: 20px 24px; min-height: 0; }
.wb-placeholder {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  height: 300px; color: #94a3b8; gap: 12px;
}
.wb-placeholder .el-icon { font-size: 36px; }

/* Hero */
.wb-hero {
  background: linear-gradient(120deg, #f5fbff 0%, #eefafa 52%, #f4fcf7 100%);
  border: 1px solid #d8ede9;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
}
.wb-hero__eyebrow { font-size: 11px; letter-spacing: 1px; color: #2f858b; background: rgba(231,248,245,.9); border: 1px solid #bfe6df; padding: 3px 10px; border-radius: 999px; display: inline-flex; align-items: center; gap: 5px; margin-bottom: 8px; }
.wb-hero__title { font-size: 22px; font-weight: 800; margin: 0; }
.wb-hero__ver { font-size: 12px; color: #94a3b8; margin-top: 4px; display: inline-block; padding: 2px 8px; background: #f0f3f9; border-radius: 4px; }

/* Section */
.wb-section { padding-bottom: 20px; margin-bottom: 20px; border-bottom: 1px solid #e8eef3; }
.wb-section__heading { display: inline-flex; align-items: center; gap: 8px; margin: 0 0 14px; color: #334155; font-size: 17px; font-weight: 700; }
.wb-section__heading .el-icon { color: #409eff; font-size: 19px; }
.wb-section__actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 14px; align-items: center; }

/* 行内版本 */
.wb-inline-versions { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; margin-left: 8px; }
.wb-inline-versions__label { font-size: 12px; color: #94a3b8; }
.wb-version-tag { cursor: pointer; }

/* 详情块 */
.detail-block {
  padding: 16px 18px;
  background: #fff;
  border: 1px solid #e8eef3;
  border-radius: 10px;
  margin-bottom: 12px;
}
.detail-block p { color: #475569; font-size: 14px; line-height: 1.8; margin: 0; }
.detail-block__title { font-size: 15px; font-weight: 700; color: #1f2d3d; margin: 0 0 10px; display: flex; align-items: center; gap: 8px; }
.detail-block__dot { width: 9px; height: 9px; border-radius: 4px; flex-shrink: 0; }

/* 列表 */
.detail-list { margin: 0; padding: 0; list-style: none; color: #475569; font-size: 14px; }
.detail-list li { padding-left: 18px; position: relative; margin-bottom: 6px; line-height: 1.7; }
.detail-list li::before { content:''; position: absolute; left: 2px; top: 10px; width: 8px; height: 2px; background: linear-gradient(90deg,#409eff,#13c2c2); border-radius: 2px; }

/* 标签 */
.scene-tags { display: flex; flex-wrap: wrap; gap: 8px; }
.ent-tag { display: inline-block; padding: 2px 10px; border-radius: 4px; font-size: 12px; font-weight: 600; background: #f0f3f9; color: #64748b; }
.ent-tag--accent { background: #ecf5ff; color: #409eff; }

.wb-opt-name { font-size: 18px; font-weight: 700; color: #1f2d3d; }
.wb-copy-btn { margin-left: auto; }
.job-card-wrapper { cursor: pointer; }

/* 字段优化迷你按钮 */
.opt-btn--mini {
  margin-left: auto;
  border: 1px solid #e5e7eb;
  background: #fff;
  border-radius: 6px;
  width: 28px; height: 28px;
  display: inline-flex; align-items: center; justify-content: center;
  cursor: pointer;
  color: #94a3b8;
  font-size: 13px;
  transition: all .15s;
}
.opt-btn--mini:hover { border-color: #13c2c2; color: #13c2c2; background: #e6fffb; }

/* 字段优化弹窗 */
.field-dialog__section { margin-bottom: 16px; }
.field-dialog__label { display: block; font-size: 12px; color: #94a3b8; margin-bottom: 6px; }
.field-dialog__content { padding: 12px; border-radius: 8px; font-size: 13px; line-height: 1.8; max-height: 200px; overflow-y: auto; white-space: pre-wrap; }
.field-dialog__content--old { background: #f8fafc; border: 1px solid #e8eef3; color: #64748b; }
.field-dialog__content--new { background: #f0fdf4; border: 1px solid #bbf7d0; color: #166534; }
</style>
