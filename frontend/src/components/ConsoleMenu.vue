<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const props = defineProps({
  role: { type: String, default: 'farmer' },
})
const route = useRoute()

const menus = computed(() =>
  props.role === 'admin'
    ? [
        { path: '/admin/dashboard', label: '数据大屏', icon: 'DataAnalysis' },
        { path: '/admin/users', label: '用户管理', icon: 'User' },
        { path: '/admin/farmers', label: '农户审核', icon: 'UserFilled' },
        { path: '/admin/products', label: '商品审核', icon: 'Goods' },
        { path: '/admin/categories', label: '分类管理', icon: 'Menu' },
        { path: '/admin/banners', label: '轮播图管理', icon: 'Picture' },
        { path: '/admin/news', label: '资讯管理', icon: 'Document' },
        { path: '/admin/reviews', label: '评价审核', icon: 'ChatLineRound' },
        { path: '/admin/feedbacks', label: '意见反馈', icon: 'Message' },
      ]
    : [
        { path: '/farmer/dashboard', label: '数据统计', icon: 'DataAnalysis' },
        { path: '/farmer/products', label: '商品管理', icon: 'Goods' },
        { path: '/farmer/orders', label: '订单处理', icon: 'Tickets' },
        { path: '/farmer/messages', label: '留言中心', icon: 'ChatDotRound' },
        { path: '/farmer/notices', label: '店铺公告', icon: 'Bell' },
        { path: '/farmer/settings', label: '店铺设置', icon: 'Setting' },
      ]
)

const active = computed(() => {
  if (props.role === 'farmer' && route.path.startsWith('/farmer/products')) return '/farmer/products'
  return route.path
})
</script>

<template>
  <el-menu :default-active="active" router class="console-menu">
    <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
      <el-icon><component :is="m.icon" /></el-icon>
      <span>{{ m.label }}</span>
    </el-menu-item>
  </el-menu>
</template>

<style scoped>
.console-menu {
  --el-menu-bg-color: transparent;
  --el-menu-text-color: rgba(255, 255, 255, 0.72);
  --el-menu-active-color: #ffd98a;
  --el-menu-hover-bg-color: rgba(255, 255, 255, 0.08);
  --el-menu-item-height: 48px;
  border-right: none;
  background: transparent;
}

.console-menu :deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
  margin: 3px 0;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  padding-left: 18px !important;
}

.console-menu :deep(.el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 10px;
}

.console-menu :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}

.console-menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 217, 138, 0.16);
  color: #ffd98a;
  box-shadow: inset 3px 0 0 #ffd166;
}
</style>
