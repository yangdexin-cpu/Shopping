import http from './http'

export function fetchCart(coupon, productIds) {
  const params = {}
  if (coupon) {
    params.coupon = coupon
  }
  if (productIds && productIds.length) {
    params.productIds = productIds.join(',')
  }
  return http.get('/api/cart', { params }).then((r) => r.data)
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
