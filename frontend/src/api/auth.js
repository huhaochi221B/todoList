import request from './request'

export const authAPI = {
  login(data) {
    return request({ url: '/auth/login', method: 'POST', data })
  },
  register(data) {
    return request({ url: '/auth/register', method: 'POST', data })
  },
  refresh(data) {
    return request({ url: '/auth/refresh', method: 'POST', data })
  },
  logout() {
    return request({ url: '/auth/logout', method: 'POST' })
  },
  getProfile() {
    return request({ url: '/auth/profile', method: 'GET' })
  },
  updateProfile(data) {
    return request({ url: '/auth/profile', method: 'PUT', data })
  },
  changePassword(data) {
    return request({ url: '/auth/password', method: 'PUT', data })
  }
}
