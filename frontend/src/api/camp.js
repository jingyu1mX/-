import request from '../utils/request'

export function getCampList(params) {
  return request.get('/camp/list', { params })
}

export function getCampDetail(id) {
  return request.get(`/camp/detail/${id}`)
}

// 某营地可租借的物品
export function getCampItems(id) {
  return request.get(`/camp/${id}/items`)
}

export function getHotCamps(limit = 6) {
  return request.get('/camp/hot', { params: { limit } })
}

export function getRegions() {
  return request.get('/camp/regions')
}

export function getCategories() {
  return request.get('/camp/categories')
}

export function getBannerList() {
  return request.get('/banner/list')
}

export function getNoticeList(type) {
  return request.get('/notice/list', { params: { type } })
}

export function getNoticeDetail(id) {
  return request.get(`/notice/detail/${id}`)
}
