<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">教师账号管理</h2>
        <p class="text-gray-500 mt-1">统一管理系统教师账号，支持教师详细信息的维护</p>
      </div>
      <div class="flex gap-3">
        <button class="btn-admin-primary flex items-center gap-2" @click="handleAdd">
          <i class="fa fa-plus"></i>
          <span>新增教师</span>
        </button>
      </div>
    </div>

    <!-- 教师列表 -->
    <section class="admin-card fade-in">
      <div class="admin-card-header flex flex-col lg:flex-row lg:items-center justify-between gap-4">
        <h3 class="text-xl font-semibold flex items-center gap-2 text-gray-800">
          <div class="p-1.5 bg-admin-100 rounded-lg text-admin-700">
            <i class="fa fa-list-ul"></i>
          </div>
          教师账号列表
        </h3>
        <div class="flex flex-col lg:flex-row items-center gap-3">
          <input v-model="queryParams.userName" type="text" placeholder="搜索用户名..." class="admin-input w-full lg:w-48" @keyup.enter="handleQuery">
          <input v-model="queryParams.phonenumber" type="text" placeholder="搜索手机号..." class="admin-input w-full lg:w-48" @keyup.enter="handleQuery">
          <el-select v-model="queryParams.status" placeholder="状态" clearable class="w-full lg:w-32 admin-el-select" @change="handleQuery">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
          <button class="btn-admin-outline px-4 py-2" @click="handleQuery">搜索</button>
          <button class="btn-admin-outline px-4 py-2 bg-gray-50" @click="resetQuery">重置</button>
        </div>
      </div>

      <div class="admin-card-body p-0">
        <div v-if="loading" class="p-8">
          <div class="space-y-4 animate-pulse">
            <div v-for="i in 5" :key="i" class="h-12 bg-gray-100 rounded-lg w-full"></div>
          </div>
        </div>

        <div v-else class="admin-table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th scope="col" class="w-12 text-center"><input type="checkbox" @change="toggleAll"></th>
                <th scope="col">教师信息</th>
                <th scope="col">账号</th>
                <th scope="col">手机号码</th>
                <th scope="col">状态</th>
                <th scope="col">创建时间</th>
                <th scope="col" class="text-right">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in teacherList" :key="item.userId" class="table-row-hover">
                <td class="text-center"><input type="checkbox" :value="item.userId" v-model="ids"></td>
                <td>
                  <div class="flex items-center gap-3">
                    <div class="w-8 h-8 rounded-full bg-admin-100 text-admin-600 flex items-center justify-center font-bold text-xs">
                      {{ (item.nickName || item.userName).charAt(0) }}
                    </div>
                    <span class="text-sm font-bold text-gray-900">{{ item.nickName }}</span>
                  </div>
                </td>
                <td class="text-sm text-gray-600">{{ item.userName }}</td>
                <td class="text-sm text-gray-600">{{ item.phonenumber || '-' }}</td>
                <td>
                  <el-switch v-model="item.status" active-value="0" inactive-value="1" @change="handleStatusChange(item)" />
                </td>
                <td class="text-xs text-gray-500">{{ parseTime(item.createTime, '{y}-{m}-{d}') }}</td>
                <td class="text-right">
                  <div class="flex justify-end gap-1">
                    <button class="table-icon-btn text-blue-600 hover:bg-blue-50" @click="handleUpdate(item)" title="修改"><i class="fa fa-edit"></i></button>
                    <button class="table-icon-btn text-amber-600 hover:bg-amber-50" @click="handleResetPwd(item)" title="重置密码"><i class="fa fa-key"></i></button>
                    <button class="table-icon-btn text-red-600 hover:bg-red-50" @click="handleDelete(item)" title="删除"><i class="fa fa-trash"></i></button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="px-6 py-4 border-t border-gray-100 bg-gray-50/50">
        <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />
      </div>
    </section>

    <!-- 预览弹窗 -->
    <el-dialog v-model="previewVisible" title="预览批量创建结果" width="700px" custom-class="admin-dialog">
      <div class="max-h-[400px] overflow-y-auto border rounded-lg">
        <table class="admin-table">
          <thead class="sticky top-0 z-10">
            <tr><th class="bg-gray-50">账号</th><th class="bg-gray-50">初始密码</th><th class="bg-gray-50">昵称</th></tr>
          </thead>
          <tbody>
            <tr v-for="(acc, i) in previewAccounts" :key="i">
              <td class="py-2 px-4 border-t">{{ acc.account }}</td>
              <td class="py-2 px-4 border-t text-gray-500">{{ acc.password }}</td>
              <td class="py-2 px-4 border-t">{{ acc.nickname }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3">
          <button class="btn-admin-outline px-4 py-2" @click="previewVisible = false">取消</button>
          <button class="btn-admin-primary px-6 py-2" @click="confirmBatchCreate">确认创建</button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改教师弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="800px" custom-class="admin-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="grid grid-cols-2 gap-x-8 gap-y-4">
          <!-- 左侧列 -->
          <div class="space-y-4">
            <el-form-item label="姓名" prop="nickName">
              <input v-model="form.nickName" class="admin-input w-full bg-gray-50" placeholder="请输入姓名">
            </el-form-item>
            <el-form-item label="性别" prop="sex">
              <div class="flex gap-4">
                <label class="flex items-center gap-2 cursor-pointer bg-gray-50 px-4 py-2 rounded-lg border border-gray-200 w-full justify-center">
                  <input type="radio" v-model="form.sex" value="0" class="text-admin-600 focus:ring-admin-500">
                  <span class="text-sm font-medium">男</span>
                </label>
                <label class="flex items-center gap-2 cursor-pointer bg-gray-50 px-4 py-2 rounded-lg border border-gray-200 w-full justify-center">
                  <input type="radio" v-model="form.sex" value="1" class="text-admin-600 focus:ring-admin-500">
                  <span class="text-sm font-medium">女</span>
                </label>
              </div>
            </el-form-item>
            <el-form-item label="联系电话" prop="phonenumber">
              <div class="relative">
                <i class="fa fa-phone absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
                <input v-model="form.phonenumber" class="admin-input w-full pl-9 bg-gray-50" placeholder="请输入联系电话">
              </div>
            </el-form-item>
            <el-form-item label="电子邮箱" prop="email">
              <div class="relative">
                <i class="fa fa-envelope-o absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
                <input v-model="form.email" class="admin-input w-full pl-9 bg-gray-50" placeholder="请输入电子邮箱">
              </div>
            </el-form-item>
            <!-- 隐藏的用户名和密码，如果是新增则需要 -->
            <el-form-item label="用户账号" prop="userName" v-if="!form.userId">
              <input v-model="form.userName" class="admin-input w-full bg-gray-50" placeholder="请输入系统登录账号">
            </el-form-item>
            <el-form-item label="密码" prop="password" v-if="!form.userId">
              <input v-model="form.password" type="password" class="admin-input w-full bg-gray-50" placeholder="请输入登录密码">
            </el-form-item>
          </div>

          <!-- 右侧列 -->
          <div class="space-y-4">
            <el-form-item label="单位" prop="workUnit">
              <input v-model="form.workUnit" class="admin-input w-full bg-gray-50" placeholder="请输入工作单位">
            </el-form-item>
            <el-form-item label="职称" prop="title">
              <input v-model="form.title" class="admin-input w-full bg-gray-50" placeholder="请输入职称">
            </el-form-item>
            <el-form-item label="职务" prop="position">
              <input v-model="form.position" class="admin-input w-full bg-gray-50" placeholder="请输入职务">
            </el-form-item>
            <el-form-item label="政治面貌" prop="politicalStatus">
              <el-select v-model="form.politicalStatus" placeholder="请选择" class="w-full admin-el-select bg-gray-50">
                <el-option label="中共党员" value="中共党员"></el-option>
                <el-option label="中共预备党员" value="中共预备党员"></el-option>
                <el-option label="共青团员" value="共青团员"></el-option>
                <el-option label="群众" value="群众"></el-option>
                <el-option label="其他党派" value="其他党派"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="出生年月" prop="birthDate">
              <el-date-picker 
                v-model="form.birthDate" 
                type="month" 
                placeholder="选择年月" 
                class="w-full admin-el-select"
                value-format="YYYY-MM"
              />
            </el-form-item>
          </div>
        </div>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3 border-t border-gray-100 pt-4 mt-2">
          <button class="btn-admin-outline px-6 py-2.5" @click="dialogVisible = false">取消</button>
          <button class="btn-admin-primary px-8 py-2.5 shadow-md" @click="submitForm">确定保存</button>
        </div>
      </template>
    </el-dialog>

    <!-- 重置密码弹窗 -->
    <el-dialog title="重置教师密码" v-model="resetPwdVisible" width="400px" custom-class="admin-dialog">
      <el-form ref="resetPwdFormRef" :model="resetPwdForm" :rules="resetPwdRules" label-position="top">
        <el-form-item label="新密码" prop="newPassword">
          <input v-model="resetPwdForm.newPassword" type="password" class="admin-input w-full" placeholder="输入新密码">
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <input v-model="resetPwdForm.confirmPassword" type="password" class="admin-input w-full" placeholder="再次确认新密码">
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <button class="btn-admin-outline px-4 py-2" @click="resetPwdVisible = false">取消</button>
          <button class="btn-admin-primary px-6 py-2" @click="submitResetPwd">确认重置</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listTeachers, insertTeacher, updateTeacher, deleteTeachers, resetTeacherPassword, batchCreateTeachers, getTeacherInfo, changeTeacherStatus } from '@/api/admin/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { parseTime } from '@/utils/ruoyi'

const loading = ref(false)
const teacherList = ref([])
const total = ref(0)
const ids = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const resetPwdVisible = ref(false)
const previewVisible = ref(false)
const previewAccounts = ref([])
const previewLoading = ref(false)
const creating = ref(false)

const queryParams = reactive({ pageNum: 1, pageSize: 10, userName: null, phonenumber: null, status: null })
const batchForm = reactive({ accountPrefix: 'teacher_', count: 10, defaultPassword: '', nicknamePrefix: '教师' })
const batchFormRef = ref(null)
const batchRules = { accountPrefix: [{ required: true, message: '账号前缀必填' }], count: [{ required: true, message: '数量必填' }] }

const form = reactive({ 
  userId: null, 
  userName: '', 
  nickName: '', 
  sex: '0',
  phonenumber: '', 
  email: '', 
  password: '', 
  status: '0',
  workUnit: '',
  title: '',
  position: '',
  politicalStatus: '',
  birthDate: ''
})
const formRef = ref(null)
const rules = { userName: [{ required: true, message: '用户名必填' }], nickName: [{ required: true, message: '昵称必填' }], password: [{ required: true, message: '密码必填' }] }

const resetPwdForm = reactive({ userId: null, newPassword: '', confirmPassword: '' })
const resetPwdFormRef = ref(null)
const resetPwdRules = {
  newPassword: [{ required: true, message: '密码必填' }, { min: 6, message: '至少6位' }],
  confirmPassword: [{ validator: (r, v, cb) => v !== resetPwdForm.newPassword ? cb(new Error('不一致')) : cb(), trigger: 'blur' }]
}

function getList() {
  loading.value = true
  listTeachers(queryParams).then(res => {
    teacherList.value = res.rows
    total.value = res.total
    loading.value = false
  }).finally(() => loading.value = false)
}

function handleQuery() { queryParams.pageNum = 1; getList(); }
function resetQuery() { queryParams.userName = null; queryParams.phonenumber = null; queryParams.status = null; handleQuery(); }
function toggleAll(e) { ids.value = e.target.checked ? teacherList.value.map(i => i.userId) : [] }

function handleAdd() { dialogTitle.value = '新增教师'; resetForm(); dialogVisible.value = true; }
function handleUpdate(row) {
  getTeacherInfo(row.userId).then(res => {
    Object.assign(form, res.data)
    dialogTitle.value = '修改教师'
    dialogVisible.value = true
  })
}

function submitForm() {
  formRef.value.validate(valid => {
    if (!valid) return
    const api = form.userId ? updateTeacher : insertTeacher
    api(form).then(() => {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  const uids = row.userId ? [row.userId] : ids.value
  ElMessageBox.confirm('确认删除选中的教师账号？', '警告', { type: 'warning' }).then(() => {
    deleteTeachers(uids).then(() => { getList(); ElMessage.success('删除成功'); })
  })
}

function handleStatusChange(row) {
  changeTeacherStatus(row.userId, row.status).then(() => ElMessage.success('已更新状态'))
    .catch(() => row.status = row.status === '0' ? '1' : '0')
}

function handleResetPwd(row) {
  resetPwdForm.userId = row.userId
  resetPwdForm.newPassword = ''
  resetPwdForm.confirmPassword = ''
  resetPwdVisible.value = true
}

function submitResetPwd() {
  resetPwdFormRef.value.validate(valid => {
    if (!valid) return
    resetTeacherPassword(resetPwdForm.userId, resetPwdForm.newPassword).then(() => {
      ElMessage.success('密码重置成功')
      resetPwdVisible.value = false
    })
  })
}

function previewBatchCreate() {
  const accs = []
  for (let i = 1; i <= batchForm.count; i++) {
    const acc = batchForm.accountPrefix + String(i).padStart(3, '0')
    accs.push({ account: acc, password: batchForm.defaultPassword || (acc + '123456'), nickname: batchForm.nicknamePrefix + String(i).padStart(3, '0') })
  }
  previewAccounts.value = accs
  previewVisible.value = true
}

function confirmBatchCreate() {
  creating.value = true
  batchCreateTeachers(batchForm).then(res => {
    ElMessage.success(`成功创建 ${res.data.successCount} 个账号`)
    previewVisible.value = false
    getList()
  }).finally(() => creating.value = false)
}

function resetForm() { 
  Object.assign(form, { 
    userId: null, 
    userName: '', 
    nickName: '', 
    sex: '0',
    phonenumber: '', 
    email: '', 
    password: '', 
    status: '0',
    workUnit: '',
    title: '',
    position: '',
    politicalStatus: '',
    birthDate: ''
  }) 
}

onMounted(getList)
</script>

<style scoped>
.admin-card { @apply bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden; }
.admin-card-header { @apply px-6 py-5 border-b border-gray-100; }
.admin-card-body { @apply p-6; }
.btn-admin-primary { @apply bg-admin-600 hover:bg-admin-700 text-white font-medium rounded-lg transition-colors shadow-sm disabled:opacity-50; }
.btn-admin-outline { @apply border border-gray-200 text-gray-700 hover:bg-gray-50 font-medium rounded-lg transition-colors; }
.admin-input { @apply h-10 border border-gray-200 rounded-lg px-3 text-sm focus:outline-none focus:border-admin-500 focus:ring-2 focus:ring-admin-100; }
.admin-table { @apply min-w-full; }
.admin-table thead tr { @apply bg-gray-50; }
.admin-table th { @apply px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider; }
.admin-table td { @apply px-6 py-4 border-t border-gray-100; }
.table-row-hover { @apply transition-colors hover:bg-gray-50/50; }
.table-icon-btn { @apply w-8 h-8 flex items-center justify-center rounded-lg transition-colors; }
.fade-in { animation: fadeIn 0.3s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

:deep(.admin-el-number .el-input__wrapper) { @apply rounded-lg border-gray-200 shadow-none ring-0 !important; }
:deep(.admin-el-select .el-input__wrapper) { @apply rounded-lg border-gray-200 shadow-none ring-0 !important; height: 40px; }
</style>
