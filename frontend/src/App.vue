<script setup>
import { onLaunch } from '@dcloudio/uni-app'
import { useAuthStore } from '@/store/auth'

onLaunch(() => {
  const authStore = useAuthStore()
  authStore.initFromStorage()

  // Redirect to login if not authenticated and not already on auth page
  if (!authStore.isLoggedIn) {
    const pages = getCurrentPages()
    const currentPage = pages.length > 0 ? pages[pages.length - 1].route : ''
    if (!currentPage.startsWith('pages/auth/')) {
      uni.reLaunch({ url: '/pages/auth/login' })
    }
  }
})
</script>

<style lang="scss">
@import '@/styles/common.scss';
</style>
