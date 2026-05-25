<template>
  <view class="page-container">
    <!-- Profile Header -->
    <view class="profile-header">
      <AvatarUpload
        :src="authStore.avatarUrl"
        :nickname="authStore.displayName"
        @upload="onAvatarChange"
      />
      <text class="profile-name">{{ authStore.displayName }}</text>
      <text class="profile-username">@{{ authStore.username }}</text>
    </view>

    <!-- Info Section -->
    <view class="info-section">
      <view class="info-row" @tap="showEditProfile">
        <uni-icons type="person" size="18" color="#8B7355" class="info-icon"></uni-icons>
        <text class="info-label">编辑资料</text>
        <text class="info-arrow">›</text>
      </view>
      <view class="info-row" @tap="showChangePassword">
        <uni-icons type="locked" size="18" color="#8B7355" class="info-icon"></uni-icons>
        <text class="info-label">修改密码</text>
        <text class="info-arrow">›</text>
      </view>
      <view class="info-row" v-if="authStore.email">
        <uni-icons type="email" size="18" color="#8B7355" class="info-icon"></uni-icons>
        <text class="info-label">邮箱</text>
        <text class="info-value">{{ authStore.email }}</text>
      </view>
    </view>

    <!-- Settings Section -->
    <view class="info-section">
      <text class="section-title">设置</text>
      <view class="info-row">
        <uni-icons type="notification" size="18" color="#8B7355" class="info-icon"></uni-icons>
        <text class="info-label">通知</text>
        <switch :checked="true" color="#B22A2A" />
      </view>
      <view class="info-row">
        <uni-icons type="phone" size="18" color="#8B7355" class="info-icon"></uni-icons>
        <text class="info-label">应用版本</text>
        <text class="info-value">1.0.0</text>
      </view>
    </view>

    <!-- Logout -->
    <view class="logout-section">
      <view class="btn-outline logout-btn" @tap="handleLogout">
        <text>退出登录</text>
      </view>
    </view>

    <!-- Edit Profile Dialog -->
    <view class="picker-overlay" v-if="showEditDialog" @tap="showEditDialog = false">
      <view class="edit-sheet" @tap.stop>
        <text class="sheet-title">编辑资料</text>
        <view class="form-group">
          <text class="input-label">昵称</text>
          <input class="input-field" v-model="editForm.nickname" placeholder="请输入昵称" />
        </view>
        <view class="btn-amber" @tap="handleUpdateProfile">
          <text>保存</text>
        </view>
        <view class="sheet-cancel" @tap="showEditDialog = false">
          <text class="cancel-text">取消</text>
        </view>
      </view>
    </view>

    <!-- Change Password Dialog -->
    <view class="picker-overlay" v-if="showPwdDialog" @tap="showPwdDialog = false">
      <view class="edit-sheet" @tap.stop>
        <text class="sheet-title">修改密码</text>
        <view class="form-group">
          <text class="input-label">当前密码</text>
          <input class="input-field" v-model="pwdForm.oldPassword" type="password" placeholder="请输入当前密码" />
        </view>
        <view class="form-group">
          <text class="input-label">新密码</text>
          <input class="input-field" v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码（至少 6 位）" />
        </view>
        <view class="btn-amber" @tap="handleChangePassword">
          <text>更新密码</text>
        </view>
        <view class="sheet-cancel" @tap="showPwdDialog = false">
          <text class="cancel-text">取消</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useAuthStore } from '@/store/auth'
import AvatarUpload from '@/components/profile/AvatarUpload.vue'

const authStore = useAuthStore()

const showEditDialog = ref(false)
const showPwdDialog = ref(false)

const editForm = reactive({ nickname: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

onShow(() => {
  if (authStore.isLoggedIn) {
    authStore.fetchProfile()
  }
})

function showEditProfile() {
  editForm.nickname = authStore.nickname
  showEditDialog.value = true
}

function showChangePassword() {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  showPwdDialog.value = true
}

function onAvatarChange(tempPath) {
  authStore.updateProfile({ avatarUrl: tempPath })
}

async function handleUpdateProfile() {
  if (!editForm.nickname.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' })
    return
  }
  try {
    await authStore.updateProfile({ nickname: editForm.nickname.trim() })
    showEditDialog.value = false
    uni.showToast({ title: '资料已更新', icon: 'success' })
  } catch (e) {
    // handled
  }
}

async function handleChangePassword() {
  if (!pwdForm.oldPassword) {
    uni.showToast({ title: '请输入当前密码', icon: 'none' })
    return
  }
  if (!pwdForm.newPassword || pwdForm.newPassword.length < 6) {
    uni.showToast({ title: '新密码至少需要 6 个字符', icon: 'none' })
    return
  }
  try {
    await authStore.changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    showPwdDialog.value = false
    uni.showToast({ title: '密码已修改', icon: 'success' })
  } catch (e) {
    // handled
  }
}

function handleLogout() {
  uni.showModal({
    title: '退出登录',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        authStore.logout()
      }
    }
  })
}
</script>

<style scoped>
.profile-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx 32rpx;
  background-color: #FFFFFF;
  box-shadow: 0 2rpx 8rpx rgba(44,24,16,0.04);
  margin-bottom: 16rpx;
}
.profile-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #2C1810;
  margin-top: 20rpx;
}
.profile-username {
  font-size: 26rpx;
  color: #8B7355;
  margin-top: 8rpx;
}
.info-section {
  background-color: #FFFFFF;
  border-radius: 16rpx;
  margin: 16rpx 24rpx;
  padding: 8rpx 0;
  box-shadow: 0 2rpx 8rpx rgba(44,24,16,0.04);
}
.section-title {
  font-size: 24rpx;
  color: #8B7355;
  padding: 8rpx 24rpx;
  display: block;
}
.info-row {
  display: flex;
  align-items: center;
  padding: 24rpx;
  border-bottom: 1rpx solid #F5EDE0;
}
.info-row:last-child { border-bottom: none; }
.info-icon {
  margin-right: 20rpx;
  display: flex;
  align-items: center;
}
.info-label {
  flex: 1;
  font-size: 28rpx;
  color: #2C1810;
}
.info-value {
  font-size: 26rpx;
  color: #8B7355;
  margin-right: 8rpx;
}
.info-arrow {
  font-size: 32rpx;
  color: #C4B5A0;
  font-weight: 300;
}
.logout-section {
  padding: 48rpx 48rpx;
}
.logout-btn {
  width: 100%;
  padding: 24rpx 0;
  text-align: center;
  font-size: 30rpx;
  font-weight: 600;
}
.picker-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0,0,0,0.4);
  z-index: 998;
  display: flex;
  align-items: flex-end;
}
.edit-sheet {
  width: 100%;
  background-color: #FFFFFF;
  border-radius: 24rpx 24rpx 0 0;
  padding: 16rpx 24rpx 48rpx;
}
.sheet-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #2C1810;
  text-align: center;
  display: block;
  padding: 16rpx 0 24rpx;
}
.form-group {
  margin-bottom: 24rpx;
}
.sheet-cancel {
  text-align: center;
  padding: 24rpx;
  margin-top: 16rpx;
  border-top: 1rpx solid #F5EDE0;
}
.cancel-text { font-size: 30rpx; color: #8B7355; }
</style>
