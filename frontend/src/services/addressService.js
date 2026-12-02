import api, { payload } from './api'
export const addressService = {
  async list() { return payload(await api.get('/addresses')) },
  async create(data) { return payload(await api.post('/addresses', data)) }
}