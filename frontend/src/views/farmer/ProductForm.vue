<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import ImageUpload from '../../components/ImageUpload.vue'
import { productAuditMap } from '../../utils/format'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const saving = ref(false)
const categories = ref([])
const formRef = ref()
const auditStatus = ref('')
const auditRemark = ref('')

function emptyTrace() {
  return {
    origin: '',
    environment: '',
    fertilizer: '',
    irrigation: '',
    pestControl: '',
    harvestTime: '',
    qualityReport: '',
    description: '',
    images: [],
  }
}

function emptyForm() {
  return {
    categoryId: null,
    name: '',
    subtitle: '',
    cover: '',
    images: [],
    price: undefined,
    originalPrice: '',
    unit: '',
    origin: '',
    stock: 0,
    description: '',
    status: 'ON_SALE',
    trace: emptyTrace(),
  }
}

const form = reactive(emptyForm())
const rules = {
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'change' }],
  unit: [{ required: true, message: '请输入计价单位，例如：5斤装', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }],
  cover: [{ required: true, message: '请上传商品封面图', trigger: 'change' }],
}

async function init() {
  loading.value = true
  Object.assign(form, emptyForm())
  auditStatus.value = ''
  auditRemark.value = ''
  try {
    categories.value = await http.get('/categories')
    if (isEdit.value) {
      const data = await http.get(`/farmer/products/${route.params.id}`)
      Object.assign(form, {
        categoryId: data.categoryId,
        name: data.name || '',
        subtitle: data.subtitle || '',
        cover: data.cover || '',
        images: data.images || [],
        price: Number(data.price),
        originalPrice: data.originalPrice || '',
        unit: data.unit || '',
        origin: data.origin || '',
        stock: data.stock ?? 0,
        description: data.description || '',
        status: data.status || 'ON_SALE',
        trace: { ...emptyTrace(), ...(data.trace || {}) },
      })
      auditStatus.value = data.auditStatus || ''
      auditRemark.value = data.auditRemark || ''
    }
  } finally {
    loading.value = false
  }
}

async function save() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    ElMessage.warning('请完善带 * 的必填信息')
    return
  }
  saving.value = true
  try {
    const payload = {
      categoryId: form.categoryId,
      name: form.name.trim(),
      subtitle: form.subtitle?.trim() || null,
      cover: form.cover,
      images: form.images,
      price: Number(form.price),
      originalPrice: form.originalPrice?.trim() || null,
      unit: form.unit.trim(),
      origin: form.origin?.trim() || null,
      stock: Number(form.stock),
      description: form.description?.trim() || null,
      status: form.status,
      trace: {
        origin: form.trace.origin?.trim() || null,
        environment: form.trace.environment?.trim() || null,
        fertilizer: form.trace.fertilizer?.trim() || null,
        irrigation: form.trace.irrigation?.trim() || null,
        pestControl: form.trace.pestControl?.trim() || null,
        harvestTime: form.trace.harvestTime?.trim() || null,
        qualityReport: form.trace.qualityReport?.trim() || null,
        description: form.trace.description?.trim() || null,
        images: form.trace.images || [],
      },
    }
    if (isEdit.value) {
      await http.put(`/farmer/products/${route.params.id}`, payload)
      ElMessage.success('商品修改已提交审核，审核通过后在用户端展示')
    } else {
      await http.post('/farmer/products', payload)
      ElMessage.success('农产品已发布，等待平台管理员审核')
    }
    router.push('/farmer/products')
  } finally {
    saving.value = false
  }
}

watch(
  () => route.params.id,
  () => {
    if (route.name === 'farmer-product-new' || route.name === 'farmer-product-edit') init()
  }
)

onMounted(init)
</script>

<template>
  <div v-loading="loading" class="product-form-page">
    <div class="form-head">
      <button class="back-btn" type="button" @click="router.push('/farmer/products')">
        <el-icon><ArrowLeft /></el-icon> 返回商品管理
      </button>
      <h1>{{ isEdit ? '编辑农产品' : '发布农产品' }}</h1>
      <p>把汕尾的好物介绍清楚，配上好看的图片与详实的溯源信息，更容易获得消费者的信任。</p>
    </div>

    <div class="form-layout">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form-main">
        <div class="panel">
          <h2 class="panel-title">🛍 基本信息</h2>
          <div class="form-grid">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="`${c.icon || ''} ${c.name}`" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" maxlength="60" show-word-limit placeholder="例如：汕尾脐橙" />
            </el-form-item>
            <el-form-item label="卖点副标题" class="span-2">
              <el-input v-model="form.subtitle" maxlength="80" show-word-limit placeholder="一句话说清楚它为什么好吃，例如：北纬 22.8° 的阳光，皮薄多汁" />
            </el-form-item>
            <el-form-item label="售价（元）" prop="price">
              <el-input-number v-model="form.price" :min="0.01" :max="999999" :precision="2" :step="1" controls-position="right" style="width: 100%" />
            </el-form-item>
            <el-form-item label="划线价（元，选填）">
              <el-input v-model="form.originalPrice" placeholder="仅展示用，例如：49.90" />
            </el-form-item>
            <el-form-item label="计价单位" prop="unit">
              <el-input v-model="form.unit" maxlength="20" placeholder="例如：5斤装 / 盒 / 条" />
            </el-form-item>
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" :max="999999" controls-position="right" style="width: 100%" />
            </el-form-item>
            <el-form-item label="产地" class="span-2">
              <el-input v-model="form.origin" maxlength="80" placeholder="例如：汕尾市赤石镇脐橙基地" />
            </el-form-item>
            <el-form-item label="上架状态" class="span-2">
              <el-radio-group v-model="form.status">
                <el-radio-button value="ON_SALE">立即上架</el-radio-button>
                <el-radio-button value="OFF_SHELF">暂不上架</el-radio-button>
              </el-radio-group>
              <span class="field-tip">上架后仍需管理员审核通过才会在用户端展示。</span>
            </el-form-item>
          </div>

          <el-form-item label="商品封面图" prop="cover">
            <ImageUpload v-model="form.cover" :limit="1" tip="封面图会展示在商品列表，建议上传 4:3 的清晰图片，支持 jpg / png / webp / svg" />
          </el-form-item>
          <el-form-item label="商品轮播图（选填，最多 5 张）">
            <ImageUpload v-model="form.images" multiple :limit="5" tip="第一张会作为详情页默认展示图；不上传时默认使用封面图" />
          </el-form-item>
          <el-form-item label="图文详情">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="6"
              maxlength="2000"
              show-word-limit
              placeholder="介绍农产品的口感、特色、种植方式、食用建议等，可换行分段"
            />
          </el-form-item>
        </div>

        <div class="panel">
          <div class="trace-head">
            <div>
              <h2 class="panel-title">🛡 生长溯源档案</h2>
              <p class="panel-sub">溯源信息会在用户端的「生长溯源」中公开展示，让消费者买得放心。</p>
            </div>
            <span class="trace-badge">随商品一起提交审核</span>
          </div>
          <div class="form-grid">
            <el-form-item label="溯源产地">
              <el-input v-model="form.trace.origin" maxlength="100" placeholder="例如：汕尾市赤石镇脐橙基地（海拔 620 米）" />
            </el-form-item>
            <el-form-item label="采收 / 上市时间">
              <el-input v-model="form.trace.harvestTime" maxlength="50" placeholder="例如：11 月中旬—次年 1 月，现摘现发" />
            </el-form-item>
            <el-form-item label="生长环境">
              <el-input v-model="form.trace.environment" type="textarea" :rows="2" maxlength="200" placeholder="土壤、海拔、日照、水质等" />
            </el-form-item>
            <el-form-item label="施肥记录">
              <el-input v-model="form.trace.fertilizer" type="textarea" :rows="2" maxlength="200" placeholder="例如：腐熟羊粪有机肥，每年 2 次，不施化学氮肥" />
            </el-form-item>
            <el-form-item label="灌溉 / 水源">
              <el-input v-model="form.trace.irrigation" type="textarea" :rows="2" maxlength="200" placeholder="例如：山泉引水 + 滴灌" />
            </el-form-item>
            <el-form-item label="病虫害防治">
              <el-input v-model="form.trace.pestControl" type="textarea" :rows="2" maxlength="200" placeholder="例如：黄板、杀虫灯物理防治，采前 45 天停药" />
            </el-form-item>
            <el-form-item label="质量检测报告" class="span-2">
              <el-input v-model="form.trace.qualityReport" maxlength="200" placeholder="例如：农残快检合格；检测报告编号 SC-JC-2026-018" />
            </el-form-item>
            <el-form-item label="溯源说明" class="span-2">
              <el-input v-model="form.trace.description" type="textarea" :rows="2" maxlength="400" placeholder="补充说明农事记录、采摘流程等" />
            </el-form-item>
          </div>
          <el-form-item label="溯源相册（选填，最多 3 张）">
            <ImageUpload v-model="form.trace.images" multiple :limit="3" tip="可上传果园、水域、检测报告等实拍图片" />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button round size="large" @click="router.push('/farmer/products')">取消</el-button>
          <el-button type="primary" round size="large" :loading="saving" @click="save">
            {{ isEdit ? '保存并提交审核' : '发布农产品' }}
          </el-button>
        </div>
      </el-form>

      <aside class="form-aside">
        <div class="panel tips-card">
          <h3>📋 发布须知</h3>
          <ul>
            <li><b>先审核后展示</b><span>新发布或修改后的商品会进入「待审核」，管理员审核通过后才在用户端展示。</span></li>
            <li><b>库存与上下架</b><span>在商品管理中可以随时改库存、上下架，不需要重新审核。</span></li>
            <li><b>真实溯源</b><span>请如实填写产地、生长环境、施肥与检测信息，这些内容会公开给消费者。</span></li>
            <li><b>图片规范</b><span>支持 jpg / png / webp / gif / svg / bmp，单张不超过 10MB。</span></li>
          </ul>
        </div>
        <div v-if="isEdit" class="panel audit-card">
          <h3>当前审核状态</h3>
          <el-tag v-if="auditStatus" :type="productAuditMap[auditStatus]?.type || 'info'" round effect="light">
            {{ productAuditMap[auditStatus]?.text || auditStatus }}
          </el-tag>
          <p v-if="auditRemark">{{ auditRemark }}</p>
          <p v-else class="muted">暂无审核备注</p>
          <span class="audit-note">保存修改后将重新提交审核。</span>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.product-form-page {
  min-height: 60vh;
}

.form-head {
  margin-bottom: 16px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  border: none;
  background: none;
  color: #7d8f82;
  font-size: 13px;
  padding: 0;
  cursor: pointer;
  font-family: inherit;
  margin-bottom: 6px;
}

.back-btn:hover {
  color: var(--sw-green-700);
}

.form-head h1 {
  font-size: 25px;
  font-weight: 800;
}

.form-head p {
  margin-top: 3px;
  font-size: 13px;
  color: #829187;
}

.form-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 268px;
  gap: 16px;
  align-items: start;
}

.form-main .panel {
  border-radius: 18px;
  padding: 22px 24px 8px;
  margin-bottom: 16px;
}

.form-main .panel-title {
  margin-bottom: 16px;
  font-size: 18px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.form-grid .span-2 {
  grid-column: 1 / -1;
}

.form-main :deep(.el-form-item__label) {
  font-weight: 600;
  color: #485d4f;
  padding-bottom: 2px;
  margin-bottom: 0;
}

.form-main :deep(.el-form-item) {
  margin-bottom: 17px;
}

.field-tip {
  margin-left: 10px;
  font-size: 12px;
  color: #95a298;
}

.panel-sub {
  margin: -8px 0 16px;
  font-size: 13px;
  color: #89998e;
}

.trace-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.trace-head .panel-title {
  margin-bottom: 4px;
}

.trace-badge {
  flex-shrink: 0;
  padding: 3px 10px;
  border-radius: 999px;
  background: #edf7f0;
  color: var(--sw-green-700);
  font-size: 11px;
  font-weight: 700;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-bottom: 24px;
}

.form-aside {
  position: sticky;
  top: 88px;
}

.tips-card,
.audit-card {
  padding: 18px;
}

.tips-card h3,
.audit-card h3 {
  font-size: 15px;
  font-weight: 800;
  margin-bottom: 12px;
}

.tips-card li {
  padding: 10px 0;
  border-top: 1px dashed #eee9dd;
}

.tips-card li:first-child {
  border-top: none;
  padding-top: 0;
}

.tips-card b {
  display: block;
  font-size: 13px;
  color: #344c3c;
}

.tips-card span {
  display: block;
  margin-top: 3px;
  font-size: 12px;
  line-height: 1.7;
  color: #839488;
}

.audit-card {
  margin-top: 14px;
}

.audit-card p {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.7;
  color: #bd5c57;
}

.audit-card p.muted {
  color: #99a69c;
}

.audit-note {
  display: block;
  margin-top: 8px;
  font-size: 11px;
  color: #99a69c;
}

@media (max-width: 1024px) {
  .form-layout {
    grid-template-columns: 1fr;
  }
  .form-aside {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 14px;
  }
  .audit-card {
    margin-top: 0;
  }
}

@media (max-width: 640px) {
  .form-head h1 {
    font-size: 21px;
  }
  .form-main .panel {
    padding: 16px 12px 4px;
  }
  .form-grid {
    grid-template-columns: 1fr;
  }
  .form-aside {
    grid-template-columns: 1fr;
  }
  .form-actions {
    position: sticky;
    bottom: 0;
    z-index: 10;
    background: rgba(255, 255, 255, 0.94);
    padding: 10px 10px;
    border-radius: 14px;
    box-shadow: 0 -4px 16px rgba(31, 81, 55, 0.08);
  }
  .trace-head {
    flex-direction: column;
  }
  .field-tip {
    display: block;
    margin: 4px 0 0;
    line-height: 1.6;
  }
}
</style>
