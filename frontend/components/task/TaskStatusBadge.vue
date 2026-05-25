<template>
  <view class="status-badge" :style="{ backgroundColor: bgColor }">
    <text class="status-text" :style="{ color: textColor }">{{ label }}</text>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { TASK_STATUS } from '@/utils/constants'

const props = defineProps({
  status: { type: String, default: 'PENDING' }
})

const config = computed(() => TASK_STATUS[props.status] || TASK_STATUS.PENDING)
const bgColor = computed(() => config.value.color + '20')
const textColor = computed(() => config.value.color)
const label = computed(() => config.value.label)
</script>

<style scoped>
.status-badge {
  display: inline-flex;
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
}
.status-text {
  font-size: 22rpx;
  font-weight: 600;
}
</style>
