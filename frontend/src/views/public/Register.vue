<script setup>
import { computed, nextTick, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const role = ref('CONSUMER')
const isFarmer = computed(() => role.value === 'FARMER')

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirm: '',
  shopName: '',
  applyReason: '',
})

const validateConfirm = (rule, value, callback) => {
  if (value !== form.password) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const rules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需为 3-20 位', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^[0-9+\-\s]{6,20}$/, message: '手机号格式不正确', trigger: 'blur' }],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' },
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' },
  ],
  ...(isFarmer.value
    ? {
        shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
        applyReason: [{ required: true, message: '请填写入驻申请理由', trigger: 'blur' }],
      }
    : {}),
}))

function switchRole(value) {
  role.value = value
  nextTick(() => formRef.value?.clearValidate())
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
    const payload = {
      username: form.username.trim(),
      password: form.password,
      nickname: form.nickname.trim(),
      phone: form.phone.trim() || undefined,
      role: role.value,
    }
    if (isFarmer.value) {
      payload.shopName = form.shopName.trim()
      payload.applyReason = form.applyReason.trim()
    }
    const data = await http.post('/auth/register', payload)
    userStore.setLogin(data)
    if (isFarmer.value) {
      ElMessage.success('入驻申请已提交，请等待平台管理员审核')
      router.replace('/me/apply')
    } else {
      ElMessage.success('注册成功，欢迎加入汕尾优选')
      router.replace('/')
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <div class="register-bg"></div>
    <header class="register-top">
      <router-link to="/" class="brand">
        <img src="/favicon.svg" alt="汕尾优选" />
        <span><b>汕尾优选</b><small>SHANWEI SELECT</small></span>
      </router-link>
      <span class="top-tip">已有账号？<router-link to="/login">立即登录</router-link></span>
    </header>

    <main class="register-main">
      <div class="register-intro">
        <span class="kicker">JOIN SHANWEI</span>
        <h1>加入汕尾优选</h1>
        <p>成为消费者，逛遍汕尾的好物；或申请入驻，把自家种养的好东西分享给更多人。</p>
      </div>

      <div class="register-card">
        <div class="role-switch">
          <button type="button" :class="{ active: !isFarmer }" @click="switchRole('CONSUMER')">
            <span>🍊</span>
            <div><b>消费者注册</b><small>浏览 · 采购意向 · 评价</small></div>
          </button>
          <button type="button" :class="{ active: isFarmer }" @click="switchRole('FARMER')">
            <span>🌾</span>
            <div><b>农户入驻申请</b><small>发布商品 · 订单处理 · 数据统计</small></div>
          </button>
        </div>

        <div v-if="isFarmer" class="farmer-note">
          🌱 提交后由平台管理员审核资质，通过后即可进入商家中心发布农产品；审核期间仍可正常浏览平台。
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <div class="form-grid">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" size="large" placeholder="3-20 位，登录时使用" />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" size="large" placeholder="在平台上展示的名字" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" size="large" placeholder="方便商家联系您（选填）" />
            </el-form-item>
            <el-form-item label="设置密码" prop="password">
              <el-input v-model="form.password" size="large" type="password" show-password placeholder="6-32 位密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirm">
              <el-input v-model="form.confirm" size="large" type="password" show-password placeholder="再次输入密码" />
            </el-form-item>
          </div>

          <template v-if="isFarmer">
            <div class="divider-title"><span>入驻申请信息</span></div>
            <el-form-item label="店铺名称" prop="shopName">
              <el-input v-model="form.shopName" size="large" placeholder="例如：汕尾新农人家庭农场" />
            </el-form-item>
            <el-form-item label="入驻申请理由" prop="applyReason">
              <el-input
                v-model="form.applyReason"
                type="textarea"
                :rows="3"
                maxlength="300"
                show-word-limit
                placeholder="介绍一下你的农产品、种植 / 养殖规模、资质情况等，方便管理员审核"
              />
            </el-form-item>
          </template>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="submit">
            {{ isFarmer ? '提交入驻申请' : '注册并登录' }}
          </el-button>
        </el-form>

        <p class="register-foot">注册即表示同意平台服务规范，农户入驻需经平台管理员人工审核。</p>
        <div class="login-link">已有账号？<router-link to="/login">返回登录</router-link></div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.register-page {
  position: relative;
  min-height: 100vh;
  background: #f6f3ec;
  overflow: hidden;
  padding-bottom: 40px;
}

.register-bg {
  position: absolute;
  inset: 0 0 auto 0;
  height: 380px;
  background: radial-gradient(circle at 85% 10%, #3f8f60 0%, #1f5137 44%, #163f2c 100%);
  z-index: 0;
}

.register-bg::after {
  content: '';
  position: absolute;
  right: 8%;
  top: -160px;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 70px solid rgba(255, 255, 255, 0.05);
}

.register-top {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1120px;
  margin: 0 auto;
  padding: 24px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.brand img {
  width: 40px;
  height: 40px;
  border-radius: 12px;
}

.brand span {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand b {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 2px;
  color: #fff;
}

.brand small {
  font-size: 9px;
  letter-spacing: 2.5px;
  color: rgba(255, 255, 255, 0.55);
  margin-top: 3px;
}

.top-tip {
  color: rgba(255, 255, 255, 0.75);
  font-size: 13px;
}

.top-tip a {
  color: #ffd98a;
  font-weight: 700;
  margin-left: 4px;
}

.register-main {
  position: relative;
  z-index: 1;
  max-width: 760px;
  margin: 0 auto;
  padding: 0 20px;
}

.register-intro {
  padding: 16px 6px 26px;
  color: #fff;
}

.register-intro .kicker {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 3px;
  color: #ffd98a;
}

.register-intro h1 {
  margin: 6px 0 8px;
  font-size: 35px;
  font-weight: 800;
  letter-spacing: 2px;
}

.register-intro p {
  max-width: 560px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.72);
}

.register-card {
  background: #fff;
  border-radius: 24px;
  padding: 26px 30px 24px;
  box-shadow: 0 22px 55px rgba(22, 63, 44, 0.16);
}

.role-switch {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  padding: 5px;
  border-radius: 16px;
  background: #f3f6f0;
  margin-bottom: 18px;
}

.role-switch button {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: none;
  border-radius: 12px;
  background: transparent;
  cursor: pointer;
  text-align: left;
  font-family: inherit;
  transition: all 0.2s;
  color: #46594c;
}

.role-switch button > span {
  font-size: 25px;
}

.role-switch button b {
  display: block;
  font-size: 14px;
}

.role-switch button small {
  font-size: 11px;
  color: #94a297;
  display: block;
  line-height: 1.4;
}

.role-switch button.active {
  background: #fff;
  box-shadow: 0 5px 14px rgba(31, 81, 55, 0.1);
  color: var(--sw-green-800);
}

.farmer-note {
  margin-bottom: 16px;
  padding: 10px 14px;
  border-radius: 12px;
  background: #f2f9f4;
  border: 1px dashed #cbe3d2;
  color: #3f6e52;
  font-size: 12px;
  line-height: 1.7;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.register-card :deep(.el-form-item__label) {
  font-weight: 600;
  color: #4a5d50;
  padding-bottom: 2px;
  margin-bottom: 0;
}

.register-card :deep(.el-form-item) {
  margin-bottom: 16px;
}

.divider-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 2px 0 16px;
  font-size: 13px;
  font-weight: 700;
  color: var(--sw-green-800);
}

.divider-title::before,
.divider-title::after {
  content: '';
  height: 1px;
  background: #e9e5da;
  flex: 1;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 2px;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 2px;
  box-shadow: 0 10px 20px rgba(47, 125, 79, 0.22);
}

.register-foot {
  margin-top: 14px;
  text-align: center;
  font-size: 11px;
  color: #a0aca2;
}

.login-link {
  margin-top: 8px;
  text-align: center;
  font-size: 13px;
  color: #89978d;
}

.login-link a {
  color: var(--sw-green-700);
  font-weight: 700;
}

@media (max-width: 640px) {
  .register-bg {
    height: 260px;
  }
  .register-top {
    padding: 16px 14px;
  }
  .brand img {
    width: 34px;
    height: 34px;
  }
  .brand b {
    font-size: 18px;
  }
  .register-main {
    padding: 0 12px;
  }
  .register-intro {
    padding: 12px 6px 18px;
  }
  .register-intro h1 {
    font-size: 26px;
  }
  .register-intro p {
    font-size: 13px;
  }
  .register-card {
    padding: 18px 14px 18px;
    border-radius: 20px;
  }
  .role-switch button {
    padding: 9px 8px;
    gap: 4px;
    flex-direction: column;
    text-align: center;
  }
  .role-switch button > span {
    font-size: 21px;
  }
  .role-switch button b {
    font-size: 13px;
  }
  .role-switch button small {
    display: none;
  }
  .form-grid {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
