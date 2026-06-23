import request from './request'

/** 创建订阅订单 */
export function createOrder(data) {
  return request.post('/customer/subscribe', data)
}

/** 查询客户可见的出版物 */
export function queryPublications(params) {
  return request.get('/customer/publications', { params })
}

/** 订单查询（多条件） */
export function queryOrders(params) {
  return request.get('/internal/orders', { params })
}

/** 订单详情 */
export function getOrderDetail(id) {
  return request.get(`/internal/orders/${id}`)
}

/** 查询用户自己的订单 */
export function getMyOrders(params) {
  return request.get('/internal/orders/my', { params })
}

/** 订单汇总统计 */
export function getOrderSummary() {
  return request.get('/internal/orders/summary')
}

/** 年度统计 */
export function getYearlyStats() {
  return request.get('/internal/orders/yearly-stats')
}
