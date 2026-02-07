import request from '@/utils/request'

export function login(username, password) {
  return request.post('/auth/login', { username, password })
}

export function getUserInfo() {
  return request.get('/auth/info')
}

export function logout() {
  return request.post('/auth/logout')
}

export function updatePassword(oldPassword, newPassword) {
  return request.put('/auth/password', { oldPassword, newPassword })
}
