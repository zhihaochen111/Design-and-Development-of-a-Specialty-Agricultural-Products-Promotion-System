<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, money, productAuditMap } from '../../utils/format'

const route = useRoute()
const router = useRouter()

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const categories = ref([])
const keywordInput = ref('')
const keyword = ref('')
const auditFilter = ref(typeof route.query.auditStatus === 'string' ? route.query.auditStatus : '')
const categoryFilter = ref('')

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/products', {
      params: {
        page: page.value,
        size,
        auditStatus: auditFilter.value || undefined,
        keyword: keyword.value || undefined,
        categoryId: categoryFilter.value || undefined,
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

function changeFilter() {
  page.value = 1
  load()
}

function reset() {
  keywordInput.value = ''
  keyword.value = ''
  auditFilter.value = ''
  categoryFilter.value = ''
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const auditDialog = ref(false)
const auditTarget = ref(null)
const auditSubmitting = ref(false)
const auditForm = reactive({ status: 'APPROVED', remark: '' })

function openAudit(row, status) {
  auditTarget.value = row
  auditForm.status = status
  auditForm.remark = ''
  auditDialog.value = true
}

async function submitAudit() {
  if (auditForm.status === 'REJECTED' && !auditForm.remark.trim()) {
    ElMessage.warning('驳回商品时请填写审核意见，方便农户修改后重新提交')
    return
  }
  auditSubmitting.value = true
  try {
    await http.put(`/admin/products/${auditTarget.value.id}/audit`, {
      status: auditForm.status,
      remark: auditForm.remark.trim() || undefined,
    })
    auditDialog.value = false
    ElMessage.success(auditForm.status === 'APPROVED' ? '商品审核通过，用户端刷新后可见' : '已驳回该商品，农户可修改后重新提交')
    load()
  } finally {
    auditSubmitting.value = false
  }
}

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
  <div class="admin-products">
    <div class="page-head">
      <div>
        <h1>商品审核</h1>
        <p>审核农户发布的农产品信息，防止虚假发布；通过后商品才会在用户端展示。</p>
      </div>
    </div>

    <div class="panel toolbar-panel">
      <div class="toolbar">
        <el-input v-model="keywordInput" placeholder="搜索商品名称" clearable class="kw-input" @keyup.enter="doSearch" @clear="doSearch">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="auditFilter" placeholder="审核状态" class="filter-select" @change="changeFilter">
          <el-option label="全部审核状态" value="" />
          <el-option label="待审核" value="PENDING" />
          <el-option label="审核通过" value="APPROVED" />
          <el-option label="审核驳回" value="REJECTED" />
        </el-select>
        <el-select v-model="categoryFilter" placeholder="分类" class="filter-select" @change="changeFilter">
          <el-option label="全部分类" value="" />
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button @click="doSearch">查询</el-button>
        <el-button text @click="reset">重置</el-button>
        <span class="total-text">共 {{ total }} 款商品</span>
      </div>
    </div>

    <div class="panel table-panel">
      <div v-loading="loading" class="table-wrap">
        <el-table v-if="list.length" :data="list" row-key="id" style="width: 100%">
          <el-table-column label="商品" min-width="240">
            <template #default="{ row }">
              <div class="product-cell">
                <img :src="row.cover" :alt="row.name" />
                <div>
                  <b class="line-clamp-2">{{ row.name }}</b>
                  <span>{{ row.shopName || row.farmerName }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="90">
            <template #default="{ row }">{{ row.categoryName }}</template>
          </el-table-column>
          <el-table-column label="价格" width="100">
            <template #default="{ row }"><span class="price">¥{{ money(row.price) }}</span></template>
          </el-table-column>
          <el-table-column label="库存 / 销量" width="110">
            <template #default="{ row }">{{ row.stock }} / {{ row.sales }}</template>
          </el-table-column>
          <el-table-column label="上下架" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 'ON_SALE' ? 'success' : 'info'" size="small" round effect="plain">
                {{ row.status === 'ON_SALE' ? '已上架' : '已下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="审核状态" min-width="170">
            <template #default="{ row }">
              <el-tag :type="productAuditMap[row.auditStatus]?.type || 'info'" round effect="light" size="small">
                {{ productAuditMap[row.auditStatus]?.text || row.auditStatus }}
              </el-tag>
              <div v-if="row.auditStatus === 'REJECTED' && row.auditRemark" class="audit-text">{{ row.auditRemark }}</div>
            </template>
          </el-table-column>
          <el-table-column label="提交时间" width="140">
            <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="190" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="router.push(`/products/${row.id}`)">预览</el-button>
              <template v-if="row.auditStatus === 'PENDING'">
                <el-button link type="success" @click="openAudit(row, 'APPROVED')">通过</el-button>
                <el-button link type="danger" @click="openAudit(row, 'REJECTED')">驳回</el-button>
              </template>
            </template>
          </el-table-column>
        </el-table>
        <EmptyBox v-else-if="!loading" icon="🍊" text="没有符合条件的商品" />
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

    <el-dialog v-model="auditDialog" :title="auditForm.status === 'APPROVED' ? '通过商品审核' : '驳回商品审核'" width="480px" append-to-body>
      <div v-if="auditTarget" class="audit-target">
        <img :src="auditTarget.cover" :alt="auditTarget.name" />
        <div>
          <b>{{ auditTarget.name }}</b>
          <p>{{ auditTarget.shopName }} · ¥{{ money(auditTarget.price) }}/{{ auditTarget.unit }}</p>
        </div>
      </div>
      <p class="audit-tip">
        {{ auditForm.status === 'APPROVED' ? '通过后，若商品为「已上架」状态，用户端刷新后即可看到。' : '请填写驳回原因，农户可在「商品管理」中看到审核意见并修改后重新提交。' }}
      </p>
      <el-input
        v-model="auditForm.remark"
        type="textarea"
        :rows="3"
        maxlength="200"
        show-word-limit
        :placeholder="auditForm.status === 'APPROVED' ? '审核备注（选填），例如：信息真实，准予上架。' : '例如：商品描述与图片不符，请修改后重新提交。'"
      />
      <template #footer>
        <el-button @click="auditDialog = false">取消</el-button>
        <el-button :type="auditForm.status === 'APPROVED' ? 'primary' : 'danger'" :loading="auditSubmitting" @click="submitAudit">
          {{ auditForm.status === 'APPROVED' ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-head {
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
  width: 140px;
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
}

.product-cell div {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.product-cell b {
  font-size: 13px;
  color: #2e4436;
}

.product-cell span {
  font-size: 11px;
  color: #93a096;
}

.audit-text {
  margin-top: 4px;
  font-size: 11px;
  line-height: 1.5;
  color: #c05b56;
  word-break: break-word;
}

.audit-target {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 12px;
  background: #f7faf7;
  margin-bottom: 10px;
}

.audit-target img {
  width: 54px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
}

.audit-target b {
  font-size: 14px;
}

.audit-target p {
  font-size: 12px;
  color: #8a978e;
}

.audit-tip {
  margin-bottom: 10px;
  font-size: 12px;
  line-height: 1.7;
  color: #85968a;
}

@media (max-width: 768px) {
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
  .kw-input {
    width: 100%;
  }
  .filter-select {
    flex: 1;
    width: auto;
    min-width: 120px;
  }
  .total-text {
    width: 100%;
    margin-left: 0;
    text-align: right;
  }
  .table-wrap :deep(.el-table) {
    min-width: 960px;
  }
  .table-panel {
    padding: 10px;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
