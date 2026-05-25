<template>
  <view class="page-container">
    <!-- Stats Bar -->
    <view class="stats-bar" v-if="taskStore.statistics">
      <view class="stat-item">
        <text class="stat-num">{{ taskStore.statistics.total }}</text>
        <text class="stat-label">Total</text>
      </view>
      <view class="stat-item">
        <text class="stat-num pending">{{ taskStore.statistics.pending }}</text>
        <text class="stat-label">Pending</text>
      </view>
      <view class="stat-item">
        <text class="stat-num active">{{ taskStore.statistics.inProgress }}</text>
        <text class="stat-label">Doing</text>
      </view>
      <view class="stat-item">
        <text class="stat-num done">{{ taskStore.statistics.completed }}</text>
        <text class="stat-label">Done</text>
      </view>
    </view>

    <!-- Filter Bar -->
    <TaskFilterBar v-model="taskStore.filters" @change="onFilterChange" />

    <!-- Task List -->
    <view class="task-list" v-if="taskStore.tasks.length > 0">
      <TaskCard
        v-for="task in taskStore.tasks"
        :key="task.id"
        :task="task"
        @click="goDetail"
        @toggle="toggleStatus"
      />
      <view class="load-more" v-if="taskStore.hasMore" @tap="taskStore.loadMore()">
        <text class="load-more-text">Load more...</text>
      </view>
    </view>

    <!-- Empty State -->
    <EmptyState
      v-else-if="!taskStore.loading"
      icon="📋"
      title="No tasks yet"
      description="Create your first learning task"
      actionText="+ New Task"
      @action="goCreate"
    />

    <!-- Loading -->
    <LoadingSpinner v-if="taskStore.loading" text="Loading tasks..." />

    <!-- FAB -->
    <view class="fab" @tap="goCreate">
      <text class="fab-icon">+</text>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { useTaskStore } from '@/store/task'
import TaskCard from '@/components/task/TaskCard.vue'
import TaskFilterBar from '@/components/task/TaskFilterBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'

const taskStore = useTaskStore()

onShow(() => {
  taskStore.refreshTasks()
  taskStore.fetchStatistics()
})

function onFilterChange() {
  taskStore.refreshTasks()
}

function goDetail(task) {
  uni.navigateTo({ url: '/pages/task/detail?id=' + task.id })
}

function goCreate() {
  uni.navigateTo({ url: '/pages/task/create' })
}

async function toggleStatus(task) {
  const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
  try {
    await taskStore.updateTaskStatus(task.id, newStatus)
  } catch (e) {
    // handled by interceptor
  }
}
</script>

<style scoped>
.stats-bar {
  display: flex;
  padding: 24rpx 32rpx;
  background-color: #FFFFFF;
  box-shadow: 0 2rpx 8rpx rgba(44, 24, 16, 0.04);
}
.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.stat-num {
  font-size: 40rpx;
  font-weight: 700;
  color: #2C1810;
}
.stat-num.pending { color: #F6C12C; }
.stat-num.active { color: #5B8DEF; }
.stat-num.done { color: #52C41A; }
.stat-label {
  font-size: 22rpx;
  color: #8B7355;
  margin-top: 4rpx;
}
.task-list {
  padding-top: 8rpx;
  padding-bottom: 120rpx;
}
.load-more {
  text-align: center;
  padding: 32rpx;
}
.load-more-text {
  color: #B22A2A;
  font-size: 28rpx;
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
.fab-icon {
  font-size: 48rpx;
  color: #2C1810;
  font-weight: 300;
}
</style>
