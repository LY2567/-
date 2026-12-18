<template>
  <div v-loading="loading" class="page">
    <template v-if="detail">
      <div class="page-head">
        <div>
          <el-button link @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
          <div class="page-title" style="margin-top: 6px">
            订单 {{ detail.order.orderNo }}
            <StatusPill :status="detail.order.status" style="vertical-align: 6px" />
          </div>
          <div class="page-sub">
            {{ MODE[detail.order.mode] }} · {{ fmtDate(detail.order.startDate) }} 至 {{ fmtDate(detail.order.endDate) }}
            · {{ detail.order.days }} 天
          </div>
        </div>
        <div class="head-actions">
          <el-button v-if="detail.actions.canPay" type="primary" @click="pay">托管支付 {{ money(detail.order.amount) }}</el-button>
          <el-button v-if="detail.actions.canStart" type="primary" @click="start">开始服务</el-button>
          <el-button v-if="detail.actions.canLog" type="primary" @click="openLog">今日打卡</el-button>
          <el-button v-if="detail.actions.canAbnormal" type="warning" plain @click="openAbnormal">上报异常</el-button>
          <el-button v-if="detail.actions.canSend" type="primary" @click="openHandover('SEND')">送宠交接</el-button>
          <el-button v-if="detail.actions.canReceive" type="primary" @click="openHandover('RECEIVE')">接宠确认</el-button>
          <el-button v-if="detail.actions.canHandleAbnormal" type="danger" @click="openHandle">处置异常</el-button>
          <el-button v-if="detail.actions.canFinish" type="primary" @click="finish">确认完成并结算</el-button>
          <el-button v-if="detail.actions.canReview" type="primary" plain @click="openReview">评价本次服务</el-button>
        </div>
      </div>

      <div class="card steps-card">
        <el-steps :active="stepActive" finish-status="success" align-center>
          <el-step title="托管付款" :description="detail.order.payTime ? fmtShort(detail.order.payTime) : '待付款'" />
          <el-step title="服务中" :description="detail.order.startTime ? fmtShort(detail.order.startTime) : '待开始'" />
          <el-step title="交接确认" :description="detail.order.receiveTime ? fmtShort(detail.order.receiveTime) : '待交接'" />
          <el-step title="结算完成" :description="detail.order.finishTime ? fmtShort(detail.order.finishTime) : '待结算'" />
        </el-steps>
      </div>

      <el-alert
        v-if="detail.order.status === 'ABNORMAL'"
        type="error"
        :closable="false"
        show-icon
        class="abnormal-alert"
        title="订单因异常上报挂起：此时除异常处置外，打卡与交接操作都会被后端拒绝。"
      />
      <el-alert
        v-if="detail.order.status === 'PENDING_PAY'"
        type="warning"
        :closable="false"
        show-icon
        class="abnormal-alert"
        title="主人还未托管付款：付款后款项由平台冻结，服务完成后才结算给寄养人。"
      />

      <div class="grid-2" style="margin-top: 20px">
        <div class="left-col">
          <div class="card pad">
            <div class="section-title">订单时间轴</div>
            <el-timeline class="timeline">
              <el-timeline-item
                v-for="(item, index) in detail.timeline"
                :key="index"
                :timestamp="fmtDateTime(item.time)"
                :color="timelineColor(item.type)"
                placement="top"
              >
                <div class="tl-title">{{ item.title }}</div>
                <div v-if="item.description" class="tl-desc">{{ item.description }}</div>
              </el-timeline-item>
            </el-timeline>
          </div>

          <div class="card pad" style="margin-top: 18px">
            <div class="section-title">
              每日打卡
              <span class="count">{{ detail.logs.length }} 条</span>
            </div>
            <div v-if="detail.logs.length === 0" class="muted small empty-logs">
              还没有打卡记录。寄养人进入服务后，每天提交一条带照片的打卡。
            </div>
            <div v-else class="log-list">
              <div v-for="log in detail.logs" :key="log.id" class="log-item">
                <div class="log-date">
                  <b>{{ dayjs(log.logDate).format('DD') }}</b>
                  <span>{{ dayjs(log.logDate).format('MM 月') }}</span>
                </div>
                <div class="log-body">
                  <div class="log-head">
                    <div class="checks">
                      <span v-if="log.feed" class="check on">🍚 喂食</span>
                      <span v-if="log.water" class="check on">💧 换水</span>
                      <span v-if="log.walk" class="check on">🦮 遛狗</span>
                      <span v-if="log.medicine" class="check on">💊 用药</span>
                      <span v-if="log.makeup" class="check makeup">补卡</span>
                    </div>
                    <span class="muted small">{{ fmtShort(log.createdAt) }}</span>
                  </div>
                  <div class="log-meta">
                    <span v-if="log.mood">精神状态：{{ MOOD[log.mood] }}</span>
                    <span v-if="log.weight">体重 {{ log.weight }} kg</span>
                    <span v-if="log.medicineNote">用药：{{ log.medicineNote }}</span>
                  </div>
                  <p v-if="log.content" class="log-content">{{ log.content }}</p>
                  <div v-if="splitImages(log.images).length" class="log-photos">
                    <el-image
                      v-for="(url, i) in splitImages(log.images)"
                      :key="url"
                      :src="url"
                      :preview-src-list="splitImages(log.images)"
                      :initial-index="i"
                      fit="cover"
                      class="log-photo"
                      preview-teleported
                    />
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="detail.abnormals.length" class="card pad" style="margin-top: 18px">
            <div class="section-title">异常记录</div>
            <div class="abnormal-list">
              <div v-for="item in detail.abnormals" :key="item.id" class="abnormal-item">
                <div class="abnormal-head">
                  <span class="abnormal-type">{{ ABNORMAL_TYPE[item.type] }}</span>
                  <span class="pill" :class="item.status === 'HANDLED' ? 'st-done' : 'st-bad'">
                    {{ item.status === 'HANDLED' ? '已处置' : item.status === 'ESCALATED' ? '已升级仲裁' : '待处置' }}
                  </span>
                  <span class="muted small">{{ fmtDateTime(item.createdAt) }}</span>
                </div>
                <p>{{ item.description }}</p>
                <div v-if="item.handleAction" class="handle-result">
                  处置结果：{{ item.handleAction === 'CONTINUE' ? '继续服务' : '提前结束' }}
                  <span v-if="item.handleRemark">· {{ item.handleRemark }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="detail.reviews.length" class="card pad" style="margin-top: 18px">
            <div class="section-title">双方评价</div>
            <div class="review-list">
              <div v-for="review in detail.reviews" :key="review.id" class="review-item">
                <div class="review-head">
                  <b>{{ review.fromUserName }}</b>
                  <el-rate :model-value="review.score" disabled size="small" />
                  <span class="muted small">{{ fmtDateTime(review.createdAt) }}</span>
                </div>
                <p>{{ review.content }}</p>
                <div class="review-tags">
                  <span v-for="tag in splitTags(review.tags)" :key="tag" class="tag">{{ tag }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <aside class="right-col">
          <div class="card pad">
            <div class="section-title">宠物</div>
            <div class="pet-row">
              <PetAvatar :species="detail.pet?.species" :avatar="detail.pet?.avatar" size="lg" />
              <div>
                <div class="pet-name">{{ detail.pet?.name }}</div>
                <div class="muted small">{{ detail.pet?.breed || SPECIES[detail.pet?.species] }}</div>
              </div>
            </div>
            <div class="mini-facts">
              <div><span>过敏</span><b>{{ detail.pet?.allergy || '无' }}</b></div>
              <div><span>用药</span><b>{{ detail.pet?.medicine || '无' }}</b></div>
              <div><span>疫苗</span><b>{{ detail.pet?.vaccinated ? '已接种' : '未接种' }}</b></div>
            </div>
          </div>

          <div class="card pad" style="margin-top: 18px">
            <div class="section-title">费用明细</div>
            <div class="fee-row">
              <span>{{ money(detail.order.unitPrice) }} × {{ detail.order.actualDays || detail.order.days }} 天</span>
              <b>{{ money((detail.order.actualDays || detail.order.days) * detail.order.unitPrice) }}</b>
            </div>
            <div class="fee-row" v-if="Number(detail.order.extraFee) > 0">
              <span>加项费用</span>
              <b>{{ money(detail.order.extraFee) }}</b>
            </div>
            <div class="fee-row" v-if="Number(detail.order.serviceFee) > 0">
              <span>平台服务费（8%）</span>
              <b>-{{ money(detail.order.serviceFee) }}</b>
            </div>
            <div class="fee-divider"></div>
            <div class="fee-row total">
              <span>托管总额</span>
              <span class="price">{{ money(detail.order.amount) }}</span>
            </div>
            <div class="fee-note">
              托管款在付款时冻结，结算时按实际服务天数多退少补。
            </div>
          </div>

          <div class="card pad" style="margin-top: 18px">
            <div class="section-title">双方信息</div>
            <div class="party">
              <div class="party-avatar">{{ (detail.owner?.nickname || detail.owner?.username || '?').slice(0, 1) }}</div>
              <div class="party-main">
                <div class="party-name">{{ detail.owner?.nickname || detail.owner?.username }}</div>
                <div class="muted small">宠物主人</div>
              </div>
            </div>
            <div class="party">
              <div class="party-avatar sitter">{{ (detail.sitter?.nickname || detail.sitter?.username || '?').slice(0, 1) }}</div>
              <div class="party-main">
                <div class="party-name">{{ detail.sitter?.nickname || detail.sitter?.username }}</div>
                <div class="muted small">
                  寄养人
                  <span v-if="detail.sitterInfo">· 信用分 {{ detail.sitterInfo.creditScore }} · 接单 {{ detail.sitterInfo.totalOrders }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="card pad" style="margin-top: 18px">
            <div class="section-title">交接凭证</div>
            <div class="handover-block">
              <div class="handover-title">寄养人送宠</div>
              <div class="muted small">{{ detail.order.sendTime ? fmtDateTime(detail.order.sendTime) : '尚未确认' }}</div>
              <div v-if="splitImages(detail.order.sendImages).length" class="handover-photos">
                <el-image
                  v-for="(url, i) in splitImages(detail.order.sendImages)"
                  :key="url"
                  :src="url"
                  :preview-src-list="splitImages(detail.order.sendImages)"
                  :initial-index="i"
                  fit="cover"
                  class="handover-photo"
                  preview-teleported
                />
              </div>
            </div>
            <div class="handover-block">
              <div class="handover-title">主人接宠</div>
              <div class="muted small">{{ detail.order.receiveTime ? fmtDateTime(detail.order.receiveTime) : '尚未确认' }}</div>
              <div v-if="splitImages(detail.order.receiveImages).length" class="handover-photos">
                <el-image
                  v-for="(url, i) in splitImages(detail.order.receiveImages)"
                  :key="url"
                  :src="url"
                  :preview-src-list="splitImages(detail.order.receiveImages)"
                  :initial-index="i"
                  fit="cover"
                  class="handover-photo"
                  preview-teleported
                />
              </div>
            </div>
            <div v-if="detail.order.handoverNote" class="handover-note">{{ detail.order.handoverNote }}</div>
          </div>
        </aside>
      </div>
    </template>

    <!-- 打卡 -->
    <el-dialog v-model="logDialog" title="提交今日打卡" width="560px" destroy-on-close>
      <el-form label-width="86px">
        <el-form-item label="打卡日期">
          <el-date-picker v-model="logForm.logDate" type="date" value-format="YYYY-MM-DD" :disabled-date="futureDate" />
          <span class="muted small" style="margin-left: 8px">补录往日记录会消耗本单唯一一次补卡机会</span>
        </el-form-item>
        <el-form-item label="照顾项目">
          <el-checkbox v-model="logForm.feed">喂食</el-checkbox>
          <el-checkbox v-model="logForm.water">换水</el-checkbox>
          <el-checkbox v-model="logForm.walk">遛狗</el-checkbox>
          <el-checkbox v-model="logForm.medicine">用药</el-checkbox>
        </el-form-item>
        <el-form-item v-if="logForm.medicine" label="用药说明">
          <el-input v-model="logForm.medicineNote" placeholder="药名、剂量、服用时间" />
        </el-form-item>
        <el-form-item label="精神状态">
          <el-radio-group v-model="logForm.mood">
            <el-radio-button label="GOOD">很好</el-radio-button>
            <el-radio-button label="NORMAL">正常</el-radio-button>
            <el-radio-button label="LOW">低落</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="当日体重">
          <el-input-number v-model="logForm.weight" :min="0" :precision="2" :step="0.1" />
          <span class="muted small" style="margin-left: 8px">kg，可不填</span>
        </el-form-item>
        <el-form-item label="文字描述">
          <el-input v-model="logForm.content" type="textarea" :rows="3" maxlength="300" show-word-limit />
        </el-form-item>
        <el-form-item label="照片">
          <ImageUploader v-model="logForm.images" :limit="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="logDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitLog">提交打卡</el-button>
      </template>
    </el-dialog>

    <!-- 上报异常 -->
    <el-dialog v-model="abnormalDialog" title="上报异常" width="520px" destroy-on-close>
      <el-alert type="warning" :closable="false" show-icon title="上报后订单将挂起，主人需在 24 小时内处置，超时将升级管理员仲裁。" />
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="异常类型">
          <el-select v-model="abnormalForm.type" class="full">
            <el-option v-for="(label, key) in ABNORMAL_TYPE" :key="key" :label="label" :value="key" />
          </el-select>
        </el-form-item>
        <el-form-item label="情况描述">
          <el-input v-model="abnormalForm.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="现场照片">
          <ImageUploader v-model="abnormalForm.images" :limit="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="abnormalDialog = false">取消</el-button>
        <el-button type="warning" :loading="submitting" @click="submitAbnormal">提交异常</el-button>
      </template>
    </el-dialog>

    <!-- 异常处置 -->
    <el-dialog v-model="handleDialog" title="处置异常" width="480px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="处置方式">
          <el-radio-group v-model="handleForm.action">
            <el-radio label="CONTINUE">继续服务</el-radio>
            <el-radio label="EARLY_END">提前结束</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="handleForm.remark" type="textarea" :rows="3" maxlength="300" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认处置</el-button>
      </template>
    </el-dialog>

    <!-- 交接 -->
    <el-dialog v-model="handoverDialog" :title="handoverForm.stage === 'SEND' ? '送宠交接' : '接宠确认'" width="520px" destroy-on-close>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        :title="handoverForm.stage === 'SEND' ? '请上传宠物送回时的现状照片，主人确认接宠后订单进入待结算。' : '确认宠物已接回并状态正常，上传现状照片作为交接凭证。'"
      />
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="现状照片">
          <ImageUploader v-model="handoverForm.images" :limit="4" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="handoverForm.note" type="textarea" :rows="2" maxlength="300" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handoverDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandover">确认交接</el-button>
      </template>
    </el-dialog>

    <!-- 评价 -->
    <el-dialog v-model="reviewDialog" title="评价本次服务" width="480px" destroy-on-close>
      <el-form label-width="70px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.score" show-text :texts="['很差', '较差', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="标签">
          <el-checkbox-group v-model="reviewForm.tagList">
            <el-checkbox v-for="tag in reviewTags" :key="tag" :label="tag" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="评价">
          <el-input v-model="reviewForm.content" type="textarea" :rows="3" maxlength="300" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '../api'
import { ABNORMAL_TYPE, MODE, MOOD, SPECIES, splitImages } from '../utils/constants'
import { fmtDate, fmtDateTime, fmtShort, money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import StatusPill from '../components/StatusPill.vue'
import ImageUploader from '../components/ImageUploader.vue'
import dayjs from 'dayjs'

const route = useRoute()
const detail = ref(null)
const loading = ref(false)
const submitting = ref(false)

const logDialog = ref(false)
const abnormalDialog = ref(false)
const handleDialog = ref(false)
const handoverDialog = ref(false)
const reviewDialog = ref(false)

const logForm = reactive({
  logDate: dayjs().format('YYYY-MM-DD'),
  feed: true,
  water: true,
  walk: false,
  medicine: false,
  medicineNote: '',
  mood: 'GOOD',
  weight: undefined,
  images: '',
  content: ''
})

const abnormalForm = reactive({ type: 'NOT_EATING', description: '', images: '' })
const handleForm = reactive({ action: 'CONTINUE', remark: '' })
const handoverForm = reactive({ stage: 'SEND', images: '', note: '' })
const reviewForm = reactive({ score: 5, tagList: [], content: '' })

const reviewTags = ['准时', '细心', '沟通顺畅', '照片及时', '宠物可爱', '环境干净']

const stepActive = computed(() => {
  const status = detail.value?.order.status
  if (status === 'PENDING_PAY') return 0
  if (status === 'PAID') return 1
  if (['BOARDING', 'ABNORMAL'].includes(status)) return 1
  if (status === 'HANDOVER') return 3
  return 4
})

const timelineColor = (type) => {
  const map = { pay: '#c08a2d', start: '#2e6b5a', log: '#5b8f80', abnormal: '#c0553f', handle: '#df8a56', finish: '#2e6b5a', review: '#8a7a4a' }
  return map[type] || '#c8d6cd'
}

const futureDate = (date) => dayjs(date).isAfter(dayjs(), 'day')

const splitTags = (value) => (value || '').split(/[,，]/).filter(Boolean)

const load = async () => {
  loading.value = true
  try {
    detail.value = await orderApi.detail(route.params.id)
  } finally {
    loading.value = false
  }
}

const pay = async () => {
  await ElMessageBox.confirm(
    `将从钱包余额中冻结 ${money(detail.value.order.amount)} 作为托管款，服务完成后结算给寄养人。`,
    '确认托管支付',
    { type: 'warning', confirmButtonText: '确认支付', cancelButtonText: '再想想' }
  )
  await orderApi.pay(route.params.id)
  ElMessage.success('托管支付成功')
  load()
}

const start = async () => {
  await ElMessageBox.confirm('确认宠物已送到寄养人处，订单进入服务中？', '开始服务', {
    type: 'warning',
    confirmButtonText: '开始服务',
    cancelButtonText: '取消'
  })
  await orderApi.start(route.params.id)
  ElMessage.success('订单已进入服务中')
  load()
}

const openLog = () => {
  logForm.logDate = dayjs().format('YYYY-MM-DD')
  logForm.feed = true
  logForm.water = true
  logForm.images = ''
  logForm.content = ''
  logForm.weight = undefined
  logDialog.value = true
}

const submitLog = async () => {
  submitting.value = true
  try {
    await orderApi.addLog(route.params.id, { ...logForm, weight: logForm.weight || null })
    ElMessage.success('打卡成功')
    logDialog.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const openAbnormal = () => {
  abnormalForm.type = 'NOT_EATING'
  abnormalForm.description = ''
  abnormalForm.images = ''
  abnormalDialog.value = true
}

const submitAbnormal = async () => {
  if (abnormalForm.description.trim().length < 5) {
    ElMessage.warning('请把异常情况描述清楚（至少 5 个字）')
    return
  }
  submitting.value = true
  try {
    await orderApi.abnormal(route.params.id, abnormalForm)
    ElMessage.success('异常已上报，订单已挂起')
    abnormalDialog.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const openHandle = () => {
  handleForm.action = 'CONTINUE'
  handleForm.remark = ''
  handleDialog.value = true
}

const submitHandle = async () => {
  submitting.value = true
  try {
    await orderApi.handleAbnormal(route.params.id, handleForm)
    ElMessage.success('处置完成')
    handleDialog.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const openHandover = (stage) => {
  handoverForm.stage = stage
  handoverForm.images = ''
  handoverForm.note = ''
  handoverDialog.value = true
}

const submitHandover = async () => {
  if (!handoverForm.images) {
    ElMessage.warning('交接必须上传宠物现状照片')
    return
  }
  submitting.value = true
  try {
    await orderApi.handover(route.params.id, handoverForm)
    ElMessage.success(handoverForm.stage === 'SEND' ? '送宠已确认，等待主人接宠' : '接宠已确认，可以结算了')
    handoverDialog.value = false
    load()
  } finally {
    submitting.value = false
  }
}

const finish = async () => {
  await ElMessageBox.confirm(
    `将按实际服务天数结算，平台收取 8% 服务费，剩余托管款退回你的钱包。确认完成吗？`,
    '确认完成并结算',
    { type: 'warning', confirmButtonText: '确认结算', cancelButtonText: '取消' }
  )
  await orderApi.finish(route.params.id)
  ElMessage.success('结算完成，已开放双方评价')
  load()
}

const openReview = () => {
  reviewForm.score = 5
  reviewForm.tagList = []
  reviewForm.content = ''
  reviewDialog.value = true
}

const submitReview = async () => {
  submitting.value = true
  try {
    await orderApi.review(route.params.id, {
      score: reviewForm.score,
      tags: reviewForm.tagList.join(','),
      content: reviewForm.content
    })
    ElMessage.success('评价已提交')
    reviewDialog.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.head-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.steps-card {
  padding: 22px 26px;
}

.abnormal-alert {
  margin-top: 16px;
}

.timeline {
  margin-top: 20px;
  padding-left: 4px;
}

.tl-title {
  font-weight: 650;
  font-size: 14px;
}

.tl-desc {
  color: var(--muted);
  font-size: 12.5px;
  margin-top: 4px;
  line-height: 1.7;
}

.count {
  margin-left: 6px;
  font-size: 12px;
  background: var(--brand-soft);
  color: var(--brand);
  border-radius: 999px;
  padding: 2px 8px;
}

.empty-logs {
  padding: 18px 0 6px;
  line-height: 1.8;
}

.log-list {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.log-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #fcfdfb;
}

.log-date {
  width: 52px;
  flex: none;
  text-align: center;
  background: var(--brand-soft);
  border-radius: 12px;
  padding: 8px 0;
  height: fit-content;
}

.log-date b {
  display: block;
  font-size: 20px;
  color: var(--brand);
  line-height: 1.1;
}

.log-date span {
  font-size: 10px;
  color: var(--brand);
}

.log-body {
  flex: 1;
  min-width: 0;
}

.log-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.checks {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.check {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 999px;
  background: #f1f3ee;
  color: var(--muted);
}

.check.on {
  background: var(--brand-soft);
  color: var(--brand);
}

.check.makeup {
  background: var(--accent-soft);
  color: #a9602f;
}

.log-meta {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  font-size: 12px;
  color: var(--muted);
  margin-top: 8px;
}

.log-content {
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.8;
  margin-top: 8px;
}

.log-photos {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.log-photo {
  width: 74px;
  height: 74px;
  border-radius: 10px;
}

.abnormal-list {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.abnormal-item {
  background: #fdf8f6;
  border: 1px solid #f2e0d8;
  border-radius: 12px;
  padding: 14px;
}

.abnormal-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.abnormal-type {
  font-weight: 700;
  color: var(--danger);
}

.abnormal-item p {
  font-size: 13px;
  line-height: 1.8;
  margin-top: 8px;
  color: var(--ink-2);
}

.handle-result {
  margin-top: 8px;
  font-size: 12px;
  color: var(--brand);
  background: var(--brand-soft);
  border-radius: 8px;
  padding: 8px 10px;
}

.review-list {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.review-item {
  border-bottom: 1px dashed var(--line);
  padding-bottom: 12px;
}

.review-item:last-child {
  border-bottom: none;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.review-item p {
  font-size: 13px;
  color: var(--ink-2);
  margin-top: 8px;
  line-height: 1.8;
}

.review-tags {
  display: flex;
  gap: 6px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.tag {
  font-size: 11px;
  padding: 3px 9px;
  border-radius: 6px;
  background: #f8f3e9;
  color: #a9751f;
}

.pet-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}

.pet-name {
  font-size: 18px;
  font-weight: 750;
}

.mini-facts {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 12.5px;
}

.mini-facts div {
  display: flex;
  justify-content: space-between;
}

.mini-facts span {
  color: var(--muted);
}

.mini-facts b {
  font-weight: 550;
}

.fee-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  padding: 7px 0;
  color: var(--ink-2);
}

.fee-row span {
  color: var(--muted);
}

.fee-divider {
  height: 1px;
  background: var(--line);
  margin: 8px 0;
}

.fee-row.total {
  align-items: center;
}

.fee-note {
  margin-top: 10px;
  font-size: 11.5px;
  color: var(--muted);
  background: #f8faf6;
  padding: 10px;
  border-radius: 10px;
  line-height: 1.7;
}

.party {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 14px;
}

.party-avatar {
  width: 40px;
  height: 40px;
  border-radius: 13px;
  background: linear-gradient(135deg, #cfe0d5, #a9c6b5);
  color: #1f4d3f;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.party-avatar.sitter {
  background: linear-gradient(135deg, #f0dcc2, #e0bf98);
  color: #4a3722;
}

.party-name {
  font-weight: 650;
}

.handover-block {
  margin-top: 14px;
}

.handover-title {
  font-size: 12.5px;
  font-weight: 600;
  margin-bottom: 3px;
}

.handover-photos {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.handover-photo {
  width: 70px;
  height: 70px;
  border-radius: 10px;
}

.handover-note {
  margin-top: 12px;
  font-size: 12px;
  color: var(--muted);
  line-height: 1.7;
  background: #f8faf6;
  padding: 10px;
  border-radius: 10px;
}

.full {
  width: 100%;
}
</style>
