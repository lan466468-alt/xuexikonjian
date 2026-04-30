const state = {
  items: [],
  payItems: []
}

const mutations = {
  getItems(state, list) {
    state.items = list
  },
  pushProductToCart(state, { id, commodityId, photoOne, name, price, quantity }) {
    if (!quantity) {
      quantity = 1
    }
    state.items.push({ id, commodityId, photoOne, name, price, quantity })
  },
  incrementItemQuantity(state, { id, quantity }) {
    const cartItem = state.items.find((item) => item.id == id)
    cartItem.quantity += quantity
  },
  reduceItemQuantity(state, { id, quantity }) {
    const cartItem = state.items.find((item) => item.id == id)
    cartItem.quantity -= quantity
  },
  setCartItems(state) {
    state.items = []
  },
  deleteCartItem(state, list) {
    for (let i = 0; i < list.length; i += 1) {
      const index = state.items.findIndex((item) => item.id === list[i].id)
      if (index > -1) {
        state.items.splice(index, 1)
      }
    }
  },
  getPayItems(state, list) {
    state.payItems = list
  },
  resetCart(state) {
    state.items = []
    state.payItems = []
  }
}

const getters = {
  itemsCount: (state) => state.items.length,
  totalPrice: (state) =>
    state.payItems
      .reduce((total, product) => total + product.price * product.discount * product.quantity, 0)
      .toFixed(2)
}

export default {
  namespaced: true,
  state,
  mutations,
  getters
}
