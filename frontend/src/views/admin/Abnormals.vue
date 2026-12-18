<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">异常仲裁</div>
        <div class="page-sub">主人超过 24 小时未处置的异常会升级到这里，由管理员判定继续服务或提前结束</div>
      </div>
      <el-button :loading="loading" @click="load">刷新</el-button>
    </div>

    <div v-loading="loading" class="cases">
      <article v-for="item in cases" :key="item.reportId" class="card case-card">
        <div class="case-head">
          <div class="case-icon">⚠️</div>
          <div class="case-title">
            <div class="title-line">
              {{ ABNORMAL_TYPE[item.type] || item.type }}
              <span class="pill" :class="item.status === 'ESCALATED' ? 'st-bad' : 'st-warn'">
                {{ item.status === 'ESCALATED' ? '已超时升级' : '待主人处置' }}
              </span>
            </div>
            <div class="muted small">
              订单 {{ item.orderNo }} · 宠物 {{ item.petName }} · {{ item.ownerName }} → {{ item.sitterName }}
            </div>
          </div>
          <div class="pending-hours">
            <b>{{ item.hoursPending }}</b>
            <span>小时未处理</span>
          </div>
        </div>

        <p class="desc">{{ item.description }}</p>

        <div v-if="splitImages(item.images).length" class="photos">
          <el-image
            v-for="(url, index) in splitImages(item.images)"
            :key="url"
            :src="url"
            :preview-src-list="splitImages(item.images)"
            :initial-index="index"
            fit="cover"
            class="photo"
            preview-teleported
          />
        </div>

        <div class="case-foot">
          <span class="muted small">上报于 {{ fmtDateTime(item.createdAt) }}</span>
          <div class="actions">
            <el-button link type="primary" @click="$router.push(`/orders/${item.orderId}`)">查看订单</el-button>
            <el-button type="primary" size="small" round @click="openArbitrate(item)">仲裁处置</el-button>
          </div>
        </div>
      </article>

      <el-empty v-if="!loading && cases.length === 0" description="当前没有待仲裁的异常，一切正常" />
    </div>

    <el-dialog v-model="dialog" title="仲裁处置" width="480px">
      <div v-if="current" class="dialog-case">
        <b>{{ ABNORMAL_TYPE[current.type] }} · {{ current.petName }}</b>
        <p>{{ current.description }}</p>
      </div>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="处置结果">
          <el-radio-group v-model="form.action">
            <el-radio label="CONTINUE">继续服务</el-radio>
            <el-radio label="EARLY_END">提前结束</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="仲裁说明">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="300" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">提交仲裁</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '../../api'
import { ABNORMAL_TYPE, splitImages } from '../../utils/constants'
import { fmtDateTime } from '../../utils/format'

const cases = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const current = ref(null)
const form = reactive({ action: 'CONTINUE', remark: '' })

const load = async () => {
  loading.value = true
  try {
    cases.value = await adminApi.abnormals()
  } finally {
    loading.value = false
  }
}

const openArbitrate = (item) => {
  current.value = item
  form.action = 'CONTINUE'
  form.remark = ''
  dialog.value = true
}

const submit = async () => {
  saving.value = true
  try {
    await adminApi.arbitrate(current.value.orderId, form)
    ElMessage.success('仲裁已提交')
    dialog.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.cases {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 160px;
}

.case-card {
  padding: 20px 22px;
}

.case-head {
  display: flex;
  align-items: center;
  gap: 14px;
}

.case-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  background: #fae7e2;
  display: grid;
  place-items: center;
  font-size: 22px;
  flex: none;
}

.case-title {
  flex: 1;
  min-width: 0;
}

.title-line {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 750;
}

.pending-hours {
  text-align: right;
  flex: none;
}

.pending-hours b {
  font-size: 24px;
  color: var(--danger);
}

.pending-hours span {
  display: block;
  font-size: 11px;
  color: var(--muted);
}

.desc {
  margin-top: 14px;
  font-size: 13.5px;
  line-height: 1.9;
  color: var(--ink-2);
  background: #fbf8f6;
  border-radius: 12px;
  padding: 12px 14px;
}

.photos {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.photo {
  width: 80px;
  height: 80px;
  border-radius: 10px;
}

.case-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dialog-case {
  background: #f8faf6;
  border-radius: 12px;
  padding: 12px 14px;
}

.dialog-case p {
  margin-top: 6px;
  font-size: 12.5px;
  color: var(--muted);
  line-height: 1.8;
}
</style>
