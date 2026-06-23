import request from './request'

export function listSubscribers(params) {
  return request.get('/data/subscribers', { params })
}

export function createSubscriber(data) {
  return request.post('/data/subscribers', data)
}

export function updateSubscriber(id, data) {
  return request.put(`/data/subscribers/${id}`, data)
}

export function searchSubscribers(keyword) {
  return request.get('/customer/subscribers/search', { params: { keyword } })
}

export function getSubscriberOrders(id) {
  return request.get(`/customer/subscribers/${id}/subscriptions`)
}
