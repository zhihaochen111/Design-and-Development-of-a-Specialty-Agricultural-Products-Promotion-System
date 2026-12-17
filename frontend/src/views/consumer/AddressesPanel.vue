<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { Plus } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const dialog = ref(false)
const saving = ref(false)
const editingId = ref(null)
const formRef = ref()
const form = reactive({ recipient: '', phone: '', region: '', detail: '', isDefault: 0 })

const dialogTitle = computed(() => (editingId.value ? '编辑收货地址' : '新增收货地址'))
const rules = {
  recipient: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^[0-9+\-\s]{6,20}$/, message: '联系电话格式不正确', trigger: 'blur' },
  ],
  region: [{ required: true, message: '请填写所在地区，例如：汕尾市 赤石镇', trigger: 'blur' }],
  detail: [{ required: true, message: '请填写详细地址', trigger: 'blur' }],
}

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/addresses')
  } finally {
    loading.value = false
  }
}

function openAdd() {
  editingId.value = null
  Object.assign(form, { recipient: '', phone: '', region: '汕尾市 ', detail: '', isDefault: list.value.length === 0 ? 1 : 0 })
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(addr) {
  editingId.value = addr.id
  Object.assign(form, {
    recipient: addr.recipient,
    phone: addr.phone,
    region: addr.region,
    detail: addr.detail,
    isDefault: addr.isDefault || 0,
  })
  dialog.value = true
  nextTick(() => formRef.value?.clearValidate())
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
      recipient: form.recipient.trim(),
      phone: form.phone.trim(),
      region: form.region.trim(),
      detail: form.detail.trim(),
      isDefault: form.isDefault,
    }
    if (editingId.value) await http.put(`/addresses/${editingId.value}`, payload)
    else await http.post('/addresses', payload)
    dialog.value = false
    ElMessage.success(editingId.value ? '收货地址已更新' : '收货地址已添加')
    load()
  } finally {
    saving.value = false
  }
}

async function setDefault(addr) {
  await http.put(`/addresses/${addr.id}/default`)
  ElMessage.success('已设为默认收货地址')
  load()
}

async function remove(addr) {
  try {
    await ElMessageBox.confirm(`确定要删除「${addr.recipient}」的收货地址吗？`, '删除地址', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch (e) {
    return
  }
  await http.delete(`/addresses/${addr.id}`)
  ElMessage.success('收货地址已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="panel">
    <div class="panel-top">
      <h2 class="panel-title">📍 收货地址</h2>
      <el-button type="primary" round :icon="Plus" @click="openAdd">新增地址</el-button>
    </div>
    <p class="panel-sub">保存常用的收货地址，提交采购意向时可以直接选用。</p>

    <div v-loading="loading" class="addr-main">
      <div v-if="list.length" class="addr-grid">
        <article v-for="a in list" :key="a.id" class="addr-card" :class="{ default: a.isDefault === 1 }">
          <div class="addr-head">
            <div class="addr-person">
              <b>{{ a.recipient }}</b>
              <span>{{ a.phone }}</span>
            </div>
            <el-tag v-if="a.isDefault === 1" type="success" round effect="light">默认地址</el-tag>
          </div>
          <p class="addr-text"><span>{{ a.region }}</span> {{ a.detail }}</p>
          <div class="addr-actions">
            <el-button v-if="a.isDefault !== 1" link type="primary" @click="setDefault(a)">设为默认</el-button>
            <el-button link @click="openEdit(a)">编辑</el-button>
            <el-button link type="danger" @click="remove(a)">删除</el-button>
          </div>
        </article>
      </div>
      <EmptyBox v-else-if="!loading" icon="📮" text="还没有收货地址，添加一个方便下次提交采购意向" action-text="新增收货地址" @action="openAdd" />
    </div>

    <el-dialog v-model="dialog" :title="dialogTitle" width="520px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="form-grid">
          <el-form-item label="收货人" prop="recipient">
            <el-input v-model="form.recipient" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
        </div>
        <el-form-item label="所在地区" prop="region">
          <el-input v-model="form.region" placeholder="例如：汕尾市 赤石镇" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="form.detail" placeholder="例如：溪头村 128 号" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" active-text="设为默认收货地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存地址</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.panel {
  padding: 22px 24px;
}

.panel-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.panel-top .panel-title {
  margin-bottom: 0;
}

.panel-sub {
  margin: 6px 0 16px;
  font-size: 13px;
  color: #8a978e;
}

.addr-main {
  min-height: 140px;
}

.addr-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.addr-card {
  border: 1px solid #eae6da;
  border-radius: 15px;
  padding: 15px 16px 10px;
  background: #fff;
  transition: all 0.2s;
}

.addr-card.default {
  border-color: #b9dbc6;
  background: linear-gradient(160deg, #f8fcf9, #ffffff);
}

.addr-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.addr-person b {
  font-size: 15px;
  margin-right: 8px;
}

.addr-person span {
  font-size: 13px;
  color: #6f8076;
}

.addr-text {
  margin-top: 7px;
  font-size: 13px;
  line-height: 1.7;
  color: #4e6355;
  min-height: 44px;
}

.addr-text span {
  color: var(--sw-green-700);
  font-weight: 600;
}

.addr-actions {
  display: flex;
  justify-content: flex-end;
  gap: 2px;
  padding-top: 6px;
  border-top: 1px dashed #eee9dd;
  margin-top: 8px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

@media (max-width: 640px) {
  .panel {
    padding: 16px 12px;
  }
  .addr-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
