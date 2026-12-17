<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import ImageUpload from '../../components/ImageUpload.vue'
import { dateText, roleText } from '../../utils/format'

const userStore = useUserStore()
const user = computed(() => userStore.user || {})

const infoRef = ref()
const savingInfo = ref(false)
const info = reactive({
  nickname: user.value.nickname || '',
  phone: user.value.phone || '',
  email: user.value.email || '',
  shopDesc: user.value.shopDesc || '',
  shopLogo: user.value.shopLogo || '',
  avatar: user.value.avatar || '',
})
const infoRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^[0-9+\-\s]{6,20}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

async function saveInfo() {
  if (!infoRef.value) return
  try {
    await infoRef.value.validate()
  } catch (e) {
    return
  }
  savingInfo.value = true
  try {
    const updated = await http.put('/auth/me', {
      nickname: info.nickname.trim(),
      phone: info.phone.trim(),
      email: info.email.trim(),
      shopDesc: info.shopDesc.trim(),
      shopLogo: info.shopLogo,
      avatar: info.avatar,
    })
    userStore.setUser(updated)
    ElMessage.success('店铺信息已保存')
  } finally {
    savingInfo.value = false
  }
}

const pwdRef = ref()
const savingPwd = ref(false)
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== pwd.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需为 6-32 位', trigger: 'blur' },
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' },
  ],
}

async function savePassword() {
  if (!pwdRef.value) return
  try {
    await pwdRef.value.validate()
  } catch (e) {
    return
  }
  savingPwd.value = true
  try {
    await http.put('/auth/password', { oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    ElMessage.success('密码修改成功，下次登录请使用新密码')
    pwdRef.value.resetFields()
  } finally {
    savingPwd.value = false
  }
}
</script>

<template>
  <div class="farmer-settings">
    <div class="page-head">
      <h1>店铺设置</h1>
      <p>完善店铺名称、Logo、简介与联系方式，让消费者更好地认识您的农场。</p>
    </div>

    <div class="panel">
      <h2 class="panel-title">🏡 店铺信息</h2>
      <div class="shop-summary">
        <img :src="user.shopLogo || '/assets/shops/shop-1.svg'" :alt="user.shopName" />
        <div>
          <b>{{ user.shopName }}</b>
          <p>主理人 {{ user.nickname }} · {{ roleText(user.role) }}</p>
          <p class="muted small">入驻时间：{{ dateText(user.updatedAt) }} · 店铺名称修改请联系平台管理员</p>
        </div>
      </div>

      <el-form ref="infoRef" :model="info" :rules="infoRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="店铺 Logo">
            <ImageUpload v-model="info.shopLogo" :limit="1" tip="建议上传 1:1 方形 Logo" />
          </el-form-item>
          <el-form-item label="主理人头像">
            <ImageUpload v-model="info.avatar" :limit="1" tip="会展示在留言、评价等位置" />
          </el-form-item>
        </div>
        <div class="form-grid">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="info.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="info.phone" placeholder="买家会在订单中看到这个电话" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="info.email" placeholder="请输入邮箱（选填）" />
          </el-form-item>
          <el-form-item label="店铺名称">
            <el-input :model-value="user.shopName" disabled />
          </el-form-item>
        </div>
        <el-form-item label="店铺简介">
          <el-input
            v-model="info.shopDesc"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="介绍一下您的农场、种养特色与经营理念"
          />
        </el-form-item>
        <el-button type="primary" round :loading="savingInfo" @click="saveInfo">保存店铺信息</el-button>
      </el-form>
    </div>

    <div class="panel">
      <h2 class="panel-title">🔒 修改登录密码</h2>
      <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-position="top">
        <div class="form-grid">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="pwd.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwd.newPassword" type="password" show-password placeholder="6-32 位新密码" />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirm">
            <el-input v-model="pwd.confirm" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
        </div>
        <el-button type="primary" round plain :loading="savingPwd" @click="savePassword">修改密码</el-button>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.farmer-settings {
  min-height: 60vh;
}

.page-head {
  margin-bottom: 16px;
}

.page-head h1 {
  font-size: 25px;
  font-weight: 800;
}

.page-head p {
  margin-top: 4px;
  font-size: 13px;
  color: #829187;
}

.panel {
  padding: 22px 24px;
  border-radius: 18px;
}

.shop-summary {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 14px;
  border-radius: 14px;
  background: #f7faf7;
  margin-bottom: 18px;
}

.shop-summary img {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  object-fit: cover;
}

.shop-summary b {
  font-size: 17px;
}

.shop-summary p {
  font-size: 13px;
  color: #556d5d;
  margin-top: 2px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
  align-items: start;
}

.panel :deep(.el-form-item__label) {
  font-weight: 600;
  color: #4a5d50;
}

@media (max-width: 768px) {
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .panel {
    padding: 16px 12px;
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
