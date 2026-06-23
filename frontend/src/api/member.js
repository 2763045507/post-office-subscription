import request from './request'

export function getMemberInfo(subscriberId) {
  return request.get(`/internal/member/info/${subscriberId}`)
}

export function getMemberInfoByUserId(userId) {
  return request.get(`/internal/member/info/by-user/${userId}`)
}

export function getMemberPoints(subscriberId) {
  return request.get(`/internal/member/points/${subscriberId}`)
}

export function getMemberPointsByUserId(userId) {
  return request.get(`/internal/member/points/by-user/${userId}`)
}

export function getPointsHistory(params) {
  return request.get('/internal/member/points/history', { params })
}

export function earnPoints(data) {
  return request.post('/internal/member/points/earn', data)
}

export function spendPoints(data) {
  return request.post('/internal/member/points/spend', data)
}

export function calculateDiscount(params) {
  return request.get('/internal/member/discount', { params })
}