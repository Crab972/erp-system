import request from './request'

export function login(data) {
  return request.post('/api/auth/login', data)
}

export function getUserPage(params) {
  return request.get('/api/sys/user', { params })
}

export function getUserInfo() {
  return request.get('/api/auth/info')
}

export function createUser(data) {
  return request.post('/api/sys/user', data)
}

export function updateUser(data) {
  return request.put(`/api/sys/user/${data.id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/api/sys/user/${id}`)
}

export function changePwd(data) {
  return request.put(`/api/sys/user/${data.id}/reset-pwd`, data)
}
