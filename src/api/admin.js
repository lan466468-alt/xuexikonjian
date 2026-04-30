export function fetchAdminDashboard(vm) {
  return vm.axios.get('/dashboard/admin')
}

export function fetchUserManagement(vm, params) {
  return vm.axios.get('/admin/users', { params })
}

export function fetchUserStats(vm) {
  return vm.axios.get('/admin/user/stats')
}

export function fetchSellerManagement(vm, params) {
  return vm.axios.get('/admin/sellers', { params })
}

export function fetchSellerStats(vm) {
  return vm.axios.get('/admin/seller/stats')
}

export function fetchCommodityManagement(vm, params) {
  return vm.axios.get('/admin/commodities', { params })
}

export function fetchCommodityStats(vm) {
  return vm.axios.get('/admin/commodity/stats')
}

export function fetchOrderManagement(vm, params) {
  return vm.axios.get('/admin/orders', { params })
}

export function fetchOrderStats(vm) {
  return vm.axios.get('/admin/order/stats')
}

export function fetchOrderDetail(vm, id) {
  return vm.axios.get(`/admin/order/${id}`)
}

export function cancelOrderByAdmin(vm, id) {
  return vm.axios.post('/admin/order/cancel', { id })
}

export function refundOrderByAdmin(vm, id) {
  return vm.axios.post('/admin/order/refund', { id })
}

export function fetchCommodityDetail(vm, id) {
  return vm.axios.get(`/admin/commodity/${id}`)
}

export function approveCommodity(vm, id) {
  return vm.axios.post('/admin/commodity/approve', { id })
}

export function rejectCommodityItem(vm, id) {
  return vm.axios.post('/admin/commodity/reject', { id })
}

export function offShelfCommodity(vm, id) {
  return vm.axios.post('/admin/commodity/offShelf', { id })
}

export function enableCommodity(vm, id) {
  return vm.axios.post('/admin/commodity/enable', { id })
}

export function deleteCommodityItem(vm, id) {
  return vm.axios.post('/admin/commodity/delete', { id })
}

export function fetchSellerDetail(vm, id) {
  return vm.axios.get(`/admin/seller/${id}`)
}

export function enableSellerAccount(vm, id) {
  return vm.axios.post('/admin/seller/enable', { id })
}

export function disableSellerAccount(vm, id) {
  return vm.axios.post('/admin/seller/disable', { id })
}

export function rejectSellerAccount(vm, id) {
  return vm.axios.post('/admin/seller/reject', { id })
}

export function deleteSellerAccount(vm, id) {
  return vm.axios.post('/admin/seller/delete', { id })
}

export function resetSellerAccountPassword(vm, id, password = '123456') {
  return vm.axios.post('/admin/seller/resetPassword', { id, password })
}

export function fetchUserDetail(vm, id) {
  return vm.axios.get(`/admin/user/${id}`)
}

export function enableUserAccount(vm, id) {
  return vm.axios.post('/admin/user/enable', { id })
}

export function disableUserAccount(vm, id) {
  return vm.axios.post('/admin/user/disable', { id })
}

export function rejectUserAccount(vm, id) {
  return vm.axios.post('/admin/user/reject', { id })
}

export function deleteUserAccount(vm, id) {
  return vm.axios.post('/admin/user/delete', { id })
}

export function resetUserAccountPassword(vm, id, password = '123456') {
  return vm.axios.post('/admin/user/resetPassword', { id, password })
}

export function fetchUsers(vm, page) {
  return vm.axios.get('/user', { params: { page } })
}

export function fetchSellers(vm, page) {
  return vm.axios.get('/sell', { params: { page } })
}

export function searchUsers(vm, payload) {
  return vm.axios.post('/user', payload)
}

export function searchSellers(vm, payload) {
  return vm.axios.post('/sell', payload)
}

export function fetchAllOrders(vm, page) {
  return vm.axios.get('/order', { params: { page } })
}

export function updateUser(vm, payload) {
  return vm.axios.post('/user/update', payload)
}

export function updateSeller(vm, payload) {
  return vm.axios.post('/sell/update', payload)
}

export function changeAdminPassword(vm, payload) {
  return vm.axios.post('/admin/password', payload)
}
