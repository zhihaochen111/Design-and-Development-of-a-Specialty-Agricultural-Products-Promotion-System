<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../../api/http'
import ProductCard from '../../components/ProductCard.vue'
import { useIsMobile } from '../../composables/useIsMobile'
import { dateOnly } from '../../utils/format'

const router = useRouter()
const isMobile = useIsMobile()
const loading = ref(true)
const banners = ref([])
const categories = ref([])
const hotProducts = ref([])
const newsList = ref([])
const farmers = ref([])
const stats = ref({ farmerCount: 0, productCount: 0, orderCount: 0 })

const catThemes = {
  1: { cls: 'cat-water', desc: '清溪活水\n鲜味直达' },
  2: { cls: 'cat-fruit', desc: '云岭果园\n当季鲜甜' },
  3: { cls: 'cat-farm', desc: '梯田好物\n农家手作' },
}

const themeOf = (cat) => catThemes[cat.id] || { cls: 'cat-farm', desc: '山池特产\n原产地直发' }

const statItems = computed(() => [
  { value: stats.value.farmerCount, suffix: '户', label: '入驻农户' },
  { value: stats.value.productCount, suffix: '款', label: '上架好物' },
  { value: stats.value.orderCount, suffix: '件', label: '累计助农成交' },
  { value: '100', suffix: '%', label: '源头可溯源' },
])

async function load() {
  loading.value = true
  try {
    const data = await http.get('/home')
    banners.value = data.banners || []
    categories.value = data.categories || []
    hotProducts.value = data.hotProducts || []
    newsList.value = data.news || []
    farmers.value = data.farmers || []
    stats.value = data.stats || stats.value
  } finally {
    loading.value = false
  }
}

function goBanner(link) {
  if (link && link.startsWith('/')) router.push(link)
}

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="home">
    <section class="page-wrap hero">
      <el-carousel
        v-if="banners.length"
        height="420px"
        :interval="5200"
        arrow="hover"
      >
        <el-carousel-item v-for="b in banners" :key="b.id" @click="goBanner(b.link)">
          <img :src="b.image" :alt="b.title" class="hero-img" />
        </el-carousel-item>
      </el-carousel>
      <div v-else class="hero-fallback">
        <span class="kicker">SHANCHI SELECT</span>
        <h1>山池好物，从田间到餐桌</h1>
        <p>甄选山池地区特色农产品，每一份都有源头可溯。</p>
      </div>
    </section>

    <section class="page-wrap">
      <div class="stat-strip card">
        <div v-for="item in statItems" :key="item.label" class="stat-item">
          <div class="stat-value">{{ item.value }}<small>{{ item.suffix }}</small></div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </section>

    <section class="page-wrap section category-section">
      <div class="section-head">
        <div>
          <div class="kicker">CATEGORIES</div>
          <h2>按分类，逛山池</h2>
        </div>
        <router-link to="/products" class="link-more">全部好物 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="category-grid">
        <button
          v-for="(c, i) in categories"
          :key="c.id"
          type="button"
          class="category-card"
          :class="themeOf(c).cls"
          @click="router.push({ path: '/products', query: { categoryId: c.id } })"
        >
          <div class="cat-icon">{{ c.icon || '🌿' }}</div>
          <div class="cat-info">
            <h3>{{ c.name }}</h3>
            <p>{{ themeOf(c).desc }}</p>
          </div>
          <span class="cat-arrow"><el-icon><ArrowRight /></el-icon></span>
          <span class="cat-index">0{{ i + 1 }}</span>
        </button>
        <router-link v-if="categories.length" to="/products" class="category-card cat-all">
          <div class="cat-icon">🧺</div>
          <div class="cat-info">
            <h3>全部好物</h3>
            <p>一次逛遍<br />山池特产</p>
          </div>
          <span class="cat-arrow"><el-icon><ArrowRight /></el-icon></span>
          <span class="cat-index">ALL</span>
        </router-link>
      </div>
    </section>

    <section class="page-wrap section">
      <div class="section-head">
        <div>
          <div class="kicker">WEEKLY PICKS</div>
          <h2>本周推荐 · 当季正当鲜</h2>
          <p class="sub">农户直发，从枝头、田间到您的餐桌</p>
        </div>
        <router-link to="/products" class="link-more">查看更多 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="grid-products">
        <ProductCard v-for="p in hotProducts.slice(0, 8)" :key="p.id" :product="p" />
      </div>
    </section>

    <section class="page-wrap trace-band-section">
      <div class="trace-band">
        <div class="trace-text">
          <div class="kicker">TRACEABLE · 全程可溯</div>
          <h2>每一份山池好物<br />都有迹可循</h2>
          <p>从一颗果树的施肥、灌溉，到一尾鱼的生长水域，农户把农事记录搬上云端，让您买得明白、吃得放心。</p>
          <div class="trace-steps">
            <span><b>01</b> 产地直供</span>
            <span><b>02</b> 全程溯源</span>
            <span><b>03</b> 当季现发</span>
          </div>
          <router-link to="/products" class="trace-btn">去逛逛山池好物 <el-icon><ArrowRight /></el-icon></router-link>
        </div>
        <div class="trace-card">
          <div class="trace-card-head">
            <span class="dot"></span> 山池脐橙 · 生长档案
          </div>
          <ul class="trace-line">
            <li><span>01</span><div><b>产地环境</b><small>云岭镇 · 海拔 620 米 · 年均日照 1800h</small></div></li>
            <li><span>02</span><div><b>施肥记录</b><small>腐熟羊粪有机肥 + 菜籽饼，不施化学氮肥</small></div></li>
            <li><span>03</span><div><b>质量检测</b><small>农残快检合格 · SC-JC-2026-018</small></div></li>
            <li><span>04</span><div><b>现摘现发</b><small>树上自然成熟 · 48 小时内发出</small></div></li>
          </ul>
        </div>
      </div>
    </section>

    <section v-if="farmers.length" class="page-wrap section">
      <div class="section-head">
        <div>
          <div class="kicker">FARMERS</div>
          <h2>认识山池的新农人</h2>
        </div>
      </div>
      <div class="farmer-grid">
        <router-link v-for="f in farmers" :key="f.id" :to="`/shops/${f.id}`" class="farmer-card">
          <img :src="f.shopLogo || f.avatar || '/assets/avatars/avatar-farmer-1.svg'" :alt="f.shopName" class="farmer-logo" />
          <div class="farmer-info">
            <h3>{{ f.shopName }}</h3>
            <div class="farmer-meta">
              <span>{{ f.nickname }}</span>
              <span>·</span>
              <span>在售 {{ f.productCount }} 款</span>
            </div>
            <p class="line-clamp-2">{{ f.shopDesc || '山池地区生态种植、养殖的用心农人。' }}</p>
          </div>
          <span class="farmer-go"><el-icon><ArrowRight /></el-icon></span>
        </router-link>
      </div>
    </section>

    <section class="page-wrap section news-section">
      <div class="section-head">
        <div>
          <div class="kicker">NEWS &amp; STORIES</div>
          <h2>助农资讯 · 田间故事</h2>
        </div>
        <router-link to="/news" class="link-more">更多资讯 <el-icon><ArrowRight /></el-icon></router-link>
      </div>
      <div class="news-grid">
        <router-link v-for="n in newsList" :key="n.id" :to="`/news/${n.id}`" class="news-card">
          <div class="news-cover">
            <img :src="n.cover" :alt="n.title" loading="lazy" />
            <span class="news-tag">{{ n.category }}</span>
          </div>
          <div class="news-body">
            <h3 class="line-clamp-2">{{ n.title }}</h3>
            <p class="line-clamp-2">{{ n.summary }}</p>
            <div class="news-meta">
              <span>{{ dateOnly(n.createdAt) }}</span>
              <span><el-icon><View /></el-icon> {{ n.views || 0 }}</span>
            </div>
          </div>
        </router-link>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home {
  min-height: 60vh;
  padding-bottom: 12px;
}

.hero {
  padding-top: 22px;
}

.hero :deep(.el-carousel) {
  border-radius: 28px;
  overflow: hidden;
  box-shadow: 0 22px 50px rgba(31, 81, 55, 0.16);
}

.hero :deep(.el-carousel__container) {
  height: clamp(150px, 35vw, 420px) !important;
}

.hero :deep(.el-carousel__item) {
  cursor: pointer;
}

.hero-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-fallback {
  min-height: 320px;
  border-radius: 28px;
  padding: 60px 44px;
  color: #fff;
  background: linear-gradient(120deg, #3e8e5e, #1f5e3f);
}

.hero-fallback .kicker {
  letter-spacing: 4px;
  opacity: 0.85;
}

.hero-fallback h1 {
  margin: 10px 0;
  font-size: 44px;
}

.stat-strip {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  margin-top: 18px;
  padding: 20px 10px;
  background: #fff;
  border-radius: 22px;
  box-shadow: var(--sc-shadow-soft);
}

.stat-item {
  text-align: center;
  border-right: 1px solid #eef1ea;
}

.stat-item:last-child {
  border-right: none;
}

.stat-value {
  font-size: 30px;
  font-weight: 800;
  color: var(--sc-green-800);
  line-height: 1.2;
  letter-spacing: -0.5px;
}

.stat-value small {
  font-size: 14px;
  font-weight: 600;
  margin-left: 2px;
  color: var(--sc-green-600);
}

.stat-label {
  margin-top: 3px;
  font-size: 13px;
  color: var(--sc-muted);
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.category-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 22px 20px;
  border: none;
  border-radius: 22px;
  text-align: left;
  color: #fff;
  cursor: pointer;
  overflow: hidden;
  min-height: 126px;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  box-shadow: 0 10px 24px rgba(31, 81, 55, 0.12);
  font-family: inherit;
}

.category-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 18px 34px rgba(31, 81, 55, 0.2);
}

.cat-water {
  background: linear-gradient(135deg, #4bb6c4, #0e6c86);
}

.cat-fruit {
  background: linear-gradient(135deg, #ffb347, #e9621a);
}

.cat-farm {
  background: linear-gradient(135deg, #8ec27f, #2f7d4f);
}

.cat-all {
  background: linear-gradient(135deg, #f3d59a, #caa25a);
}

.cat-icon {
  width: 58px;
  height: 58px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.2);
  font-size: 30px;
}

.cat-info h3 {
  font-size: 21px;
  font-weight: 800;
  letter-spacing: 1px;
}

.cat-info p {
  margin-top: 2px;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-line;
  opacity: 0.85;
}

.cat-arrow {
  position: absolute;
  right: 14px;
  bottom: 14px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  font-size: 14px;
}

.cat-index {
  position: absolute;
  top: 8px;
  right: 14px;
  font-size: 28px;
  font-weight: 800;
  opacity: 0.18;
  letter-spacing: 1px;
}

.trace-band-section {
  margin-top: 40px;
}

.trace-band {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 40px;
  align-items: center;
  padding: 46px 50px;
  border-radius: 30px;
  background: radial-gradient(circle at 85% 15%, #3f8f60 0%, #1f5137 45%, #163f2c 100%);
  color: #fff;
  box-shadow: 0 24px 50px rgba(22, 63, 44, 0.28);
}

.trace-band::after {
  content: '';
  position: absolute;
  right: -120px;
  bottom: -180px;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 60px solid rgba(255, 255, 255, 0.04);
}

.trace-text {
  position: relative;
  z-index: 1;
}

.trace-text .kicker {
  color: #ffd98a;
  font-size: 13px;
  letter-spacing: 3px;
  font-weight: 700;
}

.trace-text h2 {
  margin: 10px 0 14px;
  font-size: 36px;
  line-height: 1.3;
  font-weight: 800;
  letter-spacing: 1px;
}

.trace-text p {
  max-width: 540px;
  color: rgba(255, 255, 255, 0.72);
  line-height: 1.9;
  font-size: 14px;
}

.trace-steps {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin: 20px 0 24px;
}

.trace-steps span {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.1);
  font-size: 13px;
  color: rgba(255, 255, 255, 0.9);
}

.trace-steps b {
  color: #ffd98a;
  font-size: 12px;
}

.trace-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 11px 24px;
  border-radius: 999px;
  background: #ffd166;
  color: #3d2b0a;
  font-weight: 800;
  font-size: 15px;
}

.trace-btn:hover {
  background: #ffdf8d;
}

.trace-card {
  position: relative;
  z-index: 1;
  border-radius: 22px;
  padding: 20px 22px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(6px);
}

.trace-card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  font-size: 15px;
  padding-bottom: 13px;
  border-bottom: 1px dashed rgba(255, 255, 255, 0.2);
}

.trace-card-head .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #ffd166;
  box-shadow: 0 0 0 4px rgba(255, 209, 102, 0.2);
}

.trace-line {
  margin-top: 6px;
}

.trace-line li {
  display: flex;
  gap: 12px;
  padding: 10px 0;
}

.trace-line li > span {
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 209, 102, 0.16);
  color: #ffd98a;
  font-size: 11px;
  font-weight: 800;
}

.trace-line b {
  display: block;
  font-size: 14px;
}

.trace-line small {
  color: rgba(255, 255, 255, 0.62);
  font-size: 12px;
  line-height: 1.6;
}

.farmer-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.farmer-card {
  position: relative;
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 18px 20px;
  border-radius: 22px;
  background: #fff;
  box-shadow: var(--sc-shadow-soft);
  transition: transform 0.25s, box-shadow 0.25s;
}

.farmer-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 34px rgba(31, 81, 55, 0.12);
}

.farmer-logo {
  width: 72px;
  height: 72px;
  border-radius: 20px;
  object-fit: cover;
  flex-shrink: 0;
}

.farmer-info {
  min-width: 0;
  padding-right: 26px;
}

.farmer-info h3 {
  font-size: 18px;
  font-weight: 800;
}

.farmer-meta {
  display: flex;
  gap: 6px;
  font-size: 12px;
  color: var(--sc-green-700);
  margin: 2px 0 5px;
}

.farmer-info p {
  font-size: 13px;
  color: var(--sc-muted);
  line-height: 1.6;
}

.farmer-go {
  position: absolute;
  right: 16px;
  bottom: 16px;
  color: #a6b3a9;
  font-size: 16px;
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.news-card {
  border-radius: 20px;
  overflow: hidden;
  background: #fff;
  box-shadow: var(--sc-shadow-soft);
  display: flex;
  flex-direction: column;
  transition: transform 0.25s, box-shadow 0.25s;
}

.news-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 34px rgba(31, 81, 55, 0.13);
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
  left: 10px;
  top: 10px;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--sc-green-800);
  font-size: 11px;
  font-weight: 700;
}

.news-body {
  padding: 13px 14px 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.news-body h3 {
  font-size: 15px;
  font-weight: 800;
  line-height: 1.5;
  min-height: 45px;
}

.news-body p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--sc-muted);
  line-height: 1.6;
  min-height: 38px;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  padding-top: 9px;
  border-top: 1px solid #f1eee6;
  font-size: 11px;
  color: #98a49a;
}

.news-meta span {
  display: inline-flex;
  align-items: center;
  gap: 3px;
}

@media (max-width: 1024px) {
  .category-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .news-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .trace-band {
    padding: 34px 32px;
    gap: 26px;
  }
  .trace-text h2 {
    font-size: 30px;
  }
}

@media (max-width: 768px) {
  .hero {
    padding-top: 12px;
  }
  .hero :deep(.el-carousel) {
    border-radius: 18px;
  }
  .stat-strip {
    grid-template-columns: repeat(2, 1fr);
    padding: 14px 6px;
    margin-top: 10px;
    gap: 12px 0;
  }
  .stat-item:nth-child(2) {
    border-right: none;
  }
  .stat-value {
    font-size: 23px;
  }
  .category-grid {
    gap: 10px;
  }
  .category-card {
    min-height: 100px;
    padding: 14px 12px;
    border-radius: 16px;
    gap: 10px;
  }
  .cat-icon {
    width: 44px;
    height: 44px;
    border-radius: 13px;
    font-size: 23px;
  }
  .cat-info h3 {
    font-size: 16px;
  }
  .cat-info p {
    font-size: 11px;
  }
  .cat-index {
    font-size: 20px;
    right: 10px;
  }
  .trace-band {
    grid-template-columns: 1fr;
    padding: 24px 20px;
    border-radius: 22px;
    gap: 22px;
  }
  .trace-text h2 {
    font-size: 25px;
  }
  .trace-text p {
    font-size: 13px;
    line-height: 1.8;
  }
  .trace-card {
    padding: 16px;
  }
  .farmer-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  .farmer-card {
    padding: 14px;
    border-radius: 16px;
    gap: 12px;
  }
  .farmer-logo {
    width: 56px;
    height: 56px;
    border-radius: 15px;
  }
  .farmer-info h3 {
    font-size: 16px;
  }
  .news-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }
  .news-card {
    border-radius: 14px;
  }
  .news-body {
    padding: 10px;
  }
  .news-body h3 {
    font-size: 13px;
    min-height: 39px;
  }
  .news-body p {
    display: none;
  }
  .news-meta {
    margin-top: 6px;
    padding-top: 6px;
  }
  .news-tag {
    font-size: 10px;
    left: 6px;
    top: 6px;
    padding: 1px 8px;
  }
  .section-head .sub {
    display: none;
  }
  .section-head h2 {
    font-size: 21px;
  }
  .trace-band-section {
    margin-top: 26px;
  }
}

@media (max-width: 360px) {
  .category-grid {
    grid-template-columns: 1fr;
  }
}
</style>
