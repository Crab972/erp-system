import request from './request'

export function getWarehousePage(params) {
  return request.get('/api/inv/warehouse', { params })
}

export function getWarehouseEnabled() {
  return request.get('/api/inv/warehouse/enabled')
}

export function getWarehouseDetail(id) {
  return request.get(`/api/inv/warehouse/${id}`)
}

export function createWarehouse(data) {
  return request.post('/api/inv/warehouse', data)
}

export function updateWarehouse(data) {
  return request.put(`/api/inv/warehouse/${data.id}`, data)
}

export function deleteWarehouse(id) {
  return request.delete(`/api/inv/warehouse/${id}`)
}
