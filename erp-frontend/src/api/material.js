import request from './request'

export function getMaterialPage(params) {
  return request.get('/api/prd/material', { params })
}

export function getMaterialDetail(id) {
  return request.get(`/api/prd/material/${id}`)
}

export function createMaterial(data) {
  return request.post('/api/prd/material', data)
}

export function updateMaterial(data) {
  return request.put(`/api/prd/material/${data.id}`, data)
}

export function deleteMaterial(id) {
  return request.delete(`/api/prd/material/${id}`)
}
