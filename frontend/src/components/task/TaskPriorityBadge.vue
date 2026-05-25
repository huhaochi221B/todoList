<template>
  <view class="priority-badge">
    <view class="priority-dot" :style="{ backgroundColor: config.color }"></view>
    <text class="priority-text" :style="{ color: config.color }">{{ config.label }}</text>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { PRIORITY } from '@/utils/constants'

const props = defineProps({
  priority: { type: String, default: 'MEDIUM' }
})

const config = computed(() => PRIORITY[props.priority] || PRIORITY.MEDIUM)
</script>

<style scoped>
.priority-badge {
  display: flex;
  align-items: center;
  gap: 8rpx;
}
.priority-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
}
.priority-text {
  font-size: 22rpx;
  font-weight: 500;
}
</style>
