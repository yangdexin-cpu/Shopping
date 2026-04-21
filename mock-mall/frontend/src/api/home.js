import http from './http'

export function fetchBanners() {
  return http.get('/api/home/banners').then((r) => r.data)
}

export function fetchTiles() {
  return http.get('/api/home/tiles').then((r) => r.data)
}
