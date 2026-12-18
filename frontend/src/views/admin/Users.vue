<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">用户管理</div>
        <div class="page-sub">封禁后账号无法登录与接单；管理员账号不可被封禁</div>
      </div>
      <div class="head-right">
        <el-select v-model="roleFilter" clearable placeholder="全部角色" class="role-select">
          <el-option label="宠物主人" value="OWNER" />
          <el-option label="寄养人" value="SITTER" />
          <el-option label="管理员" value="ADMIN" />
        </el-select>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="card pad">
      <el-table v-loading="loading" :data="filtered" style="width: 100%">
        <el-table-column label="用户" min-width="180">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="avatar" :class="row.role.toLowerCase()">{{ (row.nickname || row.username || '?').slice(0, 1) }}</div>
              <div>
                <div class="name">{{ row.nickname || row.username }}</div>
                <div class="muted small">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <span class="role-chip" :class="row.role.toLowerCase()">{{ ROLE_NAME[row.role] }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="认证 / 接单" width="140">
          <template #default="{ row }">
            <template v-if="row.role === 'SITTER'">
              <StatusPill :status="row.verifyStatus" type="verify" />
              <div class="muted small" style="margin-top: 4px">接单 {{ row.totalOrders || 0 }} 次</div>
            </template>
            <span v-else class="muted">—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="pill" :class="row.status === 'ACTIVE' ? 'st-run' : 'st-bad'">
              {{ row.status === 'ACTIVE' ? '正常' : '已封禁' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">{{ fmtDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110" align="right">
          <template #default="{ row }">
            <el-button
              v-if="row.role !== 'ADMIN'"
              link
              :type="row.status === 'ACTIVE' ? 'danger' : 'primary'"
              @click="toggle(row)"
            >
              {{ row.status === 'ACTIVE' ? '封禁' : '解封' }}
            </el-button>
            <span v-else class="muted small">—</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '../../api'
import { ROLE_NAME } from '../../utils/constants'
import { fmtDateTime } from '../../utils/format'
import StatusPill from '../../components/StatusPill.vue'

const users = ref([])
const loading = ref(false)
const roleFilter = ref('')

const filtered = computed(() =>
  roleFilter.value ? users.value.filter((u) => u.role === roleFilter.value) : users.value
)

const load = async () => {
  loading.value = true
  try {
    users.value = await adminApi.users()
  } finally {
    loading.value = false
  }
}

const toggle = async (row) => {
  const ban = row.status === 'ACTIVE'
  await ElMessageBox.confirm(
    ban ? `确定封禁「${row.nickname || row.username}」吗？封禁后该账号无法登录。` : `确定解封「${row.nickname || row.username}」吗？`,
    ban ? '封禁账号' : '解封账号',
    { type: 'warning', confirmButtonText: ban ? '封禁' : '解封', cancelButtonText: '取消' }
  )
  await adminApi.setUserStatus(row.id, { status: ban ? 'BANNED' : 'ACTIVE' })
  ElMessage.success(ban ? '账号已封禁' : '账号已解封')
  load()
}

onMounted(load)
</script>

<style scoped>
.head-right {
  display: flex;
  gap: 10px;
}

.role-select {
  width: 140px;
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
  background: linear-gradient(135deg, #cfe0d5, #a9c6b5);
  color: #1f4d3f;
  font-weight: 800;
  display: grid;
  place-items: center;
  flex: none;
}

.avatar.sitter {
  background: linear-gradient(135deg, #f0dcc2, #e0bf98);
  color: #4a3722;
}

.avatar.admin {
  background: linear-gradient(135deg, #d9dcef, #b9bfdd);
  color: #33395c;
}

.name {
  font-weight: 650;
}

.role-chip {
  font-size: 11px;
  padding: 4px 10px;
  border-radius: 999px;
  background: #f1f3ee;
  color: #5f7266;
  font-weight: 600;
}

.role-chip.owner {
  background: var(--brand-soft);
  color: var(--brand);
}

.role-chip.admin {
  background: #eceef7;
  color: #555f92;
}
</style>
