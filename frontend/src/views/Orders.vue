<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">{{ auth.role === 'SITTER' ? '我接的托管' : '托管订单' }}</div>
        <div class="page-sub">托管付款后进入服务，每日打卡、异常处置与交接结算都在订单里完成</div>
      </div>
      <el-button v-if="auth.role === 'OWNER'" type="primary" @click="$router.push('/demands/mine')">
        查看我的发布
      </el-button>
    </div>

    <div class="card tabs-card">
      <el-radio-group v-model="status" @change="search">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="PENDING_PAY">待付款</el-radio-button>
        <el-radio-button label="PAID">已托管</el-radio-button>
        <el-radio-button label="BOARDING">服务中</el-radio-button>
        <el-radio-button label="ABNORMAL">异常</el-radio-button>
        <el-radio-button label="HANDOVER">待交接</el-radio-button>
        <el-radio-button label="COMPLETED">已完成</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="orders">
      <article v-for="order in list" :key="order.id" class="card order-card" @click="$router.push(`/orders/${order.id}`)">
        <PetAvatar :species="order.petSpecies" :avatar="order.petAvatar" size="lg" />
        <div class="order-main">
          <div class="order-title">
            {{ order.petName }}
            <span class="mode">{{ MODE[order.mode] }}</span>
            <StatusPill :status="order.status" />
          </div>
          <div class="order-meta">
            <span class="mono">{{ order.orderNo }}</span>
            <span>{{ fmtDate(order.startDate) }} 至 {{ fmtDate(order.endDate) }} · {{ order.days }} 天</span>
          </div>
          <div class="order-people">
            <span>主人 {{ order.ownerName }}</span>
            <span class="dot">·</span>
            <span>寄养人 {{ order.sitterName }}</span>
            <span v-if="order.logCount" class="logs">已打卡 {{ order.logCount }} 次</span>
          </div>
        </div>
        <div class="order-side">
          <div class="price">{{ money(order.amount) }}<small>托管额</small></div>
          <el-button size="small" round type="primary" plain @click.stop="$router.push(`/orders/${order.id}`)">
            {{ actionText(order) }}
          </el-button>
        </div>
      </article>

      <el-empty v-if="!loading && list.length === 0" description="这个状态下还没有订单" />
      <div v-if="total > size" class="pager">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { orderApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { MODE } from '../utils/constants'
import { fmtDate, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'

const auth = useAuthStore()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const status = ref('')
const loading = ref(false)

const actionText = (order) => {
  const owner = auth.role === 'OWNER'
  switch (order.status) {
    case 'PENDING_PAY':
      return owner ? '去支付' : '等待付款'
    case 'PAID':
      return owner ? '开始服务' : '等待开始'
    case 'BOARDING':
      return owner ? '查看打卡' : '去打卡'
    case 'ABNORMAL':
      return '处理异常'
    case 'HANDOVER':
      return owner ? '确认结算' : '待交接'
    case 'COMPLETED':
    case 'EARLY_ENDED':
      return order.reviewed ? '查看详情' : '去评价'
    default:
      return '查看详情'
  }
}

const load = async () => {
  loading.value = true
  try {
    const data = await orderApi.mine({ status: status.value || undefined, page: page.value, size })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.tabs-card {
  padding: 12px 16px;
  margin-bottom: 18px;
  overflow-x: auto;
}

.orders {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 180px;
}

.order-card {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 20px 22px;
  cursor: pointer;
  transition: all 0.18s;
}

.order-card:hover {
  border-color: #cfded6;
  box-shadow: var(--shadow);
  transform: translateY(-2px);
}

.order-main {
  flex: 1;
  min-width: 0;
}

.order-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 17px;
  font-weight: 750;
  flex-wrap: wrap;
}

.mode {
  font-size: 11px;
  font-weight: 500;
  color: #a9602f;
  background: var(--accent-soft);
  border-radius: 999px;
  padding: 3px 9px;
}

.order-meta {
  display: flex;
  gap: 16px;
  color: var(--muted);
  font-size: 12.5px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.order-people {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-2);
  margin-top: 7px;
}

.dot {
  color: #c3ccc4;
}

.logs {
  margin-left: 4px;
  color: var(--brand);
  background: var(--brand-soft);
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 11px;
}

.order-side {
  text-align: right;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
}

.price small {
  display: block;
  font-size: 11px;
  color: var(--muted);
  font-weight: 500;
  margin-top: 2px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 12px;
}
</style>
