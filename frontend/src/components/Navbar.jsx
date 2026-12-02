import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth()
  const { count } = useCart()
  const navigate = useNavigate()
  const signOut = () => { logout(); navigate('/') }
  return <nav className="navbar navbar-expand-lg navbar-dark site-nav">
    <div className="container">
      <Link className="navbar-brand fw-bold" to="/"> <i className="bi bi-bag-heart-fill me-2"/>Elevate Store</Link>
      <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"><span className="navbar-toggler-icon"/></button>
      <div className="collapse navbar-collapse" id="mainNav">
        <div className="navbar-nav me-auto">
          <NavLink className="nav-link" to="/">Home</NavLink>
          <NavLink className="nav-link" to="/products">Products</NavLink>
          {isAuthenticated && <NavLink className="nav-link" to="/orders">My Orders</NavLink>}
          {isAdmin && <NavLink className="nav-link" to="/admin">Admin</NavLink>}
        </div>
        <div className="d-flex align-items-center gap-3">
          <Link className="nav-link text-white" to="/cart"><i className="bi bi-cart3"/> Cart <span className="badge bg-warning text-dark">{count}</span></Link>
          {isAuthenticated ? <>
            <span className="text-white-50 small d-none d-md-inline">{user?.name || user?.email || 'Account'}</span>
            <button className="btn btn-outline-light btn-sm" onClick={signOut}>Logout</button>
          </> : <><Link className="btn btn-outline-light btn-sm" to="/login">Login</Link><Link className="btn btn-warning btn-sm" to="/register">Register</Link></>}
        </div>
      </div>
    </div>
  </nav>
}