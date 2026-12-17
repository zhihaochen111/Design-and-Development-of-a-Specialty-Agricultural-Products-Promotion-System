<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import { roleHome } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

const demos = [
  { role: '消费者', username: 'user1', password: '123456', desc: '逛好物 · 下意向单', icon: '🍊' },
  { role: '入驻农户', username: 'farmer1', password: '123456', desc: '商品 · 订单 · 统计', icon: '🌾' },
  { role: '平台管理员', username: 'admin', password: 'admin123', desc: '审核 · 内容 · 大屏', icon: '🛡' },
]

function fill(demo) {
  form.username = demo.username
  form.password = demo.password
  formRef.value?.clearValidate()
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const data = await http.post('/auth/login', { username: form.username.trim(), password: form.password })
    userStore.setLogin(data)
    ElMessage.success(`欢迎回来，${data.user.nickname || data.user.username}`)
    const redirect = route.query.redirect
    if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//') && redirect !== '/login') {
      router.replace(redirect)
    } else {
      router.replace(roleHome(data.user.role))
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <section class="auth-left desktop-only">
      <router-link to="/" class="brand brand-light">
        <img src="/favicon.svg" alt="山池优选" />
        <span><b>山池优选</b><small>SHANCHI SELECT</small></span>
      </router-link>
      <div class="auth-hero">
        <span class="hero-pill">SHANCHI · 乡村振兴</span>
        <h1>山池好物<br /><em>从田间到餐桌</em></h1>
        <p>一方水土，养一方好物。在这里，遇见山池地区的当季鲜果、清溪活鱼与农家手作，也看见每一位新农人的用心。</p>
        <div class="hero-points">
          <span>🌿 全程溯源</span>
          <span>🚚 产地直发</span>
          <span>🤝 助农增收</span>
        </div>
      </div>
      <div class="auth-quote">
        <div class="quote-mark">“</div>
        <p>把山池的好东西，卖给更多懂它的人。</p>
        <span>—— 山池优选 · 平台寄语</span>
      </div>
      <span class="deco deco-1"></span>
      <span class="deco deco-2"></span>
    </section>

    <section class="auth-right">
      <router-link to="/" class="brand mobile-brand">
        <img src="/favicon.svg" alt="山池优选" />
        <span><b>山池优选</b><small>SHANCHI SELECT</small></span>
      </router-link>
      <div class="auth-card">
        <div class="auth-title">
          <h2>欢迎回来</h2>
          <p>登录你的山池优选账号，继续发现山池好物。</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" :prefix-icon="User" placeholder="请输入用户名" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              :prefix-icon="Lock"
              placeholder="请输入密码"
              autocomplete="current-password"
            />
          </el-form-item>
          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>
        <div class="auth-switch">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>

        <div class="demo-box">
          <div class="demo-title"><span>演示账号</span><small>点击即可快速填充</small></div>
          <div class="demo-grid">
            <button v-for="d in demos" :key="d.username" type="button" class="demo-item" @click="fill(d)">
              <span class="demo-icon">{{ d.icon }}</span>
              <b>{{ d.role }}</b>
              <small>{{ d.username }} / {{ d.password }}</small>
            </button>
          </div>
        </div>
        <p class="auth-foot">登录即代表同意平台服务规范与隐私保护说明</p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr);
  background: #fbf7ef;
}

.auth-left {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 42px 56px 44px;
  color: #fff;
  background: radial-gradient(circle at 80% 15%, #438f62 0%, #1f5137 42%, #123625 100%);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.brand img {
  width: 42px;
  height: 42px;
  border-radius: 12px;
}

.brand span {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand b {
  font-size: 21px;
  font-weight: 800;
  letter-spacing: 2px;
}

.brand small {
  margin-top: 3px;
  font-size: 9px;
  letter-spacing: 2.5px;
  opacity: 0.65;
}

.brand-light b {
  color: #fff;
}

.auth-hero {
  position: relative;
  z-index: 2;
  margin: 40px 0;
}

.hero-pill {
  display: inline-block;
  padding: 5px 16px;
  border-radius: 999px;
  background: rgba(255, 209, 102, 0.15);
  color: #ffd98a;
  font-size: 12px;
  letter-spacing: 2px;
  font-weight: 700;
}

.auth-hero h1 {
  margin: 20px 0 18px;
  font-size: 56px;
  line-height: 1.28;
  font-weight: 800;
  letter-spacing: 3px;
}

.auth-hero h1 em {
  font-style: normal;
  color: #ffd166;
}

.auth-hero p {
  max-width: 480px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 15px;
  line-height: 2;
}

.hero-points {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 24px;
}

.hero-points span {
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.09);
  border: 1px solid rgba(255, 255, 255, 0.12);
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
}

.auth-quote {
  position: relative;
  z-index: 2;
  padding-left: 18px;
  border-left: 2px solid rgba(255, 209, 102, 0.7);
  max-width: 420px;
}

.auth-quote .quote-mark {
  display: none;
}

.auth-quote p {
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 1px;
  color: rgba(255, 255, 255, 0.92);
}

.auth-quote span {
  display: block;
  margin-top: 5px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.deco {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.deco-1 {
  width: 420px;
  height: 420px;
  right: -170px;
  top: -140px;
  border: 70px solid rgba(255, 255, 255, 0.045);
}

.deco-2 {
  width: 300px;
  height: 300px;
  left: -120px;
  bottom: -120px;
  background: rgba(255, 209, 102, 0.06);
}

.auth-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 32px;
  background: #fbf7ef;
  position: relative;
}

.mobile-brand {
  display: none;
  margin-bottom: 22px;
  color: var(--sc-green-800);
}

.auth-card {
  width: min(100%, 400px);
}

.auth-title h2 {
  font-size: 31px;
  font-weight: 800;
  letter-spacing: 1px;
  color: var(--sc-ink);
}

.auth-title p {
  margin: 6px 0 24px;
  color: var(--sc-muted);
  font-size: 14px;
}

.auth-card :deep(.el-form-item__label) {
  font-weight: 600;
  color: #4a5d50;
  padding-bottom: 4px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 4px;
  box-shadow: 0 10px 20px rgba(47, 125, 79, 0.22);
}

.auth-switch {
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: #89978d;
}

.auth-switch a {
  color: var(--sc-green-700);
  font-weight: 700;
  margin-left: 3px;
}

.demo-box {
  margin-top: 26px;
  padding: 14px 14px 12px;
  border-radius: 16px;
  background: #f1f7f2;
  border: 1px dashed #cfe2d5;
}

.demo-title {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10px;
}

.demo-title span {
  font-size: 13px;
  font-weight: 700;
  color: var(--sc-green-800);
}

.demo-title small {
  font-size: 11px;
  color: #94a398;
}

.demo-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.demo-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 9px 4px 8px;
  border-radius: 11px;
  border: 1px solid transparent;
  background: #fff;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.2s;
  min-width: 0;
}

.demo-item:hover {
  border-color: var(--sc-green-600);
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(31, 81, 55, 0.1);
}

.demo-icon {
  font-size: 21px;
}

.demo-item b {
  font-size: 12px;
  color: #34493b;
}

.demo-item small {
  font-size: 10px;
  color: #8c9b90;
  white-space: nowrap;
}

.auth-foot {
  margin-top: 16px;
  text-align: center;
  font-size: 11px;
  color: #a4afa6;
}

@media (max-width: 1024px) {
  .auth-left {
    padding: 36px 34px;
  }
  .auth-hero h1 {
    font-size: 44px;
  }
}

@media (max-width: 860px) {
  .auth-page {
    grid-template-columns: 1fr;
    background: linear-gradient(180deg, #eef6ef 0%, #fbf7ef 34%);
  }
  .auth-left {
    display: none;
  }
  .auth-right {
    justify-content: flex-start;
    padding: 26px 18px 36px;
    background: transparent;
    min-height: 100vh;
  }
  .mobile-brand {
    display: inline-flex;
    align-self: flex-start;
  }
  .auth-card {
    width: 100%;
    max-width: 420px;
    padding: 24px 18px;
    border-radius: 22px;
    background: #fff;
    box-shadow: 0 12px 34px rgba(31, 81, 55, 0.09);
  }
  .auth-title h2 {
    font-size: 26px;
  }
  .demo-title small {
    display: none;
  }
}
</style>
