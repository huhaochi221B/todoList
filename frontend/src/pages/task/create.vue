<template>
  <view class="page-container">
    <view class="create-content">
      <TaskForm ref="formRef" />
      <view class="btn-primary save-btn" @tap="handleCreate" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">创建任务</text>
        <text v-else>创建中...</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useTaskStore } from '@/store/task'
import { useReminderStore } from '@/store/reminder'
import TaskForm from '@/components/task/TaskForm.vue'

const taskStore = useTaskStore()
const reminderStore = useReminderStore()
const formRef = ref(null)
const submitting = ref(false)

async function handleCreate() {
  const formData = formRef.value?.getFormData()
  if (!formData || !formData.title.trim()) {
    uni.showToast({ title: '请输入标题', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const remindAt = formData.remindAt
    delete formData.remindAt

    const task = await taskStore.createTask(formData)

    // If reminder time was set, create a reminder for this task
    if (remindAt && task && task.id) {
      await reminderStore.createReminder({
        taskId: task.id,
        remindAt: remindAt,
        message: formData.title
      })
    }

    uni.navigateBack()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.create-content {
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
