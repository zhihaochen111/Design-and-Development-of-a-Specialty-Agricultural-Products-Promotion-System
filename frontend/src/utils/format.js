export const money = (value) => Number(value || 0).toFixed(2)

export const dateText = (value) => (value ? String(value).slice(0, 16) : '')
export const dateOnly = (value) => (value ? String(value).slice(0, 10) : '')

export const orderStatusMap = {
  PENDING: { text: '待确认', type: 'warning' },
  ACCEPTED: { text: '已接单', type: 'primary' },
  COMPLETED: { text: '已完成', type: 'success' },
  REJECTED: { text: '已拒绝', type: 'danger' },
  CANCELLED: { text: '已取消', type: 'info' },
}

export const reviewStatusMap = {
  PENDING: { text: '待审核', type: 'warning' },
  APPROVED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已驳回', type: 'danger' },
}

export const productAuditMap = {
  PENDING: { text: '待审核', type: 'warning' },
  APPROVED: { text: '审核通过', type: 'success' },
  REJECTED: { text: '审核驳回', type: 'danger' },
}

export const farmStatusMap = {
  NONE: { text: '未申请', type: 'info' },
  PENDING: { text: '审核中', type: 'warning' },
  APPROVED: { text: '已通过', type: 'success' },
  REJECTED: { text: '已驳回', type: 'danger' },
}

export const roleText = (role) => ({ CONSUMER: '消费者', FARMER: '入驻农户', ADMIN: '平台管理员' }[role] || role)

/** 登录后按角色进入对应主页 */
export const roleHome = (role) => {
  if (role === 'FARMER') return '/farmer/dashboard'
  if (role === 'ADMIN') return '/admin/dashboard'
  return '/'
}

export const splitParagraphs = (text) =>
  String(text || '')
    .split(/\n+/)
    .map((s) => s.trim())
    .filter(Boolean)
