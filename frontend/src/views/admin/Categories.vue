<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { Plus } from '@element-plus/icons-vue'
import { dateText } from '../../utils/format'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()
const form = reactive({ name: '', icon: '', sort: 0, status: 1 })
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/admin/categories')
  } finally {
    loading.value = false
  }
}

function openAdd() {
  editingId.value = null
  Object.assign(form, { name: '', icon: '', sort: list.value.length + 1, status: 1 })
  dialog.value = true
}

function openEdit(item) {
  editingId.value = item.id
  Object.assign(form, { name: item.name, icon: item.icon || '', sort: item.sort ?? 0, status: item.status ?? 1 })
  dialog.value = true
}

async function save() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = { name: form.name.trim(), icon: form.icon, sort: form.sort, status: form.status }
    if (editingId.value) await http.put(`/admin/categories/${editingId.value}`, payload)
    else await http.post('/admin/categories', payload)
    dialog.value = false
    ElMessage.success(editingId.value ? '分类已更新' : '分类已新增')
    load()
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定要删除分类「${item.name}」吗？分类下存在商品时无法删除。`, '删除分类', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/admin/categories/${item.id}`)
  ElMessage.success('分类已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="admin-categories">
    <div class="page-head">
      <div>
        <h1>分类管理</h1>
        <p>管理汕尾好物的分类（水产、水果、农产品等），支持新增、编辑、排序与停用。</p>
      </div>
      <el-button type="primary" round :icon="Plus" @click="openAdd">新增分类</el-button>
    </div>

    <div class="panel table-panel">
      <div v-loading="loading" class="table-wrap">
        <el-table v-if="list.length" :data="list" row-key="id" style="width: 100%">
          <el-table-column label="ID" prop="id" width="70" />
          <el-table-column label="分类图标" width="100">
            <template #default="{ row }">
              <span class="cat-icon">{{ row.icon || '🌿' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="分类名称" min-width="160">
            <template #default="{ row }"><b class="cat-name">{{ row.name }}</b></template>
          </el-table-column>
          <el-table-column label="排序" prop="sort" width="90" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" round effect="light" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <EmptyBox v-else-if="!loading" icon="🗂" text="还没有分类" action-text="新增分类" @action="openAdd" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editingId ? '编辑分类' : '新增分类'" width="440px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="20" placeholder="例如：水产 / 水果 / 农产品" />
        </el-form-item>
        <el-form-item label="分类图标（emoji 或文字）">
          <el-input v-model="form.icon" maxlength="10" placeholder="例如：🐟 / 🍊 / 🌾" />
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="排序（越小越靠前）">
            <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="启用状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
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

.table-panel {
  padding: 16px;
  border-radius: 18px;
}

.table-wrap {
  overflow-x: auto;
  min-height: 180px;
}

.cat-icon {
  font-size: 24px;
}

.cat-name {
  font-size: 15px;
  color: #2f4638;
}

.dialog-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

@media (max-width: 768px) {
  .page-head {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .table-wrap :deep(.el-table) {
    min-width: 760px;
  }
  .table-panel {
    padding: 10px;
  }
}
</style>
