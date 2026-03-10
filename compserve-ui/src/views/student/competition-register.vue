<template>
  <div class="register-page">
    <section class="page-hero">
      <div class="hero-decor-1"></div>
      <div class="hero-decor-2"></div>
      <div class="hero-main">
        <div class="hero-title">
          <i class="fas fa-trophy"></i>
          <h1>{{ compName || '竞赛报名' }}</h1>
          <el-tag v-if="statusText" size="small" type="success" effect="dark" class="hero-badge pulse-animation">{{ statusText }}</el-tag>
        </div>
        <p v-if="compDesc" class="hero-desc">{{ compDesc }}</p>
        <div class="hero-meta">
          <el-tag effect="plain" type="info" v-if="compType" class="hero-chip">
            {{ compType }}
          </el-tag>
          <el-tag effect="plain" type="info" v-if="registerRange" class="hero-chip">
            <i class="far fa-calendar-alt"></i> 报名时间：{{ registerRange }}
          </el-tag>
        </div>
      </div>
      <div class="hero-actions">
        <router-link to="/competition" style="text-decoration: none;">
          <el-button type="primary" class="back-btn-premium">
            <i class="fas fa-chevron-left"></i> 返回竞赛列表
          </el-button>
        </router-link>
      </div>
    </section>

    <div class="process-steps">
      <div class="step-item" :class="{ active: !registered, completed: registered }">
        <div class="step-num">1</div>
        <div class="step-label">完善报名信息</div>
      </div>
      <div class="step-line"></div>
      <div class="step-item" :class="{ active: registered && !hasAnyFiles, completed: hasAnyFiles }">
        <div class="step-num">2</div>
        <div class="step-label">上传参赛资料</div>
      </div>
      <div class="step-line"></div>
      <div class="step-item" :class="{ active: hasAnyFiles }">
        <div class="step-num">3</div>
        <div class="step-label">报名成功</div>
      </div>
    </div>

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
                <span class="alert-title">你已报名本竞赛，队伍：<span class="team-name-highlight">{{ userStatus.teamName || '未命名队伍' }}</span></span>
                <span v-if="advisorNames" class="advisor-sub">（指导老师：{{ advisorNames }}）</span>
              </template>
            </el-alert>
            
            <div class="info-section">
              <div class="section-title-wrapper">
                <i class="fas fa-chalkboard-teacher section-icon"></i>
                <span class="section-title">指导老师信息</span>
              </div>
              <div class="card-grid">
                <div class="info-card teacher-card-styled clickable-card" v-for="(t, ti) in teacherList" :key="ti" @click="viewTeacher(ti)">
                  <div class="card-shine"></div>
                  <div class="card-badge teacher-badge">指导老师</div>
                  <div class="card-actions-overlay">
                    <el-button type="primary" circle size="small" @click.stop="editTeacher(ti)" title="编辑详情" class="action-btn-mini"><i class="fas fa-edit"></i></el-button>
                    <el-button type="danger" circle size="small" @click.stop="deleteTeacher(ti)" title="删除老师" class="action-btn-mini"><i class="fas fa-trash"></i></el-button>
                  </div>
                  <div class="card-body">
                    <div class="avatar-container-outer">
                      <div class="avatar-circle-modern teacher-avatar">
                        <i class="fas fa-user-tie"></i>
                      </div>
                    </div>
                    <div class="info-lines-modern">
                      <div class="line name-line">{{ t.name }}</div>
                      <div class="line detail-line"><i class="fas fa-venus-mars icon-accent"></i> <span class="label">性别：</span><span class="value">{{ t.gender || '未填写' }}</span></div>
                      <div class="line detail-line"><i class="fas fa-briefcase icon-accent"></i> <span class="label">职称：</span><span class="value">{{ t.title || '未填写' }}</span></div>
                      <div class="line detail-line"><i class="fas fa-phone-alt icon-accent"></i> <span class="label">电话：</span><span class="value">{{ t.phone || '未填写' }}</span></div>
                      <div class="line tip-line">点击卡片查看详情，点击右上角编辑</div>
                    </div>
                  </div>
                </div>
                <div class="info-card add-card-modern" @click="openAddTeacher">
                  <div class="card-shine"></div>
                  <div class="add-content">
                    <div class="plus-circle"><i class="fas fa-plus"></i></div>
                    <div class="add-text">添加指导老师</div>
                  </div>
                </div>
              </div>
            </div>

            <div class="student-section">
              <div class="section-title-wrapper">
                <i class="fas fa-user-graduate section-icon"></i>
                <span class="section-title">学生成员信息</span>
              </div>
              
              <!-- 队长区域：单独一行 -->
              <div class="card-grid leader-grid" v-if="leaderMember" style="margin-bottom: 24px;">
                <div class="info-card leader-card-modern">
                  <div class="card-shine"></div>
                  <div class="card-badge leader-badge"><i class="fas fa-crown"></i> 队长</div>
                  <div class="card-body">
                    <div class="avatar-container-outer">
                      <div class="avatar-circle-modern">
                        <img :src="avatarFor(leaderMember)" class="avatar-img-modern" />
                      </div>
                    </div>
                    <div class="info-lines-modern">
                      <div class="line name-line">{{ leaderMember.name || '未填写' }}</div>
                      <div class="line detail-line"><i class="fas fa-book icon-accent"></i> <span class="label">专业：</span><span class="value">{{ leaderMember.major || '未填写' }}</span></div>
                      <div class="line detail-line"><i class="fas fa-id-card icon-accent"></i> <span class="label">学号：</span><span class="value">{{ leaderMember.studentNo || '未填写' }}</span></div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 队员区域：另起一行 -->
              <div class="card-grid members-grid">
                <!-- 队员卡片 -->
                <div class="info-card member-card-modern" v-for="(m, mi) in otherMembers" :key="mi">
                  <div class="card-shine"></div>
                  <div class="card-badge member-badge">队员 {{ mi + 1 }}</div>
                  <div class="card-actions-overlay" v-if="userStatus.isLeader">
                    <el-button type="danger" circle size="small" @click="removeMemberFromTeam(m.studentNo)" class="action-btn-mini"><i class="fas fa-user-minus"></i></el-button>
                  </div>
                  <div class="card-body">
                    <div class="avatar-container-outer">
                      <div class="avatar-circle-modern">
                        <img :src="avatarFor(m)" class="avatar-img-modern" />
                      </div>
                    </div>
                    <div class="info-lines-modern">
                      <div class="line name-line">{{ m.name || '未填写' }}</div>
                      <div class="line detail-line"><i class="fas fa-book icon-accent"></i> <span class="label">专业：</span><span class="value">{{ m.major || '未填写' }}</span></div>
                      <div class="line detail-line"><i class="fas fa-id-card icon-accent"></i> <span class="label">学号：</span><span class="value">{{ m.studentNo || '未填写' }}</span></div>
                    </div>
                  </div>
                </div>
                <!-- 添加队员卡片 -->
                <div class="info-card add-card-modern" @click="openInviteDialog">
                  <div class="add-content">
                    <div class="plus-circle"><i class="fas fa-user-plus"></i></div>
                    <div class="add-text">邀请其他队员</div>
                  </div>
                </div>
              </div>
            </div>

            <div class="cancel-registration-zone">
              <el-button type="danger" link @click="cancelMyRegistration" class="cancel-btn-text">
                <i class="fas fa-sign-out-alt"></i> 取消本次竞赛报名
              </el-button>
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
                v-if="lastSubmitTime && (materialForm.docPath || materialForm.pptPath || materialForm.otherPath)"
                type="success"
                :closable="false"
                show-icon
                style="margin-bottom: 10px;"
              >
                <template #title>
                  已提交<span v-if="lastSubmitTime">：{{ fmt(lastSubmitTime) }}</span>
                  <el-button
                    v-if="lastSubmittedUrl"
                    link
                    type="primary"
                    style="margin-left: 10px; font-weight: 700;"
                    @click="handlePreview(lastSubmittedUrl)"
                  >
                    <i class="fas fa-eye" style="margin-right: 4px;"></i> 在线预览
                  </el-button>
                </template>
              </el-alert>
              <!-- 隐藏队伍ID -->
              <!-- <el-form-item label="队伍ID">
                <el-input :model-value="String(userStatus.teamId || '')" placeholder="自动填写" disabled />
              </el-form-item> -->

              <div class="triple-upload-grid">
                <div class="upload-item-card">
                  <div class="upload-icon-wrapper doc-icon">
                    <i class="fas fa-file-alt"></i>
                  </div>
                  <div class="upload-label">申报书资料</div>
                  <el-form-item label-width="0">
                    <!-- 未上传：显示上传虚线框 -->
                    <FileUpload 
                      v-if="!materialForm.docPath"
                      v-model="materialForm.docPath" 
                      :fileType="['doc','docx','pdf']" 
                      :fileSize="50" 
                      :limit="1"
                      :dragUpload="true"
                      @update:files="(files) => materialForm.docFiles = files"
                    />
                    <!-- 已上传：极简列表风格进度卡片 -->
                    <div v-else class="file-minimal-item">
                      <div class="item-main-content">
                        <div :class="['file-icon-solid', getFileTypeClass(materialForm.docPath)]"><i :class="getFileIcon(materialForm.docPath)"></i></div>
                        <div class="file-details-box">
                          <div class="file-name-row">
                            <span class="fname-text" :title="getFileName(materialForm.docPath)">{{ getFileName(materialForm.docPath) }}</span>
                            <i class="fas fa-times remove-trigger" @click="confirmRemoveFile('docPath')" title="移除文件"></i>
                          </div>
                          <div class="file-meta-row">
                            <span class="meta-tag success-state"><i class="fas fa-check-circle"></i> 已就绪</span>
                            <span class="meta-dot">•</span>
                            <span class="meta-size">{{ fileSizes.docPath || '获取中...' }}</span>
                          </div>
                          <div class="mini-progress-track">
                            <div :class="['mini-progress-fill', getFileTypeClass(materialForm.docPath), 'pulse-active']"></div>
                          </div>
                        </div>
                      </div>
                      <div class="item-actions-footer">
                        <el-button link class="mini-act-btn download" @click="downloadFile(materialForm.docPath)"><i class="fas fa-download"></i> 下载</el-button>
                        <el-button link class="mini-act-btn update" @click="materialForm.docPath = ''"><i class="fas fa-sync-alt"></i> 更新</el-button>
                        <el-button link class="mini-act-btn delete-btn" @click="confirmRemoveFile('docPath')"><i class="fas fa-trash-alt"></i> 删除</el-button>
                      </div>
                    </div>
                    <span class="help-text">支持 doc, docx, pdf，单个不超过50MB</span>
                  </el-form-item>
                </div>

                <div class="upload-item-card">
                  <div class="upload-icon-wrapper ppt-icon">
                    <i class="fas fa-file-powerpoint"></i>
                  </div>
                  <div class="upload-label">PPT演示资料</div>
                  <el-form-item label-width="0">
                    <!-- 未上传 -->
                    <FileUpload 
                      v-if="!materialForm.pptPath"
                      v-model="materialForm.pptPath" 
                      :fileType="['ppt','pptx','pdf']" 
                      :fileSize="100" 
                      :limit="1"
                      :dragUpload="true"
                      @update:files="(files) => materialForm.pptFiles = files"
                    />
                    <!-- 已上传：极简列表风格PPT进度卡片 -->
                    <div v-else class="file-minimal-item">
                      <div class="item-main-content">
                        <div :class="['file-icon-solid', getFileTypeClass(materialForm.pptPath)]"><i :class="getFileIcon(materialForm.pptPath)"></i></div>
                        <div class="file-details-box">
                          <div class="file-name-row">
                            <span class="fname-text" :title="getFileName(materialForm.pptPath)">{{ getFileName(materialForm.pptPath) }}</span>
                            <i class="fas fa-times remove-trigger" @click="confirmRemoveFile('pptPath')" title="移除文件"></i>
                          </div>
                          <div class="file-meta-row">
                            <span class="meta-tag success-state"><i class="fas fa-check-circle"></i> 已就绪</span>
                            <span class="meta-dot">•</span>
                            <span class="meta-size">{{ fileSizes.pptPath || '获取中...' }}</span>
                          </div>
                          <div class="mini-progress-track">
                            <div :class="['mini-progress-fill', getFileTypeClass(materialForm.pptPath), 'pulse-active']"></div>
                          </div>
                        </div>
                      </div>
                      <div class="item-actions-footer">
                        <el-button link class="mini-act-btn download" @click="downloadFile(materialForm.pptPath)"><i class="fas fa-download"></i> 下载</el-button>
                        <el-button link class="mini-act-btn update" @click="materialForm.pptPath = ''"><i class="fas fa-sync-alt"></i> 更新</el-button>
                        <el-button link class="mini-act-btn delete-btn" @click="confirmRemoveFile('pptPath')"><i class="fas fa-trash-alt"></i> 删除</el-button>
                      </div>
                    </div>
                    <span class="help-text">支持 ppt, pptx, pdf，单个不超过100MB</span>
                  </el-form-item>
                </div>

                <div class="upload-item-card">
                  <div class="upload-icon-wrapper zip-icon">
                    <i class="fas fa-file-archive"></i>
                  </div>
                  <div class="upload-label">其他补充资料</div>
                  <el-form-item label-width="0">
                    <!-- 未上传 -->
                    <FileUpload 
                      v-if="!materialForm.otherPath"
                      v-model="materialForm.otherPath" 
                      :fileType="['zip','rar','7z']" 
                      :fileSize="200" 
                      :limit="1"
                      :dragUpload="true"
                      @update:files="(files) => materialForm.otherFiles = files"
                    />
                    <!-- 已上传：极简列表风格其他资料进度卡片 -->
                    <div v-else class="file-minimal-item">
                      <div class="item-main-content">
                        <div :class="['file-icon-solid', getFileTypeClass(materialForm.otherPath)]"><i :class="getFileIcon(materialForm.otherPath)"></i></div>
                        <div class="file-details-box">
                          <div class="file-name-row">
                            <span class="fname-text" :title="getFileName(materialForm.otherPath)">{{ getFileName(materialForm.otherPath) }}</span>
                            <i class="fas fa-times remove-trigger" @click="confirmRemoveFile('otherPath')" title="移除文件"></i>
                          </div>
                          <div class="file-meta-row">
                            <span class="meta-tag success-state"><i class="fas fa-check-circle"></i> 已就绪</span>
                            <span class="meta-dot">•</span>
                            <span class="meta-size">{{ fileSizes.otherPath || '获取中...' }}</span>
                          </div>
                          <div class="mini-progress-track">
                            <div :class="['mini-progress-fill', getFileTypeClass(materialForm.otherPath), 'pulse-active']"></div>
                          </div>
                        </div>
                      </div>
                      <div class="item-actions-footer">
                        <el-button link class="mini-act-btn download" @click="downloadFile(materialForm.otherPath)"><i class="fas fa-download"></i> 下载</el-button>
                        <el-button link class="mini-act-btn update" @click="materialForm.otherPath = ''"><i class="fas fa-sync-alt"></i> 更新</el-button>
                        <el-button link class="mini-act-btn delete-btn" @click="confirmRemoveFile('otherPath')"><i class="fas fa-trash-alt"></i> 删除</el-button>
                      </div>
                    </div>
                    <span class="help-text">支持 zip, rar, 7z 压缩包，单个不超过200MB</span>
                  </el-form-item>
                </div>
              </div>

              <el-form-item>
                <el-button type="success" :disabled="!registered" :loading="materialLoading" @click="submitMaterial">{{ submitBtnText }}</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </div>
    </section>
<el-dialog v-model="showTeacherDialog" :title="isEditMode ? '编辑指导老师' : '查看指导老师'" width="580px" class="premium-dialog">
  <div class="dialog-body-scroller">
    <div class="dialog-header-accent">
      <div class="accent-icon"><i class="fas fa-chalkboard-teacher"></i></div>
      <div class="accent-text">
        <h3>{{ isEditMode ? '编辑信息' : '详细资料' }}</h3>
        <p>{{ isEditMode ? '请准确填写导师的相关信息' : '以下是该导师的完整登记资料' }}</p>
      </div>
    </div>
    
    <el-form :model="tempTeacher" label-width="90px" label-position="top" class="premium-form">
      <div class="form-section-card">
        <div class="form-grid-2">
          <el-form-item label="姓名">
            <el-input v-model="tempTeacher.name" placeholder="请输入老师姓名" :disabled="!isEditMode" class="custom-input" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="tempTeacher.gender" :disabled="!isEditMode" class="premium-radio-group">
              <el-radio-button label="男">男</el-radio-button>
              <el-radio-button label="女">女</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </div>
      </div>

      <div class="form-section-card">
        <div class="form-grid-2">
          <el-form-item label="单位">
            <el-input v-model="tempTeacher.unit" placeholder="请输入工作单位" :disabled="!isEditMode" class="custom-input" />
          </el-form-item>
          <el-form-item label="职称">
            <el-input v-model="tempTeacher.title" placeholder="请输入职称" :disabled="!isEditMode" class="custom-input" />
          </el-form-item>
        </div>
        <div class="form-grid-2">
          <el-form-item label="职务">
            <el-input v-model="tempTeacher.position" placeholder="请输入职务" :disabled="!isEditMode" class="custom-input" />
          </el-form-item>
          <el-form-item label="政治面貌">
            <el-select v-model="tempTeacher.politicalStatus" placeholder="请选择" :disabled="!isEditMode" style="width: 100%" class="custom-input">
              <el-option label="中共党员" value="中共党员" />
              <el-option label="中共预备党员" value="中共预备党员" />
              <el-option label="共青团员" value="共青团员" />
              <el-option label="群众" value="群众" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
        </div>
      </div>

      <div class="form-section-card">
        <div class="form-grid-2">
          <el-form-item label="出生年月">
            <el-date-picker v-model="tempTeacher.birthDate" type="month" placeholder="选择年月" style="width: 100%;" :disabled="!isEditMode" class="custom-input" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="tempTeacher.phone" placeholder="请输入联系电话" :disabled="!isEditMode" class="custom-input">
              <template #prefix><i class="fas fa-phone-alt icon-fade"></i></template>
            </el-input>
          </el-form-item>
        </div>
        <el-form-item label="电子邮箱">
          <el-input v-model="tempTeacher.email" placeholder="请输入电子邮箱" :disabled="!isEditMode" class="custom-input">
            <template #prefix><i class="fas fa-envelope icon-fade"></i></template>
          </el-input>
        </el-form-item>
      </div>
    </el-form>
  </div>
  <template #footer>
    <div class="dialog-footer-premium">
      <el-button @click="showTeacherDialog = false" class="btn-cancel">{{ isEditMode ? '取消' : '关闭' }}</el-button>
      <el-button v-if="isEditMode" type="primary" @click="confirmTeacherEdit" class="btn-confirm">保存修改</el-button>
    </div>
  </template>
</el-dialog>

<el-dialog v-model="showInvite" title="邀请队员" width="400px" class="premium-dialog">
  <div class="invite-dialog-content">
    <div class="invite-icon"><i class="fas fa-user-plus"></i></div>
    <p class="invite-tip">请输入对方的学号以发送入队邀请</p>
    <el-input v-model="inviteStudentNo" placeholder="请输入队员学号" class="invite-input">
      <template #prefix><i class="fas fa-id-card"></i></template>
    </el-input>
  </div>
  <template #footer>
    <div class="dialog-footer-premium">
      <el-button @click="showInvite = false" class="btn-cancel">取消</el-button>
      <el-button type="primary" @click="() => { showInvite = false; sendInvite(); }" class="btn-confirm">发送邀请</el-button>
    </div>
  </template>
</el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import FileUpload from '@/components/FileUpload'
import { getCompetitionTeams, registerCompetition, applyJoinTeam, getCompetitionStatus, getUploadedMaterials, submitMaterials, inviteTeamMember, removeTeamMember, cancelRegistration, listStudentCompetitions } from '@/api/competition'
import { getToken } from '@/utils/auth'
import useUserStore from '@/store/modules/user'
import defAva from '@/assets/images/profile.jpg'
import { getUserProfile } from '@/api/system/user'
import { getStudentAvatars, getUserAvatarsByIds, getStudentAvatarsByNames } from '@/api/admin/user'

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
  docPath: '',
  docFiles: [],
  pptPath: '',
  pptFiles: [],
  otherPath: '',
  otherFiles: []
})
const materialLoading = ref(false)
const inviteStudentNo = ref('')
const lastSubmittedUrl = ref('')
const lastSubmitTime = ref('')
const participationStatus = ref('')
const hasAnyFiles = computed(() => !!(materialForm.value.docPath || materialForm.value.pptPath || materialForm.value.otherPath))
const submitBtnText = computed(() => hasAnyFiles.value ? '更新并提交资料' : '提交资料')
  const showTeacherDialog = ref(false)
  const isEditMode = ref(false)
  const editTeacherIndex = ref(null)
  const tempTeacher = reactive({
    name: '',
    gender: '',
    birthDate: '',
    enrollYear: '',
    phone: '',
    email: ''
  })
  const showInvite = ref(false)
  const userStore = useUserStore()
  const myClass = ref('')
  const fileSizes = ref({ docPath: '', pptPath: '', otherPath: '' })

  function formatBytes(bytes) {
    if (!bytes || bytes === 0) return '0 B'
    const k = 1024
    const sizes = ['B', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i]
  }

  async function fetchFileSize(path, field) {
    if (!path) { fileSizes.value[field] = ''; return }
    try {
      let url = viewUrl(path)
      if (!url.startsWith('http')) {
        url = window.location.origin + url
      }
      
      const controller = new AbortController()
      const timeoutId = setTimeout(() => controller.abort(), 3000)

      const response = await fetch(url, { 
        method: 'HEAD',
        headers: {
          'Authorization': 'Bearer ' + getToken()
        },
        signal: controller.signal
      })
      clearTimeout(timeoutId)
      
      const size = response.headers.get('Content-Length')
      if (size && parseInt(size) > 2048) { // 过滤掉极小的错误页面响应 (通常 < 2KB)
        fileSizes.value[field] = formatBytes(parseInt(size))
      } else if (size && parseInt(size) > 0) {
        // 如果真的很小，也显示
        fileSizes.value[field] = formatBytes(parseInt(size))
      } else {
        fileSizes.value[field] = '已就绪'
      }
    } catch (e) {
      fileSizes.value[field] = '已就绪'
    }
  }

  watch(() => materialForm.value.docPath, (v) => fetchFileSize(v, 'docPath'), { immediate: true })
  watch(() => materialForm.value.pptPath, (v) => fetchFileSize(v, 'pptPath'), { immediate: true })
  watch(() => materialForm.value.otherPath, (v) => fetchFileSize(v, 'otherPath'), { immediate: true })

  const avatarTs = ref(Date.now())
  watch(() => userStore.avatar, () => { avatarTs.value = Date.now() })
  const myStudentNo = ref('')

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
  const cacheKey = `comp_meta_${competitionId}`
  try {
    const cached = sessionStorage.getItem(cacheKey)
    if (cached) {
      const m = JSON.parse(cached)
      compName.value = compName.value || m.competitionName || ''
      compDesc.value = compDesc.value || m.description || ''
      compType.value = compType.value || m.competitionType || ''
      startRaw.value = startRaw.value || m.registerStartTime || ''
      endRaw.value = endRaw.value || m.registerEndTime || ''
      return
    }
  } catch {}
  let page = 1
  const size = 100
  for (let i = 0; i < 3; i++) {
    const res = await listStudentCompetitions(page, size, {})
    const list = (res && res.data && res.data.list) || []
    const m = list.find(c => String(c.competitionId) === String(competitionId))
    if (m) {
      compName.value = compName.value || m.competitionName || ''
      compDesc.value = compDesc.value || m.description || ''
      compType.value = compType.value || m.competitionType || ''
      startRaw.value = startRaw.value || m.registerStartTime || ''
      endRaw.value = endRaw.value || m.registerEndTime || ''
      try { sessionStorage.setItem(cacheKey, JSON.stringify(m)) } catch {}
      break
    }
    if (!res || !res.data || !res.data.hasMore) break
    page++
  }
}

  const advisorNames = computed(() => {
    return teacherList.value.map(t => t.name).join('、')
  })
  const teacherList = ref([])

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
    if (!member) return (userStore.avatar ? `${userStore.avatar}?__t=${avatarTs.value}` : defAva)
    
    // 1. 优先判断是否是“我本人” - 本人头像始终以 store 为准，确保实时性
    const isMe = (String(member.userId || '') !== '' && String(member.userId) === String(userStore.id || '')) ||
                 (!!myStudentNo.value && String(member.studentNo || '') === String(myStudentNo.value || ''))
    
    if (isMe) {
      return userStore.avatar ? `${userStore.avatar}?__t=${avatarTs.value}` : defAva
    }

    // 2. 其他成员：使用团队数据中回填的 avatarUrl
    if (member.avatarUrl && typeof member.avatarUrl === 'string') {
      return member.avatarUrl
    }
    
    // 3. 兜底：占位图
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
  getCompetitionStatus(competitionId).then(async res => {
    const data = res.data || {}
    registered.value = !!data.registered
    userStatus.value.registered = registered.value
    userStatus.value.teamName = data.teamName || ''
    userStatus.value.isLeader = !!data.isLeader
    userStatus.value.teamId = data.teamId || null

    // 确保拿到本人学号，用于后续识别“我本人”
    console.log('Competition Status Data:', data)
    
    if (!myStudentNo.value) {
      try {
        const uRes = await getUserProfile()
        const u = uRes?.data || {}
        myStudentNo.value = u.studentNo || ''
        myClass.value = u.className || u.clazz || ''
      } catch {}
    }

    // 解析队伍成员
    let members = []
    try {
      members = data.teamMembers ? JSON.parse(data.teamMembers) : []
      if (!Array.isArray(members)) members = []
    } catch (e) {
      members = []
    }
    
    userStatus.value.allMembers = members
    userStatus.value.teamMembers = members.filter(m => {
      const s = String(m.status || '').toLowerCase()
      return s === '' || s === 'approved'
    })

    // 解析指导老师详情
    // 我们约定将老师列表存在队长(Leader)的 teacherDetails 字段中，或者从每个成员的 teacherDetails 字段同步
    const leader = members.find(m => String(m.role).toLowerCase() === 'leader') || members[0]
    if (leader && leader.teacherDetails) {
      try {
        teacherList.value = typeof leader.teacherDetails === 'string' ? JSON.parse(leader.teacherDetails) : leader.teacherDetails
      } catch {
        teacherList.value = []
      }
    } else {
      // 兼容老数据：从 teacherName 字符串解析
      const names = Array.from(new Set(members.map(m => (m.teacherName || '').trim()).filter(Boolean)))
      teacherList.value = names.map(n => ({ name: n, gender: '', phone: '', email: '', birthDate: '', enrollYear: '' }))
    }

    // 批量同步头像逻辑... (保持不变，但需要确保不覆盖老师信息)
    try {
      const nos = Array.from(new Set(members.map(m => m.studentNo).filter(Boolean)))
      const ids = Array.from(new Set(members.map(m => Number(m.userId)).filter(n => !isNaN(n) && n > 0)))
      const names = Array.from(new Set(members.map(m => (m.name || '').trim()).filter(Boolean)))

      const [mapByNo, mapById, mapByName] = await Promise.all([
        nos.length ? getStudentAvatars(nos).then(r => r.data || {}) : Promise.resolve({}),
        ids.length ? getUserAvatarsByIds(ids).then(r => r.data || {}) : Promise.resolve({}),
        names.length ? getStudentAvatarsByNames(names).then(r => r.data || {}) : Promise.resolve({})
      ])

      let anyChanged = false
      const ts = Date.now()
      members.forEach(m => {
        let rawPath = mapByNo[m.studentNo] || mapById[m.userId] || mapByName[m.name]
        if (!rawPath) return
        const fullUrl = (rawPath.startsWith('http') ? rawPath : `${apiBase}${rawPath}`) + `?__t=${ts}`
        const oldBase = (m.avatarUrl || '').split('?')[0]
        const newBase = fullUrl.split('?')[0]
        if (oldBase !== newBase) {
          m.avatarUrl = fullUrl
          anyChanged = true
        } else {
          m.avatarUrl = fullUrl
        }
      })

      if (anyChanged && userStatus.value.isLeader && userStatus.value.teamId) {
        const payload = {
          competitionId: competitionId,
          teamId: userStatus.value.teamId,
          teamName: userStatus.value.teamName,
          teamMembersJson: JSON.stringify(members)
        }
        registerCompetition(payload).catch(() => {})
      }
    } catch (err) {
      console.error('头像同步失败:', err)
    }

    materialForm.value.registerId = data.registerId || ''
    if (materialForm.value.registerId) {
      getUploadedMaterials(materialForm.value.registerId).then(mres => {
        const d = mres.data || {}
        
        // 处理 PPT
        materialForm.value.pptPath = d.pptPath || ''
        if (d.pptPath) {
          // 尝试构建对象数组以显示文件名
          // 后端如果返回了文件名信息（例如在返回体中增加了 pptName 字段），这里可以用
          // 目前假设 d.pptName 存在
          const name = d.pptName || d.pptPath.split('/').pop()
          materialForm.value.pptFiles = [{ name: name, url: d.pptPath }]
          // 手动设置 FileUpload 的 modelValue，虽然双向绑定会更新，但为了确保显示名称，可能需要重置一下
          materialForm.value.pptPath = [{ name: name, url: d.pptPath }]
        } else {
          materialForm.value.pptFiles = []
        }

        // 处理 PDF/Zip
        const pdfVal = d.pdfPath || ''
        materialForm.value.docPath = ''
        materialForm.value.otherPath = ''
        materialForm.value.docFiles = []
        materialForm.value.otherFiles = []

        if (pdfVal) {
          const parts = pdfVal.split('|')
          // 假设后端返回的 pdfNames 也是以 | 分隔的字符串
          const nameParts = (d.pdfNames || '').split('|')
          
          // 第一部分是 doc
          if (parts[0]) {
             const name = nameParts[0] || parts[0].split('/').pop()
             materialForm.value.docPath = [{ name: name, url: parts[0] }]
             materialForm.value.docFiles = [{ name: name, url: parts[0] }]
          }
          
          // 第二部分是 other
          if (parts[1]) {
             const name = nameParts[1] || parts[1].split('/').pop()
             materialForm.value.otherPath = [{ name: name, url: parts[1] }]
             materialForm.value.otherFiles = [{ name: name, url: parts[1] }]
          }
        }
        
        // 只有当至少有一个文件路径非空时，才显示“已提交”状态
        if (materialForm.value.docPath || materialForm.value.pptPath || materialForm.value.otherPath) {
          lastSubmittedUrl.value = d.pptPath || d.pdfPath || ''
          lastSubmitTime.value = d.submitTime || ''
          participationStatus.value = d.participationStatus || ''
        } else {
          lastSubmittedUrl.value = ''
          lastSubmitTime.value = ''
          participationStatus.value = '未提交'
        }
      })
    }
  })
}

function submitMaterial() {
  if (!materialForm.value.registerId) {
    ElMessage.warning('请先完成报名')
    return
  }
  
  const hasFiles = materialForm.value.docPath || materialForm.value.pptPath || materialForm.value.otherPath
  
  materialLoading.value = true
  
  // 构造文件信息 JSON
  const filesInfo = {
    ppt: materialForm.value.pptFiles && materialForm.value.pptFiles.length ? materialForm.value.pptFiles[0].name : '',
    doc: materialForm.value.docFiles && materialForm.value.docFiles.length ? materialForm.value.docFiles[0].name : '',
    other: materialForm.value.otherFiles && materialForm.value.otherFiles.length ? materialForm.value.otherFiles[0].name : ''
  }

  // Helper function to get URL string from potential array/object
  const getPathString = (pathVal) => {
    if (!pathVal) return ''
    if (typeof pathVal === 'string') return pathVal
    if (Array.isArray(pathVal)) {
        if (pathVal.length > 0) {
            // Check if element is object with url or just string
            const first = pathVal[0]
            if (typeof first === 'object' && first !== null) {
                return first.url || ''
            }
            return String(first)
        }
        return ''
    }
    // Handle single object case if modelValue is not array
    if (typeof pathVal === 'object' && pathVal !== null) {
        return pathVal.url || ''
    }
    return String(pathVal)
  }

  const pptPathStr = getPathString(materialForm.value.pptPath)
  const docPathStr = getPathString(materialForm.value.docPath)
  const otherPathStr = getPathString(materialForm.value.otherPath)

  // 将申报书和其他资料合并存入 pdfPath，PPT 存入 pptPath
  // Ensure we don't send just "|" if both are empty, though backend handles it
  let combinedPdfPath = ''
  if (docPathStr || otherPathStr) {
      combinedPdfPath = `${docPathStr}|${otherPathStr}`
  }

  submitMaterials({
    registerId: materialForm.value.registerId,
    pptPath: pptPathStr,
    pdfPath: combinedPdfPath,
    fileNames: JSON.stringify(filesInfo)
  }).then(() => {
    ElMessage.success(hasFiles ? '提交成功' : '已清空并保存状态')
    if (!hasFiles) {
      lastSubmittedUrl.value = ''
      lastSubmitTime.value = ''
      participationStatus.value = '未提交'
    }
    refreshStatus()
  }).catch(() => {
    ElMessage.error('提交失败')
  }).finally(() => {
    materialLoading.value = false
  })
}

function viewUrl(path) {
  if (!path) return '#'
  // 如果是合并路径，取第一个
  const realPath = path.includes('|') ? path.split('|')[0] : path
  if (!realPath) return '#'
  if (realPath.indexOf('http://') === 0 || realPath.indexOf('https://') === 0) return realPath
  return apiBase + realPath
}

function handlePreview(path) {
  if (!path) return
  let url = viewUrl(path)
  
  if (!url.startsWith('http')) {
    url = window.location.origin + url
  }
  
  const ext = path.split('.').pop().toLowerCase()
  const isLocal = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1' || window.location.hostname.startsWith('192.168.')
  
  if (['doc', 'docx', 'ppt', 'pptx', 'xls', 'xlsx'].includes(ext)) {
    if (isLocal) {
      ElMessage.warning({
        message: 'Word/PPT 在线预览需要公网环境支持。本地开发环境下，系统将为您直接下载文件。',
        duration: 5000
      })
      window.open(url, '_blank')
    } else {
      // 使用微软 Office Online 预览服务
      window.open(`https://view.officeapps.live.com/op/view.aspx?src=${encodeURIComponent(url)}`, '_blank')
    }
  } else if (ext === 'pdf' || ['jpg', 'jpeg', 'png', 'gif'].includes(ext)) {
    // 浏览器原生支持预览 PDF 和图片，无论是否本地均可
    window.open(url, '_blank')
  } else {
    ElMessage.info('该文件类型暂不支持在线预览，请下载后查看')
    window.open(url, '_blank')
  }
}

function getFileName(path) {
  if (!path) return '未知文件'
  // 如果是合并路径，取第一个
  const realPath = path.includes('|') ? path.split('|')[0] : path
  if (!realPath) return '未知文件'
  let filename = realPath.split('/').pop()
  
  // 深度清洗：移除后端自动添加的各种特征后缀 (时间戳、UUID、随机串)
  // 支持格式：文件名_20260306.docx, 文件名-a1b2c3d4.pdf 等
  const dotIndex = filename.lastIndexOf('.')
  if (dotIndex !== -1) {
    let namePart = filename.substring(0, dotIndex)
    const extPart = filename.substring(dotIndex)
    
    // 1. 匹配 _ 或 - 后跟 8位以上数字或字母组合
    namePart = namePart.replace(/[_-][a-zA-Z0-9]{8,}$/, '')
    
    // 2. 特殊处理：如果清洗后文件名为空（说明原名就是纯随机串），则保留原名
    filename = (namePart || filename.substring(0, dotIndex)) + extPart
  }
  
  return filename
}

function getFileTypeClass(path) {
  if (!path) return 'default'
  const ext = path.split('.').pop().toLowerCase()
  if (['doc', 'docx'].includes(ext)) return 'word'
  if (['ppt', 'pptx'].includes(ext)) return 'ppt'
  if (ext === 'pdf') return 'pdf'
  if (['xls', 'xlsx'].includes(ext)) return 'excel'
  if (['zip', 'rar', '7z'].includes(ext)) return 'archive'
  if (['jpg', 'jpeg', 'png', 'gif'].includes(ext)) return 'image'
  return 'default'
}

function getFileIcon(path) {
  if (!path) return 'fas fa-file-alt'
  const ext = path.split('.').pop().toLowerCase()
  if (['doc', 'docx'].includes(ext)) return 'fas fa-file-word'
  if (['ppt', 'pptx'].includes(ext)) return 'fas fa-file-powerpoint'
  if (ext === 'pdf') return 'fas fa-file-pdf'
  if (['xls', 'xlsx'].includes(ext)) return 'fas fa-file-excel'
  if (['zip', 'rar', '7z'].includes(ext)) return 'fas fa-file-archive'
  if (['jpg', 'jpeg', 'png', 'gif'].includes(ext)) return 'fas fa-file-image'
  return 'fas fa-file-alt'
}

function downloadFile(path) {
  if (!path) return
  const url = viewUrl(path)
  // 创建一个隐藏的 a 标签进行下载
  const link = document.createElement('a')
  link.href = url
  // 下载时还原纯净的文件名
  link.download = getFileName(path)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

function confirmRemoveFile(field) {
  ElMessageBox.confirm('确定要移除该文件吗？移除后需重新上传或点击更新。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    materialForm.value[field] = ''
    ElMessage.success('文件已移除')
  }).catch(() => {})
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
      materialForm.value = { registerId: '', docPath: '', pptPath: '', otherPath: '' }
      refreshStatus()
    })
    .catch(() => {})
}

function saveAdvisor() {
  if (!userStatus.value.teamId) {
    ElMessage.warning('未找到队伍信息')
    return
  }
  
  const namesStr = teacherList.value.map(t => t.name).join('、')
  const detailsJson = JSON.stringify(teacherList.value)
  
  const members = (userStatus.value.allMembers || []).map(m => ({ 
    ...m, 
    teacherName: namesStr,
    teacherDetails: detailsJson
  }))
  
  const payload = {
    competitionId: competitionId,
    teamId: userStatus.value.teamId,
    teamName: userStatus.value.teamName,
    teamMembersJson: JSON.stringify(members)
  }
  registerCompetition(payload).then(() => {
    ElMessage.success('已保存指导老师信息')
    refreshStatus()
  }).catch(err => {
    ElMessage.error(err?.message || '保存失败')
  })
}

function editTeacher(i) {
  const t = teacherList.value[i]
  tempTeacher.name = t.name || ''
  tempTeacher.gender = t.gender || ''
  tempTeacher.birthDate = t.birthDate || ''
  tempTeacher.enrollYear = t.enrollYear || ''
  tempTeacher.phone = t.phone || ''
  tempTeacher.email = t.email || ''
  editTeacherIndex.value = i
  isEditMode.value = true
  showTeacherDialog.value = true
}

function viewTeacher(i) {
  const t = teacherList.value[i]
  tempTeacher.name = t.name || ''
  tempTeacher.gender = t.gender || ''
  tempTeacher.birthDate = t.birthDate || ''
  tempTeacher.enrollYear = t.enrollYear || ''
  tempTeacher.phone = t.phone || ''
  tempTeacher.email = t.email || ''
  editTeacherIndex.value = i
  isEditMode.value = false
  showTeacherDialog.value = true
}

function deleteTeacher(i) {
  ElMessageBox.confirm('确定要删除这位指导老师吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    teacherList.value.splice(i, 1)
    saveAdvisor()
  }).catch(() => {})
}

function openAddTeacher() {
  tempTeacher.name = ''
  tempTeacher.gender = ''
  tempTeacher.birthDate = ''
  tempTeacher.enrollYear = ''
  tempTeacher.phone = ''
  tempTeacher.email = ''
  editTeacherIndex.value = null
  isEditMode.value = true
  showTeacherDialog.value = true
}

function confirmTeacherEdit() {
  if (!tempTeacher.name) {
    ElMessage.warning('请输入老师姓名')
    return
  }
  
  const newTeacher = { ...tempTeacher }
  if (editTeacherIndex.value === null) {
    teacherList.value.push(newTeacher)
  } else {
    teacherList.value[editTeacherIndex.value] = newTeacher
  }
  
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
    myStudentNo.value = u.studentNo || ''
  } catch (e) {
    myClass.value = ''
  }
})
</script>

<style scoped>
.register-page {
  padding: 0 24px 48px;
  --el-color-primary: #8b5cf6; /* 修改为主色调为图二中的紫色 */
  --el-color-primary-light: #f5f3ff;
  --panel-bg: #ffffff;
  --section-title-color: #1e293b;
  max-width: 1440px;
  margin: 0 auto;
  background-color: #f8fafc;
  min-height: 100vh;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 顶部 Banner 极致美化 */
.page-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
  padding: 18px 60px; /* 压缩内边距，使其与图一风格一致 */
  margin-bottom: 0; /* 为步骤条留出空间 */
  color: #fff;
  background: #8b5cf6; /* 修改为图二中纯正的紫色背景 */
  width: 100vw;
  margin-left: calc(50% - 50vw);
  margin-right: calc(50% - 50vw);
  border-radius: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}

.hero-decor-1, .hero-decor-2 {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0) 70%);
  pointer-events: none;
}
.hero-decor-1 { width: 400px; height: 400px; top: -150px; right: -100px; }
.hero-decor-2 { width: 300px; height: 300px; bottom: -100px; left: -50px; }

.pulse-animation {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(1); box-shadow: 0 0 0 0 rgba(52, 211, 153, 0.7); }
  70% { transform: scale(1.05); box-shadow: 0 0 0 10px rgba(52, 211, 153, 0); }
  100% { transform: scale(1); box-shadow: 0 0 0 0 rgba(52, 211, 153, 0); }
}

/* 步骤指示器 */
.process-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  background: #fff;
  width: 100vw;
  margin-left: calc(50% - 50vw);
  margin-right: calc(50% - 50vw);
  margin-bottom: 32px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
  border-bottom: 1px solid #f1f5f9;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  position: relative;
  z-index: 1;
}

.step-num {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f1f5f9;
  color: #94a3b8;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 16px;
  transition: all 0.4s;
  border: 2px solid #e2e8f0;
}

.step-label {
  font-size: 14px;
  font-weight: 700;
  color: #94a3b8;
  transition: all 0.4s;
}

.step-line {
  width: 100px;
  height: 2px;
  background: #f1f5f9;
  margin: 0 20px;
  margin-top: -24px;
}

.step-item.active .step-num {
  background: #8b5cf6;
  color: #fff;
  border-color: #8b5cf6;
  box-shadow: 0 0 15px rgba(139, 92, 246, 0.4);
  transform: scale(1.1);
}

.step-item.active .step-label {
  color: #8b5cf6;
}

.step-item.completed .step-num {
  background: #34d399;
  color: #fff;
  border-color: #34d399;
}

.step-item.completed .step-label {
  color: #059669;
}

/* 资料上传区域重塑 */
.triple-upload-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
  background: #f8fafc;
  padding: 40px 32px;
  border-radius: 32px;
  border: 2px dashed #e2e8f0;
}

.upload-item-card {
  background: #fff;
  padding: 32px 24px;
  border-radius: 24px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  transition: all 0.3s;
}

.upload-item-card :deep(.el-form-item) {
  margin-bottom: 0;
  width: 100%;
  display: flex;
  justify-content: center;
}

.upload-item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 30px rgba(0,0,0,0.08);
  border-color: var(--el-color-primary-light);
}

.upload-icon-wrapper {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-bottom: 16px;
}

.doc-icon { background: #eff6ff; color: #2563eb; }
.ppt-icon { background: #fff7ed; color: #ea580c; }
.zip-icon { background: #fdf2f8; color: #db2777; }

.upload-label {
  font-size: 16px;
  font-weight: 800;
  color: #1e293b;
  margin-bottom: 20px;
}

.upload-item-card :deep(.el-upload-dragger) {
  width: 100%;
  max-width: 320px; /* 限制宽度，防止过宽导致内容分散 */
  border-radius: 16px;
  padding: 24px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.upload-item-card :deep(.el-upload) {
  width: 100%;
  display: flex;
  justify-content: center;
}

.upload-item-card :deep(.el-form-item__content) {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  margin-left: 0 !important; /* 强制消除可能的 label 留白 */
}

.preview-action-box {
  margin-top: 12px;
  display: flex;
  justify-content: center;
  width: 100%;
}

.preview-btn {
  font-weight: 700 !important;
  font-size: 13px !important;
  color: var(--el-color-primary) !important;
  background: var(--el-color-primary-light) !important;
  padding: 6px 16px !important;
  border-radius: 10px !important;
  transition: all 0.3s !important;
}

.preview-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.15);
  background: #ede9fe !important;
}

.preview-btn i {
  margin-right: 6px;
}

/* 已上传文件极简列表风格 - 深度还原图片设计 */
.file-minimal-item {
  width: 100%;
  max-width: 420px;
  background: #ffffff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.04);
  border: 1px solid #f1f5f9;
  margin-bottom: 12px;
  transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);
}

.file-minimal-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(139, 92, 246, 0.12);
}

.item-main-content {
  display: flex;
  gap: 14px;
  margin-bottom: 12px;
}

.file-icon-solid {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  flex-shrink: 0;
}

/* 文件图标 3D 质感重构 - 对标图片风格 */
.file-icon-solid {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
  flex-shrink: 0;
  position: relative;
  /* 底部深色投影效果，营造 3D 块状感 */
  box-shadow: inset 0 -4px 0 rgba(0, 0, 0, 0.15);
}

.file-icon-solid i {
  /* 微调图标阴影增强对比度 */
  filter: drop-shadow(0 1px 1px rgba(0,0,0,0.1));
}

/* 匹配图片中的高饱和度实色 */
.file-icon-solid.word { background-color: #2196f3; }    /* Word 亮蓝色 */
.file-icon-solid.pdf { background-color: #ff4d4f; }     /* PDF 亮红色 */
.file-icon-solid.ppt { background-color: #ff9800; }     /* PPT 亮橙色 */
.file-icon-solid.excel { background-color: #4caf50; }   /* Excel 绿色 */
.file-icon-solid.archive { background-color: #795548; } /* 归档 褐色 */
.file-icon-solid.image { background-color: #9c27b0; }   /* 图片 紫色 */
.file-icon-solid.default { background-color: #607d8b; } /* 默认 蓝灰色 */

.file-details-box {
  flex: 1;
  min-width: 0;
}

.file-name-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 4px;
}

.fname-text {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  text-align: left;
}

.remove-trigger {
  font-size: 14px;
  color: #94a3b8;
  cursor: pointer;
  margin-left: 10px;
  transition: all 0.2s;
  padding: 2px;
}

.remove-trigger:hover {
  color: #ef4444;
  transform: scale(1.2) rotate(90deg);
}

.file-meta-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
}

.success-state {
  color: #10b981;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-dot {
  color: #cbd5e1;
}

.mini-progress-track {
  width: 100%;
  height: 4px;
  background: #f1f5f9;
  border-radius: 2px;
  overflow: hidden;
}

.mini-progress-fill {
  height: 100%;
  width: 100%;
}

@keyframes progressPulse {
  0% { opacity: 1; }
  50% { opacity: 0.6; }
  100% { opacity: 1; }
}

.pulse-active {
  animation: progressPulse 2s infinite ease-in-out;
}

/* 进度条颜色同步 - 使用实色以匹配图标 */
.mini-progress-fill.word { background-color: #2196f3; }
.mini-progress-fill.pdf { background-color: #f44336; }
.mini-progress-fill.ppt { background-color: #ff9800; }
.mini-progress-fill.excel { background-color: #4caf50; }
.mini-progress-fill.archive { background-color: #795548; }
.mini-progress-fill.image { background-color: #9c27b0; }
.mini-progress-fill.default { background-color: #607d8b; }

.item-actions-footer {
  display: flex;
  gap: 16px;
  justify-content: center;
  padding-top: 12px;
  border-top: 1px solid #f8fafc;
}

.mini-act-btn {
  font-size: 12px !important;
  font-weight: 700 !important;
  padding: 6px 12px !important;
  border-radius: 8px !important;
  color: #64748b !important;
  transition: all 0.2s !important;
}

.mini-act-btn:hover {
  background: #f5f3ff !important;
  color: var(--el-color-primary) !important;
}

.mini-act-btn.delete-btn:hover {
  background: #fff1f0 !important;
  color: #ef4444 !important;
}

.mini-act-btn i {
  margin-right: 4px;
  font-size: 11px;
}

.help-text {
  font-size: 13px;
  color: #64748b;
  margin-top: 12px;
  text-align: center;
  line-height: 1.5;
}

.accent-tip {
  color: var(--el-color-primary);
  font-weight: 600;
  font-size: 12px;
}

.cancel-registration-zone {
  margin-top: 48px;
  padding: 32px 0 0;
  border-top: 1px dashed #e2e8f0;
  display: flex;
  justify-content: center;
  width: 100%;
}

.cancel-btn-text {
  font-size: 14px;
  color: #e11d48 !important;
  background: #fff1f2 !important;
  border: 1px solid #fecdd3 !important;
  border-radius: 24px !important;
  padding: 10px 32px !important;
  font-weight: 800 !important;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 4px 12px rgba(225, 29, 72, 0.08);
  display: flex;
  align-items: center;
  gap: 10px;
}

.cancel-btn-text:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 10px 20px rgba(225, 29, 72, 0.15);
  background: #ffe4e6 !important;
  border-color: #fda4af !important;
}

.cancel-btn-text :deep(i) {
  font-size: 16px;
}

/* 弹窗高级美化 */
:deep(.premium-dialog) {
  border-radius: 28px !important;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
  border: 1px solid rgba(255, 255, 255, 0.8);
}

:deep(.premium-dialog .el-dialog__header) {
  margin: 0;
  padding: 24px 32px;
  background: #f8fafc;
  border-bottom: 1px solid #f1f5f9;
}

:deep(.premium-dialog .el-dialog__title) {
  font-weight: 900;
  color: #1e293b;
  font-size: 20px;
  letter-spacing: -0.5px;
}

.dialog-body-scroller {
  padding: 0 32px 32px;
  max-height: 70vh;
  overflow-y: auto;
  background-image: radial-gradient(at 0% 0%, rgba(99, 102, 241, 0.03) 0px, transparent 50%),
                    radial-gradient(at 100% 100%, rgba(124, 77, 255, 0.03) 0px, transparent 50%);
}

.dialog-header-accent {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px 0;
  margin-bottom: 12px;
  border-bottom: 1px dashed #e2e8f0;
}

.accent-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%);
  color: #8b5cf6;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 8px 16px rgba(139, 92, 246, 0.1);
}

.accent-text h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  color: #1e293b;
}

.accent-text p {
  margin: 4px 0 0;
  font-size: 13px;
  color: #94a3b8;
}

.form-section-card {
  background: #ffffff;
  border: 1px solid #f1f5f9;
  border-radius: 20px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
}

.custom-input :deep(.el-input__wrapper) {
  background-color: #f8fafc !important;
  border: 1px solid #f1f5f9 !important;
  box-shadow: none !important;
  border-radius: 12px !important;
  transition: all 0.3s;
}

.custom-input :deep(.el-input__wrapper:hover) {
  background-color: #f1f5f9 !important;
  border-color: #e2e8f0 !important;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  background-color: #ffffff !important;
  border-color: #8b5cf6 !important;
  box-shadow: 0 0 0 4px rgba(139, 92, 246, 0.1) !important;
}

.icon-fade {
  color: #94a3b8;
  font-size: 14px;
}

.premium-form :deep(.el-form-item__label) {
  font-weight: 800;
  color: #475569;
  font-size: 13px;
  margin-bottom: 8px;
  padding-left: 4px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.premium-radio-group {
  width: 100%;
  display: flex;
  gap: 12px;
}

.premium-radio-group :deep(.el-radio-button__inner) {
  flex: 1;
  border-radius: 12px !important;
  border: 1px solid #f1f5f9 !important;
  background: #f8fafc !important;
  color: #64748b !important;
  box-shadow: none !important;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  transition: all 0.3s;
}

.premium-radio-group :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #8b5cf6 !important;
  color: #ffffff !important;
  border-color: #8b5cf6 !important;
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.3) !important;
}

.dialog-footer-premium {
  padding: 12px 32px 32px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: #ffffff;
}

.btn-cancel {
  border-radius: 14px !important;
  padding: 10px 24px !important;
  font-weight: 700 !important;
  border: 1px solid #e2e8f0 !important;
}

.btn-confirm {
  border-radius: 14px !important;
  padding: 10px 28px !important;
  font-weight: 800 !important;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%) !important;
  border: none !important;
  box-shadow: 0 8px 15px rgba(139, 92, 246, 0.25);
}

/* 邀请弹窗特有 */
.invite-dialog-content {
  text-align: center;
  padding: 20px 0;
}

.invite-icon {
  width: 80px;
  height: 80px;
  background: #f5f3ff;
  color: #8b5cf6;
  border-radius: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin: 0 auto 24px;
}

.invite-tip {
  font-size: 15px;
  color: #64748b;
  margin-bottom: 24px;
  font-weight: 500;
}

.invite-input :deep(.el-input__wrapper) {
  border-radius: 16px !important;
  height: 48px;
}

.back-btn-premium {
  background: rgba(255, 255, 255, 0.2) !important;
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  color: #fff !important;
  backdrop-filter: blur(8px);
  transition: all 0.3s;
}

.back-btn-premium:hover {
  background: rgba(255, 255, 255, 0.3) !important;
  transform: translateX(-5px);
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(520px, 1fr));
  gap: 24px;
}

.info-card {
  width: 100%;
  max-width: 520px;
  height: 200px;
  background: #ffffff;
  border-radius: 24px;
  border: 1px solid #f1f5f9;
  position: relative;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  display: flex;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
}

.info-card:hover {
  transform: translateY(-8px) scale(1.01);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.1);
}

/* 按钮美化 */
.actions-line-modern :deep(.el-button--success) {
  padding: 12px 32px;
  font-size: 16px;
  font-weight: 800;
  border-radius: 14px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
  transition: all 0.3s;
}

.actions-line-modern :deep(.el-button--success:hover) {
  transform: translateY(-2px);
  box-shadow: 0 12px 25px rgba(16, 185, 129, 0.4);
}

.hero-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.hero-title i {
  font-size: 24px; /* 减小图标大小 */
  background: rgba(255, 255, 255, 0.2);
  padding: 8px; /* 减小内边距 */
  border-radius: 12px;
  backdrop-filter: blur(4px);
}

.hero-title h1 {
  font-size: 24px; /* 减小标题字号 */
  font-weight: 800;
  margin: 0;
  letter-spacing: -0.5px;
  text-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.hero-desc {
  margin-top: 6px; /* 减小与标题的间距 */
  font-size: 14px; /* 减小描述文字字号 */
  opacity: 0.85;
  max-width: 800px;
  line-height: 1.4;
}

.hero-meta {
  display: flex;
  gap: 12px;
  margin-top: 10px; /* 减小标签栏与上方的间距 */
}

.hero-chip {
  background: rgba(255, 255, 255, 0.15) !important;
  border: 1px solid rgba(255, 255, 255, 0.2) !important;
  color: #fff !important;
  font-weight: 600 !important;
  border-radius: 8px !important;
  padding: 0 12px !important;
  height: 28px !important; /* 减小标签高度 */
  line-height: 26px !important;
  font-size: 12px !important;
}

/* 提示栏美化 */
.guidance {
  margin-bottom: 24px;
}
.guidance :deep(.el-alert) {
  border-radius: 16px;
  padding: 14px 24px;
  border: 1px solid #e2e8f0;
  background-color: #fff;
  box-shadow: 0 4px 15px rgba(0,0,0,0.02);
}

/* 卡片容器面板 */
.panel {
  margin-bottom: 32px;
}
.panel :deep(.el-card) {
  border-radius: 24px;
  border: 1px solid #f1f5f9;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.03) !important;
  overflow: visible;
}

.panel :deep(.el-card__header) {
  border-bottom: 1px solid #f8fafc;
  padding: 24px 32px;
}

.card-header {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: 800;
  color: var(--section-title-color);
}

.card-icon {
  margin-right: 12px;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light);
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

/* 指导老师与学生卡片 */
.section-title-wrapper {
  display: flex;
  align-items: center;
  margin: 32px 0 20px;
  padding-left: 8px;
}

.section-icon {
  font-size: 20px;
  color: var(--el-color-primary);
  margin-right: 12px;
}

.section-title {
  font-size: 18px;
  font-weight: 800;
  color: #334155;
  letter-spacing: -0.3px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(520px, 1fr));
  gap: 24px;
}

.info-card {
  width: 100%;
  max-width: 520px;
  height: 200px;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.9) 0%, rgba(250, 251, 255, 0.95) 100%);
  backdrop-filter: blur(10px);
  border-radius: 28px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  position: relative;
  transition: all 0.5s cubic-bezier(0.23, 1, 0.32, 1);
  display: flex;
  overflow: hidden;
  box-shadow: 
    0 4px 15px rgba(0, 0, 0, 0.03),
    0 10px 30px rgba(99, 102, 241, 0.04);
}

.info-card:hover {
  transform: translateY(-10px) scale(1.02);
  border-color: rgba(99, 102, 241, 0.2);
  box-shadow: 
    0 20px 40px rgba(0, 0, 0, 0.06),
    0 15px 25px rgba(99, 102, 241, 0.08);
}

/* 扫光特效 */
.card-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 50%;
  height: 100%;
  background: linear-gradient(
    to right,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.4) 50%,
    rgba(255, 255, 255, 0) 100%
  );
  transform: skewX(-25deg);
  transition: none;
  pointer-events: none;
  z-index: 5;
}

.info-card:hover .card-shine {
  left: 150%;
  transition: all 0.8s ease-in-out;
}

.clickable-card {
  cursor: pointer;
}

.card-body {
  display: flex;
  align-items: center;
  padding: 24px 32px;
  width: 100%;
  z-index: 2;
}

/* 头像设计升级 */
.avatar-container-outer {
  margin-right: 28px;
}

.avatar-circle-modern {
  width: 110px;
  height: 110px;
  border-radius: 34px; /* 更加平滑的方圆 */
  overflow: hidden;
  background: #fff;
  border: 4px solid #fff;
  box-shadow: 
    0 8px 20px rgba(0, 0, 0, 0.05),
    inset 0 0 0 1px rgba(0, 0, 0, 0.02);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  position: relative;
}

.info-card:hover .avatar-circle-modern {
  transform: scale(1.08) rotate(-3deg);
  box-shadow: 
    0 15px 30px rgba(99, 102, 241, 0.15),
    0 0 0 4px rgba(99, 102, 241, 0.05);
}

.teacher-avatar {
  background: linear-gradient(135deg, #f5f3ff 0%, #ede9fe 100%);
  color: #8b5cf6;
  font-size: 48px;
}

.avatar-img-modern {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 文本信息设计升级 */
.info-lines-modern {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.name-line {
  font-size: 26px;
  font-weight: 900;
  color: #1e293b;
  margin-bottom: 8px;
  letter-spacing: -0.8px;
  background: linear-gradient(to right, #1e293b, #475569);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.detail-line {
  font-size: 15px;
  display: flex;
  align-items: center;
  line-height: 1.4;
}

.detail-line .label {
  color: #94a3b8;
  font-weight: 500;
}

.detail-line .value {
  color: #475569;
  font-weight: 600;
}

.icon-accent {
  width: 22px;
  font-size: 14px;
  color: #8b5cf6;
  opacity: 0.7;
}

.tip-line {
  font-size: 12px;
  color: #cbd5e1;
  margin-top: 10px;
  font-style: normal;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
}

.tip-line::before {
  content: '•';
  color: #8b5cf6;
}

/* 徽章设计升级 */
.card-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  padding: 5px 14px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  z-index: 10;
  transition: all 0.3s;
}

.info-card:hover .card-badge {
  transform: translateY(32px);
  opacity: 0.7;
}

.teacher-badge { background: #f5f3ff; color: #7c3aed; border: 1px solid rgba(124, 58, 237, 0.1); }
.leader-badge { background: #fffbeb; color: #b45309; border: 1px solid rgba(245, 158, 11, 0.1); }
.member-badge { background: #f8fafc; color: #64748b; border: 1px solid rgba(148, 163, 184, 0.1); }

/* 悬浮操作按钮升级 */
.card-actions-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  opacity: 0;
  transform: translateY(-10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 20;
}

.info-card:hover .card-actions-overlay {
  opacity: 1;
  transform: translateY(0);
}

.action-btn-mini {
  width: 28px !important;
  height: 28px !important;
  min-height: 28px !important;
  padding: 0 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none !important;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1) !important;
  transition: all 0.2s !important;
}

.action-btn-mini:hover {
  transform: scale(1.15);
}

.action-btn-mini i {
  font-size: 12px;
}

/* 队长卡片特殊侧边 */
.leader-card-modern {
  border-left: 6px solid #f59e0b !important;
}

/* 添加卡片极致美化升级 */
.add-card-modern {
  cursor: pointer;
  border: 2px dashed #e2e8f0 !important;
  background: rgba(255, 255, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 28px;
  transition: all 0.4s !important;
}

.add-card-modern:hover {
  border-color: #8b5cf6 !important;
  background: #f5f3ff;
  transform: translateY(-10px);
}

.plus-circle {
  width: 60px;
  height: 60px;
  border-radius: 22px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: #94a3b8;
  font-size: 24px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.add-card-modern:hover .plus-circle {
  background: #8b5cf6;
  color: #fff;
  transform: rotate(90deg) scale(1.1);
  box-shadow: 0 10px 25px rgba(139, 92, 246, 0.3);
}

.add-text {
  font-weight: 800;
  color: #64748b;
  font-size: 16px;
  letter-spacing: -0.2px;
}

.hero-actions :deep(.el-button) {
  height: 44px;
  padding: 0 24px;
  border-radius: 12px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

/* 响应式适配 */
@media (max-width: 768px) {
  .page-hero {
    padding: 24px;
    flex-direction: column;
    text-align: center;
  }
  .hero-title {
    justify-content: center;
  }
  .card-grid {
    grid-template-columns: 1fr;
  }
}
</style>
