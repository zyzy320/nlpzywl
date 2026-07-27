<template>
  <div class="login-container" :class="{ 'register-mode': activeTab === 'register' }">
    <div id="particles-js" aria-hidden="true"></div>

    <!-- 内容包装器 -->
    <div class="content-wrapper">
      <!-- 导航栏 -->
      <nav class="nav-bar">
        <div class="nav-content">
          <div class="logo-container">
            <img :src="brandMark" class="brand-mark" alt="" />
            <span class="logo-text">职引未来</span>
          </div>
        </div>
      </nav>

      <!-- 主要内容 -->
      <main class="main-content">
        <div class="container">
          <div class="split-layout">
            <!-- 左侧插图/描述 -->
            <div class="left-panel">
              <h1 class="main-title">加入职引未来</h1>
              <p class="subtitle">多源异构数据驱动岗位和能力图谱构建，覆盖岗位匹配、简历优化、模拟面试和笔试训练。</p>
              <div class="features">
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">岗位智能推荐</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">简历智能优化</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">求职能力画像</span>
                </div>
              </div>
            </div>

            <!-- 右侧登录注册区域 -->
            <div class="right-panel">
              <div class="auth-box">
                <!-- 标签页切换 -->
                <div class="tabs">
                  <button 
                    class="tab-btn" 
                    :class="{ active: activeTab === 'login' }" 
                    @click="activeTab = 'login'"
                  >登录</button>
                  <button 
                    class="tab-btn" 
                    :class="{ active: activeTab === 'register' }" 
                    @click="activeTab = 'register'"
                  >注册</button>
                </div>

                <!-- 登录表单 -->
                <div v-show="activeTab === 'login'" class="form-container">
                  <el-form ref="loginRef" :model="loginForm" :rules="loginRules" class="login-form" autocomplete="off">
                    <!-- 隐藏的伪输入框，用于误导浏览器自动填充 -->
                    <input type="text" name="fake_login_user" style="position:fixed;bottom:-9999px;">
                    <input type="password" name="fake_login_pwd" style="position:fixed;bottom:-9999px;">

                    <el-form-item prop="username">
                      <label class="input-label">账号</label>
                      <el-input
                        v-model="loginForm.username"
                        type="text"
                        size="large"
                        autocomplete="off"
                        name="login_user_field"
                        placeholder="请输入您的账号"
                      >
                        <template #prefix><i class="fas fa-user input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <el-form-item prop="password">
                      <label class="input-label">密码</label>
                      <el-input
                        v-model="loginForm.password"
                        type="password"
                        size="large"
                        autocomplete="new-password"
                        name="login_pwd_field"
                        placeholder="请输入您的密码"
                        @keyup.enter="handleLogin"
                      >
                        <template #prefix><i class="fas fa-lock input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <el-form-item prop="code" v-if="captchaEnabled">
                      <label class="input-label">验证码</label>
                      <div class="captcha-container">
                        <el-input
                          v-model="loginForm.code"
                          size="large"
                          autocomplete="off"
                          placeholder="验证码"
                          style="width: 63%"
                          @keyup.enter="handleLogin"
                        >
                          <template #prefix><i class="fas fa-shield-alt input-icon"></i></template>
                        </el-input>
                        <div class="login-code">
                          <img :src="codeUrl" @click="getCode" class="login-code-img"/>
                        </div>
                      </div>
                    </el-form-item>
                    <div class="form-actions">
                      <el-checkbox v-model="loginForm.rememberMe" @change="handleRememberChange">记住我</el-checkbox>
                      <a href="#" class="forgot-password">忘记密码?</a>
                    </div>
                    <el-button
                      :loading="loading"
                      size="large"
                      type="primary"
                      class="submit-btn"
                      @click.prevent="handleLogin"
                    >
                      <span v-if="!loading">登 录</span>
                      <span v-else>登 录 中...</span>
                    </el-button>
                  </el-form>
                </div>

                <!-- 注册表单 -->
                <div v-show="activeTab === 'register'" class="form-container">
                  <el-form ref="registerRef" :model="registerForm" :rules="registerRules" class="register-form" autocomplete="off">
                    <!-- 隐藏的伪输入框，用于误导浏览器自动填充 -->
                    <input type="text" name="fake_username" style="position:fixed;bottom:-9999px;">
                    <input type="password" name="fake_password" style="position:fixed;bottom:-9999px;">
                    
                    <!-- 注册类型选择 -->
                    <el-form-item prop="type" class="register-type-item">
                      <label class="input-label">注册类型</label>
                      <div class="register-type-options">
                        <label :class="['register-type-option', { active: registerForm.type === 'candidate' }]">
                          <input type="radio" name="registerType" value="candidate" v-model="registerForm.type" />
                          <i class="fas fa-user"></i>
                          <span>求职者端</span>
                        </label>
                        <label :class="['register-type-option', { active: registerForm.type === 'enterprise' }]">
                          <input type="radio" name="registerType" value="enterprise" v-model="registerForm.type" />
                          <i class="fas fa-building"></i>
                          <span>企业端</span>
                        </label>
                      </div>
                    </el-form-item>
                    
                    <el-form-item prop="username">
                      <label class="input-label">用户名</label>
                      <el-input 
                        v-model="registerForm.username" 
                        type="text" 
                        size="large" 
                        autocomplete="off" 
                        name="reg_user_name_12"
                        inputmode="numeric"
                        pattern="\\d*"
                        placeholder="请输入12位数字账号"
                        @update:modelValue="onRegisterUsernameInput"
                      >
                        <template #prefix><i class="fas fa-user input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <el-form-item prop="password">
                      <label class="input-label">密码</label>
                      <el-input
                        v-model="registerForm.password"
                        type="password"
                        size="large" 
                        autocomplete="new-password"
                        name="reg_pwd_field"
                        placeholder="设置您的密码"
                      >
                        <template #prefix><i class="fas fa-lock input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <el-form-item prop="confirmPassword">
                      <label class="input-label">确认密码</label>
                      <el-input
                        v-model="registerForm.confirmPassword"
                        type="password"
                        size="large" 
                        autocomplete="new-password"
                        name="reg_confirm_pwd_field"
                        placeholder="再次输入密码"
                        @keyup.enter="handleRegister"
                      >
                        <template #prefix><i class="fas fa-lock input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <el-form-item prop="code" v-if="captchaEnabled">
                      <label class="input-label">验证码</label>
                      <div class="captcha-container">
                        <el-input
                          size="large" 
                          v-model="registerForm.code"
                          auto-complete="off"
                          placeholder="验证码"
                          style="width: 63%"
                          @keyup.enter="handleRegister"
                        >
                          <template #prefix><i class="fas fa-shield-alt input-icon"></i></template>
                        </el-input>
                        <div class="register-code">
                          <img :src="codeUrl" @click="getCode" class="register-code-img"/>
                        </div>
                      </div>
                    </el-form-item>
                    <el-form-item prop="agree">
                      <div class="form-actions full-width">
                        <el-checkbox v-model="registerForm.agree">
                          我已阅读并同意 <a href="#" class="link-text">服务条款</a> 和 <a href="#" class="link-text">隐私政策</a>
                        </el-checkbox>
                      </div>
                    </el-form-item>
                    <el-button
                      :loading="loading"
                      size="large" 
                      type="primary"
                      class="submit-btn"
                      @click.prevent="handleRegister"
                    >
                      <span v-if="!loading">注 册</span>
                      <span v-else>注 册 中...</span>
                    </el-button>
                  </el-form>
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>

      <!-- 页脚 -->
      <footer class="footer">
        <div class="footer-content">
          <div class="logo-container">
            <img :src="brandMark" class="footer-mark" alt="" />
            <span class="footer-text">职引未来</span>
          </div>
        </div>
      </footer>
    </div>
  </div>
</template>

<script setup>
import { getCodeImg, register } from "@/api/login"
import useUserStore from '@/store/modules/user'
import { ElMessage, ElMessageBox } from "element-plus";

const userStore = useUserStore()
const route = useRoute()
const router = useRouter()
const { proxy } = getCurrentInstance()

// 状态控制
const activeTab = ref('login')
const loading = ref(false)
const captchaEnabled = ref(true)
const codeUrl = ref("")
const redirect = ref(undefined)
const rememberKey = "compserve-login-remember"
const brandMark = `${import.meta.env.BASE_URL}brand-mark.svg`

// 登录表单
const loginForm = ref({
  username: "",
  password: "",
  rememberMe: false,
  code: "",
  uuid: ""
})

const loginRules = {
  username: [{ required: true, trigger: "blur", message: "请输入您的账号" }],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
}

// 注册表单
const registerForm = ref({
  username: "",
  password: "",
  confirmPassword: "",
  code: "",
  uuid: "",
  agree: false,
  type: "candidate"
})

const equalToPassword = (rule, value, callback) => {
  if (registerForm.value.password !== value) {
    callback(new Error("两次输入的密码不一致"))
  } else {
    callback()
  }
}

const registerRules = {
  type: [
    { required: true, message: "请选择注册类型", trigger: "change" }
  ],
  username: [
    { required: true, trigger: "blur", message: "请输入12位数字账号" },
    { len: 12, message: "账号必须为12位数字", trigger: ["blur", "change"] },
    { validator: (rule, value, callback) => {
      const v = String(value || '').trim()
      if (!/^\d{12}$/.test(v)) callback(new Error("账号必须为12位数字"))
      else callback()
    }, trigger: ["blur", "change"] }
  ],
  password: [
    { required: true, trigger: "blur", message: "请输入您的密码" },
    { min: 5, max: 20, message: "用户密码长度必须介于 5 和 20 之间", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, trigger: "blur", message: "请再次输入您的密码" },
    { required: true, validator: equalToPassword, trigger: "blur" }
  ],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }],
  agree: [{ 
    validator: (rule, value, callback) => {
      if (!value) {
        callback(new Error("请同意服务条款和隐私政策"))
      } else {
        callback()
      }
    }, 
    trigger: "change" 
  }]
}

watch(route, (newRoute) => {
    redirect.value = newRoute.query && newRoute.query.redirect
}, { immediate: true })

function onRegisterUsernameInput(val) {
  const digits = String(val ?? "").replace(/\D/g, "")
  if (digits !== registerForm.value.username) {
    registerForm.value.username = digits
  }
}

// 登录逻辑
function handleLogin() {
  proxy.$refs.loginRef.validate(valid => {
    if (valid) {
      loading.value = true
      userStore.login(loginForm.value).then(() => {
        saveLoginRemember()
        // 获取用户信息以决定跳转
        userStore.getInfo().then((res) => {
          const roles = res.roles || []
          console.log('[Login] User roles:', roles)
          let path = "/"
          
          if (roles.includes("candidate")) {
            path = "/candidate"
          } else if (roles.includes("enterprise")) {
            path = "/enterprise"
          } else if (roles.includes("admin") || roles.includes("comp_admin")) {
             path = "/sys-admin"
          } else {
             // admin 或其他角色，默认去 redirect 或 /
             path = (redirect.value && redirect.value !== '/') ? redirect.value : "/"
          }
          console.log('[Login] Calculated redirect path:', path)
          
          const query = route.query
          const otherQueryParams = Object.keys(query).reduce((acc, cur) => {
            if (cur !== "redirect") {
              acc[cur] = query[cur]
            }
            return acc
          }, {})
          router.push({ path: path, query: otherQueryParams })
        })
      }).catch(() => {
        loading.value = false
        if (captchaEnabled.value) {
          getCode()
        }
      })
    }
  })
}

// 注册逻辑
function handleRegister() {
  if (!registerForm.value.agree) {
    ElMessage.warning("请先勾选同意服务条款和隐私政策")
    proxy.$refs.registerRef.validateField("agree")
    return
  }
  proxy.$refs.registerRef.validate(valid => {
    if (valid) {
      loading.value = true;
      register(registerForm.value).then(res => {
        loading.value = false;
        const username = registerForm.value.username;
        ElMessageBox.alert("<font color='red'>恭喜你，您的账号 " + username + " 注册成功！</font>", "系统提示", {
          dangerouslyUseHTMLString: true,
          type: "success",
        }).then(() => {
          activeTab.value = 'login'
          loginForm.value.username = username
          loginForm.value.password = registerForm.value.password
        }).catch(() => {});
      }).catch(() => {
        loading.value = false;
        if (captchaEnabled.value) {
          getCode()
        }
      })
    }
  });
}

function saveLoginRemember() {
  if (loginForm.value.rememberMe) {
    localStorage.setItem(rememberKey, JSON.stringify({
      username: loginForm.value.username,
      password: loginForm.value.password,
      rememberMe: true
    }))
    return
  }
  clearLoginRemember()
}

function clearLoginRemember() {
  localStorage.removeItem(rememberKey)
}

function handleRememberChange(checked) {
  if (!checked) {
    clearLoginRemember()
  }
}

function loadLoginRemember() {
  try {
    const saved = JSON.parse(localStorage.getItem(rememberKey) || "{}")
    if (saved.rememberMe) {
      loginForm.value.username = saved.username || ""
      loginForm.value.password = saved.password || ""
      loginForm.value.rememberMe = true
    }
  } catch (e) {
    clearLoginRemember()
  }
}

// 获取验证码
function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img
      loginForm.value.uuid = res.uuid
      registerForm.value.uuid = res.uuid
    }
  })
}

function initParticles() {
  if (!window.particlesJS || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return

  window.particlesJS('particles-js', {
    particles: {
      number: {
        value: window.innerWidth < 768 ? 18 : 42,
        density: { enable: true, value_area: 900 }
      },
      color: { value: ['#75cbd5', '#9fdfb5'] },
      shape: { type: 'edge' },
      opacity: { value: 0.32, random: true },
      size: { value: 2.5, random: true },
      line_linked: {
        enable: true,
        distance: 145,
        color: '#8fd3ce',
        opacity: 0.16,
        width: 1
      },
      move: {
        enable: true,
        speed: 0.75,
        direction: 'none',
        random: true,
        out_mode: 'out'
      }
    },
    interactivity: {
      detect_on: 'canvas',
      events: {
        onhover: { enable: true, mode: 'grab' },
        onclick: { enable: false }
      },
      modes: {
        grab: {
          distance: 120,
          line_linked: { opacity: 0.3 }
        }
      }
    },
    retina_detect: true
  })
}

onMounted(() => {
  getCode()
  loadLoginRemember()

  if (window.particlesJS) {
    initParticles()
  } else {
    const script = document.createElement('script')
    script.src = `${import.meta.env.BASE_URL}particles.js`
    script.onload = initParticles
    document.body.appendChild(script)
  }
})
</script>

<style lang='scss' scoped>
.login-container {
  font-family: "PingFang SC", "Microsoft YaHei", Arial, sans-serif;
  background-color: #f5fbfa;
  position: relative;
  height: 100vh;
  height: 100dvh;
  min-height: 100vh;
  min-height: 100dvh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.login-container.register-mode {
  height: auto;
  overflow-x: hidden;
  overflow-y: auto;
}

#particles-js {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.content-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
  min-height: 100vh;
  min-height: 100dvh;
}

.nav-bar {
  background: transparent;
  width: 100%;
  z-index: 10;
  padding: 0.75rem 0;
}

.nav-content {
  max-width: 74rem;
  margin: 0 auto;
  padding: 0 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 3rem;
}

.logo-container {
  display: flex;
  align-items: center;
}

.brand-mark {
  width: 34px;
  height: 34px;
  margin-right: 0.65rem;
  border-radius: 8px;
}

.logo-text {
  color: #285a59;
  font-weight: 700;
  font-size: 1.25rem;
  letter-spacing: 0;
}

.main-content {
  flex-grow: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem 1.5rem 1.5rem;
  min-height: 0;
}

.container {
  width: 100%;
  max-width: 68rem;
  margin: 0 auto;
}

.split-layout {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5rem;
}

@media (min-width: 768px) {
  .split-layout {
    flex-direction: row;
  }
}

.left-panel {
  width: 100%;
  text-align: center;
}

@media (min-width: 768px) {
  .left-panel {
    width: 50%;
    text-align: left;
  }
}

.main-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #203f3e;
  margin: 0;
  letter-spacing: 0;
}

.subtitle {
  max-width: 34rem;
  font-size: 1.05rem;
  line-height: 1.8;
  color: #607775;
  margin: 1.25rem 0 0;
}

.features {
  margin-top: 2.25rem;
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  justify-content: center;
}

@media (min-width: 768px) {
  .features {
    justify-content: flex-start;
  }
}

.feature-item {
  display: flex;
  align-items: center;
  padding-right: 1rem;
}

.feature-icon {
  color: #62c4cf;
  margin-right: 0.5rem;
}

.feature-text {
  color: #365856;
  font-size: 0.92rem;
}

.right-panel {
  width: 100%;
  max-width: 28rem;
}

@media (min-width: 768px) {
  .right-panel {
    width: 50%;
  }
}

.auth-box {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(14px);
  border: 1px solid #d7eeea;
  box-shadow: 0 18px 48px rgba(73, 151, 151, 0.12);
  border-radius: 8px;
  padding: 2rem;
}

.tabs {
  display: flex;
  border-bottom: 1px solid #dcece9;
  margin-bottom: 1.5rem;
}

.tab-btn {
  transition: all 0.3s ease;
  position: relative;
  padding: 0.5rem 1rem;
  font-weight: 500;
  color: #708582;
  background: none;
  border: none;
  cursor: pointer;
  outline: none;
}

.tab-btn.active {
  color: #3ca9b7;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 3px;
  background: #70ccd6;
  border-radius: 3px 3px 0 0;
}

.form-container {
  margin-top: 1rem;
}

.input-label {
  display: block;
  font-size: 0.875rem;
  font-weight: 500;
  color: #365856;
  margin-bottom: 0.25rem;
}

.input-icon {
  margin-left: 5px;
  color: #7b918f;
}

.captcha-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.login-code-img, .register-code-img {
  height: 38px;
  cursor: pointer;
  margin-left: 10px;
}

.form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.forgot-password, .link-text {
  font-size: 0.875rem;
  color: #3ba8b5;
  text-decoration: none;
}

.forgot-password:hover, .link-text:hover {
  color: #2c8792;
}

.submit-btn {
  width: 100%;
  min-height: 42px;
  background: #65c5d0;
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(77, 176, 187, 0.22);
}

.submit-btn:hover {
  transform: translateY(-2px);
  background: #56b9c5;
  box-shadow: 0 10px 24px rgba(77, 176, 187, 0.28);
}

.footer {
  background-color: transparent;
  padding: 0.75rem 0;
}

.full-width {
  width: 100%;
}

.footer-content {
  max-width: 80rem;
  margin: 0 auto;
  padding: 0 1rem;
}

.footer-mark {
  width: 24px;
  height: 24px;
  margin-right: 0.5rem;
  border-radius: 6px;
}

.footer-text {
  color: #4f7471;
  font-weight: 700;
}

/* 注册类型选择样式 */
.register-type-item {
  margin-bottom: 1rem;
}

.register-type-options {
  display: flex;
  gap: 0.75rem;
}

.register-type-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  border: 1px solid #d7e8e5;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  
  input {
    display: none;
  }
  
  i {
    font-size: 1.5rem;
    color: #8aa09d;
    margin-bottom: 0.5rem;
    transition: color 0.3s ease;
  }
  
  span {
    font-size: 0.875rem;
    color: #526a67;
    font-weight: 500;
    transition: color 0.3s ease;
  }
  
  &:hover {
    border-color: #8bd5dc;
    background: #f1fbfa;
    
    i {
      color: #53b8c4;
    }
    
    span {
      color: #3c7775;
    }
  }
  
  &.active {
    border-color: #72cbd5;
    background: #eaf9f5;
    
    i {
      color: #4db4c0;
    }
    
    span {
      color: #306b69;
    }
  }
}

/* Element Plus Override */
:deep(.el-input__wrapper) {
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 0 0 1px #cfe3df inset;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover), :deep(.el-input__wrapper.is-focus) {
  background-color: white;
  box-shadow: 0 0 0 2px rgba(103, 198, 208, 0.34) inset !important;
}

:deep(.el-checkbox) {
  --el-checkbox-checked-bg-color: #62c4cf;
  --el-checkbox-checked-input-border-color: #62c4cf;
  --el-checkbox-input-border-color-hover: #62c4cf;
}

:deep(.el-form-item) {
  margin-bottom: 1.2rem;
}

@media (max-width: 767px) {
  .content-wrapper {
    height: auto;
  }

  .login-container {
    height: auto;
    min-height: 100vh;
    min-height: 100dvh;
    overflow-x: hidden;
    overflow-y: auto;
  }

  .nav-content,
  .footer-content {
    padding: 0 1.25rem;
  }

  .main-content {
    align-items: flex-start;
    padding: 1.25rem 1.25rem 2rem;
  }

  .split-layout {
    gap: 2rem;
  }

  .left-panel {
    text-align: left;
  }

  .main-title {
    font-size: 1.9rem;
  }

  .subtitle {
    font-size: 0.95rem;
    line-height: 1.7;
  }

  .features {
    justify-content: flex-start;
    margin-top: 1.25rem;
    gap: 0.75rem;
  }

  .auth-box {
    padding: 1.5rem;
  }

  .footer {
    padding-bottom: 1.25rem;
  }
}
</style>
