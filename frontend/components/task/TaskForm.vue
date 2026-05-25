<template>
  <view class="task-form">
    <!-- Title -->
    <view class="form-group">
      <text class="input-label">Title *</text>
      <input
        class="input-field"
        v-model="form.title"
        placeholder="Enter task title..."
        placeholder-style="color: #C4B5A0"
        maxlength="200"
      />
    </view>

    <!-- Description -->
    <view class="form-group">
      <text class="input-label">Description</text>
      <textarea
        class="input-field textarea-field"
        v-model="form.description"
        placeholder="Add details..."
        placeholder-style="color: #C4B5A0"
      />
    </view>

    <!-- Priority -->
    <view class="form-group">
      <text class="input-label">Priority</text>
      <view class="priority-options">
        <view
          v-for="p in priorityOptions"
          :key="p.value"
          class="priority-option"
          :class="{ selected: form.priority === p.value }"
          @tap="form.priority = p.value"
        >
          <view class="option-dot" :style="{ backgroundColor: p.color }"></view>
          <text class="option-label">{{ p.label }}</text>
        </view>
      </view>
    </view>

    <!-- Due Date -->
    <view class="form-group">
      <text class="input-label">Due Date</text>
      <view class="input-field date-picker" @tap="showDatePicker">
        <text :class="{ 'text-muted': !form.dueDate }">
          {{ form.dueDate || 'Select a date' }}
        </text>
        <text class="date-icon">📅</text>
      </view>
    </view>

    <!-- Estimated Time -->
    <view class="form-group">
      <text class="input-label">Estimated Time (minutes)</text>
      <input
        class="input-field"
        v-model.number="form.estimatedMin"
        type="number"
        placeholder="e.g., 45"
        placeholder-style="color: #C4B5A0"
      />
    </view>

    <!-- Tags -->
    <view class="form-group">
      <text class="input-label">Tags</text>
      <view class="tags-wrap">
        <view class="tag-chip" v-for="(tag, i) in form.tags" :key="i">
          <text class="tag-text">{{ tag }}</text>
          <text class="tag-remove" @tap="removeTag(i)">✕</text>
        </view>
        <input
          class="tag-input"
          v-model="tagInput"
          @confirm="addTag"
          placeholder="Add tag..."
          placeholder-style="color: #C4B5A0"
        />
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) }
})
const emit = defineEmits(['update:modelValue'])

const tagInput = ref('')

const priorityOptions = [
  { label: 'Low', value: 'LOW', color: '#A0C4A8' },
  { label: 'Medium', value: 'MEDIUM', color: '#F6C12C' },
  { label: 'High', value: 'HIGH', color: '#E0793C' },
  { label: 'Urgent', value: 'URGENT', color: '#B22A2A' }
]

const form = reactive({
  title: props.modelValue.title || '',
  description: props.modelValue.description || '',
  priority: props.modelValue.priority || 'MEDIUM',
  dueDate: props.modelValue.dueDate || '',
  estimatedMin: props.modelValue.estimatedMin || null,
  tags: props.modelValue.tags || []
})

function showDatePicker() {
  uni.showToast({ title: 'Date picker coming soon', icon: 'none' })
}

function addTag() {
  const tag = tagInput.value.trim()
  if (tag && !form.tags.includes(tag)) {
    form.tags.push(tag)
  }
  tagInput.value = ''
}

function removeTag(index) {
  form.tags.splice(index, 1)
}

function getFormData() {
  return { ...form }
}

defineExpose({ getFormData })
</script>

<style scoped>
.task-form { padding: 8rpx 0; }
.form-group { margin-bottom: 32rpx; }
.textarea-field {
  min-height: 160rpx;
  padding-top: 20rpx;
}
.priority-options {
  display: flex;
  gap: 12rpx;
}
.priority-option {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  border-radius: 12rpx;
  border: 2rpx solid #E8D5B7;
  background-color: #FFFBF5;
  transition: all 0.2s;
}
.priority-option.selected {
  border-color: #B22A2A;
  background-color: #F5EDE0;
}
.option-dot { width: 12rpx; height: 12rpx; border-radius: 50%; }
.option-label { font-size: 24rpx; color: #2C1810; font-weight: 500; }
.date-picker {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.tags-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  align-items: center;
  padding: 16rpx;
  background-color: #FFFBF5;
  border: 2rpx solid #E8D5B7;
  border-radius: 12rpx;
  min-height: 80rpx;
}
.tag-chip {
  display: flex;
  align-items: center;
  gap: 6rpx;
  background-color: #F5EDE0;
  padding: 6rpx 14rpx;
  border-radius: 8rpx;
}
.tag-text { font-size: 24rpx; color: #8B7355; }
.tag-remove { font-size: 20rpx; color: #B22A2A; font-weight: bold; }
.tag-input { flex: 1; min-width: 120rpx; font-size: 26rpx; color: #2C1810; }
</style>
