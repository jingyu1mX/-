import request from '../utils/request'

/** 切换收藏 */
export function toggleFavorite(campId) {
  return request({ url: '/user/favorite/toggle', method: 'post', data: { campId } })
}
/** 检查是否已收藏（公开） */
export function checkFavorite(campId) {
  return request({ url: '/user/favorite/check', method: 'get', params: { campId } })
}
/** 我的收藏列表 */
export function myFavorites() {
  return request({ url: '/user/favorite/list', method: 'get' })
}
