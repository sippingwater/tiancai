import Cookies from 'js-cookie'

const TOKEN_KEY = 'crm-token'

/**
 * 将 JWT 持久化到 Cookie；有效期与后端默认 24 小时保持一致。
 */
export function setToken(token) {
  Cookies.set(TOKEN_KEY, token, { expires: 1, sameSite: 'Lax', path: '/' })
}

export function getToken() {
  return Cookies.get(TOKEN_KEY) || ''
}

export function removeToken() {
  Cookies.remove(TOKEN_KEY, { path: '/' })
}
