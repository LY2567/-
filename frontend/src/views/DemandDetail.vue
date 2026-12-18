<template>
  <div v-loading="loading" class="page">
    <div class="page-head">
      <div>
        <el-button link @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </el-button>
        <div class="page-title" style="margin-top: 6px">需求详情</div>
        <div class="page-sub">需求单号 {{ detail?.demand?.demandNo || '—' }}</div>
      </div>
      <StatusPill v-if="detail" :status="detail.demand.status" type="demand" />
    </div>

    <template v-if="detail">
      <div class="card hero-card">
        <div class="hero-left">
          <PetAvatar :species="detail.pet?.species" :avatar="detail.pet?.avatar" size="lg" />
          <div>
            <div class="pet-name">{{ detail.pet?.name }}</div>
            <div class="pet-meta">
              {{ detail.pet?.breed || SPECIES[detail.pet?.species] }}
              <span class="dot">·</span> {{ ageText(detail.pet?.birthday) }}
              <span class="dot">·</span> {{ detail.pet?.weight ? detail.pet.weight + ' kg' : '体重未填' }}
            </div>
            <div class="badges">
              <span class="pill no-dot mode-pill">{{ MODE[detail.demand.mode] }}</span>
              <span v-if="detail.pet?.vaccinated" class="badge on">已接种疫苗</span>
              <span v-if="detail.pet?.sterilized" class="badge on">已绝育</span>
            </div>
          </div>
        </div>
        <div class="hero-right">
          <div class="price-block">
            <div class="price">{{ money(detail.demand.unitPrice) }}<small>/天</small></div>
            <div class="muted small">共 {{ detail.demand.days }} 天 · 合计 {{ money(detail.demand.totalAmount) }}</div>
          </div>
        </div>
      </div>

      <div class="grid-2" style="margin-top: 20px">
        <div class="left-col">
          <div class="card pad">
            <div class="section-title">服务信息</div>
            <div class="facts">
              <div class="fact">
                <span>服务日期</span>
                <b>{{ fmtDate(detail.demand.startDate) }} 至 {{ fmtDate(detail.demand.endDate) }}</b>
              </div>
              <div class="fact">
                <span>服务天数</span>
                <b>{{ detail.demand.days }} 天</b>
              </div>
              <div class="fact">
                <span>申请截止</span>
                <b>{{ fmtDateTime(detail.demand.expireAt) }}</b>
              </div>
              <div class="fact">
                <span>申请人数</span>
                <b>{{ detail.demand.applicationCount }} 人</b>
              </div>
            </div>
            <div class="req-block">
              <div class="req-title">主人的特殊要求</div>
              <p>{{ detail.demand.requirements || '暂无额外要求，可在选定后与主人沟通。' }}</p>
            </div>
          </div>

          <div class="card pad" style="margin-top: 18px">
            <div class="section-title">宠物健康档案</div>
            <div class="health-grid">
              <div class="health-item">
                <span>过敏 / 忌口</span>
                <b>{{ detail.pet?.allergy || '无' }}</b>
              </div>
              <div class="health-item">
                <span>用药说明</span>
                <b>{{ detail.pet?.medicine || '无' }}</b>
              </div>
              <div class="health-item">
                <span>性格标签</span>
                <div class="tags">
                  <span v-for="tag in tags" :key="tag" class="tag">{{ tag }}</span>
                  <span v-if="!tags.length" class="muted">未填写</span>
                </div>
              </div>
              <div class="health-item">
                <span>生活照</span>
                <div v-if="photos.length" class="photos">
                  <el-image
                    v-for="(url, index) in photos"
                    :key="url"
                    :src="url"
                    :preview-src-list="photos"
                    :initial-index="index"
                    fit="cover"
                    class="photo"
                    preview-teleported
                  />
                </div>
                <span v-else class="muted">主人还没有上传照片</span>
              </div>
            </div>
          </div>

          <div v-if="isOwner" class="card pad" style="margin-top: 18px">
            <div class="section-title">
              收到的申请
              <span class="count">{{ detail.applications.length }}</span>
            </div>
            <div v-if="detail.applications.length === 0" class="empty-block">
              <el-empty description="还没有寄养人申请，再等等看" :image-size="70" />
            </div>
            <div v-else class="applicants">
              <div v-for="app in detail.applications" :key="app.id" class="applicant">
                <div class="applicant-head">
                  <div class="applicant-avatar">{{ (app.sitterName || '?').slice(0, 1) }}</div>
                  <div class="applicant-main">
                    <div class="applicant-name">
                      {{ app.sitterName }}
                      <span class="credit">信用分 {{ app.creditScore }}</span>
                    </div>
                    <div class="applicant-meta">
                      接单 {{ app.totalOrders }} 次
                      <span v-if="app.avgScore">· 评分 {{ app.avgScore }}</span>
                      <span v-if="app.experienceYears !== null">· {{ app.experienceYears }} 年经验</span>
                    </div>
                  </div>
                  <StatusPill :status="app.status" type="application" />
                </div>
                <div class="applicant-tags">
                  <span class="tag-soft">{{ LIVING_TYPE[app.livingType] || '居住情况未填' }}</span>
                  <span v-for="type in splitTypes(app.acceptPetTypes)" :key="type" class="tag-soft">
                    可接 {{ SPECIES[type] || type }}
                  </span>
                </div>
                <p class="applicant-msg">{{ app.message || '这位寄养人没有留言。' }}</p>
                <div class="applicant-foot">
                  <span class="muted small">申请于 {{ fmtDateTime(app.createdAt) }}</span>
                  <el-button
                    v-if="app.status === 'PENDING' && detail.demand.status === 'PUBLISHED'"
                    type="primary"
                    size="small"
                    round
                    :loading="selecting === app.id"
                    @click="select(app)"
                  >
                    选定 TA
                  </el-button>
                  <span v-else-if="app.status === 'SELECTED'" class="link">已选定</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <aside class="right-col">
          <div class="card pad owner-card">
            <div class="section-title">发起人</div>
            <div class="owner-row">
              <div class="owner-avatar">{{ (detail.owner?.nickname || detail.owner?.username || '?').slice(0, 1) }}</div>
              <div>
                <div class="owner-name">{{ detail.owner?.nickname || detail.owner?.username }}</div>
                <div class="muted small">@{{ detail.owner?.username }}</div>
              </div>
            </div>
            <div v-if="isOwner && detail.demand.contactPhone" class="contact">
              紧急联系电话：{{ detail.demand.contactPhone }}
            </div>
            <div v-else class="contact muted">选定寄养人后平台会同步双方联系方式</div>
          </div>

          <div v-if="!isOwner && auth.role === 'SITTER'" class="card pad apply-card">
            <div class="section-title">申请接单</div>

            <template v-if="detail.myApplication">
              <el-alert
                :type="detail.myApplication.status === 'SELECTED' ? 'success' : detail.myApplication.status === 'REJECTED' ? 'info' : 'warning'"
                :closable="false"
                show-icon
                :title="applyTitle"
              />
              <div class="my-app-msg">{{ detail.myApplication.message }}</div>
              <el-button
                v-if="detail.myApplication.status === 'SELECTED'"
                type="primary"
                class="full-btn"
                @click="$router.push('/orders')"
              >
                查看我的订单
              </el-button>
            </template>

            <template v-else-if="detail.canApply">
              <p class="muted small apply-tip">
                申请后主人会看到你的信用分、接单数与认证信息，请认真填写留言。
              </p>
              <el-input
                v-model="message"
                type="textarea"
                :rows="4"
                maxlength="300"
                show-word-limit
                placeholder="介绍一下自己的居住情况、养宠经验和可以提供的照顾～"
              />
              <el-button type="primary" class="full-btn" :loading="applying" @click="apply">提交申请</el-button>
            </template>

            <el-alert
              v-else
              type="info"
              :closable="false"
              show-icon
              :title="blockedReason"
            />
          </div>

          <div v-if="isOwner" class="card pad manage-card">
            <div class="section-title">管理需求</div>
            <p class="muted small">被选定后需求会锁定，未选定的申请将自动标记为未选中，并生成托管订单。</p>
            <el-button
              v-if="detail.demand.status === 'PUBLISHED'"
              class="full-btn"
              plain
              type="danger"
              @click="cancelDemand"
            >
              取消该需求
            </el-button>
            <el-button class="full-btn" @click="$router.push('/orders')">去我的订单查看进度</el-button>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { applicationApi, demandApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { LIVING_TYPE, MODE, SPECIES, splitImages } from '../utils/constants'
import { ageText, fmtDate, fmtDateTime, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const applying = ref(false)
const selecting = ref(null)
const detail = ref(null)
const message = ref('')

const isOwner = computed(() => detail.value?.demand?.mine)
const photos = computed(() => splitImages(detail.value?.pet?.images))
const tags = computed(() => (detail.value?.pet?.personalityTags || '').split(/[,，]/).map((t) => t.trim()).filter(Boolean))

const applyTitle = computed(() => {
  const status = detail.value?.myApplication?.status
  if (status === 'SELECTED') return '恭喜，你已被主人选定为本次寄养人'
  if (status === 'REJECTED') return '很遗憾，本次未被选中，可以继续看看其他需求'
  return '申请已提交，等待主人查看'
})

const blockedReason = computed(() => {
  if (auth.user?.sitterVerifyStatus !== 'APPROVED') return '你的寄养人认证尚未通过，暂不能申请'
  if (detail.value?.demand?.status !== 'PUBLISHED') return '该需求已被选定或已关闭'
  return '当前不可申请'
})

const splitTypes = (value) => (value || '').split(',').filter(Boolean)

const load = async () => {
  loading.value = true
  try {
    detail.value = await demandApi.detail(route.params.id)
  } finally {
    loading.value = false
  }
}

const apply = async () => {
  if (!message.value.trim()) {
    ElMessage.warning('写一句留言，让主人更了解你')
    return
  }
  applying.value = true
  try {
    await demandApi.apply(route.params.id, { message: message.value.trim() })
    ElMessage.success('申请已提交')
    message.value = ''
    load()
  } finally {
    applying.value = false
  }
}

const select = async (app) => {
  await ElMessageBox.confirm(
    `确定选定「${app.sitterName}」吗？选定后其余申请将自动标记为未选中，并生成托管订单。`,
    '确认选定寄养人',
    { type: 'warning', confirmButtonText: '选定并生成订单', cancelButtonText: '再看看' }
  )
  selecting.value = app.id
  try {
    const order = await applicationApi.select(app.id)
    ElMessage.success('已选定，托管订单已生成')
    router.push(`/orders/${order.id}`)
  } finally {
    selecting.value = null
  }
}

const cancelDemand = async () => {
  await ElMessageBox.confirm('取消后寄养人将无法再申请，确定取消吗？', '取消需求', {
    type: 'warning',
    confirmButtonText: '确定取消',
    cancelButtonText: '保留'
  })
  await demandApi.cancel(route.params.id)
  ElMessage.success('需求已取消')
  load()
}

onMounted(load)
</script>

<style scoped>
.hero-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 26px;
  gap: 20px;
  background: linear-gradient(120deg, #ffffff, #f7faf5);
}

.hero-left {
  display: flex;
  align-items: center;
  gap: 18px;
}

.pet-name {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.5px;
}

.pet-meta {
  color: var(--muted);
  font-size: 13px;
  margin-top: 6px;
}

.dot {
  margin: 0 6px;
  color: #c3ccc4;
}

.badges {
  display: flex;
  gap: 8px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.mode-pill {
  background: var(--accent-soft);
  color: #a9602f;
  height: 24px;
  padding: 0 10px;
}

.badge {
  font-size: 11px;
  padding: 3px 9px;
  border-radius: 999px;
  background: #f1f3ee;
  color: var(--muted);
}

.badge.on {
  background: var(--brand-soft);
  color: var(--brand);
}

.price-block {
  text-align: right;
}

.facts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 18px;
}

.fact {
  background: #f8faf6;
  border-radius: 12px;
  padding: 12px 14px;
}

.fact span {
  display: block;
  font-size: 11.5px;
  color: var(--muted);
}

.fact b {
  display: block;
  margin-top: 5px;
  font-size: 13.5px;
}

.req-block {
  margin-top: 18px;
  border-top: 1px dashed var(--line);
  padding-top: 16px;
}

.req-title {
  font-size: 13px;
  font-weight: 650;
  margin-bottom: 8px;
}

.req-block p {
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.9;
  white-space: pre-wrap;
}

.health-grid {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 16px;
}

.health-item {
  display: flex;
  gap: 14px;
  font-size: 13px;
}

.health-item > span {
  width: 78px;
  flex: none;
  color: var(--muted);
}

.health-item b {
  font-weight: 550;
}

.tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.tag {
  font-size: 11px;
  padding: 3px 9px;
  border-radius: 6px;
  background: #f8f3e9;
  color: #a9751f;
}

.photos {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.photo {
  width: 64px;
  height: 64px;
  border-radius: 10px;
}

.count {
  margin-left: 6px;
  font-size: 12px;
  background: var(--brand-soft);
  color: var(--brand);
  border-radius: 999px;
  padding: 2px 8px;
}

.applicants {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 16px;
}

.applicant {
  border: 1px solid var(--line);
  border-radius: 16px;
  padding: 16px;
  background: #fcfdfb;
}

.applicant-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.applicant-avatar {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: linear-gradient(135deg, #e8d9c3, #d9bf9f);
  color: #4a3722;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.applicant-main {
  flex: 1;
  min-width: 0;
}

.applicant-name {
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.credit {
  font-size: 11px;
  font-weight: 600;
  color: var(--brand);
  background: var(--brand-soft);
  border-radius: 999px;
  padding: 2px 8px;
}

.applicant-meta {
  font-size: 11.5px;
  color: var(--muted);
  margin-top: 3px;
}

.applicant-tags {
  display: flex;
  gap: 6px;
  margin-top: 10px;
  flex-wrap: wrap;
}

.tag-soft {
  font-size: 11px;
  padding: 3px 9px;
  border-radius: 6px;
  background: #f1f4ee;
  color: #5f7266;
}

.applicant-msg {
  margin-top: 10px;
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.8;
}

.applicant-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.owner-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}

.owner-avatar {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, #cfe0d5, #a9c6b5);
  color: #1f4d3f;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.owner-name {
  font-weight: 700;
}

.contact {
  margin-top: 14px;
  font-size: 12px;
  background: #f8faf6;
  border-radius: 10px;
  padding: 10px 12px;
}

.apply-card,
.manage-card {
  margin-top: 18px;
}

.apply-tip {
  margin: 12px 0;
  line-height: 1.7;
}

.full-btn {
  width: 100%;
  margin-top: 14px;
}

.my-app-msg {
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.8;
  margin-top: 12px;
  background: #f8faf6;
  padding: 12px;
  border-radius: 12px;
}

.empty-block {
  padding: 14px 0;
}
</style>
