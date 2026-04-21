const KEY = 'mock-mall-session-id'

export function getOrCreateSessionId() {
  let s = localStorage.getItem(KEY)
  if (!s) {
    s = crypto.randomUUID()
    localStorage.setItem(KEY, s)
  }
  return s
}

export function resetSessionId() {
  const s = crypto.randomUUID()
  localStorage.setItem(KEY, s)
  return s
}
