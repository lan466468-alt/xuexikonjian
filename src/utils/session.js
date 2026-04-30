import router from '../router/router'
import store from '../store/store'
import { clearStoredAuth } from './auth'

let isRedirecting = false

export function clearClientSession() {
  clearStoredAuth()
  store.commit('user/clearAuthState')
  store.commit('cart/resetCart')
}

export function logoutAndRedirect(options = {}) {
  const { redirect = '/login', query = {}, force = false } = options
  clearClientSession()
  if (!force && isRedirecting) {
    return
  }
  isRedirecting = true
  router.replace({ path: redirect, query }).catch(() => {})
  setTimeout(() => {
    isRedirecting = false
  }, 0)
}
