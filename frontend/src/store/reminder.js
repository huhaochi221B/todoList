import { defineStore } from 'pinia'
import { ref } from 'vue'
import { reminderAPI } from '@/api/reminder'

export const useReminderStore = defineStore('reminder', () => {
  const reminders = ref([])
  const loading = ref(false)
  const error = ref(null)

  async function fetchReminders(taskId = null, status = null) {
    loading.value = true
    error.value = null
    try {
      reminders.value = await reminderAPI.list(taskId, status)
    } catch (e) {
      error.value = e
    } finally {
      loading.value = false
    }
  }

  async function createReminder(data) {
    const reminder = await reminderAPI.create(data)
    reminders.value.unshift(reminder)
    return reminder
  }

  async function updateReminder(id, data) {
    const reminder = await reminderAPI.update(id, data)
    const idx = reminders.value.findIndex(r => r.id === id)
    if (idx >= 0) {
      reminders.value[idx] = reminder
    }
    return reminder
  }

  async function cancelReminder(id) {
    await reminderAPI.cancel(id)
    const reminder = reminders.value.find(r => r.id === id)
    if (reminder) {
      reminder.status = 'CANCELLED'
    }
  }

  async function deleteReminder(id) {
    await reminderAPI.delete(id)
    reminders.value = reminders.value.filter(r => r.id !== id)
  }

  return {
    reminders, loading, error,
    fetchReminders, createReminder, updateReminder, cancelReminder, deleteReminder
  }
})
