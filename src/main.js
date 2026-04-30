import Vue from 'vue'
import App from './App.vue'
import router from './router/router'
import store from './store/store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import VueAxios from 'vue-axios'
import axios from './request/http'
import msgBox from './plugin/vue-msgbox'
import { currency, factPrice } from './utils/filters'
import './styles/theme.css'

Vue.config.productionTip = false
Vue.use(ElementUI)
Vue.use(msgBox)
Vue.use(VueAxios, axios)
Vue.prototype.HOST = '/api'
Vue.filter('currency', currency)
Vue.filter('factPrice', factPrice)

new Vue({
  router,
  store,
  render: (h) => h(App)
}).$mount('#app')
