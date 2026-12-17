<script setup>
import { onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateOnly } from '../../utils/format'

const tabs = [
  { label: '全部资讯', value: '' },
  { label: '助农新闻', value: '助农新闻' },
  { label: '农业科普', value: '农业科普' },
]

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 9
const loading = ref(true)
const category = ref('')
const keywordInput = ref('')
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const data = await http.get('/news', {
      params: {
        page: page.value,
        size,
        category: category.value || undefined,
        keyword: keyword.value || undefined,
      },
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changeCategory(value) {
  if (category.value === value) return
  category.value = value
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

onMounted(load)
</script>

<template>
  <div class="news-page page-wrap">
    <header class="news-head">
      <div>
        <div class="kicker">NEWS &amp; STORIES</div>
        <h1>助农资讯</h1>
        <p>记录山池的丰收与蜕变，也分享田间地头的农业知识。</p>
      </div>
      <div class="news-search">
        <el-input v-model="keywordInput" placeholder="搜索资讯标题…" clearable size="large" @keyup.enter="doSearch" @clear="doSearch">
          <template #append>
            <el-button :icon="Search" aria-label="搜索资讯" @click="doSearch" />
          </template>
        </el-input>
      </div>
    </header>

    <div class="news-tabs card">
      <button
        v-for="t in tabs"
        :key="t.value"
        type="button"
        class="news-tab"
        :class="{ active: category === t.value }"
        @click="changeCategory(t.value)"
      >
        {{ t.label }}
      </button>
      <span class="news-total">共 {{ total }} 篇</span>
    </div>

    <div v-loading="loading" class="news-main">
      <div v-if="list.length" class="news-grid">
        <router-link v-for="n in list" :key="n.id" :to="`/news/${n.id}`" class="news-card">
          <div class="news-cover">
            <img :src="n.cover" :alt="n.title" loading="lazy" />
            <span class="news-tag">{{ n.category }}</span>
          </div>
          <div class="news-body">
            <h2 class="line-clamp-2">{{ n.title }}</h2>
            <p class="line-clamp-3">{{ n.summary }}</p>
            <div class="news-meta">
              <span>{{ dateOnly(n.createdAt) }}</span>
              <span><el-icon><View /></el-icon> {{ n.views || 0 }} 阅读</span>
            </div>
          </div>
        </router-link>
      </div>
      <div v-else-if="!loading" class="card">
        <EmptyBox icon="📰" text="没有找到相关资讯，换个关键词试试吧" />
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
.news-page {
  padding-top: 30px;
  min-height: 60vh;
}

.news-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.news-head .kicker {
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--sc-green-700);
}

.news-head h1 {
  margin: 3px 0 4px;
  font-size: 34px;
  font-weight: 800;
  letter-spacing: 2px;
}

.news-head p {
  font-size: 14px;
  color: var(--sc-muted);
}

.news-search {
  width: 340px;
  flex-shrink: 0;
}

.news-search :deep(.el-input__wrapper) {
  border-radius: 999px 0 0 999px;
  padding-left: 16px;
}

.news-search :deep(.el-input-group__append) {
  border-radius: 0 999px 999px 0;
  background: var(--sc-green-700);
  color: #fff;
  border: none;
  box-shadow: none;
  padding: 0 16px;
}

.news-search :deep(.el-input-group__append .el-button) {
  color: #fff;
}

.news-tabs {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  margin-bottom: 22px;
  border-radius: 16px;
}

.news-tab {
  border: none;
  background: transparent;
  padding: 8px 18px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 700;
  color: #5c6f62;
  cursor: pointer;
  font-family: inherit;
}

.news-tab:hover {
  background: var(--sc-green-50);
}

.news-tab.active {
  background: var(--sc-green-700);
  color: #fff;
  box-shadow: 0 6px 14px rgba(47, 125, 79, 0.22);
}

.news-total {
  margin-left: auto;
  padding-right: 8px;
  font-size: 12px;
  color: #9ba79e;
}

.news-main {
  min-height: 240px;
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

.news-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 22px;
  background: #fff;
  box-shadow: var(--sc-shadow-soft);
  transition: transform 0.25s, box-shadow 0.25s;
}

.news-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 18px 38px rgba(31, 81, 55, 0.13);
}

.news-cover {
  position: relative;
  aspect-ratio: 16 / 9;
  overflow: hidden;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s;
}

.news-card:hover .news-cover img {
  transform: scale(1.04);
}

.news-tag {
  position: absolute;
  left: 12px;
  top: 12px;
  padding: 3px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--sc-green-800);
  font-size: 12px;
  font-weight: 700;
}

.news-body {
  padding: 16px 18px 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.news-body h2 {
  font-size: 18px;
  line-height: 1.5;
  font-weight: 800;
  min-height: 54px;
}

.news-body p {
  margin-top: 7px;
  font-size: 13px;
  line-height: 1.8;
  color: var(--sc-muted);
  min-height: 70px;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid #f1eee6;
  font-size: 12px;
  color: #99a59b;
}

.news-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 1024px) {
  .news-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }
}

@media (max-width: 768px) {
  .news-page {
    padding-top: 16px;
  }
  .news-head {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    margin-bottom: 14px;
  }
  .news-head h1 {
    font-size: 27px;
  }
  .news-head p {
    font-size: 13px;
  }
  .news-search {
    width: 100%;
  }
  .news-tabs {
    overflow-x: auto;
    margin-bottom: 14px;
  }
  .news-tab {
    white-space: nowrap;
    padding: 7px 14px;
    font-size: 13px;
  }
  .news-grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }
  .news-body h2 {
    font-size: 17px;
    min-height: 0;
  }
  .news-body p {
    min-height: 0;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
