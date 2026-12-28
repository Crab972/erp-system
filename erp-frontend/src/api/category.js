import request from './request'

export function getCategoryPage(params) {
  return request.get('/api/prd/category/page', { params })
}

export function getCategoryTree() {
  return request.get('/api/prd/category/tree')
}

export function createCategory(data) {
  return request.post('/api/prd/category', data)
}

export function updateCategory(data) {
  return request.put(`/api/prd/category/${data.id}`, data)
}

export function deleteCategory(id) {
  return request.delete(`/api/prd/category/${id}`)
}
