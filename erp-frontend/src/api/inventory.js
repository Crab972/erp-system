import request from './request'

export function getInventoryPage(params) {
  return request.get('/api/inv/inventory/page', { params })
}

export function createInventory(data) {
  return request.post('/api/inv/inventory', data)
}

export function updateInventory(data) {
  return request.put(`/api/inv/inventory/${data.id}`, data)
}

export function deleteInventory(id) {
  return request.delete(`/api/inv/inventory/${id}`)
}

export function inbound(data) {
  return request.post('/api/inv/inventory/inbound', data)
}

export function outbound(data) {
  return request.post('/api/inv/inventory/outbound', data)
}
