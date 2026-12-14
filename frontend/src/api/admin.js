import request from '../utils/request'

// 用户管理
export const adminUser = {
  list: (params) => request.get('/admin/user/list', { params }),
  detail: (id) => request.get(`/admin/user/${id}`),
  add: (data) => request.post('/admin/user', data),
  update: (data) => request.put('/admin/user', data),
  delete: (id) => request.delete(`/admin/user/${id}`),
  ban: (id) => request.put(`/admin/user/${id}/status`, { status: 0 }),
  unban: (id) => request.put(`/admin/user/${id}/status`, { status: 1 }),
  resetPassword: (id, password) => request.put(`/admin/user/${id}/reset-password`, { password })
}

// 营地管理
export const adminCamp = {
  list: () => request.get('/admin/camp/list'),
  detail: (id) => request.get(`/admin/camp/${id}`),
  add: (data) => request.post('/admin/camp', data),
  update: (data) => request.put('/admin/camp', data),
  delete: (id) => request.delete(`/admin/camp/${id}`),
  updateStatus: (id, status) => request.put(`/admin/camp/${id}/status`, { status }),
  upload: (formData) => request.post('/admin/camp/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

// 订单管理
export const adminOrder = {
  list: (params) => request.get('/admin/order/list', { params }),
  detail: (id) => request.get(`/admin/order/${id}`),
  updateStatus: (id, status) => request.put(`/admin/order/${id}/status`, { status })
}

// 公告管理
export const adminNotice = {
  list: (type) => request.get('/admin/notice/list', { params: { type } }),
  add: (data) => request.post('/admin/notice', data),
  update: (data) => request.put('/admin/notice', data),
  delete: (id) => request.delete(`/admin/notice/${id}`)
}

// 轮播图管理
export const adminBanner = {
  list: (status) => request.get('/admin/banner/list', { params: { status } }),
  add: (data) => request.post('/admin/banner', data),
  update: (data) => request.put('/admin/banner', data),
  delete: (id) => request.delete(`/admin/banner/${id}`),
  upload: (formData) => request.post('/admin/banner/upload', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

// 分类管理
export const adminCategory = {
  list: () => request.get('/admin/category/list'),
  add: (data) => request.post('/admin/category', data),
  update: (data) => request.put('/admin/category', data),
  delete: (id) => request.delete(`/admin/category/${id}`)
}

// 统计
export const stats = {
  monthly: () => request.get('/admin/stats/monthly'),
  hotCamps: (limit = 10) => request.get('/admin/stats/hotCamps', { params: { limit } })
}
