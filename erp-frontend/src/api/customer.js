import request from './request'

export function getCustomerPage(params) {
  return request.get('/api/crm/customer', { params })
}

export function getCustomerDetail(id) {
  return request.get(`/api/crm/customer/${id}`)
}

export function createCustomer(data) {
  return request.post('/api/crm/customer', data)
}

export function updateCustomer(data) {
  return request.put(`/api/crm/customer/${data.id}`, data)
}

export function deleteCustomer(id) {
  return request.delete(`/api/crm/customer/${id}`)
}
