<script setup>
defineProps({
  icon: { type: String, default: '🌿' },
  text: { type: String, default: '这里还没有内容' },
  actionText: { type: String, default: '' },
})
defineEmits(['action'])
</script>

<template>
  <div class="empty-box">
    <div class="empty-icon">{{ icon }}</div>
    <div class="empty-text">{{ text }}</div>
    <el-button v-if="actionText" type="primary" round @click="$emit('action')">{{ actionText }}</el-button>
  </div>
</template>
