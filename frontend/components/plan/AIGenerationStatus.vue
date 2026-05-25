<template>
  <view class="ai-status">
    <!-- Generating -->
    <view v-if="status === 'GENERATING'" class="status-generating">
      <view class="animate-spin">
        <text class="spin-icon">◌</text>
      </view>
      <text class="status-title">Generating your study plan...</text>
      <text class="text-muted">This may take 1-2 minutes</text>
      <text class="elapsed-text">Elapsed: {{ elapsed }}s</text>
    </view>

    <!-- Completed -->
    <view v-else-if="status === 'COMPLETED'" class="status-complete">
      <text class="check-icon">✓</text>
      <text class="status-title">Plan Generated!</text>
      <text class="text-muted" v-if="totalTasks">{{ totalTasks }} tasks created</text>
      <view class="btn-primary view-btn" @tap="$emit('view-plan')">
        <text>View Plan</text>
      </view>
    </view>

    <!-- Failed -->
    <view v-else-if="status === 'FAILED'" class="status-failed">
      <text class="fail-icon">✗</text>
      <text class="status-title">Generation Failed</text>
      <text class="text-muted">AI service error. Please try again.</text>
      <view class="action-buttons">
        <view class="btn-outline" @tap="$emit('retry')">
          <text>Retry</text>
        </view>
        <view class="btn-amber" @tap="$emit('go-back')">
          <text>Go Back</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch, onUnmounted } from 'vue'

const props = defineProps({
  status: { type: String, default: 'GENERATING' },
  totalTasks: { type: Number, default: 0 }
})
defineEmits(['view-plan', 'retry', 'go-back'])

const elapsed = ref(0)
let timer = null

watch(() => props.status, (val) => {
  if (val === 'GENERATING') {
    elapsed.value = 0
    timer = setInterval(() => { elapsed.value++ }, 1000)
  } else {
    clearTimer()
  }
}, { immediate: true })

onUnmounted(() => clearTimer())

function clearTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}
</script>

<style scoped>
.ai-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 48rpx;
  text-align: center;
}
.animate-spin {
  margin-bottom: 32rpx;
}
.spin-icon {
  font-size: 80rpx;
  color: #F6C12C;
  animation: spin 2s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.status-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #2C1810;
  display: block;
  margin-bottom: 12rpx;
}
.elapsed-text {
  font-size: 24rpx;
  color: #C4B5A0;
  margin-top: 20rpx;
}
.check-icon {
  font-size: 72rpx;
  color: #52C41A;
  margin-bottom: 24rpx;
  width: 96rpx;
  height: 96rpx;
  line-height: 96rpx;
  border-radius: 50%;
  background-color: #52C41A20;
}
.fail-icon {
  font-size: 72rpx;
  color: #B22A2A;
  margin-bottom: 24rpx;
  width: 96rpx;
  height: 96rpx;
  line-height: 96rpx;
  border-radius: 50%;
  background-color: #B22A2A20;
}
.view-btn {
  margin-top: 40rpx;
  padding: 20rpx 64rpx;
}
.action-buttons {
  display: flex;
  gap: 24rpx;
  margin-top: 40rpx;
}
.action-buttons > view {
  padding: 16rpx 40rpx;
}
</style>
