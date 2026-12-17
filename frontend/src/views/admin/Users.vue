<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, roleText } from '../../utils/format'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const keywordInput = ref('')
const keyword = ref('')
const roleFilter = ref('')
const statusFilter = ref('')

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/users', {
      params: {
        page: page.value,
        size,
        role: roleFilter.value || undefined,
        status: statusFilter.value === '' ? undefined : statusFilter.value,
        keyword: keyword.value || undefined,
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
  roleFilter.value = ''
  statusFilter.value = ''
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function toggleStatus(user) {
  const next = user.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      next === 0
        ? `确定要封禁用户「${user.nickname}」吗？封禁后该账号将无法登录平台。`
        : `确定要解封用户「${user.nickname}」吗？解封后该账号可以正常登录。`,
      next === 0 ? '封禁账号' : '解封账号',
      {
        confirmButtonText: next === 0 ? '确定封禁' : '确定解封',
        cancelButtonText: '取消',
        type: next === 0 ? 'warning' : 'success',
      }
    )
  } catch (e) {
    return
  }
  await http.put(`/admin/users/${user.id}/status`, { status: next })
  ElMessage.success(next === 0 ? '账号已封禁' : '账号已解封')
  load()
}

onMounted(load)
</script>

<template>
  <div class="admin-users">
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>查看平台消费者、农户与管理员账号，对普通用户和农户进行封禁 / 解封处理。</p>
      </div>
    </div>

    <div class="panel toolbar-panel">
      <div class="toolbar">
        <el-input v-model="keywordInput" placeholder="搜索用户名 / 昵称 / 手机号" clearable class="kw-input" @keyup.enter="doSearch" @clear="doSearch">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="roleFilter" placeholder="角色" class="filter-select" @change="changeFilter">
          <el-option label="全部角色" value="" />
          <el-option label="消费者" value="CONSUMER" />
          <el-option label="入驻农户" value="FARMER" />
          <el-option label="平台管理员" value="ADMIN" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="状态" class="filter-select" @change="changeFilter">
          <el-option label="全部状态" value="" />
          <el-option label="正常" :value="1" />
          <el-option label="已封禁" :value="0" />
        </el-select>
        <el-button @click="doSearch">查询</el-button>
        <el-button text @click="reset">重置</el-button>
        <span class="total-text">共 {{ total }} 个账号</span>
      </div>
    </div>

    <div class="panel table-panel">
      <div v-loading="loading" class="table-wrap">
        <el-table v-if="list.length" :data="list" row-key="id" style="width: 100%">
          <el-table-column label="用户" min-width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <img :src="row.avatar || '/assets/avatars/avatar-default.svg'" :alt="row.nickname" />
                <div>
                  <b>{{ row.nickname }}</b>
                  <span>@{{ row.username }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="角色" width="120">
            <template #default="{ row }">
              <el-tag :type="row.role === 'ADMIN' ? 'danger' : row.role === 'FARMER' ? 'success' : 'info'" round effect="light" size="small">
                {{ roleText(row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="手机号" width="130">
            <template #default="{ row }">{{ row.phone || '—' }}</template>
          </el-table-column>
          <el-table-column label="店铺 / 入驻状态" min-width="170">
            <template #default="{ row }">
              <template v-if="row.shopName">
                <span>{{ row.shopName }}</span>
                <div class="sub-line">{{ row.farmStatus === 'APPROVED' ? '已通过审核' : row.farmStatus === 'PENDING' ? '入驻审核中' : row.farmStatus === 'REJECTED' ? '入驻被驳回' : '' }}</div>
              </template>
              <span v-else class="muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="账号状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" round effect="light" size="small">
                {{ row.status === 1 ? '正常' : '已封禁' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="注册时间" width="150">
            <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.role !== 'ADMIN'" link :type="row.status === 1 ? 'danger' : 'primary'" @click="toggleStatus(row)">
                {{ row.status === 1 ? '封禁账号' : '解封账号' }}
              </el-button>
              <span v-else class="muted small">—</span>
            </template>
          </el-table-column>
        </el-table>
        <EmptyBox v-else-if="!loading" icon="👥" text="没有找到符合条件的用户" />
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
  width: 250px;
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 9px;
}

.user-cell img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.user-cell div {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}

.user-cell b {
  font-size: 13px;
  color: #2f4638;
}

.user-cell span {
  font-size: 11px;
  color: #93a096;
}

.sub-line {
  font-size: 11px;
  color: #8b9b90;
  margin-top: 2px;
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
  }
  .total-text {
    width: 100%;
    margin-left: 0;
    text-align: right;
  }
  .table-wrap :deep(.el-table) {
    min-width: 900px;
  }
  .table-panel {
    padding: 10px;
  }
  .pagination-wrap :deep(.el-pagination__jump) {
    display: none;
  }
}
</style>
