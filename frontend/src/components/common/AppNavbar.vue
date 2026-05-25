<template>
  <view class="app-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
    <view class="navbar-content">
      <view class="navbar-left" v-if="showBack" @tap="goBack">
        <text class="back-icon">←</text>
      </view>
      <text class="navbar-title">{{ title }}</text>
      <view class="navbar-right" v-if="showRight">
        <slot name="right"></slot>
      </view>
      <view class="navbar-right" v-else></view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  showBack: { type: Boolean, default: false }
})
const showRight = ref(false)

const statusBarHeight = ref(0)
try {
  const systemInfo = uni.getSystemInfoSync()
  statusBarHeight.value = systemInfo.statusBarHeight || 20
} catch (e) {
  statusBarHeight.value = 20
}

function goBack() {
  uni.navigateBack()
}
</script>

<style scoped>
.app-navbar {
  background-color: #F0DEBF;
}
.navbar-content {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
  position: relative;
}
.navbar-left {
  width: 88rpx;
  display: flex;
  align-items: center;
}
.back-icon {
  font-size: 36rpx;
  color: #B22A2A;
}
.navbar-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 600;
  color: #2C1810;
}
.navbar-right {
  width: 88rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}
</style>
