﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="student-page">
    <CandidateNavbar v-if="!isTeacher" />
    <header v-else class="header-nav">
      <div class="nav-container">
        <div class="logo-section">
          <i class="fas fa-trophy"></i>
          <span class="logo-text">开源智学</span>
        </div>
        <nav class="main-nav">
          <router-link :to="{ path: '/enterprise', query: { menu: 'competition' } }" class="nav-item" :class="{ active: route.path === '/enterprise' && (route.query.menu === 'competition' || !route.query.menu) }">岗位管理</router-link>
          <router-link :to="{ path: '/enterprise', query: { menu: 'review' } }" class="nav-item" :class="{ active: route.path === '/enterprise' && route.query.menu === 'review' }">筛选管理</router-link>
          <router-link :to="{ path: '/enterprise', query: { menu: 'my-teams' } }" class="nav-item" :class="{ active: route.path === '/enterprise' && route.query.menu === 'my-teams' }">收到简历岗位</router-link>
        </nav>
        <div class="nav-actions">
          <el-dropdown @command="handleCommand" class="avatar-container" trigger="hover">
            <div class="avatar-wrapper">
              <img :src="userStore.avatar" class="user-avatar-circle" />
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <router-link :to="profileCenterPath">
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
      <section class="profile-header" :class="{ 'candidate-profile-header': !isTeacher }">
        <div class="profile-identity">
          <div class="avatar-wrap">
            <userAvatar />
          </div>
          <div class="profile-info">
            <div class="profile-kicker">{{ isTeacher ? 'ENTERPRISE ACCOUNT' : 'CANDIDATE CENTER' }}</div>
            <div class="headline-row">
              <h1 class="name">{{ isTeacher ? teacherProfile.name : student.name }}</h1>
              <span class="identity-pill">{{ isTeacher ? '企业端' : '求职者' }}</span>
            </div>
            <p class="profile-note">{{ isTeacher ? '管理岗位发布、筛选与团队协作信息。' : '把资料、投递和消息收在一个地方，找工作时少一点东翻西找。' }}</p>
            <div v-if="!isTeacher" class="candidate-facts">
              <span class="fact-chip"><i class="fa fa-user-tie"></i><b>角色</b>{{ state.roleGroup || candidateIdentity }}</span>
              <span class="fact-chip"><i class="fa fa-id-badge"></i><b>账号</b>{{ candidateAccount }}</span>
              <span class="fact-chip"><i class="fa fa-phone"></i><b>手机</b>{{ candidatePhone }}</span>
              <span class="fact-chip"><i class="fa fa-envelope"></i><b>邮箱</b>{{ candidateEmail }}</span>
              <span class="fact-chip"><i class="fa fa-compass"></i><b>求职方向</b>{{ candidateDirection }}</span>
              <span class="fact-chip"><i class="fa fa-bullseye"></i><b>目标岗位</b>{{ student.major || '待完善' }}</span>
              <span class="fact-chip"><i class="fa fa-briefcase"></i><b>求职状态</b>{{ student.clazz || '待完善' }}</span>
            </div>
            <div v-else class="tags">
              <span class="tag chip"><i class="fa fa-user"></i><span class="tag-text">用户名：{{ state.user.userName || '未填写' }}</span></span>
              <span class="tag chip"><i class="fa fa-briefcase"></i><span class="tag-text">职位：{{ teacherProfile.position }}</span></span>
              <span class="tag chip"><i class="fa fa-graduation-cap"></i><span class="tag-text">职称：{{ teacherProfile.title }}</span></span>
              <span class="tag chip"><i class="fa fa-building"></i><span class="tag-text">工作单位：{{ teacherProfile.workUnit }}</span></span>
              <span class="tag chip"><i class="fa fa-envelope"></i><span class="tag-text">邮箱：{{ state.user.email || '未填写' }}</span></span>
              <span class="tag chip"><i class="fa fa-phone"></i><span class="tag-text">手机号：{{ state.user.phonenumber || '未填写' }}</span></span>
            </div>
          </div>
        </div>
        <aside class="profile-dock">
          <div class="meta">
            <span><i class="fa fa-users"></i> {{ state.roleGroup }}</span>
            <span v-if="state.user.createTime"><i class="fa fa-clock"></i> {{ state.user.createTime }}</span>
          </div>
          <div class="profile-completeness">
            <div class="complete-top">
              <div>
                <div class="complete-label">资料完整度</div>
              </div>
              <div class="complete-percent">{{ completeness }}%</div>
            </div>
            <div class="complete-bar">
              <div class="complete-fill" :style="{ width: completeness + '%' }"></div>
            </div>
          </div>
          <div class="actions">
            <button class="btn primary" @click="openEdit"><i class="fa fa-edit"></i> 编辑资料</button>
            <button class="btn" @click="openPwd"><i class="fa fa-key"></i> 修改密码</button>
          </div>
        </aside>
      </section>

      <section v-if="isTeacher" class="summary-cards">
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
        <div class="summary-card">
          <div class="summary-icon list"><i class="fa fa-list-ul"></i></div>
          <div class="summary-info">
            <div class="summary-label">{{ thirdSummaryLabel }}</div>
            <div class="summary-value">{{ thirdSummaryValue }}</div>
          </div>
        </div>
      </section>

      <section v-if="!isTeacher" class="candidate-deliveries info-card theme-registered">
        <header class="delivery-head">
          <div>
            <h2><i class="fa fa-paper-plane"></i> 已投递岗位</h2>
          </div>
          <span>共 {{ registeredCompetitions.length }} 条记录</span>
        </header>
        <div class="registered-list">
          <div v-for="item in registeredCompetitions" :key="item.id" class="registered-item">
            <div class="registered-left">
              <span class="status-pill" :class="item.statusClass">{{ item.statusText }}</span>
            </div>
            <div class="registered-name">
              <strong>{{ item.name }}</strong>
              <div class="delivery-meta">
                <span class="delivery-resume"><i class="fa fa-file-lines"></i>{{ item.resumeName }}</span>
                <time v-if="item.submittedAt"><i class="fa fa-clock"></i>{{ item.submittedAt }}</time>
              </div>
            </div>
            <div class="registered-actions">
              <a class="link-detail" @click="gotoCompetition(item)">查看详情 <i class="fas fa-angle-right"></i></a>
              <a v-if="item.registerId && item.canCancel" class="link-cancel" @click="onCancel(item)"><i class="fa fa-times"></i> 取消投递</a>
            </div>
          </div>
          <div v-if="registeredCompetitions.length === 0" class="registered-empty">暂无投递记录</div>
        </div>
      </section>

      <div v-if="isTeacher" class="content-wrapper">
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
          <div v-if="!isTeacher" class="side-hint-card">
            <span class="side-hint-card__mark"><i class="fa fa-seedling"></i></span>
            <div>
              <b>{{ candidateNextHint.title }}</b>
              <p>{{ candidateNextHint.desc }}</p>
            </div>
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
              <li v-if="state.user.dept && !isTeacher">
                <span class="label">部门</span>
                <span class="value">{{ state.user.dept.deptName }}</span>
              </li>
            </ul>
          </div>
          <div v-else-if="activeSection === 'academic' && !isTeacher" class="info-card theme-academic">
            <h3><i class="fa fa-id-badge"></i> 求职资料</h3>
            <ul class="info-list">
              <li>
                <span class="label">姓名</span>
                <span class="value">{{ student.name }}</span>
              </li>
              <li>
                <span class="label">档案号</span>
                <span class="value">{{ student.studentNo }}</span>
              </li>
              <li>
                <span class="label">求职方向</span>
                <span class="value">{{ student.college }}</span>
              </li>
              <li>
                <span class="label">目标岗位</span>
                <span class="value">{{ student.major }}</span>
              </li>
              <li>
                <span class="label">当前状态</span>
                <span class="value">{{ student.clazz }}</span>
              </li>
            </ul>
          </div>
          <div v-else-if="activeSection === 'teacher' && isTeacher" class="info-card theme-academic">
            <h3><i class="fa fa-briefcase"></i> 企业信息</h3>
            <ul class="info-list">
              <li>
                <span class="label">工号</span>
                <span class="value">{{ teacherProfile.workNo }}</span>
              </li>
              <li>
                <span class="label">职位</span>
                <span class="value">{{ teacherProfile.position }}</span>
              </li>
              <li>
                <span class="label">职称</span>
                <span class="value">{{ teacherProfile.title }}</span>
              </li>
              <li>
                <span class="label">工作单位</span>
                <span class="value">{{ teacherProfile.workUnit }}</span>
              </li>
              <li>
                <span class="label">政治面貌</span>
                <span class="value">{{ teacherProfile.politicalStatus }}</span>
              </li>
              <li>
                <span class="label">出生年月</span>
                <span class="value">{{ teacherProfile.birthDate }}</span>
              </li>
            </ul>
          </div>
          <div v-else-if="activeSection === 'registered' && !isTeacher" class="info-card theme-registered">
            <h3><i class="fa fa-list-ul"></i> 已投递的岗位</h3>
            <div class="registered-list">
              <div v-for="item in registeredCompetitions" :key="item.id" class="registered-item">
                <div class="registered-left">
                  <span class="status-pill" :class="item.statusClass">{{ item.statusText }}</span>
                </div>
                <div class="registered-name">
                  {{ item.name }}
                  <span v-if="item.teamName" class="work-name">- {{ item.teamName }}</span>
                </div>
                <div class="registered-actions">
                  <a class="link-detail" @click="gotoCompetition(item)">查看详情 <i class="fas fa-angle-right"></i></a>
                  <a class="link-cancel" v-if="item.registerId && item.canCancel" @click="onCancel(item)"><i class="fa fa-times"></i> 取消投递</a>
                </div>
              </div>
              <div v-if="registeredCompetitions.length === 0" class="registered-empty">暂无投递记录</div>
            </div>
          </div>
        </section>
      </div>

      <el-dialog v-model="editDialogVisible" title="完善求职资料" width="880px" :close-on-click-modal="false" align-center class="center-dialog profile-edit-dialog">
        <div class="edit-dialog-intro">
          <div>
            <strong>{{ isTeacher ? '更新企业身份信息' : '把求职资料补齐一点，后面投递会省心很多。' }}</strong>
            <p>{{ isTeacher ? '这些信息会用于岗位管理、筛选协作和账号识别。' : '姓名、联系方式和求职偏好会同步展示在个人中心。' }}</p>
          </div>
          <span>{{ completeness }}% 完整</span>
        </div>
        <div class="dialog-columns">
          <div class="section-card">
            <div class="section-title"><i class="fa fa-user-circle"></i><span>账户信息</span></div>
            <el-form ref="editRef" :model="editForm" :rules="editRules" label-width="90px">
              <el-form-item label="用户名" prop="userName">
                <el-input v-model="editForm.userName" disabled />
              </el-form-item>
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="editForm.realName" maxlength="30" />
              </el-form-item>
              <el-form-item label="性别" prop="sex">
                <el-radio-group v-model="editForm.sex">
                  <el-radio value="0">男</el-radio>
                  <el-radio value="1">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="手机号" prop="phonenumber" required>
                <el-input v-model="editForm.phonenumber" maxlength="11" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email" required>
                <el-input v-model="editForm.email" maxlength="50" />
              </el-form-item>
            </el-form>
          </div>
          <div class="section-card">
            <div class="section-title"><i class="fa fa-id-badge"></i><span>{{ isTeacher ? '企业信息' : '求职资料' }}</span></div>
            <el-form ref="academicRef" :model="editForm" :rules="editRules" label-width="90px">
              <template v-if="isTeacher">
                <el-form-item label="工号" prop="workNo">
                  <el-input v-model="editForm.workNo" disabled />
                </el-form-item>
                <el-form-item label="职位" prop="position">
                  <el-input v-model="editForm.position" maxlength="30" />
                </el-form-item>
                <el-form-item label="职称" prop="title">
                  <el-input v-model="editForm.title" maxlength="30" />
                </el-form-item>
                <el-form-item label="工作单位" prop="workUnit">
                  <el-input v-model="editForm.workUnit" maxlength="100" />
                </el-form-item>
                <el-form-item label="政治面貌" prop="politicalStatus">
                  <el-select v-model="editForm.politicalStatus" placeholder="请选择政治面貌">
                    <el-option value="中共党员">中共党员</el-option>
                    <el-option value="中共预备党员">中共预备党员</el-option>
                    <el-option value="共青团员">共青团员</el-option>
                    <el-option value="群众">群众</el-option>
                    <el-option value="民主党派">民主党派</el-option>
                    <el-option value="其他">其他</el-option>
                  </el-select>
                </el-form-item>
                <el-form-item label="出生年月" prop="birthDate">
                  <el-date-picker v-model="editForm.birthDate" type="month" placeholder="选择出生年月" style="width: 100%;" />
                </el-form-item>
              </template>
              <template v-else>
                <el-form-item label="档案号" prop="studentNo">
                  <el-input v-model="editForm.studentNo" disabled />
                </el-form-item>
                <el-form-item label="求职方向" prop="college" required>
                  <el-input v-model="editForm.college" maxlength="40" placeholder="如：产品运营 / 前端开发 / 数据分析" />
                </el-form-item>
                <el-form-item label="目标岗位" prop="major" required>
                  <el-select
                    v-model="editForm.major"
                    filterable
                    remote
                    reserve-keyword
                    clearable
                    :remote-method="loadTargetJobs"
                    :loading="targetJobLoading"
                    placeholder="输入关键词筛选后端岗位"
                    @focus="loadTargetJobs(editForm.major)"
                    @visible-change="visible => visible && loadTargetJobs(editForm.major)"
                  >
                    <el-option
                      v-for="job in targetJobOptions"
                      :key="job.key"
                      :label="job.label"
                      :value="job.value"
                    >
                      <div class="job-option">
                        <span class="job-option-name">{{ job.label }}</span>
                        <span v-if="job.meta" class="job-option-meta">{{ job.meta }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>
                <el-form-item label="当前状态" prop="className" required>
                  <el-select v-model="editForm.className" placeholder="选择当前求职状态">
                    <el-option value="在职看机会">在职看机会</el-option>
                    <el-option value="离职求职">离职求职</el-option>
                    <el-option value="应届求职">应届求职</el-option>
                    <el-option value="自由职业">自由职业</el-option>
                  </el-select>
                </el-form-item>
              </template>
            </el-form>
          </div>
        </div>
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

<script setup name="StudentProfile">
import CandidateNavbar from "@/components/CandidateNavbar.vue"
import userAvatar from "@/views/system/user/profile/userAvatar.vue"
import { getUserProfile, updateUserProfile, updateUserPwd } from "@/api/system/user"
import { getRecentRegistrations, getTeamInvitations, approveTeamInvitation, rejectTeamInvitation } from "@/api/jobs"
import { listApprovedJobs } from "@/api/candidate/jobs"
import { listCandidateResumes } from "@/api/candidate/resume"
import { listBackendResumeDeliveries, listLocalResumeDeliveries } from "@/api/shared/delivery"
import { getTeacherByPhone, updateTeacherInfo } from "@/api/enterprise"
import { getColleges, getMajorsByCollege } from "@/api/college-major"
import { formatDate as formatDateText } from "@/utils/index"
import { ElMessageBox, ElMessage } from "element-plus"
import useUserStore from "@/store/modules/user"
import { watch } from 'vue'
const router = useRouter()
const route = useRoute()

const activeSection = ref(route.query.tab || 'role')
const state = reactive({
  user: {},
  roleGroup: {},
  postGroup: {}
})
const userStore = useUserStore()
const isTeacher = computed(() => {
  const roles = userStore.roles || []
  return roles.includes('teacher') || route.path.startsWith('/enterprise')
})
const sideNav = computed(() => {
  if (isTeacher.value) {
    return [
      { key: 'role', label: '角色信息', icon: 'fa fa-shield-alt' },
      { key: 'account', label: '账户信息', icon: 'fa fa-id-card' },
      { key: 'teacher', label: '企业信息', icon: 'fa fa-briefcase' }
    ]
  }
  const base = [
    { key: 'role', label: '角色信息', icon: 'fa fa-shield-alt' },
    { key: 'account', label: '账户信息', icon: 'fa fa-id-card' },
    { key: 'academic', label: '求职信息', icon: 'fa fa-id-badge' }
  ]
  return [
    ...base,
    { key: 'registered', label: '已投递的岗位', icon: 'fa fa-list-ul' }
  ]
})
const profileCenterPath = computed(() => isTeacher.value ? '/enterprise/profile' : '/candidate-center/profile')
const homeLink = computed(() => {
  const roles = userStore.roles || []
  if (roles.includes('sys_admin') || roles.includes('admin') || roles.includes('sys admin')) {
    return '/sys-admin/dashboard'
  }
  return '/candidate'
})
const intelligentFeatures = ref([
  { name: '投递管理智能助手', icon: 'fas fa-robot' },
  { name: '岗位日程智能提醒', icon: 'fas fa-bell' },
  { name: '求职资料智能审查', icon: 'fas fa-search' },
  { name: '候选人匹配智能推荐', icon: 'fas fa-users' }
])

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

const candidateIdentity = computed(() => '求职者')
const candidateDirection = computed(() => {
  const u = state.user || {}
  return candidateLocalProfile.value.direction || u.targetPosition || u.targetJob || u.positionIntent || u.jobIntent || u.majorName || u.major || '待完善'
})
const candidateNextHint = computed(() => {
  if (completeness.value >= 80) {
    return {
      title: '资料已经够用了',
      desc: '可以去岗位列表里挑几个目标，看看匹配度。'
    }
  }
  if (!candidateLocalProfile.value.targetJob) {
    return {
      title: '先定一个目标岗位',
      desc: '目标越具体，后面的匹配和画像越准。'
    }
  }
  return {
    title: '再补一点联系方式',
    desc: '信息完整后，投递时不用来回找资料。'
  }
})
const candidatePhone = computed(() => {
  const value = (state.user && state.user.phonenumber) || ''
  return value ? value.replace(/(\d{3})\d{4}(\d+)/, '$1****$2') : '待完善'
})
const candidateAccount = computed(() => {
  const u = state.user || {}
  const value = String(u.userName || u.studentNo || u.studentId || u.sno || '')
  if (!value) return '待完善'
  if (value.length <= 2) return `${value[0] || ''}*`
  return `${value.slice(0, 2)}${'*'.repeat(Math.min(4, Math.max(2, value.length - 3)))}${value.slice(-1)}`
})
const candidateEmail = computed(() => {
  const value = String((state.user && state.user.email) || '')
  if (!value || !value.includes('@')) return value || '待完善'
  const [name, domain] = value.split('@')
  const visible = name.slice(0, Math.min(2, name.length))
  return `${visible}${'*'.repeat(Math.max(3, Math.min(6, name.length - visible.length)))}@${domain}`
})
const candidateLocalProfile = ref({
  direction: '',
  targetJob: '',
  status: ''
})
const candidateProfileStorageKey = computed(() => {
  const u = state.user || {}
  const id = u.userId || u.userName || u.studentNo || 'guest'
  return `candidate-profile-draft:${id}`
})

function loadCandidateLocalProfile() {
  if (isTeacher.value) return
  try {
    const raw = localStorage.getItem(candidateProfileStorageKey.value)
    candidateLocalProfile.value = raw ? { ...candidateLocalProfile.value, ...JSON.parse(raw) } : {
      direction: '',
      targetJob: '',
      status: ''
    }
  } catch (error) {
    candidateLocalProfile.value = { direction: '', targetJob: '', status: '' }
  }
}

function saveCandidateLocalProfile(data) {
  if (isTeacher.value) return
  candidateLocalProfile.value = {
    direction: data.direction || '',
    targetJob: data.targetJob || '',
    status: data.status || ''
  }
  localStorage.setItem(candidateProfileStorageKey.value, JSON.stringify(candidateLocalProfile.value))
}

const registeredCount = ref(0)
const invitations = ref([])
const thirdSummaryLabel = computed(() => isTeacher.value ? '账号角色' : '已投递数量')
const thirdSummaryValue = computed(() => isTeacher.value ? (state.roleGroup || '-') : registeredCount.value)
const unreadCount = computed(() => {
  return invitations.value.filter(it => !it.read && (it.status === 'pending' || it.status === 'PENDING')).length
})
const teacherInfo = ref({})

const teacherProfile = computed(() => {
  const u = state.user || {}
  const t = teacherInfo.value || {}
  return {
    name: t.teacherName || u.nickName || u.studentName || '未填写',
    workNo: t.userName || u.userName || '未填写',
    politicalStatus: t.politicalStatus || u.politicalStatus || '未填写',
    birthDate: t.birthDate || u.birthDate || '未填写',
    position: t.position || u.position || state.postGroup || '未填写',
    title: t.title || u.title || u.remark || '未填写',
    department: (u.dept && u.dept.deptName) || u.collegeName || '未填写',
    workUnit: t.workUnit || u.workUnit || ((u.dept && u.dept.deptName) || u.collegeName || '未填写')
  }
})
const completeness = computed(() => {
  const u = state.user || {}
  if (isTeacher.value) {
    const items = [
      u.nickName,
      u.position || state.postGroup,
      u.title || u.remark,
      u.workUnit || (u.dept && u.dept.deptName),
      u.email,
      u.phonenumber
    ]
    const total = items.length
    const filled = items.filter(v => v !== undefined && v !== null && String(v).trim() !== '').length
    return Math.max(0, Math.min(100, Math.round((filled / total) * 100)))
  }
  const local = candidateLocalProfile.value || {}
  const items = [
    u.studentName,
    u.studentNo,
    local.direction || u.collegeName || (u.dept && u.dept.deptName),
    local.targetJob || u.majorName,
    local.status || u.className,
    u.email,
    u.phonenumber
  ]
  const total = items.length
  const filled = items.filter(v => v !== undefined && v !== null && String(v).trim() !== '').length
  return Math.max(0, Math.min(100, Math.round((filled / total) * 100)))
})

async function getUser() {
  const response = await getUserProfile()
  state.user = response.data
  state.roleGroup = response.roleGroup
  state.postGroup = response.postGroup
  loadCandidateLocalProfile()
  
  // 如果是企业，从 tb_teacher_team 表获取企业信息
  if (isTeacher.value && state.user.phonenumber) {
    try {
      const teacherRes = await getTeacherByPhone(state.user.phonenumber)
      if (teacherRes && teacherRes.data) {
        teacherInfo.value = teacherRes.data
      }
    } catch (error) {
      console.error('获取企业信息失败:', error)
    }
  }
  
  return response
}

onMounted(() => {
  getUser()
  loadCollegeMajorData()
  if (!isTeacher.value) {
    loadRegistered()
  }
  
  if (!sideNav.value.some(item => item.key === activeSection.value)) {
    activeSection.value = 'role'
  }
  if (!isTeacher.value && activeSection.value === 'registered') {
    loadRegistered()
  }
})
watch(() => route.query.tab, (newTab) => {
  if (newTab && sideNav.value.some(item => item.key === newTab)) {
    activeSection.value = newTab
  }
})

watch(activeSection, (val) => {
  if (!isTeacher.value && val === 'registered') {
    loadRegistered()
  }
})

function handleCommand(command) {
  if (command === "logout") {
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

const student = computed(() => {
  const defaultText = '待完善'
  const local = candidateLocalProfile.value || {}
  const name = (state.user && (state.user.studentName || state.user.nickName)) || defaultText
  const studentNo = (state.user && (state.user.studentNo || state.user.studentId || state.user.sno || state.user.userName)) || defaultText
  const college = local.direction || (state.user && (state.user.collegeName || (state.user.dept && state.user.dept.deptName))) || defaultText
  const major = local.targetJob || (state.user && (state.user.majorName || state.user.major)) || defaultText
  const clazz = local.status || (state.user && (state.user.className || state.user.classNo || state.user.clazz)) || defaultText
  return { name, studentNo, college, major, clazz }
})

const editRef = ref()
const academicRef = ref()
const pwdRef = ref()
const saving = ref(false)

const editDialogVisible = ref(false)
const editForm = reactive({
  userName: '',
  workNo: '',
  realName: '',
  position: '',
  title: '',
  workUnit: '',
  politicalStatus: '',
  birthDate: '',
  studentNo: '',
  college: '',
  major: '',
  className: '',
  sex: '0',
  phonenumber: '',
  email: ''
})
import { ref } from 'vue'

const collegeMajorMap = ref({
  '粮油食品学院': ['粮食工程', '食品科学与工程', '食品质量与安全'],
  '计算机学院': ['计算机科学与技术', '软件工程', '网络工程', '数据科学与大数据技术'],
  '电子信息学院': ['电子信息工程', '通信工程', '微电子科学与工程', '集成电路设计与集成系统'],
  '数学学院': ['数学与应用数学', '信息与计算科学', '统计学', '应用统计学'],
  '人工智能学院': ['人工智能', '智能科学与技术', '机器人工程', '模式识别与智能系统']
})
const colleges = computed(() => Object.keys(collegeMajorMap.value))

async function loadCollegeMajorData() {
  // 当前部署未提供 system/college-major 接口，直接使用页面内置选项。
  // 这样进入个人中心不会请求不存在的资源并弹出 404 提示。
  return collegeMajorMap.value
}
const profileMajorOptions = computed(() => collegeMajorMap.value[editForm.college] || [])
const targetJobOptions = ref([])
const targetJobLoading = ref(false)
const allTargetJobOptions = ref([])
let targetJobsLoaded = false

function normalizeTargetJob(item, index) {
  const name = item.title || item.positionName || item.jobName || item.competitionName || item.name || ''
  const company = item.company || item.companyName || item.enterpriseName || item.organizer || item.workUnit || ''
  const city = item.city || item.workCity || item.location || ''
  const meta = [company, city].filter(Boolean).join(' · ')
  const id = item.id || item.positionId || item.jobId || item.competitionId || `${name}-${index}`
  return {
    key: id,
    label: name || '未命名岗位',
    value: name || '',
    meta,
    keywords: [name, company, city, item.tags, item.introduction].filter(Boolean).join(' ').toLowerCase()
  }
}

async function loadTargetJobs(keyword = '') {
  targetJobLoading.value = true
  try {
    if (!targetJobsLoaded) {
      const response = await listApprovedJobs()
      const rawList = response?.rows || response?.data?.rows || response?.data || []
      const list = Array.isArray(rawList) ? rawList : []
      allTargetJobOptions.value = list
        .map(normalizeTargetJob)
        .filter(job => job.value)
        .filter((job, index, arr) => arr.findIndex(it => it.value === job.value) === index)
      targetJobsLoaded = true
    }
    const text = String(keyword || '').trim().toLowerCase()
    targetJobOptions.value = (text
      ? allTargetJobOptions.value.filter(job => job.keywords.includes(text))
      : allTargetJobOptions.value
    ).slice(0, 50)
  } catch (error) {
    targetJobOptions.value = []
  } finally {
    targetJobLoading.value = false
  }
}
const editRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }],
  title: [{ required: true, message: '请输入职称', trigger: 'blur' }],
  workUnit: [{ required: true, message: '请输入工作单位', trigger: 'blur' }],
  college: [{ required: true, message: '请输入求职方向', trigger: 'blur' }],
  major: [{ required: true, message: '请输入目标岗位', trigger: 'blur' }],
  className: [{ required: true, message: '请选择当前状态', trigger: 'change' }],
  phonenumber: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ]
}

const registeredCompetitions = ref([])
function deriveLevel(name) {
  const text = name || ''
  if (text.includes('国') || text.includes('国家')) return { code: 'national', label: '国赛' }
  if (text.includes('省') || text.includes('市')) return { code: 'provincial', label: '区域筛选' }
  if (text.includes('校')) return { code: 'school', label: '校赛' }
  return { code: '', label: '岗位' }
}
function getStatusInfo(item) {
  const explicitText = (item.reviewStatusText || item.statusText || '').toString().trim()
  if (explicitText === '已筛选') return { text: '已筛选', cls: 'status-approved' }
  if (explicitText === '筛选中') return { text: '筛选中', cls: 'status-reviewing' }
  if (explicitText === '待审核') return { text: '待审核', cls: 'status-pending' }
  const raw = (item.reviewStatusCode ?? item.reviewStatus ?? item.status ?? '').toString().toLowerCase()
  if (raw === 'reviewed' || raw === 'approved' || raw === 'pass') return { text: '已筛选', cls: 'status-approved' }
  if (raw === 'in_review' || raw === 'screening') return { text: '筛选中', cls: 'status-reviewing' }
  if (raw === 'interview') return { text: '面试中', cls: 'status-reviewing' }
  if (raw === 'candidate') return { text: '候选中', cls: 'status-approved' }
  if (raw === 'offered') return { text: '已录用', cls: 'status-approved' }
  if (raw === 'rejected') return { text: '未通过', cls: 'status-rejected' }
  return { text: '已投递', cls: 'status-pending' }
}
async function loadRegistered() {
  const jobsById = new Map()
  try {
    const jobResponse = await listApprovedJobs()
    const jobs = Array.isArray(jobResponse?.rows) ? jobResponse.rows : []
    jobs.forEach((job) => {
      const id = Number(job.id)
      const keys = [job.id, job.sourceId]
      if (Number.isFinite(id) && id >= 1000000000) keys.push(id - 1000000000)
      keys.filter((key) => key !== null && key !== undefined && key !== '').forEach((key) => {
        jobsById.set(String(key), { id: job.id, title: job.title || job.name || '未命名岗位' })
      })
    })
  } catch {
    // 岗位列表读取失败时，继续使用投递记录自身保存的岗位名称。
  }
  const resolveJob = (jobId, savedName) => {
    const matched = jobsById.get(String(jobId))
    const explicitName = String(savedName || '').trim()
    const isGenericName = !explicitName || ['未知岗位', '未命名岗位', '历史投递岗位'].includes(explicitName)
    return {
      id: matched?.id || (Number(jobId) < 1000000000 ? Number(jobId) + 1000000000 : jobId),
      title: (!isGenericName && explicitName) || matched?.title || explicitName || '历史投递岗位',
    }
  }
  const resumeNames = new Map()
  try {
    const resumeResponse = await listCandidateResumes()
    const resumes = Array.isArray(resumeResponse?.data) ? resumeResponse.data : []
    resumes.forEach((resume) => {
      const explicitName = String(resume.resumeName || resume.originalFileName || '').trim()
      let target = ''
      try {
        const parsed = JSON.parse(resume.targetPositions || '[]')
        target = Array.isArray(parsed) ? String(parsed[0]?.name || parsed[0] || '').trim() : ''
      } catch {
        target = String(resume.targetPositions || '').split(/[,，、|]/)[0].trim()
      }
      const generatedName = [resume.realName, target].filter(Boolean).join(' · ')
      resumeNames.set(String(resume.id), explicitName || `${generatedName || '我的'}简历`)
    })
  } catch {
    // 简历列表读取失败时，继续使用投递记录自身保存的名称。
  }
  const resolveResumeName = (resumeId, savedName) => {
    const explicitName = String(savedName || '').trim()
    const isGenericName = !explicitName || /^历史投递简历(?:\s*#\d+)?$/.test(explicitName)
    return (!isGenericName && explicitName) || resumeNames.get(String(resumeId)) || explicitName || '历史投递简历'
  }
  const normalizeBackendDelivery = (item) => {
    const st = getStatusInfo({ status: item.stage })
    const job = resolveJob(item.applyJobId, item.applyJob)
    return {
      id: item.id,
      competitionId: job.id,
      name: job.title,
      resumeId: item.resumeId,
      resumeName: resolveResumeName(item.resumeId, item.resumeName),
      submittedAt: item.submittedAt || '',
      statusText: st.text,
      statusClass: st.cls,
    }
  }
  const normalizeLocalDelivery = (item) => {
    const candidate = item.candidate || {}
    const job = item.jobSnapshot || {}
    const resume = item.resumeSnapshot || {}
    const st = getStatusInfo({ status: candidate.stage })
    const resolvedJob = resolveJob(candidate.applyJobId || job.id, candidate.applyJob || job.title)
    return {
      id: item.id,
      competitionId: resolvedJob.id,
      name: resolvedJob.title,
      resumeId: candidate.resumeId || resume.id,
      resumeName: resolveResumeName(candidate.resumeId || resume.id, resume.resumeName || resume.originalFileName),
      submittedAt: item.submittedAt || candidate.submittedAt || '',
      statusText: st.text,
      statusClass: st.cls,
    }
  }
  try {
    const response = await listBackendResumeDeliveries()
    const list = Array.isArray(response?.data) ? response.data : []
    registeredCount.value = list.length
    registeredCompetitions.value = list.map(normalizeBackendDelivery)
  } catch {
    const cached = listLocalResumeDeliveries()
    registeredCount.value = cached.length
    registeredCompetitions.value = cached.map(normalizeLocalDelivery)
  }
}
function gotoCompetition(item) {
  const id = item.competitionId
  if (!id) return
  router.push({
    path: '/jobs',
    query: { jobId: id, from: 'profile-delivery' }
  })
}
async function onCancel(item) {
  if (!item.registerId) return
  try {
    await ElMessageBox.confirm('确认取消该岗位的投递？', '提示', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    const { cancelRegistration } = await import('@/api/jobs')
    await cancelRegistration(item.registerId)
    ElMessage.success('已取消投递')
    loadRegistered()
  } catch (e) {
    const msg = (e && e.msg) || (e && e.message) || (e && e.response && e.response.data && e.response.data.msg) || '取消失败'
    ElMessage.error(msg)
  }
}

function normalizeInvitation(it) {
  return {
    id: it.id || `${it.teamId}-${it.studentNo || it.userId || ''}-${it.type || ''}`,
    teamId: it.teamId,
    teamName: it.teamName || it.name || '未知候选人',
    competitionId: it.competitionId || it.cid || '',
    competitionName: it.competitionName || '',
    type: it.type || (it.apply ? 'apply' : 'invite'),
    memberName: it.memberName || it.inviterName || it.applicantName || '未知成员',
    memberStudentNo: it.memberStudentNo || it.studentNo || '',
    applicantName: it.applicantName || '',
    inviterName: it.inviterName || '',
    status: it.status || 'pending',
    read: it.read || false,
    createdAt: it.createdAt || it.createTime || ''
  }
}

function loadInvitations() {
  getTeamInvitations().then(res => {
    const list = Array.isArray(res.data) ? res.data : []
    invitations.value = list
      .map(normalizeInvitation)
      .sort((a, b) => {
        const order = { pending: 0, approved: 1, rejected: 1 }
        const oa = order[a.status] ?? 2
        const ob = order[b.status] ?? 2
        if (oa !== ob) return oa - ob
        return String(b.createdAt || '').localeCompare(String(a.createdAt || ''))
      })
  }).catch(() => {
    invitations.value = []
  })
}

async function approveInvitation(teamId, studentNo) {
  const uid = (state.user && state.user.userId) || (userStore && userStore.userId)
  try {
    await approveTeamInvitation(teamId, studentNo, uid)
    ElMessage.success('已同意')
    loadInvitations()
  } catch (e) {
    const msg = (e && e.msg) || (e && e.message) || (e && e.response && e.response.data && e.response.data.msg) || '操作失败'
    ElMessage.error(msg)
  }
}

async function rejectInvitation(teamId, studentNo) {
  const uid = (state.user && state.user.userId) || (userStore && userStore.userId)
  try {
    await rejectTeamInvitation(teamId, studentNo, uid)
    ElMessage.success('已拒绝')
    loadInvitations()
  } catch (e) {
    const msg = (e && e.msg) || (e && e.message) || (e && e.response && e.response.data && e.response.data.msg) || '操作失败'
    ElMessage.error(msg)
  }
}

function openEdit() {
  editForm.userName = state.user.userName || ''
  
  // 如果是企业，优先从 tb_teacher_team 表获取信息
  if (isTeacher.value) {
    const t = teacherInfo.value || {}
    editForm.workNo = t.userName || state.user.userName || '' // 工号与用户名一致
    editForm.realName = t.teacherName || state.user.nickName || ''
    editForm.position = t.position || state.user.position || state.postGroup || ''
    editForm.title = t.title || state.user.title || state.user.remark || ''
    editForm.workUnit = t.workUnit || state.user.workUnit || (state.user.dept && state.user.dept.deptName) || state.user.collegeName || ''
    editForm.politicalStatus = t.politicalStatus || state.user.politicalStatus || ''
    editForm.birthDate = t.birthDate || state.user.birthDate || ''
    editForm.sex = t.sex || String(state.user.sex ?? '0')
    editForm.phonenumber = t.phone || state.user.phonenumber || ''
    editForm.email = t.email || state.user.email || ''
  } else {
    loadCandidateLocalProfile()
    const local = candidateLocalProfile.value || {}
    editForm.realName = state.user.studentName || ''
    editForm.studentNo = state.user.studentNo || state.user.studentId || state.user.sno || state.user.userName || ''
    editForm.college = local.direction || state.user.collegeName || (state.user.dept && state.user.dept.deptName) || ''
    editForm.major = local.targetJob || state.user.majorName || state.user.major || ''
    editForm.className = local.status || state.user.className || state.user.classNo || state.user.clazz || ''
    editForm.sex = String(state.user.sex ?? '0')
    editForm.phonenumber = state.user.phonenumber || ''
    editForm.email = state.user.email || ''
    loadTargetJobs(editForm.major)
  }
  
  editDialogVisible.value = true
}

function onProfileCollegeChange() {
  editForm.major = ''
}

async function submitEdit() {
  if (!editRef?.value || (!isTeacher.value && !academicRef?.value)) {
    ElMessage.error('表单未渲染完成，请稍后重试')
    return
  }
  const v1 = await editRef.value.validate()
  const v2 = isTeacher.value ? true : await academicRef.value.validate()
  if (!v1 || !v2) {
    ElMessage.error('请完善必填信息')
    return
  }
  const payload = isTeacher.value
    ? {
        nickName: editForm.realName,
        position: editForm.position,
        title: editForm.title,
        workUnit: editForm.workUnit,
        phonenumber: editForm.phonenumber,
        email: editForm.email,
        sex: editForm.sex,
        politicalStatus: editForm.politicalStatus,
        birthDate: editForm.birthDate
      }
    : {
        phonenumber: editForm.phonenumber,
        email: editForm.email,
        sex: editForm.sex,
        studentName: editForm.realName,
        studentNo: editForm.studentNo
      }
  saving.value = true
  try {
    await updateUserProfile(payload)
    
    // 如果是企业，同步更新 tb_teacher_team 表
    if (isTeacher.value) {
      const teacherTeamPayload = {
        phone: editForm.phonenumber,
        userName: editForm.userName, // 用户名（工号）
        teacherName: editForm.realName,
        sex: editForm.sex,
        email: editForm.email,
        workUnit: editForm.workUnit,
        title: editForm.title,
        position: editForm.position,
        politicalStatus: editForm.politicalStatus,
        birthDate: editForm.birthDate,
        id: teacherInfo.value.id
      }
      try {
        await updateTeacherInfo(teacherTeamPayload)
      } catch (teacherErr) {
        console.error('同步更新企业候选人群信息失败:', teacherErr)
      }
    }
    
    state.user.phonenumber = payload.phonenumber
    state.user.email = payload.email
    state.user.sex = payload.sex
    if (isTeacher.value) {
      state.user.nickName = editForm.realName
      state.user.position = editForm.position
      state.user.title = editForm.title
      state.user.workUnit = editForm.workUnit
      state.user.politicalStatus = editForm.politicalStatus
      state.user.birthDate = editForm.birthDate
    } else {
      state.user.studentName = editForm.realName
      state.user.studentNo = editForm.studentNo
      state.user.collegeName = editForm.college
      state.user.majorName = editForm.major
      state.user.className = editForm.className
      saveCandidateLocalProfile({
        direction: editForm.college,
        targetJob: editForm.major,
        status: editForm.className
      })
    }
    await getUser()
    userStore.nickName = state.user.nickName || state.user.studentName || userStore.nickName
    userStore.name = state.user.userName || userStore.name
    ElMessage.success('修改成功')
    editDialogVisible.value = false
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
    { pattern: /^[^<>"'|\\\\]+$/, message: '不能包含非法字符：< > \" \' \\\\ |', trigger: 'blur' }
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
      ElMessage.success('修改成功，请重新登录')
      pwdDialogVisible.value = false
      userStore.logOut().then(() => {
        router.push('/login')
      })
    }).catch((e) => {
      const msg = (e && e.msg) || (e && e.message) || (e && e.response && e.response.data && e.response.data.msg) || '修改失败'
      ElMessage.error(msg)
    })
  })
}

async function copyText(value, label = '') {
  if (!value || value === '未填写') return
  try {
    await navigator.clipboard.writeText(String(value))
    ElMessage.success(`${label}${value} 已复制`)
  } catch (e) {
    ElMessage.error('复制失败')
  }
}
</script>

<style scoped>
.student-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f9fafb;
}
.header-nav {
  background: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}
.nav-container {
  max-width: 1280px;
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
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
}
.nav-item:hover,
.nav-item.active { color: white; }
.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}
.avatar-container {
  display: flex;
  align-items: center;
}
.avatar-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.user-avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid #ffffff;
  box-shadow: 0 0 0 2px rgba(255,255,255,0.3);
}
.dropdown { position: relative; }
.dropdown::after {
  content: '';
  position: absolute;
  top: 100%;
  left: 0;
  width: 100%;
  height: 20px;
  background: transparent;
}
.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  margin-top: 8px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 12px;
  min-width: 200px;
  display: none;
  z-index: 1000;
}
.dropdown:hover .dropdown-menu { display: block; }
.dropdown-header {
  color: #6366f1;
  font-weight: 600;
  font-size: 13px;
  margin-bottom: 8px;
  padding: 4px 8px;
}
.dropdown-menu a {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  color: #4b5563;
  text-decoration: none;
  border-radius: 4px;
  font-size: 13px;
  transition: all 0.2s;
}
.dropdown-menu a:hover,
.dropdown-menu a.active {
  background: #f3f4f6;
  color: #6366f1;
}
 

.main-content {
  width: 100%;
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}
.profile-header {
  display: flex;
  gap: 24px;
  background: #ffffff;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 10px 28px rgba(99, 102, 241, 0.10);
}
.summary-cards {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}
.summary-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 6px 18px rgba(99, 102, 241, 0.10);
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
.summary-icon.last { background: linear-gradient(135deg, #7c3aed, #4f46e5); }
.summary-icon.secure { background: linear-gradient(135deg, #10b981, #22c55e); }
.summary-icon.list { background: linear-gradient(135deg, #06b6d4, #3b82f6); }
.summary-info { display: flex; flex-direction: column; gap: 4px; }
.summary-label { color: #6b7280; font-size: 13px; }
.summary-value { color: #111827; font-size: 16px; font-weight: 600; }
.avatar-wrap {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #8b5cf6;
  box-shadow: 0 0 0 6px #eef2ff, 0 12px 28px rgba(99, 102, 241, 0.20);
  display: flex;
  align-items: center;
  justify-content: center;
}
.profile-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.name {
  font-size: 24px;
  color: #111827;
  letter-spacing: 0.3px;
  font-weight: 700;
}
.tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}
.tag {
  background: #eef2ff;
  color: #4f46e5;
  border: 1px solid #e0e7ff;
  padding: 8px 12px;
  border-radius: 16px;
  font-size: 13px;
  display: inline-flex;
  gap: 6px;
  align-items: center;
  font-weight: 600;
}
.meta {
  color: #6b7280;
  display: flex;
  gap: 16px;
  font-size: 13px;
}
.actions {
  margin-top: 8px;
  display: flex;
  gap: 10px;
}
.btn {
  background: #ffffff;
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
  background: #7c3aed;
  color: white;
  border: none;
  box-shadow: 0 8px 16px rgba(124, 58, 237, 0.25);
}
.btn.primary:hover { background: #6d28d9; }
.profile-completeness {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.complete-label {
  color: #4f46e5;
  font-weight: 600;
  font-size: 13px;
}
.complete-bar {
  flex: 1;
  height: 10px;
  background: #f3f4f6;
  border-radius: 999px;
  box-shadow: inset 0 0 0 1px #e5e7eb;
}
.complete-fill {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(135deg, #8b5cf6, #6366f1);
}
.complete-percent {
  color: #111827;
  font-weight: 700;
  font-size: 13px;
}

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
  box-shadow: 0 6px 18px rgba(99, 102, 241, 0.10);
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
  position: relative;
  background: #ffffff;
}
.side-nav-item:hover { background: #eef2ff; }
.side-nav-item.active {
  background: linear-gradient(135deg, #8b5cf6 0%, #6366f1 100%);
  color: #ffffff;
  box-shadow: 0 6px 18px rgba(99, 102, 241, 0.18);
}
.side-nav-item.active i { color: #ffffff; }
.side-arrow { margin-left: auto; }
.info-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px 24px;
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.08);
  border: 1px solid #e5e7eb;
  font-family: inherit;
}
.right-content {
  background: transparent;
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.info-card h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  color: #4338ca;
  font-weight: 700;
  margin-bottom: 12px;
  letter-spacing: 0.2px;
}
.info-card h3 i {
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: #eef2ff;
  border: 1px solid #e0e7ff;
  color: #4f46e5;
}
.info-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
}
.info-list li {
  display: flex;
  justify-content: space-between;
  color: #374151;
  font-size: 14px;
  padding: 8px 0;
  border-top: 1px dashed #eef2ff;
  line-height: 1.6;
}
.info-list .label { color: #6b7280; letter-spacing: 0.3px; }
.info-list .value {
  color: #111827;
  font-weight: 400;
  letter-spacing: 0.1px;
}
.role-group, .post-group {
  background: #f5f3ff;
  color: #6d28d9;
  border: 1px solid #ede9fe;
  border-radius: 12px;
  padding: 12px 14px;
  font-size: 14px;
}
.theme-role { border-color: #c7d2fe; box-shadow: 0 8px 24px rgba(79, 70, 229, 0.08); }
.theme-role h3 i { background: #eef2ff; border-color: #dbeafe; color: #4f46e5; }
.theme-account { border-color: #c7d2fe; box-shadow: 0 8px 24px rgba(79, 70, 229, 0.08); }
.theme-account h3 i { background: #eef2ff; border-color: #dbeafe; color: #4f46e5; }
.theme-academic { border-color: #c7d2fe; box-shadow: 0 8px 24px rgba(79, 70, 229, 0.08); }
.theme-academic h3 i { background: #eef2ff; border-color: #dbeafe; color: #4f46e5; }
.theme-registered { border-color: #c7d2fe; box-shadow: 0 8px 24px rgba(79, 70, 229, 0.08); }
.theme-registered h3 i { background: #eef2ff; border-color: #dbeafe; color: #4f46e5; }
.card-block { display: none; }
.dialog-columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.section-card {
  background: #f8fcfd;
  border: 1px solid #dcebee;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(28, 79, 93, 0.06);
  padding: 18px 18px 8px;
}
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
  color: #173f50;
  font-size: 16px;
  font-weight: 800;
}
.section-title i {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  color: #0e8297;
  background: #e5f5f7;
  border-radius: 10px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
:deep(.center-dialog) {
  margin: 0 !important;
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}
.edit-dialog-intro {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 16px 18px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #eef9fa, #fff);
  border: 1px solid #d7eaee;
  border-radius: 16px;
}
.edit-dialog-intro strong {
  color: #173f50;
  font-size: 16px;
}
.edit-dialog-intro p {
  margin: 6px 0 0;
  color: #6d838c;
  font-size: 13px;
}
.edit-dialog-intro > span {
  flex: 0 0 auto;
  padding: 8px 11px;
  color: #0e8297;
  background: #e4f6f8;
  border: 1px solid #c3e4e9;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 800;
}
:deep(.profile-edit-dialog .el-dialog) {
  overflow: hidden;
  border-radius: 20px;
}
:deep(.profile-edit-dialog .el-dialog__header) {
  padding: 24px 24px 14px;
}
:deep(.profile-edit-dialog .el-dialog__title) {
  color: #173f50;
  font-size: 24px;
  font-weight: 800;
}
:deep(.profile-edit-dialog .el-dialog__body) {
  padding: 0 24px 18px;
}
:deep(.profile-edit-dialog .el-dialog__footer) {
  padding: 16px 24px 22px;
  background: #f8fcfd;
  border-top: 1px solid #e1edf0;
}
:deep(.profile-edit-dialog .el-form-item) {
  margin-bottom: 22px;
}
:deep(.profile-edit-dialog .el-form-item__label) {
  color: #315461;
  font-weight: 800;
}
:deep(.profile-edit-dialog .el-input__wrapper),
:deep(.profile-edit-dialog .el-select__wrapper) {
  min-height: 44px;
  border-radius: 10px;
  box-shadow: 0 0 0 1px #cfe2e6 inset;
}
:deep(.profile-edit-dialog .el-input__wrapper.is-focus),
:deep(.profile-edit-dialog .el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px #0e8297 inset, 0 0 0 3px rgba(14, 130, 151, .12);
}
:deep(.profile-edit-dialog .el-radio__input.is-checked .el-radio__inner) {
  background: #0e8297;
  border-color: #0e8297;
}
:deep(.profile-edit-dialog .el-radio__input.is-checked + .el-radio__label) {
  color: #0e8297;
}
:deep(.profile-edit-dialog .el-button--primary) {
  background: #0e8297;
  border-color: #0e8297;
  border-radius: 10px;
  font-weight: 800;
}
:deep(.profile-edit-dialog .el-button:not(.el-button--primary)) {
  border-radius: 10px;
  font-weight: 800;
}
.job-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  width: 100%;
}
.job-option-name {
  color: #173f50;
  font-weight: 700;
}
.job-option-meta {
  color: #8aa0aa;
  font-size: 12px;
}

.registered-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.registered-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f3f4f6;
}
.status-pill {
  border-radius: 20px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
}
.status-approved { background: #dcfce7; color: #16a34a; }
.status-reviewing { background: #dbeafe; color: #2563eb; }
.status-pending { background: #fef9c3; color: #ca8a04; }
.status-rejected { background: #fee2e2; color: #dc2626; }
.registered-name {
  flex: 1;
  margin: 0 12px;
  color: #374151;
  font-size: 14px;
}
.registered-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.registered-actions .link-detail {
  color: #6366f1;
  text-decoration: none;
  font-size: 13px;
}
.registered-actions .link-cancel {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  text-decoration: none;
  border: 1px solid #fecaca;
  background: #fee2e2;
  color: #dc2626;
  box-shadow: 0 2px 8px rgba(220, 38, 38, 0.12);
  transition: all 0.2s;
}
.registered-actions .link-cancel:hover {
  background: #fca5a5;
  border-color: #fca5a5;
  color: #ffffff;
  box-shadow: 0 6px 14px rgba(220, 38, 38, 0.26);
  transform: translateY(-1px);
}
.registered-actions .link-cancel i {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #ffffff;
  color: #dc2626;
}
.registered-empty {
  color: #9ca3af;
  font-size: 13px;
}

.badge {
  margin-left: auto;
  background: #ef4444;
  color: #ffffff;
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}
.red-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ef4444;
  position: absolute;
  right: 56px;
  top: 50%;
  transform: translateY(-50%);
  box-shadow: 0 0 0 2px #ffffff;
}
.count-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #ef4444;
  color: #ffffff;
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}
.invitation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.invitation-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border-radius: 12px;
  background: #f3f4f6;
}
.invitation-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.team-name {
  color: #111827;
  font-size: 15px;
  font-weight: 600;
}
.invitation-meta {
  display: flex;
  gap: 10px;
  align-items: center;
  color: #6b7280;
  font-size: 13px;
}
.meta-pill {
  background: #eef2ff;
  color: #4f46e5;
  border: 1px solid #e0e7ff;
  border-radius: 999px;
  padding: 4px 8px;
  font-weight: 600;
}
.invitation-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
.invitation-empty {
  color: #9ca3af;
  font-size: 13px;
}

.student-page {
  background:
    radial-gradient(circle at 12% 8%, rgba(14, 130, 151, .12), transparent 28%),
    linear-gradient(180deg, #eef7f8 0%, #f6fafb 38%, #f3f7f8 100%);
}
.main-content {
  max-width: 1320px;
  padding: 28px 24px 54px;
}
.profile-header {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 320px;
  align-items: stretch;
  gap: 16px;
  padding: 16px 20px;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255,255,255,.94), rgba(232,248,250,.92));
  border: 1px solid #cfe8ec;
  border-radius: 18px;
  box-shadow: 0 12px 30px rgba(24, 77, 91, .09);
}
.profile-header::before {
  position: absolute;
  right: 420px;
  bottom: -62px;
  width: 260px;
  height: 150px;
  content: '';
  background: rgba(14, 130, 151, .08);
  border-radius: 50%;
}
.profile-identity {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 16px;
  min-width: 0;
}
.avatar-wrap {
  width: 86px;
  height: 86px;
  border: 0;
  border-radius: 22px;
  background: #fff;
  box-shadow: 0 0 0 6px rgba(14, 130, 151, .08), 0 10px 22px rgba(14, 80, 95, .13);
}
.profile-info {
  min-width: 0;
  gap: 9px;
}
.profile-kicker {
  color: #0e8297;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 1.8px;
}
.headline-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.name {
  margin: 0;
  color: #163846;
  font-size: 28px;
  line-height: 1.16;
  letter-spacing: 0;
}
.identity-pill {
  padding: 6px 10px;
  color: #0f6f7f;
  background: #e4f6f8;
  border: 1px solid #bee4e9;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
}
.profile-note {
  max-width: 620px;
  margin: 0;
  color: #617984;
  font-size: 13px;
  line-height: 1.55;
}
.tags {
  gap: 8px;
}
.tag {
  padding: 6px 10px;
  color: #315461;
  background: rgba(255,255,255,.72);
  border: 1px solid #d6e8eb;
  border-radius: 10px;
  font-weight: 700;
}
.tag i {
  color: #0e8297;
}
.tag.copyable {
  cursor: pointer;
}
.tag.copyable:hover {
  background: #f0fafb;
  border-color: #bfe3e8;
}
.profile-dock {
  position: relative;
  z-index: 1;
  display: grid;
  gap: 8px;
  align-content: center;
  padding: 11px;
  background: rgba(255,255,255,.74);
  border: 1px solid #d5e9ed;
  border-radius: 14px;
  backdrop-filter: blur(8px);
}
.meta {
  display: grid;
  gap: 8px;
  color: #6f858e;
  font-size: 12px;
}
.meta span {
  display: flex;
  align-items: center;
  gap: 7px;
}
.profile-completeness {
  display: grid;
  gap: 7px;
  margin: 0;
  padding: 9px 11px;
  background: #f6fbfc;
  border: 1px solid #d9ebee;
  border-radius: 12px;
}
.complete-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.complete-label {
  color: #244a59;
  font-size: 14px;
  font-weight: 800;
}
.complete-top p {
  margin: 5px 0 0;
  color: #78909a;
  font-size: 12px;
}
.complete-bar {
  height: 7px;
  background: #e5eff1;
  box-shadow: none;
}
.complete-fill {
  background: linear-gradient(90deg, #0e8297, #48a889);
}
.complete-percent {
  color: #0e8297;
  font-size: 19px;
}
.actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin: 0;
}
.btn {
  border-color: #cfe2e6;
  color: #2d5562;
  border-radius: 10px;
  font-weight: 800;
}
.btn:hover {
  color: #0e8297;
  background: #f1fafb;
}
.btn.primary {
  background: #0e8297;
  box-shadow: 0 10px 20px rgba(14, 130, 151, .22);
}
.btn.primary:hover {
  background: #0b7285;
  color: #fff;
}
.summary-cards {
  margin-top: 14px;
  gap: 12px;
}
.summary-card {
  position: relative;
  min-height: 72px;
  padding: 14px 16px;
  overflow: hidden;
  background: #fff;
  border: 1px solid #dbe9ec;
  border-radius: 14px;
  box-shadow: 0 8px 20px rgba(28, 79, 93, .06);
}
.summary-card::after {
  position: absolute;
  right: -28px;
  top: -34px;
  width: 100px;
  height: 72px;
  content: '';
  background: #eef8fa;
  border-radius: 50%;
}
.summary-icon {
  position: relative;
  z-index: 1;
  width: 38px;
  height: 38px;
  border-radius: 12px;
}
.summary-icon.last { background: linear-gradient(135deg, #0e8297, #3aa6b8); }
.summary-icon.secure { background: linear-gradient(135deg, #2f9b76, #6bbf8d); }
.summary-icon.list { background: linear-gradient(135deg, #455b8f, #6388c5); }
.summary-info {
  position: relative;
  z-index: 1;
}
.summary-label {
  color: #7a9098;
}
.summary-value {
  color: #1f3f4c;
}
.content-wrapper {
  grid-template-columns: 248px minmax(0, 1fr);
  gap: 18px;
  margin-top: 18px;
}
.side-nav {
  position: sticky;
  top: 84px;
  padding: 10px;
  background: #fff;
  border: 1px solid #dbe9ec;
  border-radius: 18px;
  box-shadow: 0 10px 28px rgba(28, 79, 93, .08);
}
.side-nav-item {
  min-height: 46px;
  color: #315461;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 12px;
  font-weight: 700;
}
.side-nav-item i:first-child {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  color: #0e8297;
  background: #e8f6f8;
  border-radius: 9px;
}
.side-nav-item:hover {
  background: #f3fafb;
  border-color: #dbecef;
}
.side-nav-item.active {
  color: #fff;
  background: linear-gradient(135deg, #17677d, #0e8297);
  box-shadow: 0 10px 20px rgba(14, 130, 151, .18);
}
.side-nav-item.active i:first-child {
  color: #0e8297;
  background: #fff;
}
.side-hint-card {
  margin-top: 6px;
  padding: 14px;
  display: flex;
  gap: 11px;
  border-radius: 16px;
  background:
    radial-gradient(circle at 12% 0%, rgba(14, 130, 151, .14), transparent 34%),
    linear-gradient(135deg, #f7fcfd, #eef8fa);
  border: 1px dashed #cfe4e8;
  color: #244a59;
}
.side-hint-card__mark {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 12px;
  color: #0e8297;
  background: #fff;
  box-shadow: 0 8px 18px rgba(14, 130, 151, .12);
}
.side-hint-card b {
  display: block;
  font-size: 13px;
  line-height: 1.35;
}
.side-hint-card p {
  margin: 5px 0 0;
  color: #78909a;
  font-size: 12px;
  line-height: 1.55;
}
.info-card {
  padding: 24px;
  border-color: #dbe9ec;
  border-radius: 18px;
  box-shadow: 0 10px 28px rgba(28, 79, 93, .07);
}
.info-card h3 {
  color: #173f50;
  margin: 0 0 16px;
}
.info-card h3 i {
  color: #0e8297;
  background: #e8f6f8;
  border-color: #d6edf0;
}
.info-list {
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.info-list li {
  display: grid;
  gap: 5px;
  padding: 13px;
  background: #f7fbfc;
  border: 1px solid #e1edf0;
  border-radius: 12px;
}
.info-list .label {
  color: #7f949c;
  font-size: 12px;
}
.info-list .value {
  color: #214653;
  font-weight: 700;
}
.role-group, .post-group {
  color: #0e6f80;
  background: #eff9fa;
  border-color: #d4e9ed;
}
.theme-role,
.theme-account,
.theme-academic,
.theme-registered {
  border-color: #dbe9ec;
  box-shadow: 0 10px 28px rgba(28, 79, 93, .07);
}
.theme-role h3 i,
.theme-account h3 i,
.theme-academic h3 i,
.theme-registered h3 i {
  color: #0e8297;
  background: #e8f6f8;
  border-color: #d6edf0;
}
.registered-item,
.invitation-item {
  background: #f7fbfc;
  border: 1px solid #e1edf0;
}
.registered-actions .link-detail {
  color: #0e8297;
  font-weight: 800;
}

.candidate-profile-header {
  grid-template-columns: minmax(0, 1fr) 300px;
  padding: 24px;
}
.candidate-profile-header .profile-identity {
  align-items: center;
}
.candidate-profile-header .avatar-wrap {
  margin-top: 0;
}
.candidate-facts {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 6px;
}
.fact-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 32px;
  padding: 0 11px;
  color: #486873;
  background: rgba(255,255,255,.76);
  border: 1px solid #d4e8eb;
  border-radius: 10px;
  font-size: 12px;
  white-space: nowrap;
}
.fact-chip i { color: #0e8297; font-size: 12px; }
.fact-chip b { color: #284e5c; font-weight: 800; }
.candidate-deliveries {
  margin-top: 24px;
  padding: 30px 32px 32px;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(255,255,255,.94), rgba(232,248,250,.92));
  border: 1px solid #cfe8ec;
  border-radius: 18px;
  box-shadow: 0 12px 30px rgba(24, 77, 91, .09);
}
.delivery-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  padding-bottom: 21px;
  margin-bottom: 20px;
  border-bottom: 1px solid #e1edef;
}
.delivery-head h2 {
  display: flex;
  align-items: center;
  gap: 9px;
  margin: 0;
  color: #173f50;
  font-size: 22px;
}
.delivery-head h2 i { color: #0e8297; font-size: 18px; }
.delivery-head > span {
  padding: 7px 11px;
  color: #426874;
  background: #edf7f8;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
}
.candidate-deliveries .registered-item { min-height: 72px; padding: 15px 17px; background: rgba(255,255,255,.72); border-color: #d8e9ec; }
.candidate-deliveries .status-pill {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 0;
  color: #55727c;
  background: transparent;
  border: 0;
  border-radius: 0;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}
.candidate-deliveries .status-pill::before {
  width: 7px;
  height: 7px;
  content: '';
  background: #46a2af;
  border-radius: 50%;
  box-shadow: 0 0 0 3px #e2f3f5;
}
.candidate-deliveries .status-pill.status-approved { color: #39776e; }
.candidate-deliveries .status-pill.status-approved::before { background: #4b9c8f; box-shadow: 0 0 0 3px #e3f1ee; }
.candidate-deliveries .status-pill.status-reviewing { color: #426f8a; }
.candidate-deliveries .status-pill.status-reviewing::before { background: #5790b2; box-shadow: 0 0 0 3px #e4eef4; }
.candidate-deliveries .status-pill.status-rejected { color: #8a625f; }
.candidate-deliveries .status-pill.status-rejected::before { background: #b67a74; box-shadow: 0 0 0 3px #f3e9e7; }
.candidate-deliveries .registered-name { display: grid; gap: 9px; }
.candidate-deliveries .registered-name strong { color: #244a59; font-size: 16px; }
.delivery-meta { display: flex; align-items: center; flex-wrap: wrap; gap: 8px; }
.delivery-resume, .delivery-meta time { display: inline-flex; align-items: center; gap: 6px; min-height: 28px; padding: 0 9px; border-radius: 7px; font-size: 11px; }
.delivery-resume { color: #176b79; background: #e7f5f6; border: 1px solid #cce9ec; font-weight: 700; }
.delivery-resume::before { content: '投递简历'; color: #719097; font-weight: 500; }
.delivery-resume i { color: #2992a2; }
.delivery-meta time { color: #7b8d94; background: #f3f7f8; border: 1px solid #e2eaec; }
.delivery-meta time i { color: #91a1a7; }
.candidate-deliveries .registered-empty { padding: 54px 20px; text-align: center; }

@media (max-width: 992px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }
  .profile-header {
    grid-template-columns: 1fr;
  }
  .profile-identity { align-items: flex-start; }
  .profile-dock { align-content: stretch; }
  .side-nav {
    position: static;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .side-hint-card {
    grid-column: 1 / -1;
  }
}
@media (max-width: 720px) {
  .main-content { padding: 18px 14px 40px; }
  .profile-header { padding: 20px; border-radius: 18px; }
  .profile-identity { flex-direction: column; }
  .avatar-wrap { width: 96px; height: 96px; border-radius: 24px; }
  .name { font-size: 27px; }
  .summary-cards { grid-template-columns: 1fr; }
  .content-wrapper { gap: 14px; }
  .side-nav { grid-template-columns: 1fr; }
  .info-list { grid-template-columns: 1fr; }
  .actions { grid-template-columns: 1fr; }
  .dialog-columns { grid-template-columns: 1fr; }
  .edit-dialog-intro { align-items: flex-start; flex-direction: column; }
  .delivery-head { align-items: flex-start; flex-direction: column; }
  .candidate-deliveries { padding: 24px 20px; }
  .candidate-deliveries .registered-item { align-items: flex-start; flex-direction: column; gap: 10px; }
  .candidate-deliveries .registered-name { margin: 0; }
}
</style>
