<template>
  <div id="app" class="app-container">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import NProgress from 'nprogress'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

router.beforeEach((to, _, next) => {
  NProgress.start()
  const token = userStore.token
  if (to.path === '/login') {
    if (token) next({ path: '/' })
    else next()
  } else {
    if (!token) next({ path: '/login', query: { redirect: to.fullPath } })
    else {
      if (userStore.roles.length === 0) {
        userStore.getUserInfo().then(() => next({ ...to, replace: true })).catch(() => {
          userStore.logout()
          next({ path: '/login', query: { redirect: to.fullPath } })
        })
      } else {
        next()
      }
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

onMounted(() => {
  if (userStore.token) {
    userStore.getUserInfo().catch(() => userStore.logout())
  }
})
</script>

<style lang="scss">
#app {
  width: 100%;
  height: 100%;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>