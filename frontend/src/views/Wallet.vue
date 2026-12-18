<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">我的钱包</div>
        <div class="page-sub">托管付款会冻结余额，服务完成结算后寄养人收入才真正到账</div>
      </div>
    </div>

    <div class="wallet-grid">
      <div class="balance-card">
        <div class="balance-label">可用余额</div>
        <div class="balance-value">{{ money(wallet.balance) }}</div>
        <div class="balance-actions">
          <el-button type="primary" @click="openMoney('recharge')">模拟充值</el-button>
          <el-button @click="openMoney('withdraw')">模拟提现</el-button>
        </div>
        <div class="balance-paw">🐾</div>
      </div>

      <div class="card pad frozen-card">
        <div class="frozen-icon">🔒</div>
        <div>
          <div class="frozen-value">{{ money(wallet.frozen) }}</div>
          <div class="muted small">托管冻结中（服务结束后结算）</div>
        </div>
      </div>

      <div class="card pad frozen-card">
        <div class="frozen-icon">🪙</div>
        <div>
          <div class="frozen-value">{{ money(totalIncome) }}</div>
          <div class="muted small">累计服务收入（本页流水）</div>
        </div>
      </div>
    </div>

    <div class="card pad" style="margin-top: 20px">
      <div class="section-title">资金流水</div>
      <el-table v-loading="loading" :data="txns" style="width: 100%; margin-top: 16px" empty-text="暂无流水">
        <el-table-column label="类型" width="140">
          <template #default="{ row }">
            <span class="txn-type" :class="typeClass(row.type)">{{ TXN_TYPE[row.type] || row.type }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="140">
          <template #default="{ row }">
            <span class="amount" :class="Number(row.amount) >= 0 ? 'in' : 'out'">
              {{ Number(row.amount) >= 0 ? '+' : '' }}{{ Number(row.amount).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="130">
          <template #default="{ row }">{{ money(row.balanceAfter) }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ fmtDateTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          :page-size="size"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadTxns"
        />
      </div>
    </div>

    <el-dialog v-model="moneyDialog" :title="mode === 'recharge' ? '模拟充值' : '模拟提现'" width="420px">
      <el-form label-width="70px">
        <el-form-item label="金额">
          <el-input-number v-model="amount" :min="0.01" :precision="2" :step="50" class="full" />
        </el-form-item>
      </el-form>
      <div class="quick">
        <span v-for="value in [50, 100, 200, 500]" :key="value" class="quick-chip" @click="amount = value">
          {{ value }} 元
        </span>
      </div>
      <template #footer>
        <el-button @click="moneyDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitMoney">确认{{ mode === 'recharge' ? '充值' : '提现' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { walletApi } from '../api'
import { TXN_TYPE } from '../utils/constants'
import { fmtDateTime, money } from '../utils/format'

const wallet = ref({ balance: 0, frozen: 0 })
const txns = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const loading = ref(false)
const saving = ref(false)
const moneyDialog = ref(false)
const mode = ref('recharge')
const amount = ref(100)

const totalIncome = computed(() =>
  txns.value.filter((t) => t.type === 'INCOME').reduce((sum, t) => sum + Number(t.amount), 0)
)

const typeClass = (type) => {
  if (['INCOME', 'RECHARGE', 'REFUND'].includes(type)) return 'in'
  return 'out'
}

const loadWallet = async () => {
  wallet.value = await walletApi.get()
}

const loadTxns = async () => {
  loading.value = true
  try {
    const data = await walletApi.txns({ page: page.value, size })
    txns.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const openMoney = (value) => {
  mode.value = value
  amount.value = 100
  moneyDialog.value = true
}

const submitMoney = async () => {
  if (!amount.value || amount.value <= 0) {
    ElMessage.warning('请输入正确金额')
    return
  }
  saving.value = true
  try {
    const data = mode.value === 'recharge'
      ? await walletApi.recharge({ amount: amount.value })
      : await walletApi.withdraw({ amount: amount.value })
    wallet.value = data
    ElMessage.success(mode.value === 'recharge' ? '充值成功' : '提现成功')
    moneyDialog.value = false
    page.value = 1
    loadTxns()
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadWallet(), loadTxns()])
})
</script>

<style scoped>
.wallet-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr;
  gap: 18px;
}

.balance-card {
  position: relative;
  border-radius: 22px;
  padding: 26px 28px;
  background: linear-gradient(130deg, #1f4438, #2e6b5a 70%, #3a7d69);
  color: #fff;
  overflow: hidden;
  box-shadow: 0 16px 36px rgba(31, 68, 56, 0.22);
}

.balance-label {
  font-size: 12px;
  color: #b7cec0;
  letter-spacing: 1px;
}

.balance-value {
  font-size: 40px;
  font-weight: 800;
  letter-spacing: -1px;
  margin-top: 8px;
}

.balance-actions {
  margin-top: 18px;
  display: flex;
  gap: 10px;
}

.balance-actions :deep(.el-button:not(.el-button--primary)) {
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.balance-paw {
  position: absolute;
  right: 24px;
  bottom: 10px;
  font-size: 90px;
  opacity: 0.1;
  transform: rotate(-12deg);
}

.frozen-card {
  display: flex;
  align-items: center;
  gap: 14px;
}

.frozen-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  background: #f6ead8;
  display: grid;
  place-items: center;
  font-size: 22px;
}

.frozen-value {
  font-size: 24px;
  font-weight: 750;
}

.txn-type {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 999px;
  font-weight: 600;
}

.txn-type.in {
  background: var(--brand-soft);
  color: var(--brand);
}

.txn-type.out {
  background: #fbf1de;
  color: #a9751f;
}

.amount {
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.amount.in {
  color: var(--brand);
}

.amount.out {
  color: var(--danger);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.quick {
  display: flex;
  gap: 8px;
  padding-left: 70px;
}

.quick-chip {
  font-size: 12px;
  padding: 5px 12px;
  border-radius: 999px;
  background: #f4f6ef;
  color: var(--ink-2);
  cursor: pointer;
  border: 1px solid var(--line);
}

.quick-chip:hover {
  border-color: var(--brand);
  color: var(--brand);
}

.full {
  width: 100%;
}

@media (max-width: 1000px) {
  .wallet-grid {
    grid-template-columns: 1fr;
  }
}
</style>
