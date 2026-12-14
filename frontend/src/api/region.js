import request from '../utils/request'

export function listRegions() {
  return request({ url: '/region/list', method: 'get' })
}
export function adminRegionList() {
  return request({ url: '/admin/region/list', method: 'get' })
}
export function addRegion(data) {
  return request({ url: '/admin/region', method: 'post', data })
}
export function updateRegion(data) {
  return request({ url: '/admin/region', method: 'put', data })
}
export function deleteRegion(id) {
  return request({ url: `/admin/region/${id}`, method: 'delete' })
}
