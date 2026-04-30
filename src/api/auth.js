export function loginByIdentity(vm, identity, payload) {
  return vm.axios.post(`/${identity}/login`, payload)
}
