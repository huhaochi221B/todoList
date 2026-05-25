<template>
  <view class="dialog-overlay" v-if="visible" @tap="$emit('cancel')">
    <view class="dialog-box" @tap.stop>
      <text class="dialog-title">{{ title }}</text>
      <text class="dialog-message">{{ message }}</text>
      <view class="dialog-actions">
        <view class="btn-cancel" @tap="$emit('cancel')">
          <text class="btn-cancel-text">{{ cancelText }}</text>
        </view>
        <view class="btn-confirm" @tap="$emit('confirm')">
          <text class="btn-confirm-text">{{ confirmText }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: 'Confirm' },
  message: { type: String, default: 'Are you sure?' },
  confirmText: { type: String, default: 'Yes' },
  cancelText: { type: String, default: 'Cancel' }
})
defineEmits(['confirm', 'cancel'])
</script>

<style scoped>
.dialog-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.dialog-box {
  width: 560rpx;
  background-color: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx;
}
.dialog-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #2C1810;
  display: block;
  margin-bottom: 16rpx;
}
.dialog-message {
  font-size: 28rpx;
  color: #8B7355;
  display: block;
  margin-bottom: 32rpx;
}
.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 24rpx;
}
.btn-cancel {
  padding: 16rpx 32rpx;
  border-radius: 12rpx;
  background-color: #F5EDE0;
}
.btn-cancel-text { color: #8B7355; font-size: 28rpx; }
.btn-confirm {
  padding: 16rpx 32rpx;
  border-radius: 12rpx;
  background-color: #B22A2A;
}
.btn-confirm-text { color: #FFFFFF; font-size: 28rpx; }
</style>
