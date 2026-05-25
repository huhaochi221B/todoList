<template>
  <view class="page-container">
    <!-- Phase 1: Input -->
    <view v-if="phase === 'input'" class="input-phase">
      <text class="page-title">What do you want to learn?</text>

      <view class="form-group">
        <textarea
          class="input-field plan-textarea"
          v-model="form.rawInput"
          placeholder="e.g., I need to prepare for the calculus final exam covering chapters 1-10 over 4 weeks..."
          placeholder-style="color: #C4B5A0"
          :maxlength="2000"
        />
      </view>

      <view class="form-group">
        <text class="input-label">Duration (days) *</text>
        <input class="input-field" v-model.number="form.durationDays" type="number" placeholder="e.g., 30" />
      </view>

      <view class="form-group">
        <text class="input-label">Daily Time (minutes)</text>
        <input class="input-field" v-model.number="form.dailyMinutes" type="number" placeholder="e.g., 60" />
      </view>

      <view class="form-group">
        <text class="input-label">Difficulty</text>
        <view class="difficulty-options">
          <view
            v-for="d in difficulties"
            :key="d"
            class="diff-option"
            :class="{ selected: form.difficulty === d }"
            @tap="form.difficulty = d"
          >
            <text class="diff-text">{{ d }}</text>
          </view>
        </view>
      </view>

      <view class="btn-amber generate-btn" @tap="startGeneration" :class="{ 'btn-disabled': submitting }">
        <text v-if="!submitting">Generate Plan</text>
        <text v-else>Submitting...</text>
      </view>
    </view>

    <!-- Phase 2: Polling -->
    <AIGenerationStatus
      v-else
      :status="genStatus"
      :totalTasks="totalTasks"
      @view-plan="viewPlan"
      @retry="retryGeneration"
      @go-back="goBack"
    />
  </view>
</template>

<script setup>
import { reactive, ref, onUnmounted } from 'vue'
import { aiAPI } from '@/api/ai'
import { usePlanStore } from '@/store/plan'
import { POLL_INTERVAL, POLL_MAX_ATTEMPTS, DIFFICULTY_LEVELS } from '@/utils/constants'
import AIGenerationStatus from '@/components/plan/AIGenerationStatus.vue'

const planStore = usePlanStore()
const phase = ref('input')
const submitting = ref(false)
const genStatus = ref('GENERATING')
const totalTasks = ref(0)

const difficulties = DIFFICULTY_LEVELS

const form = reactive({
  rawInput: '',
  durationDays: 30,
  dailyMinutes: 60,
  difficulty: 'BEGINNER'
})

let pollTimer = null
let pollCount = 0
let currentPlanId = null

async function startGeneration() {
  if (!form.rawInput.trim()) {
    uni.showToast({ title: 'Please describe your learning goal', icon: 'none' })
    return
  }
  if (!form.durationDays || form.durationDays < 1) {
    uni.showToast({ title: 'Please enter a valid duration', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const res = await aiAPI.generatePlan({
      rawInput: form.rawInput.trim(),
      durationDays: form.durationDays,
      dailyMinutes: form.dailyMinutes || undefined,
      difficulty: form.difficulty || 'BEGINNER',
      focusAreas: []
    })

    currentPlanId = res.planId
    genStatus.value = 'GENERATING'
    phase.value = 'polling'
    pollCount = 0

    // Start polling
    pollTimer = setInterval(pollStatus, POLL_INTERVAL)
  } catch (e) {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

async function pollStatus() {
  pollCount++
  if (pollCount > POLL_MAX_ATTEMPTS) {
    clearPollTimer()
    genStatus.value = 'FAILED'
    return
  }

  try {
    const res = await aiAPI.getStatus(currentPlanId)
    genStatus.value = res.status
    totalTasks.value = res.totalTasks || 0

    if (res.status === 'COMPLETED' || res.status === 'FAILED') {
      clearPollTimer()
    }
  } catch (e) {
    // Continue polling on error
  }
}

async function viewPlan() {
  uni.redirectTo({ url: '/pages/plan/detail?id=' + currentPlanId })
}

async function retryGeneration() {
  clearPollTimer()
  genStatus.value = 'GENERATING'
  pollCount = 0

  try {
    await aiAPI.regeneratePlan({
      planId: currentPlanId,
      rawInput: form.rawInput,
      durationDays: form.durationDays
    })
    pollTimer = setInterval(pollStatus, POLL_INTERVAL)
  } catch (e) {
    genStatus.value = 'FAILED'
  }
}

function goBack() {
  clearPollTimer()
  phase.value = 'input'
  genStatus.value = 'GENERATING'
}

function clearPollTimer() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onUnmounted(() => clearPollTimer())
</script>

<style scoped>
.input-phase {
  padding: 32rpx 32rpx;
}
.page-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #2C1810;
  display: block;
  margin-bottom: 32rpx;
}
.plan-textarea {
  min-height: 240rpx;
  padding: 20rpx 24rpx;
  font-size: 30rpx;
}
.form-group {
  margin-bottom: 32rpx;
}
.difficulty-options {
  display: flex;
  gap: 12rpx;
}
.diff-option {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  background-color: #FFFBF5;
  border: 2rpx solid #E8D5B7;
  border-radius: 12rpx;
  transition: all 0.2s;
}
.diff-option.selected {
  background-color: #F6C12C;
  border-color: #F6C12C;
}
.diff-text {
  font-size: 24rpx;
  color: #2C1810;
  font-weight: 500;
}
.generate-btn {
  width: 100%;
  padding: 28rpx 0;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  margin-top: 32rpx;
}
.btn-disabled { opacity: 0.6; }
</style>
