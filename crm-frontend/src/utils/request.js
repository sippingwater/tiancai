import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useUserStore } from '../stores/user'

const request = axios.create({
  baseURL:  'http://192.168.79.100:8080',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers = config.headers || {}
      config.headers.token = userStore.token
    }
    return config
  },
  (error) => Promise.reject(error)
)

let redirectingToLogin = false

/**
 * 业务 401 与 HTTP 401 使用同一套退出登录流程。
 */
const handleUnauthorized = () => {
  const userStore = useUserStore()
  userStore.clearAuth()
  ElMessage.warning('登录已过期')

  if (router.currentRoute.value.path !== '/login' && !redirectingToLogin) {
    redirectingToLogin = true
    const redirect = router.currentRoute.value.fullPath
    router
      .push({ path: '/login', query: { redirect } })
      .finally(() => {
        redirectingToLogin = false
      })
  }
}

request.interceptors.response.use(
  (response) => {
    const result = response.data

    if (result?.code === '200') {
      return result
    }

    if (result?.code === '401') {
      handleUnauthorized()
      return Promise.reject(new Error('登录已过期'))
    }

    const message = result?.msg || '请求失败，请稍后重试'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    if (error.response?.status === 401) {
      handleUnauthorized()
      return Promise.reject(error)
    }

    const message = error.response?.data?.msg || '网络异常，请检查后端服务'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
