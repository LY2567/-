<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">寄养人认证</div>
        <div class="page-sub">认证通过后才能申请需求；资料越完整，主人越愿意把毛孩子交给你</div>
      </div>
      <StatusPill v-if="profile" :status="profile.verifyStatus" type="verify" />
    </div>

    <div class="grid-2">
      <div class="card pad">
        <el-alert
          v-if="profile?.verifyStatus === 'APPROVED'"
          type="success"
          :closable="false"
          show-icon
          title="认证已通过，可以正常申请需求。修改资料会重新进入审核状态。"
          class="status-alert"
        />
        <el-alert
          v-else-if="profile?.verifyStatus === 'PENDING'"
          type="warning"
          :closable="false"
          show-icon
          title="资料已提交，等待管理员审核（演示可登录 admin 账号审核）。"
          class="status-alert"
        />
        <el-alert
          v-else-if="profile?.verifyStatus === 'REJECTED'"
          type="error"
          :closable="false"
          show-icon
          :title="`认证被驳回：${profile.auditRemark || '资料不完整'}`"
          class="status-alert"
        />
        <el-alert
          v-else
          type="info"
          :closable="false"
          show-icon
          title="还没有提交认证。填写居住情况、可接宠物类型并上传居住证明即可申请。"
          class="status-alert"
        />

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="apply-form">
          <el-form-item label="居住情况" prop="livingType">
            <div class="living-grid">
              <div
                v-for="(label, key) in LIVING_TYPE"
                :key="key"
                class="living-card"
                :class="{ picked: form.livingType === key }"
                @click="form.livingType = key"
              >
                <span class="living-emoji">{{ livingEmoji[key] }}</span>
                <b>{{ label }}</b>
                <i>{{ livingDesc[key] }}</i>
              </div>
            </div>
          </el-form-item>

          <el-form-item label="可接宠物类型" prop="acceptPetTypes">
            <el-checkbox-group v-model="form.acceptPetTypes">
              <el-checkbox-button label="CAT">🐱 猫咪</el-checkbox-button>
              <el-checkbox-button label="DOG">🐶 狗狗</el-checkbox-button>
              <el-checkbox-button label="OTHER">🐾 其他</el-checkbox-button>
            </el-checkbox-group>
          </el-form-item>

          <el-form-item label="寄养经验（年）" prop="experienceYears">
            <el-input-number v-model="form.experienceYears" :min="0" :max="30" />
            <span class="muted small" style="margin-left: 10px">没有经验填 0 也可以，但要如实填写</span>
          </el-form-item>

          <el-form-item label="居住证明 / 与宠物合影" prop="proofImages">
            <ImageUploader v-model="form.proofImages" :limit="4" />
            <div class="muted small proof-tip">
              建议上传：租房合同关键页、宿舍门牌、与宠物的合照。平台只在审核时使用。
            </div>
          </el-form-item>

          <el-form-item label="自我介绍">
            <el-input
              v-model="form.intro"
              type="textarea"
              :rows="4"
              maxlength="300"
              show-word-limit
              placeholder="说说你的养宠经验、可提供服务的时间、能接受的宠物类型……"
            />
          </el-form-item>

          <el-button type="primary" size="large" :loading="saving" @click="submit">提交认证</el-button>
        </el-form>
      </div>

      <aside class="side">
        <div class="card pad profile-card" v-if="profile">
          <div class="section-title">我的寄养人名片</div>
          <div class="credit-ring">
            <div class="credit-value">{{ profile.creditScore }}</div>
            <div class="credit-label">信用分</div>
          </div>
          <div class="profile-facts">
            <div><span>接单次数</span><b>{{ profile.totalOrders }}</b></div>
            <div><span>收到评价</span><b>{{ profile.reviewCount }}</b></div>
            <div><span>可接宠物</span><b>{{ acceptText }}</b></div>
            <div><span>审核时间</span><b>{{ profile.auditedAt ? fmtDateTime(profile.auditedAt) : '待审核' }}</b></div>
          </div>
        </div>

        <div class="card pad">
          <div class="section-title">认证能带来什么</div>
          <ul class="benefits">
            <li>通过后可申请需求大厅里的寄养 / 代喂需求。</li>
            <li>信用分与接单数会展示在申请卡片上，主人更放心。</li>
            <li>服务完成后托管款自动结算到钱包，平台仅收 8% 服务费。</li>
            <li>异常情况按平台流程处置，避免双方各执一词。</li>
          </ul>
        </div>

        <div class="card pad notice">
          <div class="section-title">合规提示</div>
          <p>
            宿舍禁止养宠，寄养服务应发生在寄养人自有住处（多为校外租房）；
            上门代喂只做投喂、清理与遛狗，当天离开，不改变宠物饲养地点。
          </p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { sitterApi } from '../api'
import { LIVING_TYPE } from '../utils/constants'
import { fmtDateTime } from '../utils/format'
import ImageUploader from '../components/ImageUploader.vue'
import StatusPill from '../components/StatusPill.vue'

const formRef = ref()
const saving = ref(false)
const profile = ref(null)

const livingEmoji = { CAMPUS_DORM: '🏫', OFF_CAMPUS: '🏡', WITH_FAMILY: '🏠' }
const livingDesc = {
  CAMPUS_DORM: '校内宿舍（仅可上门代喂）',
  OFF_CAMPUS: '校外租房，可接寄养',
  WITH_FAMILY: '与家人同住，可接寄养'
}

const form = reactive({
  livingType: 'OFF_CAMPUS',
  acceptPetTypes: ['CAT'],
  experienceYears: 0,
  proofImages: '',
  intro: ''
})

const rules = {
  livingType: [{ required: true, message: '请选择居住情况', trigger: 'change' }],
  acceptPetTypes: [{ required: true, type: 'array', min: 1, message: '至少选择一种宠物', trigger: 'change' }],
  experienceYears: [{ required: true, message: '请填写经验年限', trigger: 'change' }],
  proofImages: [{ required: true, message: '请上传居住证明或合影', trigger: 'change' }]
}

const acceptText = computed(() => {
  const map = { CAT: '猫咪', DOG: '狗狗', OTHER: '其他' }
  return (profile.value?.acceptPetTypes || '').split(',').filter(Boolean).map((t) => map[t] || t).join('、') || '未选择'
})

const load = async () => {
  try {
    profile.value = await sitterApi.me()
    Object.assign(form, {
      livingType: profile.value.livingType || 'OFF_CAMPUS',
      acceptPetTypes: (profile.value.acceptPetTypes || '').split(',').filter(Boolean),
      experienceYears: profile.value.experienceYears ?? 0,
      proofImages: profile.value.proofImages || '',
      intro: profile.value.intro || ''
    })
  } catch (e) {
    profile.value = null
  }
}

const submit = async () => {
  await formRef.value.validate()
  saving.value = true
  try {
    profile.value = await sitterApi.apply({ ...form })
    ElMessage.success('认证资料已提交，等待管理员审核')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.status-alert {
  margin-bottom: 18px;
}

.apply-form {
  margin-top: 4px;
}

.living-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  width: 100%;
}

.living-card {
  border: 1.5px solid var(--line);
  border-radius: 14px;
  padding: 12px;
  cursor: pointer;
  background: #fafbf8;
  transition: all 0.18s;
}

.living-card.picked {
  border-color: var(--brand);
  background: var(--brand-soft);
  box-shadow: inset 0 0 0 1px var(--brand);
}

.living-emoji {
  font-size: 20px;
  display: block;
}

.living-card b {
  display: block;
  font-size: 12.5px;
  margin-top: 4px;
}

.living-card i {
  display: block;
  font-style: normal;
  font-size: 10.5px;
  color: var(--muted);
  margin-top: 3px;
  line-height: 1.5;
}

.proof-tip {
  margin-top: 8px;
  line-height: 1.7;
}

.side {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.credit-ring {
  width: 110px;
  height: 110px;
  margin: 18px auto;
  border-radius: 50%;
  border: 6px solid var(--brand-soft);
  display: grid;
  place-items: center;
  background: #fff;
}

.credit-value {
  font-size: 30px;
  font-weight: 800;
  color: var(--brand);
  line-height: 1;
}

.credit-label {
  font-size: 11px;
  color: var(--muted);
  margin-top: 4px;
}

.profile-facts {
  display: flex;
  flex-direction: column;
  gap: 9px;
  font-size: 12.5px;
}

.profile-facts div {
  display: flex;
  justify-content: space-between;
}

.profile-facts span {
  color: var(--muted);
}

.benefits {
  margin: 12px 0 0;
  padding-left: 18px;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 2;
}

.notice p {
  margin-top: 10px;
  font-size: 12.5px;
  line-height: 1.9;
  color: var(--muted);
}
</style>
