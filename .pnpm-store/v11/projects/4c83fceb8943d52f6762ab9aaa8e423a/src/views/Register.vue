<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Briefcase,
  Lock,
  Message,
  OfficeBuilding,
  Phone,
  User
} from '@element-plus/icons-vue'
import { registerUser } from '../api/user'

const registerFormRef = ref()
const submitting = ref(false)

const registerForm = reactive({
  name: '',
  email: '',
  company: '',
  phone: '',
  password: '',
  confirmPassword: '',
  agreement: false
})

const validateConfirmPassword = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validateAgreement = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请阅读并同意服务条款和隐私政策'))
  } else {
    callback()
  }
}

const rules = reactive({
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 100, message: '姓名长度为2到100个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] },
    { max: 255, message: '邮箱长度不能超过255个字符', trigger: 'blur' }
  ],
  company: [
    { required: true, message: '请输入公司名称', trigger: 'blur' },
    { max: 200, message: '公司名称不能超过200个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: ['blur', 'change'] }
  ],
  agreement: [{ validator: validateAgreement, trigger: 'change' }]
})

const handleRegister = async () => {
  if (!registerFormRef.value || submitting.value) return

  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const { agreement: _agreement, ...payload } = registerForm
    await registerUser(payload)
    ElMessage.success('注册成功，即将前往登录页')

    // 登录页在阶段 2 实现，固定跳转地址提前与路由约定保持一致。
    window.setTimeout(() => window.location.assign('/login'), 800)
  } catch {
    // 统一请求层已经显示后端业务错误信息。
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="register-page">
    <section class="brand-panel" aria-label="CRM 产品介绍">
      <div class="brand-content">
        <div class="brand-icon">
          <el-icon><OfficeBuilding /></el-icon>
        </div>

        <h1>开始您的CRM之旅</h1>
        <p class="brand-subtitle">
          加入我们，体验全新的客户关系管理方式，让业务增长更简单
        </p>

        <div class="benefits-card">
          <h2>为什么选择我们？</h2>
          <ul>
            <li>强大的客户管理功能</li>
            <li>智能销售数据分析</li>
            <li>高效的团队协作</li>
            <li>7×24小时技术支持</li>
          </ul>
        </div>
      </div>
    </section>

    <section class="form-panel">
      <div class="register-card">
        <div class="form-logo">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <h2>创建账户</h2>
        <p class="form-subtitle">填写信息，开启您的CRM体验</p>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="rules"
          label-position="top"
          require-asterisk-position="right"
          class="register-form"
          @submit.prevent="handleRegister"
        >
          <el-form-item label="姓名" prop="name">
            <el-input
              v-model.trim="registerForm.name"
              :prefix-icon="User"
              maxlength="100"
              placeholder="请输入您的姓名"
              clearable
            />
          </el-form-item>

          <el-form-item label="邮箱地址" prop="email">
            <el-input
              v-model.trim="registerForm.email"
              :prefix-icon="Message"
              maxlength="255"
              placeholder="your.email@company.com"
              clearable
            />
          </el-form-item>

          <el-form-item label="公司名称" prop="company">
            <el-input
              v-model.trim="registerForm.company"
              :prefix-icon="Briefcase"
              maxlength="200"
              placeholder="请输入公司名称"
              clearable
            />
          </el-form-item>

          <el-form-item label="手机号码" prop="phone">
            <el-input
              v-model.trim="registerForm.phone"
              :prefix-icon="Phone"
              maxlength="11"
              inputmode="numeric"
              placeholder="请输入手机号码"
              clearable
            />
          </el-form-item>

          <el-form-item label="登录密码" prop="password">
            <el-input
              v-model="registerForm.password"
              :prefix-icon="Lock"
              maxlength="20"
              placeholder="至少6个字符"
              show-password
              type="password"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              :prefix-icon="Lock"
              maxlength="20"
              placeholder="再次输入密码"
              show-password
              type="password"
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <el-form-item prop="agreement" class="agreement-item">
            <el-checkbox v-model="registerForm.agreement">
              我已阅读并同意
              <a href="/terms" target="_blank" @click.stop>服务条款</a>
              和
              <a href="/privacy" target="_blank" @click.stop>隐私政策</a>
            </el-checkbox>
          </el-form-item>

          <el-button
            class="register-button"
            color="#8b05f5"
            native-type="submit"
            :loading="submitting"
          >
            注册账户
          </el-button>
        </el-form>

        <p class="login-link">
          已有账户？<a href="/login">立即登录</a>
        </p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.register-page {
  display: grid;
  grid-template-columns: minmax(440px, 51.3%) minmax(460px, 48.7%);
  min-height: 100vh;
  background: #fff;
}

.brand-panel {
  position: relative;
  display: flex;
  align-items: center;
  overflow: hidden;
  padding: 64px 10%;
  color: #fff;
  background:
    radial-gradient(circle at 22% 20%, rgb(255 255 255 / 8%), transparent 27%),
    linear-gradient(145deg, #7b00e8 0%, #9c00f4 54%, #8300dc 100%);
}

.brand-panel::after {
  position: absolute;
  right: -150px;
  bottom: -190px;
  width: 430px;
  height: 430px;
  content: '';
  border-radius: 50%;
  background: rgb(255 255 255 / 3%);
}

.brand-content {
  position: relative;
  z-index: 1;
  width: min(610px, 100%);
  margin: 0 auto;
}

.brand-icon,
.form-logo {
  display: grid;
  place-items: center;
  color: #8b05f5;
  background: #fff;
  box-shadow: 0 12px 32px rgb(74 0 134 / 16%);
}

.brand-icon {
  width: 58px;
  height: 58px;
  margin-bottom: 30px;
  border-radius: 12px;
  font-size: 36px;
}

.brand-content h1 {
  margin: 0;
  font-size: clamp(32px, 2.35vw, 46px);
  line-height: 1.24;
  letter-spacing: -0.8px;
}

.brand-subtitle {
  margin: 18px 0 42px;
  color: rgb(255 255 255 / 88%);
  font-size: 17px;
  line-height: 1.8;
}

.benefits-card {
  width: min(500px, 100%);
  padding: 25px 30px;
  border: 1px solid rgb(255 255 255 / 8%);
  border-radius: 12px;
  background: rgb(112 0 209 / 22%);
  box-shadow: inset 0 1px 0 rgb(255 255 255 / 5%);
}

.benefits-card h2 {
  margin: 0 0 16px;
  font-size: 17px;
}

.benefits-card ul {
  display: grid;
  gap: 12px;
  margin: 0;
  padding: 0;
  list-style: none;
  color: rgb(255 255 255 / 90%);
  font-size: 14px;
}

.benefits-card li::before {
  margin-right: 10px;
  color: #fff;
  content: '◆';
  font-size: 8px;
  vertical-align: 2px;
}

.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 34px 56px;
}

.register-card {
  width: min(100%, 480px);
}

.form-logo {
  width: 54px;
  height: 54px;
  margin: 0 auto 18px;
  border-radius: 12px;
  color: #fff;
  background: linear-gradient(145deg, #9f16ff, #7f00ed);
  font-size: 31px;
}

.register-card > h2 {
  margin: 0;
  color: #222438;
  font-size: 30px;
  line-height: 1.25;
  text-align: center;
}

.form-subtitle {
  margin: 10px 0 27px;
  color: #8a8d99;
  font-size: 14px;
  text-align: center;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.register-form :deep(.el-form-item__label) {
  height: auto;
  margin-bottom: 7px;
  padding: 0;
  color: #4d5060;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.25;
}

.register-form :deep(.el-input__wrapper) {
  min-height: 43px;
  padding: 1px 13px;
  border-radius: 7px;
  box-shadow: 0 0 0 1px #dcdde4 inset;
  transition: box-shadow 0.2s ease;
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b7a7ca inset;
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #8b05f5 inset;
}

.register-form :deep(.el-input__prefix) {
  color: #9295a1;
  font-size: 16px;
}

.agreement-item {
  margin-top: -2px;
  margin-bottom: 15px !important;
}

.agreement-item :deep(.el-form-item__content) {
  line-height: 1.4;
}

.agreement-item :deep(.el-checkbox) {
  height: auto;
  white-space: normal;
}

.agreement-item :deep(.el-checkbox__label) {
  padding-left: 8px;
  color: #767986;
  font-size: 12px;
}

.agreement-item a,
.login-link a {
  color: #8b05f5;
  text-decoration: none;
}

.agreement-item a:hover,
.login-link a:hover {
  text-decoration: underline;
}

.register-button {
  width: 100%;
  height: 44px;
  border: 0;
  border-radius: 7px;
  font-size: 15px;
  font-weight: 600;
  box-shadow: 0 9px 22px rgb(139 5 245 / 18%);
}

.login-link {
  margin: 21px 0 0;
  color: #92949e;
  font-size: 13px;
  text-align: center;
}

@media (max-height: 900px) and (min-width: 901px) {
  .form-panel {
    padding-top: 24px;
    padding-bottom: 24px;
  }

  .form-logo {
    width: 46px;
    height: 46px;
    margin-bottom: 10px;
    font-size: 27px;
  }

  .register-card > h2 {
    font-size: 26px;
  }

  .form-subtitle {
    margin: 6px 0 18px;
  }

  .register-form :deep(.el-form-item) {
    margin-bottom: 13px;
  }

  .register-form :deep(.el-input__wrapper) {
    min-height: 38px;
  }
}

@media (max-width: 900px) {
  .register-page {
    display: block;
    background: #f8f5fc;
  }

  .brand-panel {
    min-height: 260px;
    padding: 42px 28px 48px;
  }

  .brand-icon {
    width: 48px;
    height: 48px;
    margin-bottom: 20px;
    font-size: 29px;
  }

  .brand-subtitle {
    margin: 12px 0 22px;
  }

  .benefits-card {
    display: none;
  }

  .form-panel {
    min-height: auto;
    padding: 42px 20px 52px;
  }

  .register-card {
    padding: 30px 26px;
    border-radius: 16px;
    background: #fff;
    box-shadow: 0 16px 50px rgb(52 26 73 / 10%);
  }
}

@media (max-width: 520px) {
  .brand-panel {
    min-height: 220px;
  }

  .brand-content h1 {
    font-size: 28px;
  }

  .brand-subtitle {
    font-size: 14px;
  }

  .form-panel {
    padding: 0;
  }

  .register-card {
    width: 100%;
    padding: 34px 20px 44px;
    border-radius: 0;
    box-shadow: none;
  }
}
</style>
