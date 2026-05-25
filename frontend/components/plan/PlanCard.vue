<template>
  <view class="plan-card card" @tap="$emit('click', plan)">
    <view class="plan-header">
      <text class="plan-title">{{ plan.title }}</text>
      <view class="plan-status" :style="{ backgroundColor: statusColor + '20', color: statusColor }">
        <text class="plan-status-text">{{ statusLabel }}</text>
      </view>
    </view>

    <PlanProgressBar :completed="plan.completedTasks || 0" :total="plan.totalTasks || 1" />

    <view class="plan-footer">
      <text class="text-muted">{{ (plan.completedTasks || 0) }} / {{ plan.totalTasks || 0 }} tasks</text>
      <text class="text-muted" v-if="plan.durationDays">{{ plan.durationDays }} days</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import PlanProgressBar from './PlanProgressBar.vue'
import { PLAN_STATUS } from '@/utils/constants'

const props = defineProps({
  plan: { type: Object, required: true }
})
defineEmits(['click'])

const statusConfig = computed(() => PLAN_STATUS[props.plan.status] || PLAN_STATUS.DRAFT)
const statusColor = computed(() => statusConfig.value.color)
const statusLabel = computed(() => statusConfig.value.label)
</script>

<style scoped>
.plan-card {
  padding: 24rpx;
  margin: 8rpx 24rpx;
}
.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}
.plan-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #2C1810;
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-right: 16rpx;
}
.plan-status {
  padding: 4rpx 14rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}
.plan-status-text {
  font-size: 22rpx;
  font-weight: 600;
}
.plan-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 12rpx;
}
</style>
