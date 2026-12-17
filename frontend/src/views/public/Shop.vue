<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import http from '../../api/http'
import ProductCard from '../../components/ProductCard.vue'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateOnly } from '../../utils/format'

const route = useRoute()
const loading = ref(true)
const failed = ref(false)
const shop = ref(null)

async function load() {
  loading.value = true
  failed.value = false
  try {
    shop.value = await http.get(`/shops/${route.params.id}`)
    document.title = `${shop.value.farmer.shopName} · 山池优选`
  } catch (e) {
    failed.value = true
    shop.value = null
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.id,
  (id) => {
    if (id && route.name === 'shop') load()
  }
)

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="shop-page page-wrap">
    <nav class="crumb">
      <router-link to="/">首页</router-link><span>/</span>
      <router-link to="/products">山池好物</router-link><span>/</span>
      <b>农户店铺</b>
    </nav>

    <EmptyBox v-if="failed" icon="🏡" text="没有找到这家农户店铺" action-text="返回首页" @action="$router.push('/')" />

    <template v-else-if="shop">
      <section class="shop-hero">
        <div class="shop-identity">
          <img
            class="shop-logo"
            :src="shop.farmer.shopLogo || shop.farmer.avatar || '/assets/avatars/avatar-default.svg'"
            :alt="shop.farmer.shopName"
          />
          <div class="shop-info">
            <div class="badge">✓ 已通过平台资质审核</div>
            <h1>{{ shop.farmer.shopName }}</h1>
            <p class="owner">主理人 · {{ shop.farmer.nickname }}</p>
            <p class="desc">{{ shop.farmer.shopDesc || '山池地区用心种养的新农人。' }}</p>
          </div>
        </div>
        <div class="shop-stats">
          <div><b>{{ shop.productCount }}</b><span>在售好物</span></div>
          <div><b>{{ shop.totalSales }}</b><span>累计售出</span></div>
          <div><b>{{ shop.notices?.length || 0 }}</b><span>店铺公告</span></div>
        </div>
        <span class="hero-deco">🌾</span>
      </section>

      <section v-if="shop.notices?.length" class="panel notices-panel">
        <h2 class="panel-title">📢 店铺公告</h2>
        <div class="notices-grid">
          <div v-for="n in shop.notices" :key="n.id" class="notice-item">
            <div class="notice-top">
              <b>{{ n.title }}</b>
              <span>{{ dateOnly(n.createdAt) }}</span>
            </div>
            <p>{{ n.content }}</p>
          </div>
        </div>
      </section>

      <section class="section shop-products">
        <div class="section-head">
          <div>
            <div class="kicker">STORE GOODS</div>
            <h2>本店好物</h2>
          </div>
          <span class="muted small">共 {{ shop.products.length }} 款在售</span>
        </div>
        <div v-if="shop.products.length" class="grid-products">
          <ProductCard v-for="p in shop.products" :key="p.id" :product="p" />
        </div>
        <EmptyBox v-else icon="🧺" text="这家店铺的好物正在准备上架" />
      </section>
    </template>
  </div>
</template>

<style scoped>
.shop-page {
  padding-top: 18px;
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
  color: var(--sc-green-700);
}

.crumb b {
  color: #3d4f44;
}

.shop-hero {
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 26px;
  flex-wrap: wrap;
  padding: 34px 38px;
  border-radius: 28px;
  background: radial-gradient(circle at 92% 8%, #428f62 0%, #1f5137 46%, #163f2c 100%);
  color: #fff;
  box-shadow: 0 20px 44px rgba(22, 63, 44, 0.24);
}

.hero-deco {
  position: absolute;
  right: 18px;
  bottom: -32px;
  font-size: 180px;
  opacity: 0.08;
  transform: rotate(-12deg);
  pointer-events: none;
}

.shop-identity {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 20px;
  align-items: center;
  min-width: 0;
}

.shop-logo {
  width: 96px;
  height: 96px;
  border-radius: 26px;
  object-fit: cover;
  box-shadow: 0 12px 26px rgba(0, 0, 0, 0.22);
  flex-shrink: 0;
}

.badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 209, 102, 0.18);
  color: #ffd98a;
  font-size: 11px;
  font-weight: 700;
}

.shop-info h1 {
  margin: 5px 0 1px;
  font-size: 31px;
  font-weight: 800;
  letter-spacing: 1px;
}

.owner {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.desc {
  margin-top: 8px;
  max-width: 560px;
  font-size: 14px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
}

.shop-stats {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 26px;
  padding: 14px 24px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.15);
}

.shop-stats div {
  text-align: center;
}

.shop-stats b {
  display: block;
  font-size: 27px;
  font-weight: 800;
  line-height: 1.2;
  color: #ffd98a;
}

.shop-stats span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.notices-panel {
  margin-top: 20px;
}

.notices-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.notice-item {
  padding: 14px 16px;
  border-radius: 14px;
  background: #f8faf6;
  border: 1px solid #eef2ea;
}

.notice-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: baseline;
}

.notice-top b {
  font-size: 14px;
  color: var(--sc-green-800);
}

.notice-top span {
  flex-shrink: 0;
  font-size: 11px;
  color: #9ba79e;
}

.notice-item p {
  margin-top: 6px;
  font-size: 13px;
  line-height: 1.8;
  color: #65766a;
}

.shop-products {
  padding-top: 30px;
}

@media (max-width: 768px) {
  .shop-page {
    padding-top: 10px;
  }
  .shop-hero {
    padding: 20px 16px;
    border-radius: 20px;
    gap: 16px;
  }
  .shop-identity {
    gap: 13px;
  }
  .shop-logo {
    width: 66px;
    height: 66px;
    border-radius: 18px;
  }
  .shop-info h1 {
    font-size: 22px;
  }
  .desc {
    font-size: 13px;
  }
  .shop-stats {
    width: 100%;
    justify-content: space-around;
    gap: 8px;
    padding: 10px 8px;
  }
  .shop-stats b {
    font-size: 22px;
  }
  .notices-grid {
    grid-template-columns: 1fr;
  }
  .notices-panel {
    margin-top: 12px;
  }
  .shop-products {
    padding-top: 20px;
  }
}
</style>
