<template>
  <div class="admin-page-container">

    <div class="grid grid-cols-4 gap-6 mb-6">
      <div class="admin-card">
        <div class="admin-card-body">
          <div class="flex items-center justify-between">
            <div>
              <p class="text-gray-500 text-sm">待审核</p>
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
              <p class="text-gray-500 text-sm">已发布</p>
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
              <p class="text-gray-500 text-sm">已驳回</p>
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
              <p class="text-gray-500 text-sm">已下架</p>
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
        <h3 class="text-lg font-bold text-gray-800">岗位列表</h3>
        <div class="flex items-center gap-3 flex-wrap">
          <div class="relative">
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索岗位名称或公司..."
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

        <div v-else class="grid grid-cols-1 gap-4">
          <div 
            v-for="job in paginatedJobs" 
            :key="job.id" 
            class="job-card"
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
                  <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>{{ job.salary }}</span>
                </div>
                <div class="flex items-center gap-4 mt-2 text-gray-400 text-xs">
                  <span><svg class="w-3 h-3 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>发现日期：{{ job.discoveryDate }}</span>
                  <span><svg class="w-3 h-3 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>{{ job.publishDate }}</span>
                </div>
                <p class="text-gray-600 mt-3">{{ job.introduction }}</p>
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
              <div class="flex flex-col gap-2 ml-6">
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
                <template v-if="job.status === 'pending'">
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
                <template v-if="job.status === 'published'">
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
            <p class="text-gray-500 mt-1">{{ selectedJob.company }}</p>
          </div>
          <span :class="['admin-badge', getStatusClass(selectedJob.status)]">
            {{ getStatusLabel(selectedJob.status) }}
          </span>
        </div>

        <div class="flex flex-wrap items-center gap-4 text-sm text-gray-500">
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z"></path></svg>{{ selectedJob.location }}</span>
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>{{ selectedJob.salary }}</span>
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>发现日期：{{ selectedJob.discoveryDate }}</span>
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>{{ selectedJob.publishDate }}</span>
          <span><svg class="w-4 h-4 inline mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1"></path></svg>来源：{{ selectedJob.source }}</span>
        </div>

        <div class="border-t border-gray-200 pt-4">
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
            </svg>
            岗位介绍
          </h4>
          <p class="text-gray-600 leading-relaxed">{{ selectedJob.introduction }}</p>
        </div>

        <div class="border-t border-gray-200 pt-4">
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
            </svg>
            JD (岗位职责)
          </h4>
          <p class="text-gray-600 leading-relaxed">{{ selectedJob.jd }}</p>
        </div>

        <div>
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"></path>
            </svg>
            岗位要求
          </h4>
          <ul class="space-y-2">
            <li
              v-for="(requirement, index) in selectedJob.requirements"
              :key="index"
              class="flex items-start gap-2 text-gray-600"
            >
              <span class="text-blue-500 mt-1">-</span>
              <span>{{ requirement }}</span>
            </li>
          </ul>
        </div>

        <div>
          <h4 class="font-bold text-gray-800 mb-3 flex items-center gap-2">
            <svg class="w-5 h-5 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path>
            </svg>
            公司简介
          </h4>
          <p class="text-gray-600">{{ selectedJob.companyIntro }}</p>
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
      :title="isEdit ? '编辑岗位信息' : '新增岗位信息'"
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
          <el-form-item label="公司名称" required>
            <el-input 
              v-model="formData.company" 
              placeholder="请输入公司名称"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="工作地点" required>
            <el-input 
              v-model="formData.location" 
              placeholder="请输入工作地点"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="薪资范围" required>
            <el-input 
              v-model="formData.salary" 
              placeholder="请输入薪资范围"
              class="w-full"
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
          <el-form-item label="数据来源" required>
            <el-input 
              v-model="formData.source" 
              placeholder="请输入数据来源"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="岗位介绍">
            <el-input 
              v-model="formData.introduction" 
              type="textarea"
              placeholder="请输入岗位介绍"
              :rows="3"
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
          <el-form-item label="岗位要求">
            <el-input 
              v-model="formData.requirementsText" 
              type="textarea"
              placeholder="请输入岗位要求，每行一条"
              :rows="4"
              class="w-full"
            />
          </el-form-item>
          <el-form-item label="公司简介">
            <el-input 
              v-model="formData.companyIntro" 
              type="textarea"
              placeholder="请输入公司简介"
              :rows="3"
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
import { ref, computed, onMounted, onUnmounted } from "vue";
import { ElMessage, ElDialog, ElForm, ElFormItem, ElInput, ElDatePicker } from "element-plus";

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
const currentPage = ref(1);
const pageSize = ref(10);

const dateRangeLabels = {
  "": "全部时间",
  "today": "今天",
  "week": "近一周",
  "month": "近一个月",
  "quarter": "近三个月"
};

const categories = [
  "AI/机器学习",
  "前端开发",
  "后端开发",
  "云计算/大数据",
  "数据分析",
  "产品经理",
  "测试开发",
  "运维/DevOps"
];

const categoryMap = {
  "AI算法工程师": "AI/机器学习",
  "前端开发工程师": "前端开发",
  "云计算架构师": "云计算/大数据",
  "数据分析师": "数据分析",
  "产品经理": "产品经理"
};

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
  tagsText: ""
});

const jobs = ref([
  {
    id: 1,
    title: "AI算法工程师",
    company: "字节跳动",
    location: "北京",
    salary: "35K-60K",
    status: "pending",
    discoveryDate: "2024-01-10",
    publishDate: "2024-01-15",
    source: "BOSS直聘",
    introduction: "AI算法工程师是近年来新兴的热门岗位，主要负责研发和优化人工智能算法，涉及机器学习、深度学习、自然语言处理等前沿技术领域。该岗位需要扎实的数学基础和编程能力，是推动人工智能技术落地的核心人才。",
    jd: "负责AI算法的研发与优化，参与核心算法架构设计，推动技术创新和业务落地。需要扎实的数学基础和编程能力，熟悉深度学习框架。",
    requirements: [
      "本科及以上学历，计算机、数学等相关专业",
      "3年以上AI算法研发经验",
      "熟悉PyTorch/TensorFlow等深度学习框架",
      "良好的英文读写能力"
    ],
    companyIntro: "字节跳动是一家全球领先的科技公司，旗下产品包括抖音、今日头条等。",
    tags: ["AI", "机器学习", "NLP", "深度学习"]
  },
  {
    id: 2,
    title: "前端开发工程师",
    company: "阿里巴巴",
    location: "杭州",
    salary: "25K-45K",
    status: "published",
    discoveryDate: "2024-01-08",
    publishDate: "2024-01-14",
    source: "智联招聘",
    introduction: "前端开发工程师负责构建用户界面，是连接用户与后端服务的桥梁。随着Web技术的发展，前端工程师需要掌握多种框架和工具，具备良好的用户体验设计能力。",
    jd: "负责前端架构设计和开发，优化页面性能，提升用户体验。与产品、设计团队紧密协作，推动项目进展。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "3年以上前端开发经验",
      "精通Vue/React等主流框架",
      "熟悉Node.js开发"
    ],
    companyIntro: "阿里巴巴集团是全球知名的电子商务公司，业务涵盖电商、云计算、数字媒体等多个领域。",
    tags: ["Vue", "React", "TypeScript", "性能优化"]
  },
  {
    id: 3,
    title: "云计算架构师",
    company: "腾讯",
    location: "深圳",
    salary: "40K-70K",
    status: "pending",
    discoveryDate: "2024-01-12",
    publishDate: "2024-01-15",
    source: "腾讯招聘官网",
    introduction: "云计算架构师是云时代的核心技术岗位，负责设计和优化云计算平台架构，保障系统的稳定性、可扩展性和安全性。该岗位需要深入理解云服务原理和分布式系统设计。",
    jd: "负责云计算平台的架构设计和优化，保障系统稳定性和扩展性。参与技术方案评审，指导团队技术成长。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "5年以上云计算领域经验",
      "熟悉AWS/阿里云/腾讯云等主流云平台",
      "具备大型分布式系统设计经验"
    ],
    companyIntro: "腾讯是中国领先的互联网科技公司，提供社交、游戏、金融科技等多元化服务。",
    tags: ["云计算", "AWS", "分布式系统", "架构设计"]
  },
  {
    id: 4,
    title: "数据分析师",
    company: "美团",
    location: "北京",
    salary: "20K-35K",
    status: "published",
    discoveryDate: "2024-01-05",
    publishDate: "2024-01-13",
    source: "拉勾网",
    introduction: "数据分析师是数据驱动决策的关键角色，负责收集、清洗和分析业务数据，为企业决策提供数据支持。该岗位需要具备统计学知识和数据分析工具的使用能力。",
    jd: "负责业务数据的收集、清洗和分析，构建数据分析体系，为业务决策提供数据支持。",
    requirements: [
      "本科及以上学历，统计学、数学等相关专业",
      "2年以上数据分析经验",
      "精通SQL，熟悉Python/R等分析工具",
      "良好的业务理解能力"
    ],
    companyIntro: "美团是中国领先的生活服务电子商务平台，提供外卖、到店、旅游等服务。",
    tags: ["数据分析", "SQL", "Python", "数据可视化"]
  },
  {
    id: 5,
    title: "产品经理",
    company: "小米",
    location: "北京",
    salary: "25K-45K",
    status: "archived",
    discoveryDate: "2024-01-01",
    publishDate: "2024-01-10",
    source: "前程无忧",
    introduction: "产品经理负责产品的规划和设计，是连接用户需求与技术实现的桥梁。该岗位需要具备良好的沟通能力、市场洞察力和用户体验意识。",
    jd: "负责智能硬件产品的规划和设计，定义产品路线图，协调研发、设计、运营团队推进产品落地。",
    requirements: [
      "本科及以上学历，理工科背景优先",
      "3年以上产品经理经验，有智能硬件经验优先",
      "良好的沟通协调能力",
      "具备数据分析能力"
    ],
    companyIntro: "小米是一家以智能手机、智能硬件和IoT平台为核心的互联网公司。",
    tags: ["产品经理", "智能硬件", "IoT", "用户体验"]
  },
  {
    id: 6,
    title: "深度学习工程师",
    company: "百度",
    location: "北京",
    salary: "38K-65K",
    status: "pending",
    discoveryDate: "2024-01-14",
    publishDate: "2024-01-16",
    source: "BOSS直聘",
    introduction: "深度学习工程师专注于深度学习模型的研发和优化，涉及计算机视觉、自然语言处理等领域，是AI技术落地的核心人才。",
    jd: "负责深度学习模型的研发与优化，参与AI产品的技术方案设计，推动技术创新。",
    requirements: [
      "本科及以上学历，计算机、数学等相关专业",
      "3年以上深度学习研发经验",
      "熟悉PyTorch/TensorFlow等框架",
      "有CV/NLP项目经验者优先"
    ],
    companyIntro: "百度是中国领先的AI公司，在搜索引擎、自动驾驶等领域处于领先地位。",
    tags: ["深度学习", "CV", "NLP", "PyTorch"]
  },
  {
    id: 7,
    title: "后端开发工程师",
    company: "京东",
    location: "北京",
    salary: "30K-50K",
    status: "published",
    discoveryDate: "2024-01-09",
    publishDate: "2024-01-12",
    source: "智联招聘",
    introduction: "后端开发工程师负责构建和维护后端服务，保障系统的稳定性和高性能，是互联网产品的核心技术支撑。",
    jd: "负责后端系统架构设计和开发，优化系统性能，保障系统稳定运行。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "3年以上后端开发经验",
      "精通Java/Python/Golang等至少一种语言",
      "熟悉分布式系统设计"
    ],
    companyIntro: "京东是中国领先的综合电商平台，提供电商、物流等多元化服务。",
    tags: ["Java", "Golang", "分布式", "微服务"]
  },
  {
    id: 8,
    title: "测试开发工程师",
    company: "网易",
    location: "杭州",
    salary: "25K-40K",
    status: "published",
    discoveryDate: "2024-01-07",
    publishDate: "2024-01-11",
    source: "拉勾网",
    introduction: "测试开发工程师负责设计和开发测试工具，提升测试效率和质量，是保障产品质量的关键角色。",
    jd: "负责自动化测试框架的设计和开发，制定测试策略，提升测试覆盖率。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "2年以上测试开发经验",
      "熟悉Python/Java等编程语言",
      "有自动化测试框架开发经验"
    ],
    companyIntro: "网易是中国领先的互联网公司，涉及游戏、音乐、新闻等多个领域。",
    tags: ["测试开发", "自动化测试", "Python", "Selenium"]
  },
  {
    id: 9,
    title: "运维工程师",
    company: "华为",
    location: "深圳",
    salary: "28K-45K",
    status: "pending",
    discoveryDate: "2024-01-11",
    publishDate: "2024-01-15",
    source: "华为招聘官网",
    introduction: "运维工程师负责保障系统的稳定运行，处理故障和优化性能，是企业IT基础设施的守护者。",
    jd: "负责服务器运维和监控，处理系统故障，优化系统性能。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "3年以上运维经验",
      "熟悉Linux系统和Shell脚本",
      "有云平台运维经验优先"
    ],
    companyIntro: "华为是全球领先的ICT基础设施和智能终端提供商。",
    tags: ["运维", "Linux", "Docker", "Kubernetes"]
  },
  {
    id: 10,
    title: "大数据工程师",
    company: "滴滴",
    location: "北京",
    salary: "32K-55K",
    status: "published",
    discoveryDate: "2024-01-06",
    publishDate: "2024-01-10",
    source: "BOSS直聘",
    introduction: "大数据工程师负责处理和分析海量数据，为企业决策提供数据支持，是大数据时代的核心技术人才。",
    jd: "负责大数据平台的搭建和维护，设计数据处理流程，优化数据处理性能。",
    requirements: [
      "本科及以上学历，计算机相关专业",
      "3年以上大数据经验",
      "熟悉Hadoop/Spark等大数据技术",
      "精通SQL"
    ],
    companyIntro: "滴滴是中国领先的移动出行平台。",
    tags: ["大数据", "Spark", "Hadoop", "SQL"]
  },
  {
    id: 11,
    title: "NLP算法工程师",
    company: "科大讯飞",
    location: "合肥",
    salary: "35K-60K",
    status: "pending",
    discoveryDate: "2024-01-13",
    publishDate: "2024-01-16",
    source: "智联招聘",
    introduction: "NLP算法工程师专注于自然语言处理技术的研发，涉及文本分析、语义理解、机器翻译等领域。",
    jd: "负责NLP算法的研发与优化，参与自然语言处理产品的技术方案设计。",
    requirements: [
      "本科及以上学历，计算机、数学等相关专业",
      "3年以上NLP研发经验",
      "熟悉Transformer等主流模型",
      "良好的英文读写能力"
    ],
    companyIntro: "科大讯飞是中国领先的智能语音和人工智能公司。",
    tags: ["NLP", "Transformer", "BERT", "文本挖掘"]
  },
  {
    id: 12,
    title: "UI/UX设计师",
    company: "快手",
    location: "北京",
    salary: "22K-40K",
    status: "archived",
    discoveryDate: "2024-01-02",
    publishDate: "2024-01-08",
    source: "拉勾网",
    introduction: "UI/UX设计师负责产品的用户界面设计和用户体验优化，是连接用户需求与产品设计的桥梁。",
    jd: "负责产品界面设计和用户体验优化，参与产品设计评审。",
    requirements: [
      "本科及以上学历，设计相关专业",
      "3年以上UI/UX设计经验",
      "精通Figma/Sketch等设计工具",
      "良好的沟通能力"
    ],
    companyIntro: "快手是中国领先的短视频社交平台。",
    tags: ["UI设计", "UX设计", "Figma", "用户体验"]
  },
]);

const filteredJobs = computed(() => {
  let result = [...jobs.value];
  
  result = result.filter((job) => {
    const matchKeyword = !searchKeyword.value ||
      job.title.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
      job.company.toLowerCase().includes(searchKeyword.value.toLowerCase());
    const matchStatus = !activeStatus.value || job.status === activeStatus.value;
    const matchCategory = !activeCategory.value || categoryMap[job.title] === activeCategory.value;
    const matchDateRange = checkDateRange(job.discoveryDate);
    return matchKeyword && matchStatus && matchCategory && matchDateRange;
  });

  if (sortOrder.value) {
    result.sort((a, b) => {
      const dateA = new Date(a.discoveryDate);
      const dateB = new Date(b.discoveryDate);
      return sortOrder.value === 'desc' ? dateB - dateA : dateA - dateB;
    });
  }
  
  return result;
});

const checkDateRange = (dateStr) => {
  if (!dateRange.value) return true;
  
  const jobDate = new Date(dateStr);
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

const pendingJobs = computed(() => jobs.value.filter((j) => j.status === "pending").length);
const publishedJobs = computed(() => jobs.value.filter((j) => j.status === "published").length);
const rejectedJobs = computed(() => jobs.value.filter((j) => j.status === "rejected").length);
const offlineJobs = computed(() => jobs.value.filter((j) => j.status === "offline").length);
const expiredJobs = computed(() => jobs.value.filter((j) => j.status === "expired").length);
const deletedJobs = computed(() => jobs.value.filter((j) => j.status === "deleted").length);

const getStatusLabel = (status) => {
  const labels = {
    pending: "待审核",
    published: "已发布",
    rejected: "已驳回",
    offline: "已下架",
    expired: "已过期",
    deleted: "已删除"
  };
  return labels[status] || status;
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
  return classes[status] || "bg-gray-100 text-gray-600";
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

const viewDetail = (job) => {
  selectedJob.value = job;
  detailModalVisible.value = true;
};

const openEditModal = (job) => {
  isEdit.value = true;
  formData.value = {
    id: job.id,
    title: job.title,
    company: job.company,
    location: job.location,
    salary: job.salary,
    status: job.status,
    discoveryDate: job.discoveryDate,
    publishDate: job.publishDate,
    source: job.source,
    introduction: job.introduction,
    jd: job.jd,
    requirementsText: job.requirements.join("\n"),
    companyIntro: job.companyIntro,
    tagsText: job.tags.join(",")
  };
  editModalVisible.value = true;
};

const saveJob = () => {
  if (!formData.value.title || !formData.value.company || !formData.value.location) {
    ElMessage.warning("请填写必填字段");
    return;
  }
  
  const jobData = {
    ...formData.value,
    requirements: formData.value.requirementsText.split("\n").filter(r => r.trim()),
    tags: formData.value.tagsText.split(",").map(t => t.trim()).filter(t => t)
  };
  
  if (isEdit.value) {
    const index = jobs.value.findIndex(j => j.id === jobData.id);
    if (index !== -1) {
      jobs.value[index] = jobData;
    }
    ElMessage.success("岗位信息编辑成功");
  } else {
    const newId = Math.max(...jobs.value.map(j => j.id)) + 1;
    jobs.value.push({ ...jobData, id: newId });
    ElMessage.success("岗位信息添加成功");
  }
  editModalVisible.value = false;
};

const approveJob = (job) => {
  job.status = "published";
  ElMessage.success("审核通过");
};

const rejectJob = (job) => {
  job.status = "rejected";
  ElMessage.warning("已驳回");
};

const offlineJob = (job) => {
  job.status = "offline";
  ElMessage.info("已下架");
};

const republishJob = (job) => {
  job.status = "pending";
  ElMessage.info("已重新提交审核");
};

const reactivateJob = (job) => {
  job.status = "pending";
  ElMessage.info("已重新激活");
};

const deleteJob = (job) => {
  job.status = "deleted";
  ElMessage.success("已删除");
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
  @apply p-5 border border-gray-100 rounded-xl bg-white hover:shadow-md transition-shadow;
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