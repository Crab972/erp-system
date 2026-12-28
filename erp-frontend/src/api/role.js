import request from './request'

export function getRolePage(params) {
  return request.get('/api/sys/role', { params })
}

export function getRoleDetail(id) {
  return request.get(`/api/sys/role/${id}`)
}

export function createRole(data) {
  return request.post('/api/sys/role', data)
}

export function updateRole(data) {
  return request.put(`/api/sys/role/${data.id}`, data)
}

export function deleteRole(id) {
  return request.delete(`/api/sys/role/${id}`)
}
