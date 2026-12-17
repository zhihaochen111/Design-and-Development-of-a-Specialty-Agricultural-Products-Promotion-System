<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import ImageUpload from '../../components/ImageUpload.vue'
import EmptyBox from '../../components/EmptyBox.vue'
import { Plus } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const editingId = ref(null)
const saving = ref(false)
const formRef = ref()
const form = reactive({ title: '', image: '', link: '', sort: 0, status: 1 })
const rules = {
  title: [{ required: true, message: '请输入轮播图标题', trigger: 'blur' }],
  image: [{ required: true, message: '请上传轮播图片', trigger: 'change' }],
}

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/admin/banners')
  } finally {
    loading.value = false
  }
}

function openAdd() {
  editingId.value = null
  Object.assign(form, { title: '', image: '', link: '/products', sort: list.value.length + 1, status: 1 })
  dialog.value = true
}

function openEdit(item) {
  editingId.value = item.id
  Object.assign(form, {
    title: item.title,
    image: item.image,
    link: item.link || '',
    sort: item.sort ?? 0,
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
      image: form.image,
      link: form.link.trim() || null,
      sort: form.sort,
      status: form.status,
    }
    if (editingId.value) await http.put(`/admin/banners/${editingId.value}`, payload)
    else await http.post('/admin/banners', payload)
    dialog.value = false
    ElMessage.success(editingId.value ? '轮播图已更新' : '轮播图已添加')
    load()
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  try {
    await ElMessageBox.confirm(`确定要删除轮播图「${item.title}」吗？`, '删除轮播图', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/admin/banners/${item.id}`)
  ElMessage.success('轮播图已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="admin-banners">
    <div class="page-head">
      <div>
        <h1>轮播图管理</h1>
        <p>管理首页轮播图，支持上传图片、设置跳转链接、排序与显示开关。</p>
      </div>
      <el-button type="primary" round :icon="Plus" @click="openAdd">新增轮播图</el-button>
    </div>

    <div v-loading="loading" class="banner-grid">
      <template v-if="list.length">
        <article v-for="b in list" :key="b.id" class="panel banner-card">
          <img class="banner-img" :src="b.image" :alt="b.title" />
          <div class="banner-info">
            <div class="banner-top">
              <b>{{ b.title }}</b>
              <el-tag :type="b.status === 1 ? 'success' : 'info'" round effect="light" size="small">
                {{ b.status === 1 ? '展示中' : '已隐藏' }}
              </el-tag>
            </div>
            <p class="banner-link">跳转链接：{{ b.link || '无' }}</p>
            <div class="banner-foot">
              <span>排序 {{ b.sort }}</span>
              <div>
                <el-button link type="primary" @click="openEdit(b)">编辑</el-button>
                <el-button link type="danger" @click="remove(b)">删除</el-button>
              </div>
            </div>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="panel empty-panel">
        <EmptyBox icon="🖼" text="还没有轮播图" action-text="新增轮播图" @action="openAdd" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editingId ? '编辑轮播图' : '新增轮播图'" width="540px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="60" placeholder="例如：山池好物 · 从田间到餐桌" />
        </el-form-item>
        <el-form-item label="轮播图片" prop="image">
          <ImageUpload v-model="form.image" :limit="1" tip="建议尺寸 1600 × 560，建议使用带文字的大图" />
        </el-form-item>
        <el-form-item label="跳转链接（站内路径，选填）">
          <el-input v-model="form.link" placeholder="例如：/products 或 /products?categoryId=2" />
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="排序（越小越靠前）">
            <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="是否展示">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="展示" />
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

.banner-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  min-height: 160px;
}

.banner-card {
  overflow: hidden;
  border-radius: 18px;
  padding: 0;
}

.banner-img {
  width: 100%;
  aspect-ratio: 1600 / 560;
  object-fit: cover;
  background: #eaf0ea;
}

.banner-info {
  padding: 13px 16px 10px;
}

.banner-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.banner-top b {
  font-size: 15px;
  color: #2d4235;
}

.banner-link {
  margin-top: 5px;
  font-size: 12px;
  color: #8a9a8e;
  word-break: break-all;
}

.banner-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 6px;
  padding-top: 6px;
  border-top: 1px dashed #eee9dd;
  font-size: 12px;
  color: #97a49a;
}

.empty-panel {
  grid-column: 1 / -1;
  padding: 0;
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
  .banner-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .dialog-grid {
    grid-template-columns: 1fr;
  }
}
</style>
