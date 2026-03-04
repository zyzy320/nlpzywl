<template>
  <div class="admin-page-container">
    <!-- 页面标题 -->
    <div class="admin-page-header">
      <div>
        <h2 class="admin-page-title">智能赛事管理</h2>
        <p class="admin-page-subtitle">全生命周期赛事管理，高效处理赛事事务</p>
      </div>
      <div class="flex gap-3">
         <!-- Actions -->
      </div>
    </div>

    <!-- 赛事审核列表 -->
    <section class="admin-card fade-in" style="animation-delay: 0.1s;">
      <div class="admin-card-header">
        <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
          <div class="p-1.5 bg-admin-100 rounded-lg text-admin-600">
            <i class="fa fa-check-square-o"></i>
          </div>
          赛事审核列表
        </h3>
        <button class="btn-admin-ghost text-xs">查看全部</button>
      </div>
      <div class="admin-card-body p-0">
        <!-- Loading State -->
        <div v-if="loading" class="p-8">
           <div class="space-y-4">
             <div v-for="i in 3" :key="i" class="flex items-center gap-4 animate-pulse">
               <div class="flex-1 space-y-2">
                 <div class="h-4 bg-gray-200 rounded w-1/4"></div>
               </div>
               <div class="h-4 bg-gray-200 rounded w-1/6"></div>
               <div class="h-4 bg-gray-200 rounded w-1/6"></div>
               <div class="h-6 bg-gray-200 rounded w-16"></div>
               <div class="h-6 bg-gray-200 rounded w-24"></div>
             </div>
           </div>
        </div>

        <!-- Empty State -->
        <div v-else-if="auditList.length === 0" class="p-12 text-center">
           <div class="w-16 h-16 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-4 text-gray-300">
            <i class="fa fa-clipboard text-2xl"></i>
          </div>
          <p class="text-gray-500">暂无待审核赛事</p>
        </div>

        <!-- Table -->
        <div v-else class="admin-table-container border-0 shadow-none rounded-none">
          <table class="admin-table">
            <thead>
              <tr>
                <th scope="col">赛事名称</th>
                <th scope="col">创建人</th>
                <th scope="col">创建时间</th>
                <th scope="col">状态</th>
                <th scope="col">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in auditList" :key="index">
                <td>
                  <div class="text-sm font-medium text-gray-900">{{ item.name }}</div>
                </td>
                <td>
                  <div class="text-sm text-gray-500">{{ item.creator }}</div>
                </td>
                <td>
                  <div class="text-sm text-gray-500">{{ item.createTime }}</div>
                </td>
                <td>
                  <span class="admin-badge admin-badge-info">{{ item.status }}</span>
                </td>
                <td>
                  <div class="flex gap-2">
                    <button class="text-admin-600 hover:text-admin-800 font-medium text-xs transition-colors" @click="viewDetails(item)">查看</button>
                    <button class="text-green-600 hover:text-green-800 font-medium text-xs transition-colors" @click="approveItem(item)">通过</button>
                    <button class="text-red-600 hover:text-red-800 font-medium text-xs transition-colors" @click="rejectItem(item)">驳回</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div v-if="!loading && auditList.length > 0" class="flex items-center justify-between px-6 py-4 border-t border-gray-100 bg-gray-50/50 rounded-b-xl">
          <div class="text-sm text-gray-500">显示 1 至 {{ auditList.length }} 条，共 {{ auditList.length }} 条</div>
          <div class="flex gap-1">
            <button class="w-8 h-8 flex items-center justify-center border border-gray-200 rounded-md bg-white text-gray-400 hover:bg-gray-50 disabled:opacity-50 transition-colors" disabled>
              <i class="fa fa-chevron-left text-xs"></i>
            </button>
            <button class="w-8 h-8 flex items-center justify-center border border-admin-500 bg-admin-50 text-admin-600 font-medium rounded-md shadow-sm">1</button>
            <button class="w-8 h-8 flex items-center justify-center border border-gray-200 rounded-md bg-white text-gray-400 hover:bg-gray-50 disabled:opacity-50 transition-colors" disabled>
              <i class="fa fa-chevron-right text-xs"></i>
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 赛事运营模块 -->
    <section class="admin-card fade-in" style="animation-delay: 0.2s;">
      <div class="admin-card-header">
        <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
          <div class="p-1.5 bg-admin-100 rounded-lg text-admin-600">
            <i class="fa fa-cogs"></i>
          </div>
          赛事运营模块
        </h3>
      </div>
      <div class="admin-card-body">
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
          <!-- 发布补充通知 -->
          <div class="group bg-gray-50 rounded-xl p-6 border border-gray-100 hover:bg-white hover:shadow-lg hover:border-admin-100 transition-all duration-300 cursor-pointer" @click="openModal('notice-modal')">
            <div class="w-12 h-12 bg-white rounded-lg shadow-sm flex items-center justify-center text-admin-500 text-xl mb-4 group-hover:bg-admin-500 group-hover:text-white transition-colors duration-300">
              <i class="fa fa-bullhorn"></i>
            </div>
            <h4 class="text-lg font-bold text-gray-900 mb-2">发布补充通知</h4>
            <p class="text-gray-500 text-sm mb-6 line-clamp-2">向参赛队伍发布赛事补充说明、变更通知等信息</p>
            <button class="btn-admin-secondary w-full group-hover:bg-admin-50 group-hover:text-admin-600 group-hover:border-admin-200">进入模块</button>
          </div>

          <!-- 管理报名情况 -->
          <div class="group bg-gray-50 rounded-xl p-6 border border-gray-100 hover:bg-white hover:shadow-lg hover:border-admin-100 transition-all duration-300 cursor-pointer" @click="openModal('registration-modal')">
            <div class="w-12 h-12 bg-white rounded-lg shadow-sm flex items-center justify-center text-admin-500 text-xl mb-4 group-hover:bg-admin-500 group-hover:text-white transition-colors duration-300">
              <i class="fa fa-users"></i>
            </div>
            <h4 class="text-lg font-bold text-gray-900 mb-2">管理报名情况</h4>
            <p class="text-gray-500 text-sm mb-6 line-clamp-2">查看报名队伍列表、审核报名资格、管理参赛人员信息</p>
            <button class="btn-admin-secondary w-full group-hover:bg-admin-50 group-hover:text-admin-600 group-hover:border-admin-200">进入模块</button>
          </div>

          <!-- 安排赛事评委 -->
          <div class="group bg-gray-50 rounded-xl p-6 border border-gray-100 hover:bg-white hover:shadow-lg hover:border-admin-100 transition-all duration-300 cursor-pointer" @click="openModal('judge-modal')">
            <div class="w-12 h-12 bg-white rounded-lg shadow-sm flex items-center justify-center text-admin-500 text-xl mb-4 group-hover:bg-admin-500 group-hover:text-white transition-colors duration-300">
              <i class="fa fa-user-o"></i>
            </div>
            <h4 class="text-lg font-bold text-gray-900 mb-2">安排赛事评委</h4>
            <p class="text-gray-500 text-sm mb-6 line-clamp-2">邀请并管理赛事评委，分配评审任务和时间安排</p>
            <button class="btn-admin-secondary w-full group-hover:bg-admin-50 group-hover:text-admin-600 group-hover:border-admin-200">进入模块</button>
          </div>
        </div>
      </div>
    </section>

    <!-- 赛事归档区 -->
    <section class="admin-card fade-in" style="animation-delay: 0.3s;">
       <div class="admin-card-header">
         <h3 class="text-lg font-bold text-gray-800 flex items-center gap-2">
           <div class="p-1.5 bg-gray-100 rounded-lg text-gray-600">
             <i class="fa fa-archive"></i>
           </div>
           赛事归档区
         </h3>
       </div>
       <div class="admin-card-body p-0">
         <div class="admin-table-container border-0 shadow-none rounded-none">
           <table class="admin-table">
             <thead>
               <tr>
                 <th scope="col">赛事名称</th>
                 <th scope="col">结束时间</th>
                 <th scope="col">参赛人数</th>
                 <th scope="col">操作</th>
               </tr>
             </thead>
             <tbody>
               <tr>
                 <td><div class="text-sm font-medium text-gray-900">2023年创新实践项目竞赛</div></td>
                 <td><div class="text-sm text-gray-500">2023-06-15</div></td>
                 <td><div class="text-sm text-gray-500">287人</div></td>
                 <td><button class="text-admin-600 hover:text-admin-800 font-medium text-xs transition-colors">查看详情</button></td>
               </tr>
               <tr>
                  <td><div class="text-sm font-medium text-gray-900">数据结构与算法设计竞赛</div></td>
                  <td><div class="text-sm text-gray-500">2023-05-22</div></td>
                  <td><div class="text-sm text-gray-500">156人</div></td>
                  <td><button class="text-admin-600 hover:text-admin-800 font-medium text-xs transition-colors">查看详情</button></td>
               </tr>
             </tbody>
           </table>
         </div>
       </div>
    </section>

    <!-- Modals -->
    <transition name="fade">
      <div v-if="activeModal" id="modal-container" class="fixed inset-0 bg-gray-900/60 z-50 flex items-center justify-center p-4 backdrop-blur-sm" @click.self="closeModal">
        <!-- 发布补充通知弹窗 -->
        <div v-if="activeModal === 'notice-modal'" class="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-hidden flex flex-col slide-up-enter-active">
          <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
            <h3 class="text-lg font-bold text-gray-800">审核发布补充通知</h3>
            <button class="text-gray-400 hover:text-gray-700 transition-colors w-8 h-8 flex items-center justify-center rounded-full hover:bg-gray-200" @click="closeModal">
              <i class="fa fa-times text-lg"></i>
            </button>
          </div>
          <div class="p-6 overflow-y-auto">
            <form class="space-y-6" @submit.prevent="closeModal">
              <div>
                <label class="admin-label">通知标题</label>
                <input type="text" class="admin-input" placeholder="请输入通知标题">
              </div>
              <div>
                <label class="admin-label">通知内容</label>
                <textarea rows="6" class="admin-input" placeholder="请输入通知详细内容..."></textarea>
              </div>
              <div>
                 <label class="admin-label">发布范围</label>
                 <select class="admin-select">
                     <option>所有参赛队伍</option>
                     <option>初赛队伍</option>
                     <option>决赛队伍</option>
                 </select>
              </div>
            </form>
          </div>
          <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex justify-end gap-3">
            <button type="button" class="btn-admin-outline" @click="closeModal">取消</button>
            <button type="submit" class="btn-admin-primary" @click="closeModal">发布通知</button>
          </div>
        </div>

        <!-- 管理报名情况弹窗 -->
        <div v-if="activeModal === 'registration-modal'" class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-hidden flex flex-col slide-up-enter-active">
          <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
            <h3 class="text-lg font-bold text-gray-800">管理报名情况</h3>
            <button class="text-gray-400 hover:text-gray-700 transition-colors w-8 h-8 flex items-center justify-center rounded-full hover:bg-gray-200" @click="closeModal">
              <i class="fa fa-times text-lg"></i>
            </button>
          </div>
          <div class="p-6 overflow-y-auto">
             <div class="flex justify-between items-center mb-6">
               <div><p class="text-sm text-gray-500">共收到 <span class="font-bold text-admin-600 text-lg">28</span> 份报名申请</p></div>
               <div class="relative w-64">
                 <input type="text" placeholder="搜索队伍名称..." class="admin-input pl-10">
                 <i class="fa fa-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
               </div>
             </div>
             <div class="admin-table-container">
               <table class="admin-table">
                  <thead>
                    <tr>
                      <th scope="col">队伍名称</th>
                      <th scope="col">队长</th>
                      <th scope="col">提交时间</th>
                      <th scope="col">操作</th>
                    </tr>
                  </thead>
                  <tbody>
                     <!-- Mock data for registration modal -->
                     <tr>
                       <td><div class="text-sm font-bold text-gray-900">极客小队</div></td>
                       <td><div class="text-sm text-gray-500">王五</div></td>
                       <td><div class="text-sm text-gray-500">2023-04-12 10:30</div></td>
                       <td>
                         <div class="flex gap-3">
                           <button class="text-admin-600 hover:text-admin-800 font-medium text-xs">审核</button>
                           <button class="text-red-600 hover:text-red-800 font-medium text-xs">移除</button>
                         </div>
                       </td>
                     </tr>
                  </tbody>
               </table>
             </div>
          </div>
          <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex justify-end">
            <button type="button" class="btn-admin-outline" @click="closeModal">关闭</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const showPublishSection = ref(true)
const activeModal = ref(null)
const loading = ref(true)

const auditList = ref([])

onMounted(() => {
  setTimeout(() => {
    auditList.value = [
      { name: 'AI算法挑战赛', creator: '李老师', createTime: '2023-08-01', status: '待审核' },
      { name: '校园摄影大赛', creator: '张老师', createTime: '2023-07-28', status: '待审核' }
    ]
    loading.value = false
  }, 800)
})

const openModal = (modalName) => {
  activeModal.value = modalName
}

const closeModal = () => {
  activeModal.value = null
}

const viewDetails = (item) => {
  console.log('View details', item)
}

const approveItem = (item) => {
  console.log('Approve item', item)
}

const rejectItem = (item) => {
  console.log('Reject item', item)
}
</script>

<style scoped lang="scss">
.fade-in {
  animation: fadeIn 0.5s ease-in-out backwards;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.slide-up-enter-active {
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
</style>
