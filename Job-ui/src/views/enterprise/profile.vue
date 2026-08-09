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
      <article v-for="item in summaryStats" :key="item.label">
        <el-icon><component :is="item.icon" /></el-icon>
        <div>
          <strong>{{ item.value }}</strong>
          <span>{{ item.label }}</span>
        </div>
      </article>
    </section>

    <section class="account-layout">
      <aside class="account-card">
        <div class="account-avatar">{{ avatarText }}</div>
        <h2>{{ user.nickName || user.userName || "企业用户" }}</h2>
        <p>{{ roleGroup || "企业端账号" }}</p>
        <div class="account-tags">
          <span>{{ user.userName || "未识别账号" }}</span>
          <span>{{ user.dept?.deptName || "未绑定部门" }}</span>
        </div>

        <dl class="account-facts">
          <div v-for="item in identityFacts" :key="item.label">
            <dt>{{ item.label }}</dt>
            <dd>{{ item.value || "未填写" }}</dd>
          </div>
        </dl>
      </aside>

      <main class="account-content">
        <section class="account-panel">
          <div class="panel-head">
            <div>
              <span>BASIC INFO</span>
              <h3>账号资料</h3>
            </div>
            <el-button class="primary-action" type="primary" :loading="saving" @click="submitProfile">
              保存资料
            </el-button>
          </div>

          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-position="top" class="account-form">
            <div class="form-grid">
              <el-form-item label="用户昵称" prop="nickName">
                <el-input v-model="profileForm.nickName" maxlength="30" placeholder="请输入用户昵称" />
              </el-form-item>
              <el-form-item label="手机号码" prop="phonenumber">
                <el-input v-model="profileForm.phonenumber" maxlength="11" placeholder="请输入手机号码" />
              </el-form-item>
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model="profileForm.email" maxlength="50" placeholder="请输入电子邮箱" />
              </el-form-item>
              <el-form-item label="性别">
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
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              <div class="password-action">
                <el-button class="secondary-action" :loading="passwordSaving" @click="submitPassword">
                  修改密码
                </el-button>
              </div>
            </div>
          </el-form>
        </section>
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  ArrowLeft,
  Briefcase,
  CircleCheck,
  Lock,
  OfficeBuilding,
  Postcard,
  User,
} from "@element-plus/icons-vue";
import useUserStore from "@/store/modules/user";
import { getUserProfile, updateUserProfile, updateUserPwd } from "@/api/system/user";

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

const avatarText = computed(() => {
  const name = user.value.nickName || user.value.userName || "企";
  return String(name).slice(0, 1).toUpperCase();
});

const completion = computed(() => {
  const fields = [profileForm.nickName, profileForm.phonenumber, profileForm.email, user.value.dept?.deptName];
  return Math.round((fields.filter(Boolean).length / fields.length) * 100);
});

const summaryStats = computed(() => [
  { label: "资料完整度", value: `${completion.value}%`, icon: CircleCheck },
  { label: "账号角色", value: roleGroup.value || "企业端", icon: User },
  { label: "联系方式", value: profileForm.phonenumber ? "已填写" : "待完善", icon: Postcard },
  { label: "账号状态", value: user.value.status === "1" ? "停用" : "正常", icon: Briefcase },
]);

const identityFacts = computed(() => [
  { label: "登录账号", value: user.value.userName },
  { label: "所属部门", value: user.value.dept?.deptName },
  { label: "岗位身份", value: postGroup.value },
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

onMounted(loadProfile);
</script>

<style scoped lang="scss">
.enterprise-account-page {
  width: min(100%, 1360px);
  margin: 0 auto;
  gap: 18px;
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
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.account-summary article,
.account-card,
.account-panel {
  border: 1px solid #e2ebf0;
  border-radius: 14px;
  background: #ffffff;
  box-shadow: 0 10px 26px rgba(15, 23, 42, 0.05);
}

.account-summary article {
  display: flex;
  align-items: center;
  gap: 12px;
  min-height: 82px;
  padding: 16px 18px;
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

.account-layout {
  display: grid;
  grid-template-columns: 292px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.account-card {
  padding: 24px;
  text-align: center;
}

.account-avatar {
  width: 76px;
  height: 76px;
  display: grid;
  place-items: center;
  margin: 0 auto 14px;
  border-radius: 20px;
  color: #ffffff;
  background: linear-gradient(135deg, #0e8297, #22b8c7);
  box-shadow: 0 14px 28px rgba(14, 130, 151, 0.18);
  font-size: 30px;
  font-weight: 900;
}

.account-card h2 {
  margin: 0;
  color: #164957;
  font-size: 20px;
  line-height: 1.25;
  overflow-wrap: anywhere;
}

.account-card p {
  margin: 7px 0 14px;
  color: #71858e;
  font-size: 13px;
  font-weight: 700;
}

.account-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
  padding-bottom: 18px;
  border-bottom: 1px solid #edf3f6;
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

.account-facts {
  display: grid;
  gap: 13px;
  margin: 18px 0 0;
  text-align: left;
}

.account-facts dt {
  color: #71858e;
  font-size: 12px;
  font-weight: 700;
}

.account-facts dd {
  margin: 4px 0 0;
  color: #164957;
  font-size: 14px;
  font-weight: 850;
  overflow-wrap: anywhere;
}

.account-content {
  display: grid;
  gap: 18px;
}

.account-panel {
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
  grid-template-columns: repeat(3, minmax(0, 1fr)) 150px;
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
  display: flex;
  align-items: flex-end;
}

.secondary-action.el-button,
:deep(.secondary-action.el-button) {
  width: 100%;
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
}
</style>
