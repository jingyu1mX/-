import request from '../utils/request'

/** 营地评论列表（公开） */
export function listComments(campId) {
  return request({ url: '/user/comment/list', method: 'get', params: { campId } })
}
/** 发表评论 */
export function publishComment(data) {
  return request({ url: '/user/comment/publish', method: 'post', data })
}
/** 管理端：评论列表（分页） */
export function adminCommentList(params) {
  return request({ url: '/admin/comment/list', method: 'get', params })
}
/** 管理端：审核 */
export function auditComment(id, status) {
  return request({ url: `/admin/comment/audit/${id}`, method: 'post', data: { status } })
}
/** 管理端：删除 */
export function deleteComment(id) {
  return request({ url: `/admin/comment/${id}`, method: 'delete' })
}
