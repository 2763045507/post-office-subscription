import request from './request'

export function listPublishers(params) {
  return request.get('/data/publishers', { params })
}

export function getPublisher(id) {
  return request.get(`/data/publishers/${id}`)
}

export function createPublisher(data) {
  return request.post('/data/publishers', data)
}

export function updatePublisher(id, data) {
  return request.put(`/data/publishers/${id}`, data)
}

export function deletePublisher(id) {
  return request.delete(`/data/publishers/${id}`)
}
