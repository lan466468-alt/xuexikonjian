import axios from 'axios'
import store from '../store/store'
import { getStoredToken } from '../utils/auth'
import { logoutAndRedirect } from '../utils/session'

function normalizeMessage(payload) {
  if (!payload) {
    return ''
  }
  return payload.message || payload.msg || ''
}

function shouldUseGlobalLoading(config) {
  return !(config && config.meta && config.meta.silentLoading)
}

const http = axios.create({
  baseURL: '/api',
  timeout: 10000
})

http.interceptors.request.use(
  (config) => {
    const token = getStoredToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    if (shouldUseGlobalLoading(config)) {
      store.commit('startGlobalLoading', config.meta && config.meta.loadingText)
    }
    return config
  },
  (error) => Promise.reject(error)
)

http.interceptors.response.use(
  (response) => {
    if (shouldUseGlobalLoading(response.config)) {
      store.commit('stopGlobalLoading')
    }
    if (response && response.data && typeof response.data === 'object') {
      const message = normalizeMessage(response.data)
      if (message) {
        response.data.message = message
        response.data.msg = message
      }
      if (typeof response.data.code === 'undefined' && typeof response.data.status !== 'undefined') {
        response.data.code = response.data.status
      }
    }
    return response
  },
  (error) => {
    if (error.config && shouldUseGlobalLoading(error.config)) {
      store.commit('stopGlobalLoading')
    }
    if (error.response && error.response.status === 401) {
      store.commit('resetGlobalLoading')
      logoutAndRedirect({
        query: {
          redirect: window.location.hash ? window.location.hash.replace(/^#/, '') : '/home'
        }
      })
    }
    const message =
      (error.response && error.response.data && normalizeMessage(error.response.data)) ||
      error.message ||
      '请求失败，请稍后再试'
    return Promise.reject(new Error(message))
  }
)

export default http

