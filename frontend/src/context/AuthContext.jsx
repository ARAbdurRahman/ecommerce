import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { authService } from '../services/authService'

const AuthContext = createContext(null)
const readUser = () => {
  try { return JSON.parse(localStorage.getItem('currentUser') || 'null') }
  catch { return null }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readUser)
  const [token, setToken] = useState(() => localStorage.getItem('accessToken'))

  useEffect(() => {
    if (!token || !user) {
      localStorage.removeItem('accessToken')
      localStorage.removeItem('currentUser')
    } else {
      localStorage.setItem('accessToken', token)
      localStorage.setItem('currentUser', JSON.stringify(user))
    }
  }, [token, user])

  const login = async credentials => {
    const result = await authService.login(credentials)
    const jwt = result.token || result.accessToken || result.jwt
    const profile = result.user || result.userDetails || result
    if (!jwt) throw new Error('Login response did not contain token/accessToken/jwt. Check your backend response DTO.')
    setToken(jwt)
    setUser(profile)
    return profile
  }

  const register = details => authService.register(details)
  const logout = () => { setToken(null); setUser(null) }
  const roles = user?.roles || (user?.role ? [user.role] : [])
  const isAdmin = roles.some(role => String(role).toUpperCase().includes('ADMIN'))

  const value = useMemo(() => ({ user, token, isAuthenticated: Boolean(token), isAdmin, login, register, logout }), [user, token, isAdmin])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
export const useAuth = () => useContext(AuthContext)