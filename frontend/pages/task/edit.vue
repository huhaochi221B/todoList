<template>
  <view class="page-container">
    <LoadingSpinner v-if="loading" text="Loading..." />

    <view v-else class="edit-content">
      <TaskForm ref="formRef" :modelValue="taskData" />
      <view class="btn-primary save-btn" @tap="handleUpdate" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">Save Changes</text>
        <text v-else>Saving...</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { taskAPI } from '@/api/task'
import { useTaskStore } from '@/store/task'
import TaskForm from '@/components/task/TaskForm.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'

const taskStore = useTaskStore()
const formRef = ref(null)
const loading = ref(true)
const submitting = ref(false)
let taskId = null

const taskData = reactive({
  title: '',
  description: '',
  priority: 'MEDIUM',
  dueDate: '',
  estimatedMin: null,
  tags: []
})

onLoad(async (options) => {
  taskId = Number(options.id)
  try {
    const task = await taskAPI.getById(taskId)
    Object.assign(taskData, {
      title: task.title || '',
      description: task.description || '',
      priority: task.priority || 'MEDIUM',
      dueDate: task.dueDate || '',
      estimatedMin: task.estimatedMin || null,
      tags: task.tags || []
    })
  } catch (e) {
    uni.showToast({ title: 'Failed to load task', icon: 'none' })
  } finally {
    loading.value = false
  }
})

async function handleUpdate() {
  const formData = formRef.value?.getFormData()
  if (!formData || !formData.title.trim()) {
    uni.showToast({ title: 'Title is required', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    await taskStore.updateTask(taskId, formData)
    uni.navigateBack()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.edit-content {
  padding: 24rpx 32rpx;
}
.save-btn {
  width: 100%;
  padding: 28rpx 0;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  margin-top: 48rpx;
}
.btn-disabled { opacity: 0.6; }
</style>
