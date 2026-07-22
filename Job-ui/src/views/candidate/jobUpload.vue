<template>
  <div class="job-upload-page">
    <CandidateNavbar />

    <main class="job-upload-page__main">
      <section class="page-head">
        <div class="page-head__header">
          <h1>上传岗位信息</h1>
          <p>上传或填写目标岗位信息，系统将自动解析岗位要求</p>
        </div>

        <div class="step-nav">
          <div class="step-nav__item step-nav__item--active">
            <span class="step-nav__number">1</span>
            <span class="step-nav__label">岗位上传</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">2</span>
            <span class="step-nav__label">岗位解析</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">3</span>
            <span class="step-nav__label">目标岗位选择</span>
          </div>
          <div class="step-nav__line"></div>
          <div class="step-nav__item">
            <span class="step-nav__number">4</span>
            <span class="step-nav__label">人岗匹配</span>
          </div>
        </div>
      </section>

      <section class="content-grid">
        <div class="content-grid__left">
          <div class="upload-area">
            <div class="upload-area__header">
              <h3>文件上传</h3>
              <p>支持PDF、Word、TXT格式，单个文件不超过10MB</p>
            </div>

            <div
              class="upload-area__drop-zone"
              :class="{
                'upload-area__drop-zone--dragging': fileUploadState.isDragging,
                'upload-area__drop-zone--uploading': fileUploadState.isUploading
              }"
              @dragover.prevent="handleDragOver"
              @dragleave="handleDragLeave"
              @drop.prevent="handleDrop"
              @click="triggerFileInput"
            >
              <input
                ref="fileInputRef"
                type="file"
                class="upload-area__file-input"
                accept=".pdf,.doc,.docx,.txt"
                multiple
                @change="handleFileSelect"
                :disabled="fileUploadState.isUploading"
              />

              <div v-if="fileUploadState.isUploading" class="upload-area__uploading">
                <el-progress :percentage="fileUploadState.uploadProgress" :stroke-width="8" />
                <p>{{ fileUploadState.uploadProgressText }}</p>
              </div>

              <div v-else class="upload-area__content">
                <div class="upload-area__icon">
                  <i class="fas fa-cloud-upload-alt"></i>
                </div>
                <p class="upload-area__hint">拖拽文件到此处</p>
                <p class="upload-area__sub-hint">或点击选择文件上传</p>
              </div>
            </div>

            <div class="upload-area__info">
              <div class="upload-area__info-item">
                <i class="fas fa-file-pdf"></i>
                <span>PDF</span>
              </div>
              <div class="upload-area__info-item">
                <i class="fas fa-file-word"></i>
                <span>Word</span>
              </div>
              <div class="upload-area__info-item">
                <i class="fas fa-file-alt"></i>
                <span>TXT</span>
              </div>
              <div class="upload-area__info-item">
                <i class="fas fa-hdd"></i>
                <span>≤10MB</span>
              </div>
            </div>

            <div v-if="fileUploadState.uploadError" class="upload-area__error">
              <i class="fas fa-exclamation-circle"></i>
              <span>{{ fileUploadState.uploadError }}</span>
            </div>

            <div v-if="fileUploadState.uploadSuccess" class="upload-area__success">
              <i class="fas fa-check-circle"></i>
              <span>{{ fileUploadState.uploadSuccess }}</span>
            </div>
          </div>

          <div class="jd-input">
            <div class="jd-input__header">
              <h3>JD文本粘贴</h3>
              <p>直接粘贴岗位描述文本，系统将自动解析关键信息</p>
            </div>

            <div class="jd-input__textarea-wrapper">
              <textarea
                v-model="jdInputState.jdText"
                class="jd-input__textarea"
                placeholder="请粘贴岗位描述文本，如：&#10;&#10;岗位名称：Java开发工程师&#10;岗位级别：中级&#10;所属行业：互联网&#10;工作地点：北京&#10;&#10;核心职责：&#10;- 负责后端系统开发&#10;- 参与架构设计&#10;&#10;必备技能：&#10;- Java&#10;- Spring Boot&#10;- MySQL"
                :rows="10"
                @input="handleJdInput"
              ></textarea>
              <div class="jd-input__toolbar">
                <span class="jd-input__char-count">
                  {{ jdInputState.charCount }} / {{ jdInputState.maxLength }}
                </span>
                <div class="jd-input__actions">
                  <button
                    class="jd-input__btn jd-input__btn--secondary"
                    @click="clearJdText"
                    :disabled="!jdInputState.jdText"
                  >
                    <i class="fas fa-trash"></i>
                    清空
                  </button>
                  <button
                    class="jd-input__btn jd-input__btn--primary"
                    @click="parseJdText"
                    :disabled="!jdInputState.canParse"
                  >
                    <i class="fas fa-magic"></i>
                    解析
                  </button>
                </div>
              </div>
            </div>

            <div v-if="!jdInputState.canParse && jdInputState.jdText.length === 0" class="jd-input__tip">
              <i class="fas fa-info-circle"></i>
              <span>请输入岗位描述文本后再点击解析</span>
            </div>

            <div v-if="jdInputState.isParsing" class="jd-input__parsing">
              <el-spinner />
              <span>正在解析...</span>
            </div>

            <div v-if="jdInputState.parseSuccess" class="jd-input__success">
              <i class="fas fa-check-circle"></i>
              <span>解析成功，已提取岗位关键信息</span>
            </div>

            <div v-if="jdInputState.parseError" class="jd-input__error">
              <i class="fas fa-exclamation-circle"></i>
              <span>{{ jdInputState.parseError }}</span>
            </div>
          </div>

          <div class="manual-form">
            <div class="manual-form__header">
              <h3>手动填写岗位信息</h3>
              <p>当文件或文本解析不完整时，可手动补充填写</p>
            </div>

            <el-form
              ref="formRef"
              :model="formData"
              :rules="formRules"
              label-width="120px"
              class="manual-form__form"
            >
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="岗位名称" prop="jobName">
                    <el-input
                      v-model="formData.jobName"
                      placeholder="请输入岗位名称"
                      class="manual-form__input"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="岗位级别" prop="level">
                    <el-select
                      v-model="formData.level"
                      placeholder="请选择岗位级别"
                      class="manual-form__select"
                    >
                      <el-option
                        v-for="option in levelOptions"
                        :key="option"
                        :label="option"
                        :value="option"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="所属行业" prop="industry">
                    <el-select
                      v-model="formData.industry"
                      placeholder="请选择所属行业"
                      class="manual-form__select"
                    >
                      <el-option
                        v-for="option in industryOptions"
                        :key="option"
                        :label="option"
                        :value="option"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="工作地点" prop="location">
                    <el-input
                      v-model="formData.location"
                      placeholder="请输入工作地点"
                      class="manual-form__input"
                    />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="核心职责" prop="responsibilities">
                <el-input
                  v-model="formData.responsibilities"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入核心职责，多个职责用换行分隔"
                  class="manual-form__textarea"
                />
              </el-form-item>

              <el-form-item label="必备技能" prop="requiredSkills">
                <el-input
                  v-model="formData.requiredSkills"
                  type="textarea"
                  :rows="2"
                  placeholder="请输入必备技能，多个技能用逗号分隔"
                  class="manual-form__textarea"
                />
              </el-form-item>

              <el-form-item label="加分技能">
                <el-input
                  v-model="formData.plusSkills"
                  type="textarea"
                  :rows="2"
                  placeholder="请输入加分技能，多个技能用逗号分隔"
                  class="manual-form__textarea"
                />
              </el-form-item>

              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="工作经验" prop="experience">
                    <el-select
                      v-model="formData.experience"
                      placeholder="请选择工作经验要求"
                      class="manual-form__select"
                    >
                      <el-option
                        v-for="option in experienceOptions"
                        :key="option"
                        :label="option"
                        :value="option"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="学历要求" prop="education">
                    <el-select
                      v-model="formData.education"
                      placeholder="请选择学历要求"
                      class="manual-form__select"
                    >
                      <el-option
                        v-for="option in educationOptions"
                        :key="option"
                        :label="option"
                        :value="option"
                      />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item class="manual-form__submit">
                <button
                  class="manual-form__btn manual-form__btn--primary"
                  @click="submitForm"
                  :disabled="manualFormState.isSubmitting"
                >
                  <i class="fas fa-save"></i>
                  {{ manualFormState.isSubmitting ? '保存中...' : '保存岗位信息' }}
                </button>
                <button
                  class="manual-form__btn manual-form__btn--secondary"
                  @click="resetForm"
                >
                  <i class="fas fa-rotate-right"></i>
                  重置
                </button>
              </el-form-item>
            </el-form>

            <div v-if="manualFormState.submitSuccess" class="manual-form__success">
              <i class="fas fa-check-circle"></i>
              <span>{{ manualFormState.submitSuccess }}</span>
            </div>

            <div v-if="manualFormState.submitError" class="manual-form__error">
              <i class="fas fa-exclamation-circle"></i>
              <span>{{ manualFormState.submitError }}</span>
            </div>
          </div>
        </div>

        <div class="content-grid__right">
          <div class="record-list">
            <div class="record-list__header">
              <h3>上传记录</h3>
              <p>查看历史上传的岗位信息及解析状态</p>
            </div>

            <div v-if="records.length === 0" class="record-list__empty">
              <i class="fas fa-history"></i>
              <p>暂无上传记录</p>
            </div>

            <div v-else class="record-list__table-wrapper">
              <table class="record-list__table">
                <thead>
                  <tr>
                    <th>岗位/文件名称</th>
                    <th>上传类型</th>
                    <th>上传时间</th>
                    <th>解析状态</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="record in records" :key="record.id" class="record-list__row">
                    <td class="record-list__name">
                      <span class="record-list__icon">
                        <i v-if="isFile(record.type)" class="fas fa-file"></i>
                        <i v-else class="fas fa-file-alt"></i>
                      </span>
                      {{ record.name }}
                    </td>
                    <td>
                      <span class="record-list__type-badge">{{ record.type }}</span>
                    </td>
                    <td>{{ record.uploadTime }}</td>
                    <td>
                      <span class="record-list__status" :class="`record-list__status--${record.status}`">
                        <i v-if="record.status === 'parsing'" class="fas fa-spinner fa-spin"></i>
                        <i v-else-if="record.status === 'success'" class="fas fa-check"></i>
                        <i v-else-if="record.status === 'failed'" class="fas fa-times"></i>
                        <i v-else class="fas fa-clock"></i>
                        {{ getStatusText(record.status) }}
                      </span>
                    </td>
                    <td class="record-list__actions">
                      <button
                        class="record-list__btn record-list__btn--view"
                        @click="handleViewRecord(record)"
                      >
                        <i class="fas fa-eye"></i>
                        查看
                      </button>
                      <button
                        v-if="record.status !== 'parsing'"
                        class="record-list__btn record-list__btn--reparse"
                        @click="handleReparse(record)"
                      >
                        <i class="fas fa-rotate-right"></i>
                        重新解析
                      </button>
                      <button
                        class="record-list__btn record-list__btn--delete"
                        @click="handleDelete(record)"
                      >
                        <i class="fas fa-trash"></i>
                        删除
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>

          <div v-if="showJumpButton" class="jump-card">
            <div class="jump-card__content">
              <i class="fas fa-check-circle"></i>
              <div>
                <h4>解析完成</h4>
                <p>岗位信息已成功解析，可进入下一步</p>
              </div>
            </div>
            <router-link to="/candidate/jobParse" class="jump-card__btn">
              去岗位解析
              <i class="fas fa-arrow-right"></i>
            </router-link>
          </div>
        </div>
      </section>

      <el-dialog
        v-model="showDeleteDialog"
        title="确认删除"
        width="400px"
        class="record-list__dialog"
      >
        <p>确定要删除这条上传记录吗？此操作不可恢复。</p>
        <template #footer>
          <el-button @click="showDeleteDialog = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete">确定删除</el-button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import CandidateNavbar from '@/components/CandidateNavbar.vue'

const router = useRouter()

const fileInputRef = ref(null)
const formRef = ref(null)

const fileUploadState = reactive({
  isDragging: false,
  isUploading: false,
  uploadProgress: 0,
  uploadProgressText: '',
  uploadError: '',
  uploadSuccess: ''
})

const jdInputState = reactive({
  jdText: '',
  isParsing: false,
  parseSuccess: '',
  parseError: '',
  maxLength: 5000
})

jdInputState.charCount = computed(() => jdInputState.jdText.length)
jdInputState.canParse = computed(() => jdInputState.jdText.length > 0 && !jdInputState.isParsing)

const manualFormState = reactive({
  isSubmitting: false,
  submitSuccess: '',
  submitError: ''
})

const records = ref([
  { id: 1, name: 'Java开发工程师岗位JD.pdf', type: 'PDF文件', uploadTime: '2026-07-16 10:30:00', status: 'success' },
  { id: 2, name: 'AI产品经理', type: '文本输入', uploadTime: '2026-07-16 09:20:00', status: 'parsing' },
  { id: 3, name: '前端开发工程师JD.docx', type: 'Word文件', uploadTime: '2026-07-15 16:45:00', status: 'failed' },
  { id: 4, name: '数据分析岗位描述.txt', type: 'TXT文件', uploadTime: '2026-07-15 14:20:00', status: 'success' },
  { id: 5, name: '测试开发工程师', type: '文本输入', uploadTime: '2026-07-14 11:30:00', status: 'unparsed' }
])

const showJumpButton = ref(false)
const showDeleteDialog = ref(false)
const deletingRecord = ref(null)

let nextId = 100

const industryOptions = ['互联网', '人工智能', '金融科技', '电子商务', '教育培训', '医疗健康', '制造业', '新能源', '游戏', '其他']
const levelOptions = ['初级', '初级/中级', '中级', '中级/高级', '高级', '资深', '专家']
const educationOptions = ['大专及以下', '本科', '硕士', '博士及以上']
const experienceOptions = ['应届毕业生', '1年以下', '1-3年', '3-5年', '5-10年', '10年以上']

const formData = reactive({
  jobName: '',
  level: '',
  industry: '',
  location: '',
  responsibilities: '',
  requiredSkills: '',
  plusSkills: '',
  experience: '',
  education: ''
})

const formRules = {
  jobName: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择岗位级别', trigger: 'change' }],
  industry: [{ required: true, message: '请选择所属行业', trigger: 'change' }],
  location: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  responsibilities: [{ required: true, message: '请输入核心职责', trigger: 'blur' }],
  requiredSkills: [{ required: true, message: '请输入必备技能', trigger: 'blur' }],
  experience: [{ required: true, message: '请选择工作经验要求', trigger: 'change' }],
  education: [{ required: true, message: '请选择学历要求', trigger: 'change' }]
}

const handleDragOver = () => { fileUploadState.isDragging = true }
const handleDragLeave = () => { fileUploadState.isDragging = false }

const handleDrop = (e) => {
  fileUploadState.isDragging = false
  const files = Array.from(e.dataTransfer.files)
  processFiles(files)
}

const triggerFileInput = () => {
  if (!fileUploadState.isUploading) {
    fileInputRef.value?.click()
  }
}

const handleFileSelect = (e) => {
  const files = Array.from(e.target.files)
  processFiles(files)
  e.target.value = ''
}

const processFiles = (files) => {
  if (files.length === 0) return
  if (fileUploadState.isUploading) {
    ElMessage.warning('正在上传中，请稍后再试')
    return
  }

  const validFiles = files.filter(file => {
    const ext = file.name.split('.').pop().toLowerCase()
    return ['pdf', 'doc', 'docx', 'txt'].includes(ext) && file.size <= 10 * 1024 * 1024
  })

  const invalidFiles = files.filter(file => !validFiles.includes(file))
  if (invalidFiles.length > 0) {
    fileUploadState.uploadError = `有 ${invalidFiles.length} 个文件格式或大小不符合要求`
    setTimeout(() => { fileUploadState.uploadError = '' }, 3000)
  }

  if (validFiles.length === 0) return

  fileUploadState.isUploading = true
  fileUploadState.uploadProgress = 0
  fileUploadState.uploadError = ''
  fileUploadState.uploadSuccess = ''

  const totalFiles = validFiles.length
  let uploadedCount = 0

  validFiles.forEach((file) => {
    fileUploadState.uploadProgressText = `正在上传 ${file.name}...`
    
    const interval = setInterval(() => {
      fileUploadState.uploadProgress += Math.random() * 20
      if (fileUploadState.uploadProgress >= 100) {
        fileUploadState.uploadProgress = 100
        clearInterval(interval)
        uploadedCount++
        
        if (uploadedCount === totalFiles) {
          setTimeout(() => {
            fileUploadState.isUploading = false
            fileUploadState.uploadProgress = 0
            fileUploadState.uploadSuccess = `成功上传 ${totalFiles} 个文件`
            setTimeout(() => { fileUploadState.uploadSuccess = '' }, 3000)
            
            handleFileUploadSuccess({
              files: validFiles.map(f => ({
                name: f.name,
                type: getFileType(f.name),
                size: f.size,
                uploadTime: new Date().toLocaleString('zh-CN', {
                  year: 'numeric', month: '2-digit', day: '2-digit',
                  hour: '2-digit', minute: '2-digit', second: '2-digit'
                }).replace(/\//g, '-')
              }))
            })
          }, 500)
        }
      }
    }, 200)
  })
}

const getFileType = (fileName) => {
  const ext = fileName.split('.').pop().toLowerCase()
  const typeMap = { 'pdf': 'PDF文件', 'doc': 'Word文件', 'docx': 'Word文件', 'txt': 'TXT文件' }
  return typeMap[ext] || '其他文件'
}

const handleFileUploadSuccess = ({ files }) => {
  files.forEach(file => {
    records.value.unshift({
      id: nextId++,
      name: file.name,
      type: file.type,
      uploadTime: file.uploadTime,
      status: 'parsing'
    })
  })

  setTimeout(() => {
    files.forEach(file => {
      const record = records.value.find(r => r.name === file.name)
      if (record) record.status = 'success'
    })
    showJumpButton.value = true
    setTimeout(() => { showJumpButton.value = false }, 10000)
    ElMessage.success('文件上传成功，正在解析中...')
  }, 1500)
}

const handleJdInput = () => {
  jdInputState.parseSuccess = ''
  jdInputState.parseError = ''
}

const clearJdText = () => {
  jdInputState.jdText = ''
  jdInputState.parseSuccess = ''
  jdInputState.parseError = ''
}

const parseJdText = () => {
  if (!jdInputState.canParse) return

  jdInputState.isParsing = true
  jdInputState.parseSuccess = ''
  jdInputState.parseError = ''

  setTimeout(() => {
    jdInputState.isParsing = false
    
    if (jdInputState.jdText.length < 10) {
      jdInputState.parseError = '文本内容过少，请输入完整的岗位描述'
    } else {
      jdInputState.parseSuccess = '解析成功，已提取岗位关键信息'
      const parsedData = parseJdTextContent(jdInputState.jdText)
      handleTextParseSuccess({ text: jdInputState.jdText, parsedData })
    }
  }, 1500)
}

const parseJdTextContent = (text) => {
  const lines = text.split('\n')
  const data = {}
  lines.forEach(line => {
    line = line.trim()
    if (!line) return
    if (line.includes('岗位名称') || line.includes('职位名称')) {
      data.jobName = line.replace(/(岗位名称|职位名称)[:：]\s*/, '')
    } else if (line.includes('岗位级别') || line.includes('职位级别')) {
      data.level = line.replace(/(岗位级别|职位级别)[:：]\s*/, '')
    } else if (line.includes('所属行业')) {
      data.industry = line.replace(/所属行业[:：]\s*/, '')
    } else if (line.includes('工作地点')) {
      data.location = line.replace(/工作地点[:：]\s*/, '')
    } else if (line.includes('核心职责') || line.includes('岗位职责')) {
      data.responsibilities = line.replace(/(核心职责|岗位职责)[:：]\s*/, '')
    } else if (line.includes('必备技能') || line.includes('核心技能')) {
      data.requiredSkills = line.replace(/(必备技能|核心技能)[:：]\s*/, '')
    } else if (line.includes('加分技能')) {
      data.plusSkills = line.replace(/加分技能[:：]\s*/, '')
    } else if (line.includes('工作经验')) {
      data.experience = line.replace(/工作经验[:：]\s*/, '')
    } else if (line.includes('学历要求')) {
      data.education = line.replace(/学历要求[:：]\s*/, '')
    }
  })
  return data
}

const handleTextParseSuccess = ({ text, parsedData }) => {
  const uploadTime = new Date().toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  }).replace(/\//g, '-')

  records.value.unshift({
    id: nextId++,
    name: parsedData.jobName || '未命名岗位',
    type: '文本输入',
    uploadTime,
    status: 'success'
  })

  if (parsedData) {
    Object.keys(parsedData).forEach(key => {
      if (formData.hasOwnProperty(key)) {
        formData[key] = parsedData[key] || ''
      }
    })
  }

  showJumpButton.value = true
  setTimeout(() => { showJumpButton.value = false }, 10000)
  ElMessage.success('文本解析成功')
}

const submitForm = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    manualFormState.isSubmitting = true
    manualFormState.submitSuccess = ''
    manualFormState.submitError = ''

    setTimeout(() => {
      manualFormState.isSubmitting = false
      manualFormState.submitSuccess = '岗位信息保存成功'
      setTimeout(() => { manualFormState.submitSuccess = '' }, 3000)
      
      records.value.unshift({
        id: nextId++,
        name: formData.jobName,
        type: '手动填写',
        uploadTime: new Date().toLocaleString('zh-CN', {
          year: 'numeric', month: '2-digit', day: '2-digit',
          hour: '2-digit', minute: '2-digit', second: '2-digit'
        }).replace(/\//g, '-'),
        status: 'success'
      })

      showJumpButton.value = true
      setTimeout(() => { showJumpButton.value = false }, 10000)
    }, 1000)
  } catch (error) {
    ElMessage.error('请填写完整的必填字段')
  }
}

const resetForm = () => {
  if (!formRef.value) return
  formRef.value.resetFields()
  manualFormState.submitSuccess = ''
  manualFormState.submitError = ''
}

const isFile = (type) => ['PDF文件', 'Word文件', 'TXT文件'].includes(type)

const getStatusText = (status) => {
  const statusMap = { 'unparsed': '未解析', 'parsing': '解析中', 'success': '成功', 'failed': '失败' }
  return statusMap[status] || status
}

const handleViewRecord = (record) => {
  if (record.status === 'success') {
    router.push('/candidate/jobParse')
  } else {
    ElMessage.warning('该记录尚未解析完成')
  }
}

const handleReparse = (record) => {
  record.status = 'parsing'
  
  setTimeout(() => {
    record.status = Math.random() > 0.2 ? 'success' : 'failed'
    if (record.status === 'success') {
      showJumpButton.value = true
      setTimeout(() => { showJumpButton.value = false }, 10000)
      ElMessage.success('重新解析成功')
    } else {
      ElMessage.error('解析失败，请检查文件或文本内容')
    }
  }, 2000)
}

const handleDelete = (record) => {
  deletingRecord.value = record
  showDeleteDialog.value = true
}

const confirmDelete = () => {
  if (deletingRecord.value) {
    const index = records.value.findIndex(r => r.id === deletingRecord.value.id)
    if (index > -1) records.value.splice(index, 1)
    showDeleteDialog.value = false
    ElMessage.success('删除成功')
  }
}
</script>

<style scoped>
.job-upload-page {
  min-height: 100vh;
  background: #f4f7fb;
}

.job-upload-page__main {
  width: min(1280px, calc(100% - 40px));
  margin: 0 auto;
  padding: 30px 0 48px;
}

.page-head { margin-bottom: 30px; }

.page-head__header { margin-bottom: 24px; }
.page-head__header h1 { margin: 0 0 8px; font-size: 32px; font-weight: 800; color: #132238; }
.page-head__header p { margin: 0; font-size: 16px; color: #64748b; }

.step-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  padding: 20px;
  background: #ffffff;
  border-radius: 8px;
  border: 1px solid #e5edf5;
}

.step-nav__item { display: flex; flex-direction: column; align-items: center; gap: 6px; }
.step-nav__number {
  width: 36px; height: 36px; border-radius: 50%;
  background: #e5edf5; color: #94a3b8;
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 700;
}
.step-nav__label { font-size: 13px; color: #94a3b8; font-weight: 500; }

.step-nav__item--active .step-nav__number { background: linear-gradient(135deg, #0891b2 0%, #0e7490 100%); color: #ffffff; }
.step-nav__item--active .step-nav__label { color: #0891b2; }

.step-nav__line { width: 60px; height: 2px; background: #e5edf5; margin: 0 16px; }

.content-grid { display: grid; grid-template-columns: 1fr 0.45fr; gap: 20px; }
.content-grid__left { display: flex; flex-direction: column; gap: 20px; }
.content-grid__right { display: flex; flex-direction: column; gap: 20px; position: sticky; top: 90px; height: fit-content; }

.jump-card {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  border: 1px solid #86efac;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.jump-card__content { display: flex; align-items: flex-start; gap: 12px; }
.jump-card__content i { font-size: 28px; color: #16a34a; flex-shrink: 0; }
.jump-card__content h4 { margin: 0 0 4px; font-size: 16px; font-weight: 700; color: #166534; }
.jump-card__content p { margin: 0; font-size: 14px; color: #15803d; }
.jump-card__btn {
  display: inline-flex; align-items: center; justify-content: center; gap: 8px;
  padding: 12px 24px; background: #16a34a; color: #ffffff;
  border-radius: 6px; font-size: 14px; font-weight: 600;
  text-decoration: none; transition: all 0.2s ease;
}
.jump-card__btn:hover { background: #15803d; transform: translateY(-1px); }

.upload-area {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.upload-area__header { margin-bottom: 20px; }
.upload-area__header h3 { margin: 0 0 6px; font-size: 18px; font-weight: 700; color: #132238; }
.upload-area__header p { margin: 0; color: #64748b; font-size: 14px; }

.upload-area__drop-zone {
  border: 2px dashed #cbd5e1; border-radius: 8px;
  padding: 40px; text-align: center; cursor: pointer;
  transition: all 0.2s ease; background: #fafbfc;
}
.upload-area__drop-zone:hover { border-color: #0891b2; background: #ecfeff; }
.upload-area__drop-zone--dragging { border-color: #22d3ee; background: #ecfeff; box-shadow: inset 0 0 30px rgba(8, 145, 178, 0.1); }
.upload-area__drop-zone--uploading { cursor: not-allowed; border-color: #0891b2; }

.upload-area__file-input { display: none; }

.upload-area__content { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.upload-area__icon {
  width: 64px; height: 64px; border-radius: 50%;
  background: linear-gradient(135deg, #ecfeff 0%, #f0fdfa 100%);
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; color: #0891b2; margin-bottom: 8px;
}
.upload-area__hint { margin: 0; font-size: 16px; font-weight: 600; color: #334155; }
.upload-area__sub-hint { margin: 0; font-size: 14px; color: #94a3b8; }

.upload-area__uploading { display: flex; flex-direction: column; align-items: center; gap: 12px; }
.upload-area__uploading p { margin: 0; color: #0891b2; font-size: 14px; }

.upload-area__info { display: flex; justify-content: center; gap: 24px; margin-top: 16px; flex-wrap: wrap; }
.upload-area__info-item { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #64748b; }
.upload-area__info-item i { color: #0891b2; }

.upload-area__error {
  display: flex; align-items: center; gap: 8px;
  margin-top: 12px; padding: 10px 14px;
  background: #fef2f2; border-radius: 6px;
  color: #dc2626; font-size: 14px;
}

.upload-area__success {
  display: flex; align-items: center; gap: 8px;
  margin-top: 12px; padding: 10px 14px;
  background: #dcfce7; border-radius: 6px;
  color: #16a34a; font-size: 14px;
}

.jd-input {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.jd-input__header { margin-bottom: 16px; }
.jd-input__header h3 { margin: 0 0 6px; font-size: 18px; font-weight: 700; color: #132238; }
.jd-input__header p { margin: 0; color: #64748b; font-size: 14px; }

.jd-input__textarea-wrapper { display: flex; flex-direction: column; gap: 12px; }
.jd-input__textarea {
  width: 100%; padding: 16px; border: 1px solid #e5edf5;
  border-radius: 8px; font-size: 14px; line-height: 1.6;
  color: #334155; resize: vertical; font-family: inherit;
  box-sizing: border-box;
}
.jd-input__textarea:focus { outline: none; border-color: #0891b2; box-shadow: 0 0 0 3px rgba(8, 145, 178, 0.1); }

.jd-input__toolbar { display: flex; justify-content: space-between; align-items: center; }
.jd-input__char-count { font-size: 13px; color: #64748b; }
.jd-input__actions { display: flex; gap: 10px; }

.jd-input__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 8px 16px; border-radius: 6px;
  font-size: 14px; font-weight: 600;
  cursor: pointer; border: none;
  transition: all 0.2s ease;
}
.jd-input__btn--primary { background: #0891b2; color: #ffffff; }
.jd-input__btn--primary:hover:not(:disabled) { background: #0e7490; }
.jd-input__btn--primary:disabled { background: #cbd5e1; cursor: not-allowed; }
.jd-input__btn--secondary { background: #f1f5f9; color: #64748b; }
.jd-input__btn--secondary:hover:not(:disabled) { background: #e2e8f0; color: #334155; }
.jd-input__btn--secondary:disabled { background: #f8fafc; color: #cbd5e1; cursor: not-allowed; }

.jd-input__tip {
  display: flex; align-items: center; gap: 8px;
  margin-top: 12px; padding: 10px 14px;
  background: #fffbeb; border-radius: 6px;
  color: #d97706; font-size: 14px;
}

.jd-input__parsing {
  display: flex; align-items: center; justify-content: center; gap: 10px;
  margin-top: 12px; padding: 12px;
  background: #ecfeff; border-radius: 6px;
  color: #0891b2; font-size: 14px;
}

.jd-input__success {
  display: flex; align-items: center; gap: 8px;
  margin-top: 12px; padding: 10px 14px;
  background: #dcfce7; border-radius: 6px;
  color: #16a34a; font-size: 14px;
}

.jd-input__error {
  display: flex; align-items: center; gap: 8px;
  margin-top: 12px; padding: 10px 14px;
  background: #fef2f2; border-radius: 6px;
  color: #dc2626; font-size: 14px;
}

.manual-form {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.manual-form__header { margin-bottom: 20px; }
.manual-form__header h3 { margin: 0 0 6px; font-size: 18px; font-weight: 700; color: #132238; }
.manual-form__header p { margin: 0; color: #64748b; font-size: 14px; }

.manual-form__input, .manual-form__select, .manual-form__textarea { width: 100%; }

.manual-form__submit {
  display: flex; gap: 12px;
  padding-left: 120px; margin-top: 24px;
}

.manual-form__btn {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 10px 24px; border-radius: 6px;
  font-size: 14px; font-weight: 600;
  cursor: pointer; border: none;
  transition: all 0.2s ease;
}
.manual-form__btn--primary { background: #0891b2; color: #ffffff; }
.manual-form__btn--primary:hover:not(:disabled) { background: #0e7490; }
.manual-form__btn--primary:disabled { background: #cbd5e1; cursor: not-allowed; }
.manual-form__btn--secondary { background: #f1f5f9; color: #64748b; }
.manual-form__btn--secondary:hover { background: #e2e8f0; color: #334155; }

.manual-form__success {
  display: flex; align-items: center; gap: 8px;
  margin-top: 16px; padding: 12px 16px;
  background: #dcfce7; border-radius: 6px;
  color: #16a34a; font-size: 14px;
}

.manual-form__error {
  display: flex; align-items: center; gap: 8px;
  margin-top: 16px; padding: 12px 16px;
  background: #fef2f2; border-radius: 6px;
  color: #dc2626; font-size: 14px;
}

.record-list {
  background: #ffffff; border: 1px solid #e5edf5;
  border-radius: 8px; padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}
.record-list__header { margin-bottom: 20px; }
.record-list__header h3 { margin: 0 0 6px; font-size: 18px; font-weight: 700; color: #132238; }
.record-list__header p { margin: 0; color: #64748b; font-size: 14px; }

.record-list__empty { text-align: center; padding: 60px 20px; }
.record-list__empty i { font-size: 48px; color: #cbd5e1; margin-bottom: 16px; }
.record-list__empty p { color: #94a3b8; font-size: 14px; margin: 0; }

.record-list__table-wrapper { overflow-x: auto; }
.record-list__table { width: 100%; border-collapse: collapse; }
.record-list__table th, .record-list__table td { padding: 14px 16px; text-align: left; border-bottom: 1px solid #f1f5f9; }
.record-list__table th { background: #f8fafc; font-weight: 600; color: #334155; font-size: 14px; }

.record-list__row:hover { background: #fafbfc; }

.record-list__name { display: flex; align-items: center; gap: 10px; font-weight: 500; color: #334155; }
.record-list__icon {
  width: 28px; height: 28px; border-radius: 6px;
  background: #f1f5f9; display: flex;
  align-items: center; justify-content: center;
  font-size: 14px; color: #64748b; flex-shrink: 0;
}

.record-list__type-badge { display: inline-block; padding: 4px 10px; border-radius: 4px; background: #f1f5f9; color: #64748b; font-size: 12px; }

.record-list__status {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 4px 10px; border-radius: 4px;
  font-size: 12px; font-weight: 500;
}
.record-list__status--unparsed { background: #fef3c7; color: #d97706; }
.record-list__status--parsing { background: #dbeafe; color: #2563eb; }
.record-list__status--success { background: #dcfce7; color: #16a34a; }
.record-list__status--failed { background: #fee2e2; color: #dc2626; }

.record-list__actions { display: flex; gap: 8px; }
.record-list__btn {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 6px 12px; border-radius: 4px;
  font-size: 12px; font-weight: 500;
  cursor: pointer; border: none;
  transition: all 0.2s ease;
}
.record-list__btn--view { background: #ecfeff; color: #0891b2; }
.record-list__btn--view:hover { background: #cffafe; }
.record-list__btn--reparse { background: #fffbeb; color: #d97706; }
.record-list__btn--reparse:hover { background: #fef3c7; }
.record-list__btn--delete { background: #fee2e2; color: #dc2626; }
.record-list__btn--delete:hover { background: #fecaca; }

@media (max-width: 980px) {
  .content-grid { grid-template-columns: 1fr; }
  .content-grid__right { position: static; }
  .step-nav__line { width: 40px; margin: 0 8px; }
  .step-nav__label { font-size: 12px; }
}

@media (max-width: 768px) {
  .record-list__table { font-size: 12px; }
  .record-list__table th, .record-list__table td { padding: 10px 8px; }
  .record-list__actions { flex-direction: column; gap: 4px; }
  .record-list__btn { padding: 4px 8px; }
}

@media (max-width: 640px) {
  .page-head__header h1 { font-size: 24px; }
  .step-nav { flex-wrap: wrap; gap: 16px; }
  .step-nav__line { display: none; }
  .step-nav__item { flex-direction: row; gap: 8px; }
}
</style>

