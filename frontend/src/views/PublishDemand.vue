<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">发布寄养需求</div>
        <div class="page-sub">写清楚日期、单价和特殊要求，寄养人申请时才能判断自己是否合适</div>
      </div>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-alert
      v-if="pets.length === 0"
      type="warning"
      :closable="false"
      show-icon
      class="tip"
      title="你还没有宠物档案，先创建一只宠物再来发布需求。"
    >
      <el-button size="small" type="primary" plain @click="$router.push('/pets')">去创建档案</el-button>
    </el-alert>

    <div class="grid-2">
      <div class="card pad">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item label="服务模式" prop="mode">
            <div class="mode-grid">
              <div
                v-for="mode in modes"
                :key="mode.value"
                class="mode-card"
                :class="{ picked: form.mode === mode.value }"
                @click="form.mode = mode.value"
              >
                <div class="mode-emoji">{{ mode.emoji }}</div>
                <div class="mode-title">{{ mode.title }}</div>
                <div class="mode-desc">{{ mode.desc }}</div>
                <div class="mode-check" v-if="form.mode === mode.value">✓</div>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="选择宠物" prop="petId">
            <el-select v-model="form.petId" placeholder="选择要托付的毛孩子" class="full">
              <el-option v-for="pet in pets" :key="pet.id" :value="pet.id" :label="`${pet.name} · ${SPECIES[pet.species]}`">
                <div class="pet-option">
                  <PetAvatar :species="pet.species" :avatar="pet.avatar" size="sm" />
                  <span>{{ pet.name }}</span>
                  <span class="muted small">{{ pet.breed || SPECIES[pet.species] }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="服务日期" prop="dates">
            <el-date-picker
              v-model="form.dates"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
              class="full"
            />
          </el-form-item>

          <div class="form-row">
            <el-form-item label="每天单价（元）" prop="unitPrice">
              <el-input-number v-model="form.unitPrice" :min="1" :max="999" :step="5" class="full" />
            </el-form-item>
            <el-form-item label="紧急联系电话">
              <el-input v-model="form.contactPhone" placeholder="默认使用账号手机号" />
            </el-form-item>
          </div>

          <el-form-item label="特殊要求">
            <el-input
              v-model="form.requirements"
              type="textarea"
              :rows="4"
              maxlength="500"
              show-word-limit
              placeholder="如：每天早晚各遛一次；不能喂鸡骨头；需要每天发一次视频……"
            />
          </el-form-item>

          <div class="submit-row">
            <el-button type="primary" size="large" :loading="saving" @click="submit">发布需求</el-button>
            <span class="muted small">发布后可在「我的发布」查看申请情况</span>
          </div>
        </el-form>
      </div>

      <aside class="side">
        <div class="card pad summary">
          <div class="section-title">费用预览</div>
          <div class="summary-pet">
            <PetAvatar :species="selectedPet?.species" :avatar="selectedPet?.avatar" size="lg" />
            <div>
              <div class="summary-name">{{ selectedPet?.name || '待选择宠物' }}</div>
              <div class="muted small">{{ selectedPet?.breed || '选择宠物后显示品种' }}</div>
            </div>
          </div>
          <div class="summary-row">
            <span>服务天数</span>
            <b>{{ days }} 天</b>
          </div>
          <div class="summary-row">
            <span>每天单价</span>
            <b>{{ money(form.unitPrice) }}</b>
          </div>
          <div class="summary-divider"></div>
          <div class="summary-row total-row">
            <span>托管总额</span>
            <span class="price">{{ money(total) }}</span>
          </div>
          <div class="hint">
            <el-icon><InfoFilled /></el-icon>
            发布不收费。主人选定寄养人后才需要托管付款，服务完成后按实际天数结算。
          </div>
        </div>

        <div class="card pad notice">
          <div class="section-title">发布小贴士</div>
          <ul>
            <li>如实填写疫苗、过敏与用药，避免寄养人误喂。</li>
            <li>日期越明确，越容易被合适的寄养人申请。</li>
            <li>平台仅支持本校学生实名认证账号。</li>
          </ul>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { demandApi, petApi } from '../api'
import { SPECIES } from '../utils/constants'
import { money } from '../utils/format'
import PetAvatar from '../components/PetAvatar.vue'
import dayjs from 'dayjs'

const router = useRouter()
const formRef = ref()
const saving = ref(false)
const pets = ref([])

const modes = [
  {
    value: 'BOARDING',
    emoji: '🏡',
    title: '寄养在家',
    desc: '宠物送到寄养人住处，适合假期整段托付'
  },
  {
    value: 'DROP_IN',
    emoji: '🚪',
    title: '上门代喂',
    desc: '寄养人上门喂食、清理、遛狗，当天离开'
  }
]

const form = reactive({
  mode: 'BOARDING',
  petId: undefined,
  dates: [],
  unitPrice: 45,
  contactPhone: '',
  requirements: ''
})

const rules = {
  mode: [{ required: true, message: '请选择服务模式', trigger: 'change' }],
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  dates: [{ required: true, message: '请选择服务日期', trigger: 'change' }],
  unitPrice: [{ required: true, message: '请填写单价', trigger: 'change' }]
}

const selectedPet = computed(() => pets.value.find((p) => p.id === form.petId))

const days = computed(() => {
  if (!form.dates || form.dates.length !== 2) return 0
  return dayjs(form.dates[1]).diff(dayjs(form.dates[0]), 'day') + 1
})

const total = computed(() => days.value * (form.unitPrice || 0))

const disabledDate = (date) => dayjs(date).isBefore(dayjs().startOf('day'))

const submit = async () => {
  await formRef.value.validate()
  if (days.value > 60) {
    ElMessage.warning('单次需求最长 60 天')
    return
  }
  saving.value = true
  try {
    const data = await demandApi.publish({
      mode: form.mode,
      petId: form.petId,
      startDate: form.dates[0],
      endDate: form.dates[1],
      unitPrice: form.unitPrice,
      requirements: form.requirements,
      contactPhone: form.contactPhone
    })
    ElMessage.success('需求已发布，等待寄养人申请')
    router.push(`/demands/${data.id}`)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  pets.value = await petApi.list()
})
</script>

<style scoped>
.full {
  width: 100%;
}

.tip {
  margin-bottom: 18px;
}

.mode-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  width: 100%;
}

.mode-card {
  position: relative;
  border: 1.5px solid var(--line);
  border-radius: 16px;
  padding: 16px;
  cursor: pointer;
  background: #fafbf8;
  transition: all 0.18s;
}

.mode-card.picked {
  border-color: var(--brand);
  background: var(--brand-soft);
  box-shadow: inset 0 0 0 1px var(--brand);
}

.mode-emoji {
  font-size: 22px;
}

.mode-title {
  font-weight: 700;
  margin-top: 6px;
}

.mode-desc {
  font-size: 11.5px;
  color: var(--muted);
  margin-top: 4px;
  line-height: 1.6;
}

.mode-check {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--brand);
  color: #fff;
  font-size: 11px;
  display: grid;
  place-items: center;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.pet-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.submit-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 8px;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.summary-pet {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 16px 0 18px;
  padding-bottom: 16px;
  border-bottom: 1px dashed var(--line);
}

.summary-name {
  font-size: 17px;
  font-weight: 700;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  padding: 7px 0;
}

.summary-row span {
  color: var(--muted);
}

.summary-divider {
  height: 1px;
  background: var(--line);
  margin: 8px 0;
}

.total-row .price {
  font-size: 26px;
}

.hint {
  margin-top: 16px;
  display: flex;
  gap: 8px;
  font-size: 11.5px;
  color: var(--muted);
  line-height: 1.7;
  background: #f8faf6;
  padding: 12px;
  border-radius: 12px;
}

.notice ul {
  margin: 12px 0 0;
  padding-left: 18px;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 2;
}
</style>
