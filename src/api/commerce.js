export function fetchCommodities(vm, payload) {
  return vm.axios.post('/commodity/searchOrder', payload)
}

export function fetchCommodityAudit(vm, status) {
  return vm.axios.post('/commodity/audit', { status })
}

export function fetchKinds(vm) {
  return vm.axios.get('/kind')
}

export function fetchCommodityDetail(vm, commodityId) {
  return vm.axios.get('/commodity/' + commodityId)
}

export function fetchCommodityEvaluations(vm, commodityId, page) {
  return vm.axios.get('/commodityEvaluation/commodity/' + commodityId, { params: { page } })
}

export function createCommodityEvaluation(vm, payload) {
  return vm.axios.post('/commodityEvaluation', payload)
}

export function createCommodity(vm, payload) {
  return vm.axios.post('/commodity', payload)
}

export function updateCommodity(vm, payload) {
  return vm.axios.post('/commodity/update', payload)
}

export function fetchCommodityRoute(vm, path) {
  return vm.axios.get(path)
}

export function fetchShopOrders(vm, shopId, page) {
  return vm.axios.get('/order/shop/' + shopId, { params: { page } })
}

export function fetchCurrentSellerOrders(vm, page) {
  return vm.axios.get('/order/seller/current', { params: { page } })
}

export function updateOrder(vm, payload) {
  return vm.axios.post('/order/update', payload)
}
