<script setup>
import { computed, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import http from '../../api/http'
import ChartBox from '../../components/ChartBox.vue'
import { money } from '../../utils/format'

const router = useRouter()
const loading = ref(true)
const trendLoading = ref(false)
const days = ref(7)
const overview = ref({})
const trend = ref({ labels: [], views: [], orders: [] })

async function loadOverview() {
  overview.value = await http.get('/farmer/stats/overview')
}

async function loadTrend() {
  trendLoading.value = true
  try {
    trend.value = await http.get('/farmer/stats/trend', { params: { days: days.value } })
  } finally {
    trendLoading.value = false
  }
}

function switchDays(d) {
  if (days.value === d) return
  days.value = d
  loadTrend()
}

const statCards = computed(() => [
  { label: '店铺浏览量', value: overview.value.views ?? 0, icon: '👀', color: 'green', suffix: '次' },
  { label: '订单成交量', value: overview.value.orderCount ?? 0, icon: '📦', color: 'orange', suffix: '单' },
  { label: '成交金额', value: `¥${money(overview.value.totalSales)}`, icon: '💰', color: 'gold', suffix: '' },
  { label: '在售商品', value: overview.value.onSaleCount ?? 0, icon: '🛍', color: 'blue', suffix: '款' },
])

const todoItems = computed(() => [
  { label: '待确认采购意向', value: overview.value.pendingOrders ?? 0, icon: '📥', to: '/farmer/orders', query: { status: 'PENDING' } },
  { label: '待回复在线留言', value: overview.value.pendingMessages ?? 0, icon: '💬', to: '/farmer/messages', query: { tab: 'messages' } },
  { label: '待审核商品', value: overview.value.pendingAuditCount ?? 0, icon: '🕐', to: '/farmer/products', query: { auditStatus: 'PENDING' } },
  { label: '待回复买家评价', value: overview.value.unrepliedReviews ?? 0, icon: '✍️', to: '/farmer/messages', query: { tab: 'reviews' } },
])

const chartOption = computed(() => ({
  color: ['#2f7d4f', '#f0a23a'],
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(255,255,255,.96)',
    borderColor: '#e4eae0',
    textStyle: { color: '#33493b' },
  },
  legend: {
    data: ['店铺浏览量', '订单成交量'],
    right: 0,
    top: 0,
    icon: 'roundRect',
    itemWidth: 14,
    itemHeight: 8,
    textStyle: { color: '#5f7265', fontSize: 12 },
  },
  grid: { left: 6, right: 26, top: 40, bottom: 4, containLabel: true },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trend.value.labels,
    axisLine: { lineStyle: { color: '#e5eadf' } },
    axisTick: { show: false },
    axisLabel: { color: '#8c9b90', fontSize: 11 },
  },
  yAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { color: '#f0f3ec', type: 'dashed' } },
    axisLabel: { color: '#8c9b90', fontSize: 11 },
  },
  series: [
    {
      name: '店铺浏览量',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      data: trend.value.views,
      lineStyle: { width: 3 },
      itemStyle: { borderWidth: 2, borderColor: '#fff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(47,125,79,.28)' },
          { offset: 1, color: 'rgba(47,125,79,.02)' },
        ]),
      },
    },
    {
      name: '订单成交量',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      data: trend.value.orders,
      lineStyle: { width: 3 },
      itemStyle: { borderWidth: 2, borderColor: '#fff' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(240,162,58,.25)' },
          { offset: 1, color: 'rgba(240,162,58,.02)' },
        ]),
      },
    },
  ],
}))

onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([loadOverview(), loadTrend()])
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div v-loading="loading" class="farmer-dash">
    <div class="dash-head">
      <div>
        <h1>店铺数据统计</h1>
        <p>掌握店铺的流量与成交变化，及时跟进每一位顾客。</p>
      </div>
      <div class="range-toggle">
        <button type="button" :class="{ active: days === 7 }" @click="switchDays(7)">近 7 日</button>
        <button type="button" :class="{ active: days === 30 }" @click="switchDays(30)">近 30 日</button>
      </div>
    </div>

    <div class="stat-grid">
      <div v-for="c in statCards" :key="c.label" class="stat-card" :class="c.color">
        <div class="stat-icon">{{ c.icon }}</div>
        <div class="stat-info">
          <span>{{ c.label }}</span>
          <b>{{ c.value }}<small v-if="c.suffix">{{ c.suffix }}</small></b>
        </div>
      </div>
    </div>

    <div class="dash-grid">
      <div class="panel chart-panel" v-loading="trendLoading">
        <div class="chart-head">
          <div>
            <h2>店铺浏览量 &amp; 订单成交量趋势</h2>
            <p>浏览量来自用户进入商品详情页的记录；订单成交量统计已接单及已完成的订单。</p>
          </div>
        </div>
        <ChartBox :option="chartOption" height="330px" />
      </div>

      <div class="side-panels">
        <div class="panel todo-panel">
          <h2 class="panel-title">📌 待办事项</h2>
          <router-link
            v-for="t in todoItems"
            :key="t.label"
            :to="{ path: t.to, query: t.query }"
            class="todo-item"
            :class="{ hot: t.value > 0 }"
          >
            <span class="todo-icon">{{ t.icon }}</span>
            <span class="todo-label">{{ t.label }}</span>
            <b>{{ t.value }}</b>
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>

        <div class="panel quick-panel">
          <h2 class="panel-title">⚡ 快捷操作</h2>
          <div class="quick-grid">
            <button type="button" @click="router.push('/farmer/products/new')"><span>＋</span>发布商品</button>
            <button type="button" @click="router.push('/farmer/orders')"><span>📦</span>处理订单</button>
            <button type="button" @click="router.push('/farmer/messages')"><span>💬</span>回复留言</button>
            <button type="button" @click="router.push('/farmer/notices')"><span>📢</span>发布公告</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.farmer-dash {
  min-height: 60vh;
}

.dash-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 18px;
}

.dash-head h1 {
  font-size: 25px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.dash-head p {
  margin-top: 4px;
  font-size: 13px;
  color: #829187;
}

.range-toggle {
  display: inline-flex;
  padding: 3px;
  border-radius: 999px;
  background: #e9f1ea;
}

.range-toggle button {
  border: none;
  background: transparent;
  padding: 6px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: #607567;
  cursor: pointer;
  font-family: inherit;
}

.range-toggle button.active {
  background: #fff;
  color: var(--sw-green-700);
  box-shadow: 0 3px 10px rgba(31, 81, 55, 0.1);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 18px 18px;
  border-radius: 18px;
  background: #fff;
  box-shadow: var(--sw-shadow-soft);
  border: 1px solid #f0f2ec;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 23px;
  flex-shrink: 0;
  background: #eef7f0;
}

.stat-card.orange .stat-icon {
  background: #fff4e5;
}

.stat-card.gold .stat-icon {
  background: #fff8e0;
}

.stat-card.blue .stat-icon {
  background: #ebf5f8;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.stat-info span {
  font-size: 12px;
  color: #8b998f;
}

.stat-info b {
  font-size: 23px;
  font-weight: 800;
  color: #244534;
  line-height: 1.25;
  white-space: nowrap;
}

.stat-info small {
  font-size: 12px;
  font-weight: 500;
  color: #98a69c;
  margin-left: 3px;
}

.dash-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.5fr) minmax(280px, 0.8fr);
  gap: 16px;
  align-items: start;
}

.chart-panel {
  padding: 20px 22px 12px;
}

.chart-head h2 {
  font-size: 17px;
  font-weight: 800;
}

.chart-head p {
  margin: 2px 0 8px;
  font-size: 12px;
  line-height: 1.7;
  color: #90a095;
}

.side-panels .panel + .panel {
  margin-top: 14px;
}

.todo-panel {
  padding: 18px 18px 12px;
}

.todo-panel .panel-title,
.quick-panel .panel-title {
  font-size: 16px;
  margin-bottom: 10px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 8px;
  border-radius: 11px;
  font-size: 13px;
  color: #4f6356;
  transition: background 0.2s;
}

.todo-item:hover {
  background: #f6faf6;
}

.todo-icon {
  font-size: 16px;
}

.todo-label {
  flex: 1;
}

.todo-item b {
  min-width: 28px;
  text-align: center;
  padding: 1px 7px;
  border-radius: 999px;
  background: #f1f4ef;
  font-size: 12px;
  color: #87968b;
}

.todo-item.hot b {
  background: #ffefe2;
  color: var(--sw-orange);
  font-weight: 800;
}

.todo-item .el-icon {
  font-size: 12px;
  color: #b1bcb3;
}

.quick-panel {
  padding: 18px 18px 16px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 9px;
}

.quick-grid button {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px;
  border-radius: 11px;
  border: 1px solid #e9eee6;
  background: #fafcf9;
  color: #435b4b;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.2s;
}

.quick-grid button:hover {
  border-color: var(--sw-green-600);
  color: var(--sw-green-700);
  background: #f1f8f2;
}

.quick-grid span {
  font-size: 15px;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .dash-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .dash-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .dash-head h1 {
    font-size: 21px;
  }
  .stat-grid {
    gap: 9px;
  }
  .stat-card {
    padding: 13px 11px;
    gap: 8px;
    border-radius: 14px;
  }
  .stat-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
    border-radius: 11px;
  }
  .stat-info b {
    font-size: 18px;
  }
  .chart-panel {
    padding: 14px 12px 8px;
  }
}
</style>
