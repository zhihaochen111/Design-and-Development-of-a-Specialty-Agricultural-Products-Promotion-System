<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'

const userStore = useUserStore()

onMounted(async () => {
  // 刷新页面后用 token 重新拉取用户信息，保证角色、头像等为最新
  if (userStore.isLogin) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      // token 失效时由 http 拦截器清理并跳转登录页
    }
  }
})
</script>

<template>
  <router-view />
</template>
