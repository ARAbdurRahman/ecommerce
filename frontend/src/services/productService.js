import api, { payload } from './api'
export const productService = {
  async list(params = {}) {
    return payload(await api.get('/products', { params }))
  },
  async get(id) {
    return payload(await api.get(`/products/${id}`))
  },
  async search(params = {}) {
    return payload(await api.get('/products/filter', { params }))
  },
  async create(data) {
    return payload(await api.post('/products', data))
  },
  async update(id, data) {
    return payload(await api.put(`/products/${id}`, data))
  },
  async remove(id) {
    return payload(await api.delete(`/products/${id}`))
  },
  async uploadImage(id, file) {
    const form = new FormData()
    form.append('file', file)
    return payload(await api.post(`/products/${id}/image`, form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }))
  }
}