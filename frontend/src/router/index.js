import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { roleHome } from '../utils/format'

const routes = [
  {
    path: '/',
    component: () => import('../layouts/PublicLayout.vue'),
    children: [
      { path: '', name: 'home', component: () => import('../views/public/Home.vue'), meta: { title: '首页' } },
      { path: 'products', name: 'products', component: () => import('../views/public/ProductList.vue'), meta: { title: '汕尾好物' } },
      { path: 'products/:id', name: 'product-detail', component: () => import('../views/public/ProductDetail.vue'), meta: { title: '商品详情' } },
      { path: 'shops/:id', name: 'shop', component: () => import('../views/public/Shop.vue'), meta: { title: '农户店铺' } },
      { path: 'news', name: 'news', component: () => import('../views/public/NewsList.vue'), meta: { title: '助农资讯' } },
      { path: 'news/:id', name: 'news-detail', component: () => import('../views/public/NewsDetail.vue'), meta: { title: '资讯详情' } },
    ],
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/public/Login.vue'),
    meta: { title: '登录', guestOnly: true },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/public/Register.vue'),
    meta: { title: '注册', guestOnly: true },
  },
  {
    path: '/me',
    component: () => import('../layouts/UserCenterLayout.vue'),
    redirect: '/me/orders',
    meta: { title: '个人中心', requiresAuth: true, roles: ['CONSUMER'] },
    children: [
      { path: 'orders', name: 'me-orders', component: () => import('../views/consumer/OrdersPanel.vue'), meta: { title: '我的订单' } },
      { path: 'favorites', name: 'me-favorites', component: () => import('../views/consumer/FavoritesPanel.vue'), meta: { title: '我的收藏' } },
      { path: 'messages', name: 'me-messages', component: () => import('../views/consumer/MessagesPanel.vue'), meta: { title: '我的留言' } },
      { path: 'reviews', name: 'me-reviews', component: () => import('../views/consumer/ReviewsPanel.vue'), meta: { title: '我的评价' } },
      { path: 'addresses', name: 'me-addresses', component: () => import('../views/consumer/AddressesPanel.vue'), meta: { title: '收货地址' } },
      { path: 'profile', name: 'me-profile', component: () => import('../views/consumer/ProfilePanel.vue'), meta: { title: '个人信息' } },
      { path: 'feedback', name: 'me-feedback', component: () => import('../views/consumer/FeedbackPanel.vue'), meta: { title: '意见反馈' } },
      { path: 'apply', name: 'me-apply', component: () => import('../views/consumer/ApplyPanel.vue'), meta: { title: '农户入驻' } },
    ],
  },
  {
    path: '/farmer',
    component: () => import('../layouts/ConsoleLayout.vue'),
    redirect: '/farmer/dashboard',
    meta: { title: '商家中心', requiresAuth: true, roles: ['FARMER'] },
    children: [
      { path: 'dashboard', name: 'farmer-dashboard', component: () => import('../views/farmer/Dashboard.vue'), meta: { title: '数据统计' } },
      { path: 'products', name: 'farmer-products', component: () => import('../views/farmer/Products.vue'), meta: { title: '商品管理' } },
      { path: 'products/new', name: 'farmer-product-new', component: () => import('../views/farmer/ProductForm.vue'), meta: { title: '发布农产品' } },
      { path: 'products/:id/edit', name: 'farmer-product-edit', component: () => import('../views/farmer/ProductForm.vue'), meta: { title: '编辑农产品' } },
      { path: 'orders', name: 'farmer-orders', component: () => import('../views/farmer/Orders.vue'), meta: { title: '订单处理' } },
      { path: 'messages', name: 'farmer-messages', component: () => import('../views/farmer/Messages.vue'), meta: { title: '留言中心' } },
      { path: 'notices', name: 'farmer-notices', component: () => import('../views/farmer/Notices.vue'), meta: { title: '店铺公告' } },
      { path: 'settings', name: 'farmer-settings', component: () => import('../views/farmer/Settings.vue'), meta: { title: '店铺设置' } },
    ],
  },
  {
    path: '/admin',
    component: () => import('../layouts/ConsoleLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { title: '管理后台', requiresAuth: true, roles: ['ADMIN'] },
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { title: '数据大屏' } },
      { path: 'users', name: 'admin-users', component: () => import('../views/admin/Users.vue'), meta: { title: '用户管理' } },
      { path: 'farmers', name: 'admin-farmers', component: () => import('../views/admin/Farmers.vue'), meta: { title: '农户审核' } },
      { path: 'products', name: 'admin-products', component: () => import('../views/admin/Products.vue'), meta: { title: '商品审核' } },
      { path: 'categories', name: 'admin-categories', component: () => import('../views/admin/Categories.vue'), meta: { title: '分类管理' } },
      { path: 'banners', name: 'admin-banners', component: () => import('../views/admin/Banners.vue'), meta: { title: '轮播图管理' } },
      { path: 'news', name: 'admin-news', component: () => import('../views/admin/News.vue'), meta: { title: '资讯管理' } },
      { path: 'reviews', name: 'admin-reviews', component: () => import('../views/admin/Reviews.vue'), meta: { title: '评价审核' } },
      { path: 'feedbacks', name: 'admin-feedbacks', component: () => import('../views/admin/Feedbacks.vue'), meta: { title: '意见反馈' } },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) return savedPosition
    if (to.hash) return { el: to.hash, behavior: 'smooth', top: 90 }
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const store = useUserStore()

  if (store.isLogin && !store.user) {
    try {
      await store.fetchMe()
    } catch (e) {
      store.logout()
    }
  }

  if (to.meta.requiresAuth && !store.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.meta.roles && store.isLogin && !to.meta.roles.includes(store.role)) {
    ElMessage.warning('当前账号无权访问该页面')
    return roleHome(store.role)
  }

  if (to.meta.guestOnly && store.isLogin) {
    return roleHome(store.role)
  }

  return true
})

router.afterEach((to) => {
  const base = '汕尾优选'
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base
})

export default router
