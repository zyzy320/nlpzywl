<template>
  <div class="register-page">
    <section class="page-hero">
      <div class="hero-main">
        <div class="hero-title">
          <i class="fas fa-trophy"></i>
          <h1>{{ compName || '竞赛报名' }}</h1>
          <el-tag v-if="statusText" size="small" type="success" effect="dark" class="hero-badge">{{ statusText }}</el-tag>
        </div>
        <p v-if="compDesc" class="hero-desc">{{ compDesc }}</p>
        <div class="hero-meta">
          <el-tag effect="plain" type="info" v-if="compType" class="hero-chip">
            {{ compType }}
          </el-tag>
          <el-tag effect="plain" type="info" v-if="registerRange" class="hero-chip">
            报名时间：{{ registerRange }}
          </el-tag>
        </div>
      </div>
      <div class="hero-actions">
        <el-button type="primary" @click="goBack">返回竞赛列表</el-button>
      </div>
    </section>

    <section class="content">
      <div class="guidance">
        <el-alert type="info" :closable="false" show-icon>
          <template #title>完善队伍与指导老师信息后，再上传参赛资料</template>
        </el-alert>
      </div>
      <div class="panel">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <i class="fas fa-clipboard-list card-icon"></i>
              <span>报名信息</span>
            </div>
          </template>

          <!-- 已报名：展示我的报名信息 -->
          <div v-if="registered" class="my-register">
            <el-alert
              type="success"
              :closable="false"
              show-icon
              class="my-register-alert"
            >
              <template #title>
                你已报名本竞赛，队伍：{{ userStatus.teamName || '未命名队伍' }}
                <span v-if="advisorNames" style="margin-left:6px;">（指导老师：{{ advisorNames }}）</span>
              </template>
            </el-alert>
            <div class="info-section">
              <div class="section-title">指导老师信息展示</div>
              <div class="card-grid">
                <div class="info-card" v-for="(t, ti) in teacherList" :key="ti">
                  <div class="card-actions">
                    <el-button type="primary" text size="small" @click="editTeacher(ti)">编辑</el-button>
                    <el-button type="danger" text size="small" @click="deleteTeacher(ti)">删除</el-button>
                  </div>
                  <div class="card-body">
                    <div class="avatar-circle">头像</div>
                    <div class="info-lines">
                      <div class="line"><span class="label">老师信息</span></div>
                      <div class="line">姓名：{{ t }}</div>
                      <div class="line">性别：{{ teacherGenderMap[t] || '未填写' }}</div>
                      <div class="line sub">仅展示姓名和性别</div>
                      <div class="line sub">其他信息点击编辑可查看或修改</div>
                    </div>
                  </div>
                </div>
                <div class="info-card add-card" @click="openAddTeacher">
                  <div class="add-icon">+</div>
                  <div class="add-text">添加其他老师信息</div>
                </div>
              </div>
            </div>
            <div class="student-section">
              <div class="section-title">学生信息展示</div>
              <div class="leader-row">
                <div class="info-card leader-card" v-if="leaderMember">
                  <div class="card-body">
                    <div class="avatar-circle"><img :src="avatarFor(leaderMember)" class="avatar-img" /></div>
                    <div class="info-lines">
                      <div class="line"><span class="label">队长信息</span></div>
                      <div class="line">姓名：{{ leaderMember.name || '未填写' }}</div>
                      <div class="line">专业：{{ leaderMember.major || '未填写' }}</div>
                      <div class="line">学号：{{ leaderMember.studentNo || '未填写' }}</div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="members-row">
                <div class="info-card member-card" v-for="(m, mi) in otherMembers" :key="mi">
                  <div class="card-actions">
                    <el-button v-if="userStatus.isLeader" type="danger" text size="small" @click="removeMemberFromTeam(m.studentNo)">移除</el-button>
                  </div>
                  <div class="card-body">
                    <div class="avatar-circle"><img :src="avatarFor(m)" class="avatar-img" /></div>
                    <div class="info-lines">
                      <div class="line"><span class="label">队员{{ mi + 1 }}信息</span></div>
                      <div class="line">姓名：{{ m.name || '未填写' }}</div>
                      <div class="line">专业：{{ m.major || '未填写' }}</div>
                      <div class="line">学号：{{ m.studentNo || '未填写' }}</div>
                    </div>
                  </div>
                </div>
                <div class="info-card add-card" @click="openInviteDialog">
                  <div class="add-icon">+</div>
                  <div class="add-text">添加其他队员信息</div>
                </div>
              </div>
            </div>
            <div v-if="userStatus.isLeader" class="invite-section">
              <div class="section-title">添加队员</div>
              <div class="invite-row">
                <el-input
                  v-model="inviteStudentNo"
                  size="small"
                  placeholder="请输入学号"
                  class="invite-input"
                />
                <el-button type="primary" size="small" @click="sendInvite">发送邀请</el-button>
              </div>
            </div>
            <div class="actions-line">
              <el-button type="danger" plain @click="cancelMyRegistration">取消报名</el-button>
            </div>
          </div>

          <!-- 未报名：显示报名表单 -->
          <el-form v-else :model="registerForm" label-width="110px">
            <el-form-item label="报名方式" required>
              <el-radio-group v-model="registerForm.registerType" @change="handleRegisterTypeChange">
                <el-radio label="create">创建新队伍</el-radio>
                <el-radio label="join">加入已有队伍</el-radio>
              </el-radio-group>
            </el-form-item>

            <template v-if="registerForm.registerType === 'join'">
              <el-form-item label="选择队伍" required>
                <el-select 
                  v-model="registerForm.selectedTeamId" 
                  placeholder="请选择要加入的队伍"
                  filterable
                  @focus="loadTeams"
                  style="width: 100%;"
                >
                  <el-option 
                    v-for="t in availableTeams" 
                    :key="t.teamId" 
                    :label="`${t.teamName}（${t.memberCount}人）`" 
                    :value="t.teamId" 
                  />
                </el-select>
              </el-form-item>

              <el-alert type="info" :closable="false" show-icon>
                <template #title>加入队伍将提交申请，待队长审批</template>
              </el-alert>
            </template>

            <template v-else>
              <el-form-item label="队伍名称" required>
                <el-input v-model="registerForm.teamName" placeholder="请输入队伍名称" />
              </el-form-item>

              <el-form-item label="队伍成员" required>
                <div class="member-list">
                  <div v-for="(m, idx) in registerForm.members" :key="idx" class="member-item">
                    <el-input v-model="m.name" placeholder="姓名" style="width: 24%;" />
                    <el-input v-model="m.studentNo" placeholder="学号" style="width: 24%; margin-left: 8px;" />
                    <el-input v-model="m.major" placeholder="专业" style="width: 24%; margin-left: 8px;" />
                    <el-input v-model="m.teacherName" placeholder="指导老师" style="width: 24%; margin-left: 8px;" />
                    <el-button text type="danger" @click="removeMember(idx)" style="margin-left: 8px;">删除</el-button>
                  </div>
                  <el-button type="primary" link @click="addMember">+ 添加成员</el-button>
                </div>
              </el-form-item>
            </template>

            <el-form-item>
              <el-button type="primary" :loading="registerLoading" @click="submitRegister">提交报名</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>

      <div class="panel">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <i class="fas fa-upload card-icon"></i>
              <span>资料上传</span>
              <el-tag v-if="!registered" type="primary" effect="plain" style="margin-left: 8px;">请先完成报名</el-tag>
            </div>
          </template>

        <div class="upload-form">
            <el-form label-width="90px" label-position="left" class="upload-el-form">
              <el-alert
                v-if="lastSubmitTime || lastSubmittedUrl"
                type="success"
                :closable="false"
                show-icon
                style="margin-bottom: 10px;"
              >
                <template #title>
                  已提交<span v-if="lastSubmitTime">：{{ fmt(lastSubmitTime) }}</span>
                  <el-link
                    v-if="lastSubmittedUrl"
                    :href="viewUrl(lastSubmittedUrl)"
                    target="_blank"
                    type="primary"
                    style="margin-left: 10px;"
                  >查看文件</el-link>
                </template>
              </el-alert>
              <el-form-item label="报名ID">
                <el-input v-model="materialForm.registerId" placeholder="自动填写" disabled />
              </el-form-item>

              <el-form-item label="资料文件">
                <FileUpload 
                  v-model="materialForm.filePath" 
                  :fileType="['ppt','pptx','doc','docx','xls','xlsx','pdf','zip','rar','7z','mp4','avi','mov','wmv','mkv','flv']" 
                  :fileSize="100" 
                  :limit="1"
                  :dragUpload="true"
                />
                <span class="help-text">支持多种格式，单个不超过100MB；再次提交将覆盖上次</span>
              </el-form-item>

              <el-form-item>
                <el-button type="success" :disabled="!registered" :loading="materialLoading" @click="submitMaterial">{{ submitBtnText }}</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </div>
    </section>
    <el-dialog v-model="showTeacherDialog" title="编辑指导老师" width="360px">
      <el-input v-model="tempTeacherName" placeholder="输入老师姓名" />
      <template #footer>
        <el-button @click="showTeacherDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmTeacherEdit">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="showInvite" title="添加队员" width="360px">
      <el-input v-model="inviteStudentNo" placeholder="请输入队员学号" />
      <template #footer>
        <el-button @click="showInvite = false">取消</el-button>
        <el-button type="primary" @click="() => { showInvite = false; sendInvite(); }">发送邀请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import FileUpload from '@/components/FileUpload'
import { getCompetitionTeams, registerCompetition, applyJoinTeam, getCompetitionStatus, getUploadedMaterials, submitMaterials, inviteTeamMember, removeTeamMember, cancelRegistration, listStudentCompetitions } from '@/api/competition'
import useUserStore from '@/store/modules/user'
import defAva from '@/assets/images/profile.jpg'
import { getUserProfile } from '@/api/system/user'
import { getStudentAvatars } from '@/api/admin/user'

const route = useRoute()
const router = useRouter()
const competitionId = route.params.id
const apiBase = import.meta.env.VITE_APP_BASE_API
const compName = ref(route.query.name || '')
const compDesc = ref(route.query.desc || '')
const compType = ref(route.query.type || '')
const startRaw = ref(route.query.start || '')
const endRaw = ref(route.query.end || '')

const availableTeams = ref([])
const loadingTeams = ref(false)
const registerLoading = ref(false)

const registerForm = ref({
  registerType: 'create',
  teamName: '',
  selectedTeamId: null,
  existingMemberCount: 0,
  members: [{ name: '', major: '', studentNo: '', teacherName: '' }]
})

const userStatus = ref({
  registered: false,
  teamName: '',
  isLeader: false,
  teamMembers: [],
  allMembers: [],
  teamId: null
})

const registered = ref(false)
const materialForm = ref({
  registerId: '',
  filePath: ''
})
const materialLoading = ref(false)
const inviteStudentNo = ref('')
const advisorEdit = ref('')
const lastSubmittedUrl = ref('')
const lastSubmitTime = ref('')
const participationStatus = ref('')
const submitBtnText = computed(() => lastSubmittedUrl.value ? '重新提交资料' : '提交资料')
  const showTeacherDialog = ref(false)
  const editTeacherIndex = ref(null)
  const tempTeacherName = ref('')
  const showInvite = ref(false)
  const userStore = useUserStore()
  const myClass = ref('')

function goBack() {
  router.push('/competition')
}

function fmt(d) {
  if (!d) return ''
  const dt = new Date(d)
  if (isNaN(dt.getTime())) return String(d).slice(0, 16)
  const y = dt.getFullYear()
  const m = String(dt.getMonth() + 1).padStart(2, '0')
  const da = String(dt.getDate()).padStart(2, '0')
  const hh = String(dt.getHours()).padStart(2, '0')
  const mm = String(dt.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${da} ${hh}:${mm}`
}

const registerRange = computed(() => {
  const s = fmt(startRaw.value)
  const e = fmt(endRaw.value)
  if (!s && !e) return ''
  return `${s || '未设定'} ~ ${e || '未设定'}`
})

const statusText = computed(() => {
  if (!startRaw.value || !endRaw.value) return ''
  const now = Date.now()
  const s = new Date(startRaw.value).getTime()
  const e = new Date(endRaw.value).getTime()
  if (isNaN(s) || isNaN(e)) return ''
  if (now < s) return '未开始'
  if (now > e) return '已结束'
  return '报名中'
})

async function ensureCompMeta() {
  if (compName.value && compDesc.value && compType.value && startRaw.value && endRaw.value) return
  let page = 1
  const size = 100
  for (let i = 0; i < 10; i++) {
    const res = await listStudentCompetitions(page, size, {})
    const list = (res && res.data && res.data.list) || []
    const m = list.find(c => String(c.competitionId) === String(competitionId))
    if (m) {
      compName.value = compName.value || m.competitionName || ''
      compDesc.value = compDesc.value || m.description || ''
      compType.value = compType.value || m.competitionType || ''
      startRaw.value = startRaw.value || m.registerStartTime || ''
      endRaw.value = endRaw.value || m.registerEndTime || ''
      break
    }
    if (!res || !res.data || !res.data.hasMore) break
    page++
  }
}

  const advisorNames = computed(() => {
    const members = userStatus.value.teamMembers || []
    const names = members.map(m => (m.teacherName || '').trim()).filter(Boolean)
    const uniq = Array.from(new Set(names))
    return uniq.join('、')
  })
  const teacherList = computed(() => {
    const s = (advisorEdit.value || advisorNames.value || '').trim()
    if (!s) return []
    return s.replace(/[,，]/g, '、').split('、').map(x => x.trim()).filter(Boolean)
  })
  const teacherGenderMap = reactive({})
  const leaderMember = computed(() => {
    const all = userStatus.value.allMembers || []
    const found = all.find(m => String(m.role || '').toLowerCase() === 'leader')
    return found || all[0] || null
  })
  const otherMembers = computed(() => {
    const all = userStatus.value.teamMembers || []
    return all.filter(m => String(m.role || '').toLowerCase() !== 'leader')
  })

function avatarFor(member) {
  try {
    if (!member) return userStore.avatar || defAva
    // 自己的头像用个人中心
    if (String(member.userId || '') !== '' && String(member.userId) === String(userStore.id || '')) {
      return userStore.avatar || defAva
    }
    // 其他成员：优先使用成员自身头像字段
    const av = member.avatar || member.avatarUrl
    if (av && typeof av === 'string') {
      return av.startsWith('http') ? av : apiBase + av
    }
    // 无头像字段则显示占位
    return defAva
  } catch {
    return defAva
  }
}

function classFor(member) {
  try {
    if (!member) return myClass.value || ''
    if (String(member.userId || '') !== '' && String(member.userId) === String(userStore.id || '')) {
      return myClass.value || member.class || member.className || member.clazz || '未填写'
    }
    const myName = (userStore.name || userStore.nickName || '').trim()
    if ((member.name || '').trim() && (member.name || '').trim() === myName) {
      return myClass.value || member.class || member.className || member.clazz || '未填写'
    }
    return member.class || member.className || member.clazz || '未填写'
  } catch {
    return member?.class || member?.className || member?.clazz || '未填写'
  }
}

function loadTeams() {
  if (loadingTeams.value) return
  loadingTeams.value = true
  getCompetitionTeams(competitionId).then(res => {
    const list = Array.isArray(res.data) ? res.data : []
    availableTeams.value = list.map(t => {
      let members = []
      try {
        members = t.teamMembers ? JSON.parse(t.teamMembers) : []
        if (!Array.isArray(members)) members = []
      } catch (e) {
        members = []
      }
      const approved = members.filter(m => {
        const s = String(m.status || '').toLowerCase()
        return s === '' || s === 'approved'
      })
      return { ...t, memberCount: approved.length, teamMembers: JSON.stringify(approved) }
    })
  }).finally(() => {
    loadingTeams.value = false
  })
}

function handleRegisterTypeChange() {
  if (registerForm.value.registerType === 'join') {
    registerForm.value.teamName = ''
    registerForm.value.members = [{ name: '', major: '', studentNo: '', teacherName: '' }]
    registerForm.value.existingMemberCount = 0
    loadTeams()
  }
}

function addMember() {
  registerForm.value.members.push({ name: '', major: '', studentNo: '', teacherName: '' })
}

function removeMember(index) {
  if (registerForm.value.members.length === 1) {
    ElMessage.warning('至少保留一位成员')
    return
  }
  registerForm.value.members.splice(index, 1)
}

function submitRegister() {
  // 表单校验
  if (registerForm.value.registerType === 'create') {
    if (!registerForm.value.teamName) {
      ElMessage.warning('请填写队伍名称')
      return
    }
    const hasEmpty = registerForm.value.members.some(m => !m.name || !m.studentNo || !m.major)
    if (hasEmpty) {
      ElMessage.warning('请完整填写所有成员信息')
      return
    }
  } else {
    if (!registerForm.value.selectedTeamId) {
      ElMessage.warning('请选择要加入的队伍')
      return
    }
  }

  registerLoading.value = true

  if (registerForm.value.registerType === 'join') {
    const me = registerForm.value.members[registerForm.value.members.length - 1] || { name: '', major: '', studentNo: '', teacherName: '' }
    applyJoinTeam(registerForm.value.selectedTeamId, me)
      .then(() => {
        ElMessage.success('已提交申请，待队长同意')
        refreshStatus()
      })
      .catch((err) => {
        ElMessage.error(err.message || '申请失败')
      })
      .finally(() => {
        registerLoading.value = false
      })
    return
  }

  const payload = {
    competitionId: competitionId,
    teamId: null,
    teamName: registerForm.value.teamName,
    teamMembersJson: JSON.stringify(registerForm.value.members)
  }
  registerCompetition(payload)
    .then(() => {
      const count = Array.isArray(registerForm.value.members) ? registerForm.value.members.length : 0
      if (count > 1) {
        ElMessage.success('队伍创建成功，已向成员发送邀请，待对方同意')
      } else {
        ElMessage.success('队伍创建成功，已成功报名')
      }
      refreshStatus()
    })
    .catch((err) => {
      ElMessage.error(err.message || '报名失败')
    })
    .finally(() => {
      registerLoading.value = false
    })
}

function refreshStatus() {
  getCompetitionStatus(competitionId).then(res => {
    const data = res.data || {}
    registered.value = !!data.registered
    userStatus.value.registered = registered.value
    userStatus.value.teamName = data.teamName || ''
    userStatus.value.isLeader = !!data.isLeader
    userStatus.value.teamId = data.teamId || null
    // 解析队伍成员
    let members = []
    try {
      members = data.teamMembers ? JSON.parse(data.teamMembers) : []
      if (!Array.isArray(members)) members = []
    } catch (e) {
      members = []
    }
    // 仅展示已通过成员或未标注状态成员
    userStatus.value.teamMembers = members.filter(m => {
      const s = String(m.status || '').toLowerCase()
      return s === '' || s === 'approved'
    })
    userStatus.value.allMembers = members
    try {
      const nos = Array.from(new Set((members || []).map(m => m.studentNo).filter(Boolean)))
      if (nos.length) {
        getStudentAvatars(nos).then(r => {
          const map = r?.data || {}
          (userStatus.value.allMembers || []).forEach(m => {
            const v = map[m.studentNo]
            if (v) m.avatarUrl = v
          })
          (userStatus.value.teamMembers || []).forEach(m => {
            const v = map[m.studentNo]
            if (v) m.avatarUrl = v
          })
        }).catch(() => {})
      }
    } catch (e) {}
    materialForm.value.registerId = data.registerId || ''
    if (materialForm.value.registerId) {
      getUploadedMaterials(materialForm.value.registerId).then(mres => {
        const d = mres.data || {}
        materialForm.value.filePath = d.pptPath || d.pdfPath || ''
        lastSubmittedUrl.value = d.pptPath || d.pdfPath || ''
        lastSubmitTime.value = d.submitTime || ''
        participationStatus.value = d.participationStatus || ''
      })
    }
    advisorEdit.value = Array.from(new Set((members || []).map(m => (m.teacherName || '').trim()).filter(Boolean))).join('、')
  })
}

function submitMaterial() {
  if (!materialForm.value.registerId) {
    ElMessage.warning('请先完成报名')
    return
  }
  materialLoading.value = true
  submitMaterials({
    registerId: materialForm.value.registerId,
    pptPath: materialForm.value.filePath || '',
    pdfPath: ''
  }).then(() => {
    ElMessage.success('提交成功')
    // 刷新提交信息
    if (materialForm.value.registerId) {
      getUploadedMaterials(materialForm.value.registerId).then(mres => {
        const d = mres.data || {}
        lastSubmittedUrl.value = d.pptPath || d.pdfPath || materialForm.value.filePath || ''
        lastSubmitTime.value = d.submitTime || new Date()
        participationStatus.value = d.participationStatus || '已提交'
      })
    }
  }).catch(() => {
    ElMessage.error('提交失败')
  }).finally(() => {
    materialLoading.value = false
  })
}

function viewUrl(path) {
  if (!path) return '#'
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return apiBase + path
}

function sendInvite() {
  if (!userStatus.value.teamId) {
    ElMessage.warning('未找到队伍信息')
    return
  }
  const sno = (inviteStudentNo.value || '').trim()
  if (!sno) {
    ElMessage.warning('请填写学号')
    return
  }
  inviteTeamMember(userStatus.value.teamId, sno).then(() => {
    ElMessage.success('已发送邀请')
    inviteStudentNo.value = ''
  }).catch((e) => {
    const msg = (e && e.msg) || (e && e.message) || '邀请失败'
    ElMessage.error(msg)
  })
}

function removeMemberFromTeam(studentNo) {
  if (!userStatus.value.teamId) {
    ElMessage.warning('未找到队伍信息')
    return
  }
  if (!studentNo) {
    ElMessage.warning('缺少队员学号')
    return
  }
  ElMessageBox.confirm('确定移除该队员吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    return removeTeamMember(userStatus.value.teamId, studentNo)
  }).then(() => {
    ElMessage.success('已移除队员')
    refreshStatus()
  }).catch(() => {})
}

function cancelMyRegistration() {
  if (!materialForm.value.registerId) {
    ElMessage.warning('未找到报名记录')
    return
  }
  ElMessageBox.confirm('确认取消该竞赛的报名？', '提示', { type: 'warning' })
    .then(() => cancelRegistration(materialForm.value.registerId))
    .then(() => {
      ElMessage.success('已取消报名')
      registered.value = false
      inviteStudentNo.value = ''
      materialForm.value = { registerId: '', pptPath: '', pdfPath: '' }
      refreshStatus()
    })
    .catch(() => {})
}

function saveAdvisor() {
  if (!userStatus.value.teamId) {
    ElMessage.warning('未找到队伍信息')
    return
  }
  const text = (advisorEdit.value || '').trim()
  const normalized = text.replace(/[,，]/g, '、')
  const members = (userStatus.value.allMembers || []).map(m => ({ ...m, teacherName: normalized }))
  const payload = {
    competitionId: competitionId,
    teamId: userStatus.value.teamId,
    teamName: userStatus.value.teamName,
    teamMembersJson: JSON.stringify(members)
  }
  registerCompetition(payload).then(() => {
    ElMessage.success('已保存指导老师')
    refreshStatus()
  }).catch(err => {
    ElMessage.error(err?.message || '保存失败')
  })
}

function editTeacher(i) {
  const list = teacherList.value
  tempTeacherName.value = list[i] || ''
  editTeacherIndex.value = i
  showTeacherDialog.value = true
}

function deleteTeacher(i) {
  const list = teacherList.value.slice()
  list.splice(i, 1)
  advisorEdit.value = list.join('、')
  saveAdvisor()
}

function openAddTeacher() {
  tempTeacherName.value = ''
  editTeacherIndex.value = null
  showTeacherDialog.value = true
}

function confirmTeacherEdit() {
  const name = (tempTeacherName.value || '').trim()
  if (!name) {
    showTeacherDialog.value = false
    return
  }
  const list = teacherList.value.slice()
  if (editTeacherIndex.value === null || editTeacherIndex.value < 0) {
    list.push(name)
  } else {
    list[editTeacherIndex.value] = name
  }
  advisorEdit.value = list.join('、')
  showTeacherDialog.value = false
  saveAdvisor()
}

function openInviteDialog() {
  showInvite.value = true
}

onMounted(async () => {
  await ensureCompMeta()
  await refreshStatus()
  try {
    const res = await getUserProfile()
    const u = res?.data || {}
    myClass.value = u.className || u.clazz || ''
  } catch (e) {
    myClass.value = ''
  }
})
</script>

<style scoped>
.register-page {
  padding: 0 24px 24px;
  /* 统一紫色基色（作用于本页面） */
  --el-color-primary: #7c4dff;
  max-width: 1400px;
  margin: 0 auto;
}
.page-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  margin-bottom: 16px;
  color: #fff;
  background: linear-gradient(135deg, #7c4dff 0%, #8c5bff 45%, #a784ff 100%);
  /* 全幅铺满（超出容器） */
  width: 100vw;
  margin-left: calc(50% - 50vw);
  margin-right: calc(50% - 50vw);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 6px 18px rgba(124, 77, 255, 0.25);
}
.hero-main {
  flex: 1;
}
.hero-title {
  display: flex;
  align-items: center;
  gap: 10px;
}
.hero-title h1 {
  font-size: 24px;
  font-weight: 700;
  margin: 0;
}
.hero-title .fa-trophy {
  font-size: 18px;
}
.hero-badge {
  background-color: rgba(255, 255, 255, 0.25);
  border: none;
}
.hero-desc {
  margin: 10px 0 8px 0;
  opacity: 0.92;
}
.hero-meta .el-tag {
  border-color: rgba(255, 255, 255, 0.5);
  color: #fff;
  background: rgba(255, 255, 255, 0.12);
}
.hero-chip + .hero-chip {
  margin-left: 8px;
}
.hero-actions .el-button--primary {
  background-color: rgba(255, 255, 255, 0.18);
  border-color: transparent;
}
.guidance {
  margin-bottom: 6px;
}
.content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.panel {
  width: 100%;
}
.card-header {
  display: flex;
  align-items: center;
  color: var(--el-color-primary);
  font-weight: 600;
  gap: 6px;
}
.card-icon {
  font-size: 14px;
}
.upload-el-form {
  width: 100%;
}
.member-item {
  border: none;
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.my-register-alert {
  margin-bottom: 12px;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 6px 0 8px 0;
}
.advisor-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.advisor-input {
  width: 280px;
}
.member-rows {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.member-chip-row {
  display: flex;
  align-items: stretch;
  gap: 12px;
  flex-wrap: wrap;
}
.member-chip {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  min-width: 240px;
}
.member-chip.leader {
  min-width: 320px;
  box-shadow: 0 2px 6px rgba(0,0,0,0.06);
}
.avatar-thumb {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: #f0f0f0;
  border: 1px solid #dcdcdc;
}
.chip-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}
.name-line {
  display: flex;
  align-items: center;
  gap: 8px;
}
.chip-name {
  font-weight: 600;
  color: #333;
}
.role-tag {
  padding: 2px 6px;
  border-radius: 12px;
  background: #eef2ff;
  color: #5c6ac4;
  font-size: 12px;
}
.sub-line {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  font-size: 12px;
}
.status-tag {
  color: #f56c6c;
}
.chip-close {
  position: absolute;
  right: 8px;
  top: 8px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  color: #999;
}
.add-chip {
  justify-content: center;
}
.add-plus {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #fafafa;
  border: 1px dashed #dcdcdc;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #777;
  font-size: 18px;
}
.member-links {
  margin-top: 8px;
}
.member-hint {
  margin-top: 6px;
  color: #888;
  font-size: 12px;
}
.member-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 8px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  background: #fafbff;
}
.member-text {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #333;
}
.member-text .dot {
  width: 6px;
  height: 6px;
  background: var(--el-color-primary);
  border-radius: 50%;
  display: inline-block;
  margin-right: 6px;
}
.invite-section {
  margin-top: 12px;
}
.invite-row {
  display: flex;
  align-items: center;
  gap: 8px;
}
.invite-input {
  width: 240px;
}
.actions-line {
  margin-top: 10px;
}
.advisor-edit {
  margin: 6px 0 10px 0;
}
.advisor-form .hint {
  color: #666;
  margin-left: 8px;
  font-size: 12px;
  line-height: 28px;
}
.help-text {
  display: block;
  margin-left: 0;
  margin-top: 6px;
  color: #888;
  font-size: 12px;
}
.info-section {
  margin-top: 16px;
}
.student-section {
  margin-top: 16px;
}
.leader-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 12px;
}
.leader-card {
  width: 420px;
}
.members-row {
  display: flex;
  align-items: stretch;
  gap: 16px;
  flex-wrap: wrap;
}
.member-card {
  width: 420px;
}
.member-square {
  position: relative;
  width: 220px;
  height: 120px;
  border: 1px solid #cfcfcf;
  border-radius: 6px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}
.member-square-text {
  color: #555;
}
.member-square-remove {
  position: absolute;
  right: 8px;
  top: 6px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  color: #999;
}
.add-square {
  flex-direction: column;
  gap: 6px;
}
.card-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}
.info-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  min-height: 140px;
  position: relative;
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.info-card .card-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  gap: 8px;
}
.info-card .card-actions.bottom {
  position: static;
  align-self: flex-end;
}
.info-card .card-body {
  display: flex;
  align-items: center;
  gap: 16px;
}
.avatar-circle {
  width: 110px;
  height: 110px;
  border-radius: 50%;
  border: 1px solid #cfcfcf;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
}
.leader-card .avatar-circle,
.member-card .avatar-circle {
  width: 110px;
  height: 110px;
}
.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}
.name-row .name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.role-lite {
  margin-left: 8px;
  font-size: 12px;
  color: #999;
}
.major-row,
.id-row {
  color: #666;
  font-size: 14px;
}
.class-row {
  color: #666;
  font-size: 14px;
}
.avatar-square {
  width: 72px;
  height: 72px;
  border: 1px solid #cfcfcf;
  background: #fafafa;
}
.info-lines .line {
  line-height: 1.6;
  color: #333;
}
.info-lines .line.sub {
  color: #777;
  font-size: 12px;
}
.info-lines .label {
  font-weight: 600;
}
.member-box {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #555;
}
.add-card {
  border-style: dashed;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  cursor: pointer;
  color: #777;
  width: 520px;
  min-height: 180px;
}
.add-card .add-icon {
  font-size: 36px;
  font-weight: 700;
}
.add-card .add-text {
  margin-top: 10px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .register-page {
    padding: 14px;
  }
  .hero-title h1 {
    font-size: 20px;
  }
  .card-grid {
    grid-template-columns: 1fr;
  }
}
</style>
