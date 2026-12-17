<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, splitParagraphs } from '../../utils/format'

const route = useRoute()
const loading = ref(true)
const failed = ref(false)
const news = ref(null)
const paragraphs = computed(() => splitParagraphs(news.value?.content))

async function load() {
  loading.value = true
  failed.value = false
  try {
    news.value = await http.get(`/news/${route.params.id}`)
    document.title = `${news.value.title} · 汕尾优选`
  } catch (e) {
    failed.value = true
    news.value = null
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.id,
  (id) => {
    if (id && route.name === 'news-detail') load()
  }
)

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="news-detail-page page-wrap">
    <nav class="crumb">
      <router-link to="/">首页</router-link><span>/</span>
      <router-link to="/news">助农资讯</router-link><span>/</span>
      <b>资讯详情</b>
    </nav>

    <div v-if="failed" class="card">
      <EmptyBox icon="📰" text="这篇资讯不存在或已被删除" action-text="返回资讯列表" @action="$router.push('/news')" />
    </div>

    <article v-else-if="news" class="article card">
      <header class="article-head">
        <span class="article-tag">{{ news.category }}</span>
        <h1>{{ news.title }}</h1>
        <p v-if="news.summary" class="article-summary">{{ news.summary }}</p>
        <div class="article-meta">
          <span>作者：{{ news.author || '汕尾优选编辑部' }}</span>
          <span>{{ dateText(news.createdAt) }}</span>
          <span><el-icon><View /></el-icon> {{ news.views || 0 }} 阅读</span>
        </div>
      </header>
      <img v-if="news.cover" class="article-cover" :src="news.cover" :alt="news.title" />
      <div class="article-content">
        <p v-for="(p, i) in paragraphs" :key="i" :class="{ lead: i === 0 }">{{ p }}</p>
      </div>
      <div class="article-foot">
        <span>—— 完 ——</span>
        <el-button round plain type="primary" @click="$router.push('/news')">返回资讯列表</el-button>
      </div>
    </article>
  </div>
</template>

<style scoped>
.news-detail-page {
  padding-top: 18px;
  padding-bottom: 20px;
  min-height: 60vh;
}

.crumb {
  display: flex;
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
}

.article {
  max-width: 880px;
  margin: 0 auto;
  padding: 38px 48px 32px;
}

.article-head {
  text-align: center;
}

.article-tag {
  display: inline-block;
  padding: 3px 14px;
  border-radius: 999px;
  background: var(--sw-green-100);
  color: var(--sw-green-800);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 1px;
}

.article-head h1 {
  margin: 14px 0 10px;
  font-size: 32px;
  line-height: 1.45;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.article-summary {
  max-width: 680px;
  margin: 0 auto;
  font-size: 14px;
  line-height: 1.8;
  color: #77877c;
}

.article-meta {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px 20px;
  margin-top: 16px;
  font-size: 12px;
  color: #9ba79e;
}

.article-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.article-cover {
  width: 100%;
  margin-top: 26px;
  border-radius: 18px;
  aspect-ratio: 16 / 8;
  object-fit: cover;
}

.article-content {
  margin-top: 28px;
}

.article-content p {
  margin-top: 18px;
  font-size: 16px;
  line-height: 2.1;
  color: #33473a;
  letter-spacing: 0.2px;
  text-align: justify;
}

.article-content p.lead {
  font-size: 16px;
}

.article-content p.lead::first-letter {
  font-size: 38px;
  font-weight: 800;
  color: var(--sw-green-700);
  float: left;
  line-height: 1;
  margin: 3px 8px 0 0;
}

.article-foot {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 18px;
  margin-top: 36px;
  padding-top: 22px;
  border-top: 1px dashed #e8e2d5;
  font-size: 12px;
  color: #a8b3a9;
}

@media (max-width: 768px) {
  .news-detail-page {
    padding-top: 10px;
  }
  .article {
    padding: 24px 18px 22px;
    border-radius: 18px;
  }
  .article-head h1 {
    font-size: 23px;
    line-height: 1.5;
  }
  .article-summary {
    font-size: 13px;
  }
  .article-cover {
    margin-top: 18px;
    border-radius: 13px;
  }
  .article-content {
    margin-top: 18px;
  }
  .article-content p {
    font-size: 15px;
    line-height: 1.95;
    margin-top: 14px;
  }
}
</style>
