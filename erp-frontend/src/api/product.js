import request from './request'

export function getProductPage(params) {
  return request.get('/api/prd/product', { params })
}

export function getProductDetail(id) {
  return request.get(`/api/prd/product/${id}`)
}

export function createProduct(data) {
  return request.post('/api/prd/product', data)
}

export function updateProduct(data) {
  return request.put(`/api/prd/product/${data.id}`, data)
}

export function deleteProduct(id) {
  return request.delete(`/api/prd/product/${id}`)
}
