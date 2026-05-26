<template>
  <view class="task-form">
    <!-- Title -->
    <view class="form-group">
      <text class="input-label">标题 *</text>
      <input
        class="input-field"
        v-model="form.title"
        placeholder="请输入任务标题..."
        placeholder-style="color: #C4B5A0"
        maxlength="200"
      />
    </view>

    <!-- 描述 -->
    <view class="form-group">
      <text class="input-label">描述</text>
      <textarea
        class="input-field textarea-field"
        v-model="form.description"
        placeholder="添加详情..."
        placeholder-style="color: #C4B5A0"
      />
    </view>

    <!-- 优先级 -->
    <view class="form-group">
      <text class="input-label">优先级</text>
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

    <!-- 截止日期 -->
    <view class="form-group">
      <text class="input-label">截止日期</text>
      <picker mode="date" :value="form.dueDate" @change="onDateChange">
        <view class="input-field date-picker">
          <text :class="{ 'text-muted': !form.dueDate }">
            {{ form.dueDate || '选择日期' }}
          </text>
          <uni-icons type="calendar" size="16" color="#8B7355"></uni-icons>
        </view>
      </picker>
    </view>

    <!-- Estimated Time -->
    <view class="form-group">
      <text class="input-label">预计时间（分钟）</text>
      <input
        class="input-field"
        v-model.number="form.estimatedMin"
        type="number"
        placeholder="e.g., 45"
        placeholder-style="color: #C4B5A0"
      />
    </view>

    <!-- 标签 -->
    <view class="form-group">
      <text class="input-label">标签</text>
      <view class="tags-wrap">
        <view class="tag-chip" v-for="(tag, i) in form.tags" :key="i">
          <text class="tag-text">{{ tag }}</text>
          <uni-icons type="closeempty" size="12" color="#B22A2A" @tap="removeTag(i)"></uni-icons>
        </view>
        <input
          class="tag-input"
          v-model="tagInput"
          @confirm="addTag"
          placeholder="添加标签..."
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
  { label: '低', value: 'LOW', color: '#A0C4A8' },
  { label: '中', value: 'MEDIUM', color: '#F6C12C' },
  { label: '高', value: 'HIGH', color: '#E0793C' },
  { label: '紧急', value: 'URGENT', color: '#B22A2A' }
]

const form = reactive({
  title: props.modelValue.title || '',
  description: props.modelValue.description || '',
  priority: props.modelValue.priority || 'MEDIUM',
  dueDate: props.modelValue.dueDate || '',
  estimatedMin: props.modelValue.estimatedMin || null,
  tags: props.modelValue.tags || []
})

function onDateChange(e) {
  form.dueDate = e.detail.value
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
.tag-input { flex: 1; min-width: 120rpx; font-size: 26rpx; color: #2C1810; }
</style>
