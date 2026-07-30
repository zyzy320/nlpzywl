<template>
  <div class="candidate-tool-page">
    <CandidateNavbar />
    <main class="tool-shell">
      <section class="page-head">
        <div>
          <p>RESUME BUILDER</p>
          <h1>生成简历</h1>
          <span>上传简历素材并填写相关信息，一键生成完整的个人简历</span>
        </div>
      </section>

      <section class="content-grid">
        <div class="panel profile-form-panel">
          <div class="panel-title">
            <div>
              <i class="fas fa-pen-to-square"></i>
              <h2>填写简历信息</h2>
            </div>
          </div>

          <div class="compact-upload">
            <div class="upload-copy">
              <i class="fas fa-file-arrow-up"></i>
              <div>
                <b>上传简历</b>
                <small>支持 PDF、Word，上传后会自动加入我的简历</small>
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

          <el-form
            ref="profileFormRef"
            :model="profile"
            :rules="profileRules"
            label-position="top"
            class="profile-form"
          >
            <el-form-item label="个人照片">
              <el-upload
                class="photo-uploader"
                action="/dev-api/common/upload"
                :show-file-list="false"
                :on-success="handlePhotoSuccess"
                :on-error="handlePhotoError"
              >
                <div class="photo-drop">
                  <img v-if="profile.photo" :src="profile.photo" alt="个人照片" />
                  <template v-else>
                    <i class="fas fa-cloud-arrow-up"></i>
                    <span>点击或拖放图片到此处上传</span>
                    <small>建议尺寸：200x200像素</small>
                  </template>
                </div>
              </el-upload>
            </el-form-item>

            <el-form-item label="姓名" prop="name">
              <el-input v-model="profile.name" placeholder="例如：张三" />
            </el-form-item>
            <el-form-item label="求职意向" prop="jobIntent">
              <el-input v-model="profile.jobIntent" placeholder="例如：前端开发工程师" />
            </el-form-item>
            <el-form-item label="电子邮箱" prop="email">
              <el-input v-model="profile.email" placeholder="例如：example@email.com" />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="profile.phone" placeholder="例如：13800138000" />
            </el-form-item>
            <el-form-item label="所在城市">
              <el-input v-model="profile.city" placeholder="例如：河南郑州" />
            </el-form-item>
            <el-form-item label="教育背景" prop="education">
              <el-input
                v-model="profile.education"
                type="textarea"
                :rows="4"
                placeholder="例如：北京大学 · 计算机科学与技术 · 本科 (2016-2020)"
              />
            </el-form-item>
            <el-form-item label="工作经历">
              <el-input
                v-model="profile.work"
                type="textarea"
                :rows="4"
                placeholder="例如：腾讯 · 前端开发工程师 (2020-至今)&#10;- 负责公司产品的前端开发&#10;- 优化网站性能，提升用户体验"
              />
            </el-form-item>
            <el-form-item label="专业技能" prop="skills">
              <el-input
                v-model="profile.skills"
                type="textarea"
                :rows="5"
                placeholder="例如：&#10;- HTML5, CSS3, JavaScript&#10;- React, Vue.js&#10;- Node.js, Express&#10;- Git, Webpack"
              />
            </el-form-item>
            <el-form-item label="获奖证书">
              <el-upload
                class="cert-uploader"
                action="/dev-api/common/upload"
                :file-list="profile.certificates"
                :on-success="handleCertSuccess"
                :on-error="handleCertError"
                :on-remove="handleCertRemove"
                accept="image/*,.pdf,.doc,.docx"
                multiple
              >
                <div class="cert-drop">
                  <i class="fas fa-cloud-arrow-up"></i>
                  <span>点击或拖放证书到此处上传</span>
                  <small>支持图片、PDF、Word</small>
                </div>
              </el-upload>
            </el-form-item>
          </el-form>

          <div class="resume-actions">
            <el-button type="primary" class="generate-btn" @click="generateResume">
              <i class="fas fa-file-pdf"></i>
              生成PDF简历
            </el-button>
            <el-button class="reset-btn" @click="resetProfile">
              <i class="fas fa-rotate-right"></i>
              重置表单
            </el-button>
          </div>
        </div>

        <div class="panel resume-preview-panel">
          <div class="panel-title">
            <div>
              <i class="fas fa-eye"></i>
              <h2>简历预览</h2>
            </div>
          </div>

          <article class="resume-paper">
            <header class="preview-header">
              <div class="preview-avatar">
                <img v-if="profile.photo" :src="profile.photo" alt="个人照片" />
                <i v-else class="fas fa-user"></i>
              </div>
              <div class="preview-basic">
                <h2>{{ profile.name || '您的姓名' }}</h2>
                <p>{{ profile.jobIntent || '求职意向' }}</p>
                <span><i class="fas fa-envelope"></i>{{ profile.email || '电子邮箱' }}</span>
                <span><i class="fas fa-phone"></i>{{ profile.phone || '联系电话' }}</span>
                <span><i class="fas fa-location-dot"></i>{{ profile.city || '所在城市' }}</span>
              </div>
            </header>

            <section>
              <h3><i class="fas fa-graduation-cap"></i>教育背景</h3>
              <p>{{ profile.education || '在这里填写您的教育背景信息' }}</p>
            </section>
            <section>
              <h3><i class="fas fa-briefcase"></i>工作经历</h3>
              <p>{{ profile.work || '在这里填写您的工作经历信息' }}</p>
            </section>
            <section>
              <h3><i class="fas fa-code"></i>专业技能</h3>
              <p>{{ profile.skills || '在这里填写您的专业技能信息' }}</p>
            </section>
            <section v-if="profile.certificates.length">
              <h3><i class="fas fa-award"></i>获奖证书</h3>
              <div class="cert-list">
                <span v-for="cert in profile.certificates" :key="cert.name">{{ cert.name }}</span>
              </div>
            </section>
          </article>
        </div>
      </section>

      <section class="history-section">
        <div class="history-head">
          <div>
            <span>MY RESUMES</span>
            <h2>我的简历</h2>
            <p>统一管理简历版本，并选择任意简历进行人岗匹配。</p>
          </div>
          <em>共 {{ resumeHistory.length }} 份</em>
        </div>
        <div class="history-list">
          <article v-for="resume in resumeHistory" :key="resume.id" :class="{ current: resume.id === currentResumeId }">
            <div class="resume-icon" :class="resume.type">
              <i :class="resume.type === 'generated' ? 'fas fa-wand-magic-sparkles' : resume.type === 'uploaded' ? 'fas fa-file-arrow-up' : 'fas fa-file-lines'"></i>
            </div>
            <div class="resume-info">
              <div>
                <span :class="['type-tag', resume.type]">
                  {{ resume.type === 'generated' ? '智能生成' : resume.type === 'uploaded' ? '本地上传' : '原始简历' }}
                </span>
                <time>{{ resume.createdAt }}</time>
                <em v-if="resume.id === currentResumeId" class="current-badge">当前简历</em>
              </div>
              <h3>{{ resume.name }}</h3>
              <p>{{ resume.targetJob }} · {{ resume.city }} · {{ resume.completeness }}% 完整度</p>
            </div>
            <div class="resume-actions-list">
              <button type="button" @click="showResumeDetail(resume)">查看详情</button>
              <button type="button" @click="downloadResume(resume)">下载到本地</button>
              <button type="button" class="match-button" @click="matchResume(resume)">人岗匹配</button>
              <template v-if="resume.type === 'generated'">
                <button type="button" class="extra" @click="editResume(resume)">继续编辑</button>
              </template>
              <button type="button" class="current-btn" :disabled="resume.id === currentResumeId" @click="setCurrentResume(resume)">
                {{ resume.id === currentResumeId ? '已设为当前' : '设为当前简历' }}
              </button>
              <button type="button" class="delete-btn" @click="deleteResume(resume)">删除</button>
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
          <div>
            <span>{{ selectedResume.type === 'generated' ? '智能生成简历' : selectedResume.type === 'uploaded' ? '上传简历' : '原始简历' }}</span>
            <h2>{{ selectedResume.name }}</h2>
          </div>
          <el-switch v-model="detailEditing" active-text="编辑模式" />
        </header>
        <section>
          <h3>基本信息</h3>
          <div class="editor-grid">
            <label>姓名<input v-model="selectedResume.content.name" :disabled="!detailEditing"></label>
            <label>求职意向<input v-model="selectedResume.targetJob" :disabled="!detailEditing"></label>
            <label>联系电话<input v-model="selectedResume.content.phone" :disabled="!detailEditing"></label>
            <label>电子邮箱<input v-model="selectedResume.content.email" :disabled="!detailEditing"></label>
            <label>所在城市<input v-model="selectedResume.city" :disabled="!detailEditing"></label>
          </div>
        </section>
        <section>
          <textarea v-model="selectedResume.content.educationText" :disabled="!detailEditing" placeholder="教育背景"></textarea>
        </section>
        <section>
          <textarea v-model="selectedResume.content.workText" :disabled="!detailEditing" placeholder="工作经历"></textarea>
        </section>
        <section>
          <textarea v-model="selectedResume.content.skillsText" :disabled="!detailEditing" placeholder="专业技能"></textarea>
        </section>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="detailEditing" type="primary" @click="saveResumeDetail">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { listCandidateResumes, createCandidateResume, deleteCandidateResume } from '@/api/candidate/resume';
import useResumeStore from '@/store/modules/resume';

const resumeStore = useResumeStore();
const resumeFile = ref(null);
const route = useRoute();
const router = useRouter();
const detailVisible = ref(false);
const selectedResume = ref(null);
const detailEditing = ref(false);
const currentResumeId = computed(() => resumeStore.currentResumeId);
const profileFormRef = ref(null);

const profile = reactive({
  photo: '',
  name: '林晓',
  jobIntent: '人工智能技术',
  email: '123@qq.com',
  phone: '123456',
  city: '郑州',
  education: '',
  work: '',
  skills: '',
  certificates: [],
});

const profileRules = {
  name: [{ required: true, whitespace: true, message: '请输入姓名', trigger: 'blur' }],
  jobIntent: [{ required: true, whitespace: true, message: '请输入求职意向', trigger: 'blur' }],
  email: [
    { required: true, whitespace: true, message: '请输入电子邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的电子邮箱', trigger: ['blur', 'change'] },
  ],
  phone: [{ required: true, whitespace: true, message: '请输入联系电话', trigger: 'blur' }],
  education: [{ required: true, whitespace: true, message: '请填写教育背景', trigger: 'blur' }],
  skills: [{ required: true, whitespace: true, message: '请填写专业技能', trigger: 'blur' }],
};

const resumeHistory = ref([]);

function parseResumeArray(value) {
  if (Array.isArray(value)) return value.map(String).filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    return Array.isArray(parsed) ? parsed.map(String).filter(Boolean) : [];
  } catch {
    return String(value).split(/[,，、|\n]/).map((item) => item.trim()).filter(Boolean);
  }
}

function calculateDatabaseCompleteness(resume) {
  const fields = [
    resume.realName,
    parseResumeArray(resume.targetPositions).length,
    resume.education,
    resume.workYears,
    parseResumeArray(resume.skills).length,
    resume.projectExperience,
    parseResumeArray(resume.certificates).length,
    resume.professionalSummary,
  ];
  return Math.round((fields.filter(Boolean).length / fields.length) * 100);
}

function normalizeDatabaseResume(resume) {
  const targets = parseResumeArray(resume.targetPositions);
  const skills = parseResumeArray(resume.skills);
  const certificates = parseResumeArray(resume.certificates);
  return {
    id: resume.id,
    type: 'generated',
    name: resume.resumeName,
    targetJob: targets[0] || '待确定',
    city: '城市不限',
    completeness: calculateDatabaseCompleteness(resume),
    createdAt: resume.updatedAt || resume.createdAt || '暂无',
    isDefault: Boolean(resume.isDefault),
    content: {
      name: resume.realName || '',
      phone: '',
      email: '',
      educationText: [
        resume.education ? `最高学历：${resume.education}` : '',
        resume.workYears != null ? `工作/项目年限：${resume.workYears} 年` : '',
        resume.professionalSummary || '',
      ].filter(Boolean).join('\n'),
      workText: resume.projectExperience || '',
      skillsText: skills.join('、'),
      certificatesText: certificates.join('、'),
    },
  };
}

async function loadResumeHistory() {
  try {
    const response = await listCandidateResumes();
    resumeHistory.value = (response.data || []).map(normalizeDatabaseResume);
    const defaultResume = resumeHistory.value.find((resume) => resume.isDefault) || resumeHistory.value[0];
    if (defaultResume) resumeStore.setCurrentResume(defaultResume.id);
  } catch {
    resumeHistory.value = [];
    ElMessage.error('我的简历加载失败，请稍后重试');
  }
}

function createResumeContent() {
  return {
    name: profile?.name || '林晓',
    phone: profile?.phone || '123456',
    email: profile?.email || '123@qq.com',
    educationText: profile?.education || '',
    workText: profile?.work || '',
    skillsText: profile?.skills || '',
  };
}

async function generateResume() {
  try {
    await profileFormRef.value?.validate();
  } catch {
    ElMessage.warning('请先填写带星号的必填信息');
    return;
  }

  resumeFile.value = {
    name: `${profile.jobIntent || '求职意向'}_${profile.name || '个人'}_智能生成简历.pdf`,
    url: '已根据个人资料生成',
  };
  // 保存到数据库
  try {
    await createCandidateResume({
      resumeName: resumeFile.value.name,
      realName: profile.name,
      targetPositions: JSON.stringify([profile.jobIntent]),
      education: profile.education,
      skills: JSON.stringify((profile.skills || '').split(/[,，;；、\s]+/).filter(Boolean)),
      projectExperience: profile.work,
      professionalSummary: profile.work,
    });
  } catch (e) { /* 本地也保留 */ }
  resumeHistory.value.unshift({
    id: Date.now(),
    type: 'generated',
    name: resumeFile.value.name,
    targetJob: profile.jobIntent || '待确定',
    city: profile.city || '城市不限',
    completeness: calculateCompleteness(),
    createdAt: new Date().toLocaleString('zh-CN'),
    content: createResumeContent(),
  });
  ElMessage.success('PDF简历已生成并加入我的简历');
  loadResumeHistory(); // 刷新数据库记录
}

function resetProfile() {
  Object.assign(profile, {
    photo: '',
    name: '',
    jobIntent: '',
    email: '',
    phone: '',
    city: '',
    education: '',
    work: '',
    skills: '',
  });
  profileFormRef.value?.clearValidate();
}

function calculateCompleteness() {
  const fields = ['name', 'jobIntent', 'email', 'phone', 'city', 'education', 'work', 'skills'];
  const filled = fields.filter((field) => String(profile[field] || '').trim()).length;
  return Math.round((filled / fields.length) * 100);
}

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

onMounted(() => {
  if (route.query.job) profile.jobIntent = String(route.query.job);
  if (route.query.city) profile.city = String(route.query.city);
  loadResumeHistory();
});

const handleUploadSuccess = (response, file) => {
  resumeFile.value = {
    name: response?.originalFilename || file.name,
    url: response?.url || '',
  };
  resumeHistory.value.unshift({
    id: Date.now(),
    type: 'uploaded',
    name: resumeFile.value.name,
    targetJob: profile.jobIntent || '待确定',
    city: profile.city || '城市不限',
    completeness: 75,
    createdAt: new Date().toLocaleString('zh-CN'),
    content: createResumeContent(),
  });
  ElMessage.success('简历上传成功，已加入我的简历');
};

const handleUploadError = () => {
  ElMessage.error('上传失败，请检查后端服务是否已启动');
};

const handlePhotoSuccess = (response, file) => {
  profile.photo = response?.url || URL.createObjectURL(file.raw);
};

const handlePhotoError = () => {
  ElMessage.error('照片上传失败，请重试');
};

const handleCertSuccess = (response, file) => {
  profile.certificates.push({
    name: file.name,
    url: response?.url || URL.createObjectURL(file.raw),
  });
};

const handleCertError = () => {
  ElMessage.error('证书上传失败，请重试');
};

const handleCertRemove = (file) => {
  const idx = profile.certificates.findIndex(f => f.name === file.name);
  if (idx > -1) profile.certificates.splice(idx, 1);
};

async function deleteResume(resume) {
  try {
    await ElMessageBox.confirm(`确定要删除简历「${resume.resumeName || resume.targetJob || '未命名'}」吗？`, '确认删除', { type: 'warning' });
    await deleteCandidateResume(resume.id);
    ElMessage.success('已删除');
    loadResumeHistory();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败');
  }
}

function setCurrentResume(resume) {
  resumeStore.setCurrentResume(resume.id);
  ElMessage.success(`已将「${resume.name}」设为当前简历`);
}

function showResumeDetail(resume) {
  if (!resume.content) resume.content = createResumeContent();
  selectedResume.value = resume;
  detailEditing.value = false;
  detailVisible.value = true;
}

function saveResumeDetail() {
  detailEditing.value = false;
  ElMessage.success('简历修改已保存');
}

function downloadResume(resume) {
  const content = [
    `简历名称：${resume.name}`,
    `目标岗位：${resume.targetJob}`,
    `所在城市：${resume.city}`,
    `姓名：${resume.content?.name || ''}`,
    `电话：${resume.content?.phone || ''}`,
    `邮箱：${resume.content?.email || ''}`,
    '',
    '教育背景',
    resume.content?.educationText || '',
    '',
    '工作经历',
    resume.content?.workText || '',
    '',
    '专业技能',
    resume.content?.skillsText || '',
  ].join('\n');
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = resume.name.replace(/\.pdf$/i, '.txt');
  link.click();
  URL.revokeObjectURL(url);
}

function editResume(resume) {
  profile.name = resume.content?.name || '';
  profile.jobIntent = resume.targetJob || '';
  profile.phone = resume.content?.phone || '';
  profile.email = resume.content?.email || '';
  profile.city = resume.city === '城市不限' ? '' : resume.city;
  profile.education = resume.content?.educationText || '';
  profile.work = resume.content?.workText || '';
  profile.skills = resume.content?.skillsText || '';
  ElMessage.success('简历内容已载入编辑区');
}

function regenerateResume(resume) {
  resume.createdAt = new Date().toLocaleString('zh-CN');
  resume.completeness = Math.min(100, resume.completeness + 2);
  ElMessage.success('简历已重新生成');
}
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
  min-height: 118px;
  padding: 24px 32px;
  margin-bottom: 22px;
  color: #fff;
  background: linear-gradient(120deg, #17677d, #0e8297);
  border-radius: 8px;
  box-shadow: 0 10px 26px rgba(45, 116, 165, 0.16);
}

.page-head p {
  margin: 0 0 6px;
  color: #dff3ff;
  font-size: 12px;
  font-weight: 800;
}

.page-head h1 {
  margin: 0;
  color: #fff;
  font-size: 32px;
}

.page-head span {
  display: block;
  margin-top: 6px;
  color: #edf8ff;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  align-items: stretch;
}

.panel {
  padding: 24px;
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid #c8e3e7;
  border-radius: 8px;
  box-shadow: 0 12px 28px rgba(68, 100, 130, 0.12);
}

.content-grid > .panel {
  display: flex;
  flex-direction: column;
  min-height: 720px;
}

.panel-title {
  padding-bottom: 12px;
  margin-bottom: 20px;
  border-bottom: 2px solid #0e8297;
}

.panel-title > div {
  display: flex;
  align-items: center;
  gap: 10px;
}

.panel-title i,
.resume-paper h3 i {
  color: #0e8297;
  font-size: 20px;
}

.panel-title h2 {
  margin: 0;
  color: #0e8297;
  font-size: 22px;
  font-weight: 800;
}

.compact-upload {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 12px 14px;
  margin-bottom: 16px;
  background: #f2fafb;
  border: 1px dashed #9bcbd1;
  border-radius: 8px;
}

.upload-copy {
  display: flex;
  align-items: center;
  gap: 10px;
}

.upload-copy > i {
  color: #0e8297;
  font-size: 22px;
}

.upload-copy b,
.upload-copy small {
  display: block;
}

.upload-copy b {
  color: #263746;
  font-size: 14px;
}

.upload-copy small {
  margin-top: 3px;
  color: #7a8b99;
  font-size: 12px;
}

.compact-file {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  margin-bottom: 14px;
  color: #27705e;
  font-size: 12px;
  background: #e8f8ef;
  border-radius: 7px;
}

.compact-file em {
  margin-left: auto;
  color: #4f8c72;
  font-style: normal;
}

.profile-form {
  flex: 1;
}

.profile-form :deep(.el-form-item__label) {
  color: #1f2d3d;
  font-weight: 800;
}

.profile-form :deep(.el-input__wrapper),
.profile-form :deep(.el-textarea__inner) {
  background: #fff;
  border-radius: 6px;
}

.profile-form :deep(.el-input__inner) {
  height: 42px;
}

.photo-uploader,
.photo-uploader :deep(.el-upload) {
  width: 100%;
}

.photo-drop {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  min-height: 180px;
  padding: 24px;
  color: #8a98a5;
  background: #f5fbff;
  border: 2px dashed #7ec7d0;
  border-radius: 8px;
  text-align: center;
  box-sizing: border-box;
}

.photo-drop i {
  margin-bottom: 18px;
  color: #0e8297;
  font-size: 38px;
}

.photo-drop span,
.photo-drop small {
  display: block;
}

.photo-drop img {
  width: 118px;
  height: 118px;
  object-fit: cover;
  border-radius: 50%;
}

.cert-uploader,
.cert-uploader :deep(.el-upload) {
  width: 100%;
}

.cert-drop {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 100%;
  min-height: 80px;
  padding: 10px;
  color: #8a98a5;
  background: #f5fbff;
  border: 2px dashed #7ec7d0;
  border-radius: 8px;
  text-align: center;
  box-sizing: border-box;
}

.cert-drop i {
  color: #0e8297;
  font-size: 24px;
}

.cert-drop span {
  font-size: 13px;
}

.cert-drop small {
  font-size: 11px;
}

.cert-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.cert-list span {
  padding: 4px 8px;
  color: #294c58;
  font-size: 12px;
  background: #f0f5f6;
  border-radius: 4px;
}

.resume-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 16px;
}

.resume-actions .el-button {
  min-width: 150px;
  height: 44px;
  margin: 0;
  font-weight: 800;
}

.generate-btn {
  background: #0e8297;
  border-color: #0e8297;
}

.reset-btn {
  color: #fff;
  background: #93a3a6;
  border-color: #93a3a6;
}

.resume-preview-panel .resume-paper {
  flex: 1;
}

.resume-paper {
  min-height: 630px;
  padding: 34px 28px;
  color: #273746;
  white-space: pre-line;
  background: #fff;
  border: 1px solid #e8edf2;
  border-radius: 6px;
  box-shadow: 0 8px 18px rgba(70, 92, 112, 0.08);
}

.preview-header {
  display: flex;
  align-items: center;
  gap: 28px;
  padding-bottom: 28px;
  border-bottom: 2px solid #0e8297;
}

.preview-avatar {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 120px;
  height: 120px;
  overflow: hidden;
  color: #111;
  background: #eff9ff;
  border: 4px solid #0e8297;
  border-radius: 50%;
}

.preview-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-basic h2 {
  margin: 0 0 10px;
  color: #273746;
  font-size: 28px;
}

.preview-basic p {
  margin: 0 0 6px;
  color: #7b8790;
  font-weight: 700;
}

.preview-basic span {
  display: block;
  margin-top: 5px;
  color: #7b8790;
  font-size: 14px;
}

.preview-basic span i {
  width: 18px;
  color: #8a8a8a;
}

.resume-paper section {
  padding: 22px 0 8px;
  border-bottom: 1px solid #edf1f4;
}

.resume-paper section h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 12px;
  color: #0e8297;
  font-size: 20px;
}

.resume-paper section p {
  min-height: 26px;
  margin: 0;
  color: #4b5964;
  line-height: 1.8;
}

.history-section {
  padding: 24px;
  margin-top: 22px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid #c8e3e7;
  border-radius: 8px;
  box-shadow: 0 12px 28px rgba(68, 100, 130, 0.1);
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
  color: #263746;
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

.history-list article {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 15px;
  background: #f7fbfe;
  border: 1px solid #e2edf5;
  border-radius: 8px;
}

.resume-icon {
  display: grid;
  flex: 0 0 auto;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #fff;
  background: #0e8297;
  border-radius: 8px;
}

.resume-icon.uploaded {
  background: #6b7bd6;
}

.resume-icon.original {
  background: #d48806;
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

.type-tag.original {
  color: #9a6a00;
  background: #fff7e6;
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

.resume-actions-list button.extra,
.match-button {
  color: #fff !important;
  background: #0e8297 !important;
  border-color: #0e8297 !important;
}

.history-list article.current {
  border-color: #0e8297;
  background: #eef9fb;
  box-shadow: 0 0 0 2px rgba(14, 130, 151, 0.15);
}

.current-badge {
  padding: 2px 8px;
  color: #fff;
  font-size: 11px;
  font-style: normal;
  background: #0e8297;
  border-radius: 4px;
}

.resume-actions-list button.current-btn {
  color: #0e8297;
  background: #fff;
  border: 1px solid #0e8297;
  border-style: dashed;
}

.resume-actions-list button.current-btn:disabled {
  color: #fff;
  background: #0e8297;
  border-style: solid;
  cursor: default;
  opacity: 0.7;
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

.resume-editor > header,
.editor-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.resume-editor > header span {
  color: #0e8297;
  font-size: 12px;
  font-weight: 800;
}

.resume-editor > header h2 {
  margin: 5px 0;
}

.resume-editor section {
  padding-top: 16px;
  margin-top: 16px;
  border-top: 1px solid #e4edef;
}

.resume-editor section h3 {
  margin: 0 0 12px;
  color: #28515d;
}

.editor-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.editor-grid label {
  color: #71858e;
  font-size: 12px;
}

.editor-grid input,
.resume-editor textarea {
  width: 100%;
  box-sizing: border-box;
  margin-top: 5px;
  padding: 9px;
  color: #294c58;
  background: #fff;
  border: 1px solid #cfe1e4;
  border-radius: 7px;
}

.resume-editor input:disabled,
.resume-editor textarea:disabled {
  background: #f4f8f9;
  border-color: #e1eaec;
}

.resume-editor textarea {
  min-height: 88px;
  resize: vertical;
}

@media (max-width: 900px) {
  .tool-shell {
    width: min(100% - 24px, 720px);
  }

  .content-grid {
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

  .editor-grid {
    grid-template-columns: 1fr;
  }

  .preview-header {
    align-items: flex-start;
    flex-direction: column;
  }

  .resume-actions {
    flex-direction: column;
  }

  .resume-actions .el-button {
    width: 100%;
  }
}
</style>
