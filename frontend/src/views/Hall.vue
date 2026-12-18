<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">需求大厅</div>
        <div class="page-sub">看看同学们假期都把毛孩子托付给谁 · 支持模式、宠物类型、日期与价格筛选</div>
      </div>
      <el-button v-if="auth.role === 'OWNER'" type="primary" @click="$router.push('/demands/publish')">
        <el-icon><Plus /></el-icon> 发布需求
      </el-button>
    </div>

    <el-alert
      v-if="auth.role === 'SITTER' && auth.user?.sitterVerifyStatus !== 'APPROVED'"
      class="verify-tip"
      type="warning"
      :closable="false"
      show-icon
    >
      <template #title>
        你还没有通过寄养人认证，认证通过后才能提交申请。
        <router-link to="/sitter/apply" class="link">去认证 →</router-link>
      </template>
    </el-alert>

    <div class="card filter-bar">
      <el-select v-model="filters.mode" placeholder="服务模式" clearable class="w150">
        <el-option label="寄养在家" value="BOARDING" />
        <el-option label="上门代喂" value="DROP_IN" />
      </el-select>
      <el-select v-model="filters.species" placeholder="宠物类型" clearable class="w130">
        <el-option label="猫咪" value="CAT" />
        <el-option label="狗狗" value="DOG" />
        <el-option label="其他" value="OTHER" />
      </el-select>
      <el-date-picker
        v-model="filters.dates"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        class="w260"
      />
      <div class="price-range">
        <el-input-number v-model="filters.minPrice" :min="0" :controls="false" placeholder="最低价" class="w90" />
        <span class="muted">—</span>
        <el-input-number v-model="filters.maxPrice" :min="0" :controls="false" placeholder="最高价" class="w90" />
        <span class="muted small">元 / 天</span>
      </div>
      <div class="filter-actions">
        <el-button type="primary" @click="search">筛选</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>

    <div v-loading="loading" class="hall-body">
      <div v-if="list.length" class="grid grid-cards">
        <article v-for="item in list" :key="item.id" class="card card-hover demand-card">
          <div class="card-top">
            <PetAvatar :species="item.petSpecies" :avatar="item.petAvatar" size="lg" />
            <div class="pet-info">
              <div class="pet-name">
                {{ item.petName }}
                <span class="pet-breed">{{ item.petBreed || SPECIES[item.petSpecies] }}</span>
              </div>
              <div class="pet-tags">
                <span v-if="item.petAge !== null">{{ item.petAge }} 岁</span>
                <span>{{ SPECIES[item.petSpecies] }}</span>
                <span class="pill no-dot mode-pill">{{ MODE[item.mode] }}</span>
              </div>
            </div>
          </div>

          <div class="meta">
            <div class="meta-row">
              <span class="meta-label">服务日期</span>
              <span>{{ fmtDate(item.startDate) }} — {{ fmtDate(item.endDate) }}</span>
              <span class="days">{{ item.days }} 天</span>
            </div>
            <div class="meta-row">
              <span class="meta-label">主人</span>
              <span>{{ item.ownerName }}</span>
              <span class="muted small apply-note">{{ item.applicationCount }} 人申请</span>
            </div>
          </div>

          <div class="req">{{ item.requirements || '主人没有填写额外要求，可在沟通中确认细节。' }}</div>

          <div class="card-foot">
            <div class="price">
              {{ money(item.unitPrice) }}<small>/天</small>
              <span class="total">合计 {{ money(item.totalAmount) }}</span>
            </div>
            <div class="foot-actions">
              <span v-if="item.applied" class="pill st-info">已申请</span>
              <el-button type="primary" plain round @click="$router.push(`/demands/${item.id}`)">
                查看详情
              </el-button>
            </div>
          </div>
        </article>
      </div>

      <el-empty v-else-if="!loading" description="暂时没有符合条件的需求，换个筛选条件试试" />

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
import { onMounted, reactive, ref } from 'vue'
import { demandApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { MODE, SPECIES } from '../utils/constants'
import { fmtDate, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'

const auth = useAuthStore()
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 9
const loading = ref(false)

const filters = reactive({
  mode: '',
  species: '',
  dates: [],
  minPrice: undefined,
  maxPrice: undefined
})

const load = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size,
      mode: filters.mode || undefined,
      species: filters.species || undefined,
      minPrice: filters.minPrice ?? undefined,
      maxPrice: filters.maxPrice ?? undefined,
      dateFrom: filters.dates?.[0] || undefined,
      dateTo: filters.dates?.[1] || undefined
    }
    const data = await demandApi.hall(params)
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

const reset = () => {
  filters.mode = ''
  filters.species = ''
  filters.dates = []
  filters.minPrice = undefined
  filters.maxPrice = undefined
  search()
}

onMounted(load)
</script>

<style scoped>
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.w150 {
  width: 150px;
}

.w130 {
  width: 130px;
}

.w260 {
  width: 260px !important;
}

.w90 {
  width: 90px;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.hall-body {
  min-height: 200px;
}

.demand-card {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.card-top {
  display: flex;
  gap: 14px;
  align-items: center;
}

.pet-info {
  min-width: 0;
}

.pet-name {
  font-size: 18px;
  font-weight: 750;
  letter-spacing: -0.3px;
}

.pet-breed {
  font-size: 12px;
  font-weight: 500;
  color: var(--muted);
  margin-left: 6px;
}

.pet-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
  font-size: 12px;
  color: var(--muted);
}

.mode-pill {
  height: 22px;
  padding: 0 9px;
  background: var(--accent-soft);
  color: #a9602f;
}

.meta {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding: 12px;
  background: #f8faf6;
  border-radius: 12px;
  font-size: 12.5px;
  color: var(--ink-2);
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta-label {
  color: var(--muted);
  width: 54px;
  flex: none;
}

.days {
  margin-left: auto;
  color: var(--brand);
  font-weight: 650;
}

.apply-note {
  margin-left: auto;
}

.req {
  font-size: 12.5px;
  color: var(--muted);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 42px;
}

.card-foot {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  padding-top: 12px;
  border-top: 1px dashed var(--line);
}

.total {
  display: block;
  font-size: 11px;
  color: var(--muted);
  font-weight: 500;
  margin-top: 2px;
}

.foot-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 26px;
}

.verify-tip {
  margin-bottom: 16px;
}
</style>
