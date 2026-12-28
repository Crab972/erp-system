import request from './request'

export function getOrderPage(params) {
  return request.get('/api/ord/order/page', { params })
}
