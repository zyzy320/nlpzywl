<template>
  <div class="teacher-page">
    <header class="header-nav">
      <div class="nav-container">
        <div class="logo-section">
          <i class="fas fa-trophy"></i>
          <span class="logo-text">智启赛途</span>
        </div>
        <nav class="main-nav">
          <router-link to="/teacher" class="nav-item" :class="{ active: $route.path === '/teacher' }">首页</router-link>
          <router-link to="/teacher-center/profile" class="nav-item" :class="{ active: $route.path === '/teacher-center/profile' }">个人中心</router-link>
        </nav>
        <div class="nav-actions">
          <el-dropdown @command="handleCommand" class="avatar-container" trigger="hover">
            <div class="avatar-wrapper">
              <img :src="userStore.avatar" class="user-avatar-circle" />
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <router-link to="/teacher-center/profile">
                  <el-dropdown-item>个人中心</el-dropdown-item>
                </router-link>
                <el-dropdown-item divided command="logout">
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="main-content">
      <section class="profile-header">
        <div class="avatar-wrap">
          <userAvatar />
        </div>
        <div class="profile-info">
          <h1 class="name">{{ displayName }}</h1>
          <div class="tags">
            <span class="tag chip" v-if="teacherInfo.unit"><i class="fa fa-university"></i><span class="tag-text">单位：{{ teacherInfo.unit }}</span></span>
            <span class="tag chip" v-if="teacherInfo.title"><i class="fa fa-graduation-cap"></i><span class="tag-text">职称：{{ teacherInfo.title }}</span></span>
            <span class="tag chip" v-if="teacherInfo.position"><i class="fa fa-briefcase"></i><span class="tag-text">职务：{{ teacherInfo.position }}</span></span>
          </div>
          <div class="meta">
            <span><i class="fa fa-users"></i> 角色：{{ state.roleGroup }}</span>
            <span v-if="state.user.createTime"><i class="fa fa-clock"></i> 创建时间：{{ state.user.createTime }}</span>
          </div>
          <div class="actions">
            <button class="btn primary" @click="openEdit"><i class="fa fa-edit"></i> 编辑资料</button>
            <button class="btn" @click="openPwd"><i class="fa fa-key"></i> 修改密码</button>
          </div>
          <div class="profile-completeness">
            <div class="complete-label">资料完善度</div>
            <div class="complete-bar">
              <div class="complete-fill" :style="{ width: completeness + '%' }"></div>
            </div>
            <div class="complete-percent">{{ completeness }}%</div>
          </div>
        </div>
      </section>

      <section class="summary-cards">
        <div class="summary-card">
          <div class="summary-icon last"><i class="fa fa-sign-in-alt"></i></div>
          <div class="summary-info">
            <div class="summary-label">最近登录时间</div>
            <div class="summary-value">{{ lastLoginDisplay }}</div>
          </div>
        </div>
        <div class="summary-card">
          <div class="summary-icon secure"><i class="fa fa-shield-alt"></i></div>
          <div class="summary-info">
            <div class="summary-label">安全设置状态</div>
            <div class="summary-value">{{ securityStatus }}</div>
          </div>
        </div>
      </section>

      <div class="content-wrapper">
        <aside class="side-nav">
          <div
            v-for="item in sideNav"
            :key="item.key"
            class="side-nav-item"
            :class="{ active: activeSection === item.key }"
            @click="activeSection = item.key"
          >
            <i :class="item.icon"></i>
            <span>{{ item.label }}</span>
            <i v-if="activeSection === item.key" class="fas fa-angle-right side-arrow"></i>
          </div>
        </aside>
        <section class="right-content">
          <div v-if="activeSection === 'role'" class="info-card theme-role">
            <h3><i class="fa fa-shield-alt"></i> 角色信息</h3>
            <div class="role-group">{{ state.roleGroup }}</div>
            <div class="post-group" v-if="state.postGroup">岗位：{{ state.postGroup }}</div>
          </div>
          <div v-else-if="activeSection === 'account'" class="info-card theme-account">
            <h3><i class="fa fa-id-card"></i> 账户信息</h3>
            <ul class="info-list">
              <li>
                <span class="label">用户名</span>
                <span class="value">{{ state.user.userName }}</span>
              </li>
              <li>
                <span class="label">性别</span>
                <span class="value">{{ sexLabel }}</span>
              </li>
              <li>
                <span class="label">邮箱</span>
                <span class="value">{{ state.user.email || '未填写' }}</span>
              </li>
              <li>
                <span class="label">手机</span>
                <span class="value">{{ state.user.phonenumber || '未填写' }}</span>
              </li>
              <li v-if="state.user.dept">
                <span class="label">部门</span>
                <span class="value">{{ state.user.dept.deptName }}</span>
              </li>
            </ul>
          </div>
          <div v-else-if="activeSection === 'teacher'" class="info-card theme-academic">
            <h3><i class="fa fa-chalkboard-teacher"></i> 教师信息</h3>
            <ul class="info-list">
              <li>
                <span class="label">姓名</span>
                <span class="value">{{ teacherInfo.realName || '未填写' }}</span>
              </li>
              <li>
                <span class="label">性别</span>
                <span class="value">{{ teacherInfoSexLabel }}</span>
              </li>
              <li>
                <span class="label">单位</span>
                <span class="value">{{ teacherInfo.unit || '未填写' }}</span>
              </li>
              <li>
                <span class="label">职称</span>
                <span class="value">{{ teacherInfo.title || '未填写' }}</span>
              </li>
              <li>
                <span class="label">职务</span>
                <span class="value">{{ teacherInfo.position || '未填写' }}</span>
              </li>
              <li>
                <span class="label">政治面貌</span>
                <span class="value">{{ teacherInfo.politicalStatus || '未填写' }}</span>
              </li>
              <li>
                <span class="label">出生年月</span>
                <span class="value">{{ birthDateDisplay }}</span>
              </li>
              <li>
                <span class="label">联系电话</span>
                <span class="value">{{ state.user.phonenumber || '未填写' }}</span>
              </li>
              <li>
                <span class="label">电子邮箱</span>
                <span class="value">{{ state.user.email || '未填写' }}</span>
              </li>
            </ul>
          </div>
        </section>
      </div>

      <el-dialog v-model="editDialogVisible" title="编辑个人资料" width="720px" :close-on-click-modal="false" align-center class="center-dialog">
        <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="100px">
          <div class="section-title"><i class="fa fa-user"></i> 基本信息</div>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="editForm.realName" placeholder="教师真实姓名" maxlength="30" />
          </el-form-item>
          <el-form-item label="性别" prop="sex">
            <el-radio-group v-model="editForm.sex">
              <el-radio value="0">男</el-radio>
              <el-radio value="1">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="单位" prop="unit">
            <el-input v-model="editForm.unit" placeholder="所在单位" maxlength="100" />
          </el-form-item>
          <el-form-item label="职称" prop="title">
            <el-input v-model="editForm.title" placeholder="职称" maxlength="50" />
          </el-form-item>
          <el-form-item label="职务" prop="position">
            <el-input v-model="editForm.position" placeholder="职务" maxlength="50" />
          </el-form-item>
          <el-form-item label="政治面貌" prop="politicalStatus">
            <el-input v-model="editForm.politicalStatus" placeholder="政治面貌" maxlength="50" />
          </el-form-item>
          <el-form-item label="出生年月" prop="birthDate">
            <el-date-picker
              v-model="editForm.birthDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="联系电话" prop="phonenumber">
            <el-input v-model="editForm.phonenumber" maxlength="11" placeholder="手机号" />
          </el-form-item>
          <el-form-item label="电子邮箱" prop="email">
            <el-input v-model="editForm.email" maxlength="50" placeholder="邮箱" />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="editDialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="submitEdit">保存修改</el-button>
          </div>
        </template>
      </el-dialog>

      <el-dialog v-model="pwdDialogVisible" title="修改密码" width="560px" :close-on-click-modal="false" align-center class="center-dialog">
        <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
          <el-form-item label="旧密码" prop="oldPassword" required>
            <el-input v-model="pwdForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword" required>
            <el-input v-model="pwdForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword" required>
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="pwdDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitPwd">保存</el-button>
          </div>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup name="TeacherProfile">
import userAvatar from '@/views/system/user/profile/userAvatar.vue'
import { updateUserPwd } from '@/api/system/user'
import { getTeacherProfile, updateTeacherProfile } from '@/api/teacher'
import { formatDate as formatDateText } from '@/utils/index'
import { ElMessageBox, ElMessage } from 'element-plus'
import useUserStore from '@/store/modules/user'

const router = useRouter()
const activeSection = ref('role')
const sideNav = [
  { key: 'role', label: '角色信息', icon: 'fa fa-shield-alt' },
  { key: 'account', label: '账户信息', icon: 'fa fa-id-card' },
  { key: 'teacher', label: '教师信息', icon: 'fa fa-chalkboard-teacher' }
]
const state = reactive({
  user: {},
  roleGroup: '',
  postGroup: ''
})
const userStore = useUserStore()
const teacherInfo = reactive({
  realName: '',
  sex: '',
  unit: '',
  title: '',
  position: '',
  politicalStatus: '',
  birthDate: null
})

const displayName = computed(() => {
  return teacherInfo.realName || state.user.nickName || state.user.userName || '未填写'
})

const lastLoginDisplay = computed(() => {
  const ts = state.user && state.user.loginDate
  return ts ? formatDateText(ts) : '—'
})

const securityStatus = computed(() => {
  const hasPhone = !!(state.user && state.user.phonenumber)
  const hasEmail = !!(state.user && state.user.email)
  if (hasPhone && hasEmail) return '已绑定手机与邮箱'
  if (hasPhone) return '已绑定手机'
  if (hasEmail) return '已绑定邮箱'
  return '未绑定联系方式'
})

const sexLabel = computed(() => {
  const s = state.user && state.user.sex
  if (s === '0' || s === 0) return '男'
  if (s === '1' || s === 1) return '女'
  return '—'
})

const teacherInfoSexLabel = computed(() => {
  const s = teacherInfo.sex
  if (s === '0' || s === 0) return '男'
  if (s === '1' || s === 1) return '女'
  return '—'
})

const birthDateDisplay = computed(() => {
  const d = teacherInfo.birthDate
  if (!d) return '未填写'
  if (typeof d === 'string') return d
  return formatDateText(d)
})

const completeness = computed(() => {
  const items = [
    state.user.nickName || teacherInfo.realName,
    state.user.phonenumber,
    state.user.email,
    teacherInfo.unit,
    teacherInfo.title,
    teacherInfo.position,
    teacherInfo.politicalStatus,
    teacherInfo.birthDate
  ]
  const total = items.length
  const filled = items.filter(v => v !== undefined && v !== null && String(v).trim() !== '').length
  return Math.max(0, Math.min(100, Math.round((filled / total) * 100)))
})

function loadProfile() {
  getTeacherProfile().then(response => {
    state.user = response.data || {}
    state.roleGroup = response.roleGroup || '教师'
    state.postGroup = response.postGroup || ''
    const info = response.teacherInfo
    if (info) {
      teacherInfo.realName = info.realName || ''
      teacherInfo.sex = info.sex != null ? String(info.sex) : ''
      teacherInfo.unit = info.unit || ''
      teacherInfo.title = info.title || ''
      teacherInfo.position = info.position || ''
      teacherInfo.politicalStatus = info.politicalStatus || ''
      teacherInfo.birthDate = info.birthDate || null
    }
  }).catch(() => {
    state.roleGroup = '教师'
  })
}

onMounted(() => {
  loadProfile()
})

function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logOut().then(() => {
        location.href = '/login'
      })
    }).catch(() => {})
  }
}

const editRef = ref()
const pwdRef = ref()
const saving = ref(false)
const editDialogVisible = ref(false)
const editForm = reactive({
  realName: '',
  sex: '0',
  unit: '',
  title: '',
  position: '',
  politicalStatus: '',
  birthDate: '',
  phonenumber: '',
  email: ''
})
const editRules = {
  phonenumber: [
    { pattern: /^1[3-9]\d{9}$|^$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ]
}

function openEdit() {
  editForm.realName = teacherInfo.realName || ''
  editForm.sex = String(teacherInfo.sex ?? state.user.sex ?? '0')
  editForm.unit = teacherInfo.unit || ''
  editForm.title = teacherInfo.title || ''
  editForm.position = teacherInfo.position || ''
  editForm.politicalStatus = teacherInfo.politicalStatus || ''
  editForm.birthDate = teacherInfo.birthDate ? (typeof teacherInfo.birthDate === 'string' ? teacherInfo.birthDate : formatDateText(teacherInfo.birthDate)) : ''
  editForm.phonenumber = state.user.phonenumber || ''
  editForm.email = state.user.email || ''
  editDialogVisible.value = true
}

async function submitEdit() {
  if (!editRef?.value) return
  try {
    await editRef.value.validate()
  } catch (e) {
    return
  }
  const payload = {
    realName: editForm.realName || undefined,
    sex: editForm.sex,
    unit: editForm.unit || undefined,
    title: editForm.title || undefined,
    position: editForm.position || undefined,
    politicalStatus: editForm.politicalStatus || undefined,
    birthDate: editForm.birthDate || undefined,
    phonenumber: editForm.phonenumber || undefined,
    email: editForm.email || undefined
  }
  saving.value = true
  try {
    await updateTeacherProfile(payload)
    state.user.phonenumber = payload.phonenumber ?? state.user.phonenumber
    state.user.email = payload.email ?? state.user.email
    state.user.sex = payload.sex
    teacherInfo.realName = payload.realName ?? teacherInfo.realName
    teacherInfo.sex = payload.sex ?? teacherInfo.sex
    teacherInfo.unit = payload.unit ?? teacherInfo.unit
    teacherInfo.title = payload.title ?? teacherInfo.title
    teacherInfo.position = payload.position ?? teacherInfo.position
    teacherInfo.politicalStatus = payload.politicalStatus ?? teacherInfo.politicalStatus
    teacherInfo.birthDate = payload.birthDate || teacherInfo.birthDate
    ElMessage.success('修改成功')
    editDialogVisible.value = false
    loadProfile()
  } catch (err) {
    const msg = (err && err.msg) || (err && err.message) || (err && err.response && err.response.data && err.response.data.msg) || '保存失败'
    ElMessage.error(msg)
  } finally {
    saving.value = false
  }
}

const pwdDialogVisible = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const equalToPassword = (rule, value, callback) => {
  if (pwdForm.newPassword !== value) callback(new Error('两次输入的密码不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '旧密码不能为空', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '新密码不能为空', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' },
    { pattern: /^[^<>"'|\\\\]+$/, message: '不能包含非法字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '确认密码不能为空', trigger: 'blur' },
    { validator: equalToPassword, trigger: 'blur' }
  ]
}

function openPwd() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdDialogVisible.value = true
}

function submitPwd() {
  if (!pwdRef?.value) return
  pwdRef.value.validate(valid => {
    if (!valid) return
    updateUserPwd(pwdForm.oldPassword, pwdForm.newPassword).then(() => {
      ElMessage.success('修改成功')
      pwdDialogVisible.value = false
    }).catch((e) => {
      const msg = (e && e.msg) || (e && e.message) || (e && e.response && e.response.data && e.response.data.msg) || '修改失败'
      ElMessage.error(msg)
    })
  })
}
</script>

<style scoped>
.teacher-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f9fafb;
}
.header-nav {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}
.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  height: 64px;
  gap: 32px;
}
.logo-section {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  font-size: 20px;
  font-weight: 600;
}
.logo-text { font-size: 18px; }
.main-nav {
  display: flex;
  align-items: center;
  gap: 24px;
  flex: 1;
}
.nav-item {
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 0;
  cursor: pointer;
  transition: all 0.3s;
}
.nav-item:hover,
.nav-item.active { color: white; }
.nav-actions { display: flex; align-items: center; gap: 16px; }
.avatar-container { display: flex; align-items: center; }
.avatar-wrapper { display: flex; align-items: center; cursor: pointer; }
.user-avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 2px rgba(255,255,255,0.3);
}

.main-content {
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
}
.profile-header {
  display: flex;
  gap: 24px;
  background: #ffffff;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 10px 28px rgba(64, 158, 255, 0.12);
}
.summary-cards {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}
.summary-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 6px 18px rgba(64, 158, 255, 0.1);
}
.summary-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.summary-icon.last { background: linear-gradient(135deg, #409eff, #337ecc); }
.summary-icon.secure { background: linear-gradient(135deg, #10b981, #22c55e); }
.summary-info { display: flex; flex-direction: column; gap: 4px; }
.summary-label { color: #6b7280; font-size: 13px; }
.summary-value { color: #111827; font-size: 16px; font-weight: 600; }
.avatar-wrap {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #409eff;
  box-shadow: 0 0 0 6px #ecf5ff, 0 12px 28px rgba(64, 158, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}
.profile-info { flex: 1; display: flex; flex-direction: column; gap: 10px; }
.name { font-size: 24px; color: #111827; font-weight: 700; }
.tags { display: flex; gap: 6px; flex-wrap: wrap; }
.tag {
  background: #ecf5ff;
  color: #409eff;
  border: 1px solid #d9ecff;
  padding: 8px 12px;
  border-radius: 16px;
  font-size: 13px;
  display: inline-flex;
  gap: 6px;
  align-items: center;
  font-weight: 600;
}
.meta { color: #6b7280; display: flex; gap: 16px; font-size: 13px; }
.actions { margin-top: 8px; display: flex; gap: 10px; }
.btn {
  background: #fff;
  border: 1px solid #e5e7eb;
  color: #374151;
  border-radius: 8px;
  padding: 10px 16px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
}
.btn:hover { background: #f9fafb; }
.btn.primary {
  background: #409eff;
  color: white;
  border: none;
  box-shadow: 0 8px 16px rgba(64, 158, 255, 0.25);
}
.btn.primary:hover { background: #337ecc; }
.profile-completeness { margin-top: 8px; display: flex; align-items: center; gap: 12px; }
.complete-label { color: #409eff; font-weight: 600; font-size: 13px; }
.complete-bar {
  flex: 1;
  height: 10px;
  background: #f3f4f6;
  border-radius: 999px;
}
.complete-fill {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(135deg, #409eff, #337ecc);
}
.complete-percent { color: #111827; font-weight: 700; font-size: 13px; }

.content-wrapper {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 20px;
  align-items: start;
  margin-top: 28px;
}
.side-nav {
  background: #f3f4f6;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 6px 18px rgba(64, 158, 255, 0.1);
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.side-nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s;
  background: #ffffff;
}
.side-nav-item:hover { background: #ecf5ff; }
.side-nav-item.active {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #ffffff;
  box-shadow: 0 6px 18px rgba(64, 158, 255, 0.18);
}
.side-nav-item.active i { color: #ffffff; }
.side-arrow { margin-left: auto; }
.info-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.08);
  border: 1px solid #e5e7eb;
}
.right-content { display: flex; flex-direction: column; gap: 18px; }
.info-card h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  color: #337ecc;
  font-weight: 700;
  margin-bottom: 12px;
}
.info-card h3 i {
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: #ecf5ff;
  border: 1px solid #d9ecff;
  color: #409eff;
}
.info-list { list-style: none; margin: 0; padding: 0; display: grid; gap: 10px; }
.info-list li {
  display: flex;
  justify-content: space-between;
  color: #374151;
  font-size: 14px;
  padding: 8px 0;
  border-top: 1px dashed #ecf5ff;
  line-height: 1.6;
}
.info-list .label { color: #6b7280; }
.info-list .value { color: #111827; font-weight: 400; }
.role-group, .post-group {
  background: #ecf5ff;
  color: #337ecc;
  border: 1px solid #d9ecff;
  border-radius: 12px;
  padding: 12px 14px;
  font-size: 14px;
}
.theme-role { border-color: #d9ecff; }
.theme-account { border-color: #d9ecff; }
.theme-academic { border-color: #d9ecff; }
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 12px;
}
.dialog-footer { display: flex; justify-content: flex-end; gap: 8px; }
:deep(.center-dialog) {
  margin: 0 !important;
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}

@media (max-width: 992px) {
  .content-wrapper { grid-template-columns: 1fr; }
  .profile-header { flex-direction: column; align-items: center; text-align: center; }
}
</style>
