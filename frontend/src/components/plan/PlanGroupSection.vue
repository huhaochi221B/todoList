<template>
  <view class="group-section" v-if="group.tasks && group.tasks.length">
    <view class="group-header">
      <text class="group-name">{{ group.name }}</text>
      <text class="group-count">{{ completedCount }} / {{ group.tasks.length }}</text>
    </view>
    <text class="group-desc" v-if="group.description">{{ group.description }}</text>
    <TaskCard
      v-for="task in group.tasks"
      :key="task.id"
      :task="task"
      @click="$emit('click-task', task)"
      @toggle="$emit('toggle-task', task)"
    />
  </view>
</template>

<script setup>
import { computed } from 'vue'
import TaskCard from '@/components/task/TaskCard.vue'

const props = defineProps({
  group: { type: Object, required: true }
})
defineEmits(['click-task', 'toggle-task'])

const completedCount = computed(() =>
  props.group.tasks.filter(t => t.status === 'COMPLETED').length
)
</script>

<style scoped>
.group-section {
  margin-top: 32rpx;
}
.group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24rpx 8rpx;
}
.group-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #2C1810;
}
.group-count {
  font-size: 24rpx;
  color: #8B7355;
}
.group-desc {
  font-size: 24rpx;
  color: #8B7355;
  padding: 0 24rpx 12rpx;
  display: block;
}
</style>
