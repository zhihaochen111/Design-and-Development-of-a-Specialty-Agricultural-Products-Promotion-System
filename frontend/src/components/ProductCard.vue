<script setup>
import { computed } from 'vue'
import { money } from '../utils/format'

const props = defineProps({
  product: { type: Object, required: true },
  showRemove: { type: Boolean, default: false },
})
const emit = defineEmits(['remove'])

const link = computed(() => `/products/${props.product.id}`)
const unavailable = computed(
  () => props.product.auditStatus !== 'APPROVED' || props.product.status !== 'ON_SALE'
)
</script>

<template>
  <article class="product-card">
    <router-link :to="link" class="cover">
      <img :src="product.cover" :alt="product.name" loading="lazy" />
      <span class="category">{{ product.categoryName || '山池特产' }}</span>
      <span v-if="unavailable" class="unavailable">已下架</span>
    </router-link>
    <div class="body">
      <router-link :to="link" class="name">{{ product.name }}</router-link>
      <p class="subtitle line-clamp-2">{{ product.subtitle || product.origin || '山池地区原产地直发' }}</p>
      <div class="meta">
        <span class="origin">{{ product.origin || '山池县' }}</span>
        <span class="sales">已售 {{ product.sales || 0 }}</span>
      </div>
      <div class="foot">
        <div class="price">
          <span class="symbol">¥</span>{{ money(product.price) }}
          <span class="unit">/{{ product.unit }}</span>
        </div>
        <button v-if="showRemove" class="remove-btn" type="button" @click.stop="emit('remove', product)">
          取消收藏
        </button>
        <span v-else-if="product.stock !== undefined" class="stock" :class="{ low: product.stock < 10 }">
          {{ product.stock > 0 ? `库存 ${product.stock}` : '暂时售罄' }}
        </span>
      </div>
    </div>
  </article>
</template>

<style scoped>
.product-card {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 6px 24px rgba(31, 81, 55, 0.07);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 18px 38px rgba(31, 81, 55, 0.14);
}

.cover {
  position: relative;
  display: block;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: #e8efe9;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.product-card:hover .cover img {
  transform: scale(1.04);
}

.category {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--sc-green-800);
  font-size: 12px;
  font-weight: 700;
  padding: 3px 12px;
  border-radius: 999px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.unavailable {
  position: absolute;
  right: 12px;
  top: 12px;
  background: rgba(34, 49, 42, 0.8);
  color: #fff;
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 999px;
}

.body {
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.name {
  font-size: 17px;
  font-weight: 800;
  line-height: 1.4;
  color: var(--sc-ink);
}

.name:hover {
  color: var(--sc-green-700);
}

.subtitle {
  margin-top: 4px;
  font-size: 13px;
  color: var(--sc-muted);
  min-height: 39px;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 8px;
  font-size: 12px;
  color: #8a978e;
}

.origin {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.sales {
  white-space: nowrap;
}

.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 12px;
}

.price {
  font-size: 22px;
  line-height: 1;
}

.price .symbol {
  font-size: 15px;
}

.unit {
  color: #93a096;
  font-size: 12px;
  font-weight: 400;
}

.stock {
  font-size: 12px;
  color: #8a978e;
  white-space: nowrap;
}

.stock.low {
  color: var(--sc-orange);
}

.remove-btn {
  border: 1px solid var(--sc-border);
  background: #fff;
  color: #8a6a5c;
  border-radius: 999px;
  font-size: 12px;
  padding: 4px 10px;
  cursor: pointer;
}

.remove-btn:hover {
  border-color: var(--sc-orange);
  color: var(--sc-orange);
}

@media (max-width: 640px) {
  .product-card {
    border-radius: 14px;
  }
  .body {
    padding: 10px 10px 12px;
  }
  .name {
    font-size: 14px;
  }
  .subtitle {
    font-size: 12px;
    min-height: 34px;
    margin-top: 2px;
  }
  .meta {
    margin-top: 4px;
    font-size: 11px;
  }
  .sales {
    display: none;
  }
  .foot {
    margin-top: 8px;
    flex-wrap: wrap;
  }
  .price {
    font-size: 18px;
  }
  .unit {
    font-size: 11px;
  }
  .stock {
    display: none;
  }
  .category {
    top: 8px;
    left: 8px;
    font-size: 11px;
    padding: 2px 9px;
  }
}
</style>
