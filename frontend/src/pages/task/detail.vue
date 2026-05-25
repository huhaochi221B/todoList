<template>
  <view class="page-container">
    <LoadingSpinner v-if="loading" text="加载中..." />

    <view v-else-if="task" class="detail-content">
      <!-- Status & Priority -->
      <view class="detail-header">
        <TaskStatusBadge :status="task.status" />
        <TaskPriorityBadge :priority="task.priority" />
      </view>

      <!-- Title -->
      <text class="detail-title">{{ task.title }}</text>

      <!-- Description -->
      <view class="detail-section" v-if="task.description">
        <text class="section-label">描述</text>
        <text class="section-text">{{ task.description }}</text>
      </view>

      <!-- Details -->
      <view class="detail-section">
        <text class="section-label">详情</text>
        <view class="detail-row">
          <text class="detail-label">截止日期</text>
          <text class="detail-value">{{ task.dueDate || '未设置' }}</text>
        </view>
        <view class="detail-row">
          <text class="detail-label">预计时间</text>
          <text class="detail-value">{{ task.estimatedMin ? task.estimatedMin + ' 分钟' : '未设置' }}</text>
        </view>
        <view class="detail-row">
          <text class="detail-label">所属计划</text>
          <text class="detail-value link" @tap="goPlan(task.planId)" v-if="task.planId">
            {{ task.planTitle || '查看计划' }}
          </text>
          <text class="detail-value" v-else>无</text>
        </view>
        <view class="detail-row">
          <text class="detail-label">AI 生成</text>
          <text class="detail-value">{{ task.aiGenerated ? '是' : '否' }}</text>
        </view>
      </view>

      <!-- Tags -->
      <view class="detail-section" v-if="task.tags && task.tags.length">
        <text class="section-label">标签</text>
        <view class="tags-row">
          <text class="tag-chip" v-for="tag in task.tags" :key="tag">{{ tag }}</text>
        </view>
      </view>

      <!-- Upcoming Reminder -->
      <view class="detail-section" v-if="task.upcomingReminder">
        <text class="section-label">即将到来的提醒</text>
        <view class="reminder-card">
          <text class="reminder-text">{{ task.upcomingReminder.message }}</text>
          <text class="text-muted">{{ task.upcomingReminder.remindAt }}</text>
        </view>
      </view>

      <!-- Actions -->
      <view class="detail-actions">
        <view class="btn-amber" @tap="toggleStatus">
          <text>{{ task.status === 'COMPLETED' ? '标记为待完成' : '标记为已完成' }}</text>
        </view>
        <view class="btn-primary" @tap="goEdit">
          <text>编辑</text>
        </view>
        <view class="btn-outline" @tap="confirmDelete">
          <text>删除</text>
        </view>
      </view>
    </view>

    <ErrorBlock v-else message="任务不存在" @retry="loadTask" />

    <ConfirmDialog
      :visible="showDeleteDialog"
      title="删除任务"
      message="确定要删除这个任务吗？"
      @confirm="handleDelete"
      @cancel="showDeleteDialog = false"
    />
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { taskAPI } from '@/api/task'
import { useTaskStore } from '@/store/task'
import TaskStatusBadge from '@/components/task/TaskStatusBadge.vue'
import TaskPriorityBadge from '@/components/task/TaskPriorityBadge.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorBlock from '@/components/common/ErrorBlock.vue'
import ConfirmDialog from '@/components/common/ConfirmDialog.vue'

const taskStore = useTaskStore()
const task = ref(null)
const loading = ref(true)
const showDeleteDialog = ref(false)
let taskId = null

onLoad((options) => {
  taskId = Number(options.id)
  loadTask()
})

async function loadTask() {
  loading.value = true
  try {
    task.value = await taskAPI.getById(taskId)
  } catch (e) {
    task.value = null
  } finally {
    loading.value = false
  }
}

async function toggleStatus() {
  if (!task.value) return
  const newStatus = task.value.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
  try {
    await taskStore.updateTaskStatus(taskId, newStatus)
    task.value.status = newStatus
  } catch (e) {
    // handled
  }
}

function goEdit() {
  uni.navigateTo({ url: '/pages/task/edit?id=' + taskId })
}

function goPlan(planId) {
  if (planId) {
    uni.navigateTo({ url: '/pages/plan/detail?id=' + planId })
  }
}

function confirmDelete() {
  showDeleteDialog.value = true
}

async function handleDelete() {
  showDeleteDialog.value = false
  try {
    await taskStore.deleteTask(taskId)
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
.detail-header {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}
.detail-title {
  font-size: 40rpx;
  font-weight: 700;
  color: #2C1810;
  display: block;
  margin-bottom: 32rpx;
}
.detail-section {
  margin-bottom: 32rpx;
}
.section-label {
  font-size: 24rpx;
  color: #8B7355;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 2rpx;
  margin-bottom: 16rpx;
  display: block;
}
.section-text {
  font-size: 30rpx;
  color: #2C1810;
  line-height: 1.6;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #F5EDE0;
}
.detail-label { font-size: 28rpx; color: #8B7355; }
.detail-value { font-size: 28rpx; color: #2C1810; }
.detail-value.link { color: #B22A2A; }
.reminder-card {
  background-color: #FFFBF5;
  padding: 20rpx;
  border-radius: 12rpx;
  border-left: 4rpx solid #F6C12C;
}
.reminder-text { font-size: 28rpx; color: #2C1810; display: block; margin-bottom: 8rpx; }
.tags-row { display: flex; flex-wrap: wrap; gap: 12rpx; }
.tag-chip {
  background-color: #F5EDE0;
  color: #8B7355;
  font-size: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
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
