<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, reviewStatusMap } from '../../utils/format'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/reviews/my', { params: { page: page.value, size } })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(load)
</script>

<template>
  <div class="panel">
    <div class="panel-top">
      <h2 class="panel-title">✍️ 我的评价</h2>
      <span class="muted small">共 {{ total }} 条历史评价 · 查看审核状态与商家回复</span>
    </div>

    <div v-loading="loading" class="review-main">
      <template v-if="list.length">
        <article v-for="r in list" :key="r.id" class="review-card">
          <div class="review-head">
            <router-link :to="`/products/${r.productId}`" class="review-product">
              <img :src="r.productCover" :alt="r.productName" />
              <div>
                <b>{{ r.productName }}</b>
                <span>{{ r.shopName }}</span>
              </div>
            </router-link>
            <el-tag :type="reviewStatusMap[r.status]?.type || 'info'" round effect="light">
              {{ reviewStatusMap[r.status]?.text || r.status }}
            </el-tag>
          </div>
          <div class="review-rating">
            <el-rate :model-value="r.rating" disabled size="small" />
            <span>{{ dateText(r.createdAt) }}</span>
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
            <b>🏡 商家回复 <small>{{ dateText(r.replyAt) }}</small></b>
            <p>{{ r.reply }}</p>
          </div>
          <div v-else-if="r.status === 'APPROVED'" class="no-reply">商家暂未回复，感谢你的真实分享。</div>
          <div v-else-if="r.status === 'PENDING'" class="no-reply pending">评价正在等待平台审核，通过后将在商品详情页展示。</div>
          <div v-else class="no-reply rejected">该评价未通过平台审核，仅自己可见。</div>
        </article>
      </template>
      <EmptyBox
        v-else-if="!loading"
        icon="📝"
        text="还没有发布过评价，完成订单后就可以晒单啦"
        action-text="查看我的订单"
        @action="router.push('/me/orders')"
      />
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
  </div>
</template>

<style scoped>
.panel {
  padding: 22px 24px;
}

.panel-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.panel-top .panel-title {
  margin-bottom: 0;
}

.review-main {
  min-height: 160px;
}

.review-card {
  border: 1px solid #ece8dd;
  border-radius: 16px;
  padding: 14px 16px;
  margin-bottom: 14px;
}

.review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.review-product img {
  width: 46px;
  height: 46px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}

.review-product div {
  display: flex;
  flex-direction: column;
  line-height: 1.45;
  min-width: 0;
}

.review-product b {
  font-size: 14px;
  color: #2a4134;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.review-product span {
  font-size: 12px;
  color: #8d9b91;
}

.review-rating {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
}

.review-rating span {
  font-size: 11px;
  color: #9ba79e;
}

.review-content {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.8;
  color: #3a4f41;
  white-space: pre-wrap;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.review-img {
  width: 86px;
  height: 72px;
  border-radius: 10px;
  overflow: hidden;
  cursor: zoom-in;
}

.merchant-reply {
  margin-top: 10px;
  padding: 10px 13px;
  border-radius: 11px;
  background: #fff8ec;
  border: 1px solid #ffeacb;
}

.merchant-reply b {
  font-size: 12px;
  color: #a36d26;
}

.merchant-reply b small {
  font-weight: 400;
  color: #bca17f;
  margin-left: 5px;
}

.merchant-reply p {
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.75;
  color: #5a4a34;
}

.no-reply {
  margin-top: 10px;
  font-size: 12px;
  color: #95a298;
}

.no-reply.pending {
  color: #c58a2d;
}

.no-reply.rejected {
  color: #c15f5b;
}

@media (max-width: 640px) {
  .panel {
    padding: 16px 12px;
  }
  .review-card {
    padding: 12px;
  }
  .review-head {
    align-items: flex-start;
  }
}
</style>
