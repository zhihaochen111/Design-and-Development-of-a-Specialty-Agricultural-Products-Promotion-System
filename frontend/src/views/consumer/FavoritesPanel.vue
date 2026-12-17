<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import ProductCard from '../../components/ProductCard.vue'
import EmptyBox from '../../components/EmptyBox.vue'

const router = useRouter()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/favorites', { params: { page: page.value, size } })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function remove(product) {
  try {
    await ElMessageBox.confirm(`确定要取消收藏「${product.name}」吗？`, '取消收藏', {
      confirmButtonText: '取消收藏',
      cancelButtonText: '再想想',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/favorites/${product.id}`)
  ElMessage.success('已取消收藏')
  if (list.value.length === 1 && page.value > 1) page.value -= 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(load)
</script>

<template>
  <div class="panel fav-panel">
    <div class="panel-top">
      <h2 class="panel-title">⭐ 我的收藏</h2>
      <span class="muted small">共 {{ total }} 款心仪好物</span>
    </div>

    <div v-loading="loading" class="fav-main">
      <div v-if="list.length" class="fav-grid">
        <ProductCard v-for="p in list" :key="p.id" :product="p" show-remove @remove="remove" />
      </div>
      <EmptyBox
        v-else-if="!loading"
        icon="🌟"
        text="还没有收藏任何好物，遇到喜欢的就点亮小星星吧"
        action-text="去逛山池好物"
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
.fav-panel {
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

.fav-main {
  min-height: 180px;
}

.fav-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.fav-grid :deep(.product-card) {
  border: 1px solid #f0ede5;
  box-shadow: none;
}

@media (max-width: 820px) {
  .fav-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
  }
}

@media (max-width: 640px) {
  .fav-panel {
    padding: 16px 12px;
  }
}
</style>
