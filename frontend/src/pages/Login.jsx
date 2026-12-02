import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../services/api'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const { login, isAdmin } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const submit = async e => {
    e.preventDefault(); setError(''); setBusy(true)
    try { await login(form); navigate(location.state?.from?.pathname || (isAdmin ? '/admin' : '/'), { replace: true }) }
    catch (err) { setError(errorMessage(err)) }
    finally { setBusy(false) }
  }
  return <main className="auth-wrap"><form className="auth-card" onSubmit={submit}><div className="text-center mb-4"><i className="bi bi-person-circle auth-icon"/><h2 className="fw-bold">Welcome back</h2><p className="text-muted">Login to your Elevate Store account</p></div>
    {error && <div className="alert alert-danger">{error}</div>}
    <label className="form-label">Email</label><input className="form-control mb-3" type="email" required value={form.email} onChange={e => setForm({...form, email:e.target.value})}/>
    <label className="form-label">Password</label><input className="form-control mb-4" type="password" required value={form.password} onChange={e => setForm({...form, password:e.target.value})}/>
    <button className="btn btn-primary w-100" disabled={busy}>{busy ? 'Signing in...' : 'Login'}</button><p className="text-center mt-3 mb-0">New customer? <Link to="/register">Create account</Link></p>
  </form></main>
}