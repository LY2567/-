export const MODE = { BOARDING: '寄养在家', DROP_IN: '上门代喂' }

export const DEMAND_STATUS = {
  DRAFT: '草稿',
  PUBLISHED: '招募中',
  MATCHED: '已选定',
  CLOSED: '已关闭',
  CANCELLED: '已取消'
}

export const ORDER_STATUS = {
  PENDING_PAY: '待付款',
  PAID: '已托管',
  BOARDING: '服务中',
  ABNORMAL: '异常挂起',
  HANDOVER: '待交接',
  COMPLETED: '已完成',
  EARLY_ENDED: '提前结束'
}

export const ORDER_STATUS_CLASS = {
  PENDING_PAY: 'st-warn',
  PAID: 'st-info',
  BOARDING: 'st-run',
  ABNORMAL: 'st-bad',
  HANDOVER: 'st-info',
  COMPLETED: 'st-done',
  EARLY_ENDED: 'st-done'
}

export const APP_STATUS = {
  PENDING: '待选定',
  SELECTED: '已选定',
  REJECTED: '未选中'
}

export const SPECIES = { CAT: '猫咪', DOG: '狗狗', OTHER: '其他' }
export const SPECIES_EMOJI = { CAT: '🐱', DOG: '🐶', OTHER: '🐾' }

export const MOOD = { GOOD: '很好', NORMAL: '正常', LOW: '低落' }

export const ABNORMAL_TYPE = {
  NOT_EATING: '不进食',
  VOMITING: '呕吐',
  LOST: '疑似走失',
  INJURED: '受伤',
  OTHER: '其他'
}

export const VERIFY_STATUS = {
  NONE: '未提交认证',
  PENDING: '认证审核中',
  APPROVED: '已认证',
  REJECTED: '认证被驳回'
}

export const VERIFY_CLASS = {
  NONE: 'st-muted',
  PENDING: 'st-warn',
  APPROVED: 'st-run',
  REJECTED: 'st-bad'
}

export const LIVING_TYPE = {
  CAMPUS_DORM: '校内宿舍',
  OFF_CAMPUS: '校外租房',
  WITH_FAMILY: '与家人同住'
}

export const TXN_TYPE = {
  FREEZE: '托管冻结',
  UNFREEZE: '托管解冻',
  REFUND: '退回差额',
  INCOME: '服务收入',
  SERVICE_FEE: '平台服务费',
  EXTRA_FEE: '加项费用',
  RECHARGE: '充值',
  WITHDRAW: '提现'
}

export const ROLE_NAME = { OWNER: '宠物主人', SITTER: '寄养人', ADMIN: '平台管理员' }

export const labelOf = (map, key) => (key && map[key]) || key || '—'

export const statusClass = (status) => ORDER_STATUS_CLASS[status] || 'st-muted'

export const splitImages = (value) =>
  (value || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
