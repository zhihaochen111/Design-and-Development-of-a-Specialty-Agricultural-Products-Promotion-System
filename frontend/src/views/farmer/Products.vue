<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { Plus } from '@element-plus/icons-vue'
import { productAuditMap, money } from '../../utils/format'

const route = useRoute()
const router = useRouter()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const keywordInput = ref('')
const keyword = ref('')
const statusFilter = ref('')
const auditFilter = ref(typeof route.query.auditStatus === 'string' ? route.query.auditStatus : '')

async function load() {
  loading.value = true
  try {
    const data = await http.get('/farmer/products', {
      params: {
        page: page.value,
        size,
        keyword: keyword.value || undefined,
        status: statusFilter.value || undefined,
        auditStatus: auditFilter.value || undefined,
      },
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function doSearch() {
  keyword.value = keywordInput.value.trim()
  page.value = 1
  load()
}

function onFilterChange() {
  page.value = 1
  load()
}

function reset() {
  keywordInput.value = ''
  keyword.value = ''
  statusFilter.value = ''
  auditFilter.value = ''
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function toggleStatus(row, value) {
  const next = value ? 'ON_SALE' : 'OFF_SHELF'
  if (!value) {
    try {
      await ElMessageBox.confirm(`下架后用户端将无法看到「${row.name}」，确定下架吗？`, '下架商品', {
        confirmButtonText: '确定下架',
        cancelButtonText: '取消',
        type: 'warning',
      })
    } catch (e) {
      return
    }
  }
  try {
    await http.put(`/farmer/products/${row.id}/status`, { status: next })
    ElMessage.success(value ? '已上架，用户端刷新后可见' : '已下架')
  } finally {
    load()
  }
}

/* 修改库存 */
const stockDialog = ref(false)
const stockSaving = ref(false)
const stockRow = ref(null)
const stockFormRef = ref()
const stockForm = reactive({ stock: 0 })
const stockRules = {
  stock: [{ required: true, message: '请输入库存数量', trigger: 'change' }],
}

function openStock(row) {
  stockRow.value = row
  stockForm.stock = row.stock
  stockDialog.value = true
}

async function saveStock() {
  if (!stockFormRef.value) return
  try {
    await stockFormRef.value.validate()
  } catch (e) {
    return
  }
  stockSaving.value = true
  try {
    await http.put(`/farmer/products/${stockRow.value.id}/stock`, { stock: stockForm.stock })
    stockDialog.value = false
    ElMessage.success('库存已更新，用户端刷新后可见')
    load()
  } finally {
    stockSaving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定要删除「${row.name}」吗？已有订单的商品无法删除，只能下架。`, '删除商品', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/farmer/products/${row.id}`)
  ElMessage.success('商品已删除')
  if (list.value.length === 1 && page.value > 1) page.value -= 1
  load()
}

function auditTagType(status) {
  return productAuditMap[status]?.type || 'info'
}

onMounted(load)
</script>

<template>
  <div class="farmer-products">
    <div class="page-head">
      <div>
        <h1>商品管理</h1>
        <p>发布、编辑、上下架与库存管理都在这里；新发布或编辑后的商品需经平台审核。</p>
      </div>
      <el-button type="primary" round :icon="Plus" @click="router.push('/farmer/products/new')">发布农产品</el-button>
    </div>

    <div class="panel toolbar-panel">
      <div class="toolbar">
        <el-input
          v-model="keywordInput"
          placeholder="搜索商品名称"
          clearable
          class="kw-input"
          @keyup.enter="doSearch"
          @clear="doSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="auditFilter" placeholder="审核状态" class="filter-select" @change="onFilterChange">
          <el-option label="全部审核状态" value="" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="审核通过" value="APPROVED" />
          <el-option label="审核驳回" value="REJECTED" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="上架状态" class="filter-select" @change="onFilterChange">
          <el-option label="全部上下架状态" value="" />
          <el-option label="已上架" value="ON_SALE" />
          <el-option label="已下架" value="OFF_SHELF" />
        </el-select>
        <el-button @click="doSearch">查询</el-button>
        <el-button text @click="reset">重置</el-button>
        <span class="total-text">共 {{ total }} 款商品</span>
      </div>
    </div>

    <div class="panel table-panel">
      <div v-loading="loading" class="table-wrap">
        <el-table v-if="list.length" :data="list" row-key="id" style="width: 100%" :header-cell-style="{ background: '#f5f9f6' }">
          <el-table-column label="商品" min-width="260">
            <template #default="{ row }">
              <div class="product-cell">
                <img :src="row.cover" :alt="row.name" />
                <div class="product-cell-info">
                  <b class="line-clamp-2">{{ row.name }}</b>
                  <span>{{ row.categoryName || '未分类' }} · {{ row.unit }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="110">
            <template #default="{ row }">
              <span class="price">¥{{ money(row.price) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存" width="100">
            <template #default="{ row }">
              <span :class="{ 'low-stock': row.stock < 10 }">{{ row.stock }}</span>
            </template>
          </el-table-column>
          <el-table-column label="销量" width="80" prop="sales" />
          <el-table-column label="上下架" width="96">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === 'ON_SALE'"
                inline-prompt
                active-text="上架"
                inactive-text="下架"
                @change="(val) => toggleStatus(row, val)"
              />
            </template>
          </el-table-column>
          <el-table-column label="审核状态" min-width="150">
            <template #default="{ row }">
              <el-tag :type="auditTagType(row.auditStatus)" round effect="light" size="small">
                {{ productAuditMap[row.auditStatus]?.text || row.auditStatus }}
              </el-tag>
              <div v-if="row.auditStatus === 'REJECTED' && row.auditRemark" class="reject-text">{{ row.auditRemark }}</div>
              <div v-if="row.status === 'OFF_SHELF'" class="offsale-text">已下架，用户端不可见</div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="router.push(`/farmer/products/${row.id}/edit`)">编辑</el-button>
              <el-button link type="primary" @click="openStock(row)">改库存</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <EmptyBox
          v-else-if="!loading"
          icon="🧺"
          :text="keyword || statusFilter || auditFilter ? '没有符合条件的商品，换个筛选条件试试' : '还没有发布农产品，开始上架第一件山池好物吧'"
          action-text="发布农产品"
          @action="router.push('/farmer/products/new')"
        />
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

    <el-dialog v-model="stockDialog" title="修改库存" width="420px" append-to-body>
      <div v-if="stockRow" class="stock-product">
        <img :src="stockRow.cover" :alt="stockRow.name" />
        <div>
          <b>{{ stockRow.name }}</b>
          <p>当前库存 {{ stockRow.stock }} {{ stockRow.unit }}</p>
        </div>
      </div>
      <el-form ref="stockFormRef" :model="stockForm" :rules="stockRules" label-position="top">
        <el-form-item label="新的库存数量" prop="stock">
          <el-input-number v-model="stockForm.stock" :min="0" :max="999999" style="width: 100%" />
        </el-form-item>
        <p class="stock-tip">仅修改库存不会影响商品的审核状态。</p>
      </el-form>
      <template #footer>
        <el-button @click="stockDialog = false">取消</el-button>
        <el-button type="primary" :loading="stockSaving" @click="saveStock">保存库存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.farmer-products {
  min-height: 60vh;
}

.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  margin-bottom: 16px;
}

.page-head h1 {
  font-size: 25px;
  font-weight: 800;
}

.page-head p {
  margin-top: 4px;
  font-size: 13px;
  color: #829187;
}

.toolbar-panel {
  padding: 14px 16px;
  margin-bottom: 14px;
  border-radius: 16px;
}

.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.kw-input {
  width: 220px;
}

.filter-select {
  width: 150px;
}

.total-text {
  margin-left: auto;
  font-size: 12px;
  color: #93a096;
}

.table-panel {
  padding: 16px;
  border-radius: 18px;
}

.table-wrap {
  overflow-x: auto;
  min-height: 200px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-cell img {
  width: 56px;
  height: 48px;
  border-radius: 9px;
  object-fit: cover;
  flex-shrink: 0;
  background: #edf2ed;
}

.product-cell-info {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.product-cell-info b {
  font-size: 14px;
  line-height: 1.4;
  color: #2c4134;
}

.product-cell-info span {
  font-size: 11px;
  color: #93a096;
}

.price {
  font-size: 14px;
}

.low-stock {
  color: var(--sc-orange);
  font-weight: 700;
}

.reject-text {
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.5;
  color: #c05b56;
  word-break: break-word;
}

.offsale-text {
  margin-top: 4px;
  font-size: 11px;
  color: #a2ada4;
}

.stock-product {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f7faf7;
  margin-bottom: 14px;
}

.stock-product img {
  width: 52px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
}

.stock-product b {
  font-size: 14px;
}

.stock-product p {
  font-size: 12px;
  color: #8a978e;
}

.stock-tip {
  font-size: 12px;
  color: #94a197;
}

@media (max-width: 768px) {
  .page-head {
    align-items: flex-start;
    flex-direction: column;
    gap: 10px;
  }
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .toolbar-panel {
    padding: 10px;
  }
  .toolbar {
    gap: 8px;
  }
  .kw-input {
    width: 100%;
  }
  .filter-select {
    flex: 1;
    width: auto;
    min-width: 130px;
  }
  .total-text {
    margin-left: 0;
    width: 100%;
    text-align: right;
  }
  .table-wrap :deep(.el-table) {
    min-width: 860px;
  }
  .table-panel {
    padding: 10px;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
