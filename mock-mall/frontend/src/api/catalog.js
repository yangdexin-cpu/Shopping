import http from './http'

export function fetchCategories() {
  return http.get('/api/categories').then((r) => r.data)
}

export function fetchFeatured() {
  return http.get('/api/products/featured').then((r) => r.data)
}

export function fetchHotProducts(limit) {
  return http.get('/api/products/hot', { params: { limit } }).then((r) => r.data)
}

export function fetchProductsByCategory(categoryId) {
  return http.get('/api/products', { params: { categoryId } }).then((r) => r.data)
}

export function fetchProduct(id) {
  return http.get(`/api/products/${id}`).then((r) => r.data)
}

export function fetchRecommendations(id, categoryId, limit) {
  return http.get(`/api/products/${id}/recommendations`, { params: { categoryId, limit } }).then((r) => r.data)
}

export function fetchTags() {
  return http.get('/api/tags').then((r) => r.data)
}

export function searchProducts(params) {
  return http.get('/api/products/search', { params }).then((r) => r.data)
}
