<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText } from '../../utils/format'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/messages/my', { params: { page: page.value, size } })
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
      <h2 class="panel-title">💬 我的留言</h2>
      <span class="muted small">共 {{ total }} 条在线咨询</span>
    </div>

    <div v-loading="loading" class="msg-main">
      <template v-if="list.length">
        <article v-for="m in list" :key="m.id" class="msg-card">
          <router-link :to="`/products/${m.productId}`" class="msg-product">
            <img :src="m.productCover" :alt="m.productName" />
            <div class="msg-product-info">
              <b>{{ m.productName }}</b>
              <span>¥{{ Number(m.price).toFixed(2) }} / {{ m.unit }} · {{ m.shopName }}</span>
            </div>
            <el-tag :type="m.status === 'REPLIED' ? 'success' : 'warning'" round effect="light">
              {{ m.status === 'REPLIED' ? '商家已回复' : '等待回复' }}
            </el-tag>
          </router-link>

          <div class="bubble-row mine">
            <div class="bubble">
              <p>{{ m.content }}</p>
              <span>{{ dateText(m.createdAt) }}</span>
            </div>
            <span class="bubble-avatar">我</span>
          </div>

          <div v-if="m.reply" class="bubble-row merchant">
            <img
              class="bubble-avatar-img"
              :src="m.farmerAvatar || '/assets/avatars/avatar-default.svg'"
              :alt="m.farmerName"
            />
            <div class="bubble reply">
              <b>{{ m.farmerName }} · {{ m.shopName }}</b>
              <p>{{ m.reply }}</p>
              <span>{{ dateText(m.replyAt) }}</span>
            </div>
          </div>
          <div v-else class="msg-waiting">
            <el-icon><Clock /></el-icon> 商家还未回复，回复后会显示在这里，请耐心等待
          </div>
        </article>
      </template>
      <EmptyBox
        v-else-if="!loading"
        icon="📮"
        text="还没有向商家咨询过，在商品详情页可以发起在线留言"
        action-text="去逛逛汕尾好物"
        @action="router.push('/products')"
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

.msg-main {
  min-height: 160px;
}

.msg-card {
  border: 1px solid #ece8dd;
  border-radius: 16px;
  padding: 14px 16px;
  margin-bottom: 14px;
  background: #fff;
}

.msg-product {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 12px;
  border-bottom: 1px dashed #eee9dd;
}

.msg-product img {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  object-fit: cover;
}

.msg-product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.5;
}

.msg-product-info b {
  font-size: 14px;
  color: #2a4134;
}

.msg-product-info span {
  font-size: 12px;
  color: #8d9b91;
}

.bubble-row {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-top: 12px;
}

.bubble-row.mine {
  justify-content: flex-end;
}

.bubble-row.merchant {
  justify-content: flex-start;
}

.bubble-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--sw-green-700);
  color: #fff;
  font-size: 12px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.bubble-avatar-img {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.bubble {
  max-width: 78%;
  padding: 9px 13px;
  border-radius: 12px;
  background: #eef6f0;
  color: #31483a;
}

.bubble.reply {
  background: #fff7ea;
  border: 1px solid #ffe7c4;
}

.bubble p {
  font-size: 13px;
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble b {
  display: block;
  font-size: 12px;
  color: #a56a22;
  margin-bottom: 2px;
}

.bubble span {
  display: block;
  margin-top: 3px;
  font-size: 11px;
  color: #a1ada3;
  text-align: right;
}

.msg-waiting {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 12px;
  font-size: 12px;
  color: #99a79d;
}

@media (max-width: 640px) {
  .panel {
    padding: 16px 12px;
  }
  .msg-card {
    padding: 12px;
  }
  .bubble {
    max-width: 88%;
  }
  .msg-product {
    flex-wrap: wrap;
  }
}
</style>
