import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getOrCreateSessionId, resetSessionId } from '@/utils/session'

export const useSessionStore = defineStore('session', () => {
  const id = ref(getOrCreateSessionId())

  function refreshFromStorage() {
    id.value = getOrCreateSessionId()
  }

  function reset() {
    id.value = resetSessionId()
  }

  return { id, refreshFromStorage, reset }
})
