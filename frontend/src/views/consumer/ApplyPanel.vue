<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import { dateText, farmStatusMap } from '../../utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const submitting = ref(false)
const refreshing = ref(false)
const formRef = ref()
const form = reactive({ shopName: '', shopDesc: '', applyReason: '', phone: '' })

const user = computed(() => userStore.user || {})
const farmStatus = computed(() => user.value.farmStatus || 'NONE')
const isApproved = computed(() => user.value.role === 'FARMER' || farmStatus.value === 'APPROVED')
const canApply = computed(() => !isApproved.value && farmStatus.value !== 'PENDING')

const rules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  applyReason: [{ required: true, message: '请填写入驻申请理由', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^[0-9+\-\s]{6,20}$/, message: '联系电话格式不正确', trigger: 'blur' },
  ],
}

function prefill() {
  const u = userStore.user
  if (!u) return
  form.shopName = u.shopName || ''
  form.shopDesc = u.shopDesc || ''
  form.applyReason = u.applyReason || ''
  form.phone = u.phone || ''
}

async function load() {
  loading.value = true
  try {
    await userStore.fetchMe()
    prefill()
  } catch (e) {
    prefill()
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const updated = await http.post('/auth/farmer-apply', {
      shopName: form.shopName.trim(),
      shopDesc: form.shopDesc.trim(),
      applyReason: form.applyReason.trim(),
      phone: form.phone.trim(),
    })
    userStore.setUser(updated)
    ElMessage.success('入驻申请已提交，请等待平台管理员审核')
  } finally {
    submitting.value = false
  }
}

async function refresh() {
  refreshing.value = true
  try {
    await userStore.fetchMe()
    prefill()
    if (isApproved.value) ElMessage.success('恭喜，您的入驻申请已通过审核！')
    else ElMessage.info('审核仍在进行中，请耐心等待')
  } finally {
    refreshing.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="apply-wrap">
    <!-- 已通过 -->
    <div v-if="isApproved" class="panel status-card approved">
      <div class="status-icon">🌿</div>
      <h2>恭喜，您已成为山池优选入驻农户</h2>
      <p>店铺「{{ user.shopName }}」已通过平台资质审核，现在可以进入商家中心发布农产品、处理采购意向并查看店铺数据。</p>
      <el-button type="primary" round size="large" @click="router.push('/farmer/dashboard')">进入商家中心</el-button>
    </div>

    <!-- 审核中 -->
    <div v-else-if="farmStatus === 'PENDING'" class="panel status-card pending">
      <div class="status-icon">⏳</div>
      <h2>入驻申请审核中</h2>
      <p>平台管理员会在 1—2 个工作日内完成资质审核，请耐心等待。审核通过后即可发布农产品。</p>
      <div class="apply-summary">
        <div><span>申请店铺</span><b>{{ user.shopName || '—' }}</b></div>
        <div><span>联系电话</span><b>{{ user.phone || '—' }}</b></div>
        <div class="wide"><span>申请理由</span><b>{{ user.applyReason || '—' }}</b></div>
        <div><span>当前状态</span><el-tag type="warning" round effect="light">{{ farmStatusMap[farmStatus]?.text || '审核中' }}</el-tag></div>
        <div><span>提交时间</span><b>{{ dateText(user.updatedAt) }}</b></div>
      </div>
      <el-button type="primary" round :loading="refreshing" @click="refresh">刷新审核状态</el-button>
    </div>

    <!-- 未申请 / 被驳回 -->
    <div v-else-if="canApply" class="panel">
      <h2 class="panel-title">🌱 申请成为入驻农户</h2>
      <p class="panel-sub">把自家的山池好物搬上平台，让更多人看到您的用心。</p>

      <el-alert
        v-if="farmStatus === 'REJECTED'"
        type="warning"
        :closable="false"
        show-icon
        title="上次入驻申请未通过审核"
        :description="user.auditRemark ? `审核意见：${user.auditRemark} 请补充完善材料后重新提交。` : '请补充完善材料后重新提交。'"
        class="reject-alert"
      />

      <div class="benefit-grid">
        <div><span>🛍</span><b>发布农产品</b><small>图文展示，多图上传</small></div>
        <div><span>📦</span><b>订单处理</b><small>接单 / 拒绝采购意向</small></div>
        <div><span>📈</span><b>数据统计</b><small>浏览量、订单成交量</small></div>
        <div><span>💬</span><b>留言互动</b><small>回复咨询与买家评价</small></div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="店铺名称" prop="shopName">
            <el-input v-model="form.shopName" size="large" placeholder="例如：山池新农人家庭农场" />
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" size="large" placeholder="方便平台与您联系" />
          </el-form-item>
        </div>
        <el-form-item label="店铺简介（选填）">
          <el-input v-model="form.shopDesc" size="large" maxlength="200" show-word-limit placeholder="介绍一下您的农场、种植 / 养殖特色" />
        </el-form-item>
        <el-form-item label="入驻申请理由" prop="applyReason">
          <el-input
            v-model="form.applyReason"
            type="textarea"
            :rows="4"
            maxlength="300"
            show-word-limit
            placeholder="请介绍您的农产品、种植 / 养殖规模、相关资质等，方便管理员审核"
          />
        </el-form-item>
        <el-button type="primary" round size="large" :loading="submitting" @click="submit">提交入驻申请</el-button>
        <p class="apply-tip">提交后由平台管理员审核农户资质；审核期间仍可正常浏览和购买。</p>
      </el-form>
    </div>

    <div v-else class="panel status-card">
      <h2>当前入驻状态：{{ farmStatusMap[farmStatus]?.text || farmStatus }}</h2>
      <p>如有疑问，请联系平台客服。</p>
    </div>
  </div>
</template>

<style scoped>
.panel-sub {
  margin: -8px 0 18px;
  font-size: 13px;
  color: #8a978e;
}

.status-card {
  text-align: center;
  padding: 42px 24px 36px;
}

.status-card .status-icon {
  font-size: 52px;
  margin-bottom: 6px;
}

.status-card h2 {
  font-size: 23px;
  font-weight: 800;
  margin-bottom: 8px;
}

.status-card > p {
  max-width: 540px;
  margin: 0 auto 20px;
  font-size: 14px;
  line-height: 1.9;
  color: #74867a;
}

.apply-summary {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  text-align: left;
  margin: 0 auto 22px;
  max-width: 620px;
}

.apply-summary > div {
  background: #f8faf6;
  border: 1px solid #eef2e9;
  border-radius: 12px;
  padding: 10px 13px;
}

.apply-summary .wide {
  grid-column: 1 / -1;
}

.apply-summary span {
  display: block;
  font-size: 11px;
  color: #94a197;
  margin-bottom: 2px;
}

.apply-summary b {
  font-size: 13px;
  font-weight: 600;
  color: #34493b;
  line-height: 1.7;
}

.benefit-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 22px;
}

.benefit-grid > div {
  padding: 13px 10px;
  border-radius: 13px;
  background: #f7faf7;
  border: 1px solid #edf2ec;
  text-align: center;
}

.benefit-grid span {
  display: block;
  font-size: 23px;
  margin-bottom: 3px;
}

.benefit-grid b {
  display: block;
  font-size: 13px;
  color: #33493b;
}

.benefit-grid small {
  display: block;
  margin-top: 2px;
  font-size: 11px;
  color: #8c9b90;
}

.reject-alert {
  margin-bottom: 16px;
  border-radius: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.apply-tip {
  margin-top: 9px;
  font-size: 12px;
  color: #96a399;
}

@media (max-width: 640px) {
  .status-card {
    padding: 28px 14px 26px;
  }
  .status-card h2 {
    font-size: 19px;
  }
  .apply-summary {
    grid-template-columns: 1fr;
  }
  .benefit-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
