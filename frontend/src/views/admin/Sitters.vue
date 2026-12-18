<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">寄养人认证审核</div>
        <div class="page-sub">核对居住情况、可接宠物与凭证照片，审核结果会即时影响接单权限</div>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="card tabs-card">
      <el-radio-group v-model="status" @change="load">
        <el-radio-button label="PENDING">待审核</el-radio-button>
        <el-radio-button label="APPROVED">已通过</el-radio-button>
        <el-radio-button label="REJECTED">已驳回</el-radio-button>
        <el-radio-button label="">全部</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="card pad">
      <el-table :data="rows" style="width: 100%" empty-text="没有符合条件的认证记录">
        <el-table-column label="寄养人" min-width="170">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="avatar">{{ (row.nickname || row.username || '?').slice(0, 1) }}</div>
              <div>
                <div class="name">{{ row.nickname || row.username }}</div>
                <div class="muted small">@{{ row.username }} · {{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="居住情况" width="120">
          <template #default="{ row }">{{ LIVING_TYPE[row.livingType] || '未填写' }}</template>
        </el-table-column>
        <el-table-column label="可接宠物" width="150">
          <template #default="{ row }">
            <span v-for="type in splitTypes(row.acceptPetTypes)" :key="type" class="type-chip">
              {{ SPECIES[type] || type }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="经验" width="80" align="center">
          <template #default="{ row }">{{ row.experienceYears ?? 0 }} 年</template>
        </el-table-column>
        <el-table-column label="信用 / 接单" width="110" align="center">
          <template #default="{ row }">
            <div>{{ row.creditScore }} 分</div>
            <div class="muted small">{{ row.totalOrders }} 单</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="132">
          <template #default="{ row }"><StatusPill :status="row.verifyStatus" type="verify" /></template>
        </el-table-column>
        <el-table-column label="介绍" min-width="220">
          <template #default="{ row }">
            <div class="intro">{{ row.intro || '未填写' }}</div>
            <el-button v-if="row.proofImages" link type="primary" size="small" @click="preview(row)">查看凭证</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAudit(row)">
              {{ row.verifyStatus === 'PENDING' ? '审核' : '重新审核' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialog" title="审核寄养人认证" width="460px">
      <div v-if="current" class="audit-user">
        <div class="avatar big">{{ (current.nickname || current.username || '?').slice(0, 1) }}</div>
        <div>
          <div class="name">{{ current.nickname || current.username }}</div>
          <div class="muted small">{{ LIVING_TYPE[current.livingType] }} · {{ current.experienceYears }} 年经验</div>
        </div>
      </div>
      <el-form label-width="80px" style="margin-top: 18px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :label="true">通过</el-radio>
            <el-radio :label="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.remark" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="previewDialog" title="认证凭证" width="560px">
      <div class="proofs">
        <el-image
          v-for="(url, index) in proofList"
          :key="url"
          :src="url"
          :preview-src-list="proofList"
          :initial-index="index"
          fit="cover"
          class="proof"
          preview-teleported
        />
        <el-empty v-if="proofList.length === 0" description="没有上传凭证" :image-size="60" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'
import { LIVING_TYPE, SPECIES, splitImages } from '../../utils/constants'
import StatusPill from '../../components/StatusPill.vue'

const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const status = ref('PENDING')
const dialog = ref(false)
const previewDialog = ref(false)
const current = ref(null)
const auditForm = reactive({ approved: true, remark: '' })

const proofList = computed(() => splitImages(current.value?.proofImages))

const splitTypes = (value) => (value || '').split(',').filter(Boolean)

const load = async () => {
  loading.value = true
  try {
    rows.value = await adminApi.sitters({ status: status.value || undefined })
  } finally {
    loading.value = false
  }
}

const openAudit = (row) => {
  current.value = row
  auditForm.approved = row.verifyStatus !== 'REJECTED'
  auditForm.remark = row.auditRemark || ''
  dialog.value = true
}

const submitAudit = async () => {
  if (!auditForm.approved && !auditForm.remark.trim()) {
    ElMessage.warning('驳回时请填写审核意见')
    return
  }
  saving.value = true
  try {
    await adminApi.audit(current.value.userId, auditForm)
    ElMessage.success(auditForm.approved ? '已通过认证' : '已驳回认证')
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

const preview = (row) => {
  current.value = row
  previewDialog.value = true
}

onMounted(load)
</script>

<style scoped>
.tabs-card {
  padding: 12px 16px;
  margin-bottom: 18px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: linear-gradient(135deg, #e8d9c3, #d9bf9f);
  color: #4a3722;
  font-weight: 800;
  display: grid;
  place-items: center;
  flex: none;
}

.avatar.big {
  width: 48px;
  height: 48px;
  border-radius: 15px;
  font-size: 18px;
}

.name {
  font-weight: 650;
}

.type-chip {
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 6px;
  background: var(--brand-soft);
  color: var(--brand);
  margin-right: 4px;
}

.intro {
  font-size: 12.5px;
  color: var(--muted);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.audit-user {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f8faf6;
  border-radius: 14px;
  padding: 12px 14px;
}

.proofs {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  min-height: 100px;
}

.proof {
  width: 150px;
  height: 150px;
  border-radius: 12px;
}
</style>
