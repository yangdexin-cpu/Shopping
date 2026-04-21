import http from './http'

export function fetchAddresses() {
  return http.get('/api/addresses').then((r) => r.data)
}

export function fetchAddress(id) {
  return http.get(`/api/addresses/${id}`).then((r) => r.data)
}

export function fetchDefaultAddress() {
  return http.get('/api/addresses/default').then((r) => r.data)
}

export function addAddress(address) {
  return http.post('/api/addresses', address).then((r) => r.data)
}

export function updateAddress(id, address) {
  return http.put(`/api/addresses/${id}`, address).then((r) => r.data)
}

export function deleteAddress(id) {
  return http.delete(`/api/addresses/${id}`).then((r) => r.data)
}
