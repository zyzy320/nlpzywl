<!-- 系统管理员个人中心 -->
<template>
  <div v-loading="loading" class="admin-profile-page">
    <section class="admin-profile-hero">
      <div class="admin-profile-hero__copy">
        <span>ACCOUNT CENTER</span>
        <h1>个人中心</h1>
        <p>维护管理员账号资料、安全凭证与后台操作身份。</p>
      </div>
      <div class="admin-profile-hero__identity">
        <div class="admin-avatar">{{ avatarText }}</div>
        <div>
          <strong>{{ user.nickName || user.userName || "系统管理员" }}</strong>
          <span>{{ roleGroup || "管理员" }}</span>
        </div>
      </div>
    </section>

    <section class="admin-profile-grid">
      <aside class="admin-profile-panel admin-profile-panel--side">
        <div class="profile-card-head">
          <div class="profile-avatar-large">{{ avatarText }}</div>
          <h2>{{ user.nickName || "系统管理员" }}</h2>
          <p>{{ user.userName || "admin" }}</p>
        </div>
        <dl class="profile-info-list">
          <div v-for="item in profileFacts" :key="item.label">
            <dt><i :class="item.icon"></i>{{ item.label }}</dt>
            <dd>{{ item.value || "未填写" }}</dd>
          </div>
        </dl>
      </aside>

      <main class="admin-profile-main">
        <section class="admin-profile-panel">
          <div class="admin-section-head">
            <div>
              <span>PROFILE</span>
              <h2>基本资料</h2>
            </div>
            <button class="admin-save-button" type="button" :disabled="saving" @click="submitProfile">
              <i :class="saving ? 'fa fa-spinner fa-spin' : 'fa fa-check'"></i>
              {{ saving ? "保存中" : "保存资料" }}
            </button>
          </div>

          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-position="top" class="admin-profile-form">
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

        <section class="admin-profile-panel">
          <div class="admin-section-head">
            <div>
              <span>SECURITY</span>
              <h2>安全设置</h2>
            </div>
          </div>
          <el-form ref="pwdRef" :model="passwordForm" :rules="passwordRules" label-position="top" class="admin-password-form">
            <div class="form-grid">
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
                <button class="admin-outline-button" type="button" :disabled="passwordSaving" @click="submitPassword">
                  <i :class="passwordSaving ? 'fa fa-spinner fa-spin' : 'fa fa-lock'"></i>
                  {{ passwordSaving ? "提交中" : "修改密码" }}
                </button>
              </div>
            </div>
          </el-form>
        </section>

        <section class="admin-profile-panel">
          <div class="admin-section-head">
            <div>
              <span>STATUS</span>
              <h2>账号状态</h2>
            </div>
          </div>
          <div class="status-grid">
            <article v-for="item in statusCards" :key="item.label">
              <i :class="item.icon"></i>
              <div>
                <strong>{{ item.value }}</strong>
                <span>{{ item.label }}</span>
              </div>
            </article>
          </div>
        </section>
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import useUserStore from "@/store/modules/user";
import { getUserProfile, updateUserProfile, updateUserPwd } from "@/api/system/user";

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
  const name = user.value.nickName || user.value.userName || "管";
  return String(name).slice(0, 1).toUpperCase();
});

const profileFacts = computed(() => [
  { label: "账号名称", value: user.value.userName, icon: "fa fa-user-o" },
  { label: "所属部门", value: user.value.dept?.deptName, icon: "fa fa-sitemap" },
  { label: "岗位身份", value: postGroup.value, icon: "fa fa-id-badge" },
  { label: "创建时间", value: user.value.createTime, icon: "fa fa-calendar-o" },
]);

const statusCards = computed(() => [
  { label: "当前角色", value: roleGroup.value || "管理员", icon: "fa fa-shield" },
  { label: "资料完整度", value: `${profileCompletion.value}%`, icon: "fa fa-check-circle" },
  { label: "账号状态", value: user.value.status === "1" ? "停用" : "正常", icon: "fa fa-heartbeat" },
]);

const profileCompletion = computed(() => {
  const fields = [profileForm.nickName, profileForm.phonenumber, profileForm.email, user.value.dept?.deptName];
  return Math.round((fields.filter(Boolean).length / fields.length) * 100);
});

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
    ElMessage.success("个人资料已保存");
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

onMounted(loadProfile);
</script>

<style scoped lang="scss">
.admin-profile-page {
  display: grid;
  gap: 20px;
  color: #132238;
}

.admin-profile-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 26px 28px;
  border: 1px solid #dbe8f0;
  border-radius: 8px;
  background: linear-gradient(135deg, #0f172a 0%, #164e63 58%, #0f766e 100%);
  color: #fff;
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.14);
}

.admin-profile-hero__copy span,
.admin-section-head span {
  color: #67e8f9;
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.1em;
}

.admin-profile-hero h1 {
  margin: 7px 0 8px;
  font-size: 28px;
  line-height: 1.2;
}

.admin-profile-hero p {
  margin: 0;
  color: rgba(255, 255, 255, 0.78);
  font-size: 14px;
}

.admin-profile-hero__identity {
  display: flex;
  align-items: center;
  gap: 13px;
  min-width: 230px;
  padding: 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
}

.admin-avatar,
.profile-avatar-large {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 8px;
  color: #0f172a;
  background: #a5f3fc;
  font-weight: 900;
}

.admin-avatar {
  width: 48px;
  height: 48px;
  font-size: 22px;
}

.admin-profile-hero__identity strong,
.admin-profile-hero__identity span {
  display: block;
}

.admin-profile-hero__identity strong {
  font-size: 16px;
}

.admin-profile-hero__identity span {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.76);
  font-size: 12px;
}

.admin-profile-grid {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 20px;
}

.admin-profile-main {
  display: grid;
  gap: 20px;
}

.admin-profile-panel {
  border: 1px solid #e3ebf4;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 8px 22px rgba(31, 45, 61, 0.06);
  padding: 22px;
}

.admin-profile-panel--side {
  align-self: start;
  position: sticky;
  top: 96px;
}

.profile-card-head {
  text-align: center;
  padding: 10px 0 20px;
  border-bottom: 1px solid #edf2f7;
}

.profile-avatar-large {
  width: 86px;
  height: 86px;
  margin: 0 auto 14px;
  font-size: 34px;
  background: linear-gradient(135deg, #67e8f9, #ccfbf1);
}

.profile-card-head h2 {
  margin: 0;
  color: #0f172a;
  font-size: 20px;
}

.profile-card-head p {
  margin: 5px 0 0;
  color: #64748b;
  font-size: 13px;
}

.profile-info-list {
  display: grid;
  gap: 13px;
  margin: 18px 0 0;
}

.profile-info-list div {
  display: grid;
  gap: 6px;
}

.profile-info-list dt {
  display: flex;
  align-items: center;
  gap: 7px;
  color: #64748b;
  font-size: 12px;
  font-weight: 800;
}

.profile-info-list dd {
  margin: 0;
  color: #132238;
  font-size: 14px;
  font-weight: 800;
  overflow-wrap: anywhere;
}

.admin-section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.admin-section-head h2 {
  margin: 4px 0 0;
  color: #162033;
  font-size: 18px;
}

.admin-save-button,
.admin-outline-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 38px;
  padding: 0 16px;
  border-radius: 8px;
  font-weight: 800;
  cursor: pointer;
}

.admin-save-button {
  border: 0;
  color: #fff;
  background: #0e7490;
  box-shadow: 0 10px 22px rgba(14, 116, 144, 0.2);
}

.admin-outline-button {
  width: 100%;
  border: 1px solid #cbdce8;
  color: #0e7490;
  background: #fff;
}

.admin-save-button:disabled,
.admin-outline-button:disabled {
  cursor: wait;
  opacity: 0.72;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.admin-profile-form :deep(.el-input__wrapper),
.admin-password-form :deep(.el-input__wrapper) {
  min-height: 42px;
  border-radius: 8px;
  background: #f8fafc;
  box-shadow: inset 0 0 0 1px #dfe8ee;
}

.password-action {
  display: flex;
  align-items: flex-end;
  padding-bottom: 18px;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.status-grid article {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
  padding: 16px;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  background: #f8fafc;
}

.status-grid i {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #0e7490;
  background: #ecfeff;
}

.status-grid strong,
.status-grid span {
  display: block;
}

.status-grid strong {
  color: #132238;
  font-size: 16px;
  overflow-wrap: anywhere;
}

.status-grid span {
  margin-top: 3px;
  color: #64748b;
  font-size: 12px;
}

@media (max-width: 1100px) {
  .admin-profile-grid {
    grid-template-columns: 1fr;
  }

  .admin-profile-panel--side {
    position: static;
  }
}

@media (max-width: 760px) {
  .admin-profile-hero,
  .admin-section-head {
    flex-direction: column;
  }

  .admin-profile-hero__identity {
    width: 100%;
    min-width: 0;
  }

  .form-grid,
  .status-grid {
    grid-template-columns: 1fr;
  }
}
</style>
