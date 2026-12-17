<template>
  <div class="not-found">
    <div class="box">
      <div class="emoji">🌿</div>
      <div class="code">404</div>
      <h1>这片田垄还没长出页面</h1>
      <p>您访问的页面不存在，可能已经下架或被移到了别处。</p>
      <div class="actions">
        <el-button type="primary" round size="large" @click="$router.push('/')">返回首页</el-button>
        <el-button round size="large" @click="$router.push('/products')">去逛汕尾好物</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(circle at 50% 30%, #f0f7f0, #f6f3ec 60%);
  padding: 24px;
  text-align: center;
}

.emoji {
  font-size: 60px;
}

.code {
  font-size: 92px;
  font-weight: 800;
  color: var(--sw-green-700);
  letter-spacing: 6px;
  line-height: 1.1;
}

h1 {
  margin-top: 4px;
  font-size: 26px;
  font-weight: 800;
  letter-spacing: 1px;
}

p {
  margin: 8px 0 24px;
  color: var(--sw-muted);
}

.actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
