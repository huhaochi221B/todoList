<template>
  <view class="error-block">
    <view class="error-icon">
      <uni-icons type="closeempty" size="20" color="#FFFFFF"></uni-icons>
    </view>
    <text class="error-message">{{ message }}</text>
    <view class="retry-btn" @tap="$emit('retry')">
      <text class="retry-text">重试</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  message: { type: String, default: '出了点问题' }
})
defineEmits(['retry'])
</script>

<style scoped>
.error-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
}
.error-icon {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #B22A2A;
  border-radius: 50%;
  margin-bottom: 16rpx;
}
.error-message {
  font-size: 28rpx;
  color: #8B7355;
  text-align: center;
  margin-bottom: 24rpx;
}
.retry-btn {
  padding: 12rpx 40rpx;
  border: 2rpx solid #B22A2A;
  border-radius: 12rpx;
}
.retry-text {
  color: #B22A2A;
  font-size: 28rpx;
}
</style>
