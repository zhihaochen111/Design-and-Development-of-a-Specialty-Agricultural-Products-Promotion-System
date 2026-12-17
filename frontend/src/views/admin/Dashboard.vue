<script setup>
import { computed, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import http from '../../api/http'
import ChartBox from '../../components/ChartBox.vue'
import { money } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const data = ref(null)

async function load() {
  loading.value = true
  try {
    data.value = await http.get('/admin/stats')
  } finally {
    loading.value = false
  }
}

const overview = computed(() => data.value?.overview || {})

const statCards = computed(() => [
  { label: '注册消费者', value: overview.value.userCount ?? 0, icon: '👥', unit: '人' },
  { label: '入驻农户', value: overview.value.farmerCount ?? 0, icon: '🌾', unit: '户' },
  { label: '农产品总数', value: overview.value.productCount ?? 0, icon: '🍊', unit: '款' },
  { label: '采购意向订单', value: overview.value.orderCount ?? 0, icon: '🧾', unit: '单' },
  { label: '累计成交金额', value: `¥${money(overview.value.totalSales)}`, icon: '💰', unit: '' },
])

const pendingItems = computed(() => [
  { label: '商品待审核', value: overview.value.pendingProductCount ?? 0, icon: '📦', to: '/admin/products', query: { auditStatus: 'PENDING' } },
  { label: '农户资质待审核', value: overview.value.pendingFarmerCount ?? 0, icon: '🧑‍🌾', to: '/admin/farmers', query: { farmStatus: 'PENDING' } },
  { label: '评价待审核', value: overview.value.pendingReviewCount ?? 0, icon: '✍️', to: '/admin/reviews', query: { status: 'PENDING' } },
  { label: '反馈待处理', value: overview.value.pendingFeedbackCount ?? 0, icon: '💌', to: '/admin/feedbacks', query: { status: 'PENDING' } },
])

const pieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(16, 42, 30, .95)',
    borderColor: 'rgba(255,255,255,.15)',
    textStyle: { color: '#f1f7f3' },
    formatter: '{b}<br/>商品数：{c} 款（{d}%）',
  },
  legend: {
    bottom: 0,
    left: 'center',
    icon: 'circle',
    itemWidth: 9,
    itemHeight: 9,
    textStyle: { color: 'rgba(255,255,255,.72)', fontSize: 12 },
  },
  series: [
    {
      name: '分类占比',
      type: 'pie',
      radius: ['46%', '69%'],
      center: ['50%', '44%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#143a29', borderWidth: 4, borderRadius: 9 },
      label: {
        show: true,
        color: 'rgba(255,255,255,.82)',
        fontSize: 12,
        formatter: '{b}\n{d}%',
        lineHeight: 17,
      },
      labelLine: { lineStyle: { color: 'rgba(255,255,255,.3)' } },
      data: data.value?.categoryPie || [],
      color: ['#4fc3a1', '#ffd166', '#ff9b6e', '#7fb3ff', '#b59bf2'],
    },
  ],
}))

const lineOption = computed(() => {
  const rows = data.value?.monthlyOrders || []
  return {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(16, 42, 30, .95)',
      borderColor: 'rgba(255,255,255,.15)',
      textStyle: { color: '#f1f7f3' },
      formatter: (params) => {
        const p = params[0]
        const row = rows[p.dataIndex]
        return `${row?.label || p.name}<br/>订单量：${p.value} 单<br/>订单金额：¥${money(row?.amount)}`
      },
    },
    grid: { left: 8, right: 18, top: 24, bottom: 6, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: rows.map((r) => r.month.slice(5) + '月'),
      axisLine: { lineStyle: { color: 'rgba(255,255,255,.16)' } },
      axisTick: { show: false },
      axisLabel: { color: 'rgba(255,255,255,.55)', fontSize: 11 },
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: 'rgba(255,255,255,.08)', type: 'dashed' } },
      axisLabel: { color: 'rgba(255,255,255,.55)', fontSize: 11 },
    },
    series: [
      {
        name: '月度订单量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: rows.map((r) => r.orders),
        lineStyle: { width: 3, color: '#ffd166' },
        itemStyle: { color: '#ffd166', borderColor: '#143a29', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255,209,102,.34)' },
            { offset: 1, color: 'rgba(255,209,102,.02)' },
          ]),
        },
        label: { show: true, color: 'rgba(255,255,255,.72)', fontSize: 11, position: 'top' },
      },
    ],
  }
})

const quickLinks = [
  { label: '用户管理', icon: 'User', to: '/admin/users' },
  { label: '分类管理', icon: 'Menu', to: '/admin/categories' },
  { label: '轮播图管理', icon: 'Picture', to: '/admin/banners' },
  { label: '资讯管理', icon: 'Document', to: '/admin/news' },
]

onMounted(load)
</script>

<template>
  <div v-loading="loading" class="admin-dash">
    <div class="screen-hero">
      <div>
        <span class="kicker">SHANWEI DATA CENTER</span>
        <h1>汕尾优选 · 平台数据大屏</h1>
        <p>实时掌握平台运营数据，洞察汕尾特色农产品与消费者之间的每一次连接。</p>
      </div>
      <div class="screen-time">
        <span>数据更新时间</span>
        <b>{{ data?.serverTime || '—' }}</b>
      </div>
    </div>

    <template v-if="data">
      <div class="screen-stats">
        <div v-for="c in statCards" :key="c.label" class="screen-stat">
          <span class="stat-icon">{{ c.icon }}</span>
          <div>
            <p>{{ c.label }}</p>
            <b>{{ c.value }}<small v-if="c.unit">{{ c.unit }}</small></b>
          </div>
        </div>
      </div>

      <div class="screen-chart-grid">
        <div class="screen-card">
          <div class="card-head">
            <div>
              <h2>农产品分类占比</h2>
              <p>平台审核通过的农产品按分类统计</p>
            </div>
            <span class="chip">PIE · 分类占比</span>
          </div>
          <ChartBox :option="pieOption" height="330px" />
        </div>
        <div class="screen-card">
          <div class="card-head">
            <div>
              <h2>月度订单量趋势</h2>
              <p>近 6 个月消费者提交的采购意向订单量</p>
            </div>
            <span class="chip">LINE · 月度趋势</span>
          </div>
          <ChartBox :option="lineOption" height="330px" />
        </div>
      </div>

      <div class="screen-bottom">
        <div class="screen-card pending-card">
          <div class="card-head">
            <div>
              <h2>待办审核</h2>
              <p>点击即可前往对应模块处理</p>
            </div>
          </div>
          <div class="pending-grid">
            <router-link
              v-for="item in pendingItems"
              :key="item.label"
              :to="{ path: item.to, query: item.query }"
              class="pending-item"
              :class="{ hot: item.value > 0 }"
            >
              <span class="pending-icon">{{ item.icon }}</span>
              <div>
                <p>{{ item.label }}</p>
                <b>{{ item.value }}<small>项</small></b>
              </div>
              <el-icon><ArrowRight /></el-icon>
            </router-link>
          </div>
        </div>

        <div class="screen-card quick-card">
          <div class="card-head">
            <div>
              <h2>快捷入口</h2>
              <p>常用内容管理模块</p>
            </div>
          </div>
          <div class="quick-grid">
            <button v-for="q in quickLinks" :key="q.to" type="button" @click="router.push(q.to)">
              <el-icon><component :is="q.icon" /></el-icon>
              <span>{{ q.label }}</span>
            </button>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.admin-dash {
  position: relative;
  overflow: hidden;
  border-radius: 24px;
  padding: 28px 30px 30px;
  color: #fff;
  min-height: 70vh;
  background:
    radial-gradient(circle at 88% 8%, rgba(79, 195, 161, 0.24), transparent 32%),
    radial-gradient(circle at 8% 92%, rgba(255, 209, 102, 0.1), transparent 30%),
    linear-gradient(150deg, #0e2c1f 0%, #143a29 46%, #0c281b 100%);
  box-shadow: 0 24px 50px rgba(10, 35, 24, 0.3);
}

.admin-dash::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: linear-gradient(180deg, rgba(0, 0, 0, 0.8), transparent 62%);
  pointer-events: none;
}

.screen-hero,
.screen-stats,
.screen-chart-grid,
.screen-bottom {
  position: relative;
  z-index: 1;
}

.screen-hero {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 20px;
}

.kicker {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 4px;
  color: #ffd98a;
}

.screen-hero h1 {
  margin: 5px 0 4px;
  font-size: 30px;
  font-weight: 800;
  letter-spacing: 2px;
}

.screen-hero p {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.55);
}

.screen-time {
  text-align: right;
  flex-shrink: 0;
}

.screen-time span {
  display: block;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.45);
  letter-spacing: 1px;
}

.screen-time b {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.82);
  font-variant-numeric: tabular-nums;
}

.screen-stats {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 14px;
}

.screen-stat {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 14px;
  border-radius: 15px;
  background: linear-gradient(150deg, rgba(255, 255, 255, 0.09), rgba(255, 255, 255, 0.035));
  border: 1px solid rgba(255, 255, 255, 0.09);
  backdrop-filter: blur(4px);
  min-width: 0;
}

.stat-icon {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: rgba(255, 209, 102, 0.13);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 19px;
  flex-shrink: 0;
}

.screen-stat p {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  white-space: nowrap;
}

.screen-stat b {
  display: block;
  font-size: 22px;
  font-weight: 800;
  line-height: 1.3;
  color: #fff;
  letter-spacing: 0.3px;
  white-space: nowrap;
}

.screen-stat small {
  font-size: 11px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.48);
  margin-left: 2px;
}

.screen-chart-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.2fr);
  gap: 14px;
  margin-bottom: 14px;
}

.screen-card {
  border-radius: 17px;
  padding: 16px 18px;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.075), rgba(255, 255, 255, 0.025));
  border: 1px solid rgba(255, 255, 255, 0.085);
  backdrop-filter: blur(4px);
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 4px;
}

.card-head h2 {
  font-size: 16px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.card-head p {
  margin-top: 2px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.44);
}

.chip {
  flex-shrink: 0;
  padding: 3px 9px;
  border-radius: 999px;
  background: rgba(255, 209, 102, 0.1);
  color: #ffd98a;
  font-size: 10px;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.screen-bottom {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(0, 0.9fr);
  gap: 14px;
}

.pending-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 9px;
  margin-top: 10px;
}

.pending-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 10px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.045);
  border: 1px solid rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.76);
  transition: all 0.2s;
  min-width: 0;
}

.pending-item:hover {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(255, 209, 102, 0.35);
}

.pending-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.pending-item p {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.55);
  white-space: nowrap;
}

.pending-item b {
  font-size: 19px;
  font-weight: 800;
}

.pending-item small {
  font-size: 10px;
  font-weight: 400;
  margin-left: 1px;
  color: rgba(255, 255, 255, 0.4);
}

.pending-item.hot b {
  color: #ffd166;
}

.pending-item .el-icon {
  margin-left: auto;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.3);
  flex-shrink: 0;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 9px;
  margin-top: 12px;
}

.quick-grid button {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 10px 10px;
  border-radius: 11px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.045);
  color: rgba(255, 255, 255, 0.76);
  font-family: inherit;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-grid button:hover {
  background: rgba(255, 209, 102, 0.12);
  color: #ffd98a;
  border-color: rgba(255, 209, 102, 0.3);
}

.quick-grid .el-icon {
  font-size: 15px;
}

@media (max-width: 1150px) {
  .screen-stats {
    grid-template-columns: repeat(3, 1fr);
  }
  .screen-bottom {
    grid-template-columns: 1fr;
  }
  .pending-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .screen-chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .admin-dash {
    padding: 18px 12px 16px;
    border-radius: 18px;
  }
  .screen-hero {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
    margin-bottom: 14px;
  }
  .screen-hero h1 {
    font-size: 22px;
    letter-spacing: 1px;
  }
  .screen-hero p {
    font-size: 12px;
    line-height: 1.6;
  }
  .screen-time {
    text-align: left;
    display: flex;
    align-items: baseline;
    gap: 8px;
  }
  .screen-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
  .screen-stat {
    padding: 10px;
    gap: 7px;
  }
  .stat-icon {
    width: 30px;
    height: 30px;
    font-size: 15px;
    border-radius: 9px;
  }
  .screen-stat b {
    font-size: 17px;
  }
  .screen-stat p {
    font-size: 10px;
  }
  .screen-stat:last-child {
    grid-column: 1 / -1;
  }
  .screen-card {
    padding: 12px 10px;
  }
  .chip {
    display: none;
  }
  .pending-grid {
    gap: 7px;
  }
  .pending-item {
    padding: 8px;
    gap: 6px;
  }
  .pending-item p {
    font-size: 10px;
  }
  .pending-item .el-icon {
    display: none;
  }
}
</style>
