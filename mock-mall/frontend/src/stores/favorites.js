import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

const KEY = 'mock-mall-favorites'

function read() {
  try {
    const raw = localStorage.getItem(KEY)
    if (!raw) return []
    const arr = JSON.parse(raw)
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

export const useFavoritesStore = defineStore('favorites', () => {
  const ids = ref(read())

  function persist() {
    localStorage.setItem(KEY, JSON.stringify(ids.value))
  }

  const count = computed(() => ids.value.length)

  function has(id) {
    return ids.value.includes(id)
  }

  function toggle(id) {
    const i = ids.value.indexOf(id)
    if (i === -1) ids.value = [...ids.value, id]
    else ids.value = ids.value.filter((x) => x !== id)
    persist()
  }

  return { ids, count, has, toggle }
})
