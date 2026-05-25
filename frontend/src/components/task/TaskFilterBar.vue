<template>
  <view class="filter-bar">
    <scroll-view scroll-x class="status-scroll" :show-scrollbar="false">
      <view class="status-tabs">
        <view
          v-for="item in statusOptions"
          :key="item.value"
          class="status-tab"
          :class="{ active: modelValue.status === item.value }"
          @tap="selectStatus(item.value)"
        >
          <text class="tab-text">{{ item.label }}</text>
        </view>
      </view>
    </scroll-view>
    <view class="filter-actions">
      <view class="priority-picker" @tap="showPriorityPicker = true">
        <text class="filter-label">{{ priorityLabel }}</text>
        <text class="filter-arrow">▼</text>
      </view>
    </view>

    <!-- Priority Picker Action Sheet -->
    <view class="picker-overlay" v-if="showPriorityPicker" @tap="showPriorityPicker = false">
      <view class="picker-content" @tap.stop>
        <view class="picker-header">
          <text class="picker-title">筛选优先级</text>
          <uni-icons type="closeempty" size="18" color="#8B7355" @tap="showPriorityPicker = false"></uni-icons>
        </view>
        <view
          v-for="item in priorityOptions"
          :key="item.value"
          class="picker-item"
          :class="{ active: modelValue.priority === item.value }"
          @tap="selectPriority(item.value)"
        >
          <view class="picker-dot" :style="{ backgroundColor: item.color }"></view>
          <text class="picker-item-text">{{ item.label }}</text>
          <uni-icons v-if="modelValue.priority === item.value" type="checkmarkempty" size="16" color="#B22A2A"></uni-icons>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { PRIORITY } from '@/utils/constants'

const props = defineProps({
  modelValue: { type: Object, default: () => ({ status: '', priority: '' }) }
})
const emit = defineEmits(['update:modelValue', 'change'])

const showPriorityPicker = ref(false)

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待完成', value: 'PENDING' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const priorityOptions = [
  { label: '全部优先级', value: '', color: '#8B7355' },
  { label: '紧急', value: 'URGENT', color: '#B22A2A' },
  { label: '高', value: 'HIGH', color: '#E0793C' },
  { label: '中', value: 'MEDIUM', color: '#F6C12C' },
  { label: '低', value: 'LOW', color: '#A0C4A8' }
]

const priorityLabel = computed(() => {
  if (!props.modelValue.priority) return '优先级'
  const found = priorityOptions.find(p => p.value === props.modelValue.priority)
  return found ? found.label : '优先级'
})

function selectStatus(value) {
  const newVal = { ...props.modelValue, status: value }
  emit('update:modelValue', newVal)
  emit('change')
}

function selectPriority(value) {
  showPriorityPicker.value = false
  const newVal = { ...props.modelValue, priority: value }
  emit('update:modelValue', newVal)
  emit('change')
}
</script>

<style scoped>
.filter-bar {
  background-color: #FFFFFF;
  padding: 16rpx 24rpx;
  border-bottom: 1rpx solid #F5EDE0;
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.status-scroll {
  flex: 1;
  white-space: nowrap;
}
.status-tabs {
  display: flex;
  gap: 8rpx;
}
.status-tab {
  display: inline-flex;
  padding: 10rpx 20rpx;
  background-color: #FFFBF5;
  border-radius: 20rpx;
  border: 2rpx solid transparent;
  transition: all 0.2s;
}
.status-tab.active {
  background-color: #B22A2A;
  border-color: #B22A2A;
}
.status-tab.active .tab-text {
  color: #FFFFFF;
}
.tab-text {
  font-size: 24rpx;
  color: #8B7355;
  font-weight: 500;
}
.filter-actions {
  flex-shrink: 0;
}
.filter-label {
  font-size: 24rpx;
  color: #B22A2A;
  font-weight: 500;
}
.filter-arrow {
  font-size: 16rpx;
  color: #B22A2A;
  margin-left: 4rpx;
}
.picker-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0,0,0,0.4);
  z-index: 998;
  display: flex;
  align-items: flex-end;
}
.picker-content {
  width: 100%;
  background-color: #FFFFFF;
  border-radius: 24rpx 24rpx 0 0;
  padding: 24rpx 0 48rpx;
}
.picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32rpx 16rpx;
  border-bottom: 1rpx solid #F5EDE0;
}
.picker-title { font-size: 32rpx; font-weight: 600; color: #2C1810; }
.picker-item {
  display: flex;
  align-items: center;
  padding: 24rpx 32rpx;
  gap: 16rpx;
}
.picker-item.active { background-color: #FFFBF5; }
.picker-dot { width: 16rpx; height: 16rpx; border-radius: 50%; }
.picker-item-text { font-size: 30rpx; color: #2C1810; flex: 1; }
</style>
