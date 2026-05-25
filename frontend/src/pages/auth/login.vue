<template>
  <view class="page-container auth-page">
    <view class="auth-logo">
      <text class="logo-title">ToDoList</text>
      <text class="logo-subtitle">智能学习规划助手</text>
    </view>

    <view class="auth-form">
      <view class="form-group">
        <text class="input-label">用户名</text>
        <input
          class="input-field"
          v-model="form.username"
          placeholder="请输入用户名"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">密码</text>
        <input
          class="input-field"
          v-model="form.password"
          type="password"
          placeholder="请输入密码"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="btn-primary login-btn" @tap="handleLogin" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">登录</text>
        <text v-else>登录中...</text>
      </view>

      <view class="auth-switch">
        <text class="text-muted">还没有账号？</text>
        <text class="switch-link" @tap="goRegister">立即注册</text>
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
  password: ''
})

async function handleLogin() {
  if (!form.username.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!form.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    await authStore.login({
      username: form.username.trim(),
      password: form.password
    })
    uni.switchTab({ url: '/pages/home/index' })
  } catch (e) {
    // Error handled by request interceptor
  } finally {
    submitting.value = false
  }
}

function goRegister() {
  uni.navigateTo({ url: '/pages/auth/register' })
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
  padding: 80rpx 0 60rpx;
}
.logo-title {
  font-size: 48rpx;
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
  margin-bottom: 32rpx;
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
