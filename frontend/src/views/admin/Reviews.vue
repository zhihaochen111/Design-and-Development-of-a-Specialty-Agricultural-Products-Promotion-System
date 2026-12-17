<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, reviewStatusMap } from '../../utils/format'

const route = useRoute()
const tabs = [
  { label: '全部', value: '' },
  { label: '待审核', value: 'PENDING' },
  { label: '已通过', value: 'APPROVED' },
  { label: '已驳回', value: 'REJECTED' },
]
const status = ref(typeof route.query.status === 'string' ? route.query.status : '')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)
const actingId = ref(null)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/reviews', {
      params: { page: page.value, size, status: status.value || undefined },
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changeTab(value) {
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

async function audit(row, next) {
  try {
    await ElMessageBox.confirm(
      next === 'APPROVED'
        ? '通过后该评价将在商品详情页展示，确定通过吗？'
        : '驳回后该评价不会在商品页展示，仅买家本人可见，确定驳回吗？',
      next === 'APPROVED' ? '通过评价' : '驳回评价',
      {
        confirmButtonText: next === 'APPROVED' ? '确认通过' : '确认驳回',
        cancelButtonText: '取消',
        type: next === 'APPROVED' ? 'success' : 'warning',
      }
    )
  } catch (e) {
    return
  }
  actingId.value = row.id
  try {
    await http.put(`/admin/reviews/${row.id}/audit`, { status: next })
    ElMessage.success(next === 'APPROVED' ? '评价已通过审核' : '评价已驳回')
    load()
  } finally {
    actingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-reviews">
    <div class="page-head">
      <div>
        <h1>评价审核</h1>
        <p>审核用户发布的商品评价，过滤不当内容；通过后的评价才会在商品详情页公开展示。</p>
      </div>
    </div>

    <div class="panel filter-panel">
      <div class="tabs">
        <button
          v-for="t in tabs"
          :key="t.value"
          type="button"
          class="tab"
          :class="{ active: status === t.value }"
          @click="changeTab(t.value)"
        >
          {{ t.label }}
        </button>
        <span class="total-text">共 {{ total }} 条评价</span>
      </div>
    </div>

    <div v-loading="loading" class="review-list">
      <template v-if="list.length">
        <article v-for="r in list" :key="r.id" class="panel review-card">
          <div class="review-top">
            <div class="person">
              <img :src="r.userAvatar || '/assets/avatars/avatar-default.svg'" :alt="r.userNickname" />
              <div>
                <b>{{ r.userNickname || '匿名用户' }}</b>
                <span>{{ dateText(r.createdAt) }}</span>
              </div>
            </div>
            <el-tag :type="reviewStatusMap[r.status]?.type || 'info'" round effect="light">
              {{ reviewStatusMap[r.status]?.text || r.status }}
            </el-tag>
          </div>

          <div class="review-product">
            <img :src="r.productCover" :alt="r.productName" />
            <div>
              <b>{{ r.productName }}</b>
              <span>{{ r.shopName }}</span>
            </div>
            <el-rate :model-value="r.rating" disabled size="small" />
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
            <b>🏡 商家回复</b>
            <p>{{ r.reply }}</p>
          </div>
          <div v-if="r.status === 'PENDING'" class="review-actions">
            <el-button round size="small" :loading="actingId === r.id" @click="audit(r, 'REJECTED')">驳回</el-button>
            <el-button type="primary" round size="small" :loading="actingId === r.id" @click="audit(r, 'APPROVED')">通过审核</el-button>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="panel">
        <EmptyBox icon="✍️" text="当前没有符合条件的评价" />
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

.tabs {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.tab {
  border: none;
  background: transparent;
  padding: 6px 14px;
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

.total-text {
  margin-left: auto;
  font-size: 12px;
  color: #93a096;
}

.review-list {
  min-height: 160px;
}

.review-card {
  padding: 16px 18px 14px;
  border-radius: 16px;
  margin-bottom: 12px;
}

.review-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.person {
  display: flex;
  align-items: center;
  gap: 8px;
}

.person img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.person div {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.person b {
  font-size: 13px;
  color: #344a3c;
}

.person span {
  font-size: 11px;
  color: #96a398;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-top: 10px;
  padding: 8px 10px;
  border-radius: 11px;
  background: #f8faf6;
}

.review-product img {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  object-fit: cover;
}

.review-product div {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
  margin-right: auto;
  min-width: 0;
}

.review-product b {
  font-size: 13px;
  color: #33493b;
}

.review-product span {
  font-size: 11px;
  color: #8d9c91;
}

.review-content {
  margin-top: 9px;
  font-size: 14px;
  line-height: 1.8;
  color: #3c5143;
  white-space: pre-wrap;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 8px;
}

.review-img {
  width: 84px;
  height: 70px;
  border-radius: 9px;
  overflow: hidden;
  cursor: zoom-in;
}

.merchant-reply {
  margin-top: 10px;
  padding: 9px 12px;
  border-radius: 10px;
  background: #fff8ec;
  border: 1px solid #ffeacb;
}

.merchant-reply b {
  font-size: 12px;
  color: #a36d26;
}

.merchant-reply p {
  margin-top: 2px;
  font-size: 13px;
  line-height: 1.7;
  color: #5e4b33;
}

.review-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #eee9dd;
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
  .review-card {
    padding: 12px;
  }
  .total-text {
    width: 100%;
    margin-left: 0;
    text-align: right;
  }
  .review-product {
    flex-wrap: wrap;
  }
}
</style>
