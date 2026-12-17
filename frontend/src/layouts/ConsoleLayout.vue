<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import ConsoleMenu from '../components/ConsoleMenu.vue'
import { roleText } from '../utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isAdmin = computed(() => userStore.isAdmin)
const role = computed(() => (isAdmin.value ? 'admin' : 'farmer'))
const roleLabel = computed(() => (isAdmin.value ? '管理后台' : '商家中心'))
const drawerOpen = ref(false)

watch(
  () => route.path,
  () => {
    drawerOpen.value = false
  }
)

function goFront() {
  router.push('/')
}

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<template>
  <div class="console-layout">
    <aside class="console-aside desktop-only">
      <div class="aside-inner">
        <router-link to="/" class="aside-brand">
          <img src="/favicon.svg" alt="山池优选" />
          <div>
            <b>山池优选</b>
            <small>{{ roleLabel }}</small>
          </div>
        </router-link>
        <div class="aside-role">当前身份 · {{ roleText(userStore.role) }}</div>
        <ConsoleMenu :role="role" />
        <div class="aside-foot">
          <div class="aside-foot-card">
            <span class="leaf">🌿</span>
            <b>把山池好物带给更多人</b>
            <p>用心种养，诚信经营，平台与您一起成长。</p>
          </div>
        </div>
      </div>
    </aside>

    <div class="console-main">
      <header class="console-topbar">
        <div class="top-left">
          <button class="hamburger mobile-only" type="button" aria-label="打开菜单" @click="drawerOpen = true">
            <el-icon><Menu /></el-icon>
          </button>
          <div class="page-title">
            <span class="crumb-root">{{ roleLabel }}</span>
            <span class="slash">/</span>
            <b>{{ route.meta.title || '工作台' }}</b>
          </div>
        </div>
        <div class="top-right">
          <button class="front-btn desktop-only" type="button" @click="goFront">
            <el-icon><House /></el-icon> 返回前台
          </button>
          <el-dropdown trigger="click">
            <div class="top-user">
              <img :src="userStore.user?.avatar || '/assets/avatars/avatar-default.svg'" alt="头像" />
              <div class="top-user-text desktop-only">
                <b>{{ userStore.displayName }}</b>
                <small>{{ roleText(userStore.role) }}</small>
              </div>
              <el-icon class="desktop-only"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goFront">返回前台</el-dropdown-item>
                <el-dropdown-item v-if="!isAdmin" @click="router.push('/farmer/settings')">店铺设置</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="console-content">
        <router-view />
      </main>
    </div>

    <el-drawer v-model="drawerOpen" direction="ltr" size="256px" :with-header="false">
      <div class="drawer-aside">
        <router-link to="/" class="aside-brand">
          <img src="/favicon.svg" alt="山池优选" />
          <div>
            <b>山池优选</b>
            <small>{{ roleLabel }}</small>
          </div>
        </router-link>
        <div class="aside-role">当前身份 · {{ roleText(userStore.role) }}</div>
        <ConsoleMenu :role="role" />
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.console-layout {
  display: flex;
  min-height: 100vh;
  background: #f3f6f2;
}

.console-aside {
  width: 236px;
  flex-shrink: 0;
  background: radial-gradient(circle at 10% 0%, #2c704c 0%, #1b4933 45%, #143a29 100%);
  color: #fff;
  position: sticky;
  top: 0;
  height: 100vh;
  overflow: auto;
}

.aside-inner,
.drawer-aside {
  display: flex;
  flex-direction: column;
  padding: 22px 12px 16px;
  min-height: 100%;
}

.aside-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 8px;
  margin-bottom: 8px;
  color: #fff;
}

.aside-brand img {
  width: 40px;
  height: 40px;
  border-radius: 12px;
}

.aside-brand b {
  display: block;
  font-size: 19px;
  font-weight: 800;
  letter-spacing: 2px;
  line-height: 1.2;
}

.aside-brand small {
  display: block;
  font-size: 11px;
  letter-spacing: 2px;
  color: #ffd98a;
  margin-top: 2px;
}

.aside-role {
  margin: 12px 10px 14px;
  padding: 5px 11px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.62);
  font-size: 11px;
  align-self: flex-start;
}

.aside-foot {
  margin-top: auto;
  padding: 24px 6px 4px;
}

.aside-foot-card {
  border-radius: 16px;
  padding: 14px 14px 12px;
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.09);
}

.aside-foot-card .leaf {
  font-size: 22px;
}

.aside-foot-card b {
  display: block;
  font-size: 13px;
  margin-top: 5px;
}

.aside-foot-card p {
  margin-top: 5px;
  font-size: 11px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.52);
}

.console-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.console-topbar {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  height: 68px;
  padding: 0 28px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid #e7ece4;
}

.top-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.hamburger {
  display: none;
  width: 36px;
  height: 36px;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  border: 1px solid var(--sc-border);
  background: #fff;
  font-size: 19px;
  color: #49604f;
  cursor: pointer;
}

.page-title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.page-title .crumb-root {
  color: #8e9e93;
  font-size: 13px;
}

.page-title .slash {
  color: #c2cabf;
}

.page-title b {
  font-weight: 800;
  color: #2d4236;
  font-size: 17px;
}

.top-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.front-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid #e3e9df;
  background: #fbfdfb;
  border-radius: 999px;
  padding: 6px 14px;
  font-size: 13px;
  font-weight: 600;
  color: #4c6253;
  cursor: pointer;
  font-family: inherit;
}

.front-btn:hover {
  border-color: var(--sc-green-600);
  color: var(--sc-green-700);
}

.top-user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #3e5446;
}

.top-user img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(31, 81, 55, 0.14);
}

.top-user-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.top-user-text b {
  font-size: 13px;
}

.top-user-text small {
  font-size: 11px;
  color: #98a59b;
}

.console-content {
  padding: 24px 28px 34px;
  min-height: calc(100vh - 68px);
}

.drawer-aside {
  height: 100%;
  background: radial-gradient(circle at 10% 0%, #2c704c 0%, #1b4933 45%, #143a29 100%);
}

@media (max-width: 900px) {
  .console-aside {
    display: none;
  }
  .hamburger {
    display: inline-flex;
  }
  .console-topbar {
    height: 58px;
    padding: 0 14px;
  }
  .console-content {
    padding: 14px 12px 26px;
    min-height: calc(100vh - 58px);
  }
  .page-title .crumb-root,
  .page-title .slash {
    display: none;
  }
  .page-title b {
    font-size: 16px;
  }
}
</style>

<style>
.el-drawer__body:has(.drawer-aside) {
  padding: 0 !important;
}
</style>
