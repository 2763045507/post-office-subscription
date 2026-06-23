import request from './request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

export function checkUsername(username) {
  return request.get('/auth/check-username', { params: { username } })
}