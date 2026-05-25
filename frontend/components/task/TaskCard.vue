<template>
  <view class="task-card card" @tap="$emit('click', task)">
    <view class="task-left" @tap.stop="$emit('toggle', task)">
      <view class="status-checkbox" :class="{ checked: isCompleted }">
        <text v-if="isCompleted" class="check-icon">✓</text>
      </view>
    </view>
    <view class="task-body">
      <text class="task-title" :class="{ completed: isCompleted }">{{ task.title }}</text>
      <view class="task-meta">
        <text class="text-muted" v-if="task.planTitle">{{ task.planTitle }} · </text>
        <text class="text-muted" v-if="task.dueDate">{{ formatDueDate(task.dueDate) }}</text>
      </view>
      <view class="task-tags" v-if="task.tags && task.tags.length">
        <text class="tag-chip" v-for="tag in task.tags" :key="tag">{{ tag }}</text>
      </view>
    </view>
    <view class="task-right">
      <TaskPriorityBadge :priority="task.priority" />
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import TaskPriorityBadge from './TaskPriorityBadge.vue'
import { formatRelative } from '@/utils/date'

const props = defineProps({
  task: { type: Object, required: true }
})

defineEmits(['click', 'toggle'])

const isCompleted = computed(() => props.task.status === 'COMPLETED')

function formatDueDate(date) {
  if (!date) return ''
  return formatRelative(date)
}
</script>

<style scoped>
.task-card {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 20rpx 24rpx;
  margin: 8rpx 24rpx;
}
.task-left {
  padding-top: 4rpx;
}
.status-checkbox {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  border: 4rpx solid #E8D5B7;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}
.status-checkbox.checked {
  background-color: #52C41A;
  border-color: #52C41A;
}
.check-icon {
  color: #FFFFFF;
  font-size: 24rpx;
  font-weight: bold;
}
.task-body {
  flex: 1;
  min-width: 0;
}
.task-title {
  font-size: 30rpx;
  color: #2C1810;
  font-weight: 500;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.task-title.completed {
  color: #8B7355;
  text-decoration: line-through;
}
.task-meta {
  margin-top: 6rpx;
  font-size: 24rpx;
}
.task-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-top: 8rpx;
}
.tag-chip {
  font-size: 20rpx;
  background-color: #F5EDE0;
  color: #8B7355;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
}
.task-right {
  flex-shrink: 0;
  padding-top: 6rpx;
}
</style>
