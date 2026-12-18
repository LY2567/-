<template>
  <div class="page">
    <div class="card pad state-card">
      <div class="code">403</div>
      <div class="emoji">🙈</div>
      <h2>这个页面不属于你的角色</h2>
      <p>后端在接口层做了角色与数据边界校验，前端隐藏入口只是顺手的事。</p>
      <div class="actions">
        <el-button type="primary" @click="$router.push('/home')">回到工作台</el-button>
        <el-button @click="logout">切换账号</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const logout = () => {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.state-card {
  max-width: 560px;
  margin: 8vh auto 0;
  text-align: center;
  padding: 48px 36px;
}

.code {
  font-size: 80px;
  font-weight: 900;
  letter-spacing: -4px;
  color: var(--brand-soft);
  line-height: 1;
}

.emoji {
  font-size: 40px;
  margin-top: -22px;
}

h2 {
  margin-top: 14px;
  font-size: 22px;
}

p {
  color: var(--muted);
  font-size: 13px;
  line-height: 1.9;
  margin-top: 10px;
}

.actions {
  margin-top: 24px;
  display: flex;
  justify-content: center;
  gap: 10px;
}
</style>
