import request from './request'

export function exportReport(type) {
  return request.get(`/api/report/export/${type}`, {
    responseType: 'blob'
  })
}
