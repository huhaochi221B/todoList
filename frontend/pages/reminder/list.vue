<template>
  <view class="page-container">
    <view class="reminder-list" v-if="reminderStore.reminders.length > 0">
      <ReminderCard
        v-for="reminder in reminderStore.reminders"
        :key="reminder.id"
        :reminder="reminder"
        @click="goDetail"
        @cancel="handleCancel"
        @delete="handleDelete"
      />
    </view>

    <EmptyState
      v-else-if="!reminderStore.loading"
      icon="🔔"
      title="No reminders yet"
      description="Set reminders for your tasks to stay on track"
      actionText="+ New Reminder"
      @action="showCreateDialog"
    />

    <LoadingSpinner v-if="reminderStore.loading" text="Loading reminders..." />

    <!-- FAB -->
    <view class="fab" @tap="showCreateDialog">
      <text class="fab-icon">+</text>
    </view>

    <!-- Create Dialog -->
    <view class="picker-overlay" v-if="showCreate" @tap="showCreate = false">
      <view class="create-sheet" @tap.stop>
        <text class="sheet-title">New Reminder</text>
        <ReminderForm submit-text="Create" @submit="handleCreate" />
        <view class="sheet-cancel" @tap="showCreate = false">
          <text class="cancel-text">Cancel</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useReminderStore } from '@/store/reminder'
import ReminderCard from '@/components/reminder/ReminderCard.vue'
import ReminderForm from '@/components/reminder/ReminderForm.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'

const reminderStore = useReminderStore()
const showCreate = ref(false)

onShow(() => {
  reminderStore.fetchReminders()
})

function showCreateDialog() {
  showCreate.value = true
}

function goDetail(reminder) {
  // Reminders don't have their own detail page; navigate to associated task
  if (reminder.taskId) {
    uni.navigateTo({ url: '/pages/task/detail?id=' + reminder.taskId })
  }
}

async function handleCreate(data) {
  try {
    await reminderStore.createReminder(data)
    showCreate.value = false
    uni.showToast({ title: 'Reminder created', icon: 'success' })
  } catch (e) {
    // handled by interceptor
  }
}

async function handleCancel(reminder) {
  try {
    await reminderStore.cancelReminder(reminder.id)
    uni.showToast({ title: 'Reminder cancelled', icon: 'success' })
  } catch (e) {
    // handled
  }
}

async function handleDelete(reminder) {
  uni.showModal({
    title: 'Delete Reminder',
    content: 'Are you sure you want to delete this reminder?',
    success: async (res) => {
      if (res.confirm) {
        try {
          await reminderStore.deleteReminder(reminder.id)
          uni.showToast({ title: 'Deleted', icon: 'success' })
        } catch (e) {
          // handled
        }
      }
    }
  })
}
</script>

<style scoped>
.reminder-list {
  padding-top: 8rpx;
  padding-bottom: 120rpx;
}
.fab {
  position: fixed;
  right: 40rpx;
  bottom: 120rpx;
  width: 96rpx;
  height: 96rpx;
  background-color: #F6C12C;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6rpx 20rpx rgba(246, 193, 44, 0.4);
  z-index: 100;
}
.fab-icon { font-size: 48rpx; color: #2C1810; font-weight: 300; }
.picker-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0,0,0,0.4);
  z-index: 998;
  display: flex;
  align-items: flex-end;
}
.create-sheet {
  width: 100%;
  max-height: 80vh;
  background-color: #FFFFFF;
  border-radius: 24rpx 24rpx 0 0;
  padding: 16rpx 0 48rpx;
  overflow-y: auto;
}
.sheet-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #2C1810;
  text-align: center;
  display: block;
  padding: 16rpx 0;
}
.sheet-cancel {
  text-align: center;
  padding: 24rpx;
  margin-top: 16rpx;
  border-top: 1rpx solid #F5EDE0;
}
.cancel-text { font-size: 30rpx; color: #8B7355; }
</style>
