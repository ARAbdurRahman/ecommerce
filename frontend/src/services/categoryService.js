import api, { payload } from './api'
export const categoryService = {
  async list() { return payload(await api.get('/categories')) },
  async create(data) { return payload(await api.post('/categories', data)) },
  async update(id, data) { return payload(await api.put(`/categories/${id}`, data)) },
  async remove(id) { return payload(await api.delete(`/categories/${id}`)) }
}