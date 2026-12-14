import request from '../utils/request'

export function getOverview() {
  return request({ url: '/admin/stats/overview', method: 'get' })
}
export function getDaily(days = 7) {
  return request({ url: '/admin/stats/daily', method: 'get', params: { days } })
}
export function getMonthly() {
  return request({ url: '/admin/stats/monthly', method: 'get' })
}
export function getHotCamps(limit = 5) {
  return request({ url: '/admin/stats/hotCamps', method: 'get', params: { limit } })
}
export function getTodos() {
  return request({ url: '/admin/stats/todos', method: 'get' })
}
