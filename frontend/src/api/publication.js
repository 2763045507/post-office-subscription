import request from './request'

export function listPublications(params) {
  return request.get('/data/publications', { params })
}

export function getPublication(id) {
  return request.get(`/data/publications/${id}`)
}

export function createPublication(data) {
  return request.post('/data/publications', data)
}

export function updatePublication(id, data) {
  return request.put(`/data/publications/${id}`, data)
}

export function deletePublication(id) {
  return request.delete(`/data/publications/${id}`)
}
