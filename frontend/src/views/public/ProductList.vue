<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import http from '../../api/http'
import ProductCard from '../../components/ProductCard.vue'
import EmptyBox from '../../components/EmptyBox.vue'

const route = useRoute()
const router = useRouter()

const products = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const loading = ref(false)
const categories = ref([])
const keywordInput = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '')
const sort = ref('recommend')

const categoryId = computed(() => (route.query.categoryId ? Number(route.query.categoryId) : null))
const keyword = computed(() => (typeof route.query.keyword === 'string' ? route.query.keyword : ''))
const activeCategoryName = computed(() => {
  if (!categoryId.value) return ''
  return categories.value.find((c) => c.id === categoryId.value)?.name || ''
})

const sortOptions = [
  { label: '综合推荐', value: 'recommend' },
  { label: '销量优先', value: 'hot' },
  { label: '最新上架', value: 'new' },
  { label: '价格从低到高', value: 'priceAsc' },
  { label: '价格从高到低', value: 'priceDesc' },
]

async function load() {
  loading.value = true
  try {
    const data = await http.get('/products', {
      params: {
        page: page.value,
        size,
        categoryId: categoryId.value || undefined,
        keyword: keyword.value || undefined,
        sort: sort.value,
      },
    })
    products.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function doSearch() {
  const q = { ...route.query }
  const kw = keywordInput.value.trim()
  if (kw) q.keyword = kw
  else delete q.keyword
  router.push({ path: '/products', query: q })
}

function selectCategory(id) {
  const q = { ...route.query }
  if (id) q.categoryId = id
  else delete q.categoryId
  router.push({ path: '/products', query: q })
}

function onSortChange() {
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function reset() {
  keywordInput.value = ''
  sort.value = 'recommend'
  page.value = 1
  if (Object.keys(route.query).length) {
    await router.push('/products')
  } else {
    load()
  }
}

watch(
  () => route.query,
  () => {
    if (route.path !== '/products') return
    keywordInput.value = keyword.value
    page.value = 1
    load()
  }
)

onMounted(async () => {
  try {
    categories.value = await http.get('/categories')
  } catch (e) {
    categories.value = []
  }
  load()
})
</script>

<template>
  <div class="list-page page-wrap">
    <header class="list-head">
      <div>
        <div class="kicker">SHANCHI GOODS</div>
        <h1>山池好物</h1>
        <p>来自山池的当季鲜味与农家手作，每一样都值得慢慢挑。</p>
      </div>
      <div class="list-search">
        <el-input
          v-model="keywordInput"
          placeholder="搜索商品名称、产地、卖点…"
          clearable
          size="large"
          @keyup.enter="doSearch"
          @clear="doSearch"
        >
          <template #append>
            <el-button :icon="Search" aria-label="搜索" @click="doSearch" />
          </template>
        </el-input>
      </div>
    </header>

    <div class="filter-panel card">
      <div class="filter-row">
        <span class="filter-label">分类</span>
        <div class="chips">
          <button type="button" class="chip" :class="{ active: !categoryId }" @click="selectCategory(null)">
            全部
          </button>
          <button
            v-for="c in categories"
            :key="c.id"
            type="button"
            class="chip"
            :class="{ active: categoryId === c.id }"
            @click="selectCategory(c.id)"
          >
            <span class="chip-icon">{{ c.icon }}</span>{{ c.name }}
          </button>
        </div>
      </div>
      <div class="filter-row second">
        <span class="filter-label">排序</span>
        <el-select v-model="sort" class="sort-select" @change="onSortChange">
          <el-option v-for="o in sortOptions" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
        <div class="result-count">
          <template v-if="activeCategoryName">「{{ activeCategoryName }}」</template>
          <template v-if="keyword">关键词「{{ keyword }}」</template>
          共找到 <b>{{ total }}</b> 款好物
        </div>
      </div>
    </div>

    <div v-loading="loading" class="list-main">
      <div v-if="products.length" class="grid-products">
        <ProductCard v-for="p in products" :key="p.id" :product="p" />
      </div>
      <div v-else-if="!loading" class="card empty-wrap">
        <EmptyBox icon="🧺" text="暂时没有找到符合条件的山池好物，换个关键词试试吧" action-text="清空筛选条件" @action="reset" />
      </div>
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
</template>

<style scoped>
.list-page {
  padding-top: 30px;
  min-height: 60vh;
}

.list-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 20px;
}

.list-head .kicker {
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--sc-green-700);
}

.list-head h1 {
  margin: 3px 0 4px;
  font-size: 34px;
  font-weight: 800;
  letter-spacing: 2px;
}

.list-head p {
  color: var(--sc-muted);
  font-size: 14px;
}

.list-search {
  width: 360px;
  flex-shrink: 0;
  padding-bottom: 4px;
}

.list-search :deep(.el-input__wrapper) {
  border-radius: 999px 0 0 999px;
  padding-left: 16px;
}

.list-search :deep(.el-input-group__append) {
  border-radius: 0 999px 999px 0;
  background: var(--sc-green-700);
  color: #fff;
  border: none;
  box-shadow: none;
  padding: 0 16px;
}

.list-search :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.filter-panel {
  padding: 18px 22px;
  margin-bottom: 24px;
  box-shadow: var(--sc-shadow-soft);
  background: #fff;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.filter-row.second {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #eee8dc;
}

.filter-label {
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  color: #819085;
  letter-spacing: 1px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 16px;
  border-radius: 999px;
  border: 1px solid #e5e9df;
  background: #fafbf8;
  color: #405446;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}

.chip:hover {
  border-color: var(--sc-green-600);
  color: var(--sc-green-700);
}

.chip.active {
  background: var(--sc-green-700);
  border-color: var(--sc-green-700);
  color: #fff;
  box-shadow: 0 6px 14px rgba(47, 125, 79, 0.22);
}

.chip-icon {
  font-size: 15px;
}

.sort-select {
  width: 150px;
}

.result-count {
  margin-left: auto;
  font-size: 13px;
  color: var(--sc-muted);
}

.result-count b {
  color: var(--sc-orange);
  font-size: 16px;
  padding: 0 2px;
}

.list-main {
  min-height: 280px;
}

.empty-wrap {
  background: #fff;
  border-radius: 20px;
}

@media (max-width: 768px) {
  .list-page {
    padding-top: 16px;
  }
  .list-head {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    margin-bottom: 14px;
  }
  .list-head h1 {
    font-size: 27px;
  }
  .list-head p {
    font-size: 13px;
  }
  .list-search {
    width: 100%;
  }
  .filter-panel {
    padding: 12px 14px;
    margin-bottom: 14px;
    border-radius: 16px;
  }
  .filter-row {
    gap: 8px;
  }
  .filter-label {
    display: none;
  }
  .chip {
    padding: 5px 11px;
    font-size: 13px;
  }
  .sort-select {
    width: 128px;
  }
  .sort-select :deep(.el-select__wrapper) {
    min-height: 32px;
    font-size: 13px;
  }
  .result-count {
    font-size: 12px;
    margin-left: 0;
    flex: 1;
    text-align: right;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
