<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import ImageUpload from '../../components/ImageUpload.vue'
import { dateText, roleText } from '../../utils/format'

const userStore = useUserStore()
const user = computed(() => userStore.user || {})

const profileRef = ref()
const savingProfile = ref(false)
const profile = reactive({
  nickname: user.value.nickname || '',
  phone: user.value.phone || '',
  email: user.value.email || '',
  avatar: user.value.avatar || '',
})
const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ pattern: /^[0-9+\-\s]{6,20}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

async function saveProfile() {
  if (!profileRef.value) return
  try {
    await profileRef.value.validate()
  } catch (e) {
    return
  }
  savingProfile.value = true
  try {
    const updated = await http.put('/auth/me', {
      nickname: profile.nickname.trim(),
      phone: profile.phone.trim(),
      email: profile.email.trim(),
      avatar: profile.avatar,
    })
    userStore.setUser(updated)
    ElMessage.success('个人信息已保存')
  } finally {
    savingProfile.value = false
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
  <div>
    <div class="panel">
      <h2 class="panel-title">👤 基本信息</h2>
      <div class="profile-top">
        <div class="avatar-box">
          <ImageUpload v-model="profile.avatar" :limit="1" tip="建议上传 1:1 方形头像，小于 10MB" />
        </div>
        <div class="account-info">
          <p><span>用户名</span><b>{{ user.username }}</b></p>
          <p><span>账号角色</span><el-tag size="small" round>{{ roleText(user.role) }}</el-tag></p>
          <p><span>注册时间</span><b>{{ dateText(user.createdAt) }}</b></p>
          <p v-if="user.farmStatus && user.farmStatus !== 'NONE' && user.farmStatus !== 'APPROVED'">
            <span>入驻申请</span>
            <router-link to="/me/apply" class="apply-link">查看审核状态 →</router-link>
          </p>
        </div>
      </div>

      <el-form ref="profileRef" :model="profile" :rules="profileRules" label-position="top" class="profile-form">
        <div class="form-grid">
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="profile.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="profile.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="profile.email" placeholder="请输入邮箱（选填）" />
          </el-form-item>
          <el-form-item label="用户名">
            <el-input :model-value="user.username" disabled />
          </el-form-item>
        </div>
        <el-button type="primary" round :loading="savingProfile" @click="saveProfile">保存修改</el-button>
      </el-form>
    </div>

    <div class="panel">
      <h2 class="panel-title">🔒 修改密码</h2>
      <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-position="top" class="pwd-form">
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
        <p class="pwd-tip">修改成功后，下次登录请使用新密码。</p>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.panel {
  padding: 22px 24px;
}

.profile-top {
  display: flex;
  align-items: center;
  gap: 28px;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px dashed #ebe5d8;
}

.avatar-box {
  width: 116px;
  flex-shrink: 0;
}

.account-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
}

.account-info p {
  display: flex;
  align-items: center;
  gap: 10px;
}

.account-info p > span {
  width: 64px;
  color: #94a197;
}

.account-info b {
  font-weight: 600;
  color: #374e3f;
}

.apply-link {
  color: var(--sc-green-700);
  font-weight: 700;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.profile-form :deep(.el-form-item__label),
.pwd-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #4a5d50;
}

.pwd-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #99a69c;
}

@media (max-width: 640px) {
  .panel {
    padding: 16px 12px;
  }
  .profile-top {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
