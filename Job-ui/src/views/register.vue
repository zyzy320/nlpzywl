<template>
  <div class="register">
    <el-form ref="registerRef" :model="registerForm" :rules="registerRules" class="register-form">
      <h3 class="title">{{ title }}</h3>
      
      <!-- 注册类型选择 -->
      <el-form-item prop="type" class="register-type">
        <span class="type-label">注册类型</span>
        <div class="type-options">
          <label 
            :class="['type-option', { active: registerForm.type === 'candidate' }]"
            @click="registerForm.type = 'candidate'"
          >
            <input type="radio" name="registerType" value="candidate" v-model="registerForm.type" />
            <i class="fa fa-user"></i>
            <span>求职者端</span>
          </label>
          <label 
            :class="['type-option', { active: registerForm.type === 'enterprise' }]"
            @click="registerForm.type = 'enterprise'"
          >
            <input type="radio" name="registerType" value="enterprise" v-model="registerForm.type" />
            <i class="fa fa-building"></i>
            <span>企业端</span>
          </label>
        </div>
      </el-form-item>
      
      <el-form-item prop="phone">
        <el-input 
          v-model="registerForm.phone"
          type="tel"
          size="large" 
          auto-complete="off" 
          inputmode="numeric"
          maxlength="11"
          placeholder="手机号"
          @update:modelValue="onPhoneInput"
        >
          <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="registerForm.password"
          type="password"
          size="large" 
          auto-complete="off"
          placeholder="密码"
          @keyup.enter="handleRegister"
        >
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="confirmPassword">
        <el-input
          v-model="registerForm.confirmPassword"
          type="password"
          size="large" 
          auto-complete="off"
          placeholder="确认密码"
          @keyup.enter="handleRegister"
        >
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="code" v-if="captchaEnabled">
        <el-input
          size="large" 
          v-model="registerForm.code"
          auto-complete="off"
          placeholder="验证码"
          style="width: 63%"
          @keyup.enter="handleRegister"
        >
          <template #prefix><svg-icon icon-class="validCode" class="el-input__icon input-icon" /></template>
        </el-input>
        <div class="register-code">
          <img :src="codeUrl" @click="getCode" class="register-code-img"/>
        </div>
      </el-form-item>
      <el-form-item prop="agree">
        <el-checkbox v-model="registerForm.agree">
          我已阅读并同意 服务条款 和 隐私政策
        </el-checkbox>
      </el-form-item>
      <el-form-item style="width:100%;">
        <el-button
          :loading="loading"
          size="large" 
          type="primary"
          style="width:100%;"
          @click.prevent="handleRegister"
        >
          <span v-if="!loading">注 册</span>
          <span v-else>注 册 中...</span>
        </el-button>
        <div style="float: right;">
          <router-link class="link-type" :to="'/login'">使用已有账户登录</router-link>
        </div>
      </el-form-item>
    </el-form>
    <!--  底部  -->
    <div class="el-register-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script setup>
import { ElMessage, ElMessageBox } from "element-plus"
import { getCodeImg, register } from "@/api/login"
import defaultSettings from '@/settings'

const title = import.meta.env.VITE_APP_TITLE
const footerContent = defaultSettings.footerContent
const router = useRouter()
const { proxy } = getCurrentInstance()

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
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号", trigger: ["blur", "change"] }
  ],
  password: [
    { required: true, trigger: "blur", message: "请输入您的密码" },
    { min: 5, max: 20, message: "用户密码长度必须介于 5 和 20 之间", trigger: "blur" },
    { pattern: /^[^<>"'|\\]+$/, message: "不能包含非法字符：< > \" ' \\\ |", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, trigger: "blur", message: "请再次输入您的密码" },
    { required: true, validator: equalToPassword, trigger: "blur" }
  ],
  code: [{ required: true, trigger: "change", message: "请输入验证码" }],
  agree: [{
    validator: (rule, value, callback) => {
      if (!value) callback(new Error("请同意服务条款和隐私政策"))
      else callback()
    },
    trigger: "change"
  }]
}

const codeUrl = ref("")
const loading = ref(false)
const captchaEnabled = ref(true)

function onPhoneInput(val) {
  registerForm.value.phone = String(val ?? "").replace(/\D/g, "").slice(0, 11)
}

function handleRegister() {
  if (!registerForm.value.agree) {
    ElMessage.warning("请先勾选同意服务条款和隐私政策")
    proxy.$refs.registerRef.validateField("agree")
    return
  }
  proxy.$refs.registerRef.validate(valid => {
    if (valid) {
      loading.value = true
      register(registerForm.value).then(res => {
        loading.value = false
        const phone = registerForm.value.phone
        ElMessageBox.alert("<font color='red'>恭喜你，手机号 " + phone + " 注册成功！</font>", "系统提示", {
          dangerouslyUseHTMLString: true,
          type: "success",
        }).then(() => {
          router.push("/login")
        }).catch(() => {})
      }).catch(() => {
        loading.value = false
        if (captchaEnabled) {
          getCode()
        }
      })
    }
  })
}

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled === undefined ? true : res.captchaEnabled
    if (captchaEnabled.value) {
      codeUrl.value = "data:image/gif;base64," + res.img
      registerForm.value.uuid = res.uuid
    }
  })
}

getCode()
</script>

<style lang='scss' scoped>
.register {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../assets/images/login-background.jpg");
  background-size: cover;
}
.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.register-form {
  border-radius: 6px;
  background: #ffffff;
  width: 400px;
  padding: 25px 25px 5px 25px;
  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
  }
  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}
.register-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}
.register-code {
  width: 33%;
  height: 40px;
  float: right;
  img {
    cursor: pointer;
    vertical-align: middle;
  }
}
.el-register-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}
.register-code-img {
  height: 40px;
  padding-left: 12px;
}

/* 注册类型选择样式 */
.register-type {
  margin-bottom: 20px;
}

.type-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 12px;
}

.type-options {
  display: flex;
  gap: 12px;
}

.type-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 12px;
  border: 2px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
  
  input {
    display: none;
  }
  
  i {
    font-size: 28px;
    color: #909399;
    margin-bottom: 8px;
    transition: color 0.3s ease;
  }
  
  span {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
    transition: color 0.3s ease;
  }
  
  &:hover {
    border-color: #155e75;
    background: #f0f9ff;
    
    i {
      color: #155e75;
    }
    
    span {
      color: #155e75;
    }
  }
  
  &.active {
    border-color: #155e75;
    background: linear-gradient(135deg, #e0f2fe 0%, #f0f9ff 100%);
    
    i {
      color: #155e75;
    }
    
    span {
      color: #155e75;
    }
  }
}
</style>
