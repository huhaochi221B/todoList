<template>
  <view class="avatar-upload" @tap="chooseImage">
    <image v-if="src" class="avatar-img" :src="src" mode="aspectFill" />
    <text v-else class="avatar-placeholder">{{ initial }}</text>
    <view class="avatar-overlay">
      <uni-icons type="camera" size="12" color="#FFFFFF"></uni-icons>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  src: { type: String, default: '' },
  nickname: { type: String, default: '' }
})
const emit = defineEmits(['upload'])

const initial = computed(() => {
  return props.nickname ? props.nickname.charAt(0).toUpperCase() : '?'
})

function chooseImage() {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      emit('upload', res.tempFilePaths[0])
      uni.showToast({ title: '已选择图片', icon: 'success' })
    }
  })
}
</script>

<style scoped>
.avatar-upload {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  border-radius: 50%;
  overflow: hidden;
  background-color: #F5EDE0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar-img {
  width: 100%;
  height: 100%;
}
.avatar-placeholder {
  font-size: 64rpx;
  font-weight: 700;
  color: #B22A2A;
}
.avatar-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 48rpx;
  background-color: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
