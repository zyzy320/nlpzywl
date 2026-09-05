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
              <h1 class="main-title">岗位与能力，持续进化</h1>
              <p class="subtitle">多源数据驱动岗位演化、能力图谱与人岗匹配。</p>
              <div class="features">
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">新兴岗位发现</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">能力图谱演化</span>
                </div>
                <div class="feature-item">
                  <i class="fas fa-check-circle feature-icon"></i>
                  <span class="feature-text">人岗匹配决策</span>
                </div>
              </div>

              <section class="hero-core-showcase" aria-label="职引未来岗位能力智能引擎">
                <div class="hero-core-copy">
                  <span>JOB &amp; SKILL INTELLIGENCE</span>
                  <strong>岗位能力智能平台</strong>
                  <small>企业 · 人才 · 管理协同</small>
                </div>
                <div class="hero-core-orbit" aria-hidden="true">
                  <i class="hero-core-glow"></i>
                  <i class="hero-core-ring core-ring-a"><b></b><b></b><b></b></i>
                  <i class="hero-core-ring core-ring-b"><b></b><b></b></i>
                  <i class="hero-core-ring core-ring-c"></i>
                  <div class="hero-core-center">
                    <span><i class="fas fa-wand-magic-sparkles"></i></span>
                    <b>岗位能力图谱</b>
                    <small>JOB–SKILL GRAPH</small>
                  </div>
                </div>
                <div class="hero-core-card core-card-insight">
                  <span><i class="fas fa-chart-pie"></i></span>
                  <div><b>新兴岗位</b><small>看需求变化</small></div>
                </div>
                <div class="hero-core-card core-card-match">
                  <span><i class="fas fa-bullseye"></i></span>
                  <div><b>人岗匹配</b><small>看契合依据</small></div>
                </div>
                <div class="hero-core-card core-card-growth">
                  <span><i class="fas fa-seedling"></i></span>
                  <div><b>能力图谱</b><small>看能力变化</small></div>
                </div>
                <div class="hero-core-status"><i></i> ENGINE ONLINE</div>
              </section>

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

                    <el-form-item prop="phone">
                      <label class="input-label">账号</label>
                      <el-input
                        v-model="loginForm.phone"
                        type="text"
                        size="large"
                        autocomplete="off"
                        name="login_phone_field"
                        maxlength="30"
                        placeholder="请输入手机号，管理员请输入原账号"
                        @update:modelValue="onLoginIdentifierInput"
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
                    
                    <el-form-item prop="phone">
                      <label class="input-label">手机号</label>
                      <el-input 
                        v-model="registerForm.phone"
                        type="tel"
                        size="large" 
                        autocomplete="off" 
                        name="reg_phone_field"
                        inputmode="numeric"
                        maxlength="11"
                        placeholder="请输入11位手机号"
                        @update:modelValue="onRegisterPhoneInput"
                      >
                        <template #prefix><i class="fas fa-user input-icon"></i></template>
                      </el-input>
                    </el-form-item>
                    <div class="register-fields-row">
                      <el-form-item prop="password">
                        <label class="input-label">密码</label>
                        <el-input
                          v-model="registerForm.password"
                          type="password"
                          size="large"
                          autocomplete="new-password"
                          name="reg_pwd_field"
                          placeholder="设置密码"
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
                    </div>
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
  phone: "",
  password: "",
  rememberMe: false,
  code: "",
  uuid: ""
})

const loginRules = {
  phone: [
    { required: true, trigger: "blur", message: "请输入手机号或管理员账号" },
    { validator: (rule, value, callback) => {
      const v = String(value || '').trim()
      if (v === 'admin' || /^1[3-9]\d{9}$/.test(v)) callback()
      else callback(new Error("请输入正确的手机号，管理员请输入原账号"))
    }, trigger: ["blur", "change"] }
  ],
  password: [{ required: true, trigger: "blur", message: "请输入您的密码" }],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }]
}

// 注册表单
const registerForm = ref({
  phone: "",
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
  phone: [
    { required: true, trigger: "blur", message: "请输入手机号" },
    { validator: (rule, value, callback) => {
      const v = String(value || '').trim()
      if (!/^1[3-9]\d{9}$/.test(v)) callback(new Error("请输入正确的手机号"))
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

function onLoginIdentifierInput(val) {
  loginForm.value.phone = String(val ?? "").trim()
}

function onRegisterPhoneInput(val) {
  const digits = String(val ?? "").replace(/\D/g, "").slice(0, 11)
  if (digits !== registerForm.value.phone) {
    registerForm.value.phone = digits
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
             path = "/sys-admin/data-governance"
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
        const phone = registerForm.value.phone;
        ElMessageBox.alert("<font color='red'>恭喜你，手机号 " + phone + " 注册成功！</font>", "系统提示", {
          dangerouslyUseHTMLString: true,
          type: "success",
        }).then(() => {
          activeTab.value = 'login'
          loginForm.value.phone = phone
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
      phone: loginForm.value.phone,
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
      loginForm.value.phone = saved.phone || saved.username || ""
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
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
}

#particles-js {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

/* 左侧独立核心展示，位置不影响原有文案排版 */
.hero-core-showcase {
  position: absolute;
  top: calc(100% + 4.4rem);
  left: 0;
  width: min(100%, 47rem);
  height: 15.8rem;
  pointer-events: none;
}

.hero-core-copy {
  position: absolute;
  z-index: 3;
  top: 3.5rem;
  left: 0.3rem;
  display: flex;
  flex-direction: column;

  span {
    color: #5bb9b2;
    font-size: 0.56rem;
    font-weight: 700;
    letter-spacing: 0.16em;
  }

  strong {
    margin-top: 0.42rem;
    color: #34635e;
    font-size: 1rem;
    letter-spacing: 0.04em;
  }

  small {
    margin-top: 0.36rem;
    color: #87a5a0;
    font-size: 0.6rem;
  }
}

.hero-core-orbit {
  position: absolute;
  z-index: 2;
  top: 50%;
  left: 62%;
  width: 15rem;
  height: 15rem;
  transform: translate(-50%, -50%) scale(0.92);
}

.hero-core-glow {
  position: absolute;
  inset: 13%;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(97, 211, 194, 0.25), rgba(117, 220, 207, 0.06) 53%, transparent 72%);
  filter: blur(9px);
  animation: page-orbit-breathe 5.2s ease-in-out infinite;
}

.hero-core-ring {
  position: absolute;
  inset: 0;
  display: block;
  border-radius: 50%;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: inherit;
    background: conic-gradient(from 24deg, transparent 0 12%, rgba(73, 186, 181, 0.7) 16% 32%, transparent 36% 55%, rgba(126, 219, 190, 0.58) 60% 79%, transparent 84% 100%);
    -webkit-mask: radial-gradient(farthest-side, transparent calc(100% - 2px), #000 calc(100% - 1px));
    mask: radial-gradient(farthest-side, transparent calc(100% - 2px), #000 calc(100% - 1px));
  }

  > b {
    position: absolute;
    width: 0.52rem;
    height: 0.52rem;
    border: 2px solid rgba(255, 255, 255, 0.95);
    border-radius: 50%;
    background: #63cbbd;
    box-shadow: 0 0 0 0.3rem rgba(99, 203, 189, 0.12), 0 0 14px rgba(74, 184, 177, 0.32);
  }
}

.core-ring-a {
  animation: page-orbit-spin 24s linear infinite;

  b:nth-child(1) { top: 5%; left: 32%; }
  b:nth-child(2) { top: 58%; right: -0.2rem; }
  b:nth-child(3) { bottom: 4%; left: 27%; }
}

.core-ring-b {
  inset: 14%;
  animation: page-orbit-spin-reverse 18s linear infinite;

  &::before {
    background: conic-gradient(from 92deg, rgba(94, 199, 190, 0.44), transparent 22% 48%, rgba(130, 216, 202, 0.42) 56% 78%, transparent 84%);
  }

  b:nth-child(1) { top: 3%; right: 24%; }
  b:nth-child(2) { bottom: 8%; left: 12%; }
}

.core-ring-c {
  inset: 28%;
  border: 1px solid rgba(89, 190, 183, 0.25);
  background: rgba(244, 253, 251, 0.28);
  box-shadow: 0 0 0 0.8rem rgba(111, 210, 199, 0.04), inset 0 0 32px rgba(90, 198, 188, 0.09);
  animation: page-orbit-breathe 5.2s ease-in-out infinite reverse;

  &::before { display: none; }
}

.hero-core-center {
  position: absolute;
  z-index: 3;
  inset: 32.5%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.92);
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.94), rgba(230, 250, 245, 0.9));
  box-shadow: 0 14px 36px rgba(53, 153, 147, 0.14);

  > span {
    display: grid;
    width: 2.45rem;
    height: 2.45rem;
    place-items: center;
    border-radius: 0.78rem;
    color: #fff;
    background: linear-gradient(145deg, #6bd3c4, #42b2bb);
    box-shadow: 0 8px 18px rgba(58, 167, 168, 0.22);
    font-size: 0.92rem;
  }

  > b {
    margin-top: 0.55rem;
    color: #35655f;
    font-size: 0.72rem;
    white-space: nowrap;
  }

  > small {
    margin-top: 0.18rem;
    color: #84a29e;
    font-size: 0.39rem;
    letter-spacing: 0.07em;
    white-space: nowrap;
  }
}

.hero-core-card {
  position: absolute;
  z-index: 4;
  display: flex;
  align-items: center;
  gap: 0.62rem;
  width: 9rem;
  min-height: 3.35rem;
  padding: 0.62rem 0.72rem;
  border: 1px solid rgba(130, 208, 199, 0.36);
  border-radius: 0.9rem;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(240, 252, 249, 0.72));
  box-shadow: 0 12px 28px rgba(54, 139, 135, 0.08);
  backdrop-filter: blur(10px);

  > span {
    display: grid;
    flex: 0 0 2rem;
    width: 2rem;
    height: 2rem;
    place-items: center;
    border-radius: 0.65rem;
    color: #4bbab4;
    background: rgba(103, 208, 195, 0.12);
    font-size: 0.72rem;
  }

  > div {
    display: flex;
    min-width: 0;
    flex-direction: column;
  }

  b {
    color: #3b6863;
    font-size: 0.65rem;
    font-weight: 700;
    white-space: nowrap;
  }

  small {
    margin-top: 0.18rem;
    color: #89a39f;
    font-size: 0.5rem;
    white-space: nowrap;
  }

  &::after {
    content: '';
    position: absolute;
    top: 50%;
    width: 2rem;
    height: 1px;
    background: linear-gradient(90deg, rgba(100, 198, 189, 0.38), transparent);
  }
}

.core-card-insight {
  top: 0.7rem;
  left: calc(62% - 11.3rem);

  &::after { right: -2rem; }
}

.core-card-match {
  top: 2.6rem;
  right: 0;

  &::after {
    left: -2rem;
    transform: rotate(180deg);
  }
}

.core-card-growth {
  bottom: 0.65rem;
  left: calc(62% - 10.7rem);

  &::after { right: -2rem; }
}

.hero-core-status {
  position: absolute;
  z-index: 3;
  bottom: 1.1rem;
  left: 0.4rem;
  display: flex;
  align-items: center;
  gap: 0.4rem;
  color: #83a19d;
  font-size: 0.48rem;
  font-weight: 600;
  letter-spacing: 0.12em;

  i {
    width: 0.36rem;
    height: 0.36rem;
    border-radius: 50%;
    background: #65cbb8;
    box-shadow: 0 0 0 0.24rem rgba(101, 203, 184, 0.13);
  }
}

@keyframes page-orbit-spin {
  to { transform: rotate(360deg); }
}

@keyframes page-orbit-spin-reverse {
  to { transform: rotate(-360deg); }
}

@keyframes page-orbit-breathe {
  0%, 100% { opacity: 0.56; transform: scale(0.96); }
  50% { opacity: 1; transform: scale(1.04); }
}

@media (prefers-reduced-motion: reduce) {
  .hero-core-showcase * {
    animation: none !important;
  }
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
  position: relative;
  width: 100%;
  text-align: center;
}

@media (min-width: 768px) {
  .left-panel {
    width: 50%;
    text-align: left;
    transform: translateX(-1.2rem);
  }

  .nav-content,
  .footer-content {
    transform: translateX(-3.5rem);
  }
}

/* 超宽屏为左侧品牌介绍区留出更舒展的视觉空间 */
@media (min-width: 1400px) {
  .left-panel {
    transform: translate(-5.5rem, -11rem);
  }

  .nav-content,
  .footer-content {
    transform: translateX(-13.5rem);
  }

  .platform-showcase {
    top: calc(100% + 6.6rem);
  }
}

.main-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #203f3e;
  margin: 0;
  letter-spacing: 0;
  line-height: 1.18;
}

.subtitle {
  max-width: 34rem;
  font-size: 1.05rem;
  line-height: 1.8;
  color: #607775;
  margin: 1.25rem 0 0;
}

.features {
  margin-top: 2.75rem;
  display: flex;
  flex-wrap: wrap;
  gap: 1.35rem;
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

/* 独立展示层：不参与左侧原有文案的排版与定位 */
.platform-showcase {
  position: absolute;
  top: calc(100% + 2.6rem);
  left: 0;
  width: min(100%, 52rem);
  height: 17.2rem;
  overflow: hidden;
  border: 1px solid rgba(114, 204, 202, 0.34);
  border-radius: 1.25rem;
  background:
    radial-gradient(circle at 54% 49%, rgba(104, 212, 205, 0.19), transparent 23%),
    radial-gradient(circle at 7% 12%, rgba(168, 239, 218, 0.4), transparent 24%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.88), rgba(238, 251, 248, 0.75));
  box-shadow: 0 20px 48px rgba(58, 143, 137, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(12px);
}

.platform-showcase::before,
.platform-showcase::after {
  content: '';
  position: absolute;
  border: 1px solid rgba(70, 181, 180, 0.13);
  border-radius: 50%;
  pointer-events: none;
}

.platform-showcase::before {
  top: -10rem;
  right: -6rem;
  width: 21rem;
  height: 21rem;
  box-shadow: 0 0 0 3.4rem rgba(82, 199, 190, 0.035);
}

.platform-showcase::after {
  bottom: -13rem;
  left: 31%;
  width: 23rem;
  height: 23rem;
  border-color: rgba(113, 212, 191, 0.11);
}

.showcase-title {
  position: absolute;
  z-index: 2;
  top: 1.35rem;
  left: 1.5rem;
  display: flex;
  flex-direction: column;

  > span {
    color: #43a9a5;
    font-size: 0.58rem;
    font-weight: 700;
    letter-spacing: 0.15em;

    i { margin-right: 0.28rem; color: #65cbbd; }
  }

  strong {
    margin-top: 0.35rem;
    color: #285d59;
    font-size: 1.05rem;
    font-weight: 700;
    letter-spacing: 0.05em;
  }

  small {
    margin-top: 0.3rem;
    color: #7d9c98;
    font-size: 0.64rem;
  }
}

.showcase-core {
  position: absolute;
  z-index: 2;
  top: 52%;
  left: 51%;
  display: flex;
  flex-direction: column;
  align-items: center;
  transform: translate(-50%, -50%);

  .core-halo {
    position: absolute;
    width: 7.3rem;
    height: 7.3rem;
    border: 1px solid rgba(66, 179, 173, 0.3);
    border-radius: 50%;
    box-shadow: 0 0 0 0.65rem rgba(104, 210, 198, 0.07), 0 0 0 1.4rem rgba(104, 210, 198, 0.035);
  }

  .core-icon {
    display: grid;
    width: 3.4rem;
    height: 3.4rem;
    place-items: center;
    border: 1px solid rgba(255, 255, 255, 0.92);
    border-radius: 1.05rem;
    color: #fff;
    background: linear-gradient(145deg, #57c9c4, #3fa8b6);
    box-shadow: 0 10px 22px rgba(57, 163, 168, 0.25);
    font-size: 1.3rem;
  }

  b {
    margin-top: 0.62rem;
    color: #28605b;
    font-size: 0.78rem;
    letter-spacing: 0.08em;
  }

  small {
    margin-top: 0.2rem;
    color: #80a19d;
    font-size: 0.45rem;
    letter-spacing: 0.1em;
    white-space: nowrap;
  }
}

.capability-card {
  position: absolute;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 0.52rem;
  min-width: 8.4rem;
  padding: 0.62rem 0.72rem;
  border: 1px solid rgba(154, 216, 211, 0.65);
  border-radius: 0.8rem;
  background: rgba(255, 255, 255, 0.68);
  box-shadow: 0 8px 20px rgba(57, 147, 142, 0.07);

  > i {
    display: grid;
    width: 1.75rem;
    height: 1.75rem;
    place-items: center;
    border-radius: 0.55rem;
    color: #42aaa7;
    background: #e6f8f4;
    font-size: 0.75rem;
  }

  > span {
    display: flex;
    flex-direction: column;
  }

  b {
    color: #356864;
    font-size: 0.69rem;
    font-weight: 600;
    white-space: nowrap;
  }

  small {
    margin-top: 0.18rem;
    color: #8aa4a1;
    font-size: 0.5rem;
    white-space: nowrap;
  }
}

.card-insight { top: 4.9rem; left: 1.55rem; }
.card-match { top: 4.4rem; right: 1.4rem; }
.card-growth { bottom: 2.35rem; left: 2.85rem; }

.card-match > i {
  color: #4d9dbe;
  background: #e9f7fb;
}

.card-growth > i {
  color: #57ad86;
  background: #ebf8ef;
}

.showcase-footer {
  position: absolute;
  z-index: 2;
  right: 1.5rem;
  bottom: 1.2rem;
  display: flex;
  gap: 0.9rem;
  color: #7b9c98;
  font-size: 0.56rem;

  span {
    display: flex;
    align-items: center;
    gap: 0.28rem;
  }

  i {
    width: 0.38rem;
    height: 0.38rem;
    border-radius: 50%;
    background: #65cbbb;
    box-shadow: 0 0 0 0.24rem rgba(101, 203, 187, 0.14);
  }
}

/* 更克制的职业成长路径视觉，避免卡片内信息堆叠 */
.platform-showcase {
  height: 15.2rem;
  border-color: rgba(107, 198, 197, 0.3);
  background:
    radial-gradient(circle at 51% 83%, rgba(105, 219, 204, 0.14), transparent 28%),
    linear-gradient(125deg, rgba(255, 255, 255, 0.9), rgba(239, 251, 248, 0.72));
}

.journey-heading {
  position: absolute;
  z-index: 2;
  top: 1.3rem;
  left: 1.55rem;
  display: flex;
  flex-direction: column;

  span {
    color: #56b5af;
    font-size: 0.57rem;
    font-weight: 700;
    letter-spacing: 0.16em;
  }

  strong {
    margin-top: 0.38rem;
    color: #315f5b;
    font-size: 1.08rem;
    letter-spacing: 0.04em;
  }
}

.journey-line {
  position: absolute;
  z-index: 1;
  top: 57%;
  right: 12%;
  left: 12%;
  height: 2px;
  border-radius: 2px;
  background: linear-gradient(90deg, #a3e3d7, #64c8c4 50%, #9adbc7);

  i {
    position: absolute;
    top: 50%;
    width: 0.6rem;
    height: 0.6rem;
    border: 2px solid #fff;
    border-radius: 50%;
    background: #63c7c0;
    box-shadow: 0 0 0 0.22rem rgba(99, 199, 192, 0.15);
    transform: translate(-50%, -50%);
  }

  i:nth-child(1) { left: 4%; }
  i:nth-child(2) { left: 50%; }
  i:nth-child(3) { left: 96%; }
}

.journey-stage {
  position: absolute;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 8.4rem;
  color: #356763;
  text-align: center;

  .stage-icon {
    display: grid;
    width: 2.65rem;
    height: 2.65rem;
    place-items: center;
    border: 1px solid rgba(128, 213, 204, 0.65);
    border-radius: 0.9rem;
    color: #4ab7b0;
    background: rgba(255, 255, 255, 0.8);
    box-shadow: 0 9px 20px rgba(66, 160, 152, 0.1);
    font-size: 0.92rem;
  }

  b {
    margin-top: 0.48rem;
    font-size: 0.74rem;
    font-weight: 600;
    letter-spacing: 0.05em;
  }

  small {
    margin-top: 0.22rem;
    color: #89a5a1;
    font-size: 0.52rem;
    white-space: nowrap;
  }
}

.stage-discover { top: 4.45rem; left: 3.5%; }
.stage-match { top: 3.95rem; left: calc(50% - 4.2rem); }
.stage-arrive { top: 4.45rem; right: 3.5%; }

.stage-match .stage-icon {
  width: 3.25rem;
  height: 3.25rem;
  border-color: rgba(91, 190, 188, 0.75);
  color: #fff;
  background: linear-gradient(145deg, #75d8cb, #48afb9);
  box-shadow: 0 12px 25px rgba(55, 168, 171, 0.24);
  font-size: 1.05rem;
}

.stage-arrive .stage-icon {
  color: #62ae8a;
  border-color: rgba(134, 211, 171, 0.7);
}

.journey-note {
  position: absolute;
  z-index: 2;
  right: 1.5rem;
  bottom: 1.05rem;
  color: #85a19e;
  font-size: 0.56rem;

  i {
    margin-right: 0.28rem;
    color: #65c5bc;
  }
}

/* 北森参考页启发的轻量动态圆环：低饱和、慢动效、大留白 */
.orbit-showcase {
  height: 17.5rem;
  overflow: visible;
  border: 0;
  border-radius: 0;
  background: transparent;
  box-shadow: none;
  backdrop-filter: none;
}

.orbit-showcase::before,
.orbit-showcase::after {
  display: none;
}

.orbit-caption {
  position: absolute;
  z-index: 4;
  top: 0.8rem;
  left: 0.5rem;
  display: flex;
  flex-direction: column;

  span {
    color: #58b9b2;
    font-size: 0.58rem;
    font-weight: 700;
    letter-spacing: 0.18em;
  }

  strong {
    margin-top: 0.38rem;
    color: #315f5b;
    font-size: 1.05rem;
    letter-spacing: 0.04em;
  }
}

.career-orbit {
  position: absolute;
  z-index: 2;
  top: 51%;
  left: 50%;
  width: 14.5rem;
  height: 14.5rem;
  transform: translate(-50%, -50%);
}

.orbit-glow {
  position: absolute;
  inset: 17%;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(102, 211, 194, 0.24), rgba(110, 215, 209, 0.06) 54%, transparent 72%);
  filter: blur(7px);
  animation: orbit-breathe 4.8s ease-in-out infinite;
}

.orbit-ring {
  position: absolute;
  inset: 0;
  display: block;
  border-radius: 50%;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: inherit;
    background: conic-gradient(from 15deg, transparent 0 11%, rgba(76, 185, 180, 0.65) 15% 31%, transparent 35% 55%, rgba(126, 218, 190, 0.55) 60% 78%, transparent 82% 100%);
    -webkit-mask: radial-gradient(farthest-side, transparent calc(100% - 2px), #000 calc(100% - 1px));
    mask: radial-gradient(farthest-side, transparent calc(100% - 2px), #000 calc(100% - 1px));
  }

  b {
    position: absolute;
    width: 0.46rem;
    height: 0.46rem;
    border: 2px solid rgba(255, 255, 255, 0.9);
    border-radius: 50%;
    background: #69cfc2;
    box-shadow: 0 0 0 0.26rem rgba(105, 207, 194, 0.12), 0 0 12px rgba(84, 190, 181, 0.35);
  }
}

.ring-outer {
  animation: orbit-spin 22s linear infinite;

  b:nth-child(1) { top: 5%; left: 31%; }
  b:nth-child(2) { top: 58%; right: -1%; }
  b:nth-child(3) { bottom: 4%; left: 27%; }
}

.ring-middle {
  inset: 13%;
  animation: orbit-spin-reverse 16s linear infinite;

  &::before {
    background: conic-gradient(from 80deg, rgba(91, 193, 185, 0.46), transparent 24% 48%, rgba(123, 211, 200, 0.42) 56% 78%, transparent 85%);
  }

  b:nth-child(1) { top: 4%; right: 24%; }
  b:nth-child(2) { bottom: 8%; left: 12%; }
}

.ring-inner {
  inset: 27%;
  border: 1px solid rgba(100, 195, 188, 0.28);
  background: rgba(255, 255, 255, 0.24);
  box-shadow: 0 0 0 0.65rem rgba(119, 211, 198, 0.045), inset 0 0 24px rgba(102, 206, 196, 0.08);
  animation: orbit-breathe 4.8s ease-in-out infinite reverse;

  &::before { display: none; }
}

.orbit-core {
  position: absolute;
  z-index: 3;
  inset: 31.5%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(226, 249, 244, 0.88));
  box-shadow: 0 15px 36px rgba(57, 158, 151, 0.15);

  > span {
    display: grid;
    width: 2rem;
    height: 2rem;
    place-items: center;
    border-radius: 0.65rem;
    color: #fff;
    background: linear-gradient(145deg, #6ed4c6, #42b1bb);
    box-shadow: 0 8px 16px rgba(63, 168, 170, 0.22);
    font-size: 0.82rem;
  }

  > b {
    margin-top: 0.48rem;
    color: #336560;
    font-size: 0.72rem;
    white-space: nowrap;
  }

  > small {
    margin-top: 0.2rem;
    color: #82a49f;
    font-size: 0.4rem;
    letter-spacing: 0.08em;
    white-space: nowrap;
  }
}

.orbit-label {
  position: absolute;
  z-index: 4;
  display: flex;
  align-items: center;
  gap: 0.48rem;
  min-width: 7.8rem;
  padding: 0.55rem 0.68rem;
  border: 1px solid rgba(147, 214, 207, 0.55);
  border-radius: 1rem;
  background: rgba(255, 255, 255, 0.68);
  box-shadow: 0 9px 22px rgba(57, 143, 138, 0.08);
  backdrop-filter: blur(9px);
  animation: orbit-float 5s ease-in-out infinite;

  > i {
    display: grid;
    width: 1.7rem;
    height: 1.7rem;
    place-items: center;
    border-radius: 50%;
    color: #50b6af;
    background: #e6f8f4;
    font-size: 0.7rem;
  }

  span {
    display: flex;
    flex-direction: column;
  }

  b {
    color: #3c6c67;
    font-size: 0.66rem;
    font-weight: 600;
    white-space: nowrap;
  }

  small {
    margin-top: 0.16rem;
    color: #8ca6a2;
    font-size: 0.48rem;
  }
}

.label-insight { top: 42%; left: 0; }
.label-match { top: 26%; right: -0.5rem; animation-delay: -1.6s; }
.label-growth { right: 1.5rem; bottom: 9%; animation-delay: -3.1s; }

.label-growth > i {
  color: #5faf87;
  background: #ebf8ef;
}

.orbit-status {
  position: absolute;
  z-index: 3;
  bottom: 0.9rem;
  left: 0.65rem;
  display: flex;
  align-items: center;
  gap: 0.42rem;
  color: #7f9f9b;
  font-size: 0.5rem;
  font-weight: 600;
  letter-spacing: 0.14em;

  i {
    width: 0.38rem;
    height: 0.38rem;
    border-radius: 50%;
    background: #68cdb5;
    box-shadow: 0 0 0 0.26rem rgba(104, 205, 181, 0.13);
  }
}

@keyframes orbit-spin {
  to { transform: rotate(360deg); }
}

@keyframes orbit-spin-reverse {
  to { transform: rotate(-360deg); }
}

@keyframes orbit-breathe {
  0%, 100% { opacity: 0.72; transform: scale(0.96); }
  50% { opacity: 1; transform: scale(1.05); }
}

@keyframes orbit-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-0.38rem); }
}

@media (prefers-reduced-motion: reduce) {
  .orbit-ring,
  .orbit-glow,
  .ring-inner,
  .orbit-label {
    animation: none;
  }
}

/* 左侧平台能力可视化 */
.platform-visual {
  position: relative;
  width: min(100%, 52rem);
  height: 18rem;
  margin-top: 2.75rem;
  overflow: hidden;
  border: 1px solid rgba(129, 225, 207, 0.25);
  border-radius: 1.1rem;
  color: #effff9;
  background:
    radial-gradient(circle at 53% 51%, rgba(121, 235, 193, 0.19), transparent 24%),
    radial-gradient(circle at 91% 10%, rgba(109, 207, 238, 0.14), transparent 28%),
    linear-gradient(135deg, #103e3e 0%, #0b3134 52%, #123b3c 100%);
  box-shadow: 0 20px 40px rgba(25, 91, 83, 0.16);
}

.platform-visual::before,
.platform-visual::after {
  content: '';
  position: absolute;
  z-index: 0;
  border: 1px solid rgba(147, 239, 213, 0.1);
  border-radius: 50%;
  pointer-events: none;
}

.platform-visual::before {
  top: -9rem;
  right: -4rem;
  width: 19rem;
  height: 19rem;
}

.platform-visual::after {
  right: -8rem;
  bottom: -13rem;
  width: 24rem;
  height: 24rem;
  box-shadow: 0 0 0 4rem rgba(129, 225, 207, 0.018);
}

.visual-noise {
  position: absolute;
  z-index: 0;
  inset: 0;
  opacity: 0.45;
  background-image:
    linear-gradient(rgba(219, 255, 247, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(219, 255, 247, 0.06) 1px, transparent 1px);
  background-size: 28px 28px;
  mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.9), transparent 94%);
}

.visual-heading {
  position: absolute;
  z-index: 2;
  top: 1.2rem;
  left: 1.4rem;
  display: flex;
  flex-direction: column;

  > span {
    color: #9de3d3;
    font-size: 0.58rem;
    font-weight: 700;
    letter-spacing: 0.14em;

    i { margin-right: 0.25rem; color: #a9ed79; }
  }

  strong {
    margin-top: 0.28rem;
    color: #f3fffb;
    font-size: 1rem;
    font-weight: 600;
    letter-spacing: 0.06em;
  }

  small {
    margin-top: 0.28rem;
    color: rgba(203, 237, 230, 0.62);
    font-size: 0.62rem;
  }
}

.visual-links {
  position: absolute;
  z-index: 1;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;

  path {
    fill: none;
    stroke: url(#careerLink);
    stroke-width: 1.8;
    stroke-linecap: round;
    stroke-linejoin: round;
  }

  .dash-link {
    stroke-dasharray: 3 9;
    opacity: 0.55;
  }

  circle {
    fill: #a6edcf;
    filter: drop-shadow(0 0 5px rgba(166, 237, 207, 0.85));
  }
}

.engine-node {
  position: absolute;
  z-index: 3;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 4.8rem;
  transform: translate(-50%, -50%);
  color: #dff7f0;
  text-align: center;

  i,
  b {
    display: grid;
    width: 2.45rem;
    height: 2.45rem;
    place-items: center;
    border: 1px solid rgba(211, 255, 241, 0.45);
    border-radius: 50%;
    color: #b6f5e1;
    background: rgba(8, 43, 46, 0.82);
    box-shadow: 0 0 0 0.35rem rgba(157, 231, 211, 0.06), inset 0 0 16px rgba(101, 229, 196, 0.08);
    font-size: 0.92rem;
    font-style: normal;
  }

  span {
    margin-top: 0.34rem;
    font-size: 0.66rem;
    font-weight: 600;
    letter-spacing: 0.04em;
    white-space: nowrap;
  }

  small {
    margin-top: 0.16rem;
    color: rgba(177, 225, 215, 0.55);
    font-size: 0.42rem;
    letter-spacing: 0.08em;
    white-space: nowrap;
  }
}

.node-job { top: 67%; left: 17.2%; }
.node-profile { top: 29%; left: 32%; }
.node-core { top: 54%; left: 50.5%; }
.node-insight { top: 28%; left: 71.8%; }
.node-growth { top: 68%; left: 85%; }

.node-core {
  i,
  b {
    width: 3.35rem;
    height: 3.35rem;
    border-color: rgba(214, 255, 168, 0.78);
    color: #113e37;
    background: linear-gradient(145deg, #aef17c, #65d7a0);
    box-shadow: 0 0 0 0.45rem rgba(174, 241, 124, 0.1), 0 10px 24px rgba(97, 220, 154, 0.28);
    font-size: 0.92rem;
    letter-spacing: 0.03em;
  }

  span { color: #c8f796; }
}

.visual-metrics {
  position: absolute;
  z-index: 3;
  bottom: 1rem;
  left: 1.4rem;
  display: flex;
  gap: 0.85rem;
  color: rgba(211, 242, 235, 0.76);
  font-size: 0.58rem;

  span {
    display: flex;
    align-items: center;
    gap: 0.28rem;
  }

  b {
    color: #a8ec76;
    font-size: 0.52rem;
    letter-spacing: 0.05em;
  }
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
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 34rem;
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
  flex: 1;
  min-height: 0;
  margin-top: 1rem;
}

.register-mode {
  .tabs {
    margin-bottom: 0.5rem;
  }

  .form-container {
    margin-top: 0.35rem;
  }
}

.login-form,
.register-form {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.login-form > .form-actions {
  margin-top: auto;
}

.register-form > .submit-btn {
  margin-top: auto;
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
  margin-bottom: 0.75rem;
}

.register-type-options {
  box-sizing: border-box;
  display: flex;
  width: 100%;
  gap: 0.4rem;
  padding: 0.3rem;
  border: 1px solid #deebe8;
  border-radius: 0.65rem;
  background: #f6fbfa;
}

.register-type-option {
  box-sizing: border-box;
  flex: 1;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  min-width: 0;
  min-height: 2.55rem;
  padding: 0.55rem 0.75rem;
  border: 1px solid transparent;
  border-radius: 0.45rem;
  cursor: pointer;
  transition: all 0.3s ease;
  background: transparent;
  
  input {
    display: none;
  }
  
  i {
    font-size: 1.05rem;
    color: #8aa09d;
    margin: 0 0.5rem 0 0;
    transition: color 0.3s ease;
  }
  
  span {
    font-size: 0.875rem;
    color: #526a67;
    font-weight: 500;
    white-space: nowrap;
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
    background: #ffffff;
    box-shadow: 0 4px 12px rgba(67, 156, 157, 0.1);
    
    i {
      color: #4db4c0;
    }
    
    span {
      color: #306b69;
    }
  }
}

.register-fields-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.75rem;
}

.register-form {
  :deep(.register-type-item .el-form-item__content) {
    display: block;
    width: 100%;
  }

  :deep(.el-form-item) {
    margin-bottom: 0.65rem;
  }

  :deep(.el-input__wrapper) {
    min-height: 38px;
  }

  .input-label {
    width: 100%;
    margin-bottom: 0.18rem;
  }

  .form-actions {
    margin-bottom: 0;
  }

  .captcha-container {
    gap: 0.75rem;
  }

  .register-code {
    flex: 0 0 34%;
    height: 38px;
    overflow: hidden;
    border: 1px solid #d7e8e5;
    border-radius: 0.45rem;
  }

  .register-code-img {
    display: block;
    width: 100%;
    height: 100%;
    margin: 0;
    object-fit: cover;
  }

  > .submit-btn {
    flex-shrink: 0;
  }
}

.register-fields-row :deep(.el-form-item) {
  min-width: 0;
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

  .platform-visual {
    height: 16rem;
    margin-top: 2rem;
  }

  .platform-showcase {
    position: relative;
    top: auto;
    left: auto;
    width: 100%;
    height: 16.5rem;
    margin-top: 2rem;
  }

  .hero-core-showcase {
    position: relative;
    top: auto;
    left: auto;
    width: 100%;
    height: 17rem;
    margin-top: 2.25rem;
  }

  .hero-core-copy {
    left: 0;
  }

  .hero-core-orbit {
    left: 66%;
    transform: translate(-50%, -50%) scale(0.9);
  }

  .auth-box {
    height: 34rem;
    padding: 1.5rem;
  }

  .footer {
    padding-bottom: 1.25rem;
  }
}

@media (max-width: 480px) {
  .auth-box {
    height: 41rem;
  }

  .register-fields-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}

/* 仅将左上角、左下角 Logo 对齐到左侧主文案 */
@media (min-width: 768px) {
  .nav-content,
  .footer-content {
    width: 100%;
    max-width: 68rem;
    padding: 0;
    transform: translateX(-1.2rem) !important;
  }
}

@media (min-width: 1400px) {
  .nav-content,
  .footer-content {
    transform: translateX(-5.5rem) !important;
  }
}
</style>
