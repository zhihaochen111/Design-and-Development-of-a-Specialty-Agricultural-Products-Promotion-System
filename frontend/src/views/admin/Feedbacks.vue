<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText } from '../../utils/format'

const route = useRoute()
const tabs = [
  { label: '全部', value: '' },
  { label: '待处理', value: 'PENDING' },
  { label: '已回复', value: 'HANDLED' },
]
const status = ref(typeof route.query.status === 'string' ? route.query.status : '')
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 6
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await http.get('/admin/feedbacks', {
      params: { page: page.value, size, status: status.value || undefined },
    })
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function changeTab(value) {
  if (status.value === value) return
  status.value = value
  page.value = 1
  load()
}

function onPageChange(p) {
  page.value = p
  load()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const dialog = ref(false)
const target = ref(null)
const replyContent = ref('')
const replying = ref(false)

function openReply(item) {
  target.value = item
  replyContent.value = item.reply || ''
  dialog.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请填写回复内容')
    return
  }
  replying.value = true
  try {
    await http.put(`/admin/feedbacks/${target.value.id}/handle`, { reply: replyContent.value.trim() })
    dialog.value = false
    ElMessage.success('反馈已回复，用户可在个人中心查看')
    load()
  } finally {
    replying.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="admin-feedbacks">
    <div class="page-head">
      <div>
        <h1>意见反馈</h1>
        <p>查看用户对平台的意见与建议，及时处理并回复，持续优化山池优选的使用体验。</p>
      </div>
    </div>

    <div class="panel filter-panel">
      <div class="tabs">
        <button
          v-for="t in tabs"
          :key="t.value"
          type="button"
          class="tab"
          :class="{ active: status === t.value }"
          @click="changeTab(t.value)"
        >
          {{ t.label }}
        </button>
        <span class="total-text">共 {{ total }} 条反馈</span>
      </div>
    </div>

    <div v-loading="loading" class="feedback-list">
      <template v-if="list.length">
        <article v-for="f in list" :key="f.id" class="panel feedback-card">
          <div class="feedback-top">
            <div class="person">
              <span class="avatar">💬</span>
              <div>
                <b>{{ f.userNickname || '匿名用户' }}</b>
                <span>@{{ f.username || '—' }} · {{ dateText(f.createdAt) }} · 联系方式：{{ f.contact || '未填写' }}</span>
              </div>
            </div>
            <el-tag :type="f.status === 'HANDLED' ? 'success' : 'warning'" round effect="light">
              {{ f.status === 'HANDLED' ? '已回复' : '待处理' }}
            </el-tag>
          </div>
          <p class="feedback-content">{{ f.content }}</p>
          <div v-if="f.reply" class="reply-box">
            <b>🛡 平台回复 <small>{{ dateText(f.handledAt) }}</small></b>
            <p>{{ f.reply }}</p>
          </div>
          <div class="feedback-actions">
            <el-button type="primary" round size="small" @click="openReply(f)">
              {{ f.reply ? '修改回复' : '回复处理' }}
            </el-button>
          </div>
        </article>
      </template>
      <div v-else-if="!loading" class="panel">
        <EmptyBox icon="💌" text="当前没有符合条件的用户反馈" />
      </div>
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

    <el-dialog v-model="dialog" title="回复用户反馈" width="500px" append-to-body>
      <div v-if="target" class="target-box">
        <b>{{ target.userNickname }}</b>
        <p>{{ target.content }}</p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        maxlength="500"
        show-word-limit
        placeholder="请填写回复内容，用户可在「我的反馈」中看到"
      />
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">提交回复</el-button>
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

.filter-panel {
  padding: 12px 16px;
  margin-bottom: 14px;
  border-radius: 16px;
}

.tabs {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.tab {
  border: none;
  background: transparent;
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: #6f8076;
  cursor: pointer;
  font-family: inherit;
}

.tab:hover {
  background: var(--sc-green-50);
}

.tab.active {
  background: var(--sc-green-700);
  color: #fff;
}

.total-text {
  margin-left: auto;
  font-size: 12px;
  color: #93a096;
}

.feedback-list {
  min-height: 160px;
}

.feedback-card {
  padding: 16px 18px 10px;
  border-radius: 16px;
  margin-bottom: 12px;
}

.feedback-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 10px;
}

.person {
  display: flex;
  gap: 8px;
  min-width: 0;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #eef4ee;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  flex-shrink: 0;
}

.person div {
  display: flex;
  flex-direction: column;
  line-height: 1.45;
  min-width: 0;
}

.person b {
  font-size: 13px;
  color: #344a3c;
}

.person span {
  font-size: 11px;
  color: #96a398;
}

.feedback-content {
  margin-top: 9px;
  font-size: 14px;
  line-height: 1.8;
  color: #3c5143;
  white-space: pre-wrap;
}

.reply-box {
  margin-top: 10px;
  padding: 9px 12px;
  border-radius: 11px;
  background: #f2f9f4;
  border: 1px solid #d9ebdf;
}

.reply-box b {
  font-size: 12px;
  color: var(--sc-green-700);
}

.reply-box b small {
  font-weight: 400;
  color: #99a89d;
  margin-left: 5px;
}

.reply-box p {
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.75;
  color: #456050;
  white-space: pre-wrap;
}

.feedback-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #eee9dd;
}

.target-box {
  padding: 10px 12px;
  border-radius: 11px;
  background: #f7faf7;
  margin-bottom: 12px;
}

.target-box b {
  font-size: 13px;
  color: var(--sc-green-800);
}

.target-box p {
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.7;
  color: #5c7062;
  white-space: pre-wrap;
}

@media (max-width: 768px) {
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .filter-panel {
    padding: 10px;
  }
  .feedback-card {
    padding: 12px;
  }
  .total-text {
    width: 100%;
    margin-left: 0;
    text-align: right;
  }
}
</style>
