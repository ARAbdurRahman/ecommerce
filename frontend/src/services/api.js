import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8088/api',
  headers: { 'Content-Type': 'application/json' }
})


api.interceptors.request.use(config => {
  const isAuthRequest = config.url?.includes('/auth/')

  if (!isAuthRequest) {
    const token = localStorage.getItem('accessToken')

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
  }

  return config
})


api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      // Keep auth state handling in AuthContext; do not silently delete the token here.
      console.warn('Authentication required or token expired.')
    }
    return Promise.reject(error)
  }
)

export const payload = response => response?.data?.data ?? response?.data
export const errorMessage = error =>
  error?.response?.data?.message || error?.response?.data?.error || error.message || 'Something went wrong'
export default api