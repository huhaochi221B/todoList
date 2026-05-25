import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authAPI } from '@/api/auth'
import { setToken, setRefreshToken, setUserId, setUserInfo, getToken, getRefreshToken, clearAll } from '@/utils/storage'

export const useAuthStore = defineStore('auth', () => {
  const token = ref('')
  const refreshToken = ref('')
  const userId = ref(null)
  const username = ref('')
  const nickname = ref('')
  const avatarUrl = ref('')
  const email = ref('')

  const isLoggedIn = computed(() => !!token.value)
  const displayName = computed(() => nickname.value || username.value)

  function initFromStorage() {
    const storedToken = getToken()
    const storedRefresh = getRefreshToken()
    if (storedToken) {
      token.value = storedToken
      refreshToken.value = storedRefresh
      // Try to restore user info
      const info = uni.getStorageSync('todolist_user_info')
      if (info) {
        try {
          const userInfo = JSON.parse(info)
          userId.value = userInfo.userId
          username.value = userInfo.username
          nickname.value = userInfo.nickname
          email.value = userInfo.email
          avatarUrl.value = userInfo.avatarUrl || ''
        } catch (e) {
          // ignore parse error
        }
      }
    }
  }

  async function login(credentials) {
    const res = await authAPI.login(credentials)
    setAuthData(res)
    return res
  }

  async function register(data) {
    const res = await authAPI.register(data)
    setAuthData(res)
    return res
  }

  function setAuthData(res) {
    token.value = res.token
    refreshToken.value = res.refreshToken
    userId.value = res.userId
    username.value = res.username
    nickname.value = res.nickname

    setToken(res.token)
    setRefreshToken(res.refreshToken)
    setUserId(res.userId)
    setUserInfo({
      userId: res.userId,
      username: res.username,
      nickname: res.nickname,
      email: '',
      avatarUrl: ''
    })
  }

  async function logout() {
    try {
      await authAPI.logout()
    } catch (e) {
      // ignore logout error
    }
    clearAuthData()
    uni.reLaunch({ url: '/pages/auth/login' })
  }

  function clearAuthData() {
    token.value = ''
    refreshToken.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    avatarUrl.value = ''
    email.value = ''
    clearAll()
  }

  async function fetchProfile() {
    const res = await authAPI.getProfile()
    nickname.value = res.nickname
    email.value = res.email
    avatarUrl.value = res.avatarUrl || ''
    username.value = res.username
  }

  async function updateProfile(data) {
    await authAPI.updateProfile(data)
    if (data.nickname) nickname.value = data.nickname
    if (data.avatarUrl) avatarUrl.value = data.avatarUrl
  }

  async function changePassword(data) {
    await authAPI.changePassword(data)
  }

  return {
    token, refreshToken, userId, username, nickname, avatarUrl, email,
    isLoggedIn, displayName,
    initFromStorage, login, register, logout, fetchProfile, updateProfile, changePassword
  }
})
