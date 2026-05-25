<template>
  <view class="empty-state">
    <view class="empty-icon" v-if="iconType">
      <uni-icons :type="iconType" size="40" color="#C4B5A0"></uni-icons>
    </view>
    <text class="empty-title">{{ title }}</text>
    <text class="empty-desc" v-if="description">{{ description }}</text>
    <view class="empty-action" v-if="actionText" @tap="$emit('action')">
      <text class="action-text">{{ actionText }}</text>
    </view>
  </view>
</template>

<script setup>
defineProps({
  iconType: { type: String, default: 'list' },
  title: { type: String, default: '暂无数据' },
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
  margin-bottom: 24rpx;
  display: flex;
  justify-content: center;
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
