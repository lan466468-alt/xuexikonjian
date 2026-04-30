export function fetchSellerDashboard(vm) {
  return vm.axios.get('/dashboard/seller')
}

export function fetchSellerInfo(vm, sellerId) {
  return vm.axios.get('/sell/' + sellerId)
}

export function updateSellerProfile(vm, payload) {
  return vm.axios.post('/sell/update', payload)
}

export function uploadSellerMaterial(vm, formData) {
  return vm.axios.post('/sell/material', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function changeSellerPassword(vm, payload) {
  return vm.axios.post('/sell/password', payload)
}

export function registerSeller(vm, payload) {
  return vm.axios.post('/sell/register', payload, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
