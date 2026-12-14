import request from '../utils/request'

export function createOrder(data) {
  return request.post('/order', data)
}

export function payOrder(id) {
  return request.post(`/order/${id}/pay`)
}

export function cancelOrder(id) {
  return request.post(`/order/${id}/cancel`)
}

export function getMyOrders(params) {
  return request.get('/order/my', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}
