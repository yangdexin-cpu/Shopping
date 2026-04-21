import http from './http'

export function submitOrder(payload) {
  return http.post('/api/orders', payload).then((r) => r.data)
}

export function fetchOrders(status) {
  const params = status ? { status } : {}
  return http.get('/api/orders', { params }).then((r) => r.data)
}

export function fetchOrderStatuses() {
  return http.get('/api/orders/statuses').then((r) => r.data)
}

export function fetchOrder(id) {
  return http.get(`/api/orders/${id}`).then((r) => r.data)
}

export function reorder(id) {
  return http.post(`/api/orders/${id}/reorder`).then((r) => r.data)
}
