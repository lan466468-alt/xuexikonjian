export function fetchUserProfile(vm, userId) {
  return vm.axios.get('/user/' + userId)
}

export function updateUserProfile(vm, payload) {
  return vm.axios.post('/user/update', payload)
}

export function uploadUserAvatar(vm, formData) {
  return vm.axios.post('/user/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function changeUserPassword(vm, payload) {
  return vm.axios.post('/user/password', payload)
}

export function registerUser(vm, payload) {
  return vm.axios.post('/user/register', payload)
}

export function fetchUserOrders(vm, userId, page) {
  return vm.axios.get('/order/user/' + userId, { params: { page } })
}

export function fetchCartItems(vm, userId, page) {
  return vm.axios.get('/shoppingCart/' + userId, { params: { page } })
}

export function addCartItem(vm, payload) {
  return vm.axios.post('/shoppingCart', payload)
}

export function updateCartItem(vm, payload) {
  return vm.axios.post('/shoppingCart/update', payload)
}

export function deleteCartItems(vm, payload) {
  return vm.axios.post('/shoppingCart/delete', payload)
}

export function payOrders(vm, payload) {
  return vm.axios.post('/order/pay', payload)
}

export function submitCheckout(vm, payload) {
  return vm.axios.post('/shoppingCart/checkOut', payload)
}
