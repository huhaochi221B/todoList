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
        <text class="info-icon">👤</text>
        <text class="info-label">Edit Profile</text>
        <text class="info-arrow">›</text>
      </view>
      <view class="info-row" @tap="showChangePassword">
        <text class="info-icon">🔒</text>
        <text class="info-label">Change Password</text>
        <text class="info-arrow">›</text>
      </view>
      <view class="info-row" v-if="authStore.email">
        <text class="info-icon">📧</text>
        <text class="info-label">Email</text>
        <text class="info-value">{{ authStore.email }}</text>
      </view>
    </view>

    <!-- Settings Section -->
    <view class="info-section">
      <text class="section-title">Settings</text>
      <view class="info-row">
        <text class="info-icon">🔔</text>
        <text class="info-label">Notifications</text>
        <switch :checked="true" color="#B22A2A" />
      </view>
      <view class="info-row">
        <text class="info-icon">📱</text>
        <text class="info-label">App Version</text>
        <text class="info-value">1.0.0</text>
      </view>
    </view>

    <!-- Logout -->
    <view class="logout-section">
      <view class="btn-outline logout-btn" @tap="handleLogout">
        <text>Logout</text>
      </view>
    </view>

    <!-- Edit Profile Dialog -->
    <view class="picker-overlay" v-if="showEditDialog" @tap="showEditDialog = false">
      <view class="edit-sheet" @tap.stop>
        <text class="sheet-title">Edit Profile</text>
        <view class="form-group">
          <text class="input-label">Nickname</text>
          <input class="input-field" v-model="editForm.nickname" placeholder="Enter nickname" />
        </view>
        <view class="btn-amber" @tap="handleUpdateProfile">
          <text>Save</text>
        </view>
        <view class="sheet-cancel" @tap="showEditDialog = false">
          <text class="cancel-text">Cancel</text>
        </view>
      </view>
    </view>

    <!-- Change Password Dialog -->
    <view class="picker-overlay" v-if="showPwdDialog" @tap="showPwdDialog = false">
      <view class="edit-sheet" @tap.stop>
        <text class="sheet-title">Change Password</text>
        <view class="form-group">
          <text class="input-label">Current Password</text>
          <input class="input-field" v-model="pwdForm.oldPassword" type="password" placeholder="Enter current password" />
        </view>
        <view class="form-group">
          <text class="input-label">New Password</text>
          <input class="input-field" v-model="pwdForm.newPassword" type="password" placeholder="Enter new password (min 6 chars)" />
        </view>
        <view class="btn-amber" @tap="handleChangePassword">
          <text>Update Password</text>
        </view>
        <view class="sheet-cancel" @tap="showPwdDialog = false">
          <text class="cancel-text">Cancel</text>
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
  // In a real app, upload the file to server, get URL back
  // For now, just show the selection was received
  authStore.updateProfile({ avatarUrl: tempPath })
}

async function handleUpdateProfile() {
  if (!editForm.nickname.trim()) {
    uni.showToast({ title: 'Nickname is required', icon: 'none' })
    return
  }
  try {
    await authStore.updateProfile({ nickname: editForm.nickname.trim() })
    showEditDialog.value = false
    uni.showToast({ title: 'Profile updated', icon: 'success' })
  } catch (e) {
    // handled
  }
}

async function handleChangePassword() {
  if (!pwdForm.oldPassword) {
    uni.showToast({ title: 'Enter current password', icon: 'none' })
    return
  }
  if (!pwdForm.newPassword || pwdForm.newPassword.length < 6) {
    uni.showToast({ title: 'New password must be at least 6 characters', icon: 'none' })
    return
  }
  try {
    await authStore.changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    showPwdDialog.value = false
    uni.showToast({ title: 'Password changed', icon: 'success' })
  } catch (e) {
    // handled
  }
}

function handleLogout() {
  uni.showModal({
    title: 'Logout',
    content: 'Are you sure you want to logout?',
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
  font-size: 36rpx;
  margin-right: 20rpx;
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
