import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  register: (data) => http.post('/auth/register', data),
  me: () => http.get('/auth/me'),
  updateMe: (data) => http.put('/auth/me', data)
}

export const petApi = {
  list: () => http.get('/pets'),
  detail: (id) => http.get(`/pets/${id}`),
  create: (data) => http.post('/pets', data),
  update: (id, data) => http.put(`/pets/${id}`, data),
  remove: (id) => http.delete(`/pets/${id}`)
}

export const sitterApi = {
  apply: (data) => http.post('/sitter/apply', data),
  me: () => http.get('/sitter/me')
}

export const demandApi = {
  publish: (data) => http.post('/demands', data),
  hall: (params) => http.get('/demands', { params }),
  mine: () => http.get('/demands/mine'),
  detail: (id) => http.get(`/demands/${id}`),
  apply: (id, data) => http.post(`/demands/${id}/applications`, data),
  cancel: (id) => http.post(`/demands/${id}/cancel`)
}

export const applicationApi = {
  mine: () => http.get('/applications/mine'),
  select: (id) => http.post(`/applications/${id}/select`)
}

export const orderApi = {
  mine: (params) => http.get('/orders', { params }),
  detail: (id) => http.get(`/orders/${id}`),
  pay: (id) => http.post(`/orders/${id}/pay`),
  start: (id) => http.post(`/orders/${id}/start`),
  addLog: (id, data) => http.post(`/orders/${id}/logs`, data),
  abnormal: (id, data) => http.post(`/orders/${id}/abnormal`, data),
  handleAbnormal: (id, data) => http.post(`/orders/${id}/abnormal/handle`, data),
  handover: (id, data) => http.post(`/orders/${id}/handover`, data),
  finish: (id) => http.post(`/orders/${id}/finish`),
  review: (id, data) => http.post(`/orders/${id}/review`, data)
}

export const walletApi = {
  get: () => http.get('/wallet'),
  txns: (params) => http.get('/wallet/txns', { params }),
  recharge: (data) => http.post('/wallet/recharge', data),
  withdraw: (data) => http.post('/wallet/withdraw', data)
}

export const adminApi = {
  stats: () => http.get('/admin/stats/overview'),
  sitters: (params) => http.get('/admin/sitters', { params }),
  audit: (userId, data) => http.post(`/admin/sitters/${userId}/audit`, data),
  users: () => http.get('/admin/users'),
  setUserStatus: (id, data) => http.post(`/admin/users/${id}/status`, data),
  abnormals: () => http.get('/admin/abnormals'),
  arbitrate: (orderId, data) => http.post(`/admin/orders/${orderId}/arbitrate`, data),
  orders: () => http.get('/admin/orders')
}

export const fileApi = {
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/files/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const reviewApi = {
  received: () => http.get('/reviews/received')
}
