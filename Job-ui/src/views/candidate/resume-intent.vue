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
                <small>支持 PDF、Word，上传后自动分析并填写下方信息</small>
              </div>
            </div>
            <el-upload
              :action="resumeUploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              accept=".pdf,.doc,.docx"
            >
              <el-button>选择文件</el-button>
            </el-upload>
          </div>

          <div v-if="resumeFile" class="compact-file">
            <i class="fas fa-file-circle-check"></i>
            <span>{{ resumeFile.name }}</span>
            <em>{{ isUploadedResume ? '已分析并加入我的简历' : '已生成并加入我的简历' }}</em>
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
                :action="photoUploadUrl"
                :headers="uploadHeaders"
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
                :action="certificateUploadUrl"
                :headers="uploadHeaders"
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
              <i class="fas fa-file-word"></i>
              生成简历
            </el-button>
            <el-button class="save-btn" @click="saveResume">
              <i class="fas fa-floppy-disk"></i>
              保存简历
            </el-button>
            <el-button class="reset-btn" @click="resetProfile">
              <i class="fas fa-rotate-right"></i>
              重置表单
            </el-button>
          </div>
        </div>

        <div class="panel resume-preview-panel">
          <div class="panel-title preview-title">
            <div>
              <i class="fas fa-eye"></i>
              <h2>简历预览</h2>
            </div>
            <div v-if="isUploadedResume" class="preview-switch">
              <button
                type="button"
                :class="{ active: previewMode === 'original' }"
                @click="previewMode = 'original'"
              >原文件</button>
              <button
                type="button"
                :class="{ active: previewMode === 'form' }"
                @click="previewMode = 'form'"
              >解析结果</button>
              <a :href="resumeFile.url" target="_blank" rel="noopener noreferrer">打开原文件</a>
            </div>
          </div>

          <div v-if="showOriginalPreview" class="uploaded-resume-preview">
            <iframe
              v-if="isUploadedPdf"
              :src="resumeFile.url"
              :title="`${resumeFile.name} 预览`"
            ></iframe>
            <div v-else-if="uploadedResumeText" class="word-text-preview">
              <div>
                <i class="fas fa-file-word"></i>
                <strong>{{ resumeFile.name }}</strong>
                <span>Word 文档正文预览</span>
              </div>
              <pre>{{ uploadedResumeText }}</pre>
            </div>
            <div v-else class="preview-empty">
              <i class="fas fa-file-circle-exclamation"></i>
              <strong>当前文件暂时无法内嵌预览</strong>
              <span>可以打开原文件，或切换到“解析结果”查看识别内容。</span>
              <a :href="resumeFile.url" target="_blank" rel="noopener noreferrer">打开原文件</a>
            </div>
          </div>

          <article v-else class="resume-paper">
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
              <i :class="resumeIconClass(resume.type)"></i>
            </div>
            <div class="resume-info">
              <div>
                <span :class="['type-tag', resume.type]">
                  {{ resumeTypeLabel(resume.type) }}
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
              <template v-if="resume.type === 'generated' || resume.type === 'draft'">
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
            <span>{{ resumeTypeLabel(selectedResume.type) }}</span>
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
import {
  listCandidateResumes,
  createCandidateResume,
  createCandidateResumeDraft,
  updateCandidateResume,
  setDefaultCandidateResume,
  deleteCandidateResume,
} from '@/api/candidate/resume';
import useResumeStore from '@/store/modules/resume';
import { getToken } from '@/utils/auth';

const resumeStore = useResumeStore();
const uploadApiBase = String(import.meta.env.VITE_APP_BASE_API || '').replace(/\/$/, '');
const resumeUploadUrl = `${uploadApiBase}/candidate/resume/upload`;
const photoUploadUrl = `${uploadApiBase}/candidate/resume/photo`;
const certificateUploadUrl = `${uploadApiBase}/common/upload`;
const resumeFile = ref(null);
const workingResumeId = ref(null);
const workingResumeType = ref('');
const previewMode = ref('form');
const uploadedResumeText = ref('');
const route = useRoute();
const router = useRouter();
const detailVisible = ref(false);
const selectedResume = ref(null);
const detailEditing = ref(false);
const currentResumeId = computed(() => resumeStore.currentResumeId);
const isUploadedResume = computed(() => resumeFile.value?.source === 'uploaded');
const isUploadedPdf = computed(() => {
  const name = String(resumeFile.value?.name || '').toLowerCase();
  const contentType = String(resumeFile.value?.contentType || '').toLowerCase();
  return name.endsWith('.pdf') || contentType.includes('pdf');
});
const showOriginalPreview = computed(() => isUploadedResume.value && previewMode.value === 'original');
const uploadHeaders = computed(() => {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
});
const isUploadSuccess = (response) => response && (response.code === 200 || response.code === 0) && response.url;
const profileFormRef = ref(null);

const profile = reactive({
  photo: '',
  photoStorageUrl: '',
  photoObjectKey: '',
  name: '',
  jobIntent: '',
  email: '',
  phone: '',
  city: '',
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
    resume.phone,
    resume.email,
    resume.city,
    resume.photoUrl,
    resume.resumeFileUrl,
    parseResumeArray(resume.targetPositions).length,
    resume.education,
    resume.educationExperience,
    resume.workYears,
    parseResumeArray(resume.skills).length,
    resume.workExperience,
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
    type: resume.resumeType || 'generated',
    name: resume.resumeName,
    targetJob: targets[0] || '待确定',
    city: resume.city || '城市不限',
    completeness: calculateDatabaseCompleteness(resume),
    createdAt: resume.updatedAt || resume.createdAt || '暂无',
    isDefault: Boolean(resume.isDefault),
    fileUrl: resume.resumeFileUrl || '',
    resumeObjectKey: resume.resumeObjectKey || '',
    originalFileName: resume.originalFileName || '',
    photoUrl: resume.photoUrl || '',
    photoObjectKey: resume.photoObjectKey || '',
    content: {
      name: resume.realName || '',
      phone: resume.phone || '',
      email: resume.email || '',
      photo: resume.photoUrl || '',
      educationText: resume.educationExperience || (resume.education ? `最高学历：${resume.education}` : ''),
      workText: resume.workExperience || resume.projectExperience || '',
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
    name: profile?.name || '',
    phone: profile?.phone || '',
    email: profile?.email || '',
    photo: profile?.photo || '',
    educationText: profile?.education || '',
    workText: profile?.work || '',
    skillsText: profile?.skills || '',
  };
}

function splitTextItems(value) {
  return String(value || '')
    .split(/[,，、;；\n]+/)
    .map((item) => item.replace(/^[\s•·\-*]+/, '').trim())
    .filter(Boolean);
}

function inferEducationLevel(value) {
  const match = String(value || '').match(/博士研究生|博士|硕士研究生|硕士|本科|大专|专科|高中|中专/);
  return match?.[0] || '';
}

function buildResumePayload(extra = {}) {
  return {
    resumeName: extra.resumeName || `${profile.jobIntent || '求职意向'}_${profile.name || '个人'}_智能生成简历.docx`,
    resumeType: extra.resumeType || 'generated',
    realName: profile.name,
    phone: profile.phone,
    email: profile.email,
    city: profile.city,
    photoUrl: profile.photoStorageUrl || profile.photo,
    photoObjectKey: profile.photoObjectKey,
    resumeFileUrl: extra.storageUrl || extra.resumeFileUrl || '',
    resumeObjectKey: extra.resumeObjectKey || '',
    originalFileName: extra.originalFileName || '',
    targetPositions: JSON.stringify([profile.jobIntent].filter(Boolean)),
    education: inferEducationLevel(profile.education),
    educationExperience: profile.education,
    skills: JSON.stringify(splitTextItems(profile.skills)),
    workExperience: profile.work,
    projectExperience: '',
    certificates: JSON.stringify((profile.certificates || [])
      .map((item) => (typeof item === 'string' ? item : item?.name))
      .filter(Boolean)),
    professionalSummary: '',
  };
}

async function generateResume() {
  try {
    await profileFormRef.value?.validate();
  } catch {
    ElMessage.warning('请先填写带星号的必填信息');
    return;
  }

  try {
    const response = await createCandidateResume(buildResumePayload());
    const saved = response?.data;
    resumeFile.value = {
      name: saved?.resumeName || `${profile.jobIntent || '求职意向'}_${profile.name || '个人'}_智能生成简历.docx`,
      url: saved?.resumeFileUrl || '',
      objectKey: saved?.resumeObjectKey || '',
      source: 'generated',
    };
    previewMode.value = 'form';
    ElMessage.success('简历已生成并存入 MinIO');
    await loadResumeHistory();
  } catch (e) {
    ElMessage.error('简历生成或存储失败，请稍后重试');
  }
}

async function saveResume() {
  const fields = ['name', 'jobIntent', 'email', 'phone', 'city', 'education', 'work', 'skills'];
  if (!fields.some((field) => String(profile[field] || '').trim())) {
    ElMessage.warning('请至少填写一项简历信息后再保存');
    return;
  }

  const payload = buildResumePayload({ resumeType: 'draft' });
  delete payload.resumeName;
  try {
    let response;
    if (workingResumeId.value && ['draft', 'uploaded'].includes(workingResumeType.value)) {
      response = await updateCandidateResume(workingResumeId.value, payload);
    } else {
      response = await createCandidateResumeDraft(payload);
      workingResumeId.value = response.data?.id || null;
      workingResumeType.value = 'draft';
    }
    ElMessage.success(workingResumeType.value === 'uploaded' ? '上传简历的信息已保存' : '简历草稿已保存');
    await loadResumeHistory();
  } catch {
    ElMessage.error('简历保存失败，请稍后重试');
  }
}

function resetProfile() {
  Object.assign(profile, {
    photo: '',
    photoStorageUrl: '',
    photoObjectKey: '',
    name: '',
    jobIntent: '',
    email: '',
    phone: '',
    city: '',
    education: '',
    work: '',
    skills: '',
  });
  resumeFile.value = null;
  workingResumeId.value = null;
  workingResumeType.value = '';
  uploadedResumeText.value = '';
  previewMode.value = 'form';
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

const handleUploadSuccess = async (response, file) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '简历上传失败，未写入 MinIO');
    return;
  }
  resumeFile.value = {
    name: response?.originalFilename || file.name,
    url: response?.url || '',
    storageUrl: response?.storageUrl || response?.url || '',
    objectKey: response?.objectKey || response?.fileName || '',
    contentType: response?.contentType || file.raw?.type || '',
    source: 'uploaded',
  };
  const parsedCount = applyResumeAnalysis(response?.analysis);
  workingResumeId.value = response?.resume?.id || null;
  workingResumeType.value = response?.resume?.resumeType || 'uploaded';
  uploadedResumeText.value = response?.analysis?.rawText || '';
  previewMode.value = 'original';
  if (parsedCount > 0) {
    ElMessage.success(`简历已上传保存，并自动填写 ${parsedCount} 项信息`);
  } else {
    ElMessage.warning(response?.analysisMessage || '简历已上传保存，但未识别到可自动填写的信息');
  }
  await loadResumeHistory();
};

function applyResumeAnalysis(analysis) {
  if (!analysis || typeof analysis !== 'object') return 0;
  const fieldMap = {
    name: 'name',
    jobIntent: 'jobIntent',
    email: 'email',
    phone: 'phone',
    city: 'city',
    education: 'education',
    work: 'work',
    skills: 'skills',
  };
  let filled = 0;
  Object.entries(fieldMap).forEach(([source, target]) => {
    const value = String(analysis[source] || '').trim();
    if (!value) return;
    profile[target] = value;
    filled += 1;
  });
  profileFormRef.value?.clearValidate();
  return filled;
}

function resolveUploadError(error, fallback) {
  const rawMessage = String(error?.message || '').trim();
  if (!rawMessage) return fallback;
  try {
    const response = JSON.parse(rawMessage);
    return response?.msg || response?.message || fallback;
  } catch {
    const status = error?.status ? `（HTTP ${error.status}）` : '';
    return rawMessage.startsWith('fail to ') ? `${fallback}${status}` : rawMessage.slice(0, 200);
  }
}

const handleUploadError = (error) => {
  ElMessage.error(resolveUploadError(error, '简历上传失败'));
};

const handlePhotoSuccess = (response, file) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '照片上传失败，未写入 MinIO');
    return;
  }
  profile.photo = response?.url || URL.createObjectURL(file.raw);
  profile.photoStorageUrl = response?.storageUrl || response?.url || '';
  profile.photoObjectKey = response?.objectKey || response?.fileName || '';
  ElMessage.success('照片已上传并存入 MinIO');
};

const handlePhotoError = (error) => {
  ElMessage.error(resolveUploadError(error, '照片上传失败，请重试'));
};

const handleCertSuccess = (response, file) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '证书上传失败，未写入文件存储');
    return;
  }
  profile.certificates.push({
    name: file.name,
    url: response?.url || URL.createObjectURL(file.raw),
    objectKey: response?.objectKey || response?.fileName || '',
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
    await ElMessageBox.confirm(`确定要删除简历「${resume.name || resume.targetJob || '未命名'}」吗？`, '确认删除', { type: 'warning' });
    await deleteCandidateResume(resume.id);
    ElMessage.success('已删除');
    await loadResumeHistory();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败');
  }
}

async function setCurrentResume(resume) {
  try {
    await setDefaultCandidateResume(resume.id);
    resumeStore.setCurrentResume(resume.id);
    resumeHistory.value.forEach((item) => { item.isDefault = item.id === resume.id; });
    ElMessage.success(`已将「${resume.name}」设为当前简历`);
  } catch {
    ElMessage.error('设置当前简历失败');
  }
}

function showResumeDetail(resume) {
  if (!resume.content) resume.content = createResumeContent();
  selectedResume.value = resume;
  detailEditing.value = false;
  detailVisible.value = true;
}

async function saveResumeDetail() {
  const resume = selectedResume.value;
  if (!resume?.id) return;
  try {
    const response = await updateCandidateResume(resume.id, {
      realName: resume.content?.name || '',
      phone: resume.content?.phone || '',
      email: resume.content?.email || '',
      city: resume.city === '城市不限' ? '' : resume.city,
      photoUrl: resume.photoUrl || resume.content?.photo || '',
      photoObjectKey: resume.photoObjectKey || '',
      targetPositions: JSON.stringify([resume.targetJob].filter(Boolean)),
      education: inferEducationLevel(resume.content?.educationText),
      educationExperience: resume.content?.educationText || '',
      skills: JSON.stringify(splitTextItems(resume.content?.skillsText)),
      workExperience: resume.content?.workText || '',
      projectExperience: '',
      certificates: JSON.stringify(splitTextItems(resume.content?.certificatesText)),
      professionalSummary: '',
    });
    const updated = normalizeDatabaseResume(response.data);
    const index = resumeHistory.value.findIndex((item) => item.id === updated.id);
    if (index >= 0) resumeHistory.value[index] = updated;
    selectedResume.value = updated;
    detailEditing.value = false;
    ElMessage.success('简历修改已保存到数据库');
  } catch {
    ElMessage.error('简历修改保存失败');
  }
}

function downloadResume(resume) {
  if (resume.fileUrl) {
    window.open(resume.fileUrl, '_blank', 'noopener,noreferrer');
    return;
  }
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
  link.download = resume.name.replace(/\.(pdf|docx|doc)$/i, '.txt');
  link.click();
  URL.revokeObjectURL(url);
}

function editResume(resume) {
  resumeFile.value = null;
  uploadedResumeText.value = '';
  profile.name = resume.content?.name || '';
  profile.jobIntent = resume.targetJob || '';
  profile.phone = resume.content?.phone || '';
  profile.email = resume.content?.email || '';
  profile.photo = resume.photoUrl || resume.content?.photo || '';
  profile.photoStorageUrl = resume.photoUrl || '';
  profile.photoObjectKey = resume.photoObjectKey || '';
  profile.city = resume.city === '城市不限' ? '' : resume.city;
  profile.education = resume.content?.educationText || '';
  profile.work = resume.content?.workText || '';
  profile.skills = resume.content?.skillsText || '';
  workingResumeId.value = resume.type === 'draft' || resume.type === 'uploaded' ? resume.id : null;
  workingResumeType.value = resume.type === 'draft' || resume.type === 'uploaded' ? resume.type : '';
  previewMode.value = 'form';
  ElMessage.success('简历内容已载入编辑区');
}

function resumeTypeLabel(type) {
  if (type === 'generated') return '智能生成';
  if (type === 'uploaded') return '本地上传';
  if (type === 'draft') return '简历草稿';
  return '原始简历';
}

function resumeIconClass(type) {
  if (type === 'generated') return 'fas fa-wand-magic-sparkles';
  if (type === 'uploaded') return 'fas fa-file-arrow-up';
  if (type === 'draft') return 'fas fa-file-pen';
  return 'fas fa-file-lines';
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

.preview-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.preview-switch {
  display: flex;
  align-items: center;
  gap: 6px !important;
}

.preview-switch button,
.preview-switch a {
  padding: 6px 10px;
  color: #58717a;
  font-size: 12px;
  cursor: pointer;
  background: #f3f8f9;
  border: 1px solid #c9dfe3;
  border-radius: 5px;
  text-decoration: none;
}

.preview-switch button.active {
  color: #fff;
  background: #0e8297;
  border-color: #0e8297;
}

.preview-switch a {
  color: #0e7486;
  background: #fff;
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

.save-btn {
  color: #fff;
  background: #4d85a6;
  border-color: #4d85a6;
}

.reset-btn {
  color: #fff;
  background: #93a3a6;
  border-color: #93a3a6;
}

.resume-preview-panel .resume-paper {
  flex: 1;
}

.uploaded-resume-preview {
  display: flex;
  flex: 1;
  min-height: 630px;
  overflow: hidden;
  background: #f3f6f8;
  border: 1px solid #dce7ea;
  border-radius: 6px;
}

.uploaded-resume-preview iframe {
  width: 100%;
  min-height: 760px;
  background: #fff;
  border: 0;
}

.word-text-preview {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  background: #fff;
}

.word-text-preview > div {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 13px 16px;
  color: #294c58;
  background: #edf7f9;
  border-bottom: 1px solid #d7e8eb;
}

.word-text-preview > div i {
  color: #2475a9;
  font-size: 20px;
}

.word-text-preview > div span {
  margin-left: auto;
  color: #789098;
  font-size: 12px;
}

.word-text-preview pre {
  flex: 1;
  max-height: 1040px;
  padding: 28px 34px;
  margin: 0;
  overflow: auto;
  color: #354650;
  font-family: "Microsoft YaHei", sans-serif;
  font-size: 14px;
  line-height: 1.9;
  white-space: pre-wrap;
  word-break: break-word;
}

.preview-empty {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 10px;
  padding: 30px;
  color: #71858e;
  text-align: center;
}

.preview-empty i {
  color: #0e8297;
  font-size: 42px;
}

.preview-empty strong {
  color: #294c58;
  font-size: 17px;
}

.preview-empty a {
  padding: 8px 14px;
  color: #fff;
  background: #0e8297;
  border-radius: 5px;
  text-decoration: none;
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

.resume-icon.draft {
  background: #4d85a6;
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

.type-tag.draft {
  color: #35637c;
  background: #e7f2f8;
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

  .preview-title {
    align-items: flex-start;
    flex-direction: column;
  }

  .preview-switch {
    flex-wrap: wrap;
  }

  .resume-actions {
    flex-direction: column;
  }

  .resume-actions .el-button {
    width: 100%;
  }
}
</style>
