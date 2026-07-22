<template>
  <div class="parse-page">
    <CandidateNavbar />
    <main>
      <header class="page-head">
        <div>
          <span>岗位智能解析</span>
          <h1>岗位解析工作台</h1>
          <p>将原始岗位描述转化为可编辑、可追踪的结构化岗位画像。</p>
        </div>
        <el-select v-model="status" class="status-select">
          <el-option
            v-for="s in states"
            :key="s.value"
            :label="s.label"
            :value="s.value"
          />
        </el-select>
      </header>

      <div v-if="status === 'empty'" class="state-card">
        <i class="fas fa-folder-open"></i>
        <h2>暂无岗位数据</h2>
        <p>请先前往"上传岗位"页面上传岗位描述或文件。</p>
        <router-link to="/candidate/jobUpload">上传岗位</router-link>
      </div>

      <div v-else-if="status === 'unparsed'" class="state-card">
        <i class="fas fa-file-circle-question"></i>
        <h2>岗位尚未解析</h2>
        <p>已检测到岗位原文，点击下方按钮开始智能解析。</p>
        <button @click="startParse">开始解析</button>
      </div>

      <div v-else-if="status === 'parsing'" class="state-card loading">
        <span class="spinner"></span>
        <h2>正在解析岗位内容</h2>
        <p>正在识别职责、技能和任职要求，请稍候……</p>
      </div>

      <div v-else-if="status === 'failed'" class="state-card failed">
        <i class="fas fa-triangle-exclamation"></i>
        <h2>解析失败</h2>
        <p>岗位文本格式异常或服务暂时不可用，请检查原文后重试。</p>
        <button @click="startParse">重新解析</button>
      </div>

      <section v-else class="workspace">
        <article class="panel source-panel">
          <div class="panel-head">
            <div>
              <small>ORIGINAL JD</small>
              <h2>岗位原始内容</h2>
            </div>
            <span class="success-dot">原文已就绪</span>
          </div>
          <div class="file-card">
            <i class="fas fa-file-lines"></i>
            <div>
              <b>{{ result.name }}.txt</b>
              <span>{{ route.query.company ? '岗位列表 · 在线详情' : '本地文件 · 岗位描述' }}</span>
            </div>
          </div>
          <dl class="meta">
            <div>
              <dt>上传时间</dt>
              <dd>2026-07-16 14:32</dd>
            </div>
            <div>
              <dt>数据来源</dt>
              <dd>{{ route.query.company ? '岗位列表选择' : '本地文件上传' }}</dd>
            </div>
          </dl>
          <textarea v-model="sourceText" :readonly="!sourceEditing"></textarea>
          <div class="actions">
            <button class="ghost" @click="startParse">
              <i class="fas fa-rotate"></i> 重新解析
            </button>
            <button class="outline" @click="sourceEditing = !sourceEditing">
              <i class="fas fa-pen"></i> {{ sourceEditing ? '完成编辑' : '编辑原文' }}
            </button>
          </div>
        </article>

        <article class="panel result-panel">
          <div class="panel-head">
            <div>
              <small>STRUCTURED RESULT</small>
              <h2>结构化解析结果</h2>
            </div>
            <span class="confidence">解析置信度 <b>94%</b></span>
          </div>
          <div class="form-grid">
            <label>岗位名称<input v-model="result.name" :disabled="!editing"></label>
            <label>岗位级别<input v-model="result.level" :disabled="!editing"></label>
            <label>工作经验<input v-model="result.experience" :disabled="!editing"></label>
            <label>学历要求<input v-model="result.education" :disabled="!editing"></label>
            <label>行业领域<input v-model="result.industry" :disabled="!editing"></label>
            <label>应用场景<input v-model="result.scene" :disabled="!editing"></label>
          </div>
          <section class="result-block">
            <h3>核心职责</h3>
            <ol>
              <li v-for="item in result.duties" :key="item">{{ item }}</li>
            </ol>
          </section>
          <section class="result-block">
            <h3>
              必备技能
              <button v-if="editing" @click="addSkill('required')">＋ 新增</button>
            </h3>
            <div class="tags">
              <span
                v-for="skill in result.required"
                :key="skill"
                @click="showSkill(skill)"
              >
                {{ skill }}
                <i v-if="editing" @click.stop="removeSkill('required', skill)">×</i>
              </span>
            </div>
          </section>
          <section class="result-block">
            <h3>
              加分技能
              <button v-if="editing" @click="addSkill('bonus')">＋ 新增</button>
            </h3>
            <div class="tags bonus">
              <span
                v-for="skill in result.bonus"
                :key="skill"
                @click="showSkill(skill)"
              >
                {{ skill }}
                <i v-if="editing" @click.stop="removeSkill('bonus', skill)">×</i>
              </span>
            </div>
          </section>
          <div class="actions result-actions">
            <button class="ghost" @click="restore">恢复原始结果</button>
            <button class="outline" @click="editing = !editing">
              {{ editing ? '取消编辑' : '编辑解析结果' }}
            </button>
            <button class="primary" @click="save">保存结果</button>
            <button class="primary" @click="goToProfile">生成个人画像与人岗匹配</button>
          </div>
        </article>
      </section>
    </main>

    <el-dialog v-model="skillDialog" title="技能详情" width="420px">
      <h3>{{ selectedSkill }}</h3>
      <p>该技能来自岗位任职要求，建议结合项目经历和作品证明掌握程度。</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const states = [
  { label: '解析成功', value: 'success' },
  { label: '未解析', value: 'unparsed' },
  { label: '解析中', value: 'parsing' },
  { label: '解析失败', value: 'failed' },
  { label: '无数据', value: 'empty' },
];

const status = ref('success');
const editing = ref(false);
const sourceEditing = ref(false);
const skillDialog = ref(false);
const selectedSkill = ref('');
const route = useRoute();
const router = useRouter();

const sourceText = ref(
  '负责企业级业务系统的架构设计与核心模块开发；' +
    '参与需求分析、技术方案评审和性能优化；' +
    '建设高可用微服务体系，保障系统稳定性。' +
    '要求熟悉 Java、Spring Boot、MySQL、Redis，3 年以上开发经验。'
);

const initial = {
  name: '高级 Java 开发工程师',
  level: '高级',
  experience: '3-5 年',
  education: '本科及以上',
  industry: '企业数字化 / 软件服务',
  scene: '高并发业务系统、微服务平台',
  duties: [
    '负责核心业务系统设计与开发',
    '推进微服务架构升级与性能优化',
    '参与技术评审并保障系统稳定性',
  ],
  required: ['Java', 'Spring Boot', 'MySQL', 'Redis', '微服务'],
  bonus: ['Docker', 'Kubernetes', '消息队列'],
};

const result = reactive(JSON.parse(JSON.stringify(initial)));
const originalResult = ref(JSON.parse(JSON.stringify(initial)));

function loadSelectedJob() {
  const query = route.query;
  if (!query.job) return;
  let duties = initial.duties;
  try {
    duties = query.duties ? JSON.parse(String(query.duties)) : initial.duties;
  } catch {
    duties = initial.duties;
  }
  const skills = query.skills ? String(query.skills).split('|').filter(Boolean) : initial.required;
  result.name = String(query.job);
  result.level = String(query.job).includes('高级') ? '高级' : '中级';
  result.experience = String(query.experience || initial.experience);
  result.education = String(query.education || initial.education);
  result.industry = String(query.industry || initial.industry);
  result.scene = `${String(query.company || '目标企业')}业务系统与技术平台`;
  result.duties = duties;
  result.required = skills;
  result.bonus = initial.bonus.filter((skill) => !skills.includes(skill));
  sourceText.value = [
    `岗位：${result.name}`,
    `公司：${query.company || '目标企业'}｜地点：${query.city || '不限'}｜薪资：${query.salary || '面议'}`,
    `任职要求：${result.experience}，${result.education}。`,
    `核心技能：${skills.join('、')}。`,
    '岗位职责：',
    ...duties.map((duty, index) => `${index + 1}. ${duty}`),
  ].join('\n');
}

loadSelectedJob();
originalResult.value = JSON.parse(JSON.stringify(result));

/**
 * 开始解析岗位内容，模拟异步解析过程
 */
const startParse = () => {
  status.value = 'parsing';
  setTimeout(() => {
    status.value = 'success';
  }, 900);
};

/**
 * 从指定技能列表中移除某项技能
 * @param {string} type - 技能类型，'required' 或 'bonus'
 * @param {string} skill - 要移除的技能名称
 */
const removeSkill = (type, skill) => {
  result[type].splice(result[type].indexOf(skill), 1);
};

/**
 * 向指定技能列表中添加新技能
 * @param {string} type - 技能类型，'required' 或 'bonus'
 */
const addSkill = (type) => {
  result[type].push(type === 'required' ? '新技能' : '加分技能');
};

/**
 * 展示技能详情弹窗
 * @param {string} skill - 技能名称
 */
const showSkill = (skill) => {
  selectedSkill.value = skill;
  skillDialog.value = true;
};

/**
 * 恢复解析结果为初始值
 */
const restore = () => {
  Object.assign(result, JSON.parse(JSON.stringify(originalResult.value)));
};

/**
 * 保存解析结果，退出编辑模式
 */
const save = () => {
  editing.value = false;
  ElMessage.success('解析结果已保存');
};

/**
 * 将解析后的岗位要求带入个人画像页面，继续完成人岗匹配与学习计划。
 * @returns {Promise<import('vue-router').NavigationFailure|void|undefined>} 页面跳转结果。
 */
const goToProfile = () => router.push({
  path: '/candidate/skillProfile',
  query: { job: result.name },
});
</script>

<style scoped>
.parse-page {
  min-height: 100vh;
  background: #f3f7f9;
  color: #173443;
}

.parse-page main {
  max-width: 1280px;
  margin: auto;
  padding: 30px 24px 60px;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 142px;
  padding: 26px 32px;
  margin-bottom: 22px;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 16px;
  box-shadow: 0 10px 26px rgba(23, 103, 125, 0.16);
}

.page-head span,
.panel-head small {
  color: #0e91a6;
  font-weight: 700;
}

.page-head > div > span {
  color: #a5f3fc;
  font-size: 12px;
  font-weight: 800;
}

.page-head h1 {
  margin: 6px 0;
  color: #fff;
  font-size: 32px;
}

.page-head p {
  margin: 0;
  color: #d4f0f3;
}

.status-select {
  width: 150px;
}

.workspace {
  display: grid;
  grid-template-columns: minmax(340px, 0.82fr) minmax(520px, 1.18fr);
  gap: 20px;
}

.panel {
  background: #fff;
  border: 1px solid #dfeaec;
  border-radius: 16px;
  padding: 22px;
  box-shadow: 0 8px 26px rgba(23, 70, 83, 0.07);
}

.panel-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.panel-head h2 {
  margin: 4px 0;
}

.success-dot,
.confidence {
  padding: 7px 10px;
  border-radius: 8px;
  background: #ecfdf5;
  color: #07845b;
  font-size: 12px;
}

.file-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: #f0f9fa;
  border-radius: 12px;
}

.file-card > i {
  font-size: 25px;
  color: #0e91a6;
}

.file-card span {
  display: block;
  color: #81939b;
  font-size: 12px;
  margin-top: 4px;
}

.meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.meta div {
  padding: 12px;
  background: #fafcfc;
  border: 1px solid #edf2f3;
  border-radius: 9px;
}

.meta dt {
  font-size: 12px;
  color: #82949d;
}

.meta dd {
  margin: 5px 0 0;
  font-weight: 600;
}

.source-panel textarea {
  width: 100%;
  height: 330px;
  resize: none;
  padding: 16px;
  border: 1px solid #dce7e9;
  border-radius: 12px;
  line-height: 1.9;
  color: #3c5662;
  box-sizing: border-box;
  background: #fbfdfd;
}

.actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 18px;
}

.actions button,
.state-card button,
.state-card a {
  border: 0;
  padding: 10px 15px;
  border-radius: 9px;
  cursor: pointer;
  text-decoration: none;
}

.ghost {
  background: #edf3f4;
  color: #48616c;
}

.outline {
  background: #fff;
  color: #087d91;
  border: 1px solid #8bd4df !important;
}

.primary,
.state-card button,
.state-card a {
  background: #0e8297;
  color: #fff;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-grid label {
  font-size: 12px;
  color: #71848e;
}

.form-grid input {
  display: block;
  width: 100%;
  box-sizing: border-box;
  margin-top: 6px;
  padding: 10px;
  border: 1px solid #dce7e9;
  border-radius: 8px;
  color: #294957;
  background: #fff;
}

.form-grid input:disabled {
  background: #f7fafb;
}

.result-block {
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid #edf2f3;
}

.result-block h3 {
  font-size: 15px;
}

.result-block h3 button {
  border: 0;
  background: none;
  color: #0e8297;
  cursor: pointer;
}

.result-block ol {
  padding-left: 22px;
  color: #526b76;
  line-height: 1.9;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tags span {
  padding: 7px 10px;
  background: #e8f8fa;
  color: #08778b;
  border-radius: 8px;
  cursor: pointer;
}

.tags.bonus span {
  background: #fff6df;
  color: #a76300;
}

.tags i {
  margin-left: 7px;
  font-style: normal;
}

.state-card {
  max-width: 720px;
  margin: 80px auto;
  text-align: center;
  background: #fff;
  border-radius: 18px;
  padding: 60px;
  box-shadow: 0 8px 26px #17465312;
}

.state-card > i {
  font-size: 46px;
  color: #0e91a6;
}

.state-card.failed > i {
  color: #dc5a5a;
}

.spinner {
  display: block;
  width: 48px;
  height: 48px;
  margin: auto;
  border: 5px solid #d5eef2;
  border-top-color: #0e8297;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 900px) {
  .workspace {
    grid-template-columns: 1fr;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
