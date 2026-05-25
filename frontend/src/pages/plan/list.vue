<template>
  <view class="page-container">
    <view class="plan-list" v-if="planStore.plans.length > 0">
      <PlanCard
        v-for="plan in planStore.plans"
        :key="plan.id"
        :plan="plan"
        @click="goDetail"
      />
    </view>

    <EmptyState
      v-else-if="!planStore.loading"
      iconType="flag"
      title="暂无计划"
      description="创建一个计划，或让 AI 帮你生成"
      actionText="+ 新建计划"
      @action="showMenu"
    />

    <LoadingSpinner v-if="planStore.loading" text="加载中..." />

    <!-- FAB -->
    <view class="fab" @tap="showMenu">
      <text class="fab-icon">+</text>
    </view>

    <!-- Action Sheet -->
    <view class="picker-overlay" v-if="showActionSheet" @tap="showActionSheet = false">
      <view class="action-sheet" @tap.stop>
        <view class="sheet-item" @tap="goCreatePlan">
          <uni-icons type="compose" size="18" color="#2C1810"></uni-icons>
          <text class="sheet-label">手动创建</text>
        </view>
        <view class="sheet-item" @tap="goAIGenerate">
          <uni-icons type="gear" size="18" color="#2C1810"></uni-icons>
          <text class="sheet-label">AI 生成</text>
        </view>
        <view class="sheet-cancel" @tap="showActionSheet = false">
          <text class="cancel-text">取消</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { usePlanStore } from '@/store/plan'
import PlanCard from '@/components/plan/PlanCard.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'

const planStore = usePlanStore()
const showActionSheet = ref(false)

onShow(() => {
  planStore.fetchPlans(true)
})

function showMenu() {
  showActionSheet.value = true
}

function goDetail(plan) {
  uni.navigateTo({ url: '/pages/plan/detail?id=' + plan.id })
}

function goCreatePlan() {
  showActionSheet.value = false
  uni.showModal({
    title: '新建计划',
    editable: true,
    placeholderText: '请输入计划标题',
    success: async (res) => {
      if (res.confirm && res.content) {
        try {
          const plan = await planStore.createPlan({
            title: res.content,
            durationDays: 30
          })
          uni.navigateTo({ url: '/pages/plan/detail?id=' + plan.id })
        } catch (e) {
          // handled
        }
      }
    }
  })
}

function goAIGenerate() {
  showActionSheet.value = false
  uni.navigateTo({ url: '/pages/plan/ai-generate' })
}
</script>

<style scoped>
.plan-list {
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
.action-sheet {
  width: 100%;
  background-color: #FFFFFF;
  border-radius: 24rpx 24rpx 0 0;
  padding: 16rpx 0 48rpx;
}
.sheet-item {
  display: flex;
  align-items: center;
  padding: 28rpx 40rpx;
  gap: 20rpx;
}
.sheet-cancel {
  text-align: center;
  padding: 24rpx;
  margin-top: 16rpx;
  border-top: 1rpx solid #F5EDE0;
}
.cancel-text { font-size: 30rpx; color: #8B7355; }
</style>
