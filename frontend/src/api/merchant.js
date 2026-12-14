import request from '../utils/request'

// ===== 登录相关 =====
export function login(data) {
  return request.post('/auth/login', data)
}
export function register(data) {
  return request.post('/auth/register', data)
}

// ===== 前台：商户入驻 =====
export const merchantApply = {
  submit: (data) => request.post('/user/merchant-apply/submit', data),
  myApplies: () => request.get('/user/merchant-apply/my')
}
export const submitApply = merchantApply.submit
export const myApplies = merchantApply.myApplies

// ===== 后台：商户入驻审核 =====
export const adminApplyList = (params) => request.get('/admin/merchant-apply/list', { params })
export const approveApply = (id) => request.post(`/admin/merchant-apply/approve/${id}`)
export const rejectApply = (id, rejectReason) => request.post(`/admin/merchant-apply/reject/${id}`, { rejectReason })
export const adminApplyStats = () => request.get('/admin/merchant-apply/stats')
export const deleteApply = (id) => request.delete(`/admin/merchant-apply/${id}`)

// ===== 商户端：我的营地 =====
export const merchantCamp = {
  list: (params) => request.get('/merchant/camp/list', { params }),
  detail: (id) => request.get(`/merchant/camp/${id}`),
  add: (data) => request.post('/merchant/camp', data),
  update: (data) => request.put('/merchant/camp', data),
  delete: (id) => request.delete(`/merchant/camp/${id}`),
  toggleStatus: (id, status) => request.put(`/merchant/camp/${id}/status`, { status })
}

// ===== 商户端：营地租借物品 =====
export const merchantCampItem = {
  list: (campId) => request.get(`/merchant/camp/${campId}/items`),
  add: (campId, data) => request.post(`/merchant/camp/${campId}/items`, data),
  update: (campId, itemId, data) => request.put(`/merchant/camp/${campId}/items/${itemId}`, data),
  delete: (campId, itemId) => request.delete(`/merchant/camp/${campId}/items/${itemId}`)
}

// ===== 商户端：订单 =====
export const merchantOrder = {
  list: (params) => request.get('/merchant/order/list', { params }),
  detail: (id) => request.get(`/merchant/order/${id}`)
}

// ===== 商户端：评论 =====
export const merchantComment = {
  list: (params) => request.get('/merchant/comment/list', { params }),
  reply: (id, merchantReply) => request.post(`/merchant/comment/${id}/reply`, { merchantReply })
}

// ===== 商户端：统计 =====
export const merchantStats = {
  overview: () => request.get('/merchant/stats/overview')
}
