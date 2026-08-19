<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  Lock,
  Message,
  OfficeBuilding,
  TrendCharts,
  UserFilled
} from '@element-plus/icons-vue'
import { login } from '../api/user'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref()
const submitting = ref(false)

const loginForm = reactive({
  email: '',
  password: ''
})

const rules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6到20个字符', trigger: 'blur' }
  ]
}

const resolveRedirect = () => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  return redirect.startsWith('/') && !redirect.startsWith('//')
    ? redirect
    : '/home/dashboard'
}

const handleLogin = async () => {
  if (!loginFormRef.value || submitting.value) return

  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const result = await login({
      email: loginForm.email.trim().toLowerCase(),
      password: loginForm.password
    })
    const { token, userId, name, email, company, phone, perms } = result.data

    userStore.setAuth(
      token,
      { id: userId, name, email, company, phone },
      perms
    )
    ElMessage.success('登录成功')
    await router.replace(resolveRedirect())
  } catch {
    // 请求层统一展示后端业务错误。
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="brand-panel" aria-label="CRM 产品介绍">
      <div class="brand-content">
        <div class="brand-logo">
          <el-icon><UserFilled /></el-icon>
        </div>
        <h1>企业级CRM系统</h1>
        <p class="brand-description">
          全方位管理客户关系，提升销售业绩，掌握商机动态，助力企业发展
        </p>

        <ul class="feature-list">
          <li>
            <span class="feature-icon"><el-icon><OfficeBuilding /></el-icon></span>
            <span><strong>客户管理</strong><small>集中管理客户信息和业务往来</small></span>
          </li>
          <li>
            <span class="feature-icon"><el-icon><TrendCharts /></el-icon></span>
            <span><strong>销售分析</strong><small>数据驱动决策，提升团队销售效率</small></span>
          </li>
          <li>
            <span class="feature-icon"><el-icon><DataAnalysis /></el-icon></span>
            <span><strong>业务洞察</strong><small>实时掌握企业经营与客户趋势</small></span>
          </li>
        </ul>
      </div>
    </section>

    <section class="form-panel">
      <div class="login-card">
        <div class="form-logo">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <h2>欢迎回来</h2>
        <p class="form-subtitle">登录您的企业CRM账户</p>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          label-position="top"
          class="login-form"
          @submit.prevent="handleLogin"
        >
          <el-form-item label="邮箱地址" prop="email">
            <el-input
              v-model.trim="loginForm.email"
              :prefix-icon="Message"
              autocomplete="email"
              maxlength="255"
              placeholder="your.email@company.com"
              clearable
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              :prefix-icon="Lock"
              autocomplete="current-password"
              maxlength="20"
              placeholder="请输入登录密码"
              show-password
              type="password"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-button
            class="login-button"
            color="#2463eb"
            native-type="submit"
            :loading="submitting"
          >
            登录
          </el-button>
        </el-form>

        <p class="register-link">
          还没有账户？<router-link to="/register">立即注册</router-link>
        </p>
      </div>
    </section>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: minmax(440px, 51%) minmax(440px, 49%);
  min-height: 100vh;
  background: #fff;
}

.brand-panel {
  position: relative;
  display: flex;
  align-items: center;
  overflow: hidden;
  padding: 70px 11%;
  color: #fff;
  background:
    radial-gradient(circle at 12% 14%, rgb(255 255 255 / 10%), transparent 28%),
    linear-gradient(145deg, #2868f2 0%, #1e57df 50%, #224cc9 100%);
}

.brand-panel::after {
  position: absolute;
  right: -180px;
  bottom: -230px;
  width: 520px;
  height: 520px;
  content: '';
  border-radius: 50%;
  background: rgb(255 255 255 / 4%);
}

.brand-content {
  position: relative;
  z-index: 1;
  width: min(570px, 100%);
  margin: 0 auto;
}

.brand-logo {
  display: grid;
  width: 58px;
  height: 58px;
  margin-bottom: 28px;
  place-items: center;
  border: 1px solid rgb(255 255 255 / 28%);
  border-radius: 16px;
  background: rgb(255 255 255 / 13%);
  font-size: 34px;
}

.brand-content h1 {
  margin: 0;
  font-size: clamp(33px, 3vw, 50px);
  letter-spacing: -1px;
}

.brand-description {
  max-width: 520px;
  margin: 18px 0 42px;
  color: rgb(255 255 255 / 84%);
  font-size: 16px;
  line-height: 1.85;
}

.feature-list {
  display: grid;
  gap: 24px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 15px;
}

.feature-icon {
  display: grid;
  flex: 0 0 38px;
  width: 38px;
  height: 38px;
  place-items: center;
  border-radius: 10px;
  color: #bcd4ff;
  background: rgb(255 255 255 / 12%);
  font-size: 19px;
}

.feature-list strong,
.feature-list small {
  display: block;
}

.feature-list strong {
  margin-bottom: 5px;
  font-size: 15px;
}

.feature-list small {
  color: rgb(255 255 255 / 68%);
  font-size: 12px;
}

.form-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 48px 70px;
}

.login-card {
  width: min(100%, 430px);
}

.form-logo {
  display: grid;
  width: 54px;
  height: 54px;
  margin: 0 auto 18px;
  place-items: center;
  border-radius: 13px;
  color: #fff;
  background: linear-gradient(145deg, #3274f6, #1c55da);
  box-shadow: 0 12px 28px rgb(36 99 235 / 24%);
  font-size: 29px;
}

.login-card h2 {
  margin: 0;
  color: #171b2e;
  font-size: 30px;
  text-align: center;
}

.form-subtitle {
  margin: 10px 0 34px;
  color: #8a8f9e;
  font-size: 14px;
  text-align: center;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 22px;
}

.login-form :deep(.el-form-item__label) {
  height: auto;
  margin-bottom: 8px;
  padding: 0;
  color: #414657;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.3;
}

.login-form :deep(.el-input__wrapper) {
  min-height: 46px;
  padding: 1px 14px;
  border-radius: 7px;
  box-shadow: 0 0 0 1px #dfe2ea inset;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #2463eb inset;
}

.login-form :deep(.el-input__prefix) {
  color: #9298a8;
  font-size: 17px;
}

.login-button {
  width: 100%;
  height: 46px;
  margin-top: 2px;
  border: 0;
  border-radius: 7px;
  font-size: 15px;
  font-weight: 600;
  box-shadow: 0 10px 24px rgb(36 99 235 / 20%);
}

.register-link {
  margin: 25px 0 0;
  color: #9397a4;
  font-size: 13px;
  text-align: center;
}

.register-link a {
  color: #2463eb;
  font-weight: 600;
  text-decoration: none;
}

@media (max-width: 880px) {
  .login-page {
    display: block;
    background: #f6f8fc;
  }

  .brand-panel {
    min-height: 270px;
    padding: 42px 30px;
  }

  .brand-description {
    margin-bottom: 0;
  }

  .feature-list {
    display: none;
  }

  .form-panel {
    min-height: auto;
    padding: 42px 20px 58px;
  }

  .login-card {
    padding: 34px 30px;
    border-radius: 16px;
    background: #fff;
    box-shadow: 0 18px 60px rgb(37 55 93 / 10%);
  }
}

@media (max-width: 520px) {
  .brand-panel {
    min-height: 230px;
  }

  .brand-content h1 {
    font-size: 30px;
  }

  .form-panel {
    padding: 0;
  }

  .login-card {
    width: 100%;
    padding: 38px 22px 48px;
    border-radius: 0;
    box-shadow: none;
  }
}
</style>
