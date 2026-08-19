import { defineStore } from 'pinia'
import { getToken, removeToken, setToken } from '../utils/auth'

const USER_INFO_KEY = 'crm-user-info'
const PERMS_KEY = 'crm-user-perms'

const readJson = (key, fallback) => {
  try {
    const value = window.localStorage.getItem(key)
    return value ? JSON.parse(value) : fallback
  } catch {
    return fallback
  }
}

/**
 * 保存当前登录用户、JWT 与权限集合。
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    userInfo: readJson(USER_INFO_KEY, {}),
    perms: readJson(PERMS_KEY, [])
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token)
  },

  actions: {
    setAuth(token, user, perms) {
      this.token = token || ''
      this.userInfo = user || {}
      this.perms = Array.isArray(perms) ? perms : []

      setToken(this.token)
      window.localStorage.setItem(USER_INFO_KEY, JSON.stringify(this.userInfo))
      window.localStorage.setItem(PERMS_KEY, JSON.stringify(this.perms))
    },

    clearAuth() {
      this.token = ''
      this.userInfo = {}
      this.perms = []

      removeToken()
      window.localStorage.removeItem(USER_INFO_KEY)
      window.localStorage.removeItem(PERMS_KEY)
    }
  }
})
