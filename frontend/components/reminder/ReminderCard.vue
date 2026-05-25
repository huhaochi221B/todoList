<template>
  <view class="reminder-card card" @tap="$emit('click', reminder)">
    <view class="reminder-header flex-between">
      <text class="reminder-task-title">{{ reminder.taskTitle || 'No Task' }}</text>
      <view class="reminder-status" :style="{ backgroundColor: statusColor + '20', color: statusColor }">
        <text class="reminder-status-text">{{ statusLabel }}</text>
      </view>
    </view>

    <view class="reminder-body">
      <text class="reminder-message" v-if="reminder.message">{{ reminder.message }}</text>
      <text class="reminder-time">Remind at: {{ formatDate(reminder.remindAt) }}</text>
    </view>

    <view class="reminder-footer flex-between" v-if="reminder.status === 'PENDING'">
      <view class="reminder-action" @tap.stop="$emit('cancel', reminder)">
        <text class="action-text cancel">Cancel</text>
      </view>
      <view class="reminder-action" @tap.stop="$emit('delete', reminder)">
        <text class="action-text delete">Delete</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { REMINDER_STATUS } from '@/utils/constants'
import { formatDate } from '@/utils/date'

const props = defineProps({
  reminder: { type: Object, required: true }
})
defineEmits(['click', 'cancel', 'delete'])

const statusConfig = computed(() => REMINDER_STATUS[props.reminder.status] || REMINDER_STATUS.PENDING)
const statusColor = computed(() => statusConfig.value.color)
const statusLabel = computed(() => statusConfig.value.label)
</script>

<style scoped>
.reminder-card {
  padding: 24rpx;
  margin: 8rpx 24rpx;
}
.reminder-header {
  margin-bottom: 12rpx;
}
.reminder-task-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #2C1810;
  flex: 1;
}
.reminder-status {
  padding: 4rpx 14rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}
.reminder-status-text {
  font-size: 22rpx;
  font-weight: 600;
}
.reminder-body {
  margin-bottom: 16rpx;
}
.reminder-message {
  font-size: 26rpx;
  color: #8B7355;
  display: block;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.reminder-time {
  font-size: 24rpx;
  color: #C4B5A0;
}
.reminder-footer {
  padding-top: 16rpx;
  border-top: 1rpx solid #F5EDE0;
}
.reminder-action {
  padding: 8rpx 24rpx;
}
.action-text { font-size: 26rpx; font-weight: 500; }
.action-text.cancel { color: #F6C12C; }
.action-text.delete { color: #B22A2A; }
</style>
