<template>
  <div class="notfound">
    <div class="card paw-card">
      <div class="paw">🐾</div>
      <div class="code">404</div>
      <h2>这条小路走丢了</h2>
      <p>页面不存在，或者被寄养人带去遛弯了。</p>
      <el-button type="primary" @click="$router.push('/home')">回到首页</el-button>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.notfound {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: var(--bg);
}

.paw-card {
  text-align: center;
  padding: 48px 56px;
  max-width: 420px;
}

.paw {
  font-size: 54px;
}

.code {
  font-size: 64px;
  font-weight: 900;
  letter-spacing: -3px;
  color: var(--brand-soft);
  line-height: 1.1;
}

h2 {
  font-size: 22px;
  margin-top: 8px;
}

p {
  color: var(--muted);
  font-size: 13px;
  margin: 10px 0 22px;
}
</style>
