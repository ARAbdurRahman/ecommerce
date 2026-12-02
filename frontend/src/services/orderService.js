import api, { payload } from './api'
export const orderService = {
  async checkout(addressId) { return payload(await api.post('/orders', { addressId })) },
  async mine() { return payload(await api.get('/orders/my')) },
  async get(id) { return payload(await api.get(`/orders/${id}`)) },
  async all() { return payload(await api.get('/orders/admin/all')) },
  async updateStatus(id, status) {
    return payload(await api.put(`/orders/admin/${id}/status`, { status }))
  }
}