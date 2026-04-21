import http from './http'

export function fetchCart(coupon) {
  return http.get('/api/cart', { params: coupon ? { coupon } : {} }).then((r) => r.data)
}

export function addToCart(productId, quantity = 1) {
  return http.post('/api/cart', { productId, quantity }).then((r) => r.data)
}

export function patchCartQty(productId, quantity) {
  return http.patch(`/api/cart/${productId}`, { quantity }).then((r) => r.data)
}

export function removeCartLine(productId) {
  return http.delete(`/api/cart/${productId}`).then((r) => r.data)
}

export function removeCartLinesBatch(productIds) {
  return http.post('/api/cart/batch-remove', { productIds }).then((r) => r.data)
}

export function clearCart() {
  return http.delete('/api/cart/clear').then((r) => r.data)
}
