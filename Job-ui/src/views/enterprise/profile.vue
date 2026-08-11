<template>
  <div v-loading="loading" class="ent-page enterprise-account-page">
    <header class="account-header">
      <button type="button" class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </button>

      <div class="account-header__title">
        <span>ENTERPRISE ACCOUNT</span>
        <h1>账号资料</h1>
        <p>维护企业端登录身份、联系方式与账号安全信息。</p>
      </div>

      <el-button class="settings-button" :icon="OfficeBuilding" @click="goSettings">
        企业设置
      </el-button>
    </header>

    <section class="account-summary">
      <article v-for="item in summaryStats" :key="item.label" :class="item.tone">
        <el-icon><component :is="item.icon" /></el-icon>
        <div>
          <strong>{{ item.value }}</strong>
          <span>{{ item.label }}</span>
          <small>{{ item.hint }}</small>
        </div>
      </article>
    </section>

    <section class="account-layout">
      <aside class="account-card">
        <h2>{{ user.nickName || user.userName || "企业用户" }}</h2>
        <p>{{ roleGroup || "企业端账号" }}</p>

        <div class="profile-progress">
          <div class="profile-progress__head">
            <strong>资料完整度</strong>
            <span>{{ completion }}%</span>
          </div>
          <div class="profile-progress__track"><i :style="{ width: `${completion}%` }"></i></div>
          <small v-if="incompleteItems.length">还需完善：{{ incompleteItems.join("、") }}</small>
          <small v-else class="is-complete">核心资料已完善，可正常使用企业端功能</small>
        </div>

        <div class="account-company">
          <span v-if="companyProfile.name" class="account-company__name" :title="companyProfile.name">
            <i class="fa fa-building"></i> {{ companyProfile.name }}
          </span>
          <span v-else class="account-company__placeholder" @click.stop="openCompanyDialog">
            <i class="fa fa-exclamation-circle"></i> 尚未绑定公司，点击填写
          </span>
          <button type="button" class="account-company__goto" @click.stop="openCompanyDialog">
            <i class="fa fa-pencil"></i> 编辑
          </button>
        </div>
        <div class="account-tags">
          <span>{{ user.userName || "未识别账号" }}</span>
          <span
            class="account-tag--dept"
            :class="{ 'is-empty': !user.dept?.deptName }"
            @click.stop="openDeptDialog"
            title="点击编辑所属部门"
          >
            <i class="fa" :class="user.dept?.deptName ? 'fa-sitemap' : 'fa-exclamation-triangle'"></i>
            {{ user.dept?.deptName || "点击绑定部门" }}
            <i class="fa fa-pencil account-tag__edit"></i>
          </span>
        </div>

        <dl class="account-facts">
          <div
            v-for="item in identityFacts"
            :key="item.label"
            class="account-facts__row"
            :class="{ 'is-editable': item.editable }"
            @click="
              item.editable && item.action === 'editCompany'
                ? openCompanyDialog()
                : item.editable && item.action === 'editDept'
                ? openDeptDialog()
                : item.editable && item.action === 'goSettings'
                ? goSettings()
                : null
            "
          >
            <dt>
              <span>{{ item.label }}</span>
              <i
                v-if="item.editable && (item.action === 'editCompany' || item.action === 'editDept')"
                class="fa fa-pencil account-facts__edit-icon"
                title="点击编辑"
              ></i>
            </dt>
            <dd>
              <template v-if="!item.editable || item.value">{{ item.value || "未填写" }}</template>
              <span v-else class="account-facts__edit">
                {{
                  item.action === "editCompany"
                    ? "点击填写企业信息"
                    : item.action === "editDept"
                    ? "点击绑定部门"
                    : "去企业设置填写"
                }}
                <i class="fa fa-angle-right"></i>
              </span>
            </dd>
          </div>
        </dl>
      </aside>

      <main class="account-content">
        <section class="account-panel">
          <div class="panel-head">
            <div>
              <span>BASIC INFO</span>
              <h3>账号资料</h3>
              <p>用于账号识别、业务通知和企业人员联系。</p>
            </div>
            <el-button class="primary-action" type="primary" :loading="saving" @click="submitProfile">
              保存资料
            </el-button>
          </div>

          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-position="top" class="account-form">
            <div class="form-grid">
              <el-form-item label="用户昵称" prop="nickName">
                <el-input v-model="profileForm.nickName" maxlength="30" placeholder="请输入联系人姓名或昵称">
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="手机号码" prop="phonenumber">
                <el-input v-model="profileForm.phonenumber" maxlength="11" placeholder="请输入常用手机号码">
                  <template #prefix><el-icon><Cellphone /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model="profileForm.email" maxlength="50" placeholder="请输入工作邮箱">
                  <template #prefix><el-icon><Message /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="性别" class="gender-item">
                <el-radio-group v-model="profileForm.sex">
                  <el-radio value="0">男</el-radio>
                  <el-radio value="1">女</el-radio>
                  <el-radio value="2">保密</el-radio>
                </el-radio-group>
              </el-form-item>
            </div>
          </el-form>
        </section>

        <section class="account-panel">
          <div class="panel-head">
            <div>
              <span>SECURITY</span>
              <h3>密码安全</h3>
              <p>定期更新密码，降低企业账号被盗用的风险。</p>
            </div>
            <div class="safe-badge">
              <el-icon><Lock /></el-icon>
              <span>已启用密码登录</span>
            </div>
          </div>

          <el-form ref="pwdRef" :model="passwordForm" :rules="passwordRules" label-position="top" class="account-form">
            <div class="form-grid form-grid--password">
              <el-form-item label="当前密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
                <div class="password-strength" :class="`is-${passwordStrength.level}`">
                  <span><i></i><i></i><i></i></span>
                  <small>{{ passwordStrength.text }}</small>
                </div>
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              <div class="password-action">
                <div class="security-note">
                  <el-icon><CircleCheck /></el-icon>
                  <span>建议使用 8 位以上，包含字母、数字和特殊字符的密码</span>
                </div>
                <el-button class="secondary-action" :loading="passwordSaving" @click="submitPassword">
                  修改密码
                </el-button>
              </div>
            </div>
          </el-form>
        </section>
      </main>
    </section>

    <el-dialog
      v-model="companyDialog"
      :close-on-click-modal="false"
      destroy-on-close
      width="min(680px, calc(100vw - 32px))"
      class="company-edit-dialog"
      draggable
    >
      <template #header>
        <div class="company-dialog-head">
          <div class="company-dialog-head__icon">
            <i class="fa fa-building"></i>
          </div>
          <div>
            <span class="company-dialog-head__eyebrow">ENTERPRISE PROFILE</span>
            <h3>编辑企业信息</h3>
            <p>公司名称将用于岗位来源展示，保存后立即生效。</p>
          </div>
        </div>
      </template>

      <el-form
        ref="companyFormRef"
        :model="companyForm"
        :rules="companyRules"
        label-position="top"
        class="company-dialog-form"
      >
        <div class="company-dialog-grid">
          <el-form-item label="公司全称" prop="name" required>
            <el-input
              v-model="companyForm.name"
              maxlength="80"
              placeholder="例：职引科技有限公司"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-form-item label="公司简称">
            <el-input
              v-model="companyForm.shortName"
              maxlength="24"
              placeholder="例：职引科技"
              show-word-limit
              clearable
            />
          </el-form-item>

          <el-form-item label="所属行业（可多选）" prop="industry" required>
            <el-select
              v-model="companyForm.industry"
              multiple
              filterable
              allow-create
              default-first-option
              collapse-tags
              :max-collapse-tags="3"
              placeholder="选择或输入行业，回车添加新行业"
              style="width: 100%"
            >
              <el-option
                v-for="item in defaultIndustryOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="企业规模">
            <el-select
              v-model="companyForm.scale"
              placeholder="请选择企业规模"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="item in scaleOptions"
                :key="item"
                :label="item"
                :value="item"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="成立年份">
            <el-date-picker
              v-model="companyForm.foundedYear"
              type="year"
              value-format="YYYY"
              placeholder="请选择成立年份"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="企业标签（可多选/可创建）">
            <el-select
              v-model="companyForm.tags"
              multiple
              filterable
              allow-create
              default-first-option
              collapse-tags
              :max-collapse-tags="4"
              placeholder="如：技术驱动/弹性办公/双休/六险一金"
              style="width: 100%"
            >
              <el-option label="技术驱动" value="技术驱动" />
              <el-option label="弹性办公" value="弹性办公" />
              <el-option label="周末双休" value="周末双休" />
              <el-option label="六险一金" value="六险一金" />
              <el-option label="年终奖金" value="年终奖金" />
              <el-option label="人才公寓" value="人才公寓" />
              <el-option label="上市企业" value="上市企业" />
              <el-option label="独角兽" value="独角兽" />
              <el-option label="国企" value="国企" />
              <el-option label="外企" value="外企" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="企业简介">
          <el-input
            v-model="companyForm.intro"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 8 }"
            maxlength="1200"
            show-word-limit
            placeholder="填写主营业务、核心产品、服务客户、技术方向、组织文化、招聘亮点等，越完整匹配越准确。"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="company-dialog-footer">
          <el-button @click="companyDialog = false">取消</el-button>
          <el-button
            type="primary"
            :loading="companySaving"
            @click="saveCompanyDialog"
          >
            保存企业信息
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="deptDialog"
      :close-on-click-modal="false"
      destroy-on-close
      width="min(520px, calc(100vw - 32px))"
      class="dept-edit-dialog"
    >
      <template #header>
        <div class="dept-dialog-head">
          <div class="dept-dialog-head__icon">
            <i class="fa fa-sitemap"></i>
          </div>
          <div>
            <span class="dept-dialog-head__eyebrow">DEPARTMENT BINDING</span>
            <h3>填写所属部门</h3>
            <p>直接输入部门名称即可，管理员无需预先创建，系统会自动绑定并生效。</p>
          </div>
        </div>
      </template>

      <el-form
        ref="deptFormRef"
        :model="deptForm"
        :rules="deptRules"
        label-position="top"
        class="dept-dialog-form"
        @submit.prevent="saveDeptDialog"
      >
        <el-form-item label="部门名称" prop="deptName" required>
          <el-input
            ref="deptInputRef"
            v-model="deptForm.deptName"
            maxlength="60"
            show-word-limit
            placeholder="例：招聘一组 / 产品研发部 / 品牌市场部"
            clearable
            @keyup.enter="saveDeptDialog"
          >
            <template #prefix>
              <i class="fa fa-building-o" style="color: #94a3b8;"></i>
            </template>
          </el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dept-dialog-footer">
          <el-button @click="deptDialog = false">取消</el-button>
          <el-button
            type="primary"
            :loading="deptSaving"
            @click="saveDeptDialog"
          >
            绑定并保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  ArrowLeft,
  Briefcase,
  Cellphone,
  CircleCheck,
  Lock,
  Message,
  OfficeBuilding,
  Postcard,
  User,
} from "@element-plus/icons-vue";
import useUserStore from "@/store/modules/user";
import { getUserProfile, updateUserProfile, updateUserPwd, bindOwnDept } from "@/api/system/user";
import { getManagementSettings, saveManagementSettings } from "@/api/enterprise/settings";

const router = useRouter();
const userStore = useUserStore();
const loading = ref(false);
const saving = ref(false);
const passwordSaving = ref(false);
const profileRef = ref(null);
const pwdRef = ref(null);
const user = ref({});
const roleGroup = ref("");
const postGroup = ref("");
const companyProfile = ref({}); // 企业主体信息：公司名称/简称/行业等，来自企业设置
const companySettings = ref({}); // 完整 settings 对象，用于保存时完整回写
const companyDialog = ref(false);
const companySaving = ref(false);
const companyFormRef = ref(null);
const deptDialog = ref(false);
const deptSaving = ref(false);
const deptFormRef = ref(null);
const deptInputRef = ref(null);
const deptForm = reactive({
  deptName: "",
});

const deptRules = {
  deptName: [
    { required: true, message: "请输入部门名称", trigger: "blur" },
    { min: 1, max: 60, message: "部门名称长度在 1 到 60 个字符之间", trigger: "blur" },
  ],
};

const defaultIndustryOptions = [
  "互联网/信息技术",
  "人工智能/大数据",
  "金融科技",
  "新能源/新材料",
  "生物医药/医疗健康",
  "智能硬件/智能制造",
  "教育科技",
  "电子商务",
  "企业服务/SaaS",
  "文化传媒/内容",
  "游戏电竞",
  "消费零售/品牌",
  "咨询/法律/财会",
  "建筑地产/工程",
  "物流供应链",
  "人力资源服务",
];

const scaleOptions = [
  "20人以下",
  "20-99人",
  "100-499人",
  "500-999人",
  "1000-4999人",
  "5000-9999人",
  "10000人以上",
];

const companyForm = reactive({
  name: "",
  shortName: "",
  industry: [],
  scale: "",
  foundedYear: "",
  tags: [],
  intro: "",
});

const companyRules = {
  name: [
    { required: true, message: "公司名称不能为空", trigger: "blur" },
    { min: 2, max: 80, message: "公司名称长度在 2 到 80 个字符之间", trigger: "blur" },
  ],
  industry: [
    { required: true, type: "array", min: 1, message: "请至少选择或填写一个所属行业", trigger: "change" },
  ],
};

const profileForm = reactive({
  nickName: "",
  phonenumber: "",
  email: "",
  sex: "2",
});

const passwordForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmPassword: "",
});

const profileRules = {
  nickName: [{ required: true, message: "用户昵称不能为空", trigger: "blur" }],
  email: [
    { required: true, message: "电子邮箱不能为空", trigger: "blur" },
    { type: "email", message: "请输入正确的电子邮箱", trigger: ["blur", "change"] },
  ],
  phonenumber: [
    { required: true, message: "手机号码不能为空", trigger: "blur" },
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" },
  ],
};

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error("两次输入的新密码不一致"));
    return;
  }
  callback();
};

const passwordRules = {
  oldPassword: [{ required: true, message: "当前密码不能为空", trigger: "blur" }],
  newPassword: [
    { required: true, message: "新密码不能为空", trigger: "blur" },
    { min: 6, max: 20, message: "长度需在 6 到 20 个字符之间", trigger: "blur" },
    { pattern: /^[^<>"'|\\]+$/, message: "不能包含非法字符：< > \" ' \\ |", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请确认新密码", trigger: "blur" },
    { validator: validateConfirmPassword, trigger: "blur" },
  ],
};

const profileChecklist = computed(() => [
  { label: "联系人", value: profileForm.nickName },
  { label: "手机号码", value: profileForm.phonenumber },
  { label: "电子邮箱", value: profileForm.email },
  { label: "所属部门", value: user.value.dept?.deptName },
  { label: "企业信息", value: companyProfile.value.name },
]);

const completion = computed(() => {
  const completed = profileChecklist.value.filter((item) => Boolean(item.value)).length;
  return Math.round((completed / profileChecklist.value.length) * 100);
});

const incompleteItems = computed(() =>
  profileChecklist.value.filter((item) => !item.value).map((item) => item.label)
);

const contactComplete = computed(() => Boolean(profileForm.phonenumber && profileForm.email));

const passwordStrength = computed(() => {
  const value = passwordForm.newPassword || "";
  if (!value) return { level: 0, text: "请输入新密码" };
  let score = 0;
  if (value.length >= 8) score += 1;
  if (/[A-Za-z]/.test(value) && /\d/.test(value)) score += 1;
  if (/[^A-Za-z\d]/.test(value)) score += 1;
  if (score <= 1) return { level: 1, text: "密码强度：较弱" };
  if (score === 2) return { level: 2, text: "密码强度：中等" };
  return { level: 3, text: "密码强度：较强" };
});

const summaryStats = computed(() => [
  {
    label: "资料完整度",
    value: `${completion.value}%`,
    hint: incompleteItems.value.length ? `仍有 ${incompleteItems.value.length} 项待完善` : "核心资料已完整",
    icon: CircleCheck,
    tone: completion.value === 100 ? "is-success" : "is-progress",
  },
  {
    label: "账号角色",
    value: roleGroup.value || "企业端",
    hint: postGroup.value || "企业招聘管理账号",
    icon: User,
    tone: "is-role",
  },
  {
    label: "联系方式",
    value: contactComplete.value ? "已完善" : "待完善",
    hint: contactComplete.value ? "手机与邮箱均已填写" : "请补全手机和工作邮箱",
    icon: Postcard,
    tone: contactComplete.value ? "is-success" : "is-warning",
  },
  {
    label: "账号状态",
    value: user.value.status === "1" ? "已停用" : "正常",
    hint: user.value.status === "1" ? "请联系管理员恢复" : "账号可正常使用",
    icon: Briefcase,
    tone: user.value.status === "1" ? "is-danger" : "is-success",
  },
]);

const identityFacts = computed(() => [
  { label: "登录账号", value: user.value.userName },
  { label: "所属部门", value: user.value.dept?.deptName, editable: true, action: "editDept" },
  { label: "岗位身份", value: postGroup.value },
  { label: "所属公司", value: companyProfile.value.name, editable: true, action: "editCompany" },
  { label: "创建时间", value: user.value.createTime },
]);

function syncProfileForm(data) {
  profileForm.nickName = data.nickName || "";
  profileForm.phonenumber = data.phonenumber || "";
  profileForm.email = data.email || "";
  profileForm.sex = data.sex || "2";
}

async function loadProfile() {
  loading.value = true;
  try {
    const response = await getUserProfile();
    user.value = response.data || {};
    roleGroup.value = response.roleGroup || "";
    postGroup.value = response.postGroup || "";
    syncProfileForm(user.value);
  } finally {
    loading.value = false;
  }
}

async function loadCompanyProfile() {
  try {
    const response = await getManagementSettings();
    const settings = (response?.data || response || {});
    companySettings.value = settings;
    companyProfile.value = settings.profile || {};
  } catch (e) {
    companySettings.value = {};
    companyProfile.value = {};
  }
}

function openCompanyDialog() {
  Object.assign(companyForm, {
    name: companyProfile.value.name || "",
    shortName: companyProfile.value.shortName || "",
    industry: Array.isArray(companyProfile.value.industry) ? [...companyProfile.value.industry] : [],
    scale: companyProfile.value.scale || "",
    foundedYear: companyProfile.value.foundedYear || "",
    tags: Array.isArray(companyProfile.value.tags) ? [...companyProfile.value.tags] : [],
    intro: companyProfile.value.intro || "",
  });
  companyFormRef.value?.clearValidate?.();
  companyDialog.value = true;
}

async function saveCompanyDialog() {
  const valid = await companyFormRef.value?.validate().catch(() => false);
  if (!valid) return;
  companySaving.value = true;
  try {
    const payload = {
      ...(companySettings.value || {}),
      profile: {
        ...((companySettings.value || {}).profile || {}),
        name: companyForm.name.trim(),
        shortName: companyForm.shortName.trim(),
        industry: companyForm.industry,
        scale: companyForm.scale || "",
        foundedYear: companyForm.foundedYear || "",
        tags: companyForm.tags,
        intro: companyForm.intro || "",
      },
    };
    const response = await saveManagementSettings(payload);
    const settings = (response?.data || response || {});
    companySettings.value = settings?.success ? payload : settings;
    companyProfile.value = (settings?.success ? payload.profile : settings.profile) || {};
    companyDialog.value = false;
    ElMessage.success("企业信息已保存");
  } finally {
    companySaving.value = false;
  }
}

async function openDeptDialog() {
  deptForm.deptName = user.value.dept?.deptName || "";
  deptFormRef.value?.clearValidate?.();
  companyDialog.value = false;
  deptDialog.value = true;
  nextTick(() => {
    deptInputRef.value?.focus?.();
    if (deptForm.deptName) {
      deptInputRef.value?.select?.();
    }
  });
}

async function saveDeptDialog() {
  const valid = await deptFormRef.value?.validate().catch(() => false);
  if (!valid) return;
  const rawName = String(deptForm.deptName || "").trim();
  if (!rawName) {
    ElMessage.warning("部门名称不能为空");
    return;
  }
  deptSaving.value = true;
  try {
    const response = await bindOwnDept({ deptName: rawName });
    const data = (response?.data && typeof response?.data === "object") ? response.data : response || {};
    const finalName = data?.deptName || rawName;
    const finalId = data?.deptId;
    user.value = {
      ...(user.value || {}),
      dept: {
        ...((user.value && user.value.dept) || {}),
        deptId: finalId ?? (user.value?.dept?.deptId),
        deptName: finalName,
      },
    };
    deptDialog.value = false;
    ElMessage.success(`已绑定部门：${finalName}`);
  } catch (e) {
    const msg = e?.message || e?.msg || "绑定部门失败，请稍后重试";
    ElMessage.error(msg);
  } finally {
    deptSaving.value = false;
  }
}

async function submitProfile() {
  const valid = await profileRef.value?.validate().catch(() => false);
  if (!valid) return;
  saving.value = true;
  try {
    await updateUserProfile({ ...profileForm });
    user.value = { ...user.value, ...profileForm };
    userStore.nickName = profileForm.nickName;
    ElMessage.success("账号资料已保存");
  } finally {
    saving.value = false;
  }
}

async function submitPassword() {
  const valid = await pwdRef.value?.validate().catch(() => false);
  if (!valid) return;
  passwordSaving.value = true;
  try {
    await updateUserPwd(passwordForm.oldPassword, passwordForm.newPassword);
    Object.assign(passwordForm, { oldPassword: "", newPassword: "", confirmPassword: "" });
    pwdRef.value?.clearValidate();
    ElMessage.success("密码已更新");
  } finally {
    passwordSaving.value = false;
  }
}

function goBack() {
  if (window.history.length > 1) {
    router.back();
    return;
  }
  router.push("/enterprise");
}

function goSettings() {
  router.push("/enterprise/settings/profile");
}

onMounted(() => {
  loadProfile();
  loadCompanyProfile();
});
</script>

<style scoped lang="scss">
.enterprise-account-page {
  width: min(100%, 1360px);
  margin: 0 auto;
  padding: 16px 0 32px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.enterprise-account-page > * {
  min-width: 0;
}

.account-header {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  align-items: center;
  gap: 18px;
  padding: 22px 24px;
  border: 1px solid #dcebf1;
  border-radius: 14px;
  background:
    linear-gradient(135deg, rgba(14, 130, 151, 0.94), rgba(15, 118, 110, 0.94)),
    linear-gradient(90deg, #0e8297, #22b8c7);
  color: #ffffff;
  box-shadow: 0 16px 34px rgba(14, 130, 151, 0.16);
}

.back-button,
.settings-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  min-height: 40px;
  border-radius: 999px;
  font-weight: 800;
}

.back-button {
  padding: 0 16px;
  border: 1px solid rgba(255, 255, 255, 0.32);
  color: #ffffff;
  background: rgba(255, 255, 255, 0.14);
  cursor: pointer;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.22);
}

.settings-button.el-button,
:deep(.settings-button.el-button) {
  min-height: 40px !important;
  padding: 0 18px !important;
  border-radius: 999px !important;
  color: #0f766e !important;
  background: #ffffff !important;
  border: 0 !important;
  font-weight: 800 !important;
}

.account-header__title {
  min-width: 0;
}

.account-header__title span {
  display: inline-flex;
  color: #c7fbff;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.1em;
}

.account-header__title h1 {
  margin: 5px 0 6px;
  font-size: 25px;
  line-height: 1.2;
}

.account-header__title p {
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
  font-size: 13px;
}

.account-summary {
  display: grid !important;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px !important;
  margin: 0 !important;
}

.account-summary article,
.account-card,
.account-panel {
  border: 1px solid #e2ebf0;
  border-radius: 14px;
  background: #ffffff;
  box-shadow: 0 10px 26px rgba(15, 23, 42, 0.05);
  min-width: 0;
}

.account-summary article {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 88px;
  padding: 16px 18px;
  margin: 0 !important;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.account-summary article:hover {
  transform: translateY(-2px);
  box-shadow: 0 15px 32px rgba(15, 23, 42, 0.08);
}

.account-summary article::after {
  content: "";
  position: absolute;
  right: -20px;
  bottom: -26px;
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: rgba(14, 130, 151, 0.05);
}

.account-summary .el-icon {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 12px;
  color: #0e8297;
  background: #ecfeff;
  font-size: 19px;
}

.account-summary strong,
.account-summary span {
  display: block;
}

.account-summary strong {
  color: #164957;
  font-size: 18px;
  font-weight: 900;
  overflow-wrap: anywhere;
}

.account-summary span {
  margin-top: 3px;
  color: #71858e;
  font-size: 12px;
  font-weight: 700;
}

.account-summary small {
  display: block;
  margin-top: 2px;
  color: #9aabb3;
  font-size: 10px;
  line-height: 1.35;
}

.account-summary article.is-success .el-icon {
  color: #0f766e;
  background: #ecfdf5;
}

.account-summary article.is-warning .el-icon {
  color: #c76a08;
  background: #fff7e6;
}

.account-summary article.is-danger .el-icon {
  color: #dc2626;
  background: #fef2f2;
}

.account-summary article.is-role .el-icon {
  color: #2563eb;
  background: #eff6ff;
}

.account-layout {
  display: grid !important;
  grid-template-columns: 292px minmax(0, 1fr);
  gap: 20px !important;
  align-items: stretch;
  margin: 0 !important;
}

.account-layout > * {
  min-width: 0;
}

.account-card {
  position: relative;
  height: 100%;
  box-sizing: border-box;
  padding: 30px 24px 24px;
  text-align: center;
  overflow: hidden;
}

.account-card::before {
  content: "";
  position: absolute;
  inset: 0 0 auto;
  height: 4px;
  background: linear-gradient(90deg, #0e8297, #22b8c7, #0f766e);
}

.account-card h2 {
  margin: 0;
  color: #164957;
  font-size: 20px;
  line-height: 1.25;
  overflow-wrap: anywhere;
}

.account-card p {
  margin: 7px 0 16px;
  color: #71858e;
  font-size: 13px;
  font-weight: 700;
}

.profile-progress {
  padding: 13px 14px;
  margin-bottom: 14px;
  border: 1px solid #dcecf0;
  border-radius: 13px;
  text-align: left;
  background: linear-gradient(135deg, #f8fdfe 0%, #f0fdfa 100%);
}

.profile-progress__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  color: #476572;
  font-size: 12px;
}

.profile-progress__head span {
  color: #0e8297;
  font-size: 13px;
  font-weight: 900;
}

.profile-progress__track {
  height: 6px;
  margin: 9px 0 8px;
  overflow: hidden;
  border-radius: 999px;
  background: #dcebed;
}

.profile-progress__track i {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: linear-gradient(90deg, #0e8297, #2bc4c9);
  box-shadow: 0 0 12px rgba(34, 184, 199, 0.28);
  transition: width 0.3s ease;
}

.profile-progress small {
  display: block;
  color: #8499a2;
  font-size: 10.5px;
  line-height: 1.55;
}

.profile-progress small.is-complete {
  color: #0f766e;
}

.account-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 18px;
  border-bottom: 1px solid #edf3f6;
}

.account-company {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  align-items: center;
  gap: 10px;
  padding: 12px 13px;
  margin-bottom: 14px;
  border-radius: 13px;
  text-align: left;
  background: linear-gradient(135deg, #ecfeff 0%, #eff6ff 100%);
  border: 1px solid rgba(14, 130, 151, 0.18);
}

.account-company__name {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  color: #0f5a6a;
  font-size: 13px;
  font-weight: 850;
  line-height: 1.4;
}

.account-company__placeholder {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #b45309;
  font-size: 12px;
  font-weight: 800;
  cursor: pointer;
}

.account-company__goto {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-height: 28px;
  padding: 0 11px;
  border: 0;
  border-radius: 999px;
  color: #ffffff;
  background: linear-gradient(135deg, #0e8297 0%, #0f766e 100%);
  font-size: 12px;
  font-weight: 800;
  cursor: pointer;
  box-shadow: 0 6px 14px -4px rgba(14, 130, 151, 0.55);
  white-space: nowrap;
}

.account-tags span {
  max-width: 100%;
  min-height: 28px;
  display: inline-flex;
  align-items: center;
  padding: 0 11px;
  border-radius: 999px;
  color: #0e8297;
  background: #ecfeff;
  border: 1px solid rgba(14, 130, 151, 0.16);
  font-size: 12px;
  font-weight: 800;
  overflow-wrap: anywhere;
}

.account-tag--dept {
  cursor: pointer;
  gap: 6px;
  transition: all 0.18s ease;
}

.account-tag--dept:hover {
  border-color: #0e8297 !important;
  transform: translateY(-1px);
}

.account-tag--dept.is-empty {
  color: #b45309 !important;
  background: #fffbeb !important;
  border-color: rgba(217, 119, 6, 0.25) !important;
}

.account-tag--dept.is-empty:hover {
  border-color: #d97706 !important;
}

.account-tag__edit {
  font-size: 11px;
  opacity: 0.85;
  margin-left: 2px;
}

.account-facts {
  display: grid;
  gap: 0;
  margin: 18px 0 0;
  text-align: left;
}

.account-facts__row {
  display: grid;
  grid-template-columns: 72px minmax(0, 1fr);
  align-items: center;
  gap: 10px;
  min-height: 48px;
  padding: 8px 4px;
  border-bottom: 1px solid #edf3f6;
  transition: background 0.18s ease;
}

.account-facts__row:last-child {
  border-bottom: 0;
}

.account-facts__row.is-editable {
  cursor: pointer;
}

.account-facts__row.is-editable:hover {
  background: #f0fafb;
  border-radius: 9px;
}

.account-facts dt {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #71858e;
  font-size: 12px;
  font-weight: 700;
}

.account-facts__edit-icon {
  color: #0e8297;
  font-size: 12px;
  opacity: 0.8;
}

.account-facts dd {
  margin: 0;
  color: #164957;
  font-size: 14px;
  font-weight: 850;
  text-align: right;
  overflow-wrap: anywhere;
}

.account-facts__edit {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #0e8297;
  font-size: 13px;
  font-weight: 800;
}

.account-content {
  display: grid;
  grid-template-rows: repeat(2, minmax(0, 1fr));
  gap: 18px;
  height: 100%;
}

.account-panel {
  height: 100%;
  box-sizing: border-box;
  padding: 24px;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.panel-head span:first-child {
  color: #0e8297;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.1em;
}

.panel-head h3 {
  margin: 5px 0 0;
  color: #164957;
  font-size: 20px;
  line-height: 1.2;
}

.panel-head p {
  margin: 7px 0 0;
  color: #82959e;
  font-size: 12px;
  line-height: 1.5;
}

.primary-action.el-button,
:deep(.primary-action.el-button) {
  min-height: 40px !important;
  padding: 0 18px !important;
  border-radius: 999px !important;
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 100%) !important;
  border: none !important;
  font-weight: 800 !important;
  box-shadow: 0 12px 26px rgba(14, 130, 151, 0.18) !important;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 18px;
}

.form-grid--password {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.account-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.account-form :deep(.el-form-item__label) {
  color: #536b78;
  font-size: 13px;
  font-weight: 800;
}

.account-form :deep(.el-input__wrapper) {
  min-height: 44px;
  border-radius: 12px;
  background: #f8fbfd;
  box-shadow: inset 0 0 0 1px #dde8ee;
  transition: background 0.18s ease, box-shadow 0.18s ease;
}

.account-form :deep(.el-input__wrapper:hover) {
  box-shadow: inset 0 0 0 1px #a9d6df;
}

.account-form :deep(.el-input__wrapper.is-focus) {
  background: #ffffff;
  box-shadow: inset 0 0 0 1.5px #0e8297, 0 0 0 3px rgba(14, 130, 151, 0.08);
}

.account-form :deep(.el-input__prefix) {
  color: #74a0a8;
}

.gender-item :deep(.el-form-item__content) {
  min-height: 44px;
  display: flex;
  align-items: center;
}

.account-form :deep(.el-radio__input.is-checked .el-radio__inner) {
  border-color: #0e8297;
  background: #0e8297;
}

.account-form :deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #0e8297;
}

.safe-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 34px;
  padding: 0 12px;
  border-radius: 999px;
  color: #0f766e;
  background: #ecfdf5;
  border: 1px solid #cdebdc;
  font-size: 12px;
  font-weight: 800;
}

.password-action {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding-top: 2px;
}

.security-note {
  min-width: 0;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: #7b9099;
  font-size: 11px;
  line-height: 1.5;
}

.security-note .el-icon {
  flex: 0 0 auto;
  color: #0f9b85;
  font-size: 15px;
}

.password-strength {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 7px;
}

.password-strength > span {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 4px;
}

.password-strength i {
  height: 3px;
  border-radius: 999px;
  background: #e4ecef;
}

.password-strength small {
  min-width: 78px;
  color: #93a5ad;
  font-size: 10px;
  text-align: right;
}

.password-strength.is-1 i:nth-child(1) {
  background: #ef6461;
}

.password-strength.is-2 i:nth-child(-n + 2) {
  background: #f59e0b;
}

.password-strength.is-3 i {
  background: #15a889;
}

.secondary-action.el-button,
:deep(.secondary-action.el-button) {
  min-width: 142px;
  min-height: 44px !important;
  border-radius: 999px !important;
  color: #0e8297 !important;
  border-color: #cde7ee !important;
  background: #ffffff !important;
  font-weight: 800 !important;
}

@media (max-width: 1180px) {
  .account-summary {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .account-layout {
    grid-template-columns: 1fr;
  }

  .account-card {
    height: auto;
  }

  .account-content {
    grid-template-rows: auto;
    height: auto;
  }

  .form-grid--password {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .account-header {
    grid-template-columns: 1fr;
  }

  .back-button,
  .settings-button.el-button,
  :deep(.settings-button.el-button) {
    width: fit-content;
  }

  .account-summary,
  .form-grid,
  .form-grid--password {
    grid-template-columns: 1fr;
  }

  .panel-head {
    flex-direction: column;
  }

  .primary-action.el-button,
  :deep(.primary-action.el-button) {
    width: 100%;
  }

  .password-action {
    align-items: stretch;
    flex-direction: column;
  }

  .secondary-action.el-button,
  :deep(.secondary-action.el-button) {
    width: 100%;
  }
}

.company-edit-dialog :deep(.el-dialog) {
  border-radius: 22px !important;
  overflow: hidden;
  box-shadow: 0 36px 80px -24px rgba(14, 130, 151, 0.35);
}

.company-edit-dialog :deep(.el-dialog__header) {
  padding: 22px 26px 8px;
  margin: 0;
}

.company-edit-dialog :deep(.el-dialog__body) {
  padding: 14px 26px 4px;
}

.company-edit-dialog :deep(.el-dialog__footer) {
  padding: 4px 26px 24px;
}

.company-dialog-head {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  align-items: center;
  gap: 14px;
}

.company-dialog-head__icon {
  width: 52px;
  height: 52px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  color: #ffffff;
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 50%, #0f766e 100%);
  box-shadow: 0 10px 22px -10px rgba(14, 130, 151, 0.7);
  font-size: 22px;
}

.company-dialog-head__eyebrow {
  display: inline-flex;
  color: #0e8297;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.company-dialog-head h3 {
  margin: 4px 0 2px;
  color: #114251;
  font-size: 20px;
  font-weight: 900;
  line-height: 1.2;
}

.company-dialog-head p {
  margin: 0;
  color: #6c8490;
  font-size: 12.5px;
  line-height: 1.55;
}

.company-dialog-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 18px;
}

.company-dialog-form :deep(.el-form-item) {
  margin-bottom: 14px;
}

.company-dialog-form :deep(.el-form-item__label) {
  color: #4f6570;
  font-size: 13px;
  font-weight: 800;
  padding-bottom: 6px;
}

.company-dialog-form :deep(.el-input__wrapper),
.company-dialog-form :deep(.el-textarea__inner),
.company-dialog-form :deep(.el-select__wrapper),
.company-dialog-form :deep(.el-date-editor.el-input__wrapper) {
  min-height: 44px;
  border-radius: 14px !important;
  background: #f8fbfd !important;
  box-shadow: inset 0 0 0 1px #dde8ee !important;
  transition: all 0.18s ease;
}

.company-dialog-form :deep(.el-input__wrapper:hover),
.company-dialog-form :deep(.el-textarea__inner:hover),
.company-dialog-form :deep(.el-select__wrapper:hover),
.company-dialog-form :deep(.el-date-editor.el-input__wrapper:hover) {
  box-shadow: inset 0 0 0 1px #a9d6df !important;
}

.company-dialog-form :deep(.el-input__wrapper.is-focus),
.company-dialog-form :deep(.el-textarea__inner:focus),
.company-dialog-form :deep(.el-select__wrapper.is-focused),
.company-dialog-form :deep(.el-date-editor.el-input__wrapper.is-focus) {
  box-shadow: inset 0 0 0 1.5px #0e8297 !important;
  background: #ffffff !important;
}

.company-dialog-form :deep(.el-textarea__inner) {
  min-height: 110px !important;
  line-height: 1.75;
}

.company-dialog-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.company-dialog-footer .el-button {
  min-height: 42px !important;
  padding: 0 20px !important;
  border-radius: 999px !important;
  font-weight: 800 !important;
}

.company-dialog-footer .el-button--primary {
  background: linear-gradient(135deg, #0e8297 0%, #22b8c7 100%) !important;
  border: none !important;
  box-shadow: 0 12px 26px rgba(14, 130, 151, 0.2) !important;
}

@media (max-width: 640px) {
  .company-dialog-head {
    grid-template-columns: 1fr;
  }

  .company-dialog-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .company-edit-dialog :deep(.el-dialog__header),
  .company-edit-dialog :deep(.el-dialog__body),
  .company-edit-dialog :deep(.el-dialog__footer) {
    padding-left: 18px;
    padding-right: 18px;
  }
}

.dept-edit-dialog :deep(.el-dialog) {
  border-radius: 22px !important;
  overflow: hidden;
  box-shadow: 0 36px 80px -24px rgba(14, 130, 151, 0.35);
}

.dept-edit-dialog :deep(.el-dialog__header) {
  padding: 22px 26px 6px;
  margin: 0;
}

.dept-edit-dialog :deep(.el-dialog__body) {
  padding: 14px 26px 4px;
}

.dept-edit-dialog :deep(.el-dialog__footer) {
  padding: 4px 26px 24px;
}

.dept-dialog-head {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  align-items: center;
  gap: 14px;
}

.dept-dialog-head__icon {
  width: 48px;
  height: 48px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  color: #ffffff;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 50%, #0ea5e9 100%);
  box-shadow: 0 10px 22px -10px rgba(99, 102, 241, 0.7);
  font-size: 20px;
}

.dept-dialog-head__eyebrow {
  display: inline-flex;
  color: #6366f1;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.dept-dialog-head h3 {
  margin: 4px 0 2px;
  color: #1e293b;
  font-size: 19px;
  font-weight: 900;
  line-height: 1.2;
}

.dept-dialog-head p {
  margin: 0;
  color: #64748b;
  font-size: 12.5px;
  line-height: 1.55;
}

.dept-dialog-form :deep(.el-form-item) {
  margin-bottom: 12px;
}

.dept-dialog-form :deep(.el-form-item__label) {
  color: #475569;
  font-size: 13px;
  font-weight: 800;
  padding-bottom: 6px;
}

.dept-dialog-form :deep(.el-select__wrapper),
.dept-dialog-form :deep(.tree-select__wrapper),
.dept-dialog-form :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 14px !important;
  background: #f8fafc !important;
  box-shadow: inset 0 0 0 1px #e2e8f0 !important;
  transition: all 0.18s ease;
}

.dept-dialog-form :deep(.el-input__wrapper .el-input__inner) {
  font-weight: 700;
  font-size: 15px;
  color: #1e293b;
}

.dept-dialog-form :deep(.el-select__wrapper:hover),
.dept-dialog-form :deep(.el-input__wrapper:hover) {
  box-shadow: inset 0 0 0 1px #a5b4fc !important;
}

.dept-dialog-form :deep(.el-select__wrapper.is-focused),
.dept-dialog-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: inset 0 0 0 1.5px #6366f1 !important;
  background: #ffffff !important;
}

.dept-tree-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 28px 16px;
  color: #94a3b8;
  font-size: 12.5px;
  text-align: center;
}

.dept-tree-empty i {
  font-size: 28px;
  color: #cbd5e1;
}

.dept-dialog-tips {
  margin-top: 8px;
  padding: 14px 16px;
  border-radius: 16px;
  background: linear-gradient(135deg, #eef2ff 0%, #ecfeff 50%, #f0fdfa 100%);
  border: 1px solid #c7d2fe;
}

.dept-dialog-tips h4 {
  margin: 0 0 8px;
  color: #4338ca;
  font-size: 13px;
  font-weight: 900;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dept-dialog-tips ul {
  margin: 0;
  padding: 0 0 0 18px;
  color: #475569;
  font-size: 12.5px;
  line-height: 1.85;
}

.dept-dialog-tips strong {
  color: #1e1b4b;
  font-weight: 900;
}

.dept-preview {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 14px;
  background: linear-gradient(135deg, #ecfdf5 0%, #eff6ff 100%);
  border: 1px solid #d1fae5;
}

.dept-preview__label {
  color: #475569;
  font-size: 12.5px;
  font-weight: 800;
}

.dept-dialog-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.dept-dialog-footer .el-button {
  min-height: 42px !important;
  padding: 0 20px !important;
  border-radius: 999px !important;
  font-weight: 800 !important;
}

.dept-dialog-footer .el-button--primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%) !important;
  border: none !important;
  box-shadow: 0 12px 26px rgba(99, 102, 241, 0.25) !important;
}

@media (max-width: 640px) {
  .dept-dialog-head {
    grid-template-columns: 1fr;
  }

  .dept-edit-dialog :deep(.el-dialog__header),
  .dept-edit-dialog :deep(.el-dialog__body),
  .dept-edit-dialog :deep(.el-dialog__footer) {
    padding-left: 18px;
    padding-right: 18px;
  }
}
</style>
