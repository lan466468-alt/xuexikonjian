const STORAGE_KEYS = ['user', 'sell', 'admin']

export function getStoredAuth() {
  for (const key of STORAGE_KEYS) {
    const raw = sessionStorage.getItem(key)
    if (!raw) {
      continue
    }
    try {
      const payload = JSON.parse(raw)
      return {
        role: key,
        payload,
        token: payload && payload.token ? payload.token : null
      }
    } catch (error) {
      sessionStorage.removeItem(key)
    }
  }
  return {
    role: null,
    payload: null,
    token: null
  }
}

export function getStoredToken() {
  return getStoredAuth().token
}

export function persistAuth(role, payload) {
  clearStoredAuth()
  if (role && payload) {
    sessionStorage.setItem(role, JSON.stringify(payload))
  }
}

export function clearStoredAuth() {
  STORAGE_KEYS.forEach((key) => sessionStorage.removeItem(key))
}
