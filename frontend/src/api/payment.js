import request from './request'

export function queryPayments(params) {
  return request.get('/internal/payments', { params })
}

export function getPaymentSummary(startDate, endDate) {
  return request.get('/internal/payments/summary', { params: { startDate, endDate } })
}

export function getMonthlyStats() {
  return request.get('/internal/payments/monthly-stats')
}
