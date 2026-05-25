<template>
  <view class="reminder-form">
    <view class="form-group">
      <text class="input-label">Remind Time *</text>
      <picker
        mode="multiSelector"
        :value="dateIndexes"
        :range="dateRange"
        @change="onDateChange"
        @columnchange="onColumnChange"
      >
        <view class="input-field picker-field">
          <text :class="{ placeholder: !formattedDate }">{{ formattedDate || 'Select date and time' }}</text>
        </view>
      </picker>
    </view>

    <view class="form-group">
      <text class="input-label">Task ID *</text>
      <input class="input-field" v-model.number="form.taskId" type="number" placeholder="e.g., 1" />
    </view>

    <view class="form-group">
      <text class="input-label">Message *</text>
      <textarea
        class="input-field plan-textarea"
        v-model="form.message"
        placeholder="e.g., Time to study calculus chapter 3"
        placeholder-style="color: #C4B5A0"
        :maxlength="500"
      />
    </view>

    <view class="btn-amber submit-btn" @tap="handleSubmit" :class="{ 'btn-disabled': submitting }">
      <text v-if="!submitting">{{ submitText }}</text>
      <text v-else>Submitting...</text>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'

const props = defineProps({
  submitText: { type: String, default: 'Create Reminder' }
})
const emit = defineEmits(['submit'])

const submitting = ref(false)

const now = new Date()
const currentYear = now.getFullYear()
const years = Array.from({ length: 3 }, (_, i) => currentYear + i)
const months = Array.from({ length: 12 }, (_, i) => i + 1)
const days = Array.from({ length: 31 }, (_, i) => i + 1)
const hours = Array.from({ length: 24 }, (_, i) => i)
const minutes = Array.from({ length: 12 }, (_, i) => i * 5)

const dateRange = [years, months, days, hours, minutes]
const dateIndexes = ref([0, now.getMonth(), now.getDate() - 1, now.getHours(), Math.floor(now.getMinutes() / 5)])

const form = reactive({
  taskId: null,
  remindAt: '',
  message: ''
})

const formattedDate = computed(() => {
  if (!form.remindAt) return ''
  return form.remindAt.replace('T', ' ')
})

function updateRemindAt() {
  const [yi, mi, di, hi, mni] = dateIndexes.value
  const y = years[yi]
  const m = String(months[mi]).padStart(2, '0')
  const d = String(Math.min(days[di], new Date(y, months[mi], 0).getDate())).padStart(2, '0')
  const h = String(hours[hi]).padStart(2, '0')
  const mn = String(minutes[mni]).padStart(2, '0')
  form.remindAt = `${y}-${m}-${d}T${h}:${mn}:00`
}

function onDateChange(e) {
  dateIndexes.value = e.detail.value
  updateRemindAt()
}

function onColumnChange(e) {
  dateIndexes.value[e.detail.column] = e.detail.value
  updateRemindAt()
}

// Initialize
updateRemindAt()

async function handleSubmit() {
  if (!form.taskId) {
    uni.showToast({ title: 'Please enter a Task ID', icon: 'none' })
    return
  }
  if (!form.message.trim()) {
    uni.showToast({ title: 'Please enter a message', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    emit('submit', {
      taskId: form.taskId,
      remindAt: form.remindAt,
      message: form.message.trim()
    })
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.reminder-form {
  padding: 24rpx;
}
.form-group {
  margin-bottom: 32rpx;
}
.picker-field {
  color: #2C1810;
}
.picker-field .placeholder {
  color: #C4B5A0;
}
.plan-textarea {
  min-height: 160rpx;
  padding: 20rpx 24rpx;
  font-size: 28rpx;
}
.submit-btn {
  width: 100%;
  padding: 28rpx 0;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  margin-top: 48rpx;
}
.btn-disabled { opacity: 0.6; }
</style>
