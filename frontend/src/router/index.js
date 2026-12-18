import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '工作台' } },
      { path: 'pets', name: 'pets', component: () => import('../views/Pets.vue'), meta: { roles: ['OWNER'], title: '宠物档案' } },
      { path: 'demands', name: 'demands', component: () => import('../views/Hall.vue'), meta: { title: '需求大厅' } },
      { path: 'demands/mine', name: 'my-demands', component: () => import('../views/MyDemands.vue'), meta: { roles: ['OWNER'], title: '我的发布' } },
      { path: 'demands/publish', name: 'publish-demand', component: () => import('../views/PublishDemand.vue'), meta: { roles: ['OWNER'], title: '发布需求' } },
      { path: 'demands/:id', name: 'demand-detail', component: () => import('../views/DemandDetail.vue'), meta: { title: '需求详情' } },
      { path: 'applications', name: 'applications', component: () => import('../views/MyApplications.vue'), meta: { roles: ['SITTER'], title: '我的申请' } },
      { path: 'orders', name: 'orders', component: () => import('../views/Orders.vue'), meta: { title: '托管订单' } },
      { path: 'orders/:id', name: 'order-detail', component: () => import('../views/OrderDetail.vue'), meta: { title: '订单详情' } },
      { path: 'wallet', name: 'wallet', component: () => import('../views/Wallet.vue'), meta: { title: '我的钱包' } },
      { path: 'sitter/apply', name: 'sitter-apply', component: () => import('../views/SitterApply.vue'), meta: { roles: ['SITTER'], title: '寄养人认证' } },
      { path: 'admin/dashboard', name: 'admin-dashboard', component: () => import('../views/admin/Dashboard.vue'), meta: { roles: ['ADMIN'], title: '经营看板' } },
      { path: 'admin/sitters', name: 'admin-sitters', component: () => import('../views/admin/Sitters.vue'), meta: { roles: ['ADMIN'], title: '认证审核' } },
      { path: 'admin/abnormals', name: 'admin-abnormals', component: () => import('../views/admin/Abnormals.vue'), meta: { roles: ['ADMIN'], title: '异常仲裁' } },
      { path: 'admin/users', name: 'admin-users', component: () => import('../views/admin/Users.vue'), meta: { roles: ['ADMIN'], title: '用户管理' } },
      { path: '403', name: 'forbidden', component: () => import('../views/Forbidden.vue'), meta: { title: '无权访问' } }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFound.vue'), meta: { public: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  document.title = to.meta.title ? `${to.meta.title} · 爪伴` : '爪伴 · 校园宠物寄养平台'

  if (to.meta.public) {
    if (to.name === 'login' && auth.isLogin) {
      return '/home'
    }
    return true
  }
  if (!auth.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) {
    return '/403'
  }
  return true
})

export default router
