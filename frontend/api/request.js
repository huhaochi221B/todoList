import { API_BASE_URL, REQUEST_TIMEOUT, ERROR_MESSAGES } from '@/utils/constants'
import { getToken, setToken, getRefreshToken, setRefreshToken, clearAll } from '@/utils/storage'

let isRefreshing = false
let pendingQueue = []

// Process pending requests after refresh
function processQueue(error, token = null) {
  pendingQueue.forEach(({ resolve, reject }) => {
    if (error) {
      reject(error)
    } else {
      resolve(token)
    }
  })
  pendingQueue = []
}

// Refresh access token
async function refreshAccessToken() {
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    throw new Error('No refresh token available')
  }

  return new Promise((resolve, reject) => {
    uni.request({
      url: API_BASE_URL + '/auth/refresh',
      method: 'POST',
      header: { 'Content-Type': 'application/json' },
      data: { refreshToken },
      success: (res) => {
        if (res.statusCode === 200 && res.data && res.data.code === 200) {
          const { token, refreshToken: newRefreshToken } = res.data.data
          setToken(token)
          setRefreshToken(newRefreshToken)
          resolve(token)
        } else {
          clearAll()
          reject(new Error('Refresh failed'))
        }
      },
      fail: (err) => {
        clearAll()
        reject(err)
      }
    })
  })
}

// Core request function
export default function request(config = {}) {
  const url = API_BASE_URL + config.url
  const method = config.method || 'GET'
  const data = config.data || {}
  const timeout = config.timeout || REQUEST_TIMEOUT

  return new Promise((resolve, reject) => {
    function doRequest(token) {
      const header = {
        'Content-Type': 'application/json'
      }
      if (token) {
        header['Authorization'] = 'Bearer ' + token
      }

      uni.request({
        url,
        method,
        data,
        header,
        timeout,
        success: (res) => {
          // Handle 401 - try refresh
          if (res.statusCode === 401) {
            if (!isRefreshing) {
              isRefreshing = true
              refreshAccessToken()
                .then((newToken) => {
                  isRefreshing = false
                  processQueue(null, newToken)
                  doRequest(newToken)
                })
                .catch((err) => {
                  isRefreshing = false
                  processQueue(err)
                  reject(err)
                  // Redirect to login
                  uni.reLaunch({ url: '/pages/auth/login' })
                })
            } else {
              // Queue this request while refresh is in progress
              pendingQueue.push({
                resolve: (newToken) => doRequest(newToken),
                reject
              })
            }
            return
          }

          // Handle other status codes
          if (res.statusCode >= 200 && res.statusCode < 300) {
            // Unwrap ApiResponse envelope
            const apiResponse = res.data
            if (apiResponse && apiResponse.code === 200) {
              resolve(apiResponse.data)
            } else if (apiResponse && apiResponse.code) {
              const errorMsg = ERROR_MESSAGES[apiResponse.code] || apiResponse.message || 'Request failed'
              uni.showToast({ title: errorMsg, icon: 'none', duration: 2000 })
              reject({ code: apiResponse.code, message: errorMsg })
            } else {
              resolve(res.data)
            }
          } else {
            const errorMsg = 'Server error (' + res.statusCode + ')'
            uni.showToast({ title: errorMsg, icon: 'none', duration: 2000 })
            reject({ code: res.statusCode, message: errorMsg })
          }
        },
        fail: (err) => {
          const errorMsg = 'Network error. Please check your connection.'
          uni.showToast({ title: errorMsg, icon: 'none', duration: 2000 })
          reject(err)
        }
      })
    }

    // Start request with current token
    const token = getToken()
    doRequest(token)
  })
}
