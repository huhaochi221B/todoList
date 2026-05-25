<template>
  <view class="page-container">
    <LoadingSpinner v-if="planStore.loading" text="加载中..." />

    <view v-else-if="planStore.currentPlan" class="detail-content">
      <text class="plan-title">{{ planStore.currentPlan.title }}</text>

      <!-- Progress -->
      <view class="progress-section">
        <view class="progress-circle">
          <text class="progress-pct">{{ planStore.currentPlan.completionPercent || 0 }}%</text>
        </view>
        <text class="text-muted">
          {{ planStore.currentPlan.completedTasks || 0 }} / {{ planStore.currentPlan.totalTasks || 0 }} 个任务已完成
        </text>
      </view>

      <!-- Meta -->
      <view class="detail-row">
        <text class="detail-label">状态</text>
        <view class="plan-status" :style="{ backgroundColor: statusColor + '20', color: statusColor }">
          <text class="plan-status-text">{{ statusLabel }}</text>
        </view>
      </view>
      <view class="detail-row" v-if="planStore.currentPlan.durationDays">
        <text class="detail-label">持续时间</text>
        <text class="detail-value">{{ planStore.currentPlan.durationDays }} 天</text>
      </view>
      <view class="detail-row">
        <text class="detail-label">创建时间</text>
        <text class="detail-value">{{ planStore.currentPlan.createdAt?.substring(0, 10) }}</text>
      </view>

      <!-- Tasks (Grouped or Flat) -->
      <template v-if="planStore.currentPlan.groups && planStore.currentPlan.groups.length">
        <PlanGroupSection
          v-for="group in planStore.currentPlan.groups"
          :key="group.id || group.name"
          :group="group"
          @click-task="goTask"
          @toggle-task="toggleTask"
        />
      </template>
      <view class="section" v-else-if="planStore.currentPlan.tasks && planStore.currentPlan.tasks.length">
        <text class="section-title">任务列表 ({{ planStore.currentPlan.tasks.length }})</text>
        <TaskCard
          v-for="task in planStore.currentPlan.tasks"
          :key="task.id"
          :task="task"
          @click="goTask"
          @toggle="toggleTask"
        />
      </view>

      <!-- Actions -->
      <view class="detail-actions">
        <view class="btn-amber" @tap="goAIGenerate">
          <text>AI 添加任务</text>
        </view>
        <view class="btn-outline" @tap="confirmDelete">
          <text>删除计划</text>
        </view>
      </view>
    </view>

    <ErrorBlock v-else message="计划不存在" @retry="loadPlan" />

    <ConfirmDialog
      :visible="showDeleteDialog"
      title="删除计划"
      message="同时删除该计划中的所有任务？"
      confirmText="全部删除"
      cancelText="保留任务"
      @confirm="handleDelete(true)"
      @cancel="handleDelete(false)"
    />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { usePlanStore } from '@/store/plan'
import { useTaskStore } from '@/store/task'
import { PLAN_STATUS } from '@/utils/constants'
import PlanProgressBar from '@/components/plan/PlanProgressBar.vue'
import PlanGroupSection from '@/components/plan/PlanGroupSection.vue'
import TaskCard from '@/components/task/TaskCard.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorBlock from '@/components/common/ErrorBlock.vue'
import ConfirmDialog from '@/components/common/ConfirmDialog.vue'

const planStore = usePlanStore()
const taskStore = useTaskStore()
const showDeleteDialog = ref(false)
let planId = null

const statusConfig = computed(() => {
  const status = planStore.currentPlan?.status || 'DRAFT'
  return PLAN_STATUS[status] || PLAN_STATUS.DRAFT
})
const statusColor = computed(() => statusConfig.value.color)
const statusLabel = computed(() => statusConfig.value.label)

onLoad((options) => {
  planId = Number(options.id)
  loadPlan()
})

async function loadPlan() {
  await planStore.fetchPlanDetail(planId)
}

function goTask(task) {
  uni.navigateTo({ url: '/pages/task/detail?id=' + task.id })
}

async function toggleTask(task) {
  const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
  try {
    await taskStore.updateTaskStatus(task.id, newStatus)
    task.status = newStatus
  } catch (e) {
    // handled
  }
}

function goAIGenerate() {
  uni.navigateTo({ url: '/pages/plan/ai-generate' })
}

function confirmDelete() {
  showDeleteDialog.value = true
}

async function handleDelete(deleteTasks) {
  showDeleteDialog.value = false
  try {
    await planStore.deletePlan(planId, deleteTasks)
    uni.navigateBack()
  } catch (e) {
    // handled
  }
}
</script>

<style scoped>
.detail-content {
  padding: 24rpx;
}
.plan-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #2C1810;
  display: block;
  margin-bottom: 32rpx;
}
.progress-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32rpx;
  background-color: #FFFFFF;
  border-radius: 16rpx;
  margin-bottom: 32rpx;
  box-shadow: 0 2rpx 8rpx rgba(44,24,16,0.04);
}
.progress-circle {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 6rpx solid #E8D5B7;
  border-top-color: #B22A2A;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
}
.progress-pct {
  font-size: 32rpx;
  font-weight: 700;
  color: #B22A2A;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #F5EDE0;
}
.detail-label { font-size: 28rpx; color: #8B7355; }
.detail-value { font-size: 28rpx; color: #2C1810; }
.plan-status {
  padding: 4rpx 16rpx;
  border-radius: 8rpx;
}
.plan-status-text { font-size: 22rpx; font-weight: 600; }
.section {
  margin-top: 32rpx;
}
.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #2C1810;
  display: block;
  margin-bottom: 16rpx;
  padding: 0 24rpx;
}
.detail-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 48rpx;
  padding-top: 32rpx;
  border-top: 1rpx solid #F5EDE0;
}
.detail-actions > view {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  border-radius: 16rpx;
  font-size: 30rpx;
  font-weight: 600;
}
</style>
