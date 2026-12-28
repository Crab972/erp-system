import request from './request'

export function getBomPage(params) {
  return request.get('/api/prd/bom', { params })
}

export function getBomDetail(id) {
  return request.get(`/api/prd/bom/${id}/items`)
}

export function createBom(data) {
  return request.post('/api/prd/bom', data)
}

export function updateBom(data) {
  return request.put(`/api/prd/bom/${data.id}`, data)
}

export function deleteBom(id) {
  return request.delete(`/api/prd/bom/${id}`)
}
