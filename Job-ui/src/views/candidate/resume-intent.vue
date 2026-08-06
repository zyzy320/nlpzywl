<template>
  <div class="candidate-tool-page">
    <CandidateNavbar />
    <main class="tool-shell">
      <section class="page-head">
        <div>
          <p>RESUME BUILDER</p>
          <h1>我的简历</h1>
          <span>上传简历素材并填写相关信息，一键生成完整的个人简历</span>
        </div>
      </section>

      <section ref="resumeFormSectionRef" class="content-grid">
        <div class="panel profile-form-panel">
          <div class="panel-title">
            <div>
              <i class="fas fa-pen-to-square"></i>
              <h2>填写简历信息</h2>
            </div>
          </div>

          <el-form
            ref="profileFormRef"
            :model="profile"
            :rules="profileRules"
            label-position="top"
            class="profile-form"
          >
            <el-form-item label="个人照片">
              <div class="photo-upload-card">
                <div class="photo-preview" :class="{ filled: profile.photo }">
                  <img v-if="profile.photo" :src="profile.photo" alt="个人照片" />
                  <i v-else class="fas fa-user"></i>
                </div>
                <div class="photo-upload-info">
                  <strong>{{ profile.photo ? '照片已上传' : '上传个人照片' }}</strong>
                  <p>{{ profile.photo ? '将用于简历头像，可随时替换' : '建议使用清晰、端正的正方形证件照' }}</p>
                  <small>JPG、PNG，最大 5MB，建议 400×400 像素</small>
                  <div class="photo-actions">
                    <el-upload
                      class="photo-uploader"
                      :action="photoUploadUrl"
                      :headers="uploadHeaders"
                      :show-file-list="false"
                      :before-upload="beforePhotoUpload"
                      :on-success="handlePhotoSuccess"
                      :on-error="handlePhotoError"
                      accept="image/jpeg,image/png"
                    >
                      <el-button type="primary" plain>
                        <i class="fas fa-camera"></i>
                        {{ profile.photo ? '替换照片' : '选择照片' }}
                      </el-button>
                    </el-upload>
                    <el-button v-if="profile.photo" class="remove-photo-btn" @click="removePhoto">
                      <i class="fas fa-trash-can"></i> 移除
                    </el-button>
                  </div>
                </div>
              </div>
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
              <div class="certificate-field">
                <el-upload
                  class="cert-uploader"
                  drag
                  :action="certificateUploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :before-upload="beforeCertificateUpload"
                  :on-success="handleCertSuccess"
                  :on-error="handleCertError"
                  accept="image/jpeg,image/png,.pdf,.doc,.docx"
                  multiple
                >
                  <div class="cert-drop">
                    <span class="cert-upload-icon"><i class="fas fa-award"></i></span>
                    <div>
                      <strong>上传获奖证书</strong>
                      <p>拖放文件到此处，或点击选择文件</p>
                      <small>支持 JPG、PNG、PDF、Word，单个文件不超过 20MB</small>
                    </div>
                    <span class="cert-upload-action"><i class="fas fa-plus"></i> 添加证书</span>
                  </div>
                </el-upload>

                <div v-if="profile.certificates.length" class="certificate-file-list">
                  <article
                    v-for="(cert, index) in profile.certificates"
                    :key="cert.uid || cert.objectKey || `${cert.name}-${index}`"
                    class="certificate-file-card"
                  >
                    <span class="certificate-type-icon" :class="certificateType(cert.name)">
                      <i :class="certificateIconClass(cert.name)"></i>
                    </span>
                    <div>
                      <strong :title="cert.name">{{ cert.name }}</strong>
                      <small>{{ certificateTypeLabel(cert.name) }}<template v-if="cert.size"> · {{ formatFileSize(cert.size) }}</template></small>
                    </div>
                    <span class="certificate-status"><i class="fas fa-circle-check"></i> 已上传</span>
                    <a v-if="cert.url" :href="cert.url" target="_blank" rel="noopener noreferrer" @click.stop>查看</a>
                    <button type="button" title="移除证书" @click="removeCertificate(index)">
                      <i class="fas fa-trash-can"></i>
                    </button>
                  </article>
                </div>
              </div>
            </el-form-item>
          </el-form>

          <div class="resume-actions">
            <el-button type="primary" class="generate-btn" @click="generateResume">
              <i class="fas fa-file-word"></i>
              生成并保存简历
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
              <i class="fas fa-file-word"></i>
              <h2>Word 简历预览</h2>
            </div>
            <span class="word-preview-badge"><i class="fas fa-file-word"></i> DOCX</span>
          </div>

          <div class="word-preview-workspace">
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
        </div>
      </section>

      <section ref="historySectionRef" class="history-section">
        <div class="history-head">
          <div>
            <span>MY RESUMES</span>
            <h2>我的简历</h2>
            <p>统一管理简历版本，并选择任意简历进行人岗匹配。</p>
          </div>
          <div class="history-head-actions">
            <em>共 {{ resumeHistory.length }} 份</em>
            <el-upload
              class="history-upload"
              :action="resumeUploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              accept=".pdf,.doc,.docx"
            >
              <el-button class="history-action-btn">
                <i class="fas fa-file-arrow-up"></i> 上传简历
              </el-button>
            </el-upload>
            <el-button type="primary" class="history-action-btn generate-entry-btn" @click="scrollToResumeForm">
              <i class="fas fa-file-circle-plus"></i> 生成简历
            </el-button>
          </div>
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
        <section
          v-if="detailEditing || selectedResume.photoUrl || selectedResume.content.photo"
          class="detail-photo-section"
        >
          <h3><i class="fas fa-id-card"></i> 个人照片</h3>
          <div class="detail-photo-card">
            <div class="detail-photo-preview">
              <img v-if="selectedResume.photoUrl || selectedResume.content.photo" :src="selectedResume.photoUrl || selectedResume.content.photo" alt="个人照片" />
              <i v-else class="fas fa-user"></i>
            </div>
            <div>
              <strong>{{ selectedResume.photoUrl || selectedResume.content.photo ? '简历照片' : '暂未上传照片' }}</strong>
              <p>照片会保存在简历信息中，并展示在简历预览里。</p>
              <div v-if="detailEditing" class="detail-photo-actions">
                <el-upload
                  :action="photoUploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :before-upload="beforePhotoUpload"
                  :on-success="handleDetailPhotoSuccess"
                  :on-error="handlePhotoError"
                  accept="image/jpeg,image/png"
                >
                  <el-button type="primary" plain size="small">
                    {{ selectedResume.photoUrl || selectedResume.content.photo ? '替换照片' : '上传照片' }}
                  </el-button>
                </el-upload>
                <el-button
                  v-if="selectedResume.photoUrl || selectedResume.content.photo"
                  size="small"
                  @click="removeDetailPhoto"
                >移除照片</el-button>
              </div>
            </div>
          </div>
        </section>
        <section>
          <h3><i class="fas fa-address-card"></i> 基本信息</h3>
          <div class="editor-grid">
            <label>姓名<input v-model="selectedResume.content.name" :disabled="!detailEditing"></label>
            <label>求职意向<input v-model="selectedResume.targetJob" :disabled="!detailEditing"></label>
            <label>联系电话<input v-model="selectedResume.content.phone" :disabled="!detailEditing"></label>
            <label>电子邮箱<input v-model="selectedResume.content.email" :disabled="!detailEditing"></label>
            <label>所在城市<input v-model="selectedResume.city" :disabled="!detailEditing"></label>
          </div>
        </section>
        <section class="detail-text-section">
          <div class="detail-field-head">
            <h3><i class="fas fa-graduation-cap"></i> 教育背景</h3>
            <span>学校、学院、专业、学历、成绩</span>
          </div>
          <textarea
            v-if="detailEditing"
            v-model="selectedResume.content.educationText"
            :rows="detailTextareaRows(selectedResume.content.educationText, 3)"
            placeholder="例如：河南工业大学 · 人工智能与大数据学院 · 数据科学与大数据技术 · 本科 · GPA 3.66"
          ></textarea>
          <div v-else class="detail-text-content">{{ selectedResume.content.educationText || '暂未填写教育背景' }}</div>
        </section>
        <section class="detail-text-section">
          <div class="detail-field-head">
            <h3><i class="fas fa-briefcase"></i> 项目 / 工作经历</h3>
            <span>项目名称、项目简介、职责、成果</span>
          </div>
          <textarea
            v-if="detailEditing"
            v-model="selectedResume.content.workText"
            :rows="detailTextareaRows(selectedResume.content.workText, 5)"
            placeholder="例如：项目名称、项目简介、本人职责、使用技术、量化成果"
          ></textarea>
          <div v-else class="detail-text-content">{{ selectedResume.content.workText || '暂未填写项目或工作经历' }}</div>
        </section>
        <section class="detail-text-section">
          <div class="detail-field-head">
            <h3><i class="fas fa-code"></i> 专业技能</h3>
            <span>语言、框架、工具、数据库</span>
          </div>
          <textarea
            v-if="detailEditing"
            v-model="selectedResume.content.skillsText"
            :rows="detailTextareaRows(selectedResume.content.skillsText, 3)"
            placeholder="例如：Java、Python、Git、Go、MySQL"
          ></textarea>
          <div v-else class="detail-text-content skill-text">{{ selectedResume.content.skillsText || '暂未填写专业技能' }}</div>
        </section>
        <section
          v-if="detailEditing || selectedResume.content.certificates?.length"
          class="detail-certificate-section"
        >
          <div class="detail-section-title">
            <h3><i class="fas fa-award"></i> 获奖证书</h3>
            <span>{{ selectedResume.content.certificates?.length || 0 }} 份</span>
          </div>
          <div v-if="selectedResume.content.certificates?.length" class="detail-certificate-list">
            <article
              v-for="(cert, index) in selectedResume.content.certificates"
              :key="cert.objectKey || `${cert.name}-${index}`"
            >
              <span class="certificate-type-icon" :class="certificateType(cert.name)">
                <i :class="certificateIconClass(cert.name)"></i>
              </span>
              <div>
                <strong :title="cert.name">{{ cert.name }}</strong>
                <small>{{ certificateTypeLabel(cert.name) }}<template v-if="cert.size"> · {{ formatFileSize(cert.size) }}</template></small>
              </div>
              <a v-if="cert.url" :href="cert.url" target="_blank" rel="noopener noreferrer">查看文件</a>
              <button v-if="detailEditing" type="button" title="移除证书" @click="removeDetailCertificate(index)">
                <i class="fas fa-trash-can"></i>
              </button>
            </article>
          </div>
          <div v-else class="detail-certificate-empty">
            <i class="fas fa-award"></i>
            <span>暂未添加获奖证书</span>
          </div>
          <el-upload
            v-if="detailEditing"
            class="detail-certificate-upload"
            :action="certificateUploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :before-upload="beforeCertificateUpload"
            :on-success="handleDetailCertSuccess"
            :on-error="handleCertError"
            accept="image/jpeg,image/png,.pdf,.doc,.docx"
            multiple
          >
            <div><i class="fas fa-plus"></i> 添加证书文件</div>
          </el-upload>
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
import { computed, nextTick, onMounted, reactive, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useRoute, useRouter } from 'vue-router';

import CandidateNavbar from '@/components/CandidateNavbar.vue';
import {
  listCandidateResumes,
  createCandidateResume,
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
const certificateUploadUrl = `${uploadApiBase}/candidate/resume/certificate`;
const historySectionRef = ref(null);
const resumeFormSectionRef = ref(null);
const route = useRoute();
const router = useRouter();
const detailVisible = ref(false);
const selectedResume = ref(null);
const detailEditing = ref(false);
const currentResumeId = computed(() => resumeStore.currentResumeId);
const uploadHeaders = computed(() => {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
});
const isUploadSuccess = (response) => response && (response.code === 200 || response.code === 0) && response.url;
const profileFormRef = ref(null);

function scrollToResumeForm() {
  resumeFormSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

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
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value) return [];
  try {
    const parsed = JSON.parse(String(value));
    return Array.isArray(parsed) ? parsed.filter(Boolean) : [];
  } catch {
    return String(value).split(/[,，、|\n]/).map((item) => item.trim()).filter(Boolean);
  }
}

function resumeItemName(item) {
  if (item && typeof item === 'object') return String(item.name || '').trim();
  return String(item || '').trim();
}

function normalizeCertificate(item) {
  if (item && typeof item === 'object') {
    return {
      name: resumeItemName(item),
      url: item.url || '',
      objectKey: item.objectKey || '',
      size: Number(item.size || 0),
      contentType: item.contentType || '',
    };
  }
  return { name: resumeItemName(item), url: '', objectKey: '', size: 0, contentType: '' };
}

function serializeCertificates(certificates) {
  return JSON.stringify((certificates || [])
    .map(normalizeCertificate)
    .filter((item) => item.name)
    .map(({ name, objectKey, size, contentType }) => ({ name, objectKey, size, contentType })));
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
  const targets = parseResumeArray(resume.targetPositions).map(resumeItemName).filter(Boolean);
  const skills = parseResumeArray(resume.skills).map(resumeItemName).filter(Boolean);
  const certificates = parseResumeArray(resume.certificates).map(normalizeCertificate).filter((item) => item.name);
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
      certificates,
      certificatesText: certificates.map((item) => item.name).join('、'),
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
    certificatesText: (profile?.certificates || [])
      .map((item) => (typeof item === 'string' ? item : item?.name))
      .filter(Boolean)
      .join('、'),
  };
}

function splitTextItems(value) {
  return String(value || '')
    .split(/[,，、;；\n]+/)
    .map((item) => item.replace(/^[\s•·\-*]+/, '').trim())
    .filter(Boolean);
}

function detailTextareaRows(value, minRows = 3) {
  const text = String(value || '');
  const lineRows = text.split('\n').length;
  const wrapRows = Math.ceil(text.length / 44);
  return Math.min(12, Math.max(minRows, lineRows, wrapRows));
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
    certificates: serializeCertificates(profile.certificates),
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
    await createCandidateResume(buildResumePayload());
    ElMessage({ message: '简历已生成并加入“我的简历”', type: 'success', offset: 72 });
    await loadResumeHistory();
    await nextTick();
    historySectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  } catch (e) {
    ElMessage.error('简历生成或存储失败，请稍后重试');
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
    certificates: [],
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

const handleUploadSuccess = async (response) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '简历上传失败，未写入 MinIO');
    return;
  }
  ElMessage({ message: '简历已上传并加入“我的简历”', type: 'success', offset: 72 });
  await loadResumeHistory();
  await nextTick();
  historySectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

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

const beforePhotoUpload = (file) => {
  const isSupported = ['image/jpeg', 'image/png'].includes(file.type)
    || /\.(jpe?g|png)$/i.test(file.name || '');
  if (!isSupported) {
    ElMessage.warning('个人照片仅支持 JPG、PNG 格式');
    return false;
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('个人照片不能超过 5MB');
    return false;
  }
  return true;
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

const removePhoto = () => {
  profile.photo = '';
  profile.photoStorageUrl = '';
  profile.photoObjectKey = '';
  ElMessage.success('已移除个人照片');
};

const beforeCertificateUpload = (file) => {
  const isSupported = /\.(jpe?g|png|pdf|docx?)$/i.test(file.name || '');
  if (!isSupported) {
    ElMessage.warning('证书仅支持 JPG、PNG、PDF、Word 格式');
    return false;
  }
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.warning('单个证书文件不能超过 20MB');
    return false;
  }
  return true;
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
    size: file.raw?.size || file.size || 0,
    contentType: response?.contentType || file.raw?.type || '',
    uid: file.uid,
  });
  ElMessage.success(`证书“${file.name}”已上传`);
};

const handleCertError = (error) => {
  ElMessage.error(resolveUploadError(error, '证书上传失败，请重试'));
};

const removeCertificate = (index) => {
  profile.certificates.splice(index, 1);
};

function certificateType(fileName) {
  const extension = String(fileName || '').split('.').pop()?.toLowerCase();
  if (extension === 'pdf') return 'pdf';
  if (extension === 'doc' || extension === 'docx') return 'word';
  return 'image';
}

function certificateIconClass(fileName) {
  const type = certificateType(fileName);
  if (type === 'pdf') return 'fas fa-file-pdf';
  if (type === 'word') return 'fas fa-file-word';
  return 'fas fa-file-image';
}

function certificateTypeLabel(fileName) {
  const type = certificateType(fileName);
  if (type === 'pdf') return 'PDF 文件';
  if (type === 'word') return 'Word 文档';
  return '图片文件';
}

function formatFileSize(size) {
  const bytes = Number(size || 0);
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}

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
  selectedResume.value = JSON.parse(JSON.stringify(resume));
  if (!Array.isArray(selectedResume.value.content.certificates)) {
    selectedResume.value.content.certificates = splitTextItems(selectedResume.value.content.certificatesText)
      .map(normalizeCertificate);
  }
  detailEditing.value = false;
  detailVisible.value = true;
}

const handleDetailPhotoSuccess = (response, file) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '照片上传失败，未写入 MinIO');
    return;
  }
  selectedResume.value.photoUrl = response?.url || URL.createObjectURL(file.raw);
  selectedResume.value.photoObjectKey = response?.objectKey || response?.fileName || '';
  selectedResume.value.content.photo = selectedResume.value.photoUrl;
  ElMessage.success('照片已上传到 MinIO，保存修改后生效');
};

const removeDetailPhoto = () => {
  selectedResume.value.photoUrl = '';
  selectedResume.value.photoObjectKey = '';
  selectedResume.value.content.photo = '';
};

const handleDetailCertSuccess = (response, file) => {
  if (!isUploadSuccess(response)) {
    ElMessage.error(response?.msg || '证书上传失败，未写入 MinIO');
    return;
  }
  selectedResume.value.content.certificates.push({
    name: file.name,
    url: response?.url || URL.createObjectURL(file.raw),
    objectKey: response?.objectKey || response?.fileName || '',
    size: response?.size || file.raw?.size || file.size || 0,
    contentType: response?.contentType || file.raw?.type || '',
    uid: file.uid,
  });
  ElMessage.success(`证书“${file.name}”已上传到 MinIO`);
};

const removeDetailCertificate = (index) => {
  selectedResume.value.content.certificates.splice(index, 1);
};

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
      certificates: serializeCertificates(resume.content?.certificates),
    });
    const updated = normalizeDatabaseResume(response.data);
    const index = resumeHistory.value.findIndex((item) => item.id === updated.id);
    if (index >= 0) resumeHistory.value[index] = updated;
    selectedResume.value = updated;
    detailEditing.value = false;
    ElMessage.success('修改已保存，并已重新生成 Word 简历文件');
  } catch (error) {
    ElMessage.error(error?.msg || error?.message || '简历文件更新失败');
  }
}

function downloadResume(resume) {
  if (resume.fileUrl) {
    window.open(resume.fileUrl, '_blank', 'noopener,noreferrer');
    return;
  }
  ElMessage.warning('该历史简历暂无 Word 或 PDF 文件，请在“查看详情”中编辑并保存后再下载');
}

function resumeTypeLabel(type) {
  if (type === 'generated') return '智能生成';
  if (type === 'uploaded') return '本地上传';
  return '原始简历';
}

function resumeIconClass(type) {
  if (type === 'generated') return 'fas fa-wand-magic-sparkles';
  if (type === 'uploaded') return 'fas fa-file-arrow-up';
  return 'fas fa-file-lines';
}
</script>

<style scoped>
.candidate-tool-page {
  min-height: 100vh;
  background: linear-gradient(145deg, #eaf7f8 0%, #f3f8fa 48%, #e6f2f5 100%);
}

.tool-shell {
  display: flex;
  flex-direction: column;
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
  order: 2;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-auto-rows: 1fr;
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
  box-sizing: border-box;
  height: 100%;
  min-height: 720px;
}

.panel-title {
  display: flex;
  align-items: center;
  box-sizing: border-box;
  min-height: 50px;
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

.word-preview-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  color: #1f6f43;
  font-size: 12px;
  font-weight: 800;
  background: #eaf7ef;
  border: 1px solid #b9dec8;
  border-radius: 5px;
}

.word-preview-badge i {
  color: #227447;
  font-size: 14px;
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

.photo-upload-card {
  display: flex;
  align-items: center;
  gap: 22px;
  width: 100%;
  min-height: 148px;
  padding: 20px 22px;
  background: linear-gradient(135deg, #f2fafb 0%, #fff 72%);
  border: 1px solid #cce3e7;
  border-radius: 10px;
  box-sizing: border-box;
}

.photo-preview {
  position: relative;
  display: grid;
  flex: 0 0 112px;
  width: 112px;
  height: 132px;
  place-items: center;
  overflow: hidden;
  color: #78aeb8;
  font-size: 42px;
  background: #e5f4f6;
  border: 1px solid #b9dce1;
  border-radius: 8px;
  box-shadow: 0 6px 16px rgba(53, 108, 120, 0.1);
}

.photo-preview::after {
  position: absolute;
  right: 6px;
  bottom: 6px;
  display: grid;
  width: 25px;
  height: 25px;
  color: #fff;
  font-family: "Font Awesome 7 Free";
  font-size: 11px;
  font-weight: 900;
  content: "\f030";
  background: #0e8297;
  border: 2px solid #fff;
  border-radius: 50%;
  place-items: center;
}

.photo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.photo-upload-info {
  flex: 1;
  min-width: 0;
}

.photo-upload-info strong,
.photo-upload-info p,
.photo-upload-info small {
  display: block;
}

.photo-upload-info strong {
  color: #243746;
  font-size: 16px;
}

.photo-upload-info p {
  margin: 5px 0 3px;
  color: #5f7580;
  font-size: 13px;
}

.photo-upload-info small {
  color: #93a2aa;
  font-size: 11px;
}

.photo-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 13px;
}

.photo-actions .el-button {
  height: 34px;
  margin: 0;
}

.photo-actions .el-button i {
  margin-right: 5px;
}

.remove-photo-btn {
  color: #d45b5b;
  border-color: #efc4c4;
}

.cert-uploader,
.cert-uploader :deep(.el-upload),
.cert-uploader :deep(.el-upload-dragger) {
  width: 100%;
}

.cert-uploader :deep(.el-upload-dragger) {
  padding: 0;
  overflow: hidden;
  background: transparent;
  border: 0;
  border-radius: 9px;
}

.certificate-field {
  width: 100%;
}

.cert-drop {
  display: flex;
  align-items: center;
  gap: 14px;
  width: 100%;
  min-height: 104px;
  padding: 16px 18px;
  color: #71858e;
  background: #f4fafb;
  border: 1px dashed #72bdc8;
  border-radius: 9px;
  text-align: left;
  box-sizing: border-box;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.cert-drop:hover {
  background: #edf8fa;
  border-color: #0e8297;
}

.cert-upload-icon {
  display: grid;
  flex: 0 0 50px;
  width: 50px;
  height: 50px;
  color: #0e8297;
  background: #dff2f5;
  border-radius: 10px;
  place-items: center;
}

.cert-upload-icon i {
  font-size: 24px;
}

.cert-drop > div {
  flex: 1;
  min-width: 0;
}

.cert-drop strong {
  display: block;
  color: #263b47;
  font-size: 14px;
}

.cert-drop p {
  margin: 3px 0;
  color: #637a84;
  font-size: 12px;
}

.cert-drop small {
  color: #91a1a8;
  font-size: 11px;
}

.cert-upload-action {
  flex: 0 0 auto;
  padding: 8px 12px;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  background: #0e8297;
  border-radius: 6px;
}

.cert-upload-action i {
  margin-right: 4px;
}

.certificate-file-list {
  display: grid;
  gap: 8px;
  margin-top: 10px;
}

.certificate-file-card {
  display: grid;
  grid-template-columns: 38px minmax(0, 1fr) auto auto 30px;
  align-items: center;
  gap: 10px;
  min-height: 58px;
  padding: 9px 10px;
  background: #fff;
  border: 1px solid #dbe7e9;
  border-radius: 8px;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.certificate-file-card:hover {
  border-color: #9ccfd6;
  box-shadow: 0 4px 12px rgba(47, 105, 117, 0.08);
}

.certificate-type-icon {
  display: grid;
  width: 38px;
  height: 38px;
  color: #3588a7;
  background: #e8f4f8;
  border-radius: 7px;
  place-items: center;
}

.certificate-type-icon.pdf {
  color: #d65454;
  background: #fff0f0;
}

.certificate-type-icon.word {
  color: #356eb0;
  background: #edf4ff;
}

.certificate-type-icon i {
  font-size: 17px;
}

.certificate-file-card > div {
  min-width: 0;
}

.certificate-file-card strong,
.certificate-file-card small {
  display: block;
}

.certificate-file-card strong {
  overflow: hidden;
  color: #2c3f49;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.certificate-file-card small {
  margin-top: 2px;
  color: #91a0a7;
  font-size: 11px;
}

.certificate-status {
  color: #3c9b70;
  font-size: 11px;
  white-space: nowrap;
}

.certificate-file-card a {
  color: #0e8297;
  font-size: 12px;
  text-decoration: none;
}

.certificate-file-card button {
  display: grid;
  width: 28px;
  height: 28px;
  padding: 0;
  color: #b46b6b;
  cursor: pointer;
  background: transparent;
  border: 0;
  border-radius: 5px;
  place-items: center;
}

.certificate-file-card button:hover {
  color: #d64242;
  background: #fff0f0;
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

.word-preview-workspace {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  padding: 22px;
  overflow: auto;
  background: #e9edf1;
  border: 1px solid #d5dce2;
  border-radius: 6px;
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
  box-sizing: border-box;
  flex: 1;
  width: 100%;
  min-height: 100%;
  padding: 46px 42px;
  margin: 0 auto;
  color: #273746;
  white-space: pre-line;
  background: #fff;
  border: 1px solid #d8dde2;
  border-radius: 0;
  box-shadow: 0 6px 22px rgba(35, 49, 61, 0.16);
  box-sizing: border-box;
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
  order: 1;
  padding: 24px;
  margin: 0 0 22px;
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

.history-head-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 10px;
}

.history-head-actions em {
  margin-right: 4px;
}

.history-action-btn {
  min-width: 112px;
  height: 38px;
  margin: 0;
  font-weight: 700;
}

.history-action-btn i {
  margin-right: 7px;
}

.generate-entry-btn {
  background: #0e8297;
  border-color: #0e8297;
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

.resume-editor section h3 i {
  width: 18px;
  margin-right: 5px;
  color: #0e8297;
}

.detail-photo-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 16px;
  background: linear-gradient(135deg, #eef8fa, #fff);
  border: 1px solid #cfe4e8;
  border-radius: 10px;
}

.detail-photo-preview {
  display: grid;
  flex: 0 0 84px;
  width: 84px;
  height: 100px;
  place-items: center;
  overflow: hidden;
  color: #75a9b4;
  font-size: 32px;
  background: #deeff2;
  border: 1px solid #b9d8de;
  border-radius: 8px;
}

.detail-photo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-photo-card > div:last-child {
  flex: 1;
}

.detail-photo-card strong {
  color: #29414c;
  font-size: 15px;
}

.detail-photo-card p {
  margin: 5px 0 0;
  color: #71858e;
  font-size: 12px;
}

.detail-photo-actions {
  display: flex;
  gap: 8px;
  margin-top: 11px;
}

.detail-photo-actions .el-button {
  margin: 0;
}

.detail-section-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.detail-section-title h3 {
  margin: 0 !important;
}

.detail-section-title > span {
  padding: 3px 8px;
  color: #0e8297;
  font-size: 11px;
  font-weight: 700;
  background: #e7f5f7;
  border-radius: 10px;
}

.detail-certificate-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 9px;
}

.detail-certificate-list article {
  display: grid;
  grid-template-columns: 38px minmax(0, 1fr) auto 28px;
  align-items: center;
  gap: 9px;
  min-height: 58px;
  padding: 9px;
  background: #f8fbfc;
  border: 1px solid #dce8ea;
  border-radius: 8px;
}

.detail-certificate-list article > div {
  min-width: 0;
}

.detail-certificate-list strong,
.detail-certificate-list small {
  display: block;
}

.detail-certificate-list strong {
  overflow: hidden;
  color: #2c3f49;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-certificate-list small {
  color: #91a0a7;
  font-size: 10px;
}

.detail-certificate-list a {
  color: #0e8297;
  font-size: 11px;
  text-decoration: none;
  white-space: nowrap;
}

.detail-certificate-list button {
  display: grid;
  width: 28px;
  height: 28px;
  padding: 0;
  color: #c06464;
  cursor: pointer;
  background: #fff0f0;
  border: 0;
  border-radius: 5px;
  place-items: center;
}

.detail-certificate-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 7px;
  min-height: 92px;
  color: #93a3aa;
  background: #f7fafb;
  border: 1px dashed #cfdee1;
  border-radius: 8px;
}

.detail-certificate-empty i {
  color: #a8c6cc;
  font-size: 24px;
}

.detail-certificate-upload,
.detail-certificate-upload :deep(.el-upload) {
  width: 100%;
}

.detail-certificate-upload > :deep(.el-upload) > div {
  width: 100%;
  padding: 9px;
  margin-top: 9px;
  color: #0e8297;
  cursor: pointer;
  background: #eff9fa;
  border: 1px dashed #8bc7d0;
  border-radius: 7px;
  text-align: center;
  box-sizing: border-box;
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

.detail-text-section {
  padding-top: 14px;
  border-top: 1px solid #e5eef1;
}

.detail-field-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.detail-field-head h3 {
  margin: 0;
  color: #17485b;
  font-size: 16px;
}

.detail-field-head h3 i {
  margin-right: 7px;
  color: #0e8297;
}

.detail-field-head span {
  color: #7b9098;
  font-size: 12px;
}

.detail-text-content {
  width: 100%;
  box-sizing: border-box;
  min-height: 76px;
  padding: 12px 14px;
  color: #294c58;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
  background: #f4f8f9;
  border: 1px solid #e1eaec;
  border-radius: 7px;
}

.detail-text-content.skill-text {
  min-height: 58px;
}

.resume-editor input:disabled,
.resume-editor textarea:disabled {
  background: #f4f8f9;
  border-color: #e1eaec;
}

.resume-editor textarea {
  min-height: 92px;
  line-height: 1.65;
  resize: vertical;
}

@media (max-width: 900px) {
  .tool-shell {
    width: min(100% - 24px, 720px);
  }

  .content-grid {
    grid-template-columns: 1fr;
    grid-auto-rows: auto;
  }

  .content-grid > .panel {
    height: auto;
  }

  .history-list article {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .history-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 14px;
  }

  .history-head-actions {
    justify-content: flex-start;
    width: 100%;
  }

  .resume-actions-list {
    width: 100%;
    justify-content: flex-start;
    padding-left: 56px;
  }

  .editor-grid {
    grid-template-columns: 1fr;
  }

  .detail-field-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 5px;
  }

  .photo-upload-card,
  .detail-photo-card {
    align-items: flex-start;
    flex-direction: column;
  }

  .cert-drop {
    align-items: flex-start;
    flex-wrap: wrap;
  }

  .cert-upload-action {
    margin-left: 64px;
  }

  .certificate-file-card {
    grid-template-columns: 38px minmax(0, 1fr) auto 30px;
  }

  .certificate-status {
    display: none;
  }

  .detail-certificate-list {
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
