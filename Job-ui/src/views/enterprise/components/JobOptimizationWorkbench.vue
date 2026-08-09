<template>
  <div class="jobs-topbar" style="margin:32px 0 16px">
    <div class="jobs-topbar__info">
      <h1>AI岗位优化</h1>
      <span class="jobs-topbar__count">选择左侧岗位，AI 自动优化岗位描述与技能</span>
    </div>
  </div>
  <div class="opt-layout" style="margin-top:0">
      <!-- ============ 左侧：输入区 ============ -->
      <div class="opt-panel opt-panel--input">
        <div class="opt-panel__bar opt-panel__bar--input">
          <span class="opt-panel__bar-title"><el-icon><EditPen /></el-icon> 岗位信息输入</span>
          <span class="opt-panel__bar-tip">选择或新建，AI 为你生成能力标准</span>
        </div>

        <div class="opt-panel__body" :class="{ 'opt-panel__body--flex': inputMode === 'existing' }">
          <el-segmented v-model="inputMode" :options="modeOptions" block class="opt-seg">
            <template #default="{ item }">
              <span class="opt-seg__item">
                <el-icon><component :is="item.icon" /></el-icon>
                {{ item.label }}
              </span>
            </template>
          </el-segmented>

          <!-- 已有岗位：竖排岗位卡片 + 可滚动 -->
          <template v-if="inputMode === 'existing'">
            <label class="opt-field__label opt-field__label--list">
              <el-icon class="c-blue"><Briefcase /></el-icon> 选择要优化的岗位
              <span class="opt-list-count">{{ filteredJobs.length }} / {{ jobOptions.length }} 个</span>
            </label>

            <el-input v-model="jobKeyword" placeholder="搜索岗位名称 / 技能 / 关键词" clearable class="opt-search">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>

            <div class="opt-joblist">
              <div
                v-for="j in filteredJobs"
                :key="j.id"
                class="opt-jobcard"
                :class="{ 'is-active': String(selectedJobId) === String(j.id) }"
                @click="selectedJobId = String(j.id)"
              >
                <div class="opt-jobcard__top">
                  <strong class="opt-jobcard__name">{{ j.name }}</strong>
                  <span class="opt-jobcard__ver">{{ j.version }}</span>
                </div>
                <p class="opt-jobcard__intro">{{ j.intro }}</p>
                <div class="opt-jobcard__skills">
                  <span v-for="s in j.requiredSkills" :key="'r-' + s" class="opt-chip opt-chip--blue">{{ s }}</span>
                  <span v-for="s in j.preferredSkills" :key="'p-' + s" class="opt-chip opt-chip--teal">{{ s }}</span>
                </div>
                <el-icon v-if="selectedJobId === j.id" class="opt-jobcard__check"><CircleCheckFilled /></el-icon>
              </div>
              <el-empty v-if="!filteredJobs.length" :description="jobKeyword ? '未找到匹配岗位' : '暂无可优化岗位'" :image-size="80" />
            </div>
          </template>

          <!-- 新建岗位：岗位描述 + 业务需求 -->
          <template v-else>
            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-purple"><Document /></el-icon> 岗位描述</label>
              <el-input
                v-model="newJob.desc"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 8 }"
                placeholder="简要描述该岗位的定位、核心目标与业务场景。例如：面向企业后端团队，负责将大模型能力集成到业务系统。"
              />
              <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 岗位名称将由 AI 根据描述自动生成，生成后可在右侧编辑修改</p>
            </div>
            <div class="opt-field">
              <label class="opt-field__label"><el-icon class="c-teal"><MagicStick /></el-icon> 业务需求</label>
              <el-input
                v-model="newRequirement"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 8 }"
                placeholder="例如：希望岗位覆盖知识库与智能体开发能力。"
              />
            </div>
          </template>
        </div>

        <div class="opt-panel__foot">
          <span class="opt-hint"><el-icon><InfoFilled /></el-icon> AI 结果仅供参考，请编辑后使用</span>
          <el-button type="primary" size="large" round :loading="generating" @click="generate">
            <el-icon v-if="!generating"><MagicStick /></el-icon>
            {{ generating ? "AI 分析中..." : "生成优化方案" }}
          </el-button>
        </div>
      </div>

      <!-- ============ 右侧：需求输入 + 优化结果 ============ -->
      <div class="opt-panel opt-panel--output">
        <div class="opt-panel__bar opt-panel__bar--output">
          <span class="opt-panel__bar-title"><el-icon><MagicStick /></el-icon> AI 优化结果</span>
          <div v-if="result||currentJob" class="opt-panel__bar-ops">
            <el-button size="small" :type="editMode ? 'primary' : 'default'" round @click="editMode = !editMode">
              <el-icon><EditPen /></el-icon> {{ editMode ? "完成编辑" : "编辑" }}
            </el-button>
            <el-button v-if="result" size="small" round @click="copyResult"><el-icon><CopyDocument /></el-icon> 复制内容</el-button>
            <el-button v-if="result" size="small" round type="warning" @click="continueOptimize"><el-icon><Refresh /></el-icon> 继续优化</el-button>
          </div>
        </div>

        <!-- 版本历史 -->
        <div v-if="versionHistory.length > 0" class="opt-version-bar">
          <span class="opt-version-bar__label">优化历史：</span>
          <el-tag
            v-for="(v, i) in versionHistory"
            :key="i"
            :type="i === activeVersionIndex ? 'primary' : 'info'"
            class="opt-version-tag"
            @click="switchVersion(i)"
          >
            V{{ v.index }} {{ v.time }}
          </el-tag>
          <span class="opt-version-bar__count">共 {{ versionHistory.length }} 个版本</span>
        </div>

        <div class="opt-panel__body">
          <!-- 业务变化 / 优化需求（已有岗位模式）：置于结果之上 -->
          <div v-if="inputMode === 'existing'" class="opt-reqbox">
            <label class="opt-field__label"><el-icon class="c-teal"><MagicStick /></el-icon> 业务变化 / 优化需求</label>
            <el-input
              v-model="requirement"
              type="textarea"
              :autosize="{ minRows: 3, maxRows: 6 }"
              placeholder="例如：我们正在增加大模型应用能力，希望岗位覆盖知识库和智能体开发。"
              @keydown.enter.exact.prevent="generate"
            />
          </div>

          <el-skeleton v-if="generating" :rows="10" animated />

          <!-- ==== 已有岗位：优化前 / 优化后 对比 ==== -->
          <div v-else-if="result && compareMode" class="opt-result">
            <div class="opt-result__meta">
              <ConfidenceTag :value="result.confidence" />
              <span class="opt-src"><el-icon><Link /></el-icon> 参考：{{ result.sources.join(" · ") }}</span>
            </div>

            <div class="opt-cmp">
              <div class="opt-cmp__head">
                <div class="opt-cmp__head-cell opt-cmp__head-cell--before">优化前</div>
                <div class="opt-cmp__head-cell opt-cmp__head-cell--after">
                  优化后 <span class="opt-cmp__legend"><i></i>为新增/优化内容</span>
                </div>
              </div>

              <!-- 岗位名称 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--blue"><el-icon><Briefcase /></el-icon> 岗位名称</label>
                    <p class="opt-text opt-text--title-sm">{{ before.name }}</p>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--blue"><el-icon><Briefcase /></el-icon> 岗位名称</label>
                    <el-input v-if="editMode" v-model="result.name" size="large" />
                    <p v-else class="opt-text opt-text--title-sm" :class="{ 'is-new': result.name !== before.name }">{{ result.name }}</p>
                  </div>
                </div>
              </div>

              <!-- 岗位介绍 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--teal"><el-icon><Document /></el-icon> 岗位介绍</label>
                    <p class="opt-text">{{ before.intro || "—" }}</p>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--teal"><el-icon><Document /></el-icon> 岗位介绍</label>
                    <el-input v-if="editMode" v-model="result.intro" type="textarea" :autosize="{ minRows: 3, maxRows: 6 }" />
                    <p v-else class="opt-text" :class="{ 'is-new': result.intro !== before.intro }">{{ result.intro }}</p>
                  </div>
                </div>
              </div>

              <!-- 岗位职责 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--purple"><el-icon><List /></el-icon> 岗位职责</label>
                    <ul class="opt-ul">
                      <li v-for="(r, i) in before.responsibilities" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li>
                      <li v-if="!before.responsibilities.length" class="opt-none">—</li>
                    </ul>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--purple"><el-icon><List /></el-icon> 岗位职责</label>
                    <template v-if="editMode">
                      <el-input v-model="responsibilitiesText" type="textarea" :autosize="{ minRows: 4, maxRows: 12 }" placeholder="每行一条职责" />
                      <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
                    </template>
                    <ul v-else class="opt-ul opt-ul--purple">
                      <li v-for="(r, i) in result.responsibilities" :key="i" :class="{ 'is-new': isNew(r, before.responsibilities) }">{{ r.replace(/^[-]\s*/, '') }}</li>
                    </ul>
                  </div>
                </div>
              </div>

              <!-- 任职要求 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--orange"><el-icon><Checked /></el-icon> 任职要求</label>
                    <ul class="opt-ul">
                      <li v-for="(r, i) in before.requirements" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li>
                      <li v-if="!before.requirements.length" class="opt-none">原岗位未设置任职要求</li>
                    </ul>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--orange"><el-icon><Checked /></el-icon> 任职要求</label>
                    <template v-if="editMode">
                      <el-input v-model="requirementsText" type="textarea" :autosize="{ minRows: 4, maxRows: 12 }" placeholder="每行一条要求" />
                      <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
                    </template>
                    <ul v-else class="opt-ul opt-ul--orange">
                      <li v-for="(r, i) in result.requirements" :key="i" :class="{ 'is-new': isNew(r, before.requirements) }">{{ r.replace(/^[-]\s*/, '') }}</li>
                    </ul>
                  </div>
                </div>
              </div>

              <!-- 必备技能 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--blue"><el-icon><Star /></el-icon> 必备技能</label>
                    <div class="opt-tags">
                      <span v-for="s in before.requiredSkills" :key="s" class="opt-chip opt-chip--gray">{{ s }}</span>
                      <span v-if="!before.requiredSkills.length" class="opt-none">—</span>
                    </div>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--blue"><el-icon><Star /></el-icon> 必备技能</label>
                    <div class="opt-tags">
                      <el-tag
                        v-for="(s, i) in result.requiredSkills"
                        :key="s"
                        :closable="editMode"
                        :type="isNew(s, before.requiredSkills) ? 'success' : 'info'"
                        :effect="isNew(s, before.requiredSkills) ? 'dark' : 'light'"
                        round
                        @close="result.requiredSkills.splice(i, 1)"
                      >{{ s }}</el-tag>
                      <el-input
                        v-if="editMode"
                        v-model="newRequiredSkill"
                        size="small"
                        class="opt-tag-input"
                        placeholder="+ 技能"
                        @keyup.enter="addSkill('requiredSkills', 'newRequiredSkill')"
                        @blur="addSkill('requiredSkills', 'newRequiredSkill')"
                      />
                    </div>
                  </div>
                </div>
              </div>

              <!-- 加分技能 -->
              <div class="opt-cmp__row">
                <div class="opt-cmp__grid">
                  <div class="opt-cmp__cell opt-cmp__cell--before">
                    <label class="opt-cmp__label opt-label--teal"><el-icon><Promotion /></el-icon> 加分技能</label>
                    <div class="opt-tags">
                      <span v-for="s in before.preferredSkills" :key="s" class="opt-chip opt-chip--gray">{{ s }}</span>
                      <span v-if="!before.preferredSkills.length" class="opt-none">—</span>
                    </div>
                  </div>
                  <div class="opt-cmp__cell opt-cmp__cell--after">
                    <label class="opt-cmp__label opt-label--teal"><el-icon><Promotion /></el-icon> 加分技能</label>
                    <div class="opt-tags">
                      <el-tag
                        v-for="(s, i) in result.preferredSkills"
                        :key="s"
                        :closable="editMode"
                        :type="isNew(s, before.preferredSkills) ? 'success' : 'info'"
                        :effect="isNew(s, before.preferredSkills) ? 'dark' : 'light'"
                        round
                        @close="result.preferredSkills.splice(i, 1)"
                      >{{ s }}</el-tag>
                      <el-input
                        v-if="editMode"
                        v-model="newPreferredSkill"
                        size="small"
                        class="opt-tag-input"
                        placeholder="+ 技能"
                        @keyup.enter="addSkill('preferredSkills', 'newPreferredSkill')"
                        @blur="addSkill('preferredSkills', 'newPreferredSkill')"
                      />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- ==== 新建岗位：单栏结果 ==== -->
          <div v-else-if="result" class="opt-result">
            <div class="opt-result__meta">
              <ConfidenceTag :value="result.confidence" />
              <span class="opt-src"><el-icon><Link /></el-icon> 参考：{{ result.sources.join(" · ") }}</span>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--blue"><el-icon><Briefcase /></el-icon> 岗位名称</label>
              <el-input v-if="editMode" v-model="result.name" size="large" />
              <p v-else class="opt-text opt-text--title">{{ result.name }}</p>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--teal"><el-icon><Document /></el-icon> 岗位介绍 <button class="opt-btn--mini" @click="openFieldDialog('intro')">AI</button></label>
              <el-input v-if="editMode" v-model="result.intro" type="textarea" :autosize="{ minRows: 3, maxRows: 6 }" />
              <p v-else class="opt-text" style="white-space:pre-wrap">{{ formatIntro(result.intro) }}</p>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--purple"><el-icon><List /></el-icon> 岗位职责 <button class="opt-btn--mini" @click="openFieldDialog('responsibilities')">AI</button></label>
              <template v-if="editMode">
                <el-input v-model="responsibilitiesText" type="textarea" :autosize="{ minRows: 4, maxRows: 12 }" placeholder="每行一条职责" />
                <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
              </template>
              <ul v-else class="opt-ul opt-ul--purple">
                <li v-for="(r, i) in result.responsibilities" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li>
              </ul>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--orange"><el-icon><Checked /></el-icon> 任职要求 <button class="opt-btn--mini" @click="openFieldDialog('requirements')">AI</button></label>
              <template v-if="editMode">
                <el-input v-model="requirementsText" type="textarea" :autosize="{ minRows: 4, maxRows: 12 }" placeholder="每行一条要求" />
                <p class="opt-edit-tip"><el-icon><InfoFilled /></el-icon> 每行一条，自动生成列表</p>
              </template>
              <ul v-else class="opt-ul opt-ul--orange">
                <li v-for="(r, i) in result.requirements" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li>
              </ul>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--blue"><el-icon><Star /></el-icon> 必备技能 <button class="opt-btn--mini" @click="openFieldDialog('requiredSkills')">AI</button></label>
              <div class="opt-tags">
                <el-tag
                  v-for="(s, i) in result.requiredSkills"
                  :key="s"
                  :closable="editMode"
                  type="primary"
                  effect="light"
                  round
                  @close="result.requiredSkills.splice(i, 1)"
                >{{ s }}</el-tag>
                <el-input
                  v-if="editMode"
                  v-model="newRequiredSkill"
                  size="small"
                  class="opt-tag-input"
                  placeholder="+ 技能"
                  @keyup.enter="addSkill('requiredSkills', 'newRequiredSkill')"
                  @blur="addSkill('requiredSkills', 'newRequiredSkill')"
                />
              </div>
            </div>

            <div class="opt-block">
              <label class="opt-label opt-label--teal"><el-icon><Promotion /></el-icon> 加分技能 <button class="opt-btn--mini" @click="openFieldDialog('preferredSkills')">AI</button></label>
              <div class="opt-tags">
                <el-tag
                  v-for="(s, i) in result.preferredSkills"
                  :key="s"
                  :closable="editMode"
                  type="success"
                  effect="light"
                  round
                  @close="result.preferredSkills.splice(i, 1)"
                >{{ s }}</el-tag>
                <el-input
                  v-if="editMode"
                  v-model="newPreferredSkill"
                  size="small"
                  class="opt-tag-input"
                  placeholder="+ 技能"
                  @keyup.enter="addSkill('preferredSkills', 'newPreferredSkill')"
                  @blur="addSkill('preferredSkills', 'newPreferredSkill')"
                />
              </div>
            </div>
            <div class="opt-block-row">
              <div class="opt-block" style="flex:1"><label class="opt-label opt-label--blue"><el-icon><OfficeBuilding /></el-icon> 部门</label><el-input v-if="editMode" v-model="result.department" placeholder="部门" /><p v-else class="opt-text">{{ result.department || '未设置' }}</p></div>
              <div class="opt-block" style="flex:1"><label class="opt-label opt-label--teal"><el-icon><Location /></el-icon> 城市</label><el-input v-if="editMode" v-model="result.city" placeholder="城市" /><p v-else class="opt-text">{{ result.city || '未设置' }}</p></div>
            </div>
          </div>

          <div v-else-if="currentJob" class="opt-result">
            <div class="opt-block"><label class="opt-label opt-label--blue"><el-icon><Briefcase /></el-icon> 岗位名称</label><p class="opt-text opt-text--title">{{ currentJob.name }}</p></div>
            <div class="opt-block"><label class="opt-label opt-label--teal"><el-icon><Document /></el-icon> 岗位简介 <button class="opt-btn--mini" @click="openFieldDialog('intro')" title="自动优化">AI</button></label><p class="opt-text" style="white-space:pre-wrap">{{ formatIntro(currentJob.intro) }}</p></div>
            <div class="opt-block" v-if="currentJob.responsibilities?.length"><label class="opt-label opt-label--purple"><el-icon><List /></el-icon> 岗位职责 <button class="opt-btn--mini" @click="openFieldDialog('responsibilities')" title="自动优化">AI</button></label><ul class="opt-ul opt-ul--purple"><li v-for="(r,i) in currentJob.responsibilities" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li></ul></div>
            <div class="opt-block" v-if="currentJob.requirements?.length"><label class="opt-label opt-label--orange"><el-icon><Checked /></el-icon> 任职要求 <button class="opt-btn--mini" @click="openFieldDialog('requirements')" title="自动优化">AI</button></label><ul class="opt-ul opt-ul--orange"><li v-for="(r,i) in currentJob.requirements" :key="i">{{ r.replace(/^[-]\s*/, '') }}</li></ul></div>
            <div class="opt-block"><label class="opt-label opt-label--blue"><el-icon><Star /></el-icon> 必备技能 <button class="opt-btn--mini" @click="openFieldDialog('requiredSkills')" title="自动优化">AI</button></label><div class="opt-tags"><span v-for="s in (currentJob.requiredSkills||[])" :key="s" class="opt-chip opt-chip--blue">{{ s }}</span></div></div>
            <div class="opt-block" v-if="(currentJob.preferredSkills||[]).length"><label class="opt-label opt-label--teal"><el-icon><Promotion /></el-icon> 加分技能 <button class="opt-btn--mini" @click="openFieldDialog('preferredSkills')" title="自动优化">AI</button></label><div class="opt-tags"><span v-for="s in (currentJob.preferredSkills||[])" :key="s" class="opt-chip opt-chip--teal">{{ s }}</span></div></div>
            <div class="opt-block-row">
              <div class="opt-block" style="flex:1"><label class="opt-label opt-label--blue"><el-icon><OfficeBuilding /></el-icon> 部门</label><p class="opt-text">{{ currentJob.department || currentJob.rawDept || '未设置' }}</p></div>
              <div class="opt-block" style="flex:1"><label class="opt-label opt-label--teal"><el-icon><Location /></el-icon> 城市</label><p class="opt-text">{{ currentJob.city || currentJob.rawCity || '未设置' }}</p></div>
            </div>
          </div>
          <div v-else class="opt-empty">
            <el-empty description="填写左侧信息并生成优化方案" />
          </div>
        </div>

        <!-- 底部操作 -->
        <div v-if="result && !generating" class="opt-panel__foot opt-panel__foot--actions">
          <el-button round @click="generate"><el-icon><Refresh /></el-icon> 重新生成</el-button>
          <el-button round @click="saveDraft"><el-icon><Document /></el-icon> 保存草稿</el-button>
          <el-button type="primary" round @click="saveAndPublish">
            <el-icon><Promotion /></el-icon> 保存并去发布
          </el-button>
        </div>
      </div>
    </div>

  <!-- 字段优化弹窗 -->
  <el-dialog v-model="fieldDialog.visible" :title="'自动优化 — ' + fieldDialog.label" width="600px" align-center destroy-on-close>
    <div v-if="fieldDialog.result" class="field-dialog__section">
      <span class="field-dialog__label">AI 优化结果</span>
      <div class="field-dialog__content field-dialog__content--new">{{ fieldDialog.result }}</div>
    </div>
    <div v-if="!fieldDialog.result" class="field-dialog__section">
      <span class="field-dialog__label">描述你要怎么优化「{{ fieldDialog.label }}」</span>
      <el-input v-model="fieldDialog.requirement" type="textarea" :rows="4" placeholder="直接输入要增加的内容，如：Python / 熟练掌握K8s与Docker。多条可用换行或分号分隔" />
    </div>
    <template #footer>
      <template v-if="!fieldDialog.result">
        <el-button @click="fieldDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="fieldDialog.loading" @click="executeFieldOptimize"><el-icon><MagicStick /></el-icon> 自动优化</el-button>
      </template>
      <template v-else>
        <el-button @click="fieldDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="applyFieldOptimize"><el-icon><Check /></el-icon> 确定替换</el-button>
        <el-button @click="redoFieldOptimize"><el-icon><Refresh /></el-icon> 重新优化</el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch, nextTick } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";

const props = defineProps({
  externalSelectedJob: { type: Object, default: null },
  externalJobs: { type: Array, default: () => [] },
});
const emit = defineEmits(['saved']);
import {
  InfoFilled,
  MagicStick,
  Link,
  EditPen,
  CopyDocument,
  Refresh,
  Promotion,
  Document,
  Briefcase,
  List,
  Checked,
  Star,
  CirclePlus,
  CircleCheckFilled,
  Search,
  OfficeBuilding,
  Location,
  Sunny,
} from "@element-plus/icons-vue";
import ConfidenceTag from "@/views/enterprise/components/ConfidenceTag.vue";
import { getOptimizableJobs, generateOptimizedJob, saveOptimizedVersion } from "@/api/enterprise/jobOptimization";
import useEnterpriseJobDraftStore from "@/store/modules/enterpriseJobDraft";

const router = useRouter();
const draftStore = useEnterpriseJobDraftStore();

const modeOptions = [
  { label: "已有岗位", value: "existing", icon: Briefcase },
  { label: "新建岗位", value: "new", icon: CirclePlus },
];
const inputMode = ref("existing");
const selectedJobId = ref("");
const jobKeyword = ref("");
const newJob = ref({
  desc: "面向企业后端团队，负责将大模型能力集成到业务系统，构建知识库问答与智能体应用，推动业务智能化升级。",
});
// 已有岗位模式：业务变化 / 优化需求
const requirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
// 新建岗位模式：业务需求（与已有岗位相互独立，互不影响）
const newRequirement = ref("我们正在增加大模型应用能力，希望岗位可以覆盖知识库和智能体开发。");
// 当前模式下生效的业务需求
const activeRequirement = computed(() =>
  inputMode.value === "new" ? newRequirement.value : requirement.value
);
const generating = ref(false);
const editMode = ref(false);
watch(editMode, (val) => {
  if (val && !result.value && currentJob.value) {
    result.value = { ...currentJob.value, confidence: 85, sources: ['手动编辑'] };
  }
  if (!val && result.value && currentJob.value) {
    saveOptimizedVersion({
      jobId: inputMode.value === 'existing' ? selectedJobId.value : null,
      mode: inputMode.value, name: result.value.name,
      requirement: requirement.value, originJob: currentJob.value,
      content: result.value,
      publishStatus: currentJob.value?.publishStatus || 'draft',
    }).then(() => { ElMessage.success('已保存'); emit('saved'); });
  }
});
const jobOptions = ref([]);
const result = ref(null);
// 生成时对「原岗位」的快照，作为优化前对比基准
const before = ref(null);
// 迭代优化版本历史
const versionHistory = ref([]);
const activeVersionIndex = ref(-1);

const newRequiredSkill = ref("");
const newPreferredSkill = ref("");

const currentJob = computed(() => jobOptions.value.find((j) => String(j.id) === String(selectedJobId.value)) || null);

// 岗位搜索：匹配名称 / 简介 / 必备 / 加分技能
const filteredJobs = computed(() => {
  const kw = jobKeyword.value.trim().toLowerCase();
  if (!kw) return jobOptions.value;
  return jobOptions.value.filter((j) =>
    [j.name, j.intro, ...(j.requiredSkills || []), ...(j.preferredSkills || [])]
      .join(" ")
      .toLowerCase()
      .includes(kw),
  );
});

// 已有岗位且已有快照时，显示「优化前/优化后」对比视图
const compareMode = computed(() => false); // 关闭对比视图

// 某条内容是否为优化后新增（原列表中不存在）
const isNew = (item, beforeList = []) => !beforeList.includes(item);

// 岗位职责 / 任职要求：编辑态用整块文本域，按行 <-> 数组互转
const responsibilitiesText = computed({
  get: () => (result.value?.responsibilities || []).join("\n"),
  set: (val) => {
    if (result.value) result.value.responsibilities = val.split("\n").map((s) => s.trim()).filter(Boolean);
  },
});
const requirementsText = computed({
  get: () => (result.value?.requirements || []).join("\n"),
  set: (val) => {
    if (result.value) result.value.requirements = val.split("\n").map((s) => s.trim()).filter(Boolean);
  },
});

// 切换「已有岗位 / 新建岗位」时，清空右侧结果和版本历史
const resetResult = () => {
  result.value = null;
  before.value = null;
  versionHistory.value = [];
  activeVersionIndex.value = -1;
};
watch(inputMode, resetResult);
watch(selectedJobId, resetResult);

// 初始化可优化岗位下拉
const mapJobs = (list) => list.map(j => ({
  id: j.id, name: j.name, version: j.version || j.publishStatus || '-',
  intro: j.intro || '', responsibilities: j.responsibilities || [],
  requirements: j.requirements || [], requiredSkills: j.requiredSkills || [],
  preferredSkills: j.preferredSkills || [],
  department: j.department || '', city: j.city || j.location || '',
}));

if (props.externalJobs && props.externalJobs.length > 0) {
  jobOptions.value = mapJobs(props.externalJobs);
  if (jobOptions.value.length) selectedJobId.value = String(jobOptions.value[0].id);
} else {
  getOptimizableJobs().then((list) => {
    jobOptions.value = list;
    if (list.length) selectedJobId.value = String(list[0].id);
  });
}

// 外部岗位列表变化时同步更新
watch(() => props.externalJobs, (newList) => {
  if (newList && newList.length > 0) {
    jobOptions.value = mapJobs(newList);
  }
});

// 外部传入岗位时自动选中
watch(() => props.externalSelectedJob, (job) => {
  if (job && job.id) {
    selectedJobId.value = String(job.id);
    nextTick(() => {
      document.querySelector('.opt-layout')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
      setTimeout(() => {
        document.querySelector('.opt-jobcard.is-active')?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
      }, 400);
    });
  }
});

// 生成优化方案
const generate = async () => {
  if (generating.value) return;
  if (inputMode.value === "existing" && !selectedJobId.value) {
    ElMessage.warning("请先选择要优化的岗位");
    return;
  }
  if (inputMode.value === "new" && !newJob.value.desc.trim()) {
    ElMessage.warning("请输入岗位描述");
    return;
  }
  if (!activeRequirement.value.trim()) {
    ElMessage.warning("请输入业务需求");
    return;
  }
  const origin = inputMode.value === "existing" ? currentJob.value : null;
  generating.value = true;
  editMode.value = false;
  try {
    // 迭代优化：把当前结果作为 previousResult 传入
    const previous = activeVersionIndex.value >= 0 && versionHistory.value.length > 0
      ? versionHistory.value[activeVersionIndex.value].content : null;
    result.value = await generateOptimizedJob({
      mode: inputMode.value,
      jobId: selectedJobId.value,
      originJob: origin,
      requirement: activeRequirement.value,
      newJob: { ...newJob.value },
      previousResult: previous,
    });
    // 存入版本历史
    versionHistory.value.push({
      index: versionHistory.value.length + 1,
      requirement: activeRequirement.value,
      content: JSON.parse(JSON.stringify(result.value)),
      time: new Date().toLocaleString('zh-CN'),
    });
    activeVersionIndex.value = versionHistory.value.length - 1;
    // 首次生成：固化优化前快照
    if (!before.value && origin) {
      before.value = {
        name: origin.name || "",
        intro: origin.intro || "",
        responsibilities: [...(origin.responsibilities || [])],
        requirements: [...(origin.requirements || [])],
        requiredSkills: [...(origin.requiredSkills || [])],
        preferredSkills: [...(origin.preferredSkills || [])],
      };
    }
  } finally {
    generating.value = false;
  }
};

// 继续优化（基于当前版本）
const continueOptimize = () => {
  activeRequirement.value = "";
  ElMessage.info("请输入新的优化意见后点击生成，系统将在当前版本基础上继续优化");
};

// 切换历史版本
const switchVersion = (i) => {
  if (versionHistory.value[i]) {
    activeVersionIndex.value = i;
    result.value = JSON.parse(JSON.stringify(versionHistory.value[i].content));
  }
};

// 追加技能标签（去重 + 清空输入）
const addSkill = (field, inputRefName) => {
  const map = { newRequiredSkill, newPreferredSkill };
  const val = map[inputRefName].value.trim();
  if (val && !result.value[field].includes(val)) {
    result.value[field].push(val);
  }
  map[inputRefName].value = "";
};

// 复制优化结果为可直接粘贴到 BOSS 直聘等平台的纯文本
// 字段优化弹窗
const fieldDialog = reactive({ visible: false, field: '', label: '', requirement: '', loading: false, result: '' });
const fieldLabels = { intro: '岗位简介', responsibilities: '岗位职责', requirements: '任职要求', requiredSkills: '必备技能', preferredSkills: '加分技能' };
const formatIntro = (text) => {
  if (!text) return '暂无简介';
  // 按双换行拆为段落，每段单独解析，最后统一编号
  const parts = text.split(/\n\n+/).filter(Boolean);
  let header = '';
  let allItems = [];
  for (const part of parts) {
    let items = part.split(/[-]\s+/).filter(Boolean).map(t => t.trim().replace(/[;；]$/, ''));
    if (items.length <= 1) items = part.split(/(\d+)[、.．]\s*/).filter(Boolean).filter(t => t.length > 3);
    if (items.length <= 1) items = [part.trim()];
    if (items[0] && items[0].endsWith('：') && items[0].length < 20 && allItems.length === 0) {
      header = items.shift();
    }
    allItems = allItems.concat(items);
  }
  if (allItems.length === 0) return text;
  const body = allItems.map((item, i) => `${i + 1}. ${item}`).join('\n');
  return header ? header + '\n' + body : body;
};
const openFieldDialog = (field) => {
  fieldDialog.field = field;
  fieldDialog.label = fieldLabels[field] || field;
  fieldDialog.requirement = '';
  fieldDialog.result = '';
  fieldDialog.visible = true;
};
const executeFieldOptimize = async () => {
  const field = fieldDialog.field;
  fieldDialog.loading = true;
  try {
    const res = await generateOptimizedJob({
      mode: 'existing', jobId: selectedJobId.value,
      originJob: currentJob.value,
      requirement: fieldDialog.requirement.trim() || '请优化此字段',
      previousResult: result.value || null, focusField: field,
    });
    const val = res[field];
    fieldDialog.result = Array.isArray(val) ? val.join('\n') : (typeof val === 'string' ? val : '');
  } catch (e) { ElMessage.error('优化失败'); }
  finally { fieldDialog.loading = false; }
};
const applyFieldOptimize = async () => {
  if (!result.value) result.value = { ...currentJob.value, confidence: 85, sources: ['AI自动优化'] };
  const val = fieldDialog.result;
  if (['responsibilities','requirements','requiredSkills','preferredSkills'].includes(fieldDialog.field))
    result.value[fieldDialog.field] = val.split('\n').map(s => s.trim()).filter(Boolean);
  else result.value[fieldDialog.field] = val;
  if (activeVersionIndex.value < 0) { versionHistory.value = []; activeVersionIndex.value = 0; }
  fieldDialog.visible = false;
  try {
    await saveOptimizedVersion({
      jobId: inputMode.value === 'existing' ? selectedJobId.value : null,
      mode: inputMode.value, name: result.value.name,
      requirement: requirement.value, originJob: currentJob.value,
      content: result.value,
      publishStatus: currentJob.value?.publishStatus || 'draft',
    });
    ElMessage.success(`「${fieldDialog.label}」已优化并保存`);
    emit('saved');
  } catch { ElMessage.warning('已优化但保存失败'); }
};
const redoFieldOptimize = () => { fieldDialog.result = ''; fieldDialog.requirement = ''; };

const copyResult = async () => {
  const r = result.value;
  const num = (arr) => arr.map((i, idx) => `${idx + 1}. ${i}`).join("\n");
  const parts = [
    r.name,
    "",
    r.intro,
    "",
    "岗位职责：",
    num(r.responsibilities),
    "",
    "任职要求：",
    num(r.requirements),
    "",
    `技能要求：必备 ${r.requiredSkills.join("、")}；加分 ${r.preferredSkills.join("、")}`,
  ];
  try {
    await navigator.clipboard.writeText(parts.join("\n"));
    ElMessage.success("已复制，可直接粘贴到招聘平台");
  } catch (e) {
    ElMessage.warning("当前环境不支持自动复制，请手动选择文本");
  }
};

// 组装草稿数据（status 默认草稿，「保存并发布」时传 recruiting）
const buildDraft = (status = "draft") => {
  const r = result.value;
  return {
    sourceType: "optimization",
    sourceId: inputMode.value === "existing" ? selectedJobId.value : "",
    name: r.name,
    intro: r.intro,
    responsibilities: [...r.responsibilities],
    requirements: [...r.requirements],
    requiredSkills: [...r.requiredSkills],
    preferredSkills: [...r.preferredSkills],
    businessRequirement: activeRequirement.value,
    status,
  };
};

// 组装保存版本的完整请求体（对接后端 /enterprise/job-optimization/save）
// publishStatus: draft=存草稿 / published=直接发布（后端会同步回写 ent_job 的发布状态）
const buildSavePayload = (publishStatus) => ({
  jobId: inputMode.value === "existing" ? selectedJobId.value : null,
  mode: inputMode.value,
  name: result.value.name,
  requirement: activeRequirement.value,
  originJob: inputMode.value === "existing" ? currentJob.value : null,
  content: result.value,
  publishStatus,
});

// 保存为草稿并跳转到「岗位发布」的草稿列表，定位高亮
const saveDraft = () => {
  const draftId = draftStore.saveDraft(buildDraft("draft"));
  saveOptimizedVersion(buildSavePayload("draft"));
  emit('saved');
  router.push({ path: "/enterprise/jobs", query: { status: "draft", focus: draftId } });
};

// 直接发布：写入招聘中岗位并跳转到「岗位发布」招聘中列表定位高亮
const saveAndPublish = () => {
  const jobId = draftStore.saveDraft(buildDraft("recruiting"));
  saveOptimizedVersion(buildSavePayload("published"));
  emit('saved');
  router.push({ path: "/enterprise/jobs", query: { status: "recruiting", focus: jobId } });
};
</script>

<style scoped lang="scss">
.opt-page { padding-bottom: 24px; }

/* ============ 双栏布局：左右等高，各自内部滚动 ============ */
.opt-layout {
  display: grid;
  grid-template-columns: minmax(0, 420px) minmax(0, 1fr);
  gap: 22px;
  align-items: stretch;
  height: 650px;
  min-height: 500px;
}

/* 通用面板：头部固定 + 主体滚动 + 底部固定 */
.opt-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  background: #ffffff;
  border: 1px solid #e6ebf2;
  border-radius: 20px;
  box-shadow: 0 8px 28px rgba(64, 120, 220, 0.08);
  overflow: hidden;
}

/* 顶部彩色条 */
.opt-panel__bar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 22px;
  color: #fff;
}
.opt-panel__bar--input {
  background: linear-gradient(115deg, #1a2340 0%, #163a4e 55%, #12a3a8 100%);
}
.opt-panel__bar--output {
  background: linear-gradient(115deg, #17213f 0%, #1c4a55 55%, #13c2c2 100%);
}
.opt-panel__bar-title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 800;
  letter-spacing: 0.5px;
}
.opt-panel__bar-title .el-icon { font-size: 20px; }
.opt-panel__bar-tip { font-size: 12px; opacity: 0.9; }
.opt-panel__bar-ops { display: flex; gap: 8px; }
.opt-panel__bar-ops :deep(.el-button) { border: 0; }

/* 可滚动主体 */
.opt-panel__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 22px;
  scrollbar-width: thin;
}
/* 已有岗位左侧：让岗位列表自身占满并滚动 */
.opt-panel__body--flex {
  display: flex;
  flex-direction: column;
  overflow-y: hidden;
}
.opt-panel__body::-webkit-scrollbar { width: 8px; }
.opt-panel__body::-webkit-scrollbar-thumb {
  background: #d7e0ee;
  border-radius: 8px;
}
.opt-panel__body::-webkit-scrollbar-thumb:hover { background: #c2cede; }

/* 底部操作栏 */
.opt-panel__foot {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 22px;
  border-top: 1px solid #eef2f7;
  background: #fbfcfe;
}
.opt-panel__foot--actions { justify-content: flex-end; }
.opt-hint { display: inline-flex; align-items: center; gap: 6px; color: #94a3b8; font-size: 12px; }

/* 版本历史 */
.opt-version-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: #f8fafc;
  border-bottom: 1px solid #e8eef3;
  flex-wrap: wrap;
}
.opt-version-bar__label { font-size: 12px; color: #94a3b8; }
.opt-version-bar__count { font-size: 12px; color: #94a3b8; margin-left: auto; }
.opt-version-tag { cursor: pointer; transition: transform 0.15s; }
.opt-version-tag:hover { transform: scale(1.05); }

/* ============ 左侧输入 ============ */
.opt-seg { margin-bottom: 18px; border-radius: 14px; flex-shrink: 0; }
.opt-seg :deep(.el-segmented) { border-radius: 14px; }
.opt-seg :deep(.el-segmented__item) { border-radius: 12px; }
.opt-seg :deep(.el-segmented__item-selected) { border-radius: 12px; }
.opt-seg__item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-weight: 700;
  font-size: 14px;
}
.opt-seg__item .el-icon { font-size: 16px; }

.opt-field { margin-bottom: 18px; }
.opt-field__label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #1f2d3d;
  margin-bottom: 9px;
}
.opt-field__label--list { flex-shrink: 0; }
.opt-list-count {
  margin-left: auto;
  font-size: 12px;
  font-weight: 600;
  color: #94a3b8;
  background: #f0f3f9;
  padding: 2px 10px;
  border-radius: 10px;
}
.opt-full { width: 100%; }
.c-blue { color: #409eff; }
.c-teal { color: #13c2c2; }
.c-purple { color: #7c5cff; }
.c-orange { color: #ff8f3f; }

:deep(.el-textarea__inner),
:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  border-radius: 12px;
}

/* 竖排岗位卡片 + 可滚动 */
.opt-search { margin-bottom: 12px; flex-shrink: 0; }
.opt-joblist {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 2px 6px 2px 2px;
  scrollbar-width: thin;
}
.opt-joblist::-webkit-scrollbar { width: 8px; }
.opt-joblist::-webkit-scrollbar-thumb { background: #d7e0ee; border-radius: 8px; }
.opt-joblist::-webkit-scrollbar-thumb:hover { background: #c2cede; }

.opt-jobcard {
  position: relative;
  padding: 15px 16px;
  border: 1.5px solid #e6ebf2;
  border-radius: 16px;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.2s ease;
}
.opt-jobcard:hover {
  border-color: #93c5fd;
  box-shadow: 0 6px 18px rgba(64, 120, 220, 0.1);
  transform: translateY(-1px);
}
.opt-jobcard.is-active {
  border-color: #409eff;
  background: linear-gradient(135deg, #f2f8ff 0%, #eefcfb 100%);
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.14);
}
.opt-jobcard__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}
.opt-jobcard__name { font-size: 15px; font-weight: 800; color: #1f2d3d; }
.opt-jobcard__ver {
  flex-shrink: 0;
  font-size: 11px;
  color: #12a3a8;
  background: #e6fffb;
  padding: 2px 9px;
  border-radius: 8px;
  font-weight: 700;
}
.opt-jobcard__intro {
  margin: 0 0 10px;
  font-size: 12.5px;
  line-height: 1.6;
  color: #64748b;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.opt-jobcard__skills { display: flex; flex-wrap: wrap; gap: 6px; }
.opt-jobcard__check {
  position: absolute;
  top: 13px;
  right: 13px;
  font-size: 18px;
  color: #409eff;
}
.opt-jobcard.is-active .opt-jobcard__ver { display: none; }

.opt-chip {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}
.opt-chip--blue { background: #ecf5ff; color: #409eff; }
.opt-chip--teal { background: #e6fffb; color: #13c2c2; }
.opt-chip--gray { background: #f0f3f9; color: #64748b; }
.opt-chip--more { background: #f0f3f9; color: #94a3b8; }

/* ============ 右侧结果 ============ */
.opt-reqbox {
  padding: 16px 18px;
  background: linear-gradient(135deg, #f0f7ff 0%, #eefcfb 100%);
  border: 1px solid #d9ecff;
  border-radius: 16px;
  margin-bottom: 20px;
}
.opt-reqbox .opt-field__label { margin-bottom: 9px; }

.opt-empty { display: flex; align-items: center; justify-content: center; min-height: 320px; }
.opt-result__meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  padding-bottom: 16px;
  margin-bottom: 4px;
  border-bottom: 1px dashed #e6ebf2;
}
.opt-src { display: inline-flex; align-items: center; gap: 4px; color: #94a3b8; font-size: 12px; }

/* 单栏结果块（新建岗位） */
.opt-block {
  margin: 18px 0;
  padding: 16px 18px;
  background: #fbfcfe;
  border: 1px solid #eef2f7;
  border-radius: 16px;
}
.opt-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 800;
  color: #1f2d3d;
  margin-bottom: 10px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
  border-radius: 2px;
}
.opt-label--blue { border-left-color: #409eff; }
.opt-label--blue .el-icon { color: #409eff; }
.opt-label--teal { border-left-color: #13c2c2; }
.opt-label--teal .el-icon { color: #13c2c2; }
.opt-label--purple { border-left-color: #7c5cff; }
.opt-label--purple .el-icon { color: #7c5cff; }
.opt-label--orange { border-left-color: #ff8f3f; }
.opt-label--orange .el-icon { color: #ff8f3f; }

.opt-text { margin: 0; color: #475569; line-height: 1.85; font-size: 14px; }
.opt-text--title { font-size: 19px; font-weight: 800; color: #1f2d3d; }
.opt-text--title-sm { font-size: 16px; font-weight: 800; color: #1f2d3d; }
.opt-ul { margin: 0; padding-left: 20px; color: #475569; line-height: 1.95; font-size: 14px; }
.opt-ul--purple li::marker { color: #7c5cff; }
.opt-ul--orange li::marker { color: #ff8f3f; }
.opt-none { color: #b6c0cf; list-style: none; margin-left: -20px; font-size: 13px; }
.opt-edit-tip {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 8px 0 0;
  font-size: 12px;
  color: #94a3b8;
}
.opt-tags { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.opt-tag-input { width: 110px; }

/* ============ 优化前 / 优化后 对比 ============ */
.opt-cmp {
  margin-top: 16px;
  border: 1px solid #eef2f7;
  border-radius: 16px;
  overflow: hidden;
}
.opt-cmp__head {
  display: grid;
  grid-template-columns: 1fr 1fr;
}
.opt-cmp__head-cell {
  padding: 11px 16px;
  font-size: 13px;
  font-weight: 800;
  color: #fff;
  display: flex;
  align-items: center;
  gap: 8px;
}
.opt-cmp__head-cell--before { background: #8a97a8; }
.opt-cmp__head-cell--after { background: linear-gradient(115deg, #12a3a8 0%, #13c2c2 100%); }
.opt-cmp__legend {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  font-weight: 600;
  opacity: 0.95;
}
.opt-cmp__legend i {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  background: #12b76a;
  display: inline-block;
}

.opt-cmp__row {
  padding: 14px 16px;
  border-top: 1px solid #eef2f7;
  background: #fff;
}
.opt-cmp__row:nth-child(even) { background: #fbfcfe; }
.opt-cmp__label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 800;
  color: #1f2d3d;
  margin-bottom: 12px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
  border-radius: 2px;
}
.opt-cmp__label.opt-label--blue .el-icon { color: #409eff; }
.opt-cmp__label.opt-label--teal .el-icon { color: #13c2c2; }
.opt-cmp__label.opt-label--purple .el-icon { color: #7c5cff; }
.opt-cmp__label.opt-label--orange .el-icon { color: #ff8f3f; }

.opt-cmp__grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}
.opt-cmp__cell { padding: 4px 16px; }
.opt-cmp__cell--before {
  border-right: 2px dashed #e6ebf2;
  opacity: 0.92;
}
.opt-cmp__cell--before .opt-ul li::marker { color: #b6c0cf; }
.opt-cmp__cell--before .opt-text,
.opt-cmp__cell--before .opt-ul { color: #6b7789; }
.opt-cmp__cell--after { padding-left: 18px; }

/* 新增/优化内容高亮 */
.is-new {
  color: #0f9d58 !important;
  font-weight: 700;
}
.opt-ul li.is-new {
  color: #0f9d58 !important;
  font-weight: 700;
}
.opt-ul li.is-new::marker { color: #12b76a; }

/* 窄屏：回归单列、放开高度 */
@media (max-width: 1024px) {
  .opt-layout {
    grid-template-columns: 1fr;
    height: auto;
    min-height: 0;
  }
  .opt-panel { max-height: none; }
  .opt-panel__body { overflow-y: visible; }
  .opt-panel__body--flex { overflow-y: visible; }
  .opt-joblist { max-height: 420px; }
}

.opt-btn--mini {
  margin-left: auto; border: 1px solid #e0e7ff; background: linear-gradient(135deg,#faf5ff,#eef2ff); border-radius: 8px;
  min-width: 28px; height: 22px; padding: 0 5px; display: inline-flex; align-items: center; justify-content: center;
  cursor: pointer; color: #818cf8; font-size: 11px; font-weight: 800; letter-spacing: 0.5px; transition: all .2s;
  flex-shrink: 0;
}
.opt-btn--mini:hover { border-color: #a78bfa; color: #7c3aed; background: linear-gradient(135deg,#ede9fe,#ddd6fe); transform: scale(1.1); box-shadow: 0 2px 8px rgba(124,58,237,.15); }

.field-dialog__section { margin-bottom: 16px; }
.field-dialog__label { display: block; font-size: 12px; color: #94a3b8; margin-bottom: 6px; }
.field-dialog__content { padding: 12px; border-radius: 8px; font-size: 13px; line-height: 1.8; max-height: 200px; overflow-y: auto; white-space: pre-wrap; }
.field-dialog__content--new { background: #f0fdf4; border: 1px solid #bbf7d0; color: #166534; }

.jobs-topbar { display:flex; align-items:center; }
.jobs-topbar__info { display:flex; align-items:center; gap:0; }
.jobs-topbar h1 { font-size:22px; font-weight:800; margin:0; white-space:nowrap; }
.jobs-topbar__count { font-size:13px; color:#94a3b8; margin-left:12px; white-space:nowrap; }
.opt-block-row { display:flex; gap:12px; }
</style>
