import { Link } from 'react-router-dom'
export default function AdminDashboard() {
  return <main className="container py-5"><span className="section-kicker">STORE MANAGEMENT</span><h1 className="fw-bold mb-4">Admin Dashboard</h1><div className="row g-4">
    <div className="col-md-6"><div className="admin-tile"><i className="bi bi-box-seam"/><h4>Products</h4><p className="text-muted">Create, update and remove products.</p><Link className="btn btn-primary" to="/admin/products">Manage Products</Link></div></div>
    <div className="col-md-6"><div className="admin-tile"><i className="bi bi-receipt"/><h4>Orders</h4><p className="text-muted">View customer orders and update statuses.</p><Link className="btn btn-primary" to="/admin/orders">Manage Orders</Link></div></div>
  </div></main>
}