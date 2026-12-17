<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { roleHome } from '../utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const keyword = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '')

watch(
  () => route.query.keyword,
  (v) => {
    if (route.path === '/products') keyword.value = typeof v === 'string' ? v : ''
  }
)

function doSearch() {
  const kw = keyword.value.trim()
  router.push({ path: '/products', query: kw ? { keyword: kw } : {} })
}

const myLink = computed(() => {
  if (!userStore.isLogin) return '/login'
  if (userStore.isConsumer) return '/me/orders'
  return roleHome(userStore.role)
})

const mobileTabs = computed(() => [
  { label: '首页', icon: 'HomeFilled', to: '/', active: route.path === '/' },
  {
    label: '好物',
    icon: 'Goods',
    to: '/products',
    active: route.path.startsWith('/products') || route.path.startsWith('/shops'),
  },
  { label: '资讯', icon: 'Document', to: '/news', active: route.path.startsWith('/news') },
  {
    label: '我的',
    icon: 'User',
    to: myLink.value,
    active: ['/me', '/farmer', '/admin'].some((p) => route.path.startsWith(p)),
  },
])

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
    return
  }
  router.push(command)
}
</script>

<template>
  <div class="public-shell">
    <header class="site-header">
      <div class="page-wrap header-inner">
        <router-link to="/" class="brand">
          <img src="/favicon.svg" class="brand-logo" alt="汕尾优选" />
          <span class="brand-text">
            <strong>汕尾优选</strong>
            <small>SHANWEI SELECT</small>
          </span>
        </router-link>

        <nav class="header-nav desktop-only">
          <router-link to="/" exact-active-class="active">首页</router-link>
          <router-link to="/products" active-class="active">汕尾好物</router-link>
          <router-link to="/news" active-class="active">助农资讯</router-link>
        </nav>

        <div class="header-search">
          <el-input
            v-model="keyword"
            placeholder="搜索汕尾好物：脐橙、水库鱼、新米…"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch" aria-label="搜索" />
            </template>
          </el-input>
        </div>

        <div class="header-right">
          <template v-if="userStore.isLogin">
            <el-dropdown trigger="click" @command="onCommand">
              <div class="user-chip">
                <img :src="userStore.user?.avatar || '/assets/avatars/avatar-default.svg'" alt="头像" />
                <span class="uname">{{ userStore.displayName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="userStore.isConsumer" command="/me/orders">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isConsumer" command="/me/apply">农户入驻</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isFarmer" command="/farmer/dashboard">商家中心</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="/admin/dashboard">管理后台</el-dropdown-item>
                  <el-dropdown-item v-if="!userStore.isConsumer" command="/">返回前台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="login-link">登录</router-link>
            <router-link to="/register" class="register-btn">免费注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="page-wrap footer-inner">
        <div class="footer-brand">
          <div class="brand footer-logo">
            <img src="/favicon.svg" class="brand-logo" alt="汕尾优选" />
            <span class="brand-text">
              <strong>汕尾优选</strong>
              <small>SHANWEI SELECT</small>
            </span>
          </div>
          <p>汇聚汕尾地区特色农产品，让好物从田间直达餐桌。<br />每一份好物，都有迹可循。</p>
        </div>
        <div class="footer-col">
          <h4>逛一逛</h4>
          <router-link to="/products">全部好物</router-link>
          <router-link :to="{ path: '/products', query: { categoryId: 2 } }">当季水果</router-link>
          <router-link :to="{ path: '/products', query: { categoryId: 1 } }">红草水产</router-link>
          <router-link to="/news">助农资讯</router-link>
        </div>
        <div class="footer-col">
          <h4>我的</h4>
          <router-link to="/me/orders">我的订单</router-link>
          <router-link to="/me/favorites">我的收藏</router-link>
          <router-link to="/me/apply">农户入驻</router-link>
          <router-link to="/me/feedback">意见反馈</router-link>
        </div>
        <div class="footer-col">
          <h4>联系我们</h4>
          <span>服务热线：400-888-6688</span>
          <span>工作日 9:00 — 18:00</span>
          <span>邮箱：service@shanwei.local</span>
          <span>地址：汕尾市赤石镇电商产业园</span>
        </div>
      </div>
      <div class="page-wrap footer-bottom">
        <span>© 2026 汕尾优选 · 汕尾地区特色农产品推广平台</span>
        <span class="desktop-only">毕业设计作品 · Spring Boot + MySQL 8.0 + Vue 3</span>
      </div>
    </footer>

    <nav class="mobile-tabbar mobile-only" aria-label="移动端底部导航">
      <router-link
        v-for="tab in mobileTabs"
        :key="tab.label"
        :to="tab.to"
        class="tab-item"
        :class="{ active: tab.active }"
      >
        <el-icon :size="21"><component :is="tab.icon" /></el-icon>
        <span>{{ tab.label }}</span>
      </router-link>
    </nav>
  </div>
</template>

<style scoped>
.public-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--sw-bg);
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 60;
  background: rgba(252, 249, 243, 0.92);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(233, 227, 214, 0.8);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 26px;
  height: 76px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.brand-logo {
  width: 42px;
  height: 42px;
  border-radius: 12px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand-text strong {
  font-size: 21px;
  font-weight: 800;
  letter-spacing: 2px;
  color: var(--sw-green-800);
}

.brand-text small {
  margin-top: 3px;
  font-size: 9px;
  letter-spacing: 2.5px;
  color: #8b9a8f;
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.header-nav a {
  position: relative;
  padding: 8px 14px;
  font-size: 15px;
  font-weight: 600;
  color: #415448;
  border-radius: 999px;
  transition: all 0.2s;
}

.header-nav a:hover {
  color: var(--sw-green-700);
  background: var(--sw-green-50);
}

.header-nav a.active {
  color: var(--sw-green-700);
  background: var(--sw-green-100);
}

.header-search {
  flex: 1;
  max-width: 330px;
  margin-left: auto;
}

.header-search :deep(.el-input__wrapper) {
  border-radius: 999px 0 0 999px;
  box-shadow: 0 0 0 1px #e4e9e2 inset;
  padding-left: 16px;
}

.header-search :deep(.el-input-group__append) {
  border-radius: 0 999px 999px 0;
  background: var(--sw-green-700);
  color: #fff;
  box-shadow: none;
  border: none;
  padding: 0 16px;
}

.header-search :deep(.el-input-group__append .el-button) {
  color: #fff;
  font-size: 17px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.login-link {
  padding: 6px 10px;
  font-weight: 600;
  color: #415448;
}

.login-link:hover {
  color: var(--sw-green-700);
}

.register-btn {
  padding: 8px 18px;
  border-radius: 999px;
  background: var(--sw-green-700);
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  box-shadow: 0 6px 14px rgba(47, 125, 79, 0.24);
}

.register-btn:hover {
  background: var(--sw-green-600);
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 4px 10px 4px 4px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--sw-border);
  cursor: pointer;
  color: #415448;
}

.user-chip img {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  object-fit: cover;
}

.uname {
  max-width: 96px;
  font-weight: 700;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.site-main {
  flex: 1;
  min-width: 0;
}

.site-footer {
  margin-top: 56px;
  background: var(--sw-green-900);
  color: rgba(255, 255, 255, 0.78);
}

.footer-inner {
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 1.3fr;
  gap: 36px;
  padding-top: 44px;
  padding-bottom: 30px;
}

.footer-logo .brand-text strong {
  color: #fff;
}

.footer-logo .brand-text small {
  color: rgba(255, 255, 255, 0.5);
}

.footer-brand p {
  margin-top: 14px;
  font-size: 13px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.62);
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 9px;
  font-size: 13px;
}

.footer-col h4 {
  margin-bottom: 6px;
  font-size: 14px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 1px;
}

.footer-col a:hover {
  color: var(--sw-gold);
}

.footer-col span {
  color: rgba(255, 255, 255, 0.62);
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding-top: 16px;
  padding-bottom: 22px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 12px;
  color: rgba(255, 255, 255, 0.48);
}

.mobile-tabbar {
  display: none;
}

@media (max-width: 1024px) {
  .header-inner {
    gap: 16px;
  }
  .header-nav a {
    padding: 8px 10px;
  }
  .header-search {
    max-width: 260px;
  }
}

@media (max-width: 768px) {
  .mobile-only {
    display: block;
  }
  .desktop-only {
    display: none !important;
  }
  .header-inner {
    height: auto;
    flex-wrap: wrap;
    padding-top: 10px;
    padding-bottom: 10px;
    row-gap: 8px;
    column-gap: 8px;
  }
  .brand-logo {
    width: 34px;
    height: 34px;
    border-radius: 10px;
  }
  .brand-text strong {
    font-size: 18px;
  }
  .brand-text small {
    font-size: 8px;
  }
  .header-right {
    margin-left: auto;
  }
  .uname {
    display: none;
  }
  .user-chip {
    padding: 3px;
    border: none;
    background: transparent;
  }
  .header-search {
    order: 3;
    flex: 0 0 100%;
    max-width: none;
    margin: 0;
  }
  .header-search :deep(.el-input__wrapper) {
    padding-left: 13px;
  }
  .login-link {
    padding: 4px 6px;
    font-size: 14px;
  }
  .register-btn {
    padding: 6px 13px;
    font-size: 13px;
  }
  .site-footer {
    margin-top: 34px;
    padding-bottom: 68px;
  }
  .footer-inner {
    grid-template-columns: 1fr 1fr;
    gap: 22px;
    padding-top: 26px;
    padding-bottom: 18px;
  }
  .footer-brand {
    grid-column: 1 / -1;
  }
  .footer-col:last-child {
    grid-column: 1 / -1;
  }
  .footer-bottom {
    flex-direction: column;
    padding-bottom: 14px;
  }
  .mobile-tabbar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 80;
    display: flex;
    justify-content: space-around;
    align-items: center;
    height: 62px;
    padding-bottom: env(safe-area-inset-bottom);
    background: rgba(255, 255, 255, 0.96);
    backdrop-filter: blur(12px);
    border-top: 1px solid #e9e5db;
    box-shadow: 0 -4px 18px rgba(31, 81, 55, 0.07);
  }
  .tab-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
    font-size: 11px;
    color: #8a978e;
    height: 100%;
  }
  .tab-item.active {
    color: var(--sw-green-700);
    font-weight: 700;
  }
}
</style>
