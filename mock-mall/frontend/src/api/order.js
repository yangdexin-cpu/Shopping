import http from './http'

export function submitOrder(payload) {
  return http.post('/api/orders', payload).then((r) => r.data)
}

export function fetchOrders() {
  return http.get('/api/orders').then((r) => r.data)
}

export function fetchOrder(id) {
  return http.get(`/api/orders/${id}`).then((r) => r.data)
}
