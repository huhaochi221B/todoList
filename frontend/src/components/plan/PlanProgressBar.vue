<template>
  <view class="progress-bar">
    <view class="progress-fill" :style="{ width: percent + '%', backgroundColor: color }"></view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  completed: { type: Number, default: 0 },
  total: { type: Number, default: 0 }
})

const percent = computed(() => {
  if (props.total <= 0) return 0
  return Math.min(100, Math.round((props.completed / props.total) * 100))
})

const color = computed(() => {
  if (percent.value >= 80) return '#52C41A'
  if (percent.value >= 40) return '#F6C12C'
  return '#E8D5B7'
})
</script>

<style scoped>
.progress-bar {
  height: 8rpx;
  background-color: #F5EDE0;
  border-radius: 4rpx;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  border-radius: 4rpx;
  transition: width 0.5s ease;
}
</style>
