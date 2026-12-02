import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { orderService } from '../services/orderService'
const money = n => new Intl.NumberFormat('en-IN', { style:'currency', currency:'INR' }).format(Number(n || 0))
export default function MyOrders() {
  const [orders,setOrders] = useState([])
  const [error,setError] = useState('')
  useEffect(() => { orderService.mine().then(r => setOrders(r || [])).catch(e => setError(e.response?.data?.message || 'Unable to load orders')) }, [])
  return <main className="container py-5"><h1 className="fw-bold mb-4">My Orders</h1>{error && <div className="alert alert-danger">{error}</div>}
    {!orders.length ? <div className="empty-state">No orders found yet. <Link to="/products">Start shopping</Link></div> : <div className="table-responsive"><table className="table align-middle"><thead><tr><th>Order</th><th>Date</th><th>Status</th><th>Total</th></tr></thead><tbody>{orders.map(o => <tr key={o.id}><td><Link to={`/orders/${o.id}`}>{o.orderNumber || `#${o.id}`}</Link></td><td>{o.createdAt ? new Date(o.createdAt).toLocaleDateString() : '—'}</td><td><span className="badge bg-info text-dark">{o.status}</span></td><td>{money(o.totalAmount)}</td></tr>)}</tbody></table></div>}
  </main>
}