<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useAuthStore } from '@/store/auth'

onLaunch(() => {
  const authStore = useAuthStore()
  authStore.initFromStorage()
})
</script>

<style lang="scss">
@import '@/styles/common.scss';
</style>
