<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, ChatDotRound, View, Pointer, Star, StarFilled, ArrowRight } from '@element-plus/icons-vue'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import { money, dateOnly, splitParagraphs } from '../../utils/format'
import EmptyBox from '../../components/EmptyBox.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const loadError = ref(false)
const detail = ref(null)
const galleryIndex = ref(0)
const activeTab = ref('intro')

const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewSize = 5

const gallery = computed(() => {
  if (!detail.value) return []
  const imgs = [...(detail.value.images || [])]
  if (detail.value.cover && !imgs.includes(detail.value.cover)) imgs.unshift(detail.value.cover)
  return imgs.length ? imgs : [detail.value.cover]
})

const paragraphs = computed(() => splitParagraphs(detail.value?.description))
const noticeList = computed(() => detail.value?.notices || [])
const trace = computed(() => detail.value?.trace || null)
const outOfStock = computed(() => (detail.value?.stock || 0) <= 0)

async function loadReviews(reset = false) {
  if (reset) reviewPage.value = 1
  const data = await http.get(`/products/${route.params.id}/reviews`, {
    params: { page: reviewPage.value, size: reviewSize },
  })
  if (reset) reviews.value = data.list || []
  else reviews.value = [...reviews.value, ...(data.list || [])]
  reviewTotal.value = data.total || 0
}

async function load() {
  loading.value = true
  loadError.value = false
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
    galleryIndex.value = 0
    activeTab.value = 'intro'
    document.title = `${detail.value.name} · 汕尾优选`
    await loadReviews(true)
  } catch (e) {
    detail.value = null
    loadError.value = true
  } finally {
    loading.value = false
  }
}

function loadMoreReviews() {
  reviewPage.value += 1
  loadReviews()
}

function requireConsumer() {
  if (!userStore.isLogin) {
    ElMessage.info('请先登录后再操作')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  if (!userStore.isConsumer) {
    ElMessage.warning('请使用消费者账号进行该操作')
    return false
  }
  return true
}

async function toggleLike() {
  if (!requireConsumer()) return
  const data = await http.post(`/products/${route.params.id}/like`)
  detail.value.liked = data.liked
  detail.value.likes = data.likes
  ElMessage.success(data.liked ? '感谢您的点赞' : '已取消点赞')
}

async function toggleFavorite() {
  if (!requireConsumer()) return
  const data = await http.post(`/products/${route.params.id}/favorite`)
  detail.value.favorited = data.favorited
  ElMessage.success(data.favorited ? '已加入我的收藏' : '已取消收藏')
}

function scrollTo(id) {
  activeTab.value = id
  document.getElementById(id)?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

/* ------------------ 采购意向 ------------------ */
const orderDialog = ref(false)
const orderSubmitting = ref(false)
const orderFormRef = ref()
const addresses = ref([])
const selectedAddressId = ref(null)
const orderForm = reactive({
  quantity: 1,
  contactName: '',
  contactPhone: '',
  address: '',
  remark: '',
})
const orderRules = {
  contactName: [{ required: true, message: '请填写联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^[0-9+\-\s]{6,20}$/, message: '联系电话格式不正确', trigger: 'blur' },
  ],
  address: [{ required: true, message: '请填写收货地址', trigger: 'blur' }],
}
const maxQuantity = computed(() => Math.max(1, detail.value?.stock || 1))
const orderTotal = computed(() => money((Number(detail.value?.price) || 0) * (orderForm.quantity || 1)))

function applyAddress(addr) {
  if (!addr) return
  orderForm.contactName = addr.recipient
  orderForm.contactPhone = addr.phone
  orderForm.address = `${addr.region} ${addr.detail}`
}

function onAddressChange(id) {
  const addr = addresses.value.find((a) => a.id === id)
  if (addr) applyAddress(addr)
}

async function openOrder() {
  if (!requireConsumer()) return
  if (outOfStock.value) {
    ElMessage.warning('该商品暂时售罄')
    return
  }
  orderForm.quantity = 1
  orderForm.remark = ''
  orderForm.contactName = userStore.user?.nickname || ''
  orderForm.contactPhone = userStore.user?.phone || ''
  orderForm.address = ''
  selectedAddressId.value = null
  try {
    addresses.value = await http.get('/addresses')
  } catch (e) {
    addresses.value = []
  }
  const defaultAddr = addresses.value.find((a) => a.isDefault === 1) || addresses.value[0]
  if (defaultAddr) {
    selectedAddressId.value = defaultAddr.id
    applyAddress(defaultAddr)
  }
  orderDialog.value = true
}

async function submitOrder() {
  if (!orderFormRef.value) return
  try {
    await orderFormRef.value.validate()
  } catch (e) {
    return
  }
  orderSubmitting.value = true
  try {
    await http.post('/orders', {
      productId: detail.value.id,
      quantity: orderForm.quantity,
      contactName: orderForm.contactName,
      contactPhone: orderForm.contactPhone,
      address: orderForm.address,
      remark: orderForm.remark,
    })
    orderDialog.value = false
    ElMessage.success('采购意向已提交，等待商家确认')
    router.push('/me/orders')
  } finally {
    orderSubmitting.value = false
  }
}

/* ------------------ 在线咨询 ------------------ */
const messageDialog = ref(false)
const messageContent = ref('')
const messageSubmitting = ref(false)

function openMessage() {
  if (!requireConsumer()) return
  messageContent.value = ''
  messageDialog.value = true
}

async function submitMessage() {
  if (!messageContent.value.trim()) {
    ElMessage.warning('请输入咨询内容')
    return
  }
  messageSubmitting.value = true
  try {
    await http.post(`/products/${route.params.id}/messages`, { content: messageContent.value.trim() })
    messageDialog.value = false
    ElMessage.success('留言已发送，商家回复后可在「我的留言」中查看')
  } finally {
    messageSubmitting.value = false
  }
}

watch(
  () => route.params.id,
  (id) => {
    if (id && route.name === 'product-detail') load()
  }
)

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="detail-page page-wrap">
    <nav class="crumb">
      <router-link to="/">首页</router-link><span>/</span>
      <router-link to="/products">汕尾好物</router-link><span>/</span>
      <b>{{ detail?.name || '商品详情' }}</b>
    </nav>

    <div v-if="loadError" class="card error-wrap">
      <EmptyBox icon="🍂" text="没有找到这件汕尾好物，可能已下架或不存在" action-text="返回好物列表" @action="router.push('/products')" />
    </div>

    <template v-else-if="detail">
      <div class="detail-top card">
        <div class="gallery">
          <div class="main-img">
            <img :src="gallery[galleryIndex]" :alt="detail.name" />
            <span v-if="detail.recommend === 1" class="hot-badge">本周推荐</span>
          </div>
          <div v-if="gallery.length > 1" class="thumbs">
            <button
              v-for="(img, i) in gallery"
              :key="i"
              type="button"
              class="thumb"
              :class="{ active: galleryIndex === i }"
              @click="galleryIndex = i"
            >
              <img :src="img" :alt="`${detail.name} 图片${i + 1}`" />
            </button>
          </div>
        </div>

        <div class="info">
          <div class="tags">
            <span class="tag cat">{{ detail.categoryName || '汕尾好物' }}</span>
            <span class="tag origin">汕尾直发</span>
            <span class="tag trace">全程可溯</span>
          </div>
          <h1>{{ detail.name }}</h1>
          <p class="subtitle">{{ detail.subtitle }}</p>

          <div class="price-panel">
            <div class="price-big">
              <span class="symbol">¥</span>{{ money(detail.price) }}<small>/{{ detail.unit }}</small>
            </div>
            <del v-if="detail.originalPrice">¥{{ detail.originalPrice }}</del>
            <span class="stock-pill" :class="{ low: detail.stock < 10 }">
              {{ outOfStock ? '暂时售罄' : `库存 ${detail.stock} ${detail.unit}` }}
            </span>
          </div>

          <div class="stat-row">
            <span><el-icon><View /></el-icon> {{ detail.views || 0 }} 浏览</span>
            <span>已售 {{ detail.sales || 0 }} {{ detail.unit }}</span>
            <span><el-icon><Pointer /></el-icon> {{ detail.likes || 0 }} 点赞</span>
          </div>

          <div class="meta-list">
            <div><span>产地</span><b>{{ detail.origin || '汕尾市' }}</b></div>
            <div><span>发货</span><b>汕尾市产地直发 · 接单后 48 小时内发出</b></div>
            <div><span>保障</span><b>农户直供 · 溯源可查 · 售后无忧</b></div>
          </div>

          <div class="rating-line">
            <el-rate :model-value="Number(detail.avgRating) || 0" disabled show-score score-template="{value} 分" />
            <button type="button" class="review-link" @click="scrollTo('reviews')">
              {{ reviewTotal }} 条评价 <el-icon><ArrowRight /></el-icon>
            </button>
          </div>

          <div class="actions">
            <el-button class="buy-btn" size="large" round :icon="ShoppingCart" :disabled="outOfStock" @click="openOrder">
              {{ outOfStock ? '暂时售罄' : '提交采购意向' }}
            </el-button>
            <el-button size="large" round :icon="ChatDotRound" @click="openMessage">咨询商家</el-button>
            <button type="button" class="icon-action" :class="{ on: detail.liked }" @click="toggleLike">
              <el-icon><Pointer /></el-icon><span>{{ detail.liked ? '已点赞' : '点赞' }}</span>
            </button>
            <button type="button" class="icon-action" :class="{ on: detail.favorited }" @click="toggleFavorite">
              <el-icon><StarFilled v-if="detail.favorited" /><Star v-else /></el-icon>
              <span>{{ detail.favorited ? '已收藏' : '收藏' }}</span>
            </button>
          </div>

          <div class="promise-row">
            <span>🌿 当天现采 / 现捕</span>
            <span>📦 产地直发</span>
            <span>🛡 质量检测</span>
          </div>
        </div>
      </div>

      <div class="detail-body">
        <div class="main-col">
          <div class="tabs-bar card">
            <button type="button" :class="{ active: activeTab === 'intro' }" @click="scrollTo('intro')">商品详情</button>
            <button type="button" :class="{ active: activeTab === 'trace' }" @click="scrollTo('trace')">生长溯源</button>
            <button type="button" :class="{ active: activeTab === 'reviews' }" @click="scrollTo('reviews')">
              买家评价 <i>{{ reviewTotal }}</i>
            </button>
            <span class="tabs-hint">产地直供 · 每一份都有迹可循</span>
          </div>

          <section id="intro" class="panel content-panel">
            <h2 class="block-title">汕尾好物 · 图文详情</h2>
            <p v-for="(p, i) in paragraphs" :key="i" class="paragraph">{{ p }}</p>
            <div v-if="gallery.length > 1" class="detail-gallery">
              <img
                v-for="(img, i) in gallery.slice(1)"
                :key="i"
                :src="img"
                :alt="`${detail.name} 详情图${i + 1}`"
                loading="lazy"
              />
            </div>
          </section>

          <section id="trace" class="panel content-panel trace-panel">
            <div class="block-head">
              <div>
                <h2 class="block-title">生长溯源档案</h2>
                <p class="block-sub">从产地到餐桌，每一个环节都如实记录</p>
              </div>
              <span class="shield">✓ 已录入溯源信息</span>
            </div>
            <template v-if="trace">
              <div class="trace-grid">
                <div class="trace-cell wide">
                  <span>产地</span><b>{{ trace.origin || detail.origin }}</b>
                </div>
                <div class="trace-cell"><span>生长环境</span><b>{{ trace.environment || '—' }}</b></div>
                <div class="trace-cell"><span>施肥记录</span><b>{{ trace.fertilizer || '—' }}</b></div>
                <div class="trace-cell"><span>灌溉 / 水源</span><b>{{ trace.irrigation || '—' }}</b></div>
                <div class="trace-cell"><span>病虫害防治</span><b>{{ trace.pestControl || '—' }}</b></div>
                <div class="trace-cell"><span>采收 / 上市时间</span><b>{{ trace.harvestTime || '—' }}</b></div>
                <div class="trace-cell wide highlight"><span>质量检测报告</span><b>{{ trace.qualityReport || '—' }}</b></div>
                <div v-if="trace.description" class="trace-cell wide"><span>溯源说明</span><b>{{ trace.description }}</b></div>
              </div>
              <div v-if="trace.images?.length" class="trace-gallery">
                <img v-for="(img, i) in trace.images" :key="i" :src="img" :alt="`溯源图片${i + 1}`" loading="lazy" />
              </div>
            </template>
            <EmptyBox v-else icon="📋" text="商家暂未录入该商品的溯源信息" />
          </section>

          <section id="reviews" class="panel content-panel">
            <div class="block-head">
              <div>
                <h2 class="block-title">买家评价 <small>{{ reviewTotal }}</small></h2>
                <p class="block-sub">仅展示审核通过的真实购买评价</p>
              </div>
              <div class="avg-box">
                <b>{{ detail.avgRating || '0.0' }}</b><span>综合评分</span>
              </div>
            </div>

            <div v-if="reviews.length" class="review-list">
              <div v-for="r in reviews" :key="r.id" class="review-item">
                <img class="review-avatar" :src="r.userAvatar || '/assets/avatars/avatar-default.svg'" alt="买家头像" />
                <div class="review-main">
                  <div class="review-head">
                    <b>{{ r.userNickname || '匿名用户' }}</b>
                    <el-rate :model-value="r.rating" disabled size="small" />
                    <span class="review-date">{{ dateOnly(r.createdAt) }}</span>
                  </div>
                  <p class="review-content">{{ r.content }}</p>
                  <div v-if="r.images?.length" class="review-images">
                    <el-image
                      v-for="(img, i) in r.images"
                      :key="i"
                      :src="img"
                      :preview-src-list="r.images"
                      :initial-index="i"
                      fit="cover"
                      class="review-img"
                      preview-teleported
                    />
                  </div>
                  <div v-if="r.reply" class="merchant-reply">
                    <b>商家回复</b>
                    <p>{{ r.reply }}</p>
                  </div>
                </div>
              </div>
              <div v-if="reviews.length < reviewTotal" class="load-more">
                <el-button round @click="loadMoreReviews">查看更多评价</el-button>
              </div>
            </div>
            <EmptyBox v-else icon="💬" text="还没有审核通过的评价，快来尝尝鲜吧" />
          </section>
        </div>

        <aside class="side-col">
          <div class="panel shop-card">
            <img
              class="shop-logo"
              :src="detail.farmer?.shopLogo || detail.farmer?.avatar || '/assets/avatars/avatar-default.svg'"
              :alt="detail.shopName"
            />
            <h3>{{ detail.shopName || detail.farmer?.nickname }}</h3>
            <p class="shop-owner">主理人 · {{ detail.farmer?.nickname || detail.farmerName }}</p>
            <p class="shop-desc">{{ detail.farmer?.shopDesc || '汕尾地区用心种养的新农人。' }}</p>
            <el-button type="primary" round class="shop-btn" @click="router.push(`/shops/${detail.farmerId}`)">
              进入店铺 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>

          <div class="panel notice-card">
            <h3 class="side-title">📢 店铺公告</h3>
            <template v-if="noticeList.length">
              <div v-for="n in noticeList" :key="n.id" class="notice-item">
                <b>{{ n.title }}</b>
                <p>{{ n.content }}</p>
                <span>{{ dateOnly(n.createdAt) }}</span>
              </div>
            </template>
            <p v-else class="muted small">店铺暂无公告</p>
          </div>

          <div class="panel trace-mini">
            <div class="trace-mini-icon">🛡</div>
            <h3>看得见的放心</h3>
            <p>产地、生长环境、施肥记录、质量检测，全部如实公开。</p>
            <el-button round plain type="primary" @click="scrollTo('trace')">查看溯源档案</el-button>
          </div>
        </aside>
      </div>

      <el-dialog v-model="orderDialog" title="提交采购意向" width="540px" append-to-body>
        <div class="order-product">
          <img :src="detail.cover" :alt="detail.name" />
          <div>
            <b>{{ detail.name }}</b>
            <p>¥{{ money(detail.price) }} / {{ detail.unit }} · 库存 {{ detail.stock }}</p>
          </div>
        </div>
        <el-form ref="orderFormRef" :model="orderForm" :rules="orderRules" label-position="top">
          <el-form-item v-if="addresses.length" label="从收货地址簿选择">
            <el-select v-model="selectedAddressId" placeholder="选择已保存的收货地址" clearable style="width: 100%" @change="onAddressChange">
              <el-option
                v-for="a in addresses"
                :key="a.id"
                :label="`${a.recipient} ${a.phone} · ${a.region} ${a.detail}`"
                :value="a.id"
              />
            </el-select>
          </el-form-item>
          <div class="form-grid">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="orderForm.contactName" placeholder="请输入联系人姓名" />
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="orderForm.contactPhone" placeholder="请输入手机号" />
            </el-form-item>
          </div>
          <el-form-item label="收货地址" prop="address">
            <el-input v-model="orderForm.address" placeholder="请输入详细的收货地址" />
          </el-form-item>
          <div class="form-grid">
            <el-form-item label="采购数量">
              <el-input-number v-model="orderForm.quantity" :min="1" :max="maxQuantity" />
            </el-form-item>
            <el-form-item label="意向金额">
              <div class="order-total">¥{{ orderTotal }}</div>
            </el-form-item>
          </div>
          <el-form-item label="备注（选填）">
            <el-input v-model="orderForm.remark" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="例如：选果均匀、送货时间等" />
          </el-form-item>
          <p class="order-tip">提交后生成采购意向订单，由商家确认接单；商家接单后可在「我的订单」确认完成。</p>
        </el-form>
        <template #footer>
          <el-button @click="orderDialog = false">再想想</el-button>
          <el-button type="primary" :loading="orderSubmitting" @click="submitOrder">提交意向</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="messageDialog" title="咨询商家" width="500px" append-to-body>
        <div class="message-product">
          <img :src="detail.cover" :alt="detail.name" />
          <div>
            <b>{{ detail.shopName }}</b>
            <p>{{ detail.name }}</p>
          </div>
        </div>
        <el-input
          v-model="messageContent"
          type="textarea"
          :rows="4"
          maxlength="500"
          show-word-limit
          placeholder="想了解产地、规格、发货时间？给商家留言吧～"
        />
        <p class="order-tip">商家回复后，可以在「个人中心 → 我的留言」中查看。</p>
        <template #footer>
          <el-button @click="messageDialog = false">取消</el-button>
          <el-button type="primary" :loading="messageSubmitting" @click="submitMessage">发送留言</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<style scoped>
.detail-page {
  padding-top: 18px;
  padding-bottom: 20px;
  min-height: 60vh;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  font-size: 13px;
  color: #8a978e;
}

.crumb a:hover {
  color: var(--sw-green-700);
}

.crumb b {
  color: #3d4f44;
  font-weight: 600;
}

.error-wrap {
  margin-top: 30px;
}

.detail-top {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 1fr);
  gap: 38px;
  padding: 24px;
}

.main-img {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  aspect-ratio: 4 / 3;
  background: #edf2ed;
}

.main-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hot-badge {
  position: absolute;
  top: 14px;
  right: 14px;
  padding: 4px 13px;
  border-radius: 999px;
  background: #ffd166;
  color: #5b3a06;
  font-size: 12px;
  font-weight: 800;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.thumb {
  padding: 0;
  width: 78px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 10px;
  overflow: hidden;
  border: 2px solid transparent;
  background: #f2f2ec;
  cursor: pointer;
}

.thumb.active {
  border-color: var(--sw-green-700);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.tags {
  display: flex;
  gap: 7px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.tag {
  font-size: 12px;
  font-weight: 700;
  padding: 3px 11px;
  border-radius: 999px;
}

.tag.cat {
  background: var(--sw-green-100);
  color: var(--sw-green-800);
}

.tag.origin {
  background: #fff3e2;
  color: #c76615;
}

.tag.trace {
  background: #eef5ff;
  color: #3c6b9b;
}

.info h1 {
  font-size: 30px;
  line-height: 1.3;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.subtitle {
  margin-top: 6px;
  color: var(--sw-muted);
  font-size: 15px;
  line-height: 1.7;
}

.price-panel {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 18px;
  padding: 16px 20px;
  border-radius: 16px;
  background: linear-gradient(110deg, #fff7eb, #fff1dc);
  border: 1px solid #ffe3bd;
}

.price-big {
  color: var(--sw-orange);
  font-size: 36px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.5px;
}

.price-big .symbol {
  font-size: 20px;
  margin-right: 2px;
}

.price-big small {
  font-size: 13px;
  font-weight: 500;
  color: #b0876e;
  margin-left: 4px;
}

.price-panel del {
  color: #b9ab9e;
  font-size: 14px;
}

.stock-pill {
  margin-left: auto;
  font-size: 12px;
  color: #56705f;
  background: #fff;
  padding: 4px 11px;
  border-radius: 999px;
  white-space: nowrap;
}

.stock-pill.low {
  color: var(--sw-orange);
}

.stat-row {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 12px;
  font-size: 12px;
  color: #8a978e;
}

.stat-row span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.meta-list {
  margin-top: 16px;
  padding-top: 4px;
  border-top: 1px dashed #ebe5d8;
}

.meta-list > div {
  display: flex;
  gap: 14px;
  padding: 6px 0;
  font-size: 13px;
}

.meta-list span {
  flex-shrink: 0;
  width: 40px;
  color: #96a198;
}

.meta-list b {
  font-weight: 600;
  color: #3a4f41;
}

.rating-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.rating-line :deep(.el-rate) {
  height: 22px;
}

.review-link {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  border: none;
  background: none;
  color: var(--sw-green-700);
  font-size: 13px;
  cursor: pointer;
  padding: 0;
  font-family: inherit;
}

.actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.buy-btn {
  background: linear-gradient(135deg, #ffa23e, #e9621a) !important;
  border: none !important;
  color: #fff !important;
  font-weight: 800 !important;
  padding-left: 26px !important;
  padding-right: 26px !important;
  box-shadow: 0 8px 20px rgba(233, 98, 26, 0.28);
}

.buy-btn:hover {
  filter: brightness(1.03);
}

.icon-action {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1px;
  width: 54px;
  height: 46px;
  border-radius: 12px;
  border: 1px solid #e7e3d7;
  background: #fff;
  color: #839187;
  font-size: 11px;
  cursor: pointer;
  font-family: inherit;
}

.icon-action .el-icon {
  font-size: 18px;
}

.icon-action:hover,
.icon-action.on {
  border-color: var(--sw-green-600);
  color: var(--sw-green-700);
  background: var(--sw-green-50);
}

.promise-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  margin-top: 16px;
  font-size: 12px;
  color: #8a978e;
}

.detail-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 22px;
  margin-top: 22px;
  align-items: start;
}

.main-col {
  min-width: 0;
}

.tabs-bar {
  position: sticky;
  top: 88px;
  z-index: 20;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  margin-bottom: 14px;
  border-radius: 16px;
}

.tabs-bar button {
  border: none;
  background: none;
  padding: 9px 16px;
  border-radius: 10px;
  cursor: pointer;
  font-family: inherit;
  font-size: 14px;
  font-weight: 700;
  color: #5d6f63;
}

.tabs-bar button:hover {
  background: var(--sw-green-50);
}

.tabs-bar button.active {
  background: var(--sw-green-700);
  color: #fff;
}

.tabs-bar i {
  font-style: normal;
  margin-left: 4px;
  font-size: 12px;
  opacity: 0.8;
}

.tabs-hint {
  margin-left: auto;
  font-size: 12px;
  color: #a0aca2;
  padding-right: 6px;
}

.content-panel {
  scroll-margin-top: 156px;
}

.content-panel + .content-panel {
  margin-top: 16px;
}

.block-title {
  font-size: 21px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.block-title small {
  font-size: 13px;
  color: #9ba79e;
  font-weight: 600;
  margin-left: 4px;
}

.block-sub {
  margin-top: 3px;
  font-size: 13px;
  color: #93a096;
}

.block-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 18px;
}

.paragraph {
  margin-top: 12px;
  color: #405245;
  font-size: 15px;
  line-height: 2;
  letter-spacing: 0.2px;
}

.paragraph:first-of-type {
  margin-top: 16px;
}

.detail-gallery {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-top: 22px;
}

.detail-gallery img {
  width: 100%;
  border-radius: 14px;
  aspect-ratio: 16 / 10;
  object-fit: cover;
}

.shield {
  flex-shrink: 0;
  padding: 5px 14px;
  border-radius: 999px;
  background: var(--sw-green-100);
  color: var(--sw-green-800);
  font-size: 12px;
  font-weight: 700;
}

.trace-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.trace-cell {
  padding: 13px 15px;
  border-radius: 13px;
  background: #f7faf7;
  border: 1px solid #edf2ec;
}

.trace-cell.wide {
  grid-column: 1 / -1;
}

.trace-cell.highlight {
  background: #f2f9f4;
  border-color: #d6eadc;
}

.trace-cell span {
  display: block;
  font-size: 12px;
  color: #8c9b90;
  margin-bottom: 2px;
}

.trace-cell b {
  font-size: 14px;
  font-weight: 600;
  color: #2f4638;
  line-height: 1.7;
}

.trace-gallery {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-top: 14px;
}

.trace-gallery img {
  width: 100%;
  border-radius: 14px;
  aspect-ratio: 16 / 10;
  object-fit: cover;
}

.avg-box {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.2;
}

.avg-box b {
  color: var(--sw-orange);
  font-size: 32px;
  font-weight: 800;
}

.avg-box span {
  font-size: 11px;
  color: #99a59b;
}

.review-item {
  display: flex;
  gap: 12px;
  padding: 16px 0;
  border-top: 1px solid #f1eee6;
}

.review-item:first-child {
  border-top: none;
  padding-top: 0;
}

.review-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.review-main {
  flex: 1;
  min-width: 0;
}

.review-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.review-head b {
  font-size: 14px;
}

.review-date {
  margin-left: auto;
  font-size: 12px;
  color: #a3aea5;
}

.review-content {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.8;
  color: #3e5144;
  white-space: pre-wrap;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 9px;
}

.review-img {
  width: 92px;
  height: 76px;
  border-radius: 10px;
  overflow: hidden;
  cursor: zoom-in;
}

.merchant-reply {
  margin-top: 10px;
  padding: 9px 13px;
  border-radius: 10px;
  background: #f6f8f3;
  font-size: 13px;
  line-height: 1.7;
  color: #4d6354;
}

.merchant-reply b {
  color: var(--sw-green-700);
  font-size: 12px;
}

.load-more {
  text-align: center;
  padding-top: 8px;
}

.side-col {
  position: sticky;
  top: 96px;
  align-self: start;
}

.side-col .panel + .panel {
  margin-top: 14px;
}

.shop-card {
  text-align: center;
  padding: 22px 20px;
}

.shop-logo {
  width: 76px;
  height: 76px;
  border-radius: 22px;
  object-fit: cover;
  margin: 0 auto 10px;
  box-shadow: 0 8px 18px rgba(31, 81, 55, 0.16);
}

.shop-card h3 {
  font-size: 18px;
  font-weight: 800;
}

.shop-owner {
  margin-top: 3px;
  font-size: 12px;
  color: var(--sw-green-700);
}

.shop-desc {
  margin: 10px 0 14px;
  font-size: 13px;
  color: var(--sw-muted);
  line-height: 1.7;
}

.shop-btn {
  width: 100%;
}

.side-title {
  font-size: 15px;
  font-weight: 800;
  margin-bottom: 12px;
}

.notice-item {
  padding: 10px 0;
  border-top: 1px dashed #eee9dd;
}

.notice-item:first-of-type {
  border-top: none;
  padding-top: 0;
}

.notice-item b {
  display: block;
  font-size: 13px;
  color: #364b3c;
}

.notice-item p {
  margin: 4px 0;
  font-size: 12px;
  line-height: 1.7;
  color: #7c8b80;
}

.notice-item span {
  font-size: 11px;
  color: #a9b3aa;
}

.trace-mini {
  text-align: center;
  padding: 22px 20px;
  background: linear-gradient(160deg, #1f5137, #163f2c);
  color: #fff;
}

.trace-mini-icon {
  font-size: 34px;
  margin-bottom: 4px;
}

.trace-mini h3 {
  font-size: 17px;
  font-weight: 800;
}

.trace-mini p {
  margin: 6px 0 14px;
  font-size: 12px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.7);
}

.trace-mini :deep(.el-button) {
  background: #ffd166;
  border-color: #ffd166;
  color: #4b3407;
  font-weight: 700;
}

.trace-mini :deep(.el-button:hover) {
  background: #ffdd8d;
  border-color: #ffdd8d;
}

.order-product,
.message-product {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f7faf7;
  margin-bottom: 14px;
}

.order-product img,
.message-product img {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  object-fit: cover;
}

.order-product b,
.message-product b {
  font-size: 14px;
}

.order-product p,
.message-product p {
  font-size: 12px;
  color: var(--sw-muted);
  margin-top: 2px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

.order-total {
  font-size: 22px;
  font-weight: 800;
  color: var(--sw-orange);
  line-height: 32px;
}

.order-tip {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #909e93;
}

@media (max-width: 1024px) {
  .detail-top {
    gap: 24px;
    padding: 18px;
  }
  .info h1 {
    font-size: 25px;
  }
  .detail-body {
    grid-template-columns: minmax(0, 1fr) 260px;
    gap: 16px;
  }
  .tabs-hint {
    display: none;
  }
}

@media (max-width: 820px) {
  .detail-top {
    grid-template-columns: 1fr;
    gap: 18px;
    padding: 14px;
    border-radius: 18px;
  }
  .detail-body {
    grid-template-columns: 1fr;
  }
  .side-col {
    position: static;
  }
  .tabs-bar {
    position: sticky;
    top: 122px;
    overflow-x: auto;
    padding: 6px;
  }
  .tabs-bar button {
    padding: 8px 12px;
    white-space: nowrap;
    font-size: 13px;
  }
  .content-panel {
    scroll-margin-top: 176px;
  }
}

@media (max-width: 640px) {
  .detail-page {
    padding-top: 10px;
  }
  .crumb {
    margin-bottom: 10px;
    font-size: 12px;
  }
  .detail-top {
    padding: 12px;
  }
  .main-img {
    border-radius: 14px;
  }
  .thumbs {
    margin-top: 8px;
  }
  .thumb {
    width: 62px;
    height: 48px;
  }
  .info h1 {
    font-size: 22px;
  }
  .subtitle {
    font-size: 13px;
  }
  .price-panel {
    margin-top: 12px;
    padding: 12px 14px;
  }
  .price-big {
    font-size: 30px;
  }
  .meta-list > div {
    font-size: 12px;
  }
  .meta-list span {
    width: 34px;
  }
  .actions {
    gap: 8px;
  }
  .actions :deep(.el-button) {
    padding-left: 16px;
    padding-right: 16px;
    font-size: 13px;
  }
  .buy-btn {
    flex: 1;
    min-width: 170px;
  }
  .icon-action {
    width: 48px;
    height: 42px;
  }
  .promise-row {
    display: none;
  }
  .tabs-bar {
    top: 118px;
    margin-bottom: 10px;
  }
  .block-title {
    font-size: 18px;
  }
  .block-head {
    margin-bottom: 12px;
  }
  .trace-grid {
    grid-template-columns: 1fr;
  }
  .detail-gallery,
  .trace-gallery {
    grid-template-columns: 1fr;
  }
  .paragraph {
    font-size: 14px;
    line-height: 1.9;
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
  .review-img {
    width: 78px;
    height: 64px;
  }
  .side-col {
    display: flex;
    flex-direction: column;
  }
  .side-col .shop-card {
    order: 1;
  }
  .side-col .notice-card {
    order: 2;
  }
  .side-col .trace-mini {
    order: 3;
  }
}
</style>
