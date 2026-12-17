<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import http from '../api/http'

const props = defineProps({
  modelValue: { type: [String, Array], default: '' },
  multiple: { type: Boolean, default: false },
  limit: { type: Number, default: 5 },
  tip: { type: String, default: '' },
})
const emit = defineEmits(['update:modelValue'])

const urls = computed(() => {
  if (props.multiple) return Array.isArray(props.modelValue) ? props.modelValue : []
  return props.modelValue ? [props.modelValue] : []
})

const fileList = computed(() =>
  urls.value.map((url, index) => ({ name: `图片${index + 1}`, url, status: 'success' }))
)

function beforeUpload(file) {
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('单张图片不能超过 10MB')
    return false
  }
  return true
}

async function customUpload(options) {
  const formData = new FormData()
  formData.append('file', options.file)
  try {
    const data = await http.post('/upload', formData)
    if (props.multiple) {
      emit('update:modelValue', [...urls.value, data.url])
    } else {
      emit('update:modelValue', data.url)
    }
    options.onSuccess(data)
  } catch (e) {
    options.onError(e)
  }
}

function handleRemove(file) {
  if (props.multiple) {
    emit('update:modelValue', urls.value.filter((u) => u !== file.url))
  } else {
    emit('update:modelValue', '')
  }
}

function handleExceed() {
  ElMessage.warning(`最多上传 ${props.limit} 张图片`)
}

function handlePreview(file) {
  if (file.url) window.open(file.url, '_blank')
}
</script>

<template>
  <div class="image-upload">
    <el-upload
      :file-list="fileList"
      :limit="multiple ? limit : 1"
      list-type="picture-card"
      accept="image/*"
      :before-upload="beforeUpload"
      :http-request="customUpload"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      :on-preview="handlePreview"
    >
      <el-icon><Plus /></el-icon>
    </el-upload>
    <div v-if="tip" class="upload-tip">{{ tip }}</div>
  </div>
</template>

<style scoped>
.image-upload {
  width: 100%;
}

.image-upload :deep(.el-upload--picture-card),
.image-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 108px;
  height: 108px;
  border-radius: 12px;
}

.image-upload :deep(.el-upload--picture-card) {
  background: #f7faf7;
  border-color: #dbe5dc;
}

.upload-tip {
  margin-top: 4px;
  font-size: 12px;
  color: var(--sw-muted);
  line-height: 1.5;
}
</style>
