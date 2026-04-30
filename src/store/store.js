import Vue from 'vue'
import Vuex from 'vuex'
import user from './modules/user'
import cart from './modules/cart'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    waitCheck: [],
    soldOut: [],
    evaluation: [],
    globalLoadingCount: 0,
    globalLoadingText: '正在加载，请稍候'
  },
  mutations: {
    getWaitCheck(state, list) {
      state.waitCheck = list
    },
    addWaitCheck(state, value) {
      state.waitCheck.unshift(value)
    },
    deleteWaitCheck(state, index) {
      state.waitCheck.splice(index, 1)
    },
    getSoldOut(state, list) {
      state.soldOut = list
    },
    addSoldOut(state, value) {
      state.soldOut.unshift(value)
    },
    deleteSoldOut(state, index) {
      state.soldOut.splice(index, 1)
    },
    getEvaluation(state, list) {
      state.evaluation = list
    },
    addEvaluation(state, value) {
      state.evaluation.unshift(value)
    },
    startGlobalLoading(state, text) {
      state.globalLoadingCount += 1
      if (text) {
        state.globalLoadingText = text
      }
    },
    stopGlobalLoading(state) {
      state.globalLoadingCount = Math.max(0, state.globalLoadingCount - 1)
      if (state.globalLoadingCount === 0) {
        state.globalLoadingText = '正在加载，请稍候'
      }
    },
    resetGlobalLoading(state) {
      state.globalLoadingCount = 0
      state.globalLoadingText = '正在加载，请稍候'
    }
  },
  modules: {
    user,
    cart
  }
})
