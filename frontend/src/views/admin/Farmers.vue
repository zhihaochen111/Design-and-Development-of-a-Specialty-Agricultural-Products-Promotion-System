<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, farmStatusMap } from '../../utils/format'

const route = useRoute()
const tabs = [
  { label: '全部', value: '' },
  { label: '待审核', value: 'PENDING' },
  { label: '已通过', value: 'APPROVED' },
  { label: '已驳回', value: 'REJECTED' },
]
const farmStatus = ref(typeof route.query.farmStatus === 'string' ? route.query.farmStatus : '')
const keywordInput = ref('')
const keyword = ref('')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/farmers', {
      params: {
        page: page.value,
        size,
        farmStatus: farmStatus.value || undefined,
        keyword: keyword.value || undefined,
      },
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changeTab(value) {
  if (farmStatus.value === value) return
  farmStatus.value = value
  page.value = 1
  load()
}

function doSearch() {
  keyword.value = keywordInput.value.trim()
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const auditDialog = ref(false)
const auditTarget = ref(null)
const auditSubmitting = ref(false)
const auditForm = reactive({ status: 'APPROVED', remark: '' })

function openAudit(user, status) {
  auditTarget.value = user
  auditForm.status = status
  auditForm.remark = ''
  auditDialog.value = true
}

async function submitAudit() {
  if (auditForm.status === 'REJECTED' && !auditForm.remark.trim()) {
    ElMessage.warning('驳回申请时请填写审核意见，方便农户修改后重新提交')
    return
  }
  auditSubmitting.value = true
  try {
    await http.put(`/admin/farmers/${auditTarget.value.id}/audit`, {
      status: auditForm.status,
      remark: auditForm.remark.trim() || undefined,
    })
    auditDialog.value = false
    ElMessage.success(auditForm.status === 'APPROVED' ? '已通过农户入驻申请，对方可进入商家中心' : '已驳回入驻申请')
    load()
  } finally {
    auditSubmitting.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-farmers">
    <div class="page-head">
      <div>
        <h1>农户资质审核</h1>
        <p>审核提交入驻申请的汕尾农户，通过后对方即可成为入驻农户并发布农产品。</p>
      </div>
    </div>

    <div class="panel filter-panel">
      <div class="filter-row">
        <div class="tabs">
          <button
            v-for="t in tabs"
            :key="t.value"
            type="button"
            class="tab"
            :class="{ active: farmStatus === t.value }"
            @click="changeTab(t.value)"
          >
            {{ t.label }}
          </button>
        </div>
        <div class="search-box">
          <el-input v-model="keywordInput" placeholder="搜索昵称 / 用户名 / 店铺名" clearable @keyup.enter="doSearch" @clear="doSearch">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button @click="doSearch">查询</el-button>
        </div>
      </div>
    </div>

    <div v-loading="loading" class="farmer-list">
      <template v-if="list.length">
        <article v-for="u in list" :key="u.id" class="panel farmer-card">
          <div class="farmer-top">
            <div class="person">
              <img :src="u.avatar || '/assets/avatars/avatar-default.svg'" :alt="u.nickname" />
              <div>
                <b>{{ u.nickname }}</b>
                <span>@{{ u.username }} · {{ u.phone || '未填写手机号' }} · 申请于 {{ dateText(u.updatedAt) }}</span>
              </div>
            </div>
            <el-tag :type="farmStatusMap[u.farmStatus]?.type || 'info'" round effect="light">
              {{ farmStatusMap[u.farmStatus]?.text || u.farmStatus }}
            </el-tag>
          </div>

          <div class="shop-line">
            <span class="shop-tag">🏡 申请店铺</span>
            <b>{{ u.shopName || '未填写店铺名称' }}</b>
          </div>
          <div class="info-grid">
            <div>
              <span>申请理由</span>
              <p>{{ u.applyReason || '—' }}</p>
            </div>
            <div>
              <span>店铺简介</span>
              <p>{{ u.shopDesc || '—' }}</p>
            </div>
          </div>
          <div v-if="u.auditRemark" class="audit-remark">审核备注：{{ u.auditRemark }}</div>
          <div class="farmer-foot">
            <span class="foot-tip">
              <template v-if="u.farmStatus === 'PENDING'">请核实申请信息，选择通过或驳回。</template>
              <template v-else-if="u.farmStatus === 'APPROVED'">已通过资质审核，可正常发布农产品。</template>
              <template v-else>已驳回，等待农户修改材料后重新提交。</template>
            </span>
            <div v-if="u.farmStatus === 'PENDING'" class="foot-actions">
              <el-button round @click="openAudit(u, 'REJECTED')">驳回申请</el-button>
              <el-button type="primary" round @click="openAudit(u, 'APPROVED')">通过审核</el-button>
            </div>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="panel">
        <EmptyBox icon="🧑‍🌾" text="当前没有符合条件的农户入驻申请" />
      </div>
    </div>

    <div v-if="total > size" class="pagination-wrap">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="onPageChange"
      />
    </div>

    <el-dialog v-model="auditDialog" :title="auditForm.status === 'APPROVED' ? '通过入驻申请' : '驳回入驻申请'" width="480px" append-to-body>
      <div v-if="auditTarget" class="audit-target">
        <b>{{ auditTarget.nickname }}</b> · {{ auditTarget.shopName }}
      </div>
      <p class="audit-tip">
        {{ auditForm.status === 'APPROVED' ? '通过后该用户将成为入驻农户，可以登录商家中心发布农产品。' : '请填写驳回原因，用户可在个人中心看到审核意见并重新提交申请。' }}
      </p>
      <el-input
        v-model="auditForm.remark"
        type="textarea"
        :rows="3"
        maxlength="200"
        show-word-limit
        :placeholder="auditForm.status === 'APPROVED' ? '审核备注（选填），例如：资质齐全，准予入驻。' : '例如：缺少检疫证明与养殖场照片，请补充后重新提交。'"
      />
      <template #footer>
        <el-button @click="auditDialog = false">取消</el-button>
        <el-button :type="auditForm.status === 'APPROVED' ? 'primary' : 'danger'" :loading="auditSubmitting" @click="submitAudit">
          {{ auditForm.status === 'APPROVED' ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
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

.filter-panel {
  padding: 12px 16px;
  margin-bottom: 14px;
  border-radius: 16px;
}

.filter-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.tabs {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.tab {
  border: none;
  background: transparent;
  padding: 7px 15px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: #6f8076;
  cursor: pointer;
  font-family: inherit;
  white-space: nowrap;
}

.tab:hover {
  background: var(--sw-green-50);
}

.tab.active {
  background: var(--sw-green-700);
  color: #fff;
}

.search-box {
  display: flex;
  gap: 8px;
  width: 320px;
  max-width: 100%;
}

.search-box .el-input {
  flex: 1;
}

.farmer-list {
  min-height: 160px;
}

.farmer-card {
  padding: 18px 20px 12px;
  border-radius: 18px;
  margin-bottom: 12px;
}

.farmer-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.person {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.person img {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.person div {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
  min-width: 0;
}

.person b {
  font-size: 15px;
  color: #2c4134;
}

.person span {
  font-size: 12px;
  color: #8fa095;
}

.shop-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
}

.shop-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 6px;
  background: var(--sw-green-100);
  color: var(--sw-green-700);
}

.shop-line b {
  font-size: 16px;
  color: #264231;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 10px;
}

.info-grid > div {
  padding: 10px 12px;
  border-radius: 11px;
  background: #f8faf6;
  border: 1px solid #eef2e9;
}

.info-grid span {
  display: block;
  font-size: 11px;
  color: #94a197;
  margin-bottom: 2px;
}

.info-grid p {
  font-size: 13px;
  line-height: 1.75;
  color: #4e6355;
  white-space: pre-wrap;
  word-break: break-word;
}

.audit-remark {
  margin-top: 10px;
  padding: 8px 11px;
  border-radius: 10px;
  background: #fff7ec;
  font-size: 12px;
  line-height: 1.7;
  color: #a36d2a;
}

.farmer-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #eee9dd;
}

.foot-tip {
  font-size: 12px;
  color: #8e9e93;
}

.foot-actions {
  display: flex;
  gap: 8px;
}

.audit-target {
  padding: 8px 12px;
  border-radius: 10px;
  background: #f6faf6;
  font-size: 13px;
  color: #375040;
  margin-bottom: 10px;
}

.audit-tip {
  margin-bottom: 10px;
  font-size: 12px;
  line-height: 1.7;
  color: #85968a;
}

@media (max-width: 768px) {
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .filter-panel {
    padding: 10px;
  }
  .search-box {
    width: 100%;
  }
  .farmer-card {
    padding: 14px 12px 10px;
  }
  .info-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  .farmer-top {
    flex-wrap: wrap;
  }
  .foot-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
