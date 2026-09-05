<template>
  <div class="admin-page-container">

    <div class="grid grid-cols-4 gap-6 mb-6">
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">待验证岗位</p>
              <p class="text-3xl font-bold text-orange-500 mt-2">{{ pendingJobs }}</p>
            </div>
            <div class="w-12 h-12 rounded-full bg-orange-100 flex items-center justify-center">
              <svg class="w-6 h-6 text-orange-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">已发布岗位</p>
              <p class="text-3xl font-bold text-green-500 mt-2">{{ publishedJobs }}</p>
            </div>
            <div class="w-12 h-12 rounded-full bg-green-100 flex items-center justify-center">
              <svg class="w-6 h-6 text-green-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">待修正证据</p>
              <p class="text-3xl font-bold text-red-500 mt-2">{{ rejectedJobs }}</p>
            </div>
            <div class="w-12 h-12 rounded-full bg-red-100 flex items-center justify-center">
              <svg class="w-6 h-6 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 14l2-2m0 0l2-2m-6 8l6-6m-6 6l6-6"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">已归档岗位</p>
              <p class="text-3xl font-bold text-gray-500 mt-2">{{ offlineJobs }}</p>
            </div>
            <div class="w-12 h-12 rounded-full bg-gray-100 flex items-center justify-center">
              <svg class="w-6 h-6 text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636"></path>
              </svg>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="admin-card">
      <div class="admin-card-header flex items-center justify-between flex-wrap gap-4">
        <h3 class="text-lg font-bold text-gray-800">岗位发现与证据列表</h3>
        <div class="flex items-center gap-3 flex-wrap">
          <div class="relative">
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索岗位、能力或公司..."
              class="admin-input pl-10 w-64"
              style="padding-left: 40px;"
            >
            <span class="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" style="left: 12px;">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"></path>
              </svg>
            </span>
          </div>
          <div class="relative">
            <select
              v-model="activeCategory"
              class="admin-input w-48 appearance-none cursor-pointer"
            >
              <option value="">全部类别</option>
              <option v-for="category in categories" :key="category" :value="category">
                {{ category }}
              </option>
            </select>
            <span class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
              </svg>
            </span>
          </div>
          <div class="flex gap-2">
            <button 
              :class="['status-btn', activeStatus === '' ? 'active' : '']"
              @click="activeStatus = ''"
            >
              全部
            </button>
            <button 
              :class="['status-btn', activeStatus === 'pending' ? 'active' : '']"
              @click="activeStatus = 'pending'"
            >
              待审核
            </button>
            <button 
              :class="['status-btn', activeStatus === 'published' ? 'active' : '']"
              @click="activeStatus = 'published'"
            >
              已发布
            </button>
            <button 
              :class="['status-btn', activeStatus === 'rejected' ? 'active' : '']"
              @click="activeStatus = 'rejected'"
            >
              已驳回
            </button>
            <button 
              :class="['status-btn', activeStatus === 'offline' ? 'active' : '']"
              @click="activeStatus = 'offline'"
            >
              已下架
            </button>
            <button 
              :class="['status-btn', activeStatus === 'expired' ? 'active' : '']"
              @click="activeStatus = 'expired'"
            >
              已过期
            </button>
          </div>
          <div class="relative date-filter-container">
            <button 
              :class="['status-btn', sortOrder !== '' || dateRange !== '' ? 'active' : '']"
              @click="showDateMenu = !showDateMenu"
            >
              <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" :d="sortOrder === 'desc' ? 'M19 14l-7 7m0 0l-7-7m7 7V3' : 'M5 10l7-7m0 0l7 7m-7-7v18'"></path>
              </svg>
              {{ sortOrder === 'desc' ? '最新优先' : sortOrder === 'asc' ? '最早优先' : dateRange ? dateRangeLabels[dateRange] : '按日期筛选' }}
            </button>
            <div v-if="showDateMenu" class="date-filter-menu">
              <div class="menu-section">
                <p class="menu-title">排序方式</p>
                <button 
                  :class="['menu-item', sortOrder === 'desc' ? 'active' : '']"
                  @click="setSortOrder('desc')"
                >
                  <svg class="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 14l-7 7m0 0l-7-7m7 7V3"></path>
                  </svg>
                  最新优先
                </button>
                <button 
                  :class="['menu-item', sortOrder === 'asc' ? 'active' : '']"
                  @click="setSortOrder('asc')"
                >
                  <svg class="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 10l7-7m0 0l7 7m-7-7v18"></path>
                  </svg>
                  最早优先
                </button>
                <button 
                  :class="['menu-item', sortOrder === '' && dateRange === '' ? 'active' : '']"
                  @click="setSortOrder('')"
                >
                  <svg class="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                  </svg>
                  取消排序
                </button>
              </div>
              <div class="menu-divider"></div>
              <div class="menu-section">
                <p class="menu-title">时间范围</p>
                <button 
                  v-for="(label, key) in dateRangeLabels"
                  :key="key"
                  :class="['menu-item', dateRange === key ? 'active' : '']"
                  @click="setDateRange(key)"
                >
                  <svg class="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
                  </svg>
                  {{ label }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="admin-card-body p-6">
        <div v-if="filteredJobs.length === 0" class="p-12 text-center">
          <svg class="w-16 h-16 text-gray-300 mx-auto" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
          </svg>
          <p class="text-gray-500 mt-4">暂无数据</p>
        </div>

        <div v-else class="job-list grid grid-cols-1 gap-4">
          <div 
            v-for="(job, index) in paginatedJobs" 
            :key="job.id" 
            :class="['job-card', index % 2 === 0 ? 'job-card--odd' : 'job-card--even']"
            @click="viewDetail(job)"
          >
            <div class="flex items-start justify-between">
              <div class="flex-1">
                <div class="flex items-center gap-3">
                  <h4 class="text-lg font-bold text-gray-800">{{ job.title }}</h4>
                  <span :class="['admin-badge', getStatusClass(job.status)]">
                    {{ getStatusLabel(job.status) }}
                  </span>
                </div>
                <div class="flex items-center gap-4 mt-2 text-gray-500 text-sm">
                  <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path></svg>{{ job.company }}</span>
                  <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z"></path></svg>{{ job.location }}</span>
                  <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"></path></svg>{{ job.salary }}</span>
                </div>
                <div class="flex items-center gap-4 mt-2 text-gray-400 text-xs">
                  <span><svg class="w-3 h-3 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>发现日期：{{ job.discoveryDate }}</span>
                  <span><svg class="w-3 h-3 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>{{ job.publishDate }}</span>
                </div>
                <div class="flex flex-wrap gap-2 mt-3">
                  <span 
                    v-for="tag in job.tags" 
                    :key="tag"
                    class="admin-badge bg-blue-50 text-blue-600"
                  >
                    {{ tag }}
                  </span>
                </div>
              </div>
              <div class="flex flex-col gap-2 ml-6" @click.stop>
                <!-- 查看详情按钮 -->
                <button 
                  class="btn-admin-outline"
                  @click="viewDetail(job)"
                >
                  <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                  </svg>
                  查看详情
                </button>

                <!-- 待审核状态按钮 -->
                <template v-if="['pending', 'pending_review', 'review_pending'].includes(job.status)">
                  <button 
                    class="btn-admin-primary text-sm px-3 py-1.5"
                    @click="openEditModal(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
                    </svg>
                    编辑
                  </button>
                  <button 
                    class="btn-admin-success text-sm px-3 py-1.5"
                    @click="approveJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
                    </svg>
                    通过
                  </button>
                  <button 
                    class="btn-admin-secondary text-sm px-3 py-1.5"
                    @click="rejectJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                    </svg>
                    驳回
                  </button>
                  <button 
                    class="btn-admin-outline text-sm px-3 py-1.5"
                    @click="deleteJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                    </svg>
                    删除
                  </button>
                </template>

                <!-- 已发布状态按钮 -->
                <template v-if="['published', 'approved', 'online', 'active'].includes(job.status)">
                  <button 
                    class="btn-admin-primary text-sm px-3 py-1.5"
                    @click="openEditModal(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
                    </svg>
                    编辑
                  </button>
                  <button 
                    class="btn-admin-outline text-sm px-3 py-1.5"
                    @click="offlineJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636"></path>
                    </svg>
                    下架
                  </button>
                </template>

                <!-- 已驳回状态按钮 -->
                <template v-if="job.status === 'rejected'">
                  <button 
                    class="btn-admin-primary text-sm px-3 py-1.5"
                    @click="republishJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
                    </svg>
                    重新提交
                  </button>
                  <button 
                    class="btn-admin-outline text-sm px-3 py-1.5"
                    @click="deleteJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                    </svg>
                    删除
                  </button>
                </template>

                <!-- 已下架状态按钮 -->
                <template v-if="job.status === 'offline'">
                  <button 
                    class="btn-admin-primary text-sm px-3 py-1.5"
                    @click="republishJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
                    </svg>
                    重新发布
                  </button>
                  <button 
                    class="btn-admin-outline text-sm px-3 py-1.5"
                    @click="deleteJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                    </svg>
                    删除
                  </button>
                </template>

                <!-- 已过期状态按钮 -->
                <template v-if="job.status === 'expired'">
                  <button 
                    class="btn-admin-primary text-sm px-3 py-1.5"
                    @click="republishJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
                    </svg>
                    续期/重发
                  </button>
                  <button 
                    class="btn-admin-outline text-sm px-3 py-1.5"
                    @click="deleteJob(job)"
                  >
                    <svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                    </svg>
                    删除
                  </button>
                </template>
              </div>
            </div>
          </div>
        </div>

        <div v-if="filteredJobs.length > 0" class="flex items-center justify-between px-6 py-4 border-t border-gray-100 bg-gray-50/50">
          <div class="text-sm text-gray-500">显示 {{ (currentPage - 1) * pageSize + 1 }} 至 {{ Math.min(currentPage * pageSize, filteredJobs.length) }} 条，共 {{ filteredJobs.length }} 条</div>
          <div class="flex items-center gap-2">
            <button 
              class="pagination-btn" 
              :disabled="currentPage === 1"
              @click="currentPage--"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
              </svg>
            </button>
            <button 
              v-for="page in visiblePages" 
              :key="page"
              :class="['pagination-btn', currentPage === page ? 'active' : '']"
              @click="currentPage = page"
            >
              {{ page }}
            </button>
            <button 
              class="pagination-btn" 
              :disabled="currentPage === totalPages"
              @click="currentPage++"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"></path>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      title="岗位详情"
      v-model="detailModalVisible"
      width="700px"
    >
      <div v-if="selectedJob" class="space-y-6">
        <div class="flex items-start justify-between">
          <div>
            <h3 class="text-xl font-bold text-gray-800">{{ selectedJob.title }}</h3>
            <p class="text-gray-500 mt-1">{{ selectedJob.industry || "未标注行业" }}</p>
          </div>
          <span :class="['admin-badge', getStatusClass(selectedJob.status)]">
            {{ getStatusLabel(selectedJob.status) }}
          </span>
        </div>

        <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500">
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 13a5 5 0 007.54.54l3-3a5 5 0 00-7.07-7.07l-1.72 1.71M14 11a5 5 0 00-7.54-.54l-3 3a5 5 0 007.07 7.07l1.71-1.71"></path></svg>数据来源：{{ evidenceRows.length }} 个</span>
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path></svg>覆盖公司：{{ selectedJob.companyCount || 0 }} 家</span>
        </div>

        <div class="evidence-list-wrap">
          <div v-if="evidenceRows.length" class="evidence-list">
            <div v-for="evidence in visibleEvidenceRows" :key="evidence.id" class="evidence-line">
              <div class="evidence-meta-line">
                <span v-if="evidence.company" class="evidence-meta" :title="evidence.company">
                  <svg class="evidence-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path></svg>{{ evidence.company }}
                </span>
                <span class="evidence-meta">
                  <i class="fa fa-money"></i>薪资：{{ evidence.salary || "未披露" }}
                </span>
                <span class="evidence-meta">
                  <i class="fa fa-calendar"></i>发布时间：{{ formatDateValue(evidence.publishDate) || "-" }}
                </span>
                <span class="evidence-meta">
                  <svg class="evidence-icon" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>发现日期：{{ formatDateValue(evidence.discoveredAt || evidence.lastDiscoveredAt) || "-" }}
                </span>
              </div>
              <div class="evidence-source-line">
                <i class="fa fa-link"></i>
                <span>来源：</span>
                <a
                  v-if="evidence.sourceUrl"
                  :href="normalizeExternalUrl(evidence.sourceUrl)"
                  target="_blank"
                  rel="noreferrer"
                  class="source-link"
                >
                  {{ evidence.source || "查看原链接" }}
                </a>
                <span v-else>{{ evidence.source || "未标注来源" }}</span>
              </div>
            </div>
            <button
              v-if="evidenceRows.length > 3"
              class="source-toggle-btn"
              @click="sourceExpanded = !sourceExpanded"
            >
              {{ sourceExpanded ? "收起" : `展开其余 ${evidenceRows.length - 3} 条证据` }}
            </button>
          </div>
          <p v-else class="text-sm text-gray-500">暂无来源证据</p>
        </div>

        <div class="border-t border-gray-200 pt-4">
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.43 4.398a1 1 0 00.95.69h4.624c.969 0 1.371 1.24.588 1.81l-3.741 2.718a1 1 0 00-.364 1.118l1.43 4.398c.3.921-.755 1.688-1.539 1.118l-3.741-2.718a1 1 0 00-1.176 0l-3.741 2.718c-.784.57-1.838-.197-1.539-1.118l1.43-4.398a1 1 0 00-.364-1.118L3.457 9.825c-.783-.57-.38-1.81.588-1.81H8.67a1 1 0 00.95-.69l1.43-4.398z"></path>
            </svg>
            岗位潜力
          </h4>
          <p class="emerging-score">{{ formatEmergingScore(selectedJob.emergingScore) }}</p>
        </div>

        <div class="border-t border-gray-200 pt-4">
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
            </svg>
            JD (岗位职责)
          </h4>
          <div v-if="formatJdLines(selectedJob.jd).length > 0" class="text-gray-600 leading-relaxed space-y-2 list-none p-0 m-0">
            <div v-for="(line, idx) in formatJdLines(selectedJob.jd)" :key="idx">
              {{ line }}
            </div>
          </div>
          <p v-else class="text-gray-600 leading-relaxed">-</p>
        </div>

        <div>
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21a4 4 0 01-4-4V5a2 2 0 012-2h4a2 2 0 012 2v12a4 4 0 01-4 4zm0 0h12a2 2 0 002-2v-4a2 2 0 00-2-2h-2.343M11 7.343l1.657-1.657a2 2 0 012.828 0l2.829 2.829a2 2 0 010 2.828l-8.486 8.485M7 17h.01"></path>
            </svg>
            技能标签
          </h4>
          <div class="flex flex-wrap gap-2">
            <span
              v-for="tag in selectedJob.tags"
              :key="tag"
              class="admin-badge bg-blue-100 text-blue-700"
            >
              {{ tag }}
            </span>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      :title="isEdit ? '编辑聚类岗位信息' : '新增岗位信息'"
      v-model="editModalVisible"
      width="700px"
    >
      <div class="p-6">
        <el-form :model="formData" label-width="120px" class="space-y-4">
          <el-form-item label="岗位名称" required>
            <el-input 
              v-model="formData.title" 
              placeholder="请输入岗位名称"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="覆盖公司">
            <el-input 
              v-model="formData.company" 
              placeholder="由证据来源统计"
              class="w-full"
              disabled
            />
          </el-form-item>
          <el-form-item label="行业领域">
            <el-input 
              v-model="formData.location" 
              placeholder="请输入行业领域"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="聚类置信度">
            <el-input 
              v-model="formData.salary" 
              placeholder="由聚类结果计算"
              class="w-full"
              disabled
            />
          </el-form-item>
          <el-form-item label="发现日期" required>
            <el-date-picker 
              v-model="formData.discoveryDate" 
              type="date"
              placeholder="选择发现日期"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="发布日期" required>
            <el-date-picker 
              v-model="formData.publishDate" 
              type="date"
              placeholder="选择发布日期"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="数据来源">
            <el-input 
              v-model="formData.source" 
              placeholder="由证据来源统计"
              class="w-full"
              disabled
            />
          </el-form-item>
          <el-form-item label="新兴度分数">
            <el-input 
              v-model="formData.emergingScore" 
              placeholder="请输入新兴度分数"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="岗位职责">
            <el-input 
              v-model="formData.jd" 
              type="textarea"
              placeholder="请输入岗位职责"
              :rows="4"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="技能标签">
            <el-input 
              v-model="formData.tagsText" 
              placeholder="请输入技能标签，用逗号分隔"
              class="w-full"
            />
          </el-form-item>
        </el-form>
        <div class="flex justify-end gap-3 mt-6">
          <button class="btn-admin-outline" @click="editModalVisible = false">取消</button>
          <button class="btn-admin-primary" @click="saveJob">保存</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from "vue";
import { ElMessage, ElDialog, ElForm, ElFormItem, ElInput, ElDatePicker } from "element-plus";
import {
  listEmergingPosition,
  getEmergingPosition,
  updateEmergingPosition,
  updateEmergingPositionStatus,
  delEmergingPosition,
  getEmergingPositionStatistics
} from "@/api/system/position";

const searchKeyword = ref("");
const activeStatus = ref("");
const activeCategory = ref("");
const sortOrder = ref("");
const dateRange = ref("");
const showDateMenu = ref(false);
const detailModalVisible = ref(false);
const editModalVisible = ref(false);
const isEdit = ref(false);
const selectedJob = ref(null);
const sourceExpanded = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const dateRangeLabels = {
  "": "全部时间",
  "today": "今天",
  "week": "近一周",
  "month": "近一个月",
  "quarter": "近三个月"
};

const categoryOptions = [
  "AI/机器学习",
  "前端开发",
  "后端开发",
  "云计算/大数据",
  "数据分析",
  "产品经理",
  "测试开发",
  "运维/DevOps"
];

const categoryRules = [
  { category: "AI/机器学习", keywords: ["人工智能", "AI", "算法", "机器学习", "深度学习", "大模型", "自然语言", "计算机视觉"] },
  { category: "前端开发", keywords: ["前端", "web开发", "网页", "vue", "react", "javascript", "typescript"] },
  { category: "后端开发", keywords: ["后端", "服务端", "java", "python开发", "go开发", "node.js", "接口开发"] },
  { category: "云计算/大数据", keywords: ["云计算", "大数据", "数据工程", "数据仓库", "hadoop", "spark", "kubernetes", "k8s"] },
  { category: "数据分析", keywords: ["数据分析", "商业分析", "经营分析", "数据挖掘", "数据可视化"] },
  { category: "产品经理", keywords: ["产品经理", "产品设计", "产品运营"] },
  { category: "测试开发", keywords: ["测试开发", "软件测试", "自动化测试", "质量保证", "qa"] },
  { category: "运维/DevOps", keywords: ["运维", "devops", "开发运维", "系统管理员", "网络工程"] }
];

const formData = ref({
  id: null,
  title: "",
  company: "",
  location: "",
  salary: "",
  status: "pending",
  discoveryDate: "",
  publishDate: "",
  source: "",
  introduction: "",
  jd: "",
  requirementsText: "",
  companyIntro: "",
  emergingScore: "",
  tagsText: ""
});

const jobs = ref([]);
const statistics = ref({
  pending: 0,
  published: 0,
  rejected: 0,
  offline: 0
});

const categories = computed(() => {
  const values = new Set(categoryOptions);
  jobs.value.forEach((job) => {
    if (job.category) values.add(job.category);
  });
  return Array.from(values);
});

const statusAliasMap = {
  pending_review: "pending",
  review_pending: "pending",
  "待审核": "pending",
  approved: "published",
  online: "published",
  active: "published",
  "已发布": "published",
  "已驳回": "rejected",
  "审核驳回": "rejected",
  "已下架": "offline",
  "已过期": "expired",
  "已删除": "deleted"
};

const normalizeStatus = (status) => statusAliasMap[status] || status || "pending";

const formatDateValue = (value, withTime = false) => {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  const pad = (num) => String(num).padStart(2, "0");
  const datePart = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
  if (!withTime) {
    return datePart;
  }
  return `${datePart} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
};

const toBackendDateTime = (value) => {
  if (!value) return "";
  if (typeof value === "string") {
    const trimmed = value.trim();
    if (/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) {
      return `${trimmed} 00:00:00`;
    }
    if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(trimmed)) {
      return trimmed;
    }
  }
  return formatDateValue(value, true);
};

const parseRequirements = (requirements) => {
  if (!requirements) return [];
  if (Array.isArray(requirements)) return requirements.filter(Boolean);
  if (typeof requirements === "string") {
    try {
      const parsed = JSON.parse(requirements);
      return Array.isArray(parsed) ? parsed.filter(Boolean) : [];
    } catch (error) {
      return requirements
        .split(/\r?\n|;/)
        .map((item) => item.trim())
        .filter(Boolean);
    }
  }
  return [];
};

const cleanListItem = (value) => {
  return String(value ?? "")
    .trim()
    .replace(/^[\s[\]"'“”‘’]+|[\s[\]"'“”‘’]+$/g, "")
    .trim();
};

const cleanJdText = (value) => {
  return String(value ?? "")
    .replace(/\\r\\n|\\n|\\r/g, " ")
    .replace(/\\([\-_*[\]()#+.!>])/g, "$1")
    .replace(/\*\*([^*]+)\*\*/g, "$1")
    .replace(/\s+/g, " ")
    .trim();
};

const formatJdLines = (value) => {
  const text = cleanJdText(value);
  if (!text) return [];
  const normalized = text
    .replace(/(^|[\s。；;！？!?])((?:(?:[1-9]|1\d|20)[，,、.．)）]|[（(](?:[1-9]|1\d|20)[)）]|[一二三四五六七八九十]+、)\s*)/gu,
      (_, boundary, marker) => `${boundary.trim()}\n${marker}`)
    .replace(/\s{2,}/g, " ");
  const lines = normalized
    .split(/\n+/)
    .map(s => s.trim())
    .filter(Boolean);
  if (lines.length > 1) return lines;
  const fallbackRegex = /(?=\d+[，,、.．)）])/g;
  const parts = normalized.split(fallbackRegex).map(s => s.trim()).filter(Boolean);
  return parts.length > 1 ? parts : [normalized];
};

const normalizeExternalUrl = (url) => {
  const value = String(url ?? "").trim();
  if (!value) return "";
  if (/^https?:\/\//i.test(value)) return value;
  return `https://${value}`;
};

const getSourceHref = (job) =>
  normalizeExternalUrl(
    job?.sourceUrl ||
      job?.source_url ||
      job?.originalUrl ||
      job?.detailUrl ||
      job?.positionUrl ||
      job?.jobUrl ||
      job?.url,
  );

const evidenceRows = computed(() => selectedJob.value?.evidences || []);
const visibleEvidenceRows = computed(() =>
  sourceExpanded.value ? evidenceRows.value : evidenceRows.value.slice(0, 3)
);

const formatEmergingScore = (score) => {
  const value = String(score ?? "").trim();
  return value ? `${value} 分` : "-";
};

const parseTags = (tags, job) => {
  if (Array.isArray(tags)) {
    return tags.map(cleanListItem).filter(Boolean);
  }
  if (typeof tags === "string" && tags.trim()) {
    try {
      const parsed = JSON.parse(tags);
      if (Array.isArray(parsed)) {
        return parsed.map(cleanListItem).filter(Boolean);
      }
    } catch (error) {
      // Not JSON, fall through to delimiter parsing.
    }

    return tags
      .replace(/^\s*\[|\]\s*$/g, "")
      .split(/,|，|;|；|、|\r?\n/)
      .map(cleanListItem)
      .filter(Boolean);
  }
  return [job.department, job.sourceType].map(cleanListItem).filter(Boolean);
};

const getJobCategory = (job) => {
  const rawCategory = String(
    job?.category || job?.industry || job?.categoryName || "",
  ).trim();
  const text = [
    job?.title,
    rawCategory,
    job?.source,
    Array.isArray(job?.tags) ? job.tags.join(" ") : job?.tags,
  ]
    .filter(Boolean)
    .join(" ")
    .toLowerCase();

  const exact = categoryOptions.find((category) =>
    rawCategory.toLowerCase() === category.toLowerCase(),
  );
  if (exact) return exact;

  const matched = categoryRules.find((rule) =>
    rule.keywords.some((keyword) => text.includes(keyword.toLowerCase())),
  );
  return matched?.category || rawCategory || "其他";
};

const buildSalary = (job) => {
  if (job.mergedJobCount || job.companyCount) {
    const confidence = Number(job.qualityScore);
    return `${Number.isFinite(confidence) ? Math.round(confidence) : 0}% 置信度`;
  }
  if (job.salary) return job.salary;
  if (job.salaryMin || job.salaryMax) {
    const unit = job.salaryUnit || "";
    if (job.salaryMin && job.salaryMax) {
      return `${job.salaryMin}-${job.salaryMax}${unit}`;
    }
    return `${job.salaryMin || job.salaryMax}${unit}`;
  }
  return "面议";
};

const normalizeJob = (job) => {
  const discoverySource = job.discoveryDate || job.createTime || job.createdAt || job.publishDate;
  const publishSource = job.publishDate || job.createdAt || job.createTime || "";

  return {
    ...job,
    title: job.title || job.titleNormalized || "-",
    company: job.company || job.companyNormalized || `${job.companyCount || 0} 家公司`,
    location: job.location || job.locationNormalized || job.industry || "-",
    salary: buildSalary(job),
    status: normalizeStatus(job.status),
    source: job.source || job.sourceName || job.sourceType || job.sourceUrl || "",
    sourceUrl:
      job.sourceUrl ||
      job.source_url ||
      job.originalUrl ||
      job.detailUrl ||
      job.positionUrl ||
      job.jobUrl ||
      job.url ||
      "",
    category: getJobCategory(job),
    introduction: job.introduction || job.jd || "",
    companyIntro: job.companyIntro || "",
    requirements: parseRequirements(job.requirements),
    tags: parseTags(job.tags, job),
    discoveryDate: formatDateValue(discoverySource),
    publishDate: formatDateValue(publishSource),
    createTime: formatDateValue(job.createTime || job.createdAt, true),
    updateTime: formatDateValue(job.updateTime || job.updatedAt, true)
  };
};

const summarizeJobs = (list) => list.reduce((summary, job) => {
  const status = normalizeStatus(job.status);
  if (summary[status] !== undefined) {
    summary[status] += 1;
  }
  return summary;
}, {
  pending: 0,
  published: 0,
  rejected: 0,
  offline: 0,
  expired: 0,
  deleted: 0
});

const getList = async () => {
  try {
    const res = await listEmergingPosition({ pageNum: 1, pageSize: 100 });
    console.log("岗位列表响应:", res);
    const dataList = res.rows || res.data || [];
    console.log("原始数据列表:", dataList);
    console.log("原始数据数量:", dataList.length);
    
    jobs.value = dataList.map(job => {
      console.log("处理岗位:", job.title, "状态:", job.status);
      return normalizeJob(job);
    });
    
    total.value = res.total || jobs.value.length;
    console.log("处理后的岗位数据:", jobs.value);
    console.log("岗位数量:", jobs.value.length);
    console.log("已下架岗位:", jobs.value.filter(j => j.status === 'offline'));
  } catch (error) {
    console.error("获取岗位列表失败:", error);
  }
};

const getStatistics = async () => {
  try {
    const res = await getEmergingPositionStatistics();
    console.log("统计数据响应:", res);
    statistics.value = res.data || res;
  } catch (error) {
    console.error("获取统计数据失败:", error);
  }
};

const filteredJobs = computed(() => {
  let result = [...jobs.value];
  
  console.log("过滤前岗位数量:", result.length);
  console.log("当前搜索关键词:", searchKeyword.value);
  console.log("当前状态过滤:", activeStatus.value);
  console.log("当前类别过滤:", activeCategory.value);
  console.log("当前日期范围:", dateRange.value);
  
  result = result.filter((job) => {
    const matchKeyword = !searchKeyword.value ||
      job.title.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
      job.company.toLowerCase().includes(searchKeyword.value.toLowerCase());
    const matchStatus = !activeStatus.value || normalizeStatus(job.status) === activeStatus.value;
    const matchCategory = !activeCategory.value || job.category === activeCategory.value;
    const matchDateRange = checkDateRange(job.discoveryDate);
    
    console.log(`岗位 ${job.title} 过滤结果:`, { matchKeyword, matchStatus, matchCategory, matchDateRange, status: job.status });
    
    return matchKeyword && matchStatus && matchCategory && matchDateRange;
  });

  console.log("过滤后岗位数量:", result.length);

  if (sortOrder.value) {
    result.sort((a, b) => {
      const dateA = getJobTimestamp(a);
      const dateB = getJobTimestamp(b);
      if (dateA === dateB) return Number(b.id || 0) - Number(a.id || 0);
      return sortOrder.value === 'desc' ? dateB - dateA : dateA - dateB;
    });
  }
  
  return result;
});

const checkDateRange = (dateStr) => {
  if (!dateRange.value) return true;
  
  const jobDate = new Date(dateStr);
  if (Number.isNaN(jobDate.getTime())) return false;
  const now = new Date();
  now.setHours(0, 0, 0, 0);
  
  switch (dateRange.value) {
    case 'today':
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      return jobDate >= today;
    case 'week':
      const weekAgo = new Date(now);
      weekAgo.setDate(weekAgo.getDate() - 7);
      return jobDate >= weekAgo;
    case 'month':
      const monthAgo = new Date(now);
      monthAgo.setMonth(monthAgo.getMonth() - 1);
      return jobDate >= monthAgo;
    case 'quarter':
      const quarterAgo = new Date(now);
      quarterAgo.setMonth(quarterAgo.getMonth() - 3);
      return jobDate >= quarterAgo;
    default:
      return true;
  }
};

const getJobTimestamp = (job) => {
  const values = [
    job?.discoveryDate,
    job?.publishDate,
    job?.createTime,
    job?.updateTime,
  ];
  for (const value of values) {
    const timestamp = value ? new Date(value).getTime() : NaN;
    if (!Number.isNaN(timestamp)) return timestamp;
  }
  return 0;
};

const totalPages = computed(() => Math.ceil(filteredJobs.value.length / pageSize.value));

const paginatedJobs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredJobs.value.slice(start, end);
});

const visiblePages = computed(() => {
  const pages = [];
  const total = totalPages.value;
  const current = currentPage.value;
  
  if (total <= 7) {
    for (let i = 1; i <= total; i++) pages.push(i);
  } else {
    if (current <= 3) {
      for (let i = 1; i <= 5; i++) pages.push(i);
      pages.push('...');
      pages.push(total);
    } else if (current >= total - 2) {
      pages.push(1);
      pages.push('...');
      for (let i = total - 4; i <= total; i++) pages.push(i);
    } else {
      pages.push(1);
      pages.push('...');
      for (let i = current - 1; i <= current + 1; i++) pages.push(i);
      pages.push('...');
      pages.push(total);
    }
  }
  
  return pages;
});

const pendingJobs = computed(() => statistics.value.pending || 0);
const publishedJobs = computed(() => statistics.value.published || 0);
const rejectedJobs = computed(() => statistics.value.rejected || 0);
const offlineJobs = computed(() => statistics.value.offline || 0);
const expiredJobs = computed(() => statistics.value.expired || 0);
const deletedJobs = computed(() => statistics.value.deleted || 0);

const getStatusLabel = (status) => {
  const labels = {
    pending: "待审核",
    published: "已发布",
    rejected: "已驳回",
    offline: "已下架",
    expired: "已过期",
    deleted: "已删除"
  };
  return labels[normalizeStatus(status)] || status;
};

const getStatusClass = (status) => {
  const classes = {
    pending: "bg-orange-100 text-orange-700",
    published: "bg-green-100 text-green-700",
    rejected: "bg-red-100 text-red-700",
    offline: "bg-gray-100 text-gray-600",
    expired: "bg-yellow-100 text-yellow-700",
    deleted: "bg-gray-200 text-gray-500"
  };
  return classes[normalizeStatus(status)] || "bg-gray-100 text-gray-600";
};

const setSortOrder = (order) => {
  sortOrder.value = order;
  showDateMenu.value = false;
  currentPage.value = 1;
};

const setDateRange = (range) => {
  dateRange.value = dateRange.value === range ? '' : range;
  showDateMenu.value = false;
  currentPage.value = 1;
};

watch([searchKeyword, activeStatus, activeCategory], () => {
  currentPage.value = 1;
});

const viewDetail = async (job) => {
  selectedJob.value = job;
  sourceExpanded.value = false;
  detailModalVisible.value = true;
  try {
    const res = await getEmergingPosition(job.id);
    selectedJob.value = normalizeJob(res.data || res);
  } catch (error) {
    ElMessage.error("获取岗位详情失败");
  }
};

const openEditModal = (job) => {
  isEdit.value = true;
  formData.value = {
    id: job.id,
    title: job.title,
    company: job.company,
    location: job.industry || job.location,
    salary: job.salary,
    status: job.status,
    discoveryDate: job.discoveryDate,
    publishDate: job.publishDate,
    source: job.source,
    introduction: job.introduction,
    jd: job.jd,
    requirementsText: job.requirements.join("\n"),
    companyIntro: job.companyIntro,
    emergingScore: job.emergingScore ?? "",
    tagsText: job.tags.join(",")
  };
  editModalVisible.value = true;
};

const saveJob = async () => {
  if (!formData.value.title) {
    ElMessage.warning("请填写岗位名称");
    return;
  }
  
  const jobData = {
    ...formData.value,
    industry: formData.value.location,
    discoveryDate: toBackendDateTime(formData.value.discoveryDate),
    publishDate: toBackendDateTime(formData.value.publishDate),
    requirements: JSON.stringify(formData.value.requirementsText.split("\n").filter(r => r.trim())),
    tags: formData.value.tagsText.split(",").map(t => t.trim()).filter(t => t).join(",")
  };
  
  try {
    if (isEdit.value) {
      await updateEmergingPosition(jobData);
      ElMessage.success("岗位信息编辑成功");
    } else {
      ElMessage.warning("新兴岗位由聚类任务生成，暂不支持手动新增");
      return;
    }
    editModalVisible.value = false;
    getList();
    getStatistics();
  } catch (error) {
    ElMessage.error(isEdit.value ? "编辑失败" : "添加失败");
  }
};

const updateJobStatus = async (job, newStatus, message) => {
  try {
    await updateEmergingPositionStatus(job.id, newStatus);
    // Mock 企业端与管理端共用浏览器状态，确保岗位只在审核通过后展示。
    if (typeof window !== "undefined" && job.id) {
      window.localStorage.setItem(`job-platform:position-status:${job.id}`, newStatus);
    }
    ElMessage.success(message);
    getList();
    getStatistics();
  } catch (error) {
    ElMessage.error("操作失败");
  }
};

const approveJob = (job) => {
  updateJobStatus(job, "published", "审核通过");
};

const rejectJob = (job) => {
  updateJobStatus(job, "rejected", "已驳回");
};

const offlineJob = (job) => {
  updateJobStatus(job, "offline", "已下架");
};

const republishJob = (job) => {
  updateJobStatus(job, "pending", "已重新提交审核");
};

const reactivateJob = (job) => {
  updateJobStatus(job, "pending", "已重新激活");
};

const deleteJob = async (job) => {
  if (confirm(`确定要删除岗位 "${job.title}" 吗？`)) {
    try {
      await delEmergingPosition(job.id);
      ElMessage.success("已删除");
      getList();
      getStatistics();
    } catch (error) {
      ElMessage.error("删除失败");
    }
  }
};

const withdrawJob = (job) => {
  job.status = "pending";
  ElMessage.info("已撤回修改");
};

const handleClickOutside = (event) => {
  const dateFilterContainer = document.querySelector('.date-filter-container');
  if (dateFilterContainer && !dateFilterContainer.contains(event.target)) {
    showDateMenu.value = false;
  }
};

onMounted(() => {
  getList();
  getStatistics();
  document.addEventListener('click', handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});
</script>

<style scoped>
.admin-page-container {
  @apply space-y-6;
}

.admin-card {
  @apply bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden;
}

.admin-card-header {
  @apply px-6 py-4 border-b border-gray-100;
}

.admin-card-body {
  @apply p-6;
}

.admin-badge {
  @apply inline-flex items-center px-2.5 py-1 rounded-full text-xs font-medium;
}

.source-link {
  color: #2563eb;
  text-decoration: none;
}

.source-link:hover {
  text-decoration: underline;
}

.evidence-list-wrap {
  padding: 2px 0 6px;
}

.evidence-list {
  display: grid;
  gap: 0;
}

.evidence-line {
  padding: 12px 0;
  border-bottom: 1px solid #eef2f7;
  font-size: 14px;
}

.evidence-line:first-child {
  padding-top: 2px;
}

.evidence-meta-line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 9px 22px;
}

.evidence-meta {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #64748b;
  white-space: nowrap;
}

.evidence-meta i,
.evidence-source-line i {
  width: 15px;
  color: #64748b;
  text-align: center;
}

.evidence-icon {
  width: 15px;
  height: 15px;
  flex: none;
  color: #64748b;
}

.evidence-source-line {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
  color: #64748b;
}

.source-toggle-btn {
  justify-self: start;
  margin-top: 10px;
  padding: 0;
  border: none;
  background: transparent;
  color: #2563eb;
  font-size: 13px;
  font-weight: 600;
}

.source-toggle-btn:hover {
  text-decoration: underline;
}

@media (max-width: 760px) {
  .evidence-meta-line {
    gap: 7px 14px;
  }
}

.emerging-score {
  display: inline-flex;
  align-items: baseline;
  margin: 0;
  padding: 8px 14px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 20px;
  font-weight: 800;
}

.btn-admin-primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
}

.btn-admin-primary:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.35);
}

.btn-admin-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #fff;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
}

.btn-admin-success:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.35);
}

.btn-admin-outline {
  background: #ffffff;
  color: #64748b;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.btn-admin-outline:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.btn-admin-secondary {
  background: #f1f5f9;
  color: #64748b;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  outline: none;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.btn-admin-secondary:hover {
  background: #e2e8f0;
  border-color: #cbd5e1;
  color: #475569;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.job-card {
  @apply p-5 border rounded-xl transition-all cursor-pointer;
  border-color: #dbe5f1;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.06), 0 2px 6px rgba(59, 130, 246, 0.05);
  transform: translateY(0);
}

.job-card--odd {
  background: linear-gradient(135deg, #ffffff 0%, #f4f8ff 100%);
}

.job-card--even {
  background: linear-gradient(135deg, #fcfeff 0%, #f1f8f6 100%);
}

.job-card:hover {
  border-color: #93c5fd;
  box-shadow: 0 18px 38px rgba(37, 99, 235, 0.14), 0 8px 18px rgba(15, 23, 42, 0.08);
  transform: translateY(-4px);
}

.status-btn {
  padding: 7px 14px;
  font-size: 13px;
  font-weight: 500;
  border-radius: 8px;
  cursor: pointer;
  border: none;
  outline: none;
  transition: all 0.3s ease;
  background: #f1f5f9;
  color: #64748b;
}

.status-btn:hover {
  background: #e2e8f0;
  color: #475569;
  transform: translateY(-0.5px);
}

.status-btn.active {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
}

.status-btn.active:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.admin-input {
  @apply w-full h-10 px-4 rounded-lg border border-gray-200 focus:border-blue-400 focus:ring-2 focus:ring-blue-100 outline-none transition-all;
}

.pagination-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 13px;
  font-weight: 500;
}

.pagination-btn:hover:not(:disabled) {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
  transform: translateY(-0.5px);
}

.pagination-btn.active {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  border-color: #2563eb;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.3);
}

.pagination-btn.active:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  transform: translateY(-0.5px);
}

.pagination-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.date-filter-container {
  position: relative;
}

.date-filter-menu {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  min-width: 200px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  border: none;
  z-index: 100;
  overflow: hidden;
  padding: 8px;
}

.menu-section {
  padding: 4px 0;
}

.menu-title {
  font-size: 11px;
  color: #94a3b8;
  padding: 8px 12px 6px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.menu-item {
  width: 100%;
  padding: 10px 12px;
  font-size: 13px;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-radius: 8px;
  border: none;
  background: transparent;
  font-weight: 500;
}

.menu-item:hover {
  background: #f1f5f9;
  color: #475569;
}

.menu-item.active {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(37, 99, 235, 0.1) 100%);
  color: #3b82f6;
  font-weight: 600;
}

.menu-item.active:hover {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15) 0%, rgba(37, 99, 235, 0.15) 100%);
}

.menu-divider {
  border-top: 1px solid #f1f5f9;
  margin: 4px 0;
}
</style>
