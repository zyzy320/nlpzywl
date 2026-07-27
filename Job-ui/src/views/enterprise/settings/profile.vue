<template>
  <div class="ent-page management-page">
    <PageHeader
      title="企业管理设置"
      subtitle="配置企业画像、发现偏好、筛选匹配与招聘规则"
      :show-refresh="false"
      :progress="completion"
    >
      <template #stats>
        <div class="page-header__stats">
          <div class="overview-card__stats">
            <div class="overview-stat">
              <div class="overview-stat__icon">
                <i class="fas fa-industry"></i>
              </div>
              <strong>{{ settings.profile.industry.length }}</strong>
              <span>所属行业</span>
            </div>
            <div class="overview-stat">
              <div class="overview-stat__icon">
                <i class="fas fa-binoculars"></i>
              </div>
              <strong>{{ settings.discovery.focusIndustries.length }}</strong>
              <span>关注行业</span>
            </div>
            <div class="overview-stat">
              <div class="overview-stat__icon">
                <i class="fas fa-sitemap"></i>
              </div>
              <strong>{{ departmentOptions.length }}</strong>
              <span>组织部门</span>
            </div>
            <div class="overview-stat">
              <div class="overview-stat__icon">
                <i class="fas fa-bullseye"></i>
              </div>
              <strong>{{ settings.matching.minMatchScore }}%</strong>
              <span>最低匹配分</span>
            </div>
          </div>
        </div>
      </template>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="10" animated />

    <template v-else>
      <div class="settings-shell">
        <aside class="settings-nav">
          <div class="settings-nav__title">设置导航</div>
          <button
            v-for="item in sectionItems"
            :key="item.key"
            type="button"
            class="settings-nav__item"
            :class="{ active: activeSection === item.key }"
            @click="handleNavClick(item.key)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </button>
        </aside>

        <main class="settings-content">
          <section
            :ref="(el) => setSectionRef('profile', el)"
            class="ent-card settings-section"
            data-section="profile"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">01</span>
                <div>
                  <h3>企业画像</h3>
                  <p>用于判断岗位与企业行业、规模和业务方向的匹配程度。</p>
                </div>
              </div>
              <span
                class="section-state"
                :class="{ complete: profileComplete }"
              >
                <el-icon><CircleCheck /></el-icon>
                {{ profileComplete ? "信息完整" : "待补充" }}
              </span>
            </div>

            <div
              v-if="profileEditorMode === 'source'"
              class="profile-generator"
            >
              <div class="profile-generator__intro">
                <div>
                  <span class="profile-generator__eyebrow">PROFILE SOURCE</span>
                  <h4>上传企业资料，或用一段完整描述生成企业画像</h4>
                  <p>
                    支持粘贴公司介绍、主营业务、客户群体、技术方向、招聘偏好等内容；也可以上传企业介绍文件作为画像来源。
                  </p>
                </div>
                <el-button
                  v-if="profileComplete"
                  :icon="RefreshRight"
                  round
                  @click="profileEditorMode = 'generated'"
                >
                  返回已生成画像
                </el-button>
              </div>

              <div class="profile-source-grid">
                <article class="profile-source-card profile-source-card--text">
                  <div class="profile-source-card__head">
                    <el-icon><EditPen /></el-icon>
                    <div>
                      <strong>文字描述</strong>
                      <span>适合直接粘贴长文本，越完整生成越准确</span>
                    </div>
                  </div>
                  <el-input
                    v-model="profileSourceText"
                    type="textarea"
                    :rows="9"
                    maxlength="2000"
                    show-word-limit
                    placeholder="例如：公司主营业务、核心产品、行业方向、服务客户、技术栈、组织规模、招聘目标、文化关键词……"
                  />
                </article>

                <article class="profile-source-card">
                  <div class="profile-source-card__head">
                    <el-icon><Document /></el-icon>
                    <div>
                      <strong>资料文件</strong>
                      <span>支持上传企业介绍、招聘手册或岗位规划资料</span>
                    </div>
                  </div>
                  <el-upload
                    class="profile-upload"
                    drag
                    action="#"
                    :auto-upload="false"
                    :limit="1"
                    :file-list="profileUploadList"
                    accept=".txt,.md,.pdf,.doc,.docx"
                    :on-change="handleProfileFileChange"
                    :on-remove="handleProfileFileRemove"
                    :on-exceed="handleProfileFileExceed"
                  >
                    <el-icon class="profile-upload__icon"
                      ><UploadFilled
                    /></el-icon>
                    <div class="profile-upload__title">
                      拖拽文件到这里，或点击上传
                    </div>
                    <div class="profile-upload__tip">
                      TXT/MD 可读取内容，PDF/DOC 将先使用文件名和描述生成
                    </div>
                  </el-upload>
                </article>
              </div>

              <div class="profile-generator__actions">
                <span>{{ profileSourceSummary }}</span>
                <el-button
                  class="profile-generate-button"
                  type="primary"
                  size="large"
                  :icon="MagicStick"
                  :loading="profileGenerating"
                  @click="generateEnterpriseProfile"
                >
                  生成企业画像
                </el-button>
              </div>
            </div>

            <template v-else>
              <div class="profile-graph-panel">
                <div class="profile-graph-panel__head">
                  <div>
                    <span class="profile-generator__eyebrow"></span>
                    <h4>企业画像图谱</h4>
                  </div>
                  <el-button :icon="EditPen" round @click="editProfileSource">
                    调整画像来源
                  </el-button>
                </div>

                <div class="profile-graph">
                  <svg
                    class="profile-graph__lines"
                    viewBox="0 0 100 100"
                    preserveAspectRatio="none"
                    aria-hidden="true"
                  >
                    <line
                      v-for="node in profileGraphNodes"
                      :key="`line-${node.key}`"
                      x1="50"
                      y1="50"
                      :x2="node.x"
                      :y2="node.y"
                    />
                  </svg>
                  <div class="profile-graph__center">
                    <span>企业</span>
                    <strong>{{ profileGraphCenter.name }}</strong>
                    <em>{{ profileGraphCenter.shortName }}</em>
                  </div>
                  <article
                    v-for="node in profileGraphNodes"
                    :key="node.key"
                    class="profile-graph-node"
                    :class="`profile-graph-node--${node.tone}`"
                    :style="{ left: `${node.x}%`, top: `${node.y}%` }"
                  >
                    <span>{{ node.label }}</span>
                    <strong>{{ node.value }}</strong>
                  </article>
                </div>
              </div>
            </template>
          </section>

          <section
            :ref="(el) => setSectionRef('discovery', el)"
            class="ent-card settings-section"
            data-section="discovery"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">02</span>
                <div>
                  <h3>发现偏好</h3>
                  <p>
                    系统会优先展示与关注行业、业务场景或技术关键词相关的新兴岗位。
                  </p>
                </div>
              </div>
              <div class="switch-inline">
                <span>个性化发现</span>
                <el-switch
                  v-model="settings.discovery.enabled"
                  inline-prompt
                  active-text="开启"
                  inactive-text="关闭"
                />
              </div>
            </div>

            <el-alert
              type="info"
              :closable="false"
              show-icon
              title="建议至少选择一个关注行业，并填写当前正在布局的业务场景或技术关键词。"
            />

            <el-form
              :model="settings.discovery"
              label-position="top"
              class="settings-form discovery-form"
              :class="{ disabled: !settings.discovery.enabled }"
            >
              <div class="form-grid form-grid--two">
                <el-form-item
                  label="关注行业"
                  :required="settings.discovery.enabled"
                >
                  <el-select
                    v-model="settings.discovery.focusIndustries"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    collapse-tags
                    :max-collapse-tags="3"
                    placeholder="选择或输入行业，回车添加"
                    :disabled="!settings.discovery.enabled"
                    popper-class="discovery-select-dropdown"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in industryOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="关注地区">
                  <el-select
                    v-model="settings.discovery.regions"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="选择或输入关注城市，支持批量添加"
                    :disabled="!settings.discovery.enabled"
                    popper-class="discovery-select-dropdown"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in regionOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="业务场景">
                  <el-select
                    v-model="settings.discovery.businessScenarios"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="选择或输入业务场景，支持自定义添加"
                    :disabled="!settings.discovery.enabled"
                    popper-class="discovery-select-dropdown"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in businessScenarioOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="技术关键词">
                  <el-select
                    v-model="settings.discovery.technologyKeywords"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="选择或输入技术关键词，如：大模型、边缘计算"
                    :disabled="!settings.discovery.enabled"
                    popper-class="discovery-select-dropdown"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in technologyKeywordOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
              </div>

              <el-form-item label="排除关键词">
                <el-select
                  v-model="settings.discovery.excludedKeywords"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="选择或输入不希望出现的岗位/技术方向"
                  :disabled="!settings.discovery.enabled"
                  popper-class="discovery-select-dropdown"
                  style="width: 100%"
                >
                  <el-option
                    v-for="item in excludedKeywordOptions"
                    :key="item"
                    :label="item"
                    :value="item"
                  />
                </el-select>
              </el-form-item>

              <div class="rule-grid">
                <div class="rule-card">
                  <div class="rule-card__head">
                    <span>最低需求增长率</span>
                    <strong>{{ settings.discovery.minGrowth }}%</strong>
                  </div>
                  <el-slider
                    v-model="settings.discovery.minGrowth"
                    :min="0"
                    :max="200"
                    :step="10"
                    :disabled="!settings.discovery.enabled"
                  />
                  <small>过滤增长信号较弱的岗位</small>
                </div>
                <div class="rule-card">
                  <div class="rule-card__head">
                    <span>最低识别可信度</span>
                    <strong>{{ settings.discovery.minConfidence }}%</strong>
                  </div>
                  <el-slider
                    v-model="settings.discovery.minConfidence"
                    :min="50"
                    :max="100"
                    :step="5"
                    :disabled="!settings.discovery.enabled"
                  />
                  <small>可信度越高，结果越少但更稳健</small>
                </div>
                <div class="rule-card">
                  <div class="rule-card__head">
                    <span>数据更新时间范围</span>
                    <strong>{{ settings.discovery.lookbackDays }} 天</strong>
                  </div>
                  <el-segmented
                    v-model="settings.discovery.lookbackDays"
                    :options="lookbackOptions"
                    :disabled="!settings.discovery.enabled"
                  />
                  <small>仅使用所选周期内更新的岗位数据</small>
                </div>
              </div>
            </el-form>
          </section>

          <section
            :ref="(el) => setSectionRef('matching', el)"
            class="ent-card settings-section"
            data-section="matching"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">03</span>
                <div>
                  <h3>筛选与匹配</h3>
                  <p>
                    配置简历筛选门槛和人岗匹配权重，让候选人排序更符合企业判断。
                  </p>
                </div>
              </div>
              <span
                class="section-state"
                :class="{ complete: weightTotal === 100 }"
              >
                <el-icon><ScaleToOriginal /></el-icon>
                权重合计 {{ weightTotal }}%
              </span>
            </div>

            <el-alert
              v-if="weightTotal !== 100"
              type="warning"
              :closable="false"
              show-icon
              title="建议将匹配权重合计调整为 100%，便于后续诊断和排序解释。"
            />

            <el-form
              :model="settings.matching"
              label-position="top"
              class="settings-form matching-form"
            >
              <div class="form-grid form-grid--two">
                <el-form-item label="最低推荐匹配分">
                  <div class="slider-inline">
                    <el-slider
                      v-model="settings.matching.minMatchScore"
                      :min="50"
                      :max="95"
                      :step="5"
                    />
                    <strong>{{ settings.matching.minMatchScore }}%</strong>
                  </div>
                </el-form-item>
                <el-form-item label="简历优先级">
                  <el-segmented
                    v-model="settings.matching.resumePriority"
                    :options="resumePriorityOptions"
                  />
                </el-form-item>
              </div>

              <div class="form-grid form-grid--two">
                <el-form-item label="硬性筛选条件">
                  <el-select
                    v-model="settings.matching.hardRules"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="如：必须有项目经历、接受出差"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="优先技能">
                  <el-select
                    v-model="settings.matching.prioritySkills"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="如：RAG、工业数据治理、Python"
                    style="width: 100%"
                  />
                </el-form-item>
              </div>

              <div class="weight-panel">
                <div class="weight-panel__head">
                  <h4>匹配权重设置</h4>
                  <span>建议总和保持 100%</span>
                </div>
                <div
                  v-for="item in weightItems"
                  :key="item.key"
                  class="weight-row"
                >
                  <span class="weight-row__label">{{ item.label }}</span>
                  <el-slider
                    v-model="settings.matching.weights[item.key]"
                    :min="0"
                    :max="60"
                    :step="5"
                  />
                  <strong>{{ settings.matching.weights[item.key] }}%</strong>
                </div>
              </div>
            </el-form>
          </section>

          <section
            :ref="(el) => setSectionRef('recruitment', el)"
            class="ent-card settings-section"
            data-section="recruitment"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">04</span>
                <div>
                  <h3>招聘默认项</h3>
                  <p>
                    采用新兴岗位或手动创建岗位时自动带入，仍可在发布前单独修改。
                  </p>
                </div>
              </div>
              <span class="section-state complete">
                <el-icon><Briefcase /></el-icon>
                草稿默认值
              </span>
            </div>

            <el-form
              :model="settings.recruitment"
              label-position="top"
              class="settings-form recruitment-form"
            >
              <div class="form-grid form-grid--three">
                <el-form-item label="默认部门">
                  <el-select
                    v-model="settings.recruitment.defaultDepartment"
                    filterable
                    clearable
                    placeholder="选择部门"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in departmentOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="默认职级">
                  <el-select
                    v-model="settings.recruitment.defaultLevel"
                    clearable
                    placeholder="选择职级"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in levelOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="默认工作城市">
                  <el-input
                    v-model="settings.recruitment.defaultCity"
                    placeholder="如：杭州"
                    clearable
                  />
                </el-form-item>
                <el-form-item label="默认招聘人数">
                  <el-input-number
                    v-model="settings.recruitment.defaultHeadcount"
                    class="recruitment-headcount"
                    :min="1"
                    :max="99"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="默认学历">
                  <el-select
                    v-model="settings.recruitment.defaultEducation"
                    clearable
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in educationOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="参考薪资范围">
                  <el-input
                    v-model="settings.recruitment.defaultSalary"
                    placeholder="如：20-35K"
                    clearable
                  />
                </el-form-item>
              </div>

              <div class="switch-row">
                <div>
                  <strong>岗位发布前需要审核</strong>
                  <span
                    >采用新兴岗位后先进入草稿，由招聘负责人确认后再发布。</span
                  >
                </div>
                <el-switch v-model="settings.recruitment.requireApproval" />
              </div>
            </el-form>
          </section>

          <section
            :ref="(el) => setSectionRef('organization', el)"
            class="ent-card settings-section"
            data-section="organization"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">05</span>
                <div>
                  <h3>组织职级</h3>
                  <p>
                    部门和职级会用于岗位创建默认项、岗位归属和能力要求分层。
                  </p>
                </div>
              </div>
              <div class="org-toolbar">
                <div class="org-tabs" role="tablist" aria-label="组织职级视图">
                  <button
                    type="button"
                    class="org-tab"
                    :class="{ active: organizationView === 'departments' }"
                    @click="organizationView = 'departments'"
                  >
                    <span class="org-tab__icon">
                      <el-icon><Folder /></el-icon>
                    </span>
                    <span class="org-tab__copy">
                      <strong>部门结构</strong>
                      <span>{{ departmentOptions.length }} 个部门</span>
                    </span>
                  </button>
                  <button
                    type="button"
                    class="org-tab"
                    :class="{ active: organizationView === 'levels' }"
                    @click="organizationView = 'levels'"
                  >
                    <span class="org-tab__icon">
                      <el-icon><Operation /></el-icon>
                    </span>
                    <span class="org-tab__copy">
                      <strong>职级体系</strong>
                      <span>{{ levelOptions.length }} 个职级</span>
                    </span>
                  </button>
                </div>
                <div class="org-toolbar__actions">
                  <span v-if="lastSavedAt" class="org-toolbar__meta">
                    <el-icon><Clock /></el-icon>
                    最近保存于 {{ lastSavedAt }}
                  </span>
                  <el-button
                    class="org-save-button"
                    type="primary"
                    :loading="organizationSaving"
                    @click="saveOrganizationInline"
                  >
                    <el-icon><Check /></el-icon>
                    保存组织体系
                  </el-button>
                </div>
              </div>
            </div>

            <div class="org-kpis">
              <article class="org-kpi">
                <strong>{{ departmentOptions.length }}</strong>
                <span>部门数量</span>
              </article>
              <article class="org-kpi">
                <strong>{{ levelOptions.length }}</strong>
                <span>职级数量</span>
              </article>
              <article class="org-kpi org-kpi--wide">
                <strong>{{
                  settings.recruitment.defaultDepartment ||
                  departmentOptions[0] ||
                  "未设置"
                }}</strong>
                <span>默认部门</span>
              </article>
              <article class="org-kpi org-kpi--wide">
                <strong>{{
                  settings.recruitment.defaultLevel ||
                  levelOptions[0] ||
                  "未设置"
                }}</strong>
                <span>默认职级</span>
              </article>
            </div>

            <div class="org-workbench">
              <div
                v-if="organizationView === 'departments'"
                class="org-workbench__panel"
              >
                <div class="org-workbench__head">
                  <div class="org-workbench__copy">
                    <h4>部门结构</h4>
                    <p>
                      先搭好一级部门，再补子部门与负责人，默认部门会同步到招聘默认项。
                    </p>
                  </div>
                  <div class="org-workbench__actions">
                    <span class="org-chip">
                      默认部门：{{
                        settings.recruitment.defaultDepartment ||
                        departmentOptions[0] ||
                        "未设置"
                      }}
                    </span>
                    <el-button class="org-add-button" @click="addOrgRootDept">
                      <el-icon><Plus /></el-icon>
                      新增部门
                    </el-button>
                  </div>
                </div>
                <div class="org-workbench__body">
                  <div
                    v-if="!(organization.departments || []).length"
                    class="org-empty"
                  >
                    <p>还没有部门结构，点击右上角先新增一个一级部门。</p>
                  </div>
                  <div v-else class="org-dept-list">
                    <article
                      v-for="(root, index) in organization.departments"
                      :key="root.id || `root-${index}`"
                      class="org-dept-item"
                    >
                      <div class="org-dept-item__top">
                        <div class="org-dept-item__identity">
                          <span class="org-dept-item__index">
                            {{ String(index + 1).padStart(2, "0") }}
                          </span>
                          <div class="org-dept-item__field">
                            <span class="org-dept-item__label">部门名称</span>
                            <el-input
                              v-model="root.label"
                              class="org-dept-item__input"
                              maxlength="30"
                              placeholder="例如 研发中心 / 人力行政中心"
                              @blur="root.label = root.label?.trim?.() || ''"
                            />
                          </div>
                        </div>
                        <div class="org-dept-item__meta">
                          <span
                            v-if="
                              root.label?.trim() ===
                              settings.recruitment.defaultDepartment
                            "
                            class="org-dept-item__badge"
                          >
                            默认部门
                          </span>
                          <el-button
                            v-if="root.label?.trim()"
                            class="org-dept-item__action"
                            text
                            @click="setDefaultDepartment(root.label.trim())"
                          >
                            <el-icon><Star /></el-icon>
                            设为默认
                          </el-button>
                          <el-button
                            class="org-dept-item__delete"
                            text
                            @click="removeOrgDept([index], root)"
                          >
                            <el-icon><Delete /></el-icon>
                            删除
                          </el-button>
                        </div>
                      </div>
                      <div class="org-dept-item__body">
                        <div class="org-dept-item__field">
                          <span class="org-dept-item__label">负责人</span>
                          <el-input
                            v-model="root.owner"
                            class="org-dept-item__input"
                            maxlength="20"
                            placeholder="例如 张伟"
                            @blur="root.owner = root.owner?.trim?.() || ''"
                          />
                        </div>
                        <div class="org-dept-item__field">
                          <span class="org-dept-item__label">下属小组</span>
                          <el-input
                            :model-value="getDepartmentChildrenText(root)"
                            class="org-dept-item__input"
                            placeholder="例如 后端组、前端组、AI创新组"
                            @update:model-value="
                              updateDepartmentChildren(root, $event)
                            "
                          />
                        </div>
                      </div>
                    </article>
                  </div>
                </div>
              </div>

              <div v-else class="org-workbench__panel">
                <div class="org-workbench__head">
                  <div class="org-workbench__copy">
                    <h4>职级体系</h4>
                    <p>
                      按“编码、职责要求、标准等级”三个字段维护，保存后可直接用于岗位模板。
                    </p>
                  </div>
                  <div class="org-workbench__actions">
                    <span class="org-chip">
                      默认职级：{{
                        settings.recruitment.defaultLevel ||
                        levelOptions[0] ||
                        "未设置"
                      }}
                    </span>
                    <el-button class="org-add-button" @click="addOrgLevel">
                      <el-icon><Plus /></el-icon>
                      新增职级
                    </el-button>
                  </div>
                </div>
                <div class="org-workbench__body">
                  <div
                    v-if="!(organization.levels || []).length"
                    class="org-empty"
                  >
                    <p>还没有职级体系，点击右上角新增一个职级模板。</p>
                  </div>
                  <div v-else class="org-level-list">
                    <article
                      v-for="(row, index) in organization.levels"
                      :key="row.level || `level-${index}`"
                      class="org-level-item"
                    >
                      <div class="org-level-item__top">
                        <div class="org-level-item__identity">
                          <span class="org-level-item__index">
                            {{ String(index + 1).padStart(2, "0") }}
                          </span>
                          <div
                            class="org-level-item__field org-level-item__field--code"
                          >
                            <span class="org-level-item__label">职级编码</span>
                            <el-input
                              v-model="row.level"
                              class="org-level-item__code"
                              maxlength="12"
                              placeholder="例如 P3 / M2"
                              @blur="row.level = row.level?.trim?.() || ''"
                            />
                          </div>
                        </div>
                        <div class="org-level-item__meta">
                          <span
                            class="level-pill"
                            :class="{ incomplete: !isOrgLevelComplete(row) }"
                          >
                            {{ isOrgLevelComplete(row) ? "已完整" : "待补充" }}
                          </span>
                          <el-button
                            class="org-level-item__delete"
                            text
                            @click="removeOrgLevel(index)"
                          >
                            <el-icon><Delete /></el-icon>
                            删除
                          </el-button>
                        </div>
                      </div>
                      <div class="org-level-item__body">
                        <div
                          class="org-level-item__field org-level-item__field--requirement"
                        >
                          <span class="org-level-item__label">职责要求</span>
                          <el-input
                            v-model="row.requirement"
                            class="org-level-item__requirement"
                            type="textarea"
                            :autosize="{ minRows: 3, maxRows: 4 }"
                            maxlength="120"
                            show-word-limit
                            placeholder="填写该职级的关键能力要求、职责复杂度或影响范围"
                            @blur="
                              row.requirement = row.requirement?.trim?.() || ''
                            "
                          />
                        </div>
                        <div
                          class="org-level-item__field org-level-item__field--standard"
                        >
                          <span class="org-level-item__label">标准等级</span>
                          <el-select
                            v-model="row.standardLevel"
                            class="org-level-item__standard"
                            clearable
                            placeholder="请选择"
                            style="width: 100%"
                          >
                            <el-option
                              v-for="item in standardLevelOptions"
                              :key="item"
                              :label="item"
                              :value="item"
                            />
                          </el-select>
                        </div>
                      </div>
                    </article>
                  </div>
                </div>
              </div>
            </div>

            <el-dialog
              v-model="departmentDialogVisible"
              title="新增部门"
              width="520px"
              class="org-create-dialog"
              destroy-on-close
            >
              <div class="org-create-form">
                <div class="org-create-form__field">
                  <span class="org-create-form__label">部门名称</span>
                  <el-input
                    v-model="departmentDraft.label"
                    maxlength="30"
                    placeholder="例如 研发中心 / 人力行政中心"
                  />
                </div>
                <div class="org-create-form__field">
                  <span class="org-create-form__label">负责人</span>
                  <el-input
                    v-model="departmentDraft.owner"
                    maxlength="20"
                    placeholder="例如 张伟"
                  />
                </div>
                <div class="org-create-form__field">
                  <span class="org-create-form__label">下属小组</span>
                  <el-input
                    v-model="departmentDraft.childrenText"
                    type="textarea"
                    :autosize="{ minRows: 3, maxRows: 4 }"
                    placeholder="用顿号或逗号分隔，例如：后端组、前端组、AI创新组"
                  />
                </div>
                <label class="org-create-form__check">
                  <input
                    v-model="departmentDraft.setAsDefault"
                    type="checkbox"
                  />
                  <span>同时设为默认部门</span>
                </label>
              </div>
              <template #footer>
                <div class="org-create-form__footer">
                  <el-button @click="departmentDialogVisible = false">
                    取消
                  </el-button>
                  <el-button type="primary" @click="submitDepartmentDialog">
                    确认新增
                  </el-button>
                </div>
              </template>
            </el-dialog>

            <el-dialog
              v-model="levelDialogVisible"
              title="新增职级"
              width="560px"
              class="org-create-dialog"
              destroy-on-close
            >
              <div class="org-create-form">
                <div class="org-create-form__field">
                  <span class="org-create-form__label">职级编码</span>
                  <el-input
                    v-model="levelDraft.level"
                    maxlength="12"
                    placeholder="例如 P3 / M2"
                  />
                </div>
                <div class="org-create-form__field">
                  <span class="org-create-form__label">职责要求</span>
                  <el-input
                    v-model="levelDraft.requirement"
                    type="textarea"
                    :autosize="{ minRows: 4, maxRows: 5 }"
                    maxlength="120"
                    show-word-limit
                    placeholder="填写该职级的关键能力要求、职责复杂度或影响范围"
                  />
                </div>
                <div class="org-create-form__field">
                  <span class="org-create-form__label">标准等级</span>
                  <el-select
                    v-model="levelDraft.standardLevel"
                    placeholder="请选择"
                    style="width: 100%"
                  >
                    <el-option
                      v-for="item in standardLevelOptions"
                      :key="item"
                      :label="item"
                      :value="item"
                    />
                  </el-select>
                </div>
                <label class="org-create-form__check">
                  <input v-model="levelDraft.setAsDefault" type="checkbox" />
                  <span>同时设为默认职级</span>
                </label>
              </div>
              <template #footer>
                <div class="org-create-form__footer">
                  <el-button @click="levelDialogVisible = false">
                    取消
                  </el-button>
                  <el-button type="primary" @click="submitLevelDialog">
                    确认新增
                  </el-button>
                </div>
              </template>
            </el-dialog>
          </section>

          <section
            :ref="(el) => setSectionRef('notifications', el)"
            class="ent-card settings-section"
            data-section="notifications"
          >
            <div class="settings-section__head">
              <div class="section-title">
                <span class="section-title__badge">06</span>
                <div>
                  <h3>消息提醒</h3>
                </div>
              </div>
              <div class="switch-inline">
                <span>消息推送</span>
                <el-switch
                  v-model="settings.notifications.enabled"
                  inline-prompt
                  active-text="开启"
                  inactive-text="关闭"
                />
              </div>
            </div>

            <div
              class="notification-box"
              :class="{ disabled: !settings.notifications.enabled }"
            >
              <div class="notification-row notification-row--frequency">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><Clock /></el-icon>
                      </span>
                      提醒频率
                    </strong>
                    <span>合并相近信号，减少重复通知。</span>
                  </div>
                </div>
                <el-segmented
                  class="notification-frequency"
                  v-model="settings.notifications.frequency"
                  :options="frequencyOptions"
                />
              </div>
              <div class="notification-row notification-row--channels">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><Bell /></el-icon>
                      </span>
                      接收方式
                    </strong>
                    <span>至少保留一种提醒渠道。</span>
                  </div>
                </div>
                <el-checkbox-group
                  v-model="settings.notifications.channels"
                  class="notification-channels"
                >
                  <el-checkbox value="inApp">站内消息</el-checkbox>
                  <el-checkbox value="email">企业邮箱</el-checkbox>
                </el-checkbox-group>
              </div>
              <div class="notification-row">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><CircleCheck /></el-icon>
                      </span>
                      高增长岗位
                    </strong>
                    <span>岗位增长率超过设置阈值时提醒。</span>
                  </div>
                </div>
                <el-switch v-model="settings.notifications.notifyHighGrowth" />
              </div>
              <div class="notification-row">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><MagicStick /></el-icon>
                      </span>
                      新增匹配岗位
                    </strong>
                    <span>出现符合关注方向的新岗位时提醒。</span>
                  </div>
                </div>
                <el-switch v-model="settings.notifications.notifyNewMatch" />
              </div>
              <div class="notification-row">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><Star /></el-icon>
                      </span>
                      高匹配候选人
                    </strong>
                    <span>候选人匹配分达到推荐阈值时提醒招聘负责人。</span>
                  </div>
                </div>
                <el-switch
                  v-model="settings.notifications.notifyHighMatchCandidate"
                />
              </div>
              <div class="notification-row">
                <div class="notification-row__main">
                  <div>
                    <strong>
                      <span class="notification-row__icon">
                        <el-icon><Document /></el-icon>
                      </span>
                      待筛选简历积压
                    </strong>
                    <span>待处理简历超过设定数量时提醒。</span>
                  </div>
                </div>
                <el-switch
                  v-model="settings.notifications.notifyResumeBacklog"
                />
              </div>
            </div>
          </section>

          <div class="action-bar">
            <div class="action-bar__info">
              <el-icon><InfoFilled /></el-icon>
              <span>
                {{
                  lastSavedAt
                    ? `最近保存于 ${lastSavedAt}`
                    : "配置保存后会立即用于新兴岗位发现、岗位草稿和匹配筛选"
                }}
              </span>
            </div>
            <div class="action-bar__actions">
              <el-button size="large" @click="loadData">重置</el-button>
              <el-button
                class="action-save-button"
                type="primary"
                size="large"
                :loading="saving"
                @click="saveSettings"
              >
                <el-icon><Check /></el-icon>
                保存管理设置
              </el-button>
            </div>
          </div>
        </main>
      </div>
    </template>
  </div>
</template>

<script setup>
import {
  computed,
  defineComponent,
  nextTick,
  onActivated,
  onBeforeUnmount,
  onMounted,
  ref,
  watch,
} from "vue";
import { useRoute } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Aim,
  Bell,
  Briefcase,
  Check,
  CircleCheck,
  Clock,
  Delete,
  Document,
  EditPen,
  Folder,
  Filter,
  InfoFilled,
  List,
  MagicStick,
  OfficeBuilding,
  Operation,
  Plus,
  RefreshRight,
  ScaleToOriginal,
  Setting,
  Star,
  UploadFilled,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import {
  getIndustryOptions,
  getManagementSettings,
  getOrganization,
  saveManagementSettings,
  saveOrganization,
} from "@/api/enterprise/settings";

const route = useRoute();

const loading = ref(true);
const saving = ref(false);
const organizationSaving = ref(false);
const settings = ref(null);
const organization = ref({ departments: [], levels: [] });
const organizationView = ref("departments");
const departmentDialogVisible = ref(false);
const levelDialogVisible = ref(false);
const departmentDraft = ref({
  label: "",
  owner: "",
  childrenText: "",
  setAsDefault: false,
});
const levelDraft = ref({
  level: "",
  requirement: "",
  standardLevel: "",
  setAsDefault: false,
});
const industryOptions = ref([]);
const lastSavedAt = ref("");
const activeSection = ref("profile");
const currentYear = new Date().getFullYear();
const profileEditorMode = ref("source");
const profileSourceText = ref("");
const profileUploadList = ref([]);
const profileSourceFileName = ref("");
const profileGenerating = ref(false);

const sectionRefs = {};
let observer = null;
let isProgrammaticScroll = false;
let scrollRoot = null;
let orgIdSeed = 1;

const scaleOptions = [
  "50人以下",
  "50-100人",
  "100-500人",
  "500-1000人",
  "1000-5000人",
  "5000人以上",
];
const educationOptions = ["不限", "大专", "本科", "硕士", "博士"];

// === 行业选项（丰富版） ===
const defaultIndustryOptions = [
  "智能制造",
  "工业互联网",
  "物联网",
  "人工智能",
  "大模型 / AIGC",
  "新能源",
  "智能网联汽车",
  "半导体 / 芯片",
  "生物医药",
  "医疗器械",
  "金融科技",
  "数字零售 / 电商",
  "现代物流",
  "智慧农业",
  "元宇宙 / 3D 渲染",
  "网络安全",
  "云计算 / 云原生",
  "大数据",
  "机器人",
  "低空经济",
];

// === 地区选项（覆盖一二线 + 新一线城市） ===
const regionOptions = [
  "北京",
  "上海",
  "广州",
  "深圳",
  "杭州",
  "苏州",
  "南京",
  "成都",
  "武汉",
  "西安",
  "重庆",
  "天津",
  "青岛",
  "厦门",
  "宁波",
  "合肥",
  "长沙",
  "郑州",
  "东莞",
  "佛山",
  "无锡",
  "大连",
  "沈阳",
  "济南",
  "福州",
  "大湾区",
  "长三角",
  "京津冀",
];

// === 业务场景选项 ===
const businessScenarioOptions = [
  "业务流程智能化",
  "设备预测性维护",
  "生产运营优化",
  "供应链协同",
  "智能质检 / 机器视觉",
  "智能客服 / 对话机器人",
  "营销自动化",
  "财务共享 / 费控",
  "人力资源数字化",
  "数据中台 / BI 分析",
  "研发效能提升",
  "能源管理 / 双碳",
  "安全合规治理",
  "仓储物流调度",
  "门店运营数字化",
];

// === 技术关键词选项 ===
const technologyKeywordOptions = [
  "工业 4.0",
  "边缘计算",
  "数字孪生",
  "大语言模型 (LLM)",
  "多模态大模型",
  "Agent / 智能体",
  "RAG / 检索增强",
  "计算机视觉 (CV)",
  "知识图谱",
  "云原生",
  "Kubernetes",
  "微服务",
  "低代码 / 零代码",
  "数据湖仓",
  "实时数仓",
  "隐私计算",
  "联邦学习",
  "AI  Infra",
  "MLOps",
  "Web  3D",
  "5G + 工业",
  "区块链",
  "北斗导航",
  "低空飞行器 (eVTOL)",
  "人形机器人",
];

// === 排除关键词建议选项 ===
const excludedKeywordOptions = [
  "外包",
  "驻场",
  "实习",
  "兼职",
  "劳务派遣",
  "996",
  "纯外包项目",
  "系统集成",
  "传统运维 / IDC",
  "纯硬件生产",
  "低端销售 / 电销",
  "不接受应届生",
  "不接受远程",
  "无技术栈升级",
];

const lookbackOptions = [
  { label: "近 7 天", value: 7 },
  { label: "近 30 天", value: 30 },
  { label: "近 90 天", value: 90 },
];
const frequencyOptions = [
  { label: "实时", value: "realtime" },
  { label: "每日", value: "daily" },
  { label: "每周", value: "weekly" },
];
const levelModeOptions = [
  { label: "按企业职级", value: "enterprise" },
  { label: "按岗位复杂度", value: "complexity" },
  { label: "人工维护", value: "manual" },
];
const resumePriorityOptions = [
  { label: "匹配优先", value: "match" },
  { label: "近期活跃", value: "recent" },
  { label: "反馈优先", value: "feedback" },
];
const standardLevelOptions = ["初级", "中级", "高级", "专家"];
const weightItems = [
  { key: "skill", label: "技能匹配" },
  { key: "experience", label: "工作经验" },
  { key: "project", label: "项目经历" },
  { key: "education", label: "学历证书" },
  { key: "level", label: "岗位级别" },
];
const sectionItems = [
  { key: "profile", label: "企业画像", icon: OfficeBuilding },
  { key: "discovery", label: "发现偏好", icon: Aim },
  { key: "matching", label: "筛选与匹配", icon: Filter },
  { key: "recruitment", label: "招聘默认项", icon: Briefcase },
  { key: "organization", label: "组织职级", icon: Operation },
  { key: "notifications", label: "消息提醒", icon: Bell },
];

const DeptInlineItem = defineComponent({
  name: "DeptInlineItem",
  components: { Delete, Folder, Plus, Star },
  props: {
    data: { type: Object, required: true },
    level: { type: Number, default: 1 },
    path: { type: Array, default: () => [] },
    defaultDept: { type: String, default: "" },
  },
  emits: ["add-child", "remove", "set-default"],
  computed: {
    isDefault() {
      return this.data.label?.trim() === this.defaultDept;
    },
    indent() {
      return Math.min(this.level - 1, 5) * 22;
    },
  },
  template: `
    <div class="dept-item" :class="{ 'dept-item--default': isDefault }">
      <div class="dept-item__row" :style="{ paddingLeft: indent + 'px' }">
        <span class="dept-item__level">L{{ level }}</span>
        <span class="dept-item__icon">
          <el-icon><Folder /></el-icon>
        </span>
        <el-input
          v-model="data.label"
          maxlength="30"
          placeholder="部门名称，如 研发中心"
          class="dept-item__name"
          @blur="data.label = data.label?.trim?.() || ''"
        />
        <el-input
          v-model="data.owner"
          maxlength="20"
          placeholder="负责人（选填）"
          class="dept-item__owner"
          @blur="data.owner = data.owner?.trim?.() || ''"
        />
        <span v-if="isDefault" class="dept-item__badge">
          <el-icon><Star /></el-icon>
          默认
        </span>
        <div class="dept-item__actions">
          <el-button link type="primary" size="small" @click="$emit('add-child', data)">
            <el-icon><Plus /></el-icon>
            子部门
          </el-button>
          <el-button
            v-if="data.label?.trim()"
            link
            type="warning"
            size="small"
            @click="$emit('set-default', data.label.trim())"
          >
            <el-icon><Star /></el-icon>
            设为默认
          </el-button>
          <el-button link type="danger" size="small" @click="$emit('remove', path, data)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
      <template v-if="data.children?.length">
        <DeptInlineItem
          v-for="(child, index) in data.children"
          :key="child.id || path.join('-') + '-' + index"
          :data="child"
          :level="level + 1"
          :path="[...path, index]"
          :default-dept="defaultDept"
          @add-child="(payload) => $emit('add-child', payload)"
          @remove="(...args) => $emit('remove', ...args)"
          @set-default="(label) => $emit('set-default', label)"
        />
      </template>
    </div>
  `,
});

const ensureSettingsShape = (data = {}) => ({
  profile: {
    name: "",
    shortName: "",
    scale: "",
    industry: [],
    foundedYear: "",
    intro: "",
    tags: [],
    ...(data.profile || {}),
  },
  discovery: {
    enabled: true,
    focusIndustries: [],
    businessScenarios: [],
    technologyKeywords: [],
    excludedKeywords: [],
    regions: [],
    lookbackDays: 30,
    minGrowth: 50,
    minConfidence: 75,
    ...(data.discovery || {}),
  },
  matching: {
    minMatchScore: 75,
    resumePriority: "match",
    hardRules: [],
    prioritySkills: [],
    weights: {
      skill: 40,
      experience: 20,
      project: 20,
      education: 10,
      level: 10,
      ...((data.matching && data.matching.weights) || {}),
    },
    ...(data.matching || {}),
  },
  recruitment: {
    defaultDepartment: "",
    defaultLevel: "",
    defaultCity: "",
    defaultHeadcount: 1,
    defaultEducation: "本科",
    defaultSalary: "",
    requireApproval: true,
    ...(data.recruitment || {}),
  },
  notifications: {
    enabled: true,
    frequency: "weekly",
    channels: ["inApp"],
    notifyHighGrowth: true,
    notifyNewMatch: true,
    notifyHighMatchCandidate: true,
    notifyResumeBacklog: true,
    ...(data.notifications || {}),
  },
});

settings.value = ensureSettingsShape();

const walkDepartments = (list, result = []) => {
  (list || []).forEach((item) => {
    if (item.label?.trim()) result.push(item.label.trim());
    if (item.children?.length) walkDepartments(item.children, result);
  });
  return result;
};

const departmentOptions = computed(() =>
  walkDepartments(organization.value.departments || []),
);
const levelOptions = computed(() =>
  (organization.value.levels || [])
    .map((item) => item.level?.trim())
    .filter(Boolean),
);
const getDepartmentChildrenText = (dept) =>
  (dept?.children || [])
    .map((item) => item.label?.trim())
    .filter(Boolean)
    .join("、");

const parseDepartmentChildren = (value) =>
  String(value || "")
    .split(/[、,，/]/)
    .map((item) => item.trim())
    .filter(Boolean);

const updateDepartmentChildren = (dept, value) => {
  const names = parseDepartmentChildren(value);
  dept.children = names.map((label, index) => ({
    id: dept.children?.[index]?.id || `dept-${orgIdSeed++}`,
    label,
    owner: dept.children?.[index]?.owner || "",
    children: dept.children?.[index]?.children || [],
  }));
};

const profileComplete = computed(() =>
  Boolean(
    settings.value?.profile?.name?.trim() &&
    settings.value?.profile?.industry?.length &&
    settings.value?.profile?.intro?.trim(),
  ),
);
const completion = computed(() => {
  if (!settings.value) return 0;
  const checks = [
    settings.value.profile.name?.trim(),
    settings.value.profile.industry?.length,
    settings.value.profile.intro?.trim(),
    !settings.value.discovery.enabled ||
      settings.value.discovery.focusIndustries?.length,
    settings.value.matching.prioritySkills?.length,
    settings.value.recruitment.defaultDepartment ||
      departmentOptions.value.length,
    settings.value.recruitment.defaultLevel || levelOptions.value.length,
    !settings.value.notifications.enabled ||
      settings.value.notifications.channels?.length,
  ];
  return Math.round((checks.filter(Boolean).length / checks.length) * 100);
});
const weightTotal = computed(() =>
  Object.values(settings.value?.matching?.weights || {}).reduce(
    (sum, value) => sum + Number(value || 0),
    0,
  ),
);
const profileSourceSummary = computed(() => {
  const textLength = profileSourceText.value.trim().length;
  if (profileSourceFileName.value && textLength) {
    return `已添加文件：${profileSourceFileName.value}，并补充 ${textLength} 字描述`;
  }
  if (profileSourceFileName.value)
    return `已添加文件：${profileSourceFileName.value}`;
  if (textLength) return `已填写 ${textLength} 字企业描述`;
  if (settings.value?.profile?.intro) return "基于当前企业简介生成";
  return "请上传文件或填写企业描述后生成画像";
});
const profileGraphCenter = computed(() => {
  const profile = settings.value?.profile || {};
  return {
    name: profile.name || "未命名企业",
    shortName: profile.shortName || "企业画像",
  };
});
const profileGraphNodes = computed(() => {
  const profile = settings.value?.profile || {};
  const industries = (profile.industry || []).join(" / ") || "待补充行业";
  const tags = (profile.tags || []).slice(0, 5);
  const tagText = tags.length ? tags.join(" / ") : "待补充能力标签";
  const intro = profile.intro || "待补充企业简介";
  return [
    {
      key: "industry",
      label: "行业方向",
      value: industries,
      tone: "teal",
      x: 18,
      y: 30,
    },
    {
      key: "scale",
      label: "企业规模",
      value: profile.scale || "待补充规模",
      tone: "cyan",
      x: 82,
      y: 30,
    },
    {
      key: "year",
      label: "成立年份",
      value: profile.foundedYear || "待补充年份",
      tone: "amber",
      x: 18,
      y: 72,
    },
    {
      key: "tags",
      label: "技术标签",
      value: tagText,
      tone: "green",
      x: 82,
      y: 72,
    },
    {
      key: "intro",
      label: "业务简介",
      value: intro,
      tone: "slate",
      x: 50,
      y: 88,
    },
  ];
});

const createDept = (label = "", owner = "", children = []) => ({
  id: `dept-${orgIdSeed++}`,
  label,
  owner,
  children,
});

const createDefaultOrganization = () => ({
  departments: [
    createDept("研发中心", "张伟", [
      createDept("后端组", "李强"),
      createDept("前端组", "王芳"),
      createDept("AI 创新组", "陈明"),
    ]),
    createDept("智能制造事业部", "刘洋", [
      createDept("解决方案部", "孙丽"),
      createDept("交付运营部", "赵凯"),
    ]),
    createDept("人力行政中心", "周敏"),
  ],
  levels: [
    {
      level: "P1",
      requirement: "初级，能在指导下完成开发任务，并按规范提交交付结果。",
      standardLevel: "初级",
    },
    {
      level: "P2",
      requirement: "中级，能独立负责子模块开发，具备稳定推进与协作能力。",
      standardLevel: "中级",
    },
    {
      level: "P3",
      requirement: "高级，能负责复杂模块设计，推动跨团队协作和质量改进。",
      standardLevel: "高级",
    },
    {
      level: "P4",
      requirement: "资深，能主导系统架构与关键方案设计，对业务结果负责。",
      standardLevel: "专家",
    },
  ],
});

const ensureOrganizationSeed = (data = {}) => {
  const fallback = createDefaultOrganization();
  return {
    departments:
      Array.isArray(data.departments) && data.departments.length
        ? data.departments
        : fallback.departments,
    levels:
      Array.isArray(data.levels) && data.levels.length
        ? data.levels
        : fallback.levels,
  };
};

const resetOrgIdSeed = () => {
  orgIdSeed =
    walkDepartments(organization.value.departments || []).length +
    (organization.value.levels || []).length +
    1;
};

const setSectionRef = (key, el) => {
  if (el) {
    sectionRefs[key] = el;
  } else {
    delete sectionRefs[key];
  }
};

const getSectionElement = (key) =>
  sectionRefs[key] || document.querySelector(`[data-section="${key}"]`);

const canScroll = (el) => {
  if (!el || el === document.body || el === document.documentElement)
    return false;
  const style = window.getComputedStyle(el);
  return (
    /(auto|scroll|overlay)/.test(style.overflowY) &&
    el.scrollHeight > el.clientHeight
  );
};

const getScrollRoot = () => {
  if (
    scrollRoot &&
    document.contains(scrollRoot) &&
    (canScroll(scrollRoot) ||
      scrollRoot === document.scrollingElement ||
      scrollRoot === document.documentElement)
  ) {
    return scrollRoot;
  }

  let parent = document.querySelector(".management-page")?.parentElement;
  while (parent) {
    if (canScroll(parent)) {
      scrollRoot = parent;
      return scrollRoot;
    }
    parent = parent.parentElement;
  }

  scrollRoot = document.scrollingElement || document.documentElement;
  return scrollRoot;
};

const syncTabInUrl = (key) => {
  const url = new URL(window.location.href);
  if (!key || key === "profile") {
    url.searchParams.delete("tab");
  } else {
    url.searchParams.set("tab", key);
  }
  window.history.replaceState(window.history.state, "", url.toString());
};

const scrollSectionIntoView = async (key, smooth = true) => {
  await nextTick();
  const target = getSectionElement(key);
  if (!target) return;

  activeSection.value = key;
  isProgrammaticScroll = true;

  if (key === "profile") {
    const root = getScrollRoot();
    if (
      root === document.documentElement ||
      root === document.body ||
      root === document.scrollingElement
    ) {
      window.scrollTo({ top: 0, behavior: smooth ? "smooth" : "auto" });
    } else {
      root.scrollTo({ top: 0, behavior: smooth ? "smooth" : "auto" });
    }
  } else {
    target.scrollIntoView({
      behavior: smooth ? "smooth" : "auto",
      block: "start",
      inline: "nearest",
    });
  }

  window.setTimeout(
    () => {
      isProgrammaticScroll = false;
    },
    smooth ? 450 : 0,
  );
};

const syncScrollWithRoute = async (smooth = false) => {
  const key = sectionItems.some((item) => item.key === route.query.tab)
    ? route.query.tab
    : "profile";
  await scrollSectionIntoView(key, smooth);
};

const handleNavClick = async (key) => {
  syncTabInUrl(key);
  await scrollSectionIntoView(key, true);
};

const initObserver = () => {
  if (observer) observer.disconnect();
  const root = getScrollRoot();
  observer = new IntersectionObserver(
    (entries) => {
      if (isProgrammaticScroll) return;
      const visible = entries
        .filter((entry) => entry.isIntersecting)
        .sort(
          (a, b) =>
            Math.abs(a.boundingClientRect.top) -
            Math.abs(b.boundingClientRect.top),
        )[0];
      if (visible?.target?.dataset?.section) {
        activeSection.value = visible.target.dataset.section;
      }
    },
    {
      root:
        root === document.documentElement || root === document.body
          ? null
          : root,
      rootMargin: "-96px 0px -55% 0px",
      threshold: [0.1, 0.35, 0.6],
    },
  );
  sectionItems.forEach((item) => {
    const el = getSectionElement(item.key);
    if (el) observer.observe(el);
  });
};

const limitProfileIndustries = (value) => {
  if (value.length <= 3) return;
  settings.value.profile.industry = value.slice(0, 3);
  ElMessage.info("所属行业最多选择 3 个");
};

const readTextFile = (file) =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = reject;
    reader.readAsText(file, "utf-8");
  });

const handleProfileFileChange = async (uploadFile, uploadFiles) => {
  profileUploadList.value = uploadFiles.slice(-1);
  profileSourceFileName.value = uploadFile.name || "";
  const rawFile = uploadFile.raw;
  const canReadText =
    rawFile &&
    (rawFile.type?.startsWith("text/") || /\.(txt|md)$/i.test(rawFile.name));

  if (!canReadText) {
    ElMessage.success("资料文件已添加，可搭配文字描述生成画像");
    return;
  }

  try {
    const content = (await readTextFile(rawFile)).trim();
    if (content) {
      profileSourceText.value = content.slice(0, 2000);
      ElMessage.success("已读取文件内容，可继续补充后生成画像");
    }
  } catch (error) {
    ElMessage.warning("文件内容读取失败，可手动粘贴描述后生成");
  }
};

const handleProfileFileRemove = () => {
  profileUploadList.value = [];
  profileSourceFileName.value = "";
};

const handleProfileFileExceed = (files) => {
  ElMessage.info("一次只保留一个企业资料文件，已替换为最新文件");
  profileUploadList.value = [];
  const [file] = files;
  if (file)
    handleProfileFileChange({ name: file.name, raw: file }, [
      { name: file.name, raw: file },
    ]);
};

const pickProfileIndustries = (source) => {
  const text = source.toLowerCase();
  const candidates = [
    {
      keywords: ["人工智能", "ai", "大模型", "智能体", "算法"],
      industry: "人工智能",
    },
    {
      keywords: ["数据", "大数据", "数据治理", "数据平台"],
      industry: "大数据",
    },
    { keywords: ["物联网", "iot", "设备", "传感器"], industry: "物联网" },
    { keywords: ["制造", "工业", "产线", "装备"], industry: "智能制造" },
    { keywords: ["软件", "互联网", "saas", "平台"], industry: "软件与互联网" },
    { keywords: ["金融", "风控", "支付"], industry: "金融科技" },
    { keywords: ["医疗", "健康", "医院"], industry: "医疗科技" },
  ];
  const detected = candidates
    .filter((item) =>
      item.keywords.some((keyword) => text.includes(keyword.toLowerCase())),
    )
    .map((item) => item.industry)
    .filter((item) => industryOptions.value.includes(item));
  const fallback = settings.value.profile.industry || [];
  return [...new Set([...detected, ...fallback])].slice(0, 3);
};

const pickProfileTags = (source) => {
  const tagPool = [
    "工业4.0",
    "边缘计算",
    "数字孪生",
    "大模型",
    "RAG",
    "知识图谱",
    "智能制造",
    "数据治理",
    "物联网平台",
    "SaaS",
    "云原生",
    "预测性维护",
    "智能客服",
    "生产运营优化",
  ];
  const lowerSource = source.toLowerCase();
  const detected = tagPool.filter((tag) =>
    lowerSource.includes(tag.toLowerCase()),
  );
  return [
    ...new Set([...detected, ...(settings.value.profile.tags || [])]),
  ].slice(0, 8);
};

const pickProfileScale = (source) => {
  const matched = source.match(/(\d+)\s*[-至到]\s*(\d+)\s*人|(\d+)\s*人/);
  const maxPeople = matched
    ? Number(matched[2] || matched[3] || matched[1])
    : 0;
  if (!maxPeople) return settings.value.profile.scale || "";
  if (maxPeople < 50) return "50人以下";
  if (maxPeople <= 100) return "50-100人";
  if (maxPeople <= 500) return "100-500人";
  if (maxPeople <= 1000) return "500-1000人";
  if (maxPeople <= 5000) return "1000-5000人";
  return "5000人以上";
};

const generateEnterpriseProfile = async () => {
  const source = [profileSourceText.value.trim(), profileSourceFileName.value]
    .filter(Boolean)
    .join("\n");
  if (!source) {
    ElMessage.warning("请先上传企业资料或填写企业描述");
    return;
  }

  profileGenerating.value = true;
  try {
    await new Promise((resolve) => setTimeout(resolve, 500));
    const profile = settings.value.profile;
    const firstLine = profileSourceText.value
      .split(/\r?\n/)
      .map((line) => line.trim())
      .find(Boolean);
    const companyName =
      source.match(
        /([\u4e00-\u9fa5A-Za-z0-9（）()·-]{2,30}(公司|科技|集团|平台|中心))/,
      )?.[1] || profile.name;

    profile.name = companyName || profile.name;
    profile.shortName =
      profile.shortName ||
      (companyName || "")
        .replace(/有限公司|股份有限公司|科技|集团/g, "")
        .slice(0, 12);
    profile.scale = pickProfileScale(source);
    profile.industry = pickProfileIndustries(source);
    profile.intro = (
      firstLine ||
      profileSourceText.value.trim() ||
      profile.intro
    ).slice(0, 180);
    profile.tags = pickProfileTags(source);
    profileEditorMode.value = "generated";
    ElMessage.success("企业画像已生成，可继续微调");
  } finally {
    profileGenerating.value = false;
  }
};

const editProfileSource = () => {
  if (!profileSourceText.value.trim()) {
    profileSourceText.value = settings.value.profile.intro || "";
  }
  profileEditorMode.value = "source";
};

const replaceProfileSourceFile = () => {
  profileUploadList.value = [];
  profileSourceFileName.value = "";
  profileEditorMode.value = "source";
};

const resetDepartmentDraft = () => {
  departmentDraft.value = {
    label: "",
    owner: "",
    childrenText: "",
    setAsDefault: false,
  };
};

const resetLevelDraft = () => {
  levelDraft.value = {
    level: "",
    requirement: "",
    standardLevel: "",
    setAsDefault: false,
  };
};

const addOrgRootDept = () => {
  organizationView.value = "departments";
  resetDepartmentDraft();
  departmentDialogVisible.value = true;
};

const addOrgChildDept = (parent) => {
  if (!parent.children) parent.children = [];
  parent.children.push(createDept());
};

const removeOrgDept = async (path, data) => {
  const name = data.label?.trim() || "未命名部门";
  const confirmed = await ElMessageBox.confirm(
    `确认删除部门“${name}”吗？`,
    "删除确认",
    {
      type: "warning",
      confirmButtonText: "删除",
      cancelButtonText: "取消",
    },
  )
    .then(() => true)
    .catch(() => false);

  if (!confirmed) return;

  const parentPath = path.slice(0, -1);
  let current = organization.value.departments;
  for (const index of parentPath) current = current[index].children;
  current.splice(path[path.length - 1], 1);
};

const addOrgLevel = () => {
  organizationView.value = "levels";
  resetLevelDraft();
  levelDialogVisible.value = true;
};

const removeOrgLevel = (index) => {
  organization.value.levels.splice(index, 1);
};

const setDefaultDepartment = (label) => {
  settings.value.recruitment.defaultDepartment = label;
};

const submitDepartmentDialog = () => {
  const label = departmentDraft.value.label?.trim();
  if (!label) {
    ElMessage.warning("请先填写部门名称");
    return;
  }

  if (!organization.value.departments) organization.value.departments = [];
  organization.value.departments.push(
    createDept(
      label,
      departmentDraft.value.owner?.trim?.() || "",
      parseDepartmentChildren(departmentDraft.value.childrenText).map((name) =>
        createDept(name),
      ),
    ),
  );

  if (
    departmentDraft.value.setAsDefault ||
    !settings.value.recruitment.defaultDepartment
  ) {
    settings.value.recruitment.defaultDepartment = label;
  }

  departmentDialogVisible.value = false;
  resetDepartmentDraft();
};

const submitLevelDialog = () => {
  const level = levelDraft.value.level?.trim();
  const requirement = levelDraft.value.requirement?.trim();
  const standardLevel = levelDraft.value.standardLevel?.trim?.() || "";

  if (!level || !requirement || !standardLevel) {
    ElMessage.warning("请先补齐职级编码、职责要求和标准等级");
    return;
  }

  if (!organization.value.levels) organization.value.levels = [];
  organization.value.levels.push({
    level,
    requirement,
    standardLevel,
  });

  if (
    levelDraft.value.setAsDefault ||
    !settings.value.recruitment.defaultLevel
  ) {
    settings.value.recruitment.defaultLevel = level;
  }

  levelDialogVisible.value = false;
  resetLevelDraft();
};

const isOrgLevelComplete = (row) =>
  Boolean(
    row.level?.trim() && row.requirement?.trim() && row.standardLevel?.trim(),
  );

const saveOrganizationInline = async () => {
  const emptyDepartments = [];
  const visit = (list) => {
    (list || []).forEach((item) => {
      if (!item.label?.trim()) emptyDepartments.push(item);
      if (item.children?.length) visit(item.children);
    });
  };
  visit(organization.value.departments || []);

  if (emptyDepartments.length) {
    ElMessage.warning("请补齐所有部门名称后再保存");
    return;
  }

  if (
    (organization.value.levels || []).some((item) => !isOrgLevelComplete(item))
  ) {
    ElMessage.warning("请补齐所有职级信息后再保存");
    return;
  }

  organizationSaving.value = true;
  try {
    await saveOrganization(organization.value);
    lastSavedAt.value = new Date().toLocaleTimeString("zh-CN", {
      hour: "2-digit",
      minute: "2-digit",
    });
    ElMessage.success("组织体系已保存");
  } finally {
    organizationSaving.value = false;
  }
};

const requireSection = async (key, message) => {
  syncTabInUrl(key);
  await scrollSectionIntoView(key, true);
  ElMessage.warning(message);
};

const loadData = async () => {
  loading.value = true;
  try {
    const [managementData, industries, organizationData] = await Promise.all([
      getManagementSettings(),
      getIndustryOptions(),
      getOrganization(),
    ]);

    settings.value = ensureSettingsShape(managementData);
    organization.value = ensureOrganizationSeed({
      departments: organizationData?.departments || [],
      levels: organizationData?.levels || [],
    });
    organizationView.value =
      organization.value.departments?.length ||
      !organization.value.levels?.length
        ? "departments"
        : "levels";
    industryOptions.value =
      industries && industries.length ? industries : defaultIndustryOptions;
    resetOrgIdSeed();
    if (!settings.value.recruitment.defaultDepartment) {
      settings.value.recruitment.defaultDepartment =
        walkDepartments(organization.value.departments)[0] || "";
    }
    if (!settings.value.recruitment.defaultLevel) {
      settings.value.recruitment.defaultLevel =
        organization.value.levels?.[0]?.level || "";
    }
    profileSourceText.value =
      settings.value.profile.intro || profileSourceText.value;
    profileEditorMode.value = profileComplete.value ? "generated" : "source";
  } catch (error) {
    console.error("Failed to load enterprise settings", error);
    settings.value = ensureSettingsShape(settings.value || {});
    organization.value = ensureOrganizationSeed({
      departments: organization.value?.departments || [],
      levels: organization.value?.levels || [],
    });
    organizationView.value =
      organization.value.departments?.length ||
      !organization.value.levels?.length
        ? "departments"
        : "levels";
    industryOptions.value =
      industryOptions.value && industryOptions.value.length
        ? industryOptions.value
        : defaultIndustryOptions;
    if (!settings.value.recruitment.defaultDepartment) {
      settings.value.recruitment.defaultDepartment =
        walkDepartments(organization.value.departments)[0] || "";
    }
    if (!settings.value.recruitment.defaultLevel) {
      settings.value.recruitment.defaultLevel =
        organization.value.levels?.[0]?.level || "";
    }
    ElMessage.error("企业设置加载失败，已使用默认配置");
  } finally {
    loading.value = false;
    await nextTick();
    scrollRoot = null;
    initObserver();
    await syncScrollWithRoute(false);
  }
};

const saveSettings = async () => {
  if (!settings.value.profile.name?.trim()) {
    await requireSection("profile", "请填写企业名称");
    return;
  }

  if (!settings.value.profile.industry?.length) {
    await requireSection("profile", "请至少选择一个所属行业");
    return;
  }

  if (
    settings.value.discovery.enabled &&
    !settings.value.discovery.focusIndustries?.length
  ) {
    await requireSection("discovery", "请至少选择一个关注行业");
    return;
  }

  if (
    settings.value.notifications.enabled &&
    !settings.value.notifications.channels?.length
  ) {
    await requireSection("notifications", "请至少选择一种提醒方式");
    return;
  }

  saving.value = true;
  try {
    await saveManagementSettings(settings.value);
    lastSavedAt.value = new Date().toLocaleTimeString("zh-CN", {
      hour: "2-digit",
      minute: "2-digit",
    });
    ElMessage.success("企业管理设置已保存并生效");
  } finally {
    saving.value = false;
  }
};

onMounted(loadData);

onActivated(() => {
  if (loading.value) return;
  nextTick(async () => {
    scrollRoot = null;
    initObserver();
    await syncScrollWithRoute(false);
  });
});

watch(
  () => route.query.tab,
  async () => {
    if (loading.value) return;
    await syncScrollWithRoute(false);
  },
);

onBeforeUnmount(() => {
  if (observer) observer.disconnect();
});
</script>

<style scoped lang="scss">
:root {
  /* === 设计令牌 - 大气升级版 === */
  --mgmt-primary: #0891b2;
  --mgmt-primary-2: #38bdf8;
  --mgmt-primary-3: #0ea5e9;
  --mgmt-primary-4: #f59e0b;
  --mgmt-primary-5: #10b981;
  --mgmt-primary-6: #5eead4;
  --mgmt-bg: #f2fbfb;
  --mgmt-bg-2: #e0f7ff;
  --mgmt-bg-3: #e8fff4;
  --mgmt-card: #ffffff;
  --mgmt-border: #e5edf5;
  --mgmt-border-strong: #d1e4e8;
  --mgmt-text: #164957;
  --mgmt-text-2: #0f2740;
  --mgmt-text-3: #5b7080;
  --mgmt-text-4: #8fa3b0;
  --mgmt-shadow-sm:
    0 2px 8px rgba(14, 130, 151, 0.06), 0 1px 3px rgba(15, 23, 42, 0.04);
  --mgmt-shadow-md:
    0 16px 40px rgba(14, 130, 151, 0.1), 0 4px 12px rgba(14, 130, 151, 0.05);
  --mgmt-shadow-lg:
    0 24px 60px rgba(14, 130, 151, 0.14), 0 8px 20px rgba(14, 130, 151, 0.08);
  --mgmt-shadow-xl:
    0 32px 80px rgba(14, 130, 151, 0.18), 0 12px 28px rgba(14, 130, 151, 0.1);
  --mgmt-radius-sm: 10px;
  --mgmt-radius-md: 14px;
  --mgmt-radius-lg: 18px;
  --mgmt-radius-xl: 22px;
}

.management-page {
  padding-bottom: 28px;
  background:
    radial-gradient(
      circle at 12% 8%,
      rgba(125, 211, 252, 0.32),
      transparent 28%
    ),
    radial-gradient(
      circle at 88% 14%,
      rgba(110, 231, 183, 0.28),
      transparent 30%
    ),
    linear-gradient(135deg, #eef9ff 0%, #f1fffa 48%, #f7fbff 100%);
  min-height: 100vh;
}

.header-tag {
  font-weight: 700;
  background: rgba(255, 255, 255, 0.95) !important;
  color: var(--mgmt-primary-5) !important;
  border: 1px solid rgba(15, 118, 110, 0.15) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.overview-card {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1fr) repeat(4, minmax(120px, 1fr));
  gap: 22px;
  padding: 40px 40px 34px;
  border-radius: var(--mgmt-radius-xl);
  background: linear-gradient(135deg, #ffffff 0%, #ffffff 55%, #f0fdfa 100%);
  border: 1px solid var(--mgmt-border-strong);
  box-shadow: var(--mgmt-shadow-lg);
  margin-top: 6px;
}

.overview-card::before {
  content: "";
  position: absolute;
  top: -100px;
  right: -80px;
  width: 380px;
  height: 380px;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.35;
  background: radial-gradient(circle, #14b8a6 0%, transparent 70%);
  pointer-events: none;
}

.overview-card::after {
  content: "";
  position: absolute;
  bottom: -120px;
  left: 8%;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  filter: blur(90px);
  opacity: 0.32;
  background: radial-gradient(circle, #06b6d4 0%, transparent 70%);
  pointer-events: none;
}

.overview-card > * {
  position: relative;
  z-index: 1;
}

.overview-card__copy {
  position: relative;
  z-index: 1;
  padding-right: 10px;
}

.overview-card__copy h2 {
  margin: 12px 0 14px;
  font-size: 30px;
  font-weight: 800;
  line-height: 1.25;
  letter-spacing: -0.02em;
  color: var(--mgmt-text);
}

.overview-card__copy p {
  margin: 0;
  color: var(--mgmt-text-3);
  font-size: 14px;
  line-height: 1.9;
  max-width: 600px;
  font-weight: 500;
}

.overview-card__eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 7px 16px;
  border-radius: 999px;
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.1) 0%,
    rgba(34, 184, 199, 0.08) 100%
  );
  border: 1px solid rgba(14, 130, 151, 0.22);
  color: var(--mgmt-primary);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.06em;
}

.overview-card__eyebrow::before {
  content: "";
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  );
  box-shadow: 0 0 0 4px rgba(14, 130, 151, 0.12);
  animation: pulse-dot 2.4s ease-in-out infinite;
}

@keyframes pulse-dot {
  0%,
  100% {
    box-shadow: 0 0 0 4px rgba(14, 130, 151, 0.12);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(14, 130, 151, 0.2);
  }
}

.overview-card__stats {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  width: 100%;
}

.overview-stat {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-height: 118px;
  padding: 22px 22px 20px;
  border-radius: var(--mgmt-radius-lg);
  background: linear-gradient(180deg, #ffffff 0%, #fafdff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-md);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.overview-stat:hover {
  transform: translateY(-5px) scale(1.01);
  box-shadow: var(--mgmt-shadow-xl);
  border-color: rgba(14, 130, 151, 0.2);
}

.overview-stat::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(
    180deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-2) 100%
  );
  opacity: 0.85;
  transition: opacity 0.2s ease;
}

.overview-stat:nth-child(1)::before {
  background: linear-gradient(180deg, var(--mgmt-primary) 0%, #0a6777 100%);
}
.overview-stat:nth-child(2)::before {
  background: linear-gradient(
    180deg,
    var(--mgmt-primary-6) 0%,
    var(--mgmt-primary-3) 100%
  );
}
.overview-stat:nth-child(3)::before {
  background: linear-gradient(180deg, var(--mgmt-primary-5) 0%, #0b5c55 100%);
}
.overview-stat:nth-child(4)::before {
  background: linear-gradient(180deg, var(--mgmt-primary-4) 0%, #d97706 100%);
}

.overview-stat strong {
  display: block;
  font-size: 34px;
  font-weight: 800;
  line-height: 1.1;
  letter-spacing: -0.03em;
  color: var(--mgmt-text);
  position: relative;
  z-index: 2;
}

.overview-stat:nth-child(1) strong {
  color: var(--mgmt-primary);
}
.overview-stat:nth-child(2) strong {
  color: var(--mgmt-primary-6);
}
.overview-stat:nth-child(3) strong {
  color: var(--mgmt-primary-5);
}
.overview-stat:nth-child(4) strong {
  color: var(--mgmt-primary-4);
}

.overview-stat span {
  margin-top: 10px;
  font-size: 13px;
  font-weight: 600;
  color: var(--mgmt-text-3);
}

.overview-stat::after {
  content: "";
  position: absolute;
  right: -16px;
  top: 50%;
  transform: translateY(-50%);
  width: 64px;
  height: 64px;
  border-radius: 50%;
  opacity: 0.07;
  pointer-events: none;
}

.overview-stat:nth-child(1)::after {
  background: var(--mgmt-primary);
  border: 4px solid var(--mgmt-primary);
}
.overview-stat:nth-child(2)::after {
  background: transparent;
  border: 4px solid var(--mgmt-primary-6);
  border-top-color: transparent;
  animation: mgmt-spin 10s linear infinite;
  border-radius: 50%;
}
.overview-stat:nth-child(3)::after {
  width: 72px;
  height: 36px;
  border: 5px solid var(--mgmt-primary-3);
  border-right: 0;
  background: transparent;
  border-radius: 0;
  border-top-left-radius: 72px;
  border-bottom-left-radius: 72px;
}
.overview-stat:nth-child(4)::after {
  background: var(--mgmt-primary-4);
}

@keyframes mgmt-spin {
  to {
    transform: translateY(-50%) rotate(360deg);
  }
}

.settings-shell {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 28px;
  align-items: start;
  margin-top: 28px;
}

.settings-nav {
  position: sticky;
  top: 96px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 20px 16px;
  border-radius: 22px !important;
  background: linear-gradient(180deg, #ffffff 0%, #f8fcff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-lg);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.settings-nav__title {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 18px;
  margin-bottom: 6px;
  border-bottom: 1px dashed var(--mgmt-border-strong);
  font-size: 12px;
  font-weight: 800;
  color: var(--mgmt-text-4);
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.settings-nav__title::before {
  content: "";
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: linear-gradient(135deg, #7dd3fc 0%, #6ee7b7 100%);
  box-shadow: 0 0 0 4px rgba(125, 211, 252, 0.12);
}

.settings-nav__item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  min-height: 50px;
  padding: 0 16px;
  border: 0;
  border-radius: 14px !important;
  background: transparent;
  color: var(--mgmt-text-2);
  font-size: 13.5px;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

.settings-nav__item:hover {
  background: linear-gradient(
    135deg,
    rgba(125, 211, 252, 0.06) 0%,
    rgba(110, 231, 183, 0.04) 100%
  );
  color: #7dd3fc;
  transform: translateX(2px);
}

.settings-nav__item.active {
  background: linear-gradient(
    135deg,
    rgba(125, 211, 252, 0.12) 0%,
    rgba(110, 231, 183, 0.1) 100%
  );
  color: #7dd3fc;
  box-shadow:
    inset 0 0 0 1px rgba(125, 211, 252, 0.22),
    0 4px 14px rgba(125, 211, 252, 0.08);
}

.settings-nav__item.active::before {
  content: "";
  position: absolute;
  left: -16px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 28px;
  border-radius: 0 4px 4px 0;
  background: linear-gradient(180deg, #7dd3fc 0%, #6ee7b7 100%);
  box-shadow: 4px 0 12px rgba(125, 211, 252, 0.2);
}

.settings-nav__item .el-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.settings-nav__item:nth-child(2) .el-icon {
  color: #3b82f6;
}
.settings-nav__item:nth-child(3) .el-icon {
  color: #06b6d4;
}
.settings-nav__item:nth-child(4) .el-icon {
  color: #8b5cf6;
}
.settings-nav__item:nth-child(5) .el-icon {
  color: #10b981;
}
.settings-nav__item:nth-child(6) .el-icon {
  color: #f59e0b;
}
.settings-nav__item:nth-child(7) .el-icon {
  color: #ef4444;
}

.settings-content {
  display: flex;
  flex-direction: column;
  gap: 28px;
  min-width: 0;
}

.ent-card {
  position: relative;
  border-radius: 22px !important;
  background: linear-gradient(180deg, #ffffff 0%, #fdfefe 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-md);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.ent-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(
    90deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-2) 50%,
    var(--mgmt-primary-5) 100%
  );
  opacity: 0;
  transition: opacity 0.3s ease;
}

.ent-card:hover {
  box-shadow: var(--mgmt-shadow-lg);
  transform: translateY(-2px);
  border-color: rgba(14, 130, 151, 0.18);
}

.ent-card:hover::before {
  opacity: 1;
}

.settings-section {
  padding: 34px 36px;
  scroll-margin-top: 96px;
}

.settings-section__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 28px;
  padding-bottom: 24px;
  border-bottom: 1px dashed var(--mgmt-border-strong);
}

.section-title {
  display: flex;
  align-items: flex-start;
  gap: 18px;
  min-width: 0;
  flex: 1;
}

.section-title__badge {
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  width: 50px !important;
  height: 50px !important;
  border-radius: 14px !important;
  background: linear-gradient(135deg, #0e8297 0%, #06b6d4 100%) !important;
  color: #ffffff !important;
  font-size: 15px !important;
  font-weight: 800 !important;
  flex-shrink: 0 !important;
  box-shadow: 0 14px 30px rgba(14, 130, 151, 0.35) !important;
  position: relative !important;
  z-index: 1 !important;
}

[data-section="profile"] .section-title__badge {
  color: #3b82f6;
}
[data-section="discovery"] .section-title__badge {
  color: #06b6d4;
}
[data-section="matching"] .section-title__badge {
  color: #8b5cf6;
}
[data-section="organization"] .section-title__badge {
  color: #f59e0b;
}
[data-section="recruitment"] .section-title__badge {
  color: #10b981;
}
[data-section="notifications"] .section-title__badge {
  color: #ef4444;
}

.section-title h3 {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--mgmt-text);
}

.section-title p {
  margin: 0;
  color: var(--mgmt-text-3);
  font-size: 13.5px;
  line-height: 1.8;
  font-weight: 500;
}

.section-state {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-height: 40px;
  padding: 0 18px;
  border-radius: 999px;
  background: linear-gradient(135deg, #fff7ed 0%, #fffbeb 100%);
  border: 1px solid rgba(245, 158, 11, 0.22);
  color: #d97706;
  font-size: 12.5px;
  font-weight: 700;
  white-space: nowrap;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.08);
}

.section-state.complete {
  background: linear-gradient(135deg, #ecfdf5 0%, #f0fdfa 100%);
  border-color: rgba(15, 118, 110, 0.22);
  color: var(--mgmt-primary-5);
  box-shadow: 0 4px 12px rgba(15, 118, 110, 0.1);
}

.switch-inline {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  min-height: 48px;
  padding: 0 22px;
  border: 1px solid var(--mgmt-border-strong);
  border-radius: 999px;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--mgmt-shadow-sm);
}

.switch-inline:hover {
  border-color: rgba(14, 130, 151, 0.3);
  transform: translateY(-1px);
  box-shadow: var(--mgmt-shadow-md);
}

.switch-inline span {
  color: var(--mgmt-text-2);
  font-size: 13.5px;
  font-weight: 700;
}

.settings-form {
  margin-top: 22px;
  padding: 28px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-sm);
  position: relative;
  overflow: hidden;
}

.settings-form::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(
    90deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-2) 50%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0.7;
}

.settings-form::after {
  content: "";
  position: absolute;
  right: -60px;
  top: 50%;
  transform: translateY(-50%);
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary-2) 0%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0.04;
  pointer-events: none;
}

.profile-generator {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 22px;
}

.profile-generator__intro,
.profile-generated-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px;
  border-radius: 14px;
  background: linear-gradient(
    135deg,
    rgba(240, 249, 255, 0.92),
    rgba(236, 253, 245, 0.92)
  );
  border: 1px solid rgba(125, 211, 252, 0.12);
  box-shadow: 0 10px 24px rgba(20, 73, 87, 0.06);
}

.profile-generator__eyebrow {
  display: inline-flex;
  margin-bottom: 8px;
  color: #0e8297;
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.08em;
}

.profile-generator__intro h4,
.profile-generated-bar strong {
  display: block;
  margin: 0 0 8px;
  color: #164957;
  font-size: 20px;
  font-weight: 900;
}

.profile-generator__intro p,
.profile-generated-bar p,
.profile-source-card__head span,
.profile-generator__actions > span {
  margin: 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.profile-source-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(320px, 0.9fr);
  gap: 18px;
}

.profile-source-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 280px;
  padding: 20px;
  border-radius: 14px;
  background: #ffffff;
  border: 1px solid #e5edf5;
  box-shadow: 0 8px 24px rgba(20, 73, 87, 0.08);
}

.profile-source-card__head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.profile-source-card__head .el-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ecfeff, #d9f7fb);
  color: #0e8297;
  font-size: 20px;
  box-shadow: 0 10px 22px rgba(14, 130, 151, 0.12);
}

.profile-source-card__head strong {
  display: block;
  margin-bottom: 3px;
  color: #132238;
  font-size: 16px;
  font-weight: 800;
}

.profile-source-card--text :deep(.el-textarea),
.profile-source-card--text :deep(.el-textarea__inner) {
  flex: 1;
}

.profile-source-card--text :deep(.el-textarea__inner) {
  min-height: 190px !important;
  font-size: 15px;
  line-height: 1.8;
}

.profile-upload {
  flex: 1;
}

.profile-upload :deep(.el-upload),
.profile-upload :deep(.el-upload-dragger) {
  width: 100%;
  height: 100%;
}

.profile-upload :deep(.el-upload-dragger) {
  display: flex;
  min-height: 190px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  border: 1px dashed rgba(14, 130, 151, 0.35);
  background: linear-gradient(135deg, #f0fdff, #ffffff);
  transition:
    transform 0.25s ease,
    border-color 0.25s ease,
    box-shadow 0.25s ease;
}

.profile-upload :deep(.el-upload-dragger:hover) {
  transform: translateY(-2px);
  border-color: #0e8297;
  box-shadow: 0 14px 30px rgba(14, 130, 151, 0.12);
}

.profile-upload__icon {
  color: #0e8297;
  font-size: 42px;
}

.profile-upload__title {
  margin-top: 12px;
  color: #132238;
  font-size: 16px;
  font-weight: 800;
}

.profile-upload__tip {
  margin-top: 8px;
  color: #64748b;
  font-size: 12px;
}

.profile-generator__actions,
.profile-generated-bar__actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
}

.profile-generator__actions {
  padding: 2px 4px 0;
}

.profile-generate-button.el-button,
:deep(.profile-generate-button.el-button) {
  min-width: 180px !important;
  min-height: 48px !important;
  border: none !important;
  color: #ffffff !important;
  background: linear-gradient(135deg, #0e8297, #22b8c7) !important;
  box-shadow: 0 14px 30px rgba(14, 130, 151, 0.28) !important;
}

.profile-generate-button :deep(.el-icon),
.profile-generate-button :deep(span) {
  color: #ffffff !important;
}

.profile-generate-button.el-button:hover,
:deep(.profile-generate-button.el-button:hover) {
  transform: translateY(-2px) !important;
  box-shadow: 0 18px 38px rgba(14, 130, 151, 0.36) !important;
}

.profile-graph-panel {
  margin-top: 22px;
  padding: 22px;
  border-radius: 18px;
  background:
    linear-gradient(
      135deg,
      rgba(236, 254, 255, 0.9),
      rgba(255, 255, 255, 0.96)
    ),
    #ffffff;
  border: 1px solid rgba(14, 130, 151, 0.14);
  box-shadow: 0 14px 34px rgba(20, 73, 87, 0.1);
}

.profile-graph-panel__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 18px;
  margin-bottom: 18px;
}

.profile-graph-panel__head h4 {
  margin: 0 0 6px;
  color: #164957;
  font-size: 22px;
  font-weight: 900;
}

.profile-graph-panel__head p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
}

.profile-graph {
  position: relative;
  min-height: 520px;
  overflow: hidden;
  border-radius: 18px;
  background:
    linear-gradient(
      135deg,
      rgba(240, 253, 255, 0.88),
      rgba(255, 255, 255, 0.96)
    ),
    radial-gradient(
      circle at 50% 50%,
      rgba(34, 184, 199, 0.14),
      transparent 42%
    );
  border: 1px solid rgba(14, 130, 151, 0.12);
}

.profile-graph__lines {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.profile-graph__lines line {
  stroke: rgba(14, 130, 151, 0.28);
  stroke-width: 0.26;
  stroke-dasharray: 2.2 1.2;
}

.profile-graph__center {
  position: absolute;
  transform: translate(-50%, -50%);
  box-shadow:
    0 16px 34px rgba(20, 73, 87, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.82);
  left: 50%;
  top: 50%;
  display: flex;
  width: 220px;
  min-height: 150px;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 22px;
  border-radius: 26px;
  color: #ffffff;
  text-align: center;
  background: linear-gradient(135deg, #0e8297, #22b8c7);
}

.profile-graph__center span,
.profile-graph__center em {
  font-size: 13px;
  font-style: normal;
  opacity: 0.9;
}

.profile-graph__center strong {
  max-width: 180px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
  line-height: 1.25;
  word-break: break-word;
}

.profile-graph-node {
  position: absolute;
  transform: translate(-50%, -50%);
  box-shadow:
    0 16px 34px rgba(20, 73, 87, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.82);
  display: flex;
  width: 230px;
  min-height: 92px;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
  padding: 16px 18px;
  border-radius: 18px;
  background: linear-gradient(
    135deg,
    rgba(240, 249, 255, 0.9),
    rgba(236, 253, 245, 0.9)
  );
  border: 1px solid rgba(255, 255, 255, 0.78);
  backdrop-filter: blur(14px);
}

.profile-graph-node span {
  color: #94a3b8;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.profile-graph-node strong {
  display: -webkit-box;
  overflow: hidden;
  color: #7dd3fc;
  font-size: 12px;
  font-weight: 900;
  line-height: 1.45;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.profile-graph-node--teal {
  background: linear-gradient(
    135deg,
    rgba(240, 249, 255, 0.94),
    rgba(209, 250, 229, 0.9)
  );
}

.profile-graph-node--cyan {
  background: linear-gradient(
    135deg,
    rgba(236, 254, 255, 0.94),
    rgba(209, 250, 229, 0.9)
  );
}

.profile-graph-node--green {
  background: linear-gradient(
    135deg,
    rgba(236, 253, 245, 0.94),
    rgba(209, 250, 229, 0.9)
  );
}

.profile-graph-node--amber {
  background: linear-gradient(
    135deg,
    rgba(255, 251, 235, 0.94),
    rgba(236, 253, 245, 0.9)
  );
}

.profile-graph-node--slate {
  width: 360px;
  min-height: 104px;
  background: linear-gradient(
    135deg,
    rgba(248, 250, 252, 0.94),
    rgba(236, 253, 245, 0.88)
  );
}

.action-save-button.el-button,
:deep(.action-save-button.el-button) {
  min-width: 168px !important;
  color: #ffffff !important;
  background: linear-gradient(135deg, #0e8297, #22b8c7) !important;
  border: none !important;
  box-shadow: 0 14px 30px rgba(14, 130, 151, 0.28) !important;
}

.action-save-button :deep(.el-icon),
.action-save-button :deep(span) {
  color: #ffffff !important;
}

.settings-form.disabled,
.notification-box.disabled {
  opacity: 0.5;
  pointer-events: none;
}

.form-grid {
  display: grid;
  gap: 0 22px;
}

.form-grid--two {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.form-grid--three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-form-item__label) {
  font-weight: 700 !important;
  color: var(--mgmt-text-2) !important;
  padding-bottom: 8px !important;
  font-size: 13.5px !important;
}

.rule-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-top: 10px;
}

.rule-card {
  position: relative;
  padding: 22px;
  border-radius: 18px !important;
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--mgmt-shadow-sm);
}

.rule-card:hover {
  border-color: rgba(14, 130, 151, 0.25);
  box-shadow: var(--mgmt-shadow-lg);
  transform: translateY(-4px);
}

.rule-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(
    90deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-2) 50%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0.8;
}

.rule-card::after {
  content: "";
  position: absolute;
  right: -24px;
  top: 50%;
  transform: translateY(-50%);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0.05;
  pointer-events: none;
}

.rule-card__head {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 16px;
  color: var(--mgmt-text-2);
  font-size: 13.5px;
  font-weight: 700;
}

.rule-card__head strong {
  color: var(--mgmt-primary-5);
  font-size: 24px;
  font-weight: 800;
}

.rule-card small {
  display: block;
  margin-top: 12px;
  color: var(--mgmt-text-3);
  line-height: 1.7;
  font-size: 12.5px;
  font-weight: 500;
}

.switch-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  min-height: 76px;
  padding: 20px 22px;
  border-radius: 18px !important;
  background: linear-gradient(135deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--mgmt-shadow-sm);
}

.switch-row:hover {
  border-color: rgba(14, 130, 151, 0.22);
  transform: translateY(-2px);
  box-shadow: var(--mgmt-shadow-md);
}

.switch-row--compact {
  min-height: 64px;
  padding: 16px 18px;
}

.switch-row div {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.switch-row strong {
  color: var(--mgmt-text);
  font-size: 14.5px;
  font-weight: 700;
}

.switch-row span {
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  line-height: 1.7;
  font-weight: 500;
}

.slider-inline {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 18px;
  align-items: center;
}

.slider-inline strong {
  min-width: 62px;
  color: var(--mgmt-primary-5);
  font-size: 20px;
  font-weight: 800;
  text-align: right;
}

.weight-panel {
  position: relative;
  padding: 26px;
  border-radius: 20px !important;
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  overflow: hidden;
  box-shadow: var(--mgmt-shadow-sm);
}

.weight-panel::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(
    90deg,
    var(--mgmt-primary-3) 0%,
    var(--mgmt-primary) 50%,
    var(--mgmt-primary-5) 100%
  );
  opacity: 0.85;
}

.weight-panel::after {
  content: "";
  position: absolute;
  right: -40px;
  bottom: -40px;
  width: 160px;
  height: 160px;
  border-radius: 50%;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary-2) 0%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0.04;
  pointer-events: none;
}

.weight-panel__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.weight-panel__head h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  color: var(--mgmt-text);
}

.weight-panel__head span {
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(14, 130, 151, 0.06);
}

.weight-row {
  display: grid;
  grid-template-columns: 130px minmax(0, 1fr) 70px;
  gap: 18px;
  align-items: center;
  min-height: 50px;
  padding: 8px 14px;
  border-radius: var(--mgmt-radius-sm);
  transition: all 0.25s ease;
  position: relative;
  z-index: 1;
}

.weight-row:hover {
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.05) 0%,
    rgba(34, 184, 199, 0.03) 100%
  );
  transform: translateX(2px);
}

.weight-row + .weight-row {
  margin-top: 8px;
}

.weight-row__label {
  color: var(--mgmt-text-2);
  font-size: 13.5px;
  font-weight: 700;
}

.weight-row strong {
  color: var(--mgmt-primary-5);
  font-size: 18px;
  font-weight: 800;
  text-align: right;
}

.section-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.section-actions .el-button {
  border-radius: 999px;
  font-weight: 700;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 46px;
  padding: 0 22px;
}

.section-actions .el-button--primary {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  );
  border: none;
  box-shadow: 0 14px 32px rgba(14, 130, 151, 0.3);
}

.section-actions .el-button--primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 40px rgba(14, 130, 151, 0.38);
}

.save-tip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  padding: 8px 16px;
  border-radius: 999px;
  background: linear-gradient(
    135deg,
    rgba(148, 163, 184, 0.08) 0%,
    rgba(14, 130, 151, 0.04) 100%
  );
  font-weight: 600;
}

.org-summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 24px;
}

.org-summary__card {
  position: relative;
  min-height: 104px;
  padding: 22px 24px;
  border-radius: 20px !important;
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-sm);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.org-summary__card:hover {
  transform: translateY(-5px);
  box-shadow: var(--mgmt-shadow-lg);
  border-color: rgba(14, 130, 151, 0.22);
}

.org-summary__card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(
    180deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-2) 100%
  );
  opacity: 0.9;
}

.org-summary__card::after {
  content: "";
  position: absolute;
  right: -20px;
  top: 50%;
  transform: translateY(-50%);
  width: 72px;
  height: 72px;
  border-radius: 50%;
  opacity: 0.06;
  pointer-events: none;
}

.org-summary__card:nth-child(1)::before {
  background: linear-gradient(180deg, var(--mgmt-primary) 0%, #0a6777 100%);
}
.org-summary__card:nth-child(1)::after {
  background: var(--mgmt-primary);
}
.org-summary__card:nth-child(2)::before {
  background: linear-gradient(
    180deg,
    var(--mgmt-primary-6) 0%,
    var(--mgmt-primary-3) 100%
  );
}
.org-summary__card:nth-child(2)::after {
  background: var(--mgmt-primary-6);
}
.org-summary__card:nth-child(3)::before {
  background: linear-gradient(180deg, var(--mgmt-primary-5) 0%, #0b5c55 100%);
}
.org-summary__card:nth-child(3)::after {
  background: var(--mgmt-primary-5);
}
.org-summary__card:nth-child(4)::before {
  background: linear-gradient(180deg, var(--mgmt-primary-4) 0%, #d97706 100%);
}
.org-summary__card:nth-child(4)::after {
  background: var(--mgmt-primary-4);
}

.org-summary__card strong {
  display: block;
  font-size: 28px;
  font-weight: 800;
  line-height: 1.2;
  word-break: break-word;
  letter-spacing: -0.03em;
  position: relative;
  z-index: 1;
  color: var(--mgmt-text);
}

.org-summary__card:nth-child(1) strong {
  color: var(--mgmt-primary);
}
.org-summary__card:nth-child(2) strong {
  color: var(--mgmt-primary-6);
}
.org-summary__card:nth-child(3) strong {
  color: var(--mgmt-primary-5);
}
.org-summary__card:nth-child(4) strong {
  color: var(--mgmt-primary-4);
}

.org-summary__card span {
  display: block;
  margin-top: 10px;
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.org-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.05fr);
  gap: 22px;
}

.org-panel {
  border-radius: 20px !important;
  background: linear-gradient(180deg, #ffffff 0%, #fafdff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-md);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.org-panel:hover {
  box-shadow: var(--mgmt-shadow-lg);
  transform: translateY(-2px);
}

.org-panel__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  padding: 22px 24px;
  border-bottom: 1px solid var(--mgmt-border);
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
}

.org-panel__head h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  color: var(--mgmt-text);
}

.org-panel__head span {
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  font-weight: 600;
  padding: 5px 14px;
  border-radius: 999px;
  background: rgba(14, 130, 151, 0.06);
}

.org-empty {
  padding: 48px 24px;
  color: var(--mgmt-text-3);
  text-align: center;
  font-weight: 500;
}

.dept-list,
.level-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 20px;
}

.level-card {
  position: relative;
  display: grid;
  grid-template-columns: 54px 130px minmax(0, 1fr) 150px auto;
  gap: 14px;
  align-items: start;
  padding: 18px;
  border-radius: 18px !important;
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--mgmt-shadow-sm);
}

.level-card:hover {
  border-color: rgba(14, 130, 151, 0.25);
  box-shadow: var(--mgmt-shadow-lg);
  transform: translateY(-2px);
}

.level-card::before {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(
    180deg,
    var(--mgmt-primary-6) 0%,
    var(--mgmt-primary) 100%
  );
  opacity: 0;
  transition: opacity 0.25s ease;
}

.level-card:hover::before {
  opacity: 1;
}

.level-card__index {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  border-radius: 14px;
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.1) 0%,
    rgba(34, 184, 199, 0.08) 100%
  );
  color: var(--mgmt-primary);
  font-size: 12.5px;
  font-weight: 800;
  font-family: "SF Mono", "Consolas", monospace;
}

.level-card__actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}

.level-pill {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 16px;
  border-radius: 999px;
  background: linear-gradient(135deg, #ecfdf5 0%, #f0fdfa 100%);
  border: 1px solid rgba(15, 118, 110, 0.22);
  color: var(--mgmt-primary-5);
  font-size: 12.5px;
  font-weight: 700;
  box-shadow: 0 4px 10px rgba(15, 118, 110, 0.06);
}

.level-pill.incomplete {
  background: linear-gradient(135deg, #fff7ed 0%, #fffbeb 100%);
  border-color: rgba(245, 158, 11, 0.22);
  color: #d97706;
  box-shadow: 0 4px 10px rgba(245, 158, 11, 0.06);
}

.notification-box {
  border-radius: var(--mgmt-radius-lg);
  overflow: hidden;
  margin-top: 22px;
  background: linear-gradient(180deg, #ffffff 0%, #fafdff 100%);
  border: 1px solid var(--mgmt-border);
  box-shadow: var(--mgmt-shadow-sm);
}

.notification-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  min-height: 76px;
  padding: 18px 26px;
  border-top: 1px solid var(--mgmt-border);
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

.notification-row:first-child {
  border-top: 0;
}

.notification-row:hover {
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.03) 0%,
    rgba(34, 184, 199, 0.02) 100%
  );
  transform: translateX(2px);
}

.notification-row > div:first-child {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.notification-row__main {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.notification-row__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: #eef5f8;
  color: #5d8ea8;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.84);
  flex-shrink: 0;
}

.notification-row:nth-child(1) .notification-row__icon {
  background: #eff6ff;
  color: #3b82f6;
}
.notification-row:nth-child(2) .notification-row__icon {
  background: #ecfeff;
  color: #06b6d4;
}
.notification-row:nth-child(3) .notification-row__icon {
  background: #ecfdf5;
  color: #10b981;
}
.notification-row:nth-child(4) .notification-row__icon {
  background: #f5f3ff;
  color: #8b5cf6;
}
.notification-row:nth-child(5) .notification-row__icon {
  background: #fffbeb;
  color: #f59e0b;
}
.notification-row:nth-child(6) .notification-row__icon {
  background: #fff1f2;
  color: #ef4444;
}

.notification-row__icon .el-icon {
  font-size: 17px;
}

.notification-row__main > div {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.notification-row strong {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--mgmt-text);
  font-size: 14.5px;
  font-weight: 700;
}

.notification-row span {
  color: var(--mgmt-text-3);
  font-size: 12.5px;
  line-height: 1.7;
  font-weight: 500;
}

.notification-row--frequency,
.notification-row--channels {
  align-items: center;
}

.notification-frequency {
  min-width: 252px;
}

.notification-row--frequency :deep(.el-segmented) {
  padding: 5px !important;
  border-radius: 18px !important;
  background: #f3f7fa !important;
  border: 1px solid #dfe8ee !important;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.92),
    0 6px 16px rgba(15, 23, 42, 0.04);
}

.notification-row--frequency :deep(.el-segmented__item) {
  min-width: 64px;
  min-height: 44px;
  padding: 8px 18px !important;
  border-radius: 14px !important;
  color: #5f7482 !important;
  font-size: 14px !important;
  font-weight: 700 !important;
}

.notification-row--frequency :deep(.el-segmented__item.is-active) {
  color: #2c6f8b !important;
  background: #ffffff !important;
  box-shadow:
    inset 0 0 0 1px #d5e5ed,
    0 6px 14px rgba(15, 23, 42, 0.05) !important;
}

.notification-channels {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.notification-channels :deep(.el-checkbox) {
  margin-right: 0 !important;
  position: relative;
  display: inline-flex;
  align-items: center;
  min-height: 42px;
  padding: 0 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid #d9e5eb;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04);
  transition: all 0.22s ease;
}

.notification-channels :deep(.el-checkbox:hover) {
  border-color: #bfd7e2;
  background: #ffffff;
}

.notification-channels :deep(.el-checkbox.is-checked) {
  border-color: #9fc7d6;
  color: #2b6f8a;
  background: #ffffff;
  box-shadow: 0 10px 20px rgba(43, 111, 138, 0.08);
}

.notification-channels :deep(.el-checkbox.is-checked::after) {
  content: "√";
  margin-left: 8px;
  color: #2f89a5;
  font-size: 15px;
  font-weight: 800;
}

.notification-channels :deep(.el-checkbox__input) {
  position: absolute;
  width: 0;
  height: 0;
  margin: 0;
  opacity: 0;
  pointer-events: none;
}

.notification-channels :deep(.el-checkbox__inner) {
  display: none;
}

.notification-channels :deep(.el-checkbox__label) {
  padding-left: 0 !important;
  color: #4f6472 !important;
  font-size: 14px !important;
  font-weight: 700 !important;
}

.action-bar {
  position: sticky;
  bottom: 20px;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  min-height: 80px;
  padding: 16px 28px;
  border-radius: 24px !important;
  background: linear-gradient(
    120deg,
    rgba(255, 255, 255, 0.98) 0%,
    rgba(255, 255, 255, 0.98) 65%,
    rgba(240, 253, 250, 0.96) 100%
  );
  border: 1px solid var(--mgmt-border-strong);
  box-shadow:
    0 20px 60px rgba(14, 130, 151, 0.18),
    0 8px 24px rgba(14, 130, 151, 0.1);
  backdrop-filter: blur(24px);
  margin-top: 8px;
}

.action-bar::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(
    90deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 50%,
    var(--mgmt-primary-5) 100%
  );
  opacity: 0.85;
}

.action-bar__info {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  color: var(--mgmt-text-3);
  font-size: 13.5px;
  font-weight: 600;
  position: relative;
  z-index: 1;
}

.action-bar__info .el-icon {
  color: var(--mgmt-primary);
  font-size: 18px;
}

.action-bar__actions {
  display: flex;
  gap: 14px;
  position: relative;
  z-index: 1;
}

.action-bar__actions .el-button {
  border-radius: 999px;
  font-weight: 700;
  padding: 0 30px;
  min-height: 48px;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 14px;
}

.action-bar__actions .el-button--primary {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  );
  border: none;
  box-shadow: 0 16px 36px rgba(14, 130, 151, 0.32);
}

.action-bar__actions .el-button--primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 22px 46px rgba(14, 130, 151, 0.4);
}

:deep(.el-checkbox-group) {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
}

:deep(.el-alert) {
  margin-bottom: 20px;
  border-radius: 16px !important;
  border: none !important;
  box-shadow: var(--mgmt-shadow-md);
}

:deep(.el-alert__content) {
  padding: 8px 0 !important;
}

/* =========================================================
   🎯 大气控件风格：输入框 / 下拉框 / 标签 / 按钮
   - 加大尺寸、内边距，增强视觉"份量感"
   - 渐变背景 + 边框层次 + 多层阴影
   - Hover / Focus 有浮起 + 光晕
   ========================================================= */

:deep(.el-input__wrapper),
:deep(.el-textarea__inner),
:deep(.el-select__wrapper),
:deep(.el-input-number),
:deep(.el-cascader),
:deep(.el-date-editor),
:deep(.el-time-editor),
:deep(.el-color-picker__trigger),
:deep(.el-transfer-panel),
:deep(.el-tree) {
  min-height: 50px !important;
  border-radius: 16px !important;
  padding: 4px 10px !important;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%) !important;
  border: 1.5px solid var(--mgmt-border-strong) !important;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 8px 20px rgba(15, 23, 42, 0.04) !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

:deep(.el-select__wrapper) {
  padding: 2px 6px 2px 10px !important;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner) {
  font-size: 14px !important;
  font-weight: 600 !important;
  color: var(--mgmt-text-2) !important;
  letter-spacing: 0.01em;
}

:deep(.el-input__wrapper::placeholder),
:deep(.el-textarea__inner::placeholder) {
  color: #98a2a8 !important;
  font-weight: 500 !important;
}

/* Hover：边框变青绿 + 轻微浮起 + 淡光晕 */
:deep(.el-input__wrapper:hover),
:deep(.el-textarea__inner:hover),
:deep(.el-select__wrapper:hover),
:deep(.el-input-number:hover),
:deep(.el-cascader:hover),
:deep(.el-date-editor:hover) {
  border-color: rgba(14, 130, 151, 0.55) !important;
  transform: translateY(-2px);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 14px 30px rgba(14, 130, 151, 0.12),
    0 0 0 4px rgba(14, 130, 151, 0.06) !important;
}

/* Focus：主色边框 + 强光晕 */
:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__inner:focus),
:deep(.el-select__wrapper.is-focused),
:deep(.el-input-number.is-focus),
:deep(.el-cascader.is-focused),
:deep(.el-date-editor.is-active) {
  border-color: var(--mgmt-primary) !important;
  transform: translateY(-2px);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 16px 34px rgba(14, 130, 151, 0.16),
    0 0 0 6px rgba(14, 130, 151, 0.1) !important;
  outline: none !important;
}

/* 下拉弹出面板：大气风格 */
:deep(.el-select-dropdown),
:deep(.el-cascader__dropdown),
:deep(.el-date-picker) {
  margin-top: 8px !important;
  border-radius: 16px !important;
  padding: 10px !important;
  background: linear-gradient(180deg, #ffffff 0%, #fafdff 100%) !important;
  border: 1px solid var(--mgmt-border-strong) !important;
  box-shadow:
    0 20px 50px rgba(14, 130, 151, 0.18),
    0 6px 16px rgba(15, 23, 42, 0.06) !important;
}

:deep(.el-select-dropdown__item),
:deep(.el-cascader-node),
:deep(.el-date-table th) {
  border-radius: 10px !important;
  padding: 8px 14px !important;
  font-size: 13.5px !important;
  font-weight: 600 !important;
  margin-bottom: 2px;
  transition: all 0.2s ease;
}

:deep(.el-select-dropdown__item:hover),
:deep(.el-cascader-node:hover) {
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.08) 0%,
    rgba(34, 184, 199, 0.06) 100%
  ) !important;
  color: var(--mgmt-primary) !important;
}

:deep(.el-select-dropdown__item.is-selected),
:deep(.el-cascader-node.is-active) {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  ) !important;
  color: #ffffff !important;
  box-shadow: 0 6px 14px rgba(14, 130, 151, 0.28);
}

:deep(.el-select-dropdown__item.is-selected:hover) {
  color: #ffffff !important;
}

/* 已选标签（Tag）：精致胶囊 + 多层渐变 */
:deep(.el-tag) {
  min-height: 30px !important;
  line-height: 28px !important;
  border-radius: 999px !important;
  padding: 0 14px !important;
  font-size: 13px !important;
  font-weight: 700 !important;
  border: none !important;
  letter-spacing: 0.01em;
  transition: all 0.2s ease !important;
}

:deep(.el-tag:hover) {
  transform: translateY(-1px);
}

/* 主色标签：青绿渐变（高亮选中的行业 / 地区 等） */
:deep(.el-tag--primary) {
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.14) 0%,
    rgba(34, 184, 199, 0.16) 100%
  ) !important;
  color: var(--mgmt-primary) !important;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.9) inset,
    0 4px 10px rgba(14, 130, 151, 0.1) !important;
}

/* 可关闭标签的 close 按钮 */
:deep(.el-tag .el-tag__close) {
  color: inherit !important;
  opacity: 0.7;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

:deep(.el-tag .el-tag__close:hover) {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444 !important;
  transform: scale(1.15);
  opacity: 1;
}

/* 其他标签类型保持渐变风格 */
:deep(.el-tag--success) {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%) !important;
  color: var(--mgmt-primary-5) !important;
  box-shadow: 0 4px 10px rgba(15, 118, 110, 0.1) !important;
}

:deep(.el-tag--warning) {
  background: linear-gradient(135deg, #fff8ef 0%, #fef1de 100%) !important;
  color: #c06f14 !important;
  box-shadow: 0 4px 10px rgba(226, 139, 37, 0.12) !important;
}

:deep(.el-tag--danger) {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%) !important;
  color: #dc2626 !important;
  box-shadow: 0 4px 10px rgba(239, 68, 68, 0.1) !important;
}

:deep(.el-tag--info) {
  background: linear-gradient(135deg, #f3f7fb 0%, #e8eff6 100%) !important;
  color: #5b6b77 !important;
  box-shadow: 0 4px 10px rgba(100, 116, 139, 0.08) !important;
}

/* 分段控件 */
:deep(.el-segmented) {
  border-radius: 999px !important;
  padding: 5px !important;
  min-height: 46px !important;
  background: linear-gradient(135deg, #f3f7fb 0%, #ebf1f7 100%) !important;
  border: 1px solid var(--mgmt-border) !important;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.08) inset;
}

:deep(.el-segmented__item) {
  border-radius: 999px !important;
  padding: 8px 20px !important;
  min-height: 36px;
  font-size: 13.5px;
  font-weight: 700 !important;
  transition: all 0.25s ease !important;
}

:deep(.el-segmented__item.is-active) {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  ) !important;
  color: #ffffff !important;
  box-shadow:
    0 8px 20px rgba(14, 130, 151, 0.32),
    0 1px 0 rgba(255, 255, 255, 0.35) inset !important;
}

/* 复选框 / 单选框：更大更精致 */
:deep(.el-checkbox__inner) {
  width: 20px !important;
  height: 20px !important;
  border-radius: 6px !important;
  border: 2px solid #c8d3d8 !important;
  background: linear-gradient(180deg, #ffffff 0%, #f7fafb 100%) !important;
  transition: all 0.2s ease !important;
}

:deep(.el-checkbox__inner:hover) {
  border-color: var(--mgmt-primary) !important;
  transform: scale(1.05);
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner),
:deep(.el-checkbox__input.is-indeterminate .el-checkbox__inner) {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  ) !important;
  border-color: var(--mgmt-primary) !important;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.3) inset,
    0 6px 14px rgba(14, 130, 151, 0.3) !important;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner::after) {
  border-color: #ffffff !important;
  left: 6px;
  top: 2px;
  width: 5px;
  height: 10px;
}

:deep(.el-radio__inner) {
  width: 20px !important;
  height: 20px !important;
  border: 2px solid #c8d3d8 !important;
  background: linear-gradient(180deg, #ffffff 0%, #f7fafb 100%) !important;
  transition: all 0.2s ease !important;
}

:deep(.el-radio__input.is-checked .el-radio__inner) {
  border-color: var(--mgmt-primary) !important;
  background: #ffffff !important;
  box-shadow: 0 4px 10px rgba(14, 130, 151, 0.2) !important;
}

:deep(.el-radio__input.is-checked .el-radio__inner::after) {
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  ) !important;
  width: 10px !important;
  height: 10px !important;
}

/* 通用按钮统一大气胶囊风格 */
:deep(.el-button) {
  min-height: 44px !important;
  padding: 0 24px !important;
  border-radius: 999px !important;
  font-size: 14px !important;
  font-weight: 700 !important;
  letter-spacing: 0.01em;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

:deep(.el-button--default) {
  background: linear-gradient(180deg, #ffffff 0%, #f6fafc 100%) !important;
  border: 1.5px solid var(--mgmt-border-strong) !important;
  color: var(--mgmt-text-2) !important;
  box-shadow: 0 4px 10px rgba(15, 23, 42, 0.05);
}

:deep(.el-button--default:hover) {
  background: linear-gradient(135deg, #f2fbff 0%, #ffffff 100%) !important;
  border-color: rgba(14, 130, 151, 0.45) !important;
  color: var(--mgmt-primary) !important;
  transform: translateY(-2px);
  box-shadow: 0 10px 22px rgba(14, 130, 151, 0.12) !important;
}

:deep(.el-button--primary) {
  border: none !important;
  color: #ffffff !important;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  ) !important;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.25) inset,
    0 14px 30px rgba(14, 130, 151, 0.32) !important;
}

:deep(.el-button--primary:hover) {
  transform: translateY(-3px) !important;
  background: linear-gradient(135deg, #0a6e80 0%, #0891b2 100%) !important;
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.25) inset,
    0 20px 40px rgba(14, 130, 151, 0.42) !important;
}

:deep(.el-button--success) {
  border: none !important;
  color: #ffffff !important;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary-5) 0%,
    #059669 100%
  ) !important;
  box-shadow: 0 10px 22px rgba(15, 118, 110, 0.28) !important;
}

:deep(.el-button--success:hover) {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(15, 118, 110, 0.36) !important;
}

:deep(.el-button--warning) {
  border: none !important;
  color: #ffffff !important;
  background: linear-gradient(
    135deg,
    var(--mgmt-primary-4) 0%,
    #d97706 100%
  ) !important;
  box-shadow: 0 10px 22px rgba(226, 139, 37, 0.28) !important;
}

:deep(.el-button--warning:hover) {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(226, 139, 37, 0.36) !important;
}

:deep(.el-button--danger) {
  border: none !important;
  color: #ffffff !important;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%) !important;
  box-shadow: 0 10px 22px rgba(239, 68, 68, 0.28) !important;
}

:deep(.el-button--danger:hover) {
  transform: translateY(-2px);
  box-shadow: 0 14px 28px rgba(239, 68, 68, 0.36) !important;
}

/* 小号按钮微缩（用于表格内按钮） */
:deep(.el-button--small),
:deep(.el-button.is-text) {
  min-height: 34px !important;
  padding: 0 16px !important;
  font-size: 13px !important;
}

:deep(.el-checkbox-group .el-checkbox__label),
:deep(.el-radio-group .el-radio__label) {
  color: var(--mgmt-text-2) !important;
  font-weight: 500 !important;
}

/* 求职者端同源轻量化视觉：白卡、青绿色图标块、柔和阴影。 */
.management-page {
  gap: 20px;
  background: #f4f7fb;
  color: #132238;
}

:deep(.page-header) {
  border-radius: 14px;
  border: 1px solid rgba(125, 211, 252, 0.42);
  background:
    radial-gradient(
      circle at 86% 16%,
      rgba(255, 255, 255, 0.82),
      transparent 22%
    ),
    radial-gradient(
      circle at 16% 88%,
      rgba(134, 239, 172, 0.36),
      transparent 34%
    ),
    linear-gradient(135deg, #dff7ff 0%, #c7f9ef 52%, #e9fff6 100%);
  box-shadow:
    0 20px 48px rgba(8, 145, 178, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.76);
}

:deep(.page-header__content) {
  padding: 30px 32px 26px;
}

:deep(.page-header__eyebrow) {
  color: #0f766e;
  background: rgba(255, 255, 255, 0.52);
  border-color: rgba(255, 255, 255, 0.78);
  box-shadow: 0 8px 20px rgba(8, 145, 178, 0.08);
}

:deep(.page-header__dot) {
  background: linear-gradient(135deg, #3b82f6, #ec4899);
  box-shadow: 0 0 0 4px rgba(236, 72, 153, 0.15);
}

:deep(.page-header__title) {
  color: #0f2740;
  text-shadow: none;
}

:deep(.page-header__subtitle) {
  color: #4f6b7a;
}

:deep(.page-header__glow--1) {
  background: radial-gradient(
    circle,
    rgba(56, 189, 248, 0.42) 0%,
    transparent 68%
  );
}

:deep(.page-header__glow--2) {
  background: radial-gradient(
    circle,
    rgba(110, 231, 183, 0.44) 0%,
    transparent 68%
  );
}

:deep(.progress-ring__bg) {
  stroke: rgba(8, 145, 178, 0.16);
}

:deep(.progress-ring__value) {
  color: #0891b2;
  text-shadow: none;
}

:deep(.progress-ring__label) {
  color: #0f766e;
  background: rgba(255, 255, 255, 0.46);
  border-color: rgba(255, 255, 255, 0.68);
}

:deep(.page-header__title),
.section-title h3,
.org-panel__head h4,
.weight-panel__head h4 {
  letter-spacing: 0;
}

:deep(.page-header__subtitle) {
  max-width: 720px;
}

:deep(.page-header > .page-header__stats) {
  margin: 0 20px 20px;
  padding: 18px;
  border-radius: 14px;
  background:
    linear-gradient(
      135deg,
      rgba(255, 255, 255, 0.72) 0%,
      rgba(240, 253, 250, 0.58) 100%
    ),
    rgba(255, 255, 255, 0.48);
  border: 1px solid rgba(255, 255, 255, 0.76);
  box-shadow:
    0 18px 40px rgba(8, 145, 178, 0.09),
    inset 0 1px 0 rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(18px);
}

.overview-card__stats,
.org-summary {
  gap: 16px;
}

.overview-stat,
.org-summary__card {
  display: grid;
  grid-template-columns: 56px minmax(0, 1fr);
  grid-template-rows: auto auto;
  column-gap: 14px;
  align-items: center;
  min-height: 92px;
  padding: 16px;
  border-radius: 12px !important;
  background:
    linear-gradient(
      135deg,
      rgba(255, 255, 255, 0.92),
      rgba(239, 253, 255, 0.78)
    ),
    rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(255, 255, 255, 0.86);
  box-shadow:
    0 12px 26px rgba(8, 145, 178, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(12px);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.overview-stat:hover,
.org-summary__card:hover,
.rule-card:hover,
.switch-row:hover,
.level-card:hover,
:deep(.dept-item__row:hover) {
  transform: translateY(-2px);
  border-color: #dcebed;
  box-shadow: 0 12px 28px rgba(20, 73, 87, 0.1);
}

.overview-stat::before,
.overview-stat::after,
.org-summary__card::before,
.org-summary__card::after,
.rule-card::after,
.weight-panel::after {
  content: none !important;
}

.overview-stat__icon {
  grid-row: 1 / span 2;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #eff6ff, #dbeafe);
  color: #3b82f6;
  font-size: 18px;
  box-shadow: 0 10px 22px rgba(59, 130, 246, 0.14);
}

.overview-stat:nth-child(2) .overview-stat__icon {
  background: linear-gradient(135deg, #ecfeff, #cffafe);
  color: #06b6d4;
  box-shadow: 0 10px 22px rgba(6, 182, 212, 0.14);
}

.overview-stat:nth-child(3) .overview-stat__icon {
  background: linear-gradient(135deg, #ecfdf5, #d1fae5);
  color: #10b981;
  box-shadow: 0 10px 22px rgba(16, 185, 129, 0.14);
}

.overview-stat:nth-child(4) .overview-stat__icon {
  background: linear-gradient(135deg, #fff7ed, #fef3c7);
  color: #f59e0b;
  box-shadow: 0 10px 22px rgba(245, 158, 11, 0.14);
}

.overview-stat strong,
.org-summary__card strong {
  grid-column: 2;
  font-size: 24px;
  line-height: 1.1;
  letter-spacing: 0;
  color: #132238;
}

.overview-stat span,
.org-summary__card span {
  grid-column: 2;
  margin-top: 4px;
  color: #64748b;
  font-size: 13px;
}

.settings-shell {
  grid-template-columns: 232px minmax(0, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.settings-nav {
  top: 88px;
  gap: 12px;
  padding: 18px;
  border-radius: 18px !important;
  background: linear-gradient(180deg, #f6fafc 0%, #eef4f7 100%);
  border: 1px solid #e5edf5;
  box-shadow:
    0 18px 44px rgba(20, 73, 87, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.82);
}

.settings-nav__title {
  padding: 8px 8px 16px;
  margin-bottom: 4px;
  color: #56687a;
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 0;
}

.settings-nav__title::before {
  width: 18px;
  height: 18px;
  border: 5px solid #d1fae5;
  background: #6ee7b7;
  box-shadow: none;
}

.settings-nav__item {
  gap: 18px;
  min-height: 66px;
  padding: 0 22px;
  border-radius: 14px !important;
  background: #ffffff;
  color: #334155;
  font-size: 19px;
  font-weight: 800;
  line-height: 1;
  font-family:
    "Microsoft YaHei UI", "Microsoft YaHei", "PingFang SC", sans-serif;
  box-shadow:
    0 8px 18px rgba(15, 23, 42, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.88);
  transition:
    transform 0.34s cubic-bezier(0.22, 1, 0.36, 1),
    box-shadow 0.34s cubic-bezier(0.22, 1, 0.36, 1),
    background 0.34s cubic-bezier(0.22, 1, 0.36, 1),
    color 0.24s ease;
  will-change: transform;
}

.settings-nav__item:hover {
  background: linear-gradient(135deg, #ffffff 0%, #f0f9ff 100%);
  color: #7dd3fc;
  transform: translateX(4px) translateY(-1px);
  box-shadow: 0 14px 30px rgba(125, 211, 252, 0.1);
}

.settings-nav__item.active {
  color: #ffffff;
  background: linear-gradient(135deg, #7dd3fc 0%, #6ee7b7 100%);
  box-shadow:
    0 16px 34px rgba(125, 211, 252, 0.22),
    inset 0 1px 0 rgba(255, 255, 255, 0.28);
  transform: translateX(0) translateY(-1px);
}

.settings-nav__item.active::before {
  content: none;
}

.settings-nav__item .el-icon {
  width: 22px;
  height: 22px;
  font-size: 22px;
  color: currentColor;
  transition: transform 0.34s cubic-bezier(0.22, 1, 0.36, 1);
}

.settings-nav__item:nth-child(2) .el-icon {
  color: #3b82f6;
}
.settings-nav__item:nth-child(3) .el-icon {
  color: #06b6d4;
}
.settings-nav__item:nth-child(4) .el-icon {
  color: #8b5cf6;
}
.settings-nav__item:nth-child(5) .el-icon {
  color: #10b981;
}
.settings-nav__item:nth-child(6) .el-icon {
  color: #f59e0b;
}
.settings-nav__item:nth-child(7) .el-icon {
  color: #ef4444;
}

.settings-nav__item:hover .el-icon,
.settings-nav__item.active .el-icon {
  transform: scale(1.08);
}

.settings-content {
  gap: 20px;
}

.ent-card,
.org-panel,
.weight-panel,
.notification-box {
  border-radius: 14px !important;
  background: #ffffff;
  border: 1px solid #e5edf5;
  box-shadow: 0 8px 24px rgba(20, 73, 87, 0.08);
}

.ent-card::before,
.weight-panel::before {
  height: 3px;
  opacity: 1;
  background: linear-gradient(90deg, #0e8297, #22b8c7);
}

.ent-card:hover,
.org-panel:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 30px rgba(20, 73, 87, 0.1);
}

.settings-section {
  padding: 26px 28px;
}

.settings-section__head {
  margin-bottom: 22px;
  padding-bottom: 18px;
}

.section-title {
  gap: 14px;
}

.section-title__badge {
  width: 42px !important;
  height: 42px !important;
  border-radius: 12px !important;
  background: linear-gradient(135deg, #ecfeff, #d9f7fb) !important;
  color: #0e8297 !important;
  font-size: 13px !important;
  box-shadow: 0 10px 22px rgba(14, 130, 151, 0.14) !important;
}

[data-section="profile"] .section-title__badge {
  color: #3b82f6 !important;
}
[data-section="discovery"] .section-title__badge {
  color: #06b6d4 !important;
}
[data-section="matching"] .section-title__badge {
  color: #8b5cf6 !important;
}
[data-section="organization"] .section-title__badge {
  color: #f59e0b !important;
}
[data-section="recruitment"] .section-title__badge {
  color: #10b981 !important;
}
[data-section="notifications"] .section-title__badge {
  color: #ef4444 !important;
}

.section-title h3 {
  margin-bottom: 6px;
  font-size: 18px;
  color: #164957;
}

.section-title p {
  color: #64748b;
  font-size: 13px;
}

.section-state,
.save-tip,
.weight-panel__head span,
.org-panel__head span,
.level-pill,
:deep(.dept-item__badge) {
  border-radius: 999px;
  box-shadow: none;
}

.switch-inline,
.switch-row,
.rule-card,
.level-card,
:deep(.dept-item__row) {
  border-radius: 12px !important;
  background: #ffffff;
  border: 1px solid #e5edf5;
  box-shadow: 0 4px 14px rgba(20, 73, 87, 0.06);
}

.rule-card {
  padding: 18px;
}

.rule-card::before {
  height: 3px;
  background: linear-gradient(90deg, #0e8297, #22b8c7);
}

.rule-card__head strong,
.slider-inline strong,
.weight-row strong {
  color: #0e8297;
}

.org-panel__head {
  padding: 18px 20px;
  background: #f8fafc;
}

.level-card__index,
:deep(.dept-item__level) {
  border-radius: 10px;
  background: linear-gradient(135deg, #ecfeff, #d9f7fb);
  color: #0e8297;
}

.action-bar {
  min-height: 70px;
  padding: 12px 18px;
  border-radius: 14px !important;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid #dcebed;
  box-shadow: 0 12px 30px rgba(20, 73, 87, 0.12);
}

.action-bar::before {
  content: none;
}

:deep(.el-alert) {
  border-radius: 12px !important;
  box-shadow: 0 4px 14px rgba(20, 73, 87, 0.06);
}

:deep(.el-input__wrapper),
:deep(.el-textarea__inner),
:deep(.el-select__wrapper),
:deep(.el-input-number),
:deep(.el-segmented) {
  border-radius: 10px !important;
}

.management-page .ent-card,
.management-page .settings-form,
.management-page .org-panel,
.management-page .weight-panel,
.management-page .notification-box {
  background:
    linear-gradient(
      135deg,
      rgba(255, 255, 255, 0.94),
      rgba(240, 253, 250, 0.88)
    ),
    #ffffff;
  border-color: rgba(186, 230, 253, 0.72);
}

.management-page .ent-card::before,
.management-page .settings-form::before,
.management-page .weight-panel::before {
  background: linear-gradient(90deg, #7dd3fc 0%, #67e8f9 48%, #86efac 100%);
}

.settings-section.ent-card::before {
  content: none !important;
}

.settings-form::before,
.rule-card::before,
.weight-panel::before {
  content: none !important;
}

.matching-form {
  padding: 30px;
  border-radius: 24px !important;
  background:
    radial-gradient(
      circle at 8% 0%,
      rgba(125, 211, 252, 0.14),
      transparent 32%
    ),
    radial-gradient(
      circle at 92% 10%,
      rgba(134, 239, 172, 0.12),
      transparent 30%
    ),
    linear-gradient(
      135deg,
      rgba(248, 253, 255, 0.96),
      rgba(241, 255, 250, 0.92)
    );
  border: 1px solid rgba(186, 230, 253, 0.52);
  box-shadow:
    0 20px 48px rgba(8, 145, 178, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.86);
}

.matching-form > .form-grid--two:first-of-type {
  gap: 24px;
  align-items: stretch;
  margin-bottom: 10px;
}

.matching-form > .form-grid--two:first-of-type .el-form-item {
  margin-bottom: 0;
}

.matching-form > .form-grid--two:first-of-type .el-form-item:first-child {
  padding: 20px 22px 18px;
  border-radius: 22px;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.88),
    rgba(239, 253, 255, 0.78)
  );
  border: 1px solid rgba(125, 211, 252, 0.26);
  box-shadow: 0 14px 30px rgba(8, 145, 178, 0.08);
}

.matching-form
  > .form-grid--two:first-of-type
  .el-form-item:first-child
  :deep(.el-form-item__label) {
  margin-bottom: 14px !important;
}

.matching-form .slider-inline {
  gap: 18px;
  align-items: center;
  grid-template-columns: minmax(0, 1fr) auto;
}

.matching-form .slider-inline strong {
  min-width: 84px;
  font-size: 28px;
  color: #0891b2;
}

.matching-form > .form-grid--two:first-of-type .el-form-item:nth-child(2) {
  padding: 20px 22px 18px;
  border-radius: 22px;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.88),
    rgba(240, 253, 244, 0.78)
  );
  border: 1px solid rgba(134, 239, 172, 0.28);
  box-shadow: 0 14px 30px rgba(16, 185, 129, 0.07);
}

.matching-form > .form-grid--two:nth-of-type(2) {
  gap: 24px;
  margin-top: 6px;
}

.matching-form > .form-grid--two:nth-of-type(2) .el-form-item {
  margin-bottom: 0;
  padding: 20px 22px 18px;
  border-radius: 22px;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.88),
    rgba(248, 253, 255, 0.78)
  );
  border: 1px solid rgba(125, 211, 252, 0.22);
  box-shadow: 0 12px 28px rgba(8, 145, 178, 0.07);
}

.matching-form > .form-grid--two:nth-of-type(2) :deep(.el-select__wrapper) {
  min-height: 58px !important;
  padding: 8px 16px !important;
  border-radius: 18px !important;
}

.matching-form :deep(.el-segmented) {
  width: 100%;
  padding: 6px !important;
  border-radius: 18px !important;
  background: linear-gradient(
    135deg,
    rgba(240, 249, 255, 0.96),
    rgba(236, 253, 245, 0.92)
  ) !important;
}

.matching-form :deep(.el-segmented__item) {
  min-height: 44px;
  padding: 8px 16px !important;
  font-size: 14px !important;
}

.matching-form :deep(.el-segmented__item.is-active) {
  box-shadow: 0 8px 18px rgba(14, 165, 233, 0.18) !important;
}

.matching-form .weight-panel {
  margin-top: 14px;
}

.recruitment-form {
  padding: 30px;
  border-radius: 24px !important;
}

.recruitment-form > .form-grid--three {
  gap: 24px;
}

.recruitment-form > .form-grid--three .el-form-item {
  margin-bottom: 0;
  padding: 20px 22px 18px;
  border-radius: 22px;
  background: #fbfdfe;
  border: 1px solid #e3edf3;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.04);
}

.recruitment-form > .form-grid--three :deep(.el-form-item__label) {
  margin-bottom: 12px !important;
}

.recruitment-form :deep(.el-input__wrapper),
.recruitment-form :deep(.el-select__wrapper),
.recruitment-form :deep(.el-input-number) {
  min-height: 58px !important;
  border-radius: 18px !important;
  background: #f8fbfd !important;
  box-shadow: 0 0 0 1px #dce8ef inset !important;
}

.recruitment-form :deep(.el-input__wrapper:hover),
.recruitment-form :deep(.el-select__wrapper:hover),
.recruitment-form :deep(.el-input-number:hover) {
  box-shadow:
    0 0 0 1px #c7dce7 inset,
    0 8px 18px rgba(15, 23, 42, 0.05) !important;
}

.recruitment-form :deep(.el-input__wrapper.is-focus),
.recruitment-form :deep(.el-select__wrapper.is-focused) {
  box-shadow:
    0 0 0 1px #bfd7e3 inset,
    0 10px 18px rgba(15, 23, 42, 0.05) !important;
}

.recruitment-form :deep(.el-input-number) {
  width: 100%;
}

.recruitment-form :deep(.recruitment-headcount) {
  overflow: hidden;
}

.recruitment-form :deep(.recruitment-headcount .el-input__wrapper) {
  min-height: 56px !important;
  padding-left: 14px !important;
  padding-right: 40px !important;
  background: transparent !important;
  border: 0 !important;
  box-shadow: none !important;
}

.recruitment-form :deep(.recruitment-headcount .el-input__inner) {
  text-align: center;
}

.recruitment-form :deep(.recruitment-headcount .el-input-number__increase),
.recruitment-form :deep(.recruitment-headcount .el-input-number__decrease) {
  width: 36px !important;
  background: transparent !important;
  border-left: 1px solid #dce8ef !important;
  color: #8ca0ad !important;
}

.recruitment-form :deep(.recruitment-headcount .el-input-number__increase) {
  border-bottom: 1px solid #dce8ef !important;
}

.recruitment-form
  :deep(.recruitment-headcount:hover .el-input-number__increase),
.recruitment-form
  :deep(.recruitment-headcount:hover .el-input-number__decrease) {
  border-color: #c7dce7 !important;
}

.recruitment-form
  :deep(.recruitment-headcount.is-focus .el-input-number__increase),
.recruitment-form
  :deep(.recruitment-headcount.is-focus .el-input-number__decrease) {
  border-color: #bfd7e3 !important;
}

.recruitment-form .switch-row {
  margin-top: 16px;
  min-height: 88px;
  border-radius: 22px !important;
}

.discovery-form {
  padding: 30px;
  border-radius: 24px !important;
  background:
    radial-gradient(
      circle at 8% 0%,
      rgba(125, 211, 252, 0.18),
      transparent 34%
    ),
    radial-gradient(
      circle at 92% 12%,
      rgba(134, 239, 172, 0.16),
      transparent 32%
    ),
    linear-gradient(
      135deg,
      rgba(248, 253, 255, 0.96) 0%,
      rgba(241, 255, 250, 0.94) 100%
    );
  border: 1px solid rgba(125, 211, 252, 0.48);
  box-shadow:
    0 22px 52px rgba(8, 145, 178, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.discovery-form :deep(.el-form-item) {
  margin-bottom: 26px;
}

.discovery-form :deep(.el-form-item__label) {
  padding-bottom: 10px !important;
  color: #0f2740 !important;
  font-size: 15px !important;
  font-weight: 900 !important;
  letter-spacing: 0.01em;
}

.discovery-form :deep(.el-select__wrapper) {
  min-height: 58px !important;
  padding: 8px 16px !important;
  border-radius: 20px !important;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.98),
    rgba(237, 253, 250, 0.9)
  ) !important;
  border: none !important;
  box-shadow:
    0 0 0 1px rgba(125, 211, 252, 0.46) inset,
    0 12px 28px rgba(8, 145, 178, 0.08) !important;
  transition:
    transform 0.28s cubic-bezier(0.22, 1, 0.36, 1),
    box-shadow 0.28s cubic-bezier(0.22, 1, 0.36, 1),
    background 0.28s ease !important;
}

.discovery-form :deep(.el-select__wrapper:hover) {
  transform: translateY(-2px);
  background: linear-gradient(
    135deg,
    #ffffff 0%,
    #effdff 48%,
    #effdf5 100%
  ) !important;
  box-shadow:
    0 0 0 1px rgba(56, 189, 248, 0.68) inset,
    0 18px 36px rgba(8, 145, 178, 0.13) !important;
}

.discovery-form :deep(.el-select__wrapper.is-focused) {
  transform: translateY(-2px);
  box-shadow:
    0 0 0 1px #38bdf8 inset,
    0 0 0 5px rgba(94, 234, 212, 0.18),
    0 20px 42px rgba(8, 145, 178, 0.16) !important;
}

.discovery-form :deep(.el-select__tags) {
  gap: 8px;
}

.discovery-form :deep(.el-tag) {
  min-height: 34px !important;
  padding: 0 13px !important;
  border-radius: 999px !important;
  color: #0f766e !important;
  font-size: 14px !important;
  font-weight: 900 !important;
  background: linear-gradient(135deg, #e0f7ff 0%, #dcfce7 100%) !important;
  border: 1px solid rgba(110, 231, 183, 0.42) !important;
  box-shadow: 0 8px 18px rgba(16, 185, 129, 0.1);
}

.discovery-form :deep(.el-tag .el-tag__close) {
  color: #0891b2 !important;
  background: rgba(255, 255, 255, 0.72) !important;
}

.discovery-form :deep(.el-select__input),
.discovery-form :deep(.el-select__placeholder) {
  color: #64748b !important;
  font-size: 14px !important;
  font-weight: 700;
}

.discovery-form :deep(.el-select__suffix) {
  color: #0891b2;
  font-size: 16px;
}

.discovery-form .rule-grid {
  gap: 22px;
  margin-top: 14px;
}

.discovery-form .rule-card {
  min-height: 138px;
  padding: 24px;
  border-radius: 22px !important;
  background:
    radial-gradient(
      circle at 90% 10%,
      rgba(125, 211, 252, 0.2),
      transparent 34%
    ),
    linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(240, 253, 244, 0.9));
  border: 1px solid rgba(186, 230, 253, 0.78);
  box-shadow: 0 16px 34px rgba(8, 145, 178, 0.09);
}

.discovery-form .rule-card:hover {
  border-color: rgba(94, 234, 212, 0.8);
  box-shadow: 0 22px 44px rgba(8, 145, 178, 0.14);
}

.discovery-form .rule-card::before {
  height: 5px;
  background: linear-gradient(90deg, #7dd3fc, #67e8f9, #86efac);
}

.discovery-form .rule-card__head strong {
  color: #0891b2;
  font-size: 30px;
  letter-spacing: -0.04em;
}

[data-section="discovery"] :deep(.el-alert) {
  background: linear-gradient(
    135deg,
    rgba(239, 253, 255, 0.94),
    rgba(240, 253, 244, 0.9)
  ) !important;
  border: 1px solid rgba(186, 230, 253, 0.7) !important;
  color: #0f766e;
}

:global(.discovery-select-dropdown) {
  overflow: hidden;
  border-radius: 18px !important;
  border: 1px solid rgba(186, 230, 253, 0.82) !important;
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.98),
    rgba(240, 253, 250, 0.96)
  ) !important;
  box-shadow: 0 22px 48px rgba(8, 145, 178, 0.16) !important;
}

:global(.discovery-select-dropdown .el-select-dropdown__list) {
  padding: 8px !important;
}

:global(.discovery-select-dropdown .el-select-dropdown__item) {
  height: 40px !important;
  border-radius: 12px !important;
  color: #334155 !important;
  font-weight: 700 !important;
}

:global(.discovery-select-dropdown .el-select-dropdown__item.hover),
:global(.discovery-select-dropdown .el-select-dropdown__item:hover) {
  background: linear-gradient(135deg, #e0f7ff, #ecfdf5) !important;
  color: #0891b2 !important;
}

:global(.discovery-select-dropdown .el-select-dropdown__item.is-selected) {
  color: #0f766e !important;
  background: linear-gradient(135deg, #dff7ff, #dcfce7) !important;
}

/* 整体降噪：减少彩色渐变，统一成白底 + 低饱和蓝灰点缀 */
.management-page {
  background: #f6f9fc;
}

:deep(.page-header) {
  border-color: #dbe8f0;
  background: linear-gradient(180deg, #fbfeff 0%, #f4f9fc 100%);
  box-shadow:
    0 14px 34px rgba(15, 23, 42, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.88);
}

:deep(.page-header__eyebrow) {
  color: #476272;
  background: rgba(244, 248, 251, 0.92);
  border-color: #dde8ee;
  box-shadow: none;
}

:deep(.page-header__dot) {
  background: linear-gradient(135deg, #3b82f6, #ec4899);
  box-shadow: 0 0 0 4px rgba(236, 72, 153, 0.15);
}

:deep(.page-header__title) {
  color: #163247;
}

:deep(.page-header__subtitle) {
  color: #6b7f8d;
}

:deep(.page-header__glow--1),
:deep(.page-header__glow--2) {
  opacity: 0.16;
}

:deep(.progress-ring__value) {
  color: #2a7b98;
}

:deep(.progress-ring__label) {
  color: #5d7382;
  background: rgba(244, 248, 251, 0.9);
  border-color: #dde8ee;
}

:deep(.page-header > .page-header__stats) {
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid #e3edf3;
  box-shadow:
    0 10px 24px rgba(15, 23, 42, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.86);
}

.overview-stat,
.org-summary__card,
.management-page .ent-card,
.management-page .settings-form,
.management-page .org-panel,
.management-page .weight-panel,
.management-page .notification-box,
.matching-form,
.discovery-form {
  background: #ffffff;
  border-color: #e3edf3;
  box-shadow:
    0 10px 28px rgba(15, 23, 42, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.88);
}

.overview-stat:hover,
.org-summary__card:hover,
.rule-card:hover,
.switch-row:hover,
.level-card:hover,
:deep(.dept-item__row:hover) {
  border-color: #d8e6ee;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.06);
}

.section-title__badge,
.level-card__index,
:deep(.dept-item__level) {
  background: #eef5f8 !important;
  color: #5d8ea8 !important;
  box-shadow: none !important;
}

[data-section="profile"] .section-title__badge {
  color: #3b82f6 !important;
}
[data-section="discovery"] .section-title__badge {
  color: #06b6d4 !important;
}
[data-section="matching"] .section-title__badge {
  color: #8b5cf6 !important;
}
[data-section="organization"] .section-title__badge {
  color: #f59e0b !important;
}
[data-section="recruitment"] .section-title__badge {
  color: #10b981 !important;
}
[data-section="notifications"] .section-title__badge {
  color: #ef4444 !important;
}

.overview-stat strong,
.org-summary__card strong,
.rule-card__head strong,
.matching-form .slider-inline strong,
.weight-row strong {
  color: #1c6f8f !important;
}

.overview-stat span,
.section-title p,
.save-tip,
.weight-panel__head span,
.org-panel__head span,
.switch-row span,
.rule-card small {
  color: #6b7f8d;
}

.settings-nav {
  background: #f9fbfc;
  border-color: #e3edf3;
  box-shadow:
    0 12px 30px rgba(15, 23, 42, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.settings-nav__item {
  background: #ffffff;
  color: #334a5a;
  box-shadow: 0 6px 16px rgba(15, 23, 42, 0.03);
}

.settings-nav__item:hover {
  background: #f4f8fb;
  color: #46748c;
  box-shadow: 0 10px 22px rgba(15, 23, 42, 0.05);
}

.settings-nav__item.active {
  color: #2c6f8b;
  background: #edf6fa;
  box-shadow:
    inset 0 0 0 1px #d6e7ef,
    0 10px 24px rgba(15, 23, 42, 0.05);
}

.settings-nav__item.active::before {
  content: none;
}

.settings-nav__item:nth-child(2) .el-icon {
  color: #3b82f6;
}
.settings-nav__item:nth-child(3) .el-icon {
  color: #06b6d4;
}
.settings-nav__item:nth-child(4) .el-icon {
  color: #8b5cf6;
}
.settings-nav__item:nth-child(5) .el-icon {
  color: #10b981;
}
.settings-nav__item:nth-child(6) .el-icon {
  color: #f59e0b;
}
.settings-nav__item:nth-child(7) .el-icon {
  color: #ef4444;
}

.switch-inline,
.switch-row,
.rule-card,
.level-card,
:deep(.dept-item__row),
.org-panel__head,
.action-bar {
  background: #ffffff;
  border-color: #e3edf3;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.04);
}

.matching-form > .form-grid--two:first-of-type .el-form-item:first-child,
.matching-form > .form-grid--two:first-of-type .el-form-item:nth-child(2),
.matching-form > .form-grid--two:nth-of-type(2) .el-form-item,
.discovery-form .rule-card {
  background: #fbfdfe;
  border-color: #e3edf3;
  box-shadow: 0 8px 22px rgba(15, 23, 42, 0.04);
}

.matching-form :deep(.el-segmented),
.discovery-form :deep(.el-select__wrapper),
.matching-form > .form-grid--two:nth-of-type(2) :deep(.el-select__wrapper) {
  background: #f8fbfd !important;
  box-shadow: 0 0 0 1px #dce8ef inset !important;
}

.matching-form :deep(.el-segmented__item.is-active) {
  background: #ffffff !important;
  color: #2c6f8b !important;
  box-shadow:
    inset 0 0 0 1px #d5e5ed,
    0 4px 12px rgba(15, 23, 42, 0.05) !important;
}

.discovery-form :deep(.el-select__wrapper:hover),
.discovery-form :deep(.el-select__wrapper.is-focused) {
  transform: none;
  background: #ffffff !important;
  box-shadow:
    0 0 0 1px #c7dce7 inset,
    0 8px 18px rgba(15, 23, 42, 0.05) !important;
}

.discovery-form :deep(.el-tag),
.management-page :deep(.el-tag) {
  color: #5c7280 !important;
  background: #f3f7fa !important;
  border: 1px solid #dfe8ee !important;
  box-shadow: none !important;
}

.discovery-form :deep(.el-tag .el-tag__close),
.management-page :deep(.el-tag .el-tag__close) {
  color: #7e94a1 !important;
  background: #ffffff !important;
}

[data-section="discovery"] :deep(.el-alert) {
  background: #f7fafc !important;
  border-color: #e3edf3 !important;
  color: #5f7482;
}

:global(.discovery-select-dropdown) {
  border-color: #e3edf3 !important;
  background: #ffffff !important;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.08) !important;
}

:global(.discovery-select-dropdown .el-select-dropdown__item:hover),
:global(.discovery-select-dropdown .el-select-dropdown__item.hover),
:global(.discovery-select-dropdown .el-select-dropdown__item.is-selected) {
  background: #f3f8fb !important;
  color: #2c6f8b !important;
}

:deep(.el-button--primary),
.profile-generate-button.el-button,
.action-save-button.el-button {
  background: linear-gradient(180deg, #3b8fb0 0%, #317e9d 100%) !important;
  box-shadow: 0 10px 22px rgba(49, 126, 157, 0.22) !important;
}

:deep(.el-button--primary:hover),
.profile-generate-button.el-button:hover,
.action-save-button.el-button:hover {
  background: linear-gradient(180deg, #347e9d 0%, #2d708c 100%) !important;
  box-shadow: 0 14px 28px rgba(49, 126, 157, 0.26) !important;
}

/* 整体缩一档：降低字号、框体和留白 */
.settings-shell {
  grid-template-columns: 204px minmax(0, 1fr);
  gap: 16px;
}

.settings-nav {
  padding: 12px;
  gap: 8px;
  border-radius: 16px !important;
}

.settings-nav__title {
  padding: 4px 6px 10px;
  font-size: 13px;
}

.settings-nav__item {
  min-height: 52px;
  padding: 0 16px;
  gap: 12px;
  font-size: 15px;
  border-radius: 12px !important;
}

.settings-nav__item .el-icon {
  width: 18px;
  height: 18px;
  font-size: 18px;
}

:deep(.page-header__content) {
  padding: 22px 24px 18px;
}

:deep(.page-header__title) {
  font-size: 24px;
  font-weight: 800;
}

:deep(.page-header__subtitle) {
  font-size: 12.5px;
  line-height: 1.7;
}

:deep(.page-header > .page-header__stats) {
  margin: 0 16px 16px;
  padding: 12px;
}

.overview-stat__icon {
  width: 36px;
  height: 36px;
  font-size: 15px;
}

.overview-stat strong,
.org-summary__card strong {
  font-size: 18px;
}

.overview-stat span,
.org-summary__card span {
  font-size: 11.5px;
}

.settings-section {
  padding: 20px 22px;
}

.settings-section__head {
  margin-bottom: 16px;
  padding-bottom: 12px;
}

.section-title {
  gap: 10px;
}

.section-title__badge {
  width: 34px !important;
  height: 34px !important;
  border-radius: 9px !important;
  font-size: 12px !important;
}

.section-title h3 {
  font-size: 15px;
  margin-bottom: 4px;
}

.section-title p {
  font-size: 11.5px;
}

.section-state,
.save-tip,
.weight-panel__head span,
.org-panel__head span,
.level-pill,
:deep(.dept-item__badge) {
  min-height: 30px;
  font-size: 11.5px;
  padding: 0 12px;
}

.switch-inline {
  min-height: 38px;
  padding: 0 14px;
}

.switch-inline span {
  font-size: 12px;
}

.settings-form,
.matching-form,
.recruitment-form,
.discovery-form {
  padding: 18px;
  border-radius: 16px !important;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item__label) {
  font-size: 12px !important;
  padding-bottom: 6px !important;
}

:deep(.el-button) {
  min-height: 38px !important;
  padding: 0 18px !important;
  font-size: 12.5px !important;
}

:deep(.el-button--small),
:deep(.el-button.is-text) {
  min-height: 30px !important;
  padding: 0 12px !important;
  font-size: 12px !important;
}

.matching-form > .form-grid--two:first-of-type .el-form-item:first-child,
.matching-form > .form-grid--two:first-of-type .el-form-item:nth-child(2),
.matching-form > .form-grid--two:nth-of-type(2) .el-form-item,
.recruitment-form > .form-grid--three .el-form-item {
  padding: 14px 16px 12px;
  border-radius: 16px;
}

.matching-form .slider-inline strong {
  min-width: 64px;
  font-size: 20px;
}

.matching-form :deep(.el-segmented__item) {
  min-height: 36px;
  font-size: 12.5px !important;
}

.recruitment-form :deep(.el-input__wrapper),
.recruitment-form :deep(.el-select__wrapper),
.recruitment-form :deep(.el-input-number),
.discovery-form :deep(.el-select__wrapper),
.matching-form > .form-grid--two:nth-of-type(2) :deep(.el-select__wrapper) {
  min-height: 46px !important;
  border-radius: 14px !important;
}

.discovery-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.discovery-form :deep(.el-form-item__label) {
  font-size: 12px !important;
}

.discovery-form :deep(.el-tag),
.management-page :deep(.el-tag) {
  min-height: 30px !important;
  padding: 0 10px !important;
  font-size: 12.5px !important;
}

.discovery-form .rule-grid {
  gap: 16px;
}

.discovery-form .rule-card,
.rule-card {
  min-height: 104px;
  padding: 16px;
  border-radius: 14px !important;
}

.rule-card__head strong {
  font-size: 20px !important;
}

.weight-panel {
  padding: 18px;
  border-radius: 14px !important;
}

.weight-panel__head h4,
.org-panel__head h4 {
  font-size: 14px;
}

.weight-row {
  grid-template-columns: 112px minmax(0, 1fr) 56px;
  gap: 14px;
  min-height: 44px;
  padding: 6px 10px;
}

.weight-row__label {
  font-size: 12.5px;
}

.weight-row strong {
  font-size: 16px;
}

.org-summary {
  gap: 14px;
  margin-bottom: 18px;
}

.org-panel__head {
  padding: 14px 16px;
}

.dept-list,
.level-list {
  padding: 14px;
}

.level-card {
  grid-template-columns: 42px 96px minmax(0, 1fr) 118px auto;
  gap: 10px;
  padding: 12px;
}

.level-card__index,
:deep(.dept-item__level) {
  min-height: 36px;
  font-size: 11.5px;
}

.notification-row {
  min-height: 60px;
  padding: 12px 16px;
}

.notification-row strong {
  font-size: 13px;
}

.notification-row span {
  font-size: 11.5px;
}

.notification-row__icon {
  width: 30px;
  height: 30px;
  border-radius: 10px;
}

.notification-row__icon .el-icon {
  font-size: 15px;
}

.profile-generated-bar {
  padding: 16px 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fcfd 100%);
  border: 1px solid #e3edf2;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.04);
}

.profile-generated-bar strong {
  margin-bottom: 5px;
  color: #21485b;
  font-size: 16px;
  font-weight: 800;
}

.profile-generated-bar p {
  color: #708392;
  font-size: 12px;
}

.profile-generated-bar__actions .el-button {
  background: rgba(255, 255, 255, 0.92);
  border-color: #dde8ee;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04);
}

.profile-graph-panel {
  margin-top: 18px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 12px 26px rgba(15, 23, 42, 0.04);
}

.profile-graph-panel__head {
  margin-bottom: 14px;
}

.profile-graph-panel__head h4 {
  font-size: 18px;
  font-weight: 800;
  color: #24495b;
}

.profile-graph-panel__head p {
  color: #718392;
  font-size: 12px;
}

.profile-graph {
  min-height: 460px;
  border-radius: 16px;
  background: linear-gradient(180deg, #fdfefe 0%, #f7fbfc 100%);
  border: 1px solid #ebf2f5;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.profile-graph__lines line {
  stroke: rgba(92, 148, 167, 0.16);
  stroke-width: 0.22;
  stroke-dasharray: 2 1.5;
}

.profile-graph__center {
  box-shadow:
    0 10px 24px rgba(15, 23, 42, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  width: 196px;
  min-height: 136px;
  gap: 6px;
  padding: 18px;
  border-radius: 22px;
  background: linear-gradient(135deg, #19879d 0%, #2aa4b7 100%);
}

.profile-graph__center span,
.profile-graph__center em {
  font-size: 12px;
}

.profile-graph__center strong {
  max-width: 156px;
  font-size: 20px;
}

.profile-graph-node {
  box-shadow:
    0 10px 24px rgba(15, 23, 42, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  width: 214px;
  min-height: 84px;
  gap: 6px;
  padding: 14px 16px;
  border-radius: 16px;
  border: 1px solid #e5edf1;
  background: linear-gradient(180deg, #ffffff 0%, #f9fcfd 100%);
}

.profile-graph-node span {
  color: #8798a5;
  font-size: 11.5px;
  letter-spacing: 0.04em;
}

.profile-graph-node strong {
  color: #5a97ad;
  font-size: 11.5px;
  font-weight: 800;
}

.profile-graph-node--teal {
  background: linear-gradient(180deg, #ffffff 0%, #f4fbfb 100%);
  border-color: rgba(39, 166, 179, 0.18);
}

.profile-graph-node--cyan {
  background: linear-gradient(180deg, #ffffff 0%, #f3f9fc 100%);
  border-color: rgba(93, 173, 214, 0.16);
}

.profile-graph-node--green {
  background: linear-gradient(180deg, #ffffff 0%, #f4faf7 100%);
  border-color: rgba(89, 176, 142, 0.16);
}

.profile-graph-node--amber {
  background: linear-gradient(180deg, #ffffff 0%, #fcfaf2 100%);
  border-color: rgba(214, 174, 88, 0.16);
}

.profile-graph-node--slate {
  width: 332px;
  min-height: 96px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
  border-color: rgba(148, 163, 184, 0.16);
}

.section-actions--organization {
  align-items: center;
  gap: 12px;
}

.org-view-switch {
  display: grid;
  grid-template-columns: repeat(2, minmax(148px, 1fr));
  gap: 10px;
  min-width: 320px;
}

.org-view-switch__item {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 56px;
  padding: 10px 14px;
  border: 1px solid #dde8ee;
  border-radius: 16px;
  background: linear-gradient(180deg, #ffffff 0%, #f8fbfd 100%);
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04);
  color: #365060;
  cursor: pointer;
  transition: all 0.24s ease;
}

.org-view-switch__item:hover {
  transform: translateY(-2px);
  border-color: #cbdde6;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.06);
}

.org-view-switch__item.active {
  border-color: rgba(14, 130, 151, 0.24);
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.08) 0%,
    rgba(34, 184, 199, 0.08) 100%
  );
  box-shadow: 0 12px 26px rgba(14, 130, 151, 0.1);
}

.org-view-switch__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 12px;
  background: #eef5f8;
  color: #5d8ea8;
  flex-shrink: 0;
}

.org-view-switch__item.active .org-view-switch__icon {
  background: #ffffff;
  color: #0e8297;
}

.org-view-switch__copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
  text-align: left;
}

.org-view-switch__copy strong {
  color: #21495b;
  font-size: 13px;
  font-weight: 800;
  line-height: 1.2;
}

.org-view-switch__copy span {
  color: #7b8f9d;
  font-size: 11.5px;
  line-height: 1.2;
}

.org-view-switch__item.active .org-view-switch__copy strong {
  color: #0e8297;
}

.org-save-button.el-button {
  min-width: 156px !important;
}

.org-view-shell {
  display: block;
}

.org-panel--single {
  width: 100%;
}

.org-panel__head-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.org-panel__head-copy p {
  margin: 0;
  color: #728493;
  font-size: 12px;
  line-height: 1.6;
}

.org-panel__head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.org-inline-action.el-button,
:deep(.org-inline-action.el-button) {
  min-height: 36px !important;
  padding: 0 16px !important;
  border-radius: 999px !important;
  border: 1px solid #d8e6ee !important;
  background: linear-gradient(180deg, #ffffff 0%, #f7fbfd 100%) !important;
  color: #236278 !important;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04) !important;
}

.org-inline-action:hover,
:deep(.org-inline-action.el-button:hover) {
  border-color: #bfd7e2 !important;
  color: #0e8297 !important;
  background: #ffffff !important;
}

.action-bar {
  min-height: 58px;
  padding: 10px 16px;
  border-radius: 14px !important;
}

@media (max-width: 760px) {
  .matching-form {
    padding: 22px;
  }

  .matching-form > .form-grid--two:first-of-type,
  .matching-form > .form-grid--two:nth-of-type(2) {
    gap: 16px;
  }

  .matching-form > .form-grid--two:first-of-type .el-form-item:first-child,
  .matching-form > .form-grid--two:first-of-type .el-form-item:nth-child(2),
  .matching-form > .form-grid--two:nth-of-type(2) .el-form-item {
    padding: 16px 16px 14px;
    border-radius: 18px;
  }

  .matching-form .slider-inline {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .matching-form .slider-inline strong {
    min-width: 0;
    font-size: 24px;
    text-align: left;
  }
}

@media (max-width: 1200px) {
  .overview-card {
    grid-template-columns: 1fr;
    padding: 32px 28px 28px;
  }

  .overview-card__stats {
    grid-column: auto;
  }

  .settings-shell {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .settings-nav {
    top: 80px;
    position: static;
    flex-direction: row;
    flex-wrap: wrap;
    padding: 18px 14px;
  }

  .settings-nav__title {
    width: 100%;
  }

  .settings-nav__item {
    flex: 1;
    min-width: 140px;
  }

  .settings-nav__item.active::before {
    left: 0;
    top: 0;
    height: 4px;
    width: 100%;
    border-radius: 4px 4px 0 0;
    background: linear-gradient(
      90deg,
      var(--mgmt-primary) 0%,
      var(--mgmt-primary-6) 50%,
      var(--mgmt-primary-5) 100%
    );
    transform: translateY(0);
    box-shadow: none;
  }

  .org-summary {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .org-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 900px) {
  .form-grid--three,
  .rule-grid,
  .profile-source-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .level-card {
    grid-template-columns: 50px 120px minmax(0, 1fr);
  }

  .level-card__actions {
    grid-column: 1 / -1;
    flex-direction: row;
    justify-content: flex-end;
  }
}

@media (max-width: 760px) {
  .overview-card {
    padding: 28px 20px 24px;
  }

  .overview-card__copy h2 {
    font-size: 22px;
  }

  .overview-card__stats,
  .form-grid--two,
  .form-grid--three,
  .rule-grid,
  .org-summary {
    grid-template-columns: 1fr;
  }

  .settings-section {
    padding: 26px 20px;
  }

  .section-title {
    gap: 14px;
  }

  .section-title__badge {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    font-size: 13px;
  }

  .section-title h3 {
    font-size: 19px;
  }

  .settings-section__head,
  .profile-generator__intro,
  .profile-generated-bar,
  .switch-row,
  .notification-row,
  .action-bar {
    align-items: flex-start;
    flex-direction: column;
  }

  .section-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .section-actions--organization {
    align-items: stretch;
  }

  .org-view-switch {
    min-width: 100%;
    grid-template-columns: 1fr;
  }

  .org-panel__head-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .weight-row,
  .level-card {
    grid-template-columns: 1fr;
  }

  .action-bar {
    min-height: auto;
    padding: 20px;
    gap: 16px;
  }

  .action-bar__actions {
    width: 100%;
    flex-direction: column;
  }

  .profile-source-grid {
    grid-template-columns: 1fr;
  }

  .profile-generated-bar__actions {
    width: 100%;
    justify-content: flex-start;
  }

  .profile-graph-panel__head {
    align-items: flex-start;
    flex-direction: column;
  }

  .profile-graph {
    min-height: auto;
    display: flex;
    flex-direction: column;
    gap: 14px;
    padding: 16px;
  }

  .profile-graph__lines {
    display: none;
  }

  .profile-graph__center,
  .profile-graph-node {
    position: static;
    width: 100%;
    min-height: auto;
    transform: none;
  }

  .profile-graph__center strong {
    max-width: 100%;
  }

  .action-bar__actions .el-button {
    width: 100%;
  }
}

:deep(.dept-item + .dept-item) {
  margin-top: 12px;
}

:deep(.dept-item__row) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: var(--mgmt-radius-md);
  background: linear-gradient(180deg, #fafdff 0%, #ffffff 100%);
  border: 1px solid var(--mgmt-border);
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  box-shadow: var(--mgmt-shadow-sm);
}

:deep(.dept-item__row:hover) {
  border-color: rgba(14, 130, 151, 0.25);
  box-shadow: var(--mgmt-shadow-md);
  transform: translateY(-2px);
}

:deep(.dept-item__row::before) {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(
    180deg,
    var(--mgmt-primary) 0%,
    var(--mgmt-primary-6) 100%
  );
  opacity: 0;
  transition: opacity 0.25s ease;
}

:deep(.dept-item__row:hover::before) {
  opacity: 1;
}

:deep(.dept-item__level) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 14px;
  background: linear-gradient(
    135deg,
    rgba(14, 130, 151, 0.1) 0%,
    rgba(34, 184, 199, 0.08) 100%
  );
  color: var(--mgmt-primary);
  font-size: 12.5px;
  font-weight: 800;
  flex-shrink: 0;
  font-family: "SF Mono", "Consolas", monospace;
}

:deep(.dept-item__icon) {
  color: var(--mgmt-text-4);
  flex-shrink: 0;
}

:deep(.dept-item__name) {
  flex: 1 1 180px;
  font-weight: 600;
  color: var(--mgmt-text-2);
}

:deep(.dept-item__owner) {
  flex: 0 0 140px;
}

:deep(.dept-item__actions) {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

:deep(.dept-item__badge) {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 32px;
  padding: 0 16px;
  border-radius: 999px;
  background: linear-gradient(135deg, #fff7ed 0%, #fffbeb 100%);
  border: 1px solid rgba(245, 158, 11, 0.22);
  color: #d97706;
  font-size: 12.5px;
  font-weight: 700;
  box-shadow: 0 4px 10px rgba(245, 158, 11, 0.06);
}

:deep(.dept-item--default .dept-item__row) {
  border-color: rgba(245, 158, 11, 0.28);
  background: linear-gradient(135deg, #fffbeb 0%, #fffaf2 100%);
  box-shadow:
    var(--mgmt-shadow-md),
    0 0 0 3px rgba(245, 158, 11, 0.06);
}

:deep(.dept-item--default .dept-item__row::before) {
  opacity: 1;
  background: linear-gradient(180deg, var(--mgmt-primary-4) 0%, #f97316 100%);
}

@media (max-width: 760px) {
  :deep(.dept-item__row) {
    flex-wrap: wrap;
  }

  :deep(.dept-item__name),
  :deep(.dept-item__owner) {
    flex: 1 1 100%;
  }
}

.level-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 14px 16px;
}

.level-card__top {
  display: grid;
  grid-template-columns: 46px minmax(180px, 220px) minmax(0, 1fr);
  gap: 12px;
  align-items: center;
}

.level-card__body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 180px;
  gap: 12px;
  align-items: start;
}

.level-card__index {
  width: 46px;
  min-height: 40px;
}

.level-card__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.level-card__code :deep(.el-input__wrapper),
.level-card__standard :deep(.el-select__wrapper) {
  min-height: 44px !important;
  border-radius: 14px !important;
}

.level-card__requirement :deep(.el-textarea__inner) {
  min-height: 84px !important;
  padding-top: 12px;
  line-height: 1.7;
  border-radius: 14px !important;
}

.level-card__standard {
  align-self: stretch;
}

.level-card__standard :deep(.el-select__wrapper) {
  width: 100%;
}

.level-pill {
  min-width: 72px;
  justify-content: center;
}

@media (max-width: 1180px) {
  .level-card__top,
  .level-card__body {
    grid-template-columns: 1fr;
  }

  .level-card__top {
    align-items: start;
  }

  .level-card__index {
    width: 40px;
  }

  .level-card__actions {
    justify-content: flex-start;
  }
}

.level-card {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 16px 18px 18px;
  border-radius: 18px !important;
  background: #ffffff;
  border: 1px solid #e4edf2;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.04);
}

.level-card__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.level-card__identity {
  display: grid;
  grid-template-columns: 44px minmax(0, 1fr);
  gap: 12px;
  align-items: center;
  min-width: 0;
  flex: 1;
}

.level-card__field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.level-card__field-label {
  color: #7a8c99;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.06em;
}

.level-card__index {
  width: 44px;
  min-height: 44px;
  border-radius: 14px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 12px;
  font-weight: 800;
}

.level-card__code :deep(.el-input__wrapper),
.level-card__standard :deep(.el-select__wrapper) {
  min-height: 44px !important;
  border-radius: 14px !important;
  background: #f8fbfd !important;
  box-shadow: inset 0 0 0 1px #dde8ee !important;
}

.level-card__body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 192px;
  gap: 14px;
  align-items: start;
}

.level-card__requirement :deep(.el-textarea__inner) {
  min-height: 98px !important;
  border-radius: 16px !important;
  background: #f8fbfd;
  border-color: #dfe8ee;
  line-height: 1.7;
}

.level-card__standard {
  align-self: stretch;
}

.level-card__standard :deep(.el-select__wrapper) {
  width: 100%;
}

.level-card__meta {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.level-card__delete.el-button {
  min-height: 34px !important;
  padding: 0 12px !important;
  border-radius: 999px !important;
  background: rgba(239, 68, 68, 0.08) !important;
  border: 1px solid rgba(239, 68, 68, 0.18) !important;
  color: #dc2626 !important;
}

.level-card__delete:hover {
  background: rgba(239, 68, 68, 0.12) !important;
}

.level-pill {
  min-height: 34px;
  padding: 0 14px;
  background: linear-gradient(135deg, #eefcf7 0%, #f8fffd 100%);
  border-color: #cdebdc;
  color: #0f766e;
}

.level-pill.incomplete {
  background: linear-gradient(135deg, #fff7ed 0%, #fffbeb 100%);
  border-color: rgba(245, 158, 11, 0.22);
  color: #d97706;
}

@media (max-width: 1180px) {
  .level-card__top {
    flex-direction: column;
  }

  .level-card__identity {
    width: 100%;
  }

  .level-card__body {
    grid-template-columns: 1fr;
  }

  .level-card__meta {
    justify-content: flex-start;
  }
}

@media (max-width: 760px) {
  .level-card {
    padding: 14px;
  }

  .level-card__identity {
    grid-template-columns: 38px minmax(0, 1fr);
  }

  .level-card__index {
    width: 38px;
    min-height: 38px;
  }

  .level-card__body {
    gap: 10px;
  }
}

.org-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.org-toolbar__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  flex-wrap: wrap;
}

.org-toolbar__meta {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-height: 38px;
  padding: 0 14px;
  border-radius: 999px;
  background: #f4f8fa;
  border: 1px solid #e2ebf0;
  color: #708391;
  font-size: 12px;
  font-weight: 600;
}

.org-tabs {
  display: inline-grid;
  grid-template-columns: repeat(2, minmax(180px, 1fr));
  gap: 8px;
  padding: 6px;
  border-radius: 20px;
  background: linear-gradient(180deg, #f7fafc 0%, #f2f7f9 100%);
  border: 1px solid #e2ebf0;
}

.org-tab {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 62px;
  padding: 10px 14px;
  border: 1px solid transparent;
  border-radius: 16px;
  background: transparent;
  color: #3b5463;
  cursor: pointer;
  transition: all 0.22s ease;
}

.org-tab:hover {
  background: rgba(255, 255, 255, 0.72);
}

.org-tab.active {
  background: #ffffff;
  border-color: #d9e8ef;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.05);
}

.org-tab__icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: #eaf2f6;
  color: #5d8ea8;
  flex-shrink: 0;
}

.org-tab.active .org-tab__icon {
  background: linear-gradient(135deg, #eef8fb 0%, #f3fcfb 100%);
  color: #0e8297;
}

.org-tab__copy {
  display: flex;
  flex-direction: column;
  gap: 3px;
  text-align: left;
}

.org-tab__copy strong {
  color: #213f50;
  font-size: 13.5px;
  font-weight: 800;
  line-height: 1.2;
}

.org-tab__copy span {
  color: #7b8d99;
  font-size: 11.5px;
  line-height: 1.2;
}

.org-tab.active .org-tab__copy strong {
  color: #0e8297;
}

.org-save-button.el-button,
:deep(.org-save-button.el-button) {
  min-height: 40px !important;
  padding: 0 18px !important;
  border-radius: 999px !important;
  background: linear-gradient(135deg, #1b8aa1 0%, #329fb3 100%) !important;
  border: none !important;
  box-shadow: 0 12px 24px rgba(27, 138, 161, 0.18) !important;
}

.org-kpis {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.org-kpi {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-height: 96px;
  padding: 16px 18px;
  border-radius: 18px;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.org-kpi strong {
  color: #204454;
  font-size: 22px;
  font-weight: 800;
  line-height: 1.2;
  word-break: break-word;
}

.org-kpi span {
  color: #738593;
  font-size: 12px;
  font-weight: 600;
}

.org-kpi--wide strong {
  font-size: 16px;
}

.org-workbench {
  border-radius: 24px;
  overflow: hidden;
  background: linear-gradient(180deg, #ffffff 0%, #f9fcfd 100%);
  border: 1px solid #e3edf2;
  box-shadow: 0 16px 34px rgba(15, 23, 42, 0.04);
}

.org-workbench__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
  padding: 22px 24px 18px;
  border-bottom: 1px solid #edf3f6;
  background: linear-gradient(180deg, #fbfdfe 0%, #ffffff 100%);
}

.org-workbench__copy h4 {
  margin: 0 0 6px;
  color: #203e4e;
  font-size: 18px;
  font-weight: 800;
}

.org-workbench__copy p {
  margin: 0;
  color: #738593;
  font-size: 12.5px;
  line-height: 1.7;
}

.org-workbench__actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.org-chip {
  display: inline-flex;
  align-items: center;
  min-height: 34px;
  padding: 0 12px;
  border-radius: 999px;
  background: #f3f8fa;
  border: 1px solid #e2ebf0;
  color: #5f7482;
  font-size: 11.5px;
  font-weight: 700;
}

.org-add-button.el-button,
:deep(.org-add-button.el-button) {
  min-height: 38px !important;
  padding: 0 16px !important;
  border-radius: 999px !important;
  border: 1px solid #d8e5ec !important;
  background: #ffffff !important;
  color: #25586c !important;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.04) !important;
}

.org-workbench__body {
  padding: 18px;
}

.org-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 220px;
  padding: 28px;
  border-radius: 18px;
  background: linear-gradient(180deg, #fbfdfe 0%, #f7fbfd 100%);
  border: 1px dashed #d6e4eb;
  color: #7f919d;
  text-align: center;
}

.org-empty p {
  margin: 0;
  font-size: 13px;
  line-height: 1.8;
}

.org-dept-list,
.org-level-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.org-dept-list :deep(.dept-item + .dept-item) {
  margin-top: 0;
}

.org-dept-list :deep(.dept-item__row) {
  gap: 10px;
  padding: 14px 16px;
  border-radius: 18px;
  background: #ffffff;
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.03);
}

.org-dept-list :deep(.dept-item__row:hover) {
  border-color: #d6e6ed;
  box-shadow: 0 12px 24px rgba(15, 23, 42, 0.05);
}

.org-dept-list :deep(.dept-item__row::before) {
  width: 3px;
  background: linear-gradient(180deg, #82aebf 0%, #0e8297 100%);
}

.org-dept-list :deep(.dept-item__level) {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 11.5px;
}

.org-dept-list :deep(.dept-item__icon) {
  color: #86a0ad;
}

.org-dept-list :deep(.dept-item__name .el-input__wrapper),
.org-dept-list :deep(.dept-item__owner .el-input__wrapper) {
  min-height: 42px;
  border-radius: 14px;
  background: #f8fbfd;
  box-shadow: inset 0 0 0 1px #dde8ee;
}

.org-dept-list :deep(.dept-item__badge) {
  min-height: 30px;
  padding: 0 12px;
  background: linear-gradient(135deg, #fff9ec 0%, #fffdf7 100%);
  border-color: #f4d79f;
  color: #c98913;
}

.org-dept-list :deep(.dept-item__actions) {
  gap: 8px;
}

.org-dept-list :deep(.dept-item__actions .el-button) {
  min-height: 30px;
  padding: 0 10px;
  border-radius: 999px;
  background: transparent;
}

.org-dept-item {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 18px;
  border-radius: 20px;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.org-dept-item__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.org-dept-item__identity {
  display: grid;
  grid-template-columns: 42px minmax(0, 1fr);
  gap: 12px;
  align-items: center;
  min-width: 0;
  flex: 1;
}

.org-dept-item__index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 11.5px;
  font-weight: 800;
  font-family: "SF Mono", "Consolas", monospace;
}

.org-dept-item__field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.org-dept-item__label {
  color: #7a8c99;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.05em;
}

.org-dept-item__meta {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.org-dept-item__body {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.org-dept-item__input :deep(.el-input__wrapper) {
  min-height: 46px !important;
  border-radius: 14px !important;
  background: #f8fbfd !important;
  box-shadow: 0 0 0 1px #dce8ef inset !important;
  transition:
    box-shadow 0.22s ease,
    transform 0.22s ease !important;
}

.org-dept-item__input :deep(.el-input__wrapper:hover) {
  box-shadow:
    0 0 0 1px #c7dce7 inset,
    0 8px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-dept-item__input :deep(.el-input__wrapper.is-focus) {
  box-shadow:
    0 0 0 1px #bfd7e3 inset,
    0 10px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-dept-item__badge {
  display: inline-flex;
  align-items: center;
  min-height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #eefcf7 0%, #f8fffd 100%);
  border: 1px solid #caeadb;
  color: #13795b;
  font-size: 11.5px;
  font-weight: 700;
}

.org-dept-item__action.el-button,
:deep(.org-dept-item__action.el-button) {
  min-height: 30px !important;
  padding: 0 10px !important;
  border-radius: 999px !important;
  color: #167a8e !important;
}

.org-dept-item__delete.el-button,
:deep(.org-dept-item__delete.el-button) {
  min-height: 30px !important;
  padding: 0 10px !important;
  border-radius: 999px !important;
  color: #c76868 !important;
}

.org-dept-item__action:hover,
.org-dept-item__delete:hover {
  background: transparent !important;
}

@media (max-width: 1180px) {
  .org-dept-item__top {
    flex-direction: column;
  }

  .org-dept-item__body {
    grid-template-columns: 1fr;
  }

  .org-dept-item__meta {
    justify-content: flex-start;
  }
}

@media (max-width: 760px) {
  .org-dept-item {
    padding: 16px;
  }

  .org-dept-item__identity {
    grid-template-columns: 38px minmax(0, 1fr);
  }

  .org-dept-item__index {
    width: 38px;
    height: 38px;
  }
}

.org-level-item {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding: 18px;
  border-radius: 20px;
  background: linear-gradient(180deg, #ffffff 0%, #fbfdfe 100%);
  border: 1px solid #e4edf2;
  box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
}

.org-level-item__top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.org-level-item__identity {
  display: grid;
  grid-template-columns: 42px minmax(0, 240px);
  gap: 12px;
  align-items: center;
  min-width: 0;
  flex: 1;
}

.org-level-item__index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: #eef5f8;
  color: #5d8ea8;
  font-size: 11.5px;
  font-weight: 800;
  font-family: "SF Mono", "Consolas", monospace;
}

.org-level-item__field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.org-level-item__label {
  color: #7a8c99;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.05em;
}

.org-level-item__meta {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

.org-level-item__body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 190px;
  gap: 14px;
  align-items: start;
}

.org-level-item__code :deep(.el-input__wrapper),
.org-level-item__standard :deep(.el-select__wrapper) {
  min-height: 46px !important;
  border-radius: 14px !important;
  background: #f8fbfd !important;
  box-shadow: 0 0 0 1px #dce8ef inset !important;
  transition:
    box-shadow 0.22s ease,
    transform 0.22s ease !important;
}

.org-level-item__code :deep(.el-input__wrapper:hover),
.org-level-item__standard :deep(.el-select__wrapper:hover) {
  box-shadow:
    0 0 0 1px #c7dce7 inset,
    0 8px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-level-item__code :deep(.el-input__wrapper.is-focus),
.org-level-item__standard :deep(.el-select__wrapper.is-focused) {
  box-shadow:
    0 0 0 1px #bfd7e3 inset,
    0 10px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-level-item__requirement :deep(.el-textarea__inner) {
  min-height: 104px !important;
  border-radius: 16px !important;
  background: #f8fbfd !important;
  box-shadow: 0 0 0 1px #dce8ef inset !important;
  line-height: 1.75;
  transition:
    box-shadow 0.22s ease,
    transform 0.22s ease !important;
}

.org-level-item__requirement :deep(.el-textarea__inner:hover) {
  box-shadow:
    0 0 0 1px #c7dce7 inset,
    0 8px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-level-item__requirement :deep(.el-textarea__inner:focus) {
  box-shadow:
    0 0 0 1px #bfd7e3 inset,
    0 10px 18px rgba(15, 23, 42, 0.05) !important;
}

.org-level-item__standard :deep(.el-select__wrapper) {
  width: 100%;
}

.org-level-item__delete.el-button,
:deep(.org-level-item__delete.el-button) {
  min-height: 30px !important;
  padding: 0 6px !important;
  color: #c76868 !important;
}

.org-level-item__delete:hover,
:deep(.org-level-item__delete.el-button:hover) {
  color: #b42318 !important;
  background: transparent !important;
}

.org-level-item .level-pill {
  min-height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  background: linear-gradient(135deg, #eefcf7 0%, #f8fffd 100%);
  border: 1px solid #caeadb;
  color: #13795b;
  font-size: 11.5px;
  font-weight: 700;
  box-shadow: none;
}

.org-level-item .level-pill.incomplete {
  background: linear-gradient(135deg, #fff7ed 0%, #fffdf7 100%);
  border-color: #f2d39b;
  color: #c98512;
}

@media (max-width: 1180px) {
  .org-toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .org-toolbar__actions {
    justify-content: flex-start;
  }

  .org-kpis {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .org-workbench__head,
  .org-level-item__top {
    flex-direction: column;
  }

  .org-workbench__actions,
  .org-level-item__meta {
    justify-content: flex-start;
  }

  .org-level-item__body {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .org-tabs,
  .org-kpis {
    grid-template-columns: 1fr;
  }

  .org-tab {
    min-height: 56px;
  }

  .org-workbench__head,
  .org-workbench__body {
    padding-left: 16px;
    padding-right: 16px;
  }

  .org-level-item {
    padding: 16px;
  }

  .org-level-item__identity {
    grid-template-columns: 1fr;
  }

  .org-level-item__index {
    width: 38px;
    height: 38px;
  }

  .org-dept-list :deep(.dept-item__row) {
    padding: 12px 14px;
  }
}

.org-create-dialog :deep(.el-dialog) {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(15, 23, 42, 0.12);
}

.org-create-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 22px 24px 14px;
  border-bottom: 1px solid #edf3f6;
  background: linear-gradient(180deg, #fbfdfe 0%, #ffffff 100%);
}

.org-create-dialog :deep(.el-dialog__title) {
  color: #203e4e;
  font-size: 18px;
  font-weight: 800;
}

.org-create-dialog :deep(.el-dialog__body) {
  padding: 20px 24px 8px;
}

.org-create-dialog :deep(.el-dialog__footer) {
  padding: 0 24px 22px;
}

.org-create-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.org-create-form__field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.org-create-form__label {
  color: #6f8391;
  font-size: 12px;
  font-weight: 700;
}

.org-create-form :deep(.el-input__wrapper),
.org-create-form :deep(.el-textarea__inner),
.org-create-form :deep(.el-select__wrapper) {
  border-radius: 16px !important;
  background: #f8fbfd !important;
  box-shadow: inset 0 0 0 1px #dde8ee !important;
}

.org-create-form :deep(.el-input__wrapper),
.org-create-form :deep(.el-select__wrapper) {
  min-height: 46px !important;
}

.org-create-form :deep(.el-textarea__inner) {
  line-height: 1.7;
}

.org-create-form__check {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-height: 42px;
  padding: 0 14px;
  border-radius: 14px;
  background: #f5f9fb;
  border: 1px solid #e2ebf0;
  color: #476171;
  font-size: 12.5px;
  font-weight: 600;
}

.org-create-form__check input {
  width: 14px;
  height: 14px;
  accent-color: #1b8aa1;
}

.org-create-form__footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 760px) {
  .org-create-dialog :deep(.el-dialog) {
    width: calc(100vw - 24px) !important;
    margin-top: 6vh !important;
  }

  .org-create-dialog :deep(.el-dialog__header),
  .org-create-dialog :deep(.el-dialog__body),
  .org-create-dialog :deep(.el-dialog__footer) {
    padding-left: 16px;
    padding-right: 16px;
  }
}
</style>
