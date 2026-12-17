<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import EmptyBox from '../../components/EmptyBox.vue'
import { dateText, reviewStatusMap } from '../../utils/format'

const route = useRoute()

const tab = ref(route.query.tab === 'reviews' ? 'reviews' : 'messages')

/* ---------------- 在线咨询留言 ---------------- */
const msgList = ref([])
const msgTotal = ref(0)
const msgPage = ref(1)
const msgSize = 5
const msgStatus = ref('')
const msgLoading = ref(false)
const msgLoaded = ref(false)
const msgTabs = [
  { label: '全部', value: '' },
  { label: '待回复', value: 'PENDING' },
  { label: '已回复', value: 'REPLIED' },
]

async function loadMessages() {
  msgLoading.value = true
  try {
    const data = await http.get('/farmer/messages', {
      params: { page: msgPage.value, size: msgSize, status: msgStatus.value || undefined },
    })
    msgList.value = data.list || []
    msgTotal.value = data.total || 0
    msgLoaded.value = true
  } finally {
    msgLoading.value = false
  }
}

function changeMsgStatus(value) {
  if (msgStatus.value === value) return
  msgStatus.value = value
  msgPage.value = 1
  loadMessages()
}

function changeMsgPage(p) {
  msgPage.value = p
  loadMessages()
}

/* ---------------- 买家评价 ---------------- */
const reviewList = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewSize = 5
const reviewStatus = ref('')
const reviewUnreplied = ref(false)
const reviewLoading = ref(false)
const reviewLoaded = ref(false)
const reviewTabs = [
  { label: '全部', value: '' },
  { label: '待审核', value: 'PENDING' },
  { label: '已通过', value: 'APPROVED' },
  { label: '已驳回', value: 'REJECTED' },
]

async function loadReviews() {
  reviewLoading.value = true
  try {
    const data = await http.get('/farmer/reviews', {
      params: {
        page: reviewPage.value,
        size: reviewSize,
        status: reviewStatus.value || undefined,
        replied: reviewUnreplied.value ? '0' : undefined,
      },
    })
    reviewList.value = data.list || []
    reviewTotal.value = data.total || 0
    reviewLoaded.value = true
  } finally {
    reviewLoading.value = false
  }
}

function changeReviewStatus(value) {
  if (reviewStatus.value === value) return
  reviewStatus.value = value
  reviewPage.value = 1
  loadReviews()
}

function changeReviewUnreplied() {
  reviewPage.value = 1
  loadReviews()
}

function changeReviewPage(p) {
  reviewPage.value = p
  loadReviews()
}

/* ---------------- 回复弹窗 ---------------- */
const replyDialog = ref(false)
const replyType = ref('message')
const replyTarget = ref(null)
const replyContent = ref('')
const replying = ref(false)

function openReply(type, item) {
  replyType.value = type
  replyTarget.value = item
  replyContent.value = item.reply || ''
  replyDialog.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请填写回复内容')
    return
  }
  replying.value = true
  try {
    const payload = { reply: replyContent.value.trim() }
    if (replyType.value === 'message') {
      await http.put(`/farmer/messages/${replyTarget.value.id}/reply`, payload)
      ElMessage.success('咨询留言已回复')
      loadMessages()
    } else {
      await http.put(`/farmer/reviews/${replyTarget.value.id}/reply`, payload)
      ElMessage.success('评价回复已发布')
      loadReviews()
    }
    replyDialog.value = false
  } finally {
    replying.value = false
  }
}

function switchTab(name) {
  if (tab.value === name) return
  tab.value = name
  if (name === 'messages' && !msgLoaded.value) loadMessages()
  if (name === 'reviews' && !reviewLoaded.value) loadReviews()
}

watch(
  () => route.query.tab,
  (v) => {
    if (route.name !== 'farmer-messages') return
    const next = v === 'reviews' ? 'reviews' : 'messages'
    if (tab.value !== next) switchTab(next)
  }
)

onMounted(() => {
  if (tab.value === 'reviews') loadReviews()
  else loadMessages()
})
</script>

<template>
  <div class="farmer-messages">
    <div class="page-head">
      <div>
        <h1>留言中心</h1>
        <p>及时回复用户的在线咨询与买家评价，让每一位顾客都感受到汕尾农户的诚意。</p>
      </div>
    </div>

    <div class="panel message-panel">
      <div class="main-tabs">
        <button type="button" class="main-tab" :class="{ active: tab === 'messages' }" @click="switchTab('messages')">
          💬 在线咨询留言
        </button>
        <button type="button" class="main-tab" :class="{ active: tab === 'reviews' }" @click="switchTab('reviews')">
          ✍️ 买家评价
        </button>
      </div>

      <!-- 在线咨询 -->
      <div v-if="tab === 'messages'">
        <div class="sub-tabs">
          <button
            v-for="t in msgTabs"
            :key="t.value"
            type="button"
            class="sub-tab"
            :class="{ active: msgStatus === t.value }"
            @click="changeMsgStatus(t.value)"
          >
            {{ t.label }}
          </button>
          <span class="total-text">共 {{ msgTotal }} 条咨询</span>
        </div>
        <div v-loading="msgLoading" class="list-main">
          <template v-if="msgList.length">
            <article v-for="m in msgList" :key="m.id" class="msg-card">
              <div class="msg-head">
                <div class="user-box">
                  <img :src="m.buyerAvatar || '/assets/avatars/avatar-default.svg'" :alt="m.buyerNickname" />
                  <div>
                    <b>{{ m.buyerNickname }}</b>
                    <span v-if="m.buyerPhone">📞 {{ m.buyerPhone }}</span>
                  </div>
                </div>
                <el-tag :type="m.status === 'REPLIED' ? 'success' : 'warning'" round effect="light">
                  {{ m.status === 'REPLIED' ? '已回复' : '待回复' }}
                </el-tag>
              </div>
              <div class="msg-product">
                <img :src="m.productCover" :alt="m.productName" />
                <div>
                  <b>{{ m.productName }}</b>
                  <span>¥{{ Number(m.price).toFixed(2) }} / {{ m.unit }}</span>
                </div>
                <span class="msg-time">{{ dateText(m.createdAt) }}</span>
              </div>
              <div class="bubble-row buyer">
                <span class="bubble-tag">买家咨询</span>
                <p class="bubble">{{ m.content }}</p>
              </div>
              <div v-if="m.reply" class="bubble-row merchant">
                <span class="bubble-tag me">我的回复</span>
                <p class="bubble reply">{{ m.reply }}</p>
                <span class="bubble-time">{{ dateText(m.replyAt) }}</span>
              </div>
              <div class="msg-actions">
                <el-button type="primary" round size="small" @click="openReply('message', m)">
                  {{ m.reply ? '修改回复' : '回复留言' }}
                </el-button>
              </div>
            </article>
          </template>
          <EmptyBox v-else-if="!msgLoading" icon="💬" :text="msgStatus ? '这个状态下没有咨询留言' : '暂时还没有用户咨询留言'" />
        </div>
        <div v-if="msgTotal > msgSize" class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="msgTotal"
            :page-size="msgSize"
            :current-page="msgPage"
            @current-change="changeMsgPage"
          />
        </div>
      </div>

      <!-- 买家评价 -->
      <div v-else>
        <div class="sub-tabs">
          <button
            v-for="t in reviewTabs"
            :key="t.value"
            type="button"
            class="sub-tab"
            :class="{ active: reviewStatus === t.value }"
            @click="changeReviewStatus(t.value)"
          >
            {{ t.label }}
          </button>
          <el-checkbox v-model="reviewUnreplied" class="unreplied-check" @change="changeReviewUnreplied">
            仅看未回复
          </el-checkbox>
          <span class="total-text">共 {{ reviewTotal }} 条评价</span>
        </div>
        <div v-loading="reviewLoading" class="list-main">
          <template v-if="reviewList.length">
            <article v-for="r in reviewList" :key="r.id" class="msg-card">
              <div class="msg-head">
                <div class="user-box">
                  <img :src="r.buyerAvatar || '/assets/avatars/avatar-default.svg'" :alt="r.buyerNickname" />
                  <div>
                    <b>{{ r.buyerNickname }}</b>
                    <span>订单号 {{ r.orderNo }}</span>
                  </div>
                </div>
                <div class="review-tags">
                  <el-tag :type="reviewStatusMap[r.status]?.type || 'info'" round effect="light" size="small">
                    {{ reviewStatusMap[r.status]?.text || r.status }}
                  </el-tag>
                  <span class="review-date">{{ dateText(r.createdAt) }}</span>
                </div>
              </div>
              <div class="msg-product">
                <img :src="r.productCover" :alt="r.productName" />
                <div>
                  <b>{{ r.productName }}</b>
                  <el-rate :model-value="r.rating" disabled size="small" style="margin-top: 2px" />
                </div>
              </div>
              <p class="review-content">{{ r.content }}</p>
              <div v-if="r.images?.length" class="review-images">
                <el-image
                  v-for="(img, i) in r.images"
                  :key="i"
                  :src="img"
                  :preview-src-list="r.images"
                  :initial-index="i"
                  fit="cover"
                  class="review-img"
                  preview-teleported
                />
              </div>
              <div v-if="r.reply" class="bubble-row merchant">
                <span class="bubble-tag me">我的回复</span>
                <p class="bubble reply">{{ r.reply }}</p>
                <span class="bubble-time">{{ dateText(r.replyAt) }}</span>
              </div>
              <div class="msg-actions">
                <el-button type="primary" round size="small" @click="openReply('review', r)">
                  {{ r.reply ? '修改回复' : '回复评价' }}
                </el-button>
              </div>
            </article>
          </template>
          <EmptyBox v-else-if="!reviewLoading" icon="✍️" text="暂时没有符合条件的买家评价" />
        </div>
        <div v-if="reviewTotal > reviewSize" class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="reviewTotal"
            :page-size="reviewSize"
            :current-page="reviewPage"
            @current-change="changeReviewPage"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="replyDialog" :title="replyType === 'message' ? '回复咨询留言' : '回复买家评价'" width="520px" append-to-body>
      <div v-if="replyTarget" class="reply-context">
        <b>{{ replyTarget.buyerNickname }}</b>
        <p>{{ replyTarget.content }}</p>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        maxlength="500"
        show-word-limit
        :placeholder="replyType === 'message' ? '感谢咨询，耐心解答买家的问题…' : '感谢您的评价，真诚回应买家的反馈…'"
      />
      <p v-if="replyType === 'review'" class="reply-note">回复会展示在商品详情页的买家评价下方。</p>
      <template #footer>
        <el-button @click="replyDialog = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">发布回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.farmer-messages {
  min-height: 60vh;
}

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

.message-panel {
  padding: 16px 20px 20px;
  border-radius: 18px;
}

.main-tabs {
  display: flex;
  gap: 8px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0ede5;
}

.main-tab {
  border: none;
  background: #f4f7f2;
  padding: 9px 18px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 700;
  color: #5e7264;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.2s;
}

.main-tab:hover {
  background: #e9f3ec;
  color: var(--sw-green-700);
}

.main-tab.active {
  background: var(--sw-green-700);
  color: #fff;
  box-shadow: 0 6px 14px rgba(47, 125, 79, 0.22);
}

.sub-tabs {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-wrap: wrap;
  padding: 12px 0;
}

.sub-tab {
  border: none;
  background: transparent;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: #778a7d;
  cursor: pointer;
  font-family: inherit;
}

.sub-tab:hover {
  background: var(--sw-green-50);
}

.sub-tab.active {
  background: #e6f2e9;
  color: var(--sw-green-800);
}

.unreplied-check {
  margin-left: 6px;
}

.unreplied-check :deep(.el-checkbox__label) {
  font-size: 12px;
  color: #778a7d;
}

.total-text {
  margin-left: auto;
  font-size: 12px;
  color: #97a49a;
}

.list-main {
  min-height: 160px;
}

.msg-card {
  border: 1px solid #ece8dd;
  border-radius: 16px;
  padding: 13px 15px;
  margin-bottom: 12px;
}

.msg-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.user-box img {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  object-fit: cover;
}

.user-box div {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
  min-width: 0;
}

.user-box b {
  font-size: 13px;
  color: #344a3c;
}

.user-box span {
  font-size: 11px;
  color: #96a398;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.msg-product {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-top: 10px;
  padding: 8px 10px;
  border-radius: 11px;
  background: #f8faf6;
}

.msg-product img {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.msg-product div {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
  min-width: 0;
}

.msg-product b {
  font-size: 13px;
  color: #33493b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.msg-product span {
  font-size: 11px;
  color: #8d9c91;
}

.msg-time {
  margin-left: auto;
  flex-shrink: 0;
  font-size: 11px;
  color: #a2aea4;
}

.bubble-row {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.bubble-tag {
  flex-shrink: 0;
  padding: 2px 8px;
  border-radius: 6px;
  background: #eef2ee;
  color: #728579;
  font-size: 11px;
  margin-top: 1px;
}

.bubble-tag.me {
  background: #e6f2e9;
  color: var(--sw-green-700);
}

.bubble {
  flex: 1;
  min-width: 160px;
  padding: 7px 11px;
  border-radius: 10px;
  background: #f7f8f5;
  font-size: 13px;
  line-height: 1.75;
  color: #3e5345;
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble.reply {
  background: #fff8ec;
  border: 1px solid #ffe9c9;
  color: #5e4b33;
  flex: 1;
}

.bubble-time {
  font-size: 11px;
  color: #a5b0a7;
  align-self: flex-end;
  white-space: nowrap;
}

.review-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.review-date {
  font-size: 11px;
  color: #a2aea4;
}

.review-content {
  margin-top: 9px;
  font-size: 13px;
  line-height: 1.8;
  color: #3c5143;
  white-space: pre-wrap;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 7px;
  margin-top: 8px;
}

.review-img {
  width: 78px;
  height: 66px;
  border-radius: 9px;
  overflow: hidden;
  cursor: zoom-in;
}

.msg-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}

.reply-context {
  padding: 10px 12px;
  border-radius: 11px;
  background: #f7faf7;
  margin-bottom: 12px;
}

.reply-context b {
  font-size: 13px;
  color: var(--sw-green-800);
}

.reply-context p {
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.7;
  color: #5c7062;
  white-space: pre-wrap;
}

.reply-note {
  margin-top: 6px;
  font-size: 12px;
  color: #94a197;
}

@media (max-width: 768px) {
  .page-head h1 {
    font-size: 21px;
  }
  .page-head p {
    font-size: 12px;
    line-height: 1.6;
  }
  .message-panel {
    padding: 12px;
  }
  .main-tab {
    flex: 1;
    padding: 8px 8px;
    font-size: 13px;
  }
  .msg-card {
    padding: 11px;
  }
  .bubble-time {
    display: none;
  }
  .review-date {
    display: none;
  }
  .total-text {
    width: 100%;
    margin-left: 0;
    text-align: right;
  }
}
</style>
