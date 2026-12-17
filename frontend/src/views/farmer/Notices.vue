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
const form = reactive({ title: '', content: '' })
const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/farmer/notices')
  } finally {
    loading.value = false
  }
}

function openAdd() {
  editingId.value = null
  form.title = ''
  form.content = ''
  dialog.value = true
}

function openEdit(item) {
  editingId.value = item.id
  form.title = item.title
  form.content = item.content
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
    const payload = { title: form.title.trim(), content: form.content.trim() }
    if (editingId.value) await http.put(`/farmer/notices/${editingId.value}`, payload)
    else await http.post('/farmer/notices', payload)
    dialog.value = false
    ElMessage.success(editingId.value ? '公告已更新' : '公告已发布，用户可在店铺主页看到')
    load()
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定要删除公告「${item.title}」吗？`, '删除公告', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/farmer/notices/${item.id}`)
  ElMessage.success('公告已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="farmer-notices">
    <div class="page-head">
      <div>
        <h1>店铺公告</h1>
        <p>发布促销活动、开放采摘、放假或发货通知，公告会展示在您的店铺主页。</p>
      </div>
      <el-button type="primary" round :icon="Plus" @click="openAdd">发布公告</el-button>
    </div>

    <div v-loading="loading" class="notice-grid">
      <template v-if="list.length">
        <article v-for="n in list" :key="n.id" class="panel notice-card">
          <div class="notice-top">
            <span class="notice-icon">📢</span>
            <div class="notice-title">
              <h3>{{ n.title }}</h3>
              <span>{{ dateText(n.createdAt) }}</span>
            </div>
          </div>
          <p class="notice-content">{{ n.content }}</p>
          <div class="notice-actions">
            <el-button link type="primary" @click="openEdit(n)">编辑</el-button>
            <el-button link type="danger" @click="remove(n)">删除</el-button>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="panel empty-panel">
        <EmptyBox icon="📢" text="还没有发布店铺公告，发一条告诉顾客最新动态吧" action-text="发布公告" @action="openAdd" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editingId ? '编辑公告' : '发布公告'" width="520px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="例如：双十二助农专场开启" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            maxlength="500"
            show-word-limit
            placeholder="介绍活动内容、时间、注意事项等"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">{{ editingId ? '保存修改' : '发布公告' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.farmer-notices {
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

.notice-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
  min-height: 160px;
}

.notice-card {
  padding: 18px 20px 10px;
  border-radius: 18px;
}

.notice-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notice-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: #fff4e2;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 19px;
  flex-shrink: 0;
}

.notice-title {
  min-width: 0;
}

.notice-title h3 {
  font-size: 16px;
  font-weight: 800;
  color: #2d4235;
}

.notice-title span {
  font-size: 11px;
  color: #9aa79d;
}

.notice-content {
  margin: 12px 0 10px;
  font-size: 14px;
  line-height: 1.9;
  color: #526859;
  white-space: pre-wrap;
}

.notice-actions {
  display: flex;
  justify-content: flex-end;
  border-top: 1px dashed #eee9dd;
  padding-top: 6px;
}

.empty-panel {
  grid-column: 1 / -1;
  padding: 0;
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
  .notice-grid {
    grid-template-columns: 1fr;
  }
  .notice-card {
    padding: 14px 14px 8px;
  }
}
</style>
