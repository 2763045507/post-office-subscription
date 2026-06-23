import request from './request'

export function queryDeliveries(params) {
  return request.get('/internal/deliveries', { params })
}

export function exportDeliveries(params) {
  return request.get('/internal/deliveries/export', { params })
}

export function updateDeliveryStatus(id, status) {
  return request.put(`/internal/deliveries/${id}/status`, null, { params: { status } })
}
