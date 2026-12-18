<template>
  <div class="page">
    <div class="hero">
      <div class="hero-copy">
        <div class="hello">Hi，{{ auth.displayName }} 👋</div>
        <h1 v-if="auth.role === 'OWNER'">今天也把毛孩子照顾好</h1>
        <h1 v-else>接一单，做一天靠谱的铲屎官</h1>
        <p v-if="auth.role === 'OWNER'">
          假期离校不用愁：发布需求、挑一位认证寄养人，托管付款后每天都能看到打卡照片。
        </p>
        <p v-else>
          浏览同学发布的需求，申请接单后按天打卡，服务结束自动结算到钱包。
        </p>
        <div class="hero-actions">
          <el-button v-if="auth.role === 'OWNER'" type="primary" size="large" @click="$router.push('/demands/publish')">
            发布寄养需求
          </el-button>
          <el-button v-else type="primary" size="large" @click="$router.push('/demands')">
            去需求大厅
          </el-button>
          <el-button v-if="auth.role === 'OWNER'" size="large" @click="$router.push('/pets')">管理宠物档案</el-button>
          <el-button v-else size="large" @click="$router.push('/sitter/apply')">完善寄养人认证</el-button>
        </div>
      </div>
      <div class="hero-art">
        <div class="art-card">
          <div class="art-emoji">🐕</div>
          <div class="art-line">今日打卡</div>
          <div class="art-sub">喂食 · 换水 · 遛狗 · 照片</div>
          <div class="art-tick">✓ 已完成</div>
        </div>
        <div class="art-card small-card">
          <div class="art-emoji">🐈</div>
          <div class="art-line">托管中</div>
          <div class="art-sub">¥ 45 / 天</div>
        </div>
      </div>
    </div>

    <div class="stat-row">
      <div v-for="item in stats" :key="item.label" class="stat-card card">
        <div class="stat-icon" :style="{ background: item.bg }">{{ item.emoji }}</div>
        <div>
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </div>
      </div>
    </div>

    <div class="grid-2">
      <div class="card pad">
        <div class="section-title">托管旅程</div>
        <div class="journey">
          <div v-for="(step, index) in journey" :key="step.title" class="journey-item">
            <div class="journey-dot">{{ index + 1 }}</div>
            <div>
              <div class="journey-title">{{ step.title }}</div>
              <div class="journey-desc">{{ step.desc }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="card pad">
        <div class="section-title">最近订单</div>
        <div v-if="recentOrders.length === 0" class="empty">
          <el-empty description="还没有托管订单" :image-size="72" />
        </div>
        <div v-else class="recent">
          <div v-for="order in recentOrders" :key="order.id" class="recent-item" @click="$router.push(`/orders/${order.id}`)">
            <PetAvatar :species="order.petSpecies" :avatar="order.petAvatar" size="sm" />
            <div class="recent-main">
              <div class="recent-title">{{ order.petName }} · {{ MODE[order.mode] }}</div>
              <div class="recent-sub">{{ fmtDate(order.startDate) }} 至 {{ fmtDate(order.endDate) }}</div>
            </div>
            <StatusPill :status="order.status" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { orderApi, petApi, demandApi, applicationApi, sitterApi, walletApi } from '../api'
import { MODE } from '../utils/constants'
import { fmtDate, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'

const auth = useAuthStore()
const router = useRouter()

const pets = ref([])
const demands = ref([])
const applications = ref([])
const orders = ref([])
const profile = ref(null)

const journey = [
  { title: '发布需求', desc: '选宠物、定日期与每天单价' },
  { title: '申请与选定', desc: '寄养人申请，主人查看资质后选一人' },
  { title: '托管付款', desc: '款项进入平台托管，服务结束再结算' },
  { title: '每日打卡', desc: '喂食、遛狗、照片，一天一条记录' },
  { title: '交接与评价', desc: '双方面交确认，按实际天数结算' }
]

const stats = computed(() => {
  if (auth.role === 'OWNER') {
    return [
      { label: '宠物档案', value: pets.value.length, emoji: '🐾', bg: '#f6ead8' },
      { label: '我的发布', value: demands.value.length, emoji: '📣', bg: '#e5f1ea' },
      { label: '托管订单', value: totalOrders.value, emoji: '📦', bg: '#e8eef7' },
      { label: '钱包余额', value: money(wallet.value), emoji: '💰', bg: '#fbeade' }
    ]
  }
  return [
    { label: '待接需求', value: hallCount.value, emoji: '🔎', bg: '#e5f1ea' },
    { label: '我的申请', value: applications.value.length, emoji: '📝', bg: '#f6ead8' },
    { label: '托管订单', value: totalOrders.value, emoji: '📦', bg: '#e8eef7' },
    { label: '认证状态', value: verifyText.value, emoji: '🛡️', bg: '#fbeade' }
  ]
})

const totalOrders = ref(0)
const wallet = ref(0)
const hallCount = ref(0)

const verifyText = computed(() => {
  const map = { NONE: '未提交', PENDING: '审核中', APPROVED: '已认证', REJECTED: '已驳回' }
  return map[profile.value?.verifyStatus] || '未提交'
})

const recentOrders = computed(() => orders.value.slice(0, 4))

onMounted(async () => {
  if (auth.role === 'ADMIN') {
    router.replace('/admin/dashboard')
    return
  }
  const tasks = [orderApi.mine({ page: 1, size: 5 })]
  if (auth.role === 'OWNER') {
    tasks.push(petApi.list(), demandApi.mine())
  } else {
    tasks.push(applicationApi.mine(), sitterApi.me())
    tasks.push(demandApi.hall({ page: 1, size: 1 }))
  }
  const results = await Promise.allSettled(tasks)
  if (results[0].status === 'fulfilled') {
    orders.value = results[0].value.list
    totalOrders.value = results[0].value.total
  }
  if (auth.role === 'OWNER') {
    if (results[1]?.status === 'fulfilled') pets.value = results[1].value
    if (results[2]?.status === 'fulfilled') demands.value = results[2].value
    try {
      wallet.value = (await walletApi.get()).balance
    } catch (e) {
      wallet.value = 0
    }
  } else {
    if (results[1]?.status === 'fulfilled') applications.value = results[1].value
    if (results[2]?.status === 'fulfilled') profile.value = results[2].value
    if (results[3]?.status === 'fulfilled') hallCount.value = results[3].value.total
  }
})
</script>

<style scoped>
.hero {
  position: relative;
  display: flex;
  justify-content: space-between;
  gap: 30px;
  padding: 34px 38px;
  border-radius: 26px;
  background: linear-gradient(130deg, #1f4438, #2e6b5a 70%, #397a66);
  color: #eef5ef;
  overflow: hidden;
  box-shadow: 0 18px 40px rgba(31, 68, 56, 0.22);
}

.hero::after {
  content: '🐾';
  position: absolute;
  right: 210px;
  bottom: -40px;
  font-size: 180px;
  opacity: 0.06;
  transform: rotate(-12deg);
}

.hello {
  font-size: 13px;
  color: #bcd2c4;
  letter-spacing: 1px;
  margin-bottom: 10px;
}

.hero h1 {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.6px;
}

.hero p {
  margin-top: 12px;
  max-width: 540px;
  font-size: 14px;
  line-height: 1.8;
  color: #c8d9cd;
}

.hero-actions {
  margin-top: 22px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-actions :deep(.el-button) {
  border-radius: 12px;
}

.hero-actions :deep(.el-button:not(.el-button--primary)) {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.2);
  color: #eef5ef;
}

.hero-actions :deep(.el-button:not(.el-button--primary):hover) {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
}

.hero-art {
  position: relative;
  width: 270px;
  flex: none;
}

.art-card {
  background: #fffaf1;
  color: #2b3a33;
  border-radius: 18px;
  padding: 18px;
  width: 190px;
  box-shadow: 0 16px 30px rgba(0, 0, 0, 0.18);
  transform: rotate(-2deg);
}

.art-emoji {
  font-size: 30px;
}

.art-line {
  font-weight: 700;
  margin-top: 4px;
}

.art-sub {
  font-size: 11px;
  color: #7b8b84;
  margin-top: 3px;
}

.art-tick {
  margin-top: 10px;
  font-size: 11px;
  color: #2e6b5a;
  font-weight: 700;
}

.small-card {
  position: absolute;
  right: 0;
  bottom: -12px;
  width: 150px;
  transform: rotate(3deg);
  background: #f4ece0;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin: 20px 0;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-size: 22px;
}

.stat-value {
  font-size: 22px;
  font-weight: 750;
  letter-spacing: -0.4px;
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
  margin-top: 3px;
}

.journey {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.journey-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.journey-dot {
  width: 26px;
  height: 26px;
  flex: none;
  border-radius: 9px;
  background: var(--brand-soft);
  color: var(--brand);
  font-weight: 750;
  font-size: 12px;
  display: grid;
  place-items: center;
}

.journey-title {
  font-weight: 650;
  font-size: 14px;
}

.journey-desc {
  color: var(--muted);
  font-size: 12px;
  margin-top: 2px;
}

.recent {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
}

.recent-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.18s;
}

.recent-item:hover {
  background: #f7f9f5;
}

.recent-main {
  flex: 1;
  min-width: 0;
}

.recent-title {
  font-weight: 600;
  font-size: 13px;
}

.recent-sub {
  color: var(--muted);
  font-size: 12px;
  margin-top: 3px;
}

.empty {
  padding: 20px 0;
}

@media (max-width: 1100px) {
  .stat-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .hero-art {
    display: none;
  }
}
</style>
