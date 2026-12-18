<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">我的发布</div>
        <div class="page-sub">跟踪每条需求的申请进度，选定寄养人后自动生成托管订单</div>
      </div>
      <el-button type="primary" @click="$router.push('/demands/publish')">发布新需求</el-button>
    </div>

    <div class="card pad">
      <el-table v-loading="loading" :data="demands" style="width: 100%" empty-text="还没有发布过需求">
        <el-table-column label="宠物 / 需求单号" min-width="190">
          <template #default="{ row }">
            <div class="pet-cell">
              <PetAvatar :species="row.petSpecies" :avatar="row.petAvatar" size="sm" />
              <div>
                <div class="cell-title">{{ row.petName }}</div>
                <div class="mono muted">{{ row.demandNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="模式" width="110">
          <template #default="{ row }">
            <span class="pill no-dot">{{ MODE[row.mode] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="服务日期" min-width="190">
          <template #default="{ row }">
            <div>{{ fmtDate(row.startDate) }} 至 {{ fmtDate(row.endDate) }}</div>
            <div class="muted small">{{ row.days }} 天</div>
          </template>
        </el-table-column>
        <el-table-column label="单价 / 合计" width="130">
          <template #default="{ row }">
            <div>{{ money(row.unitPrice) }}/天</div>
            <div class="muted small">共 {{ money(row.totalAmount) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="申请" width="90" align="center">
          <template #default="{ row }">
            <span class="apply-count">{{ row.applicationCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <StatusPill :status="row.status" type="demand" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/demands/${row.id}`)">详情</el-button>
            <el-button
              v-if="row.status === 'PUBLISHED'"
              link
              type="danger"
              @click="cancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { demandApi } from '../api'
import { MODE } from '../utils/constants'
import { fmtDate, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'

const demands = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    demands.value = await demandApi.mine()
  } finally {
    loading.value = false
  }
}

const cancel = async (row) => {
  await ElMessageBox.confirm(`确定取消「${row.petName}」的这条需求吗？`, '取消需求', {
    type: 'warning',
    confirmButtonText: '确定取消',
    cancelButtonText: '保留'
  })
  await demandApi.cancel(row.id)
  ElMessage.success('需求已取消')
  load()
}

onMounted(load)
</script>

<style scoped>
.pet-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cell-title {
  font-weight: 650;
}

.apply-count {
  display: inline-grid;
  place-items: center;
  min-width: 26px;
  height: 26px;
  border-radius: 9px;
  background: var(--brand-soft);
  color: var(--brand);
  font-weight: 700;
  font-size: 12px;
}
</style>
