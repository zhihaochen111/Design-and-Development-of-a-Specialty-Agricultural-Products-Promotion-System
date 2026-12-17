<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const summary = ref(null)

const navs = [
  { to: '/me/orders', label: '我的订单', icon: 'Tickets' },
  { to: '/me/favorites', label: '我的收藏', icon: 'Star' },
  { to: '/me/messages', label: '我的留言', icon: 'ChatDotRound' },
  { to: '/me/reviews', label: '我的评价', icon: 'ChatLineRound' },
  { to: '/me/addresses', label: '收货地址', icon: 'Location' },
  { to: '/me/profile', label: '个人信息', icon: 'User' },
  { to: '/me/feedback', label: '意见反馈', icon: 'EditPen' },
  { to: '/me/apply', label: '农户入驻', icon: 'Shop' },
]

async function loadSummary() {
  try {
    summary.value = await http.get('/user/summary')
  } catch (e) {
    summary.value = null
  }
}

onMounted(loadSummary)
</script>

<template>
  <div class="user-center page-wrap">
    <header class="uc-head">
      <div>
        <div class="kicker">MY SHANWEI</div>
        <h1>{{ route.meta.title || '个人中心' }}</h1>
        <p>管理我的订单、收藏与评价，记录每一次汕尾好物的相遇。</p>
      </div>
      <div class="uc-user-card">
        <img :src="userStore.user?.avatar || '/assets/avatars/avatar-default.svg'" alt="头像" />
        <div class="uc-user-info">
          <b>{{ userStore.displayName }}</b>
          <span>@{{ userStore.user?.username }}</span>
          <div v-if="summary" class="uc-mini-stats">
            <span>订单 {{ summary.ordersTotal }}</span>
            <span>收藏 {{ summary.favorites }}</span>
            <span>留言 {{ summary.messages }}</span>
          </div>
        </div>
      </div>
    </header>

    <div class="uc-layout">
      <aside class="uc-nav card">
        <div class="nav-title">我的中心</div>
        <router-link v-for="item in navs" :key="item.to" :to="item.to" class="nav-item" active-class="active">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
        <div class="nav-cta">
          <b>把好物分享给更多人？</b>
          <p>汕尾的新农人，欢迎申请入驻平台。</p>
          <router-link to="/me/apply">了解农户入驻 →</router-link>
        </div>
      </aside>
      <section class="uc-content">
        <router-view />
      </section>
    </div>
  </div>
</template>

<style scoped>
.user-center {
  padding-top: 28px;
  min-height: 60vh;
}

.uc-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 22px;
}

.uc-head .kicker {
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--sw-green-700);
}

.uc-head h1 {
  margin: 3px 0 4px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 1px;
}

.uc-head p {
  font-size: 13px;
  color: var(--sw-muted);
}

.uc-user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 18px 10px 10px;
  border-radius: 18px;
  background: #fff;
  box-shadow: var(--sw-shadow-soft);
  flex-shrink: 0;
}

.uc-user-card img {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
}

.uc-user-info {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.uc-user-info b {
  font-size: 15px;
}

.uc-user-info > span {
  font-size: 11px;
  color: #9ba79e;
}

.uc-mini-stats {
  display: flex;
  gap: 9px;
  margin-top: 3px;
  font-size: 11px;
  color: var(--sw-green-700);
}

.uc-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.uc-nav {
  position: sticky;
  top: 94px;
  padding: 14px 10px;
  border-radius: 20px;
}

.nav-title {
  padding: 6px 12px 10px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 1px;
  color: #9aa79d;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 13px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #4c6153;
  transition: all 0.2s;
  margin-bottom: 2px;
}

.nav-item:hover {
  background: var(--sw-green-50);
  color: var(--sw-green-700);
}

.nav-item.active {
  background: var(--sw-green-700);
  color: #fff;
  box-shadow: 0 8px 16px rgba(47, 125, 79, 0.22);
}

.nav-item .el-icon {
  font-size: 17px;
}

.nav-cta {
  margin-top: 10px;
  padding: 14px 12px;
  border-radius: 14px;
  background: linear-gradient(160deg, #f1f8f2, #e7f2ea);
  font-size: 12px;
}

.nav-cta b {
  color: var(--sw-green-800);
  font-size: 13px;
}

.nav-cta p {
  margin: 4px 0 7px;
  color: #7b8d80;
  line-height: 1.6;
}

.nav-cta a {
  color: var(--sw-green-700);
  font-weight: 700;
}

.uc-content {
  min-width: 0;
}

@media (max-width: 960px) {
  .uc-layout {
    grid-template-columns: 1fr;
    gap: 14px;
  }
  .uc-nav {
    position: static;
    display: flex;
    overflow-x: auto;
    gap: 4px;
    padding: 8px;
    border-radius: 16px;
  }
  .nav-title,
  .nav-cta {
    display: none;
  }
  .nav-item {
    white-space: nowrap;
    padding: 8px 12px;
    margin: 0;
    font-size: 13px;
    border-radius: 999px;
    flex-shrink: 0;
  }
  .nav-item .el-icon {
    display: none;
  }
}

@media (max-width: 640px) {
  .user-center {
    padding-top: 14px;
  }
  .uc-head {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    margin-bottom: 14px;
  }
  .uc-head h1 {
    font-size: 24px;
  }
  .uc-head p {
    display: none;
  }
  .uc-user-card {
    padding: 8px 12px 8px 8px;
  }
  .uc-user-card img {
    width: 44px;
    height: 44px;
  }
  .uc-user-card .uc-mini-stats {
    display: none;
  }
}
</style>
