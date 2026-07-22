<template>
  <div class="candidate-tool-page">
    <CandidateNavbar />
    <main class="tool-shell">
      <section class="page-head">
        <div>
          <p>RESUME BUILDER</p>
          <h1>生成简历</h1>
          <span>上传简历素材，生成完整简历并完善岗位意向。</span>
        </div>
      </section>

      <section class="content-grid">
        <div class="panel profile-form-panel">
          <div class="panel-title"><div><span>01</span><h2>填写个人信息</h2></div><small>内容将实时同步到右侧简历</small></div>
          <div class="compact-upload">
            <div class="upload-copy">
              <i class="fas fa-file-arrow-up"></i>
              <div>
                <b>已有简历？快速上传</b>
                <small>支持 PDF、Word，上传后可继续补充和完善信息</small>
              </div>
            </div>
            <el-upload
              action="/dev-api/common/upload"
              :limit="1"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
            >
              <el-button>选择文件</el-button>
            </el-upload>
          </div>
          <div v-if="resumeFile" class="compact-file">
            <i class="fas fa-file-circle-check"></i>
            <span>{{ resumeFile.name }}</span>
            <em>已加入我的简历</em>
          </div>
          <el-form label-position="top" class="profile-form">
            <div class="form-columns">
              <el-form-item label="姓名"><el-input v-model="profile.name" placeholder="请输入姓名" /></el-form-item>
              <el-form-item label="联系电话"><el-input v-model="profile.phone" placeholder="请输入手机号" /></el-form-item>
              <el-form-item label="电子邮箱"><el-input v-model="profile.email" placeholder="请输入邮箱" /></el-form-item>
              <el-form-item label="所在学校"><el-input v-model="profile.school" placeholder="请输入学校" /></el-form-item>
              <el-form-item label="所学专业"><el-input v-model="profile.major" placeholder="请输入专业" /></el-form-item>
              <el-form-item label="学历"><el-select v-model="profile.education" style="width:100%"><el-option v-for="item in educationOptions" :key="item" :label="item" :value="item" /></el-select></el-form-item>
              <el-form-item label="目标岗位"><el-input v-model="intent.job" placeholder="例如：Java 开发工程师" /></el-form-item>
              <el-form-item label="期望城市"><el-select v-model="intent.city" multiple style="width:100%"><el-option v-for="city in cities" :key="city" :label="city" :value="city" /></el-select></el-form-item>
            </div>
            <el-form-item label="优势技能"><el-select v-model="intent.skills" multiple filterable allow-create style="width:100%"><el-option v-for="skill in skills" :key="skill" :label="skill" :value="skill" /></el-select></el-form-item>
            <el-form-item label="个人简介"><el-input v-model="profile.summary" type="textarea" :rows="3" placeholder="介绍你的能力、优势与求职方向" /></el-form-item>
            <el-form-item label="项目经历"><el-input v-model="profile.project" type="textarea" :rows="3" placeholder="填写项目名称、承担角色和项目成果" /></el-form-item>
          </el-form>
          <div class="resume-actions">
            <el-button class="generate-btn" @click="generateResume">保存到我的简历</el-button>
            <el-button type="primary" @click="resetProfile">清空重填</el-button>
          </div>
        </div>

        <div class="panel resume-preview-panel">
          <div class="panel-title"><div><span>02</span><h2>简历预览</h2></div><small>实时生成</small></div>
          <article class="resume-paper">
            <header><div><h2>{{ profile.name || '你的姓名' }}</h2><p>{{ intent.job || '目标岗位' }}</p></div><span>个人简历</span></header>
            <div class="contact-line"><span>{{ profile.phone || '联系电话' }}</span><span>{{ profile.email || '电子邮箱' }}</span><span>{{ intent.city.join(' / ') || '期望城市' }}</span></div>
            <section><h3>教育背景</h3><p><b>{{ profile.school || '学校名称' }}</b><span>{{ profile.major || '专业' }} · {{ profile.education }}</span></p></section>
            <section><h3>个人简介</h3><p>{{ profile.summary || '填写左侧信息后，这里将实时生成个人简介。' }}</p></section>
            <section><h3>专业技能</h3><div class="preview-skills"><span v-for="skill in intent.skills" :key="skill">{{ skill }}</span><em v-if="!intent.skills.length">暂未填写技能</em></div></section>
            <section><h3>项目经历</h3><p>{{ profile.project || '填写项目经历，突出你的职责、技术方案和量化成果。' }}</p></section>
          </article>
        </div>
      </section>

      <section class="history-section">
        <div class="history-head">
          <div>
            <span>MY RESUMES</span>
            <h2>我的简历</h2>
            <p>统一管理简历版本，并选择任意简历进行岗位解析匹配。</p>
          </div>
          <em>共 {{ resumeHistory.length }} 份</em>
        </div>
        <div class="history-list">
          <article v-for="resume in resumeHistory" :key="resume.id">
            <div class="resume-icon" :class="resume.type">
              <i :class="resume.type === 'generated' ? 'fas fa-wand-magic-sparkles' : 'fas fa-file-arrow-up'"></i>
            </div>
            <div class="resume-info">
              <div>
                <span :class="['type-tag', resume.type]">
                  {{ resume.type === 'generated' ? '智能生成' : '本地上传' }}
                </span>
                <time>{{ resume.createdAt }}</time>
              </div>
              <h3>{{ resume.name }}</h3>
              <p>{{ resume.targetJob }} · {{ resume.city }} · {{ resume.completeness }}% 完整度</p>
            </div>
            <div class="resume-actions-list">
              <button type="button" @click="showResumeDetail(resume)">查看详情</button>
              <button type="button" @click="downloadResume(resume)">下载到本地</button>
              <button type="button" class="match-button" @click="matchResume(resume)">岗位解析匹配</button>
              <template v-if="resume.type === 'generated'">
                <button type="button" class="extra" @click="editResume(resume)">继续编辑</button>
                <button type="button" class="extra" @click="regenerateResume(resume)">重新生成</button>
              </template>
            </div>
          </article>
        </div>
        <div class="history-footer">
          <router-link to="/candidate/skillProfile">查看我的个人画像 <i class="fas fa-arrow-right"></i></router-link>
        </div>
      </section>
    </main>

    <el-dialog v-model="detailVisible" title="完整简历详情" width="820px">
      <div v-if="selectedResume" class="resume-editor">
        <header>
          <div><span>{{ selectedResume.type === 'generated' ? '智能生成简历' : '上传简历' }}</span><h2>{{ selectedResume.name }}</h2></div>
          <el-switch v-model="detailEditing" active-text="编辑模式" />
        </header>
        <section><h3>基本信息</h3><div class="editor-grid"><label>姓名<input v-model="selectedResume.content.name" :disabled="!detailEditing"></label><label>目标岗位<input v-model="selectedResume.targetJob" :disabled="!detailEditing"></label><label>联系电话<input v-model="selectedResume.content.phone" :disabled="!detailEditing"></label><label>电子邮箱<input v-model="selectedResume.content.email" :disabled="!detailEditing"></label><label>期望城市<input v-model="selectedResume.city" :disabled="!detailEditing"></label><label>工作年限<input v-model="selectedResume.content.experience" :disabled="!detailEditing"></label></div></section>
        <section><h3>个人简介</h3><textarea v-model="selectedResume.content.summary" :disabled="!detailEditing"></textarea></section>
        <section><div class="editor-title"><h3>教育经历</h3><button v-if="detailEditing" @click="addResumeItem('education')">＋ 添加</button></div><div v-for="(item,index) in selectedResume.content.education" :key="index" class="editable-item"><div><input v-model="item.school" :disabled="!detailEditing" placeholder="学校"><input v-model="item.major" :disabled="!detailEditing" placeholder="专业"><input v-model="item.period" :disabled="!detailEditing" placeholder="时间"></div><button v-if="detailEditing" @click="removeResumeItem('education',index)">删除</button></div></section>
        <section><div class="editor-title"><h3>项目经历</h3><button v-if="detailEditing" @click="addResumeItem('projects')">＋ 添加</button></div><div v-for="(item,index) in selectedResume.content.projects" :key="index" class="editable-item project-item"><div><input v-model="item.name" :disabled="!detailEditing" placeholder="项目名称"><input v-model="item.role" :disabled="!detailEditing" placeholder="项目角色"><textarea v-model="item.description" :disabled="!detailEditing" placeholder="项目描述"></textarea></div><button v-if="detailEditing" @click="removeResumeItem('projects',index)">删除</button></div></section>
        <section><div class="editor-title"><h3>技能清单</h3><button v-if="detailEditing" @click="addResumeItem('skills')">＋ 添加技能</button></div><div class="editor-skills"><div v-for="(skill,index) in selectedResume.content.skills" :key="index"><input v-model="selectedResume.content.skills[index]" :disabled="!detailEditing"><button v-if="detailEditing" @click="removeResumeItem('skills',index)">×</button></div></div></section>
      </div>
      <template #footer><el-button @click="detailVisible=false">关闭</el-button><el-button v-if="detailEditing" type="primary" @click="saveResumeDetail">保存修改</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';

const resumeFile = ref(null);
const route = useRoute();
const router = useRouter();
const parsing = ref(false);
const detailVisible = ref(false);
const selectedResume = ref(null);
const detailEditing = ref(false);
const cities = ["北京", "上海", "杭州", "深圳", "广州", "成都", "南京", "武汉"];
const skills = ["Java", "Vue", "Python", "SQL", "数据分析", "产品设计", "机器学习", "项目管理"];
const educationOptions = ['专科', '本科', '硕士', '博士'];

const profile = reactive({
  name: '林晓',
  phone: '138****6688',
  email: 'linxiao@example.com',
  school: '信息工程大学',
  major: '软件工程',
  education: '本科',
  summary: '具备扎实的软件开发基础，善于将业务需求转化为可靠的技术方案。',
  project: '参与智能招聘平台建设，负责岗位匹配与用户画像模块，接口响应速度提升 35%。',
});

const intent = reactive({
  job: "",
  city: [],
  skills: [],
  stage: "准备简历",
  note: "",
});
const resumeHistory = ref([
  { id: 1, type: 'generated', name: 'Java后端开发_智能简历_v2.pdf', targetJob: 'Java 后端开发工程师', city: '杭州', completeness: 92, createdAt: '2026-07-20 10:35', content: createResumeContent() },
  { id: 2, type: 'uploaded', name: '林晓_个人简历.pdf', targetJob: 'AI 应用工程师', city: '上海', completeness: 78, createdAt: '2026-07-19 16:20', content: createResumeContent() },
]);

/**
 * 创建一份完整的默认简历内容。
 * @returns {Object} 可编辑的简历内容对象。
 */
function createResumeContent() {
  return { name: '林晓', phone: '138****6688', email: 'linxiao@example.com', experience: '3 年', summary: '具备扎实的 Java 后端开发能力，熟悉微服务、数据库和缓存技术，拥有企业级项目实践经验。', education: [{ school: '信息工程大学', major: '软件工程 · 本科', period: '2019.09 - 2023.06' }], projects: [{ name: '企业智能招聘平台', role: '后端核心开发', description: '负责岗位匹配、用户画像和推荐模块开发，接口响应时间降低 35%。' }], skills: ['Java', 'Spring Boot', 'MySQL', 'Redis', 'Docker'] };
}

/**
 * 根据填写的求职资料生成一份可继续编辑的完整简历。
 * @returns {void} 更新当前简历文件并显示生成结果。
 */
function generateResume() {
  resumeFile.value = {
    name: `${intent.job || '目标岗位'}_智能生成简历.pdf`,
    url: '已根据个人资料生成，可继续解析和完善',
  };
  resumeHistory.value.unshift({
    id: Date.now(),
    type: 'generated',
    name: resumeFile.value.name,
    targetJob: intent.job || '待确定',
    city: intent.city.join('、') || '城市不限',
    completeness: 90,
    createdAt: new Date().toLocaleString('zh-CN'),
    content: {
      ...createResumeContent(),
      name: profile.name,
      phone: profile.phone,
      email: profile.email,
      summary: profile.summary,
      education: [{
        school: profile.school,
        major: `${profile.major} · ${profile.education}`,
        period: '在读 / 已毕业',
      }],
      projects: [{ name: '核心项目', role: '项目成员', description: profile.project }],
      skills: [...intent.skills],
    },
  });
  ElMessage.success('完整简历已生成');
}

/**
 * 清空个人信息表单，便于重新生成一份简历。
 * @returns {void} 重置个人资料、岗位意向与技能信息。
 */
function resetProfile() {
  Object.assign(profile, {
    name: '',
    phone: '',
    email: '',
    school: '',
    major: '',
    education: '本科',
    summary: '',
    project: '',
  });
  intent.job = '';
  intent.city = [];
  intent.skills = [];
}

/**
 * 使用指定简历进入岗位解析，并携带简历与求职意向信息。
 * @param {Object} resume 需要用于岗位匹配的简历。
 * @returns {Promise<import('vue-router').NavigationFailure|void|undefined>} 路由跳转结果。
 */
function matchResume(resume) {
  return router.push({
    path: '/candidate/jobParse',
    query: {
      resumeId: resume.id,
      resumeName: resume.name,
      job: resume.targetJob,
    },
  });
}

/**
 * 使用岗位列表传入的查询参数预填岗位意向。
 * @returns {void} 更新表单初始值。
 */
onMounted(() => {
  if (route.query.job) intent.job = String(route.query.job);
  if (route.query.city) intent.city = [String(route.query.city)];
});

const handleUploadSuccess = (response, file) => {
  resumeFile.value = {
    name: response?.originalFilename || file.name,
    url: response?.url || "",
  };
  resumeHistory.value.unshift({
    id: Date.now(),
    type: 'uploaded',
    name: resumeFile.value.name,
    targetJob: intent.job || '待确定',
    city: intent.city.join('、') || '城市不限',
    completeness: 75,
    createdAt: new Date().toLocaleString('zh-CN'),
    content: createResumeContent(),
  });
  ElMessage.success("简历上传成功");
};

/**
 * 打开指定历史简历的详情弹窗。
 * @param {Object} resume 历史简历数据。
 * @returns {void} 更新当前详情数据。
 */
function showResumeDetail(resume) {
  if (!resume.content) resume.content = createResumeContent();
  selectedResume.value = resume;
  detailEditing.value = false;
  detailVisible.value = true;
}

/**
 * 向指定简历内容中添加一条经历或技能。
 * @param {string} type 内容类型。
 * @returns {void} 更新简历编辑数据。
 */
function addResumeItem(type) {
  if (type === 'skills') selectedResume.value.content.skills.push('新技能');
  if (type === 'education') selectedResume.value.content.education.push({ school: '', major: '', period: '' });
  if (type === 'projects') selectedResume.value.content.projects.push({ name: '', role: '', description: '' });
}

/**
 * 删除指定简历内容中的一条经历或技能。
 * @param {string} type 内容类型。
 * @param {number} index 要删除的索引。
 * @returns {void} 更新简历编辑数据。
 */
function removeResumeItem(type, index) {
  selectedResume.value.content[type].splice(index, 1);
}

/**
 * 保存完整简历的编辑结果。
 * @returns {void} 关闭编辑模式并提示保存成功。
 */
function saveResumeDetail() {
  detailEditing.value = false;
  ElMessage.success('简历修改已保存');
}

/**
 * 将指定历史简历下载到本地。
 * @param {Object} resume 历史简历数据。
 * @returns {void} 生成本地文件并触发下载。
 */
function downloadResume(resume) {
  const content = `简历名称：${resume.name}\n目标岗位：${resume.targetJob}\n期望城市：${resume.city}`;
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = resume.name.replace(/\.pdf$/i, '.txt');
  link.click();
  URL.revokeObjectURL(url);
}

/**
 * 将智能生成简历载入当前编辑表单。
 * @param {Object} resume 智能生成的历史简历。
 * @returns {void} 恢复目标岗位与城市信息。
 */
function editResume(resume) {
  intent.job = resume.targetJob;
  intent.city = resume.city === '城市不限' ? [] : resume.city.split('、');
  ElMessage.success('简历内容已载入编辑区');
}

/**
 * 使用历史信息重新生成智能简历。
 * @param {Object} resume 智能生成的历史简历。
 * @returns {void} 更新生成时间并显示提示。
 */
function regenerateResume(resume) {
  resume.createdAt = new Date().toLocaleString('zh-CN');
  resume.completeness = Math.min(100, resume.completeness + 2);
  ElMessage.success('简历已重新生成');
}

const handleUploadError = () => {
  ElMessage.error("上传失败，请检查后端服务是否已启动");
};

/**
 * 解析简历并生成个人画像，随后进入人岗匹配页面。
 * @returns {Promise<void>} 解析完成后的页面跳转结果。
 */
const parseResume = async () => {
  if (!resumeFile.value) {
    ElMessage.warning('请先上传简历');
    return;
  }

  if (!intent.job) {
    ElMessage.warning('请先填写目标岗位');
    return;
  }
  parsing.value = true;
  await new Promise((resolve) => setTimeout(resolve, 800));
  parsing.value = false;
  ElMessage.success('简历解析完成，个人画像已更新');
  router.push({ path: '/candidate/skillProfile', query: { job: intent.job } });
};
</script>

<style scoped>
.candidate-tool-page {
  min-height: 100vh;
  background: linear-gradient(145deg, #eaf7f8 0%, #f3f8fa 48%, #e6f2f5 100%);
}

.tool-shell {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 48px;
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

.page-head p {
  margin: 0 0 6px;
  color: #a5f3fc;
  font-size: 12px;
  font-weight: 800;
}

.page-head h1 {
  margin: 0;
  color: #fff;
  font-size: 32px;
}

.page-head > div > span {
  display: block;
  margin-top: 6px;
  color: #d4f0f3;
}


.panel p,
.upload-tip,
.file-card p {
  color: #64748b;
  line-height: 1.7;
}

.content-grid {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 18px;
  align-items: stretch;
}

.content-grid > .panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
}

.profile-form {
  flex: 1;
}

.resume-preview-panel .resume-paper {
  flex: 1;
  box-sizing: border-box;
}

.panel-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.panel-title > div {
  display: flex;
  align-items: center;
  gap: 9px;
}

.panel-title > div > span {
  display: grid;
  width: 28px;
  height: 28px;
  place-items: center;
  color: #fff;
  font-size: 12px;
  font-weight: 800;
  background: #0e8297;
  border-radius: 8px;
}

.panel-title h2 {
  margin: 0;
}

.panel-title small {
  color: #7c929a;
}

.compact-upload {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 12px 14px;
  margin-bottom: 18px;
  background: #f2fafb;
  border: 1px dashed #9bcbd1;
  border-radius: 9px;
}

.upload-copy {
  display: flex;
  align-items: center;
  gap: 10px;
}

.upload-copy > i {
  color: #0e8297;
  font-size: 20px;
}

.upload-copy b,
.upload-copy small {
  display: block;
}

.upload-copy b {
  color: #28515d;
  font-size: 13px;
}

.upload-copy small {
  margin-top: 3px;
  color: #789098;
  font-size: 11px;
}

.compact-file {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  margin: -8px 0 14px;
  color: #27705e;
  font-size: 12px;
  background: #e8f8ef;
  border-radius: 7px;
}

.compact-file > i {
  color: #20a568;
}

.compact-file em {
  margin-left: auto;
  color: #4f8c72;
  font-style: normal;
}

.form-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 12px;
}

.resume-paper {
  min-height: 520px;
  padding: 26px 30px;
  color: #294c58;
  background: #fff;
  border: 1px solid #d8e7e9;
  border-radius: 10px;
  box-shadow: 0 8px 18px rgba(33, 75, 87, 0.08);
}

.resume-paper > header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 2px solid #0e8297;
}

.resume-paper > header h2 {
  margin: 0 0 5px;
  color: #123f4d;
  font-size: 26px;
}

.resume-paper > header p,
.resume-paper > header span {
  margin: 0;
  color: #0e8297;
}

.contact-line {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  padding: 12px 0;
  color: #617b84;
  font-size: 12px;
}

.resume-paper section {
  padding: 12px 0;
  border-top: 1px solid #e6eff0;
}

.resume-paper section h3 {
  margin: 0 0 7px;
  color: #0e8297;
  font-size: 14px;
}

.resume-paper section p {
  margin: 0;
  color: #607983;
  line-height: 1.7;
}

.resume-paper section p span {
  float: right;
  color: #8aa0a7;
}

.preview-skills {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
}

.preview-skills span {
  padding: 5px 9px;
  color: #0e7486;
  font-size: 12px;
  background: #e4f7f8;
  border-radius: 6px;
}

.preview-skills em {
  color: #9aadb2;
  font-style: normal;
}

.match-button {
  color: #fff !important;
  background: #0e8297 !important;
  border-color: #0e8297 !important;
}

.panel {
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid #c8e3e7;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 78, 92, 0.1);
  backdrop-filter: blur(6px);
}

.panel h2 {
  margin: 0 0 18px;
  color: #155e6d;
}

.upload-panel :deep(.el-upload) {
  width: 100%;
}

.upload-panel :deep(.el-upload-dragger) {
  width: 100%;
  min-height: 230px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: linear-gradient(145deg, #f4fdfe, #e8f7f8);
  border-color: #91cfd6;
}

.upload-icon {
  color: #0891b2;
  font-size: 46px;
  margin: 0 auto 14px;
  display: block;
  text-align: center;
}

.file-card {
  margin-top: 18px;
  display: flex;
  gap: 14px;
  align-items: flex-start;
  border-radius: 8px;
  background: #ecfeff;
  padding: 14px;
}

.file-card i {
  color: #0891b2;
  font-size: 24px;
}

.file-card p {
  margin: 6px 0 0;
  word-break: break-all;
}

.resume-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.resume-actions .el-button {
  width: 100%;
  margin: 0;
}

.generate-btn {
  color: #0e7486;
  border-color: #7ec7d0;
  background: #e8f8fa;
}

.history-section {
  padding: 24px;
  margin-top: 18px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid #c8e3e7;
  border-radius: 14px;
  box-shadow: 0 12px 28px rgba(15, 78, 92, 0.08);
}

.history-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 16px;
}

.history-head > div > span {
  color: #0e8297;
  font-size: 12px;
  font-weight: 800;
}

.history-head h2 {
  margin: 5px 0;
  color: #155e6d;
}

.history-head p,
.history-head em {
  margin: 0;
  color: #71858e;
  font-style: normal;
}

.history-list {
  display: grid;
  gap: 10px;
}

.history-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 14px;
}

.history-footer a {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #0e8297;
  font-weight: 700;
  text-decoration: none;
}

.history-list article {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 15px;
  background: #f6fbfc;
  border: 1px solid #dfedef;
  border-radius: 11px;
}

.resume-icon {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #fff;
  background: #0e8297;
  border-radius: 11px;
}

.resume-icon.uploaded {
  background: #6b7bd6;
}

.resume-info {
  flex: 1;
  min-width: 0;
}

.resume-info > div {
  display: flex;
  align-items: center;
  gap: 9px;
}

.type-tag {
  padding: 4px 7px;
  color: #08798c;
  font-size: 11px;
  background: #dff5f7;
  border-radius: 5px;
}

.type-tag.uploaded {
  color: #5361b6;
  background: #eceeff;
}

.resume-info time {
  color: #91a0a6;
  font-size: 11px;
}

.resume-info h3 {
  margin: 8px 0 4px;
  overflow: hidden;
  color: #294c58;
  font-size: 15px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resume-info p {
  margin: 0;
  color: #71858e;
  font-size: 12px;
}

.resume-actions-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 7px;
}

.resume-actions-list button {
  padding: 8px 10px;
  color: #0e7486;
  font-size: 12px;
  cursor: pointer;
  background: #fff;
  border: 1px solid #94cfd6;
  border-radius: 7px;
}

.resume-actions-list button.extra {
  color: #fff;
  background: #0e8297;
  border-color: #0e8297;
}

.resume-editor > header,.editor-title{display:flex;align-items:center;justify-content:space-between}.resume-editor > header span{color:#0e8297;font-size:12px;font-weight:800}.resume-editor > header h2{margin:5px 0}.resume-editor section{padding-top:16px;margin-top:16px;border-top:1px solid #e4edef}.resume-editor section h3{margin:0 0 12px;color:#28515d}.editor-grid{display:grid;grid-template-columns:1fr 1fr;gap:10px}.editor-grid label{color:#71858e;font-size:12px}.editor-grid input,.editable-item input,.resume-editor textarea,.editor-skills input{width:100%;box-sizing:border-box;margin-top:5px;padding:9px;color:#294c58;background:#fff;border:1px solid #cfe1e4;border-radius:7px}.resume-editor input:disabled,.resume-editor textarea:disabled{background:#f4f8f9;border-color:#e1eaec}.resume-editor textarea{min-height:82px;resize:vertical}.editor-title button,.editable-item>button,.editor-skills button{color:#0e8297;cursor:pointer;background:none;border:0}.editable-item{display:flex;gap:10px;padding:11px;margin-bottom:8px;background:#f5fafb;border-radius:8px}.editable-item>div{display:grid;grid-template-columns:1.2fr 1fr .8fr;gap:8px;flex:1}.project-item>div{grid-template-columns:1fr 1fr}.project-item textarea{grid-column:1/-1}.editor-skills{display:flex;flex-wrap:wrap;gap:8px}.editor-skills>div{display:flex;align-items:center;gap:2px}.editor-skills input{width:120px;margin:0}.editor-skills button{font-size:18px}.editor-title h3{margin-bottom:0!important}

@media (max-width: 900px) {
  .page-head {
    align-items: flex-start;
    padding: 24px;
  }

  .content-grid,
  .resume-actions {
    grid-template-columns: 1fr;
  }

  .history-list article {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .resume-actions-list {
    width: 100%;
    justify-content: flex-start;
    padding-left: 56px;
  }

  .editor-grid,
  .editable-item > div,
  .project-item > div {
    grid-template-columns: 1fr;
  }

  .form-columns {
    grid-template-columns: 1fr;
  }
}
</style>
