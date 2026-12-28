import request from './request'

export function getOrderPage(params) {
  return request.get('/api/ord/order/page', { params })
}

export function getOrderDetail(id) {
  return request.get(`/api/ord/order/${id}`)
}

export function createOrder(data) {
  return request.post('/api/ord/order', data)
}

export function updateOrderStatus(data) {
  return request.put(`/api/ord/order/${data.id}/status`, data)
}

export function deleteOrder(id) {
  return request.delete(`/api/ord/order/${id}`)
}
