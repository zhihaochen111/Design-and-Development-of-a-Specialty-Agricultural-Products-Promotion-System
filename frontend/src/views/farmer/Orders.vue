<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, money, orderStatusMap } from '../../utils/format'

const route = useRoute()

const tabs = [
  { label: '全部', value: '' },
  { label: '待确认', value: 'PENDING' },
  { label: '已接单', value: 'ACCEPTED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已拒绝', value: 'REJECTED' },
  { label: '已取消', value: 'CANCELLED' },
]

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 5
const status = ref(typeof route.query.status === 'string' ? route.query.status : '')
const loading = ref(false)
const actingId = ref(null)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/farmer/orders', {
      params: { page: page.value, size, status: status.value || undefined },
    })
    list.value = data.list || []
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

async function accept(order) {
  try {
    await ElMessageBox.confirm(
      `确认接受「${order.contactName}」的采购意向吗？接单后将自动扣减 ${order.quantity} ${order.unit} 库存。`,
      '确认接单',
      { confirmButtonText: '确认接单', cancelButtonText: '再看看', type: 'success' }
    )
  } catch (e) {
    return
  }
  actingId.value = order.id
  try {
    await http.put(`/farmer/orders/${order.id}/accept`)
    ElMessage.success('已接单，请及时准备商品并联系买家')
    load()
  } finally {
    actingId.value = null
  }
}

const rejectDialog = ref(false)
const rejectTarget = ref(null)
const rejectReason = ref('')
const rejecting = ref(false)

function openReject(order) {
  rejectTarget.value = order
  rejectReason.value = ''
  rejectDialog.value = true
}

async function submitReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写拒绝原因，方便买家了解情况')
    return
  }
  rejecting.value = true
  try {
    await http.put(`/farmer/orders/${rejectTarget.value.id}/reject`, { reason: rejectReason.value.trim() })
    rejectDialog.value = false
    ElMessage.success('已拒绝该采购意向')
    load()
  } finally {
    rejecting.value = false
  }
}

async function complete(order) {
  try {
    await ElMessageBox.confirm('确认该订单已交付完成吗？完成后买家可以对本次购买进行评价。', '标记订单完成', {
      confirmButtonText: '确认完成',
      cancelButtonText: '取消',
      type: 'success',
    })
  } catch (e) {
    return
  }
  actingId.value = order.id
  try {
    await http.put(`/farmer/orders/${order.id}/complete`)
    ElMessage.success('订单已标记为完成')
    load()
  } finally {
    actingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="farmer-orders">
    <div class="page-head">
      <div>
        <h1>订单处理</h1>
        <p>查看消费者提交的采购意向，及时接单或拒绝，接单后请尽快联系客户确认发货。</p>
      </div>
    </div>

    <div class="panel orders-panel">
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
        <span class="total-text">共 {{ total }} 笔</span>
      </div>

      <div v-loading="loading" class="orders-list">
        <template v-if="list.length">
          <article v-for="o in list" :key="o.id" class="order-card">
            <div class="order-head">
              <span class="order-no">采购意向 {{ o.orderNo }}</span>
              <span class="order-time">{{ dateText(o.createdAt) }}</span>
              <el-tag :type="orderStatusMap[o.status]?.type || 'info'" round effect="light">
                {{ orderStatusMap[o.status]?.text || o.status }}
              </el-tag>
            </div>
            <div class="order-body">
              <img class="order-thumb" :src="o.productCover" :alt="o.productName" />
              <div class="order-product">
                <router-link :to="`/products/${o.productId}`" class="order-name">{{ o.productName }}</router-link>
                <p class="order-spec">¥{{ money(o.unitPrice) }} × {{ o.quantity }} {{ o.unit }}</p>
                <div class="buyer-box">
                  <div class="buyer-avatar">
                    <img :src="o.buyerAvatar || '/assets/avatars/avatar-default.svg'" :alt="o.buyerNickname" />
                  </div>
                  <div class="buyer-info">
                    <p><b>{{ o.contactName }}</b> <span class="buyer-nick">（{{ o.buyerNickname }}）</span></p>
                    <p>
                      <a :href="`tel:${o.contactPhone}`" class="tel-link">📞 {{ o.contactPhone }}</a>
                    </p>
                    <p class="addr">收货地址：{{ o.address }}</p>
                    <p v-if="o.remark" class="remark">买家备注：{{ o.remark }}</p>
                  </div>
                </div>
              </div>
              <div class="order-amount">
                <span>意向金额</span>
                <b>¥{{ money(o.totalAmount) }}</b>
              </div>
            </div>
            <div class="order-foot">
              <p class="order-tip" :class="o.status.toLowerCase()">
                <template v-if="o.status === 'PENDING'">等待您确认：接单后将自动扣减库存并累计销量。</template>
                <template v-else-if="o.status === 'ACCEPTED'">已接单：请尽快与买家联系并安排发货，交付后可标记完成。</template>
                <template v-else-if="o.status === 'COMPLETED'">订单已完成，感谢您的用心经营。</template>
                <template v-else-if="o.status === 'REJECTED'">已拒绝：{{ o.rejectReason || '未填写拒绝原因' }}</template>
                <template v-else>买家已取消该采购意向。</template>
              </p>
              <div class="order-actions">
                <template v-if="o.status === 'PENDING'">
                  <el-button round size="small" @click="openReject(o)">拒绝</el-button>
                  <el-button type="primary" round size="small" :loading="actingId === o.id" @click="accept(o)">接单</el-button>
                </template>
                <template v-else-if="o.status === 'ACCEPTED'">
                  <el-button round size="small" disabled>已接单</el-button>
                  <el-button type="primary" round size="small" :loading="actingId === o.id" @click="complete(o)">标记完成</el-button>
                </template>
              </div>
            </div>
          </article>
        </template>
        <template v-else-if="!loading">
          <EmptyBox
            icon="📦"
            :text="status ? '这个状态下暂时没有采购意向' : '暂时还没有消费者提交采购意向'"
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

    <el-dialog v-model="rejectDialog" title="拒绝采购意向" width="460px" append-to-body>
      <p class="reject-tip">
        请填写拒绝原因（如库存不足、暂时无法发货等），买家会在订单中看到该说明。
      </p>
      <el-input
        v-model="rejectReason"
        type="textarea"
        :rows="3"
        maxlength="200"
        show-word-limit
        placeholder="例如：当前批次已售罄，抱歉，可关注下一批上架。"
      />
      <template #footer>
        <el-button @click="rejectDialog = false">取消</el-button>
        <el-button type="danger" :loading="rejecting" @click="submitReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.farmer-orders {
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

.orders-panel {
  padding: 16px 20px 20px;
  border-radius: 18px;
}

.status-tabs {
  display: flex;
  align-items: center;
  gap: 5px;
  overflow-x: auto;
  border-bottom: 1px solid #f0ede5;
  padding-bottom: 10px;
  margin-bottom: 14px;
}

.status-tab {
  border: none;
  background: transparent;
  padding: 6px 14px;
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

.total-text {
  margin-left: auto;
  padding-right: 4px;
  font-size: 12px;
  color: #97a49a;
  white-space: nowrap;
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
}

.order-head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eee9dd;
  font-size: 12px;
  color: #93a096;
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
  width: 92px;
  height: 78px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
  background: #edf2ed;
}

.order-product {
  flex: 1;
  min-width: 0;
}

.order-name {
  font-size: 16px;
  font-weight: 800;
  color: #2a4134;
}

.order-name:hover {
  color: var(--sw-green-700);
}

.order-spec {
  margin-top: 3px;
  font-size: 13px;
  color: #556b5c;
}

.buyer-box {
  display: flex;
  gap: 9px;
  margin-top: 9px;
  padding: 9px 11px;
  border-radius: 11px;
  background: #f8faf6;
}

.buyer-avatar img {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
}

.buyer-info {
  font-size: 12px;
  line-height: 1.75;
  color: #6f8175;
  min-width: 0;
}

.buyer-info b {
  font-size: 13px;
  color: #394e40;
}

.buyer-nick {
  color: #99a69c;
}

.tel-link {
  color: var(--sw-orange);
  font-weight: 700;
  display: inline-block;
  white-space: nowrap;
}

.buyer-info .addr {
  word-break: break-word;
}

.buyer-info .remark {
  color: #a07f61;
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
  font-size: 22px;
  font-weight: 800;
  color: var(--sw-orange);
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
  flex: 1;
  min-width: 200px;
  font-size: 12px;
  color: #87968c;
}

.order-tip.pending {
  color: #c7872c;
}

.order-tip.rejected {
  color: #c05b56;
}

.order-actions {
  display: flex;
  gap: 8px;
}

.reject-tip {
  margin-bottom: 10px;
  font-size: 13px;
  line-height: 1.7;
  color: #7d8f82;
}

@media (max-width: 768px) {
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .orders-panel {
    padding: 12px;
  }
  .order-card {
    padding: 12px;
  }
  .order-head {
    flex-wrap: wrap;
    gap: 4px 8px;
  }
  .order-time {
    display: none;
  }
  .order-body {
    flex-wrap: wrap;
    gap: 10px;
  }
  .order-thumb {
    width: 72px;
    height: 62px;
  }
  .order-amount {
    width: 100%;
    flex-direction: row;
    align-items: baseline;
    justify-content: flex-end;
    gap: 6px;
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
