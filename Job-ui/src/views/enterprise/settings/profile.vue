<template>
  <div class="ent-page management-page">
    <PageHeader title="企业管理设置" subtitle="配置企业画像、新兴岗位发现偏好与招聘规则" :show-refresh="false">
      <template #actions>
        <el-button @click="$router.push('/enterprise/settings/organization')">
          <el-icon><Operation /></el-icon>
          组织与职级
        </el-button>
      </template>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="10" animated />

    <template v-else>
      <section class="ent-card management-overview">
        <div class="management-overview__copy">
          <span class="management-eyebrow">个性化发现配置</span>
          <h2>让系统理解企业正在做什么，以及未来需要什么人才</h2>
          <p>行业、业务场景和技术方向会用于筛选新兴岗位；招聘默认项会在采用岗位时自动带入草稿。</p>
        </div>
        <div class="management-overview__progress">
          <el-progress type="circle" :percentage="completion" :width="92" color="#168f83" />
          <span>配置完整度</span>
        </div>
        <div class="management-overview__stats">
          <div>
            <strong>{{ settings.discovery.focusIndustries.length }}</strong>
            <span>关注行业</span>
          </div>
          <div>
            <strong>{{ settings.discovery.technologyKeywords.length }}</strong>
            <span>技术关键词</span>
          </div>
          <div>
            <strong>{{ settings.discovery.minConfidence }}%</strong>
            <span>最低可信度</span>
          </div>
        </div>
      </section>

      <el-tabs v-model="activeTab" class="ent-card management-tabs">
        <el-tab-pane name="profile">
          <template #label>
            <span class="tab-label"><el-icon><OfficeBuilding /></el-icon>企业画像</span>
          </template>

          <section class="settings-section">
            <div class="settings-section__head">
              <div>
                <h3>企业基础画像</h3>
                <p>用于判断岗位与企业行业、规模和业务方向的匹配程度。</p>
              </div>
              <span class="section-state" :class="{ complete: profileComplete }">
                <el-icon><CircleCheck /></el-icon>
                {{ profileComplete ? "信息完整" : "待补充" }}
              </span>
            </div>

            <el-form :model="settings.profile" label-position="top" class="settings-form">
              <div class="form-grid form-grid--three">
                <el-form-item label="企业名称" required>
                  <el-input v-model="settings.profile.name" maxlength="40" placeholder="请输入企业全称" />
                </el-form-item>
                <el-form-item label="企业简称">
                  <el-input v-model="settings.profile.shortName" maxlength="16" placeholder="用于页面简称展示" />
                </el-form-item>
                <el-form-item label="企业规模">
                  <el-select v-model="settings.profile.scale" placeholder="选择企业规模" style="width: 100%">
                    <el-option v-for="item in scaleOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
              </div>

              <div class="form-grid form-grid--two">
                <el-form-item label="所属行业" required>
                  <el-select
                    v-model="settings.profile.industry"
                    multiple
                    collapse-tags
                    :max-collapse-tags="3"
                    placeholder="最多选择 3 个行业"
                    style="width: 100%"
                    @change="limitProfileIndustries"
                  >
                    <el-option v-for="item in industryOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item label="成立年份">
                  <el-input-number
                    v-model="settings.profile.foundedYear"
                    :min="1950"
                    :max="currentYear"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
              </div>

              <el-form-item label="企业简介">
                <el-input
                  v-model="settings.profile.intro"
                  type="textarea"
                  :rows="3"
                  maxlength="180"
                  show-word-limit
                  placeholder="简要说明主营业务、服务对象和核心能力"
                />
              </el-form-item>

              <el-form-item label="业务与技术标签">
                <el-select
                  v-model="settings.profile.tags"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="输入标签后按回车添加，如：数字孪生"
                  style="width: 100%"
                />
              </el-form-item>
            </el-form>
          </section>
        </el-tab-pane>

        <el-tab-pane name="discovery">
          <template #label>
            <span class="tab-label"><el-icon><Aim /></el-icon>发现偏好</span>
          </template>

          <section class="settings-section">
            <div class="settings-section__head">
              <div>
                <h3>新兴岗位发现范围</h3>
                <p>系统会优先展示与任一关注行业、业务场景或技术关键词相关的岗位。</p>
              </div>
              <span class="section-state complete">
                <el-icon><DataAnalysis /></el-icon>
                已启用个性化
              </span>
            </div>

            <el-alert
              type="info"
              :closable="false"
              show-icon
              title="建议至少选择一个关注行业，并填写当前正在布局的技术或业务场景。"
            />

            <el-form :model="settings.discovery" label-position="top" class="settings-form">
              <div class="form-grid form-grid--two">
                <el-form-item label="关注行业" required>
                  <el-select
                    v-model="settings.discovery.focusIndustries"
                    multiple
                    collapse-tags
                    :max-collapse-tags="3"
                    placeholder="选择重点关注行业"
                    style="width: 100%"
                  >
                    <el-option v-for="item in industryOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item label="关注地区">
                  <el-select
                    v-model="settings.discovery.regions"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="输入城市后按回车添加"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="业务场景">
                  <el-select
                    v-model="settings.discovery.businessScenarios"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="如：预测性维护、智能客服"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="技术关键词">
                  <el-select
                    v-model="settings.discovery.technologyKeywords"
                    multiple
                    filterable
                    allow-create
                    default-first-option
                    placeholder="如：大模型、边缘计算"
                    style="width: 100%"
                  />
                </el-form-item>
              </div>

              <el-form-item label="排除关键词">
                <el-select
                  v-model="settings.discovery.excludedKeywords"
                  multiple
                  filterable
                  allow-create
                  default-first-option
                  placeholder="不希望出现的岗位或技术方向"
                  style="width: 100%"
                />
              </el-form-item>

              <div class="discovery-rules">
                <div class="rule-control">
                  <div class="rule-control__head">
                    <span>最低需求增长率</span>
                    <strong>{{ settings.discovery.minGrowth }}%</strong>
                  </div>
                  <el-slider v-model="settings.discovery.minGrowth" :min="0" :max="200" :step="10" />
                  <small>过滤增长信号较弱的岗位</small>
                </div>
                <div class="rule-control">
                  <div class="rule-control__head">
                    <span>最低识别可信度</span>
                    <strong>{{ settings.discovery.minConfidence }}%</strong>
                  </div>
                  <el-slider v-model="settings.discovery.minConfidence" :min="50" :max="100" :step="5" />
                  <small>可信度越高，结果越少但更稳健</small>
                </div>
                <div class="rule-control">
                  <div class="rule-control__head">
                    <span>数据更新时间范围</span>
                    <strong>{{ settings.discovery.lookbackDays }} 天</strong>
                  </div>
                  <el-segmented v-model="settings.discovery.lookbackDays" :options="lookbackOptions" />
                  <small>仅使用所选周期内更新的岗位数据</small>
                </div>
              </div>
            </el-form>
          </section>
        </el-tab-pane>

        <el-tab-pane name="recruitment">
          <template #label>
            <span class="tab-label"><el-icon><Briefcase /></el-icon>招聘默认项</span>
          </template>

          <section class="settings-section">
            <div class="settings-section__head">
              <div>
                <h3>岗位采用与发布默认值</h3>
                <p>采用新兴岗位或手动创建岗位时自动带入，仍可在发布前单独修改。</p>
              </div>
              <el-button link type="primary" @click="$router.push('/enterprise/settings/organization')">
                管理部门与职级
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>

            <el-form :model="settings.recruitment" label-position="top" class="settings-form">
              <div class="form-grid form-grid--three">
                <el-form-item label="默认部门">
                  <el-select
                    v-model="settings.recruitment.defaultDepartment"
                    filterable
                    placeholder="选择部门"
                    style="width: 100%"
                  >
                    <el-option v-for="item in departmentOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item label="默认职级">
                  <el-select v-model="settings.recruitment.defaultLevel" placeholder="选择职级" style="width: 100%">
                    <el-option v-for="item in levelOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item label="默认工作城市">
                  <el-input v-model="settings.recruitment.defaultCity" placeholder="如：杭州" />
                </el-form-item>
                <el-form-item label="默认招聘人数">
                  <el-input-number
                    v-model="settings.recruitment.defaultHeadcount"
                    :min="1"
                    :max="99"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item label="默认学历">
                  <el-select v-model="settings.recruitment.defaultEducation" style="width: 100%">
                    <el-option v-for="item in educationOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item label="参考薪资范围">
                  <el-input v-model="settings.recruitment.defaultSalary" placeholder="如：20-35K" />
                </el-form-item>
              </div>

              <div class="switch-row">
                <div>
                  <strong>岗位发布前需要审核</strong>
                  <span>采用新兴岗位后先进入草稿，由招聘负责人确认再发布。</span>
                </div>
                <el-switch v-model="settings.recruitment.requireApproval" />
              </div>
            </el-form>
          </section>
        </el-tab-pane>

        <el-tab-pane name="notifications">
          <template #label>
            <span class="tab-label"><el-icon><Bell /></el-icon>消息提醒</span>
          </template>

          <section class="settings-section">
            <div class="settings-section__head">
              <div>
                <h3>新兴岗位提醒</h3>
                <p>当发现符合企业方向的新岗位或高增长信号时发送提醒。</p>
              </div>
              <el-switch
                v-model="settings.notifications.enabled"
                inline-prompt
                active-text="开启"
                inactive-text="关闭"
              />
            </div>

            <div class="notification-settings" :class="{ disabled: !settings.notifications.enabled }">
              <div class="notification-row">
                <div>
                  <strong>提醒频率</strong>
                  <span>合并相近信号，减少重复通知。</span>
                </div>
                <el-segmented v-model="settings.notifications.frequency" :options="frequencyOptions" />
              </div>
              <div class="notification-row">
                <div>
                  <strong>接收方式</strong>
                  <span>至少保留一种提醒渠道。</span>
                </div>
                <el-checkbox-group v-model="settings.notifications.channels">
                  <el-checkbox value="inApp">站内消息</el-checkbox>
                  <el-checkbox value="email">企业邮箱</el-checkbox>
                </el-checkbox-group>
              </div>
              <div class="notification-row">
                <div>
                  <strong>高增长岗位</strong>
                  <span>岗位增长率超过设置阈值时提醒。</span>
                </div>
                <el-switch v-model="settings.notifications.notifyHighGrowth" />
              </div>
              <div class="notification-row">
                <div>
                  <strong>新增匹配岗位</strong>
                  <span>出现符合关注方向的新岗位时提醒。</span>
                </div>
                <el-switch v-model="settings.notifications.notifyNewMatch" />
              </div>
            </div>
          </section>
        </el-tab-pane>
      </el-tabs>

      <div class="management-actions">
        <span>
          <el-icon><Clock /></el-icon>
          {{ lastSavedAt ? `最近保存于 ${lastSavedAt}` : "配置保存后会立即用于新兴岗位发现与岗位草稿" }}
        </span>
        <el-button type="primary" :loading="saving" @click="saveSettings">
          <el-icon><Check /></el-icon>
          保存管理设置
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Aim,
  ArrowRight,
  Bell,
  Briefcase,
  Check,
  CircleCheck,
  Clock,
  DataAnalysis,
  OfficeBuilding,
  Operation,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import {
  getIndustryOptions,
  getManagementSettings,
  getOrganization,
  saveManagementSettings,
} from "@/api/enterprise/settings";

const route = useRoute();
const loading = ref(true);
const saving = ref(false);
const availableTabs = ["profile", "discovery", "recruitment", "notifications"];
const activeTab = ref(availableTabs.includes(route.query.tab) ? route.query.tab : "profile");
const settings = ref(null);
const organization = ref({ departments: [], levels: [] });
const industryOptions = ref([]);
const lastSavedAt = ref("");
const currentYear = new Date().getFullYear();

const scaleOptions = ["50人以下", "50-100人", "100-500人", "500-1000人", "1000-5000人", "5000人以上"];
const educationOptions = ["不限", "大专", "本科", "硕士", "博士"];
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

const walkDepartments = (list, result = []) => {
  list.forEach((item) => {
    if (item.label?.trim()) result.push(item.label.trim());
    if (item.children?.length) walkDepartments(item.children, result);
  });
  return result;
};

const departmentOptions = computed(() => walkDepartments(organization.value.departments || []));
const levelOptions = computed(() =>
  (organization.value.levels || []).map((item) => item.level?.trim()).filter(Boolean)
);
const profileComplete = computed(() =>
  Boolean(settings.value.profile.name?.trim() && settings.value.profile.industry?.length && settings.value.profile.intro?.trim())
);
const completion = computed(() => {
  const checks = [
    settings.value.profile.name?.trim(),
    settings.value.profile.industry?.length,
    settings.value.profile.intro?.trim(),
    settings.value.discovery.focusIndustries?.length,
    settings.value.discovery.businessScenarios?.length,
    settings.value.discovery.technologyKeywords?.length,
    settings.value.recruitment.defaultDepartment,
    settings.value.recruitment.defaultLevel,
    settings.value.recruitment.defaultCity?.trim(),
    !settings.value.notifications.enabled || settings.value.notifications.channels?.length,
  ];
  return Math.round((checks.filter(Boolean).length / checks.length) * 100);
});

const loadData = async () => {
  loading.value = true;
  try {
    const [managementData, industries, organizationData] = await Promise.all([
      getManagementSettings(),
      getIndustryOptions(),
      getOrganization(),
    ]);
    settings.value = managementData;
    industryOptions.value = industries;
    organization.value = organizationData;
  } finally {
    loading.value = false;
  }
};

const limitProfileIndustries = (value) => {
  if (value.length <= 3) return;
  settings.value.profile.industry = value.slice(0, 3);
  ElMessage.info("所属行业最多选择 3 个");
};

const saveSettings = async () => {
  if (!settings.value.profile.name?.trim()) {
    activeTab.value = "profile";
    ElMessage.warning("请填写企业名称");
    return;
  }
  if (!settings.value.profile.industry?.length) {
    activeTab.value = "profile";
    ElMessage.warning("请至少选择一个所属行业");
    return;
  }
  if (!settings.value.discovery.focusIndustries?.length) {
    activeTab.value = "discovery";
    ElMessage.warning("请至少选择一个关注行业");
    return;
  }
  if (settings.value.notifications.enabled && !settings.value.notifications.channels?.length) {
    activeTab.value = "notifications";
    ElMessage.warning("请至少选择一种提醒方式");
    return;
  }

  saving.value = true;
  try {
    await saveManagementSettings(settings.value);
    lastSavedAt.value = new Date().toLocaleTimeString("zh-CN", { hour: "2-digit", minute: "2-digit" });
    ElMessage.success("企业管理设置已保存并生效");
  } finally {
    saving.value = false;
  }
};

onMounted(loadData);
</script>

<style scoped lang="scss">
.management-page {
  padding-bottom: 84px;
}

.management-overview {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 20px 32px;
  align-items: center;
  padding: 26px 28px;
  border-top: 3px solid #168f83;
}

.management-overview__copy h2 {
  max-width: 760px;
  margin: 8px 0 10px;
  font-size: 24px;
  line-height: 1.4;
  color: #172334;
}

.management-overview__copy p {
  margin: 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.8;
}

.management-eyebrow {
  color: #168f83;
  font-size: 12px;
  font-weight: 700;
}

.management-overview__progress {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #475569;
  font-size: 13px;
  font-weight: 600;
}

.management-overview__stats {
  grid-column: 1 / -1;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  border-top: 1px solid #e6ebf2;
  padding-top: 18px;
}

.management-overview__stats div {
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding: 2px 18px;
  border-right: 1px solid #e6ebf2;
}

.management-overview__stats div:first-child {
  padding-left: 0;
}

.management-overview__stats div:last-child {
  border-right: 0;
}

.management-overview__stats strong {
  font-size: 24px;
  color: #172334;
}

.management-overview__stats span {
  font-size: 13px;
  color: #64748b;
}

.management-tabs {
  padding: 6px 22px 24px;
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-weight: 600;
}

.settings-section {
  padding: 4px 2px 0;
}

.settings-section__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 20px;
}

.settings-section__head h3 {
  margin: 0 0 7px;
  font-size: 18px;
  color: #1f2d3d;
}

.settings-section__head p {
  margin: 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.section-state {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 30px;
  padding: 0 10px;
  border-radius: 6px;
  background: #fff7ed;
  color: #c56a14;
  font-size: 12px;
  white-space: nowrap;
}

.section-state.complete {
  background: #eaf8f4;
  color: #168f83;
}

.settings-form {
  margin-top: 20px;
}

.form-grid {
  display: grid;
  gap: 0 18px;
}

.form-grid--two {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.form-grid--three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.discovery-rules {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 6px;
}

.rule-control {
  min-width: 0;
  padding: 16px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  background: #f8fafc;
}

.rule-control__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  color: #334155;
  font-size: 13px;
}

.rule-control__head strong {
  color: #168f83;
  font-size: 16px;
}

.rule-control small {
  display: block;
  margin-top: 9px;
  color: #94a3b8;
  line-height: 1.5;
}

.switch-row,
.notification-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  min-height: 66px;
  padding: 14px 0;
  border-top: 1px solid #e6ebf2;
}

.switch-row div,
.notification-row > div:first-child {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.switch-row strong,
.notification-row strong {
  color: #334155;
  font-size: 14px;
}

.switch-row span,
.notification-row span {
  color: #64748b;
  font-size: 12px;
}

.notification-settings.disabled {
  opacity: 0.45;
  pointer-events: none;
}

.management-actions {
  position: fixed;
  right: 28px;
  bottom: 20px;
  left: 28px;
  z-index: 8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  min-height: 64px;
  padding: 12px 18px;
  border: 1px solid #dce3eb;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -8px 24px rgba(31, 45, 61, 0.08);
  backdrop-filter: blur(12px);
}

.management-actions span {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #64748b;
  font-size: 13px;
}

@media (max-width: 1100px) {
  .form-grid--three,
  .discovery-rules {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .management-overview,
  .form-grid--two,
  .form-grid--three,
  .discovery-rules {
    grid-template-columns: 1fr;
  }

  .management-overview__progress {
    justify-content: flex-start;
  }

  .management-overview__stats {
    grid-template-columns: 1fr;
  }

  .management-overview__stats div,
  .management-overview__stats div:first-child {
    padding: 10px 0;
    border-right: 0;
    border-bottom: 1px solid #e6ebf2;
  }

  .management-overview__stats div:last-child {
    border-bottom: 0;
  }

  .settings-section__head,
  .switch-row,
  .notification-row,
  .management-actions {
    align-items: flex-start;
    flex-direction: column;
  }

  .management-actions {
    right: 12px;
    bottom: 12px;
    left: 12px;
  }

  .management-actions .el-button {
    width: 100%;
  }
}
</style>
