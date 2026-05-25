<template>
  <view class="page-container auth-page">
    <view class="auth-logo">
      <text class="logo-icon">✨</text>
      <text class="logo-title">Join ToDoList</text>
      <text class="logo-subtitle">Start your learning journey</text>
    </view>

    <view class="auth-form">
      <view class="form-group">
        <text class="input-label">Username *</text>
        <input
          class="input-field"
          v-model="form.username"
          placeholder="At least 3 characters"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">Email *</text>
        <input
          class="input-field"
          v-model="form.email"
          type="text"
          placeholder="your@email.com"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">Nickname</text>
        <input
          class="input-field"
          v-model="form.nickname"
          placeholder="What should we call you?"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">Password *</text>
        <input
          class="input-field"
          v-model="form.password"
          type="password"
          placeholder="At least 6 characters"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="btn-primary login-btn" @tap="handleRegister" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">Create Account</text>
        <text v-else>Creating...</text>
      </view>

      <view class="auth-switch">
        <text class="text-muted">Already have an account? </text>
        <text class="switch-link" @tap="goLogin">Sign in</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
const submitting = ref(false)

const form = reactive({
  username: '',
  email: '',
  nickname: '',
  password: ''
})

async function handleRegister() {
  if (!form.username.trim() || form.username.trim().length < 3) {
    uni.showToast({ title: 'Username must be at least 3 characters', icon: 'none' })
    return
  }
  if (!form.email.trim() || !form.email.includes('@')) {
    uni.showToast({ title: 'Please enter a valid email', icon: 'none' })
    return
  }
  if (!form.password || form.password.length < 6) {
    uni.showToast({ title: 'Password must be at least 6 characters', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    await authStore.register({
      username: form.username.trim(),
      email: form.email.trim(),
      nickname: form.nickname.trim() || undefined,
      password: form.password
    })
    uni.switchTab({ url: '/pages/home/index' })
  } catch (e) {
    // Error handled by request interceptor
  } finally {
    submitting.value = false
  }
}

function goLogin() {
  uni.navigateBack()
}
</script>

<style scoped>
.auth-page {
  display: flex;
  flex-direction: column;
  padding: 48rpx 48rpx;
}
.auth-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0 40rpx;
}
.logo-icon { font-size: 64rpx; }
.logo-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #B22A2A;
  margin-top: 16rpx;
}
.logo-subtitle {
  font-size: 26rpx;
  color: #8B7355;
  margin-top: 8rpx;
}
.auth-form {
  width: 100%;
}
.form-group {
  margin-bottom: 24rpx;
}
.login-btn {
  width: 100%;
  padding: 28rpx 0;
  margin-top: 16rpx;
  text-align: center;
  font-size: 34rpx;
  color: #FFFFFF;
  background-color: #B22A2A;
  border-radius: 16rpx;
}
.btn-disabled {
  opacity: 0.6;
}
.auth-switch {
  text-align: center;
  margin-top: 40rpx;
}
.switch-link {
  color: #B22A2A;
  font-weight: 600;
}
</style>
