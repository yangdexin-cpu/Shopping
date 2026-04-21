import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import * as cartApi from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const view = ref(null)
  const loading = ref(false)

  const lineCount = computed(() => {
    const lines = view.value?.lines
    if (!lines?.length) return 0
    return lines.reduce((n, l) => n + l.quantity, 0)
  })

  async function load(coupon, productIds) {
    loading.value = true
    try {
      view.value = await cartApi.fetchCart(coupon, productIds)
    } finally {
      loading.value = false
    }
  }

  async function add(productId, quantity = 1) {
    view.value = await cartApi.addToCart(productId, quantity)
  }

  async function setQty(productId, quantity) {
    view.value = await cartApi.patchCartQty(productId, quantity)
  }

  async function removeLine(productId) {
    view.value = await cartApi.removeCartLine(productId)
  }

  async function removeLinesBatch(productIds) {
    view.value = await cartApi.removeCartLinesBatch(productIds)
  }

  async function clear() {
    view.value = await cartApi.clearCart()
  }

  return { view, loading, lineCount, load, add, setQty, removeLine, removeLinesBatch, clear }
})
