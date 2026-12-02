import api, { payload } from './api'

export const authService = {
  async login(credentials) {
    const result = payload(await api.post('/auth/login', credentials))
    return result
  },
  async register(details) {
    return payload(await api.post('/auth/register', details))
  }
}