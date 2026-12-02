import api, { payload } from './api'
export const cartService = {
  async get() { return payload(await api.get('/cart')) },
  async add(productId, quantity = 1) {
    return payload(await api.post('/cart/items', { productId, quantity }))
  },
  async update(itemId, quantity) {
    return payload(await api.put(`/cart/items/${itemId}`, { quantity }))
  },
  async remove(itemId) {
    return payload(await api.delete(`/cart/items/${itemId}`))
  }
}