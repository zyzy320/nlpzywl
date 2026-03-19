<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">赛事信息维护</h2>
        <p class="text-gray-500 mt-1">管理系统内所有竞赛的基本信息、报名时间及相关资源</p>
      </div>
      <div class="flex gap-3">
        <button class="btn-admin-primary flex items-center gap-2" @click="handleAdd">
          <i class="fa fa-plus"></i>
          <span>新增竞赛</span>
        </button>
        <button class="btn-admin-outline flex items-center gap-2" :disabled="multiple" @click="handleDelete">
          <i class="fa fa-trash"></i>
          <span>批量删除</span>
        </button>
      </div>
    </div>

    <section class="admin-card fade-in">
      <div class="admin-card-header flex flex-col lg:flex-row lg:items-center justify-between gap-4">
        <h3 class="text-xl font-semibold flex items-center gap-2 text-gray-800">
          <div class="p-1.5 bg-admin-100 rounded-lg text-admin-700">
            <i class="fa fa-trophy"></i>
          </div>
          竞赛列表
        </h3>
        <div class="flex flex-col lg:flex-row items-center gap-3">
          <input
            v-model="queryParams.competitionName"
            type="text"
            placeholder="搜索竞赛名称..."
            class="admin-input w-full lg:w-64"
            @keyup.enter="handleQuery"
          >
          <input
            v-model="queryParams.competitionType"
            type="text"
            placeholder="竞赛类型..."
            class="admin-input w-full lg:w-48"
            @keyup.enter="handleQuery"
          >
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

        <div v-else-if="competitionList.length === 0" class="p-12 text-center">
          <div class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-4 text-gray-300">
            <i class="fa fa-inbox text-3xl"></i>
          </div>
          <p class="text-gray-500">暂无竞赛数据</p>
        </div>

        <div v-else class="admin-table-container">
          <table class="admin-table">
            <thead>
              <tr>
                <th scope="col" class="w-12 text-center">
                  <input type="checkbox" class="rounded text-admin-600 focus:ring-admin-500" @change="toggleAll">
                </th>
                <th scope="col">竞赛ID</th>
                <th scope="col">竞赛名称</th>
                <th scope="col">竞赛类型</th>
                <th scope="col">报名时间</th>
                <th scope="col">状态</th>
                <th scope="col" class="text-right">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in competitionList" :key="item.competitionId" class="table-row-hover">
                <td class="text-center">
                  <input type="checkbox" :value="item.competitionId" v-model="ids" class="rounded text-admin-600 focus:ring-admin-500">
                </td>
                <td class="text-sm text-gray-500">#{{ item.competitionId }}</td>
                <td>
                  <div class="text-sm font-bold text-gray-900">{{ item.competitionName }}</div>
                </td>
                <td>
                  <span class="admin-badge admin-badge-primary">{{ item.competitionType || '通用' }}</span>
                </td>
                <td>
                  <div class="text-xs text-gray-500">
                    <div>起：{{ parseTime(item.registerStartTime) }}</div>
                    <div>止：{{ parseTime(item.registerEndTime) }}</div>
                  </div>
                </td>
                <td>
                  <span class="admin-badge" :class="getStatusInfo(item).class">
                    {{ getStatusInfo(item).label }}
                  </span>
                </td>
                <td class="text-right">
                  <div class="flex justify-end gap-2">
                    <button class="table-icon-btn table-icon-btn-edit" title="修改" @click="handleUpdate(item)">
                      <i class="fa fa-edit"></i>
                    </button>
                    <button class="table-icon-btn table-icon-btn-ban" title="删除" @click="handleDelete(item)">
                      <i class="fa fa-trash"></i>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="flex items-center justify-between px-6 py-4 border-t border-gray-100 bg-gray-50/50">
        <pagination
          v-show="total > 0"
          :total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="getList"
        />
      </div>
    </section>

    <!-- Dialog placeholder (in real scenario, we'd use a custom Tailwind Modal or ElDialog styled with Tailwind) -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="700px" append-to-body custom-class="admin-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="竞赛名称" prop="competitionName">
          <el-input v-model="form.competitionName" placeholder="请输入竞赛名称" />
        </el-form-item>
        <el-form-item label="竞赛类型" prop="competitionType">
          <el-input v-model="form.competitionType" placeholder="请输入竞赛类型" />
        </el-form-item>
        <el-form-item label="竞赛描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入竞赛描述" />
        </el-form-item>
        <el-form-item label="报名时间" prop="registerStartTime">
          <div class="flex gap-2 w-full">
            <el-date-picker v-model="form.registerStartTime" type="datetime" placeholder="开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
            <span class="text-gray-500">-</span>
            <el-date-picker v-model="form.registerEndTime" type="datetime" placeholder="结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="flex justify-end gap-3">
          <button class="btn-admin-outline px-4 py-2" @click="cancel">取消</button>
          <button class="btn-admin-primary px-4 py-2" @click="submitForm">确定</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listCompetition, getCompetition, addCompetition, updateCompetition, delCompetition } from '@/api/admin/competition'
import { parseTime } from '@/utils/ruoyi'

const loading = ref(false)
const competitionList = ref([])
const total = ref(0)
const ids = ref([])

const single = computed(() => ids.value.length !== 1)
const multiple = computed(() => ids.value.length === 0)

const dialogVisible = ref(false)
const dialogTitle = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  competitionName: null,
  competitionType: null
})

const form = ref({})
const formRef = ref(null)
const rules = {
  competitionName: [{ required: true, message: '竞赛名称不能为空', trigger: 'blur' }]
}

const getStatusInfo = (item) => {
  if (!item.registerStartTime || !item.registerEndTime) return { label: '待定', class: 'admin-badge-gray' }
  const now = new Date()
  const start = new Date(item.registerStartTime)
  const end = new Date(item.registerEndTime)
  if (now < start) return { label: '未进行', class: 'admin-badge-success' }
  if (now >= start && now <= end) return { label: '进行中', class: 'admin-badge-primary' }
  return { label: '已结束', class: 'admin-badge-danger' }
}

function getList() {
  loading.value = true
  listCompetition(queryParams).then(res => {
    competitionList.value = res.rows
    total.value = res.total
    loading.value = false
  })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.competitionName = null
  queryParams.competitionType = null
  handleQuery()
}

function toggleAll(e) {
  if (e.target.checked) {
    ids.value = competitionList.value.map(item => item.competitionId)
  } else {
    ids.value = []
  }
}

function handleAdd() {
  form.value = {}
  dialogTitle.value = '添加竞赛'
  dialogVisible.value = true
}

function handleUpdate(row) {
  const competitionId = row.competitionId || ids.value[0]
  getCompetition(competitionId).then(res => {
    form.value = res.competition || res.data
    dialogTitle.value = '修改竞赛'
    dialogVisible.value = true
  })
}

function submitForm() {
  formRef.value.validate(valid => {
    if (valid) {
      if (form.value.competitionId) {
        updateCompetition(form.value).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addCompetition(form.value).then(() => {
          ElMessage.success('新增成功')
          dialogVisible.value = false
          getList()
        })
      }
    }
  })
}

function handleDelete(row) {
  const competitionIds = row.competitionId || ids.value
  ElMessageBox.confirm('是否确认删除所选竞赛?', '警告', { type: 'warning' }).then(() => {
    return delCompetition(competitionIds)
  }).then(() => {
    getList()
    ElMessage.success('删除成功')
  })
}

function cancel() {
  dialogVisible.value = false
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.admin-card {
  @apply bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden;
}
.admin-card-header {
  @apply px-6 py-5 border-b border-gray-100;
}
.admin-card-body {
  @apply p-6;
}
.btn-admin-primary {
  @apply bg-admin-600 hover:bg-admin-700 text-white font-medium py-2 px-4 rounded-lg transition-colors shadow-sm;
}
.btn-admin-outline {
  @apply border border-gray-200 text-gray-700 hover:bg-gray-50 font-medium py-2 px-4 rounded-lg transition-colors;
}
.admin-input {
  @apply h-10 border border-gray-200 rounded-lg px-3 text-sm focus:outline-none focus:border-admin-500 focus:ring-2 focus:ring-admin-100 transition-all;
}
.admin-table-container {
  @apply overflow-x-auto;
}
.admin-table {
  @apply min-w-full;
}
.admin-table thead tr {
  @apply bg-gray-50;
}
.admin-table th {
  @apply px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider;
}
.admin-table td {
  @apply px-6 py-4 border-t border-gray-100;
}
.admin-badge {
  @apply inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium;
}
.admin-badge-primary {
  @apply bg-blue-50 text-blue-700;
}
.admin-badge-success {
  @apply bg-green-50 text-green-700;
}
.admin-badge-danger {
  @apply bg-red-50 text-red-700;
}
.admin-badge-gray {
  @apply bg-gray-100 text-gray-600;
}
.table-row-hover {
  @apply transition-colors hover:bg-gray-50/50;
}
.table-icon-btn {
  @apply w-8 h-8 flex items-center justify-center rounded-lg transition-colors;
}
.table-icon-btn-edit {
  @apply text-admin-600 hover:bg-admin-50;
}
.table-icon-btn-ban {
  @apply text-red-600 hover:bg-red-50;
}
.fade-in {
  animation: fadeIn 0.3s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
