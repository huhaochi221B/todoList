<template>
  <view class="loading-spinner">
    <view class="spinner"></view>
    <text class="loading-text" v-if="text">{{ text }}</text>
  </view>
</template>

<script setup>
defineProps({
  text: { type: String, default: 'Loading...' }
})
</script>

<style scoped>
.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
}
.spinner {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #E8D5B7;
  border-top-color: #B22A2A;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.loading-text {
  margin-top: 16rpx;
  color: #8B7355;
  font-size: 26rpx;
}
</style>
