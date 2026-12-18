<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">🐾</div>
        <div>
          <div class="brand-name">爪伴</div>
          <div class="brand-sub">校园宠物寄养平台</div>
        </div>
      </div>

      <nav class="nav">
        <div class="nav-group">常用</div>
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item) }"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="side-footer">
        <div class="demo-card">
          <div class="demo-title">演示账号</div>
          <div class="demo-line">owner / sitter / admin</div>
          <div class="demo-line">密码统一 123456</div>
        </div>
        <div class="user-chip">
          <div class="user-avatar">{{ initial }}</div>
          <div class="user-meta">
            <div class="user-name">{{ auth.displayName }}</div>
            <div class="user-role">{{ roleName }}</div>
          </div>
          <el-tooltip content="退出登录" placement="top">
            <button class="logout" @click="logout">
              <el-icon><SwitchButton /></el-icon>
            </button>
          </el-tooltip>
        </div>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">
          <span class="crumb-muted">爪伴</span>
          <span class="crumb-sep">/</span>
          <span>{{ route.meta.title || '工作台' }}</span>
        </div>
        <div class="topbar-right">
          <div class="date">{{ today }}</div>
          <div class="role-badge">{{ roleName }}</div>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import { ROLE_NAME } from '../utils/constants'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const today = dayjs().format('YYYY 年 M 月 D 日')
const roleName = computed(() => ROLE_NAME[auth.role] || '访客')
const initial = computed(() => (auth.displayName || '同').slice(0, 1))

const common = [
  { path: '/home', label: '工作台', icon: 'House' },
  { path: '/demands', label: '需求大厅', icon: 'Search' }
]
const ownerMenus = [
  ...common,
  { path: '/pets', label: '宠物档案', icon: 'Avatar' },
  { path: '/demands/mine', label: '我的发布', icon: 'Document' },
  { path: '/orders', label: '托管订单', icon: 'Tickets' },
  { path: '/wallet', label: '我的钱包', icon: 'Wallet' }
]
const sitterMenus = [
  ...common,
  { path: '/applications', label: '我的申请', icon: 'Document' },
  { path: '/orders', label: '托管订单', icon: 'Tickets' },
  { path: '/wallet', label: '我的钱包', icon: 'Wallet' },
  { path: '/sitter/apply', label: '寄养人认证', icon: 'Medal' }
]
const adminMenus = [
  { path: '/admin/dashboard', label: '经营看板', icon: 'DataAnalysis' },
  { path: '/admin/sitters', label: '认证审核', icon: 'Stamp' },
  { path: '/admin/abnormals', label: '异常仲裁', icon: 'Warning' },
  { path: '/admin/users', label: '用户管理', icon: 'User' }
]

const menus = computed(() => {
  if (auth.role === 'OWNER') return ownerMenus
  if (auth.role === 'SITTER') return sitterMenus
  return adminMenus
})

const isActive = (item) => {
  if (item.path === '/demands') {
    return route.path === '/demands' || (route.path.startsWith('/demands/') && !['/demands/mine', '/demands/publish'].includes(route.path))
  }
  return route.path === item.path
}

const logout = async () => {
  await ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', {
    confirmButtonText: '退出',
    cancelButtonText: '再看看',
    type: 'warning'
  })
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.shell {
  display: flex;
  min-height: 100vh;
  background: var(--bg);
}

.sidebar {
  width: 238px;
  flex: none;
  background: linear-gradient(180deg, #1e4034 0%, #183329 100%);
  color: #dfe9e2;
  display: flex;
  flex-direction: column;
  padding: 22px 16px 16px;
  position: sticky;
  top: 0;
  height: 100vh;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 8px 22px;
}

.brand-mark {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: #f6e7ce;
  display: grid;
  place-items: center;
  font-size: 22px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.18);
}

.brand-name {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 1px;
  color: #fff;
}

.brand-sub {
  font-size: 11px;
  color: #9db3a7;
  margin-top: 2px;
  letter-spacing: 0.4px;
}

.nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  overflow-y: auto;
}

.nav-group {
  font-size: 11px;
  color: #78907f;
  letter-spacing: 2px;
  padding: 8px 12px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 11px 13px;
  border-radius: 12px;
  color: #c5d5cb;
  font-size: 14px;
  transition: all 0.18s ease;
}

.nav-item .el-icon {
  font-size: 17px;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}

.nav-item.active {
  background: #f2f7f2;
  color: #1f4d3f;
  font-weight: 650;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.18);
}

.side-footer {
  margin-top: 14px;
}

.demo-card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 10px 12px;
  margin-bottom: 12px;
}

.demo-title {
  font-size: 11px;
  color: #9db3a7;
  margin-bottom: 5px;
  letter-spacing: 1px;
}

.demo-line {
  font-size: 11px;
  color: #cfdcd4;
  line-height: 1.7;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.07);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e5a878, #d98a56);
  color: #3a2113;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.user-meta {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: 13px;
  color: #fff;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-role {
  font-size: 11px;
  color: #9db3a7;
  margin-top: 2px;
}

.logout {
  border: none;
  background: transparent;
  color: #a9bcb0;
  cursor: pointer;
  padding: 4px;
  border-radius: 8px;
  display: grid;
  place-items: center;
}

.logout:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 62px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  background: rgba(244, 246, 239, 0.86);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(228, 233, 225, 0.9);
  position: sticky;
  top: 0;
  z-index: 10;
}

.crumb {
  font-size: 13px;
  color: var(--ink-2);
  font-weight: 600;
}

.crumb-muted {
  color: var(--muted);
  font-weight: 500;
}

.crumb-sep {
  margin: 0 8px;
  color: #c3ccc4;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.date {
  font-size: 12px;
  color: var(--muted);
}

.role-badge {
  font-size: 12px;
  padding: 5px 11px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--line);
  color: var(--brand);
  font-weight: 600;
}

.content {
  flex: 1;
  min-width: 0;
}

@media (max-width: 900px) {
  .sidebar {
    width: 76px;
    padding: 18px 10px;
  }
  .brand-copy,
  .nav-item span,
  .side-footer {
    display: none;
  }
  .nav-item {
    justify-content: center;
  }
  .page {
    padding: 18px;
  }
}
</style>
