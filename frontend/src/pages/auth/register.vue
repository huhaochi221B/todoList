<template>
  <view class="page-container auth-page">
    <view class="auth-logo">
      <text class="logo-title">加入 ToDoList</text>
      <text class="logo-subtitle">开启你的学习之旅</text>
    </view>

    <view class="auth-form">
      <view class="form-group">
        <text class="input-label">用户名 *</text>
        <input
          class="input-field"
          v-model="form.username"
          placeholder="至少 3 个字符"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">邮箱 *</text>
        <input
          class="input-field"
          v-model="form.email"
          type="text"
          placeholder="your@email.com"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">昵称</text>
        <input
          class="input-field"
          v-model="form.nickname"
          placeholder="怎么称呼你？"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="form-group">
        <text class="input-label">密码 *</text>
        <input
          class="input-field"
          v-model="form.password"
          type="password"
          placeholder="至少 6 个字符"
          placeholder-style="color: #C4B5A0"
        />
      </view>

      <view class="btn-primary login-btn" @tap="handleRegister" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">创建账号</text>
        <text v-else>创建中...</text>
      </view>

      <view class="auth-switch">
        <text class="text-muted">已有账号？</text>
        <text class="switch-link" @tap="goLogin">去登录</text>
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
    uni.showToast({ title: '用户名至少需要 3 个字符', icon: 'none' })
    return
  }
  if (!form.email.trim() || !form.email.includes('@')) {
    uni.showToast({ title: '请输入有效的邮箱地址', icon: 'none' })
    return
  }
  if (!form.password || form.password.length < 6) {
    uni.showToast({ title: '密码至少需要 6 个字符', icon: 'none' })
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
