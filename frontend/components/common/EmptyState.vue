<template>
  <view class="empty-state">
    <text class="empty-icon">{{ icon }}</text>
    <text class="empty-title">{{ title }}</text>
    <text class="empty-desc" v-if="description">{{ description }}</text>
    <view class="empty-action" v-if="actionText" @tap="$emit('action')">
      <text class="action-text">{{ actionText }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  icon: { type: String, default: '📋' },
  title: { type: String, default: 'No data yet' },
  description: { type: String, default: '' },
  actionText: { type: String, default: '' }
})
defineEmits(['action'])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 48rpx;
}
.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}
.empty-title {
  font-size: 32rpx;
  color: #2C1810;
  font-weight: 600;
  margin-bottom: 8rpx;
}
.empty-desc {
  font-size: 26rpx;
  color: #8B7355;
  text-align: center;
}
.empty-action {
  margin-top: 32rpx;
  padding: 16rpx 48rpx;
  background-color: #B22A2A;
  border-radius: 12rpx;
}
.action-text {
  color: #FFFFFF;
  font-size: 30rpx;
}
</style>
