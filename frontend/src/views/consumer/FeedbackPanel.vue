<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText } from '../../utils/format'

const userStore = useUserStore()
const list = ref([])
const loading = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ content: '', contact: '' })
const rules = {
  content: [
    { required: true, message: '请输入意见反馈内容', trigger: 'blur' },
    { min: 5, message: '反馈内容至少 5 个字', trigger: 'blur' },
  ],
}

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/feedback/my')
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    await http.post('/feedback', { content: form.content.trim(), contact: form.contact.trim() || undefined })
    form.content = ''
    ElMessage.success('反馈已提交，感谢您的建议')
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  form.contact = userStore.user?.phone || ''
  load()
})
</script>

<template>
  <div class="feedback-wrap">
    <div class="panel">
      <h2 class="panel-title">💌 意见反馈</h2>
      <p class="panel-sub">使用中遇到任何问题，或者对平台有好的建议，都欢迎告诉我们。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            placeholder="请描述您遇到的问题或建议，例如：希望增加物流查询功能…"
          />
        </el-form-item>
        <el-form-item label="联系方式（选填）">
          <el-input v-model="form.contact" placeholder="手机号或邮箱，方便平台回复您" style="max-width: 320px" />
        </el-form-item>
        <el-button type="primary" round :loading="submitting" @click="submit">提交反馈</el-button>
      </el-form>
    </div>

    <div class="panel">
      <h2 class="panel-title">🗂 我的反馈记录</h2>
      <div v-loading="loading">
        <template v-if="list.length">
          <article v-for="f in list" :key="f.id" class="feedback-item">
            <div class="feedback-head">
              <span class="feedback-date">{{ dateText(f.createdAt) }}</span>
              <el-tag :type="f.status === 'HANDLED' ? 'success' : 'warning'" round effect="light">
                {{ f.status === 'HANDLED' ? '平台已回复' : '等待处理' }}
              </el-tag>
            </div>
            <p class="feedback-content">{{ f.content }}</p>
            <div v-if="f.reply" class="feedback-reply">
              <b>🛡 平台回复</b>
              <p>{{ f.reply }}</p>
              <span>{{ dateText(f.handledAt) }}</span>
            </div>
            <div v-else class="feedback-wait">平台工作人员会尽快处理您的反馈。</div>
          </article>
        </template>
        <EmptyBox v-else-if="!loading" icon="💌" text="还没有提交过反馈" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.panel-sub {
  margin: -8px 0 16px;
  font-size: 13px;
  color: #8a978e;
}

.feedback-item {
  border: 1px solid #ece8dd;
  border-radius: 15px;
  padding: 13px 15px;
  margin-bottom: 12px;
}

.feedback-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feedback-date {
  font-size: 12px;
  color: #97a49a;
}

.feedback-content {
  margin-top: 6px;
  font-size: 14px;
  line-height: 1.8;
  color: #3a4f41;
  white-space: pre-wrap;
}

.feedback-reply {
  margin-top: 10px;
  padding: 10px 13px;
  border-radius: 11px;
  background: #f2f9f4;
  border: 1px solid #d9ebdf;
}

.feedback-reply b {
  font-size: 12px;
  color: var(--sc-green-700);
}

.feedback-reply p {
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.75;
  color: #456050;
  white-space: pre-wrap;
}

.feedback-reply span {
  display: block;
  margin-top: 4px;
  font-size: 11px;
  color: #99a89d;
}

.feedback-wait {
  margin-top: 8px;
  font-size: 12px;
  color: #9aa69c;
}

@media (max-width: 640px) {
  .panel {
    padding: 16px 12px;
  }
}
</style>
