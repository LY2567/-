<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">经营看板</div>
        <div class="page-sub">订单、托管金额、打卡及时率与异常率一屏掌握</div>
      </div>
      <el-button :loading="loading" @click="load">刷新数据</el-button>
    </div>

    <div v-loading="loading" class="stat-grid">
      <div class="stat-card card">
        <div class="stat-icon" style="background: #e5f1ea">📦</div>
        <div>
          <div class="stat-value">{{ stats.orderCount }}</div>
          <div class="stat-label">累计订单</div>
        </div>
        <div class="stat-extra">服务中 {{ stats.boardingCount }}</div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #f6ead8">💰</div>
        <div>
          <div class="stat-value">{{ money(stats.boardingAmount) }}</div>
          <div class="stat-label">托管总额</div>
        </div>
        <div class="stat-extra">服务费 {{ money(stats.serviceFee) }}</div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #e8eef7">✅</div>
        <div>
          <div class="stat-value">{{ stats.logOnTimeRate }}%</div>
          <div class="stat-label">打卡及时率</div>
        </div>
        <div class="stat-extra">已完成 {{ stats.completedCount }}</div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #fae7e2">⚠️</div>
        <div>
          <div class="stat-value">{{ stats.abnormalRate }}%</div>
          <div class="stat-label">异常率</div>
        </div>
        <div class="stat-extra">待仲裁 {{ stats.pendingAbnormals }}</div>
      </div>
    </div>

    <div class="charts">
      <div class="card pad chart-card wide">
        <div class="section-title">近 7 天订单趋势</div>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="card pad chart-card">
        <div class="section-title">宠物类型占比</div>
        <div ref="speciesRef" class="chart"></div>
      </div>
      <div class="card pad chart-card">
        <div class="section-title">订单状态分布</div>
        <div ref="statusRef" class="chart"></div>
      </div>
    </div>

    <div class="card pad recent-card">
      <div class="section-title">最近订单</div>
      <el-table :data="orders.slice(0, 6)" style="width: 100%; margin-top: 14px">
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column label="宠物" width="110">
          <template #default="{ row }">{{ row.petName }}</template>
        </el-table-column>
        <el-table-column label="双方" min-width="180">
          <template #default="{ row }">{{ row.ownerName }} → {{ row.sitterName }}</template>
        </el-table-column>
        <el-table-column label="金额" width="110">
          <template #default="{ row }">{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><StatusPill :status="row.status" /></template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { adminApi } from '../../api'
import { money } from '../../utils/format'
import StatusPill from '../../components/StatusPill.vue'

const loading = ref(false)
const stats = ref({
  orderCount: 0,
  boardingCount: 0,
  completedCount: 0,
  boardingAmount: 0,
  serviceFee: 0,
  logOnTimeRate: 0,
  abnormalRate: 0,
  pendingAbnormals: 0,
  pendingSitters: 0,
  speciesDistribution: [],
  statusDistribution: [],
  trend: []
})
const orders = ref([])

const trendRef = ref()
const speciesRef = ref()
const statusRef = ref()
let charts = []

const palette = ['#2e6b5a', '#df8a56', '#8aa79b', '#c08a2d', '#5b8f80', '#b98d74', '#9aa7a0']

const renderCharts = () => {
  charts.forEach((c) => c.dispose())
  charts = []

  const trend = echarts.init(trendRef.value)
  trend.setOption({
    grid: { left: 44, right: 56, top: 34, bottom: 30 },
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单量', '托管金额'], right: 0, top: 0, textStyle: { color: '#6b7c76' } },
    xAxis: {
      type: 'category',
      data: stats.value.trend.map((t) => t.date),
      axisLine: { lineStyle: { color: '#dfe6dd' } },
      axisTick: { show: false },
      axisLabel: { color: '#7b8b84' }
    },
    yAxis: [
      {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: '#eef2ec' } },
        axisLabel: { color: '#7b8b84' }
      },
      {
        type: 'value',
        splitLine: { show: false },
        axisLabel: { color: '#7b8b84', formatter: (value) => (value >= 1000 ? `¥${value / 1000}k` : `¥${value}`) }
      }
    ],
    series: [
      {
        name: '订单量',
        type: 'line',
        smooth: true,
        symbolSize: 7,
        data: stats.value.trend.map((t) => t.count),
        lineStyle: { width: 3, color: '#2e6b5a' },
        itemStyle: { color: '#2e6b5a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(46,107,90,.25)' },
            { offset: 1, color: 'rgba(46,107,90,0)' }
          ])
        }
      },
      {
        name: '托管金额',
        type: 'bar',
        yAxisIndex: 1,
        barWidth: 16,
        data: stats.value.trend.map((t) => t.amount),
        itemStyle: { color: '#f0d3b4', borderRadius: [6, 6, 0, 0] }
      }
    ]
  })
  charts.push(trend)

  const species = echarts.init(speciesRef.value)
  species.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#6b7c76' } },
    color: palette,
    series: [
      {
        type: 'pie',
        radius: ['46%', '68%'],
        center: ['50%', '44%'],
        itemStyle: { borderColor: '#fff', borderWidth: 3 },
        label: { show: false },
        data: stats.value.speciesDistribution
      }
    ]
  })
  charts.push(species)

  const status = echarts.init(statusRef.value)
  status.setOption({
    grid: { left: 70, right: 20, top: 20, bottom: 20 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef2ec' } }, axisLabel: { color: '#7b8b84' } },
    yAxis: {
      type: 'category',
      data: stats.value.statusDistribution.map((s) => s.name),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#6b7c76' }
    },
    series: [
      {
        type: 'bar',
        data: stats.value.statusDistribution.map((s) => s.value),
        barWidth: 12,
        itemStyle: { color: '#2e6b5a', borderRadius: [0, 8, 8, 0] }
      }
    ]
  })
  charts.push(status)
}

const resize = () => charts.forEach((c) => c.resize())

const load = async () => {
  loading.value = true
  try {
    const [overview, orderList] = await Promise.all([adminApi.stats(), adminApi.orders()])
    stats.value = overview
    orders.value = orderList
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await load()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  charts.forEach((c) => c.dispose())
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  font-size: 22px;
}

.stat-value {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.5px;
}

.stat-label {
  font-size: 12px;
  color: var(--muted);
  margin-top: 3px;
}

.stat-extra {
  margin-left: auto;
  font-size: 11px;
  color: var(--muted);
  text-align: right;
}

.charts {
  display: grid;
  grid-template-columns: 1.4fr 1fr 1fr;
  gap: 18px;
  margin-top: 18px;
}

.chart-card {
  padding-bottom: 12px;
}

.chart {
  height: 260px;
  margin-top: 10px;
}

.chart-card.wide {
  grid-column: span 1;
}

.recent-card {
  margin-top: 18px;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts {
    grid-template-columns: 1fr;
  }
  .chart {
    height: 240px;
  }
}
</style>
