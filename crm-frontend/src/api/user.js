import request from '../utils/request'

/** 提交登录凭据。 */
export function login(data) {
  return request({
    url: '/api/user/login',
    method: 'post',
    data
  })
}

/** 提交用户注册信息。 */
export function register(data) {
  return request({
    url: '/api/user/register',
    method: 'post',
    data
  })
}

// 保留阶段 1 的函数名，避免现有注册页面发生无关改动。
export const registerUser = register
