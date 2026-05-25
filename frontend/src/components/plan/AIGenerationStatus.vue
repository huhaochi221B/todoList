<template>
  <view class="ai-status">
    <!-- Generating -->
    <view v-if="status === 'GENERATING'" class="status-generating">
      <view class="animate-spin">
        <uni-icons type="spinner-cycle" size="40" color="#F6C12C"></uni-icons>
      </view>
      <text class="status-title">正在生成学习计划...</text>
      <text class="text-muted">可能需要 1-2 分钟</text>
      <text class="elapsed-text">已用时: {{ elapsed }}s</text>
    </view>

    <!-- Completed -->
    <view v-else-if="status === 'COMPLETED'" class="status-complete">
      <view class="check-icon">
        <uni-icons type="checkmarkempty" size="28" color="#52C41A"></uni-icons>
      </view>
      <text class="status-title">计划已生成！</text>
      <text class="text-muted" v-if="totalTasks">已创建 {{ totalTasks }} 个任务</text>
      <view class="btn-primary view-btn" @tap="$emit('view-plan')">
        <text>查看计划</text>
      </view>
    </view>

    <!-- Failed -->
    <view v-else-if="status === 'FAILED'" class="status-failed">
      <view class="fail-icon">
        <uni-icons type="closeempty" size="28" color="#B22A2A"></uni-icons>
      </view>
      <text class="status-title">生成失败</text>
      <text class="text-muted">AI 服务异常，请重试</text>
      <view class="action-buttons">
        <view class="btn-outline" @tap="$emit('retry')">
          <text>重试</text>
        </view>
        <view class="btn-amber" @tap="$emit('go-back')">
          <text>返回</text>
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
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background-color: #52C41A20;
}
.fail-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  width: 96rpx;
  height: 96rpx;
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
