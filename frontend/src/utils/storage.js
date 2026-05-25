// Token persistence utilities
const KEYS = {
  TOKEN: 'todolist_token',
  REFRESH_TOKEN: 'todolist_refresh_token',
  USER_ID: 'todolist_user_id',
  USER_INFO: 'todolist_user_info'
}

export function getToken() {
  return uni.getStorageSync(KEYS.TOKEN) || ''
}

export function setToken(token) {
  uni.setStorageSync(KEYS.TOKEN, token)
}

export function getRefreshToken() {
  return uni.getStorageSync(KEYS.REFRESH_TOKEN) || ''
}

export function setRefreshToken(token) {
  uni.setStorageSync(KEYS.REFRESH_TOKEN, token)
}

export function getUserId() {
  return uni.getStorageSync(KEYS.USER_ID) || null
}

export function setUserId(id) {
  uni.setStorageSync(KEYS.USER_ID, id)
}

export function getUserInfo() {
  try {
    const data = uni.getStorageSync(KEYS.USER_INFO)
    return data ? JSON.parse(data) : null
  } catch {
    return null
  }
}

export function setUserInfo(info) {
  uni.setStorageSync(KEYS.USER_INFO, JSON.stringify(info))
}

export function clearAll() {
  Object.values(KEYS).forEach(key => uni.removeStorageSync(key))
}

export function isLoggedIn() {
  return !!getToken()
}
