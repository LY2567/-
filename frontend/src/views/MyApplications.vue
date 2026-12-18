<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">我的申请</div>
        <div class="page-sub">主人选定后会自动生成托管订单，记得及时关注消息</div>
      </div>
      <el-button type="primary" @click="$router.push('/demands')">去找新需求</el-button>
    </div>

    <div v-loading="loading" class="apps">
      <article v-for="app in applications" :key="app.id" class="card app-card">
        <div class="app-top">
          <PetAvatar :species="app.petSpecies" :avatar="app.petAvatar" size="lg" />
          <div class="app-main">
            <div class="app-title">
              {{ app.petName || '宠物' }}
              <span class="mode">{{ MODE[app.mode] }}</span>
              <StatusPill :status="app.status" type="application" />
            </div>
            <div class="app-meta">
              <span>{{ fmtDate(app.startDate) }} 至 {{ fmtDate(app.endDate) }}</span>
              <span v-if="app.unitPrice">· {{ money(app.unitPrice) }}/天</span>
              <span v-if="app.demandNo" class="mono">· {{ app.demandNo }}</span>
            </div>
          </div>
          <div class="app-right">
            <el-button link type="primary" @click="$router.push(`/demands/${app.demandId}`)">查看需求 →</el-button>
          </div>
        </div>

        <div class="app-body">
          <div class="label">我的留言</div>
          <p>{{ app.message || '未填写留言' }}</p>
        </div>

        <div class="app-foot">
          <span class="muted small">申请于 {{ fmtDateTime(app.createdAt) }}</span>
          <div class="foot-right">
            <StatusPill :status="app.demandStatus" type="demand" />
            <el-alert
              v-if="app.status === 'SELECTED'"
              type="success"
              :closable="false"
              title="已选定，等待主人托管付款"
              class="inline-alert"
            />
          </div>
        </div>
      </article>

      <el-empty v-if="!loading && applications.length === 0" description="还没有申请过需求，去大厅看看">
        <el-button type="primary" @click="$router.push('/demands')">去需求大厅</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { applicationApi } from '../api'
import { MODE } from '../utils/constants'
import { fmtDate, fmtDateTime, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'

const applications = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    applications.value = await applicationApi.mine()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.apps {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.app-card {
  padding: 20px 22px;
}

.app-top {
  display: flex;
  align-items: center;
  gap: 16px;
}

.app-main {
  flex: 1;
  min-width: 0;
}

.app-title {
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

.app-meta {
  display: flex;
  gap: 8px;
  color: var(--muted);
  font-size: 12.5px;
  margin-top: 6px;
  flex-wrap: wrap;
}

.app-body {
  margin-top: 14px;
  background: #f8faf6;
  border-radius: 12px;
  padding: 12px 14px;
}

.label {
  font-size: 11px;
  color: var(--muted);
  margin-bottom: 5px;
}

.app-body p {
  font-size: 13px;
  line-height: 1.8;
  color: var(--ink-2);
}

.app-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.foot-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.inline-alert {
  padding: 4px 10px;
}
</style>
