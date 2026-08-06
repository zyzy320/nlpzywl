<template>
  <div class="personality-page">
    <CandidateNavbar />
    <main class="personality-shell">
      <section class="page-head">
        <div>
          <p>PERSONALITY PROFILE</p>
          <h1>MBTI 性格测评</h1>
          <span>根据日常偏好完成快速测评，了解你的信息获取、决策和行动方式。</span>
        </div>
        <div class="test-progress"><strong>{{ answeredCount }}/{{ questions.length }}</strong><span>已完成题目</span></div>
      </section>

      <section class="quick-test-notice">
        <div><i class="fas fa-circle-info"></i><p><b>这是一个约 1～2 分钟的简易测试</b><span>结果用于快速了解个人偏好，仅供职业探索参考，不作为专业心理评估结论。</span></p></div>
        <a href="https://www.16personalities.com/free-personality-test" target="_blank" rel="noopener noreferrer">
          前往 16Personalities 详细测试 <i class="fas fa-arrow-up-right-from-square"></i>
        </a>
      </section>

      <section class="content-grid">
        <div class="panel question-panel">
          <div class="panel-title"><div><small>QUICK TEST</small><h2>选择更符合你的描述</h2></div><span>没有标准答案，请按第一反应选择</span></div>
          <div class="question-list">
            <article v-for="(question, index) in questions" :key="question.key" class="question-item">
              <header><span>{{ String(index + 1).padStart(2, '0') }}</span><h3>{{ question.title }}</h3></header>
              <el-radio-group v-model="answers[question.key]">
                <el-radio v-for="option in question.options" :key="option.value" :value="option.value" border>{{ option.label }}</el-radio>
              </el-radio-group>
            </article>
          </div>
          <el-button type="primary" class="submit-btn" @click="finishTest"><i class="fas fa-wand-magic-sparkles"></i> 查看我的 MBTI</el-button>
        </div>

        <aside class="panel result-card">
          <div class="result-head"><div><small>MY PERSONALITY</small><h2>我的人格画像</h2></div><span :class="{ completed: resultType }">{{ resultType ? '已生成' : '待测评' }}</span></div>
          <div class="import-card">
            <div><i class="fas fa-id-card"></i><span><b>已有 MBTI 结果？</b><small>可直接录入已有测试结果，无需重复答题</small></span></div>
            <div class="import-actions">
              <el-select v-model="importedType" placeholder="选择人格类型" filterable>
                <el-option v-for="type in mbtiTypes" :key="type" :label="`${type} · ${typeNames[type]}`" :value="type" />
              </el-select>
              <el-button class="save-personality-btn" @click="saveImportedType">
                <i class="fas fa-check"></i>
                保存人格
              </el-button>
            </div>
          </div>

          <div class="mbti-hero">
            <div class="mbti-code">{{ resultType || '----' }}</div>
            <h3>{{ resultType ? personalityProfile.name : '完成左侧题目后查看结果' }}</h3>
            <p>{{ resultType ? personalityProfile.desc : '测评结果会从精力来源、信息方式、决策偏好和生活方式四个维度生成。' }}</p>
          </div>

          <div class="dimension-list">
            <div v-for="item in dimensionResult" :key="item.key">
              <header><span>{{ item.left }}</span><b>{{ item.label }}</b><span>{{ item.right }}</span></header>
              <i><u :style="{ width: `${item.percent}%` }"></u></i>
              <small>{{ item.summary }}</small>
            </div>
          </div>

          <div v-if="resultType" class="trait-list">
            <span v-for="trait in personalityProfile.tags" :key="trait">{{ trait }}</span>
          </div>

        </aside>
      </section>

      <section v-if="resultType" class="job-recommend-section">
        <header>
          <div><small>WORK STYLE RECOMMENDATION</small><h2>适合你的岗位环境</h2><p>根据 {{ resultType }} 的工作偏好，从现有岗位职责与任职要求中提取环境线索，仅作为求职探索参考。</p></div>
          <span>来自岗位数据库 · 共 {{ personalityRecommendations.length }} 条</span>
        </header>
        <div v-if="jobsLoading" class="job-loading"><i class="fas fa-spinner fa-spin"></i> 正在分析岗位工作环境…</div>
        <div v-else-if="personalityRecommendations.length" class="recommend-grid">
          <article v-for="job in personalityRecommendations" :key="job.id" :class="['recommend-card', job.confidence]">
            <header class="recommend-card-head">
              <div class="recommend-title">
                <h3>{{ job.title }}</h3>
                <p>{{ job.company }} · {{ job.location }}</p>
              </div>
              <div class="recommend-score">
                <strong>+{{ job.score }}%</strong>
                <span>偏好适配</span>
              </div>
            </header>
            <p class="recommend-reason">{{ job.reason }}</p>
            <div class="evidence-tags"><span v-for="item in job.evidence" :key="item">{{ item }}</span></div>
            <footer class="recommend-card-foot">
              <span :class="job.confidence">{{ job.confidenceLabel }}</span>
              <router-link :to="personalityJobRoute(job)">查看岗位详情 <i class="fas fa-arrow-right"></i></router-link>
            </footer>
          </article>
        </div>
        <div v-else class="job-loading">当前岗位描述中缺少足够的工作环境信息，暂时无法形成推荐。</div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { listApprovedJobs } from '@/api/candidate/jobs';

const questions = [
  { key: 'energy', title: '参加多人活动后，你通常会怎样？', options: [{ label: '更有精神，愿意继续交流', value: 'energy-e', scores: { E: 2 } }, { label: '需要独处一会儿恢复精力', value: 'energy-i', scores: { I: 2 } }] },
  { key: 'information', title: '学习新知识时，什么更容易吸引你？', options: [{ label: '具体案例、步骤和实际用途', value: 'info-s', scores: { S: 2 } }, { label: '整体框架、可能性和未来趋势', value: 'info-n', scores: { N: 2 } }] },
  { key: 'decision', title: '需要做重要决定时，你更看重？', options: [{ label: '逻辑一致、效率和客观标准', value: 'decision-t', scores: { T: 2 } }, { label: '个人感受、关系和价值认同', value: 'decision-f', scores: { F: 2 } }] },
  { key: 'lifestyle', title: '开始一项长期任务前，你更喜欢？', options: [{ label: '先确定计划、节点和完成标准', value: 'life-j', scores: { J: 2 } }, { label: '保留空间，边推进边调整方向', value: 'life-p', scores: { P: 2 } }] },
  { key: 'workStyle', title: '哪种工作环境更让你舒适？', options: [{ label: '交流充分、鼓励新想法、安排灵活', value: 'work-enp', scores: { E: 1, N: 1, P: 1 } }, { label: '安静专注、任务具体、流程清晰', value: 'work-isj', scores: { I: 1, S: 1, J: 1 } }] },
  { key: 'problemStyle', title: '遇到团队问题时，你通常先做什么？', options: [{ label: '分析原因，制定清晰的解决步骤', value: 'problem-tj', scores: { T: 1, J: 1 } }, { label: '理解成员感受，再灵活协调方案', value: 'problem-fp', scores: { F: 1, P: 1 } }] },
  { key: 'collaboration', title: '参与团队讨论时，你更接近哪种状态？', options: [{ label: '主动表达，并关注大家是否达成共识', value: 'collab-ef', scores: { E: 1, F: 1 } }, { label: '先独立分析，再提出逻辑清晰的观点', value: 'collab-it', scores: { I: 1, T: 1 } }] },
  { key: 'changeStyle', title: '面对没有明确答案的新任务时，你更倾向？', options: [{ label: '参考已有经验，先建立计划再推进', value: 'change-sj', scores: { S: 1, J: 1 } }, { label: '尝试不同思路，根据反馈灵活调整', value: 'change-np', scores: { N: 1, P: 1 } }] },
];
const answerScoreMap = Object.fromEntries(questions.flatMap((question) => question.options.map((option) => [option.value, option.scores])));

const mbtiTypes = ['INTJ', 'INTP', 'ENTJ', 'ENTP', 'INFJ', 'INFP', 'ENFJ', 'ENFP', 'ISTJ', 'ISFJ', 'ESTJ', 'ESFJ', 'ISTP', 'ISFP', 'ESTP', 'ESFP'];
const typeNames = {
  INTJ: '建筑师', INTP: '逻辑学家', ENTJ: '指挥官', ENTP: '辩论家', INFJ: '提倡者', INFP: '调停者', ENFJ: '主人公', ENFP: '竞选者',
  ISTJ: '物流师', ISFJ: '守卫者', ESTJ: '总经理', ESFJ: '执政官', ISTP: '鉴赏家', ISFP: '探险家', ESTP: '企业家', ESFP: '表演者',
};
const dimensionText = {
  E: ['外向', '从交流和行动中获得能量'], I: ['内向', '从独处和深度思考中恢复能量'],
  S: ['实感', '关注事实、细节和可落地经验'], N: ['直觉', '关注联系、趋势和未来可能性'],
  T: ['思考', '偏好逻辑、标准和客观分析'], F: ['情感', '重视价值、关系和他人感受'],
  J: ['判断', '喜欢计划明确、节奏可控'], P: ['感知', '习惯保持开放并灵活调整'],
};

const answers = reactive(Object.fromEntries(questions.map((item) => [item.key, ''])));
const savedType = localStorage.getItem('candidate-mbti-type') || '';
const resultType = ref(mbtiTypes.includes(savedType) ? savedType : '');
const importedType = ref(resultType.value);
const dimensionScores = reactive({ E: 0, I: 0, S: 0, N: 0, T: 0, F: 0, J: 0, P: 0 });
const databaseJobs = ref([]);
const jobsLoading = ref(false);
const environmentRules = {
  E: { label: '沟通协作较多', keywords: ['沟通', '协作', '跨部门', '客户', '商务', '团队', '汇报', '运营', '销售'] },
  I: { label: '独立深度工作', keywords: ['独立', '研究', '算法', '分析', '研发', '开发', '编程', '建模', '数据处理'] },
  S: { label: '任务具体明确', keywords: ['流程', '规范', '测试', '实施', '运维', '执行', '交付', '质量', '标准'] },
  N: { label: '创新探索空间', keywords: ['创新', '探索', '战略', '设计', '规划', '人工智能', 'ai', '研究', '架构'] },
  T: { label: '重视逻辑分析', keywords: ['技术', '数据', '逻辑', '工程', '系统', '性能', '指标', '分析', '优化'] },
  F: { label: '关注用户与关系', keywords: ['用户', '服务', '人力', '教育', '内容', '体验', '关系', '支持', '咨询'] },
  J: { label: '计划与流程清晰', keywords: ['计划', '项目', '交付', '管理', '流程', '质量', '进度', '制度', '规范'] },
  P: { label: '节奏灵活多变', keywords: ['快速迭代', '敏捷', '创新', '探索', '变化', '灵活', '创意', '增长', '新业务'] },
};
const oppositeDimension = { E: 'I', I: 'E', S: 'N', N: 'S', T: 'F', F: 'T', J: 'P', P: 'J' };

const answeredCount = computed(() => Object.values(answers).filter(Boolean).length);
const personalityProfile = computed(() => {
  const type = resultType.value;
  const traits = type ? type.split('').map((letter) => dimensionText[letter][0]) : [];
  return {
    name: type ? `${typeNames[type]}型人格` : '',
    desc: type ? type.split('').map((letter) => dimensionText[letter][1]).join('；') + '。' : '',
    tags: traits,
  };
});
const dimensionResult = computed(() => [
  dimensionItem('精力来源', 'E', 'I'), dimensionItem('信息方式', 'S', 'N'),
  dimensionItem('决策偏好', 'T', 'F'), dimensionItem('生活方式', 'J', 'P'),
]);
const personalityRecommendations = computed(() => {
  if (!resultType.value) return [];
  return databaseJobs.value.map(scoreJobEnvironment)
    .filter((job) => job.evidence.length)
    .sort((left, right) => right.score - left.score || right.evidence.length - left.evidence.length)
    .slice(0, 6);
});

/**
 * 将当前 MBTI 推荐的六个岗位顺序一并传给岗位列表页。
 * 岗位列表会把这组岗位整体置顶，当前点击的岗位仍作为右侧详情默认选中项。
 */
function personalityJobRoute(job) {
  return {
    path: '/jobs',
    query: {
      jobId: job.id,
      from: 'personality',
      recommendationType: 'personality',
      recommendationOrder: personalityRecommendations.value.map((item) => item.id).join(','),
    },
  };
}

function dimensionItem(label, left, right) {
  const total = dimensionScores[left] + dimensionScores[right];
  const selected = resultType.value?.includes(left) ? left : right;
  const percent = total ? Math.round(dimensionScores[left] / total * 100) : (selected === left ? 68 : 32);
  return { key: `${left}${right}`, label, left, right, percent, summary: `${selected} · ${dimensionText[selected][0]}倾向` };
}

function applyType(type) {
  resultType.value = type;
  importedType.value = type;
  localStorage.setItem('candidate-mbti-type', type);
}

function finishTest() {
  if (answeredCount.value < questions.length) {
    ElMessage.warning(`还有 ${questions.length - answeredCount.value} 道题未完成`);
    return;
  }
  Object.keys(dimensionScores).forEach((key) => { dimensionScores[key] = 0; });
  Object.values(answers).forEach((value) => {
    Object.entries(answerScoreMap[value] || {}).forEach(([dimension, score]) => { dimensionScores[dimension] += score; });
  });
  applyType(`${dimensionScores.E > dimensionScores.I ? 'E' : 'I'}${dimensionScores.S > dimensionScores.N ? 'S' : 'N'}${dimensionScores.T > dimensionScores.F ? 'T' : 'F'}${dimensionScores.J > dimensionScores.P ? 'J' : 'P'}`);
  ElMessage.success(`测评完成，你的人格类型是 ${resultType.value}`);
}

function saveImportedType() {
  if (!importedType.value) {
    ElMessage.warning('请先选择 MBTI 人格类型');
    return;
  }
  Object.keys(dimensionScores).forEach((key) => { dimensionScores[key] = 0; });
  applyType(importedType.value);
  ElMessage.success(`已保存 ${importedType.value} 人格结果`);
}

function parseTags(value) {
  if (Array.isArray(value)) return value;
  const text = String(value || '').trim();
  if (!text) return [];
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed)) return parsed;
  } catch {
    // 普通分隔文本继续按字符串解析。
  }
  return text.split(/[,，、;；|]/).map((item) => item.trim()).filter(Boolean);
}

function normalizeDatabaseJob(job) {
  const tags = parseTags(job.tags);
  return {
    id: job.id,
    title: job.title || job.positionName || '未命名岗位',
    company: job.company || job.companyName || '企业名称未注明',
    location: job.location || job.city || '地点面议',
    text: [job.title, job.positionName, job.jd, job.requirements, job.introduction, job.industry, job.scene, ...tags].filter(Boolean).join(' ').toLowerCase(),
  };
}

function scoreJobEnvironment(rawJob) {
  const job = normalizeDatabaseJob(rawJob);
  let score = 56;
  let evidenceCount = 0;
  const evidence = [];
  for (const selected of resultType.value.split('')) {
    const selectedRule = environmentRules[selected];
    const oppositeRule = environmentRules[oppositeDimension[selected]];
    const selectedHits = selectedRule.keywords.filter((word) => job.text.includes(word));
    const oppositeHits = oppositeRule.keywords.filter((word) => job.text.includes(word));
    const totalHits = selectedHits.length + oppositeHits.length;
    if (totalHits) score += selectedHits.length / totalHits * 8;
    if (selectedHits.length > oppositeHits.length) {
      evidenceCount += 1;
      evidence.push(selectedRule.label);
    }
  }
  const uniqueEvidence = [...new Set(evidence)];
  const confidence = evidenceCount >= 3 ? 'high' : evidenceCount >= 2 ? 'medium' : 'low';
  return {
    ...job,
    score: Math.max(50, Math.min(92, Math.round(score + evidenceCount))),
    evidence: uniqueEvidence,
    confidence,
    confidenceLabel: confidence === 'high' ? '依据较充分' : confidence === 'medium' ? '有一定依据' : '线索较少',
    reason: `岗位描述体现${uniqueEvidence.join('、')}，与你的 ${resultType.value} 工作偏好较为接近。`,
  };
}

async function loadDatabaseJobs() {
  jobsLoading.value = true;
  try {
    const response = await listApprovedJobs();
    databaseJobs.value = Array.isArray(response?.rows) ? response.rows : (Array.isArray(response?.data) ? response.data : []);
  } catch {
    databaseJobs.value = [];
    ElMessage.warning('岗位数据暂时无法加载，性格推荐稍后再试');
  } finally {
    jobsLoading.value = false;
  }
}

onMounted(loadDatabaseJobs);
</script>

<style scoped>
.personality-page { min-height: 100vh; color: #193746; background: #f3f7f9; }
.personality-shell { width: min(1320px, calc(100% - 40px)); margin: 0 auto; padding: 34px 0 52px; }
.page-head { display: flex; align-items: center; justify-content: space-between; gap: 24px; min-height: 150px; padding: 25px 30px; margin-bottom: 22px; box-sizing: border-box; background: linear-gradient(120deg, #e2f7f9, #fff); border: 1px solid #cee7ea; border-radius: 17px; }
.page-head p, .panel-title small, .result-head small { margin: 0 0 6px; color: #0e8297; font-size: 11px; font-weight: 800; letter-spacing: 1.4px; }
.page-head h1 { margin: 0 0 6px; color: #173443; font-size: 32px; }
.page-head > div > span { color: #6d818b; }
.test-progress { display: flex; align-items: flex-end; flex-direction: column; min-width: 110px; padding: 12px 16px; background: rgba(255, 255, 255, .72); border: 1px solid #bcdfe4; border-radius: 10px; }
.test-progress strong { color: #0e8297; font-size: 22px; }.test-progress span { color: #7a8c94; font-size: 11px; }
.quick-test-notice { display: flex; align-items: center; justify-content: space-between; gap: 20px; padding: 13px 16px; margin-bottom: 18px; background: #edf7f9; border: 1px solid #cfe5e9; border-radius: 8px; }
.quick-test-notice > div { display: flex; align-items: center; gap: 11px; min-width: 0; }.quick-test-notice > div > i { color: #0e8297; font-size: 18px; }.quick-test-notice p { display: grid; gap: 2px; margin: 0; }.quick-test-notice b { color: #315461; font-size: 12px; }.quick-test-notice span { color: #71868f; font-size: 11px; }.quick-test-notice a { flex: 0 0 auto; padding: 9px 12px; color: #fff; font-size: 11px; font-weight: 700; text-decoration: none; background: #0e8297; border-radius: 6px; }.quick-test-notice a i { margin-left: 5px; font-size: 9px; }
.content-grid { display: grid; grid-template-columns: minmax(360px, .75fr) minmax(0, 1.25fr); align-items: start; gap: 20px; }
.panel { padding: 24px; background: #fff; border: 1px solid #d7e7ea; border-radius: 10px; box-shadow: 0 10px 28px rgba(47, 80, 92, .06); }
.panel-title, .result-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 18px; padding-bottom: 16px; border-bottom: 1px solid #e2ecee; }
.panel-title h2, .result-head h2 { margin: 0; color: #173f50; font-size: 20px; }.panel-title > span { color: #819198; font-size: 11px; }
.question-panel { grid-column: 2; }
.question-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-top: 18px; }
.question-item { padding: 15px; background: #f7fafb; border: 1px solid #e3ecee; border-radius: 8px; }
.question-item header { display: flex; align-items: flex-start; gap: 9px; min-height: 44px; }.question-item header > span { color: #0e8297; font-size: 11px; font-weight: 800; }.question-item h3 { margin: 0; color: #294d5b; font-size: 14px; line-height: 1.5; }
.question-item :deep(.el-radio-group) { display: grid; gap: 7px; }.question-item :deep(.el-radio) { width: 100%; height: auto; min-height: 38px; margin: 0; padding: 8px 10px; white-space: normal; background: #fff; }.question-item :deep(.el-radio__label) { font-size: 12px; line-height: 1.45; white-space: normal; }
.submit-btn { width: 100%; height: 42px; margin-top: 18px; background: #0e8297; border-color: #0e8297; }.submit-btn i { margin-right: 7px; }
.result-card { position: sticky; top: 88px; grid-column: 1; grid-row: 1; }.result-head > span { padding: 5px 8px; color: #84949b; font-size: 10px; background: #f0f4f5; border-radius: 5px; }.result-head > span.completed { color: #247268; background: #e5f5f2; }
.mbti-hero { padding: 24px 8px 18px; text-align: center; }.mbti-code { color: #0e8297; font-family: Georgia, serif; font-size: 52px; font-weight: 800; letter-spacing: 5px; }.mbti-hero h3 { margin: 5px 0 8px; color: #173f50; font-size: 19px; }.mbti-hero p { margin: 0; color: #70858e; font-size: 12px; line-height: 1.7; }
.dimension-list { display: grid; gap: 12px; }.dimension-list header { display: grid; grid-template-columns: 24px 1fr 24px; align-items: center; text-align: center; }.dimension-list header span { color: #0e8297; font-weight: 800; }.dimension-list header b { color: #647b85; font-size: 11px; }.dimension-list > div > i { display: block; height: 7px; margin: 5px 0; overflow: hidden; background: #d9d8f0; border-radius: 10px; }.dimension-list u { display: block; height: 100%; background: #3b8fb8; border-radius: inherit; text-decoration: none; transition: width .35s ease; }.dimension-list small { display: block; color: #819198; font-size: 10px; text-align: center; }
.trait-list { display: flex; justify-content: center; flex-wrap: wrap; gap: 7px; margin-top: 18px; }.trait-list span { padding: 5px 9px; color: #426471; font-size: 11px; background: #edf6f8; border-radius: 6px; }
.import-card { padding: 15px; margin-top: 20px; background: #f7fafb; border: 1px solid #e0eaec; border-radius: 8px; }.import-card > div:first-child { display: flex; align-items: center; gap: 10px; }.import-card > div > i { color: #0e8297; font-size: 20px; }.import-card span { display: grid; gap: 2px; }.import-card b { color: #315461; font-size: 12px; }.import-card small { color: #84949a; font-size: 10px; }.import-actions { display: grid; grid-template-columns: 1fr auto; align-items: center; gap: 8px; margin-top: 12px; }
.save-personality-btn.el-button { align-self: center; min-width: 116px; height: 40px; margin: 0; padding: 0 17px; color: #fff; background: #0e8297; border: 1px solid #0e8297; border-radius: 8px; font-size: 14px; font-weight: 700; box-shadow: none; transition: background .2s ease, border-color .2s ease, transform .2s ease; }.save-personality-btn.el-button i { margin-right: 7px; font-size: 12px; }.save-personality-btn.el-button:hover, .save-personality-btn.el-button:focus { color: #fff; background: #0b7285; border-color: #0b7285; transform: translateY(-1px); }.save-personality-btn.el-button:active { transform: translateY(0); }
.job-recommend-section { padding: 24px; margin-top: 20px; background: #fff; border: 1px solid #d7e7ea; border-radius: 10px; box-shadow: 0 10px 28px rgba(47, 80, 92, .06); }
.job-recommend-section > header { display: flex; align-items: flex-end; justify-content: space-between; gap: 20px; padding-bottom: 16px; border-bottom: 1px solid #e2ecee; }.job-recommend-section > header small { color: #0e8297; font-size: 11px; font-weight: 800; letter-spacing: 1.3px; }.job-recommend-section > header h2 { margin: 4px 0; color: #173f50; font-size: 22px; }.job-recommend-section > header p { margin: 0; color: #748991; font-size: 13px; }.job-recommend-section > header > span { color: #748991; font-size: 12px; white-space: nowrap; }
.recommend-grid { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 16px; margin-top: 18px; }
.recommend-card { position: relative; display: flex; flex-direction: column; min-height: 238px; padding: 18px; overflow: hidden; background: #fff; border: 1px solid #e1ebed; border-top: 4px solid #3b8fb8; border-radius: 10px; box-shadow: 0 8px 20px rgba(47, 80, 92, .07); }
.recommend-card::before { position: absolute; top: -46px; right: -30px; width: 150px; height: 90px; content: ''; background: #eef7f8; border-radius: 50%; }
.recommend-card.high { border-top-color: #238f82; }.recommend-card.high::before { background: #e6f6f1; }
.recommend-card.medium { border-top-color: #4f86bd; }.recommend-card.medium::before { background: #edf3fb; }
.recommend-card.low { border-top-color: #d28a45; }.recommend-card.low::before { background: #fff4e7; }
.recommend-card:nth-child(4n + 1) { border-top-color: #238f82; }.recommend-card:nth-child(4n + 1)::before { background: #e6f6f1; }
.recommend-card:nth-child(4n + 2) { border-top-color: #4f86bd; }.recommend-card:nth-child(4n + 2)::before { background: #edf3fb; }
.recommend-card:nth-child(4n + 3) { border-top-color: #8c6bb1; }.recommend-card:nth-child(4n + 3)::before { background: #f3edfb; }
.recommend-card:nth-child(4n) { border-top-color: #d28a45; }.recommend-card:nth-child(4n)::before { background: #fff4e7; }
.recommend-card-head { position: relative; z-index: 1; display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; min-height: 58px; }
.recommend-title { min-width: 0; }.recommend-title h3 { margin: 0 0 6px; color: #244a59; font-size: 17px; line-height: 1.35; }.recommend-title p { margin: 0; overflow: hidden; color: #82949c; font-size: 12px; text-overflow: ellipsis; white-space: nowrap; }
.recommend-score { display: flex; align-items: flex-end; flex-direction: column; flex: 0 0 auto; padding: 6px 8px; color: #1f786e; background: #e7f6f1; border-radius: 6px; }.recommend-card.medium .recommend-score { color: #356b8b; background: #eaf2fb; }.recommend-card.low .recommend-score { color: #a86c32; background: #fff1df; }.recommend-score strong { font-size: 18px; line-height: 1; }.recommend-score span { margin-top: 4px; font-size: 10px; }
.recommend-card:nth-child(4n + 1) .recommend-score { color: #1f786e; background: #e7f6f1; }.recommend-card:nth-child(4n + 2) .recommend-score { color: #356b8b; background: #eaf2fb; }.recommend-card:nth-child(4n + 3) .recommend-score { color: #76559b; background: #f0e8fa; }.recommend-card:nth-child(4n) .recommend-score { color: #a86c32; background: #fff1df; }
.recommend-reason { position: relative; z-index: 1; min-height: 58px; margin: 16px 0 12px; color: #637983; font-size: 13px; line-height: 1.65; }
.evidence-tags { position: relative; z-index: 1; display: flex; flex-wrap: wrap; gap: 6px; }.evidence-tags span { padding: 5px 7px; color: #466875; font-size: 11px; background: #edf5f6; border-radius: 4px; }
.recommend-card-foot { position: relative; z-index: 1; display: flex; align-items: center; justify-content: space-between; gap: 10px; margin-top: auto; padding-top: 14px; border-top: 1px solid #edf1f2; }.recommend-card-foot > span { padding: 5px 7px; font-size: 10px; white-space: nowrap; border-radius: 4px; }.recommend-card-foot > span.high { color: #226f66; background: #e3f3f0; }.recommend-card-foot > span.medium { color: #356b8b; background: #e7f1f7; }.recommend-card-foot > span.low { color: #7b6c55; background: #f3efe8; }.recommend-card-foot a { display: inline-flex; align-items: center; gap: 6px; color: #0e8297; font-size: 12px; font-weight: 700; text-decoration: none; }.recommend-card-foot a i { transition: transform .2s ease; }.recommend-card-foot a:hover i { transform: translateX(3px); }
.job-loading { padding: 34px; margin-top: 18px; color: #788b93; font-size: 13px; text-align: center; background: #f7fafb; border-radius: 8px; }.job-loading i { margin-right: 7px; color: #0e8297; }
@media (max-width: 1100px) { .recommend-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 960px) { .content-grid { grid-template-columns: 1fr; }.question-panel, .result-card { grid-column: auto; grid-row: auto; }.result-card { position: static; }.question-list, .recommend-grid { grid-template-columns: 1fr; } }
@media (max-width: 640px) { .personality-shell { width: min(100% - 24px, 560px); }.page-head, .quick-test-notice { align-items: flex-start; flex-direction: column; }.quick-test-notice a { width: 100%; box-sizing: border-box; text-align: center; }.panel-title { align-items: flex-start; flex-direction: column; }.import-actions { grid-template-columns: 1fr; } }
</style>
