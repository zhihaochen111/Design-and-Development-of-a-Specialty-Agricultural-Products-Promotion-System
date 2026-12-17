<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import ImageUpload from '../../components/ImageUpload.vue'
import { Plus } from '@element-plus/icons-vue'
import { dateText } from '../../utils/format'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)
const keywordInput = ref('')
const keyword = ref('')
const categoryFilter = ref('')

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/news', {
      params: { page: page.value, size, keyword: keyword.value || undefined, category: categoryFilter.value || undefined },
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

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const dialog = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()
const form = reactive({
  title: '',
  category: '助农新闻',
  cover: '',
  summary: '',
  content: '',
  author: '平台编辑部',
  status: 1,
})
const rules = {
  title: [{ required: true, message: '请输入资讯标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择资讯分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入资讯正文', trigger: 'blur' }],
}

function openAdd() {
  editingId.value = null
  Object.assign(form, {
    title: '',
    category: '助农新闻',
    cover: '',
    summary: '',
    content: '',
    author: '平台编辑部',
    status: 1,
  })
  dialog.value = true
}

function openEdit(item) {
  editingId.value = item.id
  Object.assign(form, {
    title: item.title,
    category: item.category,
    cover: item.cover || '',
    summary: item.summary || '',
    content: item.content || '',
    author: item.author || '平台编辑部',
    status: item.status ?? 1,
  })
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
    const payload = {
      title: form.title.trim(),
      category: form.category,
      cover: form.cover,
      summary: form.summary.trim(),
      content: form.content,
      author: form.author.trim(),
      status: form.status,
    }
    if (editingId.value) await http.put(`/admin/news/${editingId.value}`, payload)
    else await http.post('/admin/news', payload)
    dialog.value = false
    ElMessage.success(editingId.value ? '资讯已更新' : '资讯已发布')
    load()
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定要删除资讯「${item.title}」吗？`, '删除资讯', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/admin/news/${item.id}`)
  ElMessage.success('资讯已删除')
  if (list.value.length === 1 && page.value > 1) page.value -= 1
  load()
}

onMounted(load)
</script>

<template>
  <div class="admin-news">
    <div class="page-head">
      <div>
        <h1>资讯管理</h1>
        <p>发布与维护平台助农新闻、农业科普文章，向消费者展示山池的丰收故事与农业知识。</p>
      </div>
      <el-button type="primary" round :icon="Plus" @click="openAdd">发布资讯</el-button>
    </div>

    <div class="panel toolbar-panel">
      <div class="toolbar">
        <el-input v-model="keywordInput" placeholder="搜索资讯标题" clearable class="kw-input" @keyup.enter="doSearch" @clear="doSearch">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="categoryFilter" placeholder="资讯分类" class="filter-select" @change="changeFilter">
          <el-option label="全部分类" value="" />
          <el-option label="助农新闻" value="助农新闻" />
          <el-option label="农业科普" value="农业科普" />
        </el-select>
        <el-button @click="doSearch">查询</el-button>
        <span class="total-text">共 {{ total }} 篇资讯</span>
      </div>
    </div>

    <div class="panel table-panel">
      <div v-loading="loading" class="table-wrap">
        <el-table v-if="list.length" :data="list" row-key="id" style="width: 100%">
          <el-table-column label="资讯" min-width="320">
            <template #default="{ row }">
              <div class="news-cell">
                <img :src="row.cover" :alt="row.title" />
                <div>
                  <b class="line-clamp-2">{{ row.title }}</b>
                  <span>{{ row.summary || '—' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="100">
            <template #default="{ row }">
              <el-tag :type="row.category === '助农新闻' ? 'success' : 'warning'" round effect="light" size="small">
                {{ row.category }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="作者" width="120" prop="author" />
          <el-table-column label="阅读" width="80" prop="views" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" round effect="plain" size="small">
                {{ row.status === 1 ? '已发布' : '草稿' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" width="150">
            <template #default="{ row }">{{ dateText(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <EmptyBox v-else-if="!loading" icon="📰" text="还没有发布资讯" action-text="发布资讯" @action="openAdd" />
      </div>
      <div v-if="total > size" class="pagination-wrap">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="onPageChange"
        />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editingId ? '编辑资讯' : '发布资讯'" width="720px" top="4vh" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="form.title" maxlength="80" show-word-limit placeholder="例如：山池县第八届脐橙采摘节开幕" />
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="资讯分类" prop="category">
            <el-radio-group v-model="form.category">
              <el-radio-button value="助农新闻">助农新闻</el-radio-button>
              <el-radio-button value="农业科普">农业科普</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="作者">
            <el-input v-model="form.author" maxlength="30" placeholder="例如：山池融媒" />
          </el-form-item>
        </div>
        <el-form-item label="封面图">
          <ImageUpload v-model="form.cover" :limit="1" tip="建议尺寸 800 × 450" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.summary" type="textarea" :rows="2" maxlength="200" show-word-limit placeholder="一两句话概括文章内容，展示在资讯列表中" />
        </el-form-item>
        <el-form-item label="正文（段落之间请空一行）" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="10" maxlength="8000" show-word-limit placeholder="请输入资讯正文…" />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="立即发布" inactive-text="保存为草稿" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">{{ editingId ? '保存修改' : '发布资讯' }}</el-button>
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
  width: 240px;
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

.news-cell {
  display: flex;
  gap: 10px;
}

.news-cell img {
  width: 80px;
  height: 55px;
  border-radius: 9px;
  object-fit: cover;
  flex-shrink: 0;
}

.news-cell div {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.news-cell b {
  font-size: 13px;
  color: #2e4436;
}

.news-cell span {
  font-size: 11px;
  color: #94a197;
}

.dialog-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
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
    min-width: 860px;
  }
  .table-panel {
    padding: 10px;
  }
  .dialog-grid {
    grid-template-columns: 1fr;
  }
}
</style>
