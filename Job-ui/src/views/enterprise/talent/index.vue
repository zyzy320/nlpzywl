<template>
  <div class="ent-page talent-page">
    <PageHeader
      title="人才管理"
      subtitle="简历解析与人岗匹配诊断"
      :show-eyebrow="false"
      @refresh="loadData"
    />

    <div class="talent-layout">
      <!-- 左侧：候选人列表 -->
      <section class="ent-card talent-left">
        <!-- 筛选栏（已增强视觉与紧凑度） -->
        <div class="talent-filter">
          <el-select
            v-model="stageFilter"
            placeholder="审核状态"
            size="large"
            clearable
          >
            <el-option label="待面试" value="pending_interview" />
            <el-option label="通过" value="passed" />
            <el-option label="待定" value="uncertain" />
            <el-option label="不合格" value="unqualified" />
          </el-select>
          <el-select
            v-model="jobFilter"
            placeholder="应聘岗位"
            size="large"
            clearable
          >
            <el-option label="全部岗位" value="" />
            <el-option v-for="j in jobOptions" :key="j" :label="j" :value="j" />
          </el-select>
          <el-select v-model="sortBy" size="large">
            <el-option label="按匹配度" value="match" />
            <el-option label="按投递时间" value="time" />
          </el-select>
        </div>

        <el-skeleton v-if="loading" :rows="6" animated />
        <div v-else class="cand-list">
          <div
            v-for="c in filteredCandidates"
            :key="c.id"
            class="cand-item"
            :class="{ active: current && current.id === c.id }"
            @click="selectCandidate(c)"
          >
            <div class="cand-item__ring">
              <!-- 与右侧诊断保持同一套算分口径 -->
              <el-progress
                type="circle"
                :percentage="displayScore(c)"
                :width="46"
                :stroke-width="5"
                :color="matchColor(displayScore(c))"
              />
            </div>
            <div class="cand-item__info">
              <div class="cand-item__top">
                <strong>{{ c.name }}</strong>
                <span class="ent-tag" :class="stageTag(candidateStage(c))">{{
                  stageText(candidateStage(c))
                }}</span>
              </div>
              <p class="cand-item__job">{{ c.applyJob }}</p>
              <div class="cand-item__meta">
                <span :class="parseTag(c.parseStatus)">{{
                  parseText(c.parseStatus)
                }}</span>
                <span v-if="c.parseStatus === 'success'"
                  >技能覆盖 {{ c.skillCoverage }}%</span
                >
              </div>
              <div v-if="c.gaps.length" class="cand-item__gaps">
                <span
                  v-for="g in c.gaps.slice(0, 3)"
                  :key="g"
                  class="ent-tag ent-tag--danger"
                  >{{ g }}</span
                >
              </div>
              <span class="conclusion" :class="c.conclusion">{{
                conclusionText(c.conclusion)
              }}</span>
            </div>
          </div>
          <el-empty
            v-if="!filteredCandidates.length"
            description="暂无候选人"
          />
        </div>
      </section>

      <!-- 右侧：诊断详情 -->
      <section class="ent-card talent-right">
        <el-empty v-if="!current" description="请选择候选人查看诊断" />
        <el-empty
          v-else-if="!diagnosis"
          :description="
            current.parseStatus === 'parsing'
              ? `${current.name}的简历正在解析，请稍候`
              : `${current.name}暂无可用的诊断数据`
          "
        />
        <div v-else class="diag">
          <!-- 候选人信息 -->
          <div class="diag__head">
            <div class="diag__head-main">
              <div class="diag__section-label">候选人概览</div>
              <div class="diag__name-row">
                <h2>{{ diagnosis.name }}</h2>
                <span class="reco-badge" :class="currentConclusion">
                  <i class="fa fa-star"></i>
                  {{ conclusionText(currentConclusion) }}
                </span>
              </div>
              <div class="diag__job-line">
                <span class="diag__job"
                  ><i class="fa fa-briefcase"></i> 应聘
                  {{ current.applyJob }}</span
                >
                <button
                  type="button"
                  class="diag__job-btn"
                  title="查看岗位信息"
                  @click="openJobDialog"
                >
                  <i class="fa fa-briefcase"></i> 岗位信息
                </button>
              </div>
              <div class="diag__sub">
                <span v-if="currentJobMeta.department" class="diag__job-meta">
                  <i class="fa fa-sitemap"></i>
                  {{ currentJobMeta.department }}：{{
                    currentJobMeta.owner || "待指派"
                  }}
                </span>
              </div>
              <div v-if="diagnosis.profile" class="diag__basics">
                <el-tooltip
                  v-if="diagnosis.profile.education"
                  :content="diagnosis.profile.education"
                  placement="top"
                  effect="light"
                  popper-class="diag__education-tooltip"
                  :show-after="260"
                >
                  <span class="diag__basic-item diag__basic-item--education">
                    <i class="fa fa-graduation-cap"></i>
                    <small>学历</small>
                    <b>{{ diagnosis.profile.education }}</b>
                  </span>
                </el-tooltip>
                <span>
                  <i class="fa fa-map-marker"></i>
                  <small>所在地</small>
                  <b>{{ diagnosis.profile.location }}</b>
                </span>
                <span v-if="diagnosis.profile.expectedSalary">
                  <i class="fa fa-jpy"></i>
                  <small>期望</small>
                  <b>{{ diagnosis.profile.expectedSalary }}</b>
                </span>
              </div>
              <div class="diag__actions">
                <el-button
                  type="primary"
                  plain
                  size="small"
                  :loading="previewLoading"
                  @click="previewResume"
                >
                  <i class="fa fa-eye"></i>
                  {{ previewLoading ? "加载中…" : "预览简历" }}
                </el-button>
                <el-button
                  type="primary"
                  size="small"
                  :loading="downloading"
                  @click="handleDownload"
                >
                  <i class="fa fa-download"></i>
                  {{ downloading ? "下载中…" : "下载简历" }}
                </el-button>
              </div>
            </div>
            <div class="diag__score">
              <el-progress
                type="dashboard"
                :percentage="currentScore"
                :width="120"
                :stroke-width="10"
                :color="matchColor(currentScore)"
              >
                <template #default="{ percentage }">
                  <span
                    class="diag__score-num"
                    :style="{ color: matchColor(currentScore) }"
                    >{{ percentage }}</span
                  >
                  <span class="diag__score-label">综合匹配</span>
                </template>
              </el-progress>
              <div class="diag__reco-line" :class="currentConclusion">
                {{ recoDesc(currentConclusion) }}
              </div>
            </div>
            <div class="diag__review diag__review--side">
              <div class="diag__review-status">
                <span>当前状态</span>
                <strong class="ent-tag" :class="stageTag(currentStage)">
                  {{ stageText(currentStage) }}
                </strong>
              </div>
              <div class="diag__review-head">
                <h4><i class="fa fa-gavel"></i> 人工审核</h4>
              </div>
              <div class="review-options">
                <label
                  v-for="opt in reviewOptions"
                  :key="opt.value"
                  class="review-option"
                  :class="[opt.value, { checked: reviewChoice === opt.value }]"
                >
                  <input
                    v-model="reviewChoice"
                    type="radio"
                    :value="opt.value"
                  />
                  <i :class="opt.icon"></i>
                  <span>{{ opt.label }}</span>
                </label>
              </div>
              <el-button
                class="diag__review-submit"
                type="primary"
                size="small"
                :loading="reviewSaving"
                @click="submitReview"
              >
                提交审核
              </el-button>
            </div>
          </div>

          <!-- 人才画像 -->
          <div class="candidate-assessment" v-if="assessmentMetrics.length">
            <div class="assessment-portrait-panel">
              <div class="portrait-dims">
                <div
                  v-for="item in assessmentMetrics"
                  :key="`portrait-${item.label}`"
                  class="portrait-dim"
                >
                  <div class="portrait-dim__top">
                    <span>{{ item.label }}</span>
                    <b :style="{ color: matchColor(item.score) }">{{
                      item.score
                    }}</b>
                  </div>
                  <div class="portrait-dim__track">
                    <!-- 基准线用于直观对比候选人得分与岗位要求 -->
                    <i
                      class="portrait-dim__fill"
                      :style="{
                        width: `${item.score}%`,
                        background: matchColor(item.score),
                      }"
                    ></i>
                    <em
                      class="portrait-dim__target"
                      :style="{ left: `${item.target}%` }"
                      :title="`岗位基准 ${item.target}`"
                    ></em>
                  </div>
                  <span
                    class="portrait-dim__status"
                    :class="item.statusClass"
                    >{{ item.status }}</span
                  >
                </div>
              </div>

              <div class="portrait-legend">
                <span><i class="candidate-dot"></i>候选人得分</span>
                <span><i class="requirement-dot"></i>岗位基准</span>
              </div>
            </div>

            <div class="assessment-table-panel">
              <div class="assessment-panel__head">
                <div>
                  <small>DETAILS</small>
                  <h3>指标明细</h3>
                </div>
                <div class="assessment-tools">
                  <span v-if="metricSaving" class="assessment-save-state">保存中</span>
                  <span class="assessment-count"
                    >{{ assessmentMetrics.length }}项</span
                  >
                  <el-button
                    link
                    type="primary"
                    size="small"
                    @click="metricDetailVisible = true"
                  >
                    查看详情
                  </el-button>
                  <el-button
                    v-if="hasScoreOverrides"
                    link
                    type="primary"
                    size="small"
                    @click="resetMetricOverrides"
                  >
                    恢复默认
                  </el-button>
                </div>
              </div>
              <div class="assessment-table assessment-table--editable">
                <div class="assessment-table__row assessment-table__row--head">
                  <span>评估项</span>
                  <span>岗位达标基准</span>
                  <span>候选人情况</span>
                  <span>基础分</span>
                  <span>候选人分</span>
                  <span>判断</span>
                </div>
                <div
                  v-for="item in assessmentMetrics"
                  :key="item.label"
                  class="assessment-table__row"
                >
                  <span class="metric-name">{{ item.label }}</span>
                  <el-tooltip
                    :content="item.jobStandard"
                    placement="top"
                    effect="light"
                    popper-class="metric-detail-tooltip"
                    :show-after="260"
                  >
                    <span class="metric-standard">{{ item.jobStandard }}</span>
                  </el-tooltip>
                  <el-tooltip
                    :content="item.candidateFact"
                    placement="top"
                    effect="light"
                    popper-class="metric-detail-tooltip"
                    :show-after="260"
                  >
                    <span class="metric-fact">{{ item.candidateFact }}</span>
                  </el-tooltip>
                  <span class="metric-target">
                    <el-input-number
                      :model-value="item.target"
                      :min="0"
                      :max="100"
                      :step="1"
                      size="small"
                      controls-position="right"
                      @update:model-value="
                        (val) => updateMetricScore(item.label, 'target', val)
                      "
                    />
                  </span>
                  <span class="metric-score">
                    <!-- 候选人分可人工校准，改动后立即重算综合匹配度与推荐结论 -->
                    <el-input-number
                      :model-value="item.score"
                      :min="0"
                      :max="100"
                      :step="1"
                      size="small"
                      controls-position="right"
                      @update:model-value="
                        (val) => updateMetricScore(item.label, 'score', val)
                      "
                    />
                  </span>

                  <span class="metric-status" :class="item.statusClass">{{
                    item.status
                  }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 技能缺口与匹配矩阵 -->
          <div class="talent-skill-fit" v-if="skillMatrixRows.length">
            <div class="skill-funnel-card">
              <div class="funnel-heading">
                <div>
                  <small>SKILL GAP FUNNEL</small>
                  <h3>技能缺口漏斗</h3>
                </div>
                <span
                  >综合匹配度 <b>{{ currentScore }}%</b></span
                >
              </div>
              <div class="skill-funnel" aria-label="技能缺口漏斗图">
                <div
                  v-for="stage in skillFunnelStages"
                  :key="stage.key"
                  class="funnel-stage"
                  :class="stage.tone"
                >
                  <div class="funnel-stage__meta">
                    <span>{{ stage.label }}</span>
                    <strong>{{ stage.count }} 项</strong>
                  </div>
                  <div class="funnel-bar-track">
                    <i :style="{ width: `${stage.width}%` }"></i>
                  </div>
                  <div class="funnel-skills">
                    <span
                      v-for="skill in stage.skills"
                      :key="`${stage.key}-${skill}`"
                      >{{ skill }}</span
                    >
                    <em v-if="!stage.skills.length">{{ stage.emptyText }}</em>
                    <button
                      v-if="stage.hasMore"
                      type="button"
                      class="funnel-expand-button"
                      :aria-expanded="stage.expanded"
                      @click="toggleFunnelStage(stage.key)"
                    >
                      <template v-if="stage.expanded">收起</template>
                      <template v-else>展开其余 {{ stage.moreCount }} 项</template>
                    </button>
                  </div>
                </div>
              </div>
              <div class="funnel-summary">
                <div>
                  <span>命中率</span>
                  <strong>{{ skillCoveragePercent }}%</strong>
                </div>
                <div>
                  <span>优先补齐</span>
                  <strong>{{
                    priorityMissingSkills.join("、") || "暂无缺口"
                  }}</strong>
                </div>
              </div>
            </div>

            <div class="skill-matrix-card">
              <div class="evaluation-card-head">
                <div>
                  <small>SKILL MATRIX</small>
                  <h3>技能匹配矩阵</h3>
                </div>
                <span
                  >{{ coveredSkillCount }}/{{
                    skillMatrixRows.length
                  }}
                  项覆盖</span
                >
              </div>
              <div class="skill-matrix-table">
                <header>
                  <span>技能</span><span>岗位要求</span><span>候选人掌握</span
                  ><span>差距</span><span>匹配状态</span>
                </header>
                <div
                  v-for="item in skillMatrixRows"
                  :key="item.skill"
                  class="skill-matrix-row"
                >
                  <strong>{{ item.skill }}</strong>
                  <span>{{ item.requiredLevel }}</span>
                  <span>{{ item.candidateLevel }}</span>
                  <span>{{ formatSkillGap(item.gap) }}</span>
                  <em :class="item.statusClass"><i></i>{{ item.status }}</em>
                </div>
              </div>
            </div>
          </div>

        </div>
      </section>
    </div>

    <!-- 简历预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      title="简历预览"
      width="820px"
      class="resume-preview-dialog"
      append-to-body
    >
      <div v-if="resumePreview" class="resume-preview">
        <div class="resume-preview__source">
          <span class="ent-tag ent-tag--primary">{{
            resumePreview.sourceLabel
          }}</span>
          <span>{{ resumePreview.fileName }}</span>
          <a
            v-if="resumePreview.previewUrl"
            :href="resumePreview.previewUrl"
            target="_blank"
            rel="noopener noreferrer"
          >
            打开原文件
          </a>
        </div>

        <iframe
          v-if="previewIsPdf && resumePreview.previewUrl"
          :src="resumePreview.previewUrl"
          class="resume-pdf-frame"
          title="PDF 简历预览"
        ></iframe>

        <div v-else class="resume-paper">
          <div class="resume-paper__head">
            <img
              v-if="resumeData.photoUrl"
              :src="resumeData.photoUrl"
              class="resume-paper__photo"
              alt="个人照片"
            />
            <div>
              <h3>{{ resumeData.name || current?.name }}</h3>
              <p v-if="targetPositionText" class="resume-paper__title">
                {{ targetPositionText }}
              </p>
            </div>
            <div
              v-if="resumeData.phone || resumeData.email || resumeData.city"
              class="resume-paper__contact"
            >
              <span v-if="resumeData.phone"
                ><i class="fa fa-phone"></i> {{ resumeData.phone }}</span
              >
              <span v-if="resumeData.email"
                ><i class="fa fa-envelope-o"></i> {{ resumeData.email }}</span
              >
              <span v-if="resumeData.city"
                ><i class="fa fa-map-marker"></i> {{ resumeData.city }}</span
              >
            </div>
          </div>

          <div
            v-if="
              resumeData.education || resumeData.workYears || targetPositionText
            "
            class="resume-paper__basics"
          >
            <div v-if="resumeData.education">
              <label>学历</label><span>{{ resumeData.education }}</span>
            </div>
            <div v-if="resumeData.workYears">
              <label>工作经验</label><span>{{ resumeData.workYears }}</span>
            </div>
            <div v-if="targetPositionText">
              <label>求职意向</label><span>{{ targetPositionText }}</span>
            </div>
          </div>

          <div
            v-if="resumeData.professionalSummary"
            class="resume-paper__section"
          >
            <h4>个人简介</h4>
            <p class="resume-paper__text">
              {{ resumeData.professionalSummary }}
            </p>
          </div>

          <div
            v-if="resumeData.educationExperience"
            class="resume-paper__section"
          >
            <h4>教育背景</h4>
            <p class="resume-paper__text">
              {{ resumeData.educationExperience }}
            </p>
          </div>

          <div v-if="resumeData.workExperience" class="resume-paper__section">
            <h4>工作经历</h4>
            <p class="resume-paper__text">{{ resumeData.workExperience }}</p>
          </div>

          <div
            v-if="resumeData.projectExperience"
            class="resume-paper__section"
          >
            <h4>项目经历</h4>
            <p class="resume-paper__text">{{ resumeData.projectExperience }}</p>
          </div>

          <div v-if="resumeSkills.length" class="resume-paper__section">
            <h4>专业技能</h4>
            <div class="resume-paper__skills">
              <span
                v-for="skill in resumeSkills"
                :key="skill"
                class="ent-tag ent-tag--primary"
                >{{ skill }}</span
              >
            </div>
          </div>

          <div v-if="resumeCertificates.length" class="resume-paper__section">
            <h4>获奖证书</h4>
            <div class="resume-paper__certificates">
              <div
                v-for="(certificate, index) in resumeCertificates"
                :key="certificateName(certificate, index)"
                class="resume-certificate"
              >
                <img
                  v-if="certificateImage(certificate)"
                  :src="certificateUrl(certificate)"
                  :alt="certificateName(certificate, index)"
                />
                <a
                  v-else-if="certificateUrl(certificate)"
                  :href="certificateUrl(certificate)"
                  target="_blank"
                  rel="noopener noreferrer"
                  >{{ certificateName(certificate, index) }}</a
                >
                <span v-else>{{ certificateName(certificate, index) }}</span>
              </div>
            </div>
          </div>

          <p v-if="!resumePreview.hasOriginalFile" class="resume-paper__tip">
            该历史人才没有保留原始文件，下载时将生成 Word 简历摘要。
          </p>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button
          type="primary"
          :loading="downloading"
          @click="handleDownload"
        >
          <i class="fa fa-download"></i> 下载完整简历
        </el-button>
      </template>
    </el-dialog>
    <el-dialog
      v-model="metricDetailVisible"
      title="指标明细详情"
      width="1180px"
      class="metric-detail-dialog"
      destroy-on-close
    >
      <div class="metric-detail-summary">
        <span>候选人：{{ diagnosis?.name || current?.name || "-" }}</span>
        <span>综合匹配：{{ currentScore }}%</span>
        <span :class="['metric-detail-summary__reco', currentConclusion]">
          {{ conclusionText(currentConclusion) }}
        </span>
        <span v-if="metricSaving">保存中</span>
      </div>
      <div class="metric-detail-scroll">
        <div class="metric-detail-table">
          <div class="metric-detail-table__row metric-detail-table__row--head">
            <span>评估项</span>
            <span>岗位达标基准</span>
            <span>候选人情况</span>
            <span>基础分</span>
            <span>候选人分</span>
            <span>判断</span>
          </div>
          <div
            v-for="item in assessmentMetrics"
            :key="`detail-${item.label}`"
            class="metric-detail-table__row"
          >
            <span class="metric-name">{{ item.label }}</span>
            <span class="metric-detail-text">{{ item.jobStandard }}</span>
            <span class="metric-detail-text">{{ item.candidateFact }}</span>
            <span class="metric-target">
              <el-input-number
                :model-value="item.target"
                :min="0"
                :max="100"
                :step="1"
                size="small"
                controls-position="right"
                @update:model-value="
                  (val) => updateMetricScore(item.label, 'target', val)
                "
              />
            </span>
            <span class="metric-score">
              <el-input-number
                :model-value="item.score"
                :min="0"
                :max="100"
                :step="1"
                size="small"
                controls-position="right"
                @update:model-value="
                  (val) => updateMetricScore(item.label, 'score', val)
                "
              />
            </span>
            <span class="metric-status" :class="item.statusClass">{{
              item.status
            }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="metricDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <!-- 岗位信息弹窗（数据来源：岗位发布） -->
    <el-dialog
      v-model="jobDialogVisible"
      title="岗位信息"
      width="760px"
      class="job-info-dialog"
      append-to-body
      align-center
    >
      <el-skeleton v-if="jobDialogLoading" :rows="8" animated />
      <el-empty
        v-else-if="!jobDetail"
        description="未找到该岗位在「岗位发布」中的信息"
      />
      <div v-else class="job-info">
        <div class="job-info__head">
          <div>
            <h3>{{ jobDetail.name }}</h3>
            <div class="job-info__tags">
              <span class="ent-tag ent-tag--primary">{{
                jobStatusText(jobDetail.status)
              }}</span>
              <span v-if="jobDetail.department" class="ent-tag">{{
                jobDetail.department
              }}</span>
              <span v-if="jobDetail.level" class="ent-tag">{{
                jobDetail.level
              }}</span>
            </div>
          </div>
          <div class="job-info__salary">
            <small>薪资范围</small>
            <strong>{{ jobDetail.salary || "面议" }}</strong>
          </div>
        </div>

        <div class="job-info__meta">
          <div>
            <small>工作城市</small><span>{{ jobDetail.city || "待定" }}</span>
          </div>
          <div>
            <small>经验要求</small
            ><span>{{ jobDetail.experience || "不限" }}</span>
          </div>
          <div>
            <small>学历要求</small
            ><span>{{ jobDetail.education || "不限" }}</span>
          </div>
          <div>
            <small>招聘人数</small
            ><span>{{ jobDetail.headcount || 1 }} 人</span>
          </div>
          <div>
            <small>收到简历</small
            ><span>{{ jobDetail.applicants || 0 }} 份</span>
          </div>
          <div>
            <small>平均匹配</small><span>{{ jobDetail.avgMatch || 0 }}%</span>
          </div>
        </div>

        <div v-if="jobResponsibilities.length" class="job-info__section">
          <h4><i class="fa fa-list-ol"></i> 岗位职责</h4>
          <ol class="job-info__list">
            <li
              v-for="(item, index) in jobResponsibilities"
              :key="`duty-${index}`"
            >
              {{ item }}
            </li>
          </ol>
        </div>

        <div v-if="jobRequirements.length" class="job-info__section">
          <h4><i class="fa fa-check-square-o"></i> 任职要求</h4>
          <ul class="job-info__list job-info__list--check">
            <li v-for="(item, index) in jobRequirements" :key="`req-${index}`">
              {{ item }}
            </li>
          </ul>
        </div>

        <div v-if="jobRequiredSkills.length" class="job-info__section">
          <h4><i class="fa fa-bolt"></i> 核心技能</h4>
          <div class="job-info__skills">
            <div
              v-for="skill in jobRequiredSkills"
              :key="skill.name"
              class="job-info__skill"
            >
              <div>
                <b>{{ skill.name }}</b
                ><span>{{ skill.level }}</span>
              </div>
              <div class="job-info__skill-track">
                <i :style="{ width: `${skill.weight}%` }"></i>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="jobDialogVisible = false">关闭</el-button>
        <el-button v-if="jobDetail" type="primary" @click="goJobDetail"
          >查看岗位详情页</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount,
  nextTick,
  watch,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import * as echarts from "echarts";
import { ElMessage, ElMessageBox } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import {
  getCandidates,
  getCandidateDiagnosis,
  getResumePreview,
  saveRemark,
  downloadResume,
  deleteCandidate,
  updateCandidateStage,
  updateCandidateMetrics,
} from "@/api/enterprise/talent";
import {
  getEnterpriseJobs,
  getEnterpriseJobDetail,
} from "@/api/enterprise/jobs";
import {
  getEmergingJobs,
  getEmergingJobDetail,
} from "@/api/enterprise/insights";
import { listApprovedJobs } from "@/api/candidate/jobs";
import {
  getOrganization,
  getManagementSettings,
} from "@/api/enterprise/settings";

// 人工审核结果与指标校准值先落地到本地，保证 Mock 阶段刷新后不丢失
const STAGE_STORAGE_KEY = "zywl_talent_stage_overrides";
const METRIC_STORAGE_KEY = "zywl_talent_metric_overrides";
// 已按指标口径算出的综合匹配度，保证左侧列表与右侧诊断显示同一个分数
const SCORE_STORAGE_KEY = "zywl_talent_score_cache";
// 求职者端会给企业岗位加偏移量后并入统一岗位列表，企业端查看详情时需还原真实岗位 ID。
const ENTERPRISE_JOB_SYNTHETIC_OFFSET = 1_000_000_000;

// 审核状态：与「人工审核」的四个选项保持一致
const reviewOptions = [
  { label: "不合格", value: "unqualified", icon: "fa fa-times-circle" },
  { label: "通过", value: "passed", icon: "fa fa-check-circle" },
  { label: "待定", value: "uncertain", icon: "fa fa-question-circle" },
  {
    label: "待面试",
    value: "pending_interview",
    icon: "fa fa-calendar",
  },
];

// 历史数据用的是旧阶段值，统一映射到新的四个审核状态
const LEGACY_STAGE_MAP = {
  screening: "pending_interview",
  interview: "pending_interview",
  candidate: "uncertain",
  rejected: "unqualified",
};

function readStore(key) {
  if (typeof window === "undefined" || !window.localStorage) return {};
  try {
    const value = JSON.parse(window.localStorage.getItem(key) || "{}");
    return value && typeof value === "object" ? value : {};
  } catch {
    return {};
  }
}

function writeStore(key, value) {
  if (typeof window === "undefined" || !window.localStorage) return;
  window.localStorage.setItem(key, JSON.stringify(value));
}

const route = useRoute();
const router = useRouter();

const loading = ref(true);
const candidates = ref([]);
const current = ref(null);
const diagnosis = ref(null);
const newRemark = ref("");
const remarks = ref([]);
const downloading = ref(false);
const deletingCandidate = ref(false);
const previewVisible = ref(false);
const metricDetailVisible = ref(false);
const previewLoading = ref(false);
const resumePreview = ref(null);
const enterpriseJobs = ref([]);
const organization = ref({ departments: [] });
const defaultDepartment = ref("");

// 岗位信息弹窗
const jobDialogVisible = ref(false);
const jobDialogLoading = ref(false);
const jobDetail = ref(null);
const jobStandard = ref(null);

// 人工审核
const reviewChoice = ref("");
const reviewSaving = ref(false);
const stageOverrides = ref(readStore(STAGE_STORAGE_KEY));
const metricSaving = ref(false);

// 指标人工校准：{ [candidateId]: { [评估项]: { score, target } } }
const metricOverrides = ref(readStore(METRIC_STORAGE_KEY));

// 按指标口径算出的综合匹配度缓存：{ [candidateId]: score }
const scoreCache = ref(readStore(SCORE_STORAGE_KEY));
const expandedFunnelStages = ref([]);

const jobFilter = ref("");
const stageFilter = ref("");
const sortBy = ref("match");

const donutRef = ref(null);
const barRef = ref(null);
const charts = [];

const jobOptions = computed(() => [
  ...new Set(candidates.value.map((c) => c.applyJob)),
]);

// 简历解析给出的原始匹配度，仅作为各指标缺省值的推导基准。
// 注意：assessmentMetrics 依赖它，所以这里不能引用 currentScore，否则会形成循环依赖。
const baseScore = computed(() => current.value?.matchScore || 0);

// 综合匹配度直读后端诊断分数（与求职者端同源）；仅在存在未保存的本校准时临时重算保持乐观显示。
const currentScore = computed(() => {
  const cid = current.value?.id;
  const pending = cid ? metricOverrides.value[cid] : null;
  const metrics = assessmentMetrics.value;
  if (pending && metrics.length) {
    const total = metrics.reduce((sum, item) => sum + metricFitScore(item), 0);
    return Math.round(total / metrics.length);
  }
  return normalizeScore(diagnosis.value?.matchScore, baseScore.value);
});
const scoreConclusion = (score) =>
  score >= 85 ? "strong" : score >= 70 ? "recommend" : score >= 60 ? "pending" : "reject";
const currentConclusion = computed(() => scoreConclusion(currentScore.value));

// 列表展示分数：优先用已算出的综合匹配度，未打开过的候选人回落到解析分
function displayScore(candidate) {
  if (!candidate) return 0;
  const cached = scoreCache.value[candidate.id];
  return Number.isFinite(cached) ? cached : candidate.matchScore || 0;
}

const currentStage = computed(() =>
  current.value ? candidateStage(current.value) : "",
);
const resumeData = computed(() => resumePreview.value?.resume || {});
const resumeSkills = computed(() => normalizeTextList(resumeData.value.skills));
const resumeCertificates = computed(() =>
  Array.isArray(resumeData.value.certificates)
    ? resumeData.value.certificates
    : [],
);
const targetPositionText = computed(() =>
  normalizeTextList(resumeData.value.targetPositions).join("、"),
);
const previewIsPdf = computed(() => resumePreview.value?.fileType === "pdf");

// 岗位信息弹窗 computeds
const jobResponsibilities = computed(() =>
  jobDetail.value?.responsibilities?.length
    ? jobDetail.value.responsibilities
    : jobStandard.value?.responsibilities?.length
      ? jobStandard.value.responsibilities
      : [],
);
const jobRequirements = computed(() =>
  jobDetail.value?.requirements?.length ? jobDetail.value.requirements : [],
);
const jobRequiredSkills = computed(() => {
  const job = jobDetail.value;
  const std = jobStandard.value;
  if (job?.requiredSkills?.length)
    return job.requiredSkills.map((skill, index) =>
      typeof skill === "string"
        ? {
            name: skill,
            level: index < 2 ? "熟练" : "掌握",
            weight: Math.max(60, 92 - index * 7),
          }
        : skill,
    );
  if (std?.requiredSkills?.length) return std.requiredSkills;
  return (job?.skills || []).map((name, index) => ({
    name,
    level: index < 2 ? "熟练" : "掌握",
    weight: Math.max(60, 92 - index * 7),
  }));
});

// 人才画像：基于指标提炼高层次标签
const portraitTitle = computed(() => {
  const d = diagnosis.value;
  const c = current.value;
  const profile = d?.profile || {};
  const title = profile.currentTitle || c?.name;
  const experience = profile.experience ? `${profile.experience}经验` : "";
  return [title, experience].filter(Boolean).join(" · ") || "候选人画像";
});
const portraitSummary = computed(() => {
  const score = currentScore.value;
  if (score >= 85) return "核心能力出色，高度契合岗位要求";
  if (score >= 75) return "整体条件良好，建议进一步面试评估";
  if (score >= 65) return "基础能力达标，部分维度有提升空间";
  return "与岗位要求存在差距，需综合权衡";
});
const portraitTags = computed(() => {
  const metrics = assessmentMetrics.value;
  const tags = [];
  const topMetrics = [...metrics].sort((a, b) => b.score - a.score).slice(0, 3);
  topMetrics.forEach((item) => {
    if (item.score >= 80) {
      tags.push({
        text: `${item.label}优秀`,
        icon: "fa fa-star",
        tone: "strong",
      });
    }
  });
  const bottomMetric = [...metrics].sort((a, b) => a.score - b.score)[0];
  if (bottomMetric && bottomMetric.score < 70) {
    tags.push({
      text: `${bottomMetric.label}待提升`,
      icon: "fa fa-exclamation-triangle",
      tone: "watch",
    });
  }
  const d = diagnosis.value;
  if (
    d?.profile?.education?.includes("硕士") ||
    d?.profile?.education?.includes("博士")
  ) {
    tags.push({
      text: "学历优势",
      icon: "fa fa-graduation-cap",
      tone: "primary",
    });
  }
  const projectCount = d?.projects?.length || 0;
  if (projectCount >= 2) {
    tags.push({
      text: `${projectCount}段项目`,
      icon: "fa fa-briefcase",
      tone: "accent",
    });
  }
  return tags.slice(0, 4);
});

// 是否对当前候选人的指标做过人工校准
const hasScoreOverrides = computed(() => {
  const cid = current.value?.id;
  return Boolean(
    (cid &&
      metricOverrides.value[cid] &&
      Object.keys(metricOverrides.value[cid]).length) ||
      diagnosis.value?.assessmentMetrics?.length,
  );
});
const currentJobMeta = computed(() => {
  const candidate = current.value;
  if (!candidate) return {};

  const job = findEnterpriseJob(candidate);
  const inferredMeta = inferJobMeta(candidate.applyJob, job);
  const candidateDepartment = isPlaceholderOwner(candidate.department)
    ? ""
    : candidate.department;
  const guess =
    candidateDepartment || job?.department || inferredMeta.department;
  // 组织架构里查不到这个部门时，统一回落到企业设置中的默认部门
  const department = findDepartment(guess)
    ? guess
    : defaultDepartment.value || guess;
  const candidateOwner = isPlaceholderOwner(candidate.owner)
    ? ""
    : candidate.owner;
  const recruiter = isPlaceholderOwner(candidate.recruiter)
    ? ""
    : candidate.recruiter;
  const owner =
    findDepartmentOwner(department) ||
    candidateOwner ||
    job?.owner ||
    (guess === department ? inferredMeta.owner : "") ||
    recruiter;
  return { department, owner };
});
const hasChartData = computed(() =>
  Boolean(
    diagnosis.value?.radar?.indicators?.length &&
    diagnosis.value?.radar?.candidate?.length &&
    diagnosis.value?.coverage &&
    diagnosis.value?.topSkills?.length,
  ),
);

const filteredCandidates = computed(() => {
  let list = candidates.value.filter((c) => {
    if (jobFilter.value && c.applyJob !== jobFilter.value) return false;
    if (stageFilter.value && candidateStage(c) !== stageFilter.value)
      return false;
    return true;
  });
  if (sortBy.value === "match") {
    list = [...list].sort((a, b) => displayScore(b) - displayScore(a));
  }
  return list;
});

// 文案与配色
const matchColor = (v) =>
  v >= 85 ? "#67c23a" : v >= 70 ? "#409eff" : v >= 60 ? "#e6a23c" : "#f56c6c";
const stageText = (s) =>
  ({
    unqualified: "不合格",
    passed: "通过",
    uncertain: "待定",
    pending_interview: "待面试",
  })[s] || "待面试";
const stageTag = (s) =>
  ({
    unqualified: "ent-tag--danger",
    passed: "ent-tag--success",
    uncertain: "ent-tag--warning",
    pending_interview: "ent-tag--primary",
  })[s] || "ent-tag--primary";
const jobStatusText = (s) =>
  ({ draft: "草稿", recruiting: "招聘中", paused: "已暂停", closed: "已关闭" })[
    s
  ] || "岗位";

// 候选人当前审核状态：优先取人工审核结果，其次把旧阶段值映射过来
function candidateStage(candidate) {
  if (!candidate) return "pending_interview";
  const databaseStage = LEGACY_STAGE_MAP[candidate.stage] || candidate.stage;
  if (databaseStage) return databaseStage;
  const override = stageOverrides.value[candidate.id];
  if (override) return override;
  return "pending_interview";
}
const parseText = (s) =>
  ({ success: "解析成功", failed: "解析失败", parsing: "解析中…" })[s] || s;
const parseTag = (s) =>
  ({ success: "parse-ok", failed: "parse-fail", parsing: "parse-ing" })[s] ||
  "";
const conclusionText = (c) =>
  ({
    strong: "强烈推荐",
    recommend: "推荐",
    pending: "待定",
    reject: "不推荐",
  })[c] || "";
const recoDesc = (c) =>
  ({
    strong: "高度契合，优先安排面试",
    recommend: "整体匹配良好，可进入面试",
    pending: "存在能力差距，建议进一步评估",
    reject: "关键要求不满足，暂不推荐",
  })[c] || "";
const confClass = (v) =>
  v >= 85 ? "conf-high" : v >= 70 ? "conf-mid" : "conf-low";

const assessmentMetrics = computed(() => {
  const d = diagnosis.value;
  if (!d) return [];

  const profile = d.profile || {};
  const radar = d.radar || {};
  const indicators = radar.indicators || [];
  const candidateValues = radar.candidate || [];
  const requirementValues = radar.requirement || [];
  const skillCoverage = current.value?.skillCoverage ?? baseScore.value;
  const jobStandards = d.jobStandards || {};
  const jobStandardFor = (label) => String(jobStandards[label] || "\\");
  const savedMetrics = Array.isArray(d.assessmentMetrics) ? d.assessmentMetrics : [];
  const savedMetricMap = savedMetrics.reduce((map, item) => {
    if (item?.label) map[item.label] = item;
    return map;
  }, {});

  const pickRadarMetric = (keywords, fallbackScore, fallbackTarget = 80) => {
    const index = indicators.findIndex((indicator) => {
      const name = String(indicator?.name || "");
      return keywords.some((keyword) => name.includes(keyword));
    });
    return {
      score: normalizeScore(candidateValues[index], fallbackScore),
      target: normalizeScore(requirementValues[index], fallbackTarget),
    };
  };

  const education = pickRadarMetric(
    ["学历", "专业"],
    Math.min(90, baseScore.value + 2),
    80,
  );
  const project = pickRadarMetric(
    ["项目"],
    Math.max(68, baseScore.value - 2),
    80,
  );
  const experience = pickRadarMetric(
    ["工作经验", "工作年限"],
    Math.max(65, baseScore.value - 6),
    75,
  );
  const coreSkill = pickRadarMetric(["核心技能"], skillCoverage, 88);
  const extraSkill = pickRadarMetric(["扩展技能"], skillCoverage, 75);
  const skill = {
    score: normalizeScore(
      Math.round((coreSkill.score + extraSkill.score) / 2),
      skillCoverage,
    ),
    target: normalizeScore(
      Math.round((coreSkill.target + extraSkill.target) / 2),
      82,
    ),
  };

  const rawJobChangeCount = Number(d.stability?.jobChangeCount);
  const hasJobChangeCount =
    Number.isFinite(rawJobChangeCount) && rawJobChangeCount >= 0;
  const jobChangeCount = hasJobChangeCount ? Math.round(rawJobChangeCount) : null;
  const stability = {
    score: normalizeScore(
      d.stability?.score ?? d.stabilityScore,
      Math.max(60, Math.min(82, baseScore.value - 8)),
    ),
    target: normalizeScore(d.stability?.target, 75),
    pending: !hasJobChangeCount,
  };
  const educationDisplay = normalizeEducationDisplay(profile.education);

  const rows = [
    {
      label: "学历专业",
      ...education,
      jobStandard: jobStandardFor("学历专业"),
      candidateFact: educationDisplay || "学历、专业信息待补充",
      evidence: educationDisplay
        ? `${educationDisplay}，看专业背景与岗位方向`
        : "学历、专业信息待简历补充",
    },
    {
      label: "项目经历",
      ...project,
      jobStandard: jobStandardFor("项目经历"),
      candidateFact: d.projects?.length
        ? `${d.projects.length}段相关项目，最高匹配${Math.max(...d.projects.map((p) => Number(p.match) || 0))}%`
        : "项目经历待补充",
      evidence: d.projects?.length
        ? `${d.projects.length}段相关项目，最高匹配${Math.max(...d.projects.map((p) => Number(p.match) || 0))}%`
        : "项目经历待补充",
    },
    {
      label: "工作年限",
      ...experience,
      jobStandard: jobStandardFor("工作年限"),
      candidateFact: profile.experience || "工作年限待补充",
      evidence: profile.experience
        ? `${profile.experience}，看年限与岗位层级`
        : "工作年限待补充",
    },
    {
      label: "稳定性",
      ...stability,
      jobStandard: jobStandardFor("稳定性"),
      candidateFact: stability.pending
        ? "跳槽公司数：待核验"
        : `跳槽公司数：${jobChangeCount}家`,
      evidence: stability.pending
        ? "跳槽公司数：待核验"
        : `跳槽公司数：${jobChangeCount}家`,
    },
    {
      label: "专业技能",
      ...skill,
      jobStandard: jobStandardFor("专业技能"),
      candidateFact: d.skillTags?.length
        ? `识别${d.skillTags.length}项技能，覆盖率${skillCoverage}%`
        : `技能覆盖率${skillCoverage}%`,
      evidence: d.skillTags?.length
        ? `识别${d.skillTags.length}项技能，覆盖率${skillCoverage}%`
        : `技能覆盖率${skillCoverage}%`,
    },
  ];

  // 应用人工校准值（若有）
  const cid = current.value?.id;
  const overrides =
    cid && metricOverrides.value[cid] ? metricOverrides.value[cid] : {};

  return rows.map((row) => {
    const saved = savedMetricMap[row.label] || {};
    const override = { ...saved, ...(overrides[row.label] || {}) };
    const edited =
      override.score !== undefined || override.target !== undefined;
    const finalScore =
      override.score !== undefined ? normalizeScore(override.score, row.score) : row.score;
    const finalTarget =
      override.target !== undefined ? normalizeScore(override.target, row.target) : row.target;
    return {
      ...row,
      jobStandard: override.jobStandard || row.jobStandard,
      candidateFact:
        row.label === "学历专业"
          ? normalizeEducationDisplay(override.candidateFact) || row.candidateFact
          : override.candidateFact || row.candidateFact,
      score: finalScore,
      target: finalTarget,
      baseScore: finalTarget,
      edited,
      // 人工给过分之后就不再是「待核验」，按调整后的分值判断
      ...metricStatus(finalScore, finalTarget, row.pending && !edited),
    };
  });
});

// 右侧一算出综合匹配度就缓存下来，左侧列表读同一个值，避免两边分数对不上。
// 必须放在 assessmentMetrics 之后：watch 会立即求值 currentScore，提前注册会命中暂时性死区。
watch([current, currentScore], ([candidate, score]) => {
  if (!candidate || !diagnosis.value) return;
  const conclusion = scoreConclusion(score);
  candidate.matchScore = score;
  candidate.conclusion = conclusion;
  const target = candidates.value.find((item) => String(item.id) === String(candidate.id));
  if (target) {
    target.matchScore = score;
    target.conclusion = conclusion;
  }
  if (scoreCache.value[candidate.id] === score) return;
  scoreCache.value[candidate.id] = score;
  writeStore(SCORE_STORAGE_KEY, scoreCache.value);
});

function normalizeScore(value, fallback = 70) {
  const num = Number(value);
  const result = Number.isFinite(num) ? num : Number(fallback);
  return Math.max(
    0,
    Math.min(100, Math.round(Number.isFinite(result) ? result : 70)),
  );
}

function metricFitScore(metric) {
  const score = normalizeScore(metric?.score, 0);
  const target = normalizeScore(metric?.target ?? metric?.baseScore, 0);
  if (target <= 0) return score;
  return Math.min(100, Math.round((score / target) * 100));
}

function normalizeEducationDisplay(value) {
  const text = String(value || "").trim();
  if (!text || /待补充|待核验|未识别|未知/.test(text)) return "";
  if (/本科及以上/.test(text)) return "本科及以上";
  if (/博士|硕士|研究生/.test(text)) return "本科及以上";
  if (/本科|学士/.test(text)) return "本科";
  return text;
}

function metricStatus(score, target, pending = false) {
  if (pending) return { status: "待核验", statusClass: "status-neutral" };
  const gap = score - target;
  if (gap >= 8) return { status: "优势", statusClass: "status-strong" };
  if (gap >= 0) return { status: "达标", statusClass: "status-pass" };
  if (gap >= -10) return { status: "可补强", statusClass: "status-watch" };
  return { status: "风险", statusClass: "status-risk" };
}

const skillMatrixRows = computed(() => {
  const d = diagnosis.value;
  if (!d) return [];

  const topSkills = Array.isArray(d.topSkills) ? d.topSkills : [];
  const fullMatch = normalizeSkillObjects(d.fullMatch);
  const partialMatch = normalizeSkillObjects(d.partialMatch);
  const noMatch = normalizeSkillObjects(d.noMatch);
  const transferSkills = normalizeSkillObjects(d.transferSkills);

  if (topSkills.length) {
    const rows = topSkills.map((skill, index) =>
      buildSkillMatrixRow({
        skill: skill.name,
        requirement: skill.requirement,
        candidate: skill.candidate,
        matched: fullMatch.includes(skill.name),
        partial: partialMatch.includes(skill.name),
        transfer: transferSkills.includes(skill.name),
        index,
      }),
    );
    const seen = new Set(rows.map((row) => row.skill.toLowerCase()));
    [...noMatch, ...normalizeSkillObjects(current.value?.gaps)].forEach(
      (skill, index) => {
        const key = skill.toLowerCase();
        if (seen.has(key)) return;
        seen.add(key);
        rows.push(
          buildSkillMatrixRow({
            skill,
            requirement: 80,
            candidate: 40,
            index: rows.length + index,
          }),
        );
      },
    );
    return rows;
  }

  const fallbackSkills = [
    ...fullMatch.map((skill) => ({
      skill,
      requirement: 90,
      candidate: 90,
      matched: true,
    })),
    ...partialMatch.map((skill) => ({
      skill,
      requirement: 82,
      candidate: 68,
      partial: true,
    })),
    ...transferSkills.map((skill) => ({
      skill,
      requirement: 72,
      candidate: 65,
      transfer: true,
    })),
    ...noMatch.map((skill) => ({ skill, requirement: 80, candidate: 40 })),
    ...normalizeSkillObjects(current.value?.gaps).map((skill) => ({
      skill,
      requirement: 80,
      candidate: 38,
    })),
  ];

  const deduped = [];
  const seen = new Set();
  fallbackSkills.forEach((item, index) => {
    const key = item.skill.toLowerCase();
    if (seen.has(key)) return;
    seen.add(key);
    deduped.push(buildSkillMatrixRow({ ...item, index }));
  });
  return deduped;
});

const coveredSkillCount = computed(
  () => skillMatrixRows.value.filter((item) => item.gap >= -1).length,
);
const skillCoveragePercent = computed(() => {
  const total = skillMatrixRows.value.length;
  return total ? Math.round((coveredSkillCount.value / total) * 100) : 0;
});
const priorityMissingSkills = computed(() =>
  skillMatrixRows.value
    .filter((item) => item.gap < -1)
    .map((item) => item.skill)
    .slice(0, 3),
);
const projectEvidenceSkills = computed(() => {
  const hasProjectEvidence =
    Array.isArray(diagnosis.value?.projects) &&
    diagnosis.value.projects.length > 0;
  if (!hasProjectEvidence) return [];
  return skillMatrixRows.value
    .filter((item) => item.candidateLevel >= 4)
    .map((item) => item.skill)
    .slice(0, 3);
});
const skillFunnelStages = computed(() => {
  const requiredSkills = skillMatrixRows.value.map((item) => item.skill);
  if (!requiredSkills.length) return [];
  const matchedSkills = skillMatrixRows.value
    .filter((item) => item.gap >= -1)
    .map((item) => item.skill);
  const missingSkills = skillMatrixRows.value
    .filter((item) => item.gap < -1)
    .map((item) => item.skill);
  const maxCount = Math.max(requiredSkills.length, 1);
  return [
    {
      key: "required",
      label: "岗位要求",
      count: requiredSkills.length,
      skills: requiredSkills,
      emptyText: "暂无岗位技能要求",
      tone: "required",
    },
    {
      key: "matched",
      label: "简历命中",
      count: matchedSkills.length,
      skills: matchedSkills,
      emptyText: "简历暂未命中技能",
      tone: "matched",
    },
    {
      key: "project",
      label: "项目证据",
      count: projectEvidenceSkills.value.length,
      skills: projectEvidenceSkills.value,
      emptyText: "暂无明确项目证据",
      tone: "project",
    },
    {
      key: "missing",
      label: "建议补齐",
      count: missingSkills.length,
      skills: missingSkills,
      emptyText: "技能已全部覆盖",
      tone: "missing",
    },
  ].map((stage) => {
    const expanded = expandedFunnelStages.value.includes(stage.key);
    const total = stage.skills.length;
    return {
      ...stage,
      skills: expanded ? stage.skills : stage.skills.slice(0, 5),
      expanded,
      hasMore: total > 5,
      moreCount: Math.max(0, total - 5),
      width: Math.max(14, Math.round((stage.count / maxCount) * 100)),
    };
  });
});

function toggleFunnelStage(stageKey) {
  expandedFunnelStages.value = expandedFunnelStages.value.includes(stageKey)
    ? expandedFunnelStages.value.filter((key) => key !== stageKey)
    : [...expandedFunnelStages.value, stageKey];
}

function normalizeSkillObjects(value) {
  if (!Array.isArray(value)) return [];
  return value
    .map((item) =>
      typeof item === "object" && item !== null ? item.name : item,
    )
    .filter(Boolean)
    .map(String);
}

function buildSkillMatrixRow({
  skill,
  requirement,
  candidate,
  matched = false,
  partial = false,
  transfer = false,
  index = 0,
}) {
  const requiredLevel = scoreToLevel(
    requirement,
    matched ? 88 : Math.max(72, 84 - index * 3),
  );
  const candidateLevel = scoreToLevel(
    candidate,
    matched ? 86 : partial ? 68 : transfer ? 62 : 42,
  );
  const gap = candidateLevel - requiredLevel;
  let status = "待提升";
  let statusClass = "missing";

  if (gap > 0) {
    status = "超出要求";
    statusClass = "exceed";
  } else if (gap === 0) {
    status = "匹配";
    statusClass = "matched";
  } else if (gap === -1) {
    status = "基本匹配";
    statusClass = "basic";
  }

  return {
    skill,
    requiredLevel,
    candidateLevel,
    gap,
    status,
    statusClass,
  };
}

function scoreToLevel(value, fallback) {
  return Math.max(
    1,
    Math.min(5, Math.round(normalizeScore(value, fallback) / 20)),
  );
}

function formatSkillGap(gap) {
  if (gap > 0) return `+${gap}`;
  return String(gap);
}

const loadData = async () => {
  loading.value = true;
  try {
    const [candidateList, jobList, orgData, mgmtSettings] = await Promise.all([
      getCandidates(),
      getEnterpriseJobs().catch(() => []),
      getOrganization().catch(() => ({ departments: [] })),
      getManagementSettings().catch(() => ({
        recruitment: { defaultDepartment: "" },
      })),
    ]);
    candidates.value = candidateList;
    enterpriseJobs.value = Array.isArray(jobList) ? jobList : [];
    organization.value =
      orgData && typeof orgData === "object" ? orgData : { departments: [] };
    defaultDepartment.value =
      mgmtSettings?.recruitment?.defaultDepartment || "";
    const routeId = route.params.id;
    const target =
      candidates.value.find((c) => String(c.id) === String(routeId)) ||
      candidates.value.find((c) => c.parseStatus === "success");
    if (target) await selectCandidate(target);
  } finally {
    loading.value = false;
  }
};

function findDepartment(departmentName) {
  if (!departmentName) return null;
  const stack = [...(organization.value?.departments || [])];
  while (stack.length) {
    const dept = stack.shift();
    if (dept?.label === departmentName || dept?.name === departmentName)
      return dept;
    if (Array.isArray(dept?.children)) stack.push(...dept.children);
  }
  return null;
}

function findDepartmentOwner(departmentName) {
  const dept = findDepartment(departmentName);
  return dept?.owner || "";
}

function findEnterpriseJob(candidate) {
  const applyJob = String(candidate.applyJob || "");
  const candidateIds = [candidate.applyJobId, candidate.jobId]
    .filter((id) => id !== undefined && id !== null && id !== "")
    .flatMap((id) => [String(id), normalizeEnterpriseJobId(id)]);
  const exactJob = enterpriseJobs.value.find(
    (item) =>
      candidateIds.includes(String(item.id)) ||
      item.name === applyJob,
  );
  if (exactJob) return exactJob;

  return enterpriseJobs.value.find((item) => {
    const jobName = String(item.name || "");
    return (
      jobName &&
      (applyJob.includes(jobName) ||
        jobName.includes(
          applyJob.replace(/初级|中级|高级|资深|专家|技术/g, ""),
        ))
    );
  });
}

function normalizeEnterpriseJobId(value) {
  const id = String(value ?? "").trim();
  if (!/^\d+$/.test(id)) return id;
  const numericId = Number(id);
  return Number.isSafeInteger(numericId) && numericId >= ENTERPRISE_JOB_SYNTHETIC_OFFSET
    ? String(numericId - ENTERPRISE_JOB_SYNTHETIC_OFFSET)
    : id;
}

function hasTruncatedJobItems(items) {
  return (
    Array.isArray(items) &&
    items.some((item) => /(?:\.{3}|…)$/.test(String(item).trim()))
  );
}

function parsePublishedSourceItems(value) {
  if (Array.isArray(value)) return value.filter(Boolean).map(String);
  if (!value) return [];
  const text = String(value).replace(/[\u200B-\u200D\uFEFF]/g, " ").trim();
  try {
    const parsed = JSON.parse(text);
    if (Array.isArray(parsed)) return parsed.filter(Boolean).map(String);
  } catch {
    // 采集岗位常用带序号的普通文本，不是 JSON 时继续按原文拆分。
  }
  const numbered = text
    .split(/(?=\s*\d+\s*[.、)）:：]\s*)/)
    .map((item) => item.replace(/^\s*\d+\s*[.、)）:：]\s*/, "").trim())
    .filter(Boolean);
  if (numbered.length > 1) return numbered;
  return text
    .split(/[\r\n]+/)
    .map((item) => item.trim())
    .filter(Boolean);
}

function mergeRecoveredItems(sourceItems, currentItems) {
  if (!sourceItems.length) return currentItems;
  const normalize = (value) =>
    String(value || "")
      .replace(/[\s，。；;、,.]/g, "")
      .toLowerCase();
  const sourceText = normalize(sourceItems.join(""));
  const additions = (currentItems || []).filter((item) => {
    const text = String(item || "").trim();
    const key = normalize(text.replace(/(?:\.{3}|…)$/, ""));
    return text && !hasTruncatedJobItems([text]) && key && !sourceText.includes(key);
  });
  return [...sourceItems, ...additions];
}

async function findOriginalPublishedPosition(job) {
  const response = await listApprovedJobs();
  const rows = response?.rows || response?.data?.rows || response?.data || [];
  if (!Array.isArray(rows)) return null;
  const name = String(job.name || "").trim();
  return (
    rows
      .filter(
        (item) =>
          String(item.title || item.name || "").trim() === name &&
          Number(item.id) < ENTERPRISE_JOB_SYNTHETIC_OFFSET,
      )
      .sort(
        (a, b) =>
          String(b.jd || "").length + String(b.requirements || "").length -
          (String(a.jd || "").length + String(a.requirements || "").length),
      )[0] || null
  );
}

async function restoreTruncatedPublishedContent(job) {
  if (!job) return job;
  const restoreResponsibilities = hasTruncatedJobItems(job.responsibilities);
  const restoreRequirements = hasTruncatedJobItems(job.requirements);
  if (!restoreResponsibilities && !restoreRequirements) return job;

  try {
    const original = await findOriginalPublishedPosition(job);
    if (original) {
      const responsibilities = parsePublishedSourceItems(original.jd);
      const requirements = parsePublishedSourceItems(original.requirements);
      return {
        ...job,
        responsibilities: restoreResponsibilities
          ? mergeRecoveredItems(responsibilities, job.responsibilities)
          : job.responsibilities,
        requirements: restoreRequirements
          ? mergeRecoveredItems(requirements, job.requirements)
          : job.requirements,
      };
    }

    let sourceId = job.sourceId;
    if (!sourceId) {
      const sourceJobs = await getEmergingJobs();
      const sourceJob = sourceJobs.find(
        (item) => String(item.name || "").trim() === String(job.name || "").trim(),
      );
      sourceId = sourceJob?.sourceId || sourceJob?.id;
    }
    if (!sourceId) return job;

    const sourceDetail = await getEmergingJobDetail(sourceId);
    if (!sourceDetail) return job;
    return {
      ...job,
      responsibilities:
        restoreResponsibilities && sourceDetail.responsibilities?.length
          ? sourceDetail.responsibilities
          : job.responsibilities,
      requirements:
        restoreRequirements && sourceDetail.scenarios?.length
          ? sourceDetail.scenarios
          : job.requirements,
    };
  } catch (error) {
    console.warn("恢复岗位完整职责与要求失败:", error);
    return job;
  }
}

function isPlaceholderOwner(value) {
  return (
    !value ||
    ["招聘负责人", "负责人", "待定", "暂无"].includes(String(value).trim())
  );
}

function inferJobMeta(applyJob = "", job = {}) {
  const text = `${applyJob} ${job?.name || ""} ${(job?.skills || []).join(" ")}`;
  const rules = [
    {
      keywords: ["安全", "渗透", "漏洞", "WAF", "应急响应"],
      department: "安全保障部",
      owner: "马强",
    },
    {
      keywords: ["AI", "算法", "大模型", "RAG", "NLP"],
      department: "AI创新部",
      owner: "陈明",
    },
    {
      keywords: ["前端", "Vue", "TypeScript"],
      department: "前端组",
      owner: "王芳",
    },
    {
      keywords: ["Java", "后端", "微服务", "Spring"],
      department: "后端组",
      owner: "李强",
    },
    {
      keywords: ["数据", "SQL", "治理", "分析"],
      department: "数据平台部",
      owner: "孙丽",
    },
    {
      keywords: ["产品", "需求", "用户研究"],
      department: "产品部",
      owner: "何敏",
    },
    {
      keywords: ["测试", "质量", "自动化"],
      department: "质量保障部",
      owner: "周敏",
    },
    {
      keywords: ["运维", "云原生", "Kubernetes"],
      department: "基础架构部",
      owner: "郑凯",
    },
    {
      keywords: ["设计", "交互", "Figma"],
      department: "设计中心",
      owner: "林静",
    },
    {
      keywords: ["项目", "PMP", "敏捷"],
      department: "项目管理部",
      owner: "吴昊",
    },
    {
      keywords: ["工业", "制造", "OPC", "时序"],
      department: "智能制造事业部",
      owner: "刘洋",
    },
  ];
  return (
    rules.find((rule) =>
      rule.keywords.some((keyword) => text.includes(keyword)),
    ) || {
      department: "招聘管理部",
      owner: "招聘负责人",
    }
  );
}

const selectCandidate = async (c) => {
  current.value = c;
  resumePreview.value = null;
  previewVisible.value = false;
  reviewChoice.value = candidateStage(c);
  router.replace({ path: `/enterprise/talent/${c.id}` }).catch(() => {});
  if (c.parseStatus !== "success") {
    diagnosis.value = null;
    ElMessage.info(
      c.parseStatus === "parsing" ? "简历解析中，请稍候" : "该简历解析失败",
    );
    return;
  }
  const detail = await getCandidateDiagnosis(c.id);
  if (!detail) {
    diagnosis.value = null;
    ElMessage.warning("暂无该候选人的诊断数据");
    return;
  }
  diagnosis.value = detail;
  remarks.value = detail.remarks ? [...detail.remarks] : [];
  await nextTick();
  renderCharts();
};

const renderCharts = () => {
  disposeCharts();
  const d = diagnosis.value;
  if (!d) return;

  // 技能覆盖环形
  if (donutRef.value && d.coverage) {
    const c = echarts.init(donutRef.value);
    c.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c}%" },
      legend: { bottom: 0, textStyle: { fontSize: 11 } },
      series: [
        {
          type: "pie",
          radius: ["45%", "70%"],
          center: ["50%", "45%"],
          label: { show: false },
          data: [
            {
              value: d.coverage.full,
              name: "完全覆盖",
              itemStyle: { color: "#67c23a" },
            },
            {
              value: d.coverage.partial,
              name: "部分覆盖",
              itemStyle: { color: "#e6a23c" },
            },
            {
              value: d.coverage.none,
              name: "未覆盖",
              itemStyle: { color: "#f56c6c" },
            },
            {
              value: d.coverage.transfer,
              name: "可迁移",
              itemStyle: { color: "#409eff" },
            },
          ],
        },
      ],
    });
    charts.push(c);
  }
  // Top技能对比
  if (barRef.value && d.topSkills?.length) {
    const c = echarts.init(barRef.value);
    c.setOption({
      tooltip: { trigger: "axis" },
      legend: {
        data: ["候选人", "岗位要求"],
        top: 0,
        textStyle: { fontSize: 11 },
      },
      grid: { top: 30, bottom: 20, left: 90, right: 20 },
      xAxis: { type: "value", max: 100 },
      yAxis: {
        type: "category",
        data: d.topSkills.map((s) => s.name),
        inverse: true,
      },
      series: [
        {
          name: "候选人",
          type: "bar",
          data: d.topSkills.map((s) => s.candidate),
          itemStyle: { color: "#409eff" },
        },
        {
          name: "岗位要求",
          type: "bar",
          data: d.topSkills.map((s) => s.requirement),
          itemStyle: { color: "#13c2c2" },
        },
      ],
    });
    charts.push(c);
  }
};

const disposeCharts = () => {
  charts.forEach((c) => c && c.dispose());
  charts.length = 0;
};
const resize = () => charts.forEach((c) => c && c.resize());

const resetSelection = () => {
  current.value = null;
  diagnosis.value = null;
  remarks.value = [];
  previewVisible.value = false;
  resumePreview.value = null;
  disposeCharts();
};
watch([jobFilter, stageFilter, sortBy], resetSelection);

const loadResumePreview = async () => {
  if (!current.value) return null;
  if (resumePreview.value) return resumePreview.value;
  previewLoading.value = true;
  try {
    resumePreview.value = await getResumePreview(current.value.id);
    return resumePreview.value;
  } finally {
    previewLoading.value = false;
  }
};

const previewResume = async () => {
  try {
    const preview = await loadResumePreview();
    if (!preview) {
      ElMessage.warning("暂无可预览的简历");
      return;
    }
    previewVisible.value = true;
  } catch (e) {
    ElMessage.error(e?.message || "简历预览加载失败");
  }
};

const handleDownload = async () => {
  if (!current.value || downloading.value) return;
  downloading.value = true;
  const msg = ElMessage({
    message: "正在准备简历下载…",
    type: "info",
    duration: 0,
  });
  try {
    const preview = await loadResumePreview();
    await downloadResume(current.value.id, preview?.fileName);
    msg.close();
    ElMessage.success(`${diagnosis.value?.name || "候选人"} 的简历已开始下载`);
  } catch (e) {
    msg.close();
    ElMessage.error(e?.message || "简历下载失败，请稍后重试");
  } finally {
    downloading.value = false;
  }
};

const handleDeleteCandidate = async () => {
  if (!current.value || deletingCandidate.value) return;
  const target = current.value;
  try {
    await ElMessageBox.confirm(
      `确定将「${target.name}」的简历从人才管理中删除吗？删除后当前列表不再显示。`,
      "删除简历",
      {
        confirmButtonText: "删除",
        cancelButtonText: "取消",
        type: "warning",
        confirmButtonClass: "el-button--danger",
      },
    );
  } catch {
    return;
  }

  deletingCandidate.value = true;
  try {
    await deleteCandidate(target.id);
    candidates.value = candidates.value.filter((item) => item.id !== target.id);
    ElMessage.success("简历已从人才管理中删除");

    const nextCandidate =
      candidates.value.find((item) => item.parseStatus === "success") ||
      candidates.value[0];
    if (nextCandidate) {
      await selectCandidate(nextCandidate);
    } else {
      resetSelection();
      router.replace({ path: "/enterprise/talent" }).catch(() => {});
    }
  } catch (error) {
    ElMessage.error(error?.message || "删除失败，请稍后重试");
  } finally {
    deletingCandidate.value = false;
  }
};

function normalizeTextList(value) {
  if (!Array.isArray(value)) return value ? [String(value)] : [];
  return value
    .map((item) =>
      typeof item === "object" && item !== null ? item.name : item,
    )
    .filter(Boolean)
    .map(String);
}

function certificateName(certificate, index) {
  if (typeof certificate === "string") return certificate;
  return certificate?.name || `证书 ${index + 1}`;
}

function certificateUrl(certificate) {
  return typeof certificate === "object" && certificate !== null
    ? certificate.url || ""
    : "";
}

function certificateImage(certificate) {
  const url = certificateUrl(certificate);
  const type = certificate?.contentType || "";
  const name = certificateName(certificate, 0);
  return Boolean(
    url && (type.startsWith("image/") || /\.(png|jpe?g)$/i.test(name)),
  );
}

// 指标人工校准：每改一次都实时重算，并优先保存到数据库
async function updateMetricScore(label, field, value) {
  const cid = current.value?.id;
  if (!cid) return;
  if (!metricOverrides.value[cid]) metricOverrides.value[cid] = {};
  if (!metricOverrides.value[cid][label])
    metricOverrides.value[cid][label] = {};
  metricOverrides.value[cid][label][field] = value;
  writeStore(METRIC_STORAGE_KEY, metricOverrides.value);

  const score = currentScore.value;
  const conclusion = scoreConclusion(score);
  current.value.matchScore = score;
  current.value.conclusion = conclusion;
  const target = candidates.value.find((item) => String(item.id) === String(cid));
  if (target) {
    target.matchScore = score;
    target.conclusion = conclusion;
  }

  if (!/^\d+$/.test(String(cid))) return;
  await nextTick();
  metricSaving.value = true;
  try {
    const metrics = assessmentMetrics.value.map((item) => ({
      label: item.label,
      jobStandard: item.jobStandard,
      candidateFact: item.candidateFact,
      evidence: item.evidence,
      target: item.target,
      baseScore: item.target,
      score: item.score,
      status: item.status,
    }));
    const result = await updateCandidateMetrics(cid, {
      metrics,
      matchScore: currentScore.value,
    });
    if (result?.diagnosis) diagnosis.value = result.diagnosis;
    if (result?.candidate) {
      Object.assign(current.value, result.candidate);
      const row = candidates.value.find((item) => String(item.id) === String(cid));
      if (row) Object.assign(row, result.candidate);
    }
    delete metricOverrides.value[cid];
    writeStore(METRIC_STORAGE_KEY, metricOverrides.value);
  } catch (error) {
    ElMessage.error(error?.message || "指标分数保存失败");
  } finally {
    metricSaving.value = false;
  }
}

// 重置某个候选人的所有指标校准
async function resetMetricOverrides() {
  const cid = current.value?.id;
  if (cid && metricOverrides.value[cid]) {
    delete metricOverrides.value[cid];
    writeStore(METRIC_STORAGE_KEY, metricOverrides.value);
  }
  if (!cid) return;
  if (!/^\d+$/.test(String(cid))) {
    if (diagnosis.value?.assessmentMetrics) delete diagnosis.value.assessmentMetrics;
    return;
  }
  metricSaving.value = true;
  try {
    const result = await updateCandidateMetrics(cid, { reset: true });
    if (result?.diagnosis) diagnosis.value = result.diagnosis;
    if (result?.candidate) {
      Object.assign(current.value, result.candidate);
      const row = candidates.value.find((item) => String(item.id) === String(cid));
      if (row) Object.assign(row, result.candidate);
    }
  } catch (error) {
    ElMessage.error(error?.message || "恢复默认分数失败");
  } finally {
    metricSaving.value = false;
  }
}

// 打开岗位信息弹窗
const openJobDialog = async () => {
  const c = current.value;
  if (!c) return;

  const publishedJob = findEnterpriseJob(c);
  const rawJobId = c.applyJobId || c.jobId;
  const jobId = publishedJob?.id || normalizeEnterpriseJobId(rawJobId);
  if (!jobId) {
    ElMessage.warning(
      "该候选人应聘的岗位尚未在「岗位发布」中创建，暂无可查看的信息",
    );
    return;
  }

  jobDetail.value = null;
  jobStandard.value = null;
  jobDialogVisible.value = true;
  jobDialogLoading.value = true;
  try {
    const res = await getEnterpriseJobDetail(jobId);
    const resolvedJob = res?.job || publishedJob || null;
    jobDetail.value = await restoreTruncatedPublishedContent(resolvedJob);
    jobStandard.value = res?.standard || null;
    if (!jobDetail.value) {
      throw new Error("未找到企业发布的岗位信息");
    }
  } catch (error) {
    // 岗位列表与详情接口同源；详情请求偶发失败时仍可完整展示列表中已加载的发布数据。
    if (publishedJob) {
      jobDetail.value = await restoreTruncatedPublishedContent(publishedJob);
      jobStandard.value = null;
    } else {
      ElMessage.error(error?.message || "加载岗位信息失败");
      jobDialogVisible.value = false;
    }
  } finally {
    jobDialogLoading.value = false;
  }
};

const goJobDetail = () => {
  if (!jobDetail.value?.id) return;
  router.push(`/enterprise/jobs/${jobDetail.value.id}`);
};

// 提交人工审核
const submitReview = async () => {
  if (!reviewChoice.value || !current.value) return;
  reviewSaving.value = true;
  try {
    const finalStage = reviewChoice.value;
    const candidateId = current.value.id;
    const isDatabaseCandidate = /^\d+$/.test(String(candidateId));

    if (isDatabaseCandidate) {
      await updateCandidateStage(candidateId, finalStage);
      if (stageOverrides.value[candidateId]) {
        delete stageOverrides.value[candidateId];
        writeStore(STAGE_STORAGE_KEY, stageOverrides.value);
      }
    } else {
      stageOverrides.value[candidateId] = finalStage;
      writeStore(STAGE_STORAGE_KEY, stageOverrides.value);
    }

    reviewChoice.value = finalStage;
    current.value.stage = finalStage;
    const target = candidates.value.find(
      (item) => String(item.id) === String(candidateId),
    );
    if (target) target.stage = finalStage;

    ElMessage.success("审核结果已提交");
  } catch (error) {
    ElMessage.error("提交失败，请稍后重试");
  } finally {
    reviewSaving.value = false;
  }
};

const addRemark = async () => {
  const content = newRemark.value.trim();
  if (!content) {
    ElMessage.warning("请填写评价内容");
    return;
  }
  await saveRemark(current.value.id, content);
  remarks.value.unshift({
    author: "我",
    date: new Date().toISOString().slice(0, 10),
    content,
  });
  newRemark.value = "";
  ElMessage.success("评价已提交");
};

onMounted(() => {
  loadData();
  window.addEventListener("resize", resize);
});
onBeforeUnmount(() => {
  window.removeEventListener("resize", resize);
  disposeCharts();
});
</script>

<style scoped lang="scss">
.talent-page :deep(.page-header) {
  width: min(100%, 1800px);
  align-self: center;
}

.talent-page :deep(.page-header__left) {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 20px;
}

.talent-page :deep(.page-header__eyebrow),
.talent-page :deep(.page-header__subtitle) {
  margin: 0;
}

.talent-layout {
  display: grid;
  grid-template-columns: 380px 1fr;
  gap: 16px;
  align-items: start;
}

.talent-left {
  position: sticky;
  top: 80px;
  max-height: calc(100vh - 100px);
  overflow-y: auto;
  padding: 0 !important; /* 清除默认卡片边距，实现顶部吸顶 */
  display: flex;
  flex-direction: column;
}

/* 筛选栏容器改造：增加背景色、上移并拉大控件尺寸 */
.talent-filter {
  display: flex;
  gap: 8px;
  padding: 12px;
  margin: 0;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  position: sticky;
  top: 0;
  z-index: 10;

  .el-select {
    flex: 1;
    min-width: 0;

    :deep(.el-input__wrapper) {
      padding: 4px 10px;
      border-radius: 6px;
    }

    :deep(.el-input__inner) {
      font-size: 14px;
      font-weight: 500;
    }
  }
}

.cand-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px;
}

.cand-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.cand-item:hover {
  border-color: #409eff;
  background: #f6faff;
}
.cand-item.active {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
}
.cand-item__info {
  flex: 1;
  min-width: 0;
}
.cand-item__top {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cand-item__top strong {
  font-size: 15px;
}
.cand-item__job {
  margin: 4px 0;
  color: #64748b;
  font-size: 13px;
}
.cand-item__meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
  color: #64748b;
}
.cand-item__gaps {
  margin-top: 6px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.parse-ok {
  color: #67c23a;
}
.parse-fail {
  color: #f56c6c;
}
.parse-ing {
  color: #e6a23c;
}
.conclusion {
  display: inline-block;
  margin-top: 6px;
  font-size: 12px;
  font-weight: 700;
}
.conclusion.strong {
  color: #67c23a;
}
.conclusion.recommend {
  color: #409eff;
}
.conclusion.pending {
  color: #e6a23c;
}
.conclusion.reject {
  color: #f56c6c;
}

.diag__head {
  display: grid;
  grid-template-columns: minmax(360px, 1fr) 190px 240px;
  align-items: stretch;
  gap: 0;
  overflow: hidden;
  background:
    linear-gradient(135deg, rgba(64, 158, 255, 0.08), transparent 34%), #f8fbff;
  border: 1px solid #d9e8f7;
  border-radius: 12px;
  box-shadow: 0 14px 34px rgba(15, 68, 110, 0.08);
}
.diag__head-main {
  min-width: 0;
  padding: 20px 24px 18px;
}
.diag__section-label {
  margin-bottom: 8px;
  color: #5c7b9b;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0;
}
.diag__job-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}
.diag__name-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.diag__name-row h2 {
  margin: 0;
  color: #1e293b;
  font-size: 24px;
  line-height: 1.18;
}
.reco-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}
.reco-badge.strong {
  background: #e7f6e7;
  color: #4caf50;
}
.reco-badge.recommend {
  background: #e8f2ff;
  color: #409eff;
}
.reco-badge.pending {
  background: #fdf3e2;
  color: #e6a23c;
}
.reco-badge.reject {
  background: #fdecec;
  color: #f56c6c;
}

.diag__sub {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin: 10px 0 0;
}
.diag__job {
  font-size: 14px;
  color: #1f3a56;
  font-weight: 700;
  i {
    color: #409eff;
    margin-right: 4px;
  }
}
.diag__job-meta {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 9px;
  border: 1px solid #dbeafe;
  border-radius: 999px;
  background: #ffffff;
  color: #475569;
  font-size: 12px;
  font-weight: 600;

  i {
    color: #409eff;
  }
}

/* 岗位信息入口按钮 */
.diag__job-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  border: 1px solid #bfdbfe;
  border-radius: 6px;
  background: #fff;
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition:
    background 0.2s ease,
    border-color 0.2s ease;

  &:hover {
    background: #dbeafe;
    border-color: #93c5fd;
  }
}

.diag__basics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin-top: 16px;
}
.diag__basics > span {
  display: grid;
  grid-template-columns: 16px minmax(0, 1fr);
  grid-template-rows: auto auto;
  column-gap: 6px;
  min-width: 0;
  padding: 10px 11px;
  border: 1px solid #e0ebf5;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
}
.diag__basics i {
  grid-row: 1 / span 2;
  align-self: center;
  color: #7da0bd;
}
.diag__basics small {
  color: #94a3b8;
  font-size: 11px;
}
.diag__basics b {
  overflow: hidden;
  color: #334155;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
:global(.diag__education-tooltip) {
  max-width: 360px;
  color: #334155;
  font-weight: 600;
  line-height: 1.6;
  white-space: normal;
  overflow-wrap: anywhere;
}
:global(.metric-detail-tooltip) {
  max-width: 420px;
  color: #334155;
  font-weight: 600;
  line-height: 1.65;
  white-space: normal;
  overflow-wrap: anywhere;
}
.diag__actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #e0ebf5;
  i {
    margin-right: 4px;
  }
}

.diag__score {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 0;
  padding: 18px 18px;
  text-align: center;
  background:
    radial-gradient(
      circle at 50% 32%,
      rgba(64, 158, 255, 0.12),
      transparent 52%
    ),
    rgba(255, 255, 255, 0.7);
}
.diag__score-num {
  display: block;
  font-size: 32px;
  font-weight: 800;
  line-height: 1.1;
}
.diag__score-label {
  display: block;
  font-size: 12px;
  color: #64748b;
  margin-top: 2px;
}
.diag__reco-line {
  margin-top: 8px;
  font-size: 12px;
  font-weight: 800;
  max-width: 156px;
  line-height: 1.45;
}
.diag__reco-line.strong {
  color: #4caf50;
}
.diag__reco-line.recommend {
  color: #409eff;
}
.diag__reco-line.pending {
  color: #e6a23c;
}
.diag__reco-line.reject {
  color: #f56c6c;
}

.candidate-assessment {
  display: grid;
  grid-template-columns: minmax(260px, 0.78fr) minmax(420px, 1.22fr);
  gap: 12px;
  margin: 14px 0 16px;
}
.assessment-portrait-panel,
.assessment-table-panel {
  min-width: 0;
  padding: 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
}
.assessment-portrait-panel {
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
}
.assessment-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}
.assessment-panel__head small {
  display: block;
  margin-bottom: 3px;
  color: #7c8da5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0;
}
.assessment-panel__head h3 {
  margin: 0;
  color: #1e293b;
  font-size: 15px;
}
.assessment-panel__head strong {
  font-size: 24px;
  line-height: 1;
}
.assessment-tools {
  display: flex;
  align-items: center;
  gap: 8px;
}
.assessment-count {
  padding: 3px 8px;
  border-radius: 999px;
  background: #eef6ff;
  color: #409eff;
  font-size: 12px;
  font-weight: 700;
}

/* === 人才画像 === */
.portrait-identity {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0 12px;
  border-bottom: 1px dashed #e2e8f0;
}
.portrait-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  flex: none;
  border-radius: 12px;
  color: #fff;
  font-size: 18px;
  font-weight: 800;
}
.portrait-identity__copy {
  min-width: 0;
}
.portrait-identity__copy strong {
  display: block;
  color: #1e293b;
  font-size: 14px;
  font-weight: 800;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.portrait-identity__copy span {
  display: block;
  margin-top: 2px;
  color: #64748b;
  font-size: 12px;
  line-height: 1.4;
}

.portrait-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 10px 0;
}
.portrait-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 700;

  i {
    font-size: 11px;
  }
}
.portrait-tag.strong {
  background: #eaf7ec;
  color: #4caf50;
}
.portrait-tag.primary {
  background: #eef6ff;
  color: #409eff;
}
.portrait-tag.accent {
  background: #e9f8f8;
  color: #13c2c2;
}
.portrait-tag.watch {
  background: #fdf3e2;
  color: #e6a23c;
}

.portrait-dims {
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 4px 0 10px;
}
.portrait-dim__top {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 4px;
  color: #475569;
  font-size: 12px;
  font-weight: 600;

  b {
    font-size: 13px;
    font-weight: 800;
  }
}
/* 进度条 + 基准刻度：一眼看出得分与岗位要求的差距 */
.portrait-dim__track {
  position: relative;
  height: 7px;
  border-radius: 999px;
  background: #eef2f7;
  overflow: visible;
}
.portrait-dim__fill {
  display: block;
  height: 100%;
  border-radius: 999px;
  transition: width 0.3s ease;
}
.portrait-dim__target {
  position: absolute;
  top: -3px;
  width: 2px;
  height: 13px;
  margin-left: -1px;
  border-radius: 1px;
  background: #13c2c2;
}
.portrait-dim__status {
  display: inline-block;
  margin-top: 3px;
  font-size: 11px;
  font-weight: 700;
}

.portrait-legend {
  display: flex;
  justify-content: center;
  gap: 18px;
  padding-top: 8px;
  border-top: 1px dashed #e2e8f0;
  color: #64748b;
  font-size: 12px;
}
.portrait-legend span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.portrait-legend i {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}
.candidate-dot {
  background: #409eff;
}
.requirement-dot {
  background: #13c2c2;
}
.assessment-table {
  overflow: hidden;
  border: 1px solid #e8eef5;
  border-radius: 7px;
}
.assessment-table__row {
  display: grid;
  grid-template-columns: 92px minmax(150px, 1fr) minmax(150px, 1fr) 70px 82px 70px;
  align-items: center;
  min-height: 43px;
  border-bottom: 1px solid #eef2f7;
  color: #475569;
  font-size: 12px;
}
.assessment-table__row:last-child {
  border-bottom: 0;
}
.assessment-table__row > span {
  min-width: 0;
  padding: 8px 10px;
}
.assessment-table__row--head {
  min-height: 36px;
  background: #f8fafc;
  color: #64748b;
  font-size: 12px;
  font-weight: 700;
}
.metric-name {
  color: #1e293b;
  font-weight: 700;
}
.metric-score {
  color: #409eff;
  font-size: 15px;
  font-weight: 800;
}
.metric-standard,
.metric-fact,
.metric-evidence {
  overflow: hidden;
  color: #64748b;
  line-height: 1.45;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.metric-status {
  justify-self: start;
  padding: 3px 8px !important;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
}
.status-strong {
  background: #e7f6e7;
  color: #4caf50;
}
.status-pass {
  background: #ecf5ff;
  color: #409eff;
}
.status-watch {
  background: #fdf3e2;
  color: #e6a23c;
}
.status-risk {
  background: #fdecec;
  color: #f56c6c;
}
.status-neutral {
  background: #f1f5f9;
  color: #64748b;
}

/* 可编辑表格：得分/基准列换成数字输入框，需要更宽的列 */
.assessment-table--editable {
  .assessment-table__row {
    grid-template-columns: 84px minmax(140px, 1fr) minmax(150px, 1fr) 86px 92px 70px;
  }

  .metric-score,
  .metric-target {
    padding: 5px 6px;
  }

  :deep(.el-input-number) {
    width: 100%;
  }

  :deep(.el-input-number .el-input__wrapper) {
    padding-left: 7px;
    padding-right: 30px;
  }

  :deep(.el-input-number .el-input__inner) {
    text-align: left;
    font-weight: 800;
  }

  .metric-score :deep(.el-input__inner) {
    color: #409eff;
  }
  .metric-target :deep(.el-input__inner) {
    color: #13c2c2;
  }
}
.assessment-save-state {
  color: #13c2c2;
  font-size: 12px;
  font-weight: 700;
}

.metric-detail-summary {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #f8fafc;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
}
.metric-detail-summary__reco {
  padding: 3px 9px;
  border-radius: 999px;
}
.metric-detail-summary__reco.strong {
  background: #e7f6e7;
  color: #4caf50;
}
.metric-detail-summary__reco.recommend {
  background: #ecf5ff;
  color: #409eff;
}
.metric-detail-summary__reco.pending {
  background: #fdf3e2;
  color: #e6a23c;
}
.metric-detail-summary__reco.reject {
  background: #fdecec;
  color: #f56c6c;
}
.metric-detail-scroll {
  overflow-x: auto;
  overflow-y: hidden;
  padding-bottom: 2px;
  border-radius: 8px;
}
.metric-detail-table {
  overflow: hidden;
  min-width: 1088px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
}
.metric-detail-table__row {
  display: grid;
  grid-template-columns: 96px minmax(300px, 1.15fr) minmax(300px, 1.15fr) 116px 116px 96px;
  align-items: stretch;
  border-bottom: 1px solid #eef2f7;
  color: #475569;
  font-size: 13px;
}
.metric-detail-table__row:last-child {
  border-bottom: 0;
}
.metric-detail-table__row > span {
  display: flex;
  align-items: center;
  min-width: 0;
  padding: 12px;
  border-right: 1px solid #eef2f7;
}
.metric-detail-table__row > span:last-child {
  border-right: 0;
}
.metric-detail-table__row--head {
  min-height: 38px;
  background: #f8fafc;
  color: #64748b;
  font-weight: 800;
}
.metric-detail-table__row--head > span {
  min-height: 38px;
}
.metric-detail-table .metric-name {
  color: #0f172a;
  font-weight: 800;
}
.metric-detail-text {
  display: block;
  line-height: 1.65;
  white-space: normal;
  overflow-wrap: anywhere;
}
.metric-detail-table__row > .metric-detail-text {
  display: block;
}
.metric-detail-table .metric-score,
.metric-detail-table .metric-target {
  justify-content: center;
  padding: 10px 12px;
}
.metric-detail-table .metric-status {
  align-self: center;
  justify-self: center;
  justify-content: center;
  width: fit-content;
  min-width: 54px;
  margin: 0;
  white-space: nowrap;
}
.metric-detail-dialog :deep(.el-dialog__body) {
  max-height: 66vh;
  overflow: auto;
}
.metric-detail-dialog :deep(.el-input-number) {
  width: 88px;
}

.talent-skill-fit {
  display: grid;
  grid-template-columns: minmax(260px, 0.78fr) minmax(420px, 1.22fr);
  align-items: start;
  gap: 12px;
  margin: 0 0 16px;
}
.skill-funnel-card,
.skill-matrix-card {
  box-sizing: border-box;
  min-width: 0;
  padding: 14px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
}
.skill-funnel-card {
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
}
.skill-matrix-card {
  display: flex;
  flex-direction: column;
}
.funnel-heading,
.evaluation-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 10px;
}
.funnel-heading small,
.evaluation-card-head small {
  display: block;
  margin-bottom: 3px;
  color: #7c8da5;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0;
}
.funnel-heading h3,
.evaluation-card-head h3 {
  margin: 0;
  color: #1e293b;
  font-size: 15px;
}
.funnel-heading span {
  flex: 0 0 auto;
  color: #64748b;
  font-size: 12px;
}
.funnel-heading b {
  margin-left: 4px;
  color: #409eff;
  font-size: 18px;
}
.evaluation-card-head > span {
  flex: 0 0 auto;
  padding: 3px 8px;
  color: #409eff;
  font-size: 12px;
  font-weight: 700;
  background: #eef6ff;
  border-radius: 999px;
}
.skill-funnel {
  display: grid;
  gap: 8px;
  padding: 0;
}
.funnel-stage {
  display: grid;
  grid-template-columns: 76px minmax(0, 1fr);
  gap: 6px 10px;
  align-items: center;
  min-height: 42px;
}
.funnel-stage__meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.funnel-stage__meta span {
  color: #64748b;
  font-size: 11px;
  font-weight: 800;
}
.funnel-stage__meta strong {
  color: #1e293b;
  font-size: 14px;
  line-height: 1.15;
}
.funnel-bar-track {
  position: relative;
  height: 24px;
  overflow: hidden;
  background: #eef5f8;
  border: 1px solid #e1ebf0;
  border-radius: 7px;
}
.funnel-bar-track i {
  position: absolute;
  inset: 0 auto 0 0;
  display: block;
  min-width: 28px;
  border-radius: inherit;
  transition: width 0.35s ease;
}
.funnel-stage.required .funnel-bar-track i {
  background: linear-gradient(90deg, #0e8297, #28b4a6);
}
.funnel-stage.matched .funnel-bar-track i {
  background: linear-gradient(90deg, #3b8fb8, #7fc9d5);
}
.funnel-stage.project .funnel-bar-track i {
  background: linear-gradient(90deg, #8b7ad8, #b7a9ef);
}
.funnel-stage.missing .funnel-bar-track i {
  background: linear-gradient(90deg, #f08a24, #f7bf6a);
}
.funnel-skills {
  grid-column: 2;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  min-width: 0;
}
.funnel-skills span,
.funnel-skills em {
  max-width: 100%;
  padding: 3px 7px;
  overflow: hidden;
  color: #5a7079;
  font-size: 10px;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
  background: #f7fbfc;
  border: 1px solid #e2ecee;
  border-radius: 999px;
}
.funnel-skills em {
  color: #8a9aa1;
  font-style: normal;
  background: #fbfcfd;
}
.funnel-expand-button {
  flex: 0 0 auto;
  padding: 3px 7px;
  color: #1684a0;
  font-size: 10px;
  line-height: 1.2;
  white-space: nowrap;
  background: #eef8fb;
  border: 1px solid #c9e8ee;
  border-radius: 999px;
  cursor: pointer;
}
.funnel-expand-button:hover {
  color: #0e6176;
  background: #e2f3f7;
}
.funnel-summary {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  margin-top: 10px;
}
.funnel-summary div {
  min-width: 0;
  padding: 8px 10px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
}
.funnel-summary span {
  display: block;
  margin-bottom: 3px;
  color: #71858e;
  font-size: 10px;
}
.funnel-summary strong {
  display: block;
  overflow: hidden;
  color: #1e293b;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.skill-matrix-table {
  flex: 1;
  max-height: 270px;
  overflow-x: hidden;
  overflow-y: auto;
  border: 1px solid #e8eef5;
  border-radius: 8px;
}
.skill-matrix-table header,
.skill-matrix-row {
  display: grid;
  grid-template-columns: 1.15fr 0.9fr 1.1fr 0.8fr 1.15fr;
  align-items: center;
  min-height: 40px;
  padding: 0 12px;
  column-gap: 10px;
}
.skill-matrix-table header {
  color: #64748b;
  font-size: 12px;
  font-weight: 800;
  background: #f8fafc;
  border-bottom: 1px solid #e8eef5;
}
.skill-matrix-row {
  color: #475569;
  font-size: 12px;
  border-top: 1px solid #eef2f7;
}
.skill-matrix-row:first-of-type {
  border-top: 0;
}
.skill-matrix-row strong {
  overflow: hidden;
  color: #1e293b;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.skill-matrix-row > span {
  font-variant-numeric: tabular-nums;
}
.skill-matrix-row em {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #1e293b;
  font-style: normal;
  font-weight: 700;
}
.skill-matrix-row em i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  box-shadow: 0 2px 6px rgba(30, 62, 74, 0.15);
}
.skill-matrix-row em.basic i {
  background: linear-gradient(135deg, #f6c86a, #d69a25);
}
.skill-matrix-row em.matched i {
  background: linear-gradient(135deg, #74d9a8, #28ad70);
}
.skill-matrix-row em.missing i {
  background: linear-gradient(135deg, #ef6b78, #c72f48);
}
.skill-matrix-row em.exceed i {
  background: linear-gradient(135deg, #6ca7f1, #2f6dcc);
}

.diag__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 14px 0;
}
.skill-tag {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 13px;
  em {
    font-style: normal;
    opacity: 0.7;
    margin-left: 4px;
  }
}
.skill-tag.conf-high {
  background: #f0f9eb;
  color: #67c23a;
}
.skill-tag.conf-mid {
  background: #ecf5ff;
  color: #409eff;
}
.skill-tag.conf-low {
  background: #fdf6ec;
  color: #e6a23c;
}

.diag__charts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.chart-cell {
  margin-top: 8px;
}
.chart-cell__title {
  font-weight: 700;
  margin: 0 0 6px;
  font-size: 14px;
}
.chart-h {
  height: 240px;
  width: 100%;
}

.radar-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 14px;
  margin-top: 8px;
  padding: 8px 10px;
  background: #f8fafb;
  border-radius: 6px;
}
.radar-legend__item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}
.radar-legend__item b {
  font-weight: 600;
  color: #303133;
}
.radar-legend__item em {
  font-style: normal;
  color: #909399;
}

.diag__dims {
  margin: 16px 0;
}
.dim-row {
  display: grid;
  grid-template-columns: 130px 1fr;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  font-size: 13px;
}

.diag__skills {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin: 16px 0;
}
.skill-group h4 {
  margin: 0 0 8px;
  font-size: 14px;
}
.skill-group .ent-tag {
  margin: 0 6px 6px 0;
}

.diag__note {
  background: #f6faff;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
}
.diag__note p {
  margin: 4px 0;
  font-size: 13px;
  line-height: 1.6;
}

.diag__remark h4 {
  margin: 0 0 10px;
  font-size: 15px;
}

/* === 人工审核 === */
.diag__review {
  margin: 16px 0;
  padding: 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: linear-gradient(180deg, #ffffff 0%, #f9fdfd 100%);
}
.diag__review--side {
  margin: 0;
  padding: 18px 16px;
  border-width: 0;
  border-radius: 0;
  background:
    linear-gradient(
      180deg,
      rgba(255, 255, 255, 0.88),
      rgba(247, 251, 255, 0.72)
    ),
    #fff;
}
.diag__review-status {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 14px;
  padding: 10px 11px;
  border: 1px solid #dbeafe;
  border-radius: 8px;
  background: #f6faff;

  span {
    color: #64748b;
    font-size: 12px;
    font-weight: 700;
  }

  strong {
    flex: 0 0 auto;
  }
}
.diag__review-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 12px;

  h4 {
    margin: 0;
    color: #1e293b;
    font-size: 15px;

    i {
      margin-right: 5px;
      color: #13c2c2;
    }
  }

  small {
    color: #94a3b8;
    font-size: 11px;
    white-space: nowrap;
  }
}
.review-options {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
}
.diag__review--side .review-options {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}
.review-option {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px 8px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #fff;
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition:
    border-color 0.2s ease,
    background 0.2s ease,
    color 0.2s ease;

  /* 原生 radio 只用于承载状态，视觉由 label 自身表现 */
  input {
    position: absolute;
    opacity: 0;
    width: 0;
    height: 0;
  }

  &:hover {
    border-color: #93c5fd;
    background: #f8fbff;
  }
}
.diag__review--side .review-option {
  justify-content: center;
  min-height: 42px;
  font-size: 12px;
}
.diag__review-submit {
  width: 100%;
  margin-top: 12px;
  font-weight: 700;
}
.review-option.checked.unqualified {
  border-color: #f56c6c;
  background: #fdecec;
  color: #f56c6c;
}
.review-option.checked.passed {
  border-color: #4caf50;
  background: #eaf7ec;
  color: #4caf50;
}
.review-option.checked.uncertain {
  border-color: #e6a23c;
  background: #fdf3e2;
  color: #e6a23c;
}
.review-option.checked.pending_interview {
  border-color: #409eff;
  background: #ecf5ff;
  color: #409eff;
}

.review-hint {
  margin: 10px 0 12px;
  color: #94a3b8;
  font-size: 12px;

  i {
    margin-right: 4px;
  }
}

/* === 岗位信息弹窗 === */
.job-info__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 1px solid #eef2f7;

  h3 {
    margin: 0 0 8px;
    color: #1e293b;
    font-size: 19px;
  }
}
.job-info__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.job-info__salary {
  text-align: right;
  flex: none;

  small {
    display: block;
    color: #94a3b8;
    font-size: 12px;
  }
  strong {
    color: #f56c6c;
    font-size: 18px;
    font-weight: 800;
  }
}
.job-info__meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  margin: 14px 0;
  padding: 12px;
  border-radius: 8px;
  background: #f8fafc;

  small {
    display: block;
    margin-bottom: 3px;
    color: #94a3b8;
    font-size: 12px;
  }
  span {
    color: #1e293b;
    font-size: 13px;
    font-weight: 700;
  }
}
.job-info__section {
  margin-top: 16px;

  h4 {
    margin: 0 0 8px;
    color: #1e293b;
    font-size: 14px;

    i {
      color: #409eff;
      margin-right: 6px;
    }
  }

  p {
    margin: 0;
    color: #475569;
    font-size: 13px;
    line-height: 1.7;
  }
}
.job-info__list {
  margin: 0;
  padding-left: 20px;
  color: #475569;
  font-size: 13px;
  line-height: 1.8;
}
.job-info__list--check {
  list-style: none;
  padding-left: 0;

  li::before {
    content: "✓";
    margin-right: 7px;
    color: #4caf50;
    font-weight: 800;
  }
}
.job-info__skills {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.job-info__skill {
  padding: 10px;
  border: 1px solid #eef2f7;
  border-radius: 8px;

  b {
    color: #1e293b;
    font-size: 13px;
  }
  span {
    margin-left: 6px;
    color: #94a3b8;
    font-size: 12px;
  }
}
.job-info__skill-track {
  height: 5px;
  margin-top: 7px;
  border-radius: 999px;
  background: #eef2f7;
  overflow: hidden;

  i {
    display: block;
    height: 100%;
    border-radius: 999px;
    background: linear-gradient(90deg, #409eff, #13c2c2);
  }
}

/* 简历预览弹窗 */
.resume-preview__source {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f6faff;
  color: #64748b;
  font-size: 12px;

  a {
    margin-left: auto;
    color: #409eff;
    text-decoration: none;
  }
}
.resume-pdf-frame {
  width: 100%;
  height: 68vh;
  border: 1px solid #dbe4ee;
  border-radius: 8px;
  background: #fff;
}
.resume-paper {
  max-height: 68vh;
  overflow-y: auto;
  padding: 30px 38px;
  border: 1px solid #dbe4ee;
  border-radius: 4px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(15, 23, 42, 0.08);
  font-size: 13px;
  color: #334155;
}
.resume-paper__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 14px;
  border-bottom: 2px solid #409eff;
  h3 {
    margin: 0;
    font-size: 20px;
    color: #1e293b;
  }
}
.resume-paper__photo {
  width: 78px;
  height: 98px;
  flex: 0 0 auto;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #dbe4ee;
}
.resume-paper__title {
  margin: 4px 0 0;
  color: #64748b;
  font-size: 13px;
}
.resume-paper__contact {
  display: flex;
  flex-direction: column;
  gap: 4px;
  text-align: right;
  font-size: 12px;
  color: #64748b;
  i {
    color: #94a3b8;
    margin-right: 4px;
  }
}
.resume-paper__basics {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px 24px;
  margin: 16px 0;
  div {
    display: flex;
    gap: 8px;
  }
  label {
    color: #94a3b8;
    min-width: 56px;
  }
  span {
    color: #334155;
    font-weight: 600;
  }
}
.resume-paper__section {
  margin: 16px 0;
}
.resume-paper__section h4 {
  margin: 0 0 10px;
  font-size: 14px;
  color: #1e293b;
  padding-left: 8px;
  border-left: 3px solid #409eff;
}
.resume-paper__skills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.resume-paper__text {
  margin: 0;
  color: #475569;
  line-height: 1.8;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}
.resume-paper__certificates {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}
.resume-certificate {
  display: flex;
  align-items: center;
  min-height: 44px;
  padding: 8px;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  background: #f8fafc;

  img {
    width: 100%;
    max-height: 220px;
    object-fit: contain;
  }
  a {
    color: #409eff;
    text-decoration: none;
    overflow-wrap: anywhere;
  }
}
.resume-paper__project {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  margin-bottom: 6px;
  background: #f8fafc;
  border-radius: 6px;
  .proj-name {
    font-weight: 600;
  }
  .proj-match {
    color: #409eff;
    font-size: 12px;
  }
}
.resume-paper__tip {
  margin: 12px 0 0;
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 1100px) {
  .talent-layout {
    grid-template-columns: 1fr;
  }
  .talent-left {
    position: static;
    max-height: none;
  }
  .candidate-assessment,
  .talent-skill-fit {
    grid-template-columns: 1fr;
  }
  .diag__charts,
  .diag__skills {
    grid-template-columns: 1fr;
  }
  .diag__head {
    grid-template-columns: 1fr;
  }
  .diag__review--side {
    border-width: 1px 0 0;
  }
  .diag__score {
    border-top: 1px solid #dce9f7;
    border-left: 0;
  }
}
</style>
