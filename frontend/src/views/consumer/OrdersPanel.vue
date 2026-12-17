<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import ImageUpload from '../../components/ImageUpload.vue'
import { dateText, money, orderStatusMap, reviewStatusMap } from '../../utils/format'

const router = useRouter()

const tabs = [
  { label: '全部', value: '' },
  { label: '待确认', value: 'PENDING' },
  { label: '已接单', value: 'ACCEPTED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已拒绝', value: 'REJECTED' },
  { label: '已取消', value: 'CANCELLED' },
]

const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = 5
const status = ref('')
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/orders', {
      params: { page: page.value, size, status: status.value || undefined },
    })
    orders.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changeStatus(value) {
  if (status.value === value) return
  status.value = value
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm('确定要取消该采购意向吗？取消后商家将不再处理此订单。', '取消意向订单', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.put(`/orders/${order.id}/cancel`)
  ElMessage.success('已取消该采购意向')
  load()
}

async function completeOrder(order) {
  try {
    await ElMessageBox.confirm('确认已经收到商品并完成本次交易吗？', '确认完成', {
      confirmButtonText: '确认收货',
      cancelButtonText: '还未收到',
      type: 'success',
    })
  } catch (e) {
    return
  }
  await http.put(`/orders/${order.id}/complete`)
  ElMessage.success('订单已完成，欢迎评价本次购买体验')
  load()
}

/* ------------------ 评价晒单 ------------------ */
const reviewDialog = ref(false)
const reviewTarget = ref(null)
const reviewFormRef = ref()
const reviewSubmitting = ref(false)
const reviewForm = reactive({ rating: 5, content: '', images: [] })
const reviewRules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [{ required: true, message: '请写下你的评价内容', trigger: 'blur' }],
}

function openReview(order) {
  reviewTarget.value = order
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.images = []
  reviewDialog.value = true
}

async function submitReview() {
  if (!reviewFormRef.value) return
  try {
    await reviewFormRef.value.validate()
  } catch (e) {
    return
  }
  reviewSubmitting.value = true
  try {
    await http.post(`/orders/${reviewTarget.value.id}/review`, {
      rating: reviewForm.rating,
      content: reviewForm.content.trim(),
      images: reviewForm.images,
    })
    reviewDialog.value = false
    ElMessage.success('评价已提交，平台审核通过后将在商品页展示')
    load()
  } finally {
    reviewSubmitting.value = false
  }
}

function tipOf(order) {
  switch (order.status) {
    case 'PENDING':
      return '等待商家确认采购意向，商家接单后这里会更新状态。'
    case 'ACCEPTED':
      return '商家已接单，商品正在准备发货，收到后请点击「确认完成」。'
    case 'COMPLETED':
      if (!order.reviewId) return '交易已完成，快来晒出你的真实评价吧。'
      return order.reviewStatus === 'APPROVED'
        ? '你的评价已通过审核，感谢分享。'
        : order.reviewStatus === 'PENDING'
          ? '你的评价已提交，正在等待平台审核。'
          : '你的评价未通过审核，可查看详情。'
    case 'REJECTED':
      return order.rejectReason ? `商家已拒绝：${order.rejectReason}` : '很抱歉，商家暂时无法接受本次采购意向。'
    case 'CANCELLED':
      return '该采购意向已取消。'
    default:
      return ''
  }
}

onMounted(load)
</script>

<template>
  <div class="orders-panel">
    <div class="panel orders-panel-inner">
      <div class="panel-top">
        <h2 class="panel-title">📦 我的订单</h2>
        <span class="muted small">共 {{ total }} 笔采购意向</span>
      </div>

      <div class="status-tabs">
        <button
          v-for="t in tabs"
          :key="t.value"
          type="button"
          class="status-tab"
          :class="{ active: status === t.value }"
          @click="changeStatus(t.value)"
        >
          {{ t.label }}
        </button>
      </div>

      <div v-loading="loading" class="orders-list">
        <template v-if="orders.length">
          <article v-for="o in orders" :key="o.id" class="order-card">
            <div class="order-head">
              <span class="order-no">订单号 {{ o.orderNo }}</span>
              <span class="order-time">{{ dateText(o.createdAt) }}</span>
              <el-tag :type="orderStatusMap[o.status]?.type || 'info'" round effect="light">
                {{ orderStatusMap[o.status]?.text || o.status }}
              </el-tag>
            </div>
            <div class="order-body">
              <router-link :to="`/products/${o.productId}`" class="order-thumb">
                <img :src="o.productCover" :alt="o.productName" />
              </router-link>
              <div class="order-info">
                <router-link :to="`/products/${o.productId}`" class="order-name">{{ o.productName }}</router-link>
                <p class="order-shop">
                  🏡 {{ o.shopName || o.farmerName }}
                  <a v-if="o.farmerPhone" :href="`tel:${o.farmerPhone}`" class="tel-link">联系商家 {{ o.farmerPhone }}</a>
                </p>
                <p class="order-spec">¥{{ money(o.unitPrice) }} × {{ o.quantity }} {{ o.unit }}</p>
                <p class="order-addr">
                  收货：{{ o.contactName }} {{ o.contactPhone }}<br />
                  {{ o.address }}
                </p>
                <p v-if="o.remark" class="order-remark">备注：{{ o.remark }}</p>
              </div>
              <div class="order-amount">
                <span>意向金额</span>
                <b>¥{{ money(o.totalAmount) }}</b>
              </div>
            </div>
            <div class="order-foot">
              <p class="order-tip" :class="o.status.toLowerCase()">{{ tipOf(o) }}</p>
              <div class="order-actions">
                <template v-if="o.status === 'PENDING'">
                  <el-button round size="small" @click="cancelOrder(o)">取消意向</el-button>
                </template>
                <template v-else-if="o.status === 'ACCEPTED'">
                  <el-button type="primary" round size="small" @click="completeOrder(o)">确认完成</el-button>
                </template>
                <template v-else-if="o.status === 'COMPLETED'">
                  <el-button v-if="!o.reviewId" type="primary" round size="small" @click="openReview(o)">评价晒单</el-button>
                  <el-button v-else round size="small" @click="router.push('/me/reviews')">查看评价</el-button>
                </template>
                <el-button v-if="['REJECTED', 'CANCELLED'].includes(o.status)" round size="small" @click="router.push(`/products/${o.productId}`)">
                  再次购买
                </el-button>
                <el-button round size="small" plain @click="router.push(`/products/${o.productId}`)">查看商品</el-button>
              </div>
            </div>
          </article>
        </template>
        <template v-else-if="!loading">
          <EmptyBox
            icon="🧾"
            :text="status ? '这个状态下还没有订单' : '还没有采购意向，去挑几样汕尾好物吧'"
            action-text="去逛汕尾好物"
            @action="router.push('/products')"
          />
        </template>
      </div>

      <div v-if="total > size" class="pagination-wrap">
        <el-pagination
          background
          layout="prev, pager, next, jumper"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="onPageChange"
        />
      </div>
    </div>

    <el-dialog v-model="reviewDialog" title="评价晒单" width="540px" append-to-body>
      <div v-if="reviewTarget" class="review-product">
        <img :src="reviewTarget.productCover" :alt="reviewTarget.productName" />
        <div>
          <b>{{ reviewTarget.productName }}</b>
          <p>订单号 {{ reviewTarget.orderNo }} · 数量 {{ reviewTarget.quantity }} {{ reviewTarget.unit }}</p>
        </div>
      </div>
      <el-form ref="reviewFormRef" :model="reviewForm" :rules="reviewRules" label-position="top">
        <el-form-item label="本次购买体验" prop="rating">
          <el-rate v-model="reviewForm.rating" :colors="['#f5b942', '#f5b942', '#f5b942']" show-text :texts="['很不满意', '不满意', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="说说农产品的口感、包装、物流吧，真实的评价能帮助更多汕尾好物的买家。"
          />
        </el-form-item>
        <el-form-item label="晒图（选填，最多 4 张）">
          <ImageUpload v-model="reviewForm.images" multiple :limit="4" tip="支持 jpg / png / webp / svg，单张不超过 10MB" />
        </el-form-item>
        <p class="review-tipline">评价提交后需平台管理员审核，通过后在商品评价区展示；商家可对评价进行文字回复。</p>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.orders-panel-inner {
  padding: 22px 24px;
}

.panel-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.panel-top .panel-title {
  margin-bottom: 0;
}

.status-tabs {
  display: flex;
  gap: 6px;
  margin: 14px 0 16px;
  padding-bottom: 2px;
  overflow-x: auto;
  border-bottom: 1px solid #f0ede5;
}

.status-tab {
  border: none;
  background: transparent;
  padding: 7px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: #6f8076;
  white-space: nowrap;
  cursor: pointer;
  font-family: inherit;
}

.status-tab:hover {
  background: var(--sw-green-50);
  color: var(--sw-green-700);
}

.status-tab.active {
  background: var(--sw-green-700);
  color: #fff;
}

.orders-list {
  min-height: 180px;
}

.order-card {
  border: 1px solid #ece8dd;
  border-radius: 16px;
  padding: 14px 16px;
  margin-bottom: 12px;
  background: #fff;
  transition: box-shadow 0.2s;
}

.order-card:hover {
  box-shadow: 0 8px 22px rgba(31, 81, 55, 0.07);
}

.order-head {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #93a096;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eee9dd;
}

.order-no {
  font-weight: 600;
  color: #66786b;
}

.order-time {
  margin-right: auto;
}

.order-body {
  display: flex;
  gap: 14px;
  padding: 14px 0 10px;
}

.order-thumb {
  width: 96px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
  background: #edf2ed;
}

.order-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-name {
  display: inline-block;
  font-size: 16px;
  font-weight: 800;
  color: #2a4134;
  line-height: 1.4;
}

.order-name:hover {
  color: var(--sw-green-700);
}

.order-shop {
  margin-top: 4px;
  font-size: 12px;
  color: var(--sw-green-700);
}

.tel-link {
  margin-left: 10px;
  color: var(--sw-orange);
  font-weight: 600;
  display: inline-block;
  white-space: nowrap;
}

.order-spec {
  margin-top: 5px;
  font-size: 13px;
  color: #546b5b;
}

.order-addr {
  margin-top: 5px;
  font-size: 12px;
  line-height: 1.7;
  color: #8a978e;
}

.order-remark {
  margin-top: 4px;
  font-size: 12px;
  color: #a58a72;
}

.order-amount {
  flex-shrink: 0;
  text-align: right;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.order-amount span {
  font-size: 11px;
  color: #99a59b;
}

.order-amount b {
  color: var(--sw-orange);
  font-size: 22px;
  font-weight: 800;
  white-space: nowrap;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px dashed #eee9dd;
}

.order-tip {
  font-size: 12px;
  color: #87968c;
  flex: 1;
  min-width: 200px;
}

.order-tip.rejected {
  color: #c25a55;
}

.order-tip.completed {
  color: var(--sw-green-700);
}

.order-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f7faf7;
  margin-bottom: 14px;
}

.review-product img {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  object-fit: cover;
}

.review-product b {
  font-size: 14px;
}

.review-product p {
  font-size: 12px;
  color: var(--sw-muted);
  margin-top: 2px;
}

.review-tipline {
  margin-top: 2px;
  padding: 9px 12px;
  border-radius: 10px;
  background: #f7faf7;
  font-size: 12px;
  line-height: 1.7;
  color: #7f9184;
}

@media (max-width: 640px) {
  .orders-panel-inner {
    padding: 16px 12px;
  }
  .order-card {
    padding: 12px;
    border-radius: 14px;
  }
  .order-head {
    flex-wrap: wrap;
    gap: 4px 8px;
  }
  .order-time {
    display: none;
  }
  .order-thumb {
    width: 74px;
    height: 66px;
  }
  .order-body {
    gap: 10px;
  }
  .order-name {
    font-size: 14px;
  }
  .order-remark {
    display: none;
  }
  .order-amount {
    align-self: flex-start;
  }
  .order-amount b {
    font-size: 18px;
  }
  .order-foot {
    align-items: flex-start;
    flex-direction: column;
  }
  .order-actions {
    align-self: flex-end;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
